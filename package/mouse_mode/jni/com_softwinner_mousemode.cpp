/*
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

#define LOG_TAG "JNIMultiir"
#define LOG_NDEBUG 0

#include "JNIHelp.h"
#include "jni.h"
#include "android_runtime/AndroidRuntime.h"
#include "utils/Errors.h"
#include "utils/String8.h"
#include "android_util_Binder.h"
#include <stdio.h>
#include <assert.h>
#include <binder/IServiceManager.h>
#include <binder/IPCThreadState.h>
#include <linux/input.h>
#include <linux/uinput.h>

using namespace android;

#define UINPUT_NAME		"/dev/uinput"
#define MOUSE_NAME      "VirtualMouse"
#define mDistance   15

#define DPAD_UP     19
#define DPAD_DOWN   20
#define DPAD_LEFT   21
#define DPAD_RIGHT  22
#define DPAD_CENTER 23

int g_mousefd = -1;

static struct uinput_user_dev virtual_mousedev;

static jint enterMouseMode(JNIEnv *env, jobject clazz) {
    int uinputfd = -1;

    if (g_mousefd >= 0) {
        ALOGD("Already in mouse mode");
        return 0;
    }

    ALOGD("Set virtual device as mouse");

    uinputfd = open(UINPUT_NAME, O_WRONLY | O_NDELAY);
    if (uinputfd <= 0) {
        ALOGE("could not open '%s', %s\n", UINPUT_NAME, strerror(errno));
        return uinputfd;
    }

    memset(&virtual_mousedev, 0, sizeof(virtual_mousedev));
    strncpy(virtual_mousedev.name, MOUSE_NAME, UINPUT_MAX_NAME_SIZE);
    virtual_mousedev.id.version = 0x0111;
    virtual_mousedev.id.bustype = BUS_USB;
    virtual_mousedev.id.vendor = 0x093a;
    virtual_mousedev.id.product = 0x2521;

    /* setup mouse coordinate event */
    if (ioctl(uinputfd, UI_SET_EVBIT,  EV_REL) < 0) ALOGE("set evbit rel fail : %s", strerror(errno));
    if (ioctl(uinputfd, UI_SET_EVBIT,  EV_KEY) < 0) ALOGE("set evbit key fail : %s", strerror(errno));
    if (ioctl(uinputfd, UI_SET_RELBIT, REL_X) < 0) ALOGE("set relbit x fail : %s", strerror(errno));
    if (ioctl(uinputfd, UI_SET_RELBIT, REL_Y) < 0) ALOGE("set relbit y fail : %s", strerror(errno));

    /* setup mouse button event */
    if (ioctl(uinputfd, UI_SET_KEYBIT, BTN_MOUSE) < 0) ALOGE("set keybit mouse fail : %s", strerror(errno));

    /* create input device into input subsystem */
    write(uinputfd, &virtual_mousedev, sizeof(virtual_mousedev));
    if (ioctl(uinputfd, UI_DEV_CREATE)) {
        ALOGE("could not create uinput device, %s\n", strerror(errno));
        close(uinputfd);
        uinputfd = -1;
        return uinputfd;
    }

    g_mousefd = uinputfd;
    return g_mousefd;
}

static jint exitMouseMode(JNIEnv *env, jobject clazz) {
    if (g_mousefd == -1) {
        ALOGD("Already exited mouse mode");
        return 0;
    }

    if (ioctl(g_mousefd, UI_DEV_DESTROY)) {
        ALOGE("could not destory virtual mouse: %s", strerror(errno));
        close(g_mousefd);
        g_mousefd = -1;
        return -1;
    }
    close(g_mousefd);
    g_mousefd = -1;
    return 0;
}

void report_key_event(int uinputfd, struct input_event *event)
{
    struct input_event temp_event;

    write(uinputfd, event, sizeof(struct input_event));

    memset(&temp_event, 0, sizeof(struct input_event));
    temp_event.type = EV_SYN;
    temp_event.code = SYN_REPORT;
    temp_event.value = 0;
    write(uinputfd, &temp_event, sizeof(struct input_event));
}

void mouse_key_down(int scancode)
{
    struct input_event temp_event;

    temp_event.type = EV_REL;
    switch (scancode) {
        case DPAD_UP:
            temp_event.code = REL_Y;
            temp_event.value = -mDistance;
            break;
        case DPAD_DOWN:
            temp_event.code = REL_Y;
            temp_event.value = mDistance;
            break;
        case DPAD_LEFT:
            temp_event.code = REL_X;
            temp_event.value = -mDistance;
            break;
        case DPAD_RIGHT:
            temp_event.code = REL_X;
            temp_event.value = mDistance;
            break;
        case DPAD_CENTER:
            temp_event.type = EV_KEY;
            temp_event.code = BTN_LEFT;
            temp_event.value = 1;
            break;
        default:
            break;
    }
    report_key_event(g_mousefd, &temp_event);
}

void mouse_key_up(int scancode)
{
    struct input_event temp_event;

    temp_event.code = BTN_LEFT;
    temp_event.type = EV_KEY;
    temp_event.value = 0;
    report_key_event(g_mousefd, &temp_event);
}

static jint reportMouseKeyEvent(JNIEnv *env, jobject clazz, jint scanCode, jint keyState) {
    if (keyState) {
        mouse_key_down(scanCode);
    } else {
        mouse_key_up(scanCode);
    }
    return 1;
}

static JNINativeMethod method_table[] = {
    { "_enterMouseMode", "()I", (void*)enterMouseMode },
    { "_exitMouseMode", "()I", (void*)exitMouseMode },
    { "_reportMouseKeyEvent", "(II)I", (void*)reportMouseKeyEvent },
};

static jint register_android_os_mousemode(JNIEnv *env) {
    return AndroidRuntime::registerNativeMethods(
        env, "com/softwinner/MouseMode", method_table, NELEM(method_table));
}

jint JNI_OnLoad(JavaVM* vm, void* reserved) {
    JNIEnv* env = NULL;
    jint result = -1;

    ALOGD("Mouse_Mode JNI_OnLoad()");

    if (vm->GetEnv((void**) &env, JNI_VERSION_1_4) != JNI_OK) {
        ALOGE("ERROR: GetEnv failed\n");
        goto bail;
    }
    assert(env != NULL);

    if (register_android_os_mousemode(env) < 0) {
        ALOGE("ERROR: Mouse_Mode native registration failed\n");
        goto bail;
    }
    result = JNI_VERSION_1_4;

bail:
    return result;
}

