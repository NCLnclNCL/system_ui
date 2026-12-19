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
public class ColorKeyguardSimPinView extends KeyguardAbsSimView {
    private static String TAG = "KeyguardSimPinView";
    private int mSubId;

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSimView
    protected int getSlotId() {
        return 0;
    }

    public ColorKeyguardSimPinView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mSubId = -1;
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    protected void updateMessageDisplay(int i, Object... objArr) {
        int simPinRemains;
        this.mSubId = this.mSimStateHelper.getSimPinPukSubId(0);
        updateEsimLockedState();
        String headingMsg = getHeadingMsg(new int[0]);
        if (CustomizeFeatureOption.isSupportShowPinpukRemains() && (simPinRemains = this.mSimStateHelper.getSimPinRemains(0)) != 3) {
            headingMsg = getRemainMessage(simPinRemains);
            Log.i(TAG, "updateMessageDisplay getRemainMessage = " + headingMsg);
        }
        this.mMessageArea.setMessage(headingMsg);
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSimView
    protected String getHeadingMsg(int... iArr) {
        return this.mContext.getString(this.mSimStateHelper.getIsAuTelstra() ? R.string.kg_sim_pin_instructions_telstra : R.string.kg_sim_pin_instructions);
    }

    private String getRemainMessage(int i) {
        if (i == -1) {
            return this.mContext.getString(R.string.invalid_pin);
        }
        return "SIM PIN " + this.mContext.getString(R.string.pinpuk_attempts, Integer.valueOf(i));
    }

    private abstract class CheckSimPinThread extends KeyguardAbsSimView.CheckSimThread {
        CheckSimPinThread(String str, int i, int i2) {
            super(str, null, i, i2);
            setName("CheckSimPinThread");
        }

        @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSimView.CheckSimThread
        protected int[] supplySimCheckResult() {
            return ColorOSTelephonyManager.getDefault(ColorKeyguardSimPinView.this.mContext).supplyPinReportResult(this.mCheckPin, this.mCheckSlotId);
        }
    }

    /* JADX WARN: Type inference failed for: r1v3, types: [com.coloros.systemui.keyguard.security.view.ColorKeyguardSimPinView$1] */
    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSimView
    protected void verifyPasswordAndUnlock() {
        String string = this.mPasswordEntry.getText().toString();
        if (string.length() < 4) {
            this.mMessageArea.setMessage(R.string.invalid_pin);
            clearTexts();
            this.mCallback.userActivity();
            this.mKeyguardUtils.vibrateLongWhenVerify();
            return;
        }
        showSimPinUnlockProgressDialog();
        if (this.mSimCheckInProgress) {
            return;
        }
        this.mSimCheckInProgress = true;
        new CheckSimPinThread(string, 0, this.mSubId) { // from class: com.coloros.systemui.keyguard.security.view.ColorKeyguardSimPinView.1
            @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSimView.CheckSimThread
            public void onSimCheckResponse(boolean z, int i) {
                String string2;
                Log.i(ColorKeyguardSimPinView.TAG, "onSimCheckResponse(), success=" + z + ", remaining=" + i);
                KeyguardSecurityStatistic.sendOnPasswordChecked(ColorKeyguardSimPinView.this.mContext, z, KeyguardSecurityStatistic.CODE_SECURITY_MODE_SIM_PIN);
                ColorKeyguardSimPinView.this.hideProgressDialog();
                ColorKeyguardSimPinView.this.clearTexts();
                if (z) {
                    ColorKeyguardSimPinView.this.mUpdateMonitor.reportSimUnlocked(this.mCheckSubId);
                    ColorKeyguardSimPinView.this.mCallback.dismiss(true, KeyguardUpdateMonitor.getCurrentUser());
                } else {
                    String headingMsg = ColorKeyguardSimPinView.this.getHeadingMsg(new int[0]);
                    if (-1 == i) {
                        string2 = ColorKeyguardSimPinView.this.mContext.getString(R.string.invalid_pin);
                    } else {
                        string2 = headingMsg + "\n" + String.format(ColorKeyguardSimPinView.this.mContext.getString(R.string.pinpuk_attempts), Integer.valueOf(i));
                    }
                    ColorKeyguardSimPinView.this.mMessageArea.setMessage(string2);
                    ColorKeyguardSimPinView.this.mKeyguardUtils.vibrateLongWhenVerify();
                }
                ColorKeyguardSimPinView.this.mCallback.userActivity();
                ColorKeyguardSimPinView.this.mSimCheckInProgress = false;
            }
        }.start();
    }

    protected void showSimPinUnlockProgressDialog() {
        if (this.mUnlockProgressDialog == null) {
            this.mUnlockProgressDialog = getUnlockProgressDialog(R.string.kg_sim_unlock_progress_dialog_message);
        }
        this.mUnlockProgressDialog.show();
    }
}
