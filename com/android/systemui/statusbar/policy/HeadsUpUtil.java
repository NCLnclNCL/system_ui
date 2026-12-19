package com.android.systemui.statusbar.policy;

import android.view.View;
import com.android.systemui.R;

/* JADX INFO: loaded from: classes2.dex */
public final class HeadsUpUtil {
    private static final int TAG_CLICKED_NOTIFICATION = 2131362542;

    public static void setIsClickedHeadsUpNotification(View view, boolean z) {
        view.setTag(R.id.is_clicked_heads_up_tag, z ? true : null);
    }

    public static boolean isClickedHeadsUpNotification(View view) {
        Boolean bool = (Boolean) view.getTag(R.id.is_clicked_heads_up_tag);
        return bool != null && bool.booleanValue();
    }
}
