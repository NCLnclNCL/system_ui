package com.coloros.systemui.common.settingsfeature;

import android.content.Context;
import androidx.annotation.NonNull;
import com.android.settingslib.messageentry.MessageEntry;

/* JADX INFO: loaded from: classes2.dex */
public abstract class AbsSettingsFeatureProxy {
    private static final String SP_NAME = "sp_settings_feature";
    protected final String TAG = getClass().getSimpleName();

    @NonNull
    public abstract String getEntrancePath();

    @NonNull
    public abstract String getMsgId();

    @NonNull
    public abstract String getPkgName(Context context);

    @NonNull
    public abstract String getTargetAction();

    @NonNull
    public abstract String getTargetPkgName(Context context);

    @NonNull
    public abstract String getTitle(Context context);

    @NonNull
    public abstract String getTitleResName();

    public abstract boolean isAvailable(Context context);

    public MessageEntry buildMessageEntry(Context context) {
        return new MessageEntry.Builder(getMsgId(), getPkgName(context)).title(getTitle(context)).titleResName(getTitleResName()).targetAction(getTargetAction()).targetPackageName(getTargetPkgName(context)).entrancePath(getEntrancePath()).build();
    }

    public void updateShownState(Context context, boolean z) {
        context.getSharedPreferences(SP_NAME, 0).edit().putBoolean(getMsgId(), z).apply();
    }

    public boolean getShownState(Context context) {
        return context.getSharedPreferences(SP_NAME, 0).getBoolean(getMsgId(), false);
    }
}
