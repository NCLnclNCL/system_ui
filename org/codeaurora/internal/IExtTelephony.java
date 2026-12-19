package org.codeaurora.internal;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* JADX INFO: loaded from: classes3.dex */
public interface IExtTelephony extends IInterface {
    int activateUiccCard(int i) throws RemoteException;

    int deactivateUiccCard(int i) throws RemoteException;

    Token disable5g(int i, Client client) throws RemoteException;

    Token enable5g(int i, Client client) throws RemoteException;

    Token enable5gOnly(int i, Client client) throws RemoteException;

    int getActiveSubscription() throws RemoteException;

    int getCurrentPrimaryCardSlotId() throws RemoteException;

    int getCurrentUiccCardProvisioningStatus(int i) throws RemoteException;

    int getPhoneIdForECall() throws RemoteException;

    int getPrimaryCarrierSlotId() throws RemoteException;

    int getPrimaryStackPhoneId() throws RemoteException;

    String getSmscAddress(int i) throws RemoteException;

    int getUiccCardProvisioningUserPreference(int i) throws RemoteException;

    boolean isDeviceInSingleStandby() throws RemoteException;

    boolean isDsdaEnabled() throws RemoteException;

    boolean isEmergencyNumber(String str) throws RemoteException;

    boolean isFdnEnabled() throws RemoteException;

    boolean isLocalEmergencyNumber(String str) throws RemoteException;

    boolean isPotentialEmergencyNumber(String str) throws RemoteException;

    boolean isPotentialLocalEmergencyNumber(String str) throws RemoteException;

    boolean isPrimaryCarrierSlotId(int i) throws RemoteException;

    boolean isSMSPromptEnabled() throws RemoteException;

    boolean isVendorApkAvailable(String str) throws RemoteException;

    Token query5gConfigInfo(int i, Client client) throws RemoteException;

    Token query5gStatus(int i, Client client) throws RemoteException;

    Token queryNrBearerAllocation(int i, Client client) throws RemoteException;

    Token queryNrDcParam(int i, Client client) throws RemoteException;

    Token queryNrIconType(int i, Client client) throws RemoteException;

    Token queryNrSignalStrength(int i, Client client) throws RemoteException;

    Token queryUpperLayerIndInfo(int i, Client client) throws RemoteException;

    Client registerCallback(String str, INetworkCallback iNetworkCallback) throws RemoteException;

    void setDsdaAdapter(IDsda iDsda) throws RemoteException;

    boolean setLocalCallHold(int i, boolean z) throws RemoteException;

    void setPrimaryCardOnSlot(int i) throws RemoteException;

    void setSMSPromptEnabled(boolean z) throws RemoteException;

    boolean setSmscAddress(int i, String str) throws RemoteException;

    void supplyIccDepersonalization(String str, String str2, IDepersoResCallback iDepersoResCallback, int i) throws RemoteException;

    void switchToActiveSub(int i) throws RemoteException;

    void unRegisterCallback(INetworkCallback iNetworkCallback) throws RemoteException;

    public static abstract class Stub extends Binder implements IExtTelephony {
        private static final String DESCRIPTOR = "org.codeaurora.internal.IExtTelephony";
        static final int TRANSACTION_activateUiccCard = 3;
        static final int TRANSACTION_deactivateUiccCard = 4;
        static final int TRANSACTION_disable5g = 29;
        static final int TRANSACTION_enable5g = 28;
        static final int TRANSACTION_enable5gOnly = 30;
        static final int TRANSACTION_getActiveSubscription = 19;
        static final int TRANSACTION_getCurrentPrimaryCardSlotId = 27;
        static final int TRANSACTION_getCurrentUiccCardProvisioningStatus = 1;
        static final int TRANSACTION_getPhoneIdForECall = 7;
        static final int TRANSACTION_getPrimaryCarrierSlotId = 22;
        static final int TRANSACTION_getPrimaryStackPhoneId = 10;
        static final int TRANSACTION_getSmscAddress = 25;
        static final int TRANSACTION_getUiccCardProvisioningUserPreference = 2;
        static final int TRANSACTION_isDeviceInSingleStandby = 15;
        static final int TRANSACTION_isDsdaEnabled = 20;
        static final int TRANSACTION_isEmergencyNumber = 11;
        static final int TRANSACTION_isFdnEnabled = 9;
        static final int TRANSACTION_isLocalEmergencyNumber = 12;
        static final int TRANSACTION_isPotentialEmergencyNumber = 13;
        static final int TRANSACTION_isPotentialLocalEmergencyNumber = 14;
        static final int TRANSACTION_isPrimaryCarrierSlotId = 23;
        static final int TRANSACTION_isSMSPromptEnabled = 5;
        static final int TRANSACTION_isVendorApkAvailable = 26;
        static final int TRANSACTION_query5gConfigInfo = 36;
        static final int TRANSACTION_query5gStatus = 31;
        static final int TRANSACTION_queryNrBearerAllocation = 33;
        static final int TRANSACTION_queryNrDcParam = 32;
        static final int TRANSACTION_queryNrIconType = 37;
        static final int TRANSACTION_queryNrSignalStrength = 34;
        static final int TRANSACTION_queryUpperLayerIndInfo = 35;
        static final int TRANSACTION_registerCallback = 38;
        static final int TRANSACTION_setDsdaAdapter = 18;
        static final int TRANSACTION_setLocalCallHold = 16;
        static final int TRANSACTION_setPrimaryCardOnSlot = 8;
        static final int TRANSACTION_setSMSPromptEnabled = 6;
        static final int TRANSACTION_setSmscAddress = 24;
        static final int TRANSACTION_supplyIccDepersonalization = 21;
        static final int TRANSACTION_switchToActiveSub = 17;
        static final int TRANSACTION_unRegisterCallback = 39;

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public Stub() {
            attachInterface(this, DESCRIPTOR);
        }

        public static IExtTelephony asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface(DESCRIPTOR);
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof IExtTelephony)) {
                return (IExtTelephony) iInterfaceQueryLocalInterface;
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
                    int currentUiccCardProvisioningStatus = getCurrentUiccCardProvisioningStatus(parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(currentUiccCardProvisioningStatus);
                    return true;
                case 2:
                    parcel.enforceInterface(DESCRIPTOR);
                    int uiccCardProvisioningUserPreference = getUiccCardProvisioningUserPreference(parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(uiccCardProvisioningUserPreference);
                    return true;
                case 3:
                    parcel.enforceInterface(DESCRIPTOR);
                    int iActivateUiccCard = activateUiccCard(parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(iActivateUiccCard);
                    return true;
                case 4:
                    parcel.enforceInterface(DESCRIPTOR);
                    int iDeactivateUiccCard = deactivateUiccCard(parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(iDeactivateUiccCard);
                    return true;
                case 5:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean zIsSMSPromptEnabled = isSMSPromptEnabled();
                    parcel2.writeNoException();
                    parcel2.writeInt(zIsSMSPromptEnabled ? 1 : 0);
                    return true;
                case 6:
                    parcel.enforceInterface(DESCRIPTOR);
                    setSMSPromptEnabled(parcel.readInt() != 0);
                    parcel2.writeNoException();
                    return true;
                case 7:
                    parcel.enforceInterface(DESCRIPTOR);
                    int phoneIdForECall = getPhoneIdForECall();
                    parcel2.writeNoException();
                    parcel2.writeInt(phoneIdForECall);
                    return true;
                case 8:
                    parcel.enforceInterface(DESCRIPTOR);
                    setPrimaryCardOnSlot(parcel.readInt());
                    parcel2.writeNoException();
                    return true;
                case 9:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean zIsFdnEnabled = isFdnEnabled();
                    parcel2.writeNoException();
                    parcel2.writeInt(zIsFdnEnabled ? 1 : 0);
                    return true;
                case 10:
                    parcel.enforceInterface(DESCRIPTOR);
                    int primaryStackPhoneId = getPrimaryStackPhoneId();
                    parcel2.writeNoException();
                    parcel2.writeInt(primaryStackPhoneId);
                    return true;
                case 11:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean zIsEmergencyNumber = isEmergencyNumber(parcel.readString());
                    parcel2.writeNoException();
                    parcel2.writeInt(zIsEmergencyNumber ? 1 : 0);
                    return true;
                case 12:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean zIsLocalEmergencyNumber = isLocalEmergencyNumber(parcel.readString());
                    parcel2.writeNoException();
                    parcel2.writeInt(zIsLocalEmergencyNumber ? 1 : 0);
                    return true;
                case 13:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean zIsPotentialEmergencyNumber = isPotentialEmergencyNumber(parcel.readString());
                    parcel2.writeNoException();
                    parcel2.writeInt(zIsPotentialEmergencyNumber ? 1 : 0);
                    return true;
                case 14:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean zIsPotentialLocalEmergencyNumber = isPotentialLocalEmergencyNumber(parcel.readString());
                    parcel2.writeNoException();
                    parcel2.writeInt(zIsPotentialLocalEmergencyNumber ? 1 : 0);
                    return true;
                case 15:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean zIsDeviceInSingleStandby = isDeviceInSingleStandby();
                    parcel2.writeNoException();
                    parcel2.writeInt(zIsDeviceInSingleStandby ? 1 : 0);
                    return true;
                case 16:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean localCallHold = setLocalCallHold(parcel.readInt(), parcel.readInt() != 0);
                    parcel2.writeNoException();
                    parcel2.writeInt(localCallHold ? 1 : 0);
                    return true;
                case 17:
                    parcel.enforceInterface(DESCRIPTOR);
                    switchToActiveSub(parcel.readInt());
                    parcel2.writeNoException();
                    return true;
                case 18:
                    parcel.enforceInterface(DESCRIPTOR);
                    setDsdaAdapter(IDsda.Stub.asInterface(parcel.readStrongBinder()));
                    parcel2.writeNoException();
                    return true;
                case 19:
                    parcel.enforceInterface(DESCRIPTOR);
                    int activeSubscription = getActiveSubscription();
                    parcel2.writeNoException();
                    parcel2.writeInt(activeSubscription);
                    return true;
                case 20:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean zIsDsdaEnabled = isDsdaEnabled();
                    parcel2.writeNoException();
                    parcel2.writeInt(zIsDsdaEnabled ? 1 : 0);
                    return true;
                case 21:
                    parcel.enforceInterface(DESCRIPTOR);
                    supplyIccDepersonalization(parcel.readString(), parcel.readString(), IDepersoResCallback.Stub.asInterface(parcel.readStrongBinder()), parcel.readInt());
                    parcel2.writeNoException();
                    return true;
                case 22:
                    parcel.enforceInterface(DESCRIPTOR);
                    int primaryCarrierSlotId = getPrimaryCarrierSlotId();
                    parcel2.writeNoException();
                    parcel2.writeInt(primaryCarrierSlotId);
                    return true;
                case 23:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean zIsPrimaryCarrierSlotId = isPrimaryCarrierSlotId(parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(zIsPrimaryCarrierSlotId ? 1 : 0);
                    return true;
                case 24:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean smscAddress = setSmscAddress(parcel.readInt(), parcel.readString());
                    parcel2.writeNoException();
                    parcel2.writeInt(smscAddress ? 1 : 0);
                    return true;
                case 25:
                    parcel.enforceInterface(DESCRIPTOR);
                    String smscAddress2 = getSmscAddress(parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeString(smscAddress2);
                    return true;
                case 26:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean zIsVendorApkAvailable = isVendorApkAvailable(parcel.readString());
                    parcel2.writeNoException();
                    parcel2.writeInt(zIsVendorApkAvailable ? 1 : 0);
                    return true;
                case 27:
                    parcel.enforceInterface(DESCRIPTOR);
                    int currentPrimaryCardSlotId = getCurrentPrimaryCardSlotId();
                    parcel2.writeNoException();
                    parcel2.writeInt(currentPrimaryCardSlotId);
                    return true;
                case 28:
                    parcel.enforceInterface(DESCRIPTOR);
                    Token tokenEnable5g = enable5g(parcel.readInt(), parcel.readInt() != 0 ? Client.CREATOR.createFromParcel(parcel) : null);
                    parcel2.writeNoException();
                    if (tokenEnable5g != null) {
                        parcel2.writeInt(1);
                        tokenEnable5g.writeToParcel(parcel2, 1);
                    } else {
                        parcel2.writeInt(0);
                    }
                    return true;
                case 29:
                    parcel.enforceInterface(DESCRIPTOR);
                    Token tokenDisable5g = disable5g(parcel.readInt(), parcel.readInt() != 0 ? Client.CREATOR.createFromParcel(parcel) : null);
                    parcel2.writeNoException();
                    if (tokenDisable5g != null) {
                        parcel2.writeInt(1);
                        tokenDisable5g.writeToParcel(parcel2, 1);
                    } else {
                        parcel2.writeInt(0);
                    }
                    return true;
                case 30:
                    parcel.enforceInterface(DESCRIPTOR);
                    Token tokenEnable5gOnly = enable5gOnly(parcel.readInt(), parcel.readInt() != 0 ? Client.CREATOR.createFromParcel(parcel) : null);
                    parcel2.writeNoException();
                    if (tokenEnable5gOnly != null) {
                        parcel2.writeInt(1);
                        tokenEnable5gOnly.writeToParcel(parcel2, 1);
                    } else {
                        parcel2.writeInt(0);
                    }
                    return true;
                case 31:
                    parcel.enforceInterface(DESCRIPTOR);
                    Token tokenQuery5gStatus = query5gStatus(parcel.readInt(), parcel.readInt() != 0 ? Client.CREATOR.createFromParcel(parcel) : null);
                    parcel2.writeNoException();
                    if (tokenQuery5gStatus != null) {
                        parcel2.writeInt(1);
                        tokenQuery5gStatus.writeToParcel(parcel2, 1);
                    } else {
                        parcel2.writeInt(0);
                    }
                    return true;
                case 32:
                    parcel.enforceInterface(DESCRIPTOR);
                    Token tokenQueryNrDcParam = queryNrDcParam(parcel.readInt(), parcel.readInt() != 0 ? Client.CREATOR.createFromParcel(parcel) : null);
                    parcel2.writeNoException();
                    if (tokenQueryNrDcParam != null) {
                        parcel2.writeInt(1);
                        tokenQueryNrDcParam.writeToParcel(parcel2, 1);
                    } else {
                        parcel2.writeInt(0);
                    }
                    return true;
                case 33:
                    parcel.enforceInterface(DESCRIPTOR);
                    Token tokenQueryNrBearerAllocation = queryNrBearerAllocation(parcel.readInt(), parcel.readInt() != 0 ? Client.CREATOR.createFromParcel(parcel) : null);
                    parcel2.writeNoException();
                    if (tokenQueryNrBearerAllocation != null) {
                        parcel2.writeInt(1);
                        tokenQueryNrBearerAllocation.writeToParcel(parcel2, 1);
                    } else {
                        parcel2.writeInt(0);
                    }
                    return true;
                case 34:
                    parcel.enforceInterface(DESCRIPTOR);
                    Token tokenQueryNrSignalStrength = queryNrSignalStrength(parcel.readInt(), parcel.readInt() != 0 ? Client.CREATOR.createFromParcel(parcel) : null);
                    parcel2.writeNoException();
                    if (tokenQueryNrSignalStrength != null) {
                        parcel2.writeInt(1);
                        tokenQueryNrSignalStrength.writeToParcel(parcel2, 1);
                    } else {
                        parcel2.writeInt(0);
                    }
                    return true;
                case 35:
                    parcel.enforceInterface(DESCRIPTOR);
                    Token tokenQueryUpperLayerIndInfo = queryUpperLayerIndInfo(parcel.readInt(), parcel.readInt() != 0 ? Client.CREATOR.createFromParcel(parcel) : null);
                    parcel2.writeNoException();
                    if (tokenQueryUpperLayerIndInfo != null) {
                        parcel2.writeInt(1);
                        tokenQueryUpperLayerIndInfo.writeToParcel(parcel2, 1);
                    } else {
                        parcel2.writeInt(0);
                    }
                    return true;
                case 36:
                    parcel.enforceInterface(DESCRIPTOR);
                    Token tokenQuery5gConfigInfo = query5gConfigInfo(parcel.readInt(), parcel.readInt() != 0 ? Client.CREATOR.createFromParcel(parcel) : null);
                    parcel2.writeNoException();
                    if (tokenQuery5gConfigInfo != null) {
                        parcel2.writeInt(1);
                        tokenQuery5gConfigInfo.writeToParcel(parcel2, 1);
                    } else {
                        parcel2.writeInt(0);
                    }
                    return true;
                case 37:
                    parcel.enforceInterface(DESCRIPTOR);
                    Token tokenQueryNrIconType = queryNrIconType(parcel.readInt(), parcel.readInt() != 0 ? Client.CREATOR.createFromParcel(parcel) : null);
                    parcel2.writeNoException();
                    if (tokenQueryNrIconType != null) {
                        parcel2.writeInt(1);
                        tokenQueryNrIconType.writeToParcel(parcel2, 1);
                    } else {
                        parcel2.writeInt(0);
                    }
                    return true;
                case 38:
                    parcel.enforceInterface(DESCRIPTOR);
                    Client clientRegisterCallback = registerCallback(parcel.readString(), INetworkCallback.Stub.asInterface(parcel.readStrongBinder()));
                    parcel2.writeNoException();
                    if (clientRegisterCallback != null) {
                        parcel2.writeInt(1);
                        clientRegisterCallback.writeToParcel(parcel2, 1);
                    } else {
                        parcel2.writeInt(0);
                    }
                    return true;
                case 39:
                    parcel.enforceInterface(DESCRIPTOR);
                    unRegisterCallback(INetworkCallback.Stub.asInterface(parcel.readStrongBinder()));
                    parcel2.writeNoException();
                    return true;
                default:
                    return super.onTransact(i, parcel, parcel2, i2);
            }
        }

        private static class Proxy implements IExtTelephony {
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

            @Override // org.codeaurora.internal.IExtTelephony
            public int getCurrentUiccCardProvisioningStatus(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(1, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public int getUiccCardProvisioningUserPreference(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(2, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public int activateUiccCard(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(3, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public int deactivateUiccCard(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(4, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public boolean isSMSPromptEnabled() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(5, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public void setSMSPromptEnabled(boolean z) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(z ? 1 : 0);
                    this.mRemote.transact(6, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public int getPhoneIdForECall() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(7, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public void setPrimaryCardOnSlot(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(8, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public boolean isFdnEnabled() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(9, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public int getPrimaryStackPhoneId() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(10, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public boolean isEmergencyNumber(String str) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeString(str);
                    this.mRemote.transact(11, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public boolean isLocalEmergencyNumber(String str) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeString(str);
                    this.mRemote.transact(12, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public boolean isPotentialEmergencyNumber(String str) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeString(str);
                    this.mRemote.transact(13, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public boolean isPotentialLocalEmergencyNumber(String str) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeString(str);
                    this.mRemote.transact(14, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public boolean isDeviceInSingleStandby() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(15, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public boolean setLocalCallHold(int i, boolean z) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    parcelObtain.writeInt(z ? 1 : 0);
                    this.mRemote.transact(16, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public void switchToActiveSub(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(17, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public void setDsdaAdapter(IDsda iDsda) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeStrongBinder(iDsda != null ? iDsda.asBinder() : null);
                    this.mRemote.transact(18, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public int getActiveSubscription() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(19, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public boolean isDsdaEnabled() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(20, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public void supplyIccDepersonalization(String str, String str2, IDepersoResCallback iDepersoResCallback, int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeString(str);
                    parcelObtain.writeString(str2);
                    parcelObtain.writeStrongBinder(iDepersoResCallback != null ? iDepersoResCallback.asBinder() : null);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(21, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public int getPrimaryCarrierSlotId() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(22, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public boolean isPrimaryCarrierSlotId(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(23, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public boolean setSmscAddress(int i, String str) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    parcelObtain.writeString(str);
                    this.mRemote.transact(24, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public String getSmscAddress(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(25, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readString();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public boolean isVendorApkAvailable(String str) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeString(str);
                    this.mRemote.transact(26, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public int getCurrentPrimaryCardSlotId() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(27, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public Token enable5g(int i, Client client) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    if (client != null) {
                        parcelObtain.writeInt(1);
                        client.writeToParcel(parcelObtain, 0);
                    } else {
                        parcelObtain.writeInt(0);
                    }
                    this.mRemote.transact(28, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0 ? Token.CREATOR.createFromParcel(parcelObtain2) : null;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public Token disable5g(int i, Client client) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    if (client != null) {
                        parcelObtain.writeInt(1);
                        client.writeToParcel(parcelObtain, 0);
                    } else {
                        parcelObtain.writeInt(0);
                    }
                    this.mRemote.transact(29, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0 ? Token.CREATOR.createFromParcel(parcelObtain2) : null;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public Token enable5gOnly(int i, Client client) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    if (client != null) {
                        parcelObtain.writeInt(1);
                        client.writeToParcel(parcelObtain, 0);
                    } else {
                        parcelObtain.writeInt(0);
                    }
                    this.mRemote.transact(30, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0 ? Token.CREATOR.createFromParcel(parcelObtain2) : null;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public Token query5gStatus(int i, Client client) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    if (client != null) {
                        parcelObtain.writeInt(1);
                        client.writeToParcel(parcelObtain, 0);
                    } else {
                        parcelObtain.writeInt(0);
                    }
                    this.mRemote.transact(31, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0 ? Token.CREATOR.createFromParcel(parcelObtain2) : null;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public Token queryNrDcParam(int i, Client client) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    if (client != null) {
                        parcelObtain.writeInt(1);
                        client.writeToParcel(parcelObtain, 0);
                    } else {
                        parcelObtain.writeInt(0);
                    }
                    this.mRemote.transact(32, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0 ? Token.CREATOR.createFromParcel(parcelObtain2) : null;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public Token queryNrBearerAllocation(int i, Client client) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    if (client != null) {
                        parcelObtain.writeInt(1);
                        client.writeToParcel(parcelObtain, 0);
                    } else {
                        parcelObtain.writeInt(0);
                    }
                    this.mRemote.transact(33, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0 ? Token.CREATOR.createFromParcel(parcelObtain2) : null;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public Token queryNrSignalStrength(int i, Client client) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    if (client != null) {
                        parcelObtain.writeInt(1);
                        client.writeToParcel(parcelObtain, 0);
                    } else {
                        parcelObtain.writeInt(0);
                    }
                    this.mRemote.transact(34, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0 ? Token.CREATOR.createFromParcel(parcelObtain2) : null;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public Token queryUpperLayerIndInfo(int i, Client client) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    if (client != null) {
                        parcelObtain.writeInt(1);
                        client.writeToParcel(parcelObtain, 0);
                    } else {
                        parcelObtain.writeInt(0);
                    }
                    this.mRemote.transact(35, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0 ? Token.CREATOR.createFromParcel(parcelObtain2) : null;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public Token query5gConfigInfo(int i, Client client) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    if (client != null) {
                        parcelObtain.writeInt(1);
                        client.writeToParcel(parcelObtain, 0);
                    } else {
                        parcelObtain.writeInt(0);
                    }
                    this.mRemote.transact(36, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0 ? Token.CREATOR.createFromParcel(parcelObtain2) : null;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public Token queryNrIconType(int i, Client client) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    if (client != null) {
                        parcelObtain.writeInt(1);
                        client.writeToParcel(parcelObtain, 0);
                    } else {
                        parcelObtain.writeInt(0);
                    }
                    this.mRemote.transact(37, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0 ? Token.CREATOR.createFromParcel(parcelObtain2) : null;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public Client registerCallback(String str, INetworkCallback iNetworkCallback) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeString(str);
                    parcelObtain.writeStrongBinder(iNetworkCallback != null ? iNetworkCallback.asBinder() : null);
                    this.mRemote.transact(38, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0 ? Client.CREATOR.createFromParcel(parcelObtain2) : null;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // org.codeaurora.internal.IExtTelephony
            public void unRegisterCallback(INetworkCallback iNetworkCallback) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeStrongBinder(iNetworkCallback != null ? iNetworkCallback.asBinder() : null);
                    this.mRemote.transact(39, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }
        }
    }
}
