package com.coloros.systemui.statusbar.widget;

import android.content.Context;
import android.graphics.Rect;
import android.util.AttributeSet;
import com.android.keyguard.AlphaOptimizedLinearLayout;
import com.android.systemui.statusbar.phone.NotificationIconAreaController;
import com.coloros.common.util.LogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class ColorAlphaOptimizedLinearLayout extends AlphaOptimizedLinearLayout {
    static final String TAG = "ColorAlphaOptimizedLinearLayout";
    private float mDarkIntensity;
    private int mIconTint;
    private int mLayoutLeft;
    private NotificationIconAreaController mNotificationIconAreaController;
    private Rect mTintArea;

    public ColorAlphaOptimizedLinearLayout(Context context) {
        super(context);
        this.mTintArea = new Rect();
        this.mIconTint = -1;
        this.mLayoutLeft = -1;
    }

    public ColorAlphaOptimizedLinearLayout(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mTintArea = new Rect();
        this.mIconTint = -1;
        this.mLayoutLeft = -1;
    }

    public ColorAlphaOptimizedLinearLayout(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mTintArea = new Rect();
        this.mIconTint = -1;
        this.mLayoutLeft = -1;
    }

    public void setNotificationIconAreaController(NotificationIconAreaController notificationIconAreaController) {
        this.mNotificationIconAreaController = notificationIconAreaController;
    }

    public void onDarkChanged(Rect rect, float f, int i) {
        this.mIconTint = i;
        this.mDarkIntensity = f;
        this.mTintArea.set(rect);
    }

    @Override // android.widget.LinearLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        super.onLayout(z, i, i2, i3, i4);
        int[] locationOnScreen = getLocationOnScreen();
        if (this.mLayoutLeft != locationOnScreen[0]) {
            LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "onDarkChanged before onLayout");
            this.mLayoutLeft = locationOnScreen[0];
            NotificationIconAreaController notificationIconAreaController = this.mNotificationIconAreaController;
            if (notificationIconAreaController != null) {
                notificationIconAreaController.onDarkChanged(this.mTintArea, this.mDarkIntensity, this.mIconTint);
            }
        }
    }
}
