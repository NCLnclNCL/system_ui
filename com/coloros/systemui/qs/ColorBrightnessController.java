package com.coloros.systemui.qs;

import android.animation.ValueAnimator;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.database.ContentObserver;
import android.hardware.display.DisplayManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.PowerManager;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.provider.Settings;
import android.service.vr.IVrManager;
import android.service.vr.IVrStateCallbacks;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import com.android.internal.logging.MetricsLogger;
import com.android.settingslib.RestrictedLockUtilsInternal;
import com.android.settingslib.display.BrightnessUtils;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.settings.CurrentUserTracker;
import com.android.systemui.settings.ToggleSlider;
import com.android.systemui.settings.ToggleSliderView;
import com.color.compat.os.PowerManagerNative;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.ResourceUtil;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.qs.util.QsSettingsValueProxy;
import java.util.ArrayList;
import java.util.Iterator;

/* JADX INFO: loaded from: classes2.dex */
public class ColorBrightnessController implements ToggleSlider.Listener {
    private static final String CLICK_EVENT_TAG = "Brightness_Click";
    private static final int MSG_ATTACH_LISTENER = 3;
    private static final int MSG_DETACH_LISTENER = 4;
    private static final int MSG_SET_CHECKED = 2;
    private static final int MSG_UPDATE_ICON = 0;
    private static final int MSG_UPDATE_SLIDER = 1;
    private static final int MSG_VR_MODE_CHANGED = 5;
    private static final int SLIDER_ANIMATION_DURATION = 3000;
    private static final String TAG = "StatusBar.BrightnessController";
    private CheckBox mAutoCheck;
    private volatile boolean mAutomatic;
    private final boolean mAutomaticAvailable;
    private final Handler mBackgroundHandler;
    private final BrightnessObserver mBrightnessObserver;
    private final Context mContext;
    private final ToggleSlider mControl;
    private boolean mControlValueInitialized;
    private final int mDefaultBacklight;
    private final int mDefaultBacklightForVr;
    private final DisplayManager mDisplayManager;
    private boolean mExternalChange;
    private volatile boolean mIsVrModeEnabled;
    private boolean mListening;
    private final int mMaximumBacklight;
    private final int mMaximumBacklightForVr;
    private final int mMinimumBacklight;
    private final int mMinimumBacklightForVr;
    private final boolean mMultiBits;
    private ValueAnimator mSliderAnimator;
    private final Handler mUiHandler;
    private boolean mUseAnimation;
    private final CurrentUserTracker mUserTracker;
    private final IVrManager mVrManager;
    private ArrayList<BrightnessStateChangeCallback> mChangeCallbacks = new ArrayList<>();
    private final Runnable mStartListeningRunnable = new Runnable() { // from class: com.coloros.systemui.qs.ColorBrightnessController.1
        @Override // java.lang.Runnable
        public void run() {
            ColorBrightnessController.this.mBrightnessObserver.startObserving();
            ColorBrightnessController.this.mUserTracker.startTracking();
            ColorBrightnessController.this.mUpdateModeRunnable.run();
            ColorBrightnessController.this.mUpdateSliderRunnable.run();
            ColorBrightnessController.this.mHandler.sendEmptyMessage(3);
        }
    };
    private final Runnable mStopListeningRunnable = new Runnable() { // from class: com.coloros.systemui.qs.ColorBrightnessController.2
        @Override // java.lang.Runnable
        public void run() {
            ColorBrightnessController.this.mBrightnessObserver.stopObserving();
            ColorBrightnessController.this.mUserTracker.stopTracking();
            ColorBrightnessController.this.mBackgroundHandler.removeCallbacksAndMessages(null);
            ColorBrightnessController.this.mHandler.sendEmptyMessage(4);
        }
    };
    private final Runnable mUpdateModeRunnable = new Runnable() { // from class: com.coloros.systemui.qs.ColorBrightnessController.3
        @Override // java.lang.Runnable
        public void run() {
            if (ColorBrightnessController.this.mAutomaticAvailable) {
                int brightnessMode = QsSettingsValueProxy.getBrightnessMode(ColorBrightnessController.this.mContext);
                ColorBrightnessController.this.mAutomatic = brightnessMode != 0;
                ColorBrightnessController.this.mHandler.obtainMessage(0, ColorBrightnessController.this.mAutomatic ? 1 : 0, 0).sendToTarget();
                return;
            }
            ColorBrightnessController.this.mHandler.obtainMessage(2, 0).sendToTarget();
        }
    };
    private final Runnable mUpdateSliderRunnable = new Runnable() { // from class: com.coloros.systemui.qs.ColorBrightnessController.4
        @Override // java.lang.Runnable
        public void run() {
            int brightnessValue;
            if (ColorBrightnessController.this.mIsVrModeEnabled) {
                brightnessValue = QsSettingsValueProxy.getBrightnessForVr(ColorBrightnessController.this.mContext, ColorBrightnessController.this.mDefaultBacklightForVr);
            } else {
                ColorBrightnessController colorBrightnessController = ColorBrightnessController.this;
                brightnessValue = colorBrightnessController.getBrightnessValue(colorBrightnessController.mMaximumBacklight);
            }
            LogUtil.internal(LogUtil.TAG_STATUSBAR, ColorBrightnessController.TAG, "mUpdateSliderRunnable value " + brightnessValue);
            ColorBrightnessController.this.mHandler.obtainMessage(1, ColorBrightnessController.this.mMaximumBacklight - ColorBrightnessController.this.mMinimumBacklight, brightnessValue - ColorBrightnessController.this.mMinimumBacklight).sendToTarget();
        }
    };
    private final IVrStateCallbacks mVrStateCallbacks = new IVrStateCallbacks.Stub() { // from class: com.coloros.systemui.qs.ColorBrightnessController.5
        public void onVrStateChanged(boolean z) {
            ColorBrightnessController.this.mHandler.obtainMessage(5, z ? 1 : 0, 0).sendToTarget();
        }
    };
    private final Handler mHandler = new Handler() { // from class: com.coloros.systemui.qs.ColorBrightnessController.6
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            boolean z = true;
            ColorBrightnessController.this.mExternalChange = true;
            try {
                int i = message.what;
                if (i == 0) {
                    ColorBrightnessController colorBrightnessController = ColorBrightnessController.this;
                    if (message.arg1 == 0) {
                        z = false;
                    }
                    colorBrightnessController.updateIcon(z);
                } else if (i == 1) {
                    ColorBrightnessController.this.mControl.setMax(message.arg1);
                    ColorBrightnessController.this.mControl.setValue(message.arg2);
                } else if (i == 2) {
                    ToggleSlider toggleSlider = ColorBrightnessController.this.mControl;
                    if (message.arg1 == 0) {
                        z = false;
                    }
                    toggleSlider.setChecked(z);
                } else if (i == 3) {
                    ColorBrightnessController.this.mControl.setOnChangedListener(ColorBrightnessController.this);
                } else if (i == 4) {
                    ColorBrightnessController.this.mControl.setOnChangedListener(null);
                    ColorBrightnessController.this.mHandler.removeCallbacksAndMessages(null);
                } else if (i == 5) {
                    ColorBrightnessController colorBrightnessController2 = ColorBrightnessController.this;
                    if (message.arg1 == 0) {
                        z = false;
                    }
                    colorBrightnessController2.updateVrMode(z);
                } else {
                    super.handleMessage(message);
                }
            } finally {
                ColorBrightnessController.this.mExternalChange = false;
            }
        }
    };
    private CompoundButton.OnCheckedChangeListener mAutoCheckedListener = new CompoundButton.OnCheckedChangeListener() { // from class: com.coloros.systemui.qs.ColorBrightnessController.10
        @Override // android.widget.CompoundButton.OnCheckedChangeListener
        public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, ColorBrightnessController.TAG, "mAutoCheckedListener   mAutomatic " + ColorBrightnessController.this.mAutomatic + " isChecked " + z);
            ColorBrightnessController.this.mControl.setMirrorChecked(z);
            if (ColorBrightnessController.this.mAutomatic == z) {
                return;
            }
            QsSettingsValueProxy.setBrightnessMode(ColorBrightnessController.this.mContext, !ColorBrightnessController.this.mAutomatic ? 1 : 0);
        }
    };

    public interface BrightnessStateChangeCallback {
        void onBrightnessLevelChanged();
    }

    @Override // com.android.systemui.settings.ToggleSlider.Listener
    public void onInit(ToggleSlider toggleSlider) {
    }

    private class BrightnessObserver extends ContentObserver {
        private final Uri mBrightnessForVrUri;
        private final Uri mBrightnessModeUri;
        private final Uri mBrightnessUri;

        public BrightnessObserver(Handler handler) {
            super(handler);
            this.mBrightnessModeUri = MultiUserContentHelper.getSystemUri(QsSettingsValueProxy.KEY_BRIGHTNESS_MODE);
            this.mBrightnessUri = MultiUserContentHelper.getSystemUri(QsSettingsValueProxy.KEY_BRIGHTNESS);
            this.mBrightnessForVrUri = MultiUserContentHelper.getSystemUri(QsSettingsValueProxy.KEY_BRIGHTNESS_FOR_VR);
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            onChange(z, null);
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean z, Uri uri) {
            if (z) {
                return;
            }
            if (this.mBrightnessModeUri.equals(uri)) {
                ColorBrightnessController.this.mBackgroundHandler.post(ColorBrightnessController.this.mUpdateModeRunnable);
                ColorBrightnessController.this.mBackgroundHandler.post(ColorBrightnessController.this.mUpdateSliderRunnable);
            } else if (!this.mBrightnessUri.equals(uri) && !this.mBrightnessForVrUri.equals(uri)) {
                ColorBrightnessController.this.mBackgroundHandler.post(ColorBrightnessController.this.mUpdateModeRunnable);
                ColorBrightnessController.this.mBackgroundHandler.post(ColorBrightnessController.this.mUpdateSliderRunnable);
            } else {
                ColorBrightnessController.this.mBackgroundHandler.post(ColorBrightnessController.this.mUpdateSliderRunnable);
            }
            Iterator it = ColorBrightnessController.this.mChangeCallbacks.iterator();
            while (it.hasNext()) {
                ((BrightnessStateChangeCallback) it.next()).onBrightnessLevelChanged();
            }
        }

        public void startObserving() {
            ContentResolver contentResolver = ColorBrightnessController.this.mContext.getContentResolver();
            contentResolver.unregisterContentObserver(this);
            contentResolver.registerContentObserver(this.mBrightnessModeUri, false, this, -1);
            contentResolver.registerContentObserver(this.mBrightnessUri, false, this, -1);
            contentResolver.registerContentObserver(this.mBrightnessForVrUri, false, this, -1);
        }

        public void stopObserving() {
            ColorBrightnessController.this.mContext.getContentResolver().unregisterContentObserver(this);
        }
    }

    public ColorBrightnessController(Context context, ToggleSlider toggleSlider, CheckBox checkBox) {
        this.mContext = context;
        this.mControl = toggleSlider;
        this.mControl.setMax(BrightnessUtils.GAMMA_SPACE_MAX);
        this.mBackgroundHandler = new Handler((Looper) Dependency.get(Dependency.BG_LOOPER));
        this.mUserTracker = new CurrentUserTracker(this.mContext) { // from class: com.coloros.systemui.qs.ColorBrightnessController.7
            @Override // com.android.systemui.settings.CurrentUserTracker
            public void onUserSwitched(int i) {
                ColorBrightnessController.this.mBackgroundHandler.post(ColorBrightnessController.this.mUpdateModeRunnable);
                ColorBrightnessController.this.mBackgroundHandler.post(ColorBrightnessController.this.mUpdateSliderRunnable);
            }
        };
        this.mBrightnessObserver = new BrightnessObserver(this.mHandler);
        PowerManager powerManager = (PowerManager) context.getSystemService(PowerManager.class);
        this.mUseAnimation = this.mContext.getPackageManager().hasSystemFeature("oppo.autobrightctl.animation.support");
        this.mMultiBits = this.mContext.getPackageManager().hasSystemFeature("oppo.multibits.dimming.support");
        this.mMinimumBacklight = this.mMultiBits ? PowerManagerNative.getRealMinimumScreenBrightnessSetting() : powerManager.getMinimumScreenBrightnessSetting();
        this.mMaximumBacklight = this.mMultiBits ? PowerManagerNative.getRealMaximumScreenBrightnessSetting() : powerManager.getMaximumScreenBrightnessSetting();
        this.mDefaultBacklight = powerManager.getDefaultScreenBrightnessSetting();
        this.mMinimumBacklightForVr = powerManager.getMinimumScreenBrightnessForVrSetting();
        this.mMaximumBacklightForVr = powerManager.getMaximumScreenBrightnessForVrSetting();
        this.mDefaultBacklightForVr = powerManager.getDefaultScreenBrightnessForVrSetting();
        this.mAutomaticAvailable = context.getResources().getBoolean(ResourceUtil.android_bool_config_automatic_brightness_available);
        this.mDisplayManager = (DisplayManager) context.getSystemService(DisplayManager.class);
        this.mVrManager = IVrManager.Stub.asInterface(ServiceManager.getService("vrmanager"));
        this.mUiHandler = new Handler(Looper.getMainLooper());
        if (checkBox != null) {
            this.mAutoCheck = checkBox;
            this.mAutoCheck.setOnCheckedChangeListener(this.mAutoCheckedListener);
            this.mAutoCheck.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.coloros.systemui.qs.-$$Lambda$ColorBrightnessController$S5L5t9SkF5Jm4rCIQr8qxhfqmuA
                @Override // android.view.View.OnLongClickListener
                public final boolean onLongClick(View view) {
                    return ColorBrightnessController.lambda$new$0(view);
                }
            });
            this.mAutoCheck.setAccessibilityDelegate(new View.AccessibilityDelegate() { // from class: com.coloros.systemui.qs.ColorBrightnessController.8
                @Override // android.view.View.AccessibilityDelegate
                public void onInitializeAccessibilityNodeInfo(View view, AccessibilityNodeInfo accessibilityNodeInfo) {
                    super.onInitializeAccessibilityNodeInfo(view, accessibilityNodeInfo);
                    accessibilityNodeInfo.setClassName(CheckBox.class.getName());
                    accessibilityNodeInfo.setChecked(ColorBrightnessController.this.mAutomatic);
                    accessibilityNodeInfo.setText(ColorBrightnessController.this.mContext.getResources().getString(ColorBrightnessController.this.mAutomatic ? R.string.switch_bar_on : R.string.switch_bar_off));
                    accessibilityNodeInfo.setCheckable(true);
                }
            });
        }
    }

    static /* synthetic */ boolean lambda$new$0(View view) {
        ((ActivityStarter) Dependency.get(ActivityStarter.class)).postStartActivityDismissingKeyguard(new Intent("android.settings.DISPLAY_SETTINGS"), 0);
        return true;
    }

    public void addStateChangedCallback(BrightnessStateChangeCallback brightnessStateChangeCallback) {
        this.mChangeCallbacks.add(brightnessStateChangeCallback);
    }

    public boolean removeStateChangedCallback(BrightnessStateChangeCallback brightnessStateChangeCallback) {
        return this.mChangeCallbacks.remove(brightnessStateChangeCallback);
    }

    public void registerCallbacks() {
        if (this.mListening) {
            return;
        }
        IVrManager iVrManager = this.mVrManager;
        if (iVrManager != null) {
            try {
                iVrManager.registerListener(this.mVrStateCallbacks);
                this.mIsVrModeEnabled = this.mVrManager.getVrModeState();
            } catch (RemoteException unused) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "Failed to register VR mode state listener");
            }
        }
        this.mBackgroundHandler.post(this.mStartListeningRunnable);
        this.mListening = true;
    }

    public void unregisterCallbacks() {
        if (this.mListening) {
            IVrManager iVrManager = this.mVrManager;
            if (iVrManager != null) {
                try {
                    iVrManager.unregisterListener(this.mVrStateCallbacks);
                } catch (RemoteException unused) {
                    LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "Failed to unregister VR mode state listener");
                }
            }
            this.mBackgroundHandler.post(this.mStopListeningRunnable);
            this.mListening = false;
            this.mControlValueInitialized = false;
        }
    }

    @Override // com.android.systemui.settings.ToggleSlider.Listener
    public void onChanged(ToggleSlider toggleSlider, boolean z, boolean z2, int i, boolean z3) {
        int i2;
        int i3;
        int i4;
        final String str;
        if (this.mExternalChange) {
            return;
        }
        if (ColorOSFeatureOption.isColorOSQuickSettings() && this.mUseAnimation) {
            if (z3) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, " Brightness Drag Seekbar Stop Brightness_Click");
            }
            onChangedWithAnimation(z, i);
            return;
        }
        ValueAnimator valueAnimator = this.mSliderAnimator;
        if (valueAnimator != null) {
            valueAnimator.cancel();
        }
        if (this.mIsVrModeEnabled) {
            i2 = 498;
            i3 = this.mMinimumBacklightForVr;
            i4 = this.mMaximumBacklightForVr;
            str = QsSettingsValueProxy.KEY_BRIGHTNESS_FOR_VR;
        } else {
            i2 = this.mAutomatic ? 219 : 218;
            i3 = this.mMinimumBacklight;
            i4 = this.mMaximumBacklight;
            str = QsSettingsValueProxy.KEY_BRIGHTNESS;
        }
        final int iConvertGammaToLinear = BrightnessUtils.convertGammaToLinear(i, i3, i4);
        if (z3) {
            MetricsLogger.action(this.mContext, i2, iConvertGammaToLinear);
        }
        setBrightness(iConvertGammaToLinear);
        if (!z) {
            AsyncTask.execute(new Runnable() { // from class: com.coloros.systemui.qs.-$$Lambda$ColorBrightnessController$sqWuq9f6us4JMbZnvM2flsS3qaM
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onChanged$1$ColorBrightnessController(str, iConvertGammaToLinear);
                }
            });
        }
        Iterator<BrightnessStateChangeCallback> it = this.mChangeCallbacks.iterator();
        while (it.hasNext()) {
            it.next().onBrightnessLevelChanged();
        }
    }

    public /* synthetic */ void lambda$onChanged$1$ColorBrightnessController(String str, int i) {
        Settings.System.putIntForUser(this.mContext.getContentResolver(), str, i, -2);
    }

    public void checkRestrictionAndSetEnabled() {
        this.mUiHandler.post(new Runnable() { // from class: com.coloros.systemui.qs.ColorBrightnessController.9
            @Override // java.lang.Runnable
            public void run() {
                ((ToggleSliderView) ColorBrightnessController.this.mControl).setEnforcedAdmin(RestrictedLockUtilsInternal.checkIfRestrictionEnforced(ColorBrightnessController.this.mContext, "no_config_brightness", ColorBrightnessController.this.mUserTracker.getCurrentUserId()));
            }
        });
    }

    private void setBrightness(int i) {
        this.mDisplayManager.setTemporaryBrightness(i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateVrMode(boolean z) {
        if (this.mIsVrModeEnabled != z) {
            this.mIsVrModeEnabled = z;
            this.mBackgroundHandler.post(this.mUpdateSliderRunnable);
        }
    }

    private void setBrightnessAdj(float f) {
        this.mDisplayManager.setTemporaryAutoBrightnessAdjustment(f);
    }

    private void onChangedWithAnimation(boolean z, int i) {
        final int i2 = this.mMinimumBacklight + i;
        setBrightness(i2);
        setBrightnessAdj(i2);
        if (z) {
            return;
        }
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "onChangedWithAnimation value " + i);
        AsyncTask.execute(new Runnable() { // from class: com.coloros.systemui.qs.-$$Lambda$ColorBrightnessController$Via-_9siWDDAy8_L6W0Pr0cPrQg
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$onChangedWithAnimation$2$ColorBrightnessController(i2);
            }
        });
    }

    public /* synthetic */ void lambda$onChangedWithAnimation$2$ColorBrightnessController(int i) {
        setBrightnessValue(i);
        Settings.System.putFloatForUser(this.mContext.getContentResolver(), "screen_auto_brightness_adj", i, -2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateIcon(boolean z) {
        CheckBox checkBox = this.mAutoCheck;
        if (checkBox == null || checkBox.isChecked() == z) {
            return;
        }
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "updateIcon setChecked: " + z);
        this.mAutoCheck.setChecked(z);
    }

    private void setBrightnessValue(int i) {
        if (this.mMultiBits) {
            QsSettingsValueProxy.setBrightness(this.mContext, Integer.toString(i));
        } else {
            QsSettingsValueProxy.setBrightness(this.mContext, i);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getBrightnessValue(int i) {
        if (this.mMultiBits) {
            String brightness = QsSettingsValueProxy.getBrightness(this.mContext);
            if (brightness == null) {
                return i;
            }
            try {
                return Integer.parseInt(brightness);
            } catch (NumberFormatException unused) {
                return i;
            }
        }
        return QsSettingsValueProxy.getBrightness(this.mContext, i);
    }
}
