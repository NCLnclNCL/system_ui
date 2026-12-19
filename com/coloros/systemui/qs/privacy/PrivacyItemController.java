package com.coloros.systemui.qs.privacy;

import android.app.ActivityManager;
import android.content.BroadcastReceiver;
import android.content.ContentProviderClient;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.UserInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.UserHandle;
import android.os.UserManager;
import com.android.internal.annotations.VisibleForTesting;
import com.android.systemui.Dependency;
import com.android.systemui.Dumpable;
import com.android.systemui.R;
import com.android.systemui.appops.AppOpItem;
import com.android.systemui.appops.AppOpsController;
import com.coloros.backup.sdk.v2.common.utils.Constants;
import com.coloros.common.util.LogUtil;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/* JADX INFO: compiled from: PrivacyItemController.kt */
/* JADX INFO: loaded from: classes2.dex */
@Singleton
@Metadata(bv = {1, 0, 3}, d1 = {"\u0000\u0097\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010!\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\b\u0005\n\u0002\u0010 \n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0011\n\u0002\u0010\u000e\n\u0002\b\n\n\u0002\u0018\u0002\n\u0002\b\t*\u0001\u0011\b\u0007\u0018\u0000 P2\u00020\u0001:\u0004OPQRB+\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\b\b\u0001\u0010\u0006\u001a\u00020\u0007\u0012\b\b\u0001\u0010\b\u001a\u00020\t¢\u0006\u0002\u0010\nJ\u000e\u00105\u001a\u0002062\u0006\u00107\u001a\u00020\u000fJ\u0016\u00105\u001a\u0002062\f\u00107\u001a\b\u0012\u0004\u0012\u00020\u000f0\u000eH\u0002J3\u00108\u001a\u0002062\b\u00109\u001a\u0004\u0018\u00010:2\b\u0010;\u001a\u0004\u0018\u00010<2\u0010\u0010=\u001a\f\u0012\u0006\b\u0001\u0012\u00020?\u0018\u00010>H\u0016¢\u0006\u0002\u0010@J\b\u0010A\u001a\u000206H\u0002J\u000e\u0010B\u001a\u0002062\u0006\u00107\u001a\u00020\u000fJ\u0016\u0010B\u001a\u0002062\f\u00107\u001a\b\u0012\u0004\u0012\u00020\u000f0\u000eH\u0002J\u0015\u0010C\u001a\u0002062\u0006\u0010D\u001a\u00020\u0019H\u0001¢\u0006\u0002\bEJ\u0018\u0010F\u001a\u00020\u00192\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010G\u001a\u00020?H\u0002J\u0012\u0010H\u001a\u0004\u0018\u00010\u001d2\u0006\u0010I\u001a\u00020JH\u0002J\b\u0010K\u001a\u000206H\u0002J\u0010\u0010L\u001a\u0002062\u0006\u0010M\u001a\u00020\u0019H\u0002J\b\u0010N\u001a\u000206H\u0002R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\f\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u000f0\u000e0\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0010\u001a\u00020\u0011X\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u0012R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0014R\u0014\u0010\u0015\u001a\b\u0012\u0004\u0012\u00020\u00170\u0016X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\u0019X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001a\u001a\u00020\u001bX\u0082\u0004¢\u0006\u0002\n\u0000R8\u0010\u001e\u001a\b\u0012\u0004\u0012\u00020\u001d0\u00162\f\u0010\u001c\u001a\b\u0012\u0004\u0012\u00020\u001d0\u00168@@@X\u0081\u000e¢\u0006\u0014\n\u0000\u0012\u0004\b\u001f\u0010 \u001a\u0004\b!\u0010\"\"\u0004\b#\u0010$R\u0011\u0010%\u001a\u00020&¢\u0006\b\n\u0000\u001a\u0004\b'\u0010(R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010)\u001a\u00020\u001bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010*\u001a\n ,*\u0004\u0018\u00010+0+X\u0082\u0004¢\u0006\u0002\n\u0000R4\u0010/\u001a\u00060.R\u00020\u00002\n\u0010-\u001a\u00060.R\u00020\u00008\u0000@@X\u0081\u000e¢\u0006\u0014\n\u0000\u0012\u0004\b0\u0010 \u001a\u0004\b1\u00102\"\u0004\b3\u00104¨\u0006S"}, d2 = {"Lcom/coloros/systemui/qs/privacy/PrivacyItemController;", "Lcom/android/systemui/Dumpable;", "context", "Landroid/content/Context;", "appOpsController", "Lcom/android/systemui/appops/AppOpsController;", "uiHandler", "Landroid/os/Handler;", "bgLooper", "Landroid/os/Looper;", "(Landroid/content/Context;Lcom/android/systemui/appops/AppOpsController;Landroid/os/Handler;Landroid/os/Looper;)V", "bgHandler", "callbacks", "", "Ljava/lang/ref/WeakReference;", "Lcom/coloros/systemui/qs/privacy/PrivacyItemController$Callback;", "cb", "com/coloros/systemui/qs/privacy/PrivacyItemController$cb$1", "Lcom/coloros/systemui/qs/privacy/PrivacyItemController$cb$1;", "getContext", "()Landroid/content/Context;", "currentUserIds", "", "", "listening", "", "notifyChanges", "Ljava/lang/Runnable;", "<set-?>", "Lcom/coloros/systemui/qs/privacy/PrivacyItem;", "privacyList", "privacyList$annotations", "()V", "getPrivacyList$SystemUI_realmeRelease", "()Ljava/util/List;", "setPrivacyList$SystemUI_realmeRelease", "(Ljava/util/List;)V", "systemApp", "Lcom/coloros/systemui/qs/privacy/PrivacyApplication;", "getSystemApp", "()Lcom/coloros/systemui/qs/privacy/PrivacyApplication;", "updateListAndNotifyChanges", "userManager", "Landroid/os/UserManager;", "kotlin.jvm.PlatformType", "value", "Lcom/coloros/systemui/qs/privacy/PrivacyItemController$Receiver;", "userSwitcherReceiver", "userSwitcherReceiver$annotations", "getUserSwitcherReceiver$SystemUI_realmeRelease", "()Lcom/coloros/systemui/qs/privacy/PrivacyItemController$Receiver;", "setUserSwitcherReceiver$SystemUI_realmeRelease", "(Lcom/coloros/systemui/qs/privacy/PrivacyItemController$Receiver;)V", "addCallback", "", "callback", "dump", "fd", "Ljava/io/FileDescriptor;", "pw", "Ljava/io/PrintWriter;", Constants.MessagerConstants.ARGS_KEY, "", "", "(Ljava/io/FileDescriptor;Ljava/io/PrintWriter;[Ljava/lang/String;)V", "registerReceiver", "removeCallback", "setListening", "listen", "setListening$SystemUI_realmeRelease", "shouldSkipPkgForOngoingUsage", "packageName", "toPrivacyItem", "appOpItem", "Lcom/android/systemui/appops/AppOpItem;", "unregisterReceiver", "update", "updateUsers", "updatePrivacyList", "Callback", "Companion", "NotifyChangesToCallback", "Receiver", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
public final class PrivacyItemController implements Dumpable {

    @NotNull
    public static final String METHOD_RESULT = "result";

    @NotNull
    public static final String METHOD_SKIP_PKG_FOR_ONGOING_USAGE = "skipPkgForOngoingUsage";

    @NotNull
    public static final String PERMISSION_PROVIDER = "com.coloros.provider.PermissionProvider";
    public static final int SYSTEM_UID = 1000;

    @NotNull
    public static final String TAG = "PrivacyItemController";
    public static final long UPDATE_LIST_DELAY = 300;
    private final AppOpsController appOpsController;
    private final Handler bgHandler;
    private final Looper bgLooper;
    private final List<WeakReference<Callback>> callbacks;
    private final PrivacyItemController$cb$1 cb;

    @NotNull
    private final Context context;
    private List<Integer> currentUserIds;
    private boolean listening;
    private final Runnable notifyChanges;

    @NotNull
    private List<PrivacyItem> privacyList;

    @NotNull
    private final PrivacyApplication systemApp;
    private final Handler uiHandler;
    private final Runnable updateListAndNotifyChanges;
    private final UserManager userManager;

    @NotNull
    private Receiver userSwitcherReceiver;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    @NotNull
    private static final int[] OPS = {26, 27, 0, 1};

    @NotNull
    private static final List<String> intents = CollectionsKt.listOf((Object[]) new String[]{"android.intent.action.USER_FOREGROUND", "android.intent.action.MANAGED_PROFILE_ADDED", "android.intent.action.MANAGED_PROFILE_REMOVED", "android.location.MODE_CHANGED"});

    /* JADX INFO: compiled from: PrivacyItemController.kt */
    @Metadata(bv = {1, 0, 3}, d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\bf\u0018\u00002\u00020\u0001J\u0016\u0010\u0002\u001a\u00020\u00032\f\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005H&¨\u0006\u0007"}, d2 = {"Lcom/coloros/systemui/qs/privacy/PrivacyItemController$Callback;", "", "privacyChanged", "", "privacyItems", "", "Lcom/coloros/systemui/qs/privacy/PrivacyItem;", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
    public interface Callback {
        void privacyChanged(@NotNull List<PrivacyItem> privacyItems);
    }

    @VisibleForTesting
    public static /* synthetic */ void privacyList$annotations() {
    }

    @VisibleForTesting
    public static /* synthetic */ void userSwitcherReceiver$annotations() {
    }

    /* JADX WARN: Type inference failed for: r2v14, types: [com.coloros.systemui.qs.privacy.PrivacyItemController$cb$1] */
    @Inject
    public PrivacyItemController(@NotNull Context context, @NotNull AppOpsController appOpsController, @Named(Dependency.MAIN_HANDLER_NAME) @NotNull Handler uiHandler, @Named(Dependency.QS_BG_LOOPER_NAME) @NotNull Looper bgLooper) {
        Intrinsics.checkParameterIsNotNull(context, "context");
        Intrinsics.checkParameterIsNotNull(appOpsController, "appOpsController");
        Intrinsics.checkParameterIsNotNull(uiHandler, "uiHandler");
        Intrinsics.checkParameterIsNotNull(bgLooper, "bgLooper");
        this.context = context;
        this.appOpsController = appOpsController;
        this.uiHandler = uiHandler;
        this.bgLooper = bgLooper;
        this.bgHandler = new Handler(this.bgLooper);
        this.privacyList = CollectionsKt.emptyList();
        this.userManager = (UserManager) this.context.getSystemService(UserManager.class);
        this.currentUserIds = CollectionsKt.emptyList();
        String string = this.context.getString(R.string.device_services);
        Intrinsics.checkExpressionValueIsNotNull(string, "context.getString(R.string.device_services)");
        this.systemApp = new PrivacyApplication(string, 1000, this.context);
        this.callbacks = new ArrayList();
        this.notifyChanges = new Runnable() { // from class: com.coloros.systemui.qs.privacy.PrivacyItemController$notifyChanges$1
            @Override // java.lang.Runnable
            public final void run() {
                List<PrivacyItem> privacyList$SystemUI_realmeRelease = this.this$0.getPrivacyList$SystemUI_realmeRelease();
                Iterator it = this.this$0.callbacks.iterator();
                while (it.hasNext()) {
                    PrivacyItemController.Callback callback = (PrivacyItemController.Callback) ((WeakReference) it.next()).get();
                    if (callback != null) {
                        callback.privacyChanged(privacyList$SystemUI_realmeRelease);
                    }
                }
            }
        };
        this.updateListAndNotifyChanges = new Runnable() { // from class: com.coloros.systemui.qs.privacy.PrivacyItemController$updateListAndNotifyChanges$1
            @Override // java.lang.Runnable
            public final void run() {
                this.this$0.updatePrivacyList();
                this.this$0.uiHandler.post(this.this$0.notifyChanges);
            }
        };
        this.cb = new AppOpsController.Callback() { // from class: com.coloros.systemui.qs.privacy.PrivacyItemController$cb$1
            @Override // com.android.systemui.appops.AppOpsController.Callback
            public void onActiveStateChanged(int code, int uid, @NotNull String packageName, boolean active) {
                Intrinsics.checkParameterIsNotNull(packageName, "packageName");
                if (this.this$0.currentUserIds.contains(Integer.valueOf(UserHandle.getUserId(uid)))) {
                    this.this$0.update(false);
                }
            }
        };
        this.userSwitcherReceiver = new Receiver();
    }

    @NotNull
    public final Context getContext() {
        return this.context;
    }

    /* JADX INFO: compiled from: PrivacyItemController.kt */
    @Metadata(bv = {1, 0, 3}, d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u0015\n\u0002\b\u0004\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0010 \n\u0002\b\u0003\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u0011\u0010\u0006\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u000e\u0010\n\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0086T¢\u0006\u0002\n\u0000R\u0017\u0010\u0010\u001a\b\u0012\u0004\u0012\u00020\u00040\u0011¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0013¨\u0006\u0014"}, d2 = {"Lcom/coloros/systemui/qs/privacy/PrivacyItemController$Companion;", "", "()V", "METHOD_RESULT", "", "METHOD_SKIP_PKG_FOR_ONGOING_USAGE", "OPS", "", "getOPS", "()[I", "PERMISSION_PROVIDER", "SYSTEM_UID", "", "TAG", "UPDATE_LIST_DELAY", "", "intents", "", "getIntents", "()Ljava/util/List;", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
    public static final class Companion {
        private Companion() {
        }

        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        @NotNull
        public final int[] getOPS() {
            return PrivacyItemController.OPS;
        }

        @NotNull
        public final List<String> getIntents() {
            return PrivacyItemController.intents;
        }
    }

    public final synchronized void setPrivacyList$SystemUI_realmeRelease(@NotNull List<PrivacyItem> list) {
        Intrinsics.checkParameterIsNotNull(list, "<set-?>");
        this.privacyList = list;
    }

    @NotNull
    public final synchronized List<PrivacyItem> getPrivacyList$SystemUI_realmeRelease() {
        return CollectionsKt.toList(this.privacyList);
    }

    @NotNull
    public final PrivacyApplication getSystemApp() {
        return this.systemApp;
    }

    @NotNull
    /* JADX INFO: renamed from: getUserSwitcherReceiver$SystemUI_realmeRelease, reason: from getter */
    public final Receiver getUserSwitcherReceiver() {
        return this.userSwitcherReceiver;
    }

    public final void setUserSwitcherReceiver$SystemUI_realmeRelease(@NotNull Receiver value) {
        Intrinsics.checkParameterIsNotNull(value, "value");
        this.context.unregisterReceiver(this.userSwitcherReceiver);
        this.userSwitcherReceiver = value;
        registerReceiver();
    }

    private final void unregisterReceiver() {
        this.context.unregisterReceiver(this.userSwitcherReceiver);
    }

    private final void registerReceiver() {
        Context context = this.context;
        Receiver receiver = this.userSwitcherReceiver;
        UserHandle userHandle = UserHandle.ALL;
        IntentFilter intentFilter = new IntentFilter();
        Iterator<T> it = intents.iterator();
        while (it.hasNext()) {
            intentFilter.addAction((String) it.next());
        }
        context.registerReceiverAsUser(receiver, userHandle, intentFilter, null, null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void update(boolean updateUsers) {
        if (updateUsers) {
            List profiles = this.userManager.getProfiles(ActivityManager.getCurrentUser());
            Intrinsics.checkExpressionValueIsNotNull(profiles, "userManager.getProfiles(currentUser)");
            List list = profiles;
            ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(list, 10));
            Iterator it = list.iterator();
            while (it.hasNext()) {
                arrayList.add(Integer.valueOf(((UserInfo) it.next()).id));
            }
            this.currentUserIds = arrayList;
        }
        if (!this.bgHandler.hasCallbacks(this.updateListAndNotifyChanges) || updateUsers) {
            this.bgHandler.postDelayed(this.updateListAndNotifyChanges, 300L);
        }
    }

    @VisibleForTesting
    public final void setListening$SystemUI_realmeRelease(boolean listen) {
        if (this.listening == listen) {
            return;
        }
        this.listening = listen;
        if (this.listening) {
            this.appOpsController.addCallback(OPS, this.cb);
            registerReceiver();
            update(true);
        } else {
            this.appOpsController.removeCallback(OPS, this.cb);
            unregisterReceiver();
        }
    }

    private final void addCallback(WeakReference<Callback> callback) {
        this.callbacks.add(callback);
        if (!(!this.callbacks.isEmpty()) || this.listening) {
            this.uiHandler.post(new NotifyChangesToCallback(callback.get(), getPrivacyList$SystemUI_realmeRelease()));
        } else {
            setListening$SystemUI_realmeRelease(true);
        }
    }

    private final void removeCallback(final WeakReference<Callback> callback) {
        this.callbacks.removeIf(new Predicate<WeakReference<Callback>>() { // from class: com.coloros.systemui.qs.privacy.PrivacyItemController.removeCallback.1
            @Override // java.util.function.Predicate
            public final boolean test(@NotNull WeakReference<Callback> it) {
                Intrinsics.checkParameterIsNotNull(it, "it");
                Callback callback2 = it.get();
                if (callback2 != null) {
                    return callback2.equals(callback.get());
                }
                return true;
            }
        });
        if (this.callbacks.isEmpty()) {
            setListening$SystemUI_realmeRelease(false);
        }
    }

    public final void addCallback(@NotNull Callback callback) {
        Intrinsics.checkParameterIsNotNull(callback, "callback");
        addCallback(new WeakReference<>(callback));
    }

    public final void removeCallback(@NotNull Callback callback) {
        Intrinsics.checkParameterIsNotNull(callback, "callback");
        removeCallback(new WeakReference<>(callback));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void updatePrivacyList() {
        List<Integer> list = this.currentUserIds;
        ArrayList<AppOpItem> arrayList = new ArrayList();
        Iterator<T> it = list.iterator();
        while (it.hasNext()) {
            CollectionsKt.addAll(arrayList, this.appOpsController.getActiveAppOpsForUser(((Number) it.next()).intValue()));
        }
        ArrayList arrayList2 = new ArrayList();
        for (AppOpItem it2 : arrayList) {
            Intrinsics.checkExpressionValueIsNotNull(it2, "it");
            PrivacyItem privacyItem = toPrivacyItem(it2);
            if (privacyItem != null) {
                arrayList2.add(privacyItem);
            }
        }
        this.privacyList = CollectionsKt.distinct(arrayList2);
    }

    private final boolean shouldSkipPkgForOngoingUsage(Context context, String packageName) {
        ContentProviderClient contentProviderClientAcquireUnstableContentProviderClient = (ContentProviderClient) null;
        boolean z = false;
        try {
            try {
                ContentResolver contentResolver = context.getContentResolver();
                if (contentResolver == null || (contentProviderClientAcquireUnstableContentProviderClient = contentResolver.acquireUnstableContentProviderClient(PERMISSION_PROVIDER)) == null) {
                    return false;
                }
                Bundle bundleCall = contentProviderClientAcquireUnstableContentProviderClient.call(METHOD_SKIP_PKG_FOR_ONGOING_USAGE, packageName, null);
                if (bundleCall == null) {
                    Intrinsics.throwNpe();
                }
                z = bundleCall.getBoolean("result");
            } catch (Exception unused) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "unable to get content provider");
                if (contentProviderClientAcquireUnstableContentProviderClient != null) {
                }
                return z;
            }
            contentProviderClientAcquireUnstableContentProviderClient.close();
            return z;
        } catch (Throwable th) {
            if (contentProviderClientAcquireUnstableContentProviderClient != null) {
                contentProviderClientAcquireUnstableContentProviderClient.close();
            }
            throw th;
        }
    }

    private final PrivacyItem toPrivacyItem(AppOpItem appOpItem) {
        PrivacyType privacyType;
        Context context = this.context;
        String packageName = appOpItem.getPackageName();
        Intrinsics.checkExpressionValueIsNotNull(packageName, "appOpItem.packageName");
        if (shouldSkipPkgForOngoingUsage(context, packageName)) {
            return null;
        }
        int code = appOpItem.getCode();
        if (code == 0 || code == 1) {
            privacyType = PrivacyType.TYPE_LOCATION;
        } else if (code == 26) {
            privacyType = PrivacyType.TYPE_CAMERA;
        } else {
            if (code != 27) {
                return null;
            }
            privacyType = PrivacyType.TYPE_MICROPHONE;
        }
        if (appOpItem.getUid() == 1000) {
            return new PrivacyItem(privacyType, this.systemApp);
        }
        String packageName2 = appOpItem.getPackageName();
        Intrinsics.checkExpressionValueIsNotNull(packageName2, "appOpItem.packageName");
        return new PrivacyItem(privacyType, new PrivacyApplication(packageName2, appOpItem.getUid(), this.context));
    }

    /* JADX INFO: compiled from: PrivacyItemController.kt */
    @Metadata(bv = {1, 0, 3}, d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0080\u0004\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u001c\u0010\u0003\u001a\u00020\u00042\b\u0010\u0005\u001a\u0004\u0018\u00010\u00062\b\u0010\u0007\u001a\u0004\u0018\u00010\bH\u0016¨\u0006\t"}, d2 = {"Lcom/coloros/systemui/qs/privacy/PrivacyItemController$Receiver;", "Landroid/content/BroadcastReceiver;", "(Lcom/coloros/systemui/qs/privacy/PrivacyItemController;)V", "onReceive", "", "context", "Landroid/content/Context;", Constants.MessagerConstants.INTENT_KEY, "Landroid/content/Intent;", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
    public final class Receiver extends BroadcastReceiver {
        public Receiver() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(@Nullable Context context, @Nullable Intent intent) {
            if (CollectionsKt.contains(PrivacyItemController.INSTANCE.getIntents(), intent != null ? intent.getAction() : null)) {
                PrivacyItemController.this.update(true);
            }
        }
    }

    /* JADX INFO: compiled from: PrivacyItemController.kt */
    @Metadata(bv = {1, 0, 3}, d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\b\u0002\u0018\u00002\u00020\u0001B\u001d\u0012\b\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\f\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005¢\u0006\u0002\u0010\u0007J\b\u0010\b\u001a\u00020\tH\u0016R\u0010\u0010\u0002\u001a\u0004\u0018\u00010\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\n"}, d2 = {"Lcom/coloros/systemui/qs/privacy/PrivacyItemController$NotifyChangesToCallback;", "Ljava/lang/Runnable;", "callback", "Lcom/coloros/systemui/qs/privacy/PrivacyItemController$Callback;", "list", "", "Lcom/coloros/systemui/qs/privacy/PrivacyItem;", "(Lcom/coloros/systemui/qs/privacy/PrivacyItemController$Callback;Ljava/util/List;)V", "run", "", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
    private static final class NotifyChangesToCallback implements Runnable {
        private final Callback callback;
        private final List<PrivacyItem> list;

        public NotifyChangesToCallback(@Nullable Callback callback, @NotNull List<PrivacyItem> list) {
            Intrinsics.checkParameterIsNotNull(list, "list");
            this.callback = callback;
            this.list = list;
        }

        @Override // java.lang.Runnable
        public void run() {
            Callback callback = this.callback;
            if (callback != null) {
                callback.privacyChanged(this.list);
            }
        }
    }

    @Override // com.android.systemui.Dumpable
    public void dump(@Nullable FileDescriptor fd, @Nullable PrintWriter pw, @Nullable String[] args) {
        if (pw != null) {
            pw.println("PrivacyItemController state:");
        }
        if (pw != null) {
            pw.println("  Listening: " + this.listening);
        }
        if (pw != null) {
            pw.println("  Current user ids: " + this.currentUserIds);
        }
        if (pw != null) {
            pw.println("  Privacy Items:");
        }
        for (PrivacyItem privacyItem : getPrivacyList$SystemUI_realmeRelease()) {
            if (pw != null) {
                pw.print("    ");
            }
            if (pw != null) {
                pw.println(privacyItem.toString());
            }
        }
        if (pw != null) {
            pw.println("  Callbacks:");
        }
        Iterator<T> it = this.callbacks.iterator();
        while (it.hasNext()) {
            Callback callback = (Callback) ((WeakReference) it.next()).get();
            if (callback != null) {
                if (pw != null) {
                    pw.print("    ");
                }
                if (pw != null) {
                    pw.println(callback.toString());
                }
            }
        }
    }
}
