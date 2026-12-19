package com.coloros.systemui.notification.envelope.settings;

import android.os.Bundle;
import androidx.annotation.Nullable;
import com.coloros.systemui.common.settings.BaseSettingsActivity;

/* JADX INFO: loaded from: classes2.dex */
public class EnvelopeSettingsActivity extends BaseSettingsActivity {
    @Override // com.coloros.systemui.common.settings.BaseSettingsActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(@Nullable Bundle bundle) {
        super.onCreate(bundle);
        switchToFragment(EnvelopeSettingsFragment.newInstance());
    }
}
