package com.coloros.systemui.keyguard.statistic;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class DurableCounter {
    private static final String TAG = "DurableCounter";
    private Editor mEditor;
    private HashMap<String, Integer> mRecords = new HashMap<>();

    public DurableCounter(Context context, String str) {
        this.mEditor = new Editor(context, str);
        this.mEditor.fill(this.mRecords);
    }

    public void count(String str) {
        synchronized (this.mRecords) {
            countLocked(str, 1);
        }
    }

    public void count(String str, int i) {
        synchronized (this.mRecords) {
            countLocked(str, i);
        }
    }

    private void countLocked(String str, int i) {
        if (this.mRecords.get(str) == null) {
            this.mRecords.put(str, Integer.valueOf(i));
            return;
        }
        int iIntValue = this.mRecords.get(str).intValue() + i;
        if (iIntValue > 2147483647L) {
            Log.w(TAG, "countLocked, the value is out of range of Integer!");
            this.mRecords.put(str, Integer.MAX_VALUE);
        } else {
            this.mRecords.put(str, Integer.valueOf(iIntValue));
        }
    }

    public int getCount(String str) {
        int iIntValue;
        synchronized (this.mRecords) {
            iIntValue = this.mRecords.get(str).intValue();
        }
        return iIntValue;
    }

    public void save() {
        synchronized (this.mRecords) {
            saveLocked();
        }
    }

    private void saveLocked() {
        this.mEditor.commit(this.mRecords);
    }

    public void clear() {
        synchronized (this.mRecords) {
            clearLocked();
        }
    }

    private void clearLocked() {
        this.mRecords.clear();
        this.mEditor.clear();
    }

    public List<String> getRecordsList() {
        List<String> recordsListLocked;
        synchronized (this.mRecords) {
            recordsListLocked = getRecordsListLocked();
        }
        return recordsListLocked;
    }

    private List<String> getRecordsListLocked() {
        ArrayList arrayList = new ArrayList();
        if (!this.mRecords.isEmpty()) {
            for (Map.Entry<String, Integer> entry : this.mRecords.entrySet()) {
                arrayList.add(entry.getKey());
                arrayList.add(entry.getValue().toString());
            }
        }
        return arrayList;
    }

    private static class Editor {
        private Context mContext;
        private String mFileName = "durable_counter";

        public Editor(Context context, String str) throws IllegalArgumentException {
            if (context == null) {
                throw new IllegalArgumentException();
            }
            this.mContext = context;
            if (str != null) {
                this.mFileName += "_" + str;
            }
        }

        public void fill(HashMap<String, Integer> map) {
            Map<String, ?> all = this.mContext.getSharedPreferences(this.mFileName, 0).getAll();
            if (all != null) {
                map.clear();
                for (String str : all.keySet()) {
                    if (all.get(str) instanceof Integer) {
                        map.put(str, (Integer) all.get(str));
                    }
                }
            }
        }

        public void clear() {
            SharedPreferences.Editor editorEdit = this.mContext.getSharedPreferences(this.mFileName, 0).edit();
            editorEdit.clear();
            editorEdit.commit();
        }

        public void commit(HashMap<String, Integer> map) {
            SharedPreferences.Editor editorEdit = this.mContext.getSharedPreferences(this.mFileName, 0).edit();
            if (map != null) {
                if (!map.isEmpty()) {
                    for (Map.Entry<String, Integer> entry : map.entrySet()) {
                        editorEdit.putInt(entry.getKey(), entry.getValue().intValue());
                        editorEdit.commit();
                    }
                    return;
                }
                editorEdit.clear();
                editorEdit.commit();
            }
        }
    }
}
