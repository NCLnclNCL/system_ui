package com.coloros.systemui.keyguard.security.verify;

import android.os.HwBinder;
import android.os.IHwBinder;
import android.os.IHwInterface;
import android.os.RemoteException;
import android.util.Log;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.keyguard.wallpaper.LocalKeyguardWallpaperInfo;
import java.util.ArrayList;
import java.util.Iterator;

/* JADX INFO: loaded from: classes2.dex */
public class RpmbChannel {
    private static final String TAG = "RpmbChannel";
    private static volatile RpmbChannel sInstance;
    private ICryptoeng mCryptoEng;
    private IHwBinder.DeathRecipient mDeathRecipient = new IHwBinder.DeathRecipient() { // from class: com.coloros.systemui.keyguard.security.verify.RpmbChannel.1
        public void serviceDied(long j) {
            Log.w(RpmbChannel.TAG, "serviceDied l = " + j);
            RpmbChannel.this.mCryptoEng = null;
        }
    };

    public static RpmbChannel getInstance() {
        if (sInstance == null) {
            synchronized (RpmbChannel.class) {
                if (sInstance == null) {
                    sInstance = new RpmbChannel();
                }
            }
        }
        return sInstance;
    }

    private RpmbChannel() {
    }

    byte[] processCmdV2(byte[] bArr) {
        ArrayList<Byte> arrayListCryptoeng_invoke_command;
        int size;
        byte[] bArr2 = null;
        if (bArr == null) {
            Log.e(TAG, "processCmdV2(), param is empty");
            return null;
        }
        if (this.mCryptoEng == null) {
            this.mCryptoEng = getCryptoeng();
        }
        if (this.mCryptoEng == null) {
            Log.e(TAG, "processCmdV2(), mCryptoEngService = null");
            return null;
        }
        ArrayList<Byte> arrayList = new ArrayList<>();
        for (byte b : bArr) {
            arrayList.add(Byte.valueOf(b));
        }
        try {
            arrayListCryptoeng_invoke_command = this.mCryptoEng.cryptoeng_invoke_command(arrayList);
        } catch (Exception e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "processCmdV2(), failed, try again, e = " + e.getMessage(), e);
            try {
                this.mCryptoEng = getCryptoeng();
                arrayListCryptoeng_invoke_command = this.mCryptoEng != null ? this.mCryptoEng.cryptoeng_invoke_command(arrayList) : null;
            } catch (Exception e2) {
                this.mCryptoEng = null;
                LogUtil.trace(LogUtil.TAG_COMMON, TAG, "processCmdV2(), failed again, e = " + e2.getMessage(), e);
            }
        }
        if (arrayListCryptoeng_invoke_command != null && (size = arrayListCryptoeng_invoke_command.size()) > 0) {
            bArr2 = new byte[size];
            for (int i = 0; i < size; i++) {
                bArr2[i] = arrayListCryptoeng_invoke_command.get(i).byteValue();
            }
        }
        return bArr2;
    }

    private ICryptoeng getCryptoeng() {
        ICryptoeng iCryptoengAsInterface;
        try {
            iCryptoengAsInterface = asInterface(HwBinder.getService(ICryptoeng.kInterfaceName, LocalKeyguardWallpaperInfo.DEFINE_LOCAL_PATH));
            if (iCryptoengAsInterface != null) {
                iCryptoengAsInterface.asBinder().linkToDeath(this.mDeathRecipient, 0L);
            } else {
                Log.e(TAG, "cryptoEng == null.");
            }
        } catch (Exception e) {
            LogUtil.trace(LogUtil.TAG_KEYGUARD, TAG, "getCryptoeng(), e = " + e.getMessage(), e);
            iCryptoengAsInterface = null;
        }
        if (iCryptoengAsInterface == null) {
            LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "getCryptoeng = null, failed to get CryptoEngService");
        }
        return iCryptoengAsInterface;
    }

    private static ICryptoeng asInterface(IHwBinder iHwBinder) {
        if (iHwBinder == null) {
            return null;
        }
        IHwInterface iHwInterfaceQueryLocalInterface = iHwBinder.queryLocalInterface(ICryptoeng.kInterfaceName);
        if (iHwInterfaceQueryLocalInterface instanceof ICryptoeng) {
            return (ICryptoeng) iHwInterfaceQueryLocalInterface;
        }
        ICryptoeng.Proxy proxy = new ICryptoeng.Proxy(iHwBinder);
        try {
            Iterator<String> it = proxy.interfaceChain().iterator();
            while (it.hasNext()) {
                if (it.next().equals(ICryptoeng.kInterfaceName)) {
                    return proxy;
                }
            }
        } catch (RemoteException e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "asInterface RemoteException, e=" + e.getMessage(), e);
        }
        return null;
    }
}
