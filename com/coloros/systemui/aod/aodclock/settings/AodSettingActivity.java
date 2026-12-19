package com.coloros.systemui.aod.aodclock.settings;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AnimationUtils;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import color.support.design.widget.ColorAppBarLayout;
import color.support.v7.widget.Toolbar;
import com.android.systemui.R;
import com.color.support.widget.ColorButton;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.constant.AodConstants;
import com.coloros.systemui.aod.aodclock.settings.battery.PreviewBatteryLayout;
import com.coloros.systemui.aod.aodclock.settings.clock.ClockFrameLayout;
import com.coloros.systemui.aod.aodclock.settings.clock.PreviewClockLayout;
import com.coloros.systemui.aod.aodclock.settings.date.PreviewDateLayout;
import com.coloros.systemui.aod.aodclock.util.CommonUtils;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.receiver.IReceiverListener;
import com.coloros.systemui.common.receiver.ThemeReceiver;
import com.coloros.systemui.common.util.WindowInsetsUtil;
import com.coloros.systemui.keyguard.util.KeyguardUtils;

/* JADX INFO: loaded from: classes2.dex */
public class AodSettingActivity extends AppCompatActivity implements View.OnClickListener, IReceiverListener {
    private static final String TAG = "AodSettingActivity";
    private ActionBar mActionBar;
    private ColorButton mApplyButton;
    private ClockFrameLayout mClockTabLayout;
    private boolean mIsShowAodStyle = true;
    private Context mKeyboardContext;
    private PreviewBatteryLayout mPreviewBatteryLayout;
    private PreviewClockLayout mPreviewClockLayout;
    private PreviewDateLayout mPreviewDateLayout;

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.aod_preview_layout);
        this.mKeyboardContext = KeyguardUtils.updateDisplayConfiguration(this);
        MultiUserContentHelper.setSecureIntValue(this, AodConstants.AOD_PREVIEW_CLOCK_MODE, MultiUserContentHelper.getSecureIntValue(this, AodConstants.AOD_CLOCK_MODE, 1000));
        ThemeReceiver.getInstance().addListener(this);
        initToolBar();
        initView();
        this.mClockTabLayout.setPagerAdapter(getSupportFragmentManager());
    }

    private void initToolBar() {
        Toolbar toolbar = (Toolbar) findViewById(R.id.aod_toolbar);
        ((LinearLayout.LayoutParams) toolbar.getLayoutParams()).height = (int) this.mKeyboardContext.getResources().getDimension(R.dimen.toolBarHeightLarge);
        setSupportActionBar(toolbar);
        this.mActionBar = getSupportActionBar();
        ActionBar actionBar = this.mActionBar;
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            this.mActionBar.setDisplayShowTitleEnabled(false);
        }
        ((ColorAppBarLayout) findViewById(R.id.aod_preview_app_bar_layout)).setPadding(0, WindowInsetsUtil.getStatusBarHeight(this), 0, 0);
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        Window window = getWindow();
        window.getDecorView().setSystemUiVisibility(1284);
        window.setFlags(1024, 1024);
        window.clearFlags(2048);
        WindowManager.LayoutParams attributes = getWindow().getAttributes();
        attributes.layoutInDisplayCutoutMode = 1;
        window.setAttributes(attributes);
        PreviewClockLayout previewClockLayout = this.mPreviewClockLayout;
        if (previewClockLayout != null) {
            previewClockLayout.refreshVerticalPreview();
        }
        PreviewDateLayout previewDateLayout = this.mPreviewDateLayout;
        if (previewDateLayout != null) {
            previewDateLayout.setPreviewVisiable();
        }
        PreviewBatteryLayout previewBatteryLayout = this.mPreviewBatteryLayout;
        if (previewBatteryLayout != null) {
            previewBatteryLayout.setPreviewVisiable();
        }
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        ThemeReceiver.getInstance().removeListener(this);
        PreviewClockLayout previewClockLayout = this.mPreviewClockLayout;
        if (previewClockLayout != null) {
            previewClockLayout.clear();
        }
        PreviewBatteryLayout previewBatteryLayout = this.mPreviewBatteryLayout;
        if (previewBatteryLayout != null) {
            previewBatteryLayout.clear();
        }
        ClockFrameLayout clockFrameLayout = this.mClockTabLayout;
        if (clockFrameLayout != null) {
            clockFrameLayout.unRegisterAodClockModeObserver();
        }
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "onDestroy: ");
        super.onDestroy();
    }

    private void initView() {
        LinearLayout linearLayout = (LinearLayout) findViewById(R.id.aod_show_layout);
        this.mApplyButton = (ColorButton) findViewById(R.id.aod_setting_button);
        if (RealmeFeatureOption.isRealme()) {
            this.mApplyButton.setText(R.string.save);
        }
        this.mClockTabLayout = (ClockFrameLayout) findViewById(R.id.layout_clock_tab);
        this.mPreviewDateLayout = (PreviewDateLayout) findViewById(R.id.date_layout);
        linearLayout.setOnClickListener(this);
        this.mApplyButton.setOnClickListener(this);
        this.mPreviewClockLayout = (PreviewClockLayout) findViewById(R.id.clock_layout);
        this.mPreviewBatteryLayout = (PreviewBatteryLayout) findViewById(R.id.battery_layout);
        setViewMargin(this.mPreviewClockLayout, 0, R.dimen.aod_clock_preview_margin_top, 0, 0);
        setViewMargin(this.mPreviewBatteryLayout, 0, R.dimen.aod_clock_common_margin_top, 0, 0);
        LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) this.mClockTabLayout.getLayoutParams();
        int iDpToPixels = (int) CommonUtils.dpToPixels(this.mKeyboardContext, 16.0f);
        layoutParams.height = (int) this.mKeyboardContext.getResources().getDimension(R.dimen.aod_clock_tab_container_height);
        layoutParams.setMargins(0, 0, 0, iDpToPixels);
        LinearLayout.LayoutParams layoutParams2 = (LinearLayout.LayoutParams) ((BlurBottomButtonLayout) findViewById(R.id.aod_bottom_button)).getLayoutParams();
        layoutParams2.height = (int) this.mKeyboardContext.getResources().getDimension(R.dimen.aod_clock_apply_container_height);
        layoutParams2.setMargins(0, 0, 0, (int) this.mKeyboardContext.getResources().getDimension(R.dimen.aod_clock_apply_container_magrin_bottom));
        RelativeLayout.LayoutParams layoutParams3 = (RelativeLayout.LayoutParams) this.mApplyButton.getLayoutParams();
        layoutParams3.width = (int) this.mKeyboardContext.getResources().getDimension(R.dimen.aod_clock_apply_btn_width);
        layoutParams3.height = (int) this.mKeyboardContext.getResources().getDimension(R.dimen.aod_clock_apply_btn_height);
        this.mApplyButton.setTextSize(0, this.mKeyboardContext.getResources().getDimension(R.dimen.aod_clock_apply_btn_text_size));
    }

    private LinearLayout.LayoutParams setViewMargin(View view, int i, int i2, int i3, int i4) {
        LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) view.getLayoutParams();
        layoutParams.setMargins(i == 0 ? 0 : (int) this.mKeyboardContext.getResources().getDimension(i), i2 == 0 ? 0 : (int) this.mKeyboardContext.getResources().getDimension(i2), i3 == 0 ? 0 : (int) this.mKeyboardContext.getResources().getDimension(i3), i4 != 0 ? (int) this.mKeyboardContext.getResources().getDimension(i4) : 0);
        return layoutParams;
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        if (menuItem.getItemId() == 16908332) {
            finish();
        }
        return super.onOptionsItemSelected(menuItem);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.aod_setting_button /* 2131361970 */:
                MultiUserContentHelper.setSecureIntValue(this, AodConstants.AOD_CLOCK_MODE, MultiUserContentHelper.getSecureIntValue(this, AodConstants.AOD_PREVIEW_CLOCK_MODE, 1000));
                new Handler().postDelayed(new Runnable() { // from class: com.coloros.systemui.aod.aodclock.settings.-$$Lambda$BoS-0wyAgISPM7QUsYLhVrEJSPE
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.finish();
                    }
                }, 50L);
                break;
            case R.id.aod_show_layout /* 2131361971 */:
                if (this.mIsShowAodStyle) {
                    this.mIsShowAodStyle = false;
                    this.mActionBar.setDisplayHomeAsUpEnabled(false);
                    this.mClockTabLayout.animateGone();
                    this.mApplyButton.animate().alpha(0.0f).setDuration(getResources().getInteger(R.integer.oppo_animation_time_move)).setInterpolator(AnimationUtils.loadInterpolator(this, R.interpolator.oppo_curve_opacity_inout)).setListener(new AnimatorListenerAdapter() { // from class: com.coloros.systemui.aod.aodclock.settings.AodSettingActivity.1
                        @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                        public void onAnimationEnd(Animator animator) {
                            super.onAnimationEnd(animator);
                            AodSettingActivity.this.mApplyButton.setVisibility(8);
                        }
                    });
                } else {
                    this.mIsShowAodStyle = true;
                    this.mActionBar.setDisplayHomeAsUpEnabled(true);
                    this.mClockTabLayout.animateVisiable();
                    this.mApplyButton.setAlpha(0.0f);
                    this.mApplyButton.setVisibility(0);
                    this.mApplyButton.animate().alpha(1.0f).setDuration(getResources().getInteger(R.integer.oppo_animation_time_move)).setInterpolator(AnimationUtils.loadInterpolator(this, R.interpolator.oppo_curve_opacity_in)).setListener(null);
                }
                break;
        }
    }

    @Override // com.coloros.systemui.common.receiver.IReceiverListener
    public void onReceive(Context context, Intent intent) {
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "finishAndRemoveTask: ");
        finishAndRemoveTask();
    }

    @Override // android.app.Activity
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.aod_clock_style_close_slide_enter, R.anim.aod_clock_style_close_slide_exit);
    }
}
