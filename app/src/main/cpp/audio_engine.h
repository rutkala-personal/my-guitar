// Audio engine: strings -> plugin chain -> Oboe output stream.
//
// Threads:
//  - control (one Kotlin executor): loadPlugins, start, stop, refresh. May
//    block; guarded by controlMutex_ against Oboe's error thread.
//  - UI: pluck, bend, release, strum, setMode, setCabBypassed, setAmpParam. Never blocks.
//  - audio: render. No lock, no allocation, no file access.
#pragma once

#include <array>
#include <atomic>
#include <cstddef>
#include <memory>
#include <mutex>
#include <string>

#ifdef __ANDROID__
#include <oboe/Oboe.h>
#endif

#include "karplus_strong.h"
#include "lv2_host.h"
#include "plugin_chain.h"

namespace myguitar {

#ifdef __ANDROID__
class AudioEngine : public oboe::AudioStreamDataCallback,
                    public oboe::AudioStreamErrorCallback {
#else
class AudioEngine {
#endif
public:
    AudioEngine();
    ~AudioEngine();

    // Folder with the *.lv2 bundles. True when amp and cabinet both loaded.
    bool loadPlugins(const std::string& pluginDir);
    bool start();
    void stop();
    // Reopens a stream that was lost and re-reads the measured latency.
    void refresh();

    void pluck(int stringIndex, double frequencyHz, float velocity);
    // The finger pulls the ringing string to this pitch.
    void bend(int stringIndex, double frequencyHz);
    // The finger leaves the string, which dies away quickly.
    void release(int stringIndex);
    // One chord, lowest note first; at most StringBank::kChordVoices notes.
    void strum(const double* frequenciesHz, int count, float velocity);
    void setMode(ChainMode mode) { chain_.setMode(mode); }
    void setCabBypassed(bool bypassed) { chain_.setCabBypassed(bypassed); }
    void setAmpParam(const std::string& symbol, float value);

    bool isRunning() const { return running_.load(); }
    int xrunCount() const { return xruns_.load(); }
    int latencyMs() const { return latencyMs_.load(); }  // 0 = not measured
    ChainStatus chainStatus() const { return chain_.status(); }
    std::string error() const;

    // Audio thread on Android; called directly by the native tests.
    void render(float* out, int numFrames);

#ifdef __ANDROID__
    oboe::DataCallbackResult onAudioReady(oboe::AudioStream* stream,
                                          void* audioData,
                                          int32_t numFrames) override;
    void onErrorAfterClose(oboe::AudioStream* stream,
                           oboe::Result error) override;
#endif

private:
    enum class Action { kPluck, kBend, kRelease, kStrum };
    struct Touch {
        Action action = Action::kPluck;
        int stringIndex = 0;  // not used by kStrum
        int count = 0;
        std::array<double, StringBank::kChordVoices> frequenciesHz{};
        float velocity = 0.0f;
    };
    static constexpr std::size_t kQueueSize = 256;  // power of 2

    void enqueue(const Touch& touch);
    void applyTouches();
    bool instantiatePlugins(int sampleRate);
    void prepare(int sampleRate);
    void setError(const std::string& message);
#ifdef __ANDROID__
    bool openLocked();
    void closeLocked();
#endif

    StringBank strings_;
    PluginChain chain_;
    Lv2Host* host_ = nullptr;
    std::unique_ptr<Lv2Plugin> amp_;
    std::unique_ptr<Lv2Plugin> cab_;
    std::string pluginDir_;
    int preparedRate_ = 0;

    std::mutex controlMutex_;
    bool wantRunning_ = false;
    std::atomic<bool> running_{false};
    std::atomic<int> xruns_{0};
    std::atomic<int> latencyMs_{0};
    mutable std::mutex errorMutex_;
    std::string error_;

    // Amp knobs: Volume, Tone, Master. Kept here so they survive a reload.
    static constexpr std::array<const char*, 3> kAmpKnobs{"VOLUME", "TONE",
                                                          "MASTER"};
    std::array<std::atomic<float>, 3> knobs_{0.5f, 0.5f, 0.5f};
    std::atomic<bool> knobsChanged_{true};

    // One producer (UI thread), one consumer (audio thread).
    std::array<Touch, kQueueSize> queue_{};
    std::atomic<std::size_t> queueWrite_{0};
    std::atomic<std::size_t> queueRead_{0};
#ifdef __ANDROID__
    std::shared_ptr<oboe::AudioStream> stream_;
    std::unique_ptr<oboe::LatencyTuner> tuner_;
#endif
};

}  // namespace myguitar
