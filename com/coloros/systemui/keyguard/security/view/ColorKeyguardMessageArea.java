package com.coloros.systemui.keyguard.security.view;

import android.content.Context;
import android.util.AttributeSet;
import androidx.appcompat.widget.AppCompatTextView;
import com.android.systemui.R;
import com.coloros.common.util.Util;
import com.coloros.systemui.keyguard.util.KgdLogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class ColorKeyguardMessageArea extends AppCompatTextView {
    private static final int ERROR_MSG_DISAPPEAR_DURATION = 3000;
    private static final String TAG = "ColorKeyguardMessageArea";
    private String mEmptyMsg;
    private boolean mIsErrorMsgShowing;
    private String mNormalMsg;
    private Runnable mShowErrorMsgRunnable;

    public ColorKeyguardMessageArea(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        setTypeface(Util.getCommonColorFont());
        this.mEmptyMsg = context.getString(R.string.keyguard_faceunlock_note_none);
    }

    public void setMessage(String str) {
        if (str == null) {
            return;
        }
        if (this.mIsErrorMsgShowing) {
            KgdLogUtil.normal(TAG, "setMessage(), errorMsg showing, normalMsg=" + str);
            this.mNormalMsg = str;
            return;
        }
        KgdLogUtil.normal(TAG, "setMessage(), normalMsg=" + str);
        setText(str);
        this.mNormalMsg = str;
    }

    public void setMessage(int i) {
        if (i == -1) {
            return;
        }
        setMessage(this.mContext.getString(i));
    }

    public void setErrorMsg(String str, String str2) {
        KgdLogUtil.normal(TAG, "setErrorMsg(), errorMsg=" + str + ", normalMsg=" + str2);
        if (str == null) {
            setMessage(str2);
            return;
        }
        setText(str);
        this.mIsErrorMsgShowing = true;
        this.mNormalMsg = str2;
        if (this.mShowErrorMsgRunnable == null) {
            this.mShowErrorMsgRunnable = new Runnable() { // from class: com.coloros.systemui.keyguard.security.view.-$$Lambda$ColorKeyguardMessageArea$dwjptZYZFdT9nRbZhxcpW-ibOak
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$setErrorMsg$0$ColorKeyguardMessageArea();
                }
            };
        }
        postDelayed(this.mShowErrorMsgRunnable, 3000L);
    }

    public /* synthetic */ void lambda$setErrorMsg$0$ColorKeyguardMessageArea() {
        this.mIsErrorMsgShowing = false;
        String str = this.mNormalMsg;
        if (str != null) {
            setMessage(str);
        }
    }

    public void clearMsg() {
        if (this.mNormalMsg == null) {
            return;
        }
        KgdLogUtil.normal(TAG, "clearMsg()");
        setText(this.mEmptyMsg);
        this.mNormalMsg = null;
        this.mIsErrorMsgShowing = false;
        Runnable runnable = this.mShowErrorMsgRunnable;
        if (runnable != null) {
            removeCallbacks(runnable);
        }
    }
}
