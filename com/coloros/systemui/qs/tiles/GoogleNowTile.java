package com.coloros.systemui.qs.tiles;

import android.content.Intent;
import android.widget.Button;
import com.android.systemui.R;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSHost;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.coloros.common.feature.FeatureOption;
import javax.inject.Inject;

/* JADX INFO: loaded from: classes2.dex */
public class GoogleNowTile extends QSTileImpl<QSTile.BooleanState> {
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
    public GoogleNowTile(QSHost qSHost, ActivityStarter activityStarter) {
        super(qSHost);
        this.mActivityStarter = activityStarter;
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public QSTile.BooleanState newTileState() {
        return new QSTile.BooleanState();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public CharSequence getTileLabel() {
        return this.mContext.getString(R.string.state_google_now);
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleClick() {
        this.mActivityStarter.postQSRunnableDismissingKeyguard(new Runnable() { // from class: com.coloros.systemui.qs.tiles.-$$Lambda$GoogleNowTile$PW8wZ50epZS1JvUNkUlsnTwBZFA
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$handleClick$0$GoogleNowTile();
            }
        });
        this.mHost.collapsePanels();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleLongClick() {
        handleClick();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public boolean isAvailable() {
        return FeatureOption.isOppoVersionExp();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: openGoogleNow, reason: merged with bridge method [inline-methods] */
    public void lambda$handleClick$0$GoogleNowTile() {
        this.mHost.getHostHelper().startAssist();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleUpdateState(QSTile.BooleanState booleanState, Object obj) {
        booleanState.label = this.mHost.getContext().getString(R.string.state_google_now);
        booleanState.value = true;
        booleanState.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_google_now_inactive);
        booleanState.state = 1;
        booleanState.contentDescription = this.mContext.getString(R.string.state_google_now);
        booleanState.expandedAccessibilityClassName = Button.class.getName();
    }

    @Override // com.android.systemui.plugins.qs.QSTile
    public QSTile.Icon getDefaultIcon() {
        return QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_google_now_inactive);
    }
}
