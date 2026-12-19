package com.color.compat.app;

import androidx.annotation.RequiresApi;
import com.color.app.ColorHansController;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class ColorHansControllerNative {
    private HansController mHansController;

    public interface Callback {
        void notifyRecordData(List<String> list, String str);
    }

    @RequiresApi(api = 29)
    public ColorHansControllerNative(Callback callback) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                this.mHansController = new HansController(callback);
                return;
            }
            throw new UnSupportedApiVersionException("Not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    ColorHansController getColorHansController() {
        return this.mHansController;
    }

    private static class HansController extends ColorHansController {
        private final Callback mCallback;

        public HansController(Callback callback) {
            this.mCallback = callback;
        }

        public void notifyRecordData(List<String> list, String str) {
            Callback callback = this.mCallback;
            if (callback != null) {
                callback.notifyRecordData(list, str);
            }
        }
    }
}
