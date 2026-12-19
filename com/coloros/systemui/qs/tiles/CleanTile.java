package com.coloros.systemui.qs.tiles;

import android.content.Intent;
import android.widget.Button;
import com.android.systemui.R;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSHost;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.coloros.common.util.AppInfoUtil;
import com.coloros.systemui.common.statusbar.feature.StatusBarFeatureOption;
import javax.inject.Inject;

/* JADX INFO: loaded from: classes2.dex */
public class CleanTile extends QSTileImpl<QSTile.BooleanState> {
    private static final String ACTION_SAFECENTER_CLEAR = "com.oppo.cleandroid.ui.ClearMainActivity";
    private static final String SAFE_SDK_PROXY_PACKAGE_NAME = "com.coloros.safesdkproxy";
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
    public CleanTile(QSHost qSHost, KeyguardMonitor keyguardMonitor, ActivityStarter activityStarter) {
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
        return this.mContext.getString(R.string.state_button_clear);
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleClick() {
        openClear();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleLongClick() {
        handleClick();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public boolean isAvailable() {
        return !StatusBarFeatureOption.isClearTileDisable() && AppInfoUtil.isPackageExist(this.mContext, SAFE_SDK_PROXY_PACKAGE_NAME);
    }

    private void openClear() {
        Intent intent = new Intent();
        intent.setAction(ACTION_SAFECENTER_CLEAR);
        intent.addFlags(268468224);
        intent.putExtra("enter_from", this.mContext.getPackageName());
        this.mActivityStarter.postStartActivityDismissingKeyguard(intent, 0);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleUpdateState(QSTile.BooleanState booleanState, Object obj) {
        booleanState.label = this.mHost.getContext().getString(R.string.state_button_clear);
        booleanState.value = true;
        booleanState.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_clean_inactive);
        booleanState.contentDescription = this.mContext.getString(R.string.state_button_clear);
        booleanState.expandedAccessibilityClassName = Button.class.getName();
        booleanState.state = 1;
    }

    @Override // com.android.systemui.plugins.qs.QSTile
    public QSTile.Icon getDefaultIcon() {
        return QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_clean_inactive);
    }
}
