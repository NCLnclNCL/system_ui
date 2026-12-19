package com.coloros.systemui.aod.aodclock.settings.signature.view;

import android.content.Context;
import android.text.Editable;
import android.text.InputFilter;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import color.support.v7.app.AlertDialog;
import com.android.systemui.R;
import com.coloros.systemui.keyguard.util.KeyguardUtils;

/* JADX INFO: loaded from: classes2.dex */
public class EditSignatureDialog {
    private static final int MAX_INPUT = 50;
    private AlertDialog mAlertDialog;
    private Context mContext;
    private EditText mEditText;
    private String mHintMessage;
    private String mInputText;
    private Context mKeyboardContext;
    private TextView mLimitView;
    private EditSignatureDialogListener mListener = new EditSignatureDialogListener() { // from class: com.coloros.systemui.aod.aodclock.settings.signature.view.-$$Lambda$EditSignatureDialog$qe5pYHDEhy2EVlx32XpAaaFjV74
        @Override // com.coloros.systemui.aod.aodclock.settings.signature.view.EditSignatureDialog.EditSignatureDialogListener
        public final void onclick(boolean z) {
            EditSignatureDialog.lambda$new$0(z);
        }
    };
    private String mSummary;
    private String mTitle;
    private TextView mTitleView;

    public interface EditSignatureDialogListener {
        void onclick(boolean z);
    }

    static /* synthetic */ void lambda$new$0(boolean z) {
    }

    public void setEditSignatureDialogListener(EditSignatureDialogListener editSignatureDialogListener) {
        this.mListener = editSignatureDialogListener;
    }

    public EditSignatureDialog(Context context) {
        this.mContext = context;
        this.mKeyboardContext = KeyguardUtils.updateDisplayConfiguration(this.mContext);
    }

    public EditSignatureDialog setHint(String str) {
        this.mHintMessage = str;
        EditText editText = this.mEditText;
        if (editText != null) {
            editText.setHint(this.mHintMessage);
        }
        return this;
    }

    public EditSignatureDialog setHint(int i) {
        this.mHintMessage = (String) this.mContext.getText(i);
        return setHint(this.mHintMessage);
    }

    public String getInputText() {
        String str = this.mInputText;
        return str == null ? "" : str;
    }

    public EditSignatureDialog setText(String str) {
        this.mSummary = str;
        String str2 = this.mSummary;
        this.mInputText = str2;
        EditText editText = this.mEditText;
        if (editText != null) {
            editText.setText(str2);
            if (TextUtils.isEmpty(this.mSummary)) {
                this.mEditText.setSelection(this.mSummary.length());
            }
        }
        return this;
    }

    public EditSignatureDialog setText(int i) {
        this.mSummary = (String) this.mContext.getText(i);
        return setText(this.mSummary);
    }

    public EditSignatureDialog setTitle(int i) {
        this.mTitle = (String) this.mContext.getText(i);
        return setTitle(this.mTitle);
    }

    public EditSignatureDialog setTitle(String str) {
        this.mTitle = str;
        TextView textView = this.mTitleView;
        if (textView != null) {
            textView.setText(str);
        }
        return this;
    }

    public void create() {
        AlertDialog alertDialog = this.mAlertDialog;
        if (alertDialog != null && alertDialog.isShowing()) {
            this.mAlertDialog.dismiss();
        }
        this.mAlertDialog = null;
        View viewInflate = ((LayoutInflater) this.mContext.getSystemService("layout_inflater")).inflate(R.layout.edit_dialog_layout, (ViewGroup) null);
        this.mTitleView = (TextView) viewInflate.findViewById(R.id.title);
        this.mEditText = (EditText) viewInflate.findViewById(R.id.edit);
        this.mLimitView = (TextView) viewInflate.findViewById(R.id.word_limit);
        this.mEditText.setEnabled(true);
        this.mEditText.setFocusable(true);
        this.mEditText.setFocusableInTouchMode(true);
        this.mEditText.requestFocus();
        if (!TextUtils.isEmpty(this.mSummary)) {
            this.mEditText.setText(this.mSummary);
            this.mEditText.setSelection(this.mSummary.length());
        }
        int textLength = EmojiReader.INSTANCE.getTextLength(this.mSummary);
        this.mLimitView.setText(textLength + "/50");
        String str = this.mTitle;
        if (str != null) {
            this.mTitleView.setText(str);
        }
        String str2 = this.mHintMessage;
        if (str2 != null) {
            this.mEditText.setHint(str2);
        }
        viewInflate.findViewById(R.id.cancel).setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.aod.aodclock.settings.signature.view.-$$Lambda$EditSignatureDialog$TRQync73CyXkRlMG7YR3xS50HQQ
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$create$1$EditSignatureDialog(view);
            }
        });
        viewInflate.findViewById(R.id.comfire).setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.aod.aodclock.settings.signature.view.-$$Lambda$EditSignatureDialog$1XVeR_y0YrClk6rdbFXxRlu5qXY
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$create$2$EditSignatureDialog(view);
            }
        });
        this.mEditText.setFilters(new InputFilter[]{new InputFilter() { // from class: com.coloros.systemui.aod.aodclock.settings.signature.view.-$$Lambda$EditSignatureDialog$_4jIPLKkQTxwp3p7FIYiGDBKsNE
            @Override // android.text.InputFilter
            public final CharSequence filter(CharSequence charSequence, int i, int i2, Spanned spanned, int i3, int i4) {
                return EditSignatureDialog.lambda$create$3(charSequence, i, i2, spanned, i3, i4);
            }
        }});
        this.mEditText.addTextChangedListener(new TextWatcher() { // from class: com.coloros.systemui.aod.aodclock.settings.signature.view.EditSignatureDialog.1
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
                int textLength2 = !TextUtils.isEmpty(editable) ? EmojiReader.INSTANCE.getTextLength(editable) : 0;
                EditSignatureDialog.this.mLimitView.setText(textLength2 + "/50");
                EditSignatureDialog.this.mInputText = textLength2 > 0 ? editable.toString() : "";
            }
        });
        AlertDialog.Builder builder = new AlertDialog.Builder(this.mContext);
        builder.setView(viewInflate);
        this.mAlertDialog = builder.create();
        this.mAlertDialog.getWindow().setSoftInputMode(5);
    }

    public /* synthetic */ void lambda$create$1$EditSignatureDialog(View view) {
        this.mListener.onclick(false);
    }

    public /* synthetic */ void lambda$create$2$EditSignatureDialog(View view) {
        this.mListener.onclick(true);
    }

    static /* synthetic */ CharSequence lambda$create$3(CharSequence charSequence, int i, int i2, Spanned spanned, int i3, int i4) {
        int textLength = EmojiReader.INSTANCE.getTextLength(spanned);
        int textLength2 = EmojiReader.INSTANCE.getTextLength(charSequence);
        int i5 = 50 - (textLength - (i4 - i3));
        if (i5 <= 0) {
            return "";
        }
        if (i5 >= textLength2) {
            return null;
        }
        int i6 = i5 + i;
        return (Character.isHighSurrogate(charSequence.charAt(i6 + (-1))) && (i6 = i6 + (-1)) == i) ? "" : charSequence.subSequence(i, i6);
    }

    public void show() {
        this.mAlertDialog.show();
    }

    public boolean isShowing() {
        AlertDialog alertDialog = this.mAlertDialog;
        if (alertDialog != null) {
            return alertDialog.isShowing();
        }
        return false;
    }

    public void dismiss() {
        this.mAlertDialog.dismiss();
    }
}
