package com.color.support.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import androidx.core.view.ViewCompat;
import color.support.v7.appcompat.R;
import com.color.support.internal.widget.ColorViewExplorerByTouchHelper;
import com.color.support.util.ColorChangeTextUtil;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class ColorSupportMenuView extends View {
    private static final int MAX_ITEM_COUNTS = 10;
    private static final String TAG = "ColorSupportMenuView";
    static final int VIEW_STATE_ENABLED = 16842910;
    static final int VIEW_STATE_PRESSED = 16842919;
    private List<ColorSupportMenuItem> mColorItemList;
    private ColorViewExplorerByTouchHelper.ColorViewTalkBalkInteraction mColorViewTalkBalkInteraction;
    private Drawable mIconCover;
    private int mIconHeight;
    private int mIconWidth;
    private boolean mIsSelected;
    private int mItemCount;
    private int mItemPadding;
    private int mLineMaxCount;
    private int mNormalColor;
    private int mPaddingBottom;
    private int mPaddingTop;
    private Paint mPaint;
    private Rect mSelectRect;
    private int mSelectedColor;
    private int mSelectedPosition;
    private int mSingleLineViewHeight;
    private int mTextMaxLength;
    private int mTextPaddingSide;
    private int mTextPaddingTop;
    private float mTextSize;
    private ColorViewExplorerByTouchHelper mTouchHelper;
    private int mViewPaddingBottom;
    private int mViewWidth;
    static final int[] STATE_ENABLED = {16842910};
    static final int[] STATE_UNENABLED = {-16842910};
    static final int[] STATE_PRESSED = {16842919, 16842910};
    static final int[] STATE_NORMAL = {-16842919, 16842910};

    public ColorSupportMenuView(Context context) {
        this(context, null);
    }

    public ColorSupportMenuView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public ColorSupportMenuView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mLineMaxCount = 5;
        this.mColorItemList = new ArrayList();
        this.mSelectRect = new Rect();
        this.mIsSelected = false;
        this.mSelectedPosition = -1;
        this.mTextSize = 30.0f;
        this.mItemCount = 0;
        this.mColorViewTalkBalkInteraction = new ColorViewExplorerByTouchHelper.ColorViewTalkBalkInteraction() { // from class: com.color.support.widget.ColorSupportMenuView.1
            private int mVirtualViewAt = -1;

            @Override // com.color.support.internal.widget.ColorViewExplorerByTouchHelper.ColorViewTalkBalkInteraction
            public int getDisablePosition() {
                return -1;
            }

            @Override // com.color.support.internal.widget.ColorViewExplorerByTouchHelper.ColorViewTalkBalkInteraction
            public int getVirtualViewAt(float f, float f2) {
                int iSelectedIndex = ColorSupportMenuView.this.selectedIndex((int) f, (int) f2);
                this.mVirtualViewAt = iSelectedIndex;
                return iSelectedIndex;
            }

            @Override // com.color.support.internal.widget.ColorViewExplorerByTouchHelper.ColorViewTalkBalkInteraction
            public void getItemBounds(int i2, Rect rect) {
                Paint.FontMetricsInt fontMetricsInt = ColorSupportMenuView.this.mPaint.getFontMetricsInt();
                int width = (ColorSupportMenuView.this.mItemPadding / 2) + ((ColorSupportMenuView.this.mItemPadding + ColorSupportMenuView.this.mIconWidth) * (i2 % ColorSupportMenuView.this.mLineMaxCount));
                if (ColorSupportMenuView.this.isLayoutRtl()) {
                    width = ColorSupportMenuView.this.getWidth() - ((ColorSupportMenuView.this.mIconWidth + (ColorSupportMenuView.this.mItemPadding / 2)) + ((ColorSupportMenuView.this.mItemPadding + ColorSupportMenuView.this.mIconWidth) * (i2 % ColorSupportMenuView.this.mLineMaxCount)));
                }
                int i3 = ColorSupportMenuView.this.mIconWidth + width;
                int unused = ColorSupportMenuView.this.mPaddingTop;
                int i4 = i2 / ColorSupportMenuView.this.mLineMaxCount;
                int i5 = i2 < ColorSupportMenuView.this.mLineMaxCount ? ColorSupportMenuView.this.mPaddingTop : ColorSupportMenuView.this.mSingleLineViewHeight;
                rect.set(width, i5, i3, (((ColorSupportMenuView.this.mIconHeight + i5) + ColorSupportMenuView.this.mTextPaddingTop) + fontMetricsInt.bottom) - fontMetricsInt.top);
            }

            @Override // com.color.support.internal.widget.ColorViewExplorerByTouchHelper.ColorViewTalkBalkInteraction
            public CharSequence getItemDescription(int i2) {
                String text = ((ColorSupportMenuItem) ColorSupportMenuView.this.mColorItemList.get(i2)).getText();
                return text != null ? text : getClass().getSimpleName();
            }

            @Override // com.color.support.internal.widget.ColorViewExplorerByTouchHelper.ColorViewTalkBalkInteraction
            public void performAction(int i2, int i3, boolean z) {
                if (((ColorSupportMenuItem) ColorSupportMenuView.this.mColorItemList.get(i2)).getOnItemClickListener() != null) {
                    ((ColorSupportMenuItem) ColorSupportMenuView.this.mColorItemList.get(i2)).getOnItemClickListener().onColorMenuItemClick(i2);
                }
                ColorSupportMenuView.this.mTouchHelper.sendEventForVirtualView(i2, 1);
            }

            @Override // com.color.support.internal.widget.ColorViewExplorerByTouchHelper.ColorViewTalkBalkInteraction
            public int getCurrentPosition() {
                return ColorSupportMenuView.this.mSelectedPosition;
            }

            @Override // com.color.support.internal.widget.ColorViewExplorerByTouchHelper.ColorViewTalkBalkInteraction
            public int getItemCounts() {
                return ColorSupportMenuView.this.mItemCount;
            }

            @Override // com.color.support.internal.widget.ColorViewExplorerByTouchHelper.ColorViewTalkBalkInteraction
            public CharSequence getClassName() {
                return Button.class.getName();
            }
        };
        this.mPaint = new Paint();
        this.mPaint.setTextAlign(Paint.Align.CENTER);
        this.mPaint.setAntiAlias(true);
        this.mViewWidth = (int) getResources().getDimension(R.dimen.color_support_menu_width);
        this.mPaddingTop = (int) getResources().getDimension(R.dimen.color_support_menu_padding_top);
        this.mPaddingBottom = (int) getResources().getDimension(R.dimen.color_support_menu_padding_bottom);
        this.mViewPaddingBottom = (int) getResources().getDimension(R.dimen.color_support_menu_view_padding_bottom);
        this.mIconHeight = (int) getResources().getDimension(R.dimen.color_support_menu_item_height);
        this.mIconWidth = (int) getResources().getDimension(R.dimen.color_support_menu_item_width);
        this.mTextPaddingTop = (int) getResources().getDimension(R.dimen.color_support_menu_text_padding_top);
        this.mTextMaxLength = (int) getResources().getDimension(R.dimen.color_support_menu_text_max_length);
        this.mTextPaddingSide = (int) getResources().getDimension(R.dimen.color_support_menu_text_padding_side);
        this.mTextSize = (int) getResources().getDimension(R.dimen.color_support_menu_item_textsize);
        this.mSelectedColor = getResources().getColor(R.color.color_support_menu_textcolor_select);
        this.mNormalColor = getResources().getColor(R.color.color_support_menu_textcolor_normal);
        this.mIconCover = getResources().getDrawable(R.drawable.color_support_menu_item_cover);
        this.mTextSize = (int) ColorChangeTextUtil.getSuitableFontSize(this.mTextSize, getResources().getConfiguration().fontScale, 4);
        this.mPaint.setTextSize(this.mTextSize);
        setClickable(true);
        this.mTouchHelper = new ColorViewExplorerByTouchHelper(this);
        this.mTouchHelper.setColorViewTalkBalkInteraction(this.mColorViewTalkBalkInteraction);
        ViewCompat.setAccessibilityDelegate(this, this.mTouchHelper);
        ViewCompat.setImportantForAccessibility(this, 1);
    }

    public void setColorSupportMenuItem(List<ColorSupportMenuItem> list) {
        this.mColorItemList = list;
        int size = list.size();
        if (size <= 0) {
            return;
        }
        if (size > 10) {
            this.mItemCount = 10;
            this.mColorItemList = this.mColorItemList.subList(0, 10);
        } else if (size == 7) {
            this.mItemCount = 6;
            this.mColorItemList = this.mColorItemList.subList(0, this.mItemCount);
        } else if (size == 9) {
            this.mItemCount = 8;
            this.mColorItemList = this.mColorItemList.subList(0, this.mItemCount);
        } else {
            this.mItemCount = size;
        }
        if (size > 5) {
            this.mLineMaxCount = size / 2;
        } else {
            this.mLineMaxCount = 5;
        }
        for (int i = 0; i < this.mItemCount; i++) {
            initStateListDrawable(i);
        }
    }

    private void initStateListDrawable(int i) {
        Drawable icon = this.mColorItemList.get(i).getIcon();
        StateListDrawable stateListDrawable = new StateListDrawable();
        icon.setState(STATE_PRESSED);
        stateListDrawable.addState(STATE_PRESSED, icon.getCurrent());
        icon.setState(STATE_ENABLED);
        stateListDrawable.addState(STATE_ENABLED, icon.getCurrent());
        icon.setState(STATE_UNENABLED);
        stateListDrawable.addState(STATE_UNENABLED, icon.getCurrent());
        icon.setState(STATE_NORMAL);
        stateListDrawable.addState(STATE_NORMAL, icon.getCurrent());
        this.mColorItemList.get(i).setIcon(stateListDrawable);
        this.mColorItemList.get(i).getIcon().setCallback(this);
        clearState();
    }

    @Override // android.view.View
    protected void drawableStateChanged() {
        Drawable icon;
        int i = this.mSelectedPosition;
        if (i >= 0 && i < this.mItemCount && (icon = this.mColorItemList.get(i).getIcon()) != null && icon.isStateful()) {
            icon.setState(getDrawableState());
        }
        super.drawableStateChanged();
    }

    @Override // android.view.View
    protected boolean verifyDrawable(Drawable drawable) {
        super.verifyDrawable(drawable);
        return true;
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
    }

    @Override // android.view.View
    public void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int i = this.mItemCount;
        if (i < 1) {
            return;
        }
        if (i <= this.mLineMaxCount) {
            int width = getWidth();
            int i2 = this.mIconWidth;
            int i3 = this.mItemCount;
            this.mItemPadding = (width - (i2 * i3)) / i3;
        } else {
            int width2 = getWidth();
            int i4 = this.mIconWidth;
            int i5 = this.mLineMaxCount;
            this.mItemPadding = (width2 - (i4 * i5)) / i5;
        }
        this.mTextMaxLength = (this.mItemPadding + this.mIconWidth) - (this.mTextPaddingSide * 2);
        for (int i6 = 0; i6 < this.mItemCount; i6++) {
            getRect(i6, this.mSelectRect);
            ColorSupportMenuItem colorSupportMenuItem = this.mColorItemList.get(i6);
            colorSupportMenuItem.getIcon().setBounds(this.mSelectRect);
            colorSupportMenuItem.getIcon().draw(canvas);
            this.mPaint.setColor(this.mNormalColor);
            canvas.drawText(getDisplayText(colorSupportMenuItem.getText(), this.mPaint, this.mTextMaxLength), this.mSelectRect.left + (this.mIconWidth / 2), this.mSelectRect.bottom + this.mTextPaddingTop + (-this.mPaint.getFontMetricsInt().top), this.mPaint);
        }
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        int i3;
        Paint.FontMetricsInt fontMetricsInt = this.mPaint.getFontMetricsInt();
        this.mSingleLineViewHeight = this.mPaddingTop + this.mIconHeight + this.mTextPaddingTop + (fontMetricsInt.bottom - fontMetricsInt.top) + this.mPaddingBottom;
        if (this.mItemCount <= this.mLineMaxCount) {
            i3 = this.mSingleLineViewHeight;
        } else {
            i3 = this.mSingleLineViewHeight * 2;
        }
        setMeasuredDimension(this.mViewWidth, i3);
    }

    public boolean isLayoutRtl() {
        return Build.VERSION.SDK_INT > 16 && getLayoutDirection() == 1;
    }

    private void getRect(int i, Rect rect) {
        int i2 = this.mItemPadding;
        int i3 = (i2 / 2) + ((i2 + this.mIconWidth) * (i % this.mLineMaxCount));
        if (isLayoutRtl()) {
            int width = getWidth();
            int i4 = this.mIconWidth;
            int i5 = this.mItemPadding;
            i3 = width - (((i5 / 2) + i4) + ((i5 + i4) * (i % this.mLineMaxCount)));
        }
        int i6 = this.mPaddingTop;
        int i7 = this.mLineMaxCount;
        int i8 = i / i7;
        if (i >= i7) {
            i6 += this.mSingleLineViewHeight;
        }
        rect.set(i3, i6, this.mIconWidth + i3, this.mIconHeight + i6);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int selectedIndex(float f, float f2) {
        int width;
        int i = this.mItemCount;
        if (i < 1) {
            return -1;
        }
        if (i <= this.mLineMaxCount) {
            if (isLayoutRtl()) {
                f = getWidth() - f;
            }
            width = (int) (f / (getWidth() / this.mItemCount));
        } else {
            if (isLayoutRtl()) {
                f = getWidth() - f;
            }
            int width2 = getWidth();
            int i2 = this.mLineMaxCount;
            width = (int) (f / (width2 / i2));
            if (f2 > this.mSingleLineViewHeight) {
                width += i2;
            }
        }
        if (width < this.mItemCount) {
            return width;
        }
        return -1;
    }

    private String getDisplayText(String str, Paint paint, int i) {
        int iBreakText = paint.breakText(str, true, i, null);
        if (iBreakText == str.length()) {
            return str;
        }
        return str.substring(0, iBreakText - 1) + "...";
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        super.onTouchEvent(motionEvent);
        int action = motionEvent.getAction();
        if (action == 0) {
            this.mIsSelected = true;
            invalidate();
            return true;
        }
        if (action != 1) {
            if (action != 3) {
                return true;
            }
            clearState();
            return false;
        }
        int i = this.mSelectedPosition;
        if (i >= 0) {
            this.mColorItemList.get(i).getOnItemClickListener().onColorMenuItemClick(this.mSelectedPosition);
        }
        clearState();
        return false;
    }

    @Override // android.view.View
    public boolean dispatchTouchEvent(MotionEvent motionEvent) {
        float y = motionEvent.getY();
        if (motionEvent.getPointerCount() == 1 && y >= 0.0f) {
            if (motionEvent.getAction() == 0) {
                this.mSelectedPosition = selectedIndex(motionEvent.getX(), motionEvent.getY());
            }
        } else {
            clearState();
        }
        return super.dispatchTouchEvent(motionEvent);
    }

    private void clearState() {
        Iterator<ColorSupportMenuItem> it = this.mColorItemList.iterator();
        while (it.hasNext()) {
            Drawable icon = it.next().getIcon();
            if (icon != null && icon.isStateful()) {
                icon.setState(STATE_NORMAL);
            }
        }
        this.mIsSelected = false;
        invalidate();
    }

    @Override // android.view.View
    protected boolean dispatchHoverEvent(MotionEvent motionEvent) {
        ColorViewExplorerByTouchHelper colorViewExplorerByTouchHelper = this.mTouchHelper;
        if (colorViewExplorerByTouchHelper == null || !colorViewExplorerByTouchHelper.dispatchHoverEvent(motionEvent)) {
            return super.dispatchHoverEvent(motionEvent);
        }
        return true;
    }

    public void clearAccessibilityFocus() {
        ColorViewExplorerByTouchHelper colorViewExplorerByTouchHelper = this.mTouchHelper;
        if (colorViewExplorerByTouchHelper != null) {
            colorViewExplorerByTouchHelper.clearFocusedVirtualView();
        }
    }
}
