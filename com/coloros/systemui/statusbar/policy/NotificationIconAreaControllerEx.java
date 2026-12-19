package com.coloros.systemui.statusbar.policy;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.collection.ArrayMap;
import com.android.internal.statusbar.StatusBarIcon;
import com.android.systemui.R;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.statusbar.NotificationMediaManager;
import com.android.systemui.statusbar.StatusBarIconView;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.android.systemui.statusbar.notification.row.ExpandableNotificationRow;
import com.android.systemui.statusbar.phone.NotificationIconAreaController;
import com.android.systemui.statusbar.phone.NotificationIconContainer;
import com.android.systemui.statusbar.phone.StatusBar;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.observer.ChildrenModeObserver;
import com.coloros.systemui.common.observer.IObserverListener;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.helper.NotificationCenterHelper;
import com.coloros.systemui.statusbar.observer.NotificationPromptModeObserver;
import com.coloros.systemui.statusbar.utils.StatusBarSettingsValueProxy;
import com.coloros.systemui.statusbar.widget.ColorNotificationStatusBarIconView;
import com.coloros.systemui.statusbar.widget.NotificationBadgeView;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationIconAreaControllerEx extends NotificationIconAreaController {
    private static final String TAG = "NotificationIconAreaCtlEx";
    private IObserverListener mChildModeListener;
    private Context mContext;
    private boolean mIsChildrenMode;
    private boolean mIsHeadsUpMode;
    private int mLastNotificationShowMode;
    private ArrayList<StatusBarIconView> mLastToShow;
    private NotificationBadgeView mNotificationBadgeView;
    private NotificationPromptModeObserver mNotificationPromptModeObserver;
    private int mNotificationShowMode;

    public /* synthetic */ void lambda$new$0$NotificationIconAreaControllerEx(boolean z) {
        updateStatusBarIconByChildrenMode(ChildrenModeObserver.getInstance().isChildrenMode());
    }

    public NotificationIconAreaControllerEx(Context context, StatusBar statusBar, StatusBarStateController statusBarStateController, NotificationMediaManager notificationMediaManager) {
        super(context, statusBar, statusBarStateController, notificationMediaManager);
        this.mLastNotificationShowMode = -1;
        this.mLastToShow = new ArrayList<>();
        this.mNotificationPromptModeObserver = new NotificationPromptModeObserver() { // from class: com.coloros.systemui.statusbar.policy.NotificationIconAreaControllerEx.1
            @Override // com.coloros.systemui.common.observer.AbstractObserver
            protected void onChange(boolean z) {
                super.onChange(z);
                NotificationIconAreaControllerEx notificationIconAreaControllerEx = NotificationIconAreaControllerEx.this;
                notificationIconAreaControllerEx.mNotificationShowMode = StatusBarSettingsValueProxy.getNotificationPromptModeState(notificationIconAreaControllerEx.mContext);
                LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "onChange---setting change mNotificationShowMode = " + NotificationIconAreaControllerEx.this.mNotificationShowMode);
                NotificationIconAreaControllerEx.this.updateStatusBarIcons();
            }
        };
        this.mChildModeListener = new IObserverListener() { // from class: com.coloros.systemui.statusbar.policy.-$$Lambda$NotificationIconAreaControllerEx$ReH1a1HnXouGoLoe7nwAs58qhXM
            @Override // com.coloros.systemui.common.observer.IObserverListener
            public final void onChange(boolean z) {
                this.f$0.lambda$new$0$NotificationIconAreaControllerEx(z);
            }
        };
        this.mContext = context;
        if (this.mNotificationIconArea != null) {
            this.mNotificationBadgeView = (NotificationBadgeView) this.mNotificationIconArea.findViewById(R.id.notification_num_view);
        }
        this.mNotificationPromptModeObserver.registerForUserSwitch(this.mContext, false);
        this.mNotificationShowMode = StatusBarSettingsValueProxy.getNotificationPromptModeState(this.mContext);
        this.mIsChildrenMode = ChildrenModeObserver.getInstance().isChildrenMode();
        ChildrenModeObserver.getInstance().addListener(this.mChildModeListener);
        updateStatusBarIcons();
    }

    @Override // com.coloros.systemui.statusbar.phone.INotificationIconAreaControllerEx
    public void setNotificationBadgeViewVisible(boolean z) {
        this.mIsHeadsUpMode = z;
        updateStatusBarIcons();
    }

    public void updateStatusBarIconByChildrenMode(boolean z) {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateStatusBarIconByChildrenMode :" + z);
        this.mIsChildrenMode = z;
        updateStatusBarIcons();
    }

    @Override // com.android.systemui.statusbar.phone.NotificationIconAreaController
    public void updateNotificationIcons() {
        updateStatusBarIcons();
        super.updateNotificationIcons();
    }

    @Override // com.android.systemui.statusbar.phone.NotificationIconAreaController
    public void updateStatusBarIcons() {
        updateIconsForLayout(new Function() { // from class: com.coloros.systemui.statusbar.policy.-$$Lambda$NotificationIconAreaControllerEx$R-2VkWq87fLXIwQyxEtHePSXf-g
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return ((NotificationEntry) obj).icon;
            }
        }, this.mNotificationIcons, false, this.mShowLowPriority, true, true, false, true);
    }

    private void updateIconsForLayout(Function<NotificationEntry, StatusBarIconView> function, NotificationIconContainer notificationIconContainer, boolean z, boolean z2, boolean z3, boolean z4, boolean z5, boolean z6) {
        int i;
        int i2;
        int i3;
        StatusBarIconView statusBarIconViewApply;
        ArrayList arrayList = new ArrayList(this.mNotificationScrollLayout.getChildCount());
        ArrayList arrayList2 = new ArrayList(this.mNotificationScrollLayout.getChildCount());
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateIconsForLayout : mNotificationShowMode = " + this.mNotificationShowMode + ",mIsChildrenMode = " + this.mIsChildrenMode + ",mLastNotificationShowMode = " + this.mLastNotificationShowMode + ",notificationLayoutCount = " + this.mNotificationScrollLayout.getChildCount());
        if (2 == this.mNotificationShowMode || this.mIsChildrenMode || this.mIsHeadsUpMode || FeatureOption.isVersionSellMode()) {
            notificationIconContainer.setVisibility(8);
            NotificationBadgeView notificationBadgeView = this.mNotificationBadgeView;
            if (notificationBadgeView != null) {
                notificationBadgeView.setVisibility(8);
            }
            this.mLastNotificationShowMode = 2;
            return;
        }
        int i4 = 0;
        int size = 0;
        int i5 = 0;
        while (i5 < this.mNotificationScrollLayout.getChildCount()) {
            View childAt = this.mNotificationScrollLayout.getChildAt(i5);
            if (childAt instanceof ExpandableNotificationRow) {
                ExpandableNotificationRow expandableNotificationRow = (ExpandableNotificationRow) childAt;
                NotificationEntry entry = expandableNotificationRow.getEntry();
                i = size;
                i2 = i5;
                i3 = i4;
                if (shouldShowNotificationIcon(entry, z, z2, z3, z4, z5, z6) && (statusBarIconViewApply = function.apply(entry)) != null) {
                    statusBarIconViewApply.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    String str = statusBarIconViewApply.getStatusBarIcon().pkg;
                    if (!arrayList2.contains(str)) {
                        arrayList2.add(str);
                        arrayList.add(statusBarIconViewApply);
                    }
                    if (expandableNotificationRow.isSummaryWithChildren()) {
                        List<ExpandableNotificationRow> notificationChildren = expandableNotificationRow.getNotificationChildren();
                        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "cntChildren = " + notificationChildren.size() + ", notificationNum = " + i);
                        size = i + notificationChildren.size();
                    } else {
                        size = i + 1;
                    }
                }
                i5 = i2 + 1;
                i4 = i3;
            } else {
                i = size;
                i2 = i5;
                i3 = i4;
            }
            size = i;
            i5 = i2 + 1;
            i4 = i3;
        }
        int i6 = size;
        int i7 = i4;
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateIconsForLayout: toShow.size = " + arrayList.size() + "mLastToShow.size = " + this.mLastToShow.size() + ",notificationsNum = " + i6 + ",hostLayout.childCOund= " + notificationIconContainer.getChildCount() + ",hostLayout.visible = " + notificationIconContainer.getVisibility());
        if (1 == this.mNotificationShowMode) {
            if (this.mNotificationBadgeView == null) {
                this.mNotificationBadgeView = new NotificationBadgeView(this.mContext);
            }
            if (i6 < 1) {
                this.mNotificationBadgeView.setVisibility(8);
                return;
            }
            this.mNotificationBadgeView.setText(i6);
            this.mNotificationBadgeView.setVisibility(i7);
            notificationIconContainer.setVisibility(8);
            this.mLastNotificationShowMode = this.mNotificationShowMode;
            this.mNotificationBadgeView.saveTextNum(i6);
            this.mNotificationBadgeView.getCurrentLocale();
            return;
        }
        int i8 = this.mLastNotificationShowMode;
        if (2 == i8 || 1 == i8) {
            notificationIconContainer.setVisibility(i7);
            this.mNotificationBadgeView.setVisibility(8);
        }
        this.mLastNotificationShowMode = this.mNotificationShowMode;
        boolean zCheckNeedFreshIcon = checkNeedFreshIcon(arrayList);
        if (!zCheckNeedFreshIcon) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "isNeedFreshIcon =" + zCheckNeedFreshIcon + ",updateIconsForLayout, the same as last time, return");
            return;
        }
        ArrayMap<String, ArrayList<StatusBarIcon>> arrayMap = new ArrayMap<>();
        ArrayList arrayList3 = new ArrayList();
        int i9 = i7;
        while (i9 < notificationIconContainer.getChildCount()) {
            View childAt2 = notificationIconContainer.getChildAt(i9);
            if ((childAt2 instanceof StatusBarIconView) && !arrayList.contains(childAt2)) {
                StatusBarIconView statusBarIconView = (StatusBarIconView) childAt2;
                String groupKey = statusBarIconView.getNotification().getGroupKey();
                int i10 = i7;
                int i11 = i10;
                while (i10 < arrayList.size()) {
                    StatusBarIconView statusBarIconView2 = (StatusBarIconView) arrayList.get(i10);
                    if (statusBarIconView2.getSourceIcon().sameAs(statusBarIconView.getSourceIcon()) && statusBarIconView2.getNotification().getGroupKey().equals(groupKey)) {
                        if (i11 != 0) {
                            i11 = 0;
                            break;
                        }
                        i11 = 1;
                    }
                    i10++;
                }
                if (i11 != 0) {
                    ArrayList<StatusBarIcon> arrayList4 = arrayMap.get(groupKey);
                    if (arrayList4 == null) {
                        arrayList4 = new ArrayList<>();
                        arrayMap.put(groupKey, arrayList4);
                    }
                    arrayList4.add(statusBarIconView.getStatusBarIcon());
                }
                arrayList3.add(statusBarIconView);
            }
            i9++;
            i7 = 0;
        }
        ArrayList arrayList5 = new ArrayList();
        for (String str2 : arrayMap.keySet()) {
            if (arrayMap.get(str2).size() != 1) {
                arrayList5.add(str2);
            }
        }
        arrayMap.removeAll(arrayList5);
        notificationIconContainer.setReplacingIcons(arrayMap);
        int size2 = arrayList3.size();
        for (int i12 = 0; i12 < size2; i12++) {
            notificationIconContainer.removeView((View) arrayList3.get(i12));
        }
        ArrayList arrayList6 = new ArrayList();
        ViewGroup.LayoutParams layoutParamsGenerateIconLayoutParams = generateIconLayoutParams();
        int i13 = 0;
        for (int i14 = 0; i14 < arrayList.size(); i14++) {
            StatusBarIconView statusBarIconView3 = (StatusBarIconView) arrayList.get(i14);
            notificationIconContainer.removeTransientView(statusBarIconView3);
            if (statusBarIconView3.getParent() == null) {
                if (z3) {
                    statusBarIconView3.setOnDismissListener(this.mUpdateStatusBarIcons);
                }
                if (!((NotificationCenterHelper) NotificationCenterManager.getInstance().getHelper(NotificationCenterHelper.class)).shouldStowed(statusBarIconView3.getNotification())) {
                    notificationIconContainer.addView(statusBarIconView3, i13, layoutParamsGenerateIconLayoutParams);
                    i13++;
                } else {
                    LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateIconsForLayout hostLayout do not add stowed " + statusBarIconView3.toString());
                    arrayList6.add(statusBarIconView3);
                }
            } else {
                statusBarIconView3.updateDrawable();
            }
        }
        int size3 = arrayList6.size();
        for (int i15 = 0; i15 < size3; i15++) {
            arrayList.remove(arrayList6.get(i15));
        }
        this.mLastToShow.clear();
        this.mLastToShow.addAll(arrayList);
        notificationIconContainer.setChangingViewPositions(true);
        int childCount = notificationIconContainer.getChildCount();
        for (int i16 = 0; i16 < childCount; i16++) {
            View childAt3 = notificationIconContainer.getChildAt(i16);
            View view = (StatusBarIconView) arrayList.get(i16);
            if (childAt3 != view) {
                if (notificationIconContainer.indexOfChild(view) != -1) {
                    notificationIconContainer.removeView(view);
                    notificationIconContainer.addView(view, i16);
                } else {
                    LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateIconsForLayout (hostLayout.indexOfChild==-1)");
                }
            }
        }
        notificationIconContainer.setChangingViewPositions(false);
        notificationIconContainer.setReplacingIcons(null);
    }

    @Override // com.coloros.systemui.statusbar.phone.INotificationIconAreaControllerEx
    public int getNotificationShowMode() {
        return this.mNotificationShowMode;
    }

    public boolean checkNeedFreshIcon(List<StatusBarIconView> list) {
        if (list != null) {
            if (list.size() == 0 && this.mLastToShow.size() == 0) {
                return false;
            }
            if (this.mNotificationShowMode == 0 && list.size() > 0 && this.mLastToShow.size() == list.size()) {
                for (int i = 0; i < Math.min(list.size(), 4); i++) {
                    if (!list.get(i).equalIcons(this.mLastToShow.get(i).getStatusBarIcon().icon, list.get(i).getStatusBarIcon().icon)) {
                        return true;
                    }
                    if (list.get(i) instanceof ColorNotificationStatusBarIconView) {
                        ColorNotificationStatusBarIconView colorNotificationStatusBarIconView = (ColorNotificationStatusBarIconView) list.get(i);
                        if (colorNotificationStatusBarIconView.mIsIconChanged && colorNotificationStatusBarIconView.mLastNightMode != colorNotificationStatusBarIconView.mNightMode) {
                            colorNotificationStatusBarIconView.mIsIconChanged = false;
                            colorNotificationStatusBarIconView.mLastNightMode = colorNotificationStatusBarIconView.mNightMode;
                            return true;
                        }
                    }
                }
                return false;
            }
        }
        return true;
    }
}
