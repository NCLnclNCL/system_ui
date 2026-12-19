package com.oppo.weatherservicesdk.service;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.DeadObjectException;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.UserHandle;
import com.oppo.servicesdk.ICommonService;
import com.oppo.weatherservicesdk.DebugLog;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class WeatherServiceManager {
    private static final String CONTEXT_IS_NULL = "context is null";
    private static final String TAG = "WeatherServiceManager";
    private static final String WEATHER_COMMON_SERVICE_ACTION = "com.oppo.weather.external.weather_common_service";
    private static final String WEATHER_SERVICE_PACKAGE_NAME = "com.coloros.weather.service";
    private static volatile WeatherServiceManager sWeatherServiceManager;
    private ICommonService mWeatherService = null;
    private volatile boolean mIsStartService = false;
    private List<IWeatherServiceManagerCallback> mCallbacks = new ArrayList();
    private IBinder.DeathRecipient mDeathRecipient = new IBinder.DeathRecipient() { // from class: com.oppo.weatherservicesdk.service.WeatherServiceManager.1
        @Override // android.os.IBinder.DeathRecipient
        public void binderDied() {
            DebugLog.e(WeatherServiceManager.TAG, "mDeathListener binderDied");
            WeatherServiceManager.this.mIsStartService = false;
        }
    };
    private ServiceConnection mWeatherAppConnection = new ServiceConnection() { // from class: com.oppo.weatherservicesdk.service.WeatherServiceManager.2
        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName componentName) {
            DebugLog.d(WeatherServiceManager.TAG, "onServiceDisconnected");
            int size = WeatherServiceManager.this.mCallbacks.size();
            for (int i = 0; i < size; i++) {
                IWeatherServiceManagerCallback iWeatherServiceManagerCallback = (IWeatherServiceManagerCallback) WeatherServiceManager.this.mCallbacks.get(i);
                if (iWeatherServiceManagerCallback != null) {
                    iWeatherServiceManagerCallback.onServiceDisconnected();
                }
            }
            WeatherServiceManager.this.mIsStartService = false;
            WeatherServiceManager.this.mWeatherService = null;
        }

        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            DebugLog.d(WeatherServiceManager.TAG, "onServiceConnected");
            try {
                WeatherServiceManager.this.mWeatherService = ICommonService.Stub.asInterface(iBinder);
                WeatherServiceManager.this.mIsStartService = true;
                if (WeatherServiceManager.this.mIsStartService && WeatherServiceManager.this.mWeatherService != null) {
                    try {
                        WeatherServiceManager.this.mWeatherService.asBinder().linkToDeath(WeatherServiceManager.this.mDeathRecipient, 0);
                    } catch (DeadObjectException unused) {
                        DebugLog.e(WeatherServiceManager.TAG, "onServiceConnected DeadObjectException");
                    } catch (RemoteException unused2) {
                        DebugLog.e(WeatherServiceManager.TAG, "onServiceConnected RemoteException");
                    }
                }
                int size = WeatherServiceManager.this.mCallbacks.size();
                for (int i = 0; i < size; i++) {
                    IWeatherServiceManagerCallback iWeatherServiceManagerCallback = (IWeatherServiceManagerCallback) WeatherServiceManager.this.mCallbacks.get(i);
                    if (iWeatherServiceManagerCallback != null) {
                        iWeatherServiceManagerCallback.onServiceConnected();
                    }
                }
            } catch (Exception e) {
                DebugLog.e(WeatherServiceManager.TAG, " Exception ", e);
            }
        }
    };

    public interface IWeatherServiceManagerCallback {
        void onServiceConnected();

        void onServiceDisconnected();
    }

    private WeatherServiceManager() {
    }

    public static WeatherServiceManager getInstance() {
        if (sWeatherServiceManager == null) {
            synchronized (WeatherServiceManager.class) {
                if (sWeatherServiceManager == null) {
                    sWeatherServiceManager = new WeatherServiceManager();
                }
            }
        }
        return sWeatherServiceManager;
    }

    public void bindUpdateService(Context context) {
        try {
            DebugLog.d(TAG, "bindUpdateService " + this.mIsStartService);
            if (!this.mIsStartService) {
                Intent intent = new Intent(WEATHER_COMMON_SERVICE_ACTION).setPackage(WEATHER_SERVICE_PACKAGE_NAME);
                if (context != null) {
                    context.bindServiceAsUser(intent, this.mWeatherAppConnection, 1, new UserHandle(-2));
                } else {
                    DebugLog.w(TAG, CONTEXT_IS_NULL);
                }
            }
        } catch (Exception e) {
            DebugLog.e(TAG, " Exception ", e);
        }
    }

    public boolean isStartService() {
        return this.mIsStartService;
    }

    public ICommonService getWeatherService() {
        return this.mWeatherService;
    }

    public void unBindUpdateService(Context context) {
        try {
            DebugLog.d(TAG, "unBindUpdateService " + this.mIsStartService);
            if (this.mIsStartService) {
                if (this.mWeatherService != null) {
                    this.mWeatherService.asBinder().unlinkToDeath(this.mDeathRecipient, 0);
                }
                if (context != null) {
                    context.unbindService(this.mWeatherAppConnection);
                }
                this.mIsStartService = false;
            }
            this.mWeatherService = null;
        } catch (Exception e) {
            DebugLog.e(TAG, " Exception ", e);
        }
    }

    public void registerCallback(IWeatherServiceManagerCallback iWeatherServiceManagerCallback) {
        if (iWeatherServiceManagerCallback != null) {
            if (this.mCallbacks.contains(iWeatherServiceManagerCallback)) {
                return;
            }
            this.mCallbacks.add(iWeatherServiceManagerCallback);
            if (this.mWeatherService != null) {
                iWeatherServiceManagerCallback.onServiceConnected();
                DebugLog.e(TAG, "onServiceConnected");
                return;
            } else {
                DebugLog.e(TAG, "onServiceDisconnected");
                iWeatherServiceManagerCallback.onServiceDisconnected();
                return;
            }
        }
        DebugLog.e(TAG, "registerCallback error as callback == null,check your methods if need");
    }

    public void unregisterCallback(IWeatherServiceManagerCallback iWeatherServiceManagerCallback) {
        this.mCallbacks.remove(iWeatherServiceManagerCallback);
    }
}
