package com.coloros.systemui.smartlock;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* JADX INFO: loaded from: classes2.dex */
public interface ISmartLockInterface extends IInterface {

    public static class Default implements ISmartLockInterface {
        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }

        @Override // com.coloros.systemui.smartlock.ISmartLockInterface
        public int getSmartLockMode() throws RemoteException {
            return 0;
        }

        @Override // com.coloros.systemui.smartlock.ISmartLockInterface
        public boolean isSmartLockActiveMode() throws RemoteException {
            return false;
        }

        @Override // com.coloros.systemui.smartlock.ISmartLockInterface
        public void notifySmartLock(int i) throws RemoteException {
        }

        @Override // com.coloros.systemui.smartlock.ISmartLockInterface
        public void register(ISmartLockCallback iSmartLockCallback) throws RemoteException {
        }

        @Override // com.coloros.systemui.smartlock.ISmartLockInterface
        public void unregister(ISmartLockCallback iSmartLockCallback) throws RemoteException {
        }
    }

    int getSmartLockMode() throws RemoteException;

    boolean isSmartLockActiveMode() throws RemoteException;

    void notifySmartLock(int i) throws RemoteException;

    void register(ISmartLockCallback iSmartLockCallback) throws RemoteException;

    void unregister(ISmartLockCallback iSmartLockCallback) throws RemoteException;

    public static abstract class Stub extends Binder implements ISmartLockInterface {
        private static final String DESCRIPTOR = "com.coloros.systemui.smartlock.ISmartLockInterface";
        static final int TRANSACTION_getSmartLockMode = 2;
        static final int TRANSACTION_isSmartLockActiveMode = 1;
        static final int TRANSACTION_notifySmartLock = 3;
        static final int TRANSACTION_register = 4;
        static final int TRANSACTION_unregister = 5;

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public Stub() {
            attachInterface(this, DESCRIPTOR);
        }

        public static ISmartLockInterface asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface(DESCRIPTOR);
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof ISmartLockInterface)) {
                return (ISmartLockInterface) iInterfaceQueryLocalInterface;
            }
            return new Proxy(iBinder);
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) throws RemoteException {
            if (i == 1) {
                parcel.enforceInterface(DESCRIPTOR);
                boolean zIsSmartLockActiveMode = isSmartLockActiveMode();
                parcel2.writeNoException();
                parcel2.writeInt(zIsSmartLockActiveMode ? 1 : 0);
                return true;
            }
            if (i == 2) {
                parcel.enforceInterface(DESCRIPTOR);
                int smartLockMode = getSmartLockMode();
                parcel2.writeNoException();
                parcel2.writeInt(smartLockMode);
                return true;
            }
            if (i == 3) {
                parcel.enforceInterface(DESCRIPTOR);
                notifySmartLock(parcel.readInt());
                parcel2.writeNoException();
                return true;
            }
            if (i == 4) {
                parcel.enforceInterface(DESCRIPTOR);
                register(ISmartLockCallback.Stub.asInterface(parcel.readStrongBinder()));
                parcel2.writeNoException();
                return true;
            }
            if (i != 5) {
                if (i == 1598968902) {
                    parcel2.writeString(DESCRIPTOR);
                    return true;
                }
                return super.onTransact(i, parcel, parcel2, i2);
            }
            parcel.enforceInterface(DESCRIPTOR);
            unregister(ISmartLockCallback.Stub.asInterface(parcel.readStrongBinder()));
            parcel2.writeNoException();
            return true;
        }

        private static class Proxy implements ISmartLockInterface {
            public static ISmartLockInterface sDefaultImpl;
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

            @Override // com.coloros.systemui.smartlock.ISmartLockInterface
            public boolean isSmartLockActiveMode() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (!this.mRemote.transact(1, parcelObtain, parcelObtain2, 0) && Stub.getDefaultImpl() != null) {
                        return Stub.getDefaultImpl().isSmartLockActiveMode();
                    }
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.coloros.systemui.smartlock.ISmartLockInterface
            public int getSmartLockMode() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (!this.mRemote.transact(2, parcelObtain, parcelObtain2, 0) && Stub.getDefaultImpl() != null) {
                        return Stub.getDefaultImpl().getSmartLockMode();
                    }
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.coloros.systemui.smartlock.ISmartLockInterface
            public void notifySmartLock(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    if (!this.mRemote.transact(3, parcelObtain, parcelObtain2, 0) && Stub.getDefaultImpl() != null) {
                        Stub.getDefaultImpl().notifySmartLock(i);
                    } else {
                        parcelObtain2.readException();
                    }
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.coloros.systemui.smartlock.ISmartLockInterface
            public void register(ISmartLockCallback iSmartLockCallback) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeStrongBinder(iSmartLockCallback != null ? iSmartLockCallback.asBinder() : null);
                    if (!this.mRemote.transact(4, parcelObtain, parcelObtain2, 0) && Stub.getDefaultImpl() != null) {
                        Stub.getDefaultImpl().register(iSmartLockCallback);
                    } else {
                        parcelObtain2.readException();
                    }
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.coloros.systemui.smartlock.ISmartLockInterface
            public void unregister(ISmartLockCallback iSmartLockCallback) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeStrongBinder(iSmartLockCallback != null ? iSmartLockCallback.asBinder() : null);
                    if (!this.mRemote.transact(5, parcelObtain, parcelObtain2, 0) && Stub.getDefaultImpl() != null) {
                        Stub.getDefaultImpl().unregister(iSmartLockCallback);
                    } else {
                        parcelObtain2.readException();
                    }
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }
        }

        public static boolean setDefaultImpl(ISmartLockInterface iSmartLockInterface) {
            if (Proxy.sDefaultImpl != null || iSmartLockInterface == null) {
                return false;
            }
            Proxy.sDefaultImpl = iSmartLockInterface;
            return true;
        }

        public static ISmartLockInterface getDefaultImpl() {
            return Proxy.sDefaultImpl;
        }
    }
}
