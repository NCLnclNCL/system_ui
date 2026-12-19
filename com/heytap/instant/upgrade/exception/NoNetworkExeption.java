package com.heytap.instant.upgrade.exception;

/* JADX INFO: loaded from: classes.dex */
public class NoNetworkExeption extends UpgradeException {
    private Throwable appearanceCause;

    public NoNetworkExeption() {
    }

    public NoNetworkExeption(Throwable th) {
        this.appearanceCause = th;
    }

    public Throwable getAppearanceCause() {
        return this.appearanceCause;
    }

    @Override // java.lang.Throwable
    public String getMessage() {
        if (("No Network!" + this.appearanceCause) == null) {
            return "";
        }
        return " AppearanceCause : " + this.appearanceCause.toString();
    }

    public void setAppearanceCause(Throwable th) {
        this.appearanceCause = th;
    }
}
