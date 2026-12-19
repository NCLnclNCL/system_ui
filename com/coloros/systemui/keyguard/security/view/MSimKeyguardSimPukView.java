package com.coloros.systemui.keyguard.security.view;

import android.content.Context;
import android.telephony.ColorOSTelephonyManager;
import android.util.AttributeSet;
import android.util.Log;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.systemui.R;
import com.coloros.common.feature.CustomizeFeatureOption;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.security.KeyguardSecurityStatistic;
import com.coloros.systemui.keyguard.util.KgdLogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class MSimKeyguardSimPukView extends ColorKeyguardSimPukView {
    private static String TAG = "MSimKeyguardSimPukView";
    private int mSlotId;
    private int mSubId;

    public MSimKeyguardSimPukView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mSlotId = -1;
        this.mSubId = -1;
    }

    @Override // com.coloros.systemui.keyguard.security.view.ColorKeyguardSimPukView, com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    protected void updateMessageDisplay(int i, Object... objArr) {
        String headingMsg;
        if (KeyguardFeatureOption.isSupportOnlySingleCard() && KeyguardFeatureOption.isSupportKeyguardExpVersion()) {
            headingMsg = super.getHeadingMsg(new int[0]);
        } else {
            updateSubIdAndSlotId();
            headingMsg = getHeadingMsg(this.mSlotId);
        }
        int simPukRemains = this.mSimStateHelper.getSimPukRemains(this.mSlotId);
        if (CustomizeFeatureOption.isSupportShowPinpukRemains() && simPukRemains != 10) {
            headingMsg = getRemainMessage(simPukRemains);
            Log.i(TAG, "updateMessageDisplay getRemainMessage = " + headingMsg);
        }
        if (CustomizeFeatureOption.isSupportShowOperatorNotice()) {
            if (simPukRemains == 10) {
                headingMsg = "SIM" + (this.mSlotId + 1) + " : " + this.mContext.getString(R.string.kgd_puk_operator_notice);
            } else if (simPukRemains == 0) {
                if (this.mSimStateHelper.isOperatorSoftBank() || this.mSimStateHelper.isOperatorYMobile()) {
                    headingMsg = "SIM" + (this.mSlotId + 1) + " : " + this.mContext.getString(R.string.kg_sim_puk_blocked_softbank);
                } else {
                    headingMsg = "SIM" + (this.mSlotId + 1) + " : " + this.mContext.getString(R.string.kg_password_wrong_puk_code_dead);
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

    private String getRemainMessage(int i) {
        if (i == -1) {
            return this.mContext.getString(R.string.invalid_puk);
        }
        if (KeyguardFeatureOption.isSupportOnlySingleCard()) {
            return "SIM PUK " + this.mContext.getString(R.string.pinpuk_attempts, Integer.valueOf(i));
        }
        return "SIM" + (this.mSlotId + 1) + " PUK " + this.mContext.getString(R.string.pinpuk_attempts, Integer.valueOf(i));
    }

    @Override // com.coloros.systemui.keyguard.security.view.ColorKeyguardSimPukView, com.coloros.systemui.keyguard.security.view.KeyguardAbsSimView
    protected String getHeadingMsg(int... iArr) {
        int i = this.mSlotId;
        if (iArr != null && iArr.length > 0) {
            i = iArr[0];
        }
        return String.format(this.mContext.getString(R.string.kg_msim_puk_instructions), Integer.valueOf(i + 1));
    }

    private void updateSubIdAndSlotId() {
        int[] simPukLockedIds = this.mSimStateHelper.getSimPukLockedIds();
        if (simPukLockedIds != null && simPukLockedIds.length > 1) {
            this.mSlotId = simPukLockedIds[0];
            this.mSubId = simPukLockedIds[1];
        }
        updateEsimLockedState();
        KgdLogUtil.normal(TAG, "MSimKeyguardSimPukView--updateSubIdAndSlotId(), mSubId=" + this.mSubId + ", mSlotId=" + this.mSlotId);
    }

    private abstract class MSimCheckSimPukThread extends KeyguardAbsSimView.CheckSimThread {
        MSimCheckSimPukThread(String str, String str2, int i, int i2) {
            super(str, str2, i, i2);
            setName("MSimCheckSimPukThread");
        }

        @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSimView.CheckSimThread
        protected int[] supplySimCheckResult() {
            return ColorOSTelephonyManager.getDefault(MSimKeyguardSimPukView.this.mContext).supplyPukReportResult(this.mCheckPuk, this.mCheckPin, this.mCheckSlotId);
        }
    }

    /* JADX WARN: Type inference failed for: r0v3, types: [com.coloros.systemui.keyguard.security.view.MSimKeyguardSimPukView$1] */
    @Override // com.coloros.systemui.keyguard.security.view.ColorKeyguardSimPukView
    protected void verifyPukAndUpdatePin() {
        showSimPukUnlockProgressDialog();
        if (this.mSimCheckInProgress) {
            return;
        }
        this.mSimCheckInProgress = true;
        updateSubIdAndSlotId();
        Log.i(TAG, "verifyPasswordAndUnlock(), mSimCheckInProgress=" + this.mSimCheckInProgress);
        new MSimCheckSimPukThread(this.mStateMachine.getPin(), this.mStateMachine.getPuk(), this.mSlotId, this.mSubId) { // from class: com.coloros.systemui.keyguard.security.view.MSimKeyguardSimPukView.1
            @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSimView.CheckSimThread
            public void onSimCheckResponse(boolean z, int i) {
                String string;
                Log.i(MSimKeyguardSimPukView.TAG, "onSimCheckResponse success=" + z + ", remaining=" + i);
                KeyguardSecurityStatistic.sendOnPasswordChecked(MSimKeyguardSimPukView.this.mContext, z, KeyguardSecurityStatistic.CODE_SECURITY_MODE_SIM_PUK);
                MSimKeyguardSimPukView.this.hideProgressDialog();
                MSimKeyguardSimPukView.this.mStateMachine.reset();
                if (z) {
                    MSimKeyguardSimPukView.this.mUpdateMonitor.reportSimUnlocked(this.mCheckSubId);
                    MSimKeyguardSimPukView.this.mCallback.dismiss(true, KeyguardUpdateMonitor.getCurrentUser());
                } else {
                    String headingMsg = MSimKeyguardSimPukView.this.getHeadingMsg(this.mCheckSlotId);
                    if (KeyguardFeatureOption.isSupportOnlySingleCard()) {
                        headingMsg = headingMsg.replaceAll("1", "");
                        Log.i(MSimKeyguardSimPukView.TAG, "onSimCheckResponse replace the notice string");
                    }
                    if (-1 == i) {
                        string = MSimKeyguardSimPukView.this.mContext.getString(R.string.invalid_puk);
                    } else {
                        string = headingMsg + "\n" + String.format(MSimKeyguardSimPukView.this.mContext.getString(R.string.pinpuk_attempts), Integer.valueOf(i));
                    }
                    if (CustomizeFeatureOption.isSupportShowOperatorNotice() && i == 0) {
                        if (MSimKeyguardSimPukView.this.mSimStateHelper.isOperatorSoftBank() || MSimKeyguardSimPukView.this.mSimStateHelper.isOperatorYMobile()) {
                            string = "SIM" + (MSimKeyguardSimPukView.this.mSlotId + 1) + " : " + MSimKeyguardSimPukView.this.mContext.getString(R.string.kg_sim_puk_blocked_softbank);
                        } else {
                            string = "SIM" + (MSimKeyguardSimPukView.this.mSlotId + 1) + " : " + MSimKeyguardSimPukView.this.mContext.getString(R.string.kg_password_wrong_puk_code_dead);
                        }
                    }
                    if (CustomizeFeatureOption.isSupportHidePukInput()) {
                        if (i == 0) {
                            MSimKeyguardSimPukView.this.setInputVisible(false);
                        } else {
                            MSimKeyguardSimPukView.this.setInputVisible(true);
                        }
                    }
                    MSimKeyguardSimPukView.this.mMessageArea.setMessage(string);
                    MSimKeyguardSimPukView.this.mKeyguardUtils.vibrateLongWhenVerify();
                }
                MSimKeyguardSimPukView.this.mCallback.userActivity();
                MSimKeyguardSimPukView.this.mSimCheckInProgress = false;
            }
        }.start();
    }

    @Override // com.coloros.systemui.keyguard.security.view.ColorKeyguardSimPukView, com.coloros.systemui.keyguard.security.view.KeyguardAbsSimView
    protected int getSlotId() {
        return this.mSlotId;
    }
}
