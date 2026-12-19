package com.coloros.systemui.statusbar.policy;

import android.app.ActivityManager;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemProperties;
import android.os.UserHandle;
import android.preference.PreferenceManager;
import android.telecom.TelecomManager;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.text.format.DateUtils;
import androidx.core.app.NotificationCompat;
import androidx.slice.compat.SliceProviderCompat;
import androidx.slice.core.SliceHints;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.plugins.DarkIconDispatcher;
import com.android.systemui.util.NotificationChannels;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.Util;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.common.observer.DevelopmentSettingsObserver;
import com.coloros.systemui.common.observer.IObserverListener;
import com.coloros.systemui.common.settingsvalue.CommonSettingsValueProxy;
import com.coloros.systemui.common.statusbar.feature.StatusBarFeatureOption;
import com.coloros.systemui.common.util.NotificationID;
import com.coloros.systemui.statusbar.helper.StatusBarHelper;
import com.coloros.systemui.statusbar.phone.StatusBarStatistic;
import com.coloros.systemui.statusbar.receiver.PackageRestartReceiver;
import com.coloros.systemui.statusbar.receiver.SystemPromptReceiver;
import com.coloros.systemui.statusbar.utils.AppStatusBarList;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
public class ColorSystemPromptController implements DarkIconDispatcher.DarkReceiver {
    private static final String ACTION_OPEN_RECORDER = "com.oppo.soundrecorder.open_recorder";
    private static final String ACTION_THIRDPART_BGRECORD_STATUSBAR_CLICK = "com.systemui.ACTION_THIRDPART_BGRECORD_STATUSBAR_CLICK";
    private static final String CALL_STATE = "call_state";
    private static final int DELAY_MILLIS = 2000;
    private static final int DELAY_MILLIS1 = 1000;
    private static final int DELAY_MILLIS2 = 200;
    private static final String EXTRA_RECORD_ACTION_PID = "android.media.EXTRA_RECORD_ACTION_PID";
    private static final int HIGHLIGHT_MODE_INCALL = 2;
    private static final int HIGHLIGHT_MODE_INCALL_RECORD = 1;
    private static final int HIGHLIGHT_MODE_NORMAL = 0;
    private static final int HIGHLIGHT_MODE_PAYMENT_DETECT_CODE = 32;
    private static final int HIGHLIGHT_MODE_RECORDER = 8;
    private static final int HIGHLIGHT_MODE_ROOT = 16;
    private static final int HIGHLIGHT_MODE_THIRD_RECORDER = 4;
    private static final String INCALLSCREEN_CLASS_NAME = "com.android.incallui.OppoInCallActivity";
    private static final String INCALL_SCREEN_FORGROUND = "incall_screen_forground";
    private static final String INCALL_SCREEN_NAME_TAG = "incall_screen_name_tag";
    private static final String KEY_CALL_START_TIME = "call_start_time";
    private static final String KEY_CALL_VIDEO_CALL = "video_call";
    private static final String KEY_ERROR_CODE = "errMsg";
    private static final String KEY_RECORDER_STATUS = "recorder_status_for_statebar";
    private static final String KEY_RECORDER_TIME = "recorder_time_for_statebar";
    private static final String PACKAGE_INCALLSCREEN = "com.android.incallui";
    private static final int PROMOPT_TYPE_ICON_MODE = 1;
    private static final int RECORDER_PAUSE = 2;
    private static final int RECORDER_RECORDING = 1;
    private static final int RECORDER_STOP = 0;
    private static final String SERVICE_CENTER_NUMBER = "4001666888";
    private static final String TAG = "ColorSystemPromptController";
    private static final int TYPE_CALL = 2;
    private static final int TYPE_RECORD = 1;
    private static boolean sLastPromptIconVisible = false;
    private static int sMode;
    private IconVisibleChange mCallback;
    private Context mContext;
    private NotificationManager mNotificationManager;
    private String mRecordName;
    private int mRecordPid;
    private String mRecordPkgName;
    private int mRecordUid;
    private Handler mHandler = new Handler(Looper.getMainLooper());
    private boolean mInCallScreen = false;
    private boolean mPhoneStateIdle = true;
    private String mInCallScreenClassName = INCALLSCREEN_CLASS_NAME;
    private boolean mInCallScreenFromBroadcast = false;
    private int mTint = -1;
    private Runnable mIncallStateChangedRunning = new Runnable() { // from class: com.coloros.systemui.statusbar.policy.ColorSystemPromptController.1
        @Override // java.lang.Runnable
        public void run() {
            ColorSystemPromptController.this.changeInCallState();
        }
    };
    private Runnable mUpdateStateRunning = new Runnable() { // from class: com.coloros.systemui.statusbar.policy.ColorSystemPromptController.2
        @Override // java.lang.Runnable
        public void run() {
            if (ColorSystemPromptController.this.mThirdPartRecording) {
                String currentTopAppPackageName = Util.getCurrentTopAppPackageName();
                LogUtil.normal(LogUtil.TAG_STATUSBAR, ColorSystemPromptController.TAG, "third party recoder highlight---currentTopApp = " + currentTopAppPackageName + " mRecordPkgName = " + ColorSystemPromptController.this.mRecordPkgName);
                if (ColorSystemPromptController.this.mRecordPkgName == null || !ColorSystemPromptController.this.mRecordPkgName.equals(currentTopAppPackageName)) {
                    ColorSystemPromptController.this.setThirdRecorderMode(true);
                } else {
                    ColorSystemPromptController.this.setThirdRecorderMode(false);
                }
            }
        }
    };
    private int mRecorderStatus = 0;
    private boolean mThirdPartRecording = false;
    private ArrayList<String> mExcludeApplist = new ArrayList<>();
    private final PackageRestartReceiver mPackageRestartReceiver = new PackageRestartReceiver() { // from class: com.coloros.systemui.statusbar.policy.ColorSystemPromptController.3
        @Override // com.coloros.systemui.common.receiver.AbstractReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (action.equals("android.intent.action.PACKAGE_RESTARTED")) {
                String dataString = intent.getDataString();
                LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "receive action:" + action + ", package:" + dataString);
                if (dataString == null || !dataString.contains("com.coloros.soundrecorder")) {
                    return;
                }
                ColorSystemPromptController.this.setRecorderMode(false);
            }
        }
    };
    private final SystemPromptReceiver mSystemPromptReceiver = new SystemPromptReceiver() { // from class: com.coloros.systemui.statusbar.policy.ColorSystemPromptController.4
        @Override // com.coloros.systemui.common.receiver.AbstractReceiver
        public void onReceive(Context context, Intent intent) {
            boolean z;
            String action = intent.getAction();
            LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "receive action: " + action);
            switch (action) {
                case "com.oppo.recorder":
                    int intExtra = intent.getIntExtra(ColorSystemPromptController.KEY_RECORDER_STATUS, 0);
                    long longExtra = intent.getLongExtra(ColorSystemPromptController.KEY_RECORDER_TIME, 0L);
                    LogUtil.internal(LogUtil.TAG_STATUSBAR, this.TAG, "receive ACTION_STATUS_BAR_RECORDER recorderStatus=" + intExtra + ", recordTime=" + longExtra);
                    ColorSystemPromptController.this.setRecorderStatus(intExtra);
                    break;
                case "android.intent.action.PHONE_STATE":
                    String stringExtra = intent.getStringExtra("state");
                    LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "receive ACTION_PHONE_STATE_CHANGED state:" + stringExtra);
                    if (TelephonyManager.EXTRA_STATE_IDLE.equals(stringExtra)) {
                        ColorSystemPromptController.this.mHandler.removeCallbacks(ColorSystemPromptController.this.mIncallStateChangedRunning);
                        ColorSystemPromptController.this.setInCallMode(false);
                        ColorSystemPromptController.this.mInCallScreen = true;
                        ColorSystemPromptController.this.mPhoneStateIdle = true;
                        break;
                    } else {
                        ColorSystemPromptController.this.mPhoneStateIdle = false;
                        break;
                    }
                    break;
                case "com.oppo.incallscreen.state":
                    if (ColorSystemPromptController.this.mHandler != null) {
                        ColorSystemPromptController.this.mInCallScreenFromBroadcast = intent.getBooleanExtra(ColorSystemPromptController.INCALL_SCREEN_FORGROUND, true);
                        ColorSystemPromptController.this.mInCallScreenClassName = intent.getStringExtra(ColorSystemPromptController.INCALL_SCREEN_NAME_TAG);
                        long longExtra2 = intent.getLongExtra(ColorSystemPromptController.KEY_CALL_START_TIME, -1L);
                        boolean booleanExtra = intent.getBooleanExtra("video_call", false);
                        int intExtra2 = intent.getIntExtra(ColorSystemPromptController.CALL_STATE, -1);
                        LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "receive ACTION_INCALLSCREEN_STATE_CHANGED mInCallScreenFromBroadcast= " + ColorSystemPromptController.this.mInCallScreenFromBroadcast + ", mInCallScreenClassName = " + ColorSystemPromptController.this.mInCallScreenClassName + ", phoneCallStartTime=" + longExtra2 + ", isVideoCall=" + booleanExtra + ", callState = " + intExtra2);
                        ColorSystemPromptController.this.mHandler.removeCallbacks(ColorSystemPromptController.this.mIncallStateChangedRunning);
                        ColorSystemPromptController.this.mHandler.postDelayed(ColorSystemPromptController.this.mIncallStateChangedRunning, 200L);
                        break;
                    }
                    break;
                case "android.media.ACTION_AUDIO_RECORD_START":
                    LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "Receive ACTION_AUDIO_RECORD_START!");
                    ColorSystemPromptController.this.updateMode(intent.getIntExtra(ColorSystemPromptController.EXTRA_RECORD_ACTION_PID, 0));
                    break;
                case "android.media.ACTION_AUDIO_RECORD_STOP":
                    LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "Receive ACTION_AUDIO_RECORD_STOP!");
                    ColorSystemPromptController.this.mThirdPartRecording = false;
                    ColorSystemPromptController.this.setThirdRecorderMode(false);
                    break;
                case "android.intent.action.ACTION_ERR_CODE":
                case "android.intent.action.ACTION_HAVE_ERR_CODE":
                    String stringExtra2 = intent.getStringExtra(ColorSystemPromptController.KEY_ERROR_CODE);
                    z = (stringExtra2 == null || "-1".equals(stringExtra2)) ? false : true;
                    LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "receive ACTION_HAVE_ERR_CODE errorMsg = " + stringExtra2);
                    ColorSystemPromptController.this.setErrorCodeMode(z, stringExtra2);
                    break;
                case "android.intent.action.BOOT_COMPLETED":
                    boolean z2 = PreferenceManager.getDefaultSharedPreferences(ColorSystemPromptController.this.mContext).getBoolean("close_developer_reboot", false);
                    z = CommonSettingsValueProxy.getDevelopmentSettingsState(ColorSystemPromptController.this.mContext) != 0;
                    LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "boot completed!!! " + z + "  " + z2);
                    if (z && z2) {
                        ColorSystemPromptController.this.closeDeveloperMode();
                        break;
                    }
                    break;
                case "android.intent.action.USER_SWITCHED":
                    ColorSystemPromptController.this.clearPromptMode();
                    ColorSystemPromptController.this.mThirdPartRecording = false;
                    break;
            }
        }
    };

    public interface IconVisibleChange {
        boolean isTouch(int i, int i2);

        void updateIcon(int i, boolean z);
    }

    private int getIconTintResId(int i, int i2) {
        if (i == 1) {
            return i2 == -1 ? R.drawable.stat_highlight_record_light : R.drawable.stat_highlight_record_dark;
        }
        if (i != 2) {
            return 0;
        }
        return i2 == -1 ? R.drawable.stat_highlight_call_light : R.drawable.stat_highlight_call_dark;
    }

    public ColorSystemPromptController(Context context) {
        this.mContext = context;
        this.mNotificationManager = (NotificationManager) this.mContext.getSystemService("notification");
        initRecordExcludeAppList();
        if (!RealmeFeatureOption.isRealme()) {
            initDeveloperMode();
        }
        initErrorCodeMode();
        this.mPackageRestartReceiver.register(this.mContext, UserHandle.ALL, null);
        this.mSystemPromptReceiver.register(this.mContext, UserHandle.ALL, null);
        ((DarkIconDispatcher) Dependency.get(DarkIconDispatcher.class)).addDarkReceiver(this);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setInCallMode(boolean z) {
        if (z) {
            addPromptMode(2, 1);
        } else {
            removePromptMode(2, 1);
        }
    }

    public boolean isInCallMode() {
        return (sMode & 2) != 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void changeInCallState() {
        boolean zIsActivityAtTop = Util.isActivityAtTop(this.mInCallScreenClassName, this.mContext);
        this.mInCallScreen = this.mInCallScreenFromBroadcast || zIsActivityAtTop;
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "changeInCallState() mInCallScreenFromBroadcast = " + this.mInCallScreenFromBroadcast + ", inCallScreenFromTopStack = " + zIsActivityAtTop + ", mInCallScreen = " + this.mInCallScreen + ", mPhoneStateIdle=" + this.mPhoneStateIdle);
        if (!this.mInCallScreen) {
            if (this.mPhoneStateIdle) {
                return;
            }
            setInCallMode(true);
            return;
        }
        setInCallMode(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setRecorderMode(boolean z) {
        if (z) {
            addPromptMode(8, 1);
        } else {
            removePromptMode(8, 1);
        }
    }

    private boolean isRecorderMode() {
        return (sMode & 8) != 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setRecorderStatus(int i) {
        this.mRecorderStatus = i;
        int i2 = this.mRecorderStatus;
        if (i2 == 0) {
            setRecorderMode(false);
            return;
        }
        if (i2 == 1 && this.mPhoneStateIdle) {
            setRecorderMode(true);
        } else if (this.mRecorderStatus == 2) {
            setRecorderMode(false);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setThirdRecorderMode(boolean z) {
        if (z && !StatusBarFeatureOption.isCtaSupport()) {
            addPromptMode(4, 1);
        } else {
            removePromptMode(4, 1);
        }
    }

    private boolean isThirdRecorderMode() {
        return (sMode & 4) != 0;
    }

    public void checkThirdPartRecord() {
        this.mHandler.removeCallbacks(this.mUpdateStateRunning);
        this.mHandler.postDelayed(this.mUpdateStateRunning, 2000L);
    }

    private void initErrorCodeMode() {
        String str = SystemProperties.get("persist.sys.errmsg", "-1");
        if ("-1".equals(str)) {
            setErrorCodeMode(false, str);
        } else {
            setErrorCodeMode(true, str);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setErrorCodeMode(boolean z, String str) {
        if (z) {
            PendingIntent service = PendingIntent.getService(this.mContext, 0, new Intent("android.intent.action.DIAL", Uri.parse("tel:4001666888")), 0);
            String string = this.mContext.getString(R.string.status_bar_has_error_code_hint);
            Object[] objArr = new Object[1];
            if (str == null) {
                str = "";
            }
            objArr[0] = str;
            sendNotification(service, R.drawable.stat_notification_developer, String.format(string, objArr), this.mContext.getString(R.string.highlight_click_call_center), NotificationID.NOTIFICATION_ID_ERROR_MODE, true);
            return;
        }
        this.mNotificationManager.cancel(NotificationID.NOTIFICATION_ID_ERROR_MODE);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateMode(int i) {
        PackageManager packageManager = this.mContext.getPackageManager();
        for (ActivityManager.RunningAppProcessInfo runningAppProcessInfo : ((ActivityManager) this.mContext.getSystemService(SliceHints.HINT_ACTIVITY)).getRunningAppProcesses()) {
            try {
                if (runningAppProcessInfo.pid == i) {
                    CharSequence applicationLabel = packageManager.getApplicationLabel(packageManager.getApplicationInfo(runningAppProcessInfo.processName, 128));
                    this.mRecordPid = runningAppProcessInfo.pid;
                    this.mRecordPkgName = runningAppProcessInfo.processName;
                    this.mRecordUid = runningAppProcessInfo.uid;
                    this.mRecordName = applicationLabel.toString();
                    String currentTopAppPackageName = Util.getCurrentTopAppPackageName();
                    LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "PID: " + runningAppProcessInfo.pid + " ProcessName: " + runningAppProcessInfo.processName + " Label: " + applicationLabel.toString() + " UID:" + runningAppProcessInfo.uid + " currentTopApp: " + currentTopAppPackageName);
                    if (isExcludeApp(this.mContext, runningAppProcessInfo.processName) || isSystemApp(runningAppProcessInfo.processName) || !this.mPhoneStateIdle) {
                        return;
                    }
                    this.mThirdPartRecording = true;
                    if (!currentTopAppPackageName.equals(this.mRecordPkgName)) {
                        this.mHandler.postDelayed(this.mUpdateStateRunning, 2000L);
                    }
                } else {
                    continue;
                }
            } catch (Exception e) {
                LogUtil.wraning(LogUtil.TAG_STATUSBAR, TAG, "Error>> :" + e.toString());
            }
        }
    }

    private boolean isExcludeApp(Context context, String str) {
        return this.mExcludeApplist.contains(str) || isInputMethodApp(context, str);
    }

    private boolean isSystemApp(String str) throws PackageManager.NameNotFoundException {
        return this.mContext.getPackageManager().getApplicationInfo(str, 0).isSystemApp();
    }

    private void initRecordExcludeAppList() {
        this.mExcludeApplist.addAll(AppStatusBarList.getBgExcludeAppList());
    }

    private boolean isDisableCallRecordHighlight(String str) {
        return str.equals("com.android.incallui") && StatusBarFeatureOption.isDisableCallRecordHighlight();
    }

    private boolean isInputMethodApp(Context context, String str) {
        try {
            ServiceInfo[] serviceInfoArr = context.getPackageManager().getPackageInfo(str, 4).services;
            if (serviceInfoArr == null) {
                return false;
            }
            for (ServiceInfo serviceInfo : serviceInfoArr) {
                if (serviceInfo.permission != null && serviceInfo.permission.equals("android.permission.BIND_INPUT_METHOD")) {
                    return true;
                }
            }
            return false;
        } catch (PackageManager.NameNotFoundException e) {
            LogUtil.wraning(LogUtil.TAG_STATUSBAR, TAG, "Error; " + e.toString());
            return false;
        } catch (Exception e2) {
            LogUtil.wraning(LogUtil.TAG_STATUSBAR, TAG, "Error; " + e2.toString());
            return false;
        }
    }

    private int getProcessPid(String str) {
        if (str == null) {
            return -1;
        }
        for (ActivityManager.RunningAppProcessInfo runningAppProcessInfo : ((ActivityManager) this.mContext.getSystemService(SliceHints.HINT_ACTIVITY)).getRunningAppProcesses()) {
            if (str.equals(runningAppProcessInfo.processName)) {
                return runningAppProcessInfo.pid;
            }
        }
        return -1;
    }

    private void initDeveloperMode() {
        if (StatusBarFeatureOption.isHighlightNoDeveloper()) {
            return;
        }
        DevelopmentSettingsObserver.getInstance().addListener(new IObserverListener() { // from class: com.coloros.systemui.statusbar.policy.-$$Lambda$ColorSystemPromptController$fdaYXYWmEp2MWpgpog2SXquSb9k
            @Override // com.coloros.systemui.common.observer.IObserverListener
            public final void onChange(boolean z) {
                this.f$0.lambda$initDeveloperMode$0$ColorSystemPromptController(z);
            }
        });
        updateDeveloperMode();
    }

    public /* synthetic */ void lambda$initDeveloperMode$0$ColorSystemPromptController(boolean z) {
        updateDeveloperMode();
    }

    private void updateDeveloperMode() {
        if (FeatureOption.isOppoVersionExp()) {
            return;
        }
        if (DevelopmentSettingsObserver.getInstance().isDevelopmentSettingsEnabled()) {
            sendNotification(PendingIntent.getService(this.mContext, 0, new Intent("com.oppo.action_dissable_development"), 0), R.drawable.stat_notification_developer, this.mContext.getString(R.string.developer_notification_title), this.mContext.getString(R.string.developer_notification_content), NotificationID.NOTIFICATION_ID_DEVELOPER_MODE, false);
        } else {
            this.mNotificationManager.cancel(NotificationID.NOTIFICATION_ID_DEVELOPER_MODE);
        }
    }

    private void sendNotification(PendingIntent pendingIntent, int i, String str, String str2, int i2, boolean z) {
        Notification.Builder ongoing = new Notification.Builder(this.mContext, NotificationChannels.GENERAL).setSmallIcon(i).setContentTitle(str).setShowWhen(true).setVisibility(1).setCategory(NotificationCompat.CATEGORY_SYSTEM).setContentIntent(pendingIntent).setOngoing(z);
        if (!TextUtils.isEmpty(str2)) {
            ongoing.setContentText(str2);
        }
        this.mNotificationManager.notify(null, i2, ongoing.build());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void closeDeveloperMode() {
        Intent explicitIntent = Util.getExplicitIntent(this.mContext, new Intent("com.oppo.action_dissable_development"));
        if (explicitIntent != null) {
            this.mContext.startService(explicitIntent);
        }
    }

    public static boolean isPromptMode() {
        return (sMode | 0) != 0 || isHighlightMode();
    }

    public void addCabllback(IconVisibleChange iconVisibleChange) {
        this.mCallback = iconVisibleChange;
    }

    public void addPromptMode(int i, int i2) {
        int i3 = sMode;
        sMode = i3 | i;
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "addPromptMode() oldMode=" + Integer.toHexString(i3) + ", mode=" + Integer.toHexString(i) + ", sMode=" + Integer.toHexString(sMode));
        onModeChanged(i3, sMode, i2);
    }

    public int getHighLightMode() {
        return sMode;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clearPromptMode() {
        sMode = 0;
        updatePromptIcon();
    }

    private void removePromptMode(int i, int i2) {
        int i3 = sMode;
        if ((i3 & i) != 0) {
            sMode = ~((~i3) | i);
        }
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "removePromptMode() oldMode:" + Integer.toHexString(i3) + ", mode:" + Integer.toHexString(i) + ", sMode:" + Integer.toHexString(sMode));
        onModeChanged(i3, sMode, i2);
    }

    private void onModeChanged(int i, int i2, int i3) {
        if (i != i2 && 1 == i3) {
            updatePromptIcon();
        }
    }

    /* JADX WARN: Code duplicated, block: B:17:0x0044  */
    /* JADX WARN: Code duplicated, block: B:20:0x0070  */
    /* JADX WARN: Code duplicated, block: B:23:0x0083  */
    /* JADX WARN: Code duplicated, block: B:25:? A[RETURN, SYNTHETIC] */
    public void updatePromptIcon() {
        boolean z;
        int i;
        int iconTintResId;
        boolean z2;
        IconVisibleChange iconVisibleChange;
        if (isInCallMode()) {
            iconTintResId = getIconTintResId(2, this.mTint);
        } else {
            if (isThirdRecorderMode() || isRecorderMode()) {
                iconTintResId = getIconTintResId(1, this.mTint);
            } else {
                z = false;
                i = 0;
            }
            if (z || ((StatusBarHelper) ColorOSSystemUiManager.getInstance().getComponent(StatusBarHelper.class)).isIsHeadsUp()) {
                z2 = false;
            } else {
                z2 = true;
            }
            StringBuilder sb = new StringBuilder();
            sb.append("updatePromptIcon: sLastPromptIconVisible = ");
            sb.append(sLastPromptIconVisible);
            sb.append(",visible = ");
            sb.append(z2);
            sb.append(",sMode = ");
            sb.append(sMode);
            sb.append(",mCallback = ");
            sb.append(this.mCallback == null);
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, sb.toString());
            iconVisibleChange = this.mCallback;
            if (iconVisibleChange != null) {
                iconVisibleChange.updateIcon(i, z2);
            }
        }
        i = iconTintResId;
        z = true;
        if (z) {
            z2 = false;
        } else {
            z2 = false;
        }
        StringBuilder sb2 = new StringBuilder();
        sb2.append("updatePromptIcon: sLastPromptIconVisible = ");
        sb2.append(sLastPromptIconVisible);
        sb2.append(",visible = ");
        sb2.append(z2);
        sb2.append(",sMode = ");
        sb2.append(sMode);
        sb2.append(",mCallback = ");
        sb2.append(this.mCallback == null);
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, sb2.toString());
        iconVisibleChange = this.mCallback;
        if (iconVisibleChange != null) {
            iconVisibleChange.updateIcon(i, z2);
        }
    }

    private static String getFormatTime(long j) {
        return DateUtils.formatElapsedTime(j / ((long) 1000));
    }

    public void onConfigurationChanged() {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "onConfigurationChanged() sMode=" + Integer.toHexString(sMode) + ", ");
        updatePromptIcon();
    }

    public boolean handleClick(float f) {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "handleClick: x = " + f + ",mode= " + getHighLightMode());
        IconVisibleChange iconVisibleChange = this.mCallback;
        if (iconVisibleChange != null && iconVisibleChange.isTouch((int) f, 0)) {
            if (isInCallMode() && !this.mInCallScreen) {
                returnToInCallScreen();
                Context context = this.mContext;
                StatusBarStatistic.collectStatusBarClickEvent(context, StatusBarStatistic.CLICK_STATUS_BAR_ID, StatusBarStatistic.TYPE_INCALL_MODE, Util.getCurrentTopActivityNameInActivityStack(context));
                return true;
            }
            if (isRecorderMode()) {
                backToRecorder();
                Context context2 = this.mContext;
                StatusBarStatistic.collectStatusBarClickEvent(context2, StatusBarStatistic.CLICK_STATUS_BAR_ID, StatusBarStatistic.TYPE_RECORDER_MODE, Util.getCurrentTopActivityNameInActivityStack(context2));
                return true;
            }
            if (isThirdRecorderMode()) {
                if (this.mThirdPartRecording) {
                    Intent intent = new Intent(ACTION_THIRDPART_BGRECORD_STATUSBAR_CLICK);
                    intent.putExtra(SliceProviderCompat.EXTRA_UID, this.mRecordUid);
                    intent.putExtra(SliceProviderCompat.EXTRA_PID, this.mRecordPid);
                    intent.putExtra("name", this.mRecordName);
                    intent.putExtra("packagename", this.mRecordPkgName);
                    intent.setPackage("com.coloros.securitypermission");
                    this.mContext.sendBroadcast(intent);
                }
                Context context3 = this.mContext;
                StatusBarStatistic.collectStatusBarClickEvent(context3, StatusBarStatistic.CLICK_STATUS_BAR_ID, StatusBarStatistic.TYPE_THIRD_RECORDER_MODE, Util.getCurrentTopActivityNameInActivityStack(context3));
                return true;
            }
        }
        return false;
    }

    private void returnToInCallScreen() {
        try {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "returnToInCallScreen");
            TelecomManager telecomManager = (TelecomManager) this.mContext.getSystemService("telecom");
            if (telecomManager != null) {
                telecomManager.showInCallScreen(false);
            }
        } catch (SecurityException e) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "showInCallScreen failed e=" + e);
        }
    }

    private void backToRecorder() {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "backToRecorder");
        setRecorderMode(false);
        Intent intent = new Intent(ACTION_OPEN_RECORDER);
        intent.setFlags(268435456);
        try {
            ((ActivityStarter) Dependency.get(ActivityStarter.class)).startActivity(intent, true);
        } catch (Exception e) {
            LogUtil.wraning(LogUtil.TAG_STATUSBAR, TAG, "start Recorder failed " + e);
        }
    }

    public static boolean isHighlightMode() {
        return (sMode | 0) != 0;
    }

    private boolean isRootMode() {
        return (sMode & 16) != 0;
    }

    private boolean isPaymentDetectMode() {
        return (sMode & 32) != 0;
    }

    @Override // com.android.systemui.plugins.DarkIconDispatcher.DarkReceiver
    public void onDarkChanged(Rect rect, float f, int i) {
        this.mTint = i;
        updatePromptIcon();
    }
}
