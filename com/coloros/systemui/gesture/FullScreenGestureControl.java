package com.coloros.systemui.gesture;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.ColorStatusBarManager;
import android.app.OppoActivityManager;
import android.content.Context;
import android.hardware.input.InputManager;
import android.os.Debug;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.os.SystemClock;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Property;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.PathInterpolator;
import android.widget.ImageView;
import android.widget.Toast;
import com.android.systemui.R;
import com.android.systemui.statusbar.phone.StatusBar;
import com.color.app.ColorAppInfo;
import com.color.compat.app.ColorAppInfoNative;
import com.color.util.UnSupportedApiVersionException;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.Util;
import com.coloros.systemui.common.manager.ColorOSNavigationBarManager;
import com.coloros.systemui.common.navbar.feature.NavBarFeatureOption;
import com.coloros.systemui.common.observer.IObserverListener;
import com.coloros.systemui.navbar.NavigationBarStatisticUtil;
import com.coloros.systemui.navbar.observer.NavStateObserver;
import com.coloros.systemui.navbar.observer.SwipeSideGestureMistouchPreventionObserver;
import com.coloros.systemui.navbar.observer.SwipeUpGestureFollowRotationObserver;
import com.coloros.systemui.navbar.observer.SwipeUpGestureMistouchPreventionObserver;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class FullScreenGestureControl {
    private static final int DEBUG_CALLER = 4;
    private static final int DECELEBRATE_TIMES = 5;
    private static final float DECELERATE_FACTOR = 1.5f;
    private static final float DECELERATE_RATIO_THRESHOLD = 0.3f;
    private static final int DISTANCE_THRESHOLD = 150;
    private static final String GESTURE_FEEDBACK_BACK_TILE = "GestureBack";
    private static final String GESTURE_FEEDBACK_CENTER_TILE = "GestureCenter";
    private static final String GESTURE_FEEDBACK_MENU_TILE = "GestureMenu";
    private static final String KEY_GESTURE_MISTOUCH_IN_GAMEMODE = "gesture_mistouch_in_game_mode";
    private static final float LIMIT_LEFT = 0.33333334f;
    private static final float LIMIT_RIGHT = 0.6666667f;
    private static final int MSG_GESTURE_FEEDBACK_BACK_ANIM = 0;
    private static final int MSG_GESTURE_FEEDBACK_CENTER_ANIM = 1;
    private static final int MSG_GESTURE_FEEDBACK_MENU_ANIM = 2;
    private static final float PATH_FACTOR_X1 = 0.42f;
    private static final float PATH_FACTOR_X2 = 0.58f;
    private static final float PATH_FACTOR_Y2 = 0.1f;
    private static final int RESPONSE_KEYEVENT_DELAYED_TIME = 0;
    public static final int SWIPE_ACTION_BACK = 4003;
    public static final int SWIPE_ACTION_CENTER = 4002;
    public static final int SWIPE_ACTION_MENU = 4001;
    public static final int SWIPE_ACTION_NONE = 4000;
    private static final String TAG = "FullScreenGestureControl";
    private static final int TOUCH_MOVE_PAUSE_TIME = 300;
    private static final float VELOCITY_DECELERATING_THRESHOLD = 0.85f;
    private static final int VELOCITY_UNIT_PIXELS_PER_SECOND = 1000;
    private final Handler mBackgroundHandler;
    private Context mContext;
    private long mDownTime;
    private GestureFeedbackAnim mFeedbackAnimBack;
    private GestureFeedbackAnim mFeedbackAnimCenter;
    private GestureFeedbackAnim mFeedbackAnimMenu;
    private ArrayList<String> mMisTouchAppWhiteList;
    private boolean mMistouchEnable;
    private Toast mNotifyMisTouchToast;
    private float mScreenHeight;
    private float mScreenWidth;
    private StatusBar mStatusBar;
    private volatile int mSwipeActionState = SWIPE_ACTION_NONE;
    private String mFistDownPoint = "";
    private volatile boolean mIsNeedSendMotionToRecent = false;
    private int mSwipeDistance = 0;
    private int mDecelerateCount = 0;
    private float mLastVelocity = 0.0f;
    private float mMaxVelocity = 0.0f;
    private int mSwipeDirection = 0;
    private boolean mHasSwipeOnceInMisTouch = false;
    private IObserverListener mGestureMistouchListener = new IObserverListener() { // from class: com.coloros.systemui.gesture.-$$Lambda$FullScreenGestureControl$hcgS7nhveYO_7Rk_gNF-dv5ejWM
        @Override // com.coloros.systemui.common.observer.IObserverListener
        public final void onChange(boolean z) {
            this.f$0.lambda$new$0$FullScreenGestureControl(z);
        }
    };
    private Runnable mMisTouchRunnable = new Runnable() { // from class: com.coloros.systemui.gesture.-$$Lambda$FullScreenGestureControl$9sd8yozTZXML0sU1egz-HpEYLHc
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.lambda$new$1$FullScreenGestureControl();
        }
    };
    private Handler mUIHandler = new Handler(Looper.getMainLooper());
    private final Handler mHandler = new Handler() { // from class: com.coloros.systemui.gesture.FullScreenGestureControl.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            int i = message.what;
            if (i == 0) {
                if (FullScreenGestureControl.this.mStatusBar == null || !ColorOSNavigationBarManager.getInstance().isGestureBarShow()) {
                    FullScreenGestureControl.this.mFeedbackAnimBack.startFeedbackAnimation(message.arg1, message.arg2);
                    return;
                } else {
                    ColorOSNavigationBarManager.getInstance().startGestureBarAnimation(message.arg1, message.arg2);
                    return;
                }
            }
            if (i == 1) {
                if (FullScreenGestureControl.this.mStatusBar == null || !ColorOSNavigationBarManager.getInstance().isGestureBarShow()) {
                    FullScreenGestureControl.this.mFeedbackAnimCenter.startFeedbackAnimation(message.arg1, message.arg2);
                    return;
                } else {
                    ColorOSNavigationBarManager.getInstance().startGestureBarAnimation(message.arg1, message.arg2);
                    return;
                }
            }
            if (i != 2) {
                return;
            }
            if (FullScreenGestureControl.this.mStatusBar == null || !ColorOSNavigationBarManager.getInstance().isGestureBarShow()) {
                FullScreenGestureControl.this.mFeedbackAnimMenu.startFeedbackAnimation(message.arg1, message.arg2);
            } else {
                ColorOSNavigationBarManager.getInstance().startGestureBarAnimation(message.arg1, message.arg2);
            }
        }
    };
    private Runnable mMenuTimerRunnable = new Runnable() { // from class: com.coloros.systemui.gesture.-$$Lambda$FullScreenGestureControl$NXpSExKXAZE8TMG0QW2iw6x3QJc
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.lambda$new$2$FullScreenGestureControl();
        }
    };
    private Runnable mBackEventRunnable = new Runnable() { // from class: com.coloros.systemui.gesture.-$$Lambda$FullScreenGestureControl$qJtfw3QDZqgiKQk7iKdTcjkWFCY
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.lambda$new$3$FullScreenGestureControl();
        }
    };
    private Runnable mHomeEventRunnable = new Runnable() { // from class: com.coloros.systemui.gesture.-$$Lambda$FullScreenGestureControl$VbdoPy-gRipFEtbqGzD1WBoK3ME
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.lambda$new$4$FullScreenGestureControl();
        }
    };
    private VelocityTracker mVelocityTracker = VelocityTracker.obtain();

    public /* synthetic */ void lambda$new$0$FullScreenGestureControl(boolean z) {
        this.mMistouchEnable = false;
        int navState = NavStateObserver.getInstance().getNavState();
        if (navState == 3) {
            if (SwipeSideGestureMistouchPreventionObserver.getInstance().getSwipeSideGestureMistouchPrevention() == 1) {
                this.mMistouchEnable = true;
            }
        } else if (navState == 2 && SwipeUpGestureMistouchPreventionObserver.getInstance().getSwipeUpGestureMistouchPrevention() == 1) {
            this.mMistouchEnable = true;
        }
        this.mHasSwipeOnceInMisTouch = false;
    }

    public /* synthetic */ void lambda$new$1$FullScreenGestureControl() {
        this.mHasSwipeOnceInMisTouch = false;
    }

    public /* synthetic */ void lambda$new$2$FullScreenGestureControl() {
        LogUtil.internal(LogUtil.TAG_COMMON, TAG, "mMenuTimerRunnable run mSwipeActionState:" + this.mSwipeActionState);
        if (this.mSwipeActionState == 4002) {
            toggleRecents();
        }
    }

    public /* synthetic */ void lambda$new$3$FullScreenGestureControl() {
        this.mSwipeActionState = SWIPE_ACTION_NONE;
        this.mDownTime = SystemClock.uptimeMillis();
        sendEvent(4, 0, 0);
        sendEvent(4, 1, 0);
    }

    public /* synthetic */ void lambda$new$4$FullScreenGestureControl() {
        this.mSwipeActionState = SWIPE_ACTION_NONE;
        this.mDownTime = SystemClock.uptimeMillis();
        sendEvent(3, 0, 0);
        sendEvent(3, 1, 0);
    }

    public FullScreenGestureControl(Context context, StatusBar statusBar, Handler handler) {
        this.mContext = context;
        this.mStatusBar = statusBar;
        this.mBackgroundHandler = handler;
        this.mFeedbackAnimBack = new GestureFeedbackAnim(context, GESTURE_FEEDBACK_BACK_TILE);
        this.mFeedbackAnimCenter = new GestureFeedbackAnim(context, GESTURE_FEEDBACK_CENTER_TILE);
        this.mFeedbackAnimMenu = new GestureFeedbackAnim(context, GESTURE_FEEDBACK_MENU_TILE);
        initMistouchPrevention();
    }

    public void initMistouchPrevention() {
        initMistouchAppWhiteList();
        this.mMistouchEnable = isMistouchEnabled();
        SwipeSideGestureMistouchPreventionObserver.getInstance().addListener(this.mGestureMistouchListener);
        SwipeUpGestureMistouchPreventionObserver.getInstance().addListener(this.mGestureMistouchListener);
        NavStateObserver.getInstance().addListener(this.mGestureMistouchListener);
    }

    public void initMistouchAppWhiteList() {
        this.mMisTouchAppWhiteList = new ArrayList<>();
        this.mMisTouchAppWhiteList.add("com.tencent.tmgp.sgame");
    }

    public boolean isInMisTouchAppWhiteListWhenBack(String str) {
        if (this.mSwipeActionState != 4003) {
            return false;
        }
        Iterator<String> it = this.mMisTouchAppWhiteList.iterator();
        while (it.hasNext()) {
            if (str.contains(it.next())) {
                return true;
            }
        }
        return false;
    }

    public void setScreenSize(int i, int i2) {
        this.mScreenWidth = i;
        this.mScreenHeight = i2;
    }

    public boolean checkFullScreenGesture(boolean z, int i, int i2, int i3, boolean z2, boolean z3) {
        boolean zIsKeyguardLocked;
        ColorOSNavigationBarManager.getInstance().setSideGestureDetectToView(true);
        boolean zCheckSwipeAction = false;
        if (ColorOSNavigationBarManager.getInstance().isTopWindowZoom() && (i3 == 1 || i3 == 3)) {
            ColorOSNavigationBarManager.getInstance().setSideGestureDetectToView(false);
        }
        this.mSwipeActionState = SWIPE_ACTION_NONE;
        if (((NavBarFeatureOption.isNavSupport() && !z2) || z3) && ColorOSNavigationBarManager.getInstance().isNavGestureMode()) {
            if (z) {
                zIsKeyguardLocked = ColorOSNavigationBarManager.getInstance().isKeyguardLocked();
                LogUtil.internal(LogUtil.TAG_COMMON, TAG, "checkFullScreenGesture mKeyguardManager.isKeyguardShown() " + zIsKeyguardLocked + " isScreenShotEditWindow " + z3);
            } else {
                zIsKeyguardLocked = false;
            }
            if (!zIsKeyguardLocked || z3) {
                zCheckSwipeAction = checkSwipeAction(i, i2, i3);
            }
        }
        LogUtil.internal(LogUtil.TAG_COMMON, TAG, "checkFullScreenGesture result " + zCheckSwipeAction + " mSwipeActionState " + this.mSwipeActionState);
        return zCheckSwipeAction;
    }

    private boolean checkSwipeAction(int i, int i2, int i3) {
        this.mFistDownPoint = "X:" + i + "  Y:" + i2 + " rotation:" + i3;
        float f = (((float) i) * 1.0f) / this.mScreenWidth;
        if (SwipeUpGestureFollowRotationObserver.getInstance().isGestureUpRangePinningMode()) {
            if (i3 == 1) {
                float f2 = this.mScreenHeight;
                f = (f2 - (i2 * 1.0f)) / f2;
            } else if (i3 == 3) {
                f = (i2 * 1.0f) / this.mScreenHeight;
            }
        }
        return checkSwipeAction(f, i3);
    }

    private boolean checkSwipeAction(float f, int i) {
        int i2 = ColorOSNavigationBarManager.getInstance().mShortcutsCenterGestureDirection;
        boolean z = true;
        if (ColorOSNavigationBarManager.getInstance().getGestureKeysMode() == 1 || ColorOSNavigationBarManager.getInstance().getNavState() == 3) {
            this.mSwipeActionState = SWIPE_ACTION_CENTER;
        } else if (ColorOSNavigationBarManager.getInstance().getGestureKeysMode() != 0 && ColorOSNavigationBarManager.getInstance().getGestureKeysMode() != 3 && ColorOSNavigationBarManager.getInstance().getGestureKeysMode() != 2) {
            z = false;
        } else if (f < LIMIT_LEFT) {
            if (ColorOSNavigationBarManager.getInstance().getGestureKeysMode() != 2 && i2 == 0) {
                this.mSwipeActionState = SWIPE_ACTION_MENU;
            } else {
                this.mSwipeActionState = SWIPE_ACTION_BACK;
            }
        } else if (f >= LIMIT_RIGHT) {
            if (ColorOSNavigationBarManager.getInstance().getGestureKeysMode() == 2 || i2 == 0) {
                this.mSwipeActionState = SWIPE_ACTION_BACK;
            } else {
                this.mSwipeActionState = SWIPE_ACTION_MENU;
            }
        } else {
            this.mSwipeActionState = SWIPE_ACTION_CENTER;
        }
        LogUtil.internal(LogUtil.TAG_COMMON, TAG, "checkSwipeAction mSwipeActionState " + this.mSwipeActionState + " result " + z + " gestureDirection " + i2);
        return z;
    }

    private boolean isAppRequestLand(ColorAppInfoNative colorAppInfoNative) {
        int i = colorAppInfoNative.orientation;
        return i == 0 || i == 6 || i == 8 || i == 11;
    }

    private boolean checkTopAppEnableMistouchPrevention(int i) {
        if (i == 0 || i == 2) {
            return false;
        }
        int i2 = Settings.Secure.getInt(this.mContext.getContentResolver(), KEY_GESTURE_MISTOUCH_IN_GAMEMODE, 0);
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "check mistouch prevention, appType(game --1; app--0):" + i2);
        if (i2 != -1) {
            return i2 == 1;
        }
        return checkMisTouchPreventionByFrwksApi();
    }

    private boolean checkMisTouchPreventionByFrwksApi() {
        OppoActivityManager oppoActivityManager = new OppoActivityManager();
        List arrayList = new ArrayList();
        try {
            arrayList = oppoActivityManager.getAllTopAppInfos();
            LogUtil.internal(LogUtil.TAG_NAVBAR, TAG, "appinfos: " + arrayList);
        } catch (RemoteException e) {
            LogUtil.trace(LogUtil.TAG_NAVBAR, TAG, "remote exception when get app info :", e);
        }
        if (arrayList != null && arrayList.size() == 1) {
            try {
                ColorAppInfo colorAppInfo = (ColorAppInfo) arrayList.get(0);
                LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "colorappinfo: " + colorAppInfo);
                if (colorAppInfo != null) {
                    ColorAppInfoNative colorAppInfoNative = new ColorAppInfoNative(colorAppInfo);
                    if (new ColorStatusBarManager().getTopIsFullscreen() && isAppRequestLand(colorAppInfoNative) && (!colorAppInfo.topActivity.getPackageName().equals(colorAppInfoNative.launchedFromPackage) || colorAppInfoNative.isRootActivity)) {
                        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "launched from local or root activity:" + colorAppInfoNative.isRootActivity);
                        return true;
                    }
                }
            } catch (RemoteException | UnSupportedApiVersionException e2) {
                LogUtil.trace(LogUtil.TAG_NAVBAR, TAG, "remote exception: ", e2);
            }
        }
        return false;
    }

    public boolean checkMistouch(int i) {
        String currentTopAppPackageName = Util.getCurrentTopAppPackageName();
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "onInputEvent mistouchEnable:" + this.mMistouchEnable + ",rotation:" + i + ",hasSwipeOnce:" + this.mHasSwipeOnceInMisTouch + ",topAppPkg:" + currentTopAppPackageName + " topIsFullScreen:" + ColorOSNavigationBarManager.getInstance().getTopIsFullscreen());
        if (this.mMistouchEnable && !isInMisTouchAppWhiteListWhenBack(currentTopAppPackageName) && checkTopAppEnableMistouchPrevention(i) && !this.mHasSwipeOnceInMisTouch) {
            this.mHasSwipeOnceInMisTouch = true;
            this.mUIHandler.postDelayed(this.mMisTouchRunnable, 2000L);
            this.mNotifyMisTouchToast = Toast.makeText(this.mContext, R.string.oppo_navigation_gesture_swipe_side_mistouch_tips, 0);
            this.mNotifyMisTouchToast.show();
            return false;
        }
        this.mHasSwipeOnceInMisTouch = false;
        this.mUIHandler.removeCallbacks(this.mMisTouchRunnable);
        Toast toast = this.mNotifyMisTouchToast;
        if (toast != null) {
            toast.cancel();
        }
        return true;
    }

    public boolean handleNavGestures(MotionEvent motionEvent, int i, int i2) {
        LogUtil.internal(LogUtil.TAG_COMMON, TAG, "handleNavGestures direction " + i + " mSwipeActionState " + this.mSwipeActionState);
        if (!checkMistouch(i2)) {
            return false;
        }
        boolean z = true;
        if (this.mSwipeActionState == 4002) {
            if (!NavBarFeatureOption.isGestureFollowSupport()) {
                this.mHandler.obtainMessage(1, SWIPE_ACTION_CENTER, i).sendToTarget();
            }
            if (ColorOSNavigationBarManager.getInstance().getGestureKeysMode() == 1 || ColorOSNavigationBarManager.getInstance().getGestureKeysMode() == 2 || ColorOSNavigationBarManager.getInstance().getNavState() == 3) {
                this.mStatusBar.preloadRecentApps();
                if (!this.mBackgroundHandler.hasCallbacks(this.mMenuTimerRunnable)) {
                    this.mBackgroundHandler.postDelayed(this.mMenuTimerRunnable, 300L);
                }
            } else {
                this.mSwipeActionState = SWIPE_ACTION_NONE;
                if (!NavBarFeatureOption.isGestureFollowSupport()) {
                    this.mHandler.obtainMessage(1, SWIPE_ACTION_CENTER, i).sendToTarget();
                }
                this.mBackgroundHandler.postDelayed(this.mHomeEventRunnable, 0L);
            }
        } else {
            if (this.mSwipeActionState == 4003) {
                this.mSwipeActionState = SWIPE_ACTION_NONE;
                if (!NavBarFeatureOption.isGestureFollowSupport()) {
                    this.mHandler.obtainMessage(0, SWIPE_ACTION_BACK, i).sendToTarget();
                }
                this.mBackgroundHandler.postDelayed(this.mBackEventRunnable, 0L);
            } else if (this.mSwipeActionState == 4001) {
                if (ColorOSNavigationBarManager.getInstance().getGestureKeysMode() == 2) {
                    this.mSwipeActionState = SWIPE_ACTION_NONE;
                    if (!NavBarFeatureOption.isGestureFollowSupport()) {
                        this.mHandler.obtainMessage(0, SWIPE_ACTION_MENU, i).sendToTarget();
                    }
                    this.mBackgroundHandler.postDelayed(this.mBackEventRunnable, 0L);
                } else {
                    this.mStatusBar.preloadRecentApps();
                    if (!NavBarFeatureOption.isGestureFollowSupport()) {
                        this.mHandler.obtainMessage(2, SWIPE_ACTION_MENU, i).sendToTarget();
                    }
                    toggleRecents();
                }
            }
            z = false;
        }
        if (!z) {
            i = 0;
        }
        this.mSwipeDirection = i;
        return z;
    }

    public void addPointerEvent(MotionEvent motionEvent) {
        if (motionEvent == null) {
            return;
        }
        LogUtil.internal(LogUtil.TAG_COMMON, TAG, "addPointerEvent event:" + motionEvent);
        this.mVelocityTracker.addMovement(motionEvent);
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 0) {
            if (this.mSwipeActionState == 4002) {
                this.mVelocityTracker.clear();
                this.mLastVelocity = 0.0f;
                this.mDecelerateCount = 0;
                this.mMaxVelocity = 0.0f;
                this.mSwipeDistance = 0;
                return;
            }
            return;
        }
        if (actionMasked != 1) {
            if (actionMasked == 2) {
                if (this.mSwipeActionState != 4002 || this.mSwipeDirection == 0 || this.mIsNeedSendMotionToRecent || !isTransitionGestureState()) {
                    return;
                }
                this.mVelocityTracker.computeCurrentVelocity(1000);
                float velocity = getVelocity(this.mVelocityTracker);
                if (velocity < this.mMaxVelocity) {
                    this.mMaxVelocity = velocity;
                }
                if (velocity != 0.0f && velocity / this.mLastVelocity < VELOCITY_DECELERATING_THRESHOLD) {
                    this.mDecelerateCount++;
                } else {
                    this.mDecelerateCount = 0;
                }
                this.mSwipeDistance = ((int) this.mScreenHeight) - ((int) motionEvent.getY());
                LogUtil.internal(LogUtil.TAG_COMMON, TAG, "addPointerEvent r:" + (velocity / this.mLastVelocity) + " v:" + velocity + " mLastVelocity:" + this.mLastVelocity + " mMaxVelocity:" + this.mMaxVelocity + " mDecelerateCount:" + this.mDecelerateCount + " mSwipeDistance:" + this.mSwipeDistance);
                if (velocity != 0.0f && this.mSwipeDistance > 150 && this.mDecelerateCount >= 5 && velocity > this.mMaxVelocity * 0.3f) {
                    toggleRecents();
                    return;
                } else {
                    this.mLastVelocity = velocity;
                    return;
                }
            }
            if (actionMasked != 3) {
                boolean z = this.mIsNeedSendMotionToRecent;
                return;
            }
        }
        if (this.mSwipeDirection != 0) {
            if (this.mBackgroundHandler.hasCallbacks(this.mMenuTimerRunnable)) {
                this.mBackgroundHandler.removeCallbacks(this.mMenuTimerRunnable);
            }
            if (this.mSwipeActionState == 4002) {
                this.mBackgroundHandler.post(this.mHomeEventRunnable);
            } else if (this.mSwipeActionState != 4001) {
                boolean z2 = this.mIsNeedSendMotionToRecent;
            }
            this.mIsNeedSendMotionToRecent = false;
            this.mSwipeDirection = 0;
        }
    }

    private float getVelocity(VelocityTracker velocityTracker) {
        return this.mSwipeDirection == 1 ? velocityTracker.getYVelocity() : velocityTracker.getXVelocity();
    }

    private boolean isTransitionGestureState() {
        if (ColorOSNavigationBarManager.getInstance().getNavState() != 3) {
            if (ColorOSNavigationBarManager.getInstance().getNavState() != 2) {
                return false;
            }
            if (ColorOSNavigationBarManager.getInstance().getGestureKeysMode() != 2 && ColorOSNavigationBarManager.getInstance().getGestureKeysMode() != 1) {
                return false;
            }
        }
        return true;
    }

    private void toggleRecents() {
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "toggleRecents isGestureTransitionMode:" + ColorOSNavigationBarManager.getInstance().isGestureTransitionMode() + " ignoreState:" + ColorOSNavigationBarManager.getInstance().getHomeMenuKeyIgnoreState() + " isKeyguardLocked:" + ColorOSNavigationBarManager.getInstance().isKeyguardLocked());
        this.mDownTime = SystemClock.uptimeMillis();
        sendEvent(NavigationBarStatisticUtil.NavBarClickHelper.SWITCH_CODE, 0, 0);
        sendEvent(NavigationBarStatisticUtil.NavBarClickHelper.SWITCH_CODE, 1, 0);
        this.mIsNeedSendMotionToRecent = true;
        this.mSwipeActionState = SWIPE_ACTION_NONE;
    }

    private void sendEvent(int i, int i2, int i3) {
        String str;
        if (i2 == 0) {
            if (i == 3) {
                str = NavigationBarStatisticUtil.NAV_KEY_HOME;
            } else if (i != 4) {
                str = i != 187 ? "" : NavigationBarStatisticUtil.NAV_KEY_MENU;
            } else {
                str = NavigationBarStatisticUtil.NAV_KEY_BACK;
            }
            if (!TextUtils.isEmpty(str) && !TextUtils.isEmpty(this.mFistDownPoint)) {
                NavigationBarStatisticUtil.collectNavGestureState(this.mContext, str, this.mFistDownPoint);
            }
        }
        sendEvent(i, i2, i3, SystemClock.uptimeMillis());
    }

    private void sendEvent(int i, int i2, int i3, long j) {
        LogUtil.internal(LogUtil.TAG_COMMON, TAG, "sendEvent action:" + i2 + ",code:" + i + ",flags:" + i3 + ",when:" + j + ",callers:" + Debug.getCallers(4));
        InputManager.getInstance().injectInputEvent(new KeyEvent(this.mDownTime, j, i2, i, (i3 & 128) != 0 ? 1 : 0, 0, -1, 0, i3 | 8 | 64, 257), 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    final class GestureFeedbackAnim {
        private static final int FEEDBACK_ANIM_DROP_IN_DURATION = 100;
        private static final int FEEDBACK_ANIM_DROP_OUT_DURATION = 250;
        private Context mContext;
        private AnimatorSet mFeedbackAnimatorSet;
        private int mFeedbackViewHeight;
        private int mFeedbackViewWidth;
        private ImageView mFeedbacklImage;
        private View mFeedbacklayout;
        private WindowManager mWindowManager;
        private String mWindowTile;
        private Object mAnimationLock = new Object();
        private boolean mGestureFeedbackAnimLayoutExist = false;

        public GestureFeedbackAnim(Context context, String str) {
            this.mContext = context;
            this.mWindowTile = str;
            this.mFeedbacklayout = View.inflate(context, R.layout.navbar_shortcuts_gesture_feedback, null);
            this.mFeedbacklImage = (ImageView) this.mFeedbacklayout.findViewById(R.id.gestrue_feedback);
            this.mFeedbackViewWidth = this.mContext.getResources().getDimensionPixelSize(R.dimen.oppo_shortcuts_gesture_width);
            this.mFeedbackViewHeight = this.mContext.getResources().getDimensionPixelSize(R.dimen.oppo_shortcuts_gesture_height);
            this.mWindowManager = (WindowManager) this.mContext.getSystemService("window");
        }

        public void startFeedbackAnimation(int i, int i2) {
            synchronized (this.mAnimationLock) {
                initFeedbackAnimation(i, i2);
                this.mFeedbackAnimatorSet.start();
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void removeFeedbackView() {
            synchronized (this.mAnimationLock) {
                if (this.mGestureFeedbackAnimLayoutExist) {
                    this.mWindowManager.removeView(this.mFeedbacklayout);
                    this.mGestureFeedbackAnimLayoutExist = false;
                }
            }
        }

        private void initFeedbackAnimation(int i, int i2) {
            try {
                this.mWindowManager.addView(this.mFeedbacklayout, getWindowLayoutParams(i, i2));
                this.mGestureFeedbackAnimLayoutExist = true;
            } catch (Exception e) {
                LogUtil.normal(LogUtil.TAG_NAVBAR, FullScreenGestureControl.TAG, "feedback ---mWindowManager.addView Exception " + e);
            }
            if (i2 == 2) {
                this.mFeedbacklImage.setImageResource(R.drawable.navbar_shortcuts_gesture_feedback_right);
            } else if (i2 == 3) {
                this.mFeedbacklImage.setImageResource(R.drawable.navbar_shortcuts_gesture_feedback_left);
            } else {
                this.mFeedbacklImage.setImageResource(R.drawable.navbar_shortcuts_gesture_feedback_bottom);
            }
            ValueAnimator valueAnimatorCreateFeedbackDropInAnimation = createFeedbackDropInAnimation(i2);
            ValueAnimator valueAnimatorCreateFeedbackDropOutAnimation = createFeedbackDropOutAnimation(i2);
            this.mFeedbackAnimatorSet = new AnimatorSet();
            this.mFeedbackAnimatorSet.playSequentially(valueAnimatorCreateFeedbackDropInAnimation, valueAnimatorCreateFeedbackDropOutAnimation);
            this.mFeedbackAnimatorSet.addListener(new AnimatorListenerAdapter() { // from class: com.coloros.systemui.gesture.FullScreenGestureControl.GestureFeedbackAnim.1
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    GestureFeedbackAnim.this.removeFeedbackView();
                }
            });
        }

        private WindowManager.LayoutParams getWindowLayoutParams(int i, int i2) {
            WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams(-1, -1, 2018, 1304, -3);
            LogUtil.internal(LogUtil.TAG_COMMON, FullScreenGestureControl.TAG, "Feedback --- direction " + i2 + " swipeAction " + i);
            if (i2 == 2) {
                if (i == 4002) {
                    layoutParams.gravity = 8388629;
                } else if (i == 4003) {
                    if (ColorOSNavigationBarManager.getInstance().mShortcutsCenterGestureDirection == 0) {
                        layoutParams.gravity = 8388661;
                    } else {
                        layoutParams.gravity = 8388693;
                    }
                } else if (ColorOSNavigationBarManager.getInstance().mShortcutsCenterGestureDirection == 0) {
                    layoutParams.gravity = 8388693;
                } else {
                    layoutParams.gravity = 8388661;
                }
                layoutParams.width = this.mFeedbackViewHeight;
                layoutParams.height = this.mFeedbackViewWidth;
            } else if (i2 == 3) {
                if (i == 4002) {
                    layoutParams.gravity = 8388627;
                } else if (i == 4003) {
                    if (ColorOSNavigationBarManager.getInstance().mShortcutsCenterGestureDirection == 0) {
                        layoutParams.gravity = 8388691;
                    } else {
                        layoutParams.gravity = 8388659;
                    }
                } else if (ColorOSNavigationBarManager.getInstance().mShortcutsCenterGestureDirection == 0) {
                    layoutParams.gravity = 8388659;
                } else {
                    layoutParams.gravity = 8388691;
                }
                layoutParams.width = this.mFeedbackViewHeight;
                layoutParams.height = this.mFeedbackViewWidth;
            } else {
                if (i == 4002) {
                    layoutParams.gravity = 81;
                } else if (i == 4003) {
                    if (ColorOSNavigationBarManager.getInstance().mShortcutsCenterGestureDirection == 0) {
                        layoutParams.gravity = 8388693;
                    } else {
                        layoutParams.gravity = 8388691;
                    }
                } else if (ColorOSNavigationBarManager.getInstance().mShortcutsCenterGestureDirection == 0) {
                    layoutParams.gravity = 8388691;
                } else {
                    layoutParams.gravity = 8388693;
                }
                layoutParams.width = this.mFeedbackViewWidth;
                layoutParams.height = this.mFeedbackViewHeight;
            }
            layoutParams.setTitle(this.mWindowTile);
            return layoutParams;
        }

        private ValueAnimator createFeedbackDropInAnimation(int i) {
            ObjectAnimator objectAnimatorOfFloat;
            if (i == 2) {
                this.mFeedbacklImage.setTranslationY(0.0f);
                this.mFeedbacklImage.setTranslationX(this.mFeedbackViewHeight);
                objectAnimatorOfFloat = ObjectAnimator.ofFloat(this.mFeedbacklImage, (Property<ImageView, Float>) View.TRANSLATION_X, 0.0f);
            } else if (i == 3) {
                this.mFeedbacklImage.setTranslationY(0.0f);
                this.mFeedbacklImage.setTranslationX(-this.mFeedbackViewHeight);
                objectAnimatorOfFloat = ObjectAnimator.ofFloat(this.mFeedbacklImage, (Property<ImageView, Float>) View.TRANSLATION_X, 0.0f);
            } else {
                this.mFeedbacklImage.setTranslationX(0.0f);
                this.mFeedbacklImage.setTranslationY(this.mFeedbackViewHeight);
                objectAnimatorOfFloat = ObjectAnimator.ofFloat(this.mFeedbacklImage, (Property<ImageView, Float>) View.TRANSLATION_Y, 0.0f);
            }
            objectAnimatorOfFloat.setInterpolator(new DecelerateInterpolator(1.5f));
            objectAnimatorOfFloat.setDuration(100L);
            objectAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.gesture.-$$Lambda$FullScreenGestureControl$GestureFeedbackAnim$0QvR8VGEggtZ8tQZqfa9lCOlJh8
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                    this.f$0.lambda$createFeedbackDropInAnimation$0$FullScreenGestureControl$GestureFeedbackAnim(valueAnimator);
                }
            });
            return objectAnimatorOfFloat;
        }

        public /* synthetic */ void lambda$createFeedbackDropInAnimation$0$FullScreenGestureControl$GestureFeedbackAnim(ValueAnimator valueAnimator) {
            this.mFeedbacklImage.setAlpha((1.0f - (Math.abs(((Float) valueAnimator.getAnimatedValue()).floatValue()) / this.mFeedbackViewHeight)) * 0.7f);
        }

        private ValueAnimator createFeedbackDropOutAnimation(int i) {
            ObjectAnimator objectAnimatorOfFloat;
            if (i == 2) {
                objectAnimatorOfFloat = ObjectAnimator.ofFloat(this.mFeedbacklImage, (Property<ImageView, Float>) View.TRANSLATION_X, this.mFeedbackViewHeight);
            } else if (i == 3) {
                objectAnimatorOfFloat = ObjectAnimator.ofFloat(this.mFeedbacklImage, (Property<ImageView, Float>) View.TRANSLATION_X, -this.mFeedbackViewHeight);
            } else {
                objectAnimatorOfFloat = ObjectAnimator.ofFloat(this.mFeedbacklImage, (Property<ImageView, Float>) View.TRANSLATION_Y, this.mFeedbackViewHeight);
            }
            objectAnimatorOfFloat.setDuration(250L);
            objectAnimatorOfFloat.setInterpolator(new PathInterpolator(FullScreenGestureControl.PATH_FACTOR_X1, 0.0f, FullScreenGestureControl.PATH_FACTOR_X2, 0.1f));
            objectAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.gesture.-$$Lambda$FullScreenGestureControl$GestureFeedbackAnim$5L05Rd13Nswnx7_-cXS0hxfjoNA
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                    this.f$0.lambda$createFeedbackDropOutAnimation$1$FullScreenGestureControl$GestureFeedbackAnim(valueAnimator);
                }
            });
            return objectAnimatorOfFloat;
        }

        public /* synthetic */ void lambda$createFeedbackDropOutAnimation$1$FullScreenGestureControl$GestureFeedbackAnim(ValueAnimator valueAnimator) {
            this.mFeedbacklImage.setAlpha((1.0f - (Math.abs(((Float) valueAnimator.getAnimatedValue()).floatValue()) / this.mFeedbackViewHeight)) * 0.7f);
        }
    }

    public int getSwipeActionState() {
        return this.mSwipeActionState;
    }

    private boolean isMistouchEnabled() {
        if (SwipeSideGestureMistouchPreventionObserver.getInstance().getSwipeSideGestureMistouchPrevention() == 1 && NavStateObserver.getInstance().getNavState() == 3) {
            return true;
        }
        return SwipeUpGestureMistouchPreventionObserver.getInstance().getSwipeUpGestureMistouchPrevention() == 1 && NavStateObserver.getInstance().getNavState() == 2;
    }
}
