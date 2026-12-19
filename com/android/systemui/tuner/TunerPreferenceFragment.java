package com.android.systemui.tuner;

import androidx.preference.ListPreferenceDialogFragment;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragment;

/* JADX INFO: loaded from: classes2.dex */
public abstract class TunerPreferenceFragment extends PreferenceFragment {
    @Override // androidx.preference.PreferenceFragment, androidx.preference.PreferenceManager.OnDisplayPreferenceDialogListener
    public void onDisplayPreferenceDialog(Preference preference) {
        ListPreferenceDialogFragment listPreferenceDialogFragmentNewInstance;
        if (preference instanceof CustomListPreference) {
            listPreferenceDialogFragmentNewInstance = CustomListPreference.CustomListPreferenceDialogFragment.newInstance(preference.getKey());
        } else {
            super.onDisplayPreferenceDialog(preference);
            listPreferenceDialogFragmentNewInstance = null;
        }
        if (listPreferenceDialogFragmentNewInstance != null) {
            listPreferenceDialogFragmentNewInstance.setTargetFragment(this, 0);
            listPreferenceDialogFragmentNewInstance.show(getFragmentManager(), "dialog_preference");
        }
    }
}
