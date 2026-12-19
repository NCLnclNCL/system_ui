package com.android.keyguard;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.admin.DevicePolicyManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.graphics.Rect;
import android.metrics.LogMaker;
import android.util.AttributeSet;
import android.util.Log;
import android.util.Slog;
import android.util.StatsLog;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import androidx.annotation.VisibleForTesting;
import androidx.dynamicanimation.animation.DynamicAnimation;
import androidx.dynamicanimation.animation.SpringAnimation;
import com.android.internal.logging.MetricsLogger;
import com.android.internal.widget.LockPatternUtils;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.SystemUIFactory;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.android.systemui.util.InjectionInflationController;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.systemui.keyguard.helper.LauncherMessenger;
import com.coloros.systemui.keyguard.security.ColorKeyguardSecurityModel;

/* JADX INFO: loaded from: classes.dex */
public class KeyguardSecurityContainer extends FrameLayout implements KeyguardSecurityView {
    private static final int BOUNCER_DISMISS_BIOMETRIC = 2;
    private static final int BOUNCER_DISMISS_EXTENDED_ACCESS = 3;
    private static final int BOUNCER_DISMISS_NONE_SECURITY = 0;
    private static final int BOUNCER_DISMISS_PASSWORD = 1;
    private static final int BOUNCER_DISMISS_SIM = 4;
    private static final boolean DEBUG = true;
    private static final float MIN_DRAG_SIZE = 10.0f;
    private static final float SLOP_SCALE = 2.0f;
    private static final String TAG = "KeyguardSecurityView";
    private static final float TOUCH_Y_MULTIPLIER = 0.25f;
    private static final int USER_TYPE_PRIMARY = 1;
    private static final int USER_TYPE_SECONDARY_USER = 3;
    private static final int USER_TYPE_WORK_PROFILE = 2;
    private int mActivePointerId;
    private AlertDialog mAlertDialog;
    private KeyguardSecurityCallback mCallback;
    private KeyguardSecurityModel.SecurityMode mCurrentSecuritySelection;
    private KeyguardSecurityView mCurrentSecurityView;
    private InjectionInflationController mInjectionInflationController;
    private boolean mIsDragging;
    private boolean mIsVerifyUnlockOnly;
    private float mLastTouchY;
    private LockPatternUtils mLockPatternUtils;
    private final MetricsLogger mMetricsLogger;
    private KeyguardSecurityCallback mNullCallback;
    private SecurityCallback mSecurityCallback;
    private KeyguardSecurityModel mSecurityModel;
    private KeyguardSecurityViewFlipper mSecurityViewFlipper;
    private final SpringAnimation mSpringAnimation;
    private float mStartTouchY;
    private boolean mSwipeUpToRetry;
    private final KeyguardUpdateMonitor mUpdateMonitor;
    private final VelocityTracker mVelocityTracker;
    private final ViewConfiguration mViewConfiguration;

    public interface SecurityCallback {
        boolean dismiss(boolean z, int i);

        void finish(boolean z, int i);

        void onCancelClicked();

        void onKeyguardBackPressed();

        void onSecurityModeChanged(KeyguardSecurityModel.SecurityMode securityMode, boolean z);

        void reset();

        void userActivity();
    }

    @Override // android.widget.FrameLayout, android.view.ViewGroup
    public boolean shouldDelayChildPressedState() {
        return true;
    }

    public KeyguardSecurityContainer(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public KeyguardSecurityContainer(Context context) {
        this(context, null, 0);
    }

    public KeyguardSecurityContainer(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mCurrentSecuritySelection = KeyguardSecurityModel.SecurityMode.Invalid;
        this.mVelocityTracker = VelocityTracker.obtain();
        this.mMetricsLogger = (MetricsLogger) Dependency.get(MetricsLogger.class);
        this.mLastTouchY = -1.0f;
        this.mActivePointerId = -1;
        this.mStartTouchY = -1.0f;
        this.mCallback = new KeyguardSecurityCallback() { // from class: com.android.keyguard.KeyguardSecurityContainer.1
            @Override // com.android.keyguard.KeyguardSecurityCallback
            public void userActivity() {
                if (KeyguardSecurityContainer.this.mSecurityCallback != null) {
                    KeyguardSecurityContainer.this.mSecurityCallback.userActivity();
                }
            }

            @Override // com.android.keyguard.KeyguardSecurityCallback
            public void dismiss(boolean z, int i2) {
                KeyguardSecurityContainer.this.mSecurityCallback.dismiss(z, i2);
            }

            @Override // com.android.keyguard.KeyguardSecurityCallback
            public boolean isVerifyUnlockOnly() {
                return KeyguardSecurityContainer.this.mIsVerifyUnlockOnly;
            }

            @Override // com.android.keyguard.KeyguardSecurityCallback
            public void reportUnlockAttempt(int i2, boolean z, int i3) {
                if (z) {
                    StatsLog.write(64, 2);
                    KeyguardSecurityContainer.this.mLockPatternUtils.reportSuccessfulPasswordAttempt(i2);
                } else {
                    StatsLog.write(64, 1);
                    KeyguardSecurityContainer.this.reportFailedUnlockAttempt(i2, i3);
                }
                KeyguardSecurityContainer.this.mMetricsLogger.write(new LogMaker(197).setType(z ? 10 : 11));
            }

            @Override // com.android.keyguard.KeyguardSecurityCallback
            public void reset() {
                KeyguardSecurityContainer.this.mSecurityCallback.reset();
            }

            @Override // com.android.keyguard.KeyguardSecurityCallback
            public void onCancelClicked() {
                KeyguardSecurityContainer.this.mSecurityCallback.onCancelClicked();
            }

            @Override // com.android.keyguard.KeyguardSecurityCallback
            public void onKeyguardBackPressed() {
                KeyguardSecurityContainer.this.mSecurityCallback.onKeyguardBackPressed();
            }
        };
        this.mNullCallback = new KeyguardSecurityCallback() { // from class: com.android.keyguard.KeyguardSecurityContainer.2
            @Override // com.android.keyguard.KeyguardSecurityCallback
            public void dismiss(boolean z, int i2) {
            }

            @Override // com.android.keyguard.KeyguardSecurityCallback
            public boolean isVerifyUnlockOnly() {
                return false;
            }

            @Override // com.android.keyguard.KeyguardSecurityCallback
            public void onKeyguardBackPressed() {
            }

            @Override // com.android.keyguard.KeyguardSecurityCallback
            public void reportUnlockAttempt(int i2, boolean z, int i3) {
            }

            @Override // com.android.keyguard.KeyguardSecurityCallback
            public void reset() {
            }

            @Override // com.android.keyguard.KeyguardSecurityCallback
            public void userActivity() {
            }
        };
        this.mSecurityModel = new KeyguardSecurityModel(context);
        this.mLockPatternUtils = new LockPatternUtils(context);
        this.mUpdateMonitor = KeyguardUpdateMonitor.getInstance(this.mContext);
        this.mSpringAnimation = new SpringAnimation(this, DynamicAnimation.Y);
        this.mInjectionInflationController = new InjectionInflationController(SystemUIFactory.getInstance().getRootComponent());
        this.mViewConfiguration = ViewConfiguration.get(context);
    }

    public void setSecurityCallback(SecurityCallback securityCallback) {
        this.mSecurityCallback = securityCallback;
    }

    @Override // com.android.keyguard.KeyguardSecurityView
    public void onResume(int i) {
        if (this.mCurrentSecuritySelection != KeyguardSecurityModel.SecurityMode.None) {
            getSecurityView(this.mCurrentSecuritySelection).onResume(i);
        }
        updateBiometricRetry();
    }

    @Override // com.android.keyguard.KeyguardSecurityView
    public void onPause() {
        AlertDialog alertDialog = this.mAlertDialog;
        if (alertDialog != null) {
            alertDialog.dismiss();
            this.mAlertDialog = null;
        }
        if (this.mCurrentSecuritySelection != KeyguardSecurityModel.SecurityMode.None) {
            getSecurityView(this.mCurrentSecuritySelection).onPause();
        }
    }

    /* JADX WARN: Code duplicated, block: B:32:0x0054  */
    @Override // android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            return super.onInterceptTouchEvent(motionEvent);
        }
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 0) {
            int actionIndex = motionEvent.getActionIndex();
            this.mStartTouchY = motionEvent.getY(actionIndex);
            this.mActivePointerId = motionEvent.getPointerId(actionIndex);
            this.mVelocityTracker.clear();
        } else if (actionMasked == 1) {
            this.mIsDragging = false;
        } else if (actionMasked != 2) {
            if (actionMasked == 3) {
                this.mIsDragging = false;
            }
        } else {
            if (this.mIsDragging) {
                return true;
            }
            if (!this.mSwipeUpToRetry || this.mCurrentSecurityView.disallowInterceptTouch(motionEvent)) {
                return false;
            }
            int iFindPointerIndex = motionEvent.findPointerIndex(this.mActivePointerId);
            float scaledTouchSlop = this.mViewConfiguration.getScaledTouchSlop() * SLOP_SCALE;
            if (this.mCurrentSecurityView != null && iFindPointerIndex != -1 && this.mStartTouchY - motionEvent.getY(iFindPointerIndex) > scaledTouchSlop) {
                this.mIsDragging = true;
                return true;
            }
        }
        return false;
    }

    /* JADX WARN: Code duplicated, block: B:24:0x0060  */
    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            return super.onTouchEvent(motionEvent);
        }
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 1) {
            this.mActivePointerId = -1;
            this.mLastTouchY = -1.0f;
            this.mIsDragging = false;
            startSpringAnimation(this.mVelocityTracker.getYVelocity());
        } else if (actionMasked == 2) {
            this.mVelocityTracker.addMovement(motionEvent);
            float y = motionEvent.getY(motionEvent.findPointerIndex(this.mActivePointerId));
            float f = this.mLastTouchY;
            if (f != -1.0f) {
                setTranslationY(getTranslationY() + ((y - f) * 0.25f));
            }
            this.mLastTouchY = y;
        } else if (actionMasked == 3) {
            this.mActivePointerId = -1;
            this.mLastTouchY = -1.0f;
            this.mIsDragging = false;
            startSpringAnimation(this.mVelocityTracker.getYVelocity());
        } else if (actionMasked == 6) {
            int actionIndex = motionEvent.getActionIndex();
            if (motionEvent.getPointerId(actionIndex) == this.mActivePointerId) {
                int i = actionIndex == 0 ? 1 : 0;
                this.mLastTouchY = motionEvent.getY(i);
                this.mActivePointerId = motionEvent.getPointerId(i);
            }
        }
        if (actionMasked == 1 && (-getTranslationY()) > TypedValue.applyDimension(1, MIN_DRAG_SIZE, getResources().getDisplayMetrics())) {
            this.mUpdateMonitor.requestFaceAuth();
        }
        return true;
    }

    private void startSpringAnimation(float f) {
        this.mSpringAnimation.setStartVelocity(f).animateToFinalPosition(0.0f);
    }

    @Override // com.android.keyguard.KeyguardSecurityView
    public void startAppearAnimation() {
        if (this.mCurrentSecuritySelection != KeyguardSecurityModel.SecurityMode.None) {
            getSecurityView(this.mCurrentSecuritySelection).startAppearAnimation();
        }
    }

    @Override // com.android.keyguard.KeyguardSecurityView
    public boolean startDisappearAnimation(Runnable runnable) {
        if (this.mCurrentSecuritySelection != KeyguardSecurityModel.SecurityMode.None) {
            return getSecurityView(this.mCurrentSecuritySelection).startDisappearAnimation(runnable);
        }
        return false;
    }

    private void updateBiometricRetry() {
        KeyguardSecurityModel.SecurityMode securityMode = getSecurityMode();
        this.mSwipeUpToRetry = (!this.mUpdateMonitor.isUnlockWithFacePossible(KeyguardUpdateMonitor.getCurrentUser()) || securityMode == KeyguardSecurityModel.SecurityMode.SimPin || securityMode == KeyguardSecurityModel.SecurityMode.SimPuk || securityMode == KeyguardSecurityModel.SecurityMode.None) ? false : true;
    }

    @Override // com.android.keyguard.KeyguardSecurityView
    public CharSequence getTitle() {
        return this.mSecurityViewFlipper.getTitle();
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$UnknownArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    private KeyguardSecurityView getSecurityView(KeyguardSecurityModel.SecurityMode securityMode) {
        KeyguardSecurityView keyguardSecurityView;
        int securityViewIdForMode = getSecurityViewIdForMode(securityMode);
        int childCount = this.mSecurityViewFlipper.getChildCount();
        int i = 0;
        while (true) {
            if (i >= childCount) {
                keyguardSecurityView = null;
                break;
            }
            if (this.mSecurityViewFlipper.getChildAt(i).getId() == securityViewIdForMode) {
                keyguardSecurityView = (KeyguardSecurityView) this.mSecurityViewFlipper.getChildAt(i);
                break;
            }
            i++;
        }
        int layoutIdFor = getLayoutIdFor(securityMode);
        if (keyguardSecurityView != null || layoutIdFor == 0) {
            return keyguardSecurityView;
        }
        LayoutInflater layoutInflaterFrom = LayoutInflater.from(this.mContext);
        Log.v(TAG, "inflating id = " + layoutIdFor);
        View viewInflate = this.mInjectionInflationController.injectable(layoutInflaterFrom).inflate(layoutIdFor, (ViewGroup) this.mSecurityViewFlipper, false);
        this.mSecurityViewFlipper.addView(viewInflate);
        updateSecurityView(viewInflate);
        KeyguardSecurityView keyguardSecurityView2 = (KeyguardSecurityView) viewInflate;
        keyguardSecurityView2.reset();
        return keyguardSecurityView2;
    }

    /* JADX WARN: Multi-variable type inference failed */
    private void updateSecurityView(View view) {
        if (view instanceof KeyguardSecurityView) {
            KeyguardSecurityView keyguardSecurityView = (KeyguardSecurityView) view;
            keyguardSecurityView.setKeyguardCallback(this.mCallback);
            keyguardSecurityView.setLockPatternUtils(this.mLockPatternUtils);
        } else {
            Log.w(TAG, "View " + view + " is not a KeyguardSecurityView");
        }
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        this.mSecurityViewFlipper = (KeyguardSecurityViewFlipper) findViewById(R.id.view_flipper);
        this.mSecurityViewFlipper.setLockPatternUtils(this.mLockPatternUtils);
    }

    @Override // com.android.keyguard.KeyguardSecurityView
    public void setLockPatternUtils(LockPatternUtils lockPatternUtils) {
        this.mLockPatternUtils = lockPatternUtils;
        this.mSecurityModel.setLockPatternUtils(lockPatternUtils);
        this.mSecurityViewFlipper.setLockPatternUtils(this.mLockPatternUtils);
    }

    @Override // android.view.View
    protected boolean fitSystemWindows(Rect rect) {
        setPadding(getPaddingLeft(), getPaddingTop(), getPaddingRight(), rect.bottom);
        rect.bottom = 0;
        return false;
    }

    private void showDialog(String str, String str2) {
        AlertDialog alertDialog = this.mAlertDialog;
        if (alertDialog != null) {
            alertDialog.dismiss();
        }
        this.mAlertDialog = new AlertDialog.Builder(this.mContext).setTitle(str).setMessage(str2).setCancelable(false).setNeutralButton(R.string.ok, (DialogInterface.OnClickListener) null).create();
        if (!(this.mContext instanceof Activity)) {
            this.mAlertDialog.getWindow().setType(2009);
        }
        this.mAlertDialog.show();
    }

    private void showTimeoutDialog(int i, int i2) {
        int i3;
        int i4 = i2 / 1000;
        int i5 = AnonymousClass3.$SwitchMap$com$android$keyguard$KeyguardSecurityModel$SecurityMode[this.mSecurityModel.getSecurityMode(i).ordinal()];
        if (i5 == 1) {
            i3 = R.string.kg_too_many_failed_pattern_attempts_dialog_message;
        } else if (i5 != 2) {
            i3 = i5 != 3 ? 0 : R.string.kg_too_many_failed_password_attempts_dialog_message;
        } else {
            i3 = R.string.kg_too_many_failed_pin_attempts_dialog_message;
        }
        if (i3 != 0) {
            showDialog(null, this.mContext.getString(i3, Integer.valueOf(this.mLockPatternUtils.getCurrentFailedPasswordAttempts(i)), Integer.valueOf(i4)));
        }
    }

    private void showAlmostAtWipeDialog(int i, int i2, int i3) {
        String string;
        if (i3 == 1) {
            string = this.mContext.getString(R.string.kg_failed_attempts_almost_at_wipe, Integer.valueOf(i), Integer.valueOf(i2));
        } else if (i3 != 2) {
            string = i3 != 3 ? null : this.mContext.getString(R.string.kg_failed_attempts_almost_at_erase_user, Integer.valueOf(i), Integer.valueOf(i2));
        } else {
            string = this.mContext.getString(R.string.kg_failed_attempts_almost_at_erase_profile, Integer.valueOf(i), Integer.valueOf(i2));
        }
        showDialog(null, string);
    }

    private void showWipeDialog(int i, int i2) {
        String string;
        if (i2 == 1) {
            string = this.mContext.getString(R.string.kg_failed_attempts_now_wiping, Integer.valueOf(i));
        } else if (i2 != 2) {
            string = i2 != 3 ? null : this.mContext.getString(R.string.kg_failed_attempts_now_erasing_user, Integer.valueOf(i));
        } else {
            string = this.mContext.getString(R.string.kg_failed_attempts_now_erasing_profile, Integer.valueOf(i));
        }
        showDialog(null, string);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reportFailedUnlockAttempt(int i, int i2) {
        int i3 = 1;
        int currentFailedPasswordAttempts = this.mLockPatternUtils.getCurrentFailedPasswordAttempts(i) + 1;
        Log.d(TAG, "reportFailedPatternAttempt: #" + currentFailedPasswordAttempts);
        DevicePolicyManager devicePolicyManager = this.mLockPatternUtils.getDevicePolicyManager();
        int maximumFailedPasswordsForWipe = devicePolicyManager.getMaximumFailedPasswordsForWipe(null, i);
        int i4 = maximumFailedPasswordsForWipe > 0 ? maximumFailedPasswordsForWipe - currentFailedPasswordAttempts : Integer.MAX_VALUE;
        if (i4 < 5) {
            int profileWithMinimumFailedPasswordsForWipe = devicePolicyManager.getProfileWithMinimumFailedPasswordsForWipe(i);
            if (profileWithMinimumFailedPasswordsForWipe == i) {
                if (profileWithMinimumFailedPasswordsForWipe != 0) {
                    i3 = 3;
                }
            } else if (profileWithMinimumFailedPasswordsForWipe != -10000) {
                i3 = 2;
            }
            if (i4 > 0) {
                showAlmostAtWipeDialog(currentFailedPasswordAttempts, i4, i3);
            } else {
                Slog.i(TAG, "Too many unlock attempts; user " + profileWithMinimumFailedPasswordsForWipe + " will be wiped!");
                showWipeDialog(currentFailedPasswordAttempts, i3);
            }
        }
        this.mLockPatternUtils.reportFailedPasswordAttempt(i);
        if (i2 > 0) {
            this.mLockPatternUtils.reportPasswordLockout(i2, i);
            showTimeoutDialog(i, i2);
        }
    }

    private boolean isSimPinPukSecure(int i) {
        KeyguardSecurityModel keyguardSecurityModel = this.mSecurityModel;
        if (keyguardSecurityModel == null) {
            return false;
        }
        KeyguardSecurityModel.SecurityMode securityMode = keyguardSecurityModel.getSecurityMode(i);
        return securityMode == KeyguardSecurityModel.SecurityMode.SimPin || securityMode == KeyguardSecurityModel.SecurityMode.SimPuk;
    }

    void showPrimarySecurityScreen(boolean z) {
        KeyguardSecurityModel.SecurityMode securityMode = this.mSecurityModel.getSecurityMode(KeyguardUpdateMonitor.getCurrentUser());
        Log.v(TAG, "showPrimarySecurityScreen(turningOff=" + z + NavigationBarInflaterView.KEY_CODE_END);
        showSecurityScreen(securityMode);
    }

    boolean showNextSecurityScreenOrFinish(boolean z, int i) {
        int i2;
        Log.d(TAG, "showNextSecurityScreenOrFinish(" + z + NavigationBarInflaterView.KEY_CODE_END);
        boolean z2 = true;
        if (!z) {
            this.mUpdateMonitor.setExeDismiss(true);
        }
        boolean z3 = false;
        if (this.mUpdateMonitor.getUserHasTrust(i)) {
            i2 = 3;
        } else if (this.mUpdateMonitor.getUserUnlockedWithBiometric(i) && !isSimPinPukSecure(i)) {
            i2 = 2;
        } else if (KeyguardSecurityModel.SecurityMode.None == this.mCurrentSecuritySelection) {
            KeyguardSecurityModel.SecurityMode securityMode = this.mSecurityModel.getSecurityMode(i);
            if (KeyguardSecurityModel.SecurityMode.None == securityMode) {
                LauncherMessenger.getInstance(this.mContext).sendMessage(1, false);
                i2 = 0;
            } else {
                showSecurityScreen(securityMode);
                i2 = -1;
                z2 = false;
            }
        } else if (z) {
            switch (this.mCurrentSecuritySelection) {
                case Pattern:
                case PIN:
                case Password:
                case PINSix:
                case Numeric:
                case LockDead:
                    i2 = 1;
                    z3 = true;
                    break;
                case Invalid:
                case None:
                default:
                    Log.v(TAG, "Bad security screen " + this.mCurrentSecuritySelection + ", fail safe");
                    showPrimarySecurityScreen(false);
                    i2 = -1;
                    z2 = false;
                    break;
                case SimPin:
                case SimPuk:
                    KeyguardSecurityModel.SecurityMode securityMode2 = this.mSecurityModel.getSecurityMode(i);
                    if (securityMode2 == KeyguardSecurityModel.SecurityMode.None && this.mLockPatternUtils.isLockScreenDisabled(KeyguardUpdateMonitor.getCurrentUser())) {
                        i2 = 4;
                    } else {
                        showSecurityScreen(securityMode2);
                        i2 = -1;
                        z2 = false;
                    }
                    break;
            }
        } else {
            i2 = -1;
            z2 = false;
        }
        if (i2 != -1) {
            this.mMetricsLogger.write(new LogMaker(197).setType(5).setSubtype(i2));
        }
        if (z2) {
            this.mSecurityCallback.finish(z3, i);
        }
        return z2;
    }

    private void showSecurityScreen(KeyguardSecurityModel.SecurityMode securityMode) {
        Log.d(TAG, "showSecurityScreen(" + securityMode + NavigationBarInflaterView.KEY_CODE_END);
        KeyguardSecurityModel.SecurityMode securityMode2 = this.mCurrentSecuritySelection;
        if (securityMode == securityMode2) {
            KeyguardSecurityView securityView = getSecurityView(securityMode2);
            if (securityView != null) {
                securityView.onResume(3);
                return;
            }
            return;
        }
        KeyguardSecurityView securityView2 = getSecurityView(securityMode2);
        KeyguardSecurityView securityView3 = getSecurityView(securityMode);
        if (securityView2 != null) {
            securityView2.onPause();
            securityView2.setKeyguardCallback(this.mNullCallback);
        }
        if (securityMode != KeyguardSecurityModel.SecurityMode.None) {
            securityView3.onResume(2);
            securityView3.setKeyguardCallback(this.mCallback);
        }
        int childCount = this.mSecurityViewFlipper.getChildCount();
        int securityViewIdForMode = getSecurityViewIdForMode(securityMode);
        boolean z = false;
        for (int i = 0; i < childCount; i++) {
            if (this.mSecurityViewFlipper.getChildAt(i).getId() == securityViewIdForMode) {
                this.mSecurityViewFlipper.setDisplayedChild(i);
                break;
            }
        }
        this.mCurrentSecuritySelection = securityMode;
        this.mCurrentSecurityView = securityView3;
        SecurityCallback securityCallback = this.mSecurityCallback;
        if (securityMode != KeyguardSecurityModel.SecurityMode.None && securityView3.needsInput()) {
            z = true;
        }
        securityCallback.onSecurityModeChanged(securityMode, z);
        if (ColorOSFeatureOption.isColorOSStyle()) {
            if (securityMode == KeyguardSecurityModel.SecurityMode.SimPin || securityMode == KeyguardSecurityModel.SecurityMode.SimPuk) {
                this.mUpdateMonitor.stopListeningForFaceUnlock(true);
            }
        }
    }

    private KeyguardSecurityViewFlipper getFlipper() {
        for (int i = 0; i < getChildCount(); i++) {
            View childAt = getChildAt(i);
            if (childAt instanceof KeyguardSecurityViewFlipper) {
                return (KeyguardSecurityViewFlipper) childAt;
            }
        }
        return null;
    }

    private int getSecurityViewIdForMode(KeyguardSecurityModel.SecurityMode securityMode) {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            return ColorKeyguardSecurityModel.getViewIdForMode(securityMode);
        }
        int i = AnonymousClass3.$SwitchMap$com$android$keyguard$KeyguardSecurityModel$SecurityMode[securityMode.ordinal()];
        if (i == 1) {
            return R.id.keyguard_pattern_view;
        }
        if (i == 2) {
            return R.id.keyguard_pin_view;
        }
        if (i == 3) {
            return R.id.keyguard_password_view;
        }
        if (i == 6) {
            return R.id.keyguard_sim_pin_view;
        }
        if (i != 7) {
            return 0;
        }
        return R.id.keyguard_sim_puk_view;
    }

    @VisibleForTesting
    public int getLayoutIdFor(KeyguardSecurityModel.SecurityMode securityMode) {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            return ColorKeyguardSecurityModel.getLayoutIdForMode(securityMode);
        }
        int i = AnonymousClass3.$SwitchMap$com$android$keyguard$KeyguardSecurityModel$SecurityMode[securityMode.ordinal()];
        if (i == 1) {
            return R.layout.keyguard_pattern_view;
        }
        if (i == 2) {
            return R.layout.keyguard_pin_view;
        }
        if (i == 3) {
            return R.layout.keyguard_password_view;
        }
        if (i == 6) {
            return R.layout.keyguard_sim_pin_view;
        }
        if (i != 7) {
            return 0;
        }
        return R.layout.keyguard_sim_puk_view;
    }

    public KeyguardSecurityModel.SecurityMode getSecurityMode() {
        return this.mSecurityModel.getSecurityMode(KeyguardUpdateMonitor.getCurrentUser());
    }

    public KeyguardSecurityModel.SecurityMode getCurrentSecurityMode() {
        return this.mCurrentSecuritySelection;
    }

    public KeyguardSecurityView getCurrentSecurityView() {
        return this.mCurrentSecurityView;
    }

    public void verifyUnlock() {
        this.mIsVerifyUnlockOnly = true;
        showSecurityScreen(getSecurityMode());
    }

    public KeyguardSecurityModel.SecurityMode getCurrentSecuritySelection() {
        return this.mCurrentSecuritySelection;
    }

    public void dismiss(boolean z, int i) {
        this.mCallback.dismiss(z, i);
    }

    @Override // com.android.keyguard.KeyguardSecurityView
    public boolean needsInput() {
        return this.mSecurityViewFlipper.needsInput();
    }

    @Override // com.android.keyguard.KeyguardSecurityView
    public void setKeyguardCallback(KeyguardSecurityCallback keyguardSecurityCallback) {
        this.mSecurityViewFlipper.setKeyguardCallback(keyguardSecurityCallback);
    }

    @Override // com.android.keyguard.KeyguardSecurityView
    public void reset() {
        this.mSecurityViewFlipper.reset();
    }

    @Override // com.android.keyguard.KeyguardSecurityView
    public KeyguardSecurityCallback getCallback() {
        return this.mSecurityViewFlipper.getCallback();
    }

    @Override // com.android.keyguard.KeyguardSecurityView
    public void showPromptReason(int i) {
        if (this.mCurrentSecuritySelection != KeyguardSecurityModel.SecurityMode.None) {
            if (i != 0) {
                Log.i(TAG, "Strong auth required, reason: " + i);
            }
            getSecurityView(this.mCurrentSecuritySelection).showPromptReason(i);
        }
    }

    @Override // com.android.keyguard.KeyguardSecurityView
    public void showMessage(CharSequence charSequence, ColorStateList colorStateList) {
        if (this.mCurrentSecuritySelection != KeyguardSecurityModel.SecurityMode.None) {
            getSecurityView(this.mCurrentSecuritySelection).showMessage(charSequence, colorStateList);
        }
    }

    @Override // com.android.keyguard.KeyguardSecurityView
    public void showUsabilityHint() {
        this.mSecurityViewFlipper.showUsabilityHint();
    }

    @Override // com.android.keyguard.KeyguardSecurityView
    public void onFling(float f, float f2) {
        this.mSecurityViewFlipper.onFling(f, f2);
    }

    @Override // android.view.View
    public WindowInsets onApplyWindowInsets(WindowInsets windowInsets) {
        return windowInsets.consumeSystemWindowInsets();
    }

    @Override // com.android.keyguard.KeyguardSecurityView
    public void setHasDismissAction(boolean z) {
        this.mSecurityViewFlipper.setHasDismissAction(z);
    }

    @Override // com.android.keyguard.KeyguardSecurityView
    public void onFullyHidden() {
        this.mSecurityViewFlipper.onFullyHidden();
    }
}
