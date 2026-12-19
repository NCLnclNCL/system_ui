package com.coloros.systemui.edgepanel;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* JADX INFO: loaded from: classes2.dex */
public interface IEdgePanelCallback extends IInterface {

    public static class Default implements IEdgePanelCallback {
        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }

        @Override // com.coloros.systemui.edgepanel.IEdgePanelCallback
        public void onDockedStackExistsChanged(boolean z) throws RemoteException {
        }

        @Override // com.coloros.systemui.edgepanel.IEdgePanelCallback
        public void onMinimize(boolean z) throws RemoteException {
        }
    }

    void onDockedStackExistsChanged(boolean z) throws RemoteException;

    void onMinimize(boolean z) throws RemoteException;

    public static abstract class Stub extends Binder implements IEdgePanelCallback {
        private static final String DESCRIPTOR = "com.coloros.systemui.edgepanel.IEdgePanelCallback";
        static final int TRANSACTION_onDockedStackExistsChanged = 1;
        static final int TRANSACTION_onMinimize = 2;

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public Stub() {
            attachInterface(this, DESCRIPTOR);
        }

        public static IEdgePanelCallback asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface(DESCRIPTOR);
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof IEdgePanelCallback)) {
                return (IEdgePanelCallback) iInterfaceQueryLocalInterface;
            }
            return new Proxy(iBinder);
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) throws RemoteException {
            if (i == 1) {
                parcel.enforceInterface(DESCRIPTOR);
                onDockedStackExistsChanged(parcel.readInt() != 0);
                return true;
            }
            if (i == 2) {
                parcel.enforceInterface(DESCRIPTOR);
                onMinimize(parcel.readInt() != 0);
                return true;
            }
            if (i == 1598968902) {
                parcel2.writeString(DESCRIPTOR);
                return true;
            }
            return super.onTransact(i, parcel, parcel2, i2);
        }

        private static class Proxy implements IEdgePanelCallback {
            public static IEdgePanelCallback sDefaultImpl;
            private IBinder mRemote;

            public String getInterfaceDescriptor() {
                return Stub.DESCRIPTOR;
            }

            Proxy(IBinder iBinder) {
                this.mRemote = iBinder;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            @Override // com.coloros.systemui.edgepanel.IEdgePanelCallback
            public void onDockedStackExistsChanged(boolean z) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(z ? 1 : 0);
                    if (this.mRemote.transact(1, parcelObtain, null, 1) || Stub.getDefaultImpl() == null) {
                        return;
                    }
                    Stub.getDefaultImpl().onDockedStackExistsChanged(z);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // com.coloros.systemui.edgepanel.IEdgePanelCallback
            public void onMinimize(boolean z) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(z ? 1 : 0);
                    if (this.mRemote.transact(2, parcelObtain, null, 1) || Stub.getDefaultImpl() == null) {
                        return;
                    }
                    Stub.getDefaultImpl().onMinimize(z);
                } finally {
                    parcelObtain.recycle();
                }
            }
        }

        public static boolean setDefaultImpl(IEdgePanelCallback iEdgePanelCallback) {
            if (Proxy.sDefaultImpl != null || iEdgePanelCallback == null) {
                return false;
            }
            Proxy.sDefaultImpl = iEdgePanelCallback;
            return true;
        }

        public static IEdgePanelCallback getDefaultImpl() {
            return Proxy.sDefaultImpl;
        }
    }
}
