#include "audio_engine.h"

#include <algorithm>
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
    if (stringIndex < 0) return;
    Pluck p;
    p.stringIndex = stringIndex;
    p.count = 1;
    p.frequenciesHz[0] = frequencyHz;
    p.velocity = velocity;
    enqueue(p);
}

void AudioEngine::strum(const double* frequenciesHz, int count, float velocity) {
    Pluck p;
    p.stringIndex = kChord;
    p.count = std::clamp(count, 0, StringBank::kChordVoices);
    std::copy(frequenciesHz, frequenciesHz + p.count, p.frequenciesHz.begin());
    p.velocity = velocity;
    enqueue(p);
}

void AudioEngine::enqueue(const Pluck& pluck) {
    const std::size_t write = queueWrite_.load(std::memory_order_relaxed);
    const std::size_t next = (write + 1) & (kQueueSize - 1);
    if (next == queueRead_.load(std::memory_order_acquire)) return;  // full
    queue_[write] = pluck;
    queueWrite_.store(next, std::memory_order_release);
}

void AudioEngine::applyPlucks() {
    std::size_t read = queueRead_.load(std::memory_order_relaxed);
    const std::size_t write = queueWrite_.load(std::memory_order_acquire);
    while (read != write) {
        const Pluck& p = queue_[read];
        if (p.stringIndex == kChord) {
            strings_.strum(p.frequenciesHz.data(), p.count, p.velocity);
        } else {
            strings_.pluck(p.stringIndex, p.frequenciesHz[0], p.velocity);
        }
        read = (read + 1) & (kQueueSize - 1);
    }
    queueRead_.store(read, std::memory_order_release);
}

void AudioEngine::render(float* out, int numFrames) {
    if (knobsChanged_.exchange(false) && amp_) {
        for (std::size_t i = 0; i < kAmpKnobs.size(); ++i) {
            amp_->setParam(kAmpKnobs[i], knobs_[i].load());
        }
    }
    applyPlucks();
    strings_.process(out, numFrames);
    chain_.process(out, numFrames);
}

}  // namespace myguitar
