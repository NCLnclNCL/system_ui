package com.android.systemui.statusbar.notification.row;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.ActivityManager;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Point;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.service.notification.StatusBarNotification;
import android.util.ArrayMap;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import com.android.internal.annotations.VisibleForTesting;
import com.android.systemui.Interpolators;
import com.android.systemui.R;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin;
import com.android.systemui.statusbar.AlphaOptimizedImageView;
import com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout;
import com.android.systemui.statusbar.phone.NotificationPanelView;
import com.android.systemui.statusbar.phone.StatusBar;
import com.color.support.util.ColorDarkModeUtil;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.notification.base.NotificationMenuRowBase;
import java.util.ArrayList;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationMenuRow extends NotificationMenuRowBase implements NotificationMenuRowPlugin, View.OnClickListener, ExpandableNotificationRow.LayoutListener {
    private static final boolean DEBUG = false;
    private static final int ICON_ALPHA_ANIM_DURATION = 200;
    private static final long SHOW_MENU_DELAY = 60;
    private static final String SLIDE_DELETE_NOTIFICATION_SWITCH_STATE = "default_slide_notification";
    private static final float SWIPED_BACK_ENOUGH_TO_COVER_FRACTION = 0.2f;
    private static final float SWIPED_FAR_ENOUGH_MENU_FRACTION = 0.25f;
    private static final float SWIPED_FAR_ENOUGH_MENU_UNCLEARABLE_FRACTION = 0.15f;
    private static final String TAG = "swipe";
    private float mAlpha;
    private boolean mAnimating;
    private NotificationMenuRowPlugin.MenuItem mAppOpsItem;
    private CheckForDrag mCheckForDrag;
    private Context mContext;
    private boolean mDismissRtl;
    private boolean mDismissing;
    private ValueAnimator mFadeAnimator;
    private Handler mHandler;
    private int mHorizSpaceForIcon;
    private int[] mIconLocation;
    private int mIconPadding;
    private boolean mIconsPlaced;
    private NotificationMenuItem mInfoItem;
    private boolean mIsForeground;
    private boolean mIsUserTouching;
    private final boolean mIsUsingBidirectionalSwipe;
    private ArrayList<NotificationMenuRowPlugin.MenuItem> mLeftMenuItems;
    private FrameLayout mMenuContainer;
    private boolean mMenuFadedIn;
    private final Map<View, NotificationMenuRowPlugin.MenuItem> mMenuItemsByView;
    private NotificationMenuRowPlugin.OnMenuEventListener mMenuListener;
    private boolean mMenuSnapped;
    private boolean mMenuSnappedOnLeft;
    private NotificationPanelView mNotificationPanel;
    private boolean mOnLeft;
    private ExpandableNotificationRow mParent;
    private int[] mParentLocation;
    private ArrayList<NotificationMenuRowPlugin.MenuItem> mRightMenuItems;
    private boolean mShouldShowMenu;
    private int mSidePadding;
    private boolean mSnapping;
    private NotificationMenuRowPlugin.MenuItem mSnoozeItem;
    private float mTranslation;
    private int mVertSpaceForIcons;

    @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin
    public void setMenuItems(ArrayList<NotificationMenuRowPlugin.MenuItem> arrayList) {
    }

    public NotificationMenuRow(Context context) {
        this(context, false);
    }

    @VisibleForTesting
    NotificationMenuRow(Context context, boolean z) {
        this.mMenuItemsByView = new ArrayMap();
        this.mIconLocation = new int[2];
        this.mParentLocation = new int[2];
        this.mHorizSpaceForIcon = -1;
        this.mVertSpaceForIcons = -1;
        this.mIconPadding = -1;
        this.mAlpha = 0.0f;
        this.mContext = context;
        this.mShouldShowMenu = context.getResources().getBoolean(R.bool.config_showNotificationGear);
        this.mHandler = new Handler(Looper.getMainLooper());
        this.mLeftMenuItems = new ArrayList<>();
        this.mRightMenuItems = new ArrayList<>();
        this.mIsUsingBidirectionalSwipe = z;
    }

    @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin
    public ArrayList<NotificationMenuRowPlugin.MenuItem> getMenuItems(Context context) {
        return this.mOnLeft ? this.mLeftMenuItems : this.mRightMenuItems;
    }

    @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin
    public NotificationMenuRowPlugin.MenuItem getLongpressMenuItem(Context context) {
        return this.mInfoItem;
    }

    @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin
    public NotificationMenuRowPlugin.MenuItem getAppOpsMenuItem(Context context) {
        return this.mAppOpsItem;
    }

    @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin
    public NotificationMenuRowPlugin.MenuItem getSnoozeMenuItem(Context context) {
        return this.mSnoozeItem;
    }

    @VisibleForTesting
    protected ExpandableNotificationRow getParent() {
        return this.mParent;
    }

    @VisibleForTesting
    protected boolean isMenuOnLeft() {
        return this.mOnLeft;
    }

    @VisibleForTesting
    protected boolean isMenuSnappedOnLeft() {
        return this.mMenuSnappedOnLeft;
    }

    @VisibleForTesting
    protected boolean isMenuSnapped() {
        return this.mMenuSnapped;
    }

    @VisibleForTesting
    protected boolean isDismissing() {
        return this.mDismissing;
    }

    @VisibleForTesting
    protected boolean isSnapping() {
        return this.mSnapping;
    }

    @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin
    public void setMenuClickListener(NotificationMenuRowPlugin.OnMenuEventListener onMenuEventListener) {
        this.mMenuListener = onMenuEventListener;
    }

    @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin
    public void createMenu(ViewGroup viewGroup, StatusBarNotification statusBarNotification) {
        this.mParent = (ExpandableNotificationRow) viewGroup;
        NotificationContentView privateLayout = this.mParent.getPrivateLayout();
        boolean z = false;
        boolean z2 = privateLayout == null || privateLayout.getTranslationX() == 0.0f;
        if (statusBarNotification != null && (statusBarNotification.getNotification().flags & 64) != 0) {
            z = true;
        }
        createMenuViews(z2, z);
    }

    @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin
    public boolean isMenuVisible() {
        return this.mAlpha > 0.0f;
    }

    @VisibleForTesting
    protected boolean isUserTouching() {
        return this.mIsUserTouching;
    }

    @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin
    public boolean shouldShowMenu() {
        return this.mShouldShowMenu;
    }

    @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin
    public View getMenuView() {
        return this.mMenuContainer;
    }

    @VisibleForTesting
    protected float getTranslation() {
        return this.mTranslation;
    }

    @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin
    public void resetMenu() {
        resetState(true);
    }

    @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin
    public void onTouchEnd() {
        this.mIsUserTouching = false;
    }

    @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin
    public void onNotificationUpdated(StatusBarNotification statusBarNotification) {
        if (this.mMenuContainer == null) {
            return;
        }
        createMenuViews(!isMenuVisible(), (statusBarNotification.getNotification().flags & 64) != 0);
    }

    @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin
    public void onConfigurationChanged() {
        this.mParent.setLayoutListener(this);
    }

    @Override // com.android.systemui.statusbar.notification.row.ExpandableNotificationRow.LayoutListener
    public void onLayout() {
        this.mIconsPlaced = false;
        setMenuLocation();
        this.mParent.removeListener();
    }

    private void createMenuViews(boolean z, boolean z2) {
        this.mIsForeground = z2;
        StatusBar statusBar = (StatusBar) SysUiServiceProvider.getComponent(this.mContext, StatusBar.class);
        if (statusBar != null) {
            this.mNotificationPanel = statusBar.getPanel();
        }
        Resources resources = this.mContext.getResources();
        this.mHorizSpaceForIcon = resources.getDimensionPixelSize(R.dimen.notification_menu_icon_size);
        this.mVertSpaceForIcons = resources.getDimensionPixelSize(R.dimen.notification_min_height);
        this.mSidePadding = resources.getDimensionPixelSize(R.dimen.notification_side_paddings);
        this.mLeftMenuItems.clear();
        this.mRightMenuItems.clear();
        boolean z3 = Settings.Secure.getInt(this.mContext.getContentResolver(), "show_notification_snooze", 0) == 1;
        if (!z2 && z3) {
            this.mSnoozeItem = createSnoozeItem(this.mContext);
        }
        this.mAppOpsItem = createAppOpsItem(this.mContext);
        if (this.mIsUsingBidirectionalSwipe) {
            this.mInfoItem = createInfoItem(this.mContext, true ^ this.mParent.getEntry().isHighPriority());
        } else {
            this.mInfoItem = createInfoItem(this.mContext);
        }
        if (!this.mIsUsingBidirectionalSwipe) {
            if (ColorOSFeatureOption.isColorOSStyle()) {
                this.mRightMenuItems.add(this.mInfoItem);
                if (canBeDismissed()) {
                    this.mDeleteItem = createDeleteItem(this.mContext);
                    this.mRightMenuItems.add(this.mDeleteItem);
                }
                if (!z2 && z3) {
                    this.mRightMenuItems.add(this.mSnoozeItem);
                }
            } else {
                if (!z2 && z3) {
                    this.mRightMenuItems.add(this.mSnoozeItem);
                }
                this.mRightMenuItems.add(this.mInfoItem);
                this.mRightMenuItems.add(this.mAppOpsItem);
            }
            this.mRightMenuItems.add(this.mAppOpsItem);
            this.mLeftMenuItems.addAll(this.mRightMenuItems);
        } else {
            (this.mDismissRtl ? this.mLeftMenuItems : this.mRightMenuItems).add(this.mInfoItem);
        }
        populateMenuViews();
        if (z) {
            resetState(false);
            return;
        }
        this.mIconsPlaced = false;
        setMenuLocation();
        if (this.mIsUserTouching) {
            return;
        }
        onSnapOpen();
    }

    private void populateMenuViews() {
        FrameLayout frameLayout = this.mMenuContainer;
        if (frameLayout != null) {
            frameLayout.removeAllViews();
            this.mMenuItemsByView.clear();
        } else {
            this.mMenuContainer = new FrameLayout(this.mContext);
        }
        int i = 0;
        if (FeatureOption.isOppoVersionExp() && ColorOSFeatureOption.isColorOSStyle() && !RealmeFeatureOption.isRealme()) {
            ArrayList<NotificationMenuRowPlugin.MenuItem> arrayList = new ArrayList<>();
            if (Settings.Secure.getIntForUser(this.mContext.getContentResolver(), "default_slide_notification", 1, ActivityManager.getCurrentUser()) == 1 && this.mOnLeft) {
                arrayList = this.mLeftMenuItems;
            } else if (Settings.Secure.getIntForUser(this.mContext.getContentResolver(), "default_slide_notification", 1, ActivityManager.getCurrentUser()) != 1 && !this.mOnLeft) {
                arrayList = this.mRightMenuItems;
            }
            while (i < arrayList.size()) {
                addMenuView(arrayList.get(i), this.mMenuContainer);
                i++;
            }
            return;
        }
        ArrayList<NotificationMenuRowPlugin.MenuItem> arrayList2 = this.mOnLeft ? this.mLeftMenuItems : this.mRightMenuItems;
        while (i < arrayList2.size()) {
            addMenuView(arrayList2.get(i), this.mMenuContainer);
            i++;
        }
    }

    private void resetState(boolean z) {
        setMenuAlpha(0.0f);
        this.mIconsPlaced = false;
        this.mMenuFadedIn = false;
        this.mAnimating = false;
        this.mSnapping = false;
        this.mDismissing = false;
        this.mMenuSnapped = false;
        setMenuLocation();
        NotificationMenuRowPlugin.OnMenuEventListener onMenuEventListener = this.mMenuListener;
        if (onMenuEventListener == null || !z) {
            return;
        }
        onMenuEventListener.onMenuReset(this.mParent);
    }

    @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin
    public void onTouchMove(float f) {
        this.mSnapping = false;
        if (!isTowardsMenu(f) && isMenuLocationChange()) {
            this.mMenuSnapped = false;
            if (!this.mHandler.hasCallbacks(this.mCheckForDrag)) {
                this.mCheckForDrag = null;
            } else {
                setMenuAlpha(0.0f);
                setMenuLocation();
            }
        }
        NotificationPanelView notificationPanelView = this.mNotificationPanel;
        boolean qsFullyExpanded = notificationPanelView != null ? notificationPanelView.getQsFullyExpanded() : false;
        if (this.mShouldShowMenu && qsFullyExpanded) {
            if (NotificationStackScrollLayout.isHeadsUp(getParent())) {
                return;
            }
        } else {
            if (NotificationStackScrollLayout.isPinnedHeadsUp(getParent()) || this.mNotificationPanel.isFullyCollapsed() || this.mParent.areGutsExposed() || this.mParent.isDark() || this.mParent.showingAmbientPulsing()) {
                return;
            }
            CheckForDrag checkForDrag = this.mCheckForDrag;
            if (checkForDrag != null && this.mHandler.hasCallbacks(checkForDrag)) {
                return;
            }
        }
        this.mCheckForDrag = new CheckForDrag();
        this.mHandler.postDelayed(this.mCheckForDrag, SHOW_MENU_DELAY);
    }

    @VisibleForTesting
    protected void beginDrag() {
        this.mSnapping = false;
        ValueAnimator valueAnimator = this.mFadeAnimator;
        if (valueAnimator != null) {
            valueAnimator.cancel();
        }
        this.mHandler.removeCallbacks(this.mCheckForDrag);
        this.mCheckForDrag = null;
        this.mIsUserTouching = true;
    }

    @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin
    public void onTouchStart() {
        beginDrag();
    }

    @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin
    public void onSnapOpen() {
        ExpandableNotificationRow expandableNotificationRow;
        this.mMenuSnapped = true;
        this.mMenuSnappedOnLeft = isMenuOnLeft();
        if (this.mAlpha == 0.0f && (expandableNotificationRow = this.mParent) != null) {
            fadeInMenu(expandableNotificationRow.getWidth());
        }
        NotificationMenuRowPlugin.OnMenuEventListener onMenuEventListener = this.mMenuListener;
        if (onMenuEventListener != null) {
            onMenuEventListener.onMenuShown(getParent());
        }
    }

    @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin
    public void onSnapClosed() {
        cancelDrag();
        this.mMenuSnapped = false;
        this.mSnapping = true;
    }

    @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin
    public void onDismiss() {
        cancelDrag();
        this.mMenuSnapped = false;
        this.mDismissing = true;
    }

    @VisibleForTesting
    protected void cancelDrag() {
        ValueAnimator valueAnimator = this.mFadeAnimator;
        if (valueAnimator != null) {
            valueAnimator.cancel();
        }
        this.mHandler.removeCallbacks(this.mCheckForDrag);
    }

    @VisibleForTesting
    protected float getMinimumSwipeDistance() {
        return this.mHorizSpaceForIcon * (getParent().canViewBeDismissed() ? 0.25f : SWIPED_FAR_ENOUGH_MENU_UNCLEARABLE_FRACTION);
    }

    @VisibleForTesting
    protected float getMaximumSwipeDistance() {
        return this.mHorizSpaceForIcon * 0.2f;
    }

    @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin
    public boolean isTowardsMenu(float f) {
        return isMenuVisible() && ((isMenuOnLeft() && f <= 0.0f) || (!isMenuOnLeft() && f >= 0.0f));
    }

    @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin
    public void setAppName(String str) {
        if (str == null) {
            return;
        }
        setAppName(str, this.mLeftMenuItems);
        setAppName(str, this.mRightMenuItems);
    }

    private void setAppName(String str, ArrayList<NotificationMenuRowPlugin.MenuItem> arrayList) {
        Resources resources = this.mContext.getResources();
        int size = arrayList.size();
        for (int i = 0; i < size; i++) {
            NotificationMenuRowPlugin.MenuItem menuItem = arrayList.get(i);
            String str2 = String.format(resources.getString(R.string.notification_menu_accessibility), str, menuItem.getContentDescription());
            View menuView = menuItem.getMenuView();
            if (menuView != null) {
                menuView.setContentDescription(str2);
            }
        }
    }

    @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin
    public void onParentHeightUpdate() {
        float f;
        if (this.mParent != null) {
            if ((this.mLeftMenuItems.isEmpty() && this.mRightMenuItems.isEmpty()) || this.mMenuContainer == null) {
                return;
            }
            int actualHeight = this.mParent.getActualHeight();
            int i = this.mVertSpaceForIcons;
            if (actualHeight < i) {
                f = (actualHeight / 2) - (this.mHorizSpaceForIcon / 2);
            } else {
                f = (i - this.mHorizSpaceForIcon) / 2;
            }
            this.mMenuContainer.setTranslationY(f);
        }
    }

    @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin
    public void onParentTranslationUpdate(float f) {
        float width;
        float f2;
        this.mTranslation = f;
        if (this.mAnimating || !this.mMenuFadedIn) {
            return;
        }
        if (ColorOSFeatureOption.isColorOSStyle()) {
            width = this.mParent.getWidth();
            f2 = 0.6f;
        } else {
            width = this.mParent.getWidth();
            f2 = 0.3f;
        }
        float f3 = width * f2;
        float fAbs = Math.abs(f);
        float width2 = 0.0f;
        if (fAbs != 0.0f) {
            width2 = fAbs <= f3 ? 1.0f : 1.0f - ((fAbs - f3) / (this.mParent.getWidth() - f3));
        }
        setMenuAlpha(width2);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (this.mMenuListener == null) {
            return;
        }
        view.getLocationOnScreen(this.mIconLocation);
        this.mParent.getLocationOnScreen(this.mParentLocation);
        int i = this.mHorizSpaceForIcon / 2;
        int height = view.getHeight() / 2;
        int[] iArr = this.mIconLocation;
        int i2 = iArr[0];
        int[] iArr2 = this.mParentLocation;
        int i3 = (i2 - iArr2[0]) + i;
        int i4 = (iArr[1] - iArr2[1]) + height;
        if (this.mMenuItemsByView.containsKey(view)) {
            this.mMenuListener.onMenuClicked(this.mParent, i3, i4, this.mMenuItemsByView.get(view));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isMenuLocationChange() {
        return (isMenuOnLeft() && ((this.mTranslation > ((float) (-this.mIconPadding)) ? 1 : (this.mTranslation == ((float) (-this.mIconPadding)) ? 0 : -1)) < 0)) || (!isMenuOnLeft() && ((this.mTranslation > ((float) this.mIconPadding) ? 1 : (this.mTranslation == ((float) this.mIconPadding) ? 0 : -1)) > 0));
    }

    private void setMenuLocation() {
        FrameLayout frameLayout;
        FrameLayout frameLayout2;
        int i = 0;
        boolean z = this.mTranslation > 0.0f;
        if (FeatureOption.isOppoVersionExp() && ColorOSFeatureOption.isColorOSStyle()) {
            if (isSnapping() || (frameLayout2 = this.mMenuContainer) == null || !frameLayout2.isAttachedToWindow()) {
                return;
            }
            this.mOnLeft = z;
            populateMenuViews();
        } else {
            if ((this.mIconsPlaced && z == isMenuOnLeft()) || isSnapping() || (frameLayout = this.mMenuContainer) == null || !frameLayout.isAttachedToWindow()) {
                return;
            }
            boolean z2 = this.mOnLeft;
            this.mOnLeft = z;
            if (z2 != z) {
                populateMenuViews();
            }
        }
        int childCount = this.mMenuContainer.getChildCount();
        while (i < childCount) {
            View childAt = this.mMenuContainer.getChildAt(i);
            float f = this.mHorizSpaceForIcon * i;
            i++;
            float width = this.mParent.getWidth() - (this.mHorizSpaceForIcon * i);
            if (ColorOSFeatureOption.isColorOSStyle()) {
                if (FeatureOption.isOppoVersionExp()) {
                    if (this.mMenuContainer.getLayoutDirection() == 0) {
                        ((FrameLayout.LayoutParams) childAt.getLayoutParams()).setMarginStart((int) (z ? f + this.mSidePadding : width - this.mSidePadding));
                    } else {
                        ((FrameLayout.LayoutParams) childAt.getLayoutParams()).setMarginStart((int) (z ? width - this.mSidePadding : this.mSidePadding + f));
                    }
                } else {
                    childAt.setX(z ? f + this.mSidePadding : width - this.mSidePadding);
                }
            } else {
                if (!z) {
                    f = width;
                }
                childAt.setX(f);
            }
        }
        this.mIconsPlaced = true;
    }

    @VisibleForTesting
    protected void setMenuAlpha(float f) {
        this.mAlpha = f;
        FrameLayout frameLayout = this.mMenuContainer;
        if (frameLayout == null) {
            return;
        }
        if (f == 0.0f) {
            this.mMenuFadedIn = false;
            frameLayout.setVisibility(4);
        } else {
            frameLayout.setVisibility(0);
        }
        int childCount = this.mMenuContainer.getChildCount();
        for (int i = 0; i < childCount; i++) {
            this.mMenuContainer.getChildAt(i).setAlpha(this.mAlpha);
        }
    }

    @VisibleForTesting
    protected int getSpaceForMenu() {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            return (this.mHorizSpaceForIcon * this.mMenuContainer.getChildCount()) + this.mSidePadding;
        }
        return this.mHorizSpaceForIcon * this.mMenuContainer.getChildCount();
    }

    private final class CheckForDrag implements Runnable {
        private CheckForDrag() {
        }

        @Override // java.lang.Runnable
        public void run() {
            float fAbs = Math.abs(NotificationMenuRow.this.mTranslation);
            float spaceForMenu = NotificationMenuRow.this.getSpaceForMenu();
            float width = NotificationMenuRow.this.mParent.getWidth() * 0.4f;
            if (LogUtil.sInternal) {
                LogUtil.internal(LogUtil.TAG_NOTIFICATION, NotificationMenuRow.TAG, "StatusBarEvent--checkForDrag--isMenuVisible(): " + NotificationMenuRow.this.isMenuVisible() + "--isMenuLocationChange(): " + NotificationMenuRow.this.isMenuLocationChange() + "--absTransX: " + fAbs + "--notiThreshold: " + width + "--bounceBackToMenuWidth * 0.4: " + (((double) spaceForMenu) * 0.4d));
            }
            if ((!NotificationMenuRow.this.isMenuVisible() || NotificationMenuRow.this.isMenuLocationChange()) && fAbs >= ((double) spaceForMenu) * 0.4d && fAbs < width) {
                NotificationMenuRow.this.fadeInMenu(width);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void fadeInMenu(final float f) {
        if (LogUtil.sTrace) {
            LogUtil.trace(LogUtil.TAG_NOTIFICATION, TAG, "StatusBarEvent--fadeInMenu--mDismissing: " + this.mDismissing + "--mAnimating: " + this.mAnimating + "--isMenuLocationChange(): " + isMenuLocationChange(), new Throwable());
        }
        if (this.mDismissing || this.mAnimating) {
            return;
        }
        if (isMenuLocationChange()) {
            setMenuAlpha(0.0f);
        }
        final float f2 = this.mTranslation;
        final boolean z = f2 > 0.0f;
        setMenuLocation();
        this.mFadeAnimator = ValueAnimator.ofFloat(this.mAlpha, 1.0f);
        this.mFadeAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.android.systemui.statusbar.notification.row.NotificationMenuRow.1
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                if (!((z && f2 <= f) || (!z && Math.abs(f2) <= f)) || NotificationMenuRow.this.mMenuFadedIn) {
                    return;
                }
                NotificationMenuRow.this.setMenuAlpha(((Float) valueAnimator.getAnimatedValue()).floatValue());
            }
        });
        this.mFadeAnimator.addListener(new AnimatorListenerAdapter() { // from class: com.android.systemui.statusbar.notification.row.NotificationMenuRow.2
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
                NotificationMenuRow.this.mAnimating = true;
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
                NotificationMenuRow.this.setMenuAlpha(0.0f);
                if (LogUtil.sNormal) {
                    StringBuilder sb = new StringBuilder();
                    sb.append("fadeInMenu: mMenuContainer =");
                    sb.append(NotificationMenuRow.this.mMenuContainer != null);
                    sb.append(" menu visible=");
                    sb.append(NotificationMenuRow.this.mMenuContainer != null && NotificationMenuRow.this.mMenuContainer.getVisibility() == 0);
                    LogUtil.normal(LogUtil.TAG_NOTIFICATION, NotificationMenuRow.TAG, sb.toString());
                }
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                NotificationMenuRow.this.mAnimating = false;
                NotificationMenuRow notificationMenuRow = NotificationMenuRow.this;
                notificationMenuRow.mMenuFadedIn = notificationMenuRow.mAlpha == 1.0f;
            }
        });
        this.mFadeAnimator.setInterpolator(Interpolators.ALPHA_IN);
        this.mFadeAnimator.setDuration(200L);
        this.mFadeAnimator.start();
    }

    @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin
    public boolean shouldShowGutsOnSnapOpen() {
        return this.mIsUsingBidirectionalSwipe;
    }

    @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin
    public NotificationMenuRowPlugin.MenuItem menuItemToExposeOnSnap() {
        if (this.mIsUsingBidirectionalSwipe) {
            return this.mInfoItem;
        }
        return null;
    }

    @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin
    public Point getRevealAnimationOrigin() {
        View menuView = this.mInfoItem.getMenuView();
        int left = menuView.getLeft() + menuView.getPaddingLeft() + (menuView.getWidth() / 2);
        int top = menuView.getTop() + menuView.getPaddingTop() + (menuView.getHeight() / 2);
        if (isMenuOnLeft()) {
            return new Point(left, top);
        }
        return new Point(this.mParent.getRight() - left, top);
    }

    static NotificationMenuRowPlugin.MenuItem createSnoozeItem(Context context) {
        Resources resources = context.getResources();
        NotificationSnooze notificationSnooze = (NotificationSnooze) LayoutInflater.from(context).inflate(R.layout.notification_snooze, (ViewGroup) null, false);
        if (ColorOSFeatureOption.isColorOSStyle() && ColorOSFeatureOption.isScreenStickingSupport() && ColorDarkModeUtil.isNightMode(context)) {
            notificationSnooze.setBackgroundColor(context.getColor(R.color.notification_guts_bg_color_compass));
        }
        return new NotificationMenuItem(context, resources.getString(R.string.notification_menu_snooze_description), notificationSnooze, R.drawable.ic_snooze);
    }

    static NotificationMenuItem createInfoItem(Context context) {
        String string = context.getResources().getString(R.string.notification_menu_gear_description);
        NotificationInfo notificationInfo = (NotificationInfo) LayoutInflater.from(context).inflate(R.layout.notification_info, (ViewGroup) null, false);
        if (ColorOSFeatureOption.isColorOSStyle() && ColorOSFeatureOption.isScreenStickingSupport() && ColorDarkModeUtil.isNightMode(context)) {
            notificationInfo.setBackgroundColor(context.getColor(R.color.notification_guts_bg_color_compass));
        }
        if (ColorOSFeatureOption.isColorOSStyle()) {
            return new NotificationMenuItem(context, string, notificationInfo, R.drawable.ic_notification_settings_custom);
        }
        return new NotificationMenuItem(context, string, notificationInfo, R.drawable.ic_settings);
    }

    static NotificationMenuItem createInfoItem(Context context, boolean z) {
        String string = context.getResources().getString(R.string.notification_menu_gear_description);
        NotificationInfo notificationInfo = (NotificationInfo) LayoutInflater.from(context).inflate(R.layout.notification_info, (ViewGroup) null, false);
        if (ColorOSFeatureOption.isColorOSStyle() && ColorOSFeatureOption.isScreenStickingSupport() && ColorDarkModeUtil.isNightMode(context)) {
            notificationInfo.setBackgroundColor(context.getColor(R.color.notification_guts_bg_color_compass));
        }
        return new NotificationMenuItem(context, string, notificationInfo, z ? R.drawable.ic_notifications_silence : R.drawable.ic_notifications_alert);
    }

    static NotificationMenuRowPlugin.MenuItem createAppOpsItem(Context context) {
        AppOpsInfo appOpsInfo = (AppOpsInfo) LayoutInflater.from(context).inflate(R.layout.app_ops_info, (ViewGroup) null, false);
        if (ColorOSFeatureOption.isColorOSStyle() && ColorOSFeatureOption.isScreenStickingSupport() && ColorDarkModeUtil.isNightMode(context)) {
            appOpsInfo.setBackgroundColor(context.getColor(R.color.notification_guts_bg_color_compass));
        }
        return new NotificationMenuItem(context, null, appOpsInfo, -1);
    }

    private void addMenuView(NotificationMenuRowPlugin.MenuItem menuItem, ViewGroup viewGroup) {
        View menuView = menuItem.getMenuView();
        if (menuView != null) {
            menuView.setAlpha(this.mAlpha);
            viewGroup.addView(menuView);
            menuView.setOnClickListener(this);
            FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) menuView.getLayoutParams();
            int i = this.mHorizSpaceForIcon;
            layoutParams.width = i;
            layoutParams.height = i;
            menuView.setLayoutParams(layoutParams);
        }
        this.mMenuItemsByView.put(menuView, menuItem);
    }

    @VisibleForTesting
    protected float getSnapBackThreshold() {
        return getSpaceForMenu() - getMaximumSwipeDistance();
    }

    @VisibleForTesting
    protected float getDismissThreshold() {
        return getParent().getWidth() * 0.6f;
    }

    @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin
    public boolean isWithinSnapMenuThreshold() {
        float translation = getTranslation();
        float snapBackThreshold = getSnapBackThreshold();
        float dismissThreshold = getDismissThreshold();
        if (isMenuOnLeft()) {
            if (translation > snapBackThreshold && translation < dismissThreshold) {
                return true;
            }
        } else if (translation < (-snapBackThreshold) && translation > (-dismissThreshold)) {
            return true;
        }
        return false;
    }

    @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin
    public boolean isSwipedEnoughToShowMenu() {
        float minimumSwipeDistance = getMinimumSwipeDistance();
        float translation = getTranslation();
        return isMenuVisible() && (!isMenuOnLeft() ? translation >= (-minimumSwipeDistance) : translation <= minimumSwipeDistance);
    }

    @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin
    public int getMenuSnapTarget() {
        setMenuLocation();
        return isMenuOnLeft() ? getSpaceForMenu() : -getSpaceForMenu();
    }

    @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin
    public boolean shouldSnapBack() {
        float translation = getTranslation();
        float snapBackThreshold = getSnapBackThreshold();
        if (isMenuOnLeft()) {
            if (translation < snapBackThreshold) {
                return true;
            }
        } else if (translation > (-snapBackThreshold)) {
            return true;
        }
        return false;
    }

    @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin
    public boolean isSnappedAndOnSameSide() {
        return isMenuSnapped() && isMenuVisible() && isMenuSnappedOnLeft() == isMenuOnLeft();
    }

    @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin
    public boolean canBeDismissed() {
        return getParent().canViewBeDismissed();
    }

    @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin
    public void setDismissRtl(boolean z) {
        this.mDismissRtl = z;
        if (this.mMenuContainer != null) {
            createMenuViews(true, this.mIsForeground);
        }
    }

    public static class NotificationMenuItem implements NotificationMenuRowPlugin.MenuItem {
        String mContentDescription;
        NotificationGuts.GutsContent mGutsContent;
        View mMenuView;

        public NotificationMenuItem(Context context, String str, NotificationGuts.GutsContent gutsContent, int i) {
            int color2;
            Resources resources = context.getResources();
            int dimensionPixelSize = resources.getDimensionPixelSize(R.dimen.notification_menu_icon_padding);
            if (ColorOSFeatureOption.isColorOSStyle()) {
                color2 = resources.getColor(R.color.quick_settings_normal_text_color);
            } else {
                color2 = resources.getColor(R.color.notification_gear_color);
            }
            if (i >= 0) {
                AlphaOptimizedImageView alphaOptimizedImageView = new AlphaOptimizedImageView(context);
                alphaOptimizedImageView.setPadding(dimensionPixelSize, dimensionPixelSize, dimensionPixelSize, dimensionPixelSize);
                alphaOptimizedImageView.setImageDrawable(context.getResources().getDrawable(i));
                alphaOptimizedImageView.setColorFilter(color2);
                alphaOptimizedImageView.setAlpha(1.0f);
                this.mMenuView = alphaOptimizedImageView;
            }
            this.mContentDescription = str;
            this.mGutsContent = gutsContent;
        }

        @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin.MenuItem
        public View getMenuView() {
            return this.mMenuView;
        }

        @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin.MenuItem
        public View getGutsView() {
            return this.mGutsContent.getContentView();
        }

        @Override // com.android.systemui.plugins.statusbar.NotificationMenuRowPlugin.MenuItem
        public String getContentDescription() {
            return this.mContentDescription;
        }
    }
}
