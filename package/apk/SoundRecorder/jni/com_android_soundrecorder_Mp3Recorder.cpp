#define LOG_TAG "MP3RECORDERJNI"

#include <nativehelper/scoped_local_ref.h>
#include <nativehelper/scoped_utf_chars.h>
#include <jni.h>
#include <nativehelper/JNIPlatformHelp.h>
#include <nativehelper/ScopedUtfChars.h>

#include <string>

#include "android-base/logging.h"
#include "android-base/unique_fd.h"
#include "Mp3Recorder.h"

namespace mp3recorder {
namespace {

constexpr const char* MP3RECORDER_CLASS_NAME = "com/android/soundrecorder/Mp3Recorder";

static jclass gMp3RecorderClass;

void com_android_soundrecorder_Mp3Recorder_convert_pcm_to_mp3(JNIEnv* env, jobject self,
                            jbyteArray audio_buffer, jint buffer_size, jobject mp3_file) {
    LOG(DEBUG) << "convert pcm to mp3...";
    jboolean is_copy;
    int mp3_fd = jniGetFDFromFileDescriptor(env, mp3_file);
    char *audio_data = (char*)env->GetByteArrayElements(audio_buffer, &is_copy);
    convert_pcm_to_mp3(audio_data, buffer_size, mp3_fd);
    if(is_copy) env->ReleaseByteArrayElements(audio_buffer, (jbyte *)audio_data, JNI_ABORT);
}

void com_android_soundrecorder_Mp3Recorder_init_mp3(JNIEnv* env, jobject self, jint buffer_size) {
    LOG(DEBUG) << "init mp3...";
    init_mp3(buffer_size);
}

void com_android_soundrecorder_Mp3Recorder_destroy_mp3(JNIEnv* env, jobject self) {
    LOG(DEBUG) << "destroy mp3...";
    destroy_mp3();
}

const JNINativeMethod methods[] = {
        {"native_convert_pcm_to_mp3", "([BILjava/io/FileDescriptor;)V",
         reinterpret_cast<void*>(com_android_soundrecorder_Mp3Recorder_convert_pcm_to_mp3)},
        {"native_init_mp3", "(I)V",
         reinterpret_cast<void*>(com_android_soundrecorder_Mp3Recorder_init_mp3)},
        {"native_destroy_mp3", "()V",
         reinterpret_cast<void*>(com_android_soundrecorder_Mp3Recorder_destroy_mp3)}};
}

void register_android_soundrecorder_Mp3Recorder(JavaVM* vm, JNIEnv* env) {
    gMp3RecorderClass =
            static_cast<jclass>(env->NewGlobalRef(env->FindClass(MP3RECORDER_CLASS_NAME)));

    if (gMp3RecorderClass == nullptr) {
        LOG(FATAL) << "Unable to find class : " << MP3RECORDER_CLASS_NAME;
    }

    if (env->RegisterNatives(gMp3RecorderClass, methods, sizeof(methods) / sizeof(methods[0])) < 0) {
        LOG(FATAL) << "Unable to register native methods";
    }
}

}
