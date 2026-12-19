package com.coloros.systemui.common.recovery;

import android.content.Context;
import com.coloros.common.util.LogUtil;
import com.coloros.commons.service.RecoveryService;

/* JADX INFO: loaded from: classes2.dex */
public class SystemUiRecoverySettingsService extends RecoveryService {
    private static final String TAG = "SystemUiRecoverySettingsService";

    @Override // com.coloros.commons.service.RecoveryService
    public boolean doRecoveryOperation(Context context) {
        LogUtil.normal(LogUtil.TAG_RECOVERY, TAG, "doRecoveryOperation");
        RecoveryProxyManager.getInstance().handleRecovery(context);
        return true;
    }
}
