package com.coloros.systemui.statusbar.policy.helper;

import android.content.Intent;
import android.content.IntentFilter;
import com.android.settingslib.SliceBroadcastRelay;
import com.coloros.backup.sdk.v2.common.utils.Constants;
import kotlin.Metadata;
import org.jetbrains.annotations.NotNull;

/* JADX INFO: compiled from: IBatteryControllerHelper.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(bv = {1, 0, 3}, d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0004\bf\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&J\b\u0010\u0006\u001a\u00020\u0007H&J\u0010\u0010\b\u001a\u00020\u00032\u0006\u0010\t\u001a\u00020\nH&J\u0010\u0010\u000b\u001a\u00020\u00032\u0006\u0010\t\u001a\u00020\nH&J\u0010\u0010\f\u001a\u00020\r2\u0006\u0010\t\u001a\u00020\nH&J\b\u0010\u000e\u001a\u00020\rH&J\b\u0010\u000f\u001a\u00020\rH&J\b\u0010\u0010\u001a\u00020\u0003H&¨\u0006\u0011"}, d2 = {"Lcom/coloros/systemui/statusbar/policy/helper/IBatteryControllerHelper;", "", "addBroadcastAction", "", SliceBroadcastRelay.EXTRA_FILTER, "Landroid/content/IntentFilter;", "getChargerTechnology", "", "handleBroadcast", Constants.MessagerConstants.INTENT_KEY, "Landroid/content/Intent;", "handleWirelessBroadcast", "isCharging", "", "isWirelessCharging", "isWirelessChargingRevers", "onDestroy", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
public interface IBatteryControllerHelper {
    void addBroadcastAction(@NotNull IntentFilter filter);

    int getChargerTechnology();

    void handleBroadcast(@NotNull Intent intent);

    void handleWirelessBroadcast(@NotNull Intent intent);

    boolean isCharging(@NotNull Intent intent);

    boolean isWirelessCharging();

    boolean isWirelessChargingRevers();

    void onDestroy();
}
