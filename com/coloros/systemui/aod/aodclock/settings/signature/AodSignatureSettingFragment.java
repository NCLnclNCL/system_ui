package com.coloros.systemui.aod.aodclock.settings.signature;

import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListAdapter;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import color.support.v7.app.AlertDialog;
import com.android.systemui.R;
import com.coloros.systemui.aod.aodclock.settings.signature.constant.AodSignatureConstants;
import com.coloros.systemui.aod.aodclock.settings.signature.constant.AodSignatureData;
import com.coloros.systemui.aod.aodclock.settings.signature.view.EditSignatureDialog;

/* JADX INFO: loaded from: classes2.dex */
public class AodSignatureSettingFragment extends PreferenceFragmentCompat implements Preference.OnPreferenceClickListener {
    private EditSignatureDialog mEditDialog;
    private Preference mEditPrefence;
    private AlertDialog mFontTypefaceDialog;
    private Preference mTypefacePrefence;
    private String KEY_TYPEFACE_PREF = "key_font_typeface";
    private String KEY_EDIT_PREF = "key_text";
    private String[] mFontTypeFaces = {AodSignatureConstants.FONT_GILROY_BOLD, AodSignatureConstants.FONT_GILROY_LIGHT, AodSignatureConstants.FONT_GILROY_MEDIUM, AodSignatureConstants.FONT_GILROY_SEMIBOLD};

    public static AodSignatureSettingFragment newInstance() {
        return new AodSignatureSettingFragment();
    }

    @Override // androidx.preference.PreferenceFragmentCompat
    public void onCreatePreferences(Bundle bundle, String str) {
        addPreferencesFromResource(R.xml.aod_signature_settings);
    }

    @Override // androidx.preference.PreferenceFragmentCompat
    protected void onBindPreferences() {
        super.onBindPreferences();
        this.mTypefacePrefence = findPreference(this.KEY_TYPEFACE_PREF);
        this.mTypefacePrefence.setSummary(this.mFontTypeFaces[AodSignatureData.getInstance(getActivity()).getPreviewFontTypefaceIndex()]);
        this.mTypefacePrefence.setOnPreferenceClickListener(this);
        this.mEditPrefence = findPreference(this.KEY_EDIT_PREF);
        this.mEditPrefence.setSummary(AodSignatureData.getInstance(getActivity()).getPreviewSignatureText().replace("\n", " "));
        this.mEditPrefence.setOnPreferenceClickListener(this);
    }

    @Override // androidx.preference.Preference.OnPreferenceClickListener
    public boolean onPreferenceClick(Preference preference) {
        if (preference == this.mTypefacePrefence) {
            AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
            builder.setSingleChoiceItems((ListAdapter) new CheckedItemAdapter(getActivity(), R.layout.aod_single_choice, android.R.id.text1, this.mFontTypeFaces), AodSignatureData.getInstance(getActivity()).getPreviewFontTypefaceIndex(), new DialogInterface.OnClickListener() { // from class: com.coloros.systemui.aod.aodclock.settings.signature.-$$Lambda$AodSignatureSettingFragment$g6hd4nP4kky5EFRrF_vt0JglOS8
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    this.f$0.lambda$onPreferenceClick$0$AodSignatureSettingFragment(dialogInterface, i);
                }
            });
            this.mFontTypefaceDialog = builder.create();
            this.mFontTypefaceDialog.show();
            return true;
        }
        if (this.mEditPrefence != preference) {
            return true;
        }
        this.mEditDialog = new EditSignatureDialog(getActivity());
        this.mEditDialog.setTitle(R.string.aod_signature_string_title);
        this.mEditDialog.setText(AodSignatureData.getInstance(getActivity()).getPreviewSignatureText());
        this.mEditDialog.setHint(R.string.aod_signature_string);
        this.mEditDialog.setEditSignatureDialogListener(new EditSignatureDialog.EditSignatureDialogListener() { // from class: com.coloros.systemui.aod.aodclock.settings.signature.-$$Lambda$AodSignatureSettingFragment$ljrCPzA7sby2dPCe3K3ytA22m94
            @Override // com.coloros.systemui.aod.aodclock.settings.signature.view.EditSignatureDialog.EditSignatureDialogListener
            public final void onclick(boolean z) {
                this.f$0.lambda$onPreferenceClick$1$AodSignatureSettingFragment(z);
            }
        });
        this.mEditDialog.create();
        this.mEditDialog.show();
        return true;
    }

    public /* synthetic */ void lambda$onPreferenceClick$0$AodSignatureSettingFragment(DialogInterface dialogInterface, int i) {
        AodSignatureData.getInstance(getActivity()).setPreviewFontTypeface(i);
        AodSignatureData.getInstance(getActivity()).notifyDataChange();
        this.mTypefacePrefence.setSummary(this.mFontTypeFaces[AodSignatureData.getInstance(getActivity()).getPreviewFontTypefaceIndex()]);
        this.mFontTypefaceDialog.dismiss();
    }

    public /* synthetic */ void lambda$onPreferenceClick$1$AodSignatureSettingFragment(boolean z) {
        if (z) {
            AodSignatureData.getInstance(getActivity()).setPreviewSignatureText(this.mEditDialog.getInputText());
            AodSignatureData.getInstance(getActivity()).notifyDataChange();
            this.mEditPrefence.setSummary(AodSignatureData.getInstance(getActivity()).getPreviewSignatureText().replace("\n", " "));
        }
        this.mEditDialog.dismiss();
    }

    @Override // androidx.preference.PreferenceFragmentCompat, androidx.fragment.app.Fragment
    public void onStop() {
        super.onStop();
        AlertDialog alertDialog = this.mFontTypefaceDialog;
        if (alertDialog != null && alertDialog.isShowing()) {
            this.mFontTypefaceDialog.dismiss();
        }
        this.mFontTypefaceDialog = null;
        EditSignatureDialog editSignatureDialog = this.mEditDialog;
        if (editSignatureDialog != null && editSignatureDialog.isShowing()) {
            this.mEditDialog.dismiss();
        }
        this.mEditDialog = null;
    }

    private static class CheckedItemAdapter extends ArrayAdapter<CharSequence> {
        @Override // android.widget.ArrayAdapter, android.widget.Adapter
        public long getItemId(int i) {
            return i;
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public boolean hasStableIds() {
            return true;
        }

        public CheckedItemAdapter(Context context, int i, int i2, CharSequence[] charSequenceArr) {
            super(context, i, i2, charSequenceArr);
        }

        @Override // android.widget.ArrayAdapter, android.widget.Adapter
        public View getView(int i, View view, ViewGroup viewGroup) {
            return super.getView(i, view, viewGroup);
        }
    }
}
