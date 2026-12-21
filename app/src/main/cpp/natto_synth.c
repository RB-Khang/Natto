// Natto's synth: TinySoundFont (tsf.h, MIT, vendored in tsf/, copied from Miso) behind a thin
// JNI layer. Two soundfonts, one synth each: the piano (channel 0) and the band (band.sf2, one
// channel per instrument, presets set from Kotlin). All timing and routing lives in Kotlin (core
// PhrasePlayer, NativeSynth); this file maps one call to one TSF call and renders a block.
//
// The handle is a tsf* as jlong. Every entry point checks it and the buffer bounds and logs
// instead of crashing: a native fault (SIGSEGV) can't be caught by the app.

#include <android/log.h>
#include <jni.h>
#include <stdint.h>
#include <string.h>

#define TSF_IMPLEMENTATION
#include "tsf/tsf.h"

#define F(h) ((tsf*)(intptr_t)(h))
#define LOGW(...) __android_log_print(ANDROID_LOG_WARN, "natto_synth", __VA_ARGS__)

JNIEXPORT jlong JNICALL Java_dev_natto_app_audio_Tsf_load(JNIEnv* env, jobject thiz, jstring path, jint sampleRate, jfloat gainDb) {
    if (!path || sampleRate <= 0) { LOGW("load: bad args"); return 0; }
    const char* p = (*env)->GetStringUTFChars(env, path, NULL);
    if (!p) return 0;
    tsf* f = tsf_load_filename(p);
    if (!f) LOGW("load: can't read %s", p);
    (*env)->ReleaseStringUTFChars(env, path, p);
    if (!f) return 0;
    tsf_set_output(f, TSF_STEREO_INTERLEAVED, sampleRate, gainDb);
    tsf_set_max_voices(f, 64);                 // pre-allocated: the audio thread never allocates
    tsf_channel_set_presetindex(f, 0, 0);      // the bank's first preset (the piano font has only one)
    return (jlong)(intptr_t)f;
}

// Puts a bank/preset on a channel; false if the font doesn't have it.
JNIEXPORT jboolean JNICALL Java_dev_natto_app_audio_Tsf_setPreset(JNIEnv* env, jobject thiz, jlong h, jint channel, jint bank, jint preset) {
    if (!h || channel < 0 || channel > 15) return JNI_FALSE;
    int ok = tsf_channel_set_bank_preset(F(h), channel, bank, preset);
    if (!ok) LOGW("setPreset: no %d:%d for channel %d", bank, preset, channel);
    return ok ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT void JNICALL Java_dev_natto_app_audio_Tsf_close(JNIEnv* env, jobject thiz, jlong h) {
    if (h) tsf_close(F(h));
}

JNIEXPORT void JNICALL Java_dev_natto_app_audio_Tsf_noteOn(JNIEnv* env, jobject thiz, jlong h, jint channel, jint key, jint velocity) {
    if (!h || key < 0 || key > 127 || channel < 0 || channel > 15) return;
    tsf_channel_note_on(F(h), channel, key, velocity / 127.0f);
}

JNIEXPORT void JNICALL Java_dev_natto_app_audio_Tsf_noteOff(JNIEnv* env, jobject thiz, jlong h, jint channel, jint key) {
    if (!h || key < 0 || key > 127 || channel < 0 || channel > 15) return;
    tsf_channel_note_off(F(h), channel, key);
}

JNIEXPORT void JNICALL Java_dev_natto_app_audio_Tsf_allOff(JNIEnv* env, jobject thiz, jlong h) {
    if (h) tsf_note_off_all(F(h));
}

// Renders `frames` stereo frames into out[0 ...]: overwrites, or adds to what is there if `mix`.
JNIEXPORT void JNICALL Java_dev_natto_app_audio_Tsf_render(JNIEnv* env, jobject thiz, jlong h, jfloatArray out, jint frames, jboolean mix) {
    if (frames <= 0 || !out) return;
    if ((jlong)2 * frames > (*env)->GetArrayLength(env, out)) { LOGW("render: %d frames don't fit", frames); return; }
    float* buf = (float*)(*env)->GetPrimitiveArrayCritical(env, out, NULL);
    if (!buf) return;
    if (h) tsf_render_float(F(h), buf, frames, mix ? 1 : 0);
    else if (!mix) memset(buf, 0, sizeof(float) * 2 * frames);
    (*env)->ReleasePrimitiveArrayCritical(env, out, buf, 0);
}

JNIEXPORT jint JNICALL Java_dev_natto_app_audio_Tsf_activeVoices(JNIEnv* env, jobject thiz, jlong h) {
    return h ? tsf_active_voice_count(F(h)) : 0;
}
