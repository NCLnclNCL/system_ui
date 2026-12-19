package com.coloros.systemui.keyguard.attention;

import android.os.Handler;
import android.os.HandlerThread;
import android.os.RemoteException;
import android.os.SystemClock;
import android.service.attention.AttentionService;
import com.aiunit.aon.AON.AONEventCallback;
import com.aiunit.aon.AON.FaceGaze;
import com.aiunit.aon.common.ConnectionCallback;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.util.KgdLogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class ColorAttentionService extends AttentionService {
    private static final String TAG = "ColorAttentionService";
    private AttentionService.AttentionCallback mAttentionCallback;
    private Handler mAttentionHandler;
    private HandlerThread mAttentionWorkThread;
    private FaceGaze mFaceGaze;
    private boolean mIsServiceConnect;
    private long mStartTime;
    private int mRegisterResult = 4097;
    private AONEventCallback mAonEventCallback = new AONEventCallback() { // from class: com.coloros.systemui.keyguard.attention.-$$Lambda$ColorAttentionService$YYmWmWmQLYtAjf1DiuQySP2daYY
        @Override // com.aiunit.aon.AON.AONEventCallback
        public final void onAONEvent(int i, int i2) {
            this.f$0.lambda$new$3$ColorAttentionService(i, i2);
        }
    };

    private boolean isCameraError(int i) {
        return (i >= 24577 && i <= 24583) || i == 24624 || i == 24625;
    }

    public void onCreate() {
        super.onCreate();
        if (KeyguardFeatureOption.isSupportAonHardware()) {
            this.mAttentionWorkThread = new HandlerThread("ColorAttention Thread");
            this.mAttentionWorkThread.setPriority(10);
            this.mAttentionWorkThread.start();
            this.mAttentionHandler = new Handler(this.mAttentionWorkThread.getLooper());
            KgdLogUtil.normal(TAG, "onCreate id=" + getUserId());
        }
    }

    public void onDestroy() {
        super.onDestroy();
        if (KeyguardFeatureOption.isSupportAonHardware()) {
            this.mAttentionHandler.removeCallbacksAndMessages(null);
            this.mAttentionWorkThread.quit();
            if (this.mFaceGaze != null) {
                lambda$null$1$ColorAttentionService();
                destroyFaceGaze();
            }
            KgdLogUtil.normal(TAG, "onDestroy id=" + getUserId());
        }
    }

    public void onCheckAttention(final AttentionService.AttentionCallback attentionCallback) {
        if (KeyguardFeatureOption.isSupportAonHardware()) {
            KgdLogUtil.normal(TAG, "onCheckAttention");
            this.mAttentionHandler.post(new Runnable() { // from class: com.coloros.systemui.keyguard.attention.-$$Lambda$ColorAttentionService$NQst9li4dNx1J8vDbG2P4QCYrJI
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onCheckAttention$0$ColorAttentionService(attentionCallback);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: handleCheckAttention, reason: merged with bridge method [inline-methods] */
    public void lambda$onCheckAttention$0$ColorAttentionService(AttentionService.AttentionCallback attentionCallback) {
        this.mAttentionCallback = attentionCallback;
        if (initVisionUnitIfNeed()) {
            return;
        }
        registerAndStartCamera();
    }

    private boolean initVisionUnitIfNeed() {
        if (this.mIsServiceConnect) {
            return false;
        }
        destroyFaceGaze();
        this.mFaceGaze = new FaceGaze(getApplicationContext());
        this.mFaceGaze.init(getApplicationContext(), new AnonymousClass1());
        return true;
    }

    /* JADX INFO: renamed from: com.coloros.systemui.keyguard.attention.ColorAttentionService$1, reason: invalid class name */
    class AnonymousClass1 implements ConnectionCallback {
        AnonymousClass1() {
        }

        @Override // com.aiunit.aon.common.ConnectionCallback
        public void onServiceConnect() {
            KgdLogUtil.normal(ColorAttentionService.TAG, "onServiceConnect");
            ColorAttentionService.this.mAttentionHandler.post(new Runnable() { // from class: com.coloros.systemui.keyguard.attention.-$$Lambda$ColorAttentionService$1$_KG2d-O_bhbNzmuejoLp_tP28EE
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onServiceConnect$0$ColorAttentionService$1();
                }
            });
        }

        @Override // com.aiunit.aon.common.ConnectionCallback
        public void onServiceDisconnect() {
            KgdLogUtil.normal(ColorAttentionService.TAG, "onServiceDisconnect");
            ColorAttentionService.this.mAttentionHandler.post(new Runnable() { // from class: com.coloros.systemui.keyguard.attention.-$$Lambda$ColorAttentionService$1$ux8_1oTn--A5jJNkBJxoePXTSj0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onServiceDisconnect$1$ColorAttentionService$1();
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* JADX INFO: renamed from: connect, reason: merged with bridge method [inline-methods] */
        public void lambda$onServiceConnect$0$ColorAttentionService$1() {
            ColorAttentionService.this.mIsServiceConnect = true;
            ColorAttentionService.this.mFaceGaze.prepareService();
            ColorAttentionService.this.registerAndStartCamera();
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* JADX INFO: renamed from: disconnect, reason: merged with bridge method [inline-methods] */
        public void lambda$onServiceDisconnect$1$ColorAttentionService$1() {
            ColorAttentionService.this.mIsServiceConnect = false;
            ColorAttentionService.this.lambda$null$1$ColorAttentionService();
            ColorAttentionService.this.destroyFaceGaze();
        }
    }

    public /* synthetic */ void lambda$new$3$ColorAttentionService(int i, int i2) {
        KgdLogUtil.normal(TAG, "onAONEvent, eventType=" + i + ", event=" + i2 + ", face registerGaze whole time: " + (System.currentTimeMillis() - this.mStartTime) + " ms");
        if (isCameraError(i2)) {
            this.mAttentionHandler.post(new Runnable() { // from class: com.coloros.systemui.keyguard.attention.-$$Lambda$ColorAttentionService$1Q-SZulzL2tGLT2PeXGusZuU_zc
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$null$1$ColorAttentionService();
                }
            });
            return;
        }
        FaceGaze faceGaze = this.mFaceGaze;
        if (faceGaze != null && i == faceGaze.getEngineType() && i2 == 65537) {
            this.mAttentionHandler.post(new Runnable() { // from class: com.coloros.systemui.keyguard.attention.-$$Lambda$ColorAttentionService$nX1OSEOEP75C2GUaAL-r0XtpZTw
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$null$2$ColorAttentionService();
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void registerAndStartCamera() {
        FaceGaze faceGaze = this.mFaceGaze;
        if (faceGaze == null) {
            return;
        }
        try {
            if (this.mRegisterResult != 0) {
                this.mRegisterResult = faceGaze.registerGaze(this.mAonEventCallback);
                KgdLogUtil.normal(TAG, "registerAndStartCamera, registerResult=" + this.mRegisterResult);
            }
            if (this.mRegisterResult == 0) {
                this.mStartTime = System.currentTimeMillis();
                int iStart = this.mFaceGaze.start();
                this.mFaceGaze.setPhoneOrientation(0);
                KgdLogUtil.normal(TAG, "registerAndStartCamera, startResult = " + iStart);
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        } catch (Exception e2) {
            e2.printStackTrace();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: unregisterAndStopCamera, reason: merged with bridge method [inline-methods] */
    public void lambda$null$1$ColorAttentionService() {
        FaceGaze faceGaze = this.mFaceGaze;
        if (faceGaze == null) {
            return;
        }
        try {
            try {
                try {
                    KgdLogUtil.normal(TAG, "unregisterAndStopCamera, stopResult = " + faceGaze.stop() + ", unregisterResult = " + this.mFaceGaze.unRegisterGaze());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } catch (RemoteException e2) {
                e2.printStackTrace();
            }
        } finally {
            this.mRegisterResult = 4097;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: dealwithResult, reason: merged with bridge method [inline-methods] */
    public void lambda$null$2$ColorAttentionService() {
        AttentionService.AttentionCallback attentionCallback = this.mAttentionCallback;
        if (attentionCallback != null) {
            attentionCallback.onSuccess(1, SystemClock.uptimeMillis());
            lambda$null$1$ColorAttentionService();
        }
    }

    public void onCancelAttentionCheck(final AttentionService.AttentionCallback attentionCallback) {
        if (KeyguardFeatureOption.isSupportAonHardware()) {
            KgdLogUtil.normal(TAG, "onCancelAttentionCheck");
            this.mAttentionHandler.post(new Runnable() { // from class: com.coloros.systemui.keyguard.attention.-$$Lambda$ColorAttentionService$e2Mzzr_nhHXrLvOUf5bLJzTGP_4
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onCancelAttentionCheck$4$ColorAttentionService(attentionCallback);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: handleCancelAttentionCheck, reason: merged with bridge method [inline-methods] */
    public void lambda$onCancelAttentionCheck$4$ColorAttentionService(AttentionService.AttentionCallback attentionCallback) {
        if (this.mFaceGaze == null) {
            return;
        }
        if (attentionCallback != null) {
            attentionCallback.onFailure(3);
        }
        lambda$null$1$ColorAttentionService();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void destroyFaceGaze() {
        try {
            if (this.mFaceGaze != null) {
                this.mFaceGaze.destroy();
            }
        } catch (Exception e) {
            KgdLogUtil.normal(TAG, "destroyFaceGaze, e:" + e.toString());
        }
    }
}
