package com.coloros.systemui.qs.tiles;

import android.app.ActivityOptions;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.UserHandle;
import android.widget.Button;
import com.android.systemui.R;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSHost;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.coloros.common.util.AppInfoUtil;
import com.coloros.common.util.LogUtil;
import javax.inject.Inject;

/* JADX INFO: loaded from: classes2.dex */
public class CalculatorTile extends QSTileImpl<QSTile.BooleanState> {
    private static final String CALCULATOR_ACTION = "coloros.intent.action.CALCULATOR";
    private static final String CALCULATOR_ACTIVITY = "com.android.calculator2.CalculatorTile";
    private static final String CALCULATOR_PKG = "com.android.calculator2";
    private static final String CALCULATOR_PKG_NEW = "com.coloros.calculator";
    private final ActivityStarter mActivityStarter;
    private final KeyguardMonitor mKeyguard;

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public Intent getLongClickIntent() {
        return null;
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public int getMetricsCategory() {
        return 119;
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleSetListening(boolean z) {
    }

    @Inject
    public CalculatorTile(QSHost qSHost, KeyguardMonitor keyguardMonitor, ActivityStarter activityStarter) {
        super(qSHost);
        this.mActivityStarter = activityStarter;
        this.mKeyguard = keyguardMonitor;
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public QSTile.BooleanState newTileState() {
        return new QSTile.BooleanState();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public CharSequence getTileLabel() {
        return this.mContext.getString(R.string.state_button_calculator);
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleClick() {
        openCalculator();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleLongClick() {
        handleClick();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public boolean isAvailable() {
        return AppInfoUtil.isPackageExist(this.mContext, CALCULATOR_PKG) || AppInfoUtil.isPackageExist(this.mContext, CALCULATOR_PKG_NEW);
    }

    private void openCalculator() {
        Intent intent = new Intent();
        intent.setAction(CALCULATOR_ACTION);
        if (!isIntentAvailable(this.mContext, intent)) {
            intent.setAction(null);
            Context context = this.mContext;
            String str = CALCULATOR_PKG;
            if (!AppInfoUtil.isPackageExist(context, CALCULATOR_PKG)) {
                str = CALCULATOR_PKG_NEW;
            }
            intent.setComponent(new ComponentName(str, CALCULATOR_ACTIVITY));
        }
        intent.putExtra("source", "from_control_center");
        if (this.mKeyguard.isShowing()) {
            if (!this.mKeyguard.isSecure()) {
                intent.addFlags(872415232);
                intent.putExtra("comeFrom", "mFromDesktop");
            } else {
                intent.putExtra("comeFrom", "mFromScreen");
                intent.setFlags(880836608);
                LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "openCalculator  comeFrom  mFromScreen");
                this.mContext.startActivityAsUser(intent, ActivityOptions.makeCustomAnimation(this.mContext, 0, 0).toBundle(), UserHandle.CURRENT);
                getHost().collapsePanels();
                return;
            }
        } else {
            intent.putExtra("start_mode", "start_mode_float_window");
            intent.setFlags(268435456);
        }
        this.mActivityStarter.postStartActivityDismissingKeyguard(intent, 0);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleUpdateState(QSTile.BooleanState booleanState, Object obj) {
        booleanState.label = this.mHost.getContext().getString(R.string.state_button_calculator);
        booleanState.value = true;
        booleanState.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_calculator_inactive);
        booleanState.contentDescription = this.mContext.getString(R.string.state_button_calculator);
        booleanState.expandedAccessibilityClassName = Button.class.getName();
        booleanState.state = 1;
    }

    public static boolean isIntentAvailable(Context context, Intent intent) {
        return context.getPackageManager().queryIntentActivities(intent, 1).size() > 0;
    }

    @Override // com.android.systemui.plugins.qs.QSTile
    public QSTile.Icon getDefaultIcon() {
        return QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_calculator_inactive);
    }
}
