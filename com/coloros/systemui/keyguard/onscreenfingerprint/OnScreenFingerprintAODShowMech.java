package com.coloros.systemui.keyguard.onscreenfingerprint;

import android.content.Context;
import android.database.ContentObserver;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.PowerManager;
import android.provider.Settings;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.constant.AodData;
import com.coloros.systemui.aod.aodclock.feature.AodFeatureOptions;
import com.coloros.systemui.aod.aodclock.util.AodThreadUtil;
import com.coloros.systemui.aod.common.AodManager;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.common.manager.ColorOSAodManager;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.receiver.TestModeReceiver;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Iterator;

/* JADX INFO: loaded from: classes2.dex */
public class OnScreenFingerprintAODShowMech {
    private static final int ACTION_DETECT_SENSOR_TYPE = 65612;
    private static final int AMD_SENSOR_DELAY_WHILE_AOD_SHOW = 200;
    private static final int AMD_SENSOR_HIDE_ICON_DELAY_WHILE_AOD_ON = 100;
    private static final float AMD_SENSOR_MOVING = 2.0f;
    private static final int AMD_SENSOR_TYPE = 33171026;
    private static final int AMD_SENSOR_WAKE_LOCK_HOLD_ON = 300;
    private static final String AOD_ENABLE_IMMEDIATE = "Setting_AodEnableImmediate";
    private static final float DALEY_RATE_DURATION = 1.3f;
    private static final String KEY_SHOW_FINGERPRINT_IN_SCREEN_OFF = "show_fingerprint_when_screen_off";
    private static final int PROXIMITY_SENSOR_ACQUIRE_WAKELOCK_WHILE_AOD_ON = 5000;
    private static final int PROXIMITY_SENSOR_DELAY_WHILE_AOD_ON = 4000;
    private static final int PROXIMITY_SENSOR_DELAY_WHILE_AOD_SHOW = 500;
    private static final int REGISTER_SENSOR_DELAY_WHILE_AOD_ON = 1000;
    private static final int REGISTER_SENSOR_NO_DELAY_WHILE_AOD_ON = 0;
    private static final int STATE_HIDE = 0;
    private static final int STATE_SHOW = 1;
    private static final int STATE_UNKNOWN = -1;
    private static final int WAKELOCK_EXTRA_HOLDING_DURATION = 200;
    private static OnScreenFingerprintAODShowMech sInstance;
    private static Handler sWorkerHandler;
    private boolean mAODClockSwitchOn;
    private Context mContext;
    private boolean mDetecting;
    private Handler mHandler;
    private boolean mMotionMoving;
    private Sensor mMotionSensor;
    private OnScreenFingerprintOpticalAnimCtrl mOnFingerprintOpticalAnimCtrl;
    private boolean mProxSensorRegistered;
    private boolean mProximityNear;
    private Runnable mRealHideRunnable;
    private SensorManager mSensorManager;
    private boolean mShowInScreenOff;
    private PowerManager.WakeLock mWakeLock;
    private static final String TAG = "OnScreenFingerprintAODShowMech";
    private static HandlerThread sWorkerThread = new HandlerThread(TAG);
    private int mShowInAOD = -1;
    private ArrayList<OnScreenFingerprintAODShowMechListener> mListeners = new ArrayList<>();
    private SensorEventListener mProxSensorListener = new SensorEventListener() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintAODShowMech.1
        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int i) {
        }

        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent sensorEvent) {
            if (!AodData.getInstance(OnScreenFingerprintAODShowMech.this.mContext).isHideFromReset()) {
                OnScreenFingerprintAODShowMech.this.mProximityNear = sensorEvent.values[0] == 0.0f;
                LogUtil.normal(LogUtil.TAG_AOD, OnScreenFingerprintAODShowMech.TAG, "onSensorChanged: mProximityNear " + OnScreenFingerprintAODShowMech.this.mProximityNear);
                AodManager.getInstance(OnScreenFingerprintAODShowMech.this.mContext).setCurrentNearState(OnScreenFingerprintAODShowMech.this.mProximityNear);
                AodManager.getInstance(OnScreenFingerprintAODShowMech.this.mContext).setOnNearState(OnScreenFingerprintAODShowMech.this.mProximityNear);
                if (!OnScreenFingerprintAODShowMech.this.mProximityNear || AodData.getInstance(OnScreenFingerprintAODShowMech.this.mContext).isAodIsInShow()) {
                    if (OnScreenFingerprintAODShowMech.this.mProximityNear || !AodData.getInstance(OnScreenFingerprintAODShowMech.this.mContext).isAodIsInShow()) {
                        AodManager.getInstance(OnScreenFingerprintAODShowMech.this.mContext).acquireWakeLock(OnScreenFingerprintAODShowMech.this.mProximityNear ? 5000L : 0L);
                        AodThreadUtil.removeCallbacksInWorkThread(OnScreenFingerprintAODShowMech.this.mNotifyAodClockRunnable);
                        AodThreadUtil.runOnWorkThreadDelay(OnScreenFingerprintAODShowMech.this.mNotifyAodClockRunnable, OnScreenFingerprintAODShowMech.this.mProximityNear ? 4000L : 500L);
                        return;
                    } else {
                        AodThreadUtil.removeCallbacksInWorkThread(OnScreenFingerprintAODShowMech.this.mNotifyAodClockRunnable);
                        LogUtil.normal(LogUtil.TAG_AOD, OnScreenFingerprintAODShowMech.TAG, "onSensorChanged: aod is already in show");
                        return;
                    }
                }
                AodThreadUtil.removeCallbacksInWorkThread(OnScreenFingerprintAODShowMech.this.mNotifyAodClockRunnable);
                LogUtil.normal(LogUtil.TAG_AOD, OnScreenFingerprintAODShowMech.TAG, "onSensorChanged: aod is not in show");
                return;
            }
            LogUtil.normal(LogUtil.TAG_AOD, OnScreenFingerprintAODShowMech.TAG, "onSensorChanged: return for hide from reset");
        }
    };
    private Runnable mNotifyAodClockRunnable = new Runnable() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintAODShowMech.2
        @Override // java.lang.Runnable
        public void run() {
            OnScreenFingerprintAODShowMech onScreenFingerprintAODShowMech = OnScreenFingerprintAODShowMech.this;
            onScreenFingerprintAODShowMech.notifyAODClock(!onScreenFingerprintAODShowMech.mProximityNear);
        }
    };
    private Runnable mNotifyAodMoveRunnable = new Runnable() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintAODShowMech.3
        @Override // java.lang.Runnable
        public void run() {
            AodData.getInstance(OnScreenFingerprintAODShowMech.this.mContext).updateMobileDisplayCount();
            OnScreenFingerprintAODShowMech onScreenFingerprintAODShowMech = OnScreenFingerprintAODShowMech.this;
            onScreenFingerprintAODShowMech.notifyAODClock(onScreenFingerprintAODShowMech.mMotionMoving);
            AodManager.getInstance(OnScreenFingerprintAODShowMech.this.mContext).releaseWakeLock();
        }
    };
    private Runnable mHideTask = new Runnable() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintAODShowMech.4
        @Override // java.lang.Runnable
        public void run() {
            OnScreenFingerprintAODShowMech onScreenFingerprintAODShowMech = OnScreenFingerprintAODShowMech.this;
            onScreenFingerprintAODShowMech.hide(onScreenFingerprintAODShowMech.mProximityNear);
        }
    };
    private SensorEventListener mAMDSensorListener = new SensorEventListener() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintAODShowMech.5
        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int i) {
        }

        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent sensorEvent) {
            LogUtil.normal(LogUtil.TAG_KEYGUARD, OnScreenFingerprintAODShowMech.TAG, "onSensorChanged AMD-val=" + sensorEvent.values[0] + ",mAODClockSwitchOn:" + OnScreenFingerprintAODShowMech.this.mAODClockSwitchOn);
            OnScreenFingerprintAODShowMech.this.mMotionMoving = sensorEvent.values[0] == OnScreenFingerprintAODShowMech.AMD_SENSOR_MOVING;
            if (!OnScreenFingerprintAODShowMech.this.mMotionMoving) {
                if (OnScreenFingerprintAODShowMech.this.mAODClockSwitchOn) {
                    AodData.getInstance(OnScreenFingerprintAODShowMech.this.mContext).setIsMoving(false);
                    OnScreenFingerprintAODShowMech.sWorkerHandler.postDelayed(OnScreenFingerprintAODShowMech.this.mHideTask, 100L);
                    return;
                } else {
                    OnScreenFingerprintAODShowMech.this.hide(false);
                    return;
                }
            }
            if (FeatureOption.isPlatformMtk()) {
                OnScreenFingerprintControl.getInstanace(OnScreenFingerprintAODShowMech.this.mContext).requestDraw(300);
            }
            if (OnScreenFingerprintAODShowMech.this.mAODClockSwitchOn) {
                AodData.getInstance(OnScreenFingerprintAODShowMech.this.mContext).setIsMoving(true);
                if (!AodData.getInstance(OnScreenFingerprintAODShowMech.this.mContext).isAodIsInShow()) {
                    AodData.getInstance(OnScreenFingerprintAODShowMech.this.mContext).setHideFromReset(false);
                    AodThreadUtil.removeCallbacksInWorkThread(OnScreenFingerprintAODShowMech.this.mNotifyAodMoveRunnable);
                    AodThreadUtil.runOnWorkThreadDelay(OnScreenFingerprintAODShowMech.this.mNotifyAodMoveRunnable, 200L);
                    AodManager.getInstance(OnScreenFingerprintAODShowMech.this.mContext).acquireWakeLock(200L);
                }
            }
            OnScreenFingerprintAODShowMech.sWorkerHandler.removeCallbacks(OnScreenFingerprintAODShowMech.this.mHideTask);
            OnScreenFingerprintAODShowMech.this.show();
        }
    };
    private ContentObserver mShowInScreenOffObserver = new ContentObserver(sWorkerHandler) { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintAODShowMech.6
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            OnScreenFingerprintAODShowMech.this.handleAODClockSwitchChange();
        }
    };
    private Runnable mStartTask = new Runnable() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintAODShowMech.7
        @Override // java.lang.Runnable
        public void run() {
            OnScreenFingerprintAODShowMech.this.startImpl();
        }
    };
    private Runnable mStopTask = new Runnable() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintAODShowMech.8
        @Override // java.lang.Runnable
        public void run() {
            OnScreenFingerprintAODShowMech.this.stopImpl();
        }
    };

    public interface OnScreenFingerprintAODShowMechListener {
        public static final int HIDE_TRIGGERED_BY_AMDSENSOR = 1;
        public static final int HIDE_TRIGGERED_BY_PSENSOR = 2;
        public static final int SHOW = 0;

        void setVisibilityInAOD(int i);
    }

    static {
        sWorkerThread.start();
        sWorkerHandler = new Handler(sWorkerThread.getLooper());
    }

    public static synchronized OnScreenFingerprintAODShowMech getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new OnScreenFingerprintAODShowMech(context);
        }
        return sInstance;
    }

    private OnScreenFingerprintAODShowMech(Context context) {
        this.mContext = context;
        this.mSensorManager = (SensorManager) context.getSystemService("sensor");
        this.mMotionSensor = this.mSensorManager.getDefaultSensor(getMotionSensorType());
        handleAODClockSwitchChange();
        MultiUserContentHelper.registerForUserSwitch(this.mContext, MultiUserContentHelper.getSecureUri("Setting_AodEnableImmediate"), false, this.mShowInScreenOffObserver, -2);
        this.mOnFingerprintOpticalAnimCtrl = OnScreenFingerprintOpticalAnimCtrl.getInstance(context);
        this.mHandler = new Handler();
        PowerManager powerManager = (PowerManager) this.mContext.getSystemService("power");
        if (powerManager != null) {
            this.mWakeLock = powerManager.newWakeLock(1, TAG);
            this.mWakeLock.setReferenceCounted(false);
        }
    }

    private int getMotionSensorType() {
        if (!FeatureOption.isPlatformMtk()) {
            return AMD_SENSOR_TYPE;
        }
        try {
            Class<?> cls = Class.forName("android.hardware.Sensor");
            Field field = cls.getField("TYPE_OPPO_AMD");
            field.setAccessible(true);
            return field.getInt(cls);
        } catch (ClassNotFoundException e) {
            KgdLogUtil.normal(TAG, "getMotionSensorType " + e.getMessage());
            return ACTION_DETECT_SENSOR_TYPE;
        } catch (IllegalAccessException e2) {
            KgdLogUtil.normal(TAG, "getMotionSensorType " + e2.getMessage());
            return ACTION_DETECT_SENSOR_TYPE;
        } catch (NoSuchFieldException e3) {
            KgdLogUtil.normal(TAG, "getMotionSensorType " + e3.getMessage());
            return ACTION_DETECT_SENSOR_TYPE;
        }
    }

    protected void registerListener(OnScreenFingerprintAODShowMechListener onScreenFingerprintAODShowMechListener) {
        if (onScreenFingerprintAODShowMechListener == null) {
            return;
        }
        synchronized (this.mListeners) {
            Iterator<OnScreenFingerprintAODShowMechListener> it = this.mListeners.iterator();
            while (it.hasNext()) {
                if (it.next() == onScreenFingerprintAODShowMechListener) {
                    return;
                }
            }
            this.mListeners.add(onScreenFingerprintAODShowMechListener);
        }
    }

    protected void unregisterListener(OnScreenFingerprintAODShowMechListener onScreenFingerprintAODShowMechListener) {
        if (onScreenFingerprintAODShowMechListener == null) {
            return;
        }
        synchronized (this.mListeners) {
            this.mListeners.remove(onScreenFingerprintAODShowMechListener);
        }
    }

    private long getDelayForRegisterSensor() {
        return KeyguardFeatureOption.isTpProximitySensor() ? 1000L : 0L;
    }

    protected void start() {
        if (!sWorkerHandler.hasCallbacks(this.mStartTask)) {
            sWorkerHandler.postDelayed(this.mStartTask, getDelayForRegisterSensor());
        }
        sWorkerHandler.removeCallbacks(this.mStopTask);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startImpl() {
        if (this.mDetecting) {
            return;
        }
        this.mDetecting = true;
        LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "start");
        this.mShowInAOD = -1;
        this.mShowInScreenOff = Settings.Secure.getInt(this.mContext.getContentResolver(), KEY_SHOW_FINGERPRINT_IN_SCREEN_OFF, 0) == 1;
        if (OnScreenFingerprintControl.getInstanace(this.mContext).skipDrawAsPhoneCall()) {
            return;
        }
        Sensor sensor = this.mMotionSensor;
        if (sensor != null) {
            this.mSensorManager.registerListener(this.mAMDSensorListener, sensor, 3, sWorkerHandler);
            registerProximitySensor();
        } else {
            LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "can not get AMD-Motion-Sensor");
        }
    }

    protected void stop() {
        if (!sWorkerHandler.hasCallbacks(this.mStopTask)) {
            sWorkerHandler.post(this.mStopTask);
        }
        sWorkerHandler.removeCallbacks(this.mStartTask);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stopImpl() {
        if (this.mDetecting) {
            this.mDetecting = false;
            LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "stop");
            this.mShowInAOD = -1;
            cancelRealHideRunnable();
            this.mMotionMoving = false;
            this.mSensorManager.unregisterListener(this.mAMDSensorListener);
            unregisterProximitySensor();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void show() {
        if (this.mShowInAOD != 1 && this.mDetecting) {
            if (!this.mShowInScreenOff) {
                KgdLogUtil.normal(TAG, "show: return for show_fingerprint_when_screen_off ");
                return;
            }
            this.mShowInAOD = 1;
            LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, TestModeReceiver.EXTRA_TEST_MODE_SHOW);
            cancelRealHideRunnable();
            this.mOnFingerprintOpticalAnimCtrl.stopFadeOutAnimation();
            synchronized (this.mListeners) {
                Iterator<OnScreenFingerprintAODShowMechListener> it = this.mListeners.iterator();
                while (it.hasNext()) {
                    it.next().setVisibilityInAOD(0);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hide(final boolean z) {
        if (this.mShowInAOD != 0 && this.mDetecting) {
            if (!this.mShowInScreenOff) {
                KgdLogUtil.normal(TAG, "show: return for not show fingerprint when screen off ");
                return;
            }
            this.mShowInAOD = 0;
            LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "hide triggerByPSensor=" + z);
            if (this.mOnFingerprintOpticalAnimCtrl != null) {
                this.mRealHideRunnable = new Runnable() { // from class: com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintAODShowMech.9
                    @Override // java.lang.Runnable
                    public void run() {
                        OnScreenFingerprintAODShowMech.this.cancelRealHideRunnable();
                        LogUtil.normal(LogUtil.TAG_KEYGUARD, OnScreenFingerprintAODShowMech.TAG, "realHide ");
                        OnScreenFingerprintAODShowMech.this.realHide(z);
                    }
                };
                if (AodFeatureOptions.isSupportRamLessAod()) {
                    this.mRealHideRunnable.run();
                    return;
                }
                this.mOnFingerprintOpticalAnimCtrl.startFadeOutAnimation();
                long fadeOutAnimTime = (long) (this.mOnFingerprintOpticalAnimCtrl.getFadeOutAnimTime() * 1.3f);
                this.mHandler.postDelayed(this.mRealHideRunnable, fadeOutAnimTime);
                PowerManager.WakeLock wakeLock = this.mWakeLock;
                if (wakeLock != null) {
                    wakeLock.acquire(fadeOutAnimTime + 200);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void cancelRealHideRunnable() {
        this.mHandler.removeCallbacks(this.mRealHideRunnable);
        this.mRealHideRunnable = null;
        PowerManager.WakeLock wakeLock = this.mWakeLock;
        if (wakeLock != null) {
            wakeLock.release();
        }
    }

    public boolean execRealHide() {
        Runnable runnable = this.mRealHideRunnable;
        if (runnable == null) {
            return false;
        }
        runnable.run();
        return true;
    }

    public boolean doNotShowInAOD() {
        return this.mDetecting && this.mShowInAOD == 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void realHide(boolean z) {
        int i = z ? 2 : 1;
        synchronized (this.mListeners) {
            Iterator<OnScreenFingerprintAODShowMechListener> it = this.mListeners.iterator();
            while (it.hasNext()) {
                it.next().setVisibilityInAOD(i);
            }
        }
    }

    public void updateAODClockClient(boolean z) {
        if (KeyguardFeatureOption.isSupportOnScreenFingerprint() && this.mAODClockSwitchOn) {
            LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "updateAODClockClient connect=" + z);
        }
    }

    private void registerProximitySensor() {
        if (!this.mAODClockSwitchOn || this.mProxSensorRegistered) {
            return;
        }
        LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "registerProximitySensor");
        this.mProxSensorRegistered = true;
        SensorManager sensorManager = this.mSensorManager;
        sensorManager.registerListener(this.mProxSensorListener, sensorManager.getDefaultSensor(8), 3, sWorkerHandler);
    }

    private void unregisterProximitySensor() {
        LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "unregisterProximitySensor");
        this.mProxSensorRegistered = false;
        this.mSensorManager.unregisterListener(this.mProxSensorListener);
        AodManager.getInstance(this.mContext).setOnNearState(false);
        if (AodThreadUtil.hasCallbacksInWorkThread(this.mNotifyAodClockRunnable)) {
            AodThreadUtil.removeCallbacksInWorkThread(this.mNotifyAodClockRunnable);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAODClockSwitchChange() {
        int secureIntValue = MultiUserContentHelper.getSecureIntValue(this.mContext, "Setting_AodEnableImmediate", 0);
        this.mAODClockSwitchOn = secureIntValue == 1;
        LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "handleAODClockSwitchChange val=" + secureIntValue + ", mAODClockSwitchOn=" + this.mAODClockSwitchOn);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyAODClock(boolean z) {
        KgdLogUtil.normal(TAG, "notifyAODClock state = " + (z ? 1 : 0));
        ColorOSAodManager.getInstance().setAodNearState(z ? 1 : 0);
    }
}
