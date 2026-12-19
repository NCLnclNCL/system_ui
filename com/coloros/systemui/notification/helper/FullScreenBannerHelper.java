package com.coloros.systemui.notification.helper;

import android.animation.Animator;
import android.animation.ObjectAnimator;
import android.app.ActivityManager;
import android.app.Notification;
import android.app.PendingIntent;
import android.app.RemoteInput;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.UserInfo;
import android.content.res.Configuration;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.Parcelable;
import android.os.UserManager;
import android.provider.Settings;
import android.service.notification.StatusBarNotification;
import android.text.TextUtils;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import androidx.core.app.NotificationCompat;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.keyguard.KeyguardViewMediator;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.android.systemui.statusbar.notification.stack.HeadsUpAppearInterpolator;
import com.android.systemui.statusbar.phone.StatusBar;
import com.android.systemui.statusbar.policy.ConfigurationController;
import com.android.systemui.statusbar.policy.HeadsUpManager;
import com.color.zoomwindow.ColorZoomWindowManager;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.AppInfoUtil;
import com.coloros.common.util.FreeformUtil;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.blackscreen.controller.BlackScreenController;
import com.coloros.systemui.common.manager.ColorOSNavigationBarManager;
import com.coloros.systemui.common.observer.SuperPowerSaveSettingsObserver;
import com.coloros.systemui.common.receiver.IReceiverListener;
import com.coloros.systemui.common.receiver.ScreenStateReceiver;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.aon.AonHelper;
import com.coloros.systemui.notification.util.NotificationStatisticUtil;
import com.coloros.systemui.notification.util.NotificationUtil;
import com.coloros.systemui.notification.view.FullScreenBanner;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class FullScreenBannerHelper extends Helper implements ColorZoomWindowManager.OnConfigChangedListener {
    public static final String ACTION_CANCEL_NOTIFICATION = "oppo.intent.action.CANCEL_NOTIFICAITON";
    private static final int BANNER_ANIM_COLLAPSE_DURATION = 600;
    private static final int BANNER_ANIM_DURATION = 800;
    private static final int BANNER_PADDING_EAR_SCREEN_TOP_PROTRAIT_DP = 37;
    private static final int BANNER_PADDING_TOP_LANDSCAPE = 18;
    private static final int BANNER_PADDING_TOP_PROTRAIT = 36;
    private static final int DIALOG_NOTIFICAION_HIDE_BANNER_DELAY = 10000;
    private static final String FULL_SCREEN_SIMPLE_BANNER_KEY = "simple_banner_switch_state";
    private static final int HIDE_BANNER = 0;
    private static final int HIDE_BANNER_DELAY = 5000;
    private static final String OPERATOR_BUTTON_CLICK = "3";
    private static final String OPERATOR_CONTENT_CLICK = "1";
    private static final String OPERATOR_NONE = "0";
    private static final String OPERATOR_REMOVE = "2";
    private static final int SHOW_BANNER = 1;
    private static final String TAG = "FullScreenHelper";
    private String mBannerOperator;
    private int mBannerRealHeight;
    private final Object mBannerSwitchLock;
    private Map<String, Object> mBannerSwitchMap;
    private ConfigurationController.ConfigurationListener mConfigurationListener;
    private FullScreenBanner mFullScreenBanner;
    private BannerDisplayHander mHandler;
    private boolean mHasDialogNotification;
    private HeadsUpManager mHeadsUpManager;
    private boolean mIsBannerShowing;
    private NotificationEntry mLastNotificationEntry;
    private int mLastOrientation;
    private boolean mOrientationChanged;
    private LinkedList<NotificationEntry> mPendingDialogNotificationEntrys;
    private PendingIntent mPendingIntent;
    private LinkedList<NotificationEntry> mPendingNotificationEntrys;
    private RemoteInput mRemoteInput;
    private RemoteInput[] mRemoteInputs;
    private LinearLayout mRootView;
    private final IReceiverListener mScreenStateListener;
    private ContentObserver mSimpleBannerObserver;
    private StatusBar mStatusBar;
    private List<String> mSupportFreeformPkgs;
    private WindowManager mWindowManager;

    public boolean shouldShowMultiWindowButton(StatusBarNotification statusBarNotification) {
        return false;
    }

    public FullScreenBannerHelper(Context context, NotificationCenterManager notificationCenterManager) {
        super(context, notificationCenterManager);
        this.mBannerSwitchLock = new Object();
        this.mSupportFreeformPkgs = new ArrayList();
        this.mBannerSwitchMap = new HashMap();
        this.mBannerOperator = "0";
        this.mSimpleBannerObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.notification.helper.FullScreenBannerHelper.1
            @Override // android.database.ContentObserver
            public void onChange(boolean z, Uri uri, int i) {
                boolean z2 = Settings.System.getIntForUser(FullScreenBannerHelper.this.mContext.getContentResolver(), FullScreenBannerHelper.FULL_SCREEN_SIMPLE_BANNER_KEY, 1, i) == 1;
                FullScreenBannerHelper.this.setBannerSwitchEnable(z2, i);
                if (LogUtil.sNormal) {
                    Log.d(FullScreenBannerHelper.TAG, "mSimpleBannerObserver onChange mIsSimpleBannerEnable " + z2 + ", User " + i);
                }
            }
        };
        this.mScreenStateListener = new IReceiverListener() { // from class: com.coloros.systemui.notification.helper.FullScreenBannerHelper.5
            @Override // com.coloros.systemui.common.receiver.IReceiverListener
            public void onReceive(Context context2, Intent intent) {
                if ("android.intent.action.SCREEN_OFF".equals(intent.getAction())) {
                    FullScreenBannerHelper.this.cancelBanner();
                }
            }
        };
        this.mWindowManager = (WindowManager) context.getSystemService("window");
        this.mHandler = new BannerDisplayHander(context.getMainLooper());
        this.mConfigurationListener = new ConfigurationController.ConfigurationListener() { // from class: com.coloros.systemui.notification.helper.FullScreenBannerHelper.2
            @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
            public void onConfigChanged(Configuration configuration) {
                if (configuration.orientation != FullScreenBannerHelper.this.mLastOrientation) {
                    FullScreenBannerHelper.this.mOrientationChanged = true;
                    FullScreenBannerHelper.this.mLastOrientation = configuration.orientation;
                    if (FullScreenBannerHelper.this.mLastNotificationEntry != null) {
                        FullScreenBannerHelper.this.executeBannerCollpseAnim(false);
                    }
                }
            }
        };
        this.mStatusBar = this.mNotificationCenterManager.getStatusBar();
        this.mHeadsUpManager = this.mNotificationCenterManager.getHeadsUpManager();
        this.mPendingNotificationEntrys = new LinkedList<>();
        this.mPendingDialogNotificationEntrys = new LinkedList<>();
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).addCallback(this.mConfigurationListener);
        updateAllUserBannerEnable();
        this.mContext.getContentResolver().registerContentObserver(Settings.System.getUriFor(FULL_SCREEN_SIMPLE_BANNER_KEY), true, this.mSimpleBannerObserver, -1);
        ColorZoomWindowManager.getInstance().addOnConfigChangedListener(this);
        updateFreeformList();
        ScreenStateReceiver.getInstance().addListener(this.mScreenStateListener);
    }

    public void showBanner(NotificationEntry notificationEntry) {
        if (!NotificationCenterManager.getInstance().getStatusBar().getPanel().isFullyCollapsed()) {
            if (LogUtil.sNormal) {
                Log.d(TAG, "showBanner: do not show banner->panel is not fully collapsed");
                return;
            }
            return;
        }
        showBanner(this.mContext, notificationEntry, true);
    }

    public void showBanner(Context context, NotificationEntry notificationEntry, boolean z) {
        if (notificationEntry == null || this.mStatusBar.isKeyguardShowing()) {
            Log.i(TAG, "entry is null or keyguardshowing=" + this.mStatusBar.isKeyguardShowing());
            return;
        }
        Bundle bundle = notificationEntry.notification.getNotification().extras;
        if (!this.mHasDialogNotification || bundle.getBoolean("simplebanner", false)) {
            if (bundle.getBoolean("simplebanner", false)) {
                this.mHasDialogNotification = true;
            }
            String packageName = notificationEntry.notification.getPackageName();
            if (((HeadsUpHelper) NotificationCenterManager.getInstance().getHelper(HeadsUpHelper.class)).suppressForGameSpaceOrSA(packageName, notificationEntry.notification) && !bundle.getBoolean(KeyguardViewMediator.OPTION_FORCE_SHOW, false) && !packageName.equals(((HeadsUpHelper) NotificationCenterManager.getInstance().getHelper(HeadsUpHelper.class)).getThirdPartTelAppPkg())) {
                if (LogUtil.sNormal) {
                    Log.i(TAG, "suppress banner!!! remind in screen assistant instead");
                    return;
                }
                return;
            }
            FullScreenBanner fullScreenBanner = this.mFullScreenBanner;
            if (fullScreenBanner != null) {
                if (fullScreenBanner.isRemoteInputActive()) {
                    return;
                }
                NotificationEntry notificationEntry2 = this.mLastNotificationEntry;
                if (notificationEntry2 != null && notificationEntry2.notification.getId() != notificationEntry.notification.getId()) {
                    if (this.mHasDialogNotification) {
                        this.mPendingNotificationEntrys.clear();
                        this.mPendingDialogNotificationEntrys.offer(notificationEntry);
                    } else {
                        this.mPendingNotificationEntrys.offer(notificationEntry);
                    }
                    this.mHandler.removeMessages(0);
                    hideBanner();
                    return;
                }
                this.mFullScreenBanner.updateBanner(buildNotification(context, notificationEntry));
                this.mHandler.removeMessages(0);
                this.mHandler.sendEmptyMessageDelayed(0, 5000L);
                return;
            }
            this.mFullScreenBanner = buildNotification(context, notificationEntry).create();
            this.mRootView = new LinearLayout(this.mContext);
            this.mWindowManager.addView(this.mRootView, getGestureLayoutParams());
            this.mRootView.addView(this.mFullScreenBanner, -2, -2);
            this.mRootView.setOnTouchListener(getBannerOuterTouchListener());
            if (isNotificationAonEnable(notificationEntry)) {
                aonCameraOperate(true);
            }
            executeBannerExpandAnim(z);
            this.mLastNotificationEntry = notificationEntry;
            this.mHandler.removeMessages(0);
            this.mHandler.sendEmptyMessageDelayed(0, this.mHasDialogNotification ? 10000L : 5000L);
        }
    }

    private View.OnTouchListener getBannerOuterTouchListener() {
        return new View.OnTouchListener() { // from class: com.coloros.systemui.notification.helper.-$$Lambda$FullScreenBannerHelper$dqdmdp0lR3R9T39CNiY6Wg52lKs
            @Override // android.view.View.OnTouchListener
            public final boolean onTouch(View view, MotionEvent motionEvent) {
                return this.f$0.lambda$getBannerOuterTouchListener$0$FullScreenBannerHelper(view, motionEvent);
            }
        };
    }

    public /* synthetic */ boolean lambda$getBannerOuterTouchListener$0$FullScreenBannerHelper(View view, MotionEvent motionEvent) {
        FullScreenBanner fullScreenBanner;
        if (motionEvent.getAction() == 4 && motionEvent.getX() == 0.0f && motionEvent.getY() == 0.0f && (fullScreenBanner = this.mFullScreenBanner) != null && fullScreenBanner.isRemoteInputActive()) {
            closeRemoteInputs();
            this.mHandler.sendEmptyMessageDelayed(0, 5000L);
        }
        return this.mRootView.onTouchEvent(motionEvent);
    }

    private FullScreenBanner.Builder buildNotification(final Context context, final NotificationEntry notificationEntry) {
        final Notification notification = notificationEntry.notification.getNotification();
        FullScreenBanner.Builder touchListener = new FullScreenBanner.Builder(context).setIcon(notification.getSmallIcon().loadDrawable(context)).setLabel(notification.extras.get(NotificationCompat.EXTRA_TITLE) == null ? "" : notification.extras.get(NotificationCompat.EXTRA_TITLE) + "").setCloned(notificationEntry.notification.getUserId() == 999).setTouchListener(new FullScreenBanner.BannerTouchListener() { // from class: com.coloros.systemui.notification.helper.FullScreenBannerHelper.3
            @Override // com.coloros.systemui.notification.view.FullScreenBanner.BannerTouchListener
            public void onMoveUp() {
                FullScreenBannerHelper.this.mBannerOperator = "2";
                FullScreenBannerHelper.this.hideBanner();
                ((HeadsUpHelper) NotificationCenterManager.getInstance().getHelper(HeadsUpHelper.class)).simpleBannerSnooze(notificationEntry.notification.getPackageName());
            }

            @Override // com.coloros.systemui.notification.view.FullScreenBanner.BannerTouchListener
            public void onClick() {
                FullScreenBannerHelper.this.mBannerOperator = "1";
                PendingIntent pendingIntent = notification.fullScreenIntent == null ? notification.contentIntent : notification.fullScreenIntent;
                if (pendingIntent != null) {
                    try {
                        FullScreenBannerHelper.this.hideBanner();
                        pendingIntent.send();
                        FullScreenBannerHelper.this.mContext.sendBroadcast(new Intent(FullScreenBannerHelper.ACTION_CANCEL_NOTIFICATION));
                    } catch (PendingIntent.CanceledException e) {
                        LogUtil.trace(LogUtil.TAG_COMMON, FullScreenBannerHelper.TAG, "Sending contentIntent failed: " + e.getMessage(), e);
                    }
                }
            }

            @Override // com.coloros.systemui.notification.view.FullScreenBanner.BannerTouchListener
            public void onLongClick() {
                FullScreenBannerHelper.this.mHandler.removeMessages(0);
                FullScreenBannerHelper.this.mHandler.sendEmptyMessageDelayed(0, 5000L);
            }
        });
        Parcelable[] parcelableArray = notification.extras.getParcelableArray(NotificationCompat.EXTRA_MESSAGES);
        if (parcelableArray != null && parcelableArray.length > 0) {
            Notification.MessagingStyle.Message messageFromBundle = Notification.MessagingStyle.Message.getMessageFromBundle((Bundle) parcelableArray[parcelableArray.length - 1]);
            if (messageFromBundle != null) {
                touchListener.setContent(messageFromBundle.getText() != null ? messageFromBundle.getText().toString() : "");
            }
        } else {
            touchListener.setContent(notification.extras.get(NotificationCompat.EXTRA_TEXT) != null ? NotificationUtil.handleWechatMessageContent(notificationEntry.notification, notification.extras) : "");
        }
        if (showPictureInPicture(notificationEntry.notification)) {
            if (!FreeformUtil.inFreeForm(this.mContext) && !FreeformUtil.inMultiWindow()) {
                touchListener.setButton(this.mContext.getString(R.string.perform_pip_reply), new View.OnClickListener() { // from class: com.coloros.systemui.notification.helper.-$$Lambda$FullScreenBannerHelper$3AwLyORV1dUfIV3AOlaHNYumW0s
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view) {
                        this.f$0.lambda$buildNotification$1$FullScreenBannerHelper(notificationEntry, view);
                    }
                });
            }
        } else if (shouldShowMultiWindowButton(notificationEntry.notification)) {
            touchListener.setButton(this.mContext.getString(R.string.perform_split_screen), new View.OnClickListener() { // from class: com.coloros.systemui.notification.helper.-$$Lambda$FullScreenBannerHelper$3q-l3D4Ck_RTwLlNw5R5FUCRR8Q
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    this.f$0.lambda$buildNotification$2$FullScreenBannerHelper(view);
                }
            });
        }
        if (NotificationUtil.needShowingPublicContent(notificationEntry.notification)) {
            touchListener.setLabel(AppInfoUtil.getAppNameByPkgName(this.mContext, notificationEntry.notification.getPackageName())).setContent(this.mContext.getString(R.string.notification_privacy_text));
            return touchListener;
        }
        if (notification.actions != null) {
            Notification.Action[] actionArr = notification.actions;
            for (final Notification.Action action : actionArr) {
                if (action.title != null) {
                    if (hasRemoteInput(action)) {
                        updatePendingIntentFromActions(actionArr);
                        touchListener.setButton(action.title.toString(), new View.OnClickListener() { // from class: com.coloros.systemui.notification.helper.-$$Lambda$FullScreenBannerHelper$C7hrwM2pBFJC1Q1o2N2PPQLOypE
                            @Override // android.view.View.OnClickListener
                            public final void onClick(View view) {
                                this.f$0.lambda$buildNotification$3$FullScreenBannerHelper(context, view);
                            }
                        }, new FullScreenBanner.ReplySendListener() { // from class: com.coloros.systemui.notification.helper.-$$Lambda$FullScreenBannerHelper$4NLw08aaWLR0qwty9lhbs_HFQew
                            @Override // com.coloros.systemui.notification.view.FullScreenBanner.ReplySendListener
                            public final void onSend(EditText editText) {
                                this.f$0.lambda$buildNotification$4$FullScreenBannerHelper(context, editText);
                            }
                        });
                    } else {
                        touchListener.setButton(action.title.toString(), new View.OnClickListener() { // from class: com.coloros.systemui.notification.helper.-$$Lambda$FullScreenBannerHelper$V6UOmkZTGv96MLdQo-XjMy74NCs
                            @Override // android.view.View.OnClickListener
                            public final void onClick(View view) {
                                this.f$0.lambda$buildNotification$5$FullScreenBannerHelper(action, view);
                            }
                        });
                    }
                }
            }
        }
        return touchListener;
    }

    public /* synthetic */ void lambda$buildNotification$1$FullScreenBannerHelper(NotificationEntry notificationEntry, View view) {
        this.mBannerOperator = "3";
        hideBanner();
        pipReply(notificationEntry.notification);
    }

    public /* synthetic */ void lambda$buildNotification$2$FullScreenBannerHelper(View view) {
        this.mBannerOperator = "3";
        hideBanner();
    }

    public /* synthetic */ void lambda$buildNotification$3$FullScreenBannerHelper(Context context, View view) {
        this.mBannerOperator = "3";
        updateFullBanner(context, true);
        this.mHandler.removeMessages(0);
    }

    public /* synthetic */ void lambda$buildNotification$4$FullScreenBannerHelper(Context context, EditText editText) {
        sendRemoteInput(context, editText);
        updateFullBanner(context, false);
        hideBanner();
    }

    public /* synthetic */ void lambda$buildNotification$5$FullScreenBannerHelper(Notification.Action action, View view) {
        if (action.actionIntent != null) {
            this.mBannerOperator = "3";
            try {
                action.actionIntent.send();
                hideBanner();
                this.mContext.sendBroadcast(new Intent(ACTION_CANCEL_NOTIFICATION));
                return;
            } catch (PendingIntent.CanceledException e) {
                LogUtil.trace(LogUtil.TAG_COMMON, TAG, "Sending contentIntent failed: " + e.getMessage(), e);
                return;
            }
        }
        Log.i(TAG, "action.actionIntent is null");
    }

    private void executeBannerExpandAnim(boolean z) {
        int dimensionPixelSize;
        if (this.mFullScreenBanner == null) {
            return;
        }
        this.mBannerOperator = "0";
        if (this.mContext.getResources().getConfiguration().orientation == 2) {
            dimensionPixelSize = 18;
        } else {
            dimensionPixelSize = this.mContext.getResources().getDimensionPixelSize(R.dimen.status_bar_height) + this.mContext.getResources().getDimensionPixelSize(R.dimen.heads_up_status_bar_padding);
            if (!FeatureOption.isEarScreen()) {
                dimensionPixelSize = 36;
            }
        }
        if (z) {
            ObjectAnimator objectAnimatorOfFloat = ObjectAnimator.ofFloat(this.mFullScreenBanner, "translationY", -this.mBannerRealHeight, dimensionPixelSize);
            objectAnimatorOfFloat.setDuration(800L);
            objectAnimatorOfFloat.setInterpolator(new HeadsUpAppearInterpolator());
            objectAnimatorOfFloat.start();
        } else {
            this.mFullScreenBanner.setTranslationY(dimensionPixelSize);
        }
        this.mIsBannerShowing = true;
    }

    private void executeBannerCollpseAnim() {
        executeBannerCollpseAnim(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void executeBannerCollpseAnim(final boolean z) {
        int dimensionPixelSize;
        if (this.mFullScreenBanner == null) {
            return;
        }
        if (this.mContext.getResources().getConfiguration().orientation == 2) {
            dimensionPixelSize = 18;
        } else {
            dimensionPixelSize = this.mContext.getResources().getDimensionPixelSize(R.dimen.status_bar_height) + this.mContext.getResources().getDimensionPixelSize(R.dimen.heads_up_status_bar_padding);
            if (!FeatureOption.isEarScreen()) {
                dimensionPixelSize = 36;
            }
        }
        ObjectAnimator objectAnimatorOfFloat = ObjectAnimator.ofFloat(this.mFullScreenBanner, "translationY", dimensionPixelSize, (-this.mBannerRealHeight) - 10);
        if (z) {
            objectAnimatorOfFloat.setDuration(600L);
        } else {
            objectAnimatorOfFloat.setDuration(0L);
        }
        objectAnimatorOfFloat.setInterpolator(new HeadsUpAppearInterpolator());
        objectAnimatorOfFloat.addListener(new Animator.AnimatorListener() { // from class: com.coloros.systemui.notification.helper.FullScreenBannerHelper.4
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                FullScreenBannerHelper.this.mHandler.removeMessages(0);
                if (FullScreenBannerHelper.this.mRootView.isAttachedToWindow()) {
                    FullScreenBannerHelper.this.mWindowManager.removeView(FullScreenBannerHelper.this.mRootView);
                    FullScreenBannerHelper.this.mFullScreenBanner = null;
                    if (FullScreenBannerHelper.this.isAonEnable()) {
                        FullScreenBannerHelper.this.aonCameraOperate(false);
                    }
                }
                if (!FullScreenBannerHelper.this.mOrientationChanged || z) {
                    FullScreenBannerHelper.this.mLastNotificationEntry = null;
                } else {
                    FullScreenBannerHelper fullScreenBannerHelper = FullScreenBannerHelper.this;
                    fullScreenBannerHelper.showBanner(fullScreenBannerHelper.mContext, FullScreenBannerHelper.this.mLastNotificationEntry, false);
                    FullScreenBannerHelper.this.mOrientationChanged = false;
                }
                if (FullScreenBannerHelper.this.mPendingDialogNotificationEntrys.peek() == null) {
                    FullScreenBannerHelper.this.mHasDialogNotification = false;
                } else {
                    FullScreenBannerHelper fullScreenBannerHelper2 = FullScreenBannerHelper.this;
                    fullScreenBannerHelper2.showBanner((NotificationEntry) fullScreenBannerHelper2.mPendingDialogNotificationEntrys.poll());
                }
                if (FullScreenBannerHelper.this.mPendingNotificationEntrys.peek() != null) {
                    FullScreenBannerHelper fullScreenBannerHelper3 = FullScreenBannerHelper.this;
                    fullScreenBannerHelper3.showBanner((NotificationEntry) fullScreenBannerHelper3.mPendingNotificationEntrys.poll());
                }
                FullScreenBannerHelper.this.mIsBannerShowing = false;
            }
        });
        objectAnimatorOfFloat.start();
    }

    private void sendRemoteInput(Context context, EditText editText) {
        Bundle bundle = new Bundle();
        bundle.putString(this.mRemoteInput.getResultKey(), editText.getText().toString());
        Intent intentAddFlags = new Intent().addFlags(268435456);
        RemoteInput.addResultsToIntent(this.mRemoteInputs, intentAddFlags, bundle);
        try {
            this.mPendingIntent.send(context, 0, intentAddFlags);
        } catch (PendingIntent.CanceledException e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "Unable to send remote input result" + e.getMessage(), e);
        }
    }

    private WindowManager.LayoutParams getGestureLayoutParams() {
        WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams(-2, this.mContext.getResources().getDimensionPixelSize(R.dimen.simple_banner_view_height), 2014, 8652072, -3);
        layoutParams.flags |= 16777216;
        layoutParams.gravity = 49;
        layoutParams.setTitle("Simple Banner Window");
        getRealBannerHeight();
        return layoutParams;
    }

    private int getRealBannerHeight() {
        this.mFullScreenBanner.measure(View.MeasureSpec.makeMeasureSpec(0, 0), View.MeasureSpec.makeMeasureSpec(0, 0));
        this.mBannerRealHeight = this.mFullScreenBanner.getMeasuredHeight();
        return this.mBannerRealHeight;
    }

    private boolean hasRemoteInput(Notification.Action action) {
        if (action != null && action.getRemoteInputs() != null) {
            for (RemoteInput remoteInput : action.getRemoteInputs()) {
                if (remoteInput.getAllowFreeFormInput()) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean updatePendingIntentFromActions(Notification.Action[] actionArr) {
        if (actionArr == null) {
            return false;
        }
        for (Notification.Action action : actionArr) {
            RemoteInput[] remoteInputs = action.getRemoteInputs();
            if (action.actionIntent != null && remoteInputs != null) {
                RemoteInput remoteInput = null;
                for (RemoteInput remoteInput2 : remoteInputs) {
                    if (remoteInput2.getAllowFreeFormInput()) {
                        remoteInput = remoteInput2;
                    }
                }
                if (remoteInput != null) {
                    this.mPendingIntent = action.actionIntent;
                    this.mRemoteInputs = remoteInputs;
                    this.mRemoteInput = remoteInput;
                    return true;
                }
            }
        }
        return false;
    }

    private void updateFullBanner(Context context, boolean z) {
        WindowManager.LayoutParams gestureLayoutParams = getGestureLayoutParams();
        WindowManager windowManager = (WindowManager) context.getSystemService("window");
        if (z) {
            gestureLayoutParams.flags &= -9;
            gestureLayoutParams.flags &= -131073;
            gestureLayoutParams.softInputMode = 48;
        } else {
            gestureLayoutParams.flags |= 8;
            gestureLayoutParams.flags &= -131073;
        }
        windowManager.updateViewLayout(this.mRootView, gestureLayoutParams);
    }

    public void hideBanner() {
        if (this.mFullScreenBanner != null) {
            executeBannerCollpseAnim();
            if (this.mLastNotificationEntry != null) {
                if (LogUtil.sNormal) {
                    Log.i(TAG, "hide simple banner! " + this.mLastNotificationEntry.notification.getPackageName());
                }
                NotificationStatisticUtil.collectSimpleBannerUseStatus(this.mContext, this.mLastNotificationEntry.notification.getPackageName(), AppInfoUtil.getTopFullScreenApp(this.mContext), this.mBannerOperator);
            }
        }
    }

    public void cancelBanner() {
        if (this.mFullScreenBanner != null) {
            executeBannerCollpseAnim(false);
        }
    }

    public boolean isSimpleBannerEnable() {
        return isBannerEnableForCurrentUser() && this.mStatusBar != null && AppInfoUtil.getTopIsFullscreen() && !this.mStatusBar.isKeyguardShowing();
    }

    public boolean isSimpleBannerEnable(NotificationEntry notificationEntry, Bundle bundle) {
        Object obj;
        Object obj2;
        boolean zIsBlackScreenEnable = BlackScreenController.getInstance().isBlackScreenEnable();
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "isSimpleBannerEnable() isBlackScreenEnable = " + zIsBlackScreenEnable);
        if (notificationEntry == null) {
            return false;
        }
        if (bundle != null) {
            obj = bundle.get(NotificationCompat.EXTRA_TITLE);
            obj2 = bundle.get(NotificationCompat.EXTRA_TEXT);
        } else {
            obj = notificationEntry.notification.getNotification().extras.get(NotificationCompat.EXTRA_TITLE);
            obj2 = notificationEntry.notification.getNotification().extras.get(NotificationCompat.EXTRA_TEXT);
        }
        if (!isBannerEnableForCurrentUser() || this.mStatusBar == null) {
            return false;
        }
        if (!ColorOSNavigationBarManager.getInstance().getTopIsFullscreen() && !zIsBlackScreenEnable) {
            return false;
        }
        if (notificationEntry.notification.getNotification().fullScreenIntent == null || ((HeadsUpHelper) NotificationCenterManager.getInstance().getHelper(HeadsUpHelper.class)).isThirdPartInCallNotification(notificationEntry.notification)) {
            return ((obj instanceof String) && !TextUtils.isEmpty((String) obj)) || ((obj2 instanceof String) && !TextUtils.isEmpty((String) obj2));
        }
        return false;
    }

    public void closeRemoteInputs() {
        if (this.mFullScreenBanner != null) {
            InputMethodManager.getInstance().hideSoftInputFromWindow(this.mRootView.getWindowToken(), 2);
            this.mFullScreenBanner.closeRemoteInput();
        } else {
            Log.e(TAG, "mFullScreenBanner is null");
        }
    }

    class BannerDisplayHander extends Handler {
        public BannerDisplayHander(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            super.handleMessage(message);
            int i = message.what;
            if (i == 0) {
                FullScreenBannerHelper.this.hideBanner();
            } else {
                if (i != 1) {
                    return;
                }
                FullScreenBannerHelper fullScreenBannerHelper = FullScreenBannerHelper.this;
                fullScreenBannerHelper.showBanner(fullScreenBannerHelper.mLastNotificationEntry);
            }
        }
    }

    public boolean showPictureInPicture(StatusBarNotification statusBarNotification) {
        if (notLandscape()) {
            if (LogUtil.sNormal) {
                Log.i(TAG, "Notification--not Landscape");
            }
            return false;
        }
        String packageName = statusBarNotification.getPackageName();
        PendingIntent pendingIntent = statusBarNotification.getNotification().contentIntent;
        if (pendingIntent == null || !pendingIntent.isActivity()) {
            if (LogUtil.sNormal) {
                Log.i(TAG, "Notification--Content intent is not activity");
            }
            return false;
        }
        List<String> list = this.mSupportFreeformPkgs;
        return list != null && list.contains(packageName);
    }

    public void pipReply(StatusBarNotification statusBarNotification) {
        if (statusBarNotification == null) {
            Log.i(TAG, "Notification--pipReply: sbn is null");
            return;
        }
        if (LogUtil.sNormal) {
            Log.d(TAG, "Notification--pip reply: " + statusBarNotification);
        }
        try {
            startZoomWindow(statusBarNotification, this.mContext, true);
        } catch (Exception e) {
            LogUtil.trace(LogUtil.TAG_NOTIFICATION, TAG, "pipReply wrong", e);
        }
        if (this.mHeadsUpManager == null) {
            this.mHeadsUpManager = this.mNotificationCenterManager.getHeadsUpManager();
        }
        this.mHeadsUpManager.removeNotification(statusBarNotification.getKey(), true);
        NotificationStatisticUtil.collectFreeformLaunchEvent(this.mContext, statusBarNotification.getPackageName(), statusBarNotification.getUserId() == 999, 0, "success", "banner");
    }

    private boolean notLandscape() {
        return this.mContext.getResources().getConfiguration().orientation != 2;
    }

    private boolean notLandscapeFullScreen() {
        return notLandscape();
    }

    public static void startZoomWindow(StatusBarNotification statusBarNotification, Context context, boolean z) {
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "startZoomWindow: pkg = " + statusBarNotification.getPackageName() + " isZoomWindow = " + z);
        Intent intent = new Intent("android.intent.action.MAIN", (Uri) null);
        intent.setPackage(statusBarNotification.getPackageName());
        intent.addCategory("android.intent.category.LAUNCHER");
        intent.addFlags(268435456);
        List listQueryIntentActivitiesAsUser = context.getPackageManager().queryIntentActivitiesAsUser(intent, 0, statusBarNotification.getUserId());
        if (listQueryIntentActivitiesAsUser == null || listQueryIntentActivitiesAsUser.size() <= 0) {
            return;
        }
        Intent intent2 = statusBarNotification.getNotification().contentIntent.getIntent();
        Bundle bundle = new Bundle();
        if (z) {
            bundle.putInt("extra_window_mode", ColorZoomWindowManager.WINDOWING_MODE_ZOOM);
        } else {
            bundle.putInt("extra_window_mode", ColorZoomWindowManager.WINDOWING_MODE_FULLSCREEN);
        }
        ColorZoomWindowManager.getInstance().startZoomWindow(intent2, bundle, statusBarNotification.getUserId(), statusBarNotification.getPackageName());
    }

    protected void updateFreeformList() {
        try {
            this.mSupportFreeformPkgs = ColorZoomWindowManager.getInstance().getZoomAppConfigList(3);
        } catch (Exception unused) {
        }
    }

    public void onConfigTypeChanged(int i) {
        updateFreeformList();
    }

    public void onConfigSwitchChanged(boolean z) {
        updateFreeformList();
    }

    private void updateAllUserBannerEnable() {
        ContentResolver contentResolver = this.mContext.getContentResolver();
        for (UserInfo userInfo : UserManager.get(this.mContext).getUsers()) {
            boolean z = true;
            if (Settings.System.getIntForUser(contentResolver, FULL_SCREEN_SIMPLE_BANNER_KEY, 1, userInfo.id) != 1) {
                z = false;
            }
            setBannerSwitchEnable(z, userInfo.id);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setBannerSwitchEnable(boolean z, int i) {
        String strValueOf = String.valueOf(i);
        synchronized (this.mBannerSwitchLock) {
            if (this.mBannerSwitchMap.containsKey(strValueOf)) {
                if (((Boolean) this.mBannerSwitchMap.get(strValueOf)).booleanValue() == z) {
                    return;
                } else {
                    this.mBannerSwitchMap.remove(strValueOf);
                }
            }
            this.mBannerSwitchMap.put(strValueOf, Boolean.valueOf(z));
        }
    }

    public boolean isBannerEnableForCurrentUser() {
        return isBannerEnableForUser(ActivityManager.getCurrentUser());
    }

    public boolean isBannerEnableForUser(int i) {
        String strValueOf = String.valueOf(i);
        synchronized (this.mBannerSwitchLock) {
            if (!this.mBannerSwitchMap.containsKey(strValueOf)) {
                return true;
            }
            return ((Boolean) this.mBannerSwitchMap.get(strValueOf)).booleanValue();
        }
    }

    public void aonCameraOperate(boolean z) {
        AonHelper aonHelper = (AonHelper) NotificationCenterManager.getInstance().getHelper(AonHelper.class);
        if (SuperPowerSaveSettingsObserver.getInstance().isSuperPowerSaveState()) {
            return;
        }
        if (z) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "aonCameraOperate: prepare open camera");
            aonHelper.openCamera();
        } else {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "aonCameraOperate: prepare close camera");
            aonHelper.closeCamera();
        }
    }

    public boolean isAonEnable() {
        AonHelper aonHelper = (AonHelper) NotificationCenterManager.getInstance().getHelper(AonHelper.class);
        return aonHelper != null && aonHelper.isAonEnable();
    }

    public boolean isNotificationAonEnable(NotificationEntry notificationEntry) {
        AonHelper aonHelper = (AonHelper) NotificationCenterManager.getInstance().getHelper(AonHelper.class);
        return aonHelper != null && aonHelper.isAonEnable() && aonHelper.isNotificationAonEnable(notificationEntry.notification.getPackageName(), notificationEntry.notification.getUserId());
    }

    public void updateFullScreenBanner(Context context) {
        NotificationEntry notificationEntry;
        FullScreenBanner fullScreenBanner = this.mFullScreenBanner;
        if (fullScreenBanner == null || fullScreenBanner.isRemoteInputActive() || (notificationEntry = this.mLastNotificationEntry) == null) {
            return;
        }
        this.mFullScreenBanner.updateBanner(buildNotification(context, notificationEntry));
    }
}
