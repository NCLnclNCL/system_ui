package com.coloros.customize.systemui.statusbar.widget;

import android.content.Context;
import android.graphics.Rect;
import android.net.ConnectivityManager;
import android.telephony.ServiceState;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.widget.TextView;
import com.android.internal.telephony.IccCardConstants;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.keyguard.KeyguardUpdateMonitorCallback;
import com.android.settingslib.WirelessUtils;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.plugins.DarkIconDispatcher;
import com.android.systemui.statusbar.AlphaOptimizedFrameLayout;
import com.android.systemui.statusbar.policy.NetworkController;
import com.android.systemui.tuner.TunerService;
import com.coloros.common.util.LogUtil;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class OperatorNameViewLayout extends AlphaOptimizedFrameLayout implements NetworkController.SignalCallback, TunerService.Tunable, DarkIconDispatcher.DarkReceiver {
    private static final String CARRIER_INFO_SWITCH_SETTINGS = "carrier_info_settings_show";
    private static final int CARRIER_NAME_DISPLAY_DEFAUT = 0;
    private static final int CARRIER_NAME_DISPLAY_NONE = -1;
    private static final String TAG = "CustomOperatorNameView";
    private final KeyguardUpdateMonitorCallback mCallback;
    private int mCarrierDisplayType;
    private boolean mKeguradShowing;
    private KeyguardUpdateMonitor mKeyguardUpdateMonitor;
    private TextView mOperatorNameView;

    public OperatorNameViewLayout(Context context) {
        this(context, null);
    }

    public OperatorNameViewLayout(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public OperatorNameViewLayout(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mKeguradShowing = false;
        this.mCallback = new KeyguardUpdateMonitorCallback() { // from class: com.coloros.customize.systemui.statusbar.widget.OperatorNameViewLayout.1
            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onKeyguardVisibilityChanged(boolean z) {
                OperatorNameViewLayout.this.mKeguradShowing = z;
                if (z) {
                    return;
                }
                OperatorNameViewLayout.this.update();
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onRefreshCarrierInfo() {
                OperatorNameViewLayout.this.update();
            }

            @Override // com.android.keyguard.KeyguardUpdateMonitorCallback
            public void onSimStateChanged(int i2, int i3, IccCardConstants.State state) {
                if (SubscriptionManager.isValidSlotIndex(i3)) {
                    OperatorNameViewLayout.this.update();
                    return;
                }
                LogUtil.internal(LogUtil.TAG_STATUSBAR, OperatorNameViewLayout.TAG, "onSimStateChanged() - slotId invalid: " + i3);
            }
        };
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mOperatorNameView = (TextView) findViewById(R.id.custom_operator_name_text);
        updateVisibility();
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.mKeyguardUpdateMonitor = KeyguardUpdateMonitor.getInstance(this.mContext);
        this.mKeyguardUpdateMonitor.lambda$registerCallback$4$KeyguardUpdateMonitor(this.mCallback);
        ((NetworkController) Dependency.get(NetworkController.class)).addCallback((NetworkController.SignalCallback) this);
        ((TunerService) Dependency.get(TunerService.class)).addTunable(this, CARRIER_INFO_SWITCH_SETTINGS);
        ((DarkIconDispatcher) Dependency.get(DarkIconDispatcher.class)).addDarkReceiver(this);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.mKeyguardUpdateMonitor.lambda$removeCallback$3$KeyguardUpdateMonitor(this.mCallback);
        ((NetworkController) Dependency.get(NetworkController.class)).removeCallback((NetworkController.SignalCallback) this);
        ((TunerService) Dependency.get(TunerService.class)).removeTunable(this);
        ((DarkIconDispatcher) Dependency.get(DarkIconDispatcher.class)).removeDarkReceiver(this);
    }

    @Override // com.android.systemui.statusbar.policy.NetworkController.SignalCallback
    public void setIsAirplaneMode(NetworkController.IconState iconState) {
        update();
    }

    @Override // com.android.systemui.tuner.TunerService.Tunable
    public void onTuningChanged(String str, String str2) {
        update();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void update() {
        if (updateVisibility()) {
            updateText();
        }
    }

    private boolean updateVisibility() {
        if (this.mKeguradShowing) {
            return false;
        }
        this.mCarrierDisplayType = ((TunerService) Dependency.get(TunerService.class)).getValue(CARRIER_INFO_SWITCH_SETTINGS, 0);
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "mCarrierDisplayType: " + this.mCarrierDisplayType);
        boolean z = this.mCarrierDisplayType != -1;
        setVisibility(z ? 0 : 8);
        boolean zIsNetworkSupported = ConnectivityManager.from(this.mContext).isNetworkSupported(0);
        boolean zIsAirplaneModeOn = WirelessUtils.isAirplaneModeOn(this.mContext);
        if (!zIsNetworkSupported || zIsAirplaneModeOn) {
            setVisibility(8);
            this.mOperatorNameView.setVisibility(8);
            return false;
        }
        if (!z) {
            this.mOperatorNameView.setVisibility(8);
        }
        return z;
    }

    private void updateText() {
        CharSequence carrierName;
        ServiceState serviceState;
        List<SubscriptionInfo> subscriptionInfo = this.mKeyguardUpdateMonitor.getSubscriptionInfo(false);
        int size = subscriptionInfo.size();
        int i = 0;
        while (true) {
            if (i >= size) {
                carrierName = null;
                break;
            }
            if (this.mCarrierDisplayType == subscriptionInfo.get(i).getSimSlotIndex()) {
                int subscriptionId = subscriptionInfo.get(i).getSubscriptionId();
                IccCardConstants.State simState = this.mKeyguardUpdateMonitor.getSimState(subscriptionId);
                carrierName = subscriptionInfo.get(i).getCarrierName();
                if (!TextUtils.isEmpty(carrierName) && simState == IccCardConstants.State.READY && (serviceState = this.mKeyguardUpdateMonitor.getServiceState(subscriptionId)) != null && serviceState.getDataRegState() == 0) {
                    break;
                }
            }
            i++;
        }
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "carrierName: " + ((Object) carrierName));
        if (TextUtils.isEmpty(carrierName)) {
            this.mOperatorNameView.setVisibility(8);
            setVisibility(8);
        } else {
            this.mOperatorNameView.setVisibility(0);
            this.mOperatorNameView.setText(carrierName);
            setVisibility(0);
        }
    }

    @Override // com.android.systemui.plugins.DarkIconDispatcher.DarkReceiver
    public void onDarkChanged(Rect rect, float f, int i) {
        this.mOperatorNameView.setTextColor(DarkIconDispatcher.getTint(rect, this, i));
    }
}
