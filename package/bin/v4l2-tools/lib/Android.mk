LOCAL_PATH:= $(call my-dir)
include $(CLEAR_VARS)
LOCAL_CFLAGS += -Wno-sign-compare -Wno-unused-parameter
include $(call all-makefiles-under,$(LOCAL_PATH))
