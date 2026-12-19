package com.coloros.systemui.keyguard.pluginer;

import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import java.lang.reflect.Field;
import java.util.HashMap;

/* JADX INFO: loaded from: classes2.dex */
public class ForeignPackage {
    private static final String TAG = "ForeignPackage";
    private Context mContext;
    private Context mForeignCtx;
    private String mPackageName;
    private HashMap<String, Typeface> mTypefaces = null;

    public ForeignPackage(Context context, String str) throws PackageManager.NameNotFoundException {
        this.mContext = context;
        this.mPackageName = str;
        this.mForeignCtx = context.createPackageContext(this.mPackageName, 3);
    }

    public boolean initForeignPackage() throws Exception {
        ClassLoader classLoader = this.mForeignCtx.getClassLoader();
        try {
            Field declaredField = ClassLoader.class.getDeclaredField("parent");
            declaredField.setAccessible(true);
            declaredField.set(classLoader, this.mContext.getClassLoader());
            return true;
        } catch (Exception e) {
            KgdLogUtil.wraning(TAG, "Exception = " + e.getMessage());
            return false;
        }
    }

    public Context getContext() {
        return this.mForeignCtx;
    }

    public String getPackagename() {
        return this.mPackageName;
    }

    public Typeface getTypefaceFromAsset(String str) {
        KgdLogUtil.normal(TAG, "getTypefaceFromAsset, path =" + str);
        if (this.mTypefaces == null) {
            this.mTypefaces = new HashMap<>();
        }
        Typeface typeface = this.mTypefaces.get(str);
        if (typeface != null) {
            return typeface;
        }
        Typeface typefaceCreateFromAsset = Typeface.createFromAsset(this.mForeignCtx.getAssets(), str);
        this.mTypefaces.put(str, typefaceCreateFromAsset);
        return typefaceCreateFromAsset;
    }

    public void clear() {
        HashMap<String, Typeface> map = this.mTypefaces;
        if (map != null) {
            map.clear();
            this.mTypefaces = null;
        }
    }
}
