package com.coloros.systemui.keyguard.helper;

import android.app.ActivityManager;
import android.content.Context;
import android.text.TextUtils;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class FingerprintStateHelper {
    private static final String OPPO_CAMERA_PACKAGE_NAME = "com.oppo.camera";
    private static volatile FingerprintStateHelper sInstance;
    private Context mContext;
    private boolean mLockLater;
    private boolean mShouldCameraFpShutter;
    private boolean mShouldRealseFingerprint;
    private String mTopPkgName;
    private final String TAG = FingerprintStateHelper.class.getSimpleName();
    private final String OPPO_WALLET_PACKAGE_NAME = "com.finshell.wallet";

    public static FingerprintStateHelper getInstance(Context context) {
        if (sInstance == null) {
            synchronized (FingerprintStateHelper.class) {
                if (sInstance == null) {
                    sInstance = new FingerprintStateHelper(context);
                }
            }
        }
        return sInstance;
    }

    private FingerprintStateHelper(Context context) {
        this.mContext = context;
    }

    public boolean isAppForground(String str) {
        return TextUtils.equals(str, this.mTopPkgName);
    }

    public void setKeyguardOccluded(boolean z) {
        KgdLogUtil.normal(this.TAG, "setKeyguardOccluded  Occluded=" + z);
        ActivityManager.RunningTaskInfo topPackageTaskInfo = KeyguardUtils.getTopPackageTaskInfo(this.mContext);
        String packageName = null;
        this.mTopPkgName = null;
        if (topPackageTaskInfo != null) {
            packageName = topPackageTaskInfo.topActivity.getPackageName();
            this.mTopPkgName = packageName;
        }
        if (z && KeyguardFeatureOption.isSupportCameraFpShutter() && TextUtils.equals(OPPO_CAMERA_PACKAGE_NAME, packageName)) {
            this.mShouldRealseFingerprint = true;
        } else if (z && KeyguardFeatureOption.isSupportSideFingerprint() && TextUtils.equals("com.finshell.wallet", packageName)) {
            this.mShouldRealseFingerprint = true;
        } else {
            this.mShouldRealseFingerprint = false;
        }
    }

    public boolean shouldRealseFingerprintForOtherApp() {
        if ((!KeyguardFeatureOption.isSupportCameraFpShutter() && !KeyguardFeatureOption.isSupportSideFingerprint()) || !this.mShouldRealseFingerprint) {
            return false;
        }
        KgdLogUtil.normal(this.TAG, "shouleRealseFingerprintForOtherApp.");
        return true;
    }

    public void setLockLater(boolean z) {
        this.mLockLater = z;
    }

    public boolean isLockLater() {
        return this.mLockLater;
    }
}
