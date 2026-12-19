package com.coloros.systemui.qs.privacy;

import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.coloros.systemui.notification.util.NotificationStatisticUtil;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/* JADX INFO: compiled from: PrivacyItem.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(bv = {1, 0, 3}, d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\t\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\t\u0010\u000b\u001a\u00020\u0003HÆ\u0003J\t\u0010\f\u001a\u00020\u0005HÆ\u0003J\u001d\u0010\r\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u0005HÆ\u0001J\u0013\u0010\u000e\u001a\u00020\u000f2\b\u0010\u0010\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0011\u001a\u00020\u0012HÖ\u0001J\t\u0010\u0013\u001a\u00020\u0014HÖ\u0001R\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\n¨\u0006\u0015"}, d2 = {"Lcom/coloros/systemui/qs/privacy/PrivacyItem;", "", "privacyType", "Lcom/coloros/systemui/qs/privacy/PrivacyType;", "application", "Lcom/coloros/systemui/qs/privacy/PrivacyApplication;", "(Lcom/coloros/systemui/qs/privacy/PrivacyType;Lcom/coloros/systemui/qs/privacy/PrivacyApplication;)V", "getApplication", "()Lcom/coloros/systemui/qs/privacy/PrivacyApplication;", "getPrivacyType", "()Lcom/coloros/systemui/qs/privacy/PrivacyType;", "component1", "component2", "copy", "equals", "", NotificationStatisticUtil.NOTIFICATION_POSITION_OTHER, "hashCode", "", "toString", "", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
public final /* data */ class PrivacyItem {

    @NotNull
    private final PrivacyApplication application;

    @NotNull
    private final PrivacyType privacyType;

    @NotNull
    public static /* synthetic */ PrivacyItem copy$default(PrivacyItem privacyItem, PrivacyType privacyType, PrivacyApplication privacyApplication, int i, Object obj) {
        if ((i & 1) != 0) {
            privacyType = privacyItem.privacyType;
        }
        if ((i & 2) != 0) {
            privacyApplication = privacyItem.application;
        }
        return privacyItem.copy(privacyType, privacyApplication);
    }

    @NotNull
    /* JADX INFO: renamed from: component1, reason: from getter */
    public final PrivacyType getPrivacyType() {
        return this.privacyType;
    }

    @NotNull
    /* JADX INFO: renamed from: component2, reason: from getter */
    public final PrivacyApplication getApplication() {
        return this.application;
    }

    @NotNull
    public final PrivacyItem copy(@NotNull PrivacyType privacyType, @NotNull PrivacyApplication application) {
        Intrinsics.checkParameterIsNotNull(privacyType, "privacyType");
        Intrinsics.checkParameterIsNotNull(application, "application");
        return new PrivacyItem(privacyType, application);
    }

    public boolean equals(@Nullable Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof PrivacyItem)) {
            return false;
        }
        PrivacyItem privacyItem = (PrivacyItem) other;
        return Intrinsics.areEqual(this.privacyType, privacyItem.privacyType) && Intrinsics.areEqual(this.application, privacyItem.application);
    }

    public int hashCode() {
        PrivacyType privacyType = this.privacyType;
        int iHashCode = (privacyType != null ? privacyType.hashCode() : 0) * 31;
        PrivacyApplication privacyApplication = this.application;
        return iHashCode + (privacyApplication != null ? privacyApplication.hashCode() : 0);
    }

    @NotNull
    public String toString() {
        return "PrivacyItem(privacyType=" + this.privacyType + ", application=" + this.application + NavigationBarInflaterView.KEY_CODE_END;
    }

    public PrivacyItem(@NotNull PrivacyType privacyType, @NotNull PrivacyApplication application) {
        Intrinsics.checkParameterIsNotNull(privacyType, "privacyType");
        Intrinsics.checkParameterIsNotNull(application, "application");
        this.privacyType = privacyType;
        this.application = application;
    }

    @NotNull
    public final PrivacyType getPrivacyType() {
        return this.privacyType;
    }

    @NotNull
    public final PrivacyApplication getApplication() {
        return this.application;
    }
}
