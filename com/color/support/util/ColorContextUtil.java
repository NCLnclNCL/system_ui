package com.color.support.util;

import android.app.Activity;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.content.res.TypedArray;
import android.util.TypedValue;
import android.view.ContextThemeWrapper;
import color.support.v7.appcompat.R;

/* JADX INFO: loaded from: classes2.dex */
public class ColorContextUtil {
    private static final String METADATA_STYLE_TITLE = "color.support.options";
    private static final String METADATA_STYLE_VALUE = "true";
    private static final String TAG = "ColorContextUtil";
    private Context mContext;

    public ColorContextUtil(Context context) {
        this.mContext = null;
        if (this.mContext == null) {
            this.mContext = context;
        }
    }

    public void setContext(Context context) {
        if (context != null) {
            this.mContext = context;
        }
    }

    public boolean isOppoStyle() {
        return isOppoStyle(this.mContext);
    }

    public static boolean isOppoStyle(Context context) {
        if (context == null) {
            return false;
        }
        TypedArray typedArrayObtainStyledAttributes = context.getTheme().obtainStyledAttributes(R.styleable.OppoTheme);
        boolean z = typedArrayObtainStyledAttributes.getBoolean(R.styleable.OppoTheme_isOppoTheme, false);
        typedArrayObtainStyledAttributes.recycle();
        return z;
    }

    public static Context getOppoThemeContext(Context context) {
        return isOppoStyle(context) ? context : new ContextThemeWrapper(context, R.style.Theme_ColorSupport);
    }

    public static int getResId(Context context, int i) {
        TypedValue typedValue = new TypedValue();
        context.getResources().getValue(i, typedValue, true);
        return typedValue.resourceId;
    }

    public static boolean isColorStyle(Context context) {
        try {
            if (context instanceof Activity) {
                ActivityInfo activityInfo = context.getPackageManager().getActivityInfo(((Activity) context).getComponentName(), 128);
                if (activityInfo.metaData != null && METADATA_STYLE_VALUE.equals(activityInfo.metaData.getString(METADATA_STYLE_TITLE))) {
                    return true;
                }
            }
        } catch (Exception e) {
            ColorLog.e(TAG, e.toString());
        }
        return isOppoStyle(context);
    }

    public static int getAttrColor(Context context, int i) {
        return getAttrColor(context, i, 0);
    }

    public static int getAttrColor(Context context, int i, int i2) {
        TypedArray typedArrayObtainStyledAttributes = context.getTheme().obtainStyledAttributes(new int[]{i});
        int color2 = typedArrayObtainStyledAttributes.getColor(0, i2);
        typedArrayObtainStyledAttributes.recycle();
        return color2;
    }
}
