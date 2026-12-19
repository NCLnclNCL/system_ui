package com.coloros.systemui.volume;

import android.content.Context;
import android.widget.Toast;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardToast {
    private static KeyguardToast sInstance;
    private Toast mToast = null;

    public static KeyguardToast getInstance() {
        if (sInstance == null) {
            sInstance = new KeyguardToast();
        }
        return sInstance;
    }

    private KeyguardToast() {
    }

    public Toast makeText(Context context, CharSequence charSequence, int i) {
        Toast toast = this.mToast;
        if (toast != null) {
            toast.cancel();
            this.mToast = null;
        }
        this.mToast = Toast.makeText(context, charSequence, i);
        this.mToast.getWindowParams().type = 2010;
        this.mToast.getWindowParams().privateFlags |= 16;
        this.mToast.getWindowParams().flags |= 524288;
        return this.mToast;
    }

    public void cancelToast() {
        Toast toast = this.mToast;
        if (toast != null) {
            toast.cancel();
            this.mToast = null;
        }
    }
}
