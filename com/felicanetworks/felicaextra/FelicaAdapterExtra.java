package com.felicanetworks.felicaextra;

import android.content.Context;
import android.os.RemoteException;
import android.util.Log;
import com.felicanetworks.felica.FelicaAdapter;
import com.felicanetworks.felica.IFelicaAdapterExtra;
import java.util.HashMap;

/* JADX INFO: loaded from: classes2.dex */
public final class FelicaAdapterExtra {
    public static final String ACTION_ADAPTER_RW_P2P_STATE_CHANGED = "com.felicanetworks.felicaextra.action.ADAPTER_RW_P2P_STATE_CHANGED";
    private static final boolean DEBUG = true;
    public static final String EXTRA_ADAPTER_RW_P2P_STATE = "com.felicanetworks.felicaextra.extra.ADAPTER_RW_P2P_STATE";
    private static final String RI_TOOL_PACKAGE_NAME = "com.felicanetworks.test.android.nfcservice.settings";
    private static final String SETTINGS_PACKAGE_NAME = "com.android.settings";
    public static final int STATE_RW_P2P_OFF = 11;
    public static final int STATE_RW_P2P_ON = 13;
    public static final int STATE_RW_P2P_TURNING_OFF = 14;
    public static final int STATE_RW_P2P_TURNING_ON = 12;
    private static final String TAG = "FelicaAdapterExtra";
    private static final HashMap<FelicaAdapter, FelicaAdapterExtra> sFelicaExtras = new HashMap<>();
    private static IFelicaAdapterExtra sService;
    private final FelicaAdapter mAdapter;
    private final Context mContext;
    final String mPackageName;

    private static void initService(FelicaAdapter felicaAdapter) {
        IFelicaAdapterExtra felicaAdapterExtraInterface = felicaAdapter.getFelicaAdapterExtraInterface();
        if (felicaAdapterExtraInterface != null) {
            sService = felicaAdapterExtraInterface;
        }
    }

    public static FelicaAdapterExtra get(FelicaAdapter felicaAdapter) {
        FelicaAdapterExtra felicaAdapterExtra;
        if (felicaAdapter.getContext() == null) {
            throw new UnsupportedOperationException("You must pass a context to your FelicaAdapter to use the FeliCa extra APIs");
        }
        synchronized (FelicaAdapterExtra.class) {
            if (sService == null) {
                initService(felicaAdapter);
            }
            felicaAdapterExtra = sFelicaExtras.get(felicaAdapter);
            if (felicaAdapterExtra == null) {
                felicaAdapterExtra = new FelicaAdapterExtra(felicaAdapter);
                sFelicaExtras.put(felicaAdapter, felicaAdapterExtra);
            }
        }
        return felicaAdapterExtra;
    }

    private FelicaAdapterExtra(FelicaAdapter felicaAdapter) {
        this.mAdapter = felicaAdapter;
        this.mContext = felicaAdapter.getContext();
        this.mPackageName = felicaAdapter.getContext().getPackageName();
    }

    void attemptDeadServiceRecovery(Exception exc) {
        Log.e(TAG, "FeliCa Adapter Extra dead - attempting to recover");
        sFelicaExtras.remove(this.mAdapter);
        this.mAdapter.attemptDeadServiceRecovery(exc);
        initService(this.mAdapter);
    }

    public boolean isEnabled() {
        try {
            return sService.getState() == 3 && sService.getRwP2pState() == 13;
        } catch (RemoteException e) {
            attemptDeadServiceRecovery(e);
            return false;
        }
    }

    public int getAdapterState() {
        try {
            return sService.getState();
        } catch (RemoteException e) {
            attemptDeadServiceRecovery(e);
            return 1;
        }
    }

    public boolean enable() {
        try {
            return sService.enable();
        } catch (RemoteException e) {
            attemptDeadServiceRecovery(e);
            return false;
        }
    }

    public boolean disable() {
        try {
            return sService.disable(true);
        } catch (RemoteException e) {
            attemptDeadServiceRecovery(e);
            return false;
        }
    }

    public boolean disable(boolean z) {
        try {
            return sService.disable(z);
        } catch (RemoteException e) {
            attemptDeadServiceRecovery(e);
            return false;
        }
    }

    public int getAdapterRwP2pState() {
        try {
            return sService.getRwP2pState();
        } catch (RemoteException e) {
            attemptDeadServiceRecovery(e);
            return 11;
        }
    }

    public boolean setRwP2pMode(boolean z) {
        try {
            return sService.setRwP2pMode(z);
        } catch (RemoteException e) {
            attemptDeadServiceRecovery(e);
            return false;
        }
    }

    public void prepareSwitchedOffState() {
        try {
            sService.prepareSwitchedOffState();
        } catch (RemoteException e) {
            attemptDeadServiceRecovery(e);
        }
    }
}
