package com.android.systemui.screenrecord;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.Icon;
import android.hardware.display.VirtualDisplay;
import android.media.MediaRecorder;
import android.media.ThumbnailUtils;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.net.Uri;
import android.os.Environment;
import android.os.IBinder;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Surface;
import android.widget.Toast;
import androidx.core.content.FileProvider;
import com.android.systemui.R;
import java.io.File;
import java.io.IOException;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.Date;

/* JADX INFO: loaded from: classes2.dex */
public class RecordingService extends Service {
    private static final String ACTION_CANCEL = "com.android.systemui.screenrecord.CANCEL";
    private static final String ACTION_DELETE = "com.android.systemui.screenrecord.DELETE";
    private static final String ACTION_PAUSE = "com.android.systemui.screenrecord.PAUSE";
    private static final String ACTION_RESUME = "com.android.systemui.screenrecord.RESUME";
    private static final String ACTION_SHARE = "com.android.systemui.screenrecord.SHARE";
    private static final String ACTION_START = "com.android.systemui.screenrecord.START";
    private static final String ACTION_STOP = "com.android.systemui.screenrecord.STOP";
    private static final int AUDIO_BIT_RATE = 16;
    private static final int AUDIO_SAMPLE_RATE = 44100;
    private static final String CHANNEL_ID = "screen_record";
    private static final String EXTRA_DATA = "extra_data";
    private static final String EXTRA_PATH = "extra_path";
    private static final String EXTRA_RESULT_CODE = "extra_resultCode";
    private static final String EXTRA_SHOW_TAPS = "extra_showTaps";
    private static final String EXTRA_USE_AUDIO = "extra_useAudio";
    private static final String FILE_PROVIDER = "com.android.systemui.fileprovider";
    private static final int NOTIFICATION_ID = 1;
    private static final String RECORD_DIR = "Captures";
    private static final int REQUEST_CODE = 2;
    private static final String TAG = "RecordingService";
    private static final int TOTAL_NUM_TRACKS = 1;
    private static final int VIDEO_BIT_RATE = 6000000;
    private static final int VIDEO_FRAME_RATE = 30;
    private Surface mInputSurface;
    private MediaProjection mMediaProjection;
    private MediaProjectionManager mMediaProjectionManager;
    private MediaRecorder mMediaRecorder;
    private Notification.Builder mRecordingNotificationBuilder;
    private boolean mShowTaps;
    private File mTempFile;
    private boolean mUseAudio;
    private VirtualDisplay mVirtualDisplay;

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    public static Intent getStartIntent(Context context, int i, Intent intent, boolean z, boolean z2) {
        return new Intent(context, (Class<?>) RecordingService.class).setAction(ACTION_START).putExtra(EXTRA_RESULT_CODE, i).putExtra(EXTRA_DATA, intent).putExtra(EXTRA_USE_AUDIO, z).putExtra(EXTRA_SHOW_TAPS, z2);
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // android.app.Service
    public int onStartCommand(Intent intent, int i, int i2) {
        Log.d(TAG, "RecordingService is starting");
        if (intent == null) {
            return 2;
        }
        String action = intent.getAction();
        NotificationManager notificationManager = (NotificationManager) getSystemService("notification");
        switch (action) {
            case "com.android.systemui.screenrecord.START":
                int intExtra = intent.getIntExtra(EXTRA_RESULT_CODE, 0);
                this.mUseAudio = intent.getBooleanExtra(EXTRA_USE_AUDIO, false);
                this.mShowTaps = intent.getBooleanExtra(EXTRA_SHOW_TAPS, false);
                Intent intent2 = (Intent) intent.getParcelableExtra(EXTRA_DATA);
                if (intent2 != null) {
                    this.mMediaProjection = this.mMediaProjectionManager.getMediaProjection(intExtra, intent2);
                    startRecording();
                }
                return 1;
            case "com.android.systemui.screenrecord.CANCEL":
                stopRecording();
                if (!this.mTempFile.delete()) {
                    Log.e(TAG, "Error canceling screen recording!");
                    Toast.makeText(this, R.string.screenrecord_delete_error, 1).show();
                } else {
                    Toast.makeText(this, R.string.screenrecord_cancel_success, 1).show();
                }
                sendBroadcast(new Intent("android.intent.action.CLOSE_SYSTEM_DIALOGS"));
                return 1;
            case "com.android.systemui.screenrecord.STOP":
                stopRecording();
                File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES), RECORD_DIR);
                file.mkdirs();
                Path path = new File(file, new SimpleDateFormat("'screen-'yyyyMMdd-HHmmss'.mp4'").format(new Date())).toPath();
                try {
                    Files.move(this.mTempFile.toPath(), path, new CopyOption[0]);
                    notificationManager.notify(1, createSaveNotification(path));
                    break;
                } catch (IOException e) {
                    e.printStackTrace();
                    Toast.makeText(this, R.string.screenrecord_delete_error, 1).show();
                }
                return 1;
            case "com.android.systemui.screenrecord.PAUSE":
                this.mMediaRecorder.pause();
                setNotificationActions(true, notificationManager);
                return 1;
            case "com.android.systemui.screenrecord.RESUME":
                this.mMediaRecorder.resume();
                setNotificationActions(false, notificationManager);
                return 1;
            case "com.android.systemui.screenrecord.SHARE":
                Intent intentPutExtra = new Intent("android.intent.action.SEND").setType("video/mp4").putExtra("android.intent.extra.STREAM", FileProvider.getUriForFile(this, "com.android.systemui.fileprovider", new File(intent.getStringExtra(EXTRA_PATH))));
                String string = getResources().getString(R.string.screenrecord_share_label);
                sendBroadcast(new Intent("android.intent.action.CLOSE_SYSTEM_DIALOGS"));
                notificationManager.cancel(1);
                startActivity(Intent.createChooser(intentPutExtra, string).setFlags(268435456));
                return 1;
            case "com.android.systemui.screenrecord.DELETE":
                sendBroadcast(new Intent("android.intent.action.CLOSE_SYSTEM_DIALOGS"));
                if (new File(intent.getStringExtra(EXTRA_PATH)).delete()) {
                    Toast.makeText(this, R.string.screenrecord_delete_description, 1).show();
                    notificationManager.cancel(1);
                } else {
                    Log.e(TAG, "Error deleting screen recording!");
                    Toast.makeText(this, R.string.screenrecord_delete_error, 1).show();
                }
                return 1;
            default:
                return 1;
        }
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        this.mMediaProjectionManager = (MediaProjectionManager) getSystemService("media_projection");
    }

    private void startRecording() {
        try {
            this.mTempFile = File.createTempFile("temp", ".mp4");
            Log.d(TAG, "Writing video output to: " + this.mTempFile.getAbsolutePath());
            setTapsVisible(this.mShowTaps);
            this.mMediaRecorder = new MediaRecorder();
            if (this.mUseAudio) {
                this.mMediaRecorder.setAudioSource(1);
            }
            this.mMediaRecorder.setVideoSource(2);
            this.mMediaRecorder.setOutputFormat(2);
            DisplayMetrics displayMetrics = getResources().getDisplayMetrics();
            int i = displayMetrics.widthPixels;
            int i2 = displayMetrics.heightPixels;
            this.mMediaRecorder.setVideoEncoder(2);
            this.mMediaRecorder.setVideoSize(i, i2);
            this.mMediaRecorder.setVideoFrameRate(30);
            this.mMediaRecorder.setVideoEncodingBitRate(VIDEO_BIT_RATE);
            if (this.mUseAudio) {
                this.mMediaRecorder.setAudioEncoder(1);
                this.mMediaRecorder.setAudioChannels(1);
                this.mMediaRecorder.setAudioEncodingBitRate(16);
                this.mMediaRecorder.setAudioSamplingRate(AUDIO_SAMPLE_RATE);
            }
            this.mMediaRecorder.setOutputFile(this.mTempFile);
            this.mMediaRecorder.prepare();
            this.mInputSurface = this.mMediaRecorder.getSurface();
            this.mVirtualDisplay = this.mMediaProjection.createVirtualDisplay("Recording Display", i, i2, displayMetrics.densityDpi, 16, this.mInputSurface, null, null);
            this.mMediaRecorder.start();
            createRecordingNotification();
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    private void createRecordingNotification() {
        NotificationChannel notificationChannel = new NotificationChannel(CHANNEL_ID, getString(R.string.screenrecord_name), 4);
        notificationChannel.setDescription(getString(R.string.screenrecord_channel_description));
        notificationChannel.enableVibration(true);
        NotificationManager notificationManager = (NotificationManager) getSystemService("notification");
        notificationManager.createNotificationChannel(notificationChannel);
        this.mRecordingNotificationBuilder = new Notification.Builder(this, CHANNEL_ID).setSmallIcon(R.drawable.ic_android).setContentTitle(getResources().getString(R.string.screenrecord_name)).setUsesChronometer(true).setOngoing(true);
        setNotificationActions(false, notificationManager);
        startForeground(1, this.mRecordingNotificationBuilder.build());
    }

    private void setNotificationActions(boolean z, NotificationManager notificationManager) {
        this.mRecordingNotificationBuilder.setActions(new Notification.Action.Builder(Icon.createWithResource(this, R.drawable.ic_android), getResources().getString(R.string.screenrecord_stop_label), PendingIntent.getService(this, 2, getStopIntent(this), 134217728)).build(), new Notification.Action.Builder(Icon.createWithResource(this, R.drawable.ic_android), getResources().getString(z ? R.string.screenrecord_resume_label : R.string.screenrecord_pause_label), PendingIntent.getService(this, 2, z ? getResumeIntent(this) : getPauseIntent(this), 134217728)).build(), new Notification.Action.Builder(Icon.createWithResource(this, R.drawable.ic_android), getResources().getString(R.string.screenrecord_cancel_label), PendingIntent.getService(this, 2, getCancelIntent(this), 134217728)).build());
        notificationManager.notify(1, this.mRecordingNotificationBuilder.build());
    }

    private Notification createSaveNotification(Path path) {
        Uri uriForFile = FileProvider.getUriForFile(this, "com.android.systemui.fileprovider", path.toFile());
        Log.d(TAG, "Screen recording saved to " + path.toString());
        Intent dataAndType = new Intent("android.intent.action.VIEW").setFlags(268435457).setDataAndType(uriForFile, "video/mp4");
        Notification.Builder autoCancel = new Notification.Builder(this, CHANNEL_ID).setSmallIcon(R.drawable.ic_android).setContentTitle(getResources().getString(R.string.screenrecord_name)).setContentText(getResources().getString(R.string.screenrecord_save_message)).setContentIntent(PendingIntent.getActivity(this, 2, dataAndType, 1)).addAction(new Notification.Action.Builder(Icon.createWithResource(this, R.drawable.ic_android), getResources().getString(R.string.screenrecord_share_label), PendingIntent.getService(this, 2, getShareIntent(this, path.toString()), 134217728)).build()).addAction(new Notification.Action.Builder(Icon.createWithResource(this, R.drawable.ic_android), getResources().getString(R.string.screenrecord_delete_label), PendingIntent.getService(this, 2, getDeleteIntent(this, path.toString()), 134217728)).build()).setAutoCancel(true);
        Bitmap bitmapCreateVideoThumbnail = ThumbnailUtils.createVideoThumbnail(path.toString(), 1);
        if (bitmapCreateVideoThumbnail != null) {
            autoCancel.setLargeIcon(bitmapCreateVideoThumbnail).setStyle(new Notification.BigPictureStyle().bigPicture(bitmapCreateVideoThumbnail).bigLargeIcon((Bitmap) null));
        }
        return autoCancel.build();
    }

    private void stopRecording() {
        setTapsVisible(false);
        this.mMediaRecorder.stop();
        this.mMediaRecorder.release();
        this.mMediaRecorder = null;
        this.mMediaProjection.stop();
        this.mMediaProjection = null;
        this.mInputSurface.release();
        this.mVirtualDisplay.release();
        stopSelf();
    }

    private void setTapsVisible(boolean z) {
        Settings.System.putInt(getApplicationContext().getContentResolver(), "show_touches", z ? 1 : 0);
    }

    private static Intent getStopIntent(Context context) {
        return new Intent(context, (Class<?>) RecordingService.class).setAction(ACTION_STOP);
    }

    private static Intent getPauseIntent(Context context) {
        return new Intent(context, (Class<?>) RecordingService.class).setAction(ACTION_PAUSE);
    }

    private static Intent getResumeIntent(Context context) {
        return new Intent(context, (Class<?>) RecordingService.class).setAction(ACTION_RESUME);
    }

    private static Intent getCancelIntent(Context context) {
        return new Intent(context, (Class<?>) RecordingService.class).setAction(ACTION_CANCEL);
    }

    private static Intent getShareIntent(Context context, String str) {
        return new Intent(context, (Class<?>) RecordingService.class).setAction(ACTION_SHARE).putExtra(EXTRA_PATH, str);
    }

    private static Intent getDeleteIntent(Context context, String str) {
        return new Intent(context, (Class<?>) RecordingService.class).setAction(ACTION_DELETE).putExtra(EXTRA_PATH, str);
    }
}
