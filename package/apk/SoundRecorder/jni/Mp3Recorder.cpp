#include "Mp3Recorder.h"
#include <stdio.h>
#include <unistd.h>
#include <stdlib.h>
#include <string.h>

#define SAMPLERATE 44100
#define CHANNELS 2
#define BITRATE 1411200

lame_t lame_client = 0;
int mp3_buffer_size = 0;
void *right_buffer = NULL;
unsigned char* mp3_buffer = NULL;

void init_mp3(int buffer_size)
{
    mp3_buffer_size = buffer_size;
    lame_client = lame_init();
    lame_set_in_samplerate(lame_client, SAMPLERATE);
    lame_set_out_samplerate(lame_client, SAMPLERATE);
    lame_set_num_channels(lame_client, CHANNELS);
    lame_set_brate(lame_client, BITRATE / 1000);
    lame_init_params(lame_client);

    right_buffer = calloc(1, buffer_size);
    mp3_buffer = new unsigned char[buffer_size];
}

void convert_pcm_to_mp3(void *audio_data, int buffer_size, int mp3_fd)
{
    if (right_buffer == NULL || mp3_buffer == NULL || lame_client == 0) return;
    memcpy(right_buffer, audio_data, buffer_size);
    int wrote_size = lame_encode_buffer(lame_client, (short int *) audio_data,
            (short int *) right_buffer, (int)(buffer_size / 2), mp3_buffer, mp3_buffer_size);
    write(mp3_fd, mp3_buffer, wrote_size);
}

void destroy_mp3()
{
    if (right_buffer != NULL) free(right_buffer);
    if (mp3_buffer != NULL) delete mp3_buffer;
    lame_client = 0;
    right_buffer = NULL;
    mp3_buffer = NULL;
    mp3_buffer_size = 0;
}

