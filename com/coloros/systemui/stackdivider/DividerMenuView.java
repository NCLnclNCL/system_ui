package com.coloros.systemui.stackdivider;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.content.Context;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.KeyEvent;
import android.view.View;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;
import android.widget.RelativeLayout;
import com.android.systemui.R;
import com.coloros.common.util.LogUtil;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class DividerMenuView extends RelativeLayout implements DividerOperationButton.onDividerOperationClickListener {
    public static final long CLICK_TIME_INTERVAL = 1000;
    private static final long DELAY_TIME_17 = 17;
    private static final long DELAY_TIME_83 = 83;
    private static final long DURATION_TIME_100 = 100;
    private static final long DURATION_TIME_167 = 167;
    private static final long DURATION_TIME_250 = 250;
    private static final long DURATION_TIME_67 = 67;
    private static final float FLOAT_VALUE_0 = 0.0f;
    private static final float FLOAT_VALUE_1 = 1.0f;
    public static final Interpolator INTERPOLATOR = new PathInterpolator(0.4f, 0.0f, 0.2f, 1.0f);
    private static final String TAG = "DividerMenuView";
    private ValueAnimator mAlphaAnimator;
    private PropertyValuesHolder mAlphaHolder;
    private View mBackground;
    private int mBackgroundSize;
    private DividerOperationButton mCloseView;
    private boolean mDockedStackMinimized;
    private DividerOperationButton mExchangeView;
    private long mLastClickTime;
    private DividerMenu mMenu;
    private int mOperationBetweenOffset;
    private int mOperationButtonMargin;
    private RelativeLayout mOperationLayout;
    private int mOperationTopOffset;
    private int mRequestHeight;
    private int mRequestWidth;
    private ValueAnimator mScaleAnimator;
    private PropertyValuesHolder mScaleXHolder;
    private PropertyValuesHolder mScaleYHolder;
    private int mState;

    public DividerMenuView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mLastClickTime = 0L;
        this.mScaleXHolder = PropertyValuesHolder.ofFloat("scaleXHolder", 0.0f, 1.0f);
        this.mScaleYHolder = PropertyValuesHolder.ofFloat("scaleYHolder", 0.0f, 1.0f);
        this.mAlphaHolder = PropertyValuesHolder.ofFloat("alphaHolder", 0.0f, 1.0f);
    }

    public DividerMenuView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mLastClickTime = 0L;
        this.mScaleXHolder = PropertyValuesHolder.ofFloat("scaleXHolder", 0.0f, 1.0f);
        this.mScaleYHolder = PropertyValuesHolder.ofFloat("scaleYHolder", 0.0f, 1.0f);
        this.mAlphaHolder = PropertyValuesHolder.ofFloat("alphaHolder", 0.0f, 1.0f);
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mBackground = findViewById(R.id.divider_menu_view_bg);
        this.mCloseView = (DividerOperationButton) findViewById(R.id.divider_menu_view_close);
        this.mExchangeView = (DividerOperationButton) findViewById(R.id.divider_menu_view_exchange);
        this.mCloseView.setDividerOperationClick(this);
        this.mExchangeView.setDividerOperationClick(this);
        this.mOperationLayout = (RelativeLayout) findViewById(R.id.divider_menu_operation_layout);
        this.mOperationTopOffset = getResources().getDimensionPixelSize(R.dimen.divider_menu_operation_button_top_offset);
        this.mOperationBetweenOffset = getResources().getDimensionPixelSize(R.dimen.divider_menu_operation_button_between_offset);
        this.mOperationButtonMargin = getResources().getDimensionPixelSize(R.dimen.divider_menu_operation_button_margin);
        this.mBackgroundSize = getResources().getDimensionPixelSize(R.dimen.divider_menu_background_size);
    }

    protected void initDividerMeun(DividerMenu dividerMenu, int i, int i2) {
        this.mMenu = dividerMenu;
        this.mRequestWidth = i;
        this.mRequestHeight = i2;
    }

    public void showMenu(int i, boolean z) {
        this.mState = i;
        this.mDockedStackMinimized = z;
        resetParamsRules();
        boolean z2 = TextUtils.getLayoutDirectionFromLocale(Locale.getDefault()) == 1;
        LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "state = " + i + ", isRtl = " + z2 + ", mDockedStackMinimized = " + this.mDockedStackMinimized + ", mOperationButtonMargin =  " + this.mOperationButtonMargin + ", mOperationTopOffset = " + this.mOperationTopOffset);
        switch (i) {
            case 1:
                updateTopContent(z2);
                break;
            case 2:
                updateBottomContent(z2);
                break;
            case 3:
            case 4:
                updateRightContent(z2);
                break;
            case 5:
            case 6:
                updateLeftContent(z2);
                break;
        }
        if (this.mDockedStackMinimized) {
            this.mExchangeView.setVisibility(8);
        } else {
            this.mExchangeView.setVisibility(0);
        }
        startShowing();
    }

    private void startShowing() {
        int i = this.mState;
        if (i == 1) {
            this.mBackground.setPivotX(0.0f);
            this.mBackground.setPivotY(getHeight() == 0 ? this.mRequestHeight : getHeight());
        } else if (i == 2 || i == 3 || i == 4) {
            this.mBackground.setPivotX(0.0f);
            this.mBackground.setPivotY(0.0f);
        } else if (i == 5 || i == 6) {
            this.mBackground.setPivotX(getWidth() == 0 ? this.mRequestWidth : getWidth());
            this.mBackground.setPivotY(0.0f);
        }
        this.mCloseView.setAlpha(0.0f);
        this.mExchangeView.setAlpha(0.0f);
        startAnimation(true, isLandscapeState());
    }

    public void hideMenu() {
        startAnimation(false, isLandscapeState());
    }

    private void startAnimation(final boolean z, final boolean z2) {
        PropertyValuesHolder propertyValuesHolder = this.mScaleXHolder;
        float[] fArr = new float[2];
        fArr[0] = z ? 0.0f : 1.0f;
        fArr[1] = z ? 1.0f : 0.0f;
        propertyValuesHolder.setFloatValues(fArr);
        PropertyValuesHolder propertyValuesHolder2 = this.mScaleYHolder;
        float[] fArr2 = new float[2];
        fArr2[0] = z ? 0.0f : 1.0f;
        fArr2[1] = z ? 1.0f : 0.0f;
        propertyValuesHolder2.setFloatValues(fArr2);
        PropertyValuesHolder propertyValuesHolder3 = this.mAlphaHolder;
        float[] fArr3 = new float[2];
        fArr3[0] = z ? 0.0f : 1.0f;
        fArr3[1] = z ? 1.0f : 0.0f;
        propertyValuesHolder3.setFloatValues(fArr3);
        ValueAnimator valueAnimator = this.mScaleAnimator;
        if (valueAnimator != null && valueAnimator.isRunning()) {
            this.mScaleAnimator.cancel();
        }
        ValueAnimator valueAnimator2 = this.mAlphaAnimator;
        if (valueAnimator2 != null && valueAnimator2.isRunning()) {
            this.mAlphaAnimator.cancel();
        }
        this.mScaleAnimator = ValueAnimator.ofPropertyValuesHolder(this.mScaleXHolder, this.mScaleYHolder);
        this.mScaleAnimator.setDuration(z ? DURATION_TIME_250 : DURATION_TIME_167);
        this.mScaleAnimator.setInterpolator(INTERPOLATOR);
        this.mScaleAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.stackdivider.DividerMenuView.1
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator3) {
                float fFloatValue = ((Float) valueAnimator3.getAnimatedValue("scaleXHolder")).floatValue();
                float fFloatValue2 = ((Float) valueAnimator3.getAnimatedValue("scaleYHolder")).floatValue();
                DividerMenuView.this.mCloseView.setScaleX(fFloatValue);
                DividerMenuView.this.mCloseView.setScaleY(fFloatValue2);
                DividerMenuView.this.mExchangeView.setScaleX(fFloatValue);
                DividerMenuView.this.mExchangeView.setScaleY(fFloatValue2);
                if (z2) {
                    DividerMenuView.this.mBackground.setScaleX(fFloatValue);
                } else {
                    DividerMenuView.this.mBackground.setScaleY(fFloatValue2);
                }
            }
        });
        this.mScaleAnimator.start();
        this.mAlphaAnimator = ValueAnimator.ofPropertyValuesHolder(this.mAlphaHolder);
        this.mAlphaAnimator.setDuration(z ? 100L : 67L);
        this.mAlphaAnimator.setInterpolator(INTERPOLATOR);
        this.mAlphaAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.stackdivider.DividerMenuView.2
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator3) {
                float fFloatValue = ((Float) valueAnimator3.getAnimatedValue("alphaHolder")).floatValue();
                DividerMenuView.this.mCloseView.setAlpha(fFloatValue);
                DividerMenuView.this.mExchangeView.setAlpha(fFloatValue);
            }
        });
        this.mAlphaAnimator.addListener(new AnimatorListenerAdapter() { // from class: com.coloros.systemui.stackdivider.DividerMenuView.3
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                if (z) {
                    return;
                }
                DividerMenuView.this.setVisibility(8);
            }
        });
        this.mAlphaAnimator.setStartDelay(z ? DELAY_TIME_83 : DELAY_TIME_17);
        this.mAlphaAnimator.start();
    }

    private void updateTopContent(boolean z) {
        RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) this.mBackground.getLayoutParams();
        layoutParams.addRule(12, -1);
        layoutParams.height = this.mBackgroundSize;
        layoutParams.width = -1;
        this.mBackground.setLayoutParams(layoutParams);
        this.mBackground.setBackgroundResource(R.drawable.divider_menu_view_up_bg);
        RelativeLayout.LayoutParams layoutParams2 = (RelativeLayout.LayoutParams) this.mExchangeView.getLayoutParams();
        if (z) {
            int i = this.mOperationBetweenOffset;
            layoutParams2.setMargins(i, 0, i, this.mOperationButtonMargin);
        } else {
            layoutParams2.setMargins(this.mOperationButtonMargin, 0, this.mOperationBetweenOffset, this.mOperationTopOffset);
        }
        layoutParams2.addRule(12, -1);
        this.mExchangeView.setLayoutParams(layoutParams2);
        this.mExchangeView.setBackground(getResources().getDrawable(R.drawable.divider_menu_view_exchange_selector));
        RelativeLayout.LayoutParams layoutParams3 = (RelativeLayout.LayoutParams) this.mCloseView.getLayoutParams();
        if (z) {
            int i2 = this.mOperationButtonMargin;
            layoutParams3.setMargins(i2, this.mOperationTopOffset, this.mDockedStackMinimized ? i2 : 0, this.mDockedStackMinimized ? this.mOperationTopOffset : 0);
        } else {
            int i3 = this.mDockedStackMinimized ? this.mOperationButtonMargin : 0;
            int i4 = this.mOperationButtonMargin;
            layoutParams3.setMargins(i3, i4, i4, this.mDockedStackMinimized ? this.mOperationTopOffset : 0);
        }
        layoutParams3.addRule(17, R.id.divider_menu_view_exchange);
        layoutParams3.addRule(8, R.id.divider_menu_view_exchange);
        this.mCloseView.setLayoutParams(layoutParams3);
    }

    private void updateBottomContent(boolean z) {
        RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) this.mBackground.getLayoutParams();
        layoutParams.addRule(10, -1);
        layoutParams.height = this.mBackgroundSize;
        layoutParams.width = -1;
        this.mBackground.setLayoutParams(layoutParams);
        this.mBackground.setBackgroundResource(R.drawable.divider_menu_view_down_bg);
        RelativeLayout.LayoutParams layoutParams2 = (RelativeLayout.LayoutParams) this.mExchangeView.getLayoutParams();
        if (z) {
            int i = this.mOperationBetweenOffset;
            int i2 = this.mOperationTopOffset;
            layoutParams2.setMargins(i, i2, this.mOperationButtonMargin, i2);
        } else {
            int i3 = this.mOperationButtonMargin;
            int i4 = this.mOperationTopOffset;
            layoutParams2.setMargins(i3, i4, this.mOperationBetweenOffset, i4);
        }
        layoutParams2.addRule(10, -1);
        this.mExchangeView.setLayoutParams(layoutParams2);
        this.mExchangeView.setBackground(getResources().getDrawable(R.drawable.divider_menu_view_exchange_selector));
        RelativeLayout.LayoutParams layoutParams3 = (RelativeLayout.LayoutParams) this.mCloseView.getLayoutParams();
        if (z) {
            layoutParams3.setMargins(this.mOperationButtonMargin, this.mDockedStackMinimized ? this.mOperationTopOffset : 0, this.mDockedStackMinimized ? this.mOperationButtonMargin : 0, this.mOperationButtonMargin);
        } else {
            int i5 = this.mDockedStackMinimized ? this.mOperationButtonMargin : 0;
            int i6 = this.mDockedStackMinimized ? this.mOperationTopOffset : 0;
            int i7 = this.mOperationButtonMargin;
            layoutParams3.setMargins(i5, i6, i7, i7);
        }
        layoutParams3.addRule(17, R.id.divider_menu_view_exchange);
        layoutParams3.addRule(6, R.id.divider_menu_view_exchange);
        this.mCloseView.setLayoutParams(layoutParams3);
    }

    private void updateRightContent(boolean z) {
        RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) this.mBackground.getLayoutParams();
        int i = z ? 21 : 20;
        layoutParams.addRule(i, -1);
        layoutParams.height = -1;
        layoutParams.width = this.mBackgroundSize;
        this.mBackground.setLayoutParams(layoutParams);
        this.mBackground.setBackgroundResource(R.drawable.divider_menu_view_right_bg);
        RelativeLayout.LayoutParams layoutParams2 = (RelativeLayout.LayoutParams) this.mExchangeView.getLayoutParams();
        int i2 = this.mOperationTopOffset;
        int i3 = this.mOperationButtonMargin;
        layoutParams2.setMargins(i2, i3, i3, this.mOperationBetweenOffset);
        layoutParams2.addRule(i, -1);
        this.mExchangeView.setLayoutParams(layoutParams2);
        this.mExchangeView.setBackground(getResources().getDrawable(R.drawable.divider_menu_view_exchange_land_selector));
        RelativeLayout.LayoutParams layoutParams3 = (RelativeLayout.LayoutParams) this.mCloseView.getLayoutParams();
        int i4 = this.mOperationTopOffset;
        int i5 = this.mOperationButtonMargin;
        layoutParams3.setMargins(i4, i5, i5, i5);
        layoutParams3.addRule(3, R.id.divider_menu_view_exchange);
        layoutParams3.addRule(i, -1);
        this.mCloseView.setLayoutParams(layoutParams3);
    }

    private void updateLeftContent(boolean z) {
        RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) this.mBackground.getLayoutParams();
        int i = z ? 20 : 21;
        layoutParams.addRule(i, -1);
        layoutParams.height = -1;
        layoutParams.width = this.mBackgroundSize;
        this.mBackground.setLayoutParams(layoutParams);
        this.mBackground.setBackgroundResource(R.drawable.divider_menu_view_left_bg);
        RelativeLayout.LayoutParams layoutParams2 = (RelativeLayout.LayoutParams) this.mExchangeView.getLayoutParams();
        int i2 = this.mOperationButtonMargin;
        layoutParams2.setMargins(i2, i2, this.mOperationTopOffset, this.mOperationBetweenOffset);
        layoutParams2.addRule(i, -1);
        this.mExchangeView.setLayoutParams(layoutParams2);
        this.mExchangeView.setBackground(getResources().getDrawable(R.drawable.divider_menu_view_exchange_land_selector));
        RelativeLayout.LayoutParams layoutParams3 = (RelativeLayout.LayoutParams) this.mCloseView.getLayoutParams();
        layoutParams3.addRule(3, R.id.divider_menu_view_exchange);
        int i3 = this.mOperationButtonMargin;
        layoutParams3.setMargins(i3, i3, this.mOperationTopOffset, i3);
        layoutParams3.addRule(i, -1);
        this.mCloseView.setLayoutParams(layoutParams3);
    }

    @Override // android.view.ViewGroup, android.view.View
    public boolean dispatchKeyEvent(KeyEvent keyEvent) {
        if (keyEvent.getKeyCode() == 4) {
            this.mMenu.hideMenu();
        }
        return super.dispatchKeyEvent(keyEvent);
    }

    private void resetParamsRules() {
        RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) this.mBackground.getLayoutParams();
        layoutParams.removeRule(12);
        layoutParams.removeRule(10);
        layoutParams.removeRule(20);
        layoutParams.removeRule(21);
        RelativeLayout.LayoutParams layoutParams2 = (RelativeLayout.LayoutParams) this.mExchangeView.getLayoutParams();
        layoutParams2.removeRule(12);
        layoutParams2.removeRule(10);
        layoutParams2.removeRule(20);
        layoutParams2.removeRule(21);
        RelativeLayout.LayoutParams layoutParams3 = (RelativeLayout.LayoutParams) this.mCloseView.getLayoutParams();
        layoutParams3.removeRule(17);
        layoutParams3.removeRule(8);
        layoutParams3.removeRule(6);
        layoutParams3.removeRule(3);
        layoutParams3.removeRule(7);
        layoutParams3.removeRule(5);
        layoutParams3.removeRule(20);
        layoutParams3.removeRule(21);
    }

    @Override // com.coloros.systemui.stackdivider.DividerOperationButton.onDividerOperationClickListener
    public void onClick(View view) {
        if (isFastClick()) {
        }
        switch (view.getId()) {
            case R.id.divider_menu_view_close /* 2131362335 */:
                this.mMenu.undockingDockedStack();
                break;
            case R.id.divider_menu_view_exchange /* 2131362336 */:
                this.mMenu.swapDockedStack();
                break;
        }
    }

    private boolean isFastClick() {
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (jCurrentTimeMillis - this.mLastClickTime < 1000) {
            return true;
        }
        this.mLastClickTime = jCurrentTimeMillis;
        return false;
    }

    private boolean isLandscapeState() {
        int i = this.mState;
        return i == 3 || i == 4 || i == 5 || i == 6;
    }
}
