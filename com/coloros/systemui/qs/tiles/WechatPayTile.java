package com.coloros.systemui.qs.tiles;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.widget.Button;
import com.android.systemui.R;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSHost;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.AppInfoUtil;
import com.nearme.platform.opensdk.pay.PayTask;
import javax.inject.Inject;

/* JADX INFO: loaded from: classes2.dex */
public class WechatPayTile extends QSTileImpl<QSTile.BooleanState> {
    private static final String ACTION_QRCODE = "com.nearme.pay.qrcode";
    private static final String CHANNEL_WECHAT = "wxpay";
    private static final String EXTRA_CHANNEL = "extra_channel";
    private static final String EXTRA_PKG_NAME = "extra_pkg_name";
    private static final String WEIXIN_PACKAGE_NAME = "com.tencent.mm";
    private final ActivityStarter mActivityStarter;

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
    public WechatPayTile(QSHost qSHost, ActivityStarter activityStarter) {
        super(qSHost);
        this.mActivityStarter = activityStarter;
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public QSTile.BooleanState newTileState() {
        return new QSTile.BooleanState();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public CharSequence getTileLabel() {
        return this.mContext.getString(R.string.state_button_weixinpay);
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleClick() {
        openWeiXinPay();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleLongClick() {
        handleClick();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public boolean isAvailable() {
        return AppInfoUtil.isPackageExist(this.mContext, "com.tencent.mm") && PayTask.isSupportWechatQRCode(this.mContext) && !FeatureOption.isOppoVersionExp();
    }

    private void openWeiXinPay() {
        if (PayTask.isSupportWechatQRCode(this.mContext)) {
            this.mActivityStarter.postStartActivityDismissingKeyguard(openWechatQRCode(this.mContext), 0);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleUpdateState(QSTile.BooleanState booleanState, Object obj) {
        booleanState.label = this.mHost.getContext().getString(R.string.state_button_weixinpay);
        booleanState.value = true;
        booleanState.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_wechat_pay_inactive);
        booleanState.contentDescription = this.mContext.getString(R.string.state_button_weixinpay);
        booleanState.expandedAccessibilityClassName = Button.class.getName();
        booleanState.state = 1;
    }

    @Override // com.android.systemui.plugins.qs.QSTile
    public QSTile.Icon getDefaultIcon() {
        return QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_wechat_pay_inactive);
    }

    private Intent openWechatQRCode(Context context) {
        Intent intent = new Intent(ACTION_QRCODE);
        intent.putExtra(EXTRA_CHANNEL, CHANNEL_WECHAT);
        intent.putExtra(EXTRA_PKG_NAME, context.getPackageName());
        if (!(context instanceof Activity)) {
            intent.addFlags(268435456);
        }
        return intent;
    }
}
