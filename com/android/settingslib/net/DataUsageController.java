package com.android.settingslib.net;

import android.app.usage.NetworkStats;
import android.app.usage.NetworkStatsManager;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.INetworkStatsService;
import android.net.INetworkStatsSession;
import android.net.NetworkPolicy;
import android.net.NetworkPolicyManager;
import android.net.NetworkTemplate;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.support.v4.media.session.PlaybackStateCompat;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.text.format.DateUtils;
import android.util.Log;
import android.util.Range;
import com.android.internal.annotations.VisibleForTesting;
import com.android.internal.util.ArrayUtils;
import com.android.settingslib.internal.resource.InternalResourceLoad;
import java.time.ZonedDateTime;
import java.util.Formatter;
import java.util.Iterator;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public class DataUsageController {
    private static final int FIELDS = 10;
    private Callback mCallback;
    private final ConnectivityManager mConnectivityManager;
    private final Context mContext;
    private NetworkNameProvider mNetworkController;
    private final NetworkStatsManager mNetworkStatsManager;
    private final NetworkPolicyManager mPolicyManager;
    private INetworkStatsSession mSession;
    private final INetworkStatsService mStatsService = INetworkStatsService.Stub.asInterface(ServiceManager.getService("netstats"));
    private int mSubscriptionId = -1;
    private static final String TAG = "DataUsageController";
    private static final boolean DEBUG = Log.isLoggable(TAG, 3);
    private static final StringBuilder PERIOD_BUILDER = new StringBuilder(50);
    private static final Formatter PERIOD_FORMATTER = new Formatter(PERIOD_BUILDER, Locale.getDefault());

    public interface Callback {
        void onMobileDataEnabled(boolean z);
    }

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

    public interface NetworkNameProvider {
        String getMobileDataNetworkName();
    }

    public DataUsageController(Context context) {
        this.mContext = context;
        this.mConnectivityManager = ConnectivityManager.from(context);
        this.mPolicyManager = NetworkPolicyManager.from(this.mContext);
        this.mNetworkStatsManager = (NetworkStatsManager) context.getSystemService(NetworkStatsManager.class);
    }

    public void setNetworkController(NetworkNameProvider networkNameProvider) {
        this.mNetworkController = networkNameProvider;
    }

    public void setSubscriptionId(int i) {
        this.mSubscriptionId = i;
    }

    public long getDefaultWarningLevel() {
        return ((long) this.mContext.getResources().getInteger(InternalResourceLoad.getIntegerId(this.mContext, "default_data_warning_level_mb"))) * PlaybackStateCompat.ACTION_SET_CAPTIONING_ENABLED;
    }

    public void setCallback(Callback callback) {
        this.mCallback = callback;
    }

    private DataUsageInfo warn(String str) {
        Log.w(TAG, "Failed to get data usage, " + str);
        return null;
    }

    public DataUsageInfo getDataUsageInfo() {
        return getDataUsageInfo(DataUsageUtils.getMobileTemplate(this.mContext, this.mSubscriptionId));
    }

    public DataUsageInfo getWifiDataUsageInfo() {
        return getDataUsageInfo(NetworkTemplate.buildTemplateWifiWildcard());
    }

    public DataUsageInfo getDataUsageInfo(NetworkTemplate networkTemplate) {
        long epochMilli;
        long epochMilli2;
        NetworkPolicy networkPolicyFindNetworkPolicy = findNetworkPolicy(networkTemplate);
        long jCurrentTimeMillis = System.currentTimeMillis();
        Iterator itCycleIterator = networkPolicyFindNetworkPolicy != null ? networkPolicyFindNetworkPolicy.cycleIterator() : null;
        if (itCycleIterator == null || !itCycleIterator.hasNext()) {
            epochMilli = jCurrentTimeMillis;
            epochMilli2 = jCurrentTimeMillis - 2419200000L;
        } else {
            Range range = (Range) itCycleIterator.next();
            epochMilli2 = ((ZonedDateTime) range.getLower()).toInstant().toEpochMilli();
            epochMilli = ((ZonedDateTime) range.getUpper()).toInstant().toEpochMilli();
        }
        long usageLevel = getUsageLevel(networkTemplate, epochMilli2, epochMilli);
        if (usageLevel < 0) {
            return warn("no entry data");
        }
        DataUsageInfo dataUsageInfo = new DataUsageInfo();
        dataUsageInfo.startDate = epochMilli2;
        dataUsageInfo.usageLevel = usageLevel;
        dataUsageInfo.period = formatDateRange(epochMilli2, epochMilli);
        dataUsageInfo.cycleStart = epochMilli2;
        dataUsageInfo.cycleEnd = epochMilli;
        if (networkPolicyFindNetworkPolicy != null) {
            dataUsageInfo.limitLevel = networkPolicyFindNetworkPolicy.limitBytes > 0 ? networkPolicyFindNetworkPolicy.limitBytes : 0L;
            dataUsageInfo.warningLevel = networkPolicyFindNetworkPolicy.warningBytes > 0 ? networkPolicyFindNetworkPolicy.warningBytes : 0L;
        } else {
            dataUsageInfo.warningLevel = getDefaultWarningLevel();
        }
        NetworkNameProvider networkNameProvider = this.mNetworkController;
        if (networkNameProvider != null) {
            dataUsageInfo.carrier = networkNameProvider.getMobileDataNetworkName();
        }
        return dataUsageInfo;
    }

    public long getHistoricalUsageLevel(NetworkTemplate networkTemplate) {
        return getUsageLevel(networkTemplate, 0L, System.currentTimeMillis());
    }

    private long getUsageLevel(NetworkTemplate networkTemplate, long j, long j2) {
        try {
            NetworkStats.Bucket bucketQuerySummaryForDevice = this.mNetworkStatsManager.querySummaryForDevice(networkTemplate, j, j2);
            if (bucketQuerySummaryForDevice != null) {
                return bucketQuerySummaryForDevice.getRxBytes() + bucketQuerySummaryForDevice.getTxBytes();
            }
            Log.w(TAG, "Failed to get data usage, no entry data");
            return -1L;
        } catch (RemoteException unused) {
            Log.w(TAG, "Failed to get data usage, remote call failed");
            return -1L;
        }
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

    private static String statsBucketToString(NetworkStats.Bucket bucket) {
        if (bucket == null) {
            return null;
        }
        return "Entry[bucketDuration=" + (bucket.getEndTimeStamp() - bucket.getStartTimeStamp()) + ",bucketStart=" + bucket.getStartTimeStamp() + ",rxBytes=" + bucket.getRxBytes() + ",rxPackets=" + bucket.getRxPackets() + ",txBytes=" + bucket.getTxBytes() + ",txPackets=" + bucket.getTxPackets() + ']';
    }

    @VisibleForTesting
    public TelephonyManager getTelephonyManager() {
        int defaultDataSubscriptionId = this.mSubscriptionId;
        if (!SubscriptionManager.isValidSubscriptionId(defaultDataSubscriptionId)) {
            defaultDataSubscriptionId = SubscriptionManager.getDefaultDataSubscriptionId();
        }
        if (!SubscriptionManager.isValidSubscriptionId(defaultDataSubscriptionId)) {
            int[] activeSubscriptionIdList = SubscriptionManager.from(this.mContext).getActiveSubscriptionIdList();
            if (!ArrayUtils.isEmpty(activeSubscriptionIdList)) {
                defaultDataSubscriptionId = activeSubscriptionIdList[0];
            }
        }
        return TelephonyManager.from(this.mContext).createForSubscriptionId(defaultDataSubscriptionId);
    }

    public void setMobileDataEnabled(boolean z) {
        Log.d(TAG, "setMobileDataEnabled: enabled=" + z);
        getTelephonyManager().setDataEnabled(z);
        Callback callback = this.mCallback;
        if (callback != null) {
            callback.onMobileDataEnabled(z);
        }
    }

    public boolean isMobileDataSupported() {
        return this.mConnectivityManager.isNetworkSupported(0) && getTelephonyManager().getSimState() == 5;
    }

    public boolean isMobileDataEnabled() {
        return getTelephonyManager().isDataEnabled();
    }

    static int getNetworkType(NetworkTemplate networkTemplate) {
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

    private String getActiveSubscriberId() {
        return getTelephonyManager().getSubscriberId();
    }

    private String formatDateRange(long j, long j2) {
        String string;
        synchronized (PERIOD_BUILDER) {
            PERIOD_BUILDER.setLength(0);
            string = DateUtils.formatDateRange(this.mContext, PERIOD_FORMATTER, j, j2, 65552, null).toString();
        }
        return string;
    }
}
