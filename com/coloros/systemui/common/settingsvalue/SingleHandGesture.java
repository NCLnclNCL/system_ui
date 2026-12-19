package com.coloros.systemui.common.settingsvalue;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.ResolveInfo;
import android.database.ContentObserver;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.UserHandle;
import android.provider.Settings;
import android.util.Log;
import android.view.MotionEvent;
import android.view.OppoScreenDragUtil;
import android.view.VelocityTracker;
import android.view.View;
import android.view.WindowManager;
import com.android.systemui.settings.CurrentUserTracker;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.exserviceui.IDragControl;
import com.coloros.systemui.common.manager.ColorOSSystemUiManager;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class SingleHandGesture {
    private static boolean DEBUG = false;
    private static final int ENTER_ONEHAND_LEFT = 1;
    private static final int ENTER_ONEHAND_RIGHT = 2;
    public static final String KEY_SINGLEHAND_ENABLE_SETTING = "singlehand_enable_switch_app_key";
    public static final int SINGLEHAND_QUICK_ENTRY_DEF = 0;
    public static final int SINGLEHAND_QUICK_ENTRY_OFF = 0;
    public static final int SINGLEHAND_QUICK_ENTRY_ON = 1;
    private static final int SWIPP_DRAG_LAST_MARGIN = 90;
    private static final int SWIPP_DRAG_MOVE = 35;
    private static final int SWIPP_SPEED_THRESHOLD = 100;
    private static final String TAG = "SingleModeGuestion";
    private static final int WORKAREA_HEIGHT = 220;
    private Context mContext;
    private float mDownX;
    private float mDownY;
    private View mHintView;
    private boolean mIsSettingEnable;
    private int mRotation;
    private int mScreenHeight;
    private int mScreenWidth;
    private IDragControl mService;
    private final CurrentUserTracker mUserTracker;
    private VelocityTracker mVelocityTracker;
    private WindowManager mWindowManager;
    private boolean mIsSmallScreenMode = false;
    private boolean mIsValidTouchEvent = false;
    private boolean mIsBind = false;
    private boolean mIsLockScreen = false;
    private boolean mIsindowhasAdd = false;
    private boolean mEnableShowHintWindow = false;
    private boolean mIsBreenoShow = false;
    private ContentObserver mSingleHandSwitchStateObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.common.settingsvalue.SingleHandGesture.1
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            SingleHandGesture singleHandGesture = SingleHandGesture.this;
            singleHandGesture.mIsSettingEnable = SingleHandGesture.getSettingEnable(singleHandGesture.mContext);
        }
    };
    private ServiceConnection mConn = new ServiceConnection() { // from class: com.coloros.systemui.common.settingsvalue.SingleHandGesture.3
        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName componentName) {
            SingleHandGesture.this.mService = null;
        }

        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            SingleHandGesture.this.mService = IDragControl.Stub.asInterface(iBinder);
        }
    };
    private Handler mMainHandler = ColorOSSystemUiManager.getInstance().getHandler();

    public SingleHandGesture(Context context) {
        this.mContext = context;
        bindAll();
        this.mUserTracker = new CurrentUserTracker(this.mContext) { // from class: com.coloros.systemui.common.settingsvalue.SingleHandGesture.2
            @Override // com.android.systemui.settings.CurrentUserTracker
            public void onUserSwitched(int i) {
                SingleHandGesture.this.releaseAll();
                SingleHandGesture.this.bindAll();
            }
        };
        this.mUserTracker.startTracking();
    }

    public void enableShowHintWindow(boolean z) {
        this.mEnableShowHintWindow = z;
    }

    private void log(String str) {
        if (DEBUG) {
            LogUtil.normal(LogUtil.TAG, TAG, ": " + str);
        }
    }

    public void setBreenoStatus(boolean z) {
        this.mIsBreenoShow = z;
    }

    public void setScreenSize(int i, int i2, int i3) {
        log("setScreenSize height:" + i2 + ",width:" + i);
        this.mScreenWidth = i;
        this.mScreenHeight = i2;
        this.mRotation = i3;
    }

    private boolean isEnable() {
        this.mIsSmallScreenMode = OppoScreenDragUtil.getScreenDragState() == OppoScreenDragUtil.DRAG_STATE_OFFSET;
        boolean z = (this.mRotation != 0 || this.mIsSmallScreenMode || this.mIsLockScreen) ? false : true;
        if (this.mIsSettingEnable && !this.mIsBind) {
            bindDragWindowService();
            log("bindDragWindowService");
        } else if (!this.mIsSettingEnable && this.mIsBind) {
            unbindDragWindowService();
            log("unbindDragWindowService");
        }
        return z && this.mIsSettingEnable;
    }

    public boolean isInWorkArea(MotionEvent motionEvent) {
        return motionEvent.getY() > ((float) (this.mScreenHeight + (-220)));
    }

    public void enterDragWindow(boolean z) {
        StringBuilder sb = new StringBuilder();
        sb.append("enterDragWindow:");
        sb.append(z ? "right" : "left");
        log(sb.toString());
        if (this.mIsBreenoShow) {
            return;
        }
        IDragControl iDragControl = this.mService;
        if (iDragControl != null) {
            try {
                iDragControl.startDragWindowOffSet(z ? 2 : 1);
                return;
            } catch (RemoteException e) {
                log("enterDragWindow error");
                LogUtil.normal(LogUtil.TAG, TAG, "enterDragWindow error： " + e.getMessage());
                return;
            }
        }
        log("mService == null");
    }

    public void cleanEvents() {
        this.mVelocityTracker.recycle();
        this.mIsValidTouchEvent = false;
        this.mMainHandler.post(new Runnable() { // from class: com.coloros.systemui.common.settingsvalue.-$$Lambda$SingleHandGesture$ELlchCPfxkCl3gLERWh5lX7xqUk
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$cleanEvents$0$SingleHandGesture();
            }
        });
    }

    public void addPointerEvent(MotionEvent motionEvent, boolean z) {
        this.mIsLockScreen = z;
        int action = motionEvent.getAction();
        if (this.mIsSettingEnable) {
            if (!this.mIsValidTouchEvent) {
                if (action == 0 && isInWorkArea(motionEvent) && isEnable()) {
                    this.mDownX = motionEvent.getX();
                    this.mDownY = motionEvent.getY();
                    this.mVelocityTracker = VelocityTracker.obtain();
                    this.mIsValidTouchEvent = true;
                    return;
                }
                this.mMainHandler.post(new Runnable() { // from class: com.coloros.systemui.common.settingsvalue.-$$Lambda$SingleHandGesture$XOiSPNcFOtVJpKeW-VjTjC6XP0w
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$addPointerEvent$1$SingleHandGesture();
                    }
                });
                return;
            }
            log("action:" + action);
            if (action == 2) {
                if (!isInWorkArea(motionEvent)) {
                    cleanEvents();
                    return;
                }
                this.mVelocityTracker.addMovement(motionEvent);
                if (!this.mEnableShowHintWindow || motionEvent.getY() < this.mDownY) {
                    return;
                }
                this.mMainHandler.post(new Runnable() { // from class: com.coloros.systemui.common.settingsvalue.-$$Lambda$SingleHandGesture$mRcCq-pBfCe3eWTf1kHetG53KEA
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$addPointerEvent$2$SingleHandGesture();
                    }
                });
                return;
            }
            if (action == 0) {
                cleanEvents();
                return;
            }
            float y = motionEvent.getY();
            final float x = motionEvent.getX();
            this.mVelocityTracker.computeCurrentVelocity(1000);
            float yVelocity = this.mVelocityTracker.getYVelocity();
            if (y >= this.mDownY + 35.0f && y > this.mScreenHeight - 90 && yVelocity > 100.0f && Math.abs(x - this.mDownX) < ((double) this.mScreenWidth) * 0.2d) {
                this.mMainHandler.post(new Runnable() { // from class: com.coloros.systemui.common.settingsvalue.-$$Lambda$SingleHandGesture$Qg6LyH2PW_3LQwrXIwSsnFZ_aEg
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$addPointerEvent$3$SingleHandGesture(x);
                    }
                });
            }
            cleanEvents();
        }
    }

    public /* synthetic */ void lambda$addPointerEvent$3$SingleHandGesture(float f) {
        enterDragWindow(f > ((float) (this.mScreenWidth >> 1)));
    }

    private void bindDragWindowService() {
        Intent intent = new Intent("action.Drag.OppoDragWindowService");
        List<ResolveInfo> listQueryIntentServices = this.mContext.getPackageManager().queryIntentServices(intent, 0);
        if (listQueryIntentServices == null || listQueryIntentServices.size() != 1) {
            this.mService = null;
            Log.w(TAG, " bindDragWindowService resolveInfo == null ");
            return;
        }
        ResolveInfo resolveInfo = listQueryIntentServices.get(0);
        ComponentName componentName = new ComponentName(resolveInfo.serviceInfo.packageName, resolveInfo.serviceInfo.name);
        Intent intent2 = new Intent(intent);
        intent2.setComponent(componentName);
        this.mIsBind = this.mContext.bindServiceAsUser(intent2, this.mConn, 1, new UserHandle(-2));
    }

    private void unbindDragWindowService() {
        if (this.mService != null) {
            this.mContext.unbindService(this.mConn);
            this.mIsBind = false;
            this.mService = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: removeWindow, reason: merged with bridge method [inline-methods] and merged with bridge method [inline-methods] */
    public void lambda$cleanEvents$0$SingleHandGesture() {
        if (this.mIsindowhasAdd) {
            this.mIsindowhasAdd = false;
            this.mWindowManager.removeView(this.mHintView);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: createAndAddWindow, reason: merged with bridge method [inline-methods] */
    public void lambda$addPointerEvent$2$SingleHandGesture() {
        if (this.mIsindowhasAdd) {
            return;
        }
        if (this.mHintView == null) {
            this.mHintView = new View(this.mContext);
            this.mHintView.setBackgroundColor(0);
        }
        if (this.mWindowManager == null) {
            this.mWindowManager = (WindowManager) this.mContext.getSystemService("window");
        }
        this.mWindowManager.addView(this.mHintView, getmHintViewLayoutParams());
        this.mIsindowhasAdd = true;
    }

    private WindowManager.LayoutParams getmHintViewLayoutParams() {
        WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams();
        layoutParams.type = 2027;
        layoutParams.format = 1;
        layoutParams.flags = 25167640;
        layoutParams.gravity = 48;
        layoutParams.height = 220;
        layoutParams.x = 0;
        layoutParams.y = this.mScreenHeight - 220;
        layoutParams.setTitle("SingleHand");
        layoutParams.width = -1;
        return layoutParams;
    }

    public void onDestroy() {
        releaseAll();
    }

    public static boolean setSettingEnable(Context context, boolean z) {
        if (context == null || !RealmeFeatureOption.isRealme()) {
            return false;
        }
        Settings.System.putIntForUser(context.getContentResolver(), "singlehand_enable_switch_app_key", z ? 1 : 0, -2);
        return z;
    }

    public static boolean getSettingEnable(Context context) {
        return context != null && RealmeFeatureOption.isRealme() && 1 == Settings.System.getIntForUser(context.getContentResolver(), "singlehand_enable_switch_app_key", 0, -2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void bindAll() {
        this.mIsSettingEnable = getSettingEnable(this.mContext);
        this.mContext.getContentResolver().registerContentObserver(Settings.System.getUriFor("singlehand_enable_switch_app_key"), false, this.mSingleHandSwitchStateObserver, -2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void releaseAll() {
        if (this.mSingleHandSwitchStateObserver != null) {
            this.mContext.getContentResolver().unregisterContentObserver(this.mSingleHandSwitchStateObserver);
        }
        unbindDragWindowService();
    }
}
