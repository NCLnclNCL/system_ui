package com.color.compat.telephony;

import androidx.annotation.RequiresApi;
import com.color.inner.telephony.PhoneWrapper;

/* JADX INFO: loaded from: classes2.dex */
public class PhoneNative {

    @RequiresApi(api = 29)
    public static int PREFERRED_NT_MODE = PhoneWrapper.PREFERRED_NT_MODE;
    private static final String TAG = "PhoneNative";

    private PhoneNative() {
    }
}
