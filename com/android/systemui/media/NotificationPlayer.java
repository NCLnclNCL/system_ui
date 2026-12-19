package com.android.systemui.media;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.PlayerBase;
import android.net.Uri;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.Log;
import com.android.internal.annotations.GuardedBy;
import com.coloros.systemui.notification.util.NotificationUtil;
import com.oppo.music.service.ServiceConst;
import java.util.LinkedList;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationPlayer implements MediaPlayer.OnCompletionListener, MediaPlayer.OnErrorListener {
    public static boolean DEBUG = false;
    private static final int PLAY = 1;
    private static final int STOP = 2;

    @GuardedBy({"mQueueAudioFocusLock"})
    private AudioManager mAudioManagerWithAudioFocus;

    @GuardedBy({"mCompletionHandlingLock"})
    private CreationAndCompletionThread mCompletionThread;

    @GuardedBy({"mCompletionHandlingLock"})
    private Looper mLooper;

    @GuardedBy({"mPlayerLock"})
    private MediaPlayer mPlayer;
    private String mTag;

    @GuardedBy({"mCmdQueue"})
    private CmdThread mThread;

    @GuardedBy({"mCmdQueue"})
    private PowerManager.WakeLock mWakeLock;
    private final LinkedList<Command> mCmdQueue = new LinkedList<>();
    private final Object mCompletionHandlingLock = new Object();
    private final Object mPlayerLock = new Object();
    private final Object mQueueAudioFocusLock = new Object();
    private int mNotificationRampTimeMs = 0;
    private int mState = 2;
    private AudioManager.OnAudioFocusChangeListener mAudioFocusChangeListener = new AudioManager.OnAudioFocusChangeListener() { // from class: com.android.systemui.media.NotificationPlayer.1
        @Override // android.media.AudioManager.OnAudioFocusChangeListener
        public void onAudioFocusChange(int i) {
            NotificationPlayer notificationPlayer;
            if (NotificationPlayer.this.mPlayer == null) {
                return;
            }
            if (i == -3 || (i != -2 && i == -1)) {
                synchronized (NotificationPlayer.this.mPlayerLock) {
                    if (NotificationPlayer.this.mPlayer != null) {
                        try {
                            NotificationPlayer.this.mPlayer.stop();
                            NotificationPlayer.this.mPlayer.release();
                            notificationPlayer = NotificationPlayer.this;
                        } catch (IllegalStateException unused) {
                            NotificationPlayer.this.mPlayer.release();
                            notificationPlayer = NotificationPlayer.this;
                        } catch (Throwable th) {
                            NotificationPlayer.this.mPlayer.release();
                            NotificationPlayer.this.mPlayer = null;
                            throw th;
                        }
                        notificationPlayer.mPlayer = null;
                    }
                }
                NotificationPlayer.this.abandonAudioFocusAfterError();
            }
        }
    };

    private static final class Command {
        AudioAttributes attributes;
        int code;
        Context context;
        boolean looping;
        long requestTime;
        Uri uri;

        private Command() {
        }

        public String toString() {
            return "{ code=" + this.code + " looping=" + this.looping + " attributes=" + this.attributes + " uri=" + this.uri + " }";
        }
    }

    private final class CreationAndCompletionThread extends Thread {
        public Command mCmd;

        public CreationAndCompletionThread(Command command) {
            this.mCmd = command;
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            MediaPlayer mediaPlayer;
            MediaPlayer mediaPlayer2;
            Looper.prepare();
            NotificationPlayer.this.mLooper = Looper.myLooper();
            if (NotificationPlayer.DEBUG) {
                Log.d(NotificationPlayer.this.mTag, "in run: new looper " + NotificationPlayer.this.mLooper);
            }
            synchronized (this) {
                AudioManager audioManager = (AudioManager) this.mCmd.context.getSystemService("audio");
                try {
                    mediaPlayer = new MediaPlayer();
                    try {
                        if (this.mCmd.attributes == null) {
                            this.mCmd.attributes = new AudioAttributes.Builder().setUsage(5).setContentType(4).build();
                        }
                        mediaPlayer.setAudioAttributes(this.mCmd.attributes);
                        mediaPlayer.setDataSource(this.mCmd.context, this.mCmd.uri);
                        mediaPlayer.setLooping(this.mCmd.looping);
                        mediaPlayer.setOnCompletionListener(NotificationPlayer.this);
                        mediaPlayer.setOnErrorListener(NotificationPlayer.this);
                        mediaPlayer.prepare();
                        if (this.mCmd.uri != null && this.mCmd.uri.getEncodedPath() != null && this.mCmd.uri.getEncodedPath().length() > 0 && !audioManager.isMusicActiveRemotely()) {
                            synchronized (NotificationPlayer.this.mQueueAudioFocusLock) {
                                if (NotificationPlayer.this.mAudioManagerWithAudioFocus == null) {
                                    if (NotificationPlayer.DEBUG) {
                                        Log.d(NotificationPlayer.this.mTag, "requesting AudioFocus");
                                    }
                                    int i = this.mCmd.looping ? 1 : 3;
                                    NotificationPlayer.this.mNotificationRampTimeMs = audioManager.getFocusRampTimeMs(i, this.mCmd.attributes);
                                    audioManager.requestAudioFocus(NotificationPlayer.this.mAudioFocusChangeListener, this.mCmd.attributes, i, 0);
                                    NotificationPlayer.this.mAudioManagerWithAudioFocus = audioManager;
                                } else if (NotificationPlayer.DEBUG) {
                                    Log.d(NotificationPlayer.this.mTag, "AudioFocus was previously requested");
                                }
                            }
                        }
                        if (NotificationPlayer.DEBUG) {
                            Log.d(NotificationPlayer.this.mTag, "notification will be delayed by " + NotificationPlayer.this.mNotificationRampTimeMs + "ms");
                        }
                        try {
                            Thread.sleep(NotificationPlayer.this.mNotificationRampTimeMs);
                        } catch (InterruptedException e) {
                            Log.e(NotificationPlayer.this.mTag, "Exception while sleeping to sync notification playback with ducking", e);
                        }
                        mediaPlayer.start();
                        if (NotificationPlayer.DEBUG) {
                            Log.d(NotificationPlayer.this.mTag, "player.start");
                        }
                    } catch (Exception e2) {
                        e = e2;
                        if (mediaPlayer != null) {
                            mediaPlayer.release();
                            mediaPlayer = null;
                        }
                        Log.w(NotificationPlayer.this.mTag, "error loading sound for " + this.mCmd.uri, e);
                        NotificationPlayer.this.abandonAudioFocusAfterError();
                    }
                } catch (Exception e3) {
                    e = e3;
                    mediaPlayer = null;
                }
                synchronized (NotificationPlayer.this.mPlayerLock) {
                    mediaPlayer2 = NotificationPlayer.this.mPlayer;
                    NotificationPlayer.this.mPlayer = mediaPlayer;
                }
                if (mediaPlayer2 != null) {
                    if (NotificationPlayer.DEBUG) {
                        Log.d(NotificationPlayer.this.mTag, "mPlayer.release");
                    }
                    mediaPlayer2.release();
                }
                notify();
            }
            Looper.loop();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void abandonAudioFocusAfterError() {
        synchronized (this.mQueueAudioFocusLock) {
            if (this.mAudioManagerWithAudioFocus != null) {
                if (DEBUG) {
                    Log.d(this.mTag, "abandoning focus after playback error");
                }
                this.mAudioManagerWithAudioFocus.abandonAudioFocus(this.mAudioFocusChangeListener);
                this.mAudioManagerWithAudioFocus = null;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startSound(Command command) {
        try {
            if (DEBUG) {
                Log.d(this.mTag, "startSound()");
            }
            synchronized (this.mCompletionHandlingLock) {
                if (this.mLooper != null && this.mLooper.getThread().getState() != Thread.State.TERMINATED) {
                    if (DEBUG) {
                        Log.d(this.mTag, "in startSound quitting looper " + this.mLooper);
                    }
                    this.mLooper.quit();
                }
                this.mCompletionThread = new CreationAndCompletionThread(command);
                synchronized (this.mCompletionThread) {
                    this.mCompletionThread.start();
                    this.mCompletionThread.wait();
                }
            }
            long jUptimeMillis = SystemClock.uptimeMillis() - command.requestTime;
            if (jUptimeMillis > 1000) {
                Log.w(this.mTag, "Notification sound delayed by " + jUptimeMillis + "msecs");
            }
        } catch (Exception e) {
            Log.w(this.mTag, "error loading sound for " + command.uri, e);
        }
    }

    private final class CmdThread extends Thread {
        CmdThread() {
            super("NotificationPlayer-" + NotificationPlayer.this.mTag);
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            Command command;
            MediaPlayer mediaPlayer;
            while (true) {
                synchronized (NotificationPlayer.this.mCmdQueue) {
                    if (NotificationPlayer.DEBUG) {
                        Log.d(NotificationPlayer.this.mTag, "RemoveFirst");
                    }
                    command = (Command) NotificationPlayer.this.mCmdQueue.removeFirst();
                }
                int i = command.code;
                if (i == 1) {
                    if (NotificationPlayer.DEBUG) {
                        Log.d(NotificationPlayer.this.mTag, "PLAY");
                    }
                    NotificationPlayer.this.startSound(command);
                } else if (i == 2) {
                    if (NotificationPlayer.DEBUG) {
                        Log.d(NotificationPlayer.this.mTag, "STOP");
                    }
                    synchronized (NotificationPlayer.this.mPlayerLock) {
                        mediaPlayer = NotificationPlayer.this.mPlayer;
                        NotificationPlayer.this.mPlayer = null;
                    }
                    if (mediaPlayer == null) {
                        Log.w(NotificationPlayer.this.mTag, "STOP command without a player");
                    } else {
                        long jUptimeMillis = SystemClock.uptimeMillis() - command.requestTime;
                        if (jUptimeMillis > 1000) {
                            Log.w(NotificationPlayer.this.mTag, "Notification stop delayed by " + jUptimeMillis + "msecs");
                        }
                        try {
                            mediaPlayer.stop();
                        } catch (Exception unused) {
                        }
                        mediaPlayer.release();
                        synchronized (NotificationPlayer.this.mQueueAudioFocusLock) {
                            if (NotificationPlayer.this.mAudioManagerWithAudioFocus != null) {
                                if (NotificationPlayer.DEBUG) {
                                    Log.d(NotificationPlayer.this.mTag, "in STOP: abandonning AudioFocus");
                                }
                                NotificationPlayer.this.mAudioManagerWithAudioFocus.abandonAudioFocus(NotificationPlayer.this.mAudioFocusChangeListener);
                                NotificationPlayer.this.mAudioManagerWithAudioFocus = null;
                            }
                        }
                        synchronized (NotificationPlayer.this.mCompletionHandlingLock) {
                            if (NotificationPlayer.this.mLooper != null && NotificationPlayer.this.mLooper.getThread().getState() != Thread.State.TERMINATED) {
                                if (NotificationPlayer.DEBUG) {
                                    Log.d(NotificationPlayer.this.mTag, "in STOP: quitting looper " + NotificationPlayer.this.mLooper);
                                }
                                NotificationPlayer.this.mLooper.quit();
                            }
                        }
                    }
                }
                synchronized (NotificationPlayer.this.mCmdQueue) {
                    if (NotificationPlayer.this.mCmdQueue.size() == 0) {
                        NotificationPlayer.this.mThread = null;
                        NotificationPlayer.this.releaseWakeLock();
                        return;
                    }
                }
            }
        }
    }

    @Override // android.media.MediaPlayer.OnCompletionListener
    public void onCompletion(MediaPlayer mediaPlayer) {
        synchronized (this.mQueueAudioFocusLock) {
            if (this.mAudioManagerWithAudioFocus != null) {
                if (DEBUG) {
                    Log.d(this.mTag, "onCompletion() abandonning AudioFocus");
                }
                this.mAudioManagerWithAudioFocus.abandonAudioFocus(this.mAudioFocusChangeListener);
                this.mAudioManagerWithAudioFocus = null;
            } else if (DEBUG) {
                Log.d(this.mTag, "onCompletion() no need to abandon AudioFocus");
            }
        }
        synchronized (this.mCmdQueue) {
            synchronized (this.mCompletionHandlingLock) {
                if (DEBUG) {
                    Log.d(this.mTag, "onCompletion queue size=" + this.mCmdQueue.size());
                }
                if (this.mCmdQueue.size() == 0) {
                    if (this.mLooper != null) {
                        if (DEBUG) {
                            Log.d(this.mTag, "in onCompletion quitting looper " + this.mLooper);
                        }
                        this.mLooper.quit();
                    }
                    this.mCompletionThread = null;
                }
            }
        }
        synchronized (this.mPlayerLock) {
            if (mediaPlayer == this.mPlayer) {
                this.mPlayer = null;
            }
        }
        if (mediaPlayer != null) {
            mediaPlayer.release();
        }
    }

    @Override // android.media.MediaPlayer.OnErrorListener
    public boolean onError(MediaPlayer mediaPlayer, int i, int i2) {
        Log.e(this.mTag, "error " + i + " (extra=" + i2 + ") playing notification");
        onCompletion(mediaPlayer);
        return true;
    }

    public NotificationPlayer(String str) {
        if (str != null) {
            this.mTag = str;
        } else {
            this.mTag = "NotificationPlayer";
        }
    }

    @Deprecated
    public void play(Context context, Uri uri, boolean z, int i) {
        if (DEBUG) {
            Log.d(this.mTag, "play uri=" + uri.toString());
        }
        PlayerBase.deprecateStreamTypeForPlayback(i, "NotificationPlayer", ServiceConst.CMD_PLAY);
        Command command = new Command();
        command.requestTime = SystemClock.uptimeMillis();
        command.code = 1;
        command.context = context;
        command.uri = uri;
        command.looping = z;
        command.attributes = new AudioAttributes.Builder().setInternalLegacyStreamType(i).build();
        synchronized (this.mCmdQueue) {
            enqueueLocked(command);
            this.mState = 1;
        }
    }

    public void play(Context context, Uri uri, boolean z, AudioAttributes audioAttributes) {
        if (DEBUG) {
            Log.d(this.mTag, "play uri=" + uri.toString());
        }
        Command command = new Command();
        command.requestTime = SystemClock.uptimeMillis();
        command.code = 1;
        command.context = context;
        command.uri = uri;
        if (NotificationUtil.getSoundPath(command.uri, context) == null) {
            command.uri = Settings.System.DEFAULT_NOTIFICATION_URI;
        }
        command.looping = z;
        command.attributes = audioAttributes;
        synchronized (this.mCmdQueue) {
            enqueueLocked(command);
            this.mState = 1;
        }
    }

    public void stop() {
        if (DEBUG) {
            Log.d(this.mTag, "stop");
        }
        synchronized (this.mCmdQueue) {
            if (this.mState != 2) {
                Command command = new Command();
                command.requestTime = SystemClock.uptimeMillis();
                command.code = 2;
                enqueueLocked(command);
                this.mState = 2;
            }
        }
    }

    @GuardedBy({"mCmdQueue"})
    private void enqueueLocked(Command command) {
        this.mCmdQueue.add(command);
        if (this.mThread == null) {
            acquireWakeLock();
            this.mThread = new CmdThread();
            this.mThread.start();
        }
    }

    public void setUsesWakeLock(Context context) {
        synchronized (this.mCmdQueue) {
            if (this.mWakeLock != null || this.mThread != null) {
                throw new RuntimeException("assertion failed mWakeLock=" + this.mWakeLock + " mThread=" + this.mThread);
            }
            this.mWakeLock = ((PowerManager) context.getSystemService("power")).newWakeLock(1, this.mTag);
        }
    }

    @GuardedBy({"mCmdQueue"})
    private void acquireWakeLock() {
        PowerManager.WakeLock wakeLock = this.mWakeLock;
        if (wakeLock != null) {
            wakeLock.acquire();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    @GuardedBy({"mCmdQueue"})
    public void releaseWakeLock() {
        PowerManager.WakeLock wakeLock = this.mWakeLock;
        if (wakeLock != null) {
            wakeLock.release();
        }
    }
}
