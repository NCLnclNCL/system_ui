package com.coloros.systemui.statusbar.network;

import android.content.Context;
import com.android.systemui.R;
import com.coloros.common.feature.CustomizeFeatureOption;
import com.coloros.common.feature.FeatureOption;
import com.coloros.systemui.common.util.NetworkServiceProxy;
import com.coloros.systemui.common.util.StatusBarUtils;

/* JADX INFO: loaded from: classes2.dex */
public class ColorSignalIcons {
    public static final int CARD_TYPE_CM = 2;
    public static final int CARD_TYPE_CT = 1;
    public static final int CARD_TYPE_CU = 3;
    public static final int DATA_TYPE_2G = 2;
    public static final int DATA_TYPE_3G = 3;
    private static final int DATA_TYPE_3G_PLUS = 4;
    public static final int DATA_TYPE_4G = 7;
    public static final int DATA_TYPE_4G_PLUS = 8;
    public static final int DATA_TYPE_4_5G = 9;
    private static final int DATA_TYPE_5G = 12;
    public static final int DATA_TYPE_E = 1;
    public static final int DATA_TYPE_G = 0;
    public static final int DATA_TYPE_H = 5;
    public static final int DATA_TYPE_H_PLUS = 6;
    public static final int DATA_TYPE_LTE = 10;
    public static final int DATA_TYPE_LTE_PLUS = 11;
    public static final int NETWORK_TYPE_5G = 100;
    public static final int NETWORK_TYPE_LTE_CA_5GE = 21;
    public static final int SIM1 = 0;
    public static final int SIM2 = 1;
    public static final String TAG = "ColorSignalIcons";
    public static final int VOLTE = 0;
    public static final int VOLTE1 = 1;
    public static final int VOLTE2 = 2;
    public static final int VOLTE_BOTH = 3;
    public static final int VOWIFI = 0;
    public static final int VOWIFI1 = 1;
    public static final int VOWIFI2 = 2;
    public static final int VOWIFI_BOTH = 3;
    public static final int[][] OPPO_WIFI_SIGNAL_STRENGTH = {new int[]{R.drawable.stat_signal_wifi_signal_0, R.drawable.stat_signal_wifi_signal_1, R.drawable.stat_signal_wifi_signal_2, R.drawable.stat_signal_wifi_signal_3, R.drawable.stat_signal_wifi_signal_4}, new int[]{R.drawable.stat_signal_wifi_signal_0, R.drawable.stat_signal_wifi_signal_1, R.drawable.stat_signal_wifi_signal_2, R.drawable.stat_signal_wifi_signal_3, R.drawable.stat_signal_wifi_signal_4}};
    protected static final int[] OPPO_DATA_TYPE_SOFT = {R.drawable.stat_signal_connected_soft_g_lte_big, R.drawable.stat_signal_connected_soft_e_lte_big, R.drawable.stat_signal_connected_soft_2g_lte_big, R.drawable.stat_signal_connected_soft_3g_lte_big, R.drawable.stat_signal_connected_soft_3gp_lte_big, R.drawable.stat_signal_connected_soft_h_lte_big, R.drawable.stat_signal_connected_soft_h_p_lte_big, R.drawable.stat_signal_connected_soft_4g_lte_big, R.drawable.stat_signal_connected_soft_4gp_lte_big, R.drawable.stat_signal_connected_soft_4g_lte_big, R.drawable.stat_signal_connected_soft_lte_big, R.drawable.stat_signal_connected_soft_lte_plus_big, R.drawable.stat_signal_connected_soft_5g};
    protected static final int[] OPPO_DATA_ACTIVITY_DIRECTION_SOFT = {R.drawable.stat_signal_activity_soft_default_public, R.drawable.stat_signal_activity_soft_in_public, R.drawable.stat_signal_activity_soft_out_public, R.drawable.stat_signal_activity_soft_inout_public, R.drawable.stat_signal_activity_soft_default_public};
    private static final int[] OPPO_DATA_TYPE = {R.drawable.stat_signal_connected_g_lte_big, R.drawable.stat_signal_connected_e_lte_big, R.drawable.stat_signal_connected_2g_lte_big, R.drawable.stat_signal_connected_3g_lte_big, R.drawable.stat_signal_connected_3gp_lte_big, R.drawable.stat_signal_connected_h_lte_big, R.drawable.stat_signal_connected_h_p_lte_big, R.drawable.stat_signal_connected_4g_lte_big, R.drawable.stat_signal_connected_4gp_lte_big, R.drawable.stat_signal_connected_4_5g_lte_big, R.drawable.stat_signal_connected_lte_big, R.drawable.stat_signal_connected_lte_plus_big, R.drawable.stat_signal_connected_5g};
    private static final int[] OPPO_SIGNAL_STRENGTH = {R.drawable.stat_signal_signal_lte_single_0, R.drawable.stat_signal_signal_lte_single_1, R.drawable.stat_signal_signal_lte_single_2, R.drawable.stat_signal_signal_lte_single_3, R.drawable.stat_signal_signal_lte_single_4};
    private static final int[] OPPO_SIGNAL_STRENGTH_SOFT = {R.drawable.stat_signal_soft_signal_0, R.drawable.stat_signal_soft_signal_1, R.drawable.stat_signal_soft_signal_2, R.drawable.stat_signal_soft_signal_3, R.drawable.stat_signal_soft_signal_4};
    private static final int[] OPPO_DATA_ACTIVITY_DIRECTION = {R.drawable.stat_signal_activity_default_public, R.drawable.stat_signal_activity_in_public, R.drawable.stat_signal_activity_out_public, R.drawable.stat_signal_activity_inout_public, R.drawable.stat_signal_activity_default_public};
    private static final int[] OPPO_VOLTE_ICON = {R.drawable.stat_signal_volte, R.drawable.stat_signal_volte_sim1, R.drawable.stat_signal_volte_sim2, R.drawable.stat_signal_volte_sim_both};
    private static final int[] OPPO_VOLTE_ICON_EX = {R.drawable.stat_signal_volte_exp, R.drawable.stat_signal_volte_exp_sim1, R.drawable.stat_signal_volte_exp_sim2, R.drawable.stat_signal_volte_exp_sim_both};
    private static final int[] OPPO_VOWIFI_ICON = {R.drawable.stat_signal_vowifi, R.drawable.stat_signal_vowifi_sim1, R.drawable.stat_signal_vowifi_sim2, R.drawable.stat_signal_vowifi_both};

    public static int getNoHdIcon() {
        return R.drawable.stat_signal_cu_no_call_hd;
    }

    public int getSignalStrength(Context context, int i, int i2) {
        if (NetworkServiceProxy.isSoftSimCard(context, i)) {
            if (i2 >= 0) {
                int[] iArr = OPPO_SIGNAL_STRENGTH_SOFT;
                if (i2 < iArr.length) {
                    return iArr[i2];
                }
            }
            return 0;
        }
        if (i2 >= 0) {
            int[] iArr2 = OPPO_SIGNAL_STRENGTH;
            if (i2 < iArr2.length) {
                return iArr2[i2];
            }
        }
        return 0;
    }

    public int getDataTypeIcon(Context context, int i, int i2) {
        if (NetworkServiceProxy.isSoftSimCard(context, i)) {
            if (i2 >= 0) {
                int[] iArr = OPPO_DATA_TYPE_SOFT;
                if (i2 < iArr.length) {
                    return iArr[i2];
                }
            }
            return 0;
        }
        if (i2 >= 0) {
            int[] iArr2 = OPPO_DATA_TYPE;
            if (i2 < iArr2.length) {
                return iArr2[i2];
            }
        }
        return 0;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public int getOppoDataType(int i) {
        int i2;
        if (i != 100) {
            if (i != 139) {
                switch (i) {
                    case 1:
                    case 4:
                    case 7:
                    case 11:
                    case 16:
                        if ("Orange".equalsIgnoreCase(StatusBarUtils.getOperator()) || "BOUYGUE".equalsIgnoreCase(StatusBarUtils.getOperator())) {
                            i2 = 0;
                            return i2;
                        }
                        return 2;
                    case 2:
                        return 1;
                    case 3:
                    case 5:
                    case 6:
                    case 12:
                    case 14:
                    case 17:
                        return 3;
                    case 8:
                    case 9:
                    case 10:
                        i2 = ("Orange".equalsIgnoreCase(StatusBarUtils.getOperator()) || "BOUYGUE".equalsIgnoreCase(StatusBarUtils.getOperator())) ? 4 : 5;
                        return i2;
                    case 13:
                    case 18:
                        return 7;
                    case 15:
                        return 6;
                    case 19:
                        break;
                    case 20:
                    case 21:
                        break;
                    default:
                        return 2;
                }
            }
            return 8;
        }
        return 12;
    }

    public boolean isFiveG(int i, boolean z) {
        return 12 == (z ? getOppoDataType(i) : 0);
    }

    public int getDataActivityDirection(Context context, int i, int i2) {
        if (NetworkServiceProxy.isSoftSimCard(context, i)) {
            if (i2 >= 0) {
                int[] iArr = OPPO_DATA_ACTIVITY_DIRECTION_SOFT;
                if (i2 < iArr.length) {
                    return iArr[i2];
                }
            }
            return 0;
        }
        if (i2 >= 0) {
            int[] iArr2 = OPPO_DATA_ACTIVITY_DIRECTION;
            if (i2 < iArr2.length) {
                return iArr2[i2];
            }
        }
        return 0;
    }

    public int getNoServiceIcon(Context context, int i) {
        return NetworkServiceProxy.isSoftSimCard(context, i) ? R.drawable.stat_signal_soft_noservice : R.drawable.stat_signal_noservice_lte;
    }

    public int getRoamingIcon(Context context, int i) {
        return NetworkServiceProxy.isSoftSimCard(context, i) ? R.drawable.stat_signal_soft_roma_lte : R.drawable.stat_sginal_roma_lte;
    }

    public static int getVolteIcon(int i) {
        if (FeatureOption.isOppoVersionExp()) {
            if (i >= 0) {
                int[] iArr = OPPO_VOLTE_ICON_EX;
                if (i < iArr.length) {
                    return iArr[i];
                }
            }
            return 0;
        }
        if (i >= 0) {
            int[] iArr2 = OPPO_VOLTE_ICON;
            if (i < iArr2.length) {
                return iArr2[i];
            }
        }
        return 0;
    }

    public static int getVowifiIcon(int i) {
        if (i >= OPPO_VOWIFI_ICON.length || i < 0) {
            return 0;
        }
        return CustomizeFeatureOption.isLetterVowifiIcon() ? R.drawable.stat_signal_letter_vowifi : OPPO_VOWIFI_ICON[i];
    }
}
