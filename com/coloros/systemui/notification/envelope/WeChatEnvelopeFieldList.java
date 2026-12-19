package com.coloros.systemui.notification.envelope;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.ContentObserver;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;
import android.util.Log;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.coloros.common.util.AppInfoUtil;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.notification.helper.EnvelopeHelper;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class WeChatEnvelopeFieldList {
    public static final String ENVELOPE_CONTENT_TAG = "envelope_content_tag";
    public static final String ENVELOPE_FILTER_FIELD = "envelope_filter_field";
    public static final String ENVELOPE_FILTER_VALUE = "envelope_filter_value";
    public static final String ENVELOPE_GROUP_TAG = "envelope_group_tag";
    public static final String ENVELOPE_USER_FIELD = "envelope_user_field";
    public static final String ENVELOPE_USER_NAME_TAG_FIRST = "envelope_user_name_tag_first";
    public static final String ENVELOPE_USER_NAME_TAG_LAST = "envelope_user_name_tag_last";
    private static final int MAX_COUNT = 20;
    public static final String PKG_VERSION = "pkg_version";
    private static String TAG = "WeChatEnvelopeFieldList";
    private static final String WECHAT_PKG_NAME = "com.tencent.mm";
    private Context mContext;
    private static final String[] mDefaultEnvelopeInfo = {"0", "MainUI_User_Last_Msg_Type", "436207665", EnvelopeHelper.WECHAT_USER, EnvelopeHelper.WECHAT_GROUP_TAG, NavigationBarInflaterView.SIZE_MOD_END, ": [微信红包]", "[微信红包]"};
    private static volatile WeChatEnvelopeFieldList sWeChatEnvelopeFieldList = null;
    private static final List<AdaptationEnvelopeInfo> mAdaptationEnvelopeInfoList = new ArrayList();
    private static final Object mObject = new Object();
    private boolean mHasInitialized = false;
    private boolean mReadEnvelopeData = false;
    private int mUpdateEnvelopeCount = 0;
    private boolean mHasBootCompleted = false;
    private BroadcastReceiver mReceiverBootComplete = new BroadcastReceiver() { // from class: com.coloros.systemui.notification.envelope.WeChatEnvelopeFieldList.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if ("android.intent.action.LOCKED_BOOT_COMPLETED".equals(intent.getAction())) {
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, WeChatEnvelopeFieldList.TAG, "ACTION_LOCKED_BOOT_COMPLETED: register systembar provider");
                if (WeChatEnvelopeFieldList.this.mContext != null) {
                    WeChatEnvelopeFieldList.this.mContext.getContentResolver().registerContentObserver(Uri.parse("content://com.oppo.systemui/envelope"), true, WeChatEnvelopeFieldList.this.new EnvelopeContentObserver());
                }
                WeChatEnvelopeFieldList.this.mHasBootCompleted = true;
            }
        }
    };

    public class EnvelopeContentObserver extends ContentObserver {
        public EnvelopeContentObserver() {
            super(new Handler());
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            WeChatEnvelopeFieldList.this.updateEnvelopeInfoFromDB();
        }
    }

    class AdaptationEnvelopeInfo {
        String mEnvelopeContentTag;
        String mEnvelopeFilterField;
        String mEnvelopeFilterValue;
        String mEnvelopeGroupTag;
        String mEnvelopeUserField;
        String mEnvelopeUserNameTagFirst;
        String mEnvelopeUserNameTagLast;
        String mPkgVersion;

        AdaptationEnvelopeInfo() {
        }
    }

    public static WeChatEnvelopeFieldList getInstance() {
        if (sWeChatEnvelopeFieldList == null) {
            synchronized (WeChatEnvelopeFieldList.class) {
                if (sWeChatEnvelopeFieldList == null) {
                    sWeChatEnvelopeFieldList = new WeChatEnvelopeFieldList();
                }
            }
        }
        return sWeChatEnvelopeFieldList;
    }

    private WeChatEnvelopeFieldList() {
    }

    public void init(Context context) {
        this.mContext = context;
        this.mHasInitialized = true;
        updateEnvelopeDefaultInfo();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.intent.action.LOCKED_BOOT_COMPLETED");
        intentFilter.setPriority(1000);
        this.mContext.registerReceiver(this.mReceiverBootComplete, intentFilter);
    }

    private void updateEnvelopeDefaultInfo() {
        synchronized (mObject) {
            AdaptationEnvelopeInfo adaptationEnvelopeInfo = new AdaptationEnvelopeInfo();
            adaptationEnvelopeInfo.mPkgVersion = mDefaultEnvelopeInfo[0];
            adaptationEnvelopeInfo.mEnvelopeFilterField = mDefaultEnvelopeInfo[1];
            adaptationEnvelopeInfo.mEnvelopeFilterValue = mDefaultEnvelopeInfo[2];
            adaptationEnvelopeInfo.mEnvelopeUserField = mDefaultEnvelopeInfo[3];
            adaptationEnvelopeInfo.mEnvelopeGroupTag = mDefaultEnvelopeInfo[4];
            adaptationEnvelopeInfo.mEnvelopeUserNameTagFirst = mDefaultEnvelopeInfo[5];
            adaptationEnvelopeInfo.mEnvelopeUserNameTagLast = mDefaultEnvelopeInfo[6];
            adaptationEnvelopeInfo.mEnvelopeContentTag = mDefaultEnvelopeInfo[7];
            mAdaptationEnvelopeInfoList.add(adaptationEnvelopeInfo);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateEnvelopeInfoFromDB() {
        if (!this.mHasInitialized) {
            Log.w(TAG, "color navigation bar util isn't init.");
        } else {
            new Thread() { // from class: com.coloros.systemui.notification.envelope.WeChatEnvelopeFieldList.2
                @Override // java.lang.Thread, java.lang.Runnable
                public void run() {
                    Cursor cursorQuery = null;
                    try {
                        try {
                            cursorQuery = WeChatEnvelopeFieldList.this.mContext.getContentResolver().query(Uri.parse("content://com.oppo.systemui/envelope"), null, null, null, null);
                            if (cursorQuery == null || cursorQuery.getCount() == 0) {
                                Log.w(WeChatEnvelopeFieldList.TAG, "updateEnvelopeInfoFromDB cursor is null or count is 0.");
                            } else {
                                synchronized (WeChatEnvelopeFieldList.mObject) {
                                    WeChatEnvelopeFieldList.mAdaptationEnvelopeInfoList.clear();
                                    while (cursorQuery.moveToNext()) {
                                        AdaptationEnvelopeInfo adaptationEnvelopeInfo = WeChatEnvelopeFieldList.this.new AdaptationEnvelopeInfo();
                                        adaptationEnvelopeInfo.mPkgVersion = cursorQuery.getString(cursorQuery.getColumnIndex(WeChatEnvelopeFieldList.PKG_VERSION));
                                        adaptationEnvelopeInfo.mEnvelopeFilterField = cursorQuery.getString(cursorQuery.getColumnIndex(WeChatEnvelopeFieldList.ENVELOPE_FILTER_FIELD));
                                        adaptationEnvelopeInfo.mEnvelopeFilterValue = cursorQuery.getString(cursorQuery.getColumnIndex(WeChatEnvelopeFieldList.ENVELOPE_FILTER_VALUE));
                                        adaptationEnvelopeInfo.mEnvelopeUserField = cursorQuery.getString(cursorQuery.getColumnIndex(WeChatEnvelopeFieldList.ENVELOPE_USER_FIELD));
                                        adaptationEnvelopeInfo.mEnvelopeGroupTag = cursorQuery.getString(cursorQuery.getColumnIndex(WeChatEnvelopeFieldList.ENVELOPE_GROUP_TAG));
                                        adaptationEnvelopeInfo.mEnvelopeUserNameTagFirst = cursorQuery.getString(cursorQuery.getColumnIndex(WeChatEnvelopeFieldList.ENVELOPE_USER_NAME_TAG_FIRST));
                                        adaptationEnvelopeInfo.mEnvelopeUserNameTagLast = cursorQuery.getString(cursorQuery.getColumnIndex(WeChatEnvelopeFieldList.ENVELOPE_USER_NAME_TAG_LAST));
                                        adaptationEnvelopeInfo.mEnvelopeContentTag = cursorQuery.getString(cursorQuery.getColumnIndex(WeChatEnvelopeFieldList.ENVELOPE_CONTENT_TAG));
                                        WeChatEnvelopeFieldList.mAdaptationEnvelopeInfoList.add(adaptationEnvelopeInfo);
                                    }
                                    WeChatEnvelopeFieldList.this.mReadEnvelopeData = true;
                                }
                            }
                            if (cursorQuery == null) {
                                return;
                            }
                        } catch (Exception e) {
                            LogUtil.trace(LogUtil.TAG_COMMON, WeChatEnvelopeFieldList.TAG, "mAdaptationEnvelopeInfoList query error:" + e.getMessage(), e);
                            if (0 == 0) {
                                return;
                            }
                        }
                        cursorQuery.close();
                    } catch (Throwable th) {
                        if (0 != 0) {
                            cursorQuery.close();
                        }
                        throw th;
                    }
                }
            }.start();
        }
    }

    /* JADX WARN: Code duplicated, block: B:56:0x00bf  */
    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue
    java.lang.NullPointerException: Cannot invoke "jadx.core.dex.instructions.args.RegisterArg.getSVar()" because "arg" is null
    	at jadx.core.dex.instructions.args.RegisterArg.sameCodeVar(RegisterArg.java:193)
    	at jadx.core.dex.visitors.regions.SwitchOverStringVisitor.extractConstNumber(SwitchOverStringVisitor.java:369)
    	at jadx.core.dex.visitors.regions.SwitchOverStringVisitor.collectPart1RegionCases(SwitchOverStringVisitor.java:207)
    	at jadx.core.dex.visitors.regions.SwitchOverStringVisitor.restoreSwitchOverString(SwitchOverStringVisitor.java:108)
    	at jadx.core.dex.visitors.regions.SwitchOverStringVisitor.visitRegion(SwitchOverStringVisitor.java:72)
    	at jadx.core.dex.visitors.regions.DepthRegionTraversal.traverseIterativeStepInternal(DepthRegionTraversal.java:140)
    	at jadx.core.dex.visitors.regions.DepthRegionTraversal.traverseIterative(DepthRegionTraversal.java:47)
    	at jadx.core.dex.visitors.regions.SwitchOverStringVisitor.visit(SwitchOverStringVisitor.java:66)
     */
    public String getEnvelopeInfo(String str) {
        if (!this.mHasInitialized) {
            Log.w(TAG, "color navigation bar util isn't init.");
            return "";
        }
        byte b = 1;
        if (this.mHasBootCompleted && !this.mReadEnvelopeData && this.mUpdateEnvelopeCount < 20) {
            updateEnvelopeInfoFromDB();
            this.mUpdateEnvelopeCount++;
        }
        synchronized (mObject) {
            if (mAdaptationEnvelopeInfoList.size() == 0) {
                updateEnvelopeDefaultInfo();
            }
            String version = AppInfoUtil.getVersion(this.mContext, "com.tencent.mm");
            if (version != null && !version.isEmpty()) {
                int i = -1;
                for (int i2 = 0; i2 < mAdaptationEnvelopeInfoList.size() && AppInfoUtil.compareVersion(mAdaptationEnvelopeInfoList.get(i2).mPkgVersion, version); i2++) {
                    i = i2;
                }
                if (i >= 0) {
                    if (mAdaptationEnvelopeInfoList.size() == 0) {
                        updateEnvelopeDefaultInfo();
                    }
                    switch (str.hashCode()) {
                        case -2021563734:
                            if (str.equals(ENVELOPE_USER_NAME_TAG_LAST)) {
                                b = 5;
                            } else {
                                b = -1;
                            }
                            break;
                        case -1252397227:
                            if (str.equals(ENVELOPE_USER_FIELD)) {
                                b = 2;
                            } else {
                                b = -1;
                            }
                            break;
                        case -1030876117:
                            if (str.equals(ENVELOPE_GROUP_TAG)) {
                                b = 3;
                            } else {
                                b = -1;
                            }
                            break;
                        case -25660187:
                            if (str.equals(ENVELOPE_CONTENT_TAG)) {
                                b = 6;
                            } else {
                                b = -1;
                            }
                            break;
                        case 836559234:
                            if (str.equals(ENVELOPE_FILTER_FIELD)) {
                                b = 0;
                            } else {
                                b = -1;
                            }
                            break;
                        case 851104249:
                            if (!str.equals(ENVELOPE_FILTER_VALUE)) {
                                b = -1;
                            }
                            break;
                        case 1750730012:
                            if (str.equals(ENVELOPE_USER_NAME_TAG_FIRST)) {
                                b = 4;
                            } else {
                                b = -1;
                            }
                            break;
                        default:
                            b = -1;
                            break;
                    }
                    switch (b) {
                        case 0:
                            return mAdaptationEnvelopeInfoList.get(i).mEnvelopeFilterField;
                        case 1:
                            return mAdaptationEnvelopeInfoList.get(i).mEnvelopeFilterValue;
                        case 2:
                            return mAdaptationEnvelopeInfoList.get(i).mEnvelopeUserField;
                        case 3:
                            return mAdaptationEnvelopeInfoList.get(i).mEnvelopeGroupTag;
                        case 4:
                            return mAdaptationEnvelopeInfoList.get(i).mEnvelopeUserNameTagFirst;
                        case 5:
                            return mAdaptationEnvelopeInfoList.get(i).mEnvelopeUserNameTagLast;
                        case 6:
                            return mAdaptationEnvelopeInfoList.get(i).mEnvelopeContentTag;
                    }
                }
            }
            return "";
        }
    }
}
