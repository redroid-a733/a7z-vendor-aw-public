#include <fcntl.h>
#include <jni.h>
#include <utils/Log.h>

// #include "core_jni_helpers.h"
//#define FALLOC_FL_KEEP_SIZE    0x01 /* default is extend size */
#include <android/log.h>

#define TAG "nativeFileUtil"


/* Native interface, it will be call in java code */
/*
 * Class:     android_util_FileUtil
 * Method:    ftruncate
 * Signature: (Ljava/lang/String;J)I
 */
extern "C"
JNIEXPORT jint JNICALL Java_com_softwinner_dvr_util_FileUtils_ftruncate(JNIEnv * env, jclass obj, jstring name, jlong size) {
    int ret = -1;
    const char* fileName = env->GetStringUTFChars(name, NULL);

    ret = truncate(fileName, size);
    return ret;
}



/*
 * Class:     android_util_FileUtil
 * Method:    fallocate
 * Signature: (Ljava/lang/String;J)I
 */
extern "C"
JNIEXPORT jint JNICALL Java_com_softwinner_dvr_util_FileUtils_fallocate(JNIEnv * env, jclass obj, jstring name, jlong size) {
    int fd = -1;
    int ret = -1;
    const char* fileName = env->GetStringUTFChars(name, NULL);

    fd = open(fileName, O_CREAT | O_RDWR, 0777);
    if(fd < 0) {
        ALOGE("fallocate open %s failed,fd:%d",fileName,fd);
        return -1;
    }
    ret = fallocate(fd, 0x01, 0, size);
    close(fd);
    return ret;
}
