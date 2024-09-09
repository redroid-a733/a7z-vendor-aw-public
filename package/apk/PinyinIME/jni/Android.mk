LOCAL_PATH := $(call my-dir)

### shared library

include $(CLEAR_VARS)

LOCAL_SRC_FILES := \
	android/com_android_inputmethod_pinyin_PinyinDecoderService.cpp \
	share/dictbuilder.cpp \
	share/dictlist.cpp \
	share/dicttrie.cpp \
	share/lpicache.cpp \
	share/matrixsearch.cpp \
	share/mystdlib.cpp \
	share/ngram.cpp \
	share/pinyinime.cpp \
	share/searchutility.cpp \
	share/spellingtable.cpp \
	share/spellingtrie.cpp \
	share/splparser.cpp \
	share/userdict.cpp \
	share/utf16char.cpp \
	share/utf16reader.cpp \
	share/sync.cpp

#S以前用
#LOCAL_C_INCLUDES += \
#    $(JNI_H_INCLUDE) \
#S或以后用
#android.mk:LOCAL_HEADER_LIBRARIES := jni_headers
#android.bp:header_libs: ["jni_headers"],
LOCAL_HEADER_LIBRARIES := jni_headers

#LOCAL_LDLIBS += -lpthread
LOCAL_MODULE := libjni_pinyinime
LOCAL_SHARED_LIBRARIES := libcutils libutils
LOCAL_MODULE_TAGS := optional

include $(BUILD_SHARED_LIBRARY)
