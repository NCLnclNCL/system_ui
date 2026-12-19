package com.android.systemui.media;

import android.app.ActivityManager;
import android.content.ContentResolver;
import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.media.AudioAttributes;
import android.media.IAudioService;
import android.media.IRingtonePlayer;
import android.media.Ringtone;
import android.media.VolumeShaper;
import android.net.Uri;
import android.os.Binder;
import android.os.IBinder;
import android.os.ParcelFileDescriptor;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.UserHandle;
import android.provider.MediaStore;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import com.android.systemui.Prefs;
import com.android.systemui.SystemUI;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.notification.util.NotificationConstants;
import java.io.FileDescriptor;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;

/* JADX INFO: loaded from: classes2.dex */
public class RingtonePlayer extends SystemUI {
    public static boolean LOGD = false;
    private static final int SYSTEM_UID = 1000;
    private static final String TAG = "RingtonePlayer";
    private IAudioService mAudioService;
    private final NotificationPlayer mAsyncPlayer = new NotificationPlayer(TAG);
    private final HashMap<IBinder, Client> mClients = new HashMap<>();
    private IRingtonePlayer mCallback = new IRingtonePlayer.Stub() { // from class: com.android.systemui.media.RingtonePlayer.1
        public void play(IBinder iBinder, Uri uri, AudioAttributes audioAttributes, float f, boolean z) throws RemoteException {
            playWithVolumeShaping(iBinder, uri, audioAttributes, f, z, null);
        }

        public void playWithVolumeShaping(IBinder iBinder, Uri uri, AudioAttributes audioAttributes, float f, boolean z, VolumeShaper.Configuration configuration) throws RemoteException {
            Client client;
            UserHandle callingUserHandle;
            if (RingtonePlayer.LOGD) {
                Log.d(RingtonePlayer.TAG, "play(token=" + iBinder + ", uri=" + uri + ", uid=" + Binder.getCallingUid() + NavigationBarInflaterView.KEY_CODE_END);
            }
            synchronized (RingtonePlayer.this.mClients) {
                Client client2 = (Client) RingtonePlayer.this.mClients.get(iBinder);
                if (client2 != null) {
                    client = client2;
                } else if (ColorOSFeatureOption.isColorOSStyle()) {
                    if (1000 == Binder.getCallingUid()) {
                        callingUserHandle = new UserHandle(ActivityManager.getCurrentUser());
                    } else {
                        callingUserHandle = Binder.getCallingUserHandle();
                    }
                    client = RingtonePlayer.this.new Client(iBinder, uri, callingUserHandle, audioAttributes, configuration);
                    iBinder.linkToDeath(client, 0);
                    RingtonePlayer.this.mClients.put(iBinder, client);
                } else {
                    client = RingtonePlayer.this.new Client(iBinder, uri, Binder.getCallingUserHandle(), audioAttributes, configuration);
                    iBinder.linkToDeath(client, 0);
                    RingtonePlayer.this.mClients.put(iBinder, client);
                }
            }
            client.mRingtone.setLooping(z);
            client.mRingtone.setVolume(f);
            client.mRingtone.play();
        }

        public void stop(IBinder iBinder) {
            Client client;
            if (RingtonePlayer.LOGD) {
                Log.d(RingtonePlayer.TAG, "stop(token=" + iBinder + NavigationBarInflaterView.KEY_CODE_END);
            }
            synchronized (RingtonePlayer.this.mClients) {
                client = (Client) RingtonePlayer.this.mClients.remove(iBinder);
            }
            if (client != null) {
                client.mToken.unlinkToDeath(client, 0);
                client.mRingtone.stop();
            }
        }

        public boolean isPlaying(IBinder iBinder) {
            Client client;
            if (RingtonePlayer.LOGD) {
                Log.d(RingtonePlayer.TAG, "isPlaying(token=" + iBinder + NavigationBarInflaterView.KEY_CODE_END);
            }
            synchronized (RingtonePlayer.this.mClients) {
                client = (Client) RingtonePlayer.this.mClients.get(iBinder);
            }
            if (client != null) {
                return client.mRingtone.isPlaying();
            }
            return false;
        }

        public void setPlaybackProperties(IBinder iBinder, float f, boolean z) {
            Client client;
            synchronized (RingtonePlayer.this.mClients) {
                client = (Client) RingtonePlayer.this.mClients.get(iBinder);
            }
            if (client != null) {
                client.mRingtone.setVolume(f);
                client.mRingtone.setLooping(z);
            }
        }

        public void playAsync(Uri uri, UserHandle userHandle, boolean z, AudioAttributes audioAttributes) {
            if (RingtonePlayer.LOGD) {
                Log.d(RingtonePlayer.TAG, "playAsync(uri=" + uri + ", user=" + userHandle + NavigationBarInflaterView.KEY_CODE_END);
            }
            if (Binder.getCallingUid() != 1000) {
                throw new SecurityException("Async playback only available from system UID.");
            }
            if (UserHandle.ALL.equals(userHandle)) {
                userHandle = UserHandle.SYSTEM;
            }
            NotificationPlayer notificationPlayer = RingtonePlayer.this.mAsyncPlayer;
            Context contextForUser = RingtonePlayer.this.getContextForUser(userHandle);
            RingtonePlayer ringtonePlayer = RingtonePlayer.this;
            notificationPlayer.play(contextForUser, ringtonePlayer.getAvailableUri(ringtonePlayer.getContextForUser(userHandle), uri), z, audioAttributes);
        }

        public void stopAsync() {
            if (RingtonePlayer.LOGD) {
                Log.d(RingtonePlayer.TAG, "stopAsync()");
            }
            if (Binder.getCallingUid() == 1000) {
                RingtonePlayer.this.mAsyncPlayer.stop();
                return;
            }
            throw new SecurityException("Async playback only available from system UID.");
        }

        public String getTitle(Uri uri) {
            return Ringtone.getTitle(RingtonePlayer.this.getContextForUser(Binder.getCallingUserHandle()), uri, false, false);
        }

        public ParcelFileDescriptor openRingtone(Uri uri) {
            ContentResolver contentResolver = RingtonePlayer.this.getContextForUser(Binder.getCallingUserHandle()).getContentResolver();
            if (uri.toString().startsWith(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI.toString())) {
                Cursor cursorQuery = contentResolver.query(uri, new String[]{"is_ringtone", "is_alarm", "is_notification"}, null, null, null);
                Throwable th = null;
                try {
                    if (cursorQuery.moveToFirst() && (cursorQuery.getInt(0) != 0 || cursorQuery.getInt(1) != 0 || cursorQuery.getInt(2) != 0)) {
                        try {
                            ParcelFileDescriptor parcelFileDescriptorOpenFileDescriptor = contentResolver.openFileDescriptor(uri, "r");
                            if (cursorQuery != null) {
                                cursorQuery.close();
                            }
                            return parcelFileDescriptorOpenFileDescriptor;
                        } catch (IOException e) {
                            throw new SecurityException(e);
                        }
                    }
                    if (cursorQuery != null) {
                        cursorQuery.close();
                    }
                } catch (Throwable th2) {
                    if (cursorQuery != null) {
                        if (0 != 0) {
                            try {
                                cursorQuery.close();
                            } catch (Throwable th3) {
                                th.addSuppressed(th3);
                            }
                        } else {
                            cursorQuery.close();
                        }
                    }
                    throw th2;
                }
            }
            throw new SecurityException("Uri is not ringtone, alarm, or notification: " + uri);
        }
    };

    @Override // com.android.systemui.SystemUI
    public void start() {
        this.mAsyncPlayer.setUsesWakeLock(this.mContext);
        this.mAudioService = IAudioService.Stub.asInterface(ServiceManager.getService("audio"));
        try {
            this.mAudioService.setRingtonePlayer(this.mCallback);
        } catch (RemoteException e) {
            Log.e(TAG, "Problem registering RingtonePlayer: " + e);
        }
    }

    private class Client implements IBinder.DeathRecipient {
        private final Ringtone mRingtone;
        private final IBinder mToken;

        public Client(RingtonePlayer ringtonePlayer, IBinder iBinder, Uri uri, UserHandle userHandle, AudioAttributes audioAttributes) {
            this(iBinder, uri, userHandle, audioAttributes, null);
        }

        Client(IBinder iBinder, Uri uri, UserHandle userHandle, AudioAttributes audioAttributes, VolumeShaper.Configuration configuration) {
            this.mToken = iBinder;
            this.mRingtone = new Ringtone(RingtonePlayer.this.getContextForUser(userHandle), false);
            this.mRingtone.setAudioAttributes(audioAttributes);
            this.mRingtone.setUri(uri, configuration);
        }

        @Override // android.os.IBinder.DeathRecipient
        public void binderDied() {
            if (RingtonePlayer.LOGD) {
                Log.d(RingtonePlayer.TAG, "binderDied() token=" + this.mToken);
            }
            synchronized (RingtonePlayer.this.mClients) {
                RingtonePlayer.this.mClients.remove(this.mToken);
            }
            this.mRingtone.stop();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Context getContextForUser(UserHandle userHandle) {
        try {
            return this.mContext.createPackageContextAsUser(this.mContext.getPackageName(), 0, userHandle);
        } catch (PackageManager.NameNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:12:0x0060  */
    public Uri getAvailableUri(Context context, Uri uri) {
        Uri uri2;
        if (!KeyguardUtils.isSystemFbeMode(context)) {
            uri2 = null;
        } else if (Settings.System.DEFAULT_NOTIFICATION_URI != null && Settings.System.DEFAULT_NOTIFICATION_URI.equals(uri)) {
            uri2 = Uri.parse("file://" + Prefs.getString(context, NotificationConstants.NOTIFICATION_SOUND_PATH, "/system/media/audio/notifications/notification_008.ogg"));
        } else {
            String string = Prefs.getString(context, NotificationConstants.MEDIA_AUDIO_PATH + uri, null);
            if (TextUtils.isEmpty(string)) {
                uri2 = null;
            } else {
                uri2 = Uri.parse("file://" + string);
            }
        }
        return uri2 != null ? uri2 : uri;
    }

    @Override // com.android.systemui.SystemUI
    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        printWriter.println("Clients:");
        synchronized (this.mClients) {
            for (Client client : this.mClients.values()) {
                printWriter.print("  mToken=");
                printWriter.print(client.mToken);
                printWriter.print(" mUri=");
                printWriter.println(client.mRingtone.getUri());
            }
        }
    }
}
