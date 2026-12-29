// Plugin chain: dry -> amp -> cabinet -> limiter.
// Amp and cabinet are real LV2 plugins. When one is missing the chain passes
// the signal through for that slot and says so in status(); it never fakes it.
#pragma once

#include <atomic>
#include <mutex>
#include <string>
#include <vector>

#include "lv2_host.h"

namespace myguitar {

enum class ChainMode { kDry, kElectric };

struct ChainStatus {
    ChainMode mode = ChainMode::kDry;
    bool ampLoaded = false;
    bool cabLoaded = false;
    std::string error;  // why a plugin is missing; empty when both are there
};

class PluginChain {
public:
    // Levels measured with the real plugins at their default knobs
    // (tests/native): one pluck stays below the limiter in both modes and
    // Electric is about as loud as Acoustic.
    static constexpr float kDryGain = 1.7f;
    static constexpr float kPreAmpGain = 1.0f;
    static constexpr float kElectricGain = 1.0f;
    static constexpr float kNoCabGain = 1.0f;
    static constexpr float kLimiterCeiling = 0.89125094f;  // -1 dBFS
    static constexpr float kLimiterReleaseSec = 0.050f;
    static constexpr float kSwitchSec = 0.010f;  // crossfade, so no click

    void init(int sampleRate);  // allocates; only while stopped
    void setMode(ChainMode mode) { mode_.store(mode); }
    ChainMode mode() const { return mode_.load(); }
    void setCabBypassed(bool bypassed) { cabBypassed_.store(bypassed); }
    bool cabBypassed() const { return cabBypassed_.load(); }

    // Only while stopped. nullptr empties the slot.
    void setAmp(Lv2Plugin* amp) { amp_ = amp; }
    void setCab(Lv2Plugin* cab) { cab_ = cab; }
    void setLoadError(const std::string& error);

    // Audio thread: n mono samples in place, no lock, no allocation.
    void process(float* data, int n);
    ChainStatus status() const;

private:
    static constexpr int kBlock = 256;
    void processBlock(float* data, int n);
    void applyLimiter(float* data, int n);

    std::atomic<ChainMode> mode_{ChainMode::kDry};
    std::atomic<bool> cabBypassed_{false};
    std::atomic<Lv2Plugin*> amp_{nullptr};  // owned by AudioEngine
    std::atomic<Lv2Plugin*> cab_{nullptr};
    std::vector<float> wet_;
    std::vector<float> cabWet_;
    float electricMix_ = 0.0f;  // where the crossfades are now, 0..1
    float cabMix_ = 1.0f;
    float mixStep_ = 0.002f;
    float limiterGain_ = 1.0f;
    float limiterRelease_ = 0.9996f;
    mutable std::mutex errorMutex_;
    std::string loadError_;
};

}  // namespace myguitar
