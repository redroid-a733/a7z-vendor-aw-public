#pragma once

#include <thread>

#include <utils/Condition.h>
#include <utils/RefBase.h>

#include "EventQueue.h"

namespace android {

class UpdateWaitThread : public virtual RefBase {

public:
    UpdateWaitThread(sp<EventQueue> queue);
    virtual  ~UpdateWaitThread();

    void start();
    void stop();
    void waitToUpdateRegion(int waitTime);

private:
    sp<EventQueue> mEventQueue;

    std::thread mWaitThread;
    bool mStop = false;
    Mutex *mMutex;
    Condition *mCondition;
    int mNeedWaitTime = 0; /*ms*/
};

};//namespace android


