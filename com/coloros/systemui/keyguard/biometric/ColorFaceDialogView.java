package com.coloros.systemui.keyguard.biometric;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.AnimationDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import com.android.systemui.R;
import com.android.systemui.biometrics.DialogViewCallback;
import com.color.support.util.ColorTintUtil;
import com.coloros.common.util.ResourceUtil;
import com.coloros.systemui.keyguard.util.KeyguardUtils;

/* JADX INFO: loaded from: classes2.dex */
public class ColorFaceDialogView extends ColorBiometricDialogView {
    private static final int HIDE_DIALOG_DELAY = 0;
    private static final String KEY_DIALOG_ANIMATED_IN = "key_dialog_animated_in";
    private static final String KEY_DIALOG_SIZE = "key_dialog_size";
    private static final int SIZE_SMALL = 1;
    private static final String TAG = "ColorFaceDialogView";
    private boolean mDialogAnimatedIn;
    private float mIconOriginalY;
    private boolean mIsNightMode;
    private boolean mNeedSetListener;
    private int mSize;

    @Override // com.coloros.systemui.keyguard.biometric.ColorBiometricDialogView
    public int getDelayAfterAuthenticatedDurationMs() {
        return 0;
    }

    @Override // com.coloros.systemui.keyguard.biometric.ColorBiometricDialogView
    protected int getHintStringResourceId() {
        return R.string.face_dialog_looking_for_face;
    }

    @Override // com.coloros.systemui.keyguard.biometric.ColorBiometricDialogView
    protected int getIconDescriptionResourceId() {
        return R.string.accessibility_face_dialog_face_icon;
    }

    @Override // com.coloros.systemui.keyguard.biometric.ColorBiometricDialogView
    protected void handleResetMessage() {
    }

    public ColorFaceDialogView(Context context, DialogViewCallback dialogViewCallback) {
        super(context, dialogViewCallback);
        this.mIsNightMode = isNightMode();
        if (this.mIsNightMode) {
            this.mDialog.setBackground(getResources().getDrawable(R.drawable.color_biometric_dialog_black_bg));
            this.mTitleText.setTextColor(-1);
            this.mBiometricIcon.setBackground(ColorTintUtil.tintDrawable(getResources().getDrawable(R.drawable.faceunlock_detecting_anim_0), -1));
        } else {
            this.mBiometricIcon.setBackground(getResources().getDrawable(R.drawable.faceunlock_detecting_anim_0));
        }
        this.mBiometricIcon.setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.keyguard.biometric.-$$Lambda$ColorFaceDialogView$qKzj9irH5BtH36D150skqCbUFy4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$new$0$ColorFaceDialogView(view);
            }
        });
    }

    public /* synthetic */ void lambda$new$0$ColorFaceDialogView(View view) {
        if (this.mNeedSetListener) {
            handleResetMessage();
            updateState(1);
            this.mCallback.onTryAgainPressed();
            this.mNeedSetListener = false;
        }
    }

    @Override // com.coloros.systemui.keyguard.biometric.ColorBiometricDialogView
    public void onSaveState(Bundle bundle) {
        super.onSaveState(bundle);
        bundle.putInt(KEY_DIALOG_SIZE, this.mSize);
        bundle.putBoolean(KEY_DIALOG_ANIMATED_IN, this.mDialogAnimatedIn);
    }

    @Override // com.coloros.systemui.keyguard.biometric.ColorBiometricDialogView
    public void restoreState(Bundle bundle) {
        super.restoreState(bundle);
        this.mSize = bundle.getInt(KEY_DIALOG_SIZE);
        this.mDialogAnimatedIn = bundle.getBoolean(KEY_DIALOG_ANIMATED_IN);
    }

    @Override // android.widget.LinearLayout, android.view.ViewGroup, android.view.View
    public void onLayout(boolean z, int i, int i2, int i3, int i4) {
        super.onLayout(z, i, i2, i3, i4);
        if (this.mIconOriginalY == 0.0f) {
            this.mIconOriginalY = this.mBiometricIcon.getY();
        }
    }

    @Override // com.coloros.systemui.keyguard.biometric.ColorBiometricDialogView
    public void onErrorReceived(String str) {
        super.onErrorReceived(str);
    }

    @Override // com.coloros.systemui.keyguard.biometric.ColorBiometricDialogView
    public void onAuthenticationFailed(String str) {
        super.onAuthenticationFailed(str);
    }

    @Override // com.coloros.systemui.keyguard.biometric.ColorBiometricDialogView
    public int getAuthenticatedAccessibilityResourceId() {
        if (this.mRequireConfirmation) {
            return ResourceUtil.android_string_face_authenticated_confirmation_required;
        }
        return ResourceUtil.android_string_face_authenticated_no_confirmation_required;
    }

    @Override // com.coloros.systemui.keyguard.biometric.ColorBiometricDialogView
    protected void updateIcon(int i, int i2) {
        if (i2 == 1) {
            this.mBiometricIcon.setBackground(getResources().getDrawable(this.mIsNightMode ? R.drawable.color_biometric_face_white_pending : R.drawable.color_biometric_face_pending));
            AnimationDrawable animationDrawable = (AnimationDrawable) this.mBiometricIcon.getBackground();
            if (animationDrawable != null) {
                animationDrawable.start();
                return;
            }
            return;
        }
        if (i2 == 2) {
            this.mBiometricIcon.setBackground(getResources().getDrawable(this.mIsNightMode ? R.drawable.color_biometric_face_error_white : R.drawable.color_biometric_face_error));
            this.mNeedSetListener = true;
            if (KeyguardUtils.getKeyguardUtils(this.mContext).isClosedSuperFirewall() || this.mIsErrorReceived) {
                return;
            }
            this.mTitleText.setText(getResources().getString(R.string.color_biometric_face_try_again));
            return;
        }
        int i3 = R.drawable.color_biometric_face_scan_white_000;
        if (i2 == 4) {
            ImageView imageView = this.mBiometricIcon;
            Resources resources = getResources();
            if (!this.mIsNightMode) {
                i3 = R.drawable.color_biometric_face_scan_000;
            }
            imageView.setBackground(resources.getDrawable(i3));
            return;
        }
        if (i2 == 3) {
            ImageView imageView2 = this.mBiometricIcon;
            Resources resources2 = getResources();
            if (!this.mIsNightMode) {
                i3 = R.drawable.color_biometric_face_scan_000;
            }
            imageView2.setBackground(resources2.getDrawable(i3));
        }
    }

    @Override // com.coloros.systemui.keyguard.biometric.ColorBiometricDialogView
    public void onDialogAnimatedIn() {
        this.mDialogAnimatedIn = true;
    }

    @Override // com.coloros.systemui.keyguard.biometric.ColorBiometricDialogView
    protected boolean shouldGrayAreaDismissDialog() {
        return this.mSize != 1;
    }

    private float dpToPixels(float f) {
        return f * (this.mContext.getResources().getDisplayMetrics().densityDpi / 160.0f);
    }

    private float pixelsToDp(float f) {
        return f / (this.mContext.getResources().getDisplayMetrics().densityDpi / 160.0f);
    }
}
