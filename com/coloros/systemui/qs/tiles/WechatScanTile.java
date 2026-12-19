package com.coloros.systemui.qs.tiles;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import com.android.systemui.R;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSHost;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.coloros.common.util.AppInfoUtil;
import javax.inject.Inject;

/* JADX INFO: loaded from: classes2.dex */
public class WechatScanTile extends QSTileImpl<QSTile.BooleanState> {
    private static final String ACTION_WEIXIN_SCANER = "com.tencent.mm.action.BIZSHORTCUT";
    private static final String WEIXIN_EXTRA_KEY = "LauncherUI.From.Scaner.Shortcut";
    private static final String WEIXIN_PACKAGE_NAME = "com.tencent.mm";
    private final ActivityStarter mActivityStarter;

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
    public WechatScanTile(QSHost qSHost, ActivityStarter activityStarter) {
        super(qSHost);
        this.mActivityStarter = activityStarter;
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public QSTile.BooleanState newTileState() {
        return new QSTile.BooleanState();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public CharSequence getTileLabel() {
        return this.mContext.getString(R.string.state_button_weixinscan);
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleClick() {
        openWeiXinScan();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleLongClick() {
        handleClick();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public boolean isAvailable() {
        return AppInfoUtil.isPackageExist(this.mContext, "com.tencent.mm");
    }

    private void openWeiXinScan() {
        Intent intent = new Intent();
        intent.setAction(ACTION_WEIXIN_SCANER);
        Bundle bundle = new Bundle();
        bundle.putBoolean(WEIXIN_EXTRA_KEY, true);
        intent.putExtras(bundle);
        intent.addFlags(335544320);
        this.mActivityStarter.postStartActivityDismissingKeyguard(intent, 0);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleUpdateState(QSTile.BooleanState booleanState, Object obj) {
        booleanState.label = this.mHost.getContext().getString(R.string.state_button_weixinscan);
        booleanState.value = true;
        booleanState.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_wechat_scan_inactive);
        booleanState.contentDescription = this.mContext.getString(R.string.state_button_weixinscan);
        booleanState.expandedAccessibilityClassName = Button.class.getName();
        booleanState.state = 1;
    }

    @Override // com.android.systemui.plugins.qs.QSTile
    public QSTile.Icon getDefaultIcon() {
        return QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_wechat_scan_inactive);
    }
}
