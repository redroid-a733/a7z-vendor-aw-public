#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/types.h>
#include <sys/stat.h>
#include <fcntl.h>
#include <sys/ioctl.h>
#include <linux/usbdevice_fs.h>
#include <unistd.h>

struct usb_dev_ent {
	int bus;
	int addr;
	char *Speed;
	int MaxPort;
	int level;
	int parent;
	int uport;
	unsigned int PID;
	unsigned int VID;
	char *port[16];
} hub_list[16];

static const char usbfs_path[] = "/sys/kernel/debug/usb";
static char sHS[] = "High-Speed";
static char sFS[] = "Full-Speed";
static char sLS[] = "Low-Speed";

/** Map to Test Mode Selector code */
static const char *sTestModes[] = {
	"Test_J",
	"Test_K",
	"Test_SE0_NAK",
	"Test_Packet",
	"Test_Force_Enable",
};

int GetDField(char *haystack, char *needle)
{
	char *tmp;
	int val, skip;

	skip = strlen(needle);
	tmp = strstr(haystack, needle);
	if (tmp != NULL) {
		if(sscanf((char *)(tmp + skip), "%d", &val) == EOF)
		val = -1;
	} else
		val = -1;
	return val;
}

float GetFField(char *haystack, char *needle)
{
	char *tmp;
	float val;
	int skip;

	skip = strlen(needle);
	tmp = strstr(haystack, needle);
	if (tmp != NULL) {
		if(sscanf((char *)(tmp + skip), "%f", &val) == EOF)
			val = -1;
	} else
		val = -1;
	return val;
}

float GetXField(char *haystack, char *needle)
{
	char *tmp;
	unsigned int val;
	int skip;

	skip = strlen(needle);
	tmp = strstr(haystack, needle);
	if (tmp != NULL) {
		if(sscanf((char *)(tmp + skip), "%x", &val) == EOF)
			val = 0;
	} else
		val = 0;
	return val;
}

int main (int argc, char **argv)
{
	FILE *tfd;
	char t_buf[256], s_buff[256];
	int ix, curr_lev, itop, in_T, iEnt, iPort, fd;
	float ftmp;
	int i, test_mode;

	struct usbdevfs_ctrltransfer req;
	__u16 Status[2];
	long ret;

	sprintf(s_buff, "%s/devices", usbfs_path);
	tfd = fopen(s_buff, "r");
	if (tfd == NULL) {
		perror(usbfs_path);
		printf("LinuxEye - \tplease mount %s first by\n", usbfs_path);
		printf("\t\tissuing the following command (as root);\n");
		printf("\n");
		printf("\tmount -t debugfs none /sys/kernel/debug\n");
		return -1;
	}

	// List all valid candidates - hubs
	itop = 0;
	in_T = 0;

	while (!feof(tfd)) {
		//逐行读取
		fgets(t_buf, 256, tfd);
		if (t_buf[0] == 'T') {
			//整形
			hub_list[itop].level = GetDField(t_buf, "Lev=" );
			hub_list[itop].MaxPort = GetDField(t_buf, "MxCh=");
			hub_list[itop].bus = GetDField(t_buf, "Bus=" );
			hub_list[itop].addr = GetDField(t_buf, "Dev#=");
			hub_list[itop].parent = GetDField(t_buf, "Prnt=");
			hub_list[itop].uport = GetDField(t_buf, "Port=");
			//浮点型
			ftmp = GetFField(t_buf, "Spd=");

			if (ftmp == 480)
				hub_list[itop].Speed = sHS; //高速
			else if (ftmp == 12)
				hub_list[itop].Speed = sFS; //全速
			else if (ftmp == 1.5)
				hub_list[itop].Speed = sLS; //低速
			else
				hub_list[itop].Speed = NULL;

			if (hub_list[itop].level == 0)
				in_T = 0;
			else {
				in_T = (hub_list[itop].MaxPort != 0);
				if (hub_list[itop].level > 1) {
					for (ix = 0; ix < itop; ix++) {
						if ((hub_list[ix].bus == hub_list[itop].bus) && (hub_list[ix].addr == hub_list[itop].parent))
							(hub_list[ix].port)[hub_list[itop].uport] = hub_list[itop].Speed;
					}
				}
			}
		} else if (in_T) {
			if (t_buf[0] == 'D') {
				if(GetDField(t_buf, "Cls=") != 9)
					in_T = 0;
			} else if (t_buf[0] == 'P') {
				hub_list[itop].VID = GetXField(t_buf, "Vendor=");
				hub_list[itop].PID = GetXField(t_buf, "ProdID=");
				in_T = 0;
				for (ix = 0; ix < 16; ix++) 
					(hub_list[itop].port)[ix] = NULL;
				itop++;
			}
		}
	}

	fclose(tfd); //关闭打开的文件描述符

	if (itop > 0) {
		printf("\n");
		printf("LinuxEye - select one of the following hub for testing.\n\n");
		for (ix = 0; ix < itop; ix++) {
			printf("\t[%2d]	   %d-port %s hub at tier %d of Bus %d\n", ix, hub_list[ix].MaxPort, hub_list[ix].Speed,
				hub_list[ix].level + 1, hub_list[ix].bus);
			printf("\t	  (VID: %04X, PID: %04X, Address: %d)\n\n", hub_list[ix].VID, hub_list[ix].PID, hub_list[ix].addr);
		}
		printf("Please enter [0 ~ %d] to select a hub or 'q' to quit: ", itop - 1);

		iEnt = -1;
		if (scanf("%d", &iEnt) == EOF)
			exit(0);
		if ((iEnt < 0) || (iEnt >= itop)) {
			printf("Errorneoue Hub Selection ----> %d\n", iEnt);
			exit(-1);
		}
	} else {
		printf("LinuxEye - Nothing suitable for this testing.\n");
		exit(0);
	}

	printf("\n");

	for (ix = 0; ix < hub_list[iEnt].MaxPort; ix++) {
		if ((hub_list[iEnt].port)[ix] == NULL)
			printf("\t\t[%2d] is open\n", ix+1);
		else
			printf("\t\t[%2d] is connected to %s device\n", ix+1, (hub_list[iEnt].port)[ix]);
	}

	printf("Please enter [1 ~ %d] to select a port or 'q' to quit: ", hub_list[iEnt].MaxPort);

	if (scanf("%d", &iPort) == EOF)
		exit(0);

	printf("\n");

	if ((iPort < 1) || (iPort > hub_list[iEnt].MaxPort)) {
		printf("Errorneous port selection ----> %d\n", iPort);
		exit(-1);
	} else if ((hub_list[iEnt].port)[iPort-1] != NULL) {
		printf("Cannot test a port with device on it --> ");
		printf("(port %d: %s devices)\n", iPort, (hub_list[iEnt].port)[iPort-1]);
		exit(-1);
	}

	/* Test Mode Selector */
	for (i = 0; i < 5; i++)
		printf (" %d: %s\n", i+1, sTestModes[i]);

	fputs ("Please enter [1 ~ 5] to select Test Mode or 'q' to quit: ", stdout);

	test_mode = 0;
	if (scanf("%d", &test_mode) != 1) //成功读取到显示1
		exit (0);

	//判断获取到的值是否合法
	if (test_mode < 1 || 5 < test_mode) {
		printf ("Invalid test mode: %d", test_mode);
		exit(-1);
	}

	sprintf(s_buff, "/dev/bus/usb/%03d/%03d", hub_list[iEnt].bus, hub_list[iEnt].addr);
	fd = open(s_buff, O_RDWR);
	if (fd < 0) {
		perror(s_buff);
		return -1;
	}

	// Enable remote wakeup
	req.bRequestType = 0x00;
	req.bRequest = 3;
	req.wValue = 1;
	req.wIndex = 0;
	req.wLength = 0;
	req.data = NULL;

	ret = ioctl(fd, USBDEVFS_CONTROL, &req);

	// Set all other ports to be SUSPEND
	for (ix = 1; ix <= hub_list[iEnt].MaxPort; ix++) {
		if (ix != iPort) {
			// Check port status
			Status[0] = 0;
			Status[1] = 0;
			req.bRequestType = 0xA3;
			req.bRequest = 0;
			req.wValue = 0;
			req.wIndex = ix;
			req.wLength = 4;
			req.data = Status;
			ret = ioctl(fd, USBDEVFS_CONTROL, &req);
			// printf("\tPort (%d) Status: %04X\n", ix, Status[0]);

			if (Status[0] & 0x0002) {
				req.bRequestType = 0x23;
				req.bRequest = 3;
				req.wValue = 2;
				req.wIndex = ix;
				req.wLength = 0;
				req.data = NULL;
				ret = ioctl(fd, USBDEVFS_CONTROL, &req);

				// Check port status
				Status[0] = 0;
				Status[1] = 0;
				req.bRequestType = 0xA3;
				req.bRequest = 0;
				req.wValue = 0;
				req.wIndex = ix;
				req.wLength = 4;
				req.data = Status;
				ret = ioctl(fd, USBDEVFS_CONTROL, &req);
				// printf("\t\tset to SUSPEND (%04X)\n", Status[0]);
			}
		}
	}

	// Set port to send test packet
	req.bRequestType = 0x23;
	req.bRequest = 3;
	req.wValue = 21;
	req.wIndex = (test_mode << 8) + iPort;
	req.wLength = 0;
	req.data = NULL;

	ret = ioctl(fd, USBDEVFS_CONTROL, &req);
	// Get port status
	Status[0] = 0;
	Status[1] = 0;

	while (!(Status[0] & 0x800)) {
		req.bRequestType = 0xA3;
		req.bRequest = 0;
		req.wValue = 0;
		req.wIndex = iPort;
		req.wLength = 4;
		req.data = Status;
		ret = ioctl(fd, USBDEVFS_CONTROL, &req);
		// printf("\tPort (%d) Status: %04X\n", iPort, Status[0]);
	}

	printf("LinuxEye - Start %s on port %d of device %d on bus %d\n",
		sTestModes[test_mode-1],iPort, hub_list[iEnt].addr, hub_list[iEnt].bus);

	while (t_buf[0] != 'q') {
		printf("\t\tType 'q' to stop the test: ");
		scanf("%s", t_buf);
	}
	ret = ioctl(fd, USBDEVFS_RESET, NULL);
	exit (0);
}

