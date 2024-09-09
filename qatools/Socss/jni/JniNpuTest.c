#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>
#include <sys/types.h>
#include <sys/wait.h>
#include <jni.h>
#include <android/log.h>
#include <errno.h>

#define DEV_NAME "vipcore"
#define DEV_PATH "/dev/vipcore"
#define SUNXI_DUMP "/sys/class/sunxi_dump/dump"
#define MODULE_PATH "/system/vendor/modules/vipcore.ko"
#define RUN_NETWORK "export LD_LIBRARY_PATH=/data/assets && /data/assets/vpm_run  -s /data/assets/sample.txt"
#define APP_PATH "vpm_run"
#define TEST_PATH "sample.txt"
#define TAG "JniNpuTest.c"
#define LOGD(...)  __android_log_print(ANDROID_LOG_DEBUG, TAG, __VA_ARGS__)

static char *NPU_REG = "0x03006290";
//npu寄存器，后续改成SID寄存器的值

JNIEXPORT jint JNICALL Java_com_allwinnertech_socs_npu_JniNpuTest_checkNpu
  (JNIEnv *env, jclass clas){
    char buffer[20] = {0};
    char buf[1];

    //写sunxi_dump
    FILE *fp = fopen(SUNXI_DUMP, "rw");
    if(fp == NULL) {
        LOGD("can`t find sunxi_dump\n");
        return -1;
    }
    fwrite(NPU_REG, strlen(NPU_REG) + 1, 1, fp);
    fclose(fp);

    LOGD("write dump success\n");

    //读sunxi_dump
    FILE *fd = fopen(SUNXI_DUMP, "rw");
    if(fd == NULL) {
        LOGD("can`t find sunxi_dump\n");
        return -1;
    }
    fread(buffer, 1, 10, fd);
    printf("NPU_REG is %s\n",buffer);
    LOGD("NPU_REG is %s\n", buffer);

    LOGD("read success\n");

    //比较读出的寄存器字符串是否有NPU，Bit28不为1
    strncpy(buf, buffer + 2, 1);

    if(strncmp(buf, "1", 1) == 0) {
         LOGD("This device have no npu\n");
         return -1;
    } else {
        printf("This device have npu\n");
        LOGD("This device have npu\n");
    }
    fclose(fd);

    LOGD("compare success\n");

    system("chmod 777 /dev/vipcore");
    //查看是否有vipcore节点
    FILE *fs = fopen(DEV_PATH, "rw");
    if (fs == NULL)
    {
        LOGD("open device file failed\n");
        return -1;
    }
    fclose(fs);

    LOGD("check success\n");

    return 0;
}

JNIEXPORT jint JNICALL Java_com_allwinnertech_socs_npu_JniNpuTest_runNetwork
  (JNIEnv *env, jclass clas){
  int fd = 0;
   pid_t status, sta;

   LOGD("Start to test NPU\n");

   // char *arglist[]={"network_binary.nb","input_0.dat"};
   // fd = execl(APP_PATH, arglist[0], arglist[1]);
   status = system(RUN_NETWORK);
   //判断system函数执行是否正常结束，运行例程

   if (-1 == status) {
       LOGD("Run network error!");
       return -1;
   } else {
       LOGD("exit status value = [0x%x]\n", status);

       if (WIFEXITED(status)) {
           if (0 == WEXITSTATUS(status)) {
               LOGD("run shell script successfully.\n");
               LOGD("PASS!\n");
           } else {
               LOGD("cp exit normal![%d]/n", errno);
               LOGD("exit staus = [%X]/n", WEXITSTATUS(status)) ;

               LOGD("run shell script fail, script exit code: %d\n", WEXITSTATUS(status));
               return -1;
           }
       } else {
           LOGD("exit status = [%d]\n", WEXITSTATUS(status));
           LOGD("cp exit illegal![%d]/n", errno);
           return -1;
       }
   }
   return 0;
}
