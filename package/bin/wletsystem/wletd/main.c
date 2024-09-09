/******************************************************************************
 *
 *  Copyright (C) 2009-2012 Broadcom Corporation
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at:
 *
 *  http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 *
 ******************************************************************************/

/************************************************************************************
 *
 *  Filename:      wletd_main.c
 *
 *  Description:   wireless engineering test daemon
 *
 ***********************************************************************************/

#define LOG_TAG "wletd"
#include <utils/Log.h>

#include <stdio.h>
#include <dlfcn.h>
#include <stdlib.h>
#include <errno.h>
#include <string.h>
#include <pthread.h>
#include <unistd.h>
#include <ctype.h>
#include <fcntl.h>
#include <sys/prctl.h>
#include <sys/capability.h>

#include <arpa/inet.h>
#include <netinet/in.h>
#include <netdb.h>

#include <sys/socket.h>
#include <cutils/sockets.h>
#include <sys/types.h>
#include <sys/stat.h>
#include <sys/un.h>

/************************************************************************************
**  Constants & Macros
************************************************************************************/
#define is_cmd(str) ((strlen(str) == strlen(cmd)) && strncmp((const char *)&cmd, str, strlen(str)) == 0)
#define CMD_CTRL_PATH "/data/misc/wletd/socket"

/************************************************************************************
**  Local type definitions
************************************************************************************/
typedef struct {
    const char *name;
    int (*handler)(char *p, int fd);
    const char *help;
    unsigned char is_job;
} cmd_entry_t;

typedef struct {
    const int  numbers;
    const cmd_entry_t *tables;
} func_table_t;

typedef struct {
    size_t size;
    int (*init)(char *args);
    void (*cleanup)(void);
    func_table_t *functab;
} plugin_interface_t;

typedef struct {
    char *cmd;
    int  fd;
} cmdjob_param_t;

/************************************************************************************
**  Static functions
************************************************************************************/
static void process_cmd(char *p, int fd, unsigned char is_job);
static int cmd_plugin_load(char *args, int fd);
static int cmd_plugin_unload(char *args, int fd);
static int cmd_plugin_status(char *args, int fd);
static int cmd_do_help(char *args, int fd);

/************************************************************************************
**  Static variables
************************************************************************************/
static cmd_entry_t        *console_cmd_list = NULL;
static void               *plugin_handle    = NULL;
static plugin_interface_t *plugin_interface = NULL;
static int                 skt_fd           = -1;
static char                plugin_name[64];

static cmd_entry_t cmd_default_tab[] = {
    {"load",   cmd_plugin_load,   "load vendor implement plugin", 0},
    {"unload", cmd_plugin_unload, "unload vendor implent plugin", 0},
    {"status", cmd_plugin_status, "print current plugin status",  0},
    {"help",   cmd_do_help,       "print help message",           0},
    {NULL,     NULL,              NULL,                           0},
};

/*******************************************************************************
 ** Console helper functions
 *******************************************************************************/
static int write_remote_log(int fd, const char *fmt_str, ...)
{
    va_list ap;
    char *buffer;
    int len;

    va_start(ap, fmt_str);
    len = vsnprintf(0, 0, fmt_str, ap);
    va_end(ap);

    buffer = (char *)malloc(len + 1);

    va_start(ap, fmt_str);
    vsnprintf(buffer, len + 1, fmt_str, ap);
    va_end(ap);

    if (fd > 0)
        send(fd, buffer, len + 1, 0);

    ALOGD("%s", buffer);

    free(buffer);
    return 0;
}

static void skip_blanks(char **p)
{
    while (**p == ' ')
        (*p)++;
}

static void get_str(char **p, char *Buffer)
{
    skip_blanks(p);

    while (**p != 0 && **p != ' ') {
        *Buffer = **p;
        (*p)++;
        Buffer++;
    }

    *Buffer = 0;
}

static void cmdjob_handler(void *param)
{
    cmdjob_param_t *job_args = (cmdjob_param_t *)param;
    char *cmd = job_args->cmd;
    int   fd  = job_args->fd;

    ALOGD("cmdjob starting (%s)", cmd);
    process_cmd(cmd, fd, 1);
    ALOGD("cmdjob terminating");

    free(cmd);
    free(job_args);
}

static int create_cmdjob(void *param)
{
    pthread_t thread_id;
    cmdjob_param_t *job_args;
    char *cmd = ((cmdjob_param_t *)param)->cmd;
    int fd = ((cmdjob_param_t *)param)->fd;

    job_args = malloc(sizeof(cmdjob_param_t)); /* freed in job handler */
    job_args->cmd = malloc(sizeof(strlen(cmd)+1));
    job_args->fd = fd;
    strcpy(job_args->cmd, cmd);

    if (pthread_create(&thread_id, NULL,
                       (void*)cmdjob_handler, (void *)job_args)!=0)
      perror("pthread_create");

    return 0;
}

/*******************************************************************************
 ** Console commands
 *******************************************************************************/
static int cmd_plugin_load(char *args, int fd)
{
    int plugin_func_num, frameworks_func_num, total_func_num;
    (void)args;
    (void)fd;

    if (plugin_interface && console_cmd_list && console_cmd_list != cmd_default_tab) {
        write_remote_log(fd, "find plugin %s loaded, please unload first", plugin_name);
        return 0;
    }

    get_str(&args, plugin_name);
    plugin_handle = dlopen(plugin_name, RTLD_NOW);
    if (plugin_handle == NULL) {
        ALOGE("Open %s fail", plugin_name);
        return -1;
    }

    plugin_interface = (plugin_interface_t *)dlsym(plugin_handle, "PLUGIN_INTERFACE");
    if (plugin_interface == NULL) {
        ALOGE("Cannot find sysmbol: %s", "PLUGIN_INTERFACE");
        dlclose(plugin_handle);
        return -1;
    }

    plugin_func_num = plugin_interface->functab->numbers;
    frameworks_func_num = sizeof(cmd_default_tab) / sizeof(cmd_default_tab[0]) - 1;
    total_func_num = plugin_func_num + frameworks_func_num;

    write_remote_log(fd, "total function number: %d (plugin %d + frameworks %d)", total_func_num, plugin_func_num, frameworks_func_num);
    console_cmd_list = (cmd_entry_t *)calloc(total_func_num + 1, sizeof(cmd_entry_t));

    memcpy(console_cmd_list, plugin_interface->functab->tables, plugin_func_num * sizeof(cmd_entry_t));
    memcpy(console_cmd_list + plugin_interface->functab->numbers, cmd_default_tab, sizeof(cmd_default_tab));

    cmd_do_help(NULL, fd);
    plugin_interface->init(NULL);

    return 0;
}

static int cmd_plugin_unload(char *args, int fd)
{
    (void)args;
    (void)fd;
    if (console_cmd_list && console_cmd_list != cmd_default_tab) {
        free(console_cmd_list);
    } else {
        write_remote_log(fd, "no plugin load, break");
        return 0;
    }

    if (plugin_interface) {
        plugin_interface->cleanup();
        dlclose(plugin_handle);
    }

    console_cmd_list = cmd_default_tab;
    plugin_interface = NULL;
    write_remote_log(fd, "plugin %s unload done", plugin_name);
    return 0;
}

static int cmd_plugin_status(char *args, int fd)
{
    (void)args;
    (void)fd;
    if (plugin_interface && console_cmd_list && console_cmd_list != cmd_default_tab)
        write_remote_log(fd, "plugin %s load", plugin_name);
    else
        write_remote_log(fd, "no plugin load");
    return 0;
}

static int cmd_do_help(char *args, int fd)
{
    int i = 0;
    (void)args;
    (void)fd;

    while (console_cmd_list[i].name != NULL) {
        write_remote_log(fd, "%s: %s\n", (char*)console_cmd_list[i].name, (char*)console_cmd_list[i].help);
        i++;
    }
    return 0;
}

/*
 * Main console command handler
 */
static void process_cmd(char *p, int fd, unsigned char is_job)
{
    char cmd[64];
    int i = 0;
    char *p_saved = p;
    cmdjob_param_t job_args = { .cmd = p_saved, .fd = fd};

    get_str(&p, cmd);

    /* table commands */
    while (console_cmd_list[i].name != NULL) {
        if (is_cmd(console_cmd_list[i].name)) {
            if (!is_job && console_cmd_list[i].is_job)
                create_cmdjob(&job_args);
            else
                console_cmd_list[i].handler(p, fd);

            return;
        }
        i++;
    }
    write_remote_log(fd, "%s : unknown command\n", p_saved);
}

/*******************************************************************
 *
 *  start service and main handle
 *
 */
static int wletd_service_init(void)
{
    struct sockaddr_un addr;
    console_cmd_list = cmd_default_tab;

    skt_fd = socket(AF_LOCAL, SOCK_STREAM, 0);
    if (skt_fd < 0) {
        ALOGD("socket open fail");
        return -1;
    }

    if (socket_local_server_bind(skt_fd, CMD_CTRL_PATH, ANDROID_SOCKET_NAMESPACE_ABSTRACT) < 0) {
        ALOGD("socket bind fail");
        goto close_skt_fd;
    }

    if (listen(skt_fd, 5) < 0) {
        ALOGD("listen ctrl socket error : %s", strerror(errno));
        goto unbind_skt;
    }

    return 0;

unbind_skt:
    memset(&addr, 0, sizeof(addr));
    strcpy((addr.sun_path + 1), CMD_CTRL_PATH);
    addr.sun_path[0] = 0;
    unlink(addr.sun_path);

close_skt_fd:
    close(skt_fd);
    return -1;
}

static int wletd_service_deinit(void)
{
    struct sockaddr_un addr;
    close(skt_fd);
    memset(&addr, 0, sizeof(addr));
    strcpy((addr.sun_path + 1), CMD_CTRL_PATH);
    addr.sun_path[0] = 0;
    unlink(addr.sun_path);
    return 0;
}

static int wletd_cmd_handle(void)
{
    uint8_t cmd[256];
    int size = 0;
    struct sockaddr_un remote;
    socklen_t len = sizeof(struct sockaddr_un);
    int cmd_fd = accept(skt_fd, (struct sockaddr *)&remote, &len);
    if (cmd_fd < 0) {
        ALOGD("accept fail");
        return -1;
    }
    size = recv(cmd_fd, cmd, 256, 0);
    ALOGD(">> %s: %s, size: %d", __func__, cmd, size);
    process_cmd((char *)cmd, cmd_fd, 0);
    ALOGD("<< %s: %s done", __func__, cmd);
    close(cmd_fd);
    return 0;
}

int main(int argc, char *argv[])
{
    (void)argc;
    (void)argv;
    ALOGD(":::::::::::::: wletd service start ::::::::::::::");
    wletd_service_init();
    while (1) {
        wletd_cmd_handle();
    }
    wletd_service_deinit();
    return 0;
}
