package com.coloros.systemui.keyguard.security.verify;

import android.util.Log;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import java.util.Arrays;
import java.util.HashMap;

/* JADX INFO: loaded from: classes2.dex */
public class RpmbResultParser {
    private static final int INT_LEN = 4;
    private static final int RESULT_HEAD_LEN = 12;
    private static final int RESULT_PARAM_HEAD_LEN = 8;
    private static final String TAG = "RpmbResultParser";

    static ResultSummary parse(byte[] bArr) throws Throwable {
        if (KeyguardUtils.isArrayEmpty(bArr)) {
            Log.e(TAG, "parse(), buffer is empty");
            return null;
        }
        ResultSummary resultSummary = new ResultSummary();
        int length = bArr.length;
        int i = 12;
        if (length >= 12) {
            byte[] bArrCopyOfRange = Arrays.copyOfRange(bArr, 0, 4);
            if (!KeyguardUtils.isArrayEmpty(bArrCopyOfRange)) {
                int iByteArrayToInt = KeyguardUtils.byteArrayToInt(bArrCopyOfRange);
                if (iByteArrayToInt <= 0) {
                    Log.e(TAG, "parse(), invalid methodTypeCode = " + iByteArrayToInt);
                    return null;
                }
                MethodType methodType = MethodType.get(iByteArrayToInt);
                if (methodType != null) {
                    resultSummary.setMethodType(methodType);
                    byte[] bArrCopyOfRange2 = Arrays.copyOfRange(bArr, 4, 8);
                    if (!KeyguardUtils.isArrayEmpty(bArrCopyOfRange2)) {
                        int iByteArrayToInt2 = KeyguardUtils.byteArrayToInt(bArrCopyOfRange2);
                        if (iByteArrayToInt2 != 0) {
                            Log.e(TAG, "parse(), exeResultCode = " + iByteArrayToInt2);
                            return resultSummary;
                        }
                        resultSummary.setIsExeSuccess(true);
                        byte[] bArrCopyOfRange3 = Arrays.copyOfRange(bArr, 8, 12);
                        if (!KeyguardUtils.isArrayEmpty(bArrCopyOfRange3)) {
                            int iByteArrayToInt3 = KeyguardUtils.byteArrayToInt(bArrCopyOfRange3);
                            if (iByteArrayToInt3 > 0) {
                                resultSummary.setParamsNum(iByteArrayToInt3);
                                for (int i2 = 0; i2 < iByteArrayToInt3; i2++) {
                                    int i3 = i + 8;
                                    if (i3 >= length) {
                                        Log.e(TAG, "parse(), invalid (hasParsedBytesNum + RESULT_PARAM_HEAD_LEN) = " + i3 + ", totalBufferNum = " + length);
                                        return null;
                                    }
                                    ResultParam resultParam = new ResultParam();
                                    int i4 = i + 4;
                                    byte[] bArrCopyOfRange4 = Arrays.copyOfRange(bArr, i, i4);
                                    if (KeyguardUtils.isArrayEmpty(bArrCopyOfRange4)) {
                                        Log.e(TAG, "parse(), methodParamsTypeBytes is empty i = " + i2);
                                        return null;
                                    }
                                    MethodParamType methodParamType = MethodParamType.get(KeyguardUtils.byteArrayToInt(bArrCopyOfRange4));
                                    if (methodParamType == null) {
                                        Log.e(TAG, "parse(), methodParamType is null, i = " + i2);
                                        return null;
                                    }
                                    resultParam.setMethodParamType(methodParamType);
                                    int i5 = i4 + 4;
                                    byte[] bArrCopyOfRange5 = Arrays.copyOfRange(bArr, i4, i5);
                                    if (KeyguardUtils.isArrayEmpty(bArrCopyOfRange5)) {
                                        Log.e(TAG, "parse(), bufferLenBytes is empty i = " + i2);
                                        return null;
                                    }
                                    int iByteArrayToInt4 = KeyguardUtils.byteArrayToInt(bArrCopyOfRange5);
                                    if (iByteArrayToInt4 > 0) {
                                        resultParam.setBufferLen(iByteArrayToInt4);
                                        int bufferLen = resultParam.getBufferLen();
                                        int i6 = i5 + bufferLen;
                                        if (i6 > length) {
                                            Log.e(TAG, "parse(), bufferLenBytes is empty i = " + i2 + ", hasParsedBytesNum = " + i5 + ", bufferlen = " + bufferLen + ", totalBufferNum = " + length);
                                            return null;
                                        }
                                        byte[] bArrCopyOfRange6 = Arrays.copyOfRange(bArr, i5, i6);
                                        if (KeyguardUtils.isArrayEmpty(bArrCopyOfRange6)) {
                                            Log.e(TAG, "parse(), resultBuffer is empty i = " + i2);
                                            return null;
                                        }
                                        resultParam.setBuffer(bArrCopyOfRange6);
                                        resultSummary.addResultParam(resultParam);
                                        i = i6;
                                    } else {
                                        Log.w(TAG, "parse(), bufferLen is invalid, i = " + i2);
                                        i = i4;
                                    }
                                }
                            } else {
                                Log.w(TAG, "parse(), invalid paramsNum = " + iByteArrayToInt3);
                            }
                        } else {
                            Log.e(TAG, "parse(), paramsNumBytes is empty");
                            return null;
                        }
                    } else {
                        Log.e(TAG, "parse(), isExeSuccessBytes is empty");
                        return null;
                    }
                } else {
                    Log.e(TAG, "parse(), invalid methodType is null");
                    return null;
                }
            } else {
                Log.e(TAG, "parse(), methodTypeBytes is empty");
                return null;
            }
        } else {
            Log.d(TAG, "parse(), totalBufferNum = " + length);
        }
        return resultSummary;
    }

    static class ResultSummary {
        private MethodType mMethodType = null;
        private boolean mIsExeSuccess = false;
        private int mParamsNum = 0;
        private HashMap<MethodParamType, ResultParam> mResultParamMap = new HashMap<>();

        ResultSummary() {
        }

        void setMethodType(MethodType methodType) {
            this.mMethodType = methodType;
        }

        MethodType getMethodType() {
            return this.mMethodType;
        }

        boolean isExeSuccess() {
            return this.mIsExeSuccess;
        }

        void setIsExeSuccess(boolean z) {
            this.mIsExeSuccess = z;
        }

        void setParamsNum(int i) {
            this.mParamsNum = i;
        }

        int getParamsNum() {
            return this.mParamsNum;
        }

        void addResultParam(ResultParam resultParam) {
            if (resultParam == null || resultParam.getMethodParamType() == null) {
                return;
            }
            this.mResultParamMap.put(resultParam.getMethodParamType(), resultParam);
        }

        HashMap<MethodParamType, ResultParam> getResultParamMap() {
            return this.mResultParamMap;
        }

        ResultParam getResultParam(MethodParamType methodParamType) {
            HashMap<MethodParamType, ResultParam> map;
            if (methodParamType == null || (map = this.mResultParamMap) == null) {
                return null;
            }
            return map.get(methodParamType);
        }
    }

    static class ResultParam {
        private MethodParamType mMethodParamType = null;
        private int mBufferLen = 0;
        private byte[] mBuffer = null;

        ResultParam() {
        }

        void setMethodParamType(MethodParamType methodParamType) {
            this.mMethodParamType = methodParamType;
        }

        MethodParamType getMethodParamType() {
            return this.mMethodParamType;
        }

        void setBufferLen(int i) {
            this.mBufferLen = i;
        }

        int getBufferLen() {
            return this.mBufferLen;
        }

        void setBuffer(byte[] bArr) {
            this.mBuffer = bArr;
        }

        byte[] getBuffer() {
            return this.mBuffer;
        }
    }
}
