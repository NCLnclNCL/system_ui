package com.android.keyguard;

import android.content.res.ColorStateList;

/* JADX INFO: loaded from: classes.dex */
public interface SecurityMessageDisplay {
    void formatMessage(int i, Object... objArr);

    void setMessage(int i);

    void setMessage(CharSequence charSequence);

    void setNextMessageColor(ColorStateList colorStateList);
}
