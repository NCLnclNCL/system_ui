package com.color.support.internal.widget;

import android.graphics.Rect;
import android.os.Bundle;
import android.view.View;
import android.view.accessibility.AccessibilityEvent;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import androidx.customview.widget.ExploreByTouchHelper;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class ColorViewExplorerByTouchHelper extends ExploreByTouchHelper {
    private static final String VIEW_LOG_TAG = "ColorViewTouchHelper";
    private ColorViewTalkBalkInteraction mColorViewTalkBalkInteraction;
    private View mHostView;
    private final Rect mTempRect;

    public interface ColorViewTalkBalkInteraction {
        CharSequence getClassName();

        int getCurrentPosition();

        int getDisablePosition();

        void getItemBounds(int i, Rect rect);

        int getItemCounts();

        CharSequence getItemDescription(int i);

        int getVirtualViewAt(float f, float f2);

        void performAction(int i, int i2, boolean z);
    }

    public ColorViewExplorerByTouchHelper(View view) {
        super(view);
        this.mTempRect = new Rect();
        this.mHostView = null;
        this.mColorViewTalkBalkInteraction = null;
        this.mHostView = view;
    }

    public void setFocusedVirtualView(int i) {
        getAccessibilityNodeProvider(this.mHostView).performAction(i, 64, null);
    }

    public void clearFocusedVirtualView() {
        int focusedVirtualView = getFocusedVirtualView();
        if (focusedVirtualView != Integer.MIN_VALUE) {
            getAccessibilityNodeProvider(this.mHostView).performAction(focusedVirtualView, 128, null);
        }
    }

    @Override // androidx.customview.widget.ExploreByTouchHelper
    protected int getVirtualViewAt(float f, float f2) {
        int virtualViewAt = this.mColorViewTalkBalkInteraction.getVirtualViewAt(f, f2);
        if (virtualViewAt >= 0) {
            return virtualViewAt;
        }
        return Integer.MIN_VALUE;
    }

    @Override // androidx.customview.widget.ExploreByTouchHelper
    protected void getVisibleVirtualViews(List<Integer> list) {
        for (int i = 0; i < this.mColorViewTalkBalkInteraction.getItemCounts(); i++) {
            list.add(Integer.valueOf(i));
        }
    }

    @Override // androidx.customview.widget.ExploreByTouchHelper
    protected void onPopulateEventForVirtualView(int i, AccessibilityEvent accessibilityEvent) {
        accessibilityEvent.setContentDescription(this.mColorViewTalkBalkInteraction.getItemDescription(i));
    }

    @Override // androidx.customview.widget.ExploreByTouchHelper
    protected void onPopulateNodeForVirtualView(int i, AccessibilityNodeInfoCompat accessibilityNodeInfoCompat) {
        getItemBounds(i, this.mTempRect);
        accessibilityNodeInfoCompat.setContentDescription(this.mColorViewTalkBalkInteraction.getItemDescription(i));
        accessibilityNodeInfoCompat.setBoundsInParent(this.mTempRect);
        if (this.mColorViewTalkBalkInteraction.getClassName() != null) {
            accessibilityNodeInfoCompat.setClassName(this.mColorViewTalkBalkInteraction.getClassName());
        }
        accessibilityNodeInfoCompat.addAction(16);
        if (i == this.mColorViewTalkBalkInteraction.getCurrentPosition()) {
            accessibilityNodeInfoCompat.setSelected(true);
        }
        if (i == this.mColorViewTalkBalkInteraction.getDisablePosition()) {
            accessibilityNodeInfoCompat.setEnabled(false);
        }
    }

    @Override // androidx.customview.widget.ExploreByTouchHelper
    protected boolean onPerformActionForVirtualView(int i, int i2, Bundle bundle) {
        if (i2 != 16) {
            return false;
        }
        this.mColorViewTalkBalkInteraction.performAction(i, 16, false);
        return true;
    }

    private void getItemBounds(int i, Rect rect) {
        if (i < 0 || i >= this.mColorViewTalkBalkInteraction.getItemCounts()) {
            return;
        }
        this.mColorViewTalkBalkInteraction.getItemBounds(i, rect);
    }

    public void setColorViewTalkBalkInteraction(ColorViewTalkBalkInteraction colorViewTalkBalkInteraction) {
        this.mColorViewTalkBalkInteraction = colorViewTalkBalkInteraction;
    }
}
