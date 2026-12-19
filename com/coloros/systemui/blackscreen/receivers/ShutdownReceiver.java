package com.coloros.systemui.blackscreen.receivers;

import android.content.Context;
import android.content.Intent;
import com.coloros.systemui.blackscreen.controller.BlackScreenController;
import com.coloros.systemui.common.receiver.AbstractReceiver;

/* JADX INFO: loaded from: classes2.dex */
public class ShutdownReceiver extends AbstractReceiver {
    @Override // com.coloros.systemui.common.receiver.AbstractReceiver
    protected String[] getActions() {
        return new String[]{"android.intent.action.ACTION_SHUTDOWN"};
    }

    @Override // com.coloros.systemui.common.receiver.AbstractReceiver
    protected void onReceive(Context context, Intent intent) {
        BlackScreenController.getInstance().stopBlackScreenMode();
    }
}
