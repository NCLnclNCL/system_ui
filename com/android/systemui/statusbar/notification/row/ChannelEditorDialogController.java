package com.android.systemui.statusbar.notification.row;

import android.app.Dialog;
import android.app.INotificationManager;
import android.app.NotificationChannel;
import android.app.NotificationChannelGroup;
import android.content.Context;
import android.content.pm.ParceledListSlice;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;
import androidx.slice.compat.SliceProviderCompat;
import com.android.internal.annotations.VisibleForTesting;
import com.android.systemui.R;
import com.coloros.common.util.ResourceUtil;
import com.coloros.systemui.common.receiver.TestModeReceiver;
import com.coloros.systemui.smartlock.SmartlockMediator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/* JADX INFO: compiled from: ChannelEditorDialogController.kt */
/* JADX INFO: loaded from: classes2.dex */
@Singleton
@Metadata(bv = {1, 0, 3}, d1 = {"\u0000\u0098\u0001\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0005\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010!\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\r\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0010\u0002\n\u0002\b\u0007\n\u0002\u0010 \n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\"\n\u0002\b\n\b\u0007\u0018\u00002\u00020\u0001B\u0017\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\b\u00109\u001a\u00020:H\u0007J\u0010\u0010;\u001a\u00020:2\u0006\u0010<\u001a\u00020\fH\u0002J\b\u0010=\u001a\u00020:H\u0002J\b\u0010>\u001a\u00020\fH\u0002J\u0006\u0010?\u001a\u00020:J\b\u0010@\u001a\u00020:H\u0002J\u000e\u0010A\u001a\b\u0012\u0004\u0012\u00020\u00160BH\u0002J\u001c\u0010C\u001a\b\u0012\u0004\u0012\u00020\"0D2\f\u0010E\u001a\b\u0012\u0004\u0012\u00020\u00160DH\u0002J\u0010\u0010F\u001a\u00020%2\b\u0010G\u001a\u0004\u0018\u00010\nJ\b\u0010H\u001a\u00020:H\u0002J\u0010\u0010I\u001a\u00020:2\u0006\u0010J\u001a\u00020KH\u0007J\u0016\u0010L\u001a\u00020:2\f\u0010M\u001a\b\u0012\u0004\u0012\u00020\"0NH\u0002J>\u0010O\u001a\u00020:2\u0006\u0010\t\u001a\u00020\n2\u0006\u00103\u001a\u00020\n2\u0006\u0010P\u001a\u00020\u00122\f\u0010M\u001a\b\u0012\u0004\u0012\u00020\"0N2\u0006\u0010\u0007\u001a\u00020\b2\b\u00101\u001a\u0004\u0018\u000102J\u0016\u0010Q\u001a\u00020:2\u0006\u0010R\u001a\u00020\"2\u0006\u0010S\u001a\u00020\u0012J\b\u0010T\u001a\u00020:H\u0002J\u0018\u0010U\u001a\u00020:2\u0006\u0010R\u001a\u00020\"2\u0006\u0010V\u001a\u00020\u0012H\u0002J\u0006\u0010W\u001a\u00020:R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u0004\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u000b\u001a\u00020\fX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\r\u0010\u000e\"\u0004\b\u000f\u0010\u0010R\u0012\u0010\u0011\u001a\u0004\u0018\u00010\u0012X\u0082\u000e¢\u0006\u0004\n\u0002\u0010\u0013R\u0014\u0010\u0014\u001a\b\u0012\u0004\u0012\u00020\u00160\u0015X\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010\u0017\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0019R\u001a\u0010\u001a\u001a\u00020\u001bX\u0086.¢\u0006\u000e\n\u0000\u001a\u0004\b\u001c\u0010\u001d\"\u0004\b\u001e\u0010\u001fR\u001a\u0010 \u001a\u000e\u0012\u0004\u0012\u00020\"\u0012\u0004\u0012\u00020\u00120!X\u0082\u0004¢\u0006\u0002\n\u0000R8\u0010#\u001a\u001e\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020%0$j\u000e\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020%`&8\u0000X\u0081\u0004¢\u0006\u000e\n\u0000\u0012\u0004\b'\u0010(\u001a\u0004\b)\u0010*R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u001c\u0010+\u001a\u0004\u0018\u00010,X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b-\u0010.\"\u0004\b/\u00100R\u0010\u00101\u001a\u0004\u0018\u000102X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u00103\u001a\u0004\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000R\"\u00104\u001a\b\u0012\u0004\u0012\u00020\"0\u00158\u0000X\u0081\u0004¢\u0006\u000e\n\u0000\u0012\u0004\b5\u0010(\u001a\u0004\b6\u00107R\u000e\u00108\u001a\u00020\u0012X\u0082D¢\u0006\u0002\n\u0000¨\u0006X"}, d2 = {"Lcom/android/systemui/statusbar/notification/row/ChannelEditorDialogController;", "", "c", "Landroid/content/Context;", "noMan", "Landroid/app/INotificationManager;", "(Landroid/content/Context;Landroid/app/INotificationManager;)V", "appIcon", "Landroid/graphics/drawable/Drawable;", "appName", "", "appNotificationsEnabled", "", "getAppNotificationsEnabled", "()Z", "setAppNotificationsEnabled", "(Z)V", "appUid", "", "Ljava/lang/Integer;", "channelGroupList", "", "Landroid/app/NotificationChannelGroup;", "context", "getContext", "()Landroid/content/Context;", "dialog", "Landroid/app/Dialog;", "getDialog", "()Landroid/app/Dialog;", "setDialog", "(Landroid/app/Dialog;)V", "edits", "", "Landroid/app/NotificationChannel;", "groupNameLookup", "Ljava/util/HashMap;", "", "Lkotlin/collections/HashMap;", "groupNameLookup$annotations", "()V", "getGroupNameLookup$SystemUI_realmeRelease", "()Ljava/util/HashMap;", "onFinishListener", "Lcom/android/systemui/statusbar/notification/row/OnChannelEditorDialogFinishedListener;", "getOnFinishListener", "()Lcom/android/systemui/statusbar/notification/row/OnChannelEditorDialogFinishedListener;", "setOnFinishListener", "(Lcom/android/systemui/statusbar/notification/row/OnChannelEditorDialogFinishedListener;)V", "onSettingsClickListener", "Lcom/android/systemui/statusbar/notification/row/NotificationInfo$OnSettingsClickListener;", "packageName", "providedChannels", "providedChannels$annotations", "getProvidedChannels$SystemUI_realmeRelease", "()Ljava/util/List;", "wmFlags", "apply", "", "applyAppNotificationsOn", "b", "buildGroupNameLookup", "checkAreAppNotificationsOn", SmartlockMediator.FUNCTION_STATUS_CLOSE, "done", "fetchNotificationChannelGroups", "", "getDisplayableChannels", "Lkotlin/sequences/Sequence;", "groupList", "groupNameForId", "groupId", "initDialog", "launchSettings", "sender", "Landroid/view/View;", "padToFourChannels", "channels", "", "prepareDialogForApp", SliceProviderCompat.EXTRA_UID, "proposeEditForChannel", "channel", "edit", "resetState", "setChannelImportance", "importance", TestModeReceiver.EXTRA_TEST_MODE_SHOW, "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
public final class ChannelEditorDialogController {
    private Drawable appIcon;
    private String appName;
    private boolean appNotificationsEnabled;
    private Integer appUid;
    private final List<NotificationChannelGroup> channelGroupList;

    @NotNull
    private final Context context;

    @NotNull
    public Dialog dialog;
    private final Map<NotificationChannel, Integer> edits;

    @NotNull
    private final HashMap<String, CharSequence> groupNameLookup;
    private final INotificationManager noMan;

    @Nullable
    private OnChannelEditorDialogFinishedListener onFinishListener;
    private NotificationInfo.OnSettingsClickListener onSettingsClickListener;
    private String packageName;

    @NotNull
    private final List<NotificationChannel> providedChannels;
    private final int wmFlags;

    @VisibleForTesting
    public static /* synthetic */ void groupNameLookup$annotations() {
    }

    @VisibleForTesting
    public static /* synthetic */ void providedChannels$annotations() {
    }

    @Inject
    public ChannelEditorDialogController(@NotNull Context c, @NotNull INotificationManager noMan) {
        Intrinsics.checkParameterIsNotNull(c, "c");
        Intrinsics.checkParameterIsNotNull(noMan, "noMan");
        this.noMan = noMan;
        Context applicationContext = c.getApplicationContext();
        Intrinsics.checkExpressionValueIsNotNull(applicationContext, "c.applicationContext");
        this.context = applicationContext;
        this.providedChannels = new ArrayList();
        this.edits = new LinkedHashMap();
        this.appNotificationsEnabled = true;
        this.groupNameLookup = new HashMap<>();
        this.channelGroupList = new ArrayList();
        this.wmFlags = -2130444032;
    }

    @NotNull
    public final Context getContext() {
        return this.context;
    }

    @NotNull
    public final Dialog getDialog() {
        Dialog dialog = this.dialog;
        if (dialog == null) {
            Intrinsics.throwUninitializedPropertyAccessException("dialog");
        }
        return dialog;
    }

    public final void setDialog(@NotNull Dialog dialog) {
        Intrinsics.checkParameterIsNotNull(dialog, "<set-?>");
        this.dialog = dialog;
    }

    @Nullable
    public final OnChannelEditorDialogFinishedListener getOnFinishListener() {
        return this.onFinishListener;
    }

    public final void setOnFinishListener(@Nullable OnChannelEditorDialogFinishedListener onChannelEditorDialogFinishedListener) {
        this.onFinishListener = onChannelEditorDialogFinishedListener;
    }

    @NotNull
    public final List<NotificationChannel> getProvidedChannels$SystemUI_realmeRelease() {
        return this.providedChannels;
    }

    public final boolean getAppNotificationsEnabled() {
        return this.appNotificationsEnabled;
    }

    public final void setAppNotificationsEnabled(boolean z) {
        this.appNotificationsEnabled = z;
    }

    @NotNull
    public final HashMap<String, CharSequence> getGroupNameLookup$SystemUI_realmeRelease() {
        return this.groupNameLookup;
    }

    public final void prepareDialogForApp(@NotNull String appName, @NotNull String packageName, int uid, @NotNull Set<NotificationChannel> channels, @NotNull Drawable appIcon, @Nullable NotificationInfo.OnSettingsClickListener onSettingsClickListener) {
        Intrinsics.checkParameterIsNotNull(appName, "appName");
        Intrinsics.checkParameterIsNotNull(packageName, "packageName");
        Intrinsics.checkParameterIsNotNull(channels, "channels");
        Intrinsics.checkParameterIsNotNull(appIcon, "appIcon");
        this.appName = appName;
        this.packageName = packageName;
        this.appUid = Integer.valueOf(uid);
        this.appIcon = appIcon;
        this.appNotificationsEnabled = checkAreAppNotificationsOn();
        this.onSettingsClickListener = onSettingsClickListener;
        this.channelGroupList.clear();
        this.channelGroupList.addAll(fetchNotificationChannelGroups());
        buildGroupNameLookup();
        padToFourChannels(channels);
    }

    private final void buildGroupNameLookup() {
        for (NotificationChannelGroup notificationChannelGroup : this.channelGroupList) {
            if (notificationChannelGroup.getId() != null) {
                HashMap<String, CharSequence> map = this.groupNameLookup;
                String id = notificationChannelGroup.getId();
                Intrinsics.checkExpressionValueIsNotNull(id, "group.id");
                CharSequence name = notificationChannelGroup.getName();
                Intrinsics.checkExpressionValueIsNotNull(name, "group.name");
                map.put(id, name);
            }
        }
    }

    private final void padToFourChannels(Set<NotificationChannel> channels) {
        this.providedChannels.clear();
        CollectionsKt.addAll(this.providedChannels, SequencesKt.take(CollectionsKt.asSequence(channels), 4));
        CollectionsKt.addAll(this.providedChannels, SequencesKt.take(SequencesKt.distinct(SequencesKt.filterNot(getDisplayableChannels(CollectionsKt.asSequence(this.channelGroupList)), new Function1<NotificationChannel, Boolean>() { // from class: com.android.systemui.statusbar.notification.row.ChannelEditorDialogController.padToFourChannels.1
            {
                super(1);
            }

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Boolean invoke(NotificationChannel notificationChannel) {
                return Boolean.valueOf(invoke2(notificationChannel));
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final boolean invoke2(@NotNull NotificationChannel it) {
                Intrinsics.checkParameterIsNotNull(it, "it");
                return ChannelEditorDialogController.this.getProvidedChannels$SystemUI_realmeRelease().contains(it);
            }
        })), 4 - this.providedChannels.size()));
        if (this.providedChannels.size() == 1 && Intrinsics.areEqual("miscellaneous", this.providedChannels.get(0).getId())) {
            this.providedChannels.clear();
        }
    }

    private final Sequence<NotificationChannel> getDisplayableChannels(Sequence<NotificationChannelGroup> groupList) {
        return SequencesKt.sortedWith(SequencesKt.flatMap(groupList, new Function1<NotificationChannelGroup, Sequence<? extends NotificationChannel>>() { // from class: com.android.systemui.statusbar.notification.row.ChannelEditorDialogController$getDisplayableChannels$channels$1
            @Override // kotlin.jvm.functions.Function1
            @NotNull
            public final Sequence<NotificationChannel> invoke(@NotNull NotificationChannelGroup group) {
                Intrinsics.checkParameterIsNotNull(group, "group");
                List<NotificationChannel> channels = group.getChannels();
                Intrinsics.checkExpressionValueIsNotNull(channels, "group.channels");
                return SequencesKt.filterNot(CollectionsKt.asSequence(channels), new Function1<NotificationChannel, Boolean>() { // from class: com.android.systemui.statusbar.notification.row.ChannelEditorDialogController$getDisplayableChannels$channels$1.1
                    @Override // kotlin.jvm.functions.Function1
                    public /* bridge */ /* synthetic */ Boolean invoke(NotificationChannel notificationChannel) {
                        return Boolean.valueOf(invoke2(notificationChannel));
                    }

                    /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
                    public final boolean invoke2(NotificationChannel channel) {
                        Intrinsics.checkExpressionValueIsNotNull(channel, "channel");
                        return channel.isImportanceLockedByOEM() || channel.getImportance() == 0 || channel.isImportanceLockedByCriticalDeviceFunction();
                    }
                });
            }
        }), new Comparator<T>() { // from class: com.android.systemui.statusbar.notification.row.ChannelEditorDialogController$getDisplayableChannels$$inlined$compareBy$1
            /* JADX WARN: Multi-variable type inference failed */
            @Override // java.util.Comparator
            public final int compare(T t, T t2) {
                String id;
                String string;
                NotificationChannel it = (NotificationChannel) t;
                Intrinsics.checkExpressionValueIsNotNull(it, "it");
                CharSequence name = it.getName();
                String id2 = (name == null || (string = name.toString()) == null) ? it.getId() : string;
                NotificationChannel it2 = (NotificationChannel) t2;
                Intrinsics.checkExpressionValueIsNotNull(it2, "it");
                CharSequence name2 = it2.getName();
                if (name2 == null || (id = name2.toString()) == null) {
                    id = it2.getId();
                }
                return ComparisonsKt.compareValues(id2, id);
            }
        });
    }

    public final void show() {
        initDialog();
        Dialog dialog = this.dialog;
        if (dialog == null) {
            Intrinsics.throwUninitializedPropertyAccessException("dialog");
        }
        dialog.show();
    }

    public final void close() {
        done();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void done() {
        resetState();
        Dialog dialog = this.dialog;
        if (dialog == null) {
            Intrinsics.throwUninitializedPropertyAccessException("dialog");
        }
        dialog.dismiss();
        OnChannelEditorDialogFinishedListener onChannelEditorDialogFinishedListener = this.onFinishListener;
        if (onChannelEditorDialogFinishedListener != null) {
            onChannelEditorDialogFinishedListener.onChannelEditorDialogFinished();
        }
    }

    private final void resetState() {
        this.appIcon = (Drawable) null;
        this.appUid = (Integer) null;
        String str = (String) null;
        this.packageName = str;
        this.appName = str;
        this.edits.clear();
        this.providedChannels.clear();
        this.groupNameLookup.clear();
    }

    @NotNull
    public final CharSequence groupNameForId(@Nullable String groupId) {
        CharSequence charSequence = this.groupNameLookup.get(groupId);
        return charSequence != null ? charSequence : "";
    }

    public final void proposeEditForChannel(@NotNull NotificationChannel channel, int edit) {
        Intrinsics.checkParameterIsNotNull(channel, "channel");
        if (channel.getImportance() == edit) {
            this.edits.remove(channel);
        } else {
            this.edits.put(channel, Integer.valueOf(edit));
        }
    }

    private final List<NotificationChannelGroup> fetchNotificationChannelGroups() {
        try {
            INotificationManager iNotificationManager = this.noMan;
            String str = this.packageName;
            if (str == null) {
                Intrinsics.throwNpe();
            }
            Integer num = this.appUid;
            if (num == null) {
                Intrinsics.throwNpe();
            }
            ParceledListSlice notificationChannelGroupsForPackage = iNotificationManager.getNotificationChannelGroupsForPackage(str, num.intValue(), false);
            Intrinsics.checkExpressionValueIsNotNull(notificationChannelGroupsForPackage, "noMan.getNotificationCha…eName!!, appUid!!, false)");
            List<NotificationChannelGroup> list = notificationChannelGroupsForPackage.getList();
            if (!(list instanceof List)) {
                list = null;
            }
            return list != null ? list : CollectionsKt.emptyList();
        } catch (Exception e) {
            Log.e(ChannelEditorDialogControllerKt.TAG, "Error fetching channel groups", e);
            return CollectionsKt.emptyList();
        }
    }

    private final boolean checkAreAppNotificationsOn() {
        try {
            INotificationManager iNotificationManager = this.noMan;
            String str = this.packageName;
            if (str == null) {
                Intrinsics.throwNpe();
            }
            Integer num = this.appUid;
            if (num == null) {
                Intrinsics.throwNpe();
            }
            return iNotificationManager.areNotificationsEnabledForPackage(str, num.intValue());
        } catch (Exception e) {
            Log.e(ChannelEditorDialogControllerKt.TAG, "Error calling NoMan", e);
            return false;
        }
    }

    private final void applyAppNotificationsOn(boolean b) {
        try {
            INotificationManager iNotificationManager = this.noMan;
            String str = this.packageName;
            if (str == null) {
                Intrinsics.throwNpe();
            }
            Integer num = this.appUid;
            if (num == null) {
                Intrinsics.throwNpe();
            }
            iNotificationManager.setNotificationsEnabledForPackage(str, num.intValue(), b);
        } catch (Exception e) {
            Log.e(ChannelEditorDialogControllerKt.TAG, "Error calling NoMan", e);
        }
    }

    private final void setChannelImportance(NotificationChannel channel, int importance) {
        try {
            channel.setImportance(importance);
            INotificationManager iNotificationManager = this.noMan;
            String str = this.packageName;
            if (str == null) {
                Intrinsics.throwNpe();
            }
            Integer num = this.appUid;
            if (num == null) {
                Intrinsics.throwNpe();
            }
            iNotificationManager.updateNotificationChannelForPackage(str, num.intValue(), channel);
        } catch (Exception e) {
            Log.e(ChannelEditorDialogControllerKt.TAG, "Unable to update notification importance", e);
        }
    }

    @VisibleForTesting
    public final void apply() {
        for (Map.Entry<NotificationChannel, Integer> entry : this.edits.entrySet()) {
            NotificationChannel key = entry.getKey();
            int iIntValue = entry.getValue().intValue();
            if (key.getImportance() != iIntValue) {
                setChannelImportance(key, iIntValue);
            }
        }
        if (this.appNotificationsEnabled != checkAreAppNotificationsOn()) {
            applyAppNotificationsOn(this.appNotificationsEnabled);
        }
    }

    @VisibleForTesting
    public final void launchSettings(@NotNull View sender) {
        Intrinsics.checkParameterIsNotNull(sender, "sender");
        NotificationInfo.OnSettingsClickListener onSettingsClickListener = this.onSettingsClickListener;
        if (onSettingsClickListener != null) {
            Integer num = this.appUid;
            if (num == null) {
                Intrinsics.throwNpe();
            }
            onSettingsClickListener.onClick(sender, null, num.intValue());
        }
    }

    private final void initDialog() {
        this.dialog = new Dialog(this.context);
        Dialog dialog = this.dialog;
        if (dialog == null) {
            Intrinsics.throwUninitializedPropertyAccessException("dialog");
        }
        Window window = dialog.getWindow();
        if (window != null) {
            window.requestFeature(1);
        }
        Dialog dialog2 = this.dialog;
        if (dialog2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("dialog");
        }
        dialog2.setTitle(" ");
        Dialog dialog3 = this.dialog;
        if (dialog3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("dialog");
        }
        dialog3.setContentView(R.layout.notif_half_shelf);
        dialog3.setCanceledOnTouchOutside(true);
        ChannelEditorListView channelEditorListView = (ChannelEditorListView) dialog3.findViewById(R.id.half_shelf_container);
        channelEditorListView.setController(this);
        channelEditorListView.setAppIcon(this.appIcon);
        channelEditorListView.setAppName(this.appName);
        channelEditorListView.setChannels(this.providedChannels);
        TextView textView = (TextView) dialog3.findViewById(R.id.done_button);
        if (textView != null) {
            textView.setOnClickListener(new View.OnClickListener() { // from class: com.android.systemui.statusbar.notification.row.ChannelEditorDialogController$initDialog$$inlined$apply$lambda$1
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    this.this$0.apply();
                    this.this$0.done();
                }
            });
        }
        TextView textView2 = (TextView) dialog3.findViewById(R.id.see_more_button);
        if (textView2 != null) {
            textView2.setOnClickListener(new View.OnClickListener() { // from class: com.android.systemui.statusbar.notification.row.ChannelEditorDialogController$initDialog$$inlined$apply$lambda$2
                @Override // android.view.View.OnClickListener
                public final void onClick(View it) {
                    ChannelEditorDialogController channelEditorDialogController = this.this$0;
                    Intrinsics.checkExpressionValueIsNotNull(it, "it");
                    channelEditorDialogController.launchSettings(it);
                    this.this$0.done();
                }
            });
        }
        Window window2 = dialog3.getWindow();
        if (window2 != null) {
            window2.setBackgroundDrawable(new ColorDrawable(0));
            window2.addFlags(this.wmFlags);
            window2.setType(2014);
            window2.setWindowAnimations(ResourceUtil.android_style_Animation_InputMethod);
            WindowManager.LayoutParams attributes = window2.getAttributes();
            attributes.format = -3;
            attributes.setTitle(ChannelEditorDialogController.class.getSimpleName());
            attributes.gravity = 81;
            attributes.width = -1;
            attributes.height = -2;
            window2.setAttributes(attributes);
        }
    }
}
