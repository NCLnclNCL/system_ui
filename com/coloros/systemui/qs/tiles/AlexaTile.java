package com.coloros.systemui.qs.tiles;

import android.content.Intent;
import android.widget.Button;
import com.android.systemui.R;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSHost;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.common.util.AppInfoUtil;
import com.coloros.common.util.LogUtil;
import javax.inject.Inject;

/* JADX INFO: loaded from: classes2.dex */
public class AlexaTile extends QSTileImpl<QSTile.BooleanState> {
    private static final String ALEXA_PACKAGE_NAME = "com.amazon.dee.app";
    private static final String TAG = "AlexaTile";
    private final ActivityStarter mActivityStarter;
    private Intent mIntent;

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
    public AlexaTile(QSHost qSHost, ActivityStarter activityStarter) {
        super(qSHost);
        this.mActivityStarter = activityStarter;
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public QSTile.BooleanState newTileState() {
        return new QSTile.BooleanState();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public CharSequence getTileLabel() {
        return this.mContext.getString(R.string.state_button_alexa);
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleClick() {
        if (this.mIntent == null) {
            this.mIntent = this.mContext.getPackageManager().getLaunchIntentForPackage(ALEXA_PACKAGE_NAME);
        }
        startAlexaApplication();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public boolean isAvailable() {
        return RealmeFeatureOption.isAlexaSupport() && AppInfoUtil.isPackageExist(this.mContext, ALEXA_PACKAGE_NAME);
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleLongClick() {
        handleClick();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleUpdateState(QSTile.BooleanState booleanState, Object obj) {
        booleanState.label = this.mHost.getContext().getString(R.string.state_button_alexa);
        booleanState.value = true;
        booleanState.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_alexa);
        booleanState.contentDescription = this.mContext.getString(R.string.state_button_alexa);
        booleanState.expandedAccessibilityClassName = Button.class.getName();
        booleanState.state = 1;
    }

    @Override // com.android.systemui.plugins.qs.QSTile
    public QSTile.Icon getDefaultIcon() {
        return QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_alexa);
    }

    private void startAlexaApplication() {
        Intent intent = this.mIntent;
        if (intent != null) {
            this.mActivityStarter.postStartActivityDismissingKeyguard(intent, 0);
        } else {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "can't start alexa for pkg not exist");
        }
    }
}
