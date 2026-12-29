#include "plugin_chain.h"

#include <algorithm>
#include <cmath>

namespace myguitar {
namespace {
float approach(float now, float target, float step) {
    return now < target ? std::min(target, now + step)
                        : std::max(target, now - step);
}
}  // namespace

void PluginChain::init(int sampleRate) {
    const float rate = static_cast<float>(sampleRate > 0 ? sampleRate : 48000);
    wet_.assign(kBlock, 0.0f);
    cabWet_.assign(kBlock, 0.0f);
    electricMix_ = mode_.load() == ChainMode::kElectric ? 1.0f : 0.0f;
    cabMix_ = cabBypassed_.load() ? 0.0f : 1.0f;
    mixStep_ = 1.0f / (kSwitchSec * rate);
    limiterGain_ = 1.0f;
    limiterRelease_ = std::exp(-1.0f / (kLimiterReleaseSec * rate));
}

void PluginChain::setLoadError(const std::string& error) {
    std::lock_guard<std::mutex> lock(errorMutex_);
    loadError_ = error;
}

void PluginChain::applyLimiter(float* data, int n) {
    // Immediate attack, no make-up gain: nothing passes the ceiling and
    // everything below it is left alone.
    for (int i = 0; i < n; ++i) {
        const float x = data[i];
        if (!std::isfinite(x)) {
            data[i] = 0.0f;
            continue;
        }
        const float level = std::fabs(x);
        const float target =
            level > kLimiterCeiling ? kLimiterCeiling / level : 1.0f;
        limiterGain_ = target < limiterGain_
                           ? target
                           : target + limiterRelease_ * (limiterGain_ - target);
        data[i] = x * std::min(limiterGain_, target);
    }
}

void PluginChain::process(float* data, int n) {
    if (wet_.empty()) {
        std::fill(data, data + n, 0.0f);
        return;
    }
    for (int done = 0; done < n; done += kBlock) {
        processBlock(data + done, std::min(kBlock, n - done));
    }
    applyLimiter(data, n);
}

void PluginChain::processBlock(float* data, int n) {
    Lv2Plugin* amp = amp_.load();
    Lv2Plugin* cab = cab_.load();
    const float electric = mode_.load() == ChainMode::kElectric ? 1.0f : 0.0f;
    const float cabOn = cabBypassed_.load() ? 0.0f : 1.0f;

    // With no amp there is no electric sound: stay dry, status() says why.
    if (amp == nullptr) {
        for (int i = 0; i < n; ++i) data[i] *= kDryGain;
        return;
    }

    // Both plugins always run, so a switch starts from their real state.
    for (int i = 0; i < n; ++i) wet_[i] = data[i] * kPreAmpGain;
    amp->process(wet_.data(), n);
    std::copy(wet_.begin(), wet_.begin() + n, cabWet_.begin());
    if (cab != nullptr) cab->process(cabWet_.data(), n);

    for (int i = 0; i < n; ++i) {
        cabMix_ = approach(cabMix_, cabOn, mixStep_);
        electricMix_ = approach(electricMix_, electric, mixStep_);
        const float bare = wet_[i] * kNoCabGain;
        const float boxed = cab != nullptr ? cabWet_[i] * kElectricGain : bare;
        const float wet = bare + cabMix_ * (boxed - bare);
        const float dry = data[i] * kDryGain;
        data[i] = dry + electricMix_ * (wet - dry);
    }
}

ChainStatus PluginChain::status() const {
    ChainStatus s;
    s.mode = mode_.load();
    s.ampLoaded = amp_.load() != nullptr;
    s.cabLoaded = cab_.load() != nullptr;
    if (!s.ampLoaded || !s.cabLoaded) {
        std::lock_guard<std::mutex> lock(errorMutex_);
        s.error = loadError_;
    }
    return s;
}

}  // namespace myguitar
