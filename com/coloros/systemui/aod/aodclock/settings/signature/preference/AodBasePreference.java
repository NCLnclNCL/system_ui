package com.coloros.systemui.aod.aodclock.settings.signature.preference;

import android.content.Context;
import android.util.AttributeSet;
import androidx.preference.Preference;
import com.coloros.systemui.keyguard.util.KeyguardUtils;

/* JADX INFO: loaded from: classes2.dex */
public class AodBasePreference extends Preference {
    public AodBasePreference(Context context, AttributeSet attributeSet, int i, int i2) {
        super(KeyguardUtils.updateDisplayConfiguration(context), attributeSet, i, i2);
    }

    public AodBasePreference(Context context, AttributeSet attributeSet, int i) {
        super(KeyguardUtils.updateDisplayConfiguration(context), attributeSet, i);
    }

    public AodBasePreference(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public AodBasePreference(Context context) {
        this(context, null);
    }
}
