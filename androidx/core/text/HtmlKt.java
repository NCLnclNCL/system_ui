package androidx.core.text;

import android.text.Html;
import android.text.Spanned;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/* JADX INFO: compiled from: Html.kt */
/* JADX INFO: loaded from: classes.dex */
@Metadata(bv = {1, 0, 2}, d1 = {"\u0000 \n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\u001a/\u0010\u0000\u001a\u00020\u0001*\u00020\u00022\b\b\u0002\u0010\u0003\u001a\u00020\u00042\n\b\u0002\u0010\u0005\u001a\u0004\u0018\u00010\u00062\n\b\u0002\u0010\u0007\u001a\u0004\u0018\u00010\bH\u0086\b\u001a\u0017\u0010\t\u001a\u00020\u0002*\u00020\u00012\b\b\u0002\u0010\n\u001a\u00020\u0004H\u0086\b¨\u0006\u000b"}, d2 = {"parseAsHtml", "Landroid/text/Spanned;", "", "flags", "", "imageGetter", "Landroid/text/Html$ImageGetter;", "tagHandler", "Landroid/text/Html$TagHandler;", "toHtml", "option", "core-ktx_release"}, k = 2, mv = {1, 1, 10})
public final class HtmlKt {
    @NotNull
    public static /* bridge */ /* synthetic */ Spanned parseAsHtml$default(String receiver, int i, Html.ImageGetter imageGetter, Html.TagHandler tagHandler, int i2, Object obj) {
        if ((i2 & 1) != 0) {
            i = 0;
        }
        if ((i2 & 2) != 0) {
            imageGetter = (Html.ImageGetter) null;
        }
        if ((i2 & 4) != 0) {
            tagHandler = (Html.TagHandler) null;
        }
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        Spanned spannedFromHtml = HtmlCompat.fromHtml(receiver, i, imageGetter, tagHandler);
        Intrinsics.checkExpressionValueIsNotNull(spannedFromHtml, "HtmlCompat.fromHtml(this… imageGetter, tagHandler)");
        return spannedFromHtml;
    }

    @NotNull
    public static final Spanned parseAsHtml(@NotNull String receiver, int i, @Nullable Html.ImageGetter imageGetter, @Nullable Html.TagHandler tagHandler) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        Spanned spannedFromHtml = HtmlCompat.fromHtml(receiver, i, imageGetter, tagHandler);
        Intrinsics.checkExpressionValueIsNotNull(spannedFromHtml, "HtmlCompat.fromHtml(this… imageGetter, tagHandler)");
        return spannedFromHtml;
    }

    @NotNull
    public static /* bridge */ /* synthetic */ String toHtml$default(Spanned receiver, int i, int i2, Object obj) {
        if ((i2 & 1) != 0) {
            i = 0;
        }
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        String html = HtmlCompat.toHtml(receiver, i);
        Intrinsics.checkExpressionValueIsNotNull(html, "HtmlCompat.toHtml(this, option)");
        return html;
    }

    @NotNull
    public static final String toHtml(@NotNull Spanned receiver, int i) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        String html = HtmlCompat.toHtml(receiver, i);
        Intrinsics.checkExpressionValueIsNotNull(html, "HtmlCompat.toHtml(this, option)");
        return html;
    }
}
