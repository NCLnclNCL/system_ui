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
public class HorizontalDualClockController implements ClockPlugin {
    private TextView mClockExtraTextView;
    private final SmallClockPosition mClockPosition;
    private final SysuiColorExtractor mColorExtractor;
    private HorizontalDualClockView mHorizontalDualClockView;
    private final LayoutInflater mLayoutInflater;
    private final Resources mResources;

    @Override // com.android.systemui.plugins.ClockPlugin
    public String getName() {
        return "horizontalDual";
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
        return "HorizontalDual";
    }

    @Override // com.android.systemui.plugins.ClockPlugin
    public void setStyle(Paint.Style style) {
    }

    @Override // com.android.systemui.plugins.ClockPlugin
    public boolean shouldShowStatusArea() {
        return false;
    }

    public HorizontalDualClockController(Resources resources, LayoutInflater layoutInflater, SysuiColorExtractor sysuiColorExtractor) {
        this.mResources = resources;
        this.mLayoutInflater = layoutInflater;
        this.mColorExtractor = sysuiColorExtractor;
        this.mClockPosition = new SmallClockPosition(resources);
    }

    private void createViews() {
        this.mHorizontalDualClockView = (HorizontalDualClockView) this.mLayoutInflater.inflate(R.layout.coloros_horizontal_dual_clock, (ViewGroup) null);
        this.mClockExtraTextView = (TextView) this.mHorizontalDualClockView.findViewById(R.id.tv_dual_extra_content);
    }

    @Override // com.android.systemui.plugins.ClockPlugin
    public void onDestroyView() {
        this.mHorizontalDualClockView = null;
        this.mClockExtraTextView = null;
    }

    @Override // com.android.systemui.plugins.ClockPlugin
    public View getView() {
        if (this.mHorizontalDualClockView == null) {
            createViews();
        }
        return this.mHorizontalDualClockView;
    }

    @Override // com.android.systemui.plugins.ClockPlugin
    public int getPreferredY(int i) {
        return Math.max(this.mClockPosition.getPreferredY() + this.mResources.getDimensionPixelSize(R.dimen.horizontal_dual_clock_margin_top), 0);
    }

    @Override // com.android.systemui.plugins.ClockPlugin
    public void setTextColor(int i) {
        if (KeyguardFeatureOption.isClockGlobalThemeEnable()) {
            return;
        }
        HorizontalDualClockView horizontalDualClockView = this.mHorizontalDualClockView;
        if (horizontalDualClockView != null) {
            horizontalDualClockView.setTextColor(i);
        }
        TextView textView = this.mClockExtraTextView;
        if (textView != null) {
            textView.setTextColor(i);
        }
    }

    @Override // com.android.systemui.plugins.ClockPlugin
    public void onTimeTick() {
        HorizontalDualClockView horizontalDualClockView = this.mHorizontalDualClockView;
        if (horizontalDualClockView != null) {
            horizontalDualClockView.refresh();
        }
    }

    @Override // com.android.systemui.plugins.ClockPlugin
    public void onTimeZoneChanged(TimeZone timeZone) {
        HorizontalDualClockView horizontalDualClockView = this.mHorizontalDualClockView;
        if (horizontalDualClockView != null) {
            horizontalDualClockView.refresh();
        }
    }
}
