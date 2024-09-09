package com.allwinnertech.socs.npu;

public class JniNpuTest {
    static {
        System.loadLibrary("npujni");
    }

    public native int checkNpu();

    public native int runNetwork();
}
