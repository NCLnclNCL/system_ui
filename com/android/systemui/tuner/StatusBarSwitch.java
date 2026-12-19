package com.android.systemui.tuner;

import android.app.ActivityManager;
import android.content.Context;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.AttributeSet;
import androidx.preference.SwitchPreference;
import com.android.internal.logging.MetricsLogger;
import com.android.systemui.Dependency;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.android.systemui.statusbar.phone.StatusBarIconController;
import java.util.Set;

/* JADX INFO: loaded from: classes2.dex */
public class StatusBarSwitch extends SwitchPreference implements TunerService.Tunable {
    private Set<String> mBlacklist;

    public StatusBarSwitch(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
    }

    @Override // androidx.preference.Preference
    public void onAttached() {
        super.onAttached();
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
            setChecked(!this.mBlacklist.contains(getKey()));
        }
    }

    @Override // androidx.preference.Preference
    protected boolean persistBoolean(boolean z) {
        if (!z) {
            if (this.mBlacklist.contains(getKey())) {
                return true;
            }
            MetricsLogger.action(getContext(), 234, getKey());
            this.mBlacklist.add(getKey());
            setList(this.mBlacklist);
            return true;
        }
        if (!this.mBlacklist.remove(getKey())) {
            return true;
        }
        MetricsLogger.action(getContext(), 233, getKey());
        setList(this.mBlacklist);
        return true;
    }

    private void setList(Set<String> set) {
        Settings.Secure.putStringForUser(getContext().getContentResolver(), StatusBarIconController.ICON_BLACKLIST, TextUtils.join(NavigationBarInflaterView.BUTTON_SEPARATOR, set), ActivityManager.getCurrentUser());
    }
}
