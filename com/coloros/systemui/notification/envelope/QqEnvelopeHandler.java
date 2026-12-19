package com.coloros.systemui.notification.envelope;

import android.app.Notification;
import android.content.Context;

/* JADX INFO: loaded from: classes2.dex */
public class QqEnvelopeHandler extends EnvelopeHandler {
    @Override // com.coloros.systemui.notification.envelope.EnvelopeHandler
    protected void sendEnvelopeNotification(Context context, int i, int i2, Notification notification, int i3, String str, boolean z, boolean z2) {
    }

    public QqEnvelopeHandler(EnvelopeHandler.CallBack callBack) {
        this.mCallBack = callBack;
    }
}
