package com.coloros.systemui.common.receiver;

import android.content.Context;
import android.content.Intent;
import com.coloros.systemui.statusbar.helper.StatusBarHelper;

/* JADX INFO: loaded from: classes2.dex */
public class ForceClearReceiver extends AbstractReceiver {
    private static final String ACTION_FORCE_CLOSE_ALL_PROCESS = "android.intent.action.FORCE_CLOSE_ALL_PROCESS";
    private static volatile ForceClearReceiver sInstance;

    private ForceClearReceiver() {
        addListener(new IReceiverListener() { // from class: com.coloros.systemui.common.receiver.-$$Lambda$ForceClearReceiver$LXw2pTGe3lkTm2Ti31gRCI4LLL8
            @Override // com.coloros.systemui.common.receiver.IReceiverListener
            public final void onReceive(Context context, Intent intent) {
                ForceClearReceiver.lambda$new$0(context, intent);
            }
        });
    }

    static /* synthetic */ void lambda$new$0(Context context, Intent intent) {
        StatusBarHelper.getInstance().triggerGCImmediate();
    }

    public static ForceClearReceiver getInstance() {
        if (sInstance == null) {
            synchronized (ForceClearReceiver.class) {
                if (sInstance == null) {
                    sInstance = new ForceClearReceiver();
                }
            }
        }
        return sInstance;
    }

    @Override // com.coloros.systemui.common.receiver.AbstractReceiver
    protected String[] getActions() {
        return new String[]{ACTION_FORCE_CLOSE_ALL_PROCESS};
    }
}
