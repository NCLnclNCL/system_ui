package com.coloros.systemui.keyguard.slider;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Trace;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.android.internal.widget.PagerAdapter;
import com.android.internal.widget.ViewPager;
import com.android.keyguard.KeyguardStatusView;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.keyguard.KeyguardUpdateMonitorCallback;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.keyguard.ScreenLifecycle;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.statusbar.BackDropView;
import com.android.systemui.statusbar.SysuiStatusBarStateController;
import com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout;
import com.android.systemui.statusbar.phone.KeyguardAffordanceHelper;
import com.android.systemui.statusbar.phone.KeyguardBottomAreaView;
import com.android.systemui.statusbar.phone.NotificationPanelView;
import com.android.systemui.statusbar.phone.ScrimController;
import com.android.systemui.statusbar.phone.StatusBarWindowView;
import com.android.systemui.statusbar.policy.ConfigurationController;
import com.android.systemui.util.SysuiLifecycle;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.observer.FocusModeSettingsObserver;
import com.coloros.systemui.keyguard.minusscreen.KeyguardMinusOneScreen;
import com.coloros.systemui.keyguard.pluginer.KeyguardEngineContainer;
import com.coloros.systemui.keyguard.security.verify.KeyguardVerifyManager;
import com.coloros.systemui.keyguard.statistic.KeyguardStatistic;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialFunctionContainer;
import com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialMediator;
import com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialPreloadView;
import com.coloros.systemui.keyguard.wallpaper.pictorial.tips.OnTipsListener;
import com.coloros.systemui.keyguard.watcher.PictorialStateWatcher;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardSliderLayout extends ViewPager implements PictorialStateWatcher.Observer, ConfigurationController.ConfigurationListener {
    private static final int DOUBLE_DIRECTION = 3;
    private static final int KEYGUARD_INVISIBLE_DELAY = 80;
    private static final int LEFT_TO_RIGHT = 2;
    private static final int PAGE_LIMIT = 3;
    private static final int RIGHT_TO_LEFT = 1;
    private static final int SINGLE_DIRECTION = 2;
    private static final int SLOP_MULTIPLE_FOR_FP = 3;
    private static final String TAG = "KeyguardSliderLayout";
    private static final int UN_LOCK_UPDATE_PAGE_DELAY = 500;
    public static final int UPDATE_REASON_DEVICE_PROVISIONED = 2;
    public static final int UPDATE_REASON_DIRECTION_CHANGE = 3;
    public static final int UPDATE_REASON_IGNORE = -1;
    public static final int UPDATE_REASON_MAIN_SWITCH_CHANGE = 0;
    public static final int UPDATE_REASON_RESOLUTION_CHANGED = 5;
    public static final int UPDATE_REASON_USER_SWITCH = 4;
    public static final int UPDATE_REASON_USER_UNLOCK = 1;
    private BackDropView mBackDropView;
    private int mCurrentPage;
    private boolean mFirstLayout;
    private Runnable mHideSliderLayoutRunnable;
    private float mInitialTouchX;
    private float mInitialTouchY;
    private boolean mIsPointUp;
    private KeyguardEngineContainer mKeyguardEngineContainer;
    private IKeyguardSliderPager mKeyguardMinusOneScreen;
    private KeyguardSliderAdapter mKeyguardSliderAdapter;
    private View mKeyguardStatusBar;
    private boolean mLocaleRTL;
    private ViewGroup mLockIconContainer;
    private boolean mMainPagerSelected;
    private IKeyguardSliderPager mMainSliderPager;
    private NotificationPanelView mNotificationPanelView;
    private NotificationStackScrollLayout.OnEmptySpaceClickListener mOnEmptySpaceClickListener;
    private ViewPager.OnPageChangeListener mOnPageChangeListener;
    private OnTipsListener mOnTipsListener;
    private PictorialMediator mPictorialMediator;
    private IKeyguardSliderPager mPictorialPreloadView;
    private boolean mQsExpand;
    private View mQsFrame;
    private Runnable mReloadKeyguardSlideLayoutRunnable;
    private int mResetScrollX;
    private int mScreenHeight;
    private ScreenLifecycle.Observer mScreenObserver;
    private int mScreenWidth;
    private ScrimController mScrimController;
    private int mSelectPage;
    private List<IKeyguardSliderPager> mSlidePagers;
    private boolean mSliding;
    private NotificationStackScrollLayout mStackScrollLayout;
    private final StatusBarStateController.StateListener mStateListener;
    private int mStatusBarHeight;
    private int mStatusBarState;
    private boolean mTouchIsClick;
    private int mTouchSlop;
    private KeyguardSliderPageTransformer mTransformer;
    private KeyguardUpdateMonitor mUpdateMonitor;
    private final KeyguardUpdateMonitorCallback mUpdateMonitorCallback;

    private boolean isKeyguardMinusOneScreenEnable() {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isRtl() {
        return false;
    }

    public KeyguardSliderLayout(@NonNull Context context) {
        this(context, null);
    }

    public KeyguardSliderLayout(@NonNull Context context, @Nullable AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mSlidePagers = new ArrayList();
        this.mOnPageChangeListener = new AnonymousClass1();
        this.mOnTipsListener = new OnTipsListener() { // from class: com.coloros.systemui.keyguard.slider.KeyguardSliderLayout.2
            @Override // com.coloros.systemui.keyguard.wallpaper.pictorial.tips.OnTipsListener
            public void onSlideStart() {
            }

            @Override // com.coloros.systemui.keyguard.wallpaper.pictorial.tips.OnTipsListener
            public void onSlideUpdate(int i, float f) {
                if (KeyguardSliderLayout.this.mSelectPage == KeyguardSliderLayout.this.mCurrentPage) {
                    KeyguardSliderLayout keyguardSliderLayout = KeyguardSliderLayout.this;
                    keyguardSliderLayout.scrollTo(keyguardSliderLayout.mResetScrollX - i, KeyguardSliderLayout.this.getScrollY());
                    KeyguardSliderLayout keyguardSliderLayout2 = KeyguardSliderLayout.this;
                    keyguardSliderLayout2.transformViews(keyguardSliderLayout2.mBackDropView, 0.0f, i);
                    KeyguardSliderLayout keyguardSliderLayout3 = KeyguardSliderLayout.this;
                    keyguardSliderLayout3.transformViews(keyguardSliderLayout3.mLockIconContainer, 0.0f, i);
                    KeyguardSliderLayout keyguardSliderLayout4 = KeyguardSliderLayout.this;
                    keyguardSliderLayout4.transformViews(keyguardSliderLayout4.mKeyguardEngineContainer, 0.0f, i);
                    KeyguardSliderLayout.this.transformNotificationPanel(0.0f, i);
                }
            }

            @Override // com.coloros.systemui.keyguard.wallpaper.pictorial.tips.OnTipsListener
            public void onSlideEnd(boolean z) {
                KeyguardSliderLayout keyguardSliderLayout = KeyguardSliderLayout.this;
                keyguardSliderLayout.scrollTo(keyguardSliderLayout.mResetScrollX, KeyguardSliderLayout.this.getScrollY());
                KeyguardSliderLayout keyguardSliderLayout2 = KeyguardSliderLayout.this;
                keyguardSliderLayout2.transformViews(keyguardSliderLayout2.mBackDropView, 0.0f, 0);
                KeyguardSliderLayout keyguardSliderLayout3 = KeyguardSliderLayout.this;
                keyguardSliderLayout3.transformViews(keyguardSliderLayout3.mLockIconContainer, 0.0f, 0);
                KeyguardSliderLayout keyguardSliderLayout4 = KeyguardSliderLayout.this;
                keyguardSliderLayout4.transformViews(keyguardSliderLayout4.mKeyguardEngineContainer, 0.0f, 0);
                KeyguardSliderLayout.this.transformNotificationPanel(0.0f, 0);
            }

            @Override // com.coloros.systemui.keyguard.wallpaper.pictorial.tips.OnTipsListener
            public void onClickEntry() {
                if (KeyguardSliderLayout.this.mCurrentPage == KeyguardSliderLayout.this.mSelectPage) {
                    if (KeyguardSliderLayout.this.mPictorialPreloadView != null && KeyguardSliderLayout.this.mPictorialPreloadView.readyToShow()) {
                        int i = KeyguardSliderLayout.this.isRtl() ? KeyguardSliderLayout.this.mCurrentPage - 1 : KeyguardSliderLayout.this.mCurrentPage + 1;
                        if (KeyguardSliderLayout.this.mScrimController != null) {
                            KeyguardSliderLayout.this.mScrimController.onSlidingStarted();
                        }
                        KeyguardSliderLayout.this.mUpdateMonitor.stopListeningForFaceUnlock(true);
                        KeyguardSliderLayout.this.setCurrentItem(i);
                        KeyguardSliderLayout.this.mPictorialMediator.actionForClickEntryIcon();
                        KeyguardStatistic.sendEventData(KeyguardSliderLayout.this.getContext(), KeyguardStatistic.EVENT_COUNTS_CLICK_ENTER_SLIDE_PAGE, null);
                        return;
                    }
                    KgdLogUtil.normal(KeyguardSliderLayout.TAG, "onClickEntry no readyToShow, return");
                }
            }

            @Override // com.coloros.systemui.keyguard.wallpaper.pictorial.tips.OnTipsListener
            public boolean otherProcessForbidTips() {
                return KeyguardSliderLayout.this.isLaunchingAffordance();
            }
        };
        this.mScreenObserver = new ScreenLifecycle.Observer() { // from class: com.coloros.systemui.keyguard.slider.KeyguardSliderLayout.3
            @Override // com.android.systemui.keyguard.ScreenLifecycle.Observer
            public void onScreenTurningOff() {
                KeyguardSliderLayout.this.resetPosition();
                KeyguardSliderLayout.this.mMainPagerSelected = true;
            }
        };
        this.mHideSliderLayoutRunnable = new Runnable() { // from class: com.coloros.systemui.keyguard.slider.-$$Lambda$KeyguardSliderLayout$mZlQOoi1_faH5xDCcA0vOb4A3uw
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$new$3$KeyguardSliderLayout();
            }
        };
        this.mUpdateMonitorCallback = new AnonymousClass4();
        this.mReloadKeyguardSlideLayoutRunnable = new Runnable() { // from class: com.coloros.systemui.keyguard.slider.-$$Lambda$KeyguardSliderLayout$YulmuTy3lLMk0Z1PKlEKm6NTCh4
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$new$4$KeyguardSliderLayout();
            }
        };
        this.mStateListener = new StatusBarStateController.StateListener() { // from class: com.coloros.systemui.keyguard.slider.KeyguardSliderLayout.5
            @Override // com.android.systemui.plugins.statusbar.StatusBarStateController.StateListener
            public void onStateChanged(int i) {
                KeyguardSliderLayout.this.mStatusBarState = i;
            }
        };
        init(context);
    }

    /* JADX WARN: Multi-variable type inference failed */
    private void init(Context context) {
        this.mTouchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        int[] screenSize = KeyguardUtils.getKeyguardUtils(context).getScreenSize();
        this.mScreenWidth = screenSize[0];
        this.mScreenHeight = screenSize[1];
        this.mStatusBarHeight = getResources().getDimensionPixelOffset(R.dimen.status_bar_height);
        this.mUpdateMonitor = KeyguardUpdateMonitor.getInstance(context);
        this.mUpdateMonitor.lambda$registerCallback$4$KeyguardUpdateMonitor(this.mUpdateMonitorCallback);
        ((ScreenLifecycle) Dependency.get(ScreenLifecycle.class)).addObserver(this.mScreenObserver);
        this.mKeyguardSliderAdapter = new KeyguardSliderAdapter(this);
        this.mTransformer = new KeyguardSliderPageTransformer();
        this.mPictorialMediator = PictorialMediator.getInstance(context);
        PictorialStateWatcher.getInstance().observe(SysuiLifecycle.viewAttachLifecycle(this), this);
        setOnPageChangeListener(this.mOnPageChangeListener);
        setAdapter(this.mKeyguardSliderAdapter);
    }

    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ((SysuiStatusBarStateController) Dependency.get(StatusBarStateController.class)).addCallback(this.mStateListener, 2);
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).addCallback(this);
        updateSliderPagers(-1);
        this.mFirstLayout = true;
    }

    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        ((StatusBarStateController) Dependency.get(StatusBarStateController.class)).removeCallback(this.mStateListener);
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).removeCallback(this);
    }

    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
    }

    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        super.onLayout(z, i, i2, i3, i4);
        if (this.mFirstLayout) {
            this.mResetScrollX = getScrollX();
            KgdLogUtil.normal(TAG, "onLayout mFirstLayout : mResetScrollX = " + this.mResetScrollX);
            this.mFirstLayout = false;
        }
    }

    private boolean isKeyguardPictorialEnable() {
        return this.mPictorialMediator.isMainSwitchOn() && this.mUpdateMonitor.isUserUnlock() && this.mUpdateMonitor.isDeviceProvisioned();
    }

    private boolean isKeyguardMainPageEnable() {
        return isKeyguardMinusOneScreenEnable() || isKeyguardPictorialEnable() || !KeyguardUtils.isDefaultKeyguardInSettings(this.mContext);
    }

    public void updateSliderPagers(int i) {
        Trace.traceBegin(8L, "KeyguardSliderLayout#updateSliderPagers");
        KgdLogUtil.normal(TAG, "updateSliderPagers reason = " + i);
        this.mSlidePagers.clear();
        addMinusOneScreen();
        addPictorialPreload();
        addMainPager();
        KgdLogUtil.normal(TAG, "updateSliderPagers : mSlidePagers = " + this.mSlidePagers.size());
        updatePages();
        Trace.traceEnd(8L);
    }

    private void addMinusOneScreen() {
        if (isKeyguardMinusOneScreenEnable()) {
            if (this.mKeyguardMinusOneScreen == null) {
                this.mKeyguardMinusOneScreen = new KeyguardMinusOneScreen(getContext());
            }
            this.mSlidePagers.add(this.mKeyguardMinusOneScreen);
        } else {
            IKeyguardSliderPager iKeyguardSliderPager = this.mKeyguardMinusOneScreen;
            if (iKeyguardSliderPager != null) {
                iKeyguardSliderPager.detached();
                this.mKeyguardMinusOneScreen = null;
            }
        }
    }

    private void addPictorialPreload() {
        if (isKeyguardPictorialEnable()) {
            if (this.mPictorialPreloadView == null) {
                this.mPictorialPreloadView = new PictorialPreloadView(getContext());
            }
            this.mSlidePagers.add(this.mPictorialPreloadView);
        } else {
            IKeyguardSliderPager iKeyguardSliderPager = this.mPictorialPreloadView;
            if (iKeyguardSliderPager != null) {
                iKeyguardSliderPager.detached();
                this.mPictorialPreloadView = null;
            }
        }
    }

    private void addMainPager() {
        if (isKeyguardMainPageEnable()) {
            if (this.mMainSliderPager == null) {
                this.mMainSliderPager = new PictorialFunctionContainer(getContext());
            }
            ((PictorialFunctionContainer) this.mMainSliderPager).setOnTipsListener(this.mOnTipsListener);
            this.mSlidePagers.add(this.mMainSliderPager);
            return;
        }
        IKeyguardSliderPager iKeyguardSliderPager = this.mMainSliderPager;
        if (iKeyguardSliderPager != null) {
            iKeyguardSliderPager.detached();
            this.mMainSliderPager = null;
        }
    }

    private void updatePages() {
        List<IKeyguardSliderPager> list = this.mSlidePagers;
        if (list == null || list.isEmpty()) {
            removeAllViews();
            setVisibility(8);
            this.mKeyguardSliderAdapter.clearPagers();
            return;
        }
        sortPages();
        setVisibility(this.mUpdateMonitor.isKeyguardVisible() ? 0 : 4);
        this.mCurrentPage = calCurrentPageIndex(this.mSlidePagers);
        this.mKeyguardSliderAdapter.setPageData(this.mSlidePagers);
        setPageTransformer(true, this.mTransformer);
        setOffscreenPageLimit(3);
        setCurrentItem(this.mCurrentPage, false);
        pageScrolled(this.mMainSliderPager, 0.0f, 0);
        this.mResetScrollX = getScrollX();
    }

    private int calCurrentPageIndex(List<IKeyguardSliderPager> list) {
        int size;
        if (list == null || list.isEmpty() || (size = list.size()) == 1) {
            return 0;
        }
        if (size == 3) {
            return 1;
        }
        if (size != 2) {
            return 0;
        }
        while (true) {
            int i = 0;
            for (IKeyguardSliderPager iKeyguardSliderPager : list) {
                if (iKeyguardSliderPager.direction() != 1) {
                    if ((iKeyguardSliderPager.direction() == 0 && !isRtl()) || (iKeyguardSliderPager.direction() == 2 && isRtl())) {
                        i = 1;
                    }
                }
            }
            return i;
        }
    }

    public void setCurrentItem(int i) {
        super.setCurrentItem(i);
        if (this.mCurrentPage != i) {
            return;
        }
        Iterator<IKeyguardSliderPager> it = this.mSlidePagers.iterator();
        int i2 = 0;
        while (true) {
            boolean z = true;
            if (it.hasNext()) {
                IKeyguardSliderPager next = it.next();
                if (i2 != this.mCurrentPage) {
                    z = false;
                }
                next.onPageSelected(z);
                i2++;
            } else {
                this.mMainPagerSelected = true;
                return;
            }
        }
    }

    private void sortPages() {
        if (this.mSlidePagers.isEmpty() || this.mSlidePagers.size() == 1) {
            return;
        }
        Collections.sort(this.mSlidePagers, new Comparator() { // from class: com.coloros.systemui.keyguard.slider.-$$Lambda$KeyguardSliderLayout$qx8IymMqH5O8RA3UdQf3cJ8kyus
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                return this.f$0.lambda$sortPages$0$KeyguardSliderLayout((IKeyguardSliderPager) obj, (IKeyguardSliderPager) obj2);
            }
        });
    }

    public /* synthetic */ int lambda$sortPages$0$KeyguardSliderLayout(IKeyguardSliderPager iKeyguardSliderPager, IKeyguardSliderPager iKeyguardSliderPager2) {
        int iDirection = iKeyguardSliderPager.direction() - iKeyguardSliderPager2.direction();
        if (isRtl()) {
            if (iDirection > 0) {
                return -1;
            }
            return iDirection < 0 ? 1 : 0;
        }
        if (iDirection > 0) {
            return 1;
        }
        return iDirection < 0 ? -1 : 0;
    }

    public void setStatusBarWindowView(StatusBarWindowView statusBarWindowView) {
        this.mNotificationPanelView = (NotificationPanelView) statusBarWindowView.findViewById(R.id.notification_panel);
        this.mStackScrollLayout = (NotificationStackScrollLayout) statusBarWindowView.findViewById(R.id.notification_stack_scroller);
        this.mBackDropView = (BackDropView) statusBarWindowView.findViewById(R.id.backdrop);
        this.mLockIconContainer = (ViewGroup) statusBarWindowView.findViewById(R.id.lock_icon_container);
        this.mKeyguardEngineContainer = (KeyguardEngineContainer) statusBarWindowView.findViewById(R.id.keyguard_plugin_container);
        this.mQsFrame = this.mNotificationPanelView.findViewById(R.id.qs_frame);
        this.mKeyguardStatusBar = this.mNotificationPanelView.findViewById(R.id.keyguard_header);
    }

    public void setScrimController(ScrimController scrimController) {
        this.mScrimController = scrimController;
    }

    private KeyguardAffordanceHelper getAffordanceHelper() {
        KeyguardBottomAreaView keyguardBottomAreaView;
        NotificationPanelView notificationPanelView = this.mNotificationPanelView;
        if (notificationPanelView == null || (keyguardBottomAreaView = notificationPanelView.getKeyguardBottomAreaView()) == null) {
            return null;
        }
        return keyguardBottomAreaView.getAffordanceHelper();
    }

    private KeyguardBottomAreaView getKeyguardBottomAreaView() {
        NotificationPanelView notificationPanelView = this.mNotificationPanelView;
        if (notificationPanelView == null) {
            return null;
        }
        return notificationPanelView.getKeyguardBottomAreaView();
    }

    public void setOnEmptySpaceClickListener(NotificationStackScrollLayout.OnEmptySpaceClickListener onEmptySpaceClickListener) {
        this.mOnEmptySpaceClickListener = onEmptySpaceClickListener;
    }

    public void setLayoutAlpha(float f) {
        IKeyguardSliderPager iKeyguardSliderPager;
        if (this.mStatusBarState == 1 && this.mUpdateMonitor.isKeyguardVisible() && (iKeyguardSliderPager = this.mMainSliderPager) != null) {
            iKeyguardSliderPager.setProcessY(f);
        }
    }

    public void setQsExpanded(final boolean z) {
        this.mQsExpand = z;
        this.mSlidePagers.forEach(new Consumer() { // from class: com.coloros.systemui.keyguard.slider.-$$Lambda$KeyguardSliderLayout$fHbUdqqZbJaJ7FAYjGjjUo8VF_E
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                ((IKeyguardSliderPager) obj).setQsExpanded(z);
            }
        });
    }

    private boolean inMainPager() {
        return this.mMainPagerSelected;
    }

    private boolean isSliding() {
        return this.mSliding;
    }

    public boolean isEnterPictorialSlidePage() {
        IKeyguardSliderPager iKeyguardSliderPager = this.mPictorialPreloadView;
        if (!(iKeyguardSliderPager != null && ((PictorialPreloadView) iKeyguardSliderPager).isPictorialSlidePagerStarting())) {
            if (this.mStatusBarState != 1 || !this.mUpdateMonitor.isKeyguardVisible()) {
                return false;
            }
            if (!isSliding() && inMainPager()) {
                return false;
            }
        }
        return true;
    }

    protected void onMeasure(int i, int i2) {
        super.onMeasure(i, i2);
        setPaddingRelative(0, 0, 0, 0);
        setChildHeight();
    }

    @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
    public void onConfigChanged(Configuration configuration) {
        IKeyguardSliderPager iKeyguardSliderPager;
        int[] screenSize = KeyguardUtils.getKeyguardUtils(this.mContext).getScreenSize();
        int i = screenSize[0];
        int i2 = screenSize[1];
        if (this.mScreenWidth == i && this.mScreenHeight == i2) {
            return;
        }
        KgdLogUtil.normal(TAG, "Device resolution changed, update views");
        this.mScreenWidth = i;
        this.mScreenHeight = i2;
        setChildHeight();
        IKeyguardSliderPager iKeyguardSliderPager2 = this.mMainSliderPager;
        if (iKeyguardSliderPager2 != null) {
            ((PictorialFunctionContainer) iKeyguardSliderPager2).onScreenSizeChanged(this.mScreenWidth, this.mScreenHeight);
        }
        KeyguardSliderPageTransformer keyguardSliderPageTransformer = this.mTransformer;
        if (keyguardSliderPageTransformer == null || (iKeyguardSliderPager = this.mPictorialPreloadView) == null) {
            return;
        }
        keyguardSliderPageTransformer.transformView((PictorialPreloadView) iKeyguardSliderPager, 1.0f);
    }

    private void setChildHeight() {
        int childCount = getChildCount();
        for (int i = 0; i < childCount; i++) {
            View childAt = getChildAt(i);
            if (childAt != null && childAt.getHeight() > this.mStatusBarHeight) {
                try {
                    Method declaredMethod = Class.forName("android.view.View").getDeclaredMethod("setMeasuredDimensionRaw", Integer.TYPE, Integer.TYPE);
                    declaredMethod.setAccessible(true);
                    declaredMethod.invoke(childAt, Integer.valueOf(this.mScreenWidth), Integer.valueOf(this.mScreenHeight));
                } catch (Exception e) {
                    KgdLogUtil.trace(TAG, "Exception: ", e);
                }
            }
        }
    }

    private boolean forbidLeftSlide() {
        if (isRtl()) {
            IKeyguardSliderPager iKeyguardSliderPager = this.mKeyguardMinusOneScreen;
            boolean z = (iKeyguardSliderPager == null || iKeyguardSliderPager.readyToShow()) ? false : true;
            IKeyguardSliderPager iKeyguardSliderPager2 = this.mPictorialPreloadView;
            return z || (iKeyguardSliderPager2 != null && !iKeyguardSliderPager2.readyToShow());
        }
        IKeyguardSliderPager iKeyguardSliderPager3 = this.mPictorialPreloadView;
        return (iKeyguardSliderPager3 == null || iKeyguardSliderPager3.readyToShow()) ? false : true;
    }

    private boolean forbidRightSlide() {
        if (isRtl()) {
            IKeyguardSliderPager iKeyguardSliderPager = this.mPictorialPreloadView;
            return (iKeyguardSliderPager == null || iKeyguardSliderPager.readyToShow()) ? false : true;
        }
        IKeyguardSliderPager iKeyguardSliderPager2 = this.mKeyguardMinusOneScreen;
        boolean z = (iKeyguardSliderPager2 == null || iKeyguardSliderPager2.readyToShow()) ? false : true;
        IKeyguardSliderPager iKeyguardSliderPager3 = this.mPictorialPreloadView;
        return z || (iKeyguardSliderPager3 != null && !iKeyguardSliderPager3.readyToShow());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isLaunchingAffordance() {
        NotificationPanelView notificationPanelView;
        return (getAffordanceHelper() != null && getAffordanceHelper().isSwipingInProgress()) || ((notificationPanelView = this.mNotificationPanelView) != null && notificationPanelView.isLaunchTransitionRunning()) || (getKeyguardBottomAreaView() != null && getKeyguardBottomAreaView().isLaunchingAffordance());
    }

    public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        boolean z = getChildCount() == 0;
        boolean z2 = this.mStatusBarState != 1;
        boolean zIsColorKeyguardLoad = this.mUpdateMonitor.getKeyguardUpdateMonitorExt().isColorKeyguardLoad();
        boolean zIsFocusMode = FocusModeSettingsObserver.getsInstance().isFocusMode();
        if (z || z2 || zIsColorKeyguardLoad || zIsFocusMode || isLaunchingAffordance()) {
            LogUtil.internal(LogUtil.TAG_KEYGUARD, TAG, "onInterceptTouchEvent return false");
            return false;
        }
        initDownStates(motionEvent);
        if (onHeader()) {
            return false;
        }
        return super.onInterceptTouchEvent(motionEvent);
    }

    private boolean onHeader() {
        View view = this.mQsFrame;
        return view != null && this.mKeyguardStatusBar != null && this.mInitialTouchX >= view.getX() && this.mInitialTouchX <= this.mQsFrame.getX() + ((float) this.mQsFrame.getWidth()) && this.mInitialTouchY >= ((float) this.mKeyguardStatusBar.getTop()) && this.mInitialTouchY <= ((float) this.mKeyguardStatusBar.getBottom());
    }

    /* JADX WARN: Code duplicated, block: B:38:0x007a  */
    public boolean onTouchEvent(MotionEvent motionEvent) {
        boolean zIsColorKeyguardLoad = this.mUpdateMonitor.getKeyguardUpdateMonitorExt().isColorKeyguardLoad();
        char c = 0;
        boolean z = this.mStatusBarState != 1;
        boolean zIsFocusMode = FocusModeSettingsObserver.getsInstance().isFocusMode();
        if (zIsColorKeyguardLoad || z || this.mQsExpand || zIsFocusMode || isLaunchingAffordance()) {
            LogUtil.internal(LogUtil.TAG_KEYGUARD, TAG, "onTouchEvent return false");
            cancelDrag(motionEvent);
            return false;
        }
        int actionMasked = motionEvent.getActionMasked();
        float x = motionEvent.getX();
        float y = motionEvent.getY();
        if (actionMasked == 0 && getAffordanceHelper() != null && getAffordanceHelper().getAffordanAtPosition(x, y) != null) {
            cancelDrag(motionEvent);
            return false;
        }
        initDownStates(motionEvent);
        if (onHeader()) {
            cancelDrag(motionEvent);
            return false;
        }
        handleEmptySpaceClick(motionEvent);
        if (actionMasked == 0) {
            this.mIsPointUp = false;
        } else if (actionMasked == 1) {
            this.mIsPointUp = true;
        } else if (actionMasked == 2) {
            c = motionEvent.getX() - this.mInitialTouchX < 0.0f ? (char) 1 : (char) 2;
        } else if (actionMasked == 3) {
            this.mIsPointUp = true;
        }
        if (this.mIsPointUp) {
            return super.onTouchEvent(motionEvent);
        }
        if (c == 1 && forbidLeftSlide()) {
            return true;
        }
        if (c == 2 && forbidRightSlide()) {
            return true;
        }
        return super.onTouchEvent(motionEvent);
    }

    private void cancelDrag(MotionEvent motionEvent) {
        MotionEvent motionEventObtain = MotionEvent.obtain(motionEvent);
        motionEventObtain.setAction(3);
        super.onTouchEvent(motionEventObtain);
        motionEventObtain.recycle();
    }

    private void initDownStates(MotionEvent motionEvent) {
        if (motionEvent.getAction() == 0) {
            this.mTouchIsClick = true;
            this.mInitialTouchX = motionEvent.getX();
            this.mInitialTouchY = motionEvent.getY();
        }
    }

    private void handleEmptySpaceClick(MotionEvent motionEvent) {
        if (this.mStackScrollLayout == null || this.mOnEmptySpaceClickListener == null) {
            return;
        }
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
        if ((this.mStatusBarState == 1) && this.mTouchIsClick && !this.mQsExpand && this.mStackScrollLayout.isBelowLastNotification(this.mInitialTouchX, this.mInitialTouchY)) {
            this.mOnEmptySpaceClickListener.onEmptySpaceClicked(this.mInitialTouchX, this.mInitialTouchY);
        }
    }

    /* JADX INFO: renamed from: com.coloros.systemui.keyguard.slider.KeyguardSliderLayout$1, reason: invalid class name */
    class AnonymousClass1 implements ViewPager.OnPageChangeListener {
        public void onPageScrolled(int i, float f, int i2) {
        }

        AnonymousClass1() {
        }

        public void onPageSelected(int i) {
            IKeyguardSliderPager iKeyguardSliderPagerFindPagerByPosition = KeyguardSliderLayout.this.findPagerByPosition(i);
            if (iKeyguardSliderPagerFindPagerByPosition != null) {
                iKeyguardSliderPagerFindPagerByPosition.onPageSelected(true);
                for (IKeyguardSliderPager iKeyguardSliderPager : KeyguardSliderLayout.this.mSlidePagers) {
                    if (iKeyguardSliderPager != iKeyguardSliderPagerFindPagerByPosition) {
                        iKeyguardSliderPager.onPageSelected(false);
                    }
                }
                if (iKeyguardSliderPagerFindPagerByPosition.pagerType() == 102) {
                    KeyguardSliderLayout.this.mMainPagerSelected = true;
                } else {
                    KeyguardSliderLayout.this.mMainPagerSelected = false;
                }
            }
            KeyguardSliderLayout.this.mSelectPage = i;
        }

        public void onPageScrollStateChanged(final int i) {
            KeyguardSliderLayout.this.mSlidePagers.forEach(new Consumer() { // from class: com.coloros.systemui.keyguard.slider.-$$Lambda$KeyguardSliderLayout$1$3Pj7yZCDYZN1ZxifQnB3Ipirc4Y
                @Override // java.util.function.Consumer
                public final void accept(Object obj) {
                    ((IKeyguardSliderPager) obj).onPageScrollStateChanged(i);
                }
            });
            if (KeyguardSliderLayout.this.mScrimController != null) {
                KeyguardSliderLayout.this.mSliding = false;
                if (i == 1) {
                    KeyguardSliderLayout.this.mUpdateMonitor.stopListeningForFaceUnlock(true);
                    KeyguardSliderLayout.this.mScrimController.onSlidingStarted();
                } else if (i == 0) {
                    KeyguardSliderLayout.this.mScrimController.onSlidingFinished();
                } else {
                    KeyguardSliderLayout.this.mSliding = true;
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void pageScrolled(IKeyguardSliderPager iKeyguardSliderPager, float f, int i) {
        if (iKeyguardSliderPager != null) {
            iKeyguardSliderPager.onPageScrolled(f, i);
            if (iKeyguardSliderPager.pagerType() == 102) {
                transformViews(this.mBackDropView, 0.0f, i);
                transformViews(this.mLockIconContainer, f, i);
                transformViews(this.mKeyguardEngineContainer, f, i);
                transformNotificationPanel(f, i);
                ScrimController scrimController = this.mScrimController;
                if (scrimController == null || !scrimController.isSlidingStarted()) {
                    return;
                }
                this.mScrimController.setPanelExpansion(Math.abs(f));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void transformViews(View view, float f, int i) {
        if (view == null) {
            return;
        }
        view.setAlpha(1.0f - Math.abs(f));
        view.setTranslationX(i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void transformNotificationPanel(float f, int i) {
        if (Math.abs(i) > this.mTouchSlop * 3) {
            this.mUpdateMonitor.sendMagazineShowing(true);
        } else {
            this.mUpdateMonitor.sendMagazineShowing(false);
        }
        int childCount = this.mNotificationPanelView.getChildCount();
        for (int i2 = 0; i2 < childCount; i2++) {
            View childAt = this.mNotificationPanelView.getChildAt(i2);
            if (childAt != this) {
                if (childAt instanceof KeyguardStatusView) {
                    transKeyguardStatusView((KeyguardStatusView) childAt, f, i);
                } else {
                    transformViews(childAt, f, i);
                }
            }
        }
    }

    private void transKeyguardStatusView(KeyguardStatusView keyguardStatusView, float f, int i) {
        int childCount = keyguardStatusView.getChildCount();
        for (int i2 = 0; i2 < childCount; i2++) {
            transformViews(keyguardStatusView.getChildAt(i2), f, i);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public IKeyguardSliderPager findPagerByPosition(int i) {
        List<IKeyguardSliderPager> list = this.mSlidePagers;
        if (list == null || list.isEmpty()) {
            return null;
        }
        return this.mSlidePagers.get(i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resetPosition() {
        setCurrentItem(this.mCurrentPage, false);
        pageScrolled(this.mMainSliderPager, 0.0f, 0);
        scrollTo(this.mResetScrollX, getScrollY());
        ScrimController scrimController = this.mScrimController;
        if (scrimController != null) {
            scrimController.onSlidingFinished();
            this.mScrimController.onBackFromPictorialFinished();
        }
        this.mSliding = false;
    }

    public /* synthetic */ void lambda$new$3$KeyguardSliderLayout() {
        this.mSlidePagers.forEach(new Consumer() { // from class: com.coloros.systemui.keyguard.slider.-$$Lambda$KeyguardSliderLayout$ytez8uHoiQkGx7PsT_vuiBJg80c
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                ((IKeyguardSliderPager) obj).hide();
            }
        });
        setVisibility(8);
    }

    /* JADX INFO: renamed from: com.coloros.systemui.keyguard.slider.KeyguardSliderLayout$4, reason: invalid class name */
    class AnonymousClass4 extends KeyguardUpdateMonitorCallback {
        AnonymousClass4() {
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onKeyguardVisibilityChanged(boolean z) {
            if (!z) {
                KeyguardSliderLayout.this.resetPosition();
                KeyguardSliderLayout.this.checkKeyguardSlideLayout();
                return;
            }
            KeyguardSliderLayout keyguardSliderLayout = KeyguardSliderLayout.this;
            keyguardSliderLayout.removeCallbacks(keyguardSliderLayout.mHideSliderLayoutRunnable);
            KeyguardSliderLayout.this.setVisibility(0);
            KeyguardSliderLayout.this.mMainPagerSelected = true;
            KeyguardSliderLayout.this.mSlidePagers.forEach(new Consumer() { // from class: com.coloros.systemui.keyguard.slider.-$$Lambda$KeyguardSliderLayout$4$ouZ6SMkmINuotB_ta-I9xwxBEuk
                @Override // java.util.function.Consumer
                public final void accept(Object obj) {
                    ((IKeyguardSliderPager) obj).show();
                }
            });
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onUserUnlocked() {
            super.onUserUnlocked();
            KeyguardSliderLayout keyguardSliderLayout = KeyguardSliderLayout.this;
            keyguardSliderLayout.removeCallbacks(keyguardSliderLayout.mReloadKeyguardSlideLayoutRunnable);
            if (KeyguardVerifyManager.getInstance(KeyguardSliderLayout.this.mContext).isNeedDelayUnlock()) {
                KeyguardSliderLayout keyguardSliderLayout2 = KeyguardSliderLayout.this;
                keyguardSliderLayout2.postDelayed(keyguardSliderLayout2.mReloadKeyguardSlideLayoutRunnable, 2000L);
            } else {
                KeyguardSliderLayout keyguardSliderLayout3 = KeyguardSliderLayout.this;
                keyguardSliderLayout3.postDelayed(keyguardSliderLayout3.mReloadKeyguardSlideLayoutRunnable, 500L);
            }
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onDeviceProvisioned() {
            super.onDeviceProvisioned();
            KeyguardSliderLayout.this.updateSliderPagers(2);
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onUserSwitchComplete(int i) {
            super.onUserSwitchComplete(i);
            KeyguardSliderLayout.this.updateSliderPagers(4);
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onResolutionChanged() {
            super.onResolutionChanged();
            KeyguardSliderLayout.this.updateSliderPagers(5);
        }
    }

    public /* synthetic */ void lambda$new$4$KeyguardSliderLayout() {
        updateSliderPagers(1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkKeyguardSlideLayout() {
        if (this.mUpdateMonitor == null || this.mPictorialMediator == null) {
            return;
        }
        if (this.mSlidePagers.isEmpty()) {
            if (this.mUpdateMonitor.isDeviceProvisioned() && this.mUpdateMonitor.isUserUnlock() && this.mPictorialMediator.isMainSwitchOn()) {
                KgdLogUtil.normal(TAG, "check pictorial connect!");
                removeCallbacks(this.mReloadKeyguardSlideLayoutRunnable);
                postDelayed(this.mReloadKeyguardSlideLayoutRunnable, 500L);
                return;
            }
            return;
        }
        postDelayed(this.mHideSliderLayoutRunnable, 80L);
    }

    @Override // com.coloros.systemui.keyguard.watcher.PictorialStateWatcher.Observer
    public void onPictorialMainSwitchChange(boolean z) {
        updateSliderPagers(0);
    }

    @Override // com.coloros.systemui.keyguard.watcher.PictorialStateWatcher.Observer
    public void onBackToKeyguard() {
        ScrimController scrimController = this.mScrimController;
        if (scrimController != null) {
            scrimController.onBackFromPictorialStarted();
        }
    }

    public class KeyguardSliderAdapter extends PagerAdapter {
        private KeyguardSliderLayout mLayout;
        private List<IKeyguardSliderPager> mPagers = new ArrayList();

        public int getItemPosition(Object obj) {
            return -2;
        }

        public boolean isViewFromObject(@NonNull View view, @NonNull Object obj) {
            return view == obj;
        }

        public KeyguardSliderAdapter(KeyguardSliderLayout keyguardSliderLayout) {
            this.mLayout = keyguardSliderLayout;
        }

        public void setPageData(List<IKeyguardSliderPager> list) {
            if (list == null || list.isEmpty()) {
                this.mPagers.clear();
                notifyDataSetChanged();
            } else {
                this.mPagers = new ArrayList(list);
                notifyDataSetChanged();
            }
        }

        public void clearPagers() {
            List<IKeyguardSliderPager> list = this.mPagers;
            if (list != null) {
                list.clear();
                notifyDataSetChanged();
            }
        }

        public int getCount() {
            return this.mPagers.size();
        }

        @NonNull
        public Object instantiateItem(@NonNull ViewGroup viewGroup, int i) {
            IKeyguardSliderPager iKeyguardSliderPager;
            View view;
            if (this.mPagers.isEmpty() || (iKeyguardSliderPager = this.mPagers.get(i)) == null || (view = iKeyguardSliderPager.getView()) == null) {
                return null;
            }
            iKeyguardSliderPager.attached();
            viewGroup.addView(view, viewGroup.getChildCount());
            return view;
        }

        public void destroyItem(@NonNull ViewGroup viewGroup, int i, @NonNull Object obj) {
            if (obj instanceof IKeyguardSliderPager) {
                ((IKeyguardSliderPager) obj).detached();
            }
            viewGroup.removeView((View) obj);
        }
    }

    public class KeyguardSliderPageTransformer implements ViewPager.PageTransformer {
        private static final float MIN_SCALE = 1.2f;

        public KeyguardSliderPageTransformer() {
        }

        public void transformPage(View view, float f) {
            defaultTransformPage(view, f);
        }

        private void defaultTransformPage(View view, float f) {
            if (view != null && view.getVisibility() == 0) {
                int width = view.getWidth();
                if (view instanceof PictorialFunctionContainer) {
                    KeyguardSliderLayout keyguardSliderLayout = KeyguardSliderLayout.this;
                    keyguardSliderLayout.pageScrolled(keyguardSliderLayout.mMainSliderPager, f, (int) (width * f));
                    return;
                }
                if (view instanceof KeyguardMinusOneScreen) {
                    if (KeyguardSliderLayout.this.isRtl() && KeyguardUtils.isFloatEqual(-1.0f, f)) {
                        f = 1.0f;
                    } else if (!KeyguardSliderLayout.this.isRtl() && KeyguardUtils.isFloatEqual(1.0f, f)) {
                        f = -1.0f;
                    }
                    transformView(view, f);
                    KeyguardSliderLayout keyguardSliderLayout2 = KeyguardSliderLayout.this;
                    keyguardSliderLayout2.pageScrolled(keyguardSliderLayout2.mKeyguardMinusOneScreen, f, (int) (width * f));
                    return;
                }
                if (view instanceof PictorialPreloadView) {
                    if (KeyguardSliderLayout.this.isRtl() && KeyguardUtils.isFloatEqual(1.0f, f)) {
                        f = -1.0f;
                    } else if (!KeyguardSliderLayout.this.isRtl() && KeyguardUtils.isFloatEqual(-1.0f, f)) {
                        f = 1.0f;
                    }
                    transformView(view, f);
                    KeyguardSliderLayout keyguardSliderLayout3 = KeyguardSliderLayout.this;
                    keyguardSliderLayout3.pageScrolled(keyguardSliderLayout3.mPictorialPreloadView, f, (int) (width * f));
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void transformView(View view, float f) {
            int measuredWidth = view.getMeasuredWidth();
            if (Math.abs(f) <= 1.0f) {
                view.setTranslationX(((measuredWidth * 0.20000005f) / 2.0f) * f);
                float fAbs = ((1.0f - Math.abs(f)) * (-0.20000005f)) + MIN_SCALE;
                view.setScaleX(fAbs);
                view.setScaleY(fAbs);
            }
        }
    }
}
