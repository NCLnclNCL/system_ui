package com.coloros.systemui.keyguard.clock;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.database.ContentObserver;
import android.os.Handler;
import android.provider.Settings;
import android.text.TextUtils;
import android.text.method.SingleLineTransformationMethod;
import android.util.AttributeSet;
import android.view.View;
import android.widget.TextView;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.systemui.R;
import com.color.compat.content.res.ConfigurationNative;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class ClockExtraTextView extends TextView {
    private static final String KEY_OPPO_SCREEN_LOCK_SIGNATURE = "key_oppo_screen_lock_signature";
    private static final String TAG = "ClockExtraTextView";
    private ClockExtraTextController.ClockExtraTextCallback mCallback;
    private boolean mCanShowSignature;
    private ClockExtraTextController mClockExtraTextController;
    private int mLastFont;
    private String mLastLocale;
    private boolean mShouldMarquee;
    private ContentObserver mSignatureTextObserver;

    public ClockExtraTextView(Context context) {
        this(context, null);
    }

    public ClockExtraTextView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mCallback = new ClockExtraTextController.ClockExtraTextCallback() { // from class: com.coloros.systemui.keyguard.clock.ClockExtraTextView.1
            @Override // com.coloros.systemui.keyguard.clock.ClockExtraTextController.ClockExtraTextCallback
            public void updateExtraTextInfo(String str) {
                KgdLogUtil.normal(ClockExtraTextView.TAG, "update extra info: " + str);
                ClockExtraTextView.this.setText(str);
            }

            @Override // com.coloros.systemui.keyguard.clock.ClockExtraTextController.ClockExtraTextCallback
            public void startedGoingToSleep() {
                ClockExtraTextView.this.setSelected(false);
            }

            @Override // com.coloros.systemui.keyguard.clock.ClockExtraTextController.ClockExtraTextCallback
            public void finishedWakingUp() {
                ClockExtraTextView.this.setSelected(true);
            }
        };
        this.mLastLocale = this.mContext.getApplicationContext().getResources().getConfiguration().getLocales().toLanguageTags();
        this.mLastFont = ConfigurationNative.getFlipFont(getResources().getConfiguration());
        TypedArray typedArrayObtainStyledAttributes = context.getTheme().obtainStyledAttributes(attributeSet, R.styleable.ClockExtraTextView, 0, 0);
        try {
            this.mCanShowSignature = typedArrayObtainStyledAttributes.getBoolean(0, false);
            typedArrayObtainStyledAttributes.recycle();
            this.mClockExtraTextController = new ClockExtraTextController(this.mContext);
            setTransformationMethod(new CarrierTextTransformationMethod(this.mContext, false));
        } catch (Throwable th) {
            typedArrayObtainStyledAttributes.recycle();
            throw th;
        }
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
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
        if (this.mClockExtraTextController != null && z && this.mCanShowSignature) {
            updateSignatureText();
        }
    }

    @Override // android.widget.TextView, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (this.mCanShowSignature) {
            updateSignatureText();
        }
        registerContentObserver();
        this.mClockExtraTextController.setListening(this.mCallback);
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.mClockExtraTextController.setListening(null);
        unRegisterContentObserver();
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

    public void registerContentObserver() {
        if (this.mCanShowSignature) {
            this.mSignatureTextObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.keyguard.clock.ClockExtraTextView.2
                @Override // android.database.ContentObserver
                public void onChange(boolean z) {
                    super.onChange(z);
                    ClockExtraTextView.this.updateSignatureText();
                }
            };
            this.mContext.getContentResolver().registerContentObserver(Settings.System.getUriFor(KEY_OPPO_SCREEN_LOCK_SIGNATURE), false, this.mSignatureTextObserver, KeyguardUpdateMonitor.getCurrentUser());
        }
    }

    public void unRegisterContentObserver() {
        if (this.mSignatureTextObserver != null) {
            this.mContext.getContentResolver().unregisterContentObserver(this.mSignatureTextObserver);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateSignatureText() {
        String stringForUser = Settings.System.getStringForUser(this.mContext.getContentResolver(), KEY_OPPO_SCREEN_LOCK_SIGNATURE, -2);
        KgdLogUtil.normal(TAG, "Current signature text:" + stringForUser);
        this.mClockExtraTextController.setSignatureText(stringForUser);
        this.mClockExtraTextController.updateExtraText();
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
