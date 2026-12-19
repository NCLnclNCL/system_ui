package com.color.commons.text;

import android.content.Context;
import android.util.Log;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

/* JADX INFO: loaded from: classes2.dex */
public class SensitiveWordInit {
    private static final String TAG = "SensitiveWordInit";
    Context mContext;
    ArrayList<String> mInterdictoryWords;
    public Map mSensitiveWordMap;

    public SensitiveWordInit(Context context) {
        this.mInterdictoryWords = null;
        this.mContext = null;
        this.mContext = context;
        this.mInterdictoryWords = SensitiveWordsUpdate.initialize(context);
    }

    public Map initKeyWord() {
        try {
            addSensitiveWordToHashMap(readSensitiveWord());
        } catch (Exception unused) {
        }
        return this.mSensitiveWordMap;
    }

    private void addSensitiveWordToHashMap(Set<String> set) {
        Map map;
        this.mSensitiveWordMap = new HashMap(set.size());
        for (String str : set) {
            Map map2 = this.mSensitiveWordMap;
            for (int i = 0; i < str.length(); i++) {
                char cCharAt = str.charAt(i);
                Object obj = map2.get(Character.valueOf(cCharAt));
                if (obj != null) {
                    map = (Map) obj;
                } else {
                    map = new HashMap();
                    map.put("isEnd", "0");
                    map2.put(Character.valueOf(cCharAt), map);
                }
                map2 = map;
                if (i == str.length() - 1) {
                    map2.put("isEnd", "1");
                }
            }
        }
    }

    private Set<String> readSensitiveWord() throws Exception {
        HashSet hashSet = new HashSet();
        try {
            Iterator<String> it = this.mInterdictoryWords.iterator();
            while (it.hasNext()) {
                hashSet.add(it.next());
            }
        } catch (Exception unused) {
            Log.e(TAG, "Add interdictory_words error!");
        }
        return hashSet;
    }
}
