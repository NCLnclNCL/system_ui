package com.coloros.systemui.edgepanel;

import android.content.Context;
import android.net.Uri;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.observer.AbstractObserver;

/* JADX INFO: loaded from: classes2.dex */
public class EdgePanelToggleObserver extends AbstractObserver {
    private boolean mIsToggleOn = false;

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected String getKey() {
        return EdgePanelSettingsValueProxy.KEY_EDGE_PANEL_TOGGLE;
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected Uri getUri(Context context) {
        return MultiUserContentHelper.getSecureUri(this.mKey);
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected void onChange(boolean z) {
        if (this.mWeakCtx == null || this.mWeakCtx.get() == null) {
            return;
        }
        update(this.mWeakCtx.get());
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected void onRegister(Context context) {
        super.onRegister(context);
        update(context);
    }

    private void update(Context context) {
        this.mIsToggleOn = EdgePanelSettingsValueProxy.getEdgePanelToggleState(context) == 1;
    }

    public boolean isToggleOn() {
        return this.mIsToggleOn;
    }
}
