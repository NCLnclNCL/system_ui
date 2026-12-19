package com.oppo.statistics.agent;

import android.content.Context;
import com.oppo.statistics.data.PeriodDataBean;
import com.oppo.statistics.data.SettingKeyBean;
import com.oppo.statistics.data.SettingKeyDataBean;
import com.oppo.statistics.record.RecordHandler;
import com.oppo.statistics.util.LogUtil;
import java.util.List;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class StaticPeriodDataRecord extends BaseAgent {
    public static void updateData(Context context, String str, String str2, Map<String, String> map) {
        RecordHandler.addTask(context, new PeriodDataBean(str, str2, map2JsonObject(map).toString()));
    }

    public static void updateSettingKey(Context context, String str, String str2, Map<String, String> map) {
        RecordHandler.addTask(context, new SettingKeyDataBean(str, str2, map2JsonObject(map).toString()));
    }

    public static void updateSettingKeyList(Context context, String str, String str2, List<SettingKeyBean> list) {
        RecordHandler.addTask(context, new SettingKeyDataBean(str, str2, list2JsonObject(list).toString()));
    }

    public static JSONArray list2JsonObject(List<SettingKeyBean> list) {
        JSONArray jSONArray = new JSONArray();
        if (list != null && !list.isEmpty()) {
            try {
                for (SettingKeyBean settingKeyBean : list) {
                    if (settingKeyBean != null) {
                        JSONObject jSONObject = new JSONObject();
                        jSONObject.put(SettingKeyBean.SETTING_KEY, settingKeyBean.getSettingKey());
                        jSONObject.put(SettingKeyBean.HTTP_POST_KEY, settingKeyBean.getHttpPostKey());
                        jSONObject.put(SettingKeyBean.METHOD_NAME, settingKeyBean.getMethodName());
                        jSONObject.put(SettingKeyBean.DEFAULE_VALUE, settingKeyBean.getDefaultValue());
                        jSONArray.put(jSONObject);
                    }
                }
            } catch (Exception e) {
                LogUtil.e("NearMeStatistics", e);
            }
        }
        return jSONArray;
    }
}
