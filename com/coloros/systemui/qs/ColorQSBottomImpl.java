package com.coloros.systemui.qs;

import android.content.Context;
import android.content.res.Configuration;
import android.util.AttributeSet;
import android.view.View;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import androidx.annotation.Nullable;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.qs.PagedTileLayout;
import com.android.systemui.qs.QSPanel;
import com.android.systemui.qs.TouchAnimator;
import com.android.systemui.settings.ToggleSlider;
import com.android.systemui.settings.ToggleSliderView;
import com.android.systemui.statusbar.policy.BrightnessMirrorController;
import com.android.systemui.tuner.TunerService;
import com.coloros.systemui.qs.widget.ColorQSPageIndicator;

/* JADX INFO: loaded from: classes2.dex */
public class ColorQSBottomImpl extends FrameLayout implements IColorQSBottom, TunerService.Tunable, BrightnessMirrorController.BrightnessMirrorListener {
    private static final int ALPHA_0 = 0;
    private static final int ALPHA_1 = 1;
    private static final float ANIM_START_DELAY = 0.95f;
    public static final String QS_SHOW_BRIGHTNESS = "qs_show_brightness";
    private BrightnessMirrorController mBrightnessMirrorController;
    private View mBrightnessView;
    private ColorBrightnessController mColorBrightnessController;
    private View mDragHandle;
    private float mExpansionAmount;
    protected boolean mListening;
    private ColorQSPageIndicator mPageIndicator;
    private ColorQSPageIndicator.PageIndicatorCallback mPageIndicatorCallback;
    protected TouchAnimator mQSBottomAnimator;
    private QSPanel mQsPanel;
    private boolean mShowPageIndicator;

    public ColorQSBottomImpl(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mPageIndicatorCallback = new ColorQSPageIndicator.PageIndicatorCallback() { // from class: com.coloros.systemui.qs.ColorQSBottomImpl.1
            @Override // com.coloros.systemui.qs.widget.ColorQSPageIndicator.PageIndicatorCallback
            public void onShowPageIndicator(boolean z) {
                ColorQSBottomImpl.this.mShowPageIndicator = z;
                ColorQSBottomImpl.this.updateResources();
            }
        };
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mBrightnessView = findViewById(R.id.qs_brightness);
        this.mBrightnessView.setVisibility(0);
        this.mColorBrightnessController = new ColorBrightnessController(getContext(), (ToggleSlider) findViewById(R.id.brightness_slider), (CheckBox) findViewById(R.id.brightness_auto_icon));
        this.mDragHandle = findViewById(R.id.qs_drag_handle_view);
        this.mPageIndicator = (ColorQSPageIndicator) findViewById(R.id.bottom_page_indicator);
        updateResources();
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ((TunerService) Dependency.get(TunerService.class)).addTunable(this, "qs_show_brightness");
        BrightnessMirrorController brightnessMirrorController = this.mBrightnessMirrorController;
        if (brightnessMirrorController != null) {
            brightnessMirrorController.addCallback((BrightnessMirrorController.BrightnessMirrorListener) this);
        }
        this.mColorBrightnessController.registerCallbacks();
        ColorQSPageIndicator colorQSPageIndicator = this.mPageIndicator;
        if (colorQSPageIndicator != null) {
            colorQSPageIndicator.addCallback(this.mPageIndicatorCallback);
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        ((TunerService) Dependency.get(TunerService.class)).removeTunable(this);
        BrightnessMirrorController brightnessMirrorController = this.mBrightnessMirrorController;
        if (brightnessMirrorController != null) {
            brightnessMirrorController.removeCallback((BrightnessMirrorController.BrightnessMirrorListener) this);
        }
        this.mColorBrightnessController.unregisterCallbacks();
        ColorQSPageIndicator colorQSPageIndicator = this.mPageIndicator;
        if (colorQSPageIndicator != null) {
            colorQSPageIndicator.removeCallback(this.mPageIndicatorCallback);
        }
        super.onDetachedFromWindow();
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        updateBrightnessMirror();
        updateResources();
    }

    @Override // android.view.View
    public void onRtlPropertiesChanged(int i) {
        super.onRtlPropertiesChanged(i);
        updateResources();
    }

    public void updateResources() {
        FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) this.mDragHandle.getLayoutParams();
        layoutParams.topMargin = this.mContext.getResources().getDimensionPixelSize(R.dimen.qs_bottom_drag_handle_view_margin_top);
        this.mDragHandle.setLayoutParams(layoutParams);
        FrameLayout.LayoutParams layoutParams2 = (FrameLayout.LayoutParams) this.mPageIndicator.getLayoutParams();
        layoutParams2.topMargin = this.mContext.getResources().getDimensionPixelSize(R.dimen.qs_bottom_page_indicator_margin_top);
        this.mPageIndicator.setLayoutParams(layoutParams2);
        updateBottomAnimator();
        setExpansion(this.mExpansionAmount);
        if (SuperPowerSaveHelper.getInstance().isSuperPowerSaveModel()) {
            this.mDragHandle.setVisibility(4);
            this.mPageIndicator.setVisibility(4);
        } else {
            this.mDragHandle.setVisibility(0);
            this.mPageIndicator.setVisibility(0);
        }
    }

    private void updateBottomAnimator() {
        if (this.mShowPageIndicator) {
            this.mQSBottomAnimator = createQSBottomAnimator();
            return;
        }
        this.mQSBottomAnimator = null;
        this.mDragHandle.setAlpha(1.0f);
        this.mPageIndicator.setAlpha(0.0f);
    }

    @Nullable
    private TouchAnimator createQSBottomAnimator() {
        return new TouchAnimator.Builder().addFloat(this.mDragHandle, "alpha", 1.0f, 0.0f).addFloat(this.mPageIndicator, "alpha", 0.0f, 1.0f).setStartDelay(ANIM_START_DELAY).build();
    }

    @Override // com.android.systemui.statusbar.policy.BrightnessMirrorController.BrightnessMirrorListener
    public void onBrightnessMirrorReinflated(View view) {
        updateBrightnessMirror();
    }

    @Override // com.android.systemui.tuner.TunerService.Tunable
    public void onTuningChanged(String str, String str2) {
        if ("qs_show_brightness".equals(str)) {
            updateViewVisibilityForTuningValue(this.mBrightnessView, str2);
        }
    }

    private void updateViewVisibilityForTuningValue(View view, String str) {
        view.setVisibility((str == null || Integer.parseInt(str) != 0) ? 0 : 8);
    }

    public void updateBrightnessMirror() {
        if (this.mBrightnessMirrorController != null) {
            ToggleSliderView toggleSliderView = (ToggleSliderView) findViewById(R.id.brightness_slider);
            toggleSliderView.setMirror((ToggleSliderView) this.mBrightnessMirrorController.getMirror().findViewById(R.id.brightness_slider));
            toggleSliderView.setMirrorController(this.mBrightnessMirrorController);
        }
    }

    public void setBrightnessMirror(BrightnessMirrorController brightnessMirrorController) {
        BrightnessMirrorController brightnessMirrorController2 = this.mBrightnessMirrorController;
        if (brightnessMirrorController2 != null) {
            brightnessMirrorController2.removeCallback((BrightnessMirrorController.BrightnessMirrorListener) this);
        }
        this.mBrightnessMirrorController = brightnessMirrorController;
        BrightnessMirrorController brightnessMirrorController3 = this.mBrightnessMirrorController;
        if (brightnessMirrorController3 != null) {
            brightnessMirrorController3.addCallback((BrightnessMirrorController.BrightnessMirrorListener) this);
        }
        updateBrightnessMirror();
    }

    @Override // com.coloros.systemui.qs.IColorQSBottom
    public void setListening(boolean z) {
        if (this.mListening == z) {
            return;
        }
        this.mListening = z;
        if (this.mListening) {
            refreshBrightness();
        }
    }

    @Override // com.coloros.systemui.qs.IColorQSBottom
    public void setKeyguardShowing(boolean z) {
        setExpansion(this.mExpansionAmount);
    }

    public void refreshBrightness() {
        this.mColorBrightnessController.checkRestrictionAndSetEnabled();
    }

    @Override // com.coloros.systemui.qs.IColorQSBottom
    public void setQSPanel(QSPanel qSPanel) {
        this.mQsPanel = qSPanel;
        QSPanel qSPanel2 = this.mQsPanel;
        if (qSPanel2 != null) {
            QSPanel.QSTileLayout tileLayout = qSPanel2.getTileLayout();
            if (tileLayout instanceof PagedTileLayout) {
                this.mPageIndicator.setVisibility(8);
                ((PagedTileLayout) tileLayout).setColorPageIndicator(this.mPageIndicator);
            }
        }
    }

    @Override // com.coloros.systemui.qs.IColorQSBottom
    public void setExpansion(float f) {
        this.mExpansionAmount = f;
        TouchAnimator touchAnimator = this.mQSBottomAnimator;
        if (touchAnimator != null) {
            touchAnimator.setPosition(f);
        }
    }
}
