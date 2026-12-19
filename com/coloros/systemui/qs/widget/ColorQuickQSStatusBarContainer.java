package com.coloros.systemui.qs.widget;

import android.app.ActivityManager;
import android.content.Context;
import android.provider.Settings;
import android.util.AttributeSet;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;
import com.android.systemui.R;
import com.color.compat.provider.ColorSettings;
import com.coloros.systemui.common.statusbar.feature.StatusBarFeatureOption;
import com.coloros.systemui.statusbar.observer.CircleBatteryShowObserver;

/* JADX INFO: loaded from: classes2.dex */
public class ColorQuickQSStatusBarContainer extends ConstraintLayout {
    private boolean mClockIsLocateCenter;

    public ColorQuickQSStatusBarContainer(Context context) {
        super(context);
    }

    public ColorQuickQSStatusBarContainer(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
    }

    public ColorQuickQSStatusBarContainer(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mClockIsLocateCenter = StatusBarFeatureOption.isCircleBatteryView() && (Settings.System.getIntForUser(this.mContext.getContentResolver(), CircleBatteryShowObserver.KEY_DISPLAY_RING_POWER, 0, ActivityManager.getCurrentUser()) == 1) && (Settings.System.getIntForUser(this.mContext.getContentResolver(), ColorSettings.System.DISPLAY_POWER_PERCENT, 0, ActivityManager.getCurrentUser()) == 1);
        updateClockLocationInternal(this.mClockIsLocateCenter);
    }

    public void updateClockLocation(boolean z) {
        if (this.mClockIsLocateCenter == z) {
            return;
        }
        this.mClockIsLocateCenter = z;
        updateClockLocationInternal(z);
    }

    private void updateClockLocationInternal(boolean z) {
        if (z) {
            ConstraintSet constraintSet = new ConstraintSet();
            constraintSet.clone(this);
            constraintSet.connect(R.id.clock, 7, 0, 7);
            constraintSet.applyTo(this);
            return;
        }
        ConstraintSet constraintSet2 = new ConstraintSet();
        constraintSet2.clone(this);
        constraintSet2.connect(R.id.clock, 7, 8, 7);
        constraintSet2.applyTo(this);
    }
}
