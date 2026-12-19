package com.coloros.systemui.keyguard.security.view;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.os.UserHandle;
import android.telephony.euicc.EuiccManager;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.text.method.TextKeyListener;
import android.util.AttributeSet;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.widget.TextView;
import com.android.internal.telephony.IccCardConstants;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.systemui.R;
import com.color.support.dialog.app.ColorRotatingSpinnerDialog;
import com.color.support.widget.ColorEditText;
import com.color.support.widget.ColorNumericKeyboard;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.security.ISecurityNavProxy;
import com.coloros.systemui.keyguard.security.KeyguardSecurityStatistic;
import com.coloros.systemui.keyguard.security.SecurityTouchListener;
import com.coloros.systemui.keyguard.telephony.SimStateHelper;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialWallpaperInfo;

/* JADX INFO: loaded from: classes2.dex */
public abstract class KeyguardAbsSimView extends KeyguardAbsSecurityView implements View.OnClickListener, TextWatcher {
    private static final String ACTION_DISABLE_ESIM = "com.android.keyguard.disable_esim";
    private static final String[] DIGIT = {"0", "1", "2", "3", "4", "5", "6", "7", "8", "9"};
    private static final int DONE_BUTTON_DEFAULT_TEXT_SIZE_DP = 15;
    protected static final int INVAILD_REMAIN = -1;
    private static final String PERMISSION_SELF = "com.android.systemui.permission.SELF";
    protected static final int PIN_LENGTH = 4;
    private static final int PROGRESS_VALUE = 100;
    protected static final int PUK_LENGTH = 8;
    private static final String TAG = "AbsKeyguardSimView";
    private TextView mActionDoneBtn;
    private AlertDialog mAlertDialog;
    private ColorNumericKeyboard mColorNumericKeyboard;
    private View mEditContainer;
    private EuiccManager mEuiccManager;
    private ColorNumericKeyboard.OnClickItemListener mKeyboardClickItemListener;
    protected ColorEditText mPasswordEntry;
    private BroadcastReceiver mReceiver;
    protected volatile boolean mSimCheckInProgress;
    protected SimStateHelper mSimStateHelper;
    protected Dialog mUnlockProgressDialog;

    @Override // android.text.TextWatcher
    public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    protected boolean canSwitchState() {
        return false;
    }

    protected abstract String getHeadingMsg(int... iArr);

    protected abstract int getSlotId();

    @Override // android.text.TextWatcher
    public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl
    public boolean shouldLockout() {
        return false;
    }

    protected abstract void verifyPasswordAndUnlock();

    /* JADX INFO: Access modifiers changed from: private */
    public void showAlertDialog() {
        AlertDialog alertDialog = this.mAlertDialog;
        if (alertDialog != null) {
            alertDialog.dismiss();
        }
        this.mAlertDialog = new AlertDialog.Builder(this.mContext, 201523207).setMessage(R.string.error_disable_esim_msg).setTitle(R.string.error_disable_esim_title).setCancelable(false).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: com.coloros.systemui.keyguard.security.view.-$$Lambda$KeyguardAbsSimView$fVq45tc4sHMutDkLyoPo6rUYovc
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.dismiss();
            }
        }).create();
        this.mAlertDialog.getWindow().setType(2009);
        this.mAlertDialog.show();
    }

    protected abstract class CheckSimThread extends Thread {
        final String mCheckPin;
        final String mCheckPuk;
        int[] mCheckResult = {-1, -1};
        final int mCheckSlotId;
        final int mCheckSubId;

        protected abstract void onSimCheckResponse(boolean z, int i);

        protected abstract int[] supplySimCheckResult();

        CheckSimThread(String str, String str2, int i, int i2) {
            this.mCheckPin = str;
            this.mCheckPuk = str2;
            this.mCheckSlotId = i;
            this.mCheckSubId = i2;
        }

        @Override // java.lang.Thread
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append(getName());
            sb.append(", checkPin=");
            String str = this.mCheckPin;
            Object objValueOf = PictorialWallpaperInfo.NULL;
            sb.append(str != null ? Integer.valueOf(str.hashCode()) : PictorialWallpaperInfo.NULL);
            sb.append(", checkPuk=");
            String str2 = this.mCheckPuk;
            if (str2 != null) {
                objValueOf = Integer.valueOf(str2.hashCode());
            }
            sb.append(objValueOf);
            sb.append(", checkSlotId=");
            sb.append(this.mCheckSlotId);
            sb.append(", checkResult=");
            sb.append(this.mCheckResult[0]);
            sb.append(", remaining=");
            sb.append(this.mCheckResult[1]);
            return sb.toString();
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            this.mCheckResult = supplySimCheckResult();
            if (this.mCheckResult == null) {
                Log.i(KeyguardAbsSimView.TAG, "run(), mCheckResult = null");
                this.mCheckResult = new int[]{-1, -1};
            }
            Log.i(KeyguardAbsSimView.TAG, "run(), " + toString());
            KeyguardAbsSimView.this.post(new Runnable() { // from class: com.coloros.systemui.keyguard.security.view.-$$Lambda$KeyguardAbsSimView$CheckSimThread$ahqB1u-oyfeq6W1Pt4b-HScbK_s
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$run$0$KeyguardAbsSimView$CheckSimThread();
                }
            });
        }

        public /* synthetic */ void lambda$run$0$KeyguardAbsSimView$CheckSimThread() {
            onSimCheckResponse(this.mCheckResult[0] == 0, this.mCheckResult[1]);
        }
    }

    public KeyguardAbsSimView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.keyguard.security.view.KeyguardAbsSimView.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context2, Intent intent) {
                if (KeyguardAbsSimView.ACTION_DISABLE_ESIM.equals(intent.getAction())) {
                    int resultCode = getResultCode();
                    KgdLogUtil.normal(KeyguardAbsSimView.TAG, "disabling esim, result code = " + resultCode);
                    if (resultCode != 0) {
                        KeyguardAbsSimView.this.showAlertDialog();
                    }
                }
            }
        };
        this.mKeyboardClickItemListener = new ColorNumericKeyboard.OnClickItemListener() { // from class: com.coloros.systemui.keyguard.security.view.KeyguardAbsSimView.2
            @Override // com.color.support.widget.ColorNumericKeyboard.OnClickItemListener
            public void onClickLeft() {
            }

            @Override // com.color.support.widget.ColorNumericKeyboard.OnClickItemListener
            public void onClickRight() {
            }

            @Override // com.color.support.widget.ColorNumericKeyboard.OnClickItemListener
            public void onClickNumber(int i) {
                KgdLogUtil.normal(KeyguardAbsSimView.TAG, "onClickNumber, i = " + i);
                if (i >= 0) {
                    KeyguardAbsSimView.this.mPasswordEntry.append(KeyguardAbsSimView.DIGIT[i]);
                }
            }
        };
        this.mSimStateHelper = SimStateHelper.getInstance(this.mContext);
        if (KeyguardFeatureOption.isSupportEsimCard()) {
            this.mEuiccManager = (EuiccManager) context.getSystemService("euicc");
        }
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView, android.view.View
    @SuppressLint({"ClickableViewAccessibility"})
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mPasswordEntry = (ColorEditText) findViewById(R.id.coloros_keyguard_edit_text);
        this.mPasswordEntry.setFilters(new InputFilter[]{new InputFilter.LengthFilter(8)});
        this.mPasswordEntry.addTextChangedListener(this);
        this.mPasswordEntry.setKeyListener(TextKeyListener.getInstance());
        this.mPasswordEntry.setSelected(true);
        this.mPasswordEntry.setOnClickListener(this);
        this.mPasswordEntry.setOnFocusChangeListener(new View.OnFocusChangeListener() { // from class: com.coloros.systemui.keyguard.security.view.-$$Lambda$KeyguardAbsSimView$oBYSknG52VcBXmstj0_Zxl3xszY
            @Override // android.view.View.OnFocusChangeListener
            public final void onFocusChange(View view, boolean z) {
                KgdLogUtil.normal(KeyguardAbsSimView.TAG, "OnFocusChangeListener onFocusChange hasFocus = " + z);
            }
        });
        this.mPasswordEntry.setShowSoftInputOnFocus(false);
        this.mActionDoneBtn = (TextView) findViewById(R.id.coloros_keyguard_edit_text_done_btn);
        setTextSizeWithoutScale(this.mActionDoneBtn, 15.0f);
        this.mActionDoneBtn.setOnClickListener(this);
        this.mActionDoneBtn.setOnTouchListener(new SecurityTouchListener(null));
        this.mColorNumericKeyboard = (ColorNumericKeyboard) findViewById(R.id.coloros_keyguard_numeric_keyboard);
        this.mColorNumericKeyboard.setOnClickItemListener(this.mKeyboardClickItemListener);
        this.mEditContainer = findViewById(R.id.coloros_keyguard_edit_entry_container);
        if (this.mNavigationBar != null) {
            this.mNavigationBar.forceUpdateNavState(ISecurityNavProxy.NavAction.NAV_BACK_KEY_SHOW_NORMAL_KEYGUARD, 4);
        }
    }

    @Override // android.view.ViewGroup
    protected boolean onRequestFocusInDescendants(int i, Rect rect) {
        return this.mPasswordEntry.requestFocus(i, rect);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        this.mCallback.userActivity();
        if (view.getId() == R.id.coloros_keyguard_edit_text_done_btn) {
            verifyPasswordAndUnlock();
        }
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    public void setInputEnabled(boolean z) {
        KgdLogUtil.normal(TAG, "setInputEnabled = " + z);
        this.mColorNumericKeyboard.setEnabled(z);
        this.mPasswordEntry.setEnabled(z);
        this.mPasswordEntry.setFocusable(z);
        this.mPasswordEntry.setFocusableInTouchMode(z);
        if (z) {
            post(new Runnable() { // from class: com.coloros.systemui.keyguard.security.view.-$$Lambda$KeyguardAbsSimView$C15A6rcjgrZAn9wZAGpNPplmnf0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$setInputEnabled$2$KeyguardAbsSimView();
                }
            });
        } else {
            this.mPasswordEntry.clearFocus();
        }
    }

    public /* synthetic */ void lambda$setInputEnabled$2$KeyguardAbsSimView() {
        if (isShown() && this.mPasswordEntry.isEnabled() && this.mPasswordEntry.isFocusable()) {
            this.mPasswordEntry.requestFocus();
        }
    }

    public void setInputVisible(boolean z) {
        this.mEditContainer.setVisibility(z ? 0 : 8);
        this.mColorNumericKeyboard.setVisibility(z ? 0 : 8);
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    protected void clearTexts() {
        this.mPasswordEntry.setText("");
    }

    @Override // com.coloros.systemui.keyguard.security.ISecurityNavProxy.OnNavClickListener
    public void onDeleteActionLongClickRepeated() {
        Editable text = this.mPasswordEntry.getText();
        if (text != null) {
            this.mPasswordEntry.setText(text.subSequence(0, text.length() - 1));
        }
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView, com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl, com.android.keyguard.KeyguardSecurityView
    public void onPause() {
        super.onPause();
        dismissProgressDialog();
    }

    @Override // android.text.TextWatcher
    public void afterTextChanged(Editable editable) {
        if (editable.length() > 0) {
            this.mActionDoneBtn.setVisibility(0);
            if (this.mNavigationBar != null) {
                this.mNavigationBar.updateNavState(ISecurityNavProxy.NavAction.NAV_BACK_KEY_DELETE_PWD_INPUT);
                return;
            }
            return;
        }
        this.mActionDoneBtn.setVisibility(4);
        if (this.mNavigationBar != null) {
            if (this.mSimStateHelper.isEsimLockedBySlot(getSlotId())) {
                showStopEsimButton(true);
            } else {
                this.mNavigationBar.forceUpdateNavState(ISecurityNavProxy.NavAction.NAV_BACK_KEY_SHOW_NORMAL_KEYGUARD, 4);
            }
        }
    }

    private void showStopEsimButton(boolean z) {
        if (this.mNavigationBar != null) {
            this.mNavigationBar.forceUpdateNavState(ISecurityNavProxy.NavAction.NAV_BACK_KEY_STOP_ESIM, z ? 0 : 4);
        }
    }

    @Override // android.view.View, android.view.KeyEvent.Callback
    public boolean onKeyDown(int i, KeyEvent keyEvent) {
        this.mCallback.userActivity();
        return false;
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView, com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl, com.android.keyguard.KeyguardSecurityView
    public void onResume(int i) {
        super.onResume(i);
        this.mColorNumericKeyboard.setTactileFeedbackEnabled(this.mLockPatternUtils.isTactileFeedbackEnabled());
        updateMessageDisplay(0, new Object[0]);
    }

    protected Dialog getUnlockProgressDialog(int i) {
        Window window;
        ColorRotatingSpinnerDialog colorRotatingSpinnerDialog = new ColorRotatingSpinnerDialog(this.mContext);
        colorRotatingSpinnerDialog.setMax(100);
        colorRotatingSpinnerDialog.setProgress(100);
        colorRotatingSpinnerDialog.setTitle(this.mContext.getString(i));
        colorRotatingSpinnerDialog.getWindow().setBackgroundDrawable(new BitmapDrawable());
        colorRotatingSpinnerDialog.setCancelable(false);
        if (!(this.mContext instanceof Activity) && (window = colorRotatingSpinnerDialog.getWindow()) != null) {
            window.setType(2009);
        }
        return colorRotatingSpinnerDialog;
    }

    protected void hideProgressDialog() {
        Dialog dialog = this.mUnlockProgressDialog;
        if (dialog != null) {
            dialog.hide();
        }
    }

    protected void dismissProgressDialog() {
        Dialog dialog = this.mUnlockProgressDialog;
        if (dialog != null) {
            dialog.dismiss();
            this.mUnlockProgressDialog = null;
        }
    }

    protected void reportSimUnlocked() {
        this.mUpdateMonitor.reportSimUnlocked(SimStateHelper.getDefaultSubscription());
    }

    @Override // com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl
    protected void onSimStateChanged(int i, int i2, IccCardConstants.State state) {
        KgdLogUtil.normal(TAG, "onSimStateChanged(), subId=" + i + ", slotId=" + i2 + ", simState=" + state);
        if (this.mCallback == null || state != IccCardConstants.State.ABSENT) {
            return;
        }
        this.mCallback.dismiss(true, KeyguardUpdateMonitor.getCurrentUser());
    }

    protected void updateEsimLockedState() {
        if (KeyguardFeatureOption.isSupportEsimCard()) {
            showStopEsimButton(this.mSimStateHelper.isEsimLockedBySlot(getSlotId()));
        }
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView, com.coloros.systemui.keyguard.security.ISecurityNavProxy.OnNavClickListener
    public void onBackActionClicked(int i) {
        KgdLogUtil.normal(TAG, "onBackActionClicked, actionType" + i);
        switchToSubscription();
        KeyguardSecurityStatistic.sendOnBackPressed(this.mContext, i);
    }

    private void switchToSubscription() {
        if (KeyguardFeatureOption.isSupportEsimCard()) {
            Intent intent = new Intent(ACTION_DISABLE_ESIM);
            intent.setPackage(this.mContext.getPackageName());
            this.mEuiccManager.switchToSubscription(-1, PendingIntent.getBroadcastAsUser(this.mContext, 0, intent, 134217728, UserHandle.SYSTEM));
        }
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView, com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl, android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (KeyguardFeatureOption.isSupportEsimCard()) {
            this.mContext.registerReceiver(this.mReceiver, new IntentFilter(ACTION_DISABLE_ESIM), "com.android.systemui.permission.SELF", null);
        }
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView, com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl, android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        if (KeyguardFeatureOption.isSupportEsimCard()) {
            this.mContext.unregisterReceiver(this.mReceiver);
            AlertDialog alertDialog = this.mAlertDialog;
            if (alertDialog != null) {
                alertDialog.dismiss();
                this.mAlertDialog = null;
            }
        }
        super.onDetachedFromWindow();
    }
}
