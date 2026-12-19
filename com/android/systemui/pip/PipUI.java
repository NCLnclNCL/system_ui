package com.android.systemui.pip;

import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.os.UserManager;
import com.android.systemui.SystemUI;
import com.android.systemui.pip.tv.PipManager;
import com.android.systemui.statusbar.CommandQueue;
import java.io.FileDescriptor;
import java.io.PrintWriter;

/* JADX INFO: loaded from: classes2.dex */
public class PipUI extends SystemUI implements CommandQueue.Callbacks {
    private BasePipManager mPipManager;
    private boolean mSupportsPip;

    @Override // com.android.systemui.SystemUI
    public void start() {
        BasePipManager pipManager;
        PackageManager packageManager = this.mContext.getPackageManager();
        this.mSupportsPip = packageManager.hasSystemFeature("android.software.picture_in_picture");
        if (this.mSupportsPip) {
            if (UserManager.get(this.mContext).getUserHandle() != 0) {
                throw new IllegalStateException("Non-primary Pip component not currently supported.");
            }
            if (packageManager.hasSystemFeature("android.software.leanback_only")) {
                pipManager = PipManager.getInstance();
            } else {
                pipManager = com.android.systemui.pip.phone.PipManager.getInstance();
            }
            this.mPipManager = pipManager;
            this.mPipManager.initialize(this.mContext);
            ((CommandQueue) getComponent(CommandQueue.class)).addCallback((CommandQueue.Callbacks) this);
            putComponent(PipUI.class, this);
        }
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void showPictureInPictureMenu() {
        this.mPipManager.showPictureInPictureMenu();
    }

    public void expandPip() {
        this.mPipManager.expandPip();
    }

    public void hidePipMenu(Runnable runnable, Runnable runnable2) {
        this.mPipManager.hidePipMenu(runnable, runnable2);
    }

    @Override // com.android.systemui.SystemUI
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        BasePipManager basePipManager = this.mPipManager;
        if (basePipManager == null) {
            return;
        }
        basePipManager.onConfigurationChanged(configuration);
    }

    @Override // com.android.systemui.SystemUI
    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        BasePipManager basePipManager = this.mPipManager;
        if (basePipManager == null) {
            return;
        }
        basePipManager.dump(printWriter);
    }
}
