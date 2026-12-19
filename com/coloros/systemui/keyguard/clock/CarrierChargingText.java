package com.coloros.systemui.keyguard.clock;

import android.content.Context;
import android.content.res.Configuration;
import android.text.TextUtils;
import android.text.method.SingleLineTransformationMethod;
import android.util.AttributeSet;
import android.view.View;
import android.widget.TextView;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.color.compat.content.res.ConfigurationNative;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class CarrierChargingText extends TextView {
    private static final String TAG = "CarrierChargingText";
    private CarrierChargingTextController.CarrierChargingTextCallback mCallback;
    private CarrierChargingTextController mCarrierTextController;
    private int mLastFont;
    private String mLastLocale;
    private boolean mShouldMarquee;

    public CarrierChargingText(Context context) {
        this(context, null);
    }

    public CarrierChargingText(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mCallback = new CarrierChargingTextController.CarrierChargingTextCallback() { // from class: com.coloros.systemui.keyguard.clock.CarrierChargingText.1
            @Override // com.coloros.systemui.keyguard.clock.CarrierChargingTextController.CarrierChargingTextCallback
            public void updateCarrierInfo(String str) {
                KgdLogUtil.normal(CarrierChargingText.TAG, "update carrier info: " + str);
                CarrierChargingText.this.setText(str);
            }

            @Override // com.coloros.systemui.keyguard.clock.CarrierChargingTextController.CarrierChargingTextCallback
            public void startedGoingToSleep() {
                CarrierChargingText.this.setSelected(false);
            }

            @Override // com.coloros.systemui.keyguard.clock.CarrierChargingTextController.CarrierChargingTextCallback
            public void finishedWakingUp() {
                CarrierChargingText.this.setSelected(true);
            }
        };
        this.mLastLocale = this.mContext.getApplicationContext().getResources().getConfiguration().getLocales().toLanguageTags();
        this.mLastFont = ConfigurationNative.getFlipFont(getResources().getConfiguration());
        setTransformationMethod(new CarrierTextTransformationMethod(this.mContext, false));
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mCarrierTextController = new CarrierChargingTextController(this.mContext);
        this.mShouldMarquee = KeyguardUpdateMonitor.getInstance(this.mContext).isDeviceInteractive();
        setSelected(this.mShouldMarquee);
    }

    @Override // android.widget.TextView, android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        boolean z;
        super.onConfigurationChanged(configuration);
        int flipFont = ConfigurationNative.getFlipFont(configuration);
        String languageTags = configuration.getLocales().toLanguageTags();
        KgdLogUtil.normal(TAG, "mLastFont = " + this.mLastFont + " newFont = " + flipFont);
        if (flipFont != this.mLastFont) {
            this.mLastFont = flipFont;
            setTypeface(KeyguardUtils.getSansMediumFont());
            z = true;
        } else {
            z = false;
        }
        KgdLogUtil.normal(TAG, "mLastLocale = " + this.mLastLocale + " newLocale = " + languageTags);
        if (!languageTags.equals(this.mLastLocale)) {
            this.mLastLocale = languageTags;
            z = true;
        }
        CarrierChargingTextController carrierChargingTextController = this.mCarrierTextController;
        if (carrierChargingTextController == null || !z) {
            return;
        }
        carrierChargingTextController.updateChargingText();
    }

    @Override // android.widget.TextView, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.mCarrierTextController.setListening(this.mCallback);
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.mCarrierTextController.setListening(null);
    }

    @Override // android.widget.TextView, android.view.View
    protected void onVisibilityChanged(View view, int i) {
        super.onVisibilityChanged(view, i);
        if (i == 0) {
            setEllipsize(TextUtils.TruncateAt.MARQUEE);
        } else {
            setEllipsize(TextUtils.TruncateAt.END);
        }
    }

    private class CarrierTextTransformationMethod extends SingleLineTransformationMethod {
        private final boolean mAllCaps;
        private final Locale mLocale;

        public CarrierTextTransformationMethod(Context context, boolean z) {
            this.mLocale = context.getResources().getConfiguration().locale;
            this.mAllCaps = z;
        }

        @Override // android.text.method.ReplacementTransformationMethod, android.text.method.TransformationMethod
        public CharSequence getTransformation(CharSequence charSequence, View view) {
            CharSequence transformation = super.getTransformation(charSequence, view);
            return (!this.mAllCaps || transformation == null) ? transformation : transformation.toString().toUpperCase(this.mLocale);
        }
    }
}
