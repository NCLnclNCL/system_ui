package com.android.systemui.volume;

import android.content.res.Configuration;
import android.os.Handler;
import android.util.Log;
import com.android.systemui.R;
import com.android.systemui.SystemUI;
import com.android.systemui.SystemUIFactory;
import com.android.systemui.qs.tiles.DndTile;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.systemui.volume.ColorVolumeDialogComponent;
import java.io.FileDescriptor;
import java.io.PrintWriter;

/* JADX INFO: loaded from: classes2.dex */
public class VolumeUI extends SystemUI {
    private ColorVolumeDialogComponent mColorVolumeComponent;
    private boolean mEnabled;
    private final Handler mHandler = new Handler();
    private VolumeDialogComponent mVolumeComponent;
    private static final String TAG = "VolumeUI";
    private static boolean LOGD = Log.isLoggable(TAG, 3);

    @Override // com.android.systemui.SystemUI
    public void start() {
        boolean z = this.mContext.getResources().getBoolean(R.bool.enable_volume_ui);
        boolean z2 = this.mContext.getResources().getBoolean(R.bool.enable_safety_warning);
        this.mEnabled = z || z2;
        if (this.mEnabled) {
            if (ColorOSFeatureOption.isOppoSystemuiVolumeUi()) {
                this.mColorVolumeComponent = SystemUIFactory.getInstance().createColorVolumeDialogComponent(this, this.mContext);
                this.mColorVolumeComponent.setEnableDialogs(z, z2);
            } else {
                this.mVolumeComponent = SystemUIFactory.getInstance().createVolumeDialogComponent(this, this.mContext);
                this.mVolumeComponent.setEnableDialogs(z, z2);
            }
            putComponent(VolumeComponent.class, getVolumeComponent());
            setDefaultVolumeController();
        }
    }

    private VolumeComponent getVolumeComponent() {
        if (ColorOSFeatureOption.isOppoSystemuiVolumeUi()) {
            return this.mColorVolumeComponent;
        }
        return this.mVolumeComponent;
    }

    @Override // com.android.systemui.SystemUI
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        if (this.mEnabled) {
            getVolumeComponent().onConfigurationChanged(configuration);
        }
    }

    @Override // com.android.systemui.SystemUI
    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        printWriter.print("mEnabled=");
        printWriter.println(this.mEnabled);
        if (this.mEnabled) {
            getVolumeComponent().dump(fileDescriptor, printWriter, strArr);
        }
    }

    private void setDefaultVolumeController() {
        DndTile.setVisible(this.mContext, true);
        if (LOGD) {
            Log.d(TAG, "Registering default volume controller");
        }
        getVolumeComponent().register();
    }
}
