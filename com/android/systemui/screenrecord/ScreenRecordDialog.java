package com.android.systemui.screenrecord;

import android.app.Activity;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Toast;
import com.android.systemui.R;

/* JADX INFO: loaded from: classes2.dex */
public class ScreenRecordDialog extends Activity {
    private static final int REQUEST_CODE_PERMISSIONS = 299;
    private static final int REQUEST_CODE_PERMISSIONS_AUDIO = 399;
    private static final int REQUEST_CODE_VIDEO_AUDIO = 300;
    private static final int REQUEST_CODE_VIDEO_AUDIO_TAPS = 301;
    private static final int REQUEST_CODE_VIDEO_ONLY = 200;
    private static final int REQUEST_CODE_VIDEO_TAPS = 201;
    private static final String TAG = "ScreenRecord";
    private boolean mShowTaps;
    private boolean mUseAudio;

    @Override // android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.screen_record_dialog);
        final CheckBox checkBox = (CheckBox) findViewById(R.id.checkbox_mic);
        final CheckBox checkBox2 = (CheckBox) findViewById(R.id.checkbox_taps);
        ((Button) findViewById(R.id.record_button)).setOnClickListener(new View.OnClickListener() { // from class: com.android.systemui.screenrecord.-$$Lambda$ScreenRecordDialog$H-9qHbhSc2WYgQqs87Jfr3hmOoA
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$onCreate$0$ScreenRecordDialog(checkBox, checkBox2, view);
            }
        });
    }

    public /* synthetic */ void lambda$onCreate$0$ScreenRecordDialog(CheckBox checkBox, CheckBox checkBox2, View view) {
        this.mUseAudio = checkBox.isChecked();
        this.mShowTaps = checkBox2.isChecked();
        Log.d(TAG, "Record button clicked: audio " + this.mUseAudio + ", taps " + this.mShowTaps);
        if (this.mUseAudio && checkSelfPermission("android.permission.RECORD_AUDIO") != 0) {
            Log.d(TAG, "Requesting permission for audio");
            requestPermissions(new String[]{"android.permission.RECORD_AUDIO"}, REQUEST_CODE_PERMISSIONS_AUDIO);
        } else {
            requestScreenCapture();
        }
    }

    private void requestScreenCapture() {
        Intent intentCreateScreenCaptureIntent = ((MediaProjectionManager) getSystemService("media_projection")).createScreenCaptureIntent();
        if (this.mUseAudio) {
            startActivityForResult(intentCreateScreenCaptureIntent, this.mShowTaps ? 301 : 300);
        } else {
            startActivityForResult(intentCreateScreenCaptureIntent, this.mShowTaps ? REQUEST_CODE_VIDEO_TAPS : 200);
        }
    }

    @Override // android.app.Activity
    protected void onActivityResult(int i, int i2, Intent intent) {
        boolean z = true;
        this.mShowTaps = i == REQUEST_CODE_VIDEO_TAPS || i == 301;
        if (i != 200 && i != REQUEST_CODE_VIDEO_TAPS) {
            if (i != REQUEST_CODE_PERMISSIONS_AUDIO) {
                switch (i) {
                    case REQUEST_CODE_PERMISSIONS /* 299 */:
                        if (checkSelfPermission("android.permission.WRITE_EXTERNAL_STORAGE") != 0) {
                            Toast.makeText(this, getResources().getString(R.string.screenrecord_permission_error), 0).show();
                            finish();
                        } else {
                            requestScreenCapture();
                        }
                        break;
                }
            }
            int iCheckSelfPermission = checkSelfPermission("android.permission.WRITE_EXTERNAL_STORAGE");
            int iCheckSelfPermission2 = checkSelfPermission("android.permission.RECORD_AUDIO");
            if (iCheckSelfPermission != 0 || iCheckSelfPermission2 != 0) {
                Toast.makeText(this, getResources().getString(R.string.screenrecord_permission_error), 0).show();
                finish();
                return;
            } else {
                requestScreenCapture();
                return;
            }
        }
        if (i2 == -1) {
            if (i != 300 && i != 301) {
                z = false;
            }
            this.mUseAudio = z;
            startForegroundService(RecordingService.getStartIntent(this, i2, intent, this.mUseAudio, this.mShowTaps));
        } else {
            Toast.makeText(this, getResources().getString(R.string.screenrecord_permission_error), 0).show();
        }
        finish();
    }
}
