package com.coloros.systemui.volume;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.media.AudioManager;
import android.view.KeyEvent;
import android.view.WindowManager;
import color.support.v7.app.AlertDialog;
import com.android.systemui.R;
import com.coloros.backup.sdk.v2.compat.LocalTransport;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.receiver.IReceiverListener;
import com.coloros.systemui.common.receiver.SystemDialogReceiver;

/* JADX INFO: loaded from: classes2.dex */
public abstract class ColorSafetyWarningDialog extends AlertDialog implements DialogInterface.OnDismissListener, DialogInterface.OnClickListener {
    private static final int KEY_CONFIRM_ALLOWED_AFTER = 1000;
    private static final String TAG = "ColorSafetyWarningDialog";
    private final AudioManager mAudioManager;
    private final Context mContext;
    private boolean mDisableOnVolumeUp;
    private boolean mNewVolumeUp;
    private long mShowTime;
    private IReceiverListener mSystemDialogListener;

    protected abstract void cleanUp();

    public /* synthetic */ void lambda$new$0$ColorSafetyWarningDialog(Context context, Intent intent) {
        LogUtil.internal(LogUtil.TAG_VOLUME, TAG, "Received ACTION_CLOSE_SYSTEM_DIALOGS");
        cancel();
        cleanUp();
    }

    public ColorSafetyWarningDialog(Context context, AudioManager audioManager) {
        super(context, R.style.AlertTheme);
        this.mSystemDialogListener = new IReceiverListener() { // from class: com.coloros.systemui.volume.-$$Lambda$ColorSafetyWarningDialog$7x2ZAEcytbNUfiDYli3KhFvFhJg
            @Override // com.coloros.systemui.common.receiver.IReceiverListener
            public final void onReceive(Context context2, Intent intent) {
                this.f$0.lambda$new$0$ColorSafetyWarningDialog(context2, intent);
            }
        };
        this.mContext = context;
        this.mAudioManager = audioManager;
        this.mDisableOnVolumeUp = false;
        getWindow().setType(2010);
        WindowManager.LayoutParams attributes = getWindow().getAttributes();
        attributes.privateFlags = LocalTransport.TYPE_CALLRECORD;
        getWindow().setAttributes(attributes);
        setTitle(R.string.safe_media_volume_warning_title);
        setMessage(context.getString(R.string.safe_media_volume_warning));
        setButton(-3, context.getString(R.string.yes), this);
        setButton(-2, context.getString(R.string.no), (DialogInterface.OnClickListener) null);
        setOnDismissListener(this);
        SystemDialogReceiver.getInstance().addListener(this.mSystemDialogListener);
    }

    @Override // color.support.v7.app.AlertDialog, androidx.appcompat.app.AlertDialog, android.app.Dialog, android.view.KeyEvent.Callback
    public boolean onKeyDown(int i, KeyEvent keyEvent) {
        if (this.mDisableOnVolumeUp && i == 24 && keyEvent.getRepeatCount() == 0) {
            this.mNewVolumeUp = true;
        }
        return super.onKeyDown(i, keyEvent);
    }

    @Override // color.support.v7.app.AlertDialog, androidx.appcompat.app.AlertDialog, android.app.Dialog, android.view.KeyEvent.Callback
    public boolean onKeyUp(int i, KeyEvent keyEvent) {
        if (i == 24 && this.mNewVolumeUp && System.currentTimeMillis() - this.mShowTime > 1000) {
            LogUtil.normal(LogUtil.TAG_VOLUME, TAG, "Confirmed warning via VOLUME_UP");
            this.mAudioManager.disableSafeMediaVolume();
            dismiss();
        }
        return super.onKeyUp(i, keyEvent);
    }

    @Override // android.content.DialogInterface.OnClickListener
    public void onClick(DialogInterface dialogInterface, int i) {
        this.mAudioManager.disableSafeMediaVolume();
    }

    @Override // android.app.Dialog
    protected void onStart() {
        super.onStart();
        this.mShowTime = System.currentTimeMillis();
    }

    @Override // android.content.DialogInterface.OnDismissListener
    public void onDismiss(DialogInterface dialogInterface) {
        SystemDialogReceiver.getInstance().removeListener(this.mSystemDialogListener);
        cleanUp();
    }
}
