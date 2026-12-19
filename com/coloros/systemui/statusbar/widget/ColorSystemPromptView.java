package com.coloros.systemui.statusbar.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.ImageView;
import com.coloros.systemui.statusbar.policy.ColorSystemPromptController;

/* JADX INFO: loaded from: classes2.dex */
public class ColorSystemPromptView extends ImageView implements ColorSystemPromptController.IconVisibleChange {
    private static final int ENLARGE_NUM = 3;
    private static final int REDUCE_NUM = 2;

    public ColorSystemPromptView(Context context) {
        this(context, null);
    }

    public ColorSystemPromptView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public ColorSystemPromptView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
    }

    private void setImage(int i, boolean z) {
        if (z) {
            setImageResource(i);
            setVisibility(0);
        } else {
            setVisibility(8);
        }
    }

    @Override // com.coloros.systemui.statusbar.policy.ColorSystemPromptController.IconVisibleChange
    public void updateIcon(int i, boolean z) {
        setImage(i, z);
    }

    @Override // com.coloros.systemui.statusbar.policy.ColorSystemPromptController.IconVisibleChange
    public boolean isTouch(int i, int i2) {
        int i3;
        int i4;
        int[] iArr = new int[2];
        if (getVisibility() == 0) {
            int[] locationOnScreen = getLocationOnScreen();
            int width = getWidth() / 2;
            i4 = locationOnScreen[0] - width;
            i3 = (width * 3) + locationOnScreen[0];
        } else {
            i3 = 0;
            i4 = 0;
        }
        return i4 <= i && i <= i3;
    }
}
