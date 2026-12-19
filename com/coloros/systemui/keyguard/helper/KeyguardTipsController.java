package com.coloros.systemui.keyguard.helper;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.systemui.R;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.view.KeyguardTipsView;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardTipsController {
    public static final int FINGERPRINT_KEYGUARD_TIPS_MOVING_TOO_FAST = 0;
    public static final int FINGERPRINT_KEYGUARD_TIPS_PARTIAL_SHIFT = 1;
    private static final int KEYGUARD_TIPS_HIDE_DELAY = 3000;
    public static final int KEYGUARD_TIPS_NONE = -1;
    private static final String TAG = "KeyguardTipsController";
    private static volatile KeyguardTipsController sInstance;
    private Context mContext;
    private KeyguardTipsView mTipsView;
    private Runnable mUpdate;
    private Runnable mHideTipsRun = new Runnable() { // from class: com.coloros.systemui.keyguard.helper.-$$Lambda$KeyguardTipsController$ri-zaruqOM-IyQBgRT5fuZyWENQ
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.lambda$new$0$KeyguardTipsController();
        }
    };
    private Handler mHandler = new Handler(Looper.getMainLooper());

    public /* synthetic */ void lambda$new$0$KeyguardTipsController() {
        setTipsMessage("");
    }

    public static KeyguardTipsController getInstance(Context context) {
        if (sInstance == null) {
            synchronized (KeyguardTipsController.class) {
                if (sInstance == null) {
                    sInstance = new KeyguardTipsController(context);
                }
            }
        }
        return sInstance;
    }

    private KeyguardTipsController(Context context) {
        this.mContext = context;
    }

    public void setTipsView(KeyguardTipsView keyguardTipsView) {
        this.mTipsView = keyguardTipsView;
    }

    public void displayKeyguardTips(int i) {
        if (i == -1) {
            setTipsMessage("");
        } else if (i == 0) {
            setTipsMessage(this.mContext.getString(R.string.keyguard_fingerprint_tips_moving_too_fast));
        } else {
            if (i != 1) {
                return;
            }
            setTipsMessage(this.mContext.getString(R.string.keyguard_fingerprint_tips_partial_shift));
        }
    }

    private void setTipsMessage(final String str) {
        KgdLogUtil.normal(TAG, "setTipsMessage msg=" + str);
        this.mHandler.removeCallbacks(this.mHideTipsRun);
        this.mHandler.removeCallbacks(this.mUpdate);
        if (Looper.myLooper() == Looper.getMainLooper()) {
            lambda$setTipsMessage$1$KeyguardTipsController(str);
        } else {
            this.mUpdate = new Runnable() { // from class: com.coloros.systemui.keyguard.helper.-$$Lambda$KeyguardTipsController$OHvUl8FcjSQHl2sDB5gYOtRkYp4
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$setTipsMessage$1$KeyguardTipsController(str);
                }
            };
            this.mHandler.post(this.mUpdate);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: update, reason: merged with bridge method [inline-methods] */
    public void lambda$setTipsMessage$1$KeyguardTipsController(String str) {
        if (this.mTipsView == null) {
            return;
        }
        KeyguardUpdateMonitor keyguardUpdateMonitor = KeyguardUpdateMonitor.getInstance(this.mContext);
        boolean z = (!keyguardUpdateMonitor.isBouncer() || keyguardUpdateMonitor.isShowFpWhenBouncer()) && !keyguardUpdateMonitor.isMagazineShown() && keyguardUpdateMonitor.isKeyguardShowing() && KeyguardFeatureOption.isSupportOnScreenFingerprint() && !keyguardUpdateMonitor.isBiometricAuthenticationSucceeded();
        if (!TextUtils.isEmpty(str) && z) {
            this.mTipsView.setText(str);
            this.mTipsView.setVisibility(0);
            this.mHandler.postDelayed(this.mHideTipsRun, 3000L);
            return;
        }
        this.mTipsView.setVisibility(8);
    }
}
