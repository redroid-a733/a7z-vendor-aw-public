#define LOG_TAG "MP3RECORDERJNI"

#include "android-base/logging.h"
#include "jni.h"

namespace mp3recorder {
int register_android_soundrecorder_Mp3Recorder(JavaVM* vm, JNIEnv* env);
}

extern "C" jint JNI_OnLoad(JavaVM* vm, void* /* reserved */) {
    JNIEnv* env;
    if (vm->GetEnv(reinterpret_cast<void**>(&env), JNI_VERSION_1_6) != JNI_OK) {
        LOG(ERROR) << "ERROR: GetEnv failed";
        return JNI_ERR;
    }

    mp3recorder::register_android_soundrecorder_Mp3Recorder(vm, env);

    return JNI_VERSION_1_6;
}