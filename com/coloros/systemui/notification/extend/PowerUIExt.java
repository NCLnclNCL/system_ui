package com.coloros.systemui.notification.extend;

import android.content.Context;
import android.media.SoundPool;
import android.os.Handler;
import android.os.Message;
import android.os.SystemProperties;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.notification.helper.OtgHelper;

/* JADX INFO: loaded from: classes2.dex */
public class PowerUIExt {
    private static final int EVENT_LOW_BATTERY_WARN_SOUND = 10;
    private static final int EVENT_OTG_STATE_CHANGE = 11;
    private static final String TAG = "PowerUI_OTG";
    private Context mContext;
    Handler mHandler = new BatteryHandler();
    private boolean mMediaPlayerInUse = false;
    private int mOtgLastState = 0;
    private int mSoundName;
    private SoundPool mSoundPool;

    public PowerUIExt(Context context) {
        this.mContext = context;
    }

    public void initOtg() throws Throwable {
        int otgState = OtgHelper.getOtgState();
        if (otgState != -1) {
            LogUtil.normal(LogUtil.TAG, TAG, "OtgCurrentState = " + otgState + ", mOtgLastState = " + this.mOtgLastState);
            if (otgState != this.mOtgLastState) {
                LogUtil.normal(LogUtil.TAG, TAG, "State of OTG has Changed, and otgCurrentState = " + otgState + ", mOtgLastState = " + this.mOtgLastState);
                this.mOtgLastState = otgState;
                Message messageObtain = Message.obtain();
                messageObtain.what = 11;
                messageObtain.arg1 = otgState;
                this.mHandler.removeMessages(11);
                this.mHandler.handleMessage(messageObtain);
            }
        }
    }

    private class BatteryHandler extends Handler {
        private BatteryHandler() {
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            int i = message.what;
            if (i == 10) {
                PowerUIExt.this.mMediaPlayerInUse = false;
                PowerUIExt.this.mSoundPool.play(PowerUIExt.this.mSoundName, 1.0f, 1.0f, 0, 0, 1.0f);
                return;
            }
            if (i != 11) {
                return;
            }
            int i2 = message.arg1;
            if (i2 != 0) {
                if (i2 == 1) {
                    OtgHelper.cancelAutoCloseAlarm();
                    return;
                }
                return;
            }
            String str = SystemProperties.get("persist.vendor.otg.switch", "false");
            LogUtil.normal(LogUtil.TAG, PowerUIExt.TAG, "EVENT_OTG_STATE_CHANGE_strOtgToggle = " + str);
            if ("true".equals(str)) {
                OtgHelper.setAutoCloseAlarm();
            }
        }
    }
}
