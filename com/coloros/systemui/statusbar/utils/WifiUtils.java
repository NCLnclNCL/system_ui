package com.coloros.systemui.statusbar.utils;

import android.content.Context;
import android.net.NetworkInfo;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.provider.Settings;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import java.lang.reflect.Method;
import kotlin.Metadata;
import kotlin.TypeCastException;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/* JADX INFO: compiled from: WifiUtils.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(bv = {1, 0, 3}, d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0000\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0012\u0010\r\u001a\u0004\u0018\u00010\u000e2\u0006\u0010\u000f\u001a\u00020\u0010H\u0002J\u0012\u0010\u0011\u001a\u0004\u0018\u00010\f2\u0006\u0010\u000f\u001a\u00020\u0010H\u0002J\u0010\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u000f\u001a\u00020\u0010H\u0002J\u0010\u0010\u0014\u001a\u00020\u00132\u0006\u0010\u000f\u001a\u00020\u0010H\u0002J\u0010\u0010\u0015\u001a\u00020\u00132\b\u0010\u000f\u001a\u0004\u0018\u00010\u0010J\u0010\u0010\u0016\u001a\u00020\u00132\b\u0010\u000f\u001a\u0004\u0018\u00010\u0010J\u0010\u0010\u0017\u001a\u00020\u00132\u0006\u0010\u000f\u001a\u00020\u0010H\u0002J\u0018\u0010\u0018\u001a\u00020\u00132\u0006\u0010\u0019\u001a\u00020\u00042\b\u0010\u001a\u001a\u0004\u0018\u00010\u001bR\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u0010\u0010\u000b\u001a\u0004\u0018\u00010\fX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u001c"}, d2 = {"Lcom/coloros/systemui/statusbar/utils/WifiUtils;", "", "()V", "DUAL_STA_SETTINGS_ENABLED", "", "DUAL_STA_STATE_ENABLED", "", "PASSPOINT_STATE", "PASSPOINT_STATE_DISABLED", "PASSPOINT_STATE_ENABLED", "TAG", "sWifiManager", "Landroid/net/wifi/WifiManager;", "getOppoSta2ConnectionInfo", "Landroid/net/wifi/WifiInfo;", "context", "Landroid/content/Context;", "getWifiManagerInstance", "isDualStaEnabled", "", "isDualStaSupport", "isDualWifiConnected", "isPassPointAp", "isPasspointStateEnabled", "isWifiStateConnected", "tag", "info", "Landroid/net/NetworkInfo;", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
public final class WifiUtils {
    private static final String DUAL_STA_SETTINGS_ENABLED = "dual_sta_switch_on";
    private static final int DUAL_STA_STATE_ENABLED = 1;
    public static final WifiUtils INSTANCE = new WifiUtils();
    private static final String PASSPOINT_STATE = "wifi_passpoint_enabled_state";
    private static final int PASSPOINT_STATE_DISABLED = 0;
    private static final int PASSPOINT_STATE_ENABLED = 1;
    private static final String TAG = "WifiUtils";
    private static WifiManager sWifiManager;

    private WifiUtils() {
    }

    private final WifiManager getWifiManagerInstance(Context context) {
        WifiManager wifiManager = sWifiManager;
        if (wifiManager != null) {
            return wifiManager;
        }
        Context applicationContext = context.getApplicationContext();
        if (applicationContext != null) {
            Object systemService = applicationContext.getSystemService("wifi");
            if (systemService == null) {
                throw new TypeCastException("null cannot be cast to non-null type android.net.wifi.WifiManager");
            }
            sWifiManager = (WifiManager) systemService;
        } else {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "getWifiManagerInstance, application = null.");
        }
        return sWifiManager;
    }

    public final boolean isWifiStateConnected(@NotNull String tag, @Nullable NetworkInfo info) {
        Intrinsics.checkParameterIsNotNull(tag, "tag");
        if (info == null) {
            return false;
        }
        LogUtil.normal(LogUtil.TAG_STATUSBAR, tag, "isWifiStateConnected, info= " + info);
        return info.getType() == 1 && info.getDetailedState() == NetworkInfo.DetailedState.CONNECTED;
    }

    private final boolean isDualStaEnabled(Context context) {
        try {
            return Settings.Global.getInt(context.getContentResolver(), DUAL_STA_SETTINGS_ENABLED, 1) == 1;
        } catch (Exception e) {
            LogUtil.trace(LogUtil.TAG_STATUSBAR, TAG, "isDualStaEnabled, exception= ", e);
            return false;
        }
    }

    private final boolean isDualStaSupport(Context context) {
        boolean zBooleanValue;
        WifiManager wifiManagerInstance = getWifiManagerInstance(context);
        if (wifiManagerInstance == null) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "isDualStaSupport, wifimanager = null.");
            return false;
        }
        try {
            Method method = wifiManagerInstance.getClass().getMethod("isDualStaSupported", new Class[0]);
            if (method != null) {
                Object objInvoke = method.invoke(wifiManagerInstance, new Object[0]);
                if (objInvoke == null) {
                    throw new TypeCastException("null cannot be cast to non-null type kotlin.Boolean");
                }
                zBooleanValue = ((Boolean) objInvoke).booleanValue();
            } else {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "isDualStaSupport，not found method");
                zBooleanValue = false;
            }
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "isDualStaSupport, supported = " + zBooleanValue);
            return zBooleanValue;
        } catch (Error e) {
            LogUtil.trace(LogUtil.TAG_STATUSBAR, TAG, "isDualStaSupport, error= ", e);
            return false;
        } catch (Exception e2) {
            LogUtil.trace(LogUtil.TAG_STATUSBAR, TAG, "isDualStaSupport, exception= ", e2);
            return false;
        }
    }

    public final boolean isDualWifiConnected(@Nullable Context context) {
        WifiManager wifiManagerInstance;
        if (context != null && (wifiManagerInstance = getWifiManagerInstance(context)) != null) {
            try {
                if (isDualStaSupport(context) && isDualStaEnabled(context)) {
                    WifiInfo connectionInfo = wifiManagerInstance.getConnectionInfo();
                    WifiInfo oppoSta2ConnectionInfo = getOppoSta2ConnectionInfo(context);
                    if (connectionInfo != null && oppoSta2ConnectionInfo != null && (!Intrinsics.areEqual("<unknown ssid>", oppoSta2ConnectionInfo.getSSID()))) {
                        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "isDualWifiConnected = true");
                        return true;
                    }
                }
            } catch (Exception e) {
                LogUtil.trace(LogUtil.TAG_STATUSBAR, TAG, "isDualWifiConnected, exception= ", e);
            }
        }
        return false;
    }

    private final WifiInfo getOppoSta2ConnectionInfo(Context context) {
        WifiManager wifiManagerInstance = getWifiManagerInstance(context);
        if (wifiManagerInstance == null) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "getOppoSta2ConnectionInfo, wifimanager = null.");
            return null;
        }
        try {
            WifiInfo wifiInfo = (WifiInfo) null;
            Method method = wifiManagerInstance.getClass().getMethod("getOppoSta2ConnectionInfo", new Class[0]);
            if (method != null) {
                Object objInvoke = method.invoke(wifiManagerInstance, new Object[0]);
                if (objInvoke == null) {
                    throw new TypeCastException("null cannot be cast to non-null type android.net.wifi.WifiInfo");
                }
                wifiInfo = (WifiInfo) objInvoke;
            } else {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "getOppoSta2ConnectionInfo, not found method");
            }
            StringBuilder sb = new StringBuilder();
            sb.append("getOppoSta2ConnectionInfo, info = ");
            if (wifiInfo == null) {
                Intrinsics.throwNpe();
            }
            sb.append(wifiInfo);
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, sb.toString());
            return wifiInfo;
        } catch (Error e) {
            LogUtil.trace(LogUtil.TAG_STATUSBAR, TAG, "getOppoSta2ConnectionInfo. error = ", e);
            return null;
        } catch (Exception e2) {
            LogUtil.trace(LogUtil.TAG_STATUSBAR, TAG, "getOppoSta2ConnectionInfo, exception = ", e2);
            return null;
        }
    }

    private final boolean isPasspointStateEnabled(Context context) {
        return Settings.Global.getInt(context.getContentResolver(), PASSPOINT_STATE, 1) == 1;
    }

    public final boolean isPassPointAp(@Nullable Context context) {
        if (FeatureOption.isOppoVersionExp()) {
            return false;
        }
        if (context == null) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "Context is null isPasspointAp.");
            return false;
        }
        if (!isPasspointStateEnabled(context)) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "isPasspointStateEnabled = false");
            return false;
        }
        WifiManager wifiManagerInstance = getWifiManagerInstance(context);
        if (wifiManagerInstance == null) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "getOppoSta2ConnectionInfo, wifimanager = null.");
            return false;
        }
        WifiInfo connectionInfo = wifiManagerInstance.getConnectionInfo();
        boolean zIsPasspointAp = connectionInfo != null ? connectionInfo.isPasspointAp() : false;
        LogUtil.internal(LogUtil.TAG_STATUSBAR, TAG, "isPassPointAp = " + zIsPasspointAp);
        return zIsPasspointAp;
    }
}
