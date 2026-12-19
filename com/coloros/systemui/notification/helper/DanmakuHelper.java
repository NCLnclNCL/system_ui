package com.coloros.systemui.notification.helper;

import android.animation.Animator;
import android.animation.ObjectAnimator;
import android.app.Notification;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.os.SystemProperties;
import android.text.TextUtils;
import android.util.Log;
import android.view.WindowManager;
import android.view.animation.LinearInterpolator;
import androidx.core.app.NotificationCompat;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.android.systemui.statusbar.policy.ConfigurationController;
import com.coloros.common.util.AppInfoUtil;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.constant.AodConstants;
import com.coloros.systemui.common.observer.AbstractObserver;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.danmaku.DanmakuBase;
import com.coloros.systemui.notification.danmaku.DanmakuLayout;
import com.coloros.systemui.notification.danmaku.settings.DanmakuAlphaObserver;
import com.coloros.systemui.notification.danmaku.settings.DanmakuApplicationObserver;
import com.coloros.systemui.notification.danmaku.settings.DanmakuBgObserver;
import com.coloros.systemui.notification.danmaku.settings.DanmakuCountObserver;
import com.coloros.systemui.notification.danmaku.settings.DanmakuSettingsValueProxy;
import com.coloros.systemui.notification.danmaku.settings.DanmakuSpeedObserver;
import com.coloros.systemui.notification.danmaku.settings.DanmakuSwitchObserver;
import com.coloros.systemui.notification.util.NotificationUtil;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.LinkedBlockingQueue;
import org.json.JSONArray;
import org.json.JSONException;

/* JADX INFO: loaded from: classes2.dex */
public class DanmakuHelper extends Helper {
    private static final int CONSTANT_FIVE_HUNDRED = 500;
    private static final int DANMAKU_LAYOUT_HEIGHT = 1000;
    private static final int DELAY_TIME = 1000;
    private static final int FIRST_ROW_TOP_PADDING = 114;
    private static final String GAME_SPACE_PKG_NAME = "com.coloros.gamespaceui";
    private static final String GAME_VALUE = "debug.gamemode.value";
    private static final int HALF_MAX_WIDTH = 700;
    private static final int MAX_WIDTH = 1350;
    private static final int MIN_DELAY = 100;
    private static final int MIN_PX_PER_SECOND = 180;
    private static final int MIN_SPEED = 4;
    private static final float PERCENT = 100.0f;
    private static final String PREVIEW_NOTIFICATION_CHANNEL = "game_space_barrage_preview";
    private static final int PREVIEW_ROW = 3;
    private static final int PREVIEW_ROW_TOP_PADDING = 306;
    private static final int SECOND_ROW_TOP_PADDING = 210;
    private static final int SHOW_DANMAKU = 1;
    private static final int SPEED_PARA_COE = 36;
    public static final String TAG = "Notification--DanmakuHelper";
    private float mAlpha;
    private AbstractObserver mAlphaObserver;
    private AbstractObserver mApplicationObserver;
    private AbstractObserver mBackgroundObserver;
    private ArrayList<Bundle> mBundleQueue;
    private ConfigurationController.ConfigurationListener mConfigurationListener;
    private Context mContext;
    private AbstractObserver mCountObserver;
    private LinkedBlockingQueue<DanmakuBase> mDanamakuQueue;
    private Handler mDanmakuHandler;
    private HandlerThread mHandlerThread;
    private int mIndex;
    private boolean mIsAddToWindow;
    private DanmakuLayout mLayout;
    private WindowManager.LayoutParams mLayoutParams;
    private Handler mMainHandler;
    private int mMaxCount;
    private ArrayList<NotificationEntry> mNotificationQueue;
    private int mOrientation;
    private DanmakuBase mPreviewBase;
    private long mRealDanmakuWidth;
    private int mRealSpeed;
    private int mSpeed;
    private AbstractObserver mSpeedObserver;
    private String mSupportDanmakuPkg;
    private boolean mSwitchEnable;
    private AbstractObserver mSwitchObserver;
    private int mWidthPixels;
    private WindowManager mWindowManager;
    private boolean mWithBackground;
    private static final String[] DANMAKU_LIST = {AodConstants.PACKAGE_NAME_MM, AodConstants.PACKAGE_NAME_QQ, AodConstants.PACKAGE_NAME_MMS, "com.whatsapp", "org.telegram.messenger", "com.facebook.orca", "com.facebook.mlite", "com.google.android.apps.messaging", "jp.naver.line.android"};
    private static long sLastShowTime = 0;

    public DanmakuHelper(final Context context, NotificationCenterManager notificationCenterManager) {
        super(context, notificationCenterManager);
        this.mRealDanmakuWidth = 0L;
        this.mAlphaObserver = new DanmakuAlphaObserver() { // from class: com.coloros.systemui.notification.helper.DanmakuHelper.5
            @Override // com.coloros.systemui.common.observer.AbstractObserver
            protected void onChange(boolean z) {
                if (DanmakuHelper.this.mContext != null) {
                    DanmakuHelper danmakuHelper = DanmakuHelper.this;
                    danmakuHelper.mAlpha = DanmakuSettingsValueProxy.getBarrageAlpha(danmakuHelper.mContext);
                }
            }
        };
        this.mSpeedObserver = new DanmakuSpeedObserver() { // from class: com.coloros.systemui.notification.helper.DanmakuHelper.6
            @Override // com.coloros.systemui.common.observer.AbstractObserver
            protected void onChange(boolean z) {
                if (DanmakuHelper.this.mContext != null) {
                    DanmakuHelper danmakuHelper = DanmakuHelper.this;
                    danmakuHelper.mSpeed = DanmakuSettingsValueProxy.getBarrageSpeed(danmakuHelper.mContext);
                    DanmakuHelper danmakuHelper2 = DanmakuHelper.this;
                    danmakuHelper2.mRealSpeed = ((danmakuHelper2.mSpeed - 4) * 36) + 180;
                }
            }
        };
        this.mBackgroundObserver = new DanmakuBgObserver() { // from class: com.coloros.systemui.notification.helper.DanmakuHelper.7
            @Override // com.coloros.systemui.common.observer.AbstractObserver
            protected void onChange(boolean z) {
                if (DanmakuHelper.this.mContext != null) {
                    DanmakuHelper danmakuHelper = DanmakuHelper.this;
                    danmakuHelper.mWithBackground = DanmakuSettingsValueProxy.getBarrageBg(danmakuHelper.mContext) == 1;
                }
            }
        };
        this.mCountObserver = new AnonymousClass8();
        this.mSwitchObserver = new DanmakuSwitchObserver() { // from class: com.coloros.systemui.notification.helper.DanmakuHelper.9
            @Override // com.coloros.systemui.common.observer.AbstractObserver
            protected void onChange(boolean z) {
                if (DanmakuHelper.this.mContext != null) {
                    DanmakuHelper danmakuHelper = DanmakuHelper.this;
                    danmakuHelper.mSwitchEnable = DanmakuSettingsValueProxy.getBarrageSwitch(danmakuHelper.mContext) == 1;
                    if (DanmakuHelper.this.mSwitchEnable) {
                        return;
                    }
                    DanmakuHelper.this.removeDanmakuLayout();
                }
            }
        };
        this.mApplicationObserver = new DanmakuApplicationObserver() { // from class: com.coloros.systemui.notification.helper.DanmakuHelper.10
            @Override // com.coloros.systemui.common.observer.AbstractObserver
            protected void onChange(boolean z) {
                if (DanmakuHelper.this.mContext != null) {
                    DanmakuHelper danmakuHelper = DanmakuHelper.this;
                    danmakuHelper.mSupportDanmakuPkg = DanmakuSettingsValueProxy.getBarrageApplication(danmakuHelper.mContext);
                }
            }
        };
        this.mContext = context;
        this.mIndex = 0;
        this.mIsAddToWindow = false;
        this.mWindowManager = (WindowManager) context.getSystemService("window");
        this.mMainHandler = new Handler();
        this.mHandlerThread = new HandlerThread("danmaku");
        this.mHandlerThread.start();
        this.mDanmakuHandler = new Handler(this.mHandlerThread.getLooper()) { // from class: com.coloros.systemui.notification.helper.DanmakuHelper.1
            @Override // android.os.Handler
            public void handleMessage(Message message) {
                super.handleMessage(message);
                if (message.what != 1) {
                    return;
                }
                DanmakuHelper.this.showDanmaku(context);
            }
        };
        this.mNotificationQueue = new ArrayList<>();
        this.mBundleQueue = new ArrayList<>();
        this.mDanamakuQueue = new LinkedBlockingQueue<>();
        this.mSpeed = DanmakuSettingsValueProxy.getBarrageSpeed(this.mContext);
        this.mRealSpeed = ((this.mSpeed - 4) * 36) + 180;
        this.mAlpha = DanmakuSettingsValueProxy.getBarrageAlpha(this.mContext);
        this.mMaxCount = DanmakuSettingsValueProxy.getBarrageCount(this.mContext);
        this.mWithBackground = DanmakuSettingsValueProxy.getBarrageBg(this.mContext) == 1;
        this.mSwitchEnable = DanmakuSettingsValueProxy.getBarrageSwitch(this.mContext) == 1;
        this.mSupportDanmakuPkg = DanmakuSettingsValueProxy.getBarrageApplication(this.mContext);
        this.mSpeedObserver.registerForUserSwitch(this.mContext, true);
        this.mAlphaObserver.registerForUserSwitch(this.mContext, true);
        this.mCountObserver.registerForUserSwitch(this.mContext, true);
        this.mApplicationObserver.registerForUserSwitch(this.mContext, true);
        this.mBackgroundObserver.registerForUserSwitch(this.mContext, true);
        this.mSwitchObserver.registerForUserSwitch(this.mContext, true);
        this.mLayoutParams = getLayoutParams();
        this.mConfigurationListener = new ConfigurationController.ConfigurationListener() { // from class: com.coloros.systemui.notification.helper.DanmakuHelper.2
            @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
            public void onConfigChanged(Configuration configuration) {
                DanmakuHelper.this.mOrientation = configuration.orientation;
                if (DanmakuHelper.this.mOrientation != 2) {
                    DanmakuHelper.this.removeDanmakuLayout();
                }
            }
        };
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).addCallback(this.mConfigurationListener);
    }

    public void removeDanmakuLayout() {
        DanmakuLayout danmakuLayout = this.mLayout;
        if (danmakuLayout == null || this.mWindowManager == null || !this.mIsAddToWindow) {
            return;
        }
        danmakuLayout.removeAllViews();
        this.mWindowManager.removeView(this.mLayout);
        resetNotificationData();
        this.mIsAddToWindow = false;
    }

    private void resetNotificationData() {
        this.mNotificationQueue.clear();
        this.mBundleQueue.clear();
        this.mDanamakuQueue.clear();
        this.mDanmakuHandler.removeMessages(1);
    }

    public void enqueueDanmaku(NotificationEntry notificationEntry, Bundle bundle) {
        initLayoutIfNeeded();
        this.mNotificationQueue.add(notificationEntry);
        this.mBundleQueue.add(bundle);
        this.mDanmakuHandler.sendEmptyMessage(1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showDanmaku(Context context) {
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Show danmaku");
        ArrayList<NotificationEntry> arrayList = this.mNotificationQueue;
        if (arrayList == null || arrayList.isEmpty()) {
            Log.d(TAG, "showDanmaku: the notification queue is null");
            return;
        }
        try {
            final DanmakuBase danmakuBaseTake = this.mDanamakuQueue.take();
            Thread.sleep(calcaulateDelay());
            this.mIndex = (this.mIndex + 1) % 2;
            danmakuBaseTake.setRow(this.mIndex);
            this.mMainHandler.post(new Runnable() { // from class: com.coloros.systemui.notification.helper.DanmakuHelper.3
                @Override // java.lang.Runnable
                public void run() {
                    if (DanmakuHelper.this.mNotificationQueue == null || DanmakuHelper.this.mNotificationQueue.isEmpty()) {
                        return;
                    }
                    NotificationEntry notificationEntry = (NotificationEntry) DanmakuHelper.this.mNotificationQueue.get(0);
                    Bundle bundle = (Bundle) DanmakuHelper.this.mBundleQueue.get(0);
                    DanmakuHelper.this.mNotificationQueue.remove(0);
                    DanmakuHelper.this.mBundleQueue.remove(0);
                    if (!DanmakuHelper.this.mIsAddToWindow) {
                        try {
                            DanmakuHelper.this.mDanamakuQueue.put(danmakuBaseTake);
                        } catch (InterruptedException unused) {
                            Log.d(DanmakuHelper.TAG, "put danmaku exception");
                        }
                    } else {
                        DanmakuHelper danmakuHelper = DanmakuHelper.this;
                        danmakuHelper.build(danmakuBaseTake, notificationEntry, bundle, danmakuHelper.mContext);
                        DanmakuHelper.this.startAnimation(danmakuBaseTake);
                    }
                }
            });
        } catch (InterruptedException unused) {
            Log.d(TAG, "showDanmaku: exception");
        }
    }

    private void initDanmakuQueue(int i) {
        for (int i2 = 0; i2 < i; i2++) {
            DanmakuBase danmakuBase = new DanmakuBase(this.mContext);
            danmakuBase.setTag(Integer.toString(i2));
            this.mDanamakuQueue.add(danmakuBase);
            this.mLayout.addView(danmakuBase);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startAnimation(final DanmakuBase danmakuBase) {
        ObjectAnimator objectAnimatorOfFloat;
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "startAnimation");
        if (danmakuBase.getRow() == 1) {
            danmakuBase.setTranslationY(114.0f);
        } else if (danmakuBase.getRow() == 0) {
            danmakuBase.setTranslationY(210.0f);
        } else {
            danmakuBase.setTranslationY(306.0f);
        }
        if (!isRTL()) {
            objectAnimatorOfFloat = ObjectAnimator.ofFloat(danmakuBase, "translationX", this.mWidthPixels, -1350.0f);
        } else {
            objectAnimatorOfFloat = ObjectAnimator.ofFloat(danmakuBase, "translationX", -this.mWidthPixels, 1350.0f);
        }
        objectAnimatorOfFloat.setDuration(((this.mWidthPixels + MAX_WIDTH) * 1000) / this.mRealSpeed);
        objectAnimatorOfFloat.setInterpolator(new LinearInterpolator());
        objectAnimatorOfFloat.start();
        objectAnimatorOfFloat.addListener(new Animator.AnimatorListener() { // from class: com.coloros.systemui.notification.helper.DanmakuHelper.4
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
                danmakuBase.setShow(true);
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                danmakuBase.setShow(false);
                danmakuBase.clearAnimation();
                if (danmakuBase.isPreviewBase() || !danmakuBase.isAttachedToWindow()) {
                    return;
                }
                try {
                    DanmakuHelper.this.mDanamakuQueue.put(danmakuBase);
                } catch (InterruptedException unused) {
                    Log.d(DanmakuHelper.TAG, "onAnimationEnd: exceptiton");
                }
            }
        });
    }

    private WindowManager.LayoutParams getLayoutParams() {
        WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams();
        layoutParams.type = 2008;
        layoutParams.width = -1;
        layoutParams.gravity = 8388659;
        layoutParams.flags = 65848;
        layoutParams.format = -3;
        layoutParams.height = 1000;
        layoutParams.setTitle("Notification Danmaku Window");
        return layoutParams;
    }

    public void build(DanmakuBase danmakuBase, NotificationEntry notificationEntry, Bundle bundle, Context context) {
        Object obj;
        if (notificationEntry == null || danmakuBase == null) {
            return;
        }
        Notification notification = notificationEntry.notification.getNotification();
        new Object();
        new Object();
        if (bundle != null) {
            obj = bundle.get(NotificationCompat.EXTRA_TITLE);
        } else {
            obj = notificationEntry.notification.getNotification().extras.get(NotificationCompat.EXTRA_TITLE);
        }
        String strHandleWechatMessageContent = NotificationUtil.handleWechatMessageContent(notificationEntry.notification, bundle);
        danmakuBase.setTitle(obj + "");
        danmakuBase.setContent(((Object) strHandleWechatMessageContent) + "");
        if (((PrivacyHelper) NotificationCenterManager.getInstance().getHelper(PrivacyHelper.class)).needEncrypted(notificationEntry.notification.getPackageName(), notificationEntry.notification.getUserId())) {
            String string = this.mContext.getString(R.string.notification_privacy_text);
            danmakuBase.setTitle(AppInfoUtil.getAppNameByPkgName(this.mContext, notificationEntry.notification.getPackageName()));
            danmakuBase.setContent(string);
        }
        danmakuBase.setIcon(notification.getSmallIcon().loadDrawable(context));
        danmakuBase.setBackground(this.mWithBackground);
        danmakuBase.setAlpha(this.mAlpha / 100.0f);
        danmakuBase.measure(0, 0);
        this.mRealDanmakuWidth = danmakuBase.getMeasuredWidth();
    }

    private int getScreenWidth() {
        return Math.max(this.mContext.getResources().getDisplayMetrics().widthPixels, this.mContext.getResources().getDisplayMetrics().heightPixels);
    }

    private void initLayoutIfNeeded() {
        if (this.mIsAddToWindow) {
            return;
        }
        this.mPreviewBase = new DanmakuBase(this.mContext);
        this.mPreviewBase.setPre(true);
        this.mPreviewBase.setTranslationY(306.0f);
        this.mLayout = new DanmakuLayout(this.mContext);
        this.mLayout.setBackgroundColor(0);
        initDanmakuQueue(this.mMaxCount);
        this.mLayout.addView(this.mPreviewBase);
        this.mWidthPixels = getScreenWidth();
        WindowManager windowManager = this.mWindowManager;
        if (windowManager != null) {
            try {
                windowManager.addView(this.mLayout, this.mLayoutParams);
                this.mIsAddToWindow = true;
            } catch (Exception unused) {
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Failed to add danmaku view");
            }
        }
    }

    public boolean isDanmakuEnabled(NotificationEntry notificationEntry) {
        if (notificationEntry == null) {
            return false;
        }
        String packageName = notificationEntry.notification.getPackageName();
        boolean z = SystemProperties.getBoolean(GAME_VALUE, false);
        StringBuilder sb = new StringBuilder();
        sb.append(" isGameMode = ");
        sb.append(z);
        sb.append(" mSwitchEnable = ");
        sb.append(this.mSwitchEnable);
        sb.append(" isLandScape = ");
        sb.append(this.mOrientation == 2);
        sb.append(" isSupport = ");
        sb.append(isSupportDanmaku(packageName, notificationEntry));
        sb.append(" isNotCall = ");
        sb.append(!((HeadsUpHelper) NotificationCenterManager.getInstance().getHelper(HeadsUpHelper.class)).isThirdPartInCallNotification(notificationEntry.notification));
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, sb.toString());
        return z && this.mSwitchEnable && this.mOrientation == 2 && isSupportDanmaku(packageName, notificationEntry) && !((HeadsUpHelper) NotificationCenterManager.getInstance().getHelper(HeadsUpHelper.class)).isThirdPartInCallNotification(notificationEntry.notification);
    }

    public boolean isPreviewNotification(NotificationEntry notificationEntry) {
        return notificationEntry != null && TextUtils.equals(GAME_SPACE_PKG_NAME, notificationEntry.notification.getPackageName()) && TextUtils.equals(PREVIEW_NOTIFICATION_CHANNEL, notificationEntry.notification.getNotification().getChannelId());
    }

    public void showPreviewNotification(NotificationEntry notificationEntry) {
        initLayoutIfNeeded();
        if (this.mPreviewBase.isShowing()) {
            this.mPreviewBase.clearAnimation();
        }
        this.mPreviewBase.setRow(3);
        build(this.mPreviewBase, notificationEntry, null, this.mContext);
        startAnimation(this.mPreviewBase);
    }

    public boolean isSupportDanmaku(String str, NotificationEntry notificationEntry) {
        String str2;
        if (!Arrays.asList(DANMAKU_LIST).contains(str) || (str2 = this.mSupportDanmakuPkg) == null) {
            return false;
        }
        try {
            JSONArray jSONArray = new JSONArray(str2);
            for (int i = 0; i < jSONArray.length(); i++) {
                String string = jSONArray.getJSONObject(i).getString("pkg_name");
                String string2 = jSONArray.getJSONObject(i).getString("pkg_switch");
                if (TextUtils.equals(str, string) && TextUtils.equals(string2, "1")) {
                    return true;
                }
            }
            return false;
        } catch (JSONException unused) {
            Log.d(TAG, "isSupportDanmaku: JsonException");
            return false;
        }
    }

    /* JADX INFO: renamed from: com.coloros.systemui.notification.helper.DanmakuHelper$8, reason: invalid class name */
    class AnonymousClass8 extends DanmakuCountObserver {
        AnonymousClass8() {
        }

        @Override // com.coloros.systemui.common.observer.AbstractObserver
        protected void onChange(boolean z) {
            if (DanmakuHelper.this.mContext != null) {
                final int i = DanmakuHelper.this.mMaxCount;
                DanmakuHelper danmakuHelper = DanmakuHelper.this;
                danmakuHelper.mMaxCount = DanmakuSettingsValueProxy.getBarrageCount(danmakuHelper.mContext);
                DanmakuHelper.this.mDanmakuHandler.postAtTime(new Runnable() { // from class: com.coloros.systemui.notification.helper.-$$Lambda$DanmakuHelper$8$zfKdIpXVHel542YQhpmEX-Fm0RI
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onChange$0$DanmakuHelper$8(i);
                    }
                }, 1000L);
            }
        }

        public /* synthetic */ void lambda$onChange$0$DanmakuHelper$8(int i) {
            DanmakuHelper danmakuHelper = DanmakuHelper.this;
            danmakuHelper.handleMaxCountChanged(i, danmakuHelper.mMaxCount);
        }
    }

    public void handleMaxCountChanged(int i, int i2) {
        if (this.mDanamakuQueue == null || this.mLayout == null || !this.mIsAddToWindow || i2 <= 0) {
            return;
        }
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "oldCount = " + i + " newCount = " + i2);
        int i3 = i2 - i;
        for (int i4 = 0; i4 < Math.abs(i3); i4++) {
            try {
                if (i3 > 0) {
                    final DanmakuBase danmakuBase = new DanmakuBase(this.mContext);
                    this.mDanamakuQueue.add(danmakuBase);
                    this.mMainHandler.post(new Runnable() { // from class: com.coloros.systemui.notification.helper.DanmakuHelper.11
                        @Override // java.lang.Runnable
                        public void run() {
                            DanmakuHelper.this.mLayout.addView(danmakuBase);
                        }
                    });
                } else {
                    final DanmakuBase danmakuBaseTake = this.mDanamakuQueue.take();
                    this.mMainHandler.post(new Runnable() { // from class: com.coloros.systemui.notification.helper.DanmakuHelper.12
                        @Override // java.lang.Runnable
                        public void run() {
                            DanmakuHelper.this.mLayout.removeView(danmakuBaseTake);
                        }
                    });
                }
            } catch (InterruptedException unused) {
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "handle count exception");
                return;
            }
        }
    }

    private long calcaulateDelay() {
        long j;
        long jCurrentTimeMillis = System.currentTimeMillis();
        long j2 = this.mRealDanmakuWidth;
        if (j2 < 700) {
            j = (350000 / this.mRealSpeed) + 100;
        } else {
            j = ((j2 * 500) / ((long) this.mRealSpeed)) + 100;
        }
        long j3 = sLastShowTime;
        if (jCurrentTimeMillis - j3 < j && jCurrentTimeMillis >= j3) {
            sLastShowTime = jCurrentTimeMillis + j;
            return j;
        }
        sLastShowTime = jCurrentTimeMillis;
        return 0L;
    }

    private boolean isRTL() {
        return this.mContext.getResources().getConfiguration().getLayoutDirection() == 1;
    }
}
