package com.color.commons.text;

import android.content.ContentResolver;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.text.TextUtils;
import android.util.Log;
import com.coloros.backup.sdk.v2.common.plugin.BRPluginConfig;
import com.coloros.common.util.Util;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlPullParserFactory;

/* JADX INFO: loaded from: classes2.dex */
public class SensitiveWordsUpdate {
    public static final String NOTE_SENSITIVE_WORDS = "per_note_sensitive_words";
    public static final String NOTE_SENSITIVE_WORDS_URI = "content://com.nearme.romupdate.provider.db/update_list";
    public static final String NOTE_SENSITIVE_WORDS_VERSION = "note_sensitive_words_version";
    public static final String SENSITIVE_WORDS = "sensitive_words";
    private static final String SEPARATOR = ";";
    private static final String TAG = "SensitiveWordsUpdate";
    private static int mVersion;

    /* JADX WARN: Code duplicated, block: B:12:0x004a  */
    public static ArrayList<String> initialize(Context context) {
        String string;
        int i;
        String defautWords;
        ArrayList<String> arrayList = new ArrayList<>();
        SharedPreferences sharedPreferences = context.getSharedPreferences(NOTE_SENSITIVE_WORDS, 0);
        int i2 = sharedPreferences.getInt(NOTE_SENSITIVE_WORDS_VERSION, 0);
        String[] strArr = {BRPluginConfig.VERSION, Util.COLUMN_NAME_XML};
        ContentResolver contentResolver = context.getContentResolver();
        Cursor cursorQuery = contentResolver.query(Uri.parse(NOTE_SENSITIVE_WORDS_URI), strArr, "filtername=\"per_note_sensitive_words\"", null, null);
        if (cursorQuery != null) {
            try {
                if (cursorQuery.moveToFirst()) {
                    string = cursorQuery.getString(1);
                    i = cursorQuery.getInt(0);
                } else {
                    i = i2;
                    string = null;
                }
            } catch (Throwable th) {
                if (cursorQuery != null) {
                    cursorQuery.close();
                }
                throw th;
            }
        } else {
            i = i2;
            string = null;
        }
        if (cursorQuery != null) {
            cursorQuery.close();
        }
        StringBuilder sb = new StringBuilder();
        sb.append("initialize xml !=null ");
        sb.append(string != null);
        sb.append(",xmlVersion = ");
        sb.append(i);
        sb.append(",localVersion = ");
        sb.append(i2);
        Log.d(TAG, sb.toString());
        if (string != null && (i2 < i || (i2 == i && i == 0))) {
            try {
                saveXmlVersion(sharedPreferences, i);
                arrayList = parserXml(string, null);
                saveWords(sharedPreferences, arrayList, contentResolver);
            } catch (IOException | Exception unused) {
            } catch (XmlPullParserException unused2) {
                Log.e(TAG, "initialize ERROR.");
            }
        } else {
            arrayList = getWords(context);
        }
        if ((arrayList != null && arrayList.size() != 0) || (defautWords = getDefautWords(context)) == null) {
            return arrayList;
        }
        ArrayList<String> arrayList2 = parserText(defautWords);
        saveXmlVersion(sharedPreferences, mVersion);
        saveWords(sharedPreferences, arrayList2, contentResolver);
        return arrayList2;
    }

    private static void saveXmlVersion(SharedPreferences sharedPreferences, int i) {
        SharedPreferences.Editor editorEdit = sharedPreferences.edit();
        editorEdit.putInt(NOTE_SENSITIVE_WORDS_VERSION, i);
        editorEdit.apply();
    }

    private static void saveWords(SharedPreferences sharedPreferences, ArrayList<String> arrayList, ContentResolver contentResolver) {
        SharedPreferences.Editor editorEdit = sharedPreferences.edit();
        StringBuilder sb = new StringBuilder();
        Iterator<String> it = arrayList.iterator();
        while (it.hasNext()) {
            sb.append(it.next());
            sb.append(";");
        }
        editorEdit.putString(SENSITIVE_WORDS, sb.toString());
        editorEdit.apply();
    }

    private static ArrayList<String> getWords(Context context) {
        String string = context.getSharedPreferences(NOTE_SENSITIVE_WORDS, 0).getString(SENSITIVE_WORDS, null);
        ArrayList<String> arrayList = new ArrayList<>();
        if (!TextUtils.isEmpty(string)) {
            arrayList.addAll(Arrays.asList(string.split(";")));
        }
        Log.d(TAG, "getWords from SharedPreferences. ");
        return arrayList;
    }

    private static ArrayList<String> parserText(String str) {
        ArrayList<String> arrayList = new ArrayList<>();
        arrayList.addAll(Arrays.asList(str.split(";")));
        return arrayList;
    }

    private static ArrayList<String> parserXml(String str, InputStream inputStream) throws XmlPullParserException, IOException {
        ArrayList<String> arrayList = new ArrayList<>();
        XmlPullParser xmlPullParserNewPullParser = XmlPullParserFactory.newInstance().newPullParser();
        if (!TextUtils.isEmpty(str)) {
            xmlPullParserNewPullParser.setInput(new StringReader(str));
        } else if (inputStream != null) {
            xmlPullParserNewPullParser.setInput(inputStream, "UTF-8");
        }
        xmlPullParserNewPullParser.nextTag();
        for (int eventType = xmlPullParserNewPullParser.getEventType(); eventType != 1; eventType = xmlPullParserNewPullParser.next()) {
            if (2 == eventType) {
                String name = xmlPullParserNewPullParser.getName();
                if (BRPluginConfig.VERSION.equals(name)) {
                    mVersion = Integer.valueOf(xmlPullParserNewPullParser.nextText()).intValue();
                } else if ("s".equals(name)) {
                    arrayList.add(xmlPullParserNewPullParser.nextText());
                }
            }
        }
        return arrayList;
    }

    /* JADX WARN: Code duplicated, block: B:27:0x002d A[EXC_TOP_SPLITTER, PHI: r2
  0x002d: PHI (r2v3 java.io.InputStream) = (r2v1 java.io.InputStream), (r2v4 java.io.InputStream) binds: [B:15:0x004a, B:8:0x002b] A[DONT_GENERATE, DONT_INLINE], SYNTHETIC] */
    public static String getDefautWords(Context context) {
        String line = "";
        StringBuilder sb = new StringBuilder();
        InputStream resourceAsStream = null;
        try {
            try {
                resourceAsStream = context.getClass().getResourceAsStream("/resources/defaut_words.txt");
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(resourceAsStream));
                while (true) {
                    line = bufferedReader.readLine();
                    if (line == null) {
                        break;
                    }
                    sb.append(line);
                    sb.append(";");
                }
                if (resourceAsStream != null) {
                    try {
                        resourceAsStream.close();
                    } catch (IOException unused) {
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "getDefautWords = " + line, e);
                if (resourceAsStream != null) {
                    resourceAsStream.close();
                }
            }
            return sb.toString();
        } catch (Throwable th) {
            if (resourceAsStream != null) {
                try {
                    resourceAsStream.close();
                } catch (IOException unused2) {
                }
            }
            throw th;
        }
    }
}
