###############################################################################
LOCAL_PATH := $(call my-dir)

define presigned-apk

include $$(CLEAR_VARS)
LOCAL_SRC_FILES := $1.apk
LOCAL_MODULE := $1
LOCAL_MODULE_TAGS := optional
LOCAL_CERTIFICATE := PRESIGNED
LOCAL_DEX_PREOPT := false
LOCAL_MODULE_CLASS := APPS
LOCAL_MODULE_SUFFIX := $$(COMMON_ANDROID_PACKAGE_SUFFIX)
include $$(BUILD_PREBUILT)
endef

define all-presigned-apk
$(foreach f,$(1),\
    $(eval $(call presigned-apk,$(f))) \
)
endef


$(call all-presigned-apk,$(ALL_PRESIGNED_APPS))
