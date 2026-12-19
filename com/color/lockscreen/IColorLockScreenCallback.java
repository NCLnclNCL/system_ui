package com.color.lockscreen;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* JADX INFO: loaded from: classes2.dex */
public interface IColorLockScreenCallback extends IInterface {

    public static class Default implements IColorLockScreenCallback {
        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }

        @Override // com.color.lockscreen.IColorLockScreenCallback
        public void showDialogForIntercpet(String str) throws RemoteException {
        }
    }

    void showDialogForIntercpet(String str) throws RemoteException;

    public static abstract class Stub extends Binder implements IColorLockScreenCallback {
        private static final String DESCRIPTOR = "com.color.compat.app.lockscreen.IColorLockScreenCallbackNative";
        static final int TRANSACTION_showDialogForIntercpet = 1;

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public Stub() {
            attachInterface(this, DESCRIPTOR);
        }

        public static IColorLockScreenCallback asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface(DESCRIPTOR);
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof IColorLockScreenCallback)) {
                return (IColorLockScreenCallback) iInterfaceQueryLocalInterface;
            }
            return new Proxy(iBinder);
        }

        public static boolean setDefaultImpl(IColorLockScreenCallback iColorLockScreenCallback) {
            if (Proxy.sDefaultImpl != null || iColorLockScreenCallback == null) {
                return false;
            }
            Proxy.sDefaultImpl = iColorLockScreenCallback;
            return true;
        }

        public static IColorLockScreenCallback getDefaultImpl() {
            return Proxy.sDefaultImpl;
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) throws RemoteException {
            if (i == 1) {
                parcel.enforceInterface(DESCRIPTOR);
                showDialogForIntercpet(parcel.readString());
                return true;
            }
            if (i == 1598968902) {
                parcel2.writeString(DESCRIPTOR);
                return true;
            }
            return super.onTransact(i, parcel, parcel2, i2);
        }

        private static class Proxy implements IColorLockScreenCallback {
            public static IColorLockScreenCallback sDefaultImpl;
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

            @Override // com.color.lockscreen.IColorLockScreenCallback
            public void showDialogForIntercpet(String str) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeString(str);
                    if (this.mRemote.transact(1, parcelObtain, null, 1) || Stub.getDefaultImpl() == null) {
                        return;
                    }
                    Stub.getDefaultImpl().showDialogForIntercpet(str);
                } finally {
                    parcelObtain.recycle();
                }
            }
        }
    }
}
