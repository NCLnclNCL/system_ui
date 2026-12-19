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
public class GestureCourseRecognize extends AONUnit {
    private static final String TAG = "GestureCourseRecognize";
    private IAONEventListener aonlistener;
    private AONEventCallback mAONEventCallback;

    @Override // com.aiunit.aon.common.AONUnit
    public int getEngineType() {
        return AONEventType.AON_GESTURE_COURSE_ENGINE;
    }

    public GestureCourseRecognize(Context context) {
        super(context);
        this.mAONEventCallback = null;
        this.aonlistener = new IAONEventListener.Stub() { // from class: com.aiunit.aon.AON.GestureCourseRecognize.1
            @Override // com.aiunit.aon.utils.IAONEventListener
            public void onEventParam(int i, int i2, FaceInfo faceInfo) throws RemoteException {
            }

            @Override // com.aiunit.aon.utils.IAONEventListener
            public void onEvent(int i, int i2) throws RemoteException {
                CVLog.d(GestureCourseRecognize.TAG, "event=" + i2);
                if (GestureCourseRecognize.this.mAONEventCallback != null) {
                    GestureCourseRecognize.this.mAONEventCallback.onAONEvent(i, i2);
                }
            }
        };
    }

    public int registerGestureCourse(AONEventCallback aONEventCallback) throws RemoteException {
        if (aONEventCallback == null) {
            return AONError.ERR_PARAM_INVALID_PARAMS;
        }
        if (this.service == null) {
            return 4099;
        }
        this.mAONEventCallback = aONEventCallback;
        CVLog.i(TAG, "register");
        try {
            return this.service.registerListener(this.aonlistener, AONEventType.AON_GESTURE_COURSE_ENGINE);
        } catch (RemoteException e) {
            e.printStackTrace();
            return AONError.ERR_REMOTE_EXCEPTION;
        } catch (Exception e2) {
            e2.printStackTrace();
            return AONError.ERR_REMOTE_EXCEPTION;
        }
    }

    public int unRegisterGestureCourse() throws RemoteException {
        CVLog.i(TAG, "unRegister");
        if (this.service == null) {
            return 4099;
        }
        try {
            return this.service.unRegisterListener(this.aonlistener, AONEventType.AON_GESTURE_COURSE_ENGINE);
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
            return this.service.start(AONEventType.AON_GESTURE_COURSE_ENGINE);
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
            return this.service.stop(AONEventType.AON_GESTURE_COURSE_ENGINE);
        } catch (RemoteException e) {
            e.printStackTrace();
            return AONError.ERR_REMOTE_EXCEPTION;
        } catch (Exception e2) {
            e2.printStackTrace();
            return AONError.ERR_REMOTE_EXCEPTION;
        }
    }

    public void setGestureCourseStateOuter(int i) {
        try {
            this.service.setGestureCourseState(i);
        } catch (RemoteException e) {
            e.printStackTrace();
        } catch (Exception e2) {
            e2.printStackTrace();
        }
    }
}
