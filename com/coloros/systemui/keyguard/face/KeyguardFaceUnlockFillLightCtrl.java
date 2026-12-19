package com.coloros.systemui.keyguard.face;

import android.animation.ValueAnimator;
import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.LinearInterpolator;
import android.widget.ImageView;
import android.widget.TextView;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.systemui.R;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.face.view.KeyguardFaceFillLightView;
import com.coloros.systemui.keyguard.helper.ScreenResolutionHelper;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.view.KeyguardFakeAppLayer;
import com.coloros.systemui.qs.util.QsSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardFaceUnlockFillLightCtrl {
    private static final float BLACK_MASK_MAX_ALPHA = 0.6f;
    private static final float BLACK_MASK_MIN_ALPHA = 0.25f;
    private static final long BRIGHTNESS_ANIM_DURATION = 2000;
    private static final float EXPONENTIAL_SCREEN_TARGET_BRIGHTNESS = 0.4f;
    private static final int HIDE_FILLLIGHT_DELAY = 150;
    private static final float LIGHT_UP_GAP = 0.0f;
    public static final float MAX_SCREEN_BRIGHTNESS = 255.0f;
    private static final float NORMAL_SCREEN_TARGET_BRIGHTNESS = 0.1f;
    private static final float PROXIMITY_UP_GAP = 0.0f;
    private static final int RECHECK_DURATION = 10000;
    public static final int STATE_FILL_LIGHT_CANCELED = 0;
    public static final int STATE_FILL_LIGHT_STARTED = 1;
    private static final String TAG = "KeyguardFaceUnlockFillLightCtrl";
    public static final int TYPE_FACE_FILL_LIGHT = 2310;
    private static final long USER_ACTION_INTERVAL_THRESHOLD = 250;
    private static volatile KeyguardFaceUnlockFillLightCtrl sInstance;
    private ImageView mBlackMask;
    private ValueAnimator mBrightnessAnim;
    private Context mContext;
    private TextView mDismissTextView;
    private ImageView mFacialImageView;
    private SensorManager mSensorManager;
    private boolean mShowFillLight;
    private KeyguardFaceFillLightView mView;
    private WindowManager mWindowManager;
    private int mFillLightState = 0;
    private Handler mUIHandler = new Handler(Looper.getMainLooper());
    private Runnable mRecheckTask = new Runnable() { // from class: com.coloros.systemui.keyguard.face.-$$Lambda$6-3GUnllyldoih3V9O987vYVbm4
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.stopFillLightControl();
        }
    };
    private Runnable mHideFillLightTask = new Runnable() { // from class: com.coloros.systemui.keyguard.face.-$$Lambda$KeyguardFaceUnlockFillLightCtrl$i17lCQrgFcbfQkw8FpuHjR0-7R4
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.hideFillLight();
        }
    };
    private float mTargetBrightness = 0.1f;
    private SensorEventListener mSensorListener = new SensorEventListener() { // from class: com.coloros.systemui.keyguard.face.KeyguardFaceUnlockFillLightCtrl.1
        private boolean mLightCheckOk;
        private long mLightTimeStamp;
        private boolean mProximityCheckOk;
        private long mProximityTimeStamp;

        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int i) {
        }

        private void clearState() {
            this.mProximityTimeStamp = 0L;
            this.mLightTimeStamp = 0L;
            this.mProximityCheckOk = false;
            this.mLightCheckOk = false;
        }

        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent sensorEvent) {
            int type = sensorEvent.sensor.getType();
            StringBuilder sb = new StringBuilder();
            sb.append("onSensorChanged ");
            sb.append(type == 8 ? "PROXIMITY" : "LIGHT");
            sb.append(" value=");
            sb.append(sensorEvent.values[0]);
            LogUtil.normal(LogUtil.TAG_KEYGUARD, KeyguardFaceUnlockFillLightCtrl.TAG, sb.toString());
            if (type == 8) {
                clearState();
                this.mProximityCheckOk = sensorEvent.values[0] > 0.0f;
                this.mProximityTimeStamp = SystemClock.elapsedRealtime();
            } else if (type == 5) {
                this.mLightCheckOk = sensorEvent.values[0] <= 0.0f;
                this.mLightTimeStamp = SystemClock.elapsedRealtime();
            }
            if (this.mProximityCheckOk && this.mLightCheckOk && Math.abs(this.mProximityTimeStamp - this.mLightTimeStamp) < KeyguardFaceUnlockFillLightCtrl.USER_ACTION_INTERVAL_THRESHOLD) {
                clearState();
                KeyguardFaceUnlockFillLightCtrl.this.startFillLightControl();
            }
        }
    };
    private Runnable mUpdateRunnable = new Runnable() { // from class: com.coloros.systemui.keyguard.face.KeyguardFaceUnlockFillLightCtrl.2
        @Override // java.lang.Runnable
        public void run() {
            KeyguardFaceUnlockFillLightCtrl.this.mUIHandler.removeCallbacks(KeyguardFaceUnlockFillLightCtrl.this.mRecheckTask);
            if (KeyguardFaceUnlockFillLightCtrl.this.mFillLightState == 1) {
                KeyguardFaceUnlockFillLightCtrl.this.mUIHandler.removeCallbacks(KeyguardFaceUnlockFillLightCtrl.this.mHideFillLightTask);
                KeyguardFaceUnlockFillLightCtrl.this.mUIHandler.postDelayed(KeyguardFaceUnlockFillLightCtrl.this.mRecheckTask, 10000L);
                KeyguardFaceUnlockFillLightCtrl.this.showFillLight();
            } else if (KeyguardFakeAppLayer.getInstance(KeyguardFaceUnlockFillLightCtrl.this.mContext).isFakeAppLayerComposed() || (!KeyguardUpdateMonitor.getInstance(KeyguardFaceUnlockFillLightCtrl.this.mContext).isFingerprintAuthSucceed() && (!KeyguardUpdateMonitor.getInstance(KeyguardFaceUnlockFillLightCtrl.this.mContext).isFaceAuthSucceed() || KeyguardFaceUnlockHelper.getInstance(KeyguardFaceUnlockFillLightCtrl.this.mContext).isFaceAuthStayOnKeyguard()))) {
                if (KeyguardFaceUnlockFillLightCtrl.this.mUIHandler.hasCallbacks(KeyguardFaceUnlockFillLightCtrl.this.mHideFillLightTask)) {
                    return;
                }
                KeyguardFaceUnlockFillLightCtrl.this.hideFillLight();
            } else {
                KeyguardFaceUnlockFillLightCtrl.this.mUIHandler.removeCallbacks(KeyguardFaceUnlockFillLightCtrl.this.mHideFillLightTask);
                KeyguardFaceUnlockFillLightCtrl.this.mUIHandler.postDelayed(KeyguardFaceUnlockFillLightCtrl.this.mHideFillLightTask, 150L);
            }
        }
    };
    private WindowManager.LayoutParams mParams = new WindowManager.LayoutParams();

    private KeyguardFaceUnlockFillLightCtrl(Context context) {
        this.mContext = context;
        this.mSensorManager = (SensorManager) context.getSystemService("sensor");
        this.mWindowManager = (WindowManager) this.mContext.getSystemService("window");
        initView();
    }

    public static KeyguardFaceUnlockFillLightCtrl getInstance(Context context) {
        if (sInstance == null) {
            synchronized (KeyguardFaceUnlockFillLightCtrl.class) {
                if (sInstance == null) {
                    sInstance = new KeyguardFaceUnlockFillLightCtrl(context);
                }
            }
        }
        return sInstance;
    }

    public void initView() {
        int baseDisplayWidth = ScreenResolutionHelper.getInstance(this.mContext).getBaseDisplayWidth();
        int baseDisplayHeight = ScreenResolutionHelper.getInstance(this.mContext).getBaseDisplayHeight();
        this.mView = (KeyguardFaceFillLightView) LayoutInflater.from(this.mContext).inflate(R.layout.kgd_faceunlock_fill_light_view, (ViewGroup) null);
        this.mView.setVisibility(0);
        WindowManager.LayoutParams layoutParams = this.mParams;
        layoutParams.height = baseDisplayHeight;
        layoutParams.width = baseDisplayWidth;
        layoutParams.gravity = 49;
        layoutParams.format = -2;
        layoutParams.type = TYPE_FACE_FILL_LIGHT;
        layoutParams.setTitle("FaceUnlockFillLightView");
        WindowManager.LayoutParams layoutParams2 = this.mParams;
        layoutParams2.flags = layoutParams2.flags | 256 | 1024;
        this.mParams.privateFlags |= 16;
        this.mParams.screenBrightness = -1.0f;
        this.mView.findViewById(R.id.keyguard_fill_light_dismiss).setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.keyguard.face.KeyguardFaceUnlockFillLightCtrl.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                LogUtil.normal(LogUtil.TAG_KEYGUARD, KeyguardFaceUnlockFillLightCtrl.TAG, "stop fill-light control by user click");
                KeyguardFaceUnlockFillLightCtrl.this.stopFillLightControl();
            }
        });
        this.mBlackMask = (ImageView) this.mView.findViewById(R.id.Keyguard_fill_light_black_mask);
        this.mBlackMask.setAlpha(0.6f);
        this.mBlackMask.setVisibility(4);
        if (KeyguardFeatureOption.isExponentialBrightnessMode() || KeyguardFeatureOption.isSupportIndexBrightness()) {
            this.mTargetBrightness = 0.4f;
        }
        this.mFacialImageView = (ImageView) this.mView.findViewById(R.id.keyguard_fill_light_face);
        this.mDismissTextView = (TextView) this.mView.findViewById(R.id.keyguard_fill_light_dismiss);
    }

    public void startListeningFillLight() {
        if (this.mView != null && KeyguardFeatureOption.isSupportFaceUnlock() && KeyguardFaceUnlockHelper.getInstance(this.mContext).isFaceUnlockFillLightEnable()) {
            LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "start listening fill light");
            registerSensorListener();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startFillLightControl() {
        unregisterSensorListener();
        if (canExecuteFillLight()) {
            LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "startFillLightControl");
            this.mFillLightState = 1;
            updateFillLightView();
        }
    }

    public void onScreenTurnedOff() {
        if (KeyguardFaceUnlockHelper.getInstance(this.mContext).getPowerOff()) {
            unregisterSensorListener();
            if (isShow()) {
                stopFillLightControl();
            }
        }
    }

    public void stopFillLightControl() {
        if (this.mView != null && KeyguardFeatureOption.isSupportFaceUnlock() && KeyguardFaceUnlockHelper.getInstance(this.mContext).isFaceUnlockFillLightEnable()) {
            LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "stopFillLightControl");
            this.mFillLightState = 0;
            unregisterSensorListener();
            updateFillLightView();
        }
    }

    private void updateFillLightView() {
        if (this.mUIHandler.hasCallbacks(this.mUpdateRunnable)) {
            return;
        }
        execInMainThread(this.mUpdateRunnable);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showFillLight() {
        if (this.mShowFillLight) {
            return;
        }
        KgdLogUtil.normal(TAG, "showFillLight");
        this.mFacialImageView.setImageResource(R.drawable.faceunlock_facial_light);
        this.mDismissTextView.setTextColor(this.mContext.getResources().getColor(R.color.keyguard_fill_light_dismiss_color));
        int baseDisplayWidth = ScreenResolutionHelper.getInstance(this.mContext).getBaseDisplayWidth();
        int baseDisplayHeight = ScreenResolutionHelper.getInstance(this.mContext).getBaseDisplayHeight();
        WindowManager.LayoutParams layoutParams = this.mParams;
        layoutParams.width = baseDisplayWidth;
        layoutParams.height = baseDisplayHeight;
        try {
            this.mWindowManager.addView(this.mView, layoutParams);
        } catch (IllegalStateException unused) {
            KgdLogUtil.normal(TAG, "add view fails");
        }
        float brightness = QsSettingsValueProxy.getBrightness(this.mContext, 0) / 255.0f;
        KgdLogUtil.normal(TAG, "get the actualBrightness = " + brightness);
        if (brightness > 1.0f) {
            brightness = 1.0f;
        }
        float f = this.mTargetBrightness;
        if (brightness <= f) {
            this.mBrightnessAnim = getBrightnessAnim(brightness, f, BRIGHTNESS_ANIM_DURATION);
            this.mBlackMask.setVisibility(4);
        } else {
            this.mBlackMask.setVisibility(0);
            this.mBlackMask.setAlpha(((float) (((double) (brightness - f)) * ((double) (0.35000002f / (1.0f - f))))) + 0.25f);
            this.mBrightnessAnim = getBrightnessAnim(brightness, brightness, BRIGHTNESS_ANIM_DURATION);
        }
        this.mBrightnessAnim.start();
        this.mShowFillLight = true;
    }

    private ValueAnimator getBrightnessAnim(float f, float f2, long j) {
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(f, f2);
        valueAnimatorOfFloat.setDuration(j);
        valueAnimatorOfFloat.setInterpolator(new LinearInterpolator());
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.keyguard.face.KeyguardFaceUnlockFillLightCtrl.4
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                if (KeyguardFaceUnlockFillLightCtrl.this.mView == null || !KeyguardFaceUnlockFillLightCtrl.this.mShowFillLight) {
                    return;
                }
                KeyguardFaceUnlockFillLightCtrl.this.mParams.screenBrightness = ((Float) valueAnimator.getAnimatedValue()).floatValue();
                try {
                    KeyguardFaceUnlockFillLightCtrl.this.mWindowManager.updateViewLayout(KeyguardFaceUnlockFillLightCtrl.this.mView, KeyguardFaceUnlockFillLightCtrl.this.mParams);
                } catch (IllegalStateException unused) {
                    KgdLogUtil.normal(KeyguardFaceUnlockFillLightCtrl.TAG, "brightness anim, update view fails");
                }
            }
        });
        return valueAnimatorOfFloat;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hideFillLight() {
        KeyguardFaceFillLightView keyguardFaceFillLightView;
        ValueAnimator valueAnimator = this.mBrightnessAnim;
        if (valueAnimator != null && valueAnimator.isRunning()) {
            this.mBrightnessAnim.cancel();
        }
        if (this.mShowFillLight || ((keyguardFaceFillLightView = this.mView) != null && keyguardFaceFillLightView.isAttachedToWindow())) {
            KgdLogUtil.normal(TAG, "hideFillLight");
            try {
                this.mWindowManager.removeViewImmediate(this.mView);
            } catch (IllegalStateException unused) {
                KgdLogUtil.normal(TAG, "remove view fails");
            }
            this.mFacialImageView.setImageDrawable(null);
            this.mShowFillLight = false;
        }
    }

    public boolean isShow() {
        if (KeyguardFeatureOption.isSupportFaceUnlock() && this.mView != null) {
            return this.mShowFillLight;
        }
        return false;
    }

    private void registerSensorListener() {
        unregisterSensorListener();
        LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "registerSensorListener");
        SensorManager sensorManager = this.mSensorManager;
        sensorManager.registerListener(this.mSensorListener, sensorManager.getDefaultSensor(8), 3, KeyguardFaceUnlockSwitchListener.sWorkerHandler);
        SensorManager sensorManager2 = this.mSensorManager;
        sensorManager2.registerListener(this.mSensorListener, sensorManager2.getDefaultSensor(5), 3, KeyguardFaceUnlockSwitchListener.sWorkerHandler);
    }

    private void unregisterSensorListener() {
        LogUtil.normal(LogUtil.TAG_KEYGUARD, TAG, "unregisterSensorListener");
        this.mSensorManager.unregisterListener(this.mSensorListener);
    }

    private boolean canExecuteFillLight() {
        if (!KeyguardFaceUnlockHelper.getInstance(this.mContext).isFaceUnlockFillLightEnable()) {
            return false;
        }
        KeyguardUpdateMonitor keyguardUpdateMonitor = KeyguardUpdateMonitor.getInstance(this.mContext);
        if (keyguardUpdateMonitor.isBouncer() && !keyguardUpdateMonitor.isShowFpWhenBouncer() && !KeyguardFeatureOption.isSupportMotorHardWare()) {
            KgdLogUtil.normal(TAG, "canExecuteFillLight, in bouncer for no motor hardware");
            return false;
        }
        if (keyguardUpdateMonitor.isFaceDetectionRunning() && ((keyguardUpdateMonitor.isKeyguardShowing() || KeyguardFaceUnlockHelper.getInstance(this.mContext).getPowerOn()) && !keyguardUpdateMonitor.isFaceAuthSucceed())) {
            return true;
        }
        KgdLogUtil.normal(TAG, "canExecuteFillLight, isFaceDetectionRunning=" + keyguardUpdateMonitor.isFaceDetectionRunning() + ",isKeyguardShowing=" + keyguardUpdateMonitor.isKeyguardShowing() + ",isFaceAuthSucceed=" + keyguardUpdateMonitor.isFaceAuthSucceed());
        return false;
    }

    public void handleResolutionChanged() {
        KeyguardFaceFillLightView keyguardFaceFillLightView = this.mView;
        if (keyguardFaceFillLightView != null) {
            keyguardFaceFillLightView.handleResolutionChanged();
        }
    }

    private void execInMainThread(Runnable runnable) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            runnable.run();
        } else {
            this.mUIHandler.postAtFrontOfQueue(runnable);
        }
    }
}
