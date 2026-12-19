package com.coloros.customize.systemui.qs.tiles;

import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.telecom.TelecomManager;
import com.android.systemui.R;
import com.coloros.common.util.LogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class ColorAirplaneModeTileEx {
    private static final String AIRPLANEMODE_CONFIRM_ACTION = "coloros.intent.action.AIRPLANEMODE_CONFIRM";
    private static final String PERMISSION_OPPO_COMPONENT_SAFE = "oppo.permission.OPPO_COMPONENT_SAFE";
    private static ColorAirplaneModeTileEx sInstance;
    protected final String TAG = "ColorAirplaneModeTileEx";
    private AlertDialog mAirplaneDialog = null;
    private final BroadcastReceiver mAirplaneModeBroadcastReceiver = new BroadcastReceiver() { // from class: com.coloros.customize.systemui.qs.tiles.ColorAirplaneModeTileEx.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (intent.getAction() == null || !intent.getAction().equals(ColorAirplaneModeTileEx.AIRPLANEMODE_CONFIRM_ACTION)) {
                return;
            }
            LogUtil.normal(LogUtil.TAG_STATUSBAR, "ColorAirplaneModeTileEx", "onReceive AIRPLANEMODE_CONFIRM_ACTION");
            if (ColorAirplaneModeTileEx.this.mAirplaneDialog == null) {
                ColorAirplaneModeTileEx colorAirplaneModeTileEx = ColorAirplaneModeTileEx.this;
                colorAirplaneModeTileEx.initDialog(colorAirplaneModeTileEx.mContext);
            }
            ColorAirplaneModeTileEx.this.mAirplaneDialog.show();
        }
    };
    private Context mContext;
    private TelecomManager mTelecomManager;

    public static synchronized ColorAirplaneModeTileEx getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new ColorAirplaneModeTileEx(context);
        }
        return sInstance;
    }

    private ColorAirplaneModeTileEx(Context context) {
        this.mTelecomManager = (TelecomManager) context.getSystemService("telecom");
        this.mContext = context;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initDialog(Context context) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context, 201523207);
        AirplaneModeDialogClickListener airplaneModeDialogClickListener = new AirplaneModeDialogClickListener();
        builder.setPositiveButton(R.string.coloros_customize_airplane_mode_dialog_continue, airplaneModeDialogClickListener).setNegativeButton(R.string.coloros_customize_airplane_mode_dialog_cancel, airplaneModeDialogClickListener).setMessage(R.string.coloros_customize_airplane_mode_dialog).setTitle(R.string.oppo_alert_dialog_title_tips);
        this.mAirplaneDialog = builder.create();
        this.mAirplaneDialog.setCancelable(false);
        this.mAirplaneDialog.setCanceledOnTouchOutside(false);
        if (this.mAirplaneDialog.getWindow() != null) {
            this.mAirplaneDialog.getWindow().setType(2014);
        }
    }

    private final class AirplaneModeDialogClickListener implements DialogInterface.OnClickListener {
        private AirplaneModeDialogClickListener() {
        }

        @Override // android.content.DialogInterface.OnClickListener
        public void onClick(DialogInterface dialogInterface, int i) {
            if (-1 == i) {
                ColorAirplaneModeTileEx.this.setEnabled(true);
            } else {
                ColorAirplaneModeTileEx.this.setEnabled(false);
            }
            ColorAirplaneModeTileEx.this.dismiss();
        }
    }

    public boolean showDialog() {
        if (!isInCall()) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, "ColorAirplaneModeTileEx", "showDialog not inCall");
            return false;
        }
        if (this.mAirplaneDialog == null) {
            initDialog(this.mContext);
        }
        this.mAirplaneDialog.show();
        return true;
    }

    public void dismiss() {
        AlertDialog alertDialog = this.mAirplaneDialog;
        if (alertDialog != null) {
            alertDialog.dismiss();
            this.mAirplaneDialog = null;
        }
    }

    private boolean isInCall() {
        try {
            return this.mTelecomManager.isInCall();
        } catch (SecurityException unused) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, "ColorAirplaneModeTileEx", "isInCall SecurityException!");
            return false;
        }
    }

    public void registerReceiver() {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(AIRPLANEMODE_CONFIRM_ACTION);
        this.mContext.registerReceiver(this.mAirplaneModeBroadcastReceiver, intentFilter, "oppo.permission.OPPO_COMPONENT_SAFE", null);
    }

    public void unregisterReceiver() {
        this.mContext.unregisterReceiver(this.mAirplaneModeBroadcastReceiver);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setEnabled(boolean z) {
        ConnectivityManager connectivityManager = (ConnectivityManager) this.mContext.getSystemService("connectivity");
        if (connectivityManager != null) {
            connectivityManager.setAirplaneMode(z);
        }
        LogUtil.normal(LogUtil.TAG_STATUSBAR, "ColorAirplaneModeTileEx", "set Airplane mode enabled  " + z);
    }
}
