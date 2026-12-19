package com.oppo.statistics.record;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.oppo.statistics.data.AppLogBean;
import com.oppo.statistics.data.AppStartBean;
import com.oppo.statistics.data.CommonBean;
import com.oppo.statistics.data.DebugBean;
import com.oppo.statistics.data.DynamicEventBean;
import com.oppo.statistics.data.ExceptionBean;
import com.oppo.statistics.data.PageVisitBean;
import com.oppo.statistics.data.SpecialAppStartBean;
import com.oppo.statistics.data.StaticEventBean;
import com.oppo.statistics.data.StatisticBean;
import com.oppo.statistics.data.UserActionBean;
import com.oppo.statistics.util.AccountUtil;
import com.oppo.statistics.util.ApkInfoUtil;
import com.oppo.statistics.util.LogUtil;
import com.oppo.statistics.util.VersionUtil;

/* JADX INFO: loaded from: classes.dex */
public class RecordHandler {
    private static final String ACTION_AMOUNT = "actionAmount";
    private static final String ACTION_CODE = "actionCode";
    private static final String ACTION_TIME = "actionTime";
    private static final String APP_ID = "appId";
    private static final String APP_NAME = "appName";
    private static final String APP_PACKAGE = "appPackage";
    private static final String APP_SESSION_ID = "statSId";
    private static final String APP_VERSION = "appVersion";
    private static final String DATA_TYPE = "dataType";
    private static final String DCS_PKG_NAME = "com.nearme.statistics.rom";
    private static final String DCS_SERVICE_NAME = "com.nearme.statistics.rom.service.ReceiverService";
    private static final String DEBUG = "debug";
    private static final String EVENT_BODY = "eventBody";
    private static final String EVENT_ID = "eventID";
    private static final String EVENT_TYPE = "eventType";
    private static final String EXCEPTION = "exception";
    private static final String EXCEPTION_COUNT = "count";
    private static final String EXCEPTION_TIME = "time";
    private static final String LOGIN_TIME = "loginTime";
    private static final String LOG_MAP = "logMap";
    private static final String LOG_TAG = "logTag";
    private static final String PAGE_VISIT_ACTIVIES = "activities";
    private static final String PAGE_VISIT_DURATION = "duration";
    private static final String PAGE_VISIT_TIME = "time";
    private static final String SSOID = "ssoid";
    private static final String TAG = "RecordHandler";
    private static final String UPLOAD_MODE = "uploadMode";
    private static final String UPLOAD_NOW = "uploadNow";

    public static void addTask(Context context, StatisticBean statisticBean) {
        if (statisticBean == null || context == null) {
            LogUtil.d("RecordHandler add Task error -- bean or context is null--" + statisticBean + NavigationBarInflaterView.BUTTON_SEPARATOR + context);
            return;
        }
        try {
            switch (statisticBean.getDataType()) {
                case 1:
                    Intent startServiceIntent = getStartServiceIntent(context);
                    startServiceIntent.putExtra(LOGIN_TIME, ((AppStartBean) statisticBean).getTime());
                    startServiceIntent.putExtra(DATA_TYPE, 1000);
                    startDcsService(context, startServiceIntent);
                    break;
                case 2:
                    UserActionBean userActionBean = (UserActionBean) statisticBean;
                    Intent startServiceIntent2 = getStartServiceIntent(context);
                    startServiceIntent2.putExtra(ACTION_AMOUNT, userActionBean.getActionAmount());
                    startServiceIntent2.putExtra(ACTION_CODE, userActionBean.getActionCode());
                    startServiceIntent2.putExtra(ACTION_TIME, userActionBean.getActionDate());
                    startServiceIntent2.putExtra(DATA_TYPE, 1001);
                    startDcsService(context, startServiceIntent2);
                    break;
                case 3:
                    PageVisitBean pageVisitBean = (PageVisitBean) statisticBean;
                    Intent startServiceIntent3 = getStartServiceIntent(context);
                    startServiceIntent3.putExtra("time", pageVisitBean.getTime());
                    startServiceIntent3.putExtra("duration", pageVisitBean.getDuration());
                    startServiceIntent3.putExtra(PAGE_VISIT_ACTIVIES, pageVisitBean.getActivities());
                    startServiceIntent3.putExtra(DATA_TYPE, 1003);
                    startDcsService(context, startServiceIntent3);
                    break;
                case 4:
                    AppLogBean appLogBean = (AppLogBean) statisticBean;
                    Intent startServiceIntent4 = getStartServiceIntent(context);
                    startServiceIntent4.putExtra(EVENT_BODY, appLogBean.getBody());
                    startServiceIntent4.putExtra(EVENT_TYPE, appLogBean.getType());
                    startServiceIntent4.putExtra(DATA_TYPE, 1002);
                    startDcsService(context, startServiceIntent4);
                    break;
                case 5:
                    ExceptionBean exceptionBean = (ExceptionBean) statisticBean;
                    Intent startServiceIntent5 = getStartServiceIntent(context);
                    startServiceIntent5.putExtra(EXCEPTION, exceptionBean.getException());
                    startServiceIntent5.putExtra(EXCEPTION_COUNT, exceptionBean.getCount());
                    startServiceIntent5.putExtra("time", exceptionBean.getEventTime());
                    startServiceIntent5.putExtra(DATA_TYPE, 1004);
                    startDcsService(context, startServiceIntent5);
                    break;
                case 7:
                    SpecialAppStartBean specialAppStartBean = (SpecialAppStartBean) statisticBean;
                    Intent specialStartServiceIntent = getSpecialStartServiceIntent(specialAppStartBean.getAppId(), context);
                    specialStartServiceIntent.putExtra(LOGIN_TIME, specialAppStartBean.getTime());
                    specialStartServiceIntent.putExtra(DATA_TYPE, 1000);
                    startDcsService(context, specialStartServiceIntent);
                    break;
                case 9:
                    LogUtil.d("NearMeStatistics", "bean:" + statisticBean.toString());
                    Intent commonStartServiceIntent = getCommonStartServiceIntent((CommonBean) statisticBean, context);
                    commonStartServiceIntent.putExtra(DATA_TYPE, 1006);
                    startDcsService(context, commonStartServiceIntent);
                    break;
                case 10:
                    DynamicEventBean dynamicEventBean = (DynamicEventBean) statisticBean;
                    Intent startServiceIntent6 = getStartServiceIntent(context);
                    startServiceIntent6.putExtra(EVENT_BODY, dynamicEventBean.getBody());
                    startServiceIntent6.putExtra(UPLOAD_MODE, dynamicEventBean.getUploadMode());
                    startServiceIntent6.putExtra(DATA_TYPE, 1007);
                    startDcsService(context, startServiceIntent6);
                    break;
                case 11:
                    StaticEventBean staticEventBean = (StaticEventBean) statisticBean;
                    Intent startServiceIntent7 = getStartServiceIntent(context);
                    startServiceIntent7.putExtra(EVENT_BODY, staticEventBean.getBody());
                    startServiceIntent7.putExtra(UPLOAD_MODE, staticEventBean.getUploadMode());
                    startServiceIntent7.putExtra(DATA_TYPE, 1008);
                    startDcsService(context, startServiceIntent7);
                    break;
                case 12:
                    Intent startServiceIntent8 = getStartServiceIntent(context);
                    startServiceIntent8.putExtra(DATA_TYPE, 1009);
                    startServiceIntent8.putExtra("debug", ((DebugBean) statisticBean).getFlag());
                    startDcsService(context, startServiceIntent8);
                    break;
                case 13:
                    LogUtil.d("NearMeStatistics", "bean:" + statisticBean.toString());
                    Intent commonStartServiceIntent2 = getCommonStartServiceIntent((CommonBean) statisticBean, context);
                    if (VersionUtil.isSupportPeriodData(context)) {
                        commonStartServiceIntent2.putExtra(DATA_TYPE, 1019);
                    } else {
                        commonStartServiceIntent2.putExtra(DATA_TYPE, 1006);
                    }
                    startDcsService(context, commonStartServiceIntent2);
                    break;
                case 14:
                    LogUtil.d("NearMeStatistics", "bean:" + statisticBean.toString());
                    Intent commonStartServiceIntent3 = getCommonStartServiceIntent((CommonBean) statisticBean, context);
                    if (VersionUtil.isSupportPeriodData(context)) {
                        commonStartServiceIntent3.putExtra(DATA_TYPE, 1020);
                        startDcsService(context, commonStartServiceIntent3);
                    }
                    break;
            }
        } catch (Exception e) {
            LogUtil.e(TAG, e);
        }
    }

    private static void startDcsService(Context context, Intent intent) {
        if (context == null) {
            new Exception("DataSendException: context is null.").printStackTrace();
        } else {
            context.startService(intent);
        }
    }

    private static Intent getStartServiceIntent(Context context) {
        Intent intent = new Intent();
        intent.setComponent(new ComponentName(DCS_PKG_NAME, DCS_SERVICE_NAME));
        intent.putExtra(APP_ID, ApkInfoUtil.getAppCode(context));
        intent.putExtra(APP_VERSION, ApkInfoUtil.getVersionName(context));
        intent.putExtra(APP_PACKAGE, ApkInfoUtil.getPackageName(context));
        intent.putExtra(APP_NAME, ApkInfoUtil.getAppName(context));
        intent.putExtra("ssoid", AccountUtil.getSsoId(context));
        intent.putExtra(APP_SESSION_ID, StatIdManager.getInstance().getAppSessionId(context));
        return intent;
    }

    private static Intent getCommonStartServiceIntent(CommonBean commonBean, Context context) {
        int appCode;
        Intent intent = new Intent();
        intent.setComponent(new ComponentName(DCS_PKG_NAME, DCS_SERVICE_NAME));
        if (!TextUtils.isEmpty(commonBean.getAppId())) {
            try {
                appCode = Integer.valueOf(commonBean.getAppId()).intValue();
            } catch (NumberFormatException unused) {
                LogUtil.e("input appId is NumberFormatException, use appId in manifest.");
                appCode = ApkInfoUtil.getAppCode(context);
            }
        } else {
            appCode = ApkInfoUtil.getAppCode(context);
        }
        intent.putExtra(APP_ID, appCode);
        intent.putExtra(APP_VERSION, ApkInfoUtil.getVersionName(context));
        intent.putExtra(APP_PACKAGE, ApkInfoUtil.getPackageName(context));
        intent.putExtra(APP_NAME, ApkInfoUtil.getAppName(context));
        intent.putExtra("ssoid", AccountUtil.getSsoId(context));
        intent.putExtra(UPLOAD_NOW, commonBean.getUploadNow());
        intent.putExtra(LOG_TAG, commonBean.getLogTag());
        intent.putExtra(EVENT_ID, commonBean.getEventID());
        intent.putExtra(LOG_MAP, commonBean.getLogMap());
        intent.putExtra(APP_SESSION_ID, StatIdManager.getInstance().getAppSessionId(context));
        return intent;
    }

    private static Intent getSpecialStartServiceIntent(int i, Context context) {
        Intent intent = new Intent();
        intent.setComponent(new ComponentName(DCS_PKG_NAME, DCS_SERVICE_NAME));
        intent.putExtra(APP_ID, i);
        intent.putExtra(APP_VERSION, ApkInfoUtil.getVersionName(context));
        intent.putExtra(APP_PACKAGE, ApkInfoUtil.getPackageName(context));
        intent.putExtra(APP_NAME, ApkInfoUtil.getAppName(context));
        intent.putExtra("ssoid", AccountUtil.getSsoId(context));
        intent.putExtra(APP_SESSION_ID, StatIdManager.getInstance().getAppSessionId(context));
        return intent;
    }
}
