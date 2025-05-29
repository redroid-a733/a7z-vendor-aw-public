#include <stdio.h>
#include <string.h>
#include <stdlib.h>
#include <errno.h>
#include <unistd.h>
#include <time.h>
#include <sys/time.h>
#include <signal.h>
#include <sched.h>
#include <fcntl.h>
#include <sys/stat.h>
#include <sys/types.h>
#include <dirent.h>

#include <cutils/properties.h>
#include <cutils/klog.h>

#define MTOP_VERSION "2.0"
#define NPD_FIFO_LENGTH 16

typedef struct NodeInfo {
	int	 id;
	char *name;
	FILE *fp;
	unsigned int curcnt;
	unsigned int precnt;
	unsigned long long delta;
	unsigned long long delta_latency_wr;
	unsigned long long delta_latency_rd;
	unsigned long long delta_bw_wr;
	unsigned long long delta_bw_rd;
	unsigned long long delta_cmd_wr;
	unsigned long long delta_cmd_rd;
} NodeInfo;

typedef struct NodeUnit {
	int	 id;
	char *name;
	unsigned int div;
} NodeUnit;

#define devfreq_path "/sys/class/devfreq/"
#define MAX_PATH_LEN (256)
static char dest_path[MAX_PATH_LEN] = {0};
static char write_path[MAX_PATH_LEN] = {0};
static char govern_path[MAX_PATH_LEN] = {0};
static char last_min[64] = {0};
int bandwidth[32];
int latency_wr[32];
int latency_rd[32];
int bandwidth_wr[32];
int bandwidth_rd[32];
int cmd_wr[32];
int cmd_rd[32];
/**
 * NOTE: we allway put totddr at first array whether this node exit or not,
 * fot the totddr is caculated every time.
 */
NodeInfo nodeInfo_sun9i[] = {
	{ 0, "totddr",  NULL, 0, 0, 0},
	{ 1, "cpuddr0",  NULL, 0, 0, 0},
	{ 2, "gpuddr0",  NULL, 0, 0, 0},
	{ 3, "de_ddr0",  NULL, 0, 0, 0},
	{ 4, "vcfddr0",  NULL, 0, 0, 0},
	{ 5, "othddr0",  NULL, 0, 0, 0},
	{ 6, "cpuddr1",  NULL, 0, 0, 0},
	{ 7, "gpuddr1",  NULL, 0, 0, 0},
	{ 8, "de_ddr1",  NULL, 0, 0, 0},
	{ 9, "vcfddr1",  NULL, 0, 0, 0},
	{ 10, "othddr1",  NULL, 0, 0, 0},
};
NodeUnit nodeUnit_sun9i[] = {
	{ 0, "KB",  0},
	{ 1, "MB",  10},
};

NodeInfo nodeInfo_sun8i[] = {
	{ 0, "totddr", NULL, 0, 0, 0},
	{ 1, "cpuddr", NULL, 0, 0, 0},
	{ 2, "gpuddr", NULL, 0, 0, 0},
	{ 3, "de_ddr", NULL, 0, 0, 0},
	{ 4, "ve_ddr", NULL, 0, 0, 0},
	{ 6, "othddr", NULL, 0, 0, 0},
};
NodeUnit nodeUnit_sun8i[] = {
	{ 0, "KB",  0},
	{ 1, "MB",  1024},
};

NodeInfo nodeInfo_sun8ix[] = {
	{ 0, "totddr", NULL, 0, 0, 0},
	{ 1, "cpuddr", NULL, 0, 0, 0},
	{ 2, "gpuddr", NULL, 0, 0, 0},
	{ 3, "de_ddr", NULL, 0, 0, 0},
	{ 4, "ve_ddr", NULL, 0, 0, 0},
	{ 5, "csiddr", NULL, 0, 0, 0},
	{ 6, "othddr", NULL, 0, 0, 0},
};
NodeUnit nodeUnit_sun8ix[] = {
	{ 0, "KB",  0},
	{ 1, "MB",  1024},
};

NodeInfo nodeInfo_sun50i[] = {
	{ 0, "totddr", NULL, 0, 0, 0},
	{ 1, "cpuddr", NULL, 0, 0, 0},
	{ 2, "gpuddr", NULL, 0, 0, 0},
	{ 3, "de_ddr", NULL, 0, 0, 0},
	{ 4, "ve_ddr", NULL, 0, 0, 0},
	{ 5, "csiddr", NULL, 0, 0, 0},
	{ 6, "othddr", NULL, 0, 0, 0},
};
NodeUnit nodeUnit_sun50i[] = {
	{ 0, "KB",   0},
	{ 1, "MB",  1024},
};

NodeInfo nodeInfo_sun50iw9[] = {
	{ 0, "totddr", NULL, 0, 0, 0},
	{ 1, "cpuddr", NULL, 0, 0, 0},
	{ 2, "gpuddr", NULL, 0, 0, 0},
	{ 3, "de_ddr", NULL, 0, 0, 0},
	{ 4, "ve_ddr", NULL, 0, 0, 0},
	{ 5, "ve1_ddr", NULL, 0, 0, 0},
	{ 6, "csi0_ddr", NULL, 0, 0, 0},
	{ 7, "csi1_ddr", NULL, 0, 0, 0},
};

NodeInfo nodeInfo_sun50iw10[] = {
	{ -1, "total", NULL, 0, 0, 0},
	{ -1, "caltot", NULL, 0, 0, 0},
	{ -1, "cpu", NULL, 0, 0, 0},
	{ -1, "gpu", NULL, 0, 0, 0},
	{ -1, "de0", NULL, 0, 0, 0},
	{ -1, "de1", NULL, 0, 0, 0},
	{ -1, "ve", NULL, 0, 0, 0},
	{ -1, "csi", NULL, 0, 0, 0},
	{ -1, "isp", NULL, 0, 0, 0},
	{ -1, "g2d", NULL, 0, 0, 0},
	{ -1, "eink", NULL, 0, 0, 0},
};

NodeUnit nodeUnit_sun55i[] = {
	{ 0, "KB",   0},
	{ 1, "MB",  1024},
};

NodeInfo nodeInfo_sun55iw3[] = {
	{ -1, "total", NULL, 0, 0, 0},
	{ -1, "caltot", NULL, 0, 0, 0},
	{ -1, "cpu", NULL, 0, 0, 0},
	{ -1, "gpu", NULL, 0, 0, 0},
	{ -1, "npu", NULL, 0, 0, 0},
	{ -1, "de", NULL, 0, 0, 0},
	{ -1, "ve_r", NULL, 0, 0, 0},
	{ -1, "ve_w", NULL, 0, 0, 0},
	{ -1, "g2d", NULL, 0, 0, 0},
	{ -1, "isp", NULL, 0, 0, 0},
	{ -1, "csi", NULL, 0, 0, 0},
};

NodeUnit nodeUnit_sun60i[] = {
	{ 0, "KB",   0},
	{ 1, "MB",  1024},
};

NodeInfo nodeInfo_sun60iw2[] = {
	{ -1, "total", NULL, 0, 0, 0},
	{ -1, "caltot", NULL, 0, 0, 0},
	{ -1, "cpu0", NULL, 0, 0, 0},
	{ -1, "cpu1", NULL, 0, 0, 0},
	{ -1, "gpu", NULL, 0, 0, 0},
	{ -1, "npu", NULL, 0, 0, 0},
	{ -1, "de", NULL, 0, 0, 0},
	{ -1, "eink", NULL, 0, 0, 0},
	{ -1, "ve0", NULL, 0, 0, 0},
	{ -1, "ve1", NULL, 0, 0, 0},
	{ -1, "ve2", NULL, 0, 0, 0},
	{ -1, "g2d", NULL, 0, 0, 0},
	{ -1, "isp", NULL, 0, 0, 0},
	{ -1, "csi", NULL, 0, 0, 0},
};

NodeUnit nodeUnit_sun65i[] = {
	{ 0, "KB",   0},
	{ 1, "MB",  1024},
};

NodeInfo nodeInfo_sun65iw1[] = {
	{ -1, "total", NULL, 0, 0, 0},
	{ -1, "caltot", NULL, 0, 0, 0},
	{ -1, "cpu", NULL, 0, 0, 0},
	{ -1, "isp", NULL, 0, 0, 0},
	{ -1, "de", NULL, 0, 0, 0},
	{ -1, "ve", NULL, 0, 0, 0},
	{ -1, "g2d", NULL, 0, 0, 0},
	{ -1, "gpu", NULL, 0, 0, 0},
	{ -1, "csi", NULL, 0, 0, 0},
	{ -1, "elink", NULL, 0, 0, 0},
	{ -1, "iommu", NULL, 0, 0, 0},
	{ -1, "pcie", NULL, 0, 0, 0},
};

NodeInfo *nodeInfo;
NodeUnit *nodeUnit;

#define npd_sun55i_length 8
char npd_sun55i[npd_sun55i_length][10] = {
	"CPU",
	"GPU",
	"DE",
	"ISP",
	"VE_R",
	"VE_RW",
	"G2D",
	"CSI"
};

unsigned int max;
unsigned long long total;
unsigned long long idx;
int npd_init = 0;
int nodeCnt;
float npd_delay;
float npd_num_value;
float delay;
int iter;
int mUnit = 0;
int latency;
int detail;
bool tbandwidth = false;
bool show_duration =false;
char output_fn[256];
FILE *output_fp;

int nhardware;
char path_prefix[256];
char origov[64];

#define GTBUS_PMU_DIR "/sys/devices/platform/GTBUS_PMU"
#define MBUS_PMU_DIR "/sys/class/hwmon/mbus_pmu/device"
#define HWMON0_DIR "/sys/class/hwmon/hwmon0"
#define HWMON1_DIR "/sys/class/hwmon/hwmon1"
#define PMU_HWMON0_DIR "/sys/class/nsi-pmu/hwmon0"
#define DEVFREQ_GOVERNOR_DIR "/sys/class/devfreq/sunxi-dmcfreq/governor"

static int mtop_baner();
static int mtop_read();
static int mtop_read_bandwidth();
static int mtop_read_bandwidth_rd();
static int mtop_read_bandwidth_wr();
static int mtop_read_latency_rd();
static int mtop_read_latency_wr();
static int mtop_read_cmd_wr();
static int mtop_read_cmd_rd();
static void mtop_nsi_update_detail();
static void mtop_post();
static void mtop_update();
static void mtop_nsi_update();

static void get_path(void)
{
	if (access(PMU_HWMON0_DIR, F_OK))
		strncpy(path_prefix, HWMON0_DIR, sizeof(path_prefix));
	else
		strncpy(path_prefix, PMU_HWMON0_DIR, sizeof(path_prefix));

}

static void set_npd_num(float num)
{
	char command[512];
	char npd_num[128];

	sprintf(npd_num, "/sys/class/npd-pmu/hwmon0/npd_num");
	sprintf(command, "echo %d > %s",(int)num, npd_num);
	system(command);
}

static void set_npd_period(float time)
{
	char command[512];
	char pmu_timer[128];

	sprintf(pmu_timer, "/sys/class/npd-pmu/hwmon0/period");
	sprintf(command, "echo %d > %s",(int)(time * 1000 * 1000), pmu_timer);
	system(command);
}

/* support total bandwidth update */
static void mtop_npd_update(void)
{
	int i;
	float fbandwidth[9] = {0.0};

	for (i = 0; i < 9; i++) {
		fbandwidth[i] = mUnit > 0 ? (float)bandwidth[i] / 1024 / 1024: (float)bandwidth[i];
		fprintf(stdout, "%-18.2f", fbandwidth[i]);
	}

	fprintf(stdout, "\n");

}

/* support total bandwidthe show */
static char npd_bandwidth_buf[192 * 16];
static FILE *npd_file = NULL;
static void mtop_npd_read_bandwidth(void)
{
	char path[256];
	int i = 0, j = 0, k = 0;
	char bwbuf[32][16];
	char *p = NULL;

	snprintf(path, sizeof(path), "/sys/class/npd-pmu/hwmon0/npd_%s", "bandwidth");

	if (!npd_file)
		npd_file = fopen(path, "r");

	if (!npd_file)
		return ;

	fseek(npd_file, 0, SEEK_SET);
	fgets(npd_bandwidth_buf, 192 * 16, npd_file);
	p = strtok(npd_bandwidth_buf, " ");
	for (k = 1; k <= 16; k++) {
		for (i = 0; i < 9; i++) {
			if (p != NULL) {
				memcpy(bwbuf[i], p, 16);
				bandwidth[i] = 0;
				for (j = 0; bwbuf[i][j] >='0' && bwbuf[i][j] <= '9'; j++) {
					bandwidth[i] = 10 * bandwidth[i] + (bwbuf[i][j] - '0');
				}
				p = strtok(NULL, " ");
			}
		}
		mtop_npd_update();
	}

}

static void set_nsi_pmu_timer(float time)
{
	char command[512];
	char pmu_timer[128];

	sprintf(pmu_timer, "%s/pmu_timer", path_prefix);
	sprintf(command, "echo %d > %s",(int)(time*1000*1000), pmu_timer);
	system(command);
}

static int get_nsi_pmu_id()
{
	char path[128];
	char buf[512];
	char bwbuf[32][16];
	char *p;
	int i = 0, j= 0;
	FILE *file = NULL;


	sprintf(path, "%s/available_pmu", path_prefix);
	file = fopen(path, "r");
	if (!file)
		return -1;
	fseek(file, 0, SEEK_SET);
	fgets(buf, 512, file);
	for (p = strtok(buf, " "); p != NULL; p = strtok(NULL, " "), i++) {
		memcpy(bwbuf[i], p, 16);
		for (j= 0; j < nodeCnt; j++) {
			if(!strcmp(nodeInfo[j].name, bwbuf[i])) {
				nodeInfo[j].id = i;
				break;
			}
		}
	}
	fclose(file);

	return 0;
}

static void usage(char *program)
{
	fprintf(stdout, "\n");
	fprintf(stdout, "Usage: %s [-n iter] [-d delay] [-m] [-o FILE] [-h]\n", program);
	fprintf(stdout, "    -n NUM   Updates to show before exiting.\n");
	fprintf(stdout, "    -d NUM   Seconds to wait between update.\n");
	fprintf(stdout, "    -t show duration time.\n");
	fprintf(stdout, "    -m unit: %s\n", mUnit ? nodeUnit[1].name : nodeUnit[0].name);
	fprintf(stdout, "    -o FILE  Output to a file.\n");
	fprintf(stdout, "    -v Display mtop version.\n");
	fprintf(stdout, "    -s sample npd bandwidth\n");
	fprintf(stdout, "    -i sample pmu latency detail\n");
	fprintf(stdout, "    -h Display this help screen.\n");
	fprintf(stdout, "\n");
}

static void version(void)
{
	fprintf(stdout, "\n");
	fprintf(stdout, "mtop version: %s\n", MTOP_VERSION);
	fprintf(stdout, "hardware support: sunxi platform \n");
	fprintf(stdout, "last update time : 2024-02-20 \n");
	fprintf(stdout, "\n");
}

void set_dmcfreq(char * freq_name)
{
	DIR *devfreq_dir = NULL;
	struct dirent *dp = NULL;
	int fd;
	char readbuffer[64] = {0};

	if (!(devfreq_dir = opendir(devfreq_path))) {
		return;
	}

	while((dp = readdir(devfreq_dir)) != NULL) {
		if ((!strncmp(dp->d_name, ".", 1)) ||
			(!strncmp(dp->d_name, "..", 2))) {
			continue;
		}

		if (strstr(dp->d_name, "dmcfreq")) {
			strcpy(dest_path, devfreq_path);
			strcat(dest_path, dp->d_name);
			strcpy(write_path, dest_path);
			strcpy(govern_path, dest_path);
			strcat(dest_path, freq_name);
			closedir(devfreq_dir);
			break;
		}
	}
	strcat(govern_path, "/governor");
	if (!(strcmp(freq_name, "/max_freq"))) {
		chmod(govern_path, 0444);
		printf("set devfreq governor node 0444!\n");
	}

	fd = open(dest_path, O_RDONLY);
	if (fd < 0) {
		return;
	}

	read(fd, readbuffer, sizeof(readbuffer));
	close(fd);

	strcat(write_path, "/min_freq");

	fd = open(write_path, O_RDWR);
	if (fd < 0) {
		return;
	}

	if (!(strcmp(freq_name, "/max_freq"))) {
		/* here record init mini vlaue */
		read(fd, last_min, sizeof(last_min));
		write(fd, readbuffer, strlen(readbuffer));
		printf("set min_freq to max_freq value!\n");
	}

	/* here restore init mini value */
	if (!(strcmp(freq_name, "/min_freq"))) {
		write(fd, last_min, strlen(last_min));
		printf("\nrestore min_freq value!\n");
	}
	close(fd);
}

void handle_signal(int signal_num)
{
	/* "/min_freq" is part of read path */
	set_dmcfreq("/min_freq");
	chmod(govern_path, 0644);
	printf("restore devfreq governor node 0644! signal_num %d\n", signal_num);
	exit(0);
}

int main(int argc, char *argv[])
{
	int i;
	char hardware[PROPERTY_VALUE_MAX];
	unsigned long duration, duration_detail, max_duration = 0;
	struct timeval cur_t, pre_t;
	struct timeval cur_t_detail, pre_t_detail;
	pid_t pid = getpid();
	struct sched_param param;
	param.sched_priority = sched_get_priority_max(SCHED_RR);
	sched_setscheduler(pid, SCHED_RR, &param);

	signal(SIGINT, handle_signal);
	signal(SIGTSTP, handle_signal);
	signal(SIGQUIT, handle_signal);
	signal(SIGABRT, handle_signal);
	signal(SIGTERM, handle_signal);
	/* "/max_freq" is part of read path */
	set_dmcfreq("/max_freq");

	property_get("ro.hardware", hardware, "sun9i");

	if (!strncmp(hardware, "sun9i", strlen("sun9i"))) {
		nhardware = 0;
		nodeCnt = sizeof(nodeInfo_sun9i)/sizeof(nodeInfo_sun9i[0]);
		strncpy(path_prefix, GTBUS_PMU_DIR, sizeof(path_prefix));
		nodeInfo = nodeInfo_sun9i;
		nodeUnit = nodeUnit_sun9i;
	} else if (!strncmp(hardware, "sun8i", strlen("sun8i"))) {
		nhardware = 1;
		nodeCnt = sizeof(nodeInfo_sun8i)/sizeof(nodeInfo_sun8i[0]);
		strncpy(path_prefix, MBUS_PMU_DIR, sizeof(path_prefix));
		nodeInfo = nodeInfo_sun8i;
		nodeUnit = nodeUnit_sun8i;
	} else if (!strncmp(hardware, "sun8iw11p1", strlen("sun8iw11p1"))) {
		nhardware = 1;
		nodeCnt = sizeof(nodeInfo_sun8ix)/sizeof(nodeInfo_sun8ix[0]);
		strncpy(path_prefix, MBUS_PMU_DIR, sizeof(path_prefix));
		nodeInfo = nodeInfo_sun8ix;
		nodeUnit = nodeUnit_sun8ix;
        } else if (!strncmp(hardware, "sun8iw15p1", strlen("sun8iw15p1"))) {
                nhardware = 1;
                nodeCnt = sizeof(nodeInfo_sun8ix)/sizeof(nodeInfo_sun8ix[0]);
                strncpy(path_prefix, HWMON0_DIR, sizeof(path_prefix));
                nodeInfo = nodeInfo_sun8ix;
                nodeUnit = nodeUnit_sun8ix;
	} else if (!strncmp(hardware, "sun50i", strlen("sun50i"))) {
		nhardware = 2;
		nodeCnt = sizeof(nodeInfo_sun50i)/sizeof(nodeInfo_sun50i[0]);
		if (!strncmp(hardware, "sun50iw6", strlen("sun50iw6")))
			strncpy(path_prefix, HWMON0_DIR, sizeof(path_prefix));
		else
			strncpy(path_prefix, HWMON1_DIR, sizeof(path_prefix));
		if (!strncmp(hardware, "sun50iw9", strlen("sun50iw9"))) {
			nodeInfo = nodeInfo_sun50iw9;
			nodeCnt = sizeof(nodeInfo_sun50iw9)/sizeof(nodeInfo_sun50iw9[0]);
			get_path();
		} else if (!strncmp(hardware, "sun50iw10", strlen("sun50iw10"))) {
			nodeInfo = nodeInfo_sun50iw10;
			nodeCnt = sizeof(nodeInfo_sun50iw10)/sizeof(nodeInfo_sun50iw10[0]);
			get_path();
		} else
			nodeInfo = nodeInfo_sun50i;
		nodeUnit = nodeUnit_sun50i;
	} else if (!strncmp(hardware, "sun55iw3", strlen("sun55iw3"))) {
			nodeInfo = nodeInfo_sun55iw3;
			nodeUnit = nodeUnit_sun55i;
			nodeCnt = sizeof(nodeInfo_sun55iw3)/sizeof(nodeInfo_sun55iw3[0]);
			get_path();
	} else if (!strncmp(hardware, "sun60iw2", strlen("sun60iw2"))) {
			nodeInfo = nodeInfo_sun60iw2;
			nodeUnit = nodeUnit_sun60i;
			nodeCnt = sizeof(nodeInfo_sun60iw2)/sizeof(nodeInfo_sun60iw2[0]);
			get_path();
	} else if (!strncmp(hardware, "sun65iw1", strlen("sun65iw1"))) {
			nodeInfo = nodeInfo_sun65iw1;
			nodeUnit = nodeUnit_sun65i;
			nodeCnt = sizeof(nodeInfo_sun65iw1)/sizeof(nodeInfo_sun65iw1[0]);
			get_path();
	} else {
		fprintf(stdout, "not supported platform, deal as sun8i platform!\n");
	}
	/*
	 * linux4.4 use /sys/class/hwmon/hwmon0
	 */
	{
		FILE *check_file;
		check_file = fopen(path_prefix, "r");
		if (check_file == NULL) {
			memset(path_prefix, 0, sizeof(path_prefix));
			strncpy(path_prefix, HWMON0_DIR, sizeof(path_prefix));
		}
		else {
			fclose(check_file);
		}
	}

	max = 0;
	total = 0;
	idx = 0;

	delay = 1;
	npd_delay = 1;
	npd_num_value = 1;
	iter = -1;
	mUnit = 0;
	latency = 0;
	memset(output_fn, 0, sizeof(output_fn));
	output_fp = NULL;

	for (i = 1; i < argc; i++) {
		if (!strcmp(argv[i], "-n")) {
			if (i + 1 >= argc) {
				fprintf(stderr, "Option -n expects an argument.\n");
				usage(argv[0]);
				exit(-1);
			}
			iter = atoi(argv[++i]);
			continue;
		}

		if (!strcmp(argv[i], "-d")) {
			if (i + 1 >= argc) {
				fprintf(stderr, "Option -d expects an argument.\n");
				usage(argv[0]);
				exit(-1);
			}
			delay = atof(argv[++i]);
			continue;
		}

		if (!strcmp(argv[i], "-m")) {
			mUnit = 1;
			continue;
		}

		if (!strcmp(argv[i], "-t")) {
			show_duration = true;
			continue;
		}

		if (!strcmp(argv[i], "-l")) {
			latency = 1;
			continue;
		}

		if (!strcmp(argv[i], "-i")) {
			detail = 1;
			continue;
		}

		if (!strcmp(argv[i], "-o")) {
			if (i + 1 >= argc) {
				fprintf(stderr, "Option -o expects an argument.\n");
				usage(argv[0]);
				exit(-1);
			}
			strncpy(output_fn, argv[++i], 256);
			continue;
		}

		if (!strcmp(argv[i], "-v")) {
			version();
			exit(0);
		}

		if (!strcmp(argv[i], "-h")) {
			usage(argv[0]);
			exit(0);
		}

		if (!strcmp(argv[i], "-s")) {
			if (i + 1 < argc) {
				if ((argv[i + 1][0] <= '9') && (argv[i + 1][0] >= '1')) {
					npd_num_value = atof(argv[++i]);
				}
			}
			npd_init = 1;
			tbandwidth = 1;
			continue;
		}

		fprintf(stderr, "Invalid argument \"%s\".\n", argv[i]);
		usage(argv[0]);
		exit(-1);
	}

	fprintf(stdout, "\n");
	fprintf(stdout, "iter: %d\n", iter);
	fprintf(stdout, "delay: %2.6f\n", delay);
	if (npd_init) {
		fprintf(stdout, "unit: %s\n", mUnit ? nodeUnit[1].name : "byte");
	} else {
		fprintf(stdout, "unit: %s\n", mUnit ? nodeUnit[1].name : nodeUnit[0].name);
	}
	fprintf(stdout, "output: %s\n", output_fn);
	fprintf(stdout, "\n");

	if (output_fn[0]) {
		output_fp = fopen(output_fn, "w");
		if (NULL == output_fp) {
			fprintf(stdout, "Could not open file %s: %s\n", output_fn, strerror(errno));
			exit(-1);
		}

		mtop_baner();
	}

	if (!strncmp(hardware, "sun50iw10", strlen("sun50iw10")) ||
		!strncmp(hardware, "sun55i", strlen("sun55i")) ||
		!strncmp(hardware, "sun60i", strlen("sun60i")) ||
		!strncmp(hardware, "sun65i", strlen("sun65i"))) {
		set_nsi_pmu_timer(delay);
		npd_delay = delay * npd_num_value;
		if (npd_init == 1) {
			set_npd_period(npd_delay);
			set_npd_num(npd_num_value);
			for (i = 0; i < npd_sun55i_length; i++) {
				fprintf(stdout, "%-18s", npd_sun55i[i]);
			}
			fprintf(stdout, "TOTAL\n");

			gettimeofday(&pre_t,NULL);
			while (1) {
				usleep(npd_delay * 1000 * 1000 * NPD_FIFO_LENGTH);
				if (tbandwidth == 1) {
					mtop_npd_read_bandwidth();
				}
				if (show_duration) {
					gettimeofday(&cur_t,NULL);
					duration = (cur_t.tv_sec - pre_t.tv_sec) * 1000000 + (cur_t.tv_usec - pre_t.tv_usec);
					pre_t = cur_t;
					fprintf(stdout, "duration: %lu ms\n\n", duration / 1000);
				}
			}
		}
		get_nsi_pmu_id();
		gettimeofday(&pre_t,NULL);
		while(1) {
			usleep(delay * 1000 * 1000);
			gettimeofday(&cur_t,NULL);
			duration = (cur_t.tv_sec - pre_t.tv_sec) * 1000000 + (cur_t.tv_usec - pre_t.tv_usec);
			pre_t = cur_t;
			if (duration > max_duration)
				max_duration = duration;
			if (show_duration) {
				printf("duration:%luus, max:%luus\n",duration, max_duration);
			}
			mtop_read_bandwidth();
			if (detail == 1) {
				gettimeofday(&pre_t_detail,NULL);
				mtop_read_bandwidth_rd();
				mtop_read_bandwidth_wr();
				mtop_read_latency_rd();
				mtop_read_latency_wr();
				mtop_read_cmd_wr();
				mtop_read_cmd_rd();
				mtop_nsi_update_detail();
				gettimeofday(&cur_t_detail,NULL);
				duration_detail = (cur_t_detail.tv_sec - pre_t_detail.tv_sec) * 1000000 + (cur_t_detail.tv_usec - pre_t_detail.tv_usec);
				if (duration_detail > duration) {
					fprintf(stdout, "The data may be inaccurate\n");
				}
			} else {
				mtop_nsi_update();
			}
		}
	} else {
		mtop_read();
		mtop_post();

		while (iter == -1 || iter-- > 0) {
			usleep(delay*1000*1000);
			mtop_read();
			mtop_update();
			mtop_post();
		}
	}

	if (output_fp) {
		fclose(output_fp);
	}

	return 0;
}

static int mtop_baner(void)
{
	int i;

	for (i = 1; i < nodeCnt; i++) {
		fwrite(nodeInfo[i].name, strlen(nodeInfo[i].name), 1, output_fp);
		if (i+1 < nodeCnt) {
			fwrite(" ", 1, 1, output_fp);
		}
	}

	fwrite("\n", 1, 1, output_fp);

	return 0;
}

static int node_path(int num)
{
	int try_num = 0;
	char path[256];

try:
	snprintf(path, sizeof(path), "%s/pmu_%s", path_prefix, nodeInfo[num].name);
	nodeInfo[num].fp = fopen(path, "r");
	if (nodeInfo[num].fp)
		return 0;

	if (try_num)
		return -1;

	memset(path_prefix, 0, sizeof(path_prefix));
	strncpy(path_prefix, HWMON1_DIR, sizeof(path_prefix));
	try_num++;
	goto try;
}

static int mtop_read_bandwidth_rd(void)
{
	char path[256];
	char buf[512];
	int i = 0, j= 0;
	char bwbuf[32][16];
	char *p;

	FILE *file = NULL;

	snprintf(path, sizeof(path), "%s/pmu_%s", path_prefix, "bandwidth_rd");
	file = fopen(path, "r");
	if (!file)
		return -1;
	fseek(file, 0, SEEK_SET);
	fgets(buf, 512, file);
	for (p = strtok(buf, " "); p != NULL; p = strtok(NULL, " "), i++) {
		memcpy(bwbuf[i], p, 16);
		bandwidth_rd[i] = 0;
		for (j = 0; bwbuf[i][j] >='0' && bwbuf[i][j] <= '9'; j++)
			bandwidth_rd[i] = 10 * bandwidth_rd[i] + (bwbuf[i][j] - '0');
	}
	fclose(file);

	return 0;
}

static int mtop_read_bandwidth_wr(void)
{
	char path[256];
	char buf[512];
	int i = 0, j= 0;
	char bwbuf[32][16];
	char *p;

	FILE *file = NULL;

	snprintf(path, sizeof(path), "%s/pmu_%s", path_prefix, "bandwidth_wr");
	file = fopen(path, "r");
	if (!file)
		return -1;
	fseek(file, 0, SEEK_SET);
	fgets(buf, 512, file);
	for (p = strtok(buf, " "); p != NULL; p = strtok(NULL, " "), i++) {
		memcpy(bwbuf[i], p, 16);
		bandwidth_wr[i] = 0;
		for (j = 0; bwbuf[i][j] >='0' && bwbuf[i][j] <= '9'; j++)
			bandwidth_wr[i] = 10 * bandwidth_wr[i] + (bwbuf[i][j] - '0');
	}
	fclose(file);

	return 0;
}

static int mtop_read_latency_rd(void)
{
	char path[256];
	char buf[512];
	int i = 0, j= 0;
	char bwbuf[32][16];
	char *p;

	FILE *file = NULL;

	snprintf(path, sizeof(path), "%s/pmu_%s", path_prefix, "latency_rd");
	file = fopen(path, "r");
	if (!file)
		return -1;
	fseek(file, 0, SEEK_SET);
	fgets(buf, 512, file);
	for (p = strtok(buf, " "); p != NULL; p = strtok(NULL, " "), i++) {
		memcpy(bwbuf[i], p, 16);
		latency_rd[i] = 0;
		for (j = 0; bwbuf[i][j] >='0' && bwbuf[i][j] <= '9'; j++)
			latency_rd[i] = 10 * latency_rd[i] + (bwbuf[i][j] - '0');
	}
	fclose(file);

	return 0;
}

static int mtop_read_latency_wr(void)
{
	char path[256];
	char buf[512];
	int i = 0, j= 0;
	char bwbuf[32][16];
	char *p;

	FILE *file = NULL;

	snprintf(path, sizeof(path), "%s/pmu_%s", path_prefix, "latency_wr");
	file = fopen(path, "r");
	if (!file)
		return -1;
	fseek(file, 0, SEEK_SET);
	fgets(buf, 512, file);
	for (p = strtok(buf, " "); p != NULL; p = strtok(NULL, " "), i++) {
		memcpy(bwbuf[i], p, 16);
		latency_wr[i] = 0;
		for (j = 0; bwbuf[i][j] >='0' && bwbuf[i][j] <= '9'; j++)
			latency_wr[i] = 10 * latency_wr[i] + (bwbuf[i][j] - '0');
	}
	fclose(file);

	return 0;
}

static int mtop_read_cmd_rd(void)
{
	char path[256];
	char buf[512];
	int i = 0, j= 0;
	char bwbuf[32][16];
	char *p;

	FILE *file = NULL;

	snprintf(path, sizeof(path), "%s/pmu_%s", path_prefix, "cmd_rd");
	file = fopen(path, "r");
	if (!file)
		return -1;
	fseek(file, 0, SEEK_SET);
	fgets(buf, 512, file);
	for (p = strtok(buf, " "); p != NULL; p = strtok(NULL, " "), i++) {
		memcpy(bwbuf[i], p, 16);
		cmd_rd[i] = 0;
		for (j = 0; bwbuf[i][j] >='0' && bwbuf[i][j] <= '9'; j++)
			cmd_rd[i] = 10 * cmd_rd[i] + (bwbuf[i][j] - '0');
	}
	fclose(file);

	return 0;
}

static int mtop_read_cmd_wr(void)
{
	char path[256];
	char buf[512];
	int i = 0, j= 0;
	char bwbuf[32][16];
	char *p;

	FILE *file = NULL;

	snprintf(path, sizeof(path), "%s/pmu_%s", path_prefix, "cmd_wr");
	file = fopen(path, "r");
	if (!file)
		return -1;
	fseek(file, 0, SEEK_SET);
	fgets(buf, 512, file);
	for (p = strtok(buf, " "); p != NULL; p = strtok(NULL, " "), i++) {
		memcpy(bwbuf[i], p, 16);
		cmd_wr[i] = 0;
		for (j = 0; bwbuf[i][j] >='0' && bwbuf[i][j] <= '9'; j++)
			cmd_wr[i] = 10 * cmd_wr[i] + (bwbuf[i][j] - '0');
	}
	fclose(file);

	return 0;
}

static int mtop_read_bandwidth(void)
{
	char path[256];
	char buf[512];
	int i = 0, j= 0;
	char bwbuf[32][16];
	char *p;

	FILE *file = NULL;

	snprintf(path, sizeof(path), "%s/pmu_%s", path_prefix, "bandwidth");
	file = fopen(path, "r");
	if (!file)
		return -1;
	fseek(file, 0, SEEK_SET);
	fgets(buf, 512, file);
	for (p = strtok(buf, " "); p != NULL; p = strtok(NULL, " "), i++) {
		memcpy(bwbuf[i], p, 16);
		bandwidth[i] = 0;
		for (j = 0; bwbuf[i][j] >='0' && bwbuf[i][j] <= '9'; j++)
			bandwidth[i] = 10 * bandwidth[i] + (bwbuf[i][j] - '0');
	}
	fclose(file);

	return 0;
}

static int mtop_read(void)
{
	int i;

	for (i = 1; i < nodeCnt; i++) {
		if (node_path(i)) {
			fprintf(stderr, "Could not open file %s: %s\n",
				nodeInfo[i].name, strerror(errno));
			goto open_error;
		}

		fscanf(nodeInfo[i].fp, "%u", &nodeInfo[i].curcnt);
		fclose(nodeInfo[i].fp);
		nodeInfo[i].fp = NULL;
	}

	return 0;

open_error:
	for (i = 1; i < nodeCnt; i++) {
		if (nodeInfo[i].fp) {
			fclose(nodeInfo[i].fp);
			nodeInfo[i].fp = NULL;
		}
	}
	return -1;
}

static void mtop_post(void)
{
	int i;

	for (i = 1; i < nodeCnt; i++)
		nodeInfo[i].precnt = nodeInfo[i].curcnt;
}

static void mtop_update(void)
{
	int i;
	unsigned int cur_total;
	unsigned int average;

	cur_total = 0;

	nodeInfo[0].delta = 0;
	for (i = 1; i < nodeCnt; i++) {
		if (nodeInfo[i].precnt <= nodeInfo[i].curcnt)
			nodeInfo[i].delta = nodeInfo[i].curcnt - nodeInfo[i].precnt;
		else
			nodeInfo[i].delta = (unsigned int)((nodeInfo[i].curcnt + (unsigned long long)(0x2 ^ 32)) - nodeInfo[i].precnt);

		if (mUnit)
			nodeInfo[i].delta /= nodeUnit[1].div;

		cur_total += nodeInfo[i].delta;
	}
	nodeInfo[0].delta = cur_total;

	if (cur_total > max)
		max = cur_total;
	total += cur_total;
	idx++;
	average = total / idx;

	fprintf(stdout, "total: %llu, ", total);
	fprintf(stdout, "num: %llu, ", idx);
	fprintf(stdout, "Max: %u, ", max);
	fprintf(stdout, "Average: %u\n", average);

	for (i = 0; i < nodeCnt; i++)
		fprintf(stdout, " %7s", nodeInfo[i].name);
	fprintf(stdout, "\n");
	for (i = 0; i < nodeCnt; i++)
		fprintf(stdout, " %7llu", nodeInfo[i].delta);
	fprintf(stdout, "\n");

	if (cur_total == 0)
		cur_total++;
	for (i = 0; i < nodeCnt; i++)
		fprintf(stdout, " %7.2f", (float)nodeInfo[i].delta*100/cur_total);
	fprintf(stdout, "\n\n");

	if (output_fp) {
		fwrite("\n", 1, 1, output_fp);
		fflush(output_fp);
	}
}

static void mtop_nsi_update_detail(void)
{
	int i, total = 0;
	int total_latency_wr = 0;
	int total_latency_rd = 0;
	int total_bandwidth_wr = 0;
	int total_bandwidth_rd = 0;
	int total_cmd_wr = 0;
	int total_cmd_rd = 0;
	static unsigned long count = 0, max = 0;
	static unsigned long latency_wr_max = 0;
	static unsigned long latency_rd_max = 0;
	static unsigned long bandwidth_wr_max = 0;
	static unsigned long bandwidth_rd_max = 0;
	static unsigned long cmd_wr_max = 0;
	static unsigned long cmd_rd_max = 0;
	for (i = 0; i < (nodeCnt); i++) {
		if (nodeInfo[i].id == -1)
			continue;
		nodeInfo[i].delta = bandwidth[nodeInfo[i].id];
		nodeInfo[i].delta /= delay;
		nodeInfo[i].delta_bw_wr = bandwidth_wr[nodeInfo[i].id];
		nodeInfo[i].delta_bw_wr /= delay;
		nodeInfo[i].delta_bw_rd = bandwidth_rd[nodeInfo[i].id];
		nodeInfo[i].delta_bw_rd /= delay;
		nodeInfo[i].delta_latency_wr = latency_wr[nodeInfo[i].id];
		nodeInfo[i].delta_latency_rd = latency_rd[nodeInfo[i].id];
		nodeInfo[i].delta_cmd_wr = cmd_wr[nodeInfo[i].id];
		nodeInfo[i].delta_cmd_rd = cmd_rd[nodeInfo[i].id];
		if (mUnit) {
			nodeInfo[i].delta /= nodeUnit[1].div;
			nodeInfo[i].delta_bw_wr /= nodeUnit[1].div;
			nodeInfo[i].delta_bw_rd /= nodeUnit[1].div;
		}
	}

	for (i = 2; i < nodeCnt; i++) {
		total += nodeInfo[i].delta;
		total_latency_wr += nodeInfo[i].delta_latency_wr;
		total_latency_rd += nodeInfo[i].delta_latency_rd;
		total_bandwidth_wr += nodeInfo[i].delta_bw_wr;
		total_bandwidth_rd += nodeInfo[i].delta_bw_rd;
		total_cmd_wr += nodeInfo[i].delta_cmd_wr;
		total_cmd_rd += nodeInfo[i].delta_cmd_rd;
	}
	nodeInfo[1].delta = total;
	nodeInfo[1].delta_latency_wr = total_latency_wr;
	nodeInfo[1].delta_latency_rd = total_latency_rd;
	nodeInfo[1].delta_bw_wr = total_bandwidth_wr;
	nodeInfo[1].delta_bw_rd = total_bandwidth_rd;
	nodeInfo[1].delta_cmd_wr = total_cmd_wr;
	nodeInfo[1].delta_cmd_rd = total_cmd_rd;

	if (nodeInfo[0].delta > max)
		max = nodeInfo[0].delta;

	if (nodeInfo[0].delta_latency_wr > latency_wr_max)
		latency_wr_max = nodeInfo[0].delta_latency_wr;

	if (nodeInfo[0].delta_latency_rd > latency_rd_max)
		latency_rd_max = nodeInfo[0].delta_latency_rd;

	if (nodeInfo[0].delta_bw_wr > bandwidth_wr_max)
		bandwidth_wr_max = nodeInfo[0].delta_bw_wr;

	if (nodeInfo[0].delta_bw_rd > bandwidth_rd_max)
		bandwidth_rd_max = nodeInfo[0].delta_bw_rd;

	if (nodeInfo[0].delta_cmd_wr > cmd_wr_max)
		cmd_wr_max = nodeInfo[0].delta_cmd_wr;

	if (nodeInfo[0].delta_cmd_rd > cmd_rd_max)
		cmd_rd_max = nodeInfo[0].delta_cmd_rd;

	if (count % 20 == 0) {
		fprintf(stdout, "\n");
		fprintf(stdout, "max bandwidth:%-9lu\n", max);
		fprintf(stdout, "bandwidth_wr_max:%-9lu\n", bandwidth_wr_max);
		fprintf(stdout, "bandwidth_rd_max:%-9lu\n", bandwidth_rd_max);
		fprintf(stdout, "latency_wr_max:%-9lu\n", latency_wr_max);
		fprintf(stdout, "latency_rd_max:%-9lu\n", latency_rd_max);
		fprintf(stdout, "cmd_wr_max:%-9lu\n", cmd_wr_max);
		fprintf(stdout, "cmd_rd_max:%-9lu\n", cmd_rd_max);
	}
	fprintf(stdout, "name            ");
	for (i = 0; i < nodeCnt; i++)
		fprintf(stdout, "%-10s", nodeInfo[i].name);
	fprintf(stdout, "\n");
	fprintf(stdout, "bw              ");
	for (i = 0; i < nodeCnt; i++) {
		fprintf(stdout, "%-9llu ", (unsigned long long)(nodeInfo[i].delta));
	}
	fprintf(stdout, "\n");
	fprintf(stdout, "bw_wr           ");
	for (i = 0; i < nodeCnt; i++) {
		fprintf(stdout, "%-9llu ", (unsigned long long)(nodeInfo[i].delta_bw_wr));
	}
	fprintf(stdout, "\n");
	fprintf(stdout, "bw_rd           ");
	for (i = 0; i < nodeCnt; i++) {
		fprintf(stdout, "%-9llu ", (unsigned long long)(nodeInfo[i].delta_bw_rd));
	}
	fprintf(stdout, "\n");
	fprintf(stdout, "latency_w(cyc)  ");
	for (i = 0; i < nodeCnt; i++) {
		fprintf(stdout, "%-9llu ", (unsigned long long)(nodeInfo[i].delta_latency_wr));
	}
	fprintf(stdout, "\n");
	fprintf(stdout, "latency_r(cyc)  ");
	for (i = 0; i < nodeCnt; i++) {
		fprintf(stdout, "%-9llu ", (unsigned long long)(nodeInfo[i].delta_latency_rd));
	}
	fprintf(stdout, "\n");
	fprintf(stdout, "cmd_wr          ");
	for (i = 0; i < nodeCnt; i++) {
		fprintf(stdout, "%-9llu ", (unsigned long long)(nodeInfo[i].delta_cmd_wr));
	}
	fprintf(stdout, "\n");
	fprintf(stdout, "cmd_rd          ");
	for (i = 0; i < nodeCnt; i++) {
		fprintf(stdout, "%-9llu ", (unsigned long long)(nodeInfo[i].delta_cmd_rd));
	}
	fprintf(stdout, "\n");
	fprintf(stdout, "cmd_total       ");
	for (i = 0; i < nodeCnt; i++) {
		fprintf(stdout, "%-9llu ", (unsigned long long)(nodeInfo[i].delta_cmd_wr + nodeInfo[i].delta_cmd_rd));
	}
	fprintf(stdout, "\n");
	fprintf(stdout, "bw_wr/cmd_wr    ");
	for (i = 0; i < nodeCnt; i++) {
		if (nodeInfo[i].delta_cmd_wr) {
			if (mUnit) {
				fprintf(stdout, "%-9llu ", (unsigned long long)((nodeInfo[i].delta_bw_wr * nodeUnit[1].div * delay * 1024) / nodeInfo[i].delta_cmd_wr));
			} else {
				fprintf(stdout, "%-9llu ", (unsigned long long)((nodeInfo[i].delta_bw_wr * delay * 1024) / nodeInfo[i].delta_cmd_wr));
			}
		} else {
			fprintf(stdout, "%-9llu ", (unsigned long long)nodeInfo[i].delta_cmd_wr);
		}
	}
	fprintf(stdout, "\n");
	fprintf(stdout, "bw_rd/cmd_rd    ");
	for (i = 0; i < nodeCnt; i++) {
		if (nodeInfo[i].delta_cmd_rd) {
			if (mUnit) {
				fprintf(stdout, "%-9llu ", (unsigned long long)((nodeInfo[i].delta_bw_rd * nodeUnit[1].div * delay * 1024) / nodeInfo[i].delta_cmd_rd));
			} else {
				fprintf(stdout, "%-9llu ", (unsigned long long)((nodeInfo[i].delta_bw_rd * delay * 1024) / nodeInfo[i].delta_cmd_rd));
			}
		} else {
			fprintf(stdout, "%-9llu ", (unsigned long long)nodeInfo[i].delta_cmd_rd);
		}
	}
	count++;
	fprintf(stdout, "\n\n");

}


static void mtop_nsi_update(void)
{
	int i, total = 0;
	static unsigned long count = 0, max = 0;

	for (i = 0; i < (nodeCnt); i++) {
		if (nodeInfo[i].id == -1)
			continue;
		nodeInfo[i].delta = bandwidth[nodeInfo[i].id];
		nodeInfo[i].delta /= delay;
		if (mUnit)
			nodeInfo[i].delta /= nodeUnit[1].div;
	}

	for (i = 2; i < nodeCnt; i++)
		total += nodeInfo[i].delta;

	nodeInfo[1].delta = total;

	if (nodeInfo[0].delta > max)
		max = nodeInfo[0].delta;

	if (count % 20 == 0) {
		fprintf(stdout, "\n");
		fprintf(stdout, "Max:%-9.2lu\n", max);
		for (i = 0; i < nodeCnt; i++)
			fprintf(stdout, "%-10s", nodeInfo[i].name);

		fprintf(stdout, "\n");
	}

	for (i = 0; i < nodeCnt; i++) {
		fprintf(stdout, "%-9.2f ", (float)nodeInfo[i].delta);
		if (output_fp)
			fprintf(output_fp, "%-9.2f ", (float)nodeInfo[i].delta);
	}
	count++;

	fprintf(stdout, "\n");

	if (output_fp) {
		fwrite("\n", 1, 1, output_fp);
		fflush(output_fp);
	}
}
