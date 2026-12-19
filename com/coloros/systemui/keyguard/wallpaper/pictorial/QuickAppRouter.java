package com.coloros.systemui.keyguard.wallpaper.pictorial;

import android.app.OppoActivityManager;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.RemoteException;
import android.text.TextUtils;
import com.android.systemui.plugins.ActivityStarter;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.nearme.instant.router.Instant;
import com.nearme.instant.router.callback.Callback;
import java.net.URLDecoder;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class QuickAppRouter {
    private static final String AND = "&";
    private static final String EQUAL = "=";
    private static final int INVALID = -1;
    private static final String KEYGUARD_OPEN_OLD_TAG = "swl=1";
    private static final String KEYGUARD_OPEN_TAG = "_SWL_=1";
    private static final String ORIGIN = "17";
    private static final String QUICK_APP_PACKAGE = "com.nearme.instant.platform";
    private static final String SCENE = "scene";
    private static final String SECRET = "48385cbe621e2de367a01e425bf559bf";
    private static final String TAG = "QuickAppRouter";
    private static final String TRACE_ID = "traceId";
    private static final String UTF_8 = "utf-8";
    private Callback mCallback;
    private OppoActivityManager mOppoActivityManager;
    private QuickAppOpenCallback mQuickAppOpenCallback;
    private int mQuickAppUid;
    private String mScene;
    private String mTraceID;

    public interface QuickAppOpenCallback {
        void onFailed();

        void onSuccess();
    }

    private static class HolderClass {
        private static final QuickAppRouter INSTANCE = new QuickAppRouter();

        private HolderClass() {
        }
    }

    private QuickAppRouter() {
        this.mQuickAppUid = -1;
        this.mCallback = new Callback() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.QuickAppRouter.2
            @Override // com.nearme.instant.router.callback.Callback
            public void onResponse(Callback.Response response) {
                if (QuickAppRouter.this.mQuickAppOpenCallback == null) {
                    return;
                }
                if (1 == response.getCode()) {
                    QuickAppRouter.this.mQuickAppOpenCallback.onSuccess();
                } else {
                    QuickAppRouter.this.mQuickAppOpenCallback.onFailed();
                }
            }
        };
        initInstant();
    }

    public static QuickAppRouter getInstance() {
        return HolderClass.INSTANCE;
    }

    private String buildFrom(String str, String str2) {
        if (TextUtils.isEmpty(str) && TextUtils.isEmpty(str2)) {
            return null;
        }
        Instant.FromBuilder fromBuilderCreateFromBuilder = Instant.createFromBuilder();
        if (!TextUtils.isEmpty(str)) {
            fromBuilderCreateFromBuilder.setScene(str);
        }
        if (!TextUtils.isEmpty(str2)) {
            fromBuilderCreateFromBuilder.setTraceId(str2);
        }
        return fromBuilderCreateFromBuilder.build();
    }

    private void initInstant() {
        Instant.setStatisticsProvider(new Instant.IStatisticsProvider() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.QuickAppRouter.1
            @Override // com.nearme.instant.router.Instant.IStatisticsProvider
            public void onStat(Map map) {
            }
        });
    }

    public void startInstantOaps(final Context context, ActivityStarter activityStarter, String str, QuickAppOpenCallback quickAppOpenCallback) {
        if (checkOapsUriValid(context, str)) {
            this.mQuickAppOpenCallback = quickAppOpenCallback;
            String realOaps = getRealOaps(str);
            final Instant.Builder builderSignAsPlatform = Instant.createBuilder(ORIGIN, SECRET).setRequestUrl(realOaps).setCallback(this.mCallback).signAsPlatform();
            getTraceIdAndScene(str);
            String strBuildFrom = buildFrom(this.mScene, this.mTraceID);
            if (!TextUtils.isEmpty(strBuildFrom)) {
                builderSignAsPlatform.setFrom(strBuildFrom);
            }
            handleAppFromControlCenter(context);
            if (realOaps.endsWith(KEYGUARD_OPEN_TAG) || realOaps.endsWith(KEYGUARD_OPEN_OLD_TAG)) {
                KgdLogUtil.normal(TAG, "open quick for unlock");
                builderSignAsPlatform.build().request(context);
            } else {
                activityStarter.dismissKeyguardThenExecute(new ActivityStarter.OnDismissAction() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.-$$Lambda$QuickAppRouter$HX28DgD7l1cpcO7dTQDuKShGcrY
                    @Override // com.android.systemui.plugins.ActivityStarter.OnDismissAction
                    public final boolean onDismiss() {
                        return QuickAppRouter.lambda$startInstantOaps$0(builderSignAsPlatform, context);
                    }
                }, null, true);
            }
        }
    }

    static /* synthetic */ boolean lambda$startInstantOaps$0(Instant.Builder builder, Context context) {
        if (builder == null) {
            return false;
        }
        builder.build().request(context);
        return true;
    }

    private void getTraceIdAndScene(String str) {
        this.mTraceID = null;
        this.mScene = null;
        try {
            if (str.contains(TRACE_ID)) {
                String strDecode = URLDecoder.decode(str.substring(str.indexOf(TRACE_ID), str.length()), UTF_8);
                KgdLogUtil.normal(TAG, "temp = " + strDecode);
                String[] strArrSplit = strDecode.split(AND);
                if (strArrSplit.length == 0) {
                    return;
                }
                if (strArrSplit.length == 1 && strArrSplit[0].contains(TRACE_ID)) {
                    this.mTraceID = strArrSplit[0].split(EQUAL)[1];
                }
                if (strArrSplit.length > 1) {
                    if (strArrSplit[strArrSplit.length - 1].contains("scene")) {
                        this.mScene = strArrSplit[strArrSplit.length - 1].split(EQUAL)[1];
                    }
                    if (strArrSplit[strArrSplit.length - 2].contains(TRACE_ID)) {
                        this.mTraceID = strArrSplit[strArrSplit.length - 2].split(EQUAL)[1];
                    }
                }
            }
        } catch (Exception e) {
            KgdLogUtil.wraning(TAG, "e " + e);
        }
        KgdLogUtil.normal(TAG, "mScene = " + this.mScene + ", " + this.mTraceID);
    }

    private void handleAppFromControlCenter(Context context) {
        ApplicationInfo applicationInfo;
        try {
            if (this.mOppoActivityManager == null) {
                this.mOppoActivityManager = new OppoActivityManager();
            }
            if (this.mQuickAppUid == -1 && (applicationInfo = context.getPackageManager().getApplicationInfo(QUICK_APP_PACKAGE, 1)) != null) {
                this.mQuickAppUid = applicationInfo.uid;
            }
            if (this.mOppoActivityManager == null || this.mQuickAppUid == -1) {
                return;
            }
            this.mOppoActivityManager.handleAppFromControlCenter(QUICK_APP_PACKAGE, this.mQuickAppUid);
        } catch (PackageManager.NameNotFoundException e) {
            KgdLogUtil.wraning(TAG, "e  = " + e);
        } catch (RemoteException e2) {
            KgdLogUtil.wraning(TAG, "e  = " + e2);
        }
    }

    public static boolean checkOapsUriValid(Context context, String str) {
        if (context == null || TextUtils.isEmpty(str)) {
            return false;
        }
        String realOaps = getRealOaps(str);
        KgdLogUtil.normal(TAG, "finalOaps = " + realOaps);
        if (!isInstantPlatformInstalled(context)) {
            KgdLogUtil.normal(TAG, "have not install instant platform");
            return false;
        }
        if (!isInstantOapsUri(realOaps)) {
            KgdLogUtil.normal(TAG, "invalid instant oaps uri");
            return false;
        }
        if (isFitPltVersion(context, realOaps)) {
            return true;
        }
        KgdLogUtil.normal(TAG, "not fit platform");
        return false;
    }

    private static String getRealOaps(String str) {
        return str.contains(TRACE_ID) ? str.substring(0, str.indexOf(TRACE_ID) - 1) : str;
    }

    private static boolean isInstantPlatformInstalled(Context context) {
        return Instant.isInstantPlatformInstalled(context);
    }

    private static boolean isInstantOapsUri(String str) {
        return Instant.isInstantOapsUri(str);
    }

    private static boolean isFitPltVersion(Context context, String str) {
        return Instant.isFitPltVersion(context, str);
    }

    private static boolean isFitPltVersionStrict(Context context, String str) {
        return Instant.isFitPltVersionStrict(context, str);
    }
}
