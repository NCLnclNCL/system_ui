package com.coloros.customize.systemui.qs.tiles;

import android.content.Context;
import android.content.DialogInterface;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import color.support.v7.app.AlertDialog;
import com.android.ims.ImsManager;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.statusbar.phone.SystemUIDialog;
import com.android.systemui.statusbar.policy.LocationController;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class ColorLocationTileEx {
    private Context mContext;
    private SubscriptionManager mSubscriptionManager;
    protected final String TAG = "ColorLocationTileEx";
    private AlertDialog mDialog = null;
    private final LocationController mLocationController = (LocationController) Dependency.get(LocationController.class);

    public ColorLocationTileEx(Context context) {
        this.mContext = context;
        this.mSubscriptionManager = (SubscriptionManager) context.getSystemService("telephony_subscription_service");
    }

    private void initDialog() {
        this.mDialog = new AlertDialog.Builder(this.mContext, 2131886767).setDialogType(0).setPositiveButton(R.string.customize_qs_location_disable_ok, (DialogInterface.OnClickListener) null).setMessage(R.string.customize_qs_location_disable_message).setTitle(R.string.customize_qs_location_disable_tip).create();
        if (this.mDialog.getWindow() != null) {
            SystemUIDialog.setWindowOnTop(this.mDialog);
        }
    }

    private boolean isWfcEnabled() {
        List<SubscriptionInfo> activeSubscriptionInfoList;
        SubscriptionManager subscriptionManager = this.mSubscriptionManager;
        if (subscriptionManager == null || (activeSubscriptionInfoList = subscriptionManager.getActiveSubscriptionInfoList()) == null) {
            return false;
        }
        Iterator<SubscriptionInfo> it = activeSubscriptionInfoList.iterator();
        while (it.hasNext()) {
            if (ImsManager.getInstance(this.mContext, it.next().getSimSlotIndex()).isWfcEnabledByUser()) {
                return true;
            }
        }
        return false;
    }

    public boolean showDialog() {
        if (!isWfcEnabled() || !this.mLocationController.isLocationEnabled()) {
            return false;
        }
        initDialog();
        this.mDialog.show();
        return true;
    }
}
