#define LOG_NDEBUG 0
#define LOG_TAG "UpdateWaitThread"

#include <android-base/logging.h>
#include <cutils/trace.h>
#include <gui/Surface.h>
#include <sys/resource.h>
#include <sys/prctl.h>

#include "CommonDefs.h"
#include "UpdateWaitThread.h"

namespace android {

UpdateWaitThread::UpdateWaitThread(sp<EventQueue> queue):
    mEventQueue(queue) {
    mMutex = new Mutex();
    mCondition = new Condition();
}

UpdateWaitThread::~UpdateWaitThread() {
    LOG(DEBUG) << "~UpdateWaitThread";

    if (!mStop) {
        stop();
    }

    delete mCondition;
    delete mMutex;
}

void UpdateWaitThread::start() {
    mStop = false;
    setpriority(PRIO_PROCESS, 0, HAL_PRIORITY_URGENT_DISPLAY);
    prctl(PR_SET_NAME,"waitToUpdateRegion");

    mWaitThread = std::thread([this]() {
        LOG(DEBUG) << "UpdateWait thread start";
        while (!mStop) {
            mMutex->lock(); {
                if (mNeedWaitTime > 0) {
                    usleep(mNeedWaitTime*1000);
                }
                mNeedWaitTime = 0;
                mEventQueue->enqueue(EVENT_TYPE_UPDATE_REGION);
                mCondition->wait(*mMutex);
            } mMutex->unlock();
        }
        LOG(DEBUG) << "UpdateWait thread stop";
    });
}

void UpdateWaitThread::stop() {
    mStop = true;
    mMutex->lock(); {
        mNeedWaitTime = 0;
        mCondition->signal();
    } mMutex->unlock();

    if (mWaitThread.joinable()) {
        mWaitThread.join();
    }
}

void UpdateWaitThread::waitToUpdateRegion(int waitTime) {
    mMutex->lock(); {
        mNeedWaitTime = waitTime; 
        mCondition->signal();
    } mMutex->unlock();
}

};
