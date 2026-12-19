package androidx.slice.builders.impl;

import androidx.annotation.RequiresApi;
import androidx.annotation.RestrictTo;
import androidx.slice.Slice;
import androidx.slice.builders.SelectionBuilder;

/* JADX INFO: loaded from: classes.dex */
@RequiresApi(19)
@RestrictTo({RestrictTo.Scope.LIBRARY})
public abstract class SelectionBuilderImpl extends TemplateBuilderImpl {
    private final SelectionBuilder mSelectionBuilder;

    @Override // androidx.slice.builders.impl.TemplateBuilderImpl
    public abstract void apply(Slice.Builder builder);

    public SelectionBuilderImpl(Slice.Builder builder, SelectionBuilder selectionBuilder) {
        super(builder, null);
        this.mSelectionBuilder = selectionBuilder;
    }

    protected SelectionBuilder getSelectionBuilder() {
        return this.mSelectionBuilder;
    }
}
