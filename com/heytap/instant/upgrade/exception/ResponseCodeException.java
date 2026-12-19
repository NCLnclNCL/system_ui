package com.heytap.instant.upgrade.exception;

import android.text.TextUtils;

/* JADX INFO: loaded from: classes.dex */
public class ResponseCodeException extends UpgradeException {
    private String extraMessage;
    private int mResponseCode;

    public ResponseCodeException(int i) {
        this.mResponseCode = i;
    }

    public ResponseCodeException(int i, String str) {
        this(i);
        this.extraMessage = str;
    }

    @Override // java.lang.Throwable
    public String getMessage() {
        StringBuilder sb = new StringBuilder("response code error:");
        sb.append(getResponseCode());
        if (!TextUtils.isEmpty(this.extraMessage)) {
            sb.append("#");
            sb.append(this.extraMessage);
        }
        return sb.toString();
    }

    public int getResponseCode() {
        return this.mResponseCode;
    }
}
