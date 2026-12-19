package androidx.slice;

import android.app.PendingIntent;
import android.app.RemoteInput;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Parcelable;
import android.text.Annotation;
import android.text.ParcelableSpan;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.format.DateUtils;
import android.text.style.AlignmentSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.annotation.RestrictTo;
import androidx.core.graphics.drawable.IconCompat;
import androidx.core.util.Pair;
import androidx.slice.compat.SliceProviderCompat;
import androidx.slice.core.SliceHints;
import androidx.versionedparcelable.CustomVersionedParcelable;
import com.oppo.music.utils.OnlineUtils;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import kotlin.text.Typography;

/* JADX INFO: loaded from: classes.dex */
@RequiresApi(19)
public final class SliceItem extends CustomVersionedParcelable {
    private static final String FORMAT = "format";
    private static final String HINTS = "hints";
    private static final String OBJ = "obj";
    private static final String OBJ_2 = "obj_2";
    private static final String SLICE_CONTENT = "androidx.slice.content";
    private static final String SLICE_CONTENT_SENSITIVE = "sensitive";
    private static final String SUBTYPE = "subtype";
    String mFormat;

    @RestrictTo({RestrictTo.Scope.LIBRARY})
    protected String[] mHints;
    SliceItemHolder mHolder;
    Object mObj;
    CharSequence mSanitizedText;
    String mSubType;

    @RestrictTo({RestrictTo.Scope.LIBRARY_GROUP_PREFIX})
    public interface ActionHandler {
        void onAction(SliceItem sliceItem, Context context, Intent intent);
    }

    @Retention(RetentionPolicy.SOURCE)
    @RestrictTo({RestrictTo.Scope.LIBRARY})
    public @interface SliceType {
    }

    @RestrictTo({RestrictTo.Scope.LIBRARY_GROUP})
    public SliceItem(Object obj, String str, String str2, String[] strArr) {
        this.mHints = Slice.NO_HINTS;
        this.mFormat = "text";
        this.mSubType = null;
        this.mHints = strArr;
        this.mFormat = str;
        this.mSubType = str2;
        this.mObj = obj;
    }

    @RestrictTo({RestrictTo.Scope.LIBRARY_GROUP})
    public SliceItem(Object obj, String str, String str2, List<String> list) {
        this(obj, str, str2, (String[]) list.toArray(new String[list.size()]));
    }

    @RestrictTo({RestrictTo.Scope.LIBRARY_GROUP})
    public SliceItem() {
        this.mHints = Slice.NO_HINTS;
        this.mFormat = "text";
        this.mSubType = null;
    }

    @RestrictTo({RestrictTo.Scope.LIBRARY_GROUP})
    public SliceItem(PendingIntent pendingIntent, Slice slice, String str, String str2, String[] strArr) {
        this(new Pair(pendingIntent, slice), str, str2, strArr);
    }

    @RestrictTo({RestrictTo.Scope.LIBRARY_GROUP})
    public SliceItem(ActionHandler actionHandler, Slice slice, String str, String str2, String[] strArr) {
        this(new Pair(actionHandler, slice), str, str2, strArr);
    }

    @NonNull
    public List<String> getHints() {
        return Arrays.asList(this.mHints);
    }

    @NonNull
    @RestrictTo({RestrictTo.Scope.LIBRARY})
    public String[] getHintArray() {
        return this.mHints;
    }

    @RestrictTo({RestrictTo.Scope.LIBRARY_GROUP})
    public void addHint(String str) {
        this.mHints = (String[]) ArrayUtils.appendElement(String.class, this.mHints, str);
    }

    public String getFormat() {
        return this.mFormat;
    }

    public String getSubType() {
        return this.mSubType;
    }

    public CharSequence getText() {
        return (CharSequence) this.mObj;
    }

    @RestrictTo({RestrictTo.Scope.LIBRARY_GROUP_PREFIX})
    public CharSequence getSanitizedText() {
        if (this.mSanitizedText == null) {
            this.mSanitizedText = sanitizeText(getText());
        }
        return this.mSanitizedText;
    }

    @Nullable
    public CharSequence getRedactedText() {
        return redactSensitiveText(getText());
    }

    public IconCompat getIcon() {
        return (IconCompat) this.mObj;
    }

    /* JADX WARN: Multi-variable type inference failed */
    public PendingIntent getAction() {
        F f = ((Pair) this.mObj).first;
        if (f instanceof PendingIntent) {
            return (PendingIntent) f;
        }
        return null;
    }

    public void fireAction(@Nullable Context context, @Nullable Intent intent) throws PendingIntent.CanceledException {
        fireActionInternal(context, intent);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @RestrictTo({RestrictTo.Scope.LIBRARY_GROUP_PREFIX})
    public boolean fireActionInternal(@Nullable Context context, @Nullable Intent intent) throws PendingIntent.CanceledException {
        F f = ((Pair) this.mObj).first;
        if (f instanceof PendingIntent) {
            ((PendingIntent) f).send(context, 0, intent, null, null);
            return false;
        }
        ((ActionHandler) f).onAction(this, context, intent);
        return true;
    }

    @RequiresApi(20)
    @RestrictTo({RestrictTo.Scope.LIBRARY_GROUP_PREFIX})
    public RemoteInput getRemoteInput() {
        return (RemoteInput) this.mObj;
    }

    public int getInt() {
        return ((Integer) this.mObj).intValue();
    }

    /* JADX WARN: Multi-variable type inference failed */
    public Slice getSlice() {
        if ("action".equals(getFormat())) {
            return (Slice) ((Pair) this.mObj).second;
        }
        return (Slice) this.mObj;
    }

    public long getLong() {
        return ((Long) this.mObj).longValue();
    }

    public boolean hasHint(String str) {
        return ArrayUtils.contains(this.mHints, str);
    }

    @RestrictTo({RestrictTo.Scope.LIBRARY})
    public SliceItem(Bundle bundle) {
        this.mHints = Slice.NO_HINTS;
        this.mFormat = "text";
        this.mSubType = null;
        this.mHints = bundle.getStringArray(HINTS);
        this.mFormat = bundle.getString(FORMAT);
        this.mSubType = bundle.getString(SUBTYPE);
        this.mObj = readObj(this.mFormat, bundle);
    }

    @RestrictTo({RestrictTo.Scope.LIBRARY})
    public Bundle toBundle() {
        Bundle bundle = new Bundle();
        bundle.putStringArray(HINTS, this.mHints);
        bundle.putString(FORMAT, this.mFormat);
        bundle.putString(SUBTYPE, this.mSubType);
        writeObj(bundle, this.mObj, this.mFormat);
        return bundle;
    }

    @RestrictTo({RestrictTo.Scope.LIBRARY})
    public boolean hasHints(String[] strArr) {
        if (strArr == null) {
            return true;
        }
        for (String str : strArr) {
            if (!TextUtils.isEmpty(str) && !ArrayUtils.contains(this.mHints, str)) {
                return false;
            }
        }
        return true;
    }

    @RestrictTo({RestrictTo.Scope.LIBRARY_GROUP})
    public boolean hasAnyHints(String... strArr) {
        if (strArr == null) {
            return false;
        }
        for (String str : strArr) {
            if (ArrayUtils.contains(this.mHints, str)) {
                return true;
            }
        }
        return false;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:26:0x004e  */
    /* JADX WARN: Multi-variable type inference failed */
    private void writeObj(Bundle bundle, Object obj, String str) {
        switch (str) {
            case "image":
                bundle.putBundle(OBJ, ((IconCompat) obj).toBundle());
                break;
            case "input":
                bundle.putParcelable(OBJ, (Parcelable) obj);
                break;
            case "slice":
                bundle.putParcelable(OBJ, ((Slice) obj).toBundle());
                break;
            case "action":
                Pair pair = (Pair) obj;
                bundle.putParcelable(OBJ, (PendingIntent) pair.first);
                bundle.putBundle(OBJ_2, ((Slice) pair.second).toBundle());
                break;
            case "text":
                bundle.putCharSequence(OBJ, (CharSequence) obj);
                break;
            case "int":
                bundle.putInt(OBJ, ((Integer) this.mObj).intValue());
                break;
            case "long":
                bundle.putLong(OBJ, ((Long) this.mObj).longValue());
                break;
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:26:0x004e  */
    private static Object readObj(String str, Bundle bundle) {
        switch (str) {
            case "image":
                return IconCompat.createFromBundle(bundle.getBundle(OBJ));
            case "input":
                return bundle.getParcelable(OBJ);
            case "slice":
                return new Slice(bundle.getBundle(OBJ));
            case "text":
                return bundle.getCharSequence(OBJ);
            case "action":
                return new Pair(bundle.getParcelable(OBJ), new Slice(bundle.getBundle(OBJ_2)));
            case "int":
                return Integer.valueOf(bundle.getInt(OBJ));
            case "long":
                return Long.valueOf(bundle.getLong(OBJ));
            default:
                throw new RuntimeException("Unsupported type " + str);
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:26:0x004e  */
    @RestrictTo({RestrictTo.Scope.LIBRARY})
    public static String typeToString(String str) {
        switch (str) {
            case "slice":
                return "Slice";
            case "text":
                return "Text";
            case "image":
                return "Image";
            case "action":
                return "Action";
            case "int":
                return "Int";
            case "long":
                return "Long";
            case "input":
                return "RemoteInput";
            default:
                return "Unrecognized format: " + str;
        }
    }

    public String toString() {
        return toString("");
    }

    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
    @RestrictTo({RestrictTo.Scope.LIBRARY})
    public String toString(String str) {
        StringBuilder sb = new StringBuilder();
        sb.append(str);
        sb.append(getFormat());
        if (getSubType() != null) {
            sb.append(Typography.less);
            sb.append(getSubType());
            sb.append(Typography.greater);
        }
        sb.append(' ');
        String[] strArr = this.mHints;
        if (strArr.length > 0) {
            Slice.appendHints(sb, strArr);
            sb.append(' ');
        }
        String str2 = str + "  ";
        String format = getFormat();
        byte b = -1;
        switch (format.hashCode()) {
            case -1422950858:
                if (format.equals("action")) {
                    b = 1;
                }
                break;
            case 104431:
                if (format.equals("int")) {
                    b = 4;
                }
                break;
            case 3327612:
                if (format.equals("long")) {
                    b = 5;
                }
                break;
            case 3556653:
                if (format.equals("text")) {
                    b = 2;
                }
                break;
            case 100313435:
                if (format.equals(OnlineUtils.BAIDU_CACHE_IMAGE_DIR_NAME)) {
                    b = 3;
                }
                break;
            case 109526418:
                if (format.equals(SliceProviderCompat.EXTRA_SLICE)) {
                    b = 0;
                }
                break;
        }
        if (b == 0) {
            sb.append("{\n");
            sb.append(getSlice().toString(str2));
            sb.append('\n');
            sb.append(str);
            sb.append('}');
        } else if (b == 1) {
            Object obj = ((Pair) this.mObj).first;
            sb.append('[');
            sb.append(obj);
            sb.append("] ");
            sb.append("{\n");
            sb.append(getSlice().toString(str2));
            sb.append('\n');
            sb.append(str);
            sb.append('}');
        } else if (b == 2) {
            sb.append(Typography.quote);
            sb.append(getText());
            sb.append(Typography.quote);
        } else if (b == 3) {
            sb.append(getIcon());
        } else if (b != 4) {
            if (b == 5) {
                if (!SliceHints.SUBTYPE_MILLIS.equals(getSubType())) {
                    sb.append(getLong());
                    sb.append('L');
                } else if (getLong() == -1) {
                    sb.append("INFINITY");
                } else {
                    sb.append(DateUtils.getRelativeTimeSpanString(getLong(), Calendar.getInstance().getTimeInMillis(), 1000L, 262144));
                }
            } else {
                sb.append(typeToString(getFormat()));
            }
        } else if ("color".equals(getSubType())) {
            int i = getInt();
            sb.append(String.format("a=0x%02x r=0x%02x g=0x%02x b=0x%02x", Integer.valueOf(Color.alpha(i)), Integer.valueOf(Color.red(i)), Integer.valueOf(Color.green(i)), Integer.valueOf(Color.blue(i))));
        } else if ("layout_direction".equals(getSubType())) {
            sb.append(layoutDirectionToString(getInt()));
        } else {
            sb.append(getInt());
        }
        sb.append("\n");
        return sb.toString();
    }

    @Override // androidx.versionedparcelable.CustomVersionedParcelable
    public void onPreParceling(boolean z) {
        this.mHolder = new SliceItemHolder(this.mFormat, this.mObj, z);
    }

    @Override // androidx.versionedparcelable.CustomVersionedParcelable
    public void onPostParceling() {
        SliceItemHolder sliceItemHolder = this.mHolder;
        if (sliceItemHolder != null) {
            this.mObj = sliceItemHolder.getObj(this.mFormat);
            this.mHolder.release();
        } else {
            this.mObj = null;
        }
        this.mHolder = null;
    }

    @NonNull
    public static ParcelableSpan createSensitiveSpan() {
        return new Annotation(SLICE_CONTENT, SLICE_CONTENT_SENSITIVE);
    }

    private static String layoutDirectionToString(int i) {
        if (i == 0) {
            return "LTR";
        }
        if (i == 1) {
            return "RTL";
        }
        if (i != 2) {
            return i != 3 ? Integer.toString(i) : "LOCALE";
        }
        return "INHERIT";
    }

    private static CharSequence redactSensitiveText(CharSequence charSequence) {
        if (charSequence instanceof Spannable) {
            return redactSpannableText((Spannable) charSequence);
        }
        return ((charSequence instanceof Spanned) && isRedactionNeeded((Spanned) charSequence)) ? redactSpannableText(new SpannableString(charSequence)) : charSequence;
    }

    private static boolean isRedactionNeeded(Spanned spanned) {
        for (Annotation annotation : (Annotation[]) spanned.getSpans(0, spanned.length(), Annotation.class)) {
            if (SLICE_CONTENT.equals(annotation.getKey()) && SLICE_CONTENT_SENSITIVE.equals(annotation.getValue())) {
                return true;
            }
        }
        return false;
    }

    private static CharSequence redactSpannableText(Spannable spannable) {
        Spannable spannableAppend = spannable;
        for (Annotation annotation : (Annotation[]) spannable.getSpans(0, spannable.length(), Annotation.class)) {
            if (SLICE_CONTENT.equals(annotation.getKey()) && SLICE_CONTENT_SENSITIVE.equals(annotation.getValue())) {
                int spanStart = spannable.getSpanStart(annotation);
                int spanEnd = spannable.getSpanEnd(annotation);
                spannableAppend = new SpannableStringBuilder().append(spannableAppend.subSequence(0, spanStart)).append((CharSequence) createRedacted(spanEnd - spanStart)).append(spannableAppend.subSequence(spanEnd, spannable.length()));
            }
        }
        return spannableAppend;
    }

    private static String createRedacted(int i) {
        StringBuilder sb = new StringBuilder();
        for (int i2 = 0; i2 < i; i2++) {
            sb.append('*');
        }
        return sb.toString();
    }

    private static CharSequence sanitizeText(CharSequence charSequence) {
        if (charSequence instanceof Spannable) {
            fixSpannableText((Spannable) charSequence);
            return charSequence;
        }
        if (!(charSequence instanceof Spanned) || checkSpannedText((Spanned) charSequence)) {
            return charSequence;
        }
        SpannableString spannableString = new SpannableString(charSequence);
        fixSpannableText(spannableString);
        return spannableString;
    }

    private static boolean checkSpannedText(Spanned spanned) {
        for (Object obj : spanned.getSpans(0, spanned.length(), Object.class)) {
            if (!checkSpan(obj)) {
                return false;
            }
        }
        return true;
    }

    private static void fixSpannableText(Spannable spannable) {
        for (Object obj : spannable.getSpans(0, spannable.length(), Object.class)) {
            Object objFixSpan = fixSpan(obj);
            if (objFixSpan != obj) {
                if (objFixSpan != null) {
                    spannable.setSpan(objFixSpan, spannable.getSpanStart(obj), spannable.getSpanEnd(obj), spannable.getSpanFlags(obj));
                }
                spannable.removeSpan(obj);
            }
        }
    }

    private static boolean checkSpan(Object obj) {
        return (obj instanceof AlignmentSpan) || (obj instanceof ForegroundColorSpan) || (obj instanceof RelativeSizeSpan) || (obj instanceof StyleSpan);
    }

    private static Object fixSpan(Object obj) {
        if (checkSpan(obj)) {
            return obj;
        }
        return null;
    }
}
