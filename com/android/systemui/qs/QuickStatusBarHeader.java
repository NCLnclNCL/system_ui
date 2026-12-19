package com.android.systemui.qs;

import android.app.ActivityManager;
import android.app.AlarmManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Rect;
import android.os.Handler;
import android.service.notification.ZenModeConfig;
import android.text.format.DateFormat;
import android.util.AttributeSet;
import android.util.Log;
import android.util.Pair;
import android.view.ContextThemeWrapper;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.VisibleForTesting;
import com.android.settingslib.Utils;
import com.android.systemui.BatteryMeterView;
import com.android.systemui.DualToneHandler;
import com.android.systemui.R;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.plugins.DarkIconDispatcher;
import com.android.systemui.statusbar.phone.PhoneStatusBarView;
import com.android.systemui.statusbar.phone.StatusBarIconController;
import com.android.systemui.statusbar.phone.StatusIconContainer;
import com.android.systemui.statusbar.policy.Clock;
import com.android.systemui.statusbar.policy.DateView;
import com.android.systemui.statusbar.policy.NextAlarmController;
import com.android.systemui.statusbar.policy.ZenModeController;
import com.android.systemui.util.InjectionInflationController;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.ResourceUtil;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.common.util.StatusBarUtils;
import com.coloros.systemui.qs.QuickStatusBarHeaderExt;
import java.util.Locale;
import java.util.Objects;
import javax.inject.Inject;
import javax.inject.Named;

/* JADX INFO: loaded from: classes2.dex */
public class QuickStatusBarHeader extends RelativeLayout implements View.OnClickListener, NextAlarmController.NextAlarmChangeCallback, ZenModeController.Callback {
    private static final long AUTO_FADE_OUT_DELAY_MS = 6000;
    private static final boolean DEBUG = false;
    private static final int FADE_ANIMATION_DURATION_MS = 300;
    public static final int MAX_TOOLTIP_SHOWN_COUNT = 2;
    private static final String TAG = "QuickStatusBarHeader";
    private static final int TOOLTIP_NOT_YET_SHOWN_COUNT = 0;
    private final ActivityStarter mActivityStarter;
    private final NextAlarmController mAlarmController;
    private BatteryMeterView mBatteryRemainingIcon;
    private QSCarrierGroup mCarrierGroup;
    private Clock mClockView;
    private DateView mDateView;
    private DualToneHandler mDualToneHandler;
    private boolean mExpanded;
    private final Handler mHandler;
    private boolean mHasTopCutout;
    protected QuickQSPanel mHeaderQsPanel;
    private TouchAnimator mHeaderTextContainerAlphaAnimator;
    private View mHeaderTextContainerView;
    protected QSTileHost mHost;
    private StatusBarIconController.TintedIconManager mIconManager;
    private boolean mListening;
    private AlarmManager.AlarmClockInfo mNextAlarm;
    private View mNextAlarmContainer;
    private ImageView mNextAlarmIcon;
    private TextView mNextAlarmTextView;
    private boolean mQsDisabled;
    private QSPanel mQsPanel;
    private View mQuickQsStatusIcons;
    private View mRingerContainer;
    private int mRingerMode;
    private ImageView mRingerModeIcon;
    private TextView mRingerModeTextView;
    private final BroadcastReceiver mRingerReceiver;
    private final StatusBarIconController mStatusBarIconController;
    private TouchAnimator mStatusIconsAlphaAnimator;
    private View mStatusSeparator;
    private View mSystemIconsView;
    private final ZenModeController mZenController;

    public static float getColorIntensity(int i) {
        return i == -1 ? 0.0f : 1.0f;
    }

    @Inject
    public QuickStatusBarHeader(@Named(InjectionInflationController.VIEW_CONTEXT) Context context, AttributeSet attributeSet, NextAlarmController nextAlarmController, ZenModeController zenModeController, StatusBarIconController statusBarIconController, ActivityStarter activityStarter) {
        super(context, attributeSet);
        this.mHandler = new Handler();
        this.mRingerMode = 2;
        this.mRingerReceiver = new BroadcastReceiver() { // from class: com.android.systemui.qs.QuickStatusBarHeader.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context2, Intent intent) {
                QuickStatusBarHeader.this.mRingerMode = intent.getIntExtra("android.media.EXTRA_RINGER_MODE", -1);
                QuickStatusBarHeader.this.updateStatusText();
            }
        };
        this.mHasTopCutout = false;
        this.mAlarmController = nextAlarmController;
        this.mZenController = zenModeController;
        this.mStatusBarIconController = statusBarIconController;
        this.mActivityStarter = activityStarter;
        this.mDualToneHandler = new DualToneHandler(new ContextThemeWrapper(context, R.style.QSHeaderTheme));
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mHeaderQsPanel = (QuickQSPanel) findViewById(R.id.quick_qs_panel);
        if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
            this.mSystemIconsView = findViewById(R.id.quick_status_bar_system_icons);
        }
        this.mQuickQsStatusIcons = findViewById(R.id.quick_qs_status_icons);
        StatusIconContainer statusIconContainer = (StatusIconContainer) findViewById(R.id.statusIcons);
        statusIconContainer.setShouldRestrictIcons(false);
        this.mIconManager = new StatusBarIconController.TintedIconManager(statusIconContainer);
        this.mHeaderTextContainerView = findViewById(R.id.header_text_container);
        this.mStatusSeparator = findViewById(R.id.status_separator);
        this.mNextAlarmIcon = (ImageView) findViewById(R.id.next_alarm_icon);
        this.mNextAlarmTextView = (TextView) findViewById(R.id.next_alarm_text);
        this.mNextAlarmContainer = findViewById(R.id.alarm_container);
        this.mNextAlarmContainer.setOnClickListener(new View.OnClickListener() { // from class: com.android.systemui.qs.-$$Lambda$p8TkVReSUo0LsQ3y-9iKja9mJXE
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.onClick(view);
            }
        });
        this.mRingerModeIcon = (ImageView) findViewById(R.id.ringer_mode_icon);
        this.mRingerModeTextView = (TextView) findViewById(R.id.ringer_mode_text);
        this.mRingerContainer = findViewById(R.id.ringer_container);
        this.mCarrierGroup = (QSCarrierGroup) findViewById(R.id.carrier_group);
        if (ColorOSFeatureOption.isColorOSQuickSettings()) {
            statusIconContainer.addIgnoredSlots(((QuickStatusBarHeaderExt) ColorOSSystemUiManager.getInstance().getComponent(QuickStatusBarHeaderExt.class)).getIgnoredIconSlots());
            ((QuickStatusBarHeaderExt) ColorOSSystemUiManager.getInstance().getComponent(QuickStatusBarHeaderExt.class)).initQuickStatusBarHeaderExt(this);
        }
        updateResources();
        Rect rect = new Rect(0, 0, 0, 0);
        int colorAttrDefaultColor = Utils.getColorAttrDefaultColor(getContext(), android.R.attr.colorForeground);
        if (ColorOSFeatureOption.isColorOSQuickSettings() && StatusBarUtils.isDarkColor(this.mContext, R.color.status_bar_qs_container_bg)) {
            colorAttrDefaultColor = -1;
        }
        int singleColor = this.mDualToneHandler.getSingleColor(getColorIntensity(colorAttrDefaultColor));
        applyDarkness(R.id.clock, rect, 0.0f, -1);
        this.mIconManager.setTint(singleColor);
        this.mNextAlarmIcon.setImageTintList(ColorStateList.valueOf(singleColor));
        this.mRingerModeIcon.setImageTintList(ColorStateList.valueOf(singleColor));
        if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
            this.mClockView = (Clock) findViewById(R.id.clock);
            this.mClockView.setOnClickListener(this);
            this.mDateView = (DateView) findViewById(R.id.date);
        }
        if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
            this.mBatteryRemainingIcon = (BatteryMeterView) findViewById(R.id.batteryRemainingIcon);
            this.mBatteryRemainingIcon.setIgnoreTunerUpdates(true);
            this.mBatteryRemainingIcon.setPercentShowMode(3);
        }
        this.mRingerModeTextView.setSelected(true);
        this.mNextAlarmTextView.setSelected(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateStatusText() {
        if (updateRingerStatus() || updateAlarmStatus()) {
            this.mStatusSeparator.setVisibility(((this.mNextAlarmTextView.getVisibility() == 0) && (this.mRingerModeTextView.getVisibility() == 0)) ? 0 : 8);
        }
    }

    /* JADX WARN: Code duplicated, block: B:14:0x004e  */
    private boolean updateRingerStatus() {
        boolean z;
        boolean z2 = this.mRingerModeTextView.getVisibility() == 0;
        CharSequence text = this.mRingerModeTextView.getText();
        if (ZenModeConfig.isZenOverridingRinger(this.mZenController.getZen(), this.mZenController.getConsolidatedPolicy())) {
            z = false;
        } else {
            int i = this.mRingerMode;
            if (i == 1) {
                this.mRingerModeIcon.setImageResource(R.drawable.ic_volume_ringer_vibrate);
                this.mRingerModeTextView.setText(R.string.qs_status_phone_vibrate);
            } else if (i == 0) {
                this.mRingerModeIcon.setImageResource(R.drawable.ic_volume_ringer_mute);
                this.mRingerModeTextView.setText(R.string.qs_status_phone_muted);
            } else {
                z = false;
            }
            z = true;
        }
        this.mRingerModeIcon.setVisibility(z ? 0 : 8);
        this.mRingerModeTextView.setVisibility(z ? 0 : 8);
        this.mRingerContainer.setVisibility(z ? 0 : 8);
        return (z2 == z && Objects.equals(text, this.mRingerModeTextView.getText())) ? false : true;
    }

    private boolean updateAlarmStatus() {
        boolean z;
        boolean z2 = this.mNextAlarmTextView.getVisibility() == 0;
        CharSequence text = this.mNextAlarmTextView.getText();
        AlarmManager.AlarmClockInfo alarmClockInfo = this.mNextAlarm;
        if (alarmClockInfo != null) {
            this.mNextAlarmTextView.setText(formatNextAlarm(alarmClockInfo));
            z = true;
        } else {
            z = false;
        }
        this.mNextAlarmIcon.setVisibility(z ? 0 : 8);
        this.mNextAlarmTextView.setVisibility(z ? 0 : 8);
        this.mNextAlarmContainer.setVisibility(z ? 0 : 8);
        return (z2 == z && Objects.equals(text, this.mNextAlarmTextView.getText())) ? false : true;
    }

    private void applyDarkness(int i, Rect rect, float f, int i2) {
        KeyEvent.Callback callbackFindViewById = findViewById(i);
        if (callbackFindViewById instanceof DarkIconDispatcher.DarkReceiver) {
            ((DarkIconDispatcher.DarkReceiver) callbackFindViewById).onDarkChanged(rect, f, i2);
        }
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        updateResources();
        boolean z = configuration.orientation == 2;
        if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
            this.mClockView.useWallpaperTextColor(z);
        } else {
            ((QuickStatusBarHeaderExt) ColorOSSystemUiManager.getInstance().getComponent(QuickStatusBarHeaderExt.class)).onConfigurationChanged(configuration);
        }
    }

    @Override // android.view.View
    public void onRtlPropertiesChanged(int i) {
        super.onRtlPropertiesChanged(i);
        if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
            updateResources();
        } else if (((QuickStatusBarHeaderExt) ColorOSSystemUiManager.getInstance().getComponent(QuickStatusBarHeaderExt.class)).getHeaderLayoutDirection() != i) {
            ((QuickStatusBarHeaderExt) ColorOSSystemUiManager.getInstance().getComponent(QuickStatusBarHeaderExt.class)).setHeaderLayoutDirection(i);
            updateResources();
        }
    }

    private void updateMinimumHeight() {
        setMinimumHeight(this.mContext.getResources().getDimensionPixelSize(ResourceUtil.android_dimen_status_bar_height) + this.mContext.getResources().getDimensionPixelSize(R.dimen.qs_quick_header_panel_height));
    }

    private void updateResources() {
        Resources resources = this.mContext.getResources();
        updateMinimumHeight();
        this.mHeaderTextContainerView.getLayoutParams().height = resources.getDimensionPixelSize(R.dimen.qs_header_tooltip_height);
        View view = this.mHeaderTextContainerView;
        view.setLayoutParams(view.getLayoutParams());
        FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) getLayoutParams();
        if (this.mQsDisabled) {
            layoutParams.height = resources.getDimensionPixelSize(ResourceUtil.android_dimen_quick_qs_offset_height);
        } else {
            layoutParams.height = Math.max(getMinimumHeight(), resources.getDimensionPixelSize(ResourceUtil.android_dimen_quick_qs_total_height));
        }
        setLayoutParams(layoutParams);
        if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
            this.mSystemIconsView.getLayoutParams().height = resources.getDimensionPixelSize(ResourceUtil.android_dimen_quick_qs_offset_height);
            View view2 = this.mSystemIconsView;
            view2.setLayoutParams(view2.getLayoutParams());
            updateStatusIconAlphaAnimator();
            updateHeaderTextContainerAlphaAnimator();
            return;
        }
        ((QuickStatusBarHeaderExt) ColorOSSystemUiManager.getInstance().getComponent(QuickStatusBarHeaderExt.class)).updateResources(this.mQuickQsStatusIcons, this, this.mQsDisabled);
    }

    private void updateStatusIconAlphaAnimator() {
        this.mStatusIconsAlphaAnimator = new TouchAnimator.Builder().addFloat(this.mQuickQsStatusIcons, "alpha", 1.0f, 0.0f, 0.0f).build();
    }

    private void updateHeaderTextContainerAlphaAnimator() {
        this.mHeaderTextContainerAlphaAnimator = new TouchAnimator.Builder().addFloat(this.mHeaderTextContainerView, "alpha", 0.0f, 0.0f, 1.0f).build();
    }

    public void setCustomizer(boolean z) {
        if (ColorOSFeatureOption.isColorOSQuickSettings()) {
            ((QuickStatusBarHeaderExt) ColorOSSystemUiManager.getInstance().getComponent(QuickStatusBarHeaderExt.class)).setCustomizer(z);
        }
    }

    public void setExpanded(boolean z) {
        if (this.mExpanded == z) {
            return;
        }
        this.mExpanded = z;
        this.mHeaderQsPanel.setExpanded(z);
        updateEverything();
        if (ColorOSFeatureOption.isColorOSQuickSettings()) {
            ((QuickStatusBarHeaderExt) ColorOSSystemUiManager.getInstance().getComponent(QuickStatusBarHeaderExt.class)).setExpanded(this.mExpanded);
        }
    }

    public void setExpansion(boolean z, float f, float f2) {
        if (z) {
            f = 1.0f;
        }
        TouchAnimator touchAnimator = this.mStatusIconsAlphaAnimator;
        if (touchAnimator != null) {
            touchAnimator.setPosition(f);
        }
        if (z) {
            this.mHeaderTextContainerView.setTranslationY(f2);
        } else {
            this.mHeaderTextContainerView.setTranslationY(0.0f);
        }
        TouchAnimator touchAnimator2 = this.mHeaderTextContainerAlphaAnimator;
        if (touchAnimator2 != null) {
            touchAnimator2.setPosition(f);
            if (ColorOSFeatureOption.isColorOSQuickSettings()) {
                this.mHeaderTextContainerView.setVisibility(8);
                return;
            } else if (f > 0.0f) {
                this.mHeaderTextContainerView.setVisibility(0);
            } else {
                this.mHeaderTextContainerView.setVisibility(4);
            }
        }
        if (ColorOSFeatureOption.isColorOSQuickSettings()) {
            ((QuickStatusBarHeaderExt) ColorOSSystemUiManager.getInstance().getComponent(QuickStatusBarHeaderExt.class)).setPosition(f);
        }
    }

    public void disable(int i, int i2, boolean z) {
        boolean z2 = (i2 & 1) != 0;
        if (z2 == this.mQsDisabled) {
            return;
        }
        this.mQsDisabled = z2;
        if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
            this.mHeaderQsPanel.setDisabledByPolicy(z2);
            this.mHeaderTextContainerView.setVisibility(this.mQsDisabled ? 8 : 0);
        } else {
            this.mHeaderTextContainerView.setVisibility(8);
        }
        this.mQuickQsStatusIcons.setVisibility(this.mQsDisabled ? 8 : 0);
        updateResources();
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.mStatusBarIconController.addIconGroup(this.mIconManager);
        requestApplyInsets();
    }

    @Override // android.view.View
    public WindowInsets onApplyWindowInsets(WindowInsets windowInsets) {
        Pair<Integer, Integer> pairCornerCutoutMargins = PhoneStatusBarView.cornerCutoutMargins(windowInsets.getDisplayCutout(), getDisplay());
        if (ColorOSFeatureOption.isColorOSQuickSettings()) {
            ((QuickStatusBarHeaderExt) ColorOSSystemUiManager.getInstance().getComponent(QuickStatusBarHeaderExt.class)).setNeedUpdateSafeInsets(pairCornerCutoutMargins != null);
            updateResources();
        } else if (pairCornerCutoutMargins == null) {
            this.mSystemIconsView.setPaddingRelative(getResources().getDimensionPixelSize(R.dimen.status_bar_padding_start), 0, getResources().getDimensionPixelSize(R.dimen.status_bar_padding_end), 0);
        } else {
            this.mSystemIconsView.setPadding(((Integer) pairCornerCutoutMargins.first).intValue(), 0, ((Integer) pairCornerCutoutMargins.second).intValue(), 0);
        }
        return super.onApplyWindowInsets(windowInsets);
    }

    @Override // android.view.ViewGroup, android.view.View
    @VisibleForTesting
    public void onDetachedFromWindow() {
        setListening(false);
        this.mStatusBarIconController.removeIconGroup(this.mIconManager);
        super.onDetachedFromWindow();
    }

    public void setListening(boolean z) {
        if (z == this.mListening) {
            return;
        }
        QSTileHost qSTileHost = this.mHost;
        if (qSTileHost != null && z) {
            qSTileHost.getHostHelper().checkDefaultCustomTileAvailable();
        }
        this.mHeaderQsPanel.setListening(z);
        this.mListening = z;
        if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
            this.mCarrierGroup.setListening(this.mListening);
        }
        if (z) {
            this.mZenController.addCallback(this);
            this.mAlarmController.addCallback(this);
            this.mContext.registerReceiver(this.mRingerReceiver, new IntentFilter("android.media.INTERNAL_RINGER_MODE_CHANGED_ACTION"));
        } else {
            this.mZenController.removeCallback(this);
            this.mAlarmController.removeCallback(this);
            this.mContext.unregisterReceiver(this.mRingerReceiver);
        }
        if (ColorOSFeatureOption.isColorOSQuickSettings()) {
            ((QuickStatusBarHeaderExt) ColorOSSystemUiManager.getInstance().getComponent(QuickStatusBarHeaderExt.class)).setListening(z);
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (view == this.mClockView) {
            this.mActivityStarter.postStartActivityDismissingKeyguard(new Intent("android.intent.action.SHOW_ALARMS"), 0);
            return;
        }
        View view2 = this.mNextAlarmContainer;
        if (view == view2 && view2.isVisibleToUser()) {
            if (this.mNextAlarm.getShowIntent() != null) {
                this.mActivityStarter.postStartActivityDismissingKeyguard(this.mNextAlarm.getShowIntent());
                return;
            } else {
                Log.d(TAG, "No PendingIntent for next alarm. Using default intent");
                this.mActivityStarter.postStartActivityDismissingKeyguard(new Intent("android.intent.action.SHOW_ALARMS"), 0);
                return;
            }
        }
        View view3 = this.mRingerContainer;
        if (view == view3 && view3.isVisibleToUser()) {
            this.mActivityStarter.postStartActivityDismissingKeyguard(new Intent("android.settings.SOUND_SETTINGS"), 0);
        }
    }

    @Override // com.android.systemui.statusbar.policy.NextAlarmController.NextAlarmChangeCallback
    public void onNextAlarmChanged(AlarmManager.AlarmClockInfo alarmClockInfo) {
        this.mNextAlarm = alarmClockInfo;
        updateStatusText();
    }

    @Override // com.android.systemui.statusbar.policy.ZenModeController.Callback
    public void onZenChanged(int i) {
        updateStatusText();
    }

    @Override // com.android.systemui.statusbar.policy.ZenModeController.Callback
    public void onConfigChanged(ZenModeConfig zenModeConfig) {
        updateStatusText();
    }

    public /* synthetic */ void lambda$updateEverything$0$QuickStatusBarHeader() {
        setClickable(!this.mExpanded);
    }

    public void updateEverything() {
        post(new Runnable() { // from class: com.android.systemui.qs.-$$Lambda$QuickStatusBarHeader$AvsHoBxZXMvvH_WD73mLXoXpNWs
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$updateEverything$0$QuickStatusBarHeader();
            }
        });
    }

    public void setQSPanel(QSPanel qSPanel) {
        this.mQsPanel = qSPanel;
        setupHost(qSPanel.getHost());
    }

    public void setupHost(QSTileHost qSTileHost) {
        this.mHost = qSTileHost;
        this.mHeaderQsPanel.setQSPanelAndHeader(this.mQsPanel, this);
        this.mHeaderQsPanel.setHost(qSTileHost, null);
        Rect rect = new Rect(0, 0, 0, 0);
        int colorAttrDefaultColor = Utils.getColorAttrDefaultColor(getContext(), android.R.attr.colorForeground);
        if (ColorOSFeatureOption.isColorOSQuickSettings() && StatusBarUtils.isDarkColor(this.mContext, R.color.status_bar_qs_container_bg)) {
            colorAttrDefaultColor = -1;
        }
        float colorIntensity = getColorIntensity(colorAttrDefaultColor);
        int singleColor = this.mDualToneHandler.getSingleColor(colorIntensity);
        if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
            this.mBatteryRemainingIcon.onDarkChanged(rect, colorIntensity, singleColor);
        } else {
            ((QuickStatusBarHeaderExt) ColorOSSystemUiManager.getInstance().getComponent(QuickStatusBarHeaderExt.class)).applyStatusBarIconDarkness(rect, colorIntensity, singleColor);
            ((QuickStatusBarHeaderExt) ColorOSSystemUiManager.getInstance().getComponent(QuickStatusBarHeaderExt.class)).setupHost(qSTileHost);
        }
    }

    public void setCallback(QSDetail.Callback callback) {
        this.mHeaderQsPanel.setCallback(callback);
    }

    private String formatNextAlarm(AlarmManager.AlarmClockInfo alarmClockInfo) {
        if (alarmClockInfo == null) {
            return "";
        }
        return DateFormat.format(DateFormat.getBestDateTimePattern(Locale.getDefault(), DateFormat.is24HourFormat(this.mContext, ActivityManager.getCurrentUser()) ? "EHm" : "Ehma"), alarmClockInfo.getTriggerTime()).toString();
    }

    /* JADX WARN: Code duplicated, block: B:21:0x002b  */
    public void setMargins(int i) {
        for (int i2 = 0; i2 < getChildCount(); i2++) {
            View childAt = getChildAt(i2);
            if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
                if (childAt != this.mSystemIconsView && childAt != this.mQuickQsStatusIcons && childAt != this.mHeaderQsPanel && childAt != this.mHeaderTextContainerView) {
                    RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) childAt.getLayoutParams();
                    layoutParams.leftMargin = i;
                    layoutParams.rightMargin = i;
                }
            } else if (childAt != this.mQuickQsStatusIcons && childAt != this.mHeaderQsPanel) {
                RelativeLayout.LayoutParams layoutParams2 = (RelativeLayout.LayoutParams) childAt.getLayoutParams();
                layoutParams2.leftMargin = i;
                layoutParams2.rightMargin = i;
            }
        }
    }
}
