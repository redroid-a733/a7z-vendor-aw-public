LOCAL_PATH := $(shell dirname $(lastword $(MAKEFILE_LIST)))

PRODUCT_PACKAGES += \
    aw_thermal

PRODUCT_COPY_FILES += \
    $(LOCAL_PATH)/aw_thermal_config.xml:$(TARGET_COPY_OUT_VENDOR)/etc/aw_thermal_config.xml

