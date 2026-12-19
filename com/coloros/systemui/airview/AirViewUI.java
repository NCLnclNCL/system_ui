package com.coloros.systemui.airview;

import com.android.systemui.SystemUI;
import com.coloros.common.util.LogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class AirViewUI extends SystemUI {
    private static final String TAG = "AirViewUI";
    private final AirViewObserverManager mAirViewObserverManager = AirViewObserverManager.getInstance();

    @Override // com.android.systemui.SystemUI
    public void start() {
        LogUtil.normal(LogUtil.TAG_AV, TAG, "start AirViewUI");
        putComponent(AirViewUI.class, this);
        this.mAirViewObserverManager.registerSettingObservers(this.mContext);
        if (this.mAirViewObserverManager.isAirViewEnabled()) {
            this.mAirViewObserverManager.registerSystemObservers(this.mContext);
        }
    }
}
