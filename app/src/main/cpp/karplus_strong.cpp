#include "karplus_strong.h"

#include <algorithm>
#include <cmath>

namespace myguitar {
namespace {
constexpr double kPi = 3.14159265358979323846;
constexpr float kSilence = 1.0e-4f;       // -80 dBFS
constexpr double kPickPosition = 0.14;    // part of the string, from the bridge
constexpr double kFadeSeconds = 0.003;
constexpr double kGlideSeconds = 0.010;   // smooths the steps of the touch screen
constexpr double kReleaseSeconds = 0.18;  // to -60 dB after the finger lifts
constexpr std::size_t kReach = 4;         // samples the reading needs around it
}  // namespace

double PluckedString::ringSeconds(double f) {
    return std::clamp(7.0 * std::pow(82.41 / f, 0.6), 1.6, 8.0);
}

void PluckedString::init(int sampleRate, unsigned int seed) {
    sampleRate_ = sampleRate > 0 ? sampleRate : 48000;
    const auto longest =
        static_cast<std::size_t>(sampleRate_ / kMinFrequencyHz) + 2 * kReach;
    line_.assign(longest, 0.0f);
    burst_.assign(longest, 0.0f);
    seed_ = seed;
    write_ = 0;
    lpPrev_ = lastOut_ = tail_ = 0.0f;
    tailCoeff_ = static_cast<float>(std::exp(-1.0 / (kFadeSeconds * sampleRate_)));
    glideCoeff_ = 1.0 - std::exp(-1.0 / (kGlideSeconds * sampleRate_));
    gainCoeff_ = static_cast<float>(1.0 - std::exp(-1.0 / (kFadeSeconds * sampleRate_)));
    active_ = false;
}

// The whole loop must last one period; the low-pass already takes its part.
double PluckedString::delayFor(double frequencyHz) const {
    const double f = std::clamp(frequencyHz, kMinFrequencyHz, sampleRate_ / 8.0);
    const double w = 2.0 * kPi * f / sampleRate_;
    const double damp = damp_;
    const double lpDelay =
        std::atan2(damp * std::sin(w), (1.0 - damp) + damp * std::cos(w)) / w;
    return std::clamp(sampleRate_ / f - lpDelay, 3.0,
                      static_cast<double>(line_.size() - kReach));
}

// Reads between samples through four neighbours (Lagrange, third order).
void PluckedString::setDelay(double delay) {
    delay_ = delay;
    whole_ = static_cast<std::size_t>(delay);
    const auto d = static_cast<float>(delay - static_cast<double>(whole_));
    taps_[0] = -d * (d - 1.0f) * (d - 2.0f) / 6.0f;
    taps_[1] = (d + 1.0f) * (d - 1.0f) * (d - 2.0f) / 2.0f;
    taps_[2] = -(d + 1.0f) * d * (d - 2.0f) / 2.0f;
    taps_[3] = (d + 1.0f) * d * (d - 1.0f) / 6.0f;
}

void PluckedString::tune(double frequencyHz) {
    const double f =
        std::clamp(frequencyHz, kMinFrequencyHz, sampleRate_ / 8.0);
    const double w = 2.0 * kPi * f / sampleRate_;
    frequencyHz_ = f;

    // Fewer trips round the loop per second on low strings, so they need more
    // damping per trip to lose their highs at a natural speed.
    const double damp = std::clamp(0.30 * std::pow(82.41 / f, 0.8), 0.03, 0.30);
    damp_ = static_cast<float>(damp);
    const double re = (1.0 - damp) + damp * std::cos(w);
    const double im = damp * std::sin(w);
    const double wanted = std::pow(10.0, -3.0 / (f * ringSeconds(f)));
    // Below 1 at every frequency (the low-pass and the reading never exceed
    // 1), so stable.
    loopGain_ = loopGainTarget_ =
        static_cast<float>(std::min(wanted / std::sqrt(re * re + im * im), 0.99995));
    delayTarget_ = delayFor(f);
    setDelay(delayTarget_);
}

float PluckedString::nextNoise() {
    seed_ = seed_ * 1664525u + 1013904223u;
    return static_cast<float>((seed_ >> 16) & 0x7FFFu) / 16383.5f - 1.0f;
}

void PluckedString::excite(float velocity) {
    // One period of noise, softened like a pick, with the comb that comes from
    // where the string is plucked. The mean is removed: a constant would stay
    // in the loop as an inaudible offset that eats headroom.
    const std::size_t n = whole_;
    const auto pick = std::max<std::size_t>(
        1, static_cast<std::size_t>(static_cast<double>(n) * kPickPosition));
    float smooth = 0.0f;
    for (std::size_t i = 0; i < n; ++i) {
        smooth += 0.55f * (nextNoise() - smooth);
        burst_[i] = smooth;
    }
    // The burst also stands before its own start, for the reading around it.
    float* const start = line_.data() + kReach;
    float mean = 0.0f;
    for (std::size_t i = 0; i < n; ++i) {
        start[i] = burst_[i] - burst_[(i + n - pick) % n];
        mean += start[i];
    }
    mean /= static_cast<float>(n);
    float peak = 1.0e-6f;
    for (std::size_t i = 0; i < n; ++i) {
        start[i] -= mean;
        peak = std::max(peak, std::fabs(start[i]));
    }
    for (std::size_t i = 0; i < n; ++i) start[i] *= velocity / peak;
    for (std::size_t i = 0; i < kReach; ++i) line_[i] = start[(i + kReach * n - kReach) % n];
    write_ = (n + kReach) % line_.size();
}

void PluckedString::pluck(double frequencyHz, float velocity) {
    if (line_.empty()) return;
    tail_ += lastOut_;
    tune(frequencyHz);
    excite(std::clamp(velocity, 0.0f, kMaxPluckVelocity));
    lpPrev_ = lastOut_ = 0.0f;
    quiet_ = 0;
    active_ = true;
}

void PluckedString::bend(double frequencyHz) {
    if (active_) delayTarget_ = delayFor(frequencyHz);
}

void PluckedString::release() {
    if (!active_) return;
    loopGainTarget_ = std::min(
        loopGainTarget_,
        static_cast<float>(std::pow(10.0, -3.0 / (frequencyHz_ * kReleaseSeconds))));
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
        if (delay_ != delayTarget_) {
            const double step = (delayTarget_ - delay_) * glideCoeff_;
            setDelay(std::fabs(step) < 1.0e-7 ? delayTarget_ : delay_ + step);
        }
        loopGain_ += (loopGainTarget_ - loopGain_) * gainCoeff_;
        const std::size_t at = write_ + size - whole_;
        const float x = taps_[0] * line_[(at + 1) % size] + taps_[1] * line_[at % size] +
                        taps_[2] * line_[(at + size - 1) % size] +
                        taps_[3] * line_[(at + size - 2) % size];
        const float y = loopGain_ * ((1.0f - damp_) * x + damp_ * lpPrev_);
        lpPrev_ = x;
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

void StringBank::bend(int stringIndex, double frequencyHz) {
    if (stringIndex < 0 || stringIndex >= kNumStrings) return;
    strings_[stringIndex].bend(frequencyHz);
}

void StringBank::release(int stringIndex) {
    if (stringIndex < 0 || stringIndex >= kNumStrings) return;
    strings_[stringIndex].release();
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
