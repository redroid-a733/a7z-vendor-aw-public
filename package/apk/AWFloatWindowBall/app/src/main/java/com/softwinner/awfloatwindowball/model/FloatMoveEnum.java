package com.softwinner.awfloatwindowball.model;

public enum FloatMoveEnum {

    INACTIVE(1, "CAN NOT MOVE ABLE"),

    ACTIVE(2, "MOVE ABLE"),

    SLIDE(3, "BOUNDARY REBOUND");

    private int mCode;
    private String mDesc;

    FloatMoveEnum(int code, String desc) {
        this.mCode = code;
        this.mDesc = desc;
    }

    public int getCode() {
        return mCode;
    }

    public String getDesc() {
        return mDesc;
    }

    @Override
    public String toString() {
        return this.mDesc;
    }
}
