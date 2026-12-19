package com.android.systemui.statusbar.notification.collection;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.Person;
import android.content.Context;
import android.graphics.drawable.Icon;
import android.os.Bundle;
import android.os.Parcelable;
import android.os.SystemClock;
import android.service.notification.NotificationListenerService;
import android.service.notification.SnoozeCriterion;
import android.service.notification.StatusBarNotification;
import android.text.TextUtils;
import android.util.ArraySet;
import android.widget.ImageView;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import com.android.internal.annotations.VisibleForTesting;
import com.android.internal.statusbar.StatusBarIcon;
import com.android.internal.util.ArrayUtils;
import com.android.internal.util.ContrastColorUtil;
import com.android.systemui.R;
import com.android.systemui.statusbar.InflationTask;
import com.android.systemui.statusbar.StatusBarIconView;
import com.android.systemui.statusbar.notification.InflationException;
import com.android.systemui.statusbar.notification.row.ExpandableNotificationRow;
import com.android.systemui.statusbar.notification.row.NotificationGuts;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.base.ColorBaseNotificationEntry;
import com.coloros.systemui.notification.helper.HeadsUpHelper;
import com.coloros.systemui.statusbar.widget.ColorNotificationStatusBarIconView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/* JADX INFO: loaded from: classes2.dex */
public final class NotificationEntry extends ColorBaseNotificationEntry {
    private static final int COLOR_INVALID = 1;
    private static final long INITIALIZATION_DELAY = 400;
    private static final long LAUNCH_COOLDOWN = 2000;
    private static final long NOT_LAUNCHED_YET = -2000;
    private static final long REMOTE_INPUT_COOLDOWN = 500;
    public boolean ambient;
    public boolean autoRedacted;
    public boolean canBubble;
    public StatusBarIconView centeredIcon;
    public NotificationChannel channel;
    public EditedSuggestionInfo editedSuggestionInfo;
    public StatusBarIconView expandedIcon;
    private boolean hasSentReply;
    public CharSequence headsUpStatusBarText;
    public CharSequence headsUpStatusBarTextPublic;
    public StatusBarIconView icon;
    public int importance;
    private long initializationTime;
    private boolean interruption;
    public final String key;
    public long lastAudiblyAlertedMs;
    private long lastFullScreenIntentLaunchTime;
    public long lastRemoteInputSent;
    public ArraySet<Integer> mActiveAppOps;
    private int mCachedContrastColor;
    private int mCachedContrastColorIsFor;
    private Throwable mDebugThrowable;
    private boolean mHighPriority;
    public Boolean mIsSystemNotification;
    private boolean mIsTopBucket;
    private InflationTask mRunningTask;
    private boolean mShowInShadeWhenBubble;
    private boolean mUserDismissedBubble;
    public boolean noisy;
    public StatusBarNotification notification;
    private NotificationEntry parent;
    public CharSequence remoteInputText;
    public CharSequence remoteInputTextWhenReset;
    private ExpandableNotificationRow row;
    public List<SnoozeCriterion> snoozeCriteria;

    @VisibleForTesting
    public int suppressedVisualEffects;
    public boolean suspended;
    public List<Notification.Action> systemGeneratedSmartActions;
    public CharSequence[] systemGeneratedSmartReplies;
    public int targetSdk;
    public int userSentiment;

    public NotificationEntry(StatusBarNotification statusBarNotification) {
        this(statusBarNotification, null);
    }

    public NotificationEntry(StatusBarNotification statusBarNotification, @Nullable NotificationListenerService.Ranking ranking) {
        super(statusBarNotification, ranking);
        this.lastFullScreenIntentLaunchTime = NOT_LAUNCHED_YET;
        this.userSentiment = 0;
        this.systemGeneratedSmartActions = Collections.emptyList();
        this.systemGeneratedSmartReplies = new CharSequence[0];
        this.mCachedContrastColor = 1;
        this.mCachedContrastColorIsFor = 1;
        this.mRunningTask = null;
        this.lastRemoteInputSent = NOT_LAUNCHED_YET;
        this.mActiveAppOps = new ArraySet<>(3);
        this.initializationTime = -1L;
        this.key = statusBarNotification.getKey();
        this.notification = statusBarNotification;
        if (ranking != null) {
            populateFromRanking(ranking);
        }
    }

    public void populateFromRanking(NotificationListenerService.Ranking ranking) {
        this.channel = ranking.getChannel();
        this.lastAudiblyAlertedMs = ranking.getLastAudiblyAlertedMillis();
        this.importance = ranking.getImportance();
        if (ColorOSFeatureOption.isColorOSStyle()) {
            HeadsUpHelper headsUpHelper = (HeadsUpHelper) NotificationCenterManager.getInstance().getHelper(HeadsUpHelper.class);
            if (headsUpHelper.isSmallApp(this.notification)) {
                this.importance = headsUpHelper.getImportanceOfSmallApp(this.notification, this.importance);
            }
        }
        this.ambient = ranking.isAmbient();
        this.snoozeCriteria = ranking.getSnoozeCriteria();
        this.userSentiment = ranking.getUserSentiment();
        this.systemGeneratedSmartActions = ranking.getSmartActions() == null ? Collections.emptyList() : ranking.getSmartActions();
        this.systemGeneratedSmartReplies = ranking.getSmartReplies() == null ? new CharSequence[0] : (CharSequence[]) ranking.getSmartReplies().toArray(new CharSequence[0]);
        this.suppressedVisualEffects = ranking.getSuppressedVisualEffects();
        this.suspended = ranking.isSuspended();
        this.canBubble = ranking.canBubble();
    }

    public void setInterruption() {
        this.interruption = true;
    }

    public boolean hasInterrupted() {
        return this.interruption;
    }

    public boolean isHighPriority() {
        return this.mHighPriority;
    }

    public void setIsHighPriority(boolean z) {
        this.mHighPriority = z;
    }

    public boolean isTopBucket() {
        return this.mIsTopBucket;
    }

    public void setIsTopBucket(boolean z) {
        this.mIsTopBucket = z;
    }

    public boolean isBubble() {
        return (this.notification.getNotification().flags & 4096) != 0;
    }

    public void setBubbleDismissed(boolean z) {
        this.mUserDismissedBubble = z;
    }

    public boolean isBubbleDismissed() {
        return this.mUserDismissedBubble;
    }

    public void setShowInShadeWhenBubble(boolean z) {
        this.mShowInShadeWhenBubble = z;
    }

    public boolean showInShadeWhenBubble() {
        return !isRowDismissed() && (!isClearable() || this.mShowInShadeWhenBubble);
    }

    public Notification.BubbleMetadata getBubbleMetadata() {
        return this.notification.getNotification().getBubbleMetadata();
    }

    public void reset() {
        ExpandableNotificationRow expandableNotificationRow = this.row;
        if (expandableNotificationRow != null) {
            expandableNotificationRow.reset();
        }
    }

    public ExpandableNotificationRow getRow() {
        return this.row;
    }

    public void setRow(ExpandableNotificationRow expandableNotificationRow) {
        this.row = expandableNotificationRow;
    }

    @Nullable
    public List<NotificationEntry> getChildren() {
        List<ExpandableNotificationRow> notificationChildren;
        ExpandableNotificationRow expandableNotificationRow = this.row;
        if (expandableNotificationRow == null || (notificationChildren = expandableNotificationRow.getNotificationChildren()) == null) {
            return null;
        }
        ArrayList arrayList = new ArrayList();
        Iterator<ExpandableNotificationRow> it = notificationChildren.iterator();
        while (it.hasNext()) {
            arrayList.add(it.next().getEntry());
        }
        return arrayList;
    }

    public void notifyFullScreenIntentLaunched() {
        setInterruption();
        this.lastFullScreenIntentLaunchTime = SystemClock.elapsedRealtime();
    }

    public boolean hasJustLaunchedFullScreenIntent() {
        return SystemClock.elapsedRealtime() < this.lastFullScreenIntentLaunchTime + LAUNCH_COOLDOWN;
    }

    public boolean hasJustSentRemoteInput() {
        return SystemClock.elapsedRealtime() < this.lastRemoteInputSent + 500;
    }

    public boolean hasFinishedInitialization() {
        return this.initializationTime == -1 || SystemClock.elapsedRealtime() > this.initializationTime + 400;
    }

    public void createIcons(Context context, StatusBarNotification statusBarNotification) throws InflationException {
        Notification notification = statusBarNotification.getNotification();
        Icon smallIcon = notification.getSmallIcon();
        if (smallIcon == null) {
            throw new InflationException("No small icon in notification from " + statusBarNotification.getPackageName());
        }
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.icon = new ColorNotificationStatusBarIconView(context, statusBarNotification.getPackageName() + "/0x" + Integer.toHexString(statusBarNotification.getId()), statusBarNotification);
        } else {
            this.icon = new StatusBarIconView(context, statusBarNotification.getPackageName() + "/0x" + Integer.toHexString(statusBarNotification.getId()), statusBarNotification);
        }
        this.icon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        this.expandedIcon = new StatusBarIconView(context, statusBarNotification.getPackageName() + "/0x" + Integer.toHexString(statusBarNotification.getId()), statusBarNotification);
        this.expandedIcon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        StatusBarIcon statusBarIcon = new StatusBarIcon(statusBarNotification.getUser(), statusBarNotification.getPackageName(), smallIcon, notification.iconLevel, notification.number, StatusBarIconView.contentDescForNotification(context, notification));
        if (!this.icon.set(statusBarIcon) || !this.expandedIcon.set(statusBarIcon)) {
            this.icon = null;
            this.expandedIcon = null;
            this.centeredIcon = null;
            throw new InflationException("Couldn't create icon: " + statusBarIcon);
        }
        this.expandedIcon.setVisibility(4);
        this.expandedIcon.setOnVisibilityChangedListener(new StatusBarIconView.OnVisibilityChangedListener() { // from class: com.android.systemui.statusbar.notification.collection.-$$Lambda$NotificationEntry$-qQWpuXv2gxu8--zPidD9i3gPVE
            @Override // com.android.systemui.statusbar.StatusBarIconView.OnVisibilityChangedListener
            public final void onVisibilityChanged(int i) {
                this.f$0.lambda$createIcons$0$NotificationEntry(i);
            }
        });
        if (this.notification.getNotification().isMediaNotification()) {
            this.centeredIcon = new StatusBarIconView(context, statusBarNotification.getPackageName() + "/0x" + Integer.toHexString(statusBarNotification.getId()), statusBarNotification);
            this.centeredIcon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            if (this.centeredIcon.set(statusBarIcon)) {
                return;
            }
            this.centeredIcon = null;
            throw new InflationException("Couldn't update centered icon: " + statusBarIcon);
        }
    }

    public /* synthetic */ void lambda$createIcons$0$NotificationEntry(int i) {
        ExpandableNotificationRow expandableNotificationRow = this.row;
        if (expandableNotificationRow != null) {
            expandableNotificationRow.setIconsVisible(i != 0);
        }
    }

    public void setIconTag(int i, Object obj) {
        StatusBarIconView statusBarIconView = this.icon;
        if (statusBarIconView != null) {
            statusBarIconView.setTag(i, obj);
            this.expandedIcon.setTag(i, obj);
        }
        StatusBarIconView statusBarIconView2 = this.centeredIcon;
        if (statusBarIconView2 != null) {
            statusBarIconView2.setTag(i, obj);
        }
    }

    public void updateIcons(Context context, StatusBarNotification statusBarNotification) throws InflationException {
        if (this.icon != null) {
            Notification notification = statusBarNotification.getNotification();
            StatusBarIcon statusBarIcon = new StatusBarIcon(this.notification.getUser(), this.notification.getPackageName(), notification.getSmallIcon(), notification.iconLevel, notification.number, StatusBarIconView.contentDescForNotification(context, notification));
            this.icon.setNotification(statusBarNotification);
            this.expandedIcon.setNotification(statusBarNotification);
            if (!this.icon.set(statusBarIcon) || !this.expandedIcon.set(statusBarIcon)) {
                throw new InflationException("Couldn't update icon: " + statusBarIcon);
            }
            StatusBarIconView statusBarIconView = this.centeredIcon;
            if (statusBarIconView != null) {
                statusBarIconView.setNotification(statusBarNotification);
                if (this.centeredIcon.set(statusBarIcon)) {
                    return;
                }
                throw new InflationException("Couldn't update centered icon: " + statusBarIcon);
            }
        }
    }

    public int getContrastedColor(Context context, boolean z, int i) {
        int i2;
        int i3 = z ? 0 : this.notification.getNotification().color;
        if (this.mCachedContrastColorIsFor == i3 && (i2 = this.mCachedContrastColor) != 1) {
            return i2;
        }
        int iResolveContrastColor = ContrastColorUtil.resolveContrastColor(context, i3, i);
        this.mCachedContrastColorIsFor = i3;
        this.mCachedContrastColor = iResolveContrastColor;
        return this.mCachedContrastColor;
    }

    public CharSequence getUpdateMessage(Context context) {
        Notification notification = this.notification.getNotification();
        Class notificationStyle = notification.getNotificationStyle();
        try {
            if (Notification.BigTextStyle.class.equals(notificationStyle)) {
                CharSequence charSequence = notification.extras.getCharSequence(NotificationCompat.EXTRA_BIG_TEXT);
                return !TextUtils.isEmpty(charSequence) ? charSequence : notification.extras.getCharSequence(NotificationCompat.EXTRA_TEXT);
            }
            if (Notification.MessagingStyle.class.equals(notificationStyle)) {
                Notification.MessagingStyle.Message messageFindLatestIncomingMessage = Notification.MessagingStyle.findLatestIncomingMessage(Notification.MessagingStyle.Message.getMessagesFromBundleArray((Parcelable[]) notification.extras.get(NotificationCompat.EXTRA_MESSAGES)));
                if (messageFindLatestIncomingMessage != null) {
                    CharSequence name = messageFindLatestIncomingMessage.getSenderPerson() != null ? messageFindLatestIncomingMessage.getSenderPerson().getName() : null;
                    if (!TextUtils.isEmpty(name)) {
                        return context.getResources().getString(R.string.notification_summary_message_format, name, messageFindLatestIncomingMessage.getText());
                    }
                    return messageFindLatestIncomingMessage.getText();
                }
            } else if (Notification.InboxStyle.class.equals(notificationStyle)) {
                CharSequence[] charSequenceArray = notification.extras.getCharSequenceArray(NotificationCompat.EXTRA_TEXT_LINES);
                if (charSequenceArray != null && charSequenceArray.length > 0) {
                    return charSequenceArray[charSequenceArray.length - 1];
                }
            } else {
                if (Notification.MediaStyle.class.equals(notificationStyle)) {
                    return null;
                }
                return notification.extras.getCharSequence(NotificationCompat.EXTRA_TEXT);
            }
            return null;
        } catch (ArrayIndexOutOfBoundsException | ClassCastException | NullPointerException e) {
            e.printStackTrace();
        }
    }

    public void abortTask() {
        InflationTask inflationTask = this.mRunningTask;
        if (inflationTask != null) {
            inflationTask.abort();
            this.mRunningTask = null;
        }
    }

    public void setInflationTask(InflationTask inflationTask) {
        InflationTask inflationTask2;
        InflationTask inflationTask3 = this.mRunningTask;
        abortTask();
        this.mRunningTask = inflationTask;
        if (inflationTask3 == null || (inflationTask2 = this.mRunningTask) == null) {
            return;
        }
        inflationTask2.supersedeTask(inflationTask3);
    }

    public void onInflationTaskFinished() {
        this.mRunningTask = null;
    }

    @VisibleForTesting
    public InflationTask getRunningTask() {
        return this.mRunningTask;
    }

    public void setDebugThrowable(Throwable th) {
        this.mDebugThrowable = th;
    }

    public Throwable getDebugThrowable() {
        return this.mDebugThrowable;
    }

    public void onRemoteInputInserted() {
        this.lastRemoteInputSent = NOT_LAUNCHED_YET;
        this.remoteInputTextWhenReset = null;
    }

    public void setHasSentReply() {
        this.hasSentReply = true;
    }

    public boolean isLastMessageFromReply() {
        Notification.MessagingStyle.Message messageFromBundle;
        if (!this.hasSentReply) {
            return false;
        }
        Bundle bundle = this.notification.getNotification().extras;
        if (!ArrayUtils.isEmpty(bundle.getCharSequenceArray(NotificationCompat.EXTRA_REMOTE_INPUT_HISTORY))) {
            return true;
        }
        Parcelable[] parcelableArray = bundle.getParcelableArray(NotificationCompat.EXTRA_MESSAGES);
        if (parcelableArray != null && parcelableArray.length > 0) {
            Parcelable parcelable = parcelableArray[parcelableArray.length - 1];
            if ((parcelable instanceof Bundle) && (messageFromBundle = Notification.MessagingStyle.Message.getMessageFromBundle((Bundle) parcelable)) != null) {
                Person senderPerson = messageFromBundle.getSenderPerson();
                if (senderPerson == null) {
                    return true;
                }
                return Objects.equals((Person) bundle.getParcelable("android.messagingUser"), senderPerson);
            }
        }
        return false;
    }

    public void setInitializationTime(long j) {
        if (this.initializationTime == -1) {
            this.initializationTime = j;
        }
    }

    public void sendAccessibilityEvent(int i) {
        ExpandableNotificationRow expandableNotificationRow = this.row;
        if (expandableNotificationRow != null) {
            expandableNotificationRow.sendAccessibilityEvent(i);
        }
    }

    public boolean isMediaNotification() {
        ExpandableNotificationRow expandableNotificationRow = this.row;
        if (expandableNotificationRow == null) {
            return false;
        }
        return expandableNotificationRow.isMediaRow();
    }

    public boolean isTopLevelChild() {
        ExpandableNotificationRow expandableNotificationRow = this.row;
        return expandableNotificationRow != null && expandableNotificationRow.isTopLevelChild();
    }

    public void resetUserExpansion() {
        ExpandableNotificationRow expandableNotificationRow = this.row;
        if (expandableNotificationRow != null) {
            expandableNotificationRow.resetUserExpansion();
        }
    }

    public void freeContentViewWhenSafe(int i) {
        ExpandableNotificationRow expandableNotificationRow = this.row;
        if (expandableNotificationRow != null) {
            expandableNotificationRow.freeContentViewWhenSafe(i);
        }
    }

    public void setAmbientPulsing(boolean z) {
        ExpandableNotificationRow expandableNotificationRow = this.row;
        if (expandableNotificationRow != null) {
            expandableNotificationRow.setAmbientPulsing(z);
        }
    }

    public boolean rowExists() {
        return this.row != null;
    }

    public boolean isRowDismissed() {
        ExpandableNotificationRow expandableNotificationRow = this.row;
        return expandableNotificationRow != null && expandableNotificationRow.isDismissed();
    }

    public boolean isRowRemoved() {
        ExpandableNotificationRow expandableNotificationRow = this.row;
        return expandableNotificationRow != null && expandableNotificationRow.isRemoved();
    }

    public boolean isRemoved() {
        ExpandableNotificationRow expandableNotificationRow = this.row;
        return expandableNotificationRow == null || expandableNotificationRow.isRemoved();
    }

    public boolean isRowPinned() {
        ExpandableNotificationRow expandableNotificationRow = this.row;
        return expandableNotificationRow != null && expandableNotificationRow.isPinned();
    }

    public void setRowPinned(boolean z) {
        ExpandableNotificationRow expandableNotificationRow = this.row;
        if (expandableNotificationRow != null) {
            expandableNotificationRow.setPinned(z);
        }
    }

    public boolean isRowAnimatingAway() {
        ExpandableNotificationRow expandableNotificationRow = this.row;
        return expandableNotificationRow != null && expandableNotificationRow.isHeadsUpAnimatingAway();
    }

    public boolean isRowHeadsUp() {
        ExpandableNotificationRow expandableNotificationRow = this.row;
        return expandableNotificationRow != null && expandableNotificationRow.isHeadsUp();
    }

    public void setHeadsUp(boolean z) {
        ExpandableNotificationRow expandableNotificationRow = this.row;
        if (expandableNotificationRow != null) {
            expandableNotificationRow.setHeadsUp(z);
        }
    }

    public void setAmbientGoingAway(boolean z) {
        ExpandableNotificationRow expandableNotificationRow = this.row;
        if (expandableNotificationRow != null) {
            expandableNotificationRow.setAmbientGoingAway(z);
        }
    }

    public boolean mustStayOnScreen() {
        ExpandableNotificationRow expandableNotificationRow = this.row;
        return expandableNotificationRow != null && expandableNotificationRow.mustStayOnScreen();
    }

    public void setHeadsUpIsVisible() {
        ExpandableNotificationRow expandableNotificationRow = this.row;
        if (expandableNotificationRow != null) {
            expandableNotificationRow.setHeadsUpIsVisible();
        }
    }

    public ExpandableNotificationRow getHeadsUpAnimationView() {
        return this.row;
    }

    public void setUserLocked(boolean z) {
        ExpandableNotificationRow expandableNotificationRow = this.row;
        if (expandableNotificationRow != null) {
            expandableNotificationRow.setUserLocked(z);
        }
    }

    public void setUserExpanded(boolean z, boolean z2) {
        ExpandableNotificationRow expandableNotificationRow = this.row;
        if (expandableNotificationRow != null) {
            expandableNotificationRow.setUserExpanded(z, z2);
        }
    }

    public void setGroupExpansionChanging(boolean z) {
        ExpandableNotificationRow expandableNotificationRow = this.row;
        if (expandableNotificationRow != null) {
            expandableNotificationRow.setGroupExpansionChanging(z);
        }
    }

    public void notifyHeightChanged(boolean z) {
        ExpandableNotificationRow expandableNotificationRow = this.row;
        if (expandableNotificationRow != null) {
            expandableNotificationRow.notifyHeightChanged(z);
        }
    }

    public void closeRemoteInput() {
        ExpandableNotificationRow expandableNotificationRow = this.row;
        if (expandableNotificationRow != null) {
            expandableNotificationRow.closeRemoteInput();
        }
    }

    public boolean areChildrenExpanded() {
        ExpandableNotificationRow expandableNotificationRow = this.row;
        return expandableNotificationRow != null && expandableNotificationRow.areChildrenExpanded();
    }

    public boolean keepInParent() {
        ExpandableNotificationRow expandableNotificationRow = this.row;
        return expandableNotificationRow != null && expandableNotificationRow.keepInParent();
    }

    public boolean isGroupNotFullyVisible() {
        ExpandableNotificationRow expandableNotificationRow = this.row;
        return expandableNotificationRow == null || expandableNotificationRow.isGroupNotFullyVisible();
    }

    public NotificationGuts getGuts() {
        ExpandableNotificationRow expandableNotificationRow = this.row;
        if (expandableNotificationRow != null) {
            return expandableNotificationRow.getGuts();
        }
        return null;
    }

    public void removeRow() {
        ExpandableNotificationRow expandableNotificationRow = this.row;
        if (expandableNotificationRow != null) {
            expandableNotificationRow.setRemoved();
        }
    }

    public boolean isSummaryWithChildren() {
        ExpandableNotificationRow expandableNotificationRow = this.row;
        return expandableNotificationRow != null && expandableNotificationRow.isSummaryWithChildren();
    }

    public void setKeepInParent(boolean z) {
        ExpandableNotificationRow expandableNotificationRow = this.row;
        if (expandableNotificationRow != null) {
            expandableNotificationRow.setKeepInParent(z);
        }
    }

    public void onDensityOrFontScaleChanged() {
        ExpandableNotificationRow expandableNotificationRow = this.row;
        if (expandableNotificationRow != null) {
            expandableNotificationRow.onDensityOrFontScaleChanged();
        }
    }

    public boolean areGutsExposed() {
        ExpandableNotificationRow expandableNotificationRow = this.row;
        return (expandableNotificationRow == null || expandableNotificationRow.getGuts() == null || !this.row.getGuts().isExposed()) ? false : true;
    }

    public boolean isChildInGroup() {
        return this.parent == null;
    }

    public boolean isClearable() {
        StatusBarNotification statusBarNotification = this.notification;
        if (statusBarNotification == null || !statusBarNotification.isClearable()) {
            return false;
        }
        List<NotificationEntry> children = getChildren();
        if (children == null || children.size() <= 0) {
            return true;
        }
        for (int i = 0; i < children.size(); i++) {
            if (!children.get(i).isClearable()) {
                return false;
            }
        }
        return true;
    }

    public boolean canViewBeDismissed() {
        ExpandableNotificationRow expandableNotificationRow = this.row;
        if (expandableNotificationRow == null) {
            return true;
        }
        return expandableNotificationRow.canViewBeDismissed();
    }

    @VisibleForTesting
    boolean isExemptFromDndVisualSuppression() {
        if (isNotificationBlockedByPolicy(this.notification.getNotification())) {
            return false;
        }
        if ((this.notification.getNotification().flags & 64) != 0 || this.notification.getNotification().isMediaNotification()) {
            return true;
        }
        Boolean bool = this.mIsSystemNotification;
        return bool != null && bool.booleanValue();
    }

    private boolean shouldSuppressVisualEffect(int i) {
        return (isExemptFromDndVisualSuppression() || (this.suppressedVisualEffects & i) == 0) ? false : true;
    }

    public boolean shouldSuppressFullScreenIntent() {
        return shouldSuppressVisualEffect(4);
    }

    public boolean shouldSuppressPeek() {
        return shouldSuppressVisualEffect(16);
    }

    public boolean shouldSuppressStatusBar() {
        return shouldSuppressVisualEffect(32);
    }

    public boolean shouldSuppressAmbient() {
        return shouldSuppressVisualEffect(128);
    }

    public boolean shouldSuppressNotificationList() {
        return shouldSuppressVisualEffect(256);
    }

    private static boolean isNotificationBlockedByPolicy(Notification notification) {
        return isCategory("call", notification) || isCategory(NotificationCompat.CATEGORY_MESSAGE, notification) || isCategory(NotificationCompat.CATEGORY_ALARM, notification) || isCategory(NotificationCompat.CATEGORY_EVENT, notification) || isCategory(NotificationCompat.CATEGORY_REMINDER, notification);
    }

    private static boolean isCategory(String str, Notification notification) {
        return Objects.equals(notification.category, str);
    }

    public static class EditedSuggestionInfo {
        public final int index;
        public final CharSequence originalText;

        public EditedSuggestionInfo(CharSequence charSequence, int i) {
            this.originalText = charSequence;
            this.index = i;
        }
    }

    public boolean isForegroundService() {
        return (this.notification.getNotification().flags & 64) != 0;
    }
}
