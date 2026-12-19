package org.codeaurora.internal;

import android.os.RemoteException;
import android.util.Log;

/* JADX INFO: loaded from: classes3.dex */
public class NetworkCallbackBase extends INetworkCallback.Stub {
    private static final String TAG = "NetworkCallbackBase";

    @Override // org.codeaurora.internal.INetworkCallback
    public void on5gStatus(int i, Token token, Status status, boolean z) throws RemoteException {
        Log.d(TAG, "on5gStatus: slotId = " + i + " token = " + token + " status" + status + " enableStatus = " + z);
    }

    @Override // org.codeaurora.internal.INetworkCallback
    public void onNrDcParam(int i, Token token, Status status, DcParam dcParam) throws RemoteException {
        Log.d(TAG, "onNrDcParam: slotId = " + i + " token = " + token + " status" + status + " dcParam = " + dcParam);
    }

    public void onSignalStrength(int i, Token token, Status status, SignalStrength signalStrength) throws RemoteException {
        Log.d(TAG, "onSignalStrength: slotId = " + i + " token = " + token + " status" + status + " signalStrength = " + signalStrength);
    }

    @Override // org.codeaurora.internal.INetworkCallback
    public void onAnyNrBearerAllocation(int i, Token token, Status status, BearerAllocationStatus bearerAllocationStatus) throws RemoteException {
        Log.d(TAG, "onNrBearerAllocationChange: slotId = " + i + " token = " + token + " status" + status + " bearerStatus = " + bearerAllocationStatus);
    }

    @Override // org.codeaurora.internal.INetworkCallback
    public void onUpperLayerIndInfo(int i, Token token, Status status, UpperLayerIndInfo upperLayerIndInfo) throws RemoteException {
        Log.d(TAG, "onUpperLayerIndInfo: slotId = " + i + " token = " + token + " status" + status + " UpperLayerIndInfo = " + upperLayerIndInfo);
    }

    public void on5gConfigInfo(int i, Token token, Status status, NrConfigType nrConfigType) throws RemoteException {
        Log.d(TAG, "on5gConfigInfo: slotId = " + i + " token = " + token + " status" + status + " NrConfigType = " + nrConfigType);
    }

    public void onNrIconType(int i, Token token, Status status, NrIconType nrIconType) throws RemoteException {
        Log.d(TAG, "onNrIconType: slotId = " + i + " token = " + token + " status" + status + " NrIconType = " + nrIconType);
    }
}
