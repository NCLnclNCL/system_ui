package com.color.commons.text;

import android.text.InputFilter;
import android.text.Spanned;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.Toast;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes2.dex */
public class ColorTextUtils {
    private static final String EMOJI_REGEX = "？|⭕|⭐|[🀀-🏿]|[🐀-\u1f7ff]|[☀-⟿]";
    private static final String FILE_NAME_DYNAMIC_REGEX = ".*[\\\\/*:?<>|\"]+?.*";
    private static Pattern sEmojiPattern;
    private static Pattern sFileNameIllegalPattern;

    public static CharSequence filterEmoji(CharSequence charSequence) {
        if (TextUtils.isEmpty(charSequence)) {
            return charSequence;
        }
        if (sEmojiPattern == null) {
            sEmojiPattern = Pattern.compile(EMOJI_REGEX);
        }
        return sEmojiPattern.matcher(charSequence).replaceAll("");
    }

    public static boolean containsEmoji(CharSequence charSequence) {
        if (TextUtils.isEmpty(charSequence)) {
            return false;
        }
        if (sEmojiPattern == null) {
            sEmojiPattern = Pattern.compile(EMOJI_REGEX);
        }
        return sEmojiPattern.matcher(charSequence).find();
    }

    public static boolean containsIllegalCharFileName(CharSequence charSequence) {
        if (TextUtils.isEmpty(charSequence)) {
            return false;
        }
        if (sFileNameIllegalPattern == null) {
            sFileNameIllegalPattern = Pattern.compile(FILE_NAME_DYNAMIC_REGEX);
        }
        return sFileNameIllegalPattern.matcher(charSequence).find();
    }

    public static void addInputFilter(EditText editText, InputFilter inputFilter) {
        int i;
        InputFilter[] inputFilterArr;
        InputFilter[] filters = editText.getFilters();
        if (filters == null) {
            inputFilterArr = new InputFilter[1];
            i = 0;
        } else {
            int length = filters.length;
            i = length;
            inputFilterArr = new InputFilter[length + 1];
        }
        System.arraycopy(filters, 0, inputFilterArr, 0, i);
        inputFilterArr[i] = inputFilter;
        editText.setFilters(inputFilterArr);
    }

    public static void addEmojiInputFilter(EditText editText, final Toast toast) {
        addInputFilter(editText, new InputFilter() { // from class: com.color.commons.text.ColorTextUtils.1
            @Override // android.text.InputFilter
            public CharSequence filter(CharSequence charSequence, int i, int i2, Spanned spanned, int i3, int i4) {
                if (ColorTextUtils.containsEmoji(charSequence)) {
                    Toast toast2 = toast;
                    if (toast2 != null) {
                        toast2.show();
                    }
                    if (spanned != null) {
                        return spanned.subSequence(i3, i4);
                    }
                }
                return charSequence;
            }
        });
    }

    public static void addIllgalFileNameInputFilter(EditText editText, final Toast toast) {
        addInputFilter(editText, new InputFilter() { // from class: com.color.commons.text.ColorTextUtils.2
            @Override // android.text.InputFilter
            public CharSequence filter(CharSequence charSequence, int i, int i2, Spanned spanned, int i3, int i4) {
                if (ColorTextUtils.containsIllegalCharFileName(charSequence)) {
                    Toast toast2 = toast;
                    if (toast2 != null) {
                        toast2.show();
                    }
                    if (spanned != null) {
                        return spanned.subSequence(i3, i4);
                    }
                }
                return charSequence;
            }
        });
    }

    public static void addLengthInputFilter(EditText editText, final int i, final Toast toast) {
        addInputFilter(editText, new InputFilter() { // from class: com.color.commons.text.ColorTextUtils.3
            @Override // android.text.InputFilter
            public CharSequence filter(CharSequence charSequence, int i2, int i3, Spanned spanned, int i4, int i5) {
                int i6;
                if (TextUtils.isEmpty(charSequence)) {
                    return charSequence;
                }
                int length = charSequence.length();
                if (TextUtils.isEmpty(spanned) && length > (i6 = i)) {
                    return charSequence.subSequence(0, i6);
                }
                int length2 = spanned.length();
                int i7 = i;
                int i8 = i7 - length2 > 0 ? i7 - length2 : 0;
                if (length <= i8) {
                    return charSequence;
                }
                Toast toast2 = toast;
                if (toast2 != null) {
                    toast2.show();
                }
                return charSequence.subSequence(0, i8);
            }
        });
    }
}
