package com.coloros.systemui.aod.focusmode;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.SystemProperties;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.view.WindowManager;
import com.android.systemui.R;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.constant.AodConstants;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;

/* JADX INFO: loaded from: classes2.dex */
public class FocusAodData {
    private static final String TAG = "FocusAodData";
    private static FocusAodData sAodData;
    private Context mContext;
    private boolean mFocusIsInShow;
    private int mAodTopRegionZero = 100;
    private int mAodTopRegionOne = 240;
    private int mAodTopRegionTwo = FocusConstants.CLOCK_DEFAULT_POSITION_2;
    private int mAodTopRegionThree = FocusConstants.CLOCK_DEFAULT_POSITION_3;
    private int mAodTopRegionFour = FocusConstants.CLOCK_DEFAULT_POSITION_4;
    private int mAodTopRegionFive = FocusConstants.CLOCK_DEFAULT_POSITION_5;
    private int mTopOffset = 0;

    public static FocusAodData getInstance(Context context) {
        if (sAodData == null) {
            sAodData = new FocusAodData(context);
        }
        return sAodData;
    }

    private FocusAodData(Context context) {
        this.mContext = context;
        initFocusAodRegion();
    }

    @SuppressLint({"NewApi"})
    private void initFocusAodRegion() {
        int i;
        WindowManager windowManager = (WindowManager) this.mContext.getSystemService("window");
        if (windowManager != null) {
            DisplayMetrics displayMetrics = new DisplayMetrics();
            windowManager.getDefaultDisplay().getRealMetrics(displayMetrics);
            i = displayMetrics.heightPixels;
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "initAodRegion : screenHeight is " + i);
        } else {
            i = 2340;
        }
        if (!KeyguardFeatureOption.isSupportMotorHardWare()) {
            int dimensionPixelSize = this.mContext.getResources().getDimensionPixelSize(R.dimen.keyguard_lock_height);
            int dimensionPixelSize2 = this.mContext.getResources().getDimensionPixelSize(R.dimen.status_bar_height);
            this.mTopOffset = dimensionPixelSize + dimensionPixelSize2;
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "mLockIconHeight-->" + dimensionPixelSize + "  mStatusBarHeight-->" + dimensionPixelSize2 + "  mTopOffset-->" + this.mTopOffset);
        }
        String str = SystemProperties.get(AodConstants.AOD_UNDER_LIGHT_SENSOR_REGION);
        int i2 = (TextUtils.isEmpty(str) || str.length() < 2) ? 100 : Integer.parseInt(str.split(NavigationBarInflaterView.BUTTON_SEPARATOR)[3]) + 70;
        int i3 = this.mTopOffset;
        if (i2 < i3) {
            i2 = i3;
        }
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateContentAndPosition: mTopOffset-->" + this.mTopOffset + "   topRegion-->" + i2);
        int i4 = SystemProperties.getInt(AodConstants.AOD_FINGERPRINT_ICON_SIZE, 0);
        int i5 = SystemProperties.getInt(AodConstants.AOD_FINGERPRINT_ICON_LOCATION, 0);
        int iDip2pixel = (i4 == 0 && i5 == 0) ? FocusConstants.CLOCK_DEFAULT_POSITION_5 : ((i - i4) - i5) - FocusUtils.dip2pixel(this.mContext, 304.0f);
        int i6 = (iDip2pixel - i2) / 5;
        this.mAodTopRegionZero = i2;
        this.mAodTopRegionOne = i2 + i6;
        this.mAodTopRegionTwo = this.mAodTopRegionOne + i6;
        this.mAodTopRegionThree = this.mAodTopRegionTwo + i6;
        this.mAodTopRegionFour = this.mAodTopRegionThree + i6;
        this.mAodTopRegionFive = iDip2pixel;
    }

    public int getAodTopRegionZero() {
        return this.mAodTopRegionZero;
    }

    public int getAodTopRegionOne() {
        return this.mAodTopRegionOne;
    }

    public int getAodTopRegionTwo() {
        return this.mAodTopRegionTwo;
    }

    public int getAodTopRegionThree() {
        return this.mAodTopRegionThree;
    }

    public int getAodTopRegionFour() {
        return this.mAodTopRegionFour;
    }

    public int getAodTopRegionFive() {
        return this.mAodTopRegionFive;
    }

    public boolean isFocusIsInShow() {
        return this.mFocusIsInShow;
    }

    public void setFocusIsInShow(boolean z) {
        this.mFocusIsInShow = z;
    }
}
