package com.heytap.instant.upgrade.exception;

/* JADX INFO: loaded from: classes.dex */
public class ContentLengthException extends UpgradeException {
    private int contentLength;

    public ContentLengthException(int i) {
        this.contentLength = i;
    }

    @Override // java.lang.Throwable
    public String getMessage() {
        return "content length error : " + this.contentLength;
    }
}
