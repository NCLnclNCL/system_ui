package com.coloros.systemui.aod.aodclock.util;

import android.content.Context;
import android.database.Cursor;
import android.text.TextUtils;
import android.util.Xml;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.Util;
import com.coloros.systemui.aod.aodclock.constant.AodConstants;
import com.coloros.systemui.aod.aodclock.constant.AodData;
import java.io.IOException;
import java.io.StringReader;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

/* JADX INFO: loaded from: classes2.dex */
public class AodUpdateUtils {
    private static final String TAG = "AodUpdateUtils";

    public static void downloadAodDataFromFile(Context context, String str) {
        parserUsageTipsXmlAndSave(context, queryDataFromUpdateProvider(context, str));
    }

    /* JADX WARN: Code duplicated, block: B:23:0x006c  */
    private static String queryDataFromUpdateProvider(Context context, String str) throws Throwable {
        Cursor cursorQuery;
        String string = null;
        try {
            cursorQuery = context.getContentResolver().query(Util.ROM_UPDATE_CONTENT_URI, new String[]{Util.COLUMN_NAME_XML}, "filtername=\"" + str + "\"", null, null);
            if (cursorQuery != null) {
                try {
                    try {
                        if (cursorQuery.getCount() > 0) {
                            int columnIndex = cursorQuery.getColumnIndex(Util.COLUMN_NAME_XML);
                            cursorQuery.moveToNext();
                            string = cursorQuery.getString(columnIndex);
                        }
                    } catch (Throwable th) {
                        th = th;
                        if (cursorQuery != null) {
                            cursorQuery.close();
                        }
                        throw th;
                    }
                } catch (Exception e) {
                    e = e;
                    LogUtil.normal(LogUtil.TAG_AOD, TAG, "queryDataFromUpdateProvider: e=" + e);
                    if (cursorQuery != null) {
                    }
                    return string;
                }
            }
            if (cursorQuery != null) {
                cursorQuery.close();
            }
        } catch (Exception e2) {
            e = e2;
            cursorQuery = null;
        } catch (Throwable th2) {
            th = th2;
            cursorQuery = null;
            if (cursorQuery != null) {
                cursorQuery.close();
            }
            throw th;
        }
        return string;
    }

    private static void parserUsageTipsXmlAndSave(Context context, String str) {
        if (TextUtils.isEmpty(str)) {
            return;
        }
        int i = 6;
        int i2 = 5;
        int i3 = 30;
        int i4 = 4;
        float f = 0.7f;
        try {
            XmlPullParser xmlPullParserNewPullParser = Xml.newPullParser();
            xmlPullParserNewPullParser.setInput(new StringReader(str));
            for (int eventType = xmlPullParserNewPullParser.getEventType(); eventType != 1; eventType = xmlPullParserNewPullParser.next()) {
                String name = xmlPullParserNewPullParser.getName();
                if (eventType != 0 && eventType == 2) {
                    if (AodConstants.AOD_AREA_ORDER_SETTING.equals(name)) {
                        i = Integer.parseInt(xmlPullParserNewPullParser.nextText());
                    } else if (AodConstants.AOD_MINIMUM_HIDE_MINUTE_SETTING.equals(name)) {
                        i2 = Integer.parseInt(xmlPullParserNewPullParser.nextText());
                    } else if (AodConstants.AOD_RESET_UPDATE_TIMES_SETTING.equals(name)) {
                        i3 = Integer.parseInt(xmlPullParserNewPullParser.nextText());
                    } else if (AodConstants.AOD_DISPLAY_PERIOD_SETTING.equals(name)) {
                        i4 = Integer.parseInt(xmlPullParserNewPullParser.nextText());
                    } else if (AodConstants.AOD_AOD_CLOCK_ALPHA_SETTING.equals(name)) {
                        f = Float.parseFloat(xmlPullParserNewPullParser.nextText());
                    }
                }
            }
        } catch (IOException | XmlPullParserException e) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "IOException:" + e.getMessage());
        }
        int i5 = i;
        int i6 = i2;
        int i7 = i3;
        int i8 = i4;
        float f2 = f;
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "parserUsageTipsXmlAndSave: default_area_order " + i5 + " minimum_hide_minute " + i6 + " reset_update_times " + i7 + " displayPeriodSetting " + i8 + " aodClockAlpha " + f2);
        AodData.getInstance(context).saveAodPreventData(i5, i6, i7, i8, f2);
    }
}
