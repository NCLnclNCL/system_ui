package com.coloros.systemui.notification.envelope.view;

import android.content.Context;
import android.util.AttributeSet;
import com.color.support.preference.ColorPreference;

/* JADX INFO: loaded from: classes2.dex */
public class InstructionsPreference extends ColorPreference {
    public InstructionsPreference(Context context, AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i, i2);
        setLayoutResource(context.getResources().getIdentifier("notification_envelope_instructions", "layout", context.getPackageName()));
    }

    public InstructionsPreference(Context context, AttributeSet attributeSet, int i) {
        this(context, attributeSet, i, 0);
    }

    public InstructionsPreference(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public InstructionsPreference(Context context) {
        this(context, null);
    }
}
