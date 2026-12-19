package com.coloros.systemui.common.settings;

import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.android.systemui.R;
import com.android.systemui.statusbar.policy.ConfigurationController;
import com.color.util.ColorDarkModeUtil;
import com.coloros.systemui.common.settings.others.ThemeBundleUtils;
import com.coloros.systemui.common.util.StatusBarUtils;

/* JADX INFO: loaded from: classes2.dex */
public abstract class BaseSettingsActivity extends AppCompatActivity implements ConfigurationController.ConfigurationListener {
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.base_settings_main_layout);
        ThemeBundleUtils.init(this);
        StatusBarUtils.setStatusBarVisibility(this);
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        if (menuItem.getItemId() == 16908332) {
            finish();
        }
        return super.onOptionsItemSelected(menuItem);
    }

    protected void switchToFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction().replace(R.id.main_content, fragment).commit();
    }

    private void setDarkStatusIcon(Activity activity) {
        View decorView;
        Window window = activity.getWindow();
        if (Build.VERSION.SDK_INT >= 21) {
            window.getDecorView().setSystemUiVisibility(1024);
            window.addFlags(Integer.MIN_VALUE);
            window.setStatusBarColor(0);
        }
        boolean z = !ColorDarkModeUtil.isNightMode(this);
        if (Build.VERSION.SDK_INT < 23 || (decorView = activity.getWindow().getDecorView()) == null) {
            return;
        }
        int systemUiVisibility = decorView.getSystemUiVisibility();
        decorView.setSystemUiVisibility(z ? systemUiVisibility | 8192 | 16 : systemUiVisibility & (-8193) & (-17));
    }

    @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
    public void onUiModeChanged() {
        if (ColorDarkModeUtil.isNightMode(this)) {
            setDarkStatusIcon(this);
        }
    }
}
