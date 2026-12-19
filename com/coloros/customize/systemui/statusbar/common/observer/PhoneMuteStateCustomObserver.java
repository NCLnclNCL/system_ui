package com.coloros.customize.systemui.statusbar.common.observer;

import android.content.Context;
import android.net.Uri;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.observer.AbstractObserver;
import com.coloros.systemui.common.settingsvalue.CommonSettingsValueProxy;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/* JADX INFO: compiled from: PhoneMuteStateCustomObserver.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(bv = {1, 0, 3}, d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H\u0014J\u0012\u0010\u0005\u001a\u00020\u00062\b\u0010\u0007\u001a\u0004\u0018\u00010\bH\u0014¨\u0006\t"}, d2 = {"Lcom/coloros/customize/systemui/statusbar/common/observer/PhoneMuteStateCustomObserver;", "Lcom/coloros/systemui/common/observer/AbstractObserver;", "()V", "getKey", "", "getUri", "Landroid/net/Uri;", "context", "Landroid/content/Context;", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
public class PhoneMuteStateCustomObserver extends AbstractObserver {
    @Override // com.coloros.systemui.common.observer.AbstractObserver
    @NotNull
    protected String getKey() {
        return CommonSettingsValueProxy.PHONE_MUTE_STATE_FOR_CUSTOM;
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    @NotNull
    protected Uri getUri(@Nullable Context context) {
        Uri globalUri = MultiUserContentHelper.getGlobalUri(this.mKey);
        Intrinsics.checkExpressionValueIsNotNull(globalUri, "MultiUserContentHelper.getGlobalUri(mKey)");
        return globalUri;
    }
}
