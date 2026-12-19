package com.color.compat.location;

import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.location.LocAppsOpWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import java.util.HashMap;

/* JADX INFO: loaded from: classes2.dex */
public class LocAppsOpNative {
    private static final String TAG = "LocAppsOpNative";
    private LocAppsOpWrapper mLocAppsOpWrapper;

    @RequiresApi(api = 29)
    public LocAppsOpNative() {
        try {
            if (VersionUtils.isQ()) {
                this.mLocAppsOpWrapper = new LocAppsOpWrapper();
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public int getOpLevel() {
        return this.mLocAppsOpWrapper.getOpLevel();
    }

    @RequiresApi(api = 29)
    public void setOpLevel(int i) {
        this.mLocAppsOpWrapper.setOpLevel(i);
    }

    @RequiresApi(api = 29)
    public HashMap<String, Integer> getAppsOp() {
        return this.mLocAppsOpWrapper.getAppsOp();
    }

    @RequiresApi(api = 29)
    public void setAppsOp(HashMap<String, Integer> map) {
        this.mLocAppsOpWrapper.setAppsOp(map);
    }

    @RequiresApi(api = 29)
    public void setAppOp(String str, int i) {
        this.mLocAppsOpWrapper.setAppOp(str, i);
    }

    LocAppsOpWrapper getLocAppsOpWrapper() {
        return this.mLocAppsOpWrapper;
    }
}
