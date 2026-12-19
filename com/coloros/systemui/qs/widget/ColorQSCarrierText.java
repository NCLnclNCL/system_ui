package com.coloros.systemui.qs.widget;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.database.ContentObserver;
import android.graphics.Typeface;
import android.os.Handler;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.View;
import android.widget.TextView;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.statusbar.policy.NetworkController;
import com.color.compat.provider.ColorSettings;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.multiluser.MultiUserReceiver;
import com.coloros.systemui.common.util.NetworkServiceProxy;
import com.coloros.systemui.qs.ColorQSCarrierTextController;

/* JADX INFO: loaded from: classes2.dex */
public class ColorQSCarrierText extends TextView implements NetworkController.SignalCallback, View.OnClickListener {
    private static final String DATA_USAGE_SETTINGS = "oppo.datausage.settings.DATA_USAGE_SETTINGS";
    private static final String TAG = "ColorQSCarrierText";
    private final ActivityStarter mActivityStarter;
    private boolean mAirplaneMode;
    private boolean mAnySimReady;
    private ColorQSCarrierTextController.CarrierTextCallback mCarrierTextCallback;
    private ColorQSCarrierTextController mCarrierTextController;
    private CharSequence mDataUsageString;
    private ContentObserver mDateUsageObserver;
    private boolean mDateUsageShow;
    private CharSequence mLastText;
    private boolean mListening;

    public ColorQSCarrierText(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, (ActivityStarter) Dependency.get(ActivityStarter.class));
    }

    public ColorQSCarrierText(Context context, AttributeSet attributeSet, ActivityStarter activityStarter) {
        super(context, attributeSet);
        this.mDateUsageShow = false;
        this.mLastText = "";
        this.mCarrierTextCallback = new ColorQSCarrierTextController.CarrierTextCallback() { // from class: com.coloros.systemui.qs.widget.ColorQSCarrierText.1
            @Override // com.coloros.systemui.qs.ColorQSCarrierTextController.CarrierTextCallback
            public void updateCarrierInfo(ColorQSCarrierTextController.ColorCarrierTextCallbackInfo colorCarrierTextCallbackInfo) {
                ColorQSCarrierText.this.mAnySimReady = colorCarrierTextCallbackInfo.anySimReady;
                ColorQSCarrierText.this.mAirplaneMode = colorCarrierTextCallbackInfo.airplaneMode;
                ColorQSCarrierText.this.mDataUsageString = colorCarrierTextCallbackInfo.dataUsage;
                if (!ColorQSCarrierText.this.mDateUsageShow || colorCarrierTextCallbackInfo.airplaneMode || !colorCarrierTextCallbackInfo.anySimReady || TextUtils.isEmpty(colorCarrierTextCallbackInfo.dataUsage) || !NetworkServiceProxy.isAnySimEnabled(ColorQSCarrierText.this.mContext)) {
                    if (ColorQSCarrierText.this.mLastText.equals(colorCarrierTextCallbackInfo.carrierText)) {
                        return;
                    }
                    LogUtil.normal(LogUtil.TAG_STATUSBAR, ColorQSCarrierText.TAG, "updateCarrierInfo carrierText: " + ((Object) colorCarrierTextCallbackInfo.carrierText) + " mLastText: " + ((Object) ColorQSCarrierText.this.mLastText));
                    ColorQSCarrierText.this.setText(colorCarrierTextCallbackInfo.carrierText);
                    ColorQSCarrierText.this.setClickable(false);
                    ColorQSCarrierText.this.mLastText = !TextUtils.isEmpty(colorCarrierTextCallbackInfo.carrierText) ? colorCarrierTextCallbackInfo.carrierText : "";
                    return;
                }
                if (ColorQSCarrierText.this.mLastText.equals(colorCarrierTextCallbackInfo.dataUsage)) {
                    return;
                }
                LogUtil.normal(LogUtil.TAG_STATUSBAR, ColorQSCarrierText.TAG, "updateCarrierInfo dataUsage: " + colorCarrierTextCallbackInfo.dataUsage + " mLastText: " + ((Object) ColorQSCarrierText.this.mLastText));
                ColorQSCarrierText.this.setText(colorCarrierTextCallbackInfo.dataUsage);
                ColorQSCarrierText.this.setClickable(MultiUserReceiver.getInstance().getCurrentUserId() == 0);
                ColorQSCarrierText.this.mLastText = colorCarrierTextCallbackInfo.dataUsage;
            }
        };
        this.mDateUsageObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.qs.widget.ColorQSCarrierText.2
            @Override // android.database.ContentObserver
            public void onChange(boolean z) {
                ColorQSCarrierText colorQSCarrierText = ColorQSCarrierText.this;
                colorQSCarrierText.mDateUsageShow = Settings.System.getIntForUser(colorQSCarrierText.mContext.getContentResolver(), ColorSettings.System.OPPO_DISAPLAY_CALCULATE_DATA_TRAFFIC, 0, ActivityManager.getCurrentUser()) == 1;
                ColorQSCarrierText.this.mCarrierTextController.setShowDateUsage(ColorQSCarrierText.this.mDateUsageShow);
                ColorQSCarrierText.this.updateEverything();
            }
        };
        this.mActivityStarter = activityStarter;
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        String string = getResources().getString(R.string.qs_carrier_separator);
        String string2 = getResources().getString(R.string.qs_carrier_no_sim_separator);
        this.mCarrierTextController = ColorQSCarrierTextController.getInstance(this.mContext);
        this.mCarrierTextController.setSeparator(string2, string);
        setOnClickListener(this);
    }

    @Override // android.widget.TextView, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        registerDataUsageObserver();
        this.mCarrierTextController.setListening(this.mCarrierTextCallback);
        this.mCarrierTextController.setShowDateUsage(this.mDateUsageShow);
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.mCarrierTextController.setListening(null);
        this.mContext.getContentResolver().unregisterContentObserver(this.mDateUsageObserver);
    }

    private void registerDataUsageObserver() {
        this.mAirplaneMode = Settings.Global.getInt(this.mContext.getContentResolver(), "airplane_mode_on", 0) == 1;
        this.mDateUsageShow = Settings.System.getIntForUser(this.mContext.getContentResolver(), ColorSettings.System.OPPO_DISAPLAY_CALCULATE_DATA_TRAFFIC, 0, ActivityManager.getCurrentUser()) == 1;
        this.mContext.getContentResolver().registerContentObserver(Settings.System.getUriFor(ColorSettings.System.OPPO_DISAPLAY_CALCULATE_DATA_TRAFFIC), false, this.mDateUsageObserver, -1);
        this.mContext.getContentResolver().registerContentObserver(Settings.System.getUriFor(ColorSettings.System.OPPO_DATA_TRAFFIC_USED), false, this.mDateUsageObserver, -1);
    }

    public void setListening(boolean z) {
        if (z == this.mListening) {
            return;
        }
        this.mListening = z;
        if (this.mListening) {
            updateEverything();
        }
    }

    public void updateEverything() {
        this.mCarrierTextController.updateCarrierTextInBgThread();
        setSelected(true);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (this.mDateUsageShow && !this.mAirplaneMode && this.mAnySimReady && !TextUtils.isEmpty(this.mDataUsageString) && MultiUserReceiver.getInstance().getCurrentUserId() == 0 && NetworkServiceProxy.isAnySimEnabled(this.mContext)) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "clicked ------");
            this.mActivityStarter.postStartActivityDismissingKeyguard(new Intent(DATA_USAGE_SETTINGS), 0);
        }
    }

    @Override // android.widget.TextView, android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        setTypeface(Typeface.DEFAULT);
    }
}
