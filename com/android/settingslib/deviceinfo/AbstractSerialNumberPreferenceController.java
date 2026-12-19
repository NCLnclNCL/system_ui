package com.android.settingslib.deviceinfo;

import android.content.Context;
import android.os.Build;
import android.text.TextUtils;
import androidx.annotation.VisibleForTesting;
import androidx.preference.Preference;
import androidx.preference.PreferenceScreen;
import com.android.settingslib.core.AbstractPreferenceController;

/* JADX INFO: loaded from: classes.dex */
public class AbstractSerialNumberPreferenceController extends AbstractPreferenceController {

    @VisibleForTesting
    static final String KEY_SERIAL_NUMBER = "serial_number";
    private final String mSerialNumber;

    @Override // com.android.settingslib.core.AbstractPreferenceController, com.android.settingslib.core.ConfirmationDialogController
    public String getPreferenceKey() {
        return KEY_SERIAL_NUMBER;
    }

    public AbstractSerialNumberPreferenceController(Context context) {
        this(context, Build.getSerial());
    }

    @VisibleForTesting
    AbstractSerialNumberPreferenceController(Context context, String str) {
        super(context);
        this.mSerialNumber = str;
    }

    @Override // com.android.settingslib.core.AbstractPreferenceController
    public boolean isAvailable() {
        return !TextUtils.isEmpty(this.mSerialNumber);
    }

    @Override // com.android.settingslib.core.AbstractPreferenceController
    public void displayPreference(PreferenceScreen preferenceScreen) {
        super.displayPreference(preferenceScreen);
        Preference preferenceFindPreference = preferenceScreen.findPreference(KEY_SERIAL_NUMBER);
        if (preferenceFindPreference != null) {
            preferenceFindPreference.setSummary(this.mSerialNumber);
        }
    }
}
