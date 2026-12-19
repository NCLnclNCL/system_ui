package com.coloros.systemui.keyguard.view;

import android.content.Context;
import android.content.res.Configuration;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.core.view.ViewCompat;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.keyguard.KeyguardUpdateMonitorCallback;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.statusbar.policy.ConfigurationController;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.helper.ScreenResolutionHelper;
import com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintControl;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.wallpaper.ShadowController;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardTipsView extends TextView implements ConfigurationController.ConfigurationListener {
    private static final float TEXT_AREA_MAX_WIDTH_SCALE = 0.8333333f;
    private KeyguardUpdateMonitorCallback mMonitorCallback;

    public KeyguardTipsView(Context context) {
        this(context, null);
    }

    public KeyguardTipsView(Context context, @Nullable AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public KeyguardTipsView(Context context, @Nullable AttributeSet attributeSet, int i) {
        this(context, attributeSet, i, 0);
    }

    public KeyguardTipsView(Context context, @Nullable AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i, i2);
        this.mMonitorCallback = new KeyguardUpdateMonitorCallback() { // from class: com.coloros.systemui.keyguard.view.KeyguardTipsView.1
            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onResolutionChanged() {
                KeyguardTipsView.this.updateViewPosition();
                KeyguardTipsView.this.updateTextSize();
            }
        };
    }

    @Override // android.widget.TextView, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        KeyguardUpdateMonitor.getInstance(this.mContext).lambda$registerCallback$4$KeyguardUpdateMonitor(this.mMonitorCallback);
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).addCallback(this);
        updateViewPosition();
        updateConfig();
        updateTextColor();
        updateTextSize();
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        KeyguardUpdateMonitor.getInstance(this.mContext).lambda$removeCallback$3$KeyguardUpdateMonitor(this.mMonitorCallback);
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).removeCallback(this);
    }

    @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
    public void onThemeChanged() {
        updateTextColor();
    }

    @Override // android.widget.TextView, android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        updateConfig();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateViewPosition() {
        int dimensionPixelSize;
        int iconLocation = OnScreenFingerprintControl.getInstanace(this.mContext).getIconLocation();
        int pressIconSize = OnScreenFingerprintControl.getInstanace(this.mContext).getPressIconSize();
        if (KeyguardFeatureOption.isSupportOnScreenFingerprint()) {
            dimensionPixelSize = iconLocation + (pressIconSize / 2) + KeyguardUtils.updateDisplayConfiguration(this.mContext).getResources().getDimensionPixelSize(R.dimen.keyguard_tips_margin_bottom);
        } else {
            dimensionPixelSize = 0;
        }
        FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) getLayoutParams();
        layoutParams.bottomMargin = dimensionPixelSize;
        setLayoutParams(layoutParams);
        setMaxWidth((int) (ScreenResolutionHelper.getInstance(this.mContext).getBaseDisplayWidth() * TEXT_AREA_MAX_WIDTH_SCALE));
    }

    private void updateConfig() {
        setTypeface(KeyguardUtils.getSansMediumFont());
    }

    private void updateTextColor() {
        setTextColor(this.mContext.getThemeResId() == 2131886831 ? ViewCompat.MEASURED_STATE_MASK : -1);
        ShadowController.setShadowLayer(this);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateTextSize() {
        setTextSize(0, KeyguardUtils.updateDisplayConfiguration(this.mContext).getResources().getDimensionPixelSize(R.dimen.keyguard_tips_default_textsize));
    }
}
