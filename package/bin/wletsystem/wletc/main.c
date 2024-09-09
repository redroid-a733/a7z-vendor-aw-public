#include <stdio.h>
#include <sys/types.h>
#include <sys/socket.h>
#include <cutils/sockets.h>
#include <sys/types.h>
#include <sys/stat.h>
#include <unistd.h>
#include <dirent.h>
#include <getopt.h>
#include <sys/epoll.h>

#define CMD_CTRL_PATH "/data/misc/wletd/socket"

static int recv_print_log(int fd)
{
    char buffer[4096] = {0};
    int ret, total = 0, i = 0;
    while(1) {
        ret = recv(fd, &buffer[total], 1024, MSG_DONTWAIT);
        if (ret <= 0) {
            buffer[total] = 0;
            break;
        }
        total += ret;
    }

    if (total == 0)
        return 0;

    while (1) {
        printf("%s", &buffer[i]);
        while (i < total && buffer[i] != 0) i++;

        if (buffer[i - 1] != '\n') buffer[i] = '\n';

        while (i < total && buffer[i] == 0) i++;

        if (i >= total) break;
    }
    return 0;
}

static int run_cmd(char *cmd, int len)
{
    int evt_len, evt_fd, flags, i, ret;
    struct epoll_event event, evt_buf[64];

    int fd = socket(AF_LOCAL, SOCK_STREAM, 0);
    if (fd < 0) {
        fprintf(stderr, "socket open fail");
        return -1;
    }

    ret = socket_local_client_connect(fd, CMD_CTRL_PATH, ANDROID_SOCKET_NAMESPACE_ABSTRACT, 0);
    if (ret < 0) {
        fprintf(stderr, "socket connect fail");
        close(fd);
        return -1;
    }

    flags = fcntl(fd, F_GETFL, 0);
    fcntl(fd, F_SETFL, flags | O_NONBLOCK);

    evt_fd = epoll_create(64);
    if (epoll_ctl(evt_fd, EPOLL_CTL_ADD, fd, &event) == -1) {
        printf("%s unable to register fd %d to epoll set: %s\n", __func__, fd, strerror(errno));
        goto err_epoll;
    }

    ret = send(fd, cmd, len, 0);
    if (ret != len) {
        fprintf(stderr, "send cmd to server fail, expect len: %d, real: %d", len, ret);
        goto out_epoll;
    }

    while (1) {
        do {
            evt_len = epoll_wait(evt_fd, evt_buf, 32, 500);
        } while (evt_len == -1 && errno == EINTR);

        if (evt_len < 0) {
            continue;
        }

        for (i = 0; i < evt_len; ++i) {
            if (evt_buf[i].events & (EPOLLIN | EPOLLHUP | EPOLLRDHUP | EPOLLERR)) {
                recv_print_log(fd);
            }

            if (evt_buf[i].events & (EPOLLHUP | EPOLLRDHUP | EPOLLERR)) {
                goto out_epoll;
            }
        }
    }

out_epoll:
    epoll_ctl(evt_fd, EPOLL_CTL_DEL, fd, NULL);

err_epoll:
    close(fd);

    return 0;
}

int main(int argc, char **argv)
{
    char cmd[256];
    int i = 0, len = 0;
    if (argc <= 1) {
        fprintf(stdout, "Need args\n");
        return 0;
    }

    for (i = 1; i < argc; i++) {
        len += sprintf(&cmd[len], "%s ", argv[i]);
    }
    len = len - 1;

    return run_cmd(cmd, len);
}

