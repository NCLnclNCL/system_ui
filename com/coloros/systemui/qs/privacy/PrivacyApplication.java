package com.coloros.systemui.qs.privacy;

import android.R;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.os.UserHandle;
import android.util.IconDrawableFactory;
import androidx.slice.compat.SliceProviderCompat;
import com.coloros.systemui.notification.smallApp.SmallApp;
import com.coloros.systemui.notification.util.NotificationStatisticUtil;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Metadata;
import kotlin.TypeCastException;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KProperty;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/* JADX INFO: compiled from: PrivacyItem.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(bv = {1, 0, 3}, d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0010\u000f\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u000b\n\u0002\u0018\u0002\n\u0002\b\r\n\u0002\u0010\u000b\n\u0002\u0010\u0000\n\u0002\b\u0003\b\u0086\b\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\u0011\u0010\u001d\u001a\u00020\u00052\u0006\u0010\u001e\u001a\u00020\u0000H\u0096\u0002J\t\u0010\u001f\u001a\u00020\u0003HÆ\u0003J\t\u0010 \u001a\u00020\u0005HÆ\u0003J\t\u0010!\u001a\u00020\u0007HÆ\u0003J'\u0010\"\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u0007HÆ\u0001J\u0013\u0010#\u001a\u00020$2\b\u0010\u001e\u001a\u0004\u0018\u00010%HÖ\u0003J\t\u0010&\u001a\u00020\u0005HÖ\u0001J\b\u0010'\u001a\u00020\u0003H\u0016R\u001d\u0010\t\u001a\u0004\u0018\u00010\n8BX\u0082\u0084\u0002¢\u0006\f\n\u0004\b\r\u0010\u000e\u001a\u0004\b\u000b\u0010\fR\u001b\u0010\u000f\u001a\u00020\u00038FX\u0086\u0084\u0002¢\u0006\f\n\u0004\b\u0012\u0010\u000e\u001a\u0004\b\u0010\u0010\u0011R\u0011\u0010\u0006\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0014R\u001b\u0010\u0015\u001a\u00020\u00168FX\u0086\u0084\u0002¢\u0006\f\n\u0004\b\u0019\u0010\u000e\u001a\u0004\b\u0017\u0010\u0018R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001a\u0010\u0011R\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u001c¨\u0006("}, d2 = {"Lcom/coloros/systemui/qs/privacy/PrivacyApplication;", "", "packageName", "", SliceProviderCompat.EXTRA_UID, "", "context", "Landroid/content/Context;", "(Ljava/lang/String;ILandroid/content/Context;)V", "applicationInfo", "Landroid/content/pm/ApplicationInfo;", "getApplicationInfo", "()Landroid/content/pm/ApplicationInfo;", "applicationInfo$delegate", "Lkotlin/Lazy;", "applicationName", "getApplicationName", "()Ljava/lang/String;", "applicationName$delegate", "getContext", "()Landroid/content/Context;", SmallApp.ICON, "Landroid/graphics/drawable/Drawable;", "getIcon", "()Landroid/graphics/drawable/Drawable;", "icon$delegate", "getPackageName", "getUid", "()I", "compareTo", NotificationStatisticUtil.NOTIFICATION_POSITION_OTHER, "component1", "component2", "component3", "copy", "equals", "", "", "hashCode", "toString", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
public final /* data */ class PrivacyApplication implements Comparable<PrivacyApplication> {
    static final /* synthetic */ KProperty[] $$delegatedProperties = {Reflection.property1(new PropertyReference1Impl(Reflection.getOrCreateKotlinClass(PrivacyApplication.class), "applicationInfo", "getApplicationInfo()Landroid/content/pm/ApplicationInfo;")), Reflection.property1(new PropertyReference1Impl(Reflection.getOrCreateKotlinClass(PrivacyApplication.class), SmallApp.ICON, "getIcon()Landroid/graphics/drawable/Drawable;")), Reflection.property1(new PropertyReference1Impl(Reflection.getOrCreateKotlinClass(PrivacyApplication.class), "applicationName", "getApplicationName()Ljava/lang/String;"))};

    /* JADX INFO: renamed from: applicationInfo$delegate, reason: from kotlin metadata */
    private final Lazy applicationInfo;

    /* JADX INFO: renamed from: applicationName$delegate, reason: from kotlin metadata */
    @NotNull
    private final Lazy applicationName;

    @NotNull
    private final Context context;

    /* JADX INFO: renamed from: icon$delegate, reason: from kotlin metadata */
    @NotNull
    private final Lazy icon;

    @NotNull
    private final String packageName;
    private final int uid;

    @NotNull
    public static /* synthetic */ PrivacyApplication copy$default(PrivacyApplication privacyApplication, String str, int i, Context context, int i2, Object obj) {
        if ((i2 & 1) != 0) {
            str = privacyApplication.packageName;
        }
        if ((i2 & 2) != 0) {
            i = privacyApplication.uid;
        }
        if ((i2 & 4) != 0) {
            context = privacyApplication.context;
        }
        return privacyApplication.copy(str, i, context);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final ApplicationInfo getApplicationInfo() {
        Lazy lazy = this.applicationInfo;
        KProperty kProperty = $$delegatedProperties[0];
        return (ApplicationInfo) lazy.getValue();
    }

    @NotNull
    /* JADX INFO: renamed from: component1, reason: from getter */
    public final String getPackageName() {
        return this.packageName;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final int getUid() {
        return this.uid;
    }

    @NotNull
    /* JADX INFO: renamed from: component3, reason: from getter */
    public final Context getContext() {
        return this.context;
    }

    @NotNull
    public final PrivacyApplication copy(@NotNull String packageName, int uid, @NotNull Context context) {
        Intrinsics.checkParameterIsNotNull(packageName, "packageName");
        Intrinsics.checkParameterIsNotNull(context, "context");
        return new PrivacyApplication(packageName, uid, context);
    }

    public boolean equals(@Nullable Object other) {
        if (this != other) {
            if (other instanceof PrivacyApplication) {
                PrivacyApplication privacyApplication = (PrivacyApplication) other;
                if (Intrinsics.areEqual(this.packageName, privacyApplication.packageName)) {
                    if (!(this.uid == privacyApplication.uid) || !Intrinsics.areEqual(this.context, privacyApplication.context)) {
                    }
                }
            }
            return false;
        }
        return true;
    }

    @NotNull
    public final String getApplicationName() {
        Lazy lazy = this.applicationName;
        KProperty kProperty = $$delegatedProperties[2];
        return (String) lazy.getValue();
    }

    @NotNull
    public final Drawable getIcon() {
        Lazy lazy = this.icon;
        KProperty kProperty = $$delegatedProperties[1];
        return (Drawable) lazy.getValue();
    }

    public int hashCode() {
        String str = this.packageName;
        int iHashCode = (((str != null ? str.hashCode() : 0) * 31) + Integer.hashCode(this.uid)) * 31;
        Context context = this.context;
        return iHashCode + (context != null ? context.hashCode() : 0);
    }

    public PrivacyApplication(@NotNull String packageName, int i, @NotNull Context context) {
        Intrinsics.checkParameterIsNotNull(packageName, "packageName");
        Intrinsics.checkParameterIsNotNull(context, "context");
        this.packageName = packageName;
        this.uid = i;
        this.context = context;
        this.applicationInfo = LazyKt.lazy(new Function0<ApplicationInfo>() { // from class: com.coloros.systemui.qs.privacy.PrivacyApplication$applicationInfo$2
            {
                super(0);
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // kotlin.jvm.functions.Function0
            @Nullable
            public final ApplicationInfo invoke() {
                try {
                    return this.this$0.getContext().createPackageContextAsUser(this.this$0.getPackageName(), 0, UserHandle.getUserHandleForUid(this.this$0.getUid())).getPackageManager().getApplicationInfo(this.this$0.getPackageName(), 0);
                } catch (PackageManager.NameNotFoundException unused) {
                    return null;
                }
            }
        });
        this.icon = LazyKt.lazy(new Function0<Drawable>() { // from class: com.coloros.systemui.qs.privacy.PrivacyApplication$icon$2
            {
                super(0);
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // kotlin.jvm.functions.Function0
            public final Drawable invoke() {
                Drawable badgedIcon;
                ApplicationInfo applicationInfo = this.this$0.getApplicationInfo();
                if (applicationInfo != null) {
                    try {
                        badgedIcon = IconDrawableFactory.newInstance(this.this$0.getContext(), true).getBadgedIcon(applicationInfo, UserHandle.getUserId(this.this$0.getUid()));
                    } catch (Exception unused) {
                        badgedIcon = null;
                    }
                    if (badgedIcon != null) {
                        return badgedIcon;
                    }
                }
                return this.this$0.getContext().getDrawable(R.drawable.sym_def_app_icon);
            }
        });
        this.applicationName = LazyKt.lazy(new Function0<String>() { // from class: com.coloros.systemui.qs.privacy.PrivacyApplication$applicationName$2
            {
                super(0);
            }

            @Override // kotlin.jvm.functions.Function0
            @NotNull
            public final String invoke() {
                ApplicationInfo applicationInfo = this.this$0.getApplicationInfo();
                if (applicationInfo != null) {
                    CharSequence applicationLabel = this.this$0.getContext().getPackageManager().getApplicationLabel(applicationInfo);
                    if (applicationLabel == null) {
                        throw new TypeCastException("null cannot be cast to non-null type kotlin.String");
                    }
                    String str = (String) applicationLabel;
                    if (str != null) {
                        return str;
                    }
                }
                return this.this$0.getPackageName();
            }
        });
    }

    @NotNull
    public final Context getContext() {
        return this.context;
    }

    @NotNull
    public final String getPackageName() {
        return this.packageName;
    }

    public final int getUid() {
        return this.uid;
    }

    @Override // java.lang.Comparable
    public int compareTo(@NotNull PrivacyApplication other) {
        Intrinsics.checkParameterIsNotNull(other, "other");
        return getApplicationName().compareTo(other.getApplicationName());
    }

    @NotNull
    public String toString() {
        return "PrivacyApplication(packageName=" + this.packageName + ", uid=" + this.uid + ')';
    }
}
