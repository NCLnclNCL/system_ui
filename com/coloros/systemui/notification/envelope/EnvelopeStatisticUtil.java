package com.coloros.systemui.notification.envelope;

import android.content.Context;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.helper.EnvelopeHelper;
import com.oppo.statistics.NearMeStatistics;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class EnvelopeStatisticUtil {
    private static final String AUTO_OPEN_STATUS = "auto_open_status";
    private static final String CLICK_BY_HEAD_UP = "click_by_head_up";
    private static final String CLICK_BY_NOTIFICATION_BAR = "click_by_notification_bar";
    private static final String CLICK_BY_OTHER_WAY = "click_by_other_way";
    private static final String ENVELOPE_OPTION = "envelope_option";
    private static final String EVENT_ID_ENVELOPE_SETTINGS_STATUS = "envelope_settings_status";
    private static final String EVENT_ID_RECEIVE_ENVELOPE_WITHOUT_AUTO_OPEN = "receive_envelope_without_auto_open";
    private static final String EVENT_ID_RECEIVE_ENVELOPE_WITH_AUTO_OPEN = "receive_envelope_with_auto_open";
    private static final String FAILED_REASON = "failed_reason";
    private static final String KEY_ENVELOPE_CLICK_FROM = "envelope_click_from";
    private static final String KEY_ENVELOPE_SOUND_ENABLE = "envelope_sound_enable";
    private static final String LOG_TAG = "20082";
    private static final String OPTION_STATUS = "option_status";
    private static final String TAG = "EnvelopeStatisticUtil";

    public static void collectEnvelopeStatusChanged(Context context, String str, int i) {
        HashMap map = new HashMap();
        map.put(ENVELOPE_OPTION, str);
        map.put(OPTION_STATUS, String.valueOf(i));
        if (LogUtil.sNormal) {
            for (Map.Entry entry : map.entrySet()) {
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "key =" + ((String) entry.getKey()) + " value = " + ((String) entry.getValue()));
            }
        }
        NearMeStatistics.onCommon(context, "20082", EVENT_ID_ENVELOPE_SETTINGS_STATUS, map);
    }

    public static void collectEnvelopeClick(Context context, int i) {
        EnvelopeHelper envelopeHelper = (EnvelopeHelper) NotificationCenterManager.getInstance().getHelper(EnvelopeHelper.class);
        if (envelopeHelper.getAutoOpenStatus() == 1) {
            return;
        }
        HashMap map = new HashMap();
        if (i != 1) {
            if ((i == 8 || i == 9) && envelopeHelper.isClickHeadUp()) {
                map.put(KEY_ENVELOPE_CLICK_FROM, CLICK_BY_HEAD_UP);
            } else {
                map.put(KEY_ENVELOPE_CLICK_FROM, CLICK_BY_OTHER_WAY);
            }
        } else {
            map.put(KEY_ENVELOPE_CLICK_FROM, CLICK_BY_NOTIFICATION_BAR);
        }
        map.put(KEY_ENVELOPE_SOUND_ENABLE, String.valueOf(envelopeHelper.getSoundStatus()));
        if (LogUtil.sNormal) {
            for (Map.Entry entry : map.entrySet()) {
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "key =" + ((String) entry.getKey()) + " value = " + ((String) entry.getValue()));
            }
        }
        NearMeStatistics.onCommon(context, "20082", EVENT_ID_RECEIVE_ENVELOPE_WITHOUT_AUTO_OPEN, map);
    }

    public static void collectEnvelopeAutoOpen(Context context, int i, String str) {
        EnvelopeHelper envelopeHelper = (EnvelopeHelper) NotificationCenterManager.getInstance().getHelper(EnvelopeHelper.class);
        if (envelopeHelper.getAutoOpenStatus() == 0) {
            return;
        }
        HashMap map = new HashMap();
        map.put(AUTO_OPEN_STATUS, String.valueOf(i));
        if (i != 1) {
            map.put(FAILED_REASON, str);
        }
        map.put(KEY_ENVELOPE_SOUND_ENABLE, String.valueOf(envelopeHelper.getSoundStatus()));
        if (LogUtil.sNormal) {
            for (Map.Entry entry : map.entrySet()) {
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "key =" + ((String) entry.getKey()) + " value = " + ((String) entry.getValue()));
            }
        }
        NearMeStatistics.onCommon(context, "20082", EVENT_ID_RECEIVE_ENVELOPE_WITH_AUTO_OPEN, map);
    }
}
