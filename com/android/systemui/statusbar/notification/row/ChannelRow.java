package com.android.systemui.statusbar.notification.row;

import android.app.NotificationChannel;
import android.content.Context;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import com.android.systemui.R;
import java.util.HashMap;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/* JADX INFO: compiled from: ChannelEditorListView.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(bv = {1, 0, 3}, d1 = {"\u0000F\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u000b\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\b\u0010\u001f\u001a\u00020 H\u0014J\b\u0010!\u001a\u00020 H\u0002J\b\u0010\"\u001a\u00020 H\u0002R(\u0010\t\u001a\u0004\u0018\u00010\b2\b\u0010\u0007\u001a\u0004\u0018\u00010\b@FX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\n\u0010\u000b\"\u0004\b\f\u0010\rR\u000e\u0010\u000e\u001a\u00020\u000fX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u000fX\u0082.¢\u0006\u0002\n\u0000R\u001a\u0010\u0011\u001a\u00020\u0012X\u0086.¢\u0006\u000e\n\u0000\u001a\u0004\b\u0013\u0010\u0014\"\u0004\b\u0015\u0010\u0016R\u001a\u0010\u0017\u001a\u00020\u0018X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0019\u0010\u001a\"\u0004\b\u001b\u0010\u001cR\u000e\u0010\u001d\u001a\u00020\u001eX\u0082.¢\u0006\u0002\n\u0000¨\u0006#"}, d2 = {"Lcom/android/systemui/statusbar/notification/row/ChannelRow;", "Landroid/widget/LinearLayout;", "c", "Landroid/content/Context;", "attrs", "Landroid/util/AttributeSet;", "(Landroid/content/Context;Landroid/util/AttributeSet;)V", "newValue", "Landroid/app/NotificationChannel;", "channel", "getChannel", "()Landroid/app/NotificationChannel;", "setChannel", "(Landroid/app/NotificationChannel;)V", "channelDescription", "Landroid/widget/TextView;", "channelName", "controller", "Lcom/android/systemui/statusbar/notification/row/ChannelEditorDialogController;", "getController", "()Lcom/android/systemui/statusbar/notification/row/ChannelEditorDialogController;", "setController", "(Lcom/android/systemui/statusbar/notification/row/ChannelEditorDialogController;)V", "gentle", "", "getGentle", "()Z", "setGentle", "(Z)V", "switch", "Landroid/widget/Switch;", "onFinishInflate", "", "updateImportance", "updateViews", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
public final class ChannelRow extends LinearLayout {
    private HashMap _$_findViewCache;

    @Nullable
    private NotificationChannel channel;
    private TextView channelDescription;
    private TextView channelName;

    @NotNull
    public ChannelEditorDialogController controller;
    private boolean gentle;
    private Switch switch;

    public void _$_clearFindViewByIdCache() {
        HashMap map = this._$_findViewCache;
        if (map != null) {
            map.clear();
        }
    }

    public View _$_findCachedViewById(int i) {
        if (this._$_findViewCache == null) {
            this._$_findViewCache = new HashMap();
        }
        View view = (View) this._$_findViewCache.get(Integer.valueOf(i));
        if (view != null) {
            return view;
        }
        View viewFindViewById = findViewById(i);
        this._$_findViewCache.put(Integer.valueOf(i), viewFindViewById);
        return viewFindViewById;
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public ChannelRow(@NotNull Context c, @NotNull AttributeSet attrs) {
        super(c, attrs);
        Intrinsics.checkParameterIsNotNull(c, "c");
        Intrinsics.checkParameterIsNotNull(attrs, "attrs");
    }

    @NotNull
    public final ChannelEditorDialogController getController() {
        ChannelEditorDialogController channelEditorDialogController = this.controller;
        if (channelEditorDialogController == null) {
            Intrinsics.throwUninitializedPropertyAccessException("controller");
        }
        return channelEditorDialogController;
    }

    public final void setController(@NotNull ChannelEditorDialogController channelEditorDialogController) {
        Intrinsics.checkParameterIsNotNull(channelEditorDialogController, "<set-?>");
        this.controller = channelEditorDialogController;
    }

    public final boolean getGentle() {
        return this.gentle;
    }

    public final void setGentle(boolean z) {
        this.gentle = z;
    }

    @Nullable
    public final NotificationChannel getChannel() {
        return this.channel;
    }

    public final void setChannel(@Nullable NotificationChannel notificationChannel) {
        this.channel = notificationChannel;
        updateImportance();
        updateViews();
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        View viewFindViewById = findViewById(R.id.channel_name);
        Intrinsics.checkExpressionValueIsNotNull(viewFindViewById, "findViewById(R.id.channel_name)");
        this.channelName = (TextView) viewFindViewById;
        View viewFindViewById2 = findViewById(R.id.channel_description);
        Intrinsics.checkExpressionValueIsNotNull(viewFindViewById2, "findViewById(R.id.channel_description)");
        this.channelDescription = (TextView) viewFindViewById2;
        View viewFindViewById3 = findViewById(R.id.toggle);
        Intrinsics.checkExpressionValueIsNotNull(viewFindViewById3, "findViewById(R.id.toggle)");
        this.switch = (Switch) viewFindViewById3;
        Switch r0 = this.switch;
        if (r0 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("switch");
        }
        r0.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.android.systemui.statusbar.notification.row.ChannelRow.onFinishInflate.1
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                NotificationChannel channel = ChannelRow.this.getChannel();
                if (channel != null) {
                    ChannelRow.this.getController().proposeEditForChannel(channel, z ? channel.getImportance() : 0);
                }
            }
        });
    }

    /* JADX WARN: Code duplicated, block: B:32:0x005e  */
    /* JADX WARN: Code duplicated, block: B:34:0x0062  */
    private final void updateViews() {
        TextView textView;
        NotificationChannel notificationChannel = this.channel;
        if (notificationChannel != null) {
            TextView textView2 = this.channelName;
            if (textView2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("channelName");
            }
            String name = notificationChannel.getName();
            if (name == null) {
            }
            textView2.setText(name);
            String group = notificationChannel.getGroup();
            if (group != null) {
                TextView textView3 = this.channelDescription;
                if (textView3 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("channelDescription");
                }
                ChannelEditorDialogController channelEditorDialogController = this.controller;
                if (channelEditorDialogController == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("controller");
                }
                textView3.setText(channelEditorDialogController.groupNameForId(group));
            }
            if (notificationChannel.getGroup() == null) {
                textView = this.channelDescription;
                if (textView == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("channelDescription");
                }
                textView.setVisibility(8);
            } else {
                TextView textView4 = this.channelDescription;
                if (textView4 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("channelDescription");
                }
                if (TextUtils.isEmpty(textView4.getText())) {
                    textView = this.channelDescription;
                    if (textView == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("channelDescription");
                    }
                    textView.setVisibility(8);
                } else {
                    TextView textView5 = this.channelDescription;
                    if (textView5 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("channelDescription");
                    }
                    textView5.setVisibility(0);
                }
            }
            Switch r6 = this.switch;
            if (r6 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("switch");
            }
            r6.setChecked(notificationChannel.getImportance() != 0);
        }
    }

    private final void updateImportance() {
        NotificationChannel notificationChannel = this.channel;
        boolean z = false;
        int importance = notificationChannel != null ? notificationChannel.getImportance() : 0;
        if (importance != -1000 && importance < 3) {
            z = true;
        }
        this.gentle = z;
    }
}
