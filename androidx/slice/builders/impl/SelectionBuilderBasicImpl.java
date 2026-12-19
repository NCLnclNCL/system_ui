package androidx.slice.builders.impl;

import androidx.annotation.RequiresApi;
import androidx.annotation.RestrictTo;
import androidx.slice.Slice;
import androidx.slice.builders.SelectionBuilder;
import com.color.settingslib.provider.ColorSearchIndexablesContract;

/* JADX INFO: loaded from: classes.dex */
@RequiresApi(19)
@RestrictTo({RestrictTo.Scope.LIBRARY})
public class SelectionBuilderBasicImpl extends SelectionBuilderImpl {
    public SelectionBuilderBasicImpl(Slice.Builder builder, SelectionBuilder selectionBuilder) {
        super(builder, selectionBuilder);
    }

    @Override // androidx.slice.builders.impl.SelectionBuilderImpl, androidx.slice.builders.impl.TemplateBuilderImpl
    public void apply(Slice.Builder builder) {
        SelectionBuilder selectionBuilder = getSelectionBuilder();
        selectionBuilder.check();
        builder.addHints("list_item");
        selectionBuilder.getPrimaryAction().setPrimaryAction(builder);
        if (selectionBuilder.getTitle() != null) {
            builder.addText(selectionBuilder.getTitle(), (String) null, ColorSearchIndexablesContract.RawData.COLUMN_TITLE);
        }
        if (selectionBuilder.getSubtitle() != null) {
            builder.addText(selectionBuilder.getSubtitle(), (String) null, new String[0]);
        }
        if (selectionBuilder.getContentDescription() != null) {
            builder.addText(selectionBuilder.getContentDescription(), "content_description", new String[0]);
        }
        if (selectionBuilder.getLayoutDirection() != -1) {
            builder.addInt(selectionBuilder.getLayoutDirection(), "layout_direction", new String[0]);
        }
    }
}
