package com.coloros.systemui.common.statistic;

import com.coloros.systemui.common.receiver.AbstractReceiver;

/* JADX INFO: loaded from: classes2.dex */
public class DailyStatisticReceiver extends AbstractReceiver {
    @Override // com.coloros.systemui.common.receiver.AbstractReceiver
    protected String[] getActions() {
        return new String[]{"android.intent.action.DATE_CHANGED"};
    }
}
