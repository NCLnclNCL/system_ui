package com.coloros.systemui.qs.tiles;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;
import android.widget.Switch;
import com.android.systemui.R;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSHost;
import com.android.systemui.qs.SecureSetting;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.coloros.common.util.LogUtil;
import javax.inject.Inject;

/* JADX INFO: loaded from: classes2.dex */
public class NoDisturbTile extends QSTileImpl<QSTile.BooleanState> {
    private static final String SETTING_KEY_NO_DISTURB = "qs_no_disturb";
    private boolean mListening;
    private final SecureSetting mSetting;

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public Intent getLongClickIntent() {
        return null;
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public int getMetricsCategory() {
        return 119;
    }

    @Inject
    public NoDisturbTile(QSHost qSHost) {
        super(qSHost);
        this.mSetting = new SecureSetting(this.mContext, this.mHandler, "qs_no_disturb") { // from class: com.coloros.systemui.qs.tiles.NoDisturbTile.1
            @Override // com.android.systemui.qs.SecureSetting
            protected void handleValueChanged(int i, boolean z) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, NoDisturbTile.this.TAG, "handleValueChanged value = " + i);
                NoDisturbTile.this.refreshState();
            }
        };
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public QSTile.BooleanState newTileState() {
        return new QSTile.BooleanState();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public CharSequence getTileLabel() {
        return this.mContext.getString(R.string.state_button_no_disturb);
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleClick() {
        setNoDisturb(this.mContext, !isNoDisturb(this.mContext) ? 1 : 0);
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleLongClick() {
        handleClick();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleSetListening(boolean z) {
        if (this.mListening == z) {
            return;
        }
        this.mListening = z;
        this.mSetting.setUserId(ActivityManager.getCurrentUser());
        this.mSetting.setListening(z);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleUpdateState(QSTile.BooleanState booleanState, Object obj) {
        booleanState.label = this.mContext.getString(R.string.state_button_no_disturb);
        booleanState.value = isNoDisturb(this.mContext);
        booleanState.icon = QSTileImpl.ResourceIcon.get(booleanState.value ? R.drawable.status_bar_qs_no_disturb_active : R.drawable.status_bar_qs_no_disturb_inactive);
        booleanState.state = booleanState.value ? 2 : 1;
        booleanState.contentDescription = this.mContext.getString(R.string.state_button_no_disturb);
        booleanState.expandedAccessibilityClassName = Switch.class.getName();
    }

    @Override // com.android.systemui.plugins.qs.QSTile
    public QSTile.Icon getDefaultIcon() {
        return QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_no_disturb_inactive);
    }

    public static boolean isNoDisturb(Context context) {
        return Settings.Secure.getIntForUser(context.getContentResolver(), "qs_no_disturb", -1, ActivityManager.getCurrentUser()) == 1;
    }

    public static void setNoDisturb(Context context, int i) {
        Settings.Secure.putIntForUser(context.getContentResolver(), "qs_no_disturb", i, ActivityManager.getCurrentUser());
    }
}
