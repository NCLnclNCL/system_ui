package com.aiunit.aon.utils;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* JADX INFO: loaded from: classes.dex */
public interface IAONService extends IInterface {

    public static class Default implements IAONService {
        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }

        @Override // com.aiunit.aon.utils.IAONService
        public String getServerState() throws RemoteException {
            return null;
        }

        @Override // com.aiunit.aon.utils.IAONService
        public String getVersionInfo() throws RemoteException {
            return null;
        }

        @Override // com.aiunit.aon.utils.IAONService
        public int registerListener(IAONEventListener iAONEventListener, int i) throws RemoteException {
            return 0;
        }

        @Override // com.aiunit.aon.utils.IAONService
        public int setGestureCourseState(int i) throws RemoteException {
            return 0;
        }

        @Override // com.aiunit.aon.utils.IAONService
        public int start(int i) throws RemoteException {
            return 0;
        }

        @Override // com.aiunit.aon.utils.IAONService
        public int stop(int i) throws RemoteException {
            return 0;
        }

        @Override // com.aiunit.aon.utils.IAONService
        public int unRegisterListener(IAONEventListener iAONEventListener, int i) throws RemoteException {
            return 0;
        }
    }

    String getServerState() throws RemoteException;

    String getVersionInfo() throws RemoteException;

    int registerListener(IAONEventListener iAONEventListener, int i) throws RemoteException;

    int setGestureCourseState(int i) throws RemoteException;

    int start(int i) throws RemoteException;

    int stop(int i) throws RemoteException;

    int unRegisterListener(IAONEventListener iAONEventListener, int i) throws RemoteException;

    public static abstract class Stub extends Binder implements IAONService {
        private static final String DESCRIPTOR = "com.aiunit.aon.utils.IAONService";
        static final int TRANSACTION_getServerState = 1;
        static final int TRANSACTION_getVersionInfo = 2;
        static final int TRANSACTION_registerListener = 5;
        static final int TRANSACTION_setGestureCourseState = 7;
        static final int TRANSACTION_start = 3;
        static final int TRANSACTION_stop = 4;
        static final int TRANSACTION_unRegisterListener = 6;

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public Stub() {
            attachInterface(this, DESCRIPTOR);
        }

        public static IAONService asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface(DESCRIPTOR);
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof IAONService)) {
                return (IAONService) iInterfaceQueryLocalInterface;
            }
            return new Proxy(iBinder);
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) throws RemoteException {
            if (i == 1598968902) {
                parcel2.writeString(DESCRIPTOR);
                return true;
            }
            switch (i) {
                case 1:
                    parcel.enforceInterface(DESCRIPTOR);
                    String serverState = getServerState();
                    parcel2.writeNoException();
                    parcel2.writeString(serverState);
                    return true;
                case 2:
                    parcel.enforceInterface(DESCRIPTOR);
                    String versionInfo = getVersionInfo();
                    parcel2.writeNoException();
                    parcel2.writeString(versionInfo);
                    return true;
                case 3:
                    parcel.enforceInterface(DESCRIPTOR);
                    int iStart = start(parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(iStart);
                    return true;
                case 4:
                    parcel.enforceInterface(DESCRIPTOR);
                    int iStop = stop(parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(iStop);
                    return true;
                case 5:
                    parcel.enforceInterface(DESCRIPTOR);
                    int iRegisterListener = registerListener(IAONEventListener.Stub.asInterface(parcel.readStrongBinder()), parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(iRegisterListener);
                    return true;
                case 6:
                    parcel.enforceInterface(DESCRIPTOR);
                    int iUnRegisterListener = unRegisterListener(IAONEventListener.Stub.asInterface(parcel.readStrongBinder()), parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(iUnRegisterListener);
                    return true;
                case 7:
                    parcel.enforceInterface(DESCRIPTOR);
                    int gestureCourseState = setGestureCourseState(parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(gestureCourseState);
                    return true;
                default:
                    return super.onTransact(i, parcel, parcel2, i2);
            }
        }

        private static class Proxy implements IAONService {
            public static IAONService sDefaultImpl;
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

            @Override // com.aiunit.aon.utils.IAONService
            public String getServerState() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (!this.mRemote.transact(1, parcelObtain, parcelObtain2, 0) && Stub.getDefaultImpl() != null) {
                        return Stub.getDefaultImpl().getServerState();
                    }
                    parcelObtain2.readException();
                    return parcelObtain2.readString();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.aiunit.aon.utils.IAONService
            public String getVersionInfo() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (!this.mRemote.transact(2, parcelObtain, parcelObtain2, 0) && Stub.getDefaultImpl() != null) {
                        return Stub.getDefaultImpl().getVersionInfo();
                    }
                    parcelObtain2.readException();
                    return parcelObtain2.readString();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.aiunit.aon.utils.IAONService
            public int start(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    if (!this.mRemote.transact(3, parcelObtain, parcelObtain2, 0) && Stub.getDefaultImpl() != null) {
                        return Stub.getDefaultImpl().start(i);
                    }
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.aiunit.aon.utils.IAONService
            public int stop(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    if (!this.mRemote.transact(4, parcelObtain, parcelObtain2, 0) && Stub.getDefaultImpl() != null) {
                        return Stub.getDefaultImpl().stop(i);
                    }
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.aiunit.aon.utils.IAONService
            public int registerListener(IAONEventListener iAONEventListener, int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeStrongBinder(iAONEventListener != null ? iAONEventListener.asBinder() : null);
                    parcelObtain.writeInt(i);
                    if (!this.mRemote.transact(5, parcelObtain, parcelObtain2, 0) && Stub.getDefaultImpl() != null) {
                        return Stub.getDefaultImpl().registerListener(iAONEventListener, i);
                    }
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.aiunit.aon.utils.IAONService
            public int unRegisterListener(IAONEventListener iAONEventListener, int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeStrongBinder(iAONEventListener != null ? iAONEventListener.asBinder() : null);
                    parcelObtain.writeInt(i);
                    if (!this.mRemote.transact(6, parcelObtain, parcelObtain2, 0) && Stub.getDefaultImpl() != null) {
                        return Stub.getDefaultImpl().unRegisterListener(iAONEventListener, i);
                    }
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.aiunit.aon.utils.IAONService
            public int setGestureCourseState(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    if (!this.mRemote.transact(7, parcelObtain, parcelObtain2, 0) && Stub.getDefaultImpl() != null) {
                        return Stub.getDefaultImpl().setGestureCourseState(i);
                    }
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }
        }

        public static boolean setDefaultImpl(IAONService iAONService) {
            if (Proxy.sDefaultImpl != null || iAONService == null) {
                return false;
            }
            Proxy.sDefaultImpl = iAONService;
            return true;
        }

        public static IAONService getDefaultImpl() {
            return Proxy.sDefaultImpl;
        }
    }
}
