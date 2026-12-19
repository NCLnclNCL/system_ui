package com.coloros.systemui.notification.envelope.proxy;

import android.content.Context;
import com.coloros.systemui.common.recovery.AbsRecoveryProxy;

/* JADX INFO: loaded from: classes2.dex */
public class EnvelopeRecoveryProxy extends AbsRecoveryProxy {
    @Override // com.coloros.systemui.common.recovery.AbsRecoveryProxy
    protected void doRecoveryOperation(Context context) {
        EnvelopeSettingsValueProxy.setEnvelopeAssistantEnable(context, 1);
        EnvelopeSettingsValueProxy.setEnvelopeNoticeSoundEnable(context, 1);
        EnvelopeSettingsValueProxy.setEnvelopeAutoOpenEnable(context, 0);
        EnvelopeSettingsValueProxy.setEnvelopeCount(context, 0);
    }
}
