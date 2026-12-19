package com.android.systemui.statusbar.phone;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.ActivityManager;
import android.app.Fragment;
import android.content.Context;
import android.content.pm.ResolveInfo;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.PointF;
import android.graphics.Rect;
import android.graphics.Region;
import android.os.PowerManager;
import android.util.AttributeSet;
import android.util.MathUtils;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.accessibility.AccessibilityManager;
import android.widget.Button;
import android.widget.FrameLayout;
import com.android.internal.annotations.VisibleForTesting;
import com.android.internal.logging.MetricsLogger;
import com.android.keyguard.KeyguardClockSwitch;
import com.android.keyguard.KeyguardStatusView;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.keyguard.KeyguardUpdateMonitorCallback;
import com.android.systemui.DejankUtils;
import com.android.systemui.Dependency;
import com.android.systemui.Interpolators;
import com.android.systemui.R;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.classifier.FalsingManagerFactory;
import com.android.systemui.fragments.FragmentHostManager;
import com.android.systemui.plugins.FalsingManager;
import com.android.systemui.plugins.qs.QS;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.qs.QSFragment;
import com.android.systemui.statusbar.BackDropView;
import com.android.systemui.statusbar.CommandQueue;
import com.android.systemui.statusbar.FlingAnimationUtils;
import com.android.systemui.statusbar.GestureRecorder;
import com.android.systemui.statusbar.KeyguardAffordanceView;
import com.android.systemui.statusbar.KeyguardIndicationController;
import com.android.systemui.statusbar.NotificationLockscreenUserManager;
import com.android.systemui.statusbar.NotificationShelf;
import com.android.systemui.statusbar.PulseExpansionHandler;
import com.android.systemui.statusbar.RemoteInputController;
import com.android.systemui.statusbar.notification.ActivityLaunchAnimator;
import com.android.systemui.statusbar.notification.AnimatableProperty;
import com.android.systemui.statusbar.notification.DynamicPrivacyController;
import com.android.systemui.statusbar.notification.NotificationEntryManager;
import com.android.systemui.statusbar.notification.NotificationWakeUpCoordinator;
import com.android.systemui.statusbar.notification.PropertyAnimator;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.android.systemui.statusbar.notification.row.ActivatableNotificationView;
import com.android.systemui.statusbar.notification.row.ExpandableNotificationRow;
import com.android.systemui.statusbar.notification.row.ExpandableView;
import com.android.systemui.statusbar.notification.stack.AnimationProperties;
import com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout;
import com.android.systemui.statusbar.policy.ConfigurationController;
import com.android.systemui.statusbar.policy.KeyguardUserSwitcher;
import com.android.systemui.statusbar.policy.OnHeadsUpChangedListener;
import com.android.systemui.statusbar.policy.ZenModeController;
import com.android.systemui.util.InjectionInflationController;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.ResourceUtil;
import com.coloros.customize.systemui.statusbar.common.observer.StatusBarExpandableObserver;
import com.coloros.systemui.common.observer.ChildrenModeObserver;
import com.coloros.systemui.keyguard.helper.DoubleClickSleep;
import com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintControl;
import com.coloros.systemui.keyguard.pluginer.KeyguardEngineContainer;
import com.coloros.systemui.keyguard.security.KeyguardFlingDetector;
import com.coloros.systemui.keyguard.slider.KeyguardSliderLayout;
import com.coloros.systemui.keyguard.statistic.KeyguardStatistic;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.extend.NotificationPanelViewExt;
import com.coloros.systemui.notification.helper.FullScreenBannerHelper;
import com.coloros.systemui.notification.helper.PanelPullHelper;
import com.coloros.systemui.smartlock.SmartlockMediator;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.inject.Inject;
import javax.inject.Named;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationPanelView extends PanelView implements ExpandableView.OnHeightChangedListener, View.OnClickListener, NotificationStackScrollLayout.OnOverscrollTopChangedListener, KeyguardAffordanceHelper.Callback, NotificationStackScrollLayout.OnEmptySpaceClickListener, OnHeadsUpChangedListener, QS.HeightListener, ZenModeController.Callback, ConfigurationController.ConfigurationListener, StatusBarStateController.StateListener, PulseExpansionHandler.ExpansionCallback, DynamicPrivacyController.Listener {
    private static final int CAP_HEIGHT = 1456;
    static final String COUNTER_PANEL_OPEN = "panel_open";
    private static final String COUNTER_PANEL_OPEN_PEEK = "panel_open_peek";
    static final String COUNTER_PANEL_OPEN_QS = "panel_open_qs";
    private static final boolean DEBUG = false;
    public static final int FLING_COLLAPSE = 1;
    public static final int FLING_EXPAND = 0;
    public static final int FLING_HIDE = 2;
    private static final int FONT_HEIGHT = 2163;
    private static final int SLOP_MULTIPLE_FOR_FP = 5;
    private final AnimatableProperty PANEL_ALPHA;
    private final AnimationProperties PANEL_ALPHA_IN_PROPERTIES;
    private final AnimationProperties PANEL_ALPHA_OUT_PROPERTIES;
    private final AccessibilityManager mAccessibilityManager;
    private boolean mAffordanceHasPreview;

    @VisibleForTesting
    protected KeyguardAffordanceHelper mAffordanceHelper;
    private Consumer<Boolean> mAffordanceLaunchListener;
    private int mAmbientIndicationBottomPadding;
    private final Runnable mAnimateKeyguardBottomAreaInvisibleEndRunnable;
    private final Runnable mAnimateKeyguardStatusBarInvisibleEndRunnable;
    private final Runnable mAnimateKeyguardStatusViewGoneEndRunnable;
    private final Runnable mAnimateKeyguardStatusViewInvisibleEndRunnable;
    private final Runnable mAnimateKeyguardStatusViewVisibleEndRunnable;
    private boolean mAnimateNextPositionUpdate;
    private AnimatorListenerAdapter mAnimatorListenerAdapter;
    private BackDropView mBackDropView;
    protected int mBarState;

    @VisibleForTesting
    protected ViewGroup mBigClockContainer;
    private boolean mBlockTouches;
    private boolean mBlockingExpansionForCurrentTouch;
    private BottomAreaExpansionListener mBottomAreaExpansionListener;
    private float mBottomAreaShadeAlpha;
    private final ValueAnimator mBottomAreaShadeAlphaAnimator;
    private boolean mBottomCameraExpanded;
    private boolean mBouncerShowing;
    private final KeyguardClockPositionAlgorithm mClockPositionAlgorithm;
    private final KeyguardClockPositionAlgorithm.Result mClockPositionResult;
    private boolean mClosingWithAlphaFadeOut;
    private boolean mCollapsedOnDown;
    private final CommandQueue mCommandQueue;
    private boolean mConflictingQsExpansionGesture;
    private int mCurrentPanelAlpha;
    private int mDisplayId;
    private DoubleClickSleep mDoubleClickSleep;
    private boolean mDozing;
    private boolean mDozingOnDown;
    private float mEmptyDragAmount;
    private final NotificationEntryManager mEntryManager;
    private float mExpandOffset;
    private boolean mExpandingFromHeadsUp;
    private FalsingManager mFalsingManager;
    private FlingAnimationUtils mFlingAnimationUtils;
    private final FragmentHostManager.FragmentListener mFragmentListener;
    private FullScreenBannerHelper mFullScreenBannerHelper;
    private NotificationGroupManager mGroupManager;
    private boolean mHeadsUpAnimatingAway;
    private HeadsUpAppearanceController mHeadsUpAppearanceController;
    private Runnable mHeadsUpExistenceChangedRunnable;
    private HeadsUpTouchHelper mHeadsUpTouchHelper;
    private boolean mHideIconsDuringNotificationLaunch;
    private int mIndicationBottomPadding;
    private float mInitialHeightOnTouch;
    private float mInitialTouchX;
    private float mInitialTouchY;
    private final InjectionInflationController mInjectionInflationController;
    private boolean mIntercepting;
    private float mInterpolatedDarkAmount;
    private boolean mIsExpanding;
    private boolean mIsExpansionFromHeadsUp;
    private boolean mIsFullWidth;
    private boolean mIsLaunchTransitionFinished;
    private boolean mIsLaunchTransitionRunning;
    private KeyguardClockSwitch mKeyguardClockSwitch;
    private KeyguardEngineContainer mKeyguardEngineContainer;
    private KeyguardFlingDetector mKeyguardFlingDetector;
    private KeyguardIndicationController mKeyguardIndicationController;
    private boolean mKeyguardShowing;
    private KeyguardSliderLayout mKeyguardSliderLayout;

    @VisibleForTesting
    protected KeyguardStatusBarView mKeyguardStatusBar;
    private float mKeyguardStatusBarAnimateAlpha;

    @VisibleForTesting
    protected KeyguardStatusView mKeyguardStatusView;
    private boolean mKeyguardStatusViewAnimating;
    private KeyguardUserSwitcher mKeyguardUserSwitcher;
    private boolean mLastAnnouncementWasQuickSettings;
    private String mLastCameraLaunchSource;
    private int mLastOrientation;
    private float mLastOverscroll;
    private float mLastTouchX;
    private float mLastTouchY;
    private Runnable mLaunchAnimationEndRunnable;
    private boolean mLaunchingAffordance;
    private float mLinearDarkAmount;
    private boolean mListenForHeadsUp;
    private LockscreenGestureLogger mLockscreenGestureLogger;
    private final NotificationLockscreenUserManager mLockscreenUserManager;
    private int mMaxFadeoutHeight;
    private boolean mMoveEvent;
    private int mNavigationBarBottomHeight;
    private boolean mNoVisibleNotifications;
    private boolean mNoticesClick;
    protected NotificationsQuickSettingsContainer mNotificationContainerParent;
    private KeyguardIndicationTextView mNotificationIndication;
    private int mNotificationIndicationBottomMargin;
    private NotificationPanelViewExt mNotificationPanelViewExt;
    protected NotificationStackScrollLayout mNotificationStackScroller;
    private int mNotificationsHeaderCollideDistance;
    private int mOldLayoutDirection;
    private boolean mOnlyAffordanceInThisMotion;
    private int mPanelAlpha;
    private Runnable mPanelAlphaEndAction;
    private boolean mPanelExpanded;
    private int mPositionMinSideMargin;
    private final PowerManager mPowerManager;
    private final PulseExpansionHandler mPulseExpansionHandler;
    private boolean mPulsing;
    private QS mQs;
    private boolean mQsAnimatorExpand;
    private boolean mQsExpandImmediate;
    private boolean mQsExpanded;
    private boolean mQsExpandedWhenExpandingStarted;
    private ValueAnimator mQsExpansionAnimator;
    protected boolean mQsExpansionEnabled;
    private boolean mQsExpansionFromOverscroll;
    protected float mQsExpansionHeight;
    private int mQsFalsingThreshold;

    @VisibleForTesting
    protected FrameLayout mQsFrame;
    private boolean mQsFullyExpanded;
    protected int mQsMaxExpansionHeight;
    protected int mQsMinExpansionHeight;
    private View mQsNavbarScrim;
    private int mQsNotificationTopPadding;
    private int mQsPeekHeight;
    private boolean mQsScrimEnabled;
    private ValueAnimator mQsSizeChangeAnimator;
    private boolean mQsTouchAboveFalsingThreshold;
    private boolean mQsTracking;
    private VelocityTracker mQsVelocityTracker;
    private boolean mShadeClickEvent;
    private final ShadeController mShadeController;
    private boolean mShowEmptyShadeView;
    private boolean mShowIconsWhenExpanded;
    private int mStackScrollerMeasuringPass;
    private boolean mStackScrollerOverscrolling;
    private final ValueAnimator.AnimatorUpdateListener mStatusBarAnimateAlphaListener;
    private int mStatusBarMinHeight;
    private int mThemeResId;
    private ArrayList<Consumer<ExpandableNotificationRow>> mTrackingHeadsUpListeners;
    private int mTrackingPointer;
    protected boolean mTrackingTouchScrimmed;
    private boolean mTwoFingerQsExpandPossible;
    private int mUnlockMoveDistance;
    private KeyguardUpdateMonitor mUpdateMonitor;
    private final KeyguardUpdateMonitorCallback mUpdateMonitorCallback;
    private boolean mUserSetupComplete;
    private ArrayList<Runnable> mVerticalTranslationListener;
    private final NotificationWakeUpCoordinator mWakeUpCoordinator;
    private static final Rect mDummyDirtyRect = new Rect(0, 0, 1, 1);
    private static final Rect mEmptyRect = new Rect();
    private static final AnimationProperties CLOCK_ANIMATION_PROPERTIES = new AnimationProperties().setDuration(360);

    public interface BottomAreaExpansionListener {
        void onCameraExpansionChanged(Context context, boolean z);
    }

    public interface PanelExpansionListener {
        void onPanelExpansionChanged(float f, boolean z);

        void onQsExpansionChanged(float f);
    }

    @Override // com.android.systemui.statusbar.notification.row.ExpandableView.OnHeightChangedListener
    public void onReset(ExpandableView expandableView) {
    }

    @Override // android.widget.FrameLayout, android.view.ViewGroup
    public boolean shouldDelayChildPressedState() {
        return true;
    }

    @Inject
    public NotificationPanelView(@Named(InjectionInflationController.VIEW_CONTEXT) Context context, AttributeSet attributeSet, InjectionInflationController injectionInflationController, NotificationWakeUpCoordinator notificationWakeUpCoordinator, PulseExpansionHandler pulseExpansionHandler, DynamicPrivacyController dynamicPrivacyController) {
        super(context, attributeSet);
        this.mQsExpansionEnabled = true;
        this.mClockPositionAlgorithm = new KeyguardClockPositionAlgorithm();
        this.mClockPositionResult = new KeyguardClockPositionAlgorithm.Result();
        this.mQsScrimEnabled = true;
        this.mKeyguardStatusBarAnimateAlpha = 1.0f;
        this.mLastOrientation = -1;
        this.mLastCameraLaunchSource = KeyguardBottomAreaView.CAMERA_LAUNCH_SOURCE_AFFORDANCE;
        this.mHeadsUpExistenceChangedRunnable = new Runnable() { // from class: com.android.systemui.statusbar.phone.NotificationPanelView.1
            @Override // java.lang.Runnable
            public void run() {
                NotificationPanelView.this.setHeadsUpAnimatingAway(false);
                NotificationPanelView.this.notifyBarPanelExpansionChanged();
            }
        };
        this.mLockscreenGestureLogger = new LockscreenGestureLogger();
        this.mNoVisibleNotifications = true;
        this.mHideIconsDuringNotificationLaunch = true;
        this.mTrackingHeadsUpListeners = new ArrayList<>();
        this.mVerticalTranslationListener = new ArrayList<>();
        this.mAnimatorListenerAdapter = new AnimatorListenerAdapter() { // from class: com.android.systemui.statusbar.phone.NotificationPanelView.2
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                if (NotificationPanelView.this.mPanelAlphaEndAction != null) {
                    NotificationPanelView.this.mPanelAlphaEndAction.run();
                }
            }
        };
        this.PANEL_ALPHA = AnimatableProperty.from("panelAlpha", new BiConsumer() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$aKsp0zdf_wKFZXD1TonJ2cFEsN4
            @Override // java.util.function.BiConsumer
            public final void accept(Object obj, Object obj2) {
                ((NotificationPanelView) obj).setPanelAlphaInternal(((Float) obj2).floatValue());
            }
        }, new Function() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$SmdYpsZqQm1fpR9OgK3SiEL3pJQ
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return Float.valueOf(((NotificationPanelView) obj).getCurrentPanelAlpha());
            }
        }, R.id.panel_alpha_animator_tag, R.id.panel_alpha_animator_start_tag, R.id.panel_alpha_animator_end_tag);
        this.PANEL_ALPHA_OUT_PROPERTIES = new AnimationProperties().setDuration(150L).setCustomInterpolator(this.PANEL_ALPHA.getProperty(), Interpolators.ALPHA_OUT);
        this.PANEL_ALPHA_IN_PROPERTIES = new AnimationProperties().setDuration(200L).setAnimationFinishListener(this.mAnimatorListenerAdapter).setCustomInterpolator(this.PANEL_ALPHA.getProperty(), Interpolators.ALPHA_IN);
        this.mEntryManager = (NotificationEntryManager) Dependency.get(NotificationEntryManager.class);
        this.mLockscreenUserManager = (NotificationLockscreenUserManager) Dependency.get(NotificationLockscreenUserManager.class);
        this.mShadeController = (ShadeController) Dependency.get(ShadeController.class);
        this.mUpdateMonitorCallback = new KeyguardUpdateMonitorCallback() { // from class: com.android.systemui.statusbar.phone.NotificationPanelView.3
            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onResolutionChanged() {
                NotificationPanelView.this.reInflateViews();
            }
        };
        this.mAnimateKeyguardStatusViewInvisibleEndRunnable = new Runnable() { // from class: com.android.systemui.statusbar.phone.NotificationPanelView.7
            @Override // java.lang.Runnable
            public void run() {
                NotificationPanelView.this.mKeyguardStatusViewAnimating = false;
                NotificationPanelView.this.mKeyguardStatusView.setVisibility(4);
            }
        };
        this.mAnimateKeyguardStatusViewGoneEndRunnable = new Runnable() { // from class: com.android.systemui.statusbar.phone.NotificationPanelView.8
            @Override // java.lang.Runnable
            public void run() {
                NotificationPanelView.this.mKeyguardStatusViewAnimating = false;
                NotificationPanelView.this.mKeyguardStatusView.setVisibility(8);
            }
        };
        this.mAnimateKeyguardStatusViewVisibleEndRunnable = new Runnable() { // from class: com.android.systemui.statusbar.phone.NotificationPanelView.9
            @Override // java.lang.Runnable
            public void run() {
                NotificationPanelView.this.mKeyguardStatusViewAnimating = false;
            }
        };
        this.mAnimateKeyguardStatusBarInvisibleEndRunnable = new Runnable() { // from class: com.android.systemui.statusbar.phone.NotificationPanelView.10
            @Override // java.lang.Runnable
            public void run() {
                NotificationPanelView.this.mKeyguardStatusBar.setVisibility(4);
                NotificationPanelView.this.mKeyguardStatusBar.setAlpha(1.0f);
                NotificationPanelView.this.mKeyguardStatusBarAnimateAlpha = 1.0f;
            }
        };
        this.mStatusBarAnimateAlphaListener = new ValueAnimator.AnimatorUpdateListener() { // from class: com.android.systemui.statusbar.phone.NotificationPanelView.12
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                NotificationPanelView.this.mKeyguardStatusBarAnimateAlpha = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                NotificationPanelView.this.updateHeaderKeyguardAlpha();
            }
        };
        this.mAnimateKeyguardBottomAreaInvisibleEndRunnable = new Runnable() { // from class: com.android.systemui.statusbar.phone.NotificationPanelView.13
            @Override // java.lang.Runnable
            public void run() {
                NotificationPanelView.this.mKeyguardBottomArea.setVisibility(8);
            }
        };
        this.mFragmentListener = new AnonymousClass20();
        setWillNotDraw(true);
        this.mUpdateMonitor = KeyguardUpdateMonitor.getInstance(context);
        this.mInjectionInflationController = injectionInflationController;
        this.mFalsingManager = FalsingManagerFactory.getInstance(context);
        this.mPowerManager = (PowerManager) context.getSystemService(PowerManager.class);
        this.mWakeUpCoordinator = notificationWakeUpCoordinator;
        this.mAccessibilityManager = (AccessibilityManager) context.getSystemService(AccessibilityManager.class);
        setAccessibilityPaneTitle(determineAccessibilityPaneTitle());
        this.mCommandQueue = (CommandQueue) SysUiServiceProvider.getComponent(context, CommandQueue.class);
        this.mDisplayId = context.getDisplayId();
        this.mPulseExpansionHandler = pulseExpansionHandler;
        this.mThemeResId = context.getThemeResId();
        dynamicPrivacyController.addListener(this);
        this.mBottomAreaShadeAlphaAnimator = ValueAnimator.ofFloat(1.0f, 0.0f);
        this.mBottomAreaShadeAlphaAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NotificationPanelView$jonUcNGqzDKLCvfzl0higO0wHdI
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$new$0$NotificationPanelView(valueAnimator);
            }
        });
        this.mBottomAreaShadeAlphaAnimator.setDuration(160L);
        this.mBottomAreaShadeAlphaAnimator.setInterpolator(Interpolators.ALPHA_OUT);
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mKeyguardFlingDetector = new KeyguardFlingDetector(context);
        }
        this.mDoubleClickSleep = new DoubleClickSleep(this.mContext, this.mPowerManager);
        this.mDoubleClickSleep.adjustDoubleClickEnabled();
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mNotificationIndicationBottomMargin = getResources().getDimensionPixelSize(R.dimen.notification_indication_text_margin_bottom);
        }
    }

    public /* synthetic */ void lambda$new$0$NotificationPanelView(ValueAnimator valueAnimator) {
        this.mBottomAreaShadeAlpha = ((Float) valueAnimator.getAnimatedValue()).floatValue();
        updateKeyguardBottomAreaAlpha();
    }

    public boolean hasCustomClock() {
        return this.mKeyguardStatusView.hasCustomClock();
    }

    private void setStatusBar(StatusBar statusBar) {
        this.mStatusBar = statusBar;
        this.mKeyguardBottomArea.setStatusBar(this.mStatusBar);
        initKeyguardViews();
    }

    @Override // com.android.systemui.statusbar.phone.PanelView, android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mKeyguardStatusBar = (KeyguardStatusBarView) findViewById(R.id.keyguard_header);
        this.mKeyguardStatusView = (KeyguardStatusView) findViewById(R.id.keyguard_status_view);
        this.mKeyguardClockSwitch = (KeyguardClockSwitch) findViewById(R.id.keyguard_clock_container);
        this.mBigClockContainer = (ViewGroup) findViewById(R.id.big_clock_container);
        this.mKeyguardClockSwitch.setBigClockContainer(this.mBigClockContainer);
        this.mNotificationContainerParent = (NotificationsQuickSettingsContainer) findViewById(R.id.notification_container_parent);
        this.mNotificationStackScroller = (NotificationStackScrollLayout) findViewById(R.id.notification_stack_scroller);
        this.mNotificationStackScroller.setOnHeightChangedListener(this);
        this.mNotificationStackScroller.setOverscrollTopChangedListener(this);
        this.mNotificationStackScroller.setOnEmptySpaceClickListener(this);
        final NotificationStackScrollLayout notificationStackScrollLayout = this.mNotificationStackScroller;
        notificationStackScrollLayout.getClass();
        addTrackingHeadsUpListener(new Consumer() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$hB_2bxao9PtuBwZm92el8Nt3UKY
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                notificationStackScrollLayout.setTrackingHeadsUp((ExpandableNotificationRow) obj);
            }
        });
        this.mKeyguardBottomArea = (KeyguardBottomAreaView) findViewById(R.id.keyguard_bottom_area);
        this.mQsNavbarScrim = findViewById(R.id.qs_navbar_scrim);
        this.mLastOrientation = getResources().getConfiguration().orientation;
        if (getNotificationPanelViewExt() != null) {
            getNotificationPanelViewExt().setNotificationCloseButton((Button) findViewById(R.id.notification_close_btn));
        }
        initBottomArea();
        this.mWakeUpCoordinator.setStackScroller(this.mNotificationStackScroller);
        this.mQsFrame = (FrameLayout) findViewById(R.id.qs_frame);
        this.mPulseExpansionHandler.setUp(this.mNotificationStackScroller, this, this.mShadeController);
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mNotificationIndication = (KeyguardIndicationTextView) findViewById(R.id.notification_indication_text);
            this.mNotificationIndication.setVisibilityEnabled(true);
        }
        setPanelAlpha(255, false);
    }

    @Override // com.android.systemui.statusbar.phone.PanelView, android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.mUpdateMonitor.lambda$registerCallback$4$KeyguardUpdateMonitor(this.mUpdateMonitorCallback);
        FragmentHostManager.get(this).addTagListener(QS.TAG, this.mFragmentListener);
        ((StatusBarStateController) Dependency.get(StatusBarStateController.class)).addCallback(this);
        ((ZenModeController) Dependency.get(ZenModeController.class)).addCallback(this);
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).addCallback(this);
        onThemeChanged();
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.mUpdateMonitor.lambda$removeCallback$3$KeyguardUpdateMonitor(this.mUpdateMonitorCallback);
        FragmentHostManager.get(this).removeTagListener(QS.TAG, this.mFragmentListener);
        ((StatusBarStateController) Dependency.get(StatusBarStateController.class)).removeCallback(this);
        ((ZenModeController) Dependency.get(ZenModeController.class)).removeCallback(this);
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).removeCallback(this);
        this.mDoubleClickSleep.destroy();
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    public void loadDimens() {
        super.loadDimens();
        this.mFlingAnimationUtils = new FlingAnimationUtils(getContext(), 0.4f);
        this.mStatusBarMinHeight = getResources().getDimensionPixelSize(ResourceUtil.android_dimen_status_bar_height);
        this.mQsPeekHeight = getResources().getDimensionPixelSize(R.dimen.qs_peek_height);
        this.mNotificationsHeaderCollideDistance = getResources().getDimensionPixelSize(R.dimen.header_notifications_collide_distance);
        this.mUnlockMoveDistance = getResources().getDimensionPixelOffset(R.dimen.unlock_move_distance);
        this.mClockPositionAlgorithm.loadDimens(getResources());
        this.mQsFalsingThreshold = getResources().getDimensionPixelSize(R.dimen.qs_falsing_threshold);
        this.mPositionMinSideMargin = getResources().getDimensionPixelSize(R.dimen.notification_panel_min_side_margin);
        this.mMaxFadeoutHeight = getResources().getDimensionPixelSize(R.dimen.max_notification_fadeout_height);
        this.mIndicationBottomPadding = getResources().getDimensionPixelSize(R.dimen.keyguard_indication_bottom_padding);
        this.mQsNotificationTopPadding = getResources().getDimensionPixelSize(R.dimen.qs_notification_padding);
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mQsNotificationTopPadding = getResources().getDimensionPixelSize(R.dimen.notification_divider_height);
        }
    }

    public void setLaunchAffordanceListener(Consumer<Boolean> consumer) {
        this.mAffordanceLaunchListener = consumer;
    }

    public void updateResources() {
        Resources resources = getResources();
        int dimensionPixelSize = resources.getDimensionPixelSize(R.dimen.qs_panel_width);
        int integer = getResources().getInteger(R.integer.notification_panel_layout_gravity);
        FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) this.mQsFrame.getLayoutParams();
        if (layoutParams.width != dimensionPixelSize || layoutParams.gravity != integer) {
            layoutParams.width = dimensionPixelSize;
            layoutParams.gravity = integer;
            this.mQsFrame.setLayoutParams(layoutParams);
        }
        int dimensionPixelSize2 = resources.getDimensionPixelSize(R.dimen.notification_panel_width);
        FrameLayout.LayoutParams layoutParams2 = (FrameLayout.LayoutParams) this.mNotificationStackScroller.getLayoutParams();
        if (layoutParams2.width == dimensionPixelSize2 && layoutParams2.gravity == integer) {
            return;
        }
        layoutParams2.width = dimensionPixelSize2;
        layoutParams2.gravity = integer;
        this.mNotificationStackScroller.setLayoutParams(layoutParams2);
    }

    @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
    public void onDensityOrFontScaleChanged() {
        updateShowEmptyShadeView();
    }

    @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
    public void onThemeChanged() {
        int themeResId = getContext().getThemeResId();
        if (this.mThemeResId == themeResId) {
            return;
        }
        this.mThemeResId = themeResId;
        reInflateViews();
    }

    @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
    public void onOverlayChanged() {
        reInflateViews();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reInflateViews() {
        updateShowEmptyShadeView();
        int iIndexOfChild = indexOfChild(this.mKeyguardStatusView);
        removeView(this.mKeyguardStatusView);
        this.mKeyguardStatusView = (KeyguardStatusView) this.mInjectionInflationController.injectable(LayoutInflater.from(this.mContext)).inflate(R.layout.keyguard_status_view, (ViewGroup) this, false);
        addView(this.mKeyguardStatusView, iIndexOfChild);
        this.mBigClockContainer.removeAllViews();
        this.mKeyguardClockSwitch = (KeyguardClockSwitch) findViewById(R.id.keyguard_clock_container);
        this.mKeyguardClockSwitch.setBigClockContainer(this.mBigClockContainer);
        int iIndexOfChild2 = indexOfChild(this.mKeyguardBottomArea);
        removeView(this.mKeyguardBottomArea);
        KeyguardBottomAreaView keyguardBottomAreaView = this.mKeyguardBottomArea;
        this.mKeyguardBottomArea = (KeyguardBottomAreaView) this.mInjectionInflationController.injectable(LayoutInflater.from(this.mContext)).inflate(R.layout.keyguard_bottom_area, (ViewGroup) this, false);
        this.mKeyguardBottomArea.initFrom(keyguardBottomAreaView);
        addView(this.mKeyguardBottomArea, iIndexOfChild2);
        initBottomArea();
        this.mKeyguardIndicationController.setIndicationArea(this.mKeyguardBottomArea);
        onDozeAmountChanged(this.mStatusBarStateController.getDozeAmount(), this.mStatusBarStateController.getInterpolatedDozeAmount());
        KeyguardStatusBarView keyguardStatusBarView = this.mKeyguardStatusBar;
        if (keyguardStatusBarView != null) {
            keyguardStatusBarView.onThemeChanged();
        }
        setKeyguardStatusViewVisibility(this.mBarState, false, false);
        setKeyguardBottomAreaVisibility(this.mBarState, false);
    }

    private void initBottomArea() {
        this.mAffordanceHelper = new KeyguardAffordanceHelper(this, getContext());
        this.mKeyguardBottomArea.setAffordanceHelper(this.mAffordanceHelper);
        this.mKeyguardBottomArea.setStatusBar(this.mStatusBar);
        this.mKeyguardBottomArea.setUserSetupComplete(this.mUserSetupComplete);
    }

    public void setKeyguardIndicationController(KeyguardIndicationController keyguardIndicationController) {
        this.mKeyguardIndicationController = keyguardIndicationController;
        this.mKeyguardIndicationController.setIndicationArea(this.mKeyguardBottomArea);
    }

    @Override // com.android.systemui.statusbar.phone.PanelView, android.widget.FrameLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        QS qs;
        super.onLayout(z, i, i2, i3, i4);
        setIsFullWidth(this.mNotificationStackScroller.getWidth() == getWidth());
        this.mKeyguardStatusView.setPivotX(getWidth() / 2);
        KeyguardStatusView keyguardStatusView = this.mKeyguardStatusView;
        keyguardStatusView.setPivotY(keyguardStatusView.getClockTextSize() * 0.34521484f);
        int i5 = this.mQsMaxExpansionHeight;
        QS qs2 = this.mQs;
        if (qs2 != null) {
            this.mQsMinExpansionHeight = this.mKeyguardShowing ? 0 : qs2.getQsMinExpansionHeight();
            this.mQsMaxExpansionHeight = this.mQs.getDesiredHeight();
            this.mNotificationStackScroller.setMaxTopPadding(this.mQsMaxExpansionHeight + this.mQsNotificationTopPadding);
        }
        positionClockAndNotifications();
        if (this.mQsExpanded && this.mQsFullyExpanded) {
            this.mQsExpansionHeight = this.mQsMaxExpansionHeight;
            requestScrollerTopPaddingUpdate(false);
            requestPanelHeightUpdate();
            int i6 = this.mQsMaxExpansionHeight;
            if (i6 != i5) {
                startQsSizeChangeAnimation(i5, i6);
            }
        } else if (!this.mQsExpanded) {
            setQsExpansion(this.mQsMinExpansionHeight + this.mLastOverscroll);
        }
        updateExpandedHeight(getExpandedHeight());
        updateHeader();
        if (this.mQsSizeChangeAnimator == null && (qs = this.mQs) != null) {
            qs.setHeightOverride(qs.getDesiredHeight());
        }
        updateMaxHeadsUpTranslation();
        updateGestureExclusionRect();
        updateNotificationCloseButtonPosition();
    }

    public void updateNotificationCloseButtonPosition() {
        if (!isOnKeyguard() || getNotificationPanelViewExt() == null || this.mNotificationStackScroller == null) {
            return;
        }
        getNotificationPanelViewExt().updateNotificationCloseButtonPosition(this.mNotificationStackScroller.getLastRowBottomPosition());
    }

    private void updateGestureExclusionRect() {
        Rect rectCalculateGestureExclusionRect = calculateGestureExclusionRect();
        setSystemGestureExclusionRects(rectCalculateGestureExclusionRect.isEmpty() ? Collections.EMPTY_LIST : Collections.singletonList(rectCalculateGestureExclusionRect));
    }

    private Rect calculateGestureExclusionRect() {
        Region regionCalculateTouchableRegion = this.mHeadsUpManager.calculateTouchableRegion();
        Rect bounds = (!isFullyCollapsed() || regionCalculateTouchableRegion == null) ? null : regionCalculateTouchableRegion.getBounds();
        return bounds != null ? bounds : mEmptyRect;
    }

    private void setIsFullWidth(boolean z) {
        this.mIsFullWidth = z;
        this.mNotificationStackScroller.setIsFullWidth(z);
    }

    private void startQsSizeChangeAnimation(int i, int i2) {
        ValueAnimator valueAnimator = this.mQsSizeChangeAnimator;
        if (valueAnimator != null) {
            i = ((Integer) valueAnimator.getAnimatedValue()).intValue();
            this.mQsSizeChangeAnimator.cancel();
        }
        this.mQsSizeChangeAnimator = ValueAnimator.ofInt(i, i2);
        this.mQsSizeChangeAnimator.setDuration(300L);
        this.mQsSizeChangeAnimator.setInterpolator(Interpolators.FAST_OUT_SLOW_IN);
        this.mQsSizeChangeAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.android.systemui.statusbar.phone.NotificationPanelView.4
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator2) {
                NotificationPanelView.this.requestScrollerTopPaddingUpdate(false);
                NotificationPanelView.this.requestPanelHeightUpdate();
                NotificationPanelView.this.mQs.setHeightOverride(((Integer) NotificationPanelView.this.mQsSizeChangeAnimator.getAnimatedValue()).intValue());
            }
        });
        this.mQsSizeChangeAnimator.addListener(new AnimatorListenerAdapter() { // from class: com.android.systemui.statusbar.phone.NotificationPanelView.5
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                NotificationPanelView.this.mQsSizeChangeAnimator = null;
            }
        });
        this.mQsSizeChangeAnimator.start();
    }

    private void positionClockAndNotifications() {
        int i;
        int height;
        int i2;
        boolean zIsAddOrRemoveAnimationPending = this.mNotificationStackScroller.isAddOrRemoveAnimationPending();
        boolean z = zIsAddOrRemoveAnimationPending || this.mAnimateNextPositionUpdate;
        if (this.mBarState != 1) {
            if (ColorOSFeatureOption.isColorOSStyle()) {
                QS qs = this.mQs;
                height = (qs != null ? qs.getQsMinExpansionHeight() : 0) + this.mQsPeekHeight;
                i2 = this.mQsNotificationTopPadding;
            } else {
                QS qs2 = this.mQs;
                height = (qs2 != null ? qs2.getHeader().getHeight() : 0) + this.mQsPeekHeight;
                i2 = this.mQsNotificationTopPadding;
            }
            i = height + i2;
        } else {
            int height2 = getHeight();
            int iMax = Math.max(this.mIndicationBottomPadding, this.mAmbientIndicationBottomPadding);
            this.mClockPositionAlgorithm.setup(this.mStatusBarMinHeight, height2 - iMax, this.mNotificationStackScroller.getIntrinsicContentHeight(), getExpandedFraction(), height2, this.mKeyguardStatusView.getHeight(), this.mKeyguardStatusView.getClockPreferredY(height2), hasCustomClock(), this.mNotificationStackScroller.getVisibleNotificationCount() != 0, this.mInterpolatedDarkAmount, this.mEmptyDragAmount);
            this.mClockPositionAlgorithm.run(this.mClockPositionResult);
            PropertyAnimator.setProperty(this.mKeyguardStatusView, AnimatableProperty.X, this.mClockPositionResult.clockX, CLOCK_ANIMATION_PROPERTIES, z);
            PropertyAnimator.setProperty(this.mKeyguardStatusView, AnimatableProperty.Y, this.mClockPositionResult.clockY, CLOCK_ANIMATION_PROPERTIES, false);
            updateNotificationTranslucency();
            updateClock();
            i = this.mClockPositionResult.stackScrollerPadding;
        }
        this.mNotificationStackScroller.setIntrinsicPadding(i);
        this.mNotificationStackScroller.setAntiBurnInOffsetX(this.mClockPositionResult.clockX);
        this.mKeyguardBottomArea.setAntiBurnInOffsetX(this.mClockPositionResult.clockX);
        this.mStackScrollerMeasuringPass++;
        requestScrollerTopPaddingUpdate(zIsAddOrRemoveAnimationPending);
        this.mStackScrollerMeasuringPass = 0;
        this.mAnimateNextPositionUpdate = false;
    }

    public int computeMaxKeyguardNotifications(int i) {
        float fMax;
        int logoutButtonHeight;
        int spaceForFpIcon;
        float minStackScrollerPadding = this.mClockPositionAlgorithm.getMinStackScrollerPadding();
        int iMax = Math.max(1, getResources().getDimensionPixelSize(R.dimen.notification_divider_height));
        NotificationShelf notificationShelf = this.mNotificationStackScroller.getNotificationShelf();
        float intrinsicHeight = notificationShelf.getVisibility() == 8 ? 0.0f : notificationShelf.getIntrinsicHeight() + iMax;
        float height = this.mNotificationStackScroller.getHeight();
        if (ColorOSFeatureOption.isColorOSStyle() && (spaceForFpIcon = OnScreenFingerprintControl.getInstanace(this.mContext).getSpaceForFpIcon()) > 0) {
            fMax = (Math.min(height, spaceForFpIcon) - minStackScrollerPadding) - intrinsicHeight;
            logoutButtonHeight = this.mKeyguardStatusView.getLogoutButtonHeight();
        } else {
            fMax = ((height - minStackScrollerPadding) - intrinsicHeight) - Math.max(this.mIndicationBottomPadding, this.mAmbientIndicationBottomPadding);
            logoutButtonHeight = this.mKeyguardStatusView.getLogoutButtonHeight();
        }
        int i2 = 0;
        float minHeight = fMax - logoutButtonHeight;
        for (int i3 = 0; i3 < this.mNotificationStackScroller.getChildCount(); i3++) {
            ExpandableView expandableView = (ExpandableView) this.mNotificationStackScroller.getChildAt(i3);
            if (expandableView instanceof ExpandableNotificationRow) {
                ExpandableNotificationRow expandableNotificationRow = (ExpandableNotificationRow) expandableView;
                NotificationGroupManager notificationGroupManager = this.mGroupManager;
                if (!(notificationGroupManager != null && notificationGroupManager.isSummaryOfSuppressedGroup(expandableNotificationRow.getStatusBarNotification())) && this.mLockscreenUserManager.shouldShowOnKeyguard(expandableNotificationRow.getEntry()) && !expandableNotificationRow.isRemoved()) {
                    minHeight -= expandableView.getMinHeight(true) + iMax;
                    if (minHeight < 0.0f || i2 >= i) {
                        if (minHeight <= (-intrinsicHeight)) {
                            return i2;
                        }
                        for (int i4 = i3 + 1; i4 < this.mNotificationStackScroller.getChildCount(); i4++) {
                            if (this.mNotificationStackScroller.getChildAt(i4) instanceof ExpandableNotificationRow) {
                                return i2;
                            }
                        }
                        return i2 + 1;
                    }
                    i2++;
                }
            }
        }
        return i2;
    }

    private void updateClock() {
        if (this.mKeyguardStatusViewAnimating) {
            return;
        }
        this.mKeyguardStatusView.setAlpha(this.mClockPositionResult.clockAlpha);
    }

    public void animateToFullShade(long j) {
        this.mNotificationStackScroller.goToFullShade(j);
        requestLayout();
        this.mAnimateNextPositionUpdate = true;
        if (ColorOSFeatureOption.isColorOSQuickSettings()) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "animateToFullShade setListening true");
            this.mQs.setListening(true);
        }
    }

    public void setQsExpansionEnabled(boolean z) {
        this.mQsExpansionEnabled = z;
        QS qs = this.mQs;
        if (qs == null) {
            return;
        }
        qs.setHeaderClickable(z);
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    public void resetViews(boolean z) {
        if (!ColorOSFeatureOption.isColorOSStyle()) {
            this.mIsLaunchTransitionFinished = false;
            this.mBlockTouches = false;
            if (!this.mLaunchingAffordance) {
                this.mAffordanceHelper.reset(false);
                this.mLastCameraLaunchSource = KeyguardBottomAreaView.CAMERA_LAUNCH_SOURCE_AFFORDANCE;
            }
        } else {
            if (!this.mLaunchingAffordance) {
                this.mAffordanceHelper.reset(false);
                this.mLastCameraLaunchSource = KeyguardBottomAreaView.CAMERA_LAUNCH_SOURCE_AFFORDANCE;
            }
            this.mIsLaunchTransitionFinished = false;
            this.mBlockTouches = false;
        }
        KeyguardUpdateMonitor.getInstance(this.mContext).setAffordance(false);
        this.mStatusBar.getGutsManager().closeAndSaveGuts(true, true, true, -1, -1, true);
        if (z) {
            animateCloseQs(true);
        } else {
            closeQs();
        }
        this.mNotificationStackScroller.setOverScrollAmount(0.0f, true, z, !z);
        this.mNotificationStackScroller.resetScrollPosition();
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    public void collapse(boolean z, float f) {
        if (canPanelBeCollapsed()) {
            if (this.mQsExpanded) {
                this.mQsExpandImmediate = true;
                this.mNotificationStackScroller.setShouldShowShelfOnly(true);
            }
            super.collapse(z, f);
        }
    }

    public void closeQs() {
        QS qs;
        cancelQsAnimation();
        setQsExpansion(this.mQsMinExpansionHeight);
        if (!ColorOSFeatureOption.isColorOSQuickSettings() || (qs = this.mQs) == null) {
            return;
        }
        qs.setListening(false);
    }

    public void animateCloseQs(boolean z) {
        ValueAnimator valueAnimator = this.mQsExpansionAnimator;
        if (valueAnimator != null) {
            if (!this.mQsAnimatorExpand) {
                return;
            }
            float f = this.mQsExpansionHeight;
            valueAnimator.cancel();
            setQsExpansion(f);
        }
        flingSettings(0.0f, z ? 2 : 1);
    }

    public void expandWithQs() {
        if (this.mQsExpansionEnabled) {
            this.mQsExpandImmediate = true;
            this.mNotificationStackScroller.setShouldShowShelfOnly(true);
        }
        if (isFullyCollapsed()) {
            expand(true);
        } else {
            flingSettings(0.0f, 0);
        }
    }

    public void expandWithoutQs() {
        if (isQsExpanded()) {
            flingSettings(0.0f, 1);
        } else {
            expand(true);
        }
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    public void fling(float f, boolean z) {
        GestureRecorder gestureRecorder = ((PhoneStatusBarView) this.mBar).mBar.getGestureRecorder();
        if (gestureRecorder != null) {
            StringBuilder sb = new StringBuilder();
            sb.append("fling ");
            sb.append(f > 0.0f ? SmartlockMediator.FUNCTION_STATUS_OPEN : "closed");
            gestureRecorder.tag(sb.toString(), "notifications,v=" + f);
        }
        super.fling(f, z);
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    protected void flingToHeight(float f, boolean z, float f2, float f3, boolean z2) {
        this.mHeadsUpTouchHelper.notifyFling(!z);
        setClosingWithAlphaFadeout(!z && getFadeoutAlpha() == 1.0f);
        super.flingToHeight(f, z, f2, f3, z2);
    }

    @Override // com.android.systemui.statusbar.phone.PanelView, android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        if (LogUtil.sInternal) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "StatusBarEvent--onInterceptTouchEvent--mBlockTouches: " + this.mBlockTouches + "--mQsFullyExpanded: " + this.mQsFullyExpanded + "--mStatusBar.isBouncerShowing(): " + this.mStatusBar.isBouncerShowing() + "--mBar.panelEnabled(): " + this.mBar.panelEnabled() + "--isFullyCollapsed(): " + isFullyCollapsed() + "--event: " + motionEvent);
        }
        if (this.mIsIgnoreNotReopenPanelIfAnimOnDown && (motionEvent.getAction() == 1 || motionEvent.getAction() == 3)) {
            this.mIsIgnoreNotReopenPanelIfAnimOnDown = false;
        }
        if (this.mBlockTouches || (this.mQsFullyExpanded && this.mQs.onInterceptTouchEvent(motionEvent))) {
            return false;
        }
        initDownStates(motionEvent);
        if (this.mStatusBar.isBouncerShowing()) {
            return true;
        }
        if (this.mBar.panelEnabled() && this.mHeadsUpTouchHelper.onInterceptTouchEvent(motionEvent)) {
            this.mIsExpansionFromHeadsUp = true;
            MetricsLogger.count(this.mContext, COUNTER_PANEL_OPEN, 1);
            MetricsLogger.count(this.mContext, COUNTER_PANEL_OPEN_PEEK, 1);
            return true;
        }
        if (this.mPulseExpansionHandler.onInterceptTouchEvent(motionEvent)) {
            return true;
        }
        if (isFullyCollapsed() || !onQsIntercept(motionEvent)) {
            return super.onInterceptTouchEvent(motionEvent);
        }
        return true;
    }

    /* JADX WARN: Code duplicated, block: B:44:0x00f3  */
    /* JADX WARN: Code duplicated, block: B:46:0x00fa  */
    /* JADX WARN: Code duplicated, block: B:49:0x0101  */
    private boolean onQsIntercept(MotionEvent motionEvent) {
        int pointerId;
        if (LogUtil.sInternal) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "StatusBarEvent--onQsIntercept--isChildMode: " + ChildrenModeObserver.getInstance().isChildrenMode() + "--mQsTracking: " + this.mQsTracking + "--event: " + motionEvent);
        }
        if (ColorOSFeatureOption.isColorOSStyle() && isInterceptExpend()) {
            return false;
        }
        int iFindPointerIndex = motionEvent.findPointerIndex(this.mTrackingPointer);
        if (iFindPointerIndex < 0) {
            this.mTrackingPointer = motionEvent.getPointerId(0);
            iFindPointerIndex = 0;
        }
        float x = motionEvent.getX(iFindPointerIndex);
        float y = motionEvent.getY(iFindPointerIndex);
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 0) {
            this.mIntercepting = true;
            this.mInitialTouchY = y;
            this.mInitialTouchX = x;
            initVelocityTracker();
            trackMovement(motionEvent);
            if (shouldQuickSettingsIntercept(this.mInitialTouchX, this.mInitialTouchY, 0.0f)) {
                getParent().requestDisallowInterceptTouchEvent(true);
            }
            if (this.mQsExpansionAnimator != null) {
                onQsExpansionStarted();
                this.mInitialHeightOnTouch = this.mQsExpansionHeight;
                this.mQsTracking = true;
                this.mIntercepting = false;
                this.mNotificationStackScroller.cancelLongPress();
            }
        } else if (actionMasked == 1) {
            trackMovement(motionEvent);
            if (this.mQsTracking) {
                flingQsWithCurrentVelocity(y, motionEvent.getActionMasked() == 3);
                this.mQsTracking = false;
            }
            this.mIntercepting = false;
        } else {
            if (actionMasked == 2) {
                float f = y - this.mInitialTouchY;
                trackMovement(motionEvent);
                if (this.mQsTracking) {
                    setQsExpansion(f + this.mInitialHeightOnTouch);
                    trackMovement(motionEvent);
                    this.mIntercepting = false;
                    return true;
                }
                if (Math.abs(f) <= this.mTouchSlop || Math.abs(f) <= Math.abs(x - this.mInitialTouchX) || !shouldQuickSettingsIntercept(this.mInitialTouchX, this.mInitialTouchY, f) || isCollapsing()) {
                    return false;
                }
                this.mQsTracking = true;
                this.mIsIgnoreNotReopenPanelIfAnimOnDown = true;
                onQsExpansionStarted();
                notifyExpandingFinished();
                this.mInitialHeightOnTouch = this.mQsExpansionHeight;
                this.mInitialTouchY = y;
                this.mInitialTouchX = x;
                this.mIntercepting = false;
                this.mNotificationStackScroller.cancelLongPress();
                return true;
            }
            if (actionMasked != 3) {
                if (actionMasked == 6 && this.mTrackingPointer == (pointerId = motionEvent.getPointerId(motionEvent.getActionIndex()))) {
                    int i = motionEvent.getPointerId(0) != pointerId ? 0 : 1;
                    this.mTrackingPointer = motionEvent.getPointerId(i);
                    this.mInitialTouchX = motionEvent.getX(i);
                    this.mInitialTouchY = motionEvent.getY(i);
                }
            } else {
                trackMovement(motionEvent);
                if (this.mQsTracking) {
                    flingQsWithCurrentVelocity(y, motionEvent.getActionMasked() == 3);
                    this.mQsTracking = false;
                }
                this.mIntercepting = false;
            }
        }
        return false;
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    protected boolean isInContentBounds(float f, float f2) {
        float x = this.mNotificationStackScroller.getX();
        return !this.mNotificationStackScroller.isBelowLastNotification(f - x, f2) && x < f && f < x + ((float) this.mNotificationStackScroller.getWidth());
    }

    private void initDownStates(MotionEvent motionEvent) {
        if (motionEvent.getActionMasked() == 0) {
            this.mOnlyAffordanceInThisMotion = false;
            this.mQsTouchAboveFalsingThreshold = this.mQsFullyExpanded;
            this.mDozingOnDown = isDozing();
            this.mCollapsedOnDown = isFullyCollapsed();
            this.mListenForHeadsUp = this.mCollapsedOnDown && this.mHeadsUpManager.hasPinnedHeadsUp();
            this.mMoveEvent = false;
            this.mShadeClickEvent = false;
        }
    }

    private void flingQsWithCurrentVelocity(float f, boolean z) {
        float currentQSVelocity = getCurrentQSVelocity();
        boolean zFlingExpandsQs = flingExpandsQs(currentQSVelocity);
        if (zFlingExpandsQs) {
            logQsSwipeDown(f);
        }
        flingSettings(currentQSVelocity, (!zFlingExpandsQs || z) ? 1 : 0);
    }

    private void logQsSwipeDown(float f) {
        this.mLockscreenGestureLogger.write(this.mBarState == 1 ? 193 : 194, (int) ((f - this.mInitialTouchY) / this.mStatusBar.getDisplayDensity()), (int) (getCurrentQSVelocity() / this.mStatusBar.getDisplayDensity()));
    }

    private boolean flingExpandsQs(float f) {
        if (this.mFalsingManager.isUnlockingDisabled() || isFalseTouch()) {
            return false;
        }
        if (Math.abs(f) < this.mFlingAnimationUtils.getMinVelocityPxPerSecond()) {
            return getQsExpansionFraction() > 0.5f;
        }
        return f > 0.0f;
    }

    private boolean isFalseTouch() {
        if (!needsAntiFalsing()) {
            return false;
        }
        if (this.mFalsingManager.isClassiferEnabled()) {
            return this.mFalsingManager.isFalseTouch();
        }
        return !this.mQsTouchAboveFalsingThreshold;
    }

    public float getQsExpansionFraction() {
        float f = this.mQsExpansionHeight;
        int i = this.mQsMinExpansionHeight;
        return Math.min(1.0f, (f - i) / (this.mQsMaxExpansionHeight - i));
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    protected float getOpeningHeight() {
        return this.mNotificationStackScroller.getOpeningHeight();
    }

    protected void trackingTouchBouncerShowingScrimmed(MotionEvent motionEvent) {
        if (motionEvent.getActionMasked() == 1 || motionEvent.getActionMasked() == 3) {
            this.mTrackingTouchScrimmed = false;
        } else {
            this.mTrackingTouchScrimmed = true;
        }
    }

    @Override // com.android.systemui.statusbar.phone.PanelView, android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        QS qs;
        if (LogUtil.sInternal) {
            String str = TAG;
            StringBuilder sb = new StringBuilder();
            sb.append("StatusBarEvent--onTouchEvent--mQs: ");
            QS qs2 = this.mQs;
            sb.append(qs2 == null ? null : Boolean.valueOf(qs2.isCustomizing()));
            sb.append("--showingScrimmed(): ");
            sb.append(this.mStatusBar.isBouncerShowingScrimmed());
            sb.append("--mTrackingTouchScrimmed: ");
            sb.append(this.mTrackingTouchScrimmed);
            sb.append("--mKeyguardFlingDetector: ");
            sb.append(this.mKeyguardFlingDetector);
            sb.append("--mIsExpanding: ");
            sb.append(this.mIsExpanding);
            sb.append("--mOnlyAffordanceInThisMotion: ");
            sb.append(this.mOnlyAffordanceInThisMotion);
            sb.append("--isTrackingHeadsUp: ");
            sb.append(this.mHeadsUpTouchHelper.isTrackingHeadsUp());
            sb.append("--mDozing: ");
            sb.append(this.mDozing);
            sb.append("--mBlockTouches: ");
            sb.append(this.mBlockTouches);
            sb.append("--mStatusBar.isBouncerShowing(): ");
            sb.append(this.mStatusBar.isBouncerShowing());
            sb.append("--mPulsing: ");
            sb.append(this.mPulsing);
            sb.append("--event: ");
            sb.append(motionEvent);
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, str, sb.toString());
        }
        if (this.mBlockTouches || ((qs = this.mQs) != null && qs.isCustomizing())) {
            return true;
        }
        if (this.mStatusBar.isBouncerShowingScrimmed() || this.mTrackingTouchScrimmed) {
            trackingTouchBouncerShowingScrimmed(motionEvent);
            KeyguardFlingDetector keyguardFlingDetector = this.mKeyguardFlingDetector;
            if (keyguardFlingDetector == null) {
                return false;
            }
            keyguardFlingDetector.onTouchEvent(motionEvent);
            return true;
        }
        if (this.mKeyguardFlingDetector != null && this.mStatusBar.isBouncerShowing()) {
            this.mKeyguardFlingDetector.onTouchEvent(motionEvent);
        }
        initDownStates(motionEvent);
        if (motionEvent.getAction() == 1 || motionEvent.getAction() == 3) {
            this.mBlockingExpansionForCurrentTouch = false;
            this.mMoveEvent = false;
        }
        if (motionEvent.getActionMasked() == 2 && (Math.abs(motionEvent.getRawX() - this.mInitialTouchX) > this.mTouchSlop || Math.abs(motionEvent.getRawY() - this.mInitialTouchY) > this.mTouchSlop)) {
            this.mMoveEvent = true;
        }
        if (!this.mIsExpanding && this.mPulseExpansionHandler.onTouchEvent(motionEvent)) {
            if (LogUtil.sInternal) {
                LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "onTouchEvent:  mPulseExpansionHandler");
            }
            return true;
        }
        if (this.mListenForHeadsUp && !this.mHeadsUpTouchHelper.isTrackingHeadsUp() && this.mHeadsUpTouchHelper.onInterceptTouchEvent(motionEvent)) {
            this.mIsExpansionFromHeadsUp = true;
            MetricsLogger.count(this.mContext, COUNTER_PANEL_OPEN_PEEK, 1);
        }
        boolean zOnTouchEvent = ((this.mIsExpanding && !this.mHintAnimationRunning) || this.mQsExpanded || this.mBarState == 0 || this.mDozing) ? false : this.mAffordanceHelper.onTouchEvent(motionEvent) | false;
        if (this.mOnlyAffordanceInThisMotion) {
            return true;
        }
        boolean zOnTouchEvent2 = zOnTouchEvent | this.mHeadsUpTouchHelper.onTouchEvent(motionEvent);
        if (!this.mHeadsUpTouchHelper.isTrackingHeadsUp() && handleQsTouch(motionEvent)) {
            return true;
        }
        if (motionEvent.getActionMasked() == 0 && isFullyCollapsed()) {
            MetricsLogger.count(this.mContext, COUNTER_PANEL_OPEN, 1);
            updateVerticalPanelPosition(motionEvent.getX());
            zOnTouchEvent2 = true;
        }
        boolean zOnTouchEvent3 = zOnTouchEvent2 | super.onTouchEvent(motionEvent);
        if (dispatchKeyguardEngineTouchEvent(motionEvent)) {
            return false;
        }
        LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "onTouchEvent: handled =  " + zOnTouchEvent3);
        return !this.mDozing || this.mPulsing || zOnTouchEvent3;
    }

    private boolean handleQsTouch(MotionEvent motionEvent) {
        if (LogUtil.sInternal) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "StatusBarEvent--handleQsTouch--isChildMode: " + ChildrenModeObserver.getInstance().isChildrenMode() + "--isStatusBarExpandDisableMode: " + StatusBarExpandableObserver.getInstance().isStatusBarExpandDisableMode() + "--getExpandedFraction: " + getExpandedFraction() + "--mBarState: " + this.mBarState + "--mQsExpanded: " + this.mQsExpanded + "--mQsExpansionEnabled: " + this.mQsExpansionEnabled + "--isFullyCollapsed(): " + isFullyCollapsed() + "--mQsExpandImmediate: " + this.mQsExpandImmediate + "--mQsTracking: " + this.mQsTracking + "--mConflictingQsExpansionGesture: " + this.mConflictingQsExpansionGesture + "--event: " + motionEvent);
        }
        if (ColorOSFeatureOption.isColorOSStyle() && isInterceptExpend()) {
            return false;
        }
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 0 && getExpandedFraction() == 1.0f && this.mBarState != 1 && !this.mQsExpanded && this.mQsExpansionEnabled) {
            this.mQsTracking = true;
            this.mConflictingQsExpansionGesture = true;
            onQsExpansionStarted();
            this.mInitialHeightOnTouch = this.mQsExpansionHeight;
            this.mInitialTouchY = motionEvent.getX();
            this.mInitialTouchX = motionEvent.getY();
        }
        if (!isFullyCollapsed()) {
            handleQsDown(motionEvent);
        }
        if (!this.mQsExpandImmediate && this.mQsTracking) {
            onQsTouch(motionEvent);
            if (!this.mConflictingQsExpansionGesture) {
                return true;
            }
        }
        if (actionMasked == 3 || actionMasked == 1) {
            this.mConflictingQsExpansionGesture = false;
        }
        if (actionMasked == 0 && isFullyCollapsed() && this.mQsExpansionEnabled) {
            this.mTwoFingerQsExpandPossible = true;
        }
        boolean disablePullStatusBar = ((PanelPullHelper) NotificationCenterManager.getInstance().getHelper(PanelPullHelper.class)).getDisablePullStatusBar();
        if (this.mTwoFingerQsExpandPossible && isOpenQsEvent(motionEvent) && !disablePullStatusBar && motionEvent.getY(motionEvent.getActionIndex()) < this.mStatusBarMinHeight) {
            MetricsLogger.count(this.mContext, COUNTER_PANEL_OPEN_QS, 1);
            this.mQsExpandImmediate = true;
            this.mNotificationStackScroller.setShouldShowShelfOnly(true);
            requestPanelHeightUpdate();
            setListening(true);
        }
        return false;
    }

    private boolean isInQsArea(float f, float f2) {
        return f >= this.mQsFrame.getX() && f <= this.mQsFrame.getX() + ((float) this.mQsFrame.getWidth()) && (f2 <= this.mNotificationStackScroller.getBottomMostNotificationBottom() || f2 <= this.mQs.getView().getY() + ((float) this.mQs.getView().getHeight()));
    }

    @Override // com.coloros.systemui.notification.base.PanelViewBase
    protected boolean isInPanelBottomArea(float f, float f2) {
        return f >= this.mQsFrame.getX() && f <= this.mQsFrame.getX() + ((float) this.mQsFrame.getWidth()) && f2 >= ((float) (getBottom() - this.mNotificationBottomTouchableArea)) && this.mLastOrientation == 2;
    }

    private boolean isOpenQsEvent(MotionEvent motionEvent) {
        int pointerCount = motionEvent.getPointerCount();
        int actionMasked = motionEvent.getActionMasked();
        return (actionMasked == 5 && pointerCount == 2) || (actionMasked == 0 && (motionEvent.isButtonPressed(32) || motionEvent.isButtonPressed(64))) || (actionMasked == 0 && (motionEvent.isButtonPressed(2) || motionEvent.isButtonPressed(4)));
    }

    private void handleQsDown(MotionEvent motionEvent) {
        if (shouldNotReopenPanelIfAnimOnDown()) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "Ingnore this Down event for QS!");
            return;
        }
        if (motionEvent.getActionMasked() == 0 && shouldQuickSettingsIntercept(motionEvent.getX(), motionEvent.getY(), -1.0f)) {
            this.mFalsingManager.onQsDown();
            this.mQsTracking = true;
            onQsExpansionStarted();
            this.mInitialHeightOnTouch = this.mQsExpansionHeight;
            this.mInitialTouchY = motionEvent.getX();
            this.mInitialTouchX = motionEvent.getY();
            notifyExpandingFinished();
        }
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    protected boolean flingExpands(float f, float f2, float f3, float f4) {
        boolean zFlingExpands = super.flingExpands(f, f2, f3, f4);
        if (this.mQsExpansionAnimator != null) {
            return true;
        }
        return zFlingExpands;
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    protected boolean hasConflictingGestures() {
        return this.mBarState != 0;
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    protected boolean shouldGestureIgnoreXTouchSlop(float f, float f2) {
        return !this.mAffordanceHelper.isOnAffordanceIcon(f, f2);
    }

    private void onQsTouch(MotionEvent motionEvent) {
        int pointerId;
        int iFindPointerIndex = motionEvent.findPointerIndex(this.mTrackingPointer);
        if (iFindPointerIndex < 0) {
            this.mTrackingPointer = motionEvent.getPointerId(0);
            iFindPointerIndex = 0;
        }
        float y = motionEvent.getY(iFindPointerIndex);
        float x = motionEvent.getX(iFindPointerIndex);
        float f = y - this.mInitialTouchY;
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 0) {
            this.mQsTracking = true;
            this.mInitialTouchY = y;
            this.mInitialTouchX = x;
            onQsExpansionStarted();
            this.mInitialHeightOnTouch = this.mQsExpansionHeight;
            initVelocityTracker();
            trackMovement(motionEvent);
            return;
        }
        if (actionMasked != 1) {
            if (actionMasked == 2) {
                setQsExpansion(this.mInitialHeightOnTouch + f);
                if (f >= getFalsingThreshold()) {
                    this.mQsTouchAboveFalsingThreshold = true;
                }
                trackMovement(motionEvent);
                return;
            }
            if (actionMasked != 3) {
                if (actionMasked == 6 && this.mTrackingPointer == (pointerId = motionEvent.getPointerId(motionEvent.getActionIndex()))) {
                    int i = motionEvent.getPointerId(0) == pointerId ? 1 : 0;
                    float y2 = motionEvent.getY(i);
                    float x2 = motionEvent.getX(i);
                    this.mTrackingPointer = motionEvent.getPointerId(i);
                    this.mInitialHeightOnTouch = this.mQsExpansionHeight;
                    this.mInitialTouchY = y2;
                    this.mInitialTouchX = x2;
                    return;
                }
                return;
            }
        }
        this.mQsTracking = false;
        this.mTrackingPointer = -1;
        trackMovement(motionEvent);
        if (getQsExpansionFraction() != 0.0f || y >= this.mInitialTouchY) {
            flingQsWithCurrentVelocity(y, motionEvent.getActionMasked() == 3);
        }
        VelocityTracker velocityTracker = this.mQsVelocityTracker;
        if (velocityTracker != null) {
            velocityTracker.recycle();
            this.mQsVelocityTracker = null;
        }
    }

    private int getFalsingThreshold() {
        return (int) (this.mQsFalsingThreshold * (this.mStatusBar.isWakeUpComingFromTouch() ? 1.5f : 1.0f));
    }

    @Override // com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout.OnOverscrollTopChangedListener
    public void onOverscrollTopChanged(float f, boolean z) {
        cancelQsAnimation();
        if (!this.mQsExpansionEnabled) {
            f = 0.0f;
        }
        if (f < 1.0f) {
            f = 0.0f;
        }
        setOverScrolling(f != 0.0f && z);
        this.mQsExpansionFromOverscroll = f != 0.0f;
        this.mLastOverscroll = f;
        updateQsState();
        setQsExpansion(this.mQsMinExpansionHeight + f);
    }

    @Override // com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout.OnOverscrollTopChangedListener
    public void flingTopOverscroll(float f, boolean z) {
        this.mLastOverscroll = 0.0f;
        this.mQsExpansionFromOverscroll = false;
        setQsExpansion(this.mQsExpansionHeight);
        if (!this.mQsExpansionEnabled && z) {
            f = 0.0f;
        }
        flingSettings(f, (z && this.mQsExpansionEnabled) ? 0 : 1, new Runnable() { // from class: com.android.systemui.statusbar.phone.NotificationPanelView.6
            @Override // java.lang.Runnable
            public void run() {
                NotificationPanelView.this.mStackScrollerOverscrolling = false;
                NotificationPanelView.this.setOverScrolling(false);
                NotificationPanelView.this.updateQsState();
            }
        }, false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setOverScrolling(boolean z) {
        this.mStackScrollerOverscrolling = z;
        QS qs = this.mQs;
        if (qs == null) {
            return;
        }
        qs.setOverscrolling(z);
    }

    private void onQsExpansionStarted() {
        onQsExpansionStarted(0);
    }

    protected void onQsExpansionStarted(int i) {
        cancelQsAnimation();
        cancelHeightAnimator();
        float f = this.mQsExpansionHeight - i;
        setQsExpansion(f);
        requestPanelHeightUpdate();
        this.mNotificationStackScroller.checkSnoozeLeavebehind();
        if (f == 0.0f) {
            this.mStatusBar.requestFaceAuth();
        }
    }

    private void setQsExpanded(boolean z) {
        if (this.mQsExpanded != z) {
            this.mQsExpanded = z;
            updateQsState();
            requestPanelHeightUpdate();
            this.mFalsingManager.setQsExpanded(z);
            this.mStatusBar.setQsExpanded(z);
            this.mNotificationContainerParent.setQsExpanded(z);
            setQsExpandedForKeyguardViews(z);
            this.mStatusBarStateController.setQsExpandedStatus(z);
            if (ColorOSFeatureOption.isColorOSQuickSettings() && this.mKeyguardShowing && this.mQs != null) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "setQsExpanded setListening " + z);
                this.mQs.setListening(z);
            }
        }
    }

    @Override // com.android.systemui.plugins.statusbar.StatusBarStateController.StateListener
    public void onStateChanged(int i) {
        QS qs;
        boolean zGoingToFullShade = this.mStatusBarStateController.goingToFullShade();
        boolean zIsKeyguardFadingAway = this.mKeyguardMonitor.isKeyguardFadingAway();
        int i2 = this.mBarState;
        boolean z = i == 1;
        setKeyguardStatusViewVisibility(i, zIsKeyguardFadingAway, zGoingToFullShade);
        setKeyguardBottomAreaVisibility(i, zGoingToFullShade);
        this.mBarState = i;
        this.mKeyguardShowing = z;
        QS qs2 = this.mQs;
        if (qs2 != null) {
            qs2.setKeyguardShowing(this.mKeyguardShowing);
        }
        if (i2 == 1 && (zGoingToFullShade || i == 2)) {
            animateKeyguardStatusBarOut();
            this.mQs.animateHeaderSlidingIn(this.mBarState == 2 ? 0L : this.mKeyguardMonitor.calculateGoingToFullShadeDelay());
        } else if (i2 == 2 && i == 1) {
            animateKeyguardStatusBarIn(360L);
            this.mQs.animateHeaderSlidingOut();
        } else {
            this.mKeyguardStatusBar.setAlpha(1.0f);
            this.mKeyguardStatusBar.setVisibility(z ? 0 : 4);
            if (z && i2 != this.mBarState && (qs = this.mQs) != null) {
                qs.hideImmediately();
            }
        }
        if (z) {
            updateDozingVisibilities(false);
        }
        maybeAnimateBottomAreaAlpha();
        resetHorizontalPanelPosition();
        updateQsState();
    }

    @Override // com.android.systemui.plugins.statusbar.StatusBarStateController.StateListener
    public void onStatePreChange(int i, int i2) {
        if (i == 1 && i2 == 0) {
            setMotionAborted(true);
        } else if (i == 0) {
            setMotionAbortedInFocusMode(false);
        }
    }

    private void maybeAnimateBottomAreaAlpha() {
        this.mBottomAreaShadeAlphaAnimator.cancel();
        if (this.mBarState == 2) {
            this.mBottomAreaShadeAlphaAnimator.start();
        } else {
            this.mBottomAreaShadeAlpha = 1.0f;
        }
    }

    private void animateKeyguardStatusBarOut() {
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(this.mKeyguardStatusBar.getAlpha(), 0.0f);
        valueAnimatorOfFloat.addUpdateListener(this.mStatusBarAnimateAlphaListener);
        valueAnimatorOfFloat.setStartDelay(this.mKeyguardMonitor.isKeyguardFadingAway() ? this.mKeyguardMonitor.getKeyguardFadingAwayDelay() : 0L);
        valueAnimatorOfFloat.setDuration(this.mKeyguardMonitor.isKeyguardFadingAway() ? this.mKeyguardMonitor.getKeyguardFadingAwayDuration() / 2 : 360L);
        valueAnimatorOfFloat.setInterpolator(Interpolators.LINEAR_OUT_SLOW_IN);
        valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: com.android.systemui.statusbar.phone.NotificationPanelView.11
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                NotificationPanelView.this.mAnimateKeyguardStatusBarInvisibleEndRunnable.run();
            }
        });
        valueAnimatorOfFloat.start();
    }

    private void animateKeyguardStatusBarIn(long j) {
        this.mKeyguardStatusBar.setVisibility(0);
        this.mKeyguardStatusBar.setAlpha(0.0f);
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
        valueAnimatorOfFloat.addUpdateListener(this.mStatusBarAnimateAlphaListener);
        valueAnimatorOfFloat.setDuration(j);
        valueAnimatorOfFloat.setInterpolator(Interpolators.LINEAR_OUT_SLOW_IN);
        valueAnimatorOfFloat.start();
    }

    private void setKeyguardBottomAreaVisibility(int i, boolean z) {
        this.mKeyguardBottomArea.animate().cancel();
        if (z) {
            this.mKeyguardBottomArea.animate().alpha(0.0f).setStartDelay(this.mKeyguardMonitor.getKeyguardFadingAwayDelay()).setDuration(this.mKeyguardMonitor.getKeyguardFadingAwayDuration() / 2).setInterpolator(Interpolators.ALPHA_OUT).withEndAction(this.mAnimateKeyguardBottomAreaInvisibleEndRunnable).start();
        } else if (i == 1 || i == 2) {
            this.mKeyguardBottomArea.setVisibility(0);
            this.mKeyguardBottomArea.setAlpha(1.0f);
        } else {
            this.mKeyguardBottomArea.setVisibility(8);
        }
    }

    private void setKeyguardStatusViewVisibility(int i, boolean z, boolean z2) {
        this.mKeyguardStatusView.animate().cancel();
        this.mKeyguardStatusViewAnimating = false;
        if ((!z && this.mBarState == 1 && i != 1) || z2) {
            this.mKeyguardStatusViewAnimating = true;
            this.mKeyguardStatusView.animate().alpha(0.0f).setStartDelay(0L).setDuration(160L).setInterpolator(Interpolators.ALPHA_OUT).withEndAction(this.mAnimateKeyguardStatusViewGoneEndRunnable);
            if (z) {
                this.mKeyguardStatusView.animate().setStartDelay(this.mKeyguardMonitor.getKeyguardFadingAwayDelay()).setDuration(this.mKeyguardMonitor.getKeyguardFadingAwayDuration() / 2).start();
                return;
            }
            return;
        }
        if (this.mBarState == 2 && i == 1) {
            this.mKeyguardStatusView.setVisibility(0);
            this.mKeyguardStatusViewAnimating = true;
            this.mKeyguardStatusView.setAlpha(0.0f);
            this.mKeyguardStatusView.animate().alpha(1.0f).setStartDelay(0L).setDuration(320L).setInterpolator(Interpolators.ALPHA_IN).withEndAction(this.mAnimateKeyguardStatusViewVisibleEndRunnable);
            return;
        }
        if (i != 1) {
            this.mKeyguardStatusView.setVisibility(8);
            this.mKeyguardStatusView.setAlpha(1.0f);
        } else if (z) {
            this.mKeyguardStatusViewAnimating = true;
            this.mKeyguardStatusView.animate().alpha(0.0f).translationYBy((-getHeight()) * 0.05f).setInterpolator(Interpolators.FAST_OUT_LINEAR_IN).setDuration(125L).setStartDelay(0L).withEndAction(this.mAnimateKeyguardStatusViewInvisibleEndRunnable).start();
        } else {
            this.mKeyguardStatusView.setVisibility(0);
            this.mKeyguardStatusView.setAlpha(1.0f);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateQsState() {
        this.mNotificationStackScroller.setQsExpanded(this.mQsExpanded);
        this.mNotificationStackScroller.setScrollingEnabled(this.mBarState != 1 && (!this.mQsExpanded || this.mQsExpansionFromOverscroll));
        updateEmptyShadeView();
        if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
            this.mQsNavbarScrim.setVisibility((this.mBarState == 0 && this.mQsExpanded && !this.mStackScrollerOverscrolling && this.mQsScrimEnabled) ? 0 : 4);
        }
        KeyguardUserSwitcher keyguardUserSwitcher = this.mKeyguardUserSwitcher;
        if (keyguardUserSwitcher != null && this.mQsExpanded && !this.mStackScrollerOverscrolling) {
            keyguardUserSwitcher.hideIfNotSimple(true);
        }
        QS qs = this.mQs;
        if (qs == null) {
            return;
        }
        qs.setExpanded(this.mQsExpanded);
    }

    private void setQsExpansion(float f) {
        float fMin = Math.min(Math.max(f, this.mQsMinExpansionHeight), this.mQsMaxExpansionHeight);
        int i = this.mQsMaxExpansionHeight;
        this.mQsFullyExpanded = fMin == ((float) i) && i != 0;
        if (fMin > this.mQsMinExpansionHeight && !this.mQsExpanded && !this.mStackScrollerOverscrolling) {
            setQsExpanded(true);
        } else if (fMin <= this.mQsMinExpansionHeight && this.mQsExpanded) {
            setQsExpanded(false);
        }
        this.mQsExpansionHeight = fMin;
        updateQsExpansion();
        requestScrollerTopPaddingUpdate(false);
        updateHeaderKeyguardAlpha();
        int i2 = this.mBarState;
        if (i2 == 2 || i2 == 1) {
            updateKeyguardBottomAreaAlpha();
            updateBigClockAlpha();
        }
        if (!ColorOSFeatureOption.isColorOSQuickSettings() && this.mBarState == 0 && this.mQsExpanded && !this.mStackScrollerOverscrolling && this.mQsScrimEnabled) {
            this.mQsNavbarScrim.setAlpha(getQsExpansionFraction());
        }
        if (this.mAccessibilityManager.isEnabled()) {
            setAccessibilityPaneTitle(determineAccessibilityPaneTitle());
        }
        if (!this.mFalsingManager.isUnlockingDisabled() && this.mQsFullyExpanded && this.mFalsingManager.shouldEnforceBouncer()) {
            this.mStatusBar.executeRunnableDismissingKeyguard(null, null, false, true, false);
        }
        if (this.mExpansionListener != null) {
            PanelExpansionListener panelExpansionListener = this.mExpansionListener;
            int i3 = this.mQsMaxExpansionHeight;
            panelExpansionListener.onQsExpansionChanged(i3 != 0 ? this.mQsExpansionHeight / i3 : 0.0f);
        }
    }

    protected void updateQsExpansion() {
        if (this.mQs == null) {
            return;
        }
        float qsExpansionFraction = getQsExpansionFraction();
        this.mQs.setQsExpansion(qsExpansionFraction, getHeaderTranslation());
        this.mNotificationStackScroller.setQsExpansionFraction(qsExpansionFraction);
    }

    private String determineAccessibilityPaneTitle() {
        QS qs = this.mQs;
        if (qs != null && qs.isCustomizing()) {
            return getContext().getString(R.string.accessibility_desc_quick_settings_edit);
        }
        if (this.mQsExpansionHeight != 0.0f && this.mQsFullyExpanded) {
            return getContext().getString(R.string.accessibility_desc_quick_settings);
        }
        if (this.mBarState == 1) {
            return getContext().getString(R.string.accessibility_desc_lock_screen);
        }
        return getContext().getString(R.string.accessibility_desc_notification_shade);
    }

    private float calculateQsTopPadding() {
        if (this.mKeyguardShowing && (this.mQsExpandImmediate || (this.mIsExpanding && this.mQsExpandedWhenExpandingStarted))) {
            int i = this.mClockPositionResult.stackScrollerPadding;
            int iMax = this.mQsMaxExpansionHeight + this.mQsNotificationTopPadding;
            if (this.mBarState == 1) {
                iMax = Math.max(i, iMax);
            }
            return (int) MathUtils.lerp(this.mQsMinExpansionHeight, iMax, getExpandedFraction());
        }
        ValueAnimator valueAnimator = this.mQsSizeChangeAnimator;
        if (valueAnimator != null) {
            return ((Integer) valueAnimator.getAnimatedValue()).intValue();
        }
        if (this.mKeyguardShowing) {
            return MathUtils.lerp(this.mNotificationStackScroller.getIntrinsicPadding(), this.mQsMaxExpansionHeight + this.mQsNotificationTopPadding, getQsExpansionFraction());
        }
        return this.mQsExpansionHeight + this.mQsNotificationTopPadding;
    }

    protected void requestScrollerTopPaddingUpdate(boolean z) {
        boolean z2 = true;
        if (ColorOSFeatureOption.isColorOSStyle()) {
            float fCalculateQsTopPadding = calculateQsTopPadding();
            updateNotificationIndicationPosition(fCalculateQsTopPadding);
            NotificationStackScrollLayout notificationStackScrollLayout = this.mNotificationStackScroller;
            if (!this.mKeyguardShowing || (!this.mQsExpandImmediate && (!this.mIsExpanding || !this.mQsExpandedWhenExpandingStarted))) {
                z2 = false;
            }
            notificationStackScrollLayout.updateTopPadding(fCalculateQsTopPadding, z, z2);
            return;
        }
        NotificationStackScrollLayout notificationStackScrollLayout2 = this.mNotificationStackScroller;
        float fCalculateQsTopPadding2 = calculateQsTopPadding();
        if (!this.mKeyguardShowing || (!this.mQsExpandImmediate && (!this.mIsExpanding || !this.mQsExpandedWhenExpandingStarted))) {
            z2 = false;
        }
        notificationStackScrollLayout2.updateTopPadding(fCalculateQsTopPadding2, z, z2);
    }

    private void updateNotificationIndicationPosition(float f) {
        int height = (int) ((f - this.mNotificationIndication.getHeight()) - this.mNotificationIndicationBottomMargin);
        FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) this.mNotificationIndication.getLayoutParams();
        if (layoutParams.topMargin == height) {
            return;
        }
        layoutParams.topMargin = height;
        this.mNotificationIndication.setLayoutParams(layoutParams);
    }

    private void trackMovement(MotionEvent motionEvent) {
        VelocityTracker velocityTracker = this.mQsVelocityTracker;
        if (velocityTracker != null) {
            velocityTracker.addMovement(motionEvent);
        }
        this.mLastTouchX = motionEvent.getX();
        this.mLastTouchY = motionEvent.getY();
    }

    private void initVelocityTracker() {
        VelocityTracker velocityTracker = this.mQsVelocityTracker;
        if (velocityTracker != null) {
            velocityTracker.recycle();
        }
        this.mQsVelocityTracker = VelocityTracker.obtain();
    }

    private float getCurrentQSVelocity() {
        VelocityTracker velocityTracker = this.mQsVelocityTracker;
        if (velocityTracker == null) {
            return 0.0f;
        }
        velocityTracker.computeCurrentVelocity(1000);
        return this.mQsVelocityTracker.getYVelocity();
    }

    private void cancelQsAnimation() {
        ValueAnimator valueAnimator = this.mQsExpansionAnimator;
        if (valueAnimator != null) {
            valueAnimator.cancel();
        }
    }

    public void flingSettings(float f, int i) {
        flingSettings(f, i, null, false);
    }

    /* JADX WARN: Code duplicated, block: B:11:0x0015 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:12:0x0017  */
    /* JADX WARN: Code duplicated, block: B:15:0x0020  */
    /* JADX WARN: Code duplicated, block: B:17:0x0024  */
    /* JADX WARN: Code duplicated, block: B:19:0x0028  */
    /* JADX WARN: Code duplicated, block: B:21:0x0075  */
    /* JADX WARN: Code duplicated, block: B:22:0x0077  */
    /* JADX WARN: Code duplicated, block: B:33:0x0097  */
    /* JADX WARN: Code duplicated, block: B:34:0x00a2  */
    /* JADX WARN: Code duplicated, block: B:36:0x00ab  */
    /* JADX WARN: Code duplicated, block: B:39:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Instruction removed from duplicated block: B:19:0x0028, please report this as an issue */
    protected void flingSettings(float f, int i, final Runnable runnable, boolean z) {
        int i2;
        float f2;
        boolean z2;
        boolean z3;
        ValueAnimator valueAnimatorOfFloat;
        NotificationStackScrollLayout notificationStackScrollLayout;
        if (i != 0) {
            if (i != 1) {
                f2 = 0.0f;
            } else {
                i2 = this.mQsMinExpansionHeight;
            }
            if (f2 == this.mQsExpansionHeight) {
                if (runnable != null) {
                    runnable.run();
                }
                this.mQsExpandImmediate = false;
                notificationStackScrollLayout = this.mNotificationStackScroller;
                if (notificationStackScrollLayout != null) {
                    notificationStackScrollLayout.setShouldShowShelfOnly(false);
                    return;
                }
                return;
            }
            if (LogUtil.sInternal) {
                LogUtil.trace(LogUtil.TAG_NOTIFICATION, TAG, "flingSettings--call, vel= " + f + " , type= " + i + " , mQsMaxExpansionHeight= " + this.mQsMaxExpansionHeight + " , mQsMinExpansionHeight= " + this.mQsMinExpansionHeight + " , mQsExpansionHeight= " + this.mQsExpansionHeight + " , target= " + f2, new Throwable());
            }
            if (i == 0) {
                z2 = true;
            } else {
                z2 = false;
            }
            if ((f <= 0.0f && !z2) || (f < 0.0f && z2)) {
                f = 0.0f;
                z3 = true;
            }
            valueAnimatorOfFloat = ValueAnimator.ofFloat(this.mQsExpansionHeight, f2);
            if (z) {
                valueAnimatorOfFloat.setInterpolator(Interpolators.TOUCH_RESPONSE);
                valueAnimatorOfFloat.setDuration(368L);
            } else {
                this.mFlingAnimationUtils.apply(valueAnimatorOfFloat, this.mQsExpansionHeight, f2, f);
            }
            if (z3) {
                valueAnimatorOfFloat.setDuration(350L);
            }
            valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NotificationPanelView$awsgvWVf3VvQ3psyX9_x0iLYPhM
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                    this.f$0.lambda$flingSettings$1$NotificationPanelView(valueAnimator);
                }
            });
            valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: com.android.systemui.statusbar.phone.NotificationPanelView.14
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    NotificationPanelView.this.mNotificationStackScroller.resetCheckSnoozeLeavebehind();
                    NotificationPanelView.this.mQsExpansionAnimator = null;
                    Runnable runnable2 = runnable;
                    if (runnable2 != null) {
                        runnable2.run();
                    }
                }
            });
            valueAnimatorOfFloat.start();
            this.mQsExpansionAnimator = valueAnimatorOfFloat;
            this.mQsAnimatorExpand = z2;
        }
        i2 = this.mQsMaxExpansionHeight;
        f2 = i2;
        if (f2 == this.mQsExpansionHeight) {
            if (runnable != null) {
                runnable.run();
            }
            this.mQsExpandImmediate = false;
            notificationStackScrollLayout = this.mNotificationStackScroller;
            if (notificationStackScrollLayout != null) {
                notificationStackScrollLayout.setShouldShowShelfOnly(false);
                return;
            }
            return;
        }
        if (LogUtil.sInternal) {
            LogUtil.trace(LogUtil.TAG_NOTIFICATION, TAG, "flingSettings--call, vel= " + f + " , type= " + i + " , mQsMaxExpansionHeight= " + this.mQsMaxExpansionHeight + " , mQsMinExpansionHeight= " + this.mQsMinExpansionHeight + " , mQsExpansionHeight= " + this.mQsExpansionHeight + " , target= " + f2, new Throwable());
        }
        if (i == 0) {
            z2 = true;
        } else {
            z2 = false;
        }
        z3 = f <= 0.0f ? false : false;
        valueAnimatorOfFloat = ValueAnimator.ofFloat(this.mQsExpansionHeight, f2);
        if (z) {
            valueAnimatorOfFloat.setInterpolator(Interpolators.TOUCH_RESPONSE);
            valueAnimatorOfFloat.setDuration(368L);
        } else {
            this.mFlingAnimationUtils.apply(valueAnimatorOfFloat, this.mQsExpansionHeight, f2, f);
        }
        if (z3) {
            valueAnimatorOfFloat.setDuration(350L);
        }
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NotificationPanelView$awsgvWVf3VvQ3psyX9_x0iLYPhM
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$flingSettings$1$NotificationPanelView(valueAnimator);
            }
        });
        valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: com.android.systemui.statusbar.phone.NotificationPanelView.14
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                NotificationPanelView.this.mNotificationStackScroller.resetCheckSnoozeLeavebehind();
                NotificationPanelView.this.mQsExpansionAnimator = null;
                Runnable runnable2 = runnable;
                if (runnable2 != null) {
                    runnable2.run();
                }
            }
        });
        valueAnimatorOfFloat.start();
        this.mQsExpansionAnimator = valueAnimatorOfFloat;
        this.mQsAnimatorExpand = z2;
    }

    public /* synthetic */ void lambda$flingSettings$1$NotificationPanelView(ValueAnimator valueAnimator) {
        setQsExpansion(((Float) valueAnimator.getAnimatedValue()).floatValue());
    }

    private boolean shouldQuickSettingsIntercept(float f, float f2, float f3) {
        QS qs;
        if (ColorOSFeatureOption.isColorOSStyle()) {
            if (LogUtil.sInternal) {
                LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "StatusBarEvent--shouldQuickSettingsIntercept--mStatusBarState " + this.mBarState + "--mKeyguardShowing: " + this.mKeyguardShowing + "--mQsExpansionEnabled: " + this.mQsExpansionEnabled + "--mCollapsedOnDown: " + this.mCollapsedOnDown + "--mQsExpanded: " + this.mQsExpanded + "--yDiff: " + f3 + "--x: " + f + "--y: " + f2);
            }
            if ((this.mBarState == 1 || this.mKeyguardShowing) && this.mBarState != 2 && ((PanelPullHelper) NotificationCenterManager.getInstance().getHelper(PanelPullHelper.class)).getDisablePullStatusBar()) {
                return false;
            }
        }
        if (!this.mQsExpansionEnabled || this.mCollapsedOnDown) {
            return false;
        }
        View header = (this.mKeyguardShowing || (qs = this.mQs) == null) ? this.mKeyguardStatusBar : qs.getHeader();
        boolean z = !ColorOSFeatureOption.isColorOSQuickSettings() || ((this.mKeyguardShowing && !this.mQsExpanded) || this.mQs == null) ? !(f < this.mQsFrame.getX() || f > this.mQsFrame.getX() + ((float) this.mQsFrame.getWidth()) || f2 < ((float) header.getTop()) || f2 > ((float) header.getBottom())) : !(f < this.mQsFrame.getX() || f > this.mQsFrame.getX() + ((float) this.mQsFrame.getWidth()) || f2 < ((float) header.getTop()) || f2 > ((float) this.mQs.getQsMinExpansionHeight()));
        if (this.mQsExpanded) {
            return z || isInQsArea(f, f2);
        }
        return z;
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    protected boolean isScrolledToBottom() {
        return isInSettings() || this.mBarState == 1 || this.mNotificationStackScroller.isScrolledToBottom();
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    protected int getMaxPanelHeight() {
        int iCalculatePanelHeightQsExpanded;
        int iMax = this.mStatusBarMinHeight;
        if (this.mBarState != 1 && this.mNotificationStackScroller.getNotGoneChildCount() == 0) {
            iMax = Math.max(iMax, (int) (this.mQsMinExpansionHeight + getOverExpansionAmount()));
        }
        if (this.mQsExpandImmediate || this.mQsExpanded || ((this.mIsExpanding && this.mQsExpandedWhenExpandingStarted) || this.mPulsing)) {
            iCalculatePanelHeightQsExpanded = calculatePanelHeightQsExpanded();
        } else {
            iCalculatePanelHeightQsExpanded = calculatePanelHeightShade();
        }
        return Math.max(iCalculatePanelHeightQsExpanded, iMax);
    }

    public boolean isInSettings() {
        return this.mQsExpanded;
    }

    public boolean isExpanding() {
        return this.mIsExpanding;
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    protected void onHeightUpdated(float f) {
        float fCalculatePanelHeightQsExpanded;
        if ((!this.mQsExpanded || this.mQsExpandImmediate || (this.mIsExpanding && this.mQsExpandedWhenExpandingStarted)) && this.mStackScrollerMeasuringPass <= 2) {
            positionClockAndNotifications();
        }
        if (this.mQsExpandImmediate || (this.mQsExpanded && !this.mQsTracking && this.mQsExpansionAnimator == null && !this.mQsExpansionFromOverscroll)) {
            if (this.mKeyguardShowing) {
                fCalculatePanelHeightQsExpanded = f / getMaxPanelHeight();
            } else {
                float intrinsicPadding = this.mNotificationStackScroller.getIntrinsicPadding() + this.mNotificationStackScroller.getLayoutMinHeight();
                fCalculatePanelHeightQsExpanded = (f - intrinsicPadding) / (calculatePanelHeightQsExpanded() - intrinsicPadding);
            }
            int i = this.mQsMinExpansionHeight;
            setQsExpansion(i + (fCalculatePanelHeightQsExpanded * (this.mQsMaxExpansionHeight - i)));
        }
        updateExpandedHeight(f);
        updateHeader();
        updateNotificationTranslucency();
        updatePanelExpanded();
        updateGestureExclusionRect();
        int maxPanelHeight = getMaxPanelHeight();
        if ((this.mMoveEvent || this.mShadeClickEvent) && f < maxPanelHeight - (this.mTouchSlop * 5) && f != 0.0f) {
            if (!this.mBouncerShowing) {
                this.mStatusBarStateController.setBouncerShowing(true);
                this.mBouncerShowing = true;
                this.mMoveEvent = false;
            }
        } else if (f == maxPanelHeight && this.mBouncerShowing) {
            this.mStatusBarStateController.setBouncerShowing(false);
            this.mBouncerShowing = false;
            this.mMoveEvent = false;
        }
        if (this.mExpandedHeightTemp != this.mExpandedHeight) {
            this.mExpandedHeightTemp = this.mExpandedHeight;
            this.mNotificationContainerParent.invalidate();
        }
    }

    private void updatePanelExpanded() {
        boolean z = !isFullyCollapsed();
        if (this.mPanelExpanded != z) {
            this.mHeadsUpManager.setIsPanelExpanded(z);
            this.mStatusBar.setPanelExpanded(z);
            this.mPanelExpanded = z;
        }
    }

    private int calculatePanelHeightShade() {
        int height = (int) ((this.mNotificationStackScroller.getHeight() - this.mNotificationStackScroller.getEmptyBottomMargin()) + this.mNotificationStackScroller.getTopPaddingOverflow());
        return this.mBarState == 1 ? Math.max(height, this.mClockPositionAlgorithm.getExpandedClockPosition() + this.mKeyguardStatusView.getHeight() + this.mNotificationStackScroller.getIntrinsicContentHeight()) : height;
    }

    private int calculatePanelHeightQsExpanded() {
        float height = (this.mNotificationStackScroller.getHeight() - this.mNotificationStackScroller.getEmptyBottomMargin()) - this.mNotificationStackScroller.getTopPadding();
        if (this.mNotificationStackScroller.getNotGoneChildCount() == 0 && this.mShowEmptyShadeView) {
            height = this.mNotificationStackScroller.getEmptyShadeViewHeight();
        }
        int iIntValue = this.mQsMaxExpansionHeight;
        if (this.mKeyguardShowing) {
            iIntValue += this.mQsNotificationTopPadding;
        }
        ValueAnimator valueAnimator = this.mQsSizeChangeAnimator;
        if (valueAnimator != null) {
            iIntValue = ((Integer) valueAnimator.getAnimatedValue()).intValue();
        }
        float fMax = Math.max(iIntValue, this.mBarState == 1 ? this.mClockPositionResult.stackScrollerPadding : 0) + height + this.mNotificationStackScroller.getTopPaddingOverflow();
        if (fMax > this.mNotificationStackScroller.getHeight()) {
            fMax = Math.max(iIntValue + this.mNotificationStackScroller.getLayoutMinHeight(), this.mNotificationStackScroller.getHeight());
        }
        return (int) fMax;
    }

    private void updateNotificationTranslucency() {
        float fadeoutAlpha = (!this.mClosingWithAlphaFadeOut || this.mExpandingFromHeadsUp || this.mHeadsUpManager.hasPinnedHeadsUp()) ? 1.0f : getFadeoutAlpha();
        if (this.mBarState == 1 && !this.mHintAnimationRunning) {
            fadeoutAlpha *= this.mClockPositionResult.clockAlpha;
        }
        this.mNotificationStackScroller.setAlpha(fadeoutAlpha);
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mNotificationIndication.setAlpha(fadeoutAlpha);
            if (!isOnKeyguard() || getNotificationPanelViewExt() == null) {
                return;
            }
            float qsExpansionFraction = this.mNotificationStackScroller.getQsExpansionFraction();
            if (qsExpansionFraction > 0.0f) {
                fadeoutAlpha = qsExpansionFraction <= 0.2f ? MathUtils.constrain(1.0f - (qsExpansionFraction / 0.2f), 0.0f, 1.0f) : 0.0f;
            }
            getNotificationPanelViewExt().setNotificationCloseButtonAlpha(fadeoutAlpha);
        }
    }

    private float getFadeoutAlpha() {
        return (float) Math.pow(Math.max(0.0f, Math.min((getNotificationsTopY() + this.mNotificationStackScroller.getFirstItemMinHeight()) / this.mQsMinExpansionHeight, 1.0f)), 0.75d);
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    protected float getOverExpansionAmount() {
        return this.mNotificationStackScroller.getCurrentOverScrollAmount(true);
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    protected float getOverExpansionPixels() {
        return this.mNotificationStackScroller.getCurrentOverScrolledPixels(true);
    }

    private void updateHeader() {
        if (this.mBarState == 1) {
            updateHeaderKeyguardAlpha();
        }
        updateQsExpansion();
    }

    protected float getHeaderTranslation() {
        float fLerp;
        float f;
        if (this.mBarState == 1) {
            return 0.0f;
        }
        float appearFraction = this.mNotificationStackScroller.getAppearFraction(this.mExpandedHeight);
        if (appearFraction >= 0.0f) {
            fLerp = MathUtils.lerp(-(this.mQsMinExpansionHeight + this.mNotificationStackScroller.getMinExpansionAdjustHeight()), 0.0f, Math.min(1.0f, appearFraction));
            f = this.mExpandOffset;
        } else {
            fLerp = MathUtils.lerp(-this.mQsMinExpansionHeight, 0.0f, Math.min(1.0f, appearFraction));
            f = this.mExpandOffset;
        }
        return Math.min(0.0f, fLerp + f);
    }

    private float getKeyguardContentsAlpha() {
        float notificationsTopY;
        float height;
        if (this.mBarState == 1) {
            notificationsTopY = getNotificationsTopY();
            height = this.mKeyguardStatusBar.getHeight() + this.mNotificationsHeaderCollideDistance;
        } else {
            notificationsTopY = getNotificationsTopY();
            height = this.mKeyguardStatusBar.getHeight();
        }
        return (float) Math.pow(MathUtils.constrain(notificationsTopY / height, 0.0f, 1.0f), 0.75d);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateHeaderKeyguardAlpha() {
        if (this.mKeyguardShowing) {
            float fMin = Math.min(getKeyguardContentsAlpha(), 1.0f - Math.min(1.0f, getQsExpansionFraction() * 2.0f)) * this.mKeyguardStatusBarAnimateAlpha;
            this.mKeyguardStatusBar.setAlpha(fMin);
            this.mKeyguardStatusBar.setVisibility((fMin == 0.0f || this.mDozing) ? 4 : 0);
        }
    }

    private void updateKeyguardBottomAreaAlpha() {
        float fMin = Math.min(MathUtils.map(isUnlockHintRunning() ? 0.0f : 0.95f, 1.0f, 0.0f, 1.0f, getExpandedFraction()), 1.0f - getQsExpansionFraction()) * this.mBottomAreaShadeAlpha;
        this.mKeyguardBottomArea.setAffordanceAlpha(fMin);
        this.mKeyguardBottomArea.setImportantForAccessibility(fMin == 0.0f ? 4 : 0);
        View ambientIndicationContainer = this.mStatusBar.getAmbientIndicationContainer();
        if (ambientIndicationContainer != null) {
            ambientIndicationContainer.setAlpha(fMin);
        }
        updateKeyguardSliderAndEngineViewsAlpha(fMin);
    }

    private void updateBigClockAlpha() {
        this.mBigClockContainer.setAlpha(Math.min(MathUtils.map(isUnlockHintRunning() ? 0.0f : 0.95f, 1.0f, 0.0f, 1.0f, getExpandedFraction()), 1.0f - getQsExpansionFraction()));
    }

    private float getNotificationsTopY() {
        if (this.mNotificationStackScroller.getNotGoneChildCount() == 0) {
            return getExpandedHeight();
        }
        return this.mNotificationStackScroller.getNotificationsTopY();
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    protected void onExpandingStarted() {
        super.onExpandingStarted();
        this.mFullScreenBannerHelper = (FullScreenBannerHelper) NotificationCenterManager.getInstance().getHelper(FullScreenBannerHelper.class);
        this.mFullScreenBannerHelper.cancelBanner();
        this.mNotificationStackScroller.onExpansionStarted();
        this.mIsExpanding = true;
        this.mQsExpandedWhenExpandingStarted = this.mQsFullyExpanded;
        if (this.mQsExpanded) {
            onQsExpansionStarted();
        }
        if (this.mQs == null) {
            return;
        }
        if (ColorOSFeatureOption.isColorOSQuickSettings()) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "onExpandingStarted, mKeyguardShowing=" + this.mKeyguardShowing + " isFullyCollapsed=" + isFullyCollapsed() + " isTrackingHeadsUp=" + this.mHeadsUpTouchHelper.isTrackingHeadsUp());
            if (!this.mKeyguardShowing && (isFullyCollapsed() || this.mHeadsUpTouchHelper.isTrackingHeadsUp())) {
                this.mQs.setHeaderListening(true);
            }
        } else {
            this.mQs.setHeaderListening(true);
        }
        if (this.mUpdateMonitor.isKeyguardShowing()) {
            return;
        }
        OnScreenFingerprintControl.getInstanace(this.mContext).hideFingerprintIconTemporarily("onExpandingStarted, mKeyguardShowing = " + this.mKeyguardShowing);
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    protected void onExpandingFinished() {
        super.onExpandingFinished();
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "onExpandingFinished, isFullyCollapsed:" + isFullyCollapsed());
        this.mNotificationStackScroller.onExpansionStopped();
        this.mHeadsUpManager.onExpandingFinished();
        this.mIsExpanding = false;
        if (isFullyCollapsed()) {
            DejankUtils.postAfterTraversal(new Runnable() { // from class: com.android.systemui.statusbar.phone.NotificationPanelView.15
                @Override // java.lang.Runnable
                public void run() {
                    NotificationPanelView notificationPanelView = NotificationPanelView.this;
                    notificationPanelView.setListening(!notificationPanelView.isFullyCollapsed());
                }
            });
            postOnAnimation(new Runnable() { // from class: com.android.systemui.statusbar.phone.NotificationPanelView.16
                @Override // java.lang.Runnable
                public void run() {
                    NotificationPanelView.this.getParent().invalidateChild(NotificationPanelView.this, NotificationPanelView.mDummyDirtyRect);
                }
            });
        } else {
            setListening(true);
        }
        this.mQsExpandImmediate = false;
        this.mNotificationStackScroller.setShouldShowShelfOnly(false);
        this.mTwoFingerQsExpandPossible = false;
        this.mIsExpansionFromHeadsUp = false;
        notifyListenersTrackingHeadsUp(null);
        this.mExpandingFromHeadsUp = false;
        setPanelScrimMinFraction(0.0f);
    }

    private void notifyListenersTrackingHeadsUp(ExpandableNotificationRow expandableNotificationRow) {
        for (int i = 0; i < this.mTrackingHeadsUpListeners.size(); i++) {
            this.mTrackingHeadsUpListeners.get(i).accept(expandableNotificationRow);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setListening(boolean z) {
        this.mKeyguardStatusBar.setListening(z);
        if (this.mQs == null) {
            return;
        }
        if (ColorOSFeatureOption.isColorOSQuickSettings()) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "setListening  mKeyguardShowing=" + this.mKeyguardShowing + " isFullyExpanded=" + isFullyExpanded());
            if (this.mKeyguardShowing) {
                return;
            }
            this.mQs.setListening(z);
            return;
        }
        this.mQs.setListening(z);
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    public void expand(boolean z) {
        super.expand(z);
        setListening(true);
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    protected void setOverExpansion(float f, boolean z) {
        if (this.mConflictingQsExpansionGesture || this.mQsExpandImmediate || this.mBarState == 1) {
            return;
        }
        this.mNotificationStackScroller.setOnHeightChangedListener(null);
        if (z) {
            this.mNotificationStackScroller.setOverScrolledPixels(f, true, false);
        } else {
            this.mNotificationStackScroller.setOverScrollAmount(f, true, false);
        }
        this.mNotificationStackScroller.setOnHeightChangedListener(this);
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    protected void onTrackingStarted() {
        this.mFalsingManager.onTrackingStarted(this.mStatusBar.isKeyguardCurrentlySecure());
        super.onTrackingStarted();
        if (this.mQsFullyExpanded) {
            this.mQsExpandImmediate = true;
            this.mNotificationStackScroller.setShouldShowShelfOnly(true);
        }
        int i = this.mBarState;
        if (i == 1 || i == 2) {
            this.mAffordanceHelper.animateHideLeftRightIcon();
        }
        this.mNotificationStackScroller.onPanelTrackingStarted();
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    protected void onTrackingStopped(boolean z) {
        this.mFalsingManager.onTrackingStopped();
        super.onTrackingStopped(z);
        if (z) {
            this.mNotificationStackScroller.setOverScrolledPixels(0.0f, true, true);
        }
        this.mNotificationStackScroller.onPanelTrackingStopped();
        if (z) {
            int i = this.mBarState;
            if (i == 1 || i == 2) {
                if (!this.mHintAnimationRunning || this.mCancleHeightAnimator) {
                    if (this.mCancleHeightAnimator) {
                        this.mAffordanceHelper.reset(false);
                        this.mCancleHeightAnimator = false;
                    } else {
                        this.mAffordanceHelper.reset(true);
                    }
                }
            }
        }
    }

    @Override // com.android.systemui.statusbar.notification.row.ExpandableView.OnHeightChangedListener
    public void onHeightChanged(ExpandableView expandableView, boolean z) {
        if (expandableView == null && this.mQsExpanded) {
            return;
        }
        if (z && this.mInterpolatedDarkAmount == 0.0f) {
            this.mAnimateNextPositionUpdate = true;
        }
        ExpandableView firstChildNotGone = this.mNotificationStackScroller.getFirstChildNotGone();
        ExpandableNotificationRow expandableNotificationRow = firstChildNotGone instanceof ExpandableNotificationRow ? (ExpandableNotificationRow) firstChildNotGone : null;
        if (expandableNotificationRow != null && (expandableView == expandableNotificationRow || expandableNotificationRow.getNotificationParent() == expandableNotificationRow)) {
            requestScrollerTopPaddingUpdate(false);
        }
        requestPanelHeightUpdate();
    }

    @Override // com.android.systemui.plugins.qs.QS.HeightListener
    public void onQsHeightChanged() {
        QS qs = this.mQs;
        this.mQsMaxExpansionHeight = qs != null ? qs.getDesiredHeight() : 0;
        if (this.mQsExpanded && this.mQsFullyExpanded) {
            this.mQsExpansionHeight = this.mQsMaxExpansionHeight;
            requestScrollerTopPaddingUpdate(false);
            requestPanelHeightUpdate();
        }
        if (this.mAccessibilityManager.isEnabled()) {
            setAccessibilityPaneTitle(determineAccessibilityPaneTitle());
        }
        this.mNotificationStackScroller.setMaxTopPadding(this.mQsMaxExpansionHeight + this.mQsNotificationTopPadding);
    }

    @Override // com.android.systemui.statusbar.phone.PanelView, android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        if (getNotificationPanelViewExt() != null && ColorOSFeatureOption.isColorOSStyle()) {
            getNotificationPanelViewExt().initCloseButtonAttributeValue();
        }
        this.mAffordanceHelper.onConfigurationChanged();
        if (configuration.orientation != this.mLastOrientation) {
            resetHorizontalPanelPosition();
        }
        this.mLastOrientation = configuration.orientation;
    }

    @Override // android.view.View
    public WindowInsets onApplyWindowInsets(WindowInsets windowInsets) {
        this.mNavigationBarBottomHeight = windowInsets.getStableInsetBottom();
        updateMaxHeadsUpTranslation();
        return windowInsets;
    }

    private void updateMaxHeadsUpTranslation() {
        this.mNotificationStackScroller.setHeadsUpBoundaries(getHeight(), this.mNavigationBarBottomHeight);
    }

    @Override // android.view.View
    public void onRtlPropertiesChanged(int i) {
        if (i != this.mOldLayoutDirection) {
            this.mAffordanceHelper.onRtlPropertiesChanged();
            this.mOldLayoutDirection = i;
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        onQsExpansionStarted();
        if (this.mQsExpanded) {
            flingSettings(0.0f, 1, null, true);
        } else if (this.mQsExpansionEnabled) {
            this.mLockscreenGestureLogger.write(195, 0, 0);
            flingSettings(0.0f, 0, null, true);
        }
    }

    @Override // com.android.systemui.statusbar.phone.KeyguardAffordanceHelper.Callback
    public void onAnimationToSideStarted(boolean z, float f, float f2) {
        if (getLayoutDirection() != 1) {
            z = !z;
        }
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mBottomCameraExpanded = true;
            BottomAreaExpansionListener bottomAreaExpansionListener = this.mBottomAreaExpansionListener;
            if (bottomAreaExpansionListener != null) {
                bottomAreaExpansionListener.onCameraExpansionChanged(this.mContext, this.mBottomCameraExpanded);
            }
        }
        this.mIsLaunchTransitionRunning = true;
        this.mLaunchAnimationEndRunnable = null;
        float displayDensity = this.mStatusBar.getDisplayDensity();
        int iAbs = Math.abs((int) (f / displayDensity));
        int iAbs2 = Math.abs((int) (f2 / displayDensity));
        if (z) {
            this.mLockscreenGestureLogger.write(190, iAbs, iAbs2);
            this.mFalsingManager.onLeftAffordanceOn();
            if (this.mFalsingManager.shouldEnforceBouncer()) {
                this.mStatusBar.executeRunnableDismissingKeyguard(new Runnable() { // from class: com.android.systemui.statusbar.phone.NotificationPanelView.17
                    @Override // java.lang.Runnable
                    public void run() {
                        NotificationPanelView.this.mKeyguardBottomArea.launchLeftAffordance();
                    }
                }, null, true, false, true);
            } else {
                this.mKeyguardBottomArea.launchLeftAffordance();
            }
        } else {
            if (KeyguardBottomAreaView.CAMERA_LAUNCH_SOURCE_AFFORDANCE.equals(this.mLastCameraLaunchSource)) {
                this.mLockscreenGestureLogger.write(189, iAbs, iAbs2);
            }
            this.mFalsingManager.onCameraOn();
            if (this.mFalsingManager.shouldEnforceBouncer()) {
                this.mStatusBar.executeRunnableDismissingKeyguard(new Runnable() { // from class: com.android.systemui.statusbar.phone.NotificationPanelView.18
                    @Override // java.lang.Runnable
                    public void run() {
                        NotificationPanelView.this.mKeyguardBottomArea.launchCamera(NotificationPanelView.this.mLastCameraLaunchSource);
                    }
                }, null, true, false, true);
            } else {
                KeyguardStatistic.sendEventData(this.mContext, KeyguardStatistic.EVENT_COUNTS_CAMERA_UNLOCK, null);
                this.mKeyguardBottomArea.launchCamera(this.mLastCameraLaunchSource);
            }
        }
        this.mStatusBar.startLaunchTransitionTimeout();
        this.mBlockTouches = true;
        this.mMoveEvent = false;
    }

    @Override // com.android.systemui.statusbar.phone.KeyguardAffordanceHelper.Callback
    public void onAnimationToSideEnded() {
        this.mIsLaunchTransitionRunning = false;
        this.mIsLaunchTransitionFinished = true;
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mBottomCameraExpanded = false;
            BottomAreaExpansionListener bottomAreaExpansionListener = this.mBottomAreaExpansionListener;
            if (bottomAreaExpansionListener != null) {
                bottomAreaExpansionListener.onCameraExpansionChanged(this.mContext, this.mBottomCameraExpanded);
            }
        }
        Runnable runnable = this.mLaunchAnimationEndRunnable;
        if (runnable != null) {
            runnable.run();
            this.mLaunchAnimationEndRunnable = null;
        }
        this.mStatusBar.readyForKeyguardDone();
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    protected void startUnlockHintAnimation() {
        if (this.mPowerManager.isPowerSaveMode()) {
            onUnlockHintStarted();
            onUnlockHintFinished();
        } else {
            super.startUnlockHintAnimation();
        }
    }

    @Override // com.android.systemui.statusbar.phone.KeyguardAffordanceHelper.Callback
    public float getMaxTranslationDistance() {
        return (float) Math.hypot(getWidth(), getHeight());
    }

    @Override // com.android.systemui.statusbar.phone.KeyguardAffordanceHelper.Callback
    public void onSwipingStarted(boolean z) {
        this.mFalsingManager.onAffordanceSwipingStarted(z);
        if (getLayoutDirection() == 1) {
            z = !z;
        }
        if (z) {
            this.mKeyguardBottomArea.bindCameraPrewarmService();
        }
        requestDisallowInterceptTouchEvent(true);
        this.mOnlyAffordanceInThisMotion = true;
        this.mQsTracking = false;
    }

    @Override // com.android.systemui.statusbar.phone.KeyguardAffordanceHelper.Callback
    public void onSwipingAborted() {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mBottomCameraExpanded = false;
            BottomAreaExpansionListener bottomAreaExpansionListener = this.mBottomAreaExpansionListener;
            if (bottomAreaExpansionListener != null) {
                bottomAreaExpansionListener.onCameraExpansionChanged(this.mContext, this.mBottomCameraExpanded);
            }
        }
        this.mFalsingManager.onAffordanceSwipingAborted();
        this.mKeyguardBottomArea.unbindCameraPrewarmService(false);
    }

    @Override // com.android.systemui.statusbar.phone.KeyguardAffordanceHelper.Callback
    public void onIconClicked(boolean z) {
        if (this.mHintAnimationRunning) {
            return;
        }
        this.mHintAnimationRunning = true;
        this.mAffordanceHelper.startHintAnimation(z, new Runnable() { // from class: com.android.systemui.statusbar.phone.NotificationPanelView.19
            @Override // java.lang.Runnable
            public void run() {
                NotificationPanelView notificationPanelView = NotificationPanelView.this;
                notificationPanelView.mHintAnimationRunning = false;
                notificationPanelView.mStatusBar.onHintFinished();
            }
        });
        if (getLayoutDirection() == 1) {
            z = !z;
        }
        if (z) {
            this.mStatusBar.onCameraHintStarted();
        } else if (this.mKeyguardBottomArea.isLeftVoiceAssist()) {
            this.mStatusBar.onVoiceAssistHintStarted();
        } else {
            this.mStatusBar.onPhoneHintStarted();
        }
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    protected void onUnlockHintFinished() {
        super.onUnlockHintFinished();
        this.mNotificationStackScroller.setUnlockHintRunning(false);
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    protected void onUnlockHintStarted() {
        super.onUnlockHintStarted();
        this.mNotificationStackScroller.setUnlockHintRunning(true);
    }

    @Override // com.android.systemui.statusbar.phone.KeyguardAffordanceHelper.Callback
    public KeyguardAffordanceView getLeftIcon() {
        if (getLayoutDirection() == 1) {
            return this.mKeyguardBottomArea.getRightView();
        }
        return this.mKeyguardBottomArea.getLeftView();
    }

    @Override // com.android.systemui.statusbar.phone.KeyguardAffordanceHelper.Callback
    public KeyguardAffordanceView getRightIcon() {
        if (getLayoutDirection() == 1) {
            return this.mKeyguardBottomArea.getLeftView();
        }
        return this.mKeyguardBottomArea.getRightView();
    }

    @Override // com.android.systemui.statusbar.phone.KeyguardAffordanceHelper.Callback
    public View getLeftPreview() {
        if (getLayoutDirection() == 1) {
            return this.mKeyguardBottomArea.getRightPreview();
        }
        return this.mKeyguardBottomArea.getLeftPreview();
    }

    @Override // com.android.systemui.statusbar.phone.KeyguardAffordanceHelper.Callback
    public View getRightPreview() {
        if (getLayoutDirection() == 1) {
            return this.mKeyguardBottomArea.getLeftPreview();
        }
        return this.mKeyguardBottomArea.getRightPreview();
    }

    @Override // com.android.systemui.statusbar.phone.KeyguardAffordanceHelper.Callback
    public float getAffordanceFalsingFactor() {
        return this.mStatusBar.isWakeUpComingFromTouch() ? 1.5f : 1.0f;
    }

    @Override // com.android.systemui.statusbar.phone.KeyguardAffordanceHelper.Callback
    public boolean needsAntiFalsing() {
        return this.mBarState == 1;
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    protected float getPeekHeight() {
        int peekHeight;
        if (this.mNotificationStackScroller.getNotGoneChildCount() > 0) {
            peekHeight = this.mNotificationStackScroller.getPeekHeight();
        } else {
            peekHeight = this.mQsMinExpansionHeight;
        }
        return peekHeight;
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    protected boolean shouldUseDismissingAnimation() {
        return (this.mBarState == 0 || (this.mStatusBar.isKeyguardCurrentlySecure() && isTracking())) ? false : true;
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    protected boolean fullyExpandedClearAllVisible() {
        return this.mNotificationStackScroller.isFooterViewNotGone() && this.mNotificationStackScroller.isScrolledToBottom() && !this.mQsExpandImmediate;
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    protected boolean isClearAllVisible() {
        return this.mNotificationStackScroller.isFooterViewContentVisible();
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    protected int getClearAllHeight() {
        return this.mNotificationStackScroller.getFooterViewHeight();
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    protected boolean isTrackingBlocked() {
        return (this.mConflictingQsExpansionGesture && this.mQsExpanded) || this.mBlockingExpansionForCurrentTouch;
    }

    @Override // com.coloros.systemui.notification.base.PanelViewBase
    public boolean isQsExpanded() {
        return this.mQsExpanded;
    }

    public boolean isQsDetailShowing() {
        return this.mQs.isShowingDetail();
    }

    public void closeQsDetail() {
        this.mQs.closeDetail();
    }

    public boolean isLaunchTransitionFinished() {
        return this.mIsLaunchTransitionFinished;
    }

    public boolean isLaunchTransitionRunning() {
        return this.mIsLaunchTransitionRunning;
    }

    public void setLaunchTransitionEndRunnable(Runnable runnable) {
        this.mLaunchAnimationEndRunnable = runnable;
    }

    @Override // com.android.systemui.statusbar.PulseExpansionHandler.ExpansionCallback
    public void setEmptyDragAmount(float f) {
        this.mEmptyDragAmount = f * 0.2f;
        positionClockAndNotifications();
    }

    private void updateDozingVisibilities(boolean z) {
        this.mKeyguardBottomArea.setDozing(this.mDozing, z);
        if (this.mDozing || !z) {
            return;
        }
        animateKeyguardStatusBarIn(360L);
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    public boolean isDozing() {
        return this.mDozing;
    }

    public void showEmptyShadeView(boolean z) {
        this.mShowEmptyShadeView = z;
        updateEmptyShadeView();
    }

    private void updateEmptyShadeView() {
        this.mNotificationStackScroller.updateEmptyShadeView(this.mShowEmptyShadeView && !this.mQsExpanded);
    }

    public void setQsScrimEnabled(boolean z) {
        boolean z2 = this.mQsScrimEnabled != z;
        this.mQsScrimEnabled = z;
        if (z2) {
            updateQsState();
        }
    }

    public void setKeyguardUserSwitcher(KeyguardUserSwitcher keyguardUserSwitcher) {
        this.mKeyguardUserSwitcher = keyguardUserSwitcher;
    }

    public void onScreenTurningOn() {
        this.mMoveEvent = false;
        this.mShadeClickEvent = false;
        this.mKeyguardStatusView.dozeTimeTick();
    }

    @Override // com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout.OnEmptySpaceClickListener
    public void onEmptySpaceClicked(float f, float f2) {
        onEmptySpaceClick(f);
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    protected boolean onMiddleClicked() {
        int i = this.mBarState;
        if (i == 0) {
            post(this.mPostCollapseRunnable);
            return false;
        }
        if (i == 1) {
            if (shouldNotReopenPanelIfAnimOnDown()) {
                LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "Touching in the empty area when the panel is closing! Continue to close panel and ingnore the unlock hint anim!");
                post(this.mPostCollapseRunnable);
                return true;
            }
            if (!this.mDozingOnDown) {
                this.mLockscreenGestureLogger.write(188, 0, 0);
                startUnlockHintAnimation();
            }
            return true;
        }
        if (i == 2 && !this.mQsExpanded) {
            this.mShadeController.goToKeyguard();
            this.mShadeClickEvent = true;
        }
        return true;
    }

    @Override // android.view.ViewGroup, android.view.View
    public boolean dispatchTouchEvent(MotionEvent motionEvent) {
        if (LogUtil.sInternal) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "StatusBarEvent--dispatchTouchEvent--motionEvent: " + motionEvent);
        }
        if (this.mStatusBar.mState == 1 && !this.mDozingOnDown && !this.mQsExpanded && !isFullyCollapsed() && this.mPanelExpanded && !this.mNoticesClick && !this.mStatusBar.isBouncerShowing()) {
            this.mDoubleClickSleep.onTouchEvent(motionEvent);
        }
        return super.dispatchTouchEvent(motionEvent);
    }

    public void setmNoticesClick(boolean z) {
        this.mNoticesClick = z;
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
    }

    public float getCurrentPanelAlpha() {
        return this.mCurrentPanelAlpha;
    }

    public boolean setPanelAlpha(int i, boolean z) {
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "setPanelAlpha alpha:" + i + ",animate:" + z);
        if (this.mPanelAlpha == i) {
            return false;
        }
        this.mPanelAlpha = i;
        PropertyAnimator.setProperty(this, this.PANEL_ALPHA, i, i == 255 ? this.PANEL_ALPHA_IN_PROPERTIES : this.PANEL_ALPHA_OUT_PROPERTIES, z);
        return true;
    }

    public void setPanelAlphaInternal(float f) {
        this.mCurrentPanelAlpha = (int) f;
        setAlpha(f / 255.0f);
    }

    public void setPanelAlphaEndAction(Runnable runnable) {
        this.mPanelAlphaEndAction = runnable;
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
    }

    @Override // com.android.systemui.statusbar.policy.OnHeadsUpChangedListener
    public void onHeadsUpPinnedModeChanged(boolean z) {
        this.mNotificationStackScroller.setInHeadsUpPinnedMode(z);
        if (z) {
            this.mHeadsUpExistenceChangedRunnable.run();
            updateNotificationTranslucency();
        } else {
            setHeadsUpAnimatingAway(true);
            this.mNotificationStackScroller.runAfterAnimationFinished(this.mHeadsUpExistenceChangedRunnable);
        }
        updateGestureExclusionRect();
    }

    public void setHeadsUpAnimatingAway(boolean z) {
        this.mHeadsUpAnimatingAway = z;
        this.mNotificationStackScroller.setHeadsUpAnimatingAway(z);
    }

    @Override // com.android.systemui.statusbar.policy.OnHeadsUpChangedListener
    public void onHeadsUpPinned(NotificationEntry notificationEntry) {
        this.mNotificationStackScroller.generateHeadsUpAnimation(notificationEntry.getHeadsUpAnimationView(), true);
    }

    @Override // com.android.systemui.statusbar.policy.OnHeadsUpChangedListener
    public void onHeadsUpUnPinned(NotificationEntry notificationEntry) {
        if (isFullyCollapsed() && notificationEntry.isRowHeadsUp()) {
            this.mNotificationStackScroller.generateHeadsUpAnimation(notificationEntry.getHeadsUpAnimationView(), false);
            notificationEntry.setHeadsUpIsVisible();
        }
    }

    @Override // com.android.systemui.statusbar.policy.OnHeadsUpChangedListener
    public void onHeadsUpStateChanged(NotificationEntry notificationEntry, boolean z) {
        this.mNotificationStackScroller.generateHeadsUpAnimation(notificationEntry, z);
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    public void setHeadsUpManager(HeadsUpManagerPhone headsUpManagerPhone) {
        super.setHeadsUpManager(headsUpManagerPhone);
        this.mHeadsUpTouchHelper = new HeadsUpTouchHelper(headsUpManagerPhone, this.mNotificationStackScroller.getHeadsUpCallback(), this);
    }

    public void setTrackedHeadsUp(ExpandableNotificationRow expandableNotificationRow) {
        if (expandableNotificationRow != null) {
            notifyListenersTrackingHeadsUp(expandableNotificationRow);
            this.mExpandingFromHeadsUp = true;
        }
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    protected void onClosingFinished() {
        super.onClosingFinished();
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "onClosingFinished");
        resetHorizontalPanelPosition();
        setClosingWithAlphaFadeout(false);
    }

    private void setClosingWithAlphaFadeout(boolean z) {
        this.mClosingWithAlphaFadeOut = z;
        this.mNotificationStackScroller.forceNoOverlappingRendering(z);
    }

    protected void updateVerticalPanelPosition(float f) {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            resetHorizontalPanelPosition();
            return;
        }
        if (this.mNotificationStackScroller.getWidth() * 1.75f > getWidth()) {
            resetHorizontalPanelPosition();
            return;
        }
        float width = this.mPositionMinSideMargin + (this.mNotificationStackScroller.getWidth() / 2);
        float width2 = (getWidth() - this.mPositionMinSideMargin) - (this.mNotificationStackScroller.getWidth() / 2);
        if (Math.abs(f - (getWidth() / 2)) < this.mNotificationStackScroller.getWidth() / 4) {
            f = getWidth() / 2;
        }
        setHorizontalPanelTranslation(Math.min(width2, Math.max(width, f)) - (this.mNotificationStackScroller.getLeft() + (this.mNotificationStackScroller.getWidth() / 2)));
    }

    private void resetHorizontalPanelPosition() {
        setHorizontalPanelTranslation(0.0f);
    }

    protected void setHorizontalPanelTranslation(float f) {
        this.mNotificationStackScroller.setHorizontalPanelTranslation(f);
        this.mQsFrame.setTranslationX(f);
        int size = this.mVerticalTranslationListener.size();
        for (int i = 0; i < size; i++) {
            this.mVerticalTranslationListener.get(i).run();
        }
    }

    protected void updateExpandedHeight(float f) {
        if (this.mTracking) {
            this.mNotificationStackScroller.setExpandingVelocity(getCurrentExpandVelocity());
        }
        this.mNotificationStackScroller.setExpandedHeight(f);
        updateKeyguardBottomAreaAlpha();
        updateBigClockAlpha();
        updateStatusBarIcons();
    }

    public boolean isFullWidth() {
        return this.mIsFullWidth;
    }

    private void updateStatusBarIcons() {
        boolean z = (isPanelVisibleBecauseOfHeadsUp() || isFullWidth()) && getExpandedHeight() < getOpeningHeight();
        if (z && this.mNoVisibleNotifications && isOnKeyguard()) {
            z = false;
        }
        if (z != this.mShowIconsWhenExpanded) {
            this.mShowIconsWhenExpanded = z;
            this.mCommandQueue.recomputeDisableFlags(this.mDisplayId, false);
        }
    }

    private boolean isOnKeyguard() {
        return this.mBarState == 1;
    }

    public void setPanelScrimMinFraction(float f) {
        this.mBar.panelScrimMinFractionChanged(f);
    }

    public void clearNotificationEffects() {
        this.mStatusBar.clearNotificationEffects();
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    protected boolean isPanelVisibleBecauseOfHeadsUp() {
        return this.mHeadsUpManager.hasPinnedHeadsUp() || this.mHeadsUpAnimatingAway;
    }

    @Override // android.view.View
    public boolean hasOverlappingRendering() {
        return !this.mDozing;
    }

    public void launchCamera(boolean z, int i) {
        if (i == 1) {
            this.mLastCameraLaunchSource = KeyguardBottomAreaView.CAMERA_LAUNCH_SOURCE_POWER_DOUBLE_TAP;
        } else if (i == 0) {
            this.mLastCameraLaunchSource = KeyguardBottomAreaView.CAMERA_LAUNCH_SOURCE_WIGGLE;
        } else if (i == 2) {
            this.mLastCameraLaunchSource = KeyguardBottomAreaView.CAMERA_LAUNCH_SOURCE_LIFT_TRIGGER;
        } else {
            this.mLastCameraLaunchSource = KeyguardBottomAreaView.CAMERA_LAUNCH_SOURCE_AFFORDANCE;
        }
        if (isFullyCollapsed()) {
            z = false;
        } else {
            this.mLaunchingAffordance = true;
            setLaunchingAffordance(true);
        }
        this.mAffordanceHasPreview = this.mKeyguardBottomArea.getRightPreview() != null;
        this.mAffordanceHelper.launchAffordance(z, getLayoutDirection() == 1);
    }

    public void onAffordanceLaunchEnded() {
        this.mLaunchingAffordance = false;
        setLaunchingAffordance(false);
    }

    private void setLaunchingAffordance(boolean z) {
        getLeftIcon().setLaunchingAffordance(z);
        getRightIcon().setLaunchingAffordance(z);
        Consumer<Boolean> consumer = this.mAffordanceLaunchListener;
        if (consumer != null) {
            consumer.accept(Boolean.valueOf(z));
        }
    }

    public boolean isLaunchingAffordanceWithPreview() {
        return this.mLaunchingAffordance && this.mAffordanceHasPreview;
    }

    public boolean canCameraGestureBeLaunched(boolean z) {
        if (!this.mStatusBar.isCameraAllowedByAdmin()) {
            return false;
        }
        ResolveInfo resolveInfoResolveCameraIntent = this.mKeyguardBottomArea.resolveCameraIntent();
        String str = (resolveInfoResolveCameraIntent == null || resolveInfoResolveCameraIntent.activityInfo == null) ? null : resolveInfoResolveCameraIntent.activityInfo.packageName;
        if (str != null) {
            return (z || !isForegroundApp(str)) && !this.mAffordanceHelper.isSwipingInProgress();
        }
        return false;
    }

    private boolean isForegroundApp(String str) {
        List<ActivityManager.RunningTaskInfo> runningTasks = ((ActivityManager) getContext().getSystemService(ActivityManager.class)).getRunningTasks(1);
        return !runningTasks.isEmpty() && str.equals(runningTasks.get(0).topActivity.getPackageName());
    }

    private void setGroupManager(NotificationGroupManager notificationGroupManager) {
        this.mGroupManager = notificationGroupManager;
    }

    public boolean hideStatusBarIconsWhenExpanded() {
        if (this.mLaunchingNotification) {
            return this.mHideIconsDuringNotificationLaunch;
        }
        HeadsUpAppearanceController headsUpAppearanceController = this.mHeadsUpAppearanceController;
        if (headsUpAppearanceController == null || !headsUpAppearanceController.shouldBeVisible()) {
            return (isFullWidth() && this.mShowIconsWhenExpanded) ? false : true;
        }
        return false;
    }

    /* JADX INFO: renamed from: com.android.systemui.statusbar.phone.NotificationPanelView$20, reason: invalid class name */
    class AnonymousClass20 implements FragmentHostManager.FragmentListener {
        AnonymousClass20() {
        }

        /* JADX WARN: Multi-variable type inference failed */
        @Override // com.android.systemui.fragments.FragmentHostManager.FragmentListener
        public void onFragmentViewCreated(String str, Fragment fragment) {
            NotificationPanelView.this.mQs = (QS) fragment;
            NotificationPanelView.this.mQs.setPanelView(NotificationPanelView.this);
            NotificationPanelView.this.mQs.setExpandClickListener(NotificationPanelView.this);
            NotificationPanelView.this.mQs.setHeaderClickable(NotificationPanelView.this.mQsExpansionEnabled);
            NotificationPanelView.this.mQs.setKeyguardShowing(NotificationPanelView.this.mKeyguardShowing);
            NotificationPanelView.this.mQs.setOverscrolling(NotificationPanelView.this.mStackScrollerOverscrolling);
            NotificationPanelView.this.mQs.getView().addOnLayoutChangeListener(new View.OnLayoutChangeListener() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NotificationPanelView$20$jP90IiTs-Nr1j8P0KzzVfr82vYc
                @Override // android.view.View.OnLayoutChangeListener
                public final void onLayoutChange(View view, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
                    this.f$0.lambda$onFragmentViewCreated$0$NotificationPanelView$20(view, i, i2, i3, i4, i5, i6, i7, i8);
                }
            });
            NotificationPanelView.this.mNotificationStackScroller.setQsContainer((ViewGroup) NotificationPanelView.this.mQs.getView());
            if (NotificationPanelView.this.mQs instanceof QSFragment) {
                NotificationPanelView.this.mKeyguardStatusBar.setQSPanel(((QSFragment) NotificationPanelView.this.mQs).getQsPanel());
            }
            NotificationPanelView.this.updateQsExpansion();
        }

        public /* synthetic */ void lambda$onFragmentViewCreated$0$NotificationPanelView$20(View view, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
            if (i4 - i2 != i8 - i6) {
                NotificationPanelView.this.onQsHeightChanged();
            }
        }

        @Override // com.android.systemui.fragments.FragmentHostManager.FragmentListener
        public void onFragmentViewDestroyed(String str, Fragment fragment) {
            if (fragment == NotificationPanelView.this.mQs) {
                NotificationPanelView.this.mQs = null;
            }
        }
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    public void setTouchAndAnimationDisabled(boolean z) {
        super.setTouchAndAnimationDisabled(z);
        if (z && this.mAffordanceHelper.isSwipingInProgress() && !this.mIsLaunchTransitionRunning) {
            this.mAffordanceHelper.reset(false);
        }
        this.mNotificationStackScroller.setAnimationsEnabled(!z);
    }

    public void setDozing(boolean z, boolean z2, PointF pointF) {
        if (z == this.mDozing) {
            return;
        }
        this.mDozing = z;
        this.mNotificationStackScroller.setDark(this.mDozing, z2, pointF);
        this.mKeyguardBottomArea.setDozing(this.mDozing, z2);
        if (z) {
            this.mBottomAreaShadeAlphaAnimator.cancel();
        }
        int i = this.mBarState;
        if (i == 1 || i == 2) {
            updateDozingVisibilities(z2);
        }
        this.mStatusBarStateController.setDozeAmount(z ? 1.0f : 0.0f, z2);
    }

    @Override // com.android.systemui.plugins.statusbar.StatusBarStateController.StateListener
    public void onDozeAmountChanged(float f, float f2) {
        this.mInterpolatedDarkAmount = f2;
        this.mLinearDarkAmount = f;
        this.mKeyguardStatusView.setDarkAmount(this.mInterpolatedDarkAmount);
        this.mKeyguardBottomArea.setDarkAmount(this.mInterpolatedDarkAmount);
        positionClockAndNotifications();
    }

    public void setPulsing(boolean z) {
        this.mPulsing = z;
        DozeParameters dozeParameters = DozeParameters.getInstance(this.mContext);
        boolean z2 = !dozeParameters.getDisplayNeedsBlanking() && dozeParameters.getAlwaysOn();
        if (z2) {
            this.mAnimateNextPositionUpdate = true;
        }
        if (!this.mPulsing && !this.mDozing) {
            this.mAnimateNextPositionUpdate = false;
        }
        this.mNotificationStackScroller.setPulsing(z, z2);
        this.mKeyguardStatusView.setPulsing(z);
    }

    public void setAmbientIndicationBottomPadding(int i) {
        if (this.mAmbientIndicationBottomPadding != i) {
            this.mAmbientIndicationBottomPadding = i;
            this.mStatusBar.updateKeyguardMaxNotifications();
        }
    }

    public void dozeTimeTick() {
        this.mKeyguardBottomArea.dozeTimeTick();
        this.mKeyguardStatusView.dozeTimeTick();
        if (this.mInterpolatedDarkAmount > 0.0f) {
            positionClockAndNotifications();
        }
    }

    public void setStatusAccessibilityImportance(int i) {
        this.mKeyguardStatusView.setImportantForAccessibility(i);
    }

    public KeyguardBottomAreaView getKeyguardBottomAreaView() {
        return this.mKeyguardBottomArea;
    }

    public void setUserSetupComplete(boolean z) {
        this.mUserSetupComplete = z;
        this.mKeyguardBottomArea.setUserSetupComplete(z);
    }

    public void applyExpandAnimationParams(ActivityLaunchAnimator.ExpandAnimationParameters expandAnimationParameters) {
        this.mExpandOffset = expandAnimationParameters != null ? expandAnimationParameters.getTopChange() : 0.0f;
        updateQsExpansion();
        if (expandAnimationParameters != null) {
            boolean z = expandAnimationParameters.getProgress(14L, 100L) == 0.0f;
            if (z != this.mHideIconsDuringNotificationLaunch) {
                this.mHideIconsDuringNotificationLaunch = z;
                if (z) {
                    return;
                }
                this.mCommandQueue.recomputeDisableFlags(this.mDisplayId, true);
            }
        }
    }

    public void addTrackingHeadsUpListener(Consumer<ExpandableNotificationRow> consumer) {
        this.mTrackingHeadsUpListeners.add(consumer);
    }

    public void removeTrackingHeadsUpListener(Consumer<ExpandableNotificationRow> consumer) {
        this.mTrackingHeadsUpListeners.remove(consumer);
    }

    public void addVerticalTranslationListener(Runnable runnable) {
        this.mVerticalTranslationListener.add(runnable);
    }

    public void removeVerticalTranslationListener(Runnable runnable) {
        this.mVerticalTranslationListener.remove(runnable);
    }

    public void setHeadsUpAppearanceController(HeadsUpAppearanceController headsUpAppearanceController) {
        this.mHeadsUpAppearanceController = headsUpAppearanceController;
    }

    public void onBouncerPreHideAnimation() {
        setMotionAbortedInFocusMode(true);
        setKeyguardStatusViewVisibility(this.mBarState, true, false);
    }

    public void blockExpansionForCurrentTouch() {
        this.mBlockingExpansionForCurrentTouch = this.mTracking;
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        super.dump(fileDescriptor, printWriter, strArr);
        printWriter.println("    gestureExclusionRect: " + calculateGestureExclusionRect());
        KeyguardStatusBarView keyguardStatusBarView = this.mKeyguardStatusBar;
        if (keyguardStatusBarView != null) {
            keyguardStatusBarView.dump(fileDescriptor, printWriter, strArr);
        }
        KeyguardStatusView keyguardStatusView = this.mKeyguardStatusView;
        if (keyguardStatusView != null) {
            keyguardStatusView.dump(fileDescriptor, printWriter, strArr);
        }
    }

    public boolean hasActiveClearableNotifications() {
        return this.mNotificationStackScroller.hasActiveClearableNotifications(0);
    }

    @Override // com.android.systemui.statusbar.policy.ZenModeController.Callback
    public void onZenChanged(int i) {
        updateShowEmptyShadeView();
    }

    private void updateShowEmptyShadeView() {
        boolean z = false;
        if (!ColorOSFeatureOption.isColorOSStyle() && this.mBarState != 1 && this.mEntryManager.getNotificationData().getActiveNotifications().size() == 0) {
            z = true;
        }
        showEmptyShadeView(z);
    }

    public RemoteInputController.Delegate createRemoteInputDelegate() {
        return this.mNotificationStackScroller.createDelegate();
    }

    public void updateNotificationViews() {
        this.mNotificationStackScroller.updateSectionBoundaries();
        this.mNotificationStackScroller.updateSpeedBumpIndex();
        this.mNotificationStackScroller.updateFooter();
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mNotificationStackScroller.updateShelf();
        }
        updateShowEmptyShadeView();
        this.mNotificationStackScroller.updateIconAreaViews();
    }

    public void onUpdateRowStates() {
        this.mNotificationStackScroller.onUpdateRowStates();
    }

    public boolean hasPulsingNotifications() {
        return this.mNotificationStackScroller.hasPulsingNotifications();
    }

    public boolean isFullyDark() {
        return this.mNotificationStackScroller.isFullyDark();
    }

    public ActivatableNotificationView getActivatedChild() {
        return this.mNotificationStackScroller.getActivatedChild();
    }

    public void setActivatedChild(ActivatableNotificationView activatableNotificationView) {
        this.mNotificationStackScroller.setActivatedChild(activatableNotificationView);
    }

    public void runAfterAnimationFinished(Runnable runnable) {
        this.mNotificationStackScroller.runAfterAnimationFinished(runnable);
    }

    public void setScrollingEnabled(boolean z) {
        this.mNotificationStackScroller.setScrollingEnabled(z);
    }

    public void initDependencies(StatusBar statusBar, NotificationGroupManager notificationGroupManager, NotificationShelf notificationShelf, HeadsUpManagerPhone headsUpManagerPhone, NotificationIconAreaController notificationIconAreaController, ScrimController scrimController) {
        setStatusBar(statusBar);
        setGroupManager(this.mGroupManager);
        this.mNotificationStackScroller.setNotificationPanel(this);
        this.mNotificationStackScroller.setIconAreaController(notificationIconAreaController);
        this.mNotificationStackScroller.setStatusBar(statusBar);
        this.mNotificationStackScroller.setGroupManager(notificationGroupManager);
        this.mNotificationStackScroller.setHeadsUpManager(headsUpManagerPhone);
        this.mNotificationStackScroller.setShelf(notificationShelf);
        this.mNotificationStackScroller.setScrimController(scrimController);
        updateShowEmptyShadeView();
    }

    public void showTransientIndication(int i) {
        this.mKeyguardIndicationController.showTransientIndication(i);
    }

    @Override // com.android.systemui.statusbar.notification.DynamicPrivacyController.Listener
    public void onDynamicPrivacyChanged() {
        this.mAnimateNextPositionUpdate = !KeyguardUpdateMonitor.getInstance(this.mContext).getKeyguardUpdateMonitorExt().isDragDownToLock();
        KeyguardUpdateMonitor.getInstance(this.mContext).getKeyguardUpdateMonitorExt().clearDragDownState();
    }

    public NotificationPanelViewExt getNotificationPanelViewExt() {
        NotificationPanelViewExt notificationPanelViewExt = this.mNotificationPanelViewExt;
        if (notificationPanelViewExt != null) {
            return notificationPanelViewExt;
        }
        this.mNotificationPanelViewExt = (NotificationPanelViewExt) NotificationCenterManager.getInstance().getExt(NotificationPanelViewExt.class);
        return this.mNotificationPanelViewExt;
    }

    private void initKeyguardViews() {
        if (ColorOSFeatureOption.isColorOSStyle() && this.mStatusBar.getStatusBarWindow() != null) {
            this.mBackDropView = (BackDropView) this.mStatusBar.getStatusBarWindow().findViewById(R.id.backdrop);
            this.mKeyguardEngineContainer = (KeyguardEngineContainer) this.mStatusBar.getStatusBarWindow().findViewById(R.id.keyguard_plugin_container);
            this.mKeyguardSliderLayout = (KeyguardSliderLayout) this.mStatusBar.getStatusBarWindow().findViewById(R.id.keyguard_slider_layout);
            KeyguardSliderLayout keyguardSliderLayout = this.mKeyguardSliderLayout;
            if (keyguardSliderLayout != null) {
                keyguardSliderLayout.setOnEmptySpaceClickListener(this);
            }
        }
    }

    private void updateKeyguardSliderAndEngineViewsAlpha(float f) {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            if (isOnKeyguard() || this.mBarState == 2) {
                KeyguardSliderLayout keyguardSliderLayout = this.mKeyguardSliderLayout;
                if (keyguardSliderLayout != null) {
                    keyguardSliderLayout.setLayoutAlpha(f);
                }
                KeyguardEngineContainer keyguardEngineContainer = this.mKeyguardEngineContainer;
                if (keyguardEngineContainer != null) {
                    keyguardEngineContainer.setProcessY(f);
                }
            }
        }
    }

    private void setQsExpandedForKeyguardViews(boolean z) {
        KeyguardSliderLayout keyguardSliderLayout = this.mKeyguardSliderLayout;
        if (keyguardSliderLayout != null) {
            keyguardSliderLayout.setQsExpanded(z);
        }
        KeyguardEngineContainer keyguardEngineContainer = this.mKeyguardEngineContainer;
        if (keyguardEngineContainer != null) {
            keyguardEngineContainer.setQsExpanded(z);
        }
    }

    private boolean dispatchKeyguardEngineTouchEvent(MotionEvent motionEvent) {
        KeyguardEngineContainer keyguardEngineContainer;
        return (!ColorOSFeatureOption.isColorOSStyle() || (keyguardEngineContainer = this.mKeyguardEngineContainer) == null || keyguardEngineContainer.getVisibility() != 0 || this.mDozing || this.mPulsing || this.mInitialTouchY < ((float) this.mStatusBarMinHeight) || this.mQsTracking || isQsExpanded() || !this.mKeyguardEngineContainer.allowInterceptTouch()) ? false : true;
    }

    @Override // com.android.systemui.statusbar.phone.PanelView
    public boolean isEnterPictorialSlidePage() {
        KeyguardSliderLayout keyguardSliderLayout = this.mKeyguardSliderLayout;
        return keyguardSliderLayout != null && keyguardSliderLayout.isEnterPictorialSlidePage();
    }

    public void expandWithoutQsNoAnimator() {
        if (isQsExpanded()) {
            flingSettings(0.0f, 1);
        } else {
            expand(false);
        }
    }

    public void setKeyguardFlingListener(KeyguardFlingDetector.OnKeyguardFlingListener onKeyguardFlingListener) {
        KeyguardFlingDetector keyguardFlingDetector = this.mKeyguardFlingDetector;
        if (keyguardFlingDetector != null) {
            keyguardFlingDetector.setOnKeyguardFlingListener(onKeyguardFlingListener);
        }
    }

    public void showNotificationIndication() {
        if (this.mNotificationIndication == null) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Notification Indication is null");
            return;
        }
        KeyguardClockSwitch keyguardClockSwitch = this.mKeyguardClockSwitch;
        if (keyguardClockSwitch != null) {
            keyguardClockSwitch.setExtraTextVisibility(4);
        }
        this.mNotificationIndication.switchIndication(R.string.notification_tap_again);
    }

    public void hideNotificationIndication() {
        KeyguardIndicationTextView keyguardIndicationTextView = this.mNotificationIndication;
        if (keyguardIndicationTextView == null) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Notification Indication is null");
            return;
        }
        keyguardIndicationTextView.switchIndication((CharSequence) null);
        KeyguardClockSwitch keyguardClockSwitch = this.mKeyguardClockSwitch;
        if (keyguardClockSwitch != null) {
            keyguardClockSwitch.setExtraTextVisibility(0);
        }
    }

    public float getQsExpansionHeight() {
        return this.mQsExpansionHeight;
    }

    public boolean getQsFullyExpanded() {
        return this.mQsFullyExpanded;
    }

    public boolean getCameraExpanded() {
        return this.mBottomCameraExpanded;
    }

    public void setBottomAreaExpansionListener(BottomAreaExpansionListener bottomAreaExpansionListener) {
        this.mBottomAreaExpansionListener = bottomAreaExpansionListener;
    }

    public void updateKeyguardStatusViewVisibility() {
        if (this.mKeyguardMonitor == null || this.mKeyguardStatusView == null) {
            return;
        }
        boolean zIsKeyguardFadingAway = this.mKeyguardMonitor.isKeyguardFadingAway();
        if (this.mBarState != 1) {
            this.mKeyguardStatusView.setVisibility(8);
            return;
        }
        if (zIsKeyguardFadingAway) {
            this.mKeyguardStatusView.setVisibility(4);
            return;
        }
        this.mKeyguardStatusView.setVisibility(0);
        if (KeyguardUtils.isFloatEqual(this.mKeyguardStatusView.getAlpha(), 1.0f)) {
            return;
        }
        if (this.mKeyguardStatusViewAnimating) {
            this.mKeyguardStatusView.animate().cancel();
            this.mKeyguardStatusViewAnimating = false;
        }
        setExpandedFraction(1.0f);
        positionClockAndNotifications();
    }

    public void setQsExpandImmediate(boolean z) {
        this.mQsExpandImmediate = z;
    }

    public void setStackScrollerShouldShowShelfOnly(boolean z) {
        NotificationStackScrollLayout notificationStackScrollLayout = this.mNotificationStackScroller;
        if (notificationStackScrollLayout != null) {
            notificationStackScrollLayout.setShouldShowShelfOnly(z);
        }
    }

    public boolean isQsCustomizing() {
        QS qs = this.mQs;
        return qs != null && qs.isCustomizing();
    }
}
