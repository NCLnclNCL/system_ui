package com.coloros.systemui.aod.aodclock.settings;

import android.content.Context;
import android.database.ContentObserver;
import android.os.Handler;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.constant.AodConstants;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;

/* JADX INFO: loaded from: classes2.dex */
public class ClockChangeController {
    private static final String TAG = "ClockChangeController";
    private ContentObserver mAodClockModeObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.aod.aodclock.settings.ClockChangeController.1
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            int secureIntValue = MultiUserContentHelper.getSecureIntValue(ClockChangeController.this.mContext, AodConstants.AOD_PREVIEW_CLOCK_MODE, 16);
            LogUtil.normal(LogUtil.TAG_AOD, ClockChangeController.TAG, "onChange: changeMode is " + secureIntValue);
            if (ClockChangeController.this.mChangeCallBack != null) {
                ClockChangeController.this.mChangeCallBack.updateView(secureIntValue);
            }
        }
    };
    private ClockPreviewChangeCallBack mChangeCallBack;
    private Context mContext;

    public interface ClockPreviewChangeCallBack {
        void updateView(int i);
    }

    public ClockChangeController(Context context) {
        this.mContext = context;
        MultiUserContentHelper.registerAsSecure(context, AodConstants.AOD_PREVIEW_CLOCK_MODE, true, this.mAodClockModeObserver);
    }

    public void onDestroy() {
        ContentObserver contentObserver = this.mAodClockModeObserver;
        if (contentObserver != null) {
            MultiUserContentHelper.unregister(this.mContext, contentObserver);
        }
    }

    public void addClockPreviewChangeCallBack(ClockPreviewChangeCallBack clockPreviewChangeCallBack) {
        this.mChangeCallBack = clockPreviewChangeCallBack;
    }
}
