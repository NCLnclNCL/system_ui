package com.coloros.systemui.keyguard.security.view;

import android.content.Context;
import android.telephony.ColorOSTelephonyManager;
import android.util.AttributeSet;
import android.util.Log;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.systemui.R;
import com.coloros.common.feature.CustomizeFeatureOption;
import com.coloros.systemui.keyguard.security.KeyguardSecurityStatistic;

/* JADX INFO: loaded from: classes2.dex */
public class ColorKeyguardSimPukView extends KeyguardAbsSimView {
    private static String TAG = "KeyguardSimPukView";
    protected StateMachine mStateMachine;
    private int mSubId;

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSimView
    protected int getSlotId() {
        return 0;
    }

    protected class StateMachine {
        private static final int CONFIRM_PIN = 2;
        private static final int DONE = 3;
        private static final int ENTER_PIN = 1;
        private static final int ENTER_PUK = 0;
        private String mPuk = "";
        private String mPin = "";
        private int mState = 0;

        protected StateMachine() {
        }

        private boolean checkPuk() {
            if (ColorKeyguardSimPukView.this.mPasswordEntry.getText().length() < 8) {
                return false;
            }
            this.mPuk = ColorKeyguardSimPukView.this.mPasswordEntry.getText().toString();
            return true;
        }

        private boolean checkPin() {
            int length = ColorKeyguardSimPukView.this.mPasswordEntry.getText().length();
            if (length < 4 || length > 8) {
                return false;
            }
            this.mPin = ColorKeyguardSimPukView.this.mPasswordEntry.getText().toString();
            return true;
        }

        private boolean confirmPin() {
            return this.mPin.equals(ColorKeyguardSimPukView.this.mPasswordEntry.getText().toString());
        }

        protected void next() {
            String string;
            if (ColorKeyguardSimPukView.this.mPasswordEntry.getText().length() <= 0) {
                Log.w(ColorKeyguardSimPukView.TAG, "next length <= 0, return");
                return;
            }
            int i = this.mState;
            if (i == 0) {
                if (!checkPuk()) {
                    string = ColorKeyguardSimPukView.this.mContext.getString(R.string.invalid_puk);
                } else {
                    this.mState = 1;
                    string = ColorKeyguardSimPukView.this.mContext.getString(R.string.keyguard_password_enter_new_pin_code);
                }
            } else if (i == 1) {
                if (checkPin()) {
                    this.mState = 2;
                    string = ColorKeyguardSimPukView.this.mContext.getString(R.string.keyguard_password_Confirm_pin_code);
                } else {
                    string = ColorKeyguardSimPukView.this.mContext.getString(R.string.keyguard_password_enter_new_pin_code) + "\n" + ColorKeyguardSimPukView.this.mContext.getString(R.string.invalid_pin);
                }
            } else if (i != 2) {
                string = null;
            } else if (confirmPin()) {
                this.mState = 3;
                string = ColorKeyguardSimPukView.this.mContext.getString(R.string.keyguard_sim_unlock_progress_dialog_message);
                ColorKeyguardSimPukView.this.verifyPukAndUpdatePin();
            } else {
                this.mState = 1;
                string = ColorKeyguardSimPukView.this.mContext.getString(R.string.keyguard_password_enter_new_pin_code) + "\n" + ColorKeyguardSimPukView.this.mContext.getString(R.string.keyguard_password_Confirm_pin_wrong);
            }
            ColorKeyguardSimPukView.this.clearTexts();
            if (string != null) {
                ColorKeyguardSimPukView.this.mMessageArea.setMessage(string);
            }
        }

        public String getPuk() {
            return this.mPuk;
        }

        public String getPin() {
            return this.mPin;
        }

        public void reset() {
            this.mPuk = "";
            this.mPin = "";
            this.mState = 0;
            ColorKeyguardSimPukView.this.mPasswordEntry.requestFocus();
        }
    }

    public ColorKeyguardSimPukView(Context context) {
        this(context, null);
    }

    public ColorKeyguardSimPukView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mSubId = -1;
        this.mStateMachine = new StateMachine();
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSimView, com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView, com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl, com.android.keyguard.KeyguardSecurityView
    public void onResume(int i) {
        super.onResume(i);
        this.mStateMachine.reset();
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    protected void updateMessageDisplay(int i, Object... objArr) {
        this.mSubId = this.mSimStateHelper.getSimPinPukSubId(0);
        updateEsimLockedState();
        String headingMsg = getHeadingMsg(new int[0]);
        int simPukRemains = this.mSimStateHelper.getSimPukRemains(0);
        if (CustomizeFeatureOption.isSupportShowPinpukRemains() && simPukRemains != 10) {
            headingMsg = getRemainMessage(simPukRemains);
            Log.i(TAG, "updateMessageDisplay getRemainMessage = " + headingMsg);
        }
        if (CustomizeFeatureOption.isSupportShowOperatorNotice()) {
            if (simPukRemains == 10) {
                headingMsg = this.mContext.getString(R.string.kgd_puk_operator_notice);
            } else if (simPukRemains == 0) {
                if (this.mSimStateHelper.isOperatorSoftBank() || this.mSimStateHelper.isOperatorYMobile()) {
                    headingMsg = this.mContext.getString(R.string.kg_sim_puk_blocked_softbank);
                } else {
                    headingMsg = this.mContext.getString(R.string.kg_password_wrong_puk_code_dead);
                }
            }
        }
        if (CustomizeFeatureOption.isSupportHidePukInput()) {
            if (simPukRemains == 0) {
                setInputVisible(false);
            } else {
                setInputVisible(true);
            }
        }
        this.mMessageArea.setMessage(headingMsg);
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSimView
    protected String getHeadingMsg(int... iArr) {
        return this.mContext.getString(this.mSimStateHelper.getIsAuTelstra() ? R.string.keyguard_password_enter_puk_code_telstra : R.string.keyguard_password_enter_puk_code);
    }

    private String getRemainMessage(int i) {
        if (i == -1) {
            return this.mContext.getString(R.string.invalid_puk);
        }
        return "SIM PUK " + this.mContext.getString(R.string.pinpuk_attempts, Integer.valueOf(i));
    }

    private abstract class CheckSimPukThread extends KeyguardAbsSimView.CheckSimThread {
        CheckSimPukThread(String str, String str2, int i, int i2) {
            super(str, str2, i, i2);
            setName("CheckSimPukThread");
        }

        @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSimView.CheckSimThread
        protected int[] supplySimCheckResult() {
            return ColorOSTelephonyManager.getDefault(ColorKeyguardSimPukView.this.mContext).supplyPukReportResult(this.mCheckPuk, this.mCheckPin, this.mCheckSlotId);
        }
    }

    /* JADX WARN: Type inference failed for: r0v2, types: [com.coloros.systemui.keyguard.security.view.ColorKeyguardSimPukView$1] */
    protected void verifyPukAndUpdatePin() {
        showSimPukUnlockProgressDialog();
        if (this.mSimCheckInProgress) {
            return;
        }
        this.mSimCheckInProgress = true;
        new CheckSimPukThread(this.mStateMachine.getPin(), this.mStateMachine.getPuk(), 0, this.mSubId) { // from class: com.coloros.systemui.keyguard.security.view.ColorKeyguardSimPukView.1
            @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSimView.CheckSimThread
            public void onSimCheckResponse(boolean z, int i) {
                String string;
                Log.i(ColorKeyguardSimPukView.TAG, "onSimCheckResponse  success = " + z + ", remaining = " + i);
                KeyguardSecurityStatistic.sendOnPasswordChecked(ColorKeyguardSimPukView.this.mContext, z, KeyguardSecurityStatistic.CODE_SECURITY_MODE_SIM_PUK);
                ColorKeyguardSimPukView.this.hideProgressDialog();
                ColorKeyguardSimPukView.this.mStateMachine.reset();
                if (z) {
                    ColorKeyguardSimPukView.this.mUpdateMonitor.reportSimUnlocked(this.mCheckSubId);
                    ColorKeyguardSimPukView.this.mCallback.dismiss(true, KeyguardUpdateMonitor.getCurrentUser());
                } else {
                    if (-1 == i) {
                        string = ColorKeyguardSimPukView.this.mContext.getString(R.string.invalid_puk);
                    } else {
                        string = "SIM PUK " + String.format(ColorKeyguardSimPukView.this.mContext.getString(R.string.pinpuk_attempts), Integer.valueOf(i));
                    }
                    if (CustomizeFeatureOption.isSupportShowOperatorNotice() && i == 0) {
                        string = (ColorKeyguardSimPukView.this.mSimStateHelper.isOperatorSoftBank() || ColorKeyguardSimPukView.this.mSimStateHelper.isOperatorYMobile()) ? ColorKeyguardSimPukView.this.mContext.getString(R.string.kg_sim_puk_blocked_softbank) : ColorKeyguardSimPukView.this.mContext.getString(R.string.kg_password_wrong_puk_code_dead);
                    }
                    if (CustomizeFeatureOption.isSupportHidePukInput()) {
                        if (i == 0) {
                            ColorKeyguardSimPukView.this.setInputVisible(false);
                        } else {
                            ColorKeyguardSimPukView.this.setInputVisible(true);
                        }
                    }
                    ColorKeyguardSimPukView.this.mMessageArea.setMessage(string);
                    ColorKeyguardSimPukView.this.mKeyguardUtils.vibrateLongWhenVerify();
                }
                ColorKeyguardSimPukView.this.mCallback.userActivity();
                ColorKeyguardSimPukView.this.mSimCheckInProgress = false;
            }
        }.start();
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSimView
    protected void verifyPasswordAndUnlock() {
        this.mStateMachine.next();
    }

    protected void showSimPukUnlockProgressDialog() {
        if (this.mUnlockProgressDialog == null) {
            this.mUnlockProgressDialog = getUnlockProgressDialog(R.string.kg_sim_unlock_progress_dialog_message);
        }
        this.mUnlockProgressDialog.show();
    }
}
