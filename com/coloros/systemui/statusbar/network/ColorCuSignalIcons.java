package com.coloros.systemui.statusbar.network;

import android.content.Context;
import com.android.systemui.R;
import com.coloros.systemui.common.util.NetworkServiceProxy;

/* JADX INFO: loaded from: classes2.dex */
public class ColorCuSignalIcons extends ColorSignalIcons {
    private static final int[] OPPO_MOBILE_NUMBER_INDICATOR_CU = {R.drawable.stat_signal_data_connected_cu_antenna_k1, R.drawable.stat_signal_data_connected_cu_antenna_k2};
    private static final int[] OPPO_DATA_TYPE_CU = {R.drawable.stat_signal_data_connected_cu_g, R.drawable.stat_signal_data_connected_cu_g, R.drawable.stat_signal_data_connected_cu_g, R.drawable.stat_signal_data_connected_cu_3g, R.drawable.stat_signal_data_connected_cu_h, R.drawable.stat_signal_data_connected_cu_h, R.drawable.stat_signal_data_connected_cu_h_p, R.drawable.stat_signal_data_connected_cu_4g, R.drawable.stat_signal_data_connected_cu_4g_p, R.drawable.stat_signal_data_connected_cu_4g_p, R.drawable.stat_signal_data_connected_cu_4g, R.drawable.stat_signal_data_connected_cu_4g_p, R.drawable.stat_signal_data_connected_cu_5g};
    private static final int[] OPPO_DATA_ACTIVITY_DIRECTION_CU = {R.drawable.stat_signal_activity_cu_default, R.drawable.stat_signal_activity_cu_in, R.drawable.stat_signal_activity_cu_out, R.drawable.stat_signal_activity_cu_inout, R.drawable.stat_signal_activity_cu_default};

    @Override // com.coloros.systemui.statusbar.network.ColorSignalIcons
    public int getNoServiceIcon(Context context, int i) {
        return R.drawable.stat_signal_cu_noservice;
    }

    public int getNoSimResId() {
        return R.drawable.stat_signal_cu_null;
    }

    @Override // com.coloros.systemui.statusbar.network.ColorSignalIcons
    public int getDataTypeIcon(Context context, int i, int i2) {
        if (NetworkServiceProxy.isSoftSimCard(context, i)) {
            if (i2 < 0 || i2 >= OPPO_DATA_TYPE_SOFT.length) {
                return 0;
            }
            return OPPO_DATA_TYPE_SOFT[i2];
        }
        if (i2 >= 0) {
            int[] iArr = OPPO_DATA_TYPE_CU;
            if (i2 < iArr.length) {
                return iArr[i2];
            }
        }
        return 0;
    }

    @Override // com.coloros.systemui.statusbar.network.ColorSignalIcons
    public int getDataActivityDirection(Context context, int i, int i2) {
        if (NetworkServiceProxy.isSoftSimCard(context, i)) {
            if (i2 < 0 || i2 >= OPPO_DATA_ACTIVITY_DIRECTION_SOFT.length) {
                return 0;
            }
            return OPPO_DATA_ACTIVITY_DIRECTION_SOFT[i2];
        }
        if (i2 >= 0) {
            int[] iArr = OPPO_DATA_ACTIVITY_DIRECTION_CU;
            if (i2 < iArr.length) {
                return iArr[i2];
            }
        }
        return 0;
    }

    public int getMobileNumber(int i) {
        if (i < 0) {
            return 0;
        }
        int[] iArr = OPPO_MOBILE_NUMBER_INDICATOR_CU;
        if (i < iArr.length) {
            return iArr[i];
        }
        return 0;
    }

    @Override // com.coloros.systemui.statusbar.network.ColorSignalIcons
    public int getSignalStrength(Context context, int i, int i2) {
        return super.getSignalStrength(context, i, i2);
    }
}
