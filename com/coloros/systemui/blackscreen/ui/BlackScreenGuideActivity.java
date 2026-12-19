package com.coloros.systemui.blackscreen.ui;

import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManagerGlobal;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.android.systemui.R;
import com.color.support.widget.ColorButton;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.blackscreen.controller.BlackScreenController;
import com.coloros.systemui.blackscreen.utils.BlackScreenStorageUtil;
import com.coloros.systemui.common.util.StatusBarUtils;

/* JADX INFO: loaded from: classes2.dex */
public class BlackScreenGuideActivity extends AppCompatActivity {
    private static final int DEFAULT_DENSITY_DPI = 480;
    private static final int DEFAULT_DENSITY_METRICS_DIVIDER = 160;
    private static final int DIMEN_BTN_ENABLE = 14;
    private static final int DIMEN_BTN_MARGIN_BOTTOM = 36;
    private static final int DIMEN_DESC = 12;
    private static final int DIMEN_DESC_MARGIN_TOP = 8;
    private static final int DIMEN_DESC_MAX_WIDTH = 280;
    private static final int DIMEN_TITLE = 30;
    private static final int DIMEN_TITLE_MARGIN_TOP = 111;
    private static final String TAG = "BlackScreenGuideActivity";
    private ColorButton mBtnEnable;
    private int mInitialDisplayDensity = 0;
    private TextView mTvDesc;
    private TextView mTvTitle;

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "onCreate()");
        setDefaultDisplay(this);
        setContentView(R.layout.black_screen_guide);
        StatusBarUtils.setStatusBarVisibility(this);
        initView();
        initDimens();
    }

    private void initView() {
        this.mTvTitle = (TextView) findViewById(R.id.tvTitle);
        this.mTvDesc = (TextView) findViewById(R.id.tvDesc);
        this.mBtnEnable = (ColorButton) findViewById(R.id.btnEnable);
        this.mBtnEnable.setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.blackscreen.ui.-$$Lambda$BlackScreenGuideActivity$QaQJ_FC_GU82mqRifdGO4nl6NKc
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.onEnableBtnClick(view);
            }
        });
    }

    private void initDimens() {
        int i = this.mInitialDisplayDensity / 160;
        this.mTvTitle.setTextSize(0, i * 30);
        this.mTvDesc.setTextSize(0, i * 12);
        this.mTvDesc.setMaxWidth(i * DIMEN_DESC_MAX_WIDTH);
        this.mBtnEnable.setTextSize(0, i * 14);
        ((RelativeLayout.LayoutParams) this.mTvTitle.getLayoutParams()).topMargin = i * 111;
        ((RelativeLayout.LayoutParams) this.mTvDesc.getLayoutParams()).topMargin = i * 8;
        ((RelativeLayout.LayoutParams) this.mBtnEnable.getLayoutParams()).bottomMargin = i * 36;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onEnableBtnClick(View view) {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "onEnableBtnClick()");
        BlackScreenController.getInstance().enableBlackScreenMode();
        BlackScreenStorageUtil.saveGuideShownRecord(this);
        finish();
    }

    public static void startActivity(Context context) {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "startActivity()");
        Intent intent = new Intent();
        intent.setClass(context, BlackScreenGuideActivity.class);
        intent.addFlags(270532608);
        context.startActivity(intent);
    }

    public void setDefaultDisplay(Context context) {
        Configuration configuration = context.getResources().getConfiguration();
        try {
            this.mInitialDisplayDensity = WindowManagerGlobal.getWindowManagerService().getInitialDisplayDensity(0);
        } catch (Exception unused) {
            LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "getInitialDisplayDensity exception");
            this.mInitialDisplayDensity = DEFAULT_DENSITY_DPI;
        }
        configuration.densityDpi = this.mInitialDisplayDensity;
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, " initialDisplayDensity = " + this.mInitialDisplayDensity);
        context.getResources().updateConfiguration(configuration, context.getResources().getDisplayMetrics());
    }
}
