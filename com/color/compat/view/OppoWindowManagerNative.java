package com.color.compat.view;

import android.graphics.Rect;
import android.os.Bundle;
import android.util.Log;
import android.view.IOppoWindowManagerImpl;
import android.view.IOppoWindowStateObserver;
import android.view.OppoWindowManager;
import androidx.annotation.RequiresApi;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class OppoWindowManagerNative {
    private static String TAG = "OppoWindowManagerNative";
    private IOppoWindowManagerImpl mIOppoWindowManager;
    private OppoWindowManager mOppoWindowManager;

    @RequiresApi(api = 25)
    public OppoWindowManagerNative() {
        try {
            if (VersionUtils.isQ()) {
                this.mOppoWindowManager = new OppoWindowManager();
            } else {
                if (VersionUtils.isN_MR1()) {
                    this.mIOppoWindowManager = new IOppoWindowManagerImpl();
                    return;
                }
                throw new UnSupportedApiVersionException();
            }
        } catch (Exception e) {
            Log.e(TAG, e.toString());
        }
    }

    @RequiresApi(api = 25)
    public Rect getFloatWindowRect(int i) {
        try {
            if (VersionUtils.isQ()) {
                return this.mOppoWindowManager.getFloatWindowRect(i);
            }
            if (VersionUtils.isN_MR1()) {
                return this.mIOppoWindowManager.getFloatWindowRect(i);
            }
            throw new UnSupportedApiVersionException();
        } catch (Exception e) {
            Log.e(TAG, e.toString());
            return null;
        }
    }

    @RequiresApi(api = 25)
    public void requestKeyguard(String str) {
        try {
            if (VersionUtils.isQ()) {
                this.mOppoWindowManager.requestKeyguard(str);
            } else {
                if (VersionUtils.isN_MR1()) {
                    this.mIOppoWindowManager.requestKeyguard(str);
                    return;
                }
                throw new UnSupportedApiVersionException();
            }
        } catch (Exception e) {
            Log.e(TAG, e.toString());
        }
    }

    @RequiresApi(api = 29)
    public int getFocusedWindowIgnoreHomeMenuKey() {
        try {
            if (VersionUtils.isQ()) {
                return this.mOppoWindowManager.getFocusedWindowIgnoreHomeMenuKey();
            }
            throw new UnSupportedApiVersionException();
        } catch (Exception e) {
            Log.e(TAG, e.toString());
            return -1;
        }
    }

    @RequiresApi(api = 25)
    public boolean isInputShow() {
        try {
            if (VersionUtils.isQ()) {
                return this.mOppoWindowManager.isInputShow();
            }
            if (VersionUtils.isN_MR1()) {
                return this.mIOppoWindowManager.isInputShow();
            }
            throw new UnSupportedApiVersionException();
        } catch (Exception e) {
            Log.e(TAG, e.toString());
            return false;
        }
    }

    @RequiresApi(api = 29)
    public void registerOppoWindowStateObserver(IOppoWindowStateObserver iOppoWindowStateObserver) {
        try {
            if (VersionUtils.isQ()) {
                this.mOppoWindowManager.registerOppoWindowStateObserver(iOppoWindowStateObserver);
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Exception e) {
            Log.e(TAG, e.toString());
        }
    }

    @RequiresApi(api = 29)
    public void unregisterOppoWindowStateObserver(IOppoWindowStateObserver iOppoWindowStateObserver) {
        try {
            if (VersionUtils.isQ()) {
                this.mOppoWindowManager.unregisterOppoWindowStateObserver(iOppoWindowStateObserver);
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Exception e) {
            Log.e(TAG, e.toString());
        }
    }

    @RequiresApi(api = 29)
    public void setMagnification(Bundle bundle) {
        try {
            if (VersionUtils.isQ()) {
                this.mOppoWindowManager.setMagnification(bundle);
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Exception e) {
            Log.e(TAG, e.toString());
        }
    }

    @RequiresApi(api = 29)
    public void startColorDragWindow(String str, int i, int i2, Bundle bundle) {
        try {
            if (VersionUtils.isQ()) {
                this.mOppoWindowManager.startColorDragWindow(str, i, i2, bundle);
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Exception e) {
            Log.e(TAG, e.toString());
        }
    }

    @RequiresApi(api = 25)
    public String getCurrentFocus() {
        try {
            if (VersionUtils.isQ()) {
                return this.mOppoWindowManager.getCurrentFocus();
            }
            if (VersionUtils.isN_MR1()) {
                return this.mIOppoWindowManager.getCurrentFocus();
            }
            throw new UnSupportedApiVersionException();
        } catch (Exception e) {
            Log.e(TAG, e.toString());
            return "";
        }
    }
}
