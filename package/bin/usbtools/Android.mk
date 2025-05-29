LOCAL_PATH := $(call my-dir)

include $(CLEAR_VARS)

LOCAL_MODULE := usb2_hub_ed_test
LOCAL_SRC_FILES := usb2_hub_ed_test.c

LOCAL_SHARED_LIBRARIES := liblog libdl libc libcutils libnetutils
LOCAL_MODULE_TAGS := optional
LOCAL_ADDITIONAL_DEPENDENCIES := $(LOCAL_PATH)/Android.mk
include $(BUILD_EXECUTABLE)
