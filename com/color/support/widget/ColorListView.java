package com.color.support.widget;

import android.R;
import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.CheckBox;
import android.widget.ListView;

/* JADX INFO: loaded from: classes2.dex */
public class ColorListView extends ListView {
    private static final int INVALID_SCROLL_CHOICE_POSITION = -2;
    private static final long SCROLL_CHOICE_SCROLL_DELAY = 50;
    private static final String TAG = "ColorListView";
    private int mCheckItemId;
    private Runnable mDelayedScroll;
    private boolean mFlag;
    private int mLastPosition;
    private int mLastSite;
    private int mLasterPosition;
    private int mLeftOffset;
    private boolean mMultiChoice;
    private int mRightOffset;
    private ScrollMultiChoiceListener mScrollMultiChoiceListener;
    private boolean mUpScroll;

    public interface ScrollMultiChoiceListener {
        void onItemTouch(int i, View view);
    }

    public ColorListView(Context context) {
        this(context, null);
    }

    public ColorListView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, R.attr.listViewStyle);
    }

    public ColorListView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mMultiChoice = true;
        this.mLastPosition = -2;
        this.mLasterPosition = -2;
        this.mFlag = false;
        this.mUpScroll = true;
        this.mLastSite = -1;
        this.mCheckItemId = -1;
        this.mDelayedScroll = new Runnable() { // from class: com.color.support.widget.ColorListView.1
            @Override // java.lang.Runnable
            public void run() {
                if (ColorListView.this.mUpScroll) {
                    ColorListView colorListView = ColorListView.this;
                    colorListView.setSelection(colorListView.getFirstVisiblePosition() - 1);
                } else {
                    ColorListView colorListView2 = ColorListView.this;
                    colorListView2.alignBottomChild(colorListView2.getLastVisiblePosition() + 1, ColorListView.this.getPaddingBottom());
                }
            }
        };
        this.mLeftOffset = getResources().getDimensionPixelOffset(color.support.v7.appcompat.R.dimen.oppo_listview_scrollchoice_left_offset);
        this.mRightOffset = getResources().getDimensionPixelOffset(color.support.v7.appcompat.R.dimen.oppo_listview_scrollchoice_right_offset);
    }

    public void setCheckItemId(int i) {
        this.mCheckItemId = i;
    }

    @Override // android.widget.AbsListView, android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        if ((motionEvent.getAction() & 255) == 0 && isInScrollRange(motionEvent)) {
            return true;
        }
        return super.onInterceptTouchEvent(motionEvent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void alignBottomChild(int i, int i2) {
        setSelectionFromTop(i, (((getHeight() - getPaddingTop()) - getPaddingBottom()) - getChildAt(getChildCount() - 1).getHeight()) + i2);
    }

    private boolean isInScrollRange(MotionEvent motionEvent) {
        int iPointToPosition = pointToPosition((int) motionEvent.getX(), (int) motionEvent.getY());
        int rawX = (int) motionEvent.getRawX();
        int[] iArr = new int[2];
        try {
            if (this.mCheckItemId > 0) {
                CheckBox checkBox = (CheckBox) getChildAt(iPointToPosition - getFirstVisiblePosition()).findViewById(this.mCheckItemId);
                checkBox.getLocationOnScreen(iArr);
                int i = iArr[0] - this.mLeftOffset;
                int i2 = iArr[0] + this.mRightOffset;
                if (checkBox.getVisibility() == 0 && rawX > i && rawX < i2 && iPointToPosition > getHeaderViewsCount() - 1 && iPointToPosition < getCount() - getFooterViewsCount()) {
                    this.mMultiChoice = true;
                    return true;
                }
                if (motionEvent.getActionMasked() == 0) {
                    this.mMultiChoice = false;
                }
                return false;
            }
            this.mMultiChoice = false;
            return false;
        } catch (Exception unused) {
            if (motionEvent.getActionMasked() == 0) {
                this.mMultiChoice = false;
            }
            return false;
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:10:0x0025, code lost:
    
        if (r5 != 2) goto L40;
     */
    @Override // android.widget.AbsListView, android.view.View
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public boolean onTouchEvent(android.view.MotionEvent r8) {
        /*
            r7 = this;
            boolean r0 = r7.mMultiChoice
            r1 = -1
            r2 = 0
            r3 = -2
            r4 = 1
            if (r0 == 0) goto La2
            boolean r0 = r7.isInScrollRange(r8)
            if (r0 == 0) goto La2
            float r0 = r8.getX()
            int r0 = (int) r0
            float r5 = r8.getY()
            int r5 = (int) r5
            int r0 = r7.pointToPosition(r0, r5)
            int r5 = r8.getActionMasked()
            if (r5 == 0) goto L2f
            if (r5 == r4) goto L29
            r6 = 2
            if (r5 == r6) goto L31
            goto La2
        L29:
            r7.mLastPosition = r3
            r7.mLasterPosition = r3
            goto La2
        L2f:
            r7.mFlag = r4
        L31:
            int r8 = r7.getCount()
            int r8 = r8 - r4
            if (r0 != r8) goto L3b
            r7.alignBottomChild(r0, r2)
        L3b:
            boolean r8 = r7.mFlag
            if (r8 == 0) goto La1
            int r8 = r7.mLastPosition
            if (r8 == r0) goto La1
            if (r0 == r1) goto La1
            com.color.support.widget.ColorListView$ScrollMultiChoiceListener r8 = r7.mScrollMultiChoiceListener
            if (r8 == 0) goto La1
            java.lang.Runnable r8 = r7.mDelayedScroll
            r7.removeCallbacks(r8)
            com.color.support.widget.ColorListView$ScrollMultiChoiceListener r8 = r7.mScrollMultiChoiceListener
            int r1 = r7.getFirstVisiblePosition()
            int r1 = r0 - r1
            android.view.View r1 = r7.getChildAt(r1)
            r8.onItemTouch(r0, r1)
            int r8 = r7.mLastPosition
            if (r8 == r3) goto L86
            int r8 = r7.getFirstVisiblePosition()
            r5 = 50
            if (r0 != r8) goto L73
            if (r0 <= 0) goto L73
            r7.mUpScroll = r4
            java.lang.Runnable r8 = r7.mDelayedScroll
            r7.postDelayed(r8, r5)
            goto L86
        L73:
            int r8 = r7.getLastVisiblePosition()
            if (r0 != r8) goto L86
            int r8 = r7.getCount()
            if (r0 >= r8) goto L86
            r7.mUpScroll = r2
            java.lang.Runnable r8 = r7.mDelayedScroll
            r7.postDelayed(r8, r5)
        L86:
            int r8 = r7.mLasterPosition
            if (r8 != r0) goto L9b
            com.color.support.widget.ColorListView$ScrollMultiChoiceListener r8 = r7.mScrollMultiChoiceListener
            int r1 = r7.mLastPosition
            int r2 = r7.getFirstVisiblePosition()
            int r2 = r1 - r2
            android.view.View r2 = r7.getChildAt(r2)
            r8.onItemTouch(r1, r2)
        L9b:
            int r8 = r7.mLastPosition
            r7.mLasterPosition = r8
            r7.mLastPosition = r0
        La1:
            return r4
        La2:
            int r0 = r8.getAction()
            r0 = r0 & 255(0xff, float:3.57E-43)
            if (r0 == r4) goto Lae
            r5 = 3
            if (r0 == r5) goto Lae
            goto Lba
        Lae:
            r7.mUpScroll = r4
            r7.mLastPosition = r3
            r7.mLasterPosition = r3
            r7.mFlag = r2
            r7.mMultiChoice = r4
            r7.mLastSite = r1
        Lba:
            boolean r7 = super.onTouchEvent(r8)
            return r7
        */
        throw new UnsupportedOperationException("Method not decompiled: com.color.support.widget.ColorListView.onTouchEvent(android.view.MotionEvent):boolean");
    }

    public void setScrollMultiChoiceListener(ScrollMultiChoiceListener scrollMultiChoiceListener) {
        this.mScrollMultiChoiceListener = scrollMultiChoiceListener;
    }
}
