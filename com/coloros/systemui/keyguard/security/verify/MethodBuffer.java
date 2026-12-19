package com.coloros.systemui.keyguard.security.verify;

import android.text.TextUtils;
import android.util.Log;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import java.util.Arrays;

/* JADX INFO: loaded from: classes2.dex */
public class MethodBuffer {
    private static final int BUFFER_SIZE = 10000;
    private static final String TAG = "MethodBuffer";
    private byte[] mBuffer;
    private MethodType mMethodType;
    private int mParamNum;

    MethodBuffer(MethodType methodType) {
        this.mMethodType = methodType;
    }

    public int getParamNum() {
        return this.mParamNum;
    }

    MethodBuffer appendStringParam(MethodParamType methodParamType, String str) {
        if (methodParamType != null && !TextUtils.isEmpty(str)) {
            appendBytes(getParamBuffer(methodParamType, KeyguardUtils.getUTF8Bytes(str)));
        }
        return this;
    }

    MethodBuffer appendIntParam(MethodParamType methodParamType, int i) {
        appendBytes(getParamBuffer(methodParamType, KeyguardUtils.intToByteArray(i)));
        return this;
    }

    MethodBuffer appendBytesParam(MethodParamType methodParamType, byte[] bArr) {
        appendBytes(getParamBuffer(methodParamType, bArr));
        return this;
    }

    byte[] buildBuffer() {
        MethodType methodType = this.mMethodType;
        if (methodType != null) {
            return concat(concat(KeyguardUtils.intToByteArray(methodType.getCode()), KeyguardUtils.intToByteArray(10000)), KeyguardUtils.intToByteArray(this.mParamNum), this.mBuffer);
        }
        return null;
    }

    private void appendBytes(byte[] bArr) {
        if (!KeyguardUtils.isArrayEmpty(bArr)) {
            byte[] bArr2 = this.mBuffer;
            if (bArr2 == null) {
                this.mBuffer = bArr;
            } else {
                this.mBuffer = concat(bArr2, bArr);
            }
            this.mParamNum++;
            return;
        }
        Log.e(TAG, "appendBytes bytes is empty");
    }

    private static byte[] getParamBuffer(MethodParamType methodParamType, byte[] bArr) throws Throwable {
        byte[] bArrConcat = null;
        try {
            boolean zIsArrayEmpty = KeyguardUtils.isArrayEmpty(bArr);
            if (methodParamType != null && !zIsArrayEmpty) {
                byte[] bArrIntToByteArray = KeyguardUtils.intToByteArray(methodParamType.getCode());
                byte[] bArrIntToByteArray2 = KeyguardUtils.intToByteArray(bArr.length);
                if (!KeyguardUtils.isArrayEmpty(bArrIntToByteArray) && !zIsArrayEmpty && !KeyguardUtils.isArrayEmpty(bArrIntToByteArray2)) {
                    bArrConcat = concat(bArrIntToByteArray, bArrIntToByteArray2, bArr);
                } else {
                    Log.e(TAG, "getParamBuffer at least one array is empty");
                }
            } else {
                Log.e(TAG, "getParamBuffer methodParamType = " + methodParamType + ", isParamBufferArrayEmpty = " + zIsArrayEmpty);
            }
        } catch (Exception e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "getParamBuffer e = " + e.getMessage(), e);
        }
        return bArrConcat;
    }

    private static byte[] concat(byte[] bArr, byte[] bArr2) {
        if (bArr == null || bArr.length == 0) {
            return bArr2;
        }
        if (bArr2 == null || bArr2.length == 0) {
            return bArr;
        }
        byte[] bArrCopyOf = Arrays.copyOf(bArr, bArr.length + bArr2.length);
        System.arraycopy(bArr2, 0, bArrCopyOf, bArr.length, bArr2.length);
        return bArrCopyOf;
    }

    private static byte[] concat(byte[] bArr, byte[] bArr2, byte[] bArr3) {
        return concat(concat(bArr, bArr2), bArr3);
    }
}
