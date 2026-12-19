package com.coloros.systemui.edgepanel;

import android.content.Context;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.SystemUI;
import com.android.systemui.stackdivider.Divider;
import com.android.systemui.statusbar.CommandQueue;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.edgepanel.feature.EdgePanelFeatureOption;
import com.coloros.systemui.stackdivider.ISplitScreenListener;

/* JADX INFO: loaded from: classes2.dex */
public class EdgePanelUI extends SystemUI implements CommandQueue.Callbacks, ISplitScreenListener {
    public static final String TAG = "EdgePanelUI";
    private IEdgePanelHelper mEdgePanelHelper;
    private final EdgePanelToggleObserver mToggleObserver = new EdgePanelToggleObserver() { // from class: com.coloros.systemui.edgepanel.EdgePanelUI.1
        @Override // com.coloros.systemui.edgepanel.EdgePanelToggleObserver, com.coloros.systemui.common.observer.AbstractObserver
        protected void onChange(boolean z) {
            super.onChange(z);
            EdgePanelUI.this.updateToggle();
        }
    };

    @Override // com.android.systemui.SystemUI
    public void start() {
        LogUtil.normal(LogUtil.TAG_EP, TAG, "start");
        if (EdgePanelFeatureOption.isEdgePanelDisable()) {
            return;
        }
        ((CommandQueue) SysUiServiceProvider.getComponent(this.mContext, CommandQueue.class)).addCallback((CommandQueue.Callbacks) this);
        putComponent(EdgePanelUI.class, this);
        init(this.mContext);
    }

    @Override // com.coloros.systemui.stackdivider.ISplitScreenListener
    public void onDockedStackExistsChanged(boolean z) {
        if (this.mEdgePanelHelper == null || !this.mToggleObserver.isToggleOn()) {
            return;
        }
        this.mEdgePanelHelper.onDockedStackExistsChanged(z);
    }

    public void onMinimize(boolean z) {
        if (this.mEdgePanelHelper == null || !this.mToggleObserver.isToggleOn()) {
            return;
        }
        this.mEdgePanelHelper.onMinimize(z);
    }

    private void init(Context context) {
        LogUtil.normal(LogUtil.TAG_EP, TAG, "init()");
        ((Divider) SysUiServiceProvider.getComponent(this.mContext, Divider.class)).addCallback(this);
        this.mToggleObserver.registerForUserSwitch(context, -1, false);
        this.mEdgePanelHelper = new EdgePanelHelper(this.mContext);
        updateToggle();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateToggle() {
        LogUtil.normal(LogUtil.TAG_EP, TAG, "updateToggle() toggle = " + this.mToggleObserver.isToggleOn());
        if (this.mEdgePanelHelper == null) {
            return;
        }
        if (this.mToggleObserver.isToggleOn()) {
            this.mEdgePanelHelper.switchOn();
        } else {
            this.mEdgePanelHelper.switchOff();
        }
    }
}
