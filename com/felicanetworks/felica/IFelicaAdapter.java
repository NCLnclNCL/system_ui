package com.felicanetworks.felica;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* JADX INFO: loaded from: classes2.dex */
public interface IFelicaAdapter extends IInterface {
    IFelicaAdapterExtra getFelicaAdapterExtraInterface(String str) throws RemoteException;

    IFelicaRf getFelicaRfInterface(String str) throws RemoteException;

    IFelicaSe getFelicaSeInterface(String str) throws RemoteException;

    public static abstract class Stub extends Binder implements IFelicaAdapter {
        private static final String DESCRIPTOR = "com.felicanetworks.felica.IFelicaAdapter";
        static final int TRANSACTION_getFelicaAdapterExtraInterface = 3;
        static final int TRANSACTION_getFelicaRfInterface = 2;
        static final int TRANSACTION_getFelicaSeInterface = 1;

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public Stub() {
            attachInterface(this, DESCRIPTOR);
        }

        public static IFelicaAdapter asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface(DESCRIPTOR);
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof IFelicaAdapter)) {
                return (IFelicaAdapter) iInterfaceQueryLocalInterface;
            }
            return new Proxy(iBinder);
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) throws RemoteException {
            if (i == 1) {
                parcel.enforceInterface(DESCRIPTOR);
                IFelicaSe felicaSeInterface = getFelicaSeInterface(parcel.readString());
                parcel2.writeNoException();
                parcel2.writeStrongBinder(felicaSeInterface != null ? felicaSeInterface.asBinder() : null);
                return true;
            }
            if (i == 2) {
                parcel.enforceInterface(DESCRIPTOR);
                IFelicaRf felicaRfInterface = getFelicaRfInterface(parcel.readString());
                parcel2.writeNoException();
                parcel2.writeStrongBinder(felicaRfInterface != null ? felicaRfInterface.asBinder() : null);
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
            IFelicaAdapterExtra felicaAdapterExtraInterface = getFelicaAdapterExtraInterface(parcel.readString());
            parcel2.writeNoException();
            parcel2.writeStrongBinder(felicaAdapterExtraInterface != null ? felicaAdapterExtraInterface.asBinder() : null);
            return true;
        }

        private static class Proxy implements IFelicaAdapter {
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

            @Override // com.felicanetworks.felica.IFelicaAdapter
            public IFelicaSe getFelicaSeInterface(String str) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeString(str);
                    this.mRemote.transact(1, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return IFelicaSe.Stub.asInterface(parcelObtain2.readStrongBinder());
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.felicanetworks.felica.IFelicaAdapter
            public IFelicaRf getFelicaRfInterface(String str) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeString(str);
                    this.mRemote.transact(2, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return IFelicaRf.Stub.asInterface(parcelObtain2.readStrongBinder());
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.felicanetworks.felica.IFelicaAdapter
            public IFelicaAdapterExtra getFelicaAdapterExtraInterface(String str) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeString(str);
                    this.mRemote.transact(3, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return IFelicaAdapterExtra.Stub.asInterface(parcelObtain2.readStrongBinder());
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }
        }
    }
}
