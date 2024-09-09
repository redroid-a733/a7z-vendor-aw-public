/*
 * ion_alloc.c
 *
 * john.fu@allwinnertech.com
 *
 * ion memory allocate
 *
 */

#include "DmaIon.h"
#include "ion_alloc_list.h"
#include <sys/ioctl.h>
#include <BufferAllocator/BufferAllocatorWrapper.h>
#include <errno.h>


static ion_alloc_context *g_pAllocContext = NULL;
BufferAllocator* bufferAllocator;



/*funciton begin*/
int IonAllocOpen()
{
    int ret;
    printf("\n===begin IonAllocOpen \n");

    if (g_pAllocContext != NULL) {
        printf("ion allocator has already been created \n");
        goto SUCCEED_OUT;
    }

    g_pAllocContext = (ion_alloc_context*)malloc(sizeof(ion_alloc_context));
    if (g_pAllocContext == NULL) {
        printf("create ion allocator failed, out of memory \n");
        goto ERROR_OUT;
    } else {
        printf("pid: %d, g_pAllocContext = %p \n", getpid(), g_pAllocContext);
    }

    memset((void*)g_pAllocContext, 0, sizeof(ion_alloc_context));
    bufferAllocator = CreateDmabufHeapBufferAllocator();
    if (!bufferAllocator) {
        printf("unable to get allocator\n");
        goto ERROR_OUT;
    }
    /*
     * Legacy ion devices may have hardcoded heap IDs that do not
     * match the ion UAPI header. Map heap name 'system' to a heap mask
     * of all 1s so that these devices will allocate from the first
     * available heap when asked to allocate from a heap of name 'system'.
     */
    ret = MapDmabufHeapNameToIonHeap(bufferAllocator, kDmabufSystemHeapName,
                                     "" /* no mapping for non-legacy */,
                                     0 /* no mapping for non-legacy ion */,
                                     ~0 /* legacy ion heap mask */, 0 /* legacy ion heap flag */);
    if (ret < 0) {
        printf("MapDmabufHeapNameToIonHeap failed: %d\n", ret);
        goto ERROR_OUT;
    }



    AW_MEM_INIT_LIST_HEAD(&g_pAllocContext->list);

SUCCEED_OUT:
    g_pAllocContext->ref_cnt++;
    return 0;

ERROR_OUT:

    if (g_pAllocContext != NULL) {
        free(g_pAllocContext);
        g_pAllocContext = NULL;
    }


    return -1;
}

int IonAllocClose()
{
    struct aw_mem_list_head *pos, *q;
    ion_buffer_node *tmp;

    //printf("\n===IonAllocClose \n");

    if (--g_pAllocContext->ref_cnt <= 0) {
        printf("pid: %d, release g_pAllocContext = %p \n", getpid(), g_pAllocContext);

        aw_mem_list_for_each_safe(pos, q, &g_pAllocContext->list)
        {
            tmp = aw_mem_list_entry(pos, ion_buffer_node, i_list);
            printf("IonAllocClose del item phy = 0x%lx vir = 0x%lx, size = %d \n", tmp->phy, tmp->vir, tmp->size);
            aw_mem_list_del(pos);
            free(tmp);
        }
        FreeDmabufHeapBufferAllocator(bufferAllocator);
        free(g_pAllocContext);
        g_pAllocContext = NULL;
    } else {
        printf("ref cnt: %d > 0, do not free \n", g_pAllocContext->ref_cnt);
    }
    return 0;
}

/* return virtual address: 0 failed */
unsigned long IonAlloc(int size)
{
    aw_ion_dma_allocation_info_t alloc_data;

    unsigned long addr_phy = 0;
    unsigned long addr_vir = 0;
    ion_buffer_node * alloc_buffer = NULL;
    int ret = 0;
    if (g_pAllocContext == NULL) {
        printf("IonAlloc do not opened, should call ion_alloc_open() before ion_alloc(size) \n");
        goto ALLOC_OUT;
    }

    if (size <= 0) {
        printf("can not alloc size 0 \n");
        goto ALLOC_OUT;
    }

    alloc_data.len = (size_t)size;

    alloc_data.fd = DmabufHeapAllocSystem(bufferAllocator, true /* cpu_access */, alloc_data.len, alloc_data.heap_id_mask, 0);
    if (alloc_data.fd < 0) {
        printf("ION_IOC_ALLOC ret:%d error:%s ",  ret, strerror(errno));
        goto ALLOC_OUT;
    }
    /* mmap to user */
    addr_vir = (unsigned long)mmap(NULL, alloc_data.len, PROT_READ | PROT_WRITE, MAP_SHARED, alloc_data.fd, 0);
    if ((unsigned long)MAP_FAILED == addr_vir) {
        printf("mmap err, ret %d\n", (unsigned int)addr_vir);
        addr_vir = 0;
        goto ALLOC_OUT;
    }

    alloc_buffer = (ion_buffer_node *)malloc(sizeof(ion_buffer_node));
    if (alloc_buffer == NULL) {
        printf("malloc buffer node failed");

        /* unmmap */
        ret = munmap((void*)addr_vir, alloc_data.len);
        if (ret)
            printf("munmap err, ret %d\n", ret);

        /* close dmabuf fd */
        close(alloc_data.fd);

        addr_phy = 0;
        addr_vir = 0; /* value of MAP_FAILED is -1, should return 0 */

        goto ALLOC_OUT;
    }


    alloc_buffer->phy 	= addr_phy;
    alloc_buffer->vir 	= addr_vir;
    alloc_buffer->size	= size;
    alloc_buffer->fd = alloc_data.fd;

    printf("ionAlloc vir=%lx phy=%lx, size %d, fd %d\n", addr_vir, addr_phy,size, alloc_data.fd);

    aw_mem_list_add_tail(&alloc_buffer->i_list, &g_pAllocContext->list);

ALLOC_OUT:
    return addr_vir;
}

int IonFree(void *pbuf)
{
    int flag = 0;
    unsigned long addr_vir = (unsigned long)pbuf;
    ion_buffer_node *tmp;
    int nFreeSize = 0;
    //printf("\n===IonFree \n");
    if (0 == pbuf) {
        printf("can not free NULL buffer \n");
        return 0;
    }

    if (g_pAllocContext == NULL) {
        printf("IonAlloc do not opened, should call ion_alloc_open() before ion_alloc(size) \n");
        return 0;
    }

    aw_mem_list_for_each_entry(tmp, &g_pAllocContext->list, i_list)
    {
        if (tmp->vir == addr_vir) {
           /*unmap user space*/
            if (munmap(pbuf, tmp->size) < 0) {
                printf("munmap 0x%p, size: %d failed \n", (void*)addr_vir, tmp->size);
            }
            nFreeSize = tmp->size;

            /*close dma buffer fd*/
            close(tmp->fd);

            aw_mem_list_del(&tmp->i_list);
            free(tmp);
            flag = 1;
            break;
        }
    }

    if (0 == flag)
        printf("IonFree failed, do not find virtual address: 0x%lx \n", addr_vir);
    return nFreeSize;
}

int IonVir2fd(void *pbuf)
{
    int flag = 0, fd = -1;
    unsigned long addr_vir = (unsigned long)pbuf;
    ion_buffer_node * tmp;

    if (0 == pbuf) {
        printf("can not vir2phy NULL buffer \n");
        return 0;
    }

    aw_mem_list_for_each_entry(tmp, &g_pAllocContext->list, i_list)
    {
        if (addr_vir >= tmp->vir && addr_vir < tmp->vir + tmp->size) {
            fd = tmp->fd;
            // printf("ion mem vir = 0x%p, fd = %d\n", (void*)addr_vir, fd);
            flag = 1;
            break;
        }
    }

    if (0 == flag)
        printf("IonVir2fd failed, do not find virtual address: 0x%lx \n", addr_vir);

    return fd;
}


unsigned long IonVir2phy(void *pbuf)
{
    int flag = 0;
    unsigned long addr_vir = (unsigned long)pbuf;
    unsigned long addr_phy = 0;
    ion_buffer_node * tmp;

    if (0 == pbuf) {
        printf("can not vir2phy NULL buffer \n");
        return 0;
    }

    aw_mem_list_for_each_entry(tmp, &g_pAllocContext->list, i_list)
    {
        if (addr_vir >= tmp->vir && addr_vir < tmp->vir + tmp->size) {
            addr_phy = tmp->phy + addr_vir - tmp->vir;
            printf("IonVir2phy tmp->phy%p + addr_vir%p - tmp->vir%p \n",(void*)tmp->phy,(void*)addr_vir,(void*)tmp->vir);
            printf("IonVir2phy phy= 0x%p vir= 0x%p \n", (void*)addr_phy, (void*)addr_vir);
            flag = 1;
            break;
        }
    }

    if (0 == flag)
        printf("IonVir2phy failed, do not find virtual address: 0x%lx \n", addr_vir);

    return addr_phy;
}

unsigned long IonPhy2vir(void *pbuf)
{
    int flag = 0;
    unsigned long addr_vir = 0;
    unsigned long addr_phy = (unsigned long)pbuf;
    ion_buffer_node * tmp;

    if (0 == pbuf) {
        printf("can not phy2vir NULL buffer \n");
        return 0;
    }

    aw_mem_list_for_each_entry(tmp, &g_pAllocContext->list, i_list)
    {
        if (addr_phy >= tmp->phy && addr_phy < tmp->phy + tmp->size) {
            addr_vir = tmp->vir + addr_phy - tmp->phy;
            flag = 1;
            break;
        }
    }

    if (0 == flag)
        printf("IonPhy2vir failed, do not find physical address: 0x%lx \n", addr_phy);

    return addr_vir;
}



