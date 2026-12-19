package com.coloros.systemui.media;

import android.content.DialogInterface;
import android.content.Intent;
import android.media.projection.IMediaProjection;
import android.media.projection.IMediaProjectionManager;
import android.os.RemoteException;
import android.view.View;
import color.support.v7.app.AlertDialog;
import com.android.systemui.R;
import com.android.systemui.media.MediaProjectionPermissionActivity;
import com.coloros.common.util.LogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class MediaProjectionPermissionActivityEx {
    private static final String TAG = "MediaProjectionPermissionActivityEx";
    private static MediaProjectionPermissionActivityEx sInstance;

    private MediaProjectionPermissionActivityEx() {
    }

    public static MediaProjectionPermissionActivityEx getInstance() {
        if (sInstance == null) {
            sInstance = new MediaProjectionPermissionActivityEx();
        }
        return sInstance;
    }

    public boolean checkIsSystemScreenRecord(MediaProjectionPermissionActivity mediaProjectionPermissionActivity, IMediaProjectionManager iMediaProjectionManager, String str, int i) {
        try {
            for (String str2 : mediaProjectionPermissionActivity.getResources().getStringArray(R.array.media_projection_permission_white_list)) {
                if (str2.equals(str)) {
                    mediaProjectionPermissionActivity.setResult(-1, getMediaProjectionIntent(iMediaProjectionManager, i, str));
                    mediaProjectionPermissionActivity.finish();
                    return true;
                }
            }
            return false;
        } catch (RemoteException e) {
            LogUtil.trace(LogUtil.TAG_COMMON, TAG, "Error granting projection permission for system record, " + e.getMessage(), e);
            mediaProjectionPermissionActivity.finish();
            return true;
        }
    }

    private Intent getMediaProjectionIntent(IMediaProjectionManager iMediaProjectionManager, int i, String str) throws RemoteException {
        IMediaProjection iMediaProjectionCreateProjection = iMediaProjectionManager.createProjection(i, str, 0, false);
        Intent intent = new Intent();
        intent.putExtra("android.media.projection.extra.EXTRA_MEDIA_PROJECTION", iMediaProjectionCreateProjection.asBinder());
        return intent;
    }

    public void setDialogStyle(AlertDialog alertDialog) {
        alertDialog.setCanceledOnTouchOutside(false);
    }

    public AlertDialog initDialog(MediaProjectionPermissionActivity mediaProjectionPermissionActivity, CharSequence charSequence, View view) {
        return new AlertDialog.Builder(mediaProjectionPermissionActivity, R.style.Theme_ColorSupport_Dialog_Alert_MediaType).setCustomTitle(view).setMessage(charSequence).setPositiveButton(R.string.media_projection_action_text, (DialogInterface.OnClickListener) mediaProjectionPermissionActivity).setNegativeButton(android.R.string.cancel, (DialogInterface.OnClickListener) mediaProjectionPermissionActivity).setOnCancelListener((DialogInterface.OnCancelListener) mediaProjectionPermissionActivity).create();
    }
}
