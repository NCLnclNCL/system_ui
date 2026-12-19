package com.aiunit.aon.AON;

import android.content.Context;
import android.os.RemoteException;
import com.aiunit.aon.AON.constants.AONError;
import com.aiunit.aon.AON.constants.AONEventType;
import com.aiunit.aon.common.AONUnit;
import com.aiunit.aon.utils.IAONEventListener;
import com.aiunit.aon.utils.common.CVLog;
import com.aiunit.aon.utils.core.FaceInfo;

/* JADX INFO: loaded from: classes.dex */
public class AnswerPhoneGesture extends AONUnit {
    private static final String TAG = "AnswerPhoneGesture";
    private IAONEventListener aonlistener;
    private AONEventCallback mAONEventCallback;

    @Override // com.aiunit.aon.common.AONUnit
    public int getEngineType() {
        return AONEventType.AON_PHONE_GESTURE_ENGINE;
    }

    public AnswerPhoneGesture(Context context) {
        super(context);
        this.mAONEventCallback = null;
        this.aonlistener = new IAONEventListener.Stub() { // from class: com.aiunit.aon.AON.AnswerPhoneGesture.1
            @Override // com.aiunit.aon.utils.IAONEventListener
            public void onEventParam(int i, int i2, FaceInfo faceInfo) throws RemoteException {
            }

            @Override // com.aiunit.aon.utils.IAONEventListener
            public void onEvent(int i, int i2) throws RemoteException {
                CVLog.d(AnswerPhoneGesture.TAG, "event=" + i2);
                if (AnswerPhoneGesture.this.mAONEventCallback != null) {
                    AnswerPhoneGesture.this.mAONEventCallback.onAONEvent(i, i2);
                }
            }
        };
    }

    public int registerAnswerPhoneGesture(AONEventCallback aONEventCallback) throws RemoteException {
        if (aONEventCallback == null) {
            return AONError.ERR_PARAM_INVALID_PARAMS;
        }
        if (this.service == null) {
            return 4099;
        }
        this.mAONEventCallback = aONEventCallback;
        CVLog.i(TAG, "register");
        try {
            return this.service.registerListener(this.aonlistener, AONEventType.AON_PHONE_GESTURE_ENGINE);
        } catch (RemoteException e) {
            e.printStackTrace();
            return AONError.ERR_REMOTE_EXCEPTION;
        } catch (Exception e2) {
            e2.printStackTrace();
            return AONError.ERR_REMOTE_EXCEPTION;
        }
    }

    public int unRegisterAnswerPhoneGesture() throws RemoteException {
        CVLog.i(TAG, "unRegister");
        if (this.service == null) {
            return 4099;
        }
        try {
            return this.service.unRegisterListener(this.aonlistener, AONEventType.AON_PHONE_GESTURE_ENGINE);
        } catch (RemoteException e) {
            e.printStackTrace();
            return AONError.ERR_REMOTE_EXCEPTION;
        } catch (Exception e2) {
            e2.printStackTrace();
            return AONError.ERR_REMOTE_EXCEPTION;
        }
    }

    public int start() {
        CVLog.i(TAG, "start");
        if (this.service == null) {
            return 4099;
        }
        try {
            return this.service.start(AONEventType.AON_PHONE_GESTURE_ENGINE);
        } catch (RemoteException e) {
            e.printStackTrace();
            return AONError.ERR_REMOTE_EXCEPTION;
        } catch (Exception e2) {
            e2.printStackTrace();
            return AONError.ERR_REMOTE_EXCEPTION;
        }
    }

    public int stop() {
        CVLog.i(TAG, "stop");
        if (this.service == null) {
            return 4099;
        }
        try {
            return this.service.stop(AONEventType.AON_PHONE_GESTURE_ENGINE);
        } catch (RemoteException e) {
            e.printStackTrace();
            return AONError.ERR_REMOTE_EXCEPTION;
        } catch (Exception e2) {
            e2.printStackTrace();
            return AONError.ERR_REMOTE_EXCEPTION;
        }
    }
}
