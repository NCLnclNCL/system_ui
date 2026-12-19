package com.coloros.systemui.stackdivider.proxy;

import android.content.Context;
import com.coloros.systemui.common.recovery.AbsRecoveryProxy;

/* JADX INFO: loaded from: classes2.dex */
public class SplitScreenSettingsRecoveryProxy extends AbsRecoveryProxy {
    @Override // com.coloros.systemui.common.recovery.AbsRecoveryProxy
    protected void doRecoveryOperation(Context context) {
        SplitScreenSettingsValueProxy.setSplitScreenEnable(context, 1);
        SplitScreenSettingsValueProxy.setSplitScreenFingersEnable(context, 1);
    }
}
