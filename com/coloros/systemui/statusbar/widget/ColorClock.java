package com.coloros.systemui.statusbar.widget;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Rect;
import android.util.AttributeSet;
import androidx.annotation.NonNull;
import com.android.systemui.R;
import com.color.support.util.ColorDarkModeUtil;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.systemui.aod.aodclock.util.CommonUtils;
import com.coloros.systemui.common.helper.ColorConfigurationHelper;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.common.util.StatusBarUtils;
import com.coloros.systemui.qs.helper.ColorQSFontHelper;

/* JADX INFO: loaded from: classes2.dex */
public class ColorClock extends OppoClock {
    private boolean mIsQSClock;

    public ColorClock(Context context) {
        this(context, null);
    }

    public ColorClock(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public ColorClock(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        TypedArray typedArrayObtainStyledAttributes = context.getTheme().obtainStyledAttributes(attributeSet, R.styleable.ColorClock, i, 0);
        this.mIsQSClock = typedArrayObtainStyledAttributes.getBoolean(0, true);
        typedArrayObtainStyledAttributes.recycle();
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        if (this.mIsQSClock) {
            updateFontSize();
        }
    }

    @Override // com.coloros.systemui.statusbar.widget.OppoClock, com.android.systemui.plugins.DarkIconDispatcher.DarkReceiver
    public void onDarkChanged(Rect rect, float f, int i) {
        if (this.mIsQSClock) {
            setTextColor(getResources().getColor(R.color.status_bar_qs_expand_clock_color, this.mContext.getTheme()));
            if (!ColorOSFeatureOption.isScreenStickingSupport() || ColorDarkModeUtil.isNightMode(this.mContext)) {
                return;
            }
            setTextColor(StatusBarUtils.getDefaultColorWithAlpha(getResources().getColor(R.color.status_bar_qs_expand_clock_color, null)));
            return;
        }
        setTextColor(getResources().getColor(R.color.quick_settings_normal_text_color, this.mContext.getTheme()));
    }

    @Override // com.coloros.systemui.statusbar.widget.OppoClock, com.coloros.systemui.common.helper.ColorConfigurationHelper.OnConfigChangeListener
    public void onConfigChanged(@NonNull Configuration configuration, @NonNull ColorConfigurationHelper.ConfigChangeResult configChangeResult) {
        super.onConfigChanged(configuration, configChangeResult);
        if (this.mIsQSClock) {
            if (configChangeResult.getIsFlipFontChanged()) {
                setTypeface(CommonUtils.getClockNumFont(this.mContext));
            }
            float f = configuration.fontScale;
            if (getResources().getConfiguration().fontScale != f) {
                Resources resources = getResources();
                getResources();
                resources.updateConfiguration(configuration, Resources.getSystem().getDisplayMetrics());
            }
            ((ColorQSFontHelper) ColorOSSystemUiManager.getInstance().getComponent(ColorQSFontHelper.class)).setFontScale(f);
            updateFontSize();
        }
    }

    private void updateFontSize() {
        setTextSize(((ColorQSFontHelper) ColorOSSystemUiManager.getInstance().getComponent(ColorQSFontHelper.class)).getAdapterTextSizeSp(2));
    }
}
