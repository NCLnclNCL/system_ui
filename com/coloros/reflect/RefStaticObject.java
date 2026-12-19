package com.coloros.reflect;

import android.util.Log;
import java.lang.reflect.Field;

/* JADX INFO: loaded from: classes2.dex */
public class RefStaticObject<T> {
    private static final String TAG = "RefStaticObject";
    private Field mField;

    public RefStaticObject(Class<?> cls, Field field) throws NoSuchFieldException {
        this.mField = cls.getDeclaredField(field.getName());
        this.mField.setAccessible(true);
    }

    public Class<?> type() {
        return this.mField.getType();
    }

    public T get() {
        try {
            return (T) this.mField.get(null);
        } catch (Exception e) {
            Log.e(TAG, e.toString());
            return null;
        }
    }

    public T getWithException(Object obj) throws IllegalAccessException, IllegalArgumentException {
        return (T) this.mField.get(obj);
    }

    public void set(T t) {
        try {
            this.mField.set(null, t);
        } catch (Exception e) {
            Log.e(TAG, e.toString());
        }
    }
}
