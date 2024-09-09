LOCAL_PATH:= $(call my-dir)
include $(CLEAR_VARS)

LOCAL_MODULE_TAGS := optional

LOCAL_MODULE := libnpujni

LOCAL_SRC_FILES := \
    JniNpuTest.c

LOCAL_SHARED_LIBRARIES := \
    libnativehelper \
    liblog

LOCAL_LDLIBS := -llog

LOCAL_PRELINK_MODULE:= true

include $(BUILD_SHARED_LIBRARY)
