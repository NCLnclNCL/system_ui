package com.coloros.systemui.qs;

import android.R;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.OppoScreenDragUtil;
import android.view.View;
import android.view.WindowInsets;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import com.android.internal.logging.MetricsLogger;
import com.android.settingslib.development.DevelopmentSettingsEnabler;
import com.android.systemui.Dependency;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.qs.QSFooter;
import com.android.systemui.qs.QSPanel;
import com.android.systemui.qs.TouchAnimator;
import com.android.systemui.statusbar.policy.ConfigurationController;
import com.android.systemui.util.InjectionInflationController;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.ResourceUtil;
import com.coloros.common.util.Util;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.observer.AbstractObserver;
import com.coloros.systemui.common.observer.DevelopmentSettingsObserver;
import com.coloros.systemui.common.observer.IObserverListener;
import com.coloros.systemui.common.receiver.DragStateReceiver;
import com.coloros.systemui.common.receiver.IReceiverListener;
import com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintControl;
import com.coloros.systemui.qs.helper.ColorQSFontHelper;
import com.coloros.systemui.qs.helper.QsStatisticUtil;
import com.coloros.systemui.qs.widget.ColorQSCarrierText;
import com.coloros.systemui.qs.widget.ColorQSDateView;
import com.coloros.systemui.qs.widget.ColorQSWeather;
import com.coloros.systemui.statusbar.widget.OppoClock;
import javax.inject.Inject;
import javax.inject.Named;

/* JADX INFO: loaded from: classes2.dex */
public class ColorQSFooterImpl extends FrameLayout implements QSFooter, View.OnClickListener, ConfigurationController.ConfigurationListener {
    private static final String ACTION_CLOCK = "com.oppo.alarmclock.AlarmClock";
    private static final String ACTION_WEATHER = "com.oppo.action.oppoWeather";
    private static final float CARRIER_ANIMATOR_START_DELAY = 0.5f;
    private static final float DATE_ANIMATOR_END_DELAY = 0.5f;
    private static final float EXPANSION_HALF = 0.5f;
    private static final float EXPANSION_MAX = 1.0f;
    private static final float EXPANSION_SEVENTY_PERCENT = 0.7f;
    private static final float FOOTER_ANIMATOR_END_DELAY = 0.3f;
    private static final float FOOTER_ANIMATOR_START_DELAY = 0.5f;
    public static final String SETTING_APPLICATION_DISABLED_STATE = "setting_application_disable_state";
    private static final String TAG = "ColorQSFooterImpl";
    private final ActivityStarter mActivityStarter;
    protected TouchAnimator mCarrierAnimator;
    private OppoClock mClockView;
    private ColorQSCarrierText mColorQSCarrier;
    private ImageView mColorSettingsButton;
    private LinearLayout mColorTimeLayout;
    protected TouchAnimator mDateAnimator;
    private ColorQSDateView mDateView;
    private IObserverListener mDeveloperSettingsListener;
    private IReceiverListener mDragStateReceiver;
    protected ImageView mEdit;
    private View.OnClickListener mExpandClickListener;
    private boolean mExpanded;
    private float mExpansionAmount;
    protected TouchAnimator mFooterAnimator;
    private int mHeightDiff;
    private boolean mIsHideSettings;
    private boolean mKeyguardShowing;
    private boolean mListening;
    private boolean mQsDisabled;
    private QSPanel mQsPanel;
    private SettingsObserver mSettingObserver;
    protected View mSettingsContainer;
    private float mTranslationScaleY;
    private ColorQSWeather mWeatherView;

    public /* synthetic */ void lambda$new$0$ColorQSFooterImpl(boolean z) {
        setBuildText();
    }

    public /* synthetic */ void lambda$new$1$ColorQSFooterImpl(Context context, Intent intent) {
        updateEverything();
        this.mQsPanel.onCollapse();
    }

    @Inject
    public ColorQSFooterImpl(@Named(InjectionInflationController.VIEW_CONTEXT) Context context, AttributeSet attributeSet, ActivityStarter activityStarter) {
        super(context, attributeSet);
        this.mDeveloperSettingsListener = new IObserverListener() { // from class: com.coloros.systemui.qs.-$$Lambda$ColorQSFooterImpl$I4wMw304plwRTPMVjhOHZch2W3o
            @Override // com.coloros.systemui.common.observer.IObserverListener
            public final void onChange(boolean z) {
                this.f$0.lambda$new$0$ColorQSFooterImpl(z);
            }
        };
        this.mDragStateReceiver = new IReceiverListener() { // from class: com.coloros.systemui.qs.-$$Lambda$ColorQSFooterImpl$C2WLSnY1f2qUu32CEddWx_TwYsA
            @Override // com.coloros.systemui.common.receiver.IReceiverListener
            public final void onReceive(Context context2, Intent intent) {
                this.f$0.lambda$new$1$ColorQSFooterImpl(context2, intent);
            }
        };
        this.mActivityStarter = activityStarter;
    }

    @VisibleForTesting
    public ColorQSFooterImpl(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, (ActivityStarter) Dependency.get(ActivityStarter.class));
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mEdit = (ImageView) findViewById(R.id.edit);
        this.mEdit.setOnClickListener(this);
        this.mSettingsContainer = findViewById(com.android.systemui.R.id.settings_button_container);
        this.mColorSettingsButton = (ImageView) findViewById(com.android.systemui.R.id.settings_button);
        this.mColorSettingsButton.setOnClickListener(this);
        this.mDateView = (ColorQSDateView) findViewById(com.android.systemui.R.id.color_date);
        this.mClockView = (OppoClock) findViewById(com.android.systemui.R.id.left_hole_clock);
        this.mColorTimeLayout = (LinearLayout) findViewById(com.android.systemui.R.id.color_time);
        this.mDateView.setOnClickListener(this);
        this.mClockView.setOnClickListener(this);
        this.mColorQSCarrier = (ColorQSCarrierText) findViewById(com.android.systemui.R.id.color_qs_carrier_text);
        this.mWeatherView = (ColorQSWeather) findViewById(com.android.systemui.R.id.color_footer_weather);
        this.mWeatherView.setOnClickListener(this);
        updateResources();
        setImportantForAccessibility(1);
        updateEverything();
        setBuildText();
        hideSettings();
        registerSettingObaser();
    }

    private void registerSettingObaser() {
        this.mSettingObserver = new SettingsObserver();
        this.mSettingObserver.register(this.mContext, false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hideSettings() {
        this.mIsHideSettings = Settings.Secure.getInt(this.mContext.getContentResolver(), SETTING_APPLICATION_DISABLED_STATE, 0) != 0;
        if (this.mIsHideSettings) {
            this.mColorSettingsButton.setVisibility(4);
        } else {
            this.mColorSettingsButton.setVisibility(0);
        }
    }

    private void setBuildText() {
        TextView textView = (TextView) findViewById(com.android.systemui.R.id.build);
        if (textView == null) {
            return;
        }
        if (DevelopmentSettingsEnabler.isDevelopmentSettingsEnabled(this.mContext)) {
            textView.setText(this.mContext.getString(ResourceUtil.android_string_bugreport_status, Build.VERSION.RELEASE, Build.ID));
            textView.setVisibility(0);
        } else {
            textView.setVisibility(8);
        }
    }

    @Override // android.view.View
    public WindowInsets onApplyWindowInsets(WindowInsets windowInsets) {
        updateResources();
        return super.onApplyWindowInsets(windowInsets);
    }

    @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
    public void onConfigChanged(Configuration configuration) {
        ((ColorQSFontHelper) ColorOSSystemUiManager.getInstance().getComponent(ColorQSFontHelper.class)).setFontScale(configuration.fontScale);
        updateResources();
    }

    @Override // android.view.View
    public void onRtlPropertiesChanged(int i) {
        super.onRtlPropertiesChanged(i);
        updateResources();
    }

    private void updateResources() {
        updateFooterAnimator();
        Resources resources = this.mContext.getResources();
        FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) this.mSettingsContainer.getLayoutParams();
        layoutParams.topMargin = resources.getDimensionPixelSize(com.android.systemui.R.dimen.qs_footer_margin_top);
        this.mSettingsContainer.setLayoutParams(layoutParams);
        if (Util.isLandscape(this.mContext) || !this.mExpanded) {
            setTranslationY(0.0f);
        } else {
            setTranslation(this.mKeyguardShowing, this.mTranslationScaleY, this.mHeightDiff, this.mExpansionAmount);
        }
    }

    private void updateFooterAnimator() {
        this.mFooterAnimator = createFooterAnimator();
        this.mDateAnimator = createDateAnimator();
        this.mCarrierAnimator = createCarrierAnimator();
    }

    @Nullable
    private TouchAnimator createFooterAnimator() {
        return new TouchAnimator.Builder().addFloat(this.mEdit, "alpha", 0.0f, 1.0f).setStartDelay(0.5f).setEndDelay(0.3f).build();
    }

    @Nullable
    private TouchAnimator createDateAnimator() {
        return new TouchAnimator.Builder().addFloat(this.mColorTimeLayout, "alpha", 1.0f, 0.0f).addFloat(this.mWeatherView, "alpha", 1.0f, 0.0f).setEndDelay(0.5f).build();
    }

    @Nullable
    private TouchAnimator createCarrierAnimator() {
        return new TouchAnimator.Builder().addFloat(this.mColorQSCarrier, "alpha", 0.0f, 1.0f).setStartDelay(0.5f).build();
    }

    @Override // com.android.systemui.qs.QSFooter
    public void setKeyguardShowing(boolean z) {
        this.mKeyguardShowing = z;
        setExpansion(this.mExpansionAmount);
    }

    @Override // com.android.systemui.qs.QSFooter
    public void setExpandClickListener(View.OnClickListener onClickListener) {
        this.mExpandClickListener = onClickListener;
    }

    @Override // com.android.systemui.qs.QSFooter
    public void setExpanded(boolean z) {
        if (this.mExpanded == z) {
            return;
        }
        this.mExpanded = z;
        updateEverything();
    }

    @Override // com.android.systemui.qs.QSFooter
    public void setExpansion(float f) {
        this.mExpansionAmount = f;
        TouchAnimator touchAnimator = this.mFooterAnimator;
        if (touchAnimator != null) {
            touchAnimator.setPosition(f);
        }
        TouchAnimator touchAnimator2 = this.mDateAnimator;
        if (touchAnimator2 != null) {
            touchAnimator2.setPosition(f);
        }
        TouchAnimator touchAnimator3 = this.mCarrierAnimator;
        if (touchAnimator3 != null) {
            touchAnimator3.setPosition(f);
        }
        this.mColorTimeLayout.setVisibility(f <= 0.5f ? 0 : 8);
        this.mColorQSCarrier.setVisibility(f <= 0.5f ? 8 : 0);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        DevelopmentSettingsObserver.getInstance().addListener(this.mDeveloperSettingsListener);
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).addCallback(this);
    }

    @Override // android.view.ViewGroup, android.view.View
    @VisibleForTesting
    public void onDetachedFromWindow() {
        setListening(false);
        DevelopmentSettingsObserver.getInstance().removeListener(this.mDeveloperSettingsListener);
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).removeCallback(this);
        if (this.mSettingObserver != null && this.mContext != null) {
            this.mSettingObserver.unregister(this.mContext);
        }
        super.onDetachedFromWindow();
    }

    @Override // com.android.systemui.qs.QSFooter
    public void setListening(boolean z) {
        if (z == this.mListening) {
            return;
        }
        this.mListening = z;
        this.mColorQSCarrier.setListening(z);
        if (z) {
            DragStateReceiver.getInstance().addListener(this.mDragStateReceiver);
        } else {
            DragStateReceiver.getInstance().removeListener(this.mDragStateReceiver);
        }
        this.mWeatherView.setListening(z);
    }

    @Override // android.view.View
    public boolean performAccessibilityAction(int i, Bundle bundle) {
        View.OnClickListener onClickListener;
        if (i == 262144 && (onClickListener = this.mExpandClickListener) != null) {
            onClickListener.onClick(null);
            return true;
        }
        return super.performAccessibilityAction(i, bundle);
    }

    @Override // android.view.ViewGroup, android.view.View
    public boolean dispatchTouchEvent(MotionEvent motionEvent) {
        if (SuperPowerSaveHelper.getInstance().isSuperPowerSaveModel()) {
            return true;
        }
        return super.dispatchTouchEvent(motionEvent);
    }

    @Override // android.view.View
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo accessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(accessibilityNodeInfo);
        accessibilityNodeInfo.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_EXPAND);
    }

    @Override // com.android.systemui.qs.QSFooter
    public void disable(int i, int i2, boolean z) {
        boolean z2 = (i2 & 1) != 0;
        if (z2 == this.mQsDisabled) {
            return;
        }
        this.mQsDisabled = z2;
        updateEverything();
    }

    @Override // com.coloros.systemui.qs.IColorBaseQSFooter
    public void setTranslation(boolean z, float f, int i, float f2) {
        float f3;
        float dimensionPixelSize = this.mContext.getResources().getDimensionPixelSize(com.android.systemui.R.dimen.qs_footer_actions_container_offset_height);
        this.mTranslationScaleY = f;
        this.mHeightDiff = i;
        if (z) {
            f3 = (f * i) + dimensionPixelSize;
        } else {
            float f4 = f2 / 0.7f;
            f3 = (f4 < 1.0f ? f4 : 1.0f) * dimensionPixelSize;
        }
        setTranslationY(f3);
    }

    public void updateEverything() {
        post(new Runnable() { // from class: com.coloros.systemui.qs.-$$Lambda$ColorQSFooterImpl$29yQUHC-SYLc1jH6pCmqBsRuhBE
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$updateEverything$2$ColorQSFooterImpl();
            }
        });
    }

    public /* synthetic */ void lambda$updateEverything$2$ColorQSFooterImpl() {
        updateVisibilities();
        updateClickabilities();
        setClickable(false);
        updateForLeftHole();
    }

    private void updateClickabilities() {
        ImageView imageView = this.mEdit;
        imageView.setClickable(imageView.getVisibility() == 0);
        ImageView imageView2 = this.mColorSettingsButton;
        imageView2.setClickable(imageView2.getVisibility() == 0);
    }

    private void updateVisibilities() {
        boolean zIsSuperPowerSaveModel = SuperPowerSaveHelper.getInstance().isSuperPowerSaveModel();
        this.mEdit.setVisibility((!this.mExpanded || OppoScreenDragUtil.isDragState() || zIsSuperPowerSaveModel) ? 4 : 0);
        if (this.mIsHideSettings) {
            this.mColorSettingsButton.setVisibility(4);
        } else {
            this.mColorSettingsButton.setVisibility(zIsSuperPowerSaveModel ? 4 : 0);
        }
        this.mWeatherView.setVisibility(zIsSuperPowerSaveModel ? 4 : 0);
    }

    @Override // com.android.systemui.qs.QSFooter
    public void setQSPanel(QSPanel qSPanel) {
        this.mQsPanel = qSPanel;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (view == this.mColorSettingsButton) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "Setting Button------------Clicked");
            MetricsLogger.action(this.mContext, this.mExpanded ? 406 : 490);
            startSettingsActivity();
            QsStatisticUtil.collectShortcutsCenterEvent(this.mContext, "settings_click");
            return;
        }
        if (view == this.mDateView) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "Date Button------------Clicked");
            Intent intent = new Intent();
            if (!FeatureOption.isOppoVersionExp()) {
                intent.setClassName("com.coloros.calendar", "com.coloros.calendar.LaunchActivity");
                intent.putExtra("KEY_CHECK_PASSWORD", true);
            } else {
                intent.setClassName("com.google.android.calendar", "com.google.android.calendar.AllInOneCalendarActivity");
                intent.addFlags(32768);
            }
            intent.addFlags(268435456);
            this.mActivityStarter.postStartActivityDismissingKeyguard(intent, 0);
            QsStatisticUtil.collectShortcutsCenterEvent(this.mContext, "date_click");
            return;
        }
        if (view == this.mClockView) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "ClockView ------------Clicked");
            Intent intent2 = new Intent();
            intent2.setAction(ACTION_CLOCK);
            intent2.addFlags(603979776);
            this.mActivityStarter.postStartActivityDismissingKeyguard(intent2, 0);
            return;
        }
        if (view == this.mEdit) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "Edit Button------------Clicked");
            this.mActivityStarter.postQSRunnableDismissingKeyguard(new Runnable() { // from class: com.coloros.systemui.qs.-$$Lambda$ColorQSFooterImpl$WC1kzRQH_YL0ED_geRzfSfebDE0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onClick$3$ColorQSFooterImpl();
                }
            });
        } else {
            if (view != this.mWeatherView || this.mExpanded) {
                return;
            }
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "mWeatherView ------------Clicked");
            Intent intent3 = new Intent();
            intent3.setAction(ACTION_WEATHER);
            intent3.addFlags(603979776);
            this.mActivityStarter.postStartActivityDismissingKeyguard(intent3, 0);
            QsStatisticUtil.collectShortcutsCenterEvent(this.mContext, "weather_click");
        }
    }

    public /* synthetic */ void lambda$onClick$3$ColorQSFooterImpl() {
        if (!this.mQsPanel.isExpanded()) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "Quit expand, isExpanded = " + this.mQsPanel.isExpanded());
            return;
        }
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "Start show Edit");
        this.mQsPanel.showEdit(this.mEdit);
        OnScreenFingerprintControl.getInstanace(this.mContext).hideFingerprintIconTemporarily("ColorQSFooterImpl, Edit QS");
    }

    private void startSettingsActivity() {
        this.mActivityStarter.startActivity(new Intent("android.settings.SETTINGS"), true);
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        updateForLeftHole();
    }

    private final class SettingsObserver extends AbstractObserver {
        @Override // com.coloros.systemui.common.observer.AbstractObserver
        protected String getKey() {
            return ColorQSFooterImpl.SETTING_APPLICATION_DISABLED_STATE;
        }

        private SettingsObserver() {
        }

        @Override // com.coloros.systemui.common.observer.AbstractObserver
        protected Uri getUri(Context context) {
            return MultiUserContentHelper.getSecureUri(this.mKey);
        }

        @Override // com.coloros.systemui.common.observer.AbstractObserver
        protected void onChange(boolean z) {
            super.onChange(z);
            if (ColorQSFooterImpl.this.mColorSettingsButton != null) {
                ColorQSFooterImpl.this.hideSettings();
            }
        }
    }

    private void updateForLeftHole() {
        if (!Util.isLeftHoleExist() || Util.isLandscape(this.mContext)) {
            OppoClock oppoClock = this.mClockView;
            if (oppoClock != null) {
                oppoClock.setVisibility(8);
                return;
            }
            return;
        }
        OppoClock oppoClock2 = this.mClockView;
        if (oppoClock2 != null) {
            oppoClock2.setTypeface(Util.getCommonColorFont());
        }
        OppoClock oppoClock3 = this.mClockView;
        if (oppoClock3 != null) {
            oppoClock3.setVisibility(0);
        }
    }
}
