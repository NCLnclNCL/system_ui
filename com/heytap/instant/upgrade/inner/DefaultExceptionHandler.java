package com.heytap.instant.upgrade.inner;

import com.heytap.instant.upgrade.exception.UpgradeException;

/* JADX INFO: loaded from: classes.dex */
public class DefaultExceptionHandler implements IExceptionHandler {
    @Override // com.heytap.instant.upgrade.inner.IExceptionHandler
    public boolean handle(UpgradeException upgradeException) throws UpgradeException {
        throw upgradeException;
    }
}
