package com.android.systemui.statusbar.notification.stack;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.TimeAnimator;
import android.animation.ValueAnimator;
import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Point;
import android.graphics.PointF;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.os.ServiceManager;
import android.provider.Settings;
import android.service.notification.StatusBarNotification;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.MathUtils;
import android.util.Pair;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.AnimationUtils;
import android.view.animation.Interpolator;
import android.widget.OverScroller;
import android.widget.ScrollView;
import androidx.core.view.MotionEventCompat;
import com.android.internal.annotations.VisibleForTesting;
import com.android.internal.graphics.ColorUtils;
import com.android.internal.logging.MetricsLogger;
import com.android.internal.statusbar.IStatusBarService;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.settingslib.Utils;
import com.android.systemui.Dependency;
import com.android.systemui.Dumpable;
import com.android.systemui.ExpandHelper;
import com.android.systemui.Interpolators;
import com.android.systemui.R;
import com.android.systemui.classifier.FalsingManagerFactory;
import com.android.systemui.colorextraction.SysuiColorExtractor;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.plugins.FalsingManager;
import com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin;
import com.android.systemui.plugins.statusbar.NotificationSwipeActionHelper;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.statusbar.AmbientPulseManager;
import com.android.systemui.statusbar.DragDownHelper;
import com.android.systemui.statusbar.EmptyShadeView;
import com.android.systemui.statusbar.NotificationLockscreenUserManager;
import com.android.systemui.statusbar.NotificationRemoteInputManager;
import com.android.systemui.statusbar.NotificationShelf;
import com.android.systemui.statusbar.RemoteInputController;
import com.android.systemui.statusbar.SysuiStatusBarStateController;
import com.android.systemui.statusbar.notification.ActivityLaunchAnimator;
import com.android.systemui.statusbar.notification.DynamicPrivacyController;
import com.android.systemui.statusbar.notification.NotificationEntryListener;
import com.android.systemui.statusbar.notification.NotificationEntryManager;
import com.android.systemui.statusbar.notification.NotificationUtils;
import com.android.systemui.statusbar.notification.VisibilityLocationProvider;
import com.android.systemui.statusbar.notification.VisualStabilityManager;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.android.systemui.statusbar.notification.logging.NotificationLogger;
import com.android.systemui.statusbar.notification.row.ActivatableNotificationView;
import com.android.systemui.statusbar.notification.row.ExpandableNotificationRow;
import com.android.systemui.statusbar.notification.row.ExpandableView;
import com.android.systemui.statusbar.notification.row.FooterView;
import com.android.systemui.statusbar.notification.row.NotificationBlockingHelperManager;
import com.android.systemui.statusbar.notification.row.NotificationGuts;
import com.android.systemui.statusbar.notification.row.NotificationGutsManager;
import com.android.systemui.statusbar.notification.row.NotificationSnooze;
import com.android.systemui.statusbar.notification.row.StackScrollerDecorView;
import com.android.systemui.statusbar.phone.DozeParameters;
import com.android.systemui.statusbar.phone.HeadsUpAppearanceController;
import com.android.systemui.statusbar.phone.HeadsUpManagerPhone;
import com.android.systemui.statusbar.phone.HeadsUpTouchHelper;
import com.android.systemui.statusbar.phone.LockscreenGestureLogger;
import com.android.systemui.statusbar.phone.NotificationGroupManager;
import com.android.systemui.statusbar.phone.NotificationIconAreaController;
import com.android.systemui.statusbar.phone.NotificationPanelView;
import com.android.systemui.statusbar.phone.NotificationsQuickSettingsContainer;
import com.android.systemui.statusbar.phone.ScrimController;
import com.android.systemui.statusbar.phone.ShadeController;
import com.android.systemui.statusbar.phone.StatusBar;
import com.android.systemui.statusbar.phone.StatusBarNotificationPresenter;
import com.android.systemui.statusbar.policy.ConfigurationController;
import com.android.systemui.statusbar.policy.HeadsUpUtil;
import com.android.systemui.statusbar.policy.ScrollAdapter;
import com.android.systemui.tuner.TunerService;
import com.android.systemui.util.Assert;
import com.android.systemui.util.InjectionInflationController;
import com.color.support.util.ColorDarkModeUtil;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.focusmode.FocusUtils;
import com.coloros.systemui.common.receiver.IReceiverListener;
import com.coloros.systemui.common.receiver.ThemeReceiver;
import com.coloros.systemui.navbar.NavigationBarStatisticUtil;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.base.NotificationStackScrollLayoutBase;
import com.coloros.systemui.notification.extend.NotificationPanelViewExt;
import com.coloros.systemui.notification.extend.NotificationStackScrollLayoutExt;
import com.coloros.systemui.notification.helper.ColorNotificationSwipeHelper;
import com.coloros.systemui.notification.helper.NotificationCenterHelper;
import com.coloros.systemui.notification.smallApp.SmallApp;
import com.coloros.systemui.notification.util.NotificationStatisticUtil;
import com.coloros.systemui.notification.util.NotificationUtil;
import com.coloros.systemui.notification.view.NotificationDelete;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;
import javax.inject.Inject;
import javax.inject.Named;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationStackScrollLayout extends NotificationStackScrollLayoutBase implements ScrollAdapter, NotificationListContainer, ConfigurationController.ConfigurationListener, Dumpable, DynamicPrivacyController.Listener, IReceiverListener {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    public static final float BACKGROUND_ALPHA_DIMMED = 0.7f;
    private static final boolean DEBUG = false;
    private static final int DISTANCE_BETWEEN_ADJACENT_SECTIONS_PX = 1;
    private static final int INVALID_POINTER = -1;
    static final int NUM_SECTIONS = 2;
    public static final int ROWS_ALL = 0;
    public static final int ROWS_GENTLE = 2;
    public static final int ROWS_HIGH_PRIORITY = 1;
    private static final float RUBBER_BAND_FACTOR_AFTER_EXPAND = 0.15f;
    private static final float RUBBER_BAND_FACTOR_NORMAL = 0.35f;
    private static final float RUBBER_BAND_FACTOR_ON_PANEL_EXPAND = 0.21f;
    private static final String TAG = "StackScroller";
    private boolean mActivateNeedsAnimation;
    private int mActivePointerId;
    private ArrayList<View> mAddedHeadsUpChildren;
    private final boolean mAllowLongPress;
    private boolean mAlwaysRoundBothCorners;
    private final AmbientPulseManager mAmbientPulseManager;
    private final AmbientState mAmbientState;
    private boolean mAnimateBottomOnLayout;
    private boolean mAnimateNextBackgroundBottom;
    private boolean mAnimateNextBackgroundTop;
    private boolean mAnimateNextSectionBoundsChange;
    private ArrayList<AnimationEvent> mAnimationEvents;
    private HashSet<Runnable> mAnimationFinishedRunnables;
    private boolean mAnimationRunning;
    private boolean mAnimationsEnabled;
    private int mAntiBurnInOffsetX;
    private final Rect mBackgroundAnimationRect;
    private int mBackgroundPadding;
    private final Paint mBackgroundPaint;
    private ViewTreeObserver.OnPreDrawListener mBackgroundUpdater;
    private float mBackgroundXFactor;
    private boolean mBackwardScrollable;
    private final IStatusBarService mBarService;
    private int mBgColor;
    private int mBottomInset;
    private int mBottomMargin;
    private int mCachedBackgroundColor;
    private boolean mChangePositionInProgress;
    boolean mCheckForLeavebehind;
    private boolean mChildTransferInProgress;
    private ArrayList<ExpandableView> mChildrenChangingPositions;
    private HashSet<ExpandableView> mChildrenToAddAnimated;
    private ArrayList<ExpandableView> mChildrenToRemoveAnimated;
    private boolean mChildrenUpdateRequested;
    private ViewTreeObserver.OnPreDrawListener mChildrenUpdater;
    protected boolean mClearAllEnabled;
    private HashSet<ExpandableView> mClearTransientViewsWhenFinished;
    private final Rect mClipRect;
    private int mCollapsedSize;
    private final SysuiColorExtractor mColorExtractor;
    private int mContentHeight;
    private boolean mContinuousBackgroundUpdate;
    private boolean mContinuousShadowUpdate;
    private float mCorner;
    private int mCornerRadius;
    private int mCurrentStackHeight;
    private int mDarkAnimationOriginIndex;
    private boolean mDarkNeedsAnimation;
    private Interpolator mDarkXInterpolator;
    private Paint mDebugPaint;
    private float mDimAmount;
    private ValueAnimator mDimAnimator;
    private final Animator.AnimatorListener mDimEndListener;
    private ValueAnimator.AnimatorUpdateListener mDimUpdateListener;
    private boolean mDimmedNeedsAnimation;
    private boolean mDisallowDismissInThisMotion;
    private boolean mDisallowScrollingInThisMotion;
    private boolean mDismissAllInProgress;
    private boolean mDismissRtl;
    private final DisplayMetrics mDisplayMetrics;
    private boolean mDontClampNextScroll;
    private boolean mDontReportNextOverScroll;
    private int mDownX;
    private final DragDownHelper.DragDownCallback mDragDownCallback;
    protected EmptyShadeView mEmptyShadeView;
    private final NotificationEntryManager mEntryManager;
    private boolean mEverythingNeedsAnimation;
    private ExpandHelper mExpandHelper;
    private ExpandHelper.Callback mExpandHelperCallback;
    private ExpandableView mExpandedGroupView;
    private float mExpandedHeight;
    private ArrayList<BiConsumer<Float, Float>> mExpandedHeightListeners;
    private boolean mExpandedInThisMotion;
    private boolean mExpandingNotification;
    private boolean mFadeNotificationsOnDismiss;
    private FalsingManager mFalsingManager;
    private Runnable mFinishScrollingCallback;
    protected FooterView mFooterView;
    private boolean mForceNoOverlappingRendering;
    private View mForcedScroll;
    private boolean mForwardScrollable;
    private HashSet<View> mFromMoreCardAdditions;
    private boolean mGenerateChildOrderChangedEvent;
    private long mGoToFullShadeDelay;
    private boolean mGoToFullShadeNeedsAnimation;
    private boolean mGroupExpandedForMeasure;
    private NotificationGroupManager mGroupManager;
    private boolean mHeadsUpAnimatingAway;
    private HeadsUpAppearanceController mHeadsUpAppearanceController;
    private final HeadsUpTouchHelper.Callback mHeadsUpCallback;
    private HashSet<Pair<ExpandableNotificationRow, Boolean>> mHeadsUpChangeAnimations;
    private boolean mHeadsUpGoingAwayAnimationsAllowed;
    private int mHeadsUpInset;
    private HeadsUpManagerPhone mHeadsUpManager;
    private boolean mHideSensitiveNeedsAnimation;
    private boolean mHighPriorityBeforeSpeedBump;
    private float mHorizontalPanelTranslation;
    private NotificationIconAreaController mIconAreaController;
    private boolean mInHeadsUpPinnedMode;
    private int mIncreasedPaddingBetweenElements;
    private float mInitialTouchX;
    private float mInitialTouchY;
    private float mInterpolatedDarkAmount;
    private int mIntrinsicContentHeight;
    private int mIntrinsicPadding;
    private boolean mIsBeingDragged;
    private boolean mIsClipped;
    private boolean mIsExpanded;
    private boolean mIsExpansionChanging;
    private boolean mIsScrollerBoundSet;
    private int mLastMotionY;
    private int mLastScrollerY;
    private ActivatableNotificationView mLastVisibleView;
    private float mLinearDarkAmount;
    private NotificationLogger.OnChildLocationsChangedListener mListener;
    private final LockscreenGestureLogger mLockscreenGestureLogger;
    private final NotificationLockscreenUserManager mLockscreenUserManager;
    private ExpandableNotificationRow.LongPressListener mLongPressListener;
    private int mMaxDisplayedNotifications;
    private int mMaxLayoutHeight;
    private float mMaxOverScroll;
    private int mMaxScrollAfterExpand;
    private int mMaxTopPadding;
    private int mMaximumVelocity;

    @VisibleForTesting
    protected final NotificationMenuRowPlugin.OnMenuEventListener mMenuEventListener;

    @VisibleForTesting
    protected final MetricsLogger mMetricsLogger;
    private int mMinInteractionHeight;
    private float mMinTopOverScrollToEscape;
    private int mMinimumVelocity;
    private boolean mNeedViewResizeAnimation;
    private boolean mNeedsAnimation;
    private boolean mNoAmbient;
    private final NotificationSwipeHelper.NotificationCallback mNotificationCallback;
    private final NotificationGutsManager mNotificationGutsManager;
    private NotificationPanelView mNotificationPanel;
    private OnEmptySpaceClickListener mOnEmptySpaceClickListener;
    private final NotificationGroupManager.OnGroupChangeListener mOnGroupChangeListener;
    private ExpandableView.OnHeightChangedListener mOnHeightChangedListener;
    private boolean mOnlyScrollingInThisMotion;
    private final ViewOutlineProvider mOutlineProvider;
    protected float mOutlineRadius;
    private float mOverScrolledBottomPixels;
    private float mOverScrolledTopPixels;
    private int mOverflingDistance;
    private OnOverscrollTopChangedListener mOverscrollTopChangedListener;
    private int mOwnScrollY;
    private int mPaddingBetweenElements;
    private Paint mPaint;
    private boolean mPanelTracking;
    private Path mPath;
    private Path mPathOp;
    private boolean mPulsing;
    protected ViewGroup mQsContainer;
    private boolean mQsExpanded;
    private float mQsExpansionFraction;
    private Runnable mReclamp;
    private Runnable mReflingAndAnimateScroll;
    private final NotificationRemoteInputManager mRemoteInputManager;
    private Rect mRequestedClipBounds;
    private final NotificationRoundnessManager mRoundnessManager;
    private ViewTreeObserver.OnPreDrawListener mRunningAnimationUpdater;
    private ScrimController mScrimController;
    private View mScrollAnchorView;
    private int mScrollAnchorViewY;
    private boolean mScrollable;
    private boolean mScrolledToTopOnFirstDown;
    private OverScroller mScroller;
    protected boolean mScrollingEnabled;
    private NotificationSection[] mSections;
    private final NotificationSectionsManager mSectionsManager;
    private final ShadeController mShadeController;
    private ViewTreeObserver.OnPreDrawListener mShadowUpdater;
    private NotificationShelf mShelf;
    private final boolean mShouldDrawNotificationBackground;
    private boolean mShouldShowShelfOnly;
    private int mSidePaddings;
    private PorterDuffXfermode mSrcMode;
    protected final StackScrollAlgorithm mStackScrollAlgorithm;
    private float mStackTranslation;
    private final StackStateAnimator mStateAnimator;
    private final StatusBarStateController.StateListener mStateListener;
    private StatusBar mStatusBar;
    private int mStatusBarHeight;
    private int mStatusBarState;
    private final NotificationSwipeHelper mSwipeHelper;
    private ArrayList<View> mSwipedOutViews;
    private boolean mSwipingInProgress;
    private int[] mTempInt2;
    private final ArrayList<Pair<ExpandableNotificationRow, Boolean>> mTmpList;
    private final Rect mTmpRect;
    private ArrayList<ExpandableView> mTmpSortedChildren;
    private int mTopPadding;
    private boolean mTopPaddingNeedsAnimation;
    private float mTopPaddingOverflow;
    private boolean mTouchIsClick;
    private int mTouchSlop;
    private boolean mTrackingHeadsUp;
    private boolean mUsingLightTheme;
    private VelocityTracker mVelocityTracker;
    private Comparator<ExpandableView> mViewPositionComparator;
    private final VisualStabilityManager mVisualStabilityManager;

    public interface OnEmptySpaceClickListener {
        void onEmptySpaceClicked(float f, float f2);
    }

    public interface OnOverscrollTopChangedListener {
        void flingTopOverscroll(float f, boolean z);

        void onOverscrollTopChanged(float f, boolean z);
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface SelectedRows {
    }

    @Override // com.android.systemui.statusbar.policy.ScrollAdapter
    public View getHostView() {
        return this;
    }

    @Override // com.android.systemui.statusbar.notification.stack.NotificationListContainer
    public ViewGroup getViewParentForNotification(NotificationEntry notificationEntry) {
        return this;
    }

    @Override // android.view.ViewGroup
    public boolean shouldDelayChildPressedState() {
        return true;
    }

    public /* synthetic */ boolean lambda$new$0$NotificationStackScrollLayout() {
        updateBackground();
        return true;
    }

    @Inject
    public NotificationStackScrollLayout(@Named(InjectionInflationController.VIEW_CONTEXT) Context context, AttributeSet attributeSet, @Named(Dependency.ALLOW_NOTIFICATION_LONG_PRESS_NAME) boolean z, NotificationRoundnessManager notificationRoundnessManager, AmbientPulseManager ambientPulseManager, DynamicPrivacyController dynamicPrivacyController, ConfigurationController configurationController, ActivityStarter activityStarter, StatusBarStateController statusBarStateController) {
        super(context, attributeSet, 0, 0);
        this.mCurrentStackHeight = Integer.MAX_VALUE;
        this.mBackgroundPaint = new Paint();
        this.mActivePointerId = -1;
        this.mBottomInset = 0;
        this.mChildrenToAddAnimated = new HashSet<>();
        this.mAddedHeadsUpChildren = new ArrayList<>();
        this.mChildrenToRemoveAnimated = new ArrayList<>();
        this.mChildrenChangingPositions = new ArrayList<>();
        this.mFromMoreCardAdditions = new HashSet<>();
        this.mAnimationEvents = new ArrayList<>();
        this.mSwipedOutViews = new ArrayList<>();
        this.mStateAnimator = new StackStateAnimator(this);
        this.mIsExpanded = true;
        this.mChildrenUpdater = new ViewTreeObserver.OnPreDrawListener() { // from class: com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout.1
            @Override // android.view.ViewTreeObserver.OnPreDrawListener
            public boolean onPreDraw() {
                NotificationStackScrollLayout.this.updateForcedScroll();
                NotificationStackScrollLayout.this.updateChildren();
                NotificationStackScrollLayout.this.mChildrenUpdateRequested = false;
                NotificationStackScrollLayout.this.getViewTreeObserver().removeOnPreDrawListener(this);
                return true;
            }
        };
        this.mTempInt2 = new int[2];
        this.mAnimationFinishedRunnables = new HashSet<>();
        this.mClearTransientViewsWhenFinished = new HashSet<>();
        this.mHeadsUpChangeAnimations = new HashSet<>();
        this.mTmpList = new ArrayList<>();
        this.mRunningAnimationUpdater = new ViewTreeObserver.OnPreDrawListener() { // from class: com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout.2
            @Override // android.view.ViewTreeObserver.OnPreDrawListener
            public boolean onPreDraw() {
                NotificationStackScrollLayout.this.onPreDrawDuringAnimation();
                return true;
            }
        };
        this.mSections = new NotificationSection[2];
        this.mTmpSortedChildren = new ArrayList<>();
        this.mDimEndListener = new AnimatorListenerAdapter() { // from class: com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout.3
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                NotificationStackScrollLayout.this.mDimAnimator = null;
            }
        };
        this.mDimUpdateListener = new ValueAnimator.AnimatorUpdateListener() { // from class: com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout.4
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                NotificationStackScrollLayout.this.setDimAmount(((Float) valueAnimator.getAnimatedValue()).floatValue());
            }
        };
        this.mShadowUpdater = new ViewTreeObserver.OnPreDrawListener() { // from class: com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout.5
            @Override // android.view.ViewTreeObserver.OnPreDrawListener
            public boolean onPreDraw() {
                NotificationStackScrollLayout.this.updateViewShadows();
                return true;
            }
        };
        this.mBackgroundUpdater = new ViewTreeObserver.OnPreDrawListener() { // from class: com.android.systemui.statusbar.notification.stack.-$$Lambda$NotificationStackScrollLayout$Q8bA-VckgKDEBbXIsfAy3cWAYiM
            @Override // android.view.ViewTreeObserver.OnPreDrawListener
            public final boolean onPreDraw() {
                return this.f$0.lambda$new$0$NotificationStackScrollLayout();
            }
        };
        this.mViewPositionComparator = new Comparator<ExpandableView>() { // from class: com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout.6
            @Override // java.util.Comparator
            public int compare(ExpandableView expandableView, ExpandableView expandableView2) {
                float translationY = expandableView.getTranslationY() + expandableView.getActualHeight();
                float translationY2 = expandableView2.getTranslationY() + expandableView2.getActualHeight();
                if (translationY < translationY2) {
                    return -1;
                }
                return translationY > translationY2 ? 1 : 0;
            }
        };
        this.mOutlineProvider = new ViewOutlineProvider() { // from class: com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout.7
            @Override // android.view.ViewOutlineProvider
            public void getOutline(View view, Outline outline) {
                if (NotificationStackScrollLayout.this.mAmbientState.isDarkAtAll()) {
                    outline.setRoundRect(NotificationStackScrollLayout.this.mBackgroundAnimationRect, MathUtils.lerp(NotificationStackScrollLayout.this.mCornerRadius / 2.0f, NotificationStackScrollLayout.this.mCornerRadius, NotificationStackScrollLayout.this.mDarkXInterpolator.getInterpolation((1.0f - NotificationStackScrollLayout.this.mLinearDarkAmount) * NotificationStackScrollLayout.this.mBackgroundXFactor)));
                } else {
                    ViewOutlineProvider.BACKGROUND.getOutline(view, outline);
                }
            }
        };
        this.mSrcMode = new PorterDuffXfermode(PorterDuff.Mode.SRC);
        this.mInterpolatedDarkAmount = 0.0f;
        this.mLinearDarkAmount = 0.0f;
        this.mBackgroundXFactor = 1.0f;
        this.mMaxDisplayedNotifications = -1;
        this.mClipRect = new Rect();
        this.mHeadsUpGoingAwayAnimationsAllowed = true;
        this.mReflingAndAnimateScroll = new Runnable() { // from class: com.android.systemui.statusbar.notification.stack.-$$Lambda$NotificationStackScrollLayout$Dpz6Zg1EwqGyFLQ68KdTUD2Xa-g
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$new$1$NotificationStackScrollLayout();
            }
        };
        this.mBackgroundAnimationRect = new Rect();
        this.mExpandedHeightListeners = new ArrayList<>();
        this.mLockscreenUserManager = (NotificationLockscreenUserManager) Dependency.get(NotificationLockscreenUserManager.class);
        this.mTmpRect = new Rect();
        this.mEntryManager = (NotificationEntryManager) Dependency.get(NotificationEntryManager.class);
        this.mBarService = IStatusBarService.Stub.asInterface(ServiceManager.getService(SmallApp.SHOW_ICON));
        this.mMetricsLogger = (MetricsLogger) Dependency.get(MetricsLogger.class);
        this.mRemoteInputManager = (NotificationRemoteInputManager) Dependency.get(NotificationRemoteInputManager.class);
        this.mColorExtractor = (SysuiColorExtractor) Dependency.get(SysuiColorExtractor.class);
        this.mDisplayMetrics = (DisplayMetrics) Dependency.get(DisplayMetrics.class);
        this.mLockscreenGestureLogger = (LockscreenGestureLogger) Dependency.get(LockscreenGestureLogger.class);
        this.mVisualStabilityManager = (VisualStabilityManager) Dependency.get(VisualStabilityManager.class);
        this.mDarkXInterpolator = Interpolators.FAST_OUT_SLOW_IN;
        this.mShadeController = (ShadeController) Dependency.get(ShadeController.class);
        this.mNotificationGutsManager = (NotificationGutsManager) Dependency.get(NotificationGutsManager.class);
        this.mReclamp = new Runnable() { // from class: com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout.10
            @Override // java.lang.Runnable
            public void run() {
                NotificationStackScrollLayout.this.mScroller.startScroll(NotificationStackScrollLayout.this.mScrollX, NotificationStackScrollLayout.this.mOwnScrollY, 0, NotificationStackScrollLayout.this.getScrollRange() - NotificationStackScrollLayout.this.mOwnScrollY);
                NotificationStackScrollLayout.this.mDontReportNextOverScroll = true;
                NotificationStackScrollLayout.this.mDontClampNextScroll = true;
                NotificationStackScrollLayout.this.lambda$new$1$NotificationStackScrollLayout();
            }
        };
        this.mStateListener = new StatusBarStateController.StateListener() { // from class: com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout.11
            @Override // com.android.systemui.plugins.statusbar.StatusBarStateController.StateListener
            public void onStatePreChange(int i, int i2) {
                if (i == 2 && i2 == 1) {
                    NotificationStackScrollLayout.this.requestAnimateEverything();
                }
            }

            @Override // com.android.systemui.plugins.statusbar.StatusBarStateController.StateListener
            public void onStateChanged(int i) {
                if (ColorOSFeatureOption.isColorOSStyle()) {
                    NotificationStackScrollLayout.this.setChildrenForceLayout(i);
                }
                NotificationStackScrollLayout.this.setStatusBarState(i);
            }

            @Override // com.android.systemui.plugins.statusbar.StatusBarStateController.StateListener
            public void onStatePostChange() {
                NotificationStackScrollLayout.this.onStatePostChange();
            }
        };
        this.mMenuEventListener = new NotificationMenuRowPlugin.OnMenuEventListener() { // from class: com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout.12
            @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin.OnMenuEventListener
            public void onMenuClicked(View view, int i, int i2, NotificationMenuRowPlugin.MenuItem menuItem) {
                if (NotificationStackScrollLayout.this.mLongPressListener == null) {
                    return;
                }
                if (view instanceof ExpandableNotificationRow) {
                    ExpandableNotificationRow expandableNotificationRow = (ExpandableNotificationRow) view;
                    NotificationStackScrollLayout.this.mMetricsLogger.write(expandableNotificationRow.getStatusBarNotification().getLogMaker().setCategory(333).setType(4));
                    if (ColorOSFeatureOption.isColorOSStyle() && (menuItem.getGutsView() instanceof NotificationDelete)) {
                        if (expandableNotificationRow.getProvider().getMenuView() != null) {
                            expandableNotificationRow.removeView(expandableNotificationRow.getProvider().getMenuView());
                            NotificationStackScrollLayout.this.mSwipeHelper.clearExposedMenuView();
                            NotificationStackScrollLayout.this.mSwipeHelper.clearTranslatingParentView();
                        }
                        NotificationStackScrollLayout.this.mSwipeHelper.dismiss(view, 0.0f);
                        return;
                    }
                }
                NotificationStackScrollLayout.this.mLongPressListener.onLongPress(view, i, i2, menuItem);
            }

            @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin.OnMenuEventListener
            public void onMenuReset(View view) {
                View translatingParentView = NotificationStackScrollLayout.this.mSwipeHelper.getTranslatingParentView();
                if (translatingParentView == null || view != translatingParentView) {
                    return;
                }
                NotificationStackScrollLayout.this.mSwipeHelper.clearExposedMenuView();
                NotificationStackScrollLayout.this.mSwipeHelper.clearTranslatingParentView();
                if (view instanceof ExpandableNotificationRow) {
                    NotificationStackScrollLayout.this.mHeadsUpManager.setMenuShown(((ExpandableNotificationRow) view).getEntry(), false);
                }
            }

            @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin.OnMenuEventListener
            public void onMenuShown(View view) {
                if (view instanceof ExpandableNotificationRow) {
                    ExpandableNotificationRow expandableNotificationRow = (ExpandableNotificationRow) view;
                    NotificationStackScrollLayout.this.mMetricsLogger.write(expandableNotificationRow.getStatusBarNotification().getLogMaker().setCategory(332).setType(4));
                    NotificationStackScrollLayout.this.mHeadsUpManager.setMenuShown(expandableNotificationRow.getEntry(), true);
                    NotificationStackScrollLayout.this.mSwipeHelper.onMenuShown(view);
                    NotificationStackScrollLayout.this.mNotificationGutsManager.closeAndSaveGuts(true, false, false, -1, -1, false);
                    NotificationMenuRowPlugin provider = expandableNotificationRow.getProvider();
                    if (provider.shouldShowGutsOnSnapOpen()) {
                        NotificationMenuRowPlugin.MenuItem menuItemMenuItemToExposeOnSnap = provider.menuItemToExposeOnSnap();
                        if (menuItemMenuItemToExposeOnSnap != null) {
                            Point revealAnimationOrigin = provider.getRevealAnimationOrigin();
                            NotificationStackScrollLayout.this.mNotificationGutsManager.openGuts(view, revealAnimationOrigin.x, revealAnimationOrigin.y, menuItemMenuItemToExposeOnSnap);
                        } else {
                            Log.e(NotificationStackScrollLayout.TAG, "Provider has shouldShowGutsOnSnapOpen, but provided no menu item in menuItemtoExposeOnSnap. Skipping.");
                        }
                        NotificationStackScrollLayout.this.resetExposedMenuView(false, true);
                    }
                }
            }
        };
        this.mNotificationCallback = new NotificationSwipeHelper.NotificationCallback() { // from class: com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout.13
            @Override // com.android.systemui.statusbar.notification.stack.NotificationSwipeHelper.NotificationCallback
            public void onDismiss() {
                NotificationStackScrollLayout.this.mNotificationGutsManager.closeAndSaveGuts(true, false, false, -1, -1, false);
            }

            @Override // com.android.systemui.statusbar.notification.stack.NotificationSwipeHelper.NotificationCallback
            public void onSnooze(StatusBarNotification statusBarNotification, NotificationSwipeActionHelper.SnoozeOption snoozeOption) {
                NotificationStackScrollLayout.this.mStatusBar.setNotificationSnoozed(statusBarNotification, snoozeOption);
            }

            @Override // com.android.systemui.statusbar.notification.stack.NotificationSwipeHelper.NotificationCallback
            public boolean shouldDismissQuickly() {
                return NotificationStackScrollLayout.this.isExpanded() && NotificationStackScrollLayout.this.mAmbientState.isFullyAwake();
            }

            @Override // com.android.systemui.SwipeHelper.Callback
            public void onDragCancelled(View view) {
                NotificationStackScrollLayout.this.setSwipingInProgress(false);
                NotificationStackScrollLayout.this.mFalsingManager.onNotificatonStopDismissing();
            }

            @Override // com.android.systemui.SwipeHelper.Callback
            public void onChildDismissed(View view) {
                ExpandableNotificationRow expandableNotificationRow = (ExpandableNotificationRow) view;
                if (!expandableNotificationRow.isDismissed()) {
                    handleChildViewDismissed(view);
                }
                ViewGroup transientContainer = expandableNotificationRow.getTransientContainer();
                if (transientContainer != null) {
                    transientContainer.removeTransientView(view);
                }
            }

            @Override // com.android.systemui.statusbar.notification.stack.NotificationSwipeHelper.NotificationCallback
            public void handleChildViewDismissed(View view) {
                boolean zPerformDismissWithBlockingHelper = false;
                NotificationStackScrollLayout.this.setSwipingInProgress(false);
                if (NotificationStackScrollLayout.this.mDismissAllInProgress) {
                    return;
                }
                NotificationStackScrollLayout.this.mAmbientState.onDragFinished(view);
                NotificationStackScrollLayout.this.updateContinuousShadowDrawing();
                if (view instanceof ExpandableNotificationRow) {
                    ExpandableNotificationRow expandableNotificationRow = (ExpandableNotificationRow) view;
                    if (expandableNotificationRow.isHeadsUp()) {
                        NotificationStackScrollLayout.this.mHeadsUpManager.addSwipedOutNotification(expandableNotificationRow.getStatusBarNotification().getKey());
                    }
                    zPerformDismissWithBlockingHelper = expandableNotificationRow.performDismissWithBlockingHelper(false);
                }
                if (!zPerformDismissWithBlockingHelper) {
                    NotificationStackScrollLayout.this.mSwipedOutViews.add(view);
                }
                NotificationStackScrollLayout.this.mFalsingManager.onNotificationDismissed();
                if (NotificationStackScrollLayout.this.mFalsingManager.shouldEnforceBouncer()) {
                    NotificationStackScrollLayout.this.mStatusBar.executeRunnableDismissingKeyguard(null, null, false, true, false);
                }
            }

            @Override // com.android.systemui.SwipeHelper.Callback
            public boolean isAntiFalsingNeeded() {
                return NotificationStackScrollLayout.this.onKeyguard();
            }

            @Override // com.android.systemui.SwipeHelper.Callback
            public View getChildAtPosition(MotionEvent motionEvent) {
                ExpandableNotificationRow notificationParent;
                ExpandableView childAtPosition = NotificationStackScrollLayout.this.getChildAtPosition(motionEvent.getX(), motionEvent.getY());
                if ((childAtPosition instanceof ExpandableNotificationRow) && (notificationParent = ((ExpandableNotificationRow) childAtPosition).getNotificationParent()) != null && notificationParent.areChildrenExpanded()) {
                    return (notificationParent.areGutsExposed() || NotificationStackScrollLayout.this.mSwipeHelper.getExposedMenuView() == notificationParent || (notificationParent.getNotificationChildren().size() == 1 && notificationParent.getEntry().isClearable())) ? notificationParent : childAtPosition;
                }
                return childAtPosition;
            }

            @Override // com.android.systemui.SwipeHelper.Callback
            public void onBeginDrag(View view) {
                NotificationStackScrollLayout.this.mFalsingManager.onNotificatonStartDismissing();
                NotificationStackScrollLayout.this.setSwipingInProgress(true);
                NotificationStackScrollLayout.this.mAmbientState.onBeginDrag((ExpandableView) view);
                NotificationStackScrollLayout.this.updateContinuousShadowDrawing();
                NotificationStackScrollLayout.this.updateContinuousBackgroundDrawing();
                NotificationStackScrollLayout.this.requestChildrenUpdate();
            }

            @Override // com.android.systemui.SwipeHelper.Callback
            public void onChildSnappedBack(View view, float f) {
                NotificationStackScrollLayout.this.mAmbientState.onDragFinished(view);
                NotificationStackScrollLayout.this.updateContinuousShadowDrawing();
                NotificationStackScrollLayout.this.updateContinuousBackgroundDrawing();
            }

            @Override // com.android.systemui.SwipeHelper.Callback
            public boolean updateSwipeProgress(View view, boolean z2, float f) {
                return !NotificationStackScrollLayout.this.mFadeNotificationsOnDismiss;
            }

            @Override // com.android.systemui.SwipeHelper.Callback
            public float getFalsingThresholdFactor() {
                return NotificationStackScrollLayout.this.mStatusBar.isWakeUpComingFromTouch() ? 1.5f : 1.0f;
            }

            @Override // com.android.systemui.SwipeHelper.Callback
            public int getConstrainSwipeStartPosition() {
                NotificationMenuRowPlugin currentMenuRow = NotificationStackScrollLayout.this.mSwipeHelper.getCurrentMenuRow();
                if (currentMenuRow == null) {
                    return 0;
                }
                if (FeatureOption.isOppoVersionExp() && ColorOSFeatureOption.isColorOSStyle()) {
                    Resources resources = NotificationStackScrollLayout.this.mContext.getResources();
                    int dimensionPixelSize = resources.getDimensionPixelSize(R.dimen.notification_menu_icon_size);
                    return Math.abs((dimensionPixelSize * getPluginMenuItemsCountForHoldingView(currentMenuRow)) + resources.getDimensionPixelSize(R.dimen.notification_side_paddings));
                }
                return Math.abs(currentMenuRow.getMenuSnapTarget());
            }

            private int getPluginMenuItemsCountForHoldingView(NotificationMenuRowPlugin notificationMenuRowPlugin) {
                return Math.toIntExact(notificationMenuRowPlugin.getMenuItems(NotificationStackScrollLayout.this.mContext).stream().filter(new Predicate<NotificationMenuRowPlugin.MenuItem>() { // from class: com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout.13.1
                    @Override // java.util.function.Predicate
                    public boolean test(NotificationMenuRowPlugin.MenuItem menuItem) {
                        return (menuItem == null || menuItem.getMenuView() == null) ? false : true;
                    }
                }).count());
            }

            @Override // com.android.systemui.SwipeHelper.Callback
            public boolean canChildBeDragged(View view) {
                if (view instanceof ExpandableNotificationRow) {
                    return !((ExpandableNotificationRow) view).areGutsExposed();
                }
                return true;
            }

            @Override // com.android.systemui.SwipeHelper.Callback
            public boolean canChildBeDismissed(View view) {
                return StackScrollAlgorithm.canChildBeDismissed(view);
            }

            /* JADX WARN: Code duplicated, block: B:16:0x0034  */
            @Override // com.android.systemui.SwipeHelper.Callback
            public boolean canChildBeDismissedInDirection(View view, boolean z2) {
                if (FeatureOption.isOppoVersionExp() && ColorOSFeatureOption.isColorOSStyle() && !RealmeFeatureOption.isRealme()) {
                    if (Settings.Secure.getIntForUser(NotificationStackScrollLayout.this.mContext.getContentResolver(), ColorNotificationSwipeHelper.SLIDE_DELETE_NOTIFICATION_SWITCH_STATE, 1, ActivityManager.getCurrentUser()) == 1) {
                        if (z2) {
                            z2 = false;
                        } else {
                            z2 = true;
                        }
                    }
                } else {
                    z2 = true;
                }
                return canChildBeDismissed(view) && z2;
            }
        };
        this.mDragDownCallback = new DragDownHelper.DragDownCallback() { // from class: com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout.14
            @Override // com.android.systemui.statusbar.DragDownHelper.DragDownCallback
            public boolean onDraggedDown(View view, int i) {
                if (NotificationStackScrollLayout.this.mStatusBarState != 1 || !NotificationStackScrollLayout.this.hasActiveNotifications()) {
                    return false;
                }
                NotificationStackScrollLayout.this.mLockscreenGestureLogger.write(NavigationBarStatisticUtil.NavBarClickHelper.SWITCH_CODE, (int) (i / NotificationStackScrollLayout.this.mDisplayMetrics.density), 0);
                NotificationStackScrollLayoutExt notificationStackScrollLayoutExt = (NotificationStackScrollLayoutExt) NotificationCenterManager.getInstance().getExt(NotificationStackScrollLayoutExt.class);
                if (notificationStackScrollLayoutExt == null) {
                    if (!NotificationStackScrollLayout.this.mAmbientState.isDark() || view != null) {
                        NotificationStackScrollLayout.this.mShadeController.goToLockedShade(view);
                        if (view instanceof ExpandableNotificationRow) {
                            ((ExpandableNotificationRow) view).onExpandedByGesture(true);
                        }
                    }
                } else {
                    notificationStackScrollLayoutExt.disableDragOnKeyGuard(view, NotificationStackScrollLayout.this.mShadeController, NotificationStackScrollLayout.this.mAmbientState.isDark(), NotificationStackScrollLayout.this);
                }
                return true;
            }

            @Override // com.android.systemui.statusbar.DragDownHelper.DragDownCallback
            public void onDragDownReset() {
                NotificationStackScrollLayout.this.setDimmed(true, true);
                NotificationStackScrollLayout.this.resetScrollPosition();
                NotificationStackScrollLayout.this.resetCheckSnoozeLeavebehind();
            }

            @Override // com.android.systemui.statusbar.DragDownHelper.DragDownCallback
            public void onCrossedThreshold(boolean z2) {
                if (ColorOSFeatureOption.isColorOSStyle()) {
                    return;
                }
                NotificationStackScrollLayout.this.setDimmed(!z2, true);
            }

            @Override // com.android.systemui.statusbar.DragDownHelper.DragDownCallback
            public void onTouchSlopExceeded() {
                NotificationStackScrollLayout.this.cancelLongPress();
                NotificationStackScrollLayout.this.checkSnoozeLeavebehind();
            }

            @Override // com.android.systemui.statusbar.DragDownHelper.DragDownCallback
            public void setEmptyDragAmount(float f) {
                NotificationStackScrollLayout.this.mNotificationPanel.setEmptyDragAmount(f);
            }

            @Override // com.android.systemui.statusbar.DragDownHelper.DragDownCallback
            public boolean isFalsingCheckNeeded() {
                return NotificationStackScrollLayout.this.mStatusBarState == 1;
            }

            @Override // com.android.systemui.statusbar.DragDownHelper.DragDownCallback
            public boolean isTouchOnNotificationArea(MotionEvent motionEvent) {
                int rawX = (int) motionEvent.getRawX();
                int rawY = (int) motionEvent.getRawY();
                int visibleNotificationCount = NotificationStackScrollLayout.this.getVisibleNotificationCount();
                if (visibleNotificationCount == 0) {
                    return false;
                }
                int i = 0;
                int i2 = 0;
                int width = 0;
                int height = 0;
                for (int i3 = 0; i3 < visibleNotificationCount; i3++) {
                    View childAt = NotificationStackScrollLayout.this.getChildAt(i3);
                    if (childAt instanceof ExpandableNotificationRow) {
                        int[] iArr = new int[2];
                        childAt.getLocationOnScreen(iArr);
                        if (i3 == 0) {
                            i = iArr[0];
                            i2 = iArr[1];
                            width = iArr[0] + childAt.getWidth();
                        }
                        if (i3 == visibleNotificationCount - 1) {
                            height = iArr[1] + childAt.getHeight();
                        }
                    }
                }
                NotificationShelf notificationShelf = NotificationStackScrollLayout.this.getNotificationShelf();
                if (notificationShelf != null && notificationShelf.getVisibility() == 0) {
                    int[] iArr2 = new int[2];
                    notificationShelf.getLocationOnScreen(iArr2);
                    height = iArr2[1] + notificationShelf.getHeight();
                }
                return new Rect(i, i2, width, height).contains(rawX, rawY);
            }

            @Override // com.android.systemui.statusbar.DragDownHelper.DragDownCallback
            public boolean hasLockShowNotification() {
                return NotificationStackScrollLayout.this.getVisibleNotificationCount() > 0;
            }

            @Override // com.android.systemui.statusbar.DragDownHelper.DragDownCallback
            public boolean isQsExpanded() {
                return NotificationStackScrollLayout.this.mNotificationPanel != null && NotificationStackScrollLayout.this.mNotificationPanel.isQsExpanded();
            }
        };
        this.mHeadsUpCallback = new HeadsUpTouchHelper.Callback() { // from class: com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout.15
            @Override // com.android.systemui.statusbar.phone.HeadsUpTouchHelper.Callback
            public ExpandableView getChildAtRawPosition(float f, float f2) {
                return NotificationStackScrollLayout.this.getChildAtRawPosition(f, f2);
            }

            @Override // com.android.systemui.statusbar.phone.HeadsUpTouchHelper.Callback
            public boolean isExpanded() {
                return NotificationStackScrollLayout.this.mIsExpanded;
            }

            @Override // com.android.systemui.statusbar.phone.HeadsUpTouchHelper.Callback
            public Context getContext() {
                return NotificationStackScrollLayout.this.mContext;
            }
        };
        this.mOnGroupChangeListener = new NotificationGroupManager.OnGroupChangeListener() { // from class: com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout.16
            @Override // com.android.systemui.statusbar.phone.NotificationGroupManager.OnGroupChangeListener
            public void onGroupExpansionChanged(final ExpandableNotificationRow expandableNotificationRow, boolean z2) {
                boolean z3 = !NotificationStackScrollLayout.this.mGroupExpandedForMeasure && NotificationStackScrollLayout.this.mAnimationsEnabled && (NotificationStackScrollLayout.this.mIsExpanded || expandableNotificationRow.isPinned());
                if (z3) {
                    NotificationStackScrollLayout.this.mExpandedGroupView = expandableNotificationRow;
                    NotificationStackScrollLayout.this.mNeedsAnimation = true;
                }
                expandableNotificationRow.setChildrenExpanded(z2, z3);
                if (!NotificationStackScrollLayout.this.mGroupExpandedForMeasure) {
                    NotificationStackScrollLayout.this.onHeightChanged(expandableNotificationRow, false);
                }
                NotificationStackScrollLayout.this.runAfterAnimationFinished(new Runnable() { // from class: com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout.16.1
                    @Override // java.lang.Runnable
                    public void run() {
                        expandableNotificationRow.onFinishedExpansionChange();
                    }
                });
            }

            @Override // com.android.systemui.statusbar.phone.NotificationGroupManager.OnGroupChangeListener
            public void onGroupCreatedFromChildren(NotificationGroupManager.NotificationGroup notificationGroup) {
                NotificationStackScrollLayout.this.mStatusBar.requestNotificationUpdate();
            }

            @Override // com.android.systemui.statusbar.phone.NotificationGroupManager.OnGroupChangeListener
            public void onGroupsChanged() {
                NotificationStackScrollLayout.this.mStatusBar.requestNotificationUpdate();
            }
        };
        this.mExpandHelperCallback = new ExpandHelper.Callback() { // from class: com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout.17
            @Override // com.android.systemui.ExpandHelper.Callback
            public ExpandableView getChildAtPosition(float f, float f2) {
                return NotificationStackScrollLayout.this.getChildAtPosition(f, f2);
            }

            @Override // com.android.systemui.ExpandHelper.Callback
            public ExpandableView getChildAtRawPosition(float f, float f2) {
                return NotificationStackScrollLayout.this.getChildAtRawPosition(f, f2);
            }

            @Override // com.android.systemui.ExpandHelper.Callback
            public boolean canChildBeExpanded(View view) {
                if (view instanceof ExpandableNotificationRow) {
                    ExpandableNotificationRow expandableNotificationRow = (ExpandableNotificationRow) view;
                    if (expandableNotificationRow.isExpandable() && !expandableNotificationRow.areGutsExposed() && (NotificationStackScrollLayout.this.mIsExpanded || !expandableNotificationRow.isPinned())) {
                        return true;
                    }
                }
                return false;
            }

            @Override // com.android.systemui.ExpandHelper.Callback
            public void setUserExpandedChild(View view, boolean z2) {
                if (view instanceof ExpandableNotificationRow) {
                    ExpandableNotificationRow expandableNotificationRow = (ExpandableNotificationRow) view;
                    if (z2 && NotificationStackScrollLayout.this.onKeyguard()) {
                        expandableNotificationRow.setUserLocked(false);
                        NotificationStackScrollLayout.this.updateContentHeight();
                        NotificationStackScrollLayout.this.notifyHeightChangeListener(expandableNotificationRow);
                    } else {
                        expandableNotificationRow.setUserExpanded(z2, true);
                        expandableNotificationRow.onExpandedByGesture(z2);
                    }
                }
            }

            @Override // com.android.systemui.ExpandHelper.Callback
            public void setExpansionCancelled(View view) {
                if (view instanceof ExpandableNotificationRow) {
                    ((ExpandableNotificationRow) view).setGroupExpansionChanging(false);
                }
            }

            @Override // com.android.systemui.ExpandHelper.Callback
            public void setUserLockedChild(View view, boolean z2) {
                if (view instanceof ExpandableNotificationRow) {
                    ((ExpandableNotificationRow) view).setUserLocked(z2);
                }
                NotificationStackScrollLayout.this.cancelLongPress();
                NotificationStackScrollLayout.this.requestDisallowInterceptTouchEvent(true);
            }

            @Override // com.android.systemui.ExpandHelper.Callback
            public void expansionStateChanged(boolean z2) {
                NotificationStackScrollLayout.this.mExpandingNotification = z2;
                if (NotificationStackScrollLayout.this.mExpandedInThisMotion) {
                    return;
                }
                NotificationStackScrollLayout notificationStackScrollLayout = NotificationStackScrollLayout.this;
                notificationStackScrollLayout.mMaxScrollAfterExpand = notificationStackScrollLayout.mOwnScrollY;
                NotificationStackScrollLayout.this.mExpandedInThisMotion = true;
            }

            @Override // com.android.systemui.ExpandHelper.Callback
            public int getMaxExpandHeight(ExpandableView expandableView) {
                return expandableView.getMaxContentHeight();
            }
        };
        Resources resources = getResources();
        this.mAllowLongPress = z;
        for (int i = 0; i < 2; i++) {
            this.mSections[i] = new NotificationSection(this);
        }
        this.mAmbientPulseManager = ambientPulseManager;
        this.mSectionsManager = new NotificationSectionsManager(this, activityStarter, statusBarStateController, configurationController, NotificationUtils.useNewInterruptionModel(context));
        this.mSectionsManager.initialize(LayoutInflater.from(context));
        this.mSectionsManager.setOnClearGentleNotifsClickListener(new View.OnClickListener() { // from class: com.android.systemui.statusbar.notification.stack.-$$Lambda$NotificationStackScrollLayout$FSzmDEARpk_ltemkfReRVTEnBdg
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$new$2$NotificationStackScrollLayout(view);
            }
        });
        this.mAmbientState = new AmbientState(context, this.mSectionsManager);
        this.mRoundnessManager = notificationRoundnessManager;
        if (ColorOSFeatureOption.isColorOSStyle() && ColorOSFeatureOption.isScreenStickingSupport() && ColorDarkModeUtil.isNightMode(getContext())) {
            this.mBgColor = context.getColor(R.color.notification_shade_background_color_compass);
        } else {
            this.mBgColor = context.getColor(R.color.notification_shade_background_color);
        }
        this.mExpandHelper = new ExpandHelper(getContext(), this.mExpandHelperCallback, resources.getDimensionPixelSize(R.dimen.notification_min_height), resources.getDimensionPixelSize(R.dimen.notification_max_height));
        this.mExpandHelper.setEventSource(this);
        this.mExpandHelper.setScrollAdapter(this);
        this.mSwipeHelper = new ColorNotificationSwipeHelper(0, this.mNotificationCallback, getContext(), this.mMenuEventListener);
        this.mStackScrollAlgorithm = createStackScrollAlgorithm(context);
        initView(context);
        this.mFalsingManager = FalsingManagerFactory.getInstance(context);
        this.mShouldDrawNotificationBackground = resources.getBoolean(R.bool.config_drawNotificationBackground);
        this.mFadeNotificationsOnDismiss = resources.getBoolean(R.bool.config_fadeNotificationsOnDismiss);
        this.mRoundnessManager.setAnimatedChildren(this.mChildrenToAddAnimated);
        this.mRoundnessManager.setOnRoundingChangedCallback(new Runnable() { // from class: com.android.systemui.statusbar.notification.stack.-$$Lambda$ZNzbjhiYOpIhFG8SoCZYGISAg68
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.invalidate();
            }
        });
        final NotificationRoundnessManager notificationRoundnessManager2 = this.mRoundnessManager;
        notificationRoundnessManager2.getClass();
        addOnExpandedHeightListener(new BiConsumer() { // from class: com.android.systemui.statusbar.notification.stack.-$$Lambda$7_f8XxLoO1HD4OWprUeIqEzesjU
            @Override // java.util.function.BiConsumer
            public final void accept(Object obj, Object obj2) {
                notificationRoundnessManager2.setExpanded(((Float) obj).floatValue(), ((Float) obj2).floatValue());
            }
        });
        setOutlineProvider(this.mOutlineProvider);
        final NotificationBlockingHelperManager notificationBlockingHelperManager = (NotificationBlockingHelperManager) Dependency.get(NotificationBlockingHelperManager.class);
        addOnExpandedHeightListener(new BiConsumer() { // from class: com.android.systemui.statusbar.notification.stack.-$$Lambda$NotificationStackScrollLayout$vvfSYMLkcxgkYfV0xZ33PG0V3KM
            @Override // java.util.function.BiConsumer
            public final void accept(Object obj, Object obj2) {
                notificationBlockingHelperManager.setNotificationShadeExpanded(((Float) obj).floatValue());
            }
        });
        updateWillNotDraw();
        this.mBackgroundPaint.setAntiAlias(true);
        this.mClearAllEnabled = resources.getBoolean(R.bool.config_enableNotificationsClearAll);
        ((TunerService) Dependency.get(TunerService.class)).addTunable(new TunerService.Tunable() { // from class: com.android.systemui.statusbar.notification.stack.-$$Lambda$NotificationStackScrollLayout$Wy8GXHBNQmyobv_GY74nULEilrI
            @Override // com.android.systemui.tuner.TunerService.Tunable
            public final void onTuningChanged(String str, String str2) {
                this.f$0.lambda$new$4$NotificationStackScrollLayout(str, str2);
            }
        }, NotificationIconAreaController.HIGH_PRIORITY, "notification_dismiss_rtl");
        this.mEntryManager.addNotificationEntryListener(new NotificationEntryListener() { // from class: com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout.8
            @Override // com.android.systemui.statusbar.notification.NotificationEntryListener
            public void onPostEntryUpdated(NotificationEntry notificationEntry) {
                if (notificationEntry.notification.isClearable()) {
                    return;
                }
                NotificationStackScrollLayout.this.snapViewIfNeeded(notificationEntry);
            }
        });
        dynamicPrivacyController.addListener(this);
    }

    public /* synthetic */ void lambda$new$2$NotificationStackScrollLayout(View view) {
        clearNotifications(2, true ^ hasActiveClearableNotifications(1));
    }

    public /* synthetic */ void lambda$new$4$NotificationStackScrollLayout(String str, String str2) {
        if (str.equals(NotificationIconAreaController.HIGH_PRIORITY)) {
            this.mHighPriorityBeforeSpeedBump = "1".equals(str2);
        } else if (str.equals("notification_dismiss_rtl")) {
            updateDismissRtlSetting("1".equals(str2));
        }
    }

    private void updateDismissRtlSetting(boolean z) {
        this.mDismissRtl = z;
        for (int i = 0; i < getChildCount(); i++) {
            View childAt = getChildAt(i);
            if (childAt instanceof ExpandableNotificationRow) {
                ((ExpandableNotificationRow) childAt).setDismissRtl(z);
            }
        }
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        inflateEmptyShadeView();
        inflateFooterView();
        this.mVisualStabilityManager.setVisibilityLocationProvider(new VisibilityLocationProvider() { // from class: com.android.systemui.statusbar.notification.stack.-$$Lambda$U5xT0qKII52vil_DFEsN5YX5CE0
            @Override // com.android.systemui.statusbar.notification.VisibilityLocationProvider
            public final boolean isInVisibleLocation(NotificationEntry notificationEntry) {
                return this.f$0.isInVisibleLocation(notificationEntry);
            }
        });
        if (this.mAllowLongPress) {
            final NotificationGutsManager notificationGutsManager = this.mNotificationGutsManager;
            notificationGutsManager.getClass();
            setLongPressListener(new ExpandableNotificationRow.LongPressListener() { // from class: com.android.systemui.statusbar.notification.stack.-$$Lambda$0lGYUT66Z7cr4TZs4rdZ8M7DQkw
                @Override // com.android.systemui.statusbar.notification.row.ExpandableNotificationRow.LongPressListener
                public final boolean onLongPress(View view, int i, int i2, NotificationMenuRowPlugin.MenuItem menuItem) {
                    return notificationGutsManager.openGuts(view, i, i2, menuItem);
                }
            });
        }
    }

    public float getPulseHeight() {
        ActivatableNotificationView firstChildWithBackground = getFirstChildWithBackground();
        if (firstChildWithBackground != null) {
            return firstChildWithBackground.getCollapsedHeight();
        }
        return 0.0f;
    }

    @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
    public void onDensityOrFontScaleChanged() {
        reinflateViews();
        if (LogUtil.sNormal) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "onDensityOrFontScaleChanged--call , when font scale change , call this at last");
        }
    }

    private void reinflateViews() {
        inflateFooterView();
        inflateEmptyShadeView();
        updateFooter();
        if (ColorOSFeatureOption.isColorOSStyle()) {
            updateShelf();
        }
        this.mSectionsManager.reinflateViews(LayoutInflater.from(this.mContext));
    }

    @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
    public void onThemeChanged() {
        updateDecorViews(this.mColorExtractor.getNeutralColors().supportsDarkText());
        updateFooter();
    }

    @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
    public void onOverlayChanged() {
        int dimensionPixelSize = this.mContext.getResources().getDimensionPixelSize(Utils.getThemeAttr(this.mContext, android.R.attr.dialogCornerRadius));
        if (this.mCornerRadius != dimensionPixelSize) {
            this.mCornerRadius = dimensionPixelSize;
            invalidate();
        }
        reinflateViews();
    }

    /* JADX WARN: Code duplicated, block: B:15:0x0025 A[PHI: r2
  0x0025: PHI (r2v7 boolean) = (r2v3 boolean), (r2v10 boolean), (r2v10 boolean) binds: [B:41:0x0087, B:27:0x0057, B:14:0x0023] A[DONT_GENERATE, DONT_INLINE]] */
    @VisibleForTesting
    public void updateFooter() {
        boolean z;
        boolean z2 = false;
        boolean zHasActiveClearableNotifications = hasActiveClearableNotifications(0);
        if (ColorOSFeatureOption.isColorOSStyle()) {
            z = this.mClearAllEnabled && hasActiveClearableNotifications(0);
            if (FeatureOption.isOppoVersionExp()) {
                if (z && this.mStatusBarState != 1) {
                    z2 = true;
                }
            } else {
                NotificationCenterHelper notificationCenterHelper = (NotificationCenterHelper) NotificationCenterManager.getInstance().getHelper(NotificationCenterHelper.class);
                boolean z3 = (notificationCenterHelper == null || this.mStatusBar.isKeyguardShowing() || !notificationCenterHelper.shouldShowingStowIcon(this.mEntryManager.getNotificationData().getNotificationsForCurrentUser())) ? false : true;
                if ((z || z3) && this.mStatusBarState != 1) {
                    z2 = true;
                }
            }
        } else {
            z = this.mClearAllEnabled && hasActiveClearableNotifications(0);
            if ((z || this.mEntryManager.getNotificationData().getActiveNotifications().size() != 0) && this.mStatusBarState != 1 && !this.mRemoteInputManager.getController().isRemoteInputActive()) {
                z2 = true;
            }
        }
        this.mFooterShowDismissView = zHasActiveClearableNotifications;
        updateFooterView(z2, z);
    }

    public void updateShelf() {
        this.mShelf.updateShelfStow(this.mStatusBar.isKeyguardShowing());
    }

    public boolean hasActiveClearableNotifications(int i) {
        int childCount = getChildCount();
        for (int i2 = 0; i2 < childCount; i2++) {
            View childAt = getChildAt(i2);
            if (childAt instanceof ExpandableNotificationRow) {
                ExpandableNotificationRow expandableNotificationRow = (ExpandableNotificationRow) childAt;
                if (ColorOSFeatureOption.isColorOSStyle() && this.mStatusBar.isKeyguardShowing() && childAt.getVisibility() == 8) {
                    LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "dismissView show on keyguard filter key" + expandableNotificationRow.getStatusBarNotification().getKey());
                } else if (expandableNotificationRow.canViewBeDismissed() && matchesSelection(expandableNotificationRow, i)) {
                    return true;
                }
            }
        }
        return false;
    }

    public RemoteInputController.Delegate createDelegate() {
        return new RemoteInputController.Delegate() { // from class: com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout.9
            @Override // com.android.systemui.statusbar.RemoteInputController.Delegate
            public void setRemoteInputActive(NotificationEntry notificationEntry, boolean z) {
                NotificationStackScrollLayout.this.mHeadsUpManager.setRemoteInputActive(notificationEntry, z);
                notificationEntry.notifyHeightChanged(true);
                NotificationStackScrollLayout.this.updateFooter();
            }

            @Override // com.android.systemui.statusbar.RemoteInputController.Delegate
            public void lockScrollTo(NotificationEntry notificationEntry) {
                NotificationStackScrollLayout.this.lockScrollTo(notificationEntry.getRow());
            }

            @Override // com.android.systemui.statusbar.RemoteInputController.Delegate
            public void requestDisallowLongPressAndDismiss() {
                NotificationStackScrollLayout.this.requestDisallowLongPress();
                NotificationStackScrollLayout.this.requestDisallowDismiss();
            }
        };
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ((SysuiStatusBarStateController) Dependency.get(StatusBarStateController.class)).addCallback(this.mStateListener, 2);
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).addCallback(this);
        if (ColorOSFeatureOption.isColorOSStyle()) {
            ThemeReceiver.getInstance().addListener(this);
        }
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "-onAttachedToWindow--addCallback(onDensityOrFontScaleChanged callback)");
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        ((StatusBarStateController) Dependency.get(StatusBarStateController.class)).removeCallback(this.mStateListener);
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).removeCallback(this);
        if (ColorOSFeatureOption.isColorOSStyle()) {
            ThemeReceiver.getInstance().removeListener(this);
        }
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "-onDetachedFromWindow--removeCallback(onDensityOrFontScaleChanged callback)");
    }

    @Override // com.android.systemui.statusbar.notification.stack.NotificationListContainer
    public NotificationSwipeActionHelper getSwipeActionHelper() {
        return this.mSwipeHelper;
    }

    @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
    public void onUiModeChanged() {
        FooterView footerView;
        if (ColorOSFeatureOption.isColorOSStyle() && ColorOSFeatureOption.isScreenStickingSupport() && ColorDarkModeUtil.isNightMode(getContext())) {
            this.mBgColor = this.mContext.getColor(R.color.notification_shade_background_color_compass);
        } else {
            this.mBgColor = this.mContext.getColor(R.color.notification_shade_background_color);
        }
        updateBackgroundDimming();
        this.mShelf.onUiModeChanged();
        this.mSectionsManager.onUiModeChanged();
        if (!ColorOSFeatureOption.isColorOSStyle() || (footerView = this.mFooterView) == null) {
            return;
        }
        footerView.onUiModeChanged();
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            if (this.mShouldDrawNotificationBackground && (this.mSections[0].getCurrentBounds().top < this.mSections[1].getCurrentBounds().bottom || ((this.mSections[0].getCurrentBounds().top == this.mSections[1].getCurrentBounds().bottom && this.mSections[0].getCurrentBounds().top != 0) || this.mAmbientState.isDark()))) {
                drawBackground(canvas);
                return;
            } else {
                if (this.mInHeadsUpPinnedMode || this.mHeadsUpAnimatingAway) {
                    drawHeadsUpBackground(canvas);
                    return;
                }
                return;
            }
        }
        if (this.mShouldDrawNotificationBackground && (this.mSections[0].getCurrentBounds().top < this.mSections[1].getCurrentBounds().bottom || this.mAmbientState.isDark())) {
            drawBackground(canvas);
        }
        if (this.mInHeadsUpPinnedMode || this.mHeadsUpAnimatingAway) {
            drawHeadsUpBackground(canvas);
        }
    }

    @Override // android.view.View
    public void draw(Canvas canvas) {
        int iMin;
        if (onKeyguard() && (iMin = Math.min(this.mContentHeight, this.mCurrentStackHeight)) > this.mTopPadding) {
            if (this.mPath == null) {
                this.mPath = new Path();
            }
            this.mPath.reset();
            int i = this.mTopPadding;
            NotificationPanelView notificationPanelView = this.mNotificationPanel;
            if (notificationPanelView != null && notificationPanelView.getQsFullyExpanded()) {
                i -= this.mPaddingBetweenElements;
            }
            float f = this.mCorner;
            this.mPath.addRoundRect(getBgHorizontalPadding(), i, getWidth() - getBgHorizontalPadding(), iMin, new float[]{getBgRoundness(), getBgRoundness(), getBgRoundness(), getBgRoundness(), f, f, f, f}, Path.Direction.CCW);
            canvas.clipPath(this.mPath);
        }
        super.draw(canvas);
    }

    private void drawBackground(Canvas canvas) {
        int i = this.mSidePaddings;
        int width = getWidth() - this.mSidePaddings;
        boolean z = false;
        int i2 = this.mSections[0].getCurrentBounds().top;
        int i3 = this.mSections[1].getCurrentBounds().bottom;
        int width2 = getWidth() / 2;
        int i4 = this.mTopPadding;
        float f = 1.0f - this.mInterpolatedDarkAmount;
        float interpolation = this.mDarkXInterpolator.getInterpolation((1.0f - this.mLinearDarkAmount) * this.mBackgroundXFactor);
        float f2 = width2;
        int iLerp = (int) MathUtils.lerp(f2, i, interpolation);
        int iLerp2 = (int) MathUtils.lerp(f2, width, interpolation);
        float f3 = i4;
        int iLerp3 = (int) MathUtils.lerp(f3, i2, f);
        int iLerp4 = (int) MathUtils.lerp(f3, i3, f);
        this.mBackgroundAnimationRect.set(iLerp, iLerp3, iLerp2, iLerp4);
        int i5 = iLerp3 - i2;
        for (NotificationSection notificationSection : this.mSections) {
            if (notificationSection.getFirstVisibleChild() != null) {
                z = true;
                break;
            }
        }
        if (ColorOSFeatureOption.isColorOSStyle()) {
            if (!this.mAmbientState.isDark() || z || iLerp3 == iLerp4) {
                drawBackgroundRectsCustom(canvas, iLerp, iLerp2, iLerp3, i5);
            }
        } else if (!this.mAmbientState.isDark() || z) {
            drawBackgroundRects(canvas, iLerp, iLerp2, iLerp3, i5);
        }
        updateClipping();
    }

    private void drawBackgroundRects(Canvas canvas, int i, int i2, int i3, int i4) {
        int i5 = this.mSections[0].getCurrentBounds().bottom + i4;
        NotificationSection[] notificationSectionArr = this.mSections;
        int length = notificationSectionArr.length;
        int i6 = 1;
        int i7 = i;
        int i8 = i3;
        int i9 = i2;
        int i10 = i5;
        int i11 = 0;
        boolean z = true;
        while (i11 < length) {
            NotificationSection notificationSection = notificationSectionArr[i11];
            if (notificationSection.getFirstVisibleChild() != null) {
                int i12 = notificationSection.getCurrentBounds().top + i4;
                int iMin = Math.min(Math.max(i, notificationSection.getCurrentBounds().left), i2);
                int iMax = Math.max(Math.min(i2, notificationSection.getCurrentBounds().right), iMin);
                if (i12 - i10 > i6 || !((i7 == iMin && i9 == iMax) || z)) {
                    int i13 = this.mCornerRadius;
                    canvas.drawRoundRect(i7, i8, i9, i10, i13, i13, this.mBackgroundPaint);
                } else {
                    i12 = i8;
                }
                i9 = iMax;
                i10 = notificationSection.getCurrentBounds().bottom + i4;
                i8 = i12;
                i7 = iMin;
                z = false;
            }
            i11++;
            notificationSectionArr = notificationSectionArr;
            i6 = 1;
        }
        int i14 = this.mCornerRadius;
        canvas.drawRoundRect(i7, i8, i2, i10, i14, i14, this.mBackgroundPaint);
    }

    private void drawHeadsUpBackground(Canvas canvas) {
        int i = this.mSidePaddings;
        int width = getWidth() - this.mSidePaddings;
        float height = getHeight();
        int childCount = getChildCount();
        float f = height;
        float fMax = 0.0f;
        for (int i2 = 0; i2 < childCount; i2++) {
            View childAt = getChildAt(i2);
            if (childAt.getVisibility() != 8 && (childAt instanceof ExpandableNotificationRow)) {
                ExpandableNotificationRow expandableNotificationRow = (ExpandableNotificationRow) childAt;
                if ((expandableNotificationRow.isPinned() || expandableNotificationRow.isHeadsUpAnimatingAway()) && expandableNotificationRow.getTranslation() < 0.0f && expandableNotificationRow.getProvider().shouldShowGutsOnSnapOpen()) {
                    float fMin = Math.min(f, expandableNotificationRow.getTranslationY());
                    fMax = Math.max(fMax, expandableNotificationRow.getTranslationY() + expandableNotificationRow.getActualHeight());
                    f = fMin;
                }
            }
        }
        if (f < fMax) {
            int i3 = this.mCornerRadius;
            canvas.drawRoundRect(i, f, width, fMax, i3, i3, this.mBackgroundPaint);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateBackgroundDimming() {
        FooterView footerView;
        if (this.mShouldDrawNotificationBackground) {
            if (getContext().getColor(R.color.notification_shade_background_color) != this.mBgColor) {
                this.mNotificationPanel.loadDimens();
                initView(getContext());
                this.mShelf.onUiModeChanged();
                this.mSectionsManager.onUiModeChanged();
                if (ColorOSFeatureOption.isColorOSStyle() && (footerView = this.mFooterView) != null) {
                    footerView.onUiModeChanged();
                }
            }
            int iBlendARGB = ColorUtils.blendARGB(this.mBgColor, -1, MathUtils.smoothStep(0.4f, 1.0f, this.mLinearDarkAmount));
            if (this.mCachedBackgroundColor != iBlendARGB) {
                this.mCachedBackgroundColor = iBlendARGB;
                this.mBackgroundPaint.setColor(iBlendARGB);
                invalidate();
            }
        }
    }

    private void initView(Context context) {
        this.mScroller = new OverScroller(getContext());
        setDescendantFocusability(262144);
        setClipChildren(false);
        ViewConfiguration viewConfiguration = ViewConfiguration.get(context);
        this.mTouchSlop = viewConfiguration.getScaledTouchSlop();
        this.mMinimumVelocity = viewConfiguration.getScaledMinimumFlingVelocity();
        this.mMaximumVelocity = viewConfiguration.getScaledMaximumFlingVelocity();
        this.mOverflingDistance = viewConfiguration.getScaledOverflingDistance();
        Resources resources = context.getResources();
        this.mCollapsedSize = resources.getDimensionPixelSize(R.dimen.notification_min_height);
        this.mStackScrollAlgorithm.initView(context);
        this.mAmbientState.reload(context);
        this.mPaddingBetweenElements = Math.max(1, resources.getDimensionPixelSize(R.dimen.notification_divider_height));
        this.mIncreasedPaddingBetweenElements = resources.getDimensionPixelSize(R.dimen.notification_divider_height_increased);
        this.mMinTopOverScrollToEscape = resources.getDimensionPixelSize(R.dimen.min_top_overscroll_to_qs);
        this.mStatusBarHeight = resources.getDimensionPixelSize(R.dimen.status_bar_height);
        this.mBottomMargin = resources.getDimensionPixelSize(R.dimen.notification_panel_margin_bottom);
        this.mSidePaddings = resources.getDimensionPixelSize(R.dimen.notification_side_paddings);
        this.mMinInteractionHeight = resources.getDimensionPixelSize(R.dimen.notification_min_interaction_height);
        this.mCornerRadius = resources.getDimensionPixelSize(Utils.getThemeAttr(this.mContext, android.R.attr.dialogCornerRadius));
        this.mHeadsUpInset = this.mStatusBarHeight + resources.getDimensionPixelSize(R.dimen.heads_up_status_bar_padding);
        this.mBackgroundPadding = resources.getDimensionPixelOffset(R.dimen.notification_background_side_padding_max);
        this.mAlwaysRoundBothCorners = resources.getBoolean(R.bool.config_clipNotificationsToOutline);
        this.mOutlineRadius = resources.getDimension(R.dimen.notification_shadow_radius);
        if (!this.mAlwaysRoundBothCorners) {
            this.mOutlineRadius = resources.getDimensionPixelSize(Utils.getThemeAttr(this.mContext, android.R.attr.dialogCornerRadius));
        }
        if (ColorOSFeatureOption.isColorOSStyle() && ColorOSFeatureOption.isScreenStickingSupport() && ColorDarkModeUtil.isNightMode(getContext())) {
            this.mBgColor = this.mContext.getColor(R.color.notification_shade_background_color_compass);
        } else {
            this.mBgColor = this.mContext.getColor(R.color.notification_shade_background_color);
        }
        this.mCorner = this.mOutlineRadius * 3.333f;
        this.mPaint = new Paint();
        this.mPaint.setColor(-1);
        this.mPaint.setAntiAlias(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyHeightChangeListener(ExpandableView expandableView) {
        notifyHeightChangeListener(expandableView, false);
    }

    private void notifyHeightChangeListener(ExpandableView expandableView, boolean z) {
        ExpandableView.OnHeightChangedListener onHeightChangedListener = this.mOnHeightChangedListener;
        if (onHeightChangedListener != null) {
            onHeightChangedListener.onHeightChanged(expandableView, z);
        }
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        super.onMeasure(i, i2);
        int size = View.MeasureSpec.getSize(i);
        int iMakeMeasureSpec = View.MeasureSpec.makeMeasureSpec(size - (this.mSidePaddings * 2), View.MeasureSpec.getMode(i));
        if (ColorOSFeatureOption.isColorOSStyle()) {
            iMakeMeasureSpec = View.MeasureSpec.makeMeasureSpec(size, View.MeasureSpec.getMode(i));
        }
        int size2 = View.MeasureSpec.getSize(i2);
        int iMakeMeasureSpec2 = View.MeasureSpec.makeMeasureSpec(size2, 0);
        int childCount = getChildCount();
        for (int i3 = 0; i3 < childCount; i3++) {
            measureChild(getChildAt(i3), iMakeMeasureSpec, iMakeMeasureSpec2);
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        float width = getWidth() / 2.0f;
        for (int i5 = 0; i5 < getChildCount(); i5++) {
            View childAt = getChildAt(i5);
            float measuredWidth = childAt.getMeasuredWidth() / 2.0f;
            childAt.layout((int) (width - measuredWidth), 0, (int) (measuredWidth + width), childAt.getMeasuredHeight());
        }
        setMaxLayoutHeight(getHeight());
        updateContentHeight();
        clampScrollPosition();
        requestChildrenUpdate();
        updateFirstAndLastBackgroundViews();
        updateAlgorithmLayoutMinHeight();
    }

    private void requestAnimationOnViewResize(ExpandableNotificationRow expandableNotificationRow) {
        if (this.mAnimationsEnabled) {
            if (this.mIsExpanded || (expandableNotificationRow != null && expandableNotificationRow.isPinned())) {
                this.mNeedViewResizeAnimation = true;
                this.mNeedsAnimation = true;
            }
        }
    }

    public void requestAnimationOnViewResizeCustom() {
        if (this.mAnimationsEnabled) {
            this.mNeedViewResizeAnimation = true;
            this.mNeedsAnimation = true;
        }
    }

    public void updateSpeedBumpIndex(int i, boolean z) {
        this.mAmbientState.setSpeedBumpIndex(i);
        this.mNoAmbient = z;
    }

    @Override // com.android.systemui.statusbar.notification.stack.NotificationListContainer
    public void setChildLocationsChangedListener(NotificationLogger.OnChildLocationsChangedListener onChildLocationsChangedListener) {
        this.mListener = onChildLocationsChangedListener;
    }

    @Override // com.android.systemui.statusbar.notification.VisibilityLocationProvider
    public boolean isInVisibleLocation(NotificationEntry notificationEntry) {
        ExpandableNotificationRow row = notificationEntry.getRow();
        ExpandableViewState viewState = row.getViewState();
        return (viewState == null || (viewState.location & 5) == 0 || row.getVisibility() != 0) ? false : true;
    }

    private void setMaxLayoutHeight(int i) {
        this.mMaxLayoutHeight = i;
        this.mShelf.setMaxLayoutHeight(i);
        updateAlgorithmHeightAndPadding();
    }

    private void updateAlgorithmHeightAndPadding() {
        this.mAmbientState.setLayoutHeight(getLayoutHeight());
        updateAlgorithmLayoutMinHeight();
        this.mAmbientState.setTopPadding(this.mTopPadding);
    }

    private void updateAlgorithmLayoutMinHeight() {
        this.mAmbientState.setLayoutMinHeight((this.mQsExpanded || isHeadsUpTransition()) ? getLayoutMinHeight() : 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateChildren() {
        boolean z;
        updateScrollStateForAddedChildren();
        this.mAmbientState.setCurrentScrollVelocity(this.mScroller.isFinished() ? 0.0f : this.mScroller.getCurrVelocity());
        this.mAmbientState.setScrollY(this.mOwnScrollY);
        this.mStackScrollAlgorithm.resetViewStates(this.mAmbientState);
        NotificationPanelViewExt notificationPanelViewExt = (NotificationPanelViewExt) NotificationCenterManager.getInstance().getExt(NotificationPanelViewExt.class);
        if (onKeyguard()) {
            NotificationStackScrollLayoutExt notificationStackScrollLayoutExt = (NotificationStackScrollLayoutExt) NotificationCenterManager.getInstance().getExt(NotificationStackScrollLayoutExt.class);
            z = notificationStackScrollLayoutExt != null && notificationStackScrollLayoutExt.hasKeyguardNotification(this);
            KeyguardUpdateMonitor.getInstance(getContext()).getKeyguardUpdateMonitorExt().updateVisibleNotification(z);
        } else {
            z = false;
        }
        if (ColorOSFeatureOption.isColorOSStyle()) {
            updateLastVisibleView();
        }
        if (!isCurrentlyAnimating() && !this.mNeedsAnimation) {
            applyCurrentState();
        } else {
            startAnimationToState();
        }
        NotificationPanelView notificationPanelView = this.mNotificationPanel;
        if (notificationPanelView != null) {
            notificationPanelView.updateNotificationCloseButtonPosition();
        }
        if (notificationPanelViewExt != null) {
            if (onKeyguard()) {
                notificationPanelViewExt.updateKeyguardNotificationState(z && this.mQsExpansionFraction < 0.2f);
            } else {
                notificationPanelViewExt.updateKeyguardNotificationState(false);
            }
        }
    }

    public int getLastRowBottomPosition() {
        NotificationShelf notificationShelf = this.mShelf;
        if (notificationShelf != null) {
            return (int) (ViewState.getFinalTranslationY(notificationShelf) + this.mShelf.getIntrinsicHeight());
        }
        int iMax = 0;
        for (int i = 0; i < getChildCount(); i++) {
            View childAt = getChildAt(i);
            if (childAt instanceof ExpandableNotificationRow) {
                ExpandableNotificationRow expandableNotificationRow = (ExpandableNotificationRow) childAt;
                NotificationGroupManager notificationGroupManager = this.mGroupManager;
                if (!(notificationGroupManager != null && notificationGroupManager.isSummaryOfSuppressedGroup(expandableNotificationRow.getStatusBarNotification())) && !expandableNotificationRow.isRemoved() && this.mLockscreenUserManager.shouldShowOnKeyguard(expandableNotificationRow.getEntry())) {
                    iMax = Math.max(iMax, expandableNotificationRow.getLocationOnScreen()[1] + expandableNotificationRow.getIntrinsicHeight());
                }
            }
        }
        return iMax;
    }

    public float getQsExpansionFraction() {
        return this.mQsExpansionFraction;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onPreDrawDuringAnimation() {
        this.mShelf.updateAppearance();
        updateClippingToTopRoundedCorner();
        if (this.mNeedsAnimation || this.mChildrenUpdateRequested) {
            return;
        }
        updateBackground();
    }

    private void updateClippingToTopRoundedCorner() {
        Float fValueOf = Float.valueOf(this.mTopPadding + this.mStackTranslation + this.mAmbientState.getExpandAnimationTopChange());
        Float fValueOf2 = Float.valueOf(fValueOf.floatValue() + this.mCornerRadius);
        boolean z = true;
        for (int i = 0; i < getChildCount(); i++) {
            ExpandableView expandableView = (ExpandableView) getChildAt(i);
            if (expandableView.getVisibility() != 8 && !(expandableView instanceof NotificationShelf)) {
                float translationY = expandableView.getTranslationY();
                float actualHeight = expandableView.getActualHeight() + translationY;
                expandableView.setDistanceToTopRoundness((!z || !isScrolledToTop()) & (((fValueOf.floatValue() > translationY ? 1 : (fValueOf.floatValue() == translationY ? 0 : -1)) > 0 && (fValueOf.floatValue() > actualHeight ? 1 : (fValueOf.floatValue() == actualHeight ? 0 : -1)) < 0) || ((fValueOf2.floatValue() > translationY ? 1 : (fValueOf2.floatValue() == translationY ? 0 : -1)) >= 0 && (fValueOf2.floatValue() > actualHeight ? 1 : (fValueOf2.floatValue() == actualHeight ? 0 : -1)) <= 0)) ? Math.max(translationY - fValueOf.floatValue(), 0.0f) : -1.0f);
                z = false;
            }
        }
    }

    private void updateScrollStateForAddedChildren() {
        int i;
        if (this.mChildrenToAddAnimated.isEmpty()) {
            return;
        }
        for (int i2 = 0; i2 < getChildCount(); i2++) {
            ExpandableView expandableView = (ExpandableView) getChildAt(i2);
            if (this.mChildrenToAddAnimated.contains(expandableView)) {
                int positionInLinearLayout = getPositionInLinearLayout(expandableView);
                float increasedPaddingAmount = expandableView.getIncreasedPaddingAmount();
                if (increasedPaddingAmount == 1.0f) {
                    i = this.mIncreasedPaddingBetweenElements;
                } else {
                    i = increasedPaddingAmount == -1.0f ? 0 : this.mPaddingBetweenElements;
                }
                int intrinsicHeight = getIntrinsicHeight(expandableView) + i;
                int i3 = this.mOwnScrollY;
                if (positionInLinearLayout < i3) {
                    setOwnScrollY(i3 + intrinsicHeight);
                }
            }
        }
        clampScrollPosition();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateForcedScroll() {
        View view = this.mForcedScroll;
        if (view != null && (!view.hasFocus() || !this.mForcedScroll.isAttachedToWindow())) {
            this.mForcedScroll = null;
        }
        View view2 = this.mForcedScroll;
        if (view2 != null) {
            ExpandableView expandableView = (ExpandableView) view2;
            int positionInLinearLayout = getPositionInLinearLayout(expandableView);
            int iTargetScrollForView = targetScrollForView(expandableView, positionInLinearLayout);
            int intrinsicHeight = positionInLinearLayout + expandableView.getIntrinsicHeight();
            int iMax = Math.max(0, Math.min(iTargetScrollForView, getScrollRange()));
            int i = this.mOwnScrollY;
            if (i < iMax || intrinsicHeight < i) {
                setOwnScrollY(iMax);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void requestChildrenUpdate() {
        if (this.mChildrenUpdateRequested) {
            return;
        }
        getViewTreeObserver().addOnPreDrawListener(this.mChildrenUpdater);
        this.mChildrenUpdateRequested = true;
        invalidate();
    }

    public int getVisibleNotificationCount() {
        int i = 0;
        for (int i2 = 0; i2 < getChildCount(); i2++) {
            View childAt = getChildAt(i2);
            if (childAt.getVisibility() != 8 && (childAt instanceof ExpandableNotificationRow)) {
                i++;
            }
        }
        return i;
    }

    public boolean isCurrentlyAnimating() {
        return this.mStateAnimator.isRunning();
    }

    private void clampScrollPosition() {
        int scrollRange = getScrollRange();
        if (scrollRange < this.mOwnScrollY) {
            setOwnScrollY(scrollRange);
        }
    }

    public int getTopPadding() {
        return this.mTopPadding;
    }

    private void setTopPadding(int i, boolean z) {
        if (this.mTopPadding != i) {
            this.mTopPadding = i;
            updateAlgorithmHeightAndPadding();
            updateContentHeight();
            if (z && this.mAnimationsEnabled && this.mIsExpanded) {
                this.mTopPaddingNeedsAnimation = true;
                this.mNeedsAnimation = true;
            }
            requestChildrenUpdate();
            notifyHeightChangeListener(null, z);
        }
    }

    public void setExpandedHeight(float f) {
        float expandTranslationStart;
        int pinnedHeadsUpHeight;
        this.mExpandedHeight = f;
        float fLerp = 0.0f;
        setIsExpanded(f > 0.0f);
        float minExpansionHeight = getMinExpansionHeight();
        if (f < minExpansionHeight) {
            Rect rect = this.mClipRect;
            rect.left = 0;
            rect.right = getWidth();
            Rect rect2 = this.mClipRect;
            rect2.top = 0;
            rect2.bottom = (int) f;
            setRequestedClipBounds(rect2);
            f = minExpansionHeight;
        } else {
            setRequestedClipBounds(null);
        }
        float appearEndPosition = getAppearEndPosition();
        float appearStartPosition = getAppearStartPosition();
        float appearFraction = 1.0f;
        boolean z = f < appearEndPosition;
        this.mAmbientState.setAppearing(z);
        if (!z) {
            if (this.mShouldShowShelfOnly) {
                pinnedHeadsUpHeight = this.mTopPadding + this.mShelf.getIntrinsicHeight();
            } else if (this.mQsExpanded) {
                int i = (this.mContentHeight - this.mTopPadding) + this.mIntrinsicPadding;
                int intrinsicHeight = this.mMaxTopPadding + this.mShelf.getIntrinsicHeight();
                if (ColorOSFeatureOption.isColorOSStyle() && !onKeyguard() && !hasActiveNotifications()) {
                    intrinsicHeight = this.mMaxTopPadding + this.mFooterView.getIntrinsicHeight();
                }
                if (i <= intrinsicHeight) {
                    pinnedHeadsUpHeight = intrinsicHeight;
                } else {
                    f = NotificationUtils.interpolate(i, intrinsicHeight, this.mQsExpansionFraction);
                    pinnedHeadsUpHeight = (int) f;
                }
            } else {
                pinnedHeadsUpHeight = (int) f;
            }
        } else {
            appearFraction = getAppearFraction(f);
            if (appearFraction >= 0.0f) {
                expandTranslationStart = NotificationUtils.interpolate(getExpandTranslationStart(), 0.0f, appearFraction);
            } else {
                expandTranslationStart = (f - appearStartPosition) + getExpandTranslationStart();
            }
            if (isHeadsUpTransition()) {
                pinnedHeadsUpHeight = getFirstVisibleSection().getFirstVisibleChild().getPinnedHeadsUpHeight();
                fLerp = MathUtils.lerp(this.mHeadsUpInset - this.mTopPadding, 0.0f, appearFraction);
            } else {
                pinnedHeadsUpHeight = (int) (f - expandTranslationStart);
                fLerp = expandTranslationStart;
            }
        }
        if (pinnedHeadsUpHeight != this.mCurrentStackHeight) {
            this.mCurrentStackHeight = pinnedHeadsUpHeight;
            updateAlgorithmHeightAndPadding();
            requestChildrenUpdate();
        }
        setStackTranslation(fLerp);
        for (int i2 = 0; i2 < this.mExpandedHeightListeners.size(); i2++) {
            this.mExpandedHeightListeners.get(i2).accept(Float.valueOf(this.mExpandedHeight), Float.valueOf(appearFraction));
        }
    }

    private void setRequestedClipBounds(Rect rect) {
        this.mRequestedClipBounds = rect;
        updateClipping();
    }

    public int getIntrinsicContentHeight() {
        return this.mIntrinsicContentHeight;
    }

    public void updateClipping() {
        boolean z = true;
        boolean z2 = (this.mRequestedClipBounds == null || this.mInHeadsUpPinnedMode || this.mHeadsUpAnimatingAway) ? false : true;
        if (this.mIsClipped != z2) {
            this.mIsClipped = z2;
        }
        if (!this.mPulsing && this.mAmbientState.isFullyDark()) {
            setClipBounds(null);
        } else {
            if (this.mAmbientState.isDarkAtAll()) {
                invalidateOutline();
            } else if (z2) {
                setClipBounds(this.mRequestedClipBounds);
            } else {
                setClipBounds(null);
            }
            setClipToOutline(z);
        }
        z = false;
        setClipToOutline(z);
    }

    private float getExpandTranslationStart() {
        return ((-this.mTopPadding) + getMinExpansionHeight()) - this.mShelf.getIntrinsicHeight();
    }

    private float getAppearStartPosition() {
        if (isHeadsUpTransition()) {
            return this.mHeadsUpInset + getFirstVisibleSection().getFirstVisibleChild().getPinnedHeadsUpHeight();
        }
        return getMinExpansionHeight();
    }

    private int getTopHeadsUpPinnedHeight() {
        NotificationEntry groupSummary;
        NotificationEntry topEntry = this.mHeadsUpManager.getTopEntry();
        if (topEntry == null) {
            return 0;
        }
        ExpandableNotificationRow row = topEntry.getRow();
        if (row.isChildInGroup() && (groupSummary = this.mGroupManager.getGroupSummary(row.getStatusBarNotification())) != null) {
            row = groupSummary.getRow();
        }
        return row.getPinnedHeadsUpHeight();
    }

    public float getAppearEndPosition() {
        int notGoneChildCount = getNotGoneChildCount();
        int height = 0;
        if (this.mEmptyShadeView.getVisibility() == 8 && notGoneChildCount != 0) {
            if (isHeadsUpTransition() || (this.mHeadsUpManager.hasPinnedHeadsUp() && !this.mAmbientState.isDark())) {
                height = getTopHeadsUpPinnedHeight();
            } else if (notGoneChildCount >= 1 && this.mShelf.getVisibility() != 8) {
                height = 0 + this.mShelf.getIntrinsicHeight();
            }
        } else if (!ColorOSFeatureOption.isColorOSStyle()) {
            height = this.mEmptyShadeView.getHeight();
        }
        return height + (onKeyguard() ? this.mTopPadding : this.mIntrinsicPadding);
    }

    public boolean isHeadsUpTransition() {
        NotificationSection firstVisibleSection = getFirstVisibleSection();
        return this.mTrackingHeadsUp && firstVisibleSection != null && firstVisibleSection.getFirstVisibleChild().isAboveShelf();
    }

    public float getAppearFraction(float f) {
        float appearEndPosition = getAppearEndPosition();
        float appearStartPosition = getAppearStartPosition();
        return (f - appearStartPosition) / (appearEndPosition - appearStartPosition);
    }

    public float getStackTranslation() {
        return this.mStackTranslation;
    }

    private void setStackTranslation(float f) {
        if (f != this.mStackTranslation) {
            this.mStackTranslation = f;
            this.mAmbientState.setStackTranslation(f);
            requestChildrenUpdate();
        }
    }

    public int getLayoutHeight() {
        return Math.min(this.mMaxLayoutHeight, this.mCurrentStackHeight);
    }

    public int getFirstItemMinHeight() {
        ExpandableView firstChildNotGone = getFirstChildNotGone();
        return firstChildNotGone != null ? firstChildNotGone.getMinHeight() : this.mCollapsedSize;
    }

    public void setQsContainer(ViewGroup viewGroup) {
        this.mQsContainer = viewGroup;
    }

    public static boolean isPinnedHeadsUp(View view) {
        if (!(view instanceof ExpandableNotificationRow)) {
            return false;
        }
        ExpandableNotificationRow expandableNotificationRow = (ExpandableNotificationRow) view;
        return expandableNotificationRow.isHeadsUp() && expandableNotificationRow.isPinned();
    }

    public static boolean isHeadsUp(View view) {
        if (view instanceof ExpandableNotificationRow) {
            return ((ExpandableNotificationRow) view).isHeadsUp();
        }
        return false;
    }

    public ExpandableView getClosestChildAtRawPosition(float f, float f2) {
        getLocationOnScreen(this.mTempInt2);
        float f3 = f2 - this.mTempInt2[1];
        int childCount = getChildCount();
        ExpandableView expandableView = null;
        float f4 = Float.MAX_VALUE;
        for (int i = 0; i < childCount; i++) {
            ExpandableView expandableView2 = (ExpandableView) getChildAt(i);
            if (expandableView2.getVisibility() != 8 && !(expandableView2 instanceof StackScrollerDecorView)) {
                float translationY = expandableView2.getTranslationY();
                float fMin = Math.min(Math.abs((expandableView2.getClipTopAmount() + translationY) - f3), Math.abs(((translationY + expandableView2.getActualHeight()) - expandableView2.getClipBottomAmount()) - f3));
                if (fMin < f4) {
                    expandableView = expandableView2;
                    f4 = fMin;
                }
            }
        }
        return expandableView;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public ExpandableView getChildAtPosition(float f, float f2) {
        return getChildAtPosition(f, f2, true);
    }

    private ExpandableView getChildAtPosition(float f, float f2, boolean z) {
        int childCount = getChildCount();
        for (int i = 0; i < childCount; i++) {
            ExpandableView expandableView = (ExpandableView) getChildAt(i);
            if (expandableView.getVisibility() == 0 && !(expandableView instanceof StackScrollerDecorView)) {
                float translationY = expandableView.getTranslationY();
                float clipTopAmount = expandableView.getClipTopAmount() + translationY;
                float actualHeight = (expandableView.getActualHeight() + translationY) - expandableView.getClipBottomAmount();
                int width = getWidth();
                if ((actualHeight - clipTopAmount >= this.mMinInteractionHeight || !z) && f2 >= clipTopAmount && f2 <= actualHeight && f >= 0 && f <= width) {
                    if (!(expandableView instanceof ExpandableNotificationRow)) {
                        return expandableView;
                    }
                    ExpandableNotificationRow expandableNotificationRow = (ExpandableNotificationRow) expandableView;
                    NotificationEntry entry = expandableNotificationRow.getEntry();
                    if (this.mIsExpanded || !expandableNotificationRow.isHeadsUp() || !expandableNotificationRow.isPinned() || this.mHeadsUpManager.getTopEntry().getRow() == expandableNotificationRow || this.mGroupManager.getGroupSummary(this.mHeadsUpManager.getTopEntry().notification) == entry) {
                        return expandableNotificationRow.getViewAtPosition(f2 - translationY);
                    }
                }
            }
        }
        return null;
    }

    public ExpandableView getChildAtRawPosition(float f, float f2) {
        getLocationOnScreen(this.mTempInt2);
        int[] iArr = this.mTempInt2;
        return getChildAtPosition(f - iArr[0], f2 - iArr[1]);
    }

    public void setScrollingEnabled(boolean z) {
        this.mScrollingEnabled = z;
    }

    public void lockScrollTo(View view) {
        if (this.mForcedScroll == view) {
            return;
        }
        this.mForcedScroll = view;
        scrollTo(view);
    }

    public boolean scrollTo(View view) {
        ExpandableView expandableView = (ExpandableView) view;
        int positionInLinearLayout = getPositionInLinearLayout(view);
        int iTargetScrollForView = targetScrollForView(expandableView, positionInLinearLayout);
        int intrinsicHeight = positionInLinearLayout + expandableView.getIntrinsicHeight();
        int i = this.mOwnScrollY;
        if (i >= iTargetScrollForView && intrinsicHeight >= i) {
            return false;
        }
        OverScroller overScroller = this.mScroller;
        int i2 = this.mScrollX;
        int i3 = this.mOwnScrollY;
        overScroller.startScroll(i2, i3, 0, iTargetScrollForView - i3);
        this.mDontReportNextOverScroll = true;
        lambda$new$1$NotificationStackScrollLayout();
        return true;
    }

    private int targetScrollForView(ExpandableView expandableView, int i) {
        return (((i + expandableView.getIntrinsicHeight()) + getImeInset()) - getHeight()) + ((isExpanded() || !isPinnedHeadsUp(expandableView)) ? getTopPadding() : this.mHeadsUpInset);
    }

    @Override // android.view.View
    public WindowInsets onApplyWindowInsets(WindowInsets windowInsets) {
        this.mBottomInset = windowInsets.getSystemWindowInsetBottom();
        if (this.mOwnScrollY > getScrollRange()) {
            removeCallbacks(this.mReclamp);
            postDelayed(this.mReclamp, 50L);
        } else {
            View view = this.mForcedScroll;
            if (view != null) {
                scrollTo(view);
            }
        }
        return windowInsets;
    }

    public void setExpandingEnabled(boolean z) {
        this.mExpandHelper.setEnabled(z);
    }

    private boolean isScrollingEnabled() {
        return this.mScrollingEnabled;
    }

    public boolean onKeyguard() {
        return this.mStatusBarState == 1;
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        this.mStatusBarHeight = getResources().getDimensionPixelOffset(R.dimen.status_bar_height);
        this.mSwipeHelper.setDensityScale(getResources().getDisplayMetrics().density);
        this.mSwipeHelper.setPagingTouchSlop(ViewConfiguration.get(getContext()).getScaledPagingTouchSlop());
        initView(getContext());
    }

    public void dismissViewAnimated(View view, Runnable runnable, int i, long j) {
        this.mSwipeHelper.dismissChild(view, 0.0f, runnable, i, true, j, true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void snapViewIfNeeded(NotificationEntry notificationEntry) {
        ExpandableNotificationRow row = notificationEntry.getRow();
        boolean z = this.mIsExpanded || isPinnedHeadsUp(row);
        if (row.getProvider() != null) {
            this.mSwipeHelper.snapChildIfNeeded(row, z, row.getProvider().isMenuVisible() ? row.getTranslation() : 0.0f);
        }
    }

    private float overScrollUp(int i, int i2) {
        int iMax = Math.max(i, 0);
        float currentOverScrollAmount = getCurrentOverScrollAmount(true);
        float f = currentOverScrollAmount - iMax;
        if (currentOverScrollAmount > 0.0f) {
            setOverScrollAmount(f, true, false);
        }
        float f2 = f < 0.0f ? -f : 0.0f;
        float f3 = this.mOwnScrollY + f2;
        float f4 = i2;
        if (f3 <= f4) {
            return f2;
        }
        if (!this.mExpandedInThisMotion) {
            setOverScrolledPixels((getCurrentOverScrolledPixels(false) + f3) - f4, false, false);
        }
        setOwnScrollY(i2);
        return 0.0f;
    }

    private float overScrollDown(int i) {
        int iMin = Math.min(i, 0);
        float currentOverScrollAmount = getCurrentOverScrollAmount(false);
        float f = iMin + currentOverScrollAmount;
        if (currentOverScrollAmount > 0.0f) {
            setOverScrollAmount(f, false, false);
        }
        if (f >= 0.0f) {
            f = 0.0f;
        }
        float f2 = this.mOwnScrollY + f;
        if (f2 >= 0.0f) {
            return f;
        }
        setOverScrolledPixels(getCurrentOverScrolledPixels(true) - f2, true, false);
        setOwnScrollY(0);
        return 0.0f;
    }

    private void initVelocityTrackerIfNotExists() {
        if (this.mVelocityTracker == null) {
            this.mVelocityTracker = VelocityTracker.obtain();
        }
    }

    private void recycleVelocityTracker() {
        VelocityTracker velocityTracker = this.mVelocityTracker;
        if (velocityTracker != null) {
            velocityTracker.recycle();
            this.mVelocityTracker = null;
        }
    }

    private void initOrResetVelocityTracker() {
        VelocityTracker velocityTracker = this.mVelocityTracker;
        if (velocityTracker == null) {
            this.mVelocityTracker = VelocityTracker.obtain();
        } else {
            velocityTracker.clear();
        }
    }

    public void setFinishScrollingCallback(Runnable runnable) {
        this.mFinishScrollingCallback = runnable;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: animateScroll, reason: merged with bridge method [inline-methods] */
    public void lambda$new$1$NotificationStackScrollLayout() {
        if (this.mScroller.computeScrollOffset()) {
            int i = this.mOwnScrollY;
            int currY = this.mScroller.getCurrY();
            if (i != currY) {
                int scrollRange = getScrollRange();
                if ((currY < 0 && i >= 0) || (currY > scrollRange && i <= scrollRange)) {
                    setMaxOverScrollFromCurrentVelocity();
                }
                if (this.mDontClampNextScroll) {
                    scrollRange = Math.max(scrollRange, i);
                }
                customOverScrollBy(currY - i, i, scrollRange, (int) this.mMaxOverScroll);
            }
            postOnAnimation(this.mReflingAndAnimateScroll);
            return;
        }
        this.mDontClampNextScroll = false;
        Runnable runnable = this.mFinishScrollingCallback;
        if (runnable != null) {
            runnable.run();
        }
    }

    private void setMaxOverScrollFromCurrentVelocity() {
        float currVelocity = this.mScroller.getCurrVelocity();
        if (currVelocity >= this.mMinimumVelocity) {
            this.mMaxOverScroll = (Math.abs(currVelocity) / 1000.0f) * this.mOverflingDistance;
        }
    }

    private void customOverScrollBy(int i, int i2, int i3, int i4) {
        int i5 = i2 + i;
        int i6 = -i4;
        int i7 = i3 + i4;
        boolean z = true;
        if (i5 > i7) {
            i6 = i7;
        } else if (i5 >= i6) {
            z = false;
            i6 = i5;
        }
        onCustomOverScrolled(i6, z);
    }

    public void setOverScrolledPixels(float f, boolean z, boolean z2) {
        setOverScrollAmount(f * getRubberBandFactor(z), z, z2, true);
    }

    public void setOverScrollAmount(float f, boolean z, boolean z2) {
        setOverScrollAmount(f, z, z2, true);
    }

    public void setOverScrollAmount(float f, boolean z, boolean z2, boolean z3) {
        setOverScrollAmount(f, z, z2, z3, isRubberbanded(z));
    }

    public void setOverScrollAmount(float f, boolean z, boolean z2, boolean z3, boolean z4) {
        if (z3) {
            this.mStateAnimator.cancelOverScrollAnimators(z);
        }
        setOverScrollAmountInternal(f, z, z2, z4);
    }

    private void setOverScrollAmountInternal(float f, boolean z, boolean z2, boolean z3) {
        float fMax = Math.max(0.0f, f);
        if (z2) {
            this.mStateAnimator.animateOverScrollToAmount(fMax, z, z3);
            return;
        }
        setOverScrolledPixels(fMax / getRubberBandFactor(z), z);
        this.mAmbientState.setOverScrollAmount(fMax, z);
        if (z) {
            notifyOverscrollTopListener(fMax, z3);
        }
        requestChildrenUpdate();
    }

    private void notifyOverscrollTopListener(float f, boolean z) {
        this.mExpandHelper.onlyObserveMovements(f > 1.0f);
        if (this.mDontReportNextOverScroll) {
            this.mDontReportNextOverScroll = false;
            return;
        }
        OnOverscrollTopChangedListener onOverscrollTopChangedListener = this.mOverscrollTopChangedListener;
        if (onOverscrollTopChangedListener != null) {
            onOverscrollTopChangedListener.onOverscrollTopChanged(f, z);
        }
    }

    public void setOverscrollTopChangedListener(OnOverscrollTopChangedListener onOverscrollTopChangedListener) {
        this.mOverscrollTopChangedListener = onOverscrollTopChangedListener;
    }

    public float getCurrentOverScrollAmount(boolean z) {
        return this.mAmbientState.getOverScrollAmount(z);
    }

    public float getCurrentOverScrolledPixels(boolean z) {
        return z ? this.mOverScrolledTopPixels : this.mOverScrolledBottomPixels;
    }

    private void setOverScrolledPixels(float f, boolean z) {
        if (z) {
            this.mOverScrolledTopPixels = f;
            return;
        }
        if (ColorOSFeatureOption.isColorOSStyle() && this.mOverScrolledBottomPixels != f) {
            postParentInvalidate();
        }
        this.mOverScrolledBottomPixels = f;
    }

    private void onCustomOverScrolledBy(int i, boolean z) {
        int i2;
        this.mScrollAnchorViewY -= i;
        if (!this.mScroller.isFinished()) {
            if (z) {
                springBack();
            } else {
                float currentOverScrollAmount = getCurrentOverScrollAmount(true);
                if (isScrolledToTop() && (i2 = this.mScrollAnchorViewY) > 0) {
                    notifyOverscrollTopListener(i2, isRubberbanded(true));
                } else {
                    notifyOverscrollTopListener(currentOverScrollAmount, isRubberbanded(true));
                }
            }
        }
        updateScrollAnchor();
        updateOnScrollChange();
    }

    private void onCustomOverScrolled(int i, boolean z) {
        if (!this.mScroller.isFinished()) {
            setOwnScrollY(i);
            if (z) {
                springBack();
                return;
            }
            float currentOverScrollAmount = getCurrentOverScrollAmount(true);
            int i2 = this.mOwnScrollY;
            if (i2 < 0) {
                notifyOverscrollTopListener(-i2, isRubberbanded(true));
                return;
            } else {
                notifyOverscrollTopListener(currentOverScrollAmount, isRubberbanded(true));
                return;
            }
        }
        setOwnScrollY(i);
    }

    private void springBack() {
        float f;
        boolean z;
        int scrollRange = getScrollRange();
        boolean z2 = this.mOwnScrollY <= 0;
        boolean z3 = this.mOwnScrollY >= scrollRange;
        if (z2 || z3) {
            if (z2) {
                f = -this.mOwnScrollY;
                setOwnScrollY(0);
                this.mDontReportNextOverScroll = true;
                z = true;
            } else {
                float f2 = this.mOwnScrollY - scrollRange;
                setOwnScrollY(scrollRange);
                f = f2;
                z = false;
            }
            setOverScrollAmount(f, z, false);
            setOverScrollAmount(0.0f, z, true);
            this.mScroller.forceFinished(true);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getScrollRange() {
        int topHeadsUpPinnedHeight = this.mContentHeight;
        if (!isExpanded() && this.mHeadsUpManager.hasPinnedHeadsUp()) {
            topHeadsUpPinnedHeight = this.mHeadsUpInset + getTopHeadsUpPinnedHeight();
        }
        int iMax = Math.max(0, topHeadsUpPinnedHeight - this.mMaxLayoutHeight);
        int imeInset = getImeInset();
        return iMax + Math.min(imeInset, Math.max(0, topHeadsUpPinnedHeight - (getHeight() - imeInset)));
    }

    private int getImeInset() {
        return Math.max(0, this.mBottomInset - (getRootView().getHeight() - getHeight()));
    }

    public ExpandableView getFirstChildNotGone() {
        int childCount = getChildCount();
        for (int i = 0; i < childCount; i++) {
            View childAt = getChildAt(i);
            if (childAt.getVisibility() != 8 && childAt != this.mShelf) {
                return (ExpandableView) childAt;
            }
        }
        return null;
    }

    public ExpandableView getViewBeforeView(ExpandableView expandableView) {
        int childCount = getChildCount();
        ExpandableView expandableView2 = null;
        for (int i = 0; i < childCount; i++) {
            View childAt = getChildAt(i);
            if (childAt == expandableView) {
                return expandableView2;
            }
            if (childAt.getVisibility() != 8) {
                expandableView2 = (ExpandableView) childAt;
            }
        }
        return null;
    }

    private View getFirstChildBelowTranlsationY(float f, boolean z) {
        int childCount = getChildCount();
        for (int i = 0; i < childCount; i++) {
            View childAt = getChildAt(i);
            if (childAt.getVisibility() != 8) {
                float translationY = childAt.getTranslationY();
                if (translationY >= f) {
                    return childAt;
                }
                if (!z && (childAt instanceof ExpandableNotificationRow)) {
                    ExpandableNotificationRow expandableNotificationRow = (ExpandableNotificationRow) childAt;
                    if (expandableNotificationRow.isSummaryWithChildren() && expandableNotificationRow.areChildrenExpanded()) {
                        List<ExpandableNotificationRow> notificationChildren = expandableNotificationRow.getNotificationChildren();
                        for (int i2 = 0; i2 < notificationChildren.size(); i2++) {
                            ExpandableNotificationRow expandableNotificationRow2 = notificationChildren.get(i2);
                            if (expandableNotificationRow2.getTranslationY() + translationY >= f) {
                                return expandableNotificationRow2;
                            }
                        }
                    }
                }
            }
        }
        return null;
    }

    public ExpandableView getLastChildNotGone() {
        for (int childCount = getChildCount() - 1; childCount >= 0; childCount--) {
            View childAt = getChildAt(childCount);
            if (childAt.getVisibility() != 8 && childAt != this.mShelf) {
                return (ExpandableView) childAt;
            }
        }
        return null;
    }

    private ExpandableNotificationRow getLastRowNotGone() {
        for (int childCount = getChildCount() - 1; childCount >= 0; childCount--) {
            View childAt = getChildAt(childCount);
            if ((childAt instanceof ExpandableNotificationRow) && childAt.getVisibility() != 8) {
                return (ExpandableNotificationRow) childAt;
            }
        }
        return null;
    }

    public int getNotGoneChildCount() {
        int childCount = getChildCount();
        int i = 0;
        for (int i2 = 0; i2 < childCount; i2++) {
            ExpandableView expandableView = (ExpandableView) getChildAt(i2);
            if (expandableView.getVisibility() != 8 && !expandableView.willBeGone() && expandableView != this.mShelf) {
                i++;
            }
        }
        return i;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateContentHeight() {
        int iInterpolate;
        float fInterpolate;
        float f = this.mPaddingBetweenElements;
        int i = this.mMaxDisplayedNotifications;
        float f2 = f;
        float f3 = 0.0f;
        int i2 = 0;
        int intrinsicHeight = 0;
        boolean z = false;
        for (int i3 = 0; i3 < getChildCount(); i3++) {
            ExpandableView expandableView = (ExpandableView) getChildAt(i3);
            boolean z2 = expandableView == this.mFooterView && onKeyguard();
            if (expandableView.getVisibility() != 8 && !expandableView.hasNoContentHeight() && !z2) {
                if (i != -1 && i2 >= i) {
                    expandableView = this.mShelf;
                    z = true;
                }
                float increasedPaddingAmount = expandableView.getIncreasedPaddingAmount();
                if (increasedPaddingAmount >= 0.0f) {
                    fInterpolate = (int) NotificationUtils.interpolate(f2, this.mIncreasedPaddingBetweenElements, increasedPaddingAmount);
                    iInterpolate = (int) NotificationUtils.interpolate(this.mPaddingBetweenElements, this.mIncreasedPaddingBetweenElements, increasedPaddingAmount);
                } else {
                    iInterpolate = (int) NotificationUtils.interpolate(0.0f, this.mPaddingBetweenElements, 1.0f + increasedPaddingAmount);
                    fInterpolate = f3 > 0.0f ? (int) NotificationUtils.interpolate(iInterpolate, this.mIncreasedPaddingBetweenElements, f3) : iInterpolate;
                }
                f2 = iInterpolate;
                if (intrinsicHeight != 0) {
                    intrinsicHeight = (int) (intrinsicHeight + fInterpolate);
                }
                intrinsicHeight += expandableView.getIntrinsicHeight();
                i2++;
                if (z) {
                    break;
                } else {
                    f3 = increasedPaddingAmount;
                }
            }
        }
        this.mIntrinsicContentHeight = intrinsicHeight;
        this.mContentHeight = intrinsicHeight + this.mTopPadding + this.mBottomMargin;
        updateScrollability();
        clampScrollPosition();
        this.mAmbientState.setLayoutMaxHeight(this.mContentHeight);
    }

    @Override // com.android.systemui.statusbar.notification.stack.NotificationListContainer
    public boolean hasPulsingNotifications() {
        return this.mPulsing;
    }

    private void updateScrollability() {
        boolean z = !this.mQsExpanded && getScrollRange() > 0;
        if (z != this.mScrollable) {
            this.mScrollable = z;
            setFocusable(z);
            updateForwardAndBackwardScrollability();
        }
    }

    private void updateForwardAndBackwardScrollability() {
        boolean z = true;
        boolean z2 = this.mScrollable && !isScrolledToBottom();
        boolean z3 = this.mScrollable && !isScrolledToTop();
        if (z2 == this.mForwardScrollable && z3 == this.mBackwardScrollable) {
            z = false;
        }
        this.mForwardScrollable = z2;
        this.mBackwardScrollable = z3;
        if (z) {
            sendAccessibilityEvent(2048);
        }
    }

    private void updateBackground() {
        if (!this.mShouldDrawNotificationBackground || this.mAmbientState.isFullyDark()) {
            return;
        }
        updateBackgroundBounds();
        if (didSectionBoundsChange()) {
            boolean z = this.mAnimateNextSectionBoundsChange || this.mAnimateNextBackgroundTop || this.mAnimateNextBackgroundBottom || areSectionBoundsAnimating();
            if (!isExpanded()) {
                abortBackgroundAnimators();
                z = false;
            }
            if (z) {
                startBackgroundAnimation();
            } else {
                for (NotificationSection notificationSection : this.mSections) {
                    notificationSection.resetCurrentBounds();
                }
                invalidate();
            }
        } else {
            abortBackgroundAnimators();
        }
        this.mAnimateNextBackgroundTop = false;
        this.mAnimateNextBackgroundBottom = false;
        this.mAnimateNextSectionBoundsChange = false;
    }

    private void abortBackgroundAnimators() {
        for (NotificationSection notificationSection : this.mSections) {
            notificationSection.cancelAnimators();
        }
    }

    private boolean didSectionBoundsChange() {
        for (NotificationSection notificationSection : this.mSections) {
            if (notificationSection.didBoundsChange()) {
                return true;
            }
        }
        return false;
    }

    private boolean areSectionBoundsAnimating() {
        for (NotificationSection notificationSection : this.mSections) {
            if (notificationSection.areBoundsAnimating()) {
                return true;
            }
        }
        return false;
    }

    private void startBackgroundAnimation() {
        NotificationSection firstVisibleSection = getFirstVisibleSection();
        NotificationSection lastVisibleSection = getLastVisibleSection();
        NotificationSection[] notificationSectionArr = this.mSections;
        int length = notificationSectionArr.length;
        for (int i = 0; i < length; i++) {
            NotificationSection notificationSection = notificationSectionArr[i];
            notificationSection.startBackgroundAnimation(notificationSection == firstVisibleSection ? this.mAnimateNextBackgroundTop : this.mAnimateNextSectionBoundsChange, notificationSection == lastVisibleSection ? this.mAnimateNextBackgroundBottom : this.mAnimateNextSectionBoundsChange);
        }
    }

    private void updateBackgroundBounds() {
        int i;
        int finalTranslationY;
        float finalTranslationY2;
        int intrinsicHeight;
        int i2 = this.mSidePaddings;
        int width = getWidth() - this.mSidePaddings;
        if (ColorOSFeatureOption.isColorOSStyle()) {
            width = getWidth();
            i2 = 0;
        }
        for (NotificationSection notificationSection : this.mSections) {
            notificationSection.getBounds().left = i2;
            notificationSection.getBounds().right = width;
        }
        if (!this.mIsExpanded) {
            for (NotificationSection notificationSection2 : this.mSections) {
                notificationSection2.getBounds().top = 0;
                notificationSection2.getBounds().bottom = 0;
            }
            return;
        }
        NotificationSection lastVisibleSection = getLastVisibleSection();
        if (this.mStatusBarState != 1) {
            i = (int) (this.mTopPadding + this.mStackTranslation);
        } else if (lastVisibleSection == null) {
            i = this.mTopPadding;
        } else {
            NotificationSection firstVisibleSection = getFirstVisibleSection();
            firstVisibleSection.updateBounds(0, 0, false);
            i = firstVisibleSection.getBounds().top;
        }
        boolean z = this.mAmbientPulseManager.getAllEntries().count() <= 1;
        NotificationSection[] notificationSectionArr = this.mSections;
        int length = notificationSectionArr.length;
        boolean z2 = z;
        int iUpdateBounds = i;
        int i3 = 0;
        while (i3 < length) {
            NotificationSection notificationSection3 = notificationSectionArr[i3];
            if (notificationSection3 == lastVisibleSection) {
                if (ColorOSFeatureOption.isColorOSStyle()) {
                    finalTranslationY = (int) ViewState.getFinalTranslationY(this.mShelf);
                    if (onKeyguard()) {
                        finalTranslationY2 = ViewState.getFinalTranslationY(this.mShelf);
                        intrinsicHeight = this.mShelf.getIntrinsicHeight();
                    }
                } else {
                    finalTranslationY2 = ViewState.getFinalTranslationY(this.mShelf);
                    intrinsicHeight = this.mShelf.getIntrinsicHeight();
                }
                finalTranslationY = (int) (finalTranslationY2 + intrinsicHeight);
            } else {
                finalTranslationY = iUpdateBounds;
            }
            iUpdateBounds = notificationSection3.updateBounds(iUpdateBounds, finalTranslationY, z2);
            i3++;
            z2 = false;
        }
    }

    private NotificationSection getFirstVisibleSection() {
        for (NotificationSection notificationSection : this.mSections) {
            if (notificationSection.getFirstVisibleChild() != null) {
                return notificationSection;
            }
        }
        return null;
    }

    private NotificationSection getLastVisibleSection() {
        for (int length = this.mSections.length - 1; length >= 0; length--) {
            NotificationSection notificationSection = this.mSections[length];
            if (notificationSection.getLastVisibleChild() != null) {
                return notificationSection;
            }
        }
        return null;
    }

    private ActivatableNotificationView getLastChildWithBackground() {
        for (int childCount = getChildCount() - 1; childCount >= 0; childCount--) {
            View childAt = getChildAt(childCount);
            if (childAt.getVisibility() != 8 && (childAt instanceof ActivatableNotificationView) && childAt != this.mShelf) {
                return (ActivatableNotificationView) childAt;
            }
        }
        return null;
    }

    private ActivatableNotificationView getFirstChildWithBackground() {
        int childCount = getChildCount();
        for (int i = 0; i < childCount; i++) {
            View childAt = getChildAt(i);
            if (childAt.getVisibility() != 8 && (childAt instanceof ActivatableNotificationView) && childAt != this.mShelf) {
                return (ActivatableNotificationView) childAt;
            }
        }
        return null;
    }

    protected void fling(int i) {
        if (getChildCount() > 0) {
            float currentOverScrollAmount = getCurrentOverScrollAmount(true);
            float currentOverScrollAmount2 = getCurrentOverScrollAmount(false);
            if (i < 0 && currentOverScrollAmount > 0.0f) {
                setOwnScrollY(this.mOwnScrollY - ((int) currentOverScrollAmount));
                this.mDontReportNextOverScroll = true;
                setOverScrollAmount(0.0f, true, false);
                this.mMaxOverScroll = ((Math.abs(i) / 1000.0f) * getRubberBandFactor(true) * this.mOverflingDistance) + currentOverScrollAmount;
            } else if (i > 0 && currentOverScrollAmount2 > 0.0f) {
                setOwnScrollY((int) (this.mOwnScrollY + currentOverScrollAmount2));
                setOverScrollAmount(0.0f, false, false);
                this.mMaxOverScroll = ((Math.abs(i) / 1000.0f) * getRubberBandFactor(false) * this.mOverflingDistance) + currentOverScrollAmount2;
            } else {
                this.mMaxOverScroll = 0.0f;
            }
            int iMax = Math.max(0, getScrollRange());
            if (this.mExpandedInThisMotion) {
                iMax = Math.min(iMax, this.mMaxScrollAfterExpand);
            }
            int i2 = iMax;
            OverScroller overScroller = this.mScroller;
            int i3 = this.mScrollX;
            int i4 = this.mOwnScrollY;
            overScroller.fling(i3, i4, 1, i, 0, 0, 0, i2, 0, (!this.mExpandedInThisMotion || i4 < 0) ? 1073741823 : 0);
            lambda$new$1$NotificationStackScrollLayout();
        }
    }

    private void flingScroller(int i) {
        this.mIsScrollerBoundSet = false;
        maybeFlingScroller(i, true);
    }

    private void maybeFlingScroller(int i, boolean z) {
        int i2;
        int i3;
        if (i < 0) {
            int maxNegativeScrollAmount = getMaxNegativeScrollAmount();
            if (maxNegativeScrollAmount > Integer.MIN_VALUE) {
                this.mIsScrollerBoundSet = true;
            }
            i3 = Integer.MAX_VALUE;
            i2 = maxNegativeScrollAmount;
        } else {
            int maxPositiveScrollAmount = getMaxPositiveScrollAmount();
            if (maxPositiveScrollAmount < Integer.MAX_VALUE) {
                this.mIsScrollerBoundSet = true;
            }
            i2 = Integer.MIN_VALUE;
            i3 = maxPositiveScrollAmount;
        }
        if (this.mIsScrollerBoundSet || z) {
            this.mLastScrollerY = 0;
            this.mScroller.fling(0, 0, 1, i, 0, 0, i2, i3, 0, (!this.mExpandedInThisMotion || isScrolledToTop()) ? 1073741823 : 0);
        }
    }

    private int getMaxPositiveScrollAmount() {
        ExpandableNotificationRow lastRowNotGone = getLastRowNotGone();
        if (this.mScrollAnchorView == null || lastRowNotGone == null || lastRowNotGone.isInShelf()) {
            return Integer.MAX_VALUE;
        }
        return (int) ((((lastRowNotGone.getTranslationY() + lastRowNotGone.getActualHeight()) - this.mScrollAnchorView.getTranslationY()) + this.mScrollAnchorViewY) - ((this.mMaxLayoutHeight - getIntrinsicPadding()) - this.mFooterView.getActualHeight()));
    }

    private int getMaxNegativeScrollAmount() {
        ExpandableView firstChildNotGone = getFirstChildNotGone();
        View view = this.mScrollAnchorView;
        if (view == null || firstChildNotGone == null) {
            return Integer.MIN_VALUE;
        }
        return (int) (-((view.getTranslationY() - firstChildNotGone.getTranslationY()) - this.mScrollAnchorViewY));
    }

    private void maybeReflingScroller() {
        if (this.mIsScrollerBoundSet) {
            return;
        }
        maybeFlingScroller((int) Math.signum(this.mScroller.getCurrVelocity()), false);
    }

    private boolean shouldOverScrollFling(int i) {
        return this.mScrolledToTopOnFirstDown && !this.mExpandedInThisMotion && getCurrentOverScrollAmount(true) > this.mMinTopOverScrollToEscape && i > 0;
    }

    public void updateTopPadding(float f, boolean z, boolean z2) {
        int iClampPadding = (int) f;
        int layoutMinHeight = getLayoutMinHeight() + iClampPadding;
        if (layoutMinHeight > getHeight()) {
            this.mTopPaddingOverflow = layoutMinHeight - getHeight();
        } else {
            this.mTopPaddingOverflow = 0.0f;
        }
        if (!z2) {
            iClampPadding = clampPadding(iClampPadding);
        }
        setTopPadding(iClampPadding, z);
        setExpandedHeight(this.mExpandedHeight);
    }

    public void setMaxTopPadding(int i) {
        this.mMaxTopPadding = i;
    }

    public int getLayoutMinHeight() {
        if (isHeadsUpTransition()) {
            return getTopHeadsUpPinnedHeight();
        }
        if (this.mShelf.getVisibility() == 8) {
            return 0;
        }
        return this.mShelf.getIntrinsicHeight();
    }

    public float getTopPaddingOverflow() {
        return this.mTopPaddingOverflow;
    }

    public int getPeekHeight() {
        ExpandableView firstChildNotGone = getFirstChildNotGone();
        int collapsedHeight = firstChildNotGone != null ? firstChildNotGone.getCollapsedHeight() : this.mCollapsedSize;
        int intrinsicHeight = 0;
        if (getLastVisibleSection() != null && this.mShelf.getVisibility() != 8) {
            intrinsicHeight = this.mShelf.getIntrinsicHeight();
        }
        return this.mIntrinsicPadding + collapsedHeight + intrinsicHeight;
    }

    private int clampPadding(int i) {
        return Math.max(i, this.mIntrinsicPadding);
    }

    public float getRubberBandFactor(boolean z) {
        if (!z) {
            return RUBBER_BAND_FACTOR_NORMAL;
        }
        if (this.mExpandedInThisMotion) {
            return RUBBER_BAND_FACTOR_AFTER_EXPAND;
        }
        if (this.mIsExpansionChanging || this.mPanelTracking) {
            return RUBBER_BAND_FACTOR_ON_PANEL_EXPAND;
        }
        if (this.mScrolledToTopOnFirstDown) {
            return 1.0f;
        }
        return RUBBER_BAND_FACTOR_NORMAL;
    }

    private boolean isRubberbanded(boolean z) {
        return !z || this.mExpandedInThisMotion || this.mIsExpansionChanging || this.mPanelTracking || !this.mScrolledToTopOnFirstDown;
    }

    @Override // com.android.systemui.statusbar.notification.stack.NotificationListContainer
    public void setChildTransferInProgress(boolean z) {
        Assert.isMainThread();
        this.mChildTransferInProgress = z;
    }

    @Override // android.view.ViewGroup
    public void onViewRemoved(View view) {
        super.onViewRemoved(view);
        if (this.mChildTransferInProgress) {
            return;
        }
        onViewRemovedInternal((ExpandableView) view, this);
    }

    @Override // com.android.systemui.statusbar.notification.stack.NotificationListContainer
    public void cleanUpViewStateForEntry(NotificationEntry notificationEntry) {
        if (notificationEntry.getRow() == this.mSwipeHelper.getTranslatingParentView()) {
            this.mSwipeHelper.clearTranslatingParentView();
        }
    }

    private void onViewRemovedInternal(ExpandableView expandableView, ViewGroup viewGroup) {
        if (this.mChangePositionInProgress) {
            return;
        }
        expandableView.setOnHeightChangedListener(null);
        updateScrollStateForRemovedChild(expandableView);
        if (generateRemoveAnimation(expandableView)) {
            if (!this.mSwipedOutViews.contains(expandableView) || Math.abs(expandableView.getTranslation()) != expandableView.getWidth()) {
                viewGroup.addTransientView(expandableView, 0);
                expandableView.setTransientContainer(viewGroup);
            }
        } else {
            this.mSwipedOutViews.remove(expandableView);
        }
        updateAnimationState(false, expandableView);
        focusNextViewIfFocused(expandableView);
    }

    private void focusNextViewIfFocused(View view) {
        float translationY;
        if (view instanceof ExpandableNotificationRow) {
            ExpandableNotificationRow expandableNotificationRow = (ExpandableNotificationRow) view;
            if (expandableNotificationRow.shouldRefocusOnDismiss()) {
                View childAfterViewWhenDismissed = expandableNotificationRow.getChildAfterViewWhenDismissed();
                if (childAfterViewWhenDismissed == null) {
                    View groupParentWhenDismissed = expandableNotificationRow.getGroupParentWhenDismissed();
                    if (groupParentWhenDismissed != null) {
                        translationY = groupParentWhenDismissed.getTranslationY();
                    } else {
                        translationY = view.getTranslationY();
                    }
                    childAfterViewWhenDismissed = getFirstChildBelowTranlsationY(translationY, true);
                }
                if (childAfterViewWhenDismissed != null) {
                    childAfterViewWhenDismissed.requestAccessibilityFocus();
                }
            }
        }
    }

    private boolean isChildInGroup(View view) {
        return (view instanceof ExpandableNotificationRow) && this.mGroupManager.isChildInGroupWithSummary(((ExpandableNotificationRow) view).getStatusBarNotification());
    }

    private boolean generateRemoveAnimation(ExpandableView expandableView) {
        if (removeRemovedChildFromHeadsUpChangeAnimations(expandableView)) {
            this.mAddedHeadsUpChildren.remove(expandableView);
            return false;
        }
        if (isClickedHeadsUp(expandableView)) {
            this.mClearTransientViewsWhenFinished.add(expandableView);
            return true;
        }
        if (this.mIsExpanded && this.mAnimationsEnabled && !isChildInInvisibleGroup(expandableView)) {
            if (!this.mChildrenToAddAnimated.contains(expandableView)) {
                this.mChildrenToRemoveAnimated.add(expandableView);
                this.mNeedsAnimation = true;
                return true;
            }
            this.mChildrenToAddAnimated.remove(expandableView);
            this.mFromMoreCardAdditions.remove(expandableView);
        }
        return false;
    }

    private boolean isClickedHeadsUp(View view) {
        return HeadsUpUtil.isClickedHeadsUpNotification(view);
    }

    private boolean removeRemovedChildFromHeadsUpChangeAnimations(View view) {
        boolean z = false;
        for (Pair<ExpandableNotificationRow, Boolean> pair : this.mHeadsUpChangeAnimations) {
            ExpandableNotificationRow expandableNotificationRow = (ExpandableNotificationRow) pair.first;
            boolean zBooleanValue = ((Boolean) pair.second).booleanValue();
            if (view == expandableNotificationRow) {
                this.mTmpList.add(pair);
                z |= zBooleanValue;
            }
        }
        if (z) {
            this.mHeadsUpChangeAnimations.removeAll(this.mTmpList);
            ((ExpandableNotificationRow) view).setHeadsUpAnimatingAway(false);
        }
        this.mTmpList.clear();
        return z;
    }

    private boolean isChildInInvisibleGroup(View view) {
        if (!(view instanceof ExpandableNotificationRow)) {
            return false;
        }
        ExpandableNotificationRow expandableNotificationRow = (ExpandableNotificationRow) view;
        NotificationEntry groupSummary = this.mGroupManager.getGroupSummary(expandableNotificationRow.getStatusBarNotification());
        return (groupSummary == null || groupSummary.getRow() == expandableNotificationRow || expandableNotificationRow.getVisibility() != 4) ? false : true;
    }

    private void updateScrollStateForRemovedChild(ExpandableView expandableView) {
        float fInterpolate;
        int positionInLinearLayout = getPositionInLinearLayout(expandableView);
        float increasedPaddingAmount = expandableView.getIncreasedPaddingAmount();
        if (increasedPaddingAmount >= 0.0f) {
            fInterpolate = NotificationUtils.interpolate(this.mPaddingBetweenElements, this.mIncreasedPaddingBetweenElements, increasedPaddingAmount);
        } else {
            fInterpolate = NotificationUtils.interpolate(0.0f, this.mPaddingBetweenElements, increasedPaddingAmount + 1.0f);
        }
        int intrinsicHeight = getIntrinsicHeight(expandableView) + ((int) fInterpolate);
        int i = positionInLinearLayout + intrinsicHeight;
        int i2 = this.mOwnScrollY;
        if (i <= i2) {
            setOwnScrollY(i2 - intrinsicHeight);
        } else if (positionInLinearLayout < i2) {
            setOwnScrollY(positionInLinearLayout);
        }
    }

    private int getIntrinsicHeight(View view) {
        if (view instanceof ExpandableView) {
            return ((ExpandableView) view).getIntrinsicHeight();
        }
        return view.getHeight();
    }

    /* JADX WARN: Multi-variable type inference failed */
    public int getPositionInLinearLayout(View view) {
        ExpandableNotificationRow expandableNotificationRow;
        int iInterpolate;
        float fInterpolate;
        ExpandableNotificationRow expandableNotificationRow2 = null;
        if (isChildInGroup(view)) {
            expandableNotificationRow2 = (ExpandableNotificationRow) view;
            view = expandableNotificationRow2.getNotificationParent();
            expandableNotificationRow = view;
        } else {
            expandableNotificationRow = 0;
        }
        float f = this.mPaddingBetweenElements;
        float f2 = 0.0f;
        int intrinsicHeight = 0;
        for (int i = 0; i < getChildCount(); i++) {
            ExpandableView expandableView = (ExpandableView) getChildAt(i);
            boolean z = expandableView.getVisibility() != 8;
            if (z && !expandableView.hasNoContentHeight()) {
                float increasedPaddingAmount = expandableView.getIncreasedPaddingAmount();
                if (increasedPaddingAmount >= 0.0f) {
                    fInterpolate = (int) NotificationUtils.interpolate(f, this.mIncreasedPaddingBetweenElements, increasedPaddingAmount);
                    iInterpolate = (int) NotificationUtils.interpolate(this.mPaddingBetweenElements, this.mIncreasedPaddingBetweenElements, increasedPaddingAmount);
                } else {
                    iInterpolate = (int) NotificationUtils.interpolate(0.0f, this.mPaddingBetweenElements, 1.0f + increasedPaddingAmount);
                    fInterpolate = f2 > 0.0f ? (int) NotificationUtils.interpolate(iInterpolate, this.mIncreasedPaddingBetweenElements, f2) : iInterpolate;
                }
                f = iInterpolate;
                if (intrinsicHeight != 0) {
                    intrinsicHeight = (int) (intrinsicHeight + fInterpolate);
                }
                f2 = increasedPaddingAmount;
            }
            if (expandableView == view) {
                return expandableNotificationRow != 0 ? intrinsicHeight + expandableNotificationRow.getPositionOfChild(expandableNotificationRow2) : intrinsicHeight;
            }
            if (z) {
                intrinsicHeight += getIntrinsicHeight(expandableView);
            }
        }
        return 0;
    }

    @Override // android.view.ViewGroup
    public void onViewAdded(View view) {
        super.onViewAdded(view);
        onViewAddedInternal((ExpandableView) view);
    }

    private void updateFirstAndLastBackgroundViews() {
        NotificationSection firstVisibleSection = getFirstVisibleSection();
        NotificationSection lastVisibleSection = getLastVisibleSection();
        ActivatableNotificationView firstVisibleChild = firstVisibleSection == null ? null : firstVisibleSection.getFirstVisibleChild();
        ActivatableNotificationView lastVisibleChild = lastVisibleSection != null ? lastVisibleSection.getLastVisibleChild() : null;
        ActivatableNotificationView firstChildWithBackground = getFirstChildWithBackground();
        ActivatableNotificationView lastChildWithBackground = getLastChildWithBackground();
        NotificationSectionsManager notificationSectionsManager = this.mSectionsManager;
        NotificationSection[] notificationSectionArr = this.mSections;
        boolean z = true;
        boolean zUpdateFirstAndLastViewsInSections = notificationSectionsManager.updateFirstAndLastViewsInSections(notificationSectionArr[0], notificationSectionArr[1], firstChildWithBackground, lastChildWithBackground);
        if (this.mAnimationsEnabled && this.mIsExpanded) {
            this.mAnimateNextBackgroundTop = firstChildWithBackground != firstVisibleChild;
            if (lastChildWithBackground == lastVisibleChild && !this.mAnimateBottomOnLayout) {
                z = false;
            }
            this.mAnimateNextBackgroundBottom = z;
            this.mAnimateNextSectionBoundsChange = zUpdateFirstAndLastViewsInSections;
        } else {
            this.mAnimateNextBackgroundTop = false;
            this.mAnimateNextBackgroundBottom = false;
            this.mAnimateNextSectionBoundsChange = false;
        }
        this.mAmbientState.setLastVisibleBackgroundChild(lastChildWithBackground);
        this.mRoundnessManager.updateRoundedChildren(this.mSections);
        this.mAnimateBottomOnLayout = false;
        invalidate();
    }

    private void onViewAddedInternal(ExpandableView expandableView) {
        updateHideSensitiveForChild(expandableView);
        expandableView.setOnHeightChangedListener(this);
        generateAddAnimation(expandableView, false);
        updateAnimationState(expandableView);
        updateChronometerForChild(expandableView);
        if (expandableView instanceof ExpandableNotificationRow) {
            ((ExpandableNotificationRow) expandableView).setDismissRtl(this.mDismissRtl);
        }
    }

    private void updateHideSensitiveForChild(ExpandableView expandableView) {
        expandableView.setHideSensitiveForIntrinsicHeight(this.mAmbientState.isHideSensitive());
    }

    @Override // com.android.systemui.statusbar.notification.stack.NotificationListContainer
    public void notifyGroupChildRemoved(ExpandableView expandableView, ViewGroup viewGroup) {
        onViewRemovedInternal(expandableView, viewGroup);
    }

    @Override // com.android.systemui.statusbar.notification.stack.NotificationListContainer
    public void notifyGroupChildAdded(ExpandableView expandableView) {
        onViewAddedInternal(expandableView);
    }

    public void setAnimationsEnabled(boolean z) {
        this.mAnimationsEnabled = z;
        updateNotificationAnimationStates();
        if (z) {
            return;
        }
        this.mSwipedOutViews.clear();
        this.mChildrenToRemoveAnimated.clear();
        clearTemporaryViewsInGroup(this);
    }

    private void updateNotificationAnimationStates() {
        boolean z = this.mAnimationsEnabled || hasPulsingNotifications();
        this.mShelf.setAnimationsEnabled(z);
        this.mIconAreaController.setAnimationsEnabled(z);
        int childCount = getChildCount();
        boolean z2 = z;
        for (int i = 0; i < childCount; i++) {
            View childAt = getChildAt(i);
            z2 &= this.mIsExpanded || isPinnedHeadsUp(childAt);
            updateAnimationState(z2, childAt);
        }
    }

    private void updateAnimationState(View view) {
        updateAnimationState((this.mAnimationsEnabled || hasPulsingNotifications()) && (this.mIsExpanded || isPinnedHeadsUp(view)), view);
    }

    @Override // com.android.systemui.statusbar.notification.stack.NotificationListContainer
    public void setExpandingNotification(ExpandableNotificationRow expandableNotificationRow) {
        this.mAmbientState.setExpandingNotification(expandableNotificationRow);
        requestChildrenUpdate();
    }

    @Override // com.android.systemui.statusbar.notification.stack.NotificationListContainer
    public void bindRow(final ExpandableNotificationRow expandableNotificationRow) {
        expandableNotificationRow.setHeadsUpAnimatingAwayListener(new Consumer() { // from class: com.android.systemui.statusbar.notification.stack.-$$Lambda$NotificationStackScrollLayout$vyqGeK1IJVIh_l8qPCKfOsTCmEY
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                this.f$0.lambda$bindRow$5$NotificationStackScrollLayout(expandableNotificationRow, (Boolean) obj);
            }
        });
    }

    public /* synthetic */ void lambda$bindRow$5$NotificationStackScrollLayout(ExpandableNotificationRow expandableNotificationRow, Boolean bool) {
        this.mRoundnessManager.onHeadsupAnimatingAwayChanged(expandableNotificationRow, bool.booleanValue());
        this.mHeadsUpAppearanceController.lambda$updateHeadsUpHeaders$5$HeadsUpAppearanceController(expandableNotificationRow.getEntry());
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mHeadsUpAppearanceController.lambda$updateHeadsUpBackground$2$HeadsUpAppearanceController(expandableNotificationRow.getEntry());
        }
    }

    @Override // com.android.systemui.statusbar.notification.stack.NotificationListContainer
    public boolean containsView(View view) {
        return view.getParent() == this;
    }

    @Override // com.android.systemui.statusbar.notification.stack.NotificationListContainer
    public void applyExpandAnimationParams(ActivityLaunchAnimator.ExpandAnimationParameters expandAnimationParameters) {
        this.mAmbientState.setExpandAnimationTopChange(expandAnimationParameters == null ? 0 : expandAnimationParameters.getTopChange());
        requestChildrenUpdate();
    }

    private void updateAnimationState(boolean z, View view) {
        if (view instanceof ExpandableNotificationRow) {
            ((ExpandableNotificationRow) view).setIconAnimationRunning(z);
        }
    }

    public boolean isAddOrRemoveAnimationPending() {
        return this.mNeedsAnimation && !(this.mChildrenToAddAnimated.isEmpty() && this.mChildrenToRemoveAnimated.isEmpty());
    }

    @Override // com.android.systemui.statusbar.notification.stack.NotificationListContainer
    public void generateAddAnimation(ExpandableView expandableView, boolean z) {
        if (this.mIsExpanded && this.mAnimationsEnabled && !this.mChangePositionInProgress) {
            this.mChildrenToAddAnimated.add(expandableView);
            if (z) {
                this.mFromMoreCardAdditions.add(expandableView);
            }
            this.mNeedsAnimation = true;
        }
        if (isHeadsUp(expandableView) && this.mAnimationsEnabled && !this.mChangePositionInProgress) {
            this.mAddedHeadsUpChildren.add(expandableView);
            this.mChildrenToAddAnimated.remove(expandableView);
        }
    }

    @Override // com.android.systemui.statusbar.notification.stack.NotificationListContainer
    public void changeViewPosition(ExpandableView expandableView, int i) {
        Assert.isMainThread();
        if (this.mChangePositionInProgress) {
            throw new IllegalStateException("Reentrant call to changeViewPosition");
        }
        int iIndexOfChild = indexOfChild(expandableView);
        boolean z = false;
        if (iIndexOfChild == -1) {
            if ((expandableView instanceof ExpandableNotificationRow) && ((ExpandableNotificationRow) expandableView).getTransientContainer() != null) {
                z = true;
            }
            StringBuilder sb = new StringBuilder();
            sb.append("Attempting to re-position ");
            sb.append(z ? "transient" : "");
            sb.append(" view {");
            sb.append(expandableView);
            sb.append("}");
            Log.e(TAG, sb.toString());
            return;
        }
        if (expandableView == null || expandableView.getParent() != this || iIndexOfChild == i) {
            return;
        }
        this.mChangePositionInProgress = true;
        expandableView.setChangingPosition(true);
        removeView(expandableView);
        addView(expandableView, i);
        expandableView.setChangingPosition(false);
        this.mChangePositionInProgress = false;
        if (this.mIsExpanded && this.mAnimationsEnabled && expandableView.getVisibility() != 8) {
            this.mChildrenChangingPositions.add(expandableView);
            if (ColorOSFeatureOption.isColorOSStyle()) {
                if (((expandableView instanceof NotificationShelf) || (expandableView instanceof FooterView)) && (!onKeyguard() || this.mQsExpansionFraction >= 0.3d)) {
                    return;
                }
                this.mNeedsAnimation = true;
                return;
            }
            this.mNeedsAnimation = true;
        }
    }

    private void startAnimationToState() {
        if (this.mNeedsAnimation) {
            generateAllAnimationEvents();
            this.mNeedsAnimation = false;
        }
        if (!this.mAnimationEvents.isEmpty() || isCurrentlyAnimating()) {
            setAnimationRunning(true);
            this.mStateAnimator.startAnimationForEvents(this.mAnimationEvents, this.mGoToFullShadeDelay);
            this.mAnimationEvents.clear();
            updateBackground();
            updateViewShadows();
            updateClippingToTopRoundedCorner();
        } else {
            applyCurrentState();
        }
        this.mGoToFullShadeDelay = 0L;
    }

    private void generateAllAnimationEvents() {
        generateHeadsUpAnimationEvents();
        generateChildRemovalEvents();
        generateChildAdditionEvents();
        generatePositionChangeEvents();
        generateTopPaddingEvent();
        generateActivateEvent();
        generateDimmedEvent();
        generateHideSensitiveEvent();
        generateDarkEvent();
        generateGoToFullShadeEvent();
        generateViewResizeEvent();
        generateGroupExpansionEvent();
        generateAnimateEverythingEvent();
    }

    private void generateHeadsUpAnimationEvents() {
        for (Pair<ExpandableNotificationRow, Boolean> pair : this.mHeadsUpChangeAnimations) {
            ExpandableNotificationRow expandableNotificationRow = (ExpandableNotificationRow) pair.first;
            boolean zBooleanValue = ((Boolean) pair.second).booleanValue();
            int i = 15;
            boolean z = false;
            boolean z2 = expandableNotificationRow.isPinned() && !this.mIsExpanded;
            if (!this.mIsExpanded && !zBooleanValue) {
                i = expandableNotificationRow.wasJustClicked() ? 14 : 13;
                if (expandableNotificationRow.isChildInGroup()) {
                    expandableNotificationRow.setHeadsUpAnimatingAway(false);
                } else {
                    AnimationEvent animationEvent = new AnimationEvent(expandableNotificationRow, i);
                    animationEvent.headsUpFromBottom = z;
                    this.mAnimationEvents.add(animationEvent);
                }
            } else {
                ExpandableViewState viewState = expandableNotificationRow.getViewState();
                if (viewState != null) {
                    if (zBooleanValue && (this.mAddedHeadsUpChildren.contains(expandableNotificationRow) || z2)) {
                        i = (z2 || shouldHunAppearFromBottom(viewState)) ? 12 : 0;
                        z = !z2;
                    }
                    AnimationEvent animationEvent2 = new AnimationEvent(expandableNotificationRow, i);
                    animationEvent2.headsUpFromBottom = z;
                    this.mAnimationEvents.add(animationEvent2);
                }
            }
        }
        this.mHeadsUpChangeAnimations.clear();
        this.mAddedHeadsUpChildren.clear();
    }

    private boolean shouldHunAppearFromBottom(ExpandableViewState expandableViewState) {
        return expandableViewState.yTranslation + ((float) expandableViewState.height) >= this.mAmbientState.getMaxHeadsUpTranslation();
    }

    private void generateGroupExpansionEvent() {
        ExpandableView expandableView = this.mExpandedGroupView;
        if (expandableView != null) {
            this.mAnimationEvents.add(new AnimationEvent(expandableView, 11));
            this.mExpandedGroupView = null;
        }
    }

    private void generateViewResizeEvent() {
        boolean z;
        if (this.mNeedViewResizeAnimation) {
            Iterator<AnimationEvent> it = this.mAnimationEvents.iterator();
            while (true) {
                if (!it.hasNext()) {
                    z = false;
                    break;
                }
                int i = it.next().animationType;
                if (i == 14 || i == 13) {
                    z = true;
                    break;
                }
            }
            if (!z) {
                this.mAnimationEvents.add(new AnimationEvent(null, 10));
            }
        }
        this.mNeedViewResizeAnimation = false;
    }

    private void generateChildRemovalEvents() {
        boolean z;
        ViewGroup transientContainer;
        for (ExpandableView expandableView : this.mChildrenToRemoveAnimated) {
            boolean zContains = this.mSwipedOutViews.contains(expandableView);
            float translationY = expandableView.getTranslationY();
            int i = 1;
            if (expandableView instanceof ExpandableNotificationRow) {
                ExpandableNotificationRow expandableNotificationRow = (ExpandableNotificationRow) expandableView;
                if (expandableNotificationRow.isRemoved() && expandableNotificationRow.wasChildInGroupWhenRemoved()) {
                    translationY = expandableNotificationRow.getTranslationWhenRemoved();
                    z = false;
                } else {
                    z = true;
                }
                zContains |= Math.abs(expandableNotificationRow.getTranslation()) == ((float) expandableNotificationRow.getWidth());
            } else {
                z = true;
            }
            if (!zContains) {
                Rect clipBounds = expandableView.getClipBounds();
                zContains = clipBounds != null && clipBounds.height() == 0;
                if (zContains && (expandableView instanceof ExpandableView) && (transientContainer = expandableView.getTransientContainer()) != null) {
                    transientContainer.removeTransientView(expandableView);
                }
            }
            if (zContains) {
                i = 2;
            }
            AnimationEvent animationEvent = new AnimationEvent(expandableView, i);
            animationEvent.viewAfterChangingView = getFirstChildBelowTranlsationY(translationY, z);
            this.mAnimationEvents.add(animationEvent);
            this.mSwipedOutViews.remove(expandableView);
        }
        this.mChildrenToRemoveAnimated.clear();
    }

    private void generatePositionChangeEvents() {
        Iterator<ExpandableView> it = this.mChildrenChangingPositions.iterator();
        while (it.hasNext()) {
            this.mAnimationEvents.add(new AnimationEvent(it.next(), 6));
        }
        this.mChildrenChangingPositions.clear();
        if (this.mGenerateChildOrderChangedEvent) {
            this.mAnimationEvents.add(new AnimationEvent(null, 6));
            this.mGenerateChildOrderChangedEvent = false;
        }
    }

    private void generateChildAdditionEvents() {
        for (ExpandableView expandableView : this.mChildrenToAddAnimated) {
            if (this.mFromMoreCardAdditions.contains(expandableView)) {
                this.mAnimationEvents.add(new AnimationEvent(expandableView, 0, 360L));
            } else if (ColorOSFeatureOption.isColorOSStyle() && this.mStatusBar.getBarState() == 1) {
                this.mAnimationEvents.add(new AnimationEvent(expandableView, 17));
            } else {
                this.mAnimationEvents.add(new AnimationEvent(expandableView, 0));
            }
        }
        this.mChildrenToAddAnimated.clear();
        this.mFromMoreCardAdditions.clear();
    }

    private void generateTopPaddingEvent() {
        AnimationEvent animationEvent;
        if (this.mTopPaddingNeedsAnimation) {
            if (this.mAmbientState.isDark()) {
                animationEvent = new AnimationEvent((ExpandableView) null, 3, 550L);
            } else {
                animationEvent = new AnimationEvent(null, 3);
            }
            this.mAnimationEvents.add(animationEvent);
        }
        this.mTopPaddingNeedsAnimation = false;
    }

    private void generateActivateEvent() {
        if (this.mActivateNeedsAnimation) {
            this.mAnimationEvents.add(new AnimationEvent(null, 4));
        }
        this.mActivateNeedsAnimation = false;
    }

    private void generateAnimateEverythingEvent() {
        if (this.mEverythingNeedsAnimation) {
            this.mAnimationEvents.add(new AnimationEvent(null, 16));
        }
        this.mEverythingNeedsAnimation = false;
    }

    private void generateDimmedEvent() {
        if (this.mDimmedNeedsAnimation) {
            this.mAnimationEvents.add(new AnimationEvent(null, 5));
        }
        this.mDimmedNeedsAnimation = false;
    }

    private void generateHideSensitiveEvent() {
        if (this.mHideSensitiveNeedsAnimation) {
            this.mAnimationEvents.add(new AnimationEvent(null, 9));
        }
        this.mHideSensitiveNeedsAnimation = false;
    }

    private void generateDarkEvent() {
        if (this.mDarkNeedsAnimation) {
            AnimationEvent animationEvent = new AnimationEvent((ExpandableView) null, 7, new AnimationFilter().animateDark().animateY(this.mShelf));
            animationEvent.darkAnimationOriginIndex = this.mDarkAnimationOriginIndex;
            this.mAnimationEvents.add(animationEvent);
        }
        this.mDarkNeedsAnimation = false;
    }

    private void generateGoToFullShadeEvent() {
        if (this.mGoToFullShadeNeedsAnimation) {
            this.mAnimationEvents.add(new AnimationEvent(null, 8));
        }
        this.mGoToFullShadeNeedsAnimation = false;
    }

    protected StackScrollAlgorithm createStackScrollAlgorithm(Context context) {
        return new StackScrollAlgorithm(context, this);
    }

    public boolean isInContentBounds(float f) {
        return f < ((float) (getHeight() - getEmptyBottomMargin()));
    }

    public void setLongPressListener(ExpandableNotificationRow.LongPressListener longPressListener) {
        this.mLongPressListener = longPressListener;
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        boolean zOnTouchEvent;
        boolean z = motionEvent.getActionMasked() == 3 || motionEvent.getActionMasked() == 1;
        handleEmptySpaceClick(motionEvent);
        boolean z2 = this.mSwipingInProgress;
        if (!this.mIsExpanded || z2 || this.mOnlyScrollingInThisMotion) {
            zOnTouchEvent = false;
        } else {
            if (z) {
                this.mExpandHelper.onlyObserveMovements(false);
            }
            boolean z3 = this.mExpandingNotification;
            zOnTouchEvent = this.mExpandHelper.onTouchEvent(motionEvent);
            if (this.mExpandedInThisMotion && !this.mExpandingNotification && z3 && !this.mDisallowScrollingInThisMotion) {
                dispatchDownEventToScroller(motionEvent);
            }
        }
        boolean zOnScrollTouch = (!this.mIsExpanded || z2 || this.mExpandingNotification || this.mDisallowScrollingInThisMotion) ? false : onScrollTouch(motionEvent);
        boolean zOnTouchEvent2 = (this.mIsBeingDragged || this.mExpandingNotification || this.mExpandedInThisMotion || this.mOnlyScrollingInThisMotion || this.mDisallowDismissInThisMotion || this.mDismissAllInProgress || (ColorOSFeatureOption.isColorOSStyle() && FocusUtils.isInFocusMode(this.mContext))) ? false : this.mSwipeHelper.onTouchEvent(motionEvent);
        NotificationGuts exposedGuts = this.mNotificationGutsManager.getExposedGuts();
        if (exposedGuts != null && !NotificationSwipeHelper.isTouchInView(motionEvent, exposedGuts) && (exposedGuts.getGutsContent() instanceof NotificationSnooze) && ((((NotificationSnooze) exposedGuts.getGutsContent()).isExpanded() && z) || (!zOnTouchEvent2 && zOnScrollTouch))) {
            checkSnoozeLeavebehind();
        }
        if (motionEvent.getActionMasked() == 1) {
            this.mCheckForLeavebehind = true;
        }
        if (LogUtil.sInternal) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "StatusBarEvent--onTouchEvent--horizontalSwipeWantsIt: " + zOnTouchEvent2 + "--scrollerWantsIt: " + zOnScrollTouch + "--expandWantsIt: " + zOnTouchEvent + "--ev: " + motionEvent);
        }
        return zOnTouchEvent2 || zOnScrollTouch || zOnTouchEvent || super.onTouchEvent(motionEvent);
    }

    private void dispatchDownEventToScroller(MotionEvent motionEvent) {
        MotionEvent motionEventObtain = MotionEvent.obtain(motionEvent);
        motionEventObtain.setAction(0);
        onScrollTouch(motionEventObtain);
        motionEventObtain.recycle();
    }

    @Override // android.view.View
    public boolean onGenericMotionEvent(MotionEvent motionEvent) {
        if (!isScrollingEnabled() || !this.mIsExpanded || this.mSwipingInProgress || this.mExpandingNotification || this.mDisallowScrollingInThisMotion) {
            return false;
        }
        if ((motionEvent.getSource() & 2) != 0 && motionEvent.getAction() == 8 && !this.mIsBeingDragged) {
            float axisValue = motionEvent.getAxisValue(9);
            if (axisValue != 0.0f) {
                int verticalScrollFactor = (int) (axisValue * getVerticalScrollFactor());
                int scrollRange = getScrollRange();
                int i = this.mOwnScrollY;
                int i2 = i - verticalScrollFactor;
                if (i2 < 0) {
                    i2 = 0;
                } else if (i2 > scrollRange) {
                    i2 = scrollRange;
                }
                if (i2 != i) {
                    setOwnScrollY(i2);
                    return true;
                }
            }
        }
        return super.onGenericMotionEvent(motionEvent);
    }

    private boolean onScrollTouch(MotionEvent motionEvent) {
        float fOverScrollUp;
        if (LogUtil.sInternal) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "StatusBarEvent--onScrollTouch--isScrollingEnabled(): " + isScrollingEnabled() + "--isInsideQsContainer(ev): " + isInsideQsContainer(motionEvent) + "--mIsBeingDragged: " + this.mIsBeingDragged + "--getChildCount(): " + getChildCount() + "--isInContentBounds(ev): " + isInContentBounds(motionEvent) + "--ev: " + motionEvent);
        }
        if (!isScrollingEnabled()) {
            return false;
        }
        if (isInsideQsContainer(motionEvent) && !this.mIsBeingDragged) {
            return false;
        }
        this.mForcedScroll = null;
        initVelocityTrackerIfNotExists();
        this.mVelocityTracker.addMovement(motionEvent);
        int action = motionEvent.getAction() & 255;
        if (action != 0) {
            if (action != 1) {
                if (action == 2) {
                    int iFindPointerIndex = motionEvent.findPointerIndex(this.mActivePointerId);
                    if (iFindPointerIndex == -1) {
                        Log.e(TAG, "Invalid pointerId=" + this.mActivePointerId + " in onTouchEvent");
                    } else {
                        int y = (int) motionEvent.getY(iFindPointerIndex);
                        int x = (int) motionEvent.getX(iFindPointerIndex);
                        int i = this.mLastMotionY - y;
                        int iAbs = Math.abs(x - this.mDownX);
                        int iAbs2 = Math.abs(i);
                        if (!this.mIsBeingDragged && iAbs2 > this.mTouchSlop && iAbs2 > iAbs) {
                            setIsBeingDragged(true);
                            i = i > 0 ? i - this.mTouchSlop : i + this.mTouchSlop;
                        }
                        if (this.mIsBeingDragged) {
                            this.mLastMotionY = y;
                            int scrollRange = getScrollRange();
                            if (this.mExpandedInThisMotion) {
                                scrollRange = Math.min(scrollRange, this.mMaxScrollAfterExpand);
                            }
                            if (i < 0) {
                                fOverScrollUp = overScrollDown(i);
                            } else {
                                fOverScrollUp = overScrollUp(i, scrollRange);
                            }
                            if (fOverScrollUp != 0.0f) {
                                customOverScrollBy((int) fOverScrollUp, this.mOwnScrollY, scrollRange, getHeight() / 2);
                                if (!ColorOSFeatureOption.isColorOSStyle()) {
                                    checkSnoozeLeavebehind();
                                }
                            }
                        }
                    }
                } else if (action != 3) {
                    if (action == 5) {
                        int actionIndex = motionEvent.getActionIndex();
                        this.mLastMotionY = (int) motionEvent.getY(actionIndex);
                        this.mDownX = (int) motionEvent.getX(actionIndex);
                        this.mActivePointerId = motionEvent.getPointerId(actionIndex);
                    } else if (action == 6) {
                        onSecondaryPointerUp(motionEvent);
                        this.mLastMotionY = (int) motionEvent.getY(motionEvent.findPointerIndex(this.mActivePointerId));
                        this.mDownX = (int) motionEvent.getX(motionEvent.findPointerIndex(this.mActivePointerId));
                    }
                } else if (this.mIsBeingDragged && getChildCount() > 0) {
                    if (this.mScroller.springBack(this.mScrollX, this.mOwnScrollY, 0, 0, 0, getScrollRange())) {
                        lambda$new$1$NotificationStackScrollLayout();
                    }
                    this.mActivePointerId = -1;
                    endDrag();
                }
            } else if (this.mIsBeingDragged) {
                VelocityTracker velocityTracker = this.mVelocityTracker;
                velocityTracker.computeCurrentVelocity(1000, this.mMaximumVelocity);
                int yVelocity = (int) velocityTracker.getYVelocity(this.mActivePointerId);
                if (shouldOverScrollFling(yVelocity)) {
                    onOverScrollFling(true, yVelocity);
                } else if (getChildCount() > 0) {
                    if (Math.abs(yVelocity) > this.mMinimumVelocity) {
                        if (getCurrentOverScrollAmount(true) == 0.0f || yVelocity > 0) {
                            fling(-yVelocity);
                        } else {
                            onOverScrollFling(false, yVelocity);
                        }
                    } else if (this.mScroller.springBack(this.mScrollX, this.mOwnScrollY, 0, 0, 0, getScrollRange())) {
                        lambda$new$1$NotificationStackScrollLayout();
                    }
                }
                this.mActivePointerId = -1;
                endDrag();
            }
        } else {
            if (getChildCount() == 0 || !isInContentBounds(motionEvent)) {
                return false;
            }
            setIsBeingDragged(!this.mScroller.isFinished());
            if (!this.mScroller.isFinished()) {
                this.mScroller.forceFinished(true);
            }
            this.mLastMotionY = (int) motionEvent.getY();
            this.mDownX = (int) motionEvent.getX();
            this.mActivePointerId = motionEvent.getPointerId(0);
        }
        return true;
    }

    protected boolean isInsideQsContainer(MotionEvent motionEvent) {
        return motionEvent.getY() < ((float) this.mQsContainer.getBottom());
    }

    private void onOverScrollFling(boolean z, int i) {
        OnOverscrollTopChangedListener onOverscrollTopChangedListener = this.mOverscrollTopChangedListener;
        if (onOverscrollTopChangedListener != null) {
            onOverscrollTopChangedListener.flingTopOverscroll(i, z);
        }
        this.mDontReportNextOverScroll = true;
        setOverScrollAmount(0.0f, true, false);
    }

    private void onSecondaryPointerUp(MotionEvent motionEvent) {
        int action = (motionEvent.getAction() & MotionEventCompat.ACTION_POINTER_INDEX_MASK) >> 8;
        if (motionEvent.getPointerId(action) == this.mActivePointerId) {
            int i = action == 0 ? 1 : 0;
            this.mLastMotionY = (int) motionEvent.getY(i);
            this.mActivePointerId = motionEvent.getPointerId(i);
            VelocityTracker velocityTracker = this.mVelocityTracker;
            if (velocityTracker != null) {
                velocityTracker.clear();
            }
        }
    }

    private void endDrag() {
        setIsBeingDragged(false);
        recycleVelocityTracker();
        if (getCurrentOverScrollAmount(true) > 0.0f) {
            setOverScrollAmount(0.0f, true, true);
        }
        if (getCurrentOverScrollAmount(false) > 0.0f) {
            setOverScrollAmount(0.0f, false, true);
        }
    }

    @Override // android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        initDownStates(motionEvent);
        handleEmptySpaceClick(motionEvent);
        boolean z = this.mSwipingInProgress;
        boolean zOnInterceptTouchEvent = (z || this.mOnlyScrollingInThisMotion) ? false : this.mExpandHelper.onInterceptTouchEvent(motionEvent);
        boolean zOnInterceptTouchEventScroll = (z || this.mExpandingNotification) ? false : onInterceptTouchEventScroll(motionEvent);
        boolean zOnInterceptTouchEvent2 = (this.mIsBeingDragged || this.mExpandingNotification || this.mExpandedInThisMotion || this.mOnlyScrollingInThisMotion || this.mDisallowDismissInThisMotion || (ColorOSFeatureOption.isColorOSStyle() && FocusUtils.isInFocusMode(this.mContext))) ? false : this.mSwipeHelper.onInterceptTouchEvent(motionEvent);
        boolean z2 = motionEvent.getActionMasked() == 1;
        if (!NotificationSwipeHelper.isTouchInView(motionEvent, this.mNotificationGutsManager.getExposedGuts()) && z2 && !zOnInterceptTouchEvent2 && !zOnInterceptTouchEvent && !zOnInterceptTouchEventScroll) {
            this.mCheckForLeavebehind = false;
            this.mNotificationGutsManager.closeAndSaveGuts(true, false, false, -1, -1, false);
        }
        if (motionEvent.getActionMasked() == 1) {
            this.mCheckForLeavebehind = true;
        }
        if (LogUtil.sInternal) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "StatusBarEvent--onInterceptTouchEvent--swipeWantsIt: " + zOnInterceptTouchEvent2 + "--scrollWantsIt: " + zOnInterceptTouchEventScroll + "--expandWantsIt: " + zOnInterceptTouchEvent + "--ev: " + motionEvent);
        }
        return zOnInterceptTouchEvent2 || zOnInterceptTouchEventScroll || zOnInterceptTouchEvent || super.onInterceptTouchEvent(motionEvent);
    }

    private void handleEmptySpaceClick(MotionEvent motionEvent) {
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked != 1) {
            if (actionMasked == 2 && this.mTouchIsClick) {
                if (Math.abs(motionEvent.getY() - this.mInitialTouchY) > this.mTouchSlop || Math.abs(motionEvent.getX() - this.mInitialTouchX) > this.mTouchSlop) {
                    this.mTouchIsClick = false;
                    return;
                }
                return;
            }
            return;
        }
        if (this.mStatusBarState != 1 && this.mTouchIsClick && isBelowLastNotification(this.mInitialTouchX, this.mInitialTouchY)) {
            this.mOnEmptySpaceClickListener.onEmptySpaceClicked(this.mInitialTouchX, this.mInitialTouchY);
        }
    }

    private void initDownStates(MotionEvent motionEvent) {
        if (motionEvent.getAction() == 0) {
            this.mExpandedInThisMotion = false;
            this.mOnlyScrollingInThisMotion = !this.mScroller.isFinished();
            this.mDisallowScrollingInThisMotion = false;
            this.mDisallowDismissInThisMotion = false;
            this.mTouchIsClick = true;
            this.mInitialTouchX = motionEvent.getX();
            this.mInitialTouchY = motionEvent.getY();
        }
    }

    @Override // android.view.ViewGroup, android.view.ViewParent
    public void requestDisallowInterceptTouchEvent(boolean z) {
        super.requestDisallowInterceptTouchEvent(z);
        if (z) {
            cancelLongPress();
        }
    }

    /* JADX WARN: Code duplicated, block: B:34:0x00b4  */
    /* JADX WARN: Code duplicated, block: B:36:0x00cf  */
    private boolean onInterceptTouchEventScroll(MotionEvent motionEvent) {
        if (LogUtil.sInternal) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "StatusBarEvent--onInterceptTouchEventScroll--isScrollingEnabled(): " + isScrollingEnabled() + "--mIsBeingDragged: " + this.mIsBeingDragged + "ev: " + motionEvent);
        }
        if (!isScrollingEnabled()) {
            return false;
        }
        int action = motionEvent.getAction();
        if (action == 2 && this.mIsBeingDragged) {
            return true;
        }
        int i = action & 255;
        if (i == 0) {
            int y = (int) motionEvent.getY();
            this.mScrolledToTopOnFirstDown = isScrolledToTop();
            if (getChildAtPosition(motionEvent.getX(), y, false) == null) {
                setIsBeingDragged(false);
                recycleVelocityTracker();
            } else {
                this.mLastMotionY = y;
                this.mDownX = (int) motionEvent.getX();
                this.mActivePointerId = motionEvent.getPointerId(0);
                initOrResetVelocityTracker();
                this.mVelocityTracker.addMovement(motionEvent);
                setIsBeingDragged(!this.mScroller.isFinished());
            }
        } else if (i == 1) {
            setIsBeingDragged(false);
            this.mActivePointerId = -1;
            recycleVelocityTracker();
            if (this.mScroller.springBack(this.mScrollX, this.mOwnScrollY, 0, 0, 0, getScrollRange())) {
                lambda$new$1$NotificationStackScrollLayout();
            }
        } else if (i == 2) {
            int i2 = this.mActivePointerId;
            if (i2 != -1) {
                int iFindPointerIndex = motionEvent.findPointerIndex(i2);
                if (iFindPointerIndex == -1) {
                    Log.e(TAG, "Invalid pointerId=" + i2 + " in onInterceptTouchEvent");
                } else {
                    int y2 = (int) motionEvent.getY(iFindPointerIndex);
                    int x = (int) motionEvent.getX(iFindPointerIndex);
                    int iAbs = Math.abs(y2 - this.mLastMotionY);
                    int iAbs2 = Math.abs(x - this.mDownX);
                    if (iAbs > this.mTouchSlop && iAbs > iAbs2) {
                        setIsBeingDragged(true);
                        this.mLastMotionY = y2;
                        this.mDownX = x;
                        initVelocityTrackerIfNotExists();
                        this.mVelocityTracker.addMovement(motionEvent);
                    }
                }
            }
        } else if (i == 3) {
            setIsBeingDragged(false);
            this.mActivePointerId = -1;
            recycleVelocityTracker();
            if (this.mScroller.springBack(this.mScrollX, this.mOwnScrollY, 0, 0, 0, getScrollRange())) {
                lambda$new$1$NotificationStackScrollLayout();
            }
        } else if (i == 6) {
            onSecondaryPointerUp(motionEvent);
        }
        return this.mIsBeingDragged;
    }

    private boolean isInContentBounds(MotionEvent motionEvent) {
        return isInContentBounds(motionEvent.getY());
    }

    @VisibleForTesting
    void setIsBeingDragged(boolean z) {
        this.mIsBeingDragged = z;
        if (z) {
            requestDisallowInterceptTouchEvent(true);
            cancelLongPress();
            resetExposedMenuView(true, true);
        }
    }

    public void requestDisallowLongPress() {
        cancelLongPress();
    }

    public void requestDisallowDismiss() {
        this.mDisallowDismissInThisMotion = true;
    }

    @Override // android.view.View
    public void cancelLongPress() {
        this.mSwipeHelper.cancelLongPress();
    }

    public void setOnEmptySpaceClickListener(OnEmptySpaceClickListener onEmptySpaceClickListener) {
        this.mOnEmptySpaceClickListener = onEmptySpaceClickListener;
    }

    /* JADX WARN: Code duplicated, block: B:20:0x004d  */
    /* JADX WARN: Code restructure failed: missing block: B:15:0x0021, code lost:
    
        if (r5 != 16908346) goto L22;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public boolean performAccessibilityActionInternal(int r5, android.os.Bundle r6) {
        /*
            r4 = this;
            boolean r6 = super.performAccessibilityActionInternal(r5, r6)
            r0 = 1
            if (r6 == 0) goto L8
            return r0
        L8:
            boolean r6 = r4.isEnabled()
            r1 = 0
            if (r6 != 0) goto L10
            return r1
        L10:
            r6 = -1
            r2 = 4096(0x1000, float:5.74E-42)
            if (r5 == r2) goto L24
            r2 = 8192(0x2000, float:1.148E-41)
            if (r5 == r2) goto L25
            r2 = 16908344(0x1020038, float:2.3877386E-38)
            if (r5 == r2) goto L25
            r6 = 16908346(0x102003a, float:2.3877392E-38)
            if (r5 == r6) goto L24
            goto L5b
        L24:
            r6 = r0
        L25:
            int r5 = r4.getHeight()
            int r2 = r4.mPaddingBottom
            int r5 = r5 - r2
            int r2 = r4.mTopPadding
            int r5 = r5 - r2
            int r2 = r4.mPaddingTop
            int r5 = r5 - r2
            com.android.systemui.statusbar.NotificationShelf r2 = r4.mShelf
            int r2 = r2.getIntrinsicHeight()
            int r5 = r5 - r2
            int r2 = r4.mOwnScrollY
            int r6 = r6 * r5
            int r2 = r2 + r6
            int r5 = r4.getScrollRange()
            int r5 = java.lang.Math.min(r2, r5)
            int r5 = java.lang.Math.max(r1, r5)
            int r6 = r4.mOwnScrollY
            if (r5 == r6) goto L5b
            android.widget.OverScroller r6 = r4.mScroller
            int r2 = r4.mScrollX
            int r3 = r4.mOwnScrollY
            int r5 = r5 - r3
            r6.startScroll(r2, r3, r1, r5)
            r4.lambda$new$1$NotificationStackScrollLayout()
            return r0
        L5b:
            return r1
        */
        throw new UnsupportedOperationException("Method not decompiled: com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout.performAccessibilityActionInternal(int, android.os.Bundle):boolean");
    }

    public void closeControlsIfOutsideTouch(MotionEvent motionEvent) {
        View view;
        NotificationGuts exposedGuts = this.mNotificationGutsManager.getExposedGuts();
        NotificationMenuRowPlugin currentMenuRow = this.mSwipeHelper.getCurrentMenuRow();
        View translatingParentView = this.mSwipeHelper.getTranslatingParentView();
        if (exposedGuts == null || exposedGuts.getGutsContent().isLeavebehind()) {
            view = (currentMenuRow == null || !currentMenuRow.isMenuVisible() || translatingParentView == null) ? null : translatingParentView;
        } else {
            view = exposedGuts;
        }
        if (exposedGuts != null) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "closeControlsIfOutsideTouch-- guts:" + exposedGuts + ", isLeavebehind: " + exposedGuts.getGutsContent().isLeavebehind());
        }
        if (view == null || NotificationSwipeHelper.isTouchInView(motionEvent, view)) {
            return;
        }
        this.mNotificationGutsManager.closeAndSaveGuts(false, false, true, -1, -1, false);
        resetExposedMenuView(true, true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setSwipingInProgress(boolean z) {
        this.mSwipingInProgress = z;
        if (z) {
            requestDisallowInterceptTouchEvent(true);
        }
    }

    @Override // android.view.View
    public void onWindowFocusChanged(boolean z) {
        super.onWindowFocusChanged(z);
        if (z) {
            return;
        }
        cancelLongPress();
    }

    @Override // android.view.ViewGroup, android.view.ViewParent
    public void clearChildFocus(View view) {
        super.clearChildFocus(view);
        if (this.mForcedScroll == view) {
            this.mForcedScroll = null;
        }
    }

    @Override // com.android.systemui.statusbar.policy.ScrollAdapter
    public boolean isScrolledToTop() {
        return this.mOwnScrollY == 0;
    }

    @Override // com.android.systemui.statusbar.policy.ScrollAdapter
    public boolean isScrolledToBottom() {
        return this.mOwnScrollY >= getScrollRange();
    }

    public int getEmptyBottomMargin() {
        return Math.max(this.mMaxLayoutHeight - this.mContentHeight, 0);
    }

    public void checkSnoozeLeavebehind() {
        if (this.mCheckForLeavebehind) {
            this.mNotificationGutsManager.closeAndSaveGuts(true, false, false, -1, -1, false);
            this.mCheckForLeavebehind = false;
        }
    }

    public void resetCheckSnoozeLeavebehind() {
        this.mCheckForLeavebehind = true;
    }

    public void onExpansionStarted() {
        this.mIsExpansionChanging = true;
        this.mAmbientState.setExpansionChanging(true);
        checkSnoozeLeavebehind();
    }

    public void onExpansionStopped() {
        this.mIsExpansionChanging = false;
        resetCheckSnoozeLeavebehind();
        this.mAmbientState.setExpansionChanging(false);
        if (this.mIsExpanded) {
            return;
        }
        resetScrollPosition();
        this.mStatusBar.resetUserExpandedStates();
        clearTemporaryViews();
        clearUserLockedViews();
        ArrayList<ExpandableView> draggedViews = this.mAmbientState.getDraggedViews();
        if (draggedViews.size() > 0) {
            draggedViews.clear();
            updateContinuousShadowDrawing();
        }
    }

    private void clearUserLockedViews() {
        for (int i = 0; i < getChildCount(); i++) {
            ExpandableView expandableView = (ExpandableView) getChildAt(i);
            if (expandableView instanceof ExpandableNotificationRow) {
                ((ExpandableNotificationRow) expandableView).setUserLocked(false);
            }
        }
    }

    private void clearTemporaryViews() {
        clearTemporaryViewsInGroup(this);
        for (int i = 0; i < getChildCount(); i++) {
            ExpandableView expandableView = (ExpandableView) getChildAt(i);
            if (expandableView instanceof ExpandableNotificationRow) {
                clearTemporaryViewsInGroup(((ExpandableNotificationRow) expandableView).getChildrenContainer());
            }
        }
    }

    private void clearTemporaryViewsInGroup(ViewGroup viewGroup) {
        while (viewGroup != null && viewGroup.getTransientViewCount() != 0) {
            viewGroup.removeTransientView(viewGroup.getTransientView(0));
        }
    }

    public void onPanelTrackingStarted() {
        this.mPanelTracking = true;
        this.mAmbientState.setPanelTracking(true);
        resetExposedMenuView(true, true);
    }

    public void onPanelTrackingStopped() {
        this.mPanelTracking = false;
        this.mAmbientState.setPanelTracking(false);
    }

    public void resetScrollPosition() {
        this.mScroller.abortAnimation();
        setOwnScrollY(0);
    }

    private void setIsExpanded(boolean z) {
        boolean z2 = z != this.mIsExpanded;
        this.mIsExpanded = z;
        this.mStackScrollAlgorithm.setIsExpanded(z);
        this.mAmbientState.setShadeExpanded(z);
        this.mStateAnimator.setShadeExpanded(z);
        this.mSwipeHelper.setIsExpanded(z);
        this.mSwipeHelper.setIsQsExpanded(this.mQsExpanded);
        if (z2) {
            if (!this.mIsExpanded) {
                this.mGroupManager.collapseAllGroups();
                this.mExpandHelper.cancelImmediately();
            }
            updateNotificationAnimationStates();
            updateChronometers();
            requestChildrenUpdate();
        }
    }

    private void updateChronometers() {
        int childCount = getChildCount();
        for (int i = 0; i < childCount; i++) {
            updateChronometerForChild(getChildAt(i));
        }
    }

    private void updateChronometerForChild(View view) {
        if (view instanceof ExpandableNotificationRow) {
            ((ExpandableNotificationRow) view).setChronometerRunning(this.mIsExpanded);
        }
    }

    @Override // com.android.systemui.statusbar.notification.row.ExpandableView.OnHeightChangedListener
    public void onHeightChanged(ExpandableView expandableView, boolean z) {
        updateContentHeight();
        updateScrollPositionOnExpandInBottom(expandableView);
        clampScrollPosition();
        notifyHeightChangeListener(expandableView, z);
        ExpandableNotificationRow expandableNotificationRow = expandableView instanceof ExpandableNotificationRow ? (ExpandableNotificationRow) expandableView : null;
        NotificationSection firstVisibleSection = getFirstVisibleSection();
        ActivatableNotificationView firstVisibleChild = firstVisibleSection != null ? firstVisibleSection.getFirstVisibleChild() : null;
        if (expandableNotificationRow != null && (expandableNotificationRow == firstVisibleChild || expandableNotificationRow.getNotificationParent() == firstVisibleChild)) {
            updateAlgorithmLayoutMinHeight();
        }
        if (z) {
            requestAnimationOnViewResize(expandableNotificationRow);
        }
        requestChildrenUpdate();
    }

    @Override // com.android.systemui.statusbar.notification.row.ExpandableView.OnHeightChangedListener
    public void onReset(ExpandableView expandableView) {
        updateAnimationState(expandableView);
        updateChronometerForChild(expandableView);
    }

    private void updateScrollPositionOnExpandInBottom(ExpandableView expandableView) {
        if (!(expandableView instanceof ExpandableNotificationRow) || onKeyguard()) {
            return;
        }
        ExpandableNotificationRow expandableNotificationRow = (ExpandableNotificationRow) expandableView;
        if (!expandableNotificationRow.isUserLocked() || expandableNotificationRow == getFirstChildNotGone() || expandableNotificationRow.isSummaryWithChildren()) {
            return;
        }
        float translationY = expandableNotificationRow.getTranslationY() + expandableNotificationRow.getActualHeight();
        if (expandableNotificationRow.isChildInGroup()) {
            translationY += expandableNotificationRow.getNotificationParent().getTranslationY();
        }
        int intrinsicHeight = this.mMaxLayoutHeight + ((int) this.mStackTranslation);
        NotificationSection lastVisibleSection = getLastVisibleSection();
        if (expandableNotificationRow != (lastVisibleSection == null ? null : lastVisibleSection.getLastVisibleChild()) && this.mShelf.getVisibility() != 8) {
            intrinsicHeight -= this.mShelf.getIntrinsicHeight() + this.mPaddingBetweenElements;
        }
        float f = intrinsicHeight;
        if (translationY > f) {
            setOwnScrollY((int) ((this.mOwnScrollY + translationY) - f));
            this.mDisallowScrollingInThisMotion = true;
        }
    }

    public void setOnHeightChangedListener(ExpandableView.OnHeightChangedListener onHeightChangedListener) {
        this.mOnHeightChangedListener = onHeightChangedListener;
    }

    public void onChildAnimationFinished() {
        setAnimationRunning(false);
        requestChildrenUpdate();
        runAnimationFinishedRunnables();
        clearTransient();
        clearHeadsUpDisappearRunning();
        if (ColorOSFeatureOption.isColorOSStyle()) {
            postParentInvalidate();
        }
    }

    private void clearHeadsUpDisappearRunning() {
        for (int i = 0; i < getChildCount(); i++) {
            View childAt = getChildAt(i);
            if (childAt instanceof ExpandableNotificationRow) {
                ExpandableNotificationRow expandableNotificationRow = (ExpandableNotificationRow) childAt;
                expandableNotificationRow.setHeadsUpAnimatingAway(false);
                if (expandableNotificationRow.isSummaryWithChildren()) {
                    Iterator<ExpandableNotificationRow> it = expandableNotificationRow.getNotificationChildren().iterator();
                    while (it.hasNext()) {
                        it.next().setHeadsUpAnimatingAway(false);
                    }
                }
            }
        }
    }

    private void clearTransient() {
        Iterator<ExpandableView> it = this.mClearTransientViewsWhenFinished.iterator();
        while (it.hasNext()) {
            StackStateAnimator.removeTransientView(it.next());
        }
        this.mClearTransientViewsWhenFinished.clear();
    }

    private void runAnimationFinishedRunnables() {
        Iterator<Runnable> it = this.mAnimationFinishedRunnables.iterator();
        while (it.hasNext()) {
            it.next().run();
        }
        this.mAnimationFinishedRunnables.clear();
    }

    public void setDimmed(boolean z, boolean z2) {
        boolean zOnKeyguard = z & onKeyguard();
        this.mAmbientState.setDimmed(zOnKeyguard);
        if (z2 && this.mAnimationsEnabled) {
            this.mDimmedNeedsAnimation = true;
            this.mNeedsAnimation = true;
            animateDimmed(zOnKeyguard);
        } else {
            setDimAmount(zOnKeyguard ? 1.0f : 0.0f);
        }
        requestChildrenUpdate();
    }

    @VisibleForTesting
    boolean isDimmed() {
        return this.mAmbientState.isDimmed();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setDimAmount(float f) {
        this.mDimAmount = f;
        updateBackgroundDimming();
    }

    private void animateDimmed(boolean z) {
        ValueAnimator valueAnimator = this.mDimAnimator;
        if (valueAnimator != null) {
            valueAnimator.cancel();
        }
        float f = z ? 1.0f : 0.0f;
        float f2 = this.mDimAmount;
        if (f == f2) {
            return;
        }
        this.mDimAnimator = TimeAnimator.ofFloat(f2, f);
        this.mDimAnimator.setDuration(220L);
        this.mDimAnimator.setInterpolator(Interpolators.FAST_OUT_SLOW_IN);
        this.mDimAnimator.addListener(this.mDimEndListener);
        this.mDimAnimator.addUpdateListener(this.mDimUpdateListener);
        this.mDimAnimator.start();
    }

    private void setHideSensitive(boolean z, boolean z2) {
        if (z != this.mAmbientState.isHideSensitive()) {
            int childCount = getChildCount();
            for (int i = 0; i < childCount; i++) {
                ((ExpandableView) getChildAt(i)).setHideSensitiveForIntrinsicHeight(z);
            }
            this.mAmbientState.setHideSensitive(z);
            if (z2 && this.mAnimationsEnabled) {
                this.mHideSensitiveNeedsAnimation = true;
                this.mNeedsAnimation = true;
            }
            updateContentHeight();
            requestChildrenUpdate();
        }
    }

    public void setActivatedChild(ActivatableNotificationView activatableNotificationView) {
        this.mAmbientState.setActivatedChild(activatableNotificationView);
        if (this.mAnimationsEnabled) {
            this.mActivateNeedsAnimation = true;
            this.mNeedsAnimation = true;
        }
        requestChildrenUpdate();
    }

    public ActivatableNotificationView getActivatedChild() {
        return this.mAmbientState.getActivatedChild();
    }

    private void applyCurrentState() {
        int childCount = getChildCount();
        for (int i = 0; i < childCount; i++) {
            ((ExpandableView) getChildAt(i)).applyViewState();
        }
        NotificationLogger.OnChildLocationsChangedListener onChildLocationsChangedListener = this.mListener;
        if (onChildLocationsChangedListener != null) {
            onChildLocationsChangedListener.onChildLocationsChanged();
        }
        runAnimationFinishedRunnables();
        setAnimationRunning(false);
        updateBackground();
        updateViewShadows();
        updateClippingToTopRoundedCorner();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateViewShadows() {
        for (int i = 0; i < getChildCount(); i++) {
            ExpandableView expandableView = (ExpandableView) getChildAt(i);
            if (expandableView.getVisibility() != 8) {
                this.mTmpSortedChildren.add(expandableView);
            }
        }
        Collections.sort(this.mTmpSortedChildren, this.mViewPositionComparator);
        ExpandableView expandableView2 = null;
        int i2 = 0;
        while (i2 < this.mTmpSortedChildren.size()) {
            ExpandableView expandableView3 = this.mTmpSortedChildren.get(i2);
            float translationZ = expandableView3.getTranslationZ();
            float translationZ2 = (expandableView2 == null ? translationZ : expandableView2.getTranslationZ()) - translationZ;
            if (translationZ2 <= 0.0f || translationZ2 >= 0.1f) {
                expandableView3.setFakeShadowIntensity(0.0f, 0.0f, 0, 0);
            } else {
                expandableView3.setFakeShadowIntensity(translationZ2 / 0.1f, expandableView2.getOutlineAlpha(), (int) (((expandableView2.getTranslationY() + expandableView2.getActualHeight()) - expandableView3.getTranslationY()) - expandableView2.getExtraBottomPadding()), expandableView2.getOutlineTranslation());
            }
            i2++;
            expandableView2 = expandableView3;
        }
        this.mTmpSortedChildren.clear();
    }

    public void updateDecorViews(boolean z) {
        if (z == this.mUsingLightTheme) {
            return;
        }
        this.mUsingLightTheme = z;
        int colorAttrDefaultColor = Utils.getColorAttrDefaultColor(new ContextThemeWrapper(this.mContext, z ? R.style.Theme_SystemUI_Light : R.style.Theme_SystemUI), R.attr.wallpaperTextColor);
        this.mFooterView.setTextColor(colorAttrDefaultColor);
        this.mEmptyShadeView.setTextColor(colorAttrDefaultColor);
    }

    public void goToFullShade(long j) {
        this.mGoToFullShadeNeedsAnimation = true;
        this.mGoToFullShadeDelay = j;
        this.mNeedsAnimation = true;
        requestChildrenUpdate();
    }

    public void cancelExpandHelper() {
        this.mExpandHelper.cancel();
    }

    public void setIntrinsicPadding(int i) {
        this.mIntrinsicPadding = i;
        this.mAmbientState.setIntrinsicPadding(i);
    }

    public int getIntrinsicPadding() {
        return this.mIntrinsicPadding;
    }

    public float getNotificationsTopY() {
        return this.mTopPadding + getStackTranslation();
    }

    public void setDark(boolean z, boolean z2, PointF pointF) {
        if (this.mAmbientState.isDark() == z) {
            return;
        }
        this.mAmbientState.setDark(z);
        if (z2 && this.mAnimationsEnabled) {
            this.mDarkNeedsAnimation = true;
            this.mDarkAnimationOriginIndex = findDarkAnimationOriginIndex(pointF);
            this.mNeedsAnimation = true;
        } else {
            setDarkAmount(z ? 1.0f : 0.0f);
            updateBackground();
        }
        requestChildrenUpdate();
        updateWillNotDraw();
        notifyHeightChangeListener(this.mShelf);
    }

    private void updatePanelTranslation() {
        setTranslationX(this.mHorizontalPanelTranslation + (this.mAntiBurnInOffsetX * this.mInterpolatedDarkAmount));
    }

    public void setHorizontalPanelTranslation(float f) {
        this.mHorizontalPanelTranslation = f;
        updatePanelTranslation();
    }

    private void updateWillNotDraw() {
        setWillNotDraw(!(this.mShouldDrawNotificationBackground));
    }

    private void setDarkAmount(float f) {
        setDarkAmount(f, f);
    }

    public void setDarkAmount(float f, float f2) {
        this.mLinearDarkAmount = f;
        this.mInterpolatedDarkAmount = f2;
        boolean zIsFullyDark = this.mAmbientState.isFullyDark();
        boolean zIsDarkAtAll = this.mAmbientState.isDarkAtAll();
        this.mAmbientState.setDarkAmount(f2);
        boolean zIsFullyDark2 = this.mAmbientState.isFullyDark();
        boolean zIsDarkAtAll2 = this.mAmbientState.isDarkAtAll();
        if (zIsFullyDark2 != zIsFullyDark) {
            updateContentHeight();
            if (zIsFullyDark2) {
                updateDarkShelfVisibility();
            }
        }
        if (!zIsDarkAtAll && zIsDarkAtAll2) {
            resetExposedMenuView(true, true);
        }
        if (zIsFullyDark2 != zIsFullyDark || zIsDarkAtAll != zIsDarkAtAll2) {
            invalidateOutline();
        }
        updateAlgorithmHeightAndPadding();
        updateBackgroundDimming();
        updatePanelTranslation();
        requestChildrenUpdate();
    }

    private void updateDarkShelfVisibility() {
        if (DozeParameters.getInstance(this.mContext).shouldControlScreenOff()) {
            this.mShelf.fadeInTranslating();
        }
        updateClipping();
    }

    public void notifyDarkAnimationStart(boolean z) {
        float f = this.mInterpolatedDarkAmount;
        if (f == 0.0f || f == 1.0f) {
            this.mBackgroundXFactor = z ? 1.8f : 1.5f;
            this.mDarkXInterpolator = z ? Interpolators.FAST_OUT_SLOW_IN_REVERSE : Interpolators.FAST_OUT_SLOW_IN;
        }
    }

    private int findDarkAnimationOriginIndex(PointF pointF) {
        if (pointF != null && pointF.y >= this.mTopPadding) {
            if (pointF.y > getBottomMostNotificationBottom()) {
                return -2;
            }
            ExpandableView closestChildAtRawPosition = getClosestChildAtRawPosition(pointF.x, pointF.y);
            if (closestChildAtRawPosition != null) {
                return getNotGoneIndex(closestChildAtRawPosition);
            }
        }
        return -1;
    }

    private int getNotGoneIndex(View view) {
        int childCount = getChildCount();
        int i = 0;
        for (int i2 = 0; i2 < childCount; i2++) {
            View childAt = getChildAt(i2);
            if (view == childAt) {
                return i;
            }
            if (childAt.getVisibility() != 8) {
                i++;
            }
        }
        return -1;
    }

    public void setFooterView(FooterView footerView) {
        int iIndexOfChild;
        FooterView footerView2 = this.mFooterView;
        if (footerView2 != null) {
            iIndexOfChild = indexOfChild(footerView2);
            removeView(this.mFooterView);
        } else {
            iIndexOfChild = -1;
        }
        this.mFooterView = footerView;
        addView(this.mFooterView, iIndexOfChild);
    }

    public void setEmptyShadeView(EmptyShadeView emptyShadeView) {
        int iIndexOfChild;
        EmptyShadeView emptyShadeView2 = this.mEmptyShadeView;
        if (emptyShadeView2 != null) {
            iIndexOfChild = indexOfChild(emptyShadeView2);
            removeView(this.mEmptyShadeView);
        } else {
            iIndexOfChild = -1;
        }
        this.mEmptyShadeView = emptyShadeView;
        addView(this.mEmptyShadeView, iIndexOfChild);
    }

    public void updateEmptyShadeView(boolean z) {
        this.mEmptyShadeView.setVisible(z, this.mIsExpanded && this.mAnimationsEnabled);
        int textResource = this.mEmptyShadeView.getTextResource();
        int i = this.mStatusBar.areNotificationsHidden() ? R.string.dnd_suppressing_shade_text : R.string.empty_shade_text;
        if (textResource != i) {
            this.mEmptyShadeView.setText(i);
        }
    }

    public void updateFooterView(boolean z, boolean z2) {
        if (this.mFooterView == null) {
            return;
        }
        boolean z3 = this.mIsExpanded && this.mAnimationsEnabled;
        if (ColorOSFeatureOption.isColorOSStyle() && !z) {
            z3 = false;
        }
        this.mFooterView.setVisible(z, z3);
        this.mFooterView.setSecondaryVisible(z2, z3);
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mFooterView.setFirstVisible(false);
            if (FeatureOption.isOppoVersionExp()) {
                return;
            }
            this.mFooterView.setStowContentVisible(!this.mStatusBar.isKeyguardShowing() && ((NotificationCenterHelper) NotificationCenterManager.getInstance().getHelper(NotificationCenterHelper.class)).shouldShowingStowIcon(this.mEntryManager.getNotificationData().getNotificationsForCurrentUser()));
        }
    }

    public void setDismissAllInProgress(boolean z) {
        this.mDismissAllInProgress = z;
        this.mAmbientState.setDismissAllInProgress(z);
        handleDismissAllClipping();
    }

    private void handleDismissAllClipping() {
        int childCount = getChildCount();
        boolean zCanChildBeDismissed = false;
        for (int i = 0; i < childCount; i++) {
            ExpandableView expandableView = (ExpandableView) getChildAt(i);
            if (expandableView.getVisibility() != 8) {
                if (this.mDismissAllInProgress && zCanChildBeDismissed) {
                    expandableView.setMinClipTopAmount(expandableView.getClipTopAmount());
                } else {
                    expandableView.setMinClipTopAmount(0);
                }
                zCanChildBeDismissed = StackScrollAlgorithm.canChildBeDismissed(expandableView);
            }
        }
    }

    public boolean isFooterViewNotGone() {
        FooterView footerView = this.mFooterView;
        return (footerView == null || footerView.getVisibility() == 8 || this.mFooterView.willBeGone()) ? false : true;
    }

    public boolean isFooterViewContentVisible() {
        FooterView footerView = this.mFooterView;
        return footerView != null && footerView.isContentVisible();
    }

    public int getFooterViewHeight() {
        FooterView footerView = this.mFooterView;
        if (footerView == null) {
            return 0;
        }
        return this.mPaddingBetweenElements + footerView.getHeight();
    }

    public FooterView getFooterView() {
        return this.mFooterView;
    }

    public int getEmptyShadeViewHeight() {
        return this.mEmptyShadeView.getHeight();
    }

    public float getBottomMostNotificationBottom() {
        int childCount = getChildCount();
        float f = 0.0f;
        for (int i = 0; i < childCount; i++) {
            ExpandableView expandableView = (ExpandableView) getChildAt(i);
            if (expandableView.getVisibility() != 8) {
                float translationY = (expandableView.getTranslationY() + expandableView.getActualHeight()) - expandableView.getClipBottomAmount();
                if (translationY > f) {
                    f = translationY;
                }
            }
        }
        return f + getStackTranslation();
    }

    public void setStatusBar(StatusBar statusBar) {
        this.mStatusBar = statusBar;
    }

    public void setGroupManager(NotificationGroupManager notificationGroupManager) {
        this.mGroupManager = notificationGroupManager;
        this.mGroupManager.addOnGroupChangeListener(this.mOnGroupChangeListener);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void requestAnimateEverything() {
        if (this.mIsExpanded && this.mAnimationsEnabled) {
            this.mEverythingNeedsAnimation = true;
            this.mNeedsAnimation = true;
            requestChildrenUpdate();
        }
    }

    public boolean isBelowLastNotification(float f, float f2) {
        for (int childCount = getChildCount() - 1; childCount >= 0; childCount--) {
            ExpandableView expandableView = (ExpandableView) getChildAt(childCount);
            if (expandableView.getVisibility() != 8) {
                float y = expandableView.getY();
                if (y > f2) {
                    return false;
                }
                boolean z = f2 > (((float) expandableView.getActualHeight()) + y) - ((float) expandableView.getClipBottomAmount());
                FooterView footerView = this.mFooterView;
                if (expandableView == footerView) {
                    if (!z && !footerView.isOnEmptySpace(f - footerView.getX(), f2 - y)) {
                        return false;
                    }
                } else {
                    if (expandableView == this.mEmptyShadeView) {
                        return true;
                    }
                    if (!z) {
                        return false;
                    }
                }
            }
        }
        return f2 > ((float) this.mTopPadding) + this.mStackTranslation;
    }

    public void onInitializeAccessibilityEventInternal(AccessibilityEvent accessibilityEvent) {
        super.onInitializeAccessibilityEventInternal(accessibilityEvent);
        accessibilityEvent.setScrollable(this.mScrollable);
        accessibilityEvent.setScrollX(this.mScrollX);
        accessibilityEvent.setMaxScrollX(this.mScrollX);
        accessibilityEvent.setScrollY(this.mOwnScrollY);
        accessibilityEvent.setMaxScrollY(getScrollRange());
    }

    public void onInitializeAccessibilityNodeInfoInternal(AccessibilityNodeInfo accessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfoInternal(accessibilityNodeInfo);
        if (this.mScrollable) {
            accessibilityNodeInfo.setScrollable(true);
            if (this.mBackwardScrollable) {
                accessibilityNodeInfo.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD);
                accessibilityNodeInfo.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_UP);
            }
            if (this.mForwardScrollable) {
                accessibilityNodeInfo.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD);
                accessibilityNodeInfo.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_DOWN);
            }
        }
        accessibilityNodeInfo.setClassName(ScrollView.class.getName());
    }

    @Override // com.android.systemui.statusbar.notification.stack.NotificationListContainer
    public void generateChildOrderChangedEvent() {
        if (this.mIsExpanded && this.mAnimationsEnabled) {
            this.mGenerateChildOrderChangedEvent = true;
            this.mNeedsAnimation = true;
            requestChildrenUpdate();
        }
    }

    @Override // com.android.systemui.statusbar.notification.stack.NotificationListContainer
    public int getContainerChildCount() {
        return getChildCount();
    }

    @Override // com.android.systemui.statusbar.notification.stack.NotificationListContainer
    public View getContainerChildAt(int i) {
        return getChildAt(i);
    }

    @Override // com.android.systemui.statusbar.notification.stack.NotificationListContainer
    public void removeContainerView(View view) {
        Assert.isMainThread();
        removeView(view);
    }

    @Override // com.android.systemui.statusbar.notification.stack.NotificationListContainer
    public void addContainerView(View view) {
        Assert.isMainThread();
        addView(view);
    }

    public void runAfterAnimationFinished(Runnable runnable) {
        this.mAnimationFinishedRunnables.add(runnable);
    }

    public void setHeadsUpManager(HeadsUpManagerPhone headsUpManagerPhone) {
        this.mHeadsUpManager = headsUpManagerPhone;
        this.mHeadsUpManager.addListener(this.mRoundnessManager);
        this.mHeadsUpManager.setAnimationStateHandler(new HeadsUpManagerPhone.AnimationStateHandler() { // from class: com.android.systemui.statusbar.notification.stack.-$$Lambda$2kmwH5TzrEUhlI4yYwStAmSu1DU
            @Override // com.android.systemui.statusbar.phone.HeadsUpManagerPhone.AnimationStateHandler
            public final void setHeadsUpGoingAwayAnimationsAllowed(boolean z) {
                this.f$0.setHeadsUpGoingAwayAnimationsAllowed(z);
            }
        });
    }

    public void generateHeadsUpAnimation(NotificationEntry notificationEntry, boolean z) {
        generateHeadsUpAnimation(notificationEntry.getHeadsUpAnimationView(), z);
    }

    public void generateHeadsUpAnimation(ExpandableNotificationRow expandableNotificationRow, boolean z) {
        if (this.mAnimationsEnabled) {
            if (z || this.mHeadsUpGoingAwayAnimationsAllowed) {
                this.mHeadsUpChangeAnimations.add(new Pair<>(expandableNotificationRow, Boolean.valueOf(z)));
                this.mNeedsAnimation = true;
                if (!this.mIsExpanded && !z) {
                    expandableNotificationRow.setHeadsUpAnimatingAway(true);
                }
                requestChildrenUpdate();
            }
        }
    }

    public void setHeadsUpBoundaries(int i, int i2) {
        this.mAmbientState.setMaxHeadsUpTranslation(i - i2);
        this.mStateAnimator.setHeadsUpAppearHeightBottom(i);
        requestChildrenUpdate();
    }

    public void setTrackingHeadsUp(ExpandableNotificationRow expandableNotificationRow) {
        this.mTrackingHeadsUp = expandableNotificationRow != null;
        this.mRoundnessManager.setTrackingHeadsUp(expandableNotificationRow);
    }

    public void setScrimController(ScrimController scrimController) {
        this.mScrimController = scrimController;
        this.mScrimController.setScrimBehindChangeRunnable(new Runnable() { // from class: com.android.systemui.statusbar.notification.stack.-$$Lambda$NotificationStackScrollLayout$EebmavE8B0v9pYEId75j8vvZNvI
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.updateBackgroundDimming();
            }
        });
    }

    public void forceNoOverlappingRendering(boolean z) {
        this.mForceNoOverlappingRendering = z;
    }

    @Override // android.view.View
    public boolean hasOverlappingRendering() {
        return !this.mForceNoOverlappingRendering && super.hasOverlappingRendering();
    }

    public void setAnimationRunning(boolean z) {
        if (z != this.mAnimationRunning) {
            if (z) {
                getViewTreeObserver().addOnPreDrawListener(this.mRunningAnimationUpdater);
            } else {
                getViewTreeObserver().removeOnPreDrawListener(this.mRunningAnimationUpdater);
            }
            this.mAnimationRunning = z;
            updateContinuousShadowDrawing();
        }
    }

    public boolean isExpanded() {
        return this.mIsExpanded;
    }

    public void setPulsing(boolean z, boolean z2) {
        if (this.mPulsing || z) {
            this.mPulsing = z;
            updateClipping();
            this.mAmbientState.setPulsing(z);
            this.mSwipeHelper.setPulsing(z);
            updateNotificationAnimationStates();
            updateAlgorithmHeightAndPadding();
            updateContentHeight();
            requestChildrenUpdate();
            notifyHeightChangeListener(null, z2);
        }
    }

    public void setQsExpanded(boolean z) {
        this.mQsExpanded = z;
        updateAlgorithmLayoutMinHeight();
        updateScrollability();
    }

    public void setQsExpansionFraction(float f) {
        this.mQsExpansionFraction = f;
        if (!ColorOSFeatureOption.isColorOSStyle() || NotificationUtil.getFraction() == f) {
            return;
        }
        if (LogUtil.sInternal) {
            LogUtil.internal(LogUtil.TAG_NOTIFICATION, TAG, "setQsExpansionFraction--qsExpansionFraction: " + f + "--onKeyguard(): " + onKeyguard());
        }
        NotificationUtil.setFraction(f);
        if (onKeyguard()) {
            for (int i = 0; i < getChildCount(); i++) {
                ExpandableView expandableView = (ExpandableView) getChildAt(i);
                ExpandableViewState viewState = expandableView.getViewState();
                if ((expandableView instanceof ActivatableNotificationView) && ((expandableView.getVisibility() == 0 && !expandableView.willBeGone()) || (!viewState.hidden && !viewState.gone))) {
                    ActivatableNotificationView activatableNotificationView = (ActivatableNotificationView) expandableView;
                    float f2 = (1.0f - f) * 3.333f;
                    if (this.mRoundnessManager.isFirstInFirstContainChildSection(activatableNotificationView)) {
                        activatableNotificationView.setTopRoundness(f2, false);
                    }
                }
            }
        }
    }

    private void setOwnScrollY(int i) {
        if (i != this.mOwnScrollY) {
            onScrollChanged(this.mScrollX, i, this.mScrollX, this.mOwnScrollY);
            this.mOwnScrollY = i;
            updateOnScrollChange();
        }
    }

    private void updateOnScrollChange() {
        updateForwardAndBackwardScrollability();
        requestChildrenUpdate();
    }

    private void updateScrollAnchor() {
        View childAt;
        View childAt2;
        int iIndexOfChild = indexOfChild(this.mScrollAnchorView);
        while (this.mScrollAnchorViewY < 0) {
            int i = iIndexOfChild + 1;
            while (true) {
                if (i >= getChildCount()) {
                    childAt2 = null;
                    break;
                }
                childAt2 = getChildAt(i);
                if (childAt2.getVisibility() != 8 && (childAt2 instanceof ExpandableNotificationRow)) {
                    iIndexOfChild = i;
                    break;
                }
                i++;
            }
            if (childAt2 == null) {
                break;
            }
            this.mScrollAnchorViewY += (int) (childAt2.getTranslationY() - this.mScrollAnchorView.getTranslationY());
            this.mScrollAnchorView = childAt2;
        }
        while (iIndexOfChild > 0 && this.mScrollAnchorViewY > 0) {
            int i2 = iIndexOfChild - 1;
            while (true) {
                if (i2 < 0) {
                    childAt = null;
                    break;
                }
                childAt = getChildAt(i2);
                if (childAt.getVisibility() != 8 && (childAt instanceof ExpandableNotificationRow)) {
                    iIndexOfChild = i2;
                    break;
                }
                i2--;
            }
            if (childAt == null) {
                return;
            }
            float translationY = this.mScrollAnchorView.getTranslationY() - childAt.getTranslationY();
            int i3 = this.mScrollAnchorViewY;
            if (translationY < i3) {
                this.mScrollAnchorViewY = i3 - ((int) translationY);
                this.mScrollAnchorView = childAt;
            }
        }
    }

    public void setShelf(NotificationShelf notificationShelf) {
        int iIndexOfChild;
        NotificationShelf notificationShelf2 = this.mShelf;
        if (notificationShelf2 != null) {
            iIndexOfChild = indexOfChild(notificationShelf2);
            removeView(this.mShelf);
        } else {
            iIndexOfChild = -1;
        }
        this.mShelf = notificationShelf;
        addView(this.mShelf, iIndexOfChild);
        this.mAmbientState.setShelf(notificationShelf);
        this.mStateAnimator.setShelf(notificationShelf);
        notificationShelf.bind(this.mAmbientState, this);
    }

    public NotificationShelf getNotificationShelf() {
        return this.mShelf;
    }

    @Override // com.android.systemui.statusbar.notification.stack.NotificationListContainer
    public void setMaxDisplayedNotifications(int i) {
        if (this.mMaxDisplayedNotifications != i) {
            this.mMaxDisplayedNotifications = i;
            updateContentHeight();
            notifyHeightChangeListener(this.mShelf);
        }
    }

    public void setShouldShowShelfOnly(boolean z) {
        this.mShouldShowShelfOnly = z;
        updateAlgorithmLayoutMinHeight();
        if (LogUtil.sInternal) {
            StringBuilder sb = new StringBuilder();
            sb.append("Mark--setShouldShowShelfOnly: ");
            sb.append(this.mShouldShowShelfOnly);
            sb.append(" , mQsExpanded || isHeadsUpTransition(): ");
            sb.append(this.mQsExpanded || isHeadsUpTransition());
            sb.append(" , getLayoutMinHeight(): ");
            sb.append(getLayoutMinHeight());
            LogUtil.trace(LogUtil.TAG_NOTIFICATION, TAG, sb.toString(), new Throwable());
        }
    }

    public int getMinExpansionHeight() {
        return this.mShelf.getIntrinsicHeight() - getMinExpansionAdjustHeight();
    }

    public int getMinExpansionAdjustHeight() {
        return (this.mShelf.getIntrinsicHeight() - this.mStatusBarHeight) / 2;
    }

    public void setInHeadsUpPinnedMode(boolean z) {
        this.mInHeadsUpPinnedMode = z;
        updateClipping();
    }

    public boolean isInHeadsUpPinnedMode() {
        return this.mInHeadsUpPinnedMode;
    }

    public boolean isHeadsUpAnimatingAway() {
        return this.mHeadsUpAnimatingAway;
    }

    public NotificationEntryManager getEntryManager() {
        return this.mEntryManager;
    }

    public void setHeadsUpAnimatingAway(boolean z) {
        this.mHeadsUpAnimatingAway = z;
        updateClipping();
    }

    @VisibleForTesting
    protected void setStatusBarState(int i) {
        this.mStatusBarState = i;
        this.mAmbientState.setStatusBarState(i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onStatePostChange() {
        boolean zOnKeyguard = onKeyguard();
        boolean zIsAnyProfilePublicMode = this.mLockscreenUserManager.isAnyProfilePublicMode();
        HeadsUpAppearanceController headsUpAppearanceController = this.mHeadsUpAppearanceController;
        if (headsUpAppearanceController != null) {
            headsUpAppearanceController.setPublicMode(zIsAnyProfilePublicMode);
        }
        SysuiStatusBarStateController sysuiStatusBarStateController = (SysuiStatusBarStateController) Dependency.get(StatusBarStateController.class);
        setHideSensitive(zIsAnyProfilePublicMode, sysuiStatusBarStateController.goingToFullShade());
        setDimmed(zOnKeyguard, sysuiStatusBarStateController.fromShadeLocked());
        setExpandingEnabled(!zOnKeyguard);
        ActivatableNotificationView activatedChild = getActivatedChild();
        setActivatedChild(null);
        if (activatedChild != null) {
            activatedChild.makeInactive(false);
        }
        updateFooter();
        requestChildrenUpdate();
        onUpdateRowStates();
        this.mEntryManager.updateNotifications();
    }

    public void setExpandingVelocity(float f) {
        this.mAmbientState.setExpandingVelocity(f);
    }

    public float getOpeningHeight() {
        if (this.mEmptyShadeView.getVisibility() == 8) {
            return getMinExpansionHeight();
        }
        return getAppearEndPosition();
    }

    public void setIsFullWidth(boolean z) {
        this.mAmbientState.setPanelFullWidth(z);
    }

    public void setUnlockHintRunning(boolean z) {
        this.mAmbientState.setUnlockHintRunning(z);
    }

    public void setQsCustomizerShowing(boolean z) {
        this.mAmbientState.setQsCustomizerShowing(z);
        requestChildrenUpdate();
    }

    public void setHeadsUpGoingAwayAnimationsAllowed(boolean z) {
        this.mHeadsUpGoingAwayAnimationsAllowed = z;
    }

    public void setAntiBurnInOffsetX(int i) {
        this.mAntiBurnInOffsetX = i;
        updatePanelTranslation();
    }

    @Override // com.android.systemui.Dumpable
    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        String str;
        Object[] objArr = new Object[9];
        objArr[0] = getClass().getSimpleName();
        objArr[1] = this.mPulsing ? "T" : "f";
        objArr[2] = this.mAmbientState.isQsCustomizerShowing() ? "T" : "f";
        if (getVisibility() == 0) {
            str = "visible";
        } else {
            str = getVisibility() == 8 ? "gone" : "invisible";
        }
        objArr[3] = str;
        objArr[4] = Float.valueOf(getAlpha());
        objArr[5] = Integer.valueOf(this.mAmbientState.getScrollY());
        objArr[6] = Integer.valueOf(this.mMaxTopPadding);
        objArr[7] = this.mShouldShowShelfOnly ? "T" : "f";
        objArr[8] = Float.valueOf(this.mQsExpansionFraction);
        printWriter.println(String.format("[%s: pulsing=%s qsCustomizerShowing=%s visibility=%s alpha:%f scrollY:%d maxTopPadding:%d showShelfOnly=%s qsExpandFraction=%f]", objArr));
        int childCount = getChildCount();
        printWriter.println("  Number of children: " + childCount);
        printWriter.println();
        for (int i = 0; i < childCount; i++) {
            ExpandableView expandableView = (ExpandableView) getChildAt(i);
            expandableView.dump(fileDescriptor, printWriter, strArr);
            if (!(expandableView instanceof ExpandableNotificationRow)) {
                printWriter.println("  " + expandableView.getClass().getSimpleName());
                ExpandableViewState viewState = expandableView.getViewState();
                if (viewState == null) {
                    printWriter.println("    no viewState!!!");
                } else {
                    printWriter.print("    ");
                    viewState.dump(fileDescriptor, printWriter, strArr);
                    printWriter.println();
                    printWriter.println();
                }
            }
        }
        int transientViewCount = getTransientViewCount();
        printWriter.println("  Transient Views: " + transientViewCount);
        for (int i2 = 0; i2 < transientViewCount; i2++) {
            ((ExpandableView) getTransientView(i2)).dump(fileDescriptor, printWriter, strArr);
        }
        ArrayList<ExpandableView> draggedViews = this.mAmbientState.getDraggedViews();
        int size = draggedViews.size();
        printWriter.println("  Dragged Views: " + size);
        for (int i3 = 0; i3 < size; i3++) {
            draggedViews.get(i3).dump(fileDescriptor, printWriter, strArr);
        }
    }

    public boolean isFullyDark() {
        return this.mAmbientState.isFullyDark();
    }

    public void addOnExpandedHeightListener(BiConsumer<Float, Float> biConsumer) {
        this.mExpandedHeightListeners.add(biConsumer);
    }

    public void removeOnExpandedHeightListener(BiConsumer<Float, Float> biConsumer) {
        this.mExpandedHeightListeners.remove(biConsumer);
    }

    public void setHeadsUpAppearanceController(HeadsUpAppearanceController headsUpAppearanceController) {
        this.mHeadsUpAppearanceController = headsUpAppearanceController;
    }

    public void setIconAreaController(NotificationIconAreaController notificationIconAreaController) {
        this.mIconAreaController = notificationIconAreaController;
    }

    public void manageNotifications(View view) {
        this.mStatusBar.startActivity(new Intent("android.settings.ALL_APPS_NOTIFICATION_SETTINGS"), true, true, 536870912);
    }

    /* JADX WARN: Code duplicated, block: B:20:0x0052  */
    public void clearNotifications(final int i, boolean z) {
        int childCount = getChildCount();
        ArrayList<View> arrayList = new ArrayList<>(childCount);
        final ArrayList arrayList2 = new ArrayList(childCount);
        for (int i2 = 0; i2 < childCount; i2++) {
            View childAt = getChildAt(i2);
            if (childAt instanceof ExpandableNotificationRow) {
                ExpandableNotificationRow expandableNotificationRow = (ExpandableNotificationRow) childAt;
                boolean clipBounds = childAt.getClipBounds(this.mTmpRect);
                boolean z2 = true;
                if (includeChildInDismissAll(expandableNotificationRow, i)) {
                    arrayList2.add(expandableNotificationRow);
                    if (childAt.getVisibility() != 0 || (clipBounds && this.mTmpRect.height() <= 0)) {
                        z2 = false;
                    } else {
                        arrayList.add(childAt);
                    }
                } else if (childAt.getVisibility() != 0 || (clipBounds && this.mTmpRect.height() <= 0)) {
                    z2 = false;
                }
                List<ExpandableNotificationRow> notificationChildren = expandableNotificationRow.getNotificationChildren();
                if (notificationChildren != null) {
                    for (ExpandableNotificationRow expandableNotificationRow2 : notificationChildren) {
                        if (includeChildInDismissAll(expandableNotificationRow, i)) {
                            arrayList2.add(expandableNotificationRow2);
                            if (z2 && expandableNotificationRow.areChildrenExpanded()) {
                                boolean clipBounds2 = expandableNotificationRow2.getClipBounds(this.mTmpRect);
                                if (expandableNotificationRow2.getVisibility() == 0 && (!clipBounds2 || this.mTmpRect.height() > 0)) {
                                    arrayList.add(expandableNotificationRow2);
                                }
                            }
                        }
                    }
                }
            }
        }
        if (!arrayList2.isEmpty()) {
            performDismissAllAnimations(arrayList, z, new Runnable() { // from class: com.android.systemui.statusbar.notification.stack.-$$Lambda$NotificationStackScrollLayout$1JoW9tMXjFe-6yv5uN3FfACI74A
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$clearNotifications$6$NotificationStackScrollLayout(arrayList2, i);
                }
            });
        } else if (z) {
            this.mStatusBar.animateCollapsePanels(0);
        }
    }

    public /* synthetic */ void lambda$clearNotifications$6$NotificationStackScrollLayout(ArrayList arrayList, int i) {
        Iterator it = arrayList.iterator();
        while (it.hasNext()) {
            ExpandableNotificationRow expandableNotificationRow = (ExpandableNotificationRow) it.next();
            if (!StackScrollAlgorithm.canChildBeDismissed(expandableNotificationRow)) {
                expandableNotificationRow.resetTranslation();
            } else if (i == 0) {
                this.mEntryManager.removeNotification(expandableNotificationRow.getEntry().key, null, 3);
                if (ColorOSFeatureOption.isColorOSStyle()) {
                    NotificationStatisticUtil.collectHandleNotificationEvent(this.mContext, expandableNotificationRow.getStatusBarNotification(), NotificationStatisticUtil.NOTIFICATION_CLEAR, this.mStatusBar.getBarState());
                }
            } else {
                this.mEntryManager.performRemoveNotification(expandableNotificationRow.getEntry().notification, 3);
                if (ColorOSFeatureOption.isColorOSStyle()) {
                    NotificationStatisticUtil.collectHandleNotificationEvent(getContext(), expandableNotificationRow.getStatusBarNotification(), NotificationStatisticUtil.NOTIFICATION_REMOVE, this.mStatusBar.getBarState());
                }
            }
        }
        if (i == 0) {
            try {
                this.mBarService.onClearAllNotifications(this.mLockscreenUserManager.getCurrentUserId());
            } catch (Exception unused) {
            }
        }
    }

    private boolean includeChildInDismissAll(ExpandableNotificationRow expandableNotificationRow, int i) {
        return StackScrollAlgorithm.canChildBeDismissed(expandableNotificationRow) && matchesSelection(expandableNotificationRow, i);
    }

    private void performDismissAllAnimations(ArrayList<View> arrayList, final boolean z, final Runnable runnable) {
        Runnable runnable2 = new Runnable() { // from class: com.android.systemui.statusbar.notification.stack.-$$Lambda$NotificationStackScrollLayout$8o2iImMhaTZ7Gun7Mkd880s2UAI
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$performDismissAllAnimations$7$NotificationStackScrollLayout(z, runnable);
            }
        };
        if (arrayList.isEmpty()) {
            runnable2.run();
            return;
        }
        setDismissAllInProgress(true);
        int iMax = 70;
        int i = 20;
        int size = arrayList.size() - 1;
        while (size >= 0) {
            dismissViewAnimated(arrayList.get(size), size == 0 ? runnable2 : null, i, 240L);
            iMax = Math.max(50, iMax - 10);
            i += iMax;
            size--;
        }
    }

    public /* synthetic */ void lambda$performDismissAllAnimations$7$NotificationStackScrollLayout(boolean z, Runnable runnable) {
        if (z) {
            this.mStatusBar.animateCollapsePanels(0);
            setDismissAllInProgress(false);
            runnable.run();
        } else {
            setDismissAllInProgress(false);
            runnable.run();
        }
    }

    @VisibleForTesting
    protected void inflateFooterView() {
        FooterView footerView = (FooterView) LayoutInflater.from(this.mContext).inflate(R.layout.status_bar_notification_footer, (ViewGroup) this, false);
        if (ColorOSFeatureOption.isColorOSStyle() && ColorOSFeatureOption.isScreenStickingSupport() && ColorDarkModeUtil.isNightMode(getContext())) {
            footerView.setBackgroundResource(R.drawable.qs_background_primary_compass);
        }
        footerView.setDismissButtonClickListener(new View.OnClickListener() { // from class: com.android.systemui.statusbar.notification.stack.-$$Lambda$NotificationStackScrollLayout$jb93yLqXPL9v1Cdj0rBSBTyAmXo
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$inflateFooterView$8$NotificationStackScrollLayout(view);
            }
        });
        footerView.setManageButtonClickListener(new View.OnClickListener() { // from class: com.android.systemui.statusbar.notification.stack.-$$Lambda$mjP2-ECpzICMymoTPt8MeJd4_PU
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.manageNotifications(view);
            }
        });
        if (ColorOSFeatureOption.isColorOSStyle() && !FeatureOption.isOppoVersionExp()) {
            footerView.setStowButtonClickListener(new View.OnClickListener() { // from class: com.android.systemui.statusbar.notification.stack.-$$Lambda$8YfEjjqRPrEPxgR0N5xXN2MOhDk
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    this.f$0.showStowedNotification(view);
                }
            });
        }
        setFooterView(footerView);
    }

    public /* synthetic */ void lambda$inflateFooterView$8$NotificationStackScrollLayout(View view) {
        this.mMetricsLogger.action(148);
        clearNotifications(0, true);
    }

    private void inflateEmptyShadeView() {
        EmptyShadeView emptyShadeView = (EmptyShadeView) LayoutInflater.from(this.mContext).inflate(R.layout.status_bar_no_notifications, (ViewGroup) this, false);
        emptyShadeView.setText(R.string.empty_shade_text);
        setEmptyShadeView(emptyShadeView);
    }

    public void onUpdateRowStates() {
        changeViewPosition(this.mFooterView, -1);
        changeViewPosition(this.mEmptyShadeView, getChildCount() - 1);
        changeViewPosition(this.mShelf, getChildCount() - 2);
    }

    public void setNotificationPanel(NotificationPanelView notificationPanelView) {
        this.mNotificationPanel = notificationPanelView;
    }

    public void updateIconAreaViews() {
        this.mIconAreaController.updateNotificationIcons();
    }

    public float setPulseHeight(float f) {
        this.mAmbientState.setPulseHeight(f);
        requestChildrenUpdate();
        return Math.max(0.0f, f - this.mAmbientState.getInnerHeight(true));
    }

    public void setDozeAmount(float f) {
        this.mAmbientState.setDozeAmount(f);
        updateContinuousBackgroundDrawing();
        requestChildrenUpdate();
    }

    public void wakeUpFromPulse() {
        setPulseHeight(getPulseHeight());
        int childCount = getChildCount();
        boolean z = true;
        float translationY = -1.0f;
        for (int i = 0; i < childCount; i++) {
            ExpandableView expandableView = (ExpandableView) getChildAt(i);
            if (expandableView.getVisibility() != 8) {
                boolean z2 = expandableView == this.mShelf;
                if ((expandableView instanceof ExpandableNotificationRow) || z2) {
                    if (expandableView.getVisibility() != 0 || z2) {
                        if (!z) {
                            expandableView.setTranslationY(translationY);
                        }
                    } else if (z) {
                        translationY = (expandableView.getTranslationY() + expandableView.getActualHeight()) - this.mShelf.getIntrinsicHeight();
                        z = false;
                    }
                }
            }
        }
        this.mDimmedNeedsAnimation = true;
    }

    @Override // com.android.systemui.statusbar.notification.DynamicPrivacyController.Listener
    public void onDynamicPrivacyChanged() {
        if (this.mIsExpanded) {
            this.mAnimateBottomOnLayout = true;
        }
    }

    @Override // com.coloros.systemui.common.receiver.IReceiverListener
    public void onReceive(Context context, Intent intent) {
        if (intent == null || !"oppo.intent.action.SKIN_CHANGED".equals(intent.getAction())) {
            return;
        }
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "onReceive, action:" + intent.getAction());
        StatusBar statusBar = this.mStatusBar;
        if (statusBar == null || statusBar.getPresenter() == null || !(this.mStatusBar.getPresenter() instanceof StatusBarNotificationPresenter)) {
            return;
        }
        onUiModeChanged();
        ((StatusBarNotificationPresenter) this.mStatusBar.getPresenter()).onUiModeChanged();
        reinflateViews();
    }

    public boolean hasActiveNotifications() {
        return !this.mEntryManager.getNotificationData().getActiveNotifications().isEmpty();
    }

    public void updateSpeedBumpIndex() {
        boolean zIsTopBucket;
        int childCount = getChildCount();
        int i = 0;
        int i2 = 0;
        for (int i3 = 0; i3 < childCount; i3++) {
            View childAt = getChildAt(i3);
            if (childAt.getVisibility() != 8 && (childAt instanceof ExpandableNotificationRow)) {
                ExpandableNotificationRow expandableNotificationRow = (ExpandableNotificationRow) childAt;
                i2++;
                if (this.mHighPriorityBeforeSpeedBump) {
                    zIsTopBucket = expandableNotificationRow.getEntry().isTopBucket();
                } else {
                    zIsTopBucket = true ^ expandableNotificationRow.getEntry().ambient;
                }
                if (zIsTopBucket) {
                    i = i2;
                }
            }
        }
        updateSpeedBumpIndex(i, i == childCount);
    }

    public void updateSectionBoundaries() {
        this.mSectionsManager.updateSectionBoundaries();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateContinuousBackgroundDrawing() {
        boolean z = (this.mAmbientState.isFullyAwake() || this.mAmbientState.getDraggedViews().isEmpty()) ? false : true;
        if (z != this.mContinuousBackgroundUpdate) {
            this.mContinuousBackgroundUpdate = z;
            if (z) {
                getViewTreeObserver().addOnPreDrawListener(this.mBackgroundUpdater);
            } else {
                getViewTreeObserver().removeOnPreDrawListener(this.mBackgroundUpdater);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateContinuousShadowDrawing() {
        boolean z = this.mAnimationRunning || !this.mAmbientState.getDraggedViews().isEmpty();
        if (z != this.mContinuousShadowUpdate) {
            if (z) {
                getViewTreeObserver().addOnPreDrawListener(this.mShadowUpdater);
            } else {
                getViewTreeObserver().removeOnPreDrawListener(this.mShadowUpdater);
            }
            this.mContinuousShadowUpdate = z;
        }
    }

    @Override // com.android.systemui.statusbar.notification.stack.NotificationListContainer
    public void resetExposedMenuView(boolean z, boolean z2) {
        this.mSwipeHelper.resetExposedMenuView(z, z2);
    }

    private static boolean matchesSelection(ExpandableNotificationRow expandableNotificationRow, int i) {
        if (i == 0) {
            return true;
        }
        if (i == 1) {
            return expandableNotificationRow.getEntry().isTopBucket();
        }
        if (i == 2) {
            return !expandableNotificationRow.getEntry().isTopBucket();
        }
        throw new IllegalArgumentException("Unknown selection: " + i);
    }

    static class AnimationEvent {
        static final int ANIMATION_TYPE_ACTIVATED_CHILD = 4;
        static final int ANIMATION_TYPE_ADD = 0;
        static final int ANIMATION_TYPE_ADD_IN_KEYGUARD = 17;
        static final int ANIMATION_TYPE_CHANGE_POSITION = 6;
        static final int ANIMATION_TYPE_DARK = 7;
        static final int ANIMATION_TYPE_DIMMED = 5;
        static final int ANIMATION_TYPE_EVERYTHING = 16;
        static final int ANIMATION_TYPE_GO_TO_FULL_SHADE = 8;
        static final int ANIMATION_TYPE_GROUP_EXPANSION_CHANGED = 11;
        static final int ANIMATION_TYPE_HEADS_UP_APPEAR = 12;
        static final int ANIMATION_TYPE_HEADS_UP_DISAPPEAR = 13;
        static final int ANIMATION_TYPE_HEADS_UP_DISAPPEAR_CLICK = 14;
        static final int ANIMATION_TYPE_HEADS_UP_OTHER = 15;
        static final int ANIMATION_TYPE_HIDE_SENSITIVE = 9;
        static final int ANIMATION_TYPE_REMOVE = 1;
        static final int ANIMATION_TYPE_REMOVE_SWIPED_OUT = 2;
        static final int ANIMATION_TYPE_TOP_PADDING_CHANGED = 3;
        static final int ANIMATION_TYPE_VIEW_RESIZE = 10;
        static final int DARK_ANIMATION_ORIGIN_INDEX_ABOVE = -1;
        static final int DARK_ANIMATION_ORIGIN_INDEX_BELOW = -2;
        static AnimationFilter[] FILTERS = {new AnimationFilter().animateHeight().animateTopInset().animateY().animateZ().hasDelays(), new AnimationFilter().animateHeight().animateTopInset().animateY().animateZ().hasDelays(), new AnimationFilter().animateHeight().animateTopInset().animateY().animateZ().hasDelays(), new AnimationFilter().animateHeight().animateTopInset().animateY().animateDimmed().animateZ(), new AnimationFilter().animateZ(), new AnimationFilter().animateDimmed(), new AnimationFilter().animateAlpha().animateHeight().animateTopInset().animateY().animateZ(), null, new AnimationFilter().animateHeight().animateTopInset().animateY().animateDimmed().animateZ().hasDelays(), new AnimationFilter().animateHideSensitive(), new AnimationFilter().animateHeight().animateTopInset().animateY().animateZ(), new AnimationFilter().animateAlpha().animateHeight().animateTopInset().animateY().animateZ(), new AnimationFilter().animateHeight().animateTopInset().animateY().animateZ(), new AnimationFilter().animateHeight().animateTopInset().animateY().animateZ().hasDelays(), new AnimationFilter().animateHeight().animateTopInset().animateY().animateZ().hasDelays(), new AnimationFilter().animateHeight().animateTopInset().animateY().animateZ(), new AnimationFilter().animateAlpha().animateDark().animateDimmed().animateHideSensitive().animateHeight().animateTopInset().animateY().animateZ(), new AnimationFilter().animateHeight().animateTopInset().animateY().animateZ().hasDelays()};
        static int[] LENGTHS = {StackStateAnimator.ANIMATION_DURATION_APPEAR_DISAPPEAR, StackStateAnimator.ANIMATION_DURATION_APPEAR_DISAPPEAR, 360, 360, 220, 220, 360, 500, StackStateAnimator.ANIMATION_DURATION_GO_TO_FULL_SHADE, 360, 360, 360, 550, 300, 300, 360, 360, 360};
        final int animationType;
        int darkAnimationOriginIndex;
        final long eventStartTime;
        final AnimationFilter filter;
        boolean headsUpFromBottom;
        final long length;
        final ExpandableView mChangingView;
        View viewAfterChangingView;

        AnimationEvent(ExpandableView expandableView, int i) {
            this(expandableView, i, LENGTHS[i]);
        }

        AnimationEvent(ExpandableView expandableView, int i, AnimationFilter animationFilter) {
            this(expandableView, i, LENGTHS[i], animationFilter);
        }

        AnimationEvent(ExpandableView expandableView, int i, long j) {
            this(expandableView, i, j, FILTERS[i]);
        }

        AnimationEvent(ExpandableView expandableView, int i, long j, AnimationFilter animationFilter) {
            this.eventStartTime = AnimationUtils.currentAnimationTimeMillis();
            this.mChangingView = expandableView;
            this.animationType = i;
            this.length = j;
            this.filter = animationFilter;
        }

        static long combineLength(ArrayList<AnimationEvent> arrayList) {
            int size = arrayList.size();
            long jMax = 0;
            for (int i = 0; i < size; i++) {
                AnimationEvent animationEvent = arrayList.get(i);
                jMax = Math.max(jMax, animationEvent.length);
                if (animationEvent.animationType == 8) {
                    return animationEvent.length;
                }
            }
            return jMax;
        }
    }

    public DragDownHelper.DragDownCallback getDragDownCallback() {
        return this.mDragDownCallback;
    }

    public HeadsUpTouchHelper.Callback getHeadsUpCallback() {
        return this.mHeadsUpCallback;
    }

    public ExpandHelper.Callback getExpandHelperCallback() {
        return this.mExpandHelperCallback;
    }

    public void showStowedNotification(View view) {
        ((NotificationCenterHelper) NotificationCenterManager.getInstance().getHelper(NotificationCenterHelper.class)).setShowingStow(true);
        this.mEntryManager.updateNotifications();
        if (this.mShelf.getVisibility() == 4) {
            this.mShelf.setVisibility(0);
        }
    }

    public void hideStowedNotification() {
        ((NotificationCenterHelper) NotificationCenterManager.getInstance().getHelper(NotificationCenterHelper.class)).setShowingStow(false);
        this.mEntryManager.updateNotifications();
    }

    public void setChildrenForceLayout(int i) {
        if (this.mStatusBarState != i) {
            for (int i2 = 0; i2 < getChildCount(); i2++) {
                View childAt = getChildAt(i2);
                if (childAt instanceof ExpandableNotificationRow) {
                    ExpandableNotificationRow expandableNotificationRow = (ExpandableNotificationRow) childAt;
                    if (this.mRoundnessManager.isFirstInFirstContainChildSection(expandableNotificationRow)) {
                        if (i == 1) {
                            expandableNotificationRow.setTopRoundness(3.333f, false);
                        } else {
                            expandableNotificationRow.setTopRoundness(0.0f, false);
                        }
                    }
                    if (this.mRoundnessManager.isLastInLastContainChildSection(expandableNotificationRow)) {
                        if (i == 1) {
                            expandableNotificationRow.setBottomRoundness(3.333f, false);
                        } else {
                            expandableNotificationRow.setBottomRoundness(0.0f, false);
                        }
                    }
                }
            }
        }
    }

    /* JADX WARN: Code duplicated, block: B:19:0x00f0  */
    /* JADX WARN: Code duplicated, block: B:25:0x010a  */
    /* JADX WARN: Code duplicated, block: B:30:0x0116  */
    /* JADX WARN: Code duplicated, block: B:41:0x0154  */
    private void drawBackgroundRectsCustom(Canvas canvas, int i, int i2, int i3, int i4) {
        int iMax;
        int iMin;
        int i5;
        int qsExpansionHeight;
        NotificationPanelView notificationPanelView;
        NotificationSection firstVisibleSection = getFirstVisibleSection();
        NotificationSection lastVisibleSection = getLastVisibleSection();
        if (firstVisibleSection == null || lastVisibleSection == null) {
            if (firstVisibleSection != null) {
                iMin = firstVisibleSection.getCurrentBounds().top + i4;
                i = Math.min(Math.max(i, firstVisibleSection.getCurrentBounds().left), i2);
                i2 = Math.max(Math.min(i2, firstVisibleSection.getCurrentBounds().right), i);
                i5 = firstVisibleSection.getCurrentBounds().bottom;
            } else {
                if (lastVisibleSection != null) {
                    iMin = lastVisibleSection.getCurrentBounds().top + i4;
                    i = Math.min(Math.max(i, lastVisibleSection.getCurrentBounds().left), i2);
                    i2 = Math.max(Math.min(i2, lastVisibleSection.getCurrentBounds().right), i);
                    i5 = lastVisibleSection.getCurrentBounds().bottom;
                } else {
                    if (onKeyguard()) {
                        return;
                    }
                    int i6 = i4 + i3;
                    iMax = i3;
                    iMin = i6;
                }
                if (onKeyguard()) {
                    notificationPanelView = this.mNotificationPanel;
                    if (notificationPanelView != null && notificationPanelView.getQsFullyExpanded()) {
                        iMin -= this.mPaddingBetweenElements;
                    }
                    canvas.drawRoundRect(i, iMin, i2, iMax, 0.0f, 0.0f, this.mBackgroundPaint);
                    return;
                }
                if (this.mStatusBarState == 2 || !isCurrentlyAnimating()) {
                    iMin = Math.min(this.mTopPadding, iMin);
                }
                int i7 = iMin - (this.mPaddingBetweenElements * 2);
                if (isCurrentlyAnimating() && getLastVisibleView() != null) {
                    iMax = Math.max(iMax, ((int) getLastVisibleView().getY()) + getLastVisibleView().getActualHeight());
                }
                if (this.mStatusBarState != 0 && isNotShowingAnyChild()) {
                    qsExpansionHeight = (int) this.mNotificationPanel.getQsExpansionHeight();
                } else {
                    qsExpansionHeight = iMax + this.mPaddingBetweenElements;
                }
                canvas.drawRoundRect(i, i7, i2, qsExpansionHeight, 0.0f, 0.0f, this.mBackgroundPaint);
            }
        } else if (firstVisibleSection == lastVisibleSection) {
            iMin = firstVisibleSection.getCurrentBounds().top + i4;
            i = Math.min(Math.max(i, firstVisibleSection.getCurrentBounds().left), i2);
            i2 = Math.max(Math.min(i2, firstVisibleSection.getCurrentBounds().right), i);
            i5 = firstVisibleSection.getCurrentBounds().bottom;
        } else {
            iMin = firstVisibleSection.getCurrentBounds().top + i4;
            i = Math.max(Math.min(Math.max(i, firstVisibleSection.getCurrentBounds().left), i2), Math.min(Math.max(i, lastVisibleSection.getCurrentBounds().left), i2));
            i2 = Math.min(Math.max(Math.min(i2, firstVisibleSection.getCurrentBounds().right), i), Math.max(Math.min(i2, lastVisibleSection.getCurrentBounds().right), i));
            i5 = lastVisibleSection.getCurrentBounds().bottom;
        }
        iMax = i4 + i5;
        if (onKeyguard()) {
            notificationPanelView = this.mNotificationPanel;
            if (notificationPanelView != null) {
                iMin -= this.mPaddingBetweenElements;
            }
            canvas.drawRoundRect(i, iMin, i2, iMax, 0.0f, 0.0f, this.mBackgroundPaint);
            return;
        }
        if (this.mStatusBarState == 2) {
            iMin = Math.min(this.mTopPadding, iMin);
        } else {
            iMin = Math.min(this.mTopPadding, iMin);
        }
        int i8 = iMin - (this.mPaddingBetweenElements * 2);
        if (isCurrentlyAnimating()) {
            iMax = Math.max(iMax, ((int) getLastVisibleView().getY()) + getLastVisibleView().getActualHeight());
        }
        if (this.mStatusBarState != 0) {
            qsExpansionHeight = iMax + this.mPaddingBetweenElements;
        } else {
            qsExpansionHeight = iMax + this.mPaddingBetweenElements;
        }
        canvas.drawRoundRect(i, i8, i2, qsExpansionHeight, 0.0f, 0.0f, this.mBackgroundPaint);
    }

    private boolean isNotShowingAnyChild() {
        int childCount = getChildCount();
        for (int i = 0; i < childCount; i++) {
            if (getChildAt(i).getVisibility() == 0) {
                return false;
            }
        }
        return true;
    }

    public int getBgHorizontalPadding() {
        return (int) (this.mBackgroundPadding * (1.0f - NotificationUtil.getFraction()));
    }

    public float getBgRoundness() {
        return this.mCorner * (1.0f - NotificationUtil.getFraction());
    }

    public float getExpandedHeight() {
        return this.mExpandedHeight;
    }

    public int getPinnedHeadsUpHeight() {
        ActivatableNotificationView firstVisibleChild = getFirstVisibleSection().getFirstVisibleChild();
        if (firstVisibleChild == null) {
            return 0;
        }
        return firstVisibleChild.getPinnedHeadsUpHeight();
    }

    public boolean isQsExpanded() {
        return this.mQsExpanded;
    }

    public int getContentHeight() {
        return this.mContentHeight;
    }

    public void updateLastVisibleView() {
        for (int childCount = getChildCount() - 1; childCount >= 0; childCount--) {
            View childAt = getChildAt(childCount);
            if (childAt.getVisibility() == 0 && (childAt instanceof ActivatableNotificationView)) {
                this.mLastVisibleView = (ActivatableNotificationView) childAt;
                return;
            }
        }
    }

    public HeadsUpAppearanceController getHeadsUpAppearanceController() {
        return this.mHeadsUpAppearanceController;
    }

    public ActivatableNotificationView getLastVisibleView() {
        return this.mLastVisibleView;
    }

    public void postParentInvalidate() {
        ((NotificationsQuickSettingsContainer) this.mParent).postInvalidate();
    }

    public HeadsUpManagerPhone getHeadsUpManager() {
        return this.mHeadsUpManager;
    }
}
