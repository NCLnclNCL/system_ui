package com.color.compat.content.pm;

import android.content.pm.ApplicationInfo;
import android.content.pm.PackageParser;
import android.content.pm.Signature;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.content.pm.PackageParserWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import java.io.File;

/* JADX INFO: loaded from: classes2.dex */
public class PackageParserNative {
    private static final String TAG = "PackageParserNative";

    private PackageParserNative() {
    }

    @RequiresApi(api = 28)
    public static PackageNative parsePackage(File file, int i) {
        try {
            if (VersionUtils.isQ()) {
                PackageParserWrapper.PackageWrapper packageWrapper = PackageParserWrapper.parsePackage(file, i);
                if (packageWrapper != null) {
                    return new PackageNative(packageWrapper);
                }
            } else if (VersionUtils.isP()) {
                PackageParser.Package r2 = new PackageParser().parsePackage(file, i);
                if (r2 != null) {
                    return new PackageNative(r2);
                }
            } else {
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
        return null;
    }

    @RequiresApi(api = 29)
    public static void collectCertificates(PackageNative packageNative, boolean z) {
        if (packageNative == null || packageNative.mPackageWrapper == null) {
            return;
        }
        try {
            PackageParserWrapper.collectCertificates(packageNative.mPackageWrapper, z);
        } catch (Exception e) {
            Log.e(TAG, e.toString());
        }
    }

    public static class PackageNative {
        private PackageParser.Package mPackage;
        private PackageParserWrapper.PackageWrapper mPackageWrapper;

        private PackageNative(PackageParserWrapper.PackageWrapper packageWrapper) {
            this.mPackageWrapper = packageWrapper;
        }

        private PackageNative(PackageParser.Package r1) {
            this.mPackage = r1;
        }

        @RequiresApi(api = 29)
        public Signature[] getSignatures() {
            try {
                if (VersionUtils.isQ()) {
                    if (this.mPackageWrapper != null) {
                        return this.mPackageWrapper.getSignatures();
                    }
                    return null;
                }
                throw new UnSupportedApiVersionException();
            } catch (Throwable th) {
                Log.e(PackageParserNative.TAG, th.toString());
                return null;
            }
        }

        @RequiresApi(api = 29)
        public String getVersionName() {
            try {
                if (VersionUtils.isQ()) {
                    if (this.mPackageWrapper != null) {
                        return this.mPackageWrapper.getVersionName();
                    }
                    return null;
                }
                throw new UnSupportedApiVersionException();
            } catch (Throwable th) {
                Log.e(PackageParserNative.TAG, th.toString());
                return null;
            }
        }

        @RequiresApi(api = 28)
        public int getVersionCode() {
            try {
                if (VersionUtils.isQ()) {
                    if (this.mPackageWrapper != null) {
                        return this.mPackageWrapper.getVersionCode();
                    }
                    return -1;
                }
                if (VersionUtils.isP()) {
                    if (this.mPackage != null) {
                        return this.mPackage.mVersionCode;
                    }
                    return -1;
                }
                throw new UnSupportedApiVersionException();
            } catch (Throwable th) {
                Log.e(PackageParserNative.TAG, th.toString());
                return -1;
            }
        }

        @RequiresApi(api = 28)
        public String getPackageName() {
            try {
                if (VersionUtils.isQ()) {
                    if (this.mPackageWrapper != null) {
                        return this.mPackageWrapper.getPackageName();
                    }
                    return null;
                }
                if (VersionUtils.isP()) {
                    if (this.mPackage != null) {
                        return this.mPackage.packageName;
                    }
                    return null;
                }
                throw new UnSupportedApiVersionException();
            } catch (Throwable th) {
                Log.e(PackageParserNative.TAG, th.toString());
                return null;
            }
        }

        @RequiresApi(api = 29)
        public ApplicationInfo getApplicationInfo() {
            try {
                if (VersionUtils.isQ()) {
                    if (this.mPackageWrapper != null) {
                        return this.mPackageWrapper.getApplicationInfo();
                    }
                    return null;
                }
                throw new UnSupportedApiVersionException();
            } catch (Throwable th) {
                Log.e(PackageParserNative.TAG, th.toString());
                return null;
            }
        }
    }
}
