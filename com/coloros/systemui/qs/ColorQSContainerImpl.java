package com.coloros.systemui.qs;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Point;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import com.android.systemui.R;
import com.android.systemui.qs.QSPanel;
import com.android.systemui.qs.QuickStatusBarHeader;
import com.android.systemui.statusbar.policy.BrightnessMirrorController;
import com.color.support.util.ColorDarkModeUtil;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.ResourceUtil;
import com.coloros.common.util.Util;
import com.coloros.systemui.common.CommonConst;
import com.coloros.systemui.qs.customize.ColorQSCustomizer;

/* JADX INFO: loaded from: classes2.dex */
public class ColorQSContainerImpl extends FrameLayout {
    private static final String TAG = "QSContainerImpl";
    private QuickStatusBarHeader mHeader;
    private int mHeightOverride;
    private ColorQSBottomImpl mQSBottom;
    private ColorQSCustomizer mQSCustomizer;
    private View mQSDetail;
    private QSPanel mQSPanel;
    private boolean mQsDisabled;
    private float mQsExpansion;
    private final Point mSizePoint;

    @Override // android.view.View
    public boolean performClick() {
        return true;
    }

    public ColorQSContainerImpl(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mSizePoint = new Point();
        this.mHeightOverride = -1;
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mQSPanel = (QSPanel) findViewById(R.id.quick_settings_panel);
        this.mQSDetail = findViewById(R.id.qs_detail);
        this.mHeader = (QuickStatusBarHeader) findViewById(R.id.header);
        this.mQSCustomizer = (ColorQSCustomizer) findViewById(R.id.qs_customize);
        this.mQSBottom = (ColorQSBottomImpl) findViewById(R.id.qs_bottom);
        setImportantForAccessibility(2);
        updateResources();
        if (ColorOSFeatureOption.isScreenStickingSupport() && ColorDarkModeUtil.isNightMode(this.mContext)) {
            setBackgroundColor(getResources().getColor(R.color.status_bar_qs_compass_normal_color, null));
        }
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        updateResources();
        this.mSizePoint.set(0, 0);
    }

    @Override // android.widget.FrameLayout, android.view.View
    protected void onMeasure(int i, int i2) {
        ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) this.mQSPanel.getLayoutParams();
        int displayHeight = ((getDisplayHeight() - marginLayoutParams.topMargin) - marginLayoutParams.bottomMargin) - getPaddingBottom();
        if (!Util.isLandscape(this.mContext)) {
            displayHeight = (displayHeight - getResources().getDimensionPixelSize(ResourceUtil.android_dimen_navigation_bar_height)) - getResources().getDimensionPixelSize(R.dimen.notification_footer_height);
        }
        this.mQSPanel.measure(i, View.MeasureSpec.makeMeasureSpec(displayHeight, CommonConst.MATCH_OPPO_FREEZE_APP));
        super.onMeasure(View.MeasureSpec.makeMeasureSpec(this.mQSPanel.getMeasuredWidth(), CommonConst.MATCH_OPPO_FREEZE_APP), View.MeasureSpec.makeMeasureSpec(marginLayoutParams.topMargin + marginLayoutParams.bottomMargin + this.mQSPanel.getMeasuredHeight() + getPaddingBottom(), CommonConst.MATCH_OPPO_FREEZE_APP));
        this.mQSCustomizer.measure(i, View.MeasureSpec.makeMeasureSpec(getDisplayHeight(), CommonConst.MATCH_OPPO_FREEZE_APP));
    }

    @Override // android.widget.FrameLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        super.onLayout(z, i, i2, i3, i4);
        updateExpansion();
    }

    @Override // android.view.View
    public WindowInsets onApplyWindowInsets(WindowInsets windowInsets) {
        updateResources();
        return super.onApplyWindowInsets(windowInsets);
    }

    public void disable(int i, int i2, boolean z) {
        boolean z2 = (i2 & 1) != 0;
        if (z2 == this.mQsDisabled) {
            return;
        }
        this.mQsDisabled = z2;
        updateResources();
    }

    private void updateResources() {
        FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) this.mQSPanel.getLayoutParams();
        Resources resources = this.mContext.getResources();
        int dimensionPixelSize = resources.getDimensionPixelSize(R.dimen.qs_bottom_height);
        layoutParams.topMargin = resources.getDimensionPixelSize(R.dimen.qs_panel_offset_height);
        layoutParams.bottomMargin = dimensionPixelSize;
        this.mQSPanel.setLayoutParams(layoutParams);
        FrameLayout.LayoutParams layoutParams2 = (FrameLayout.LayoutParams) this.mQSBottom.getLayoutParams();
        if (this.mQsDisabled) {
            dimensionPixelSize = 0;
        }
        layoutParams2.height = dimensionPixelSize;
        this.mQSBottom.setLayoutParams(layoutParams2);
        this.mQSBottom.setPaddingRelative(0, 0, 0, resources.getDimensionPixelSize(R.dimen.qs_bottom_padding_bottom));
    }

    public void setHeightOverride(int i) {
        this.mHeightOverride = i;
        updateExpansion();
    }

    public void updateExpansion() {
        int iCalculateContainerHeight = calculateContainerHeight();
        setBottom(getTop() + iCalculateContainerHeight);
        this.mQSDetail.setBottom(getTop() + iCalculateContainerHeight);
        this.mQSBottom.setTranslationY(calculateQSBottomTranslationY());
    }

    protected int calculateContainerHeight() {
        int measuredHeight = this.mHeightOverride;
        if (measuredHeight == -1) {
            measuredHeight = getMeasuredHeight();
        }
        if (this.mQSCustomizer.isCustomizing() || this.mQSCustomizer.isClosing()) {
            return this.mQSCustomizer.getHeight();
        }
        return Math.round(this.mQsExpansion * ((measuredHeight - this.mHeader.getHeight()) - this.mQSBottom.getHeight())) + this.mHeader.getHeight() + this.mQSBottom.getHeight();
    }

    private int calculateQSBottomTranslationY() {
        int measuredHeight = this.mHeightOverride;
        if (measuredHeight == -1) {
            measuredHeight = getMeasuredHeight();
        }
        if (this.mQSCustomizer.isCustomizing() || this.mQSCustomizer.isClosing()) {
            return this.mQSPanel.getBottom();
        }
        return Math.round(this.mQsExpansion * ((measuredHeight - this.mHeader.getHeight()) - this.mQSBottom.getHeight())) + this.mHeader.getHeight();
    }

    public void setExpansion(float f) {
        this.mQsExpansion = f;
        updateExpansion();
    }

    private int getDisplayHeight() {
        if (this.mSizePoint.y == 0) {
            getDisplay().getRealSize(this.mSizePoint);
        }
        return this.mSizePoint.y;
    }

    public void setBrightnessMirror(BrightnessMirrorController brightnessMirrorController) {
        this.mQSBottom.setBrightnessMirror(brightnessMirrorController);
    }

    public void setListening(boolean z) {
        this.mQSBottom.setListening(z);
    }
}
