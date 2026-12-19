package com.coloros.systemui.statusbar.helper;

import android.content.Intent;
import android.content.IntentFilter;
import com.android.settingslib.SliceBroadcastRelay;
import com.coloros.backup.sdk.v2.common.utils.Constants;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.statusbar.policy.helper.IBatteryControllerHelper;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/* JADX INFO: compiled from: BatteryControllerHelperImpl.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(bv = {1, 0, 3}, d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0007\u0018\u0000 \u00152\u00020\u0001:\u0001\u0015B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000bH\u0016J\b\u0010\f\u001a\u00020\u0004H\u0016J\u0010\u0010\r\u001a\u00020\t2\u0006\u0010\u000e\u001a\u00020\u000fH\u0016J\u0010\u0010\u0010\u001a\u00020\t2\u0006\u0010\u000e\u001a\u00020\u000fH\u0016J\u0010\u0010\u0011\u001a\u00020\u00062\u0006\u0010\u000e\u001a\u00020\u000fH\u0016J\b\u0010\u0012\u001a\u00020\u0006H\u0016J\b\u0010\u0013\u001a\u00020\u0006H\u0016J\b\u0010\u0014\u001a\u00020\tH\u0016R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0016"}, d2 = {"Lcom/coloros/systemui/statusbar/helper/BatteryControllerHelperImpl;", "Lcom/coloros/systemui/statusbar/policy/helper/IBatteryControllerHelper;", "()V", "mChargerTechnology", "", "mWirelessCharging", "", "mWirelessChargingReverse", "addBroadcastAction", "", SliceBroadcastRelay.EXTRA_FILTER, "Landroid/content/IntentFilter;", "getChargerTechnology", "handleBroadcast", Constants.MessagerConstants.INTENT_KEY, "Landroid/content/Intent;", "handleWirelessBroadcast", "isCharging", "isWirelessCharging", "isWirelessChargingRevers", "onDestroy", "Companion", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
public final class BatteryControllerHelperImpl implements IBatteryControllerHelper {
    private static final String ACTION_ADDITIONAL_BATTERY_CHANGED = "android.intent.action.ADDITIONAL_BATTERY_CHANGED";
    private static final String ACTION_EXTRA_CHARGE_TECHNOLOGY = "chargertechnology";
    private static final String ACTION_EXTRA_NOTIFY_CODE = "notifycode";
    private static final String ACTION_EXTRA_WIRELESS_REVERSE_CHG_TYPE = "wireless_reverse_chg_type";

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final int NOTIFY_ADAPTER_VAC_HIGH = 2;
    private static final int NOTIFY_BATTERY_PLATE_POOR_CONTACT = 32;
    private static final int NOTIFY_HIGH_TEMP_NOT_FULL = 1024;
    private static final int NOTIFY_LOW_TEMP_NOT_FULL = 2048;
    private static final String TAG = "BatteryControllerHelperImpl";
    private static final int WIRELESS_REVERSE = 1;
    private static volatile IBatteryControllerHelper sInstance;
    private int mChargerTechnology;
    private boolean mWirelessCharging;
    private boolean mWirelessChargingReverse;

    private BatteryControllerHelperImpl() {
    }

    public /* synthetic */ BatteryControllerHelperImpl(DefaultConstructorMarker defaultConstructorMarker) {
        this();
    }

    /* JADX INFO: compiled from: BatteryControllerHelperImpl.kt */
    @Metadata(bv = {1, 0, 3}, d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0010\b\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\b\u0010\u0014\u001a\u00020\u0015H\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\tX\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\tX\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\tX\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\tX\u0082T¢\u0006\u0002\n\u0000R\u0013\u0010\u000f\u001a\u0004\u0018\u00010\u00108F¢\u0006\u0006\u001a\u0004\b\u0011\u0010\u0012R\u0010\u0010\u0013\u001a\u0004\u0018\u00010\u0010X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0016"}, d2 = {"Lcom/coloros/systemui/statusbar/helper/BatteryControllerHelperImpl$Companion;", "", "()V", "ACTION_ADDITIONAL_BATTERY_CHANGED", "", "ACTION_EXTRA_CHARGE_TECHNOLOGY", "ACTION_EXTRA_NOTIFY_CODE", "ACTION_EXTRA_WIRELESS_REVERSE_CHG_TYPE", "NOTIFY_ADAPTER_VAC_HIGH", "", "NOTIFY_BATTERY_PLATE_POOR_CONTACT", "NOTIFY_HIGH_TEMP_NOT_FULL", "NOTIFY_LOW_TEMP_NOT_FULL", "TAG", "WIRELESS_REVERSE", "instance", "Lcom/coloros/systemui/statusbar/policy/helper/IBatteryControllerHelper;", "getInstance", "()Lcom/coloros/systemui/statusbar/policy/helper/IBatteryControllerHelper;", "sInstance", "resetInstance", "", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
    public static final class Companion {
        private Companion() {
        }

        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        @Nullable
        public final IBatteryControllerHelper getInstance() {
            if (BatteryControllerHelperImpl.sInstance == null) {
                synchronized (BatteryControllerHelperImpl.class) {
                    if (BatteryControllerHelperImpl.sInstance == null) {
                        BatteryControllerHelperImpl.sInstance = new BatteryControllerHelperImpl(null);
                    }
                    Unit unit = Unit.INSTANCE;
                }
            }
            return BatteryControllerHelperImpl.sInstance;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final void resetInstance() {
            BatteryControllerHelperImpl.sInstance = (IBatteryControllerHelper) null;
        }
    }

    @Override // com.coloros.systemui.statusbar.policy.helper.IBatteryControllerHelper
    /* JADX INFO: renamed from: isWirelessCharging, reason: from getter */
    public boolean getMWirelessCharging() {
        return this.mWirelessCharging;
    }

    @Override // com.coloros.systemui.statusbar.policy.helper.IBatteryControllerHelper
    /* JADX INFO: renamed from: isWirelessChargingRevers, reason: from getter */
    public boolean getMWirelessChargingReverse() {
        return this.mWirelessChargingReverse;
    }

    @Override // com.coloros.systemui.statusbar.policy.helper.IBatteryControllerHelper
    /* JADX INFO: renamed from: getChargerTechnology, reason: from getter */
    public int getMChargerTechnology() {
        return this.mChargerTechnology;
    }

    @Override // com.coloros.systemui.statusbar.policy.helper.IBatteryControllerHelper
    public boolean isCharging(@NotNull Intent intent) {
        Intrinsics.checkParameterIsNotNull(intent, "intent");
        boolean z = intent.getIntExtra("plugged", 0) != 0;
        int intExtra = intent.getIntExtra("status", 1);
        int intExtra2 = intent.getIntExtra(ACTION_EXTRA_NOTIFY_CODE, 0);
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "pluggedIn = " + z + ", status = " + intExtra + ", notifyCode = " + intExtra2);
        return (!z || (intExtra == 5 && (intExtra2 & 1024) != 1024 && (intExtra2 & 2048) != 2048) || ((intExtra2 & 2) != 0 || (intExtra2 & 32) != 0)) ? false : true;
    }

    @Override // com.coloros.systemui.statusbar.policy.helper.IBatteryControllerHelper
    public void addBroadcastAction(@NotNull IntentFilter filter) {
        Intrinsics.checkParameterIsNotNull(filter, "filter");
        filter.addAction("android.intent.action.ADDITIONAL_BATTERY_CHANGED");
    }

    @Override // com.coloros.systemui.statusbar.policy.helper.IBatteryControllerHelper
    public void handleBroadcast(@NotNull Intent intent) {
        Intrinsics.checkParameterIsNotNull(intent, "intent");
        if (Intrinsics.areEqual("android.intent.action.ADDITIONAL_BATTERY_CHANGED", intent.getAction())) {
            this.mChargerTechnology = intent.getIntExtra(ACTION_EXTRA_CHARGE_TECHNOLOGY, 0);
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "mChargerTechnology = " + this.mChargerTechnology);
        }
    }

    @Override // com.coloros.systemui.statusbar.policy.helper.IBatteryControllerHelper
    public void handleWirelessBroadcast(@NotNull Intent intent) {
        Intrinsics.checkParameterIsNotNull(intent, "intent");
        this.mWirelessCharging = intent.getIntExtra("plugged", 0) == 4;
        this.mWirelessChargingReverse = 1 == intent.getIntExtra(ACTION_EXTRA_WIRELESS_REVERSE_CHG_TYPE, 0);
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "mWirelessCharging = " + this.mWirelessCharging + " ,mWirelessChargingReverse = " + this.mWirelessChargingReverse + " ,ACTION_EXTRA_CHARGE_PLUGGED = " + intent.getIntExtra("plugged", 0) + " ,ACTION_EXTRA_WIRELESS_REVERSE_CHG_TYPE = " + intent.getIntExtra(ACTION_EXTRA_WIRELESS_REVERSE_CHG_TYPE, 0));
    }

    @Override // com.coloros.systemui.statusbar.policy.helper.IBatteryControllerHelper
    public void onDestroy() {
        INSTANCE.resetInstance();
    }
}
