package com.coloros.systemui.aod.aodclock.settings.signature.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import androidx.appcompat.widget.AppCompatImageView;

/* JADX INFO: loaded from: classes2.dex */
public class DimetricImageView extends AppCompatImageView {
    public DimetricImageView(Context context) {
        super(context);
    }

    public DimetricImageView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
    }

    public DimetricImageView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
    }

    @Override // android.widget.ImageView, android.view.View
    protected void onMeasure(int i, int i2) {
        super.onMeasure(i, i2);
        int size = View.MeasureSpec.getSize(i);
        int size2 = View.MeasureSpec.getSize(i2);
        int iMin = Math.min(size2, size);
        if (iMin == 0) {
            iMin = Math.max(size2, size);
        }
        int iMin2 = Math.min(size2, size);
        if (iMin2 == 0) {
            iMin2 = Math.max(size2, size);
        }
        setMeasuredDimension(iMin, iMin2);
    }
}
