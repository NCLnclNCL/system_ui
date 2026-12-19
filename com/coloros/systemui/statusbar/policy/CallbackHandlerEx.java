package com.coloros.systemui.statusbar.policy;

import com.android.systemui.statusbar.policy.CallbackHandler;
import com.android.systemui.statusbar.policy.NetworkController;
import java.util.Iterator;
import kotlin.Metadata;

/* JADX INFO: compiled from: CallbackHandlerEx.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(bv = {1, 0, 3}, d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0016¨\u0006\u0007"}, d2 = {"Lcom/coloros/systemui/statusbar/policy/CallbackHandlerEx;", "Lcom/android/systemui/statusbar/policy/CallbackHandler;", "()V", "on5gConnected", "", "connected", "", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
public final class CallbackHandlerEx extends CallbackHandler {
    @Override // com.coloros.systemui.statusbar.policy.ISignalCallbackEx
    public void on5gConnected(final boolean connected) {
        post(new Runnable() { // from class: com.coloros.systemui.statusbar.policy.CallbackHandlerEx.on5gConnected.1
            @Override // java.lang.Runnable
            public final void run() {
                Iterator it = CallbackHandlerEx.this.mSignalCallbacks.iterator();
                while (it.hasNext()) {
                    ((NetworkController.SignalCallback) it.next()).on5gConnected(connected);
                }
            }
        });
    }
}
