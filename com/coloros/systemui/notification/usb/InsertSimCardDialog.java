package com.coloros.systemui.notification.usb;

import android.app.Activity;
import android.content.DialogInterface;
import android.os.Bundle;
import android.widget.TextView;
import color.support.v7.app.AlertDialog;
import com.android.systemui.R;

/* JADX INFO: loaded from: classes2.dex */
public class InsertSimCardDialog extends Activity {
    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        getWindow().requestFeature(1);
        AlertDialog.Builder dialogType = new AlertDialog.Builder(this, 2131886767).setDialogType(0);
        dialogType.setTitle(R.string.insert_simcard_title);
        dialogType.setMessage(R.string.insert_simcard_title_message);
        dialogType.setPositiveButton(R.string.insert_simcard_ok, new DialogInterface.OnClickListener() { // from class: com.coloros.systemui.notification.usb.InsertSimCardDialog.1
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                InsertSimCardDialog.this.finish();
            }
        });
        AlertDialog alertDialogCreate = dialogType.create();
        alertDialogCreate.show();
        ((TextView) alertDialogCreate.findViewById(android.R.id.message)).setGravity(17);
        alertDialogCreate.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.coloros.systemui.notification.usb.InsertSimCardDialog.2
            @Override // android.content.DialogInterface.OnDismissListener
            public void onDismiss(DialogInterface dialogInterface) {
                InsertSimCardDialog.this.finish();
            }
        });
    }
}
