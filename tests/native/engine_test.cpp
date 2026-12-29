// Tests of the sound engine as the app uses it, only without the phone.
// Usage: engine_test <folder with .lv2 bundles> [folder for WAV files]
#include <algorithm>
#include <atomic>
#include <cmath>
#include <cstdint>
#include <cstdio>
#include <cstdlib>
#include <fstream>
#include <new>
#include <string>
#include <vector>

#include "audio_engine.h"

using namespace myguitar;

static std::atomic<bool> g_forbidAlloc{false};
static std::atomic<int> g_allocs{0};
void* operator new(std::size_t n) {
    if (g_forbidAlloc) ++g_allocs;
    if (void* p = std::malloc(n)) return p;
    throw std::bad_alloc();
}
void operator delete(void* p) noexcept { std::free(p); }
void operator delete(void* p, std::size_t) noexcept { std::free(p); }

namespace {
constexpr double kPi = 3.14159265358979323846;
constexpr double kOpen[6] = {82.4069, 110.0, 146.8324, 195.9977, 246.9417, 329.6276};
constexpr int kBurst = 192;
constexpr int kRate = 48000;
using Sound = std::vector<float>;
int g_failed = 0;

void check(bool ok, const std::string& what) {
    std::printf("%s  %s\n", ok ? "PASS" : "FAIL", what.c_str());
    if (!ok) ++g_failed;
}
std::string num(double v) {
    char b[32];
    std::snprintf(b, sizeof b, "%.3f", v);
    return b;
}

template <typename Source>
void renderInto(Source&& source, Sound& s, std::size_t from = 0) {
    for (std::size_t i = from; i < s.size(); i += kBurst)
        source(&s[i], static_cast<int>(std::min<std::size_t>(kBurst, s.size() - i)));
}
Sound render(AudioEngine& e, double seconds) {
    Sound s(static_cast<std::size_t>(seconds * kRate));
    renderInto([&](float* p, int n) { e.render(p, n); }, s);
    return s;
}
double peak(const Sound& s) {
    double p = 0;
    for (float v : s) p = std::max(p, std::fabs(static_cast<double>(v)));
    return p;
}
double rms(const Sound& s) {
    double r = 0;
    for (float v : s) r += static_cast<double>(v) * v;
    return std::sqrt(r / static_cast<double>(s.size()));
}
double biggestStep(const Sound& s, std::size_t from, std::size_t to) {
    double p = 0;
    for (std::size_t i = from + 1; i < to; ++i)
        p = std::max(p, std::fabs(static_cast<double>(s[i]) - s[i - 1]));
    return p;
}

// Phase of one partial in a Hann window; two windows give the exact pitch.
double phaseAt(const Sound& s, std::size_t from, std::size_t n, double hz, int rate) {
    double re = 0, im = 0;
    for (std::size_t i = 0; i < n; ++i) {
        const double w = 0.5 - 0.5 * std::cos(2 * kPi * static_cast<double>(i) / static_cast<double>(n));
        const double a = 2 * kPi * hz * static_cast<double>(from + i) / rate;
        re += w * s[from + i] * std::cos(a);
        im -= w * s[from + i] * std::sin(a);
    }
    return std::atan2(im, re);
}
double centsOff(const Sound& s, double hz, int rate) {
    const std::size_t n = 8192, a = 2400, hop = 960;
    double d = phaseAt(s, a + hop, n, hz, rate) - phaseAt(s, a, n, hz, rate);
    d -= 2 * kPi * std::round(d / (2 * kPi));
    const double real = hz + d * rate / (2 * kPi * static_cast<double>(hop));
    return 1200 * std::log2(real / hz);
}

void everyFretInTune() {
    for (int rate : {44100, 48000}) {
        double worst = 0, shortest = 1e9;
        for (int s = 0; s < 6; ++s) {
            for (int f = 0; f <= 22; ++f) {
                const double hz = kOpen[s] * std::pow(2.0, f / 12.0);
                StringBank bank;
                bank.init(rate);
                bank.pluck(s, hz, 0.2f);
                Sound x(static_cast<std::size_t>(rate));
                renderInto([&](float* p, int n) { bank.process(p, n); }, x);
                worst = std::max(worst, std::fabs(centsOff(x, hz, rate)));
                const double top = peak(x);
                std::size_t last = 0;
                for (std::size_t i = 0; i < x.size(); ++i)
                    if (std::fabs(x[i]) > top * 0.1) last = i;
                shortest = std::min(shortest, static_cast<double>(last) / rate);
            }
        }
        check(worst < 1.0, "all 138 positions in tune at " + std::to_string(rate) +
                               " Hz (worst " + num(worst) + " cents)");
        check(shortest > 0.2, "every note rings (shortest stays above a tenth for " +
                                  num(shortest) + " s)");
    }
}

void lowStringsRingLonger() {
    double after[2];
    for (int i = 0; i < 2; ++i) {
        StringBank bank;
        bank.init(kRate);
        const int string = i == 0 ? 0 : 5;
        bank.pluck(string, kOpen[string] * (i == 0 ? 1 : 2), 0.2f);
        Sound s(static_cast<std::size_t>(2 * kRate));
        renderInto([&](float* p, int n) { bank.process(p, n); }, s);
        after[i] = rms(Sound(s.end() - 9600, s.end())) / rms(Sound(s.begin() + 2400, s.begin() + 12000));
    }
    check(after[0] > 2 * after[1], "low strings ring longer (" + num(after[0]) + " against " +
                                       num(after[1]) + " left after 2 s)");
}

void newNoteDoesNotClick() {
    StringBank bank;
    bank.init(kRate);
    bank.pluck(0, kOpen[0], 0.2f);
    Sound one(1);
    // Stop at a moment when the string is far from its rest position.
    for (int i = 0; i < kRate && (i < 2400 || std::fabs(one[0]) < 0.08f); ++i)
        bank.process(one.data(), 1);
    const double before = one[0];
    bank.pluck(0, kOpen[0] * 1.5, 0.0001f);  // almost silent: only the old note is heard
    bank.process(one.data(), 1);
    check(std::fabs(before) >= 0.08 && std::fabs(one[0] - before) < 0.1 * std::fabs(before),
          "a new note fades the old one out instead of cutting it (" + num(before) + " to " +
              num(one[0]) + ")");
}

double partial(const Sound& s, std::size_t from, double hz) {
    double re = 0, im = 0;
    const std::size_t n = 18000;
    for (std::size_t i = 0; i < n; ++i) {
        const double w = 0.5 - 0.5 * std::cos(2 * kPi * static_cast<double>(i) / static_cast<double>(n));
        re += w * s[from + i] * std::cos(2 * kPi * hz * static_cast<double>(i) / kRate);
        im += w * s[from + i] * std::sin(2 * kPi * hz * static_cast<double>(i) / kRate);
    }
    return 4 * std::sqrt(re * re + im * im) / static_cast<double>(n);
}
double midi(int note) { return 440.0 * std::pow(2.0, (note - 69) / 12.0); }

// The same playing with and without melody, chord and a second chord.
void chordsStandBesideTheMelody() {
    const double aMinor[5] = {midi(45), midi(52), midi(57), midi(60), midi(64)};
    const double fMajor[3] = {midi(41), midi(48), midi(53)};
    const auto play = [&](bool melody, bool chord, bool second) {
        StringBank bank;
        bank.init(kRate);
        Sound s(kRate);
        const std::size_t half = kBurst * 125;
        if (melody) bank.pluck(4, midi(71), 0.2f);
        if (chord) bank.strum(aMinor, 5, 0.11f);
        for (std::size_t i = 0; i < s.size(); i += kBurst) {
            if (i == half && second) bank.strum(fMajor, 3, 0.11f);
            bank.process(&s[i], static_cast<int>(std::min<std::size_t>(kBurst, s.size() - i)));
        }
        return s;
    };
    const Sound all = play(true, true, true), chords = play(false, true, true),
                melody = play(true, false, false), one = play(false, true, false);
    double most = 0;
    for (std::size_t i = 0; i < all.size(); ++i)
        most = std::max(most, std::fabs(static_cast<double>(all[i]) - chords[i] - melody[i]));
    check(most < 1e-5, "chords leave the melody note untouched");
    double weakest = 1e9;
    for (double hz : aMinor)
        weakest = std::min(weakest, partial(one, 4800, hz) / partial(one, 4800, hz * std::pow(2.0, 1 / 12.0)));
    check(weakest > 5, "a chord sounds all its notes (weakest " + num(weakest) + " times its surroundings)");
    // The silence before each note, by playing chords of one note more each time.
    std::size_t before = 0;
    bool climbs = true;
    for (int count = 2; count <= 5; ++count) {
        Sound s[2];
        for (int i = 0; i < 2; ++i) {
            StringBank bank;
            bank.init(kRate);
            bank.strum(aMinor, count - i, 0.11f);
            s[i].resize(9600);
            renderInto([&](float* p, int n) { bank.process(p, n); }, s[i]);
        }
        std::size_t start = 0;
        while (start < 9600 && s[0][start] == s[1][start]) ++start;
        climbs = climbs && start > before + 240 && start < before + 960;
        before = start;
    }
    check(climbs, "a chord is strummed from low to high (last note after " +
                      num(1000.0 * static_cast<double>(before) / kRate) + " ms)");
    double left = 0;
    for (int note : {57, 64}) left = std::max(left, partial(chords, 28800, midi(note)) / partial(one, 28800, midi(note)));
    check(left < 0.1, "a new chord ends the old one (" + num(left) + " left)");
}

// What a finger does on a ringing string.
void fingersOnTheString() {
    const double hz = midi(76);
    const auto play = [&](auto&& each) {  // one second in touch-screen steps
        StringBank bank;
        bank.init(kRate);
        bank.pluck(5, hz, 0.2f);
        Sound s(kRate);
        for (int i = 0; i * kBurst < kRate; ++i) {
            each(bank, i);
            bank.process(&s[static_cast<std::size_t>(i * kBurst)], kBurst);
        }
        return s;
    };
    const double whole = hz * std::pow(2.0, 2 / 12.0);
    const Sound still = play([](StringBank&, int) {});
    const Sound bent = play([&](StringBank& b, int i) {  // a whole tone in 0.2 s
        if (i >= 25 && i <= 75) b.bend(5, hz * std::pow(2.0, 2.0 * (i - 25) / 50 / 12));
    });
    const Sound later(bent.begin() + kRate / 2, bent.end());
    check(std::fabs(centsOff(later, whole, kRate)) < 2,
          "a bend lands on the pitch (" + num(centsOff(later, whole, kRate)) + " cents off)");
    const Sound wobble = play([&](StringBank& b, int i) {
        b.bend(5, hz * std::pow(2.0, 40 * std::sin(2 * kPi * 5.5 * i * kBurst / kRate) / 1200));
    });
    check(biggestStep(bent, 4800, kRate) < biggestStep(still, 4800, kRate) * 1.3 &&
              biggestStep(wobble, 4800, kRate) < biggestStep(still, 4800, kRate) * 1.3,
          "bend and vibrato do not crackle");
    const auto level = [](const Sound& s, std::size_t from) {
        return rms(Sound(s.begin() + static_cast<long>(from), s.begin() + static_cast<long>(from) + 4800));
    };
    check(level(wobble, 40000) > 0.5 * level(still, 40000), "vibrato does not eat the note");
    for (int string : {0, 5}) {
        StringBank bank;
        bank.init(kRate);
        bank.pluck(string, kOpen[string], 0.2f);
        Sound s(kRate);
        renderInto([&](float* p, int n) {
            if (p == &s[24000 / kBurst * kBurst]) bank.release(string);
            bank.process(p, n);
        }, s);
        check(level(s, 36000) < 0.01 * level(s, 18000) &&
                  biggestStep(s, 23800, 25000) <= biggestStep(s, 12000, 23800) * 1.1,
              "lifting the finger silences string " + std::to_string(string) + " without a click");
    }
}

void setUp(AudioEngine& e, const std::string& dir, ChainMode mode, bool cab) {
    e.setMode(mode);
    e.setCabBypassed(!cab);
    e.loadPlugins(dir);
    render(e, 0.5);  // plugins fade in when first switched on
}

// Level in octave bands, so a mere change of volume does not count.
std::vector<double> colour(const Sound& s) {
    std::vector<double> bands;
    double sum = 0;
    for (double centre = 110; centre < 7100; centre *= 2) {
        double energy = 0;
        for (int k = 0; k < 24; ++k) {
            const double hz = centre * std::pow(2.0, (k - 12) / 24.0);
            double re = 0, im = 0;
            for (std::size_t i = 0; i < 9600; ++i) {
                re += s[i] * std::cos(2 * kPi * hz * static_cast<double>(i) / kRate);
                im += s[i] * std::sin(2 * kPi * hz * static_cast<double>(i) / kRate);
            }
            energy += re * re + im * im;
        }
        bands.push_back(10 * std::log10(energy + 1e-9));
        sum += bands.back();
    }
    for (double& b : bands) b -= sum / static_cast<double>(bands.size());
    return bands;
}
double colourDistance(const Sound& a, const Sound& b) {
    const auto x = colour(a), y = colour(b);
    double most = 0;
    for (std::size_t i = 0; i < x.size(); ++i) most = std::max(most, std::fabs(x[i] - y[i]));
    return most;
}

void writeWav(const std::string& path, const Sound& s) {
    std::ofstream f(path, std::ios::binary);
    const auto u32 = [&](std::uint32_t v) { f.write(reinterpret_cast<char*>(&v), 4); };
    const auto u16 = [&](std::uint16_t v) { f.write(reinterpret_cast<char*>(&v), 2); };
    const auto bytes = static_cast<std::uint32_t>(s.size() * 2);
    f << "RIFF"; u32(36 + bytes); f << "WAVEfmt "; u32(16); u16(1); u16(1);
    u32(kRate); u32(kRate * 2); u16(2); u16(16); f << "data"; u32(bytes);
    for (float v : s) u16(static_cast<std::uint16_t>(static_cast<std::int16_t>(v * 32767)));
}

// Open strings, a strummed E minor, then a short run up the high string.
Sound demo(AudioEngine& e) {
    Sound all;
    const auto add = [&](double seconds) {
        const Sound s = render(e, seconds);
        all.insert(all.end(), s.begin(), s.end());
    };
    for (int s = 0; s < 6; ++s) { e.pluck(s, kOpen[s], 0.17f); add(0.35); }
    add(0.8);
    const int shape[6] = {0, 2, 2, 0, 0, 0};
    for (int s = 0; s < 6; ++s) {
        e.pluck(s, kOpen[s] * std::pow(2.0, shape[s] / 12.0), 0.17f);
        add(0.018);
    }
    add(2.0);
    for (int f : {0, 3, 5, 7, 10, 12, 15, 12}) {
        e.pluck(5, kOpen[5] * std::pow(2.0, f / 12.0), 0.17f);
        add(0.22);
    }
    add(1.2);
    return all;
}

void ampAndCabinetAreHeard(const std::string& dir, const std::string& wavDir) {
    struct Setting { const char* name; ChainMode mode; bool cab; };
    const Setting settings[3] = {{"acoustic", ChainMode::kDry, true},
                                 {"electric", ChainMode::kElectric, true},
                                 {"electric-no-cabinet", ChainMode::kElectric, false}};
    Sound chord[3];
    for (int i = 0; i < 3; ++i) {
        AudioEngine e;
        setUp(e, dir, settings[i].mode, settings[i].cab);
        const ChainStatus st = e.chainStatus();
        if (i == 0)
            check(st.ampLoaded && st.cabLoaded, "GxBlueAmp and GxUltraCab load " + st.error);
        check(peak(render(e, 0.5)) < 0.001, std::string(settings[i].name) + ": silent when nothing is played");
        for (int s = 0; s < 6; ++s) e.pluck(s, kOpen[s], 0.2f);
        chord[i] = render(e, 1.0);
        const double p = peak(chord[i]);
        check(p > 0.2 && p <= PluginChain::kLimiterCeiling + 1e-6,
              std::string(settings[i].name) + ": full strum is loud but never clips (peak " +
                  num(p) + ", rms " + num(rms(chord[i])) + ")");
        if (!wavDir.empty()) {
            AudioEngine d;
            setUp(d, dir, settings[i].mode, settings[i].cab);
            writeWav(wavDir + "/" + settings[i].name + ".wav", demo(d));
        }
    }
    const double ampDb = colourDistance(chord[0], chord[1]);
    const double cabDb = colourDistance(chord[1], chord[2]);
    check(ampDb > 3, "Electric has another tone than Acoustic (" + num(ampDb) + " dB in a band)");
    check(cabDb > 3, "the cabinet changes the tone (" + num(cabDb) + " dB in a band)");
    const double loud = 20 * std::log10(rms(chord[1]) / rms(chord[0]));
    check(std::fabs(loud) < 4, "Electric and Acoustic are about as loud (" + num(loud) + " dB apart)");
}

void knobsWork(const std::string& dir) {
    for (const std::string knob : {"VOLUME", "TONE", "MASTER"}) {
        Sound s[2];
        for (int i = 0; i < 2; ++i) {
            AudioEngine e;
            setUp(e, dir, ChainMode::kElectric, true);
            e.setAmpParam(knob, i == 0 ? 0.2f : 0.9f);
            render(e, 0.5);
            e.pluck(1, kOpen[1], 0.2f);
            s[i] = render(e, 1.0);
        }
        const double change = knob == "TONE" ? colourDistance(s[0], s[1])
                                             : 20 * std::log10(rms(s[1]) / rms(s[0]));
        check(change > 2, "the amp's " + knob + " knob works (" + num(change) + " dB)");
    }
}

void harderIsLouder(const std::string& dir) {
    for (ChainMode mode : {ChainMode::kDry, ChainMode::kElectric}) {
        double level[2];
        for (int i = 0; i < 2; ++i) {
            AudioEngine e;
            setUp(e, dir, mode, true);
            e.pluck(4, midi(69), i == 0 ? 0.2f : 0.35f);
            level[i] = rms(render(e, 0.4));
        }
        const double db = 20 * std::log10(level[1] / level[0]);
        check(db > 2, std::string(mode == ChainMode::kDry ? "acoustic" : "electric") +
                          ": a pulled string is louder (" + num(db) + " dB)");
    }
}

void switchingDoesNotClick(const std::string& dir) {
    // The same strum without and with switching; a cut shows as a larger step.
    double steady = 0, switching = 0;
    for (int run = 0; run < 4; ++run) {
        AudioEngine e;
        setUp(e, dir, run == 1 ? ChainMode::kDry : ChainMode::kElectric, run != 2);
        for (int s = 0; s < 6; ++s) e.pluck(s, kOpen[s], 0.2f);
        render(e, 0.3);
        Sound all;
        for (int i = 0; i < 60; ++i) {
            if (run == 3 && i % 2 == 0) e.setMode(i % 4 ? ChainMode::kElectric : ChainMode::kDry);
            if (run == 3 && i % 2 == 1) e.setCabBypassed(i % 4 == 1);
            const Sound s = render(e, 0.017);
            all.insert(all.end(), s.begin(), s.end());
        }
        double& most = run == 3 ? switching : steady;
        most = std::max(most, biggestStep(all, 0, all.size()));
    }
    check(switching < steady * 1.3, "switching sounds while playing does not click (" +
                                        num(switching) + " vs " + num(steady) + ")");
}

void audioThreadNeverAllocates(const std::string& dir) {
    AudioEngine e;
    setUp(e, dir, ChainMode::kElectric, true);
    Sound buffer(kBurst);
    g_allocs = 0;
    g_forbidAlloc = true;
    for (int i = 0; i < 2000; ++i) {
        e.pluck(i % 6, kOpen[i % 6] * (1 + i % 3), 0.2f);
        e.bend(i % 6, kOpen[i % 6] * (1 + 0.001 * (i % 60)));
        if (i % 11 == 0) e.release(i % 6);
        if (i % 7 == 0) e.strum(kOpen, 3 + i % 4, 0.11f);
        if (i % 50 == 0) e.setAmpParam("TONE", static_cast<float>(i % 100) / 100);
        if (i % 70 == 0) e.setMode(i % 140 ? ChainMode::kElectric : ChainMode::kDry);
        e.render(buffer.data(), kBurst);
    }
    g_forbidAlloc = false;
    check(g_allocs == 0, "playing allocates no memory (" + std::to_string(g_allocs) + ")");
}

void missingPluginsAreNamed() {
    AudioEngine e;
    setUp(e, "/nonexistent", ChainMode::kElectric, true);
    const std::string error = e.chainStatus().error;
    check(error.find("GxBlueAmp") != std::string::npos &&
              error.find("GxUltraCab") != std::string::npos,
          "missing plugins are named");
    e.pluck(0, kOpen[0], 0.2f);
    check(peak(render(e, 0.2)) > 0.1, "without plugins the string still sounds");
}
}  // namespace

int main(int argc, char** argv) {
    if (argc < 2) return 2;
    const std::string dir = argv[1];
    missingPluginsAreNamed();  // first: the plugin host keeps what it has loaded
    everyFretInTune();
    lowStringsRingLonger();
    newNoteDoesNotClick();
    chordsStandBesideTheMelody();
    fingersOnTheString();
    ampAndCabinetAreHeard(dir, argc > 2 ? argv[2] : "");
    knobsWork(dir);
    harderIsLouder(dir);
    switchingDoesNotClick(dir);
    audioThreadNeverAllocates(dir);
    std::printf("%s\n", g_failed == 0 ? "ALL PASSED" : "SOME FAILED");
    return g_failed == 0 ? 0 : 1;
}
