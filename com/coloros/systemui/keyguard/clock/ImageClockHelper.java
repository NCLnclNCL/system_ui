package com.coloros.systemui.keyguard.clock;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.widget.TextView;
import com.android.systemui.R;

/* JADX INFO: loaded from: classes2.dex */
public class ImageClockHelper {
    private static volatile ImageClockHelper sInstance;
    private Context mContext;
    private float mNumHeight;
    private int[] mNumIds;
    private float mNumVerticalPadding;

    public static ImageClockHelper getInstance(Context context) {
        if (sInstance == null) {
            synchronized (ImageClockHelper.class) {
                if (sInstance == null) {
                    sInstance = new ImageClockHelper(context.getApplicationContext());
                }
            }
        }
        return sInstance;
    }

    private ImageClockHelper(Context context) {
        this.mContext = context;
        Resources resources = this.mContext.getResources();
        this.mNumHeight = resources.getDimension(R.dimen.clock_time_text_height);
        this.mNumVerticalPadding = resources.getDimension(R.dimen.clock_time_img_vertical_padding);
        this.mNumIds = new int[]{R.drawable.keyguard_clock_num_0, R.drawable.keyguard_clock_num_1, R.drawable.keyguard_clock_num_2, R.drawable.keyguard_clock_num_3, R.drawable.keyguard_clock_num_4, R.drawable.keyguard_clock_num_5, R.drawable.keyguard_clock_num_6, R.drawable.keyguard_clock_num_7, R.drawable.keyguard_clock_num_8, R.drawable.keyguard_clock_num_9};
    }

    public void setTextImg(TextView textView, String str) {
        BitmapDrawable drawableByChar = str.length() > 0 ? getDrawableByChar(str.charAt(0)) : null;
        BitmapDrawable drawableByChar2 = str.length() > 1 ? getDrawableByChar(str.charAt(1)) : null;
        textView.setText((CharSequence) null);
        textView.setCompoundDrawables(drawableByChar, null, drawableByChar2, null);
    }

    public void setTextPoint(TextView textView) {
        BitmapDrawable bitmapDrawable = (BitmapDrawable) this.mContext.getResources().getDrawable(R.drawable.keyguard_clock_point);
        float f = this.mNumHeight - this.mNumVerticalPadding;
        bitmapDrawable.setBounds(0, 0, (int) (bitmapDrawable.getBitmap().getWidth() / (bitmapDrawable.getBitmap().getHeight() / f)), (int) f);
        textView.setText((CharSequence) null);
        textView.setBackground(bitmapDrawable);
    }

    private BitmapDrawable scale(Drawable drawable) {
        BitmapDrawable bitmapDrawable = (BitmapDrawable) drawable;
        float f = this.mNumHeight - this.mNumVerticalPadding;
        bitmapDrawable.setBounds(0, 0, (int) (bitmapDrawable.getBitmap().getWidth() / (bitmapDrawable.getBitmap().getHeight() / f)), (int) f);
        return bitmapDrawable;
    }

    private BitmapDrawable getDrawableByChar(char c) {
        if (c < '0' || c > '9') {
            return null;
        }
        return scale(this.mContext.getResources().getDrawable(this.mNumIds[c - '0']));
    }

    public void setNumHeight(float f) {
        this.mNumHeight = f;
    }
}
