package com.coloros.systemui.common.util;

import android.content.Context;
import android.graphics.Color;
import com.coloros.systemui.common.settingsvalue.NavBarSettingsValueProxy;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

/* JADX INFO: compiled from: NavBarUtils.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(bv = {1, 0, 3}, d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\u0018\u0000 \u00032\u00020\u0001:\u0001\u0003B\u0005¢\u0006\u0002\u0010\u0002¨\u0006\u0004"}, d2 = {"Lcom/coloros/systemui/common/util/NavBarUtils;", "", "()V", "Companion", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
public final class NavBarUtils {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    /* JADX INFO: compiled from: NavBarUtils.kt */
    @Metadata(bv = {1, 0, 3}, d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0006\u0010\u0003\u001a\u00020\u0004J\u000e\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b¨\u0006\t"}, d2 = {"Lcom/coloros/systemui/common/util/NavBarUtils$Companion;", "", "()V", "getColorNavBarRgb", "", "isGesturalMode", "", "context", "Landroid/content/Context;", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
    public static final class Companion {
        private Companion() {
        }

        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        public final boolean isGesturalMode(@NotNull Context context) {
            Intrinsics.checkParameterIsNotNull(context, "context");
            int navState = NavBarSettingsValueProxy.getNavState(context);
            return navState == 2 || navState == 3;
        }

        public final int getColorNavBarRgb() {
            return Color.rgb(214, 214, 214);
        }
    }
}
