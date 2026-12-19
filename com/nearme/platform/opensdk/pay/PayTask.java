package com.nearme.platform.opensdk.pay;

import android.annotation.TargetApi;
import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.ResolveInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.StrictMode;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.widget.Toast;
import com.coloros.systemui.aod.aodclock.constant.AodConstants;
import com.nearme.platform.opensdk.pay.download.DownloadManager;
import com.nearme.platform.opensdk.pay.download.dialog.DownloadHintDialog;
import com.nearme.platform.opensdk.pay.download.dialog.NearMePayDialog;
import com.nearme.platform.opensdk.pay.download.dialog.OnBottomBtnClickListener;
import com.nearme.platform.opensdk.pay.download.resource.LanUtils;
import com.nearme.platform.opensdk.pay.download.util.MarketDownloadHelper;
import com.nearme.platform.opensdk.pay.download.util.StatistcsUpdataUtil;
import com.nearme.platform.opensdk.pay.download.util.Util;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class PayTask implements DownloadManager.DownloadCallback {
    private static final String ACTION_NOTIFY_PAY_RESULT = "nearme.pay.response";
    private static final String ACTION_QRCODE = "com.nearme.pay.qrcode";
    private static final String ACTION_QRSCAN = "com.nearme.pay.qrscan";
    private static final String CHANNEL_A = Utils.getDecodeString("YWxpcGF5");
    private static final String CHANNEL_WECHAT = "wxpay";
    private static final String EXTRA_CHANNEL = "extra_channel";
    private static final String EXTRA_PKG_NAME = "extra_pkg_name";
    public static final String HOST_BACKGROUND_CALL_ACTION_SERVICE = "Y29tLm9wcG8uYWN0aW9uLlBBWV9BQ1RJT04=";
    public static final String HOST_BACKGROUND_CALL_ACTION_SERVICE_FIN_SHELL = "com.finshell.action.PAY_ACTION";
    public static final double Pay_Amount_MAX = 9999.99d;
    public static final double Pay_Amount_MIN = 0.01d;
    public static final int Product_Dsec_MAX_LENGTH = 120;
    public static final int Product_Name_MAX_LENGTH = 40;
    public static final int REQUEST_CODE = 1002;
    public static final int RESULT_CODE = 5896;
    public static final int RESULT_CODE_CANCEL_BU = 10041;
    public static final int RESULT_CODE_DOWNLOAD_CANCEL = 10044;
    public static final int RESULT_CODE_INSTALL_CANCEL = 10042;
    public static final int RESULT_CODE_IU_APP = 10040;
    public static final int RESULT_CODE_UPDATE_CANCEL = 10043;
    private static final String SINGLE_PAY_STARTUP_ACTION = "nearme.plugin.host.startup.action.single_pay";
    private static final String TAG = "PayTask";
    private static long mLastStartTime;
    public Context mActivity;
    public PayRequest mPayRequest;
    IPayTaskResult mPayTaskResult;
    private int mThemeValue;
    public float mChargeLimit = 0.01f;
    private boolean isForce = false;
    boolean update = false;

    public interface CancelListener {
        void onCancel();
    }

    public enum UpdateDialogType {
        EXCHANGE_RATE,
        FULL_AND_REDUCED_COUPON,
        DISCOUNT_COUPON,
        APPOTA
    }

    public static boolean isSupportAQRCode(Context context) {
        return false;
    }

    public static boolean isSupportAQRScan(Context context) {
        return false;
    }

    public static boolean isSupportWechatQRScan(Context context) {
        return false;
    }

    public static void openAQRCode(Context context) {
    }

    public static void openAQRScan(Context context) {
    }

    public static void openWechatQRScan(Context context) {
    }

    public PayTask(Context context, PayRequest payRequest, int i) {
        this.mThemeValue = -1;
        this.mActivity = context;
        this.mPayRequest = payRequest;
        PayRequest payRequest2 = this.mPayRequest;
        payRequest2.mRequestCode = i;
        if (payRequest2.mIsSinglePay) {
            this.mPayRequest.mToken = getRandomToken();
            Log.w(TAG, "mPayRequest.mToken:" + this.mPayRequest.mToken);
        }
        if (TextUtils.isEmpty(this.mPayRequest.mPackageName) && context != null) {
            this.mPayRequest.mPackageName = context.getPackageName();
        }
        this.mThemeValue = -1;
    }

    public void setPayTaskResultListener(IPayTaskResult iPayTaskResult) {
        this.mPayTaskResult = iPayTaskResult;
    }

    private String getRandomToken() {
        return "OFFLINE_" + System.nanoTime() + "_" + Math.abs(new Random().nextInt());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyAppInstallOrUpdate(int i) {
        JSONObject jSONObject = new JSONObject();
        try {
            jSONObject.put("errCode", i);
            if (!TextUtils.isEmpty(this.mPayRequest.mPartnerOrder)) {
                jSONObject.put("order", this.mPayRequest.mPartnerOrder);
            }
            Intent intent = new Intent(ACTION_NOTIFY_PAY_RESULT);
            intent.putExtra("response", jSONObject.toString());
            intent.setPackage(this.mActivity.getPackageName());
            this.mActivity.sendBroadcast(intent);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        IPayTaskResult iPayTaskResult = this.mPayTaskResult;
        if (iPayTaskResult != null) {
            iPayTaskResult.onTaskResult(i, this.mPayRequest.mPartnerOrder);
        }
    }

    @TargetApi(11)
    private void showUpdateDialog() {
        final DownloadHintDialog downloadHintDialog = new DownloadHintDialog(this.mActivity);
        if (this.mPayRequest.mIsSinglePay) {
            downloadHintDialog.setSystemAlertFlag();
        }
        downloadHintDialog.setHint("CN".equals(this.mPayRequest.mCountryCode) ? LanUtils.CN.HINT_UPDATE : LanUtils.US.HINT_UPDATE);
        downloadHintDialog.setLeftBtnText("CN".equals(this.mPayRequest.mCountryCode) ? LanUtils.CN.CANCEL : LanUtils.US.CANCEL);
        downloadHintDialog.setRightBtnText("CN".equals(this.mPayRequest.mCountryCode) ? LanUtils.CN.UPDATE_WITHOUT_DOWNLOAD : LanUtils.US.UPDATE_WITHOUT_DOWNLOAD);
        downloadHintDialog.setBottomBtnClickedListener(new OnBottomBtnClickListener() { // from class: com.nearme.platform.opensdk.pay.PayTask.1
            @Override // com.nearme.platform.opensdk.pay.download.dialog.OnBottomBtnClickListener
            public void rightBtnClicked() {
                downloadHintDialog.dimiss();
                StatistcsUpdataUtil.dialogShow(PayTask.this.mPayRequest, StatistcsUpdataUtil.EVENT_ID_SDK_DIALOG_UPDATE_NEXT);
                PayTask.this.registInstallSucessfulCallback();
                try {
                    if (Build.VERSION.SDK_INT >= 24) {
                        StrictMode.setVmPolicy(new StrictMode.VmPolicy.Builder().build());
                    }
                    new IntentFilter("android.intent.action.PACKAGE_ADDED").addDataScheme("package");
                    PayTask.this.copyPackage();
                    Util.installPayApk(PayTask.this.mActivity);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                PayTask.this.notifyAppInstallOrUpdate(PayTask.RESULT_CODE_IU_APP);
            }

            @Override // com.nearme.platform.opensdk.pay.download.dialog.OnBottomBtnClickListener
            public void leftBtnClicked() {
                downloadHintDialog.dimiss();
                PayTask.this.notifyAppInstallOrUpdate(PayTask.RESULT_CODE_UPDATE_CANCEL);
                StatistcsUpdataUtil.dialogShow(PayTask.this.mPayRequest, StatistcsUpdataUtil.EVENT_ID_SDK_DIALOG_UPDATE_CANCEL);
            }
        });
        downloadHintDialog.show();
        StatistcsUpdataUtil.dialogShow(this.mPayRequest, StatistcsUpdataUtil.EVENT_ID_SDK_DIALOG_UPDATE);
    }

    private void showInstallDialog() {
        String str = LanUtils.CN.CANCEL;
        try {
            InputStream inputStreamOpen = this.mActivity.getAssets().open("nearme.apk");
            if (inputStreamOpen != null) {
                inputStreamOpen.close();
            }
            final DownloadHintDialog downloadHintDialog = new DownloadHintDialog(this.mActivity);
            if (this.mPayRequest.mIsSinglePay) {
                downloadHintDialog.setSystemAlertFlag();
            }
            downloadHintDialog.setHint("CN".equals(this.mPayRequest.mCountryCode) ? LanUtils.CN.HINT_INSTALL : LanUtils.US.HINT_INSTALL);
            downloadHintDialog.setLeftBtnText("CN".equals(this.mPayRequest.mCountryCode) ? LanUtils.CN.CANCEL : LanUtils.US.CANCEL);
            downloadHintDialog.setRightBtnText("CN".equals(this.mPayRequest.mCountryCode) ? LanUtils.CN.INSTALL_WITHOUT_DOWNLOAD : LanUtils.US.INSTALL_WITHOUT_DOWNLOAD);
            downloadHintDialog.setBottomBtnClickedListener(new OnBottomBtnClickListener() { // from class: com.nearme.platform.opensdk.pay.PayTask.2
                @Override // com.nearme.platform.opensdk.pay.download.dialog.OnBottomBtnClickListener
                public void rightBtnClicked() {
                    downloadHintDialog.dimiss();
                    StatistcsUpdataUtil.dialogShow(PayTask.this.mPayRequest, StatistcsUpdataUtil.EVENT_ID_SDK_DIALOG_INSTALL_NEXT);
                    try {
                        if (Build.VERSION.SDK_INT >= 24) {
                            StrictMode.setVmPolicy(new StrictMode.VmPolicy.Builder().build());
                        }
                        PayTask.this.registInstallSucessfulCallback();
                        new IntentFilter("android.intent.action.PACKAGE_ADDED").addDataScheme("package");
                        PayTask.this.copyPackage();
                        Util.installPayApk(PayTask.this.mActivity);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    PayTask.this.notifyAppInstallOrUpdate(PayTask.RESULT_CODE_IU_APP);
                }

                @Override // com.nearme.platform.opensdk.pay.download.dialog.OnBottomBtnClickListener
                public void leftBtnClicked() {
                    downloadHintDialog.dimiss();
                    PayTask.this.notifyAppInstallOrUpdate(PayTask.RESULT_CODE_INSTALL_CANCEL);
                    StatistcsUpdataUtil.dialogShow(PayTask.this.mPayRequest, StatistcsUpdataUtil.EVENT_ID_SDK_DIALOG_INSTALL_CANCEL);
                }
            });
            downloadHintDialog.show();
        } catch (IOException e) {
            e.printStackTrace();
            final DownloadHintDialog downloadHintDialog2 = new DownloadHintDialog(this.mActivity);
            if (this.mPayRequest.mIsSinglePay) {
                downloadHintDialog2.setSystemAlertFlag();
            }
            downloadHintDialog2.setHint("CN".equals(this.mPayRequest.mCountryCode) ? LanUtils.CN.HINT_DOWNLOAD : LanUtils.US.HINT_DOWNLOAD);
            if (!"CN".equals(this.mPayRequest.mCountryCode)) {
                str = LanUtils.US.CANCEL;
            }
            downloadHintDialog2.setLeftBtnText(str);
            downloadHintDialog2.setRightBtnText("CN".equals(this.mPayRequest.mCountryCode) ? LanUtils.CN.DOWNLOAD : LanUtils.US.DOWNLOAD);
            downloadHintDialog2.setBottomBtnClickedListener(new OnBottomBtnClickListener() { // from class: com.nearme.platform.opensdk.pay.PayTask.3
                @Override // com.nearme.platform.opensdk.pay.download.dialog.OnBottomBtnClickListener
                public void rightBtnClicked() {
                    downloadHintDialog2.dimiss();
                    StatistcsUpdataUtil.dialogShow(PayTask.this.mPayRequest, StatistcsUpdataUtil.EVENT_ID_SDK_DIALOG_INSTALL_NEXT);
                    if (MarketDownloadHelper.jumpMarketItemDetail(PayTask.this.mActivity, Constants.NEAR_ME_PAY_PKG_NAME)) {
                        StatistcsUpdataUtil.dialogShow(PayTask.this.mPayRequest, StatistcsUpdataUtil.EVENT_ID_SDK_DOWNLOAD_STORE);
                        return;
                    }
                    if (!Utils.isNetworkAvailable(PayTask.this.mActivity)) {
                        Toast.makeText(PayTask.this.mActivity.getApplicationContext(), "CN".equals(PayTask.this.mPayRequest.mCountryCode) ? LanUtils.CN.HINT_NO_NET : LanUtils.US.HINT_NO_NET, 1).show();
                        return;
                    }
                    if (!Utils.isWifi(PayTask.this.mActivity)) {
                        final DownloadHintDialog downloadHintDialog3 = new DownloadHintDialog(PayTask.this.mActivity);
                        downloadHintDialog3.setHint("CN".equals(PayTask.this.mPayRequest.mCountryCode) ? LanUtils.CN.HINT_GPRS : LanUtils.US.HINT_GPRS);
                        downloadHintDialog3.setLeftBtnText("CN".equals(PayTask.this.mPayRequest.mCountryCode) ? LanUtils.CN.CANCEL : LanUtils.US.CANCEL);
                        downloadHintDialog3.setRightBtnText("CN".equals(PayTask.this.mPayRequest.mCountryCode) ? LanUtils.CN.DOWNLOAD : LanUtils.US.DOWNLOAD);
                        downloadHintDialog3.setBottomBtnClickedListener(new OnBottomBtnClickListener() { // from class: com.nearme.platform.opensdk.pay.PayTask.3.1
                            @Override // com.nearme.platform.opensdk.pay.download.dialog.OnBottomBtnClickListener
                            public void rightBtnClicked() {
                                DownloadManager downloadManager = new DownloadManager(PayTask.this.mActivity, PayTask.this.mPayRequest.mCountryCode, PayTask.this.mPayTaskResult);
                                downloadManager.setDownloadCallback(PayTask.this);
                                downloadManager.start();
                                PayTask.this.notifyAppInstallOrUpdate(PayTask.RESULT_CODE_IU_APP);
                                StatistcsUpdataUtil.dialogShow(PayTask.this.mPayRequest, StatistcsUpdataUtil.EVENT_ID_SDK_DOWNLOAD);
                                downloadHintDialog3.dimiss();
                            }

                            @Override // com.nearme.platform.opensdk.pay.download.dialog.OnBottomBtnClickListener
                            public void leftBtnClicked() {
                                downloadHintDialog3.dimiss();
                            }
                        });
                        downloadHintDialog3.show();
                        return;
                    }
                    DownloadManager downloadManager = new DownloadManager(PayTask.this.mActivity, PayTask.this.mPayRequest.mCountryCode, PayTask.this.mPayTaskResult);
                    downloadManager.setDownloadCallback(PayTask.this);
                    downloadManager.start();
                    PayTask.this.registInstallSucessfulCallback();
                    PayTask.this.notifyAppInstallOrUpdate(PayTask.RESULT_CODE_IU_APP);
                    StatistcsUpdataUtil.dialogShow(PayTask.this.mPayRequest, StatistcsUpdataUtil.EVENT_ID_SDK_DOWNLOAD);
                }

                @Override // com.nearme.platform.opensdk.pay.download.dialog.OnBottomBtnClickListener
                public void leftBtnClicked() {
                    downloadHintDialog2.dimiss();
                    PayTask.this.notifyAppInstallOrUpdate(PayTask.RESULT_CODE_DOWNLOAD_CANCEL);
                    StatistcsUpdataUtil.dialogShow(PayTask.this.mPayRequest, StatistcsUpdataUtil.EVENT_ID_SDK_DIALOG_INSTALL_CANCEL);
                }
            });
            downloadHintDialog2.show();
        }
        StatistcsUpdataUtil.dialogShow(this.mPayRequest, StatistcsUpdataUtil.EVENT_ID_SDK_DIALOG_INSTALL);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void registInstallSucessfulCallback() {
        AppReceiver appReceiver = new AppReceiver();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.intent.action.PACKAGE_ADDED");
        intentFilter.addAction("android.intent.action.PACKAGE_REPLACED");
        intentFilter.addDataScheme("package");
        this.mActivity.registerReceiver(appReceiver, intentFilter);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String copyPackage() throws Exception {
        InputStream inputStreamOpen = this.mActivity.getAssets().open("nearme.apk");
        File file = new File(this.mActivity.getFilesDir(), "tmp.apk");
        FileOutputStream fileOutputStream = new FileOutputStream(file);
        byte[] bArr = new byte[4096];
        while (true) {
            int i = inputStreamOpen.read(bArr);
            if (i != -1) {
                fileOutputStream.write(bArr, 0, i);
            } else {
                fileOutputStream.flush();
                fileOutputStream.close();
                inputStreamOpen.close();
                return file.getAbsolutePath();
            }
        }
    }

    @Deprecated
    public void setTheme(int i) {
        this.mThemeValue = i;
    }

    public boolean pay() {
        Log.i(TAG, "pay start");
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (jCurrentTimeMillis - mLastStartTime < 500) {
            return false;
        }
        mLastStartTime = jCurrentTimeMillis;
        if (!checkParamsValid(this.mPayRequest)) {
            Log.i(TAG, "params invalid");
            return false;
        }
        if (!checkNearmeSupport()) {
            Log.i(TAG, "not support");
            return false;
        }
        Intent intent = new Intent(SINGLE_PAY_STARTUP_ACTION);
        Bundle bundle = new Bundle();
        if (!TextUtils.isEmpty(this.mPayRequest.mAutoOrderChannel)) {
            intent.putExtra("single_auto_channel", this.mPayRequest.mAutoOrderChannel);
        }
        if (Utils.hasInstalledNearMePayApk(this.mActivity)) {
            intent.setPackage(Constants.NEAR_ME_PAY_PKG_NAME);
        } else if (Utils.hasInstalledFinShellPayApk(this.mActivity)) {
            intent.setPackage(Constants.FIN_SHELL_PAY_PKG_NAME);
        }
        intent.putExtra("single_show_sms", this.mPayRequest.mShowCpSmsChannel);
        intent.putExtra("single_use_cache_channel", this.mPayRequest.mUseCachedChannel);
        intent.putExtra("jump_plugin_id", "1001");
        bundle.putString("payParams", this.mPayRequest.convert());
        bundle.putFloat("charge_lower_limit", this.mChargeLimit);
        intent.putExtras(bundle);
        int i = this.mThemeValue;
        if (i != -1) {
            intent.putExtra("theme_value", i);
        }
        if (!(this.mActivity instanceof Activity)) {
            intent.addFlags(268435456);
        }
        try {
            this.mActivity.startActivity(intent);
            return true;
        } catch (Exception e) {
            Log.i(TAG, e.getMessage());
            Toast.makeText(this.mActivity, "please enable Secure payment app", 0).show();
            return false;
        }
    }

    @Deprecated
    public boolean directPay() {
        if (!checkNearmeSupport()) {
            return false;
        }
        try {
            Intent intent = new Intent(getPayAction());
            Bundle bundle = new Bundle();
            String str = Utils.hasInstalledFinShellPayApk(this.mActivity) ? Constants.FIN_SHELL_PAY_PKG_NAME : Constants.NEAR_ME_PAY_PKG_NAME;
            intent.setPackage(str);
            intent.putExtra("jump_plugin_id", "1001");
            bundle.putString("payParams", this.mPayRequest.convert());
            bundle.putInt("operate_type", 2);
            intent.putExtras(bundle);
            if (this.mThemeValue != -1) {
                intent.putExtra("theme_value", this.mThemeValue);
            }
            Log.i(TAG, "goto directPay,send broadcast:" + str);
            this.mActivity.startService(intent);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            Log.i(TAG, "goto directPay exception:" + e);
            return true;
        }
    }

    @Deprecated
    public boolean queryOrder(String str, String str2) {
        Log.w(TAG, "start query... payRequestId=" + str + ",partnerorder=" + str2);
        if (TextUtils.isEmpty(str) && TextUtils.isEmpty(str2)) {
            throw new NullPointerException("payRequestId 和 partnerOrderId不能同时为空!");
        }
        if (!checkNearmeSupport()) {
            return false;
        }
        Intent intent = new Intent(getPayAction());
        Bundle bundle = new Bundle();
        intent.setPackage(Utils.hasInstalledFinShellPayApk(this.mActivity) ? Constants.FIN_SHELL_PAY_PKG_NAME : Constants.NEAR_ME_PAY_PKG_NAME);
        intent.putExtra("jump_plugin_id", "1001");
        bundle.putString("payParams", this.mPayRequest.convert());
        if (TextUtils.isEmpty(str)) {
            bundle.putString("payRequestId", "");
        } else {
            bundle.putString("payRequestId", str);
        }
        if (TextUtils.isEmpty(str2)) {
            bundle.putString("partnerOrder", "");
        } else {
            bundle.putString("partnerOrder", str2);
        }
        bundle.putInt("operate_type", 3);
        intent.putExtras(bundle);
        Log.i(PayTask.class.getSimpleName(), "theme_value : " + this.mThemeValue);
        int i = this.mThemeValue;
        if (i != -1) {
            intent.putExtra("theme_value", i);
        }
        this.mActivity.startService(intent);
        return true;
    }

    @Deprecated
    public boolean queryBalance() {
        if (!checkNearmeSupport()) {
            return false;
        }
        Intent intent = new Intent(getPayAction());
        Bundle bundle = new Bundle();
        intent.setPackage(Utils.hasInstalledFinShellPayApk(this.mActivity) ? Constants.FIN_SHELL_PAY_PKG_NAME : Constants.NEAR_ME_PAY_PKG_NAME);
        intent.putExtra("jump_plugin_id", "1001");
        bundle.putString("payParams", this.mPayRequest.convert());
        bundle.putInt("operate_type", 1);
        intent.putExtras(bundle);
        Log.i(PayTask.class.getSimpleName(), "theme_value : " + this.mThemeValue);
        int i = this.mThemeValue;
        if (i != -1) {
            intent.putExtra("theme_value", i);
        }
        this.mActivity.startService(intent);
        return true;
    }

    public boolean iSupportSinglePay() {
        if (!checkNearmeSupport()) {
            return false;
        }
        try {
            doTickerWithoutNoting();
        } catch (Exception e) {
            e.printStackTrace();
        }
        try {
            return new JSONObject(new String(Base64.decode(this.mActivity.createPackageContext(Utils.hasInstalledFinShellPayApk(this.mActivity) ? Constants.FIN_SHELL_PAY_PKG_NAME : Constants.NEAR_ME_PAY_PKG_NAME, 2).getSharedPreferences("single_pay_config", 0).getString(this.mPayRequest.mPackageName, ""), 0))).optBoolean("supportSiglePay");
        } catch (Exception e2) {
            Log.w(TAG, "catched exception: " + e2.getMessage());
            return true;
        }
    }

    private boolean showApayContractSetting() {
        return showApayContractSetting(null);
    }

    private boolean showApayContractSetting(final IPayTaskResult iPayTaskResult) {
        try {
            Intent uri = Intent.parseUri(Utils.getDecodeString("a2VrZXBheTovL25lYXJtZS5hdGxhcy5jb20/YW1vdW50PTEmcGFydG5lcl9pZD0yMDMxJnByb2R1"), 1);
            uri.addCategory("android.intent.category.BROWSABLE");
            this.mActivity.startActivity(uri);
            if (iPayTaskResult != null) {
                Log.w("settings_result", "注册广播监听");
                IntentFilter intentFilter = new IntentFilter();
                intentFilter.addAction(Utils.getDecodeString("bmVhcm1lLnBheS5yZXNwb25zZS5mYXN0YWxpcGF5LnNldHRpbmdzLnJlc3VsdA=="));
                this.mActivity.registerReceiver(new BroadcastReceiver() { // from class: com.nearme.platform.opensdk.pay.PayTask.4
                    @Override // android.content.BroadcastReceiver
                    public void onReceive(Context context, Intent intent) {
                        Log.w("settings_result", intent.toString());
                        PayTask.this.mActivity.unregisterReceiver(this);
                        try {
                            PayTask.this.mActivity.unregisterReceiver(this);
                            PayResponse payResponse = PayResponse.parse(intent.getStringExtra("response"));
                            if (payResponse == null) {
                                iPayTaskResult.onTaskResult(2002, "结果未知");
                            } else {
                                iPayTaskResult.onTaskResult(payResponse.mErrorCode, payResponse.mMsg);
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }, intentFilter);
            }
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Not support : " + e.getMessage());
            return false;
        }
    }

    private boolean isApayContractSigned(final IPayTaskResult iPayTaskResult) {
        try {
            SharedPreferences sharedPreferences = this.mActivity.createPackageContext(Utils.hasInstalledFinShellPayApk(this.mActivity) ? Constants.FIN_SHELL_PAY_PKG_NAME : Constants.NEAR_ME_PAY_PKG_NAME, 2).getSharedPreferences("nearmeconfig", 0);
            Log.w("isSignApayContract", "syncData=" + sharedPreferences.getBoolean(Utils.getDecodeString("aGFzX3N5bmNfYWxpcGF5X2NvbnRhY3Rfc3RhdGU="), false) + ",sign=" + sharedPreferences.getBoolean("has_signed_contract", false));
            if (iPayTaskResult == null) {
                return true;
            }
            IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction(ACTION_NOTIFY_PAY_RESULT);
            this.mActivity.registerReceiver(new BroadcastReceiver() { // from class: com.nearme.platform.opensdk.pay.PayTask.5
                @Override // android.content.BroadcastReceiver
                public void onReceive(Context context, Intent intent) {
                    try {
                        PayTask.this.mActivity.unregisterReceiver(this);
                        PayResponse payResponse = PayResponse.parse(intent.getStringExtra("response"));
                        if (payResponse == null) {
                            iPayTaskResult.onTaskResult(2002, "结果未知");
                        } else {
                            iPayTaskResult.onTaskResult(payResponse.mErrorCode, payResponse.mMsg);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }, intentFilter);
            doTicketToQueryApaySignState();
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Not support : " + e.getMessage());
            return false;
        }
    }

    /* JADX WARN: Code duplicated, block: B:14:0x0050 A[PHI: r4
  0x0050: PHI (r4v15 java.lang.String) = (r4v1 java.lang.String), (r4v14 java.lang.String), (r4v0 java.lang.String) binds: [B:66:0x0120, B:22:0x0089, B:13:0x004e] A[DONT_GENERATE, DONT_INLINE]] */
    public boolean checkParamsValid(PayRequest payRequest) {
        Matcher matcher = Pattern.compile("^(([1-9]{1}\\d*)|([0]{1}))(\\.(\\d){0,2})?$").matcher(new BigDecimal(Double.toString(payRequest.mAmount)).toPlainString());
        boolean z = false;
        String str = "mAmount should >= 0.01";
        if (TextUtils.isEmpty(this.mPayRequest.mCountryCode)) {
            str = "mCountryCode is null";
        } else if (TextUtils.isEmpty(this.mPayRequest.mCurrencyCode)) {
            str = "mCurrencyCode is null";
        } else if (!matcher.matches()) {
            if (2 == payRequest.mAutoRenew && "CN".equalsIgnoreCase(this.mPayRequest.mCountryCode)) {
                z = true;
            }
        } else if (("CN".equalsIgnoreCase(this.mPayRequest.mCountryCode) && payRequest.mAmount > 9999.99d) || payRequest.mAmount < 0.01d) {
            str = String.format("mAmount should >= %s and <= %s", Double.valueOf(0.01d), Double.valueOf(9999.99d));
            if (2 == payRequest.mAutoRenew) {
                z = true;
            }
        } else if (TextUtils.isEmpty(payRequest.mPartnerId)) {
            str = "mPartnerId is null";
        } else if (TextUtils.isEmpty(payRequest.mNotifyUrl)) {
            str = "mNotifyUrl is null";
        } else if (TextUtils.isEmpty(payRequest.mPackageName)) {
            str = "mPackageName is null";
        } else if (TextUtils.isEmpty(payRequest.mAppVersion)) {
            str = "mAppVersion is null";
        } else if (TextUtils.isEmpty(payRequest.mCurrencyName)) {
            str = "mCurrencyName is null";
        } else if (TextUtils.isEmpty(payRequest.mSource)) {
            str = "mSource is null";
        } else if (TextUtils.isEmpty(payRequest.mProductName)) {
            str = "mProductName is null";
        } else if (payRequest.mProductName.length() > 40) {
            str = "mProductName is too long";
        } else if (payRequest.mProductDesc.length() > 120) {
            str = "mProductDesc is too long";
        } else if (payRequest.mType == 0 || payRequest.mType == 1 || payRequest.mType == 2) {
            if (payRequest.mType == 1) {
                if (TextUtils.isEmpty(payRequest.mPartnerOrder)) {
                    str = "if mType is 1，you should set mPartnerOrder";
                } else if (TextUtils.isEmpty(payRequest.mSign)) {
                    str = "if mType is 1，you should set mSign";
                }
            }
            str = "";
            z = true;
        } else {
            str = "mType can only be 0、1、2";
        }
        Log.w(TAG, "isValid=" + z + ",tipString=" + str);
        if (!z) {
            Toast.makeText(this.mActivity.getApplicationContext(), str, 1).show();
            StatistcsUpdataUtil.dialogShow(payRequest, StatistcsUpdataUtil.EVENT_ID_SDK_PARAMS_ERROR);
        }
        return z;
    }

    public boolean checkNearmeSupport() {
        if (Utils.hasInstalledPayApk(this.mActivity)) {
            return true;
        }
        showInstallDialog();
        return false;
    }

    /* JADX WARN: Code duplicated, block: B:41:0x008e A[Catch: Exception -> 0x0071, TRY_ENTER, TRY_LEAVE, TryCatch #8 {Exception -> 0x0071, blocks: (B:21:0x006d, B:41:0x008e), top: B:62:0x0025 }] */
    /* JADX WARN: Code duplicated, block: B:57:0x009d A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:65:? A[RETURN, SYNTHETIC] */
    boolean shouldUpdateApk() throws Throwable {
        InputStream inputStreamOpen;
        DataInputStream dataInputStream;
        int i;
        try {
            inputStreamOpen = this.mActivity.getAssets().open("opay_version");
        } catch (IOException unused) {
            inputStreamOpen = null;
        }
        String str = Utils.hasInstalledFinShellPayApk(this.mActivity) ? Constants.FIN_SHELL_PAY_PKG_NAME : Constants.NEAR_ME_PAY_PKG_NAME;
        int versionCode = Utils.getVersionCode(this.mActivity, str);
        boolean z = false;
        try {
            try {
                dataInputStream = new DataInputStream(inputStreamOpen);
                try {
                    try {
                        i = dataInputStream.readInt();
                        try {
                            int i2 = dataInputStream.readInt();
                            int i3 = dataInputStream.readInt();
                            Log.w(TAG, "versionToInstall=" + i + ",netGameMinVersion=" + i2 + ",singleNameMinVersion=" + i3);
                            if (!this.mPayRequest.mIsSinglePay ? !(versionCode >= i2 || versionCode >= i) : !(versionCode >= i3 || versionCode >= i)) {
                                z = true;
                            }
                            dataInputStream.close();
                        } catch (Exception unused2) {
                            if (i != -1 && versionCode < i) {
                                z = true;
                            }
                            if (dataInputStream != null) {
                                dataInputStream.close();
                            }
                            if ("CN".equals(this.mPayRequest.mCountryCode)) {
                                return z;
                            }
                            try {
                                return !this.mActivity.getPackageManager().getApplicationInfo(str, 128).metaData.getBoolean("isSupportExpPay");
                            } catch (Exception e) {
                                e.printStackTrace();
                                return z;
                            }
                        }
                    } catch (Exception unused3) {
                        i = -1;
                        if (i != -1) {
                            z = true;
                        }
                        if (dataInputStream != null) {
                            dataInputStream.close();
                        }
                        if ("CN".equals(this.mPayRequest.mCountryCode)) {
                            return !this.mActivity.getPackageManager().getApplicationInfo(str, 128).metaData.getBoolean("isSupportExpPay");
                        }
                        return z;
                    }
                    if ("CN".equals(this.mPayRequest.mCountryCode)) {
                        return !this.mActivity.getPackageManager().getApplicationInfo(str, 128).metaData.getBoolean("isSupportExpPay");
                    }
                    return z;
                } catch (Throwable th) {
                    th = th;
                    if (dataInputStream != null) {
                        try {
                            dataInputStream.close();
                        } catch (Exception e2) {
                            e2.printStackTrace();
                        }
                    }
                    throw th;
                }
            } catch (Exception unused4) {
                dataInputStream = null;
            } catch (Throwable th2) {
                th = th2;
                dataInputStream = null;
            }
        } catch (Exception e3) {
            e3.printStackTrace();
        }
    }

    public boolean supportSinglePayStartup() {
        List<ResolveInfo> listQueryIntentActivities = this.mActivity.getPackageManager().queryIntentActivities(new Intent(SINGLE_PAY_STARTUP_ACTION), 65536);
        return listQueryIntentActivities != null && listQueryIntentActivities.size() > 0;
    }

    public boolean singleVersionCheck() {
        InputStream inputStreamOpen;
        int i;
        try {
            inputStreamOpen = this.mActivity.getAssets().open("opay_version");
        } catch (IOException unused) {
            inputStreamOpen = null;
        }
        boolean z = false;
        if (inputStreamOpen != null) {
            DataInputStream dataInputStream = new DataInputStream(inputStreamOpen);
            int versionCode = Utils.getVersionCode(this.mActivity, Utils.hasInstalledFinShellPayApk(this.mActivity) ? Constants.FIN_SHELL_PAY_PKG_NAME : Constants.NEAR_ME_PAY_PKG_NAME);
            try {
                try {
                    try {
                        i = dataInputStream.readInt();
                        try {
                            int i2 = dataInputStream.readInt();
                            int i3 = dataInputStream.readInt();
                            if (!this.mPayRequest.mIsSinglePay ? !(versionCode >= i2 || versionCode >= i) : !(versionCode >= i3 || versionCode >= i)) {
                                z = true;
                            }
                            dataInputStream.close();
                        } catch (IOException unused2) {
                            if (-1 != i && (!this.mPayRequest.mIsSinglePay ? versionCode < i : versionCode < i)) {
                                z = true;
                            }
                            dataInputStream.close();
                        }
                    } catch (IOException unused3) {
                        i = -1;
                    }
                } catch (Throwable th) {
                    try {
                        dataInputStream.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    throw th;
                }
            } catch (IOException e2) {
                e2.printStackTrace();
            }
        }
        return !z;
    }

    private boolean doTickerWithoutNoting() {
        Intent intent = new Intent(getPayAction());
        Bundle bundle = new Bundle();
        intent.setPackage(Utils.hasInstalledFinShellPayApk(this.mActivity) ? Constants.FIN_SHELL_PAY_PKG_NAME : Constants.NEAR_ME_PAY_PKG_NAME);
        intent.putExtra("jump_plugin_id", "1001");
        bundle.putString("payParams", this.mPayRequest.convert());
        bundle.putInt("operate_type", 4);
        intent.putExtras(bundle);
        Log.i(PayTask.class.getSimpleName(), "theme_value : " + this.mThemeValue);
        int i = this.mThemeValue;
        if (i != -1) {
            intent.putExtra("theme_value", i);
        }
        this.mActivity.startService(intent);
        return true;
    }

    private boolean doTicketToQueryApaySignState() {
        Intent intent = new Intent(getPayAction());
        Bundle bundle = new Bundle();
        intent.setPackage(Utils.hasInstalledFinShellPayApk(this.mActivity) ? Constants.FIN_SHELL_PAY_PKG_NAME : Constants.NEAR_ME_PAY_PKG_NAME);
        intent.putExtra("jump_plugin_id", "1001");
        bundle.putString("payParams", this.mPayRequest.convert());
        bundle.putInt("operate_type", 5);
        intent.putExtras(bundle);
        Log.i(PayTask.class.getSimpleName(), "theme_value : " + this.mThemeValue);
        int i = this.mThemeValue;
        if (i != -1) {
            intent.putExtra("theme_value", i);
        }
        this.mActivity.startService(intent);
        return true;
    }

    public static boolean isSupportARenew(Context context) {
        return Utils.getPayApkVersionCode(context) >= 160 && Utils.isAppInstalled(context, Utils.getDecodeString("Y29tLmVnLmFuZHJvaWQuQWxpcGF5R3Bob25l"));
    }

    public static boolean isSupportWechatRenew(Context context) {
        return Utils.getPayApkVersionCode(context) >= 161 && Utils.isAppInstalled(context, AodConstants.PACKAGE_NAME_MM);
    }

    public static boolean isSupportWechatQRCode(Context context) {
        return Utils.getPayApkVersionCode(context) >= 161 && Utils.getMMApiLevel(context) >= 8;
    }

    public static void openWechatQRCode(Context context) {
        Intent intent = new Intent(ACTION_QRCODE);
        intent.putExtra(EXTRA_CHANNEL, CHANNEL_WECHAT);
        intent.putExtra(EXTRA_PKG_NAME, context.getPackageName());
        if (!(context instanceof Activity)) {
            intent.addFlags(268435456);
        }
        context.startActivity(intent);
    }

    public void installApkFromNet(final Context context, final String str) {
        final DownloadHintDialog downloadHintDialog = new DownloadHintDialog(context);
        downloadHintDialog.setHint("CN".equals(this.mPayRequest.mCountryCode) ? LanUtils.CN.HINT_DOWNLOAD : LanUtils.US.HINT_DOWNLOAD);
        downloadHintDialog.setLeftBtnText("CN".equals(this.mPayRequest.mCountryCode) ? LanUtils.CN.CANCEL : LanUtils.US.CANCEL);
        "CN".equals(this.mPayRequest.mCountryCode);
        downloadHintDialog.setRightBtnText(LanUtils.CN.DOWNLOAD);
        downloadHintDialog.setBottomBtnClickedListener(new OnBottomBtnClickListener() { // from class: com.nearme.platform.opensdk.pay.PayTask.6
            @Override // com.nearme.platform.opensdk.pay.download.dialog.OnBottomBtnClickListener
            public void rightBtnClicked() {
                downloadHintDialog.dimiss();
                if (!Utils.isNetworkAvailable(context)) {
                    Toast.makeText(context.getApplicationContext(), "CN".equals(PayTask.this.mPayRequest.mCountryCode) ? LanUtils.CN.HINT_NO_NET : LanUtils.US.HINT_NO_NET, 1).show();
                    return;
                }
                if (!Utils.isWifi(context)) {
                    final DownloadHintDialog downloadHintDialog2 = new DownloadHintDialog(context);
                    downloadHintDialog2.setHint("CN".equals(PayTask.this.mPayRequest.mCountryCode) ? LanUtils.CN.HINT_GPRS : LanUtils.US.HINT_GPRS);
                    downloadHintDialog2.setLeftBtnText("CN".equals(PayTask.this.mPayRequest.mCountryCode) ? LanUtils.CN.CANCEL : LanUtils.US.CANCEL);
                    "CN".equals(PayTask.this.mPayRequest.mCountryCode);
                    downloadHintDialog2.setRightBtnText(LanUtils.CN.DOWNLOAD);
                    downloadHintDialog2.setBottomBtnClickedListener(new OnBottomBtnClickListener() { // from class: com.nearme.platform.opensdk.pay.PayTask.6.1
                        @Override // com.nearme.platform.opensdk.pay.download.dialog.OnBottomBtnClickListener
                        public void rightBtnClicked() {
                            new DownloadManager(context, str, PayTask.this.mPayTaskResult).start();
                            downloadHintDialog2.dimiss();
                            PayTask.this.notifyAppInstallOrUpdate(PayTask.RESULT_CODE_IU_APP);
                        }

                        @Override // com.nearme.platform.opensdk.pay.download.dialog.OnBottomBtnClickListener
                        public void leftBtnClicked() {
                            downloadHintDialog2.dimiss();
                            PayTask.this.notifyAppInstallOrUpdate(PayTask.RESULT_CODE_UPDATE_CANCEL);
                        }
                    });
                    downloadHintDialog2.show();
                    return;
                }
                new DownloadManager(context, str, PayTask.this.mPayTaskResult).start();
                PayTask.this.notifyAppInstallOrUpdate(PayTask.RESULT_CODE_IU_APP);
            }

            @Override // com.nearme.platform.opensdk.pay.download.dialog.OnBottomBtnClickListener
            public void leftBtnClicked() {
                downloadHintDialog.dimiss();
                PayTask.this.notifyAppInstallOrUpdate(PayTask.RESULT_CODE_UPDATE_CANCEL);
            }
        });
        downloadHintDialog.show();
    }

    private String getPayAction() {
        return Utils.hasInstalledFinShellPayApk(this.mActivity) ? HOST_BACKGROUND_CALL_ACTION_SERVICE_FIN_SHELL : Utils.getDecodeString(HOST_BACKGROUND_CALL_ACTION_SERVICE);
    }

    @Override // com.nearme.platform.opensdk.pay.download.DownloadManager.DownloadCallback
    public void downloadSuccess() {
        StatistcsUpdataUtil.dialogShow(this.mPayRequest, StatistcsUpdataUtil.EVENT_ID_SDK_DOWNLOAD_SUCCESS);
    }

    class AppReceiver extends BroadcastReceiver {
        AppReceiver() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (intent.getAction().equals("android.intent.action.PACKAGE_ADDED") || intent.getAction().equals("android.intent.action.PACKAGE_REPLACED")) {
                String strSubstring = intent.getDataString().substring(8);
                if (strSubstring.contains(Constants.NEAR_ME_PAY_PKG_NAME) || strSubstring.contains(Constants.FIN_SHELL_PAY_PKG_NAME)) {
                    Log.e("AppReceiver", "支付安装成功");
                    StatistcsUpdataUtil.dialogShow(PayTask.this.mPayRequest, StatistcsUpdataUtil.EVENT_ID_SDK_INSTALL_SUCCESS);
                    PayTask.this.mActivity.unregisterReceiver(this);
                }
            }
        }
    }

    public static boolean isSupportExchangeRate(Context context) {
        return Utils.getPayApkVersionCode(context) >= 203;
    }

    public static boolean isSupportFullAndReducedCoupon(Context context) {
        return Utils.getPayApkVersionCode(context) >= 203;
    }

    public static boolean isSupportDiscountCoupon(Context context) {
        return Utils.getPayApkVersionCode(context) >= 211;
    }

    public static boolean isSupportAppota(Context context) {
        return Utils.getPayApkVersionCode(context) >= 2081;
    }

    public void showOptionalUpdateDialog(Context context, String str, CancelListener cancelListener, String str2, String str3, String str4, UpdateDialogType updateDialogType) {
        NearMePayDialog nearMePayDialogCreateTwoBtnDialog = NearMePayDialog.createTwoBtnDialog(context, str2, str3, str4, getCancelListener(cancelListener, updateDialogType, str), getUpdateListener(updateDialogType, str));
        this.isForce = false;
        nearMePayDialogCreateTwoBtnDialog.show();
    }

    public void showForcedUpdateDialog(Context context, String str, String str2, String str3, UpdateDialogType updateDialogType) {
        NearMePayDialog nearMePayDialogCreate = new NearMePayDialog.Builder(context).setTitle(str2).setCancelable(false).setSingleButton(str3, getUpdateListener(updateDialogType, str)).create();
        this.isForce = true;
        nearMePayDialogCreate.show();
    }

    private NearMePayDialog.OnClickListener getUpdateListener(final UpdateDialogType updateDialogType, final String str) {
        return new NearMePayDialog.OnClickListener() { // from class: com.nearme.platform.opensdk.pay.PayTask.7
            @Override // com.nearme.platform.opensdk.pay.download.dialog.NearMePayDialog.OnClickListener
            public void onClick(int i) {
                HashMap map = new HashMap();
                map.put("type", updateDialogType.toString());
                map.put("isForce", PayTask.this.isForce ? "1" : "0");
                map.put("pkgName", str);
                StatistcsUpdataUtil.dialogShow(PayTask.this.mPayRequest, StatistcsUpdataUtil.EVENT_ID_SDK_CHECK_DIALOG_NEXT, map);
                PayTask.this.goUpdate();
            }
        };
    }

    public void goUpdate() {
        if (MarketDownloadHelper.jumpMarketItemDetail(this.mActivity, Constants.NEAR_ME_PAY_PKG_NAME)) {
            StatistcsUpdataUtil.dialogShow(this.mPayRequest, StatistcsUpdataUtil.EVENT_ID_SDK_DOWNLOAD_STORE);
            return;
        }
        DownloadManager downloadManager = new DownloadManager(this.mActivity, this.mPayRequest.mCountryCode, this.mPayTaskResult);
        downloadManager.setDownloadCallback(this);
        downloadManager.start();
        StatistcsUpdataUtil.dialogShow(this.mPayRequest, StatistcsUpdataUtil.EVENT_ID_SDK_DOWNLOAD);
    }

    private NearMePayDialog.OnClickListener getCancelListener(final CancelListener cancelListener, final UpdateDialogType updateDialogType, final String str) {
        return new NearMePayDialog.OnClickListener() { // from class: com.nearme.platform.opensdk.pay.PayTask.8
            @Override // com.nearme.platform.opensdk.pay.download.dialog.NearMePayDialog.OnClickListener
            public void onClick(int i) {
                CancelListener cancelListener2 = cancelListener;
                if (cancelListener2 != null) {
                    cancelListener2.onCancel();
                    HashMap map = new HashMap();
                    map.put("type", updateDialogType.toString());
                    map.put("pgkName", str);
                    StatistcsUpdataUtil.dialogShow(PayTask.this.mPayRequest, StatistcsUpdataUtil.EVENT_ID_SDK_CHECK_DIALOG_CANCEL, map);
                }
            }
        };
    }
}
