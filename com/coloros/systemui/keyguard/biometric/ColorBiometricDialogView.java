package com.coloros.systemui.keyguard.biometric;

import android.app.admin.DevicePolicyManager;
import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.os.Binder;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.UserManager;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.Interpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.android.systemui.Interpolators;
import com.android.systemui.R;
import com.android.systemui.biometrics.DialogViewCallback;
import com.android.systemui.util.leak.RotationUtils;
import com.color.settingslib.provider.ColorSearchIndexablesContract;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;

/* JADX INFO: loaded from: classes2.dex */
public abstract class ColorBiometricDialogView extends LinearLayout {
    private static final int ANIMATION_DURATION_AWAY = 350;
    private static final int ANIMATION_DURATION_SHOW = 250;
    public static final long DURATION_DELAY_TIME = 1000;
    public static final long DURATION_SHAKE_TIME = 800;
    private static final String KEY_CONFIRM_VISIBILITY = "key_confirm_visibility";
    private static final String KEY_STATE = "key_state";
    protected static final int MSG_RESET_MESSAGE = 1;
    protected static final int MSG_RESET_TITLE = 2;
    public static final int STATE_AUTHENTICATED = 4;
    protected static final int STATE_AUTHENTICATING = 1;
    protected static final int STATE_ERROR = 2;
    protected static final int STATE_IDLE = 0;
    public static final int STATE_PENDING_CONFIRMATION = 3;
    private static final String TAG = "ColorBiometricDialogView";
    public static final String USE_DEFAULT_BIOMETRIC = "use_default_biometric";
    private final float mAnimationTranslationOffset;
    protected final ImageView mBiometricIcon;
    private Bundle mBundle;
    protected final DialogViewCallback mCallback;
    protected final TextView mCancelButton;
    protected final TextView mConfirmButton;
    protected final TextView mDescriptionText;
    private final DevicePolicyManager mDevicePolicyManager;
    protected final LinearLayout mDialog;
    private final float mDialogWidth;
    protected Handler mHandler;
    public boolean mIsErrorReceived;
    protected final ViewGroup mLayout;
    private final Interpolator mLinearOutSlowIn;
    protected final TextView mNegativeButton;
    protected boolean mRequireConfirmation;
    private Bundle mRestoredState;
    private final Runnable mShowAnimationRunnable;
    private boolean mSkipIntro;
    private int mState;
    protected final TextView mSubtitleText;
    public CharSequence mTitleMessage;
    protected final ColorBiometricFailedTextView mTitleText;
    private int mUserId;
    private final UserManager mUserManager;
    private boolean mWasForceRemoved;
    private final WindowManager mWindowManager;
    private final IBinder mWindowToken;

    public abstract int getAuthenticatedAccessibilityResourceId();

    public abstract int getDelayAfterAuthenticatedDurationMs();

    protected abstract int getHintStringResourceId();

    protected abstract int getIconDescriptionResourceId();

    protected abstract void handleResetMessage();

    public void onDialogAnimatedIn() {
    }

    public void onHelpReceived(String str) {
    }

    protected abstract boolean shouldGrayAreaDismissDialog();

    protected abstract void updateIcon(int i, int i2);

    /* JADX INFO: renamed from: com.coloros.systemui.keyguard.biometric.ColorBiometricDialogView$1, reason: invalid class name */
    class AnonymousClass1 implements Runnable {
        AnonymousClass1() {
        }

        @Override // java.lang.Runnable
        public void run() {
            ColorBiometricDialogView.this.mLayout.animate().alpha(1.0f).setDuration(250L).setInterpolator(ColorBiometricDialogView.this.mLinearOutSlowIn).withLayer().start();
            ColorBiometricDialogView.this.mDialog.animate().translationY(0.0f).setDuration(250L).setInterpolator(ColorBiometricDialogView.this.mLinearOutSlowIn).withLayer().withEndAction(new Runnable() { // from class: com.coloros.systemui.keyguard.biometric.-$$Lambda$ColorBiometricDialogView$1$Bnaq_4fpkl8nph_atxE5oD58J4o
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$run$0$ColorBiometricDialogView$1();
                }
            }).start();
        }

        public /* synthetic */ void lambda$run$0$ColorBiometricDialogView$1() {
            ColorBiometricDialogView.this.onDialogAnimatedIn();
        }
    }

    public ColorBiometricDialogView(Context context, DialogViewCallback dialogViewCallback) {
        super(context);
        this.mWindowToken = new Binder();
        this.mState = 0;
        this.mShowAnimationRunnable = new AnonymousClass1();
        this.mHandler = new Handler() { // from class: com.coloros.systemui.keyguard.biometric.ColorBiometricDialogView.2
            @Override // android.os.Handler
            public void handleMessage(Message message) {
                int i = message.what;
                if (i == 1) {
                    ColorBiometricDialogView.this.handleResetMessage();
                    return;
                }
                if (i == 2) {
                    ColorBiometricDialogView.this.handleResetTitle();
                    return;
                }
                Log.e(ColorBiometricDialogView.TAG, "Unhandled message: " + message.what);
            }
        };
        this.mCallback = dialogViewCallback;
        this.mLinearOutSlowIn = Interpolators.LINEAR_OUT_SLOW_IN;
        this.mWindowManager = (WindowManager) this.mContext.getSystemService(WindowManager.class);
        this.mUserManager = (UserManager) this.mContext.getSystemService(UserManager.class);
        this.mDevicePolicyManager = (DevicePolicyManager) this.mContext.getSystemService(DevicePolicyManager.class);
        this.mAnimationTranslationOffset = getResources().getDimension(R.dimen.biometric_dialog_animation_translation_offset);
        DisplayMetrics displayMetrics = new DisplayMetrics();
        this.mWindowManager.getDefaultDisplay().getMetrics(displayMetrics);
        this.mDialogWidth = Math.min(displayMetrics.widthPixels, displayMetrics.heightPixels);
        this.mLayout = (ViewGroup) LayoutInflater.from(getContext()).inflate(R.layout.color_biometric_dialog, (ViewGroup) this, false);
        addView(this.mLayout);
        this.mLayout.setOnKeyListener(new View.OnKeyListener() { // from class: com.coloros.systemui.keyguard.biometric.ColorBiometricDialogView.3
            boolean downPressed = false;

            @Override // android.view.View.OnKeyListener
            public boolean onKey(View view, int i, KeyEvent keyEvent) {
                if (i != 4) {
                    return false;
                }
                if (keyEvent.getAction() == 0 && !this.downPressed) {
                    this.downPressed = true;
                } else if (keyEvent.getAction() == 0) {
                    this.downPressed = false;
                } else if (keyEvent.getAction() == 1 && this.downPressed) {
                    this.downPressed = false;
                    ColorBiometricDialogView.this.mCallback.onUserCanceled();
                }
                return true;
            }
        });
        this.mDialog = (LinearLayout) this.mLayout.findViewById(R.id.dialog);
        this.mTitleText = (ColorBiometricFailedTextView) this.mLayout.findViewById(R.id.title);
        this.mSubtitleText = (TextView) this.mLayout.findViewById(R.id.subtitle);
        this.mDescriptionText = (TextView) this.mLayout.findViewById(R.id.description);
        this.mBiometricIcon = (ImageView) this.mLayout.findViewById(R.id.biometric_icon);
        this.mCancelButton = (TextView) this.mLayout.findViewById(R.id.color_biometric_cancel);
        this.mNegativeButton = (TextView) this.mLayout.findViewById(R.id.color_biometric_to_lock);
        this.mConfirmButton = (TextView) this.mLayout.findViewById(R.id.color_biometric_confirm);
        if (isNightMode()) {
            this.mTitleText.setTextColor(-1);
            this.mSubtitleText.setTextColor(-1);
            this.mDescriptionText.setTextColor(-1);
        }
        this.mBiometricIcon.setContentDescription(getResources().getString(getIconDescriptionResourceId()));
        this.mCancelButton.setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.keyguard.biometric.-$$Lambda$ColorBiometricDialogView$EeCZwJeskANc3wFYz4TBK5WJdIs
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$new$0$ColorBiometricDialogView(view);
            }
        });
        this.mNegativeButton.setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.keyguard.biometric.-$$Lambda$ColorBiometricDialogView$F7x8_Z3cFTdPW_gjUmNuhRy4Nac
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$new$1$ColorBiometricDialogView(view);
            }
        });
        this.mConfirmButton.setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.keyguard.biometric.-$$Lambda$ColorBiometricDialogView$E604FMXYmRrK7bYVPDwK3vXOKeE
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$new$2$ColorBiometricDialogView(view);
            }
        });
        this.mLayout.setFocusableInTouchMode(true);
        this.mLayout.requestFocus();
    }

    public /* synthetic */ void lambda$new$0$ColorBiometricDialogView(View view) {
        this.mCallback.onUserCanceled();
    }

    public /* synthetic */ void lambda$new$1$ColorBiometricDialogView(View view) {
        int i = this.mState;
        if (i == 3 || i == 4) {
            this.mCallback.onUserCanceled();
        } else {
            this.mCallback.onNegativePressed();
        }
    }

    public /* synthetic */ void lambda$new$2$ColorBiometricDialogView(View view) {
        Handler handler = this.mHandler;
        final DialogViewCallback dialogViewCallback = this.mCallback;
        dialogViewCallback.getClass();
        handler.postDelayed(new Runnable() { // from class: com.coloros.systemui.keyguard.biometric.-$$Lambda$6wDwzm9XU83RSAD0NlooVi69G2o
            @Override // java.lang.Runnable
            public final void run() {
                dialogViewCallback.onPositivePressed();
            }
        }, getDelayAfterAuthenticatedDurationMs());
    }

    public void onSaveState(Bundle bundle) {
        bundle.putInt(KEY_CONFIRM_VISIBILITY, this.mNegativeButton.getVisibility());
        bundle.putInt(KEY_STATE, this.mState);
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        ImageView imageView = (ImageView) this.mLayout.findViewById(R.id.background);
        if (this.mUserManager.isManagedProfile(this.mUserId)) {
            Drawable drawable = getResources().getDrawable(R.drawable.work_challenge_background, this.mContext.getTheme());
            drawable.setColorFilter(this.mDevicePolicyManager.getOrganizationColorForUser(this.mUserId), PorterDuff.Mode.DARKEN);
            imageView.setImageDrawable(drawable);
        } else {
            imageView.setImageDrawable(null);
            imageView.setBackgroundColor(getResources().getColor(R.color.color_biometric_dialog_dim_color));
        }
        if (RotationUtils.getRotation(this.mContext) != 0) {
            this.mDialog.getLayoutParams().width = (int) this.mDialogWidth;
        }
        if (this.mRestoredState == null) {
            updateState(1);
        } else {
            updateState(this.mState);
        }
        this.mTitleMessage = this.mBundle.getCharSequence(ColorSearchIndexablesContract.RawData.COLUMN_TITLE);
        this.mTitleText.setVisibility(0);
        this.mTitleText.setText(this.mTitleMessage);
        CharSequence charSequence = this.mBundle.getCharSequence("subtitle");
        if (TextUtils.isEmpty(charSequence)) {
            this.mSubtitleText.setVisibility(8);
        } else {
            this.mSubtitleText.setVisibility(0);
            this.mSubtitleText.setText(charSequence);
        }
        CharSequence charSequence2 = this.mBundle.getCharSequence("description");
        if (TextUtils.isEmpty(charSequence2)) {
            this.mDescriptionText.setVisibility(8);
        } else {
            this.mDescriptionText.setVisibility(0);
            this.mDescriptionText.setText(charSequence2);
        }
        CharSequence charSequence3 = this.mBundle.getCharSequence("negative_text");
        if (TextUtils.isEmpty(charSequence3)) {
            this.mNegativeButton.setVisibility(8);
        } else {
            this.mNegativeButton.setText(charSequence3);
        }
        if (isUseDefaultNegative()) {
            this.mNegativeButton.setText(getResources().getString(R.string.color_biometric_password));
            this.mCancelButton.setVisibility(0);
        } else {
            this.mNegativeButton.setVisibility(0);
            this.mCancelButton.setVisibility(8);
        }
        if (this.mWasForceRemoved || this.mSkipIntro) {
            this.mLayout.animate().cancel();
            this.mDialog.animate().cancel();
            this.mDialog.setAlpha(1.0f);
            this.mDialog.setTranslationY(0.0f);
            this.mLayout.setAlpha(1.0f);
        } else {
            this.mDialog.setTranslationY(this.mAnimationTranslationOffset);
            this.mLayout.setAlpha(0.0f);
            postOnAnimation(this.mShowAnimationRunnable);
        }
        this.mWasForceRemoved = false;
        this.mSkipIntro = false;
    }

    public void startDismiss() {
        final Runnable runnable = new Runnable() { // from class: com.coloros.systemui.keyguard.biometric.-$$Lambda$ColorBiometricDialogView$ryog5WpE2phfP3SZsCFVdYBVqS4
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$startDismiss$3$ColorBiometricDialogView();
            }
        };
        if (!isAttachedToWindow()) {
            this.mWindowManager.removeView(this);
            updateState(0);
        } else {
            postOnAnimation(new Runnable() { // from class: com.coloros.systemui.keyguard.biometric.-$$Lambda$ColorBiometricDialogView$K8CVD0w2ZZlLufn7QiZ3-tZCy3o
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$startDismiss$4$ColorBiometricDialogView(runnable);
                }
            });
        }
    }

    public /* synthetic */ void lambda$startDismiss$3$ColorBiometricDialogView() {
        this.mWindowManager.removeView(this);
        handleResetMessage();
        updateState(0);
    }

    public /* synthetic */ void lambda$startDismiss$4$ColorBiometricDialogView(Runnable runnable) {
        this.mLayout.animate().alpha(0.0f).setDuration(350L).setInterpolator(this.mLinearOutSlowIn).withLayer().start();
        this.mDialog.animate().translationY(this.mAnimationTranslationOffset).setDuration(350L).setInterpolator(this.mLinearOutSlowIn).withLayer().withEndAction(runnable).start();
    }

    public void forceRemove() {
        this.mLayout.animate().cancel();
        this.mDialog.animate().cancel();
        this.mWindowManager.removeView(this);
        this.mWasForceRemoved = true;
    }

    public void setSkipIntro(boolean z) {
        this.mSkipIntro = z;
    }

    public boolean isUseDefaultNegative() {
        return MultiUserContentHelper.getSecureIntValue(this.mContext, USE_DEFAULT_BIOMETRIC, 0) == 1;
    }

    public void setBundle(Bundle bundle) {
        this.mBundle = bundle;
    }

    public void setRequireConfirmation(boolean z) {
        this.mRequireConfirmation = z;
    }

    public boolean requiresConfirmation() {
        return this.mRequireConfirmation;
    }

    public void setUserId(int i) {
        this.mUserId = i;
    }

    public ViewGroup getLayout() {
        return this.mLayout;
    }

    protected void showTemporaryMessage(String str) {
        this.mHandler.removeMessages(1);
        Handler handler = this.mHandler;
        handler.sendMessageDelayed(handler.obtainMessage(1), 2000L);
    }

    public void onAuthenticationFailed(String str) {
        this.mIsErrorReceived = false;
        updateState(2);
        this.mTitleText.startShake();
        this.mHandler.removeMessages(1);
        Handler handler = this.mHandler;
        handler.sendMessageDelayed(handler.obtainMessage(2), 1000L);
        showTemporaryMessage(str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleResetTitle() {
        this.mTitleText.setText(this.mTitleMessage);
    }

    public void onErrorReceived(String str) {
        this.mIsErrorReceived = true;
        updateState(2);
        showTemporaryMessage(str);
        this.mCallback.onErrorShown();
    }

    public void updateState(int i) {
        if (i == 3) {
            this.mHandler.removeMessages(1);
            this.mNegativeButton.setVisibility(isUseDefaultNegative() ? 8 : 0);
            this.mConfirmButton.setVisibility(0);
            this.mConfirmButton.setEnabled(true);
        } else if (i == 2) {
            if (isUseDefaultNegative()) {
                this.mCancelButton.setVisibility(0);
                this.mNegativeButton.setVisibility(0);
            }
            this.mConfirmButton.setVisibility(8);
        }
        updateIcon(this.mState, i);
        this.mState = i;
    }

    public void restoreState(Bundle bundle) {
        this.mRestoredState = bundle;
        this.mNegativeButton.setVisibility(bundle.getInt(KEY_CONFIRM_VISIBILITY));
        this.mState = bundle.getInt(KEY_STATE);
    }

    protected int getState() {
        return this.mState;
    }

    protected boolean isNightMode() {
        return 32 == (getResources().getConfiguration().uiMode & 48);
    }

    @Override // android.view.View
    public WindowManager.LayoutParams getLayoutParams() {
        WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams(-1, -1, 2014, 16777216, -3);
        layoutParams.privateFlags |= 16;
        layoutParams.setTitle(TAG);
        layoutParams.token = this.mWindowToken;
        return layoutParams;
    }
}
