package com.color.compat.widget;

import android.view.WindowManager;
import android.widget.Toast;
import androidx.annotation.RequiresApi;
import com.color.inner.widget.ToastWrapper;

/* JADX INFO: loaded from: classes2.dex */
public class ToastNative {
    private ToastNative() {
    }

    @RequiresApi(api = 29)
    public static WindowManager.LayoutParams getWindowParams(Toast toast) {
        return ToastWrapper.getWindowParams(toast);
    }
}
