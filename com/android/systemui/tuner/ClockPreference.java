package com.android.systemui.tuner;

import android.content.Context;
import android.text.TextUtils;
import android.util.ArraySet;
import android.util.AttributeSet;
import androidx.preference.DropDownPreference;
import com.android.systemui.Dependency;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.android.systemui.statusbar.phone.StatusBarIconController;
import com.coloros.common.util.ResourceUtil;

/* JADX INFO: loaded from: classes2.dex */
public class ClockPreference extends DropDownPreference implements TunerService.Tunable {
    private static final String DEFAULT = "default";
    private static final String DISABLED = "disabled";
    private static final String SECONDS = "seconds";
    private ArraySet<String> mBlacklist;
    private final String mClock;
    private boolean mClockEnabled;
    private boolean mHasSeconds;
    private boolean mHasSetValue;
    private boolean mReceivedClock;
    private boolean mReceivedSeconds;

    public ClockPreference(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mClock = context.getString(ResourceUtil.android_string_status_bar_clock);
        setEntryValues(new CharSequence[]{SECONDS, "default", DISABLED});
    }

    @Override // androidx.preference.Preference
    public void onAttached() {
        super.onAttached();
        ((TunerService) Dependency.get(TunerService.class)).addTunable(this, StatusBarIconController.ICON_BLACKLIST, "clock_seconds");
    }

    @Override // androidx.preference.Preference
    public void onDetached() {
        ((TunerService) Dependency.get(TunerService.class)).removeTunable(this);
        super.onDetached();
    }

    @Override // com.android.systemui.tuner.TunerService.Tunable
    public void onTuningChanged(String str, String str2) {
        if (StatusBarIconController.ICON_BLACKLIST.equals(str)) {
            this.mReceivedClock = true;
            this.mBlacklist = StatusBarIconController.getIconBlacklist(str2);
            this.mClockEnabled = !this.mBlacklist.contains(this.mClock);
        } else if ("clock_seconds".equals(str)) {
            this.mReceivedSeconds = true;
            this.mHasSeconds = (str2 == null || Integer.parseInt(str2) == 0) ? false : true;
        }
        if (!this.mHasSetValue && this.mReceivedClock && this.mReceivedSeconds) {
            this.mHasSetValue = true;
            if (this.mClockEnabled && this.mHasSeconds) {
                setValue(SECONDS);
            } else if (this.mClockEnabled) {
                setValue("default");
            } else {
                setValue(DISABLED);
            }
        }
    }

    @Override // androidx.preference.Preference
    protected boolean persistString(String str) {
        ((TunerService) Dependency.get(TunerService.class)).setValue("clock_seconds", SECONDS.equals(str) ? 1 : 0);
        if (DISABLED.equals(str)) {
            this.mBlacklist.add(this.mClock);
        } else {
            this.mBlacklist.remove(this.mClock);
        }
        ((TunerService) Dependency.get(TunerService.class)).setValue(StatusBarIconController.ICON_BLACKLIST, TextUtils.join(NavigationBarInflaterView.BUTTON_SEPARATOR, this.mBlacklist));
        return true;
    }
}
