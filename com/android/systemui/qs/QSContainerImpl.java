package com.android.systemui.qs;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Point;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import com.android.systemui.R;
import com.android.systemui.qs.customize.QSCustomizer;
import com.coloros.common.util.ResourceUtil;
import com.coloros.systemui.common.CommonConst;

/* JADX INFO: loaded from: classes2.dex */
public class QSContainerImpl extends FrameLayout {
    private View mBackground;
    private View mBackgroundGradient;
    private QuickStatusBarHeader mHeader;
    private int mHeightOverride;
    private QSCustomizer mQSCustomizer;
    private View mQSDetail;
    private View mQSFooter;
    private QSPanel mQSPanel;
    private boolean mQsDisabled;
    private float mQsExpansion;
    private int mSideMargins;
    private final Point mSizePoint;
    private View mStatusBarBackground;

    @Override // android.view.View
    public boolean performClick() {
        return true;
    }

    public QSContainerImpl(Context context, AttributeSet attributeSet) {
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
        this.mQSCustomizer = (QSCustomizer) findViewById(R.id.qs_customize);
        this.mQSFooter = findViewById(R.id.qs_footer);
        this.mBackground = findViewById(R.id.quick_settings_background);
        this.mStatusBarBackground = findViewById(R.id.quick_settings_status_bar_background);
        this.mBackgroundGradient = findViewById(R.id.quick_settings_gradient_view);
        this.mSideMargins = getResources().getDimensionPixelSize(R.dimen.notification_side_paddings);
        setImportantForAccessibility(2);
        setMargins();
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        setBackgroundGradientVisibility(configuration);
        updateResources();
        this.mSizePoint.set(0, 0);
    }

    @Override // android.widget.FrameLayout, android.view.View
    protected void onMeasure(int i, int i2) {
        Configuration configuration = getResources().getConfiguration();
        boolean z = configuration.smallestScreenWidthDp >= 600 || configuration.orientation != 2;
        ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) this.mQSPanel.getLayoutParams();
        int displayHeight = ((getDisplayHeight() - marginLayoutParams.topMargin) - marginLayoutParams.bottomMargin) - getPaddingBottom();
        if (z) {
            displayHeight -= getResources().getDimensionPixelSize(ResourceUtil.android_dimen_navigation_bar_height);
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

    public void disable(int i, int i2, boolean z) {
        boolean z2 = (i2 & 1) != 0;
        if (z2 == this.mQsDisabled) {
            return;
        }
        this.mQsDisabled = z2;
        setBackgroundGradientVisibility(getResources().getConfiguration());
        this.mBackground.setVisibility(this.mQsDisabled ? 8 : 0);
    }

    private void updateResources() {
        FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) this.mQSPanel.getLayoutParams();
        layoutParams.topMargin = this.mContext.getResources().getDimensionPixelSize(ResourceUtil.android_dimen_quick_qs_offset_height);
        this.mQSPanel.setLayoutParams(layoutParams);
    }

    public void setHeightOverride(int i) {
        this.mHeightOverride = i;
        updateExpansion();
    }

    public void updateExpansion() {
        int iCalculateContainerHeight = calculateContainerHeight();
        setBottom(getTop() + iCalculateContainerHeight);
        this.mQSDetail.setBottom(getTop() + iCalculateContainerHeight);
        View view = this.mQSFooter;
        view.setTranslationY(iCalculateContainerHeight - view.getHeight());
        this.mBackground.setTop(this.mQSPanel.getTop());
        this.mBackground.setBottom(iCalculateContainerHeight);
    }

    protected int calculateContainerHeight() {
        int measuredHeight = this.mHeightOverride;
        if (measuredHeight == -1) {
            measuredHeight = getMeasuredHeight();
        }
        if (this.mQSCustomizer.isCustomizing()) {
            return this.mQSCustomizer.getHeight();
        }
        return this.mHeader.getHeight() + Math.round(this.mQsExpansion * (measuredHeight - this.mHeader.getHeight()));
    }

    private void setBackgroundGradientVisibility(Configuration configuration) {
        if (configuration.orientation == 2) {
            this.mBackgroundGradient.setVisibility(4);
            this.mStatusBarBackground.setVisibility(4);
        } else {
            this.mBackgroundGradient.setVisibility(this.mQsDisabled ? 4 : 0);
            this.mStatusBarBackground.setVisibility(0);
        }
    }

    public void setExpansion(float f) {
        this.mQsExpansion = f;
        updateExpansion();
    }

    private void setMargins() {
        setMargins(this.mQSDetail);
        setMargins(this.mBackground);
        setMargins(this.mQSFooter);
        this.mQSPanel.setMargins(this.mSideMargins);
        this.mHeader.setMargins(this.mSideMargins);
    }

    private void setMargins(View view) {
        FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) view.getLayoutParams();
        int i = this.mSideMargins;
        layoutParams.rightMargin = i;
        layoutParams.leftMargin = i;
    }

    private int getDisplayHeight() {
        if (this.mSizePoint.y == 0) {
            getDisplay().getRealSize(this.mSizePoint);
        }
        return this.mSizePoint.y;
    }
}
