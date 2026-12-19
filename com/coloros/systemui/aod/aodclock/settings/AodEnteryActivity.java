package com.coloros.systemui.aod.aodclock.settings;

import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.android.systemui.R;

/* JADX INFO: loaded from: classes2.dex */
public class AodEnteryActivity extends AppCompatActivity {
    private static final String ACTION_WANT = "want";
    private static final String ACTION_WANT_CLOCK = "clock";
    private static final String ACTION_WANT_SIGNATURE = "signature";

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(@Nullable Bundle bundle) {
        super.onCreate(bundle);
        Intent intent = getIntent();
        if (intent != null) {
            intent.addFlags(603979776);
            if (ACTION_WANT_SIGNATURE.equals(intent.getExtra(ACTION_WANT))) {
                intent.setClass(this, AodSignatureSettingActivity.class);
            } else {
                intent.setClass(this, AodSettingActivity.class);
            }
            startActivity(intent);
        }
        overridePendingTransition(R.anim.oppo_open_slide_enter, R.anim.oppo_open_slide_exit);
        finish();
    }
}
