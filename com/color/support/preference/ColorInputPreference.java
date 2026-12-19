package com.color.support.preference;

import android.content.Context;
import android.content.res.TypedArray;
import android.os.Parcel;
import android.os.Parcelable;
import android.preference.Preference;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.PasswordTransformationMethod;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.preference.PreferenceViewHolder;
import color.support.v4.view.ColorViewCompat;
import color.support.v7.appcompat.R;
import com.color.support.util.ColorDarkModeUtil;
import com.color.support.widget.ColorEditText;

/* JADX INFO: loaded from: classes2.dex */
public class ColorInputPreference extends ColorPreference {
    private static final String ELLIPSIS = "...";
    private static final int TIME_DELAY = 100;
    private CharSequence mContent;
    private Context mContext;
    private ImageView mDeleteButton;
    private ColorEditText mEditText;
    private boolean mEllipsisMode;
    private boolean mEnableEllipsize;
    private boolean mHasFocus;
    private boolean mHasTitle;
    private CharSequence mHint;
    private View mPreferenceView;
    private ContentWatcher mWatcher;

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isEmojiCharacter(char c) {
        return (c == 0 || c == '\t' || c == '\n' || c == '\r' || (c >= ' ' && c <= 55295) || ((c >= 57344 && c <= 65533) || (c >= 0 && c <= 65535))) ? false : true;
    }

    public ColorInputPreference(Context context) {
        this(context, null);
    }

    public ColorInputPreference(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, R.attr.colorInputPreferenceStyle);
    }

    public ColorInputPreference(Context context, AttributeSet attributeSet, int i) {
        this(context, attributeSet, i, 0);
    }

    public ColorInputPreference(Context context, AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i);
        this.mContext = context;
        this.mEditText = new ColorEditText(context, attributeSet);
        this.mEditText.setId(android.R.id.input);
        this.mEditText.setBackgroundResource(0);
        this.mEditText.forceFinishDetach();
        this.mEditText.setSingleLine(true);
        this.mEditText.setPaddingRelative(0, 0, context.getResources().getDimensionPixelSize(R.dimen.color_input_edit_text_padding_end), 0);
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.ColorInputPreference, i, 0);
        this.mContent = typedArrayObtainStyledAttributes.getText(R.styleable.ColorInputPreference_colorContent);
        this.mHint = typedArrayObtainStyledAttributes.getText(R.styleable.ColorInputPreference_colorHint);
        this.mEnableEllipsize = typedArrayObtainStyledAttributes.getBoolean(R.styleable.ColorInputPreference_colorEllipsize, true);
        boolean z = typedArrayObtainStyledAttributes.getBoolean(R.styleable.TextView_android_selectAllOnFocus, false);
        typedArrayObtainStyledAttributes.recycle();
        TypedArray typedArrayObtainStyledAttributes2 = context.obtainStyledAttributes(attributeSet, R.styleable.TextView, i, 0);
        if (z) {
            this.mEditText.postDelayed(new Runnable() { // from class: com.color.support.preference.ColorInputPreference.1
                @Override // java.lang.Runnable
                public void run() {
                    ColorInputPreference.this.mEditText.selectAll();
                }
            }, 100L);
        }
        typedArrayObtainStyledAttributes2.recycle();
        TypedArray typedArrayObtainStyledAttributes3 = context.obtainStyledAttributes(attributeSet, R.styleable.Preference, i, 0);
        this.mHasTitle = typedArrayObtainStyledAttributes3.getText(R.styleable.Preference_android_title) != null;
        typedArrayObtainStyledAttributes3.recycle();
        if (this.mHasTitle) {
            this.mEditText.setGravity(8388629);
            ColorViewCompat.setTextAlignment(this.mEditText, 6);
        } else {
            this.mEditText.setGravity(8388627);
            ColorViewCompat.setTextAlignment(this.mEditText, 5);
        }
    }

    public CharSequence getContent() {
        ColorEditText colorEditText;
        if (!this.mEnableEllipsize && (colorEditText = this.mEditText) != null) {
            return colorEditText.getText();
        }
        return this.mContent;
    }

    public void setContent(CharSequence charSequence) {
        ColorEditText colorEditText;
        if (!this.mEnableEllipsize && (colorEditText = this.mEditText) != null) {
            colorEditText.setText(charSequence);
            this.mContent = charSequence;
            return;
        }
        if (!TextUtils.equals(this.mContent, charSequence)) {
            notifyChanged();
        }
        boolean zShouldDisableDependents = shouldDisableDependents();
        this.mContent = charSequence;
        if (charSequence != null) {
            persistString(charSequence.toString());
        }
        boolean zShouldDisableDependents2 = shouldDisableDependents();
        if (zShouldDisableDependents2 != zShouldDisableDependents) {
            notifyDependencyChange(zShouldDisableDependents2);
        }
    }

    public CharSequence getHint() {
        return this.mHint;
    }

    public void setHint(CharSequence charSequence) {
        if ((charSequence != null || this.mHint == null) && (charSequence == null || charSequence.equals(this.mHint))) {
            return;
        }
        this.mHint = charSequence;
        notifyChanged();
    }

    public View getPreferenceView() {
        return this.mPreferenceView;
    }

    public ColorEditText getEditText() {
        return this.mEditText;
    }

    @Override // androidx.preference.Preference
    protected Object onGetDefaultValue(TypedArray typedArray, int i) {
        return typedArray.getString(i);
    }

    @Override // androidx.preference.Preference
    protected void onSetInitialValue(boolean z, Object obj) {
        if (TextUtils.isEmpty(this.mContent)) {
            return;
        }
        setContent(z ? getPersistedString(this.mContent.toString()) : (String) obj);
    }

    @Override // androidx.preference.Preference
    public boolean shouldDisableDependents() {
        return TextUtils.isEmpty(this.mContent) || super.shouldDisableDependents();
    }

    @Override // com.color.support.preference.ColorPreference, androidx.preference.Preference
    public void onBindViewHolder(PreferenceViewHolder preferenceViewHolder) {
        ImageView imageView;
        super.onBindViewHolder(preferenceViewHolder);
        this.mPreferenceView = preferenceViewHolder.findViewById(R.id.color_preference);
        ViewGroup viewGroup = (ViewGroup) this.mPreferenceView.findViewById(R.id.edittext_container);
        if (viewGroup != null) {
            if (!this.mEditText.equals((EditText) viewGroup.findViewById(android.R.id.input))) {
                ViewParent parent = this.mEditText.getParent();
                if (parent != null) {
                    ((ViewGroup) parent).removeView(this.mEditText);
                }
                viewGroup.removeAllViews();
                viewGroup.addView(this.mEditText, -1, -2);
            }
        }
        this.mDeleteButton = (ImageView) this.mPreferenceView.findViewById(android.R.id.button1);
        if (this.mEditText == null || (imageView = this.mDeleteButton) == null) {
            return;
        }
        ColorDarkModeUtil.setForceDarkAllow(imageView, false);
        if (this.mHasTitle) {
            this.mDeleteButton.setVisibility(8);
        } else {
            this.mDeleteButton.setVisibility(4);
            this.mEditText.setTextSize(0, ((TextView) this.mPreferenceView.findViewById(android.R.id.title)).getTextSize());
            this.mDeleteButton.setOnClickListener(new View.OnClickListener() { // from class: com.color.support.preference.ColorInputPreference.2
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    ColorInputPreference.this.mEditText.setText("");
                    ColorInputPreference.this.mEditText.requestFocus();
                    ColorInputPreference.this.mDeleteButton.setVisibility(4);
                }
            });
        }
        if (this.mEditText.getTransformationMethod() instanceof PasswordTransformationMethod) {
            this.mEnableEllipsize = false;
        }
        final CharSequence content = getContent();
        if (!TextUtils.isEmpty(content)) {
            this.mEditText.post(new Runnable() { // from class: com.color.support.preference.ColorInputPreference.3
                @Override // java.lang.Runnable
                public void run() {
                    String str;
                    int width = (ColorInputPreference.this.mEditText.getWidth() - ColorInputPreference.this.mEditText.getCompoundPaddingLeft()) - ColorInputPreference.this.mEditText.getCompoundPaddingRight();
                    String string = content.toString();
                    int iBreakText = ColorInputPreference.this.mEditText.getPaint().breakText(string, true, width, null);
                    if (iBreakText == string.length() || !ColorInputPreference.this.mEnableEllipsize) {
                        ColorInputPreference.this.mEllipsisMode = false;
                    } else {
                        if (ColorInputPreference.this.isEmojiCharacter(string.charAt(iBreakText))) {
                            str = string.substring(0, iBreakText - 2) + ColorInputPreference.ELLIPSIS;
                        } else {
                            str = string.substring(0, iBreakText - 1) + ColorInputPreference.ELLIPSIS;
                        }
                        string = str;
                        ColorInputPreference.this.mEllipsisMode = true;
                    }
                    ColorInputPreference.this.mEditText.setText(string);
                }
            });
        }
        CharSequence hint = getHint();
        if (!TextUtils.isEmpty(hint)) {
            this.mEditText.setHint(hint);
        }
        if (this.mHasFocus) {
            this.mEditText.requestFocus();
        } else {
            this.mEditText.clearFocus();
        }
        this.mEditText.setEnabled(isEnabled());
        this.mEditText.setOnFocusChangeListener(new View.OnFocusChangeListener() { // from class: com.color.support.preference.ColorInputPreference.4
            @Override // android.view.View.OnFocusChangeListener
            public void onFocusChange(View view, boolean z) {
                String str;
                EditText editText = (EditText) view;
                ColorInputPreference.this.mHasFocus = z;
                if (ColorInputPreference.this.mWatcher == null) {
                    ColorInputPreference colorInputPreference = ColorInputPreference.this;
                    colorInputPreference.mWatcher = new ContentWatcher();
                }
                CharSequence charSequence = ColorInputPreference.this.mContent;
                if (z) {
                    if (ColorInputPreference.this.mEllipsisMode) {
                        boolean z2 = charSequence != null && ColorInputPreference.this.mEditText.getSelectionStart() == 0 && ColorInputPreference.this.mEditText.getSelectionEnd() == charSequence.length();
                        editText.setText(ColorInputPreference.this.mContent);
                        if (z2) {
                            editText.selectAll();
                        }
                    }
                    editText.addTextChangedListener(ColorInputPreference.this.mWatcher);
                } else {
                    editText.removeTextChangedListener(ColorInputPreference.this.mWatcher);
                    ColorInputPreference colorInputPreference2 = ColorInputPreference.this;
                    if (colorInputPreference2.callChangeListener(colorInputPreference2.mContent) && ColorInputPreference.this.mEnableEllipsize) {
                        ColorInputPreference colorInputPreference3 = ColorInputPreference.this;
                        colorInputPreference3.setContent(colorInputPreference3.mContent);
                    }
                    if (charSequence != null) {
                        int width = (ColorInputPreference.this.mEditText.getWidth() - ColorInputPreference.this.mEditText.getCompoundPaddingLeft()) - ColorInputPreference.this.mEditText.getCompoundPaddingRight();
                        String string = charSequence.toString();
                        int iBreakText = editText.getPaint().breakText(string, true, width, null);
                        if (iBreakText == string.length() || !ColorInputPreference.this.mEnableEllipsize) {
                            ColorInputPreference.this.mEllipsisMode = false;
                        } else {
                            if (ColorInputPreference.this.isEmojiCharacter(string.charAt(iBreakText))) {
                                str = string.substring(0, iBreakText - 2) + ColorInputPreference.ELLIPSIS;
                            } else {
                                str = string.substring(0, iBreakText - 1) + ColorInputPreference.ELLIPSIS;
                            }
                            ColorInputPreference.this.mEllipsisMode = true;
                            editText.setText(str);
                        }
                    }
                }
                ColorInputPreference colorInputPreference4 = ColorInputPreference.this;
                colorInputPreference4.updateDeleteButton(z, TextUtils.isEmpty(colorInputPreference4.mContent));
            }
        });
    }

    private class ContentWatcher implements TextWatcher {
        @Override // android.text.TextWatcher
        public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
        }

        @Override // android.text.TextWatcher
        public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
        }

        private ContentWatcher() {
        }

        @Override // android.text.TextWatcher
        public void afterTextChanged(Editable editable) {
            if (!editable.toString().contains(ColorInputPreference.ELLIPSIS) && ColorInputPreference.this.mEnableEllipsize) {
                ColorInputPreference.this.mContent = editable.toString();
            }
            ColorInputPreference colorInputPreference = ColorInputPreference.this;
            colorInputPreference.updateDeleteButton(true, TextUtils.isEmpty(colorInputPreference.mContent));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateDeleteButton(boolean z, boolean z2) {
        ImageView imageView = this.mDeleteButton;
        if (imageView == null) {
            return;
        }
        if (this.mHasTitle) {
            imageView.setVisibility(8);
        } else if (z && !z2) {
            imageView.setVisibility(0);
        } else {
            this.mDeleteButton.setVisibility(4);
        }
    }

    @Override // androidx.preference.Preference
    protected Parcelable onSaveInstanceState() {
        Parcelable parcelableOnSaveInstanceState = super.onSaveInstanceState();
        if (isPersistent()) {
            return parcelableOnSaveInstanceState;
        }
        SavedState savedState = new SavedState(parcelableOnSaveInstanceState);
        CharSequence charSequence = this.mContent;
        if (charSequence != null) {
            savedState.mText = charSequence.toString();
        }
        return savedState;
    }

    @Override // androidx.preference.Preference
    protected void onRestoreInstanceState(Parcelable parcelable) {
        if (parcelable == null || !parcelable.getClass().equals(SavedState.class)) {
            super.onRestoreInstanceState(parcelable);
            return;
        }
        SavedState savedState = (SavedState) parcelable;
        super.onRestoreInstanceState(savedState.getSuperState());
        setContent(savedState.mText);
    }

    private static class SavedState extends Preference.BaseSavedState {
        public static final Parcelable.Creator<SavedState> CREATOR = new Parcelable.Creator<SavedState>() { // from class: com.color.support.preference.ColorInputPreference.SavedState.1
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public SavedState createFromParcel(Parcel parcel) {
                return new SavedState(parcel);
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public SavedState[] newArray(int i) {
                return new SavedState[i];
            }
        };
        String mText;

        public SavedState(Parcel parcel) {
            super(parcel);
            this.mText = parcel.readString();
        }

        @Override // android.view.AbsSavedState, android.os.Parcelable
        public void writeToParcel(Parcel parcel, int i) {
            super.writeToParcel(parcel, i);
            parcel.writeString(this.mText);
        }

        public SavedState(Parcelable parcelable) {
            super(parcelable);
        }
    }
}
