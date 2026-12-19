package com.coloros.systemui.qs.tiles;

import android.app.ActivityOptions;
import android.content.Intent;
import android.os.UserHandle;
import android.widget.Button;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.systemui.R;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSHost;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.coloros.common.util.LogUtil;
import javax.inject.Inject;

/* JADX INFO: loaded from: classes2.dex */
public class CameraTile extends QSTileImpl<QSTile.BooleanState> {
    private static final String CAMERA_ACTION = "com.oppo.action.CAMERA";
    private static final int FLAG_ACTIVITY_KEEP_RESUME_WHEN_SLEEPING = 2048;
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
    public CameraTile(QSHost qSHost, KeyguardMonitor keyguardMonitor, ActivityStarter activityStarter) {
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
        return this.mContext.getString(R.string.state_button_camera);
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleClick() {
        openCamera();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleLongClick() {
        handleClick();
    }

    private void openCamera() {
        Intent intent = new Intent();
        intent.setAction("android.media.action.STILL_IMAGE_CAMERA");
        if (this.mKeyguard.isShowing()) {
            boolean userCanSkipBouncer = KeyguardUpdateMonitor.getInstance(this.mContext).getUserCanSkipBouncer(KeyguardUpdateMonitor.getCurrentUser());
            if (this.mKeyguard.isSecure() && !userCanSkipBouncer) {
                intent.setAction("android.media.action.STILL_IMAGE_CAMERA_SECURE");
                intent.addFlags(2048);
                intent.addFlags(268435456);
                intent.addFlags(67108864);
                intent.addFlags(536870912);
                intent.addFlags(8388608);
                intent.putExtra("IsScreenoffGesture", true);
                intent.putExtra("comeFrom", "mFromScreenGesture");
                intent.putExtra("IsSecureLock", true);
                LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "openCamera  comeFrom  mFromScreenGesture");
                this.mContext.startActivityAsUser(intent, ActivityOptions.makeCustomAnimation(this.mContext, 0, 0).toBundle(), UserHandle.CURRENT);
                getHost().collapsePanels();
                return;
            }
        }
        intent.addFlags(872415232);
        this.mActivityStarter.postStartActivityDismissingKeyguard(intent, 0);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleUpdateState(QSTile.BooleanState booleanState, Object obj) {
        booleanState.label = this.mHost.getContext().getString(R.string.state_button_camera);
        booleanState.value = true;
        booleanState.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_camera_inactive);
        booleanState.contentDescription = this.mContext.getString(R.string.state_button_camera);
        booleanState.expandedAccessibilityClassName = Button.class.getName();
        booleanState.state = 1;
    }

    @Override // com.android.systemui.plugins.qs.QSTile
    public QSTile.Icon getDefaultIcon() {
        return QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_camera_inactive);
    }
}
