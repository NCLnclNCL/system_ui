package com.coloros.systemui.aod.aodclock.settings;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;
import color.support.design.widget.ColorAppBarLayout;
import color.support.v7.widget.Toolbar;
import com.android.systemui.R;
import com.color.support.widget.ColorButton;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.settings.signature.AodSignatureSettingFragment;
import com.coloros.systemui.aod.aodclock.settings.signature.constant.AodSignatureData;
import com.coloros.systemui.aod.aodclock.settings.signature.view.PreviewSignatureLayout;
import com.coloros.systemui.common.util.WindowInsetsUtil;
import com.coloros.systemui.keyguard.util.KeyguardUtils;

/* JADX INFO: loaded from: classes2.dex */
public class AodSignatureSettingActivity extends AppCompatActivity implements View.OnClickListener {
    private static final String TAG = "AodSettingActivity";
    private ActionBar mActionBar;
    private ColorButton mApplyButton;
    private FrameLayout mControlLayout;
    private boolean mIsShowAodStyle = true;
    private Context mKeyboardContext;
    private PreviewSignatureLayout mPreviewLayout;
    private View mSpacing;

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.aod_signature_preview_layout);
        this.mKeyboardContext = KeyguardUtils.updateDisplayConfiguration(this);
        initToolBar();
        initView();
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
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onPause() {
        super.onPause();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "onDestroy: ");
        super.onDestroy();
    }

    private void initView() {
        AodSignatureData.getInstance(this).checkInitAodData();
        AodSignatureData.getInstance(this).initPreviewData();
        FragmentTransaction fragmentTransactionBeginTransaction = getSupportFragmentManager().beginTransaction();
        fragmentTransactionBeginTransaction.replace(R.id.content, new AodSignatureSettingFragment());
        fragmentTransactionBeginTransaction.commit();
        this.mPreviewLayout = (PreviewSignatureLayout) findViewById(R.id.review_layout);
        AodSignatureData aodSignatureData = AodSignatureData.getInstance(this);
        final PreviewSignatureLayout previewSignatureLayout = this.mPreviewLayout;
        previewSignatureLayout.getClass();
        aodSignatureData.setSignatureChangeListener(new AodSignatureData.SignatureListener() { // from class: com.coloros.systemui.aod.aodclock.settings.-$$Lambda$_GnT5pZGilR0HSo-Ohh64lusq2U
            @Override // com.coloros.systemui.aod.aodclock.settings.signature.constant.AodSignatureData.SignatureListener
            public final void signatureChnage() {
                previewSignatureLayout.updateSignature();
            }
        });
        LinearLayout linearLayout = (LinearLayout) findViewById(R.id.aod_show_layout);
        this.mApplyButton = (ColorButton) findViewById(R.id.aod_setting_button);
        if (RealmeFeatureOption.isRealme()) {
            this.mApplyButton.setText(R.string.save);
        }
        linearLayout.setOnClickListener(this);
        this.mApplyButton.setOnClickListener(this);
        this.mSpacing = findViewById(R.id.spacing);
        this.mControlLayout = (FrameLayout) findViewById(R.id.content);
        LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) this.mPreviewLayout.getLayoutParams();
        layoutParams.height = (int) this.mKeyboardContext.getResources().getDimension(R.dimen.aod_signture_height);
        layoutParams.width = (int) this.mKeyboardContext.getResources().getDimension(R.dimen.aod_signture_width);
        ((LinearLayout.LayoutParams) this.mControlLayout.getLayoutParams()).height = (int) this.mKeyboardContext.getResources().getDimension(R.dimen.aod_clock_tab_container_height);
        LinearLayout.LayoutParams layoutParams2 = (LinearLayout.LayoutParams) ((BlurBottomButtonLayout) findViewById(R.id.aod_bottom_button)).getLayoutParams();
        layoutParams2.height = (int) this.mKeyboardContext.getResources().getDimension(R.dimen.aod_clock_apply_container_height);
        layoutParams2.setMargins(0, 0, 0, (int) this.mKeyboardContext.getResources().getDimension(R.dimen.aod_clock_apply_container_magrin_bottom));
        RelativeLayout.LayoutParams layoutParams3 = (RelativeLayout.LayoutParams) this.mApplyButton.getLayoutParams();
        layoutParams3.width = (int) this.mKeyboardContext.getResources().getDimension(R.dimen.aod_clock_apply_btn_width);
        layoutParams3.height = (int) this.mKeyboardContext.getResources().getDimension(R.dimen.aod_clock_apply_btn_height);
        this.mApplyButton.setTextSize(0, this.mKeyboardContext.getResources().getDimension(R.dimen.aod_clock_apply_btn_text_size));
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
                new Handler().postDelayed(new Runnable() { // from class: com.coloros.systemui.aod.aodclock.settings.-$$Lambda$AodSignatureSettingActivity$zfPpc7NoKsIpTnu_GV4QRT5eP68
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onClick$0$AodSignatureSettingActivity();
                    }
                }, 50L);
                break;
            case R.id.aod_show_layout /* 2131361971 */:
                if (this.mIsShowAodStyle) {
                    this.mIsShowAodStyle = false;
                    this.mActionBar.setDisplayHomeAsUpEnabled(false);
                    animateGone(this.mSpacing);
                    animateGone(this.mControlLayout);
                    this.mApplyButton.animate().alpha(0.0f).setDuration(getResources().getInteger(R.integer.oppo_animation_time_move)).setInterpolator(AnimationUtils.loadInterpolator(this, R.interpolator.oppo_curve_opacity_inout)).setListener(new AnimatorListenerAdapter() { // from class: com.coloros.systemui.aod.aodclock.settings.AodSignatureSettingActivity.1
                        @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                        public void onAnimationEnd(Animator animator) {
                            super.onAnimationEnd(animator);
                            AodSignatureSettingActivity.this.mApplyButton.setVisibility(8);
                        }
                    });
                } else {
                    this.mIsShowAodStyle = true;
                    this.mActionBar.setDisplayHomeAsUpEnabled(true);
                    animateVisiable(this.mSpacing);
                    animateVisiable(this.mControlLayout);
                    this.mApplyButton.setAlpha(0.0f);
                    this.mApplyButton.setVisibility(0);
                    this.mApplyButton.animate().alpha(1.0f).setDuration(getResources().getInteger(R.integer.oppo_animation_time_move)).setInterpolator(AnimationUtils.loadInterpolator(this, R.interpolator.oppo_curve_opacity_in)).setListener(null);
                }
                break;
        }
    }

    public /* synthetic */ void lambda$onClick$0$AodSignatureSettingActivity() {
        AodSignatureData.getInstance(this).settingApply(this);
        finish();
    }

    @Override // android.app.Activity
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.aod_clock_style_close_slide_enter, R.anim.aod_clock_style_close_slide_exit);
    }

    public void animateVisiable(View view) {
        view.setAlpha(0.0f);
        view.setVisibility(0);
        view.animate().alpha(1.0f).setDuration(getResources().getInteger(R.integer.oppo_animation_time_move)).setInterpolator(AnimationUtils.loadInterpolator(this, R.interpolator.oppo_curve_opacity_in)).setListener(null);
    }

    public void animateGone(final View view) {
        view.animate().alpha(0.0f).setDuration(getResources().getInteger(R.integer.oppo_animation_time_move)).setInterpolator(AnimationUtils.loadInterpolator(this, R.interpolator.oppo_curve_opacity_inout)).setListener(new AnimatorListenerAdapter() { // from class: com.coloros.systemui.aod.aodclock.settings.AodSignatureSettingActivity.2
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                super.onAnimationEnd(animator);
                view.setVisibility(8);
            }
        });
    }
}
