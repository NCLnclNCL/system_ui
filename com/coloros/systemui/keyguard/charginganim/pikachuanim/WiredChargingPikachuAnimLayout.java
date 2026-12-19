package com.coloros.systemui.keyguard.charginganim.pikachuanim;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.AnimationDrawable;
import android.util.AttributeSet;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import com.android.systemui.R;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.keyguard.charginganim.BatteryLevelToDecimalHelper;
import com.coloros.systemui.keyguard.charginganim.ChargingAnimationImpl;
import com.coloros.systemui.keyguard.charginganim.IUpdateChargingAnimCallback;

/* JADX INFO: loaded from: classes2.dex */
public class WiredChargingPikachuAnimLayout extends FrameLayout implements IUpdateChargingAnimCallback {
    private static final int LEVEL_VALUE_10 = 10;
    private static final int LEVEL_VALUE_100 = 100;
    private static final int MAX_LEVEL_VALUE_NUM = 3;
    private static final String TAG = "WiredChargingPikachuAnimLayout";
    private int mCurrentLevelValueNums;
    private int mDecimalValueMarginStart;
    private int mDotMarginStart;
    private int mKeyguardPikachuDecimalLevelValueWidth;
    private int mKeyguardPikachuLevelPercentWidth;
    private int mKeyguardPikachuLevelValueWidth;
    private int mLastLevelValueNums;
    private int mLayoutRtl;
    private int mLevel;
    private BatteryLevelToDecimalHelper mLevelToDecimalHelper;
    private int mPercentMarginStart;
    private AnimationDrawable mPikachuAnimDrawable;
    private Runnable mPikachuAnimRunnable;
    private boolean mPikachuAnimRunning;
    private ImageView mPikachuCopyRight;
    private ImageView mPikachuDecimalLevel;
    private ImageView mPikachuDot;
    private int mPikachuDotWidth;
    private ImageView mPikachuLevelFirst;
    private View mPikachuLevelHeadView;
    private ImageView mPikachuLevelPercent;
    private ImageView mPikachuLevelSecond;
    private ImageView mPikachuLevelThird;
    private View mPikachuLevelValueView;
    private ImageView mPikachuView;
    private ImageView mPikachuVoocLogo;
    private AnimationDrawable mVoocLogoAnimDrawable;
    private static final int[] mLevelValueNums = {R.drawable.kgd_pikachu_level_0, R.drawable.kgd_pikachu_level_1, R.drawable.kgd_pikachu_level_2, R.drawable.kgd_pikachu_level_3, R.drawable.kgd_pikachu_level_4, R.drawable.kgd_pikachu_level_5, R.drawable.kgd_pikachu_level_6, R.drawable.kgd_pikachu_level_7, R.drawable.kgd_pikachu_level_8, R.drawable.kgd_pikachu_level_9};
    private static final int[] mDecimalLevelValueNums = {R.drawable.kgd_pikachu_decimal_level_0, R.drawable.kgd_pikachu_decimal_level_1, R.drawable.kgd_pikachu_decimal_level_2, R.drawable.kgd_pikachu_decimal_level_3, R.drawable.kgd_pikachu_decimal_level_4, R.drawable.kgd_pikachu_decimal_level_5, R.drawable.kgd_pikachu_decimal_level_6, R.drawable.kgd_pikachu_decimal_level_7, R.drawable.kgd_pikachu_decimal_level_8, R.drawable.kgd_pikachu_decimal_level_9};

    @Override // com.coloros.systemui.keyguard.charginganim.IUpdateChargingAnimCallback
    public boolean resumeWhenStartedWakingUp() {
        return false;
    }

    public WiredChargingPikachuAnimLayout(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mLevel = -1;
        this.mPikachuAnimRunnable = new Runnable() { // from class: com.coloros.systemui.keyguard.charginganim.pikachuanim.WiredChargingPikachuAnimLayout.1
            @Override // java.lang.Runnable
            public void run() {
                WiredChargingPikachuAnimLayout.this.setVisibility(0);
                WiredChargingPikachuAnimLayout.this.updatePikachuAnim();
                if (WiredChargingPikachuAnimLayout.this.mLevel > 0) {
                    WiredChargingPikachuAnimLayout wiredChargingPikachuAnimLayout = WiredChargingPikachuAnimLayout.this;
                    wiredChargingPikachuAnimLayout.updateLevelValueView(wiredChargingPikachuAnimLayout.mLevel);
                }
                WiredChargingPikachuAnimLayout.this.updateLevelHeadView(true);
                WiredChargingPikachuAnimLayout.this.updatePikachuBackground(true);
                WiredChargingPikachuAnimLayout.this.updatePikachuVoocLogoView();
                if (WiredChargingPikachuAnimLayout.this.getVisibility() != 0) {
                    WiredChargingPikachuAnimLayout.this.mPikachuAnimRunning = false;
                }
            }
        };
        initValue();
    }

    private void initValue() {
        Resources resources = getContext().getResources();
        this.mKeyguardPikachuLevelValueWidth = resources.getDimensionPixelOffset(R.dimen.wired_charging_pikachu_anim_level_width);
        this.mKeyguardPikachuLevelPercentWidth = resources.getDimensionPixelOffset(R.dimen.wired_charging_pikachu_anim_level_percent_width);
        this.mKeyguardPikachuDecimalLevelValueWidth = resources.getDimensionPixelOffset(R.dimen.wired_charging_pikachu_anim_decimal_level_width);
        this.mDecimalValueMarginStart = resources.getDimensionPixelOffset(R.dimen.wired_charging_pikachu_anim_decimal_level_margin_start);
        this.mPercentMarginStart = resources.getDimensionPixelOffset(R.dimen.wired_charging_pikachu_anim_level_percent_margin_start);
        this.mPikachuDotWidth = resources.getDimensionPixelOffset(R.dimen.wired_charging_pikachu_anim_dot_width);
        this.mDotMarginStart = resources.getDimensionPixelOffset(R.dimen.wired_charging_pikachu_anim_dot_margin_start);
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mPikachuVoocLogo = (ImageView) findViewById(R.id.pikachu_logo);
        this.mPikachuLevelHeadView = findViewById(R.id.pikachu_level_head);
        this.mPikachuLevelValueView = findViewById(R.id.pikachu_level_value);
        this.mPikachuLevelFirst = (ImageView) findViewById(R.id.pikachu_level_first);
        this.mPikachuLevelSecond = (ImageView) findViewById(R.id.pikachu_level_second);
        this.mPikachuLevelThird = (ImageView) findViewById(R.id.pikachu_level_third);
        this.mPikachuLevelPercent = (ImageView) findViewById(R.id.pikachu_level_percent);
        this.mPikachuDot = (ImageView) findViewById(R.id.pikachu_dot);
        this.mPikachuDecimalLevel = (ImageView) findViewById(R.id.pikachu_decimal_level);
        this.mPikachuView = (ImageView) findViewById(R.id.pikachu_anim_view);
        this.mPikachuCopyRight = (ImageView) findViewById(R.id.pikachu_copyright_view);
    }

    @Override // com.coloros.systemui.keyguard.charginganim.IUpdateChargingAnimCallback
    public void onUpdateLevel(int i) {
        updateLevelValueView(i);
    }

    @Override // com.coloros.systemui.keyguard.charginganim.IUpdateChargingAnimCallback
    public void onResume() {
        startPikachuAnimation();
    }

    @Override // com.coloros.systemui.keyguard.charginganim.IUpdateChargingAnimCallback
    public void onPause() {
        cancelOrPausePickchuAnimation(true);
    }

    @Override // com.coloros.systemui.keyguard.charginganim.IUpdateChargingAnimCallback
    public void onCancel() {
        cancelOrPausePickchuAnimation(false);
    }

    @Override // com.coloros.systemui.keyguard.charginganim.IUpdateChargingAnimCallback
    public void onChargingAnimChanged() {
        this.mPikachuAnimDrawable = (AnimationDrawable) getResources().getDrawable(R.drawable.kgd_wired_charging_pikachu_anim, null);
        this.mVoocLogoAnimDrawable = (AnimationDrawable) getResources().getDrawable(R.drawable.kgd_wired_charging_pikachu_logo_anim, null);
    }

    @Override // android.view.View
    public void setVisibility(int i) {
        if (getVisibility() != i) {
            super.setVisibility(i);
        }
    }

    private void startPikachuAnimation() {
        LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "startPikachuAnimation, mPikachuAnimRunning=" + this.mPikachuAnimRunning);
        if (this.mPikachuAnimRunning) {
            return;
        }
        removeCallbacks(this.mPikachuAnimRunnable);
        post(this.mPikachuAnimRunnable);
        this.mPikachuAnimRunning = true;
    }

    private void cancelOrPausePickchuAnimation(boolean z) {
        LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "cancelOrPausePickchuAnimation, pause=" + z);
        removeCallbacks(this.mPikachuAnimRunnable);
        AnimationDrawable animationDrawable = this.mPikachuAnimDrawable;
        if (animationDrawable != null) {
            animationDrawable.stop();
        }
        AnimationDrawable animationDrawable2 = this.mVoocLogoAnimDrawable;
        if (animationDrawable2 != null) {
            animationDrawable2.stop();
        }
        if (!z) {
            setVisibility(8);
            this.mPikachuAnimDrawable = null;
            this.mVoocLogoAnimDrawable = null;
            ChargingAnimationImpl.getInstance(getContext()).cancelChargingAnim();
        }
        this.mPikachuView.setImageDrawable(null);
        this.mPikachuVoocLogo.setImageBitmap(null);
        this.mPikachuCopyRight.setVisibility(4);
        updateLevelHeadView(false);
        updatePikachuBackground(z);
        this.mPikachuAnimRunning = false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updatePikachuAnim() {
        AnimationDrawable animationDrawable = this.mPikachuAnimDrawable;
        if (animationDrawable != null) {
            this.mPikachuView.setImageDrawable(animationDrawable);
            this.mPikachuAnimDrawable.start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updatePikachuVoocLogoView() {
        if (this.mVoocLogoAnimDrawable == null) {
            return;
        }
        if (getVisibility() == 0) {
            if (this.mPikachuVoocLogo.getVisibility() != 0) {
                this.mPikachuVoocLogo.setVisibility(0);
            }
            if (this.mPikachuCopyRight.getVisibility() != 0) {
                this.mPikachuCopyRight.setVisibility(0);
            }
            this.mPikachuVoocLogo.setImageDrawable(this.mVoocLogoAnimDrawable);
            this.mVoocLogoAnimDrawable.start();
            return;
        }
        this.mVoocLogoAnimDrawable.stop();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateLevelHeadView(boolean z) {
        if (!z) {
            this.mPikachuLevelHeadView.setVisibility(8);
        } else {
            this.mPikachuLevelHeadView.setVisibility(0);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateLevelValueView(int i) {
        this.mLevel = i;
        if (i < 0 || i > 100) {
            return;
        }
        int i2 = i / 10;
        int i3 = i % 10;
        if (i2 == 0) {
            this.mPikachuLevelFirst.setImageResource(mLevelValueNums[i3]);
            if (this.mPikachuLevelFirst.getVisibility() != 0) {
                this.mPikachuLevelFirst.setVisibility(0);
            }
            if (this.mPikachuLevelSecond.getVisibility() == 0) {
                this.mPikachuLevelSecond.setVisibility(8);
            }
            if (this.mPikachuLevelThird.getVisibility() == 0) {
                this.mPikachuLevelThird.setVisibility(8);
            }
            this.mCurrentLevelValueNums = 1;
        } else if (i2 == 10 && i3 == 0) {
            this.mPikachuLevelFirst.setImageResource(mLevelValueNums[1]);
            this.mPikachuLevelSecond.setImageResource(mLevelValueNums[0]);
            this.mPikachuLevelThird.setImageResource(mLevelValueNums[0]);
            if (this.mPikachuLevelFirst.getVisibility() != 0) {
                this.mPikachuLevelFirst.setVisibility(0);
            }
            if (this.mPikachuLevelSecond.getVisibility() != 0) {
                this.mPikachuLevelSecond.setVisibility(0);
            }
            if (this.mPikachuLevelThird.getVisibility() != 0) {
                this.mPikachuLevelThird.setVisibility(0);
            }
            this.mCurrentLevelValueNums = 3;
        } else {
            this.mPikachuLevelFirst.setImageResource(mLevelValueNums[i2]);
            this.mPikachuLevelSecond.setImageResource(mLevelValueNums[i3]);
            if (this.mPikachuLevelFirst.getVisibility() != 0) {
                this.mPikachuLevelFirst.setVisibility(0);
            }
            if (this.mPikachuLevelSecond.getVisibility() != 0) {
                this.mPikachuLevelSecond.setVisibility(0);
            }
            if (this.mPikachuLevelThird.getVisibility() == 0) {
                this.mPikachuLevelThird.setVisibility(8);
            }
            this.mCurrentLevelValueNums = 2;
        }
        setLevelPercentRightOrLeft();
    }

    public void updateLevelValueView(int i, int i2) {
        updateLevelValueView(i);
        if (i2 < 0 || i2 >= 10) {
            return;
        }
        if (this.mPikachuDot.getVisibility() != 0 && i != 100) {
            this.mPikachuDot.setVisibility(0);
        } else if (i == 100) {
            this.mPikachuDot.setVisibility(8);
        }
        if (this.mPikachuDecimalLevel.getVisibility() != 0 && i != 100) {
            this.mPikachuDecimalLevel.setVisibility(0);
        } else if (i == 100) {
            this.mPikachuDecimalLevel.setVisibility(8);
        }
        this.mPikachuDecimalLevel.setImageResource(mDecimalLevelValueNums[i2]);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updatePikachuBackground(boolean z) {
        if (z) {
            setBackground(getResources().getDrawable(R.drawable.kgd_pikachu_background, null));
        } else {
            setBackground(null);
        }
    }

    private void setLevelPercentRightOrLeft() {
        if (getParent() != null) {
            int layoutDirection = getParent().getLayoutDirection();
            if (this.mLayoutRtl == layoutDirection && this.mCurrentLevelValueNums == this.mLastLevelValueNums) {
                return;
            }
            setLevelValueTranslationX(layoutDirection);
            this.mLayoutRtl = layoutDirection;
            this.mLastLevelValueNums = this.mCurrentLevelValueNums;
        }
    }

    private void setLevelValueTranslationX(int i) {
        if (i == 1) {
            this.mPikachuLevelValueView.setTranslationX(0.0f);
            this.mPikachuLevelPercent.setTranslationX(0.0f);
            int i2 = this.mKeyguardPikachuLevelValueWidth;
            int i3 = this.mCurrentLevelValueNums;
            int i4 = (i2 * i3) + this.mPikachuDotWidth + this.mKeyguardPikachuDecimalLevelValueWidth + this.mDotMarginStart + this.mDecimalValueMarginStart;
            int i5 = this.mPercentMarginStart;
            int i6 = i4 + i5;
            if (i3 == 3) {
                i6 = (i2 * i3) + i5;
            }
            this.mPikachuLevelValueView.setTranslationX(this.mKeyguardPikachuLevelPercentWidth);
            this.mPikachuLevelPercent.setTranslationX(-i6);
            return;
        }
        this.mPikachuLevelValueView.setTranslationX(0.0f);
        this.mPikachuLevelPercent.setTranslationX(0.0f);
    }
}
