package com.coloros.systemui.keyguard.security.view;

import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.text.Editable;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.widget.TextView;
import com.android.systemui.R;
import com.coloros.common.util.Util;
import com.coloros.systemui.keyguard.customize.KeyguardCustomizeManager;
import com.coloros.systemui.keyguard.lockdead.LockDeadUtil;
import com.coloros.systemui.keyguard.security.KeyguardSecurityStatistic;
import com.coloros.systemui.keyguard.util.KgdLogUtil;

/* JADX INFO: loaded from: classes2.dex */
public final class ColorKeyguardLockDeadView extends ColorKeyguardPasswordView {
    private static final int LEAVE_PHONE_NUM_DEFAULT_TEXT_SIZE_DP = 13;
    private static final String TAG = "KeyguardLockDeadView";
    private static final String UNLOCK_FINDPHONE_KEYGUARD_ACTION = "oppo.intent.action.unlock_findphone_keyguard";
    private static final String UNLOCK_FINDPHONE_KEYGUARD_PACKAGE = "com.coloros.findmyphone";

    @Override // com.coloros.systemui.keyguard.security.view.ColorKeyguardPasswordView, com.coloros.systemui.keyguard.security.view.ColorKeyguardAbsKeyInputView, android.text.TextWatcher
    public void afterTextChanged(Editable editable) {
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    protected boolean canSwitchState() {
        return false;
    }

    @Override // com.coloros.systemui.keyguard.security.view.ColorKeyguardPasswordView, com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    protected String getPasswordMode() {
        return KeyguardSecurityStatistic.CODE_SECURITY_MODE_LOCKDEAD;
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    protected boolean needShowNavigationBar() {
        return false;
    }

    public ColorKeyguardLockDeadView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
    }

    @Override // com.coloros.systemui.keyguard.security.view.ColorKeyguardPasswordView, com.coloros.systemui.keyguard.security.view.ColorKeyguardAbsKeyInputView, com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView, android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mCheckBox.setVisibility(8);
        updatePhoneNum();
    }

    @Override // com.coloros.systemui.keyguard.security.view.ColorKeyguardPasswordView, com.coloros.systemui.keyguard.security.view.ColorKeyguardAbsKeyInputView, com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView, com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl, com.android.keyguard.KeyguardSecurityView
    public void onResume(int i) {
        super.onResume(i);
        updatePhoneNum();
        updateMessageDisplay(i, new Object[0]);
        if (KeyguardCustomizeManager.getInstance().isCustomVersion()) {
            boolean zNeedLockDeadByMdm = KeyguardCustomizeManager.getInstance().needLockDeadByMdm();
            findViewById(R.id.leave_phone_num).setVisibility(zNeedLockDeadByMdm ? 8 : 0);
            findViewById(R.id.input_area).setVisibility(zNeedLockDeadByMdm ? 8 : 0);
            setInputEnabled(!zNeedLockDeadByMdm);
        }
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    protected void updateMessageDisplay(int i, Object... objArr) {
        if (KeyguardCustomizeManager.getInstance().needLockDeadByMdm()) {
            this.mMessageArea.setMessage(this.mContext.getString(R.string.lock_dead_hint));
            return;
        }
        this.mMessageArea.setMessage(this.mContext.getString(R.string.lock_dead_hint) + this.mContext.getString(R.string.lock_dead_password_instructions));
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView, com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl
    protected void onPendingLockCheckedSuccess(int i) {
        super.onPendingLockCheckedSuccess(i);
        LockDeadUtil.closeLockDeadState(this.mContext);
        KgdLogUtil.normal(TAG, "onPendingLockCheckedSuccess: send unlock broadcast to findPhone.");
        Intent intent = new Intent(UNLOCK_FINDPHONE_KEYGUARD_ACTION);
        intent.setPackage(UNLOCK_FINDPHONE_KEYGUARD_PACKAGE);
        this.mContext.sendBroadcast(intent);
    }

    private void updatePhoneNum() {
        TextView textView = (TextView) findViewById(R.id.leave_phone_num);
        setTextSizeWithoutScale(textView, 13.0f);
        String string = this.mContext.getString(R.string.leave_phone_num);
        String lockDeadPhone = LockDeadUtil.getLockDeadPhone(this.mContext);
        Typeface commonColorFont = Util.getCommonColorFont();
        this.mEditText.setTypeface(commonColorFont);
        textView.setTypeface(commonColorFont);
        if (TextUtils.isEmpty(lockDeadPhone) || " ".equalsIgnoreCase(lockDeadPhone)) {
            textView.setVisibility(8);
            return;
        }
        textView.setText(string + lockDeadPhone);
        textView.setVisibility(0);
    }

    @Override // com.coloros.systemui.keyguard.security.view.ColorKeyguardPasswordView, com.coloros.systemui.keyguard.security.view.ColorKeyguardAbsKeyInputView
    protected ColorKeyguardAbsKeyInputView.OkKeyGoState getDefaultOkKeyState() {
        return ColorKeyguardAbsKeyInputView.OkKeyGoState.GO_DONE;
    }
}
