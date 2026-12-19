package com.felicanetworks.felica;

import android.app.ActivityThread;
import android.content.Context;
import android.content.pm.IPackageManager;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.util.Log;
import java.util.HashMap;

/* JADX INFO: loaded from: classes2.dex */
public final class FelicaAdapter {
    static final String TAG = "FelicaAdapter";
    static HashMap<Context, FelicaAdapter> sFelicaAdapters = new HashMap<>();
    static boolean sIsInitialized = false;
    static IFelicaAdapter sService;
    final Context mContext;

    public static FelicaAdapter getDefaultAdapter(Context context) {
        if (context == null) {
            throw new IllegalArgumentException("context cannot be null");
        }
        Context applicationContext = context.getApplicationContext();
        if (applicationContext == null) {
            throw new IllegalArgumentException("context not associated with any application (using a mock context?)");
        }
        try {
            return getFelicaAdapter(applicationContext);
        } catch (UnsupportedOperationException unused) {
            return null;
        }
    }

    private static synchronized FelicaAdapter getFelicaAdapter(Context context) {
        FelicaAdapter felicaAdapter;
        if (!sIsInitialized) {
            if (!hasNfcFeature()) {
                Log.v(TAG, "this device does not have NFC support");
                throw new UnsupportedOperationException();
            }
            sService = getServiceInterface();
            if (sService == null) {
                Log.e(TAG, "could not retrieve FeliCa with NFC service");
                throw new UnsupportedOperationException();
            }
            sIsInitialized = true;
        }
        felicaAdapter = sFelicaAdapters.get(context);
        if (felicaAdapter == null) {
            felicaAdapter = new FelicaAdapter(context);
            sFelicaAdapters.put(context, felicaAdapter);
        }
        return felicaAdapter;
    }

    private static boolean hasNfcFeature() {
        IPackageManager packageManager = ActivityThread.getPackageManager();
        if (packageManager == null) {
            Log.e(TAG, "Cannot get package manager, assuming no NFC feature");
            return false;
        }
        try {
            return packageManager.hasSystemFeature("android.hardware.nfc", 0);
        } catch (RemoteException e) {
            Log.e(TAG, "Package manager query failed, assuming no NFC feature", e);
            return false;
        }
    }

    private static IFelicaAdapter getServiceInterface() {
        IBinder service = ServiceManager.getService("felica");
        if (service == null) {
            return null;
        }
        return IFelicaAdapter.Stub.asInterface(service);
    }

    FelicaAdapter(Context context) {
        this.mContext = context;
    }

    public Context getContext() {
        return this.mContext;
    }

    public void attemptDeadServiceRecovery(Exception exc) {
        Log.e(TAG, "NFC service dead - attempting to recover", exc);
        IFelicaAdapter serviceInterface = getServiceInterface();
        if (serviceInterface == null) {
            Log.e(TAG, "could not retrieve NFC service during service recovery");
        } else {
            sService = serviceInterface;
        }
    }

    public IFelicaSe getFelicaSeService() {
        Context context = this.mContext;
        if (context == null) {
            throw new UnsupportedOperationException("You need a context on NfcAdapter to use the  FeliCa SE APIs");
        }
        try {
            return sService.getFelicaSeInterface(context.getPackageName());
        } catch (RemoteException e) {
            attemptDeadServiceRecovery(e);
            return null;
        } catch (SecurityException unused) {
            return null;
        }
    }

    public IFelicaRf getFelicaRfService() {
        Context context = this.mContext;
        if (context == null) {
            throw new UnsupportedOperationException("You need a context on NfcAdapter to use the  FeliCa RF APIs");
        }
        try {
            return sService.getFelicaRfInterface(context.getPackageName());
        } catch (RemoteException e) {
            attemptDeadServiceRecovery(e);
            return null;
        } catch (SecurityException unused) {
            return null;
        }
    }

    public IFelicaAdapterExtra getFelicaAdapterExtraInterface() {
        Context context = this.mContext;
        if (context == null) {
            throw new UnsupportedOperationException("You need a context on FelicaAdapter to use the  FeliCa extras APIs");
        }
        try {
            return sService.getFelicaAdapterExtraInterface(context.getPackageName());
        } catch (RemoteException e) {
            attemptDeadServiceRecovery(e);
            return null;
        }
    }
}
