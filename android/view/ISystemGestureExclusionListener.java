package android.view;

import android.graphics.Region;
import android.os.IBinder;
import android.os.IInterface;
import android.os.RemoteException;

/* JADX INFO: loaded from: classes.dex */
public interface ISystemGestureExclusionListener extends IInterface {
    void onSystemGestureExclusionChanged(int i, Region region) throws RemoteException;

    void onSystemGestureExclusionChanged(int i, Region region, Region region2) throws RemoteException;

    public static abstract class Stub implements ISystemGestureExclusionListener {
        @Override // android.os.IInterface
        public IBinder asBinder() {
            throw new RuntimeException("stub");
        }
    }
}
