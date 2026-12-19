package com.coloros.systemui.qs.tiles;

import android.content.Intent;
import android.widget.Button;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.systemui.R;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSHost;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.blackscreen.controller.BlackScreenController;
import com.coloros.systemui.common.blackscreen.feature.BlackScreenFeatureOption;
import javax.inject.Inject;

/* JADX INFO: loaded from: classes2.dex */
public class BlackScreenTile extends QSTileImpl<QSTile.BooleanState> {
    private static final String TAG = "BlackScreenTile";

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public Intent getLongClickIntent() {
        return null;
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public int getMetricsCategory() {
        return 119;
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleSetListening(boolean z) {
    }

    @Inject
    public BlackScreenTile(QSHost qSHost) {
        super(qSHost);
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public QSTile.BooleanState newTileState() {
        return new QSTile.BooleanState();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleClick() {
        getHost().collapsePanels();
        if (KeyguardUpdateMonitor.getInstance(this.mContext).isKeyguardShowing()) {
            return;
        }
        BlackScreenController.getInstance().startBlackScreenMode(this.mContext);
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleLongClick() {
        handleClick();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleUpdateState(QSTile.BooleanState booleanState, Object obj) {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "handleUpdateState() state = " + booleanState.toString());
        booleanState.label = this.mHost.getContext().getString(R.string.black_screen_guide_title);
        booleanState.value = true;
        booleanState.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_black_screen_inactive);
        booleanState.state = 1;
        booleanState.contentDescription = this.mContext.getString(R.string.black_screen_guide_title);
        booleanState.expandedAccessibilityClassName = Button.class.getName();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public CharSequence getTileLabel() {
        return this.mContext.getString(R.string.black_screen_guide_title);
    }

    @Override // com.android.systemui.plugins.qs.QSTile
    public QSTile.Icon getDefaultIcon() {
        return QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_black_screen_inactive);
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public boolean isAvailable() {
        return isBlackScreenEnabled();
    }

    private static boolean isBlackScreenEnabled() {
        boolean z = false;
        if (!RealmeFeatureOption.isRealme() && !BlackScreenFeatureOption.isBlackScreenDisable() && BlackScreenFeatureOption.isRegionSupport()) {
            z = true;
        }
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "isBlackScreenEnabled() result = " + z);
        return z;
    }
}
