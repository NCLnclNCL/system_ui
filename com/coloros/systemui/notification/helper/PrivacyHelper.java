package com.coloros.systemui.notification.helper;

import android.content.ContentResolver;
import android.content.Context;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Handler;
import android.os.HandlerThread;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.statusbar.NotificationViewHierarchyManager;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.color.app.ColorAccessControlManager;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.notification.NotificationCenterManager;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class PrivacyHelper extends Helper {
    private static final String TAG = "PrivacyHelper";
    private static final long UPDATE_DELAY = 500;
    private static final Uri URI_PRIVARY_PROTECT_CHANGEDE = Uri.parse("content://com.color.provider.SafeProvider/app_encrypt_data_changed");
    private volatile List<String> mHiddenApps;
    private volatile List<String> mHiddenCloneApps;
    private Handler mMainHandler;
    private ContentObserver mPackagesObserver;
    private volatile boolean mProtectedIsOn;
    private ContentResolver mResolver;
    private ContentObserver mSwitchObserver;
    private NotificationViewHierarchyManager mViewHierarchyManager;
    private Handler mWorkHandler;

    public PrivacyHelper(Context context, NotificationCenterManager notificationCenterManager) {
        super(context, notificationCenterManager);
        this.mHiddenApps = new ArrayList();
        this.mHiddenCloneApps = new ArrayList();
        this.mMainHandler = (Handler) Dependency.get(Dependency.MAIN_HANDLER);
        init();
    }

    private synchronized void init() {
        if (this.mResolver != null) {
            Log.i(TAG, "Privacy Config already init");
            return;
        }
        this.mViewHierarchyManager = (NotificationViewHierarchyManager) Dependency.get(NotificationViewHierarchyManager.class);
        this.mResolver = this.mContext.getContentResolver();
        HandlerThread handlerThread = new HandlerThread(TAG, 10);
        handlerThread.start();
        this.mWorkHandler = new Handler(handlerThread.getLooper());
        registerObserver(this.mWorkHandler);
        this.mWorkHandler.postDelayed(new Runnable() { // from class: com.coloros.systemui.notification.helper.-$$Lambda$PrivacyHelper$MjlN9GaDqScLe0r4uoAMz45-mBw
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$init$0$PrivacyHelper();
            }
        }, 500L);
    }

    public /* synthetic */ void lambda$init$0$PrivacyHelper() {
        updateProtectedStatus();
        updatePackages();
    }

    private void registerObserver(Handler handler) {
        try {
            this.mSwitchObserver = createSwitchObserver(handler);
            this.mResolver.registerContentObserver(Settings.Secure.getUriFor("access_control_lock_enabled"), false, this.mSwitchObserver);
            this.mPackagesObserver = createPackagesObserver(handler);
            this.mResolver.registerContentObserver(URI_PRIVARY_PROTECT_CHANGEDE, true, this.mPackagesObserver);
        } catch (SecurityException e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "register observer not success " + e.getMessage(), e);
        }
    }

    /* JADX INFO: renamed from: com.coloros.systemui.notification.helper.PrivacyHelper$1, reason: invalid class name */
    class AnonymousClass1 extends ContentObserver {
        AnonymousClass1(Handler handler) {
            super(handler);
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            PrivacyHelper.this.updateProtectedStatus();
            PrivacyHelper.this.mMainHandler.post(new Runnable() { // from class: com.coloros.systemui.notification.helper.-$$Lambda$PrivacyHelper$1$TVPbVUEEa1vAwJN3cgE0l47HCLE
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onChange$0$PrivacyHelper$1();
                }
            });
        }

        public /* synthetic */ void lambda$onChange$0$PrivacyHelper$1() {
            PrivacyHelper.this.mViewHierarchyManager.updateNotificationViews();
        }
    }

    private ContentObserver createSwitchObserver(Handler handler) {
        return new AnonymousClass1(handler);
    }

    /* JADX INFO: renamed from: com.coloros.systemui.notification.helper.PrivacyHelper$2, reason: invalid class name */
    class AnonymousClass2 extends ContentObserver {
        AnonymousClass2(Handler handler) {
            super(handler);
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean z, Uri uri) {
            PrivacyHelper.this.updatePackages();
            PrivacyHelper.this.mMainHandler.post(new Runnable() { // from class: com.coloros.systemui.notification.helper.-$$Lambda$PrivacyHelper$2$0jOktnz7NFJGvUvaeDluZ2qdg4A
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onChange$0$PrivacyHelper$2();
                }
            });
        }

        public /* synthetic */ void lambda$onChange$0$PrivacyHelper$2() {
            PrivacyHelper.this.mViewHierarchyManager.updateNotificationViews();
        }
    }

    private ContentObserver createPackagesObserver(Handler handler) {
        return new AnonymousClass2(handler);
    }

    public boolean needEncrypted(String str, int i) {
        if (!this.mProtectedIsOn) {
            return false;
        }
        if (i == ColorAccessControlManager.USER_CURRENT) {
            return this.mHiddenApps.contains(str);
        }
        if (i == 999) {
            return this.mHiddenCloneApps.contains(str);
        }
        return false;
    }

    public String toString() {
        return "PrivacyConfig: {Protected = " + this.mProtectedIsOn + ", mHiddenApps = " + Arrays.toString(this.mHiddenApps.toArray()) + ", mHiddenCloneApps = " + Arrays.toString(this.mHiddenCloneApps.toArray()) + "}";
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateProtectedStatus() {
        this.mProtectedIsOn = Settings.Secure.getInt(this.mContext.getContentResolver(), "access_control_lock_enabled", 0) == 1;
        if (this.mProtectedIsOn) {
            updatePackages();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updatePackages() {
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        Iterator it = ColorAccessControlManager.getInstance().getPrivacyAppInfo(ColorAccessControlManager.USER_CURRENT).entrySet().iterator();
        while (it.hasNext()) {
            arrayList.add(((Map.Entry) it.next()).getKey());
        }
        this.mHiddenApps = arrayList;
        Iterator it2 = ColorAccessControlManager.getInstance().getPrivacyAppInfo(999).entrySet().iterator();
        while (it2.hasNext()) {
            arrayList2.add(((Map.Entry) it2.next()).getKey());
        }
        this.mHiddenCloneApps = arrayList2;
    }

    public void updateEncryptPublicContentView(Context context, NotificationEntry notificationEntry) {
        View contractedChild = notificationEntry.getRow().getPublicLayout().getContractedChild();
        if (notificationEntry.notification == null || !needEncrypted(notificationEntry.notification.getPackageName(), notificationEntry.notification.getUserId()) || contractedChild == null) {
            return;
        }
        String string = context.getString(R.string.notification_hidden_text);
        TextView textView = (TextView) contractedChild.findViewById(android.R.id.title);
        if (textView == null || textView.getText().toString().equals(string)) {
            return;
        }
        textView.setVisibility(0);
        textView.setText(string);
    }
}
