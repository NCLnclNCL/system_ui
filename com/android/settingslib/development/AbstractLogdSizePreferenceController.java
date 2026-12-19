package com.android.settingslib.development;

import android.content.Context;
import android.content.Intent;
import android.os.SystemProperties;
import androidx.annotation.VisibleForTesting;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceScreen;
import com.android.settingslib.R;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;

/* JADX INFO: loaded from: classes.dex */
public abstract class AbstractLogdSizePreferenceController extends DeveloperOptionsPreferenceController implements Preference.OnPreferenceChangeListener {
    public static final String ACTION_LOGD_SIZE_UPDATED = "com.android.settingslib.development.AbstractLogdSizePreferenceController.LOGD_SIZE_UPDATED";

    @VisibleForTesting
    static final String DEFAULT_SNET_TAG = "I";
    public static final String EXTRA_CURRENT_LOGD_VALUE = "CURRENT_LOGD_VALUE";

    @VisibleForTesting
    static final String LOW_RAM_CONFIG_PROPERTY_KEY = "ro.config.low_ram";
    private static final String SELECT_LOGD_DEFAULT_SIZE_PROPERTY = "ro.logd.size";

    @VisibleForTesting
    static final String SELECT_LOGD_DEFAULT_SIZE_VALUE = "262144";

    @VisibleForTesting
    static final String SELECT_LOGD_MINIMUM_SIZE_VALUE = "65536";
    static final String SELECT_LOGD_OFF_SIZE_MARKER_VALUE = "32768";
    private static final String SELECT_LOGD_RUNTIME_SNET_TAG_PROPERTY = "log.tag.snet_event_log";
    private static final String SELECT_LOGD_SIZE_KEY = "select_logd_size";

    @VisibleForTesting
    static final String SELECT_LOGD_SIZE_PROPERTY = "persist.logd.size";

    @VisibleForTesting
    static final String SELECT_LOGD_SNET_TAG_PROPERTY = "persist.log.tag.snet_event_log";
    private static final String SELECT_LOGD_SVELTE_DEFAULT_SIZE_VALUE = "65536";
    static final String SELECT_LOGD_TAG_PROPERTY = "persist.log.tag";
    static final String SELECT_LOGD_TAG_SILENCE = "Settings";
    private ListPreference mLogdSize;

    @Override // com.android.settingslib.core.AbstractPreferenceController, com.android.settingslib.core.ConfirmationDialogController
    public String getPreferenceKey() {
        return SELECT_LOGD_SIZE_KEY;
    }

    public AbstractLogdSizePreferenceController(Context context) {
        super(context);
    }

    @Override // com.android.settingslib.development.DeveloperOptionsPreferenceController, com.android.settingslib.core.AbstractPreferenceController
    public void displayPreference(PreferenceScreen preferenceScreen) {
        super.displayPreference(preferenceScreen);
        if (isAvailable()) {
            this.mLogdSize = (ListPreference) preferenceScreen.findPreference(SELECT_LOGD_SIZE_KEY);
        }
    }

    @Override // androidx.preference.Preference.OnPreferenceChangeListener
    public boolean onPreferenceChange(Preference preference, Object obj) {
        if (preference != this.mLogdSize) {
            return false;
        }
        writeLogdSizeOption(obj);
        return true;
    }

    public void enablePreference(boolean z) {
        if (isAvailable()) {
            this.mLogdSize.setEnabled(z);
        }
    }

    private String defaultLogdSizeValue() {
        String str = SystemProperties.get(SELECT_LOGD_DEFAULT_SIZE_PROPERTY);
        if (str == null || str.length() == 0) {
            return SystemProperties.get(LOW_RAM_CONFIG_PROPERTY_KEY).equals("true") ? "65536" : SELECT_LOGD_DEFAULT_SIZE_VALUE;
        }
        return str;
    }

    public void updateLogdSizeValues() {
        if (this.mLogdSize != null) {
            String str = SystemProperties.get(SELECT_LOGD_TAG_PROPERTY);
            String strDefaultLogdSizeValue = SystemProperties.get(SELECT_LOGD_SIZE_PROPERTY);
            if (str != null && str.startsWith(SELECT_LOGD_TAG_SILENCE)) {
                strDefaultLogdSizeValue = SELECT_LOGD_OFF_SIZE_MARKER_VALUE;
            }
            LocalBroadcastManager.getInstance(this.mContext).sendBroadcastSync(new Intent(ACTION_LOGD_SIZE_UPDATED).putExtra(EXTRA_CURRENT_LOGD_VALUE, strDefaultLogdSizeValue));
            if (strDefaultLogdSizeValue == null || strDefaultLogdSizeValue.length() == 0) {
                strDefaultLogdSizeValue = defaultLogdSizeValue();
            }
            String[] stringArray = this.mContext.getResources().getStringArray(R.array.select_logd_size_values);
            String[] stringArray2 = this.mContext.getResources().getStringArray(R.array.select_logd_size_titles);
            int i = 2;
            if (SystemProperties.get(LOW_RAM_CONFIG_PROPERTY_KEY).equals("true")) {
                this.mLogdSize.setEntries(R.array.select_logd_size_lowram_titles);
                stringArray2 = this.mContext.getResources().getStringArray(R.array.select_logd_size_lowram_titles);
                i = 1;
            }
            String[] stringArray3 = this.mContext.getResources().getStringArray(R.array.select_logd_size_summaries);
            for (int i2 = 0; i2 < stringArray2.length; i2++) {
                if (strDefaultLogdSizeValue.equals(stringArray[i2]) || strDefaultLogdSizeValue.equals(stringArray2[i2])) {
                    i = i2;
                    break;
                }
            }
            this.mLogdSize.setValue(stringArray[i]);
            this.mLogdSize.setSummary(stringArray3[i]);
        }
    }

    public void writeLogdSizeOption(Object obj) {
        String str;
        boolean z = obj != null && obj.toString().equals(SELECT_LOGD_OFF_SIZE_MARKER_VALUE);
        String str2 = SystemProperties.get(SELECT_LOGD_TAG_PROPERTY);
        if (str2 == null) {
            str2 = "";
        }
        String strReplaceFirst = str2.replaceAll(",+Settings", "").replaceFirst("^Settings,*", "").replaceAll(",+", NavigationBarInflaterView.BUTTON_SEPARATOR).replaceFirst(",+$", "");
        if (z) {
            String str3 = SystemProperties.get(SELECT_LOGD_SNET_TAG_PROPERTY);
            if ((str3 == null || str3.length() == 0) && ((str = SystemProperties.get(SELECT_LOGD_RUNTIME_SNET_TAG_PROPERTY)) == null || str.length() == 0)) {
                SystemProperties.set(SELECT_LOGD_SNET_TAG_PROPERTY, DEFAULT_SNET_TAG);
            }
            if (strReplaceFirst.length() != 0) {
                strReplaceFirst = NavigationBarInflaterView.BUTTON_SEPARATOR + strReplaceFirst;
            }
            strReplaceFirst = SELECT_LOGD_TAG_SILENCE + strReplaceFirst;
            obj = "65536";
        }
        if (!strReplaceFirst.equals(str2)) {
            SystemProperties.set(SELECT_LOGD_TAG_PROPERTY, strReplaceFirst);
        }
        String strDefaultLogdSizeValue = defaultLogdSizeValue();
        String string = (obj == null || obj.toString().length() == 0) ? strDefaultLogdSizeValue : obj.toString();
        if (strDefaultLogdSizeValue.equals(string)) {
            string = "";
        }
        SystemProperties.set(SELECT_LOGD_SIZE_PROPERTY, string);
        SystemProperties.set("ctl.start", "logd-reinit");
        SystemPropPoker.getInstance().poke();
        updateLogdSizeValues();
    }
}
