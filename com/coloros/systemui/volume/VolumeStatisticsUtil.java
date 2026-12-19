package com.coloros.systemui.volume;

import android.content.Context;
import com.coloros.common.util.LogUtil;
import com.oppo.statistics.NearMeStatistics;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;

/* JADX INFO: loaded from: classes2.dex */
public class VolumeStatisticsUtil {
    private static final String LOG_TAG = "20120";
    private static final String TAG = "VolumeStatisticsUtil";
    private static final String VOLUME_BOOST_ID = "volume_boost_id";
    private static final String VOLUME_BOOST_KEY = "volume_boost_key";
    private static final String VOLUME_EVENT_ID = "volume_panel";
    private static final String VOLUME_KEY_STATUS = "volume_panel_switch_status";
    private static final String VOLUME_KEY_TYPE = "volume_key_type";

    public static void collectVolumeboostState(Context context, boolean z) {
        HashMap map = new HashMap();
        map.put(VOLUME_BOOST_KEY, z ? "1" : "0");
        NearMeStatistics.onCommon(context, "20120", VOLUME_BOOST_ID, (Map<String, String>) map, false);
    }

    public static void collectVolumePanelEvent(Context context, String str, String str2) {
        HashMap map = new HashMap();
        map.put(VOLUME_KEY_TYPE, str);
        map.put(VOLUME_KEY_STATUS, str2);
        NearMeStatistics.onCommon(context, "20120", VOLUME_EVENT_ID, (Map<String, String>) map, false);
        map.forEach(new BiConsumer() { // from class: com.coloros.systemui.volume.-$$Lambda$VolumeStatisticsUtil$wv5cCFl4eyZ85eBwYPaAqHeBVUA
            @Override // java.util.function.BiConsumer
            public final void accept(Object obj, Object obj2) {
                LogUtil.internal(LogUtil.TAG_VOLUME, VolumeStatisticsUtil.TAG, "key= " + ((String) obj) + " and value= " + ((String) obj2));
            }
        });
    }
}
