package com.coloros.systemui.statusbar.policy;

import android.content.Context;
import com.android.systemui.R;
import com.coloros.systemui.common.observer.AbstractObserver;
import com.coloros.systemui.common.settingsvalue.CommonSettingsValueProxy;
import com.coloros.systemui.statusbar.observer.WifiTechnicalStandardObserver;
import com.coloros.systemui.statusbar.utils.WifiUtils;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/* JADX INFO: compiled from: WifiSignalControllerEx.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(bv = {1, 0, 3}, d1 = {"\u0000A\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010!\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0010*\u0001\u0012\u0018\u0000 $2\u00020\u0001:\u0002#$B\u000f\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u000e\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\bJ\u0016\u0010\u0014\u001a\u00020\u00152\f\u0010\u0016\u001a\b\u0012\u0004\u0012\u00020\b0\u0007H\u0002J\u0006\u0010\u0017\u001a\u00020\u000fJ\u0006\u0010\u0018\u001a\u00020\u000bJ\u000e\u0010\u0019\u001a\u00020\u000b2\u0006\u0010\u001a\u001a\u00020\u000bJ\u000e\u0010\u001b\u001a\u00020\u000b2\u0006\u0010\u001c\u001a\u00020\u000bJ\u0006\u0010\u001d\u001a\u00020\u0015J\u000e\u0010\u001e\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\bJ\u0016\u0010\u001e\u001a\u00020\u00152\f\u0010\u0016\u001a\b\u0012\u0004\u0012\u00020\b0\u0007H\u0002J\u000e\u0010\u001f\u001a\u00020\u00152\u0006\u0010\u001a\u001a\u00020\u000bJ \u0010 \u001a\u00020\u00152\b\u0010\u0002\u001a\u0004\u0018\u00010\u00032\u0006\u0010!\u001a\u00020\u000f2\u0006\u0010\"\u001a\u00020\u000bR\u001a\u0010\u0005\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\b0\u00070\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0003X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0011\u001a\u00020\u0012X\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u0013¨\u0006%"}, d2 = {"Lcom/coloros/systemui/statusbar/policy/WifiSignalControllerEx;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "mCallbacks", "", "Ljava/lang/ref/WeakReference;", "Lcom/coloros/systemui/statusbar/policy/WifiSignalControllerEx$Callback;", "mContext", "mLastWifiDouble", "", "mLastWifiToData", "mWifiDouble", "mWifiLeftIcon", "", "mWifiTechnicalOn", "mWifiTechnicalStandardObserver", "com/coloros/systemui/statusbar/policy/WifiSignalControllerEx$mWifiTechnicalStandardObserver$1", "Lcom/coloros/systemui/statusbar/policy/WifiSignalControllerEx$mWifiTechnicalStandardObserver$1;", "addCallback", "", "callback", "getWifiLeftIcon", "isWifiDouble", "isWifiDoubleChanged", "wifiDouble", "isWifiToDataChanged", "wifiToData", "onDestroy", "removeCallback", "setWifiDouble", "setWifiLeftIconState", "wifiGenerationVersion", "isReady", "Callback", "Companion", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
public final class WifiSignalControllerEx {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final String TAG = "WifiSignalControllerEx";
    private static final int WIFI_GENERATION_4 = 4;
    private static final int WIFI_GENERATION_5 = 5;
    private static final int WIFI_GENERATION_6 = 6;
    private static volatile WifiSignalControllerEx sInstance;
    private final List<WeakReference<Callback>> mCallbacks;
    private Context mContext;
    private boolean mLastWifiDouble;
    private boolean mLastWifiToData;
    private boolean mWifiDouble;
    private int mWifiLeftIcon;
    private boolean mWifiTechnicalOn;
    private final WifiSignalControllerEx$mWifiTechnicalStandardObserver$1 mWifiTechnicalStandardObserver;

    /* JADX INFO: compiled from: WifiSignalControllerEx.kt */
    @Metadata(bv = {1, 0, 3}, d1 = {"\u0000\u0010\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\bf\u0018\u00002\u00020\u0001J\b\u0010\u0002\u001a\u00020\u0003H&¨\u0006\u0004"}, d2 = {"Lcom/coloros/systemui/statusbar/policy/WifiSignalControllerEx$Callback;", "", "onWifiTechnicalStandardChange", "", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
    public interface Callback {
        void onWifiTechnicalStandardChange();
    }

    /* JADX INFO: compiled from: WifiSignalControllerEx.kt */
    @Metadata(bv = {1, 0, 3}, d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u000e\u0010\u000b\u001a\u00020\n2\u0006\u0010\f\u001a\u00020\rR\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u0004\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u000e"}, d2 = {"Lcom/coloros/systemui/statusbar/policy/WifiSignalControllerEx$Companion;", "", "()V", "TAG", "", "WIFI_GENERATION_4", "", "WIFI_GENERATION_5", "WIFI_GENERATION_6", "sInstance", "Lcom/coloros/systemui/statusbar/policy/WifiSignalControllerEx;", "getInstance", "context", "Landroid/content/Context;", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
    public static final class Companion {
        private Companion() {
        }

        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        @NotNull
        public final WifiSignalControllerEx getInstance(@NotNull Context context) {
            Intrinsics.checkParameterIsNotNull(context, "context");
            if (WifiSignalControllerEx.sInstance == null) {
                synchronized (WifiSignalControllerEx.class) {
                    if (WifiSignalControllerEx.sInstance == null) {
                        WifiSignalControllerEx.sInstance = new WifiSignalControllerEx(context, null);
                    }
                    Unit unit = Unit.INSTANCE;
                }
            }
            WifiSignalControllerEx wifiSignalControllerEx = WifiSignalControllerEx.sInstance;
            if (wifiSignalControllerEx == null) {
                Intrinsics.throwNpe();
            }
            return wifiSignalControllerEx;
        }
    }

    /* JADX WARN: Type inference failed for: r2v3, types: [com.coloros.systemui.statusbar.policy.WifiSignalControllerEx$mWifiTechnicalStandardObserver$1] */
    private WifiSignalControllerEx(Context context) {
        this.mContext = context;
        this.mCallbacks = new ArrayList();
        this.mWifiTechnicalStandardObserver = new WifiTechnicalStandardObserver() { // from class: com.coloros.systemui.statusbar.policy.WifiSignalControllerEx$mWifiTechnicalStandardObserver$1
            @Override // com.coloros.systemui.common.observer.AbstractObserver
            protected void onChange(boolean selfChange) {
                super.onChange(selfChange);
                WifiSignalControllerEx wifiSignalControllerEx = this.this$0;
                wifiSignalControllerEx.mWifiTechnicalOn = CommonSettingsValueProxy.getWifiTechnicalStandardState(wifiSignalControllerEx.mContext) == 1;
                Iterator it = this.this$0.mCallbacks.iterator();
                while (it.hasNext()) {
                    WifiSignalControllerEx.Callback callback = (WifiSignalControllerEx.Callback) ((WeakReference) it.next()).get();
                    if (callback != null) {
                        callback.onWifiTechnicalStandardChange();
                    }
                }
            }
        };
        register(this.mContext, true);
    }

    public /* synthetic */ WifiSignalControllerEx(Context context, DefaultConstructorMarker defaultConstructorMarker) {
        this(context);
    }

    /* JADX INFO: renamed from: getWifiLeftIcon, reason: from getter */
    public final int getMWifiLeftIcon() {
        return this.mWifiLeftIcon;
    }

    public final void setWifiDouble(boolean wifiDouble) {
        this.mWifiDouble = wifiDouble;
    }

    /* JADX INFO: renamed from: isWifiDouble, reason: from getter */
    public final boolean getMWifiDouble() {
        return this.mWifiDouble;
    }

    public final boolean isWifiDoubleChanged(boolean wifiDouble) {
        if (this.mLastWifiDouble == wifiDouble) {
            return false;
        }
        this.mLastWifiDouble = wifiDouble;
        return true;
    }

    public final boolean isWifiToDataChanged(boolean wifiToData) {
        if (this.mLastWifiToData == wifiToData) {
            return false;
        }
        this.mLastWifiToData = wifiToData;
        return true;
    }

    public final void setWifiLeftIconState(@Nullable Context context, int wifiGenerationVersion, boolean isReady) {
        if (this.mWifiDouble) {
            this.mWifiLeftIcon = R.drawable.stat_signal_wifi_double;
        } else if (WifiUtils.INSTANCE.isPassPointAp(context)) {
            this.mWifiLeftIcon = R.drawable.stat_signal_wifi_passpoint;
        } else {
            this.mWifiLeftIcon = 0;
        }
    }

    private final void addCallback(WeakReference<Callback> callback) {
        this.mCallbacks.add(callback);
    }

    private final void removeCallback(final WeakReference<Callback> callback) {
        this.mCallbacks.removeIf(new Predicate<WeakReference<Callback>>() { // from class: com.coloros.systemui.statusbar.policy.WifiSignalControllerEx.removeCallback.1
            @Override // java.util.function.Predicate
            public final boolean test(@NotNull WeakReference<Callback> it) {
                Intrinsics.checkParameterIsNotNull(it, "it");
                Callback callback2 = it.get();
                if (callback2 != null) {
                    return callback2.equals(callback.get());
                }
                return true;
            }
        });
    }

    public final void addCallback(@NotNull Callback callback) {
        Intrinsics.checkParameterIsNotNull(callback, "callback");
        addCallback(new WeakReference<>(callback));
    }

    public final void removeCallback(@NotNull Callback callback) {
        Intrinsics.checkParameterIsNotNull(callback, "callback");
        removeCallback(new WeakReference<>(callback));
    }

    public final void onDestroy() {
        this.mCallbacks.clear();
        AbstractObserver.unregister(this.mContext, this.mWifiTechnicalStandardObserver);
        sInstance = (WifiSignalControllerEx) null;
    }
}
