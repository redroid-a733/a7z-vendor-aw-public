LOCAL_PATH:= $(call my-dir)
include $(CLEAR_VARS)

ifeq ($(TARGET_BUILD_APPS),)
support_library_root_dir := frameworks/support
else
support_library_root_dir := prebuilts/sdk/current/support
endif

LOCAL_STATIC_JAVA_LIBRARIES := android-support-v7-appcompat \
                               android-support-v4 \
                               glide4.6.1

LOCAL_MODULE_TAGS := optional

LOCAL_SRC_FILES := $(call all-java-files-under, src)

LOCAL_RESOURCE_DIR := $(LOCAL_PATH)/res \
                      ${support_library_root_dir}/v7/appcompat/res

LOCAL_AAPT_FLAGS := --auto-add-overlay
LOCAL_AAPT_FLAGS += --extra-packages android.support.v7.appcompat

LOCAL_PRIVATE_PLATFORM_APIS := true
#LOCAL_SDK_VERSION := current

LOCAL_PACKAGE_NAME := aw360

LOCAL_PROGUARD_ENABLED := disabled

LOCAL_PRIVILEGED_MODULE := true

LOCAL_CERTIFICATE := platform

include $(BUILD_PACKAGE)

include $(CLEAR_VARS)


# LOCAL_PREBUILT_STATIC_JAVA_LIBRARIES += appcompat:libs/appcompat-v7-25.3.1-sources.jar

include $(BUILD_MULTI_PREBUILT)
