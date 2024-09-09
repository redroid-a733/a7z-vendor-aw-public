LOCAL_PATH:=$(call my-dir)
include $(CLEAR_VARS)

LOCAL_MODULE:=amp_shell
LOCAL_MODULE_TAGS:=optional
LOCAL_PROPRIETARY_MODULE := true
LOCAL_SRC_FILES:=\
	main.c \
    shell.c \
    command.c \
    amp_device.c \
    rawdev/rpmsg.c
LOCAL_SHARED_LIBRARIES := libcutils

include $(BUILD_EXECUTABLE)
