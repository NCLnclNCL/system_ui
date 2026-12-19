package com.coloros.systemui.qs;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.os.UserManager;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import com.android.internal.util.UserIcons;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.settingslib.drawable.UserIconDrawable;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.qs.QSDetail;
import com.android.systemui.qs.QSPanel;
import com.android.systemui.qs.QSTileHost;
import com.android.systemui.qs.TouchAnimator;
import com.android.systemui.statusbar.policy.ConfigurationController;
import com.android.systemui.statusbar.policy.UserInfoController;
import com.android.systemui.util.InjectionInflationController;
import com.color.compat.os.UserManagerNative;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.qs.helper.ColorQSFontHelper;
import com.coloros.systemui.qs.helper.QsStatisticUtil;
import com.coloros.systemui.qs.helper.UserSwitcherControllerHelper;
import com.coloros.systemui.qs.widget.CircleDrawable;
import com.coloros.systemui.qs.widget.ColorQSClockView;
import com.coloros.systemui.qs.widget.ColorQSDateView;
import com.coloros.systemui.qs.widget.ColorQSMultiUserSwitch;
import com.coloros.systemui.qs.widget.ColorQSSecurityText;
import com.coloros.systemui.qs.widget.ColorQSWeather;
import javax.inject.Inject;
import javax.inject.Named;

/* JADX INFO: loaded from: classes2.dex */
public class ColorQSExpandImpl extends FrameLayout implements ColorQSExpand, View.OnClickListener, UserInfoController.OnUserInfoChangedListener, ConfigurationController.ConfigurationListener {
    private static final String ACTION_WEATHER = "com.oppo.action.oppoWeather";
    private static final float EXPEND_ANIMATOR_END_DELAY = 0.2f;
    private static final float EXPEND_ANIMATOR_START_DELAY = 0.4f;
    private static final String TAG = "QSExpandImpl";
    private ActivityStarter mActivityStarter;
    private ColorQSClockView mClockView;
    private ColorQSSecurityText mColorQSSecurityView;
    private Context mContext;
    private ColorQSDateView mDateView;
    private boolean mExpanded;
    private float mExpansionAmount;
    private boolean mListening;
    private ImageView mMultiUserAvatar;
    private ColorQSMultiUserSwitch mMultiUserSwitch;
    protected TouchAnimator mQSExpandAnimator;
    private final UserInfoController mUserInfoController;
    private ColorQSWeather mWeatherView;

    @Inject
    public ColorQSExpandImpl(@Named(InjectionInflationController.VIEW_CONTEXT) Context context, AttributeSet attributeSet, ActivityStarter activityStarter, UserInfoController userInfoController) {
        super(context, attributeSet);
        this.mActivityStarter = activityStarter;
        this.mUserInfoController = userInfoController;
        this.mContext = context;
    }

    public ColorQSExpandImpl(@NonNull Context context, @Nullable AttributeSet attributeSet) {
        this(context, attributeSet, (ActivityStarter) Dependency.get(ActivityStarter.class), (UserInfoController) Dependency.get(UserInfoController.class));
    }

    public ColorQSSecurityText getColorQSSecurityView() {
        return this.mColorQSSecurityView;
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mMultiUserSwitch = (ColorQSMultiUserSwitch) findViewById(R.id.multi_user_switch);
        this.mMultiUserAvatar = (ImageView) this.mMultiUserSwitch.findViewById(R.id.multi_user_avatar);
        this.mWeatherView = (ColorQSWeather) findViewById(R.id.color_weather);
        this.mClockView = (ColorQSClockView) findViewById(R.id.color_qs_clock);
        this.mColorQSSecurityView = (ColorQSSecurityText) findViewById(R.id.color_security);
        this.mWeatherView.setOnClickListener(this);
        this.mDateView = (ColorQSDateView) findViewById(R.id.color_date);
        this.mDateView.setOnClickListener(this);
        updateExpandAnimator();
        updateEverything();
        updateFontSize();
    }

    @Override // android.view.ViewGroup, android.view.View
    public boolean dispatchTouchEvent(MotionEvent motionEvent) {
        if (SuperPowerSaveHelper.getInstance().isSuperPowerSaveModel()) {
            return false;
        }
        return super.dispatchTouchEvent(motionEvent);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).addCallback(this);
        this.mUserInfoController.addCallback(this);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        this.mUserInfoController.removeCallback(this);
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).removeCallback(this);
        super.onDetachedFromWindow();
    }

    @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
    public void onConfigChanged(Configuration configuration) {
        updateExpandAnimator();
        ((ColorQSFontHelper) ColorOSSystemUiManager.getInstance().getComponent(ColorQSFontHelper.class)).setFontScale(configuration.fontScale);
        updateFontSize();
    }

    private void updateFontSize() {
        this.mColorQSSecurityView.setTextSize(((ColorQSFontHelper) ColorOSSystemUiManager.getInstance().getComponent(ColorQSFontHelper.class)).getAdapterTextSizeSp(4));
        this.mWeatherView.setTextSize(((ColorQSFontHelper) ColorOSSystemUiManager.getInstance().getComponent(ColorQSFontHelper.class)).getAdapterTextSizeSp(3));
    }

    private void updateExpandAnimator() {
        this.mQSExpandAnimator = createQSExpandAnimator();
    }

    @androidx.annotation.Nullable
    private TouchAnimator createQSExpandAnimator() {
        return new TouchAnimator.Builder().addFloat(this.mWeatherView, "alpha", 0.0f, 1.0f).addFloat(this.mMultiUserSwitch, "alpha", 0.0f, 1.0f).addFloat(this.mClockView, "alpha", 0.0f, 1.0f).addFloat(this.mColorQSSecurityView, "alpha", 0.0f, 1.0f).addFloat(this.mDateView, "alpha", 0.0f, 1.0f).setStartDelay(0.4f).setEndDelay(0.2f).build();
    }

    @Override // com.coloros.systemui.qs.ColorQSExpand
    public void setQSPanel(QSPanel qSPanel) {
        if (qSPanel != null) {
            this.mMultiUserSwitch.setQsPanel(qSPanel);
        }
    }

    @Override // com.coloros.systemui.qs.ColorQSExpand
    public void setQsDetail(QSDetail qSDetail) {
        if (qSDetail != null) {
            this.mMultiUserSwitch.setQsDetail(qSDetail);
        }
    }

    public void setHost(QSTileHost qSTileHost) {
        this.mColorQSSecurityView.setHostEnvironment(qSTileHost);
        ((UserSwitcherControllerHelper) ColorOSSystemUiManager.getInstance().getComponent(UserSwitcherControllerHelper.class)).setHostEnvironment(qSTileHost);
    }

    @Override // com.coloros.systemui.qs.ColorQSExpand
    public void setListening(boolean z) {
        if (z == this.mListening) {
            return;
        }
        this.mListening = z;
        this.mColorQSSecurityView.setListening(z);
        this.mWeatherView.setListening(z);
    }

    @Override // com.coloros.systemui.qs.ColorQSExpand
    public void setKeyguardShowing(boolean z) {
        setExpansion(this.mExpansionAmount);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (view == this.mWeatherView) {
            Intent intent = new Intent();
            intent.setAction(ACTION_WEATHER);
            intent.addFlags(603979776);
            this.mActivityStarter.postStartActivityDismissingKeyguard(intent, 0);
            QsStatisticUtil.collectShortcutsCenterEvent(this.mContext, "weather_click");
            return;
        }
        if (view == this.mDateView) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "Date Button------------Clicked");
            Intent intent2 = new Intent();
            if (!FeatureOption.isOppoVersionExp()) {
                intent2.setClassName("com.coloros.calendar", "com.coloros.calendar.LaunchActivity");
                intent2.putExtra("KEY_CHECK_PASSWORD", true);
            } else {
                intent2.setClassName("com.google.android.calendar", "com.google.android.calendar.AllInOneCalendarActivity");
                intent2.addFlags(32768);
            }
            intent2.addFlags(268435456);
            this.mActivityStarter.postStartActivityDismissingKeyguard(intent2, 0);
            QsStatisticUtil.collectShortcutsCenterEvent(this.mContext, "date_click");
        }
    }

    @Override // com.coloros.systemui.qs.ColorQSExpand
    public void setExpansion(float f) {
        this.mExpansionAmount = f;
        TouchAnimator touchAnimator = this.mQSExpandAnimator;
        if (touchAnimator != null) {
            touchAnimator.setPosition(f);
        }
    }

    @Override // com.coloros.systemui.qs.ColorQSExpand
    public void setExpanded(boolean z) {
        if (this.mExpanded == z) {
            return;
        }
        this.mExpanded = z;
        updateEverything();
    }

    public void updateEverything() {
        post(new Runnable() { // from class: com.coloros.systemui.qs.-$$Lambda$ColorQSExpandImpl$xzDRX3iVdOiY44u6Bxh-U1hUzso
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$updateEverything$0$ColorQSExpandImpl();
            }
        });
    }

    public /* synthetic */ void lambda$updateEverything$0$ColorQSExpandImpl() {
        boolean zIsSuperPowerSaveModel = SuperPowerSaveHelper.getInstance().isSuperPowerSaveModel();
        this.mMultiUserSwitch.setVisibility((!showUserSwitcher() || zIsSuperPowerSaveModel) ? 4 : 0);
        ColorQSMultiUserSwitch colorQSMultiUserSwitch = this.mMultiUserSwitch;
        colorQSMultiUserSwitch.setClickable(colorQSMultiUserSwitch.getVisibility() == 0);
        this.mClockView.setVisibility(this.mExpanded ? 0 : 4);
        ColorQSClockView colorQSClockView = this.mClockView;
        colorQSClockView.setClickable(colorQSClockView.getVisibility() == 0);
        this.mWeatherView.setVisibility((!this.mExpanded || zIsSuperPowerSaveModel) ? 4 : 0);
        ColorQSWeather colorQSWeather = this.mWeatherView;
        colorQSWeather.setClickable(this.mExpanded && colorQSWeather.getVisibility() == 0);
        this.mDateView.setVisibility(this.mExpanded ? 0 : 4);
        ColorQSDateView colorQSDateView = this.mDateView;
        colorQSDateView.setClickable(this.mExpanded && colorQSDateView.getVisibility() == 0);
        setClickable(false);
    }

    private boolean showUserSwitcher() {
        return UserManagerNative.canShowMultiUserEntry(this.mContext, ActivityManager.getCurrentUser()) && this.mExpanded && this.mMultiUserSwitch.isMultiUserEnabled();
    }

    @Override // com.android.systemui.statusbar.policy.UserInfoController.OnUserInfoChangedListener
    public void onUserInfoChanged(String str, Drawable drawable, String str2) {
        if (drawable == null) {
            return;
        }
        if (UserManager.get(this.mContext).isGuestUser(KeyguardUpdateMonitor.getCurrentUser()) && !(drawable instanceof UserIconDrawable)) {
            drawable = drawable.getConstantState().newDrawable(this.mContext.getResources()).mutate();
            drawable.setColorFilter(this.mContext.getResources().getColor(R.color.status_bar_qs_user_icon_default_gray, null), PorterDuff.Mode.XOR);
            drawable.setBounds(0, 0, drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight());
        }
        this.mMultiUserAvatar.setImageDrawable(new CircleDrawable(getResources(), UserIcons.convertToBitmap(drawable)));
    }
}
