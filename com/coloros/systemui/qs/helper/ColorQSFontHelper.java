package com.coloros.systemui.qs.helper;

import android.annotation.SuppressLint;
import android.content.Context;
import com.android.systemui.R;
import com.coloros.common.util.LogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class ColorQSFontHelper {
    private static final float STANDARD_DEFAULT_FONT_SIZE = 12.0f;
    private static final String TAG = "ColorQSFontHelper";

    @SuppressLint({"StaticFieldLeak"})
    private static volatile ColorQSFontHelper sInstance;
    private Context mContext;
    private float mFontScale;
    private float[] mFontScaleSizes = getFontScaleSize();

    public static ColorQSFontHelper getInstance(Context context) {
        if (sInstance == null) {
            synchronized (ColorQSFontHelper.class) {
                if (sInstance == null) {
                    sInstance = new ColorQSFontHelper(context);
                }
            }
        }
        return sInstance;
    }

    private ColorQSFontHelper(Context context) {
        this.mContext = context.getApplicationContext();
        this.mFontScale = this.mContext.getResources().getConfiguration().fontScale;
    }

    public float getAdapterTextSizeSp(int i) {
        int iFontScaleToArrayIndex = fontScaleToArrayIndex(this.mFontScale, this.mFontScaleSizes);
        int[] desiredFontSize = getDesiredFontSize(i);
        float f = (desiredFontSize == null || desiredFontSize.length <= iFontScaleToArrayIndex) ? STANDARD_DEFAULT_FONT_SIZE : desiredFontSize[iFontScaleToArrayIndex];
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "type: " + i + " fontScale: " + this.mFontScale + " fontSize: " + f + " displayFontSize: " + (this.mFontScale * f));
        return f;
    }

    public void setFontScale(float f) {
        this.mFontScale = f;
    }

    private int[] getDesiredFontSize(int i) {
        int[] iArr = new int[5];
        if (i == 0) {
            return this.mContext.getResources().getIntArray(R.array.qs_footer_date);
        }
        if (i == 1) {
            return this.mContext.getResources().getIntArray(R.array.qs_footer_carrier);
        }
        if (i == 2) {
            return this.mContext.getResources().getIntArray(R.array.qs_color_clock_size);
        }
        if (i == 3) {
            return this.mContext.getResources().getIntArray(R.array.qs_color_weather_size);
        }
        if (i == 4) {
            return this.mContext.getResources().getIntArray(R.array.qs_color_security_size);
        }
        return this.mContext.getResources().getIntArray(R.array.qs_default);
    }

    private int fontScaleToArrayIndex(float f, float[] fArr) {
        int i = 0;
        float fAbs = Math.abs(fArr[0] - f);
        for (int i2 = 1; i2 < fArr.length; i2++) {
            float fAbs2 = Math.abs(fArr[i2] - f);
            if (fAbs2 <= fAbs) {
                i = i2;
                fAbs = fAbs2;
            }
        }
        return i;
    }

    private float[] getFontScaleSize() {
        String[] stringArray = this.mContext.getResources().getStringArray(R.array.font_size_entry);
        if (stringArray.length <= 0) {
            return null;
        }
        float[] fArr = new float[stringArray.length];
        for (int i = 0; i != stringArray.length; i++) {
            try {
                fArr[i] = Float.parseFloat(stringArray[i]);
            } catch (Exception unused) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "parse font size float exception");
            }
        }
        return fArr;
    }

    public class TextType {
        public static final int QS_COLOR_CLOCK_SIZE = 2;
        public static final int QS_COLOR_SECURITY_SIZE = 4;
        public static final int QS_COLOR_WEATHER_SIZE = 3;
        public static final int QS_FOOTER_CARRIER = 1;
        public static final int QS_FOOTER_DATE = 0;

        public TextType() {
        }
    }
}
