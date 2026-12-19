package com.coloros.systemui.notification.power;

import android.app.ActivityManager;
import android.app.ActivityManagerNative;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Configuration;
import android.database.ContentObserver;
import android.graphics.drawable.Icon;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.PowerManager;
import android.os.SystemClock;
import android.os.SystemProperties;
import android.os.UserHandle;
import android.provider.Settings;
import android.telecom.TelecomManager;
import android.text.method.ScrollingMovementMethod;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.core.app.NotificationCompat;
import color.support.v7.app.AlertDialog;
import com.android.settingslib.fuelgauge.Estimate;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.SystemUI;
import com.android.systemui.keyguard.KeyguardViewMediator;
import com.android.systemui.media.NotificationPlayer;
import com.android.systemui.statusbar.NotificationListener;
import com.android.systemui.statusbar.policy.BatteryController;
import com.android.systemui.statusbar.policy.ConfigurationController;
import com.android.systemui.util.NotificationChannels;
import com.color.compat.view.WindowManagerNative;
import com.color.support.widget.ColorSecurityAlertDialog;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.thread.ThreadManager;
import com.coloros.common.util.AppInfoUtil;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.manager.ColorOSNavigationBarManager;
import com.coloros.systemui.common.observer.SuperPowerSaveSettingsObserver;
import com.coloros.systemui.common.util.NotificationID;
import com.coloros.systemui.gesture.VibrationHelper;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialWallpaperInfo;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.NotificationFeatureOption;
import com.coloros.systemui.notification.extend.PowerUIExt;
import com.coloros.systemui.notification.helper.FullScreenBannerHelper;
import com.coloros.systemui.notification.helper.KeyguardHelper;
import com.coloros.systemui.notification.helper.LowBatteryWarningDelayHelper;
import com.coloros.systemui.notification.usb.UsbService;
import com.coloros.systemui.notification.util.NotificationUtil;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileDescriptor;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Arrays;

/* JADX INFO: loaded from: classes2.dex */
public class ColorosPowerUI extends SystemUI implements ConfigurationController.ConfigurationListener {
    private static final String ACTION = "com.coloros.afterserviceinfo.OPPO_AFTER_SERVICE";
    private static final String ACTION_EXP = "com.oppoex.afterservice.AFTER_SERVICE_ACT";
    private static final String ACTION_POWER_SAVE_MODE_CHANGED = "com.oppo.ACTION_SAVEMODE_CONTROL_SYSTEMUI_TO_POWERMANAGER";
    public static final String ACTION_SET_SAFE_VOLUME = "android.media.action.SET_SAFE_VOLUME";
    private static final String ACTION_TO_POWER_USAGE = "oppo.intent.action.powermanager.PowerConsumptionRankings";
    private static final int BACK_LIGHT_OPTIMIZED = 0;
    private static final int BATTERY_CONNECTED_NOT_GOOD = 32;
    private static final String BATTERY_ENCRYPTED_PATH = "proc/charger/hmac";
    private static final int BATTERY_FULL = 19584;
    private static final int BATTERY_LOW_LEVEL_SUPER = 10;
    private static final int BATTERY_LOW_LEVEL_SUPER_MID = 5;
    private static final int BATTER_COLD_TEMPERATURE = 16;
    private static final int BATTER_OVER_TEMPERATURE = 8;
    private static final int BATTER_OVER_VOLTAGE = 64;
    private static final int CHARGER_OVER_TIME = 512;
    private static final int CHARGER_OVER_VOLTAGE = 2;
    private static final int CHARGE_ERROR_DIALOG_ALL = -1;
    private static final int CHARGE_ERROR_DIALOG_BATTERY_TEMP_HIGH = 4;
    private static final int CHARGE_ERROR_DIALOG_BATTERY_TEMP_LOW = 3;
    private static final int CHARGE_ERROR_DIALOG_BATTERY_VOL_HIGH = 2;
    private static final int CHARGE_ERROR_DIALOG_CHARGE_VOL_HIGH = 1;
    private static final int CHARGE_ERROT_DIALOG_BATTERY_CONNECT_ERROR = 5;
    private static final int CHARGE_ERROT_DIALOG_CHARGE_TIMEOUT = 6;
    private static final int CHARGE_FULL_DIALOG = 7;
    private static final int CHARGE_FULL_DIALOG_BATTERY_TEMP_HIGH = 8;
    private static final int CHARGE_FULL_DIALOG_BATTERY_TEMP_LOW = 9;
    private static final int CHARGE_FULL_DIALOG_BATTERY_THIRD_FULL = 10;
    private static final int DARK_MODE_OPTIMIZED = 5;
    private static final int DEF_BATTERY_LEVEL = 100;
    private static final int DEF_CHARGE_VOL_STATUS = 3;
    private static final int DEF_VIBRATE_DELAY_MILLIS = 100;
    private static final int EVENT_LOW_BATTERY_WARN_SOUND = 10;
    private static final String FEATURE_RATE = "oppo.dynamicfpsswitch.feature.support";
    private static final String FEATURE_RATE120HZ = "oppo.display.screen.120hz.support";
    private static final String FEATURE_RATE90HZ = "oppo.display.screen.90hz.support";
    private static final String FEATURE_RESOLUTION = "oppo.resolutionswitch.feature.support";
    private static final String FIELD_NAME = "mLayout";
    private static final int FIRST_BOOT_LOW_BATTERY_RESET = 12;
    private static final long FIRST_BOOT_LOW_BATTERY_RESET_DELAY = 10000;
    private static final int FIRST_BOOT_LOW_BATTERY_WARN_SHOW = 11;
    private static final long FIRST_BOOT_LOW_BATTERY_WARN_SHOW_DELAY = 8000;
    public static final String GAME_VOLUME_VOID = "game_volume_void";
    private static final String IS_NEVER_MIND = "is_non_original_battery_dialog_never_remind";
    private static final String IS_SMART_ENABLE = "is_smart_enable";
    private static final int NEVER_MIND = 1;
    private static final int NEVER_MIND_DEFAULT = 0;
    private static final String NEW_FILE_BATTERY_NOTIFY_CODE = "/sys/class/power_supply/battery/notify_code";
    private static final int NOTIFY_HIGHTEMP_BAT_FULL = 1024;
    private static final int NOTIFY_LOWTEMP_BAT_FULL = 2048;
    private static final int NOTIFY_NORMAL_BAT_FULL = 128;
    private static final int NOTIFY_THIRD_BAT_FULL = 16384;
    private static final int OLD_CHARGE_VOL_STATUS = 3;
    private static final int POWER_CONNECT = 0;
    private static final int POWER_DISCONNECT = 1;
    private static final String POWER_SAVE_BACKLIGHT_SWITCH_STATE = "power_save_backlight_state";
    private static final String POWER_SAVE_BACKLIGHT_SYNC_SWITCH_STATE = "power_save_sync_state";
    private static final String POWER_SAVE_DARK_MODE_SWITCH_STATE = "power_save_ColorDarkMode_change_night_mode";
    private static final String POWER_SAVE_REFRESH_SWITCH_STATE = "power_save_coloros_screen_refresh_rate";
    private static final String POWER_SAVE_RESOLUTION_SWITCH_STATE = "power_save_coloros_screen_resolution_adjust";
    private static final String POWER_SAVE_SREENOFF_TIME_SWITCH_STATE = "power_save_screenoff_time_state";
    private static final int REFRESH_RATE_OPTIMIZED = 4;
    private static final int RESOLUTION_OPTIMIZED = 3;
    private static final int SCREEN_OFF_OPTIMIZED = 1;
    private static final String SOUNDDIRECTORY = "/system/media/audio/ui/";
    private static final String SUPER_POWER_DIALOG_PKG = "com.coloros.oppoguardelf";
    private static final String SUPER_POWER_DIALOG_SET = "Dialog";
    private static final String SUPER_POWER_DIALOG_SOURCE = "source";
    private static final String SUPER_POWER_DIALOG_STATE = "state";
    public static final String SUPER_POWER_SAVE_FUNC = "super_powersave_on";
    public static final String SUPER_POWER_SAVE_LAUNCH = "super_powersave_launcher_enter";
    private static final int SYNC_OPTIMIZED = 2;
    private static final long SYSTEM_BOOT_TIME = 50000;
    private static final String TAG = "ColorOs_PowerUI";
    public static final String VOLUME_ALLOWED = "game_space_over";
    private static final int WARNNING_LEVEL1 = 20;
    private static final int WARNNING_LEVEL2 = 10;
    private static final String ZERO = "0";
    TextView mBatteryLevelTextView;
    private int mBatteryLowTitleId;
    private String mChargingNotifySoundPath;
    private Notification.Action[] mDlgActions;
    private String mDlgNotificationContent;
    private PendingIntent mDlgNotificationContentIntnet;
    private String mDlgNotificationTitle;
    FullScreenBannerHelper mFullScreenBannerHelper;
    AlertDialog mInvalidChargerDialog;
    int mLowBatteryAlertCloseLevel;
    AlertDialog mLowBatteryDialog;
    private LowBatteryWarningDelayHelper mLowBatteryDialogDelayHelper;
    private ColorSecurityAlertDialog mNonOriginalDialog;
    private AlertDialog mOverVolumDialog;
    private ProvisionedObserver mProvisionedObserver;
    private int mScreenHeight;
    private int mScreenWidth;
    private String mStringNotifyCode;
    private int mWarningLevel;
    int mBatteryLevel = 100;
    int mBatteryStatus = 1;
    int mPlugType = 0;
    int mOppoPlugType = 0;
    int mInvalidCharger = 0;
    int[] mLowBatteryReminderLevels = new int[4];
    NotificationManager mNotificationManager = null;
    private boolean mHideLowBDialog = true;
    private NotificationPlayer mNP = new NotificationPlayer("PowerUI");
    private int mBatteryVolStatus = -1;
    private boolean mBatteryPlugged = false;
    private boolean mChargeTimeout = false;
    private int mOldChargeVolStatus = 3;
    private int mOldBatteryVolStatus = 3;
    private boolean mOldBatteryPlugged = false;
    private boolean mOldChargeTimeout = false;
    private AlertDialog mChargeErrorDialog = null;
    private int mChargeErrorDialogType = -1;
    private boolean mShowChargerVoltageDialog = false;
    private boolean mShowBatteryVoltageDialog = false;
    private boolean mShowChargeTimeoutDialog = false;
    private boolean mInBatteryLow = false;
    private boolean mMediaPlayerInUse = false;
    private boolean mIsLowBatteryFistBoot = false;
    private String mLastLocale = "";
    private int mCurrentUiMode = 0;
    private int mCurrentDensityDpi = 0;
    private float mCurrentFontScale = 0.0f;
    private int mCurrentOrientation = 0;
    private boolean mUsedSound = false;
    private Handler mHandler = new BatteryHandler();
    private BatteryController.BatteryStateChangeCallback mBatteryChangeCallback = new BatteryController.BatteryStateChangeCallback() { // from class: com.coloros.systemui.notification.power.ColorosPowerUI.1
        @Override // com.android.systemui.statusbar.policy.BatteryController.BatteryStateChangeCallback
        public void onPowerSaveChanged(boolean z) {
            if (!z || ColorosPowerUI.this.mNotificationManager == null) {
                return;
            }
            ColorosPowerUI.this.mNotificationManager.cancelAsUser(null, NotificationID.POWERUI_DIALOG_NOTIFY_ID, UserHandle.ALL);
        }
    };
    private BroadcastReceiver mVolumeReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.notification.power.ColorosPowerUI.2
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            Bundle bundle = new Bundle();
            bundle.putString(ColorosPowerUI.GAME_VOLUME_VOID, ColorosPowerUI.VOLUME_ALLOWED);
            ((NotificationListener) Dependency.get(NotificationListener.class)).mExtras.put(ColorosPowerUI.GAME_VOLUME_VOID, bundle);
            LogUtil.normal(LogUtil.TAG_COMMON, ColorosPowerUI.TAG, "action_volume = " + action + "topScreen " + ColorOSNavigationBarManager.getInstance().getTopIsFullscreen());
            if (ColorosPowerUI.ACTION_SET_SAFE_VOLUME.equals(action)) {
                if (!ColorOSNavigationBarManager.getInstance().getTopIsFullscreen()) {
                    ColorosPowerUI.this.createVolumeDialog();
                } else {
                    ColorosPowerUI.this.mNotificationManager.notify(null, NotificationID.POWERUI_NOTIFY_ID, new Notification.Builder(ColorosPowerUI.this.mContext, NotificationChannels.ALERTS).setExtras(bundle).setSmallIcon(R.drawable.coloros_battery_full_notification).setContentText(ColorosPowerUI.this.mContext.getString(R.string.high_volume_palys_too_long_full)).setVisibility(1).setCategory(NotificationCompat.CATEGORY_SYSTEM).setAutoCancel(true).build());
                }
            }
        }
    };
    private BroadcastReceiver mIntentReceiver = new AnonymousClass3();
    private int mEvent = 0;
    private int mPlugged = 0;
    private int mNotifyCode = 0;
    private boolean mBatteryFullShow = false;
    private boolean mBatteryConnectShow = false;
    private boolean mBatteryOverTmpShow = false;
    private boolean mBatteryLowTmpShow = false;
    private boolean mBatteryOverCVShow = false;
    private boolean mBatteryOverVoltShow = false;
    private boolean mBatteryTimeoutShow = false;
    private boolean mBatteryOverVol = false;
    private boolean mLastBatteryOverVol = false;
    private boolean mBatteryLowTemperature = false;
    private boolean mLastBatteryLowTemperature = false;
    private boolean mBatteryOverTemperature = false;
    private boolean mLastBatteryOverTemperature = false;
    private boolean mLastBatteryConnect = false;
    private boolean mBatteryConnect = false;
    private boolean mChargeOverVol = false;
    private boolean mLastChargeOverVol = false;
    private boolean mBatteryFull = false;
    private boolean mLastBatteryFull = false;
    private boolean mBatteryTimeout = false;
    private boolean mLastBatteryTimeout = false;

    public interface WarningsUI {
        void dismissHighTemperatureWarning();

        void dismissInvalidChargerWarning();

        void dismissLowBatteryWarning();

        void dump(PrintWriter printWriter);

        boolean isInvalidChargerWarningShowing();

        void showHighTemperatureWarning();

        void showInvalidChargerWarning();

        void showLowBatteryWarning(boolean z);

        void showThermalShutdownWarning();

        void update(int i, int i2, long j);

        void updateEstimate(Estimate estimate);

        void updateLowBatteryWarning();

        void updateThresholds(long j, long j2);

        void userSwitched();
    }

    @Override // com.android.systemui.SystemUI
    public void start() {
        this.mLowBatteryAlertCloseLevel = this.mContext.getResources().getInteger(R.integer.oppo_config_lowBatteryCloseWarningLevel);
        this.mLowBatteryReminderLevels[0] = this.mContext.getResources().getInteger(R.integer.oppo_config_lowBatteryWarningLevel);
        this.mLowBatteryReminderLevels[1] = this.mContext.getResources().getInteger(R.integer.oppo_config_secondlowBatteryWarningLevel);
        this.mLowBatteryReminderLevels[2] = this.mContext.getResources().getInteger(R.integer.oppo_config_thirdlowBatteryWarningLevel);
        this.mLowBatteryReminderLevels[3] = this.mContext.getResources().getInteger(R.integer.oppo_config_criticalBatteryWarningLevel);
        this.mIsLowBatteryFistBoot = true;
        this.mHandler.removeMessages(12);
        this.mHandler.sendEmptyMessageDelayed(12, FIRST_BOOT_LOW_BATTERY_RESET_DELAY);
        NotificationFeatureOption.loadFeatureOption(this.mContext);
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.intent.action.BATTERY_CHANGED");
        intentFilter.addAction("android.intent.action.ACTION_POWER_CONNECTED");
        intentFilter.addAction("android.intent.action.ACTION_POWER_DISCONNECTED");
        intentFilter.addAction(UsbService.ACTION_CONFIGURATION_CHANGED);
        intentFilter.addAction(SUPER_POWER_SAVE_FUNC);
        intentFilter.addAction("android.intent.action.ACTION_SHUTDOWN_IPO");
        intentFilter.addAction("android.intent.action.BOOT_COMPLETED");
        intentFilter.addAction("android.intent.action.ACTION_BOOT_IPO");
        intentFilter.addAction("android.intent.action.ADDITIONAL_BATTERY_CHANGED");
        intentFilter.addAction("android.intent.action.PHONE_STATE");
        intentFilter.addAction(FullScreenBannerHelper.ACTION_CANCEL_NOTIFICATION);
        intentFilter.addAction("android.intent.action.USER_UNLOCKED");
        intentFilter.addAction(LowBatteryWarningDelayHelper.ACTION_SUPER_POWER_READY_NOTIFY);
        intentFilter.addAction(LowBatteryWarningDelayHelper.ACTION_LOW_BATTERY_WARNING_HOLD);
        if (this.mNotificationManager == null) {
            this.mNotificationManager = (NotificationManager) this.mContext.getSystemService("notification");
        }
        this.mHideLowBDialog = !ActivityManagerNative.isSystemReady();
        LogUtil.normal(LogUtil.TAG, TAG, "start mHideLowBDialog :" + this.mHideLowBDialog);
        this.mContext.registerReceiver(this.mIntentReceiver, intentFilter, "oppo.permission.OPPO_COMPONENT_SAFE", this.mHandler);
        ((BatteryController) Dependency.get(BatteryController.class)).addCallback(this.mBatteryChangeCallback);
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).addCallback(this);
        IntentFilter intentFilter2 = new IntentFilter();
        intentFilter2.addAction(ACTION_SET_SAFE_VOLUME);
        this.mContext.registerReceiver(this.mVolumeReceiver, intentFilter2);
        this.mLowBatteryDialogDelayHelper = (LowBatteryWarningDelayHelper) NotificationCenterManager.getInstance().getHelper(LowBatteryWarningDelayHelper.class);
        boolean z = !"1".equals(SystemProperties.get("sys.boot_completed"));
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, " isSystemReboot = " + z);
        if (z) {
            this.mLowBatteryDialogDelayHelper.startRecord();
        }
        updateConfiguration();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int findBatteryLevelBucket(int i) {
        if (i >= this.mLowBatteryAlertCloseLevel) {
            return 1;
        }
        int[] iArr = this.mLowBatteryReminderLevels;
        if (i > iArr[0]) {
            return 0;
        }
        for (int length = iArr.length - 1; length >= 0; length--) {
            if (i <= this.mLowBatteryReminderLevels[length]) {
                return (-1) - length;
            }
        }
        throw new RuntimeException("not possible!");
    }

    /* JADX INFO: renamed from: com.coloros.systemui.notification.power.ColorosPowerUI$3, reason: invalid class name */
    class AnonymousClass3 extends BroadcastReceiver {
        AnonymousClass3() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) throws Throwable {
            int i;
            int i2;
            String action = intent.getAction();
            LogUtil.normal(LogUtil.TAG_COMMON, ColorosPowerUI.TAG, "action = " + action);
            if ("android.intent.action.BATTERY_CHANGED".equals(action)) {
                LogUtil.internal(LogUtil.TAG_COMMON, ColorosPowerUI.TAG, "Intent start() mHideLowBDialog= " + ColorosPowerUI.this.mHideLowBDialog);
                if (ColorosPowerUI.this.mHideLowBDialog) {
                    return;
                }
                int i3 = ColorosPowerUI.this.mBatteryLevel;
                ColorosPowerUI.this.mBatteryLevel = intent.getIntExtra("level", 100);
                LogUtil.internal(LogUtil.TAG_COMMON, ColorosPowerUI.TAG, "oldBatteryLevel = " + i3 + "mBatteryLevel = " + ColorosPowerUI.this.mBatteryLevel);
                int i4 = ColorosPowerUI.this.mBatteryStatus;
                ColorosPowerUI.this.mBatteryStatus = intent.getIntExtra("status", 1);
                int i5 = ColorosPowerUI.this.mPlugType;
                ColorosPowerUI.this.mPlugType = intent.getIntExtra("plugged", 0);
                int i6 = ColorosPowerUI.this.mInvalidCharger;
                ColorosPowerUI.this.mInvalidCharger = intent.getIntExtra("invalid_charger", 0);
                boolean z = ColorosPowerUI.this.mPlugType != 0;
                boolean z2 = i5 != 0;
                int iFindBatteryLevelBucket = ColorosPowerUI.this.findBatteryLevelBucket(i3);
                ColorosPowerUI colorosPowerUI = ColorosPowerUI.this;
                int iFindBatteryLevelBucket2 = colorosPowerUI.findBatteryLevelBucket(colorosPowerUI.mBatteryLevel);
                LogUtil.internal(LogUtil.TAG_COMMON, ColorosPowerUI.TAG, "buckets, " + ColorosPowerUI.this.mLowBatteryAlertCloseLevel + " .. " + ColorosPowerUI.this.mLowBatteryReminderLevels[0] + " .. " + ColorosPowerUI.this.mLowBatteryReminderLevels[1] + ", level          " + i3 + " --> " + ColorosPowerUI.this.mBatteryLevel + ", status         " + i4 + " --> " + ColorosPowerUI.this.mBatteryStatus + ", plugType       " + i5 + " --> " + ColorosPowerUI.this.mPlugType + ", invalidCharger " + i6 + " --> " + ColorosPowerUI.this.mInvalidCharger + ", bucket         " + iFindBatteryLevelBucket + " --> " + iFindBatteryLevelBucket2 + ", plugged        " + z2 + " --> " + z);
                boolean z3 = Settings.Global.getInt(ColorosPowerUI.this.mContext.getContentResolver(), ColorosPowerUI.IS_NEVER_MIND, 0) == 0;
                LogUtil.internal(LogUtil.TAG_COMMON, ColorosPowerUI.TAG, "non origin warning IS_NEVER_MIND = " + z3 + " isBatteryOriginal = " + ColorosPowerUI.this.isBatteryOriginal());
                if (!z2 && z && ColorosPowerUI.this.mNonOriginalDialog == null && z3 && !ColorosPowerUI.this.isBatteryOriginal().booleanValue()) {
                    ColorosPowerUI.this.showNonOriginalDialog();
                }
                if (i6 == 0 && ColorosPowerUI.this.mInvalidCharger != 0) {
                    LogUtil.normal(LogUtil.TAG_COMMON, ColorosPowerUI.TAG, "showing invalid charger warning");
                    ColorosPowerUI.this.showInvalidChargerDialog();
                    return;
                }
                if (i6 != 0 && ColorosPowerUI.this.mInvalidCharger == 0) {
                    LogUtil.internal(LogUtil.TAG_COMMON, ColorosPowerUI.TAG, "dismissInvalidChargerDialog***************");
                    ColorosPowerUI.this.dismissInvalidChargerDialog();
                } else if (ColorosPowerUI.this.mInvalidChargerDialog != null) {
                    return;
                }
                if (ColorosPowerUI.this.mBatteryLevel <= ColorosPowerUI.this.mLowBatteryReminderLevels[3]) {
                    i = ColorosPowerUI.this.mLowBatteryReminderLevels[3];
                } else if (ColorosPowerUI.this.mBatteryLevel <= ColorosPowerUI.this.mLowBatteryReminderLevels[2]) {
                    i = ColorosPowerUI.this.mLowBatteryReminderLevels[2];
                } else if (ColorosPowerUI.this.mBatteryLevel <= ColorosPowerUI.this.mLowBatteryReminderLevels[1]) {
                    i = ColorosPowerUI.this.mLowBatteryReminderLevels[1];
                } else {
                    i = ColorosPowerUI.this.mBatteryLevel <= ColorosPowerUI.this.mLowBatteryReminderLevels[0] ? ColorosPowerUI.this.mLowBatteryReminderLevels[0] : 0;
                }
                ColorosPowerUI.this.mWarningLevel = i;
                LogUtil.internal(LogUtil.TAG_COMMON, ColorosPowerUI.TAG, "warningLevel = " + i);
                if (NotificationFeatureOption.isBattWarningAllowed()) {
                    if (ColorosPowerUI.this.mLowBatteryDialog != null) {
                        i2 = 1;
                        ColorosPowerUI.this.mLowBatteryDialog.setTitle(ColorosPowerUI.this.mContext.getString(ColorosPowerUI.this.mBatteryLowTitleId, Integer.valueOf(ColorosPowerUI.this.mBatteryLevel)));
                    } else {
                        i2 = 1;
                    }
                    if (ColorosPowerUI.this.mBatteryStatus != i2 && i != 0 && !z && ((iFindBatteryLevelBucket2 < iFindBatteryLevelBucket && iFindBatteryLevelBucket2 < 0) || z2)) {
                        LogUtil.internal(LogUtil.TAG_COMMON, ColorosPowerUI.TAG, "Warning Level Down, or Charger plug out*************");
                        if (!ColorosPowerUI.this.isDeviceProvisioned()) {
                            ColorosPowerUI.this.bootRegHandle(i);
                        } else {
                            LogUtil.normal(LogUtil.TAG_COMMON, ColorosPowerUI.TAG, "DeviceProvisioned to showLowBatteryWarning*************");
                            ColorosPowerUI colorosPowerUI2 = ColorosPowerUI.this;
                            if (colorosPowerUI2.showLowBatteryWarning(i, z, colorosPowerUI2.mBatteryLevel)) {
                                ColorosPowerUI.this.playLowBatterySound();
                            }
                        }
                    } else if (iFindBatteryLevelBucket2 > iFindBatteryLevelBucket || (z && !z2)) {
                        LogUtil.internal(LogUtil.TAG_COMMON, ColorosPowerUI.TAG, "Warning Level Up, or Charger plug in*************");
                        ColorosPowerUI.this.dismissLowBatteryWarning();
                    }
                }
                ColorosPowerUI.this.updateBattery(intent);
                if (NotificationCenterManager.getInstance().getExt(PowerUIExt.class) != null) {
                    ((PowerUIExt) NotificationCenterManager.getInstance().getExt(PowerUIExt.class)).initOtg();
                    return;
                }
                return;
            }
            if (action.equals("android.intent.action.BATTERY_LOW")) {
                ColorosPowerUI.this.mInBatteryLow = true;
                return;
            }
            if (action.equals("android.intent.action.BATTERY_OKAY")) {
                ColorosPowerUI.this.mInBatteryLow = false;
                return;
            }
            if (action.equals("android.intent.action.ACTION_POWER_CONNECTED")) {
                ColorosPowerUI.this.mInBatteryLow = false;
                ColorosPowerUI.this.notifyCharging(context);
                ColorosPowerUI.this.creatNotificationManagerIfNeed();
                if (ColorosPowerUI.this.mNotificationManager != null) {
                    ColorosPowerUI.this.mNotificationManager.cancelAsUser(null, NotificationID.POWERUI_DIALOG_NOTIFY_ID, UserHandle.ALL);
                }
                ColorosPowerUI.this.powerConnectStateChange(0);
                return;
            }
            if (action.equals("android.intent.action.ACTION_POWER_DISCONNECTED")) {
                ColorosPowerUI.this.tearDown();
                ColorosPowerUI.this.powerConnectStateChange(1);
                return;
            }
            if (UsbService.ACTION_CONFIGURATION_CHANGED.equals(action)) {
                if (ColorosPowerUI.this.mLowBatteryDialog == null || !ColorosPowerUI.this.mLowBatteryDialog.isShowing()) {
                    return;
                }
                String string = ColorosPowerUI.this.mContext.getString(R.string.battery_low_percent_format, Integer.valueOf(ColorosPowerUI.this.mBatteryLevel));
                if (ColorosPowerUI.this.mBatteryLevelTextView != null) {
                    ColorosPowerUI.this.mBatteryLevelTextView.setText(string);
                    return;
                }
                return;
            }
            if (action.equals("android.intent.action.BOOT_COMPLETED") || "android.intent.action.ACTION_BOOT_IPO".equals(action)) {
                LogUtil.internal(LogUtil.TAG_COMMON, ColorosPowerUI.TAG, "Intetnt BOOT mHideLowBDialog = " + ColorosPowerUI.this.mHideLowBDialog);
                ColorosPowerUI.this.mHideLowBDialog = false;
                return;
            }
            if (action.equals("android.intent.action.ACTION_SHUTDOWN_IPO")) {
                LogUtil.internal(LogUtil.TAG_COMMON, ColorosPowerUI.TAG, "Intent android.intent.action.ACTION_SHUTDOWN_IPO mHideLowBDialog = " + ColorosPowerUI.this.mHideLowBDialog);
                ColorosPowerUI.this.mHideLowBDialog = true;
                ColorosPowerUI.this.mBatteryLevel = 100;
                return;
            }
            if (action.equals("android.intent.action.ADDITIONAL_BATTERY_CHANGED")) {
                ColorosPowerUI.this.mOppoPlugType = intent.getIntExtra(ColorosBatteryManager.EXTRA_CHARGE_PLUGGED, 0);
                LogUtil.internal(LogUtil.TAG_COMMON, ColorosPowerUI.TAG, "mOppoPlugType = " + ColorosPowerUI.this.mOppoPlugType + " mBatteryStatus = " + ColorosPowerUI.this.mBatteryStatus);
                if (ColorosPowerUI.this.mOppoPlugType == 0) {
                    ColorosPowerUI.this.mOldChargeVolStatus = 3;
                    ColorosPowerUI.this.mOldChargeTimeout = false;
                    ColorosPowerUI.this.mBatteryPlugged = false;
                } else {
                    ColorosPowerUI.this.mBatteryPlugged = true;
                }
                if (NotificationFeatureOption.isPlatformQcom() || !NotificationFeatureOption.isOppoDevice()) {
                    ColorosPowerUI.this.updateChargerVoltage(intent);
                    ColorosPowerUI.this.updateBatteryVoltage1(intent);
                    ColorosPowerUI colorosPowerUI3 = ColorosPowerUI.this;
                    colorosPowerUI3.mOldBatteryPlugged = colorosPowerUI3.mBatteryPlugged;
                    if (ColorosPowerUI.this.mOppoPlugType != 0) {
                        ColorosPowerUI.this.updateChargeTimeout(intent);
                        return;
                    }
                    return;
                }
                return;
            }
            if (action.equals("android.intent.action.PHONE_STATE")) {
                ThreadManager.getInstance().postInThread(new Runnable() { // from class: com.coloros.systemui.notification.power.-$$Lambda$ColorosPowerUI$3$1BwdU6HYjwm0prZu1hVJwpHM64U
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onReceive$1$ColorosPowerUI$3();
                    }
                });
                return;
            }
            if (FullScreenBannerHelper.ACTION_CANCEL_NOTIFICATION.equals(action)) {
                if (ColorosPowerUI.this.mNotificationManager != null) {
                    ColorosPowerUI.this.mNotificationManager.cancelAsUser(null, NotificationID.POWERUI_DIALOG_NOTIFY_ID, UserHandle.ALL);
                    return;
                }
                return;
            }
            if (ColorosPowerUI.SUPER_POWER_SAVE_FUNC.equals(action)) {
                ColorosPowerUI colorosPowerUI4 = ColorosPowerUI.this;
                colorosPowerUI4.setSuperPowerSaveSwitchState(colorosPowerUI4.mContext, true);
                return;
            }
            if ("android.intent.action.USER_UNLOCKED".equals(action)) {
                ColorosPowerUI.this.mLowBatteryDialogDelayHelper.startHoldDelay();
                return;
            }
            if (LowBatteryWarningDelayHelper.ACTION_LOW_BATTERY_WARNING_HOLD.equals(action)) {
                ColorosPowerUI.this.mLowBatteryDialogDelayHelper.setTimeOut(true);
                if (ColorosPowerUI.this.showHoldLowBatteryWarning()) {
                    ColorosPowerUI.this.playLowBatterySound();
                    return;
                }
                return;
            }
            if (LowBatteryWarningDelayHelper.ACTION_SUPER_POWER_READY_NOTIFY.equals(action)) {
                if (ColorosPowerUI.this.showHoldLowBatteryWarning()) {
                    ColorosPowerUI.this.playLowBatterySound();
                }
            } else {
                LogUtil.internal(LogUtil.TAG_COMMON, ColorosPowerUI.TAG, "unknown intent: " + intent);
            }
        }

        public /* synthetic */ void lambda$onReceive$1$ColorosPowerUI$3() {
            int callState;
            LogUtil.internal(LogUtil.TAG_COMMON, ColorosPowerUI.TAG, "ACTION_PHONE_STATE_CHANGED");
            TelecomManager telecomManager = (TelecomManager) ColorosPowerUI.this.mContext.getSystemService("telecom");
            if (telecomManager != null) {
                callState = telecomManager.getCallState();
                LogUtil.internal(LogUtil.TAG_COMMON, ColorosPowerUI.TAG, "ACTION_PHONE_STATE_CHANGED: state = " + callState);
            } else {
                callState = 0;
            }
            if (callState == 0) {
                return;
            }
            ThreadManager.getInstance().postInMainThread(new Runnable() { // from class: com.coloros.systemui.notification.power.-$$Lambda$ColorosPowerUI$3$BFs_BJw9ofC63tRlKI8tMaiEhRM
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$null$0$ColorosPowerUI$3();
                }
            });
        }

        public /* synthetic */ void lambda$null$0$ColorosPowerUI$3() {
            ColorosPowerUI.this.dismissLowBatteryWarning();
            ColorosPowerUI.this.dismissInvalidChargerDialog();
            ColorosPowerUI colorosPowerUI = ColorosPowerUI.this;
            colorosPowerUI.dismissChargeErrorWarring(colorosPowerUI.mChargeErrorDialogType);
        }
    }

    void dismissLowBatteryWarning() {
        if (this.mLowBatteryDialog != null) {
            LogUtil.internal(LogUtil.TAG_COMMON, TAG, "closing low battery warning: level=" + this.mBatteryLevel);
            this.mLowBatteryDialog.dismiss();
            this.mLowBatteryDialog = null;
        }
        NotificationManager notificationManager = this.mNotificationManager;
        if (notificationManager != null) {
            notificationManager.cancelAsUser(null, NotificationID.POWERUI_DIALOG_NOTIFY_ID, UserHandle.ALL);
        }
        if (this.mLowBatteryDialogDelayHelper.isWarningHold()) {
            this.mLowBatteryDialogDelayHelper.setNeedShowWarning(false);
        }
    }

    void playLowBatterySound() {
        LogUtil.internal(LogUtil.TAG_COMMON, TAG, "playing low battery sound. WOMP-WOMP!");
        if (NotificationFeatureOption.isLowBatteryNoSound() || NotificationFeatureOption.isCtsSupport()) {
            return;
        }
        if (NotificationFeatureOption.isCmccCustomizedVersion() && SystemClock.elapsedRealtime() < SYSTEM_BOOT_TIME) {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "system bootup. no playing low battery sound. time=" + SystemClock.elapsedRealtime());
            return;
        }
        LogUtil.internal(LogUtil.TAG_COMMON, TAG, "playLowBatterySound");
        Message messageObtain = Message.obtain();
        messageObtain.what = 10;
        this.mHandler.sendMessage(messageObtain);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void creatNotificationManagerIfNeed() {
        if (this.mNotificationManager == null) {
            this.mNotificationManager = (NotificationManager) this.mContext.getSystemService("notification");
        }
    }

    void dismissInvalidChargerDialog() {
        AlertDialog alertDialog = this.mInvalidChargerDialog;
        if (alertDialog != null) {
            alertDialog.dismiss();
        }
    }

    void showInvalidChargerDialog() {
        LogUtil.internal(LogUtil.TAG_COMMON, TAG, "showing invalid charger dialog");
        if (isAgingProperties()) {
            return;
        }
        dismissLowBatteryWarning();
        AlertDialog.Builder dialogType = new AlertDialog.Builder(this.mContext, R.style.Theme_ColorSupport_Dialog_Alert_UsbType).setDialogType(0);
        dialogType.setCancelable(false);
        dialogType.setTitle(R.string.invalid_charger);
        dialogType.setIconAttribute(android.R.attr.alertDialogIcon);
        dialogType.setPositiveButton(R.string.button_confirm, (DialogInterface.OnClickListener) null);
        AlertDialog alertDialogCreate = dialogType.create();
        alertDialogCreate.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.coloros.systemui.notification.power.ColorosPowerUI.4
            @Override // android.content.DialogInterface.OnDismissListener
            public void onDismiss(DialogInterface dialogInterface) {
                ColorosPowerUI colorosPowerUI = ColorosPowerUI.this;
                colorosPowerUI.mInvalidChargerDialog = null;
                colorosPowerUI.mBatteryLevelTextView = null;
            }
        });
        alertDialogCreate.getWindow().setType(2003);
        alertDialogCreate.getWindow().getAttributes().privateFlags |= 16;
        Window window = alertDialogCreate.getWindow();
        WindowManager.LayoutParams attributes = window.getAttributes();
        WindowManagerNative.LayoutParamsNative.setHomeAndMenuKeyState(attributes, WindowManagerNative.LayoutParamsNative.IGNORE_HOME_MENU_KEY);
        window.setAttributes(attributes);
        if (!NotificationFeatureOption.isChargingErrorNoAlert() && !NotificationFeatureOption.isCtsSupport()) {
            alertDialogCreate.show();
        }
        this.mInvalidChargerDialog = alertDialogCreate;
    }

    @Override // com.android.systemui.SystemUI
    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        if (strArr.length == 0 || strArr.length == 1) {
            printWriter.print("mLowBatteryAlertCloseLevel=");
            printWriter.println(this.mLowBatteryAlertCloseLevel);
            printWriter.print("mLowBatteryReminderLevels=");
            printWriter.println(Arrays.toString(this.mLowBatteryReminderLevels));
            printWriter.print("mInvalidChargerDialog=");
            AlertDialog alertDialog = this.mInvalidChargerDialog;
            String string = PictorialWallpaperInfo.NULL;
            printWriter.println(alertDialog == null ? PictorialWallpaperInfo.NULL : alertDialog.toString());
            printWriter.print("mLowBatteryDialog=");
            AlertDialog alertDialog2 = this.mLowBatteryDialog;
            if (alertDialog2 != null) {
                string = alertDialog2.toString();
            }
            printWriter.println(string);
            printWriter.print("mBatteryLevel=");
            printWriter.println(Integer.toString(this.mBatteryLevel));
            printWriter.print("mBatteryStatus=");
            printWriter.println(Integer.toString(this.mBatteryStatus));
            printWriter.print("mPlugType=");
            printWriter.println(Integer.toString(this.mPlugType));
            printWriter.print("mInvalidCharger=");
            printWriter.println(Integer.toString(this.mInvalidCharger));
            printWriter.print("bucket: ");
            printWriter.println(Integer.toString(findBatteryLevelBucket(this.mBatteryLevel)));
            return;
        }
        if (strArr[1].equals("ShowChargeErrorDialg") && strArr.length > 2) {
            int i = Integer.parseInt(strArr[2]);
            showChargeErrorDialog(i);
            printWriter.println("show charge error dialog type " + i);
            return;
        }
        if (strArr[1].equals("showInvalidChargerDialog")) {
            showInvalidChargerDialog();
            printWriter.println("show charge invalid dialog!");
        } else {
            printWriter.println("show charge error dialog argument error");
        }
    }

    private class BatteryHandler extends Handler {
        private BatteryHandler() {
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            switch (message.what) {
                case 10:
                    ColorosPowerUI.this.mMediaPlayerInUse = false;
                    Uri uri = Uri.parse("file:///system/media/audio/ui/LowBattery.ogg");
                    ColorosPowerUI colorosPowerUI = ColorosPowerUI.this;
                    colorosPowerUI.playPowerUISound(colorosPowerUI.mContext, uri);
                    break;
                case 11:
                    ColorosPowerUI.this.mIsLowBatteryFistBoot = false;
                    ColorosPowerUI.this.showLowBatteryDialog();
                    break;
                case 12:
                    ColorosPowerUI.this.mIsLowBatteryFistBoot = false;
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateChargerVoltage(Intent intent) {
        int intExtra = intent.getIntExtra(ColorosBatteryManager.EXTRA_CHARGER_VOL_STATUS, -1);
        StringBuilder sb = new StringBuilder();
        sb.append("updateChargerVoltage: mpluged = ");
        sb.append(this.mOppoPlugType != 0);
        sb.append(", charger voltage = ");
        sb.append(intExtra);
        LogUtil.internal(LogUtil.TAG_COMMON, TAG, sb.toString());
        if (intExtra == 2 || intExtra == 3) {
            if (this.mOldChargeVolStatus != intExtra && this.mShowChargerVoltageDialog) {
                this.mShowChargerVoltageDialog = false;
                dismissChargeErrorWarring(1);
            }
        } else if (intExtra == 4 && this.mOppoPlugType != 0 && this.mOldChargeVolStatus != intExtra) {
            PowerUIStatistics.getInstance().collectPowerUIErrorDialogTimes(this.mContext, 1);
            this.mShowChargerVoltageDialog = true;
            showChargeErrorDialog(1);
        }
        this.mOldChargeVolStatus = intExtra;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateBatteryVoltage1(Intent intent) {
        this.mBatteryVolStatus = intent.getIntExtra(ColorosBatteryManager.EXTRA_BATTERY_VOL_STATUS, 3);
        LogUtil.internal(LogUtil.TAG_COMMON, TAG, "updateBatteryVoltage:mBatteryVolStatus = " + this.mBatteryVolStatus + " mOldBatteryVolStatus = " + this.mOldBatteryVolStatus);
        int i = this.mBatteryVolStatus;
        if (i == 2 || i == 3) {
            if (this.mOldBatteryVolStatus != this.mBatteryVolStatus && this.mShowBatteryVoltageDialog) {
                this.mShowBatteryVoltageDialog = false;
                dismissChargeErrorWarring(2);
            }
        } else if (i == 4 && (this.mOldBatteryVolStatus != i || (this.mBatteryPlugged && !this.mOldBatteryPlugged))) {
            this.mShowBatteryVoltageDialog = true;
            PowerUIStatistics.getInstance().collectPowerUIErrorDialogTimes(this.mContext, 2);
        }
        this.mOldBatteryPlugged = this.mBatteryPlugged;
        this.mOldBatteryVolStatus = this.mBatteryVolStatus;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateChargeTimeout(Intent intent) {
        this.mChargeTimeout = intent.getBooleanExtra(ColorosBatteryManager.EXTRA_CHARGE_TIMEOUT, false);
        LogUtil.internal(LogUtil.TAG_COMMON, TAG, "updateChargeTimeout mChargeTimeout = " + this.mChargeTimeout + " mOldChargeTimeout = " + this.mOldChargeTimeout);
        boolean z = this.mChargeTimeout;
        if (z && this.mOldChargeTimeout != z) {
            this.mShowChargeTimeoutDialog = true;
            PowerUIStatistics.getInstance().collectPowerUIErrorDialogTimes(this.mContext, 6);
        } else if (this.mOldChargeTimeout != this.mChargeTimeout && this.mShowChargeTimeoutDialog) {
            this.mShowChargeTimeoutDialog = false;
            dismissChargeErrorWarring(6);
        }
        this.mOldChargeTimeout = this.mChargeTimeout;
    }

    private void showChargeErrorDialog(int i) {
        int i2;
        int i3;
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "showChargeErrorDialog type = " + i);
        if (isAgingProperties()) {
            return;
        }
        int i4 = R.string.battery_temp_anomaly;
        int i5 = R.string.oppo_charging_full_title;
        switch (i) {
            case 1:
                i2 = R.string.charge_voltage_high;
                i5 = R.string.battery_voltage_anomaly;
                break;
            case 2:
                i2 = R.string.battery_voltage_high;
                i5 = R.string.battery_voltage_anomaly;
                break;
            case 3:
                i3 = R.string.battery_temp_low_noty;
                i5 = i4;
                i2 = i3;
                break;
            case 4:
                i3 = R.string.battery_temp_high;
                i5 = i4;
                i2 = i3;
                break;
            case 5:
                i4 = R.string.battery_contact_anomaly;
                i3 = R.string.battery_contact_not_well;
                i5 = i4;
                i2 = i3;
                break;
            case 6:
                i4 = R.string.oppo_charging_anomaly_title;
                i3 = R.string.oppo_charging_anomaly_time_long;
                i5 = i4;
                i2 = i3;
                break;
            case 7:
                i2 = R.string.oppo_charging_full_content;
                break;
            case 8:
                i2 = R.string.oppo_charging_full_content_high;
                break;
            case 9:
                i2 = R.string.oppo_charging_full_content_low;
                break;
            case 10:
                i4 = R.string.non_orginal_charge_complete_title;
                i3 = R.string.non_orginal_charge_complete_issue;
                i5 = i4;
                i2 = i3;
                break;
            default:
                i2 = 0;
                i5 = 0;
                break;
        }
        if (i2 == 0) {
            return;
        }
        AlertDialog.Builder dialogType = new AlertDialog.Builder(this.mContext, R.style.Theme_ColorSupport_Dialog_Alert_UsbType).setDialogType(0);
        dialogType.setTitle(i2).setPositiveButton(R.string.button_confirm, new DialogInterface.OnClickListener() { // from class: com.coloros.systemui.notification.power.ColorosPowerUI.5
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i6) {
            }
        });
        AlertDialog alertDialogCreate = dialogType.create();
        alertDialogCreate.getWindow().setType(2003);
        alertDialogCreate.getWindow().getAttributes().privateFlags |= 16;
        if (NotificationFeatureOption.isChargingErrorNoAlert() || NotificationFeatureOption.isCtsSupport() || SystemProperties.getBoolean("sys.batterylow.hidetips", false)) {
            return;
        }
        if (i == 7) {
            createNotification(i, i5, i2);
            this.mChargeErrorDialogType = i;
            return;
        }
        if (i == 3) {
            createNotification(i, i5, i2);
            this.mChargeErrorDialogType = i;
            return;
        }
        if (i == 1) {
            createNotification(i, i5, i2);
            this.mChargeErrorDialogType = i;
            return;
        }
        if (i == 5) {
            createNotification(i, i5, i2);
            this.mChargeErrorDialogType = i;
            return;
        }
        dismissChargeErrorWarring(-1);
        this.mChargeErrorDialog = alertDialogCreate;
        PowerManager.WakeLock wakeLockNewWakeLock = ((PowerManager) this.mContext.getSystemService("power")).newWakeLock(805306394, "ColorosPowerUI : dialog");
        wakeLockNewWakeLock.setReferenceCounted(false);
        wakeLockNewWakeLock.acquire();
        this.mChargeErrorDialog.setCancelable(false);
        Window window = this.mChargeErrorDialog.getWindow();
        WindowManager.LayoutParams attributes = window.getAttributes();
        WindowManagerNative.LayoutParamsNative.setHomeAndMenuKeyState(attributes, WindowManagerNative.LayoutParamsNative.IGNORE_HOME_MENU_KEY);
        window.setAttributes(attributes);
        this.mChargeErrorDialog.show();
        wakeLockNewWakeLock.release();
        this.mChargeErrorDialogType = i;
    }

    public void createNotification(int i, int i2, int i3) {
        if (this.mNotificationManager == null) {
            this.mNotificationManager = (NotificationManager) this.mContext.getSystemService("notification");
        }
        if (isAgingProperties()) {
            return;
        }
        this.mNotificationManager.notifyAsUser(null, NotificationID.POWERUI_NOTIFY_ID, new Notification.Builder(this.mContext, NotificationChannels.GENERAL).setSmallIcon(R.drawable.coloros_battery_full_notification).setContentTitle(this.mContext.getString(i2)).setContentText(this.mContext.getString(i3)).setShowWhen(true).setVisibility(1).setCategory(NotificationCompat.CATEGORY_SYSTEM).setAutoCancel(true).build(), UserHandle.ALL);
    }

    public void createNotification(String str, String str2, PendingIntent pendingIntent, Notification.Action[] actionArr) {
        if (this.mNotificationManager == null) {
            this.mNotificationManager = (NotificationManager) this.mContext.getSystemService("notification");
        }
        if (isAgingProperties()) {
            return;
        }
        Bundle bundle = new Bundle();
        bundle.putBoolean(KeyguardViewMediator.OPTION_FORCE_SHOW, true);
        Notification.Builder contentText = new Notification.Builder(this.mContext, NotificationChannels.ALERTS).setSmallIcon(R.drawable.coloros_battery_full_notification).setContentIntent(pendingIntent).setContentTitle(str).setContentText(str2);
        Notification.Builder builderAddExtras = contentText.setShowWhen(false).setAutoCancel(true).addExtras(bundle);
        if (actionArr != null) {
            for (Notification.Action action : actionArr) {
                builderAddExtras.addAction(action);
            }
        } else {
            builderAddExtras.addAction(new Notification.Action.Builder((Icon) null, this.mContext.getString(R.string.button_confirm), PendingIntent.getBroadcast(this.mContext, 0, new Intent(FullScreenBannerHelper.ACTION_CANCEL_NOTIFICATION), 268435456)).build());
        }
        this.mNotificationManager.cancelAsUser(null, NotificationID.POWERUI_DIALOG_NOTIFY_ID, UserHandle.ALL);
        this.mNotificationManager.notifyAsUser(null, NotificationID.POWERUI_DIALOG_NOTIFY_ID, builderAddExtras.build(), UserHandle.ALL);
    }

    public void dismissChargeErrorWarring(int i) {
        int i2;
        if (this.mChargeErrorDialog != null && ((i2 = this.mChargeErrorDialogType) == i || -1 == i || i2 == -1)) {
            LogUtil.internal(LogUtil.TAG_COMMON, TAG, "dismissChargeErrorWarring type:" + i + " mChargeErrorDialogType:" + this.mChargeErrorDialogType);
            this.mChargeErrorDialog.dismiss();
            this.mChargeErrorDialog = null;
        }
        try {
            this.mNotificationManager.cancelAsUser(null, NotificationID.POWERUI_NOTIFY_ID, UserHandle.ALL);
        } catch (Exception unused) {
        }
        this.mChargeErrorDialogType = -1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean showLowBatteryWarning(int i, boolean z, int i2) {
        String str;
        LogUtil.internal(LogUtil.TAG_COMMON, TAG, "showLowBatteryWarning*************");
        dismissLowBatteryWarning();
        this.mLowBatteryDialog = createBatteryLowDialog(i, z, i2);
        boolean z2 = false;
        if (isAgingProperties()) {
            return false;
        }
        if (this.mLowBatteryDialog == null || NotificationFeatureOption.isChargingErrorNoAlert() || NotificationFeatureOption.isCtsSupport()) {
            this.mLowBatteryDialog = null;
        } else {
            Window window = this.mLowBatteryDialog.getWindow();
            WindowManager.LayoutParams attributes = window.getAttributes();
            WindowManagerNative.LayoutParamsNative.setHomeAndMenuKeyState(attributes, WindowManagerNative.LayoutParamsNative.IGNORE_HOME_MENU_KEY);
            window.setAttributes(attributes);
            this.mFullScreenBannerHelper = (FullScreenBannerHelper) NotificationCenterManager.getInstance().getHelper(FullScreenBannerHelper.class);
            if (this.mLowBatteryDialogDelayHelper.isWarningHold() && this.mLowBatteryDialogDelayHelper.isBeforeUnlock()) {
                this.mLowBatteryDialogDelayHelper.setNeedShowWarning(true);
                this.mLowBatteryDialogDelayHelper.setWarningBeforeUnlock(true);
                return true;
            }
            if (this.mLowBatteryDialogDelayHelper.isWarningHold()) {
                this.mLowBatteryDialogDelayHelper.setNeedShowWarning(true);
                this.mLowBatteryDialogDelayHelper.setWarningBeforeUnlock(false);
                return false;
            }
            if (AppInfoUtil.getTopIsFullscreen() && (str = this.mDlgNotificationTitle) != null) {
                createNotification(str, this.mDlgNotificationContent, this.mDlgNotificationContentIntnet, this.mDlgActions);
            } else {
                if (this.mIsLowBatteryFistBoot) {
                    this.mHandler.removeMessages(11);
                    this.mHandler.sendEmptyMessageDelayed(11, FIRST_BOOT_LOW_BATTERY_WARN_SHOW_DELAY);
                } else {
                    showLowBatteryDialog();
                }
                z2 = true;
            }
            LogUtil.internal(LogUtil.TAG_COMMON, TAG, "showLowBatteryWarning:  show");
        }
        return z2;
    }

    public boolean showHoldLowBatteryWarning() {
        String str;
        String str2;
        PendingIntent pendingIntent;
        if (!this.mLowBatteryDialogDelayHelper.isNeedShowWarning() || this.mLowBatteryDialogDelayHelper.hasHoldWarningShow() || this.mLowBatteryDialog == null) {
            this.mLowBatteryDialogDelayHelper.endHold();
            return false;
        }
        if (this.mLowBatteryDialogDelayHelper.isTimeOut()) {
            this.mLowBatteryDialog = createPlugChargerDialog(this.mBatteryLevel);
            Window window = this.mLowBatteryDialog.getWindow();
            WindowManager.LayoutParams attributes = window.getAttributes();
            WindowManagerNative.LayoutParamsNative.setHomeAndMenuKeyState(attributes, WindowManagerNative.LayoutParamsNative.IGNORE_HOME_MENU_KEY);
            window.setAttributes(attributes);
        }
        if (AppInfoUtil.getTopIsFullscreen() && (str = this.mDlgNotificationTitle) != null && (str2 = this.mDlgNotificationContent) != null && (pendingIntent = this.mDlgNotificationContentIntnet) != null) {
            createNotification(str, str2, pendingIntent, this.mDlgActions);
        } else {
            showLowBatteryDialog();
        }
        this.mLowBatteryDialogDelayHelper.endHold();
        return !this.mLowBatteryDialogDelayHelper.isWarningBeforeUnlock();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showLowBatteryDialog() {
        AlertDialog alertDialog = this.mLowBatteryDialog;
        if (alertDialog == null) {
            return;
        }
        alertDialog.show();
        isSavePowerOn();
        TextView textView = (TextView) this.mLowBatteryDialog.findViewById(android.R.id.message);
        if (textView != null) {
            textView.setGravity(17);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateBattery(Intent intent) {
        this.mEvent = updateNotifyCode(NEW_FILE_BATTERY_NOTIFY_CODE);
        this.mPlugged = intent.getIntExtra("plugged", 0);
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "updateBattery : event code is " + this.mEvent);
        updateBatteryConnected();
        updateBatteryLowTemp();
        updateBatteryOverTemp();
        updateBatteryTimeout();
        updateBatteryFull();
        updateBatteryVoltage();
        updateChargeOverVol();
        if (this.mPlugged == 0) {
            this.mBatteryTimeoutShow = false;
            this.mBatteryOverVoltShow = false;
            this.mBatteryConnectShow = false;
            this.mBatteryOverCVShow = false;
            this.mBatteryConnectShow = false;
            this.mBatteryOverTmpShow = false;
        }
    }

    public int updateNotifyCode(String str) {
        this.mStringNotifyCode = getNotifyCode(str);
        return convertNotifyCode(this.mStringNotifyCode);
    }

    public int convertNotifyCode(String str) {
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "notify code is " + str);
        if (str != null && !"".equals(str)) {
            try {
                this.mNotifyCode = Integer.parseInt(str);
                return this.mNotifyCode;
            } catch (NumberFormatException unused) {
                LogUtil.normal(LogUtil.TAG_COMMON, TAG, "can't parse " + str + "to integer!");
            }
        }
        return 0;
    }

    public String getNotifyCode(String str) throws Throwable {
        FileReader fileReader;
        BufferedReader bufferedReader;
        try {
            File file = new File(str);
            if (file.exists()) {
                fileReader = new FileReader(file);
                try {
                    bufferedReader = new BufferedReader(fileReader);
                    try {
                        StringBuffer stringBuffer = new StringBuffer();
                        while (true) {
                            String line = bufferedReader.readLine();
                            if (line == null) {
                                break;
                            }
                            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "line content: " + line);
                            stringBuffer.append(line);
                        }
                        if (stringBuffer.length() > 0) {
                            this.mStringNotifyCode = stringBuffer.toString();
                            String str2 = this.mStringNotifyCode;
                            try {
                                fileReader.close();
                            } catch (IOException unused) {
                            }
                            try {
                                bufferedReader.close();
                            } catch (IOException unused2) {
                            }
                            return str2;
                        }
                    } catch (IOException unused3) {
                        if (fileReader != null) {
                            try {
                                fileReader.close();
                            } catch (IOException unused4) {
                            }
                        }
                        if (bufferedReader != null) {
                            try {
                                bufferedReader.close();
                            } catch (IOException unused5) {
                            }
                        }
                        return null;
                    } catch (Throwable th) {
                        th = th;
                        if (fileReader != null) {
                            try {
                                fileReader.close();
                            } catch (IOException unused6) {
                            }
                        }
                        if (bufferedReader == null) {
                            throw th;
                        }
                        try {
                            bufferedReader.close();
                            throw th;
                        } catch (IOException unused7) {
                            throw th;
                        }
                    }
                } catch (IOException unused8) {
                    bufferedReader = null;
                } catch (Throwable th2) {
                    th = th2;
                    bufferedReader = null;
                }
            } else {
                fileReader = null;
                bufferedReader = null;
            }
            if (fileReader != null) {
                try {
                    fileReader.close();
                } catch (IOException unused9) {
                }
            }
            if (bufferedReader != null) {
                try {
                    bufferedReader.close();
                } catch (IOException unused10) {
                }
            }
            return null;
        } catch (IOException unused11) {
            fileReader = null;
            bufferedReader = null;
        } catch (Throwable th3) {
            th = th3;
            fileReader = null;
            bufferedReader = null;
        }
    }

    private void updateBatteryVoltage() {
        boolean z;
        this.mBatteryOverVol = 64 == (this.mEvent & 64);
        LogUtil.internal(LogUtil.TAG_COMMON, TAG, ", mBatteryOverVol = " + this.mBatteryOverVol);
        if (!this.mBatteryOverVoltShow && (z = this.mBatteryOverVol) && z != this.mLastBatteryOverVol) {
            PowerUIStatistics.getInstance().collectPowerUIErrorDialogTimes(this.mContext, 2);
        }
        if (this.mBatteryOverVoltShow && !this.mBatteryOverVol) {
            dismissChargeErrorWarring(2);
            this.mBatteryOverVoltShow = false;
        }
        this.mLastBatteryOverVol = this.mBatteryOverVol;
    }

    private void updateBatteryLowTemp() {
        boolean z;
        this.mBatteryLowTemperature = 16 == (this.mEvent & 16);
        LogUtil.internal(LogUtil.TAG_COMMON, TAG, "mBatteryLowTemperature = " + this.mBatteryLowTemperature);
        if (!this.mBatteryLowTmpShow && (z = this.mBatteryLowTemperature) && z != this.mLastBatteryLowTemperature) {
            PowerUIStatistics.getInstance().collectPowerUIErrorDialogTimes(this.mContext, 3);
            showChargeErrorDialog(3);
            this.mBatteryLowTmpShow = true;
        }
        if (this.mBatteryLowTmpShow && !this.mBatteryLowTemperature) {
            dismissChargeErrorWarring(3);
            this.mBatteryLowTmpShow = false;
        }
        this.mLastBatteryLowTemperature = this.mBatteryLowTemperature;
    }

    private void updateBatteryOverTemp() {
        boolean z;
        this.mBatteryOverTemperature = 8 == (this.mEvent & 8);
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "mBatteryOverTemperature = " + this.mBatteryOverTemperature);
        if (!this.mBatteryOverTmpShow && (z = this.mBatteryOverTemperature) && z != this.mLastBatteryOverTemperature) {
            PowerUIStatistics.getInstance().collectPowerUIErrorDialogTimes(this.mContext, 4);
            this.mBatteryOverTmpShow = true;
        }
        if (this.mBatteryOverTmpShow && !this.mBatteryOverTemperature) {
            dismissChargeErrorWarring(4);
            this.mBatteryOverTmpShow = false;
        }
        this.mLastBatteryOverTemperature = this.mBatteryOverTemperature;
    }

    private void updateBatteryConnected() {
        this.mBatteryConnect = 32 == (this.mEvent & 32);
        boolean z = this.mBatteryConnect;
        if (z && !this.mBatteryConnectShow && z != this.mLastBatteryConnect) {
            if (!isATOVersion()) {
                PowerUIStatistics.getInstance().collectPowerUIErrorDialogTimes(this.mContext, 5);
                showChargeErrorDialog(5);
            }
            this.mBatteryConnectShow = true;
        }
        if (this.mBatteryConnectShow && !this.mBatteryConnect) {
            dismissChargeErrorWarring(5);
            this.mBatteryConnectShow = false;
        }
        this.mLastBatteryConnect = this.mBatteryConnect;
    }

    private void updateChargeOverVol() {
        boolean z;
        this.mChargeOverVol = 2 == (this.mEvent & 2);
        LogUtil.internal(LogUtil.TAG_COMMON, TAG, "mChargeOverVol = " + this.mChargeOverVol);
        if (!this.mBatteryOverCVShow && (z = this.mChargeOverVol) && z != this.mLastChargeOverVol) {
            PowerUIStatistics.getInstance().collectPowerUIErrorDialogTimes(this.mContext, 1);
            showChargeErrorDialog(1);
            this.mBatteryOverCVShow = true;
        }
        if (this.mBatteryOverCVShow && !this.mChargeOverVol) {
            dismissChargeErrorWarring(1);
            this.mBatteryOverCVShow = false;
        }
        this.mLastChargeOverVol = this.mChargeOverVol;
    }

    private void updateBatteryFull() {
        boolean z;
        this.mBatteryFull = (this.mEvent & 19584) != 0;
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "mBatteryFull = " + this.mBatteryFull + ", mBatteryFullShow = " + this.mBatteryFullShow + ", mLastBatteryFull = " + this.mLastBatteryFull + ", mEvent = " + this.mEvent);
        if (!this.mBatteryFullShow && (z = this.mBatteryFull) && z != this.mLastBatteryFull) {
            int i = this.mEvent;
            if (2048 == (i & 2048)) {
                PowerUIStatistics.getInstance().collectPowerUIErrorDialogTimes(this.mContext, 9);
            } else if (1024 == (i & 1024)) {
                PowerUIStatistics.getInstance().collectPowerUIErrorDialogTimes(this.mContext, 8);
            } else if (16384 == (i & 16384)) {
                if (isBatteryOriginal().booleanValue()) {
                    showChargeErrorDialog(10);
                }
            } else if (this.mBatteryStatus == 5) {
                showChargeErrorDialog(7);
                PowerUIStatistics.getInstance().collectPowerUIErrorDialogTimes(this.mContext, 7);
            }
            this.mBatteryFullShow = true;
        }
        if (this.mBatteryFullShow && !this.mBatteryFull) {
            dismissChargeErrorWarring(7);
            dismissChargeErrorWarring(8);
            dismissChargeErrorWarring(9);
            this.mBatteryFullShow = false;
        }
        this.mLastBatteryFull = this.mBatteryFull;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void createVolumeDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this.mContext, R.style.Theme_ColorSupport_Dialog_Alert_UsbType);
        builder.setTitle(R.string.headset_volume_reduced);
        builder.setMessage(R.string.high_volume_plays_too_long);
        builder.setPositiveButton(R.string.make_sure_the_volume, new DialogInterface.OnClickListener() { // from class: com.coloros.systemui.notification.power.ColorosPowerUI.6
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                ColorosPowerUI.this.dismissVolumeDialog();
            }
        });
        builder.setNegativeButton(R.string.restore_the_volume, new DialogInterface.OnClickListener() { // from class: com.coloros.systemui.notification.power.ColorosPowerUI.7
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                try {
                    AudioManager audioManager = new AudioManager();
                    audioManager.getClass().getMethod("setParameters", String.class).invoke(audioManager, "restoreVolumeBeforeSafeMediaVolume");
                } catch (IllegalAccessException | NoSuchMethodException | InvocationTargetException unused) {
                }
                ColorosPowerUI.this.dismissVolumeDialog();
            }
        });
        AlertDialog alertDialogCreate = builder.create();
        alertDialogCreate.getWindow().setType(2003);
        alertDialogCreate.setCancelable(false);
        alertDialogCreate.show();
        this.mOverVolumDialog = alertDialogCreate;
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "createVolumeDialog ");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void dismissVolumeDialog() {
        AlertDialog alertDialog = this.mOverVolumDialog;
        if (alertDialog != null) {
            alertDialog.dismiss();
        }
    }

    private void updateBatteryTimeout() {
        boolean z;
        this.mBatteryTimeout = 512 == (this.mEvent & 512);
        LogUtil.internal(LogUtil.TAG_COMMON, TAG, "mBatteryTimeout = " + this.mBatteryTimeout);
        if (!this.mBatteryTimeoutShow && (z = this.mBatteryTimeout) && z != this.mLastBatteryTimeout) {
            PowerUIStatistics.getInstance().collectPowerUIErrorDialogTimes(this.mContext, 6);
            this.mBatteryTimeoutShow = true;
        }
        if (this.mBatteryTimeoutShow && !this.mBatteryTimeout) {
            dismissChargeErrorWarring(6);
            this.mBatteryTimeoutShow = false;
        }
        this.mLastBatteryTimeout = this.mBatteryTimeout;
    }

    private AlertDialog createBatteryLowDialog(int i, boolean z, int i2) {
        if (i == 2) {
            if (!z) {
                return createCritcalLowDialog(i2);
            }
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "createBatteryLowDialog: warnningLevel is 2, and plug is in. do nothing.");
            return null;
        }
        if (ActivityManager.getCurrentUser() == 0 && ((i == 10 || i == 5) && NotificationUtil.isSuperPowerModeAllowed(this.mContext))) {
            if (!SuperPowerSaveSettingsObserver.getInstance().isSuperPowerSaveState()) {
                return createSuperSavePowerDialog(i2, this.mContext);
            }
            if (!z) {
                return createPlugChargerDialog(i2);
            }
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "createBatteryLowDialog: save power is on, and plug is in. do nothing.");
            return null;
        }
        if (i == 20 || i == 10) {
            if (!NotificationFeatureOption.isDisablePowerSave()) {
                if (!isSavePowerOn()) {
                    return createSavePowerDialog(i2);
                }
                if (!z) {
                    return createPlugChargerDialog(i2);
                }
                LogUtil.normal(LogUtil.TAG_COMMON, TAG, "createBatteryLowDialog: save power is on, and plug is in. do nothing.");
                return null;
            }
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "createBatteryLowDialog: FEATURE_DISABLE_POWER_SAVE is true.");
            if (!z) {
                return createPlugChargerDialog(i2);
            }
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "createBatteryLowDialog: save power is on, and plug is in. do nothing.");
            return null;
        }
        LogUtil.normal(LogUtil.TAG, TAG, "createBatteryLowDialog: warnningLevel(" + i + ") is ivalid");
        return null;
    }

    private AlertDialog createSavePowerDialog(int i) {
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "createSavePowerDialog: percent= " + i);
        this.mBatteryLowTitleId = R.string.low_battery_warnning_power_save_title;
        AlertDialog.Builder dialogType = new AlertDialog.Builder(this.mContext, R.style.Theme_ColorSupport_Dialog_Alert_UsbType).setDialogType(0);
        dialogType.setTitle((CharSequence) this.mContext.getString(R.string.low_battery_warnning_power_save_title, Integer.valueOf(i)));
        View viewInflate = LayoutInflater.from(this.mContext).inflate(R.layout.color_power_saving_dialog, (ViewGroup) null);
        TextView textView = (TextView) viewInflate.findViewById(R.id.oppo_suggest_content);
        textView.setMovementMethod(ScrollingMovementMethod.getInstance());
        TextView textView2 = (TextView) viewInflate.findViewById(R.id.tv_save_power_summary);
        String[] stringArray = this.mContext.getResources().getStringArray(R.array.power_saving_mode_warning_items);
        StringBuilder sb = new StringBuilder();
        ArrayList arrayList = new ArrayList();
        boolean z = getPowerSaveBacklightSwitchState(this.mContext) == 1;
        boolean z2 = getPowerSaveScreenoffTimeSwitchState(this.mContext) == 1;
        boolean z3 = getPowerSaveSyncSwitchState(this.mContext) == 1;
        if (hasResolutionSupport(this.mContext)) {
            getPowerSaveResolutionSwitchState(this.mContext);
        }
        boolean z4 = hasDynamicFPSSupport(this.mContext) && getPowerSaveRefreshSwitchState(this.mContext) == 1;
        getPowerSaveDarkModeSwitchState(this.mContext);
        if (z) {
            arrayList.add(0);
        }
        if (z2) {
            arrayList.add(1);
        }
        if (z3) {
            arrayList.add(2);
        }
        if (z4) {
            arrayList.add(4);
        }
        for (int i2 = 0; i2 < arrayList.size(); i2++) {
            sb.append(stringArray[((Integer) arrayList.get(i2)).intValue()] + "\n");
        }
        if (arrayList.size() > 0) {
            sb.append("\n");
            textView2.setText(R.string.power_saving_mode_warning_summary_new);
        } else {
            textView2.setText(R.string.power_saving_mode_warning_summary_no_item);
        }
        sb.append(this.mContext.getResources().getString(R.string.power_saving_mode_warnning_notice_more_setting));
        textView.setText(sb.toString());
        dialogType.setView(viewInflate);
        final Intent intent = new Intent(ACTION_POWER_SAVE_MODE_CHANGED);
        intent.putExtra(SUPER_POWER_DIALOG_STATE, 1);
        intent.putExtra(SUPER_POWER_DIALOG_SOURCE, SUPER_POWER_DIALOG_SET);
        intent.setPackage(SUPER_POWER_DIALOG_PKG);
        dialogType.setPositiveButton(R.string.startup_low_power_mode_new, new DialogInterface.OnClickListener() { // from class: com.coloros.systemui.notification.power.ColorosPowerUI.8
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i3) {
                if (ColorosPowerUI.this.isSavePowerOn()) {
                    return;
                }
                ColorosPowerUI.this.mContext.sendBroadcast(intent);
                LogUtil.normal(LogUtil.TAG_COMMON, ColorosPowerUI.TAG, "createSavePowerDialog: sendBroadcast ACTION_POWER_SAVE_MODE_CHANGED");
            }
        });
        dialogType.setNegativeButton(R.string.button_cancel, new DialogInterface.OnClickListener() { // from class: com.coloros.systemui.notification.power.ColorosPowerUI.9
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i3) {
                LogUtil.normal(LogUtil.TAG_COMMON, ColorosPowerUI.TAG, "onClick button_cancel");
            }
        });
        AlertDialog alertDialogCreate = dialogType.create();
        alertDialogCreate.getWindow().setType(2003);
        alertDialogCreate.getWindow().getAttributes().privateFlags |= 16;
        alertDialogCreate.setCancelable(false);
        Intent intent2 = new Intent(ACTION_TO_POWER_USAGE);
        intent2.addFlags(335544320);
        intent2.putExtra(SUPER_POWER_DIALOG_SOURCE, SUPER_POWER_DIALOG_SET);
        this.mDlgNotificationTitle = this.mContext.getString(R.string.low_battery_warnning_power_save_notification_title);
        this.mDlgNotificationContent = this.mContext.getString(R.string.low_battery_warnning_power_save_notification_content);
        this.mDlgNotificationContentIntnet = PendingIntent.getActivity(this.mContext, 0, intent2, 268435456);
        this.mDlgActions = new Notification.Action[]{new Notification.Action.Builder((Icon) null, this.mContext.getString(R.string.startup_low_power_mode), PendingIntent.getBroadcast(this.mContext, 0, intent, 268435456)).build()};
        return alertDialogCreate;
    }

    private AlertDialog createPlugChargerDialog(int i) {
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "createPlugChargerDialog: percent= " + i);
        this.mBatteryLowTitleId = R.string.low_battery_warnning_charger_plug;
        AlertDialog.Builder dialogType = new AlertDialog.Builder(this.mContext, R.style.Theme_ColorSupport_Dialog_Alert_UsbType).setDialogType(0);
        dialogType.setTitle((CharSequence) this.mContext.getString(R.string.low_battery_warnning_charger_plug, Integer.valueOf(i)));
        dialogType.setPositiveButton(R.string.button_confirm, (DialogInterface.OnClickListener) null);
        final Intent intent = new Intent(ACTION_TO_POWER_USAGE);
        intent.addFlags(335544320);
        intent.putExtra(SUPER_POWER_DIALOG_SOURCE, SUPER_POWER_DIALOG_SET);
        dialogType.setNegativeButton(R.string.button_view_detail, new DialogInterface.OnClickListener() { // from class: com.coloros.systemui.notification.power.ColorosPowerUI.10
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i2) {
                try {
                    ColorosPowerUI.this.mContext.startActivityAsUser(intent, UserHandle.CURRENT);
                } catch (Exception e) {
                    LogUtil.normal(LogUtil.TAG_COMMON, ColorosPowerUI.TAG, "createPlugChargerDialog: Exception " + e);
                }
                LogUtil.normal(LogUtil.TAG_COMMON, ColorosPowerUI.TAG, "createPlugChargerDialog: startActivity power consumption");
            }
        });
        AlertDialog alertDialogCreate = dialogType.create();
        alertDialogCreate.getWindow().setType(2003);
        alertDialogCreate.getWindow().getAttributes().privateFlags |= 16;
        alertDialogCreate.setCancelable(false);
        this.mDlgNotificationTitle = this.mContext.getString(R.string.low_battery_warnning_power_save_notification_title);
        this.mDlgNotificationContent = this.mContext.getString(R.string.low_battery_warnning_power_charge_notification_content);
        this.mDlgNotificationContentIntnet = PendingIntent.getActivity(this.mContext, 0, intent, 268435456);
        this.mDlgActions = null;
        return alertDialogCreate;
    }

    private AlertDialog createCritcalLowDialog(int i) {
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "createCritcalLowDialog");
        this.mBatteryLowTitleId = R.string.critical_battery_warnning_charger_plug;
        AlertDialog.Builder dialogType = new AlertDialog.Builder(this.mContext, R.style.Theme_ColorSupport_Dialog_Alert_UsbType).setDialogType(0);
        dialogType.setTitle((CharSequence) this.mContext.getString(R.string.critical_battery_warnning_charger_plug, Integer.valueOf(i)));
        dialogType.setPositiveButton(R.string.button_confirm, (DialogInterface.OnClickListener) null);
        AlertDialog alertDialogCreate = dialogType.create();
        alertDialogCreate.getWindow().setType(2003);
        alertDialogCreate.getWindow().getAttributes().privateFlags |= 16;
        alertDialogCreate.setCancelable(false);
        this.mDlgNotificationTitle = null;
        this.mDlgNotificationContent = null;
        this.mDlgNotificationContentIntnet = null;
        this.mDlgActions = null;
        return alertDialogCreate;
    }

    private AlertDialog createSuperSavePowerDialog(int i, final Context context) {
        this.mBatteryLowTitleId = R.string.low_battery_warnning_super_power_save;
        AlertDialog.Builder dialogType = new AlertDialog.Builder(context, R.style.Theme_ColorSupport_Dialog_Alert_UsbType).setDialogType(0);
        dialogType.setTitle((CharSequence) context.getString(R.string.low_battery_warnning_super_power_save, Integer.valueOf(i)));
        dialogType.setView(LayoutInflater.from(context).inflate(R.layout.color_super_power_saving_dialog, (ViewGroup) null));
        dialogType.setPositiveButton(R.string.startup_low_power_mode, new DialogInterface.OnClickListener() { // from class: com.coloros.systemui.notification.power.-$$Lambda$ColorosPowerUI$UK-0N1bzXYL95tFJaejWWcH-7Hs
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i2) {
                this.f$0.lambda$createSuperSavePowerDialog$0$ColorosPowerUI(context, dialogInterface, i2);
            }
        });
        dialogType.setNegativeButton(R.string.button_cancel, new DialogInterface.OnClickListener() { // from class: com.coloros.systemui.notification.power.-$$Lambda$ColorosPowerUI$vRCykscBfDjA5L5xXxMkH6EEHFI
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i2) {
                ColorosPowerUI.lambda$createSuperSavePowerDialog$1(context, dialogInterface, i2);
            }
        });
        AlertDialog alertDialogCreate = dialogType.create();
        alertDialogCreate.getWindow().setType(2003);
        alertDialogCreate.getWindow().getAttributes().privateFlags |= 16;
        alertDialogCreate.setCancelable(false);
        Intent intent = new Intent(SUPER_POWER_SAVE_FUNC);
        Intent intent2 = new Intent(ACTION_TO_POWER_USAGE);
        intent2.addFlags(335544320);
        intent2.putExtra(SUPER_POWER_DIALOG_SOURCE, SUPER_POWER_DIALOG_SET);
        this.mDlgNotificationTitle = context.getString(R.string.low_battery_warnning_power_save_notification_title);
        this.mDlgNotificationContent = context.getString(R.string.low_battery_warnning_super_power_save_notification_content);
        this.mDlgNotificationContentIntnet = PendingIntent.getActivity(context, 0, intent2, 268435456);
        this.mDlgActions = new Notification.Action[]{new Notification.Action.Builder((Icon) null, context.getString(R.string.startup_low_power_mode), PendingIntent.getBroadcast(context, 0, intent, 268435456)).build()};
        return alertDialogCreate;
    }

    public /* synthetic */ void lambda$createSuperSavePowerDialog$0$ColorosPowerUI(Context context, DialogInterface dialogInterface, int i) {
        setSuperPowerSaveSwitchState(context, true);
        PowerUIStatistics.collectSuperSavePowerModeData(context, true);
    }

    static /* synthetic */ void lambda$createSuperSavePowerDialog$1(Context context, DialogInterface dialogInterface, int i) {
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "onClick button_cancel");
        PowerUIStatistics.collectSuperSavePowerModeData(context, false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showNonOriginalDialog() {
        ColorSecurityAlertDialog.Builder builder = new ColorSecurityAlertDialog.Builder(this.mContext, R.style.Theme_ColorSupport_Dialog_Alert_UsbType);
        builder.setTitle(R.string.non_original_charge_dialog_title);
        builder.setStatementLinkString(R.string.non_original_charge_dialog_text, R.string.non_original_charge_dialog_link_text);
        builder.setShowStatementText(true);
        builder.setCheckBoxString(R.string.non_original_charge_dialog_checkbox);
        builder.setChecked(false);
        builder.setPositiveString(R.string.non_original_charge_dialog_button);
        ColorSecurityAlertDialog colorSecurityAlertDialogCreate = builder.create();
        AlertDialog alertDialog = (AlertDialog) builder.getSecurityAlertDialog();
        Window window = alertDialog.getWindow();
        if (window != null) {
            window.setType(2003);
        }
        colorSecurityAlertDialogCreate.show();
        this.mNonOriginalDialog = colorSecurityAlertDialogCreate;
        builder.setOnLinkTextClickListener(new ColorSecurityAlertDialog.OnLinkTextClickListener() { // from class: com.coloros.systemui.notification.power.-$$Lambda$ColorosPowerUI$QYwLnmo1vWE8CIPM6iBMWLpZo-Q
            @Override // com.color.support.widget.ColorSecurityAlertDialog.OnLinkTextClickListener
            public final void onLinkTextClick() {
                this.f$0.lambda$showNonOriginalDialog$2$ColorosPowerUI();
            }
        });
        try {
            Field declaredField = ColorSecurityAlertDialog.class.getDeclaredField(FIELD_NAME);
            declaredField.setAccessible(true);
            ((ScrollView) ((View) declaredField.get(colorSecurityAlertDialogCreate)).findViewById(R.id.security_scroll)).setVisibility(8);
        } catch (Exception e) {
            LogUtil.wraning(LogUtil.TAG_COMMON, TAG, e.getMessage());
        }
        alertDialog.getButton(-2).setVisibility(8);
        builder.setOnSelectedListener(new ColorSecurityAlertDialog.OnSelectedListener() { // from class: com.coloros.systemui.notification.power.-$$Lambda$ColorosPowerUI$r1Sk9VEVBOO7VgxuAAq9Q6BYdMk
            @Override // com.color.support.widget.ColorSecurityAlertDialog.OnSelectedListener
            public final void onSelected(int i, boolean z) {
                this.f$0.lambda$showNonOriginalDialog$3$ColorosPowerUI(i, z);
            }
        });
    }

    public /* synthetic */ void lambda$showNonOriginalDialog$2$ColorosPowerUI() {
        goToAfterServiceActivity(this.mContext);
        dismissNonOriginalDialog();
    }

    public /* synthetic */ void lambda$showNonOriginalDialog$3$ColorosPowerUI(int i, boolean z) {
        if (i == -1) {
            if (z) {
                Settings.Global.putInt(this.mContext.getContentResolver(), IS_NEVER_MIND, 1);
            }
            dismissNonOriginalDialog();
        }
    }

    private void dismissNonOriginalDialog() {
        ColorSecurityAlertDialog colorSecurityAlertDialog = this.mNonOriginalDialog;
        if (colorSecurityAlertDialog != null) {
            colorSecurityAlertDialog.dismiss();
            this.mNonOriginalDialog = null;
        }
    }

    private void goToAfterServiceActivity(Context context) {
        try {
            Intent intent = new Intent();
            intent.setAction(FeatureOption.isOppoVersionExp() ? ACTION_EXP : ACTION);
            intent.addFlags(268435456);
            intent.addFlags(67108864);
            context.startActivity(intent);
        } catch (Exception e) {
            LogUtil.wraning(LogUtil.TAG_COMMON, TAG, e.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Boolean isBatteryOriginal() throws Throwable {
        String notifyCode = getNotifyCode(BATTERY_ENCRYPTED_PATH);
        if (notifyCode == null) {
            return true;
        }
        return Boolean.valueOf(!notifyCode.equals("0"));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isSavePowerOn() {
        return 1 == Settings.System.getInt(this.mContext.getContentResolver(), "is_smart_enable", 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isDeviceProvisioned() {
        return Settings.Global.getInt(this.mContext.getContentResolver(), "device_provisioned", 0) != 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void bootRegHandle(int i) {
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "bootRegHandle: warningLevel=" + i);
        ProvisionedObserver provisionedObserver = this.mProvisionedObserver;
        if (provisionedObserver == null) {
            this.mProvisionedObserver = new ProvisionedObserver(this.mHandler, i);
        } else {
            provisionedObserver.mWarningLevel = i;
        }
    }

    class ProvisionedObserver extends ContentObserver {
        public int mWarningLevel;

        public ProvisionedObserver(Handler handler, int i) {
            super(handler);
            this.mWarningLevel = i;
            ColorosPowerUI.this.mContext.getContentResolver().registerContentObserver(Settings.Global.getUriFor("device_provisioned"), false, this);
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            boolean zIsDeviceProvisioned = ColorosPowerUI.this.isDeviceProvisioned();
            LogUtil.normal(LogUtil.TAG_COMMON, ColorosPowerUI.TAG, "ProvisionedObserver onChange: isProvisioned=" + zIsDeviceProvisioned + ", mPlugType=" + ColorosPowerUI.this.mPlugType + ", mWarningLevel=" + this.mWarningLevel + ", mBatteryLevel=" + ColorosPowerUI.this.mBatteryLevel);
            if (zIsDeviceProvisioned) {
                ColorosPowerUI.this.mContext.getContentResolver().unregisterContentObserver(this);
                if (ColorosPowerUI.this.mPlugType != 0 || ColorosPowerUI.this.mBatteryLevel > this.mWarningLevel) {
                    return;
                }
                LogUtil.normal(LogUtil.TAG_COMMON, ColorosPowerUI.TAG, "ProvisionedObserver onChange: to showLowBatteryWarning");
                ColorosPowerUI colorosPowerUI = ColorosPowerUI.this;
                if (colorosPowerUI.showLowBatteryWarning(this.mWarningLevel, false, colorosPowerUI.mBatteryLevel)) {
                    ColorosPowerUI.this.playLowBatterySound();
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyCharging(Context context) {
        if (context == null) {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "notifyCharging: context is null");
            return;
        }
        int ringerMode = ((AudioManager) context.getSystemService("audio")).getRingerMode();
        if (ringerMode == 2) {
            this.mUsedSound = true;
            playSound(context);
        } else if (ringerMode == 1 || ringerMode == 0) {
            VibrationHelper.getInstance(this.mContext).vibrateCustomized(this.mContext, 2, true);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void tearDown() {
        NotificationPlayer notificationPlayer = this.mNP;
        if (notificationPlayer != null) {
            notificationPlayer.stop();
        }
    }

    private void playSound(Context context) {
        this.mChargingNotifySoundPath = "/system/media/audio/ui/Usb.ogg";
        if (this.mChargingNotifySoundPath != null) {
            playPowerUISound(context, Uri.parse("file://" + this.mChargingNotifySoundPath));
            this.mHandler.postDelayed(new Runnable() { // from class: com.coloros.systemui.notification.power.-$$Lambda$ColorosPowerUI$meqTqY5EivRaqkGluD-78FPVG5A
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$playSound$4$ColorosPowerUI();
                }
            }, NotificationFeatureOption.isLinearVibratorSupport() ? 100 : 170);
        }
    }

    public /* synthetic */ void lambda$playSound$4$ColorosPowerUI() {
        VibrationHelper.getInstance(this.mContext).vibrateCustomized(this.mContext, 2, true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void playPowerUISound(Context context, Uri uri) {
        try {
            this.mNP.play(context, uri, false, new AudioAttributes.Builder().setUsage(0).setContentType(0).setLegacyStreamType(1).build());
        } catch (Exception e) {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "MediaPlayer Exception: " + e);
        }
    }

    private boolean isATOVersion() {
        boolean zEquals = SystemProperties.get("ro.oppo.factory_mode", "0").equals("1");
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "is ATO version: " + zEquals);
        return zEquals;
    }

    private boolean isAgingProperties() {
        return SystemProperties.getBoolean("sys.oppo.eng.full.aging", false);
    }

    private static int getPowerSaveBacklightSwitchState(Context context) {
        return Settings.System.getIntForUser(context.getContentResolver(), POWER_SAVE_BACKLIGHT_SWITCH_STATE, 1, 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void powerConnectStateChange(int i) {
        KeyguardHelper keyguardHelper = (KeyguardHelper) NotificationCenterManager.getInstance().getHelper(KeyguardHelper.class);
        boolean zIsDefaultKeyguardInSettings = KeyguardUtils.isDefaultKeyguardInSettings(this.mContext);
        if (keyguardHelper != null) {
            if (!zIsDefaultKeyguardInSettings) {
                keyguardHelper.lambda$new$0$KeyguardHelper();
            } else if (i == 0) {
                keyguardHelper.hideNotificationForCharge();
            } else {
                keyguardHelper.lambda$new$0$KeyguardHelper();
            }
        }
    }

    private static int getPowerSaveScreenoffTimeSwitchState(Context context) {
        return Settings.System.getIntForUser(context.getContentResolver(), POWER_SAVE_SREENOFF_TIME_SWITCH_STATE, 1, 0);
    }

    private static int getPowerSaveSyncSwitchState(Context context) {
        return Settings.System.getIntForUser(context.getContentResolver(), POWER_SAVE_BACKLIGHT_SYNC_SWITCH_STATE, 1, 0);
    }

    private static int getPowerSaveRefreshSwitchState(Context context) {
        return Settings.System.getIntForUser(context.getContentResolver(), POWER_SAVE_REFRESH_SWITCH_STATE, 1, 0);
    }

    private static int getPowerSaveResolutionSwitchState(Context context) {
        return Settings.System.getIntForUser(context.getContentResolver(), POWER_SAVE_RESOLUTION_SWITCH_STATE, 1, 0);
    }

    private static int getPowerSaveDarkModeSwitchState(Context context) {
        return Settings.System.getIntForUser(context.getContentResolver(), POWER_SAVE_DARK_MODE_SWITCH_STATE, 0, 0);
    }

    private boolean hasDynamicFPSSupport(Context context) {
        return context.getPackageManager().hasSystemFeature(FEATURE_RATE) || context.getPackageManager().hasSystemFeature(FEATURE_RATE120HZ) || context.getPackageManager().hasSystemFeature(FEATURE_RATE90HZ);
    }

    private boolean hasResolutionSupport(Context context) {
        return context.getPackageManager().hasSystemFeature(FEATURE_RESOLUTION);
    }

    public void setSuperPowerSaveSwitchState(Context context, boolean z) {
        Settings.System.putIntForUser(context.getContentResolver(), "super_powersave_launcher_enter", z ? 1 : 0, 0);
    }

    @Override // com.android.systemui.SystemUI
    public void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        if (configuration.getLocales() != null) {
            String languageTags = configuration.getLocales().toLanguageTags();
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "onConfigurationChanged, locale = " + languageTags + ", mLastLocale= " + this.mLastLocale);
            if (languageTags != null) {
                if (!languageTags.equals(this.mLastLocale)) {
                    reShowColorDialog();
                }
                this.mLastLocale = languageTags;
            }
        }
        int i = configuration.uiMode & 48;
        if (i != this.mCurrentUiMode) {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "onConfigurationChanged, mCurrentUiMode:" + this.mCurrentUiMode + " uiMode: " + i);
            reShowColorDialog();
            this.mCurrentUiMode = i;
        }
        float f = configuration.fontScale;
        int i2 = configuration.densityDpi;
        int i3 = configuration.orientation;
        if (this.mCurrentFontScale != f) {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "onConfigurationChanged, mCurrentFontScale:" + this.mCurrentFontScale + " --newFontScale: " + f);
            reShowColorDialog();
            this.mCurrentFontScale = f;
        }
        if (this.mCurrentDensityDpi != i2) {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "onConfigurationChanged, mCurrentDensityDpi:" + this.mCurrentDensityDpi + " --newDensityDpi: " + i2);
            reShowColorDialog();
            this.mCurrentDensityDpi = i2;
        }
        if (this.mCurrentOrientation != i3) {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "onConfigurationChanged, mCurrentOrientation:" + this.mCurrentOrientation + " --newOrientation: " + i3);
            reShowColorDialog();
            this.mCurrentOrientation = i3;
        }
    }

    private void reShowColorDialog() {
        StringBuilder sb = new StringBuilder();
        sb.append("reShowColorDialog, mLowBatteryDialog isShowing: ");
        AlertDialog alertDialog = this.mLowBatteryDialog;
        sb.append(alertDialog != null && alertDialog.isShowing());
        sb.append(" --mNonOriginalDialog isShowing: ");
        ColorSecurityAlertDialog colorSecurityAlertDialog = this.mNonOriginalDialog;
        sb.append(colorSecurityAlertDialog != null && colorSecurityAlertDialog.isShowing());
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, sb.toString());
        AlertDialog alertDialog2 = this.mLowBatteryDialog;
        if (alertDialog2 != null && alertDialog2.isShowing()) {
            this.mLowBatteryDialog.dismiss();
            showLowBatteryWarning(this.mWarningLevel, false, this.mBatteryLevel);
        }
        ColorSecurityAlertDialog colorSecurityAlertDialog2 = this.mNonOriginalDialog;
        if (colorSecurityAlertDialog2 == null || !colorSecurityAlertDialog2.isShowing()) {
            return;
        }
        dismissNonOriginalDialog();
        showNonOriginalDialog();
    }

    private void updateConfiguration() {
        Configuration configuration = this.mContext.getResources().getConfiguration();
        if (configuration != null) {
            if (configuration.getLocales() != null) {
                this.mLastLocale = configuration.getLocales().toLanguageTags();
            }
            this.mCurrentUiMode = configuration.uiMode & 48;
            this.mCurrentFontScale = configuration.fontScale;
            this.mCurrentDensityDpi = configuration.densityDpi;
            this.mCurrentOrientation = configuration.orientation;
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "mCurrentUiMode:" + this.mCurrentUiMode + " --mCurrentFontScale:" + this.mCurrentFontScale + " --mCurrentDensityDpi:" + this.mCurrentDensityDpi + " --mCurrentOrientation:" + this.mCurrentOrientation);
        }
    }
}
