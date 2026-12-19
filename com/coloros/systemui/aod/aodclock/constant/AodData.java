package com.coloros.systemui.aod.aodclock.constant;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemProperties;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.view.WindowManager;
import com.android.systemui.R;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.feature.AodFeatureOptions;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.keyguard.helper.ScreenResolutionHelper;
import java.util.Arrays;

/* JADX INFO: loaded from: classes2.dex */
public class AodData {
    private static final String TAG = "AodData";
    private static AodData sAodData;
    private boolean mAodDelayState;
    private int mAodEnable;
    private boolean mAodIsInShow;
    private int[] mAodUpdateArea;
    private Context mContext;
    private long mCurrentDayTotalDisplayTime;
    private long mCurrentDayTotalHideTime;
    private long mCurrentHideTime;
    private long mCurrentTime;
    private boolean mCurvedDisplaySwitchOn;
    private int[] mDefaultAreaOrderNum;
    private int mDisplayPeriodTimes;
    private boolean mFirstTimeInAod;
    private int mForceDisappearCount;
    private long mForceDisappearTime;
    private boolean mHideFromReset;
    private boolean mIsMoving;
    private boolean mIsShowingCurvedDisplay;
    private int mMaxUpdateTimes;
    private int mMinimumHideTime;
    private int mMobileDisplayCount;
    private boolean mNeedUpdateAodSetting;
    private int mResetUpdateTimes;
    private boolean mShowSamllFontLanaguage;
    private boolean mStartShow;
    private long mTimeTodayCount;
    private int mBeginHour = -1;
    private int mBeginMin = -1;
    private int mEndHour = -1;
    private int mEndMin = -1;
    private int mAodTopRegionZero = 100;
    private int mAodTopRegionOne = 360;
    private int mAodTopRegionTwo = AodConstants.CLOCK_DEFAULT_POSITION_2;
    private int mAodTopRegionThree = AodConstants.CLOCK_DEFAULT_POSITION_3;
    private int mAodTopRegionFour = AodConstants.CLOCK_DEFAULT_POSITION_4;
    private int mAodTopRegionFive = AodConstants.CLOCK_DEFAULT_POSITION_5;
    private int mAodClockMode = 1000;
    private int mAodEnableTime = 0;
    private int mAodEnableImmediate = 0;
    private int mAodEnableDateMode = 0;
    private int mAodEnableBattery = 1;
    private int mAodEnableNotification = 1;
    private int mAodEnableStep = 0;
    private int mAodEnableClockOnly = 0;
    private int mDefaultAreaOrder = 6;
    private float mAodClockAlpha = 0.7f;
    private int mTopOffset = 0;

    public int getAodEnableBattery() {
        return 1;
    }

    public int getAodEnableNotification() {
        return 1;
    }

    public static AodData getInstance(Context context) {
        if (sAodData == null) {
            sAodData = new AodData(context);
        }
        return sAodData;
    }

    private AodData(Context context) {
        this.mContext = context;
    }

    public void initAodData() {
        this.mBeginHour = MultiUserContentHelper.getSecureIntValue(this.mContext, AodConstants.AOD_SET_TIME_BEGIN_HOUR, 0);
        this.mBeginMin = MultiUserContentHelper.getSecureIntValue(this.mContext, AodConstants.AOD_SET_TIME_BEGIN_MIN, 0);
        this.mEndHour = MultiUserContentHelper.getSecureIntValue(this.mContext, AodConstants.AOD_SET_TIME_END_HOUR, 0);
        this.mEndMin = MultiUserContentHelper.getSecureIntValue(this.mContext, AodConstants.AOD_SET_TIME_END_MIN, 0);
        this.mAodEnable = MultiUserContentHelper.getSecureIntValue(this.mContext, AodConstants.AOD_ENABLE, 0);
        this.mAodEnableTime = MultiUserContentHelper.getSecureIntValue(this.mContext, AodConstants.AOD_USER_SET_TIME, 0);
        this.mAodEnableImmediate = MultiUserContentHelper.getSecureIntValue(this.mContext, AodConstants.AOD_ENABLE_IMMEDIATE, 0);
        this.mAodEnableDateMode = MultiUserContentHelper.getSecureIntValue(this.mContext, AodConstants.AOD_ENABLE_DATE_MODE, 0);
        this.mAodEnableBattery = MultiUserContentHelper.getSecureIntValue(this.mContext, AodConstants.AOD_ENABLE_BATTERY, 1);
        this.mAodEnableStep = MultiUserContentHelper.getSecureIntValue(this.mContext, AodConstants.AOD_ENABLE_STEP, 0);
        this.mAodEnableNotification = MultiUserContentHelper.getSecureIntValue(this.mContext, AodConstants.AOD_ENABLE_NOTIFICATION, 1);
        this.mAodEnableClockOnly = MultiUserContentHelper.getSecureIntValue(this.mContext, AodConstants.AOD_ENABLE_CLOCK_ONLY, 0);
        this.mAodClockMode = MultiUserContentHelper.getSecureIntValue(this.mContext, AodConstants.AOD_CLOCK_MODE, 16);
        this.mFirstTimeInAod = true;
        this.mAodDelayState = true;
        initPreventBurnData();
        initAodRegion();
    }

    public void updateAodPreventBurn() {
        if (this.mNeedUpdateAodSetting) {
            initPreventBurnData();
            initAodRegion();
            this.mNeedUpdateAodSetting = false;
        }
    }

    public void initAodRegion() {
        int i = this.mDefaultAreaOrder;
        this.mAodUpdateArea = new int[i];
        this.mDefaultAreaOrderNum = initAodAreaOrder(i);
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "initAodRegion: mDefaultAreaOrderNum " + Arrays.toString(this.mDefaultAreaOrderNum));
        float displayChangeProportion = KeyguardFeatureOption.isSupportResolutionSwitch() ? ScreenResolutionHelper.getInstance(this.mContext).getDisplayChangeProportion() : 1.0f;
        int iMax = (int) (2340.0f * displayChangeProportion);
        WindowManager windowManager = (WindowManager) this.mContext.getSystemService("window");
        if (windowManager != null) {
            DisplayMetrics displayMetrics = new DisplayMetrics();
            windowManager.getDefaultDisplay().getRealMetrics(displayMetrics);
            iMax = Math.max(displayMetrics.heightPixels, displayMetrics.widthPixels);
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "initAodRegion : screenHeight is " + iMax + ",proportion:" + displayChangeProportion);
        }
        if (!KeyguardFeatureOption.isSupportMotorHardWare()) {
            int dimensionPixelSize = this.mContext.getResources().getDimensionPixelSize(R.dimen.keyguard_lock_height);
            int dimensionPixelSize2 = this.mContext.getResources().getDimensionPixelSize(R.dimen.status_bar_height);
            this.mTopOffset = dimensionPixelSize + dimensionPixelSize2;
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "mLockIconHeight-->" + dimensionPixelSize + "  mStatusBarHeight-->" + dimensionPixelSize2 + "  mTopOffset-->" + this.mTopOffset);
        }
        String str = SystemProperties.get(AodConstants.AOD_UNDER_LIGHT_SENSOR_REGION);
        int i2 = (int) (((TextUtils.isEmpty(str) || str.length() < 2) ? 100 : Integer.parseInt(str.split(NavigationBarInflaterView.BUTTON_SEPARATOR)[3]) + 70) * displayChangeProportion);
        int i3 = this.mTopOffset;
        if (i2 < i3) {
            i2 = i3;
        }
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateContentAndPosition: mTopOffset-->" + this.mTopOffset + "   topRegion-->" + i2);
        int i4 = (int) (((float) SystemProperties.getInt(AodConstants.AOD_FINGERPRINT_ICON_SIZE, 0)) * displayChangeProportion);
        int i5 = (int) (((float) SystemProperties.getInt(AodConstants.AOD_FINGERPRINT_ICON_LOCATION, 0)) * displayChangeProportion);
        int i6 = (i4 == 0 && i5 == 0) ? (int) (displayChangeProportion * 1400.0f) : (int) (((iMax - i4) - i5) - (displayChangeProportion * 810.0f));
        int i7 = 1;
        int length = (i6 - i2) / (RealmeFeatureOption.isRealme() ? 5 : this.mAodUpdateArea.length - 1);
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "initAodRegion: mAodTopRegion is " + i2 + " initAodRegion: mAodBottomRegion is " + i6 + " average is " + length);
        this.mAodUpdateArea[0] = i2;
        while (true) {
            int[] iArr = this.mAodUpdateArea;
            if (i7 < iArr.length) {
                iArr[i7] = iArr[i7 - 1] + length;
                i7++;
            } else {
                LogUtil.normal(LogUtil.TAG_AOD, TAG, "initAodRegion: mAodUpdateArea " + Arrays.toString(this.mAodUpdateArea));
                this.mAodTopRegionZero = i2;
                this.mAodTopRegionOne = i2 + length;
                this.mAodTopRegionTwo = this.mAodTopRegionOne + length;
                this.mAodTopRegionThree = this.mAodTopRegionTwo + length;
                this.mAodTopRegionFour = this.mAodTopRegionThree + length;
                this.mAodTopRegionFive = i6;
                return;
            }
        }
    }

    private int[] initAodAreaOrder(int i) {
        int[] iArr = new int[i];
        for (int i2 = 0; i2 < i; i2++) {
            iArr[i2] = i2;
        }
        int length = iArr.length;
        for (int i3 = 0; i3 < length; i3++) {
            for (int i4 = length - 1; i4 > 0; i4--) {
                if (iArr[i4] % 2 == 0) {
                    int i5 = i4 - 1;
                    if (iArr[i5] % 2 == 1) {
                        int i6 = iArr[i4];
                        iArr[i4] = iArr[i5];
                        iArr[i5] = i6;
                    }
                }
            }
        }
        return iArr;
    }

    private void initPreventBurnData() {
        if (AodFeatureOptions.isIsPreventedScreenBurn()) {
            updateAodPreventData();
        }
    }

    public void saveAodPreventData(int i, int i2, int i3, int i4, float f) {
        this.mNeedUpdateAodSetting = true;
        SharedPreferences.Editor editorEdit = this.mContext.getSharedPreferences(AodConstants.AOD_PREVENT_BURN_PREFERENCE, 0).edit();
        editorEdit.putInt(AodConstants.AOD_AREA_ORDER_SETTING, i);
        editorEdit.putInt(AodConstants.AOD_MINIMUM_HIDE_MINUTE_SETTING, i2);
        editorEdit.putInt(AodConstants.AOD_RESET_UPDATE_TIMES_SETTING, i3);
        editorEdit.putInt(AodConstants.AOD_DISPLAY_PERIOD_SETTING, i4);
        editorEdit.putFloat(AodConstants.AOD_AOD_CLOCK_ALPHA_SETTING, f);
        editorEdit.apply();
    }

    private void saveCurrentDayHideTime() {
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "saveCurrentDayHideTime: mCurrentDayTotalHideTime " + this.mCurrentDayTotalHideTime);
        this.mContext.getSharedPreferences(AodConstants.AOD_PREVENT_BURN_PREFERENCE, 0).edit().putLong(AodConstants.AOD_CURRENT_DAY_HIDE_TIME, this.mCurrentDayTotalHideTime).apply();
    }

    public void updateCurrentDayHideTime() {
        this.mCurrentDayTotalHideTime = this.mContext.getSharedPreferences(AodConstants.AOD_PREVENT_BURN_PREFERENCE, 0).getLong(AodConstants.AOD_CURRENT_DAY_HIDE_TIME, 0L);
    }

    private void saveCurrentDayDisplayTime() {
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "saveCurrentDayDisplayTime: mCurrentDayTotalDisplayTime " + this.mCurrentDayTotalDisplayTime);
        this.mContext.getSharedPreferences(AodConstants.AOD_PREVENT_BURN_PREFERENCE, 0).edit().putLong(AodConstants.AOD_CURRENT_DAY_DISPLAY_TIME, this.mCurrentDayTotalDisplayTime).apply();
    }

    public void updateCurrentDayDisplayTime() {
        this.mCurrentDayTotalDisplayTime = this.mContext.getSharedPreferences(AodConstants.AOD_PREVENT_BURN_PREFERENCE, 0).getLong(AodConstants.AOD_CURRENT_DAY_DISPLAY_TIME, 0L);
    }

    private void updateAodPreventData() {
        SharedPreferences sharedPreferences = this.mContext.getSharedPreferences(AodConstants.AOD_PREVENT_BURN_PREFERENCE, 0);
        this.mDefaultAreaOrder = sharedPreferences.getInt(AodConstants.AOD_AREA_ORDER_SETTING, 6);
        this.mMinimumHideTime = sharedPreferences.getInt(AodConstants.AOD_MINIMUM_HIDE_MINUTE_SETTING, 5);
        this.mResetUpdateTimes = sharedPreferences.getInt(AodConstants.AOD_RESET_UPDATE_TIMES_SETTING, AodFeatureOptions.isPreventedScreenBurnDevices() ? 10 : 30);
        this.mDisplayPeriodTimes = sharedPreferences.getInt(AodConstants.AOD_DISPLAY_PERIOD_SETTING, AodFeatureOptions.isPreventedScreenBurnDevices() ? 12 : 4);
        this.mMaxUpdateTimes = this.mResetUpdateTimes * this.mDisplayPeriodTimes;
        this.mAodClockAlpha = sharedPreferences.getFloat(AodConstants.AOD_AOD_CLOCK_ALPHA_SETTING, 0.7f);
    }

    public int getBeginHour() {
        return this.mBeginHour;
    }

    public void setBeginHour(int i) {
        this.mBeginHour = i;
    }

    public int getBeginMin() {
        return this.mBeginMin;
    }

    public void setBeginMin(int i) {
        this.mBeginMin = i;
    }

    public int getEndHour() {
        return this.mEndHour;
    }

    public void setEndHour(int i) {
        this.mEndHour = i;
    }

    public int getEndMin() {
        return this.mEndMin;
    }

    public void setEndMin(int i) {
        this.mEndMin = i;
    }

    public int getAodClockMode() {
        return this.mAodClockMode;
    }

    public void setAodClockMode(int i) {
        this.mAodClockMode = i;
    }

    public int getAodEnableTime() {
        return this.mAodEnableTime;
    }

    public void setAodEnableTime(int i) {
        this.mAodEnableTime = i;
    }

    public void setAodEnableImmediate(int i) {
        this.mAodEnableImmediate = i;
    }

    public int getAodEnableDateMode() {
        return this.mAodEnableDateMode;
    }

    public void setAodEnableDateMode(int i) {
        this.mAodEnableDateMode = i;
    }

    public void setAodEnableBattery(int i) {
        this.mAodEnableBattery = i;
    }

    public void setAodEnableNotification(int i) {
        this.mAodEnableNotification = i;
    }

    public int getAodEnableStep() {
        return this.mAodEnableStep;
    }

    public void setAodEnableStep(int i) {
        this.mAodEnableStep = i;
    }

    public int getAodEnableClockOnly() {
        return this.mAodEnableClockOnly;
    }

    public void setAodEnableClockOnly(int i) {
        this.mAodEnableClockOnly = i;
    }

    public boolean isAodEnableTimeOpen() {
        return this.mAodEnableTime == 1;
    }

    public boolean isAodEnableImmediateOpen() {
        return this.mAodEnableImmediate == 1;
    }

    public boolean isAodClose() {
        return this.mAodEnableImmediate == 0;
    }

    public boolean isShowingCurvedDisplay() {
        return this.mIsShowingCurvedDisplay;
    }

    public void setShowingCurvedDisplay(boolean z) {
        this.mIsShowingCurvedDisplay = z;
    }

    public boolean isCurvedDisplaySwitchOn() {
        return this.mCurvedDisplaySwitchOn;
    }

    public void setCurvedDisplaySwitchOn(boolean z) {
        this.mCurvedDisplaySwitchOn = z;
    }

    public boolean isShowSamllFontLanaguage() {
        return this.mShowSamllFontLanaguage;
    }

    public void setShowSamllFontLanaguage(boolean z) {
        this.mShowSamllFontLanaguage = z;
    }

    public boolean isAodIsInShow() {
        return this.mAodIsInShow;
    }

    public void setAodIsInShow(boolean z) {
        this.mAodIsInShow = z;
    }

    public void updateCurrentHideTime(boolean z) {
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (this.mCurrentTime == 0) {
            this.mCurrentTime = jCurrentTimeMillis;
        }
        if (z) {
            this.mCurrentHideTime += jCurrentTimeMillis - this.mCurrentTime;
        }
        this.mCurrentTime = jCurrentTimeMillis;
        this.mCurrentDayTotalHideTime += this.mCurrentHideTime;
        saveCurrentDayHideTime();
    }

    public boolean isFirstTimeInAod() {
        return this.mFirstTimeInAod;
    }

    public void setFirstTimeInAod(boolean z) {
        this.mFirstTimeInAod = z;
    }

    public boolean isAodDelayState() {
        return this.mAodDelayState;
    }

    public void setAodDelayState(boolean z) {
        this.mAodDelayState = z;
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

    public boolean isAodEnable() {
        return this.mAodEnable == 1;
    }

    public void setAodEnable(int i) {
        this.mAodEnable = i;
    }

    public long getMinimumHideTime() {
        return ((long) this.mMinimumHideTime) * 60000;
    }

    public int getResetUpdateTimes() {
        return this.mResetUpdateTimes;
    }

    public int getMaxUpdateTimes() {
        return this.mMaxUpdateTimes;
    }

    public int[] getAodUpdateArea() {
        return this.mAodUpdateArea;
    }

    public void updateCurrentDayTotalDisplayTime(boolean z) {
        if (this.mStartShow == z) {
            LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateCurrentDayTotalDisplayTime: return startShow " + z);
            return;
        }
        this.mStartShow = z;
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (this.mTimeTodayCount == 0) {
            this.mTimeTodayCount = jCurrentTimeMillis;
        }
        if (z) {
            this.mTimeTodayCount = jCurrentTimeMillis;
        } else {
            this.mCurrentDayTotalDisplayTime += jCurrentTimeMillis - this.mTimeTodayCount;
            saveCurrentDayDisplayTime();
        }
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateCurrentDayTotalDisplayTime: mCurrentDayTotalDisplayTime " + this.mCurrentDayTotalDisplayTime);
    }

    public long getCurrentHideTime() {
        return this.mCurrentHideTime;
    }

    public void setCurrentHideTime(long j) {
        this.mCurrentHideTime = j;
    }

    public void setCurrentTime(long j) {
        this.mCurrentTime = j;
    }

    public int[] getDefaultAreaOrderNum() {
        return this.mDefaultAreaOrderNum;
    }

    public float getAodClockAlpha() {
        return this.mAodClockAlpha;
    }

    public boolean getIsMoving() {
        return this.mIsMoving;
    }

    public void setIsMoving(boolean z) {
        this.mIsMoving = z;
    }

    public boolean isHideFromReset() {
        return this.mHideFromReset;
    }

    public void setHideFromReset(boolean z) {
        this.mHideFromReset = z;
    }

    public void updateForceDisappearTime() {
        this.mForceDisappearTime += (((long) this.mMinimumHideTime) * 60000) - this.mCurrentHideTime;
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateForceDisappearTime: mForceDisappearTime " + this.mForceDisappearTime);
        this.mContext.getSharedPreferences(AodConstants.AOD_PREVENT_BURN_PREFERENCE, 0).edit().putLong(AodConstants.AOD_FORCE_DISAPPEAR_TIME, this.mForceDisappearTime).apply();
    }

    public void updateForceDisappearCount() {
        this.mForceDisappearCount++;
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateForceDisappearCount: mForceDisappearCount " + this.mForceDisappearCount);
        this.mContext.getSharedPreferences(AodConstants.AOD_PREVENT_BURN_PREFERENCE, 0).edit().putInt(AodConstants.AOD_FORCE_DISAPPEAR_COUNT, this.mForceDisappearCount).apply();
    }

    public void updateMobileDisplayCount() {
        this.mMobileDisplayCount++;
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateMobileDisplayCount: " + this.mMobileDisplayCount);
        this.mContext.getSharedPreferences(AodConstants.AOD_PREVENT_BURN_PREFERENCE, 0).edit().putInt(AodConstants.AOD_MOBILE_DISPLAY_COUNT, this.mMobileDisplayCount).apply();
    }

    public void updateAodUploadPreventData() {
        SharedPreferences sharedPreferences = this.mContext.getSharedPreferences(AodConstants.AOD_PREVENT_BURN_PREFERENCE, 0);
        this.mMobileDisplayCount = sharedPreferences.getInt(AodConstants.AOD_MOBILE_DISPLAY_COUNT, 0);
        this.mForceDisappearCount = sharedPreferences.getInt(AodConstants.AOD_FORCE_DISAPPEAR_COUNT, 0);
        this.mForceDisappearTime = sharedPreferences.getLong(AodConstants.AOD_FORCE_DISAPPEAR_TIME, 0L);
        this.mCurrentDayTotalDisplayTime = sharedPreferences.getLong(AodConstants.AOD_CURRENT_DAY_DISPLAY_TIME, 0L);
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateAodUploadPreventData: mMobileDisplayCount " + this.mMobileDisplayCount + " mForceDisappearCount " + this.mForceDisappearCount + " mForceDisappearTime " + this.mForceDisappearTime + " mCurrentDayTotalDisplayTime " + this.mCurrentDayTotalDisplayTime);
    }

    public void resetUploadData() {
        SharedPreferences sharedPreferences = this.mContext.getSharedPreferences(AodConstants.AOD_PREVENT_BURN_PREFERENCE, 0);
        this.mMobileDisplayCount = 0;
        this.mCurrentDayTotalHideTime = 0L;
        this.mCurrentDayTotalDisplayTime = 0L;
        this.mForceDisappearTime = 0L;
        this.mForceDisappearCount = 0;
        sharedPreferences.edit().putInt(AodConstants.AOD_MOBILE_DISPLAY_COUNT, 0).apply();
        sharedPreferences.edit().putLong(AodConstants.AOD_CURRENT_DAY_HIDE_TIME, 0L).apply();
        sharedPreferences.edit().putLong(AodConstants.AOD_CURRENT_DAY_DISPLAY_TIME, 0L).apply();
        sharedPreferences.edit().putLong(AodConstants.AOD_FORCE_DISAPPEAR_TIME, 0L).apply();
        sharedPreferences.edit().putInt(AodConstants.AOD_FORCE_DISAPPEAR_COUNT, 0).apply();
    }

    public int getMobileDisplayCount() {
        return this.mMobileDisplayCount;
    }

    public int getForceDisappearCount() {
        return this.mForceDisappearCount;
    }

    public long getForceDisappearTime() {
        return this.mForceDisappearTime;
    }

    public long getCurrentDayTotalDisplayTime() {
        return this.mCurrentDayTotalDisplayTime;
    }

    public long getCurrentDayTotalHideTime() {
        return this.mCurrentDayTotalHideTime;
    }
}
