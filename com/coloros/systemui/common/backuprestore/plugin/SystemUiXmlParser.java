package com.coloros.systemui.common.backuprestore.plugin;

import android.content.Context;
import android.text.TextUtils;
import android.util.ArraySet;
import com.coloros.common.util.LogUtil;
import java.io.StringReader;
import java.util.HashMap;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

/* JADX INFO: loaded from: classes2.dex */
public class SystemUiXmlParser {
    private static final String TAG = "SystemUiXmlParser";
    private HashMap<String, String> mList = new HashMap<>();

    public void parse(String str, Context context) {
        try {
            if (TextUtils.isEmpty(str)) {
                return;
            }
            ArraySet<String> allKeys = BackupRestoreProxyManager.getInstance().getAllKeys();
            XmlPullParser xmlPullParserNewPullParser = XmlPullParserFactory.newInstance().newPullParser();
            xmlPullParserNewPullParser.setInput(new StringReader(str));
            for (int eventType = xmlPullParserNewPullParser.getEventType(); eventType != 1; eventType = xmlPullParserNewPullParser.next()) {
                if (eventType != 0 && eventType == 2 && SystemUiXmlComposer.CONTROL_CENTER_TAG.equals(xmlPullParserNewPullParser.getName())) {
                    int attributeCount = xmlPullParserNewPullParser.getAttributeCount();
                    for (int i = 0; i < attributeCount; i++) {
                        String attributeName = xmlPullParserNewPullParser.getAttributeName(i);
                        String attributeValue = xmlPullParserNewPullParser.getAttributeValue(i);
                        if (allKeys.contains(attributeName)) {
                            this.mList.put(attributeName, attributeValue);
                        }
                    }
                }
            }
        } catch (Exception e) {
            LogUtil.trace(LogUtil.TAG_BACKUPRESTORE, TAG, "Error:", e);
        }
    }

    public int getItemCount() {
        HashMap<String, String> map = this.mList;
        if (map != null) {
            return map.size();
        }
        return -1;
    }

    public void restore(Context context) {
        BackupRestoreProxyManager.getInstance().handleRestore(context, this.mList);
    }
}
