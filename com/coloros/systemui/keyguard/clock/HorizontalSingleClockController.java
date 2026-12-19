package com.coloros.systemui.keyguard.clock;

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
import java.util.TimeZone;

/* JADX INFO: loaded from: classes2.dex */
public class HorizontalSingleClockController implements ClockPlugin {
    private final SmallClockPosition mClockPosition;
    private final SysuiColorExtractor mColorExtractor;
    private HorizontalSingleClockView mHorizontalSingleClockView;
    private final LayoutInflater mLayoutInflater;
    private final Resources mResources;
    private TextView mTvExtraContent;

    @Override // com.android.systemui.plugins.ClockPlugin
    public String getName() {
        return "horizontalSingle";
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
        return "HorizontalSingle";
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

    public HorizontalSingleClockController(Resources resources, LayoutInflater layoutInflater, SysuiColorExtractor sysuiColorExtractor) {
        this.mResources = resources;
        this.mLayoutInflater = layoutInflater;
        this.mColorExtractor = sysuiColorExtractor;
        this.mClockPosition = new SmallClockPosition(resources);
    }

    private void createViews() {
        this.mHorizontalSingleClockView = (HorizontalSingleClockView) this.mLayoutInflater.inflate(R.layout.coloros_horizontal_single_clock, (ViewGroup) null);
        this.mTvExtraContent = (TextView) this.mHorizontalSingleClockView.findViewById(R.id.tv_extra_content);
    }

    @Override // com.android.systemui.plugins.ClockPlugin
    public void onDestroyView() {
        this.mHorizontalSingleClockView = null;
    }

    @Override // com.android.systemui.plugins.ClockPlugin
    public View getView() {
        if (this.mHorizontalSingleClockView == null) {
            createViews();
        }
        return this.mHorizontalSingleClockView;
    }

    @Override // com.android.systemui.plugins.ClockPlugin
    public int getPreferredY(int i) {
        return Math.max(this.mClockPosition.getPreferredY() + this.mResources.getDimensionPixelSize(R.dimen.horizontal_single_clock_margin_top), 0);
    }

    @Override // com.android.systemui.plugins.ClockPlugin
    public void setTextColor(int i) {
        HorizontalSingleClockView horizontalSingleClockView;
        if (KeyguardFeatureOption.isClockGlobalThemeEnable() || (horizontalSingleClockView = this.mHorizontalSingleClockView) == null) {
            return;
        }
        horizontalSingleClockView.setTextColor(i);
    }

    @Override // com.android.systemui.plugins.ClockPlugin
    public void onTimeTick() {
        HorizontalSingleClockView horizontalSingleClockView = this.mHorizontalSingleClockView;
        if (horizontalSingleClockView != null) {
            horizontalSingleClockView.refresh();
        }
    }

    @Override // com.android.systemui.plugins.ClockPlugin
    public void onTimeZoneChanged(TimeZone timeZone) {
        HorizontalSingleClockView horizontalSingleClockView = this.mHorizontalSingleClockView;
        if (horizontalSingleClockView != null) {
            horizontalSingleClockView.onTimeZoneChanged(timeZone);
        }
    }
}
