package com.coloros.systemui.aod.aodclock.settings.clock;

import android.content.Context;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.widget.LinearLayout;
import com.coloros.systemui.keyguard.util.KeyguardUtils;

/* JADX INFO: loaded from: classes2.dex */
public class ClockPreviewLayout extends LinearLayout {
    public ClockPreviewLayout(Context context) {
        this(context, null);
    }

    public ClockPreviewLayout(Context context, @Nullable AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public ClockPreviewLayout(Context context, @Nullable AttributeSet attributeSet, int i) {
        super(KeyguardUtils.updateDisplayConfiguration(context), attributeSet, i);
    }
}
