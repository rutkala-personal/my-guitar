// JNI side of AudioEngine.kt. Thin: the engine owns all state.
#include <jni.h>

#include <algorithm>
#include <string>

#include "audio_engine.h"

namespace {
myguitar::AudioEngine& engine() {
    static myguitar::AudioEngine instance;
    return instance;
}

std::string toString(JNIEnv* env, jstring text) {
    if (text == nullptr) return {};
    const char* chars = env->GetStringUTFChars(text, nullptr);
    if (chars == nullptr) return {};
    std::string result(chars);
    env->ReleaseStringUTFChars(text, chars);
    return result;
}
}  // namespace

#define JNI(type, name) \
    extern "C" JNIEXPORT type JNICALL Java_com_myguitar_app_AudioEngine_##name

JNI(jboolean, nativeLoadPlugins)(JNIEnv* env, jobject, jstring dir) {
    return engine().loadPlugins(toString(env, dir));
}
JNI(jboolean, nativeStart)(JNIEnv*, jobject) { return engine().start(); }
JNI(void, nativeStop)(JNIEnv*, jobject) { engine().stop(); }
JNI(void, nativeRefresh)(JNIEnv*, jobject) { engine().refresh(); }
JNI(void, nativePluck)(JNIEnv*, jobject, jint string, jdouble hz, jfloat velocity) {
    engine().pluck(string, hz, velocity);
}
JNI(void, nativeBend)(JNIEnv*, jobject, jint string, jdouble hz) {
    engine().bend(string, hz);
}
JNI(void, nativeRelease)(JNIEnv*, jobject, jint string) { engine().release(string); }
JNI(void, nativeStrum)(JNIEnv* env, jobject, jdoubleArray notes, jfloat velocity) {
    jdouble hz[myguitar::StringBank::kChordVoices];
    const jint count =
        std::min<jint>(env->GetArrayLength(notes), myguitar::StringBank::kChordVoices);
    env->GetDoubleArrayRegion(notes, 0, count, hz);
    engine().strum(hz, count, velocity);
}
JNI(void, nativeSetElectric)(JNIEnv*, jobject, jboolean on) {
    engine().setMode(on ? myguitar::ChainMode::kElectric
                        : myguitar::ChainMode::kDry);
}
JNI(void, nativeSetCabinet)(JNIEnv*, jobject, jboolean on) {
    engine().setCabBypassed(!on);
}
JNI(void, nativeSetAmpParam)(JNIEnv* env, jobject, jstring symbol, jfloat value) {
    engine().setAmpParam(toString(env, symbol), value);
}
JNI(jboolean, nativeIsRunning)(JNIEnv*, jobject) { return engine().isRunning(); }
JNI(jint, nativeXrunCount)(JNIEnv*, jobject) { return engine().xrunCount(); }
JNI(jint, nativeLatencyMs)(JNIEnv*, jobject) { return engine().latencyMs(); }
JNI(jstring, nativeError)(JNIEnv* env, jobject) {
    return env->NewStringUTF(engine().error().c_str());
}
JNI(jstring, nativeMissing)(JNIEnv* env, jobject) {
    return env->NewStringUTF(engine().chainStatus().error.c_str());
}
