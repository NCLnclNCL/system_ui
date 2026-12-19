package com.coloros.systemui.common.keyguard.feature;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Process;
import android.os.SystemProperties;
import android.telephony.ColorOSTelephonyManager;
import android.text.TextUtils;
import com.android.systemui.R;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardFeatureOption {
    private static final String CHARGE_TECHNOLOGY_NODE = "/sys/class/power_supply/battery/charge_technology";
    private static final int CHARGE_TECHNOLOGY_SUPERVOOC_NODE = 2;
    private static final String FACE_UNLOCK_SUPPORT = "android.hardware.biometrics.face";
    private static final int FAST_CHARGING_PIKACHU_SUPERVOOC_TYPE = 4;
    private static final String FAST_CHARGING_TYPE = "/sys/class/power_supply/usb/fast_chg_type";
    private static final String FEATURE_WAVEFORM_VIBRATOR = "oppo.feature.vibrator.waveform.support";
    private static final String IS_EXPONENTIAL_BRIGHTNESS_MODE = "oppo.exponential.brightness.mode";
    private static final String IS_LINEAR_MOTOR_SUPPORT_STRING = "oppo.hardware.linermotor.support";
    private static final String IS_SUPPORT_FINGERPRINT_FEATURE = "android.hardware.fingerprint";
    private static final String IS_SYSTEM_SUPER_POWER_DISABLED_STRING = "oppo.superpowersave.disable";
    private static final String KEYGUARD_SHOW_NETWORK_TYPE_FEATURE = "oppo.keyguard.show.networkstatus";
    private static final String MTK_GEMINI_FEATURE = "mtk.gemini.support";
    private static final String OPPO_AOD_SUPPORT = "oppo.aod.support";
    private static final String OPPO_CUSTOMIZE_EMM_PROJECT = "oppo.customize.function.disable_fingerprint_face";
    private static final String OPPO_DISPLAY_COLORMODE_SUPPORT = "oppo.display.colormode.support";
    private static final String OPPO_FACE_3D_SUPPORT = "oppo.hardware.face.3d.support";
    private static final String OPPO_FACE_NO_POWER_BLOCK_SUPPORT = "oppo.hardware.face.nopowerblock";
    private static final String OPPO_FINGERPRINT_DISABLE_DIMLAYER = "oppo.fingerprint.disable.dimlayer";
    private static final String OPPO_FINGERPRINT_OPTICAL_SUPPORT_FEATURE = "oppo.hardware.fingerprint.optical.support";
    private static final String OPPO_FINGERPRINT_SHUTTER = "oppo.camera.fingerprint.shutter";
    private static final String OPPO_HARDWARE_AON_SUPPORT = "oppo.hw.aon.support";
    private static final String OPPO_INDEX_BRIGHTNESS = "oppo.display.index.brightness.support";
    private static final String OPPO_KEYGUARD_PICTORIAL_DISABLE_FEATURE = "oppo.keyguard.disable.pictorial";
    private static final String OPPO_MOTOR_SUPPORT = "oppo.hardware.motor.support";
    private static final String OPPO_PROXIMITY_NEED_DELAY = "oppo.proximity.need.delay";
    private static final String OPPO_PROXIMITY_TP_SUPPORT = "oppo.proximity.tp.support";
    private static final String OPPO_SCREENHOLE_POSITION = "ro.oppo.screenhole.positon";
    private static final String OPPO_SENSOR_FUSIONLIGHT_SUPPORT = "oppo.sensor.fusionlight.support";
    private static final String OPPO_SEPARATE_SOFT = "ro.separate.soft";
    private static final String OPPO_SIDE_FINGERPRINT = "oppo.side.touch.fingerprint.sensor";
    private static final String PACKAGE_CONTACTS = "com.android.contacts";
    private static final String PIKACHU_VOOC_ANIMATION_FEATURE = "oppo.pikachu.vooc.animation";
    private static final String QCOM_PLATFORM_FEATURE = "oppo.hw.manufacturer.qualcomm";
    private static final String SUPPORT_CHILDREN_MODE = "oppo.childspace.support";
    private static final String SUPPORT_HIGH_FRAME_120 = "oppo.dynamicfpsswitch.feature.support";
    private static final String SUPPORT_HIGH_FRAME_90 = "oppo.display.screen.90hz.support";
    private static final String SUPPORT_KEYGUARD_EXP_VERSION_FEATURE = "oppo.version.exp";
    private static final String SUPPORT_RESOLUTION_SWITCH = "oppo.resolutionswitch.feature.support";
    private static final String SUPPORT_WIRELESS_CHARGING = "oppo.power.onwirelesscharger.support";
    private static final String TAG = "KeyguardFeatureOption";
    private static boolean sColorModeSupport = false;
    private static boolean sFeatureWaveformVibratorSupport = false;
    private static boolean sFingerprintUnlockSupport = false;
    private static boolean sIsAodSupport = false;
    private static boolean sIsAonHardwareSupport = false;
    private static boolean sIsBoldPinholeFrontCameraAnim = false;
    private static boolean sIsClockGlobalThemeEnable = false;
    private static boolean sIsEmmProject = false;
    private static boolean sIsExponentialBrightnessMode = false;
    private static boolean sIsFaceGlobalThemeEnable = false;
    private static boolean sIsFaceNoPowerBlockSupport = false;
    private static boolean sIsFpGlobalThemeEnable = false;
    private static boolean sIsHasPikachuAnimationFeature = false;
    private static boolean sIsHighFramePlatform = false;
    private static boolean sIsKeyguardIconShouldTint = false;
    private static boolean sIsLinearMotorSupport = false;
    private static boolean sIsMotorHardwareSupport = false;
    private static boolean sIsNotUseCameraMotorUpAnimation = false;
    private static boolean sIsOnlySupportSingleCard = false;
    private static boolean sIsOppoContactsEnabled = false;
    private static boolean sIsOppoSupportMtkGemini = false;
    private static boolean sIsPictorialDisabled = true;
    private static boolean sIsSherry = false;
    private static boolean sIsSuperPowerModeSupport = true;
    private static boolean sIsSupportCameraFpShutter = false;
    private static boolean sIsSupportChildrenMode = false;
    private static boolean sIsSupportDoublePinholeFrontCameraAnim = false;
    private static boolean sIsSupportEsimCard = false;
    private static boolean sIsSupportFaceUnlock = false;
    private static boolean sIsSupportFaceUnlock3D = false;
    private static String sIsSupportGundamVoocAnimation = null;
    private static boolean sIsSupportIndexBrightness = false;
    private static boolean sIsSupportKeyguardExpVersion = false;
    private static boolean sIsSupportNetworkType = false;
    private static boolean sIsSupportOppoClockStyle = true;
    private static boolean sIsSupportOppoProximityTp;
    private static boolean sIsSupportPinholeFrontCameraAnim;
    private static boolean sIsSupportResolutionSwitch;
    private static boolean sIsSupportSideFingerprint;
    private static boolean sIsSupportSupervoocCharging;
    private static boolean sIsSupportWirelessCharging;
    private static boolean sOnScreenFingerprintDisableAppDimlayer;
    private static boolean sOnScreenFingerprintSupport;
    private static PackageManager sPackageManager;
    private static String sPinholeFrontCameraPosition;
    private static boolean sTpFusionlightSensor;
    private static boolean sTpProximitySensor;

    public static void loadFeatureOption(Context context) {
        if (context == null) {
            LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "loadFeatureOption, context is null!");
            return;
        }
        sPackageManager = context.getPackageManager();
        PackageManager packageManager = sPackageManager;
        if (packageManager == null) {
            LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "loadFeatureOption, cannot get packageManager!");
            return;
        }
        sFingerprintUnlockSupport = packageManager.hasSystemFeature(IS_SUPPORT_FINGERPRINT_FEATURE);
        sOnScreenFingerprintSupport = sPackageManager.hasSystemFeature(OPPO_FINGERPRINT_OPTICAL_SUPPORT_FEATURE);
        sOnScreenFingerprintSupport &= sFingerprintUnlockSupport;
        sOnScreenFingerprintDisableAppDimlayer = sPackageManager.hasSystemFeature(OPPO_FINGERPRINT_DISABLE_DIMLAYER);
        sIsSupportIndexBrightness = sPackageManager.hasSystemFeature(OPPO_INDEX_BRIGHTNESS);
        sFeatureWaveformVibratorSupport = sPackageManager.hasSystemFeature(FEATURE_WAVEFORM_VIBRATOR);
        sIsLinearMotorSupport = sPackageManager.hasSystemFeature(IS_LINEAR_MOTOR_SUPPORT_STRING);
        sTpProximitySensor = sPackageManager.hasSystemFeature(OPPO_PROXIMITY_NEED_DELAY);
        sIsSupportOppoProximityTp = sPackageManager.hasSystemFeature(OPPO_PROXIMITY_TP_SUPPORT);
        sTpFusionlightSensor = sPackageManager.hasSystemFeature(OPPO_SENSOR_FUSIONLIGHT_SUPPORT);
        sColorModeSupport = sPackageManager.hasSystemFeature(OPPO_DISPLAY_COLORMODE_SUPPORT);
        sIsEmmProject = sPackageManager.hasSystemFeature(OPPO_CUSTOMIZE_EMM_PROJECT);
        sIsAodSupport = sPackageManager.hasSystemFeature(OPPO_AOD_SUPPORT);
        sIsMotorHardwareSupport = sPackageManager.hasSystemFeature(OPPO_MOTOR_SUPPORT);
        sIsFaceNoPowerBlockSupport = sPackageManager.hasSystemFeature(OPPO_FACE_NO_POWER_BLOCK_SUPPORT);
        sIsPictorialDisabled = sPackageManager.hasSystemFeature(OPPO_KEYGUARD_PICTORIAL_DISABLE_FEATURE);
        sIsSupportFaceUnlock = sPackageManager.hasSystemFeature(FACE_UNLOCK_SUPPORT);
        sIsSupportFaceUnlock3D = sPackageManager.hasSystemFeature(OPPO_FACE_3D_SUPPORT);
        sIsSupportChildrenMode = sPackageManager.hasSystemFeature(SUPPORT_CHILDREN_MODE);
        sIsSupportKeyguardExpVersion = sPackageManager.hasSystemFeature(SUPPORT_KEYGUARD_EXP_VERSION_FEATURE);
        sIsOnlySupportSingleCard = ColorOSTelephonyManager.getDefault(context).isOppoSingleSimCard();
        sIsOppoSupportMtkGemini = sPackageManager.hasSystemFeature(MTK_GEMINI_FEATURE);
        boolean z = true;
        if (Character.getNumericValue(readNode(CHARGE_TECHNOLOGY_NODE)) == 2) {
            sIsSupportSupervoocCharging = true;
        }
        sIsHasPikachuAnimationFeature = sPackageManager.hasSystemFeature(PIKACHU_VOOC_ANIMATION_FEATURE) && ColorOSFeatureOption.isColorOSStyle();
        sIsSupportNetworkType = sPackageManager.hasSystemFeature(KEYGUARD_SHOW_NETWORK_TYPE_FEATURE);
        sIsSupportGundamVoocAnimation = SystemProperties.get("ro.oppo.gundam", "false");
        sIsClockGlobalThemeEnable = context.getResources().getBoolean(R.bool.keyguard_clock_global_theme_enable);
        sIsFpGlobalThemeEnable = context.getResources().getBoolean(R.bool.keyguard_fp_global_theme_enable);
        sIsFaceGlobalThemeEnable = context.getResources().getBoolean(R.bool.keyguard_face_global_theme_enable);
        sIsKeyguardIconShouldTint = context.getResources().getBoolean(R.bool.keyguard_icon_should_tint);
        sIsSupportResolutionSwitch = sPackageManager.hasSystemFeature(SUPPORT_RESOLUTION_SWITCH);
        String str = SystemProperties.get("ro.separate.soft", "");
        sIsNotUseCameraMotorUpAnimation = str.equals("19011") || str.equals("19301") || str.equals("19531") || str.equals("19305") || str.equals("19012") || str.equals("19532") || str.equals("19533");
        sIsSherry = str.equals("19536") || str.equals("19537") || str.equals("19538") || str.equals("19539");
        sIsSupportEsimCard = str.equals("20214");
        sIsSupportWirelessCharging = sPackageManager.hasSystemFeature(SUPPORT_WIRELESS_CHARGING);
        sIsSuperPowerModeSupport = !sPackageManager.hasSystemFeature(IS_SYSTEM_SUPER_POWER_DISABLED_STRING);
        sPinholeFrontCameraPosition = SystemProperties.get(OPPO_SCREENHOLE_POSITION, "");
        if (!TextUtils.isEmpty(sPinholeFrontCameraPosition)) {
            try {
                String[] strArrSplit = sPinholeFrontCameraPosition.split(":");
                String[] strArrSplit2 = strArrSplit[0].split(NavigationBarInflaterView.BUTTON_SEPARATOR);
                String[] strArrSplit3 = strArrSplit[1].split(NavigationBarInflaterView.BUTTON_SEPARATOR);
                int i = Integer.parseInt(strArrSplit2[0]);
                int i2 = Integer.parseInt(strArrSplit2[1]);
                int i3 = Integer.parseInt(strArrSplit3[0]) - i;
                int i4 = Integer.parseInt(strArrSplit3[1]) - i2;
                sIsSupportPinholeFrontCameraAnim = i3 == i4;
                sIsSupportDoublePinholeFrontCameraAnim = i3 > i4;
                if (strArrSplit.length > 2) {
                    sIsBoldPinholeFrontCameraAnim = true;
                }
            } catch (Exception unused) {
                LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "get positon fails");
            }
        }
        sIsHighFramePlatform = (sPackageManager.hasSystemFeature(SUPPORT_HIGH_FRAME_90) || sPackageManager.hasSystemFeature(SUPPORT_HIGH_FRAME_120)) && str.equals("19081");
        sIsSupportSideFingerprint = sPackageManager.hasSystemFeature(OPPO_SIDE_FINGERPRINT);
        sIsSupportCameraFpShutter = sPackageManager.hasSystemFeature(OPPO_FINGERPRINT_SHUTTER);
        sIsExponentialBrightnessMode = sPackageManager.hasSystemFeature(IS_EXPONENTIAL_BRIGHTNESS_MODE);
        if (isSupportKeyguardExpVersion() && !isSystemAppEnabled(context, "com.android.contacts")) {
            z = false;
        }
        sIsOppoContactsEnabled = z;
        LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, new LogUtil.IDebug() { // from class: com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption.1
            @Override // com.coloros.common.util.LogUtil.IDebug
            public String debugInfo() {
                return KeyguardFeatureOption.getPrintableFeatrueString();
            }
        });
        sIsAonHardwareSupport = sPackageManager.hasSystemFeature(OPPO_HARDWARE_AON_SUPPORT);
    }

    public static boolean isSupportSuperVoocCharging() {
        return sIsSupportSupervoocCharging;
    }

    public static boolean isSupportChargingAnimation() {
        return ColorOSFeatureOption.isColorOSStyle();
    }

    public static boolean isHasPikachuAnimationFeature() {
        return sIsHasPikachuAnimationFeature;
    }

    public static boolean isSupportGundamAnimation() {
        return "true".equals(sIsSupportGundamVoocAnimation);
    }

    public static boolean isSupportOppoClockStyle() {
        return sIsSupportOppoClockStyle;
    }

    public static boolean isSupportNetworkType() {
        return sIsSupportNetworkType;
    }

    public static boolean isSupportOnScreenFingerprint() {
        if (Process.myUserHandle().isSystem()) {
            return sOnScreenFingerprintSupport;
        }
        return false;
    }

    public static boolean isHighFramePlatform() {
        return sIsHighFramePlatform;
    }

    public static boolean isTpProximitySensor() {
        return sIsSupportOppoProximityTp;
    }

    public static boolean isDisableAppDimLayer() {
        return sOnScreenFingerprintDisableAppDimlayer;
    }

    public static boolean isSupportIndexBrightness() {
        return sIsSupportIndexBrightness;
    }

    public static boolean isWaveformVibratorSupport() {
        return sFeatureWaveformVibratorSupport;
    }

    public static boolean isSupportChildrenMode() {
        return sIsSupportChildrenMode;
    }

    public static boolean isSupportKeyguardExpVersion() {
        return sIsSupportKeyguardExpVersion;
    }

    public static boolean isSupportOnlySingleCard() {
        return sIsOnlySupportSingleCard;
    }

    public static boolean isOppoSupportMtkGemini() {
        return sIsOppoSupportMtkGemini;
    }

    public static boolean isSupportColorMode() {
        return sColorModeSupport;
    }

    public static boolean isSupportFingerprintUnlock() {
        return sFingerprintUnlockSupport;
    }

    public static boolean isSupportMotorHardWare() {
        return sIsMotorHardwareSupport;
    }

    public static boolean isFaceNoPowerBlockSupport() {
        return sIsFaceNoPowerBlockSupport;
    }

    public static boolean isSupportPictorial() {
        return sIsPictorialDisabled;
    }

    public static boolean isSupportFaceUnlock() {
        return sIsSupportFaceUnlock;
    }

    public static boolean isSupportFaceUnlock3dSupport() {
        return sIsSupportFaceUnlock3D;
    }

    public static boolean isSupportCameraFpShutter() {
        return sIsSupportCameraFpShutter;
    }

    public static boolean isSupportSideFingerprint() {
        return sIsSupportSideFingerprint;
    }

    public static boolean isClockGlobalThemeEnable() {
        return sIsClockGlobalThemeEnable;
    }

    public static void updateGlobalThemeFeature(Context context) {
        sIsClockGlobalThemeEnable = context.getResources().getBoolean(R.bool.keyguard_clock_global_theme_enable);
        sIsFpGlobalThemeEnable = context.getResources().getBoolean(R.bool.keyguard_fp_global_theme_enable);
        sIsFaceGlobalThemeEnable = context.getResources().getBoolean(R.bool.keyguard_face_global_theme_enable);
        sIsKeyguardIconShouldTint = context.getResources().getBoolean(R.bool.keyguard_icon_should_tint);
    }

    public static boolean isFingerprintGlobalThemeEnable() {
        return sIsFpGlobalThemeEnable;
    }

    public static boolean isFaceGlobalThemeEnable() {
        return sIsFaceGlobalThemeEnable;
    }

    public static boolean isKeyguardIconShouldTint() {
        return sIsKeyguardIconShouldTint;
    }

    public static boolean isNotUsedCameraMotorUpAnim() {
        return sIsNotUseCameraMotorUpAnimation;
    }

    public static boolean isSupportPinholeFrontCamera() {
        return sIsSupportPinholeFrontCameraAnim;
    }

    public static boolean isSupportDoublePinholeFrontCamera() {
        return sIsSupportDoublePinholeFrontCameraAnim;
    }

    public static boolean isBoldPinholeFrontCamera() {
        return sIsBoldPinholeFrontCameraAnim;
    }

    public static boolean isSupportResolutionSwitch() {
        return sIsSupportResolutionSwitch;
    }

    public static String getPinholeFrontCameraPositon() {
        return sPinholeFrontCameraPosition;
    }

    public static boolean isSupportWirelessCharging() {
        return sIsSupportWirelessCharging;
    }

    public static boolean isSuperPowerModeSupport() {
        return sIsSuperPowerModeSupport;
    }

    public static boolean isExponentialBrightnessMode() {
        return sIsExponentialBrightnessMode;
    }

    public static boolean isSupportAonHardware() {
        return sIsAonHardwareSupport;
    }

    public static boolean isIsOppoContactsEnabled() {
        return sIsOppoContactsEnabled;
    }

    public static boolean isSupportEsimCard() {
        return sIsSupportEsimCard;
    }

    public static boolean isSherry() {
        return sIsSherry;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String getPrintableFeatrueString() {
        String property = System.getProperty(" line.separator", "\n");
        return "  sFingerprintUnlockSupport: " + sFingerprintUnlockSupport + property + "  sOnScreenFingerprintSupport: " + sOnScreenFingerprintSupport + property + "  sOnScreenFingerprintDisableAppDimlayer: " + sOnScreenFingerprintDisableAppDimlayer + property + "  sFeatureWaveformVibratorSupport: " + sFeatureWaveformVibratorSupport + property + "  sIsLinearMotorSupport: " + sIsLinearMotorSupport + property + "  sTpProximitySensor: " + sTpProximitySensor + property + "  sIsSupportOppoProximityTp: " + sIsSupportOppoProximityTp + property + "  sTpFusionlightSensor: " + sTpFusionlightSensor + property + "  sColorModeSupport: " + sColorModeSupport + property + "  sIsAodSupport: " + sIsAodSupport + property + "  sIsMotorHardwareSupport: " + sIsMotorHardwareSupport + property + "  sIsFaceNoPowerBlockSupport: " + sIsFaceNoPowerBlockSupport + property + "  sIsSupportSupervoocCharging: " + sIsSupportSupervoocCharging + property + "  sIsHasPikachuAnimationFeature: " + sIsHasPikachuAnimationFeature + property + "  sIsSupportGundamVoocAnimation: " + sIsSupportGundamVoocAnimation + property + "  sIsHighFramePlatform: " + sIsHighFramePlatform + property + "  sIsSupportWirelessCharging: " + sIsSupportWirelessCharging + property;
    }

    public static boolean isFastChargingPikachuType() {
        try {
            return Character.getNumericValue(readNode(FAST_CHARGING_TYPE)) == 4;
        } catch (Exception e) {
            LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, e.getMessage());
            return false;
        }
    }

    /* JADX WARN: Code duplicated, block: B:37:0x0071 A[Catch: IOException -> 0x0075, TRY_LEAVE, TryCatch #4 {IOException -> 0x0075, blocks: (B:35:0x006c, B:37:0x0071), top: B:45:0x006c }] */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r3v0 */
    /* JADX WARN: Type inference failed for: r3v1 */
    /* JADX WARN: Type inference failed for: r3v10 */
    /* JADX WARN: Type inference failed for: r3v11 */
    /* JADX WARN: Type inference failed for: r3v12, types: [java.lang.String] */
    /* JADX WARN: Type inference failed for: r3v13 */
    /* JADX WARN: Type inference failed for: r3v14 */
    /* JADX WARN: Type inference failed for: r3v15 */
    /* JADX WARN: Type inference failed for: r3v16 */
    /* JADX WARN: Type inference failed for: r3v17 */
    /* JADX WARN: Type inference failed for: r3v18 */
    /* JADX WARN: Type inference failed for: r3v2 */
    /* JADX WARN: Type inference failed for: r3v3, types: [java.io.BufferedReader] */
    /* JADX WARN: Type inference failed for: r3v4 */
    /* JADX WARN: Type inference failed for: r3v5, types: [java.io.BufferedReader] */
    /* JADX WARN: Type inference failed for: r3v6, types: [java.io.BufferedReader] */
    /* JADX WARN: Type inference failed for: r3v7 */
    /* JADX WARN: Type inference failed for: r3v9 */
    public static char readNode(String str) throws Throwable {
        FileReader fileReader;
        String str2 = "readNode,final close IOException!";
        ?? line = 0;
        line = 0;
        line = 0;
        line = 0;
        line = 0;
        line = 0;
        line = 0;
        char cCharAt = 0;
        try {
            try {
                try {
                    fileReader = new FileReader(str);
                    try {
                        BufferedReader bufferedReader = new BufferedReader(fileReader);
                        try {
                            line = bufferedReader.readLine();
                            cCharAt = line != 0 ? line.charAt(0) : (char) 0;
                            bufferedReader.close();
                        } catch (FileNotFoundException unused) {
                            line = bufferedReader;
                            LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "readNode,FileNotFoundException!");
                            if (line != 0) {
                                line.close();
                            }
                            if (fileReader != null) {
                            }
                            StringBuilder sb = new StringBuilder();
                            str2 = "readNode, prop = ";
                            sb.append("readNode, prop = ");
                            sb.append(cCharAt);
                            LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, sb.toString());
                            return cCharAt;
                        } catch (IOException unused2) {
                            line = bufferedReader;
                            LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "readNode,IOException!");
                            if (line != 0) {
                                line.close();
                            }
                            if (fileReader != null) {
                            }
                            StringBuilder sb2 = new StringBuilder();
                            str2 = "readNode, prop = ";
                            sb2.append("readNode, prop = ");
                            sb2.append(cCharAt);
                            LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, sb2.toString());
                            return cCharAt;
                        } catch (Throwable th) {
                            line = bufferedReader;
                            th = th;
                            if (line != 0) {
                                try {
                                    line.close();
                                    if (fileReader != null) {
                                        fileReader.close();
                                    }
                                } catch (IOException unused3) {
                                    LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, str2);
                                    throw th;
                                }
                            } else if (fileReader != null) {
                                fileReader.close();
                            }
                            throw th;
                        }
                    } catch (FileNotFoundException unused4) {
                    } catch (IOException unused5) {
                    }
                } catch (FileNotFoundException unused6) {
                    fileReader = null;
                } catch (IOException unused7) {
                    fileReader = null;
                } catch (Throwable th2) {
                    th = th2;
                    fileReader = null;
                }
                fileReader.close();
                StringBuilder sb3 = new StringBuilder();
                str2 = "readNode, prop = ";
                sb3.append("readNode, prop = ");
                sb3.append(cCharAt);
                LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, sb3.toString());
                return cCharAt;
            } catch (Throwable th3) {
                th = th3;
            }
        } catch (IOException unused8) {
            LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "readNode,final close IOException!");
        }
    }

    private static boolean isSystemAppEnabled(Context context, String str) {
        if (context == null || TextUtils.isEmpty(str)) {
            KgdLogUtil.wraning(TAG, "isSystemAppEnabledForExp return true for context is null or package name is null!");
            return true;
        }
        ApplicationInfo applicationInfo = null;
        try {
            applicationInfo = context.getPackageManager().getApplicationInfo(str, 1048576);
        } catch (Exception e) {
            KgdLogUtil.wraning(TAG, "isSystemAppEnabledForExp : e = " + e.getMessage());
        }
        return applicationInfo != null && applicationInfo.enabled;
    }
}
