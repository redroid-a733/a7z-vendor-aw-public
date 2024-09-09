#include <stdio.h>
#include <stdlib.h>
#include <dirent.h>
#include <string.h>
#include <unistd.h>
#include <stdbool.h>
#include <errno.h>
#include <libxml/parser.h>
#include <libxml/xpath.h>

#define AW_THERMAL_CONFIG_FILE "/vendor/etc/aw_thermal_config.xml"

/* cooling name correspond with xml */
#define CPUL_CDEV "cpul_cdev"
#define CPUB_CDEV "cpub_cdev"
#define BAT_CDEV "bat_cdev"
#define DSU_CDEV "dsu_cdev"

/* power supply type correspond with linux power supply type */
#define POWER_SUPPLY_TYPE_USB "USB"
#define POWER_SUPPLY_TYPE_BATTERY "Battery"

#define MAX_PATH_LEN (256)

static char *bat_cooling_device;
static char *cpul_cooling_device;
static char *cpub_cooling_device;
static char bat_cdevice_str[MAX_PATH_LEN];
static char cpul_cdevice_str[MAX_PATH_LEN];
static char cpub_cdevice_str[MAX_PATH_LEN];

static char *usb_power_supply_name;
static char *bat_power_supply_name;
static char usb_ps_name_str[32];
static char bat_ps_name_str[32];

/* if the cdev cooling state is tend to down, the decrease in temperature should
 * be more than HYSTERESIS*/
#define HYSTERESIS 3
int power_trips[] = {60, 70};
int dsu_cooling_temp = 70;

enum {
	COOLING_STATE0 = 0,
	COOLING_STATE1,
	COOLING_STATE2,
	COOLING_STATE3,
};

struct cooling_device {
	int is_enabled;
	char name[16];
	int cooling_state;
	char temp_path[MAX_PATH_LEN];
	int cpu_num;
	int cpu_list[8];
	int state[8][8];
	int trips[4];
	int temp_prev;
};

/* thermal_zone parameters */
struct tz_param {
	int zone_id;
	int is_enabled;
	int sustainable_power;
	int trip_0_temp;
	int trip_1_temp;
	int sustainable_power_bk;
	int trip_0_temp_bk;
	int trip_1_temp_bk;
	int charger_param_used;
};

int get_power_supply_name(const char* type, char* power_supply_name) {
	DIR* dir;
	struct dirent* entry;
	char path[] = "/sys/class/power_supply";
	int ret = -1;

	dir = opendir(path);
	if (dir == NULL) {
		printf("can not open %s\n", path);
		return ret;
	}

	// traverse file and subdir
	while ((entry = readdir(dir)) != NULL) {
		char filePath[MAX_PATH_LEN];
		snprintf(filePath, sizeof(filePath), "%s/%s/type", path, entry->d_name);

		// ignore "." and ".."
		if (strcmp(entry->d_name, ".") == 0 || strcmp(entry->d_name, "..") == 0) {
			continue;
		}

		// open file and read it
		FILE* fp = fopen(filePath, "r");
		if (fp != NULL) {
			char buffer[MAX_PATH_LEN];
			fgets(buffer, sizeof(buffer), fp);
			fclose(fp);

			printf("%s: %s", entry->d_name, buffer);

			if (strncmp(buffer, type, strlen(type)) == 0) {
				strcpy(power_supply_name, entry->d_name);
				ret = 0;
				break;
			}
		}
	}

	closedir(dir);

	return ret;
}

int set_online_state(int cpu, int state)
{
	char path[MAX_PATH_LEN], buf[8];
	snprintf(path, sizeof(path), "/sys/devices/system/cpu/cpu%d/online", cpu);
	FILE* file = fopen(path, "w");
	if (file == NULL)
	{
		return -1;
	}

	sprintf(buf, "%d", state);
	fputs(buf, file);
	fclose(file);

	return 0;
}

int get_thermal_temp(const char* path)
{
	char buf[64];
	FILE* file = fopen(path, "r");
	if (file == NULL)
	{
		return -1;
	}
	fgets(buf, sizeof(buf), file);
	fclose(file);

	return atoi(buf) / 1000; // 返回摄氏度温度值（去掉小数部分）
}

struct cdev_list {
	struct cooling_device *cpul_cdev;
	struct cooling_device *cpub_cdev;
	struct cooling_device *bat_cdev;
	struct cooling_device *cdev3;
};

struct cooling_device cpul_cdev = {
	.is_enabled = 1,
	.name = CPUL_CDEV,
	.cooling_state = COOLING_STATE0,
	.temp_path = "",
	.cpu_num = 4,
	.cpu_list = {0, 1, 2, 3},
	.state = {
		{1, 1, 1, 1},
		{1, 1, 1, 0},
		{1, 1, 0, 0},
		{1, 0, 0, 0},
	},
	.trips = {80, 95, 100, 105}
};

struct cooling_device cpub_cdev = {
	.is_enabled = 1,
	.name = CPUB_CDEV,
	.cooling_state = COOLING_STATE0,
	.temp_path = "",
	.cpu_num = 4,
	.cpu_list = {4, 5, 6, 7},
	.state = {
		{1, 1, 1, 1},
		{1, 1, 0, 0},
		{1, 0, 0, 0},
		{0, 0, 0, 0},
	},
	.trips = {80, 95, 100, 105}
};

struct cooling_device bat_cdev = {
	.is_enabled = 1,
	.name = BAT_CDEV,
	.cooling_state = COOLING_STATE1,
	.temp_path = "",
	.state = {
		{2,0,},
		{0,1,},
	}
};

struct cooling_device cdev3 = {
	.is_enabled = 1,
	.name = "cdev3",
	.temp_path = "",
};

struct tz_param tzp[4] = {
	{
		.zone_id = 0,
		.is_enabled = 1,
		.sustainable_power = 642,
		.trip_0_temp = 60000,
		.trip_1_temp = 75000,
		.charger_param_used = 0
	},
	{
		.zone_id = 1,
		.is_enabled = 1,
		.sustainable_power = 1012,
		.trip_0_temp = 60000,
		.trip_1_temp = 75000,
		.charger_param_used = 0
	}
};

struct cdev_list clist = {
	.cpul_cdev = &cpul_cdev,
	.cpub_cdev = &cpub_cdev,
	.bat_cdev = &bat_cdev,
	.cdev3 = &cdev3,
};

int thermal_zone_init()
{
	char path[MAX_PATH_LEN];
	char buf[32];
	FILE *file = NULL;

	/* get power supply name */
	if (!get_power_supply_name(POWER_SUPPLY_TYPE_USB, usb_ps_name_str)) {
		usb_power_supply_name = usb_ps_name_str;
		printf("%s\n", usb_power_supply_name);
	}

	if (!get_power_supply_name(POWER_SUPPLY_TYPE_BATTERY, bat_ps_name_str)) {
		bat_power_supply_name = bat_ps_name_str;
		printf("%s\n", bat_power_supply_name);
	}

	/* init thermal zone information */
	for(int i = 0; i < 10; i++) {
		snprintf(path, sizeof(path), "/sys/class/thermal/thermal_zone%d/type", i);
		file = fopen(path, "r");
		if (file == NULL)
			continue;

		fgets(buf, sizeof(buf), file);
		fclose(file);

		snprintf(path, sizeof(path), "/sys/class/thermal/thermal_zone%d", i);

		if(strncmp(buf, "cpul_thermal_zone", sizeof("cpul_thermal_zone") - 1) == 0) {
			snprintf(path, sizeof(path), "/sys/class/thermal/thermal_zone%d/temp", i);
			strcpy(cpul_cdev.temp_path, path);
		} else if (strncmp(buf, "cpub_thermal_zone", sizeof("cpub_thermal_zone") - 1) == 0) {
			snprintf(path, sizeof(path), "/sys/class/thermal/thermal_zone%d/temp", i);
			strcpy(cpub_cdev.temp_path, path);
		} else if (strncmp(buf, "npu_thermal_zone", sizeof("npu_thermal_zone") - 1) == 0) {
			;
		} else if (usb_power_supply_name != NULL && strncmp(buf, usb_power_supply_name, strlen(usb_power_supply_name)) == 0) {
			snprintf(path, sizeof(path), "/sys/class/thermal/thermal_zone%d/temp", i);
			strcpy(bat_cdev.temp_path, path);
		} else {
			;
		}
	}

	/* init cooling device information */
	for (int i = 0; i < 10; i++)
	{
		snprintf(path, sizeof(path), "/sys/class/thermal/cooling_device%d/type", i);
		file = fopen(path, "r");
		if (file == NULL)
			continue;

		memset(buf, ' ', sizeof(buf));
		fgets(buf, sizeof(buf), file);
		fclose(file);

		snprintf(path, sizeof(path), "/sys/class/thermal/cooling_device%d", i);

		if (bat_power_supply_name != NULL && strncmp(buf, bat_power_supply_name, strlen(bat_power_supply_name)) == 0) {
			strcpy(bat_cdevice_str, path);
			bat_cooling_device = bat_cdevice_str;
		} else if(strncmp(buf, "cpufreq-cpu0", sizeof("cpufreq-cpu0") - 1) == 0) {
			strcpy(cpul_cdevice_str, path);
			cpul_cooling_device = cpul_cdevice_str;
		} else if (strncmp(buf, "cpufreq-cpu4", sizeof("cpufreq-cpu4") - 1) == 0) {
			strcpy(cpub_cdevice_str, path);
			cpub_cooling_device = cpub_cdevice_str;
		}
	}

	return 0;
}

int set_cooling_state(struct cooling_device *cdev, int s)
{
	int i = 0;
	int *state = cdev->state[s];

	if (cdev->cooling_state == s)
		return 0;

	for(i = 0; i < cdev->cpu_num; i++)
		set_online_state(cdev->cpu_list[i], state[i]);
	cdev->cooling_state = s;

	return 0;
}

int dsu_cooling(int cooling_state)
{
	char path[MAX_PATH_LEN], buf[8];
	FILE *file;

	strcpy(path, "/sys/class/dsufreq/dsu_cooling");
	file = fopen(path, "w");

	if (file == NULL)
		return -1;
	sprintf(buf, "%d", cooling_state);
	fputs(buf, file);
	fclose(file);

	return 0;
}

int get_cdev_temp_and_cooling(struct cooling_device *cdev)
{
	int t, target;
	bool down = false;

	t = get_thermal_temp(cdev->temp_path);

	if (t > dsu_cooling_temp)
		dsu_cooling(1);
	else
		dsu_cooling(0);

	if (t >= cdev->trips[3])
		target = COOLING_STATE3;
	else if (t >= cdev->trips[2])
		target = COOLING_STATE2;
	else if (t >= cdev->trips[1])
		target = COOLING_STATE1;
	else
		target = COOLING_STATE0;

	if (target < cdev->cooling_state)
		down = true;
	else
		down = false;

	/* if the cdev cooling state is tend to down, the decrease in temperature should
	 * be more than HYSTERESIS*/
	if(!down || (cdev->trips[cdev->cooling_state] - t) >= HYSTERESIS)
		set_cooling_state(cdev, target);

	return t;
}

int get_gpu_temp_and_cooling(struct cooling_device *cdev)
{
	int t;

	t = get_thermal_temp(cdev->temp_path);

	return t;
}

int set_power_cooling_state(struct cooling_device *cdev, int s)
{
	char path[MAX_PATH_LEN], buf[32];
	int *state = cdev->state[s];
	int max_cur, now_cur, set_cur;
	FILE* file;

	if(!bat_cooling_device)
		return -1;

	snprintf(path, sizeof(path), "%s/cur_state", bat_cooling_device);
	file = fopen(path, "r");
	if (file == NULL)
		return -1;

	fgets(buf, sizeof(buf), file);
	fclose(file);

	now_cur = atoi(buf);

	if (state[s] == now_cur)
		return 0;

	snprintf(path, sizeof(path), "%s/max_state", bat_cooling_device);
	file = fopen(path, "r");
	if (file == NULL)
		return -1;

	fgets(buf, sizeof(buf), file);
	fclose(file);

	max_cur = atoi(buf);
	if (state[s] > max_cur)
		set_cur = max_cur;
	else
		set_cur = state[s];

	snprintf(path, sizeof(path), "%s/cur_state", bat_cooling_device);
	file = fopen(path, "w");
	if (file == NULL)
		return -1;

	sprintf(buf, "%d", set_cur);
	fputs(buf, file);
	fclose(file);

	return 0;

}

int get_power_temp_and_cooling(struct cooling_device *pmu_cdev, int temp_max)
{
	int t, target;
	static bool pmu_limit = false;

	t = get_thermal_temp(pmu_cdev->temp_path);
	if (temp_max < t)
		temp_max = t;

	if (temp_max >= power_trips[1]) {
		target = COOLING_STATE1;
	} else if (temp_max >= power_trips[0]) {
		if (pmu_limit)
			target = COOLING_STATE1;
		else
			target = COOLING_STATE0;
	} else {
		target = COOLING_STATE0;
	}

	if (target == COOLING_STATE0)
		pmu_limit = false;
	else
		pmu_limit = true;

	set_power_cooling_state(pmu_cdev, target);
	return temp_max;
}

int pmu_in_charger()
{
	char charger_path[MAX_PATH_LEN], buf[16];
	FILE *file;
	int vbus_present = 0;
	int bat_present = 0;

	if (usb_power_supply_name != NULL) {
		snprintf(charger_path, sizeof(charger_path), "/sys/class/power_supply/%s/present", usb_power_supply_name);
		file = fopen(charger_path, "r");
		if (file == NULL)
			return -1;
		fgets(buf, sizeof(buf), file);
		fclose(file);
		vbus_present = atoi(buf);
		printf("vbus_present: %d\n", vbus_present);
	}

	if (bat_power_supply_name != NULL) {
		snprintf(charger_path, sizeof(charger_path), "/sys/class/power_supply/%s/present", bat_power_supply_name);
		file = fopen(charger_path, "r");
		if (file == NULL)
			return -1;
		fgets(buf, sizeof(buf), file);
		fclose(file);
		bat_present = atoi(buf);
		printf("bat_present: %d\n", bat_present);
	}

	return vbus_present && bat_present;
}

int set_tz_param(struct tz_param *tzp)
{
	int in_charger = 0;
	char zone_path[MAX_PATH_LEN], path[MAX_PATH_LEN], buf[16];
	FILE *file0 = NULL, *file1 = NULL, *file2 = NULL;
	int ret = -1;
	int trip_0_temp;

	snprintf(zone_path, sizeof(zone_path), "/sys/class/thermal/thermal_zone%d", tzp->zone_id);

	in_charger = pmu_in_charger();
	if (in_charger < 0) {
		/* no battery likely */
		in_charger = 0;
	}

	strcpy(path, zone_path);
	strcat(path, "/trip_point_0_temp");
	file0 = fopen(path, "r+");
	if (file0 == NULL)
		return -1;
	fgets(buf, sizeof(buf), file0);
	trip_0_temp = atoi(buf);

	strcpy(path, zone_path);
	strcat(path, "/trip_point_1_temp");
	file1 = fopen(path, "r+");
	if (file1 == NULL)
		goto err;

	strcpy(path, zone_path);
	strcat(path, "/sustainable_power");
	file2 = fopen(path, "r+");
	if (file2 == NULL)
		goto err;

	printf("charger:%d, param_used:%d\n", in_charger, tzp->charger_param_used);
	if (in_charger && tzp->trip_0_temp != trip_0_temp) {
		/* set charger tzp */
		tzp->trip_0_temp_bk =trip_0_temp;
		sprintf(buf, "%d", tzp->trip_0_temp);

		if(fputs(buf, file0) == EOF)
			printf("write file err\n");

		fgets(buf, sizeof(buf), file1);
		tzp->trip_1_temp_bk = atoi(buf);
		sprintf(buf, "%d", tzp->trip_1_temp);
		if(fputs(buf, file1) == EOF)
			printf("write file err\n");

		fgets(buf, sizeof(buf), file2);
		tzp->sustainable_power_bk= atoi(buf);
		sprintf(buf, "%d", tzp->sustainable_power);
		if(fputs(buf, file2) == EOF)
			printf("write file err\n");
		tzp->charger_param_used = 1;
	} else if (!in_charger && tzp->trip_0_temp == trip_0_temp) {
		sprintf(buf, "%d", tzp->trip_0_temp_bk);
		if(fputs(buf, file0) == EOF)
			printf("write file err\n");

		sprintf(buf, "%d", tzp->trip_1_temp_bk);
		if(fputs(buf, file1) == EOF)
			printf("write file err\n");

		sprintf(buf, "%d", tzp->sustainable_power_bk);
		if(fputs(buf, file2) == EOF)
			printf("write file err\n");
		tzp->charger_param_used = 0;
	}
	ret = 0;
err:
	if (file0)
		fclose(file0);
	if (file1)
		fclose(file1);
	if (file2)
		fclose(file2);
	return ret;
}

void cpu_cdevice_config_parse(struct cooling_device *cdev, const xmlNodePtr cdevice_node) {
	xmlChar *trips_temp = NULL;
	xmlChar *trips_state = NULL;
	xmlNodePtr trips_node = cdevice_node->xmlChildrenNode;
	int trips_cnt = 0;
	int cpu_cnt = 0;
	int state;

	while (trips_node != NULL && (trips_cnt < sizeof(cdev->trips) / sizeof(cdev->trips[0]))) {
		if (xmlStrEqual(trips_node->name, (const xmlChar *)"trips")) {
			trips_temp = xmlGetProp(trips_node, (const xmlChar*) "temp");
			cdev->trips[trips_cnt] = atoi((const char*)(trips_temp));
			xmlFree(trips_temp);
			printf("temp[%d]: %d\n", trips_cnt, cdev->trips[trips_cnt]);

			trips_state = xmlGetProp(trips_node, (const xmlChar*) "state");
			sscanf((const char*)(trips_state), "%x", &state);
			xmlFree(trips_state);
			printf("state[%d]: 0x%x\n", trips_cnt, state);
			for (cpu_cnt = 0; cpu_cnt < cdev->cpu_num; cpu_cnt ++)
				cdev->state[trips_cnt][cpu_cnt] = (state >> cpu_cnt) & 0x1;

			trips_cnt ++;
		}
		trips_node = trips_node->next;
	}

	return;
}

void bat_cdevice_config_parse(struct cooling_device *cdev, const xmlNodePtr cdevice_node) {
	xmlChar *trips_temp = NULL;
	xmlChar *trips_state = NULL;
	xmlNodePtr trips_node = cdevice_node->xmlChildrenNode;
	int trips_cnt = 0;

	while (trips_node != NULL && (trips_cnt < sizeof(power_trips) / sizeof(power_trips[0]))) {
		if (xmlStrEqual(trips_node->name, (const xmlChar *)"trips")) {
			trips_temp = xmlGetProp(trips_node, (const xmlChar*) "temp");
			power_trips[trips_cnt] = atoi((const char*)(trips_temp));
			xmlFree(trips_temp);
			printf("temp[%d]: %d\n", trips_cnt, power_trips[trips_cnt]);

			trips_state = xmlGetProp(trips_node, (const xmlChar*) "state");
			cdev->state[trips_cnt][trips_cnt] = atoi((const char*)(trips_state));
			xmlFree(trips_state);
			printf("state[%d]: 0x%x\n", trips_cnt, cdev->state[trips_cnt][trips_cnt]);

			trips_cnt ++;
		}
		trips_node = trips_node->next;
	}

	return;
}

void dsu_cdevice_config_parse(const xmlNodePtr cdevice_node) {
	xmlChar *trips_temp = NULL;
	xmlNodePtr trips_node = cdevice_node->xmlChildrenNode;

	while (trips_node != NULL) {
		if (xmlStrEqual(trips_node->name, (const xmlChar *)"trips")) {
			trips_temp = xmlGetProp(trips_node, (const xmlChar*) "temp");
			dsu_cooling_temp = atoi((const char*)(trips_temp));
			xmlFree(trips_temp);
			printf("temp: %d\n", dsu_cooling_temp);

			break;
		}
		trips_node = trips_node->next;
	}

	return;
}

int thermal_config_parse(void)
{
	FILE *fp = NULL;
	xmlDocPtr doc = NULL;
	xmlNodePtr root_node;
	xmlNodePtr cdevice_node;
	xmlChar *cdevice_name = NULL;
	char buf[32];

	/* If there is no XML, use the default value */
	fp = fopen(AW_THERMAL_CONFIG_FILE, "r");
	if (fp == NULL) {
		printf("%s does not exist", AW_THERMAL_CONFIG_FILE);
		return -1;
	}

	/* Parsing XML to obtain nodes */
	doc = xmlReadFile(AW_THERMAL_CONFIG_FILE, NULL, XML_PARSE_RECOVER);
	if (doc == NULL) {
		printf("Document not parsed successfully");
		goto end;
	}

	root_node = xmlDocGetRootElement(doc);
	if (root_node == NULL) {
		printf("Root is empty!");
		goto end;
	}

	cdevice_node = root_node->xmlChildrenNode;
	while (cdevice_node != NULL) {
		if(xmlStrEqual(cdevice_node->name, (const xmlChar *)"cooling_device")) {

			cdevice_name = xmlGetProp(cdevice_node, (const xmlChar*) "name");
			strcpy(buf, (const char *)cdevice_name);

			printf("%s\n", buf);
			if(strncmp(buf, CPUL_CDEV, sizeof(CPUL_CDEV) - 1) == 0) {
				cpu_cdevice_config_parse(&cpul_cdev, cdevice_node);
			} else if (strncmp(buf, CPUB_CDEV, sizeof(CPUB_CDEV) - 1) == 0) {
				cpu_cdevice_config_parse(&cpub_cdev, cdevice_node);
			} else if (strncmp(buf, BAT_CDEV, sizeof(BAT_CDEV) - 1) == 0) {
				bat_cdevice_config_parse(&bat_cdev, cdevice_node);
			} else if (strncmp(buf, DSU_CDEV, sizeof(DSU_CDEV) - 1) == 0) {
				dsu_cdevice_config_parse(cdevice_node);
			} else {
				;
			}

			xmlFree(cdevice_name);
		}
		cdevice_node = cdevice_node->next;
	}

end:
	if (doc) {
		xmlFreeDoc(doc);
		xmlCleanupParser();
	}

	if (fp) {
		fclose(fp);
	}

	return 0;
}

int main()
{
	int temp, temp_max;
	int i;

	thermal_config_parse();

	thermal_zone_init();

	while (1)
	{
		if(clist.cpul_cdev)
			temp = get_cdev_temp_and_cooling(clist.cpul_cdev);
		temp_max = temp;

		if(clist.cpub_cdev)
			temp = get_cdev_temp_and_cooling(clist.cpub_cdev);

		for (i = 0; i < 4; i++) {
			if (tzp[i].is_enabled)
				/* set charger tzp */
				set_tz_param(&tzp[i]);
		}

		if (temp > temp_max)
			temp_max = temp;

		if(clist.cdev3)
			temp = get_gpu_temp_and_cooling(clist.cdev3);

		if (temp > temp_max)
			temp_max = temp;

		if(clist.bat_cdev)
			temp = get_power_temp_and_cooling(clist.bat_cdev, temp_max);

		if (temp > temp_max)
			temp_max = temp;

		if (clist.cpul_cdev && temp_max > clist.cpul_cdev->trips[0])
			sleep(2);
		else if (clist.cpub_cdev && temp_max > clist.cpub_cdev->trips[0])
			sleep(2);
		else
			sleep(10);
	}

	return 0;
}
