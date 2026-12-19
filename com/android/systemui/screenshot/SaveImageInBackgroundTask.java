package com.android.systemui.screenshot;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Picture;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Environment;
import android.os.Process;
import android.os.UserHandle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Slog;
import androidx.core.app.NotificationCompat;
import com.android.systemui.R;
import com.android.systemui.SystemUI;
import com.android.systemui.util.NotificationChannels;
import com.coloros.common.util.ResourceUtil;
import java.io.IOException;
import java.io.OutputStream;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import libcore.io.IoUtils;

/* JADX INFO: compiled from: GlobalScreenshot.java */
/* JADX INFO: loaded from: classes2.dex */
class SaveImageInBackgroundTask extends AsyncTask<Void, Void, Void> {
    private static final String SCREENSHOT_FILE_NAME_TEMPLATE = "Screenshot_%s.png";
    private static final String SCREENSHOT_SHARE_SUBJECT_TEMPLATE = "Screenshot (%s)";
    private static final String TAG = "SaveImageInBackgroundTask";
    private final String mImageFileName;
    private final int mImageHeight;
    private final long mImageTime;
    private final int mImageWidth;
    private final Notification.Builder mNotificationBuilder;
    private final NotificationManager mNotificationManager;
    private final Notification.BigPictureStyle mNotificationStyle;
    private final SaveImageInBackgroundData mParams;
    private final Notification.Builder mPublicNotificationBuilder;

    SaveImageInBackgroundTask(Context context, SaveImageInBackgroundData saveImageInBackgroundData, NotificationManager notificationManager) {
        Resources resources = context.getResources();
        this.mParams = saveImageInBackgroundData;
        this.mImageTime = System.currentTimeMillis();
        this.mImageFileName = String.format(SCREENSHOT_FILE_NAME_TEMPLATE, new SimpleDateFormat("yyyyMMdd-HHmmss").format(new Date(this.mImageTime)));
        this.mImageWidth = saveImageInBackgroundData.image.getWidth();
        this.mImageHeight = saveImageInBackgroundData.image.getHeight();
        int i = saveImageInBackgroundData.iconSize;
        int i2 = saveImageInBackgroundData.previewWidth;
        int i3 = saveImageInBackgroundData.previewheight;
        Paint paint = new Paint();
        ColorMatrix colorMatrix = new ColorMatrix();
        colorMatrix.setSaturation(0.25f);
        paint.setColorFilter(new ColorMatrixColorFilter(colorMatrix));
        Matrix matrix = new Matrix();
        matrix.setTranslate((i2 - this.mImageWidth) / 2, (i3 - this.mImageHeight) / 2);
        Bitmap bitmapGenerateAdjustedHwBitmap = generateAdjustedHwBitmap(saveImageInBackgroundData.image, i2, i3, matrix, paint, 1090519039);
        float f = i;
        float fMin = f / Math.min(this.mImageWidth, this.mImageHeight);
        matrix.setScale(fMin, fMin);
        matrix.postTranslate((f - (this.mImageWidth * fMin)) / 2.0f, (f - (fMin * this.mImageHeight)) / 2.0f);
        Bitmap bitmapGenerateAdjustedHwBitmap2 = generateAdjustedHwBitmap(saveImageInBackgroundData.image, i, i, matrix, paint, 1090519039);
        this.mNotificationManager = notificationManager;
        long jCurrentTimeMillis = System.currentTimeMillis();
        this.mNotificationStyle = new Notification.BigPictureStyle().bigPicture(bitmapGenerateAdjustedHwBitmap.createAshmemBitmap());
        this.mPublicNotificationBuilder = new Notification.Builder(context, NotificationChannels.SCREENSHOTS_HEADSUP).setContentTitle(resources.getString(R.string.screenshot_saving_title)).setSmallIcon(R.drawable.stat_notify_image).setCategory(NotificationCompat.CATEGORY_PROGRESS).setWhen(jCurrentTimeMillis).setShowWhen(true).setColor(resources.getColor(ResourceUtil.android_color_system_notification_accent_color));
        SystemUI.overrideNotificationAppName(context, this.mPublicNotificationBuilder, true);
        this.mNotificationBuilder = new Notification.Builder(context, NotificationChannels.SCREENSHOTS_HEADSUP).setContentTitle(resources.getString(R.string.screenshot_saving_title)).setSmallIcon(R.drawable.stat_notify_image).setWhen(jCurrentTimeMillis).setShowWhen(true).setColor(resources.getColor(ResourceUtil.android_color_system_notification_accent_color)).setStyle(this.mNotificationStyle).setPublicVersion(this.mPublicNotificationBuilder.build());
        this.mNotificationBuilder.setFlag(32, true);
        SystemUI.overrideNotificationAppName(context, this.mNotificationBuilder, true);
        this.mNotificationManager.notify(1, this.mNotificationBuilder.build());
        this.mNotificationBuilder.setLargeIcon(bitmapGenerateAdjustedHwBitmap2.createAshmemBitmap());
        this.mNotificationStyle.bigLargeIcon((Bitmap) null);
    }

    private Bitmap generateAdjustedHwBitmap(Bitmap bitmap, int i, int i2, Matrix matrix, Paint paint, int i3) {
        Picture picture = new Picture();
        Canvas canvasBeginRecording = picture.beginRecording(i, i2);
        canvasBeginRecording.drawColor(i3);
        canvasBeginRecording.drawBitmap(bitmap, matrix, paint);
        picture.endRecording();
        return Bitmap.createBitmap(picture);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Code duplicated, block: B:32:0x019b A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:38:0x01a7 A[Catch: all -> 0x01ab, Exception -> 0x01ad, TryCatch #0 {Exception -> 0x01ad, blocks: (B:7:0x0039, B:11:0x0049, B:12:0x004c, B:33:0x019d, B:38:0x01a7, B:37:0x01a3, B:39:0x01aa), top: B:52:0x0039, outer: #5 }] */
    /* JADX WARN: Code duplicated, block: B:55:0x019d A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:60:? A[Catch: all -> 0x01ab, Exception -> 0x01ad, SYNTHETIC, TRY_LEAVE, TryCatch #0 {Exception -> 0x01ad, blocks: (B:7:0x0039, B:11:0x0049, B:12:0x004c, B:33:0x019d, B:38:0x01a7, B:37:0x01a3, B:39:0x01aa), top: B:52:0x0039, outer: #5 }] */
    @Override // android.os.AsyncTask
    public Void doInBackground(Void... voidArr) {
        MediaStore.PendingSession pendingSessionOpenPending;
        Throwable th;
        Throwable th2;
        if (isCancelled()) {
            return null;
        }
        Process.setThreadPriority(-2);
        Context context = this.mParams.context;
        Bitmap bitmap = this.mParams.image;
        Resources resources = context.getResources();
        try {
            try {
                MediaStore.PendingParams pendingParams = new MediaStore.PendingParams(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, this.mImageFileName, "image/png");
                pendingParams.setPrimaryDirectory(Environment.DIRECTORY_PICTURES);
                pendingParams.setSecondaryDirectory(Environment.DIRECTORY_SCREENSHOTS);
                Uri uriCreatePending = MediaStore.createPending(context, pendingParams);
                pendingSessionOpenPending = MediaStore.openPending(context, uriCreatePending);
                try {
                    OutputStream outputStreamOpenOutputStream = pendingSessionOpenPending.openOutputStream();
                    try {
                        if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStreamOpenOutputStream)) {
                            throw new IOException("Failed to compress");
                        }
                        if (outputStreamOpenOutputStream != null) {
                            outputStreamOpenOutputStream.close();
                        }
                        pendingSessionOpenPending.publish();
                        IoUtils.closeQuietly(pendingSessionOpenPending);
                        String str = String.format(SCREENSHOT_SHARE_SUBJECT_TEMPLATE, DateFormat.getDateTimeInstance().format(new Date(this.mImageTime)));
                        Intent intent = new Intent("android.intent.action.SEND");
                        intent.setType("image/png");
                        intent.putExtra("android.intent.extra.STREAM", uriCreatePending);
                        intent.setClipData(new ClipData(new ClipDescription("content", new String[]{"text/plain"}), new ClipData.Item(uriCreatePending)));
                        intent.putExtra("android.intent.extra.SUBJECT", str);
                        intent.addFlags(1);
                        this.mNotificationBuilder.addAction(new Notification.Action.Builder(R.drawable.ic_screenshot_share, resources.getString(ResourceUtil.android_string_share), PendingIntent.getBroadcastAsUser(context, 0, new Intent(context, (Class<?>) GlobalScreenshot.ActionProxyReceiver.class).putExtra("android:screenshot_action_intent", Intent.createChooser(intent, null, PendingIntent.getBroadcast(context, 0, new Intent(context, (Class<?>) GlobalScreenshot.TargetChosenReceiver.class), 1342177280).getIntentSender()).addFlags(268468224).addFlags(1)).putExtra("android:screenshot_disallow_enter_pip", true), 268435456, UserHandle.SYSTEM)).build());
                        String string = context.getString(R.string.config_screenshotEditor);
                        Intent intent2 = new Intent("android.intent.action.EDIT");
                        if (!TextUtils.isEmpty(string)) {
                            intent2.setComponent(ComponentName.unflattenFromString(string));
                        }
                        intent2.setType("image/png");
                        intent2.setData(uriCreatePending);
                        intent2.addFlags(1);
                        intent2.addFlags(2);
                        this.mNotificationBuilder.addAction(new Notification.Action.Builder(R.drawable.ic_screenshot_edit, resources.getString(ResourceUtil.android_string_screenshot_edit), PendingIntent.getBroadcastAsUser(context, 1, new Intent(context, (Class<?>) GlobalScreenshot.ActionProxyReceiver.class).putExtra("android:screenshot_action_intent", intent2).putExtra("android:screenshot_cancel_notification", intent2.getComponent() != null), 268435456, UserHandle.SYSTEM)).build());
                        this.mNotificationBuilder.addAction(new Notification.Action.Builder(R.drawable.ic_screenshot_delete, resources.getString(ResourceUtil.android_string_delete), PendingIntent.getBroadcast(context, 0, new Intent(context, (Class<?>) GlobalScreenshot.DeleteScreenshotReceiver.class).putExtra("android:screenshot_uri_id", uriCreatePending.toString()), 1342177280)).build());
                        this.mParams.imageUri = uriCreatePending;
                        this.mParams.image = null;
                        this.mParams.errorMsgResId = 0;
                        if (bitmap != null) {
                            bitmap.recycle();
                        }
                        return null;
                    } catch (Throwable th3) {
                        try {
                            throw th3;
                        } catch (Throwable th4) {
                            th = th3;
                            th2 = th4;
                            if (outputStreamOpenOutputStream != null) {
                                throw th2;
                            }
                            if (th == null) {
                                outputStreamOpenOutputStream.close();
                                throw th2;
                            }
                            outputStreamOpenOutputStream.close();
                            throw th2;
                        }
                    }
                } catch (Exception e) {
                    pendingSessionOpenPending.abandon();
                    throw e;
                }
            } catch (Throwable th5) {
                IoUtils.closeQuietly(pendingSessionOpenPending);
                throw th5;
            }
        } catch (Exception e2) {
            Slog.e(TAG, "unable to save screenshot", e2);
            this.mParams.clearImage();
            this.mParams.errorMsgResId = R.string.screenshot_failed_to_save_text;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // android.os.AsyncTask
    public void onPostExecute(Void r11) {
        if (this.mParams.errorMsgResId != 0) {
            GlobalScreenshot.notifyScreenshotError(this.mParams.context, this.mNotificationManager, this.mParams.errorMsgResId);
        } else {
            Context context = this.mParams.context;
            Resources resources = context.getResources();
            Intent intent = new Intent("android.intent.action.VIEW");
            intent.setDataAndType(this.mParams.imageUri, "image/png");
            intent.setFlags(268435457);
            long jCurrentTimeMillis = System.currentTimeMillis();
            this.mPublicNotificationBuilder.setContentTitle(resources.getString(R.string.screenshot_saved_title)).setContentText(resources.getString(R.string.screenshot_saved_text)).setContentIntent(PendingIntent.getActivity(this.mParams.context, 0, intent, 0)).setWhen(jCurrentTimeMillis).setAutoCancel(true).setColor(context.getColor(ResourceUtil.android_color_system_notification_accent_color));
            this.mNotificationBuilder.setContentTitle(resources.getString(R.string.screenshot_saved_title)).setContentText(resources.getString(R.string.screenshot_saved_text)).setContentIntent(PendingIntent.getActivity(this.mParams.context, 0, intent, 0)).setWhen(jCurrentTimeMillis).setAutoCancel(true).setColor(context.getColor(ResourceUtil.android_color_system_notification_accent_color)).setPublicVersion(this.mPublicNotificationBuilder.build()).setFlag(32, false);
            this.mNotificationManager.notify(1, this.mNotificationBuilder.build());
        }
        this.mParams.finisher.run();
        this.mParams.clearContext();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // android.os.AsyncTask
    public void onCancelled(Void r1) {
        this.mParams.finisher.run();
        this.mParams.clearImage();
        this.mParams.clearContext();
        this.mNotificationManager.cancel(1);
    }
}
