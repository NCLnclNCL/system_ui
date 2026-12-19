package com.coloros.systemui.keyguard.security.verify;

import android.os.SystemProperties;
import com.android.keyguard.KeyguardSecurityModel;
import java.util.HashMap;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardVerifyState {
    private static final String CODE_GET_RPMB_FAILED_REASON = "getPwdFromRPMBFailedReason";
    private static final String CODE_GET_RPMB_RESULT = "isGetPwdFromRPMBSuccess";
    private static final String CODE_IS_FACE_OPEN = "isFaceOpen";
    private static final String CODE_IS_FLASH_LOCK = "isBootFlashLocked";
    private static final String CODE_IS_FP_OPEN = "isFingerPrintOpen";
    private static final String CODE_IS_NEED_VERIFY_PWD = "isNeedVerifyPwdWhenReboot";
    private static final String CODE_RESTATR_MODE = "oppoRestartMode";
    private static final String CODE_RPMB_VERIFY_RESULT = "isRPMBVerifySuccessInTimes";
    private static final String CODE_SECURITY_MODE = "securityMode";
    private static final String CODE_SILENT_REBOOT_TIME = "silentRebootTime";
    private static final String CODE_SYSTEM_REBOOT = "systemReboot";
    private static final String FLASH_LOCK_UNLOCKED = "0";
    private static final String RO_BOOT_FLASH_LOCKED = "ro.boot.flash.locked";
    private static final String TAG = "KeyguardVerifyState";
    private HashMap<String, String> mInfoMap = new HashMap<>(15);

    KeyguardVerifyState() {
    }

    void handleSystemRebooted(int i, long j, int i2, boolean z, boolean z2) {
        addInfo(CODE_RESTATR_MODE, i != 1);
        addInfo(CODE_SILENT_REBOOT_TIME, j > 0);
        addInfo(CODE_SYSTEM_REBOOT, i2 > 0);
        addInfo(CODE_IS_FP_OPEN, z);
        addInfo(CODE_IS_FACE_OPEN, z2);
        addInfo(CODE_IS_FLASH_LOCK, "0".equals(SystemProperties.get(RO_BOOT_FLASH_LOCKED)));
    }

    private void addInfo(String str, String str2) {
        if (str2 == null) {
            return;
        }
        this.mInfoMap.put(str, str2);
    }

    private void addInfo(String str, boolean z) {
        addInfo(str, z ? "true" : "false");
    }

    void addNeedVerifyPwd(boolean z) {
        addInfo(CODE_IS_NEED_VERIFY_PWD, z);
    }

    void addSecurityModeInfo(KeyguardSecurityModel.SecurityMode securityMode) {
        this.mInfoMap.put(CODE_SECURITY_MODE, securityMode.name());
    }

    void addGetRpmbResult(boolean z, String str) {
        addInfo(CODE_GET_RPMB_RESULT, z);
        if (z) {
            return;
        }
        addInfo(CODE_GET_RPMB_FAILED_REASON, str);
    }

    void addRPMBVerifyResult(boolean z, int i) {
        addInfo(CODE_RPMB_VERIFY_RESULT + i, z);
    }

    HashMap<String, String> getInfoMap() {
        return this.mInfoMap;
    }
}
