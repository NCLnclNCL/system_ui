package com.coloros.systemui.blackscreen.widget;

import android.content.Context;
import android.content.Intent;
import com.coloros.systemui.common.receiver.IReceiverListener;

/* JADX INFO: renamed from: com.coloros.systemui.blackscreen.widget.-$$Lambda$BlackScreenOverlay$YD0aAKnzHYjB03Sz_kNF6M51Oxc, reason: invalid class name */
/* JADX INFO: compiled from: lambda */
/* JADX INFO: loaded from: classes2.dex */
public final /* synthetic */ class $$Lambda$BlackScreenOverlay$YD0aAKnzHYjB03Sz_kNF6M51Oxc implements IReceiverListener {
    public static final /* synthetic */ $$Lambda$BlackScreenOverlay$YD0aAKnzHYjB03Sz_kNF6M51Oxc INSTANCE = new $$Lambda$BlackScreenOverlay$YD0aAKnzHYjB03Sz_kNF6M51Oxc();

    private /* synthetic */ $$Lambda$BlackScreenOverlay$YD0aAKnzHYjB03Sz_kNF6M51Oxc() {
    }

    @Override // com.coloros.systemui.common.receiver.IReceiverListener
    public final void onReceive(Context context, Intent intent) {
        BlackScreenOverlay.lambda$new$1(context, intent);
    }
}
