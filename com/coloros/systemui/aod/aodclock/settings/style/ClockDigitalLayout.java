package com.coloros.systemui.aod.aodclock.settings.style;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.support.annotation.Nullable;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import com.android.systemui.R;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.constant.AodConstants;
import com.coloros.systemui.aod.aodclock.util.CommonUtils;
import com.coloros.systemui.aod.aodclock.widget.AodBaseClockView;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.keyguard.helper.ScreenResolutionHelper;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
public class ClockDigitalLayout extends ViewGroup {
    private static final int INIT_IMAGEVIEW_SIZE = 250;
    private static final String TAG = "ClockDigitalLayout";
    private static int mImageViewSize = 250;
    private ArrayList<AodBaseClockView> mAodBaseClockViews;
    private int mClockSize;
    private int mCurrentPagerPosition;
    private int mCurrentTabPosition;
    private int mDp23;
    private int mDp32;

    public ClockDigitalLayout(Context context) {
        this(context, null);
    }

    public ClockDigitalLayout(Context context, @Nullable AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public ClockDigitalLayout(Context context, @Nullable AttributeSet attributeSet, int i) {
        super(KeyguardUtils.updateDisplayConfiguration(context), attributeSet, i);
        this.mDp32 = (int) CommonUtils.dpToPixels(getContext(), 32.0f);
        this.mDp23 = (int) CommonUtils.dpToPixels(getContext(), 23.0f);
        this.mAodBaseClockViews = new ArrayList<>();
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        super.onMeasure(i, i2);
        for (int i3 = 0; i3 < getChildCount(); i3++) {
            measureChild(getChildAt(i3), i, i2);
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        mImageViewSize = 250;
        if (KeyguardFeatureOption.isSupportResolutionSwitch()) {
            mImageViewSize = (int) (ScreenResolutionHelper.getInstance(this.mContext).getDisplayChangeProportion() * 250.0f);
        }
        int measuredWidth = getMeasuredWidth();
        int i5 = ((measuredWidth - (mImageViewSize * 3)) - (this.mDp23 * 2)) / 2;
        int i6 = this.mDp32;
        for (int i7 = 0; i7 < getChildCount(); i7++) {
            View childAt = getChildAt(i7);
            int i8 = mImageViewSize;
            childAt.layout(i5, i6, i5 + i8, i8 + i6);
            if (i7 % 3 == 2) {
                int i9 = mImageViewSize;
                int i10 = this.mDp23;
                i6 += i9 + i10;
                i5 = ((measuredWidth - (i9 * 3)) - (i10 * 2)) / 2;
            } else {
                i5 += mImageViewSize + this.mDp23;
            }
        }
    }

    public void setClockSize(int i) {
        this.mClockSize = i;
    }

    public void addClockView() {
        addImage();
        updateSelectedBg(MultiUserContentHelper.getSecureIntValue(this.mContext, AodConstants.AOD_CLOCK_MODE, 1000));
    }

    public void addImage() {
        switch (this.mClockSize) {
            case 1:
                addFirstImage();
                break;
            case 2:
                addFirstImage();
                addSecondImage();
                break;
            case 3:
                addFirstImage();
                addSecondImage();
                addThirdImage();
                break;
            case 4:
                addFirstImage();
                addSecondImage();
                addThirdImage();
                addFourthImage();
                break;
            case 5:
                addFirstImage();
                addSecondImage();
                addThirdImage();
                addFourthImage();
                addFifthImage();
                break;
            case 6:
                addFirstImage();
                addSecondImage();
                addThirdImage();
                addFourthImage();
                addFifthImage();
                addSixthImage();
                break;
        }
    }

    private void addFirstImage() {
        AodBaseClockView aodBaseClockView = new AodBaseClockView(getContext());
        int i = mImageViewSize;
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(i, i);
        layoutParams.setMarginStart((int) CommonUtils.dpToPixels(getContext(), 32.0f));
        initFirstImageSrc(aodBaseClockView);
        this.mAodBaseClockViews.add(aodBaseClockView);
        addView(aodBaseClockView, layoutParams);
    }

    private void addSecondImage() {
        AodBaseClockView aodBaseClockView = new AodBaseClockView(getContext());
        int i = mImageViewSize;
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(i, i);
        layoutParams.setMarginStart((int) CommonUtils.dpToPixels(getContext(), 23.0f));
        initSecondImageSrc(aodBaseClockView);
        this.mAodBaseClockViews.add(aodBaseClockView);
        addView(aodBaseClockView, layoutParams);
    }

    private void addThirdImage() {
        AodBaseClockView aodBaseClockView = new AodBaseClockView(getContext());
        int i = mImageViewSize;
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(i, i);
        layoutParams.setMarginStart((int) CommonUtils.dpToPixels(getContext(), 23.0f));
        layoutParams.setMarginEnd((int) CommonUtils.dpToPixels(getContext(), 32.0f));
        initThirdImageSrc(aodBaseClockView);
        this.mAodBaseClockViews.add(aodBaseClockView);
        addView(aodBaseClockView, layoutParams);
    }

    private void addFourthImage() {
        AodBaseClockView aodBaseClockView = new AodBaseClockView(getContext());
        int i = mImageViewSize;
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(i, i);
        layoutParams.setMarginStart((int) CommonUtils.dpToPixels(getContext(), 32.0f));
        initFourthImageSrc(aodBaseClockView);
        this.mAodBaseClockViews.add(aodBaseClockView);
        addView(aodBaseClockView, layoutParams);
    }

    private void addFifthImage() {
        AodBaseClockView aodBaseClockView = new AodBaseClockView(getContext());
        int i = mImageViewSize;
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(i, i);
        layoutParams.setMarginStart((int) CommonUtils.dpToPixels(getContext(), 23.0f));
        initFifthImageSrc(aodBaseClockView);
        this.mAodBaseClockViews.add(aodBaseClockView);
        addView(aodBaseClockView, layoutParams);
    }

    private void addSixthImage() {
        AodBaseClockView aodBaseClockView = new AodBaseClockView(getContext());
        int i = mImageViewSize;
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(i, i);
        layoutParams.setMarginStart((int) CommonUtils.dpToPixels(getContext(), 23.0f));
        layoutParams.setMarginEnd((int) CommonUtils.dpToPixels(getContext(), 32.0f));
        initSixthImageSrc(aodBaseClockView);
        this.mAodBaseClockViews.add(aodBaseClockView);
        addView(aodBaseClockView, layoutParams);
    }

    public int getCurrentPagerPosition() {
        return this.mCurrentPagerPosition;
    }

    public void setCurrentPagerPosition(int i) {
        this.mCurrentPagerPosition = i;
    }

    public int getCurrentTabPosition() {
        return this.mCurrentTabPosition;
    }

    public void setCurrentTabPosition(int i) {
        this.mCurrentTabPosition = i;
    }

    public void updateSelectedBg(int i) {
        String strValueOf = String.valueOf(i);
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateSelectedBg: clockSetting is " + strValueOf);
        for (int i2 = 0; i2 < this.mAodBaseClockViews.size(); i2++) {
            if (TextUtils.equals(strValueOf, String.valueOf(this.mAodBaseClockViews.get(i2).getPreviewSetting()))) {
                this.mAodBaseClockViews.get(i2).setCheck(true);
            } else {
                this.mAodBaseClockViews.get(i2).setCheck(false);
            }
        }
    }

    private void initFirstImageSrc(final AodBaseClockView aodBaseClockView) {
        Drawable drawable;
        Drawable drawable2;
        if (aodBaseClockView == null) {
            return;
        }
        aodBaseClockView.setBackground(getResources().getDrawable(R.drawable.aod_clock_no_select_bg));
        aodBaseClockView.setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.aod.aodclock.settings.style.-$$Lambda$ClockDigitalLayout$qJeLJi4Qh03XUg3J7B41EzBK5zo
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$initFirstImageSrc$0$ClockDigitalLayout(aodBaseClockView, view);
            }
        });
        int i = this.mCurrentPagerPosition;
        if (i == 0) {
            aodBaseClockView.setClockTab(this.mCurrentTabPosition);
            aodBaseClockView.setClockPager(this.mCurrentPagerPosition);
            aodBaseClockView.setClockType(0);
            aodBaseClockView.setClockPosition(0);
            if (this.mCurrentTabPosition == 1) {
                drawable = getResources().getDrawable(R.drawable.aod_clock_digital_little_bg_1);
            } else {
                drawable = getResources().getDrawable(R.drawable.aod_clock_dial_little_bg_1);
            }
            aodBaseClockView.setImageSrc(drawable);
            return;
        }
        if (i != 1) {
            return;
        }
        aodBaseClockView.setClockTab(this.mCurrentTabPosition);
        aodBaseClockView.setClockPager(this.mCurrentPagerPosition);
        aodBaseClockView.setClockType(0);
        aodBaseClockView.setClockPosition(this.mCurrentTabPosition == 1 ? 1 : 0);
        if (this.mCurrentTabPosition == 1) {
            drawable2 = getResources().getDrawable(R.drawable.aod_clock_horizontal_little_bg_1);
        } else {
            drawable2 = getResources().getDrawable(R.drawable.aod_clock_dial_little_bg_1);
        }
        aodBaseClockView.setImageSrc(drawable2);
    }

    public /* synthetic */ void lambda$initFirstImageSrc$0$ClockDigitalLayout(AodBaseClockView aodBaseClockView, View view) {
        MultiUserContentHelper.setSecureIntValue(this.mContext, AodConstants.AOD_PREVIEW_CLOCK_MODE, aodBaseClockView.getPreviewSetting());
    }

    private void initSecondImageSrc(final AodBaseClockView aodBaseClockView) {
        Drawable drawable;
        Drawable drawable2;
        if (aodBaseClockView == null) {
            return;
        }
        aodBaseClockView.setBackground(getResources().getDrawable(R.drawable.aod_clock_no_select_bg));
        aodBaseClockView.setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.aod.aodclock.settings.style.-$$Lambda$ClockDigitalLayout$dPD7tAx5Vka93NvZM0yMf8YJ7F8
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$initSecondImageSrc$1$ClockDigitalLayout(aodBaseClockView, view);
            }
        });
        int i = this.mCurrentPagerPosition;
        if (i == 0) {
            aodBaseClockView.setClockTab(this.mCurrentTabPosition);
            aodBaseClockView.setClockPager(this.mCurrentPagerPosition);
            aodBaseClockView.setClockType(this.mCurrentTabPosition == 1 ? 1 : 0);
            aodBaseClockView.setClockPosition(this.mCurrentTabPosition != 1 ? 1 : 0);
            if (this.mCurrentTabPosition == 1) {
                drawable = getResources().getDrawable(R.drawable.aod_clock_digital_little_bg_2);
            } else {
                drawable = getResources().getDrawable(R.drawable.aod_clock_dial_little_bg_2);
            }
            aodBaseClockView.setImageSrc(drawable);
            return;
        }
        if (i != 1) {
            return;
        }
        aodBaseClockView.setClockTab(this.mCurrentTabPosition);
        aodBaseClockView.setClockPager(this.mCurrentPagerPosition);
        aodBaseClockView.setClockType(this.mCurrentTabPosition == 1 ? 2 : 0);
        aodBaseClockView.setClockPosition(0);
        if (this.mCurrentTabPosition == 1) {
            drawable2 = getResources().getDrawable(R.drawable.aod_clock_horizontal_little_bg_2);
        } else {
            drawable2 = getResources().getDrawable(R.drawable.aod_clock_dial_little_bg_2);
        }
        aodBaseClockView.setImageSrc(drawable2);
    }

    public /* synthetic */ void lambda$initSecondImageSrc$1$ClockDigitalLayout(AodBaseClockView aodBaseClockView, View view) {
        MultiUserContentHelper.setSecureIntValue(this.mContext, AodConstants.AOD_PREVIEW_CLOCK_MODE, aodBaseClockView.getPreviewSetting());
    }

    private void initThirdImageSrc(final AodBaseClockView aodBaseClockView) {
        Drawable drawable;
        Drawable drawable2;
        if (aodBaseClockView == null) {
            return;
        }
        aodBaseClockView.setBackground(getResources().getDrawable(R.drawable.aod_clock_no_select_bg));
        aodBaseClockView.setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.aod.aodclock.settings.style.-$$Lambda$ClockDigitalLayout$fMk3INKOd8wXb5K_7lcG1QK9HJQ
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$initThirdImageSrc$2$ClockDigitalLayout(aodBaseClockView, view);
            }
        });
        int i = this.mCurrentPagerPosition;
        if (i == 0) {
            aodBaseClockView.setClockTab(this.mCurrentTabPosition);
            aodBaseClockView.setClockPager(this.mCurrentPagerPosition);
            aodBaseClockView.setClockType(this.mCurrentTabPosition == 1 ? 1 : 0);
            aodBaseClockView.setClockPosition(this.mCurrentTabPosition == 1 ? 1 : 2);
            if (this.mCurrentTabPosition == 1) {
                drawable = getResources().getDrawable(R.drawable.aod_clock_digital_little_bg_3);
            } else {
                drawable = getResources().getDrawable(R.drawable.aod_clock_dial_little_bg_3);
            }
            aodBaseClockView.setImageSrc(drawable);
            return;
        }
        if (i != 1) {
            return;
        }
        aodBaseClockView.setClockTab(this.mCurrentTabPosition);
        aodBaseClockView.setClockPager(this.mCurrentPagerPosition);
        aodBaseClockView.setClockType(this.mCurrentTabPosition != 1 ? 0 : 2);
        aodBaseClockView.setClockPosition(this.mCurrentTabPosition == 1 ? 1 : 0);
        if (this.mCurrentTabPosition == 1) {
            drawable2 = getResources().getDrawable(R.drawable.aod_clock_horizontal_little_bg_3);
        } else {
            drawable2 = getResources().getDrawable(R.drawable.aod_clock_dial_little_bg_3);
        }
        aodBaseClockView.setImageSrc(drawable2);
    }

    public /* synthetic */ void lambda$initThirdImageSrc$2$ClockDigitalLayout(AodBaseClockView aodBaseClockView, View view) {
        MultiUserContentHelper.setSecureIntValue(this.mContext, AodConstants.AOD_PREVIEW_CLOCK_MODE, aodBaseClockView.getPreviewSetting());
    }

    private void initFourthImageSrc(final AodBaseClockView aodBaseClockView) {
        Drawable drawable;
        Drawable drawable2;
        if (aodBaseClockView == null) {
            return;
        }
        aodBaseClockView.setBackground(getResources().getDrawable(R.drawable.aod_clock_no_select_bg));
        aodBaseClockView.setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.aod.aodclock.settings.style.-$$Lambda$ClockDigitalLayout$XXxzFrsE7ryVtXd666vc5agaTHs
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$initFourthImageSrc$3$ClockDigitalLayout(aodBaseClockView, view);
            }
        });
        int i = this.mCurrentPagerPosition;
        if (i == 0) {
            aodBaseClockView.setClockTab(this.mCurrentTabPosition);
            aodBaseClockView.setClockPager(this.mCurrentPagerPosition);
            aodBaseClockView.setClockType(this.mCurrentTabPosition == 1 ? 1 : 0);
            aodBaseClockView.setClockPosition(this.mCurrentTabPosition != 1 ? 3 : 2);
            if (this.mCurrentTabPosition == 1) {
                drawable = getResources().getDrawable(R.drawable.aod_clock_digital_little_bg_4);
            } else {
                drawable = getResources().getDrawable(R.drawable.aod_clock_dial_little_bg_4);
            }
            aodBaseClockView.setImageSrc(drawable);
            return;
        }
        if (i != 1) {
            return;
        }
        aodBaseClockView.setClockTab(this.mCurrentTabPosition);
        aodBaseClockView.setClockPager(this.mCurrentPagerPosition);
        aodBaseClockView.setClockType(this.mCurrentTabPosition == 1 ? 2 : 0);
        aodBaseClockView.setClockPosition(this.mCurrentTabPosition != 1 ? 0 : 2);
        if (this.mCurrentTabPosition == 1) {
            drawable2 = getResources().getDrawable(R.drawable.aod_clock_horizontal_little_bg_4);
        } else {
            drawable2 = getResources().getDrawable(R.drawable.aod_clock_dial_little_bg_4);
        }
        aodBaseClockView.setImageSrc(drawable2);
    }

    public /* synthetic */ void lambda$initFourthImageSrc$3$ClockDigitalLayout(AodBaseClockView aodBaseClockView, View view) {
        MultiUserContentHelper.setSecureIntValue(this.mContext, AodConstants.AOD_PREVIEW_CLOCK_MODE, aodBaseClockView.getPreviewSetting());
    }

    private void initFifthImageSrc(final AodBaseClockView aodBaseClockView) {
        Drawable drawable;
        Drawable drawable2;
        if (aodBaseClockView == null) {
            return;
        }
        aodBaseClockView.setBackground(getResources().getDrawable(R.drawable.aod_clock_no_select_bg));
        aodBaseClockView.setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.aod.aodclock.settings.style.-$$Lambda$ClockDigitalLayout$cKHLcoYFC5QFDzQy11b5sUyWYlE
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$initFifthImageSrc$4$ClockDigitalLayout(aodBaseClockView, view);
            }
        });
        int i = this.mCurrentPagerPosition;
        if (i == 0) {
            aodBaseClockView.setClockTab(this.mCurrentTabPosition);
            aodBaseClockView.setClockPager(this.mCurrentPagerPosition);
            aodBaseClockView.setClockType(this.mCurrentTabPosition == 1 ? 1 : 0);
            aodBaseClockView.setClockPosition(this.mCurrentTabPosition != 1 ? 4 : 3);
            if (this.mCurrentTabPosition == 1) {
                drawable = getResources().getDrawable(R.drawable.aod_clock_digital_little_bg_5);
            } else {
                drawable = getResources().getDrawable(R.drawable.aod_clock_dial_little_bg_5);
            }
            aodBaseClockView.setImageSrc(drawable);
            return;
        }
        if (i != 1) {
            return;
        }
        aodBaseClockView.setClockTab(this.mCurrentTabPosition);
        aodBaseClockView.setClockPager(this.mCurrentPagerPosition);
        aodBaseClockView.setClockType(this.mCurrentTabPosition == 1 ? 2 : 0);
        aodBaseClockView.setClockPosition(this.mCurrentTabPosition != 1 ? 2 : 3);
        if (this.mCurrentTabPosition == 1) {
            drawable2 = getResources().getDrawable(R.drawable.aod_clock_horizontal_little_bg_5);
        } else {
            drawable2 = getResources().getDrawable(R.drawable.aod_clock_dial_little_bg_5);
        }
        aodBaseClockView.setImageSrc(drawable2);
    }

    public /* synthetic */ void lambda$initFifthImageSrc$4$ClockDigitalLayout(AodBaseClockView aodBaseClockView, View view) {
        MultiUserContentHelper.setSecureIntValue(this.mContext, AodConstants.AOD_PREVIEW_CLOCK_MODE, aodBaseClockView.getPreviewSetting());
    }

    private void initSixthImageSrc(final AodBaseClockView aodBaseClockView) {
        Drawable drawable;
        Drawable drawable2;
        if (aodBaseClockView == null) {
            return;
        }
        aodBaseClockView.setBackground(getResources().getDrawable(R.drawable.aod_clock_no_select_bg));
        aodBaseClockView.setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.aod.aodclock.settings.style.-$$Lambda$ClockDigitalLayout$Xu4TtEdc_Ej3aMri4X5Hyvow0Bw
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$initSixthImageSrc$5$ClockDigitalLayout(aodBaseClockView, view);
            }
        });
        int i = this.mCurrentPagerPosition;
        if (i == 0) {
            aodBaseClockView.setClockTab(this.mCurrentTabPosition);
            aodBaseClockView.setClockPager(this.mCurrentPagerPosition);
            aodBaseClockView.setClockType(this.mCurrentTabPosition == 1 ? 1 : 0);
            aodBaseClockView.setClockPosition(this.mCurrentTabPosition != 1 ? 5 : 4);
            if (this.mCurrentTabPosition == 1) {
                drawable = getResources().getDrawable(R.drawable.aod_clock_digital_little_bg_6);
            } else {
                drawable = getResources().getDrawable(R.drawable.aod_clock_dial_little_bg_6);
            }
            aodBaseClockView.setImageSrc(drawable);
            return;
        }
        if (i != 1) {
            return;
        }
        aodBaseClockView.setClockTab(this.mCurrentTabPosition);
        aodBaseClockView.setClockPager(this.mCurrentPagerPosition);
        aodBaseClockView.setClockType(this.mCurrentTabPosition == 1 ? 2 : 0);
        aodBaseClockView.setClockPosition(this.mCurrentTabPosition != 1 ? 6 : 4);
        if (this.mCurrentTabPosition == 1) {
            drawable2 = getResources().getDrawable(R.drawable.aod_clock_horizontal_little_bg_6);
        } else {
            drawable2 = getResources().getDrawable(R.drawable.aod_clock_dial_little_bg_6);
        }
        aodBaseClockView.setImageSrc(drawable2);
    }

    public /* synthetic */ void lambda$initSixthImageSrc$5$ClockDigitalLayout(AodBaseClockView aodBaseClockView, View view) {
        MultiUserContentHelper.setSecureIntValue(this.mContext, AodConstants.AOD_PREVIEW_CLOCK_MODE, aodBaseClockView.getPreviewSetting());
    }

    public void clear() {
        ArrayList<AodBaseClockView> arrayList = this.mAodBaseClockViews;
        if (arrayList != null) {
            arrayList.clear();
        }
        removeAllViews();
    }
}
