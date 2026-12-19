package com.heytap.instant.upgrade;

import com.heytap.instant.upgrade.model.UpgradeInfo;

/* JADX INFO: loaded from: classes.dex */
public interface ICheckUpgradeListener {
    public static final int ERROR_NETWORK = 11;

    void onCheckError(int i, int i2);

    void onCompleteCheck(int i, boolean z, UpgradeInfo upgradeInfo);

    void onStartCheck(int i);
}
