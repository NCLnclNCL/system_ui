package com.android.systemui.doze;

import android.app.IWallpaperManager;
import android.content.Context;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.util.Log;
import com.android.internal.annotations.VisibleForTesting;
import com.android.systemui.statusbar.phone.BiometricUnlockController;
import com.android.systemui.statusbar.phone.DozeParameters;
import java.io.PrintWriter;

/* JADX INFO: loaded from: classes2.dex */
public class DozeWallpaperState implements DozeMachine.Part {
    private final BiometricUnlockController mBiometricUnlockController;
    private final DozeParameters mDozeParameters;
    private boolean mIsAmbientMode;
    private final IWallpaperManager mWallpaperManagerService;
    private static final String TAG = "DozeWallpaperState";
    private static final boolean DEBUG = Log.isLoggable(TAG, 3);

    public DozeWallpaperState(Context context, BiometricUnlockController biometricUnlockController) {
        this(IWallpaperManager.Stub.asInterface(ServiceManager.getService("wallpaper")), biometricUnlockController, DozeParameters.getInstance(context));
    }

    @VisibleForTesting
    DozeWallpaperState(IWallpaperManager iWallpaperManager, BiometricUnlockController biometricUnlockController, DozeParameters dozeParameters) {
        this.mWallpaperManagerService = iWallpaperManager;
        this.mBiometricUnlockController = biometricUnlockController;
        this.mDozeParameters = dozeParameters;
    }

    @Override // com.android.systemui.doze.DozeMachine.Part
    public void transitionTo(DozeMachine.State state, DozeMachine.State state2) {
        boolean z;
        boolean zShouldControlScreenOff;
        BiometricUnlockController biometricUnlockController;
        switch (state2) {
            case DOZE:
            case DOZE_AOD:
            case DOZE_AOD_PAUSING:
            case DOZE_AOD_PAUSED:
            case DOZE_REQUEST_PULSE:
            case DOZE_PULSE_DONE:
            case DOZE_PULSING:
                z = true;
                break;
            default:
                z = false;
                break;
        }
        if (z) {
            zShouldControlScreenOff = this.mDozeParameters.shouldControlScreenOff();
        } else {
            zShouldControlScreenOff = ((this.mDozeParameters.getDisplayNeedsBlanking() ^ true) && ((biometricUnlockController = this.mBiometricUnlockController) == null || !biometricUnlockController.unlockedByWakeAndUnlock())) || (state == DozeMachine.State.DOZE_PULSING && state2 == DozeMachine.State.FINISH);
        }
        if (z != this.mIsAmbientMode) {
            this.mIsAmbientMode = z;
            long j = zShouldControlScreenOff ? 500L : 0L;
            try {
                if (DEBUG) {
                    Log.i(TAG, "AOD wallpaper state changed to: " + this.mIsAmbientMode + ", animationDuration: " + j);
                }
                this.mWallpaperManagerService.setInAmbientMode(this.mIsAmbientMode, j);
            } catch (RemoteException unused) {
                Log.w(TAG, "Cannot notify state to WallpaperManagerService: " + this.mIsAmbientMode);
            }
        }
    }

    @Override // com.android.systemui.doze.DozeMachine.Part
    public void dump(PrintWriter printWriter) {
        printWriter.println("DozeWallpaperState:");
        printWriter.println(" isAmbientMode: " + this.mIsAmbientMode);
    }
}
