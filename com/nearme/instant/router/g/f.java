package com.nearme.instant.router.g;

import android.database.Cursor;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class f {
    public static Map<String, Object> a(Cursor cursor) {
        if (cursor == null) {
            return null;
        }
        try {
            if (cursor.isClosed()) {
                return null;
            }
            return b(cursor);
        } catch (Throwable th) {
            th.printStackTrace();
            try {
                return null;
            } catch (Throwable th2) {
                return null;
            }
        } finally {
            try {
                cursor.close();
            } catch (Throwable th3) {
                th3.printStackTrace();
            }
        }
    }

    private static Map<String, Object> b(Cursor cursor) throws Throwable {
        HashMap map = new HashMap();
        if (cursor != null && cursor.getCount() > 0 && cursor.moveToFirst()) {
            do {
                map.putAll(c(cursor));
            } while (cursor.moveToNext());
        }
        return map;
    }

    private static Map<String, Object> c(Cursor cursor) {
        Object objValueOf;
        HashMap map = new HashMap();
        for (String str : cursor.getColumnNames()) {
            int columnIndex = cursor.getColumnIndex(str);
            int type = cursor.getType(columnIndex);
            if (type != 0) {
                if (type == 1) {
                    objValueOf = Long.valueOf(cursor.getLong(columnIndex));
                } else if (type == 2) {
                    objValueOf = Double.valueOf(cursor.getDouble(columnIndex));
                } else if (type == 3) {
                    objValueOf = cursor.getString(columnIndex);
                } else if (type == 4) {
                    objValueOf = cursor.getBlob(columnIndex);
                }
                map.put(str, objValueOf);
            }
        }
        return map;
    }
}
