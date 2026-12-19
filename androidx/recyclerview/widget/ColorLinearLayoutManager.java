package androidx.recyclerview.widget;

import android.content.Context;
import android.util.AttributeSet;

/* JADX INFO: loaded from: classes.dex */
public class ColorLinearLayoutManager extends LinearLayoutManager {
    public ColorLinearLayoutManager(Context context) {
        super(context);
    }

    public ColorLinearLayoutManager(Context context, int i, boolean z) {
        super(context, i, z);
    }

    public ColorLinearLayoutManager(Context context, AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i, i2);
    }

    @Override // androidx.recyclerview.widget.LinearLayoutManager
    public void scrollToPositionWithOffset(int i, int i2) {
        super.scrollToPositionWithOffset(i, i2 - this.mRecyclerView.getPaddingTop());
    }
}
