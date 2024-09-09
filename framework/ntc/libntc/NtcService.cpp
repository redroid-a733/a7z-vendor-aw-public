/*
**
** Copyright 2008, The Android Open Source Project
**
** Licensed under the Apache License, Version 2.0 (the "License");
** you may not use this file except in compliance with the License.
** You may obtain a copy of the License at
**
**     http://www.apache.org/licenses/LICENSE-2.0
**
** Unless required by applicable law or agreed to in writing, software
** distributed under the License is distributed on an "AS IS" BASIS,
** WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
** See the License for the specific language governing permissions and
** limitations under the License.
*/


#undef NDEBUG
#define LOG_TAG "NtcService"
#include "NtcService.h"
#include <binder/IServiceManager.h>
#include <utils/misc.h>
#include <utils/Log.h>
#include <android/log.h>
#include <stdint.h>
#include <string.h>
#include <unistd.h>
#include <errno.h>
#include <fcntl.h>
#include <sys/ioctl.h>
#include <sys/types.h>
#include <sys/mman.h>
#include <stdlib.h>
#include <dirent.h>
#include <sys/types.h>
#include <iostream>
#include <string.h>
#include <string>
#include <stdio.h>
#define DEBUG false

namespace android{

void NtcService::instantiate(){
    defaultServiceManager()->addService(
        String16("softwinner.ntc"), new NtcService());
}

NtcService::NtcService(){
    ALOGD("NtcService created");
}

NtcService::~NtcService(){
    ALOGD("NtcService destroyed");
}

int NtcService::readData(const char * filePath){
    if(DEBUG){
        ALOGD("NtcService::read()  file = %s", filePath);
    }
    int fd;
    int value;
    char frontPath[] = "/sys/class/power_supply/";
    std::string tempDir;
    std::string currentDir;
    std::string finalFilePath;
    DIR *dir;
    struct dirent *rent;
    int status = 1;
    dir = opendir(frontPath);
    while((rent=readdir(dir))) {
        currentDir = rent->d_name;
        if(currentDir.length()>7){
            std::string currentDirtest = currentDir.substr((currentDir.length()-7),currentDir.length());
            status = std::strcmp(currentDirtest.c_str(),"battery");
            if(status == 0){
                tempDir = currentDir;
            }
        }
    }
    closedir(dir);
    finalFilePath = frontPath + tempDir + filePath;
    fd = open(finalFilePath.c_str(), O_RDWR);
    if(fd < 0){
        ALOGE("fail in open Ntc file %s", finalFilePath.c_str());
        return -1;
    }
    char valueStr[100];
    memset(valueStr, 0, sizeof(valueStr));
    read(fd, (void *)valueStr, sizeof(valueStr) - 1);
    char *end;
    value = strtol(valueStr, &end, 0);
    if(end == valueStr){
        ALOGE("Fail in convert string %s to number.", valueStr);
        close(fd);
        return -1;
    }
    close(fd);
    return value;
}

}
