package com.color.compat.hardware.input;

import android.view.InputEvent;
import androidx.annotation.RequiresApi;
import com.color.inner.hardware.input.InputManagerWrapper;

/* JADX INFO: loaded from: classes2.dex */
public class InputManagerNative {

    @RequiresApi(api = 29)
    public static int INJECT_INPUT_EVENT_MODE_ASYNC;

    private InputManagerNative() {
    }

    @RequiresApi(api = 29)
    public static boolean injectInputEvent(InputEvent inputEvent, int i) {
        return InputManagerWrapper.injectInputEvent(inputEvent, i);
    }
}
