package com.coloros.systemui.notification.power;

import android.content.Context;
import com.oppo.statistics.NearMeStatistics;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class PowerUIStatistics {
    public static final int BATTERY_CONNECTED_NOT_GOOD = 32;
    public static final int BATTERY_FULL = 19584;
    public static final int BATTER_COLD_TEMPERATURE = 16;
    public static final int BATTER_OVER_TEMPERATURE = 8;
    public static final int BATTER_OVER_VOLTAGE = 64;
    public static final int CHARGER_OVER_TIME = 512;
    public static final int CHARGER_OVER_VOLTAGE = 2;
    public static final int CHARGE_ERROR_DIALOG_ALL = -1;
    public static final int CHARGE_ERROR_DIALOG_BATTERY_TEMP_HIGH = 4;
    public static final int CHARGE_ERROR_DIALOG_BATTERY_TEMP_LOW = 3;
    public static final int CHARGE_ERROR_DIALOG_BATTERY_VOL_HIGH = 2;
    public static final int CHARGE_ERROR_DIALOG_CHARGE_VOL_HIGH = 1;
    public static final int CHARGE_ERROT_DIALOG_BATTERY_CONNECT_ERROR = 5;
    public static final int CHARGE_ERROT_DIALOG_CHARGE_TIMEOUT = 6;
    public static final int CHARGE_FULL_DIALOG = 7;
    public static final int CHARGE_FULL_DIALOG_BATTERY_TEMP_HIGH = 8;
    public static final int CHARGE_FULL_DIALOG_BATTERY_TEMP_LOW = 9;
    public static final int CHARGE_FULL_DIALOG_BATTERY_THIRD_FULL = 10;
    private static final boolean ENABLE_STATISTIC = true;
    public static final String LOG_TAG = "20082";
    public static final int NOTIFY_HIGHTEMP_BAT_FULL = 1024;
    public static final int NOTIFY_LOWTEMP_BAT_FULL = 2048;
    public static final int NOTIFY_NORMAL_BAT_FULL = 128;
    public static final int NOTIFY_THIRD_BAT_FULL = 16384;
    private static final String POWERUI_EVENTID = "030101";
    private static final String POWERUI_EVENTID_ROM = "PowerUIStatistics";
    private static final String POWERUI_EVENTID_TIME_FORMAT = "yyyy-MM-dd-HH:mm:ss";
    private static final String SUPER_SAVE_POWER_ACTION_EVENT = "super_save_power_mode_action";
    private static final String SUPER_SAVE_POWER_ACTION_EVENT_KEY = "user_action";
    private static volatile PowerUIStatistics sInstance;

    private PowerUIStatistics() {
    }

    public static PowerUIStatistics getInstance() {
        if (sInstance == null) {
            synchronized (PowerUIStatistics.class) {
                if (sInstance == null) {
                    sInstance = new PowerUIStatistics();
                }
            }
        }
        return sInstance;
    }

    public void collectPowerUIErrorDialogTimes(Context context, int i) {
        String str;
        switch (i) {
            case 1:
                str = "charge_adapter_v_high";
                break;
            case 2:
                str = "charge_v_high";
                break;
            case 3:
                str = "low_temp_charge_stop";
                break;
            case 4:
                str = "high_temp_charge_stop";
                break;
            case 5:
                str = "charge_poor_contact";
                break;
            case 6:
                str = "charge_overtime";
                break;
            case 7:
                str = "normal_charge_full_state";
                break;
            case 8:
                str = "high_temp_charge_unfull";
                break;
            case 9:
                str = "low_temp_charge_unfull";
                break;
            case 10:
                str = "non_standard_cell";
                break;
            default:
                str = null;
                break;
        }
        String str2 = new SimpleDateFormat(POWERUI_EVENTID_TIME_FORMAT).format(new Date(System.currentTimeMillis()));
        HashMap map = new HashMap();
        map.put(POWERUI_EVENTID_ROM, str);
        map.put(str, str2);
        NearMeStatistics.onCommon(context, "20082", str, (Map<String, String>) null, true);
        onStamp(POWERUI_EVENTID, map);
    }

    public static void collectSuperSavePowerModeData(Context context, boolean z) {
        HashMap map = new HashMap();
        map.put(SUPER_SAVE_POWER_ACTION_EVENT_KEY, String.valueOf(z));
        NearMeStatistics.onCommon(context, "20082", SUPER_SAVE_POWER_ACTION_EVENT, (Map<String, String>) map, false);
    }

    private static void onStamp(String str, Map<String, String> map) {
        try {
            Class.forName("android.os.OppoManager").getMethod("onStamp", String.class, Map.class).invoke(null, str, map);
        } catch (Exception unused) {
        }
    }
}
