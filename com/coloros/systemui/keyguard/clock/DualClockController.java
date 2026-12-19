package com.coloros.systemui.keyguard.clock;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.android.keyguard.clock.SmallClockPosition;
import com.android.systemui.R;
import com.android.systemui.colorextraction.SysuiColorExtractor;
import com.android.systemui.plugins.ClockPlugin;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import java.util.TimeZone;

/* JADX INFO: loaded from: classes2.dex */
public class DualClockController implements ClockPlugin {
    private TextView mClockExtraTextView;
    private final SmallClockPosition mClockPosition;
    private final SysuiColorExtractor mColorExtractor;
    private Context mContext;
    private final LayoutInflater mLayoutInflater;
    private DualClockView mLockClockContainer;
    private final Resources mResources;

    @Override // com.android.systemui.plugins.ClockPlugin
    public String getName() {
        return null;
    }

    @Override // com.android.systemui.plugins.ClockPlugin
    public Bitmap getPreview(int i, int i2) {
        return null;
    }

    @Override // com.android.systemui.plugins.ClockPlugin
    public Bitmap getThumbnail() {
        return null;
    }

    @Override // com.android.systemui.plugins.ClockPlugin
    public String getTitle() {
        return null;
    }

    @Override // com.android.systemui.plugins.ClockPlugin
    public void setStyle(Paint.Style style) {
    }

    @Override // com.android.systemui.plugins.ClockPlugin
    public boolean shouldShowStatusArea() {
        return false;
    }

    public DualClockController(Context context, LayoutInflater layoutInflater, SysuiColorExtractor sysuiColorExtractor) {
        this.mContext = KeyguardUtils.updateDisplayConfiguration(context);
        this.mResources = this.mContext.getResources();
        this.mLayoutInflater = layoutInflater.cloneInContext(this.mContext);
        this.mColorExtractor = sysuiColorExtractor;
        this.mClockPosition = new SmallClockPosition(this.mResources);
    }

    private void createViews() {
        this.mLockClockContainer = (DualClockView) this.mLayoutInflater.inflate(R.layout.coloros_dual_clock, (ViewGroup) null);
        this.mClockExtraTextView = (TextView) this.mLockClockContainer.findViewById(R.id.dual_clock_charging);
    }

    @Override // com.android.systemui.plugins.ClockPlugin
    public void onDestroyView() {
        this.mLockClockContainer = null;
        this.mClockExtraTextView = null;
    }

    @Override // com.android.systemui.plugins.ClockPlugin
    public View getView() {
        if (this.mLockClockContainer == null) {
            createViews();
        }
        return this.mLockClockContainer;
    }

    @Override // com.android.systemui.plugins.ClockPlugin
    public int getPreferredY(int i) {
        return Math.max(this.mClockPosition.getPreferredY() + this.mResources.getDimensionPixelSize(R.dimen.dual_clock_y_offset), 0);
    }

    @Override // com.android.systemui.plugins.ClockPlugin
    public void setTextColor(int i) {
        if (KeyguardFeatureOption.isClockGlobalThemeEnable()) {
            return;
        }
        DualClockView dualClockView = this.mLockClockContainer;
        if (dualClockView != null) {
            dualClockView.setTextColor(i);
        }
        TextView textView = this.mClockExtraTextView;
        if (textView != null) {
            textView.setTextColor(i);
        }
    }

    @Override // com.android.systemui.plugins.ClockPlugin
    public void onTimeTick() {
        DualClockView dualClockView = this.mLockClockContainer;
        if (dualClockView != null) {
            dualClockView.refresh();
        }
    }

    @Override // com.android.systemui.plugins.ClockPlugin
    public void onTimeZoneChanged(TimeZone timeZone) {
        DualClockView dualClockView = this.mLockClockContainer;
        if (dualClockView != null) {
            dualClockView.refresh();
        }
    }
}
