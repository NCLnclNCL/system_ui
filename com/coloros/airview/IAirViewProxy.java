package com.coloros.airview;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* JADX INFO: loaded from: classes2.dex */
public interface IAirViewProxy extends IInterface {

    public static class Default implements IAirViewProxy {
        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }

        @Override // com.coloros.airview.IAirViewProxy
        public void cancel(String str) throws RemoteException {
        }

        @Override // com.coloros.airview.IAirViewProxy
        public void display(String str, String str2) throws RemoteException {
        }
    }

    void cancel(String str) throws RemoteException;

    void display(String str, String str2) throws RemoteException;

    public static abstract class Stub extends Binder implements IAirViewProxy {
        private static final String DESCRIPTOR = "com.coloros.airview.IAirViewProxy";
        static final int TRANSACTION_cancel = 2;
        static final int TRANSACTION_display = 1;

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public Stub() {
            attachInterface(this, DESCRIPTOR);
        }

        public static IAirViewProxy asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface(DESCRIPTOR);
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof IAirViewProxy)) {
                return (IAirViewProxy) iInterfaceQueryLocalInterface;
            }
            return new Proxy(iBinder);
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) throws RemoteException {
            if (i == 1) {
                parcel.enforceInterface(DESCRIPTOR);
                display(parcel.readString(), parcel.readString());
                return true;
            }
            if (i == 2) {
                parcel.enforceInterface(DESCRIPTOR);
                cancel(parcel.readString());
                return true;
            }
            if (i == 1598968902) {
                parcel2.writeString(DESCRIPTOR);
                return true;
            }
            return super.onTransact(i, parcel, parcel2, i2);
        }

        private static class Proxy implements IAirViewProxy {
            public static IAirViewProxy sDefaultImpl;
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

            @Override // com.coloros.airview.IAirViewProxy
            public void display(String str, String str2) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeString(str);
                    parcelObtain.writeString(str2);
                    if (this.mRemote.transact(1, parcelObtain, null, 1) || Stub.getDefaultImpl() == null) {
                        return;
                    }
                    Stub.getDefaultImpl().display(str, str2);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // com.coloros.airview.IAirViewProxy
            public void cancel(String str) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeString(str);
                    if (this.mRemote.transact(2, parcelObtain, null, 1) || Stub.getDefaultImpl() == null) {
                        return;
                    }
                    Stub.getDefaultImpl().cancel(str);
                } finally {
                    parcelObtain.recycle();
                }
            }
        }

        public static boolean setDefaultImpl(IAirViewProxy iAirViewProxy) {
            if (Proxy.sDefaultImpl != null || iAirViewProxy == null) {
                return false;
            }
            Proxy.sDefaultImpl = iAirViewProxy;
            return true;
        }

        public static IAirViewProxy getDefaultImpl() {
            return Proxy.sDefaultImpl;
        }
    }
}
