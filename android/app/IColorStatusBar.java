package android.app;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* JADX INFO: loaded from: classes.dex */
public interface IColorStatusBar extends IInterface {

    public static class Default implements IColorStatusBar {
        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }

        @Override // android.app.IColorStatusBar
        public void notifyMultiWindowFocusChanged(int i) throws RemoteException {
        }

        @Override // android.app.IColorStatusBar
        public void setStatusBarFunction(int i, String str) throws RemoteException {
        }

        @Override // android.app.IColorStatusBar
        public void toggleSplitScreen(int i) throws RemoteException {
        }

        @Override // android.app.IColorStatusBar
        public void topIsFullscreen(boolean z) throws RemoteException {
        }

        @Override // android.app.IColorStatusBar
        public void updateNavBarVisibility(int i) throws RemoteException {
        }

        @Override // android.app.IColorStatusBar
        public void updateNavBarVisibilityWithPkg(int i, String str) throws RemoteException {
        }
    }

    void notifyMultiWindowFocusChanged(int i) throws RemoteException;

    void setStatusBarFunction(int i, String str) throws RemoteException;

    void toggleSplitScreen(int i) throws RemoteException;

    void topIsFullscreen(boolean z) throws RemoteException;

    void updateNavBarVisibility(int i) throws RemoteException;

    void updateNavBarVisibilityWithPkg(int i, String str) throws RemoteException;

    public static abstract class Stub extends Binder implements IColorStatusBar {
        private static final String DESCRIPTOR = "android.app.IColorStatusBar";
        static final int TRANSACTION_notifyMultiWindowFocusChanged = 2;
        static final int TRANSACTION_setStatusBarFunction = 4;
        static final int TRANSACTION_toggleSplitScreen = 3;
        static final int TRANSACTION_topIsFullscreen = 1;
        static final int TRANSACTION_updateNavBarVisibility = 5;
        static final int TRANSACTION_updateNavBarVisibilityWithPkg = 6;

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public Stub() {
            attachInterface(this, DESCRIPTOR);
        }

        public static IColorStatusBar asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface(DESCRIPTOR);
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof IColorStatusBar)) {
                return (IColorStatusBar) iInterfaceQueryLocalInterface;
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
                    topIsFullscreen(parcel.readInt() != 0);
                    return true;
                case 2:
                    parcel.enforceInterface(DESCRIPTOR);
                    notifyMultiWindowFocusChanged(parcel.readInt());
                    return true;
                case 3:
                    parcel.enforceInterface(DESCRIPTOR);
                    toggleSplitScreen(parcel.readInt());
                    return true;
                case 4:
                    parcel.enforceInterface(DESCRIPTOR);
                    setStatusBarFunction(parcel.readInt(), parcel.readString());
                    return true;
                case 5:
                    parcel.enforceInterface(DESCRIPTOR);
                    updateNavBarVisibility(parcel.readInt());
                    return true;
                case 6:
                    parcel.enforceInterface(DESCRIPTOR);
                    updateNavBarVisibilityWithPkg(parcel.readInt(), parcel.readString());
                    return true;
                default:
                    return super.onTransact(i, parcel, parcel2, i2);
            }
        }

        private static class Proxy implements IColorStatusBar {
            public static IColorStatusBar sDefaultImpl;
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

            @Override // android.app.IColorStatusBar
            public void topIsFullscreen(boolean z) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(z ? 1 : 0);
                    if (this.mRemote.transact(1, parcelObtain, null, 1) || Stub.getDefaultImpl() == null) {
                        return;
                    }
                    Stub.getDefaultImpl().topIsFullscreen(z);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.app.IColorStatusBar
            public void notifyMultiWindowFocusChanged(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    if (this.mRemote.transact(2, parcelObtain, null, 1) || Stub.getDefaultImpl() == null) {
                        return;
                    }
                    Stub.getDefaultImpl().notifyMultiWindowFocusChanged(i);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.app.IColorStatusBar
            public void toggleSplitScreen(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    if (this.mRemote.transact(3, parcelObtain, null, 1) || Stub.getDefaultImpl() == null) {
                        return;
                    }
                    Stub.getDefaultImpl().toggleSplitScreen(i);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.app.IColorStatusBar
            public void setStatusBarFunction(int i, String str) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    parcelObtain.writeString(str);
                    if (this.mRemote.transact(4, parcelObtain, null, 1) || Stub.getDefaultImpl() == null) {
                        return;
                    }
                    Stub.getDefaultImpl().setStatusBarFunction(i, str);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.app.IColorStatusBar
            public void updateNavBarVisibility(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    if (this.mRemote.transact(5, parcelObtain, null, 1) || Stub.getDefaultImpl() == null) {
                        return;
                    }
                    Stub.getDefaultImpl().updateNavBarVisibility(i);
                } finally {
                    parcelObtain.recycle();
                }
            }

            @Override // android.app.IColorStatusBar
            public void updateNavBarVisibilityWithPkg(int i, String str) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    parcelObtain.writeString(str);
                    if (this.mRemote.transact(6, parcelObtain, null, 1) || Stub.getDefaultImpl() == null) {
                        return;
                    }
                    Stub.getDefaultImpl().updateNavBarVisibilityWithPkg(i, str);
                } finally {
                    parcelObtain.recycle();
                }
            }
        }

        public static boolean setDefaultImpl(IColorStatusBar iColorStatusBar) {
            if (Proxy.sDefaultImpl != null || iColorStatusBar == null) {
                return false;
            }
            Proxy.sDefaultImpl = iColorStatusBar;
            return true;
        }

        public static IColorStatusBar getDefaultImpl() {
            return Proxy.sDefaultImpl;
        }
    }
}
