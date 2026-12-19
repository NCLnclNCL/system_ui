package com.coloros.systemui.keyguard.security.verify;

import android.os.HwBinder;
import android.os.HwBlob;
import android.os.HwParcel;
import android.os.IHwBinder;
import android.os.IHwInterface;
import android.os.RemoteException;
import android.os.SystemProperties;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;

/* JADX INFO: loaded from: classes2.dex */
public interface ICryptoeng extends IBase {
    public static final String kInterfaceName = "vendor.oppo.hardware.cryptoeng@1.0::ICryptoeng";

    @Override // com.coloros.systemui.keyguard.security.verify.IBase
    IHwBinder asBinder();

    ArrayList<Byte> cryptoeng_invoke_command(ArrayList<Byte> arrayList) throws RemoteException;

    @Override // com.coloros.systemui.keyguard.security.verify.IBase
    DebugInfo getDebugInfo() throws RemoteException;

    @Override // com.coloros.systemui.keyguard.security.verify.IBase
    ArrayList<byte[]> getHashChain() throws RemoteException;

    @Override // com.coloros.systemui.keyguard.security.verify.IBase
    ArrayList<String> interfaceChain() throws RemoteException;

    @Override // com.coloros.systemui.keyguard.security.verify.IBase
    String interfaceDescriptor() throws RemoteException;

    @Override // com.coloros.systemui.keyguard.security.verify.IBase
    boolean linkToDeath(IHwBinder.DeathRecipient deathRecipient, long j) throws RemoteException;

    @Override // com.coloros.systemui.keyguard.security.verify.IBase
    void notifySyspropsChanged() throws RemoteException;

    @Override // com.coloros.systemui.keyguard.security.verify.IBase
    void ping() throws RemoteException;

    @Override // com.coloros.systemui.keyguard.security.verify.IBase
    void setHALInstrumentation() throws RemoteException;

    @Override // com.coloros.systemui.keyguard.security.verify.IBase
    boolean unlinkToDeath(IHwBinder.DeathRecipient deathRecipient) throws RemoteException;

    public static abstract class Stub extends HwBinder implements ICryptoeng {
        @Override // com.coloros.systemui.keyguard.security.verify.ICryptoeng, com.coloros.systemui.keyguard.security.verify.IBase
        public IHwBinder asBinder() {
            return this;
        }

        @Override // com.coloros.systemui.keyguard.security.verify.ICryptoeng, com.coloros.systemui.keyguard.security.verify.IBase
        public final String interfaceDescriptor() {
            return ICryptoeng.kInterfaceName;
        }

        @Override // com.coloros.systemui.keyguard.security.verify.ICryptoeng, com.coloros.systemui.keyguard.security.verify.IBase
        public final boolean linkToDeath(IHwBinder.DeathRecipient deathRecipient, long j) {
            return true;
        }

        @Override // com.coloros.systemui.keyguard.security.verify.ICryptoeng, com.coloros.systemui.keyguard.security.verify.IBase
        public final void ping() {
        }

        @Override // com.coloros.systemui.keyguard.security.verify.ICryptoeng, com.coloros.systemui.keyguard.security.verify.IBase
        public final void setHALInstrumentation() {
        }

        @Override // com.coloros.systemui.keyguard.security.verify.ICryptoeng, com.coloros.systemui.keyguard.security.verify.IBase
        public final boolean unlinkToDeath(IHwBinder.DeathRecipient deathRecipient) {
            return true;
        }

        @Override // com.coloros.systemui.keyguard.security.verify.ICryptoeng, com.coloros.systemui.keyguard.security.verify.IBase
        public final ArrayList<String> interfaceChain() {
            return new ArrayList<>(Arrays.asList(ICryptoeng.kInterfaceName, IBase.kInterfaceName));
        }

        @Override // com.coloros.systemui.keyguard.security.verify.ICryptoeng, com.coloros.systemui.keyguard.security.verify.IBase
        public final ArrayList<byte[]> getHashChain() {
            return new ArrayList<>(Arrays.asList(new byte[]{97, -48, -20, 63, 14, 14, -88, -62, 60, 20, -3, 90, -65, 62, -57, 94, -76, -32, 122, 2, -50, -2, 107, 42, -85, -113, 35, 108, 76, 97, 43, -52}, new byte[]{-67, -38, -74, 24, 77, 122, 52, 109, -90, -96, 125, -64, -126, -116, -15, -102, 105, 111, 76, -86, 54, 17, -59, 31, 46, 20, 86, 90, 20, -76, 15, -39}));
        }

        @Override // com.coloros.systemui.keyguard.security.verify.ICryptoeng, com.coloros.systemui.keyguard.security.verify.IBase
        public final DebugInfo getDebugInfo() {
            DebugInfo debugInfo = new DebugInfo();
            debugInfo.pid = -1;
            debugInfo.ptr = 0L;
            debugInfo.arch = 0;
            return debugInfo;
        }

        @Override // com.coloros.systemui.keyguard.security.verify.ICryptoeng, com.coloros.systemui.keyguard.security.verify.IBase
        public final void notifySyspropsChanged() {
            SystemProperties.reportSyspropChanged();
        }

        public IHwInterface queryLocalInterface(String str) {
            if (ICryptoeng.kInterfaceName.equals(str)) {
                return this;
            }
            return null;
        }

        public void registerAsService(String str) throws RemoteException {
            registerService(str);
        }

        public String toString() {
            return interfaceDescriptor() + "@Stub";
        }

        public void onTransact(int i, HwParcel hwParcel, HwParcel hwParcel2, int i2) throws RemoteException {
            switch (i) {
                case 1:
                    hwParcel.enforceInterface(ICryptoeng.kInterfaceName);
                    ArrayList<Byte> arrayListCryptoeng_invoke_command = cryptoeng_invoke_command(hwParcel.readInt8Vector());
                    hwParcel2.writeStatus(0);
                    hwParcel2.writeInt8Vector(arrayListCryptoeng_invoke_command);
                    hwParcel2.send();
                    break;
                case 256067662:
                    hwParcel.enforceInterface(IBase.kInterfaceName);
                    ArrayList<String> arrayListInterfaceChain = interfaceChain();
                    hwParcel2.writeStatus(0);
                    hwParcel2.writeStringVector(arrayListInterfaceChain);
                    hwParcel2.send();
                    break;
                case 256131655:
                    hwParcel.enforceInterface(IBase.kInterfaceName);
                    hwParcel2.writeStatus(0);
                    hwParcel2.send();
                    break;
                case 256136003:
                    hwParcel.enforceInterface(IBase.kInterfaceName);
                    String strInterfaceDescriptor = interfaceDescriptor();
                    hwParcel2.writeStatus(0);
                    hwParcel2.writeString(strInterfaceDescriptor);
                    hwParcel2.send();
                    break;
                case 256398152:
                    hwParcel.enforceInterface(IBase.kInterfaceName);
                    ArrayList<byte[]> hashChain = getHashChain();
                    hwParcel2.writeStatus(0);
                    HwBlob hwBlob = new HwBlob(16);
                    int size = hashChain.size();
                    hwBlob.putInt32(8L, size);
                    hwBlob.putBool(12L, false);
                    HwBlob hwBlob2 = new HwBlob(size * 32);
                    for (int i3 = 0; i3 < size; i3++) {
                        long j = i3 * 32;
                        for (int i4 = 0; i4 < 32; i4++) {
                            hwBlob2.putInt8(j, hashChain.get(i3)[i4]);
                            j++;
                        }
                    }
                    hwBlob.putBlob(0L, hwBlob2);
                    hwParcel2.writeBuffer(hwBlob);
                    hwParcel2.send();
                    break;
                case 256462420:
                    hwParcel.enforceInterface(IBase.kInterfaceName);
                    setHALInstrumentation();
                    break;
                case 257049926:
                    hwParcel.enforceInterface(IBase.kInterfaceName);
                    DebugInfo debugInfo = getDebugInfo();
                    hwParcel2.writeStatus(0);
                    debugInfo.writeToParcel(hwParcel2);
                    hwParcel2.send();
                    break;
                case 257120595:
                    hwParcel.enforceInterface(IBase.kInterfaceName);
                    notifySyspropsChanged();
                    break;
            }
        }
    }

    public static final class Proxy implements ICryptoeng {
        private IHwBinder mRemote;

        public Proxy(IHwBinder iHwBinder) {
            this.mRemote = (IHwBinder) Objects.requireNonNull(iHwBinder);
        }

        @Override // com.coloros.systemui.keyguard.security.verify.ICryptoeng, com.coloros.systemui.keyguard.security.verify.IBase
        public IHwBinder asBinder() {
            return this.mRemote;
        }

        public String toString() {
            try {
                return interfaceDescriptor() + "@Proxy";
            } catch (RemoteException unused) {
                return "[class or subclass of vendor.oppo.hardware.cryptoeng@1.0::ICryptoeng]@Proxy";
            }
        }

        @Override // com.coloros.systemui.keyguard.security.verify.ICryptoeng
        public ArrayList<Byte> cryptoeng_invoke_command(ArrayList<Byte> arrayList) throws RemoteException {
            HwParcel hwParcel = new HwParcel();
            hwParcel.writeInterfaceToken(ICryptoeng.kInterfaceName);
            hwParcel.writeInt8Vector(arrayList);
            HwParcel hwParcel2 = new HwParcel();
            try {
                this.mRemote.transact(1, hwParcel, hwParcel2, 0);
                hwParcel2.verifySuccess();
                hwParcel.releaseTemporaryStorage();
                return hwParcel2.readInt8Vector();
            } finally {
                hwParcel2.release();
            }
        }

        @Override // com.coloros.systemui.keyguard.security.verify.ICryptoeng, com.coloros.systemui.keyguard.security.verify.IBase
        public ArrayList<String> interfaceChain() throws RemoteException {
            HwParcel hwParcel = new HwParcel();
            hwParcel.writeInterfaceToken(IBase.kInterfaceName);
            HwParcel hwParcel2 = new HwParcel();
            try {
                this.mRemote.transact(256067662, hwParcel, hwParcel2, 0);
                hwParcel2.verifySuccess();
                hwParcel.releaseTemporaryStorage();
                return hwParcel2.readStringVector();
            } finally {
                hwParcel2.release();
            }
        }

        @Override // com.coloros.systemui.keyguard.security.verify.ICryptoeng, com.coloros.systemui.keyguard.security.verify.IBase
        public String interfaceDescriptor() throws RemoteException {
            HwParcel hwParcel = new HwParcel();
            hwParcel.writeInterfaceToken(IBase.kInterfaceName);
            HwParcel hwParcel2 = new HwParcel();
            try {
                this.mRemote.transact(256136003, hwParcel, hwParcel2, 0);
                hwParcel2.verifySuccess();
                hwParcel.releaseTemporaryStorage();
                return hwParcel2.readString();
            } finally {
                hwParcel2.release();
            }
        }

        @Override // com.coloros.systemui.keyguard.security.verify.ICryptoeng, com.coloros.systemui.keyguard.security.verify.IBase
        public ArrayList<byte[]> getHashChain() throws RemoteException {
            HwParcel hwParcel = new HwParcel();
            hwParcel.writeInterfaceToken(IBase.kInterfaceName);
            HwParcel hwParcel2 = new HwParcel();
            try {
                this.mRemote.transact(256398152, hwParcel, hwParcel2, 0);
                hwParcel2.verifySuccess();
                hwParcel.releaseTemporaryStorage();
                ArrayList<byte[]> arrayList = new ArrayList<>();
                HwBlob buffer = hwParcel2.readBuffer(16L);
                int int32 = buffer.getInt32(8L);
                HwBlob embeddedBuffer = hwParcel2.readEmbeddedBuffer(int32 * 32, buffer.handle(), 0L, true);
                arrayList.clear();
                for (int i = 0; i < int32; i++) {
                    byte[] bArr = new byte[32];
                    long j = i * 32;
                    for (int i2 = 0; i2 < 32; i2++) {
                        bArr[i2] = embeddedBuffer.getInt8(j);
                        j++;
                    }
                    arrayList.add(bArr);
                }
                return arrayList;
            } finally {
                hwParcel2.release();
            }
        }

        @Override // com.coloros.systemui.keyguard.security.verify.ICryptoeng, com.coloros.systemui.keyguard.security.verify.IBase
        public void setHALInstrumentation() throws RemoteException {
            HwParcel hwParcel = new HwParcel();
            hwParcel.writeInterfaceToken(IBase.kInterfaceName);
            HwParcel hwParcel2 = new HwParcel();
            try {
                this.mRemote.transact(256462420, hwParcel, hwParcel2, 1);
                hwParcel.releaseTemporaryStorage();
            } finally {
                hwParcel2.release();
            }
        }

        @Override // com.coloros.systemui.keyguard.security.verify.ICryptoeng, com.coloros.systemui.keyguard.security.verify.IBase
        public boolean linkToDeath(IHwBinder.DeathRecipient deathRecipient, long j) throws RemoteException {
            return this.mRemote.linkToDeath(deathRecipient, j);
        }

        @Override // com.coloros.systemui.keyguard.security.verify.ICryptoeng, com.coloros.systemui.keyguard.security.verify.IBase
        public void ping() throws RemoteException {
            HwParcel hwParcel = new HwParcel();
            hwParcel.writeInterfaceToken(IBase.kInterfaceName);
            HwParcel hwParcel2 = new HwParcel();
            try {
                this.mRemote.transact(256921159, hwParcel, hwParcel2, 0);
                hwParcel2.verifySuccess();
                hwParcel.releaseTemporaryStorage();
            } finally {
                hwParcel2.release();
            }
        }

        @Override // com.coloros.systemui.keyguard.security.verify.ICryptoeng, com.coloros.systemui.keyguard.security.verify.IBase
        public DebugInfo getDebugInfo() throws RemoteException {
            HwParcel hwParcel = new HwParcel();
            hwParcel.writeInterfaceToken(IBase.kInterfaceName);
            HwParcel hwParcel2 = new HwParcel();
            try {
                this.mRemote.transact(257049926, hwParcel, hwParcel2, 0);
                hwParcel2.verifySuccess();
                hwParcel.releaseTemporaryStorage();
                DebugInfo debugInfo = new DebugInfo();
                debugInfo.readFromParcel(hwParcel2);
                return debugInfo;
            } finally {
                hwParcel2.release();
            }
        }

        @Override // com.coloros.systemui.keyguard.security.verify.ICryptoeng, com.coloros.systemui.keyguard.security.verify.IBase
        public void notifySyspropsChanged() throws RemoteException {
            HwParcel hwParcel = new HwParcel();
            hwParcel.writeInterfaceToken(IBase.kInterfaceName);
            HwParcel hwParcel2 = new HwParcel();
            try {
                this.mRemote.transact(257120595, hwParcel, hwParcel2, 1);
                hwParcel.releaseTemporaryStorage();
            } finally {
                hwParcel2.release();
            }
        }

        @Override // com.coloros.systemui.keyguard.security.verify.ICryptoeng, com.coloros.systemui.keyguard.security.verify.IBase
        public boolean unlinkToDeath(IHwBinder.DeathRecipient deathRecipient) throws RemoteException {
            return this.mRemote.unlinkToDeath(deathRecipient);
        }
    }
}
