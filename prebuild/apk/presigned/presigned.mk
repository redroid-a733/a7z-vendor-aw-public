
ALL_PRESIGNED_APPS:=$(basename $(notdir $(wildcard $(LOCAL_PATH)/*.apk)))

PRODUCT_PACKAGES += $(ALL_PRESIGNED_APPS)
