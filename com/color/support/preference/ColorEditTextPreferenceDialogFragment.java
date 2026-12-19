package com.color.support.preference;

import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;
import androidx.preference.EditTextPreferenceDialogFragmentCompat;
import color.support.v7.app.AlertDialog;

/* JADX INFO: loaded from: classes2.dex */
public class ColorEditTextPreferenceDialogFragment extends EditTextPreferenceDialogFragmentCompat {
    public static ColorEditTextPreferenceDialogFragment newInstance(String str) {
        ColorEditTextPreferenceDialogFragment colorEditTextPreferenceDialogFragment = new ColorEditTextPreferenceDialogFragment();
        Bundle bundle = new Bundle(1);
        bundle.putString("key", str);
        colorEditTextPreferenceDialogFragment.setArguments(bundle);
        return colorEditTextPreferenceDialogFragment;
    }

    @Override // androidx.preference.PreferenceDialogFragmentCompat, androidx.fragment.app.DialogFragment
    @NonNull
    public Dialog onCreateDialog(Bundle bundle) {
        FragmentActivity activity = getActivity();
        AlertDialog.Builder negativeButton = new AlertDialog.Builder(activity).setTitle(getPreference().getDialogTitle()).setIcon(getPreference().getDialogIcon()).setPositiveButton(getPreference().getPositiveButtonText(), (DialogInterface.OnClickListener) this).setNegativeButton(getPreference().getNegativeButtonText(), (DialogInterface.OnClickListener) this);
        View viewOnCreateDialogView = onCreateDialogView(activity);
        if (viewOnCreateDialogView != null) {
            onBindDialogView(viewOnCreateDialogView);
            negativeButton.setView(viewOnCreateDialogView);
        } else {
            negativeButton.setMessage(getPreference().getDialogMessage());
        }
        AlertDialog alertDialogCreate = negativeButton.create();
        alertDialogCreate.getWindow().setSoftInputMode(5);
        return alertDialogCreate;
    }
}
