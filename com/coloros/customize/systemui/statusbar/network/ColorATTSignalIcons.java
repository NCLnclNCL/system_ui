package com.coloros.customize.systemui.statusbar.network;

import android.content.Context;
import com.android.systemui.R;
import com.coloros.systemui.common.util.NetworkServiceProxy;
import com.coloros.systemui.statusbar.network.ColorSignalIcons;

/* JADX INFO: loaded from: classes2.dex */
public class ColorATTSignalIcons extends ColorSignalIcons {
    private static final int[] OPPO_DATA_TYPE_ATT = {R.drawable.stat_signal_connected_g_lte_big, R.drawable.stat_signal_connected_e_lte_big, R.drawable.stat_signal_connected_g_lte_big, R.drawable.stat_signal_connected_3g_lte_big, R.drawable.stat_signal_connected_3gp_lte_big, R.drawable.stat_signal_connected_3g_lte_big, R.drawable.stat_signal_connected_4g_lte_big, R.drawable.stat_signal_data_connected_cu_4g, R.drawable.stat_signal_data_connected_cu_4g_p, R.drawable.stat_signal_connected_4_5g_lte_big, R.drawable.stat_signal_data_connected_cu_4g, R.drawable.stat_signal_data_connected_cu_4g_p, R.drawable.stat_signal_connected_5g};

    @Override // com.coloros.systemui.statusbar.network.ColorSignalIcons
    public int getDataTypeIcon(Context context, int i, int i2) {
        if (NetworkServiceProxy.isSoftSimCard(context, i)) {
            if (i2 < 0 || i2 >= OPPO_DATA_TYPE_SOFT.length) {
                return 0;
            }
            return OPPO_DATA_TYPE_SOFT[i2];
        }
        if (i2 >= 0) {
            int[] iArr = OPPO_DATA_TYPE_ATT;
            if (i2 < iArr.length) {
                return iArr[i2];
            }
        }
        return 0;
    }
}
