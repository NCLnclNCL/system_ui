package com.color.compat.internal.os;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.android.internal.os.BatterySipper;
import com.android.internal.os.BatteryStatsHelper;
import com.color.inner.internal.os.BatterySipperWrapper;
import com.color.inner.internal.os.BatteryStatsHelperWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class BatteryStatsHelperNative {
    private static String TAG = "BatteryStatsHelperNative";
    private BatteryStatsHelper mBatteryStatusHelper;
    private BatteryStatsHelperWrapper mHelper;

    @RequiresApi(api = 26)
    public BatteryStatsHelperNative(Context context) {
        try {
            if (VersionUtils.isQ()) {
                this.mHelper = new BatteryStatsHelperWrapper(context);
            } else {
                if (VersionUtils.isO()) {
                    this.mBatteryStatusHelper = new BatteryStatsHelper(context);
                    return;
                }
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public static String makemAh(double d) {
        try {
            if (VersionUtils.isQ()) {
                return BatteryStatsHelperWrapper.makemAh(d);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return "";
        }
    }

    @RequiresApi(api = 26)
    public void create(Bundle bundle) {
        try {
            if (VersionUtils.isQ()) {
                this.mHelper.create(bundle);
            } else {
                if (VersionUtils.isO()) {
                    this.mBatteryStatusHelper.create(bundle);
                    return;
                }
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 26)
    public void refreshStats(int i, int i2) {
        try {
            if (VersionUtils.isQ()) {
                this.mHelper.refreshStats(i, i2);
            } else {
                if (VersionUtils.isO()) {
                    this.mBatteryStatusHelper.refreshStats(i, i2);
                    return;
                }
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 26)
    public List<BatterySipperNative> getUsageList() {
        ArrayList arrayList = new ArrayList();
        try {
            if (VersionUtils.isQ()) {
                List usageList = this.mHelper.getUsageList();
                if (usageList != null) {
                    Iterator it = usageList.iterator();
                    while (it.hasNext()) {
                        arrayList.add(new BatterySipperNative((BatterySipperWrapper) it.next()));
                    }
                }
            } else if (VersionUtils.isO()) {
                List usageList2 = this.mBatteryStatusHelper.getUsageList();
                if (usageList2 != null) {
                    Iterator it2 = usageList2.iterator();
                    while (it2.hasNext()) {
                        arrayList.add(new BatterySipperNative((BatterySipper) it2.next()));
                    }
                }
            } else {
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
        return arrayList;
    }
}
