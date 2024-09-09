LOCAL_PATH:=$(call my-dir)
include $(CLEAR_VARS)

LOCAL_MODULE:= csi_test
LOCAL_MODULE_TAGS:= optional
LOCAL_PROPRIETARY_MODULE := true
LOCAL_SRC_FILES := \
    csi_test_mplane.c \
    DmaIon.cpp
LOCAL_SHARED_LIBRARIES := libcutils \
                          libutils \
                          libdmabufheap


#LOCAL_CFLAGS := -DSUBDEV_TEST

include $(BUILD_EXECUTABLE)
