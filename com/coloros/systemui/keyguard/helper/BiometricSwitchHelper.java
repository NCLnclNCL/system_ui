package com.coloros.systemui.keyguard.helper;

import android.content.Context;
import android.database.ContentObserver;
import android.os.Handler;
import android.provider.Settings;
import android.util.SparseBooleanArray;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;

/* JADX INFO: loaded from: classes2.dex */
public class BiometricSwitchHelper {
    private static final String FINGERPRINT_UNLOCK_SWITCH = "coloros_fingerprint_unlock_switch";
    private static final int FINGERPRINT_UNLOCK_SWITCH_INVALID = -1;
    private static final int FINGERPRINT_UNLOCK_SWITCH_ON = 1;
    private static final String TAG = "BiometricSwitchHelper";
    private static BiometricSwitchHelper sInstance;
    private Context mContext;
    private Handler mHandler = new Handler();
    private SparseBooleanArray mFingerprintUnlockEnabled = new SparseBooleanArray();
    private ContentObserver mFingerprintSwitchObserver = new ContentObserver(this.mHandler) { // from class: com.coloros.systemui.keyguard.helper.BiometricSwitchHelper.1
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            super.onChange(z);
            BiometricSwitchHelper.this.handleFingerprintSwitchChange();
        }
    };

    public static BiometricSwitchHelper getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new BiometricSwitchHelper(context);
        }
        return sInstance;
    }

    private BiometricSwitchHelper(Context context) {
        this.mContext = context.getApplicationContext();
        watchForFingerprintSwitchState();
    }

    private void watchForFingerprintSwitchState() {
        MultiUserContentHelper.registerForUserSwitch(this.mContext, Settings.Secure.getUriFor(FINGERPRINT_UNLOCK_SWITCH), false, this.mFingerprintSwitchObserver, -2);
        handleFingerprintSwitchChange();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleFingerprintSwitchChange() {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mFingerprintUnlockEnabled.put(KeyguardUpdateMonitor.getCurrentUser(), isFingerprintSwitchOn(this.mContext));
        }
    }

    private boolean isFingerprintSwitchOn(Context context) {
        if (!KeyguardFeatureOption.isSupportFingerprintUnlock()) {
            return false;
        }
        int secureIntValue = MultiUserContentHelper.getSecureIntValue(this.mContext, FINGERPRINT_UNLOCK_SWITCH, -1);
        boolean z = secureIntValue == 1;
        LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "isFingerprintSwitchOn = " + z + " , state = " + secureIntValue);
        return z;
    }

    public boolean isFingerprintUnlockEnable() {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            return this.mFingerprintUnlockEnabled.get(KeyguardUpdateMonitor.getCurrentUser());
        }
        return true;
    }
}
