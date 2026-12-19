package com.coloros.systemui.aod.aodclock.settings.clock;

import android.content.Context;
import android.content.Intent;
import android.database.ContentObserver;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.util.AttributeSet;
import android.view.View;
import android.widget.FrameLayout;
import com.android.systemui.R;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.constant.AodConstants;
import com.coloros.systemui.aod.aodclock.util.CommonUtils;
import com.coloros.systemui.aod.aodclock.widget.ClockStyleHorizontalOne;
import com.coloros.systemui.aod.aodclock.widget.ClockStyleHorizontalTwo;
import com.coloros.systemui.aod.aodclock.widget.ClockStyleVerticalOne;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.receiver.IReceiverListener;
import com.coloros.systemui.common.receiver.TimeReceiver;
import com.coloros.systemui.keyguard.util.KeyguardUtils;

/* JADX INFO: loaded from: classes2.dex */
public class PreviewClockLayout extends FrameLayout {
    private static final String TAG = "PreviewClockLayout";
    private View[] childArrays;
    private ContentObserver mAodClockModeObserver;
    private int mClockDigitalType;
    private int mClockMode;
    private int mClockPage;
    private int mClockPosition;
    private ClockStyleHorizontalOne mClockStyleHorizontalOne;
    private ClockStyleHorizontalTwo mClockStyleHorizontalTwo;
    private ClockStyleVerticalOne mClockStyleVerticalOne;
    private int mClockTab;
    private Context mContext;
    private PreviewDefaultClockView mDefaultClockView;
    private PreviewDialClockView mDialClockView;
    private int mDp190;
    private int mDp205;
    private final IReceiverListener mTimeListener;

    public /* synthetic */ void lambda$new$0$PreviewClockLayout(Context context, Intent intent) {
        post(new Runnable() { // from class: com.coloros.systemui.aod.aodclock.settings.clock.-$$Lambda$PreviewClockLayout$03QUN_Hd9ioxkU8A5k7Co1w8b6I
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.refreshTime();
            }
        });
    }

    public PreviewClockLayout(Context context) {
        this(context, null);
    }

    public PreviewClockLayout(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public PreviewClockLayout(Context context, AttributeSet attributeSet, int i) {
        super(KeyguardUtils.updateDisplayConfiguration(context), attributeSet, i);
        this.childArrays = new View[]{this.mDialClockView, this.mDefaultClockView, this.mClockStyleHorizontalOne, this.mClockStyleHorizontalTwo, this.mClockStyleVerticalOne};
        this.mTimeListener = new IReceiverListener() { // from class: com.coloros.systemui.aod.aodclock.settings.clock.-$$Lambda$PreviewClockLayout$lpG9U1t6SMcAHnCTbZmuprKgSHU
            @Override // com.coloros.systemui.common.receiver.IReceiverListener
            public final void onReceive(Context context2, Intent intent) {
                this.f$0.lambda$new$0$PreviewClockLayout(context2, intent);
            }
        };
        this.mAodClockModeObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.aod.aodclock.settings.clock.PreviewClockLayout.1
            @Override // android.database.ContentObserver
            public void onChange(boolean z) {
                PreviewClockLayout previewClockLayout = PreviewClockLayout.this;
                previewClockLayout.mClockMode = MultiUserContentHelper.getSecureIntValue(previewClockLayout.mContext, AodConstants.AOD_PREVIEW_CLOCK_MODE, 1000);
                PreviewClockLayout previewClockLayout2 = PreviewClockLayout.this;
                previewClockLayout2.initClockData(previewClockLayout2.mClockMode);
                PreviewClockLayout.this.showChildView();
            }
        };
        this.mContext = context;
        this.mClockMode = MultiUserContentHelper.getSecureIntValue(context, AodConstants.AOD_CLOCK_MODE, 1000);
        this.mDp190 = (int) CommonUtils.dpToPixels(getContext(), 190.0f);
        this.mDp205 = (int) CommonUtils.dpToPixels(getContext(), 205.0f);
        initClockData(this.mClockMode);
        showChildView();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initClockData(int i) {
        if (i / 1000 == 0) {
            i = 1000;
        }
        this.mClockTab = Integer.parseInt(String.valueOf(String.valueOf(i).charAt(0)));
        this.mClockPage = Integer.parseInt(String.valueOf(String.valueOf(i).charAt(1)));
        this.mClockDigitalType = Integer.parseInt(String.valueOf(String.valueOf(i).charAt(2)));
        this.mClockPosition = Integer.parseInt(String.valueOf(String.valueOf(i).charAt(3)));
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "initClockData: clockMode is " + i);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        MultiUserContentHelper.registerAsSecure(this.mContext, AodConstants.AOD_PREVIEW_CLOCK_MODE, true, this.mAodClockModeObserver);
        TimeReceiver.getInstance().addListener(this.mTimeListener);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        MultiUserContentHelper.unregister(this.mContext, this.mAodClockModeObserver);
        TimeReceiver.getInstance().removeListener(this.mTimeListener);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showChildView() {
        Drawable drawable;
        if (this.mClockTab == 2) {
            if (this.mDialClockView == null) {
                this.mDialClockView = new PreviewDialClockView(getContext());
                View[] viewArr = this.childArrays;
                PreviewDialClockView previewDialClockView = this.mDialClockView;
                viewArr[0] = previewDialClockView;
                int i = this.mDp190;
                addChildView(previewDialClockView, i, i);
            }
            switchChildVisiable(this.mDialClockView);
            this.mDialClockView.updateClock(this.mClockPosition, false);
            return;
        }
        int i2 = this.mClockDigitalType;
        if (i2 == 1) {
            if (this.mClockStyleVerticalOne == null) {
                this.mClockStyleVerticalOne = new ClockStyleVerticalOne(getContext());
                View[] viewArr2 = this.childArrays;
                ClockStyleVerticalOne clockStyleVerticalOne = this.mClockStyleVerticalOne;
                viewArr2[4] = clockStyleVerticalOne;
                addChildView(clockStyleVerticalOne, -1, this.mDp190);
            }
            switchChildVisiable(this.mClockStyleVerticalOne);
            this.mClockStyleVerticalOne.refreshTime(this.mClockMode);
            return;
        }
        if (i2 == 2) {
            if (this.mClockStyleHorizontalOne == null) {
                this.mClockStyleHorizontalOne = new ClockStyleHorizontalOne(getContext());
                View[] viewArr3 = this.childArrays;
                ClockStyleHorizontalOne clockStyleHorizontalOne = this.mClockStyleHorizontalOne;
                viewArr3[2] = clockStyleHorizontalOne;
                addChildView(clockStyleHorizontalOne, -1, this.mDp190);
            }
            switchChildVisiable(this.mClockStyleHorizontalOne);
            this.mClockStyleHorizontalOne.refreshTime(this.mClockMode);
            return;
        }
        if (i2 == 3) {
            if (this.mClockStyleHorizontalTwo == null) {
                this.mClockStyleHorizontalTwo = new ClockStyleHorizontalTwo(getContext());
                View[] viewArr4 = this.childArrays;
                ClockStyleHorizontalTwo clockStyleHorizontalTwo = this.mClockStyleHorizontalTwo;
                viewArr4[3] = clockStyleHorizontalTwo;
                addChildView(clockStyleHorizontalTwo, -1, this.mDp205);
            }
            switchChildVisiable(this.mClockStyleHorizontalTwo);
            this.mClockStyleHorizontalTwo.refreshTime(this.mClockMode);
            return;
        }
        if (this.mDefaultClockView == null) {
            this.mDefaultClockView = new PreviewDefaultClockView(getContext());
            View[] viewArr5 = this.childArrays;
            PreviewDefaultClockView previewDefaultClockView = this.mDefaultClockView;
            viewArr5[1] = previewDefaultClockView;
            int i3 = this.mDp190;
            addChildView(previewDefaultClockView, i3, i3);
        }
        switchChildVisiable(this.mDefaultClockView);
        if (this.mClockPage == 1) {
            drawable = getResources().getDrawable(R.drawable.aod_clock_horizontal_bg_1);
        } else {
            drawable = getResources().getDrawable(R.drawable.aod_clock_digital_bg_1);
        }
        setBackground(drawable);
        this.mDefaultClockView.updateTime(this.mClockPage == 1);
    }

    private void switchChildVisiable(View view) {
        int i = 0;
        while (true) {
            View[] viewArr = this.childArrays;
            if (i >= viewArr.length) {
                return;
            }
            View view2 = viewArr[i];
            if (view2 != null) {
                view2.setVisibility(view2 == view ? 0 : 8);
            }
            i++;
        }
    }

    private void addChildView(View view, int i, int i2) {
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(i, i2);
        layoutParams.gravity = 1;
        addView(view, layoutParams);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshTime() {
        int secureIntValue = MultiUserContentHelper.getSecureIntValue(this.mContext, AodConstants.AOD_PREVIEW_CLOCK_MODE, 1000);
        if (this.mClockTab == 1) {
            int i = this.mClockDigitalType;
            if (i == 1) {
                this.mClockStyleVerticalOne.refreshTime(secureIntValue);
            } else if (i == 2) {
                this.mClockStyleHorizontalOne.refreshTime(secureIntValue);
            } else if (i == 3) {
                this.mClockStyleHorizontalTwo.refreshTime(secureIntValue);
            }
        }
    }

    public void refreshVerticalPreview() {
        PreviewDefaultClockView previewDefaultClockView = this.mDefaultClockView;
        if (previewDefaultClockView != null) {
            previewDefaultClockView.refreshTimeByHourFormat();
        }
        ClockStyleVerticalOne clockStyleVerticalOne = this.mClockStyleVerticalOne;
        if (clockStyleVerticalOne != null) {
            clockStyleVerticalOne.refreshTimeByHourFormat();
        }
        ClockStyleHorizontalOne clockStyleHorizontalOne = this.mClockStyleHorizontalOne;
        if (clockStyleHorizontalOne != null) {
            clockStyleHorizontalOne.refreshTimeByHourFormat();
        }
    }

    public void clear() {
        PreviewDialClockView previewDialClockView = this.mDialClockView;
        if (previewDialClockView != null) {
            previewDialClockView.clear();
        }
        ClockStyleHorizontalOne clockStyleHorizontalOne = this.mClockStyleHorizontalOne;
        if (clockStyleHorizontalOne != null) {
            clockStyleHorizontalOne.clear();
        }
        ClockStyleVerticalOne clockStyleVerticalOne = this.mClockStyleVerticalOne;
        if (clockStyleVerticalOne != null) {
            clockStyleVerticalOne.clear();
        }
    }
}
