ifneq ($(SUNXI_DRM_HWC_ENABLED),true)
    PRODUCT_PACKAGES += \
        aw_display.output-service
else
    PRODUCT_PACKAGES += \
        display.output-service
endif