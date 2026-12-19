package com.android.systemui.statusbar.phone;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Rect;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import androidx.annotation.NonNull;
import androidx.collection.ArrayMap;
import com.android.internal.statusbar.StatusBarIcon;
import com.android.internal.util.ContrastColorUtil;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.plugins.DarkIconDispatcher;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.statusbar.NotificationListener;
import com.android.systemui.statusbar.NotificationMediaManager;
import com.android.systemui.statusbar.NotificationShelf;
import com.android.systemui.statusbar.StatusBarIconView;
import com.android.systemui.statusbar.notification.NotificationEntryManager;
import com.android.systemui.statusbar.notification.NotificationUtils;
import com.android.systemui.statusbar.notification.collection.NotificationData;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.android.systemui.statusbar.notification.row.ExpandableNotificationRow;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.ResourceUtil;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.helper.NotificationCenterHelper;
import com.coloros.systemui.notification.usb.Utils;
import com.coloros.systemui.statusbar.phone.INotificationIconAreaControllerEx;
import com.coloros.systemui.statusbar.widget.ColorAlphaOptimizedLinearLayout;
import java.util.ArrayList;
import java.util.Objects;
import java.util.function.Function;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationIconAreaController implements DarkIconDispatcher.DarkReceiver, StatusBarStateController.StateListener, INotificationIconAreaControllerEx {
    public static final String HIGH_PRIORITY = "high_priority";
    private boolean mAnimationsEnabled;
    private NotificationIconContainer mCenteredIcon;
    protected View mCenteredIconArea;
    private StatusBarIconView mCenteredIconView;
    private Context mContext;
    private final ContrastColorUtil mContrastColorUtil;
    private float mDarkAmount;
    private boolean mFullyDark;
    private int mIconHPadding;
    private int mIconSize;
    private final NotificationMediaManager mMediaManager;
    protected View mNotificationIconArea;
    protected NotificationIconContainer mNotificationIcons;
    protected ViewGroup mNotificationScrollLayout;
    private NotificationIconContainer mShelfIcons;
    private StatusBar mStatusBar;
    private final StatusBarStateController mStatusBarStateController;
    final NotificationListener.NotificationSettingsListener mSettingsListener = new NotificationListener.NotificationSettingsListener() { // from class: com.android.systemui.statusbar.phone.NotificationIconAreaController.1
        @Override // com.android.systemui.statusbar.NotificationListener.NotificationSettingsListener
        public void onStatusBarIconsBehaviorChanged(boolean z) {
            if (NotificationUtils.useNewInterruptionModel(NotificationIconAreaController.this.mContext)) {
                NotificationIconAreaController notificationIconAreaController = NotificationIconAreaController.this;
                notificationIconAreaController.mShowLowPriority = !z;
                if (notificationIconAreaController.mNotificationScrollLayout != null) {
                    NotificationIconAreaController.this.updateStatusBarIcons();
                }
            }
        }
    };
    private int mCenteredIconTint = -1;
    private final Rect mTintArea = new Rect();
    protected int mIconTint = -1;
    protected final Runnable mUpdateStatusBarIcons = new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NWCrb8vzuopzf5kAygkNeXndtBo
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.updateStatusBarIcons();
        }
    };
    protected boolean mShowLowPriority = true;
    private final NotificationEntryManager mEntryManager = (NotificationEntryManager) Dependency.get(NotificationEntryManager.class);

    public NotificationIconAreaController(Context context, StatusBar statusBar, StatusBarStateController statusBarStateController, NotificationMediaManager notificationMediaManager) {
        this.mStatusBar = statusBar;
        this.mContrastColorUtil = ContrastColorUtil.getInstance(context);
        this.mContext = context;
        this.mStatusBarStateController = statusBarStateController;
        this.mStatusBarStateController.addCallback(this);
        this.mMediaManager = notificationMediaManager;
        ((NotificationListener) Dependency.get(NotificationListener.class)).addNotificationSettingsListener(this.mSettingsListener);
        initializeNotificationAreaViews(context);
    }

    protected View inflateIconArea(LayoutInflater layoutInflater) {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            View viewInflate = layoutInflater.inflate(R.layout.color_notification_icon_area, (ViewGroup) null);
            ((ColorAlphaOptimizedLinearLayout) viewInflate).setNotificationIconAreaController(this);
            return viewInflate;
        }
        return layoutInflater.inflate(R.layout.notification_icon_area, (ViewGroup) null);
    }

    protected void initializeNotificationAreaViews(Context context) {
        reloadDimens(context);
        LayoutInflater layoutInflaterFrom = LayoutInflater.from(context);
        this.mNotificationIconArea = inflateIconArea(layoutInflaterFrom);
        this.mNotificationIcons = (NotificationIconContainer) this.mNotificationIconArea.findViewById(R.id.notificationIcons);
        this.mNotificationScrollLayout = this.mStatusBar.getNotificationScrollLayout();
        this.mCenteredIconArea = layoutInflaterFrom.inflate(R.layout.center_icon_area, (ViewGroup) null);
        this.mCenteredIcon = (NotificationIconContainer) this.mCenteredIconArea.findViewById(R.id.centeredIcon);
    }

    public void setupShelf(NotificationShelf notificationShelf) {
        this.mShelfIcons = notificationShelf.getShelfIcons();
        notificationShelf.setCollapsedIcons(this.mNotificationIcons);
    }

    public void onDensityOrFontScaleChanged(Context context) {
        reloadDimens(context);
        FrameLayout.LayoutParams layoutParamsGenerateIconLayoutParams = generateIconLayoutParams();
        for (int i = 0; i < this.mNotificationIcons.getChildCount(); i++) {
            this.mNotificationIcons.getChildAt(i).setLayoutParams(layoutParamsGenerateIconLayoutParams);
        }
        for (int i2 = 0; i2 < this.mShelfIcons.getChildCount(); i2++) {
            this.mShelfIcons.getChildAt(i2).setLayoutParams(layoutParamsGenerateIconLayoutParams);
        }
        for (int i3 = 0; i3 < this.mCenteredIcon.getChildCount(); i3++) {
            this.mCenteredIcon.getChildAt(i3).setLayoutParams(layoutParamsGenerateIconLayoutParams);
        }
    }

    @NonNull
    protected FrameLayout.LayoutParams generateIconLayoutParams() {
        return new FrameLayout.LayoutParams(this.mIconSize + (this.mIconHPadding * 2), getHeight());
    }

    private void reloadDimens(Context context) {
        Resources resources = context.getResources();
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mIconSize = resources.getDimensionPixelSize(R.dimen.status_bar_notification_icon_size);
        } else {
            this.mIconSize = resources.getDimensionPixelSize(ResourceUtil.android_dimen_status_bar_icon_size);
        }
        this.mIconHPadding = resources.getDimensionPixelSize(R.dimen.status_bar_icon_padding);
    }

    public View getNotificationInnerAreaView() {
        return this.mNotificationIconArea;
    }

    public View getCenteredNotificationAreaView() {
        return this.mCenteredIconArea;
    }

    @Override // com.android.systemui.plugins.DarkIconDispatcher.DarkReceiver
    public void onDarkChanged(Rect rect, float f, int i) {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            ((ColorAlphaOptimizedLinearLayout) this.mNotificationIconArea).onDarkChanged(rect, f, i);
        }
        if (rect == null) {
            this.mTintArea.setEmpty();
        } else {
            this.mTintArea.set(rect);
        }
        View view = this.mNotificationIconArea;
        if (view == null || DarkIconDispatcher.isInArea(rect, view)) {
            this.mIconTint = i;
        }
        View view2 = this.mCenteredIconArea;
        if (view2 == null || DarkIconDispatcher.isInArea(rect, view2)) {
            this.mCenteredIconTint = i;
        }
        applyNotificationIconsTint();
    }

    protected int getHeight() {
        return this.mStatusBar.getStatusBarHeight();
    }

    protected boolean shouldShowNotificationIcon(NotificationEntry notificationEntry, boolean z, boolean z2, boolean z3, boolean z4, boolean z5, boolean z6) {
        if (z6 == (notificationEntry.centeredIcon != null && Objects.equals(notificationEntry.centeredIcon, this.mCenteredIconView))) {
            return false;
        }
        if (!ColorOSFeatureOption.isColorOSStyle() && this.mEntryManager.getNotificationData().isAmbient(notificationEntry.key) && !z) {
            return false;
        }
        if (z5 && notificationEntry.key.equals(this.mMediaManager.getMediaNotificationKey())) {
            return false;
        }
        if ((!z2 && !notificationEntry.isHighPriority()) || !notificationEntry.isTopLevelChild() || notificationEntry.getRow().getVisibility() == 8) {
            return false;
        }
        if (notificationEntry.isRowDismissed() && z3) {
            return false;
        }
        if (z4 && notificationEntry.isLastMessageFromReply()) {
            return false;
        }
        if ((!z || this.mFullyDark) && notificationEntry.shouldSuppressStatusBar()) {
            return false;
        }
        return !ColorOSFeatureOption.isColorOSStyle() || z || canShowIcon(notificationEntry, this.mEntryManager.getNotificationData());
    }

    private boolean canShowIcon(NotificationEntry notificationEntry, NotificationData notificationData) {
        NotificationCenterHelper notificationCenterHelper = (NotificationCenterHelper) NotificationCenterManager.getInstance().getHelper(NotificationCenterHelper.class);
        NotificationCenterHelper.setNotificationData(notificationData);
        return notificationCenterHelper.canShowIcon(notificationEntry.notification);
    }

    public void updateNotificationIcons() {
        if (!ColorOSFeatureOption.isColorOSStyle()) {
            updateStatusBarIcons();
        }
        updateShelfIcons();
        updateCenterIcon();
        applyNotificationIconsTint();
    }

    private void updateShelfIcons() {
        $$Lambda$NotificationIconAreaController$afpYK1wAP1i0HTFHOa1jb1wzzAQ __lambda_notificationiconareacontroller_afpyk1wap1i0htfhoa1jb1wzzaq = new Function() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NotificationIconAreaController$afpYK1wAP1i0HTFHOa1jb1wzzAQ
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return ((NotificationEntry) obj).expandedIcon;
            }
        };
        NotificationIconContainer notificationIconContainer = this.mShelfIcons;
        boolean z = this.mFullyDark;
        updateIconsForLayout(__lambda_notificationiconareacontroller_afpyk1wap1i0htfhoa1jb1wzzaq, notificationIconContainer, true, true, false, z, z, true);
    }

    public void updateStatusBarIcons() {
        updateIconsForLayout(new Function() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NotificationIconAreaController$ujxUr-qwlryo8PHBzga56kRshsA
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return ((NotificationEntry) obj).icon;
            }
        }, this.mNotificationIcons, false, this.mShowLowPriority, true, true, false, true);
    }

    private void updateCenterIcon() {
        updateIconsForLayout(new Function() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NotificationIconAreaController$S6CJ2tXrA2ieNVmUpwBa8v9eeEY
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return ((NotificationEntry) obj).centeredIcon;
            }
        }, this.mCenteredIcon, false, true, false, false, this.mFullyDark, false);
    }

    public void setAnimationsEnabled(boolean z) {
        this.mAnimationsEnabled = z;
        updateAnimations();
    }

    @Override // com.android.systemui.plugins.statusbar.StatusBarStateController.StateListener
    public void onStateChanged(int i) {
        updateAnimations();
    }

    private void updateAnimations() {
        boolean z = this.mStatusBarStateController.getState() == 0;
        this.mCenteredIcon.setAnimationsEnabled(this.mAnimationsEnabled && z);
        this.mNotificationIcons.setAnimationsEnabled(this.mAnimationsEnabled && z);
    }

    /* JADX WARN: Code duplicated, block: B:12:0x004a  */
    private void updateIconsForLayout(Function<NotificationEntry, StatusBarIconView> function, NotificationIconContainer notificationIconContainer, boolean z, boolean z2, boolean z3, boolean z4, boolean z5, boolean z6) {
        View view;
        ArrayList arrayList = new ArrayList(this.mNotificationScrollLayout.getChildCount());
        for (int i = 0; i < this.mNotificationScrollLayout.getChildCount(); i++) {
            View childAt = this.mNotificationScrollLayout.getChildAt(i);
            if (childAt instanceof ExpandableNotificationRow) {
                NotificationEntry entry = ((ExpandableNotificationRow) childAt).getEntry();
                if (shouldShowNotificationIcon(entry, z, z2, z3, z4, z5, z6)) {
                    StatusBarIconView statusBarIconViewApply = function.apply(entry);
                    if (statusBarIconViewApply != null) {
                        arrayList.add(statusBarIconViewApply);
                    }
                }
            }
        }
        ArrayMap<String, ArrayList<StatusBarIcon>> arrayMap = new ArrayMap<>();
        ArrayList arrayList2 = new ArrayList();
        for (int i2 = 0; i2 < notificationIconContainer.getChildCount(); i2++) {
            View childAt2 = notificationIconContainer.getChildAt(i2);
            if ((childAt2 instanceof StatusBarIconView) && !arrayList.contains(childAt2)) {
                StatusBarIconView statusBarIconView = (StatusBarIconView) childAt2;
                String groupKey = statusBarIconView.getNotification().getGroupKey();
                boolean z7 = false;
                for (int i3 = 0; i3 < arrayList.size(); i3++) {
                    StatusBarIconView statusBarIconView2 = (StatusBarIconView) arrayList.get(i3);
                    if (statusBarIconView2.getSourceIcon().sameAs(statusBarIconView.getSourceIcon()) && statusBarIconView2.getNotification().getGroupKey().equals(groupKey)) {
                        if (z7) {
                            z7 = false;
                            break;
                        }
                        z7 = true;
                    }
                }
                if (z7) {
                    ArrayList<StatusBarIcon> arrayList3 = arrayMap.get(groupKey);
                    if (arrayList3 == null) {
                        arrayList3 = new ArrayList<>();
                        arrayMap.put(groupKey, arrayList3);
                    }
                    arrayList3.add(statusBarIconView.getStatusBarIcon());
                }
                arrayList2.add(statusBarIconView);
            }
        }
        ArrayList arrayList4 = new ArrayList();
        for (String str : arrayMap.keySet()) {
            if (arrayMap.get(str).size() != 1) {
                arrayList4.add(str);
            }
        }
        arrayMap.removeAll(arrayList4);
        notificationIconContainer.setReplacingIcons(arrayMap);
        int size = arrayList2.size();
        for (int i4 = 0; i4 < size; i4++) {
            notificationIconContainer.removeView((View) arrayList2.get(i4));
        }
        ViewGroup.LayoutParams layoutParamsGenerateIconLayoutParams = generateIconLayoutParams();
        for (int i5 = 0; i5 < arrayList.size(); i5++) {
            StatusBarIconView statusBarIconView3 = (StatusBarIconView) arrayList.get(i5);
            notificationIconContainer.removeTransientView(statusBarIconView3);
            if (statusBarIconView3.getParent() == null) {
                if (z3) {
                    statusBarIconView3.setOnDismissListener(this.mUpdateStatusBarIcons);
                }
                notificationIconContainer.addView(statusBarIconView3, i5, layoutParamsGenerateIconLayoutParams);
            } else {
                statusBarIconView3.updateDrawable();
            }
        }
        notificationIconContainer.setChangingViewPositions(true);
        int childCount = notificationIconContainer.getChildCount();
        for (int i6 = 0; i6 < childCount; i6++) {
            View childAt3 = notificationIconContainer.getChildAt(i6);
            if (ColorOSFeatureOption.isColorOSStyle()) {
                int i7 = arrayList.size() == childCount + (-1) ? i6 - 1 : i6;
                if (i7 != -1 && childAt3 != (view = (StatusBarIconView) arrayList.get(i7))) {
                    notificationIconContainer.removeView(view);
                    notificationIconContainer.addView(view, i7);
                }
            } else {
                View view2 = (StatusBarIconView) arrayList.get(i6);
                if (childAt3 != view2) {
                    notificationIconContainer.removeView(view2);
                    notificationIconContainer.addView(view2, i6);
                }
            }
        }
        notificationIconContainer.setChangingViewPositions(false);
        notificationIconContainer.setReplacingIcons(null);
    }

    private void applyNotificationIconsTint() {
        for (int i = 0; i < this.mNotificationIcons.getChildCount(); i++) {
            final StatusBarIconView statusBarIconView = (StatusBarIconView) this.mNotificationIcons.getChildAt(i);
            if (statusBarIconView.getWidth() != 0) {
                updateTintForIcon(statusBarIconView, this.mIconTint);
            } else {
                statusBarIconView.executeOnLayout(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NotificationIconAreaController$LHvVP8ZKDxtcx6Sj3gf4ttey2ho
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$applyNotificationIconsTint$3$NotificationIconAreaController(statusBarIconView);
                    }
                });
            }
        }
        for (int i2 = 0; i2 < this.mCenteredIcon.getChildCount(); i2++) {
            final StatusBarIconView statusBarIconView2 = (StatusBarIconView) this.mCenteredIcon.getChildAt(i2);
            if (statusBarIconView2.getWidth() != 0) {
                updateTintForIcon(statusBarIconView2, this.mCenteredIconTint);
            } else {
                statusBarIconView2.executeOnLayout(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$NotificationIconAreaController$kEHcYKNlJqRNuom7zI__dD3YiUQ
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$applyNotificationIconsTint$4$NotificationIconAreaController(statusBarIconView2);
                    }
                });
            }
        }
    }

    public /* synthetic */ void lambda$applyNotificationIconsTint$3$NotificationIconAreaController(StatusBarIconView statusBarIconView) {
        updateTintForIcon(statusBarIconView, this.mIconTint);
    }

    public /* synthetic */ void lambda$applyNotificationIconsTint$4$NotificationIconAreaController(StatusBarIconView statusBarIconView) {
        updateTintForIcon(statusBarIconView, this.mCenteredIconTint);
    }

    private void updateTintForIcon(StatusBarIconView statusBarIconView, int i) {
        statusBarIconView.setStaticDrawableColor((!Boolean.TRUE.equals(statusBarIconView.getTag(R.id.icon_is_pre_L)) && !ColorOSFeatureOption.isColorOSStyle()) || Utils.isCTSVersion() || NotificationUtils.isGrayscale(statusBarIconView, this.mContrastColorUtil) ? DarkIconDispatcher.getTint(this.mTintArea, statusBarIconView, i) : 0);
        statusBarIconView.setDecorColor(i);
    }

    public void setDark(boolean z) {
        this.mNotificationIcons.setDark(z, false, 0L);
        this.mShelfIcons.setDark(z, false, 0L);
        this.mCenteredIcon.setDark(z, false, 0L);
    }

    public void showIconCentered(NotificationEntry notificationEntry) {
        StatusBarIconView statusBarIconView = notificationEntry == null ? null : notificationEntry.centeredIcon;
        if (Objects.equals(this.mCenteredIconView, statusBarIconView)) {
            return;
        }
        this.mCenteredIconView = statusBarIconView;
        updateNotificationIcons();
    }

    public void showIconIsolated(StatusBarIconView statusBarIconView, boolean z) {
        this.mNotificationIcons.showIconIsolated(statusBarIconView, z);
    }

    public void setIsolatedIconLocation(Rect rect, boolean z) {
        this.mNotificationIcons.setIsolatedIconLocation(rect, z);
    }

    @Override // com.android.systemui.plugins.statusbar.StatusBarStateController.StateListener
    public void onDozeAmountChanged(float f, float f2) {
        this.mDarkAmount = f;
        boolean z = this.mDarkAmount == 1.0f;
        if (this.mFullyDark != z) {
            this.mFullyDark = z;
            updateShelfIcons();
        }
    }
}
