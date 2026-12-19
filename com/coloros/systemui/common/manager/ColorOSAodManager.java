package com.coloros.systemui.common.manager;

import android.content.Context;
import com.android.systemui.assist.ui.DisplayUtils;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.keyguard.onscreenfingerprint.OnScreenFingerprintControl;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;

/* JADX INFO: loaded from: classes2.dex */
public class ColorOSAodManager {
    private static final String AOD_AREA = "/sys/kernel/oppo_display/aod_area";
    private static final int FINGER_HEIGHT_OFFSET = 80;
    private static final int FINGER_OFFSET_X = 50;
    private static final int FINGER_OFFSET_Y = 40;
    private static final int FINGER_WIDTH_OFFSET = 130;
    private static final int FOCUS_CLOCK_OFFSET = 92;
    private static final int FOCUS_DATE_OFFSET = 542;
    private static final int FOCUS_DATE_TOP_OFFSET = 5;
    private static final int FOCUS_WIDTH_OFFSET = 500;
    private static final String TAG = "ColorOSAodManager";
    private static ColorOSAodManager sColorOSAodManager;
    private boolean mAodIsShow;
    private IAodNearStateChange mAodNearStateChange;
    private String[] mAodDefaultClockArea = {"436", "338", "300", "320", "0", "2", "0", "255", ":"};
    private String[] mAodDefaultExtraArea = {"351", "704", "400", "300", "0", "2", "0", "255", ":"};
    private String[] mAodDefaultFingerprintArea = {"453", "2098", "200", "180", "0", "3", "0", "255"};
    private String[] mFocusDefaultTitleArea = {"290", "0", "500", "50", "0", "1", "0", "255", ":"};
    private String[] mFocusDefaultClockArea = {"290", "0", "600", "500", "0", "1", "0", "255", ":"};
    private String[] mFocusDefaultDateArea = {"290", "0", "500", "40", "0", "1", "0", "255", ":"};

    public interface IAodNearStateChange {
        public static final int PROXIMITY_SENSOR_FARAWAY = 1;
        public static final int PROXIMITY_SENSOR_NEAR = 0;

        void onNearStateChange(int i);
    }

    public static ColorOSAodManager getInstance() {
        if (sColorOSAodManager == null) {
            sColorOSAodManager = new ColorOSAodManager();
        }
        return sColorOSAodManager;
    }

    private ColorOSAodManager() {
    }

    public void addAodNearStateChange(IAodNearStateChange iAodNearStateChange) {
        this.mAodNearStateChange = iAodNearStateChange;
    }

    public void setAodNearState(int i) {
        IAodNearStateChange iAodNearStateChange = this.mAodNearStateChange;
        if (iAodNearStateChange != null) {
            iAodNearStateChange.onNearStateChange(i);
        }
    }

    public boolean isAodIsShow() {
        return this.mAodIsShow;
    }

    public void setAodIsShow(boolean z) {
        this.mAodIsShow = z;
    }

    public void updateAodClockArea(int[] iArr) {
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateAodClockArea: clockPosition is " + Arrays.toString(iArr));
        for (int i = 0; i < iArr.length; i++) {
            this.mAodDefaultClockArea[i] = String.valueOf(iArr[i]);
        }
    }

    public void updateAodExtraArea(int[] iArr) {
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateAodExtraArea: extraPosition is " + Arrays.toString(iArr));
        this.mAodDefaultExtraArea[1] = String.valueOf(iArr[1]);
    }

    public void updateAodArea(Context context) throws Throwable {
        updateFingerLocation(context);
        StringBuilder sb = new StringBuilder();
        for (String str : this.mAodDefaultClockArea) {
            sb.append((CharSequence) str);
            sb.append(" ");
        }
        this.mAodDefaultExtraArea[1] = String.valueOf(Math.max(Integer.parseInt(this.mAodDefaultExtraArea[1]), Integer.parseInt(this.mAodDefaultClockArea[1]) + Integer.parseInt(this.mAodDefaultClockArea[3]) + 5));
        for (String str2 : this.mAodDefaultExtraArea) {
            sb.append((CharSequence) str2);
            sb.append(" ");
        }
        for (String str3 : this.mAodDefaultFingerprintArea) {
            sb.append((CharSequence) str3);
            sb.append(" ");
        }
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateAodArea: value is " + sb.toString());
        setAodArea(sb.toString());
    }

    public void updateFocusAodArea(Context context, int i) {
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateFocusAodArea: topPosition is " + i);
        int width = DisplayUtils.getWidth(context);
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "screenWidth:" + width);
        if (width > 0) {
            int i2 = (width - 500) / 2;
            this.mFocusDefaultTitleArea[0] = String.valueOf(i2);
            this.mFocusDefaultClockArea[0] = String.valueOf(i2);
            this.mFocusDefaultDateArea[0] = String.valueOf(i2);
        }
        this.mFocusDefaultTitleArea[1] = String.valueOf(i);
        this.mFocusDefaultClockArea[1] = String.valueOf(Integer.parseInt(this.mFocusDefaultTitleArea[1]) + 92);
        this.mFocusDefaultDateArea[1] = String.valueOf(Integer.parseInt(this.mFocusDefaultClockArea[1]) + FOCUS_DATE_OFFSET);
        updateFingerLocation(context);
        StringBuilder sb = new StringBuilder();
        for (String str : this.mFocusDefaultTitleArea) {
            sb.append((CharSequence) str);
            sb.append(" ");
        }
        for (String str2 : this.mFocusDefaultClockArea) {
            sb.append((CharSequence) str2);
            sb.append(" ");
        }
        for (String str3 : this.mFocusDefaultDateArea) {
            sb.append((CharSequence) str3);
            sb.append(" ");
        }
        for (String str4 : this.mAodDefaultFingerprintArea) {
            sb.append((CharSequence) str4);
            sb.append(" ");
        }
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateFocusAodArea: value is " + sb.toString());
        setAodArea(sb.toString());
    }

    public void updateFingerArea(Context context) {
        updateFingerLocation(context);
        StringBuilder sb = new StringBuilder();
        for (String str : this.mAodDefaultFingerprintArea) {
            sb.append((CharSequence) str);
            sb.append(" ");
        }
        LogUtil.normal(LogUtil.TAG_AOD, TAG, "updateFingerArea: value is " + sb.toString());
        setAodArea(sb.toString());
    }

    private void updateFingerLocation(Context context) {
        int realScreenWidth = KeyguardUtils.getKeyguardUtils(context).getRealScreenWidth() / 2;
        int i = realScreenWidth - 87;
        int realScreenHeight = (KeyguardUtils.getKeyguardUtils(context).getRealScreenHeight() - OnScreenFingerprintControl.sIconMarginBottom) + 87;
        int i2 = realScreenHeight - 174;
        this.mAodDefaultFingerprintArea[0] = String.valueOf(i - 50);
        this.mAodDefaultFingerprintArea[1] = String.valueOf(i2 - 40);
        this.mAodDefaultFingerprintArea[2] = String.valueOf(((realScreenWidth + 87) - i) + FINGER_WIDTH_OFFSET);
        this.mAodDefaultFingerprintArea[3] = String.valueOf((realScreenHeight - i2) + 80);
    }

    private void setAodArea(String str) throws Throwable {
        FileWriter fileWriter = null;
        try {
            try {
                File file = new File(AOD_AREA);
                if (file.exists()) {
                    FileWriter fileWriter2 = new FileWriter(file);
                    try {
                        fileWriter2.write(str);
                        fileWriter2.flush();
                        fileWriter = fileWriter2;
                    } catch (Exception e) {
                        e = e;
                        fileWriter = fileWriter2;
                        KgdLogUtil.normal(TAG, "setAodArea exception : " + e.toString());
                        if (fileWriter == null) {
                            return;
                        }
                    } catch (Throwable th) {
                        th = th;
                        fileWriter = fileWriter2;
                        if (fileWriter != null) {
                            try {
                                fileWriter.close();
                            } catch (IOException unused) {
                            }
                        }
                        throw th;
                    }
                }
                if (fileWriter == null) {
                    return;
                }
            } catch (Throwable th2) {
                th = th2;
            }
        } catch (Exception e2) {
            e = e2;
        }
        try {
            fileWriter.close();
        } catch (IOException unused2) {
        }
    }
}
