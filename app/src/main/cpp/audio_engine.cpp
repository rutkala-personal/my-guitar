#include "audio_engine.h"

#include <algorithm>
#include <cstdint>
#ifdef __SSE2__
#include <immintrin.h>
#endif
#include <cmath>

#ifdef __ANDROID__
#include <android/log.h>
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, "my-guitar", __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, "my-guitar", __VA_ARGS__)
#else
#define LOGI(...) ((void)0)
#define LOGE(...) ((void)0)
#endif

namespace myguitar {

AudioEngine::AudioEngine() { prepare(48000); }

AudioEngine::~AudioEngine() {
    stop();
    chain_.setAmp(nullptr);
    chain_.setCab(nullptr);
}

void AudioEngine::setError(const std::string& message) {
    std::lock_guard<std::mutex> lock(errorMutex_);
    error_ = message;
}

std::string AudioEngine::error() const {
    std::lock_guard<std::mutex> lock(errorMutex_);
    return error_;
}

// Only while no stream runs: allocates and rebuilds the plugins.
void AudioEngine::prepare(int sampleRate) {
    strings_.init(sampleRate);
    chain_.init(sampleRate);
    if (!pluginDir_.empty() && preparedRate_ != sampleRate) {
        instantiatePlugins(sampleRate);
    }
    preparedRate_ = sampleRate;
}

bool AudioEngine::instantiatePlugins(int sampleRate) {
    chain_.setAmp(nullptr);
    chain_.setCab(nullptr);
    amp_.reset();
    cab_.reset();

    if (host_ == nullptr) host_ = createLv2Host();
    host_->scan({pluginDir_});

    std::string missing;
    const auto load = [&](const char* uri, const char* name) {
        std::unique_ptr<Lv2Plugin> plugin(host_->instantiate(uri, sampleRate));
        if (plugin) {
            // Despite its name this port is lv2:enabled: 1 switches the
            // effect ON, 0 passes the input through untouched.
            plugin->setParam("BYPASS", 1.0f);
            LOGI("Loaded %s", name);
        } else {
            if (!missing.empty()) missing += "; ";
            missing += std::string(name) + ": " + host_->lastError();
            LOGE("Missing %s: %s", name, host_->lastError().c_str());
        }
        return plugin;
    };
    amp_ = load(kGxBlueAmpUri, "GxBlueAmp");
    cab_ = load(kGxUltraCabUri, "GxUltraCab");
    chain_.setLoadError(missing);
    chain_.setAmp(amp_.get());
    chain_.setCab(cab_.get());
    knobsChanged_.store(true);
    return amp_ && cab_;
}

bool AudioEngine::loadPlugins(const std::string& pluginDir) {
    std::lock_guard<std::mutex> lock(controlMutex_);
    if (running_.load()) return amp_ && cab_;
    pluginDir_ = pluginDir;
    return instantiatePlugins(preparedRate_);
}

void AudioEngine::setAmpParam(const std::string& symbol, float value) {
    for (std::size_t i = 0; i < kAmpKnobs.size(); ++i) {
        if (symbol == kAmpKnobs[i]) {
            knobs_[i].store(std::clamp(value, 0.0f, 1.0f));
            knobsChanged_.store(true);
        }
    }
}

bool AudioEngine::start() {
#ifdef __ANDROID__
    std::lock_guard<std::mutex> lock(controlMutex_);
    wantRunning_ = true;
    return stream_ != nullptr || openLocked();
#else
    setError("Sound output exists only on Android");
    return false;
#endif
}

void AudioEngine::stop() {
    std::lock_guard<std::mutex> lock(controlMutex_);
    wantRunning_ = false;
#ifdef __ANDROID__
    closeLocked();
#endif
}

void AudioEngine::refresh() {
#ifdef __ANDROID__
    std::lock_guard<std::mutex> lock(controlMutex_);
    if (!wantRunning_) return;
    if (!stream_) {
        openLocked();
        return;
    }
    const auto latency = stream_->calculateLatencyMillis();
    if (latency.error() == oboe::Result::OK && latency.value() > 0) {
        latencyMs_.store(static_cast<int>(std::lround(latency.value())));
    }
#endif
}

#ifdef __ANDROID__
bool AudioEngine::openLocked() {
    // Oboe falls back from Exclusive to Shared by itself.
    oboe::AudioStreamBuilder builder;
    builder.setDirection(oboe::Direction::Output)
        ->setPerformanceMode(oboe::PerformanceMode::LowLatency)
        ->setSharingMode(oboe::SharingMode::Exclusive)
        ->setUsage(oboe::Usage::Media)
        ->setContentType(oboe::ContentType::Music)
        ->setChannelCount(1)
        ->setFormat(oboe::AudioFormat::Float)
        ->setFormatConversionAllowed(true)
        ->setChannelConversionAllowed(true)
        ->setDataCallback(this)
        ->setErrorCallback(this);
    oboe::Result result = builder.openStream(stream_);
    if (result != oboe::Result::OK) {
        setError(std::string("Sound could not start: ") +
                 oboe::convertToText(result));
        LOGE("openStream: %s", oboe::convertToText(result));
        stream_.reset();
        return false;
    }

    prepare(stream_->getSampleRate());
    queueRead_.store(queueWrite_.load());  // touches made while silent
    xruns_.store(0);
    latencyMs_.store(0);
    // Starts at two bursts and grows only when the phone cannot keep up.
    tuner_ = std::make_unique<oboe::LatencyTuner>(*stream_);

    result = stream_->requestStart();
    if (result != oboe::Result::OK) {
        setError(std::string("Sound could not start: ") +
                 oboe::convertToText(result));
        LOGE("requestStart: %s", oboe::convertToText(result));
        closeLocked();
        return false;
    }
    setError("");
    running_.store(true);
    LOGI("Audio started: %d Hz, burst %d, %s", stream_->getSampleRate(),
         stream_->getFramesPerBurst(),
         stream_->getSharingMode() == oboe::SharingMode::Exclusive
             ? "exclusive"
             : "shared");
    return true;
}

void AudioEngine::closeLocked() {
    running_.store(false);
    if (!stream_) return;
    stream_->stop();  // waits, so the callback is done before anything is freed
    stream_->close();
    stream_.reset();
    tuner_.reset();
}

oboe::DataCallbackResult AudioEngine::onAudioReady(oboe::AudioStream* stream,
                                                   void* audioData,
                                                   int32_t numFrames) {
    render(static_cast<float*>(audioData), numFrames);
    if (tuner_) tuner_->tune();
    const auto xruns = stream->getXRunCount();
    if (xruns.error() == oboe::Result::OK) xruns_.store(xruns.value());
    return oboe::DataCallbackResult::Continue;
}

// Headphones pulled out, Bluetooth switched: Oboe has closed the stream.
// Open a new one on whatever output the phone uses now.
void AudioEngine::onErrorAfterClose(oboe::AudioStream* stream,
                                    oboe::Result error) {
    LOGI("Stream lost: %s", oboe::convertToText(error));
    std::lock_guard<std::mutex> lock(controlMutex_);
    if (stream_.get() != stream) return;  // already replaced or stopped
    running_.store(false);
    stream_.reset();
    tuner_.reset();
    if (wantRunning_) openLocked();
}
#endif

void AudioEngine::pluck(int stringIndex, double frequencyHz, float velocity) {
    enqueue(Touch{Action::kPluck, stringIndex, 1, {frequencyHz}, velocity});
}

void AudioEngine::bend(int stringIndex, double frequencyHz) {
    enqueue(Touch{Action::kBend, stringIndex, 1, {frequencyHz}, 0.0f});
}

void AudioEngine::release(int stringIndex) {
    enqueue(Touch{Action::kRelease, stringIndex, 0, {}, 0.0f});
}

void AudioEngine::strum(const double* frequenciesHz, int count, float velocity) {
    Touch t{Action::kStrum, 0, std::clamp(count, 0, StringBank::kChordVoices), {}, velocity};
    std::copy(frequenciesHz, frequenciesHz + t.count, t.frequenciesHz.begin());
    enqueue(t);
}

void AudioEngine::enqueue(const Touch& touch) {
    const std::size_t write = queueWrite_.load(std::memory_order_relaxed);
    const std::size_t next = (write + 1) & (kQueueSize - 1);
    if (next == queueRead_.load(std::memory_order_acquire)) return;  // full
    queue_[write] = touch;
    queueWrite_.store(next, std::memory_order_release);
}

void AudioEngine::applyTouches() {
    std::size_t read = queueRead_.load(std::memory_order_relaxed);
    const std::size_t write = queueWrite_.load(std::memory_order_acquire);
    while (read != write) {
        const Touch& t = queue_[read];
        switch (t.action) {
            case Action::kPluck:
                strings_.pluck(t.stringIndex, t.frequenciesHz[0], t.velocity);
                break;
            case Action::kBend:
                strings_.bend(t.stringIndex, t.frequenciesHz[0]);
                break;
            case Action::kRelease:
                strings_.release(t.stringIndex);
                break;
            case Action::kStrum:
                strings_.strum(t.frequenciesHz.data(), t.count, t.velocity);
                break;
        }
        read = (read + 1) & (kQueueSize - 1);
    }
    queueRead_.store(read, std::memory_order_release);
}

// Fading filters end in numbers so small that some processors handle them many
// times slower. The audio thread treats them as zero.
static void flushTinyNumbers() {
#if defined(__aarch64__)
    std::uint64_t fpcr;
    asm volatile("mrs %0, fpcr" : "=r"(fpcr));
    asm volatile("msr fpcr, %0" : : "r"(fpcr | (std::uint64_t{1} << 24)));
#elif defined(__SSE2__)
    _mm_setcsr(_mm_getcsr() | 0x8040);
#endif
}

void AudioEngine::render(float* out, int numFrames) {
    flushTinyNumbers();
    if (knobsChanged_.exchange(false) && amp_) {
        for (std::size_t i = 0; i < kAmpKnobs.size(); ++i) {
            amp_->setParam(kAmpKnobs[i], knobs_[i].load());
        }
    }
    applyTouches();
    strings_.process(out, numFrames);
    chain_.process(out, numFrames);
}

}  // namespace myguitar
