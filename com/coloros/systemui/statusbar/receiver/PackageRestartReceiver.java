package com.coloros.systemui.statusbar.receiver;

import android.content.IntentFilter;
import com.coloros.systemui.common.receiver.AbstractReceiver;

/* JADX INFO: loaded from: classes2.dex */
public class PackageRestartReceiver extends AbstractReceiver {
    @Override // com.coloros.systemui.common.receiver.AbstractReceiver
    protected String[] getActions() {
        return new String[]{"android.intent.action.PACKAGE_RESTARTED"};
    }

    @Override // com.coloros.systemui.common.receiver.AbstractReceiver
    protected void beforeRegister(IntentFilter intentFilter) {
        super.beforeRegister(intentFilter);
        intentFilter.addDataScheme("package");
    }
}
