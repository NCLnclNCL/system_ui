package com.coloros.systemui.qs.tiles;

import android.content.Intent;
import android.widget.Button;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSHost;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.envelope.EnvelopeStatisticUtil;
import com.coloros.systemui.notification.envelope.proxy.EnvelopeSettingsValueProxy;
import com.coloros.systemui.notification.helper.EnvelopeHelper;

/* JADX INFO: loaded from: classes2.dex */
public class EnvelopeTile extends QSTileImpl<QSTile.BooleanState> implements EnvelopeHelper.EnvelopeStateChangeCallback {
    private static final String ACTION_ENVELOPE = "oppo.intent.action.ENVELOP_SETTINGS";
    private final ActivityStarter mActivityStarter;
    private EnvelopeHelper mEnvelopeManager;

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public int getMetricsCategory() {
        return 119;
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public boolean isAvailable() {
        return (FeatureOption.isOppoVersionExp() || FeatureOption.isLightOs()) ? false : true;
    }

    public EnvelopeTile(QSHost qSHost) {
        super(qSHost);
        this.mActivityStarter = (ActivityStarter) Dependency.get(ActivityStarter.class);
        this.mEnvelopeManager = (EnvelopeHelper) NotificationCenterManager.getInstance().getHelper(EnvelopeHelper.class);
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public QSTile.BooleanState newTileState() {
        return new QSTile.BooleanState();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleLongClick() {
        super.handleLongClick();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleClick() {
        if (!IsEnvelopeInit()) {
            LogUtil.normal(LogUtil.TAG_COMMON, this.TAG, "EnvelopeManager is null");
            return;
        }
        int i = !((QSTile.BooleanState) this.mState).value ? 1 : 0;
        EnvelopeSettingsValueProxy.setEnvelopeAssistantEnable(this.mContext, i);
        refreshState();
        EnvelopeStatisticUtil.collectEnvelopeStatusChanged(this.mContext, "envelope_tile_option", i);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleUpdateState(QSTile.BooleanState booleanState, Object obj) {
        QSTile.Icon icon;
        if (!IsEnvelopeInit()) {
            LogUtil.normal(LogUtil.TAG_COMMON, this.TAG, "EnvelopeManager is null");
            return;
        }
        boolean z = EnvelopeSettingsValueProxy.getEnvelopeAssistantEnable(this.mContext) == 1;
        booleanState.label = this.mHost.getContext().getString(R.string.oppo_envelope_assit_name);
        booleanState.value = z;
        if (z) {
            icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_red_packet_active);
        } else {
            icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_red_packet_inactive);
        }
        booleanState.icon = icon;
        booleanState.contentDescription = this.mContext.getString(R.string.envelope_settings_assit_name);
        booleanState.expandedAccessibilityClassName = Button.class.getName();
        booleanState.state = booleanState.value ? 2 : 1;
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public Intent getLongClickIntent() {
        return new Intent(ACTION_ENVELOPE);
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleSetListening(boolean z) {
        if (!IsEnvelopeInit()) {
            LogUtil.normal(LogUtil.TAG_COMMON, this.TAG, "EnvelopeManager is null");
        } else if (z) {
            this.mEnvelopeManager.addListener((EnvelopeHelper.EnvelopeStateChangeCallback) this);
        } else {
            this.mEnvelopeManager.removeListener((EnvelopeHelper.EnvelopeStateChangeCallback) this);
        }
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public CharSequence getTileLabel() {
        return this.mContext.getString(R.string.envelope_settings_assit_name);
    }

    public QSTile.Icon getTileDefaultIcon() {
        return QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_red_packet_inactive);
    }

    @Override // com.coloros.systemui.notification.helper.EnvelopeHelper.EnvelopeStateChangeCallback
    public void onEnvelopeStateChanged(int i) {
        refreshState();
    }

    public boolean IsEnvelopeInit() {
        if (this.mEnvelopeManager == null) {
            this.mEnvelopeManager = (EnvelopeHelper) NotificationCenterManager.getInstance().getHelper(EnvelopeHelper.class);
        }
        return this.mEnvelopeManager != null;
    }

    @Override // com.android.systemui.plugins.qs.QSTile
    public QSTile.Icon getDefaultIcon() {
        return QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_red_packet_inactive);
    }
}
