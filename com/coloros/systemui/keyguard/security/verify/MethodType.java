package com.coloros.systemui.keyguard.security.verify;

import com.coloros.systemui.gesture.FullScreenGestureControl;

/* JADX INFO: loaded from: classes2.dex */
public enum MethodType {
    CE_CMD_PMS_FIRST_CMD(FullScreenGestureControl.SWIPE_ACTION_NONE),
    CE_CMD_PMS_ENROLL(FullScreenGestureControl.SWIPE_ACTION_MENU),
    CE_CMD_PMS_VERIFY(FullScreenGestureControl.SWIPE_ACTION_CENTER),
    CE_CMD_PMS_MODIFY(FullScreenGestureControl.SWIPE_ACTION_BACK),
    CE_CMD_PMS_DELETE(4004),
    CE_CMD_PMS_GET_INFO(4005),
    CE_CMD_PMS_REQUEST_ENCRYPT_DATA(4006),
    CE_CMD_PMS_RESET_ALL_DATA(4007),
    CE_CMD_PMS_MAX_CMD(4008);

    private int mCode;

    MethodType(int i) {
        this.mCode = i;
    }

    public static MethodType get(int i) {
        for (MethodType methodType : values()) {
            if (methodType.getCode() == i) {
                return methodType;
            }
        }
        return null;
    }

    public int getCode() {
        return this.mCode;
    }
}
