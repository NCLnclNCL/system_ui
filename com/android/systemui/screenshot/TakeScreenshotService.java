package com.android.systemui.screenshot;

import android.app.Service;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.os.UserManager;
import android.util.Log;

/* JADX INFO: loaded from: classes2.dex */
public class TakeScreenshotService extends Service {
    private static final String TAG = "TakeScreenshotService";
    private static GlobalScreenshot mScreenshot;
    private Handler mHandler = new Handler() { // from class: com.android.systemui.screenshot.TakeScreenshotService.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            final Messenger messenger = message.replyTo;
            Runnable runnable = new Runnable() { // from class: com.android.systemui.screenshot.TakeScreenshotService.1.1
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        messenger.send(Message.obtain((Handler) null, 1));
                    } catch (RemoteException unused) {
                    }
                }
            };
            if (((UserManager) TakeScreenshotService.this.getSystemService(UserManager.class)).isUserUnlocked()) {
                if (TakeScreenshotService.mScreenshot == null) {
                    GlobalScreenshot unused = TakeScreenshotService.mScreenshot = new GlobalScreenshot(TakeScreenshotService.this);
                }
                int i = message.what;
                if (i == 1) {
                    TakeScreenshotService.mScreenshot.takeScreenshot(runnable, message.arg1 > 0, message.arg2 > 0);
                    return;
                }
                if (i == 2) {
                    TakeScreenshotService.mScreenshot.takeScreenshotPartial(runnable, message.arg1 > 0, message.arg2 > 0);
                    return;
                }
                Log.d(TakeScreenshotService.TAG, "Invalid screenshot option: " + message.what);
                return;
            }
            Log.w(TakeScreenshotService.TAG, "Skipping screenshot because storage is locked!");
            post(runnable);
        }
    };

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return new Messenger(this.mHandler).getBinder();
    }

    @Override // android.app.Service
    public boolean onUnbind(Intent intent) {
        GlobalScreenshot globalScreenshot = mScreenshot;
        if (globalScreenshot == null) {
            return true;
        }
        globalScreenshot.stopScreenshot();
        return true;
    }
}
