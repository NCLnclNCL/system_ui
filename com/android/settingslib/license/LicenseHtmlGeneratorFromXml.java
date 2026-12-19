package com.android.settingslib.license;

import android.text.TextUtils;
import android.util.Log;
import android.util.Xml;
import androidx.annotation.VisibleForTesting;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

/* JADX INFO: loaded from: classes.dex */
class LicenseHtmlGeneratorFromXml {
    private static final String ATTR_CONTENT_ID = "contentId";
    private static final String HTML_HEAD_STRING = "<html><head>\n<style type=\"text/css\">\nbody { padding: 0; font-family: sans-serif; }\n.same-license { background-color: #eeeeee;\n                border-top: 20px solid white;\n                padding: 10px; }\n.label { font-weight: bold; }\n.file-list { margin-left: 1em; color: blue; }\n</style>\n</head><body topmargin=\"0\" leftmargin=\"0\" rightmargin=\"0\" bottommargin=\"0\">\n<div class=\"toc\">\n<ul>";
    private static final String HTML_MIDDLE_STRING = "</ul>\n</div><!-- table of contents -->\n<table cellpadding=\"0\" cellspacing=\"0\" border=\"0\">";
    private static final String HTML_REAR_STRING = "</table></body></html>";
    private static final String TAG = "LicenseGeneratorFromXml";
    private static final String TAG_FILE_CONTENT = "file-content";
    private static final String TAG_FILE_NAME = "file-name";
    private static final String TAG_ROOT = "licenses";
    private final List<File> mXmlFiles;
    private final Map<String, String> mFileNameToContentIdMap = new HashMap();
    private final Map<String, String> mContentIdToFileContentMap = new HashMap();

    static class ContentIdAndFileNames {
        final String mContentId;
        final List<String> mFileNameList = new ArrayList();

        ContentIdAndFileNames(String str) {
            this.mContentId = str;
        }
    }

    private LicenseHtmlGeneratorFromXml(List<File> list) {
        this.mXmlFiles = list;
    }

    public static boolean generateHtml(List<File> list, File file, String str) {
        return new LicenseHtmlGeneratorFromXml(list).generateHtml(file, str);
    }

    private boolean generateHtml(File file, String str) {
        PrintWriter printWriter;
        Iterator<File> it = this.mXmlFiles.iterator();
        while (it.hasNext()) {
            parse(it.next());
        }
        if (!this.mFileNameToContentIdMap.isEmpty() && !this.mContentIdToFileContentMap.isEmpty()) {
            try {
                printWriter = new PrintWriter(file);
                try {
                    generateHtml(this.mFileNameToContentIdMap, this.mContentIdToFileContentMap, printWriter, str);
                    printWriter.flush();
                    printWriter.close();
                    return true;
                } catch (FileNotFoundException | SecurityException e) {
                    e = e;
                    Log.e(TAG, "Failed to generate " + file, e);
                    if (printWriter != null) {
                        printWriter.close();
                    }
                    return false;
                }
            } catch (FileNotFoundException | SecurityException e2) {
                e = e2;
                printWriter = null;
            }
        }
        return false;
    }

    private void parse(File file) {
        InputStreamReader fileReader;
        if (file == null || !file.exists() || file.length() == 0) {
            return;
        }
        InputStreamReader inputStreamReader = null;
        try {
            if (file.getName().endsWith(".gz")) {
                fileReader = new InputStreamReader(new GZIPInputStream(new FileInputStream(file)));
            } else {
                fileReader = new FileReader(file);
            }
            inputStreamReader = fileReader;
            parse(inputStreamReader, this.mFileNameToContentIdMap, this.mContentIdToFileContentMap);
            inputStreamReader.close();
        } catch (IOException | XmlPullParserException e) {
            Log.e(TAG, "Failed to parse " + file, e);
            if (inputStreamReader != null) {
                try {
                    inputStreamReader.close();
                } catch (IOException unused) {
                    Log.w(TAG, "Failed to close " + file);
                }
            }
        }
    }

    @VisibleForTesting
    static void parse(InputStreamReader inputStreamReader, Map<String, String> map, Map<String, String> map2) throws XmlPullParserException, IOException {
        HashMap map3 = new HashMap();
        Map<? extends String, ? extends String> map4 = new HashMap<>();
        XmlPullParser xmlPullParserNewPullParser = Xml.newPullParser();
        xmlPullParserNewPullParser.setInput(inputStreamReader);
        xmlPullParserNewPullParser.nextTag();
        xmlPullParserNewPullParser.require(2, "", TAG_ROOT);
        for (int eventType = xmlPullParserNewPullParser.getEventType(); eventType != 1; eventType = xmlPullParserNewPullParser.next()) {
            if (eventType == 2) {
                if (TAG_FILE_NAME.equals(xmlPullParserNewPullParser.getName())) {
                    String attributeValue = xmlPullParserNewPullParser.getAttributeValue("", ATTR_CONTENT_ID);
                    if (!TextUtils.isEmpty(attributeValue)) {
                        String strTrim = readText(xmlPullParserNewPullParser).trim();
                        if (!TextUtils.isEmpty(strTrim)) {
                            map3.put(strTrim, attributeValue);
                        }
                    }
                } else if (TAG_FILE_CONTENT.equals(xmlPullParserNewPullParser.getName())) {
                    String attributeValue2 = xmlPullParserNewPullParser.getAttributeValue("", ATTR_CONTENT_ID);
                    if (!TextUtils.isEmpty(attributeValue2) && !map2.containsKey(attributeValue2) && !map4.containsKey(attributeValue2)) {
                        String text = readText(xmlPullParserNewPullParser);
                        if (!TextUtils.isEmpty(text)) {
                            map4.put(attributeValue2, text);
                        }
                    }
                }
            }
        }
        map.putAll(map3);
        map2.putAll(map4);
    }

    private static String readText(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException {
        StringBuffer stringBuffer = new StringBuffer();
        int next = xmlPullParser.next();
        while (next == 4) {
            stringBuffer.append(xmlPullParser.getText());
            next = xmlPullParser.next();
        }
        return stringBuffer.toString();
    }

    @VisibleForTesting
    static void generateHtml(Map<String, String> map, Map<String, String> map2, PrintWriter printWriter, String str) {
        ArrayList<String> arrayList = new ArrayList();
        arrayList.addAll(map.keySet());
        Collections.sort(arrayList);
        printWriter.println(HTML_HEAD_STRING);
        if (!TextUtils.isEmpty(str)) {
            printWriter.println(str);
        }
        HashMap map3 = new HashMap();
        ArrayList<ContentIdAndFileNames> arrayList2 = new ArrayList();
        int i = 0;
        for (String str2 : arrayList) {
            String str3 = map.get(str2);
            if (!map3.containsKey(str3)) {
                map3.put(str3, Integer.valueOf(i));
                arrayList2.add(new ContentIdAndFileNames(str3));
                i++;
            }
            int iIntValue = ((Integer) map3.get(str3)).intValue();
            ((ContentIdAndFileNames) arrayList2.get(iIntValue)).mFileNameList.add(str2);
            printWriter.format("<li><a href=\"#id%d\">%s</a></li>\n", Integer.valueOf(iIntValue), str2);
        }
        printWriter.println(HTML_MIDDLE_STRING);
        int i2 = 0;
        for (ContentIdAndFileNames contentIdAndFileNames : arrayList2) {
            printWriter.format("<tr id=\"id%d\"><td class=\"same-license\">\n", Integer.valueOf(i2));
            printWriter.println("<div class=\"label\">Notices for file(s):</div>");
            printWriter.println("<div class=\"file-list\">");
            Iterator<String> it = contentIdAndFileNames.mFileNameList.iterator();
            while (it.hasNext()) {
                printWriter.format("%s <br/>\n", it.next());
            }
            printWriter.println("</div><!-- file-list -->");
            printWriter.println("<pre class=\"license-text\">");
            printWriter.println(map2.get(contentIdAndFileNames.mContentId));
            printWriter.println("</pre><!-- license-text -->");
            printWriter.println("</td></tr><!-- same-license -->");
            i2++;
        }
        printWriter.println(HTML_REAR_STRING);
    }
}
