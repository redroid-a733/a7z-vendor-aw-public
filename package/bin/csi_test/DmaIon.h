#ifndef _DMAION_H_
#define _DMAION_H_

#ifdef __cplusplus
extern "C" {
#endif

#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>
#include <fcntl.h>
#include <string.h>
#include <sys/types.h>
#include <sys/stat.h>
#include <sys/time.h>
#include <time.h>
#include <sys/mman.h>
#include <pthread.h>
#include <asm-generic/ioctl.h>
#include "ion_alloc_list.h"



typedef struct aw_ion_dma_allocation_info {
    __u64 len;
    __u32 heap_id_mask;
    __u32 flags;
    __u32 fd;
    __u32 unused;
} aw_ion_dma_allocation_info_t;


#define SZ_64M      0x04000000
#define SZ_4M       0x00400000
#define SZ_1M       0x00100000
#define SZ_64K      0x00010000
#define SZ_4k       0x00001000
#define SZ_1k       0x00000400



typedef struct ION_BUFFER_NODE {
    struct aw_mem_list_head i_list;
    unsigned long phy;      //phisical address
    unsigned long vir;      //virtual address
    int size;               //buffer size
    int fd;
} ion_buffer_node;

typedef struct ION_ALLOC_CONTEXT
{
    int fd;         /* driver handle */
    struct aw_mem_list_head list;   /* buffer list */
    int ref_cnt;    /* reference count */
}ion_alloc_context;

int IonAllocOpen();
int IonAllocClose();
unsigned long IonAlloc(int size);
int IonFree(void *pbuf);
int IonVir2fd(void *pbuf);
unsigned long IonVir2ShareFd(void *pbuf);
unsigned long IonVir2phy(void *pbuf);
int mem_addr_vir2phy(unsigned long vir, unsigned long *phy);
unsigned long IonPhy2vir(void *pbuf);
#ifdef __cplusplus
}
#endif

#endif


