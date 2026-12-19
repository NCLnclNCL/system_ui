package com.coloros.systemui.keyguard.security.view;

import android.content.Context;
import android.util.AttributeSet;
import com.coloros.systemui.keyguard.security.KeyguardSecurityStatistic;

/* JADX INFO: loaded from: classes2.dex */
public class ColorKeyguardPINSixView extends ColorKeyguardPINView {
    private static final int BEFORE_REPORT_LENGTH = 5;

    @Override // com.coloros.systemui.keyguard.security.view.ColorKeyguardPINView, com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    protected String getPasswordMode() {
        return KeyguardSecurityStatistic.CODE_SECURITY_MODE_PIN_SIX;
    }

    public ColorKeyguardPINSixView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.TAG = "KeyguardPINSixView";
        this.mBeforeReportLength = 5;
        this.mMaxLength = this.mBeforeReportLength + 1;
    }

    @Override // com.coloros.systemui.keyguard.security.view.ColorKeyguardPINView
    protected String getPwdsArray() {
        return super.getPwdsArray() + this.mPwds[4] + this.mPwds[5];
    }
}
