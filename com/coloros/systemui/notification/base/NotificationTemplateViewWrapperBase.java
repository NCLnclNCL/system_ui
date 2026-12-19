package com.coloros.systemui.notification.base;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.ImageView;
import androidx.mediarouter.media.SystemMediaRouteProvider;
import com.android.systemui.statusbar.notification.row.ExpandableNotificationRow;
import com.android.systemui.statusbar.notification.row.wrapper.NotificationHeaderViewWrapper;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationTemplateViewWrapperBase extends NotificationHeaderViewWrapper {
    protected static final int BIG_PICTURE_CORNER_RADIUS = 25;
    protected static final int RIGHT_ICON_CORNER_RADIUS = 22;
    private static int sAndroidIdBigPicture;
    protected ImageView mBigPicture;
    private Context mContext;

    protected NotificationTemplateViewWrapperBase(Context context, View view, ExpandableNotificationRow expandableNotificationRow) {
        super(context, view, expandableNotificationRow);
        this.mContext = context;
    }

    @Override // com.android.systemui.statusbar.notification.row.wrapper.NotificationHeaderViewWrapper, com.android.systemui.statusbar.notification.row.wrapper.NotificationViewWrapper
    public void onContentUpdated(ExpandableNotificationRow expandableNotificationRow) {
        if (sAndroidIdBigPicture == 0) {
            sAndroidIdBigPicture = this.mContext.getResources().getIdentifier("big_picture", "id", SystemMediaRouteProvider.PACKAGE_NAME);
        }
        this.mBigPicture = (ImageView) this.mView.findViewById(sAndroidIdBigPicture);
        super.onContentUpdated(expandableNotificationRow);
    }

    protected void updateBigPictureRound(ImageView imageView, int i) {
        Bitmap roundBitmap;
        if (imageView != null) {
            Drawable drawable = imageView.getDrawable();
            if (!(drawable instanceof BitmapDrawable) || (roundBitmap = getRoundBitmap((BitmapDrawable) drawable, i)) == null) {
                return;
            }
            imageView.setImageBitmap(roundBitmap);
        }
    }

    private Bitmap getRoundBitmap(BitmapDrawable bitmapDrawable, int i) {
        Bitmap bitmap = bitmapDrawable.getBitmap();
        if (bitmap == null) {
            return null;
        }
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmapCreateBitmap);
        Paint paint = new Paint();
        Rect rect = new Rect(0, 0, bitmap.getWidth(), bitmap.getHeight());
        RectF rectF = new RectF(rect);
        paint.setAntiAlias(true);
        canvas.drawARGB(0, 0, 0, 0);
        float f = i;
        canvas.drawRoundRect(rectF, f, f, paint);
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        canvas.drawBitmap(bitmap, rect, rect, paint);
        return bitmapCreateBitmap;
    }
}
