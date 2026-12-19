package com.coloros.systemui.keyguard.security.view;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Rect;
import android.text.InputFilter;
import android.util.AttributeSet;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.TextView;
import com.android.internal.widget.LockPatternUtils;
import com.android.systemui.R;
import com.color.support.widget.ColorEditText;
import com.color.support.widget.ColorNumericKeyboard;
import com.coloros.systemui.aod.aodclock.constant.AodConstants;
import com.coloros.systemui.common.observer.TalkbackObserver;
import com.coloros.systemui.keyguard.security.ISecurityNavProxy;
import com.coloros.systemui.keyguard.security.KeyguardSecurityStatistic;
import com.coloros.systemui.keyguard.security.KeyguardSecuritySwitcher;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
public class ColorKeyguardNumericView extends KeyguardAbsSecurityView {
    private static final float ANIM_SCALE_X_FACTOR = 0.6f;
    private static final float ANIM_TRANS_SCALE_A = 0.5f;
    private static final float ANIM_TRANS_SCALE_B = 0.8f;
    private static final float ANIM_TRANS_SCALE_C = -2.0f;
    private static final float ANIM_TRANS_SCALE_D = 0.6f;
    private static final float ANIM_TRANS_SCALE_E = 3.7f;
    private static final float ANIM_TRANS_SCALE_F = 0.18f;
    private static final float ANIM_TRANS_TO = 1.3f;
    private static final float ANIM_VALUE_ONE = 1.0f;
    private static final float ANIM_VALUE_ZERO = 0.0f;
    private static final String[] DIGIT = {"0", "1", "2", "3", "4", "5", "6", "7", "8", "9"};
    private static final int[] DIGIT_CODE = {7, 8, 9, 10, 11, 12, 13, 14, 15, 16};
    protected static final int MINIMUM_PASSWORD_LENGTH = 4;
    private static final int PIN_PASSWORD_LENGTH = 16;
    private static final String TAG = "KeyguardNumericView";
    private static final int UNLOCK_FAILED_ALPHA_DELAY_TIME = 150;
    private static final int UNLOCK_FAILED_ALPHA_DURATION = 200;
    private static final int UNLOCK_FAILED_ANIMATION_TIME = 450;
    private CheckBox mCheckBox;
    private ColorNumericKeyboard mColorNumericKeyboard;
    private View mEditContainer;
    private View mEntryBg;
    private InputConnection mInputConnection;
    private int mInputPsdNum;
    private ColorNumericKeyboard.OnClickItemListener mKeyboardClickItemListener;
    private ColorEditText mNumericEntry;
    private ArrayList<String> mPwds;
    private AnimatorSet mUnlockFailedAnimSet;

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    protected String getPasswordMode() {
        return KeyguardSecurityStatistic.CODE_SECURITY_MODE_NUMERIC;
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    protected int getPasswordQuality() {
        return 196608;
    }

    public float translationValueForScale(float f) {
        if (f >= 0.5f) {
            return f > 0.8f ? (f - 1.3f) * f : ((f - 0.6f) * (f - ANIM_TRANS_SCALE_E)) + ANIM_TRANS_SCALE_F;
        }
        float f2 = f - 0.5f;
        return (ANIM_TRANS_SCALE_C * f2 * f2) + 0.5f;
    }

    static /* synthetic */ int access$108(ColorKeyguardNumericView colorKeyguardNumericView) {
        int i = colorKeyguardNumericView.mInputPsdNum;
        colorKeyguardNumericView.mInputPsdNum = i + 1;
        return i;
    }

    public ColorKeyguardNumericView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mKeyboardClickItemListener = new ColorNumericKeyboard.OnClickItemListener() { // from class: com.coloros.systemui.keyguard.security.view.ColorKeyguardNumericView.1
            @Override // com.color.support.widget.ColorNumericKeyboard.OnClickItemListener
            public void onClickLeft() {
            }

            @Override // com.color.support.widget.ColorNumericKeyboard.OnClickItemListener
            public void onClickNumber(int i) {
                boolean z = i >= 0 && i < ColorKeyguardNumericView.DIGIT_CODE.length;
                KgdLogUtil.normal(ColorKeyguardNumericView.TAG, "onClickNumber, index=" + ColorKeyguardNumericView.this.mInputPsdNum + ", isValid=" + z);
                if (z && ColorKeyguardNumericView.this.mInputPsdNum < 16 && ColorKeyguardNumericView.this.mInputPsdNum >= 0) {
                    ColorKeyguardNumericView.access$108(ColorKeyguardNumericView.this);
                    if (i < ColorKeyguardNumericView.DIGIT.length) {
                        ColorKeyguardNumericView.this.mPwds.add(ColorKeyguardNumericView.DIGIT[i]);
                    }
                    if (ColorKeyguardNumericView.this.mNavigationBar != null) {
                        ColorKeyguardNumericView.this.mNavigationBar.updateNavState(ISecurityNavProxy.NavAction.NAV_BACK_KEY_DELETE_PWD_INPUT);
                    }
                    ColorKeyguardNumericView.this.sendDownUpKeyEvents(ColorKeyguardNumericView.DIGIT_CODE[i]);
                    ColorKeyguardNumericView.this.updateNumericKeyboard();
                }
                ColorKeyguardNumericView.this.stopFaceChecking();
            }

            @Override // com.color.support.widget.ColorNumericKeyboard.OnClickItemListener
            public void onClickRight() {
                ColorKeyguardNumericView.this.verifyPasswordAndUnlock();
            }
        };
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    protected void setInputEnabled(boolean z) {
        KgdLogUtil.normal(TAG, " setInputEnabled = " + z);
        this.mColorNumericKeyboard.setEnabled(z);
        this.mNumericEntry.setEnabled(z);
        this.mNumericEntry.setFocusable(z);
        this.mNumericEntry.setFocusableInTouchMode(z);
        if (z) {
            post(new Runnable() { // from class: com.coloros.systemui.keyguard.security.view.-$$Lambda$ColorKeyguardNumericView$scvm_FcNB4PTrg_imTqnBYw39MY
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$setInputEnabled$0$ColorKeyguardNumericView();
                }
            });
        } else {
            this.mNumericEntry.clearFocus();
        }
        this.mNumericEntry.setShowSoftInputOnFocus(false);
        this.mCheckBox.setEnabled(z);
    }

    public /* synthetic */ void lambda$setInputEnabled$0$ColorKeyguardNumericView() {
        if (isShown() && this.mNumericEntry.isEnabled()) {
            this.mNumericEntry.requestFocus();
        }
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView, android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mEditContainer = findViewById(R.id.coloros_keyguard_edit_entry_container);
        this.mNumericEntry = (ColorEditText) findViewById(R.id.coloros_keyguard_edit_text);
        this.mInputConnection = this.mNumericEntry.onCreateInputConnection(new EditorInfo());
        this.mNumericEntry.setSelected(true);
        this.mNumericEntry.setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.keyguard.security.view.-$$Lambda$ColorKeyguardNumericView$mh55MBkQXsEYsDsBqG95suWctW8
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$onFinishInflate$1$ColorKeyguardNumericView(view);
            }
        });
        this.mNumericEntry.setFilters(new InputFilter[]{new InputFilter.LengthFilter(16)});
        this.mEntryBg = findViewById(R.id.coloros_keyguard_edit_text_bg);
        if (this.mIsClosedSuperFirewall) {
            this.mNumericEntry.setOnEditorActionListener(new TextView.OnEditorActionListener() { // from class: com.coloros.systemui.keyguard.security.view.-$$Lambda$ColorKeyguardNumericView$pvttMybm8xv6-jdD0kMvFcgDHE4
                @Override // android.widget.TextView.OnEditorActionListener
                public final boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                    return this.f$0.lambda$onFinishInflate$2$ColorKeyguardNumericView(textView, i, keyEvent);
                }
            });
        }
        this.mColorNumericKeyboard = (ColorNumericKeyboard) findViewById(R.id.coloros_keyguard_numeric_keyboard);
        this.mColorNumericKeyboard.setOnClickItemListener(this.mKeyboardClickItemListener);
        this.mPwds = new ArrayList<>();
        this.mCheckBox = (CheckBox) findViewById(R.id.coloros_keyguard_edit_text_check_box);
        this.mCheckBox.setVisibility(0);
        this.mCheckBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.coloros.systemui.keyguard.security.view.-$$Lambda$ColorKeyguardNumericView$au6YSARq95qPPSN3wS4VTA79KN8
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                this.f$0.lambda$onFinishInflate$3$ColorKeyguardNumericView(compoundButton, z);
            }
        });
    }

    public /* synthetic */ void lambda$onFinishInflate$1$ColorKeyguardNumericView(View view) {
        this.mCallback.userActivity();
    }

    public /* synthetic */ boolean lambda$onFinishInflate$2$ColorKeyguardNumericView(TextView textView, int i, KeyEvent keyEvent) {
        boolean z = keyEvent == null && (i == 0 || i == 6 || i == 5);
        boolean z2 = keyEvent != null && keyEvent.getAction() == 0;
        if (!z && !z2) {
            return false;
        }
        verifyPasswordAndUnlock();
        return true;
    }

    public /* synthetic */ void lambda$onFinishInflate$3$ColorKeyguardNumericView(CompoundButton compoundButton, boolean z) {
        this.mNumericEntry.setInputType(z ? 145 : AodConstants.QQ_INCALL_ID_HANGUP_ID);
    }

    @Override // android.view.ViewGroup
    protected boolean onRequestFocusInDescendants(int i, Rect rect) {
        return this.mColorNumericKeyboard.requestFocus(i, rect);
    }

    @Override // com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl, com.android.keyguard.KeyguardSecurityView
    public void setLockPatternUtils(LockPatternUtils lockPatternUtils) {
        super.setLockPatternUtils(lockPatternUtils);
        this.mColorNumericKeyboard.setTactileFeedbackEnabled(lockPatternUtils.isTactileFeedbackEnabled());
    }

    public void sendDownUpKeyEvents(int i) {
        if (TalkbackObserver.isTalkbackEnabled(this.mContext)) {
            setEditText();
        } else {
            this.mInputConnection.sendKeyEvent(new KeyEvent(0, i));
        }
    }

    @Override // com.coloros.systemui.keyguard.security.ISecurityNavProxy.OnNavClickListener
    public void onDeleteActionLongClickRepeated() {
        changeFocusToPre();
    }

    private void changeFocusToPre() {
        int i = this.mInputPsdNum;
        if (i > 16 || i <= 0 || this.mNumericEntry.getSelectionStart() <= 0) {
            return;
        }
        this.mInputPsdNum--;
        if (this.mInputPsdNum < 0) {
            this.mInputPsdNum = 0;
        }
        if (this.mInputPsdNum == 0) {
            updateNavStateToBack();
        }
        int size = this.mPwds.size() - 1;
        if (size >= 0) {
            this.mPwds.remove(size);
        }
        sendDownUpKeyEvents(67);
        updateNumericKeyboard();
    }

    public void setEditText() {
        if (this.mNumericEntry == null || this.mPwds == null) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        if (this.mPwds.size() > 0) {
            for (int i = 0; i < this.mPwds.size(); i++) {
                sb.append(this.mPwds.get(i));
            }
        }
        this.mNumericEntry.setText(sb);
    }

    public void updateKeyboardFinishButton(boolean z) {
        KgdLogUtil.normal(TAG, "updateKeyboardFinishButton, show = " + z);
        if (z) {
            ColorNumericKeyboard colorNumericKeyboard = this.mColorNumericKeyboard;
            colorNumericKeyboard.setRightStyle(colorNumericKeyboard.mFinishStyle);
        } else {
            this.mColorNumericKeyboard.setRightStyle(null);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateNumericKeyboard() {
        if (this.mPwds.size() >= 4) {
            updateKeyboardFinishButton(true);
        } else {
            updateKeyboardFinishButton(false);
        }
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    protected void clearTexts() {
        this.mNumericEntry.setText("");
        updateKeyboardFinishButton(false);
        this.mPwds.clear();
        this.mInputPsdNum = 0;
        updateNavStateToBack();
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    protected void initKeyguardSecuritySwitcher() {
        this.mSwitcher = new KeyguardSecuritySwitcher(this, this.mMessageArea, this.mEditContainer, null, this.mColorNumericKeyboard, this.mNavigationBar, this.mForgetPwBtn, this.mShowPwBtn);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void fillTexts() {
        this.mNumericEntry.setText("******");
    }

    protected void verifyPasswordAndUnlock() {
        StringBuilder sb = new StringBuilder();
        if (this.mPwds.size() > 0) {
            for (int i = 0; i < this.mPwds.size(); i++) {
                sb.append(this.mPwds.get(i));
            }
        } else {
            sb.append((CharSequence) this.mNumericEntry.getText());
        }
        String string = sb.toString();
        setInputEnabled(false);
        clearPendingLockCheck();
        if (sb.length() < 4) {
            KgdLogUtil.normal(TAG, "verifyPasswordAndUnlock(), length < 4, return.");
            setInputEnabled(true);
            this.mPwds.clear();
        } else {
            setHypnusAction();
            startPendingLockCheck(string);
            this.mPwds.clear();
            updateNumericKeyboard();
        }
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView, com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl, com.android.keyguard.KeyguardSecurityView
    public void onResume(int i) {
        super.onResume(i);
        this.mColorNumericKeyboard.setTactileFeedbackEnabled(this.mLockPatternUtils.isTactileFeedbackEnabled());
        this.mCheckBox.requestLayout();
        if (i == 1) {
            updateNavStateToBack();
        }
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView, com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl, com.android.keyguard.KeyguardSecurityView
    public void reset() {
        super.reset();
        this.mCheckBox.setChecked(false);
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    protected void unLockFailedAnimation(int i) {
        this.mInputPsdNum = 0;
        updateNavStateToBack();
        if (this.mUnlockFailedAnimSet == null) {
            initUnlockFailedAnimSet();
        }
        if (this.mUnlockFailedAnimSet.isRunning()) {
            return;
        }
        this.mUnlockFailedAnimSet.start();
    }

    private void initUnlockFailedAnimSet() {
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.3f);
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.coloros.systemui.keyguard.security.view.-$$Lambda$ColorKeyguardNumericView$XdWYlS2sbM8k6I2bMZLvTbx_G2U
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                this.f$0.lambda$initUnlockFailedAnimSet$4$ColorKeyguardNumericView(valueAnimator);
            }
        });
        valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: com.coloros.systemui.keyguard.security.view.ColorKeyguardNumericView.2
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
                ColorKeyguardNumericView.this.mEntryBg.setScaleX(1.0f);
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                ColorKeyguardNumericView.this.mEntryBg.setScaleX(1.0f);
            }
        });
        valueAnimatorOfFloat.setDuration(450L);
        ObjectAnimator objectAnimatorOfFloat = ObjectAnimator.ofFloat(this.mNumericEntry, "alpha", 1.0f, 0.0f);
        objectAnimatorOfFloat.setDuration(200L);
        objectAnimatorOfFloat.setStartDelay(150L);
        objectAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: com.coloros.systemui.keyguard.security.view.ColorKeyguardNumericView.3
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
                ColorKeyguardNumericView.this.fillTexts();
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                ColorKeyguardNumericView.this.clearTexts();
                ColorKeyguardNumericView.this.mNumericEntry.setAlpha(1.0f);
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
                ColorKeyguardNumericView.this.clearTexts();
                ColorKeyguardNumericView.this.mNumericEntry.setAlpha(1.0f);
            }
        });
        this.mUnlockFailedAnimSet = new AnimatorSet();
        this.mUnlockFailedAnimSet.playTogether(valueAnimatorOfFloat, objectAnimatorOfFloat);
    }

    public /* synthetic */ void lambda$initUnlockFailedAnimSet$4$ColorKeyguardNumericView(ValueAnimator valueAnimator) {
        this.mEntryBg.setScaleX((translationValueForScale(((Float) valueAnimator.getAnimatedValue()).floatValue()) * 0.6f) + 1.0f);
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView, android.view.ViewGroup, android.view.View
    public boolean dispatchKeyEvent(KeyEvent keyEvent) {
        if (keyEvent.getKeyCode() == 66) {
            KgdLogUtil.normal(TAG, "verifyPasswordAndUnlock, when KEYCODE_ENTER.");
            verifyPasswordAndUnlock();
        }
        return super.dispatchKeyEvent(keyEvent);
    }

    private void updateNavStateToBack() {
        this.mNavigationBar.updateNavStateToBack();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl
    public void onPendingLockCheckedFailed(int i, int i2) {
        super.onPendingLockCheckedFailed(i, i2);
        this.mKeyguardUtils.vibrateLongWhenVerifyFail();
        if (i2 <= 0) {
            unLockFailedAnimation(1);
        }
    }
}
