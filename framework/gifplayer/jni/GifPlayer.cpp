//
// Created by huangweibin on 2021/4/26.
//

#include <string>
#include <malloc.h>
#include <string.h>
#include "log.h"
#include <unistd.h>
#include <android/bitmap.h>
#include <fcntl.h>
#include "GifPlayer.h"

#define DATA_OFFSET 3


void GifPlayer::_setPlayState(PlayState state) {
    pthread_mutex_lock(&play_mutex);
    play_state = state;
    pthread_mutex_unlock(&play_mutex);
}

void GifPlayer::_getPlayState(PlayState *playState) {
    pthread_mutex_lock(&play_mutex);
    *playState = play_state;
    pthread_mutex_unlock(&play_mutex);
}

void GifPlayer::_printGifError(int Error) {
    LOGE("error: %s", GifErrorString(Error));
}

int GifPlayer::_prepareGif(JNIEnv *env, const char *filename){
    int Error;
    gif_width = 0;
    gif_height = 0;
    is_play_quit = false;
    threadSleep.reset();
    transparentColorIndex = NO_TRANSPARENT_COLOR;
    if (NULL != gifFile) {
        DGifCloseFile(gifFile, &Error);
        gifFile = NULL;
    }
    _setPlayState(PREPARE);
    if (NULL == (gifFile = DGifOpenFileName(filename, &Error))) {
        _printGifError(Error);
        return -1;
    }
    gif_width = gifFile->SWidth;
    gif_height = gifFile->SHeight;
    LOGD("gif SWidth: %d SHeight: %d", gifFile->SWidth, gifFile->SHeight);
    return 0;
}

uint32_t GifPlayer::_gifColorToColorARGB(const GifColorType &color) {
    return (uint32_t) (MAKE_COLOR_ABGR(color.Red, color.Green, color.Blue));
}

void GifPlayer::_setColorARGB(uint32_t *sPixels, int imageIndex,
                             ColorMapObject *colorMap, GifByteType colorIndex) {
    if (imageIndex > 0 && disposalMode == DISPOSE_DO_NOT && colorIndex == transparentColorIndex) {
        return;
    }
    if (colorIndex != transparentColorIndex || transparentColorIndex == NO_TRANSPARENT_COLOR) {
        *sPixels = _gifColorToColorARGB(colorMap->Colors[colorIndex]);
    } else {
        *sPixels = 0;
    }
}

void GifPlayer::_drawBitmap(JNIEnv *env, int imageIndex, jobject bitmap,
                           SavedImage *SavedImages, ColorMapObject *ColorMap,
                           GifRowType *ScreenBuffer,
                           int bitmapWidth,
                           int left, int top,
                           int width, int height) {
    if(NULL == SavedImages || NULL == ScreenBuffer || NULL == ColorMap){
        LOGE("_drawBitmap parameter is NULL");
        return;
    }
    void *pixels;
    AndroidBitmap_lockPixels(env, bitmap, &pixels);
    uint32_t *sPixels = (uint32_t *) pixels;
    int dataOffset = sizeof(int32_t) * DATA_OFFSET;
    int dH = bitmapWidth * top;
    GifByteType colorIndex;
    for (int h = top; h < height; h++) {
        for (int w = left; w < width; w++) {
            colorIndex = (GifByteType) ScreenBuffer[h][w];
            _setColorARGB(&sPixels[dH + w],
                         imageIndex,
                         ColorMap,
                         colorIndex);
            if (NULL != SavedImages && NULL != SavedImages->RasterBits) {
                SavedImages->RasterBits[dataOffset++] = colorIndex;
            }
        }
        dH += bitmapWidth;
    }
    AndroidBitmap_unlockPixels(env, bitmap);
}

void GifPlayer::_playGif(JNIEnv *env, bool loop, jobject bitmap, jobject runnable) {

    GifRecordType RecordType;
    GifByteType *Extension;
    GifRowType *ScreenBuffer;
    GifByteType *GifExtension;
    ColorMapObject *ColorMap;

    int InterlacedOffset[] = {0, 4, 2, 1}; /* The way Interlaced image should.*/
    int InterlacedJumps[] = {8, 8, 4, 2};    /* be read - offsets and jumps... */
    int ImageNum = 0;
    int Error;
    int i, j, Row, Col, Width, Height, ExtCode,imageCount;
    SavedImage *sp = NULL;
    int32_t delayTime = 0;
    unsigned int dt = 0;
    int32_t *user_image_data;
    size_t rowSize = 0;
    AndroidBitmapInfo bitmapInfo;
    int bitmapWidth;

    _setPlayState(PLAYING);

    AndroidBitmap_getInfo(env, bitmap, &bitmapInfo);
    bitmapWidth = bitmapInfo.stride / 4;

    jclass runClass = env->GetObjectClass(runnable);
    jmethodID runMethod = env->GetMethodID(runClass, "run", "()V");

    if ((ScreenBuffer = (GifRowType *)
            malloc(gif_height * sizeof(GifRowType))) == NULL) {
        LOGE("Failed to allocate memory required, aborted.");
        goto end;
    }
    rowSize = gif_width * sizeof(GifPixelType);
    if ((ScreenBuffer[0] = (GifRowType) malloc(rowSize)) == NULL) {
        LOGE("Failed to allocate memory required, aborted.");
        goto end;
    }
    GifPixelType *buffer;
    buffer = (GifPixelType *) (ScreenBuffer[0]);

    for (i = 0; i < gif_width; i++)
        buffer[i] = (GifPixelType) gifFile->SBackGroundColor;
    for (i = 1; i < gif_height; i++) {
        if ((ScreenBuffer[i] = (GifRowType) malloc(rowSize)) == NULL) {
            LOGE("Failed to allocate memory required, aborted.");
            goto end;
        }
        memcpy(ScreenBuffer[i], ScreenBuffer[0], rowSize);
    }
    syncTime.set_clock();
    do {
        if (DGifGetRecordType(gifFile, &RecordType) == GIF_ERROR) {
            _printGifError(gifFile->Error);
            goto end;
        }
        switch (RecordType) {
            case IMAGE_DESC_RECORD_TYPE:
                if (DGifGetImageDesc(gifFile) == GIF_ERROR) {
                    _printGifError(gifFile->Error);
                    goto end;
                }
                imageCount = gifFile->ImageCount;
                sp = &gifFile->SavedImages[imageCount - 1];
                sp->RasterBits = (unsigned char *) malloc(
                        sizeof(GifPixelType) * gif_width * gif_height +
                        sizeof(int32_t) * 2);
                user_image_data = (int32_t *) sp->RasterBits;
                user_image_data[0] = delayTime;
                user_image_data[1] = transparentColorIndex;
                user_image_data[2] = disposalMode;


                Row = gifFile->Image.Top;
                Col = gifFile->Image.Left;
                Width = gifFile->Image.Width;
                Height = gifFile->Image.Height;


                if (gifFile->Image.Left + gifFile->Image.Width > gif_width ||
                    gifFile->Image.Top + gifFile->Image.Height > gif_height) {
                    LOGE("Image %d is not confined to screen dimension, aborted", ImageNum);
                    goto end;
                }
                if (gifFile->Image.Interlace) {
                    for (i = 0; i < 4; i++)
                        for (j = Row + InterlacedOffset[i]; j < Row + Height;j += InterlacedJumps[i]) {
                            if (DGifGetLine(gifFile, &ScreenBuffer[j][Col],
                                            Width) == GIF_ERROR) {
                                _printGifError(gifFile->Error);
                                goto end;
                            }
                        }
                } else {
                    for (i = 0; i < Height; i++) {
                        if (DGifGetLine(gifFile, &ScreenBuffer[Row++][Col],
                                        Width) == GIF_ERROR) {
                            _printGifError(gifFile->Error);
                            goto end;
                        }
                    }
                }
                ColorMap = (gifFile->Image.ColorMap
                            ? gifFile->Image.ColorMap
                            : gifFile->SColorMap);
                dt = syncTime.synchronize_time(delayTime * 10);
                threadSleep.msleep(dt);
                delayTime = 0;

                pthread_mutex_lock(&play_mutex);
                if (is_pause) {
                    is_pause = false;
                    pthread_cond_wait(&play_cond, &play_mutex);
                }
                pthread_mutex_unlock(&play_mutex);
                _drawBitmap(env, imageCount - 1,
                           bitmap, sp, ColorMap, ScreenBuffer,
                           bitmapWidth,
                           gifFile->Image.Left, gifFile->Image.Top,
                           gifFile->Image.Left + Width, gifFile->Image.Top + Height);

                env->CallVoidMethod(runnable, runMethod);
                syncTime.set_clock();
                break;
            case EXTENSION_RECORD_TYPE:
                if (DGifGetExtension(gifFile, &ExtCode, &Extension) == GIF_ERROR) {
                    _printGifError(gifFile->Error);
                    goto end;
                }
                if (ExtCode == GRAPHICS_EXT_FUNC_CODE) {
                    if (Extension[0] != 4) {
                        _printGifError(GIF_ERROR);
                        goto end;
                    }
                    GifExtension = Extension + 1;
                    delayTime = UNSIGNED_LITTLE_ENDIAN(GifExtension[1], GifExtension[2]);
                    if(delayTime < 1) {
                        delayTime = 5;
                    }
                    if (GifExtension[0] & 0x01) {
                        transparentColorIndex = (int) GifExtension[3];
                    } else {
                        transparentColorIndex = NO_TRANSPARENT_COLOR;
                    }
                    disposalMode = (GifExtension[0] >> 2) & 0x07;
                }
                while (Extension != NULL) {
                    if (DGifGetExtensionNext(gifFile, &Extension) == GIF_ERROR) {
                        _printGifError(gifFile->Error);
                        goto end;
                    }
                }
                break;
            case TERMINATE_RECORD_TYPE:
                break;
            default:
                break;
        }
    } while (RecordType != TERMINATE_RECORD_TYPE && !is_play_quit);


    if(NULL!= gifFile && NULL != ScreenBuffer){
        for (i = 0; i < gif_height; i++) {
            free(ScreenBuffer[i]);
        }
        free(ScreenBuffer);
        ScreenBuffer = NULL;
    } 
    syncTime.set_clock();

    while (!is_play_quit && loop) {
        for (int t = 0; t < imageCount; t++) {
            if (is_play_quit) {
                break;
            }
            SavedImage frame = gifFile->SavedImages[t];
            GifImageDesc frameInfo = frame.ImageDesc;

            ColorMap = (frameInfo.ColorMap
                        ? frameInfo.ColorMap
                        : gifFile->SColorMap);

            user_image_data = (int32_t *) frame.RasterBits;
            delayTime = user_image_data[0];
            transparentColorIndex = user_image_data[1];
            disposalMode = user_image_data[2];
            if (delayTime < 1) {
                delayTime = 5;
            }
            delayTime = syncTime.synchronize_time(delayTime * 10);
            threadSleep.msleep(delayTime);


            pthread_mutex_lock(&play_mutex);
            if (is_pause) {
                is_pause = false;
                pthread_cond_wait(&play_cond, &play_mutex);
            }
            pthread_mutex_unlock(&play_mutex);

            void *pixels;
            AndroidBitmap_lockPixels(env, bitmap, &pixels);
            uint32_t *sPixels = (uint32_t *) pixels;

            int pointPixelIdx = sizeof(int32_t) * DATA_OFFSET;
            int dH = bitmapWidth * frameInfo.Top;
            for (int h = frameInfo.Top; h < frameInfo.Top + frameInfo.Height; h++) {
                for (int w = frameInfo.Left; w < frameInfo.Left + frameInfo.Width; w++) {
                    _setColorARGB(&sPixels[dH + w],
                                 t,
                                 ColorMap,
                                 frame.RasterBits[pointPixelIdx++]);
                }
                dH += bitmapWidth;
            }
            AndroidBitmap_unlockPixels(env, bitmap);
            env->CallVoidMethod(runnable, runMethod);

            syncTime.set_clock();
        }
    }

    end:
    if (NULL != ScreenBuffer) {
        free(ScreenBuffer);
        ScreenBuffer = NULL;
    }

    if (DGifCloseFile(gifFile, &Error) == GIF_ERROR) {
            _printGifError(Error);
    }
    gifFile = NULL;
    _setPlayState(IDLE);
}

jboolean GifPlayer::load(JNIEnv *env,const char *gifPath) {
    PlayState playState;
    int ret;
    _getPlayState(&playState);
    if (playState == IDLE) {
        ret = _prepareGif(env, gifPath);
    } else {
        ret = -1;
    }
    return (jboolean) (ret == 0 ? JNI_TRUE : JNI_FALSE);
}

void GifPlayer::play(JNIEnv *env, jboolean loop,
                      jobject bitmap, jobject runnable) {
    PlayState playState;
    _getPlayState(&playState);
    if (playState == PREPARE) {
        _playGif(env, loop, bitmap, runnable);
    }
}

jint GifPlayer::getWidth() {
    return gif_width;
}

jint GifPlayer::getHeight() {
    return gif_height;
}

void GifPlayer::pause() {
    pthread_mutex_lock(&play_mutex);
    if (!is_pause) {
        is_pause = true;
    }
    pthread_mutex_unlock(&play_mutex);
}

void GifPlayer::resume() {
    pthread_mutex_lock(&play_mutex);
    if (is_pause) {
        is_pause = false;
    }
    pthread_cond_signal(&play_cond);
    pthread_mutex_unlock(&play_mutex);
}

void GifPlayer::stop() {
    pthread_mutex_lock(&play_mutex);
    is_play_quit = true;
    is_pause = false;
    pthread_cond_signal(&play_cond);
    pthread_mutex_unlock(&play_mutex);
    threadSleep.interrupt();
}
