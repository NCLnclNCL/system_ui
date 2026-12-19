package com.coloros.systemui.qs.customize;

import android.content.Context;
import android.graphics.Rect;
import android.view.View;
import androidx.recyclerview.widget.RecyclerView;
import com.android.systemui.R;

/* JADX INFO: loaded from: classes2.dex */
public class ColorTileItemDecoration extends RecyclerView.ItemDecoration {
    private Context mContext;

    public ColorTileItemDecoration(Context context) {
        this.mContext = context;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.ItemDecoration
    public void getItemOffsets(Rect rect, View view, RecyclerView recyclerView, RecyclerView.State state) {
        super.getItemOffsets(rect, view, recyclerView, state);
        rect.left = this.mContext.getResources().getDimensionPixelSize(R.dimen.qs_customizer_tile_margin_horizontal);
        rect.right = this.mContext.getResources().getDimensionPixelSize(R.dimen.qs_customizer_tile_margin_horizontal);
        rect.bottom = 0;
        rect.top = 0;
    }
}
