package com.color.support.dialog.app;

import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.TextView;
import color.support.v7.app.AlertDialog;
import color.support.v7.appcompat.R;

/* JADX INFO: loaded from: classes2.dex */
public class ColorSpinnerDialog extends AlertDialog {
    protected boolean mHasStarted;
    protected int mMax;
    protected CharSequence mMessage;
    protected TextView mMessageView;
    protected View mProgress;
    protected int mProgressVal;
    protected Window mWindow;

    public int getMax() {
        return -1;
    }

    public int getProgress() {
        return -1;
    }

    public void setMax(int i) {
    }

    public void setProgress(int i) {
    }

    public ColorSpinnerDialog(Context context) {
        super(context);
    }

    void createDialog(int i) {
        setCanceledOnTouchOutside(false);
        getWindow().setWindowAnimations(R.style.ColorDialogAnimation);
    }

    ColorSpinnerDialog(Context context, boolean z, DialogInterface.OnCancelListener onCancelListener) {
        super(context);
        setCancelable(z);
        setOnCancelListener(onCancelListener);
    }

    public ColorSpinnerDialog(Context context, int i) {
        super(context, i);
    }

    @Override // color.support.v7.app.AlertDialog, androidx.appcompat.app.AlertDialog, androidx.appcompat.app.AppCompatDialog, android.app.Dialog
    protected void onCreate(Bundle bundle) {
        int i = this.mMax;
        if (i > 0) {
            setMax(i);
        }
        int i2 = this.mProgressVal;
        if (i2 > 0) {
            setProgress(i2);
        }
        CharSequence charSequence = this.mMessage;
        if (charSequence != null) {
            setMessage(charSequence);
        }
        super.onCreate(bundle);
    }

    @Override // android.app.Dialog
    public void onStart() {
        super.onStart();
        this.mHasStarted = true;
    }

    @Override // androidx.appcompat.app.AppCompatDialog, android.app.Dialog
    protected void onStop() {
        super.onStop();
        this.mHasStarted = false;
    }

    @Override // color.support.v7.app.AlertDialog, androidx.appcompat.app.AlertDialog
    public void setMessage(CharSequence charSequence) {
        if (this.mProgress != null) {
            this.mMessageView.setText(charSequence);
        } else {
            this.mMessage = charSequence;
        }
    }
}
