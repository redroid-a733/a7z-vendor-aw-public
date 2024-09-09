#ifndef SOUNDRECORDER_JNI_MP3RECODER_H_
#define SOUNDRECORDER_JNI_MP3RECODER_H_

#include "lame.h"

void init_mp3(int buffer_size);
void convert_pcm_to_mp3(void *audio_data, int buffer_size, int mp3_fd);
void destroy_mp3();

#endif  // SOUNDRECORDER_JNI_MP3RECODER_H_