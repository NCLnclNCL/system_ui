package com.oppo.weatherservicesdk.service;

import android.content.Context;
import android.os.RemoteException;
import android.text.TextUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.parser.Feature;
import com.oppo.servicesdk.ICommonService;
import com.oppo.servicesdk.WeatherRequest;
import com.oppo.weatherservicesdk.BaseCallBack;
import com.oppo.weatherservicesdk.DebugLog;
import com.oppo.weatherservicesdk.Utils.ThreadPoolManager;
import com.oppo.weatherservicesdk.model.WeatherResponse;
import java.lang.reflect.Type;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class WeatherBaseDataTask implements WeatherServiceManager.IWeatherServiceManagerCallback {
    private static final String AIDL_IS_DISCONNECTED = "aidl is disconnected";
    private static final String DATA = "data";
    private static final String ERROR_CODE = "errorCode";
    private static final String ERROR_MESSAGE = "errorMessage";
    private static final String OTHER_ERROR_MESSAGE = "other error message";
    private static final String REQUEST_ID = "mRequestID";
    private static final String TAG = "WeatherBaseDataTask";
    private BaseCallBack mCallBack;
    private volatile boolean mCancelAll;
    private volatile String mCanceledRequestId;
    private Class mClazz;
    private Context mContext;
    private WeatherRequest mRequest;
    private Type mType;

    public WeatherBaseDataTask(Class cls, Context context, WeatherRequest weatherRequest, BaseCallBack baseCallBack) {
        this.mRequest = null;
        this.mContext = null;
        this.mCallBack = null;
        this.mClazz = null;
        this.mType = null;
        this.mCancelAll = false;
        this.mCanceledRequestId = null;
        this.mContext = context;
        this.mRequest = weatherRequest;
        this.mCallBack = baseCallBack;
        this.mClazz = cls;
        WeatherServiceManager.getInstance().bindUpdateService(this.mContext);
    }

    public WeatherBaseDataTask(Type type, Context context, WeatherRequest weatherRequest, BaseCallBack baseCallBack) {
        this.mRequest = null;
        this.mContext = null;
        this.mCallBack = null;
        this.mClazz = null;
        this.mType = null;
        this.mCancelAll = false;
        this.mCanceledRequestId = null;
        this.mContext = context;
        this.mRequest = weatherRequest;
        this.mCallBack = baseCallBack;
        this.mType = type;
        WeatherServiceManager.getInstance().bindUpdateService(this.mContext);
    }

    public void startServiceRequest() {
        if (WeatherServiceManager.getInstance().isStartService()) {
            executeRequest();
        } else {
            WeatherServiceManager.getInstance().bindUpdateService(this.mContext);
            WeatherServiceManager.getInstance().registerCallback(this);
        }
    }

    public void startServiceRequest(Context context) {
        this.mContext = context;
        startServiceRequest();
    }

    public void startServiceRequest(Context context, String str) {
        this.mContext = context;
        WeatherRequest weatherRequest = this.mRequest;
        if (weatherRequest != null) {
            weatherRequest.setRequestID(str);
        }
        startServiceRequest();
    }

    public void startServiceRequest(String str) {
        WeatherRequest weatherRequest = this.mRequest;
        if (weatherRequest != null) {
            weatherRequest.setRequestID(str);
        }
        startServiceRequest();
    }

    private void executeRequest() {
        ThreadPoolManager.getInstance().getIOPoolExecutor().execute(new Runnable() { // from class: com.oppo.weatherservicesdk.service.WeatherBaseDataTask.1
            @Override // java.lang.Runnable
            public void run() {
                try {
                    DebugLog.d(WeatherBaseDataTask.TAG, "executeRequest " + WeatherBaseDataTask.this.getMethodName());
                    WeatherBaseDataTask.this.doRequestFromWeatherService();
                } catch (RemoteException e) {
                    DebugLog.e(WeatherBaseDataTask.TAG, "executeRequest RemoteException ", e);
                    WeatherBaseDataTask.this.callBackOnFailed(e.getMessage());
                } catch (Exception e2) {
                    DebugLog.e(WeatherBaseDataTask.TAG, "executeRequest RemoteException ", e2);
                    WeatherBaseDataTask.this.callBackOnFailed(e2.getMessage());
                }
            }
        });
    }

    public void cancel(String str) {
        this.mCanceledRequestId = str;
        this.mCancelAll = false;
    }

    public void cancelAll() {
        this.mCanceledRequestId = null;
        this.mCancelAll = true;
    }

    /* JADX WARN: Type inference failed for: r0v22, types: [JsonResult, java.lang.Object] */
    /* JADX WARN: Type inference failed for: r0v25, types: [JsonResult, java.lang.Object] */
    protected void doRequestFromWeatherService() throws RemoteException {
        ICommonService weatherService = WeatherServiceManager.getInstance().getWeatherService();
        if (weatherService == null) {
            callBackOnFailed(AIDL_IS_DISCONNECTED);
            DebugLog.w(TAG, AIDL_IS_DISCONNECTED);
            return;
        }
        if (interceptForFakeCancel()) {
            return;
        }
        String strExecute = weatherService.execute(this.mRequest);
        DebugLog.d(TAG, "after doRequestFromWeatherService " + getMethodName() + " result " + strExecute);
        if (strExecute != null) {
            WeatherResponse weatherResponse = new WeatherResponse();
            try {
                JSONObject jSONObject = new JSONObject(strExecute);
                weatherResponse.errorCode = jSONObject.optInt(ERROR_CODE);
                weatherResponse.mRequestID = jSONObject.optString(REQUEST_ID);
                weatherResponse.errorMessage = jSONObject.optString(ERROR_MESSAGE);
                String strOptString = jSONObject.optString(DATA);
                if (!TextUtils.isEmpty(strOptString)) {
                    if (this.mClazz != null) {
                        weatherResponse.data = JSON.parseObject(strOptString, this.mClazz);
                    } else if (this.mType != null) {
                        weatherResponse.data = JSON.parseObject(strOptString, this.mType, new Feature[0]);
                    }
                    DebugLog.d(TAG, " doRequestFromWeatherService " + this.mRequest.getCallMethodName() + " response data " + weatherResponse.data);
                }
                if (interceptForFakeCancel()) {
                    return;
                }
                if (this.mCallBack != null) {
                    if (weatherResponse.errorCode == 0) {
                        this.mCallBack.onSuccess(weatherResponse.data);
                        return;
                    } else {
                        callBackOnFailed(weatherResponse.errorMessage);
                        return;
                    }
                }
                if (interceptForFakeCancel()) {
                    return;
                }
                callBackOnFailed(OTHER_ERROR_MESSAGE);
                return;
            } catch (JSONException e) {
                DebugLog.e(TAG, " JSONException ", e);
                if (interceptForFakeCancel()) {
                    return;
                }
                callBackOnFailed(e.getMessage());
                return;
            } catch (Exception e2) {
                DebugLog.e(TAG, " Exception ", e2);
                if (interceptForFakeCancel()) {
                    return;
                }
                callBackOnFailed(e2.getMessage());
                return;
            }
        }
        if (interceptForFakeCancel()) {
            return;
        }
        callBackOnFailed(OTHER_ERROR_MESSAGE);
    }

    public String getCurrentRestId() {
        WeatherRequest weatherRequest = this.mRequest;
        if (weatherRequest != null) {
            return weatherRequest.getRequestID();
        }
        return null;
    }

    private boolean interceptForFakeCancel() {
        if (this.mCancelAll) {
            DebugLog.w(TAG, " doRequestFromWeatherService " + this.mRequest.getCallMethodName() + " cancel all ");
            this.mCancelAll = false;
            return true;
        }
        if (this.mRequest == null || !TextUtils.equals(this.mCanceledRequestId, this.mRequest.getRequestID())) {
            return false;
        }
        this.mCanceledRequestId = null;
        DebugLog.w(TAG, " doRequestFromWeatherService " + this.mRequest.getCallMethodName() + " canceled id= " + this.mCanceledRequestId);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String getMethodName() {
        WeatherRequest weatherRequest = this.mRequest;
        if (weatherRequest != null) {
            return weatherRequest.getCallMethodName();
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void callBackOnFailed(String str) {
        BaseCallBack baseCallBack = this.mCallBack;
        if (baseCallBack != null) {
            baseCallBack.onFail(str);
        }
    }

    public void unRegisterConnectCallback() {
        WeatherServiceManager.getInstance().unregisterCallback(this);
        WeatherServiceManager.getInstance().unBindUpdateService(this.mContext);
    }

    @Override // com.oppo.weatherservicesdk.service.WeatherServiceManager.IWeatherServiceManagerCallback
    public void onServiceConnected() {
        executeRequest();
    }

    @Override // com.oppo.weatherservicesdk.service.WeatherServiceManager.IWeatherServiceManagerCallback
    public void onServiceDisconnected() {
        DebugLog.d(TAG, "onServiceDisconnected");
    }
}
