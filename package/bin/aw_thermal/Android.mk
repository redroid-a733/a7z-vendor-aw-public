# Copyright 2007 The Android Open Source Project
#
LOCAL_PATH:= $(call my-dir)

include $(CLEAR_VARS)
LOCAL_MODULE := aw_thermal
LOCAL_MODULE_CLASS := EXECUTABLES
LOCAL_INIT_RC := aw_thermal.rc
ifneq ($(wildcard vendor/aw/public/package/bin/aw_thermal/aw_thermal.$(TARGET_BOARD_PLATFORM)),)
LOCAL_SRC_FILES := aw_thermal.$(TARGET_BOARD_PLATFORM)
include $(BUILD_PREBUILT)
else ifeq ($(CONFIG_AW_THERMAL_APP_V1),true)
LOCAL_STATIC_LIBRARIES := libxml2
LOCAL_SRC_FILES := aw_thermal.c
$(info Use app_v1 implement for aw_thermal)
include $(BUILD_EXECUTABLE)
else
LOCAL_SRC_FILES := aw_thermal.universal
$(warning Use universal implement for aw_thermal)
include $(BUILD_PREBUILT)
endif
