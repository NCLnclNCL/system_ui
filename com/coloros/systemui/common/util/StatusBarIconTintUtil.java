package com.coloros.systemui.common.util;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;
import android.widget.TextView;
import com.android.systemui.R;
import com.coloros.common.util.LogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class StatusBarIconTintUtil {
    public static final int STATUS_BAR_MODE_BLACK = 1;
    public static final int STATUS_BAR_MODE_WHITE = 0;
    private static final String TAG = "StatusBarIconTintUtil";
    private static int sStatusBarMode;

    public interface ImmerseStatusBar {
        void refreshStatusBarIcons();
    }

    public static int getTextColorId() {
        int i = sStatusBarMode;
        return (i != 0 && i == 1) ? R.color.immerse_status_bar_black : R.color.immerse_status_bar_white;
    }

    public static TextView applyTintTextView(Context context, TextView textView) {
        if (textView == null) {
            return null;
        }
        if (sStatusBarMode == 0) {
            textView.setTextColor(context.getColor(R.color.immerse_status_bar_white));
        } else {
            textView.setTextColor(context.getColor(R.color.immerse_status_bar_black));
        }
        return textView;
    }

    public static ImageView applyTintImageView(Context context, ImageView imageView) {
        if (imageView == null || context == null) {
            return null;
        }
        if (sStatusBarMode == 0) {
            imageView.setImageTintList(ColorStateList.valueOf(context.getColor(R.color.immerse_status_bar_white)));
        } else {
            imageView.setImageTintList(ColorStateList.valueOf(context.getColor(R.color.immerse_status_bar_black)));
        }
        imageView.postInvalidate();
        return imageView;
    }

    public static ImageView applyTintImageView(Context context, ImageView imageView, int i) {
        if (imageView == null || context == null) {
            return null;
        }
        if (i != 0) {
            imageView.setImageTintList(ColorStateList.valueOf(i));
            imageView.postInvalidate();
            return imageView;
        }
        if (sStatusBarMode == 0) {
            imageView.setImageTintList(ColorStateList.valueOf(context.getColor(R.color.immerse_status_bar_white)));
        } else {
            imageView.setImageTintList(ColorStateList.valueOf(context.getColor(R.color.immerse_status_bar_black)));
        }
        imageView.postInvalidate();
        return imageView;
    }

    public static Drawable applyTintDrawable(Context context, int i) {
        if (context == null || i <= 0) {
            return null;
        }
        Drawable drawable = context.getDrawable(i);
        applyTintDrawable(context, drawable);
        return drawable;
    }

    public static Drawable applyTintDrawable(Context context, Drawable drawable) {
        if (drawable == null || context == null) {
            return null;
        }
        applyTintDrawable(context, drawable, 0);
        return drawable;
    }

    public static Drawable applyTintDrawable(Context context, Drawable drawable, int i) {
        if (drawable == null || context == null) {
            return null;
        }
        if (i != 0) {
            drawable.setTint(i);
            drawable.invalidateSelf();
            return drawable;
        }
        if (sStatusBarMode == 0) {
            drawable.setTint(context.getColor(R.color.immerse_status_bar_white));
        } else {
            drawable.setTint(context.getColor(R.color.immerse_status_bar_black));
        }
        drawable.invalidateSelf();
        return drawable;
    }

    public static Bitmap applyTintBitmap(Context context, Bitmap bitmap) {
        if (bitmap == null || context == null) {
            return null;
        }
        int color2 = sStatusBarMode == 0 ? -1 : context.getColor(R.color.immerse_status_bar_black);
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), bitmap.getConfig());
        Canvas canvas = new Canvas(bitmapCreateBitmap);
        Paint paint = new Paint();
        paint.setColorFilter(new PorterDuffColorFilter(color2, PorterDuff.Mode.SRC_IN));
        canvas.drawBitmap(bitmap, 0.0f, 0.0f, paint);
        return bitmapCreateBitmap;
    }

    public static Bitmap applyTintBitmap(Context context, Bitmap bitmap, int i) {
        if (bitmap == null || context == null) {
            return null;
        }
        if (i == 0) {
            i = context.getColor(R.color.immerse_status_bar_black);
        }
        if (sStatusBarMode == 0) {
            i = context.getColor(R.color.immerse_status_bar_white);
        }
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), bitmap.getConfig());
        Canvas canvas = new Canvas(bitmapCreateBitmap);
        Paint paint = new Paint();
        paint.setColorFilter(new PorterDuffColorFilter(i, PorterDuff.Mode.SRC_IN));
        canvas.drawBitmap(bitmap, 0.0f, 0.0f, paint);
        return bitmapCreateBitmap;
    }

    public static void setStatusBarMode(int i) {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "setStatusBarMode ---- sStatusBarMode : " + sStatusBarMode);
        sStatusBarMode = i;
    }

    public static int getStatusBarMode() {
        return sStatusBarMode;
    }
}
