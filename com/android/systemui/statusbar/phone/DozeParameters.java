package com.android.systemui.statusbar.phone;

import android.content.Context;
import android.hardware.display.AmbientDisplayConfiguration;
import android.os.PowerManager;
import android.os.SystemProperties;
import android.text.TextUtils;
import android.util.MathUtils;
import android.util.SparseBooleanArray;
import com.android.internal.annotations.VisibleForTesting;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.doze.AlwaysOnDisplayPolicy;
import com.android.systemui.tuner.TunerService;
import com.coloros.common.util.ResourceUtil;
import java.io.PrintWriter;

/* JADX INFO: loaded from: classes2.dex */
public class DozeParameters implements TunerService.Tunable {
    public static final String DOZE_SENSORS_WAKE_UP_FULLY = "doze_sensors_wake_up_fully";
    private static final int MAX_DURATION = 60000;
    private static DozeParameters sInstance;
    private static IntInOutMatcher sPickupSubtypePerformsProxMatcher;
    private final AlwaysOnDisplayPolicy mAlwaysOnPolicy;
    private final AmbientDisplayConfiguration mAmbientDisplayConfiguration;
    private final Context mContext;
    private boolean mControlScreenOffAnimation = !getDisplayNeedsBlanking();
    private boolean mDozeAlwaysOn;
    private final PowerManager mPowerManager;
    public static final boolean FORCE_NO_BLANKING = SystemProperties.getBoolean("debug.force_no_blanking", false);
    public static final boolean FORCE_BLANKING = SystemProperties.getBoolean("debug.force_blanking", false);

    public static DozeParameters getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new DozeParameters(context);
        }
        return sInstance;
    }

    @VisibleForTesting
    protected DozeParameters(Context context) {
        this.mContext = context.getApplicationContext();
        this.mAmbientDisplayConfiguration = new AmbientDisplayConfiguration(this.mContext);
        this.mAlwaysOnPolicy = new AlwaysOnDisplayPolicy(this.mContext);
        this.mPowerManager = (PowerManager) this.mContext.getSystemService(PowerManager.class);
        this.mPowerManager.setDozeAfterScreenOff(!this.mControlScreenOffAnimation);
        TunerService tunerService = (TunerService) Dependency.get(TunerService.class);
        if (tunerService != null) {
            tunerService.addTunable(this, "doze_always_on", "accessibility_display_inversion_enabled");
        }
    }

    public void dump(PrintWriter printWriter) {
        printWriter.println("  DozeParameters:");
        printWriter.print("    getDisplayStateSupported(): ");
        printWriter.println(getDisplayStateSupported());
        printWriter.print("    getPulseDuration(): ");
        printWriter.println(getPulseDuration());
        printWriter.print("    getPulseInDuration(): ");
        printWriter.println(getPulseInDuration());
        printWriter.print("    getPulseInVisibleDuration(): ");
        printWriter.println(getPulseVisibleDuration());
        printWriter.print("    getPulseOutDuration(): ");
        printWriter.println(getPulseOutDuration());
        printWriter.print("    getPulseOnSigMotion(): ");
        printWriter.println(getPulseOnSigMotion());
        printWriter.print("    getVibrateOnSigMotion(): ");
        printWriter.println(getVibrateOnSigMotion());
        printWriter.print("    getVibrateOnPickup(): ");
        printWriter.println(getVibrateOnPickup());
        printWriter.print("    getProxCheckBeforePulse(): ");
        printWriter.println(getProxCheckBeforePulse());
        printWriter.print("    getPickupVibrationThreshold(): ");
        printWriter.println(getPickupVibrationThreshold());
        printWriter.print("    getPickupSubtypePerformsProxCheck(): ");
        printWriter.println(dumpPickupSubtypePerformsProxCheck());
    }

    private String dumpPickupSubtypePerformsProxCheck() {
        getPickupSubtypePerformsProxCheck(0);
        if (sPickupSubtypePerformsProxMatcher == null) {
            return "fallback: " + this.mContext.getResources().getBoolean(R.bool.doze_pickup_performs_proximity_check);
        }
        return "spec: " + sPickupSubtypePerformsProxMatcher.mSpec;
    }

    public boolean getDisplayStateSupported() {
        return getBoolean("doze.display.supported", R.bool.doze_display_state_supported);
    }

    public boolean getDozeSuspendDisplayStateSupported() {
        return this.mContext.getResources().getBoolean(R.bool.doze_suspend_display_state_supported);
    }

    public int getPulseDuration() {
        return getPulseInDuration() + getPulseVisibleDuration() + getPulseOutDuration();
    }

    public float getScreenBrightnessDoze() {
        return this.mContext.getResources().getInteger(ResourceUtil.android_integer_config_screenBrightnessDoze) / 255.0f;
    }

    public int getPulseInDuration() {
        return getInt("doze.pulse.duration.in", R.integer.doze_pulse_duration_in);
    }

    public int getPulseVisibleDuration() {
        return getInt("doze.pulse.duration.visible", R.integer.doze_pulse_duration_visible);
    }

    public int getPulseOutDuration() {
        return getInt("doze.pulse.duration.out", R.integer.doze_pulse_duration_out);
    }

    public boolean getPulseOnSigMotion() {
        return getBoolean("doze.pulse.sigmotion", R.bool.doze_pulse_on_significant_motion);
    }

    public boolean getVibrateOnSigMotion() {
        return SystemProperties.getBoolean("doze.vibrate.sigmotion", false);
    }

    public boolean getVibrateOnPickup() {
        return SystemProperties.getBoolean("doze.vibrate.pickup", false);
    }

    public boolean getProxCheckBeforePulse() {
        return getBoolean("doze.pulse.proxcheck", R.bool.doze_proximity_check_before_pulse);
    }

    public int getPickupVibrationThreshold() {
        return getInt("doze.pickup.vibration.threshold", R.integer.doze_pickup_vibration_threshold);
    }

    public long getWallpaperAodDuration() {
        if (shouldControlScreenOff()) {
            return 4500L;
        }
        return this.mAlwaysOnPolicy.wallpaperVisibilityDuration;
    }

    public long getWallpaperFadeOutDuration() {
        return this.mAlwaysOnPolicy.wallpaperFadeOutDuration;
    }

    public boolean getAlwaysOn() {
        return this.mDozeAlwaysOn;
    }

    public boolean getDisplayNeedsBlanking() {
        return FORCE_BLANKING || (!FORCE_NO_BLANKING && this.mContext.getResources().getBoolean(ResourceUtil.android_bool_config_displayBlanksAfterDoze));
    }

    public boolean shouldControlScreenOff() {
        return this.mControlScreenOffAnimation;
    }

    public void setControlScreenOffAnimation(boolean z) {
        if (this.mControlScreenOffAnimation == z) {
            return;
        }
        this.mControlScreenOffAnimation = z;
        getPowerManager().setDozeAfterScreenOff(!z);
    }

    @VisibleForTesting
    protected PowerManager getPowerManager() {
        return this.mPowerManager;
    }

    private boolean getBoolean(String str, int i) {
        return SystemProperties.getBoolean(str, this.mContext.getResources().getBoolean(i));
    }

    private int getInt(String str, int i) {
        return MathUtils.constrain(SystemProperties.getInt(str, this.mContext.getResources().getInteger(i)), 0, MAX_DURATION);
    }

    private String getString(String str, int i) {
        return SystemProperties.get(str, this.mContext.getString(i));
    }

    public boolean getPickupSubtypePerformsProxCheck(int i) {
        String string = getString("doze.pickup.proxcheck", R.string.doze_pickup_subtype_performs_proximity_check);
        if (TextUtils.isEmpty(string)) {
            return this.mContext.getResources().getBoolean(R.bool.doze_pickup_performs_proximity_check);
        }
        IntInOutMatcher intInOutMatcher = sPickupSubtypePerformsProxMatcher;
        if (intInOutMatcher == null || !TextUtils.equals(string, intInOutMatcher.mSpec)) {
            sPickupSubtypePerformsProxMatcher = new IntInOutMatcher(string);
        }
        return sPickupSubtypePerformsProxMatcher.isIn(i);
    }

    public int getPulseVisibleDurationExtended() {
        return getPulseVisibleDuration() * 2;
    }

    public boolean doubleTapReportsTouchCoordinates() {
        return this.mContext.getResources().getBoolean(R.bool.doze_double_tap_reports_touch_coordinates);
    }

    @Override // com.android.systemui.tuner.TunerService.Tunable
    public void onTuningChanged(String str, String str2) {
        this.mDozeAlwaysOn = this.mAmbientDisplayConfiguration.alwaysOnEnabled(-2);
    }

    public AlwaysOnDisplayPolicy getPolicy() {
        return this.mAlwaysOnPolicy;
    }

    public static class IntInOutMatcher {
        private static final char OUT_PREFIX = '!';
        private static final String WILDCARD = "*";
        private final boolean mDefaultIsIn;
        private final SparseBooleanArray mIsIn;
        final String mSpec;

        public IntInOutMatcher(String str) {
            if (TextUtils.isEmpty(str)) {
                throw new IllegalArgumentException("Spec must not be empty");
            }
            this.mSpec = str;
            this.mIsIn = new SparseBooleanArray();
            boolean z = false;
            boolean z2 = false;
            for (String str2 : str.split(NavigationBarInflaterView.BUTTON_SEPARATOR, -1)) {
                if (str2.length() == 0) {
                    throw new IllegalArgumentException("Illegal spec, must not have zero-length items: `" + str + "`");
                }
                boolean z3 = str2.charAt(0) != '!';
                String strSubstring = z3 ? str2 : str2.substring(1);
                if (str2.length() == 0) {
                    throw new IllegalArgumentException("Illegal spec, must not have zero-length items: `" + str + "`");
                }
                if (!WILDCARD.equals(strSubstring)) {
                    int i = Integer.parseInt(strSubstring);
                    if (this.mIsIn.indexOfKey(i) >= 0) {
                        throw new IllegalArgumentException("Illegal spec, `" + i + "` must not appear multiple times in `" + str + "`");
                    }
                    this.mIsIn.put(i, z3);
                } else {
                    if (z) {
                        throw new IllegalArgumentException("Illegal spec, `*` must not appear multiple times in `" + str + "`");
                    }
                    z2 = z3;
                    z = true;
                }
            }
            if (!z) {
                throw new IllegalArgumentException("Illegal spec, must specify either * or !*");
            }
            this.mDefaultIsIn = z2;
        }

        public boolean isIn(int i) {
            return this.mIsIn.get(i, this.mDefaultIsIn);
        }
    }
}
