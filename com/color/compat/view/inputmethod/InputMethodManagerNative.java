package com.color.compat.view.inputmethod;

import android.util.Log;
import android.view.inputmethod.InputMethodManager;
import androidx.annotation.RequiresApi;
import com.color.inner.view.inputmethod.InputMethodManagerWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class InputMethodManagerNative {
    private static final String TAG = "InputMethodManagerNative";

    private InputMethodManagerNative() {
    }

    @RequiresApi(api = 24)
    public static int getInputMethodWindowVisibleHeight(InputMethodManager inputMethodManager) {
        try {
            if (VersionUtils.isQ()) {
                return InputMethodManagerWrapper.getInputMethodWindowVisibleHeight(inputMethodManager);
            }
            if (VersionUtils.isN()) {
                return inputMethodManager.getInputMethodWindowVisibleHeight();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return 0;
        }
    }
}
