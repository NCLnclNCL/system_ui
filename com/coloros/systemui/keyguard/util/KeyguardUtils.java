package com.coloros.systemui.keyguard.util;

import android.annotation.SuppressLint;
import android.app.ActivityManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.OppoPackageManager;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Point;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.SystemProperties;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.view.WindowManager;
import android.view.WindowManagerGlobal;
import androidx.core.view.ViewCompat;
import androidx.slice.core.SliceHints;
import color.support.v7.app.AlertDialog;
import com.android.internal.widget.LockPatternUtils;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.color.compat.os.VibratorNative;
import com.color.support.util.ColorChangeTextUtil;
import com.coloros.common.feature.CustomizeFeatureOption;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.common.settingsvalue.CommonSettingsValueProxy;
import com.coloros.systemui.common.settingsvalue.NavBarSettingsValueProxy;
import com.coloros.systemui.keyguard.lockdead.LockDeadUtil;
import com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintControl;
import com.coloros.systemui.keyguard.security.verify.KeyguardVerifyManager;
import com.coloros.systemui.keyguard.view.KeyguardFakeAppLayer;
import com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialMediator;
import com.coloros.systemui.qs.helper.UserSwitcherControllerHelper;
import com.coloros.wallpapersetter.ImageProcess;
import com.oppo.os.LinearmotorVibrator;
import com.oppo.os.WaveformEffect;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes2.dex */
public final class KeyguardUtils {
    private static final int BRIGHT_WALLPAPER_BRIGHTNESS = 196;
    public static final String CAMERA_INTENT_OPPO = "intent:#Intent;action=android.intent.action.MAIN;category=android.intent.category.LAUNCHER;component=com.oppo.camera/.Camera;end";
    private static final int CHANGE_WALLPAPER_DISABLED = 1;
    private static final String CHANGE_WALLPAPER_DISABLED_STATE = "changeWallpaperDisabledState";
    private static final int CHANGE_WALLPAPER_ENABLE = 0;
    public static final String DAIL_INTENT = "intent:#Intent;action=android.intent.action.MAIN;category=android.intent.category.LAUNCHER;component=com.android.contacts/.activities.DialtactsActivity;end";
    public static final String DAIL_INTENT_MR2 = "intent:#Intent;action=android.intent.action.MAIN;category=android.intent.category.LAUNCHER;component=com.android.contacts/.DialtactsActivityAlias;end";
    private static final long DEFALUT_LONG_VIBRATION_DURING_TIME = 300;
    private static final int DEFAULT_DISPLAY_DENSITY_DPI = 480;
    private static final String DEFAULT_OPPO_UNLOCK_CLASS = "com.android.systemui.keyguard.KeyguardService";
    public static final String DEFAULT_OPPO_UNLOCK_PKG = "com.android.systemui";
    public static final String DEFAULT_OPPO_UNLOCK_PKG_KEYGUARD = "com.android.keyguard";
    public static final String DOUBLE_LAYER_KEYGUARD_ACTION = "com.color.intent.action.keyguard";
    private static final float DP2PX_OFFSET = 0.5f;
    private static final long DURATION_FOR_STATUSBAR_RESHOW = 1000;
    private static final float EQUAL_THRESHOLD = 1.0E-6f;
    public static final int FLAG_ACTIVITY_KEEP_RESUME_WHEN_SLEEPING = 2048;
    private static final int JELLY_BEAN_MR1 = 17;
    public static final int KEYGUARD_MODE_DEFAULT = 0;
    public static final int KEYGUARD_MODE_PICTORIAL = 1;
    public static final int KEYGUARD_MODE_THEME = 2;
    private static final String KEYGUARD_SP_FILE_NAME = "keyguard_sp";
    public static final String MESSAGE_INTENT = "intent:#Intent;action=android.intent.action.MAIN;category=android.intent.category.LAUNCHER;component=com.android.mms/.ui.ConversationList;end";
    public static final String MUSIC_PLAYER_INTENT = "intent:#Intent;action=android.intent.action.MAIN;category=android.intent.category.LAUNCHER;component=com.oppo.music/.MainListActivity;end";
    public static final String OPPO_UNLOCK_CHANGE_CLASS = "oppo_unlock_change_class";
    public static final String OPPO_UNLOCK_CHANGE_PKG = "oppo_unlock_change_pkg";
    public static final String SETTING_KEYGUARD_MODE = "oppo_keyguard_current_mode";
    public static final String SETTING_KEYGUARD_PICTORIAL_URI = "oppo_keyguard_current_pictorial_uri";
    public static final int START_CAMERA_KEYCODE = 289;
    private static final String SYSTEM_CRYPTO_TYPE = "ro.crypto.type";
    private static final String SYSTEM_CRYPTO_TYPE_DEFAULT = "block";
    private static final String SYSTEM_CRYPTO_TYPE_FILE = "file";
    private static final String TAG = "KeyguardUtils";
    private static final int TALK_TO_SF_CODE_21003 = 21003;
    private static String sCryptoType;
    private static String sFbeModeState;
    private static int sInitialDisplayDensity;
    private static volatile KeyguardUtils sKeyguardUtils;
    private static LinearmotorVibrator sLinearmotorVibrator;
    private static int sScreenHeight;
    private static int sScreenWidth;
    private static String sSecureState;
    private static volatile boolean sStatusBarShow;
    private static IBinder sSurfaceFlinger;
    private Context mContext;
    private int mDisplayWidth = -1;
    private Vibrator mVibrator;
    private static final long DEFALUT_SHORT_VIBRATION_DURING_TIME = 50;
    private static final long[] VIBRATE_PATTERN_WHEN_VERIFY_FAIL = {0, DEFALUT_SHORT_VIBRATION_DURING_TIME, 75, DEFALUT_SHORT_VIBRATION_DURING_TIME};
    private static final float[] SCRIM_MATRIX = {1.0f, 0.0f, 0.0f, 0.0f, -25.0f, 0.0f, 1.0f, 0.0f, 0.0f, -25.0f, 0.0f, 0.0f, 1.0f, 0.0f, -25.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f};
    private static Runnable sShowTask = new Runnable() { // from class: com.coloros.systemui.keyguard.util.KeyguardUtils.1
        @Override // java.lang.Runnable
        public void run() {
            try {
                Parcel parcelObtain = Parcel.obtain();
                parcelObtain.writeInterfaceToken("android.ui.ISurfaceComposer");
                parcelObtain.writeString("StatusBar");
                parcelObtain.writeBoolean(!KeyguardUtils.sStatusBarShow);
                KeyguardUtils.talkToSurfaceFlinger(KeyguardUtils.TALK_TO_SF_CODE_21003, parcelObtain);
            } catch (Exception unused) {
            }
        }
    };
    private static Runnable sReshowTask = new Runnable() { // from class: com.coloros.systemui.keyguard.util.KeyguardUtils.2
        @Override // java.lang.Runnable
        public void run() {
            KeyguardUtils.setStatusBarShow(true);
        }
    };

    private KeyguardUtils(Context context) {
        this.mContext = context;
        updateScreenWH(context);
    }

    public static KeyguardUtils getKeyguardUtils(Context context) {
        if (sKeyguardUtils == null) {
            synchronized (KeyguardUtils.class) {
                if (sKeyguardUtils == null) {
                    sKeyguardUtils = new KeyguardUtils(context);
                }
            }
        }
        return sKeyguardUtils;
    }

    public int getRealScreenWidth() {
        return sScreenWidth;
    }

    public int getRealScreenHeight() {
        return sScreenHeight;
    }

    public int getBaseDisplayWidthSize() {
        if (this.mDisplayWidth <= 0) {
            Point point = new Point(0, 0);
            try {
                WindowManagerGlobal.getWindowManagerService().getBaseDisplaySize(0, point);
            } catch (RemoteException e) {
                LogUtil.trace(LogUtil.TAG_COMMON, TAG, "getBaseDisplayWidthSize: " + e.getMessage(), e);
            }
            this.mDisplayWidth = point.x;
        }
        return this.mDisplayWidth;
    }

    /* JADX WARN: Code duplicated, block: B:40:0x0085 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    public String readDriverNode(String str) throws Throwable {
        BufferedReader bufferedReader;
        StringBuilder sb;
        String line = null;
        try {
            try {
                bufferedReader = new BufferedReader(new FileReader(str));
                try {
                    line = bufferedReader.readLine();
                    try {
                        bufferedReader.close();
                    } catch (IOException e) {
                        e = e;
                        sb = new StringBuilder();
                        sb.append("bufclose_IOException_e = ");
                        sb.append(e);
                        KgdLogUtil.wraning(TAG, sb.toString());
                    }
                } catch (FileNotFoundException e2) {
                    e = e2;
                    KgdLogUtil.wraning(TAG, "FileNotFoundException_e = " + e.getMessage());
                    if (bufferedReader != null) {
                        try {
                            bufferedReader.close();
                        } catch (IOException e3) {
                            e = e3;
                            sb = new StringBuilder();
                            sb.append("bufclose_IOException_e = ");
                            sb.append(e);
                            KgdLogUtil.wraning(TAG, sb.toString());
                        }
                    }
                } catch (IOException e4) {
                    e = e4;
                    KgdLogUtil.wraning(TAG, "IOException_e = " + e.getMessage());
                    if (bufferedReader != null) {
                        try {
                            bufferedReader.close();
                        } catch (IOException e5) {
                            e = e5;
                            sb = new StringBuilder();
                            sb.append("bufclose_IOException_e = ");
                            sb.append(e);
                            KgdLogUtil.wraning(TAG, sb.toString());
                        }
                    }
                }
            } catch (FileNotFoundException e6) {
                e = e6;
                bufferedReader = null;
            } catch (IOException e7) {
                e = e7;
                bufferedReader = null;
            } catch (Throwable th) {
                th = th;
                bufferedReader = null;
                if (bufferedReader != null) {
                    try {
                        bufferedReader.close();
                    } catch (IOException e8) {
                        KgdLogUtil.wraning(TAG, "bufclose_IOException_e = " + e8);
                    }
                }
                throw th;
            }
            return line;
        } catch (Throwable th2) {
            th = th2;
            if (bufferedReader != null) {
                bufferedReader.close();
            }
            throw th;
        }
    }

    public static Bitmap captureBitmap(Bitmap bitmap, float f) {
        if (bitmap == null) {
            return null;
        }
        Matrix matrix = new Matrix();
        matrix.postScale(f, f);
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
    }

    public static Context getRemoteContext(Context context, String str) {
        try {
            return context.createPackageContext(str, 3);
        } catch (PackageManager.NameNotFoundException e) {
            KgdLogUtil.wraning(TAG, "NameNotFoundException = " + e.getMessage());
            return null;
        }
    }

    public static void setInitialDisplayDensity(int i) {
        sInitialDisplayDensity = i;
    }

    public static int getInitialDisplayDensity() {
        try {
            int iIntValue = Integer.valueOf(SystemProperties.get("persist.sys.display.density", "0")).intValue();
            KgdLogUtil.normal(TAG, "getInitialDisplayDensity  density=" + iIntValue);
            if (iIntValue != 0) {
                return iIntValue;
            }
            int initialDisplayDensity = WindowManagerGlobal.getWindowManagerService().getInitialDisplayDensity(0);
            KgdLogUtil.normal(TAG, "fail to read this property, get density form windowManagerService : " + initialDisplayDensity);
            return initialDisplayDensity;
        } catch (Exception e) {
            KgdLogUtil.wraning(TAG, "fail to getInitialDisplayDensity, e " + e);
            return DEFAULT_DISPLAY_DENSITY_DPI;
        }
    }

    public static Context updateDisplayConfiguration(Context context) {
        if (sInitialDisplayDensity <= 0) {
            sInitialDisplayDensity = getInitialDisplayDensity();
        }
        Configuration configuration = context.getResources().getConfiguration();
        configuration.densityDpi = sInitialDisplayDensity;
        Context contextCreateConfigurationContext = context.createConfigurationContext(configuration);
        if (contextCreateConfigurationContext != null && contextCreateConfigurationContext.getResources() != null && contextCreateConfigurationContext.getResources().getConfiguration() != null) {
            KgdLogUtil.normal(TAG, "updateDisplayConfiguration  sInitialDisplayDensity=" + sInitialDisplayDensity + ", updatedContext.dpi = " + contextCreateConfigurationContext.getResources().getConfiguration().densityDpi);
        }
        return contextCreateConfigurationContext;
    }

    public static void updateScreenWH(Context context) {
        Point point = new Point();
        WindowManager windowManager = (WindowManager) context.getSystemService("window");
        if (windowManager != null) {
            windowManager.getDefaultDisplay().getRealSize(point);
            KgdLogUtil.normal(TAG, "getRealSize is " + point);
            sScreenWidth = Math.min(point.x, point.y);
            sScreenHeight = Math.max(point.x, point.y);
        }
    }

    public static boolean isDefaultKeyguardInSettings(Context context) {
        if (isCustomizeForbidChangeWallPaper(context)) {
            return true;
        }
        String stringForUser = Settings.System.getStringForUser(context.getContentResolver(), "oppo_unlock_change_pkg", KeyguardUpdateMonitor.getCurrentUser());
        return TextUtils.isEmpty(stringForUser) || "com.android.systemui".equals(stringForUser) || DEFAULT_OPPO_UNLOCK_PKG_KEYGUARD.equals(stringForUser);
    }

    public static boolean hasPackage(Context context, String str) {
        if (context == null || TextUtils.isEmpty(str)) {
            return false;
        }
        try {
            context.getPackageManager().getApplicationInfo(str, 8192);
            return true;
        } catch (PackageManager.NameNotFoundException unused) {
            return false;
        }
    }

    public static ActivityManager.RunningTaskInfo getTopPackageTaskInfo(Context context) {
        List<ActivityManager.RunningTaskInfo> runningTasks;
        if (context == null || (runningTasks = ((ActivityManager) context.getSystemService(SliceHints.HINT_ACTIVITY)).getRunningTasks(1)) == null || runningTasks.size() == 0) {
            return null;
        }
        return runningTasks.get(0);
    }

    public void recoverToDefaultKeyguardSettings(Context context) {
        if (!isDefaultKeyguardInSettings(context)) {
            PictorialMediator.getInstance(context).enablePictorialSwitch(false);
        }
        Settings.System.putStringForUser(context.getContentResolver(), "oppo_unlock_change_pkg", "com.android.systemui", KeyguardUpdateMonitor.getCurrentUser());
        Settings.System.putStringForUser(context.getContentResolver(), OPPO_UNLOCK_CHANGE_CLASS, DEFAULT_OPPO_UNLOCK_CLASS, KeyguardUpdateMonitor.getCurrentUser());
    }

    public static boolean isFloatEqual(float f, float f2) {
        return Math.abs(f - f2) <= EQUAL_THRESHOLD;
    }

    public static Intent createColorKeyguardIntent(int i) {
        Intent uri = null;
        try {
            if (i == 1) {
                uri = Intent.parseUri(Build.VERSION.SDK_INT > 17 ? DAIL_INTENT_MR2 : DAIL_INTENT, 0);
                uri.setFlags(268435456);
            } else if (i == 3) {
                uri = Intent.parseUri(MESSAGE_INTENT, 0);
                uri.setFlags(268435456);
            } else {
                if (i != 4) {
                    if (i == 5) {
                        uri = Intent.parseUri(MUSIC_PLAYER_INTENT, 0);
                        uri.setFlags(268435456);
                    }
                    return uri;
                }
                uri = Intent.parseUri(CAMERA_INTENT_OPPO, 0);
                uri.setFlags(268435456);
                uri.addFlags(2048);
            }
        } catch (Exception e) {
            KgdLogUtil.wraning(TAG, "Exception = " + e.getMessage());
        }
        return uri;
    }

    public static boolean isArrayEmpty(byte[] bArr) {
        return bArr == null || bArr.length == 0;
    }

    public static byte[] getUTF8Bytes(String str) throws Throwable {
        ByteArrayOutputStream byteArrayOutputStream;
        DataOutputStream dataOutputStream;
        if (str == null) {
            return new byte[0];
        }
        try {
            return str.getBytes("UTF-8");
        } catch (UnsupportedEncodingException e) {
            KgdLogUtil.trace(TAG, "getUTF8Bytes UnsupportedEncodingException ue =", e);
            byte[] bArr = new byte[0];
            ByteArrayOutputStream byteArrayOutputStream2 = null;
            try {
                byteArrayOutputStream = new ByteArrayOutputStream();
                try {
                    dataOutputStream = new DataOutputStream(byteArrayOutputStream);
                    try {
                        dataOutputStream.writeUTF(str);
                        byte[] byteArray = byteArrayOutputStream.toByteArray();
                        byte[] bArr2 = new byte[byteArray.length - 2];
                        System.arraycopy(byteArray, 2, bArr2, 0, bArr2.length);
                        closeStreamSafely(byteArrayOutputStream);
                        closeStreamSafely(dataOutputStream);
                        return bArr2;
                    } catch (Exception unused) {
                        byteArrayOutputStream2 = byteArrayOutputStream;
                        try {
                            byte[] bArr3 = new byte[0];
                            closeStreamSafely(byteArrayOutputStream2);
                            closeStreamSafely(dataOutputStream);
                            return bArr3;
                        } catch (Throwable th) {
                            th = th;
                            byteArrayOutputStream = byteArrayOutputStream2;
                            closeStreamSafely(byteArrayOutputStream);
                            closeStreamSafely(dataOutputStream);
                            throw th;
                        }
                    } catch (Throwable th2) {
                        th = th2;
                        closeStreamSafely(byteArrayOutputStream);
                        closeStreamSafely(dataOutputStream);
                        throw th;
                    }
                } catch (Exception unused2) {
                    dataOutputStream = null;
                } catch (Throwable th3) {
                    th = th3;
                    dataOutputStream = null;
                }
            } catch (Exception unused3) {
                dataOutputStream = null;
            } catch (Throwable th4) {
                th = th4;
                byteArrayOutputStream = null;
                dataOutputStream = null;
            }
        }
    }

    public static byte[] intToByteArray(int i) throws Throwable {
        ByteArrayOutputStream byteArrayOutputStream;
        DataOutputStream dataOutputStream;
        byte[] byteArray = null;
        try {
            try {
                byteArrayOutputStream = new ByteArrayOutputStream();
                try {
                    dataOutputStream = new DataOutputStream(byteArrayOutputStream);
                    try {
                        dataOutputStream.writeInt(i);
                        byteArray = byteArrayOutputStream.toByteArray();
                    } catch (Exception e) {
                        e = e;
                        LogUtil.trace(LogUtil.TAG_COMMON, TAG, "intToByteArray e = " + e.getMessage(), e);
                    }
                } catch (Exception e2) {
                    e = e2;
                    dataOutputStream = null;
                } catch (Throwable th) {
                    th = th;
                    dataOutputStream = null;
                    closeStreamSafely(byteArrayOutputStream);
                    closeStreamSafely(dataOutputStream);
                    throw th;
                }
            } catch (Exception e3) {
                e = e3;
                byteArrayOutputStream = null;
                dataOutputStream = null;
            } catch (Throwable th2) {
                th = th2;
                byteArrayOutputStream = null;
                dataOutputStream = null;
            }
            closeStreamSafely(byteArrayOutputStream);
            closeStreamSafely(dataOutputStream);
            return byteArray;
        } catch (Throwable th3) {
            th = th3;
        }
    }

    public static int byteArrayToInt(byte[] bArr) throws Throwable {
        DataInputStream dataInputStream;
        ByteArrayInputStream byteArrayInputStream = null;
        try {
            ByteArrayInputStream byteArrayInputStream2 = new ByteArrayInputStream(bArr);
            try {
                DataInputStream dataInputStream2 = new DataInputStream(byteArrayInputStream2);
                try {
                    int i = dataInputStream2.readInt();
                    closeStreamSafely(byteArrayInputStream2);
                    closeStreamSafely(dataInputStream2);
                    return i;
                } catch (Exception e) {
                    dataInputStream = dataInputStream2;
                    e = e;
                    byteArrayInputStream = byteArrayInputStream2;
                    try {
                        LogUtil.trace(LogUtil.TAG_COMMON, TAG, "byteArrayToInt e = " + e.getMessage(), e);
                        closeStreamSafely(byteArrayInputStream);
                        closeStreamSafely(dataInputStream);
                        return -1;
                    } catch (Throwable th) {
                        th = th;
                        closeStreamSafely(byteArrayInputStream);
                        closeStreamSafely(dataInputStream);
                        throw th;
                    }
                } catch (Throwable th2) {
                    dataInputStream = dataInputStream2;
                    th = th2;
                    byteArrayInputStream = byteArrayInputStream2;
                    closeStreamSafely(byteArrayInputStream);
                    closeStreamSafely(dataInputStream);
                    throw th;
                }
            } catch (Exception e2) {
                e = e2;
                dataInputStream = null;
            } catch (Throwable th3) {
                th = th3;
                dataInputStream = null;
            }
        } catch (Exception e3) {
            e = e3;
            dataInputStream = null;
        } catch (Throwable th4) {
            th = th4;
            dataInputStream = null;
        }
    }

    private static void closeStreamSafely(Closeable closeable) {
        if (closeable == null) {
            return;
        }
        try {
            closeable.close();
        } catch (Exception e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "close stream error=" + e.getMessage(), e);
        }
    }

    public static boolean isNumeric(String str) {
        return Pattern.compile("[0-9]*").matcher(str).matches();
    }

    public boolean isClosedSuperFirewall() {
        if (this.mContext.getPackageManager() != null) {
            return new OppoPackageManager(this.mContext).isClosedSuperFirewall();
        }
        return false;
    }

    public void vibrateLongWhenVerify() {
        if (KeyguardFeatureOption.isWaveformVibratorSupport()) {
            waveformLongVibrate();
        } else if (FeatureOption.isLinearMotorSupport()) {
            vibrateRapidMidByLinearMotor();
        } else {
            defaultLongVibrate();
        }
    }

    public void vibrateLongWhenVerifyFail() {
        if (KeyguardFeatureOption.isWaveformVibratorSupport()) {
            waveformLongVibrate();
        } else if (FeatureOption.isLinearMotorSupport()) {
            vibrateRapidMidByLinearMotor();
        } else {
            vibrateWhenVerifyFail();
        }
    }

    private void vibrateWhenVerifyFail() {
        if (this.mVibrator == null) {
            this.mVibrator = (Vibrator) this.mContext.getSystemService("vibrator");
        }
        this.mVibrator.vibrate(VibrationEffect.createWaveform(VIBRATE_PATTERN_WHEN_VERIFY_FAIL, -1));
    }

    public void vibrateShortWhenVerify() {
        if (isOppoKeyguardVibratingEnabled()) {
            if (KeyguardFeatureOption.isWaveformVibratorSupport()) {
                waveformShortVibrate();
            } else if (FeatureOption.isLinearMotorSupport()) {
                vibrateWeakByLinearMotor();
            } else {
                defaultShortVibrate();
            }
        }
    }

    private void waveformLongVibrate() {
        try {
            waveformVibrate(new WaveformEffect.Builder().setEffectType(3).build());
        } catch (Exception e) {
            KgdLogUtil.wraning(TAG, "Exception = " + e.getMessage());
        }
    }

    private void waveformVibrate(WaveformEffect waveformEffect) {
        LinearmotorVibrator linearmotorVibrator = getLinearmotorVibrator(this.mContext);
        if (linearmotorVibrator == null || waveformEffect == null) {
            return;
        }
        linearmotorVibrator.vibrate(waveformEffect);
    }

    private void waveformShortVibrate() {
        try {
            waveformVibrate(new WaveformEffect.Builder().setEffectType(49).build());
        } catch (Exception e) {
            KgdLogUtil.wraning(TAG, "Exception = " + e.getMessage());
        }
    }

    private void vibrateRapidMidByLinearMotor() {
        vibrateByLinearMotor(VibrationEffect.createWaveform(VibratorNative.RAPID_MIDDLE_WAVEFORM_TIME, VibratorNative.RAPID_MIDDLE_WAVEFORM_AMPLITUDE, -1));
    }

    private void vibrateByLinearMotor(VibrationEffect vibrationEffect) {
        if (this.mVibrator == null) {
            this.mVibrator = (Vibrator) this.mContext.getSystemService("vibrator");
        }
        if (vibrationEffect != null) {
            this.mVibrator.vibrate(vibrationEffect);
        }
    }

    private void vibrateWeakByLinearMotor() {
        vibrateByLinearMotor(VibrationEffect.createOneShot(VibratorNative.RAPID_WEAK_ONESHOT_TIME, VibratorNative.WEAK_AMPLITUDE));
    }

    private void defaultLongVibrate() {
        if (this.mVibrator == null) {
            this.mVibrator = (Vibrator) this.mContext.getSystemService("vibrator");
        }
        this.mVibrator.vibrate(VibrationEffect.createWaveform(new long[]{0, 300}, -1));
    }

    private void defaultShortVibrate() {
        if (this.mVibrator == null) {
            this.mVibrator = (Vibrator) this.mContext.getSystemService("vibrator");
        }
        this.mVibrator.vibrate(VibrationEffect.createWaveform(new long[]{0, DEFALUT_SHORT_VIBRATION_DURING_TIME}, -1));
    }

    @SuppressLint({"WrongConstant"})
    private static synchronized LinearmotorVibrator getLinearmotorVibrator(Context context) {
        if (!KeyguardFeatureOption.isWaveformVibratorSupport()) {
            KgdLogUtil.normal(TAG, "FEATURE_WAVEFORM_VIBRATOR_SUPPORT == false, return");
            return null;
        }
        try {
            if (sLinearmotorVibrator == null) {
                sLinearmotorVibrator = (LinearmotorVibrator) context.getSystemService("linearmotor");
            }
        } catch (Exception e) {
            KgdLogUtil.normal(TAG, "getLinearmotorVibrator exception: " + e.getMessage());
        } catch (NoClassDefFoundError e2) {
            KgdLogUtil.normal(TAG, "getLinearmotorVibrator error: " + e2.getMessage());
        }
        return sLinearmotorVibrator;
    }

    public boolean isOppoKeyguardVibratingEnabled() {
        return Settings.System.getInt(this.mContext.getContentResolver(), CommonSettingsValueProxy.KEY_HAPTIC_FEEDBACK, 1) == 1;
    }

    public static boolean isSystemFbeMode(Context context) {
        KeyguardVerifyManager keyguardVerifyManager = KeyguardVerifyManager.getInstance(context);
        boolean z = false;
        if (keyguardVerifyManager.isSystemReboot() && !LockDeadUtil.isLockDeadState() && !keyguardVerifyManager.hasDisableFbeMode()) {
            if (sCryptoType == null) {
                sCryptoType = SystemProperties.get(SYSTEM_CRYPTO_TYPE, SYSTEM_CRYPTO_TYPE_DEFAULT);
            }
            if (sSecureState == null) {
                sSecureState = Boolean.toString(new LockPatternUtils(context).isSecure(KeyguardUpdateMonitor.getCurrentUser()));
            }
            if (SYSTEM_CRYPTO_TYPE_FILE.equals(sCryptoType) && sSecureState.equals("true")) {
                z = true;
            }
            String str = sFbeModeState;
            if (str == null || !str.equals(Boolean.toString(z))) {
                sFbeModeState = Boolean.toString(z);
                KgdLogUtil.normal(TAG, "isSystemFbeMode, CryptoType=" + sCryptoType + ", sIsSecure=" + sSecureState + ", isFbeMode=" + z);
            }
        }
        return z;
    }

    public static int dp2px(Context context, float f) {
        return (int) ((f * context.getResources().getDisplayMetrics().density) + 0.5f);
    }

    public static Typeface getSansMediumFont() {
        Typeface typeface = Typeface.DEFAULT;
        try {
            return Typeface.create(ColorChangeTextUtil.MEDIUM_FONT, 0);
        } catch (Exception unused) {
            return Typeface.DEFAULT;
        }
    }

    public static void saveKeyguardPictorialUri(Context context, int i, Uri uri) {
        if (context == null) {
            KgdLogUtil.normal(TAG, "context is null.return.");
            return;
        }
        Settings.System.putIntForUser(context.getContentResolver(), SETTING_KEYGUARD_MODE, i, KeyguardUpdateMonitor.getCurrentUser());
        if (1 != i || uri == null) {
            return;
        }
        Settings.System.putStringForUser(context.getContentResolver(), SETTING_KEYGUARD_PICTORIAL_URI, uri.toString(), KeyguardUpdateMonitor.getCurrentUser());
    }

    public static void saveLongToSharedPreferences(Context context, String str, long j) {
        SharedPreferences.Editor editorEdit = context.getSharedPreferences(KEYGUARD_SP_FILE_NAME, 0).edit();
        editorEdit.putLong(str, j);
        editorEdit.apply();
    }

    public static long getLongFromSharedPreferences(Context context, String str, long j) {
        return context.getSharedPreferences(KEYGUARD_SP_FILE_NAME, 0).getLong(str, j);
    }

    public static synchronized void setStatusBarShow(boolean z) {
        if (sStatusBarShow == z) {
            return;
        }
        sStatusBarShow = z;
        KgdLogUtil.normal(TAG, "setStatusBarVisibility " + z);
        KeyguardFakeAppLayer.sWorkHandler.removeCallbacks(sShowTask);
        KeyguardFakeAppLayer.sWorkHandler.removeCallbacks(sReshowTask);
        KeyguardFakeAppLayer.sWorkHandler.post(sShowTask);
        if (!z) {
            KeyguardFakeAppLayer.sWorkHandler.postDelayed(sReshowTask, 1000L);
        }
    }

    public static synchronized void talkToSurfaceFlinger(int i, Parcel parcel) {
        try {
            try {
                if (sSurfaceFlinger == null) {
                    sSurfaceFlinger = ServiceManager.getService("SurfaceFlinger");
                }
                if (sSurfaceFlinger != null) {
                    sSurfaceFlinger.transact(i, parcel, null, 0);
                    KgdLogUtil.normal(TAG, "talkToSurfaceFlinger, code=" + i);
                } else {
                    KgdLogUtil.normal(TAG, "talkToSurfaceFlinger, sf null");
                }
            } catch (Exception e) {
                KgdLogUtil.normal(TAG, "talkToSurfaceFlinger failed" + e.getMessage());
            }
            parcel.recycle();
        } catch (Throwable th) {
            parcel.recycle();
            throw th;
        }
    }

    public int[] getScreenSize() {
        DisplayMetrics displayMetrics = new DisplayMetrics();
        WindowManager windowManager = (WindowManager) this.mContext.getSystemService("window");
        if (windowManager != null) {
            windowManager.getDefaultDisplay().getRealMetrics(displayMetrics);
        }
        return new int[]{Math.min(displayMetrics.widthPixels, displayMetrics.heightPixels), Math.max(displayMetrics.widthPixels, displayMetrics.heightPixels)};
    }

    public static boolean isVirtualNavBar(Context context) {
        int navState = NavBarSettingsValueProxy.getNavState(context);
        return navState == 0 || navState == 1;
    }

    public static Bitmap addScrim(Bitmap bitmap, boolean z) {
        if (bitmap == null) {
            return null;
        }
        ColorMatrix colorMatrix = new ColorMatrix(SCRIM_MATRIX);
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas();
        canvas.setBitmap(bitmapCreateBitmap);
        Paint paint = new Paint(1);
        paint.setColorFilter(new ColorMatrixColorFilter(colorMatrix));
        canvas.drawBitmap(bitmap, 0.0f, 0.0f, paint);
        if (z && !bitmap.isRecycled()) {
            bitmap.recycle();
        }
        return bitmapCreateBitmap;
    }

    public static boolean isLightWallpaper(Bitmap bitmap) {
        return calculateWallpaperColor(bitmap) >= 196;
    }

    private static int calculateWallpaperColor(Bitmap bitmap) {
        if (bitmap == null) {
            KgdLogUtil.normal(TAG, "calculateWallpaperColor bitmap is null");
            return 0;
        }
        int bitmapBrightnessValue = ImageProcess.getBitmapBrightnessValue(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight());
        KgdLogUtil.normal(TAG, "wallpaper brightness value " + bitmapBrightnessValue);
        return bitmapBrightnessValue;
    }

    public static boolean isSwitchUserDialogShow(final Context context) {
        AlertDialog switchDialog;
        if (!UserSwitcherControllerHelper.isInitialed() || (switchDialog = UserSwitcherControllerHelper.getInstance(context).getSwitchDialog()) == null || !switchDialog.isShowing()) {
            return false;
        }
        KgdLogUtil.normal(TAG, "SwitchUserDialog is showing");
        switchDialog.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.coloros.systemui.keyguard.util.-$$Lambda$KeyguardUtils$vrEtWJi0eVFeVBp9aL344Yy2Sp0
            @Override // android.content.DialogInterface.OnDismissListener
            public final void onDismiss(DialogInterface dialogInterface) {
                OnScreenFingerprintControl.getInstanace(context).showFingerprintIconTemporarily("SwitchUser dialog dismiss");
            }
        });
        return true;
    }

    public static boolean isCustomizeForbidChangeWallPaper(Context context) {
        if (context == null || !CustomizeFeatureOption.isOppoBusinessCustomSupport() || Settings.Secure.getInt(context.getContentResolver(), CHANGE_WALLPAPER_DISABLED_STATE, 0) != 1) {
            return false;
        }
        KgdLogUtil.normal(TAG, "customize firbid change wallaper!");
        return true;
    }

    public static boolean isLightWallpaper(Bitmap bitmap, Rect rect) {
        return calculateWallpaperColor(bitmap, rect) >= 196;
    }

    private static int calculateWallpaperColor(Bitmap bitmap, Rect rect) {
        if (bitmap == null) {
            KgdLogUtil.normal(TAG, "calculateWallpaperColor bitmap is null");
            return 0;
        }
        if (rect == null) {
            KgdLogUtil.normal(TAG, "calculateWallpaperColor rect is null");
            return 0;
        }
        int bitmapBrightnessValue = ImageProcess.getBitmapBrightnessValue(bitmap, rect.left, rect.top, rect.right, rect.bottom);
        KgdLogUtil.normal(TAG, "wallpaper " + rect.toShortString() + " brightness value " + bitmapBrightnessValue);
        return bitmapBrightnessValue;
    }

    public static int getWallpaperTextColor(Context context) {
        if (context.getThemeResId() == 2131886831) {
            return ViewCompat.MEASURED_STATE_MASK;
        }
        return -1;
    }
}
