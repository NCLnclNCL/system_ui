package com.coloros.systemui.keyguard.security.verify;

import android.util.Log;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import java.nio.charset.StandardCharsets;

/* JADX INFO: loaded from: classes2.dex */
public class RpmbChecker {
    private static final int CHALLENGE_LENGTH = 64;
    private static final int PASSWORD_QUALITY_COMPLEX = 4;
    private static final int PASSWORD_QUALITY_NUMERIC_COMPLEX = 3;
    private static final int PASSWORD_QUALITY_NUMERIC_FOUR = 1;
    private static final int PASSWORD_QUALITY_NUMERIC_SIX = 2;
    private static final int PASSWORD_QUALITY_PATTERN = 5;
    private static final int PASSWORD_QUALITY_UNSPECIFIED = 0;
    private static final int SCREEN_LOCK_SYSTEM_TYPE = 2;
    private static final String TAG = "RpmbChecker";
    private static final int VERIFY_TOKEN_TYPE_DEFAULT = 8;
    private static final int VERIFY_TOKEN_TYPE_REBOOT_SILENCE = 9;
    private static int sSystemType = 2;

    public interface OnCheckPasswordCallback {
        void onChecked(boolean z, byte[] bArr, String str);
    }

    public interface OnCheckTokenCallback {
        void onChecked(boolean z, byte[] bArr);
    }

    private static int getUserPasswordType(int i) {
        if (i == 0) {
            return 0;
        }
        if (i == 65536) {
            return 5;
        }
        if (i == 131072) {
            return 2;
        }
        if (i != 196608) {
            return (i == 262144 || i == 327680) ? 4 : 2;
        }
        return 3;
    }

    static void checkPassword(byte[] bArr, boolean z, OnCheckPasswordCallback onCheckPasswordCallback) {
        int i;
        if (z) {
            i = 9;
            bArr = new byte[10];
        } else {
            i = 8;
        }
        if (bArr == null || sSystemType != 2) {
            KgdLogUtil.normal(TAG, "checkPassword Illegal");
        }
        try {
            RpmbResultParser.ResultSummary resultSummary = RpmbResultParser.parse(RpmbChannel.getInstance().processCmdV2(new MethodBuffer(MethodType.CE_CMD_PMS_VERIFY).appendIntParam(MethodParamType.PMS_TYPE_T, sSystemType).appendIntParam(MethodParamType.PMS_VERIFY_TYPE_T, i).appendBytesParam(MethodParamType.PMS_VERIFY_BUFFER_T, bArr).buildBuffer()));
            if (isMethodExecuteSuccess(resultSummary, MethodType.CE_CMD_PMS_VERIFY) && resultSummary != null) {
                RpmbResultParser.ResultParam resultParam = resultSummary.getResultParam(MethodParamType.PMS_CHALLENGE_T);
                if (resultParam == null) {
                    Log.e(TAG, "checkPassword, failed, getResultParam null.");
                    KeyguardVerifyManager.sRpmbCheckFailedReason = "resultParamNull";
                    return;
                }
                byte[] buffer = resultParam.getBuffer();
                if (!KeyguardUtils.isArrayEmpty(buffer)) {
                    KgdLogUtil.normal(TAG, "checkPassword succeed");
                    if (onCheckPasswordCallback != null) {
                        RpmbResultParser.ResultParam resultParam2 = resultSummary.getResultParam(MethodParamType.PMS_PWD_INFO_T);
                        if (resultParam2 != null) {
                            byte[] buffer2 = resultParam2.getBuffer();
                            if (!KeyguardUtils.isArrayEmpty(buffer2)) {
                                onCheckPasswordCallback.onChecked(true, buffer, byteArrayToString(buffer2));
                                return;
                            } else {
                                KeyguardVerifyManager.sRpmbCheckFailedReason = "passwordBufferEmpty";
                                return;
                            }
                        }
                        KeyguardVerifyManager.sRpmbCheckFailedReason = "resultSummaryGetResultParamNull";
                        return;
                    }
                } else {
                    KeyguardVerifyManager.sRpmbCheckFailedReason = "resultParamBufferEmpty";
                }
            }
        } catch (Exception e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "checkPassword e = " + e.getMessage(), e);
            KeyguardVerifyManager.sRpmbCheckFailedReason = "exception: " + e.getMessage();
        }
        KgdLogUtil.normal(TAG, "checkPassword fail");
        if (onCheckPasswordCallback != null) {
            onCheckPasswordCallback.onChecked(false, null, "");
        }
    }

    static void checkToken(byte[] bArr, OnCheckTokenCallback onCheckTokenCallback) throws Throwable {
        if (bArr == null || sSystemType != 2) {
            Log.e(TAG, "checkToken(), Illegal");
            return;
        }
        if (isScreenLockGetInfoSuccess()) {
            try {
                byte[] bArrProcessCmdV2 = RpmbChannel.getInstance().processCmdV2(new MethodBuffer(MethodType.CE_CMD_PMS_VERIFY).appendIntParam(MethodParamType.PMS_TYPE_T, sSystemType).appendIntParam(MethodParamType.PMS_VERIFY_TYPE_T, 8).appendBytesParam(MethodParamType.PMS_VERIFY_BUFFER_T, bArr).buildBuffer());
                KgdLogUtil.normal(TAG, "checkToken(), processCmdV2 ok");
                RpmbResultParser.ResultSummary resultSummary = RpmbResultParser.parse(bArrProcessCmdV2);
                KgdLogUtil.normal(TAG, "checkToken(), RpmbResultParser.parse ok");
                if (isMethodExecuteSuccess(resultSummary, MethodType.CE_CMD_PMS_VERIFY)) {
                    RpmbResultParser.ResultParam resultParam = resultSummary.getResultParam(MethodParamType.PMS_CHALLENGE_T);
                    if (resultParam == null) {
                        Log.e(TAG, "checkToken, failed, getResultParam null.");
                        return;
                    }
                    KgdLogUtil.normal(TAG, "checkToken(), getResultParam ok");
                    byte[] buffer = resultParam.getBuffer();
                    if (!KeyguardUtils.isArrayEmpty(buffer)) {
                        KgdLogUtil.normal(TAG, "checkToken succeed");
                        if (onCheckTokenCallback != null) {
                            onCheckTokenCallback.onChecked(true, buffer);
                            return;
                        }
                    }
                }
            } catch (Exception e) {
                LogUtil.trace(LogUtil.TAG_COMMON, TAG, "checkToken e = " + e.getMessage(), e);
            }
            KgdLogUtil.normal(TAG, "checkToken fail");
            if (onCheckTokenCallback != null) {
                onCheckTokenCallback.onChecked(false, null);
            }
        }
    }

    static void modifyPasswordPrivacyByChallenge(byte[] bArr, int i, String str) throws Throwable {
        if (bArr == null || bArr.length != 64) {
            KgdLogUtil.normal(TAG, "modifyPasswordPrivacyByChallenge challenge null");
            return;
        }
        try {
            RpmbResultParser.ResultSummary resultSummary = RpmbResultParser.parse(RpmbChannel.getInstance().processCmdV2(new MethodBuffer(MethodType.CE_CMD_PMS_MODIFY).appendIntParam(MethodParamType.PMS_TYPE_T, sSystemType).appendBytesParam(MethodParamType.PMS_CHALLENGE_T, bArr).appendIntParam(MethodParamType.PMS_INFO_TYPE_T, 1).appendIntParam(MethodParamType.PMS_PWD_TYPE_T, getUserPasswordType(i)).appendBytesParam(MethodParamType.PMS_INFO_BUFFER_T, stringToByteArray(str)).buildBuffer()));
            if (isMethodExecuteSuccess(resultSummary, MethodType.CE_CMD_PMS_MODIFY)) {
                RpmbResultParser.ResultParam resultParam = resultSummary.getResultParam(MethodParamType.PMS_HANDLER_T);
                if (resultParam == null) {
                    Log.e(TAG, "modifyPasswordPrivacyByChallenge, failed, getResultParam null.");
                    return;
                } else if (!KeyguardUtils.isArrayEmpty(resultParam.getBuffer())) {
                    KgdLogUtil.normal(TAG, "modifyPasswordPrivacyByChallenge succeed");
                    return;
                }
            }
        } catch (Exception e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "modifyPasswordPrivacyByChallenge e = " + e.getMessage(), e);
        }
        KgdLogUtil.normal(TAG, "modifyPasswordPrivacyByChallenge fail");
    }

    private static boolean isMethodExecuteSuccess(RpmbResultParser.ResultSummary resultSummary, MethodType methodType) {
        KgdLogUtil.normal(TAG, "isMethodExecuteSuccess(), methodType = " + methodType);
        if (resultSummary == null) {
            Log.e(TAG, "isMethodExecuteSuccess(), resultSummary is null");
            KeyguardVerifyManager.sRpmbCheckFailedReason = "resultSummaryNull";
            return false;
        }
        if (methodType == null) {
            Log.e(TAG, "isMethodExecuteSuccess(), methodType is null");
            KeyguardVerifyManager.sRpmbCheckFailedReason = "methodTypeNull";
            return false;
        }
        MethodType methodType2 = resultSummary.getMethodType();
        if (methodType2 == null) {
            Log.e(TAG, "isMethodExecuteSuccess(), resultMethodType is null");
            KeyguardVerifyManager.sRpmbCheckFailedReason = "resultMethodTypeNull";
            return false;
        }
        if (methodType2.getCode() != methodType.getCode()) {
            Log.e(TAG, "isMethodExecuteSuccess(), resultMethodType = " + methodType2 + ", methodType = " + methodType);
            KeyguardVerifyManager.sRpmbCheckFailedReason = "methodTypeCodeDiff";
            return false;
        }
        if (resultSummary.isExeSuccess()) {
            return true;
        }
        Log.e(TAG, "isMethodExecuteSuccess isExeSuccess = false");
        KeyguardVerifyManager.sRpmbCheckFailedReason = "resultSummaryIsExeFailed";
        return false;
    }

    private static boolean isScreenLockGetInfoSuccess() {
        boolean zIsMethodExecuteSuccess;
        try {
            zIsMethodExecuteSuccess = isMethodExecuteSuccess(RpmbResultParser.parse(RpmbChannel.getInstance().processCmdV2(new MethodBuffer(MethodType.CE_CMD_PMS_GET_INFO).appendIntParam(MethodParamType.PMS_TYPE_T, sSystemType).buildBuffer())), MethodType.CE_CMD_PMS_GET_INFO);
        } catch (Exception e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "isScreenLockGetInfoSuccess(), e=" + e.getMessage(), e);
            zIsMethodExecuteSuccess = false;
        }
        KgdLogUtil.normal(TAG, "isScreenLockGetInfoSuccess=" + zIsMethodExecuteSuccess);
        return zIsMethodExecuteSuccess;
    }

    private static byte[] stringToByteArray(String str) {
        byte[] bArr = new byte[32];
        byte[] bytes = str.getBytes(StandardCharsets.UTF_8);
        System.arraycopy(bytes, 0, bArr, 0, bytes.length);
        return bArr;
    }

    private static String byteArrayToString(byte[] bArr) {
        int length = bArr.length;
        do {
            length--;
            if (length <= 0) {
                length = 0;
                break;
            }
        } while (bArr[length] == 0);
        byte[] bArr2 = new byte[length + 1];
        System.arraycopy(bArr, 0, bArr2, 0, bArr2.length);
        return new String(bArr2, 0, bArr2.length, StandardCharsets.UTF_8);
    }
}
