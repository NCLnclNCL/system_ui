package com.coloros.systemui.notification.envelope.view;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.widget.TextView;
import androidx.preference.PreferenceViewHolder;
import com.color.support.preference.ColorPreference;
import com.coloros.systemui.notification.envelope.proxy.EnvelopeSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class EnvelopeDetectPreference extends ColorPreference {
    private Context mContext;
    private String mPackageName;
    private Resources mResources;
    private TextView mTvCount;

    public EnvelopeDetectPreference(Context context, AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i, i2);
        this.mContext = context;
        init();
    }

    public EnvelopeDetectPreference(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mContext = context;
        init();
    }

    public EnvelopeDetectPreference(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mContext = context;
        init();
    }

    public EnvelopeDetectPreference(Context context) {
        super(context);
        this.mContext = context;
        init();
    }

    private void init() {
        this.mResources = this.mContext.getResources();
        this.mPackageName = this.mContext.getPackageName();
        setLayoutResource(this.mResources.getIdentifier("notification_envelope_detect_preference", "layout", this.mPackageName));
    }

    @Override // com.color.support.preference.ColorPreference, androidx.preference.Preference
    public void onBindViewHolder(PreferenceViewHolder preferenceViewHolder) {
        super.onBindViewHolder(preferenceViewHolder);
        this.mTvCount = (TextView) preferenceViewHolder.findViewById(this.mResources.getIdentifier("envelope_count", "id", this.mPackageName));
        updateCount();
        this.mTvCount.setTypeface(Typeface.createFromFile("/system/fonts/SysSans-En-Regular.otf"));
    }

    public void updateCount() {
        int envelopeCount = EnvelopeSettingsValueProxy.getEnvelopeCount(this.mContext);
        TextView textView = this.mTvCount;
        if (textView != null) {
            textView.setText(String.valueOf(envelopeCount));
        }
    }
}
