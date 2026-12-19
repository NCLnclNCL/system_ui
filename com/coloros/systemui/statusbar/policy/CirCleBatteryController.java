package com.coloros.systemui.statusbar.policy;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.provider.Settings;
import android.view.View;
import android.view.ViewStub;
import com.android.systemui.R;
import com.android.systemui.statusbar.phone.PhoneStatusBarView;
import com.android.systemui.statusbar.phone.StatusBarWindowView;
import com.color.compat.provider.ColorSettings;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.multiluser.IMultiUserListener;
import com.coloros.systemui.common.multiluser.MultiUserManager;
import com.coloros.systemui.common.receiver.DragStateReceiver;
import com.coloros.systemui.common.receiver.IReceiverListener;
import com.coloros.systemui.common.statusbar.feature.StatusBarFeatureOption;
import com.coloros.systemui.common.util.StatusBarUtils;
import com.coloros.systemui.statusbar.observer.BatteryEstimatesLastUpdateTimeObserver;
import com.coloros.systemui.statusbar.observer.CircleBatteryShowObserver;
import com.coloros.systemui.statusbar.observer.PowerPercentObserver;
import com.coloros.systemui.statusbar.widget.CircleBatteryView;
import com.coloros.systemui.statusbar.widget.OppoBatteryMeterView;
import com.coloros.systemui.statusbar.widget.OppoClock;

/* JADX INFO: loaded from: classes2.dex */
public class CirCleBatteryController {
    private static final int CIRCLE_HIDE = 0;
    private static final int CIRCLE_SHOW = 1;
    private static final String TAG = "CirCleBatteryController";
    private static final int TYPE_HIDE_SHOW_BATTERY_PERCENT = 0;
    private static final int TYPE_SHOW_BATTERY_PERCENT_IN = 1;
    private static volatile CirCleBatteryController sInstance;
    private boolean mBatterPercentShow;
    private CircleBatteryView.BatteryChangeListener mBatteryChangeListener;
    private View mCenterClock;
    private View mCirCleBatteryLayout;
    private CircleBatteryView mCircleBatteryView;
    private Context mContext;
    private boolean mHeadsUpShow;
    private boolean mIsCircleBatterySwitchOn;
    private boolean mIsFromDisable;
    private boolean mIsHighlightShow;
    private boolean mIsLastCircleBatterySwitchOn;
    private boolean mIsSmallScreen;
    private OppoBatteryMeterView mNormalBattery;
    private OppoClock mNormalClock;
    private int mOrientation = 1;
    IMultiUserListener mMultiUserListener = new IMultiUserListener() { // from class: com.coloros.systemui.statusbar.policy.CirCleBatteryController.1
        @Override // com.coloros.systemui.common.multiluser.IMultiUserListener
        public void onSwitched(int i) {
            CirCleBatteryController.this.updateCircleBatterySwitch();
        }
    };
    IReceiverListener mDragStateReceiver = new IReceiverListener() { // from class: com.coloros.systemui.statusbar.policy.-$$Lambda$CirCleBatteryController$6FR8HjpPpL8CIcnuenHLuznBR6s
        @Override // com.coloros.systemui.common.receiver.IReceiverListener
        public final void onReceive(Context context, Intent intent) {
            this.f$0.lambda$new$0$CirCleBatteryController(context, intent);
        }
    };
    private PowerPercentObserver mPowerPercentObserver = new PowerPercentObserver() { // from class: com.coloros.systemui.statusbar.policy.CirCleBatteryController.2
        @Override // com.coloros.systemui.common.observer.AbstractObserver
        protected void onChange(boolean z) {
            super.onChange(z);
            CirCleBatteryController.this.updateBatterPercentVisible();
        }
    };
    private BatteryEstimatesLastUpdateTimeObserver mBatteryEstimatesLastUpdateTimeObserver = new BatteryEstimatesLastUpdateTimeObserver() { // from class: com.coloros.systemui.statusbar.policy.CirCleBatteryController.3
        @Override // com.coloros.systemui.common.observer.AbstractObserver
        protected void onChange(boolean z) {
            super.onChange(z);
            CirCleBatteryController.this.updateBatterPercentVisible();
        }
    };
    CircleBatteryShowObserver mCircleBatterSwitchObserver = new CircleBatteryShowObserver() { // from class: com.coloros.systemui.statusbar.policy.CirCleBatteryController.4
        @Override // com.coloros.systemui.common.observer.AbstractObserver
        protected void onChange(boolean z) {
            super.onChange(z);
            CirCleBatteryController.this.updateCircleBatterySwitch();
        }
    };

    private void updateListener() {
    }

    public static CirCleBatteryController getInstance(Context context) {
        if (sInstance == null) {
            synchronized (CirCleBatteryController.class) {
                if (sInstance == null) {
                    sInstance = new CirCleBatteryController(context);
                }
            }
        }
        return sInstance;
    }

    public /* synthetic */ void lambda$new$0$CirCleBatteryController(Context context, Intent intent) {
        String action = intent.getAction();
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "mDragStateReceiver: action = " + action);
        if (action.equals(DragStateReceiver.EXIT_DRAG_WINDOW_ACTION)) {
            setCircleBatteryViewVisibleBySmallWindow(true);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateBatterPercentVisible() {
        boolean z = Settings.System.getIntForUser(this.mContext.getContentResolver(), ColorSettings.System.DISPLAY_POWER_PERCENT, 0, ActivityManager.getCurrentUser()) == 1;
        this.mBatterPercentShow = z;
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateBatterPercentVisible: mBatterPercentShow = " + this.mBatterPercentShow + " mHeadsUpShow = " + this.mHeadsUpShow);
        setCircleBatteryPercentVisible(z);
    }

    public void setBatteryChangeListener(CircleBatteryView.BatteryChangeListener batteryChangeListener) {
        CircleBatteryView.BatteryChangeListener batteryChangeListener2;
        this.mBatteryChangeListener = batteryChangeListener;
        CircleBatteryView circleBatteryView = this.mCircleBatteryView;
        if (circleBatteryView == null || (batteryChangeListener2 = this.mBatteryChangeListener) == null) {
            return;
        }
        circleBatteryView.setBatteryChangeListener(batteryChangeListener2);
    }

    public void removeBatterChangeListener(CircleBatteryView.BatteryChangeListener batteryChangeListener) {
        if (batteryChangeListener == this.mBatteryChangeListener) {
            CircleBatteryView circleBatteryView = this.mCircleBatteryView;
            if (circleBatteryView != null) {
                circleBatteryView.removeBatterChangeListener(batteryChangeListener);
            }
            this.mBatteryChangeListener = null;
        }
    }

    public boolean setClockVisibleByDisable(boolean z) {
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "setClockVisibleByDisable: visible = " + z + " mIsCircleBatterySwitchOn = " + this.mIsCircleBatterySwitchOn);
        if (!this.mIsCircleBatterySwitchOn) {
            View view = this.mCenterClock;
            if (view == null) {
                return false;
            }
            view.setVisibility(8);
            return false;
        }
        this.mIsFromDisable = true;
        return setCenterClockVisible(z);
    }

    public void setCircleBatteryViewVisibleBySmallWindow(boolean z) {
        this.mIsSmallScreen = !z;
        if (this.mIsCircleBatterySwitchOn) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "setCircleBatteryViewVisibleBySmallWindow: visible = " + z);
            updateVisibility(z);
        }
    }

    public void updateCircleProgressAnimation(boolean z) {
        CircleBatteryView circleBatteryView = this.mCircleBatteryView;
        if (circleBatteryView != null) {
            circleBatteryView.updateCircleProgressAnimation(z);
        }
    }

    public boolean setCircleBatteryVisibleByHeadsUp(boolean z) {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "setCircleBatteryVisibleByHeadsUp: visible = " + z + " mIsCircleBatterySwitchOn = " + this.mIsCircleBatterySwitchOn);
        this.mHeadsUpShow = z ^ true;
        if (!this.mIsCircleBatterySwitchOn) {
            return false;
        }
        setCirCleBatterChargeVisible(z);
        setCircleBatteryPercentVisible(z);
        setCenterClockVisible(z);
        return true;
    }

    public int getCircleBatteryRight() {
        View view = this.mCirCleBatteryLayout;
        if (view == null || view.getVisibility() != 0) {
            return -1;
        }
        return this.mCirCleBatteryLayout.findViewById(R.id.status_bar_circle_baterry).getRight();
    }

    public boolean isLeftHole() {
        CircleBatteryView circleBatteryView = this.mCircleBatteryView;
        if (circleBatteryView != null) {
            return circleBatteryView.isLeftHole();
        }
        return true;
    }

    public int getCircleBatteryLeft() {
        View view = this.mCirCleBatteryLayout;
        if (view == null || view.getVisibility() != 0) {
            return -1;
        }
        return this.mCirCleBatteryLayout.findViewById(R.id.status_bar_circle_baterry).getLeft();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateCircleBatterySwitch() {
        boolean z = Settings.System.getIntForUser(this.mContext.getContentResolver(), CircleBatteryShowObserver.KEY_DISPLAY_RING_POWER, 0, ActivityManager.getCurrentUser()) == 1;
        if (z != this.mIsCircleBatterySwitchOn) {
            int i = this.mContext.getResources().getConfiguration().orientation;
            this.mIsCircleBatterySwitchOn = z;
            updateVisibility(this.mIsCircleBatterySwitchOn && !this.mIsSmallScreen && i == 1);
            updateListener();
        }
    }

    private void notifyBatteryLayoutChange() {
        CircleBatteryView circleBatteryView = this.mCircleBatteryView;
        if (circleBatteryView != null) {
            circleBatteryView.post(new Runnable() { // from class: com.coloros.systemui.statusbar.policy.-$$Lambda$CirCleBatteryController$0ezo3JnOKw_YqgFkBPinYdfJXnA
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$notifyBatteryLayoutChange$1$CirCleBatteryController();
                }
            });
        }
    }

    public /* synthetic */ void lambda$notifyBatteryLayoutChange$1$CirCleBatteryController() {
        this.mBatteryChangeListener.onBatteryVisibilityChanged();
    }

    private void updateVisibility(boolean z) {
        if (this.mCirCleBatteryLayout == null) {
            return;
        }
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "updateVisibility: show = " + z + " mIsCircleBatterySwitchOn = " + this.mIsCircleBatterySwitchOn);
        if (z && this.mIsCircleBatterySwitchOn) {
            this.mCirCleBatteryLayout.setVisibility(0);
            this.mIsFromDisable = false;
            setCenterClockVisible(true);
            setCirCleBatterChargeVisible(true);
            setCircleBatteryPercentVisible(true);
            setNormalBatteryVisible(false);
        } else {
            this.mCirCleBatteryLayout.setVisibility(8);
            this.mIsFromDisable = false;
            setCenterClockVisible(false);
            setCirCleBatterChargeVisible(false);
            setCircleBatteryPercentVisible(false);
            setNormalBatteryVisible(true);
        }
        this.mIsLastCircleBatterySwitchOn = this.mIsCircleBatterySwitchOn;
        notifyBatteryLayoutChange();
    }

    private CirCleBatteryController(Context context) {
        this.mContext = context;
        if (StatusBarFeatureOption.isCircleBatteryView()) {
            this.mCircleBatterSwitchObserver.registerForUserSwitch(this.mContext.getApplicationContext(), -1, false);
            MultiUserManager.getInstance().addListener(this.mMultiUserListener);
            DragStateReceiver.getInstance().addListener(this.mDragStateReceiver);
            this.mPowerPercentObserver.registerForUserSwitch(this.mContext, -1, false);
            this.mBatteryEstimatesLastUpdateTimeObserver.registerForUserSwitch(this.mContext, -1, false);
        }
    }

    public void setCircleBatteryPercentVisible(boolean z) {
        if (this.mCircleBatteryView == null) {
            return;
        }
        int i = this.mContext.getResources().getConfiguration().orientation;
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "setCircleBatteryPercentVisible: visible = " + z + " mIsCircleBatterySwitchOn = " + this.mIsCircleBatterySwitchOn + " orientation = " + i + " mHeadsUpShow = " + this.mHeadsUpShow + " mIsSmallScreen = " + this.mIsSmallScreen);
        if (this.mIsCircleBatterySwitchOn && this.mBatterPercentShow && z && i == 1 && !this.mIsSmallScreen && !this.mHeadsUpShow) {
            this.mCircleBatteryView.setCircleBatteryPercentVisible(0);
        } else {
            this.mCircleBatteryView.setCircleBatteryPercentVisible(8);
        }
    }

    public void setCirCleBatterChargeVisible(boolean z) {
        if (this.mCircleBatteryView == null) {
            return;
        }
        int i = this.mContext.getResources().getConfiguration().orientation;
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "setCirCleBatterChargeVisible: visible = " + z + " mIsCircleBatterySwitchOn = " + this.mIsCircleBatterySwitchOn + " orientation = " + i + " mHeadsUpShow = " + this.mHeadsUpShow + " mIsSmallScreen = " + this.mIsSmallScreen);
        if (this.mIsCircleBatterySwitchOn && z && this.mCircleBatteryView.isCharging() && i == 1 && !this.mIsSmallScreen && !this.mHeadsUpShow) {
            this.mCircleBatteryView.setCircleBatterChargeVisible(0);
        } else {
            this.mCircleBatteryView.setCircleBatterChargeVisible(8);
        }
    }

    public boolean setCenterClockVisible(boolean z) {
        if (this.mCircleBatteryView == null) {
            return false;
        }
        int i = this.mContext.getResources().getConfiguration().orientation;
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "setCenterClockVisible: mIsCircleBatterySwitchOn = " + this.mIsCircleBatterySwitchOn + " orientation = " + i + " mIsSmallScreen = " + this.mIsSmallScreen + " visible = " + z + " mIsFromDisable = " + this.mIsFromDisable);
        if (this.mIsCircleBatterySwitchOn && i == 1 && !this.mIsSmallScreen && z && !this.mHeadsUpShow) {
            this.mCenterClock.setVisibility(0);
            this.mNormalClock.setVisibility(8);
            return true;
        }
        this.mCenterClock.setVisibility(8);
        if (!this.mHeadsUpShow && !this.mIsFromDisable) {
            this.mNormalClock.setVisibility(0);
            this.mNormalClock.setAlpha(1.0f);
        }
        return false;
    }

    public boolean setCircleBatteryVisibleByHighlight(boolean z) {
        if (!this.mIsCircleBatterySwitchOn || this.mCircleBatteryView == null) {
            return false;
        }
        this.mIsHighlightShow = !z;
        setNormalBatteryVisible(z);
        return true;
    }

    public boolean setNormalBatteryVisible(boolean z) {
        if (this.mNormalBattery == null) {
            return false;
        }
        int i = this.mContext.getResources().getConfiguration().orientation;
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "setNormalBatteryVisible: visible = " + z + " orientation = " + i + " mIsCircleBatterySwitchOn = " + this.mIsCircleBatterySwitchOn + " mIsSmallScreen = " + this.mIsSmallScreen + " mIsHighlightShow = " + this.mIsHighlightShow);
        if ((!this.mIsCircleBatterySwitchOn || i == 2 || this.mIsSmallScreen) && z && !this.mIsHighlightShow) {
            this.mNormalBattery.setVisibility(0);
            return true;
        }
        this.mNormalBattery.setVisibility(8);
        return true;
    }

    public void changeDisplayColor(Rect rect, float f, int i) {
        CircleBatteryView circleBatteryView = this.mCircleBatteryView;
        if (circleBatteryView != null) {
            circleBatteryView.changeDisplayColor(rect, f, i, false);
        }
    }

    public void setDisplayColorInQS() {
        CircleBatteryView circleBatteryView = this.mCircleBatteryView;
        if (circleBatteryView == null || !this.mIsCircleBatterySwitchOn) {
            return;
        }
        circleBatteryView.changeDisplayColor(new Rect(0, 0, 0, 0), StatusBarUtils.isDarkColor(this.mContext, R.color.status_bar_qs_container_bg) ? 0.0f : 1.0f, this.mContext.getColor(R.color.status_bar_qs_battery_percent_text_color), true);
    }

    public void resetDisplayColor() {
        CircleBatteryView circleBatteryView = this.mCircleBatteryView;
        if (circleBatteryView == null || !this.mIsCircleBatterySwitchOn) {
            return;
        }
        circleBatteryView.resetDisplayColor();
    }

    public void onConfigurationChange(Configuration configuration) {
        if (configuration.orientation == this.mOrientation || !this.mIsCircleBatterySwitchOn) {
            return;
        }
        this.mOrientation = configuration.orientation;
        updateVisibility(this.mOrientation == 1 && !this.mIsSmallScreen);
    }

    public void setUpCircleBatteryView(StatusBarWindowView statusBarWindowView, PhoneStatusBarView phoneStatusBarView) {
        boolean z = false;
        if (this.mCirCleBatteryLayout == null) {
            this.mCirCleBatteryLayout = ((ViewStub) statusBarWindowView.findViewById(R.id.status_bar_circle_baterry)).inflate();
            this.mCirCleBatteryLayout.setLayoutDirection(0);
            this.mCircleBatteryView = (CircleBatteryView) this.mCirCleBatteryLayout.findViewById(R.id.status_bar_circle_baterry);
        }
        this.mNormalClock = (OppoClock) phoneStatusBarView.findViewById(R.id.clock);
        this.mNormalBattery = (OppoBatteryMeterView) phoneStatusBarView.findViewById(R.id.battery);
        this.mCenterClock = phoneStatusBarView.findViewById(R.id.center_clock);
        if (this.mIsCircleBatterySwitchOn && !this.mIsSmallScreen) {
            z = true;
        }
        updateVisibility(z);
        if (!this.mIsCircleBatterySwitchOn || this.mContext.getResources().getConfiguration().orientation != 1) {
            this.mCirCleBatteryLayout.setVisibility(8);
        }
        CircleBatteryView.BatteryChangeListener batteryChangeListener = this.mBatteryChangeListener;
        if (batteryChangeListener != null) {
            this.mCircleBatteryView.setBatteryChangeListener(batteryChangeListener);
        }
    }

    public void setQsListening(boolean z) {
        CircleBatteryView circleBatteryView = this.mCircleBatteryView;
        if (circleBatteryView == null || this.mIsSmallScreen) {
            return;
        }
        circleBatteryView.setQsListening(z);
    }
}
