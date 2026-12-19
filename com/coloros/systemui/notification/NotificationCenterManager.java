package com.coloros.systemui.notification;

import android.app.ActivityManager;
import android.app.INotificationManager;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.OppoActivityManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.os.Handler;
import android.os.RemoteException;
import android.provider.Settings;
import android.service.notification.StatusBarNotification;
import android.util.Log;
import com.android.systemui.Dependency;
import com.android.systemui.statusbar.notification.NotificationEntryManager;
import com.android.systemui.statusbar.phone.StatusBar;
import com.android.systemui.statusbar.policy.HeadsUpManager;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.manager.HelperExtManager;
import com.coloros.common.thread.ThreadManager;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.helper.NotificationStateHelper;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.notification.aon.AonHelper;
import com.coloros.systemui.notification.extend.NotificationPanelViewExt;
import com.coloros.systemui.notification.extend.NotificationStackScrollLayoutExt;
import com.coloros.systemui.notification.extend.PowerUIExt;
import com.coloros.systemui.notification.helper.DanmakuHelper;
import com.coloros.systemui.notification.helper.DndAlertHelper;
import com.coloros.systemui.notification.helper.EnvelopeHelper;
import com.coloros.systemui.notification.helper.FullScreenBannerHelper;
import com.coloros.systemui.notification.helper.HeadsUpHelper;
import com.coloros.systemui.notification.helper.Helper;
import com.coloros.systemui.notification.helper.KeyguardHelper;
import com.coloros.systemui.notification.helper.LowBatteryWarningDelayHelper;
import com.coloros.systemui.notification.helper.NotificationCenterHelper;
import com.coloros.systemui.notification.helper.NotificationStowHelper;
import com.coloros.systemui.notification.helper.OtgHelper;
import com.coloros.systemui.notification.helper.PanelPullHelper;
import com.coloros.systemui.notification.helper.PrivacyHelper;
import com.coloros.systemui.notification.helper.RepairerModeAlertHelper;
import com.coloros.systemui.notification.helper.SmallAppHelper;
import com.coloros.systemui.notification.helper.SmartDriverHelper;
import com.coloros.systemui.notification.helper.SoundHelper;
import com.coloros.systemui.notification.helper.SuperPowerNotificationHelper;
import com.coloros.systemui.notification.helper.WakeupScreenHelper;
import com.coloros.systemui.notification.util.NotificationConstants;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationCenterManager extends HelperExtManager {
    private static final int INIT_POLICY_DELAY_TIME = 5000;
    public static final String NOTIFICATION_TAG = "Notification_";
    private static final String TAG = "Notification_NotificationCenterManager";
    private static final NotificationCenterManager mNotificationCenterManager = new NotificationCenterManager();
    private Context mContext;
    private Handler mHandler;
    private HeadsUpManager mHeadsUpManager;
    private INotificationManager mINM;
    private NotificationEntryManager mNotificationEntryManager;
    private OppoActivityManager mOppoActivityManager;
    private PackageManager mPackageManager;
    private StatusBar mStatusBar;
    private boolean mHasSetNotificationAssistant = false;
    private float mFontScale = 1.0f;
    private HashMap<String, Integer> mSaveChannelImportanceMap = new HashMap<>();
    private final BroadcastReceiver mIntentReceiver = new AnonymousClass2();

    public static NotificationCenterManager getInstance() {
        return mNotificationCenterManager;
    }

    private NotificationCenterManager() {
    }

    public void init(Context context, Handler handler, StatusBar statusBar) {
        this.mHandler = handler;
        this.mContext = context.getApplicationContext();
        this.mStatusBar = statusBar;
        this.mPackageManager = this.mContext.getPackageManager();
        this.mINM = NotificationManager.getService();
        this.mOppoActivityManager = new OppoActivityManager();
        initHelpers();
        this.mHeadsUpManager = (HeadsUpManager) this.mStatusBar.getComponent(HeadsUpManager.class);
        this.mNotificationEntryManager = (NotificationEntryManager) Dependency.get(NotificationEntryManager.class);
        initHelpers(this.mHandler);
        initNotificationPolicy(this.mContext);
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.intent.action.USER_SWITCHED");
        this.mContext.registerReceiver(this.mIntentReceiver, intentFilter, null, handler);
        NotificationStateHelper.getInstance().init(this.mNotificationEntryManager);
        initNotificationAssistant();
    }

    private void initHelpers() {
        addHelper(HeadsUpHelper.class, new HeadsUpHelper(this.mContext, mNotificationCenterManager));
        addHelper(KeyguardHelper.class, new KeyguardHelper(this.mContext, mNotificationCenterManager));
        addHelper(PanelPullHelper.class, new PanelPullHelper(this.mContext, mNotificationCenterManager));
        addHelper(SmartDriverHelper.class, new SmartDriverHelper(this.mContext, mNotificationCenterManager));
        addHelper(SoundHelper.class, new SoundHelper(this.mContext, mNotificationCenterManager));
        addHelper(WakeupScreenHelper.class, new WakeupScreenHelper(this.mContext, mNotificationCenterManager));
        addHelper(OtgHelper.class, new OtgHelper(this.mContext, mNotificationCenterManager));
        addHelper(SmallAppHelper.class, new SmallAppHelper(this.mContext, mNotificationCenterManager));
        addHelper(PrivacyHelper.class, new PrivacyHelper(this.mContext, mNotificationCenterManager));
        addHelper(EnvelopeHelper.class, new EnvelopeHelper(this.mContext, mNotificationCenterManager));
        addHelper(FullScreenBannerHelper.class, new FullScreenBannerHelper(this.mContext, mNotificationCenterManager));
        addHelper(NotificationCenterHelper.class, new NotificationCenterHelper(this.mContext, mNotificationCenterManager));
        addHelper(DndAlertHelper.class, new DndAlertHelper(this.mContext, mNotificationCenterManager));
        addHelper(SuperPowerNotificationHelper.class, new SuperPowerNotificationHelper(this.mContext, mNotificationCenterManager));
        addHelper(LowBatteryWarningDelayHelper.class, new LowBatteryWarningDelayHelper(this.mContext, mNotificationCenterManager));
        addHelper(AonHelper.class, new AonHelper(this.mContext, mNotificationCenterManager));
        addHelper(RepairerModeAlertHelper.class, new RepairerModeAlertHelper(this.mContext, mNotificationCenterManager));
        addHelper(DanmakuHelper.class, new DanmakuHelper(this.mContext, mNotificationCenterManager));
        addHelper(NotificationStowHelper.class, new NotificationStowHelper(this.mContext, mNotificationCenterManager));
    }

    public void initExt(Context context) {
        addExt(NotificationPanelViewExt.class, new NotificationPanelViewExt(context));
        addExt(NotificationStackScrollLayoutExt.class, new NotificationStackScrollLayoutExt(context));
        addExt(PowerUIExt.class, new PowerUIExt(context));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initNotificationPolicy(Context context) {
        if (MultiUserContentHelper.getSecureIntValue(context, NotificationConstants.COLOR_NOTIFICATION_INIT_POLICY, 0) == 0) {
            NotificationManager notificationManager = (NotificationManager) context.getSystemService("notification");
            NotificationManager.Policy notificationPolicy = notificationManager.getNotificationPolicy();
            if (notificationPolicy != null) {
                notificationManager.setNotificationPolicy(new NotificationManager.Policy(notificationPolicy.priorityCategories & (-17), notificationPolicy.priorityCallSenders, notificationPolicy.priorityMessageSenders, notificationPolicy.suppressedVisualEffects & (-257), notificationPolicy.state));
                MultiUserContentHelper.setSecureIntValue(context, NotificationConstants.COLOR_NOTIFICATION_INIT_POLICY, 1);
            }
            Settings.Secure.putInt(context.getContentResolver(), "show_notification_snooze", 1);
            if (((EnvelopeHelper) getInstance().getHelper(EnvelopeHelper.class)).isUpgradeFromOldVersion(context)) {
                ((EnvelopeHelper) getInstance().getHelper(EnvelopeHelper.class)).restoreEnvelopeCount(context);
            }
        }
    }

    public StatusBar getStatusBar() {
        return this.mStatusBar;
    }

    private void initHelpers(Handler handler) {
        for (Map.Entry<Class<?>, Object> entry : getHelpers().entrySet()) {
            if (entry != null && entry.getValue() != null) {
                ((Helper) entry.getValue()).initHelper(handler);
            }
        }
    }

    public NotificationEntryManager getNotificationEntryManager() {
        return this.mNotificationEntryManager;
    }

    public HeadsUpManager getHeadsUpManager() {
        return this.mHeadsUpManager;
    }

    public INotificationManager getNotificationManager() {
        return this.mINM;
    }

    public void registerEnvelopeFilter(Context context) {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(EnvelopeHelper.ENVELOPE_NOTIFICATION);
        intentFilter.addAction(EnvelopeHelper.CANCEL_ENVELOPE);
        context.registerReceiver(new BroadcastReceiver() { // from class: com.coloros.systemui.notification.NotificationCenterManager.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context2, Intent intent) {
                int intExtra = intent.getIntExtra(EnvelopeHelper.ENVELOPE_CATEGORY, 0);
                int intExtra2 = intent.getIntExtra(EnvelopeHelper.ENVELOPE_RELATED_UID, 0);
                String action = intent.getAction();
                if (LogUtil.sNormal) {
                    Log.d(EnvelopeHelper.TAG, "onReceive category:" + intExtra + "  uid:" + intExtra2 + "  action:" + action);
                }
                if (EnvelopeHelper.ENVELOPE_NOTIFICATION.equals(action)) {
                    int intExtra3 = intent.getIntExtra(EnvelopeHelper.LOCK_SCREEN_VISIBILITY, 0);
                    ((EnvelopeHelper) NotificationCenterManager.getInstance().getHelper(EnvelopeHelper.class)).enqueueEnvelopeNotification(intExtra, (Notification) intent.getParcelableExtra(EnvelopeHelper.TRANSITIVE_ENVELOPE), intent.getStringExtra(EnvelopeHelper.RELATED_KEY), intExtra2, intExtra3);
                    return;
                }
                if (EnvelopeHelper.CANCEL_ENVELOPE.equals(action)) {
                    ((EnvelopeHelper) NotificationCenterManager.getInstance().getHelper(EnvelopeHelper.class)).cancelAllEnvelope(intExtra, intExtra2);
                }
            }
        }, intentFilter, "oppo.permission.OPPO_COMPONENT_SAFE", null);
    }

    public void setCustomNotificationAssistant() {
        this.mHasSetNotificationAssistant = true;
        if (FeatureOption.isOppoVersionExp() || FeatureOption.isCtsSupport()) {
            return;
        }
        try {
            this.mINM.setNotificationAssistantAccessGrantedForUser(new ComponentName(NotificationConstants.SYSAPP_PACKAGE, NotificationConstants.SYSAPP_ASSISTANT), ActivityManager.getCurrentUser(), true);
        } catch (RemoteException e) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Error calling assistant" + e.getMessage());
        }
    }

    public boolean hasSetNotificationAssistant() {
        return this.mHasSetNotificationAssistant;
    }

    private boolean isSmartNotificationEnabled() {
        return Settings.Secure.getIntForUser(this.mContext.getContentResolver(), NotificationConstants.SMART_NOTIFICATION_ENABLE, 0, -2) == 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initNotificationAssistant() {
        this.mHasSetNotificationAssistant = false;
        if (isSmartNotificationEnabled()) {
            setCustomNotificationAssistant();
        }
    }

    public Context getContext() {
        return this.mContext;
    }

    /* JADX INFO: renamed from: com.coloros.systemui.notification.NotificationCenterManager$2, reason: invalid class name */
    class AnonymousClass2 extends BroadcastReceiver {
        AnonymousClass2() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(final Context context, Intent intent) {
            if ("android.intent.action.USER_SWITCHED".equals(intent.getAction())) {
                ThreadManager.getInstance().postInThreadDelay(new Runnable() { // from class: com.coloros.systemui.notification.-$$Lambda$NotificationCenterManager$2$5TXc9w_yPgluWHILfX5AGIlghKk
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onReceive$0$NotificationCenterManager$2(context);
                    }
                }, 5000);
                NotificationCenterManager.this.initNotificationAssistant();
                ((HeadsUpHelper) NotificationCenterManager.this.getHelper(HeadsUpHelper.class)).initStatus();
                ((KeyguardHelper) NotificationCenterManager.this.getHelper(KeyguardHelper.class)).updateNotificationSettingsState();
                ((WakeupScreenHelper) NotificationCenterManager.this.getHelper(WakeupScreenHelper.class)).updateNotificationZenModeWakeupScreenState();
                ((DndAlertHelper) NotificationCenterManager.this.getHelper(DndAlertHelper.class)).initDndNotification();
                ((KeyguardHelper) NotificationCenterManager.this.getHelper(KeyguardHelper.class)).updateNotificationLockScreenState();
            }
        }

        public /* synthetic */ void lambda$onReceive$0$NotificationCenterManager$2(Context context) {
            NotificationCenterManager.this.initNotificationPolicy(context);
        }
    }

    public void handleAppForNotification(StatusBarNotification statusBarNotification) {
        String packageName = statusBarNotification.getPackageName();
        int uid = statusBarNotification.getUid();
        int initialPid = statusBarNotification.getInitialPid();
        if (LogUtil.sTrace) {
            LogUtil.trace(LogUtil.TAG_NOTIFICATION, TAG, "handleAppForNotification , uid: " + uid + " pid : " + initialPid, new Throwable());
        }
        try {
            this.mOppoActivityManager.handleAppForNotification(packageName, uid, initialPid);
        } catch (RemoteException e) {
            LogUtil.wraning(LogUtil.TAG_NOTIFICATION, TAG, "OppoActivityManager handleAppForNotification failed: " + e.getMessage());
        }
    }

    public HashMap<String, Integer> getSaveChannelImportanceMap() {
        return this.mSaveChannelImportanceMap;
    }

    public void onConfigChanged(Configuration configuration) {
        this.mFontScale = configuration.fontScale;
    }

    public float getFontScale() {
        return this.mFontScale;
    }
}
