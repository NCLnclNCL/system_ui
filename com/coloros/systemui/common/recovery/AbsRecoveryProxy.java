package com.coloros.systemui.common.recovery;

import android.content.Context;

/* JADX INFO: loaded from: classes2.dex */
public abstract class AbsRecoveryProxy {
    protected final String TAG = getClass().getSimpleName();

    protected abstract void doRecoveryOperation(Context context);
}
