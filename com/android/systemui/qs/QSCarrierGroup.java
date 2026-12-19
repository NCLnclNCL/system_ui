package com.android.systemui.qs;

import android.content.Context;
import android.content.Intent;
import android.telephony.SubscriptionManager;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import androidx.annotation.VisibleForTesting;
import com.android.keyguard.CarrierTextController;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.statusbar.policy.NetworkController;
import com.android.systemui.util.InjectionInflationController;
import com.coloros.common.util.ResourceUtil;
import javax.inject.Inject;
import javax.inject.Named;

/* JADX INFO: loaded from: classes2.dex */
public class QSCarrierGroup extends LinearLayout implements CarrierTextController.CarrierTextCallback, NetworkController.SignalCallback, View.OnClickListener {
    private static final int SIM_SLOTS = 3;
    private static final String TAG = "QSCarrierGroup";
    private ActivityStarter mActivityStarter;
    private View[] mCarrierDividers;
    private QSCarrier[] mCarrierGroups;
    private CarrierTextController mCarrierTextController;
    private final CellSignalState[] mInfos;
    private boolean mListening;
    private final NetworkController mNetworkController;

    @Inject
    public QSCarrierGroup(@Named(InjectionInflationController.VIEW_CONTEXT) Context context, AttributeSet attributeSet, NetworkController networkController, ActivityStarter activityStarter) {
        super(context, attributeSet);
        this.mCarrierDividers = new View[2];
        this.mCarrierGroups = new QSCarrier[3];
        this.mInfos = new CellSignalState[3];
        this.mNetworkController = networkController;
        this.mActivityStarter = activityStarter;
    }

    @VisibleForTesting
    public QSCarrierGroup(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, (NetworkController) Dependency.get(NetworkController.class), (ActivityStarter) Dependency.get(ActivityStarter.class));
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (view.isVisibleToUser()) {
            this.mActivityStarter.postStartActivityDismissingKeyguard(new Intent("android.settings.WIRELESS_SETTINGS"), 0);
        }
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mCarrierGroups[0] = (QSCarrier) findViewById(R.id.carrier1);
        this.mCarrierGroups[1] = (QSCarrier) findViewById(R.id.carrier2);
        this.mCarrierGroups[2] = (QSCarrier) findViewById(R.id.carrier3);
        this.mCarrierDividers[0] = findViewById(R.id.qs_carrier_divider1);
        this.mCarrierDividers[1] = findViewById(R.id.qs_carrier_divider2);
        for (int i = 0; i < 3; i++) {
            this.mInfos[i] = new CellSignalState();
            this.mCarrierGroups[i].setOnClickListener(this);
        }
        this.mCarrierTextController = new CarrierTextController(this.mContext, this.mContext.getString(ResourceUtil.android_string_kg_text_message_separator), false, false);
        setImportantForAccessibility(1);
    }

    public void setListening(boolean z) {
        if (z == this.mListening) {
            return;
        }
        this.mListening = z;
        updateListeners();
    }

    @Override // android.view.ViewGroup, android.view.View
    @VisibleForTesting
    public void onDetachedFromWindow() {
        setListening(false);
        super.onDetachedFromWindow();
    }

    private void updateListeners() {
        if (this.mListening) {
            if (this.mNetworkController.hasVoiceCallingFeature()) {
                this.mNetworkController.addCallback((NetworkController.SignalCallback) this);
            }
            this.mCarrierTextController.setListening(this);
        } else {
            this.mNetworkController.removeCallback((NetworkController.SignalCallback) this);
            this.mCarrierTextController.setListening(null);
        }
    }

    private void handleUpdateState() {
        int i = 0;
        for (int i2 = 0; i2 < 3; i2++) {
            this.mCarrierGroups[i2].updateState(this.mInfos[i2]);
        }
        this.mCarrierDividers[0].setVisibility((this.mInfos[0].visible && this.mInfos[1].visible) ? 0 : 8);
        View view = this.mCarrierDividers[1];
        if ((!this.mInfos[1].visible || !this.mInfos[2].visible) && (!this.mInfos[0].visible || !this.mInfos[2].visible)) {
            i = 8;
        }
        view.setVisibility(i);
    }

    @VisibleForTesting
    protected int getSlotIndex(int i) {
        return SubscriptionManager.getSlotIndex(i);
    }

    @Override // com.android.keyguard.CarrierTextController.CarrierTextCallback
    public void updateCarrierInfo(CarrierTextController.CarrierTextCallbackInfo carrierTextCallbackInfo) {
        if (carrierTextCallbackInfo.airplaneMode) {
            setVisibility(8);
        } else {
            setVisibility(0);
            if (carrierTextCallbackInfo.anySimReady) {
                boolean[] zArr = new boolean[3];
                if (carrierTextCallbackInfo.listOfCarriers.length == carrierTextCallbackInfo.subscriptionIds.length) {
                    for (int i = 0; i < 3 && i < carrierTextCallbackInfo.listOfCarriers.length; i++) {
                        int slotIndex = getSlotIndex(carrierTextCallbackInfo.subscriptionIds[i]);
                        if (slotIndex >= 3) {
                            Log.w(TAG, "updateInfoCarrier - slot: " + slotIndex);
                        } else if (slotIndex == -1) {
                            Log.e(TAG, "Invalid SIM slot index for subscription: " + carrierTextCallbackInfo.subscriptionIds[i]);
                        } else {
                            this.mInfos[slotIndex].visible = true;
                            zArr[slotIndex] = true;
                            this.mCarrierGroups[slotIndex].setCarrierText(carrierTextCallbackInfo.listOfCarriers[i].toString().trim());
                            this.mCarrierGroups[slotIndex].setVisibility(0);
                        }
                    }
                    for (int i2 = 0; i2 < 3; i2++) {
                        if (!zArr[i2]) {
                            this.mInfos[i2].visible = false;
                            this.mCarrierGroups[i2].setVisibility(8);
                        }
                    }
                } else {
                    Log.e(TAG, "Carrier information arrays not of same length");
                }
            } else {
                this.mInfos[0].visible = false;
                this.mCarrierGroups[0].setCarrierText(carrierTextCallbackInfo.carrierText);
                this.mCarrierGroups[0].setVisibility(0);
                for (int i3 = 1; i3 < 3; i3++) {
                    this.mInfos[i3].visible = false;
                    this.mCarrierGroups[i3].setCarrierText("");
                    this.mCarrierGroups[i3].setVisibility(8);
                }
            }
        }
        handleUpdateState();
    }

    @Override // com.android.systemui.statusbar.policy.NetworkController.SignalCallback
    public void setMobileDataIndicators(NetworkController.IconState iconState, NetworkController.IconState iconState2, int i, int i2, boolean z, boolean z2, int i3, String str, String str2, boolean z3, int i4, boolean z4) {
        int slotIndex = getSlotIndex(i4);
        if (slotIndex >= 3) {
            Log.w(TAG, "setMobileDataIndicators - slot: " + slotIndex);
            return;
        }
        if (slotIndex == -1) {
            Log.e(TAG, "Invalid SIM slot index for subscription: " + i4);
            return;
        }
        this.mInfos[slotIndex].visible = iconState.visible;
        this.mInfos[slotIndex].mobileSignalIconId = iconState.icon;
        this.mInfos[slotIndex].contentDescription = iconState.contentDescription;
        CellSignalState[] cellSignalStateArr = this.mInfos;
        cellSignalStateArr[slotIndex].typeContentDescription = str;
        cellSignalStateArr[slotIndex].roaming = z4;
        handleUpdateState();
    }

    @Override // com.android.systemui.statusbar.policy.NetworkController.SignalCallback
    public void setNoSims(boolean z, boolean z2) {
        if (z) {
            for (int i = 0; i < 3; i++) {
                this.mInfos[i].visible = false;
            }
        }
        handleUpdateState();
    }

    static final class CellSignalState {
        String contentDescription;
        int mobileSignalIconId;
        boolean roaming;
        String typeContentDescription;
        boolean visible;

        CellSignalState() {
        }
    }
}
