package com.oppo.statistics;

import android.app.Application;
import android.content.Context;
import android.text.TextUtils;
import com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialWallpaperInfo;
import com.oppo.statistics.agent.AtomAgent;
import com.oppo.statistics.agent.CommonAgent;
import com.oppo.statistics.agent.DebugAgent;
import com.oppo.statistics.agent.OnEventAgent;
import com.oppo.statistics.agent.PageVisitAgent;
import com.oppo.statistics.agent.StaticPeriodDataRecord;
import com.oppo.statistics.data.SettingKeyBean;
import com.oppo.statistics.record.AppLifecycleCallbacks;
import com.oppo.statistics.storage.PreferenceHandler;
import com.oppo.statistics.util.LogUtil;
import com.oppo.statistics.util.VersionUtil;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
public class NearMeStatistics {
    private static final String CLIENT_START = "ClientStart";
    private static final String EVENT_COUNT = "eventCount";
    private static final String EVENT_DURATION = "duration";
    private static final String EVENT_ID = "eventid";
    public static final int FLAG_SEND_TO_ATOM = 2;
    public static final int FLAG_SEND_TO_DCS = 1;
    private static final String KV_EVENT = "KVEvent";
    private static final int MAX_EVENT_COUNT = 10000;
    private static final int MIN_EVENT_COUNT = 1;
    private static Context sApplicationContext;
    private static final Pattern EVENTID_PATTERN = Pattern.compile("^[a-zA-Z0-9\\_\\-]{1,64}$");
    private static PageVisitAgent sPageVisitAgent = new PageVisitAgent();
    private static ExecutorService sSingleThreadExecutor = Executors.newSingleThreadExecutor();

    @Deprecated
    public static void onUserAction(Context context, int i) {
    }

    @Deprecated
    public static void onUserAction(Context context, int i, int i2) {
    }

    public static void init(Context context) {
        if (context == null) {
            LogUtil.w("NearMeStatistics", "SDK init failed! context is null.");
        } else {
            sApplicationContext = context.getApplicationContext();
            ((Application) sApplicationContext).registerActivityLifecycleCallbacks(AppLifecycleCallbacks.getInstance());
        }
    }

    public static void setSessionTimeOut(Context context, int i) {
        LogUtil.d("NearMeStatistics", "setSession timeout is " + i);
        if (i > 0) {
            try {
                PreferenceHandler.setSessionTimeout(context, i);
            } catch (Exception e) {
                LogUtil.e("NearMeStatistics", e);
            }
        }
    }

    public static void setSsoID(Context context, String str) {
        LogUtil.d("NearMeStatistics", "setSsoid ssoid is " + str);
        if (TextUtils.isEmpty(str) || str.equals(PictorialWallpaperInfo.NULL)) {
            str = "0";
        }
        try {
            PreferenceHandler.setSsoID(context, str);
        } catch (Exception e) {
            LogUtil.e("NearMeStatistics", e);
        }
    }

    public static void onCommon(Context context, String str, String str2, Map<String, String> map) {
        onCommon(context, "", str, str2, map, false, 1);
    }

    @Deprecated
    public static void onCommon(Context context, String str, String str2, Map<String, String> map, boolean z) {
        onCommon(context, "", str, str2, map, z, 1);
    }

    public static void onCommon(Context context, String str, String str2, Map<String, String> map, int i) {
        onCommon(context, "", str, str2, map, false, i);
    }

    public static void onCommon(Context context, String str, String str2, String str3, Map<String, String> map) {
        onCommon(context, str, str2, str3, map, false, 1);
    }

    public static void onCommon(Context context, String str, String str2, String str3, Map<String, String> map, boolean z) {
        onCommon(context, str, str2, str3, map, z, 1);
    }

    public static void onCommon(final Context context, final String str, final String str2, final String str3, final Map<String, String> map, final boolean z, int i) {
        try {
            LogUtil.d("NearMeStatistics", "onCommon logTag is " + str2 + ",eventID:" + str3 + ",logmap:" + map + ",uploadNow:" + z + ",flagSendTo:" + i);
            if (TextUtils.isEmpty(str2)) {
                LogUtil.e("Send data failed! logTag is null.");
                return;
            }
            if ((i & 1) == 1) {
                sSingleThreadExecutor.execute(new Runnable() { // from class: com.oppo.statistics.NearMeStatistics.1
                    @Override // java.lang.Runnable
                    public void run() {
                        CommonAgent.recordCommon(context, str, str2, str3, map, z);
                    }
                });
            }
            if ((i & 2) == 2) {
                sSingleThreadExecutor.execute(new Runnable() { // from class: com.oppo.statistics.NearMeStatistics.2
                    @Override // java.lang.Runnable
                    public void run() {
                        AtomAgent.recordAtomCommon(context, str2, str3, map);
                    }
                });
            }
        } catch (Exception e) {
            LogUtil.e("NearMeStatistics", e);
        }
    }

    public static void onStaticDataUpdate(final Context context, final String str, final String str2, final Map<String, String> map) {
        try {
            LogUtil.d("NearMeStatistics", "onStaticDataUpdate logTag:" + str + ", eventID:, logmap:" + map);
            if (!TextUtils.isEmpty(str)) {
                sSingleThreadExecutor.execute(new Runnable() { // from class: com.oppo.statistics.NearMeStatistics.3
                    @Override // java.lang.Runnable
                    public void run() {
                        StaticPeriodDataRecord.updateData(context, str, str2, map);
                    }
                });
            } else {
                LogUtil.e("Send data failed! logTag is null.");
            }
        } catch (Exception e) {
            LogUtil.e("NearMeStatistics", e);
        }
    }

    public static void onSettingKeyUpdate(final Context context, final String str, final String str2, final List<SettingKeyBean> list) {
        try {
            LogUtil.d("NearMeStatistics", "onSettingKeyUpdate logTag:" + str + ", eventID:, keys:" + list);
            if (!TextUtils.isEmpty(str)) {
                sSingleThreadExecutor.execute(new Runnable() { // from class: com.oppo.statistics.NearMeStatistics.4
                    @Override // java.lang.Runnable
                    public void run() {
                        StaticPeriodDataRecord.updateSettingKeyList(context, str, str2, list);
                    }
                });
            } else {
                LogUtil.e("Send data failed! logTag is null.");
            }
        } catch (Exception e) {
            LogUtil.e("NearMeStatistics", e);
        }
    }

    public static boolean isSupportStaticData(Context context) {
        return VersionUtil.isSupportPeriodData(context);
    }

    @Deprecated
    public static void onSpecialAppStart(Context context, int i) {
        LogUtil.d("NearMeStatistics", "onSpecialAppStart appCode:" + i);
        onCommon(context, CLIENT_START, CLIENT_START, (Map<String, String>) null, false);
    }

    public static void removeSsoID(Context context) {
        try {
            LogUtil.d("NearMeStatistics", "removeSsoID");
            PreferenceHandler.setSsoID(context);
        } catch (Exception e) {
            LogUtil.e("NearMeStatistics", e);
        }
    }

    @Deprecated
    public static void onEvent(Context context, String str, String str2, int i, long j) {
        HashMap map = new HashMap();
        map.put("duration", String.valueOf(j));
        map.put(EVENT_COUNT, String.valueOf(i));
        if (str2 == null) {
            map.put(EVENT_ID, "");
        } else {
            map.put(EVENT_ID, str2);
        }
        onCommon(context, KV_EVENT, str, map);
    }

    @Deprecated
    public static void onEvent(Context context, String str, int i) {
        onEvent(context, str, "", i, 0L);
    }

    @Deprecated
    public static void onEvent(Context context, String str, String str2, int i) {
        onEvent(context, str, str2, i, 0L);
    }

    @Deprecated
    public static void onEvent(Context context, String str, String str2) {
        onEvent(context, str, str2, 1, 0L);
    }

    @Deprecated
    public static void onEvent(Context context, String str) {
        onEvent(context, str, "", 1, 0L);
    }

    @Deprecated
    public static void onEventStart(final Context context, final String str, final String str2) {
        try {
            LogUtil.d("NearMeStatistics", "onEventStart eventID:" + str + ",eventTag:" + str2);
            if (formatCheck(str, str2, 1)) {
                sSingleThreadExecutor.execute(new Runnable() { // from class: com.oppo.statistics.NearMeStatistics.5
                    @Override // java.lang.Runnable
                    public void run() {
                        OnEventAgent.onEventStart(context, str, str2);
                    }
                });
            }
        } catch (Exception e) {
            LogUtil.e("NearMeStatistics", e);
        }
    }

    @Deprecated
    public static void onEventStart(final Context context, final String str) {
        try {
            LogUtil.d("NearMeStatistics", "onEventStart eventID:" + str);
            if (formatCheck(str, "", 1)) {
                sSingleThreadExecutor.execute(new Runnable() { // from class: com.oppo.statistics.NearMeStatistics.6
                    @Override // java.lang.Runnable
                    public void run() {
                        OnEventAgent.onEventStart(context, str, "");
                    }
                });
            }
        } catch (Exception e) {
            LogUtil.e("NearMeStatistics", e);
        }
    }

    @Deprecated
    public static void onEventEnd(final Context context, final String str, final String str2) {
        try {
            LogUtil.d("NearMeStatistics", "onEventEnd eventID:" + str + ",eventTag:" + str2);
            if (formatCheck(str, str2, 1)) {
                sSingleThreadExecutor.execute(new Runnable() { // from class: com.oppo.statistics.NearMeStatistics.7
                    @Override // java.lang.Runnable
                    public void run() {
                        OnEventAgent.onEventEnd(context, str, str2);
                    }
                });
            }
        } catch (Exception e) {
            LogUtil.e("NearMeStatistics", e);
        }
    }

    @Deprecated
    public static void onEventEnd(final Context context, final String str) {
        try {
            LogUtil.d("NearMeStatistics", "onEventEnd eventID:" + str);
            if (formatCheck(str, "", 1)) {
                sSingleThreadExecutor.execute(new Runnable() { // from class: com.oppo.statistics.NearMeStatistics.8
                    @Override // java.lang.Runnable
                    public void run() {
                        OnEventAgent.onEventEnd(context, str, "");
                    }
                });
            }
        } catch (Exception e) {
            LogUtil.e("NearMeStatistics", e);
        }
    }

    @Deprecated
    public static void onKVEvent(Context context, String str, Map<String, String> map, long j) {
        if (map != null) {
            if (j > 0) {
                map.put("duration", String.valueOf(j));
            } else {
                map.put("duration", "0");
            }
            if (!map.containsKey(EVENT_COUNT)) {
                map.put(EVENT_COUNT, "0");
            }
            onCommon(context, KV_EVENT, str, map, false);
            return;
        }
        HashMap map2 = new HashMap();
        if (j > 0) {
            map2.put("duration", String.valueOf(j));
        } else {
            map2.put("duration", "0");
        }
        map2.put(EVENT_COUNT, "0");
        onCommon(context, KV_EVENT, str, (Map<String, String>) map2, false);
    }

    @Deprecated
    public static void onKVEvent(Context context, String str, Map<String, String> map) {
        if (map != null) {
            if (!map.containsKey("duration")) {
                map.put("duration", "0");
            }
            if (!map.containsKey(EVENT_COUNT)) {
                map.put(EVENT_COUNT, "0");
            }
        }
        onCommon(context, KV_EVENT, str, map, false);
    }

    @Deprecated
    public static void onDynamicEvent(final Context context, final int i, final int i2, final Map<String, String> map, final Map<String, String> map2) {
        try {
            LogUtil.d("NearMeStatistics", "onDynamicEvent uploadMode:" + i + ",statId:" + i2);
            sSingleThreadExecutor.execute(new Runnable() { // from class: com.oppo.statistics.NearMeStatistics.9
                @Override // java.lang.Runnable
                public void run() {
                    OnEventAgent.onDynamicEvent(context, i, i2, map, map2);
                }
            });
        } catch (Exception e) {
            LogUtil.e("NearMeStatistics", e);
        }
    }

    @Deprecated
    public static void onStaticEvent(final Context context, final int i, final int i2, final String str, final String str2, final String str3, final Map<String, String> map) {
        try {
            LogUtil.d("NearMeStatistics", "onStaticEvent uploadMode:" + i + ",statId:" + i2 + ",setId:" + str + ",setValue:" + str2 + ",remark:" + str3);
            sSingleThreadExecutor.execute(new Runnable() { // from class: com.oppo.statistics.NearMeStatistics.10
                @Override // java.lang.Runnable
                public void run() {
                    OnEventAgent.onStaticEvent(context, i, i2, str, str2, str3, map);
                }
            });
        } catch (Exception e) {
            LogUtil.e("NearMeStatistics", e);
        }
    }

    public static void onKVEventStart(final Context context, final String str, final Map<String, String> map, final String str2) {
        try {
            LogUtil.d("NearMeStatistics", "onKVEventStart eventID:" + str + ",eventTag:" + str2 + ",eventMap:" + map);
            if (formatCheck(str, str2, 1)) {
                sSingleThreadExecutor.execute(new Runnable() { // from class: com.oppo.statistics.NearMeStatistics.11
                    @Override // java.lang.Runnable
                    public void run() {
                        OnEventAgent.onKVEventStart(context, str, map, str2);
                    }
                });
            }
        } catch (Exception e) {
            LogUtil.e("NearMeStatistics", e);
        }
    }

    public static void onKVEventEnd(final Context context, final String str, final String str2) {
        try {
            LogUtil.d("NearMeStatistics", "onKVEventEnd eventID:" + str + ",eventTag:" + str2);
            if (formatCheck(str, str2, 1)) {
                sSingleThreadExecutor.execute(new Runnable() { // from class: com.oppo.statistics.NearMeStatistics.12
                    @Override // java.lang.Runnable
                    public void run() {
                        OnEventAgent.onKVEventEnd(context, str, str2);
                    }
                });
            }
        } catch (Exception e) {
            LogUtil.e("NearMeStatistics", e);
        }
    }

    public static void onKVEventStart(final Context context, final String str, final Map<String, String> map) {
        try {
            LogUtil.d("NearMeStatistics", "onKVEventStart eventID:" + str + ",eventMap:" + map);
            if (formatCheck(str, "", 1)) {
                sSingleThreadExecutor.execute(new Runnable() { // from class: com.oppo.statistics.NearMeStatistics.13
                    @Override // java.lang.Runnable
                    public void run() {
                        OnEventAgent.onKVEventStart(context, str, map, "");
                    }
                });
            }
        } catch (Exception e) {
            LogUtil.e("NearMeStatistics", e);
        }
    }

    public static void onKVEventEnd(final Context context, final String str) {
        try {
            LogUtil.d("NearMeStatistics", "onKVEventEnd eventID:" + str);
            if (formatCheck(str, "", 1)) {
                sSingleThreadExecutor.execute(new Runnable() { // from class: com.oppo.statistics.NearMeStatistics.14
                    @Override // java.lang.Runnable
                    public void run() {
                        OnEventAgent.onKVEventEnd(context, str, "");
                    }
                });
            }
        } catch (Exception e) {
            LogUtil.e("NearMeStatistics", e);
        }
    }

    public static void onPause(Context context) {
        try {
            LogUtil.d("NearMeStatistics", "onPause...");
            sPageVisitAgent.onPause(context);
        } catch (Exception e) {
            LogUtil.e("NearMeStatistics", e);
        }
    }

    public static void onResume(Context context) {
        try {
            LogUtil.d("NearMeStatistics", "onResume...");
            sPageVisitAgent.onResume(context);
        } catch (Exception e) {
            LogUtil.e("NearMeStatistics", e);
        }
    }

    public static void onError(Context context) {
        try {
            LogUtil.d("NearMeStatistics", "onError...");
            new StatisticsExceptionHandler(context).setStatisticsExceptionHandler();
        } catch (Exception e) {
            LogUtil.e("NearMeStatistics", e);
        }
    }

    public static void onDebug(boolean z) {
        try {
            LogUtil.setDebugs(z);
            LogUtil.d("NearMeStatistics", "onDebug (no context) sdk and dcs isDebug:" + z);
        } catch (Exception e) {
            LogUtil.e("NearMeStatistics", e);
        }
    }

    public static void onDebug(final Context context, final boolean z) {
        try {
            LogUtil.setDebugs(z);
            LogUtil.d("NearMeStatistics", "packageName:" + context.getPackageName() + ",isDebug:" + z + ",isDebugMode:" + LogUtil.isDebugMode);
            if (LogUtil.isDebugMode) {
                sSingleThreadExecutor.execute(new Runnable() { // from class: com.oppo.statistics.NearMeStatistics.15
                    @Override // java.lang.Runnable
                    public void run() {
                        DebugAgent.setDebug(context, z);
                    }
                });
            }
        } catch (Exception e) {
            LogUtil.e("NearMeStatistics", e);
        }
    }

    private static boolean formatCheck(String str, String str2, int i) {
        if (str == null) {
            LogUtil.e("NearMeStatistics", "EventID is null!");
            return false;
        }
        if (!EVENTID_PATTERN.matcher(str).find()) {
            LogUtil.e("NearMeStatistics", "EventID format error!");
            return false;
        }
        if (str2 == null) {
            LogUtil.e("NearMeStatistics", "EventTag format error!");
            return false;
        }
        if (i <= 10000 && i >= 1) {
            return true;
        }
        LogUtil.e("NearMeStatistics", "EventCount format error!");
        return false;
    }
}
