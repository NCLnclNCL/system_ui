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
public class SingleClockController implements ClockPlugin {
    private final SmallClockPosition mClockPosition;
    private final SysuiColorExtractor mColorExtractor;
    private Context mContext;
    private final LayoutInflater mLayoutInflater;
    private SingleClockView mLockClockContainer;
    private final Resources mResources;
    private TextView mTvExtraContent;

    @Override // com.android.systemui.plugins.ClockPlugin
    public View getBigClockView() {
        return null;
    }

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
    public void setColorPalette(boolean z, int[] iArr) {
    }

    @Override // com.android.systemui.plugins.ClockPlugin
    public void setExtraTextVisibility(int i) {
    }

    @Override // com.android.systemui.plugins.ClockPlugin
    public void setStyle(Paint.Style style) {
    }

    @Override // com.android.systemui.plugins.ClockPlugin
    public boolean shouldShowStatusArea() {
        return false;
    }

    public SingleClockController(Context context, LayoutInflater layoutInflater, SysuiColorExtractor sysuiColorExtractor) {
        this.mContext = KeyguardUtils.updateDisplayConfiguration(context);
        this.mResources = this.mContext.getResources();
        this.mLayoutInflater = layoutInflater.cloneInContext(this.mContext);
        this.mColorExtractor = sysuiColorExtractor;
        this.mClockPosition = new SmallClockPosition(this.mResources);
    }

    private void createViews() {
        this.mLockClockContainer = (SingleClockView) this.mLayoutInflater.inflate(R.layout.coloros_single_clock, (ViewGroup) null);
        this.mTvExtraContent = (TextView) this.mLockClockContainer.findViewById(R.id.tv_extra_content);
    }

    @Override // com.android.systemui.plugins.ClockPlugin
    public void onDestroyView() {
        this.mLockClockContainer = null;
        this.mTvExtraContent = null;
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
        return Math.max(this.mClockPosition.getPreferredY() + this.mResources.getDimensionPixelSize(R.dimen.single_clock_y_offset), 0);
    }

    @Override // com.android.systemui.plugins.ClockPlugin
    public void setTextColor(int i) {
        SingleClockView singleClockView;
        if (KeyguardFeatureOption.isClockGlobalThemeEnable() || (singleClockView = this.mLockClockContainer) == null) {
            return;
        }
        singleClockView.setTextColor(i);
    }

    @Override // com.android.systemui.plugins.ClockPlugin
    public void onTimeTick() {
        SingleClockView singleClockView = this.mLockClockContainer;
        if (singleClockView != null) {
            singleClockView.refresh();
        }
    }

    @Override // com.android.systemui.plugins.ClockPlugin
    public void onTimeZoneChanged(TimeZone timeZone) {
        SingleClockView singleClockView = this.mLockClockContainer;
        if (singleClockView != null) {
            singleClockView.onTimeZoneChanged(timeZone);
        }
    }
}
