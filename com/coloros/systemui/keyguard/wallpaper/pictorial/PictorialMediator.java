package com.coloros.systemui.keyguard.wallpaper.pictorial;

import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.database.ContentObserver;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.Trace;
import android.provider.Settings;
import android.text.TextUtils;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.keyguard.KeyguardUpdateMonitorCallback;
import com.android.keyguard.ViewMediatorCallback;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.security.verify.KeyguardVerifyManager;
import com.coloros.systemui.keyguard.util.KeyguardThreadUtil;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.watcher.PictorialStateWatcher;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/* JADX INFO: loaded from: classes2.dex */
public class PictorialMediator {
    private static final String ACTION_CLICK = "click";
    private static final String ACTION_LINK_QUICKAPP = "link_quickapp";
    private static final String ACTION_MORE = "more";
    private static final String ACTION_POWER_OFF = "poweroff";
    private static final String ACTION_SHOW = "show";
    private static final String ACTION_SHOW_END = "show_end";
    private static final String ACTION_TIME_OUT = "timeout";
    private static final String ACTION_UN_LOCK = "unlock";
    private static final int APK_SHOW_PICTORIAL = 1;
    private static final String AUTO_PLAY_SWITCH = "oppo_pictorial_auto_play";
    private static final int AUTO_PLAY_SWITCH_DEFAULT_STATE = 0;
    private static final String CASE = "case";
    private static final String CATEGORY = "category";
    private static final int CATEGORY_IMAGE_SHOW = 10000;
    private static final int CATEGORY_INTERACTIVE = 10001;
    private static final int CATEGORY_STATIC_SHOW = 10004;
    private static final String CLICK_TEXT = "clickText";
    private static final String CLICK_TYPE = "clicktype";
    private static final String CONTENT = "content";
    private static final String CONTENT_COLOR = "contentColor";
    private static final String CONTENT_SIZE = "contentSize";
    private static final String COPYRIGHT_DESC = "copyrightDesc";
    private static final String DECOUPLING_ACTION = "com.heytap.pictorial.action.START_DECOUPLING_SERVICE";
    private static final String DECOUPLING_SERVICE = "com.heytap.pictorial.PictorialDecouplingService";
    private static final String DEEP_LINK = "deepLink";
    private static final String DURATION = "duration";
    private static final String ENTRY_SHOW = "entryShow";
    private static final String ENTRY_SHOW_IMAGE_ID = "entryImageId";
    private static final String EVENT_NAME = "eventname";
    private static final String FILE_PATH = "filePath";
    private static final String FILE_URI = "fileUri";
    private static final String FIRST_ANIMATION_SHOW = "firstAnimationShow";
    private static final String GROUP_ID = "groupId";
    private static final String GROUP_TYPE = "groupType";
    private static final String HINT_SHOW = "hint_show";
    private static final String IMAGE_ID = "imageId";
    private static final String INSTANT_APP = "instantApp";
    private static final int IS_UPDATE_VIEW = 1;
    private static final String KEYGUARD_APK_SHOW_PICTORIAL = "keyguard_apk_show_pictorial";
    private static final String KEYGUARD_NOTIFY_FINISH = "notify_off";
    private static final String KEYGUARD_UNLOCK_BY_BACK_FINGER = "back_unlock";
    private static final int KEYGUARD_VERSION = 3;
    private static final String LINK_TYPE = "linktype";
    private static final int LINK_TYPE_FOR_DEEPLINK = 3;
    private static final int LINK_TYPE_FOR_QUICK_APP = 2;
    private static final int LINK_TYPE_FOR_WEBVIEW = 1;
    private static final String MAG_ICON_CLICK = "mag_icon_click";
    private static final String MAG_ICON_SHOW = "mag_icon_show";
    private static final String MAIN_SWITCH = "oppo_pictorial_apply";
    private static final int MAIN_SWITCH_DEFAULT_STATE = 0;
    private static final String MESSAGE_VIEW_SHOW = "messageViewShow";
    private static final int MSG_OBTAIN_PICTORIAL_MESSAGE_INFO = 2;
    private static final int MSG_OBTAIN_PICTORIAL_WALLPAPER = 1;
    private static final int NO_UPDATE_VIEW = 0;
    private static final String PICTORIAL_KEYGUARD_DECOUPLING_VERSION = "pictorial_keyguard_decouping_version";
    public static final String PICTORIAL_PACKAGE_NAME = "com.heytap.pictorial";
    private static final String PROMPT_ANIMATION_SHOW = "promptAnimationShow";
    private static final String RED_DOT_MARGIN_START = "redDotMarginLeft";
    private static final String RED_DOT_MARGIN_TOP = "redDotMarginTop";
    private static final String RED_DOT_RADIUS = "redDotRadius";
    private static final String RED_DOT_SHOW = "redDotShow";
    private static final String SLIDE_TYPE = "slidetype";
    private static final String SP_FILE_NAME = "pictorial_info";
    private static final String STATUS = "status";
    private static final int SWITCH_STATE_OFF = 0;
    private static final int SWITCH_STATE_ON = 1;
    private static final int SWITCH_STATE_UNINITIALIZED = -1;
    private static final String TAG = "PictorialMediator";
    private static final String TITLE = "title";
    private static final String TITLE_COLOR = "titleColor";
    private static final String TITLE_SIZE = "titleSize";
    private static final String TYPE = "type";
    private static final String URL = "url";
    private static final String VIEW_BUTTON_BACKGROUND = "viewButtonBackground";
    private static final String VIEW_BUTTON_COLOR = "viewButtonColor";
    private static final String VIEW_BUTTON_MARGIN_LEFT = "viewButtonMarginLeft";
    private static final String VIEW_BUTTON_PRESSED_ID = "viewButtonPressedId";
    private static final String VIEW_BUTTON_SIZE = "viewButtonSize";
    private static final String VIEW_STATE_INFO = "view_state_info";
    private static final String WEB_URL = "webUrl";
    private static volatile PictorialMediator sInstance;
    private ContentResolver mContentResolver;
    private Context mContext;
    private Context mDefaultDensityContext;
    private boolean mEntryPictorialSlidePage;
    private boolean mExposureStart;
    private boolean mPictorialExist;
    private Resources mPictorialResources;
    private boolean mPictorialServiceConnected;
    private boolean mRegisterSwitchObserver;
    private boolean mRegisteredPictorialImageObserver;
    private KeyguardUpdateMonitor mUpdateMonitor;
    private ViewMediatorCallback mViewMediatorCallback;
    private static final Uri PICTORIAL_IMAGE_URI = Uri.parse("content://com.heytap.pictorial.data.provider/keyguard_image_list");
    private static final Uri MESSAGE_VIEW_SHOW_URL = Uri.parse("content://com.heytap.pictorial.data.provider/keyguard_message_view_show");
    private static final Uri KEYGUARD_POPBACK_ANIMATION_URI = Uri.parse("content://com.heytap.pictorial.data.provider/keyguard_popback_animation_show");
    private static final Uri KEYGUARD_UNLOCK_NOTIFICATION_URL = Uri.parse("content://com.heytap.pictorial.data.provider/keyguard_unlock_notification");
    private static final Uri STATISTIC_URL = Uri.parse("content://com.heytap.pictorial.data.provider/keyguard_buried_point");
    private static final Uri KEYGUARD_BACK_FINGER_UNLOCK_URI = Uri.parse("content://com.heytap.pictorial.data.provider/keyguard_back_finger_unlock");
    private static final Uri KEYGUARD_NOTIFY_FINISH_URL = Uri.parse("content://com.heytap.pictorial.data.provider/keyguard_notify_finish");
    private final StartPictorialServiceRunnable mStartPictorialServiceRunnable = new StartPictorialServiceRunnable(this, null);
    private List<IPictorialMediatorCallback> mCallbacks = new ArrayList();
    private boolean mMainSwitchOn = false;
    private boolean mAutoPlaySwitchOn = false;
    private Handler mHandler = new AnonymousClass1(Looper.getMainLooper());
    private Runnable mReloadPictorialRunnable = new Runnable() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.-$$Lambda$PictorialMediator$DsCH-AdhYw3l8WW6R23z4nmnvQ8
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.lambda$new$1$PictorialMediator();
        }
    };
    private KeyguardUpdateMonitorCallback mInfoCallback = new KeyguardUpdateMonitorCallback() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialMediator.2
        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onDeviceProvisioned() {
            KgdLogUtil.normal(PictorialMediator.TAG, "onDeviceProvisioned");
            PictorialMediator.this.initStatusWhenShowingLocked();
            PictorialMediator.this.firstProviderService(true);
            PictorialMediator.this.registerPictorialObserver();
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onUserUnlocked() {
            PictorialMediator.this.initStatusWhenShowingLocked();
            KgdLogUtil.normal(PictorialMediator.TAG, "onUserUnlocked : isNeedDelayUnlock = " + KeyguardVerifyManager.getInstance(PictorialMediator.this.mContext).isNeedDelayUnlock());
            PictorialMediator.this.mHandler.removeCallbacks(PictorialMediator.this.mReloadPictorialRunnable);
            if (KeyguardVerifyManager.getInstance(PictorialMediator.this.mContext).isNeedDelayUnlock()) {
                PictorialMediator.this.mHandler.postDelayed(PictorialMediator.this.mReloadPictorialRunnable, 2000L);
            } else {
                PictorialMediator.this.mReloadPictorialRunnable.run();
            }
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onUserSwitching(int i) {
            super.onUserSwitching(i);
            KgdLogUtil.normal(PictorialMediator.TAG, "onUserSwitching userId = " + i + ", KeyguardUpdateMonitor.getCurrentUser() = " + KeyguardUpdateMonitor.getCurrentUser());
            if (KeyguardUpdateMonitor.getCurrentUser() == 0) {
                PictorialMediator.this.initStatusWhenShowingLocked();
                return;
            }
            Trace.traceBegin(8L, "PictorialMediator#onUserSwitching");
            PictorialMediator.this.closePictorialSwitch();
            PictorialMediator.this.closeConnection();
            PictorialMediator.this.unRegisterSwitchObserver();
            PictorialMediator.this.unRegisterPictorialObserver();
            Trace.traceEnd(8L);
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onUserSwitchComplete(int i) {
            super.onUserSwitchComplete(i);
            KgdLogUtil.normal(PictorialMediator.TAG, "onUserSwitchComplete userId = " + i);
            if (KeyguardUpdateMonitor.getCurrentUser() != 0) {
                return;
            }
            Trace.traceBegin(8L, "PictorialMediator#onUserSwitchComplete");
            if (PictorialMediator.this.mPictorialExist) {
                PictorialMediator.this.registerSwitchObserver();
            }
            PictorialMediator.this.registerPictorialObserver();
            PictorialMediator.this.openConnection();
            PictorialMediator.this.setDefaultSetting();
            Trace.traceEnd(8L);
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onScreenTurnedOff() {
            super.onScreenTurnedOff();
            PictorialMediator.this.openConnection();
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onStartedGoingToSleep(int i) {
            super.onStartedGoingToSleep(i);
            KgdLogUtil.normal(PictorialMediator.TAG, "onStartedGoingToSleep why = " + i);
            PictorialMediator pictorialMediator = PictorialMediator.this;
            pictorialMediator.actionSleep(i, pictorialMediator.inPictorialSlidePage() ? 2 : 1);
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onKeyguardVisibilityChanged(boolean z) {
            KgdLogUtil.normal(PictorialMediator.TAG, "onKeyguardVisibilityChanged showing = " + z);
            super.onKeyguardVisibilityChanged(z);
            if (!z && PictorialMediator.this.isMainSwitchOn() && !PictorialMediator.this.mPictorialServiceConnected && !PictorialMediator.this.mRegisteredPictorialImageObserver) {
                KgdLogUtil.normal(PictorialMediator.TAG, "check pictorial connect!");
                PictorialMediator.this.mHandler.removeCallbacks(PictorialMediator.this.mReloadPictorialRunnable);
                PictorialMediator.this.mReloadPictorialRunnable.run();
            }
            if (z || PictorialMediator.this.mKeyguardMonitor.isShowing()) {
                return;
            }
            PictorialMediator.this.actionUnlock(1, 1);
        }
    };
    private ContentObserver mPictorialImageObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialMediator.3
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            super.onChange(z);
            KgdLogUtil.normal(PictorialMediator.TAG, "mPictorialImageObserver onChange");
            PictorialMediator.this.obtainPictorialWallpaper(false, false);
        }
    };
    private ContentObserver mPictorialMessageViewObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialMediator.4
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            super.onChange(z);
            KgdLogUtil.normal(PictorialMediator.TAG, "mPictorialMessageViewObserver onChange");
            PictorialMediator.this.obtainPictorialMessageViewInfo();
        }
    };
    private ContentObserver mBackToKeyguardObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialMediator.5
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            super.onChange(z);
            KgdLogUtil.normal(PictorialMediator.TAG, "mBackToKeyguardObserver onChange");
            PictorialMediator.this.notifyBackToKeyguard();
        }
    };
    private ContentObserver mUnLockObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialMediator.6
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            super.onChange(z);
            KgdLogUtil.normal(PictorialMediator.TAG, "mUnLockObserver onChange");
            PictorialMediator.this.notifyUnlockKeyguard();
        }
    };
    private ContentObserver mMainSwitchObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialMediator.7
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            PictorialMediator.this.onChangeMainSwitchState();
        }
    };
    private ContentObserver mAutoPlaySwitchObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialMediator.8
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            PictorialMediator.this.onChangeAutoSwitchState();
        }
    };
    private ServiceConnection mConnection = new AnonymousClass9();
    private final Runnable mStopPictorialServiceRunnable = new Runnable() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialMediator.10
        @Override // java.lang.Runnable
        public void run() {
            if (!PictorialMediator.this.mPictorialServiceConnected) {
                KgdLogUtil.normal(PictorialMediator.TAG, "mStopPictorialServiceRunnable not connect, return");
                return;
            }
            try {
                KgdLogUtil.normal(PictorialMediator.TAG, "mStopPictorialServiceRunnable start");
                PictorialMediator.this.mPictorialServiceConnected = false;
                PictorialMediator.this.mContext.unbindService(PictorialMediator.this.mConnection);
                Intent intent = new Intent();
                intent.setAction(PictorialMediator.DECOUPLING_ACTION);
                intent.setPackage(PictorialMediator.PICTORIAL_PACKAGE_NAME);
                PictorialMediator.this.mContext.stopService(intent);
            } catch (Exception e) {
                KgdLogUtil.wraning(PictorialMediator.TAG, "e = " + e.toString());
            }
        }
    };
    private KeyguardMonitor mKeyguardMonitor = (KeyguardMonitor) Dependency.get(KeyguardMonitor.class);
    private PictorialWallpaperLoader mPictorialWallpaperLoader = PictorialWallpaperLoader.getInstance();

    public interface IPictorialMediatorCallback {
        default void onMessageViewInfoChanged(PictorialMessageViewInfo pictorialMessageViewInfo) {
        }

        default void onWallpaperChanged(List<PictorialWallpaperInfo> list, boolean z) {
        }
    }

    /* JADX INFO: renamed from: com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialMediator$1, reason: invalid class name */
    class AnonymousClass1 extends Handler {
        AnonymousClass1(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            int i = message.what;
            if (i == 1) {
                if (KeyguardUpdateMonitor.getCurrentUser() != message.arg1) {
                    KgdLogUtil.normal(PictorialMediator.TAG, "handleMessage obtain wallpaper no same id = KeyguardUpdateMonitor.getCurrentUser() = " + KeyguardUpdateMonitor.getCurrentUser() + ", fetchUserID = " + message.arg1);
                    return;
                }
                final List list = (List) message.obj;
                final boolean z = message.arg2 == 1;
                PictorialMediator.this.mCallbacks.forEach(new Consumer() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.-$$Lambda$PictorialMediator$1$2TvPoxhZz8oQUHdI4XfWM1hFfTw
                    @Override // java.util.function.Consumer
                    public final void accept(Object obj) {
                        ((PictorialMediator.IPictorialMediatorCallback) obj).onWallpaperChanged(list, z);
                    }
                });
                return;
            }
            if (i != 2) {
                return;
            }
            if (KeyguardUpdateMonitor.getCurrentUser() != message.arg1) {
                KgdLogUtil.normal(PictorialMediator.TAG, "handleMessage obtain message info no same id = KeyguardUpdateMonitor.getCurrentUser() = " + KeyguardUpdateMonitor.getCurrentUser() + ", fetchUserID = " + message.arg1);
                return;
            }
            final PictorialMessageViewInfo pictorialMessageViewInfo = (PictorialMessageViewInfo) message.obj;
            PictorialMediator.this.mCallbacks.forEach(new Consumer() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.-$$Lambda$PictorialMediator$1$884ZHm1zXQssWiAL1E1m8doMldU
                @Override // java.util.function.Consumer
                public final void accept(Object obj) {
                    ((PictorialMediator.IPictorialMediatorCallback) obj).onMessageViewInfoChanged(pictorialMessageViewInfo);
                }
            });
        }
    }

    public static PictorialMediator getInstance(Context context) {
        if (sInstance == null) {
            synchronized (PictorialMediator.class) {
                if (sInstance == null) {
                    sInstance = new PictorialMediator(context.getApplicationContext());
                }
            }
        }
        return sInstance;
    }

    private PictorialMediator(Context context) {
        boolean z = false;
        this.mContext = context.getApplicationContext();
        this.mDefaultDensityContext = KeyguardUtils.updateDisplayConfiguration(context);
        this.mUpdateMonitor = KeyguardUpdateMonitor.getInstance(context);
        this.mUpdateMonitor.lambda$registerCallback$4$KeyguardUpdateMonitor(this.mInfoCallback);
        if (!KeyguardFeatureOption.isSupportPictorial() && PictorialUtils.isPictorialInstalled(context)) {
            z = true;
        }
        this.mPictorialExist = z;
        this.mContentResolver = this.mContext.getContentResolver();
        initStatusWhenShowingLocked();
        if (this.mPictorialExist) {
            registerSwitchObserver();
            KeyguardThreadUtil.runOnWorkThread(new Runnable() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.-$$Lambda$PictorialMediator$Qn9wETVpDufXkvvG5Kq6OlmvLw4
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$new$0$PictorialMediator();
                }
            });
        }
        registerPictorialObserver();
        setDefaultSetting();
    }

    public /* synthetic */ void lambda$new$0$PictorialMediator() {
        this.mPictorialResources = PictorialUtils.getPictorialResource(this.mContext);
    }

    public void setViewMediatorCallback(ViewMediatorCallback viewMediatorCallback) {
        this.mViewMediatorCallback = viewMediatorCallback;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setDefaultSetting() {
        ContentResolver contentResolver = this.mContentResolver;
        Settings.System.putIntForUser(contentResolver, KEYGUARD_APK_SHOW_PICTORIAL, 1, KeyguardUpdateMonitor.getCurrentUser());
        Settings.System.putIntForUser(contentResolver, PICTORIAL_KEYGUARD_DECOUPLING_VERSION, 3, KeyguardUpdateMonitor.getCurrentUser());
    }

    public /* synthetic */ void lambda$new$1$PictorialMediator() {
        firstProviderService(false);
        registerPictorialObserver();
    }

    public void enablePictorialSwitch(boolean z) {
        KgdLogUtil.normal(TAG, "enablePictorialSwitch authorize = " + z + ", " + KeyguardUpdateMonitor.getCurrentUser());
        if (KeyguardUpdateMonitor.getCurrentUser() != 0) {
            return;
        }
        enableMainSwtich();
        enablePictorialAutoSwitch();
    }

    public void closePictorialSwitch() {
        closeMainSwtich();
        closePictorialAutoSwitch();
    }

    public void enableMainSwtich() {
        Settings.System.putIntForUser(this.mContentResolver, MAIN_SWITCH, 1, KeyguardUpdateMonitor.getCurrentUser());
        this.mMainSwitchOn = true;
    }

    public void closeMainSwtich() {
        Settings.System.putIntForUser(this.mContentResolver, MAIN_SWITCH, 0, KeyguardUpdateMonitor.getCurrentUser());
        this.mMainSwitchOn = false;
    }

    public void enablePictorialAutoSwitch() {
        Settings.System.putIntForUser(this.mContentResolver, AUTO_PLAY_SWITCH, 1, KeyguardUpdateMonitor.getCurrentUser());
        this.mAutoPlaySwitchOn = this.mMainSwitchOn;
    }

    public void closePictorialAutoSwitch() {
        Settings.System.putIntForUser(this.mContentResolver, AUTO_PLAY_SWITCH, 0, KeyguardUpdateMonitor.getCurrentUser());
        this.mAutoPlaySwitchOn = false;
    }

    public boolean isPictorialExist() {
        return this.mPictorialExist;
    }

    public Resources getPictorialResources() {
        Context context = this.mContext;
        if (context == null || !this.mPictorialExist) {
            return null;
        }
        if (this.mPictorialResources == null) {
            this.mPictorialResources = PictorialUtils.getPictorialResource(context);
        }
        return this.mPictorialResources;
    }

    public void registerCallback(IPictorialMediatorCallback iPictorialMediatorCallback) {
        if (iPictorialMediatorCallback == null) {
            KgdLogUtil.wraning(TAG, "registerCallback error as callback == null,check your methods if need");
        } else {
            if (this.mCallbacks.contains(iPictorialMediatorCallback)) {
                return;
            }
            this.mCallbacks.add(iPictorialMediatorCallback);
        }
    }

    public void unregisterCallback(IPictorialMediatorCallback iPictorialMediatorCallback) {
        if (iPictorialMediatorCallback != null && this.mCallbacks.contains(iPictorialMediatorCallback)) {
            this.mCallbacks.remove(iPictorialMediatorCallback);
        }
    }

    public void obtainPictorialWallpaper(final boolean z, final boolean z2) {
        if (isForBidToConnect()) {
            KgdLogUtil.normal(TAG, "obtainPictorialWallpaper isForBidToConnect, return");
        } else {
            if (!this.mPictorialServiceConnected) {
                KgdLogUtil.normal(TAG, "obtainPictorialWallpaper mPictorialServiceConnected is not, return");
                return;
            }
            KgdLogUtil.normal(TAG, "obtainPictorialWallpaper");
            final int currentUser = KeyguardUpdateMonitor.getCurrentUser();
            KeyguardThreadUtil.runOnWorkThread(new Runnable() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.-$$Lambda$PictorialMediator$YeuSQkcB_zY07BcTnmoaCINgTX0
                @Override // java.lang.Runnable
                public final void run() throws Throwable {
                    this.f$0.lambda$obtainPictorialWallpaper$2$PictorialMediator(currentUser, z, z2);
                }
            });
        }
    }

    public /* synthetic */ void lambda$obtainPictorialWallpaper$2$PictorialMediator(int i, boolean z, boolean z2) throws Throwable {
        if (i != KeyguardUpdateMonitor.getCurrentUser()) {
            KgdLogUtil.normal(TAG, "obtainPictorialWallpaper not same userID in runnable, return, userId = " + i + ", KeyguardUpdateMonitor.getCurrentUser() = " + KeyguardUpdateMonitor.getCurrentUser());
            return;
        }
        List<PictorialWallpaperInfo> pictorialImageDataList = getPictorialImageDataList(z);
        int i2 = 1;
        Message messageObtainMessage = this.mHandler.obtainMessage(1);
        messageObtainMessage.obj = pictorialImageDataList;
        messageObtainMessage.arg1 = i;
        if (z && !z2) {
            i2 = 0;
        }
        messageObtainMessage.arg2 = i2;
        this.mHandler.sendMessage(messageObtainMessage);
    }

    /* JADX WARN: Code duplicated, block: B:106:0x02d4  */
    /* JADX WARN: Code duplicated, block: B:112:0x02fe  */
    /* JADX WARN: Unreachable blocks removed: 2, instructions: 4 */
    private List<PictorialWallpaperInfo> getPictorialImageDataList(boolean z) throws Throwable {
        Cursor cursor;
        String str;
        long j;
        ArrayList arrayList;
        Cursor cursor2;
        String str2;
        String string;
        PictorialMediator pictorialMediator;
        boolean z2;
        PictorialMediator pictorialMediator2 = this;
        z = z;
        String str3 = PictorialUtils.DEFAULT_COLOR;
        String str4 = COPYRIGHT_DESC;
        String str5 = TAG;
        long jCurrentTimeMillis = System.currentTimeMillis();
        ArrayList arrayList2 = new ArrayList();
        try {
            ContentResolver contentResolver = pictorialMediator2.mContentResolver;
            Uri uri = PICTORIAL_IMAGE_URI;
            String[] strArr = new String[1];
            strArr[0] = z ? "1" : "0";
            Cursor cursorQuery = contentResolver.query(uri, null, "isLightFetch=?", strArr, null);
            if (cursorQuery == null) {
                if (cursorQuery != null) {
                    cursorQuery.close();
                }
                return null;
            }
            try {
                try {
                    if (cursorQuery.moveToFirst()) {
                        PictorialWallpaperInfo pictorialWallpaperInfo = null;
                        PictorialWallpaperInfo pictorialWallpaperInfo2 = null;
                        int i = 0;
                        while (true) {
                            Map<String, Object> cursorData = pictorialMediator2.getCursorData(cursorQuery);
                            String string2 = cursorQuery.getString(cursorQuery.getColumnIndex(IMAGE_ID));
                            String string3 = cursorQuery.getString(cursorQuery.getColumnIndex(GROUP_ID));
                            int i2 = cursorQuery.getInt(cursorQuery.getColumnIndex(GROUP_TYPE));
                            j = jCurrentTimeMillis;
                            try {
                                String string4 = cursorQuery.getString(cursorQuery.getColumnIndex(FILE_URI));
                                String string5 = cursorQuery.getString(cursorQuery.getColumnIndex(FILE_PATH));
                                PictorialWallpaperInfo pictorialWallpaperInfo3 = pictorialWallpaperInfo;
                                ArrayList arrayList3 = arrayList2;
                                if (cursorQuery.getColumnIndex(str4) != -1) {
                                    try {
                                        string = cursorQuery.getString(cursorQuery.getColumnIndex(str4));
                                    } catch (Exception e) {
                                        e = e;
                                        str = str5;
                                        cursor2 = cursorQuery;
                                        arrayList = arrayList3;
                                        try {
                                            str2 = str;
                                            KgdLogUtil.normal(str2, "Exception = " + e.getMessage());
                                            if (cursor2 != null) {
                                                cursor2.close();
                                            }
                                            KgdLogUtil.normal(str2, "getPictorialImageDataList cost time = " + (System.currentTimeMillis() - j) + ", isLightFetch = " + z);
                                            return arrayList;
                                        } catch (Throwable th) {
                                            th = th;
                                            cursor = cursor2;
                                            if (cursor != null) {
                                                cursor.close();
                                            }
                                            throw th;
                                        }
                                    }
                                } else {
                                    string = null;
                                }
                                try {
                                    String string6 = cursorQuery.getString(cursorQuery.getColumnIndex(CLICK_TEXT));
                                    String str6 = str4;
                                    String string7 = cursorQuery.getString(cursorQuery.getColumnIndex(WEB_URL));
                                    PictorialWallpaperInfo pictorialWallpaperInfo4 = pictorialWallpaperInfo2;
                                    String string8 = cursorQuery.getString(cursorQuery.getColumnIndex(INSTANT_APP));
                                    try {
                                        String string9 = cursorQuery.getString(cursorQuery.getColumnIndex(DEEP_LINK));
                                        String str7 = str3;
                                        String string10 = cursorQuery.getString(cursorQuery.getColumnIndex("title"));
                                        String string11 = cursorQuery.getString(cursorQuery.getColumnIndex(CONTENT));
                                        Cursor cursor3 = cursorQuery;
                                        try {
                                            PictorialWallpaperInfo pictorialWallpaperInfo5 = new PictorialWallpaperInfo();
                                            pictorialWallpaperInfo5.setCopyrightDesc(string);
                                            pictorialWallpaperInfo5.setImageId(string2);
                                            pictorialWallpaperInfo5.setGroupType(i2);
                                            pictorialWallpaperInfo5.setGroupId(string3);
                                            pictorialWallpaperInfo5.setFileUri(Uri.parse(string4));
                                            pictorialWallpaperInfo5.setFilePath(string5);
                                            pictorialWallpaperInfo5.setDataMap(cursorData);
                                            pictorialWallpaperInfo5.setClickText(string6);
                                            pictorialWallpaperInfo5.setWebUrl(string7);
                                            pictorialWallpaperInfo5.setInstantAppLink(string8);
                                            pictorialWallpaperInfo5.setDeepLink(string9);
                                            pictorialWallpaperInfo5.setTextTitle(string10);
                                            pictorialWallpaperInfo5.setTextContent(string11);
                                            KgdLogUtil.normal(str5, "getPictorialImageDataList : , index = " + i + ", " + pictorialWallpaperInfo5.getImageId() + ", content : " + pictorialWallpaperInfo5.getTextTitle() + " / " + pictorialWallpaperInfo5.getTextContent());
                                            if (i % 2 == 0) {
                                                pictorialWallpaperInfo5.setWallpaperType(PictorialWallpaperInfo.WallpaperType.COVER);
                                                pictorialMediator = this;
                                                cursor = cursor3;
                                                try {
                                                    try {
                                                        int size = pictorialMediator.getSize(cursor, TITLE_SIZE, 14);
                                                        int color2 = pictorialMediator.getColor(cursor, TITLE_COLOR, str7);
                                                        int size2 = pictorialMediator.getSize(cursor, CONTENT_SIZE, 14);
                                                        int color3 = pictorialMediator.getColor(cursor, CONTENT_COLOR, str7);
                                                        int i3 = cursor.getInt(cursor.getColumnIndex(VIEW_BUTTON_BACKGROUND));
                                                        Drawable pictorialDrawable = getPictorialDrawable(pictorialMediator.mContext, getPictorialResources(), i3, R.drawable.kgd_pictorial_click_more_btn);
                                                        int i4 = cursor.getInt(cursor.getColumnIndex(VIEW_BUTTON_PRESSED_ID));
                                                        Drawable pictorialDrawable2 = getPictorialDrawable(pictorialMediator.mContext, getPictorialResources(), i4, R.drawable.kgd_pictorial_click_more_btn);
                                                        int size3 = pictorialMediator.getSize(cursor, VIEW_BUTTON_SIZE, 10);
                                                        str7 = str7;
                                                        int color4 = pictorialMediator.getColor(cursor, VIEW_BUTTON_COLOR, PictorialUtils.DEFAULT_BUTTON_COLOR);
                                                        str = str5;
                                                        try {
                                                            int size4 = pictorialMediator.getSize(cursor, VIEW_BUTTON_MARGIN_LEFT, 0);
                                                            pictorialWallpaperInfo5.setTitleSize(size);
                                                            pictorialWallpaperInfo5.setTitleColor(color2);
                                                            pictorialWallpaperInfo5.setContentSize(size2);
                                                            pictorialWallpaperInfo5.setContentColor(color3);
                                                            pictorialWallpaperInfo5.setMoreButtonBgRes(i3);
                                                            pictorialWallpaperInfo5.setMoreButtonPressedBgRes(i4);
                                                            pictorialWallpaperInfo5.setMoreButtonBg(pictorialDrawable);
                                                            pictorialWallpaperInfo5.setMoreButtonPressedBg(pictorialDrawable2);
                                                            pictorialWallpaperInfo5.setMoreButtonSize(size3);
                                                            pictorialWallpaperInfo5.setMoreButtonColor(color4);
                                                            pictorialWallpaperInfo5.setMoreButtonMarginLeft(size4);
                                                            PictorialUtils.fitPictorialDetailsIntent(pictorialMediator.mContext, pictorialWallpaperInfo5);
                                                            z = z;
                                                            if (!z && i == 0) {
                                                                try {
                                                                    pictorialWallpaperInfo5.setWallpaperDrawable(pictorialMediator.mPictorialWallpaperLoader.loadWallpaperSync(pictorialMediator.mContext, pictorialWallpaperInfo5, true));
                                                                } catch (Exception e2) {
                                                                    e = e2;
                                                                    cursor2 = cursor;
                                                                    arrayList = arrayList3;
                                                                    str2 = str;
                                                                    KgdLogUtil.normal(str2, "Exception = " + e.getMessage());
                                                                    if (cursor2 != null) {
                                                                        cursor2.close();
                                                                    }
                                                                }
                                                            }
                                                            try {
                                                                if (PictorialUtils.isSameImage(pictorialWallpaperInfo4, pictorialWallpaperInfo5) && pictorialWallpaperInfo4.getWallpaperDrawable() != null) {
                                                                    pictorialWallpaperInfo5.copyWallpaperDrawable(pictorialWallpaperInfo4);
                                                                }
                                                                arrayList = arrayList3;
                                                                try {
                                                                    arrayList.add(pictorialWallpaperInfo5);
                                                                    pictorialWallpaperInfo = pictorialWallpaperInfo5;
                                                                    z2 = false;
                                                                    pictorialWallpaperInfo2 = null;
                                                                } catch (Exception e3) {
                                                                    e = e3;
                                                                    cursor2 = cursor;
                                                                    str2 = str;
                                                                    KgdLogUtil.normal(str2, "Exception = " + e.getMessage());
                                                                    if (cursor2 != null) {
                                                                        cursor2.close();
                                                                    }
                                                                }
                                                            } catch (Exception e4) {
                                                                e = e4;
                                                                arrayList = arrayList3;
                                                                cursor2 = cursor;
                                                                str2 = str;
                                                                KgdLogUtil.normal(str2, "Exception = " + e.getMessage());
                                                                if (cursor2 != null) {
                                                                    cursor2.close();
                                                                }
                                                                KgdLogUtil.normal(str2, "getPictorialImageDataList cost time = " + (System.currentTimeMillis() - j) + ", isLightFetch = " + z);
                                                                return arrayList;
                                                            }
                                                        } catch (Exception e5) {
                                                            e = e5;
                                                            z = z;
                                                        }
                                                    } catch (Throwable th2) {
                                                        th = th2;
                                                        if (cursor != null) {
                                                            cursor.close();
                                                        }
                                                        throw th;
                                                    }
                                                } catch (Exception e6) {
                                                    e = e6;
                                                    str = str5;
                                                    arrayList = arrayList3;
                                                    cursor2 = cursor;
                                                    str2 = str;
                                                    KgdLogUtil.normal(str2, "Exception = " + e.getMessage());
                                                    if (cursor2 != null) {
                                                        cursor2.close();
                                                    }
                                                    KgdLogUtil.normal(str2, "getPictorialImageDataList cost time = " + (System.currentTimeMillis() - j) + ", isLightFetch = " + z);
                                                    return arrayList;
                                                }
                                            } else {
                                                pictorialMediator = this;
                                                z = z;
                                                cursor = cursor3;
                                                str = str5;
                                                arrayList = arrayList3;
                                                if (i % 2 != 1 || pictorialWallpaperInfo3 == null) {
                                                    z2 = false;
                                                    pictorialWallpaperInfo = pictorialWallpaperInfo3;
                                                    pictorialWallpaperInfo2 = pictorialWallpaperInfo4;
                                                } else {
                                                    pictorialWallpaperInfo5.setWallpaperType(PictorialWallpaperInfo.WallpaperType.NEXT);
                                                    pictorialWallpaperInfo3.setNextWallpaper(pictorialWallpaperInfo5);
                                                    if (z || i != 1) {
                                                        z2 = false;
                                                    } else {
                                                        z2 = false;
                                                        pictorialWallpaperInfo5.setWallpaperDrawable(pictorialMediator.mPictorialWallpaperLoader.loadWallpaperSync(pictorialMediator.mContext, pictorialWallpaperInfo5, false));
                                                    }
                                                    pictorialWallpaperInfo2 = pictorialWallpaperInfo5;
                                                    pictorialWallpaperInfo = null;
                                                }
                                            }
                                            i++;
                                            if (!cursor.moveToNext()) {
                                                break;
                                            }
                                            pictorialMediator2 = pictorialMediator;
                                            cursorQuery = cursor;
                                            jCurrentTimeMillis = j;
                                            str4 = str6;
                                            str3 = str7;
                                            arrayList2 = arrayList;
                                            str5 = str;
                                        } catch (Exception e7) {
                                            e = e7;
                                            cursor = cursor3;
                                        } catch (Throwable th3) {
                                            th = th3;
                                            cursor = cursor3;
                                        }
                                    } catch (Exception e8) {
                                        e = e8;
                                        z = z;
                                        str = str5;
                                        cursor = cursorQuery;
                                        arrayList = arrayList3;
                                        cursor2 = cursor;
                                        str2 = str;
                                        KgdLogUtil.normal(str2, "Exception = " + e.getMessage());
                                        if (cursor2 != null) {
                                            cursor2.close();
                                        }
                                        KgdLogUtil.normal(str2, "getPictorialImageDataList cost time = " + (System.currentTimeMillis() - j) + ", isLightFetch = " + z);
                                        return arrayList;
                                    }
                                } catch (Exception e9) {
                                    e = e9;
                                }
                            } catch (Exception e10) {
                                e = e10;
                                str = str5;
                                arrayList = arrayList2;
                                cursor = cursorQuery;
                                cursor2 = cursor;
                                str2 = str;
                                KgdLogUtil.normal(str2, "Exception = " + e.getMessage());
                                if (cursor2 != null) {
                                    cursor2.close();
                                }
                                KgdLogUtil.normal(str2, "getPictorialImageDataList cost time = " + (System.currentTimeMillis() - j) + ", isLightFetch = " + z);
                                return arrayList;
                            }
                        }
                    } else {
                        str = TAG;
                        j = jCurrentTimeMillis;
                        arrayList = arrayList2;
                        cursor = cursorQuery;
                    }
                    if (cursor != null) {
                        cursor.close();
                    }
                    str2 = str;
                } catch (Exception e11) {
                    e = e11;
                    str = str5;
                    j = jCurrentTimeMillis;
                }
                KgdLogUtil.normal(str2, "getPictorialImageDataList cost time = " + (System.currentTimeMillis() - j) + ", isLightFetch = " + z);
                return arrayList;
            } catch (Throwable th4) {
                th = th4;
                cursor = cursorQuery;
            }
        } catch (Exception e12) {
            e = e12;
            str = TAG;
            j = jCurrentTimeMillis;
            arrayList = arrayList2;
            cursor2 = null;
        } catch (Throwable th5) {
            th = th5;
            cursor = null;
        }
    }

    private int getSize(Cursor cursor, String str, int i) {
        int i2 = cursor.getInt(cursor.getColumnIndex(str));
        if (i2 > 0) {
            return PictorialUtils.dp2px(this.mDefaultDensityContext, i2);
        }
        return PictorialUtils.dp2px(this.mDefaultDensityContext, i);
    }

    private int getColor(Cursor cursor, String str, String str2) {
        try {
            int color2 = Color.parseColor(cursor.getString(cursor.getColumnIndex(str)));
            return color2 == -1 ? Color.parseColor(str2) : color2;
        } catch (Exception unused) {
            return Color.parseColor(str2);
        }
    }

    public Map<String, Object> getCursorData(Cursor cursor) {
        HashMap map = new HashMap(cursor.getColumnCount());
        for (String str : cursor.getColumnNames()) {
            int columnIndex = cursor.getColumnIndex(str);
            int type = cursor.getType(columnIndex);
            if (type == 0) {
                map.put(str, null);
            } else if (type == 1) {
                map.put(str, Long.valueOf(cursor.getLong(columnIndex)));
            } else if (type == 2) {
                map.put(str, Float.valueOf(cursor.getFloat(columnIndex)));
            } else if (type == 3) {
                map.put(str, cursor.getString(columnIndex));
            } else if (type == 4) {
                map.put(str, cursor.getBlob(columnIndex));
            }
        }
        return map;
    }

    public void obtainPictorialMessageViewInfo() {
        if (isForBidToConnect()) {
            KgdLogUtil.normal(TAG, "obtainPictorialMessageViewInfo isForBidToConnect, return");
            return;
        }
        KgdLogUtil.normal(TAG, "obtainPictorialMessageViewInfo");
        final int currentUser = KeyguardUpdateMonitor.getCurrentUser();
        KeyguardThreadUtil.runOnWorkThread(new Runnable() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.-$$Lambda$PictorialMediator$GxpK3OwYp698c_Waqa_XIqNT7JM
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$obtainPictorialMessageViewInfo$3$PictorialMediator(currentUser);
            }
        });
    }

    public /* synthetic */ void lambda$obtainPictorialMessageViewInfo$3$PictorialMediator(int i) {
        if (i != KeyguardUpdateMonitor.getCurrentUser()) {
            KgdLogUtil.normal(TAG, "obtainPictorialMessageViewInfo not same userID in runnable, return, userId = " + i + ", KeyguardUpdateMonitor.getCurrentUser() = " + KeyguardUpdateMonitor.getCurrentUser());
            return;
        }
        PictorialMessageViewInfo pictorialMessageViewInfo = this.mPictorialServiceConnected ? getPictorialMessageViewInfo() : null;
        if (pictorialMessageViewInfo != null) {
            saveViewStateInfoToSP(new PictorialMessageViewInfo(pictorialMessageViewInfo));
        } else {
            pictorialMessageViewInfo = getViewStateInfoFromSP();
        }
        if (pictorialMessageViewInfo == null) {
            KgdLogUtil.normal(TAG, "obtainPictorialMessageViewInfo viewInfo is null, return");
            return;
        }
        Message messageObtainMessage = this.mHandler.obtainMessage(2);
        messageObtainMessage.obj = pictorialMessageViewInfo;
        messageObtainMessage.arg1 = i;
        this.mHandler.sendMessage(messageObtainMessage);
    }

    /* JADX WARN: Code duplicated, block: B:47:0x00eb  */
    private PictorialMessageViewInfo getPictorialMessageViewInfo() throws Throwable {
        Cursor cursorQuery;
        Cursor cursor = null;
        try {
            try {
                cursorQuery = this.mContentResolver.query(MESSAGE_VIEW_SHOW_URL, null, null, null, null);
                if (cursorQuery == null) {
                    if (cursorQuery != null) {
                        cursorQuery.close();
                    }
                    return null;
                }
                try {
                    if (!cursorQuery.moveToFirst()) {
                        if (cursorQuery != null) {
                        }
                        return null;
                    }
                    boolean z = cursorQuery.getInt(cursorQuery.getColumnIndex(MESSAGE_VIEW_SHOW)) == 1;
                    boolean z2 = cursorQuery.getInt(cursorQuery.getColumnIndex(RED_DOT_SHOW)) == 1;
                    int size = getSize(cursorQuery, RED_DOT_MARGIN_START, 0);
                    int size2 = getSize(cursorQuery, RED_DOT_MARGIN_TOP, 0);
                    int size3 = getSize(cursorQuery, RED_DOT_RADIUS, 0);
                    boolean z3 = cursorQuery.getInt(cursorQuery.getColumnIndex(ENTRY_SHOW)) == 1;
                    int i = cursorQuery.getInt(cursorQuery.getColumnIndex(ENTRY_SHOW_IMAGE_ID));
                    Drawable pictorialDrawable = getPictorialDrawable(this.mContext, getPictorialResources(), i, R.drawable.kgd_pictorial_colorui_tips);
                    boolean z4 = cursorQuery.getInt(cursorQuery.getColumnIndex(FIRST_ANIMATION_SHOW)) == 1;
                    boolean z5 = cursorQuery.getInt(cursorQuery.getColumnIndex(PROMPT_ANIMATION_SHOW)) == 1;
                    PictorialMessageViewInfo pictorialMessageViewInfo = new PictorialMessageViewInfo();
                    pictorialMessageViewInfo.setMessageViewShow(z);
                    pictorialMessageViewInfo.setRedDotShow(z2);
                    pictorialMessageViewInfo.setEntryShow(z3);
                    pictorialMessageViewInfo.setFirstAnimationShow(z4);
                    pictorialMessageViewInfo.setPromptAnimationShow(z5);
                    pictorialMessageViewInfo.setEntryDrawable(pictorialDrawable);
                    pictorialMessageViewInfo.setEntryDrawableRes(i);
                    pictorialMessageViewInfo.setRedPointMarginLeft(size);
                    pictorialMessageViewInfo.setRedPointMarginTop(size2);
                    pictorialMessageViewInfo.setRedPointR(size3);
                    if (cursorQuery != null) {
                        cursorQuery.close();
                    }
                    return pictorialMessageViewInfo;
                } catch (Exception e) {
                    e = e;
                    KgdLogUtil.normal(TAG, "Exception = " + e.getMessage());
                    if (cursorQuery != null) {
                    }
                    return null;
                }
                cursorQuery.close();
                return null;
            } catch (Exception e2) {
                e = e2;
                cursorQuery = null;
            } catch (Throwable th) {
                th = th;
                if (0 != 0) {
                    cursor.close();
                }
                throw th;
            }
        } catch (Throwable th2) {
            th = th2;
            if (0 != 0) {
                cursor.close();
            }
            throw th;
        }
    }

    public static Drawable getPictorialDrawable(Context context, Resources resources, int i, int i2) {
        if (resources == null) {
            return context.getResources().getDrawable(i2, null);
        }
        try {
            Drawable drawable = resources.getDrawable(i, null);
            return drawable == null ? context.getResources().getDrawable(i2, null) : drawable;
        } catch (Exception e) {
            KgdLogUtil.normal(TAG, "getPictorialDrawable e : " + e);
            return context.getResources().getDrawable(i2, null);
        }
    }

    private void saveViewStateInfoToSP(PictorialMessageViewInfo pictorialMessageViewInfo) {
        String json;
        SharedPreferences sharedPreferences = this.mContext.getSharedPreferences(SP_FILE_NAME, 0);
        Gson gsonCreate = new GsonBuilder().setExclusionStrategies(new PictorialMessageViewInfo.SkipStrategy()).create();
        try {
            pictorialMessageViewInfo.setFirstAnimationShow(false);
            pictorialMessageViewInfo.setPromptAnimationShow(false);
            pictorialMessageViewInfo.setRedDotShow(false);
            json = gsonCreate.toJson(pictorialMessageViewInfo, PictorialMessageViewInfo.class);
        } catch (Exception e) {
            KgdLogUtil.normal(TAG, "Exception = " + e.getMessage());
            json = null;
        }
        if (TextUtils.isEmpty(json)) {
            return;
        }
        SharedPreferences.Editor editorEdit = sharedPreferences.edit();
        editorEdit.putString(VIEW_STATE_INFO, json);
        editorEdit.apply();
    }

    private PictorialMessageViewInfo getViewStateInfoFromSP() {
        try {
            PictorialMessageViewInfo pictorialMessageViewInfo = (PictorialMessageViewInfo) new GsonBuilder().setExclusionStrategies(new PictorialMessageViewInfo.SkipStrategy()).create().fromJson(this.mContext.getSharedPreferences(SP_FILE_NAME, 0).getString(VIEW_STATE_INFO, ""), PictorialMessageViewInfo.class);
            if (pictorialMessageViewInfo == null) {
                return null;
            }
            pictorialMessageViewInfo.setEntryDrawable(getPictorialDrawable(this.mContext, getPictorialResources(), pictorialMessageViewInfo.getEntryDrawableRes(), R.drawable.kgd_pictorial_colorui_tips));
            return pictorialMessageViewInfo;
        } catch (Exception e) {
            KgdLogUtil.normal(TAG, "Exception = " + e.getMessage());
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyBackToKeyguard() {
        KgdLogUtil.normal(TAG, "notifyBackToKeyguard");
        if (isForBidToConnect()) {
            KgdLogUtil.normal(TAG, "notifyBackToKeyguard isForBidToConnect return");
            return;
        }
        PictorialStateWatcher.getInstance().dispatchBackToKeyguard();
        if (this.mViewMediatorCallback == null || this.mKeyguardMonitor.isShowing()) {
            return;
        }
        this.mViewMediatorCallback.doKeyguardNotifyLock();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyUnlockKeyguard() {
        KgdLogUtil.normal(TAG, "notifyUnlockKeyguard");
        if (!isMainSwitchOn()) {
            KgdLogUtil.normal(TAG, "notifyUnlockKeyguard isMainSwitchOn is off");
        } else {
            PictorialStateWatcher.getInstance().dispatchUnLockKeyguard();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void registerPictorialObserver() {
        if (isForBidToConnect()) {
            KgdLogUtil.normal(TAG, "isForBidToConnect, return");
            return;
        }
        try {
            if (!this.mRegisteredPictorialImageObserver) {
                this.mContentResolver.registerContentObserver(PICTORIAL_IMAGE_URI, true, this.mPictorialImageObserver);
                this.mContentResolver.registerContentObserver(MESSAGE_VIEW_SHOW_URL, true, this.mPictorialMessageViewObserver);
                this.mContentResolver.registerContentObserver(KEYGUARD_POPBACK_ANIMATION_URI, true, this.mBackToKeyguardObserver);
                this.mContentResolver.registerContentObserver(KEYGUARD_UNLOCK_NOTIFICATION_URL, true, this.mUnLockObserver);
            }
            this.mRegisteredPictorialImageObserver = true;
        } catch (Exception e) {
            KgdLogUtil.normal(TAG, "Exception = " + e.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void unRegisterPictorialObserver() {
        try {
            if (this.mRegisteredPictorialImageObserver) {
                this.mContentResolver.unregisterContentObserver(this.mPictorialImageObserver);
                this.mContentResolver.unregisterContentObserver(this.mPictorialMessageViewObserver);
                this.mContentResolver.unregisterContentObserver(this.mBackToKeyguardObserver);
                this.mContentResolver.unregisterContentObserver(this.mUnLockObserver);
            }
            this.mRegisteredPictorialImageObserver = false;
        } catch (Exception e) {
            KgdLogUtil.normal(TAG, "Exception = " + e.getMessage());
        }
    }

    public boolean isMainSwitchOn() {
        return this.mMainSwitchOn;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getMainSwitchState() {
        int switchStatusFromSettings = getSwitchStatusFromSettings(MAIN_SWITCH);
        if (switchStatusFromSettings == -1) {
            return 0;
        }
        return switchStatusFromSettings;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onChangeMainSwitchState() {
        int mainSwitchState = getMainSwitchState();
        int autoPlaySwitchState = getAutoPlaySwitchState();
        StringBuilder sb = new StringBuilder();
        sb.append("Pictorial switch change, mainSwitchState = ");
        sb.append(mainSwitchState == 1);
        sb.append(", autoPlaySwitchState = ");
        sb.append(autoPlaySwitchState == 1);
        KgdLogUtil.normal(TAG, sb.toString());
        this.mMainSwitchOn = mainSwitchState == 1;
        this.mAutoPlaySwitchOn = autoPlaySwitchState == 1;
        if (this.mMainSwitchOn) {
            registerPictorialObserver();
            firstProviderService(false);
            obtainPictorialMessageViewInfo();
        } else {
            unRegisterPictorialObserver();
            stopProviderService();
        }
        PictorialStateWatcher.getInstance().dispatchPictorialMainSwitchChange(this.mMainSwitchOn);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onChangeAutoSwitchState() {
        int autoPlaySwitchState = getAutoPlaySwitchState();
        int mainSwitchState = getMainSwitchState();
        boolean zIsDefaultKeyguardInSettings = KeyguardUtils.isDefaultKeyguardInSettings(this.mContext);
        StringBuilder sb = new StringBuilder();
        sb.append("Pictorial auto play switch change, autoPlaySwitchState = ");
        boolean z = false;
        sb.append(autoPlaySwitchState == 1);
        sb.append(", mainSwitchState = ");
        sb.append(mainSwitchState == 1);
        sb.append(", isDefaultKeyguard = ");
        sb.append(zIsDefaultKeyguardInSettings);
        KgdLogUtil.normal(TAG, sb.toString());
        this.mMainSwitchOn = mainSwitchState == 1;
        if (autoPlaySwitchState == 1 && mainSwitchState == 1 && zIsDefaultKeyguardInSettings) {
            z = true;
        }
        this.mAutoPlaySwitchOn = z;
        if (this.mAutoPlaySwitchOn) {
            obtainPictorialMessageViewInfo();
        }
        PictorialStateWatcher.getInstance().dispatchPictorialAutoSwitchChange(this.mAutoPlaySwitchOn);
    }

    public void registerSwitchObserver() {
        try {
            if (!this.mRegisterSwitchObserver) {
                this.mContentResolver.registerContentObserver(Settings.System.getUriFor(MAIN_SWITCH), true, this.mMainSwitchObserver);
                this.mContentResolver.registerContentObserver(Settings.System.getUriFor(AUTO_PLAY_SWITCH), true, this.mAutoPlaySwitchObserver);
            }
            this.mRegisterSwitchObserver = true;
        } catch (Exception e) {
            KgdLogUtil.normal(TAG, "Exception = " + e.getMessage());
        }
    }

    public void unRegisterSwitchObserver() {
        try {
            if (this.mRegisterSwitchObserver) {
                this.mContentResolver.unregisterContentObserver(this.mMainSwitchObserver);
                this.mContentResolver.unregisterContentObserver(this.mAutoPlaySwitchObserver);
            }
            this.mRegisterSwitchObserver = false;
        } catch (Exception e) {
            KgdLogUtil.normal(TAG, "Exception = " + e.getMessage());
        }
    }

    public void destroy() {
        this.mCallbacks.clear();
        stopObserver();
        clearInstance();
        this.mExposureStart = false;
        this.mViewMediatorCallback = null;
    }

    private static void clearInstance() {
        sInstance = null;
    }

    public void stopObserver() {
        if (this.mContext != null) {
            this.mContentResolver.unregisterContentObserver(this.mMainSwitchObserver);
            this.mContentResolver.unregisterContentObserver(this.mAutoPlaySwitchObserver);
            if (this.mRegisteredPictorialImageObserver) {
                this.mContentResolver.unregisterContentObserver(this.mPictorialImageObserver);
            }
        }
    }

    public boolean isAutoPlaySwitchOn() {
        return this.mAutoPlaySwitchOn;
    }

    private int getAutoPlaySwitchState() {
        int switchStatusFromSettings = getSwitchStatusFromSettings(AUTO_PLAY_SWITCH);
        if (switchStatusFromSettings == -1) {
            return 0;
        }
        return switchStatusFromSettings;
    }

    private int getSwitchStatusFromSettings(String str) {
        try {
            return Settings.System.getIntForUser(this.mContentResolver, str, KeyguardUpdateMonitor.getCurrentUser());
        } catch (Settings.SettingNotFoundException unused) {
            KgdLogUtil.wraning(TAG, "getPictorialSwitchState switch = " + str + "  SettingNotFoundException return = -1");
            return -1;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initStatusWhenShowingLocked() {
        boolean z = false;
        this.mMainSwitchOn = KeyguardUpdateMonitor.getCurrentUser() == 0 && getMainSwitchState() == 1;
        if (KeyguardUpdateMonitor.getCurrentUser() == 0 && this.mMainSwitchOn && getAutoPlaySwitchState() == 1) {
            z = true;
        }
        this.mAutoPlaySwitchOn = z;
    }

    private boolean isForBidToConnect() {
        return (this.mPictorialExist && this.mUpdateMonitor.isUserUnlock() && this.mUpdateMonitor.isDeviceProvisioned() && isMainSwitchOn() && !KeyguardUtils.isSystemFbeMode(this.mContext) && KeyguardUpdateMonitor.getCurrentUser() == 0) ? false : true;
    }

    public void openConnection() {
        firstProviderService(false);
    }

    public void closeConnection() {
        stopProviderService();
    }

    /* JADX INFO: renamed from: com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialMediator$9, reason: invalid class name */
    class AnonymousClass9 implements ServiceConnection {
        AnonymousClass9() {
        }

        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            KeyguardThreadUtil.removeCallbacksInWorkThread(PictorialMediator.this.mStartPictorialServiceRunnable);
            KgdLogUtil.normal(PictorialMediator.TAG, "onServiceConnected to Pictorial service");
            PictorialMediator.this.mPictorialServiceConnected = true;
            PictorialMediator.this.obtainPictorialWallpaper(true, true);
            PictorialMediator.this.obtainPictorialMessageViewInfo();
            PictorialMediator.this.mPictorialResources = null;
            KeyguardThreadUtil.runOnWorkThread(new Runnable() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.-$$Lambda$PictorialMediator$9$sDGHSRRDJEPOfjPo5NKx0MTA1gY
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onServiceConnected$0$PictorialMediator$9();
                }
            });
        }

        public /* synthetic */ void lambda$onServiceConnected$0$PictorialMediator$9() {
            PictorialMediator pictorialMediator = PictorialMediator.this;
            pictorialMediator.mPictorialResources = PictorialUtils.getPictorialResource(pictorialMediator.mContext);
        }

        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName componentName) {
            KgdLogUtil.normal(PictorialMediator.TAG, "onServiceDisconnected to Pictorial service");
            PictorialMediator.this.mPictorialServiceConnected = false;
            PictorialMediator.this.mPictorialResources = null;
            PictorialMediator.this.openConnection();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void firstProviderService(boolean z) {
        if (this.mPictorialServiceConnected) {
            return;
        }
        if (isForBidToConnect()) {
            KgdLogUtil.normal(TAG, "firstProviderService, isForBidToConnect() is false, return");
        } else {
            if (KeyguardThreadUtil.hasSameTaskInWorkLooper(this.mStartPictorialServiceRunnable)) {
                KgdLogUtil.normal(TAG, "firstProviderService hasSameTaskInWorkLooper, return");
                return;
            }
            KgdLogUtil.normal(TAG, "firstProviderService begin");
            this.mStartPictorialServiceRunnable.setDeviceProvisioned(z);
            KeyguardThreadUtil.runOnWorkThread(this.mStartPictorialServiceRunnable);
        }
    }

    private class StartPictorialServiceRunnable implements Runnable {
        private boolean mDeviceProvisioned;

        private StartPictorialServiceRunnable() {
        }

        /* synthetic */ StartPictorialServiceRunnable(PictorialMediator pictorialMediator, AnonymousClass1 anonymousClass1) {
            this();
        }

        public void setDeviceProvisioned(boolean z) {
            this.mDeviceProvisioned = z;
        }

        @Override // java.lang.Runnable
        public void run() {
            boolean zIsDeviceProvisioned = KeyguardUpdateMonitor.getInstance(PictorialMediator.this.mContext).isDeviceProvisioned();
            if (this.mDeviceProvisioned || zIsDeviceProvisioned) {
                if (!PictorialMediator.this.mPictorialServiceConnected) {
                    if (PictorialMediator.this.mPictorialExist) {
                        if (1 != PictorialMediator.this.getMainSwitchState()) {
                            KgdLogUtil.normal(PictorialMediator.TAG, "mStartPictorialServiceRunnable getMainSwitchState is off, return");
                            return;
                        }
                        Intent intent = new Intent();
                        intent.setAction(PictorialMediator.DECOUPLING_ACTION);
                        intent.setPackage(PictorialMediator.PICTORIAL_PACKAGE_NAME);
                        try {
                            KgdLogUtil.normal(PictorialMediator.TAG, "mStartPictorialServiceRunnable start");
                            PictorialMediator.this.mContext.bindService(intent, PictorialMediator.this.mConnection, 1);
                            return;
                        } catch (Exception e) {
                            KgdLogUtil.wraning(PictorialMediator.TAG, "mStartPictorialServiceRunnable Exception = " + e);
                            return;
                        }
                    }
                    KgdLogUtil.normal(PictorialMediator.TAG, "StartPictorialServiceRunnable mPictorialExist is not, return");
                    return;
                }
                KgdLogUtil.normal(PictorialMediator.TAG, "StartPictorialServiceRunnable already connect, return");
                return;
            }
            KgdLogUtil.normal(PictorialMediator.TAG, "StartPictorialServiceRunnable mDeviceProvisioned is false");
        }
    }

    private void stopProviderService() {
        KgdLogUtil.normal(TAG, "stopProviderService begin");
        if (!this.mPictorialServiceConnected) {
            KgdLogUtil.normal(TAG, "stopProviderService not connect, return");
        } else if (KeyguardThreadUtil.hasSameTaskInWorkLooper(this.mStopPictorialServiceRunnable)) {
            KgdLogUtil.normal(TAG, "stopProviderService hasSameTaskInWorkLooper, return");
        } else {
            KeyguardThreadUtil.runOnWorkThread(this.mStopPictorialServiceRunnable);
        }
    }

    public void notifyFirstAnimationAlreadyShow() {
        KgdLogUtil.normal(TAG, "notifyFirstAnimationAlreadyShow");
        modifyMessageViewInfo(FIRST_ANIMATION_SHOW, 0);
    }

    public void notifyRedDotAlreadyShow() {
        KgdLogUtil.normal(TAG, "notifyRedDotAlreadyShow");
        modifyMessageViewInfo(RED_DOT_SHOW, 0);
    }

    public void notifyPromptAnimationAlreadyShow() {
        KgdLogUtil.normal(TAG, "notifyPromptAnimationAlreadyShow");
        modifyMessageViewInfo(PROMPT_ANIMATION_SHOW, 0);
    }

    private void modifyMessageViewInfo(String str, int i) {
        if (this.mPictorialServiceConnected && !isForBidToConnect()) {
            final ContentValues contentValues = new ContentValues();
            contentValues.put(str, Integer.valueOf(i));
            KeyguardThreadUtil.runOnWorkThread(new Runnable() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.-$$Lambda$PictorialMediator$-FHlR7-HQt3XRQ20tPCgbAevabA
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$modifyMessageViewInfo$4$PictorialMediator(contentValues);
                }
            });
        }
    }

    public /* synthetic */ void lambda$modifyMessageViewInfo$4$PictorialMediator(ContentValues contentValues) {
        try {
            this.mContentResolver.update(MESSAGE_VIEW_SHOW_URL, contentValues, null, null);
        } catch (Exception e) {
            KgdLogUtil.wraning(TAG, "e = " + e.toString());
        }
    }

    public void notifyBackFingerUnlock() {
        if (isForBidToConnect()) {
            return;
        }
        KgdLogUtil.normal(TAG, "notifyBackFingerUnlock");
        final ContentValues contentValues = new ContentValues();
        contentValues.put(KEYGUARD_UNLOCK_BY_BACK_FINGER, (Integer) 1);
        KeyguardThreadUtil.runOnWorkThread(new Runnable() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.-$$Lambda$PictorialMediator$48DbBKwtkwt7baqPq39NsyDM054
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$notifyBackFingerUnlock$5$PictorialMediator(contentValues);
            }
        });
    }

    public /* synthetic */ void lambda$notifyBackFingerUnlock$5$PictorialMediator(ContentValues contentValues) {
        try {
            this.mContentResolver.update(KEYGUARD_BACK_FINGER_UNLOCK_URI, contentValues, null, null);
        } catch (Exception e) {
            KgdLogUtil.wraning(TAG, "e = " + e.toString());
        }
    }

    public void notifyPictorialFinish(boolean z) {
        if (isForBidToConnect()) {
            return;
        }
        KgdLogUtil.normal(TAG, "notifyPictorialFinish");
        final ContentValues contentValues = new ContentValues();
        contentValues.put(KEYGUARD_NOTIFY_FINISH, (Integer) 1);
        KeyguardThreadUtil.runOnWorkThread(new Runnable() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.-$$Lambda$PictorialMediator$R639gMiVDNPYCOykecUMcxy9xAM
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$notifyPictorialFinish$6$PictorialMediator(contentValues);
            }
        });
    }

    public /* synthetic */ void lambda$notifyPictorialFinish$6$PictorialMediator(ContentValues contentValues) {
        try {
            this.mContentResolver.update(KEYGUARD_NOTIFY_FINISH_URL, contentValues, null, null);
        } catch (Exception e) {
            KgdLogUtil.wraning(TAG, "e = " + e.toString());
        }
    }

    public void notifyEntryPictorialSlidePage(boolean z) {
        this.mEntryPictorialSlidePage = z;
    }

    public boolean inPictorialSlidePage() {
        return this.mEntryPictorialSlidePage;
    }

    private void reportStatisticData(final ContentValues contentValues) {
        if (!contentValues.isEmpty() && this.mPictorialServiceConnected) {
            if (isForBidToConnect()) {
                KgdLogUtil.normal(TAG, "reportStatisticData, isForBidToConnect() is true, return");
            } else {
                KeyguardThreadUtil.runOnWorkThread(new Runnable() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.-$$Lambda$PictorialMediator$TUNQA9BimXPNiFNJAPShiOHboV0
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$reportStatisticData$7$PictorialMediator(contentValues);
                    }
                });
            }
        }
    }

    public /* synthetic */ void lambda$reportStatisticData$7$PictorialMediator(ContentValues contentValues) {
        try {
            this.mContentResolver.insert(STATISTIC_URL, contentValues);
        } catch (Exception e) {
            KgdLogUtil.wraning(TAG, "e = " + e.toString());
        }
    }

    public void exposureStart(PictorialWallpaperInfo pictorialWallpaperInfo) {
        if (pictorialWallpaperInfo == null || this.mExposureStart) {
            return;
        }
        KgdLogUtil.normal(TAG, "exposureStart : imageInfo = " + pictorialWallpaperInfo.getTextTitle() + ", " + pictorialWallpaperInfo.getImageId());
        this.mExposureStart = true;
        ContentValues contentValues = new ContentValues();
        contentValues.put(CATEGORY, (Integer) 10000);
        contentValues.put(EVENT_NAME, "show");
        contentValues.put(IMAGE_ID, pictorialWallpaperInfo.getImageId());
        contentValues.put(GROUP_ID, pictorialWallpaperInfo.getGroupId());
        contentValues.put(GROUP_TYPE, Integer.valueOf(pictorialWallpaperInfo.getGroupType()));
        contentValues.put(CASE, (Integer) 1);
        reportStatisticData(contentValues);
    }

    public void exposureEnd(PictorialWallpaperInfo pictorialWallpaperInfo, long j, int i) {
        if (pictorialWallpaperInfo != null && this.mExposureStart) {
            this.mExposureStart = false;
            KgdLogUtil.normal(TAG, "exposureEnd : imageInfo = " + pictorialWallpaperInfo.getTextTitle() + ", id = " + pictorialWallpaperInfo.getImageId() + ", duration = " + j + ", type = " + i);
            ContentValues contentValues = new ContentValues();
            contentValues.put(CATEGORY, (Integer) 10000);
            contentValues.put(EVENT_NAME, ACTION_SHOW_END);
            contentValues.put(IMAGE_ID, pictorialWallpaperInfo.getImageId());
            contentValues.put(GROUP_ID, pictorialWallpaperInfo.getGroupId());
            contentValues.put(GROUP_TYPE, Integer.valueOf(pictorialWallpaperInfo.getGroupType()));
            contentValues.put(CASE, (Integer) 1);
            contentValues.put("type", Integer.valueOf(i));
            contentValues.put(SLIDE_TYPE, (Integer) 1);
            contentValues.put("duration", Long.valueOf(j));
            reportStatisticData(contentValues);
        }
    }

    public void clickDetail(PictorialWallpaperInfo pictorialWallpaperInfo, int i) {
        if (pictorialWallpaperInfo == null) {
            return;
        }
        KgdLogUtil.normal(TAG, "clickDetail : imageInfo = " + pictorialWallpaperInfo.getTextTitle());
        ContentValues contentValues = new ContentValues();
        contentValues.put(CATEGORY, (Integer) 10001);
        contentValues.put(EVENT_NAME, "click");
        contentValues.put(IMAGE_ID, pictorialWallpaperInfo.getImageId());
        contentValues.put(GROUP_ID, pictorialWallpaperInfo.getGroupId());
        contentValues.put(GROUP_TYPE, Integer.valueOf(pictorialWallpaperInfo.getGroupType()));
        contentValues.put(CASE, (Integer) 1);
        contentValues.put(LINK_TYPE, Integer.valueOf(i));
        contentValues.put(CLICK_TYPE, "more");
        contentValues.put(URL, getClickUrl(pictorialWallpaperInfo, i));
        reportStatisticData(contentValues);
    }

    private String getClickUrl(PictorialWallpaperInfo pictorialWallpaperInfo, int i) {
        if (i == 1) {
            return pictorialWallpaperInfo.getWebUrl();
        }
        if (i != 2) {
            return i != 3 ? "" : pictorialWallpaperInfo.getDeepLink();
        }
        return pictorialWallpaperInfo.getInstantAppLink();
    }

    public void actionSleep(int i, int i2) {
        String str;
        if (i == 2) {
            str = ACTION_POWER_OFF;
        } else {
            str = i == 3 ? ACTION_TIME_OUT : null;
        }
        if (TextUtils.isEmpty(str)) {
            return;
        }
        KgdLogUtil.normal(TAG, "actionSleep : why = " + i + ", caseType = " + i2 + ", eventName = " + str);
        ContentValues contentValues = new ContentValues();
        contentValues.put(CATEGORY, (Integer) 10001);
        contentValues.put(EVENT_NAME, str);
        contentValues.put(CASE, Integer.valueOf(i2));
        reportStatisticData(contentValues);
    }

    public void actionUnlock(int i, int i2) {
        KgdLogUtil.normal(TAG, "actionUnlock : caseState = " + i + ", unlockType = " + i2);
        ContentValues contentValues = new ContentValues();
        contentValues.put(CATEGORY, (Integer) 10001);
        contentValues.put(EVENT_NAME, ACTION_UN_LOCK);
        contentValues.put(CASE, Integer.valueOf(i));
        contentValues.put("type", Integer.valueOf(i2));
        reportStatisticData(contentValues);
    }

    public void actionOpenQuickApp(PictorialWallpaperInfo pictorialWallpaperInfo, int i) {
        if (pictorialWallpaperInfo == null) {
            return;
        }
        KgdLogUtil.normal(TAG, "onActionOpenQuickApp : imageInfo = " + pictorialWallpaperInfo.getTextTitle() + ", " + pictorialWallpaperInfo.getImageId() + ", status = " + i);
        ContentValues contentValues = new ContentValues();
        contentValues.put(CATEGORY, (Integer) 10000);
        contentValues.put(EVENT_NAME, ACTION_LINK_QUICKAPP);
        contentValues.put(CASE, (Integer) 1);
        contentValues.put(IMAGE_ID, pictorialWallpaperInfo.getImageId());
        contentValues.put(GROUP_ID, pictorialWallpaperInfo.getGroupId());
        contentValues.put(GROUP_TYPE, Integer.valueOf(pictorialWallpaperInfo.getGroupType()));
        contentValues.put("status", Integer.valueOf(i));
        contentValues.put(URL, pictorialWallpaperInfo.getInstantAppLink());
        reportStatisticData(contentValues);
    }

    public void actionForClickEntryIcon() {
        KgdLogUtil.normal(TAG, "actionForClickEntryIcon");
        ContentValues contentValues = new ContentValues();
        contentValues.put(CATEGORY, (Integer) 10001);
        contentValues.put(EVENT_NAME, MAG_ICON_CLICK);
        reportStatisticData(contentValues);
    }

    public void statisticSlideAnimatorUsers() {
        KgdLogUtil.normal(TAG, "statisticSlideAnimatorUsers");
        ContentValues contentValues = new ContentValues();
        contentValues.put(CATEGORY, (Integer) 10004);
        contentValues.put(EVENT_NAME, HINT_SHOW);
        reportStatisticData(contentValues);
    }

    public void statisticEntryIconUsers() {
        KgdLogUtil.normal(TAG, "statisticEntryIconUsers");
        ContentValues contentValues = new ContentValues();
        contentValues.put(CATEGORY, (Integer) 10004);
        contentValues.put(EVENT_NAME, MAG_ICON_SHOW);
        reportStatisticData(contentValues);
    }
}
