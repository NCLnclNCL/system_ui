package com.coloros.systemui.notification.usb;

import android.content.Context;
import com.oppo.statistics.NearMeStatistics;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class UsbStatistics {
    private static final boolean ENABLE_STATISTIC = true;
    private static final String EVENT_USB_INSERT_EVENT = "usb_insert_event";
    private static final String EVENT_USB_NOTIFICAITON_CLICK = "usb_notification_click_event";
    private static final String LOG_TAG = "20082005";
    private static final String TAG = "UsbStatistics";
    private static final String USB_ID = "usbselect";
    private static final String USB_SELECT_AFTER = "usb_select_after";
    private static final String USB_SELECT_BEFORE = "usb_select_before";
    private static volatile UsbStatistics sInstance;

    private UsbStatistics() {
    }

    public static UsbStatistics getInstance() {
        if (sInstance == null) {
            synchronized (UsbStatistics.class) {
                if (sInstance == null) {
                    sInstance = new UsbStatistics();
                }
            }
        }
        return sInstance;
    }

    public void collectUsbInsertStatistic(Context context, int i) {
        HashMap map = new HashMap();
        map.put(USB_ID, Integer.toString(i));
        NearMeStatistics.onCommon(context, "20082005", EVENT_USB_INSERT_EVENT, (Map<String, String>) map, false);
    }

    public void collectUsbNotificationClickStatistic(Context context, int i, int i2) {
        HashMap map = new HashMap();
        map.put(USB_SELECT_BEFORE, Integer.toString(i));
        map.put(USB_SELECT_AFTER, Integer.toString(i2));
        NearMeStatistics.onCommon(context, "20082005", EVENT_USB_NOTIFICAITON_CLICK, (Map<String, String>) map, false);
    }
}
