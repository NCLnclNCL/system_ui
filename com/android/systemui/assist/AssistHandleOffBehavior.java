package com.android.systemui.assist;

import android.content.Context;

/* JADX INFO: loaded from: classes2.dex */
final class AssistHandleOffBehavior implements AssistHandleBehaviorController.BehaviorController {
    AssistHandleOffBehavior() {
    }

    @Override // com.android.systemui.assist.AssistHandleBehaviorController.BehaviorController
    public void onModeActivated(Context context, AssistHandleCallbacks assistHandleCallbacks) {
        assistHandleCallbacks.hide();
    }
}
