package com.coloros.systemui.volume;

import android.app.NotificationManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.ContentObserver;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.AudioSystem;
import android.media.IAudioService;
import android.media.IVolumeController;
import android.media.VolumePolicy;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.net.Uri;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.UserHandle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.Settings;
import android.service.notification.Condition;
import android.service.notification.ZenModeConfig;
import android.text.TextUtils;
import android.util.ArrayMap;
import android.util.Log;
import android.view.accessibility.AccessibilityManager;
import androidx.mediarouter.media.SystemMediaRouteProvider;
import com.android.internal.annotations.GuardedBy;
import com.android.settingslib.volume.MediaSessions;
import com.android.systemui.Dumpable;
import com.android.systemui.R;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.plugins.ColorVolumeDialogController;
import com.android.systemui.qs.tiles.DndTile;
import com.android.systemui.statusbar.phone.StatusBar;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.ResourceUtil;
import com.coloros.systemui.common.receiver.IReceiverListener;
import com.coloros.systemui.common.receiver.SystemDialogReceiver;
import com.coloros.systemui.notification.usb.UsbService;
import com.oppo.os.LinearmotorVibrator;
import com.oppo.os.WaveformEffect;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import javax.inject.Inject;
import javax.inject.Singleton;

/* JADX INFO: loaded from: classes2.dex */
@Singleton
public class ColorVolumeDialogControllerImpl implements ColorVolumeDialogController, Dumpable {
    private static final String ACTION_VOLUME_BOOST = "oppo.media.volume_boost";
    private static final int DYNAMIC_STREAM_START_INDEX = 100;
    private static final AudioAttributes SONIFICIATION_VIBRATION_ATTRIBUTES = new AudioAttributes.Builder().setContentType(4).setUsage(13).build();
    static final ArrayMap<Integer, Integer> STREAMS = new ArrayMap<>();
    private static final String TAG = "ColorVolumeDialogControllerImpl";
    private static final int TOUCH_FEEDBACK_TIMEOUT_MS = 1000;
    private static final int VIBRATE_HINT_DURATION = 50;
    private static final String VOLUME_BOOST_KEY = "volume_boost";
    private AudioManager mAudio;
    private IAudioService mAudioService;
    private final Context mContext;
    private boolean mDestroyed;
    private final boolean mHasVibrator;
    private long mLastToggledRingerOn;
    private final MediaSessions mMediaSessions;
    private final NotificationManager mNoMan;
    private final NotificationManager mNotificationManager;
    private final SettingObserver mObserver;
    private boolean mShowA11yStream;
    private boolean mShowSafetyWarning;
    private boolean mShowVolumeDialog;
    protected StatusBar mStatusBar;

    @GuardedBy({"this"})
    private UserActivityListener mUserActivityListener;
    private final Vibrator mVibrator;
    private VolumePolicy mVolumePolicy;
    private final W mWorker;
    private final HandlerThread mWorkerThread;
    protected C mCallbacks = new C();
    private final ColorVolumeDialogController.State mState = new ColorVolumeDialogController.State();
    private final MediaSessionsCallbacks mMediaSessionsCallbacksW = new MediaSessionsCallbacks();
    private boolean userSwitch = false;
    private boolean mShowDndTile = true;
    private IReceiverListener mSystemDialogListener = new IReceiverListener() { // from class: com.coloros.systemui.volume.-$$Lambda$ColorVolumeDialogControllerImpl$fDlq_7nhb41GJxvaAXJ_oJymsdA
        @Override // com.coloros.systemui.common.receiver.IReceiverListener
        public final void onReceive(Context context, Intent intent) {
            this.f$0.lambda$new$0$ColorVolumeDialogControllerImpl(context, intent);
        }
    };
    protected final VC mVolumeController = new VC();
    private ColorVolumeDialogReceiver mColorVolumeDialogReceiver = new ColorVolumeDialogReceiver() { // from class: com.coloros.systemui.volume.ColorVolumeDialogControllerImpl.1
        @Override // com.coloros.systemui.common.receiver.AbstractReceiver
        protected void onReceive(Context context, Intent intent) {
            super.onReceive(context, intent);
            String action = intent.getAction();
            if (TextUtils.isEmpty(action)) {
                return;
            }
            boolean zUpdateEffectsSuppressorW = true;
            if (action.equals(SystemMediaRouteProvider.LegacyImpl.VolumeChangeReceiver.VOLUME_CHANGED_ACTION)) {
                int intExtra = intent.getIntExtra(SystemMediaRouteProvider.LegacyImpl.VolumeChangeReceiver.EXTRA_VOLUME_STREAM_TYPE, -1);
                int intExtra2 = intent.getIntExtra(SystemMediaRouteProvider.LegacyImpl.VolumeChangeReceiver.EXTRA_VOLUME_STREAM_VALUE, -1);
                int intExtra3 = intent.getIntExtra("android.media.EXTRA_PREV_VOLUME_STREAM_VALUE", -1);
                LogUtil.normal(LogUtil.TAG_VOLUME, this.TAG, "onReceive VOLUME_CHANGED_ACTION stream=" + intExtra + " level=" + intExtra2 + " oldLevel=" + intExtra3);
                zUpdateEffectsSuppressorW = ColorVolumeDialogControllerImpl.this.updateStreamLevelW(intExtra, intExtra2);
                if (zUpdateEffectsSuppressorW) {
                    ColorVolumeDialogControllerImpl.this.mCallbacks.onStateChanged(ColorVolumeDialogControllerImpl.this.mState, intExtra);
                    return;
                }
            } else if (action.equals("android.media.STREAM_DEVICES_CHANGED_ACTION")) {
                int intExtra4 = intent.getIntExtra(SystemMediaRouteProvider.LegacyImpl.VolumeChangeReceiver.EXTRA_VOLUME_STREAM_TYPE, -1);
                int intExtra5 = intent.getIntExtra("android.media.EXTRA_VOLUME_STREAM_DEVICES", -1);
                int intExtra6 = intent.getIntExtra("android.media.EXTRA_PREV_VOLUME_STREAM_DEVICES", -1);
                LogUtil.normal(LogUtil.TAG_VOLUME, this.TAG, "onReceive STREAM_DEVICES_CHANGED_ACTION stream=" + intExtra4 + " devices=" + intExtra5 + " oldDevices=" + intExtra6);
                zUpdateEffectsSuppressorW = ColorVolumeDialogControllerImpl.this.checkRoutedToBluetoothW(intExtra4) | ColorVolumeDialogControllerImpl.this.onVolumeChangedW(intExtra4, 0);
            } else if (action.equals("android.media.RINGER_MODE_CHANGED")) {
                int intExtra7 = intent.getIntExtra("android.media.EXTRA_RINGER_MODE", -1);
                if (this.mReceiver.isInitialStickyBroadcast()) {
                    ColorVolumeDialogControllerImpl.this.mState.ringerModeExternal = intExtra7;
                }
                LogUtil.normal(LogUtil.TAG_VOLUME, this.TAG, "onReceive RINGER_MODE_CHANGED_ACTION rm=" + Util.ringerModeToString(intExtra7));
                zUpdateEffectsSuppressorW = ColorVolumeDialogControllerImpl.this.updateRingerModeExternalW(intExtra7);
            } else if (action.equals("android.media.INTERNAL_RINGER_MODE_CHANGED_ACTION")) {
                int intExtra8 = intent.getIntExtra("android.media.EXTRA_RINGER_MODE", -1);
                if (this.mReceiver.isInitialStickyBroadcast()) {
                    ColorVolumeDialogControllerImpl.this.mState.ringerModeInternal = intExtra8;
                }
                LogUtil.normal(LogUtil.TAG_VOLUME, this.TAG, "onReceive INTERNAL_RINGER_MODE_CHANGED_ACTION rm=" + Util.ringerModeToString(intExtra8));
                zUpdateEffectsSuppressorW = ColorVolumeDialogControllerImpl.this.updateRingerModeInternalW(intExtra8);
            } else if (action.equals("android.media.STREAM_MUTE_CHANGED_ACTION")) {
                int intExtra9 = intent.getIntExtra(SystemMediaRouteProvider.LegacyImpl.VolumeChangeReceiver.EXTRA_VOLUME_STREAM_TYPE, -1);
                boolean booleanExtra = intent.getBooleanExtra("android.media.EXTRA_STREAM_VOLUME_MUTED", false);
                LogUtil.normal(LogUtil.TAG_VOLUME, this.TAG, "onReceive STREAM_MUTE_CHANGED_ACTION stream=" + intExtra9 + " muted=" + booleanExtra);
                zUpdateEffectsSuppressorW = ColorVolumeDialogControllerImpl.this.updateStreamMuteW(intExtra9, booleanExtra);
            } else if (action.equals("android.os.action.ACTION_EFFECTS_SUPPRESSOR_CHANGED")) {
                LogUtil.internal(LogUtil.TAG_VOLUME, this.TAG, "onReceive ACTION_EFFECTS_SUPPRESSOR_CHANGED");
                ColorVolumeDialogControllerImpl colorVolumeDialogControllerImpl = ColorVolumeDialogControllerImpl.this;
                zUpdateEffectsSuppressorW = colorVolumeDialogControllerImpl.updateEffectsSuppressorW(colorVolumeDialogControllerImpl.mNoMan.getEffectsSuppressor());
            } else {
                if (action.equals(UsbService.ACTION_CONFIGURATION_CHANGED)) {
                    LogUtil.normal(LogUtil.TAG_VOLUME, this.TAG, "onReceive ACTION_CONFIGURATION_CHANGED");
                    ColorVolumeDialogControllerImpl.this.mCallbacks.onConfigurationChanged();
                } else if (action.equals("android.intent.action.SCREEN_OFF")) {
                    LogUtil.internal(LogUtil.TAG_VOLUME, this.TAG, "onReceive ACTION_SCREEN_OFF");
                    ColorVolumeDialogControllerImpl.this.mCallbacks.onScreenOff();
                } else if (action.equals(ColorVolumeDialogControllerImpl.ACTION_VOLUME_BOOST)) {
                    int intExtra10 = intent.getIntExtra(ColorVolumeDialogControllerImpl.VOLUME_BOOST_KEY, -1);
                    LogUtil.normal(LogUtil.TAG_VOLUME, this.TAG, "onReceive ACTION_VOLUME_BOOST  boosted:" + intExtra10);
                    ColorVolumeDialogControllerImpl.this.makeToastWhenBoostChanged(intExtra10);
                } else if (action.equals("android.intent.action.HEADSET_PLUG")) {
                    boolean z = intent.getIntExtra("state", 0) != 0;
                    boolean z2 = intent.getIntExtra("microphone", 0) != 0;
                    LogUtil.normal(LogUtil.TAG_VOLUME, this.TAG, "onReceive ACTION_HEADSET_PLUG connected=" + z + "  hasMic:" + z2);
                    if (!z || !z2) {
                        ColorVolumeDialogControllerImpl.this.mState.isDeviceHasMic = false;
                    } else {
                        ColorVolumeDialogControllerImpl.this.mState.isDeviceHasMic = true;
                    }
                } else if (action.equals("oppo.intent.action.SKIN_CHANGED")) {
                    ColorVolumeDialogControllerImpl.this.mCallbacks.onThemeChanged();
                } else if (action.equals("android.intent.action.USER_SWITCHED")) {
                    ColorVolumeDialogControllerImpl.this.userSwitch = true;
                }
                zUpdateEffectsSuppressorW = false;
            }
            if (zUpdateEffectsSuppressorW) {
                ColorVolumeDialogControllerImpl.this.mCallbacks.onStateChanged(ColorVolumeDialogControllerImpl.this.mState);
            }
        }
    };

    public interface UserActivityListener {
        void onUserActivity();
    }

    private static boolean isLogWorthy(int i) {
        return i == 0 || i == 1 || i == 2 || i == 3 || i == 4 || i == 6;
    }

    private static boolean isRinger(int i) {
        return i == 2 || i == 5;
    }

    @Override // com.android.systemui.plugins.ColorVolumeDialogController
    public boolean isCaptionStreamOptedOut() {
        return false;
    }

    static {
        STREAMS.put(4, Integer.valueOf(R.string.stream_alarm));
        STREAMS.put(6, Integer.valueOf(R.string.stream_bluetooth_sco));
        STREAMS.put(8, Integer.valueOf(R.string.stream_dtmf));
        STREAMS.put(3, Integer.valueOf(R.string.stream_music));
        STREAMS.put(10, Integer.valueOf(R.string.stream_accessibility));
        STREAMS.put(5, Integer.valueOf(R.string.stream_notification));
        STREAMS.put(2, Integer.valueOf(R.string.stream_ring));
        STREAMS.put(1, Integer.valueOf(R.string.stream_system));
        STREAMS.put(7, Integer.valueOf(R.string.stream_system_enforced));
        STREAMS.put(9, Integer.valueOf(R.string.stream_tts));
        STREAMS.put(0, Integer.valueOf(R.string.stream_voice_call));
    }

    public /* synthetic */ void lambda$new$0$ColorVolumeDialogControllerImpl(Context context, Intent intent) {
        LogUtil.normal(LogUtil.TAG_VOLUME, TAG, "onReceive ACTION_CLOSE_SYSTEM_DIALOGS");
        dismiss();
    }

    @Inject
    public ColorVolumeDialogControllerImpl(Context context) {
        int i = 0;
        this.mContext = context.getApplicationContext();
        this.mNotificationManager = (NotificationManager) this.mContext.getSystemService("notification");
        Events.writeEvent(this.mContext, 5, new Object[0]);
        this.mWorkerThread = new HandlerThread(ColorVolumeDialogControllerImpl.class.getSimpleName());
        this.mWorkerThread.start();
        this.mWorker = new W(this.mWorkerThread.getLooper());
        this.mMediaSessions = createMediaSessions(this.mContext, this.mWorkerThread.getLooper(), this.mMediaSessionsCallbacksW);
        this.mAudio = (AudioManager) this.mContext.getSystemService("audio");
        this.mNoMan = (NotificationManager) this.mContext.getSystemService("notification");
        this.mObserver = new SettingObserver(this.mWorker);
        this.mObserver.init();
        this.mColorVolumeDialogReceiver.register(this.mContext, UserHandle.ALL, this.mWorker);
        SystemDialogReceiver.getInstance().addListener(this.mSystemDialogListener);
        this.mVibrator = (Vibrator) this.mContext.getSystemService("vibrator");
        Vibrator vibrator = this.mVibrator;
        this.mHasVibrator = vibrator != null && vibrator.hasVibrator();
        this.mAudioService = IAudioService.Stub.asInterface(ServiceManager.getService("audio"));
        updateStatusBar();
        AccessibilityManager accessibilityManager = (AccessibilityManager) context.getSystemService(AccessibilityManager.class);
        if (accessibilityManager != null && accessibilityManager.isAccessibilityVolumeStreamActive()) {
            i = 1;
        }
        this.mVolumeController.setA11yMode(i);
    }

    @Override // com.android.systemui.plugins.ColorVolumeDialogController
    public AudioManager getAudioManager() {
        return this.mAudio;
    }

    public void dismiss() {
        this.mCallbacks.onDismissRequested(2);
    }

    protected void setVolumeController() {
        try {
            this.mAudio.setVolumeController(this.mVolumeController);
        } catch (SecurityException e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "Unable to set the volume controller" + e.getMessage(), e);
        }
    }

    protected void setAudioManagerStreamVolume(int i, int i2, int i3) {
        this.mAudio.setStreamVolume(i, i2, i3);
    }

    protected int getAudioManagerStreamVolume(int i) {
        return this.mAudio.getLastAudibleStreamVolume(i);
    }

    protected int getAudioManagerStreamMaxVolume(int i) {
        return this.mAudio.getStreamMaxVolume(i);
    }

    protected int getAudioManagerStreamMinVolume(int i) {
        return this.mAudio.getStreamMinVolumeInt(i);
    }

    public void register() {
        setVolumeController();
        setVolumePolicy(this.mVolumePolicy);
        showDndTile(this.mShowDndTile);
        try {
            this.mMediaSessions.init();
        } catch (SecurityException e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "No access to media sessions" + e.getMessage(), e);
        }
    }

    public void setVolumePolicy(VolumePolicy volumePolicy) {
        this.mVolumePolicy = volumePolicy;
        VolumePolicy volumePolicy2 = this.mVolumePolicy;
        if (volumePolicy2 == null) {
            return;
        }
        try {
            this.mAudio.setVolumePolicy(volumePolicy2);
        } catch (NoSuchMethodError unused) {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "No volume policy api");
        }
    }

    protected MediaSessions createMediaSessions(Context context, Looper looper, MediaSessions.Callbacks callbacks) {
        return new MediaSessions(context, looper, callbacks);
    }

    public void destroy() {
        LogUtil.internal(LogUtil.TAG_VOLUME, TAG, "destroy");
        if (this.mDestroyed) {
            return;
        }
        this.mDestroyed = true;
        Events.writeEvent(this.mContext, 6, new Object[0]);
        this.mMediaSessions.destroy();
        this.mObserver.destroy();
        this.mColorVolumeDialogReceiver.unregister(this.mContext);
        SystemDialogReceiver.getInstance().removeListener(this.mSystemDialogListener);
        this.mWorkerThread.quitSafely();
    }

    @Override // com.android.systemui.Dumpable
    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        printWriter.println(ColorVolumeDialogControllerImpl.class.getSimpleName() + " state:");
        printWriter.print("  mDestroyed: ");
        printWriter.println(this.mDestroyed);
        printWriter.print("  mVolumePolicy: ");
        printWriter.println(this.mVolumePolicy);
        printWriter.print("  mState: ");
        printWriter.println(this.mState.toString(4));
        printWriter.print("  mShowDndTile: ");
        printWriter.println(this.mShowDndTile);
        printWriter.print("  mHasVibrator: ");
        printWriter.println(this.mHasVibrator);
        printWriter.print("  mRemoteStreams: ");
        printWriter.println(this.mMediaSessionsCallbacksW.mRemoteStreams.values());
        printWriter.print("  mShowA11yStream: ");
        printWriter.println(this.mShowA11yStream);
        printWriter.println();
        this.mMediaSessions.dump(printWriter);
    }

    @Override // com.android.systemui.plugins.ColorVolumeDialogController
    public void addCallback(ColorVolumeDialogController.Callbacks callbacks, Handler handler) {
        this.mCallbacks.add(callbacks, handler);
        callbacks.onAccessibilityModeChanged(Boolean.valueOf(this.mShowA11yStream));
    }

    public void setUserActivityListener(UserActivityListener userActivityListener) {
        if (this.mDestroyed) {
            return;
        }
        synchronized (this) {
            this.mUserActivityListener = userActivityListener;
        }
    }

    @Override // com.android.systemui.plugins.ColorVolumeDialogController
    public void removeCallback(ColorVolumeDialogController.Callbacks callbacks) {
        this.mCallbacks.remove(callbacks);
    }

    @Override // com.android.systemui.plugins.ColorVolumeDialogController
    public boolean getUserSwitch() {
        return this.userSwitch;
    }

    @Override // com.android.systemui.plugins.ColorVolumeDialogController
    public void setUserSwitch(boolean z) {
        this.userSwitch = z;
    }

    @Override // com.android.systemui.plugins.ColorVolumeDialogController
    public void getState() {
        if (this.mDestroyed) {
            return;
        }
        this.mWorker.sendEmptyMessage(3);
    }

    @Override // com.android.systemui.plugins.ColorVolumeDialogController
    public boolean areCaptionsEnabled() {
        return Settings.Secure.getInt(this.mContext.getContentResolver(), "odi_captions_enabled", 0) == 1;
    }

    @Override // com.android.systemui.plugins.ColorVolumeDialogController
    public void setCaptionsEnabled(boolean z) {
        Settings.Secure.putInt(this.mContext.getContentResolver(), "odi_captions_enabled", z ? 1 : 0);
    }

    @Override // com.android.systemui.plugins.ColorVolumeDialogController
    public void getCaptionsComponentState(boolean z) {
        if (this.mDestroyed) {
            return;
        }
        this.mWorker.obtainMessage(16, Boolean.valueOf(z)).sendToTarget();
    }

    @Override // com.android.systemui.plugins.ColorVolumeDialogController
    public void notifyVisible(boolean z) {
        if (this.mDestroyed) {
            return;
        }
        this.mWorker.obtainMessage(12, z ? 1 : 0, 0).sendToTarget();
    }

    @Override // com.android.systemui.plugins.ColorVolumeDialogController
    public void userActivity() {
        if (this.mDestroyed) {
            return;
        }
        this.mWorker.removeMessages(13);
        this.mWorker.sendEmptyMessage(13);
    }

    @Override // com.android.systemui.plugins.ColorVolumeDialogController
    public void setRingerMode(int i, boolean z) {
        if (this.mDestroyed) {
            return;
        }
        this.mWorker.obtainMessage(4, i, z ? 1 : 0).sendToTarget();
    }

    public void setZenMode(int i) {
        if (this.mDestroyed) {
            return;
        }
        this.mWorker.obtainMessage(5, i, 0).sendToTarget();
    }

    public void setExitCondition(Condition condition) {
        if (this.mDestroyed) {
            return;
        }
        this.mWorker.obtainMessage(6, condition).sendToTarget();
    }

    public void setStreamMute(int i, boolean z) {
        if (this.mDestroyed) {
            return;
        }
        this.mWorker.obtainMessage(7, i, z ? 1 : 0).sendToTarget();
    }

    @Override // com.android.systemui.plugins.ColorVolumeDialogController
    public void setStreamVolume(int i, int i2) {
        if (this.mDestroyed) {
            return;
        }
        this.mWorker.obtainMessage(10, i, i2, AudioSystem.streamToString(i)).sendToTarget();
    }

    @Override // com.android.systemui.plugins.ColorVolumeDialogController
    public void setActiveStream(int i) {
        if (this.mDestroyed) {
            return;
        }
        this.mWorker.obtainMessage(11, i, 0).sendToTarget();
    }

    @Override // com.android.systemui.plugins.ColorVolumeDialogController
    public boolean removeSetStreamMessage(int i) {
        if (this.mDestroyed || !this.mWorker.hasMessages(10, AudioSystem.streamToString(i))) {
            return false;
        }
        this.mWorker.removeMessages(10, AudioSystem.streamToString(i));
        return true;
    }

    public void setEnableDialogs(boolean z, boolean z2) {
        this.mShowVolumeDialog = z;
        this.mShowSafetyWarning = z2;
    }

    @Override // com.android.systemui.plugins.ColorVolumeDialogController
    public void scheduleTouchFeedback() {
        this.mLastToggledRingerOn = System.currentTimeMillis();
    }

    private void playTouchFeedback() {
        if (System.currentTimeMillis() - this.mLastToggledRingerOn < 1000) {
            try {
                this.mAudioService.playSoundEffect(5);
            } catch (RemoteException unused) {
            }
        }
    }

    @Override // com.android.systemui.plugins.ColorVolumeDialogController
    public void vibrate(VibrationEffect vibrationEffect) {
        try {
            LinearmotorVibrator linearmotorVibrator = (LinearmotorVibrator) this.mContext.getSystemService("linearmotor");
            if (linearmotorVibrator != null) {
                linearmotorVibrator.vibrate(new WaveformEffect.Builder().setEffectType(2).build());
            } else if (this.mHasVibrator) {
                this.mVibrator.vibrate(vibrationEffect, SONIFICIATION_VIBRATION_ATTRIBUTES);
            }
        } catch (NoClassDefFoundError unused) {
            if (this.mHasVibrator) {
                this.mVibrator.vibrate(vibrationEffect, SONIFICIATION_VIBRATION_ATTRIBUTES);
            }
        }
    }

    @Override // com.android.systemui.plugins.ColorVolumeDialogController
    public boolean hasVibrator() {
        return this.mHasVibrator;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onNotifyVisibleW(boolean z) {
        if (this.mDestroyed) {
            return;
        }
        this.mAudio.notifyVolumeControllerVisible(this.mVolumeController, z);
        if (z || !updateActiveStreamW(-1)) {
            return;
        }
        this.mCallbacks.onStateChanged(this.mState);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onUserActivityW() {
        synchronized (this) {
            if (this.mUserActivityListener != null) {
                this.mUserActivityListener.onUserActivity();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onShowSafetyWarningW(int i) {
        if (this.mShowSafetyWarning) {
            this.mCallbacks.onShowSafetyWarning(i);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onGetCaptionsComponentStateW(boolean z) {
        try {
            String string = this.mContext.getString(ResourceUtil.android_string_config_defaultSystemCaptionsService);
            if (TextUtils.isEmpty(string)) {
                this.mCallbacks.onCaptionComponentStateChanged(false, Boolean.valueOf(z));
                return;
            }
            boolean z2 = true;
            LogUtil.internal(LogUtil.TAG_VOLUME, TAG, String.format("isCaptionsServiceEnabled componentNameString=%s", string));
            ComponentName componentNameUnflattenFromString = ComponentName.unflattenFromString(string);
            if (componentNameUnflattenFromString == null) {
                this.mCallbacks.onCaptionComponentStateChanged(false, Boolean.valueOf(z));
                return;
            }
            PackageManager packageManager = this.mContext.getPackageManager();
            C c = this.mCallbacks;
            if (packageManager.getComponentEnabledSetting(componentNameUnflattenFromString) != 1) {
                z2 = false;
            }
            c.onCaptionComponentStateChanged(Boolean.valueOf(z2), Boolean.valueOf(z));
        } catch (Exception e) {
            LogUtil.trace(LogUtil.TAG_VOLUME, TAG, "isCaptionsServiceEnabled failed to check for captions component" + e.getMessage(), e);
            this.mCallbacks.onCaptionComponentStateChanged(false, Boolean.valueOf(z));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onAccessibilityModeChanged(Boolean bool) {
        this.mCallbacks.onAccessibilityModeChanged(bool);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean checkRoutedToBluetoothW(int i) {
        if (i == 3) {
            return false | updateStreamRoutedToBluetoothW(i, (this.mAudio.getDevicesForStream(3) & 912) != 0);
        }
        return false;
    }

    private boolean checkRoutedToWiredW(int i) {
        boolean zUpdateStreamRoutedToWiredW;
        if (i == 3) {
            zUpdateStreamRoutedToWiredW = updateStreamRoutedToWiredW(i, (67108876 & this.mAudio.getDevicesForStream(3)) != 0);
        } else {
            if (i != 0) {
                return false;
            }
            zUpdateStreamRoutedToWiredW = updateStreamRoutedToWiredW(i, (67108876 & this.mAudio.getDevicesForStream(0)) != 0);
        }
        return false | zUpdateStreamRoutedToWiredW;
    }

    private void updateStatusBar() {
        if (this.mStatusBar == null) {
            this.mStatusBar = (StatusBar) SysUiServiceProvider.getComponent(this.mContext, StatusBar.class);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean shouldShowUI(int i) {
        updateStatusBar();
        StatusBar statusBar = this.mStatusBar;
        if (statusBar != null) {
            if (statusBar.getWakefulnessState() == 0 || this.mStatusBar.getWakefulnessState() == 3 || !this.mStatusBar.isDeviceInteractive() || (i & 1) == 0 || !this.mShowVolumeDialog) {
                return false;
            }
        } else if (!this.mShowVolumeDialog || (i & 1) == 0) {
            return false;
        }
        return true;
    }

    boolean onVolumeChangedW(int i, int i2) {
        boolean zShouldShowUI = shouldShowUI(i2);
        boolean z = (i2 & 4096) != 0;
        boolean z2 = (i2 & 2048) != 0;
        boolean z3 = (i2 & 128) != 0;
        boolean zUpdateActiveStreamW = zShouldShowUI ? updateActiveStreamW(i) | false : false;
        int audioManagerStreamVolume = getAudioManagerStreamVolume(i);
        boolean zUpdateStreamLevelW = zUpdateActiveStreamW | updateStreamLevelW(i, audioManagerStreamVolume) | checkRoutedToBluetoothW(zShouldShowUI ? 3 : i) | checkRoutedToWiredW(zShouldShowUI ? 3 : i);
        if (zUpdateStreamLevelW) {
            this.mCallbacks.onStateChanged(this.mState);
        }
        if (zShouldShowUI) {
            this.mCallbacks.onShowRequested(1);
        }
        if (z2) {
            this.mCallbacks.onShowVibrateHint();
        }
        if (z3) {
            this.mCallbacks.onShowSilentHint();
        }
        if (zUpdateStreamLevelW && z) {
            Events.writeEvent(this.mContext, 4, Integer.valueOf(i), Integer.valueOf(audioManagerStreamVolume));
        }
        return zUpdateStreamLevelW;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean updateActiveStreamW(int i) {
        if (i == this.mState.activeStream) {
            return false;
        }
        this.mState.activeStream = i;
        Events.writeEvent(this.mContext, 2, Integer.valueOf(i));
        int i2 = i < 100 ? i : -1;
        this.mAudio.forceVolumeControlStream(i2);
        LogUtil.normal(LogUtil.TAG_VOLUME, TAG, "updateActiveStreamW " + i + ", forceVolumeControlStream " + i2);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public ColorVolumeDialogController.StreamState streamStateW(int i) {
        ColorVolumeDialogController.StreamState streamState = this.mState.states.get(i);
        if (streamState != null) {
            return streamState;
        }
        ColorVolumeDialogController.StreamState streamState2 = new ColorVolumeDialogController.StreamState();
        this.mState.states.put(i, streamState2);
        return streamState2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onGetStateW() {
        Iterator<Integer> it = STREAMS.keySet().iterator();
        while (it.hasNext()) {
            int iIntValue = it.next().intValue();
            updateStreamLevelW(iIntValue, getAudioManagerStreamVolume(iIntValue));
            streamStateW(iIntValue).levelMin = getAudioManagerStreamMinVolume(iIntValue);
            streamStateW(iIntValue).levelMax = Math.max(1, getAudioManagerStreamMaxVolume(iIntValue));
            updateStreamMuteW(iIntValue, this.mAudio.isStreamMute(iIntValue));
            ColorVolumeDialogController.StreamState streamStateStreamStateW = streamStateW(iIntValue);
            streamStateStreamStateW.muteSupported = this.mAudio.isStreamAffectedByMute(iIntValue);
            streamStateStreamStateW.name = STREAMS.get(Integer.valueOf(iIntValue)).intValue();
            checkRoutedToBluetoothW(iIntValue);
        }
        updateRingerModeExternalW(this.mAudio.getRingerMode());
        updateZenModeW();
        updateZenConfig();
        updateEffectsSuppressorW(this.mNoMan.getEffectsSuppressor());
        this.mCallbacks.onStateChanged(this.mState);
    }

    private boolean updateStreamRoutedToBluetoothW(int i, boolean z) {
        ColorVolumeDialogController.StreamState streamStateStreamStateW = streamStateW(i);
        if (streamStateStreamStateW.routedToBluetooth == z) {
            return false;
        }
        streamStateStreamStateW.routedToBluetooth = z;
        LogUtil.normal(LogUtil.TAG_VOLUME, TAG, "updateStreamRoutedToBluetoothW stream=" + i + " routedToBluetooth=" + z);
        return true;
    }

    private boolean updateStreamRoutedToWiredW(int i, boolean z) {
        ColorVolumeDialogController.StreamState streamStateStreamStateW = streamStateW(i);
        if (streamStateStreamStateW.routedToWired == z) {
            return false;
        }
        streamStateStreamStateW.routedToWired = z;
        LogUtil.normal(LogUtil.TAG_VOLUME, TAG, "updateStreamRoutedToWiredW stream=" + i + " routedToWired=" + z);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean updateStreamLevelW(int i, int i2) {
        ColorVolumeDialogController.StreamState streamStateStreamStateW = streamStateW(i);
        if (streamStateStreamStateW.level == i2) {
            return false;
        }
        streamStateStreamStateW.level = i2;
        if (isLogWorthy(i)) {
            Events.writeEvent(this.mContext, 10, Integer.valueOf(i), Integer.valueOf(i2));
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean updateStreamMuteW(int i, boolean z) {
        ColorVolumeDialogController.StreamState streamStateStreamStateW = streamStateW(i);
        if (streamStateStreamStateW.muted == z) {
            return false;
        }
        streamStateStreamStateW.muted = z;
        if (isLogWorthy(i)) {
            Events.writeEvent(this.mContext, 15, Integer.valueOf(i), Boolean.valueOf(z));
        }
        if (z && isRinger(i)) {
            updateRingerModeInternalW(this.mAudio.getRingerModeInternal());
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean updateEffectsSuppressorW(ComponentName componentName) {
        if (Objects.equals(this.mState.effectsSuppressor, componentName)) {
            return false;
        }
        ColorVolumeDialogController.State state = this.mState;
        state.effectsSuppressor = componentName;
        state.effectsSuppressorName = getApplicationName(this.mContext, state.effectsSuppressor);
        Events.writeEvent(this.mContext, 14, this.mState.effectsSuppressor, this.mState.effectsSuppressorName);
        return true;
    }

    private static String getApplicationName(Context context, ComponentName componentName) {
        if (componentName == null) {
            return null;
        }
        PackageManager packageManager = context.getPackageManager();
        String packageName = componentName.getPackageName();
        try {
            String strTrim = Objects.toString(packageManager.getApplicationInfo(packageName, 0).loadLabel(packageManager), "").trim();
            return strTrim.length() > 0 ? strTrim : packageName;
        } catch (PackageManager.NameNotFoundException unused) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean updateZenModeW() {
        int i = Settings.Global.getInt(this.mContext.getContentResolver(), "zen_mode", 0);
        if (this.mState.zenMode == i) {
            return false;
        }
        this.mState.zenMode = i;
        Events.writeEvent(this.mContext, 13, Integer.valueOf(i));
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean updateZenConfig() {
        NotificationManager.Policy consolidatedNotificationPolicy = this.mNotificationManager.getConsolidatedNotificationPolicy();
        boolean z = (consolidatedNotificationPolicy.priorityCategories & 32) == 0;
        boolean z2 = (consolidatedNotificationPolicy.priorityCategories & 64) == 0;
        boolean z3 = (consolidatedNotificationPolicy.priorityCategories & 128) == 0;
        boolean zAreAllPriorityOnlyNotificationZenSoundsMuted = ZenModeConfig.areAllPriorityOnlyNotificationZenSoundsMuted(consolidatedNotificationPolicy);
        if (this.mState.disallowAlarms == z && this.mState.disallowMedia == z2 && this.mState.disallowRinger == zAreAllPriorityOnlyNotificationZenSoundsMuted && this.mState.disallowSystem == z3) {
            return false;
        }
        ColorVolumeDialogController.State state = this.mState;
        state.disallowAlarms = z;
        state.disallowMedia = z2;
        state.disallowSystem = z3;
        state.disallowRinger = zAreAllPriorityOnlyNotificationZenSoundsMuted;
        Events.writeEvent(this.mContext, 17, "disallowAlarms=" + z + " disallowMedia=" + z2 + " disallowSystem=" + z3 + " disallowRinger=" + zAreAllPriorityOnlyNotificationZenSoundsMuted);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean updateRingerModeExternalW(int i) {
        if (i == this.mState.ringerModeExternal) {
            return false;
        }
        this.mState.ringerModeExternal = i;
        Events.writeEvent(this.mContext, 12, Integer.valueOf(i));
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean updateRingerModeInternalW(int i) {
        if (i == this.mState.ringerModeInternal) {
            return false;
        }
        this.mState.ringerModeInternal = i;
        Events.writeEvent(this.mContext, 11, Integer.valueOf(i));
        if (this.mState.ringerModeInternal == 2) {
            playTouchFeedback();
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onSetRingerModeW(int i, boolean z) {
        if (z) {
            this.mAudio.setRingerMode(i);
        } else {
            this.mAudio.setRingerModeInternal(i);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onSetStreamMuteW(int i, boolean z) {
        this.mAudio.adjustStreamVolume(i, z ? -100 : 100, 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onSetStreamVolumeW(int i, int i2) {
        LogUtil.normal(LogUtil.TAG_VOLUME, TAG, "onSetStreamVolume " + i + " level=" + i2);
        if (i >= 100) {
            this.mMediaSessionsCallbacksW.setStreamVolume(i, i2);
        } else {
            setAudioManagerStreamVolume(i, i2, 0);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onSetActiveStreamW(int i) {
        if (updateActiveStreamW(i)) {
            this.mCallbacks.onStateChanged(this.mState);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onSetExitConditionW(Condition condition) {
        this.mNoMan.setZenMode(this.mState.zenMode, condition != null ? condition.id : null, TAG);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onSetZenModeW(int i) {
        LogUtil.normal(LogUtil.TAG_VOLUME, TAG, "onSetZenModeW " + i);
        this.mNoMan.setZenMode(i, null, TAG);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onDismissRequestedW(int i) {
        this.mCallbacks.onDismissRequested(i);
    }

    public void showDndTile(boolean z) {
        LogUtil.internal(LogUtil.TAG_VOLUME, TAG, "showDndTile");
        DndTile.setVisible(this.mContext, z);
    }

    private final class VC extends IVolumeController.Stub {
        private final String TAG;

        private VC() {
            this.TAG = "ColorVolumeDialogControllerImpl.VC";
        }

        public void displaySafeVolumeWarning(int i) throws RemoteException {
            LogUtil.normal(LogUtil.TAG_VOLUME, "ColorVolumeDialogControllerImpl.VC", "displaySafeVolumeWarning " + Util.audioManagerFlagsToString(i));
            if (ColorVolumeDialogControllerImpl.this.mDestroyed) {
                return;
            }
            ColorVolumeDialogControllerImpl.this.mWorker.obtainMessage(14, i, 0).sendToTarget();
        }

        public void volumeChanged(int i, int i2) throws RemoteException {
            LogUtil.normal(LogUtil.TAG_VOLUME, "ColorVolumeDialogControllerImpl.VC", "volumeChanged " + AudioSystem.streamToString(i) + " " + Util.audioManagerFlagsToString(i2));
            if (ColorVolumeDialogControllerImpl.this.mDestroyed) {
                return;
            }
            ColorVolumeDialogControllerImpl.this.mWorker.obtainMessage(1, i, i2).sendToTarget();
        }

        public void masterMuteChanged(int i) throws RemoteException {
            LogUtil.internal(LogUtil.TAG_VOLUME, "ColorVolumeDialogControllerImpl.VC", "masterMuteChanged");
        }

        public void setLayoutDirection(int i) throws RemoteException {
            LogUtil.internal(LogUtil.TAG_VOLUME, "ColorVolumeDialogControllerImpl.VC", "setLayoutDirection");
            if (ColorVolumeDialogControllerImpl.this.mDestroyed) {
                return;
            }
            ColorVolumeDialogControllerImpl.this.mWorker.obtainMessage(8, i, 0).sendToTarget();
        }

        public void dismiss() throws RemoteException {
            LogUtil.normal(LogUtil.TAG_VOLUME, "ColorVolumeDialogControllerImpl.VC", "dismiss requested");
            if (ColorVolumeDialogControllerImpl.this.mDestroyed) {
                return;
            }
            ColorVolumeDialogControllerImpl.this.mWorker.obtainMessage(2, 2, 0).sendToTarget();
            ColorVolumeDialogControllerImpl.this.mWorker.sendEmptyMessage(2);
        }

        public void setA11yMode(int i) {
            LogUtil.normal(LogUtil.TAG_VOLUME, "ColorVolumeDialogControllerImpl.VC", "setA11yMode to " + i);
            if (ColorVolumeDialogControllerImpl.this.mDestroyed) {
                return;
            }
            if (i == 0) {
                ColorVolumeDialogControllerImpl.this.mShowA11yStream = false;
            } else if (i == 1) {
                ColorVolumeDialogControllerImpl.this.mShowA11yStream = true;
            } else {
                Log.e("ColorVolumeDialogControllerImpl.VC", "Invalid accessibility mode " + i);
            }
            ColorVolumeDialogControllerImpl.this.mWorker.obtainMessage(15, Boolean.valueOf(ColorVolumeDialogControllerImpl.this.mShowA11yStream)).sendToTarget();
        }
    }

    private final class W extends Handler {
        private static final int ACCESSIBILITY_MODE_CHANGED = 15;
        private static final int CONFIGURATION_CHANGED = 9;
        private static final int DISMISS_REQUESTED = 2;
        private static final int GET_CAPTIONS_COMPONENT_STATE = 16;
        private static final int GET_STATE = 3;
        private static final int LAYOUT_DIRECTION_CHANGED = 8;
        private static final int NOTIFY_VISIBLE = 12;
        private static final int SET_ACTIVE_STREAM = 11;
        private static final int SET_EXIT_CONDITION = 6;
        private static final int SET_RINGER_MODE = 4;
        private static final int SET_STREAM_MUTE = 7;
        private static final int SET_STREAM_VOLUME = 10;
        private static final int SET_ZEN_MODE = 5;
        private static final int SHOW_SAFETY_WARNING = 14;
        private static final int USER_ACTIVITY = 13;
        private static final int VOLUME_CHANGED = 1;

        W(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            switch (message.what) {
                case 1:
                    ColorVolumeDialogControllerImpl.this.onVolumeChangedW(message.arg1, message.arg2);
                    break;
                case 2:
                    ColorVolumeDialogControllerImpl.this.onDismissRequestedW(message.arg1);
                    break;
                case 3:
                    ColorVolumeDialogControllerImpl.this.onGetStateW();
                    break;
                case 4:
                    ColorVolumeDialogControllerImpl.this.onSetRingerModeW(message.arg1, message.arg2 != 0);
                    break;
                case 5:
                    ColorVolumeDialogControllerImpl.this.onSetZenModeW(message.arg1);
                    break;
                case 6:
                    ColorVolumeDialogControllerImpl.this.onSetExitConditionW((Condition) message.obj);
                    break;
                case 7:
                    ColorVolumeDialogControllerImpl.this.onSetStreamMuteW(message.arg1, message.arg2 != 0);
                    break;
                case 8:
                    ColorVolumeDialogControllerImpl.this.mCallbacks.onLayoutDirectionChanged(message.arg1);
                    break;
                case 9:
                    ColorVolumeDialogControllerImpl.this.mCallbacks.onConfigurationChanged();
                    break;
                case 10:
                    ColorVolumeDialogControllerImpl.this.onSetStreamVolumeW(message.arg1, message.arg2);
                    break;
                case 11:
                    ColorVolumeDialogControllerImpl.this.onSetActiveStreamW(message.arg1);
                    break;
                case 12:
                    ColorVolumeDialogControllerImpl.this.onNotifyVisibleW(message.arg1 != 0);
                    break;
                case 13:
                    ColorVolumeDialogControllerImpl.this.onUserActivityW();
                    break;
                case 14:
                    ColorVolumeDialogControllerImpl.this.onShowSafetyWarningW(message.arg1);
                    break;
                case 15:
                    ColorVolumeDialogControllerImpl.this.onAccessibilityModeChanged((Boolean) message.obj);
                    break;
                case 16:
                    ColorVolumeDialogControllerImpl.this.onGetCaptionsComponentStateW(((Boolean) message.obj).booleanValue());
                    break;
            }
        }
    }

    class C implements ColorVolumeDialogController.Callbacks {
        private final HashMap<ColorVolumeDialogController.Callbacks, Handler> mCallbackMap = new HashMap<>();

        C() {
        }

        public void add(ColorVolumeDialogController.Callbacks callbacks, Handler handler) {
            if (callbacks == null || handler == null) {
                throw new IllegalArgumentException();
            }
            this.mCallbackMap.put(callbacks, handler);
        }

        public void remove(ColorVolumeDialogController.Callbacks callbacks) {
            this.mCallbackMap.remove(callbacks);
        }

        @Override // com.android.systemui.plugins.ColorVolumeDialogController.Callbacks
        public void onShowRequested(final int i) {
            for (final Map.Entry<ColorVolumeDialogController.Callbacks, Handler> entry : this.mCallbackMap.entrySet()) {
                entry.getValue().post(new Runnable() { // from class: com.coloros.systemui.volume.ColorVolumeDialogControllerImpl.C.1
                    @Override // java.lang.Runnable
                    public void run() {
                        ((ColorVolumeDialogController.Callbacks) entry.getKey()).onShowRequested(i);
                    }
                });
            }
        }

        @Override // com.android.systemui.plugins.ColorVolumeDialogController.Callbacks
        public void onDismissRequested(final int i) {
            for (final Map.Entry<ColorVolumeDialogController.Callbacks, Handler> entry : this.mCallbackMap.entrySet()) {
                entry.getValue().post(new Runnable() { // from class: com.coloros.systemui.volume.ColorVolumeDialogControllerImpl.C.2
                    @Override // java.lang.Runnable
                    public void run() {
                        ((ColorVolumeDialogController.Callbacks) entry.getKey()).onDismissRequested(i);
                    }
                });
            }
        }

        @Override // com.android.systemui.plugins.ColorVolumeDialogController.Callbacks
        public void onStateChanged(ColorVolumeDialogController.State state) {
            long jCurrentTimeMillis = System.currentTimeMillis();
            final ColorVolumeDialogController.State stateCopy = state.copy();
            for (final Map.Entry<ColorVolumeDialogController.Callbacks, Handler> entry : this.mCallbackMap.entrySet()) {
                entry.getValue().post(new Runnable() { // from class: com.coloros.systemui.volume.ColorVolumeDialogControllerImpl.C.3
                    @Override // java.lang.Runnable
                    public void run() {
                        ((ColorVolumeDialogController.Callbacks) entry.getKey()).onStateChanged(stateCopy);
                    }
                });
            }
            Events.writeState(jCurrentTimeMillis, stateCopy);
        }

        @Override // com.android.systemui.plugins.ColorVolumeDialogController.Callbacks
        public void onStateChanged(ColorVolumeDialogController.State state, final int i) {
            long jCurrentTimeMillis = System.currentTimeMillis();
            final ColorVolumeDialogController.State stateCopy = state.copy();
            for (final Map.Entry<ColorVolumeDialogController.Callbacks, Handler> entry : this.mCallbackMap.entrySet()) {
                entry.getValue().post(new Runnable() { // from class: com.coloros.systemui.volume.ColorVolumeDialogControllerImpl.C.4
                    @Override // java.lang.Runnable
                    public void run() {
                        ((ColorVolumeDialogController.Callbacks) entry.getKey()).onStateChanged(stateCopy, i);
                    }
                });
            }
            Events.writeState(jCurrentTimeMillis, stateCopy);
        }

        @Override // com.android.systemui.plugins.ColorVolumeDialogController.Callbacks
        public void onThemeChanged() {
            for (final Map.Entry<ColorVolumeDialogController.Callbacks, Handler> entry : this.mCallbackMap.entrySet()) {
                entry.getValue().post(new Runnable() { // from class: com.coloros.systemui.volume.ColorVolumeDialogControllerImpl.C.5
                    @Override // java.lang.Runnable
                    public void run() {
                        ((ColorVolumeDialogController.Callbacks) entry.getKey()).onThemeChanged();
                    }
                });
            }
        }

        @Override // com.android.systemui.plugins.ColorVolumeDialogController.Callbacks
        public void onLayoutDirectionChanged(final int i) {
            for (final Map.Entry<ColorVolumeDialogController.Callbacks, Handler> entry : this.mCallbackMap.entrySet()) {
                entry.getValue().post(new Runnable() { // from class: com.coloros.systemui.volume.ColorVolumeDialogControllerImpl.C.6
                    @Override // java.lang.Runnable
                    public void run() {
                        ((ColorVolumeDialogController.Callbacks) entry.getKey()).onLayoutDirectionChanged(i);
                    }
                });
            }
        }

        @Override // com.android.systemui.plugins.ColorVolumeDialogController.Callbacks
        public void onConfigurationChanged() {
            for (final Map.Entry<ColorVolumeDialogController.Callbacks, Handler> entry : this.mCallbackMap.entrySet()) {
                entry.getValue().post(new Runnable() { // from class: com.coloros.systemui.volume.ColorVolumeDialogControllerImpl.C.7
                    @Override // java.lang.Runnable
                    public void run() {
                        ((ColorVolumeDialogController.Callbacks) entry.getKey()).onConfigurationChanged();
                    }
                });
            }
        }

        @Override // com.android.systemui.plugins.ColorVolumeDialogController.Callbacks
        public void onShowVibrateHint() {
            for (final Map.Entry<ColorVolumeDialogController.Callbacks, Handler> entry : this.mCallbackMap.entrySet()) {
                entry.getValue().post(new Runnable() { // from class: com.coloros.systemui.volume.ColorVolumeDialogControllerImpl.C.8
                    @Override // java.lang.Runnable
                    public void run() {
                        ((ColorVolumeDialogController.Callbacks) entry.getKey()).onShowVibrateHint();
                    }
                });
            }
        }

        @Override // com.android.systemui.plugins.ColorVolumeDialogController.Callbacks
        public void onShowSilentHint() {
            for (final Map.Entry<ColorVolumeDialogController.Callbacks, Handler> entry : this.mCallbackMap.entrySet()) {
                entry.getValue().post(new Runnable() { // from class: com.coloros.systemui.volume.ColorVolumeDialogControllerImpl.C.9
                    @Override // java.lang.Runnable
                    public void run() {
                        ((ColorVolumeDialogController.Callbacks) entry.getKey()).onShowSilentHint();
                    }
                });
            }
        }

        @Override // com.android.systemui.plugins.ColorVolumeDialogController.Callbacks
        public void onScreenOff() {
            for (final Map.Entry<ColorVolumeDialogController.Callbacks, Handler> entry : this.mCallbackMap.entrySet()) {
                entry.getValue().post(new Runnable() { // from class: com.coloros.systemui.volume.ColorVolumeDialogControllerImpl.C.10
                    @Override // java.lang.Runnable
                    public void run() {
                        ((ColorVolumeDialogController.Callbacks) entry.getKey()).onScreenOff();
                    }
                });
            }
        }

        @Override // com.android.systemui.plugins.ColorVolumeDialogController.Callbacks
        public void onShowSafetyWarning(final int i) {
            for (final Map.Entry<ColorVolumeDialogController.Callbacks, Handler> entry : this.mCallbackMap.entrySet()) {
                entry.getValue().post(new Runnable() { // from class: com.coloros.systemui.volume.ColorVolumeDialogControllerImpl.C.11
                    @Override // java.lang.Runnable
                    public void run() {
                        ((ColorVolumeDialogController.Callbacks) entry.getKey()).onShowSafetyWarning(i);
                    }
                });
            }
        }

        @Override // com.android.systemui.plugins.ColorVolumeDialogController.Callbacks
        public void onAccessibilityModeChanged(Boolean bool) {
            final boolean zBooleanValue = bool == null ? false : bool.booleanValue();
            for (final Map.Entry<ColorVolumeDialogController.Callbacks, Handler> entry : this.mCallbackMap.entrySet()) {
                entry.getValue().post(new Runnable() { // from class: com.coloros.systemui.volume.ColorVolumeDialogControllerImpl.C.12
                    @Override // java.lang.Runnable
                    public void run() {
                        ((ColorVolumeDialogController.Callbacks) entry.getKey()).onAccessibilityModeChanged(Boolean.valueOf(zBooleanValue));
                    }
                });
            }
        }

        @Override // com.android.systemui.plugins.ColorVolumeDialogController.Callbacks
        public void onCaptionComponentStateChanged(Boolean bool, final Boolean bool2) {
            final boolean zBooleanValue = bool == null ? false : bool.booleanValue();
            for (final Map.Entry<ColorVolumeDialogController.Callbacks, Handler> entry : this.mCallbackMap.entrySet()) {
                entry.getValue().post(new Runnable() { // from class: com.coloros.systemui.volume.-$$Lambda$ColorVolumeDialogControllerImpl$C$3pbguqOurXgYHL3AKStr58b9FcU
                    @Override // java.lang.Runnable
                    public final void run() {
                        ((ColorVolumeDialogController.Callbacks) entry.getKey()).onCaptionComponentStateChanged(Boolean.valueOf(zBooleanValue), bool2);
                    }
                });
            }
        }
    }

    private final class SettingObserver extends ContentObserver {
        private final Uri ZEN_MODE_CONFIG_URI;
        private final Uri ZEN_MODE_URI;

        public SettingObserver(Handler handler) {
            super(handler);
            this.ZEN_MODE_URI = Settings.Global.getUriFor("zen_mode");
            this.ZEN_MODE_CONFIG_URI = Settings.Global.getUriFor("zen_mode_config_etag");
        }

        public void init() {
            ColorVolumeDialogControllerImpl.this.mContext.getContentResolver().registerContentObserver(this.ZEN_MODE_URI, false, this);
            ColorVolumeDialogControllerImpl.this.mContext.getContentResolver().registerContentObserver(this.ZEN_MODE_CONFIG_URI, false, this);
        }

        public void destroy() {
            ColorVolumeDialogControllerImpl.this.mContext.getContentResolver().unregisterContentObserver(this);
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean z, Uri uri) {
            boolean zUpdateZenModeW = this.ZEN_MODE_URI.equals(uri) ? ColorVolumeDialogControllerImpl.this.updateZenModeW() : false;
            if (this.ZEN_MODE_CONFIG_URI.equals(uri)) {
                zUpdateZenModeW |= ColorVolumeDialogControllerImpl.this.updateZenConfig();
            }
            if (zUpdateZenModeW) {
                ColorVolumeDialogControllerImpl.this.mCallbacks.onStateChanged(ColorVolumeDialogControllerImpl.this.mState);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void makeToastWhenBoostChanged(int i) {
        if (i == 0) {
            KeyguardToast keyguardToast = KeyguardToast.getInstance();
            Context context = this.mContext;
            keyguardToast.makeText(context, context.getString(R.string.oppo_volume_boost_closed), 0).show();
        } else if (i == 1) {
            KeyguardToast keyguardToast2 = KeyguardToast.getInstance();
            Context context2 = this.mContext;
            keyguardToast2.makeText(context2, context2.getString(R.string.oppo_volume_boost_open), 0).show();
        }
        VolumeStatisticsUtil.collectVolumeboostState(this.mContext, i == 1);
    }

    protected final class MediaSessionsCallbacks implements MediaSessions.Callbacks {
        private final HashMap<MediaSession.Token, Integer> mRemoteStreams = new HashMap<>();
        private int mNextStream = 100;

        protected MediaSessionsCallbacks() {
        }

        @Override // com.android.settingslib.volume.MediaSessions.Callbacks
        public void onRemoteUpdate(MediaSession.Token token, String str, MediaController.PlaybackInfo playbackInfo) {
            addStream(token, "onRemoteUpdate");
            int iIntValue = this.mRemoteStreams.get(token).intValue();
            boolean z = ColorVolumeDialogControllerImpl.this.mState.states.indexOfKey(iIntValue) < 0;
            ColorVolumeDialogController.StreamState streamStateStreamStateW = ColorVolumeDialogControllerImpl.this.streamStateW(iIntValue);
            streamStateStreamStateW.dynamic = true;
            streamStateStreamStateW.levelMin = 0;
            streamStateStreamStateW.levelMax = playbackInfo.getMaxVolume();
            if (streamStateStreamStateW.level != playbackInfo.getCurrentVolume()) {
                streamStateStreamStateW.level = playbackInfo.getCurrentVolume();
                z = true;
            }
            if (!Objects.equals(streamStateStreamStateW.remoteLabel, str)) {
                streamStateStreamStateW.name = -1;
                streamStateStreamStateW.remoteLabel = str;
                z = true;
            }
            if (z) {
                LogUtil.normal(LogUtil.TAG_VOLUME, ColorVolumeDialogControllerImpl.TAG, "onRemoteUpdate: " + str + ": " + streamStateStreamStateW.level + " of " + streamStateStreamStateW.levelMax);
                ColorVolumeDialogControllerImpl.this.mCallbacks.onStateChanged(ColorVolumeDialogControllerImpl.this.mState);
            }
        }

        @Override // com.android.settingslib.volume.MediaSessions.Callbacks
        public void onRemoteVolumeChanged(MediaSession.Token token, int i) {
            addStream(token, "onRemoteVolumeChanged");
            int iIntValue = this.mRemoteStreams.get(token).intValue();
            boolean zShouldShowUI = ColorVolumeDialogControllerImpl.this.shouldShowUI(i);
            boolean zUpdateActiveStreamW = ColorVolumeDialogControllerImpl.this.updateActiveStreamW(iIntValue);
            if (zShouldShowUI) {
                zUpdateActiveStreamW |= ColorVolumeDialogControllerImpl.this.checkRoutedToBluetoothW(3);
            }
            if (zUpdateActiveStreamW) {
                ColorVolumeDialogControllerImpl.this.mCallbacks.onStateChanged(ColorVolumeDialogControllerImpl.this.mState);
            }
            if (zShouldShowUI) {
                ColorVolumeDialogControllerImpl.this.mCallbacks.onShowRequested(2);
            }
        }

        @Override // com.android.settingslib.volume.MediaSessions.Callbacks
        public void onRemoteRemoved(MediaSession.Token token) {
            if (!this.mRemoteStreams.containsKey(token)) {
                LogUtil.normal(LogUtil.TAG_VOLUME, ColorVolumeDialogControllerImpl.TAG, "onRemoteRemoved: stream doesn't exist, aborting remote removed for token:" + token.toString());
                return;
            }
            int iIntValue = this.mRemoteStreams.get(token).intValue();
            ColorVolumeDialogControllerImpl.this.mState.states.remove(iIntValue);
            if (ColorVolumeDialogControllerImpl.this.mState.activeStream == iIntValue) {
                ColorVolumeDialogControllerImpl.this.updateActiveStreamW(-1);
            }
            ColorVolumeDialogControllerImpl.this.mCallbacks.onStateChanged(ColorVolumeDialogControllerImpl.this.mState);
        }

        public void setStreamVolume(int i, int i2) {
            MediaSession.Token tokenFindToken = findToken(i);
            if (tokenFindToken != null) {
                ColorVolumeDialogControllerImpl.this.mMediaSessions.setVolume(tokenFindToken, i2);
                return;
            }
            Log.w(ColorVolumeDialogControllerImpl.TAG, "setStreamVolume: No token found for stream: " + i);
        }

        private MediaSession.Token findToken(int i) {
            for (Map.Entry<MediaSession.Token, Integer> entry : this.mRemoteStreams.entrySet()) {
                if (entry.getValue().equals(Integer.valueOf(i))) {
                    return entry.getKey();
                }
            }
            return null;
        }

        private void addStream(MediaSession.Token token, String str) {
            if (this.mRemoteStreams.containsKey(token)) {
                return;
            }
            this.mRemoteStreams.put(token, Integer.valueOf(this.mNextStream));
            LogUtil.normal(LogUtil.TAG_VOLUME, ColorVolumeDialogControllerImpl.TAG, str + ": added stream " + this.mNextStream + " from token + " + token.toString());
            this.mNextStream = this.mNextStream + 1;
        }
    }
}
