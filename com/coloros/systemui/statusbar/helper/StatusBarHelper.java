package com.coloros.systemui.statusbar.helper;

import android.app.ColorStatusBarManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.os.UserHandle;
import android.view.MotionEvent;
import android.view.ViewStub;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.plugins.DarkIconDispatcher;
import com.android.systemui.statusbar.phone.NotificationIconAreaController;
import com.android.systemui.statusbar.phone.PhoneStatusBarView;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.ResourceUtil;
import com.coloros.common.util.Util;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import com.coloros.systemui.statusbar.phone.StatusBarStatistic;
import com.coloros.systemui.statusbar.policy.CirCleBatteryController;
import com.coloros.systemui.statusbar.policy.ColorSystemPromptController;
import com.coloros.systemui.statusbar.policy.OppoSecurePaymentController;
import com.coloros.systemui.statusbar.utils.StatusBarUtils;
import com.coloros.systemui.statusbar.widget.ColorSystemPromptView;
import com.coloros.systemui.statusbar.widget.StatusBarTextView;

/* JADX INFO: loaded from: classes2.dex */
public class StatusBarHelper {
    private static final String SYSETMUI_CTS = "android.systemui.cts";
    private static final String TAG = "StatusBarHelper";
    private static volatile StatusBarHelper sInstance;
    private int mHoleHeight;
    private int mHoleWidth;
    private NotificationIconAreaController mNotificationIconAreaController;
    private ColorSystemPromptView mPromptView;
    private IBinder mRemote;
    private OppoSecurePaymentController mSecurePaymentController;
    private StatusBarTextView mSellModeDisplay;
    private ColorSystemPromptController mSystemPromptController;
    private Handler mWorkHandler;
    private int mStatusBarHeight = 0;
    private String mLastTopAppPkgName = "";
    private boolean mIsTestMode = false;
    private boolean mIsHeadsUp = false;
    private int mCutoutSpaceWidth = -1;
    private PhoneStatusBarView mStatusBar = null;
    private Runnable mCtsGCRunnable = new Runnable() { // from class: com.coloros.systemui.statusbar.helper.StatusBarHelper.1
        @Override // java.lang.Runnable
        public void run() {
            Runtime.getRuntime().gc();
        }
    };
    private Handler mServerHandler = new Handler(new Handler.Callback() { // from class: com.coloros.systemui.statusbar.helper.StatusBarHelper.2
        @Override // android.os.Handler.Callback
        public boolean handleMessage(Message message) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, StatusBarHelper.TAG, "receive message that come from client " + message.what);
            StatusBarHelper.this.handlePaymentDetectionMessage(message);
            return true;
        }
    });
    private Messenger mServerMessenger = new Messenger(this.mServerHandler);

    private StatusBarHelper() {
        this.mHoleWidth = -1;
        this.mHoleHeight = -1;
        initHandlerThread();
        this.mHoleHeight = StatusBarUtils.getScreenHoleHeight();
        this.mHoleWidth = StatusBarUtils.getScreenHoleWidth();
    }

    public boolean isIsHeadsUp() {
        return this.mIsHeadsUp;
    }

    public static StatusBarHelper getInstance() {
        if (sInstance == null) {
            synchronized (StatusBarHelper.class) {
                if (sInstance == null) {
                    sInstance = new StatusBarHelper();
                }
            }
        }
        return sInstance;
    }

    public void setNotificationIconAreaController(NotificationIconAreaController notificationIconAreaController) {
        this.mNotificationIconAreaController = notificationIconAreaController;
    }

    public IBinder getBinder() {
        return this.mServerMessenger.getBinder();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handlePaymentDetectionMessage(Message message) {
        OppoSecurePaymentController oppoSecurePaymentController = this.mSecurePaymentController;
        if (oppoSecurePaymentController != null) {
            oppoSecurePaymentController.handlePaymentDetectionMessage(message);
        }
    }

    public void initSystemPromptController(PhoneStatusBarView phoneStatusBarView, Context context) {
        this.mPromptView = (ColorSystemPromptView) phoneStatusBarView.findViewById(R.id.system_prompt_view);
        ColorSystemPromptController colorSystemPromptController = this.mSystemPromptController;
        if (colorSystemPromptController == null) {
            this.mSystemPromptController = new ColorSystemPromptController(context);
            this.mSystemPromptController.addCabllback(this.mPromptView);
        } else {
            colorSystemPromptController.addCabllback(this.mPromptView);
            this.mSystemPromptController.updatePromptIcon();
        }
        this.mStatusBar = phoneStatusBarView;
        this.mSecurePaymentController = new OppoSecurePaymentController(context, phoneStatusBarView);
        if (FeatureOption.isVersionSellMode()) {
            this.mSellModeDisplay = (StatusBarTextView) ((ViewStub) phoneStatusBarView.findViewById(R.id.sell_mode_display)).inflate().findViewById(R.id.sell_mode_display);
        }
    }

    public int getCutoutWidth() {
        PhoneStatusBarView phoneStatusBarView;
        if (this.mCutoutSpaceWidth == -1 && (phoneStatusBarView = this.mStatusBar) != null) {
            this.mCutoutSpaceWidth = phoneStatusBarView.findViewById(R.id.cutout_space_view).getWidth();
        }
        return this.mCutoutSpaceWidth;
    }

    public void setViewVisibleByHeadsUp(boolean z) {
        this.mIsHeadsUp = !z;
        setPromptViewVisible(z);
        setNotificationVisible(z);
        setSellModeDisplayVisible(z);
        setSystemIconAreaVisible(z);
    }

    private void setSystemIconAreaVisible(boolean z) {
        int i = this.mHoleWidth;
        if (i <= 0 || i <= this.mHoleHeight) {
            return;
        }
        this.mStatusBar.findViewById(R.id.system_icon_area).setVisibility(z ? 0 : 8);
    }

    private void setSellModeDisplayVisible(boolean z) {
        StatusBarTextView statusBarTextView = this.mSellModeDisplay;
        if (statusBarTextView != null) {
            statusBarTextView.setVisibility(z ? 0 : 8);
        }
    }

    public void setViewVisibleByDisable(boolean z) {
        setPromptViewVisible(z);
        setSellModeDisplayVisible(z);
    }

    private void setPromptViewVisible(boolean z) {
        if (this.mPromptView == null || !ColorSystemPromptController.isPromptMode()) {
            return;
        }
        if (z) {
            this.mPromptView.setVisibility(0);
        } else {
            this.mPromptView.setVisibility(8);
        }
    }

    private void setNotificationVisible(boolean z) {
        NotificationIconAreaController notificationIconAreaController = this.mNotificationIconAreaController;
        if (notificationIconAreaController == null) {
            return;
        }
        notificationIconAreaController.setNotificationBadgeViewVisible(!z);
    }

    public void topAppWindowChanged() {
        ColorSystemPromptController colorSystemPromptController;
        String currentTopAppPackageName = Util.getCurrentTopAppPackageName();
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "topAppWindowChanged: topAppPkg = " + currentTopAppPackageName);
        if (!this.mLastTopAppPkgName.equals(currentTopAppPackageName) && (colorSystemPromptController = this.mSystemPromptController) != null) {
            this.mLastTopAppPkgName = currentTopAppPackageName;
            colorSystemPromptController.checkThirdPartRecord();
        }
        if (currentTopAppPackageName.equals(SYSETMUI_CTS) && !this.mIsTestMode) {
            ((DarkIconDispatcher) Dependency.get(DarkIconDispatcher.class)).updateIconTint(true);
            this.mIsTestMode = true;
        } else {
            if (!this.mIsTestMode || currentTopAppPackageName.equals(SYSETMUI_CTS)) {
                return;
            }
            ((DarkIconDispatcher) Dependency.get(DarkIconDispatcher.class)).updateIconTint(false);
            this.mIsTestMode = false;
        }
    }

    public void onConfigChanged(Configuration configuration) {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "onConfigChanged: ");
        ColorSystemPromptController colorSystemPromptController = this.mSystemPromptController;
        if (colorSystemPromptController != null) {
            colorSystemPromptController.onConfigurationChanged();
        }
        ((CirCleBatteryController) ColorOSSystemUiManager.getInstance().getComponent(CirCleBatteryController.class)).onConfigurationChange(configuration);
    }

    public boolean onTouchEvent(MotionEvent motionEvent, Context context) {
        int action = motionEvent.getAction();
        int statusBarHeight = getStatusBarHeight(context);
        int rawX = (int) motionEvent.getRawX();
        int rawY = (int) motionEvent.getRawY();
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "onTouchEvent begin action=" + action + ", y=" + rawY + ",mStatusBarHeight = " + statusBarHeight);
        if ((action != 1 && action != 3) || rawY > statusBarHeight) {
            return false;
        }
        if (ColorSystemPromptController.isPromptMode() && this.mSystemPromptController.handleClick(rawX)) {
            return false;
        }
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "click statusbar and send broadcast");
        context.sendBroadcastAsUser(new Intent("com.color.clicktop"), UserHandle.ALL);
        StatusBarStatistic.collectStatusBarClickEvent(context, StatusBarStatistic.CLICK_STATUS_BAR_ID, "normal", Util.getCurrentTopActivityNameInActivityStack(context));
        return false;
    }

    public boolean onInterceptTouchEvent(MotionEvent motionEvent, Context context) {
        int action = motionEvent.getAction();
        int statusBarHeight = getStatusBarHeight(context);
        int rawX = (int) motionEvent.getRawX();
        int rawY = (int) motionEvent.getRawY();
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "onTouchEvent begin action=" + action + ", y=" + rawY + ",mStatusBarHeight = " + statusBarHeight);
        if (rawY <= statusBarHeight) {
            if (ColorSystemPromptController.isPromptMode() && this.mSystemPromptController.handleClick(rawX)) {
                return true;
            }
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "click statusbar and send broadcast");
            context.sendBroadcastAsUser(new Intent("com.color.clicktop"), UserHandle.ALL);
            StatusBarStatistic.collectStatusBarClickEvent(context, StatusBarStatistic.CLICK_STATUS_BAR_ID, "normal", Util.getCurrentTopActivityNameInActivityStack(context));
        }
        return false;
    }

    private void notifyClickStatusbar() {
        try {
            new ColorStatusBarManager().notifyClickTop();
        } catch (RemoteException e) {
            LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "notifyClickTop Exception: " + e);
        }
    }

    public int getStatusBarHeight(Context context) {
        if (this.mStatusBarHeight <= 0) {
            this.mStatusBarHeight = context.getResources().getDimensionPixelSize(ResourceUtil.android_dimen_status_bar_height);
        }
        return this.mStatusBarHeight;
    }

    private static void resetInstance() {
        sInstance = null;
    }

    public void onDestroy() {
        resetInstance();
    }

    private void initHandlerThread() {
        HandlerThread handlerThread = new HandlerThread("StatusBarWorkThread");
        handlerThread.start();
        this.mWorkHandler = new Handler(handlerThread.getLooper());
    }

    public void triggerGCImmediate() {
        Handler handler = this.mWorkHandler;
        if (handler == null || handler.hasCallbacks(this.mCtsGCRunnable)) {
            return;
        }
        this.mWorkHandler.post(this.mCtsGCRunnable);
    }
}
