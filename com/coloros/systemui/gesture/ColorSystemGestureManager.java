package com.coloros.systemui.gesture;

import android.app.KeyguardManager;
import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IOppoExInputCallBack;
import android.os.IOppoExService;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.InputEvent;
import android.view.MotionEvent;
import android.view.OppoScreenDragUtil;
import android.view.WindowManager;
import android.view.WindowManagerGlobal;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.recents.OverviewProxyService;
import com.android.systemui.shared.system.RotationWatcher;
import com.android.systemui.statusbar.phone.StatusBar;
import com.android.systemui.statusbar.policy.ConfigurationController;
import com.color.compat.view.WindowManagerNative;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.Util;
import com.coloros.systemui.common.manager.ColorOSNavigationBarManager;
import com.coloros.systemui.common.navbar.feature.NavBarFeatureOption;
import com.coloros.systemui.common.settingsvalue.SingleHandGesture;
import com.coloros.systemui.gesture.sidegesture.ColorSideGestureManager;
import com.coloros.systemui.navbar.observer.NavStateObserver;
import com.coloros.systemui.navbar.observer.SwipeUpGestureFollowRotationObserver;
import com.coloros.systemui.navbar.observer.VirtualKeyCombinationTypeObserver;
import com.coloros.systemui.stackdivider.SplitToggleHelper;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
public class ColorSystemGestureManager extends RotationWatcher {
    private static final int CANCEL_SEND_DELAY_TIME = 200;
    private static final float GESTURE_BOTTOM_AREA_PROP = 0.05f;
    static final int GESTURE_FULL_SCREEN = 2001;
    static final int GESTURE_HINT = 2002;
    static final int GESTURE_NONE = 2000;
    static final int GESTURE_SIDE = 2003;
    private static final float GESTURE_SIDE_AREA_PROP = 0.067f;
    static final int GESTURE_TRANSIENT_BAR = 2004;
    public static final int INVALID_ACTION_DOWN = 1001;
    private static final long PROCESS_TIME_OUT = 50;
    public static final int SUCCEED_ACTION_DOWN = 1002;
    static final int SWIPE_FROM_BOTTOM = 1;
    static final int SWIPE_FROM_LEFT = 3;
    static final int SWIPE_FROM_RIGHT = 2;
    static final int SWIPE_NONE = 0;
    private static final String TAG = "ColorSystemGestureManager";
    public static final int VALID_ACTION_DOWN = 1000;
    private static long sMotionDownTime;
    private static long sReceiveDownTime;
    private final int MAX_LOAD_OPPO_EXSERVICE_WAIT_TIME;
    private final Handler mBackgroundHandler;
    private TransientBarController mBarController;
    private int mBottomGestureAreaHeight;
    private MotionEvent mCancelEvent;
    private Runnable mCancelTimeOutRunnable;
    private ColorSideGestureManager mColorSideGestureManager;
    private Context mContext;
    private int mCurloadOppoExServiceWaitTime;
    private Display mDisplay;
    private DisplayMetrics mDisplayMetrics;
    private MotionEvent mDownEvent;
    private IOppoExService mExService;
    private FullScreenGestureControl mFullScreenGestureControl;
    private int mGestureDownState;
    private ColorSystemGestureManager mGestureManager;
    private int mGestureMode;
    private Long mGestureTransitionDownTime;
    private Handler mHandler;
    private boolean mHasMoveEvent;
    private boolean mHasRegistered;
    private int mHeight;
    private IOppoExInputCallBack.Stub mInputReceiver;
    private boolean mIsImeWindowTop;
    private boolean mIsPanelExpanded;
    private boolean mIsSendDownEvent;
    private boolean mIsValidTouchEvent;
    private KeyguardManager mKeyguardManager;
    private ArrayList<MotionEvent> mPointerEvent;
    private final Runnable mRetryGetOppoExServiceCallback;
    private int mRotation;
    private int mScreenHeight;
    private int mScreenWidth;
    private boolean mShouldIgnoreInPinningGestureMode;
    private int mSideGestureAreaWidth;
    private SingleHandGesture mSingleHandGesture;
    private StatusBar mStatusBar;
    private int mSwipeDirection;
    private SystemGesturesPointerEventUtils mSystemGestures;
    private SystemGesturesPointerEventUtils.Callbacks mSystemGesturesCallbacks;
    private MotionEvent mUpEvent;
    private int mWidth;
    private WindowManager mWindowManager;

    /* JADX INFO: renamed from: com.coloros.systemui.gesture.ColorSystemGestureManager$2, reason: invalid class name */
    class AnonymousClass2 implements Runnable {
        AnonymousClass2() {
        }

        @Override // java.lang.Runnable
        public void run() {
            if (ColorSystemGestureManager.this.mCancelEvent != null) {
                ColorSystemGestureManager.this.mHandler.post(new Runnable() { // from class: com.coloros.systemui.gesture.-$$Lambda$ColorSystemGestureManager$2$L7GEBAV1nj5UiWKbqCIHnxzX9r0
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$run$0$ColorSystemGestureManager$2();
                    }
                });
                if (ColorSystemGestureManager.this.mCancelEvent != null) {
                    ColorSystemGestureManager.this.mCancelEvent = null;
                }
                ColorSystemGestureManager.this.mHasMoveEvent = false;
                ColorSystemGestureManager.this.mIsValidTouchEvent = false;
                ColorSystemGestureManager.this.mIsSendDownEvent = false;
                ColorSystemGestureManager.this.mGestureDownState = 1001;
            }
        }

        public /* synthetic */ void lambda$run$0$ColorSystemGestureManager$2() {
            ColorSystemGestureManager colorSystemGestureManager = ColorSystemGestureManager.this;
            colorSystemGestureManager.addPointerEvent(colorSystemGestureManager.mCancelEvent);
        }
    }

    /* JADX INFO: renamed from: com.coloros.systemui.gesture.ColorSystemGestureManager$3, reason: invalid class name */
    class AnonymousClass3 extends IOppoExInputCallBack.Stub {
        AnonymousClass3() {
        }

        public void onInputEvent(InputEvent inputEvent) {
            if (!(inputEvent instanceof MotionEvent) || (inputEvent.getSource() & 2) == 0) {
                return;
            }
            boolean z = ColorSystemGestureManager.this.mKeyguardManager.isKeyguardLocked() && !ColorSystemGestureManager.this.mStatusBar.isOccluded();
            final MotionEvent motionEventOffsetEvent = ColorSystemGestureManager.this.offsetEvent((MotionEvent) inputEvent);
            if (motionEventOffsetEvent.getAction() == 0) {
                LogUtil.normal(LogUtil.TAG_NAVBAR, ColorSystemGestureManager.TAG, "onInputEvent down event:" + motionEventOffsetEvent);
                if (!ColorSystemGestureManager.this.mIsValidTouchEvent) {
                    ColorSystemGestureManager colorSystemGestureManager = ColorSystemGestureManager.this;
                    colorSystemGestureManager.mGestureDownState = colorSystemGestureManager.verifyValidTouchDown(motionEventOffsetEvent, z);
                    ColorSystemGestureManager.this.mHasMoveEvent = false;
                    if (ColorSystemGestureManager.this.mGestureDownState == 1002) {
                        ColorSystemGestureManager.this.mIsValidTouchEvent = true;
                    } else {
                        ColorSystemGestureManager.this.mIsValidTouchEvent = false;
                    }
                }
            }
            if (ColorSystemGestureManager.this.mIsValidTouchEvent && ColorSystemGestureManager.this.mIsSendDownEvent) {
                if (motionEventOffsetEvent.getAction() == 3) {
                    ColorSystemGestureManager.this.mCancelEvent = MotionEvent.obtain(motionEventOffsetEvent);
                    ColorSystemGestureManager.this.mCancelEvent.setAction(1);
                    if (ColorSystemGestureManager.this.mHandler.hasCallbacks(ColorSystemGestureManager.this.mCancelTimeOutRunnable)) {
                        ColorSystemGestureManager.this.mHandler.removeCallbacks(ColorSystemGestureManager.this.mCancelTimeOutRunnable);
                    }
                    ColorSystemGestureManager.this.mHandler.postDelayed(ColorSystemGestureManager.this.mCancelTimeOutRunnable, 200L);
                    ColorSystemGestureManager.this.mHandler.post(new Runnable() { // from class: com.coloros.systemui.gesture.-$$Lambda$ColorSystemGestureManager$3$WfDKB3e7iICyrfP4lCsdjlUEepE
                        @Override // java.lang.Runnable
                        public final void run() {
                            this.f$0.lambda$onInputEvent$0$ColorSystemGestureManager$3();
                        }
                    });
                } else if (motionEventOffsetEvent.getAction() == 0) {
                    if (ColorSystemGestureManager.this.mHandler.hasCallbacks(ColorSystemGestureManager.this.mCancelTimeOutRunnable)) {
                        ColorSystemGestureManager.this.mHandler.removeCallbacks(ColorSystemGestureManager.this.mCancelTimeOutRunnable);
                    }
                    if (motionEventOffsetEvent.getEventTime() - motionEventOffsetEvent.getDownTime() == 1) {
                        ColorSystemGestureManager.this.mIsValidTouchEvent = false;
                        ColorSystemGestureManager.this.mIsSendDownEvent = false;
                    }
                    if (ColorSystemGestureManager.this.mCancelEvent != null && ((ColorSystemGestureManager.this.mCancelEvent.getX() != motionEventOffsetEvent.getX() || ColorSystemGestureManager.this.mCancelEvent.getY() != motionEventOffsetEvent.getY()) && !ColorSystemGestureManager.this.mHasMoveEvent)) {
                        ColorSystemGestureManager.this.mHandler.post(new Runnable() { // from class: com.coloros.systemui.gesture.-$$Lambda$ColorSystemGestureManager$3$2oYEJbDhkm4gJIwhjlj8smYjVP4
                            @Override // java.lang.Runnable
                            public final void run() {
                                this.f$0.lambda$onInputEvent$1$ColorSystemGestureManager$3();
                            }
                        });
                        ColorSystemGestureManager.this.mIsSendDownEvent = true;
                    }
                }
            }
            if (ColorSystemGestureManager.this.mIsValidTouchEvent && motionEventOffsetEvent.getAction() != 3 && (motionEventOffsetEvent.getAction() != 0 || !ColorSystemGestureManager.this.mIsSendDownEvent)) {
                ColorSystemGestureManager.this.mHandler.post(new Runnable() { // from class: com.coloros.systemui.gesture.-$$Lambda$ColorSystemGestureManager$3$2hxud44g_wY7ltahS6y3WBYG_44
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onInputEvent$2$ColorSystemGestureManager$3(motionEventOffsetEvent);
                    }
                });
                ColorSystemGestureManager.this.mIsSendDownEvent = true;
                if (motionEventOffsetEvent.getAction() == 2) {
                    ColorSystemGestureManager.this.mHasMoveEvent = true;
                }
            }
            if (motionEventOffsetEvent.getAction() == 1) {
                if (ColorSystemGestureManager.this.mGestureDownState == 1000) {
                    ColorInputInjector.getInstance().injectMotionEvent(motionEventOffsetEvent);
                }
                if (ColorSystemGestureManager.this.mCancelEvent != null) {
                    ColorSystemGestureManager.this.mCancelEvent = null;
                }
                ColorSystemGestureManager.this.mHasMoveEvent = false;
                ColorSystemGestureManager.this.mIsValidTouchEvent = false;
                ColorSystemGestureManager.this.mIsSendDownEvent = false;
                ColorSystemGestureManager.this.mGestureDownState = 1001;
            }
            if (!RealmeFeatureOption.isRealme() || SplitToggleHelper.getInstance().isSplittingScreen()) {
                return;
            }
            ColorSystemGestureManager.this.mSingleHandGesture.addPointerEvent(motionEventOffsetEvent, z);
        }

        public /* synthetic */ void lambda$onInputEvent$0$ColorSystemGestureManager$3() {
            ColorSystemGestureManager.this.notifyCancel2SideGesture();
        }

        public /* synthetic */ void lambda$onInputEvent$1$ColorSystemGestureManager$3() {
            ColorSystemGestureManager colorSystemGestureManager = ColorSystemGestureManager.this;
            colorSystemGestureManager.addPointerEvent(colorSystemGestureManager.mCancelEvent);
        }

        public /* synthetic */ void lambda$onInputEvent$2$ColorSystemGestureManager$3(MotionEvent motionEvent) {
            ColorSystemGestureManager.this.addPointerEvent(motionEvent);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public MotionEvent offsetEvent(MotionEvent motionEvent) {
        if (!OppoScreenDragUtil.isOffsetState()) {
            return motionEvent;
        }
        float scale = OppoScreenDragUtil.getScale();
        int offsetX = OppoScreenDragUtil.getOffsetX();
        int offsetY = OppoScreenDragUtil.getOffsetY();
        long downTime = motionEvent.getDownTime();
        long eventTime = motionEvent.getEventTime();
        int action = motionEvent.getAction();
        int pointerCount = motionEvent.getPointerCount();
        MotionEvent.PointerProperties[] pointerPropertiesArr = new MotionEvent.PointerProperties[pointerCount];
        MotionEvent.PointerCoords[] pointerCoordsArr = new MotionEvent.PointerCoords[pointerCount];
        int metaState = motionEvent.getMetaState();
        int buttonState = motionEvent.getButtonState();
        float xPrecision = motionEvent.getXPrecision();
        float yPrecision = motionEvent.getYPrecision();
        int deviceId = motionEvent.getDeviceId();
        int edgeFlags = motionEvent.getEdgeFlags();
        int source = motionEvent.getSource();
        int flags = motionEvent.getFlags();
        int i = 0;
        while (i < pointerCount) {
            pointerPropertiesArr[i] = new MotionEvent.PointerProperties();
            pointerCoordsArr[i] = new MotionEvent.PointerCoords();
            motionEvent.getPointerProperties(i, pointerPropertiesArr[i]);
            motionEvent.getPointerCoords(i, pointerCoordsArr[i]);
            pointerCoordsArr[i].x = (motionEvent.getX(i) - offsetX) / scale;
            pointerCoordsArr[i].y = (motionEvent.getY(i) - offsetY) / scale;
            i++;
            xPrecision = xPrecision;
            buttonState = buttonState;
        }
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "offsetEvent scale:" + scale + " offsetX:" + offsetX + " offsetY:" + offsetY);
        motionEvent.recycle();
        return MotionEvent.obtain(downTime, eventTime, action, pointerCount, pointerPropertiesArr, pointerCoordsArr, metaState, buttonState, xPrecision, yPrecision, deviceId, edgeFlags, source, flags);
    }

    public ColorSystemGestureManager(Context context, StatusBar statusBar, KeyguardManager keyguardManager, Handler handler) {
        super(context);
        this.mExService = null;
        this.mGestureDownState = 1001;
        this.mIsSendDownEvent = false;
        this.mHasMoveEvent = false;
        this.mCancelEvent = null;
        this.mIsValidTouchEvent = false;
        this.mGestureTransitionDownTime = 0L;
        this.mBottomGestureAreaHeight = 0;
        this.mSideGestureAreaWidth = 0;
        this.mScreenHeight = 0;
        this.mScreenWidth = 0;
        this.mHeight = 0;
        this.mWidth = 0;
        this.mRotation = 0;
        this.mSwipeDirection = 0;
        this.mGestureMode = 2000;
        this.mDownEvent = null;
        this.mUpEvent = null;
        this.mPointerEvent = new ArrayList<>();
        this.mIsPanelExpanded = false;
        this.mIsImeWindowTop = false;
        this.mHasRegistered = false;
        this.mShouldIgnoreInPinningGestureMode = false;
        this.mSystemGesturesCallbacks = new SystemGesturesPointerEventUtils.Callbacks() { // from class: com.coloros.systemui.gesture.ColorSystemGestureManager.1
            @Override // com.coloros.systemui.gesture.SystemGesturesPointerEventUtils.Callbacks
            public void onSwipeFromTop() {
                ColorSystemGestureManager.this.mSwipeDirection = 0;
                LogUtil.internal(LogUtil.TAG_COMMON, ColorSystemGestureManager.TAG, "mSystemGesturesCallbacks   onSwipeFromTop --- mSwipeDirection " + ColorSystemGestureManager.this.mSwipeDirection);
                ColorSystemGestureManager.this.injectAllEvent();
            }

            @Override // com.coloros.systemui.gesture.SystemGesturesPointerEventUtils.Callbacks
            public void onSwipeTimeOut() {
                ColorSystemGestureManager.this.mSwipeDirection = 0;
                LogUtil.internal(LogUtil.TAG_COMMON, ColorSystemGestureManager.TAG, "mSystemGesturesCallbacks   onSwipeTimeOut --- mSwipeDirection  " + ColorSystemGestureManager.this.mSwipeDirection);
                ColorSystemGestureManager.this.injectAllEvent();
            }

            @Override // com.coloros.systemui.gesture.SystemGesturesPointerEventUtils.Callbacks
            public void onSwipeFromBottom() {
                ColorSystemGestureManager.this.mSwipeDirection = 1;
                LogUtil.internal(LogUtil.TAG_COMMON, ColorSystemGestureManager.TAG, "mSystemGesturesCallbacks   onSwipeFromBottom --- mSwipeDirection " + ColorSystemGestureManager.this.mSwipeDirection + " mGestureMode " + ColorSystemGestureManager.this.mGestureMode);
                if (ColorSystemGestureManager.this.mGestureMode == ColorSystemGestureManager.GESTURE_FULL_SCREEN) {
                    ColorSystemGestureManager.this.mFullScreenGestureControl.handleNavGestures(ColorSystemGestureManager.this.mDownEvent, 1, ColorSystemGestureManager.this.mRotation);
                }
                ColorSystemGestureManager.this.clearLastEvent();
            }

            @Override // com.coloros.systemui.gesture.SystemGesturesPointerEventUtils.Callbacks
            public void onSwipeFromRight(MotionEvent motionEvent) {
                ColorSystemGestureManager.this.mSwipeDirection = 2;
                LogUtil.internal(LogUtil.TAG_COMMON, ColorSystemGestureManager.TAG, "mSystemGesturesCallbacks   onSwipeFromRight --- mSwipeDirection " + ColorSystemGestureManager.this.mSwipeDirection + " mGestureMode " + ColorSystemGestureManager.this.mGestureMode);
                if (ColorSystemGestureManager.this.mGestureMode == ColorSystemGestureManager.GESTURE_FULL_SCREEN) {
                    ColorSystemGestureManager.this.mFullScreenGestureControl.handleNavGestures(ColorSystemGestureManager.this.mDownEvent, 2, ColorSystemGestureManager.this.mRotation);
                } else if (ColorSystemGestureManager.this.mGestureMode == ColorSystemGestureManager.GESTURE_SIDE) {
                    ColorSystemGestureManager.this.mColorSideGestureManager.onSwipeSuccess(1);
                    ColorSystemGestureManager.this.mColorSideGestureManager.addPointerEvent(motionEvent);
                }
                ColorSystemGestureManager.this.clearLastEvent();
            }

            @Override // com.coloros.systemui.gesture.SystemGesturesPointerEventUtils.Callbacks
            public void onSwipeFromLeft(MotionEvent motionEvent) {
                ColorSystemGestureManager.this.mSwipeDirection = 3;
                LogUtil.internal(LogUtil.TAG_COMMON, ColorSystemGestureManager.TAG, "mSystemGesturesCallbacks   onSwipeFromLeft --- mSwipeDirection " + ColorSystemGestureManager.this.mSwipeDirection + " mGestureMode " + ColorSystemGestureManager.this.mGestureMode);
                if (ColorSystemGestureManager.this.mGestureMode == ColorSystemGestureManager.GESTURE_FULL_SCREEN) {
                    ColorSystemGestureManager.this.mFullScreenGestureControl.handleNavGestures(ColorSystemGestureManager.this.mDownEvent, 3, ColorSystemGestureManager.this.mRotation);
                } else if (ColorSystemGestureManager.this.mGestureMode == ColorSystemGestureManager.GESTURE_SIDE) {
                    ColorSystemGestureManager.this.mColorSideGestureManager.onSwipeSuccess(0);
                    ColorSystemGestureManager.this.mColorSideGestureManager.addPointerEvent(motionEvent);
                }
                ColorSystemGestureManager.this.clearLastEvent();
            }

            @Override // com.coloros.systemui.gesture.SystemGesturesPointerEventUtils.Callbacks
            public void onSwipeFail() {
                if (ColorSystemGestureManager.this.mGestureMode == ColorSystemGestureManager.GESTURE_SIDE) {
                    ColorSystemGestureManager.this.mColorSideGestureManager.onSwipeFailed();
                }
                ColorSystemGestureManager.this.mSwipeDirection = 0;
                LogUtil.internal(LogUtil.TAG_COMMON, ColorSystemGestureManager.TAG, "mSystemGesturesCallbacks   onSwipeFail --- mSwipeDirection " + ColorSystemGestureManager.this.mSwipeDirection + " mGestureMode " + ColorSystemGestureManager.this.mGestureMode);
                if (ColorSystemGestureManager.this.mGestureMode != ColorSystemGestureManager.GESTURE_FULL_SCREEN) {
                    ColorSystemGestureManager.this.injectAllEvent();
                } else if (ColorOSNavigationBarManager.getInstance().getSideGestureDetectToView()) {
                    ColorSystemGestureManager.this.injectAllEvent();
                }
            }

            @Override // com.coloros.systemui.gesture.SystemGesturesPointerEventUtils.Callbacks
            public void onSwipePointerFail() {
                ColorSystemGestureManager.this.mSwipeDirection = 0;
                LogUtil.internal(LogUtil.TAG_COMMON, ColorSystemGestureManager.TAG, "mSystemGesturesCallbacks   onSwipePointerFail --- mSwipeDirection " + ColorSystemGestureManager.this.mSwipeDirection + " mGestureMode " + ColorSystemGestureManager.this.mGestureMode);
                ColorSystemGestureManager.this.injectAllEvent();
            }

            @Override // com.coloros.systemui.gesture.SystemGesturesPointerEventUtils.Callbacks
            public void onDown() {
                ColorSystemGestureManager.this.mSwipeDirection = 0;
                LogUtil.internal(LogUtil.TAG_COMMON, ColorSystemGestureManager.TAG, "mSystemGesturesCallbacks   onDown --- mSwipeDirection " + ColorSystemGestureManager.this.mSwipeDirection);
            }

            @Override // com.coloros.systemui.gesture.SystemGesturesPointerEventUtils.Callbacks
            public void onUpOrCancel() {
                LogUtil.internal(LogUtil.TAG_COMMON, ColorSystemGestureManager.TAG, "mSystemGesturesCallbacks   onUpOrCancel --- mSwipeDirection " + ColorSystemGestureManager.this.mSwipeDirection + " mGestureMode " + ColorSystemGestureManager.this.mGestureMode + " mDownEvent:" + ColorSystemGestureManager.this.mDownEvent);
                if (ColorSystemGestureManager.this.mGestureMode != ColorSystemGestureManager.GESTURE_FULL_SCREEN) {
                    ColorSystemGestureManager.this.injectAllEvent();
                } else if (ColorOSNavigationBarManager.getInstance().getSideGestureDetectToView()) {
                    ColorSystemGestureManager.this.injectAllEvent();
                } else {
                    ColorSystemGestureManager.this.mGestureMode = 2000;
                }
            }
        };
        this.mCancelTimeOutRunnable = new AnonymousClass2();
        this.mInputReceiver = new AnonymousClass3();
        this.mCurloadOppoExServiceWaitTime = 1000;
        this.MAX_LOAD_OPPO_EXSERVICE_WAIT_TIME = 600000;
        this.mRetryGetOppoExServiceCallback = new Runnable() { // from class: com.coloros.systemui.gesture.-$$Lambda$QprOrl5NI8nJfV5kupXpBAMX5BI
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.loadOppoExService();
            }
        };
        this.mContext = context;
        this.mKeyguardManager = keyguardManager;
        this.mHandler = handler;
        this.mContext = context;
        this.mStatusBar = statusBar;
        enable();
        loadOppoExService();
        this.mWindowManager = (WindowManager) this.mContext.getSystemService("window");
        this.mBottomGestureAreaHeight = this.mContext.getResources().getDimensionPixelSize(R.dimen.color_dimen_bottom_gesture_area_height);
        this.mSideGestureAreaWidth = this.mContext.getResources().getInteger(R.integer.color_config_side_gesture_area_width);
        this.mDisplayMetrics = new DisplayMetrics();
        this.mDisplay = this.mWindowManager.getDefaultDisplay();
        this.mDisplay.getRealMetrics(this.mDisplayMetrics);
        this.mScreenHeight = this.mDisplayMetrics.heightPixels;
        this.mScreenWidth = this.mDisplayMetrics.widthPixels;
        int i = this.mScreenWidth;
        this.mBottomGestureAreaHeight = (int) (i * GESTURE_BOTTOM_AREA_PROP);
        this.mSideGestureAreaWidth = (int) (i * GESTURE_SIDE_AREA_PROP);
        int rotation = this.mDisplay.getRotation();
        this.mSystemGestures = new SystemGesturesPointerEventUtils(this.mContext, this.mSystemGesturesCallbacks);
        HandlerThread handlerThread = new HandlerThread("GestureBg", 10);
        handlerThread.start();
        this.mBackgroundHandler = new Handler(handlerThread.getLooper());
        this.mFullScreenGestureControl = new FullScreenGestureControl(context, statusBar, this.mBackgroundHandler);
        this.mColorSideGestureManager = new ColorSideGestureManager(this.mContext, statusBar);
        this.mBarController = new TransientBarController();
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).addCallback(this.mColorSideGestureManager);
        this.mSystemGestures.setSwipeThreshold(this.mBottomGestureAreaHeight, this.mSideGestureAreaWidth);
        if (RealmeFeatureOption.isRealme()) {
            this.mSingleHandGesture = new SingleHandGesture(context);
            this.mSingleHandGesture.enableShowHintWindow(false);
            this.mSingleHandGesture.setScreenSize(this.mWidth, this.mHeight, rotation);
        }
        NavBarFeatureOption.isGestureFollowSupport();
        updateScreenSize(rotation);
        if (ColorOSNavigationBarManager.getInstance().isNavGestureMode()) {
            createInputReceiver();
        }
        ((OverviewProxyService) Dependency.get(OverviewProxyService.class)).addCallback((OverviewProxyService.OverviewProxyListener) ColorInputInjector.getInstance());
    }

    void loadOppoExService() {
        if (this.mExService != null) {
            return;
        }
        this.mExService = IOppoExService.Stub.asInterface(ServiceManager.getService("OPPOExService"));
        if (this.mExService == null) {
            retryGetOppoExService();
        } else {
            createInputReceiver();
            LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "load OppoExService success");
        }
    }

    void retryGetOppoExService() {
        if (this.mHandler == null) {
            LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "retryGetOppoExService mHandler is null");
            return;
        }
        int i = this.mCurloadOppoExServiceWaitTime;
        if (i < 600000) {
            this.mCurloadOppoExServiceWaitTime = i + 1000;
        } else {
            i = 600000;
        }
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "retryGetOppoExService mCurloadOppoExServiceWaitTime:" + i);
        this.mHandler.postDelayed(this.mRetryGetOppoExServiceCallback, (long) i);
    }

    private void createInputReceiver() {
        if (this.mHasRegistered) {
            return;
        }
        try {
            this.mExService.registerInputEvent(this.mInputReceiver);
            this.mHasRegistered = true;
        } catch (Exception e) {
            LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "Failing registerInputEvent" + e);
        }
    }

    private void destroyInputReceiver() {
        if (this.mHasRegistered) {
            try {
                this.mExService.unregisterInputEvent(this.mInputReceiver);
                this.mHasRegistered = false;
            } catch (Exception e) {
                LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "Failing unregisterInputEvent" + e);
            }
        }
    }

    public void addPointerEvent(MotionEvent motionEvent) {
        if (motionEvent == null) {
            return;
        }
        int i = this.mGestureMode;
        if (i == GESTURE_FULL_SCREEN) {
            this.mFullScreenGestureControl.addPointerEvent(motionEvent);
        } else if (i == GESTURE_SIDE) {
            this.mColorSideGestureManager.addPointerEvent(motionEvent);
        }
        LogUtil.internal(LogUtil.TAG_COMMON, TAG, "## addPointerEvent event : " + motionEvent);
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 0) {
            clearLastEvent();
            this.mDownEvent = MotionEvent.obtain(motionEvent);
        } else if (actionMasked == 1) {
            this.mUpEvent = MotionEvent.obtain(motionEvent);
        } else if (actionMasked == 5 || actionMasked == 6) {
            this.mPointerEvent.add(MotionEvent.obtain(motionEvent));
        }
        this.mSystemGestures.addPointerEvent(motionEvent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void injectAllEvent() {
        MotionEvent motionEvent;
        if (this.mSwipeDirection == 0 && (motionEvent = this.mDownEvent) != null) {
            float x = motionEvent.getX();
            if (x > this.mWidth || x < 0.0f) {
                LogUtil.internal(LogUtil.TAG_COMMON, TAG, "do not inject because downX is out of side downX:" + x + " mWidth:" + this.mWidth);
                return;
            }
            ColorInputInjector.getInstance().injectAllEvent(this.mDownEvent, this.mUpEvent, this.mPointerEvent);
        }
        this.mGestureMode = 2000;
    }

    private void updateScreenSize(int i) {
        if (i == 0 || i == 2) {
            this.mHeight = Math.max(this.mScreenWidth, this.mScreenHeight);
            this.mWidth = Math.min(this.mScreenWidth, this.mScreenHeight);
        } else {
            this.mHeight = Math.min(this.mScreenWidth, this.mScreenHeight);
            this.mWidth = Math.max(this.mScreenWidth, this.mScreenHeight);
        }
        if (RealmeFeatureOption.isRealme()) {
            this.mSingleHandGesture.setScreenSize(this.mWidth, this.mHeight, i);
        }
        this.mSystemGestures.setScreenSize(this.mWidth, this.mHeight);
        this.mFullScreenGestureControl.setScreenSize(this.mWidth, this.mHeight);
        ColorInputInjector.getInstance().setScreenSize(this.mWidth, this.mHeight);
    }

    @Override // com.android.systemui.shared.system.RotationWatcher
    public void onRotationChanged(int i) {
        updateScreenSize(i);
        this.mRotation = i;
        LogUtil.internal(LogUtil.TAG_COMMON, TAG, "onRotationChanged  mRotation " + this.mRotation);
    }

    /* JADX WARN: Code duplicated, block: B:60:0x00f9  */
    private int getVerifyState(MotionEvent motionEvent, boolean z) {
        boolean z2;
        int i = 1001;
        if (motionEvent.getDownTime() == motionEvent.getEventTime()) {
            int x = (int) motionEvent.getX();
            int y = (int) motionEvent.getY();
            int rotation = this.mDisplay.getRotation();
            updateScreenSize(rotation);
            try {
                z2 = WindowManagerGlobal.getWindowManagerService().getDockedStackSide() != -1;
            } catch (RemoteException e) {
                LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "getDockedStackSide error " + e);
            }
            boolean zIsScreenShotEditWindow = Util.isScreenShotEditWindow(this.mContext);
            if (ColorOSNavigationBarManager.getInstance().isNavGestureMode()) {
                boolean zIsEffectiveRangeBottomGesture = isEffectiveRangeBottomGesture(x, y, rotation);
                boolean zIsEffectiveSwipeUpPinningRangeGesture = isEffectiveSwipeUpPinningRangeGesture(x, y, rotation);
                boolean z3 = (zIsEffectiveRangeBottomGesture || zIsEffectiveSwipeUpPinningRangeGesture || !isEffectiveRangeSideGesture(x, y, rotation)) ? false : true;
                checkInValidRangeInPinningGesturesUp(rotation, zIsEffectiveRangeBottomGesture, x);
                if (this.mShouldIgnoreInPinningGestureMode) {
                    LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "VerifyState should ignore MotionEvent in Pinning Gesture Mode.");
                    return 1001;
                }
                if (zIsEffectiveRangeBottomGesture || zIsEffectiveSwipeUpPinningRangeGesture) {
                    if (NavBarFeatureOption.isGestureNavigationDisable()) {
                        i = 1000;
                    } else {
                        if (!this.mFullScreenGestureControl.checkFullScreenGesture(z, x, y, rotation, this.mIsPanelExpanded && !this.mIsImeWindowTop, zIsScreenShotEditWindow)) {
                            i = 1000;
                        } else if (z || !checkTransitionViewGesture(this.mFullScreenGestureControl.getSwipeActionState())) {
                            this.mGestureMode = GESTURE_FULL_SCREEN;
                            i = 1002;
                        }
                    }
                } else if (z3) {
                    if (this.mColorSideGestureManager.checkSideGesture(x, y, rotation)) {
                        this.mGestureMode = GESTURE_SIDE;
                        i = 1002;
                    } else if (ColorOSNavigationBarManager.getInstance().getSideGestureDetectToView()) {
                        i = 1000;
                    }
                }
            } else if (isEffectiveRangeNavBar(x, y, rotation) && !isTwoButtonNavBar()) {
                if (this.mBarController.isTransient()) {
                    this.mGestureMode = GESTURE_TRANSIENT_BAR;
                    i = 1002;
                } else if (!isScreenScaled(motionEvent.getDownTime())) {
                    i = 1000;
                }
            }
            LogUtil.internal(LogUtil.TAG_COMMON, TAG, "verifyValidTouchDown isLockScreen:" + z + " mIsPanelExpanded:" + this.mIsPanelExpanded + " mIsImeWindowTop:" + this.mIsImeWindowTop + " mStatusBar.isCustomizing(): isScreenShotEditWindow " + zIsScreenShotEditWindow + " downX:" + x + " downY:" + y + " isDocked " + z2 + " state:" + i + " mGestureMode:" + this.mGestureMode);
        }
        return i;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int verifyValidTouchDown(MotionEvent motionEvent, boolean z) {
        this.mShouldIgnoreInPinningGestureMode = false;
        int verifyState = getVerifyState(motionEvent, z);
        if (verifyState == 1000) {
            ColorInputInjector.getInstance().injectMotionEvent(motionEvent);
        }
        return verifyState;
    }

    private boolean isEffectiveRangeBottomGesture(int i, int i2, int i3) {
        LogUtil.internal(LogUtil.TAG_COMMON, TAG, "isEffectiveRangeBottom  x " + i + " y " + i2 + " rotation " + i3 + " mWidth " + this.mWidth + " mHeight " + this.mHeight + " mBottomGestureAreaHeight " + this.mBottomGestureAreaHeight);
        return NavStateObserver.getInstance().getNavState() != 3 && i2 >= this.mHeight - this.mBottomGestureAreaHeight && i >= 0 && i <= this.mWidth;
    }

    private boolean isEffectiveRangeSideGesture(int i, int i2, int i3) {
        LogUtil.internal(LogUtil.TAG_COMMON, TAG, "isEffectiveRangeSide  x " + i + " y " + i2 + " rotation " + i3 + " mWidth " + this.mWidth + " mHeight " + this.mHeight + " mSideGestureAreaHeight " + this.mSideGestureAreaWidth);
        int i4 = this.mWidth;
        int i5 = this.mSideGestureAreaWidth;
        return (i > i4 - i5 || i < i5) && i2 < this.mHeight - this.mBottomGestureAreaHeight;
    }

    /* JADX WARN: Code duplicated, block: B:16:0x0069  */
    /* JADX WARN: Code duplicated, block: B:23:? A[RETURN, SYNTHETIC] */
    private boolean isEffectiveRangeNavBar(int i, int i2, int i3) {
        LogUtil.internal(LogUtil.TAG_COMMON, TAG, "isEffectiveRangeNavBar  x " + i + " y " + i2 + " rotation " + i3 + " mWidth " + this.mWidth + " mHeight " + this.mHeight + " mSideGestureAreaHeight " + this.mSideGestureAreaWidth + " mBottomGestureAreaHeight " + this.mBottomGestureAreaHeight);
        if (i3 == 0) {
            if (i2 >= this.mHeight - this.mBottomGestureAreaHeight) {
                return true;
            }
        } else if (i3 != 1) {
            if (i3 == 2) {
                if (i2 >= this.mHeight - this.mBottomGestureAreaHeight) {
                    return true;
                }
            } else if (i3 == 3 && i <= this.mBottomGestureAreaHeight) {
                return true;
            }
        } else if (i >= this.mWidth - this.mBottomGestureAreaHeight) {
            return true;
        }
        return false;
    }

    private void notifySwipeFiel() {
        this.mSystemGestures.notifySwipeFail();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyCancel2SideGesture() {
        this.mColorSideGestureManager.onSwipeFailed();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clearLastEvent() {
        clearLastDownEvent();
        clearLastUpEvent();
        while (!this.mPointerEvent.isEmpty()) {
            this.mPointerEvent.remove(0).recycle();
        }
    }

    private void clearLastDownEvent() {
        MotionEvent motionEvent = this.mDownEvent;
        if (motionEvent != null) {
            motionEvent.recycle();
            this.mDownEvent = null;
        }
    }

    private void clearLastUpEvent() {
        MotionEvent motionEvent = this.mUpEvent;
        if (motionEvent != null) {
            motionEvent.recycle();
            this.mUpEvent = null;
        }
    }

    private boolean isTwoButtonNavBar() {
        int virtualKeyCombinationType = VirtualKeyCombinationTypeObserver.getInstance().getVirtualKeyCombinationType();
        return virtualKeyCombinationType == 2 || virtualKeyCombinationType == 3;
    }

    public boolean checkTransitionViewGesture(int i) {
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "checkTransitionViewGesture swipeArea:" + i + " getGestureKeysMode:" + ColorOSNavigationBarManager.getInstance().getGestureKeysMode() + " mStatusBar.getNavState() " + ColorOSNavigationBarManager.getInstance().getNavState());
        return NavBarFeatureOption.isGestureFollowSupport() && (ColorOSNavigationBarManager.getInstance().getGestureKeysMode() == 1 || ColorOSNavigationBarManager.getInstance().getGestureKeysMode() == 2 || ColorOSNavigationBarManager.getInstance().getNavState() == 3) && i == 4002;
    }

    public void onNavigationBarStateChanged() {
        this.mColorSideGestureManager.onNavigationBarStateChanged();
    }

    public int getHomeMenuKeyIgnoreState() {
        return WindowManagerNative.LayoutParamsNative.UNSET_ANY_KEY;
    }

    public void onDestroy() {
        SingleHandGesture singleHandGesture;
        if (!RealmeFeatureOption.isRealme() || (singleHandGesture = this.mSingleHandGesture) == null) {
            return;
        }
        singleHandGesture.onDestroy();
    }

    private boolean isScreenScaled(long j) {
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (sMotionDownTime != j || jCurrentTimeMillis - sReceiveDownTime >= PROCESS_TIME_OUT) {
            return false;
        }
        LogUtil.internal(LogUtil.TAG_NAVBAR, TAG, "now:" + jCurrentTimeMillis + " sReceiveDownTime:" + sReceiveDownTime + " sMotionDownTime:" + sMotionDownTime + " time:" + j);
        return true;
    }

    public static void setDownTime(long j) {
        sMotionDownTime = j;
        sReceiveDownTime = System.currentTimeMillis();
    }

    public void onConfigurationChanged() {
        this.mScreenWidth = getScreenWidth();
        this.mScreenHeight = getScreenHeight();
        int i = this.mScreenWidth;
        this.mBottomGestureAreaHeight = (int) (i * GESTURE_BOTTOM_AREA_PROP);
        this.mSideGestureAreaWidth = (int) (i * GESTURE_SIDE_AREA_PROP);
        this.mSystemGestures.setSwipeThreshold(this.mBottomGestureAreaHeight, this.mSideGestureAreaWidth);
    }

    private int getScreenWidth() {
        DisplayMetrics displayMetrics = new DisplayMetrics();
        WindowManager windowManager = (WindowManager) this.mContext.getSystemService("window");
        windowManager.getDefaultDisplay().getRealMetrics(displayMetrics);
        int i = displayMetrics.widthPixels;
        int i2 = displayMetrics.heightPixels;
        int rotation = windowManager.getDefaultDisplay().getRotation();
        if (rotation == 0) {
            return i;
        }
        if (rotation != 1) {
            return (rotation == 2 || rotation != 3) ? i : i2;
        }
        return i2;
    }

    private int getScreenHeight() {
        DisplayMetrics displayMetrics = new DisplayMetrics();
        WindowManager windowManager = (WindowManager) this.mContext.getSystemService("window");
        windowManager.getDefaultDisplay().getRealMetrics(displayMetrics);
        int i = displayMetrics.widthPixels;
        int i2 = displayMetrics.heightPixels;
        int rotation = windowManager.getDefaultDisplay().getRotation();
        if (rotation == 0) {
            return i2;
        }
        if (rotation != 1) {
            return (rotation == 2 || rotation != 3) ? i2 : i;
        }
        return i;
    }

    public void onBreenoPannelChange(boolean z) {
        SingleHandGesture singleHandGesture;
        if (!RealmeFeatureOption.isRealme() || (singleHandGesture = this.mSingleHandGesture) == null) {
            return;
        }
        singleHandGesture.setBreenoStatus(z);
    }

    public void checkInValidRangeInPinningGesturesUp(int i, boolean z, int i2) {
        if (NavStateObserver.getInstance().getNavState() == 3 || !SwipeUpGestureFollowRotationObserver.getInstance().isGestureUpRangePinningMode()) {
            return;
        }
        if (i == 1) {
            if (z || i2 <= this.mBottomGestureAreaHeight) {
                this.mShouldIgnoreInPinningGestureMode = true;
                return;
            }
            return;
        }
        if (i == 3) {
            if (z || i2 > this.mWidth - this.mBottomGestureAreaHeight) {
                this.mShouldIgnoreInPinningGestureMode = true;
            }
        }
    }

    private boolean isEffectiveSwipeUpPinningRangeGesture(int i, int i2, int i3) {
        LogUtil.internal(LogUtil.TAG_COMMON, TAG, "isEffectiveSwipeUpPinningRangeGesture  x " + i + " y " + i2 + " rotation " + i3);
        if (NavStateObserver.getInstance().getNavState() != 3 && SwipeUpGestureFollowRotationObserver.getInstance().isGestureUpRangePinningMode() && (i3 == 1 || i3 == 3)) {
            int i4 = this.mWidth;
            int i5 = this.mBottomGestureAreaHeight;
            if ((i > i4 - i5 || i <= i5) && i2 >= 0 && i2 <= this.mHeight) {
                return true;
            }
        }
        return false;
    }
}
