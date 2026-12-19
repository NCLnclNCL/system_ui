package com.coloros.systemui.notification.service;

import android.app.Service;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;
import com.coloros.common.util.LogUtil;
import com.coloros.notification.IHighPriorityHeadsUpService;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.notification.helper.HeadsUpHelper;

/* JADX INFO: loaded from: classes2.dex */
public class HighPriorityHeadsUpService extends Service {
    private static final int MSG_DISMISS = 1;
    private static final int MSG_SEND = 0;
    private static final String TAG = "HighPriorityHeadsUpService";
    private final IHighPriorityHeadsUpService.Stub mBinder = new IHighPriorityHeadsUpService.Stub() { // from class: com.coloros.systemui.notification.service.HighPriorityHeadsUpService.1
        @Override // com.coloros.notification.IHighPriorityHeadsUpService
        public void showHeadsUp(IBinder iBinder) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, HighPriorityHeadsUpService.TAG, "showHeadsUp");
            HighPriorityHeadsUpService.this.mHandler.obtainMessage(0, iBinder).sendToTarget();
        }

        @Override // com.coloros.notification.IHighPriorityHeadsUpService
        public void dismissHeadsUp() {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, HighPriorityHeadsUpService.TAG, "dismissHeadsUp");
            HighPriorityHeadsUpService.this.mHandler.sendEmptyMessage(1);
        }
    };
    private Handler mHandler = new Handler() { // from class: com.coloros.systemui.notification.service.HighPriorityHeadsUpService.2
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            int i = message.what;
            if (i == 0) {
                HighPriorityHeadsUpService.this.handleSend(message);
            } else {
                if (i != 1) {
                    return;
                }
                HighPriorityHeadsUpService.this.handleDismiss();
            }
        }
    };
    private IBinder mSender;

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return this.mBinder;
    }

    @Override // android.app.Service
    public boolean onUnbind(Intent intent) {
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "onUnbind");
        this.mHandler.sendEmptyMessage(1);
        return super.onUnbind(intent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleDismiss() {
        if (this.mSender != null) {
            this.mSender = null;
            ((HeadsUpHelper) NotificationCenterManager.getInstance().getHelper(HeadsUpHelper.class)).onHighPriorityHeadsUpStateChange(false);
        } else {
            Log.i(TAG, "mSender is already null");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSend(Message message) {
        this.mSender = (IBinder) message.obj;
        try {
            this.mSender.linkToDeath(new IBinder.DeathRecipient() { // from class: com.coloros.systemui.notification.service.HighPriorityHeadsUpService.3
                @Override // android.os.IBinder.DeathRecipient
                public void binderDied() {
                    Log.w(HighPriorityHeadsUpService.TAG, "mRequester Died");
                    HighPriorityHeadsUpService.this.mHandler.sendEmptyMessage(1);
                }
            }, 0);
        } catch (RemoteException e) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "requestHeadsUp,linkToDeath error: " + e.getMessage());
        }
        ((HeadsUpHelper) NotificationCenterManager.getInstance().getHelper(HeadsUpHelper.class)).onHighPriorityHeadsUpStateChange(true);
    }
}
