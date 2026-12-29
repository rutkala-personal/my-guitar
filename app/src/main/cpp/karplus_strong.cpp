#include "karplus_strong.h"

#include <algorithm>
#include <cmath>

namespace myguitar {
namespace {
constexpr double kPi = 3.14159265358979323846;
constexpr float kSilence = 1.0e-4f;       // -80 dBFS
constexpr double kPickPosition = 0.14;    // part of the string, from the bridge
constexpr double kFadeSeconds = 0.003;
}  // namespace

double PluckedString::ringSeconds(double f) {
    return std::clamp(7.0 * std::pow(82.41 / f, 0.6), 1.6, 8.0);
}

void PluckedString::init(int sampleRate, unsigned int seed) {
    sampleRate_ = sampleRate > 0 ? sampleRate : 48000;
    const auto longest =
        static_cast<std::size_t>(sampleRate_ / kMinFrequencyHz) + 4;
    line_.assign(longest, 0.0f);
    burst_.assign(longest, 0.0f);
    seed_ = seed;
    write_ = 0;
    lpPrev_ = apInPrev_ = apOutPrev_ = lastOut_ = tail_ = 0.0f;
    tailCoeff_ = static_cast<float>(std::exp(-1.0 / (kFadeSeconds * sampleRate_)));
    active_ = false;
}

void PluckedString::tune(double frequencyHz) {
    const double f =
        std::clamp(frequencyHz, kMinFrequencyHz, sampleRate_ / 8.0);
    const double w = 2.0 * kPi * f / sampleRate_;
    const double period = sampleRate_ / f;

    // Fewer trips round the loop per second on low strings, so they need more
    // damping per trip to lose their highs at a natural speed.
    const double damp = std::clamp(0.30 * std::pow(82.41 / f, 0.8), 0.03, 0.30);
    const double re = (1.0 - damp) + damp * std::cos(w);
    const double im = damp * std::sin(w);
    const double lpGain = std::sqrt(re * re + im * im);
    const double lpDelay = std::atan2(im, re) / w;

    const double wanted = std::pow(10.0, -3.0 / (f * ringSeconds(f)));
    // Below 1 at every frequency (the low-pass never exceeds 1), so stable.
    loopGain_ = static_cast<float>(std::min(wanted / lpGain, 0.99995));
    damp_ = static_cast<float>(damp);

    const double rest = period - lpDelay;
    const auto whole = static_cast<std::size_t>(rest - 0.5);
    const double frac = rest - static_cast<double>(whole);  // 0.5 .. 1.5
    allpass_ = static_cast<float>(std::sin((w - w * frac) / 2.0) /
                                  std::sin((w + w * frac) / 2.0));
    delay_ = std::clamp<std::size_t>(whole, 2, line_.size() - 1);
}

float PluckedString::nextNoise() {
    seed_ = seed_ * 1664525u + 1013904223u;
    return static_cast<float>((seed_ >> 16) & 0x7FFFu) / 16383.5f - 1.0f;
}

void PluckedString::excite(float velocity) {
    // One period of noise, softened like a pick, with the comb that comes from
    // where the string is plucked. The mean is removed: a constant would stay
    // in the loop as an inaudible offset that eats headroom.
    const std::size_t n = delay_;
    const auto pick = std::max<std::size_t>(
        1, static_cast<std::size_t>(static_cast<double>(n) * kPickPosition));
    float smooth = 0.0f;
    for (std::size_t i = 0; i < n; ++i) {
        smooth += 0.55f * (nextNoise() - smooth);
        burst_[i] = smooth;
    }
    float mean = 0.0f;
    for (std::size_t i = 0; i < n; ++i) {
        const float v = burst_[i] - burst_[(i + n - pick) % n];
        line_[i] = v;
        mean += v;
    }
    mean /= static_cast<float>(n);
    float peak = 1.0e-6f;
    for (std::size_t i = 0; i < n; ++i) {
        line_[i] -= mean;
        peak = std::max(peak, std::fabs(line_[i]));
    }
    const float scale = velocity / peak;
    for (std::size_t i = 0; i < n; ++i) line_[i] *= scale;
    write_ = n % line_.size();
}

void PluckedString::pluck(double frequencyHz, float velocity) {
    if (line_.empty()) return;
    tail_ += lastOut_;
    tune(frequencyHz);
    excite(std::clamp(velocity, 0.0f, kMaxPluckVelocity));
    lpPrev_ = apInPrev_ = apOutPrev_ = lastOut_ = 0.0f;
    quiet_ = 0;
    active_ = true;
}

void PluckedString::mute() {
    tail_ += lastOut_;
    lastOut_ = 0.0f;
    active_ = false;
}

void PluckedString::process(float* out, int n) {
    if (tail_ != 0.0f) {
        for (int i = 0; i < n; ++i) {
            out[i] += tail_;
            tail_ *= tailCoeff_;
        }
        if (std::fabs(tail_) < 1.0e-6f) tail_ = 0.0f;
    }
    if (!active_) return;
    const std::size_t size = line_.size();
    for (int i = 0; i < n; ++i) {
        const float x = line_[(write_ + size - delay_) % size];
        const float low = loopGain_ * ((1.0f - damp_) * x + damp_ * lpPrev_);
        lpPrev_ = x;
        const float y = allpass_ * (low - apOutPrev_) + apInPrev_;
        apInPrev_ = low;
        apOutPrev_ = y;
        line_[write_] = y;
        write_ = (write_ + 1) % size;
        out[i] += y;
        lastOut_ = y;
        quiet_ = std::fabs(y) < kSilence ? quiet_ + 1 : 0;
    }
    if (quiet_ > size) {
        active_ = false;
        lastOut_ = 0.0f;
    }
}

void StringBank::init(int sampleRate) {
    sampleRate_ = sampleRate;
    unsigned int seed = 0x1234567u;
    for (auto& s : strings_) s.init(sampleRate, seed += 7919u);
    for (auto& s : chord_) s.init(sampleRate, seed += 7919u);
    for (auto& w : waiting_) w = Waiting{};
}

void StringBank::pluck(int stringIndex, double frequencyHz, float velocity) {
    if (stringIndex < 0 || stringIndex >= kNumStrings) return;
    strings_[stringIndex].pluck(frequencyHz, velocity);
}

void StringBank::strum(const double* frequenciesHz, int count, float velocity) {
    const auto gap = static_cast<int>(kStrumSeconds * sampleRate_);
    for (int i = 0; i < kChordVoices; ++i) {
        if (i < count) {
            waiting_[i] = Waiting{i * gap, frequenciesHz[i], velocity};
        } else {
            waiting_[i] = Waiting{};
            chord_[i].mute();
        }
    }
}

void StringBank::process(float* out, int n) {
    std::fill(out, out + n, 0.0f);
    for (auto& s : strings_) s.process(out, n);
    for (int i = 0; i < kChordVoices; ++i) {
        Waiting& w = waiting_[i];
        int done = 0;
        if (w.frames >= n) {
            w.frames -= n;
        } else if (w.frames >= 0) {
            done = w.frames;
            chord_[i].process(out, done);
            chord_[i].pluck(w.frequencyHz, w.velocity);
            w.frames = -1;
        }
        chord_[i].process(out + done, n - done);
    }
}

}  // namespace myguitar
