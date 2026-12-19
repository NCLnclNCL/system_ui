package com.android.systemui.statusbar.phone;

import android.content.Context;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.widget.TextView;
import com.coloros.common.feature.ColorOSFeatureOption;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardIndicationTextView extends TextView {
    private boolean mVisibilityEnabled;

    public KeyguardIndicationTextView(Context context) {
        super(context);
    }

    public KeyguardIndicationTextView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
    }

    public KeyguardIndicationTextView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
    }

    public KeyguardIndicationTextView(Context context, AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i, i2);
    }

    public void switchIndication(CharSequence charSequence) {
        if (TextUtils.isEmpty(charSequence)) {
            setVisibility(4);
        } else {
            setVisibility(0);
            setText(charSequence);
        }
    }

    public void switchIndication(int i) {
        switchIndication(getResources().getText(i));
    }

    @Override // android.view.View
    public void setVisibility(int i) {
        if (ColorOSFeatureOption.isColorOSStyle() && !this.mVisibilityEnabled) {
            super.setVisibility(8);
        } else {
            super.setVisibility(i);
        }
    }

    public void setVisibilityEnabled(boolean z) {
        this.mVisibilityEnabled = z;
    }
}
