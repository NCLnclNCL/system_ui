package com.coloros.systemui.blackscreen.receivers;

import android.content.Context;
import android.content.Intent;
import com.coloros.systemui.blackscreen.controller.BlackScreenController;
import com.coloros.systemui.common.receiver.AbstractReceiver;

/* JADX INFO: loaded from: classes2.dex */
public class EmergencyReceiver extends AbstractReceiver {
    private static final String ACTION_SOS_EMERGENCY_CALL_PAGE = "oppo.intent.action.SOS_HELPER_EMERGENCY_CALL_PAGE";

    @Override // com.coloros.systemui.common.receiver.AbstractReceiver
    protected String[] getActions() {
        return new String[]{ACTION_SOS_EMERGENCY_CALL_PAGE};
    }

    @Override // com.coloros.systemui.common.receiver.AbstractReceiver
    protected void onReceive(Context context, Intent intent) {
        BlackScreenController.getInstance().stopBlackScreenMode();
    }
}
