/*
 * Copyright 2016 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

#include <android-base/logging.h>
#include <android-base/properties.h>
#include <binder/BinderService.h>
#include <binder/IServiceManager.h>
#include <utils/Log.h>
#include <binder/Status.h>

#include "api.h"
#include "com/softwinner/BnDragonService.h"

#define LOG_TAG "ATT_JNI"
#define LOGD(...) __android_log_print(ANDROID_LOG_DEBUG, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

#define VALUE_MAXSIZE  (128)

#ifdef __cplusplus
extern "C" {
#endif

using namespace android;

namespace vendor {
namespace dragon {

class DragonService : public com::softwinner::BnDragonService {
  public:
    static char const* getServiceName() {
        return "aw_dragon";
    }

    DragonService() {
    }

    ::android::binder::Status setParameter(const ::android::String16& name, const ::android::String16& value) {
        ALOGD("setParameter name=%s, value=%s", std::string(String8(name).string()).c_str(), std::string(String8(value).string()).c_str());
        const char* item_name = String8(name).string();
        const char* item_value = String8(value).string();

        ///#141957: fix: item_name and item_value from binder will be changed, cause error name or value.
        char name_bak[128];
        char value_bak[128];
        strncpy(name_bak, item_name, strnlen(item_name, 128));
        strncpy(value_bak, item_value, strnlen(item_value, 128));
        ALOGD("setParameter1 item_name=%s, item_value=%s strlen(item_value)=%d, name_bak=%s, value_bak=%s\n", item_name, item_value, strlen(item_value), name_bak, value_bak);
        int ret = private_data_write(const_cast<char *>(name_bak), const_cast<char *>(value_bak), strlen(value_bak));
        ALOGD("setParameter2 item_name=%s, item_value=%s strlen(item_value)=%d, name_bak=%s, value_bak=%s\n", item_name, item_value, strlen(item_value), name_bak, value_bak);
        ///add end
        int result = ret == 0;
        LOG(INFO) << "private_data_write: " << result;
        return binder::Status::ok();
    }

    ::android::binder::Status getParameter(const ::android::String16& name, ::android::String16* _aidl_return) {
        ALOGD("getParameter name=%s", std::string(String8(name).string()).c_str());
        LOG(INFO) << "private_data_read";
        int value_len = 0;
        const char* item_name = String8(name).string();

        ///#141957: fix: item_name and item_value from binder will be changed, cause error name or value.
        char name_bak[128];
        strncpy(name_bak, item_name, strnlen(item_name, 128));
        ///add end

        ALOGD("getParameter1 item_name=%s, name_bak=%s", item_name, name_bak);
        char* value = (char*) malloc(VALUE_MAXSIZE);
        memset(value, 0, sizeof(char)*VALUE_MAXSIZE);
        int ret = private_data_read(const_cast<char *>(name_bak), value, VALUE_MAXSIZE, &value_len);
        ALOGD("getParameter2 item_name=%s, name_bak=%s", item_name, name_bak);
        LOG(INFO) << "private_data_read" << value;
        *_aidl_return = String16(value);
        return binder::Status::ok();
    }

    ::android::binder::Status clearParameter(const ::android::String16& name) {
        LOG(INFO) << "private_data_clear";
        const char* keyword = String8(name).string();

        ///#141957: fix: item_name and item_value from binder will be changed, cause error name or value.
        char keyword_bak[128];
        strncpy(keyword_bak, keyword, strnlen(keyword, 128));
        ///add end

        private_data_clear(const_cast<char *>(keyword_bak));
        LOG(INFO) << "private_data_clear end";
        return binder::Status::ok();
    }


private:
    ~DragonService() {
        LOG(INFO) << "DragonService destroyed";
    }
};

}
}
#ifdef __cplusplus
}
#endif

int main(const int /* argc */, char *argv[]) {
    setenv("ANDROID_LOG_TAGS", "*:v", 1);
    base::InitLogging(argv);
    LOG(INFO) << "main dragon service is running.";
    status_t ret = BinderService<::vendor::dragon::DragonService>::publish();
    if (ret != android::OK) {
        return ret;
    }

    sp<ProcessState> ps(ProcessState::self());
    ps->startThreadPool();
    ps->giveThreadPoolName();
    IPCThreadState::self()->joinThreadPool();

    LOG(INFO) << "DragonService shutting down";
    return 0;
}
