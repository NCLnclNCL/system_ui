package com.coloros.systemui.notification.usb;

import android.app.ActivityManager;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.OppoPackageManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.database.ContentObserver;
import android.hardware.usb.UsbManager;
import android.net.Uri;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.SystemProperties;
import android.os.UserHandle;
import android.os.UserManager;
import android.provider.Settings;
import android.telephony.ColorOSTelephonyManager;
import android.util.Log;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.Toast;
import color.support.v7.app.AlertDialog;
import com.android.internal.telephony.ITelephony;
import com.android.settingslib.RestrictedLockUtils;
import com.android.settingslib.RestrictedLockUtilsInternal;
import com.android.systemui.R;
import com.android.systemui.util.NotificationChannels;
import com.color.compat.provider.ColorSettings;
import com.coloros.common.thread.ThreadManager;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.util.NotificationID;
import com.coloros.systemui.notification.NotificationFeatureOption;
import java.util.Arrays;

/* JADX INFO: loaded from: classes2.dex */
public class UsbService extends Service {
    public static final String ACTION_CONFIGURATION_CHANGED = "android.intent.action.CONFIGURATION_CHANGED";
    public static final String ACTION_FILE_TRANSMIT = "com.oppo.test.file.transmit";
    public static final String ACTION_IMAGE_TRANSMIT = "com.oppo.test.image.transmit";
    public static final String ACTION_ONLY_CHARGE = "com.oppo.test.only.charge";
    public static final String ACTION_SHOW_USBSELECTOR_DIALOG = "com.oppo.test.show.usbselector.dialog";
    private static final String ADB_NO_REMINDER_STATUS_KEY = "adb_no_reminder_status";
    private static final float BigFontScale = 1.3f;
    private static final boolean DBG = SystemProperties.getBoolean("persist.sys.assert.panic", true);
    private static final String DEVELOPMENT_SETTING_CLASSNAME = "com.android.settings.Settings$DevelopmentSettingsDashboardActivity";
    private static final String DEVELOPMENT_SETTING_CLASSNAME_OLD = "com.android.settings.Settings$DevelopmentSettingsDashboardActivity";
    public static final int FILE_TRANSFER = 1;
    private static final String GRANT_PERMISSION_DIALOG = "com.android.packageinstaller.permission.ui.GrantPermissionsActivity";
    public static final int IMAGE_TRANSFER = 2;
    private static final String MTK_ONLY_CHARGE_FUNCTION = "none";
    public static final int ONLY_CHARGE = 0;
    public static final String OPPO_BUSINESS_CUSTOM_SUPPORT_STRING = "oppo.business.custom";
    private static final String PERMISSION_OPPO_COMPONENT_SAFE = "oppo.permission.OPPO_COMPONENT_SAFE";
    private static final String QCOM_ONLY_CHARGE_FUNCTION = "mass_storage";
    private static final String SETTING_MTP_TRANSFER_ENABLED = "MTP_TRANSFER_ENABLED";
    private static final String SETTING_PACKAGENAME = "com.android.settings";
    private static final String SETTING_ZQ_ADB_ENABLED = "ZQ_ADB_ENABLED";
    private static final String SYSTEM_DIALOG_REASON_KEY = "reason";
    private static final String TAG = "UsbService";
    private static final int UPDATAE_ADB_NOTIFY_WHAT = 1;
    private static final int UPDATAE_USB_STATE_TRANSMIT = 2;
    private static final int USB_DIALOG_DELAY_DISMISS_TIME = 150;
    private static final int USB_DIALOG_DELAY_TIME = 500;
    public static final String USB_SELECTION_PREFS = "com.oppo.usbselection_shared_prefs";
    public static final int USB_SELECT_CANCEL = 3;
    public static boolean sNeedShowUsbDialog = true;
    private Context mContext;
    private Handler mDelayHandler;
    private NotificationManager mNotificationManager;
    private OppoPackageManager mOpm;
    private Resources mResources;
    private int mScreenHeight;
    private int mScreenWidth;
    private SharedPreferences mSharedPreferences;
    private UsbManager mUsbManager;
    private AlertDialog mUsbSelectDialog;
    private UsbTypeSelectAdapter mUsbTypeAdapter;
    private UserManager mUserManager;
    private final ContentObserver mAdbObserver = new AdbEnableObserver();
    private boolean mIsBigFontScale = false;
    private boolean mUsbConnected = false;
    private boolean mNoTransmitting = true;
    private ColorOSTelephonyManager mColorPhone = null;
    private boolean mHasShow = false;
    private boolean mIsGovernmentVersion = false;
    private String mOnlyChargeFunction = "midi";
    private int mCurrentUiMode = 0;
    private boolean mForce = false;
    private Handler mMyHandler = new Handler() { // from class: com.coloros.systemui.notification.usb.UsbService.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            int i = message.what;
            if (i != 1) {
                if (i != 2) {
                    return;
                }
                if (UsbService.DBG) {
                    LogUtil.normal(LogUtil.TAG_COMMON, UsbService.TAG, " mNoTransmitting");
                }
                UsbService.this.mNoTransmitting = true;
                return;
            }
            if (UsbService.DBG) {
                LogUtil.normal(LogUtil.TAG_COMMON, UsbService.TAG, "two:display adb debug notify! and mUsbConnected = " + UsbService.this.mUsbConnected);
            }
            if (UsbService.this.mUsbConnected) {
                if (UsbService.this.mNotificationManager == null) {
                    UsbService usbService = UsbService.this;
                    usbService.mNotificationManager = (NotificationManager) usbService.mContext.getSystemService("notification");
                }
                if (UsbService.this.mNotificationManager == null || UsbService.this.isZQVersionAdbEnable()) {
                    return;
                }
                UsbService.this.mNotificationManager.notify(NotificationID.ADB_DEBUG_STATUS_NOTIFY_ID, (Notification) message.obj);
            }
        }
    };
    private BroadcastReceiver mUsbStateReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.notification.usb.UsbService.3
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (UsbService.DBG) {
                LogUtil.normal(LogUtil.TAG_COMMON, UsbService.TAG, "onReceive, and action is: " + action);
            }
            int i = -1;
            if ("android.intent.action.BATTERY_CHANGED".equals(action)) {
                UsbService.sNeedShowUsbDialog = false;
                UsbService.this.onServiceUpdated();
            } else if (UsbService.ACTION_SHOW_USBSELECTOR_DIALOG.equals(action)) {
                if (UsbService.this.isUsbTransferAllowed()) {
                    UsbService.this.mForce = true;
                    UsbService.this.showUsbDialog(true);
                } else {
                    UsbService.this.showCtsConfirmDialog();
                }
            } else {
                UsbService.sNeedShowUsbDialog = false;
                if (UsbService.ACTION_FILE_TRANSMIT.equals(action)) {
                    try {
                        i = Settings.System.getInt(UsbService.this.mContext.getContentResolver(), ColorSettings.System.USB_REMEBER_SELECTION, 1);
                    } catch (Exception e) {
                        LogUtil.normal(LogUtil.TAG_COMMON, UsbService.TAG, "get USB_REMEBER_SELECTION  error e3 =" + e);
                    }
                    if (UsbService.DBG) {
                        LogUtil.normal(LogUtil.TAG_COMMON, UsbService.TAG, "ACTION_FILE_TRANSMIT, selectType = " + i + " , mNoTransmitting = " + UsbService.this.mNoTransmitting);
                    }
                    if (UsbService.this.mNoTransmitting) {
                        Settings.System.putInt(UsbService.this.mContext.getContentResolver(), ColorSettings.System.USB_REMEBER_SELECTION, 1);
                        UsbService.this.mNoTransmitting = false;
                        UsbService.this.mMyHandler.sendEmptyMessageDelayed(2, 1000);
                        UsbService.this.changeUsbConfig(context, 1);
                        UsbService.this.updateUsbNotification(context, 1);
                    }
                    if (UsbService.this.mContext.getPackageManager().hasSystemFeature("oppo.cta.support")) {
                        if (UsbService.DBG) {
                            LogUtil.normal(LogUtil.TAG_COMMON, UsbService.TAG, "updateAdbNotificationAdv_becase has configed the feature:oppo.cta.support");
                        }
                        UsbService.this.updateAdbNotification(context);
                    }
                } else if (UsbService.ACTION_IMAGE_TRANSMIT.equals(action)) {
                    try {
                        i = Settings.System.getInt(UsbService.this.mContext.getContentResolver(), ColorSettings.System.USB_REMEBER_SELECTION, 1);
                    } catch (Exception e2) {
                        if (UsbService.DBG) {
                            LogUtil.normal(LogUtil.TAG_COMMON, UsbService.TAG, "get USB_REMEBER_SELECTION  error e4 =" + e2);
                        }
                    }
                    if (UsbService.DBG) {
                        LogUtil.normal(LogUtil.TAG_COMMON, UsbService.TAG, "ACTION_IMAGE_TRANSMIT, selectType = " + i + " , mNoTransmitting= " + UsbService.this.mNoTransmitting);
                    }
                    if (UsbService.this.mNoTransmitting) {
                        Settings.System.putInt(UsbService.this.mContext.getContentResolver(), ColorSettings.System.USB_REMEBER_SELECTION, 2);
                        UsbService.this.mNoTransmitting = false;
                        UsbService.this.mMyHandler.sendEmptyMessageDelayed(2, 1000);
                        UsbService.this.changeUsbConfig(context, 2);
                        UsbService.this.updateUsbNotification(context, 2);
                    }
                    if (UsbService.this.mContext.getPackageManager().hasSystemFeature("oppo.cta.support")) {
                        UsbService.this.updateAdbNotification(context);
                    }
                } else if (UsbService.ACTION_ONLY_CHARGE.equals(action)) {
                    try {
                        Settings.System.getInt(UsbService.this.mContext.getContentResolver(), ColorSettings.System.USB_REMEBER_SELECTION, 1);
                    } catch (Exception e3) {
                        if (UsbService.DBG) {
                            LogUtil.normal(LogUtil.TAG_COMMON, UsbService.TAG, "get USB_REMEBER_SELECTION  error e5 =" + e3);
                        }
                    }
                    Settings.System.putInt(UsbService.this.mContext.getContentResolver(), ColorSettings.System.USB_REMEBER_SELECTION, 0);
                    UsbService.this.changeUsbConfig(context, 0);
                    UsbService.this.updateUsbNotification(context, 0);
                    if (!UsbService.isAdbDebugEnable(context) && UsbService.this.mContext.getPackageManager().hasSystemFeature("oppo.cta.support")) {
                        UsbService.this.updateAdbNotification(context);
                    }
                    Settings.Global.putInt(context.getContentResolver(), "adb_enabled", 0);
                } else if (UsbService.ACTION_CONFIGURATION_CHANGED.equals(action)) {
                    if (UsbService.this.isUsbConnected()) {
                        if (UsbService.this.mOpm.isClosedSuperFirewall()) {
                            LogUtil.normal(LogUtil.TAG_COMMON, UsbService.TAG, "Closed Super Firewall, No ops on config changed");
                            return;
                        }
                        try {
                            i = Settings.System.getInt(UsbService.this.mContext.getContentResolver(), ColorSettings.System.USB_REMEBER_SELECTION, 1);
                        } catch (Exception e4) {
                            LogUtil.normal(LogUtil.TAG_COMMON, UsbService.TAG, "get USB_REMEBER_SELECTION  error e3 =" + e4);
                        }
                        UsbService.this.mIsBigFontScale = context.getResources().getConfiguration().fontScale >= 1.3f;
                        if (UsbService.DBG) {
                            LogUtil.normal(LogUtil.TAG_COMMON, UsbService.TAG, "wangzequan add log: size change selectType == " + i + "; mIsBigFontScale " + UsbService.this.mIsBigFontScale);
                        }
                        UsbService.this.updateAdbNotification(context);
                        UsbService.this.updateUsbNotification(context, i);
                    } else {
                        LogUtil.normal(LogUtil.TAG_COMMON, UsbService.TAG, "configuration change while usb disconnected");
                        return;
                    }
                } else if ("android.intent.action.CLOSE_SYSTEM_DIALOGS".equals(action) && intent.getStringExtra("reason") != null && UsbService.this.mUsbSelectDialog != null) {
                    UsbService.this.mUsbSelectDialog.dismiss();
                    UsbService.this.mUsbSelectDialog = null;
                }
            }
            UsbService.sNeedShowUsbDialog = true;
        }

        private boolean isNormalMode() {
            try {
                return !UsbService.this.mOpm.isClosedSuperFirewall();
            } catch (Exception e) {
                LogUtil.normal(LogUtil.TAG_COMMON, UsbService.TAG, "get isFullFunctionMode exception = " + e);
                return false;
            }
        }
    };
    private Runnable mRunnable = new Runnable() { // from class: com.coloros.systemui.notification.usb.UsbService.4
        @Override // java.lang.Runnable
        public void run() {
            boolean zIsUsbConnected = UsbService.this.isUsbConnected();
            if (zIsUsbConnected != UsbService.this.mUsbConnected) {
                UsbService.this.mUsbConnected = zIsUsbConnected;
                if (zIsUsbConnected) {
                    UsbService usbService = UsbService.this;
                    usbService.onUsbConnected(usbService.mContext);
                }
            }
            if (zIsUsbConnected) {
                return;
            }
            UsbService.this.destroyUsbService();
        }
    };

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        this.mContext = this;
        this.mResources = this.mContext.getResources();
        setTheme(2131886771);
        this.mNotificationManager = (NotificationManager) this.mContext.getSystemService("notification");
        this.mUsbManager = (UsbManager) getSystemService("usb");
        this.mIsBigFontScale = this.mResources.getConfiguration().fontScale >= 1.3f;
        if (DBG) {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "oncreate() isbigFrontScale = " + this.mIsBigFontScale);
        }
        this.mIsGovernmentVersion = getPackageManager().hasSystemFeature(OPPO_BUSINESS_CUSTOM_SUPPORT_STRING);
        this.mUserManager = (UserManager) getSystemService("user");
        initScreenSize(this.mContext.getResources().getConfiguration());
        registerUsbStateReceiver();
        registerAdbStateObservers(this.mContext);
        try {
            int i = Settings.System.getInt(this.mContext.getContentResolver(), ColorSettings.System.USB_REMEBER_SELECTION, 1);
            if (DBG) {
                LogUtil.normal(LogUtil.TAG_COMMON, TAG, "onCreate_select_type = " + i);
            }
            if (!isUsbTransferAllowed()) {
                Settings.System.putInt(this.mContext.getContentResolver(), ColorSettings.System.USB_REMEBER_SELECTION, 0);
            }
        } catch (Exception e) {
            if (DBG) {
                LogUtil.normal(LogUtil.TAG_COMMON, TAG, "get USB_REMEBER_SELECTION  error e1 =" + e);
            }
        }
        NotificationFeatureOption.loadFeatureOption(this.mContext);
        this.mSharedPreferences = this.mContext.getSharedPreferences(USB_SELECTION_PREFS, 0);
        this.mHasShow = this.mSharedPreferences.getBoolean("hasShow", false);
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "onCreate_mHasShow = " + this.mHasShow);
        this.mOpm = new OppoPackageManager(this.mContext);
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int i, int i2) {
        onServiceUpdated();
        return super.onStartCommand(intent, i, i2);
    }

    public void delayDismiss() {
        this.mDelayHandler = new Handler();
        this.mDelayHandler.postDelayed(new Runnable() { // from class: com.coloros.systemui.notification.usb.UsbService.2
            @Override // java.lang.Runnable
            public void run() {
                if (UsbService.this.mUsbSelectDialog != null) {
                    UsbService.this.mUsbSelectDialog.dismiss();
                    UsbService.this.mUsbSelectDialog = null;
                }
            }
        }, 150L);
    }

    public void onUsbSelect(int i) {
        Intent intent;
        if (DBG) {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "onUsbSelect = " + i);
        }
        if (i == 0) {
            intent = new Intent(ACTION_ONLY_CHARGE);
        } else if (i == 1) {
            intent = new Intent(ACTION_FILE_TRANSMIT);
        } else if (i != 2) {
            return;
        } else {
            intent = new Intent(ACTION_IMAGE_TRANSMIT);
        }
        if (DBG) {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "onUsbSelect_usbIntent = " + intent);
        }
        this.mContext.sendBroadcast(intent, "oppo.permission.OPPO_COMPONENT_SAFE");
    }

    public void registerUsbStateReceiver() {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.intent.action.BATTERY_CHANGED");
        intentFilter.addAction(ACTION_CONFIGURATION_CHANGED);
        intentFilter.addAction("android.intent.action.CLOSE_SYSTEM_DIALOGS");
        IntentFilter intentFilter2 = new IntentFilter();
        intentFilter2.addAction(ACTION_SHOW_USBSELECTOR_DIALOG);
        intentFilter2.addAction(ACTION_FILE_TRANSMIT);
        intentFilter2.addAction(ACTION_IMAGE_TRANSMIT);
        intentFilter2.addAction(ACTION_ONLY_CHARGE);
        this.mContext.registerReceiver(this.mUsbStateReceiver, intentFilter);
        this.mContext.registerReceiver(this.mUsbStateReceiver, intentFilter2, "oppo.permission.OPPO_COMPONENT_SAFE", null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showCtsConfirmDialog() {
        RestrictedLockUtils.EnforcedAdmin enforcedAdminCheckIfRestrictionEnforced = RestrictedLockUtilsInternal.checkIfRestrictionEnforced(this.mContext, "no_usb_file_transfer", ActivityManager.getCurrentUser());
        if (enforcedAdminCheckIfRestrictionEnforced == null || RestrictedLockUtilsInternal.hasBaseUserRestriction(this.mContext, "no_usb_file_transfer", ActivityManager.getCurrentUser())) {
            return;
        }
        RestrictedLockUtilsInternal.sendShowAdminSupportDetailsIntent(this.mContext, enforcedAdminCheckIfRestrictionEnforced);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onServiceUpdated() {
        ThreadManager.getInstance().getMainHandler().removeCallbacks(this.mRunnable);
        ThreadManager.getInstance().getMainHandler().postDelayed(this.mRunnable, 500L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onUsbConnected(Context context) {
        if (SystemProperties.get("ro.oppo.factory_mode", "0").equals("1")) {
            return;
        }
        int i = NotificationFeatureOption.isCtaSupport() ? 2 : 0;
        Settings.System.putInt(this.mContext.getContentResolver(), ColorSettings.System.USB_REMEBER_SELECTION, i);
        updateAdbNotification(context);
        updateUsbNotification(context, i);
        if (!needReset() || this.mOpm.isClosedSuperFirewall()) {
            return;
        }
        changeUsbConfig(context, i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isUsbConnected() {
        boolean z = this.mContext.registerReceiver(null, new IntentFilter("android.intent.action.BATTERY_CHANGED")).getIntExtra("plugged", -1) == 2;
        if (DBG) {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "isUsbConnected() returned: " + z);
        }
        return z;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void destroyUsbService() {
        NotificationManager notificationManager = this.mNotificationManager;
        if (notificationManager != null) {
            notificationManager.cancel(NotificationID.USB_STORAGE_STATUS_NOTIFY_ID);
            this.mNotificationManager.cancel(NotificationID.ADB_DEBUG_STATUS_NOTIFY_ID);
        }
        stopSelf();
        unRegisterAdbStateObservers(this.mContext);
    }

    public void updateUsbNotification(Context context, int i) {
        String string;
        if (DBG) {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "updateUsbNotification_mNotificationManager = " + this.mNotificationManager + "selectType is:" + i);
        }
        if (!isUsbTransferAllowed() && i != 0) {
            i = 0;
        }
        if (DBG) {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "updateUsbNotification,and selectType =" + i);
        }
        if (this.mNotificationManager == null) {
            this.mNotificationManager = (NotificationManager) this.mContext.getSystemService("notification");
        }
        if (isZQVersionUsbEnable()) {
            this.mNotificationManager.cancel(NotificationID.USB_STORAGE_STATUS_NOTIFY_ID);
            return;
        }
        Intent intent = new Intent(ACTION_SHOW_USBSELECTOR_DIALOG);
        if (i == 0) {
            string = this.mContext.getString(R.string.usb_charge_title);
        } else if (i == 1) {
            string = this.mContext.getString(R.string.usb_ftp_title);
        } else {
            string = i != 2 ? "" : this.mContext.getString(R.string.usb_mtp_title);
        }
        PendingIntent broadcast = PendingIntent.getBroadcast(context, 0, intent, 0);
        Notification.Builder builder = new Notification.Builder(context, NotificationChannels.GENERAL);
        builder.setSmallIcon(R.drawable.usb_notification_icon);
        Notification notificationBuild = builder.build();
        notificationBuild.flags = 34;
        builder.setContentIntent(broadcast);
        builder.setAutoCancel(false);
        builder.setContentTitle(string);
        builder.setPriority(2);
        builder.setContentText(this.mContext.getString(R.string.usb_hint_summary));
        Boolean boolValueOf = Boolean.valueOf(SystemProperties.getBoolean("persist.sys.oppo.usbactive", false));
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "isUsbActive = " + boolValueOf + ",and FeatureOption.IS_ADB_NEED_SIM_AUTO is :" + NotificationFeatureOption.isAdbNeedSimAuto() + ", IS_ADB_NEED_SIM_MANUAL = " + NotificationFeatureOption.isAdbNeedSimManual());
        if ((NotificationFeatureOption.isAdbNeedSimAuto() || NotificationFeatureOption.isAdbNeedSimManual()) && !boolValueOf.booleanValue()) {
            if (hasInsertSimCard()) {
                activeAdb(context);
            } else {
                if (this.mHasShow) {
                    return;
                }
                this.mContext.sendBroadcast(new Intent(ACTION_ONLY_CHARGE), "oppo.permission.OPPO_COMPONENT_SAFE");
                LogUtil.normal(LogUtil.TAG_COMMON, TAG, "when usb is not active in cmcc version,send ACTION_ONLY_CHARGE");
                showInsertSimCardHintDialog();
                return;
            }
        }
        this.mNotificationManager.notify(NotificationID.USB_STORAGE_STATUS_NOTIFY_ID, notificationBuild);
        if (sNeedShowUsbDialog) {
            this.mForce = false;
            showUsbDialog(false);
        } else {
            sNeedShowUsbDialog = true;
        }
        if (DBG) {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "one:display usb storage notify!");
        }
    }

    private void activeAdb(Context context) {
        SystemProperties.set("persist.sys.oppo.usbactive", "true");
        this.mContext.sendBroadcast(new Intent(ACTION_FILE_TRANSMIT), "oppo.permission.OPPO_COMPONENT_SAFE");
        Toast.makeText(this.mContext, R.string.adb_enable_hint_title, 1).show();
        if (!NotificationFeatureOption.isAdbNeedSimAuto() || NotificationFeatureOption.isAdbNeedSimManual()) {
            return;
        }
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "OPEN_ADB");
        Settings.Global.putInt(context.getContentResolver(), "adb_enabled", 1);
    }

    private void showInsertSimCardHintDialog() {
        this.mHasShow = true;
        SharedPreferences.Editor editorEdit = this.mSharedPreferences.edit();
        editorEdit.putBoolean("hasShow", true);
        editorEdit.apply();
        Intent intent = new Intent("oppo.intent.action.INSERT_SIMCARD_DIALOG");
        intent.addFlags(268435456);
        startActivity(intent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showUsbDialog(final boolean z) {
        if ((z || !(!needReset() || NotificationFeatureOption.isCtaSupport() || NotificationFeatureOption.isAdbNeedSimAuto() || this.mOpm.isClosedSuperFirewall())) && Utils.isDeviceProvisioned(this)) {
            AlertDialog alertDialog = this.mUsbSelectDialog;
            if (alertDialog == null || !alertDialog.isShowing()) {
                if (GRANT_PERMISSION_DIALOG.equals(Utils.getCurrentTopActivityNameInActivityStack(this.mContext))) {
                    LogUtil.normal(LogUtil.TAG_COMMON, TAG, "don't show usb diaolog, for permission dialog showing");
                    return;
                }
                if (DBG) {
                    LogUtil.normal(LogUtil.TAG_COMMON, TAG, "showUsbDialog_UsbDialogActivity.showSelecttypeDialog");
                }
                final int i = Settings.System.getInt(getContentResolver(), ColorSettings.System.USB_REMEBER_SELECTION, 1);
                this.mUsbTypeAdapter = new UsbTypeSelectAdapter(this, Arrays.asList(getResources().getStringArray(R.array.usb_type_select)), Arrays.asList(Integer.valueOf(R.drawable.usb_selection_dialog_menu_charge), Integer.valueOf(R.drawable.usb_selection_dialog_menu_file), Integer.valueOf(R.drawable.usb_selection_dialog_menu_photo)));
                this.mUsbSelectDialog = new AlertDialog.Builder(this, R.style.Theme_ColorSupport_Dialog_Alert_UsbType).setDialogType(0).setTitle(R.string.usb_usage_purpose).setSingleChoiceItems((ListAdapter) this.mUsbTypeAdapter, 0, !Utils.isOptionDisabled(this.mContext) ? new DialogInterface.OnClickListener() { // from class: com.coloros.systemui.notification.usb.UsbService.5
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialogInterface, int i2) {
                        UsbService.this.mUsbTypeAdapter.setChecked(i2);
                        UsbService.this.onUsbSelect(i2);
                        UsbService.this.delayDismiss();
                        if (z) {
                            UsbStatistics.getInstance().collectUsbNotificationClickStatistic(UsbService.this.mContext, i, i2);
                        } else {
                            UsbStatistics.getInstance().collectUsbInsertStatistic(UsbService.this.mContext, i2);
                        }
                    }
                } : null).create();
                this.mUsbTypeAdapter.setRadioClickListener(new UsbTypeSelectAdapter.RadioButtonClickListener() { // from class: com.coloros.systemui.notification.usb.UsbService.6
                    @Override // com.coloros.systemui.notification.usb.UsbTypeSelectAdapter.RadioButtonClickListener
                    public void onRadioButtonClick(int i2) {
                        UsbService.this.onUsbSelect(i2);
                        UsbService.this.delayDismiss();
                    }
                });
                this.mUsbTypeAdapter.setChecked(i);
                this.mUsbSelectDialog.getWindow().setType(2003);
                this.mUsbSelectDialog.show();
                ListView listView = this.mUsbSelectDialog.getListView();
                listView.setPadding(listView.getPaddingLeft(), listView.getPaddingTop(), listView.getPaddingRight(), listView.getPaddingBottom() + getResources().getDimensionPixelSize(R.dimen.dialog_list_padding_bottom));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isUsbTransferAllowed() {
        if (this.mUserManager == null) {
            this.mUserManager = (UserManager) getSystemService("user");
        }
        boolean z = true;
        if (this.mUsbManager != null && this.mUserManager.hasUserRestriction("no_usb_file_transfer")) {
            z = false;
        }
        if (DBG) {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "isUsbTransferAllowed = " + z);
        }
        return z;
    }

    public void changeUsbConfig(Context context, int i) {
        if (DBG) {
            Log.i(TAG, "changeUsbConfig_select_type = " + i);
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "changeUsbConfig_select_type = " + i);
        }
        if (this.mUsbManager == null) {
            this.mUsbManager = (UsbManager) context.getSystemService("usb");
        }
        if (isZQVersionUsbEnable()) {
            this.mUsbManager.setCurrentFunction(this.mOnlyChargeFunction, false);
            if (DBG) {
                LogUtil.normal(LogUtil.TAG_COMMON, TAG, "isUsbTransferAllowed = setCurrentFunction only charge in ZQ version.");
                return;
            }
            return;
        }
        if (i == 0) {
            this.mUsbManager.setCurrentFunction(this.mOnlyChargeFunction, true);
            if (DBG) {
                LogUtil.normal(LogUtil.TAG_COMMON, TAG, "setCurrentFunction when only charge");
                return;
            }
            return;
        }
        if (i == 1) {
            NotificationFeatureOption.isMtkPlatform();
            this.mUsbManager.setCurrentFunction("mtp", true);
            if (DBG) {
                LogUtil.normal(LogUtil.TAG_COMMON, TAG, "setCurrentFunction mtp when file");
                return;
            }
            return;
        }
        if (2 == i) {
            this.mUsbManager.setCurrentFunction("ptp", true);
            if (DBG) {
                LogUtil.normal(LogUtil.TAG_COMMON, TAG, "setCurrentFunction_ptp when image");
            }
        }
    }

    private boolean needReset() {
        boolean zEquals = SystemProperties.get("persist.sys.allcommode", "false").equals("true");
        if (DBG) {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "needReset_isAllcommode = " + zEquals);
        }
        return !zEquals;
    }

    public void updateAdbNotification(Context context) {
        int i = 1;
        int i2 = Settings.System.getInt(this.mContext.getContentResolver(), ColorSettings.System.USB_REMEBER_SELECTION, 1);
        if (this.mUsbConnected) {
            if (isCTSVersion()) {
                updateUsbNotification(context, i2);
                return;
            }
            if (this.mNotificationManager == null) {
                this.mNotificationManager = (NotificationManager) context.getSystemService("notification");
            }
            boolean zIsAdbDebugEnable = isAdbDebugEnable(context);
            if (DBG) {
                LogUtil.normal(LogUtil.TAG_COMMON, TAG, "isAdbEnable is:" + zIsAdbDebugEnable);
            }
            if (!zIsAdbDebugEnable) {
                this.mNotificationManager.cancel(NotificationID.ADB_DEBUG_STATUS_NOTIFY_ID);
                return;
            }
            CharSequence text = this.mResources.getText(R.string.adb_enable_notification_title);
            CharSequence text2 = this.mResources.getText(R.string.adb_enable_notification_message);
            Log.d(TAG, "updateAdbNotification_title = " + ((Object) text) + ", messge = " + ((Object) text2));
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "updateAdbNotification_title = " + ((Object) text) + ", messge = " + ((Object) text2));
            Notification.Builder builder = new Notification.Builder(context, NotificationChannels.GENERAL);
            builder.setSmallIcon(R.drawable.adb_notification_icon);
            builder.setAutoCancel(false);
            builder.setContentTitle(text);
            builder.setContentText(text2);
            builder.setShowWhen(true);
            builder.setWhen(System.currentTimeMillis());
            final Notification notificationBuild = builder.build();
            notificationBuild.flags = 34;
            Intent intentMakeRestartActivityTask = Intent.makeRestartActivityTask(new ComponentName(SETTING_PACKAGENAME, "com.android.settings.Settings$DevelopmentSettingsDashboardActivity"));
            if (!NotificationFeatureOption.isSpecificIntentExist(context, intentMakeRestartActivityTask)) {
                LogUtil.normal(LogUtil.TAG_COMMON, TAG, "com.android.settings.OppoAdbSettingsActivity is not exist, so we need use com.android.settings.DevelopmentSettings to start!");
                intentMakeRestartActivityTask = Intent.makeRestartActivityTask(new ComponentName(SETTING_PACKAGENAME, "com.android.settings.Settings$DevelopmentSettingsDashboardActivity"));
            }
            notificationBuild.contentIntent = PendingIntent.getActivityAsUser(context, 0, intentMakeRestartActivityTask, 0, null, UserHandle.CURRENT);
            try {
                i = Settings.System.getInt(this.mContext.getContentResolver(), ColorSettings.System.USB_REMEBER_SELECTION, 1);
            } catch (Exception e) {
                if (DBG) {
                    LogUtil.normal(LogUtil.TAG_COMMON, TAG, "get USB_REMEBER_SELECTION  error e6 =" + e);
                }
            }
            if (i == 0 && this.mContext.getPackageManager().hasSystemFeature("oppo.cta.support")) {
                this.mNotificationManager.cancel(NotificationID.ADB_DEBUG_STATUS_NOTIFY_ID);
            } else {
                new Thread(new Runnable() { // from class: com.coloros.systemui.notification.usb.UsbService.7
                    @Override // java.lang.Runnable
                    public void run() {
                        Message messageObtainMessage = UsbService.this.mMyHandler.obtainMessage();
                        messageObtainMessage.obj = notificationBuild;
                        messageObtainMessage.what = 1;
                        UsbService.this.mMyHandler.sendMessageDelayed(messageObtainMessage, 50);
                    }
                }).start();
            }
        }
    }

    public static boolean isAdbDebugEnable(Context context) {
        return Settings.Global.getInt(context.getContentResolver(), "adb_enabled", 0) != 0;
    }

    private void registerAdbStateObservers(Context context) {
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "registerAdbContentObservers");
        context.getContentResolver().registerContentObserver(Settings.Global.getUriFor("adb_enabled"), false, this.mAdbObserver);
        if (this.mIsGovernmentVersion) {
            context.getContentResolver().registerContentObserver(Settings.Secure.getUriFor(SETTING_MTP_TRANSFER_ENABLED), false, this.mAdbObserver);
        }
    }

    private void unRegisterAdbStateObservers(Context context) {
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "unRegisterAdbStateObservers, mAdbObserver = " + this.mAdbObserver);
        if (this.mAdbObserver != null) {
            context.getContentResolver().unregisterContentObserver(this.mAdbObserver);
        }
    }

    private class AdbEnableObserver extends ContentObserver {
        public AdbEnableObserver() {
            super(new Handler());
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean z, Uri uri) {
            if (UsbService.DBG) {
                LogUtil.normal(LogUtil.TAG_COMMON, UsbService.TAG, "AdbEnableObserver_onChange() " + uri);
            }
            if (uri.equals(Settings.Global.getUriFor("adb_enabled"))) {
                UsbService usbService = UsbService.this;
                usbService.updateAdbNotification(usbService.mContext);
            }
            if (UsbService.this.mIsGovernmentVersion && uri.equals(Settings.Secure.getUriFor(UsbService.SETTING_ZQ_ADB_ENABLED))) {
                if (UsbService.this.isZQVersionAdbEnable()) {
                    if (UsbService.DBG) {
                        LogUtil.normal(LogUtil.TAG_COMMON, UsbService.TAG, "AdbEnableObserver_onChange() SETTING_ZQ_ADB_ENABLED cancelZQVersionAdbNotify");
                    }
                    UsbService.this.cancelZQVersionAdbNotify();
                } else {
                    if (UsbService.DBG) {
                        LogUtil.normal(LogUtil.TAG_COMMON, UsbService.TAG, "AdbEnableObserver_onChange() SETTING_ZQ_ADB_ENABLED updateAdbNotificationAdv");
                    }
                    UsbService usbService2 = UsbService.this;
                    usbService2.updateAdbNotification(usbService2.mContext);
                }
            }
            if (UsbService.this.mIsGovernmentVersion && uri.equals(Settings.Secure.getUriFor(UsbService.SETTING_MTP_TRANSFER_ENABLED))) {
                if (UsbService.this.isZQVersionUsbEnable()) {
                    if (UsbService.DBG) {
                        LogUtil.normal(LogUtil.TAG_COMMON, UsbService.TAG, "AdbEnableObserver_onChange() SETTING_MTP_TRANSFER_ENABLED cancelZQVersionUsbNotify");
                    }
                    UsbService.this.cancelZQVersionUsbNotify();
                } else {
                    if (UsbService.DBG) {
                        LogUtil.normal(LogUtil.TAG_COMMON, UsbService.TAG, "AdbEnableObserver_onChange() SETTING_MTP_TRANSFER_ENABLED sendBroadcast(ACTION_FILE_TRANSMIT)");
                    }
                    UsbService.this.mContext.sendBroadcast(new Intent(UsbService.ACTION_FILE_TRANSMIT), "oppo.permission.OPPO_COMPONENT_SAFE");
                }
            }
        }
    }

    public boolean isZQVersionAdbEnable() {
        return this.mIsGovernmentVersion && Settings.Secure.getInt(this.mContext.getContentResolver(), SETTING_ZQ_ADB_ENABLED, 1) == 0;
    }

    public boolean isZQVersionUsbEnable() {
        return this.mIsGovernmentVersion && Settings.Secure.getInt(this.mContext.getContentResolver(), SETTING_MTP_TRANSFER_ENABLED, 1) == 0;
    }

    public void cancelZQVersionAdbNotify() {
        NotificationManager notificationManager = this.mNotificationManager;
        if (notificationManager != null) {
            notificationManager.cancel(NotificationID.ADB_DEBUG_STATUS_NOTIFY_ID);
        }
    }

    public void cancelZQVersionUsbNotify() {
        NotificationManager notificationManager = this.mNotificationManager;
        if (notificationManager != null) {
            notificationManager.cancel(NotificationID.USB_STORAGE_STATUS_NOTIFY_ID);
        }
        this.mUsbManager.setCurrentFunction(this.mOnlyChargeFunction, false);
        if (DBG) {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "cancelZQVersionUsbNotify");
        }
    }

    private void setAdbReminderStatus(Context context, boolean z) {
        SharedPreferences.Editor editorEdit = context.getSharedPreferences(USB_SELECTION_PREFS, 0).edit();
        editorEdit.putBoolean(ADB_NO_REMINDER_STATUS_KEY, z);
        editorEdit.apply();
    }

    public boolean isCTSVersion() {
        return SystemProperties.getBoolean("persist.oppo.ctsversion", false);
    }

    @Override // android.app.Service
    public void onDestroy() {
        super.onDestroy();
        stopForeground(true);
        Handler handler = this.mMyHandler;
        if (handler != null) {
            handler.removeCallbacksAndMessages(null);
        }
        if (this.mNotificationManager == null) {
            this.mNotificationManager = (NotificationManager) this.mContext.getSystemService("notification");
        }
        if (DBG) {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "onDestroy_mNotificationManager = " + this.mNotificationManager + ", and mUsbStateReceiver = " + this.mUsbStateReceiver);
        }
        BroadcastReceiver broadcastReceiver = this.mUsbStateReceiver;
        if (broadcastReceiver != null) {
            this.mContext.unregisterReceiver(broadcastReceiver);
            this.mUsbStateReceiver = null;
        }
        NotificationManager notificationManager = this.mNotificationManager;
        if (notificationManager != null) {
            notificationManager.cancel(NotificationID.ADB_DEBUG_STATUS_NOTIFY_ID);
            this.mNotificationManager.cancel(NotificationID.USB_STORAGE_STATUS_NOTIFY_ID);
            this.mNotificationManager = null;
        }
        AlertDialog alertDialog = this.mUsbSelectDialog;
        if (alertDialog != null && alertDialog.isShowing()) {
            this.mUsbSelectDialog.dismiss();
            this.mUsbSelectDialog = null;
        }
        unRegisterAdbStateObservers(this.mContext);
    }

    private boolean hasInsertSimCard() {
        boolean zHasIccCard = false;
        if (NotificationFeatureOption.getMtkGeminiSupport() || NotificationFeatureOption.getQcomGeminiSupport()) {
            boolean zIsSimInserted = isSimInserted(0);
            boolean zIsSimInserted2 = isSimInserted(1);
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "dulcard, and isSIM1Active = " + zIsSimInserted + ", isSIM2Active = " + zIsSimInserted2);
            if (zIsSimInserted || zIsSimInserted2) {
                zHasIccCard = true;
            }
        } else {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "SingleCard");
            try {
                zHasIccCard = ITelephony.Stub.asInterface(ServiceManager.getService("phone")).hasIccCard();
            } catch (RemoteException unused) {
                LogUtil.normal(LogUtil.TAG_COMMON, TAG, "RemoteException2");
            }
        }
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "isSIM1Insert = " + zHasIccCard);
        return zHasIccCard;
    }

    private boolean isSimInserted(int i) {
        if (this.mColorPhone == null) {
            this.mColorPhone = ColorOSTelephonyManager.getDefault(this.mContext);
        }
        boolean zHasIccCardGemini = this.mColorPhone.hasIccCardGemini(i);
        if (NotificationFeatureOption.isDebugMode) {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "isSimInserted(" + i + "), SimInserted=" + zHasIccCardGemini);
        }
        return zHasIccCardGemini;
    }

    private void intOnlyChargeFunction() {
        this.mOnlyChargeFunction = NotificationFeatureOption.isMtkPlatform() ? MTK_ONLY_CHARGE_FUNCTION : QCOM_ONLY_CHARGE_FUNCTION;
    }

    @Override // android.app.Service, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration configuration) {
        AlertDialog alertDialog;
        super.onConfigurationChanged(configuration);
        int i = configuration.uiMode & 48;
        if (i != this.mCurrentUiMode) {
            AlertDialog alertDialog2 = this.mUsbSelectDialog;
            if (alertDialog2 != null && alertDialog2.isShowing() && isUsbConnected()) {
                this.mUsbSelectDialog.dismiss();
                this.mUsbSelectDialog = null;
                showUsbDialog(true);
            }
            this.mCurrentUiMode = i;
        }
        if ((this.mScreenWidth != configuration.screenWidthDp || this.mScreenHeight != configuration.screenHeightDp) && (alertDialog = this.mUsbSelectDialog) != null && alertDialog.isShowing()) {
            if (DBG) {
                LogUtil.normal(LogUtil.TAG_COMMON, TAG, "onConfigurationChanged reShow usbSelectDialog force = " + this.mForce);
            }
            this.mUsbSelectDialog.dismiss();
            showUsbDialog(this.mForce);
        }
        initScreenSize(configuration);
    }

    private void initScreenSize(Configuration configuration) {
        this.mScreenWidth = configuration.screenWidthDp;
        this.mScreenHeight = configuration.screenHeightDp;
        if (DBG) {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "initScreenSize mScreenWdith * mScreenHeight :" + this.mScreenWidth + "*" + this.mScreenHeight);
        }
    }
}
