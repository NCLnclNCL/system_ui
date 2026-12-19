package com.nearme.platform.opensdk.pay.download.util.http;

import android.os.Build;
import com.nearme.platform.opensdk.pay.PayRequest;
import java.util.HashMap;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public class HttpHeaderParams {
    private static final String ACCEPT_LANGUAGE = "Accept-Language";
    private static final String API_VERSION = "Api-Version";
    private static final String MAC_ADDRESS = "Mac-Address";
    private static final String ROM_VERSION = "Rom-Version";
    private static final String USER_AGENT = "User-Agent";

    public static HashMap<String, String> getHeaderParams(PayRequest payRequest) {
        HashMap<String, String> map = new HashMap<>();
        if (payRequest != null) {
            map.put(USER_AGENT, filterHeader(getUserAgent(payRequest.mAppCode, payRequest.mChannelId, payRequest.mAppVersion)));
        } else {
            map.put(USER_AGENT, filterHeader(getUserAgent("", "", "")));
        }
        map.put(API_VERSION, filterHeader(getApiVersion()));
        map.put(ROM_VERSION, "0");
        map.put(MAC_ADDRESS, "0");
        map.put(ACCEPT_LANGUAGE, getLanguageTag());
        return map;
    }

    public static String getUserAgent(String str, String str2, String str3) {
        return Build.BRAND + "/" + Build.MODEL.replaceAll("\u3000", "") + "/" + Build.VERSION.RELEASE + "/" + str + "/" + str2 + "/" + str3 + "/000000000000000/";
    }

    public static String getApiVersion() {
        try {
            return String.valueOf(Build.VERSION.SDK_INT);
        } catch (Exception unused) {
            return "";
        }
    }

    private static String filterHeader(String str) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < str.length(); i++) {
            try {
                char cCharAt = str.charAt(i);
                if (cCharAt > 31 && cCharAt < 127) {
                    sb.append(cCharAt);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return sb.toString();
    }

    public static String getLanguageTag() {
        if (Build.VERSION.SDK_INT < 21) {
            return "";
        }
        String languageTag = Locale.getDefault().toLanguageTag();
        return "id-ID".equalsIgnoreCase(languageTag) ? "in-ID" : languageTag;
    }
}
