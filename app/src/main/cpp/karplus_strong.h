// Plucked string: the DRY source only. The amp and cabinet are LV2 plugins
// (see lv2_host.h); this file must not grow an "electric" waveshaper.
//
// Extended Karplus-Strong: a delay line, a gentle low-pass (high partials die
// first, as on a real string) and a read position between two samples, solved
// for the exact period, so every fret is in tune and a bend glides. The loop
// gain comes from a wanted ring time instead of a fixed factor, so high notes
// ring too.
#pragma once

#include <cstddef>
#include <vector>

namespace myguitar {

class PluckedString {
public:
    static constexpr double kMinFrequencyHz = 60.0;
    // Peak of the hardest pluck before the amp.
    static constexpr float kMaxPluckVelocity = 0.4f;

    // Allocates. Call off the audio thread, or while the stream is stopped.
    void init(int sampleRate, unsigned int seed);
    // Audio thread: no allocation. A new pluck replaces the ringing note; what
    // the old note still held fades out over a few milliseconds (no click).
    void pluck(double frequencyHz, float velocity);
    // Audio thread: moves the ringing note to this pitch, without a new pluck.
    void bend(double frequencyHz);
    // Audio thread: the finger lifts and the string dies away quickly.
    void release();
    // Audio thread: ends the note at once, with the same short fade.
    void mute();
    // Adds n samples into out.
    void process(float* out, int n);
    bool isActive() const { return active_ || tail_ != 0.0f; }

    // Seconds until the note has fallen by 60 dB.
    static double ringSeconds(double frequencyHz);

private:
    double delayFor(double frequencyHz) const;
    void setDelay(double delay);
    void tune(double frequencyHz);
    void excite(float velocity);
    float nextNoise();

    std::vector<float> line_;
    std::vector<float> burst_;
    int sampleRate_ = 48000;
    std::size_t write_ = 0;
    std::size_t whole_ = 2;    // delay_ = whole_ + a part covered by taps_
    double delay_ = 2.0;
    double delayTarget_ = 2.0;
    float taps_[4] = {0.0f, 1.0f, 0.0f, 0.0f};
    double glideCoeff_ = 0.0;
    double frequencyHz_ = 110.0;
    float loopGain_ = 0.0f;
    float loopGainTarget_ = 0.0f;
    float gainCoeff_ = 0.0f;
    float damp_ = 0.0f;       // low-pass: (1-damp)*x[n] + damp*x[n-1]
    float lpPrev_ = 0.0f;
    float lastOut_ = 0.0f;
    float tail_ = 0.0f;
    float tailCoeff_ = 0.0f;
    std::size_t quiet_ = 0;
    bool active_ = false;
    unsigned int seed_ = 1u;
};

// Six strings, string 0 is the low E, and one chord beside them. The chord has
// its own voices, so it never cuts a melody note off; a new chord replaces it.
class StringBank {
public:
    static constexpr int kNumStrings = 6;
    static constexpr int kChordVoices = 6;
    void init(int sampleRate);  // allocates and silences
    void pluck(int stringIndex, double frequencyHz, float velocity);
    void bend(int stringIndex, double frequencyHz);
    void release(int stringIndex);
    // Plays the notes one after another, kStrumSeconds apart.
    void strum(const double* frequenciesHz, int count, float velocity);
    void process(float* out, int n);  // overwrites out

private:
    static constexpr double kStrumSeconds = 0.009;
    struct Waiting {
        int frames = -1;  // until the note starts; -1 = nothing waits
        double frequencyHz = 0.0;
        float velocity = 0.0f;
    };
    PluckedString strings_[kNumStrings];
    PluckedString chord_[kChordVoices];
    Waiting waiting_[kChordVoices];
    int sampleRate_ = 48000;
};

}  // namespace myguitar
