package com.color.support.widget;

import android.R;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.view.Display;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import androidx.core.view.ViewCompat;
import com.color.support.internal.widget.ColorViewExplorerByTouchHelper;
import com.color.support.util.ColorChangeTextUtil;
import com.color.support.widget.help.ColorInternetHelper;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
public class ColorInternetLabel extends View {
    private static final boolean DEBUG = false;
    private static final int[] KEY_STATE_NORMAL = new int[0];
    private static final int[] KEY_STATE_PRESSED = {R.attr.state_pressed};
    private static final int NARRAWBUTTONLINE = 3;
    private static final String TAG = "ColorInternetLabel";
    private static final int WIDERBUTTONLINE = 2;
    private String mApostrophe;
    private Drawable mButtonBg;
    private int mButtonGap;
    private int mButtonHeight;
    private int mButtonPaddingLeft;
    private ColorViewExplorerByTouchHelper.ColorViewTalkBalkInteraction mColorViewTalkBalkInteraction;
    private int mDefaultTextColor;
    private int mDefaultTextSize;
    private int mDisplayLine;
    private int mDownClickIndex;
    private int mIndex;
    private ArrayList<DrawItem> mItems;
    private ArrayList<Integer> mLine;
    private int mMaxLine;
    private int mNarrowButtonDisplayWidth;
    private int mNarrowButtonWidth;
    private OnItemClickListener mOnItemClickListener;
    private int mPreviousIndex;
    private int mSetLine;
    private ColorViewExplorerByTouchHelper mTouchHelper;
    private int mUserTextSize;
    private int mViewPaddingLeft;
    private int mWiderButtonDisplayWidth;
    private int mWiderButtonWidth;
    private int mWindowWidth;

    public interface OnItemClickListener {
        void onItemClick(ColorInternetHelper colorInternetHelper);
    }

    public ColorInternetLabel(Context context) {
        this(context, null);
    }

    public ColorInternetLabel(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, color.support.v7.appcompat.R.attr.colorInternetLabelStyle);
    }

    public ColorInternetLabel(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mViewPaddingLeft = -1;
        this.mButtonGap = -1;
        this.mButtonPaddingLeft = -1;
        this.mWiderButtonWidth = -1;
        this.mNarrowButtonWidth = -1;
        this.mDefaultTextSize = 0;
        this.mDefaultTextColor = -1;
        this.mButtonHeight = -1;
        this.mWiderButtonDisplayWidth = -1;
        this.mNarrowButtonDisplayWidth = -1;
        this.mUserTextSize = -1;
        this.mIndex = 0;
        this.mApostrophe = null;
        this.mButtonBg = null;
        this.mItems = new ArrayList<>();
        this.mSetLine = -1;
        this.mDisplayLine = 0;
        this.mMaxLine = 5;
        this.mDownClickIndex = -1;
        this.mPreviousIndex = -1;
        this.mColorViewTalkBalkInteraction = new ColorViewExplorerByTouchHelper.ColorViewTalkBalkInteraction() { // from class: com.color.support.widget.ColorInternetLabel.1
            private int mVirtualViewAt = -1;

            @Override // com.color.support.internal.widget.ColorViewExplorerByTouchHelper.ColorViewTalkBalkInteraction
            public int getCurrentPosition() {
                return -1;
            }

            @Override // com.color.support.internal.widget.ColorViewExplorerByTouchHelper.ColorViewTalkBalkInteraction
            public int getDisablePosition() {
                return -1;
            }

            @Override // com.color.support.internal.widget.ColorViewExplorerByTouchHelper.ColorViewTalkBalkInteraction
            public int getVirtualViewAt(float f, float f2) {
                int clickedTabIndex = ColorInternetLabel.this.getClickedTabIndex((int) f, (int) f2);
                this.mVirtualViewAt = clickedTabIndex;
                return clickedTabIndex;
            }

            @Override // com.color.support.internal.widget.ColorViewExplorerByTouchHelper.ColorViewTalkBalkInteraction
            public void getItemBounds(int i2, Rect rect) {
                if (i2 < 0 || ColorInternetLabel.this.mItems == null || i2 >= ColorInternetLabel.this.mItems.size()) {
                    return;
                }
                int left = ((DrawItem) ColorInternetLabel.this.mItems.get(i2)).getLeft();
                int top = ((DrawItem) ColorInternetLabel.this.mItems.get(i2)).getTop();
                int right = ((DrawItem) ColorInternetLabel.this.mItems.get(i2)).getRight();
                int bottom = ((DrawItem) ColorInternetLabel.this.mItems.get(i2)).getBottom();
                if (left > 0 || top > 0) {
                    rect.set(left, top, right, bottom);
                }
            }

            @Override // com.color.support.internal.widget.ColorViewExplorerByTouchHelper.ColorViewTalkBalkInteraction
            public CharSequence getItemDescription(int i2) {
                String title = ((DrawItem) ColorInternetLabel.this.mItems.get(i2)).getTitle();
                return title != null ? title : getClass().getSimpleName();
            }

            @Override // com.color.support.internal.widget.ColorViewExplorerByTouchHelper.ColorViewTalkBalkInteraction
            public void performAction(int i2, int i3, boolean z) {
                if (ColorInternetLabel.this.mOnItemClickListener != null) {
                    ColorInternetLabel.this.mOnItemClickListener.onItemClick(((DrawItem) ColorInternetLabel.this.mItems.get(i2)).getItem());
                }
                ColorInternetLabel.this.mTouchHelper.sendEventForVirtualView(i2, 1);
            }

            @Override // com.color.support.internal.widget.ColorViewExplorerByTouchHelper.ColorViewTalkBalkInteraction
            public int getItemCounts() {
                return ColorInternetLabel.this.mItems.size();
            }

            @Override // com.color.support.internal.widget.ColorViewExplorerByTouchHelper.ColorViewTalkBalkInteraction
            public CharSequence getClassName() {
                return Button.class.getName();
            }
        };
        Display defaultDisplay = ((WindowManager) getContext().getSystemService("window")).getDefaultDisplay();
        this.mWindowWidth = defaultDisplay.getWidth();
        defaultDisplay.getHeight();
        if (-1 == this.mViewPaddingLeft) {
            this.mViewPaddingLeft = getResources().getDimensionPixelSize(color.support.v7.appcompat.R.dimen.color_internet_label_paddingleft);
        }
        if (-1 == this.mButtonGap) {
            this.mButtonGap = getResources().getDimensionPixelSize(color.support.v7.appcompat.R.dimen.color_internet_label_button_gap);
        }
        if (-1 == this.mButtonPaddingLeft) {
            this.mButtonPaddingLeft = getResources().getDimensionPixelSize(color.support.v7.appcompat.R.dimen.color_internet_label_button_paddingleft);
        }
        int i2 = this.mWindowWidth;
        int i3 = this.mViewPaddingLeft;
        int i4 = this.mButtonGap;
        this.mWiderButtonWidth = ((i2 - (i3 * 2)) - i4) / 2;
        this.mNarrowButtonWidth = ((i2 - (i3 * 2)) - (i4 * 2)) / 3;
        if (this.mApostrophe == null) {
            this.mApostrophe = getResources().getString(color.support.v7.appcompat.R.string.color_internet_label_apostrophe);
        }
        if (-1 == this.mButtonHeight) {
            this.mButtonHeight = getResources().getDimensionPixelSize(color.support.v7.appcompat.R.dimen.color_internet_label_button_height);
        }
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, color.support.v7.appcompat.R.styleable.ColorInternetLabel, i, 0);
        this.mDefaultTextSize = typedArrayObtainStyledAttributes.getDimensionPixelSize(color.support.v7.appcompat.R.styleable.ColorInternetLabel_colorButtonTextSize, getResources().getDimensionPixelSize(color.support.v7.appcompat.R.dimen.color_internet_lable_textsize));
        this.mDefaultTextColor = typedArrayObtainStyledAttributes.getColor(color.support.v7.appcompat.R.styleable.ColorInternetLabel_colorButtonTextColor, getResources().getColor(color.support.v7.appcompat.R.color.colorHintTextColor));
        this.mButtonBg = typedArrayObtainStyledAttributes.getDrawable(color.support.v7.appcompat.R.styleable.ColorInternetLabel_colorWhiteButton);
        int i5 = this.mWiderButtonWidth;
        int i6 = this.mButtonPaddingLeft;
        this.mWiderButtonDisplayWidth = i5 - (i6 * 2);
        this.mNarrowButtonDisplayWidth = this.mNarrowButtonWidth - (i6 * 2);
        typedArrayObtainStyledAttributes.recycle();
        this.mDefaultTextSize = (int) ColorChangeTextUtil.getSuitableFontSize(this.mDefaultTextSize, getResources().getConfiguration().fontScale, 4);
        this.mTouchHelper = new ColorViewExplorerByTouchHelper(this);
        this.mTouchHelper.setColorViewTalkBalkInteraction(this.mColorViewTalkBalkInteraction);
        ViewCompat.setAccessibilityDelegate(this, this.mTouchHelper);
        ViewCompat.setImportantForAccessibility(this, 1);
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        setMeasuredDimension(i, i2);
    }

    private String fixString(String str, TextPaint textPaint) {
        if (str == null) {
            return null;
        }
        if (((int) textPaint.measureText(str)) <= this.mWiderButtonDisplayWidth) {
            return str;
        }
        String strSubstring = this.mApostrophe;
        for (int i = 0; i < str.length() - 1; i++) {
            strSubstring = str.substring(0, i);
            if (((int) textPaint.measureText(strSubstring)) >= this.mWiderButtonDisplayWidth) {
                if (i <= 1) {
                    break;
                }
                strSubstring = str.substring(0, i - 1);
                textPaint.measureText(strSubstring);
                break;
            }
        }
        return strSubstring + this.mApostrophe;
    }

    protected class DrawItem {
        private int mBottom;
        private ColorInternetHelper mItem;
        private int mLeft;
        private int mRight;
        private TextPaint mTextPaint;
        private String mTitle;
        private int mTop;
        private boolean pressed = false;

        public DrawItem(ColorInternetHelper colorInternetHelper) {
            this.mItem = null;
            this.mTextPaint = null;
            this.mTextPaint = new TextPaint(1);
            this.mTextPaint.setAntiAlias(true);
            this.mItem = colorInternetHelper;
            int i = ColorInternetLabel.this.mUserTextSize;
            this.mTextPaint.setTextSize(i == -1 ? ColorInternetLabel.this.mDefaultTextSize : i);
            this.mTextPaint.density = ColorInternetLabel.this.getResources().getDisplayMetrics().density;
        }

        public void onPressed() {
            this.pressed = !this.pressed;
        }

        public void onReleased() {
            this.pressed = !this.pressed;
        }

        public int[] getCurrentDrawableState() {
            return this.pressed ? ColorInternetLabel.KEY_STATE_PRESSED : ColorInternetLabel.KEY_STATE_NORMAL;
        }

        public ColorInternetHelper getItem() {
            return this.mItem;
        }

        public void setLeft(int i) {
            this.mLeft = i;
        }

        public int getLeft() {
            return this.mLeft;
        }

        public void setRight(int i) {
            this.mRight = i;
        }

        public int getRight() {
            return this.mRight;
        }

        public void setTop(int i) {
            this.mTop = i;
        }

        public int getTop() {
            return this.mTop;
        }

        public void setBottom(int i) {
            this.mBottom = i;
        }

        public int getBottom() {
            return this.mBottom;
        }

        public void setTitle(String str) {
            this.mTitle = str;
        }

        public String getTitle() {
            return this.mTitle;
        }
    }

    private void setDisplayLine() {
        if (this.mSetLine > 0) {
            this.mDisplayLine = Math.min(this.mLine.size(), this.mSetLine);
        } else {
            int size = this.mLine.size();
            int i = this.mMaxLine;
            if (size > i) {
                this.mDisplayLine = i;
            } else {
                this.mDisplayLine = this.mLine.size();
            }
        }
        int i2 = 0;
        int i3 = 0;
        for (int i4 = 0; i4 < this.mDisplayLine; i4++) {
            if (this.mLine.get(i4).intValue() == 0) {
                i2++;
            }
            if (this.mLine.get(i4).intValue() == 1) {
                i3++;
            }
        }
        int i5 = (i2 * 2) + (i3 * 3);
        for (int i6 = 0; i6 < i5 && i5 <= this.mItems.size(); i6++) {
            this.mItems.get(i6).setTitle(fixString(this.mItems.get(i6).getItem().getTitle(), this.mItems.get(i6).mTextPaint));
        }
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        int i;
        int i2;
        int i3;
        if (this.mLine != null) {
            setDisplayLine();
        }
        this.mIndex = 0;
        int i4 = 0;
        int i5 = 0;
        int i6 = 0;
        int i7 = 0;
        int i8 = 0;
        while (i6 < this.mDisplayLine) {
            int i9 = this.mButtonHeight;
            int i10 = i6 * (this.mButtonGap + i9);
            int i11 = i10 + i9;
            ArrayList<Integer> arrayList = this.mLine;
            if (arrayList != null && arrayList.get(i6).intValue() == 0) {
                int i12 = 0;
                while (i12 < 2) {
                    if (i12 == 0) {
                        i5 = this.mViewPaddingLeft;
                        i4 = this.mWiderButtonWidth + i5;
                    }
                    if (i12 == 1) {
                        i3 = i4 + this.mButtonGap;
                        i2 = this.mWindowWidth - this.mViewPaddingLeft;
                    } else {
                        i2 = i4;
                        i3 = i5;
                    }
                    this.mButtonBg.setState(this.mItems.get(this.mIndex).getCurrentDrawableState());
                    i5 = i3;
                    onDrawBg(i5, i10, i2, i11, canvas);
                    i12++;
                    i4 = i2;
                }
            }
            int i13 = i4;
            int i14 = i5;
            ArrayList<Integer> arrayList2 = this.mLine;
            if (arrayList2 != null && arrayList2.get(i6).intValue() == 1) {
                int i15 = i7;
                int i16 = 0;
                while (i16 < 3) {
                    if (i16 != 2) {
                        int i17 = this.mViewPaddingLeft;
                        int i18 = this.mNarrowButtonWidth;
                        i8 = i17 + ((this.mButtonGap + i18) * i16);
                        i15 = i8 + i18;
                    }
                    if (i16 == 2) {
                        i8 = i15 + this.mButtonGap;
                        i = this.mWindowWidth - this.mViewPaddingLeft;
                    } else {
                        i = i15;
                    }
                    this.mButtonBg.setState(this.mItems.get(this.mIndex).getCurrentDrawableState());
                    onDrawBg(i8, i10, i, i11, canvas);
                    i16++;
                    i15 = i;
                }
                i7 = i15;
            }
            i6++;
            i4 = i13;
            i5 = i14;
        }
        onDrawTitle(canvas);
    }

    protected void onDrawTitle(Canvas canvas) {
        for (int i = 0; i < this.mItems.size(); i++) {
            if (this.mItems.get(i).getItem().getTitleColor() == -1) {
                this.mItems.get(i).mTextPaint.setColor(this.mDefaultTextColor);
            } else {
                this.mItems.get(i).mTextPaint.setColor(this.mItems.get(i).getItem().getTitleColor());
            }
            Paint.FontMetricsInt fontMetricsInt = this.mItems.get(i).mTextPaint.getFontMetricsInt();
            String title = this.mItems.get(i).getTitle();
            if (title != null) {
                canvas.drawText(title, this.mItems.get(i).getLeft() + this.mButtonPaddingLeft + ((((this.mItems.get(i).getRight() - this.mItems.get(i).getLeft()) - (this.mButtonPaddingLeft * 2)) - ((int) this.mItems.get(i).mTextPaint.measureText(title))) / 2), this.mItems.get(i).getTop() + (((this.mButtonHeight - (fontMetricsInt.bottom - fontMetricsInt.top)) / 2) - fontMetricsInt.top), this.mItems.get(i).mTextPaint);
            }
        }
    }

    protected void onDrawBg(int i, int i2, int i3, int i4, Canvas canvas) {
        this.mButtonBg.setBounds(i, i2, i3, i4);
        Drawable drawable = this.mButtonBg;
        if (drawable != null) {
            drawable.draw(canvas);
        }
        if (this.mIndex < this.mItems.size()) {
            this.mItems.get(this.mIndex).setLeft(i);
            this.mItems.get(this.mIndex).setTop(i2);
            this.mItems.get(this.mIndex).setRight(i3);
            this.mItems.get(this.mIndex).setBottom(i4);
        }
        this.mIndex++;
    }

    private boolean isMultiPointerEvent(MotionEvent motionEvent) {
        return motionEvent.getPointerId(motionEvent.getActionIndex()) > 0;
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        int i;
        int i2;
        int x = (int) motionEvent.getX();
        int y = (int) motionEvent.getY();
        this.mDownClickIndex = getClickedTabIndex(x, y);
        if (isMultiPointerEvent(motionEvent)) {
            int i3 = this.mDownClickIndex;
            if (i3 >= 0 && (i2 = this.mPreviousIndex) >= 0 && i2 == i3 && this.mItems.get(i2).pressed) {
                OnItemClickListener onItemClickListener = this.mOnItemClickListener;
                if (onItemClickListener != null) {
                    onItemClickListener.onItemClick(this.mItems.get(this.mPreviousIndex).getItem());
                }
                this.mItems.get(this.mPreviousIndex).onReleased();
            }
            invalidate();
            return true;
        }
        int action = motionEvent.getAction();
        if (action == 0) {
            this.mPreviousIndex = getClickedTabIndex(x, y);
            int i4 = this.mPreviousIndex;
            if (-1 == i4) {
                return true;
            }
            if (i4 >= 0) {
                this.mItems.get(i4).onPressed();
            }
            invalidate();
        } else if (action != 1) {
            if (action != 2 && action == 3 && (i = this.mPreviousIndex) >= 0 && this.mItems.get(i).pressed) {
                this.mItems.get(this.mPreviousIndex).onReleased();
                invalidate();
            }
        } else {
            int i5 = this.mPreviousIndex;
            if (i5 >= 0) {
                OnItemClickListener onItemClickListener2 = this.mOnItemClickListener;
                if (onItemClickListener2 != null) {
                    onItemClickListener2.onItemClick(this.mItems.get(i5).getItem());
                }
                if (this.mItems.get(this.mPreviousIndex).pressed) {
                    this.mItems.get(this.mPreviousIndex).onReleased();
                }
            }
            invalidate();
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getClickedTabIndex(int i, int i2) {
        int size;
        ArrayList<DrawItem> arrayList = this.mItems;
        if (arrayList == null || (size = arrayList.size()) <= 0) {
            return -1;
        }
        for (int i3 = 0; i3 < size; i3++) {
            if (this.mItems.get(i3).getLeft() < i && this.mItems.get(i3).getRight() > i && this.mItems.get(i3).getTop() < i2 && this.mItems.get(i3).getBottom() > i2) {
                return i3;
            }
        }
        return -1;
    }

    @Override // android.view.View
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.mDownClickIndex = -1;
        this.mPreviousIndex = -1;
    }

    public void setItemClickListener(OnItemClickListener onItemClickListener) {
        this.mOnItemClickListener = onItemClickListener;
    }

    public void setLine(int i) {
        int i2 = this.mMaxLine;
        if (i > i2) {
            i = i2;
        }
        this.mSetLine = i;
    }

    public int getLine() {
        return this.mDisplayLine;
    }

    public void setTitleSize(int i) {
        this.mUserTextSize = i;
    }

    public int getViewHeight() {
        int size;
        if (this.mSetLine > 0) {
            size = Math.min(this.mLine.size(), this.mSetLine);
        } else {
            int size2 = this.mLine.size();
            int i = this.mMaxLine;
            size = size2 > i ? i : this.mLine.size();
        }
        if (size > 0) {
            return (this.mButtonHeight * size) + ((size - 1) * this.mButtonGap);
        }
        return -1;
    }

    public void setItemButton(ArrayList<ColorInternetHelper> arrayList) {
        boolean z;
        this.mLine = new ArrayList<>();
        if (arrayList != null) {
            this.mItems = new ArrayList<>();
            int size = arrayList.size();
            for (int i = 0; i < size; i++) {
                this.mItems.add(new DrawItem(arrayList.get(i)));
            }
            int i2 = 0;
            while (i2 < size) {
                int i3 = i2 + 2;
                if (i3 >= size) {
                    if (i2 + 1 >= size) {
                        break;
                    }
                    this.mLine.add(new Integer(0));
                    break;
                }
                if (this.mItems.get(i2).mTextPaint.measureText(arrayList.get(i2).getTitle() + arrayList.get(i2 + 1).getTitle() + arrayList.get(i3).getTitle()) > this.mNarrowButtonDisplayWidth * 3) {
                    this.mLine.add(new Integer(0));
                } else {
                    int i4 = i2;
                    while (true) {
                        if (i4 > i3) {
                            z = false;
                            break;
                        } else {
                            if (((int) this.mItems.get(i4).mTextPaint.measureText(arrayList.get(i4).getTitle())) >= this.mNarrowButtonDisplayWidth) {
                                z = true;
                                break;
                            }
                            i4++;
                        }
                    }
                    if (z) {
                        this.mLine.add(new Integer(0));
                    } else {
                        this.mLine.add(new Integer(1));
                        i2 += 3;
                    }
                }
                i2 = i3;
            }
            arrayList.clear();
            invalidate();
        }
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
