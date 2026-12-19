package com.coloros.deepthinker.sdk.aidl.proton.nextapp;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import androidx.annotation.RequiresApi;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
@RequiresApi(api = 29)
public interface INextApp extends IInterface {
    long getNextAppPredictTime() throws RemoteException;

    List<String> getNextAppResult(int i) throws RemoteException;

    List<String> getNextAppResultWithInput(List<String> list, int i) throws RemoteException;

    public static abstract class Stub extends Binder implements INextApp {
        private static final String DESCRIPTOR = "com.coloros.deepthinker.sdk.aidl.proton.nextapp.INextApp";
        static final int TRANSACTION_getNextAppPredictTime = 2;
        static final int TRANSACTION_getNextAppResult = 1;
        static final int TRANSACTION_getNextAppResultWithInput = 3;

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public Stub() {
            attachInterface(this, DESCRIPTOR);
        }

        public static INextApp asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface(DESCRIPTOR);
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof INextApp)) {
                return (INextApp) iInterfaceQueryLocalInterface;
            }
            return new Proxy(iBinder);
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) throws RemoteException {
            if (i == 1) {
                parcel.enforceInterface(DESCRIPTOR);
                List<String> nextAppResult = getNextAppResult(parcel.readInt());
                parcel2.writeNoException();
                parcel2.writeStringList(nextAppResult);
                return true;
            }
            if (i == 2) {
                parcel.enforceInterface(DESCRIPTOR);
                long nextAppPredictTime = getNextAppPredictTime();
                parcel2.writeNoException();
                parcel2.writeLong(nextAppPredictTime);
                return true;
            }
            if (i == 3) {
                parcel.enforceInterface(DESCRIPTOR);
                List<String> nextAppResultWithInput = getNextAppResultWithInput(parcel.createStringArrayList(), parcel.readInt());
                parcel2.writeNoException();
                parcel2.writeStringList(nextAppResultWithInput);
                return true;
            }
            return super.onTransact(i, parcel, parcel2, i2);
        }

        private static class Proxy implements INextApp {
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

            @Override // com.coloros.deepthinker.sdk.aidl.proton.nextapp.INextApp
            public List<String> getNextAppResult(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(1, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.createStringArrayList();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.coloros.deepthinker.sdk.aidl.proton.nextapp.INextApp
            public long getNextAppPredictTime() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(2, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readLong();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.coloros.deepthinker.sdk.aidl.proton.nextapp.INextApp
            public List<String> getNextAppResultWithInput(List<String> list, int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeStringList(list);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(3, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.createStringArrayList();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }
        }
    }
}
