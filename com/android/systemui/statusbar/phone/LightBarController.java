package com.android.systemui.statusbar.phone;

import android.content.Context;
import android.content.pm.OppoPackageManager;
import android.graphics.Color;
import android.graphics.Rect;
import com.android.internal.colorextraction.ColorExtractor;
import com.android.systemui.Dumpable;
import com.android.systemui.R;
import com.android.systemui.plugins.DarkIconDispatcher;
import com.android.systemui.statusbar.policy.BatteryController;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.systemui.navbar.GestureGuideBarViewManager;
import com.coloros.systemui.statusbar.phone.LightBarControllerEx;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import javax.inject.Inject;
import javax.inject.Singleton;

/* JADX INFO: loaded from: classes2.dex */
@Singleton
public class LightBarController implements BatteryController.BatteryStateChangeCallback, Dumpable {
    private static final String LightBarActivityForCts = "android.systemui.cts/android.systemui.cts.LightBarActivity";
    private static final float NAV_BAR_INVERSION_SCRIM_ALPHA_THRESHOLD = 0.1f;
    private final BatteryController mBatteryController;
    private BiometricUnlockController mBiometricUnlockController;
    private final Color mDarkModeColor;
    private boolean mDirectReplying;
    private boolean mDockedLight;
    private int mDockedStackVisibility;
    private boolean mForceDarkForScrim;
    private boolean mFullscreenLight;
    private int mFullscreenStackVisibility;
    private boolean mHasLightNavigationBar;
    private int mLastNavigationBarMode;
    private int mLastStatusBarMode;
    private boolean mNavbarColorManagedByIme;
    private LightBarTransitionsController mNavigationBarController;
    private boolean mNavigationLight;
    OppoPackageManager mOpm;
    private boolean mQsCustomizing;
    private final SysuiDarkIconDispatcher mStatusBarIconController;
    private int mSystemUiVisibility;
    private final Rect mLastFullscreenBounds = new Rect();
    private final Rect mLastDockedBounds = new Rect();

    private boolean isLight(int i, int i2, int i3) {
        return (i2 == 4 || i2 == 6) && ((i & i3) != 0);
    }

    @Override // com.android.systemui.statusbar.policy.BatteryController.BatteryStateChangeCallback
    public void onBatteryLevelChanged(int i, boolean z, boolean z2) {
    }

    @Inject
    public LightBarController(Context context, DarkIconDispatcher darkIconDispatcher, BatteryController batteryController) {
        this.mDarkModeColor = Color.valueOf(context.getColor(R.color.dark_mode_icon_color_single_tone));
        this.mStatusBarIconController = (SysuiDarkIconDispatcher) darkIconDispatcher;
        this.mBatteryController = batteryController;
        this.mBatteryController.addCallback(this);
        LightBarControllerEx.getInstance().setCallback(new LightBarControllerEx.Callback() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$LightBarController$h1CIibqY4HeuLDBApcOCMnUEnBQ
            @Override // com.coloros.systemui.statusbar.phone.LightBarControllerEx.Callback
            public final void updateNavIconLight() {
                this.f$0.lambda$new$0$LightBarController();
            }
        });
        this.mOpm = new OppoPackageManager(context);
    }

    public void setNavigationBar(LightBarTransitionsController lightBarTransitionsController) {
        this.mNavigationBarController = lightBarTransitionsController;
        updateNavigation();
    }

    public void setBiometricUnlockController(BiometricUnlockController biometricUnlockController) {
        this.mBiometricUnlockController = biometricUnlockController;
    }

    public void onSystemUiVisibilityChanged(int i, int i2, int i3, Rect rect, Rect rect2, boolean z, int i4, boolean z2) {
        int i5 = this.mFullscreenStackVisibility;
        int i6 = ~i3;
        int i7 = (i & i3) | (i5 & i6);
        int i8 = i5 ^ i7;
        int i9 = this.mDockedStackVisibility;
        int i10 = (i2 & i3) | (i6 & i9);
        int i11 = i10 ^ i9;
        if ((i8 & 8192) != 0 || (((i8 & 16) != 0 && ColorOSFeatureOption.isOppoSystemuiNavigationBarUi()) || (((i11 & 16) != 0 && ColorOSFeatureOption.isOppoSystemuiNavigationBarUi()) || (i11 & 8192) != 0 || z || !this.mLastFullscreenBounds.equals(rect) || !this.mLastDockedBounds.equals(rect2)))) {
            this.mFullscreenLight = isLight(i7, i4, 8192);
            this.mDockedLight = isLight(i10, i4, 8192);
            updateStatus(rect, rect2);
        }
        this.mFullscreenStackVisibility = i7;
        this.mDockedStackVisibility = i10;
        this.mLastStatusBarMode = i4;
        this.mNavbarColorManagedByIme = z2;
        this.mLastFullscreenBounds.set(rect);
        this.mLastDockedBounds.set(rect2);
    }

    public void onNavigationVisibilityChanged(int i, int i2, boolean z, int i3, boolean z2) {
        int i4 = this.mSystemUiVisibility;
        int i5 = (i2 & i) | ((~i2) & i4);
        int i6 = i4 ^ i5;
        if (this.mOpm.isClosedSuperFirewall()) {
            if ((i6 & 16) != 0 || z) {
                boolean z3 = this.mNavigationLight;
                this.mHasLightNavigationBar = isLight(i, i3, 16);
                this.mNavigationLight = this.mHasLightNavigationBar && ((this.mDirectReplying && this.mNavbarColorManagedByIme) || !this.mForceDarkForScrim) && !this.mQsCustomizing;
                if (this.mNavigationLight != z3) {
                    updateNavigation();
                }
            }
        } else if (i3 == 0) {
            updateOpaqueModeNavIconLight();
        } else {
            lambda$new$0$LightBarController();
        }
        this.mSystemUiVisibility = i5;
        this.mLastNavigationBarMode = i3;
        this.mNavbarColorManagedByIme = z2;
    }

    /* JADX INFO: renamed from: updateNavIconLight, reason: merged with bridge method [inline-methods] */
    public void lambda$new$0$LightBarController() {
        if (this.mOpm.isClosedSuperFirewall() && LightBarActivityForCts.equals(GestureGuideBarViewManager.getCurrentTopAppTitleName())) {
            return;
        }
        boolean z = this.mNavigationLight;
        this.mHasLightNavigationBar = LightBarControllerEx.getInstance().isNavIconLight();
        this.mNavigationLight = this.mHasLightNavigationBar;
        if (this.mNavigationLight != z) {
            updateNavigation();
        }
    }

    private void updateOpaqueModeNavIconLight() {
        this.mNavigationLight = true;
        updateNavigation();
    }

    private void reevaluate() {
        onSystemUiVisibilityChanged(this.mFullscreenStackVisibility, this.mDockedStackVisibility, 0, this.mLastFullscreenBounds, this.mLastDockedBounds, true, this.mLastStatusBarMode, this.mNavbarColorManagedByIme);
        onNavigationVisibilityChanged(this.mSystemUiVisibility, 0, true, this.mLastNavigationBarMode, this.mNavbarColorManagedByIme);
    }

    public void setQsCustomizing(boolean z) {
        if (this.mQsCustomizing == z) {
            return;
        }
        this.mQsCustomizing = z;
        reevaluate();
    }

    public void setDirectReplying(boolean z) {
        if (this.mDirectReplying == z) {
            return;
        }
        this.mDirectReplying = z;
        reevaluate();
    }

    public void setScrimState(ScrimState scrimState, float f, ColorExtractor.GradientColors gradientColors) {
        boolean z = this.mForceDarkForScrim;
        this.mForceDarkForScrim = (scrimState == ScrimState.BOUNCER || scrimState == ScrimState.BOUNCER_SCRIMMED || f < 0.1f || gradientColors.supportsDarkText()) ? false : true;
        if (!this.mHasLightNavigationBar || this.mForceDarkForScrim == z) {
            return;
        }
        reevaluate();
    }

    private boolean animateChange() {
        int mode;
        BiometricUnlockController biometricUnlockController = this.mBiometricUnlockController;
        return (biometricUnlockController == null || (mode = biometricUnlockController.getMode()) == 2 || mode == 1) ? false : true;
    }

    private void updateStatus(Rect rect, Rect rect2) {
        boolean z = !rect2.isEmpty();
        if ((this.mFullscreenLight && this.mDockedLight) || (this.mFullscreenLight && !z)) {
            this.mStatusBarIconController.setIconsDarkArea(null);
            this.mStatusBarIconController.getTransitionsController().setIconsDark(true, animateChange());
            return;
        }
        if ((!this.mFullscreenLight && !this.mDockedLight) || (!this.mFullscreenLight && !z)) {
            this.mStatusBarIconController.setIconsDarkArea(null);
            this.mStatusBarIconController.getTransitionsController().setIconsDark(false, animateChange());
            return;
        }
        if (!this.mFullscreenLight) {
            rect = rect2;
        }
        if (rect.isEmpty()) {
            this.mStatusBarIconController.setIconsDarkArea(null);
        } else {
            this.mStatusBarIconController.setIconsDarkArea(rect);
        }
        this.mStatusBarIconController.getTransitionsController().setIconsDark(true, animateChange());
    }

    private void updateNavigation() {
        LightBarTransitionsController lightBarTransitionsController = this.mNavigationBarController;
        if (lightBarTransitionsController != null) {
            lightBarTransitionsController.setIconsDark(this.mNavigationLight, animateChange());
        }
    }

    @Override // com.android.systemui.statusbar.policy.BatteryController.BatteryStateChangeCallback
    public void onPowerSaveChanged(boolean z) {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            return;
        }
        reevaluate();
    }

    @Override // com.android.systemui.Dumpable
    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        printWriter.println("LightBarController: ");
        printWriter.print(" mSystemUiVisibility=0x");
        printWriter.print(Integer.toHexString(this.mSystemUiVisibility));
        printWriter.print(" mFullscreenStackVisibility=0x");
        printWriter.print(Integer.toHexString(this.mFullscreenStackVisibility));
        printWriter.print(" mDockedStackVisibility=0x");
        printWriter.println(Integer.toHexString(this.mDockedStackVisibility));
        printWriter.print(" mFullscreenLight=");
        printWriter.print(this.mFullscreenLight);
        printWriter.print(" mDockedLight=");
        printWriter.println(this.mDockedLight);
        printWriter.print(" mLastFullscreenBounds=");
        printWriter.print(this.mLastFullscreenBounds);
        printWriter.print(" mLastDockedBounds=");
        printWriter.println(this.mLastDockedBounds);
        printWriter.print(" mNavigationLight=");
        printWriter.print(this.mNavigationLight);
        printWriter.print(" mHasLightNavigationBar=");
        printWriter.println(this.mHasLightNavigationBar);
        printWriter.print(" mLastStatusBarMode=");
        printWriter.print(this.mLastStatusBarMode);
        printWriter.print(" mLastNavigationBarMode=");
        printWriter.println(this.mLastNavigationBarMode);
        printWriter.print(" mForceDarkForScrim=");
        printWriter.print(this.mForceDarkForScrim);
        printWriter.print(" mQsCustomizing=");
        printWriter.print(this.mQsCustomizing);
        printWriter.print(" mDirectReplying=");
        printWriter.println(this.mDirectReplying);
        printWriter.print(" mNavbarColorManagedByIme=");
        printWriter.println(this.mNavbarColorManagedByIme);
        printWriter.println();
        LightBarTransitionsController transitionsController = this.mStatusBarIconController.getTransitionsController();
        if (transitionsController != null) {
            printWriter.println(" StatusBarTransitionsController:");
            transitionsController.dump(fileDescriptor, printWriter, strArr);
            printWriter.println();
        }
        if (this.mNavigationBarController != null) {
            printWriter.println(" NavigationBarTransitionsController:");
            this.mNavigationBarController.dump(fileDescriptor, printWriter, strArr);
            printWriter.println();
        }
    }
}
