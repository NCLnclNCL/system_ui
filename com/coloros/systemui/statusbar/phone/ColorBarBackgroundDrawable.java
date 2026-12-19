package com.coloros.systemui.statusbar.phone;

import android.content.Context;
import android.view.View;
import com.android.systemui.R;
import com.android.systemui.statusbar.phone.BarTransitions;
import com.android.systemui.statusbar.phone.NavigationBarView;

/* JADX INFO: loaded from: classes2.dex */
public class ColorBarBackgroundDrawable extends BarTransitions.BarBackgroundDrawable {
    private boolean mIsNavBarDrawable;

    public ColorBarBackgroundDrawable(Context context, int i, View view) {
        super(context, i);
        this.mIsNavBarDrawable = false;
        if (view instanceof NavigationBarView) {
            this.mOpaque = context.getColor(R.color.nav_bar_background_opaque);
            this.mIsNavBarDrawable = true;
        }
    }

    public boolean isNavBarDrawable() {
        return this.mIsNavBarDrawable;
    }
}
