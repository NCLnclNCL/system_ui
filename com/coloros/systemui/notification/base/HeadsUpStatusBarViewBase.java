package com.coloros.systemui.notification.base;

import android.content.Context;
import android.util.AttributeSet;
import com.android.keyguard.AlphaOptimizedLinearLayout;
import com.coloros.systemui.notification.NotificationCenterManager;

/* JADX INFO: loaded from: classes2.dex */
public class HeadsUpStatusBarViewBase extends AlphaOptimizedLinearLayout {
    protected boolean mIsConsiderCutOut;
    protected float mLastFontScale;
    protected float mLastVaildTranslationX;

    public HeadsUpStatusBarViewBase(Context context) {
        super(context);
        this.mIsConsiderCutOut = false;
        this.mLastVaildTranslationX = 0.0f;
        this.mLastFontScale = NotificationCenterManager.getInstance().getFontScale();
    }

    public HeadsUpStatusBarViewBase(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mIsConsiderCutOut = false;
        this.mLastVaildTranslationX = 0.0f;
        this.mLastFontScale = NotificationCenterManager.getInstance().getFontScale();
    }

    public HeadsUpStatusBarViewBase(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mIsConsiderCutOut = false;
        this.mLastVaildTranslationX = 0.0f;
        this.mLastFontScale = NotificationCenterManager.getInstance().getFontScale();
    }

    public HeadsUpStatusBarViewBase(Context context, AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i, i2);
        this.mIsConsiderCutOut = false;
        this.mLastVaildTranslationX = 0.0f;
        this.mLastFontScale = NotificationCenterManager.getInstance().getFontScale();
    }
}
