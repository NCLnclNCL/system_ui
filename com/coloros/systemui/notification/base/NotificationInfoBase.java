package com.coloros.systemui.notification.base;

import android.app.NotificationChannel;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Handler;
import android.os.Looper;
import android.service.notification.StatusBarNotification;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.statusbar.notification.NotificationEntryManager;
import com.android.systemui.statusbar.notification.VisualStabilityManager;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.android.systemui.statusbar.notification.logging.NotificationCounters;
import com.android.systemui.statusbar.notification.row.NotificationInfo;
import com.android.systemui.statusbar.phone.HeadsUpManagerPhone;
import com.android.systemui.statusbar.policy.HeadsUpManager;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.helper.NotificationCenterHelper;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationInfoBase extends LinearLayout {
    protected static final int ACTION_SORT = 7;
    protected static final int ACTION_STOP = 6;
    private static final float FONT_SCALE_LARGE = 1.35f;
    private static final String TAG = "NotificationInfoBase";
    protected final NotificationEntryManager mEntryManager;

    public View.OnClickListener getSettingsOnClickListener() {
        return null;
    }

    public void swapContent(@NotificationInfo.NotificationInfoAction int i, boolean z) {
    }

    public NotificationInfoBase(Context context, @Nullable AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mEntryManager = (NotificationEntryManager) Dependency.get(NotificationEntryManager.class);
    }

    protected void bindInlineControlsCustom(boolean z, int i, View.OnClickListener onClickListener, View.OnClickListener onClickListener2, final StatusBarNotification statusBarNotification, final boolean z2, final NotificationInfo notificationInfo) {
        int i2 = 8;
        findViewById(R.id.inline_controls).setVisibility(8);
        findViewById(R.id.blocking_helper).setVisibility(8);
        findViewById(R.id.inline_controls_custom).setVisibility(0);
        boolean zIsOppoVersionExp = FeatureOption.isOppoVersionExp();
        findViewById(R.id.bottom_buttons_exp_custom).setVisibility(zIsOppoVersionExp ? 0 : 8);
        findViewById(R.id.bottom_buttons_custom).setVisibility(zIsOppoVersionExp ? 8 : 0);
        int i3 = R.id.turn_off_notifications_exp_custom;
        if (z) {
            findViewById(R.id.non_configurable_text_custom).setVisibility(0);
            findViewById(R.id.non_configurable_multichannel_text_custom).setVisibility(8);
            findViewById(zIsOppoVersionExp ? R.id.turn_off_notifications_exp_custom : R.id.turn_off_notifications_custom).setVisibility(8);
            findViewById(zIsOppoVersionExp ? R.id.deliver_silent_exp_custom : R.id.sort_custom).setVisibility(8);
        } else if (i > 1) {
            findViewById(R.id.non_configurable_text_custom).setVisibility(8);
            findViewById(R.id.non_configurable_multichannel_text_custom).setVisibility(0);
            findViewById(zIsOppoVersionExp ? R.id.deliver_silent_exp_custom : R.id.sort_custom).setVisibility(8);
        } else {
            findViewById(R.id.non_configurable_text_custom).setVisibility(0);
            ((TextView) findViewById(R.id.non_configurable_text_custom)).setText(R.string.inline_keep_showing_app);
            findViewById(R.id.non_configurable_multichannel_text_custom).setVisibility(8);
        }
        if (!zIsOppoVersionExp) {
            i3 = R.id.turn_off_notifications_custom;
        }
        View viewFindViewById = findViewById(i3);
        ((TextView) viewFindViewById).setText(R.string.inline_cancel_notifications);
        viewFindViewById.setOnClickListener(i > 1 ? getSettingsOnClickListener() : new View.OnClickListener() { // from class: com.coloros.systemui.notification.base.-$$Lambda$NotificationInfoBase$wR907-_2vrL_27hSDuQSiyT2G3g
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$bindInlineControlsCustom$0$NotificationInfoBase(statusBarNotification, notificationInfo, view);
            }
        });
        if (viewFindViewById.hasOnClickListeners() && !z) {
            i2 = 0;
        }
        viewFindViewById.setVisibility(i2);
        if (zIsOppoVersionExp) {
            View viewFindViewById2 = findViewById(R.id.deliver_silent_exp_custom);
            viewFindViewById2.setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.notification.base.-$$Lambda$NotificationInfoBase$O7KWrfKJXjLTfvmLr721zczNHpQ
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    this.f$0.lambda$bindInlineControlsCustom$1$NotificationInfoBase(z2, statusBarNotification, notificationInfo, view);
                }
            });
            if (z2) {
                ((TextView) viewFindViewById2).setText(R.string.notification_silence_title);
            } else {
                ((TextView) viewFindViewById2).setText(R.string.notification_alert_title);
            }
        } else {
            View viewFindViewById3 = findViewById(R.id.sort_custom);
            viewFindViewById3.setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.notification.base.-$$Lambda$NotificationInfoBase$C0Wy5LxbuEJ-DhCRawHT0IA3Ij4
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    this.f$0.lambda$bindInlineControlsCustom$2$NotificationInfoBase(statusBarNotification, notificationInfo, view);
                }
            });
            if (wasNotificationSorted(statusBarNotification)) {
                ((TextView) viewFindViewById3).setText(R.string.inline_show_notify_button);
            } else {
                ((TextView) viewFindViewById3).setText(R.string.inline_sort_notify_button);
            }
        }
        View viewFindViewById4 = findViewById(zIsOppoVersionExp ? R.id.done_exp_custom : R.id.done_custom);
        ((TextView) viewFindViewById4).setText(R.string.inline_keep_show_button);
        viewFindViewById4.setOnClickListener(onClickListener);
        findViewById(R.id.undo).setOnClickListener(onClickListener2);
        adjustActionTextSize();
    }

    public /* synthetic */ void lambda$bindInlineControlsCustom$0$NotificationInfoBase(StatusBarNotification statusBarNotification, NotificationInfo notificationInfo, View view) {
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, "NotificationInfoBase", "bindInlineControlsCustom--turnOffButton click--mSbn.getNotification().extras: " + statusBarNotification.getNotification().extras);
        notificationInfo.mExitReason = NotificationCounters.BLOCKING_HELPER_STOP_NOTIFICATIONS;
        swapContent(6, true);
    }

    public /* synthetic */ void lambda$bindInlineControlsCustom$1$NotificationInfoBase(boolean z, StatusBarNotification statusBarNotification, NotificationInfo notificationInfo, View view) {
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, "NotificationInfoBase", "bindInlineControlsCustom--deliverSilent click--mWasShownHighPriority: " + z + "--mSbn.getNotification().extras: " + statusBarNotification.getNotification().extras);
        if (z) {
            notificationInfo.mExitReason = NotificationCounters.BLOCKING_HELPER_DELIVER_SILENTLY;
            swapContent(4, true);
        } else {
            notificationInfo.mExitReason = NotificationCounters.BLOCKING_HELPER_KEEP_SHOWING;
            swapContent(5, true);
        }
    }

    public /* synthetic */ void lambda$bindInlineControlsCustom$2$NotificationInfoBase(StatusBarNotification statusBarNotification, NotificationInfo notificationInfo, View view) {
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, "NotificationInfoBase", "bindInlineControlsCustom--sortButton click--mSbn.getNotification().extras: " + statusBarNotification.getNotification().extras);
        if (!NotificationCenterManager.getInstance().hasSetNotificationAssistant()) {
            NotificationCenterManager.getInstance().setCustomNotificationAssistant();
        }
        notificationInfo.mExitReason = NotificationCountersBase.BLOCKING_HELPER_NOTIF_SORT;
        swapContent(7, true);
    }

    private void adjustActionTextSize() {
        TextView[] actionButtons = getActionButtons();
        float fontScale = NotificationCenterManager.getInstance().getFontScale();
        if (fontScale > FONT_SCALE_LARGE) {
            float dimensionPixelSize = (getResources().getDimensionPixelSize(R.dimen.notification_action_text_size) / fontScale) * FONT_SCALE_LARGE;
            for (TextView textView : actionButtons) {
                textView.setTextSize(0, dimensionPixelSize);
            }
        }
        post(new Runnable() { // from class: com.coloros.systemui.notification.base.-$$Lambda$NotificationInfoBase$T36w_ERrfEG-7ycvP-xKt-FQlew
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$adjustActionTextSize$3$NotificationInfoBase();
            }
        });
    }

    public /* synthetic */ void lambda$adjustActionTextSize$3$NotificationInfoBase() {
        adjustActionWidth(false);
    }

    private void adjustActionWidth(boolean z) {
        ViewGroup viewGroup;
        int i = 0;
        if (z) {
            TextView[] actionButtons = getActionButtons();
            int length = actionButtons.length;
            while (i < length) {
                TextView textView = actionButtons[i];
                LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) textView.getLayoutParams();
                layoutParams.width = -2;
                textView.setLayoutParams(layoutParams);
                i++;
            }
            post(new Runnable() { // from class: com.coloros.systemui.notification.base.-$$Lambda$NotificationInfoBase$5yCsUuuS_vXz4X_kE6XfR-c1mJc
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$adjustActionWidth$4$NotificationInfoBase();
                }
            });
            return;
        }
        if (FeatureOption.isOppoVersionExp()) {
            viewGroup = (ViewGroup) findViewById(R.id.bottom_buttons_exp_custom);
        } else {
            viewGroup = (ViewGroup) findViewById(R.id.bottom_buttons_custom);
        }
        TextView[] actionButtons2 = getActionButtons();
        int width = viewGroup.getWidth();
        int width2 = 0;
        for (TextView textView2 : actionButtons2) {
            width2 += textView2.getWidth();
        }
        if (width2 > width) {
            int length2 = actionButtons2.length;
            while (i < length2) {
                TextView textView3 = actionButtons2[i];
                LinearLayout.LayoutParams layoutParams2 = (LinearLayout.LayoutParams) textView3.getLayoutParams();
                layoutParams2.width = width / actionButtons2.length;
                textView3.setLayoutParams(layoutParams2);
                i++;
            }
        }
    }

    public /* synthetic */ void lambda$adjustActionWidth$4$NotificationInfoBase() {
        adjustActionWidth(false);
    }

    private TextView[] getActionButtons() {
        int[] iArr = FeatureOption.isOppoVersionExp() ? new int[]{R.id.turn_off_notifications_exp_custom, R.id.deliver_silent_exp_custom, R.id.done_exp_custom} : new int[]{R.id.turn_off_notifications_custom, R.id.sort_custom, R.id.done_custom};
        TextView[] textViewArr = new TextView[iArr.length];
        for (int i = 0; i < iArr.length; i++) {
            textViewArr[i] = (TextView) findViewById(iArr[i]);
        }
        return textViewArr;
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        post(new Runnable() { // from class: com.coloros.systemui.notification.base.-$$Lambda$NotificationInfoBase$cj8wo7cG1hVgEpNSpWdoFeEmPeg
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onConfigurationChanged$5$NotificationInfoBase();
            }
        });
    }

    public /* synthetic */ void lambda$onConfigurationChanged$5$NotificationInfoBase() {
        adjustActionWidth(true);
        adjustHeadAlign((TextView) findViewById(R.id.pkgname), (ImageView) findViewById(R.id.pkgicon));
    }

    protected void adjustHeadAlign(final TextView textView, final ImageView imageView) {
        textView.post(new Runnable() { // from class: com.coloros.systemui.notification.base.-$$Lambda$NotificationInfoBase$2266A2YlBmJzsyyx_S8Avp1RrMM
            @Override // java.lang.Runnable
            public final void run() {
                NotificationInfoBase.lambda$adjustHeadAlign$6(textView, imageView);
            }
        });
    }

    static /* synthetic */ void lambda$adjustHeadAlign$6(TextView textView, ImageView imageView) {
        int height = textView.getHeight();
        int height2 = imageView.getHeight();
        if (height > height2) {
            int i = (height - height2) / 2;
            RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) imageView.getLayoutParams();
            layoutParams.topMargin = i;
            imageView.setLayoutParams(layoutParams);
        }
    }

    protected void bindGroupCustom() {
        ((TextView) findViewById(R.id.group_name)).setVisibility(8);
    }

    protected boolean hasImportanceChanged(NotificationChannel notificationChannel, int i, Integer num) {
        return (notificationChannel == null || i == num.intValue()) ? false : true;
    }

    protected boolean wasNotificationSorted(StatusBarNotification statusBarNotification) {
        NotificationCenterHelper notificationCenterHelper = (NotificationCenterHelper) NotificationCenterManager.getInstance().getHelper(NotificationCenterHelper.class);
        if (statusBarNotification != null) {
            return notificationCenterHelper.shouldStowed(statusBarNotification);
        }
        return false;
    }

    protected void resetContentVisibility(boolean z) {
        View viewFindViewById;
        if (z) {
            viewFindViewById = findViewById(R.id.blocking_helper);
        } else {
            viewFindViewById = findViewById(R.id.inline_controls_custom);
        }
        viewFindViewById.setVisibility(0);
        viewFindViewById.setAlpha(1.0f);
        findViewById(R.id.channel_info).setVisibility(0);
        findViewById(R.id.header).setVisibility(0);
        findViewById(R.id.confirmation).setVisibility(8);
        findViewById(R.id.confirmation).setAlpha(1.0f);
    }

    public void toggleStowState(final StatusBarNotification statusBarNotification) {
        Handler handler = new Handler((Looper) Dependency.get(Dependency.BG_LOOPER));
        if (statusBarNotification != null) {
            handler.post(new Runnable() { // from class: com.coloros.systemui.notification.base.-$$Lambda$NotificationInfoBase$Gp_o9BcCqbyu2wKQjbVu76F0XJE
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$toggleStowState$8$NotificationInfoBase(statusBarNotification);
                }
            });
        }
    }

    public /* synthetic */ void lambda$toggleStowState$8$NotificationInfoBase(StatusBarNotification statusBarNotification) {
        final NotificationCenterHelper notificationCenterHelper = (NotificationCenterHelper) NotificationCenterManager.getInstance().getHelper(NotificationCenterHelper.class);
        int i = notificationCenterHelper.shouldStowed(statusBarNotification) ? 1 : -1;
        notificationCenterHelper.setStowOption(statusBarNotification, i);
        NotificationEntryManager notificationEntryManager = this.mEntryManager;
        if (notificationEntryManager != null) {
            final List<NotificationEntry> listUpdateEntryStowState = notificationEntryManager.getNotificationData().updateEntryStowState(statusBarNotification, i, notificationCenterHelper.isSmallApp(statusBarNotification));
            Handler handler = (Handler) Dependency.get(Dependency.MAIN_HANDLER);
            if (handler != null) {
                handler.post(new Runnable() { // from class: com.coloros.systemui.notification.base.-$$Lambda$NotificationInfoBase$78ddw2_lE6QrI28jGZMMGWNZ74g
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$null$7$NotificationInfoBase(notificationCenterHelper, listUpdateEntryStowState);
                    }
                });
            }
        }
    }

    public /* synthetic */ void lambda$null$7$NotificationInfoBase(NotificationCenterHelper notificationCenterHelper, List list) {
        if (notificationCenterHelper.isShowingStow()) {
            notificationCenterHelper.setShowingStow(false);
        }
        HeadsUpManager headsUpManager = NotificationCenterManager.getInstance().getHeadsUpManager();
        if (headsUpManager instanceof HeadsUpManagerPhone) {
            ((HeadsUpManagerPhone) headsUpManager).removeAlertEntry((List<NotificationEntry>) list);
        }
        VisualStabilityManager visualStabilityManager = (VisualStabilityManager) Dependency.get(VisualStabilityManager.class);
        if (visualStabilityManager != null && !visualStabilityManager.isReorderingAllowed()) {
            visualStabilityManager.setReorderingAllowed(true);
            this.mEntryManager.updateNotifications();
            visualStabilityManager.setReorderingAllowed(false);
            return;
        }
        this.mEntryManager.updateNotifications();
    }
}
