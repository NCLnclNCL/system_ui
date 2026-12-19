package com.coloros.systemui.common.observer;

import android.app.ActivityTaskManager;
import android.content.Context;
import android.net.Uri;
import android.os.RemoteException;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.settingsvalue.CommonSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class LockTaskModeObserver extends AbstractObserver {
    private static volatile LockTaskModeObserver sInstance;
    private boolean mIsLockTaskMode;

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected String getKey() {
        return CommonSettingsValueProxy.KEY_LOCK_TASK_MODE;
    }

    private LockTaskModeObserver() {
    }

    public static LockTaskModeObserver getInstance() {
        if (sInstance == null) {
            synchronized (LockTaskModeObserver.class) {
                if (sInstance == null) {
                    sInstance = new LockTaskModeObserver();
                }
            }
        }
        return sInstance;
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected Uri getUri(Context context) {
        return MultiUserContentHelper.getSystemUri(this.mKey);
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected void onChange(boolean z) {
        if (this.mWeakCtx == null || this.mWeakCtx.get() == null) {
            return;
        }
        this.mIsLockTaskMode = CommonSettingsValueProxy.getLockTaskModeState(this.mWeakCtx.get()) == 1;
        super.onChange(z);
    }

    public boolean isLockTaskMode() {
        return this.mIsLockTaskMode;
    }

    public void stopLockTaskMode() {
        try {
            ActivityTaskManager.getService().stopSystemLockTaskMode();
        } catch (RemoteException e) {
            LogUtil.internal(LogUtil.TAG_COMMON, this.TAG, "stopLockTaskMode() " + e.toString());
        }
    }
}
