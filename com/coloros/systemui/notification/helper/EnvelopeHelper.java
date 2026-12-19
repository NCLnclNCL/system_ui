package com.coloros.systemui.notification.helper;

import android.app.Notification;
import android.app.NotificationManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.UserHandle;
import android.text.TextUtils;
import android.view.NotificationHeaderView;
import android.view.View;
import android.widget.TextView;
import androidx.core.app.NotificationCompat;
import com.android.systemui.R;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.android.systemui.statusbar.phone.StatusBar;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.AppInfoUtil;
import com.coloros.common.util.FreeformUtil;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.ResourceUtil;
import com.coloros.systemui.aod.aodclock.constant.AodConstants;
import com.coloros.systemui.common.observer.AbstractObserver;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.envelope.AutoOpenNotificationHandler;
import com.coloros.systemui.notification.envelope.EnvelopeHandler;
import com.coloros.systemui.notification.envelope.QqEnvelopeHandler;
import com.coloros.systemui.notification.envelope.WeChatEnvelopeFieldList;
import com.coloros.systemui.notification.envelope.WeChatEnvelopeHandler;
import com.coloros.systemui.notification.envelope.proxy.EnvelopeSettingsValueProxy;
import com.coloros.systemui.notification.envelope.settings.EnvelopeAutoOpenObserver;
import com.coloros.systemui.notification.envelope.settings.EnvelopeEnableObserver;
import com.coloros.systemui.notification.envelope.settings.EnvelopeSoundObserver;
import com.coloros.systemui.notification.envelope.view.EnvelopeViewManager;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/* JADX INFO: loaded from: classes2.dex */
public class EnvelopeHelper extends Helper implements ListenerController<EnvelopeStateChangeCallback> {
    public static final int AUTO_CANCEL_TIME = 86400000;
    public static final String CANCEL_ENVELOPE = "com.android.systemui.envelope.cancel_envelope";
    public static final String DENSITY_CHANGED_ACTION = "oppo.intent.config.density.change";
    public static final int ENABLED = 1;
    public static final String ENVELOPE_CATEGORY = "envelope_category";
    public static final String ENVELOPE_COUNT_KEY = "envelope_count_key";
    public static final String ENVELOPE_NOTIFICATION = "com.android.systemui.envelope.envelope_notification";
    public static final String ENVELOPE_PRE_KEY = "envelope_pre_key";
    public static final String ENVELOPE_RELATED_UID = "envelope_related_uid";
    public static final String ENVELOPE_TAG = "envelope";
    private static final String[] LOCAL_LIST = {AodConstants.PACKAGE_NAME_MMS, AodConstants.PACKAGE_NAME_MM, AodConstants.PACKAGE_NAME_QQ, "com.sina.weibo", "com.twitter.android", "org.telegram.messenger", "com.whatsapp", "com.facebook.orca", "com.viber.voip", "com.imo.android.imoim", "jp.naver.line.android"};
    public static final String LOCK_SCREEN_VISIBILITY = "lock_screen_visibility";
    public static final int MULTI_USER_ID = 999;
    public static final int NONE_ENVELOPE = 0;
    public static final String NOTIFICATION_SOURCE = "notification_source";
    public static final int QQ_ENVELOPE = 2;
    public static final String RELATED_KEY = "related_key";
    public static final String SOURCE_FROM_QQ = "source_from_qq";
    public static final String SOURCE_FROM_WECHAT = "source_from_wechat";
    public static final String TAG = "Notification--EnvelopeHelper";
    public static final String TRANSITIVE_ENVELOPE = "transitive_envelope";
    public static final int USER_ID = 0;
    public static final int WECHAT_ENVELOPE = 1;
    public static final String WECHAT_GROUP_TAG = "@chatroom";
    public static final String WECHAT_USER = "Main_User";
    private static final int mBaseNotificationID = 20000;
    private AutoOpenNotificationHandler mAutoOpenNotificationHandler;
    private HashMap<String, UserEnvelopeRecord> mChildWeChatEnvelopeList;
    private HashMap<String, UserEnvelopeRecord> mCloneQqEnvelopeList;
    private HashMap<String, UserEnvelopeRecord> mCloneWeChatEnvelopeList;
    private int mEnvelopeAssistantStatus;
    private AbstractObserver mEnvelopeAutoOpenObserver;
    private EnvelopeHandler.CallBack mEnvelopeCallBack;
    private AbstractObserver mEnvelopeEnableObserver;
    private final Object mEnvelopeNotificationLock;
    private AbstractObserver mEnvelopeSoundObserver;
    private CopyOnWriteArrayList<EnvelopeStateChangeCallback> mEnvelopeStateChangeCallbackList;
    private EnvelopeViewManager mEnvelopeViewManager;
    private Handler mHandler;
    private int mIsAutoOpen;
    private QqEnvelopeHandler mQqEnvelopeHandler;
    private HashMap<String, UserEnvelopeRecord> mQqEnvelopeList;
    private int mSoundEnable;
    private List<String> mSplitScreenReplyList;
    private StatusBar mStatusBar;
    private WeChatEnvelopeHandler mWeChatEnvelopeHandler;
    private HashMap<String, UserEnvelopeRecord> mWeChatEnvelopeList;

    public interface EnvelopeStateChangeCallback {
        void onEnvelopeStateChanged(int i);
    }

    public EnvelopeHelper(Context context, NotificationCenterManager notificationCenterManager) {
        super(context, notificationCenterManager);
        this.mEnvelopeNotificationLock = new Object();
        this.mSplitScreenReplyList = new ArrayList(Arrays.asList(LOCAL_LIST));
        this.mWeChatEnvelopeList = new HashMap<>();
        this.mCloneWeChatEnvelopeList = new HashMap<>();
        this.mQqEnvelopeList = new HashMap<>();
        this.mCloneQqEnvelopeList = new HashMap<>();
        this.mChildWeChatEnvelopeList = new HashMap<>();
        this.mEnvelopeStateChangeCallbackList = new CopyOnWriteArrayList<>();
        this.mEnvelopeEnableObserver = new EnvelopeEnableObserver() { // from class: com.coloros.systemui.notification.helper.EnvelopeHelper.1
            @Override // com.coloros.systemui.common.observer.AbstractObserver
            public void onChange(boolean z) {
                if (EnvelopeHelper.this.mContext != null) {
                    EnvelopeHelper envelopeHelper = EnvelopeHelper.this;
                    envelopeHelper.mEnvelopeAssistantStatus = EnvelopeSettingsValueProxy.getEnvelopeAssistantEnable(envelopeHelper.mContext);
                }
                Iterator it = EnvelopeHelper.this.mEnvelopeStateChangeCallbackList.iterator();
                while (it.hasNext()) {
                    ((EnvelopeStateChangeCallback) it.next()).onEnvelopeStateChanged(EnvelopeHelper.this.mEnvelopeAssistantStatus);
                }
                if (EnvelopeHelper.this.mEnvelopeViewManager == null) {
                    return;
                }
                if (EnvelopeHelper.this.mEnvelopeAssistantStatus == 1) {
                    EnvelopeHelper.this.mEnvelopeViewManager.registerReceiver();
                } else if (EnvelopeHelper.this.mEnvelopeAssistantStatus == 0) {
                    EnvelopeHelper.this.mEnvelopeViewManager.unRegisterReceiver();
                }
            }
        };
        this.mEnvelopeAutoOpenObserver = new EnvelopeAutoOpenObserver() { // from class: com.coloros.systemui.notification.helper.EnvelopeHelper.2
            @Override // com.coloros.systemui.common.observer.AbstractObserver
            public void onChange(boolean z) {
                if (EnvelopeHelper.this.mContext != null) {
                    EnvelopeHelper envelopeHelper = EnvelopeHelper.this;
                    envelopeHelper.mIsAutoOpen = EnvelopeSettingsValueProxy.getEnvelopeAutoOpenEnable(envelopeHelper.mContext);
                }
            }
        };
        this.mEnvelopeSoundObserver = new EnvelopeSoundObserver() { // from class: com.coloros.systemui.notification.helper.EnvelopeHelper.3
            @Override // com.coloros.systemui.common.observer.AbstractObserver
            public void onChange(boolean z) {
                if (EnvelopeHelper.this.mContext != null) {
                    EnvelopeHelper envelopeHelper = EnvelopeHelper.this;
                    envelopeHelper.mSoundEnable = EnvelopeSettingsValueProxy.getEnvelopeNoticeSoundEnable(envelopeHelper.mContext);
                }
            }
        };
        this.mEnvelopeCallBack = new EnvelopeHandler.CallBack() { // from class: com.coloros.systemui.notification.helper.EnvelopeHelper.4
            @Override // com.coloros.systemui.notification.envelope.EnvelopeHandler.CallBack
            public void onScreenOff(Notification notification) {
                EnvelopeHelper.this.mAutoOpenNotificationHandler.onScreenOff(notification);
            }

            @Override // com.coloros.systemui.notification.envelope.EnvelopeHandler.CallBack
            public void onKeyguardStatus(Notification notification) {
                EnvelopeHelper.this.mAutoOpenNotificationHandler.onKeyguardStatus(notification);
            }

            @Override // com.coloros.systemui.notification.envelope.EnvelopeHandler.CallBack
            public void onShowHeadUpView(Notification notification, int i, int i2, boolean z, boolean z2) {
                EnvelopeHelper.this.mEnvelopeViewManager.onReceiveEnvelope(notification, i, i2, z, z2);
            }
        };
    }

    @Override // com.coloros.systemui.notification.helper.Helper
    public void initHelper(Handler handler) {
        this.mHandler = handler;
        this.mStatusBar = this.mNotificationCenterManager.getStatusBar();
        this.mEnvelopeAssistantStatus = EnvelopeSettingsValueProxy.getEnvelopeAssistantEnable(this.mContext);
        this.mIsAutoOpen = EnvelopeSettingsValueProxy.getEnvelopeAutoOpenEnable(this.mContext);
        this.mSoundEnable = EnvelopeSettingsValueProxy.getEnvelopeNoticeSoundEnable(this.mContext);
        this.mEnvelopeEnableObserver.registerForUserSwitch(this.mContext, true);
        this.mEnvelopeAutoOpenObserver.registerForUserSwitch(this.mContext, true);
        this.mEnvelopeSoundObserver.registerForUserSwitch(this.mContext, true);
        this.mWeChatEnvelopeHandler = new WeChatEnvelopeHandler(this.mEnvelopeCallBack);
        this.mQqEnvelopeHandler = new QqEnvelopeHandler(this.mEnvelopeCallBack);
        this.mAutoOpenNotificationHandler = new AutoOpenNotificationHandler(this.mContext);
        if (!FeatureOption.isLightOs()) {
            this.mEnvelopeViewManager = new EnvelopeViewManager(this.mContext, this.mHandler, this.mStatusBar);
            this.mEnvelopeViewManager.registerReceiver();
        }
        WeChatEnvelopeFieldList.getInstance().init(this.mContext);
    }

    public void enqueueEnvelopeNotification(int i, Notification notification, String str, int i2, int i3) {
        UserEnvelopeRecord envelopeRecord;
        if (i == 0 || notification == null) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "enqueueEnvelopeNotification: category or notification is null");
            return;
        }
        if (!shouldReceive(notification)) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "enqueueEnvelopeNotification: intercept envelope");
            return;
        }
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "enqueueEnvelopeNotification: category = " + i + " notification = " + notification + " relatedKey = " + str + " uid = " + i2 + " lockScreenVisibility = " + i3);
        synchronized (this.mEnvelopeNotificationLock) {
            String stringExtra = notification.contentIntent.getIntent().getStringExtra(WeChatEnvelopeFieldList.getInstance().getEnvelopeInfo(WeChatEnvelopeFieldList.ENVELOPE_USER_FIELD));
            if (stringExtra == null) {
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "enqueueEnvelopeNotification: wechatUserID is null");
                return;
            }
            boolean zContains = stringExtra.contains(WeChatEnvelopeFieldList.getInstance().getEnvelopeInfo(WeChatEnvelopeFieldList.ENVELOPE_GROUP_TAG));
            if (i == 1) {
                if (UserHandle.getUserId(i2) == 0) {
                    envelopeRecord = getEnvelopeRecord(this.mWeChatEnvelopeList, stringExtra, str, i3);
                } else if (999 == UserHandle.getUserId(i2)) {
                    envelopeRecord = getEnvelopeRecord(this.mCloneWeChatEnvelopeList, stringExtra, str, i3);
                } else {
                    envelopeRecord = getEnvelopeRecord(this.mChildWeChatEnvelopeList, stringExtra, str, i3);
                }
                if (envelopeRecord != null) {
                    this.mWeChatEnvelopeHandler.handleEnvelopeNotification(this.mContext, envelopeRecord.getNotificationID(), envelopeRecord.getCount(), notification, i, i2, stringExtra, this.mIsAutoOpen, zContains);
                }
            }
            increaseEnvelopeCount();
        }
    }

    public void cancelAllEnvelope(int i, int i2) {
        if (i == 1) {
            cancelAllWeChatEnvelope(i2);
        } else if (i == 2) {
            cancelAllQqEnvelope();
        }
    }

    public boolean isEnvelopeNotification(Notification notification) {
        if (notification == null) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "isEnvelopeNotification: notification is null");
        }
        return (notification == null || notification.extras.getString(NOTIFICATION_SOURCE) == null) ? false : true;
    }

    public boolean suppressByTag(Notification notification) {
        if (FeatureOption.isLightOs()) {
            return false;
        }
        return notification.extras.getBoolean(ENVELOPE_TAG, false) || notification.extras.getString(NOTIFICATION_SOURCE) != null;
    }

    public boolean shouldEncrypted(Notification notification, int i) {
        String string = notification.extras.getString(NOTIFICATION_SOURCE);
        if (SOURCE_FROM_WECHAT.equals(string)) {
            return ((PrivacyHelper) NotificationCenterManager.getInstance().getHelper(PrivacyHelper.class)).needEncrypted(AodConstants.PACKAGE_NAME_MM, i);
        }
        return SOURCE_FROM_QQ.equals(string) && ((PrivacyHelper) NotificationCenterManager.getInstance().getHelper(PrivacyHelper.class)).needEncrypted(AodConstants.PACKAGE_NAME_QQ, i);
    }

    public int getSoundStatus() {
        return this.mSoundEnable;
    }

    public int getAutoOpenStatus() {
        return this.mIsAutoOpen;
    }

    public boolean isClickHeadUp() {
        return this.mEnvelopeViewManager.isClickHeadUp();
    }

    private UserEnvelopeRecord getEnvelopeRecord(HashMap<String, UserEnvelopeRecord> map, String str, String str2, int i) {
        if (map.containsKey(str)) {
            UserEnvelopeRecord userEnvelopeRecord = map.get(str);
            userEnvelopeRecord.setKey(str2);
            userEnvelopeRecord.setLockScreenVisibility(i);
            userEnvelopeRecord.increaseCount();
            return userEnvelopeRecord;
        }
        UserEnvelopeRecord userEnvelopeRecord2 = new UserEnvelopeRecord(generateNotificationID(str2), str2, i);
        map.put(str, userEnvelopeRecord2);
        return userEnvelopeRecord2;
    }

    private void increaseEnvelopeCount() {
        EnvelopeSettingsValueProxy.setEnvelopeCount(this.mContext, EnvelopeSettingsValueProxy.getEnvelopeCount(this.mContext) + 1);
        EnvelopeSettingsValueProxy.notifyEnvelopeCountChanged(this.mContext);
    }

    private void cancelAllWeChatEnvelope(int i) {
        synchronized (this.mEnvelopeNotificationLock) {
            try {
                if (i == 0) {
                    LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "clear wechat envelope list");
                    clearEnvelope(this.mWeChatEnvelopeList);
                } else if (i == 999) {
                    LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "clear wechat clone envelope list");
                    clearEnvelope(this.mCloneWeChatEnvelopeList);
                } else {
                    LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "clear wechat child envelope list");
                    clearEnvelope(this.mChildWeChatEnvelopeList);
                }
                this.mEnvelopeViewManager.removeHeadUpViewImmediately();
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    private void clearEnvelope(HashMap<String, UserEnvelopeRecord> map) {
        NotificationManager notificationManagerFrom = NotificationManager.from(this.mContext);
        Iterator<UserEnvelopeRecord> it = map.values().iterator();
        while (it.hasNext()) {
            notificationManagerFrom.cancelAsUser(WeChatEnvelopeHandler.class.getName(), it.next().getNotificationID(), UserHandle.CURRENT);
        }
        map.clear();
    }

    private int generateNotificationID(String str) {
        if (TextUtils.isEmpty(str)) {
            return 20000;
        }
        String[] strArrSplit = str.split("\\|");
        int i = 0;
        if (strArrSplit != null && strArrSplit.length > 2) {
            try {
                i = Integer.parseInt(strArrSplit[2]);
            } catch (NumberFormatException unused) {
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "generateNotificationID error--key:" + str);
            }
        }
        return i + 20000;
    }

    private void cancelAllQqEnvelope() {
        synchronized (this.mEnvelopeNotificationLock) {
            NotificationManager notificationManagerFrom = NotificationManager.from(this.mContext);
            Iterator<UserEnvelopeRecord> it = this.mQqEnvelopeList.values().iterator();
            while (it.hasNext()) {
                notificationManagerFrom.cancel(it.next().getNotificationID());
            }
            this.mQqEnvelopeList.clear();
        }
    }

    private boolean shouldReceive(Notification notification) {
        String string = notification.extras.getCharSequence(NotificationCompat.EXTRA_TEXT).toString();
        String envelopeInfo = WeChatEnvelopeFieldList.getInstance().getEnvelopeInfo(WeChatEnvelopeFieldList.ENVELOPE_CONTENT_TAG);
        if (envelopeInfo == null || string.indexOf(envelopeInfo) != -1) {
            return true;
        }
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "notification content = " + string);
        return false;
    }

    public boolean shouldEnvelopeShowSplitReply(String str, int i) {
        return (FreeformUtil.inMultiWindow() || FreeformUtil.foregroundAppNotSupportMultiWindow(this.mContext) || headsUpAppNotSupportMultiWindow(str, i) || FreeformUtil.inFreeForm(this.mContext)) ? false : true;
    }

    public boolean headsUpAppNotSupportMultiWindow(String str, int i) {
        return AppInfoUtil.isAppAtTop(str, i) || !isSplitScreenReplyApp(str);
    }

    public boolean isSplitScreenReplyApp(String str) {
        List<String> list;
        return (str == null || (list = this.mSplitScreenReplyList) == null || !list.contains(str)) ? false : true;
    }

    public void updateSplitScreenReplyList(List<String> list) {
        this.mSplitScreenReplyList = list;
    }

    private class UserEnvelopeRecord {
        private String mKey;
        private int mLockScreenVisibility;
        private int mNotificationID;
        private final Object mLock = new Object();
        private int mCount = 1;

        public UserEnvelopeRecord(int i, String str, int i2) {
            this.mKey = str;
            this.mNotificationID = i;
            this.mLockScreenVisibility = i2;
        }

        public void increaseCount() {
            synchronized (this.mLock) {
                this.mCount++;
            }
        }

        public int getCount() {
            int i;
            synchronized (this.mLock) {
                i = this.mCount;
            }
            return i;
        }

        public String getKey() {
            return this.mKey;
        }

        public void setKey(String str) {
            this.mKey = str;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public int getNotificationID() {
            return this.mNotificationID;
        }

        public int getLockScreenVisibility() {
            return this.mLockScreenVisibility;
        }

        public void setLockScreenVisibility(int i) {
            this.mLockScreenVisibility = i;
        }
    }

    @Override // com.coloros.systemui.notification.helper.ListenerController
    public void addListener(EnvelopeStateChangeCallback envelopeStateChangeCallback) {
        this.mEnvelopeStateChangeCallbackList.add(envelopeStateChangeCallback);
    }

    @Override // com.coloros.systemui.notification.helper.ListenerController
    public void removeListener(EnvelopeStateChangeCallback envelopeStateChangeCallback) {
        this.mEnvelopeStateChangeCallbackList.remove(envelopeStateChangeCallback);
    }

    public static void updateEnvelopePublicContentView(Context context, NotificationEntry notificationEntry) {
        View contractedChild = notificationEntry.getRow().getPublicLayout().getContractedChild();
        if (notificationEntry.notification == null || !((EnvelopeHelper) NotificationCenterManager.getInstance().getHelper(EnvelopeHelper.class)).isEnvelopeNotification(notificationEntry.notification.getNotification()) || contractedChild == null) {
            return;
        }
        String string = context.getString(R.string.wechat_envelope_hidden_text);
        TextView textView = (TextView) contractedChild.findViewById(android.R.id.title);
        NotificationHeaderView visibleNotificationHeader = notificationEntry.getRow().getVisibleNotificationHeader();
        TextView textView2 = visibleNotificationHeader != null ? (TextView) visibleNotificationHeader.findViewById(ResourceUtil.android_id_app_name_text) : null;
        if (textView2 != null) {
            textView2.setVisibility(0);
            textView2.setText(R.string.envelope_settings_assit_name);
        }
        if (textView == null || textView.getText().toString().equals(string)) {
            return;
        }
        textView.setVisibility(0);
        textView.setText(string);
    }

    public boolean isUpgradeFromOldVersion(Context context) {
        return context.getSharedPreferences(ENVELOPE_PRE_KEY, 0).getInt(ENVELOPE_COUNT_KEY, 0) != 0;
    }

    public void restoreEnvelopeCount(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(ENVELOPE_PRE_KEY, 0);
        int i = sharedPreferences.getInt(ENVELOPE_COUNT_KEY, 0);
        if (i != 0) {
            EnvelopeSettingsValueProxy.setEnvelopeCount(context, i);
            SharedPreferences.Editor editorEdit = sharedPreferences.edit();
            editorEdit.putInt(ENVELOPE_COUNT_KEY, 0);
            editorEdit.commit();
        }
    }
}
