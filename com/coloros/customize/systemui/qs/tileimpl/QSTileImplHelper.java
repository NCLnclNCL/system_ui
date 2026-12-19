package com.coloros.customize.systemui.qs.tileimpl;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.media.AudioManager;
import android.os.Message;
import android.os.SystemProperties;
import android.telephony.SubscriptionManager;
import com.android.systemui.R;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.coloros.common.feature.CustomizeFeatureOption;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.customize.systemui.qs.tiles.ColorLocationTileEx;

/* JADX INFO: loaded from: classes2.dex */
public class QSTileImplHelper {
    private static final int CLICK = 2;
    private static final int CURRENT_DATA_PHONE_ID_1 = 0;
    private static final int CURRENT_DATA_PHONE_ID_2 = 1;
    public static final String KEY_OPLUS_AUDIO_GET_MUTE_PHONE = "OPLUS_AUDIO_GET_MUTE_PHONE";
    private static final int LONG_CLICK = 4;
    private static final String PERSIST_SYS_AIRPLANE_CLICKABLE = "persist.sys.airplane_clickable";
    private static final String PERSIST_SYS_AIRPLANE_DISABLE = "persist.sys.airplane_disable";
    private static final String PERSIST_SYS_AIRPLANE_GREY = "persist.sys.airplane_grey";
    private static final String PERSIST_SYS_AP_CLICKABLE = "persist.sys.ap_clickable";
    private static final String PERSIST_SYS_AP_DISABLE = "persist.sys.ap_disable";
    private static final String PERSIST_SYS_AP_GREY = "persist.sys.ap_grey";
    private static final String PERSIST_SYS_BT_CLICKABLE = "persist.sys.bt_clickable";
    private static final String PERSIST_SYS_BT_DISABLE = "persist.sys.bt_disable";
    private static final String PERSIST_SYS_BT_GREY = "persist.sys.bt_grey";
    private static final String PERSIST_SYS_CAMERA_CLICKABLE = "persist.sys.camera_clickable";
    private static final String PERSIST_SYS_CAMERA_DISABLE = "persist.sys.camera_disable";
    private static final String PERSIST_SYS_CAMERA_GREY = "persist.sys.camera_grey";
    private static final String PERSIST_SYS_CELL_CLICKABLE = "persist.sys.cellular_clickable";
    private static final String PERSIST_SYS_CELL_ENABLE = "persist.sys.oem_db";
    private static final String PERSIST_SYS_CELL_GREY = "persist.sys.cellular_grey";
    private static final String PERSIST_SYS_GPS_CLICKABLE = "persist.sys.gps_clickable";
    private static final String PERSIST_SYS_GPS_DISABLE = "persist.sys.gps_disable";
    private static final String PERSIST_SYS_GPS_GREY = "persist.sys.gps_grey";
    private static final String PERSIST_SYS_NFC_CLICKABLE = "persist.sys.nfc_clickable";
    private static final String PERSIST_SYS_NFC_DISABLE = "persist.sys.nfc_disable";
    private static final String PERSIST_SYS_NFC_GREY = "persist.sys.nfc_grey";
    private static final String PERSIST_SYS_OEM_SLOT1_DB = "persist.sys.oem_slot1_db";
    private static final String PERSIST_SYS_OEM_SLOT2_DB = "persist.sys.oem_slot2_db";
    private static final String PERSIST_SYS_WIFI_CLICKABLE = "persist.sys.wifi_clickable";
    private static final String PERSIST_SYS_WIFI_DISABLE = "persist.sys.wifi_disable";
    private static final String PERSIST_SYS_WIFI_GREY = "persist.sys.wifi_grey";
    private static final int PERSIST_UNDEFINED = -1000;
    private static final int SECONDARY_CLICK = 3;
    private static final String TAG = "QSTileImplHelper";
    private static final String TILE_AIRPLANE = "airplane";
    private static final String TILE_BT = "bt";
    private static final String TILE_CAMERA = "camera";
    private static final String TILE_CELL = "cell";
    private static final String TILE_HOTSPOT = "hotspot";
    private static final String TILE_LOCATION = "location";
    private static final String TILE_NFC = "nfc";
    private static final String TILE_RINGERMODE = "ringermode";
    private static final String TILE_WIFI = "wifi";
    private static volatile QSTileImplHelper sQSTileImplHelper;
    private static SubscriptionManager sSubscriptionManager;
    private AudioManager mAudioManager;
    private Context mContext;

    private QSTileImplHelper(Context context) {
        sSubscriptionManager = (SubscriptionManager) context.getSystemService("telephony_subscription_service");
        this.mContext = context;
        this.mAudioManager = (AudioManager) context.getSystemService("audio");
    }

    public static QSTileImplHelper getInstance(Context context) {
        if (sQSTileImplHelper == null) {
            synchronized (QSTileImplHelper.class) {
                if (sQSTileImplHelper == null) {
                    sQSTileImplHelper = new QSTileImplHelper(context);
                }
            }
        }
        return sQSTileImplHelper;
    }

    public boolean isForbidden(String str, Message message) {
        if (FeatureOption.isOppoBusinessCustomSupport()) {
            if (message.what == 2 || message.what == 3 || message.what == 4) {
                return forbiddenForEnterpriseVersion(str);
            }
            return false;
        }
        if (CustomizeFeatureOption.isShowGPSTipForVoWifi(this.mContext) && message.what == 2 && str.equals(TILE_LOCATION)) {
            return new ColorLocationTileEx(this.mContext).showDialog();
        }
        return false;
    }

    public boolean isTileDisable(String str) {
        if (!FeatureOption.isOppoBusinessCustomSupport()) {
            return false;
        }
        switch (str) {
            case "cell":
                return isCellGrey();
            case "nfc":
                return isTileGrey(PERSIST_SYS_NFC_GREY, PERSIST_SYS_NFC_DISABLE);
            case "hotspot":
                return isTileGrey(PERSIST_SYS_AP_GREY, PERSIST_SYS_AP_DISABLE);
            case "location":
                return isTileGrey(PERSIST_SYS_GPS_GREY, PERSIST_SYS_GPS_DISABLE);
            case "wifi":
                return isTileGrey(PERSIST_SYS_WIFI_GREY, PERSIST_SYS_WIFI_DISABLE);
            case "bt":
                return isTileGrey(PERSIST_SYS_BT_GREY, PERSIST_SYS_BT_DISABLE);
            case "airplane":
                return isTileGrey(PERSIST_SYS_AIRPLANE_GREY, PERSIST_SYS_AIRPLANE_DISABLE);
            case "camera":
                return isTileGrey(PERSIST_SYS_CAMERA_GREY, PERSIST_SYS_CAMERA_DISABLE);
            case "ringermode":
                return isDisableVolumeMute(this.mAudioManager);
            default:
                return false;
        }
    }

    public void updateIconState(Context context, String str, QSTile.State state) {
        resetIconForDisable(str, state);
        if (resetIconForEnable(str, state)) {
            return;
        }
        tintIconForDisable(context, state);
    }

    private void resetIconForDisable(String str, QSTile.State state) {
        if (state == null) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "resetIconForDisable: state is null");
        }
        byte b = 0;
        state.state = 0;
        switch (str.hashCode()) {
            case -1367751899:
                b = !str.equals(TILE_CAMERA) ? (byte) -1 : (byte) 7;
                break;
            case -677011630:
                b = !str.equals(TILE_AIRPLANE) ? (byte) -1 : (byte) 6;
                break;
            case 3154:
                b = !str.equals(TILE_BT) ? (byte) -1 : (byte) 5;
                break;
            case 108971:
                b = !str.equals(TILE_NFC) ? (byte) -1 : (byte) 1;
                break;
            case 3049826:
                if (!str.equals(TILE_CELL)) {
                    b = -1;
                }
                break;
            case 3649301:
                b = !str.equals(TILE_WIFI) ? (byte) -1 : (byte) 4;
                break;
            case 1099603663:
                b = !str.equals("hotspot") ? (byte) -1 : (byte) 2;
                break;
            case 1901043637:
                b = !str.equals(TILE_LOCATION) ? (byte) -1 : (byte) 3;
                break;
            default:
                b = -1;
                break;
        }
        switch (b) {
            case 0:
                state.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_data_inactive);
                break;
            case 1:
                state.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_nfc_inactive);
                break;
            case 2:
                state.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_hotspot_inactive);
                break;
            case 3:
                state.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_location_inactive);
                break;
            case 4:
                state.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_wifi_inactive);
                break;
            case 5:
                state.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_bluetooth_inactive);
                break;
            case 6:
                state.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_airplane_inactive);
                break;
            case 7:
                state.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_camera_inactive);
                break;
        }
    }

    private void tintIconForDisable(Context context, QSTile.State state) {
        if (context == null || state == null || state.icon == null || state.icon.getDrawable(context) == null) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "resetIconForDisable: null");
            return;
        }
        Drawable drawable = state.icon.getDrawable(context);
        drawable.setTint(context.getColor(R.color.status_bar_qs_tile_icon_color_unavailable));
        state.icon = new QSTileImpl.DrawableIcon(drawable);
    }

    private boolean isCellGrey() {
        if (sSubscriptionManager.getDefaultDataPhoneId() == 0 && SystemProperties.getInt(PERSIST_SYS_OEM_SLOT1_DB, -1000) != -1000) {
            return SystemProperties.getInt(PERSIST_SYS_OEM_SLOT1_DB, -1000) == 0;
        }
        if (sSubscriptionManager.getDefaultDataPhoneId() == 1 && SystemProperties.getInt(PERSIST_SYS_OEM_SLOT2_DB, -1000) != -1000) {
            return SystemProperties.getInt(PERSIST_SYS_OEM_SLOT2_DB, -1000) == 0;
        }
        if (SystemProperties.getInt(PERSIST_SYS_CELL_GREY, -1000) != -1000) {
            return SystemProperties.getInt(PERSIST_SYS_CELL_GREY, -1000) == 1;
        }
        return SystemProperties.getInt(PERSIST_SYS_CELL_ENABLE, 1) == 0;
    }

    private boolean isCellForbidden() {
        if (sSubscriptionManager.getDefaultDataPhoneId() == 0 && SystemProperties.getInt(PERSIST_SYS_OEM_SLOT1_DB, -1000) != -1000) {
            return SystemProperties.getInt(PERSIST_SYS_OEM_SLOT1_DB, -1000) == 0 || SystemProperties.getInt(PERSIST_SYS_OEM_SLOT1_DB, -1000) == 1;
        }
        if (sSubscriptionManager.getDefaultDataPhoneId() == 1 && SystemProperties.getInt(PERSIST_SYS_OEM_SLOT2_DB, -1000) != -1000) {
            return SystemProperties.getInt(PERSIST_SYS_OEM_SLOT2_DB, -1000) == 0 || SystemProperties.getInt(PERSIST_SYS_OEM_SLOT2_DB, -1000) == 1;
        }
        if (SystemProperties.getInt(PERSIST_SYS_CELL_GREY, -1000) != -1000) {
            return SystemProperties.getInt(PERSIST_SYS_CELL_GREY, -1000) == 1 || SystemProperties.getInt(PERSIST_SYS_CELL_CLICKABLE, 1) == 0;
        }
        return SystemProperties.getInt(PERSIST_SYS_CELL_ENABLE, 1) == 0 || SystemProperties.getInt(PERSIST_SYS_CELL_CLICKABLE, 1) == 0;
    }

    private boolean isTileGrey(String str, String str2) {
        if (SystemProperties.getInt(str, -1000) == -1000) {
            return SystemProperties.getInt(str2, 0) == 1;
        }
        return SystemProperties.getInt(str, 0) == 1;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:32:0x0067  */
    private boolean forbiddenForEnterpriseVersion(String str) {
        switch (str) {
            case "cell":
                return isCellForbidden();
            case "nfc":
                return SystemProperties.getInt(PERSIST_SYS_NFC_CLICKABLE, 1) == 0 || isTileGrey(PERSIST_SYS_NFC_GREY, PERSIST_SYS_NFC_DISABLE);
            case "hotspot":
                return SystemProperties.getInt(PERSIST_SYS_AP_CLICKABLE, 1) == 0 || isTileGrey(PERSIST_SYS_AP_GREY, PERSIST_SYS_AP_DISABLE);
            case "location":
                return SystemProperties.getInt(PERSIST_SYS_GPS_CLICKABLE, 1) == 0 || isTileGrey(PERSIST_SYS_GPS_GREY, PERSIST_SYS_GPS_DISABLE);
            case "wifi":
                return SystemProperties.getInt(PERSIST_SYS_WIFI_CLICKABLE, 1) == 0 || isTileGrey(PERSIST_SYS_WIFI_GREY, PERSIST_SYS_WIFI_DISABLE);
            case "bt":
                return SystemProperties.getInt(PERSIST_SYS_BT_CLICKABLE, 1) == 0 || isTileGrey(PERSIST_SYS_BT_GREY, PERSIST_SYS_BT_DISABLE);
            case "airplane":
                return SystemProperties.getInt(PERSIST_SYS_AIRPLANE_CLICKABLE, 1) == 0 || isTileGrey(PERSIST_SYS_AIRPLANE_GREY, PERSIST_SYS_AIRPLANE_DISABLE);
            case "camera":
                return SystemProperties.getInt(PERSIST_SYS_CAMERA_CLICKABLE, 1) == 0 || isTileGrey(PERSIST_SYS_CAMERA_GREY, PERSIST_SYS_CAMERA_DISABLE);
            case "ringermode":
                return isDisableVolumeMute(this.mAudioManager);
            default:
                return false;
        }
    }

    public boolean isDisableVolumeMute(AudioManager audioManager) {
        if (audioManager != null) {
            return "true".equalsIgnoreCase(audioManager.getParameters(KEY_OPLUS_AUDIO_GET_MUTE_PHONE));
        }
        return false;
    }

    private boolean resetIconForEnable(String str, QSTile.State state) {
        if (!str.equals(TILE_RINGERMODE)) {
            return false;
        }
        state.state = 2;
        state.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_mute_active);
        return true;
    }
}
