package com.android.systemui.classifier;

import android.content.Context;
import com.android.systemui.Dependency;
import com.android.systemui.plugins.FalsingManager;

/* JADX INFO: loaded from: classes2.dex */
public class FalsingManagerFactory {
    private static FalsingManager sInstance;

    private FalsingManagerFactory() {
    }

    public static FalsingManager getInstance(Context context) {
        if (sInstance == null) {
            sInstance = (FalsingManager) Dependency.get(FalsingManager.class);
        }
        return sInstance;
    }
}
