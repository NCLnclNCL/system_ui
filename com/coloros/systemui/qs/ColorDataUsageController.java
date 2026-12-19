package com.coloros.systemui.qs;

import android.app.usage.NetworkStats;
import android.app.usage.NetworkStatsManager;
import android.content.Context;
import android.content.res.Resources;
import android.net.NetworkPolicy;
import android.net.NetworkPolicyManager;
import android.net.NetworkTemplate;
import android.os.RemoteException;
import android.provider.Settings;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.text.format.Formatter;
import android.util.Range;
import com.android.settingslib.net.DataUsageController;
import com.android.settingslib.net.DataUsageUtils;
import com.android.systemui.R;
import com.android.systemui.statusbar.policy.NetworkController;
import com.color.compat.telephony.SubscriptionManagerNative;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.util.NetworkServiceProxy;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.Iterator;
import java.util.List;
import java.util.TimeZone;

/* JADX INFO: loaded from: classes2.dex */
public class ColorDataUsageController {
    private static final String KEY_DAILY_ALERT = "oppo_comm_simsettings_daily_alert_";
    private static final int LAST_FOUR_WEEKS = 4;
    private static final long NOT_DAILY_ALERT = -1;
    private static final String TAG = "ColorDataUsageController";
    private Context mContext;
    private DataUsageController mDataController;
    private final NetworkController mNetworkController;
    private final NetworkStatsManager mNetworkStatsManager;
    private final NetworkPolicyManager mPolicyManager;

    public static class DataUsageInfo {
        public String carrier;
        public long cycleEnd;
        public long cycleStart;
        public long limitLevel;
        public String period;
        public long startDate;
        public long usageLevel;
        public long warningLevel;
    }

    public ColorDataUsageController(Context context, NetworkController networkController) {
        this.mDataController = networkController.getMobileDataController();
        this.mNetworkStatsManager = (NetworkStatsManager) context.getSystemService(NetworkStatsManager.class);
        this.mPolicyManager = NetworkPolicyManager.from(context);
        this.mNetworkController = networkController;
        this.mContext = context;
    }

    public String getDataUsageInfo() {
        NetworkTemplate mobileTemplate = DataUsageUtils.getMobileTemplate(this.mContext, getActiveDataSubscriptionId());
        Resources resources = this.mContext.getResources();
        DataUsageInfo dataUsageInfo = getDataUsageInfo(mobileTemplate);
        if (dataUsageInfo == null) {
            return "";
        }
        String iccIdFromSubscriptionInfo = getIccIdFromSubscriptionInfo(this.mContext, SubscriptionManager.getSlotIndex(getActiveDataSubscriptionId()));
        long j = Settings.Global.getLong(this.mContext.getContentResolver(), KEY_DAILY_ALERT + iccIdFromSubscriptionInfo, -1L);
        long usageLevel = getUsageLevel(mobileTemplate, getStartTimeOfDay(), System.currentTimeMillis());
        if (j > 0) {
            if (dataUsageInfo.limitLevel <= 0) {
                return resources.getString(R.string.quick_settings_footer_cellular_data_usage_today_remaining, formatBytes(usageLevel), formatBytes(j - usageLevel));
            }
            return resources.getString(R.string.quick_settings_footer_cellular_data_usage_this_month_remaining, formatBytes(usageLevel), formatBytes(dataUsageInfo.limitLevel - dataUsageInfo.usageLevel));
        }
        if (dataUsageInfo.limitLevel <= 0) {
            if (NetworkServiceProxy.hasSoftSimCard(this.mContext)) {
                return resources.getString(R.string.quick_settings_footer_cellular_data_usage_soft_sim_card, formatBytes(dataUsageInfo.usageLevel));
            }
            return resources.getString(R.string.quick_settings_footer_cellular_data_usage_this_month, formatBytes(dataUsageInfo.usageLevel));
        }
        return resources.getString(R.string.quick_settings_footer_cellular_data_usage_this_month_remaining, formatBytes(usageLevel), formatBytes(dataUsageInfo.limitLevel - dataUsageInfo.usageLevel));
    }

    public DataUsageInfo getDataUsageInfo(NetworkTemplate networkTemplate) {
        long epochMilli;
        NetworkPolicy networkPolicyFindNetworkPolicy = findNetworkPolicy(networkTemplate);
        long jCurrentTimeMillis = System.currentTimeMillis();
        Iterator itCycleIterator = networkPolicyFindNetworkPolicy != null ? networkPolicyFindNetworkPolicy.cycleIterator() : null;
        if (itCycleIterator == null || !itCycleIterator.hasNext()) {
            epochMilli = jCurrentTimeMillis - 2419200000L;
        } else {
            Range range = (Range) itCycleIterator.next();
            epochMilli = ((ZonedDateTime) range.getLower()).toInstant().toEpochMilli();
            jCurrentTimeMillis = ((ZonedDateTime) range.getUpper()).toInstant().toEpochMilli();
        }
        long usageLevel = getUsageLevel(networkTemplate, epochMilli, jCurrentTimeMillis);
        if (usageLevel < 0) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "no entry data");
            return null;
        }
        DataUsageInfo dataUsageInfo = new DataUsageInfo();
        dataUsageInfo.startDate = epochMilli;
        dataUsageInfo.usageLevel = usageLevel;
        dataUsageInfo.cycleStart = epochMilli;
        dataUsageInfo.cycleEnd = jCurrentTimeMillis;
        if (networkPolicyFindNetworkPolicy != null) {
            dataUsageInfo.limitLevel = networkPolicyFindNetworkPolicy.limitBytes > 0 ? networkPolicyFindNetworkPolicy.limitBytes : 0L;
            dataUsageInfo.warningLevel = networkPolicyFindNetworkPolicy.warningBytes > 0 ? networkPolicyFindNetworkPolicy.warningBytes : 0L;
        } else {
            dataUsageInfo.warningLevel = this.mDataController.getDefaultWarningLevel();
        }
        NetworkController networkController = this.mNetworkController;
        if (networkController != null) {
            dataUsageInfo.carrier = networkController.getMobileDataNetworkName();
        }
        return dataUsageInfo;
    }

    private NetworkPolicy findNetworkPolicy(NetworkTemplate networkTemplate) {
        NetworkPolicy[] networkPolicies;
        NetworkPolicyManager networkPolicyManager = this.mPolicyManager;
        if (networkPolicyManager == null || networkTemplate == null || (networkPolicies = networkPolicyManager.getNetworkPolicies()) == null) {
            return null;
        }
        for (NetworkPolicy networkPolicy : networkPolicies) {
            if (networkPolicy != null && networkTemplate.equals(networkPolicy.template)) {
                return networkPolicy;
            }
        }
        return null;
    }

    private long getUsageLevel(NetworkTemplate networkTemplate, long j, long j2) {
        try {
            NetworkStats.Bucket bucketQuerySummaryForDevice = this.mNetworkStatsManager.querySummaryForDevice(getNetworkType(networkTemplate), getActiveSubscriberId(), j, j2);
            if (bucketQuerySummaryForDevice != null) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "getUsageLevel start： " + j + " end: " + j2 + " usageLevel: " + (bucketQuerySummaryForDevice.getRxBytes() + bucketQuerySummaryForDevice.getTxBytes()));
                return bucketQuerySummaryForDevice.getRxBytes() + bucketQuerySummaryForDevice.getTxBytes();
            }
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "Failed to get data usage, no entry data");
            return -1L;
        } catch (RemoteException unused) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "Failed to get data usage, remote call failed");
            return -1L;
        }
    }

    private static int getDefaultSubscriptionId(Context context) {
        SubscriptionManager subscriptionManagerFrom = SubscriptionManager.from(context);
        if (subscriptionManagerFrom == null) {
            return -1;
        }
        SubscriptionInfo defaultDataSubscriptionInfo = subscriptionManagerFrom.getDefaultDataSubscriptionInfo();
        if (defaultDataSubscriptionInfo == null) {
            List<SubscriptionInfo> activeSubscriptionInfoList = subscriptionManagerFrom.getActiveSubscriptionInfoList();
            if (activeSubscriptionInfoList == null || activeSubscriptionInfoList.size() <= 0) {
                return -1;
            }
            defaultDataSubscriptionInfo = activeSubscriptionInfoList.get(0);
        }
        return defaultDataSubscriptionInfo.getSubscriptionId();
    }

    private int getActiveDataSubscriptionId() {
        int activeDataSubscriptionId = SubscriptionManagerNative.getActiveDataSubscriptionId();
        if (activeDataSubscriptionId != -1) {
            return activeDataSubscriptionId;
        }
        int defaultSubscriptionId = getDefaultSubscriptionId(this.mContext);
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "getActiveDataSubscriptionId return -1, getDefaultSubscriptionId: " + defaultSubscriptionId);
        return defaultSubscriptionId;
    }

    private String getActiveSubscriberId() {
        TelephonyManager telephonyManagerFrom = TelephonyManager.from(this.mContext);
        int activeDataSubscriptionId = getActiveDataSubscriptionId();
        if (activeDataSubscriptionId == -1) {
            activeDataSubscriptionId = SubscriptionManager.getDefaultDataSubscriptionId();
        }
        return telephonyManagerFrom.getSubscriberId(activeDataSubscriptionId);
    }

    private int getNetworkType(NetworkTemplate networkTemplate) {
        if (networkTemplate == null) {
            return -1;
        }
        int matchRule = networkTemplate.getMatchRule();
        if (matchRule != 1) {
            if (matchRule != 4) {
                if (matchRule == 5) {
                    return 9;
                }
                if (matchRule == 6 || matchRule != 7) {
                    return 0;
                }
            }
            return 1;
        }
        return 0;
    }

    private long getStartTimeOfDay() {
        Calendar calendar = Calendar.getInstance(TimeZone.getDefault());
        calendar.setTimeInMillis(System.currentTimeMillis());
        calendar.set(11, 0);
        calendar.set(12, 0);
        calendar.set(13, 0);
        calendar.set(14, 0);
        return calendar.getTimeInMillis();
    }

    public static String getIccIdFromSubscriptionInfo(Context context, int i) {
        SubscriptionInfo activeSubscriptionInfoForSimSlotIndex = SubscriptionManager.from(context).getActiveSubscriptionInfoForSimSlotIndex(i);
        if (activeSubscriptionInfoForSimSlotIndex != null) {
            return activeSubscriptionInfoForSimSlotIndex.getIccId();
        }
        return null;
    }

    private String formatBytes(long j) {
        Context context = this.mContext;
        if (j < 0) {
            j = 0;
        }
        return Formatter.formatFileSize(context, j, 8);
    }
}
