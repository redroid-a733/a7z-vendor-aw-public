include $(CLEAR_VARS)
LOCAL_MODULE := wlet-package
LOCAL_MODULE_OWNER := allwinnertech
LOCAL_MODULE_TAGS := optional

LOCAL_REQUIRED_MODULES := wletd wletc

LOCAL_VENDOR_LIST := hardware/xradio/rftest-tools:wlet-plugin-xr

$(foreach e,$(LOCAL_VENDOR_LIST),\
    $(eval LOCAL_VENDOR_PATH   := $(shell echo $(e) | awk -F: '{print $$1}')) \
    $(eval LOCAL_VENDOR_MODULE := $(shell echo $(e) | awk -F: '{print $$2}')) \
    $(if $(wildcard $(LOCAL_VENDOR_PATH)),\
        $(eval LOCAL_REQUIRED_MODULES += $(LOCAL_VENDOR_MODULE)) \
    ) \
)

include $(BUILD_PHONY_PACKAGE)
