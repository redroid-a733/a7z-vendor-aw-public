PRODUCT_PACKAGES += \
    busybox \
    busybox-smp \
    mtop \
    slabinfo \
    fix_traceing \
    ramparser \
    cpu_monitor \
    iosimu \
    memtester \
    memtester_vendor \
    vdc_vendor \
    ntfs-3g \
    ntfs-3g-recovery \
    ntfs-3g.probe \
    mkntfs \
    mkfs.exfat \
    fsck.exfat \
    mount.exfat \
    Screenshot \
    frame_monitor \
    monkey_service \
    newfs_msdos.recovery


include vendor/aw/public/framework/ntc/BoardConfig.mk
PRODUCT_PACKAGES += \
    ntcservice \
    libntc_jni \
    libntcservice
