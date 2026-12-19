package com.coloros.systemui.keyguard.charginganim.siphonanim.wireless;

import android.app.Activity;
import android.app.WallpaperManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.widget.AppCompatCheckBox;
import com.android.systemui.R;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class WirelessChargingShiftPromptActivity extends Activity {
    private String mCustomizePercent;
    private boolean mIsDirectionRtl;
    private TextView mLevelView;
    private WirelessChargingShiftPrompt mWirelessChargingShiftPrompt;
    private final String[] mCustomizePercentLocales = {"ar", "fa", "ks"};
    private final String[] mCustomizeLevelRTLLocales = {"ug", "ur", "iw"};

    @Override // android.app.Activity
    protected void onCreate(@Nullable Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.kgd_wireless_charging_shift_prompt_layout);
        setShowWhenLocked(true);
        init();
    }

    @Override // android.view.ContextThemeWrapper, android.content.ContextWrapper, android.content.Context
    public Resources getResources() {
        Resources resources = super.getResources();
        Configuration configuration = new Configuration();
        configuration.setToDefaults();
        configuration.densityDpi = KeyguardUtils.getInitialDisplayDensity();
        resources.updateConfiguration(configuration, resources.getDisplayMetrics());
        return resources;
    }

    private void init() {
        this.mWirelessChargingShiftPrompt = WirelessChargingShiftPrompt.makeWirelessChargingShiftPrompt(this);
        this.mWirelessChargingShiftPrompt.setShiftPromptActivity(this);
        WallpaperManager wallpaperManager = WallpaperManager.getInstance(this);
        Drawable builtInDrawable = wallpaperManager != null ? wallpaperManager.getBuiltInDrawable(1) : null;
        if (builtInDrawable != null) {
            ((ViewGroup) findViewById(R.id.wireless_charging_shift_prompt)).setBackground(builtInDrawable);
        }
        AppCompatCheckBox appCompatCheckBox = (AppCompatCheckBox) findViewById(R.id.wireless_charging_shift_prompt_checkbox);
        if (WirelessChargingShiftPrompt.getValue(this) == -1) {
            appCompatCheckBox.setChecked(true);
            WirelessChargingShiftPrompt.saveValue(this, 0);
        }
        appCompatCheckBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.coloros.systemui.keyguard.charginganim.siphonanim.wireless.-$$Lambda$WirelessChargingShiftPromptActivity$3DpMx2bWnscz5-hoWOlG3lHM5Qo
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                this.f$0.lambda$init$0$WirelessChargingShiftPromptActivity(compoundButton, z);
            }
        });
        ((Button) findViewById(R.id.wireless_charging_shift_prompt_button)).setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.keyguard.charginganim.siphonanim.wireless.-$$Lambda$WirelessChargingShiftPromptActivity$FAYsEH-dLmzu4OA4yh-hH8EHf_U
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$init$1$WirelessChargingShiftPromptActivity(view);
            }
        });
        Drawable drawable = getDrawable(R.drawable.stat_charge_normal);
        if (drawable != null) {
            drawable.setTint(-1);
            drawable.setAutoMirrored(true);
            ((ImageView) findViewById(R.id.wireless_charging_shift_prompt_battery_lighting)).setImageDrawable(drawable);
        }
        this.mLevelView = (TextView) findViewById(R.id.wireless_charging_shift_prompt_battery_level);
        initLevelView();
        updateLevelView(this.mWirelessChargingShiftPrompt.getLevel());
    }

    public /* synthetic */ void lambda$init$0$WirelessChargingShiftPromptActivity(CompoundButton compoundButton, boolean z) {
        WirelessChargingShiftPrompt.saveValue(this, !z ? 1 : 0);
    }

    public /* synthetic */ void lambda$init$1$WirelessChargingShiftPromptActivity(View view) {
        finish();
    }

    private void initLevelView() {
        boolean zEquals;
        boolean zEquals2;
        Configuration configuration = getResources().getConfiguration();
        Locale locale = configuration.getLocales().get(0);
        String language = locale != null ? locale.getLanguage() : null;
        if (language != null) {
            zEquals = false;
            for (String str : this.mCustomizePercentLocales) {
                zEquals = str.equals(language);
                if (zEquals) {
                    break;
                }
            }
            zEquals2 = false;
            for (String str2 : this.mCustomizeLevelRTLLocales) {
                zEquals2 = str2.equals(language);
                if (zEquals2) {
                    break;
                }
            }
        } else {
            zEquals = false;
            zEquals2 = false;
        }
        this.mCustomizePercent = getResources().getString(zEquals ? R.string.keyguard_charging_animation_arab_percent : R.string.keyguard_charging_animation_percent);
        if (configuration.getLayoutDirection() == 1 && zEquals2) {
            this.mIsDirectionRtl = false;
        } else {
            this.mIsDirectionRtl = configuration.getLayoutDirection() == 1;
        }
    }

    public void updateLevelView(int i) {
        if (this.mLevelView == null || i < 0) {
            return;
        }
        String str = i + this.mCustomizePercent;
        if (this.mIsDirectionRtl) {
            str = this.mCustomizePercent + i;
        }
        this.mLevelView.setText(str);
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        this.mWirelessChargingShiftPrompt.setShiftPromptActivity(null);
    }
}
