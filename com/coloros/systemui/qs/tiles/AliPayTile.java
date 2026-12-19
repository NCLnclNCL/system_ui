package com.coloros.systemui.qs.tiles;

import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.ResolveInfo;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.RemoteException;
import android.os.UserHandle;
import android.util.Log;
import android.widget.Button;
import com.android.systemui.R;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSHost;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.AppInfoUtil;
import com.coloros.common.util.LogUtil;
import com.coloros.exsupport.alipay.IAliPayService;
import java.lang.ref.WeakReference;
import java.util.List;
import javax.inject.Inject;

/* JADX INFO: loaded from: classes2.dex */
public class AliPayTile extends QSTileImpl<QSTile.BooleanState> {
    private static final int ALIPAY_MIN_VERSION_CODE = 110;
    private static final String ALI_PACKAGE_NAME = "com.eg.android.AlipayGphone";
    private static final int DELAY_TIME = 250;
    private static final int MSG_QUICK_PAY = 100;
    private static final String TAG = "AliPayTile";
    private final ActivityStarter mActivityStarter;
    private QuickPayHanlder mHandler;
    private boolean mIsBind;
    private IAliPayService mService;
    private ServiceConnection mServiceConnection;

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public Intent getLongClickIntent() {
        return null;
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public int getMetricsCategory() {
        return 119;
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleSetListening(boolean z) {
    }

    @Inject
    public AliPayTile(QSHost qSHost, ActivityStarter activityStarter) {
        super(qSHost);
        this.mIsBind = false;
        this.mService = null;
        this.mHandler = new QuickPayHanlder(this);
        this.mServiceConnection = new ServiceConnection() { // from class: com.coloros.systemui.qs.tiles.AliPayTile.1
            @Override // android.content.ServiceConnection
            public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
                AliPayTile.this.mService = IAliPayService.Stub.asInterface(iBinder);
                if (AliPayTile.this.mIsBind || !AliPayTile.this.mClicked) {
                    return;
                }
                AliPayTile.this.mHandler.sendMessage(AliPayTile.this.mHandler.obtainMessage(100));
                AliPayTile.this.mClicked = false;
                AliPayTile.this.mIsBind = true;
            }

            @Override // android.content.ServiceConnection
            public void onServiceDisconnected(ComponentName componentName) {
                AliPayTile.this.mIsBind = false;
            }
        };
        this.mActivityStarter = activityStarter;
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public QSTile.BooleanState newTileState() {
        return new QSTile.BooleanState();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public CharSequence getTileLabel() {
        return this.mContext.getString(R.string.state_button_alipay);
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleClick() {
        openAlipay();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleLongClick() {
        handleClick();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public boolean isAvailable() {
        return AppInfoUtil.isPackageExist(this.mContext, ALI_PACKAGE_NAME) && !FeatureOption.isOppoVersionExp();
    }

    private void openAlipay() {
        this.mClicked = true;
        Intent intent = new Intent("coloror.intent.action.EXSupport.ALI_PAY");
        List<ResolveInfo> listQueryIntentServices = this.mContext.getPackageManager().queryIntentServices(intent, 0);
        if (listQueryIntentServices == null || listQueryIntentServices.size() != 1) {
            return;
        }
        ResolveInfo resolveInfo = listQueryIntentServices.get(0);
        ComponentName componentName = new ComponentName(resolveInfo.serviceInfo.packageName, resolveInfo.serviceInfo.name);
        final Intent intent2 = new Intent(intent);
        intent2.setComponent(componentName);
        this.mActivityStarter.postQSRunnableDismissingKeyguard(new Runnable() { // from class: com.coloros.systemui.qs.tiles.AliPayTile.2
            @Override // java.lang.Runnable
            public void run() {
                AliPayTile.this.mContext.bindServiceAsUser(intent2, AliPayTile.this.mServiceConnection, 1, new UserHandle(-2));
                if (AliPayTile.this.mIsBind && AliPayTile.this.mClicked) {
                    AliPayTile.this.mHandler.sendMessage(AliPayTile.this.mHandler.obtainMessage(100));
                    AliPayTile.this.mClicked = false;
                }
            }
        });
        this.mHost.collapsePanels();
    }

    private static class QuickPayHanlder extends Handler {
        private final WeakReference<AliPayTile> mAliPay;

        public QuickPayHanlder(AliPayTile aliPayTile) {
            this.mAliPay = new WeakReference<>(aliPayTile);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            AliPayTile aliPayTile = this.mAliPay.get();
            if (aliPayTile == null) {
                Log.e(AliPayTile.TAG, "week reference  error");
                return;
            }
            if (message.what != 100) {
                return;
            }
            try {
                aliPayTile.mService.setsMinVersionCodeForService(110);
                aliPayTile.mService.schemaToWalletBarcode(null);
                LogUtil.normal(LogUtil.TAG_STATUSBAR, AliPayTile.TAG, "Alipay SDK version: " + aliPayTile.mService.getVersion());
            } catch (RemoteException e) {
                LogUtil.trace(LogUtil.TAG_COMMON, AliPayTile.TAG, "exception! " + e.getMessage(), e);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleUpdateState(QSTile.BooleanState booleanState, Object obj) {
        booleanState.label = this.mHost.getContext().getString(R.string.state_button_alipay);
        booleanState.value = true;
        booleanState.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_alipay_inactive);
        booleanState.contentDescription = this.mContext.getString(R.string.state_button_alipay);
        booleanState.expandedAccessibilityClassName = Button.class.getName();
        booleanState.state = 1;
    }

    @Override // com.android.systemui.plugins.qs.QSTile
    public QSTile.Icon getDefaultIcon() {
        return QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_alipay_inactive);
    }
}
