package com.color.compat.os;

import android.media.AudioAttributes;
import android.os.VibrationEffect;
import android.os.Vibrator;
import androidx.annotation.RequiresApi;
import com.color.inner.os.VibratorWrapper;

/* JADX INFO: loaded from: classes2.dex */
public class VibratorNative {

    @RequiresApi(api = 29)
    public static long LONG_MIDDLE_ONESHOT_TIME = 150;

    @RequiresApi(api = 29)
    public static long LONG_STRONG_ONESHOT_TIME = 400;

    @RequiresApi(api = 29)
    public static int MIDDLE_AMPLITUDE = 175;

    @RequiresApi(api = 29)
    public static long RAPID_MIDDLE_ONESHOT_TIME = 50;

    @RequiresApi(api = 29)
    public static long RAPID_WEAK_ONESHOT_TIME = 25;

    @RequiresApi(api = 29)
    public static int STRONG_AMPLITUDE = 250;
    private static final String TAG = "VibratorNative";

    @RequiresApi(api = 29)
    public static int WEAK_AMPLITUDE = 100;

    @RequiresApi(api = 29)
    public static long[] RAPID_MIDDLE_WAVEFORM_TIME = VibratorWrapper.RAPID_MIDDLE_WAVEFORM_TIME;

    @RequiresApi(api = 29)
    public static int[] RAPID_MIDDLE_WAVEFORM_AMPLITUDE = VibratorWrapper.RAPID_MIDDLE_WAVEFORM_AMPLITUDE;

    @RequiresApi(api = 29)
    public static long[] RAPID_STRONG_WAVEFORM_TIME = VibratorWrapper.RAPID_STRONG_WAVEFORM_TIME;

    @RequiresApi(api = 29)
    public static int[] RAPID_STRONG_WAVEFORM_AMPLITUDE = VibratorWrapper.RAPID_STRONG_WAVEFORM_AMPLITUDE;

    private VibratorNative() {
    }

    @RequiresApi(api = 29)
    public static void linerMotorVibrate(Vibrator vibrator, VibrationEffect vibrationEffect) {
        VibratorWrapper.linerMotorVibrate(vibrator, vibrationEffect, (AudioAttributes) null);
    }

    @RequiresApi(api = 29)
    private static void linerMotorVibrate(Vibrator vibrator, VibrationEffect vibrationEffect, AudioAttributes audioAttributes) {
        VibratorWrapper.linerMotorVibrate(vibrator, vibrationEffect, audioAttributes);
    }
}
