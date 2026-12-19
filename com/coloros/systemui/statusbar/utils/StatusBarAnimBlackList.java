package com.coloros.systemui.statusbar.utils;

import android.content.Context;
import com.coloros.systemui.provider.ProviderUtil;
import java.util.ArrayList;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/* JADX INFO: compiled from: StatusBarAnimBlackList.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(bv = {1, 0, 3}, d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010 \n\u0000\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\f\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00040\u0006J\u000e\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000bJ\u000e\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u0004J\u0016\u0010\u000f\u001a\u00020\t2\u000e\u0010\u0010\u001a\n\u0012\u0004\u0012\u00020\u0004\u0018\u00010\u0011R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00040\u0006X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0012"}, d2 = {"Lcom/coloros/systemui/statusbar/utils/StatusBarAnimBlackList;", "", "()V", "ANIM_5G", "", "sStatusBarAnimBlackList", "Ljava/util/ArrayList;", "getStatusBarAnimBlackList", "initStatusBarAnimBlackList", "", "context", "Landroid/content/Context;", "isBlackListValue", "", "value", "setStatusBarAnimBlackList", "statusBarAnimBlackList", "", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
public final class StatusBarAnimBlackList {

    @NotNull
    public static final String ANIM_5G = "anim_5g";
    public static final StatusBarAnimBlackList INSTANCE = new StatusBarAnimBlackList();
    private static final ArrayList<String> sStatusBarAnimBlackList = new ArrayList<>();

    private StatusBarAnimBlackList() {
    }

    public final void setStatusBarAnimBlackList(@Nullable List<String> statusBarAnimBlackList) {
        sStatusBarAnimBlackList.clear();
        if (statusBarAnimBlackList != null) {
            List<String> list = statusBarAnimBlackList;
            if (!list.isEmpty()) {
                sStatusBarAnimBlackList.addAll(list);
            }
        }
    }

    @NotNull
    public final ArrayList<String> getStatusBarAnimBlackList() {
        return sStatusBarAnimBlackList;
    }

    public final void initStatusBarAnimBlackList(@NotNull Context context) {
        Intrinsics.checkParameterIsNotNull(context, "context");
        setStatusBarAnimBlackList(ProviderUtil.getListFromLocalRomupdateFile(context, ProviderUtil.QUICK_SETTINGS_TILE_KEY));
    }

    public final boolean isBlackListValue(@NotNull String value) {
        Intrinsics.checkParameterIsNotNull(value, "value");
        return getStatusBarAnimBlackList().contains(value);
    }
}
