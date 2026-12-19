package com.android.systemui.tuner;

import android.content.Context;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.ArraySet;
import android.util.AttributeSet;
import androidx.preference.DropDownPreference;
import com.android.internal.logging.MetricsLogger;
import com.android.systemui.Dependency;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.android.systemui.statusbar.phone.StatusBarIconController;
import com.coloros.common.util.ResourceUtil;

/* JADX INFO: loaded from: classes2.dex */
public class BatteryPreference extends DropDownPreference implements TunerService.Tunable {
    private static final String DEFAULT = "default";
    private static final String DISABLED = "disabled";
    private static final String PERCENT = "percent";
    private final String mBattery;
    private boolean mBatteryEnabled;
    private ArraySet<String> mBlacklist;
    private boolean mHasPercentage;
    private boolean mHasSetValue;

    public BatteryPreference(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mBattery = context.getString(ResourceUtil.android_string_status_bar_battery);
        setEntryValues(new CharSequence[]{PERCENT, "default", DISABLED});
    }

    @Override // androidx.preference.Preference
    public void onAttached() {
        super.onAttached();
        this.mHasPercentage = Settings.System.getInt(getContext().getContentResolver(), "status_bar_show_battery_percent", 0) != 0;
        ((TunerService) Dependency.get(TunerService.class)).addTunable(this, StatusBarIconController.ICON_BLACKLIST);
    }

    @Override // androidx.preference.Preference
    public void onDetached() {
        ((TunerService) Dependency.get(TunerService.class)).removeTunable(this);
        super.onDetached();
    }

    @Override // com.android.systemui.tuner.TunerService.Tunable
    public void onTuningChanged(String str, String str2) {
        if (StatusBarIconController.ICON_BLACKLIST.equals(str)) {
            this.mBlacklist = StatusBarIconController.getIconBlacklist(str2);
            this.mBatteryEnabled = !this.mBlacklist.contains(this.mBattery);
        }
        if (this.mHasSetValue) {
            return;
        }
        this.mHasSetValue = true;
        if (this.mBatteryEnabled && this.mHasPercentage) {
            setValue(PERCENT);
        } else if (this.mBatteryEnabled) {
            setValue("default");
        } else {
            setValue(DISABLED);
        }
    }

    @Override // androidx.preference.Preference
    protected boolean persistString(String str) {
        boolean zEquals = PERCENT.equals(str);
        MetricsLogger.action(getContext(), 237, zEquals);
        Settings.System.putInt(getContext().getContentResolver(), "status_bar_show_battery_percent", zEquals ? 1 : 0);
        if (DISABLED.equals(str)) {
            this.mBlacklist.add(this.mBattery);
        } else {
            this.mBlacklist.remove(this.mBattery);
        }
        ((TunerService) Dependency.get(TunerService.class)).setValue(StatusBarIconController.ICON_BLACKLIST, TextUtils.join(NavigationBarInflaterView.BUTTON_SEPARATOR, this.mBlacklist));
        return true;
    }
}
