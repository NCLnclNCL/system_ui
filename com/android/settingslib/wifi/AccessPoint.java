package com.android.settingslib.wifi;

import android.app.AppGlobals;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.net.NetworkKey;
import android.net.NetworkScoreManager;
import android.net.NetworkScorerAppData;
import android.net.ScoredNetwork;
import android.net.wifi.IWifiManager;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.net.wifi.WifiNetworkScoreCache;
import android.net.wifi.hotspot2.OsuProvider;
import android.net.wifi.hotspot2.PasspointConfiguration;
import android.net.wifi.hotspot2.ProvisioningCallback;
import android.os.Bundle;
import android.os.Parcelable;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.SystemClock;
import android.os.UserHandle;
import android.text.TextUtils;
import android.util.ArraySet;
import android.util.Log;
import android.util.Pair;
import androidx.annotation.GuardedBy;
import androidx.annotation.NonNull;
import androidx.mediarouter.media.SystemMediaRouteProvider;
import com.android.internal.annotations.VisibleForTesting;
import com.android.internal.util.CollectionUtils;
import com.android.settingslib.R;
import com.android.settingslib.utils.ThreadUtils;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.coloros.systemui.smartlock.SmartlockMediator;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

/* JADX INFO: loaded from: classes.dex */
public class AccessPoint implements Comparable<AccessPoint> {
    private static final int EAP_UNKNOWN = 0;
    private static final int EAP_WPA = 1;
    private static final int EAP_WPA2_WPA3 = 2;
    private static final int HE_CAPABLE_BSSID = 3;
    public static final int HIGHER_FREQ_24GHZ = 2500;
    public static final int HIGHER_FREQ_5GHZ = 5900;
    private static final int HT_CAPABLE_BSSID = 1;
    static final String KEY_CARRIER_AP_EAP_TYPE = "key_carrier_ap_eap_type";
    static final String KEY_CARRIER_NAME = "key_carrier_name";
    static final String KEY_CONFIG = "key_config";
    static final String KEY_EAPTYPE = "eap_psktype";
    static final String KEY_FQDN = "key_fqdn";
    static final String KEY_IS_CARRIER_AP = "key_is_carrier_ap";
    static final String KEY_NETWORKINFO = "key_networkinfo";
    public static final String KEY_PREFIX_AP = "AP:";
    public static final String KEY_PREFIX_FQDN = "FQDN:";
    public static final String KEY_PREFIX_OSU = "OSU:";
    static final String KEY_PROVIDER_FRIENDLY_NAME = "key_provider_friendly_name";
    static final String KEY_PSKTYPE = "key_psktype";
    static final String KEY_SCANRESULTS = "key_scanresults";
    static final String KEY_SCOREDNETWORKCACHE = "key_scorednetworkcache";
    static final String KEY_SECURITY = "key_security";
    static final String KEY_SPEED = "key_speed";
    static final String KEY_SSID = "key_ssid";
    static final String KEY_WIFIINFO = "key_wifiinfo";
    private static final int LEGACY_CAPABLE_BSSID = 0;
    public static final int LOWER_FREQ_24GHZ = 2400;
    public static final int LOWER_FREQ_5GHZ = 4900;
    private static final int MAX_CAPABLE_BSSID = Integer.MAX_VALUE;
    private static final int PSK_SAE = 4;
    private static final int PSK_UNKNOWN = 0;
    private static final int PSK_WPA = 1;
    private static final int PSK_WPA2 = 2;
    private static final int PSK_WPA_WPA2 = 3;
    public static final int SECURITY_DPP = 9;
    public static final int SECURITY_EAP = 3;
    public static final int SECURITY_EAP_SUITE_B = 6;
    public static final int SECURITY_MAX_VAL = 12;
    public static final int SECURITY_NONE = 0;
    public static final int SECURITY_OWE = 4;
    public static final int SECURITY_OWE_TRANSITION = 8;
    public static final int SECURITY_PSK = 2;
    public static final int SECURITY_PSK_SAE_TRANSITION = 7;
    public static final int SECURITY_SAE = 5;
    public static final int SECURITY_WAPI_CERT = 11;
    public static final int SECURITY_WAPI_PSK = 10;
    public static final int SECURITY_WEP = 1;
    public static final int SIGNAL_LEVELS = 5;
    static final String TAG = "SettingsLib.AccessPoint";
    public static final int UNREACHABLE_RSSI = Integer.MIN_VALUE;
    private static final int VHT_CAPABLE_BSSID = 2;
    private static final int WIFI_GENERATION_4 = 4;
    private static final int WIFI_GENERATION_5 = 5;
    private static final int WIFI_GENERATION_6 = 6;
    private static final int WIFI_GENERATION_LEGACY = 0;
    private String bssid;
    AccessPointListener mAccessPointListener;
    private int mCarrierApEapType;
    private String mCarrierName;
    private WifiConfiguration mConfig;
    private WifiManager.ActionListener mConnectListener;
    private final Context mContext;
    private int mEapType;

    @GuardedBy("mLock")
    private final ArraySet<ScanResult> mExtraScanResults;
    private String mFqdn;
    private WifiInfo mInfo;
    private boolean mIsCarrierAp;
    private boolean mIsRoaming;
    private boolean mIsScoredNetworkMetered;
    private String mKey;
    private final Object mLock;
    private NetworkInfo mNetworkInfo;
    private String mOsuFailure;
    private OsuProvider mOsuProvider;
    private boolean mOsuProvisioningComplete;
    private String mOsuStatus;
    private String mProviderFriendlyName;
    private int mRssi;

    @GuardedBy("mLock")
    private final ArraySet<ScanResult> mScanResults;
    private final Map<String, TimestampedScoredNetwork> mScoredNetworkCache;
    private int mSpeed;
    private Object mTag;
    private boolean mTwtSupport;
    private boolean mVhtMax8SpatialStreamsSupport;
    private int mWifiGeneration;
    private WifiManager mWifiManager;
    private int networkId;
    private int pskType;
    private int security;
    private String ssid;
    private int wapiPskType;
    static final AtomicInteger sLastId = new AtomicInteger(0);
    private static final String sPskSuffix = NavigationBarInflaterView.BUTTON_SEPARATOR + String.valueOf(2);
    private static final String sSaeSuffix = NavigationBarInflaterView.BUTTON_SEPARATOR + String.valueOf(5);
    private static final String sPskSaeSuffix = NavigationBarInflaterView.BUTTON_SEPARATOR + String.valueOf(7);
    private static final String sOweSuffix = NavigationBarInflaterView.BUTTON_SEPARATOR + String.valueOf(4);
    private static final String sOpenSuffix = NavigationBarInflaterView.BUTTON_SEPARATOR + String.valueOf(0);
    private static final String sOweTransSuffix = NavigationBarInflaterView.BUTTON_SEPARATOR + String.valueOf(8);

    public interface AccessPointListener {
        void onAccessPointChanged(AccessPoint accessPoint);

        void onLevelChanged(AccessPoint accessPoint);
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface Speed {
        public static final int FAST = 20;
        public static final int MODERATE = 10;
        public static final int NONE = 0;
        public static final int SLOW = 5;
        public static final int VERY_FAST = 30;
    }

    private static int roundToClosestSpeedEnum(int i) {
        if (i < 5) {
            return 0;
        }
        if (i < 7) {
            return 5;
        }
        if (i < 15) {
            return 10;
        }
        return i < 25 ? 20 : 30;
    }

    public static String securityToString(int i, int i2) {
        if (i == 1) {
            return "WEP";
        }
        if (i == 2) {
            if (i2 == 1) {
                return "WPA";
            }
            if (i2 == 2) {
                return "WPA2";
            }
            return i2 == 3 ? "WPA_WPA2" : "PSK";
        }
        if (i == 3) {
            return "EAP";
        }
        if (i == 9) {
            return "DPP";
        }
        if (i == 5) {
            return "SAE";
        }
        if (i == 6) {
            return "SUITE_B";
        }
        if (i == 4) {
            return "OWE";
        }
        if (i == 7) {
            return "PSK+SAE";
        }
        return i == 8 ? "OWE_TRANSITION" : "NONE";
    }

    public AccessPoint(Context context, Bundle bundle) {
        this.mLock = new Object();
        this.mScanResults = new ArraySet<>();
        this.mExtraScanResults = new ArraySet<>();
        this.mScoredNetworkCache = new HashMap();
        this.networkId = -1;
        this.pskType = 0;
        this.mEapType = 0;
        this.mRssi = Integer.MIN_VALUE;
        this.mWifiGeneration = 0;
        this.mTwtSupport = false;
        this.mVhtMax8SpatialStreamsSupport = false;
        this.mSpeed = 0;
        this.mIsScoredNetworkMetered = false;
        this.mIsRoaming = false;
        this.mIsCarrierAp = false;
        this.mOsuProvisioningComplete = false;
        this.mCarrierApEapType = -1;
        this.mCarrierName = null;
        this.mContext = context;
        if (bundle.containsKey(KEY_CONFIG)) {
            this.mConfig = (WifiConfiguration) bundle.getParcelable(KEY_CONFIG);
        }
        WifiConfiguration wifiConfiguration = this.mConfig;
        if (wifiConfiguration != null) {
            loadConfig(wifiConfiguration);
        }
        if (bundle.containsKey(KEY_SSID)) {
            this.ssid = bundle.getString(KEY_SSID);
        }
        if (bundle.containsKey(KEY_SECURITY)) {
            this.security = bundle.getInt(KEY_SECURITY);
        }
        if (bundle.containsKey(KEY_SPEED)) {
            this.mSpeed = bundle.getInt(KEY_SPEED);
        }
        if (bundle.containsKey(KEY_PSKTYPE)) {
            this.pskType = bundle.getInt(KEY_PSKTYPE);
        }
        if (bundle.containsKey(KEY_EAPTYPE)) {
            this.mEapType = bundle.getInt(KEY_EAPTYPE);
        }
        this.mInfo = (WifiInfo) bundle.getParcelable(KEY_WIFIINFO);
        if (bundle.containsKey(KEY_NETWORKINFO)) {
            this.mNetworkInfo = (NetworkInfo) bundle.getParcelable(KEY_NETWORKINFO);
        }
        if (bundle.containsKey(KEY_SCANRESULTS)) {
            Parcelable[] parcelableArray = bundle.getParcelableArray(KEY_SCANRESULTS);
            this.mScanResults.clear();
            for (Parcelable parcelable : parcelableArray) {
                this.mScanResults.add((ScanResult) parcelable);
            }
        }
        if (bundle.containsKey(KEY_SCOREDNETWORKCACHE)) {
            for (TimestampedScoredNetwork timestampedScoredNetwork : bundle.getParcelableArrayList(KEY_SCOREDNETWORKCACHE)) {
                this.mScoredNetworkCache.put(timestampedScoredNetwork.getScore().networkKey.wifiKey.bssid, timestampedScoredNetwork);
            }
        }
        if (bundle.containsKey(KEY_FQDN)) {
            this.mFqdn = bundle.getString(KEY_FQDN);
        }
        if (bundle.containsKey(KEY_PROVIDER_FRIENDLY_NAME)) {
            this.mProviderFriendlyName = bundle.getString(KEY_PROVIDER_FRIENDLY_NAME);
        }
        if (bundle.containsKey(KEY_IS_CARRIER_AP)) {
            this.mIsCarrierAp = bundle.getBoolean(KEY_IS_CARRIER_AP);
        }
        if (bundle.containsKey(KEY_CARRIER_AP_EAP_TYPE)) {
            this.mCarrierApEapType = bundle.getInt(KEY_CARRIER_AP_EAP_TYPE);
        }
        if (bundle.containsKey(KEY_CARRIER_NAME)) {
            this.mCarrierName = bundle.getString(KEY_CARRIER_NAME);
        }
        update(this.mConfig, this.mInfo, this.mNetworkInfo);
        updateKey();
        updateBestRssiInfo();
        updateWifiGeneration();
    }

    public AccessPoint(Context context, WifiConfiguration wifiConfiguration) {
        this.mLock = new Object();
        this.mScanResults = new ArraySet<>();
        this.mExtraScanResults = new ArraySet<>();
        this.mScoredNetworkCache = new HashMap();
        this.networkId = -1;
        this.pskType = 0;
        this.mEapType = 0;
        this.mRssi = Integer.MIN_VALUE;
        this.mWifiGeneration = 0;
        this.mTwtSupport = false;
        this.mVhtMax8SpatialStreamsSupport = false;
        this.mSpeed = 0;
        this.mIsScoredNetworkMetered = false;
        this.mIsRoaming = false;
        this.mIsCarrierAp = false;
        this.mOsuProvisioningComplete = false;
        this.mCarrierApEapType = -1;
        this.mCarrierName = null;
        this.mContext = context;
        loadConfig(wifiConfiguration);
        updateKey();
    }

    public AccessPoint(Context context, PasspointConfiguration passpointConfiguration) {
        this.mLock = new Object();
        this.mScanResults = new ArraySet<>();
        this.mExtraScanResults = new ArraySet<>();
        this.mScoredNetworkCache = new HashMap();
        this.networkId = -1;
        this.pskType = 0;
        this.mEapType = 0;
        this.mRssi = Integer.MIN_VALUE;
        this.mWifiGeneration = 0;
        this.mTwtSupport = false;
        this.mVhtMax8SpatialStreamsSupport = false;
        this.mSpeed = 0;
        this.mIsScoredNetworkMetered = false;
        this.mIsRoaming = false;
        this.mIsCarrierAp = false;
        this.mOsuProvisioningComplete = false;
        this.mCarrierApEapType = -1;
        this.mCarrierName = null;
        this.mContext = context;
        this.mFqdn = passpointConfiguration.getHomeSp().getFqdn();
        this.mProviderFriendlyName = passpointConfiguration.getHomeSp().getFriendlyName();
        updateKey();
    }

    public AccessPoint(@NonNull Context context, @NonNull WifiConfiguration wifiConfiguration, Collection<ScanResult> collection, Collection<ScanResult> collection2) {
        this.mLock = new Object();
        this.mScanResults = new ArraySet<>();
        this.mExtraScanResults = new ArraySet<>();
        this.mScoredNetworkCache = new HashMap();
        this.networkId = -1;
        this.pskType = 0;
        this.mEapType = 0;
        this.mRssi = Integer.MIN_VALUE;
        this.mWifiGeneration = 0;
        this.mTwtSupport = false;
        this.mVhtMax8SpatialStreamsSupport = false;
        this.mSpeed = 0;
        this.mIsScoredNetworkMetered = false;
        this.mIsRoaming = false;
        this.mIsCarrierAp = false;
        this.mOsuProvisioningComplete = false;
        this.mCarrierApEapType = -1;
        this.mCarrierName = null;
        this.mContext = context;
        this.networkId = wifiConfiguration.networkId;
        this.mConfig = wifiConfiguration;
        this.wapiPskType = wifiConfiguration.wapiPskType;
        this.mFqdn = wifiConfiguration.FQDN;
        setScanResultsPasspoint(collection, collection2);
        updateKey();
    }

    public AccessPoint(@NonNull Context context, @NonNull OsuProvider osuProvider, @NonNull Collection<ScanResult> collection) {
        this.mLock = new Object();
        this.mScanResults = new ArraySet<>();
        this.mExtraScanResults = new ArraySet<>();
        this.mScoredNetworkCache = new HashMap();
        this.networkId = -1;
        this.pskType = 0;
        this.mEapType = 0;
        this.mRssi = Integer.MIN_VALUE;
        this.mWifiGeneration = 0;
        this.mTwtSupport = false;
        this.mVhtMax8SpatialStreamsSupport = false;
        this.mSpeed = 0;
        this.mIsScoredNetworkMetered = false;
        this.mIsRoaming = false;
        this.mIsCarrierAp = false;
        this.mOsuProvisioningComplete = false;
        this.mCarrierApEapType = -1;
        this.mCarrierName = null;
        this.mContext = context;
        this.mOsuProvider = osuProvider;
        setScanResults(collection);
        updateKey();
    }

    AccessPoint(Context context, Collection<ScanResult> collection) {
        this.mLock = new Object();
        this.mScanResults = new ArraySet<>();
        this.mExtraScanResults = new ArraySet<>();
        this.mScoredNetworkCache = new HashMap();
        this.networkId = -1;
        this.pskType = 0;
        this.mEapType = 0;
        this.mRssi = Integer.MIN_VALUE;
        this.mWifiGeneration = 0;
        this.mTwtSupport = false;
        this.mVhtMax8SpatialStreamsSupport = false;
        this.mSpeed = 0;
        this.mIsScoredNetworkMetered = false;
        this.mIsRoaming = false;
        this.mIsCarrierAp = false;
        this.mOsuProvisioningComplete = false;
        this.mCarrierApEapType = -1;
        this.mCarrierName = null;
        this.mContext = context;
        setScanResults(collection);
        updateKey();
    }

    @VisibleForTesting
    void loadConfig(WifiConfiguration wifiConfiguration) {
        this.ssid = wifiConfiguration.SSID == null ? "" : removeDoubleQuotes(wifiConfiguration.SSID);
        this.bssid = wifiConfiguration.BSSID;
        this.security = getSecurity(wifiConfiguration);
        this.networkId = wifiConfiguration.networkId;
        this.mConfig = wifiConfiguration;
    }

    private void updateKey() {
        if (isPasspoint()) {
            this.mKey = getKey(this.mConfig);
            return;
        }
        if (isPasspointConfig()) {
            this.mKey = getKey(this.mFqdn);
        } else if (isOsuProvider()) {
            this.mKey = getKey(this.mOsuProvider);
        } else {
            this.mKey = getKey(getSsidStr(), getBssid(), getSecurity());
        }
    }

    @Override // java.lang.Comparable
    public int compareTo(@NonNull AccessPoint accessPoint) {
        if (isActive() && !accessPoint.isActive()) {
            return -1;
        }
        if (!isActive() && accessPoint.isActive()) {
            return 1;
        }
        if (isReachable() && !accessPoint.isReachable()) {
            return -1;
        }
        if (!isReachable() && accessPoint.isReachable()) {
            return 1;
        }
        if (isSaved() && !accessPoint.isSaved()) {
            return -1;
        }
        if (!isSaved() && accessPoint.isSaved()) {
            return 1;
        }
        if (getSpeed() != accessPoint.getSpeed()) {
            return accessPoint.getSpeed() - getSpeed();
        }
        int iCalculateSignalLevel = WifiManager.calculateSignalLevel(accessPoint.mRssi, 5) - WifiManager.calculateSignalLevel(this.mRssi, 5);
        if (iCalculateSignalLevel != 0) {
            return iCalculateSignalLevel;
        }
        int iCompareToIgnoreCase = getTitle().compareToIgnoreCase(accessPoint.getTitle());
        return iCompareToIgnoreCase != 0 ? iCompareToIgnoreCase : getSsidStr().compareTo(accessPoint.getSsidStr());
    }

    public boolean equals(Object obj) {
        return (obj instanceof AccessPoint) && compareTo((AccessPoint) obj) == 0;
    }

    public int hashCode() {
        WifiInfo wifiInfo = this.mInfo;
        return (wifiInfo != null ? 0 + (wifiInfo.hashCode() * 13) : 0) + (this.mRssi * 19) + (this.networkId * 23) + (this.ssid.hashCode() * 29);
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("AccessPoint(");
        sb.append(this.ssid);
        if (this.bssid != null) {
            sb.append(":");
            sb.append(this.bssid);
        }
        if (isSaved()) {
            sb.append(',');
            sb.append("saved");
        }
        if (isActive()) {
            sb.append(',');
            sb.append(SmartlockMediator.FUNCTION_STATUS_ACTIVE);
        }
        if (isEphemeral()) {
            sb.append(',');
            sb.append("ephemeral");
        }
        if (isConnectable()) {
            sb.append(',');
            sb.append("connectable");
        }
        int i = this.security;
        if (i != 0 && i != 4) {
            sb.append(',');
            sb.append(securityToString(this.security, this.pskType));
        }
        sb.append(",level=");
        sb.append(getLevel());
        if (this.mSpeed != 0) {
            sb.append(",speed=");
            sb.append(this.mSpeed);
        }
        sb.append(",metered=");
        sb.append(isMetered());
        if (isVerboseLoggingEnabled()) {
            sb.append(",rssi=");
            sb.append(this.mRssi);
            synchronized (this.mLock) {
                sb.append(",scan cache size=");
                sb.append(this.mScanResults.size() + this.mExtraScanResults.size());
            }
        }
        sb.append(')');
        return sb.toString();
    }

    boolean update(WifiNetworkScoreCache wifiNetworkScoreCache, boolean z, long j) {
        return updateMetered(wifiNetworkScoreCache) || (z ? updateScores(wifiNetworkScoreCache, j) : false);
    }

    private boolean updateScores(WifiNetworkScoreCache wifiNetworkScoreCache, long j) {
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        synchronized (this.mLock) {
            for (ScanResult scanResult : this.mScanResults) {
                ScoredNetwork scoredNetwork = wifiNetworkScoreCache.getScoredNetwork(scanResult);
                if (scoredNetwork != null) {
                    TimestampedScoredNetwork timestampedScoredNetwork = this.mScoredNetworkCache.get(scanResult.BSSID);
                    if (timestampedScoredNetwork == null) {
                        this.mScoredNetworkCache.put(scanResult.BSSID, new TimestampedScoredNetwork(scoredNetwork, jElapsedRealtime));
                    } else {
                        timestampedScoredNetwork.update(scoredNetwork, jElapsedRealtime);
                    }
                }
            }
        }
        final long j2 = jElapsedRealtime - j;
        final Iterator<TimestampedScoredNetwork> it = this.mScoredNetworkCache.values().iterator();
        it.forEachRemaining(new Consumer() { // from class: com.android.settingslib.wifi.-$$Lambda$AccessPoint$OIXfUc7y1PqI_zmQ3STe_086YzY
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                AccessPoint.lambda$updateScores$0(j2, it, (TimestampedScoredNetwork) obj);
            }
        });
        return updateSpeed();
    }

    static /* synthetic */ void lambda$updateScores$0(long j, Iterator it, TimestampedScoredNetwork timestampedScoredNetwork) {
        if (timestampedScoredNetwork.getUpdatedTimestampMillis() < j) {
            it.remove();
        }
    }

    private boolean updateSpeed() {
        int i = this.mSpeed;
        this.mSpeed = generateAverageSpeedForSsid();
        boolean z = i != this.mSpeed;
        if (isVerboseLoggingEnabled() && z) {
            Log.i(TAG, String.format("%s: Set speed to %d", this.ssid, Integer.valueOf(this.mSpeed)));
        }
        return z;
    }

    private int generateAverageSpeedForSsid() {
        if (this.mScoredNetworkCache.isEmpty()) {
            return 0;
        }
        if (Log.isLoggable(TAG, 3)) {
            Log.d(TAG, String.format("Generating fallbackspeed for %s using cache: %s", getSsidStr(), this.mScoredNetworkCache));
        }
        Iterator<TimestampedScoredNetwork> it = this.mScoredNetworkCache.values().iterator();
        int i = 0;
        int i2 = 0;
        while (it.hasNext()) {
            int iCalculateBadge = it.next().getScore().calculateBadge(this.mRssi);
            if (iCalculateBadge != 0) {
                i++;
                i2 += iCalculateBadge;
            }
        }
        int i3 = i == 0 ? 0 : i2 / i;
        if (isVerboseLoggingEnabled()) {
            Log.i(TAG, String.format("%s generated fallback speed is: %d", getSsidStr(), Integer.valueOf(i3)));
        }
        return roundToClosestSpeedEnum(i3);
    }

    private boolean updateMetered(WifiNetworkScoreCache wifiNetworkScoreCache) {
        WifiInfo wifiInfo;
        boolean z = this.mIsScoredNetworkMetered;
        this.mIsScoredNetworkMetered = false;
        if (isActive() && (wifiInfo = this.mInfo) != null) {
            ScoredNetwork scoredNetwork = wifiNetworkScoreCache.getScoredNetwork(NetworkKey.createFromWifiInfo(wifiInfo));
            if (scoredNetwork != null) {
                this.mIsScoredNetworkMetered = scoredNetwork.meteredHint | this.mIsScoredNetworkMetered;
            }
        } else {
            synchronized (this.mLock) {
                Iterator<ScanResult> it = this.mScanResults.iterator();
                while (it.hasNext()) {
                    ScoredNetwork scoredNetwork2 = wifiNetworkScoreCache.getScoredNetwork(it.next());
                    if (scoredNetwork2 != null) {
                        this.mIsScoredNetworkMetered = scoredNetwork2.meteredHint | this.mIsScoredNetworkMetered;
                    }
                }
            }
        }
        return z == this.mIsScoredNetworkMetered;
    }

    public static String getKey(ScanResult scanResult) {
        return getKey(scanResult.SSID, scanResult.BSSID, getSecurity(scanResult));
    }

    public static String getKey(WifiConfiguration wifiConfiguration) {
        if (wifiConfiguration.isPasspoint()) {
            return getKey(wifiConfiguration.FQDN);
        }
        return getKey(removeDoubleQuotes(wifiConfiguration.SSID), wifiConfiguration.BSSID, getSecurity(wifiConfiguration));
    }

    public static String getKey(String str) {
        return KEY_PREFIX_FQDN + str;
    }

    public static String getKey(OsuProvider osuProvider) {
        return KEY_PREFIX_OSU + osuProvider.getFriendlyName() + ',' + osuProvider.getServerUri();
    }

    private static String getKey(String str, String str2, int i) {
        StringBuilder sb = new StringBuilder();
        sb.append(KEY_PREFIX_AP);
        if (TextUtils.isEmpty(str)) {
            sb.append(str2);
        } else {
            sb.append(str);
        }
        sb.append(',');
        sb.append(i);
        return sb.toString();
    }

    public String getKey() {
        return this.mKey;
    }

    public boolean matches(AccessPoint accessPoint) {
        return getKey().equals(accessPoint.getKey());
    }

    public boolean matches(WifiConfiguration wifiConfiguration) {
        WifiConfiguration wifiConfiguration2;
        if (wifiConfiguration.isPasspoint()) {
            return isPasspoint() && wifiConfiguration.FQDN.equals(this.mConfig.FQDN);
        }
        if (!this.ssid.equals(removeDoubleQuotes(wifiConfiguration.SSID)) || ((wifiConfiguration2 = this.mConfig) != null && wifiConfiguration2.shared != wifiConfiguration.shared)) {
            return false;
        }
        int security = getSecurity(wifiConfiguration);
        WifiManager wifiManager = getWifiManager();
        int i = this.security;
        if (i == 7) {
            if (security != 2) {
                return wifiManager.isWpa3SaeSupported() && security == 5;
            }
            return true;
        }
        if (i != 8) {
            return i == security;
        }
        if (security != 0) {
            return wifiManager.isEnhancedOpenSupported() && security == 4;
        }
        return true;
    }

    public WifiConfiguration getConfig() {
        return this.mConfig;
    }

    public String getPasspointFqdn() {
        return this.mFqdn;
    }

    public void clearConfig() {
        this.mConfig = null;
        this.networkId = -1;
    }

    public boolean isFils256Supported() {
        String capabilities;
        try {
            capabilities = IWifiManager.Stub.asInterface(ServiceManager.getService("wifi")).getCapabilities("key_mgmt");
        } catch (RemoteException e) {
            Log.w(TAG, "Remote Exception", e);
            capabilities = "";
        }
        if (!capabilities.contains("FILS-SHA256")) {
            return false;
        }
        Iterator<ScanResult> it = this.mScanResults.iterator();
        while (it.hasNext()) {
            if (it.next().capabilities.contains("FILS-SHA256")) {
                return true;
            }
        }
        return false;
    }

    public boolean isSuiteBSupported() {
        String capabilities;
        try {
            capabilities = IWifiManager.Stub.asInterface(ServiceManager.getService("wifi")).getCapabilities("key_mgmt");
        } catch (RemoteException e) {
            Log.w(TAG, "Remote Exception", e);
            capabilities = "";
        }
        if (!capabilities.contains("WPA-EAP-SUITE-B-192")) {
            return false;
        }
        Iterator<ScanResult> it = this.mScanResults.iterator();
        while (it.hasNext()) {
            if (it.next().capabilities.contains("EAP_SUITE_B_192")) {
                return true;
            }
        }
        return false;
    }

    public boolean isFils384Supported() {
        String capabilities;
        try {
            capabilities = IWifiManager.Stub.asInterface(ServiceManager.getService("wifi")).getCapabilities("key_mgmt");
        } catch (RemoteException e) {
            Log.w(TAG, "Remote Exception", e);
            capabilities = "";
        }
        if (!capabilities.contains("FILS-SHA384")) {
            return false;
        }
        Iterator<ScanResult> it = this.mScanResults.iterator();
        while (it.hasNext()) {
            if (it.next().capabilities.contains("FILS-SHA384")) {
                return true;
            }
        }
        return false;
    }

    public WifiInfo getInfo() {
        return this.mInfo;
    }

    public int getLevel() {
        return WifiManager.calculateSignalLevel(this.mRssi, 5);
    }

    public int getRssi() {
        return this.mRssi;
    }

    public Set<ScanResult> getScanResults() {
        ArraySet arraySet = new ArraySet();
        synchronized (this.mLock) {
            arraySet.addAll((Collection) this.mScanResults);
            arraySet.addAll((Collection) this.mExtraScanResults);
        }
        return arraySet;
    }

    public Map<String, TimestampedScoredNetwork> getScoredNetworkCache() {
        return this.mScoredNetworkCache;
    }

    private void updateBestRssiInfo() {
        ScanResult scanResult;
        int i;
        int i2;
        if (isActive()) {
            return;
        }
        synchronized (this.mLock) {
            scanResult = null;
            i = Integer.MIN_VALUE;
            for (ScanResult scanResult2 : this.mScanResults) {
                if (scanResult2.level > i) {
                    i = scanResult2.level;
                    scanResult = scanResult2;
                }
            }
        }
        if (i != Integer.MIN_VALUE && (i2 = this.mRssi) != Integer.MIN_VALUE) {
            this.mRssi = (i2 + i) / 2;
        } else {
            this.mRssi = i;
        }
        if (scanResult != null) {
            this.ssid = scanResult.SSID;
            this.bssid = scanResult.BSSID;
            this.security = getSecurity(scanResult);
            int i3 = this.security;
            if (i3 == 2 || i3 == 5 || i3 == 7) {
                this.pskType = getPskType(scanResult);
            }
            if (this.security == 3) {
                this.mEapType = getEapType(scanResult);
            }
            this.mIsCarrierAp = scanResult.isCarrierAp;
            this.mCarrierApEapType = scanResult.carrierApEapType;
            this.mCarrierName = scanResult.carrierName;
        }
        if (isPasspoint()) {
            this.mConfig.SSID = convertToQuotedString(this.ssid);
        }
    }

    private int getMaxCapability(ScanResult scanResult) {
        if (isVerboseLoggingEnabled()) {
            Log.i(TAG, "SSID: " + scanResult.SSID + ", bssid: " + scanResult.BSSID + ", capabilities: " + scanResult.capabilities);
        }
        if (scanResult.capabilities.contains("WFA-HE")) {
            return 3;
        }
        if (scanResult.capabilities.contains("WFA-VHT")) {
            return 2;
        }
        return scanResult.capabilities.contains("WFA-HT") ? 1 : 0;
    }

    private void updateWifiGeneration() {
        if (isActive()) {
            return;
        }
        int i = Integer.MAX_VALUE;
        this.mTwtSupport = false;
        this.mVhtMax8SpatialStreamsSupport = false;
        Iterator<ScanResult> it = this.mScanResults.iterator();
        while (it.hasNext()) {
            int maxCapability = getMaxCapability(it.next());
            if (maxCapability < i) {
                i = maxCapability;
            }
        }
        if (i == 1) {
            this.mWifiGeneration = 4;
            return;
        }
        if (i == 2) {
            this.mWifiGeneration = 5;
        } else if (i == 3) {
            this.mWifiGeneration = 6;
        } else {
            this.mWifiGeneration = 0;
        }
    }

    public int getWifiGeneration() {
        return this.mWifiGeneration;
    }

    public boolean isTwtSupported() {
        return this.mTwtSupport;
    }

    public boolean isVhtMax8SpatialStreamsSupported() {
        return this.mVhtMax8SpatialStreamsSupport;
    }

    public boolean isMetered() {
        return this.mIsScoredNetworkMetered || WifiConfiguration.isMetered(this.mConfig, this.mInfo);
    }

    public NetworkInfo getNetworkInfo() {
        return this.mNetworkInfo;
    }

    public int getSecurity() {
        return this.security;
    }

    public String getSecurityString(boolean z) {
        Context context = this.mContext;
        if (isPasspoint() || isPasspointConfig()) {
            if (z) {
                return context.getString(R.string.wifi_security_short_eap);
            }
            return context.getString(R.string.wifi_security_eap);
        }
        switch (this.security) {
            case 1:
                if (z) {
                    return context.getString(R.string.wifi_security_short_wep);
                }
                return context.getString(R.string.wifi_security_wep);
            case 2:
                int i = this.pskType;
                if (i == 1) {
                    if (z) {
                        return context.getString(R.string.wifi_security_short_wpa);
                    }
                    return context.getString(R.string.wifi_security_wpa);
                }
                if (i == 2) {
                    if (z) {
                        return context.getString(R.string.wifi_security_short_wpa2);
                    }
                    return context.getString(R.string.wifi_security_wpa2);
                }
                if (i != 3) {
                    if (z) {
                        return context.getString(R.string.wifi_security_short_psk_generic);
                    }
                    return context.getString(R.string.wifi_security_psk_generic);
                }
                if (z) {
                    return context.getString(R.string.wifi_security_short_wpa_wpa2);
                }
                return context.getString(R.string.wifi_security_wpa_wpa2);
            case 3:
                int i2 = this.mEapType;
                if (i2 == 1) {
                    if (z) {
                        return context.getString(R.string.wifi_security_short_eap_wpa);
                    }
                    return context.getString(R.string.wifi_security_eap_wpa);
                }
                if (i2 != 2) {
                    if (z) {
                        return context.getString(R.string.wifi_security_short_eap);
                    }
                    return context.getString(R.string.wifi_security_eap);
                }
                if (z) {
                    return context.getString(R.string.wifi_security_short_eap_wpa2_wpa3);
                }
                return context.getString(R.string.wifi_security_eap_wpa2_wpa3);
            case 4:
                if (z) {
                    return context.getString(R.string.wifi_security_short_owe);
                }
                return context.getString(R.string.wifi_security_owe);
            case 5:
            case 7:
                if (this.pskType == 4) {
                    if (z) {
                        return context.getString(R.string.wifi_security_short_psk_sae);
                    }
                    return context.getString(R.string.wifi_security_psk_sae);
                }
                if (z) {
                    return context.getString(R.string.wifi_security_short_sae);
                }
                return context.getString(R.string.wifi_security_sae);
            case 6:
                if (z) {
                    return context.getString(R.string.wifi_security_short_eap_suiteb);
                }
                return context.getString(R.string.wifi_security_eap_suiteb);
            case 8:
                WifiConfiguration wifiConfiguration = this.mConfig;
                if (wifiConfiguration == null || getSecurity(wifiConfiguration) != 4) {
                    return z ? "" : context.getString(R.string.wifi_security_none);
                }
                if (z) {
                    return context.getString(R.string.wifi_security_short_owe);
                }
                return context.getString(R.string.wifi_security_owe);
            case 9:
                if (z) {
                    return context.getString(R.string.wifi_security_short_dpp);
                }
                return context.getString(R.string.wifi_security_dpp);
            case 10:
                return context.getString(R.string.wifi_security_wapi_psk);
            case 11:
                return context.getString(R.string.wifi_security_wapi_cert);
            default:
                return z ? "" : context.getString(R.string.wifi_security_none);
        }
    }

    public String getSsidStr() {
        return this.ssid;
    }

    public String getBssid() {
        return this.bssid;
    }

    public CharSequence getSsid() {
        return this.ssid;
    }

    @Deprecated
    public String getConfigName() {
        WifiConfiguration wifiConfiguration = this.mConfig;
        if (wifiConfiguration != null && wifiConfiguration.isPasspoint()) {
            return this.mConfig.providerFriendlyName;
        }
        if (this.mFqdn != null) {
            return this.mProviderFriendlyName;
        }
        return this.ssid;
    }

    public NetworkInfo.DetailedState getDetailedState() {
        NetworkInfo networkInfo = this.mNetworkInfo;
        if (networkInfo != null) {
            return networkInfo.getDetailedState();
        }
        Log.w(TAG, "NetworkInfo is null, cannot return detailed state");
        return null;
    }

    public boolean isCarrierAp() {
        return this.mIsCarrierAp;
    }

    public int getCarrierApEapType() {
        return this.mCarrierApEapType;
    }

    public String getCarrierName() {
        return this.mCarrierName;
    }

    public String getSavedNetworkSummary() {
        WifiConfiguration wifiConfiguration = this.mConfig;
        if (wifiConfiguration == null) {
            return "";
        }
        PackageManager packageManager = this.mContext.getPackageManager();
        String nameForUid = packageManager.getNameForUid(1000);
        int userId = UserHandle.getUserId(wifiConfiguration.creatorUid);
        ApplicationInfo applicationInfo = null;
        if (wifiConfiguration.creatorName != null && wifiConfiguration.creatorName.equals(nameForUid)) {
            applicationInfo = this.mContext.getApplicationInfo();
        } else {
            try {
                applicationInfo = AppGlobals.getPackageManager().getApplicationInfo(wifiConfiguration.creatorName, 0, userId);
            } catch (RemoteException unused) {
            }
        }
        return (applicationInfo == null || applicationInfo.packageName.equals(this.mContext.getString(R.string.settings_package)) || applicationInfo.packageName.equals(this.mContext.getString(R.string.certinstaller_package))) ? "" : this.mContext.getString(R.string.saved_network, applicationInfo.loadLabel(packageManager));
    }

    public String getTitle() {
        if (isPasspoint()) {
            return this.mConfig.providerFriendlyName;
        }
        if (isPasspointConfig()) {
            return this.mProviderFriendlyName;
        }
        if (isOsuProvider()) {
            return this.mOsuProvider.getFriendlyName();
        }
        return getSsidStr();
    }

    public String getSummary() {
        return getSettingsSummary();
    }

    public String getSettingsSummary() {
        return getSettingsSummary(false);
    }

    public String getSettingsSummary(boolean z) {
        StringBuilder sb = new StringBuilder();
        if (isOsuProvider()) {
            if (this.mOsuProvisioningComplete) {
                sb.append(this.mContext.getString(R.string.osu_sign_up_complete));
            } else {
                String str = this.mOsuFailure;
                if (str != null) {
                    sb.append(str);
                } else {
                    String str2 = this.mOsuStatus;
                    if (str2 != null) {
                        sb.append(str2);
                    } else {
                        sb.append(this.mContext.getString(R.string.tap_to_sign_up));
                    }
                }
            }
        } else if (isActive()) {
            if (getDetailedState() == NetworkInfo.DetailedState.CONNECTED && this.mIsCarrierAp) {
                sb.append(String.format(this.mContext.getString(R.string.connected_via_carrier), this.mCarrierName));
            } else {
                Context context = this.mContext;
                NetworkInfo.DetailedState detailedState = getDetailedState();
                WifiInfo wifiInfo = this.mInfo;
                boolean z2 = wifiInfo != null && wifiInfo.isEphemeral();
                WifiInfo wifiInfo2 = this.mInfo;
                sb.append(getSummary(context, null, detailedState, z2, wifiInfo2 != null ? wifiInfo2.getNetworkSuggestionOrSpecifierPackageName() : null));
            }
        } else {
            WifiConfiguration wifiConfiguration = this.mConfig;
            if (wifiConfiguration != null && wifiConfiguration.hasNoInternetAccess()) {
                sb.append(this.mContext.getString(this.mConfig.getNetworkSelectionStatus().isNetworkPermanentlyDisabled() ? R.string.wifi_no_internet_no_reconnect : R.string.wifi_no_internet));
            } else {
                WifiConfiguration wifiConfiguration2 = this.mConfig;
                if (wifiConfiguration2 != null && !wifiConfiguration2.getNetworkSelectionStatus().isNetworkEnabled()) {
                    int networkSelectionDisableReason = this.mConfig.getNetworkSelectionStatus().getNetworkSelectionDisableReason();
                    if (networkSelectionDisableReason == 2) {
                        sb.append(this.mContext.getString(R.string.wifi_disabled_generic));
                    } else if (networkSelectionDisableReason == 3) {
                        sb.append(this.mContext.getString(R.string.wifi_disabled_password_failure));
                    } else if (networkSelectionDisableReason == 4 || networkSelectionDisableReason == 5) {
                        sb.append(this.mContext.getString(R.string.wifi_disabled_network_failure));
                    } else if (networkSelectionDisableReason == 13) {
                        sb.append(this.mContext.getString(R.string.wifi_check_password_try_again));
                    }
                } else {
                    WifiConfiguration wifiConfiguration3 = this.mConfig;
                    if (wifiConfiguration3 != null && wifiConfiguration3.getNetworkSelectionStatus().isNotRecommended()) {
                        sb.append(this.mContext.getString(R.string.wifi_disabled_by_recommendation_provider));
                    } else if (this.mIsCarrierAp) {
                        sb.append(String.format(this.mContext.getString(R.string.available_via_carrier), this.mCarrierName));
                    } else if (!isReachable()) {
                        sb.append(this.mContext.getString(R.string.wifi_not_in_range));
                    } else {
                        WifiConfiguration wifiConfiguration4 = this.mConfig;
                        if (wifiConfiguration4 != null) {
                            if (wifiConfiguration4.recentFailure.getAssociationStatus() == 17) {
                                sb.append(this.mContext.getString(R.string.wifi_ap_unable_to_handle_new_sta));
                            } else if (z) {
                                sb.append(this.mContext.getString(R.string.wifi_disconnected));
                            } else {
                                sb.append(this.mContext.getString(R.string.wifi_remembered));
                            }
                        }
                    }
                }
            }
        }
        if (isVerboseLoggingEnabled()) {
            sb.append(WifiUtils.buildLoggingSummary(this, this.mConfig));
        }
        WifiConfiguration wifiConfiguration5 = this.mConfig;
        if (wifiConfiguration5 != null && (WifiUtils.isMeteredOverridden(wifiConfiguration5) || this.mConfig.meteredHint)) {
            return this.mContext.getResources().getString(R.string.preference_summary_default_combination, WifiUtils.getMeteredLabel(this.mContext, this.mConfig), sb.toString());
        }
        if (getSpeedLabel() != null && sb.length() != 0) {
            return this.mContext.getResources().getString(R.string.preference_summary_default_combination, getSpeedLabel(), sb.toString());
        }
        if (getSpeedLabel() != null) {
            return getSpeedLabel();
        }
        return sb.toString();
    }

    public boolean isActive() {
        NetworkInfo networkInfo = this.mNetworkInfo;
        return (networkInfo == null || (this.networkId == -1 && networkInfo.getState() == NetworkInfo.State.DISCONNECTED)) ? false : true;
    }

    public boolean isConnectable() {
        return getLevel() != -1 && getDetailedState() == null;
    }

    public boolean isEphemeral() {
        NetworkInfo networkInfo;
        WifiInfo wifiInfo = this.mInfo;
        return (wifiInfo == null || !wifiInfo.isEphemeral() || (networkInfo = this.mNetworkInfo) == null || networkInfo.getState() == NetworkInfo.State.DISCONNECTED) ? false : true;
    }

    public boolean isPasspoint() {
        WifiConfiguration wifiConfiguration = this.mConfig;
        return wifiConfiguration != null && wifiConfiguration.isPasspoint();
    }

    public boolean isPasspointConfig() {
        return this.mFqdn != null && this.mConfig == null;
    }

    public boolean isOsuProvider() {
        return this.mOsuProvider != null;
    }

    public void startOsuProvisioning(WifiManager.ActionListener actionListener) {
        this.mConnectListener = actionListener;
        getWifiManager().startSubscriptionProvisioning(this.mOsuProvider, this.mContext.getMainExecutor(), new AccessPointProvisioningCallback());
    }

    private boolean isInfoForThisAccessPoint(WifiConfiguration wifiConfiguration, WifiInfo wifiInfo) {
        if (wifiInfo.isOsuAp() || this.mOsuStatus != null) {
            return wifiInfo.isOsuAp() && this.mOsuStatus != null;
        }
        if (wifiInfo.isPasspointAp() || isPasspoint()) {
            return wifiInfo.isPasspointAp() && isPasspoint() && TextUtils.equals(wifiInfo.getPasspointFqdn(), this.mConfig.FQDN);
        }
        int i = this.networkId;
        if (i != -1) {
            return i == wifiInfo.getNetworkId();
        }
        if (wifiConfiguration != null) {
            return isKeyEqual(getKey(wifiConfiguration));
        }
        return TextUtils.equals(removeDoubleQuotes(wifiInfo.getSSID()), this.ssid);
    }

    public boolean isSaved() {
        return this.mConfig != null;
    }

    public Object getTag() {
        return this.mTag;
    }

    public void setTag(Object obj) {
        this.mTag = obj;
    }

    public void generateOpenNetworkConfig() {
        int i = this.security;
        if (i != 0 && i != 4 && i != 8) {
            throw new IllegalStateException();
        }
        if (this.mConfig != null) {
            return;
        }
        this.mConfig = new WifiConfiguration();
        this.mConfig.SSID = convertToQuotedString(this.ssid);
        if (this.security == 0 || !getWifiManager().isEasyConnectSupported()) {
            this.mConfig.allowedKeyManagement.set(0);
        } else {
            this.mConfig.allowedKeyManagement.set(9);
            this.mConfig.requirePMF = true;
        }
    }

    public void saveWifiState(Bundle bundle) {
        if (this.ssid != null) {
            bundle.putString(KEY_SSID, getSsidStr());
        }
        bundle.putInt(KEY_SECURITY, this.security);
        bundle.putInt(KEY_SPEED, this.mSpeed);
        bundle.putInt(KEY_PSKTYPE, this.pskType);
        bundle.putInt(KEY_EAPTYPE, this.mEapType);
        WifiConfiguration wifiConfiguration = this.mConfig;
        if (wifiConfiguration != null) {
            bundle.putParcelable(KEY_CONFIG, wifiConfiguration);
        }
        bundle.putParcelable(KEY_WIFIINFO, this.mInfo);
        synchronized (this.mLock) {
            bundle.putParcelableArray(KEY_SCANRESULTS, (Parcelable[]) this.mScanResults.toArray(new Parcelable[this.mScanResults.size() + this.mExtraScanResults.size()]));
        }
        bundle.putParcelableArrayList(KEY_SCOREDNETWORKCACHE, new ArrayList<>(this.mScoredNetworkCache.values()));
        NetworkInfo networkInfo = this.mNetworkInfo;
        if (networkInfo != null) {
            bundle.putParcelable(KEY_NETWORKINFO, networkInfo);
        }
        String str = this.mFqdn;
        if (str != null) {
            bundle.putString(KEY_FQDN, str);
        }
        String str2 = this.mProviderFriendlyName;
        if (str2 != null) {
            bundle.putString(KEY_PROVIDER_FRIENDLY_NAME, str2);
        }
        bundle.putBoolean(KEY_IS_CARRIER_AP, this.mIsCarrierAp);
        bundle.putInt(KEY_CARRIER_AP_EAP_TYPE, this.mCarrierApEapType);
        bundle.putString(KEY_CARRIER_NAME, this.mCarrierName);
    }

    public void setListener(AccessPointListener accessPointListener) {
        this.mAccessPointListener = accessPointListener;
    }

    private boolean isKeyEqual(String str) {
        if (this.mKey == null) {
            return false;
        }
        if ((str.endsWith(sPskSuffix) || str.endsWith(sSaeSuffix)) && this.mKey.endsWith(sPskSaeSuffix)) {
            String str2 = this.mKey;
            return TextUtils.equals(str2.substring(0, str2.lastIndexOf(44)), str.substring(0, str.lastIndexOf(44)));
        }
        if ((str.endsWith(sOpenSuffix) || str.endsWith(sOweSuffix)) && this.mKey.endsWith(sOweTransSuffix)) {
            String str3 = this.mKey;
            return TextUtils.equals(str3.substring(0, str3.lastIndexOf(44)), str.substring(0, str.lastIndexOf(44)));
        }
        return this.mKey.equals(str);
    }

    void setScanResults(Collection<ScanResult> collection) {
        if (CollectionUtils.isEmpty(collection)) {
            Log.d(TAG, "Cannot set scan results to empty list");
            return;
        }
        if (this.mKey != null && !isPasspoint() && !isOsuProvider()) {
            for (ScanResult scanResult : collection) {
                String key = getKey(scanResult);
                if (!isKeyEqual(key)) {
                    Log.d(TAG, String.format("ScanResult %s\nkey of %s did not match current AP key %s", scanResult, key, this.mKey));
                    return;
                }
            }
        }
        int level = getLevel();
        synchronized (this.mLock) {
            this.mScanResults.clear();
            this.mScanResults.addAll(collection);
        }
        updateBestRssiInfo();
        updateWifiGeneration();
        int level2 = getLevel();
        if (level2 > 0 && level2 != level) {
            updateSpeed();
            ThreadUtils.postOnMainThread(new Runnable() { // from class: com.android.settingslib.wifi.-$$Lambda$AccessPoint$MkkIS1nUbezHicDMmYnviyiBJyo
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$setScanResults$1$AccessPoint();
                }
            });
        }
        ThreadUtils.postOnMainThread(new Runnable() { // from class: com.android.settingslib.wifi.-$$Lambda$AccessPoint$0Yq14aFJZLjPMzFGAvglLaxsblI
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$setScanResults$2$AccessPoint();
            }
        });
    }

    public /* synthetic */ void lambda$setScanResults$1$AccessPoint() {
        AccessPointListener accessPointListener = this.mAccessPointListener;
        if (accessPointListener != null) {
            accessPointListener.onLevelChanged(this);
        }
    }

    public /* synthetic */ void lambda$setScanResults$2$AccessPoint() {
        AccessPointListener accessPointListener = this.mAccessPointListener;
        if (accessPointListener != null) {
            accessPointListener.onAccessPointChanged(this);
        }
    }

    void setScanResultsPasspoint(Collection<ScanResult> collection, Collection<ScanResult> collection2) {
        synchronized (this.mLock) {
            this.mExtraScanResults.clear();
            if (!CollectionUtils.isEmpty(collection)) {
                this.mIsRoaming = false;
                if (!CollectionUtils.isEmpty(collection2)) {
                    this.mExtraScanResults.addAll(collection2);
                }
                setScanResults(collection);
            } else if (!CollectionUtils.isEmpty(collection2)) {
                this.mIsRoaming = true;
                setScanResults(collection2);
            }
        }
    }

    public boolean update(WifiConfiguration wifiConfiguration, WifiInfo wifiInfo, NetworkInfo networkInfo) {
        int level = getLevel();
        boolean z = false;
        if (wifiInfo != null && isInfoForThisAccessPoint(wifiConfiguration, wifiInfo)) {
            z = this.mInfo == null;
            if (!isPasspoint() && this.mConfig != wifiConfiguration) {
                update(wifiConfiguration);
            }
            try {
                if ((!WifiUtils.isMtkHW(this.mContext) && this.mWifiGeneration != wifiInfo.getWifiGeneration()) || this.mTwtSupport != wifiInfo.isTwtSupported() || this.mVhtMax8SpatialStreamsSupport != wifiInfo.isVhtMax8SpatialStreamsSupported()) {
                    this.mWifiGeneration = wifiInfo.getWifiGeneration();
                    this.mTwtSupport = wifiInfo.isTwtSupported();
                    this.mVhtMax8SpatialStreamsSupport = wifiInfo.isVhtMax8SpatialStreamsSupported();
                    z = true;
                }
            } catch (Throwable unused) {
                Log.w(TAG, "update Throwable!");
            }
            if (this.mRssi != wifiInfo.getRssi() && wifiInfo.getRssi() != -127) {
                this.mRssi = wifiInfo.getRssi();
            } else {
                NetworkInfo networkInfo2 = this.mNetworkInfo;
                if (networkInfo2 != null && networkInfo != null && networkInfo2.getDetailedState() != networkInfo.getDetailedState()) {
                }
                this.mInfo = wifiInfo;
                this.mNetworkInfo = networkInfo;
            }
            z = true;
            this.mInfo = wifiInfo;
            this.mNetworkInfo = networkInfo;
        } else if (this.mInfo != null) {
            this.mInfo = null;
            this.mNetworkInfo = null;
            updateWifiGeneration();
            z = true;
        }
        if (z && this.mAccessPointListener != null) {
            ThreadUtils.postOnMainThread(new Runnable() { // from class: com.android.settingslib.wifi.-$$Lambda$AccessPoint$S7H59e_8IxpVPy0V68Oc2-zX-rg
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$update$3$AccessPoint();
                }
            });
            if (level != getLevel()) {
                ThreadUtils.postOnMainThread(new Runnable() { // from class: com.android.settingslib.wifi.-$$Lambda$AccessPoint$QW-1Uw0oxoaKqUtEtPO0oPvH5ng
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$update$4$AccessPoint();
                    }
                });
            }
        }
        return z;
    }

    public /* synthetic */ void lambda$update$3$AccessPoint() {
        AccessPointListener accessPointListener = this.mAccessPointListener;
        if (accessPointListener != null) {
            accessPointListener.onAccessPointChanged(this);
        }
    }

    public /* synthetic */ void lambda$update$4$AccessPoint() {
        AccessPointListener accessPointListener = this.mAccessPointListener;
        if (accessPointListener != null) {
            accessPointListener.onLevelChanged(this);
        }
    }

    void update(WifiConfiguration wifiConfiguration) {
        this.mConfig = wifiConfiguration;
        WifiConfiguration wifiConfiguration2 = this.mConfig;
        if (wifiConfiguration2 != null) {
            this.ssid = removeDoubleQuotes(wifiConfiguration2.SSID);
        }
        this.networkId = wifiConfiguration != null ? wifiConfiguration.networkId : -1;
        ThreadUtils.postOnMainThread(new Runnable() { // from class: com.android.settingslib.wifi.-$$Lambda$AccessPoint$QyP0aXhFuWtm7lmBu1IY3qbfmBA
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$update$5$AccessPoint();
            }
        });
    }

    public /* synthetic */ void lambda$update$5$AccessPoint() {
        AccessPointListener accessPointListener = this.mAccessPointListener;
        if (accessPointListener != null) {
            accessPointListener.onAccessPointChanged(this);
        }
    }

    @VisibleForTesting
    void setRssi(int i) {
        this.mRssi = i;
    }

    void setUnreachable() {
        setRssi(Integer.MIN_VALUE);
    }

    int getSpeed() {
        return this.mSpeed;
    }

    String getSpeedLabel() {
        return getSpeedLabel(this.mSpeed);
    }

    String getSpeedLabel(int i) {
        return getSpeedLabel(this.mContext, i);
    }

    private static String getSpeedLabel(Context context, int i) {
        if (i == 5) {
            return context.getString(R.string.speed_label_slow);
        }
        if (i == 10) {
            return context.getString(R.string.speed_label_okay);
        }
        if (i == 20) {
            return context.getString(R.string.speed_label_fast);
        }
        if (i != 30) {
            return null;
        }
        return context.getString(R.string.speed_label_very_fast);
    }

    public static String getSpeedLabel(Context context, ScoredNetwork scoredNetwork, int i) {
        return getSpeedLabel(context, roundToClosestSpeedEnum(scoredNetwork.calculateBadge(i)));
    }

    public boolean isReachable() {
        return this.mRssi != Integer.MIN_VALUE;
    }

    private static CharSequence getAppLabel(String str, PackageManager packageManager) {
        try {
            ApplicationInfo applicationInfoAsUser = packageManager.getApplicationInfoAsUser(str, 0, UserHandle.getUserId(-2));
            return applicationInfoAsUser != null ? applicationInfoAsUser.loadLabel(packageManager) : "";
        } catch (PackageManager.NameNotFoundException e) {
            Log.e(TAG, "Failed to get app info", e);
            return "";
        }
    }

    public static String getSummary(Context context, String str, NetworkInfo.DetailedState detailedState, boolean z, String str2) {
        if (detailedState == NetworkInfo.DetailedState.CONNECTED) {
            if (z && !TextUtils.isEmpty(str2)) {
                return context.getString(R.string.connected_via_app, getAppLabel(str2, context.getPackageManager()));
            }
            if (z) {
                NetworkScorerAppData activeScorer = ((NetworkScoreManager) context.getSystemService(NetworkScoreManager.class)).getActiveScorer();
                return (activeScorer == null || activeScorer.getRecommendationServiceLabel() == null) ? context.getString(R.string.connected_via_network_scorer_default) : String.format(context.getString(R.string.connected_via_network_scorer), activeScorer.getRecommendationServiceLabel());
            }
        }
        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService("connectivity");
        if (detailedState == NetworkInfo.DetailedState.CONNECTED) {
            NetworkCapabilities networkCapabilities = null;
            try {
                networkCapabilities = connectivityManager.getNetworkCapabilities(IWifiManager.Stub.asInterface(ServiceManager.getService("wifi")).getCurrentNetwork());
            } catch (RemoteException unused) {
            }
            if (networkCapabilities != null) {
                if (networkCapabilities.hasCapability(17)) {
                    return context.getString(context.getResources().getIdentifier("network_available_sign_in", "string", SystemMediaRouteProvider.PACKAGE_NAME));
                }
                if (networkCapabilities.hasCapability(24)) {
                    return context.getString(R.string.wifi_limited_connection);
                }
                if (!networkCapabilities.hasCapability(16)) {
                    return context.getString(R.string.wifi_connected_no_internet);
                }
            }
        }
        if (detailedState == null) {
            Log.w(TAG, "state is null, returning empty summary");
            return "";
        }
        String[] stringArray = context.getResources().getStringArray(str == null ? R.array.wifi_status : R.array.wifi_status_with_ssid);
        int iOrdinal = detailedState.ordinal();
        return (iOrdinal >= stringArray.length || stringArray[iOrdinal].length() == 0) ? "" : String.format(stringArray[iOrdinal], str);
    }

    public static String convertToQuotedString(String str) {
        return "\"" + str + "\"";
    }

    private static int getPskType(ScanResult scanResult) {
        boolean zContains = scanResult.capabilities.contains("WPA-PSK");
        boolean zContains2 = scanResult.capabilities.contains("RSN-PSK");
        boolean z = scanResult.capabilities.contains("PSK") && scanResult.capabilities.contains("SAE");
        boolean zContains3 = scanResult.capabilities.contains("RSN-SAE");
        if (z) {
            return 4;
        }
        if (zContains2 && zContains) {
            return 3;
        }
        if (zContains2) {
            return 2;
        }
        if (zContains) {
            return 1;
        }
        if (!zContains3) {
            Log.w(TAG, "Received abnormal flag string: " + scanResult.capabilities);
        }
        return 0;
    }

    private static int getEapType(ScanResult scanResult) {
        if (scanResult.capabilities.contains("RSN-EAP")) {
            return 2;
        }
        return scanResult.capabilities.contains("WPA-EAP") ? 1 : 0;
    }

    private static int getSecurity(ScanResult scanResult) {
        if (scanResult.capabilities.contains("DPP")) {
            return 9;
        }
        if (scanResult.capabilities.contains("WEP")) {
            return 1;
        }
        if (scanResult.capabilities.contains("PSK") && scanResult.capabilities.contains("SAE")) {
            return 7;
        }
        if (scanResult.capabilities.contains("SAE")) {
            return 5;
        }
        if (scanResult.capabilities.contains("PSK")) {
            return 2;
        }
        if (scanResult.capabilities.contains("EAP_SUITE_B_192")) {
            return 6;
        }
        if (scanResult.capabilities.contains("EAP")) {
            return 3;
        }
        if (scanResult.capabilities.contains("WAPI-KEY")) {
            return 10;
        }
        if (scanResult.capabilities.contains("WAPI-CERT")) {
            return 11;
        }
        if (scanResult.capabilities.contains("OWE_TRANSITION")) {
            return 8;
        }
        return scanResult.capabilities.contains("OWE") ? 4 : 0;
    }

    static int getSecurity(WifiConfiguration wifiConfiguration) {
        if (wifiConfiguration.allowedKeyManagement.get(8)) {
            return 5;
        }
        if (wifiConfiguration.allowedKeyManagement.get(1)) {
            return 2;
        }
        if (wifiConfiguration.allowedKeyManagement.get(10)) {
            return 6;
        }
        if (wifiConfiguration.allowedKeyManagement.get(2) || wifiConfiguration.allowedKeyManagement.get(3)) {
            return 3;
        }
        if (wifiConfiguration.allowedKeyManagement.get(15)) {
            return 9;
        }
        if (wifiConfiguration.allowedKeyManagement.get(9)) {
            return 4;
        }
        if (wifiConfiguration.allowedKeyManagement.get(190)) {
            return 10;
        }
        if (wifiConfiguration.allowedKeyManagement.get(191)) {
            return 11;
        }
        return wifiConfiguration.wepKeys[0] != null ? 1 : 0;
    }

    static String removeDoubleQuotes(String str) {
        if (TextUtils.isEmpty(str)) {
            return "";
        }
        int length = str.length();
        if (length <= 1 || str.charAt(0) != '\"') {
            return str;
        }
        int i = length - 1;
        return str.charAt(i) == '\"' ? str.substring(1, i) : str;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public WifiManager getWifiManager() {
        if (this.mWifiManager == null) {
            this.mWifiManager = (WifiManager) this.mContext.getSystemService("wifi");
        }
        return this.mWifiManager;
    }

    private static boolean isVerboseLoggingEnabled() {
        return WifiTracker.sVerboseLogging || Log.isLoggable(TAG, 2);
    }

    @VisibleForTesting
    class AccessPointProvisioningCallback extends ProvisioningCallback {
        AccessPointProvisioningCallback() {
        }

        public void onProvisioningFailure(int i) {
            if (TextUtils.equals(AccessPoint.this.mOsuStatus, AccessPoint.this.mContext.getString(R.string.osu_completing_sign_up))) {
                AccessPoint accessPoint = AccessPoint.this;
                accessPoint.mOsuFailure = accessPoint.mContext.getString(R.string.osu_sign_up_failed);
            } else {
                AccessPoint accessPoint2 = AccessPoint.this;
                accessPoint2.mOsuFailure = accessPoint2.mContext.getString(R.string.osu_connect_failed);
            }
            AccessPoint.this.mOsuStatus = null;
            AccessPoint.this.mOsuProvisioningComplete = false;
            ThreadUtils.postOnMainThread(new Runnable() { // from class: com.android.settingslib.wifi.-$$Lambda$AccessPoint$AccessPointProvisioningCallback$74qKnAJvzvRGvsJDwRIri14jOnQ
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onProvisioningFailure$0$AccessPoint$AccessPointProvisioningCallback();
                }
            });
        }

        public /* synthetic */ void lambda$onProvisioningFailure$0$AccessPoint$AccessPointProvisioningCallback() {
            if (AccessPoint.this.mAccessPointListener != null) {
                AccessPoint.this.mAccessPointListener.onAccessPointChanged(AccessPoint.this);
            }
        }

        public void onProvisioningStatus(int i) {
            String string;
            switch (i) {
                case 1:
                case 2:
                case 3:
                case 4:
                case 5:
                case 6:
                case 7:
                    string = String.format(AccessPoint.this.mContext.getString(R.string.osu_opening_provider), AccessPoint.this.mOsuProvider.getFriendlyName());
                    break;
                case 8:
                case 9:
                case 10:
                case 11:
                    string = AccessPoint.this.mContext.getString(R.string.osu_completing_sign_up);
                    break;
                default:
                    string = null;
                    break;
            }
            boolean zEquals = true ^ TextUtils.equals(AccessPoint.this.mOsuStatus, string);
            AccessPoint.this.mOsuStatus = string;
            AccessPoint.this.mOsuFailure = null;
            AccessPoint.this.mOsuProvisioningComplete = false;
            if (zEquals) {
                ThreadUtils.postOnMainThread(new Runnable() { // from class: com.android.settingslib.wifi.-$$Lambda$AccessPoint$AccessPointProvisioningCallback$ko59tOsAuz6AC9y5Nq-UikXZo9s
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onProvisioningStatus$1$AccessPoint$AccessPointProvisioningCallback();
                    }
                });
            }
        }

        public /* synthetic */ void lambda$onProvisioningStatus$1$AccessPoint$AccessPointProvisioningCallback() {
            if (AccessPoint.this.mAccessPointListener != null) {
                AccessPoint.this.mAccessPointListener.onAccessPointChanged(AccessPoint.this);
            }
        }

        public void onProvisioningComplete() {
            AccessPoint.this.mOsuProvisioningComplete = true;
            AccessPoint.this.mOsuFailure = null;
            AccessPoint.this.mOsuStatus = null;
            ThreadUtils.postOnMainThread(new Runnable() { // from class: com.android.settingslib.wifi.-$$Lambda$AccessPoint$AccessPointProvisioningCallback$8NkGPNV0jfGEnIZHmtcNMYE5Q7Q
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$onProvisioningComplete$2$AccessPoint$AccessPointProvisioningCallback();
                }
            });
            WifiManager wifiManager = AccessPoint.this.getWifiManager();
            PasspointConfiguration passpointConfiguration = (PasspointConfiguration) wifiManager.getMatchingPasspointConfigsForOsuProviders(Collections.singleton(AccessPoint.this.mOsuProvider)).get(AccessPoint.this.mOsuProvider);
            if (passpointConfiguration == null) {
                Log.e(AccessPoint.TAG, "Missing PasspointConfiguration for newly provisioned network!");
                if (AccessPoint.this.mConnectListener != null) {
                    AccessPoint.this.mConnectListener.onFailure(0);
                    return;
                }
                return;
            }
            String fqdn = passpointConfiguration.getHomeSp().getFqdn();
            for (Pair pair : wifiManager.getAllMatchingWifiConfigs(wifiManager.getScanResults())) {
                WifiConfiguration wifiConfiguration = (WifiConfiguration) pair.first;
                if (TextUtils.equals(wifiConfiguration.FQDN, fqdn)) {
                    wifiManager.connect(new AccessPoint(AccessPoint.this.mContext, wifiConfiguration, (List) ((Map) pair.second).get(0), (List) ((Map) pair.second).get(1)).getConfig(), AccessPoint.this.mConnectListener);
                    return;
                }
            }
            if (AccessPoint.this.mConnectListener != null) {
                AccessPoint.this.mConnectListener.onFailure(0);
            }
        }

        public /* synthetic */ void lambda$onProvisioningComplete$2$AccessPoint$AccessPointProvisioningCallback() {
            if (AccessPoint.this.mAccessPointListener != null) {
                AccessPoint.this.mAccessPointListener.onAccessPointChanged(AccessPoint.this);
            }
        }
    }
}
