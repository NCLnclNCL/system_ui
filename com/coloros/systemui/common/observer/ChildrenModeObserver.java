package com.coloros.systemui.common.observer;

import android.content.Context;
import android.net.Uri;
import com.coloros.common.feature.FeatureOption;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.settingsvalue.CommonSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class ChildrenModeObserver extends AbstractObserver {
    private static volatile ChildrenModeObserver sInstance;
    private boolean mIsChildrenMode;

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected String getKey() {
        return CommonSettingsValueProxy.KEY_CHILDREN_MODE;
    }

    private ChildrenModeObserver() {
    }

    public static ChildrenModeObserver getInstance() {
        if (sInstance == null) {
            synchronized (ChildrenModeObserver.class) {
                if (sInstance == null) {
                    sInstance = new ChildrenModeObserver();
                }
            }
        }
        return sInstance;
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected Uri getUri(Context context) {
        return MultiUserContentHelper.getGlobalUri(this.mKey);
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    public void onChange(boolean z) {
        if (this.mWeakCtx == null || this.mWeakCtx.get() == null) {
            return;
        }
        Context context = this.mWeakCtx.get();
        if (FeatureOption.isChildrenModeSupport()) {
            this.mIsChildrenMode = CommonSettingsValueProxy.getChildrenModeState(context) == 1;
        } else {
            this.mIsChildrenMode = false;
        }
        super.onChange(z);
    }

    public boolean isChildrenMode() {
        return this.mIsChildrenMode;
    }
}
