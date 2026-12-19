package com.coloros.systemui.qs.helper;

import com.coloros.systemui.common.statusbar.feature.StatusBarFeatureOption;

/* JADX INFO: loaded from: classes2.dex */
public class QSTileFilterHelper {
    private static final String AUTO_SCREEN_TEMPERATURE = "custom(com.color.eyeprotect/.services.AutoScreenTemperatureTileService)";
    private static final String IRIS5 = "custom(com.android.settings/com.coloros.settings.feature.display.video.Iris5TileService)";
    private static final String OSIE = "custom(com.android.settings/com.coloros.settings.feature.display.video.OsieTileService)";
    private static final String SMART_DRIVE = "custom(com.coloros.smartdrive/.ui.SmartDriveTile)";
    private static final String WIRELESS_CHARGE = "custom(com.coloros.oppoguardelf/com.coloros.powermanager.wirelesscharg.WirelessReverseControService)";

    private QSTileFilterHelper() {
    }

    public static QSTileFilterHelper getInstance() {
        return SingletonHolder.INSTANCE;
    }

    private static class SingletonHolder {
        private static final QSTileFilterHelper INSTANCE = new QSTileFilterHelper();

        private SingletonHolder() {
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:20:0x003f  */
    public boolean filterRemoveSpecs(String str) {
        byte b;
        switch (str) {
            case "custom(com.android.settings/com.coloros.settings.feature.display.video.OsieTileService)":
                b = 4;
                break;
            case "custom(com.coloros.oppoguardelf/com.coloros.powermanager.wirelesscharg.WirelessReverseControService)":
                b = 2;
                break;
            case "custom(com.coloros.smartdrive/.ui.SmartDriveTile)":
                b = 0;
                break;
            case "custom(com.android.settings/com.coloros.settings.feature.display.video.Iris5TileService)":
                b = 3;
                break;
            case "custom(com.color.eyeprotect/.services.AutoScreenTemperatureTileService)":
                b = 1;
                break;
            default:
                b = -1;
                break;
        }
        if (b != 0) {
            if (b != 1) {
                if (b != 2) {
                    if (b == 3) {
                        if (!StatusBarFeatureOption.isIris5Support()) {
                            return true;
                        }
                    } else if (b == 4 && (StatusBarFeatureOption.isIris5Support() || !StatusBarFeatureOption.isOsieSupport())) {
                        return true;
                    }
                } else if (!StatusBarFeatureOption.isWirelessChargeSupport()) {
                    return true;
                }
            } else if (!StatusBarFeatureOption.isTemperatureSupport()) {
                return true;
            }
        } else if (StatusBarFeatureOption.isSmartDriveDisable()) {
            return true;
        }
        return false;
    }
}
