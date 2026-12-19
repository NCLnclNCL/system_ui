package com.coloros.systemui.stackdivider.setting;

import android.os.Bundle;
import com.coloros.systemui.common.settings.BaseSettingsActivity;

/* JADX INFO: loaded from: classes2.dex */
public class SplitScreenSettingActivity extends BaseSettingsActivity {
    private static final String ACTIVITY_NAME = "com.coloros.systemui.stackdivider.setting.SplitScreenSettingActivity";

    @Override // com.coloros.systemui.common.settings.BaseSettingsActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        switchToFragment(SplitScreenSettingFragment.newInstance());
    }
}
