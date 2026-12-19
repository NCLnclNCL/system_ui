package com.android.systemui.media;

import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.media.projection.IMediaProjection;
import android.media.projection.IMediaProjectionManager;
import android.os.Bundle;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.text.BidiFormatter;
import android.text.SpannableString;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.style.StyleSpan;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.TextView;
import android.widget.Toast;
import color.support.v7.app.AlertDialog;
import com.android.systemui.R;
import com.android.systemui.util.Utils;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.feature.CustomizeFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.media.MediaProjectionPermissionActivityEx;

/* JADX INFO: loaded from: classes2.dex */
public class MediaProjectionPermissionActivity extends Activity implements DialogInterface.OnClickListener, DialogInterface.OnCancelListener {
    private static final String ELLIPSIS = "…";
    private static final float MAX_APP_NAME_SIZE_PX = 500.0f;
    private static final String TAG = "MediaProjectionPermissionActivity";
    private AlertDialog mDialog;
    private String mPackageName;
    private IMediaProjectionManager mService;
    private int mUid;

    @Override // android.app.Activity
    public void onCreate(Bundle bundle) {
        String string;
        CharSequence string2;
        super.onCreate(bundle);
        this.mPackageName = getCallingPackage();
        this.mService = IMediaProjectionManager.Stub.asInterface(ServiceManager.getService("media_projection"));
        if (this.mPackageName == null) {
            finish();
            return;
        }
        PackageManager packageManager = getPackageManager();
        try {
            ApplicationInfo applicationInfo = packageManager.getApplicationInfo(this.mPackageName, 0);
            this.mUid = applicationInfo.uid;
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "ThemeResId = " + getThemeResId());
            if (ColorOSFeatureOption.isOppoSystemuiMediaprojectionUi() && MediaProjectionPermissionActivityEx.getInstance().checkIsSystemScreenRecord(this, this.mService, this.mPackageName, this.mUid)) {
                return;
            }
            if (CustomizeFeatureOption.isForbidScreenRecord()) {
                Toast.makeText(this, getString(R.string.media_projection_dialog_unavailable_text), 0).show();
                setResult(0);
                finish();
                return;
            }
            try {
                if (this.mService.hasProjectionPermission(this.mUid, this.mPackageName)) {
                    setResult(-1, getMediaProjectionIntent(this.mUid, this.mPackageName));
                    finish();
                    return;
                }
                TextPaint textPaint = new TextPaint();
                if (!ColorOSFeatureOption.isOppoSystemuiMediaprojectionUi()) {
                    textPaint.setTextSize(42.0f);
                }
                if (Utils.isHeadlessRemoteDisplayProvider(packageManager, this.mPackageName)) {
                    string2 = getString(R.string.media_projection_dialog_service_text);
                    string = getString(R.string.media_projection_dialog_service_title);
                } else {
                    String string3 = applicationInfo.loadLabel(packageManager).toString();
                    int length = string3.length();
                    int iCharCount = 0;
                    while (iCharCount < length) {
                        int iCodePointAt = string3.codePointAt(iCharCount);
                        int type = Character.getType(iCodePointAt);
                        if (type == 13 || type == 15 || type == 14) {
                            string3 = string3.substring(0, iCharCount) + ELLIPSIS;
                            break;
                        }
                        iCharCount += Character.charCount(iCodePointAt);
                    }
                    if (string3.isEmpty()) {
                        string3 = this.mPackageName;
                    }
                    String strUnicodeWrap = BidiFormatter.getInstance().unicodeWrap(TextUtils.ellipsize(string3, textPaint, MAX_APP_NAME_SIZE_PX, TextUtils.TruncateAt.END).toString());
                    String string4 = getString(R.string.media_projection_dialog_text, new Object[]{strUnicodeWrap});
                    SpannableString spannableString = new SpannableString(string4);
                    int iIndexOf = string4.indexOf(strUnicodeWrap);
                    if (iIndexOf >= 0) {
                        spannableString.setSpan(new StyleSpan(1), iIndexOf, strUnicodeWrap.length() + iIndexOf, 0);
                    }
                    string = String.format(getString(R.string.media_projection_dialog_title), strUnicodeWrap);
                    string2 = spannableString;
                }
                View viewInflate = View.inflate(this, R.layout.media_projection_dialog_title, null);
                ((TextView) viewInflate.findViewById(R.id.dialog_title)).setText(string);
                if (ColorOSFeatureOption.isOppoSystemuiMediaprojectionUi()) {
                    this.mDialog = MediaProjectionPermissionActivityEx.getInstance().initDialog(this, string2, viewInflate);
                } else {
                    this.mDialog = new AlertDialog.Builder(this).setCustomTitle(viewInflate).setMessage(string2).setPositiveButton(R.string.media_projection_action_text, (DialogInterface.OnClickListener) this).setNegativeButton(android.R.string.cancel, (DialogInterface.OnClickListener) this).setOnCancelListener((DialogInterface.OnCancelListener) this).create();
                }
                this.mDialog.create();
                this.mDialog.getButton(-1).setFilterTouchesWhenObscured(true);
                Window window = this.mDialog.getWindow();
                window.setType(2003);
                window.addSystemFlags(524288);
                if (ColorOSFeatureOption.isOppoSystemuiMediaprojectionUi()) {
                    MediaProjectionPermissionActivityEx.getInstance().setDialogStyle(this.mDialog);
                }
                this.mDialog.show();
            } catch (RemoteException e) {
                Log.e(TAG, "Error checking projection permissions", e);
                finish();
            }
        } catch (PackageManager.NameNotFoundException e2) {
            Log.e(TAG, "unable to look up package name", e2);
            finish();
        }
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        AlertDialog alertDialog = this.mDialog;
        if (alertDialog != null) {
            alertDialog.dismiss();
        }
    }

    /* JADX WARN: Code duplicated, block: B:20:0x0031 A[PHI: r2
  0x0031: PHI (r2v6 color.support.v7.app.AlertDialog) = (r2v5 color.support.v7.app.AlertDialog), (r2v7 color.support.v7.app.AlertDialog) binds: [B:11:0x001f, B:19:0x002f] A[DONT_GENERATE, DONT_INLINE]] */
    @Override // android.content.DialogInterface.OnClickListener
    public void onClick(DialogInterface dialogInterface, int i) {
        AlertDialog alertDialog;
        if (i == -1) {
            try {
                setResult(-1, getMediaProjectionIntent(this.mUid, this.mPackageName));
                alertDialog = this.mDialog;
                if (alertDialog != null) {
                    alertDialog.dismiss();
                }
            } catch (RemoteException e) {
                Log.e(TAG, "Error granting projection permission", e);
                setResult(0);
                alertDialog = this.mDialog;
                if (alertDialog != null) {
                }
            } finally {
                AlertDialog alertDialog2 = this.mDialog;
                if (alertDialog2 != null) {
                    alertDialog2.dismiss();
                }
                finish();
            }
        } else {
            alertDialog = this.mDialog;
            if (alertDialog != null) {
                alertDialog.dismiss();
            }
        }
    }

    private Intent getMediaProjectionIntent(int i, String str) throws RemoteException {
        IMediaProjection iMediaProjectionCreateProjection = this.mService.createProjection(i, str, 0, false);
        Intent intent = new Intent();
        intent.putExtra("android.media.projection.extra.EXTRA_MEDIA_PROJECTION", iMediaProjectionCreateProjection.asBinder());
        return intent;
    }

    @Override // android.content.DialogInterface.OnCancelListener
    public void onCancel(DialogInterface dialogInterface) {
        finish();
    }
}
