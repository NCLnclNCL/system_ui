package com.coloros.systemui.navbar;

import android.content.Context;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.widget.ImageView;
import android.widget.LinearLayout;
import com.android.systemui.R;

/* JADX INFO: loaded from: classes2.dex */
public class GestureSideGuideBarView extends LinearLayout {
    ImageView mGuideView;

    public GestureSideGuideBarView(Context context) {
        super(context);
        init();
    }

    public GestureSideGuideBarView(Context context, @Nullable AttributeSet attributeSet) {
        super(context, attributeSet);
        init();
    }

    public GestureSideGuideBarView(Context context, @Nullable AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        init();
    }

    public GestureSideGuideBarView(Context context, AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i, i2);
        init();
    }

    public void init() {
        this.mGuideView = (ImageView) findViewById(R.id.oppo_nav_side_gesture_guide_imgview);
    }

    public void setDarkColor(boolean z) {
        if (this.mGuideView == null) {
            init();
        }
    }
}
