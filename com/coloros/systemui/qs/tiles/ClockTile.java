package com.coloros.systemui.qs.tiles;

import android.app.ActivityOptions;
import android.content.Intent;
import android.os.UserHandle;
import android.widget.Button;
import com.android.systemui.R;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSHost;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.coloros.common.util.LogUtil;
import javax.inject.Inject;

/* JADX INFO: loaded from: classes2.dex */
public class ClockTile extends QSTileImpl<QSTile.BooleanState> {
    private static final String ACTION_CLOCK = "com.oppo.alarmclock.AlarmClock";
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
    public ClockTile(QSHost qSHost, KeyguardMonitor keyguardMonitor, ActivityStarter activityStarter) {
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
        return this.mContext.getString(R.string.state_button_clock);
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleClick() {
        openClock();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleLongClick() {
        handleClick();
    }

    private void openClock() {
        Intent intent = new Intent();
        intent.setAction(ACTION_CLOCK);
        if (!this.mKeyguard.isShowing() || !this.mKeyguard.isSecure()) {
            intent.putExtra("comeFrom", "mFromDesktop");
            intent.setFlags(872415232);
            this.mActivityStarter.postStartActivityDismissingKeyguard(intent, 0);
        } else {
            intent.putExtra("comeFrom", "mFromScreen");
            intent.setFlags(880836608);
            LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "openClock  comeFrom  mFromScreen");
            this.mContext.startActivityAsUser(intent, ActivityOptions.makeCustomAnimation(this.mContext, 0, 0).toBundle(), UserHandle.CURRENT);
            getHost().collapsePanels();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleUpdateState(QSTile.BooleanState booleanState, Object obj) {
        booleanState.label = this.mHost.getContext().getString(R.string.state_button_clock);
        booleanState.value = true;
        booleanState.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_clock_inactive);
        booleanState.state = 1;
        booleanState.contentDescription = this.mContext.getString(R.string.state_button_clock);
        booleanState.expandedAccessibilityClassName = Button.class.getName();
    }

    @Override // com.android.systemui.plugins.qs.QSTile
    public QSTile.Icon getDefaultIcon() {
        return QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_clock_inactive);
    }
}
