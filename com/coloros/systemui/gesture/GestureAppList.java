package com.coloros.systemui.gesture;

import android.content.Context;
import com.coloros.common.util.LogUtil;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

/* JADX INFO: loaded from: classes2.dex */
public class GestureAppList {
    public static final String DISABLE_GESTRUE_ANIM = "Disable_Gesture_Anim";
    public static final String DISABLE_GESTRUE_ANIM_KEY = "disbale_gesture_anim_list";
    private static final String TAG = "GestureAppList";
    private static List<String> sDefaultDisableGestureAnimList = new ArrayList();
    private static List<String> sDisableGestureAnimList = new ArrayList();
    private static List<String> sDisableGestureAnimActivityList = new ArrayList();

    public static void init(Context context) {
        sDefaultDisableGestureAnimList.add("com.vlocker.locker");
        sDefaultDisableGestureAnimList.add("com.sohu.kuaizhan.z3185627042");
        sDisableGestureAnimActivityList.add("com.android.systemui.pip.phone.PipMenuActivity");
    }

    public static List<String> getDefaultDisableGestureAnimList() {
        return sDefaultDisableGestureAnimList;
    }

    public static void initDisableGestureAnimList(Context context) {
        List<String> listFromLocalRomUpdateFile = getListFromLocalRomUpdateFile(context, DISABLE_GESTRUE_ANIM_KEY);
        if (listFromLocalRomUpdateFile != null && !listFromLocalRomUpdateFile.isEmpty()) {
            sDisableGestureAnimList.clear();
            sDisableGestureAnimList.addAll(listFromLocalRomUpdateFile);
        } else if (sDisableGestureAnimList.isEmpty()) {
            sDisableGestureAnimList.addAll(sDefaultDisableGestureAnimList);
        }
    }

    public static void setDisableGestureAnimList(List<String> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        sDisableGestureAnimList.clear();
        sDisableGestureAnimList.addAll(list);
    }

    public static List<String> getDisableGestureAnimList() {
        return sDisableGestureAnimList;
    }

    public static List<String> getDisableGestureAnimActivityList() {
        return sDisableGestureAnimActivityList;
    }

    /* JADX WARN: Code duplicated, block: B:72:0x00d9 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r2v1, types: [java.lang.String] */
    /* JADX WARN: Type inference failed for: r2v2 */
    public static synchronized List<String> getListFromLocalRomUpdateFile(Context context, String str) {
        Throwable th;
        FileReader fileReader;
        Exception e;
        String str2;
        String str3;
        String str4;
        ArrayList arrayList = new ArrayList();
        if (!str.equals(DISABLE_GESTRUE_ANIM_KEY)) {
            return arrayList;
        }
        FileReader fileReader2 = "sys_systemui_quicksettingstile_blacklist.xml";
        File file = new File(context.getFilesDir(), "sys_systemui_quicksettingstile_blacklist.xml");
        if (!file.exists()) {
            return getDefaultDisableGestureAnimList();
        }
        try {
            try {
                try {
                    fileReader = new FileReader(file);
                    try {
                        XmlPullParser xmlPullParserNewPullParser = XmlPullParserFactory.newInstance().newPullParser();
                        xmlPullParserNewPullParser.setInput(fileReader);
                        for (int eventType = xmlPullParserNewPullParser.getEventType(); eventType != 1; eventType = xmlPullParserNewPullParser.next()) {
                            if (eventType != 0) {
                                if (eventType != 2) {
                                    if (eventType != 3) {
                                    }
                                } else if (xmlPullParserNewPullParser.getName().equals(DISABLE_GESTRUE_ANIM)) {
                                    xmlPullParserNewPullParser.next();
                                    String attributeValue = xmlPullParserNewPullParser.getAttributeValue(null, "value");
                                    LogUtil.internal(LogUtil.TAG_COMMON, TAG, "getListFromLocalRomupdateFile_value = " + attributeValue);
                                    if (attributeValue != null && !attributeValue.equals("")) {
                                        arrayList.add(attributeValue);
                                    }
                                }
                            }
                        }
                        try {
                            fileReader.close();
                        } catch (IOException e2) {
                            e = e2;
                            str2 = LogUtil.TAG_NAVBAR;
                            str3 = TAG;
                            str4 = "Got execption close permReader.";
                            LogUtil.trace(str2, str3, str4, e);
                        }
                    } catch (Exception e3) {
                        e = e3;
                        LogUtil.trace(LogUtil.TAG_NAVBAR, TAG, "Got execption parsing permissions.", e);
                        if (fileReader != null) {
                            try {
                                fileReader.close();
                            } catch (IOException e4) {
                                e = e4;
                                str2 = LogUtil.TAG_NAVBAR;
                                str3 = TAG;
                                str4 = "Got execption close permReader.";
                                LogUtil.trace(str2, str3, str4, e);
                            }
                        }
                    }
                } catch (Exception e5) {
                    fileReader = null;
                    e = e5;
                } catch (Throwable th2) {
                    fileReader2 = 0;
                    th = th2;
                    if (fileReader2 != 0) {
                        try {
                            fileReader2.close();
                        } catch (IOException e6) {
                            LogUtil.trace(LogUtil.TAG_NAVBAR, TAG, "Got execption close permReader.", e6);
                        }
                    }
                    throw th;
                }
                return arrayList;
            } catch (FileNotFoundException unused) {
                LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "Couldn't find or open alarm_filter_packages file " + file);
                return null;
            }
        } catch (Throwable th3) {
            th = th3;
            if (fileReader2 != 0) {
                fileReader2.close();
            }
            throw th;
        }
    }
}
