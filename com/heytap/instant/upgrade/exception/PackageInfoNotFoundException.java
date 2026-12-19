package com.heytap.instant.upgrade.exception;

/* JADX INFO: loaded from: classes.dex */
public class PackageInfoNotFoundException extends UpgradeException {
    private String packageName;

    public PackageInfoNotFoundException(String str) {
        this.packageName = str;
    }

    @Override // java.lang.Throwable
    public String getMessage() {
        return "package info " + this.packageName + " not found !";
    }

    public String getPackageName() {
        return this.packageName;
    }
}
