package com.android.systemui.statusbar;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.AsyncTask;
import android.os.Handler;
import android.os.Trace;
import android.provider.DeviceConfig;
import android.support.v4.media.MediaMetadataCompat;
import android.util.ArraySet;
import android.util.Log;
import android.widget.ImageView;
import androidx.core.app.NotificationCompat;
import com.android.internal.config.sysui.SystemUiDeviceConfigFlags;
import com.android.internal.statusbar.NotificationVisibility;
import com.android.systemui.Dependency;
import com.android.systemui.Dumpable;
import com.android.systemui.Interpolators;
import com.android.systemui.colorextraction.SysuiColorExtractor;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.statusbar.notification.NotificationEntryListener;
import com.android.systemui.statusbar.notification.NotificationEntryManager;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.android.systemui.statusbar.phone.BiometricUnlockController;
import com.android.systemui.statusbar.phone.ScrimController;
import com.android.systemui.statusbar.phone.ScrimState;
import com.android.systemui.statusbar.phone.ShadeController;
import com.android.systemui.statusbar.phone.StatusBarWindowController;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.systemui.keyguard.view.KeyguardFakeAppLayer;
import com.coloros.systemui.keyguard.wallpaper.ILockScreenWallpaper;
import dagger.Lazy;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;

/* JADX INFO: loaded from: classes2.dex */
@Singleton
public class NotificationMediaManager implements Dumpable {
    public static boolean DEBUG_MEDIA = false;
    private static final String TAG = "NotificationMediaManager";
    private BackDropView mBackdrop;
    private ImageView mBackdropBack;
    private ImageView mBackdropFront;
    private BiometricUnlockController mBiometricUnlockController;
    private final Context mContext;
    private NotificationEntryManager mEntryManager;
    private ILockScreenWallpaper mLockscreenWallpaper;
    private final MediaArtworkProcessor mMediaArtworkProcessor;
    private MediaController mMediaController;
    private MediaMetadata mMediaMetadata;
    private String mMediaNotificationKey;
    private final MediaSessionManager mMediaSessionManager;
    protected NotificationPresenter mPresenter;
    private ScrimController mScrimController;
    private Lazy<ShadeController> mShadeController;
    private boolean mShowCompactMediaSeekbar;
    private Lazy<StatusBarWindowController> mStatusBarWindowController;
    private final StatusBarStateController mStatusBarStateController = (StatusBarStateController) Dependency.get(StatusBarStateController.class);
    private final SysuiColorExtractor mColorExtractor = (SysuiColorExtractor) Dependency.get(SysuiColorExtractor.class);
    private final KeyguardMonitor mKeyguardMonitor = (KeyguardMonitor) Dependency.get(KeyguardMonitor.class);
    private final Handler mHandler = (Handler) Dependency.get(Dependency.MAIN_HANDLER);
    private final Set<AsyncTask<?, ?, ?>> mProcessArtworkTasks = new ArraySet();
    private final DeviceConfig.OnPropertiesChangedListener mPropertiesChangedListener = new DeviceConfig.OnPropertiesChangedListener() { // from class: com.android.systemui.statusbar.NotificationMediaManager.1
        public void onPropertiesChanged(DeviceConfig.Properties properties) {
            for (String str : properties.getKeyset()) {
                if (SystemUiDeviceConfigFlags.COMPACT_MEDIA_SEEKBAR_ENABLED.equals(str)) {
                    String string = properties.getString(str, (String) null);
                    if (NotificationMediaManager.DEBUG_MEDIA) {
                        Log.v(NotificationMediaManager.TAG, "DEBUG_MEDIA: compact media seekbar flag updated: " + string);
                    }
                    NotificationMediaManager.this.mShowCompactMediaSeekbar = "true".equals(string);
                }
            }
        }
    };
    private final MediaController.Callback mMediaListener = new MediaController.Callback() { // from class: com.android.systemui.statusbar.NotificationMediaManager.2
        @Override // android.media.session.MediaController.Callback
        public void onPlaybackStateChanged(PlaybackState playbackState) {
            super.onPlaybackStateChanged(playbackState);
            if (NotificationMediaManager.DEBUG_MEDIA) {
                Log.v(NotificationMediaManager.TAG, "DEBUG_MEDIA: onPlaybackStateChanged: " + playbackState);
            }
            if (playbackState != null) {
                if (!NotificationMediaManager.this.isPlaybackActive(playbackState.getState())) {
                    NotificationMediaManager.this.clearCurrentMediaNotification();
                }
                NotificationMediaManager.this.dispatchUpdateMediaMetaData(true, true);
            }
        }

        @Override // android.media.session.MediaController.Callback
        public void onMetadataChanged(MediaMetadata mediaMetadata) {
            super.onMetadataChanged(mediaMetadata);
            if (NotificationMediaManager.DEBUG_MEDIA) {
                Log.v(NotificationMediaManager.TAG, "DEBUG_MEDIA: onMetadataChanged: " + mediaMetadata);
            }
            NotificationMediaManager.this.mMediaArtworkProcessor.clearCache();
            NotificationMediaManager.this.mMediaMetadata = mediaMetadata;
            NotificationMediaManager.this.dispatchUpdateMediaMetaData(true, true);
        }
    };
    private List<String> mMediaNotificationKeys = new ArrayList();
    protected final Runnable mHideBackdropFront = new Runnable() { // from class: com.android.systemui.statusbar.NotificationMediaManager.4
        @Override // java.lang.Runnable
        public void run() {
            if (NotificationMediaManager.DEBUG_MEDIA) {
                Log.v(NotificationMediaManager.TAG, "DEBUG_MEDIA: removing fade layer");
            }
            NotificationMediaManager.this.mBackdropFront.setVisibility(4);
            NotificationMediaManager.this.mBackdropFront.animate().cancel();
            NotificationMediaManager.this.mBackdropFront.setImageDrawable(null);
        }
    };
    private final ArrayList<MediaListener> mMediaListeners = new ArrayList<>();

    public interface MediaListener {
        void onMetadataOrStateChanged(MediaMetadata mediaMetadata, int i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isPlaybackActive(int i) {
        return (i == 1 || i == 7 || i == 0) ? false : true;
    }

    @Inject
    public NotificationMediaManager(Context context, Lazy<ShadeController> lazy, Lazy<StatusBarWindowController> lazy2, NotificationEntryManager notificationEntryManager, MediaArtworkProcessor mediaArtworkProcessor) {
        this.mContext = context;
        this.mMediaArtworkProcessor = mediaArtworkProcessor;
        this.mMediaSessionManager = (MediaSessionManager) this.mContext.getSystemService("media_session");
        this.mShadeController = lazy;
        this.mStatusBarWindowController = lazy2;
        this.mEntryManager = notificationEntryManager;
        notificationEntryManager.addNotificationEntryListener(new NotificationEntryListener() { // from class: com.android.systemui.statusbar.NotificationMediaManager.3
            @Override // com.android.systemui.statusbar.notification.NotificationEntryListener
            public void onEntryRemoved(NotificationEntry notificationEntry, NotificationVisibility notificationVisibility, boolean z) {
                NotificationMediaManager.this.onNotificationRemoved(notificationEntry.key);
            }
        });
        this.mShowCompactMediaSeekbar = "true".equals(DeviceConfig.getProperty("systemui", SystemUiDeviceConfigFlags.COMPACT_MEDIA_SEEKBAR_ENABLED));
        DeviceConfig.addOnPropertiesChangedListener("systemui", this.mContext.getMainExecutor(), this.mPropertiesChangedListener);
    }

    public void setUpWithPresenter(NotificationPresenter notificationPresenter) {
        this.mPresenter = notificationPresenter;
    }

    public void onNotificationRemoved(String str) {
        if (str.equals(this.mMediaNotificationKey)) {
            clearCurrentMediaNotification();
            dispatchUpdateMediaMetaData(true, true);
        }
        if (ColorOSFeatureOption.isColorOSStyle() && this.mMediaNotificationKeys.contains(str)) {
            this.mMediaNotificationKeys.remove(str);
        }
    }

    public String getMediaNotificationKey() {
        return this.mMediaNotificationKey;
    }

    public MediaMetadata getMediaMetadata() {
        return this.mMediaMetadata;
    }

    public boolean getShowCompactMediaSeekbar() {
        return this.mShowCompactMediaSeekbar;
    }

    public Icon getMediaIcon() {
        if (this.mMediaNotificationKey == null) {
            return null;
        }
        synchronized (this.mEntryManager.getNotificationData()) {
            NotificationEntry notificationEntry = this.mEntryManager.getNotificationData().get(this.mMediaNotificationKey);
            if (notificationEntry != null && notificationEntry.expandedIcon != null) {
                return notificationEntry.expandedIcon.getSourceIcon();
            }
            return null;
        }
    }

    public void addCallback(MediaListener mediaListener) {
        this.mMediaListeners.add(mediaListener);
        mediaListener.onMetadataOrStateChanged(this.mMediaMetadata, getMediaControllerPlaybackState(this.mMediaController));
    }

    public void removeCallback(MediaListener mediaListener) {
        this.mMediaListeners.remove(mediaListener);
    }

    public void findAndUpdateMediaNotifications() {
        boolean z;
        NotificationEntry notificationEntry;
        MediaController mediaController;
        MediaSession.Token token;
        synchronized (this.mEntryManager.getNotificationData()) {
            ArrayList<NotificationEntry> activeNotifications = this.mEntryManager.getNotificationData().getActiveNotifications();
            int size = activeNotifications.size();
            z = false;
            int i = 0;
            while (true) {
                if (i >= size) {
                    notificationEntry = null;
                    mediaController = null;
                    break;
                }
                notificationEntry = activeNotifications.get(i);
                if (notificationEntry.isMediaNotification() && (token = (MediaSession.Token) notificationEntry.notification.getNotification().extras.getParcelable(NotificationCompat.EXTRA_MEDIA_SESSION)) != null) {
                    mediaController = new MediaController(this.mContext, token);
                    if (3 == getMediaControllerPlaybackState(mediaController)) {
                        if (!DEBUG_MEDIA) {
                            break;
                        }
                        Log.v(TAG, "DEBUG_MEDIA: found mediastyle controller matching " + notificationEntry.notification.getKey());
                        break;
                    }
                }
                i++;
            }
            if (notificationEntry == null && this.mMediaSessionManager != null) {
                for (MediaController mediaController2 : this.mMediaSessionManager.getActiveSessionsForUser(null, -1)) {
                    if (3 == getMediaControllerPlaybackState(mediaController2)) {
                        String packageName = mediaController2.getPackageName();
                        for (int i2 = 0; i2 < size; i2++) {
                            NotificationEntry notificationEntry2 = activeNotifications.get(i2);
                            if (notificationEntry2.notification.getPackageName().equals(packageName)) {
                                if (DEBUG_MEDIA) {
                                    Log.v(TAG, "DEBUG_MEDIA: found controller matching " + notificationEntry2.notification.getKey());
                                }
                                mediaController = mediaController2;
                                notificationEntry = notificationEntry2;
                                break;
                            }
                        }
                    }
                }
            }
            if (mediaController != null && !sameSessions(this.mMediaController, mediaController)) {
                clearCurrentMediaNotificationSession();
                this.mMediaController = mediaController;
                this.mMediaController.registerCallback(this.mMediaListener);
                this.mMediaMetadata = this.mMediaController.getMetadata();
                if (DEBUG_MEDIA) {
                    Log.v(TAG, "DEBUG_MEDIA: insert listener, found new controller: " + this.mMediaController + ", receive metadata: " + this.mMediaMetadata);
                }
                z = true;
            }
            if (notificationEntry != null && !notificationEntry.notification.getKey().equals(this.mMediaNotificationKey)) {
                this.mMediaNotificationKey = notificationEntry.notification.getKey();
                if (DEBUG_MEDIA) {
                    Log.v(TAG, "DEBUG_MEDIA: Found new media notification: key=" + this.mMediaNotificationKey);
                }
            }
        }
        if (z) {
            this.mEntryManager.updateNotifications();
        }
        dispatchUpdateMediaMetaData(z, true);
    }

    public void findAndUpdateMediaNotificationsCustom() {
        NotificationEntry notificationEntry;
        MediaController mediaController;
        boolean z;
        MediaSession.Token token;
        int mediaControllerPlaybackState;
        synchronized (this.mEntryManager.getNotificationData()) {
            ArrayList<NotificationEntry> activeNotifications = this.mEntryManager.getNotificationData().getActiveNotifications();
            int size = activeNotifications.size();
            int i = 0;
            while (true) {
                if (i >= size) {
                    notificationEntry = null;
                    mediaController = null;
                    break;
                }
                notificationEntry = activeNotifications.get(i);
                if (notificationEntry.isMediaNotification() && (token = (MediaSession.Token) notificationEntry.notification.getNotification().extras.getParcelable(NotificationCompat.EXTRA_MEDIA_SESSION)) != null && (3 == (mediaControllerPlaybackState = getMediaControllerPlaybackState((mediaController = new MediaController(this.mContext, token)))) || 6 == mediaControllerPlaybackState)) {
                    if (!DEBUG_MEDIA) {
                        break;
                    }
                    Log.v(TAG, "DEBUG_MEDIA: found mediastyle controller matching " + notificationEntry.notification.getKey());
                    break;
                }
                i++;
            }
            if (this.mMediaSessionManager != null) {
                for (MediaController mediaController2 : this.mMediaSessionManager.getActiveSessionsForUser(null, -1)) {
                    int mediaControllerPlaybackState2 = getMediaControllerPlaybackState(mediaController2);
                    if (DEBUG_MEDIA) {
                        Log.v(TAG, "DEBUG_MEDIA: MediaController pkg:" + mediaController2.getPackageName() + ",state:" + mediaControllerPlaybackState2);
                    }
                    if (3 == mediaControllerPlaybackState2 || 6 == mediaControllerPlaybackState2) {
                        String packageName = mediaController2.getPackageName();
                        MediaController mediaController3 = mediaController;
                        NotificationEntry notificationEntry2 = notificationEntry;
                        for (int i2 = 0; i2 < size; i2++) {
                            NotificationEntry notificationEntry3 = activeNotifications.get(i2);
                            if (notificationEntry3.notification.getPackageName().equals(packageName) && notificationEntry3.notification.getNotification().contentView != null) {
                                if (DEBUG_MEDIA) {
                                    Log.v(TAG, "DEBUG_MEDIA: found controller matching " + notificationEntry3.notification.getKey());
                                }
                                if (notificationEntry2 == null) {
                                    mediaController3 = mediaController2;
                                    notificationEntry2 = notificationEntry3;
                                }
                                if (!this.mMediaNotificationKeys.contains(notificationEntry3.notification.getKey())) {
                                    this.mMediaNotificationKeys.add(notificationEntry3.notification.getKey());
                                }
                            }
                        }
                        notificationEntry = notificationEntry2;
                        mediaController = mediaController3;
                    }
                }
            }
            if (mediaController == null || sameSessions(this.mMediaController, mediaController)) {
                z = false;
            } else {
                clearCurrentMediaNotificationSession();
                this.mMediaController = mediaController;
                this.mMediaController.registerCallback(this.mMediaListener);
                this.mMediaMetadata = this.mMediaController.getMetadata();
                if (DEBUG_MEDIA) {
                    Log.v(TAG, "DEBUG_MEDIA: insert listener, found new controller: " + this.mMediaController + ", receive metadata: " + this.mMediaMetadata);
                }
                z = true;
            }
            if (notificationEntry != null && !notificationEntry.notification.getKey().equals(this.mMediaNotificationKey)) {
                this.mMediaNotificationKey = notificationEntry.notification.getKey();
                if (DEBUG_MEDIA) {
                    Log.v(TAG, "DEBUG_MEDIA: Found new media notification: key=" + this.mMediaNotificationKey);
                }
            }
        }
        if (z) {
            this.mEntryManager.updateNotifications();
        }
        dispatchUpdateMediaMetaData(z, true);
    }

    public void clearCurrentMediaNotification() {
        this.mMediaNotificationKey = null;
        clearCurrentMediaNotificationSession();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void dispatchUpdateMediaMetaData(boolean z, boolean z2) {
        NotificationPresenter notificationPresenter;
        if (!ColorOSFeatureOption.isColorOSStyle() && (notificationPresenter = this.mPresenter) != null) {
            notificationPresenter.updateMediaMetaData(z, z2);
        }
        int mediaControllerPlaybackState = getMediaControllerPlaybackState(this.mMediaController);
        ArrayList arrayList = new ArrayList(this.mMediaListeners);
        for (int i = 0; i < arrayList.size(); i++) {
            ((MediaListener) arrayList.get(i)).onMetadataOrStateChanged(this.mMediaMetadata, mediaControllerPlaybackState);
        }
    }

    @Override // com.android.systemui.Dumpable
    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        printWriter.print("    mMediaSessionManager=");
        printWriter.println(this.mMediaSessionManager);
        printWriter.print("    mMediaNotificationKey=");
        printWriter.println(this.mMediaNotificationKey);
        printWriter.print("    mMediaController=");
        printWriter.print(this.mMediaController);
        if (this.mMediaController != null) {
            printWriter.print(" state=" + this.mMediaController.getPlaybackState());
        }
        printWriter.println();
        printWriter.print("    mMediaMetadata=");
        printWriter.print(this.mMediaMetadata);
        if (this.mMediaMetadata != null) {
            printWriter.print(" title=" + ((Object) this.mMediaMetadata.getText("android.media.metadata.TITLE")));
        }
        printWriter.println();
    }

    private boolean sameSessions(MediaController mediaController, MediaController mediaController2) {
        if (mediaController == mediaController2) {
            return true;
        }
        if (mediaController == null) {
            return false;
        }
        return mediaController.controlsSameSession(mediaController2);
    }

    private int getMediaControllerPlaybackState(MediaController mediaController) {
        PlaybackState playbackState;
        if (mediaController == null || (playbackState = mediaController.getPlaybackState()) == null) {
            return 0;
        }
        return playbackState.getState();
    }

    private void clearCurrentMediaNotificationSession() {
        this.mMediaArtworkProcessor.clearCache();
        this.mMediaMetadata = null;
        if (this.mMediaController != null) {
            if (DEBUG_MEDIA) {
                Log.v(TAG, "DEBUG_MEDIA: Disconnecting from old controller: " + this.mMediaController.getPackageName());
            }
            this.mMediaController.unregisterCallback(this.mMediaListener);
        }
        this.mMediaController = null;
    }

    public void updateMediaMetaData(boolean z, boolean z2) {
        Bitmap bitmap;
        Trace.beginSection("StatusBar#updateMediaMetaData");
        if (this.mBackdrop == null) {
            Trace.endSection();
            return;
        }
        BiometricUnlockController biometricUnlockController = this.mBiometricUnlockController;
        boolean z3 = biometricUnlockController != null && biometricUnlockController.isWakeAndUnlock();
        if (this.mKeyguardMonitor.isLaunchTransitionFadingAway() || z3) {
            this.mBackdrop.setVisibility(8);
            this.mBackdropBack.setImageDrawable(null);
            StatusBarWindowController statusBarWindowController = this.mStatusBarWindowController.get();
            if (statusBarWindowController != null) {
                statusBarWindowController.setBackdropShowing(false);
            }
            Trace.endSection();
            return;
        }
        MediaMetadata mediaMetadata = getMediaMetadata();
        if (DEBUG_MEDIA) {
            Log.v(TAG, "DEBUG_MEDIA: updating album art for notification " + getMediaNotificationKey() + " metadata=" + mediaMetadata + " metaDataChanged=" + z + " state=" + this.mStatusBarStateController.getState());
        }
        if (ColorOSFeatureOption.isColorOSStyle()) {
            finishUpdateMediaMetaData(z, z2, null);
        } else {
            if (mediaMetadata != null) {
                Bitmap bitmap2 = mediaMetadata.getBitmap(MediaMetadataCompat.METADATA_KEY_ART);
                bitmap = bitmap2 == null ? mediaMetadata.getBitmap(MediaMetadataCompat.METADATA_KEY_ALBUM_ART) : bitmap2;
            } else {
                bitmap = null;
            }
            if (z) {
                Iterator<AsyncTask<?, ?, ?>> it = this.mProcessArtworkTasks.iterator();
                while (it.hasNext()) {
                    it.next().cancel(true);
                }
                this.mProcessArtworkTasks.clear();
            }
            if (bitmap != null) {
                this.mProcessArtworkTasks.add(new ProcessArtworkTask(this, z, z2).execute(bitmap));
            } else {
                finishUpdateMediaMetaData(z, z2, null);
            }
        }
        Trace.endSection();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:21:0x0034  */
    public void finishUpdateMediaMetaData(boolean z, boolean z2, Bitmap bitmap) {
        boolean z3;
        BiometricUnlockController biometricUnlockController;
        Drawable bitmapDrawable = bitmap != null ? new BitmapDrawable(this.mBackdropBack.getResources(), bitmap) : null;
        boolean z4 = bitmapDrawable != null;
        if (bitmapDrawable != null) {
            z3 = false;
        } else {
            ILockScreenWallpaper iLockScreenWallpaper = this.mLockscreenWallpaper;
            Drawable drawable = iLockScreenWallpaper != null ? iLockScreenWallpaper.getDrawable() : null;
            if (drawable != null) {
                Drawable drawable2 = drawable;
                z3 = this.mStatusBarStateController.getState() == 1;
                bitmapDrawable = drawable2;
            } else {
                z3 = false;
            }
        }
        ShadeController shadeController = this.mShadeController.get();
        StatusBarWindowController statusBarWindowController = this.mStatusBarWindowController.get();
        boolean z5 = shadeController != null && shadeController.isOccluded();
        boolean z6 = bitmapDrawable != null;
        this.mColorExtractor.setHasMediaArtwork(z4);
        ScrimController scrimController = this.mScrimController;
        if (scrimController != null) {
            scrimController.setHasBackdrop(z6);
        }
        if (z6 && ((this.mStatusBarStateController.getState() != 0 || z3) && (biometricUnlockController = this.mBiometricUnlockController) != null && biometricUnlockController.getMode() != 2 && !z5)) {
            if (this.mBackdrop.getVisibility() != 0) {
                this.mBackdrop.setVisibility(0);
                if (z2) {
                    this.mBackdrop.setAlpha(0.0f);
                    this.mBackdrop.animate().alpha(1.0f);
                } else {
                    this.mBackdrop.animate().cancel();
                    this.mBackdrop.setAlpha(1.0f);
                }
                if (statusBarWindowController != null) {
                    statusBarWindowController.setBackdropShowing(true);
                }
                if (DEBUG_MEDIA) {
                    Log.v(TAG, "DEBUG_MEDIA: Fading in album artwork");
                }
                z = true;
            }
            if (z) {
                if (!z2) {
                    this.mBackdrop.animate().cancel();
                }
                if (this.mBackdropBack.getDrawable() != null) {
                    this.mBackdropFront.setImageDrawable(this.mBackdropBack.getDrawable().getConstantState().newDrawable(this.mBackdropFront.getResources()).mutate());
                    this.mBackdropFront.setAlpha(1.0f);
                    this.mBackdropFront.setVisibility(0);
                } else {
                    this.mBackdropFront.setVisibility(4);
                }
                this.mBackdropBack.setImageDrawable(bitmapDrawable);
                if (this.mBackdropFront.getVisibility() == 0) {
                    if (DEBUG_MEDIA) {
                        Log.v(TAG, "DEBUG_MEDIA: Crossfading album artwork from " + this.mBackdropFront.getDrawable() + " to " + this.mBackdropBack.getDrawable());
                    }
                    this.mBackdropFront.animate().setDuration(250L).alpha(0.0f).withEndAction(this.mHideBackdropFront);
                    return;
                }
                return;
            }
            return;
        }
        if (this.mBackdrop.getVisibility() != 8) {
            if (DEBUG_MEDIA) {
                Log.v(TAG, "DEBUG_MEDIA: Fading out album artwork");
            }
            boolean z7 = (shadeController == null || !shadeController.isDozing() || ScrimState.AOD.getAnimateChange()) ? false : true;
            BiometricUnlockController biometricUnlockController2 = this.mBiometricUnlockController;
            if ((biometricUnlockController2 != null && biometricUnlockController2.getMode() == 2) || z5 || z7 || KeyguardFakeAppLayer.getInstance(this.mContext).unlockWithoutTransition()) {
                this.mBackdrop.setVisibility(8);
                this.mBackdropBack.setImageDrawable(null);
                if (statusBarWindowController != null) {
                    statusBarWindowController.setBackdropShowing(false);
                    return;
                }
                return;
            }
            if (statusBarWindowController != null) {
                statusBarWindowController.setBackdropShowing(false);
            }
            this.mBackdrop.animate().alpha(0.0f).setInterpolator(Interpolators.ACCELERATE_DECELERATE).setDuration(300L).setStartDelay(0L).withEndAction(new Runnable() { // from class: com.android.systemui.statusbar.-$$Lambda$NotificationMediaManager$5ApBYxWBRgBH6AkWUHgwLiCFqEk
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$finishUpdateMediaMetaData$0$NotificationMediaManager();
                }
            });
            if (this.mKeyguardMonitor.isKeyguardFadingAway()) {
                this.mBackdrop.animate().setDuration(this.mKeyguardMonitor.getKeyguardFadingAwayDuration() / 3).setStartDelay(this.mKeyguardMonitor.getKeyguardFadingAwayDelay()).setInterpolator(Interpolators.DECELERATE_QUINT).start();
            }
        }
    }

    public /* synthetic */ void lambda$finishUpdateMediaMetaData$0$NotificationMediaManager() {
        this.mBackdrop.setVisibility(8);
        this.mBackdropFront.animate().cancel();
        this.mBackdropBack.setImageDrawable(null);
        this.mHandler.post(this.mHideBackdropFront);
    }

    public void setup(BackDropView backDropView, ImageView imageView, ImageView imageView2, ScrimController scrimController, ILockScreenWallpaper iLockScreenWallpaper) {
        this.mBackdrop = backDropView;
        this.mBackdropFront = imageView;
        this.mBackdropBack = imageView2;
        this.mScrimController = scrimController;
        this.mLockscreenWallpaper = iLockScreenWallpaper;
    }

    public void setBiometricUnlockController(BiometricUnlockController biometricUnlockController) {
        this.mBiometricUnlockController = biometricUnlockController;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Bitmap processArtwork(Bitmap bitmap) {
        return this.mMediaArtworkProcessor.processArtwork(this.mContext, bitmap);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void removeTask(AsyncTask<?, ?, ?> asyncTask) {
        this.mProcessArtworkTasks.remove(asyncTask);
    }

    private static final class ProcessArtworkTask extends AsyncTask<Bitmap, Void, Bitmap> {
        private final boolean mAllowEnterAnimation;
        private final WeakReference<NotificationMediaManager> mManagerRef;
        private final boolean mMetaDataChanged;

        ProcessArtworkTask(NotificationMediaManager notificationMediaManager, boolean z, boolean z2) {
            this.mManagerRef = new WeakReference<>(notificationMediaManager);
            this.mMetaDataChanged = z;
            this.mAllowEnterAnimation = z2;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public Bitmap doInBackground(Bitmap... bitmapArr) {
            NotificationMediaManager notificationMediaManager = this.mManagerRef.get();
            if (notificationMediaManager == null || bitmapArr.length == 0 || isCancelled()) {
                return null;
            }
            if (!bitmapArr[0].isRecycled()) {
                return notificationMediaManager.processArtwork(bitmapArr[0]);
            }
            Log.w(NotificationMediaManager.TAG, "Why the bitmap is isRecycled ? system ui code has no logic to do it");
            return null;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(Bitmap bitmap) {
            NotificationMediaManager notificationMediaManager = this.mManagerRef.get();
            if (notificationMediaManager == null || isCancelled()) {
                return;
            }
            notificationMediaManager.removeTask(this);
            notificationMediaManager.finishUpdateMediaMetaData(this.mMetaDataChanged, this.mAllowEnterAnimation, bitmap);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onCancelled(Bitmap bitmap) {
            if (bitmap != null) {
                bitmap.recycle();
            }
            NotificationMediaManager notificationMediaManager = this.mManagerRef.get();
            if (notificationMediaManager != null) {
                notificationMediaManager.removeTask(this);
            }
        }
    }

    public boolean isMediaNotification(NotificationEntry notificationEntry) {
        return notificationEntry.isMediaNotification() || this.mMediaNotificationKeys.contains(notificationEntry.notification.getKey());
    }
}
