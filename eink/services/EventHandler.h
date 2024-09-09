#pragma once

#include <thread>
#include <utils/RefBase.h>
#include "EventQueue.h"

namespace android {

class EventHandler : public virtual RefBase {

public:

    EventHandler(sp<EventQueue> queue);
    ~EventHandler();
    void start();
    void stop();
    void debug(bool debug);

private:
    void OnInputDetected(int key_code);
    int OnInputEvent(int fd, uint32_t epevents);

    std::thread mInputThread;
    bool mStop;
    sp<EventQueue> mEventQueue;

    bool mDebug = false;
};

};//namespace android


