package com.coloros.systemui.keyguard.view;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Rect;
import android.util.AttributeSet;
import androidx.core.view.ViewCompat;
import com.android.systemui.R;
import com.android.systemui.statusbar.KeyguardAffordanceView;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.wallpaper.WallpaperColorManager;
import com.coloros.systemui.keyguard.wallpaper.WallpaperColorManagerCallback;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardCameraView extends KeyguardAffordanceView {
    private static final String TAG = "KeyguardCameraView";
    private WallpaperColorManagerCallback mCallback;
    private boolean mIsRtl;

    public KeyguardCameraView(Context context) {
        this(context, null);
    }

    public KeyguardCameraView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public KeyguardCameraView(Context context, AttributeSet attributeSet, int i) {
        this(context, attributeSet, i, 0);
    }

    public KeyguardCameraView(Context context, AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i, i2);
        this.mCallback = new WallpaperColorManagerCallback() { // from class: com.coloros.systemui.keyguard.view.KeyguardCameraView.1
            @Override // com.coloros.systemui.keyguard.wallpaper.WallpaperColorManagerCallback
            public void onColorChanged(boolean z, int i3) {
                KgdLogUtil.normal(KeyguardCameraView.TAG, "onColorChanged isLight = " + z);
                if (z) {
                    KeyguardCameraView.this.mNormalColor = ViewCompat.MEASURED_STATE_MASK;
                    KeyguardCameraView.this.mDarkIconColor = -1;
                } else {
                    KeyguardCameraView.this.mNormalColor = -1;
                    KeyguardCameraView.this.mDarkIconColor = ViewCompat.MEASURED_STATE_MASK;
                }
                KeyguardCameraView keyguardCameraView = KeyguardCameraView.this;
                keyguardCameraView.mCircleColor = keyguardCameraView.mNormalColor;
                KeyguardCameraView.this.updateIconColor();
                KeyguardCameraView.this.invalidate();
            }

            @Override // com.coloros.systemui.keyguard.wallpaper.WallpaperColorManagerCallback
            public Rect getRect() {
                int i3;
                Resources resources = KeyguardCameraView.this.mContext.getResources();
                int realScreenWidth = KeyguardUtils.getKeyguardUtils(KeyguardCameraView.this.mContext).getRealScreenWidth();
                int realScreenHeight = KeyguardUtils.getKeyguardUtils(KeyguardCameraView.this.mContext).getRealScreenHeight();
                int dimensionPixelSize = resources.getDimensionPixelSize(R.dimen.keyguard_affordance_width);
                int dimensionPixelSize2 = resources.getDimensionPixelSize(R.dimen.keyguard_affordance_height);
                int dimensionPixelSize3 = resources.getDimensionPixelSize(R.dimen.keyguard_affordance_padding_start);
                int dimensionPixelSize4 = resources.getDimensionPixelSize(R.dimen.keyguard_affordance_padding_end);
                int dimensionPixelSize5 = resources.getDimensionPixelSize(R.dimen.keyguard_affordance_padding_top);
                int dimensionPixelSize6 = realScreenHeight - resources.getDimensionPixelSize(R.dimen.keyguard_affordance_padding_bottom);
                int i4 = (realScreenHeight - dimensionPixelSize2) + dimensionPixelSize5;
                if (KeyguardCameraView.this.mIsRtl) {
                    i3 = dimensionPixelSize - dimensionPixelSize3;
                } else {
                    i3 = realScreenWidth - dimensionPixelSize4;
                    dimensionPixelSize4 = (realScreenWidth - dimensionPixelSize) + dimensionPixelSize3;
                }
                Rect rect = new Rect(dimensionPixelSize4, i4, i3, dimensionPixelSize6);
                KgdLogUtil.normal(KeyguardCameraView.TAG, "rect = " + rect);
                return rect;
            }
        };
        this.mIsRtl = this.mContext.getApplicationContext().getResources().getConfiguration().getLayoutDirection() == 1;
    }

    @Override // com.android.systemui.statusbar.KeyguardAffordanceView, android.widget.ImageView, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        WallpaperColorManager.getInstance().registerCallback(this.mCallback);
    }

    @Override // com.android.systemui.statusbar.KeyguardAffordanceView, android.widget.ImageView, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        WallpaperColorManager.getInstance().removeCallback(this.mCallback);
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        boolean z = configuration.getLayoutDirection() == 1;
        if (this.mIsRtl != z) {
            this.mIsRtl = z;
            WallpaperColorManager.getInstance().removeCallback(this.mCallback);
            WallpaperColorManager.getInstance().registerCallback(this.mCallback);
        }
    }
}
