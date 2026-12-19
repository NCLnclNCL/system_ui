package com.android.systemui.statusbar.notification.row;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.TimeInterpolator;
import android.app.INotificationManager;
import android.app.NotificationChannel;
import android.app.NotificationChannelGroup;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.metrics.LogMaker;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;
import android.service.notification.StatusBarNotification;
import android.text.TextUtils;
import android.transition.ChangeBounds;
import android.transition.Fade;
import android.transition.TransitionManager;
import android.transition.TransitionSet;
import android.util.AttributeSet;
import android.util.Log;
import android.util.Property;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityEvent;
import android.widget.ImageView;
import android.widget.TextView;
import com.android.internal.annotations.VisibleForTesting;
import com.android.internal.logging.MetricsLogger;
import com.android.systemui.Dependency;
import com.android.systemui.Interpolators;
import com.android.systemui.R;
import com.android.systemui.statusbar.notification.VisualStabilityManager;
import com.android.systemui.statusbar.notification.logging.NotificationCounters;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.base.NotificationCountersBase;
import com.coloros.systemui.notification.base.NotificationInfoBase;
import com.coloros.systemui.notification.util.NotificationUtil;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.HashMap;
import java.util.List;
import java.util.Set;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationInfo extends NotificationInfoBase implements NotificationGuts.GutsContent {
    public static final int ACTION_ALERT = 5;
    static final int ACTION_BLOCK = 3;
    public static final int ACTION_DELIVER_SILENTLY = 4;
    public static final int ACTION_NONE = 0;
    static final int ACTION_TOGGLE_SILENT = 2;
    static final int ACTION_UNDO = 1;
    private static final int BEHAVIOR_ALERTING = 0;
    private static final int BEHAVIOR_SILENT = 1;
    private static final String TAG = "InfoGuts";
    private String SPLITER;
    private String mAppName;
    private OnAppSettingsClickListener mAppSettingsClickListener;
    private int mAppUid;
    private ChannelEditorDialogController mChannelEditorDialogController;
    private String mChannelImportanceKey;
    private CheckSaveListener mCheckSaveListener;
    private Integer mChosenImportance;
    private int mCurrentImportance;
    private String mDelegatePkg;
    public String mExitReason;
    private AnimatorSet mExpandAnimation;
    private NotificationGuts mGutsContainer;
    private INotificationManager mINotificationManager;
    private boolean mIsDeviceProvisioned;
    private boolean mIsForBlockingHelper;
    private boolean mIsNonblockable;
    private boolean mIsSingleDefaultChannel;
    private MetricsLogger mMetricsLogger;
    private int mNumUniqueChannelsInRow;
    private View.OnClickListener mOnAlert;
    private View.OnClickListener mOnDeliverSilently;
    private View.OnClickListener mOnDismissSettings;
    private View.OnClickListener mOnKeepShowing;
    private OnSettingsClickListener mOnSettingsClickListener;
    private View.OnClickListener mOnSilent;
    private View.OnClickListener mOnUndo;
    private String mPackageName;
    private Drawable mPkgIcon;
    private PackageManager mPm;
    private boolean mPresentingChannelEditorDialog;
    private boolean mPressedApply;
    private TextView mPriorityDescriptionView;
    private StatusBarNotification mSbn;
    private TextView mSilentDescriptionView;
    private NotificationChannel mSingleNotificationChannel;
    private int mStartingChannelImportance;
    private Set<NotificationChannel> mUniqueChannelsInRow;
    private VisualStabilityManager mVisualStabilityManager;
    private boolean mWasShownHighPriority;

    @Retention(RetentionPolicy.SOURCE)
    private @interface AlertingBehavior {
    }

    public interface CheckSaveListener {
        void checkSave(Runnable runnable, StatusBarNotification statusBarNotification);
    }

    public @interface NotificationInfoAction {
    }

    public interface OnAppSettingsClickListener {
        void onClick(View view, Intent intent);
    }

    public interface OnSettingsClickListener {
        void onClick(View view, NotificationChannel notificationChannel, int i);
    }

    @Override // com.android.systemui.statusbar.notification.row.NotificationGuts.GutsContent
    public View getContentView() {
        return this;
    }

    public /* synthetic */ void lambda$new$0$NotificationInfo(View view) {
        this.mExitReason = NotificationCounters.BLOCKING_HELPER_KEEP_SHOWING;
        this.mChosenImportance = 3;
        applyAlertingBehavior(0, true);
    }

    public /* synthetic */ void lambda$new$1$NotificationInfo(View view) {
        this.mExitReason = NotificationCounters.BLOCKING_HELPER_DELIVER_SILENTLY;
        this.mChosenImportance = 2;
        applyAlertingBehavior(1, true);
    }

    public /* synthetic */ void lambda$new$2$NotificationInfo(View view) {
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "mOnDismissSettings--apply click");
        this.mPressedApply = true;
        closeControls(view, true);
    }

    public /* synthetic */ void lambda$new$3$NotificationInfo(View view) {
        this.mExitReason = NotificationCounters.BLOCKING_HELPER_KEEP_SHOWING;
        closeControls(view, true);
        this.mMetricsLogger.write(getLogMaker().setCategory(1621).setType(4).setSubtype(5));
    }

    public /* synthetic */ void lambda$new$4$NotificationInfo(View view) {
        handleSaveImportance(4, 5);
    }

    private void handleSaveImportance(final int i, final int i2) {
        Runnable runnable = new Runnable() { // from class: com.android.systemui.statusbar.notification.row.-$$Lambda$NotificationInfo$VsGw7yinvO7eM-lSnQkbAlXJJig
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$handleSaveImportance$5$NotificationInfo(i, i2);
            }
        };
        CheckSaveListener checkSaveListener = this.mCheckSaveListener;
        if (checkSaveListener != null) {
            checkSaveListener.checkSave(runnable, this.mSbn);
        } else {
            runnable.run();
        }
    }

    public /* synthetic */ void lambda$handleSaveImportance$5$NotificationInfo(int i, int i2) {
        saveImportanceAndExitReason(i);
        if (this.mIsForBlockingHelper) {
            swapContent(i, true);
            this.mMetricsLogger.write(getLogMaker().setCategory(1621).setType(4).setSubtype(i2));
        }
    }

    public /* synthetic */ void lambda$new$6$NotificationInfo(View view) {
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "mOnUndo--undo button click");
        this.mExitReason = NotificationCounters.BLOCKING_HELPER_DISMISSED;
        if (this.mIsForBlockingHelper) {
            logBlockingHelperCounter(NotificationCounters.BLOCKING_HELPER_UNDO);
            this.mMetricsLogger.write(getLogMaker().setCategory(1621).setType(5).setSubtype(7));
        } else {
            this.mMetricsLogger.write(importanceChangeLogMaker().setType(5));
        }
        saveImportanceAndExitReason(1);
        swapContent(1, true);
    }

    public NotificationInfo(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mPresentingChannelEditorDialog = false;
        this.SPLITER = "---";
        this.mExitReason = NotificationCounters.BLOCKING_HELPER_DISMISSED;
        this.mOnAlert = new View.OnClickListener() { // from class: com.android.systemui.statusbar.notification.row.-$$Lambda$NotificationInfo$-lxdNUTZhRsTq1qLdFuCftTaKsI
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$new$0$NotificationInfo(view);
            }
        };
        this.mOnSilent = new View.OnClickListener() { // from class: com.android.systemui.statusbar.notification.row.-$$Lambda$NotificationInfo$x1Q8n0IIdzsrzqhyaxjftYvWg5M
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$new$1$NotificationInfo(view);
            }
        };
        this.mOnDismissSettings = new View.OnClickListener() { // from class: com.android.systemui.statusbar.notification.row.-$$Lambda$NotificationInfo$p3qjyEUB89vA_NRs8XRVogtSM4k
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$new$2$NotificationInfo(view);
            }
        };
        this.mOnKeepShowing = new View.OnClickListener() { // from class: com.android.systemui.statusbar.notification.row.-$$Lambda$NotificationInfo$j11VBERw7GgslLu77BlqWodFHxk
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$new$3$NotificationInfo(view);
            }
        };
        this.mOnDeliverSilently = new View.OnClickListener() { // from class: com.android.systemui.statusbar.notification.row.-$$Lambda$NotificationInfo$QY1Am5dutJVQ0eHq5s0Z3dSQLu8
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$new$4$NotificationInfo(view);
            }
        };
        this.mOnUndo = new View.OnClickListener() { // from class: com.android.systemui.statusbar.notification.row.-$$Lambda$NotificationInfo$kcLdDg1SWpjkhvCX9FbMHOcKdX8
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$new$6$NotificationInfo(view);
            }
        };
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mPriorityDescriptionView = (TextView) findViewById(R.id.alert_summary);
        this.mSilentDescriptionView = (TextView) findViewById(R.id.silence_summary);
    }

    @VisibleForTesting
    void bindNotification(PackageManager packageManager, INotificationManager iNotificationManager, VisualStabilityManager visualStabilityManager, String str, NotificationChannel notificationChannel, Set<NotificationChannel> set, StatusBarNotification statusBarNotification, CheckSaveListener checkSaveListener, OnSettingsClickListener onSettingsClickListener, OnAppSettingsClickListener onAppSettingsClickListener, boolean z, boolean z2, int i, boolean z3) throws RemoteException {
        bindNotification(packageManager, iNotificationManager, visualStabilityManager, str, notificationChannel, set, statusBarNotification, checkSaveListener, onSettingsClickListener, onAppSettingsClickListener, z, z2, false, i, z3);
    }

    public void bindNotification(PackageManager packageManager, INotificationManager iNotificationManager, VisualStabilityManager visualStabilityManager, String str, NotificationChannel notificationChannel, Set<NotificationChannel> set, StatusBarNotification statusBarNotification, CheckSaveListener checkSaveListener, OnSettingsClickListener onSettingsClickListener, OnAppSettingsClickListener onAppSettingsClickListener, boolean z, boolean z2, boolean z3, int i, boolean z4) throws RemoteException {
        this.mINotificationManager = iNotificationManager;
        this.mMetricsLogger = (MetricsLogger) Dependency.get(MetricsLogger.class);
        this.mVisualStabilityManager = visualStabilityManager;
        this.mChannelEditorDialogController = (ChannelEditorDialogController) Dependency.get(ChannelEditorDialogController.class);
        this.mPackageName = str;
        this.mUniqueChannelsInRow = set;
        this.mNumUniqueChannelsInRow = set.size();
        this.mSbn = statusBarNotification;
        this.mPm = packageManager;
        this.mAppSettingsClickListener = onAppSettingsClickListener;
        this.mAppName = this.mPackageName;
        this.mCheckSaveListener = checkSaveListener;
        this.mOnSettingsClickListener = onSettingsClickListener;
        this.mSingleNotificationChannel = notificationChannel;
        Integer numValueOf = Integer.valueOf(this.mSingleNotificationChannel.getImportance());
        this.mChosenImportance = numValueOf;
        this.mStartingChannelImportance = numValueOf.intValue();
        this.mWasShownHighPriority = z4;
        this.mIsNonblockable = z2;
        this.mIsForBlockingHelper = z3;
        this.mAppUid = this.mSbn.getUid();
        this.mDelegatePkg = this.mSbn.getOpPkg();
        this.mIsDeviceProvisioned = z;
        this.mChannelImportanceKey = this.mPackageName + this.SPLITER + this.mAppUid + this.SPLITER + this.mSingleNotificationChannel.getId();
        boolean z5 = false;
        int numNotificationChannelsForPackage = this.mINotificationManager.getNumNotificationChannelsForPackage(str, this.mAppUid, false);
        int i2 = this.mNumUniqueChannelsInRow;
        if (i2 == 0) {
            throw new IllegalArgumentException("bindNotification requires at least one channel");
        }
        if (i2 == 1 && this.mSingleNotificationChannel.getId().equals("miscellaneous") && numNotificationChannelsForPackage == 1) {
            z5 = true;
        }
        this.mIsSingleDefaultChannel = z5;
        bindHeader();
        bindChannelDetails();
        if (this.mIsForBlockingHelper) {
            bindBlockingHelper();
        } else if (ColorOSFeatureOption.isColorOSStyle()) {
            bindInlineControlsCustom(this.mIsNonblockable, this.mNumUniqueChannelsInRow, this.mOnDismissSettings, this.mOnUndo, this.mSbn, this.mWasShownHighPriority, this);
        } else {
            bindInlineControls();
        }
        this.mMetricsLogger.write(notificationControlsLogMaker());
    }

    private void bindBlockingHelper() {
        findViewById(R.id.inline_controls).setVisibility(8);
        if (ColorOSFeatureOption.isColorOSStyle()) {
            findViewById(R.id.inline_controls_custom).setVisibility(8);
        }
        findViewById(R.id.blocking_helper).setVisibility(0);
        findViewById(R.id.undo).setOnClickListener(this.mOnUndo);
        View viewFindViewById = findViewById(R.id.blocking_helper_turn_off_notifications);
        viewFindViewById.setOnClickListener(getSettingsOnClickListener());
        viewFindViewById.setVisibility(viewFindViewById.hasOnClickListeners() ? 0 : 8);
        ((TextView) findViewById(R.id.keep_showing)).setOnClickListener(this.mOnKeepShowing);
        findViewById(R.id.deliver_silently).setOnClickListener(this.mOnDeliverSilently);
    }

    private void bindInlineControls() {
        findViewById(R.id.inline_controls).setVisibility(0);
        int i = 8;
        findViewById(R.id.blocking_helper).setVisibility(8);
        if (ColorOSFeatureOption.isColorOSStyle()) {
            findViewById(R.id.inline_controls_custom).setVisibility(8);
        }
        if (this.mIsNonblockable) {
            findViewById(R.id.non_configurable_text).setVisibility(0);
            findViewById(R.id.non_configurable_multichannel_text).setVisibility(8);
            findViewById(R.id.interruptiveness_settings).setVisibility(8);
            ((TextView) findViewById(R.id.done)).setText(R.string.inline_done_button);
            findViewById(R.id.turn_off_notifications).setVisibility(8);
        } else if (this.mNumUniqueChannelsInRow > 1) {
            findViewById(R.id.non_configurable_text).setVisibility(8);
            findViewById(R.id.interruptiveness_settings).setVisibility(8);
            findViewById(R.id.non_configurable_multichannel_text).setVisibility(0);
        } else {
            findViewById(R.id.non_configurable_text).setVisibility(8);
            findViewById(R.id.non_configurable_multichannel_text).setVisibility(8);
            findViewById(R.id.interruptiveness_settings).setVisibility(0);
        }
        View viewFindViewById = findViewById(R.id.turn_off_notifications);
        viewFindViewById.setOnClickListener(getTurnOffNotificationsClickListener());
        if (viewFindViewById.hasOnClickListeners() && !this.mIsNonblockable) {
            i = 0;
        }
        viewFindViewById.setVisibility(i);
        findViewById(R.id.done).setOnClickListener(this.mOnDismissSettings);
        View viewFindViewById2 = findViewById(R.id.silence);
        View viewFindViewById3 = findViewById(R.id.alert);
        viewFindViewById2.setOnClickListener(this.mOnSilent);
        viewFindViewById3.setOnClickListener(this.mOnAlert);
        applyAlertingBehavior(!this.mWasShownHighPriority ? 1 : 0, false);
    }

    private void bindHeader() {
        this.mPkgIcon = null;
        try {
            ApplicationInfo applicationInfo = this.mPm.getApplicationInfo(this.mPackageName, 795136);
            if (applicationInfo != null) {
                if (ColorOSFeatureOption.isColorOSStyle()) {
                    this.mAppName = NotificationUtil.loadHeaderAppName(this.mSbn, this.mPm, applicationInfo);
                    this.mPkgIcon = NotificationUtil.loadHeaderNotificationIcon(this.mSbn, this.mPm, this.mContext, applicationInfo);
                } else {
                    this.mAppName = String.valueOf(this.mPm.getApplicationLabel(applicationInfo));
                    this.mPkgIcon = this.mPm.getApplicationIcon(applicationInfo);
                }
            }
        } catch (PackageManager.NameNotFoundException unused) {
            this.mPkgIcon = this.mPm.getDefaultActivityIcon();
        }
        if (ColorOSFeatureOption.isColorOSStyle()) {
            Drawable drawable = this.mPkgIcon;
            if (drawable instanceof BitmapDrawable) {
                ((ImageView) findViewById(R.id.pkgicon)).setImageBitmap(((BitmapDrawable) drawable).getBitmap());
            } else {
                ((ImageView) findViewById(R.id.pkgicon)).setImageDrawable(this.mPkgIcon);
            }
            ((TextView) findViewById(R.id.pkgname)).setText(this.mAppName);
            adjustHeadAlign((TextView) findViewById(R.id.pkgname), (ImageView) findViewById(R.id.pkgicon));
        } else {
            ((ImageView) findViewById(R.id.pkgicon)).setImageDrawable(this.mPkgIcon);
        }
        bindDelegate();
        View viewFindViewById = findViewById(R.id.app_settings);
        final Intent appSettingsIntent = getAppSettingsIntent(this.mPm, this.mPackageName, this.mSingleNotificationChannel, this.mSbn.getId(), this.mSbn.getTag());
        if (appSettingsIntent != null && !TextUtils.isEmpty(this.mSbn.getNotification().getSettingsText())) {
            viewFindViewById.setVisibility(0);
            viewFindViewById.setOnClickListener(new View.OnClickListener() { // from class: com.android.systemui.statusbar.notification.row.-$$Lambda$NotificationInfo$tDyIQiSMKPJwexxQ_nMHuNF9Llk
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    this.f$0.lambda$bindHeader$7$NotificationInfo(appSettingsIntent, view);
                }
            });
        } else {
            viewFindViewById.setVisibility(8);
        }
        View viewFindViewById2 = findViewById(R.id.info);
        viewFindViewById2.setOnClickListener(getSettingsOnClickListener());
        viewFindViewById2.setVisibility(viewFindViewById2.hasOnClickListeners() ? 0 : 8);
    }

    public /* synthetic */ void lambda$bindHeader$7$NotificationInfo(Intent intent, View view) {
        this.mAppSettingsClickListener.onClick(view, intent);
    }

    @Override // com.coloros.systemui.notification.base.NotificationInfoBase
    public View.OnClickListener getSettingsOnClickListener() {
        final int i = this.mAppUid;
        if (i < 0 || this.mOnSettingsClickListener == null || !this.mIsDeviceProvisioned) {
            return null;
        }
        return new View.OnClickListener() { // from class: com.android.systemui.statusbar.notification.row.-$$Lambda$NotificationInfo$0-pyRe_YAFdEij18HwbLfjxZpe4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$getSettingsOnClickListener$8$NotificationInfo(i, view);
            }
        };
    }

    public /* synthetic */ void lambda$getSettingsOnClickListener$8$NotificationInfo(int i, View view) {
        logBlockingHelperCounter(NotificationCounters.BLOCKING_HELPER_NOTIF_SETTINGS);
        this.mOnSettingsClickListener.onClick(view, this.mNumUniqueChannelsInRow > 1 ? null : this.mSingleNotificationChannel, i);
    }

    private View.OnClickListener getTurnOffNotificationsClickListener() {
        return new View.OnClickListener() { // from class: com.android.systemui.statusbar.notification.row.-$$Lambda$NotificationInfo$lHPMwwhdR5jQxtA0fAOND0eRPUs
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$getTurnOffNotificationsClickListener$10$NotificationInfo(view);
            }
        };
    }

    public /* synthetic */ void lambda$getTurnOffNotificationsClickListener$10$NotificationInfo(View view) {
        ChannelEditorDialogController channelEditorDialogController;
        if (this.mPresentingChannelEditorDialog || (channelEditorDialogController = this.mChannelEditorDialogController) == null) {
            return;
        }
        this.mPresentingChannelEditorDialog = true;
        channelEditorDialogController.prepareDialogForApp(this.mAppName, this.mPackageName, this.mAppUid, this.mUniqueChannelsInRow, this.mPkgIcon, this.mOnSettingsClickListener);
        this.mChannelEditorDialogController.setOnFinishListener(new OnChannelEditorDialogFinishedListener() { // from class: com.android.systemui.statusbar.notification.row.-$$Lambda$NotificationInfo$fo5YlwE51RKvEaYVJm46h5cJuGw
            @Override // com.android.systemui.statusbar.notification.row.OnChannelEditorDialogFinishedListener
            public final void onChannelEditorDialogFinished() {
                this.f$0.lambda$null$9$NotificationInfo();
            }
        });
        this.mChannelEditorDialogController.show();
    }

    public /* synthetic */ void lambda$null$9$NotificationInfo() {
        this.mPresentingChannelEditorDialog = false;
        closeControls(this, false);
    }

    private void bindChannelDetails() throws RemoteException {
        bindName();
        if (ColorOSFeatureOption.isColorOSStyle()) {
            bindGroupCustom();
        } else {
            bindGroup();
        }
    }

    private void bindName() {
        TextView textView = (TextView) findViewById(R.id.channel_name);
        if (this.mIsSingleDefaultChannel || this.mNumUniqueChannelsInRow > 1) {
            textView.setVisibility(8);
        } else {
            textView.setText(this.mSingleNotificationChannel.getName());
        }
    }

    private void bindDelegate() {
        TextView textView = (TextView) findViewById(R.id.delegate_name);
        TextView textView2 = (TextView) findViewById(R.id.pkg_divider);
        if (!TextUtils.equals(this.mPackageName, this.mDelegatePkg)) {
            textView.setVisibility(0);
            textView2.setVisibility(0);
        } else {
            textView.setVisibility(8);
            textView2.setVisibility(8);
        }
    }

    private void bindGroup() throws RemoteException {
        NotificationChannelGroup notificationChannelGroupForPackage;
        NotificationChannel notificationChannel = this.mSingleNotificationChannel;
        CharSequence name = (notificationChannel == null || notificationChannel.getGroup() == null || (notificationChannelGroupForPackage = this.mINotificationManager.getNotificationChannelGroupForPackage(this.mSingleNotificationChannel.getGroup(), this.mPackageName, this.mAppUid)) == null) ? null : notificationChannelGroupForPackage.getName();
        TextView textView = (TextView) findViewById(R.id.group_name);
        if (name != null) {
            textView.setText(name);
            textView.setVisibility(0);
        } else {
            textView.setVisibility(8);
        }
    }

    @VisibleForTesting
    void logBlockingHelperCounter(String str) {
        if (this.mIsForBlockingHelper) {
            this.mMetricsLogger.count(str, 1);
        }
    }

    private void saveImportance() {
        if (this.mIsNonblockable && this.mExitReason == NotificationCounters.BLOCKING_HELPER_STOP_NOTIFICATIONS) {
            return;
        }
        if (this.mChosenImportance == null) {
            this.mChosenImportance = Integer.valueOf(this.mStartingChannelImportance);
        }
        updateImportance();
    }

    private void updateImportance() {
        if (this.mChosenImportance != null) {
            this.mMetricsLogger.write(importanceChangeLogMaker());
            int iIntValue = this.mChosenImportance.intValue();
            if (!ColorOSFeatureOption.isColorOSStyle() && this.mStartingChannelImportance != -1000 && ((this.mWasShownHighPriority && this.mChosenImportance.intValue() >= 3) || (!this.mWasShownHighPriority && this.mChosenImportance.intValue() < 3))) {
                iIntValue = this.mStartingChannelImportance;
            }
            new Handler((Looper) Dependency.get(Dependency.BG_LOOPER)).post(new UpdateImportanceRunnable(this.mINotificationManager, this.mPackageName, this.mAppUid, this.mNumUniqueChannelsInRow == 1 ? this.mSingleNotificationChannel : null, this.mStartingChannelImportance, iIntValue));
            this.mVisualStabilityManager.temporarilyAllowReordering();
        }
    }

    private void applyAlertingBehavior(int i, boolean z) {
        if (z) {
            TransitionSet transitionSet = new TransitionSet();
            transitionSet.setOrdering(0);
            transitionSet.addTransition(new Fade(2)).addTransition(new ChangeBounds()).addTransition(new Fade(1).setStartDelay(150L).setDuration(200L).setInterpolator(Interpolators.FAST_OUT_SLOW_IN));
            transitionSet.setDuration(350L);
            transitionSet.setInterpolator((TimeInterpolator) Interpolators.FAST_OUT_SLOW_IN);
            TransitionManager.beginDelayedTransition(this, transitionSet);
        }
        final View viewFindViewById = findViewById(R.id.alert);
        final View viewFindViewById2 = findViewById(R.id.silence);
        if (i == 0) {
            this.mPriorityDescriptionView.setVisibility(0);
            this.mSilentDescriptionView.setVisibility(8);
            post(new Runnable() { // from class: com.android.systemui.statusbar.notification.row.-$$Lambda$NotificationInfo$z1_znMHrt0xHowqdvbrSsphINf0
                @Override // java.lang.Runnable
                public final void run() {
                    NotificationInfo.lambda$applyAlertingBehavior$11(viewFindViewById, viewFindViewById2);
                }
            });
        } else if (i == 1) {
            this.mSilentDescriptionView.setVisibility(0);
            this.mPriorityDescriptionView.setVisibility(8);
            post(new Runnable() { // from class: com.android.systemui.statusbar.notification.row.-$$Lambda$NotificationInfo$JpCUeqH4NTR-eIw4dQ3BiR4iSog
                @Override // java.lang.Runnable
                public final void run() {
                    NotificationInfo.lambda$applyAlertingBehavior$12(viewFindViewById, viewFindViewById2);
                }
            });
        } else {
            throw new IllegalArgumentException("Unrecognized alerting behavior: " + i);
        }
        ((TextView) findViewById(R.id.done)).setText(this.mWasShownHighPriority != (i == 0) ? R.string.inline_ok_button : R.string.inline_done_button);
    }

    static /* synthetic */ void lambda$applyAlertingBehavior$11(View view, View view2) {
        view.setSelected(true);
        view2.setSelected(false);
    }

    static /* synthetic */ void lambda$applyAlertingBehavior$12(View view, View view2) {
        view.setSelected(false);
        view2.setSelected(true);
    }

    private void saveImportanceAndExitReason(@NotificationInfoAction int i) {
        if (i == 1) {
            this.mChosenImportance = Integer.valueOf(this.mStartingChannelImportance);
            return;
        }
        if (i == 4) {
            this.mExitReason = NotificationCounters.BLOCKING_HELPER_DELIVER_SILENTLY;
            this.mChosenImportance = Integer.valueOf(this.mWasShownHighPriority ? 2 : this.mStartingChannelImportance);
            this.mCurrentImportance = this.mSingleNotificationChannel.getImportance();
            NotificationCenterManager.getInstance().getSaveChannelImportanceMap().put(this.mChannelImportanceKey, Integer.valueOf(this.mCurrentImportance));
            return;
        }
        if (i == 5) {
            this.mExitReason = NotificationCounters.BLOCKING_HELPER_TOGGLE_SILENT;
            this.mChosenImportance = Integer.valueOf(queryPreviousImportanceIfExist(this.mChannelImportanceKey));
        } else if (i == 6) {
            this.mExitReason = NotificationCounters.BLOCKING_HELPER_STOP_NOTIFICATIONS;
            this.mChosenImportance = 0;
        } else {
            if (i == 7) {
                this.mExitReason = NotificationCountersBase.BLOCKING_HELPER_NOTIF_SORT;
                this.mChosenImportance = Integer.valueOf(this.mStartingChannelImportance);
                return;
            }
            throw new IllegalArgumentException();
        }
    }

    private int queryPreviousImportanceIfExist(String str) {
        if (TextUtils.isEmpty(str)) {
            return 3;
        }
        HashMap<String, Integer> saveChannelImportanceMap = NotificationCenterManager.getInstance().getSaveChannelImportanceMap();
        if (saveChannelImportanceMap.isEmpty()) {
            return 3;
        }
        Integer num = saveChannelImportanceMap.get(str);
        if (num != null) {
            saveChannelImportanceMap.remove(str);
        }
        if (num == null) {
            return 3;
        }
        return num.intValue();
    }

    @Override // com.coloros.systemui.notification.base.NotificationInfoBase
    public void swapContent(@NotificationInfoAction int i, boolean z) {
        final View viewFindViewById;
        AnimatorSet animatorSet = this.mExpandAnimation;
        if (animatorSet != null) {
            animatorSet.cancel();
        }
        if (!ColorOSFeatureOption.isColorOSStyle() || this.mIsForBlockingHelper) {
            viewFindViewById = findViewById(R.id.blocking_helper);
        } else {
            viewFindViewById = findViewById(R.id.inline_controls_custom);
        }
        final ViewGroup viewGroup = (ViewGroup) findViewById(R.id.confirmation);
        TextView textView = (TextView) findViewById(R.id.confirmation_text);
        saveImportanceAndExitReason(i);
        if (i != 1) {
            if (i == 4) {
                textView.setText(R.string.notification_channel_silenced);
            } else if (i == 5) {
                textView.setText(R.string.notification_channel_unsilenced);
            } else if (i == 6) {
                textView.setText(R.string.notification_channel_disabled);
            } else if (i == 7) {
                if (wasNotificationSorted(this.mSbn)) {
                    textView.setText(R.string.notification_showed);
                } else {
                    textView.setText(R.string.notification_sorted);
                }
            } else {
                throw new IllegalArgumentException();
            }
        }
        final boolean z2 = i == 1;
        viewFindViewById.setVisibility(z2 ? 0 : 8);
        findViewById(R.id.channel_info).setVisibility(z2 ? 0 : 8);
        findViewById(R.id.header).setVisibility(z2 ? 0 : 8);
        viewGroup.setVisibility(z2 ? 8 : 0);
        if (z) {
            Property property = View.ALPHA;
            float[] fArr = new float[2];
            fArr[0] = viewFindViewById.getAlpha();
            fArr[1] = z2 ? 1.0f : 0.0f;
            ObjectAnimator objectAnimatorOfFloat = ObjectAnimator.ofFloat(viewFindViewById, (Property<View, Float>) property, fArr);
            objectAnimatorOfFloat.setInterpolator(z2 ? Interpolators.ALPHA_IN : Interpolators.ALPHA_OUT);
            Property property2 = View.ALPHA;
            float[] fArr2 = new float[2];
            fArr2[0] = viewGroup.getAlpha();
            fArr2[1] = z2 ? 0.0f : 1.0f;
            ObjectAnimator objectAnimatorOfFloat2 = ObjectAnimator.ofFloat(viewGroup, (Property<ViewGroup, Float>) property2, fArr2);
            objectAnimatorOfFloat2.setInterpolator(z2 ? Interpolators.ALPHA_OUT : Interpolators.ALPHA_IN);
            this.mExpandAnimation = new AnimatorSet();
            this.mExpandAnimation.playTogether(objectAnimatorOfFloat, objectAnimatorOfFloat2);
            this.mExpandAnimation.setDuration(150L);
            this.mExpandAnimation.addListener(new AnimatorListenerAdapter() { // from class: com.android.systemui.statusbar.notification.row.NotificationInfo.1
                boolean mCancelled = false;

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationCancel(Animator animator) {
                    this.mCancelled = true;
                }

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    if (this.mCancelled) {
                        return;
                    }
                    viewFindViewById.setVisibility(z2 ? 0 : 8);
                    viewGroup.setVisibility(z2 ? 8 : 0);
                }
            });
            this.mExpandAnimation.start();
        }
        NotificationGuts notificationGuts = this.mGutsContainer;
        if (notificationGuts != null) {
            notificationGuts.resetFalsingCheck();
        }
    }

    @Override // com.android.systemui.statusbar.notification.row.NotificationGuts.GutsContent
    public void onFinishedClosing() {
        Integer num = this.mChosenImportance;
        if (num != null) {
            this.mStartingChannelImportance = num.intValue();
        }
        this.mExitReason = NotificationCounters.BLOCKING_HELPER_DISMISSED;
        resetContentVisibility(this.mIsForBlockingHelper);
        if (this.mIsForBlockingHelper) {
            bindBlockingHelper();
        } else if (ColorOSFeatureOption.isColorOSStyle()) {
            bindInlineControlsCustom(this.mIsNonblockable, this.mNumUniqueChannelsInRow, this.mOnDismissSettings, this.mOnUndo, this.mSbn, this.mWasShownHighPriority, this);
        } else {
            bindInlineControls();
        }
        this.mMetricsLogger.write(notificationControlsLogMaker().setType(2));
    }

    @Override // android.view.View
    public void onInitializeAccessibilityEvent(AccessibilityEvent accessibilityEvent) {
        super.onInitializeAccessibilityEvent(accessibilityEvent);
        if (this.mGutsContainer == null || accessibilityEvent.getEventType() != 32) {
            return;
        }
        if (this.mGutsContainer.isExposed()) {
            accessibilityEvent.getText().add(this.mContext.getString(R.string.notification_channel_controls_opened_accessibility, this.mAppName));
        } else {
            accessibilityEvent.getText().add(this.mContext.getString(R.string.notification_channel_controls_closed_accessibility, this.mAppName));
        }
    }

    private Intent getAppSettingsIntent(PackageManager packageManager, String str, NotificationChannel notificationChannel, int i, String str2) {
        Intent intent = new Intent("android.intent.action.MAIN").addCategory("android.intent.category.NOTIFICATION_PREFERENCES").setPackage(str);
        List<ResolveInfo> listQueryIntentActivities = packageManager.queryIntentActivities(intent, 65536);
        if (listQueryIntentActivities == null || listQueryIntentActivities.size() == 0 || listQueryIntentActivities.get(0) == null) {
            return null;
        }
        ActivityInfo activityInfo = listQueryIntentActivities.get(0).activityInfo;
        intent.setClassName(activityInfo.packageName, activityInfo.name);
        if (notificationChannel != null) {
            intent.putExtra("android.intent.extra.CHANNEL_ID", notificationChannel.getId());
        }
        intent.putExtra("android.intent.extra.NOTIFICATION_ID", i);
        intent.putExtra("android.intent.extra.NOTIFICATION_TAG", str2);
        return intent;
    }

    @VisibleForTesting
    void closeControls(View view, boolean z) {
        int[] iArr = new int[2];
        int[] iArr2 = new int[2];
        this.mGutsContainer.getLocationOnScreen(iArr);
        view.getLocationOnScreen(iArr2);
        int width = view.getWidth() / 2;
        int height = view.getHeight() / 2;
        this.mGutsContainer.closeControls((iArr2[0] - iArr[0]) + width, (iArr2[1] - iArr[1]) + height, z, false);
    }

    @Override // com.android.systemui.statusbar.notification.row.NotificationGuts.GutsContent
    public void setGutsParent(NotificationGuts notificationGuts) {
        this.mGutsContainer = notificationGuts;
    }

    @Override // com.android.systemui.statusbar.notification.row.NotificationGuts.GutsContent
    public boolean willBeRemoved() {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            return hasImportanceChanged(this.mSingleNotificationChannel, this.mStartingChannelImportance, this.mChosenImportance);
        }
        return false;
    }

    @Override // com.android.systemui.statusbar.notification.row.NotificationGuts.GutsContent
    public boolean shouldBeSaved() {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            return this.mPressedApply || hasImportanceChanged(this.mSingleNotificationChannel, this.mStartingChannelImportance, this.mChosenImportance);
        }
        return this.mPressedApply;
    }

    @Override // com.android.systemui.statusbar.notification.row.NotificationGuts.GutsContent
    public boolean handleCloseControls(boolean z, boolean z2) {
        ChannelEditorDialogController channelEditorDialogController;
        if (this.mPresentingChannelEditorDialog && (channelEditorDialogController = this.mChannelEditorDialogController) != null) {
            this.mPresentingChannelEditorDialog = false;
            channelEditorDialogController.setOnFinishListener(null);
            this.mChannelEditorDialogController.close();
        }
        if (z) {
            saveImportance();
        }
        if (this.mExitReason == NotificationCountersBase.BLOCKING_HELPER_NOTIF_SORT) {
            toggleStowState(this.mSbn);
        }
        logBlockingHelperCounter(this.mExitReason);
        return false;
    }

    @Override // com.android.systemui.statusbar.notification.row.NotificationGuts.GutsContent
    public int getActualHeight() {
        return getHeight();
    }

    @VisibleForTesting
    public boolean isAnimating() {
        AnimatorSet animatorSet = this.mExpandAnimation;
        return animatorSet != null && animatorSet.isRunning();
    }

    private static class UpdateImportanceRunnable implements Runnable {
        private final int mAppUid;
        private final NotificationChannel mChannelToUpdate;
        private final int mCurrentImportance;
        private final INotificationManager mINotificationManager;
        private final int mNewImportance;
        private final String mPackageName;

        public UpdateImportanceRunnable(INotificationManager iNotificationManager, String str, int i, NotificationChannel notificationChannel, int i2, int i3) {
            this.mINotificationManager = iNotificationManager;
            this.mPackageName = str;
            this.mAppUid = i;
            this.mChannelToUpdate = notificationChannel;
            this.mCurrentImportance = i2;
            this.mNewImportance = i3;
        }

        @Override // java.lang.Runnable
        public void run() {
            try {
                if (this.mChannelToUpdate != null && !this.mChannelToUpdate.isDeleted()) {
                    this.mChannelToUpdate.setImportance(this.mNewImportance);
                    this.mChannelToUpdate.lockFields(4);
                    this.mINotificationManager.updateNotificationChannelForPackage(this.mPackageName, this.mAppUid, this.mChannelToUpdate);
                } else {
                    this.mINotificationManager.setNotificationsEnabledWithImportanceLockForPackage(this.mPackageName, this.mAppUid, this.mNewImportance >= this.mCurrentImportance);
                }
            } catch (RemoteException e) {
                Log.e(NotificationInfo.TAG, "Unable to update notification importance", e);
            }
        }
    }

    private LogMaker getLogMaker() {
        StatusBarNotification statusBarNotification = this.mSbn;
        return statusBarNotification == null ? new LogMaker(1621) : statusBarNotification.getLogMaker().setCategory(1621);
    }

    private LogMaker importanceChangeLogMaker() {
        Integer num = this.mChosenImportance;
        return getLogMaker().setCategory(291).setType(4).setSubtype(Integer.valueOf(num != null ? num.intValue() : this.mStartingChannelImportance).intValue() - this.mStartingChannelImportance);
    }

    private LogMaker notificationControlsLogMaker() {
        return getLogMaker().setCategory(204).setType(1).setSubtype(this.mIsForBlockingHelper ? 1 : 0);
    }
}
