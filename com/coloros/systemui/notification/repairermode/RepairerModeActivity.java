package com.coloros.systemui.notification.repairermode;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import color.support.v7.app.AlertDialog;
import com.android.systemui.R;
import com.color.compat.view.WindowManagerNative;
import com.coloros.common.util.LogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class RepairerModeActivity extends Activity {
    private static final String TAG = "RepairerModeActivity";
    private Context mContext;
    private AlertDialog mDialog;
    private boolean mNightMode;

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.mNightMode = (getResources().getConfiguration().uiMode & 48) == 32;
        this.mContext = this;
        displayDialog();
    }

    private void displayDialog() {
        this.mDialog = new AlertDialog.Builder(this).setTitle(R.string.maintenance_space_exit).setNegativeButton(R.string.repair_mode_no, new DialogInterface.OnClickListener() { // from class: com.coloros.systemui.notification.repairermode.-$$Lambda$RepairerModeActivity$XKlAbLiYHsHKXN6R83Q7GcqAM0M
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                this.f$0.lambda$displayDialog$0$RepairerModeActivity(dialogInterface, i);
            }
        }).setPositiveButton(R.string.repair_mode_yes, new DialogInterface.OnClickListener() { // from class: com.coloros.systemui.notification.repairermode.-$$Lambda$RepairerModeActivity$U8H0olXHtH7Nfl_babKtCjKc7Q4
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                this.f$0.lambda$displayDialog$2$RepairerModeActivity(dialogInterface, i);
            }
        }).setCancelable(false).create();
        Window window = this.mDialog.getWindow();
        window.setType(2003);
        this.mDialog.show();
        WindowManager.LayoutParams attributes = window.getAttributes();
        WindowManagerNative.LayoutParamsNative.setHomeAndMenuKeyState(attributes, WindowManagerNative.LayoutParamsNative.IGNORE_HOME_MENU_KEY);
        window.setAttributes(attributes);
    }

    public /* synthetic */ void lambda$displayDialog$0$RepairerModeActivity(DialogInterface dialogInterface, int i) {
        dismiss();
        finish();
    }

    public /* synthetic */ void lambda$displayDialog$2$RepairerModeActivity(DialogInterface dialogInterface, int i) {
        new Thread(new Runnable() { // from class: com.coloros.systemui.notification.repairermode.-$$Lambda$RepairerModeActivity$D92zjAboiikJy4FY2wFptsca4k0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$null$1$RepairerModeActivity();
            }
        }).start();
    }

    public /* synthetic */ void lambda$null$1$RepairerModeActivity() {
        try {
            Class<?> cls = Class.forName("com.color.exfunction.ExFunctionManager");
            cls.getMethod("endRepairMode", Context.class).invoke(cls.newInstance(), this);
        } catch (Exception e) {
            LogUtil.normal(LogUtil.TAG_COMMON, TAG, "exception: " + e.getMessage());
        }
    }

    private void dismiss() {
        AlertDialog alertDialog = this.mDialog;
        if (alertDialog == null || !alertDialog.isShowing()) {
            return;
        }
        this.mDialog.dismiss();
    }

    @Override // android.app.Activity, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        boolean z = (configuration.uiMode & 48) == 32;
        if (z != this.mNightMode) {
            this.mNightMode = z;
            dismissAndShow();
        }
    }

    private void dismissAndShow() {
        AlertDialog alertDialog = this.mDialog;
        if (alertDialog == null || !alertDialog.isShowing()) {
            return;
        }
        this.mDialog.dismiss();
        finish();
        Intent intent = new Intent();
        intent.addFlags(536870912);
        intent.setClass(this.mContext, RepairerModeActivity.class);
        this.mContext.startActivity(intent);
    }
}
