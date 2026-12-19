package com.coloros.systemui.keyguard.onscreenfingerprint;

import android.content.ContentResolver;
import android.content.Context;
import android.database.ContentObserver;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.provider.Settings;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.keyguard.KeyguardUpdateMonitorCallback;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.common.multiluser.IMultiUserListener;
import com.coloros.systemui.common.multiluser.MultiUserManager;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;

/* JADX INFO: loaded from: classes2.dex */
public class OnScreenFingerprintBaseControl {
    private static final String KEY_DISABLE_FRONT_FINGER_SOUND = "disable_front_finger_sound";
    private static final String KEY_ONSCREEN_FINGERPRINT_ANIM_STYLE = "optical_fp_anim_style";
    private static final String KEY_SHOW_FINGERPRINT_IN_SCREEN_OFF = "show_fingerprint_when_screen_off";
    protected static final String MANUFACTURER_CODE_GOODIX = "G_";
    protected static final String MANUFACTURER_CODE_SILEAD = "S_";
    public static final int MANUFACTURER_GOODIX = 1;
    public static final int MANUFACTURER_SILEAD = 0;
    private static final String TAG = "OnScreenFingerprintBaseControl";
    public static final String VALUE_ANIM_PREFIX = "anim_";
    protected static Handler sHandler;
    protected static Handler sWorkerHandler;
    protected static HandlerThread sWorkerThread = new HandlerThread("OnScreenFingerprint WorkerThread");
    private AudioManager mAudioManager;
    protected Context mContext;
    protected OnScreenFingerprintOpticalAnimCtrl mOnFingerprintOpticalAnimCtrl;
    protected boolean mShowInScreenOff;
    private boolean mSkipUnlockSound;
    protected boolean mSoundEnable;
    protected int mFingprintHardwareModuleID = 0;
    private ContentObserver mShowInScreenOffObserver = new ContentObserver(sWorkerHandler) { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintBaseControl.1
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            OnScreenFingerprintBaseControl.this.handleShowInScreenOffSwitchChange();
        }
    };
    private ContentObserver mAnimSwitchObserver = new ContentObserver(sWorkerHandler) { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintBaseControl.2
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            OnScreenFingerprintBaseControl.this.handleOSFingerprintAnimSwitchChange();
        }
    };
    private ContentObserver mFPSoundDisableObserver = new ContentObserver(sWorkerHandler) { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintBaseControl.3
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            OnScreenFingerprintBaseControl.this.handleOSFPSoundDisbleSwitchChange();
        }
    };
    private final IMultiUserListener mMultiUserListener = new IMultiUserListener() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintBaseControl.4
        @Override // com.coloros.systemui.common.multiluser.IMultiUserListener
        public void onSwitched(int i) {
            ContentResolver contentResolver = OnScreenFingerprintBaseControl.this.mContext.getContentResolver();
            contentResolver.unregisterContentObserver(OnScreenFingerprintBaseControl.this.mAnimSwitchObserver);
            contentResolver.registerContentObserver(Settings.Secure.getUriFor(OnScreenFingerprintBaseControl.KEY_ONSCREEN_FINGERPRINT_ANIM_STYLE), false, OnScreenFingerprintBaseControl.this.mAnimSwitchObserver, i);
            OnScreenFingerprintBaseControl.this.onOSFingerprintAnimSwitchChange(Settings.Secure.getStringForUser(OnScreenFingerprintBaseControl.this.mContext.getContentResolver(), OnScreenFingerprintBaseControl.KEY_ONSCREEN_FINGERPRINT_ANIM_STYLE, i));
            contentResolver.unregisterContentObserver(OnScreenFingerprintBaseControl.this.mFPSoundDisableObserver);
            contentResolver.registerContentObserver(Settings.Secure.getUriFor(OnScreenFingerprintBaseControl.KEY_DISABLE_FRONT_FINGER_SOUND), false, OnScreenFingerprintBaseControl.this.mFPSoundDisableObserver, i);
            int intForUser = Settings.Secure.getIntForUser(OnScreenFingerprintBaseControl.this.mContext.getContentResolver(), OnScreenFingerprintBaseControl.KEY_DISABLE_FRONT_FINGER_SOUND, 1, i);
            OnScreenFingerprintBaseControl.this.mSoundEnable = intForUser == 0;
            contentResolver.unregisterContentObserver(OnScreenFingerprintBaseControl.this.mShowInScreenOffObserver);
            contentResolver.registerContentObserver(Settings.Secure.getUriFor(OnScreenFingerprintBaseControl.KEY_SHOW_FINGERPRINT_IN_SCREEN_OFF), false, OnScreenFingerprintBaseControl.this.mShowInScreenOffObserver, -2);
            int intForUser2 = Settings.Secure.getIntForUser(OnScreenFingerprintBaseControl.this.mContext.getContentResolver(), OnScreenFingerprintBaseControl.KEY_SHOW_FINGERPRINT_IN_SCREEN_OFF, 0, i);
            OnScreenFingerprintBaseControl.this.mShowInScreenOff = intForUser2 == 1;
            OnScreenBrightnessUtils.getInstance(OnScreenFingerprintBaseControl.this.mContext).unregisterOberver();
            OnScreenBrightnessUtils.getInstance(OnScreenFingerprintBaseControl.this.mContext).registerOberver(i);
            OnScreenBrightnessUtils.getInstance(OnScreenFingerprintBaseControl.this.mContext).updateDimAlpha();
        }
    };
    private final KeyguardUpdateMonitorCallback mUpdateDensityCallback = new KeyguardUpdateMonitorCallback() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintBaseControl.6
        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onResolutionChanged() {
            OnScreenFingerprintBaseControl.this.handleResolutionChanged();
        }
    };
    protected SoundPool mSoundPool = new SoundPool(1, 1, 0);

    protected void onOSFingerprintAnimSwitchChange(String str) {
    }

    static {
        sWorkerThread.start();
        sWorkerHandler = new Handler(sWorkerThread.getLooper());
        sHandler = new Handler();
    }

    public OnScreenFingerprintBaseControl(Context context) {
        this.mContext = context;
        this.mAudioManager = (AudioManager) this.mContext.getSystemService("audio");
        if (KeyguardFeatureOption.isSupportOnScreenFingerprint()) {
            MultiUserManager.getInstance().addListener(this.mMultiUserListener);
            handleShowInScreenOffSwitchChange();
            ContentResolver contentResolver = this.mContext.getContentResolver();
            contentResolver.registerContentObserver(Settings.Secure.getUriFor(KEY_SHOW_FINGERPRINT_IN_SCREEN_OFF), false, this.mShowInScreenOffObserver, -2);
            handleOSFingerprintAnimSwitchChange();
            contentResolver.registerContentObserver(Settings.Secure.getUriFor(KEY_ONSCREEN_FINGERPRINT_ANIM_STYLE), false, this.mAnimSwitchObserver, -2);
            handleOSFPSoundDisbleSwitchChange();
            contentResolver.registerContentObserver(Settings.Secure.getUriFor(KEY_DISABLE_FRONT_FINGER_SOUND), false, this.mFPSoundDisableObserver, -2);
            this.mOnFingerprintOpticalAnimCtrl = OnScreenFingerprintOpticalAnimCtrl.getInstance(context);
            KeyguardUpdateMonitor.getInstance(this.mContext).lambda$registerCallback$4$KeyguardUpdateMonitor(this.mUpdateDensityCallback);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleShowInScreenOffSwitchChange() {
        int intForUser = Settings.Secure.getIntForUser(this.mContext.getContentResolver(), KEY_SHOW_FINGERPRINT_IN_SCREEN_OFF, 0, -2);
        this.mShowInScreenOff = intForUser == 1;
        LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "handleShowInScreenOffSwitchChange val=" + intForUser + ", showInScreenOff=" + this.mShowInScreenOff);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleOSFingerprintAnimSwitchChange() {
        String stringForUser = Settings.Secure.getStringForUser(this.mContext.getContentResolver(), KEY_ONSCREEN_FINGERPRINT_ANIM_STYLE, -2);
        onOSFingerprintAnimSwitchChange(stringForUser);
        LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "AnimSwitchChange style=" + stringForUser);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleOSFPSoundDisbleSwitchChange() {
        int intForUser = Settings.Secure.getIntForUser(this.mContext.getContentResolver(), KEY_DISABLE_FRONT_FINGER_SOUND, 1, -2);
        this.mSoundEnable = intForUser == 0;
        LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "FPSoundEnableChange, disableVal=" + intForUser + ", mSoundEnable=" + this.mSoundEnable);
    }

    public boolean isShowInScreenOffSwitch() {
        return this.mShowInScreenOff;
    }

    protected static void execInMainThread(Runnable runnable) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            runnable.run();
        } else {
            sHandler.postAtFrontOfQueue(runnable);
        }
    }

    protected void playSound(final int i) {
        sWorkerHandler.post(new Runnable() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintBaseControl.5
            @Override // java.lang.Runnable
            public void run() {
                OnScreenFingerprintBaseControl.this.stopSound(i);
                int streamVolume = OnScreenFingerprintBaseControl.this.mAudioManager.getStreamVolume(2);
                if (streamVolume == 0) {
                    LogUtil.normal(LogUtil.TAG_KEYGUARD, OnScreenFingerprintBaseControl.TAG, "playSound ring volume is 0");
                } else {
                    float f = streamVolume;
                    OnScreenFingerprintBaseControl.this.mSoundPool.play(i, f, f, 1, 0, 1.0f);
                }
            }
        });
    }

    protected int getFingprintHardwareModuleID() {
        return this.mFingprintHardwareModuleID;
    }

    protected void stopSound(int i) {
        this.mSoundPool.stop(i);
    }

    /* JADX WARN: Code duplicated, block: B:33:0x0068 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    protected static String readStringFromFile(String str) throws Throwable {
        BufferedReader bufferedReader;
        BufferedReader bufferedReader2 = null;
        try {
            File file = new File(str);
            if (!file.exists()) {
                LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "readStringFromFile, not exists:" + str);
                return null;
            }
            BufferedReader bufferedReader3 = new BufferedReader(new FileReader(file));
            try {
                String line = bufferedReader3.readLine();
                try {
                    bufferedReader3.close();
                } catch (Exception unused) {
                }
                return line;
            } catch (Exception e) {
                bufferedReader = bufferedReader3;
                e = e;
                try {
                    LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "readStringFromFile, exception:" + e.toString());
                    if (bufferedReader != null) {
                        try {
                            bufferedReader.close();
                        } catch (Exception unused2) {
                        }
                    }
                    return null;
                } catch (Throwable th) {
                    th = th;
                    bufferedReader2 = bufferedReader;
                    if (bufferedReader2 != null) {
                        try {
                            bufferedReader2.close();
                        } catch (Exception unused3) {
                        }
                    }
                    throw th;
                }
            } catch (Throwable th2) {
                bufferedReader2 = bufferedReader3;
                th = th2;
                if (bufferedReader2 != null) {
                    bufferedReader2.close();
                }
                throw th;
            }
        } catch (Exception e2) {
            e = e2;
            bufferedReader = null;
        } catch (Throwable th3) {
            th = th3;
        }
    }

    public void handleResolutionChanged() {
        this.mContext = KeyguardUtils.updateDisplayConfiguration(this.mContext);
        KeyguardUtils.updateScreenWH(this.mContext);
    }
}
