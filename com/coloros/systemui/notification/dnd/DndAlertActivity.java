package com.coloros.systemui.notification.dnd;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.UserHandle;
import android.provider.Settings;
import android.view.Window;
import android.view.WindowManager;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.qs.tiles.DndTile;
import com.android.systemui.statusbar.policy.ConfigurationController;
import com.color.compat.view.WindowManagerNative;
import com.color.support.widget.ColorSecurityAlertDialog;

/* JADX INFO: loaded from: classes2.dex */
public class DndAlertActivity extends Activity implements ConfigurationController.ConfigurationListener {
    private Context mContext;
    private float mDimAmount = 0.4f;
    private ColorSecurityAlertDialog mSecurityDialog;

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.mContext = this;
        ConfigurationController configurationController = (ConfigurationController) Dependency.get(ConfigurationController.class);
        if (configurationController != null) {
            configurationController.addCallback(this);
        }
        displayDialog();
    }

    private void displayDialog() {
        ColorSecurityAlertDialog.Builder builder = new ColorSecurityAlertDialog.Builder(this);
        this.mSecurityDialog = builder.setTitle(R.string.dnd_notice_warning_title).setMessage(R.string.dnd_setting_warning_new).setChecked(true).setHasCheckBox(true).setShowStatementText(false).setNegativeString(R.string.dnd_warning_cancel).setPositiveString(R.string.dnd_warning_setting_on).setOnSelectedListener(new ColorSecurityAlertDialog.OnSelectedListener() { // from class: com.coloros.systemui.notification.dnd.DndAlertActivity.1
            @Override // com.color.support.widget.ColorSecurityAlertDialog.OnSelectedListener
            public void onSelected(int i, boolean z) {
                if (i == -2) {
                    DndAlertActivity.this.dismiss();
                    DndAlertActivity.this.finish();
                } else {
                    if (i != -1) {
                        return;
                    }
                    if (z) {
                        if (ActivityManager.getCurrentUser() != 0) {
                            Settings.Secure.putIntForUser(DndAlertActivity.this.getContentResolver(), DndTile.PREFERENCE_DND_FIRST_NOTICE, 1, -2);
                        } else {
                            DndAlertActivity.this.getSharedPreferences(DndTile.PREFERENCE_DND_FIRST_NOTICE, 0).edit().putBoolean(DndTile.KEY_DONOT_SHOW_ANYMORE, true).apply();
                        }
                    }
                    DndAlertActivity.this.sendBroadcastAsUser(new Intent("action_agree_dnd"), UserHandle.CURRENT);
                    DndAlertActivity.this.dismiss();
                    DndAlertActivity.this.finish();
                }
            }
        }).create();
        builder.setShowStatementText(false);
        Dialog securityAlertDialog = builder.getSecurityAlertDialog();
        securityAlertDialog.setCancelable(false);
        Window window = securityAlertDialog.getWindow();
        window.setType(2003);
        this.mSecurityDialog.show();
        WindowManager.LayoutParams attributes = window.getAttributes();
        WindowManagerNative.LayoutParamsNative.setHomeAndMenuKeyState(attributes, WindowManagerNative.LayoutParamsNative.IGNORE_HOME_MENU_KEY);
        attributes.dimAmount = this.mDimAmount;
        window.setAttributes(attributes);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void dismiss() {
        ColorSecurityAlertDialog colorSecurityAlertDialog = this.mSecurityDialog;
        if (colorSecurityAlertDialog == null || !colorSecurityAlertDialog.isShowing()) {
            return;
        }
        this.mSecurityDialog.dismiss();
    }

    @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
    public void onUiModeChanged() {
        dismissAndShow();
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        ConfigurationController configurationController = (ConfigurationController) Dependency.get(ConfigurationController.class);
        if (configurationController != null) {
            configurationController.removeCallback(this);
        }
    }

    private void dismissAndShow() {
        ColorSecurityAlertDialog colorSecurityAlertDialog = this.mSecurityDialog;
        if (colorSecurityAlertDialog == null || !colorSecurityAlertDialog.isShowing()) {
            return;
        }
        this.mSecurityDialog.dismiss();
        finish();
        Intent intent = new Intent();
        intent.addFlags(536870912);
        intent.setClass(this.mContext, DndAlertActivity.class);
        this.mContext.startActivity(intent);
    }
}
