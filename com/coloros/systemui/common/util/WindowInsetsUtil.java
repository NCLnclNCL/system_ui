package com.coloros.systemui.common.util;

import android.content.Context;
import androidx.mediarouter.media.SystemMediaRouteProvider;
import com.android.systemui.R;

/* JADX INFO: loaded from: classes2.dex */
public class WindowInsetsUtil {
    public static int getStatusBarHeight(Context context) {
        int identifier = context.getResources().getIdentifier("status_bar_height", "dimen", SystemMediaRouteProvider.PACKAGE_NAME);
        if (identifier > 0) {
            return context.getResources().getDimensionPixelSize(identifier);
        }
        return 0;
    }

    public static int getAppBarHeight(Context context) {
        if (context == null) {
            return 0;
        }
        return context.getResources().getDimensionPixelSize(R.dimen.color_appbar_layout_height);
    }
}
