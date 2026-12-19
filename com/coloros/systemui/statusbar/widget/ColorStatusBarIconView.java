package com.coloros.systemui.statusbar.widget;

import android.content.Context;
import android.graphics.Rect;
import android.service.notification.StatusBarNotification;
import android.util.AttributeSet;
import com.android.systemui.statusbar.StatusBarIconView;
import com.coloros.common.util.LogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class ColorStatusBarIconView extends StatusBarIconView {
    static final String TAG = "ColorStatusBarIconView";
    private float mDarkIntensity;
    private int mIconTint;
    private int mLayoutLeft;
    private final Rect mTintArea;

    public ColorStatusBarIconView(Context context, String str, StatusBarNotification statusBarNotification) {
        super(context, str, statusBarNotification);
        this.mTintArea = new Rect();
        this.mIconTint = -1;
        this.mLayoutLeft = -1;
    }

    public ColorStatusBarIconView(Context context, String str, StatusBarNotification statusBarNotification, boolean z) {
        super(context, str, statusBarNotification, z);
        this.mTintArea = new Rect();
        this.mIconTint = -1;
        this.mLayoutLeft = -1;
    }

    public ColorStatusBarIconView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mTintArea = new Rect();
        this.mIconTint = -1;
        this.mLayoutLeft = -1;
    }

    @Override // com.android.systemui.statusbar.StatusBarIconView, com.android.systemui.plugins.DarkIconDispatcher.DarkReceiver
    public void onDarkChanged(Rect rect, float f, int i) {
        this.mIconTint = i;
        this.mDarkIntensity = f;
        this.mTintArea.set(rect);
        super.onDarkChanged(rect, f, i);
    }

    @Override // com.android.systemui.statusbar.StatusBarIconView, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        super.onLayout(z, i, i2, i3, i4);
        int[] locationOnScreen = getLocationOnScreen();
        if (this.mLayoutLeft != locationOnScreen[0]) {
            LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "onDarkChanged before onLayout");
            this.mLayoutLeft = locationOnScreen[0];
            super.onDarkChanged(this.mTintArea, this.mDarkIntensity, this.mIconTint);
        }
    }
}
