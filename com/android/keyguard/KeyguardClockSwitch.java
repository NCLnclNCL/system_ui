package com.android.keyguard;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.TimeInterpolator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Paint;
import android.os.Build;
import android.transition.Transition;
import android.transition.TransitionListenerAdapter;
import android.transition.TransitionManager;
import android.transition.TransitionSet;
import android.transition.TransitionValues;
import android.transition.Visibility;
import android.util.AttributeSet;
import android.util.Log;
import android.util.MathUtils;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;
import android.widget.TextClock;
import androidx.annotation.VisibleForTesting;
import com.android.internal.colorextraction.ColorExtractor;
import com.android.keyguard.clock.ClockManager;
import com.android.systemui.Interpolators;
import com.android.systemui.R;
import com.android.systemui.colorextraction.SysuiColorExtractor;
import com.android.systemui.plugins.ClockPlugin;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.util.InjectionInflationController;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.clock.ClockSwitchHelper;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.TimeZone;
import javax.inject.Inject;
import javax.inject.Named;

/* JADX INFO: loaded from: classes.dex */
public class KeyguardClockSwitch extends RelativeLayout {
    private static final boolean CUSTOM_CLOCKS_ENABLED = true;
    private static final String TAG = "KeyguardClockSwitch";
    private static final float TO_BOLD_TRANSITION_FRACTION = 0.7f;
    private ViewGroup mBigClockContainer;
    private final ClockVisibilityTransition mBoldClockTransition;
    private KeyguardUpdateMonitorCallback mCallback;
    private ClockManager.ClockChangedListener mClockChangedListener;
    private final ClockManager mClockManager;
    private ClockPlugin mClockPlugin;
    private final ClockVisibilityTransition mClockTransition;
    private TextClock mClockView;
    private TextClock mClockViewBold;
    private int[] mColorPalette;
    private final ColorExtractor.OnColorsChangedListener mColorsListener;
    private final String[] mCustomNumberLocales;
    private float mDarkAmount;
    private boolean mDarkModeEnable;
    private View mKeyguardStatusArea;
    private String mLastLocale;
    private boolean mShowingHeader;
    private FrameLayout mSmallClockFrame;
    private final StatusBarStateController.StateListener mStateListener;
    private int mStatusBarState;
    private final StatusBarStateController mStatusBarStateController;
    private boolean mSupportsDarkText;
    private final SysuiColorExtractor mSysuiColorExtractor;
    private final Transition mTransition;

    public /* synthetic */ void lambda$new$0$KeyguardClockSwitch(ColorExtractor colorExtractor, int i) {
        if ((i & 2) != 0) {
            updateColors();
        }
    }

    @Inject
    public KeyguardClockSwitch(@Named(InjectionInflationController.VIEW_CONTEXT) Context context, AttributeSet attributeSet, StatusBarStateController statusBarStateController, SysuiColorExtractor sysuiColorExtractor, ClockManager clockManager) {
        super(context, attributeSet);
        this.mCustomNumberLocales = new String[]{"my-MM", "my-ZG"};
        this.mStateListener = new StatusBarStateController.StateListener() { // from class: com.android.keyguard.KeyguardClockSwitch.1
            @Override // com.android.systemui.plugins.statusbar.StatusBarStateController.StateListener
            public void onStateChanged(int i) {
                KeyguardClockSwitch.this.mStatusBarState = i;
                KeyguardClockSwitch.this.updateBigClockVisibility();
            }
        };
        this.mClockChangedListener = new ClockManager.ClockChangedListener() { // from class: com.android.keyguard.-$$Lambda$KeyguardClockSwitch$H31kNGqlEfE-tZQZgrBtirdKZKc
            @Override // com.android.keyguard.clock.ClockManager.ClockChangedListener
            public final void onClockChanged(ClockPlugin clockPlugin) {
                this.f$0.setClockPlugin(clockPlugin);
            }
        };
        this.mColorsListener = new ColorExtractor.OnColorsChangedListener() { // from class: com.android.keyguard.-$$Lambda$KeyguardClockSwitch$1K4q2TFTethGttjK4WWfYw-lPoo
            public final void onColorsChanged(ColorExtractor colorExtractor, int i) {
                this.f$0.lambda$new$0$KeyguardClockSwitch(colorExtractor, i);
            }
        };
        this.mCallback = new KeyguardUpdateMonitorCallback() { // from class: com.android.keyguard.KeyguardClockSwitch.3
            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onUserSwitching(int i) {
                super.onUserSwitching(i);
                KgdLogUtil.normal(KeyguardClockSwitch.TAG, "onUserSwitching");
                ClockSwitchHelper.getInstance(KeyguardClockSwitch.this.mContext).refreshClockType(true);
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onColorOSThemeChanged() {
                super.onColorOSThemeChanged();
                KgdLogUtil.normal(KeyguardClockSwitch.TAG, "onColorOSThemeChanged");
                KeyguardClockSwitch.this.mClockManager.reload();
            }
        };
        this.mStatusBarStateController = statusBarStateController;
        this.mStatusBarState = this.mStatusBarStateController.getState();
        this.mSysuiColorExtractor = sysuiColorExtractor;
        this.mClockManager = clockManager;
        this.mClockTransition = new ClockVisibilityTransition().setCutoff(0.3f);
        this.mClockTransition.addTarget(R.id.default_clock_view);
        this.mBoldClockTransition = new ClockVisibilityTransition().setCutoff(0.7f);
        this.mBoldClockTransition.addTarget(R.id.default_clock_view_bold);
        this.mTransition = new TransitionSet().setOrdering(0).addTransition(this.mClockTransition).addTransition(this.mBoldClockTransition).setDuration(275L).setInterpolator((TimeInterpolator) Interpolators.LINEAR_OUT_SLOW_IN);
        this.mLastLocale = getResources().getConfiguration().getLocales().toLanguageTags();
        this.mDarkModeEnable = KeyguardUpdateMonitor.getInstance(this.mContext).getKeyguardUpdateMonitorExt().isNightMode();
    }

    public boolean hasCustomClock() {
        return this.mClockPlugin != null;
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mClockView = (TextClock) findViewById(R.id.default_clock_view);
        this.mClockView.setTextColor(KeyguardUtils.getWallpaperTextColor(this.mContext));
        this.mClockViewBold = (TextClock) findViewById(R.id.default_clock_view_bold);
        this.mSmallClockFrame = (FrameLayout) findViewById(R.id.clock_view);
        this.mKeyguardStatusArea = findViewById(R.id.keyguard_status_area);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.mClockManager.addOnClockChangedListener(this.mClockChangedListener);
        this.mStatusBarStateController.addCallback(this.mStateListener);
        this.mSysuiColorExtractor.addOnColorsChangedListener(this.mColorsListener);
        updateColors();
        if (KeyguardFeatureOption.isSupportOppoClockStyle()) {
            ClockSwitchHelper.getInstance(this.mContext).startObserver();
            KeyguardUpdateMonitor.getInstance(this.mContext).lambda$registerCallback$4$KeyguardUpdateMonitor(this.mCallback);
            ClockSwitchHelper.getInstance(this.mContext).refreshClockType(false);
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.mClockManager.removeOnClockChangedListener(this.mClockChangedListener);
        this.mStatusBarStateController.removeCallback(this.mStateListener);
        this.mSysuiColorExtractor.removeOnColorsChangedListener(this.mColorsListener);
        setClockPlugin(null);
        if (KeyguardFeatureOption.isSupportOppoClockStyle()) {
            ClockSwitchHelper.getInstance(this.mContext).stopObserver();
            KeyguardUpdateMonitor.getInstance(this.mContext).lambda$removeCallback$3$KeyguardUpdateMonitor(this.mCallback);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setClockPlugin(ClockPlugin clockPlugin) {
        ViewGroup viewGroup;
        ClockPlugin clockPlugin2 = this.mClockPlugin;
        if (clockPlugin2 != null) {
            View view = clockPlugin2.getView();
            if (view != null) {
                ViewParent parent = view.getParent();
                FrameLayout frameLayout = this.mSmallClockFrame;
                if (parent == frameLayout) {
                    frameLayout.removeView(view);
                }
            }
            ViewGroup viewGroup2 = this.mBigClockContainer;
            if (viewGroup2 != null) {
                viewGroup2.removeAllViews();
                updateBigClockVisibility();
            }
            this.mClockPlugin.onDestroyView();
            this.mClockPlugin = null;
        }
        if (clockPlugin == null) {
            if (KeyguardFeatureOption.isSupportOppoClockStyle()) {
                ClockSwitchHelper.getInstance(this.mContext).refreshClockType(false);
                return;
            }
            this.mClockView.setVisibility(0);
            this.mClockViewBold.setVisibility(4);
            this.mKeyguardStatusArea.setVisibility(0);
            return;
        }
        View view2 = clockPlugin.getView();
        if (view2 != null) {
            this.mSmallClockFrame.addView(view2, -1, new ViewGroup.LayoutParams(-1, -2));
            this.mClockView.setVisibility(8);
            this.mClockViewBold.setVisibility(8);
        }
        View bigClockView = clockPlugin.getBigClockView();
        if (bigClockView != null && (viewGroup = this.mBigClockContainer) != null) {
            viewGroup.addView(bigClockView);
            updateBigClockVisibility();
        }
        if (!clockPlugin.shouldShowStatusArea()) {
            this.mKeyguardStatusArea.setVisibility(8);
        }
        this.mClockPlugin = clockPlugin;
        this.mClockPlugin.setStyle(getPaint().getStyle());
        this.mClockPlugin.setTextColor(getCurrentTextColor());
        this.mClockPlugin.setDarkAmount(this.mDarkAmount);
        int[] iArr = this.mColorPalette;
        if (iArr != null) {
            this.mClockPlugin.setColorPalette(this.mSupportsDarkText, iArr);
        }
    }

    public void setBigClockContainer(ViewGroup viewGroup) {
        View bigClockView;
        ClockPlugin clockPlugin = this.mClockPlugin;
        if (clockPlugin != null && viewGroup != null && (bigClockView = clockPlugin.getBigClockView()) != null) {
            viewGroup.addView(bigClockView);
        }
        this.mBigClockContainer = viewGroup;
        updateBigClockVisibility();
    }

    public void setStyle(Paint.Style style) {
        this.mClockView.getPaint().setStyle(style);
        this.mClockViewBold.getPaint().setStyle(style);
        ClockPlugin clockPlugin = this.mClockPlugin;
        if (clockPlugin != null) {
            clockPlugin.setStyle(style);
        }
    }

    public void setTextColor(int i) {
        this.mClockView.setTextColor(i);
        this.mClockViewBold.setTextColor(i);
        ClockPlugin clockPlugin = this.mClockPlugin;
        if (clockPlugin != null) {
            clockPlugin.setTextColor(i);
        }
    }

    public void setShowCurrentUserTime(boolean z) {
        this.mClockView.setShowCurrentUserTime(z);
        this.mClockViewBold.setShowCurrentUserTime(z);
    }

    public void setTextSize(int i, float f) {
        this.mClockView.setTextSize(i, f);
    }

    public void setFormat12Hour(CharSequence charSequence) {
        this.mClockView.setFormat12Hour(charSequence);
        this.mClockViewBold.setFormat12Hour(charSequence);
    }

    public void setFormat24Hour(CharSequence charSequence) {
        this.mClockView.setFormat24Hour(charSequence);
        this.mClockViewBold.setFormat24Hour(charSequence);
    }

    public void setDarkAmount(float f) {
        this.mDarkAmount = f;
        ClockPlugin clockPlugin = this.mClockPlugin;
        if (clockPlugin != null) {
            clockPlugin.setDarkAmount(f);
        }
    }

    public Paint getPaint() {
        return this.mClockView.getPaint();
    }

    public int getCurrentTextColor() {
        return this.mClockView.getCurrentTextColor();
    }

    public float getTextSize() {
        return this.mClockView.getTextSize();
    }

    int getPreferredY(int i) {
        ClockPlugin clockPlugin = this.mClockPlugin;
        if (clockPlugin != null) {
            return clockPlugin.getPreferredY(i);
        }
        return i / 2;
    }

    public void refresh() {
        this.mClockView.refresh();
        this.mClockViewBold.refresh();
        ClockPlugin clockPlugin = this.mClockPlugin;
        if (clockPlugin != null) {
            clockPlugin.onTimeTick();
        }
        if (Build.IS_DEBUGGABLE) {
            Log.d(TAG, "Updating clock: " + ((Object) this.mClockView.getText()));
        }
    }

    public void onTimeZoneChanged(TimeZone timeZone) {
        ClockPlugin clockPlugin = this.mClockPlugin;
        if (clockPlugin != null) {
            clockPlugin.onTimeZoneChanged(timeZone);
        }
    }

    private void updateColors() {
        ColorExtractor.GradientColors colors = this.mSysuiColorExtractor.getColors(2);
        this.mSupportsDarkText = colors.supportsDarkText();
        this.mColorPalette = colors.getColorPalette();
        ClockPlugin clockPlugin = this.mClockPlugin;
        if (clockPlugin != null) {
            clockPlugin.setColorPalette(this.mSupportsDarkText, this.mColorPalette);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateBigClockVisibility() {
        if (this.mBigClockContainer == null) {
            return;
        }
        int i = this.mStatusBarState;
        boolean z = true;
        if (i != 1 && i != 2) {
            z = false;
        }
        int i2 = (!z || this.mBigClockContainer.getChildCount() == 0) ? 8 : 0;
        if (this.mBigClockContainer.getVisibility() != i2) {
            this.mBigClockContainer.setVisibility(i2);
        }
    }

    void setKeyguardShowingHeader(boolean z) {
        if (KeyguardFeatureOption.isSupportOppoClockStyle() || this.mShowingHeader == z || hasCustomClock()) {
            return;
        }
        this.mShowingHeader = z;
        float dimensionPixelSize = this.mContext.getResources().getDimensionPixelSize(R.dimen.widget_small_font_size);
        float dimensionPixelSize2 = this.mContext.getResources().getDimensionPixelSize(R.dimen.widget_big_font_size);
        this.mClockTransition.setScale(dimensionPixelSize / dimensionPixelSize2);
        this.mBoldClockTransition.setScale(dimensionPixelSize2 / dimensionPixelSize);
        TransitionManager.endTransitions((ViewGroup) this.mClockView.getParent());
        if (z) {
            this.mTransition.addListener(new TransitionListenerAdapter() { // from class: com.android.keyguard.KeyguardClockSwitch.2
                @Override // android.transition.TransitionListenerAdapter, android.transition.Transition.TransitionListener
                public void onTransitionEnd(Transition transition) {
                    super.onTransitionEnd(transition);
                    if (KeyguardClockSwitch.this.mShowingHeader) {
                        KeyguardClockSwitch.this.mClockView.setVisibility(8);
                    }
                    transition.removeListener(this);
                }
            });
        }
        TransitionManager.beginDelayedTransition((ViewGroup) this.mClockView.getParent(), this.mTransition);
        this.mClockView.setVisibility(z ? 4 : 0);
        this.mClockViewBold.setVisibility(z ? 0 : 4);
        int dimensionPixelSize3 = this.mContext.getResources().getDimensionPixelSize(z ? R.dimen.widget_vertical_padding_clock : R.dimen.title_clock_padding);
        TextClock textClock = this.mClockView;
        textClock.setPadding(textClock.getPaddingLeft(), this.mClockView.getPaddingTop(), this.mClockView.getPaddingRight(), dimensionPixelSize3);
        TextClock textClock2 = this.mClockViewBold;
        textClock2.setPadding(textClock2.getPaddingLeft(), this.mClockViewBold.getPaddingTop(), this.mClockViewBold.getPaddingRight(), dimensionPixelSize3);
    }

    @VisibleForTesting(otherwise = 5)
    ClockManager.ClockChangedListener getClockChangedListener() {
        return this.mClockChangedListener;
    }

    @VisibleForTesting(otherwise = 5)
    StatusBarStateController.StateListener getStateListener() {
        return this.mStateListener;
    }

    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        printWriter.println("KeyguardClockSwitch:");
        printWriter.println("  mClockPlugin: " + this.mClockPlugin);
        printWriter.println("  mClockView: " + this.mClockView);
        printWriter.println("  mClockViewBold: " + this.mClockViewBold);
        printWriter.println("  mSmallClockFrame: " + this.mSmallClockFrame);
        printWriter.println("  mBigClockContainer: " + this.mBigClockContainer);
        printWriter.println("  mKeyguardStatusArea: " + this.mKeyguardStatusArea);
        printWriter.println("  mDarkAmount: " + this.mDarkAmount);
        printWriter.println("  mShowingHeader: " + this.mShowingHeader);
        printWriter.println("  mSupportsDarkText: " + this.mSupportsDarkText);
        printWriter.println("  mColorPalette: " + Arrays.toString(this.mColorPalette));
    }

    /* JADX INFO: Access modifiers changed from: private */
    class ClockVisibilityTransition extends Visibility {
        private static final String PROPNAME_VISIBILITY = "systemui:keyguard:visibility";
        private float mCutoff;
        private float mScale;

        ClockVisibilityTransition() {
            setCutoff(1.0f);
            setScale(1.0f);
        }

        public ClockVisibilityTransition setCutoff(float f) {
            this.mCutoff = f;
            return this;
        }

        public ClockVisibilityTransition setScale(float f) {
            this.mScale = f;
            return this;
        }

        @Override // android.transition.Visibility, android.transition.Transition
        public void captureStartValues(TransitionValues transitionValues) {
            super.captureStartValues(transitionValues);
            captureVisibility(transitionValues);
        }

        @Override // android.transition.Visibility, android.transition.Transition
        public void captureEndValues(TransitionValues transitionValues) {
            super.captureStartValues(transitionValues);
            captureVisibility(transitionValues);
        }

        private void captureVisibility(TransitionValues transitionValues) {
            transitionValues.values.put(PROPNAME_VISIBILITY, Integer.valueOf(transitionValues.view.getVisibility()));
        }

        @Override // android.transition.Visibility
        public Animator onAppear(ViewGroup viewGroup, View view, TransitionValues transitionValues, TransitionValues transitionValues2) {
            if (viewGroup.isShown()) {
                return createAnimator(view, this.mCutoff, 4, ((Integer) transitionValues2.values.get(PROPNAME_VISIBILITY)).intValue(), this.mScale, 1.0f);
            }
            return null;
        }

        @Override // android.transition.Visibility
        public Animator onDisappear(ViewGroup viewGroup, View view, TransitionValues transitionValues, TransitionValues transitionValues2) {
            if (viewGroup.isShown()) {
                return createAnimator(view, 1.0f - this.mCutoff, 0, ((Integer) transitionValues2.values.get(PROPNAME_VISIBILITY)).intValue(), 1.0f, this.mScale);
            }
            return null;
        }

        private Animator createAnimator(final View view, final float f, final int i, final int i2, final float f2, final float f3) {
            view.setPivotY(view.getHeight() - view.getPaddingBottom());
            ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
            valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.android.keyguard.-$$Lambda$KeyguardClockSwitch$ClockVisibilityTransition$0YYk1dKss121y1dzD6OuOcSJduA
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                    KeyguardClockSwitch.ClockVisibilityTransition.lambda$createAnimator$0(f, view, i2, f2, f3, valueAnimator);
                }
            });
            valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: com.android.keyguard.KeyguardClockSwitch.ClockVisibilityTransition.1
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationStart(Animator animator) {
                    super.onAnimationStart(animator);
                    view.setVisibility(i);
                    animator.removeListener(this);
                }
            });
            addListener(new TransitionListenerAdapter() { // from class: com.android.keyguard.KeyguardClockSwitch.ClockVisibilityTransition.2
                @Override // android.transition.TransitionListenerAdapter, android.transition.Transition.TransitionListener
                public void onTransitionEnd(Transition transition) {
                    view.setVisibility(i2);
                    view.setScaleX(1.0f);
                    view.setScaleY(1.0f);
                    transition.removeListener(this);
                }
            });
            return valueAnimatorOfFloat;
        }

        static /* synthetic */ void lambda$createAnimator$0(float f, View view, int i, float f2, float f3, ValueAnimator valueAnimator) {
            float animatedFraction = valueAnimator.getAnimatedFraction();
            if (animatedFraction > f) {
                view.setVisibility(i);
            }
            float fLerp = MathUtils.lerp(f2, f3, animatedFraction);
            view.setScaleX(fLerp);
            view.setScaleY(fLerp);
        }
    }

    private boolean isCustomLocale(String str) {
        for (String str2 : this.mCustomNumberLocales) {
            if (str2.equals(str)) {
                return true;
            }
        }
        return false;
    }

    public void setExtraTextVisibility(int i) {
        ClockPlugin clockPlugin = this.mClockPlugin;
        if (clockPlugin != null) {
            clockPlugin.setExtraTextVisibility(i);
        }
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        String languageTags = configuration.getLocales().toLanguageTags();
        if (isCustomLocale(languageTags) || isCustomLocale(this.mLastLocale)) {
            this.mClockManager.reload();
        }
        this.mLastLocale = languageTags;
        boolean zIsNightMode = KeyguardUpdateMonitor.getInstance(this.mContext).getKeyguardUpdateMonitorExt().isNightMode();
        if (this.mDarkModeEnable != zIsNightMode) {
            this.mDarkModeEnable = zIsNightMode;
            this.mClockManager.reload();
        }
    }
}
