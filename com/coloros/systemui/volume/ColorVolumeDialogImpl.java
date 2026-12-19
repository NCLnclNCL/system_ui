package com.coloros.systemui.volume;

import android.accessibilityservice.AccessibilityServiceInfo;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.app.ActivityManager;
import android.app.Dialog;
import android.app.KeyguardManager;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothClass;
import android.bluetooth.BluetoothDevice;
import android.content.ContentResolver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.drawable.ColorDrawable;
import android.media.AudioManager;
import android.media.AudioSystem;
import android.os.Debug;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.os.VibrationEffect;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.util.SparseBooleanArray;
import android.view.ContextThemeWrapper;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewPropertyAnimator;
import android.view.Window;
import android.view.WindowManager;
import android.view.WindowManagerGlobal;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityManager;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.core.app.NotificationCompat;
import androidx.core.view.InputDeviceCompat;
import androidx.slice.core.SliceHints;
import com.android.systemui.Dependency;
import com.android.systemui.Prefs;
import com.android.systemui.R;
import com.android.systemui.SysUIToast;
import com.android.systemui.plugins.ColorVolumeDialogController;
import com.android.systemui.plugins.VolumeDialog;
import com.android.systemui.statusbar.policy.AccessibilityManagerWrapper;
import com.android.systemui.statusbar.policy.ConfigurationController;
import com.android.systemui.statusbar.policy.DeviceProvisionedController;
import com.android.systemui.volume.ConfigurableTexts;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.ResourceUtil;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import org.jetbrains.annotations.NotNull;

/* JADX INFO: loaded from: classes2.dex */
public class ColorVolumeDialogImpl implements VolumeDialog, ConfigurationController.ConfigurationListener {
    private static final int ADJUST_DELTA_TIME = 60;
    static final int DIALOG_HIDE_ANIMATION_DURATION = 250;
    static final int DIALOG_HOVERING_TIMEOUT_MILLIS = 16000;
    static final int DIALOG_SAFETYWARNING_TIMEOUT_MILLIS = 5000;
    static final int DIALOG_SHOW_ANIMATION_DURATION = 450;
    static final int DIALOG_TIMEOUT_MILLIS = 20000;
    private static final int MAX_ADJUST_COUNT = 60;
    static final int SEEKBAR_WIDTH = 44;
    static final int SEEKBAR_WIDTH_EXPANDEED = 54;
    private static final String STATISTICS_VOLUME_BUTTON = "VOLUME_BUTTON_";
    private static final String TAG = "ColorVolumeDialogImpl";
    private static final int UPDATE_ANIMATION_DURATION = 80;
    private static final long USER_ATTEMPT_GRACE_PERIOD = 1000;
    static final int VOLUME_MAIN_HEIGHT = 252;
    private final AccessibilityManagerWrapper mAccessibilityMgr;
    private int mActiveStream;
    private final ActivityManager mActivityManager;
    private AudioManager mAudioManager;
    private View mBackground;
    private ConfigurableTexts mConfigurableTexts;
    private final Context mContext;
    private final ColorVolumeDialogController mController;
    private final DeviceProvisionedController mDeviceProvisionedController;
    private CustomDialog mDialog;
    private ViewGroup mDialogMain;
    private ViewGroup mDialogRowsView;
    private ViewGroup mDialogView;
    private boolean mDismissing;
    private View mDivider;
    private ImageButton mDoubleEarIcon;
    private View mDoubleEarView;
    private boolean mExpanded;
    private final KeyguardManager mKeyguard;
    private Context mNewContext;
    private int mPrevActiveStream;
    private ViewGroup mRinger;
    private ImageButton mRingerIcon;
    private ColorSafetyWarningDialog mSafetyWarning;
    private float mScale;
    private ImageButton mSettingsIcon;
    private View mSettingsView;
    private boolean mShowA11yStream;
    private boolean mShowActiveStreamOnly;
    private boolean mShowing;
    private ColorVolumeDialogController.State mState;
    private View mVolumeDivider;
    private TextView mVolumeHeaderMsg;
    private LinearLayout mVolumeMain;
    private Window mWindow;
    private ObjectAnimator transBgY;
    private ObjectAnimator transDmLandY;
    private ObjectAnimator transMainLandY;
    private ObjectAnimator transMainY;
    private VolumeAnimator volumeAnimator;
    private static final Interpolator VOLUME_BAR_INTERPOLATOR = new PathInterpolator(0.17f, 0.17f, 0.0f, 1.0f);
    private static final Interpolator VOLUME_MAIN_INTERPOLATOR = new PathInterpolator(0.3f, 0.0f, 0.1f, 1.0f);
    private static final Interpolator VOLUME_ALPHA_INTERPOLATOR = new PathInterpolator(0.3f, 0.0f, 0.1f, 1.0f);
    private final H mHandler = new H();
    private final List<VolumeRow> mRows = new ArrayList();
    private final SparseBooleanArray mDynamic = new SparseBooleanArray();
    private final Object mSafetyWarningLock = new Object();
    private final Accessibility mAccessibility = new Accessibility();
    private boolean mAutomute = true;
    private boolean mSilentMode = true;
    private boolean mHovering = false;
    private boolean mConfigChanged = false;
    private boolean mThemeChanged = false;
    private int mVisibleRowCount = 0;
    private int DIALOG_DENSITY_DPI = 480;
    private int mInitialDisplayDensity = 0;
    private int mUiMode = 0;
    private int mOri = 0;
    private boolean mUiModeChanged = false;
    private int mTempImportantStrem = -1;
    private final ColorVolumeDialogController.Callbacks mControllerCallbackH = new ColorVolumeDialogController.Callbacks() { // from class: com.coloros.systemui.volume.ColorVolumeDialogImpl.6
        @Override // com.android.systemui.plugins.ColorVolumeDialogController.Callbacks
        public void onCaptionComponentStateChanged(Boolean bool, Boolean bool2) {
        }

        @Override // com.android.systemui.plugins.ColorVolumeDialogController.Callbacks
        public void onShowRequested(int i) {
            ColorVolumeDialogImpl.this.showH(i);
        }

        @Override // com.android.systemui.plugins.ColorVolumeDialogController.Callbacks
        public void onDismissRequested(int i) {
            ColorVolumeDialogImpl.this.dismissH(i);
        }

        @Override // com.android.systemui.plugins.ColorVolumeDialogController.Callbacks
        public void onScreenOff() {
            ColorVolumeDialogImpl.this.dismissH(4);
        }

        @Override // com.android.systemui.plugins.ColorVolumeDialogController.Callbacks
        public void onStateChanged(ColorVolumeDialogController.State state) {
            ColorVolumeDialogImpl.this.onStateChangedH(state);
        }

        @Override // com.android.systemui.plugins.ColorVolumeDialogController.Callbacks
        public void onStateChanged(ColorVolumeDialogController.State state, int i) {
            ColorVolumeDialogImpl.this.onStateChangedH(state, i);
        }

        @Override // com.android.systemui.plugins.ColorVolumeDialogController.Callbacks
        public void onThemeChanged() {
            LogUtil.normal(LogUtil.TAG_VOLUME, ColorVolumeDialogImpl.TAG, "theme change");
            ColorVolumeDialogImpl.this.mThemeChanged = true;
        }

        @Override // com.android.systemui.plugins.ColorVolumeDialogController.Callbacks
        public void onLayoutDirectionChanged(int i) {
            LogUtil.internal(LogUtil.TAG_VOLUME, ColorVolumeDialogImpl.TAG, "onLayoutDirectionChanged " + i);
            ColorVolumeDialogImpl.this.updateOrientation();
            if (ColorVolumeDialogImpl.this.mDialog.isShowing()) {
                ColorVolumeDialogImpl.this.mDialog.dismiss();
            }
            ColorVolumeDialogImpl.this.mConfigChanged = true;
            ColorVolumeDialogImpl.this.mController.notifyVisible(false);
        }

        @Override // com.android.systemui.plugins.ColorVolumeDialogController.Callbacks
        public void onConfigurationChanged() {
            LogUtil.internal(LogUtil.TAG_VOLUME, ColorVolumeDialogImpl.TAG, "onConfigurationChanged ");
            if (ColorVolumeDialogImpl.this.mDialog.isShowing()) {
                ColorVolumeDialogImpl.this.mDialog.dismiss();
            }
            ColorVolumeDialogImpl.this.mConfigChanged = true;
            ColorVolumeDialogImpl.this.mController.notifyVisible(false);
        }

        @Override // com.android.systemui.plugins.ColorVolumeDialogController.Callbacks
        public void onShowVibrateHint() {
            if (ColorVolumeDialogImpl.this.mSilentMode) {
                ColorVolumeDialogImpl.this.mController.setRingerMode(0, false);
            }
        }

        @Override // com.android.systemui.plugins.ColorVolumeDialogController.Callbacks
        public void onShowSilentHint() {
            if (ColorVolumeDialogImpl.this.mSilentMode) {
                ColorVolumeDialogImpl.this.mController.setRingerMode(2, false);
            }
        }

        @Override // com.android.systemui.plugins.ColorVolumeDialogController.Callbacks
        public void onShowSafetyWarning(int i) {
            ColorVolumeDialogImpl.this.showSafetyWarningH(i);
        }

        @Override // com.android.systemui.plugins.ColorVolumeDialogController.Callbacks
        public void onAccessibilityModeChanged(Boolean bool) {
            ColorVolumeDialogImpl.this.mShowA11yStream = bool == null ? false : bool.booleanValue();
            VolumeRow activeRow = ColorVolumeDialogImpl.this.getActiveRow();
            if (ColorVolumeDialogImpl.this.mShowA11yStream || 10 != activeRow.stream) {
                ColorVolumeDialogImpl.this.updateRowsH(activeRow);
            } else {
                ColorVolumeDialogImpl.this.dismissH(7);
            }
        }
    };

    private void enableVolumeRowViewsH(VolumeRow volumeRow, boolean z) {
    }

    public ColorVolumeDialogImpl(Context context) {
        this.mContext = new ContextThemeWrapper(context, R.style.qs_theme);
        Context context2 = this.mContext;
        this.mNewContext = context2.createConfigurationContext(context2.getResources().getConfiguration());
        this.mController = (ColorVolumeDialogController) Dependency.get(ColorVolumeDialogController.class);
        this.mKeyguard = (KeyguardManager) this.mContext.getSystemService("keyguard");
        this.mActivityManager = (ActivityManager) this.mContext.getSystemService(SliceHints.HINT_ACTIVITY);
        this.mAccessibilityMgr = (AccessibilityManagerWrapper) Dependency.get(AccessibilityManagerWrapper.class);
        this.mDeviceProvisionedController = (DeviceProvisionedController) Dependency.get(DeviceProvisionedController.class);
        this.mShowActiveStreamOnly = showActiveStreamOnly();
        this.mAudioManager = (AudioManager) this.mContext.getSystemService("audio");
    }

    @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
    public void onUiModeChanged() {
        this.mContext.getTheme().applyStyle(this.mContext.getThemeResId(), true);
        this.mNewContext.getTheme().applyStyle(this.mContext.getThemeResId(), true);
        this.mConfigChanged = true;
        this.mUiModeChanged = true;
    }

    @Override // com.android.systemui.plugins.VolumeDialog
    public void init(int i, VolumeDialog.Callback callback) {
        initDialog();
        this.mAccessibility.init();
        this.mController.addCallback(this.mControllerCallbackH, this.mHandler);
        this.mController.getState();
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).addCallback(this);
    }

    @Override // com.android.systemui.plugins.VolumeDialog
    public void destroy() {
        this.mController.removeCallback(this.mControllerCallbackH);
        this.mHandler.removeCallbacksAndMessages(null);
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).removeCallback(this);
    }

    private void initDialog() {
        if (this.mUiModeChanged) {
            Context context = this.mContext;
            this.mNewContext = context.createConfigurationContext(context.getResources().getConfiguration());
            this.mUiModeChanged = false;
        }
        if (this.mThemeChanged) {
            Context context2 = this.mContext;
            this.mNewContext = context2.createConfigurationContext(context2.getResources().getConfiguration());
            this.mThemeChanged = false;
        }
        resetDensity();
        this.mDialog = new CustomDialog(this.mNewContext);
        this.mConfigurableTexts = new ConfigurableTexts(this.mNewContext);
        this.mHovering = false;
        this.mShowing = false;
        this.mWindow = this.mDialog.getWindow();
        this.mWindow.requestFeature(1);
        this.mWindow.setBackgroundDrawable(new ColorDrawable(0));
        this.mWindow.clearFlags(65538);
        this.mWindow.addFlags(17564936);
        this.mWindow.setType(2020);
        this.mWindow.setWindowAnimations(ResourceUtil.android_style_Animation_Toast);
        WindowManager.LayoutParams attributes = this.mWindow.getAttributes();
        attributes.format = -3;
        attributes.setTitle(ColorVolumeDialogImpl.class.getSimpleName());
        attributes.windowAnimations = -1;
        attributes.gravity = 51;
        float f = 234.0f;
        if (isLandscape()) {
            f = 0.0f;
            attributes.gravity = 19;
        }
        attributes.y = dp2Px(f);
        attributes.layoutInDisplayCutoutMode = 1;
        this.mWindow.setAttributes(attributes);
        this.mWindow.setLayout(-1, -1);
        this.mWindow.getDecorView().setSystemUiVisibility(1792);
        this.mDialog.setContentView(R.layout.color_volume_dialog);
        this.mDialogView = (ViewGroup) this.mDialog.findViewById(R.id.volume_dialog);
        this.mVolumeMain = (LinearLayout) this.mDialog.findViewById(R.id.main);
        this.mDialogMain = (ViewGroup) this.mDialog.findViewById(R.id.dialog_main);
        this.mBackground = this.mDialog.findViewById(R.id.main_background);
        this.mDialogView.setLayoutDirection(0);
        this.mDialog.setCanceledOnTouchOutside(true);
        this.mDialog.setOnShowListener(new DialogInterface.OnShowListener() { // from class: com.coloros.systemui.volume.-$$Lambda$ColorVolumeDialogImpl$mUtCmMaiDDHGnJRDOA-mr6Y3h8A
            @Override // android.content.DialogInterface.OnShowListener
            public final void onShow(DialogInterface dialogInterface) {
                this.f$0.lambda$initDialog$1$ColorVolumeDialogImpl(dialogInterface);
            }
        });
        this.mDialogView.setOnHoverListener(new View.OnHoverListener() { // from class: com.coloros.systemui.volume.-$$Lambda$ColorVolumeDialogImpl$SVAdZ55brsmzWQmXiyZ_a1XWOVk
            @Override // android.view.View.OnHoverListener
            public final boolean onHover(View view, MotionEvent motionEvent) {
                return this.f$0.lambda$initDialog$2$ColorVolumeDialogImpl(view, motionEvent);
            }
        });
        this.mDialogRowsView = (ViewGroup) this.mDialog.findViewById(R.id.volume_dialog_rows);
        this.mRinger = (ViewGroup) this.mDialog.findViewById(R.id.ringer);
        ViewGroup viewGroup = this.mRinger;
        if (viewGroup != null) {
            this.mRingerIcon = (ImageButton) viewGroup.findViewById(R.id.ringer_icon);
        }
        this.mSettingsView = this.mDialog.findViewById(R.id.settings_container);
        this.mSettingsIcon = (ImageButton) this.mDialog.findViewById(R.id.settings);
        this.mDoubleEarView = this.mDialog.findViewById(R.id.double_ear_setting);
        this.mDoubleEarIcon = (ImageButton) this.mDialog.findViewById(R.id.double_ear_ib);
        this.mVolumeHeaderMsg = (TextView) this.mDialog.findViewById(R.id.volume_header_msg);
        this.mVolumeDivider = this.mDialog.findViewById(R.id.volume_divider);
        this.mDivider = this.mDialog.findViewById(R.id.volume_divider_main);
        if (this.mRows.isEmpty()) {
            if (!AudioSystem.isSingleVolume(this.mContext)) {
                addRow(10, R.drawable.systemui_icon_volume_accessibility, R.drawable.systemui_icon_volume_accessibility, true, false);
            }
            addRow(3, R.drawable.systemui_icon_volume_media, R.drawable.systemui_icon_volume_media_mute, true, true);
            if (!AudioSystem.isSingleVolume(this.mContext)) {
                addRow(2, R.drawable.systemui_icon_volume_ringer, R.drawable.systemui_icon_volume_ringer_mute, true, false);
                if (FeatureOption.isSupportNotificationVolume()) {
                    addRow(5, R.drawable.systemui_icon_volume_notification, R.drawable.systemui_icon_volume_notification_mute, true, false);
                }
                addRow(4, R.drawable.systemui_icon_volume_alarm, R.drawable.systemui_icon_volume_alarm, true, false);
                addRow(0, R.drawable.systemui_icon_volume_voice, R.drawable.systemui_icon_volume_voice, false, false);
                addRow(6, R.drawable.systemui_icon_volume_bt_sco, R.drawable.systemui_icon_volume_bt_sco, false, false);
                addRow(1, R.drawable.systemui_icon_volume_ringer, R.drawable.systemui_icon_volume_ringer_mute, false, false);
            }
        } else {
            addExistingRows();
        }
        updateRowsH(getActiveRow());
        initRingerH();
        initSettingsH();
        this.mExpanded = false;
    }

    public /* synthetic */ void lambda$initDialog$1$ColorVolumeDialogImpl(DialogInterface dialogInterface) {
        this.mDialogView.setVisibility(0);
        this.mDialogView.setAlpha(1.0f);
        ViewGroup viewGroup = this.mDialogView;
        viewGroup.setTranslationX(-viewGroup.getWidth());
        this.mDialogView.animate().translationX(0.0f).setDuration(450L).setInterpolator(VOLUME_BAR_INTERPOLATOR).withEndAction(new Runnable() { // from class: com.coloros.systemui.volume.-$$Lambda$ColorVolumeDialogImpl$FNrocXdG5TDrFD-9TOheabAWjSs
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$null$0$ColorVolumeDialogImpl();
            }
        }).start();
    }

    public /* synthetic */ void lambda$null$0$ColorVolumeDialogImpl() {
        ImageButton imageButton;
        if (Prefs.getBoolean(this.mContext, Prefs.Key.TOUCHED_RINGER_TOGGLE, false) || (imageButton = this.mRingerIcon) == null) {
            return;
        }
        imageButton.postOnAnimationDelayed(getSinglePressFor(imageButton), 1500L);
    }

    public /* synthetic */ boolean lambda$initDialog$2$ColorVolumeDialogImpl(View view, MotionEvent motionEvent) {
        int actionMasked = motionEvent.getActionMasked();
        this.mHovering = actionMasked == 9 || actionMasked == 7;
        rescheduleTimeoutH();
        return true;
    }

    private boolean isLandscape() {
        return this.mContext.getResources().getConfiguration().orientation == 2;
    }

    public void setStreamImportant(int i, boolean z) {
        this.mHandler.obtainMessage(5, i, z ? 1 : 0).sendToTarget();
    }

    public void setAutomute(boolean z) {
        if (this.mAutomute == z) {
            return;
        }
        this.mAutomute = z;
        this.mHandler.sendEmptyMessage(4);
    }

    public void setSilentMode(boolean z) {
        if (this.mSilentMode == z) {
            return;
        }
        this.mSilentMode = z;
        this.mHandler.sendEmptyMessage(4);
    }

    private void addRow(int i, int i2, int i3, boolean z, boolean z2) {
        addRow(i, i2, i3, z, z2, false);
    }

    private void addRow(int i, int i2, int i3, boolean z, boolean z2, boolean z3) {
        LogUtil.internal(LogUtil.TAG_VOLUME, TAG, "Adding row for stream " + i);
        VolumeRow volumeRow = new VolumeRow();
        initRow(volumeRow, i, i2, i3, z, z2);
        this.mDialogRowsView.addView(volumeRow.view);
        this.mRows.add(volumeRow);
    }

    private void addExistingRows() {
        int size = this.mRows.size();
        for (int i = 0; i < size; i++) {
            VolumeRow volumeRow = this.mRows.get(i);
            initRow(volumeRow, volumeRow.stream, volumeRow.iconRes, volumeRow.iconMuteRes, volumeRow.important, volumeRow.defaultStream);
            this.mDialogRowsView.addView(volumeRow.view);
            updateVolumeRowH(volumeRow);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public VolumeRow getActiveRow() {
        for (VolumeRow volumeRow : this.mRows) {
            if (volumeRow.stream == this.mActiveStream) {
                return volumeRow;
            }
        }
        for (VolumeRow volumeRow2 : this.mRows) {
            if (volumeRow2.stream == 3) {
                return volumeRow2;
            }
        }
        return this.mRows.get(0);
    }

    private VolumeRow findRow(int i) {
        for (VolumeRow volumeRow : this.mRows) {
            if (volumeRow.stream == i) {
                return volumeRow;
            }
        }
        return null;
    }

    public void dump(PrintWriter printWriter) {
        printWriter.println(ColorVolumeDialogImpl.class.getSimpleName() + " state:");
        printWriter.print("  mShowing: ");
        printWriter.println(this.mShowing);
        printWriter.print("  mActiveStream: ");
        printWriter.println(this.mActiveStream);
        printWriter.print("  mDynamic: ");
        printWriter.println(this.mDynamic);
        printWriter.print("  mAutomute: ");
        printWriter.println(this.mAutomute);
        printWriter.print("  mSilentMode: ");
        printWriter.println(this.mSilentMode);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int getImpliedLevel(SeekBar seekBar, int i) {
        int max = seekBar.getMax();
        int i2 = max / 100;
        int i3 = i2 - 1;
        if (i == 0) {
            return 0;
        }
        return i == max ? i2 : ((int) ((i / max) * i3)) + 1;
    }

    @SuppressLint({"InflateParams"})
    private void initRow(final VolumeRow volumeRow, final int i, int i2, int i3, boolean z, boolean z2) {
        volumeRow.stream = i;
        volumeRow.iconRes = i2;
        volumeRow.iconMuteRes = i3;
        volumeRow.important = z;
        volumeRow.defaultStream = z2;
        volumeRow.view = this.mDialog.getLayoutInflater().inflate(R.layout.color_volume_dialog_row, (ViewGroup) null);
        volumeRow.view.setId(volumeRow.stream);
        volumeRow.view.setTag(volumeRow);
        volumeRow.dndIcon = (FrameLayout) volumeRow.view.findViewById(R.id.dnd_icon);
        volumeRow.slider = (SeekBar) volumeRow.view.findViewById(R.id.volume_row_slider);
        volumeRow.slider.setOnSeekBarChangeListener(new VolumeSeekBarChangeListener(volumeRow));
        volumeRow.slider.setThumb(this.mNewContext.getDrawable(R.drawable.volume_seekbar_thumb_unpressed));
        volumeRow.anim = null;
        volumeRow.icon = (ImageButton) volumeRow.view.findViewById(R.id.volume_row_icon);
        volumeRow.icon.setImageDrawable(this.mContext.getDrawable(i2));
        if (volumeRow.stream != 10) {
            volumeRow.icon.setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.volume.-$$Lambda$ColorVolumeDialogImpl$zdFmmw0U0J6lOgrSfJQN7js96O4
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    this.f$0.lambda$initRow$3$ColorVolumeDialogImpl(volumeRow, i, view);
                }
            });
        } else {
            volumeRow.icon.setImportantForAccessibility(2);
        }
    }

    public /* synthetic */ void lambda$initRow$3$ColorVolumeDialogImpl(VolumeRow volumeRow, int i, View view) {
        int i2 = 2;
        Events.writeEvent(this.mContext, 7, Integer.valueOf(volumeRow.stream), Integer.valueOf(volumeRow.iconState));
        this.mController.setActiveStream(volumeRow.stream);
        if (volumeRow.stream == 2) {
            boolean z = VolumeSettingsValueProxy.getVibrateWhenSilentToggleState(this.mContext) != 0;
            if (this.mState.ringerModeInternal == 2) {
                i2 = z ? 1 : 0;
            }
            this.mController.setRingerMode(i2, false);
            VolumeStatisticsUtil.collectVolumePanelEvent(this.mContext, STATISTICS_VOLUME_BUTTON + AudioSystem.streamToString(i), String.valueOf(i2));
        } else {
            boolean z2 = volumeRow.ss.level == volumeRow.ss.levelMin;
            this.mController.setStreamVolume(i, z2 ? volumeRow.lastAudibleLevel : volumeRow.ss.levelMin);
            VolumeStatisticsUtil.collectVolumePanelEvent(this.mContext, STATISTICS_VOLUME_BUTTON + AudioSystem.streamToString(i), z2 ? "0" : "1");
        }
        volumeRow.userAttempt = 0L;
    }

    public void initSettingsH() {
        ImageButton imageButton = this.mSettingsIcon;
        if (imageButton != null) {
            imageButton.setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.volume.-$$Lambda$ColorVolumeDialogImpl$7KEmp-c_aIICSAgmWfU0RKdCnsc
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    this.f$0.lambda$initSettingsH$4$ColorVolumeDialogImpl(view);
                }
            });
        }
    }

    public /* synthetic */ void lambda$initSettingsH$4$ColorVolumeDialogImpl(View view) {
        if (this.mExpanded) {
            dismissH(1);
        }
        LogUtil.normal(LogUtil.TAG_VOLUME, TAG, "SettingIcon clicked");
        Window window = this.mWindow;
        if (window != null) {
            window.clearFlags(8);
        }
        AlphaAnimation alphaAnimation = (AlphaAnimation) AnimationUtils.loadAnimation(this.mContext, R.anim.volume_icon_hide);
        if (alphaAnimation != null) {
            alphaAnimation.setInterpolator(VOLUME_MAIN_INTERPOLATOR);
            this.mRinger.setAnimation(alphaAnimation);
            alphaAnimation.setAnimationListener(new Animation.AnimationListener() { // from class: com.coloros.systemui.volume.ColorVolumeDialogImpl.1
                @Override // android.view.animation.Animation.AnimationListener
                public void onAnimationRepeat(Animation animation) {
                }

                @Override // android.view.animation.Animation.AnimationListener
                public void onAnimationStart(Animation animation) {
                }

                @Override // android.view.animation.Animation.AnimationListener
                public void onAnimationEnd(Animation animation) {
                    if (ColorVolumeDialogImpl.this.mExpanded) {
                        ColorVolumeDialogImpl.this.mRinger.getLayoutParams().width = ColorVolumeDialogImpl.this.mDialogRowsView.getWidth();
                        ColorVolumeDialogImpl.this.mRingerIcon.getLayoutParams().width = ColorVolumeDialogImpl.this.mDialogRowsView.getWidth();
                    }
                }
            });
            this.mRinger.startAnimation(alphaAnimation);
        }
        Iterator<VolumeRow> it = this.mRows.iterator();
        while (it.hasNext()) {
            it.next().view.getLayoutParams().width = dp2Px(54.0f);
        }
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.setMargins(0, 0, 0, 0);
        this.mDialogRowsView.setLayoutParams(layoutParams);
        this.mDialogRowsView.setPadding(dp2Px(5.0f), 0, dp2Px(5.0f), 0);
        startExpendVolumeDialogAnimator();
        this.mVolumeDivider.setVisibility(4);
        this.mSettingsIcon.setVisibility(8);
        this.mSettingsView.setVisibility(8);
        this.mVolumeHeaderMsg.setText(getVolumeName(this.mActiveStream));
        this.mDoubleEarView.setVisibility(8);
        updateExpandedHAnim(true, false);
        VolumeStatisticsUtil.collectVolumePanelEvent(this.mContext, "VOLUME_BUTTON_EXPAND", "1");
    }

    private void startExpendVolumeDialogAnimator() {
        int visibleRowCount = getVisibleRowCount(false);
        int visibleRowCount2 = getVisibleRowCount(true);
        int width = this.mSettingsView.getWidth();
        this.mRinger.getLayoutParams().width = width;
        this.mRingerIcon.getLayoutParams().width = width;
        this.volumeAnimator = new VolumeAnimator(this.mNewContext);
        this.volumeAnimator.setView(this.mBackground);
        this.volumeAnimator.setChangeWidthAnim(visibleRowCount * 44, (visibleRowCount2 * 54) + 10, 400);
        this.volumeAnimator.setChangeHeightAnim(260.67f, 243.67f, 400);
        this.volumeAnimator.start();
        if (isLandscape()) {
            LogUtil.normal(LogUtil.TAG_VOLUME, TAG, "is land");
            this.transDmLandY = ObjectAnimator.ofFloat(this.mDialogMain, "translationY", 0.0f, -dp2Px(15.34f));
            this.transDmLandY.setDuration(400L);
            this.transDmLandY.setInterpolator(VOLUME_MAIN_INTERPOLATOR);
            this.transDmLandY.start();
            this.transMainLandY = ObjectAnimator.ofFloat(this.mVolumeMain, "translationY", 0.0f, dp2Px(0.37f));
            this.transMainLandY.setDuration(400L);
            this.transMainLandY.setInterpolator(VOLUME_MAIN_INTERPOLATOR);
            this.transMainLandY.start();
            return;
        }
        this.transBgY = ObjectAnimator.ofFloat(this.mBackground, "translationY", 0.0f, dp2Px(12.33f));
        this.transBgY.setDuration(400L);
        this.transBgY.setInterpolator(VOLUME_MAIN_INTERPOLATOR);
        this.transBgY.start();
        this.transMainY = ObjectAnimator.ofFloat(this.mVolumeMain, "translationY", 0.0f, dp2Px(12.9f));
        this.transMainY.setDuration(400L);
        this.transMainY.setInterpolator(VOLUME_MAIN_INTERPOLATOR);
        this.transMainY.start();
    }

    public void initRingerH() {
        ImageButton imageButton = this.mRingerIcon;
        if (imageButton != null) {
            imageButton.setAccessibilityLiveRegion(1);
            this.mRingerIcon.setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.volume.-$$Lambda$ColorVolumeDialogImpl$vn3oOihvo-X4eppQEAPXDaAtYL4
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    this.f$0.lambda$initRingerH$5$ColorVolumeDialogImpl(view);
                }
            });
        }
        ViewGroup viewGroup = this.mRinger;
        if (viewGroup != null) {
            viewGroup.setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.volume.-$$Lambda$ColorVolumeDialogImpl$_9DIdHlYrbBFW2U1rGsA0Fa6RGg
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    this.f$0.lambda$initRingerH$6$ColorVolumeDialogImpl(view);
                }
            });
        }
        updateRingerH();
    }

    public /* synthetic */ void lambda$initRingerH$5$ColorVolumeDialogImpl(View view) {
        int iUpdateRealmeRingerMode;
        if (this.mExpanded) {
            dismissH(1);
            return;
        }
        rescheduleTimeoutH();
        Prefs.putBoolean(this.mContext, Prefs.Key.TOUCHED_RINGER_TOGGLE, true);
        if (this.mState.states.get(2) == null) {
            return;
        }
        boolean z = VolumeSettingsValueProxy.getVibrateWhenSilentToggleState(this.mContext) != 0;
        if (!RealmeFeatureOption.isRealme()) {
            if (this.mState.ringerModeInternal == 2) {
                iUpdateRealmeRingerMode = z ? 1 : 0;
            } else {
                iUpdateRealmeRingerMode = 2;
            }
        } else {
            iUpdateRealmeRingerMode = updateRealmeRingerMode();
        }
        VolumeStatisticsUtil.collectVolumePanelEvent(this.mContext, "VOLUME_BUTTON_SINGLE_RINGER", String.valueOf(iUpdateRealmeRingerMode));
        Events.writeEvent(this.mContext, 18, Integer.valueOf(iUpdateRealmeRingerMode));
        incrementManualToggleCount();
        updateRingerH();
        provideTouchFeedbackH(iUpdateRealmeRingerMode);
        this.mController.setRingerMode(iUpdateRealmeRingerMode, false);
        maybeShowToastH(iUpdateRealmeRingerMode);
    }

    public /* synthetic */ void lambda$initRingerH$6$ColorVolumeDialogImpl(View view) {
        if (this.mExpanded) {
            dismissH(1);
        }
    }

    private void updateExpandedHAnim(boolean z, boolean z2) {
        if (this.mExpanded == z) {
            return;
        }
        this.mExpanded = z;
        LogUtil.internal(LogUtil.TAG_VOLUME, TAG, "updateExpandedH " + z);
        updateRowsHAnim(getActiveRow(), z);
        rescheduleTimeoutH();
    }

    private void updateRowsHAnim(VolumeRow volumeRow, boolean z) {
        int iDp2Px;
        int iDp2Px2;
        LogUtil.internal(LogUtil.TAG_VOLUME, TAG, "updateRowsH1");
        if (!this.mShowing) {
            trimObsoleteH();
        }
        LogUtil.normal(LogUtil.TAG_VOLUME, TAG, "row size = " + this.mRows.size());
        int i = 0;
        while (i < this.mRows.size()) {
            VolumeRow volumeRow2 = this.mRows.get(i);
            boolean z2 = volumeRow2 == volumeRow;
            Util.setVisOrGone(volumeRow2.view, shouldBeVisibleH(volumeRow2, volumeRow, z));
            AnimatorSet animatorSet = new AnimatorSet();
            ObjectAnimator objectAnimatorOfFloat = ObjectAnimator.ofFloat(volumeRow2.view, "translationX", dp2Px(((-i) * 54) - 10), 0.0f);
            ObjectAnimator objectAnimatorOfFloat2 = i == 0 ? ObjectAnimator.ofFloat(volumeRow2.slider, "alpha", 1.0f, 1.0f) : ObjectAnimator.ofFloat(volumeRow2.slider, "alpha", 0.0f, 1.0f);
            animatorSet.setDuration(400L);
            animatorSet.playTogether(objectAnimatorOfFloat, objectAnimatorOfFloat2);
            animatorSet.setInterpolator(VOLUME_ALPHA_INTERPOLATOR);
            animatorSet.start();
            if (volumeRow2.view.isShown()) {
                updateVolumeRowTintH(volumeRow2, z2);
            }
            i++;
        }
        if (this.mExpanded) {
            iDp2Px = dp2Px((getVisibleRowCount(true) * 54) + 10);
            iDp2Px2 = dp2Px(244.0f);
        } else {
            iDp2Px = dp2Px(getVisibleRowCount(false) * 44);
            iDp2Px2 = dp2Px(260.0f);
        }
        this.mBackground.setLayoutParams(new FrameLayout.LayoutParams(iDp2Px, iDp2Px2));
    }

    private void incrementManualToggleCount() {
        ContentResolver contentResolver = this.mContext.getContentResolver();
        Settings.Secure.putInt(contentResolver, "manual_ringer_toggle_count", Settings.Secure.getInt(contentResolver, "manual_ringer_toggle_count", 0) + 1);
    }

    private void provideTouchFeedbackH(int i) {
        if (i != 2) {
            return;
        }
        this.mController.scheduleTouchFeedback();
    }

    private void maybeShowToastH(int i) {
        String string;
        int i2 = Prefs.getInt(this.mContext, Prefs.Key.SEEN_RINGER_GUIDANCE_COUNT, 0);
        if (i2 > 12) {
            return;
        }
        if (i != 0 && i == 2) {
            string = this.mContext.getString(R.string.coloros_volume_ringer_mode_off);
        } else {
            string = this.mContext.getString(R.string.coloros_volume_ringer_mode_on);
        }
        SysUIToast.makeText(this.mContext, string, 0).show();
        Prefs.putInt(this.mContext, Prefs.Key.SEEN_RINGER_GUIDANCE_COUNT, i2 + 1);
    }

    public void show(int i) {
        this.mHandler.obtainMessage(1, i, 0).sendToTarget();
    }

    public void dismiss(int i) {
        this.mHandler.obtainMessage(2, i, 0).sendToTarget();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showH(int i) {
        StringBuilder sb = new StringBuilder();
        sb.append("showH r=");
        sb.append(i < Events.SHOW_REASONS.length ? Events.SHOW_REASONS[i] : Events.SHOW_REASONS[0]);
        LogUtil.normal(LogUtil.TAG_VOLUME, TAG, sb.toString());
        if (this.mController.getUserSwitch()) {
            this.mController.getState();
            this.mController.setUserSwitch(false);
        }
        this.mHandler.removeMessages(1);
        this.mHandler.removeMessages(2);
        rescheduleTimeoutH();
        this.mDialogView.setTranslationX(0.0f);
        if (this.mConfigChanged) {
            if (this.mDialog.isShowing()) {
                this.mDialog.dismiss();
            }
            initDialog();
            this.mConfigurableTexts.update();
            this.mConfigChanged = false;
        }
        if (!this.mShowing) {
            this.mTempImportantStrem = -1;
            updateRowsH(getActiveRow());
        }
        if (!this.mExpanded) {
            this.mBackground.getLayoutParams().width = dp2Px(getVisibleRowCount(this.mExpanded) * 44);
        } else {
            this.mBackground.getLayoutParams().width = dp2Px((getVisibleRowCount(this.mExpanded) * 54) + 10);
        }
        initSettingsH();
        this.mShowing = true;
        this.mDialog.show();
        if (this.mExpanded) {
            this.mDialogRowsView.setPadding(dp2Px(5.0f), 0, dp2Px(5.0f), 0);
            this.mSettingsIcon.setVisibility(8);
            this.mSettingsView.setVisibility(8);
            this.mRinger.setVisibility(4);
            this.mVolumeDivider.setVisibility(8);
        } else {
            this.mDialogRowsView.setPadding(0, 0, 0, 0);
            this.mSettingsView.setVisibility(0);
            this.mSettingsIcon.setVisibility(0);
            this.mRinger.setVisibility(0);
            this.mRingerIcon.setClickable(true);
            this.mVolumeDivider.setVisibility(0);
        }
        Events.writeEvent(this.mContext, 0, Integer.valueOf(i), Boolean.valueOf(this.mKeyguard.isKeyguardLocked()));
        checkAndShowDoubleEarButton();
        this.mController.notifyVisible(true);
    }

    private void checkAndShowDoubleEarButton() {
        if (RealmeFeatureOption.isDoubleEarFeature() && !this.mExpanded) {
            if (checkHasTwoEarphone()) {
                this.mDoubleEarView.setVisibility(0);
            } else {
                this.mDoubleEarView.setVisibility(8);
            }
            this.mDoubleEarIcon.setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.volume.ColorVolumeDialogImpl.2
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    try {
                        Intent intent = new Intent();
                        intent.setFlags(335577088);
                        intent.setAction("android.settings.double.earphone.settings");
                        ColorVolumeDialogImpl.this.mContext.startActivity(intent);
                        ColorVolumeDialogImpl.this.dismiss(0);
                    } catch (Exception e) {
                        LogUtil.normal(LogUtil.TAG_VOLUME, ColorVolumeDialogImpl.TAG, e.getMessage());
                    }
                }
            });
        }
    }

    /* JADX WARN: Code duplicated, block: B:22:0x0075  */
    private boolean checkHasTwoEarphone() {
        boolean zIsBlueToothHeadSet;
        AudioManager audioManager = (AudioManager) this.mContext.getSystemService("audio");
        boolean z = audioManager != null && audioManager.isWiredHeadsetOn();
        int connectionState = BluetoothAdapter.getDefaultAdapter().getConnectionState();
        if (LogUtil.isNormalDebug()) {
            LogUtil.normal(LogUtil.TAG_VOLUME, "DOUBLE_EAR", "BluetoothAdapter connectState = " + connectionState);
        }
        if (connectionState == 2) {
            Set<BluetoothDevice> bondedDevices = BluetoothAdapter.getDefaultAdapter().getBondedDevices();
            if (LogUtil.isNormalDebug()) {
                StringBuilder sb = new StringBuilder();
                sb.append("devices size = ");
                sb.append(bondedDevices == null ? null : Integer.valueOf(bondedDevices.size()));
                LogUtil.normal(LogUtil.TAG_VOLUME, "DOUBLE_EAR", sb.toString());
            }
            if (bondedDevices != null) {
                zIsBlueToothHeadSet = isBlueToothHeadSet(false, bondedDevices);
            } else {
                zIsBlueToothHeadSet = false;
            }
        } else {
            zIsBlueToothHeadSet = false;
        }
        if (LogUtil.isNormalDebug()) {
            LogUtil.normal(LogUtil.TAG_VOLUME, "DOUBLE_EAR", "wireHeadSet = " + z + " blueToothHeadSet = " + zIsBlueToothHeadSet);
        }
        return z && zIsBlueToothHeadSet;
    }

    private boolean isBlueToothHeadSet(boolean z, Set<BluetoothDevice> set) {
        BluetoothClass bluetoothClass;
        for (BluetoothDevice bluetoothDevice : set) {
            boolean zIsConnected = bluetoothDevice.isConnected();
            if (LogUtil.isNormalDebug()) {
                LogUtil.normal(LogUtil.TAG_VOLUME, "DOUBLE_EAR", "device is connected = " + bluetoothDevice.isConnected() + " device name = " + bluetoothDevice.getName() + " Bluetooth Class = " + bluetoothDevice.getBluetoothClass());
            }
            if (zIsConnected && (bluetoothClass = bluetoothDevice.getBluetoothClass()) != null && isBlueToothEarphone(bluetoothClass)) {
                z = true;
            }
        }
        return z;
    }

    public static boolean isBlueToothEarphone(BluetoothClass bluetoothClass) {
        return bluetoothClass.doesClassMatch(0) || bluetoothClass.doesClassMatch(1) || BluetoothAdapter.getDefaultAdapter().getProfileConnectionState(1) == 2 || BluetoothAdapter.getDefaultAdapter().getProfileConnectionState(2) == 2;
    }

    protected void rescheduleTimeoutH() {
        this.mHandler.removeMessages(2);
        int iComputeTimeoutH = computeTimeoutH();
        H h = this.mHandler;
        h.sendMessageDelayed(h.obtainMessage(2, 3, 0), iComputeTimeoutH);
        LogUtil.internal(LogUtil.TAG_VOLUME, TAG, "rescheduleTimeout " + iComputeTimeoutH + " " + Debug.getCaller());
        this.mController.userActivity();
    }

    private int computeTimeoutH() {
        if (this.mAccessibility.mFeedbackEnabled) {
            return 20000;
        }
        if (this.mHovering) {
            return DIALOG_HOVERING_TIMEOUT_MILLIS;
        }
        if (this.mSafetyWarning == null && this.mExpanded) {
        }
        return 5000;
    }

    protected void dismissH(int i) {
        LogUtil.normal(LogUtil.TAG_VOLUME, TAG, "mDialog.dismiss() reason: " + i + " from: " + Debug.getCaller() + " mExpanded = " + this.mExpanded + " mDismissing = " + this.mDismissing);
        if (this.mDismissing) {
            return;
        }
        Window window = this.mWindow;
        if (window != null) {
            window.addFlags(8);
        }
        this.mHandler.removeMessages(2);
        this.mHandler.removeMessages(1);
        this.mDialogView.animate().cancel();
        if (this.mShowing) {
            this.mShowing = false;
            Events.writeEvent(this.mContext, 1, Integer.valueOf(i));
        }
        VolumeAnimator volumeAnimator = this.volumeAnimator;
        if (volumeAnimator != null) {
            volumeAnimator.cancel();
        }
        ObjectAnimator objectAnimator = this.transBgY;
        if (objectAnimator != null) {
            objectAnimator.cancel();
        }
        ObjectAnimator objectAnimator2 = this.transMainY;
        if (objectAnimator2 != null) {
            objectAnimator2.cancel();
        }
        ObjectAnimator objectAnimator3 = this.transDmLandY;
        if (objectAnimator3 != null) {
            objectAnimator3.cancel();
        }
        ObjectAnimator objectAnimator4 = this.transMainLandY;
        if (objectAnimator4 != null) {
            objectAnimator4.cancel();
        }
        this.mDialogView.setAlpha(1.0f);
        this.mDialogView.setTranslationX(0.0f);
        this.mDismissing = true;
        if (this.mExpanded) {
            ViewPropertyAnimator viewPropertyAnimatorWithEndAction = this.mDialogView.animate().setDuration(300L).setListener(new AnimatorListenerAdapter() { // from class: com.coloros.systemui.volume.ColorVolumeDialogImpl.3
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationCancel(Animator animator) {
                    ColorVolumeDialogImpl.this.mDismissing = false;
                }

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    ColorVolumeDialogImpl.this.mDismissing = false;
                }
            }).setInterpolator(VOLUME_MAIN_INTERPOLATOR).withEndAction(new Runnable() { // from class: com.coloros.systemui.volume.-$$Lambda$ColorVolumeDialogImpl$Qaq1V-1awQJir8bduTulb38UdKc
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$dismissH$7$ColorVolumeDialogImpl();
                }
            });
            viewPropertyAnimatorWithEndAction.translationX((-this.mDialogView.getWidth()) - this.mContext.getResources().getDimensionPixelSize(R.dimen.volume_new_dialog_left_margin));
            viewPropertyAnimatorWithEndAction.start();
        } else {
            ViewPropertyAnimator viewPropertyAnimatorWithEndAction2 = this.mDialogView.animate().alpha(1.0f).setDuration(250L).setInterpolator(VOLUME_BAR_INTERPOLATOR).withEndAction(new Runnable() { // from class: com.coloros.systemui.volume.-$$Lambda$ColorVolumeDialogImpl$FvPsBjlpOtdivQsrQo2-81AXXsQ
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$dismissH$9$ColorVolumeDialogImpl();
                }
            });
            viewPropertyAnimatorWithEndAction2.translationX((-this.mDialogView.getWidth()) - this.mContext.getResources().getDimensionPixelSize(R.dimen.volume_new_dialog_left_margin));
            viewPropertyAnimatorWithEndAction2.start();
        }
        synchronized (this.mSafetyWarningLock) {
            if (this.mSafetyWarning != null) {
                LogUtil.normal(LogUtil.TAG_VOLUME, TAG, "SafetyWarning dismissed");
                this.mSafetyWarning.dismiss();
            }
        }
        this.mExpanded = false;
    }

    public /* synthetic */ void lambda$dismissH$7$ColorVolumeDialogImpl() {
        this.mVolumeDivider.setVisibility(0);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.setMargins(0, -dp2Px(19.3f), 0, 0);
        this.mDialogRowsView.setLayoutParams(layoutParams);
        this.mVolumeMain.setLayoutParams(new FrameLayout.LayoutParams(-2, dp2Px(261.0f)));
        Iterator<VolumeRow> it = this.mRows.iterator();
        while (it.hasNext()) {
            it.next().view.getLayoutParams().width = dp2Px(44.0f);
        }
        this.mDivider.setVisibility(0);
        this.mBackground.setLayoutParams(new FrameLayout.LayoutParams(-2, -2));
        this.mDivider.setTranslationY(0.0f);
        Iterator<VolumeRow> it2 = this.mRows.iterator();
        while (it2.hasNext()) {
            it2.next().view.setTranslationX(0.0f);
        }
        this.mRinger.getLayoutParams().width = -1;
        this.mRingerIcon.getLayoutParams().width = -2;
        this.mBackground.setTranslationY(0.0f);
        this.mVolumeMain.setTranslationY(0.0f);
        this.mSettingsView.setVisibility(0);
        this.mDialogMain.setTranslationY(0.0f);
        WindowManager.LayoutParams attributes = this.mWindow.getAttributes();
        attributes.format = -3;
        attributes.setTitle(ColorVolumeDialogImpl.class.getSimpleName());
        attributes.gravity = 51;
        float f = 234.0f;
        if (isLandscape()) {
            attributes.gravity = 19;
            f = 0.0f;
        }
        attributes.y = dp2Px(f);
        this.mWindow.setAttributes(attributes);
        this.mDialogView.requestLayout();
        this.mDialogView.setVisibility(4);
        this.mDialog.dismiss();
        this.mVolumeHeaderMsg.setVisibility(4);
        this.mController.notifyVisible(false);
        this.mDismissing = false;
    }

    public /* synthetic */ void lambda$dismissH$9$ColorVolumeDialogImpl() {
        this.mHandler.postDelayed(new Runnable() { // from class: com.coloros.systemui.volume.-$$Lambda$ColorVolumeDialogImpl$8j1_RpPLW9lknqJg3ESwrSG6WJk
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$null$8$ColorVolumeDialogImpl();
            }
        }, 50L);
    }

    public /* synthetic */ void lambda$null$8$ColorVolumeDialogImpl() {
        this.mDialogView.setVisibility(4);
        this.mDialog.dismiss();
        this.mController.notifyVisible(false);
        this.mDismissing = false;
    }

    private boolean showActiveStreamOnly() {
        return this.mContext.getPackageManager().hasSystemFeature("android.software.leanback") || this.mContext.getPackageManager().hasSystemFeature("android.hardware.type.television");
    }

    private boolean shouldBeVisibleH(VolumeRow volumeRow, VolumeRow volumeRow2, boolean z) {
        LogUtil.internal(LogUtil.TAG_VOLUME, TAG, "shouldBeVisibleH stream=" + volumeRow2.stream + " row.stream=" + volumeRow.stream + " isExtra=" + z + " mTempImportantStrem=" + this.mTempImportantStrem);
        boolean z2 = volumeRow.stream == volumeRow2.stream;
        if (volumeRow.stream == 10) {
            return this.mShowA11yStream;
        }
        if (volumeRow2.stream == 10 && volumeRow.stream == this.mPrevActiveStream) {
            return true;
        }
        if (z2 && (volumeRow.stream == 0 || volumeRow.stream == 6)) {
            this.mTempImportantStrem = volumeRow.stream;
        }
        if (z2) {
            return true;
        }
        return z && (volumeRow.important || this.mTempImportantStrem == volumeRow.stream);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateRowsH(VolumeRow volumeRow) {
        int iDp2Px;
        int iDp2Px2;
        LogUtil.internal(LogUtil.TAG_VOLUME, TAG, "updateRowsH");
        if (!this.mShowing) {
            trimObsoleteH();
        }
        updateTempImportantStream(volumeRow);
        Iterator<VolumeRow> it = this.mRows.iterator();
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            VolumeRow next = it.next();
            boolean z = next == volumeRow;
            Util.setVisOrGone(next.view, shouldBeVisibleH(next, volumeRow, this.mExpanded));
            if (next.view.isShown()) {
                updateVolumeRowTintH(next, z);
            }
        }
        if (this.mExpanded) {
            iDp2Px = dp2Px((getVisibleRowCount(true) * 54) + 10);
            iDp2Px2 = dp2Px(244.0f);
        } else {
            iDp2Px = dp2Px(getVisibleRowCount(false) * 44);
            iDp2Px2 = dp2Px(260.0f);
        }
        this.mBackground.setLayoutParams(new FrameLayout.LayoutParams(iDp2Px, iDp2Px2));
    }

    private void updateTempImportantStream(@NotNull VolumeRow volumeRow) {
        if (volumeRow.stream == 0 || volumeRow.stream == 6) {
            this.mTempImportantStrem = volumeRow.stream;
        }
    }

    private int getVisibleRowCount(boolean z) {
        VolumeRow activeRow = getActiveRow();
        this.mVisibleRowCount = 0;
        Iterator<VolumeRow> it = this.mRows.iterator();
        while (it.hasNext()) {
            if (shouldBeVisibleH(it.next(), activeRow, z)) {
                this.mVisibleRowCount++;
            }
        }
        return this.mVisibleRowCount;
    }

    protected void updateRingerH() {
        ColorVolumeDialogController.StreamState streamState;
        ColorVolumeDialogController.State state = this.mState;
        if (state == null || this.mRingerIcon == null || this.mRinger == null || (streamState = state.states.get(2)) == null) {
            return;
        }
        boolean z = this.mState.zenMode == 3 || this.mState.zenMode == 2 || (this.mState.zenMode == 1 && this.mState.disallowRinger);
        enableRingerViewsH(!z);
        if (this.mExpanded) {
            this.mRinger.setClickable(false);
        }
        int i = this.mState.ringerModeInternal;
        if (i == 0) {
            this.mRingerIcon.setImageDrawable(this.mContext.getDrawable(R.drawable.systemui_icon_volume_ringer_mute));
            this.mRingerIcon.setTag(2);
            addAccessibilityDescription(this.mRingerIcon, 0, this.mContext.getString(R.string.volume_ringer_hint_unmute));
            return;
        }
        if (i == 1) {
            this.mRingerIcon.setImageDrawable(this.mContext.getDrawable(R.drawable.systemui_icon_volume_ringer_vibrate_mute));
            addAccessibilityDescription(this.mRingerIcon, 1, this.mContext.getString(R.string.volume_ringer_hint_mute));
            this.mRingerIcon.setTag(3);
            return;
        }
        boolean z2 = (this.mAutomute && streamState.level == 0) || streamState.muted;
        if (!z && z2) {
            this.mRingerIcon.setImageDrawable(this.mContext.getDrawable(R.drawable.systemui_icon_volume_ringer_mute));
            addAccessibilityDescription(this.mRingerIcon, 2, this.mContext.getString(R.string.volume_ringer_hint_unmute));
            this.mRingerIcon.setTag(2);
        } else {
            this.mRingerIcon.setImageDrawable(this.mContext.getDrawable(ringerResource()));
            if (this.mController.hasVibrator()) {
                addAccessibilityDescription(this.mRingerIcon, 2, this.mContext.getString(R.string.volume_ringer_hint_vibrate));
            } else {
                addAccessibilityDescription(this.mRingerIcon, 2, this.mContext.getString(R.string.volume_ringer_hint_mute));
            }
            this.mRingerIcon.setTag(1);
        }
    }

    private void addAccessibilityDescription(View view, int i, final String str) {
        int i2;
        if (i != 0) {
            i2 = i != 1 ? R.string.volume_ringer_status_normal : R.string.volume_ringer_status_vibrate;
        } else {
            i2 = R.string.volume_ringer_status_silent;
        }
        view.setContentDescription(this.mContext.getString(i2));
        view.setAccessibilityDelegate(new View.AccessibilityDelegate() { // from class: com.coloros.systemui.volume.ColorVolumeDialogImpl.4
            @Override // android.view.View.AccessibilityDelegate
            public void onInitializeAccessibilityNodeInfo(View view2, AccessibilityNodeInfo accessibilityNodeInfo) {
                super.onInitializeAccessibilityNodeInfo(view2, accessibilityNodeInfo);
                accessibilityNodeInfo.addAction(new AccessibilityNodeInfo.AccessibilityAction(16, str));
            }
        });
    }

    private void enableRingerViewsH(boolean z) {
        ImageButton imageButton = this.mRingerIcon;
        if (imageButton != null) {
            imageButton.setEnabled(z);
        }
    }

    private void trimObsoleteH() {
        LogUtil.internal(LogUtil.TAG_VOLUME, TAG, "trimObsoleteH");
        for (int size = this.mRows.size() - 1; size >= 0; size--) {
            VolumeRow volumeRow = this.mRows.get(size);
            if (volumeRow.ss != null && volumeRow.ss.dynamic && !this.mDynamic.get(volumeRow.stream)) {
                this.mRows.remove(size);
                this.mDialogRowsView.removeView(volumeRow.view);
            }
        }
    }

    protected void onStateChangedH(ColorVolumeDialogController.State state) {
        if (state == null) {
            return;
        }
        LogUtil.internal(LogUtil.TAG_VOLUME, TAG, "onStateChangedH() state: " + state.toString());
        ColorVolumeDialogController.State state2 = this.mState;
        if (state2 != null && state != null && state2.ringerModeInternal != state.ringerModeInternal && state.ringerModeInternal == 1) {
            this.mController.vibrate(VibrationEffect.get(5));
        }
        this.mState = state;
        this.mDynamic.clear();
        for (int i = 0; i < state.states.size(); i++) {
            int iKeyAt = state.states.keyAt(i);
            if (state.states.valueAt(i).dynamic) {
                this.mDynamic.put(iKeyAt, true);
                if (findRow(iKeyAt) == null) {
                    addRow(iKeyAt, R.drawable.ic_volume_remote, R.drawable.ic_volume_remote_mute, true, false, true);
                }
            }
        }
        if (this.mActiveStream != state.activeStream) {
            this.mPrevActiveStream = this.mActiveStream;
            this.mActiveStream = state.activeStream;
            updateRowsH(getActiveRow());
            if (this.mShowing) {
                rescheduleTimeoutH();
            }
            this.mVolumeHeaderMsg.setText(getVolumeName(this.mActiveStream));
        }
        Iterator<VolumeRow> it = this.mRows.iterator();
        while (it.hasNext()) {
            updateVolumeRowH(it.next());
        }
        updateRingerH();
        this.mWindow.setTitle(composeWindowTitle());
        checkAndShowDoubleEarButton();
    }

    protected void onStateChangedH(ColorVolumeDialogController.State state, int i) {
        this.mState = state;
        if (this.mActiveStream != state.activeStream) {
            this.mPrevActiveStream = this.mActiveStream;
            this.mActiveStream = state.activeStream;
            updateRowsH(getActiveRow());
            rescheduleTimeoutH();
            this.mVolumeHeaderMsg.setText(getVolumeName(this.mActiveStream));
        }
        for (VolumeRow volumeRow : this.mRows) {
            if (volumeRow.stream == i) {
                updateVolumeRowH(volumeRow);
            }
        }
    }

    CharSequence composeWindowTitle() {
        return this.mContext.getString(R.string.volume_dialog_title, getStreamLabelH(getActiveRow().ss));
    }

    private void updateVolumeRowH(VolumeRow volumeRow) {
        ColorVolumeDialogController.StreamState streamState;
        int i;
        int i2;
        boolean z;
        LogUtil.internal(LogUtil.TAG_VOLUME, TAG, "updateVolumeRowH s=" + volumeRow.stream);
        ColorVolumeDialogController.State state = this.mState;
        if (state == null || (streamState = state.states.get(volumeRow.stream)) == null) {
            return;
        }
        volumeRow.ss = streamState;
        if (streamState.level > 0) {
            volumeRow.lastAudibleLevel = streamState.level;
        }
        if (streamState.level == volumeRow.requestedLevel) {
            volumeRow.requestedLevel = -1;
        }
        boolean z2 = volumeRow.stream == 10;
        boolean z3 = volumeRow.stream == 2;
        boolean z4 = volumeRow.stream == 1;
        boolean z5 = volumeRow.stream == 4;
        boolean z6 = volumeRow.stream == 3;
        boolean z7 = volumeRow.stream == 5;
        boolean z8 = z3 && this.mState.ringerModeInternal == 1;
        if (z3) {
            int i3 = this.mState.ringerModeInternal;
        }
        boolean z9 = this.mState.ringerModeInternal == 1;
        boolean z10 = this.mState.ringerModeInternal == 0;
        boolean z11 = z2;
        boolean z12 = z8;
        boolean z13 = !(this.mState.zenMode == 3) ? !(this.mState.zenMode == 2) ? (this.mState.zenMode == 1) && ((z5 && this.mState.disallowAlarms) || ((z6 && this.mState.disallowMedia) || ((z3 && this.mState.disallowRinger) || (z4 && this.mState.disallowSystem)))) : z3 || z4 || z5 || z6 : !(z3 || z4);
        boolean z14 = volumeRow.stream == 0;
        int i4 = streamState.levelMax * 100;
        if (i4 != volumeRow.slider.getMax()) {
            volumeRow.slider.setMax(i4);
        }
        boolean z15 = (this.mAutomute || streamState.muteSupported) && !z13;
        volumeRow.icon.setEnabled(z15);
        volumeRow.icon.setAlpha(z15 ? 1.0f : 0.3f);
        int iRingerResource = volumeRow.iconRes;
        LogUtil.internal(LogUtil.TAG_VOLUME, TAG, "stream:" + AudioSystem.streamToString(volumeRow.stream) + "  level:" + streamState.level + "  routedTowired:" + streamState.routedToWired + "  routedToBlue:" + streamState.routedToBluetooth + " row.ss.muted:" + volumeRow.ss.muted + " ringerModeInternal:" + this.mState.ringerModeExternal);
        if (z3) {
            if (this.mState.ringerModeInternal == 0) {
                iRingerResource = R.drawable.systemui_icon_volume_ringer_mute;
            } else {
                iRingerResource = this.mState.ringerModeInternal == 1 ? R.drawable.systemui_icon_volume_ringer_vibrate_mute : ringerResource();
            }
        } else if (z6) {
            if (volumeRow.ss.level == 0 || volumeRow.ss.muted) {
                if (streamState.routedToWired) {
                    i = this.mState.isDeviceHasMic ? R.drawable.systemui_icon_volume_wired_mic_mute : R.drawable.systemui_icon_volume_wired_mute;
                } else if (streamState.routedToBluetooth) {
                    iRingerResource = R.drawable.systemui_icon_volume_media_bt_mute;
                } else {
                    i = R.drawable.systemui_icon_volume_media_mute;
                }
                iRingerResource = i;
            } else {
                if (streamState.routedToWired) {
                    i = this.mState.isDeviceHasMic ? R.drawable.systemui_icon_volume_wired_mic : R.drawable.systemui_icon_volume_wired;
                } else if (streamState.routedToBluetooth) {
                    iRingerResource = R.drawable.systemui_icon_volume_media_bt;
                } else {
                    i = R.drawable.systemui_icon_volume_media;
                }
                iRingerResource = i;
            }
        } else if (z7) {
            if (volumeRow.ss.level == 0 || volumeRow.ss.muted) {
                iRingerResource = volumeRow.iconMuteRes;
            }
            volumeRow.icon.setClickable((z9 || z10) ? false : true);
            volumeRow.icon.setAlpha((z9 || z10) ? 0.3f : 1.0f);
        } else if (z14) {
            boolean zIsSpeakerphoneOn = this.mAudioManager.isSpeakerphoneOn();
            if (streamState.routedToWired) {
                iRingerResource = this.mState.isDeviceHasMic ? R.drawable.systemui_icon_volume_voice_earphone_mic : R.drawable.systemui_icon_volume_voice_earphone;
            } else {
                iRingerResource = zIsSpeakerphoneOn ? R.drawable.systemui_icon_volume_voice_speaker : R.drawable.systemui_icon_volume_voice;
            }
            volumeRow.ss.name = zIsSpeakerphoneOn ? R.string.stream_voice_call_speaker : R.string.stream_voice_call;
        }
        volumeRow.icon.setImageDrawable(this.mContext.getDrawable(iRingerResource));
        if (iRingerResource == R.drawable.systemui_icon_volume_ringer_vibrate_mute) {
            i2 = 3;
        } else if (iRingerResource == R.drawable.systemui_icon_volume_media_bt_mute || iRingerResource == volumeRow.iconMuteRes) {
            i2 = 2;
        } else {
            i2 = (iRingerResource == R.drawable.systemui_icon_volume_media_bt || iRingerResource == volumeRow.iconRes) ? 1 : 0;
        }
        volumeRow.iconState = i2;
        if (z15) {
            int i5 = R.string.volume_stream_content_description_mute_a11y;
            if (z3) {
                if (z12) {
                    volumeRow.icon.setContentDescription(this.mContext.getString(R.string.volume_stream_content_description_unmute, getStreamLabelH(streamState)));
                } else if (this.mController.hasVibrator()) {
                    volumeRow.icon.setContentDescription(this.mContext.getString(this.mShowA11yStream ? R.string.volume_stream_content_description_vibrate_a11y : R.string.volume_stream_content_description_vibrate, getStreamLabelH(streamState)));
                } else {
                    ImageButton imageButton = volumeRow.icon;
                    Context context = this.mContext;
                    if (!this.mShowA11yStream) {
                        i5 = R.string.volume_stream_content_description_mute;
                    }
                    imageButton.setContentDescription(context.getString(i5, getStreamLabelH(streamState)));
                }
            } else if (!z11) {
                if (streamState.muted || (this.mAutomute && streamState.level == 0)) {
                    z = false;
                    volumeRow.icon.setContentDescription(this.mContext.getString(R.string.volume_stream_content_description_unmute, getStreamLabelH(streamState)));
                } else {
                    ImageButton imageButton2 = volumeRow.icon;
                    Context context2 = this.mContext;
                    if (!this.mShowA11yStream) {
                        i5 = R.string.volume_stream_content_description_mute;
                    }
                    z = false;
                    imageButton2.setContentDescription(context2.getString(i5, getStreamLabelH(streamState)));
                }
            } else {
                volumeRow.icon.setContentDescription(getStreamLabelH(streamState));
            }
            z = false;
        } else {
            z = false;
            volumeRow.icon.setContentDescription(getStreamLabelH(streamState));
        }
        if (z13) {
            volumeRow.tracking = z;
        }
        boolean z16 = true;
        enableVolumeRowViewsH(volumeRow, !z13);
        if (volumeRow.stream == 5 && (z9 || z10)) {
            z16 = z;
        }
        updateVolumeRowSliderH(volumeRow, z16, volumeRow.ss.muted ? z : volumeRow.ss.level);
    }

    private void updateVolumeRowTintH(VolumeRow volumeRow, boolean z) {
        if (z) {
            volumeRow.slider.requestFocus();
        }
    }

    private void updateVolumeRowSliderH(VolumeRow volumeRow, boolean z, int i) {
        int i2;
        volumeRow.slider.setEnabled(z);
        updateVolumeRowTintH(volumeRow, volumeRow.stream == this.mActiveStream);
        if (this.mExpanded) {
            this.mVolumeHeaderMsg.setVisibility(0);
        }
        if (volumeRow.tracking) {
            return;
        }
        int progress = volumeRow.slider.getProgress();
        int impliedLevel = getImpliedLevel(volumeRow.slider, progress);
        boolean z2 = volumeRow.view.getVisibility() == 0;
        boolean z3 = SystemClock.uptimeMillis() - volumeRow.userAttempt < 1000;
        this.mHandler.removeMessages(3, volumeRow);
        if (this.mShowing && z2 && z3) {
            LogUtil.normal(LogUtil.TAG_VOLUME, TAG, "inGracePeriod");
            H h = this.mHandler;
            h.sendMessageAtTime(h.obtainMessage(3, volumeRow), volumeRow.userAttempt + 1000);
            return;
        }
        if ((i == impliedLevel && this.mShowing && z2) || progress == (i2 = i * 100)) {
            return;
        }
        if (!this.mShowing || !z2) {
            if (volumeRow.anim != null) {
                volumeRow.anim.cancel();
            }
            volumeRow.slider.setProgress(i2, true);
            return;
        }
        if (volumeRow.stream == 2 || volumeRow.stream == 3 || volumeRow.stream == 4) {
            volumeRow.slider.setProgress(i2, true);
            return;
        }
        if (volumeRow.anim != null && volumeRow.anim.isRunning() && volumeRow.animTargetProgress == i2) {
            return;
        }
        if (volumeRow.anim == null) {
            volumeRow.anim = ObjectAnimator.ofInt(volumeRow.slider, NotificationCompat.CATEGORY_PROGRESS, progress, i2);
            volumeRow.anim.setInterpolator(new DecelerateInterpolator());
        } else {
            volumeRow.anim.cancel();
            volumeRow.anim.setIntValues(progress, i2);
        }
        volumeRow.animTargetProgress = i2;
        volumeRow.anim.setDuration(80L);
        volumeRow.anim.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void recheckH(VolumeRow volumeRow) {
        if (volumeRow == null) {
            LogUtil.internal(LogUtil.TAG_VOLUME, TAG, "recheckH ALL");
            trimObsoleteH();
            Iterator<VolumeRow> it = this.mRows.iterator();
            while (it.hasNext()) {
                updateVolumeRowH(it.next());
            }
            return;
        }
        LogUtil.internal(LogUtil.TAG_VOLUME, TAG, "recheckH " + volumeRow.stream);
        updateVolumeRowH(volumeRow);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setStreamImportantH(int i, boolean z) {
        for (VolumeRow volumeRow : this.mRows) {
            if (volumeRow.stream == i) {
                volumeRow.important = z;
                return;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showSafetyWarningH(int i) {
        if ((i & InputDeviceCompat.SOURCE_GAMEPAD) != 0 || this.mShowing) {
            synchronized (this.mSafetyWarningLock) {
                if (this.mSafetyWarning != null) {
                    return;
                }
                this.mSafetyWarning = new ColorSafetyWarningDialog(this.mContext, this.mController.getAudioManager()) { // from class: com.coloros.systemui.volume.ColorVolumeDialogImpl.5
                    @Override // com.coloros.systemui.volume.ColorSafetyWarningDialog
                    protected void cleanUp() {
                        synchronized (ColorVolumeDialogImpl.this.mSafetyWarningLock) {
                            ColorVolumeDialogImpl.this.mSafetyWarning = null;
                        }
                        ColorVolumeDialogImpl.this.recheckH(null);
                    }
                };
                this.mSafetyWarning.show();
                recheckH(null);
            }
        }
        rescheduleTimeoutH();
    }

    private String getStreamLabelH(ColorVolumeDialogController.StreamState streamState) {
        if (streamState == null) {
            return "";
        }
        if (streamState.remoteLabel != null) {
            return streamState.remoteLabel;
        }
        try {
            return this.mContext.getResources().getString(streamState.name);
        } catch (Resources.NotFoundException unused) {
            LogUtil.internal(LogUtil.TAG_VOLUME, TAG, "Can't find translation for stream " + streamState);
            return "";
        }
    }

    private Runnable getSinglePressFor(final ImageButton imageButton) {
        return new Runnable() { // from class: com.coloros.systemui.volume.-$$Lambda$ColorVolumeDialogImpl$Bq-jV16-YfPIi6_05uGxpVlfFFo
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$getSinglePressFor$10$ColorVolumeDialogImpl(imageButton);
            }
        };
    }

    public /* synthetic */ void lambda$getSinglePressFor$10$ColorVolumeDialogImpl(ImageButton imageButton) {
        if (imageButton != null) {
            imageButton.setPressed(true);
            imageButton.postOnAnimationDelayed(getSingleUnpressFor(imageButton), 200L);
        }
    }

    private Runnable getSingleUnpressFor(final ImageButton imageButton) {
        return new Runnable() { // from class: com.coloros.systemui.volume.-$$Lambda$ColorVolumeDialogImpl$u1QQVnV2RM-G7ktscyRgTQv_wBM
            @Override // java.lang.Runnable
            public final void run() {
                ColorVolumeDialogImpl.lambda$getSingleUnpressFor$11(imageButton);
            }
        };
    }

    static /* synthetic */ void lambda$getSingleUnpressFor$11(ImageButton imageButton) {
        if (imageButton != null) {
            imageButton.setPressed(false);
        }
    }

    private final class H extends Handler {
        private static final int DISMISS = 2;
        private static final int RECHECK = 3;
        private static final int RECHECK_ALL = 4;
        private static final int RESCHEDULE_TIMEOUT = 6;
        private static final int SET_STREAM_IMPORTANT = 5;
        private static final int SHOW = 1;
        private static final int STATE_CHANGED = 7;

        public H() {
            super(Looper.getMainLooper());
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            switch (message.what) {
                case 1:
                    ColorVolumeDialogImpl.this.showH(message.arg1);
                    break;
                case 2:
                    ColorVolumeDialogImpl.this.dismissH(message.arg1);
                    break;
                case 3:
                    ColorVolumeDialogImpl.this.recheckH((VolumeRow) message.obj);
                    break;
                case 4:
                    ColorVolumeDialogImpl.this.recheckH(null);
                    break;
                case 5:
                    ColorVolumeDialogImpl.this.setStreamImportantH(message.arg1, message.arg2 != 0);
                    break;
                case 6:
                    ColorVolumeDialogImpl.this.rescheduleTimeoutH();
                    break;
                case 7:
                    ColorVolumeDialogImpl colorVolumeDialogImpl = ColorVolumeDialogImpl.this;
                    colorVolumeDialogImpl.onStateChangedH(colorVolumeDialogImpl.mState);
                    break;
            }
        }
    }

    private final class CustomDialog extends Dialog implements DialogInterface {
        public CustomDialog(Context context) {
            super(context, R.style.qs_theme);
        }

        @Override // android.app.Dialog, android.view.Window.Callback
        public boolean dispatchTouchEvent(MotionEvent motionEvent) {
            ColorVolumeDialogImpl.this.rescheduleTimeoutH();
            return super.dispatchTouchEvent(motionEvent);
        }

        @Override // android.app.Dialog
        protected void onStart() {
            super.setCanceledOnTouchOutside(true);
            super.onStart();
        }

        @Override // android.app.Dialog
        protected void onStop() {
            super.onStop();
            ColorVolumeDialogImpl.this.mHandler.sendEmptyMessage(4);
        }

        @Override // android.app.Dialog
        public boolean onTouchEvent(MotionEvent motionEvent) {
            LogUtil.normal(LogUtil.TAG_VOLUME, ColorVolumeDialogImpl.TAG, "onTouchEvent: mDialog.isShowing: " + isShowing());
            if (!ColorVolumeDialogImpl.this.mShowing) {
                return false;
            }
            if (!ColorVolumeDialogImpl.this.mExpanded) {
                ColorVolumeDialogImpl colorVolumeDialogImpl = ColorVolumeDialogImpl.this;
                if (!colorVolumeDialogImpl.inRangeOfView(colorVolumeDialogImpl.mDialogView, motionEvent)) {
                    ColorVolumeDialogImpl.this.dismissH(1);
                    return true;
                }
            }
            if (!ColorVolumeDialogImpl.this.mExpanded) {
                return false;
            }
            ColorVolumeDialogImpl colorVolumeDialogImpl2 = ColorVolumeDialogImpl.this;
            if (colorVolumeDialogImpl2.inRangeOfView(colorVolumeDialogImpl2.mBackground, motionEvent)) {
                return false;
            }
            ColorVolumeDialogImpl.this.dismissH(1);
            return true;
        }

        @Override // android.app.Dialog, android.view.Window.Callback
        public boolean dispatchKeyEvent(KeyEvent keyEvent) {
            LogUtil.normal(LogUtil.TAG_VOLUME, ColorVolumeDialogImpl.TAG, "dispatchKeyEvent " + keyEvent.getKeyCode());
            if (keyEvent.getKeyCode() == 4 && ColorVolumeDialogImpl.this.mShowing) {
                ColorVolumeDialogImpl.this.dismissH(1);
                return true;
            }
            return super.dispatchKeyEvent(keyEvent);
        }
    }

    private final class VolumeSeekBarChangeListener implements SeekBar.OnSeekBarChangeListener {
        private long mAdjustCount;
        private final VolumeRow mRow;

        private VolumeSeekBarChangeListener(VolumeRow volumeRow) {
            this.mAdjustCount = 0L;
            this.mRow = volumeRow;
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onProgressChanged(SeekBar seekBar, int i, boolean z) {
            int i2;
            if (this.mRow.ss == null) {
                return;
            }
            LogUtil.normal(LogUtil.TAG_VOLUME, ColorVolumeDialogImpl.TAG, AudioSystem.streamToString(this.mRow.stream) + " onProgressChanged " + i + " fromUser=" + z);
            int impliedLevel = ColorVolumeDialogImpl.getImpliedLevel(seekBar, i);
            long jUptimeMillis = SystemClock.uptimeMillis() - this.mRow.userAttempt;
            LogUtil.internal(LogUtil.TAG_VOLUME, ColorVolumeDialogImpl.TAG, "mAdjustCount = " + this.mAdjustCount + " , delta = " + jUptimeMillis + " , mRow.userAttempt = " + this.mRow.userAttempt + " , userLevel = " + impliedLevel);
            if (!z || (this.mAdjustCount > 60 && this.mRow.stream == 2 && jUptimeMillis < 60 && this.mRow.ss.levelMin != impliedLevel && this.mRow.ss.levelMax != impliedLevel)) {
                LogUtil.internal(LogUtil.TAG_VOLUME, ColorVolumeDialogImpl.TAG, "onProgressChanged return ");
                return;
            }
            if (this.mRow.ss.levelMin > 0 && i < (i2 = this.mRow.ss.levelMin * 100)) {
                seekBar.setProgress(i2);
            }
            if (this.mRow.ss.level != impliedLevel || (this.mRow.ss.muted && impliedLevel > 0)) {
                this.mRow.userAttempt = SystemClock.uptimeMillis();
                LogUtil.internal(LogUtil.TAG_VOLUME, ColorVolumeDialogImpl.TAG, "onProgressChanged mRow.userAttempt = " + this.mRow.userAttempt);
                if (this.mRow.requestedLevel != impliedLevel) {
                    ColorVolumeDialogImpl.this.mController.setActiveStream(this.mRow.stream);
                    ColorVolumeDialogImpl.this.mController.setStreamVolume(this.mRow.stream, impliedLevel);
                    this.mRow.requestedLevel = impliedLevel;
                    this.mAdjustCount++;
                    Events.writeEvent(ColorVolumeDialogImpl.this.mContext, 9, Integer.valueOf(this.mRow.stream), Integer.valueOf(impliedLevel));
                }
            }
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onStartTrackingTouch(SeekBar seekBar) {
            LogUtil.normal(LogUtil.TAG_VOLUME, ColorVolumeDialogImpl.TAG, "onStartTrackingTouch " + this.mRow.stream);
            ColorVolumeDialogImpl.this.mController.setActiveStream(this.mRow.stream);
            this.mRow.tracking = true;
            seekBar.setThumb(ColorVolumeDialogImpl.this.mNewContext.getDrawable(R.drawable.systemui_icon_volume_progress_mouse));
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onStopTrackingTouch(SeekBar seekBar) {
            LogUtil.normal(LogUtil.TAG_VOLUME, ColorVolumeDialogImpl.TAG, "onStopTrackingTouch " + this.mRow.stream);
            int impliedLevel = ColorVolumeDialogImpl.getImpliedLevel(seekBar, seekBar.getProgress());
            LogUtil.normal(LogUtil.TAG_VOLUME, ColorVolumeDialogImpl.TAG, "onStopTrackingTouch userLevel = " + impliedLevel + " , mRow.ss.level = " + this.mRow.ss.level + " , mController.removeSetStreamMessage() = " + ColorVolumeDialogImpl.this.mController.removeSetStreamMessage(this.mRow.stream));
            if (ColorVolumeDialogImpl.this.mController.removeSetStreamMessage(this.mRow.stream) && impliedLevel == 0) {
                ColorVolumeDialogImpl.this.mController.setStreamVolume(this.mRow.stream, 1);
            }
            ColorVolumeDialogImpl.this.mController.setStreamVolume(this.mRow.stream, impliedLevel);
            this.mRow.tracking = false;
            this.mRow.userAttempt = SystemClock.uptimeMillis();
            LogUtil.internal(LogUtil.TAG_VOLUME, ColorVolumeDialogImpl.TAG, "onStopTrackingTouch mRow.userAttempt = " + this.mRow.userAttempt);
            this.mAdjustCount = 0L;
            Events.writeEvent(ColorVolumeDialogImpl.this.mContext, 16, Integer.valueOf(this.mRow.stream), Integer.valueOf(impliedLevel));
            if (this.mRow.ss.level != impliedLevel) {
                ColorVolumeDialogImpl.this.mHandler.sendMessageDelayed(ColorVolumeDialogImpl.this.mHandler.obtainMessage(3, this.mRow), 1000L);
            }
            seekBar.setThumb(ColorVolumeDialogImpl.this.mNewContext.getDrawable(R.drawable.volume_seekbar_thumb_unpressed));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    final class Accessibility extends View.AccessibilityDelegate {
        private boolean mFeedbackEnabled;
        private final AccessibilityManager.AccessibilityServicesStateChangeListener mListener;

        private Accessibility() {
            this.mFeedbackEnabled = false;
            this.mListener = new AccessibilityManager.AccessibilityServicesStateChangeListener() { // from class: com.coloros.systemui.volume.-$$Lambda$ColorVolumeDialogImpl$Accessibility$u06-fCKCI8QQZc8zBaYVttDC7Y0
                @Override // android.view.accessibility.AccessibilityManager.AccessibilityServicesStateChangeListener
                public final void onAccessibilityServicesStateChanged(AccessibilityManager accessibilityManager) {
                    this.f$0.lambda$new$0$ColorVolumeDialogImpl$Accessibility(accessibilityManager);
                }
            };
        }

        public void init() {
            ColorVolumeDialogImpl.this.mDialogView.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() { // from class: com.coloros.systemui.volume.ColorVolumeDialogImpl.Accessibility.1
                @Override // android.view.View.OnAttachStateChangeListener
                public void onViewDetachedFromWindow(View view) {
                    LogUtil.normal(LogUtil.TAG_VOLUME, ColorVolumeDialogImpl.TAG, "onViewDetachedFromWindow");
                }

                @Override // android.view.View.OnAttachStateChangeListener
                public void onViewAttachedToWindow(View view) {
                    LogUtil.normal(LogUtil.TAG_VOLUME, ColorVolumeDialogImpl.TAG, "onViewAttachedToWindow");
                    Accessibility.this.updateFeedbackEnabled();
                }
            });
            ColorVolumeDialogImpl.this.mDialogView.setAccessibilityDelegate(this);
            ColorVolumeDialogImpl.this.mAccessibilityMgr.addCallback(this.mListener);
            updateFeedbackEnabled();
        }

        public void destroy() {
            ColorVolumeDialogImpl.this.mAccessibilityMgr.removeCallback(this.mListener);
        }

        @Override // android.view.View.AccessibilityDelegate
        public boolean dispatchPopulateAccessibilityEvent(View view, AccessibilityEvent accessibilityEvent) {
            accessibilityEvent.getText().add(ColorVolumeDialogImpl.this.composeWindowTitle());
            return true;
        }

        @Override // android.view.View.AccessibilityDelegate
        public boolean onRequestSendAccessibilityEvent(ViewGroup viewGroup, View view, AccessibilityEvent accessibilityEvent) {
            ColorVolumeDialogImpl.this.rescheduleTimeoutH();
            return super.onRequestSendAccessibilityEvent(viewGroup, view, accessibilityEvent);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void updateFeedbackEnabled() {
            this.mFeedbackEnabled = computeFeedbackEnabled();
            LogUtil.normal(LogUtil.TAG_VOLUME, ColorVolumeDialogImpl.TAG, " updateFeedbackEnabled " + this.mFeedbackEnabled);
        }

        private boolean computeFeedbackEnabled() {
            for (AccessibilityServiceInfo accessibilityServiceInfo : ColorVolumeDialogImpl.this.mAccessibilityMgr.getEnabledAccessibilityServiceList(-1)) {
                if (accessibilityServiceInfo.feedbackType != 0 && accessibilityServiceInfo.feedbackType != 16) {
                    LogUtil.normal(LogUtil.TAG_VOLUME, ColorVolumeDialogImpl.TAG, " asi compnonentName= " + accessibilityServiceInfo.getComponentName());
                    return true;
                }
            }
            return false;
        }

        public /* synthetic */ void lambda$new$0$ColorVolumeDialogImpl$Accessibility(AccessibilityManager accessibilityManager) {
            updateFeedbackEnabled();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    static class VolumeRow {
        private ObjectAnimator anim;
        private int animTargetProgress;
        private ColorStateList cachedTint;
        private boolean defaultStream;
        private FrameLayout dndIcon;
        private ImageButton icon;
        private int iconMuteRes;
        private int iconRes;
        private int iconState;
        private boolean important;
        private int lastAudibleLevel;
        private int requestedLevel;
        private SeekBar slider;
        private View slider_linear;
        private ColorVolumeDialogController.StreamState ss;
        private int stream;
        private boolean tracking;
        private long userAttempt;
        private View view;

        private VolumeRow() {
            this.requestedLevel = -1;
            this.lastAudibleLevel = 1;
        }
    }

    private String getVolumeName(int i) {
        if (i == 0) {
            return this.mContext.getString(R.string.voice_volume);
        }
        if (i == 1) {
            return this.mContext.getString(R.string.system_volume);
        }
        if (i == 2) {
            return this.mContext.getString(R.string.ring_volume);
        }
        if (i == 3) {
            return this.mContext.getString(R.string.media_volume);
        }
        if (i == 4) {
            return this.mContext.getString(R.string.alarm_volume);
        }
        if (i == 5) {
            return this.mContext.getString(R.string.notification_volume);
        }
        if (i != 10) {
            return null;
        }
        return this.mContext.getString(R.string.accessibility_volume);
    }

    private int ringerResource() {
        return Settings.System.getIntForUser(this.mContext.getContentResolver(), "vibrate_when_ringing", 0, -2) != 0 ? R.drawable.systemui_icon_volume_ringer_vibrate : R.drawable.systemui_icon_volume_ringer;
    }

    private int dp2Px(float f) {
        this.mScale = this.mNewContext.getResources().getDisplayMetrics().density;
        return (int) ((f * this.mScale) + 0.5f);
    }

    private void resetDensity() {
        if (this.mInitialDisplayDensity <= 0) {
            try {
                this.mInitialDisplayDensity = WindowManagerGlobal.getWindowManagerService().getInitialDisplayDensity(0);
            } catch (Exception e) {
                LogUtil.internal(LogUtil.TAG_VOLUME, TAG, "setDefaultDisplay getInitialDisplayDensity, e " + e);
                this.mInitialDisplayDensity = this.DIALOG_DENSITY_DPI;
            }
        }
        Configuration configuration = this.mNewContext.getResources().getConfiguration();
        DisplayMetrics displayMetrics = this.mContext.getResources().getDisplayMetrics();
        DisplayMetrics displayMetrics2 = this.mNewContext.getResources().getDisplayMetrics();
        int i = displayMetrics.densityDpi;
        int i2 = this.mInitialDisplayDensity;
        if (i < i2) {
            i2 = displayMetrics.densityDpi;
        }
        configuration.densityDpi = i2;
        this.mNewContext.getResources().updateConfiguration(configuration, displayMetrics2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateOrientation() {
        try {
            Configuration configuration = this.mContext.getResources().getConfiguration();
            if (configuration == null) {
                return;
            } else {
                this.mOri = configuration.orientation;
            }
        } catch (Exception e) {
            LogUtil.internal(LogUtil.TAG_VOLUME, TAG, "updateOrientation e " + e);
            this.mOri = 0;
        }
        Configuration configuration2 = this.mNewContext.getResources().getConfiguration();
        configuration2.orientation = this.mOri;
        this.mNewContext.getResources().updateConfiguration(configuration2, this.mNewContext.getResources().getDisplayMetrics());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean inRangeOfView(View view, MotionEvent motionEvent) {
        if (view == null) {
            return false;
        }
        int[] iArr = new int[2];
        view.getLocationOnScreen(iArr);
        int i = iArr[0];
        int i2 = iArr[1];
        return motionEvent.getRawX() >= ((float) i) && motionEvent.getRawX() <= ((float) (i + view.getWidth())) && motionEvent.getRawY() >= ((float) i2) && motionEvent.getRawY() <= ((float) (i2 + view.getHeight()));
    }

    private int updateRealmeRingerMode() {
        if (this.mState.ringerModeInternal == 2) {
            return 1;
        }
        return this.mState.ringerModeInternal == 1 ? 0 : 2;
    }
}
