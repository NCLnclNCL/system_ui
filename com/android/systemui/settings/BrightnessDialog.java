package com.android.systemui.settings;

import android.app.Activity;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.CheckBox;
import com.android.internal.logging.MetricsLogger;
import com.android.systemui.R;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.systemui.qs.ColorBrightnessController;

/* JADX INFO: loaded from: classes2.dex */
public class BrightnessDialog extends Activity {
    private BrightnessController mBrightnessController;
    private ColorBrightnessController mColorBrightnessController;

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        Window window = getWindow();
        window.setGravity(48);
        window.clearFlags(2);
        window.requestFeature(1);
        setContentView(LayoutInflater.from(this).inflate(R.layout.quick_settings_brightness_dialog, (ViewGroup) null));
        ToggleSliderView toggleSliderView = (ToggleSliderView) findViewById(R.id.brightness_slider);
        if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
            this.mBrightnessController = new BrightnessController(this, toggleSliderView);
        } else {
            this.mColorBrightnessController = new ColorBrightnessController(this, toggleSliderView, (CheckBox) findViewById(R.id.brightness_auto_icon));
        }
    }

    @Override // android.app.Activity
    protected void onStart() {
        super.onStart();
        if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
            this.mBrightnessController.registerCallbacks();
        } else {
            this.mColorBrightnessController.registerCallbacks();
        }
        MetricsLogger.visible(this, 220);
    }

    @Override // android.app.Activity
    protected void onStop() {
        super.onStop();
        MetricsLogger.hidden(this, 220);
        if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
            this.mBrightnessController.unregisterCallbacks();
        } else {
            this.mColorBrightnessController.unregisterCallbacks();
        }
    }

    @Override // android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int i, KeyEvent keyEvent) {
        if (i == 25 || i == 24 || i == 164) {
            finish();
        }
        return super.onKeyDown(i, keyEvent);
    }
}
