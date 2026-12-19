package androidx.slice.widget;

import android.R;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.text.format.DateUtils;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import androidx.annotation.AttrRes;
import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.annotation.RestrictTo;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.core.graphics.drawable.IconCompat;
import java.util.Calendar;

/* JADX INFO: loaded from: classes.dex */
@RequiresApi(19)
@RestrictTo({RestrictTo.Scope.LIBRARY})
public class SliceViewUtil {
    public static int resolveLayoutDirection(int i) {
        if (i == 2 || i == 3 || i == 1 || i == 0) {
            return i;
        }
        return -1;
    }

    @ColorInt
    public static int getColorAccent(@NonNull Context context) {
        return getColorAttr(context, R.attr.colorAccent);
    }

    @ColorInt
    public static int getColorError(@NonNull Context context) {
        return getColorAttr(context, R.attr.colorError);
    }

    @ColorInt
    public static int getDefaultColor(@NonNull Context context, int i) {
        return ContextCompat.getColorStateList(context, i).getDefaultColor();
    }

    @ColorInt
    public static int getDisabled(@NonNull Context context, int i) {
        return applyAlphaAttr(context, R.attr.disabledAlpha, i);
    }

    @ColorInt
    public static int applyAlphaAttr(@NonNull Context context, @AttrRes int i, int i2) {
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(new int[]{i});
        float f = typedArrayObtainStyledAttributes.getFloat(0, 0.0f);
        typedArrayObtainStyledAttributes.recycle();
        return applyAlpha(f, i2);
    }

    @ColorInt
    public static int applyAlpha(float f, int i) {
        return Color.argb((int) (f * Color.alpha(i)), Color.red(i), Color.green(i), Color.blue(i));
    }

    @ColorInt
    public static int getColorAttr(@NonNull Context context, @AttrRes int i) {
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(new int[]{i});
        int color2 = typedArrayObtainStyledAttributes.getColor(0, 0);
        typedArrayObtainStyledAttributes.recycle();
        return color2;
    }

    public static int getThemeAttr(@NonNull Context context, @AttrRes int i) {
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(new int[]{i});
        int resourceId = typedArrayObtainStyledAttributes.getResourceId(0, 0);
        typedArrayObtainStyledAttributes.recycle();
        return resourceId;
    }

    public static Drawable getDrawable(@NonNull Context context, @AttrRes int i) {
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(new int[]{i});
        Drawable drawable = typedArrayObtainStyledAttributes.getDrawable(0);
        typedArrayObtainStyledAttributes.recycle();
        return drawable;
    }

    public static IconCompat createIconFromDrawable(Drawable drawable) {
        if (drawable instanceof BitmapDrawable) {
            return IconCompat.createWithBitmap(((BitmapDrawable) drawable).getBitmap());
        }
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmapCreateBitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);
        return IconCompat.createWithBitmap(bitmapCreateBitmap);
    }

    public static void createCircledIcon(@NonNull Context context, int i, IconCompat iconCompat, boolean z, ViewGroup viewGroup) {
        ImageView imageView = new ImageView(context);
        imageView.setImageDrawable(iconCompat.loadDrawable(context));
        imageView.setScaleType(z ? ImageView.ScaleType.CENTER_CROP : ImageView.ScaleType.CENTER_INSIDE);
        viewGroup.addView(imageView);
        FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) imageView.getLayoutParams();
        if (z) {
            Bitmap bitmapCreateBitmap = Bitmap.createBitmap(i, i, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmapCreateBitmap);
            imageView.layout(0, 0, i, i);
            imageView.draw(canvas);
            imageView.setImageBitmap(getCircularBitmap(bitmapCreateBitmap));
        } else {
            imageView.setColorFilter(-1);
        }
        layoutParams.width = i;
        layoutParams.height = i;
        layoutParams.gravity = 17;
    }

    @NonNull
    public static Bitmap getCircularBitmap(Bitmap bitmap) {
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmapCreateBitmap);
        Paint paint = new Paint();
        Rect rect = new Rect(0, 0, bitmap.getWidth(), bitmap.getHeight());
        paint.setAntiAlias(true);
        canvas.drawARGB(0, 0, 0, 0);
        canvas.drawCircle(bitmap.getWidth() / 2, bitmap.getHeight() / 2, bitmap.getWidth() / 2, paint);
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        canvas.drawBitmap(bitmap, rect, rect, paint);
        return bitmapCreateBitmap;
    }

    public static CharSequence getTimestampString(Context context, long j) {
        if (j < System.currentTimeMillis() || DateUtils.isToday(j)) {
            return DateUtils.getRelativeTimeSpanString(j, Calendar.getInstance().getTimeInMillis(), 60000L, 262144);
        }
        return DateUtils.formatDateTime(context, j, 8);
    }

    public static void tintIndeterminateProgressBar(Context context, ProgressBar progressBar) {
        int colorAttr = getColorAttr(context, androidx.slice.view.R.attr.colorControlHighlight);
        Drawable drawableWrap = DrawableCompat.wrap(progressBar.getIndeterminateDrawable());
        if (drawableWrap == null || colorAttr == 0) {
            return;
        }
        drawableWrap.setColorFilter(colorAttr, PorterDuff.Mode.MULTIPLY);
        progressBar.setProgressDrawable(drawableWrap);
    }

    private SliceViewUtil() {
    }
}
