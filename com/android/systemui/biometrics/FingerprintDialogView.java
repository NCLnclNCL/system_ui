package com.android.systemui.biometrics;

import android.content.Context;
import android.graphics.drawable.AnimatedVectorDrawable;
import android.graphics.drawable.Drawable;
import android.util.Log;
import com.android.systemui.R;
import com.coloros.common.util.ResourceUtil;

/* JADX INFO: loaded from: classes2.dex */
public class FingerprintDialogView extends BiometricDialogView {
    private static final String TAG = "FingerprintDialogView";

    @Override // com.android.systemui.biometrics.BiometricDialogView
    protected int getDelayAfterAuthenticatedDurationMs() {
        return 0;
    }

    @Override // com.android.systemui.biometrics.BiometricDialogView
    protected int getHintStringResourceId() {
        return R.string.fingerprint_dialog_touch_sensor;
    }

    @Override // com.android.systemui.biometrics.BiometricDialogView
    protected int getIconDescriptionResourceId() {
        return R.string.accessibility_fingerprint_dialog_fingerprint_icon;
    }

    protected boolean shouldAnimateForTransition(int i, int i2) {
        if (i2 == 2) {
            return true;
        }
        if (i == 2 && i2 == 1) {
            return true;
        }
        if (i == 1 && i2 == 4) {
            return false;
        }
        if ((i != 2 || i2 != 4) && i2 == 1) {
        }
        return false;
    }

    @Override // com.android.systemui.biometrics.BiometricDialogView
    protected boolean shouldGrayAreaDismissDialog() {
        return true;
    }

    public FingerprintDialogView(Context context, DialogViewCallback dialogViewCallback) {
        super(context, dialogViewCallback);
    }

    @Override // com.android.systemui.biometrics.BiometricDialogView
    protected void handleResetMessage() {
        updateState(1);
        this.mErrorText.setText(getHintStringResourceId());
        this.mErrorText.setTextColor(this.mTextColor);
    }

    @Override // com.android.systemui.biometrics.BiometricDialogView
    protected int getAuthenticatedAccessibilityResourceId() {
        return ResourceUtil.android_string_fingerprint_authenticated;
    }

    @Override // com.android.systemui.biometrics.BiometricDialogView
    protected void updateIcon(int i, int i2) {
        Drawable animationForTransition = getAnimationForTransition(i, i2);
        if (animationForTransition == null) {
            Log.e(TAG, "Animation not found, " + i + " -> " + i2);
            return;
        }
        AnimatedVectorDrawable animatedVectorDrawable = animationForTransition instanceof AnimatedVectorDrawable ? (AnimatedVectorDrawable) animationForTransition : null;
        this.mBiometricIcon.setImageDrawable(animationForTransition);
        if (animatedVectorDrawable == null || !shouldAnimateForTransition(i, i2)) {
            return;
        }
        animatedVectorDrawable.forceAnimationOnUI();
        animatedVectorDrawable.start();
    }

    protected Drawable getAnimationForTransition(int i, int i2) {
        int i3 = R.drawable.fingerprint_dialog_fp_to_error;
        if (i2 != 2) {
            if (i == 2 && i2 == 1) {
                i3 = R.drawable.fingerprint_dialog_error_to_fp;
            } else if ((i != 1 || i2 != 4) && ((i != 2 || i2 != 4) && i2 != 1)) {
                return null;
            }
        }
        return this.mContext.getDrawable(i3);
    }
}
