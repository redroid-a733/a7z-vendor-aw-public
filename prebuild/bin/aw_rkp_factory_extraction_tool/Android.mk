LOCAL_PATH:= $(call my-dir)

my_archs := arm64 arm
my_src_arch := $(call get-prebuilt-src-arch,$(my_archs))

include $(CLEAR_VARS)
LOCAL_SRC_FILES := $(LOCAL_MODULE)/$(my_src_arch)/aw_rkp_factory_extraction_tool
LOCAL_MODULE := aw_rkp_factory_extraction_tool
LOCAL_INIT_RC := rkp_tool.rc
LOCAL_MODULE_TAGS := optional
LOCAL_MODULE_CLASS := EXECUTABLES
LOCAL_SHARED_LIBRARIES := android.hardware.security.keymint-V2-ndk libsst_csr libbinder libbinder_ndk libcrypto liblog
LOCAL_VENDOR_MODULE := true
LOCAL_MODULE_TARGET_ARCH := $(my_src_arch)
include $(BUILD_PREBUILT)

