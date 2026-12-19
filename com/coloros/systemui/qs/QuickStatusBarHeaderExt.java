package com.coloros.systemui.qs;

import android.annotation.SuppressLint;
import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.util.StatsLog;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.appops.AppOpsController;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.qs.QSTileHost;
import com.android.systemui.qs.QuickStatusBarHeader;
import com.android.systemui.qs.TouchAnimator;
import com.android.systemui.statusbar.policy.LocationController;
import com.color.compat.provider.ColorSettings;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.ResourceUtil;
import com.coloros.common.util.Util;
import com.coloros.systemui.common.receiver.DragStateReceiver;
import com.coloros.systemui.common.receiver.IReceiverListener;
import com.coloros.systemui.common.statusbar.feature.StatusBarFeatureOption;
import com.coloros.systemui.gesture.sidegesture.ColorSideGestureConfiguration;
import com.coloros.systemui.qs.privacy.OngoingPrivacyChip;
import com.coloros.systemui.qs.privacy.PrivacyItem;
import com.coloros.systemui.qs.privacy.PrivacyItemController;
import com.coloros.systemui.qs.privacy.PrivacyType;
import com.coloros.systemui.qs.widget.ColorQSBatteryPercentView;
import com.coloros.systemui.qs.widget.ColorQuickQSStatusBarContainer;
import com.coloros.systemui.statusbar.observer.CircleBatteryShowObserver;
import com.coloros.systemui.statusbar.observer.PowerPercentObserver;
import com.coloros.systemui.statusbar.utils.StatusBarUtils;
import com.coloros.systemui.statusbar.widget.ColorClock;
import com.coloros.systemui.statusbar.widget.OppoBatteryMeterView;
import com.coloros.systemui.statusbar.widget.SignalClusterView;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.jetbrains.annotations.NotNull;

/* JADX INFO: loaded from: classes2.dex */
public class QuickStatusBarHeaderExt implements View.OnClickListener {
    private static final String ACTION_CLOCK = "com.oppo.alarmclock.AlarmClock";
    private static final float CLOCK_ANIMATOR_DELAY = 0.6f;
    private static final String TAG = "QuickStatusBarHeaderExt";
    private static final float UPDATE_CLOCK_LOCATION_FRACTION = 0.6f;

    @SuppressLint({"StaticFieldLeak"})
    private static volatile QuickStatusBarHeaderExt sInstance;
    private OppoBatteryMeterView mBatteryMeterView;
    private boolean mBatteryPercentShow;
    private ColorQSBatteryPercentView mBatteryPercentView;
    private TouchAnimator mClockAlphaAnimator;
    private ColorClock mClockView;
    private Context mContext;
    private boolean mExpanded;
    private float mExpansionAmount;
    private QSTileHost mHost;
    private boolean mIsCircleBatteryShow;
    private boolean mIsCustomizer;
    private boolean mIsSmallScreenMode;
    private int mLastOrientation;
    private int mLayoutDirection;
    private boolean mListening;
    private boolean mLocationEnabled;
    private boolean mNeedUpdateSafeInsets;
    private OngoingPrivacyChip mPrivacyChip;
    private LinearLayout mPrivacyChipContainer;
    private PrivacyItemController mPrivacyItemController;
    private ColorQuickQSStatusBarContainer mQuickQsStatusIcons;
    private SignalClusterView mSignalClusterView;
    private final LocationCallback mLocationCallback = new LocationCallback();
    private boolean mPrivacyChipLogged = false;
    private IReceiverListener mDragStateReceiver = new IReceiverListener() { // from class: com.coloros.systemui.qs.-$$Lambda$QuickStatusBarHeaderExt$cvqmyEDVwCqz1eBCmA-4m_eYhJ0
        @Override // com.coloros.systemui.common.receiver.IReceiverListener
        public final void onReceive(Context context, Intent intent) {
            this.f$0.lambda$new$0$QuickStatusBarHeaderExt(context, intent);
        }
    };
    private PrivacyItemController.Callback mPICCallback = new PrivacyItemController.Callback() { // from class: com.coloros.systemui.qs.QuickStatusBarHeaderExt.1
        @Override // com.coloros.systemui.qs.privacy.PrivacyItemController.Callback
        public void privacyChanged(@NotNull List<PrivacyItem> list) {
            ArrayList arrayList = new ArrayList(list);
            Iterator it = arrayList.iterator();
            while (it.hasNext()) {
                if (((PrivacyItem) it.next()).getPrivacyType() == PrivacyType.TYPE_LOCATION && (!QuickStatusBarHeaderExt.this.mLocationEnabled || !QuickStatusBarHeaderExt.this.mLocationController.isLocationActive())) {
                    it.remove();
                }
            }
            QuickStatusBarHeaderExt.this.mPrivacyChip.setPrivacyList(arrayList);
            QuickStatusBarHeaderExt.this.setChipVisibility(!arrayList.isEmpty());
        }
    };
    private CircleBatteryShowObserver mCircleBatterSwitchObserver = new CircleBatteryShowObserver() { // from class: com.coloros.systemui.qs.QuickStatusBarHeaderExt.2
        @Override // com.coloros.systemui.common.observer.AbstractObserver
        protected void onChange(boolean z) {
            super.onChange(z);
            boolean z2 = Settings.System.getIntForUser(QuickStatusBarHeaderExt.this.mContext.getContentResolver(), CircleBatteryShowObserver.KEY_DISPLAY_RING_POWER, 0, ActivityManager.getCurrentUser()) == 1;
            if (z2 != QuickStatusBarHeaderExt.this.mIsCircleBatteryShow) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "mCircleBatterSwitchObserver onChange mIsCircleBatteryShow: " + QuickStatusBarHeaderExt.this.mIsCircleBatteryShow);
                QuickStatusBarHeaderExt.this.mIsCircleBatteryShow = z2;
                QuickStatusBarHeaderExt.this.updateBatteryMeterVisibility();
                QuickStatusBarHeaderExt.this.updatePercentViewVisibility();
                QuickStatusBarHeaderExt quickStatusBarHeaderExt = QuickStatusBarHeaderExt.this;
                quickStatusBarHeaderExt.setQuickQsStatusIconsParams(quickStatusBarHeaderExt.mQuickQsStatusIcons);
                QuickStatusBarHeaderExt quickStatusBarHeaderExt2 = QuickStatusBarHeaderExt.this;
                quickStatusBarHeaderExt2.updateClockLocation(quickStatusBarHeaderExt2.mIsCircleBatteryShow);
            }
        }
    };
    private PowerPercentObserver mPowerPercentObserver = new PowerPercentObserver() { // from class: com.coloros.systemui.qs.QuickStatusBarHeaderExt.3
        @Override // com.coloros.systemui.common.observer.AbstractObserver
        protected void onChange(boolean z) {
            super.onChange(z);
            QuickStatusBarHeaderExt quickStatusBarHeaderExt = QuickStatusBarHeaderExt.this;
            quickStatusBarHeaderExt.mBatteryPercentShow = Settings.System.getIntForUser(quickStatusBarHeaderExt.mContext.getContentResolver(), ColorSettings.System.DISPLAY_POWER_PERCENT, 0, ActivityManager.getCurrentUser()) == 1;
            LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "mPowerPercentObserver onChange mBatteryPercentShow: " + QuickStatusBarHeaderExt.this.mBatteryPercentShow);
            QuickStatusBarHeaderExt.this.updatePercentViewVisibility();
            QuickStatusBarHeaderExt quickStatusBarHeaderExt2 = QuickStatusBarHeaderExt.this;
            quickStatusBarHeaderExt2.updateClockLocation(quickStatusBarHeaderExt2.mBatteryPercentShow);
        }
    };
    private ActivityStarter mActivityStarter = (ActivityStarter) Dependency.get(ActivityStarter.class);
    private LocationController mLocationController = (LocationController) Dependency.get(LocationController.class);

    private QuickStatusBarHeaderExt(Context context) {
        this.mContext = context;
        this.mPrivacyItemController = new PrivacyItemController(context, (AppOpsController) Dependency.get(AppOpsController.class), (Handler) Dependency.get(Dependency.MAIN_HANDLER), (Looper) Dependency.get(Dependency.QS_BG_LOOPER));
        if (StatusBarFeatureOption.isCircleBatteryView()) {
            this.mCircleBatterSwitchObserver.registerForUserSwitch(this.mContext, -1, false);
            this.mBatteryPercentShow = Settings.System.getIntForUser(this.mContext.getContentResolver(), ColorSettings.System.DISPLAY_POWER_PERCENT, 0, ActivityManager.getCurrentUser()) == 1;
            this.mPowerPercentObserver.registerForUserSwitch(this.mContext, -1, false);
        }
    }

    public static QuickStatusBarHeaderExt getInstance(Context context) {
        if (sInstance == null) {
            synchronized (QuickStatusBarHeaderExt.class) {
                if (sInstance == null) {
                    sInstance = new QuickStatusBarHeaderExt(context);
                }
            }
        }
        return sInstance;
    }

    public void initQuickStatusBarHeaderExt(QuickStatusBarHeader quickStatusBarHeader) {
        this.mSignalClusterView = (SignalClusterView) quickStatusBarHeader.findViewById(R.id.qs_signal_cluster);
        this.mSignalClusterView.setIsNotQSChild(false);
        this.mBatteryMeterView = (OppoBatteryMeterView) quickStatusBarHeader.findViewById(R.id.batteryRemainingIcon);
        this.mBatteryMeterView.setIgnoreTunerUpdates(true);
        this.mPrivacyChip = (OngoingPrivacyChip) quickStatusBarHeader.findViewById(R.id.privacy_chip);
        this.mPrivacyChipContainer = (LinearLayout) this.mPrivacyChip.findViewById(R.id.icons_container);
        this.mPrivacyChipContainer.setOnClickListener(this);
        this.mQuickQsStatusIcons = (ColorQuickQSStatusBarContainer) quickStatusBarHeader.findViewById(R.id.quick_qs_status_icons);
        this.mBatteryPercentView = (ColorQSBatteryPercentView) quickStatusBarHeader.findViewById(R.id.qs_battery_percent);
        this.mClockView = (ColorClock) quickStatusBarHeader.findViewById(R.id.clock);
        this.mClockView.setOnClickListener(this);
        this.mLayoutDirection = quickStatusBarHeader.getLayoutDirection();
    }

    public void setHeaderLayoutDirection(int i) {
        this.mLayoutDirection = i;
    }

    public int getHeaderLayoutDirection() {
        return this.mLayoutDirection;
    }

    public void applyStatusBarIconDarkness(Rect rect, float f, int i) {
        this.mBatteryMeterView.onDarkChanged(rect, f, i);
        this.mSignalClusterView.onDarkChanged(rect, f, i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setQuickQsStatusIconsParams(View view) {
        int dimensionPixelSize;
        if (view != null) {
            RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) view.getLayoutParams();
            if (!this.mNeedUpdateSafeInsets || Util.isLandscape(this.mContext)) {
                dimensionPixelSize = this.mContext.getResources().getDimensionPixelSize(R.dimen.qs_header_margin_top);
            } else if (this.mIsCircleBatteryShow) {
                dimensionPixelSize = this.mContext.getResources().getDimensionPixelSize(R.dimen.qs_header_hole_margin_top) + this.mContext.getResources().getDimensionPixelSize(R.dimen.circle_power_progress_width);
            } else {
                dimensionPixelSize = this.mContext.getResources().getDimensionPixelSize(R.dimen.qs_header_hole_margin_top);
            }
            layoutParams.topMargin = dimensionPixelSize;
            view.setLayoutParams(layoutParams);
        }
    }

    public void setNeedUpdateSafeInsets(boolean z) {
        this.mNeedUpdateSafeInsets = z;
    }

    public void updateResources(View view, View view2, boolean z) {
        updateClockAlphaAnimator();
        updatePercentViewVisibility();
        setQuickQsStatusIconsParams(view);
        updateQuickHeaderLayout(view2, z);
        updateBatteryMeterVisibility();
        updateClockLocation(!Util.isLandscape(this.mContext));
    }

    public void onConfigurationChanged(Configuration configuration) {
        if (configuration.orientation != this.mLastOrientation) {
            this.mLastOrientation = configuration.orientation;
            setPosition(this.mExpansionAmount);
            updateClockViewStatus();
            updatePercentViewLayout();
        }
    }

    public void setPosition(float f) {
        this.mExpansionAmount = f;
        TouchAnimator touchAnimator = this.mClockAlphaAnimator;
        if (touchAnimator != null) {
            touchAnimator.setPosition(f);
        }
        updateClockLocation(f < 0.6f);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateClockLocation(boolean z) {
        if (this.mQuickQsStatusIcons != null) {
            LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "updateClockLocation isCenter: " + z + "isLandscape: " + Util.isLandscape(this.mContext) + " mIsCircleBatteryShow: " + this.mIsCircleBatteryShow + " mBatteryPercentShow: " + this.mBatteryPercentShow + " mIsSmallScreenMode: " + this.mIsSmallScreenMode);
            if (!this.mIsCircleBatteryShow || !this.mBatteryPercentShow || Util.isLandscape(this.mContext) || this.mIsSmallScreenMode) {
                z = false;
            }
            this.mQuickQsStatusIcons.updateClockLocation(z);
        }
    }

    public void setCustomizer(boolean z) {
        if (this.mIsCustomizer == z) {
            return;
        }
        this.mIsCustomizer = z;
        updateClockViewStatus();
    }

    public void setExpanded(boolean z) {
        if (this.mExpanded == z) {
            return;
        }
        this.mExpanded = z;
        updateClockViewStatus();
    }

    private void updateClockViewStatus() {
        boolean z = false;
        this.mClockView.setVisibility(((!this.mExpanded || Util.isLandscape(this.mContext)) && !this.mIsCustomizer) ? 0 : 4);
        ColorClock colorClock = this.mClockView;
        if ((!this.mExpanded || Util.isLandscape(this.mContext)) && !this.mIsCustomizer) {
            z = true;
        }
        colorClock.setClickable(z);
    }

    private void updatePercentViewLayout() {
        int screenHoleRight;
        int screenHoleWidth;
        if (this.mBatteryPercentView == null || this.mQuickQsStatusIcons == null) {
            return;
        }
        if (this.mIsCircleBatteryShow && this.mBatteryPercentShow) {
            int screenHoleLeft = StatusBarUtils.getScreenHoleLeft();
            DisplayMetrics displayMetrics = this.mContext.getResources().getDisplayMetrics();
            if (screenHoleLeft < displayMetrics.widthPixels / 2) {
                this.mQuickQsStatusIcons.setLayoutDirection(0);
                screenHoleRight = (screenHoleLeft - this.mContext.getResources().getDimensionPixelSize(R.dimen.qs_panel_padding_start)) * 2;
                screenHoleWidth = StatusBarUtils.getScreenHoleWidth();
            } else {
                this.mQuickQsStatusIcons.setLayoutDirection(1);
                screenHoleRight = ((displayMetrics.widthPixels - StatusBarUtils.getScreenHoleRight()) - this.mContext.getResources().getDimensionPixelSize(R.dimen.qs_panel_padding_start)) * 2;
                screenHoleWidth = StatusBarUtils.getScreenHoleWidth();
            }
            this.mBatteryPercentView.setMinWidth(screenHoleRight + screenHoleWidth);
            return;
        }
        this.mQuickQsStatusIcons.setLayoutDirection(2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updatePercentViewVisibility() {
        updatePercentViewLayout();
        if (this.mBatteryPercentView != null) {
            LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "updatePercentViewVisibility mBatteryPercentView: " + this.mBatteryPercentView + "isLandscape: " + Util.isLandscape(this.mContext) + " mIsCircleBatteryShow: " + this.mIsCircleBatteryShow + " mBatteryPercentShow: " + this.mBatteryPercentShow + " mIsSmallScreenMode: " + this.mIsSmallScreenMode);
            if (Util.isLandscape(this.mContext) || !this.mIsCircleBatteryShow || !this.mBatteryPercentShow || this.mIsSmallScreenMode) {
                this.mBatteryPercentView.setVisibility(8);
            } else {
                this.mBatteryPercentView.setVisibility(0);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateBatteryMeterVisibility() {
        if (this.mBatteryMeterView == null) {
            return;
        }
        if (!this.mIsCircleBatteryShow || Util.isLandscape(this.mContext)) {
            this.mBatteryMeterView.setVisibility(0);
        } else {
            this.mBatteryMeterView.setVisibility(8);
        }
    }

    private void updateClockAlphaAnimator() {
        if (Util.isLandscape(this.mContext)) {
            this.mClockAlphaAnimator = null;
            this.mClockView.setAlpha(1.0f);
        } else if (Util.isLeftHoleExist()) {
            this.mClockView.setAlpha(0.0f);
        } else {
            this.mClockAlphaAnimator = new TouchAnimator.Builder().addFloat(this.mClockView, "alpha", 1.0f, 0.0f).setEndDelay(0.6f).build();
        }
    }

    private void updateQuickHeaderLayout(View view, boolean z) {
        view.setPadding(0, 0, 0, this.mContext.getResources().getDimensionPixelSize(R.dimen.quick_qs_padding_bottom));
        FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) view.getLayoutParams();
        layoutParams.height = z ? 0 : this.mContext.getResources().getDimensionPixelSize(R.dimen.quick_qs_total_height);
        view.setLayoutParams(layoutParams);
    }

    public void setListening(boolean z) {
        if (z == this.mListening) {
            return;
        }
        this.mListening = z;
        if (z) {
            if (!FeatureOption.isOppoVersionExp()) {
                this.mPrivacyItemController.addCallback(this.mPICCallback);
            }
            this.mLocationController.addCallback(this.mLocationCallback);
            DragStateReceiver.getInstance().addListener(this.mDragStateReceiver);
            return;
        }
        if (!FeatureOption.isOppoVersionExp()) {
            this.mPrivacyItemController.removeCallback(this.mPICCallback);
        }
        this.mLocationController.removeCallback(this.mLocationCallback);
        this.mPrivacyChipLogged = false;
        DragStateReceiver.getInstance().removeListener(this.mDragStateReceiver);
    }

    public /* synthetic */ void lambda$new$0$QuickStatusBarHeaderExt(Context context, Intent intent) {
        String action = intent.getAction();
        if (action == null || !action.equals(DragStateReceiver.EXIT_DRAG_WINDOW_ACTION)) {
            return;
        }
        setSmallScreenMode(false);
    }

    public void setSmallScreenMode(boolean z) {
        this.mIsSmallScreenMode = z;
        updatePercentViewVisibility();
        updateClockLocation(this.mBatteryPercentShow);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setChipVisibility(boolean z) {
        if (z) {
            this.mPrivacyChip.setVisibility(0);
            if (this.mPrivacyChipLogged || !this.mListening) {
                return;
            }
            this.mPrivacyChipLogged = true;
            StatsLog.write(ColorSideGestureConfiguration.BRZIER_VIEW_ALPHA, 1);
            return;
        }
        this.mPrivacyChip.setVisibility(8);
    }

    public void setupHost(QSTileHost qSTileHost) {
        this.mHost = qSTileHost;
    }

    public List<String> getIgnoredIconSlots() {
        ArrayList arrayList = new ArrayList();
        if (!FeatureOption.isOppoVersionExp()) {
            arrayList.add(this.mContext.getResources().getString(ResourceUtil.android_string_status_bar_camera));
            arrayList.add(this.mContext.getResources().getString(ResourceUtil.android_string_status_bar_microphone));
            arrayList.add(this.mContext.getResources().getString(ResourceUtil.android_string_status_bar_location));
        }
        return arrayList;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (view == this.mClockView) {
            if (!Util.isLandscape(this.mContext) && Util.isLeftHoleExist()) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "ClockView ------------Clicked,but LeftHoleExist");
                return;
            }
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "ClockView ------------Clicked");
            Intent intent = new Intent();
            intent.setAction(ACTION_CLOCK);
            intent.addFlags(603979776);
            this.mActivityStarter.postStartActivityDismissingKeyguard(intent, 0);
            return;
        }
        if (view == this.mPrivacyChipContainer) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "PrivacyChipContainer ------------Clicked");
            if (this.mPrivacyChip.getBuilder().getAppsAndTypes().size() == 0) {
                return;
            }
            Handler handler = new Handler(Looper.getMainLooper());
            StatsLog.write(ColorSideGestureConfiguration.BRZIER_VIEW_ALPHA, 2);
            handler.post(new Runnable() { // from class: com.coloros.systemui.qs.-$$Lambda$QuickStatusBarHeaderExt$qzda_Pq7kd3dZFaA3A1wfkctSUY
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onClick$1$QuickStatusBarHeaderExt();
                }
            });
        }
    }

    public /* synthetic */ void lambda$onClick$1$QuickStatusBarHeaderExt() {
        this.mActivityStarter.postStartActivityDismissingKeyguard(new Intent("android.intent.action.REVIEW_ONGOING_PERMISSION_USAGE"), 0);
        this.mHost.collapsePanels();
    }

    private final class LocationCallback implements LocationController.LocationChangeCallback {
        private LocationCallback() {
        }

        @Override // com.android.systemui.statusbar.policy.LocationController.LocationChangeCallback
        public void onLocationSettingsChanged(boolean z) {
            QuickStatusBarHeaderExt.this.mLocationEnabled = z;
        }
    }
}
