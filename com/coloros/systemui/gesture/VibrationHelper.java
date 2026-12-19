package com.coloros.systemui.gesture;

import android.content.Context;
import android.media.AudioAttributes;
import android.os.Debug;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.Settings;
import com.android.systemui.Dependency;
import com.color.compat.os.VibratorNative;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.settingsvalue.CommonSettingsValueProxy;
import com.oppo.os.LinearmotorVibrator;
import com.oppo.os.WaveformEffect;

/* JADX INFO: loaded from: classes2.dex */
public class VibrationHelper {
    private static final String TAG = "VibrationHelper";
    private final Handler mBgHandler = new Handler((Looper) Dependency.get(Dependency.BG_LOOPER));
    private Context mContext;
    private Vibrator mVibrator;
    private static final AudioAttributes VIBRATION_ATTRIBUTES = new AudioAttributes.Builder().setContentType(4).setUsage(13).build();
    private static final long[] PATTERN_KEYBOARD_TOUCH = {0, 65};
    private static VibrationHelper sInstance = null;

    public boolean vibrateByEffect(VibrationEffect vibrationEffect) {
        return vibrationEffect != null;
    }

    private VibrationHelper(Context context) {
        this.mVibrator = (Vibrator) context.getSystemService("vibrator");
        this.mContext = context.getApplicationContext();
    }

    public static synchronized VibrationHelper getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new VibrationHelper(context);
        }
        return sInstance;
    }

    public void vibrateCustomized(final Context context, final int i, final boolean z) {
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "vibrateCustomized type=" + i + ",callers=" + Debug.getCallers(3));
        this.mBgHandler.post(new Runnable() { // from class: com.coloros.systemui.gesture.-$$Lambda$VibrationHelper$9Mru90n5xBnyok0I5FwOfwrbsVk
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$vibrateCustomized$0$VibrationHelper(z, context, i);
            }
        });
    }

    public /* synthetic */ void lambda$vibrateCustomized$0$VibrationHelper(boolean z, Context context, int i) {
        if ((Settings.System.getIntForUser(this.mContext.getContentResolver(), CommonSettingsValueProxy.KEY_HAPTIC_FEEDBACK, 0, -2) == 0) && !z) {
            LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "vibrateCustomized hapticsDisabled!");
            return;
        }
        if (!this.mVibrator.hasVibrator()) {
            LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "vibrateForGesture no vibrator!");
        } else {
            if (vibrateByLinearmotorVibrator(context, i) || vibrateLinearOneShot()) {
                return;
            }
            this.mVibrator.vibrate(350L);
        }
    }

    public boolean vibrateByLinearmotorVibrator(Context context, int i) {
        try {
            LinearmotorVibrator linearmotorVibrator = (LinearmotorVibrator) context.getSystemService("linearmotor");
            if (linearmotorVibrator == null) {
                return false;
            }
            linearmotorVibrator.vibrate(new WaveformEffect.Builder().setEffectType(i).build());
            return true;
        } catch (Throwable th) {
            LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "vibrateByLinearmotorVibrator t:" + th);
            return false;
        }
    }

    public boolean performHapticFeedback(boolean z) {
        if (!this.mVibrator.hasVibrator()) {
            return false;
        }
        if (!(Settings.System.getIntForUser(this.mContext.getContentResolver(), CommonSettingsValueProxy.KEY_HAPTIC_FEEDBACK, 0, -2) == 0) || z) {
            return FeatureOption.isLinearMotorSupport() ? vibrateLinearOneShot() : vibrateByEffect(VibrationEffect.get(0));
        }
        return false;
    }

    public boolean performKeyboardTouchFeedback() {
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "performKeyboardTouchFeedback: ");
        if (!this.mVibrator.hasVibrator()) {
            return false;
        }
        if (Settings.System.getIntForUser(this.mContext.getContentResolver(), CommonSettingsValueProxy.KEY_HAPTIC_FEEDBACK, 0, -2) == 0) {
            return false;
        }
        if (FeatureOption.isLinearMotorSupport()) {
            return vibrateLinearOneShot();
        }
        this.mVibrator.vibrate(PATTERN_KEYBOARD_TOUCH, -1);
        return true;
    }

    public boolean vibrateLinearOneShot() {
        VibrationEffect vibrationEffectCreateOneShot;
        if (!FeatureOption.isLinearMotorSupport() || (vibrationEffectCreateOneShot = VibrationEffect.createOneShot(VibratorNative.RAPID_MIDDLE_ONESHOT_TIME, VibratorNative.MIDDLE_AMPLITUDE)) == null) {
            return false;
        }
        VibratorNative.linerMotorVibrate(this.mVibrator, vibrationEffectCreateOneShot);
        return true;
    }
}
