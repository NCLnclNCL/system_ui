package com.android.systemui.statusbar.phone;

import android.app.ActivityOptions;
import android.app.ActivityTaskManager;
import android.app.IApplicationThread;
import android.app.ProfilerInfo;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Configuration;
import android.graphics.drawable.Drawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.os.UserHandle;
import android.telecom.TelecomManager;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import com.android.internal.annotations.VisibleForTesting;
import com.android.internal.widget.LockPatternUtils;
import com.android.keyguard.EmergencyCarrierArea;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.keyguard.KeyguardUpdateMonitorCallback;
import com.android.systemui.ActivityIntentHelper;
import com.android.systemui.Dependency;
import com.android.systemui.Interpolators;
import com.android.systemui.R;
import com.android.systemui.assist.AssistManager;
import com.android.systemui.doze.util.BurnInHelperKt;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.plugins.IntentButtonProvider;
import com.android.systemui.statusbar.KeyguardAffordanceView;
import com.android.systemui.statusbar.policy.AccessibilityController;
import com.android.systemui.statusbar.policy.ExtensionController;
import com.android.systemui.statusbar.policy.FlashlightController;
import com.android.systemui.statusbar.policy.PreviewInflater;
import com.android.systemui.tuner.LockscreenFragment;
import com.android.systemui.tuner.TunerService;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.ResourceUtil;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.common.observer.ChildrenModeObserver;
import com.coloros.systemui.common.observer.SuperPowerSaveSettingsObserver;
import com.coloros.systemui.keyguard.charginganim.ChargingAnimationImpl;
import com.coloros.systemui.keyguard.customize.KeyguardCustomizeManager;
import com.coloros.systemui.keyguard.security.verify.KeyguardVerifyManager;
import com.coloros.systemui.keyguard.util.KeyguardThreadUtil;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.view.KeyguardCameraView;
import com.coloros.systemui.keyguard.view.KeyguardGlideTipView;
import java.util.function.Consumer;
import java.util.function.Supplier;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardBottomAreaView extends FrameLayout implements View.OnClickListener, UnlockMethodCache.OnUnlockMethodChangedListener, AccessibilityController.AccessibilityStateChangedCallback {
    public static final String CAMERA_LAUNCH_SOURCE_AFFORDANCE = "lockscreen_affordance";
    public static final String CAMERA_LAUNCH_SOURCE_LIFT_TRIGGER = "lift_to_launch_ml";
    public static final String CAMERA_LAUNCH_SOURCE_POWER_DOUBLE_TAP = "power_double_tap";
    public static final String CAMERA_LAUNCH_SOURCE_WIGGLE = "wiggle_gesture";
    private static final int DOZE_ANIMATION_ELEMENT_DURATION = 250;
    private static final int DOZE_ANIMATION_STAGGER_DELAY = 48;
    public static final String EXTRA_CAMERA_LAUNCH_SOURCE = "com.android.systemui.camera_launch_source";
    private static final String LEFT_BUTTON_PLUGIN = "com.android.systemui.action.PLUGIN_LOCKSCREEN_LEFT_BUTTON";
    private static final String RIGHT_BUTTON_PLUGIN = "com.android.systemui.action.PLUGIN_LOCKSCREEN_RIGHT_BUTTON";
    static final String TAG = "StatusBar/KeyguardBottomAreaView";
    private AccessibilityController mAccessibilityController;
    private View.AccessibilityDelegate mAccessibilityDelegate;
    private ActivityIntentHelper mActivityIntentHelper;
    private ActivityStarter mActivityStarter;
    private KeyguardAffordanceHelper mAffordanceHelper;
    private AssistManager mAssistManager;
    private int mBurnInXOffset;
    private int mBurnInYOffset;
    private View mCameraPreview;
    private ViewGroup mChargingAnimLayoutContainer;
    private ChargingAnimationImpl mChargingAnimationImpl;
    private float mDarkAmount;
    private final BroadcastReceiver mDevicePolicyReceiver;
    private boolean mDozing;
    private EmergencyCarrierArea mEmergencyCarrierArea;
    private TextView mEnterpriseDisclosure;
    private FlashlightController mFlashlightController;
    private ViewGroup mIndicationArea;
    private int mIndicationBottomMargin;
    private TextView mIndicationText;
    private KeyguardGlideTipView mKeyguardGlideTipView;
    private boolean mLaunchingAffordance;
    private KeyguardAffordanceView mLeftAffordanceView;
    private Drawable mLeftAssistIcon;
    private IntentButtonProvider.IntentButton mLeftButton;
    private String mLeftButtonStr;
    private ExtensionController.Extension<IntentButtonProvider.IntentButton> mLeftExtension;
    private boolean mLeftIsVoiceAssist;
    private View mLeftPreview;
    private LockPatternUtils mLockPatternUtils;
    private ViewGroup mOverlayContainer;
    private ViewGroup mPreviewContainer;
    private PreviewInflater mPreviewInflater;
    private boolean mPrewarmBound;
    private final ServiceConnection mPrewarmConnection;
    private Messenger mPrewarmMessenger;
    private KeyguardCameraView mRightAffordanceView;
    private IntentButtonProvider.IntentButton mRightButton;
    private String mRightButtonStr;
    private ExtensionController.Extension<IntentButtonProvider.IntentButton> mRightExtension;
    private StatusBar mStatusBar;
    private UnlockMethodCache mUnlockMethodCache;
    private final KeyguardUpdateMonitorCallback mUpdateMonitorCallback;
    private boolean mUserSetupComplete;
    private static final Intent SECURE_CAMERA_INTENT = new Intent("android.media.action.STILL_IMAGE_CAMERA_SECURE").addFlags(8388608).putExtra("comeFrom", "SecureKeyguard");
    public static final Intent INSECURE_CAMERA_INTENT = new Intent("android.media.action.STILL_IMAGE_CAMERA").putExtra("comeFrom", LogUtil.TAG_KEYGUARD);
    private static final Intent PHONE_INTENT = new Intent("android.intent.action.DIAL");

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isSuccessfulLaunch(int i) {
        return i == 0 || i == 3 || i == 2;
    }

    @Override // android.view.View
    public boolean hasOverlappingRendering() {
        return false;
    }

    public KeyguardBottomAreaView(Context context) {
        this(context, null);
    }

    public KeyguardBottomAreaView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public KeyguardBottomAreaView(Context context, AttributeSet attributeSet, int i) {
        this(context, attributeSet, i, 0);
    }

    public KeyguardBottomAreaView(Context context, AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i, i2);
        this.mPrewarmConnection = new ServiceConnection() { // from class: com.android.systemui.statusbar.phone.KeyguardBottomAreaView.1
            @Override // android.content.ServiceConnection
            public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
                KeyguardBottomAreaView.this.mPrewarmMessenger = new Messenger(iBinder);
            }

            @Override // android.content.ServiceConnection
            public void onServiceDisconnected(ComponentName componentName) {
                KeyguardBottomAreaView.this.mPrewarmMessenger = null;
            }
        };
        this.mRightButton = new DefaultRightButton();
        this.mLeftButton = new DefaultLeftButton();
        this.mAccessibilityDelegate = new View.AccessibilityDelegate() { // from class: com.android.systemui.statusbar.phone.KeyguardBottomAreaView.2
            @Override // android.view.View.AccessibilityDelegate
            public void onInitializeAccessibilityNodeInfo(View view, AccessibilityNodeInfo accessibilityNodeInfo) {
                String string;
                super.onInitializeAccessibilityNodeInfo(view, accessibilityNodeInfo);
                if (view != KeyguardBottomAreaView.this.mRightAffordanceView) {
                    if (view != KeyguardBottomAreaView.this.mLeftAffordanceView) {
                        string = null;
                    } else if (KeyguardBottomAreaView.this.mLeftIsVoiceAssist) {
                        string = KeyguardBottomAreaView.this.getResources().getString(R.string.voice_assist_label);
                    } else {
                        string = KeyguardBottomAreaView.this.getResources().getString(R.string.phone_label);
                    }
                } else {
                    string = KeyguardBottomAreaView.this.getResources().getString(R.string.camera_label);
                }
                accessibilityNodeInfo.addAction(new AccessibilityNodeInfo.AccessibilityAction(16, string));
            }

            @Override // android.view.View.AccessibilityDelegate
            public boolean performAccessibilityAction(View view, int i3, Bundle bundle) {
                if (i3 == 16) {
                    if (view != KeyguardBottomAreaView.this.mRightAffordanceView) {
                        if (view == KeyguardBottomAreaView.this.mLeftAffordanceView) {
                            KeyguardBottomAreaView.this.launchLeftAffordance();
                            return true;
                        }
                    } else {
                        KeyguardBottomAreaView.this.launchCamera(KeyguardBottomAreaView.CAMERA_LAUNCH_SOURCE_AFFORDANCE);
                        return true;
                    }
                }
                return super.performAccessibilityAction(view, i3, bundle);
            }
        };
        this.mDevicePolicyReceiver = new BroadcastReceiver() { // from class: com.android.systemui.statusbar.phone.KeyguardBottomAreaView.7
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context2, Intent intent) {
                KeyguardBottomAreaView.this.post(new Runnable() { // from class: com.android.systemui.statusbar.phone.KeyguardBottomAreaView.7.1
                    @Override // java.lang.Runnable
                    public void run() {
                        KeyguardBottomAreaView.this.lambda$onAttachedToWindow$6$KeyguardBottomAreaView();
                    }
                });
            }
        };
        this.mUpdateMonitorCallback = new AnonymousClass8();
    }

    public void initFrom(KeyguardBottomAreaView keyguardBottomAreaView) {
        setStatusBar(keyguardBottomAreaView.mStatusBar);
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mLockPatternUtils = new LockPatternUtils(this.mContext);
        this.mPreviewInflater = new PreviewInflater(this.mContext, new LockPatternUtils(this.mContext), new ActivityIntentHelper(this.mContext));
        this.mPreviewContainer = (ViewGroup) findViewById(R.id.preview_container);
        this.mEmergencyCarrierArea = (EmergencyCarrierArea) findViewById(R.id.keyguard_selector_fade_container);
        this.mOverlayContainer = (ViewGroup) findViewById(R.id.overlay_container);
        this.mRightAffordanceView = (KeyguardCameraView) findViewById(R.id.camera_button);
        this.mLeftAffordanceView = (KeyguardAffordanceView) findViewById(R.id.left_button);
        this.mIndicationArea = (ViewGroup) findViewById(R.id.keyguard_indication_area);
        this.mEnterpriseDisclosure = (TextView) findViewById(R.id.keyguard_indication_enterprise_disclosure);
        this.mIndicationText = (TextView) findViewById(R.id.keyguard_indication_text);
        this.mIndicationBottomMargin = getResources().getDimensionPixelSize(R.dimen.keyguard_indication_margin_bottom);
        this.mBurnInYOffset = getResources().getDimensionPixelSize(R.dimen.default_burn_in_prevention_offset);
        lambda$onAttachedToWindow$6$KeyguardBottomAreaView();
        this.mUnlockMethodCache = UnlockMethodCache.getInstance(getContext());
        setClipChildren(false);
        setClipToPadding(false);
        inflateCameraPreview();
        this.mRightAffordanceView.setOnClickListener(this);
        this.mLeftAffordanceView.setOnClickListener(this);
        initAccessibility();
        this.mActivityStarter = (ActivityStarter) Dependency.get(ActivityStarter.class);
        this.mFlashlightController = (FlashlightController) Dependency.get(FlashlightController.class);
        this.mAccessibilityController = (AccessibilityController) Dependency.get(AccessibilityController.class);
        this.mAssistManager = (AssistManager) Dependency.get(AssistManager.class);
        this.mActivityIntentHelper = new ActivityIntentHelper(getContext());
        updateLeftAffordance();
        if (KeyguardFeatureOption.isSupportChargingAnimation()) {
            this.mChargingAnimationImpl = ChargingAnimationImpl.getInstance(getContext());
            this.mChargingAnimLayoutContainer = (ViewGroup) findViewById(R.id.charging_anim_layout_container);
            this.mChargingAnimationImpl.setChargingAnimLayoutContainer(this.mChargingAnimLayoutContainer);
        }
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mKeyguardGlideTipView = (KeyguardGlideTipView) findViewById(R.id.keyguard_glide_tip_view);
            this.mKeyguardGlideTipView.setKeyguardBottomAreaView(this);
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.mUnlockMethodCache.addListener(this);
        this.mAccessibilityController.addStateChangedCallback(this);
        this.mRightExtension = ((ExtensionController) Dependency.get(ExtensionController.class)).newExtension(IntentButtonProvider.IntentButton.class).withPlugin(IntentButtonProvider.class, RIGHT_BUTTON_PLUGIN, new ExtensionController.PluginConverter() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$KeyguardBottomAreaView$g4KaNPI9kzVsHrOlMY-mA_f9J2Y
            @Override // com.android.systemui.statusbar.policy.ExtensionController.PluginConverter
            public final Object getInterfaceFromPlugin(Object obj) {
                return ((IntentButtonProvider) obj).getIntentButton();
            }
        }).withTunerFactory(new LockscreenFragment.LockButtonFactory(this.mContext, LockscreenFragment.LOCKSCREEN_RIGHT_BUTTON)).withDefault(new Supplier() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$KeyguardBottomAreaView$41MKD52m3LHIf9RRtKFf6LfUif0
            @Override // java.util.function.Supplier
            public final Object get() {
                return this.f$0.lambda$onAttachedToWindow$1$KeyguardBottomAreaView();
            }
        }).withCallback(new Consumer() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$KeyguardBottomAreaView$Z_R5g5wpXUcfPYLHCfZHekG4xK0
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                this.f$0.lambda$onAttachedToWindow$2$KeyguardBottomAreaView((IntentButtonProvider.IntentButton) obj);
            }
        }).build();
        this.mLeftExtension = ((ExtensionController) Dependency.get(ExtensionController.class)).newExtension(IntentButtonProvider.IntentButton.class).withPlugin(IntentButtonProvider.class, LEFT_BUTTON_PLUGIN, new ExtensionController.PluginConverter() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$KeyguardBottomAreaView$Eh9_ou4HbbT4H4ZFilpDDtanY4k
            @Override // com.android.systemui.statusbar.policy.ExtensionController.PluginConverter
            public final Object getInterfaceFromPlugin(Object obj) {
                return ((IntentButtonProvider) obj).getIntentButton();
            }
        }).withTunerFactory(new LockscreenFragment.LockButtonFactory(this.mContext, LockscreenFragment.LOCKSCREEN_LEFT_BUTTON)).withDefault(new Supplier() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$KeyguardBottomAreaView$W-hTEBW5YZVW2MsKtz0LzBCynHY
            @Override // java.util.function.Supplier
            public final Object get() {
                return this.f$0.lambda$onAttachedToWindow$4$KeyguardBottomAreaView();
            }
        }).withCallback(new Consumer() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$KeyguardBottomAreaView$owXxFBBnubMOAUdfyf5a48bf-Zo
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                this.f$0.lambda$onAttachedToWindow$5$KeyguardBottomAreaView((IntentButtonProvider.IntentButton) obj);
            }
        }).build();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.app.action.DEVICE_POLICY_MANAGER_STATE_CHANGED");
        getContext().registerReceiverAsUser(this.mDevicePolicyReceiver, UserHandle.ALL, intentFilter, null, null);
        KeyguardUpdateMonitor.getInstance(this.mContext).lambda$registerCallback$4$KeyguardUpdateMonitor(this.mUpdateMonitorCallback);
        if (KeyguardFeatureOption.isSupportChargingAnimation()) {
            this.mChargingAnimationImpl.onAttachedToWindow();
        }
        if (KeyguardCustomizeManager.getInstance().isCustomVersion()) {
            KeyguardCustomizeManager.getInstance().addOnDisableCameraChangeListener(new KeyguardCustomizeManager.OnPropertyChangeListener() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$KeyguardBottomAreaView$0GFwakdftJIrvthuVGtZnOvwz7k
                @Override // com.coloros.systemui.keyguard.customize.KeyguardCustomizeManager.OnPropertyChangeListener
                public final void onChange() {
                    this.f$0.lambda$onAttachedToWindow$6$KeyguardBottomAreaView();
                }
            });
        }
    }

    public /* synthetic */ IntentButtonProvider.IntentButton lambda$onAttachedToWindow$1$KeyguardBottomAreaView() {
        return new DefaultRightButton();
    }

    public /* synthetic */ IntentButtonProvider.IntentButton lambda$onAttachedToWindow$4$KeyguardBottomAreaView() {
        return new DefaultLeftButton();
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.mUnlockMethodCache.removeListener(this);
        this.mAccessibilityController.removeStateChangedCallback(this);
        this.mRightExtension.destroy();
        this.mLeftExtension.destroy();
        getContext().unregisterReceiver(this.mDevicePolicyReceiver);
        KeyguardUpdateMonitor.getInstance(this.mContext).lambda$removeCallback$3$KeyguardUpdateMonitor(this.mUpdateMonitorCallback);
        if (KeyguardFeatureOption.isSupportChargingAnimation()) {
            this.mChargingAnimationImpl.onDetachedFromWindow();
        }
    }

    private void initAccessibility() {
        this.mLeftAffordanceView.setAccessibilityDelegate(this.mAccessibilityDelegate);
        this.mRightAffordanceView.setAccessibilityDelegate(this.mAccessibilityDelegate);
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        this.mIndicationBottomMargin = getResources().getDimensionPixelSize(R.dimen.keyguard_indication_margin_bottom);
        this.mBurnInYOffset = getResources().getDimensionPixelSize(R.dimen.default_burn_in_prevention_offset);
        ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) this.mIndicationArea.getLayoutParams();
        int i = marginLayoutParams.bottomMargin;
        int i2 = this.mIndicationBottomMargin;
        if (i != i2) {
            marginLayoutParams.bottomMargin = i2;
            this.mIndicationArea.setLayoutParams(marginLayoutParams);
        }
        this.mEnterpriseDisclosure.setTextSize(0, getResources().getDimensionPixelSize(ResourceUtil.android_dimen_text_size_small_material));
        this.mIndicationText.setTextSize(0, getResources().getDimensionPixelSize(ResourceUtil.android_dimen_text_size_small_material));
        ViewGroup.LayoutParams layoutParams = this.mRightAffordanceView.getLayoutParams();
        layoutParams.width = getResources().getDimensionPixelSize(R.dimen.keyguard_affordance_width);
        layoutParams.height = getResources().getDimensionPixelSize(R.dimen.keyguard_affordance_height);
        this.mRightAffordanceView.setLayoutParams(layoutParams);
        updateRightAffordanceIcon();
        ViewGroup.LayoutParams layoutParams2 = this.mLeftAffordanceView.getLayoutParams();
        layoutParams2.width = getResources().getDimensionPixelSize(R.dimen.keyguard_affordance_width);
        layoutParams2.height = getResources().getDimensionPixelSize(R.dimen.keyguard_affordance_height);
        this.mLeftAffordanceView.setLayoutParams(layoutParams2);
        updateLeftAffordanceIcon();
    }

    private void updateRightAffordanceIcon() {
        ViewGroup.LayoutParams layoutParams = this.mRightAffordanceView.getLayoutParams();
        Context contextUpdateDisplayConfiguration = KeyguardUtils.updateDisplayConfiguration(this.mContext);
        layoutParams.width = contextUpdateDisplayConfiguration.getResources().getDimensionPixelSize(R.dimen.keyguard_affordance_width);
        layoutParams.height = contextUpdateDisplayConfiguration.getResources().getDimensionPixelSize(R.dimen.keyguard_affordance_height);
        this.mRightAffordanceView.setLayoutParams(layoutParams);
        this.mRightAffordanceView.setScaleType(ImageView.ScaleType.CENTER);
        IntentButtonProvider.IntentButton.IconState icon = this.mRightButton.getIcon();
        lambda$onAttachedToWindow$6$KeyguardBottomAreaView();
        if (icon.drawable != this.mRightAffordanceView.getDrawable() || icon.tint != this.mRightAffordanceView.shouldTint()) {
            this.mRightAffordanceView.setImageDrawable(icon.drawable, icon.tint);
        }
        this.mRightAffordanceView.setContentDescription(icon.contentDescription);
    }

    public void setStatusBar(StatusBar statusBar) {
        this.mStatusBar = statusBar;
        lambda$onAttachedToWindow$6$KeyguardBottomAreaView();
        KeyguardGlideTipView keyguardGlideTipView = this.mKeyguardGlideTipView;
        if (keyguardGlideTipView != null) {
            keyguardGlideTipView.setStatusBar(this.mStatusBar);
        }
    }

    public void setAffordanceHelper(KeyguardAffordanceHelper keyguardAffordanceHelper) {
        this.mAffordanceHelper = keyguardAffordanceHelper;
    }

    public void setUserSetupComplete(boolean z) {
        this.mUserSetupComplete = z;
        lambda$onAttachedToWindow$6$KeyguardBottomAreaView();
        updateLeftAffordanceIcon();
    }

    private Intent getCameraIntent() {
        return this.mRightButton.getIntent();
    }

    public ResolveInfo resolveCameraIntent() {
        return this.mContext.getPackageManager().resolveActivityAsUser(getCameraIntent(), 65536, KeyguardUpdateMonitor.getCurrentUser());
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: updateCameraVisibility, reason: merged with bridge method [inline-methods] */
    public void lambda$onAttachedToWindow$6$KeyguardBottomAreaView() {
        if (this.mRightAffordanceView == null) {
            return;
        }
        boolean z = ColorOSFeatureOption.isColorOSStyle() && (ChildrenModeObserver.getInstance().isChildrenMode() || SuperPowerSaveSettingsObserver.getInstance().isSuperPowerSaveState());
        boolean zNeedDisableCamera = KeyguardCustomizeManager.getInstance().needDisableCamera();
        if (z || zNeedDisableCamera) {
            this.mRightAffordanceView.setVisibility(8);
        } else {
            this.mRightAffordanceView.setVisibility((this.mDozing || !this.mRightButton.getIcon().isVisible) ? 8 : 0);
        }
    }

    public void setLeftAssistIcon(Drawable drawable) {
        this.mLeftAssistIcon = drawable;
        updateLeftAffordanceIcon();
    }

    private void updateLeftAffordanceIcon() {
        IntentButtonProvider.IntentButton.IconState icon = this.mLeftButton.getIcon();
        this.mLeftAffordanceView.setVisibility((this.mDozing || !icon.isVisible) ? 8 : 0);
        if (icon.drawable != this.mLeftAffordanceView.getDrawable() || icon.tint != this.mLeftAffordanceView.shouldTint()) {
            this.mLeftAffordanceView.setImageDrawable(icon.drawable, icon.tint);
        }
        this.mLeftAffordanceView.setContentDescription(icon.contentDescription);
    }

    public boolean isLeftVoiceAssist() {
        return this.mLeftIsVoiceAssist;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isPhoneVisible() {
        PackageManager packageManager = this.mContext.getPackageManager();
        return packageManager.hasSystemFeature("android.hardware.telephony") && packageManager.resolveActivity(PHONE_INTENT, 0) != null;
    }

    @Override // com.android.systemui.statusbar.policy.AccessibilityController.AccessibilityStateChangedCallback
    public void onStateChanged(boolean z, boolean z2) {
        this.mRightAffordanceView.setClickable(z2);
        this.mLeftAffordanceView.setClickable(z2);
        this.mRightAffordanceView.setFocusable(z);
        this.mLeftAffordanceView.setFocusable(z);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (view == this.mRightAffordanceView) {
            launchCamera(CAMERA_LAUNCH_SOURCE_AFFORDANCE);
        } else if (view == this.mLeftAffordanceView) {
            launchLeftAffordance();
        }
    }

    public void bindCameraPrewarmService() {
        String string;
        ActivityInfo targetActivityInfo = this.mActivityIntentHelper.getTargetActivityInfo(getCameraIntent(), KeyguardUpdateMonitor.getCurrentUser(), true);
        if (targetActivityInfo == null || targetActivityInfo.metaData == null || (string = targetActivityInfo.metaData.getString("android.media.still_image_camera_preview_service")) == null) {
            return;
        }
        Intent intent = new Intent();
        intent.setClassName(targetActivityInfo.packageName, string);
        intent.setAction("android.service.media.CameraPrewarmService.ACTION_PREWARM");
        try {
            if (getContext().bindServiceAsUser(intent, this.mPrewarmConnection, 67108865, new UserHandle(-2))) {
                this.mPrewarmBound = true;
            }
        } catch (SecurityException e) {
            Log.w(TAG, "Unable to bind to prewarm service package=" + targetActivityInfo.packageName + " class=" + string, e);
        }
    }

    public void unbindCameraPrewarmService(boolean z) {
        if (this.mPrewarmBound) {
            Messenger messenger = this.mPrewarmMessenger;
            if (messenger != null && z) {
                try {
                    messenger.send(Message.obtain((Handler) null, 1));
                } catch (RemoteException e) {
                    Log.w(TAG, "Error sending camera fired message", e);
                }
            }
            this.mContext.unbindService(this.mPrewarmConnection);
            this.mPrewarmBound = false;
        }
    }

    /* JADX WARN: Type inference failed for: r4v4, types: [com.android.systemui.statusbar.phone.KeyguardBottomAreaView$3] */
    public void launchCamera(String str) {
        final Intent cameraIntent = getCameraIntent();
        cameraIntent.putExtra(EXTRA_CAMERA_LAUNCH_SOURCE, str);
        boolean zWouldLaunchResolverActivity = this.mActivityIntentHelper.wouldLaunchResolverActivity(cameraIntent, KeyguardUpdateMonitor.getCurrentUser());
        launchAffordance();
        if (cameraIntent == SECURE_CAMERA_INTENT && !zWouldLaunchResolverActivity) {
            new AsyncTask<Void, Void, Void>() { // from class: com.android.systemui.statusbar.phone.KeyguardBottomAreaView.3
                /* JADX INFO: Access modifiers changed from: protected */
                @Override // android.os.AsyncTask
                public Void doInBackground(Void... voidArr) {
                    if (cameraIntent == null) {
                        return null;
                    }
                    int iStartActivityAsUser = -96;
                    ActivityOptions activityOptionsMakeBasic = ActivityOptions.makeBasic();
                    activityOptionsMakeBasic.setDisallowEnterPictureInPictureWhileLaunching(true);
                    activityOptionsMakeBasic.setRotationAnimationHint(3);
                    try {
                        cameraIntent.addFlags(67108864);
                        iStartActivityAsUser = ActivityTaskManager.getService().startActivityAsUser((IApplicationThread) null, KeyguardBottomAreaView.this.mContext.getBasePackageName(), cameraIntent, cameraIntent.resolveTypeIfNeeded(KeyguardBottomAreaView.this.mContext.getContentResolver()), (IBinder) null, (String) null, 0, 268435456, (ProfilerInfo) null, activityOptionsMakeBasic.toBundle(), UserHandle.CURRENT.getIdentifier());
                    } catch (RemoteException e) {
                        Log.w(KeyguardBottomAreaView.TAG, "Unable to start camera activity", e);
                    }
                    final boolean zIsSuccessfulLaunch = KeyguardBottomAreaView.isSuccessfulLaunch(iStartActivityAsUser);
                    KeyguardBottomAreaView.this.post(new Runnable() { // from class: com.android.systemui.statusbar.phone.KeyguardBottomAreaView.3.1
                        @Override // java.lang.Runnable
                        public void run() {
                            KeyguardBottomAreaView.this.unbindCameraPrewarmService(zIsSuccessfulLaunch);
                        }
                    });
                    return null;
                }
            }.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, new Void[0]);
        } else {
            this.mActivityStarter.startActivity(cameraIntent, false, new ActivityStarter.Callback() { // from class: com.android.systemui.statusbar.phone.KeyguardBottomAreaView.4
                @Override // com.android.systemui.plugins.ActivityStarter.Callback
                public void onActivityStarted(int i) {
                    KeyguardBottomAreaView.this.unbindCameraPrewarmService(KeyguardBottomAreaView.isSuccessfulLaunch(i));
                }
            });
        }
    }

    public void setDarkAmount(float f) {
        if (f == this.mDarkAmount) {
            return;
        }
        this.mDarkAmount = f;
        dozeTimeTick();
    }

    public void launchLeftAffordance() {
        launchAffordance();
        if (this.mLeftIsVoiceAssist) {
            launchVoiceAssist();
        } else {
            launchPhone();
        }
    }

    @VisibleForTesting
    void launchVoiceAssist() {
        Runnable runnable = new Runnable() { // from class: com.android.systemui.statusbar.phone.KeyguardBottomAreaView.5
            @Override // java.lang.Runnable
            public void run() {
                KeyguardBottomAreaView.this.mAssistManager.launchVoiceAssistFromKeyguard();
            }
        };
        if (this.mStatusBar.isKeyguardCurrentlySecure()) {
            AsyncTask.execute(runnable);
        } else {
            this.mStatusBar.executeRunnableDismissingKeyguard(runnable, null, (TextUtils.isEmpty(this.mRightButtonStr) || ((TunerService) Dependency.get(TunerService.class)).getValue(LockscreenFragment.LOCKSCREEN_RIGHT_UNLOCK, 1) == 0) ? false : true, false, true);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean canLaunchVoiceAssist() {
        return this.mAssistManager.canVoiceAssistBeLaunchedFromKeyguard();
    }

    private void launchPhone() {
        final TelecomManager telecomManagerFrom = TelecomManager.from(this.mContext);
        if (telecomManagerFrom.isInCall()) {
            AsyncTask.execute(new Runnable() { // from class: com.android.systemui.statusbar.phone.KeyguardBottomAreaView.6
                @Override // java.lang.Runnable
                public void run() {
                    telecomManagerFrom.showInCallScreen(false);
                }
            });
        } else {
            this.mActivityStarter.startActivity(this.mLeftButton.getIntent(), (TextUtils.isEmpty(this.mLeftButtonStr) || ((TunerService) Dependency.get(TunerService.class)).getValue(LockscreenFragment.LOCKSCREEN_LEFT_UNLOCK, 1) == 0) ? false : true);
        }
    }

    @Override // android.view.View
    protected void onVisibilityChanged(View view, int i) {
        super.onVisibilityChanged(view, i);
        if (view == this && i == 0) {
            lambda$onAttachedToWindow$6$KeyguardBottomAreaView();
        }
    }

    public KeyguardAffordanceView getLeftView() {
        return this.mLeftAffordanceView;
    }

    public KeyguardAffordanceView getRightView() {
        return this.mRightAffordanceView;
    }

    public View getLeftPreview() {
        return this.mLeftPreview;
    }

    public View getRightPreview() {
        return this.mCameraPreview;
    }

    public View getIndicationArea() {
        return this.mIndicationArea;
    }

    @Override // com.android.systemui.statusbar.phone.UnlockMethodCache.OnUnlockMethodChangedListener
    public void onUnlockMethodStateChanged() {
        lambda$onAttachedToWindow$6$KeyguardBottomAreaView();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:7:0x0012  */
    public void inflateCameraPreview() {
        boolean z;
        View view = this.mCameraPreview;
        if (view != null) {
            this.mPreviewContainer.removeView(view);
            if (view.getVisibility() == 0) {
                z = true;
            } else {
                z = false;
            }
        } else {
            z = false;
        }
        this.mCameraPreview = this.mPreviewInflater.inflatePreview(getCameraIntent());
        View view2 = this.mCameraPreview;
        if (view2 != null) {
            this.mPreviewContainer.addView(view2);
            this.mCameraPreview.setVisibility(z ? 0 : 4);
        }
        KeyguardAffordanceHelper keyguardAffordanceHelper = this.mAffordanceHelper;
        if (keyguardAffordanceHelper != null) {
            keyguardAffordanceHelper.updatePreviews();
        }
    }

    private void updateLeftPreview() {
        View view = this.mLeftPreview;
        if (view != null) {
            this.mPreviewContainer.removeView(view);
        }
        if (this.mLeftIsVoiceAssist) {
            this.mLeftPreview = this.mPreviewInflater.inflatePreviewFromService(this.mAssistManager.getVoiceInteractorComponentName());
        } else {
            this.mLeftPreview = this.mPreviewInflater.inflatePreview(this.mLeftButton.getIntent());
        }
        View view2 = this.mLeftPreview;
        if (view2 != null) {
            this.mPreviewContainer.addView(view2);
            this.mLeftPreview.setVisibility(4);
        }
        KeyguardAffordanceHelper keyguardAffordanceHelper = this.mAffordanceHelper;
        if (keyguardAffordanceHelper != null) {
            keyguardAffordanceHelper.updatePreviews();
        }
    }

    public void startFinishDozeAnimation() {
        long j = 0;
        if (this.mLeftAffordanceView.getVisibility() == 0) {
            startFinishDozeAnimationElement(this.mLeftAffordanceView, 0L);
            j = 48;
        }
        if (this.mRightAffordanceView.getVisibility() == 0) {
            startFinishDozeAnimationElement(this.mRightAffordanceView, j);
        }
    }

    private void startFinishDozeAnimationElement(View view, long j) {
        view.setAlpha(0.0f);
        view.setTranslationY(view.getHeight() / 2);
        view.animate().alpha(1.0f).translationY(0.0f).setInterpolator(Interpolators.LINEAR_OUT_SLOW_IN).setStartDelay(j).setDuration(250L);
    }

    /* JADX INFO: renamed from: com.android.systemui.statusbar.phone.KeyguardBottomAreaView$8, reason: invalid class name */
    class AnonymousClass8 extends KeyguardUpdateMonitorCallback {
        AnonymousClass8() {
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onUserSwitchComplete(int i) {
            KeyguardBottomAreaView.this.lambda$onAttachedToWindow$6$KeyguardBottomAreaView();
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onUserUnlocked() {
            Runnable runnable = new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$KeyguardBottomAreaView$8$iwo4yY6WYc-6yjzmIWcgh4MS6_Y
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onUserUnlocked$0$KeyguardBottomAreaView$8();
                }
            };
            if (KeyguardVerifyManager.getInstance(KeyguardBottomAreaView.this.mContext).isNeedDelayUnlock()) {
                KeyguardThreadUtil.runOnUiThreadDelay(runnable, 2000L);
            } else {
                runnable.run();
            }
        }

        public /* synthetic */ void lambda$onUserUnlocked$0$KeyguardBottomAreaView$8() {
            KeyguardBottomAreaView.this.inflateCameraPreview();
            KeyguardBottomAreaView.this.lambda$onAttachedToWindow$6$KeyguardBottomAreaView();
            KeyguardBottomAreaView.this.updateLeftAffordance();
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onColorKeyguardLoad(boolean z) {
            super.onColorKeyguardLoad(z);
            KeyguardUpdateMonitor keyguardUpdateMonitor = KeyguardUpdateMonitor.getInstance(KeyguardBottomAreaView.this.getContext());
            KeyguardBottomAreaView.this.setVisibility((keyguardUpdateMonitor.getKeyguardUpdateMonitorExt().isColorKeyguardLoad() || !keyguardUpdateMonitor.isKeyguardVisible()) ? 8 : 0);
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onScreenTurnedOff() {
            super.onScreenTurnedOff();
            KeyguardBottomAreaView.this.mLaunchingAffordance = false;
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onKeyguardVisibilityChanged(boolean z) {
            super.onKeyguardVisibilityChanged(z);
            KeyguardBottomAreaView.this.mLaunchingAffordance = false;
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onResolutionChanged() {
            KeyguardBottomAreaView.this.inflateCameraPreview();
            KeyguardBottomAreaView.this.updateLeftAffordance();
        }

        @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
        public void onSuperPowerSaveChanged(boolean z) {
            KeyguardBottomAreaView.this.lambda$onAttachedToWindow$6$KeyguardBottomAreaView();
        }
    }

    public void updateLeftAffordance() {
        updateLeftAffordanceIcon();
        updateLeftPreview();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: setRightButton, reason: merged with bridge method [inline-methods] */
    public void lambda$onAttachedToWindow$2$KeyguardBottomAreaView(IntentButtonProvider.IntentButton intentButton) {
        this.mRightButton = intentButton;
        updateRightAffordanceIcon();
        lambda$onAttachedToWindow$6$KeyguardBottomAreaView();
        inflateCameraPreview();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: setLeftButton, reason: merged with bridge method [inline-methods] */
    public void lambda$onAttachedToWindow$5$KeyguardBottomAreaView(IntentButtonProvider.IntentButton intentButton) {
        this.mLeftButton = intentButton;
        if (!(this.mLeftButton instanceof DefaultLeftButton)) {
            this.mLeftIsVoiceAssist = false;
        }
        updateLeftAffordance();
    }

    public void setDozing(boolean z, boolean z2) {
        this.mDozing = z;
        lambda$onAttachedToWindow$6$KeyguardBottomAreaView();
        updateLeftAffordanceIcon();
        if (z) {
            this.mOverlayContainer.setVisibility(4);
            this.mEmergencyCarrierArea.setVisibility(4);
            return;
        }
        this.mOverlayContainer.setVisibility(0);
        if (!ColorOSFeatureOption.isColorOSStyle()) {
            this.mEmergencyCarrierArea.setVisibility(0);
        }
        if (z2) {
            startFinishDozeAnimation();
        }
    }

    public void dozeTimeTick() {
        this.mIndicationArea.setTranslationY((BurnInHelperKt.getBurnInOffset(this.mBurnInYOffset * 2, false) - this.mBurnInYOffset) * this.mDarkAmount);
    }

    public void setAntiBurnInOffsetX(int i) {
        if (this.mBurnInXOffset == i) {
            return;
        }
        this.mBurnInXOffset = i;
        this.mIndicationArea.setTranslationX(i);
    }

    public void setAffordanceAlpha(float f) {
        this.mLeftAffordanceView.setAlpha(f);
        this.mRightAffordanceView.setAlpha(f);
        this.mIndicationArea.setAlpha(f);
        if (KeyguardFeatureOption.isSupportChargingAnimation() && this.mChargingAnimationImpl.isCharging()) {
            this.mChargingAnimLayoutContainer.setAlpha(f);
        }
        KeyguardGlideTipView keyguardGlideTipView = this.mKeyguardGlideTipView;
        if (keyguardGlideTipView != null) {
            keyguardGlideTipView.setExpansion(f);
        }
    }

    private class DefaultLeftButton implements IntentButtonProvider.IntentButton {
        private IntentButtonProvider.IntentButton.IconState mIconState;

        private DefaultLeftButton() {
            this.mIconState = new IntentButtonProvider.IntentButton.IconState();
        }

        @Override // com.android.systemui.plugins.IntentButtonProvider.IntentButton
        public IntentButtonProvider.IntentButton.IconState getIcon() {
            KeyguardBottomAreaView keyguardBottomAreaView = KeyguardBottomAreaView.this;
            keyguardBottomAreaView.mLeftIsVoiceAssist = keyguardBottomAreaView.canLaunchVoiceAssist();
            boolean z = KeyguardBottomAreaView.this.getResources().getBoolean(R.bool.config_keyguardShowLeftAffordance);
            if (KeyguardBottomAreaView.this.mLeftIsVoiceAssist) {
                this.mIconState.isVisible = KeyguardBottomAreaView.this.mUserSetupComplete && z;
                if (KeyguardBottomAreaView.this.mLeftAssistIcon == null) {
                    this.mIconState.drawable = KeyguardBottomAreaView.this.mContext.getDrawable(R.drawable.ic_mic_26dp);
                } else {
                    this.mIconState.drawable = KeyguardBottomAreaView.this.mLeftAssistIcon;
                }
                this.mIconState.contentDescription = KeyguardBottomAreaView.this.mContext.getString(R.string.accessibility_voice_assist_button);
            } else {
                this.mIconState.isVisible = KeyguardBottomAreaView.this.mUserSetupComplete && z && KeyguardBottomAreaView.this.isPhoneVisible();
                this.mIconState.drawable = KeyguardBottomAreaView.this.mContext.getDrawable(ResourceUtil.android_drawable_ic_phone);
                this.mIconState.contentDescription = KeyguardBottomAreaView.this.mContext.getString(R.string.accessibility_phone_button);
            }
            return this.mIconState;
        }

        @Override // com.android.systemui.plugins.IntentButtonProvider.IntentButton
        public Intent getIntent() {
            return KeyguardBottomAreaView.PHONE_INTENT;
        }
    }

    private class DefaultRightButton implements IntentButtonProvider.IntentButton {
        private IntentButtonProvider.IntentButton.IconState mIconState;

        private DefaultRightButton() {
            this.mIconState = new IntentButtonProvider.IntentButton.IconState();
        }

        @Override // com.android.systemui.plugins.IntentButtonProvider.IntentButton
        public IntentButtonProvider.IntentButton.IconState getIcon() {
            ResolveInfo resolveInfoResolveCameraIntent = KeyguardBottomAreaView.this.resolveCameraIntent();
            boolean z = (KeyguardBottomAreaView.this.mStatusBar == null || KeyguardBottomAreaView.this.mStatusBar.isCameraAllowedByAdmin()) ? false : true;
            Context contextUpdateDisplayConfiguration = KeyguardUtils.updateDisplayConfiguration(KeyguardBottomAreaView.this.mContext);
            this.mIconState.isVisible = !z && resolveInfoResolveCameraIntent != null && contextUpdateDisplayConfiguration.getResources().getBoolean(R.bool.config_keyguardShowCameraAffordance) && KeyguardBottomAreaView.this.mUserSetupComplete;
            this.mIconState.drawable = contextUpdateDisplayConfiguration.getDrawable(R.drawable.ic_camera_alt_24dp);
            this.mIconState.contentDescription = KeyguardBottomAreaView.this.mContext.getString(R.string.accessibility_camera_button);
            if (ColorOSFeatureOption.isColorOSStyle()) {
                this.mIconState.tint = KeyguardFeatureOption.isKeyguardIconShouldTint();
            }
            return this.mIconState;
        }

        @Override // com.android.systemui.plugins.IntentButtonProvider.IntentButton
        public Intent getIntent() {
            return (!KeyguardBottomAreaView.this.mLockPatternUtils.isSecure(KeyguardUpdateMonitor.getCurrentUser()) || KeyguardUpdateMonitor.getInstance(KeyguardBottomAreaView.this.mContext).getUserCanSkipBouncer(KeyguardUpdateMonitor.getCurrentUser())) ? KeyguardBottomAreaView.INSECURE_CAMERA_INTENT : KeyguardBottomAreaView.SECURE_CAMERA_INTENT;
        }
    }

    @Override // android.view.View
    public WindowInsets onApplyWindowInsets(WindowInsets windowInsets) {
        int safeInsetBottom = windowInsets.getDisplayCutout() != null ? windowInsets.getDisplayCutout().getSafeInsetBottom() : 0;
        if (isPaddingRelative()) {
            setPaddingRelative(getPaddingStart(), getPaddingTop(), getPaddingEnd(), safeInsetBottom);
        } else {
            setPadding(getPaddingLeft(), getPaddingTop(), getPaddingRight(), safeInsetBottom);
        }
        return windowInsets;
    }

    public KeyguardAffordanceHelper getAffordanceHelper() {
        return this.mAffordanceHelper;
    }

    @Override // android.view.View
    public void setVisibility(int i) {
        if (KeyguardUpdateMonitor.getInstance(getContext()).getKeyguardUpdateMonitorExt().isColorKeyguardLoad()) {
            super.setVisibility(8);
        } else {
            super.setVisibility(i);
        }
    }

    public boolean isLaunchingAffordance() {
        return this.mLaunchingAffordance;
    }

    private void launchAffordance() {
        this.mLaunchingAffordance = true;
        KeyguardGlideTipView keyguardGlideTipView = this.mKeyguardGlideTipView;
        if (keyguardGlideTipView != null) {
            keyguardGlideTipView.stop();
        }
    }
}
