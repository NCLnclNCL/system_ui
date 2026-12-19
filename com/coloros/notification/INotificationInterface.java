package com.coloros.notification;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import android.service.notification.StatusBarNotification;

/* JADX INFO: loaded from: classes2.dex */
public interface INotificationInterface extends IInterface {

    public static class Default implements INotificationInterface {
        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }

        @Override // com.coloros.notification.INotificationInterface
        public boolean sbnIsFold(StatusBarNotification statusBarNotification) throws RemoteException {
            return false;
        }

        @Override // com.coloros.notification.INotificationInterface
        public boolean shouldShowHeadsup(String str, int i) throws RemoteException {
            return false;
        }

        @Override // com.coloros.notification.INotificationInterface
        public boolean shouldShowOnKeyguard(String str) throws RemoteException {
            return false;
        }
    }

    boolean sbnIsFold(StatusBarNotification statusBarNotification) throws RemoteException;

    boolean shouldShowHeadsup(String str, int i) throws RemoteException;

    boolean shouldShowOnKeyguard(String str) throws RemoteException;

    public static abstract class Stub extends Binder implements INotificationInterface {
        private static final String DESCRIPTOR = "com.coloros.notification.INotificationInterface";
        static final int TRANSACTION_sbnIsFold = 3;
        static final int TRANSACTION_shouldShowHeadsup = 2;
        static final int TRANSACTION_shouldShowOnKeyguard = 1;

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public Stub() {
            attachInterface(this, DESCRIPTOR);
        }

        public static INotificationInterface asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface(DESCRIPTOR);
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof INotificationInterface)) {
                return (INotificationInterface) iInterfaceQueryLocalInterface;
            }
            return new Proxy(iBinder);
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) throws RemoteException {
            if (i == 1) {
                parcel.enforceInterface(DESCRIPTOR);
                boolean zShouldShowOnKeyguard = shouldShowOnKeyguard(parcel.readString());
                parcel2.writeNoException();
                parcel2.writeInt(zShouldShowOnKeyguard ? 1 : 0);
                return true;
            }
            if (i == 2) {
                parcel.enforceInterface(DESCRIPTOR);
                boolean zShouldShowHeadsup = shouldShowHeadsup(parcel.readString(), parcel.readInt());
                parcel2.writeNoException();
                parcel2.writeInt(zShouldShowHeadsup ? 1 : 0);
                return true;
            }
            if (i != 3) {
                if (i == 1598968902) {
                    parcel2.writeString(DESCRIPTOR);
                    return true;
                }
                return super.onTransact(i, parcel, parcel2, i2);
            }
            parcel.enforceInterface(DESCRIPTOR);
            boolean zSbnIsFold = sbnIsFold(parcel.readInt() != 0 ? (StatusBarNotification) StatusBarNotification.CREATOR.createFromParcel(parcel) : null);
            parcel2.writeNoException();
            parcel2.writeInt(zSbnIsFold ? 1 : 0);
            return true;
        }

        private static class Proxy implements INotificationInterface {
            public static INotificationInterface sDefaultImpl;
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

            @Override // com.coloros.notification.INotificationInterface
            public boolean shouldShowOnKeyguard(String str) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeString(str);
                    if (!this.mRemote.transact(1, parcelObtain, parcelObtain2, 0) && Stub.getDefaultImpl() != null) {
                        return Stub.getDefaultImpl().shouldShowOnKeyguard(str);
                    }
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.coloros.notification.INotificationInterface
            public boolean shouldShowHeadsup(String str, int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeString(str);
                    parcelObtain.writeInt(i);
                    if (!this.mRemote.transact(2, parcelObtain, parcelObtain2, 0) && Stub.getDefaultImpl() != null) {
                        return Stub.getDefaultImpl().shouldShowHeadsup(str, i);
                    }
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.coloros.notification.INotificationInterface
            public boolean sbnIsFold(StatusBarNotification statusBarNotification) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (statusBarNotification != null) {
                        parcelObtain.writeInt(1);
                        statusBarNotification.writeToParcel(parcelObtain, 0);
                    } else {
                        parcelObtain.writeInt(0);
                    }
                    if (!this.mRemote.transact(3, parcelObtain, parcelObtain2, 0) && Stub.getDefaultImpl() != null) {
                        return Stub.getDefaultImpl().sbnIsFold(statusBarNotification);
                    }
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }
        }

        public static boolean setDefaultImpl(INotificationInterface iNotificationInterface) {
            if (Proxy.sDefaultImpl != null || iNotificationInterface == null) {
                return false;
            }
            Proxy.sDefaultImpl = iNotificationInterface;
            return true;
        }

        public static INotificationInterface getDefaultImpl() {
            return Proxy.sDefaultImpl;
        }
    }
}
