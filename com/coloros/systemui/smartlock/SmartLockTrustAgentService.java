package com.coloros.systemui.smartlock;

import android.content.Intent;
import android.service.trust.TrustAgentService;
import com.coloros.systemui.keyguard.util.KgdLogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class SmartLockTrustAgentService extends TrustAgentService {
    private static final long DURING_MILLS = 3600000;
    private static final String TAG = "SmartLockTrustAgentService";

    public int onStartCommand(Intent intent, int i, int i2) {
        if (intent != null) {
            String stringExtra = intent.getStringExtra(SmartlockMediator.REQUEST_TRUST_AGENT_CMD);
            KgdLogUtil.normal(TAG, "execute command " + stringExtra);
            if (SmartlockMediator.CMD_GRANT_TRUST.equals(stringExtra)) {
                setManagingTrust(true);
                grantTrust("", DURING_MILLS, 0);
            } else if (SmartlockMediator.CMD_REVOKE_TRUST.equals(stringExtra)) {
                revokeTrust();
            }
        }
        return super.onStartCommand(intent, i, i2);
    }
}
