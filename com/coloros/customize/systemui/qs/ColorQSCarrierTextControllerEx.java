package com.coloros.customize.systemui.qs;

import android.content.Context;
import android.telephony.ColorOSTelephonyManager;
import android.telephony.SubscriptionInfo;
import android.text.TextUtils;
import com.android.systemui.R;

/* JADX INFO: loaded from: classes2.dex */
public class ColorQSCarrierTextControllerEx {
    private static final String GAP_OF_STRING = " ";
    private static final String TAG = "ColorQSCarrierTextControllerEx";
    private static ColorQSCarrierTextControllerEx sInstance;
    private ColorOSTelephonyManager mColorPhone;
    private Context mContext;

    public ColorQSCarrierTextControllerEx(Context context) {
        this.mContext = context;
        this.mColorPhone = ColorOSTelephonyManager.getDefault(this.mContext);
    }

    public static ColorQSCarrierTextControllerEx getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new ColorQSCarrierTextControllerEx(context);
        }
        return sInstance;
    }

    public String createCarrierInfoForExpOperator(CharSequence charSequence, SubscriptionInfo subscriptionInfo) {
        if (this.mColorPhone == null) {
            this.mColorPhone = ColorOSTelephonyManager.getDefault(this.mContext);
        }
        String subscriberIdGemini = this.mColorPhone.getSubscriberIdGemini(subscriptionInfo.getSimSlotIndex());
        if (TextUtils.isEmpty(subscriberIdGemini)) {
            return "";
        }
        if (isOperatorPlay(subscriberIdGemini)) {
            return this.mContext.getResources().getString(R.string.sys_inserted_play) + GAP_OF_STRING + this.mContext.getResources().getString(R.string.wifi_calling_normal);
        }
        if (isOperator2Degrees(subscriberIdGemini)) {
            return this.mContext.getResources().getString(R.string.sys_inserted_2degrees) + GAP_OF_STRING + this.mContext.getResources().getString(R.string.wifi_calling_normal);
        }
        if (isOperatorO2(subscriberIdGemini)) {
            return this.mContext.getResources().getString(R.string.sys_inserted_O2) + GAP_OF_STRING + this.mContext.getResources().getString(R.string.wifi_calling_normal);
        }
        if (isOperatorGermanyVodafone(subscriberIdGemini)) {
            return this.mContext.getResources().getString(R.string.sys_inserted_vodafone) + GAP_OF_STRING + this.mContext.getResources().getString(R.string.wifi_calling_normal);
        }
        if (isOperatorUKVodafone(subscriberIdGemini)) {
            return this.mContext.getResources().getString(R.string.sys_inserted_vodafone) + GAP_OF_STRING + this.mContext.getResources().getString(R.string.sys_inserted_wifi_call);
        }
        if (isOperatorMTS(subscriberIdGemini)) {
            return ((Object) charSequence) + GAP_OF_STRING + this.mContext.getResources().getString(R.string.sys_inserted_vowifi);
        }
        if (isOperatorO2De(subscriberIdGemini)) {
            return ((Object) charSequence) + GAP_OF_STRING + this.mContext.getResources().getString(R.string.wlan_normal);
        }
        if (!isVodafoneLowerCalling(subscriberIdGemini)) {
            return "";
        }
        return this.mContext.getResources().getString(R.string.sys_inserted_vodafone) + GAP_OF_STRING + this.mContext.getResources().getString(R.string.wifi_calling_lowercase);
    }

    private boolean isOperatorPlay(String str) {
        for (String str2 : new String[]{"26006"}) {
            if (str.startsWith(str2)) {
                return true;
            }
        }
        return false;
    }

    private boolean isOperator2Degrees(String str) {
        for (String str2 : new String[]{"53024"}) {
            if (str.startsWith(str2)) {
                return true;
            }
        }
        return false;
    }

    private boolean isOperatorO2(String str) {
        for (String str2 : new String[]{"23410"}) {
            if (str.startsWith(str2)) {
                return true;
            }
        }
        return false;
    }

    private boolean isOperatorO2De(String str) {
        for (String str2 : new String[]{"26203", "26207"}) {
            if (str.startsWith(str2)) {
                return true;
            }
        }
        return false;
    }

    private boolean isOperatorGermanyVodafone(String str) {
        for (String str2 : new String[]{"26202", "26209"}) {
            if (str.startsWith(str2)) {
                return true;
            }
        }
        return false;
    }

    private boolean isOperatorUKVodafone(String str) {
        for (String str2 : new String[]{"23415"}) {
            if (str.startsWith(str2)) {
                return true;
            }
        }
        return false;
    }

    private boolean isOperatorMTS(String str) {
        for (String str2 : new String[]{"25001"}) {
            if (str.startsWith(str2)) {
                return true;
            }
        }
        return false;
    }

    private boolean isVodafoneLowerCalling(String str) {
        for (String str2 : new String[]{"22601"}) {
            if (str.startsWith(str2)) {
                return true;
            }
        }
        return false;
    }
}
