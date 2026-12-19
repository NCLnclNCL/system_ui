package com.coloros.systemui.keyguard.security.view;

import android.content.Context;
import android.telephony.ColorOSTelephonyManager;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.util.AttributeSet;
import android.util.Log;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.systemui.R;
import com.coloros.common.feature.CustomizeFeatureOption;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.security.KeyguardSecurityStatistic;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class MSimKeyguardSimPinView extends ColorKeyguardSimPinView {
    private static String TAG = "MSimKeyguardSimPinView";
    private int mSlotId;
    private int mSubId;

    public MSimKeyguardSimPinView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mSlotId = -1;
        this.mSubId = -1;
    }

    @Override // com.coloros.systemui.keyguard.security.view.ColorKeyguardSimPinView, com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    protected void updateMessageDisplay(int i, Object... objArr) {
        int[] simPinLockedIds = this.mSimStateHelper.getSimPinLockedIds();
        if (simPinLockedIds != null && simPinLockedIds.length > 1) {
            this.mSlotId = simPinLockedIds[0];
            this.mSubId = simPinLockedIds[1];
        }
        updateEsimLockedState();
        KgdLogUtil.normal(TAG, "updateMessageDisplay(), mSubId=" + this.mSubId + ", mSlotId=" + this.mSlotId);
        String headingMsg = getHeadingMsg(this.mSlotId);
        if (CustomizeFeatureOption.isSupportShowPinpukRemains()) {
            int simPinRemains = this.mSimStateHelper.getSimPinRemains(this.mSlotId);
            if (simPinRemains != 3) {
                headingMsg = getRemainMessage(simPinRemains);
                Log.i(TAG, "updateMessageDisplay getRemainMessage = " + headingMsg);
            }
        } else if (KeyguardFeatureOption.isSupportOnlySingleCard() && KeyguardFeatureOption.isSupportKeyguardExpVersion()) {
            headingMsg = super.getHeadingMsg(new int[0]);
        }
        this.mMessageArea.setMessage(headingMsg);
    }

    private String getRemainMessage(int i) {
        if (i == -1) {
            return this.mContext.getString(R.string.invalid_pin);
        }
        if (KeyguardFeatureOption.isSupportOnlySingleCard()) {
            return "SIM PIN " + this.mContext.getString(R.string.pinpuk_attempts, Integer.valueOf(i));
        }
        String displayName = getDisplayName();
        if (displayName == null) {
            displayName = "SIM" + (this.mSlotId + 1);
        }
        return displayName + " " + this.mContext.getString(R.string.pinpuk_attempts, Integer.valueOf(i));
    }

    @Override // com.coloros.systemui.keyguard.security.view.ColorKeyguardSimPinView, com.coloros.systemui.keyguard.security.view.KeyguardAbsSimView
    protected String getHeadingMsg(int... iArr) {
        int i = this.mSlotId;
        if (iArr != null && iArr.length > 0) {
            i = iArr[0];
        }
        String displayName = getDisplayName();
        return displayName != null ? String.format(this.mContext.getString(R.string.kg_short_msim_pin_instructions), displayName) : String.format(this.mContext.getString(R.string.kg_msim_pin_instructions), Integer.valueOf(i + 1));
    }

    private String getDisplayName() {
        SubscriptionInfo activeSubscriptionInfoForSimSlotIndex;
        String string = null;
        if (this.mContext.checkSelfPermission("android.permission.READ_PHONE_STATE") == 0 && (activeSubscriptionInfoForSimSlotIndex = SubscriptionManager.from(this.mContext).getActiveSubscriptionInfoForSimSlotIndex(this.mSlotId)) != null && activeSubscriptionInfoForSimSlotIndex.getDisplayName() != null) {
            string = activeSubscriptionInfoForSimSlotIndex.getDisplayName().toString();
        }
        KgdLogUtil.normal(TAG, "getDisplayName(), displayName=" + string);
        return string;
    }

    private abstract class MSimCheckSimPinThread extends KeyguardAbsSimView.CheckSimThread {
        MSimCheckSimPinThread(String str, int i, int i2) {
            super(str, null, i, i2);
            setName("MSimCheckSimPinThread");
        }

        @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSimView.CheckSimThread
        protected int[] supplySimCheckResult() {
            return ColorOSTelephonyManager.getDefault(MSimKeyguardSimPinView.this.mContext).supplyPinReportResult(this.mCheckPin, this.mCheckSlotId);
        }
    }

    /* JADX WARN: Type inference failed for: r1v11, types: [com.coloros.systemui.keyguard.security.view.MSimKeyguardSimPinView$1] */
    @Override // com.coloros.systemui.keyguard.security.view.ColorKeyguardSimPinView, com.coloros.systemui.keyguard.security.view.KeyguardAbsSimView
    protected void verifyPasswordAndUnlock() {
        String string = this.mPasswordEntry.getText().toString();
        Log.i(TAG, "verifyPasswordAndUnlock(), entry=" + string.hashCode() + ", mSimCheckInProgress=" + this.mSimCheckInProgress);
        if (string.length() < 4 || !KeyguardUtils.isNumeric(string)) {
            this.mMessageArea.setMessage(getHeadingMsg(this.mSlotId) + "\n" + this.mContext.getString(R.string.invalid_pin));
            clearTexts();
            this.mKeyguardUtils.vibrateLongWhenVerify();
            this.mCallback.userActivity();
            return;
        }
        showSimPinUnlockProgressDialog();
        if (this.mSimCheckInProgress) {
            return;
        }
        this.mSimCheckInProgress = true;
        Log.i(TAG, "startCheckSimPin(), Multi SIM enabled");
        new MSimCheckSimPinThread(string, this.mSlotId, this.mSubId) { // from class: com.coloros.systemui.keyguard.security.view.MSimKeyguardSimPinView.1
            @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSimView.CheckSimThread
            protected void onSimCheckResponse(boolean z, int i) {
                String string2;
                Log.i(MSimKeyguardSimPinView.TAG, "onSimCheckResponse, success=" + z + ", remaining=" + i);
                KeyguardSecurityStatistic.sendOnPasswordChecked(MSimKeyguardSimPinView.this.mContext, z, KeyguardSecurityStatistic.CODE_SECURITY_MODE_SIM_PIN);
                MSimKeyguardSimPinView.this.hideProgressDialog();
                MSimKeyguardSimPinView.this.clearTexts();
                if (z) {
                    MSimKeyguardSimPinView.this.mUpdateMonitor.reportSimUnlocked(this.mCheckSubId);
                    MSimKeyguardSimPinView.this.mMessageArea.clearMsg();
                    MSimKeyguardSimPinView.this.mCallback.dismiss(true, KeyguardUpdateMonitor.getCurrentUser());
                } else {
                    String headingMsg = MSimKeyguardSimPinView.this.getHeadingMsg(this.mCheckSlotId);
                    if (-1 == i) {
                        string2 = MSimKeyguardSimPinView.this.mContext.getString(R.string.invalid_pin);
                    } else {
                        string2 = headingMsg + "\n" + String.format(MSimKeyguardSimPinView.this.mContext.getString(R.string.pinpuk_attempts), Integer.valueOf(i));
                    }
                    MSimKeyguardSimPinView.this.mMessageArea.setMessage(string2);
                    MSimKeyguardSimPinView.this.mKeyguardUtils.vibrateLongWhenVerify();
                }
                MSimKeyguardSimPinView.this.mCallback.userActivity();
                MSimKeyguardSimPinView.this.mSimCheckInProgress = false;
            }
        }.start();
    }

    @Override // com.coloros.systemui.keyguard.security.view.ColorKeyguardSimPinView, com.coloros.systemui.keyguard.security.view.KeyguardAbsSimView
    protected int getSlotId() {
        return this.mSlotId;
    }
}
