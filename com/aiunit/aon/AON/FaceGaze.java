package com.aiunit.aon.AON;

import android.content.Context;
import android.os.Looper;
import android.os.RemoteException;
import com.aiunit.aon.AON.constants.AONError;
import com.aiunit.aon.AON.constants.AONEventType;
import com.aiunit.aon.common.AONUnit;
import com.aiunit.aon.utils.IAONEventListener;
import com.aiunit.aon.utils.common.CVLog;
import com.aiunit.aon.utils.core.FaceInfo;

/* JADX INFO: loaded from: classes.dex */
public class FaceGaze extends AONUnit {
    private static final int FACE_DETECT_SIZE = 300;
    private static final String TAG = "FaceGaze";
    private IAONEventListener aonlistener;
    private AONEventCallback mAONEventCallback;
    private int mOrientation;

    @Override // com.aiunit.aon.common.AONUnit
    public int getEngineType() {
        return AONEventType.AON_FACE_GAZE_ENGINE;
    }

    public FaceGaze(Context context) {
        super(context);
        this.mAONEventCallback = null;
        this.aonlistener = new IAONEventListener.Stub() { // from class: com.aiunit.aon.AON.FaceGaze.1
            @Override // com.aiunit.aon.utils.IAONEventListener
            public void onEvent(int i, int i2) throws RemoteException {
            }

            @Override // com.aiunit.aon.utils.IAONEventListener
            public void onEventParam(int i, int i2, FaceInfo faceInfo) throws RemoteException {
                CVLog.d(FaceGaze.TAG, "event = " + i2);
                if (i2 == 65540) {
                    i2 = FaceGaze.this.decideFaceGaze(faceInfo);
                }
                if (FaceGaze.this.mAONEventCallback != null) {
                    FaceGaze.this.mAONEventCallback.onAONEvent(i, i2);
                }
            }
        };
    }

    public int registerGaze(AONEventCallback aONEventCallback) throws RemoteException {
        if (aONEventCallback == null) {
            return AONError.ERR_PARAM_INVALID_PARAMS;
        }
        if (this.service == null) {
            return 4099;
        }
        this.mAONEventCallback = aONEventCallback;
        CVLog.i(TAG, "register");
        try {
            return this.service.registerListener(this.aonlistener, AONEventType.AON_FACE_GAZE_ENGINE);
        } catch (RemoteException e) {
            e.printStackTrace();
            return AONError.ERR_REMOTE_EXCEPTION;
        }
    }

    public int unRegisterGaze() throws RemoteException {
        CVLog.i(TAG, "unRegister");
        if (this.service == null) {
            return 4099;
        }
        try {
            return this.service.unRegisterListener(this.aonlistener, AONEventType.AON_FACE_GAZE_ENGINE);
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
            return this.service.start(AONEventType.AON_FACE_GAZE_ENGINE);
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
            return this.service.stop(AONEventType.AON_FACE_GAZE_ENGINE);
        } catch (RemoteException e) {
            e.printStackTrace();
            return AONError.ERR_REMOTE_EXCEPTION;
        } catch (Exception e2) {
            e2.printStackTrace();
            return AONError.ERR_REMOTE_EXCEPTION;
        }
    }

    public void setPhoneOrientation(int i) {
        this.mOrientation = i;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int decideFaceGaze(FaceInfo faceInfo) {
        int i = faceInfo.getmHeight();
        int i2 = faceInfo.getmWidth();
        CVLog.d(TAG, "centerWidth=" + i2 + "   centerHeight=" + i);
        int i3 = this.mOrientation;
        int i4 = 65537;
        if (i3 == 2) {
            if (i2 > 225) {
                return 65538;
            }
        } else if (i3 == 3) {
            if (i2 < 75) {
                return 65538;
            }
        } else if (i3 != 1) {
            float f = faceInfo.getmPitch();
            float f2 = faceInfo.getmYaw();
            float f3 = faceInfo.getmRoll();
            CVLog.d(TAG, "pitch=" + f + "    yaw=" + f2 + "    roll=" + f3);
            StringBuilder sb = new StringBuilder();
            sb.append("mOrientation=");
            sb.append(this.mOrientation);
            CVLog.d(TAG, sb.toString());
            int i5 = this.mOrientation;
            if (i5 == 0) {
                if (f <= -10.0f || f >= 25.0f || Math.abs(f2 + 5.0f) >= 10.0f || Math.abs(f3 + 5.0f) >= 40.0f) {
                    return 65538;
                }
            } else if (i5 == 2) {
                if (f <= -15.0f || f >= 20.0f || f2 <= -5.0f || f2 >= 27.0f || Math.abs(f3) >= 30.0f) {
                    return 65538;
                }
            } else if (i5 == 3) {
                if (f <= -20.0f || f >= 15.0f || f2 <= -32.0f || f2 >= 2.0f || Math.abs(f3) >= 30.0f) {
                    return 65538;
                }
            } else if (i5 != 1) {
                i4 = 65539;
            } else if (f <= -25.0f || f >= 10.0f || Math.abs(f2 + 1.0f) >= 10.0f || Math.abs(f3) >= 40.0f) {
                return 65538;
            }
        } else if (i > 225) {
            return 65538;
        }
        return i4;
    }

    private boolean checkInWorkThread() {
        return Thread.currentThread() != Looper.getMainLooper().getThread();
    }
}
