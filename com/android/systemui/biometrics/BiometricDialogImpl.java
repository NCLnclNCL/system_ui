package com.android.systemui.biometrics;

import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.hardware.biometrics.IBiometricServiceReceiverInternal;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;
import android.view.WindowManager;
import com.android.internal.os.SomeArgs;
import com.android.systemui.Dependency;
import com.android.systemui.SystemUI;
import com.android.systemui.keyguard.WakefulnessLifecycle;
import com.android.systemui.statusbar.CommandQueue;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.keyguard.biometric.ColorBiometricDialogView;
import com.coloros.systemui.keyguard.biometric.ColorFaceDialogView;
import com.coloros.systemui.keyguard.biometric.ColorFingerprintDialogView;

/* JADX INFO: loaded from: classes2.dex */
public class BiometricDialogImpl extends SystemUI implements CommandQueue.Callbacks {
    private static final boolean DEBUG = true;
    private static final int MSG_BIOMETRIC_AUTHENTICATED = 2;
    private static final int MSG_BIOMETRIC_ERROR = 4;
    private static final int MSG_BIOMETRIC_HELP = 3;
    private static final int MSG_BUTTON_NEGATIVE = 6;
    private static final int MSG_BUTTON_POSITIVE = 8;
    private static final int MSG_HIDE_DIALOG = 5;
    private static final int MSG_SHOW_DIALOG = 1;
    private static final int MSG_TRY_AGAIN_PRESSED = 9;
    private static final int MSG_USER_CANCELED = 7;
    private static final String TAG = "BiometricDialogImpl";
    private ColorBiometricDialogView mCurrentDialog;
    private SomeArgs mCurrentDialogArgs;
    private boolean mDialogShowing;
    private IBiometricServiceReceiverInternal mReceiver;
    private WakefulnessLifecycle mWakefulnessLifecycle;
    private WindowManager mWindowManager;
    private Callback mCallback = new Callback();
    private Handler mHandler = new Handler(Looper.getMainLooper()) { // from class: com.android.systemui.biometrics.BiometricDialogImpl.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            switch (message.what) {
                case 1:
                    BiometricDialogImpl.this.handleShowDialog((SomeArgs) message.obj, false, null);
                    break;
                case 2:
                    SomeArgs someArgs = (SomeArgs) message.obj;
                    BiometricDialogImpl.this.handleBiometricAuthenticated(((Boolean) someArgs.arg1).booleanValue(), (String) someArgs.arg2);
                    someArgs.recycle();
                    break;
                case 3:
                    SomeArgs someArgs2 = (SomeArgs) message.obj;
                    BiometricDialogImpl.this.handleBiometricHelp((String) someArgs2.arg1);
                    someArgs2.recycle();
                    break;
                case 4:
                    BiometricDialogImpl.this.handleBiometricError((String) message.obj);
                    break;
                case 5:
                    BiometricDialogImpl.this.handleHideDialog(((Boolean) message.obj).booleanValue());
                    break;
                case 6:
                    BiometricDialogImpl.this.handleButtonNegative();
                    break;
                case 7:
                    BiometricDialogImpl.this.handleUserCanceled();
                    break;
                case 8:
                    BiometricDialogImpl.this.handleButtonPositive();
                    break;
                case 9:
                    BiometricDialogImpl.this.handleTryAgainPressed();
                    break;
                default:
                    Log.w(BiometricDialogImpl.TAG, "Unknown message: " + message.what);
                    break;
            }
        }
    };
    final WakefulnessLifecycle.Observer mWakefulnessObserver = new WakefulnessLifecycle.Observer() { // from class: com.android.systemui.biometrics.BiometricDialogImpl.2
        @Override // com.android.systemui.keyguard.WakefulnessLifecycle.Observer
        public void onStartedGoingToSleep() {
            if (BiometricDialogImpl.this.mDialogShowing) {
                Log.d(BiometricDialogImpl.TAG, "User canceled due to screen off");
                BiometricDialogImpl.this.mHandler.obtainMessage(7).sendToTarget();
            }
        }
    };

    private class Callback implements DialogViewCallback {
        private Callback() {
        }

        @Override // com.android.systemui.biometrics.DialogViewCallback
        public void onUserCanceled() {
            BiometricDialogImpl.this.mHandler.obtainMessage(7).sendToTarget();
        }

        @Override // com.android.systemui.biometrics.DialogViewCallback
        public void onErrorShown() {
            BiometricDialogImpl.this.mHandler.sendMessageDelayed(BiometricDialogImpl.this.mHandler.obtainMessage(5, false), 200L);
        }

        @Override // com.android.systemui.biometrics.DialogViewCallback
        public void onNegativePressed() {
            BiometricDialogImpl.this.mHandler.obtainMessage(6).sendToTarget();
        }

        @Override // com.android.systemui.biometrics.DialogViewCallback
        public void onPositivePressed() {
            BiometricDialogImpl.this.mHandler.obtainMessage(8).sendToTarget();
        }

        @Override // com.android.systemui.biometrics.DialogViewCallback
        public void onTryAgainPressed() {
            BiometricDialogImpl.this.mHandler.obtainMessage(9).sendToTarget();
        }
    }

    @Override // com.android.systemui.SystemUI
    public void start() {
        PackageManager packageManager = this.mContext.getPackageManager();
        if (packageManager.hasSystemFeature("android.hardware.fingerprint") || packageManager.hasSystemFeature("android.hardware.biometrics.face") || packageManager.hasSystemFeature("android.hardware.biometrics.iris")) {
            ((CommandQueue) getComponent(CommandQueue.class)).addCallback((CommandQueue.Callbacks) this);
            this.mWindowManager = (WindowManager) this.mContext.getSystemService("window");
            this.mWakefulnessLifecycle = (WakefulnessLifecycle) Dependency.get(WakefulnessLifecycle.class);
            this.mWakefulnessLifecycle.addObserver(this.mWakefulnessObserver);
        }
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void showBiometricDialog(Bundle bundle, IBiometricServiceReceiverInternal iBiometricServiceReceiverInternal, int i, boolean z, int i2) {
        Log.d(TAG, "showBiometricDialog, type: " + i + ", requireConfirmation: " + z);
        this.mHandler.removeMessages(4);
        this.mHandler.removeMessages(3);
        this.mHandler.removeMessages(2);
        this.mHandler.removeMessages(5);
        SomeArgs someArgsObtain = SomeArgs.obtain();
        someArgsObtain.arg1 = bundle;
        someArgsObtain.arg2 = iBiometricServiceReceiverInternal;
        someArgsObtain.argi1 = i;
        someArgsObtain.arg3 = Boolean.valueOf(z);
        someArgsObtain.argi2 = i2;
        this.mHandler.obtainMessage(1, someArgsObtain).sendToTarget();
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void onBiometricAuthenticated(boolean z, String str) {
        Log.d(TAG, "onBiometricAuthenticated: " + z + " reason: " + str);
        SomeArgs someArgsObtain = SomeArgs.obtain();
        someArgsObtain.arg1 = Boolean.valueOf(z);
        someArgsObtain.arg2 = str;
        this.mHandler.obtainMessage(2, someArgsObtain).sendToTarget();
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void onBiometricHelp(String str) {
        Log.d(TAG, "onBiometricHelp: " + str);
        SomeArgs someArgsObtain = SomeArgs.obtain();
        someArgsObtain.arg1 = str;
        this.mHandler.obtainMessage(3, someArgsObtain).sendToTarget();
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void onBiometricError(String str) {
        Log.d(TAG, "onBiometricError: " + str);
        this.mHandler.obtainMessage(4, str).sendToTarget();
    }

    @Override // com.android.systemui.statusbar.CommandQueue.Callbacks
    public void hideBiometricDialog() {
        Log.d(TAG, "hideBiometricDialog");
        this.mHandler.obtainMessage(5, false).sendToTarget();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleShowDialog(SomeArgs someArgs, boolean z, Bundle bundle) {
        ColorBiometricDialogView colorFingerprintDialogView;
        this.mCurrentDialogArgs = someArgs;
        int i = someArgs.argi1;
        if (i == 4) {
            colorFingerprintDialogView = new ColorFaceDialogView(this.mContext, this.mCallback);
        } else if (i == 1) {
            colorFingerprintDialogView = new ColorFingerprintDialogView(this.mContext, this.mCallback);
        } else {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "Unsupported type: " + i);
            return;
        }
        Log.d(TAG, "handleShowDialog,  savedState: " + bundle + " mCurrentDialog: " + this.mCurrentDialog + " newDialog: " + colorFingerprintDialogView + " type: " + i);
        if (bundle != null) {
            colorFingerprintDialogView.restoreState(bundle);
        } else {
            ColorBiometricDialogView colorBiometricDialogView = this.mCurrentDialog;
            if (colorBiometricDialogView != null && this.mDialogShowing) {
                colorBiometricDialogView.forceRemove();
            }
        }
        this.mReceiver = (IBiometricServiceReceiverInternal) someArgs.arg2;
        colorFingerprintDialogView.setBundle((Bundle) someArgs.arg1);
        colorFingerprintDialogView.setRequireConfirmation(((Boolean) someArgs.arg3).booleanValue());
        colorFingerprintDialogView.setUserId(someArgs.argi2);
        colorFingerprintDialogView.setSkipIntro(z);
        this.mCurrentDialog = colorFingerprintDialogView;
        WindowManager windowManager = this.mWindowManager;
        ColorBiometricDialogView colorBiometricDialogView2 = this.mCurrentDialog;
        windowManager.addView(colorBiometricDialogView2, colorBiometricDialogView2.getLayoutParams());
        this.mDialogShowing = true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleBiometricAuthenticated(boolean z, String str) {
        Log.d(TAG, "handleBiometricAuthenticated: " + z);
        if (z) {
            this.mCurrentDialog.announceForAccessibility(this.mContext.getResources().getText(this.mCurrentDialog.getAuthenticatedAccessibilityResourceId()));
            if (this.mCurrentDialog.requiresConfirmation()) {
                this.mCurrentDialog.updateState(3);
                return;
            } else {
                this.mCurrentDialog.updateState(4);
                this.mHandler.postDelayed(new Runnable() { // from class: com.android.systemui.biometrics.-$$Lambda$BiometricDialogImpl$ClyZbr2Bp-ugYn9TuyRxsmSCP_U
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$handleBiometricAuthenticated$0$BiometricDialogImpl();
                    }
                }, this.mCurrentDialog.getDelayAfterAuthenticatedDurationMs());
                return;
            }
        }
        this.mCurrentDialog.onAuthenticationFailed(str);
    }

    public /* synthetic */ void lambda$handleBiometricAuthenticated$0$BiometricDialogImpl() {
        handleHideDialog(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleBiometricHelp(String str) {
        Log.d(TAG, "handleBiometricHelp: " + str);
        this.mCurrentDialog.onHelpReceived(str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleBiometricError(String str) {
        Log.d(TAG, "handleBiometricError: " + str);
        if (!this.mDialogShowing) {
            Log.d(TAG, "Dialog already dismissed");
        } else {
            this.mCurrentDialog.onErrorReceived(str);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleHideDialog(boolean z) {
        Log.d(TAG, "handleHideDialog, userCanceled: " + z);
        MultiUserContentHelper.setSecureIntValue(this.mContext, ColorBiometricDialogView.USE_DEFAULT_BIOMETRIC, 0);
        if (!this.mDialogShowing) {
            Log.w(TAG, "Dialog already dismissed, userCanceled: " + z);
            return;
        }
        if (z) {
            try {
                this.mReceiver.onDialogDismissed(3);
            } catch (RemoteException e) {
                Log.e(TAG, "RemoteException when hiding dialog", e);
            }
        }
        this.mReceiver = null;
        this.mDialogShowing = false;
        this.mCurrentDialog.startDismiss();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleButtonNegative() {
        IBiometricServiceReceiverInternal iBiometricServiceReceiverInternal = this.mReceiver;
        if (iBiometricServiceReceiverInternal == null) {
            Log.e(TAG, "Receiver is null");
            return;
        }
        try {
            iBiometricServiceReceiverInternal.onDialogDismissed(2);
        } catch (RemoteException e) {
            Log.e(TAG, "Remote exception when handling negative button", e);
        }
        handleHideDialog(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleButtonPositive() {
        IBiometricServiceReceiverInternal iBiometricServiceReceiverInternal = this.mReceiver;
        if (iBiometricServiceReceiverInternal == null) {
            Log.e(TAG, "Receiver is null");
            return;
        }
        try {
            iBiometricServiceReceiverInternal.onDialogDismissed(1);
        } catch (RemoteException e) {
            Log.e(TAG, "Remote exception when handling positive button", e);
        }
        handleHideDialog(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleUserCanceled() {
        handleHideDialog(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleTryAgainPressed() {
        try {
            this.mReceiver.onTryAgainPressed();
        } catch (RemoteException e) {
            Log.e(TAG, "RemoteException when handling try again", e);
        }
    }

    @Override // com.android.systemui.SystemUI
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        boolean z = this.mDialogShowing;
        Bundle bundle = new Bundle();
        ColorBiometricDialogView colorBiometricDialogView = this.mCurrentDialog;
        if (colorBiometricDialogView != null) {
            colorBiometricDialogView.onSaveState(bundle);
        }
        if (this.mDialogShowing) {
            this.mCurrentDialog.forceRemove();
            this.mDialogShowing = false;
        }
        if (z) {
            handleShowDialog(this.mCurrentDialogArgs, true, bundle);
        }
    }
}
