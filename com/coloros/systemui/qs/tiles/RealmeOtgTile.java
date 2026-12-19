package com.coloros.systemui.qs.tiles;

import android.content.Intent;
import android.database.ContentObserver;
import android.os.Handler;
import android.os.SystemProperties;
import android.provider.Settings;
import android.text.TextUtils;
import android.widget.Toast;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSHost;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.android.systemui.statusbar.policy.BatteryController;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.notification.helper.OtgHelper;
import javax.inject.Inject;

/* JADX INFO: loaded from: classes2.dex */
public class RealmeOtgTile extends QSTileImpl<QSTile.BooleanState> {
    private static final String OTG_DRIVER_NODE_PATH = "/sys/class/power_supply/usb/otg_online";
    private static final String OTG_ENABLED = "OTG_ENABLED";
    private static final int OTG_UNIT_DEFAULT = 2;
    private static final String OTHER_SETTIND_ACTION = "oppo.intent.settings.othersettings";
    private static final String SYS_OPPO_OTG_ENABLE = "sys.oppo.otg_support";
    private static final String SYS_OPPO_OTG_SUPPORT = "persist.vendor.otg.switch";
    private static final String TAG = "RealmeOtgTile";
    private BatteryController.BatteryStateChangeCallback mCallback;
    private boolean mIsCharging;
    private boolean mIsOtgEnable;
    private boolean mListening;
    private ContentObserver mObserver;
    private int mOtgState;

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public int getMetricsCategory() {
        return 0;
    }

    @Inject
    public RealmeOtgTile(QSHost qSHost) {
        super(qSHost);
        this.mCallback = new BatteryController.BatteryStateChangeCallback() { // from class: com.coloros.systemui.qs.tiles.RealmeOtgTile.1
            @Override // com.android.systemui.statusbar.policy.BatteryController.BatteryStateChangeCallback
            public void onBatteryLevelChanged(int i, boolean z, boolean z2) {
                RealmeOtgTile.this.mIsCharging = z2;
            }
        };
        ((BatteryController) Dependency.get(BatteryController.class)).addCallback(this.mCallback);
        this.mObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.qs.tiles.RealmeOtgTile.2
            @Override // android.database.ContentObserver
            public void onChange(boolean z) {
                RealmeOtgTile.this.refreshState();
            }
        };
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public QSTile.BooleanState newTileState() {
        return new QSTile.BooleanState();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleClick() {
        if (!isOtgAvailable()) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "otg tile is unavailable to click for otg state:" + this.mOtgState);
            getHost().collapsePanels();
            makeOtgToast(this.mIsCharging);
            return;
        }
        setOtgEnable(!((QSTile.BooleanState) this.mState).value);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleUpdateState(QSTile.BooleanState booleanState, Object obj) {
        this.mIsOtgEnable = getOtgEnable();
        booleanState.label = this.mContext.getString(R.string.quick_settings_otg_label);
        booleanState.value = this.mIsOtgEnable;
        booleanState.state = booleanState.value ? 2 : 1;
        booleanState.icon = QSTileImpl.ResourceIcon.get(booleanState.value ? R.drawable.status_bar_qs_otg_active : R.drawable.status_bar_qs_otg_inactive);
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "otgState:" + this.mOtgState + " isOtgEnable:" + this.mIsOtgEnable);
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public Intent getLongClickIntent() {
        return new Intent(OTHER_SETTIND_ACTION);
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleSetListening(boolean z) {
        if (this.mListening == z) {
            return;
        }
        this.mListening = z;
        if (z) {
            this.mContext.getContentResolver().registerContentObserver(Settings.Global.getUriFor(SYS_OPPO_OTG_ENABLE), false, this.mObserver);
            refreshState();
        } else {
            this.mContext.getContentResolver().unregisterContentObserver(this.mObserver);
        }
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public CharSequence getTileLabel() {
        return this.mContext.getString(R.string.quick_settings_otg_label);
    }

    @Override // com.android.systemui.plugins.qs.QSTile
    public QSTile.Icon getDefaultIcon() {
        return QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_otg_inactive);
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public boolean isAvailable() {
        return isOtgMenuSupported() && !isDisableOtg();
    }

    private int getOtgState() throws Throwable {
        int i;
        String driverNode = OtgHelper.readDriverNode("/sys/class/power_supply/usb/otg_online");
        if (TextUtils.isEmpty(driverNode)) {
            i = 0;
        } else {
            try {
                i = Integer.parseInt(driverNode);
            } catch (NumberFormatException unused) {
                LogUtil.wraning(LogUtil.TAG_STATUSBAR, TAG, "readTypeNode NumberFormatException");
                i = 0;
            }
        }
        return i % 2;
    }

    private boolean isOtgAvailable() {
        if (!isTypeCSupported()) {
            return true;
        }
        this.mOtgState = getOtgState();
        return this.mOtgState == 0;
    }

    private boolean getOtgEnable() {
        return SystemProperties.getBoolean(SYS_OPPO_OTG_SUPPORT, false);
    }

    private void setOtgEnable(boolean z) {
        SystemProperties.set(SYS_OPPO_OTG_SUPPORT, Boolean.toString(z));
        Settings.Global.putInt(this.mContext.getContentResolver(), SYS_OPPO_OTG_ENABLE, z ? 1 : 0);
    }

    private boolean isTypeCSupported() {
        return this.mContext.getPackageManager().hasSystemFeature("oppo.typecotg.connection.menu.support");
    }

    private boolean isOtgMenuSupported() {
        return (isTypeCSupported() || this.mContext.getPackageManager().hasSystemFeature("oppo.otg.connection.menu.support")) && !this.mContext.getPackageManager().hasSystemFeature("oppo.customize.function.disable_otg");
    }

    private boolean isDisableOtg() {
        return FeatureOption.isOppoBusinessCustomSupport() && Settings.Secure.getInt(this.mContext.getContentResolver(), OTG_ENABLED, 1) == 0;
    }

    private void makeOtgToast(boolean z) {
        String string;
        if (z) {
            string = this.mContext.getString(R.string.quick_settings_otg_usb_occupy_toast);
        } else {
            string = this.mContext.getString(R.string.quick_settings_otg_occupy_toast);
        }
        Toast.makeText(this.mContext, string, 0).show();
    }
}
