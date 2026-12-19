package com.nearme.platform.opensdk.pay;

import android.util.Log;
import java.lang.reflect.Field;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class PayRequest {
    public String mAutoOrderChannel;
    public int mAutoRenew;
    public String mCountryCode;
    public String mCurrencyCode;

    @Deprecated
    public boolean mIsSinglePay;
    public String mOrder;

    @Deprecated
    public boolean mShowCpSmsChannel;
    public String mSign;

    @Deprecated
    public boolean mUseCachedChannel;
    public String signAgreementNotifyUrl;
    public String mPartnerId = "";
    public String mToken = "";
    public String mNotifyUrl = "";
    public String mChannelId = "";
    public String mPackageName = "";
    public String mProductName = "";
    public String mProductDesc = "";
    public String mAppCode = "";
    public String mAppVersion = "";
    public int mGameSdkVersion = 0;
    public String mAppKey = "";
    public String mCurrencyName = "";
    public float mExchangeRatio = 1.0f;
    public double mAmount = 1.0d;
    public int mRequestCode = 1001;
    public String mPartnerOrder = "";
    public String mAttach = "";
    public String mSource = "";
    public int mCount = 1;
    public int mType = 1;
    public float mChargeLimit = 0.01f;
    public boolean isAutoRenewToPayCenter = false;
    public String renewalExtra = "";

    protected String convert() {
        JSONObject jSONObject = new JSONObject();
        for (Field field : getClass().getFields()) {
            field.setAccessible(true);
            try {
                jSONObject.put(field.getName(), field.get(this));
            } catch (Exception e) {
                Log.i(PayRequest.class.getSimpleName(), "convert error. exception : " + e.getMessage());
            }
        }
        return jSONObject.toString();
    }

    public String toString() {
        return convert();
    }
}
