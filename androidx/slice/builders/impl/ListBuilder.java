package androidx.slice.builders.impl;

import android.app.PendingIntent;
import androidx.annotation.ColorInt;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.annotation.RestrictTo;
import androidx.slice.builders.GridRowBuilder;
import androidx.slice.builders.SelectionBuilder;
import androidx.slice.builders.SliceAction;
import java.time.Duration;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
@RequiresApi(19)
@RestrictTo({RestrictTo.Scope.LIBRARY})
public interface ListBuilder {
    void addAction(SliceAction sliceAction);

    void addGridRow(GridRowBuilder gridRowBuilder);

    void addInputRange(androidx.slice.builders.ListBuilder.InputRangeBuilder inputRangeBuilder);

    void addRange(androidx.slice.builders.ListBuilder.RangeBuilder rangeBuilder);

    void addRow(androidx.slice.builders.ListBuilder.RowBuilder rowBuilder);

    void addSelection(SelectionBuilder selectionBuilder);

    void setColor(@ColorInt int i);

    void setHeader(androidx.slice.builders.ListBuilder.HeaderBuilder headerBuilder);

    void setIsError(boolean z);

    void setKeywords(Set<String> set);

    void setLayoutDirection(int i);

    void setSeeMoreAction(PendingIntent pendingIntent);

    void setSeeMoreRow(androidx.slice.builders.ListBuilder.RowBuilder rowBuilder);

    void setTtl(long j);

    @RequiresApi(26)
    void setTtl(@Nullable Duration duration);
}
