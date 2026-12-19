package com.coloros.systemui.keyguard.biometric;

import android.content.Context;
import com.android.systemui.R;
import com.android.systemui.biometrics.DialogViewCallback;
import com.color.support.util.ColorTintUtil;
import com.coloros.common.util.ResourceUtil;
import com.coloros.systemui.keyguard.util.KeyguardUtils;

/* JADX INFO: loaded from: classes2.dex */
public class ColorFingerprintDialogView extends ColorBiometricDialogView {
    private static final String TAG = "ColorFingerprintDialogView";

    @Override // com.coloros.systemui.keyguard.biometric.ColorBiometricDialogView
    public int getDelayAfterAuthenticatedDurationMs() {
        return 0;
    }

    @Override // com.coloros.systemui.keyguard.biometric.ColorBiometricDialogView
    protected int getHintStringResourceId() {
        return R.string.fingerprint_dialog_touch_sensor;
    }

    @Override // com.coloros.systemui.keyguard.biometric.ColorBiometricDialogView
    protected int getIconDescriptionResourceId() {
        return R.string.accessibility_fingerprint_dialog_fingerprint_icon;
    }

    @Override // com.coloros.systemui.keyguard.biometric.ColorBiometricDialogView
    protected boolean shouldGrayAreaDismissDialog() {
        return true;
    }

    public ColorFingerprintDialogView(Context context, DialogViewCallback dialogViewCallback) {
        super(context, dialogViewCallback);
        if (isNightMode()) {
            this.mDialog.setBackground(getResources().getDrawable(R.drawable.color_biometric_dialog_black_bg));
            this.mTitleText.setTextColor(-1);
            this.mBiometricIcon.setImageDrawable(ColorTintUtil.tintDrawable(getResources().getDrawable(R.drawable.color_biometric_fingerprint_bg), -1));
            return;
        }
        this.mBiometricIcon.setImageDrawable(getResources().getDrawable(R.drawable.color_biometric_fingerprint_bg));
    }

    @Override // com.coloros.systemui.keyguard.biometric.ColorBiometricDialogView
    protected void handleResetMessage() {
        updateState(1);
    }

    @Override // com.coloros.systemui.keyguard.biometric.ColorBiometricDialogView
    public int getAuthenticatedAccessibilityResourceId() {
        return ResourceUtil.android_string_fingerprint_authenticated;
    }

    @Override // com.coloros.systemui.keyguard.biometric.ColorBiometricDialogView
    protected void updateIcon(int i, int i2) {
        if (i2 != 2 || KeyguardUtils.getKeyguardUtils(this.mContext).isClosedSuperFirewall() || this.mIsErrorReceived) {
            return;
        }
        this.mTitleText.setText(getResources().getString(R.string.color_biometric_fingerprint_try_again));
    }
}
