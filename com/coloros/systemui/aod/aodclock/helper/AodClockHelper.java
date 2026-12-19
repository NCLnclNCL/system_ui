package com.coloros.systemui.aod.aodclock.helper;

import android.content.Context;
import android.content.res.Resources;
import com.android.systemui.R;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.constant.AodConstants;
import com.coloros.systemui.aod.aodclock.feature.AodFeatureOptions;
import com.coloros.systemui.aod.aodclock.policy.IAodClockPolicy;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;

/* JADX INFO: loaded from: classes2.dex */
public class AodClockHelper {
    private static final String TAG = "AodClockHelper";
    private static AodClockHelper sAodClockHelper;
    private IAodClockPolicy mAodClockPolicy;
    private int[] mClockTextColors;

    public static AodClockHelper getInstance() {
        if (sAodClockHelper == null) {
            sAodClockHelper = new AodClockHelper();
        }
        return sAodClockHelper;
    }

    public void initAodClockHelper(IAodClockPolicy iAodClockPolicy) {
        this.mAodClockPolicy = iAodClockPolicy;
    }

    public void hideClock() {
        IAodClockPolicy iAodClockPolicy = this.mAodClockPolicy;
        if (iAodClockPolicy != null) {
            iAodClockPolicy.hideClock();
        }
    }

    public void performTimeUpdate() {
        IAodClockPolicy iAodClockPolicy = this.mAodClockPolicy;
        if (iAodClockPolicy != null) {
            iAodClockPolicy.performTimeUpdate();
        }
    }

    public void setAodSuspendState() {
        IAodClockPolicy iAodClockPolicy = this.mAodClockPolicy;
        if (iAodClockPolicy != null) {
            iAodClockPolicy.setAodSuspendState();
        }
    }

    public void updateAodDozeStateAndStart(int i) {
        IAodClockPolicy iAodClockPolicy = this.mAodClockPolicy;
        if (iAodClockPolicy != null) {
            iAodClockPolicy.updateAodDozeStateAndStart(i);
        }
    }

    public int getTextColor(Context context) {
        return getTextColor(context, MultiUserContentHelper.getSecureIntValue(context, AodConstants.AOD_PREVIEW_CLOCK_MODE, 1000));
    }

    public int getTextColor(Context context, int i) {
        if (context == null) {
            return -1;
        }
        Resources resources = context.getResources();
        if (this.mClockTextColors == null) {
            this.mClockTextColors = resources.getIntArray(R.array.aod_clock_tab1_colors);
        }
        if (i / 1000 == 0) {
            i = 1000;
        }
        int i2 = Integer.parseInt(String.valueOf(String.valueOf(i).charAt(2)));
        int i3 = Integer.parseInt(String.valueOf(String.valueOf(i).charAt(3)));
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "initClockData: clockMode is " + i);
        try {
            if (i2 == 1 || i2 == 2) {
                return this.mClockTextColors[(i2 == 1 ? 0 : 5) + i3];
            }
            return resources.getColor(R.color.aod_clock_global_text_color);
        } catch (Resources.NotFoundException unused) {
            return resources.getColor(R.color.aod_clock_global_text_color);
        }
    }

    public int getTextColorForLockScreen(Context context) {
        if (context == null || AodFeatureOptions.isSupportRamLessAod()) {
            return -1;
        }
        Resources resources = context.getResources();
        if (resources.getInteger(R.integer.aod_clock_theme_type) == 0) {
            return getTextColor(context, MultiUserContentHelper.getSecureIntValue(context, AodConstants.AOD_CLOCK_MODE, 1000));
        }
        return resources.getColor(R.color.aod_clock_global_text_color);
    }
}
