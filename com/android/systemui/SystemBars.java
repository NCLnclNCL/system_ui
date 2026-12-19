package com.android.systemui;

import android.util.Log;
import com.android.systemui.statusbar.phone.StatusBar;
import java.io.FileDescriptor;
import java.io.PrintWriter;

/* JADX INFO: loaded from: classes2.dex */
public class SystemBars extends SystemUI {
    private static final boolean DEBUG = false;
    private static final String TAG = "SystemBars";
    private static final int WAIT_FOR_BARS_TO_DIE = 500;
    private SystemUI mStatusBar;

    @Override // com.android.systemui.SystemUI
    public void start() {
        createStatusBarFromConfig();
    }

    @Override // com.android.systemui.SystemUI
    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        SystemUI systemUI = this.mStatusBar;
        if (systemUI != null) {
            systemUI.dump(fileDescriptor, printWriter, strArr);
        }
    }

    private void createStatusBarFromConfig() {
        String string = this.mContext.getString(R.string.config_statusBarComponent);
        if (string == null || string.length() == 0) {
            throw andLog("No status bar component configured", null);
        }
        try {
            try {
                this.mStatusBar = (SystemUI) this.mContext.getClassLoader().loadClass(string).newInstance();
                this.mStatusBar.mContext = this.mContext;
                this.mStatusBar.mComponents = this.mComponents;
                if (this.mStatusBar instanceof StatusBar) {
                    SystemUIFactory.getInstance().getRootComponent().getStatusBarInjector().createStatusBar((StatusBar) this.mStatusBar);
                }
                this.mStatusBar.start();
            } catch (Throwable th) {
                throw andLog("Error creating status bar component: " + string, th);
            }
        } catch (Throwable th2) {
            throw andLog("Error loading status bar component: " + string, th2);
        }
    }

    private RuntimeException andLog(String str, Throwable th) {
        Log.w(TAG, str, th);
        throw new RuntimeException(str, th);
    }
}
