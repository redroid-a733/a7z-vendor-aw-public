/* //device/libs/android_runtime/android_os_Gpio.cpp
**
** Copyright 2006, The Android Open Source Project
**
** Licensed under the Apache License, Version 2.0 (the "License");
** you may not use this file except in compliance with the License.
** You may obtain a copy of the License at
**
**     http://www.apache.org/licenses/LICENSE-2.0
**
** Unless required by applicable law or agreed to in writing, software
** distributed under the License is distributed on an "AS IS" BASIS,
** WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
** See the License for the specific language governing permissions and
** limitations under the License.
*/

#define LOG_TAG "com_softwinner_gpio"
#define LOG_NDEBUG 0

#include "JNIHelp.h"
#include "jni.h"
#include "android_runtime/AndroidRuntime.h"
#include "utils/Errors.h"
#include "utils/String8.h"
#include "android_util_Binder.h"
#include <stdio.h>
#include <stdlib.h>
#include <assert.h>
#include <fstream>
#include <fcntl.h>
#include <unistd.h>

using namespace android;

// Write 0 and write 1 as hardware design decisions.
// If POWER_ON write 0, the light cannot light up,
// Please modify POWER_ON and POWER_OFF value.
#define POWER_ON    "0"
#define POWER_OFF   "1"

static jint native_write_gpio(JNIEnv *env, jobject clazz, jstring path, jboolean value) {
    int fd;
    char gpio_path[255];
    const char *tmp_str;

    tmp_str = env->GetStringUTFChars(path, NULL);
    if (tmp_str == NULL) {
        return -1;
    }
    strcpy(gpio_path, tmp_str);
    env->ReleaseStringUTFChars(path, tmp_str);

    fd = open(gpio_path, O_RDWR);
    if(fd < 0){
        ALOGE("fail in open file %s", gpio_path);
        return -1;
    }

    if (value) {
        write(fd, POWER_ON, 1);
    } else {
        write(fd, POWER_OFF, 1);
    }

    close(fd);
    return 0;
}

static JNINativeMethod method_table[] = {
    { "nativeWriteGpio", "(Ljava/lang/String;Z)I", (void*)native_write_gpio },
};

static jint register_android_os_gpio(JNIEnv *env) {
    return AndroidRuntime::registerNativeMethods(
        env, "com/softwinner/Gpio", method_table, NELEM(method_table));
}

jint JNI_OnLoad(JavaVM* vm, void* reserved) {
    JNIEnv* env = NULL;
    jint result = -1;

    ALOGD("Gpio JNI_OnLoad()");

    if (vm->GetEnv((void**) &env, JNI_VERSION_1_4) != JNI_OK) {
        ALOGE("ERROR: GetEnv failed\n");
        goto bail;
    }
    assert(env != NULL);

    if (register_android_os_gpio(env) < 0) {
        ALOGE("ERROR: Gpio native registration failed\n");
        goto bail;
    }

    /* success -- return valid version number */
    result = JNI_VERSION_1_4;

bail:
    return result;
}
