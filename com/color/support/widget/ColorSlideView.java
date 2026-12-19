package com.color.support.widget;

import android.animation.Animator;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Region;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.animation.Interpolator;
import android.widget.AbsListView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Scroller;
import androidx.core.view.animation.PathInterpolatorCompat;
import androidx.dynamicanimation.animation.DynamicAnimation;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;
import color.support.v7.appcompat.R;
import com.color.support.animation.ColorPhysicalAnimationUtil;
import com.color.support.compat.widget.AbsListViewNative;
import com.color.support.util.ColorChangeTextUtil;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
public class ColorSlideView extends LinearLayout {
    private static final int ANIM_DURATION = 200;
    private static final int BIT_NUMBER_24 = 24;
    private static final int BIT_NUMBER_32 = 32;
    private static final int COLOR_MASK = 16777215;
    private static final float DAMPING_1 = 0.42857143f;
    private static final float DAMPING_2 = 0.5714286f;
    private static final int DEGREE_180 = 180;
    private static final int DEGREE_270 = 270;
    private static final int DEGREE_360 = 360;
    private static final int DEGREE_90 = 90;
    private static final int DELETAY_VALUE = 4;
    private static final int FADE_ANIM_DURATION = 210;
    private static final int INVALID_POINTER = -1;
    private static final int LISTVIEW_TOUCH_MODE_SCROLL = 3;
    private static final String TAG = "ColorSlideView";
    private static final int VELOCITY_SCALE = 1000;
    private static final int VERTICAL_LINE_WIDTH = 1;
    private static Rect sTempRect = new Rect();
    private int mActivePointerId;
    private int mAlpha;
    private boolean mCanCopy;
    private boolean mCanDelete;
    private boolean mCanRename;
    private Context mContext;
    private int mCurrStatus;
    private Drawable mDiver;
    private boolean mDiverEnable;
    private boolean mDrawItemEnable;
    private ValueAnimator mFadeAnim;
    private int mGroupStyle;
    private int mHolderWidth;
    private int mIconCount;
    private int mInitialHeight;
    private int mInitialMotionX;
    private int mInitialMotionY;
    private Interpolator mInterpolator;
    private boolean mIsBeingDragged;
    private boolean mIsUnableToDrag;
    private int mItemCount;
    private ArrayList<ColorSlideMenuItem> mItems;
    private int mLastMotionX;
    private int mLastMotionY;
    private int mLastX;
    private int mLastY;
    private Layout mLayout;
    private Paint mLinePaint;
    private int mMaximumVelocity;
    private boolean mMenuDividerEnable;
    private OnDeleteItemClickListener mOnDeleteItemClickListener;
    private OnSlideListener mOnSlideListener;
    private OnSlideMenuItemClickListener mOnSlideMenuItemClickListener;
    private OnSmoothScrollListener mOnSmoothScrollListener;
    private int mPaddingRight;
    private Paint mPaint;
    private Path mPath1;
    private Path mPathArc;
    private int mRadius;
    private boolean mScrollAll;
    private Scroller mScroller;
    private int mSlideBackColor;
    private Drawable mSlideColorDrawable;
    private boolean mSlideEnable;
    private int mSlideItemPadding;
    private int mSlideTouchSlop;
    private View mSlideView;
    private Runnable mSmoothScrollRunnable;
    private SpringAnimation mSpringAnimation;
    private boolean mStartDeleteAnimation;
    private String mStringDelete;
    private int mTextPadding;
    private int mTouchSlop;
    private boolean mUseDefaultBackGround;
    private VelocityTracker mVelocityTracker;
    private LinearLayout mViewContent;
    private boolean mhasStartAnimation;

    public interface OnDeleteItemClickListener {
        void onDeleteItemClick();
    }

    public interface OnSlideListener {
        public static final int SLIDE_STATUS_OFF = 0;
        public static final int SLIDE_STATUS_ON = 2;
        public static final int SLIDE_STATUS_START_SCROLL = 1;

        void onSlide(View view, int i);
    }

    public interface OnSlideMenuItemClickListener {
        void onSlideMenuItemClick(ColorSlideMenuItem colorSlideMenuItem, int i);
    }

    public interface OnSmoothScrollListener {
        void onSmoothScroll(View view);
    }

    public static long packRangeInLong(int i, int i2) {
        return ((long) i2) | (((long) i) << 32);
    }

    public static int unpackRangeStartFromLong(long j) {
        return (int) (j >>> 32);
    }

    public ColorSlideView(Context context) {
        super(context);
        this.mHolderWidth = 0;
        this.mCanDelete = false;
        this.mCanCopy = true;
        this.mCanRename = false;
        this.mSlideEnable = true;
        this.mDrawItemEnable = false;
        this.mDiverEnable = false;
        this.mIconCount = 0;
        this.mItemCount = 0;
        this.mAlpha = 0;
        this.mTextPadding = 0;
        this.mLayout = null;
        this.mLastX = 0;
        this.mLastY = 0;
        this.mSlideTouchSlop = 8;
        this.mVelocityTracker = null;
        this.mActivePointerId = -1;
        this.mScrollAll = false;
        this.mIsUnableToDrag = false;
        this.mIsBeingDragged = false;
        this.mhasStartAnimation = false;
        this.mStartDeleteAnimation = true;
        this.mCurrStatus = 0;
        this.mGroupStyle = -1;
        this.mPaddingRight = 18;
        this.mRadius = 20;
        this.mUseDefaultBackGround = true;
        this.mMenuDividerEnable = true;
        initView();
    }

    public ColorSlideView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mHolderWidth = 0;
        this.mCanDelete = false;
        this.mCanCopy = true;
        this.mCanRename = false;
        this.mSlideEnable = true;
        this.mDrawItemEnable = false;
        this.mDiverEnable = false;
        this.mIconCount = 0;
        this.mItemCount = 0;
        this.mAlpha = 0;
        this.mTextPadding = 0;
        this.mLayout = null;
        this.mLastX = 0;
        this.mLastY = 0;
        this.mSlideTouchSlop = 8;
        this.mVelocityTracker = null;
        this.mActivePointerId = -1;
        this.mScrollAll = false;
        this.mIsUnableToDrag = false;
        this.mIsBeingDragged = false;
        this.mhasStartAnimation = false;
        this.mStartDeleteAnimation = true;
        this.mCurrStatus = 0;
        this.mGroupStyle = -1;
        this.mPaddingRight = 18;
        this.mRadius = 20;
        this.mUseDefaultBackGround = true;
        this.mMenuDividerEnable = true;
        initView();
    }

    public void addItem(ColorSlideMenuItem colorSlideMenuItem) {
        addItem(-1, colorSlideMenuItem);
    }

    public void addItem(int i, ColorSlideMenuItem colorSlideMenuItem) {
        if (this.mPaint != null) {
            int iMeasureText = colorSlideMenuItem.getText() != null ? ((int) this.mPaint.measureText((String) colorSlideMenuItem.getText())) + (this.mTextPadding * 2) : 0;
            if (iMeasureText > colorSlideMenuItem.getWidth()) {
                colorSlideMenuItem.setWidth(iMeasureText);
            }
        }
        if (i < 0) {
            this.mItems.add(colorSlideMenuItem);
        } else {
            this.mItems.add(i, colorSlideMenuItem);
        }
        itemWidthChange();
        postInvalidate();
    }

    public void setDeleteEnable(boolean z) {
        if (this.mCanDelete == z) {
            return;
        }
        this.mCanDelete = z;
        if (z) {
            ArrayList<ColorSlideMenuItem> arrayList = this.mItems;
            Context context = this.mContext;
            arrayList.add(0, new ColorSlideMenuItem(context, context.getResources().getDrawable(R.drawable.color_slide_view_delete)));
            if (this.mPaint != null) {
                ColorSlideMenuItem colorSlideMenuItem = this.mItems.get(0);
                int iMeasureText = colorSlideMenuItem.getText() != null ? ((int) this.mPaint.measureText((String) colorSlideMenuItem.getText())) + (this.mTextPadding * 2) : 0;
                if (iMeasureText > colorSlideMenuItem.getWidth()) {
                    colorSlideMenuItem.setWidth(iMeasureText);
                }
            }
        } else {
            this.mItems.remove(0);
        }
        itemWidthChange();
    }

    public void setDeleteItemText(CharSequence charSequence) {
        int iMeasureText;
        if (this.mCanDelete) {
            ColorSlideMenuItem colorSlideMenuItem = this.mItems.get(0);
            colorSlideMenuItem.setText(charSequence);
            Paint paint = this.mPaint;
            if (paint == null || (iMeasureText = ((int) paint.measureText((String) colorSlideMenuItem.getText())) + (this.mTextPadding * 2)) <= colorSlideMenuItem.getWidth()) {
                return;
            }
            colorSlideMenuItem.setWidth(iMeasureText);
            itemWidthChange();
        }
    }

    public void setCanStartDeleteAnimation(boolean z) {
        this.mStartDeleteAnimation = z;
        this.mhasStartAnimation = true;
    }

    public void setDeleteItemIcon(int i) {
        if (this.mCanDelete) {
            this.mItems.get(0).setIcon(i);
        }
    }

    public void setDeleteItemIcon(Drawable drawable) {
        if (this.mCanDelete) {
            this.mItems.get(0).setIcon(drawable);
        }
    }

    public void setDeleteItemText(int i) {
        setDeleteItemText(this.mContext.getText(i));
    }

    public CharSequence getDeleteItemText() {
        if (this.mCanDelete) {
            return this.mItems.get(0).getText();
        }
        return null;
    }

    public void removeItem(int i) {
        if (i < 0 || i >= this.mItems.size()) {
            return;
        }
        this.mItems.remove(i);
        itemWidthChange();
    }

    private void itemWidthChange() {
        this.mHolderWidth = 0;
        this.mItemCount = this.mItems.size();
        for (int i = 0; i < this.mItemCount; i++) {
            this.mHolderWidth += this.mItems.get(i).getWidth();
        }
        this.mHolderWidth += getResources().getDimensionPixelSize(R.dimen.color_slide_view_item_padding) * 2;
    }

    private void initView() {
        this.mContext = getContext();
        if (Build.VERSION.SDK_INT < 21) {
            setLayerType(1, null);
        }
        int suitableFontSize = (int) ColorChangeTextUtil.getSuitableFontSize(getResources().getDimensionPixelSize(R.dimen.TD08), getResources().getConfiguration().fontScale, 2);
        this.mSlideTouchSlop = getResources().getDimensionPixelSize(R.dimen.color_slideview_touch_slop);
        this.mPaint = new TextPaint();
        this.mPaint.setColor(this.mContext.getResources().getColor(R.color.color_slideview_textcolor));
        this.mPaint.setTextSize(suitableFontSize);
        this.mTextPadding = this.mContext.getResources().getDimensionPixelSize(R.dimen.M5);
        this.mPaddingRight = this.mContext.getResources().getDimensionPixelSize(R.dimen.M3);
        this.mRadius = this.mContext.getResources().getDimensionPixelSize(R.dimen.color_slideview_group_round_radius);
        this.mPaint.setAntiAlias(true);
        this.mPaint.setTextAlign(Paint.Align.CENTER);
        this.mItems = new ArrayList<>();
        this.mMaximumVelocity = ViewConfiguration.get(this.mContext).getScaledMaximumFlingVelocity();
        setDeleteEnable(true);
        this.mLinePaint = new TextPaint();
        this.mLinePaint.setStrokeWidth(1.0f);
        this.mLinePaint.setColor(this.mContext.getResources().getColor(R.color.color_slideview_delete_divider_color));
        this.mLinePaint.setAntiAlias(true);
        this.mDiver = getContext().getResources().getDrawable(R.drawable.oppo_divider_horizontal_default);
        this.mInterpolator = PathInterpolatorCompat.create(0.133f, 0.0f, 0.3f, 1.0f);
        this.mScroller = new Scroller(this.mContext, this.mInterpolator);
        setOrientation(0);
        setLayoutParams(new AbsListView.LayoutParams(-1, -1));
        itemWidthChange();
        this.mStringDelete = this.mContext.getString(R.string.color_slide_delete);
        this.mSlideBackColor = this.mContext.getResources().getColor(R.color.color_slideview_backcolor);
        this.mSlideColorDrawable = new ColorDrawable(this.mSlideBackColor);
        this.mSlideBackColor &= 16777215;
        this.mFadeAnim = ObjectAnimator.ofInt(this.mSlideColorDrawable, "Alpha", 0, FADE_ANIM_DURATION);
        this.mFadeAnim.setInterpolator(this.mInterpolator);
        this.mFadeAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.color.support.widget.ColorSlideView.1
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                ColorSlideView.this.mAlpha = ((Integer) valueAnimator.getAnimatedValue()).intValue();
            }
        });
        this.mSlideItemPadding = getResources().getDimensionPixelSize(R.dimen.color_slide_view_item_padding);
        setWillNotDraw(false);
    }

    public void restoreLayout() {
        this.mAlpha = 0;
        this.mSlideView.setTranslationX(0.0f);
        getContentView().getLayoutParams().height = this.mInitialHeight;
        setVisibility(0);
        clearAnimation();
        this.mhasStartAnimation = false;
    }

    @Override // android.widget.LinearLayout, android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (this.mSlideEnable || this.mDrawItemEnable) {
            drawItemBackground(canvas);
        }
        if (this.mDiverEnable) {
            drawDiver(canvas);
        }
    }

    private void drawDiver(Canvas canvas) {
        canvas.save();
        this.mDiver.setBounds(0, getHeight() - this.mDiver.getIntrinsicHeight(), getWidth(), getHeight());
        this.mDiver.draw(canvas);
        canvas.restore();
    }

    public void setUseDefaultBackground(boolean z) {
        this.mUseDefaultBackGround = z;
    }

    public void setGroupOffset(int i) {
        this.mPaddingRight = i;
    }

    public void setMenuDividerEnable(boolean z) {
        this.mMenuDividerEnable = z;
    }

    private void clipTopRound(Canvas canvas) {
        Path path = this.mPath1;
        if (path == null) {
            this.mPath1 = new Path();
        } else {
            path.reset();
        }
        if (isLayoutRtl()) {
            this.mPath1.moveTo(this.mRadius / 2, 0.0f);
            this.mPath1.lineTo(0.0f, 0.0f);
            this.mPath1.lineTo(0.0f, this.mRadius / 2);
        } else {
            this.mPath1.moveTo(this.mHolderWidth, this.mRadius / 2);
            this.mPath1.lineTo(this.mHolderWidth, 0.0f);
            this.mPath1.lineTo(this.mHolderWidth - (this.mRadius / 2), 0.0f);
        }
        this.mPath1.close();
        canvas.clipPath(this.mPath1, Region.Op.DIFFERENCE);
        Path path2 = this.mPathArc;
        if (path2 == null) {
            this.mPathArc = new Path();
        } else {
            path2.reset();
        }
        if (isLayoutRtl()) {
            int i = this.mRadius;
            this.mPathArc.addArc(new RectF(0.0f, 0.0f, i, i), -90.0f, -180.0f);
        } else {
            int i2 = this.mHolderWidth;
            int i3 = this.mRadius;
            this.mPathArc.addArc(new RectF(i2 - i3, 0.0f, i2, i3), 0.0f, -90.0f);
        }
        canvas.clipPath(this.mPathArc, Region.Op.UNION);
    }

    private void clipBottomRound(Canvas canvas) {
        Path path = this.mPath1;
        if (path == null) {
            this.mPath1 = new Path();
        } else {
            path.reset();
        }
        if (isLayoutRtl()) {
            this.mPath1.moveTo(0.0f, getHeight() - (this.mRadius / 2));
            this.mPath1.lineTo(0.0f, getHeight());
            this.mPath1.lineTo(this.mRadius / 2, getHeight());
        } else {
            this.mPath1.moveTo(this.mHolderWidth, getHeight() - (this.mRadius / 2));
            this.mPath1.lineTo(this.mHolderWidth, getHeight());
            this.mPath1.lineTo(this.mHolderWidth - (this.mRadius / 2), getHeight());
        }
        this.mPath1.close();
        canvas.clipPath(this.mPath1, Region.Op.DIFFERENCE);
        Path path2 = this.mPathArc;
        if (path2 == null) {
            this.mPathArc = new Path();
        } else {
            path2.reset();
        }
        if (isLayoutRtl()) {
            int height = getHeight();
            int i = this.mRadius;
            this.mPathArc.addArc(new RectF(0.0f, height - i, i, getHeight()), 90.0f, 180.0f);
        } else {
            this.mPathArc.addArc(new RectF(this.mHolderWidth - this.mRadius, getHeight() - this.mRadius, this.mHolderWidth, getHeight()), 0.0f, 90.0f);
        }
        canvas.clipPath(this.mPathArc, Region.Op.UNION);
    }

    private void drawItemBackground(Canvas canvas) {
        if (this.mItemCount <= 0) {
            return;
        }
        canvas.save();
        int i = this.mAlpha;
        if (i > 0) {
            canvas.drawColor((i << 24) | this.mSlideBackColor);
        }
        int i2 = isLayoutRtl() ? -1 : 1;
        if (isLayoutRtl()) {
            canvas.translate(getWidth(), 0.0f);
        }
        if (this.mLayout == null) {
            this.mLayout = new StaticLayout(this.mStringDelete, (TextPaint) this.mPaint, this.mHolderWidth, Layout.Alignment.ALIGN_CENTER, 1.0f, 0.0f, false);
        }
        int iUnpackRangeStartFromLong = unpackRangeStartFromLong(getLineRangeForDraw(canvas));
        if (iUnpackRangeStartFromLong < 0) {
            canvas.restore();
            return;
        }
        Paint paint = new Paint();
        int color2 = getResources().getColor(R.color.color_slide_view_item_background_color);
        int i3 = this.mAlpha;
        if (i3 > 0) {
            paint.setColor((color2 & 16777215) | (i3 << 24));
        } else {
            paint.setColor(color2);
        }
        paint.setStyle(Paint.Style.FILL_AND_STROKE);
        canvas.drawRect((getWidth() - (getSlideViewScrollX() * i2)) * i2, 0.0f, getWidth() * i2, getHeight(), paint);
        int lineTop = this.mLayout.getLineTop(iUnpackRangeStartFromLong + 1) - this.mLayout.getLineDescent(iUnpackRangeStartFromLong);
        Paint.FontMetrics fontMetrics = this.mPaint.getFontMetrics();
        int iCeil = ((int) Math.ceil(fontMetrics.descent)) - ((int) Math.ceil(fontMetrics.ascent));
        for (int i4 = 0; i4 < this.mItemCount; i4++) {
            this.mItems.get(i4).getBackground();
            Drawable icon = this.mItems.get(i4).getIcon();
            int slideViewScrollX = (getSlideViewScrollX() * i2 <= this.mHolderWidth || this.mhasStartAnimation) ? 0 : (getSlideViewScrollX() * i2) - this.mHolderWidth;
            int slideViewScrollX2 = (getSlideViewScrollX() * i2 <= this.mHolderWidth || !this.mhasStartAnimation) ? 0 : (getSlideViewScrollX() * i2) - this.mHolderWidth;
            int width = (getWidth() - (getSlideViewScrollX() * i2)) + this.mSlideItemPadding;
            int i5 = this.mItemCount;
            int width2 = (width + (((i5 - i4) * slideViewScrollX) / (i5 + 1)) + slideViewScrollX2) * i2;
            for (int i6 = i5 - 1; i6 > i4; i6--) {
                width2 += this.mItems.get(i6).getWidth() * i2;
            }
            int height = getHeight();
            this.mItems.get(i4).getWidth();
            if (this.mItems.get(i4).getText() != null) {
                canvas.drawText((String) this.mItems.get(i4).getText(), ((this.mItems.get(i4).getWidth() * i2) / 2) + width2, ((height / 2) + lineTop) - (iCeil / 2), this.mPaint);
            }
            if (icon != null) {
                int intrinsicWidth = icon.getIntrinsicWidth();
                int intrinsicHeight = icon.getIntrinsicHeight();
                int width3 = width2 + (((this.mItems.get(i4).getWidth() - intrinsicWidth) * i2) / 2);
                int i7 = (height - intrinsicHeight) / 2;
                int i8 = (intrinsicWidth * i2) + width3;
                if (width3 <= i8) {
                    width3 = i8;
                    i8 = width3;
                }
                icon.setBounds(i8, i7, width3, intrinsicHeight + i7);
                icon.draw(canvas);
            }
        }
        canvas.restore();
    }

    public long getLineRangeForDraw(Canvas canvas) {
        synchronized (sTempRect) {
            if (!canvas.getClipBounds(sTempRect)) {
                return packRangeInLong(0, -1);
            }
            int i = sTempRect.top;
            int i2 = sTempRect.bottom;
            int iMax = Math.max(i, 0);
            Layout layout = this.mLayout;
            int iMin = Math.min(layout.getLineTop(layout.getLineCount()), i2);
            if (iMax >= iMin) {
                return packRangeInLong(0, -1);
            }
            return packRangeInLong(getLineForVertical(iMax), getLineForVertical(iMin));
        }
    }

    public int getLineForVertical(int i) {
        int lineCount = this.mLayout.getLineCount();
        int i2 = -1;
        while (lineCount - i2 > 1) {
            int i3 = (lineCount + i2) / 2;
            if (this.mLayout.getLineTop(i3) > i) {
                lineCount = i3;
            } else {
                i2 = i3;
            }
        }
        if (i2 < 0) {
            return 0;
        }
        return i2;
    }

    public void setContentView(View view) {
        if (this.mScrollAll) {
            this.mViewContent.addView(view, new LinearLayout.LayoutParams(-1, -1));
            this.mSlideView = this;
        } else {
            addView(view, new LinearLayout.LayoutParams(-1, -1));
            this.mSlideView = view;
        }
    }

    public View getContentView() {
        return this.mSlideView;
    }

    public void setSlideEnable(boolean z) {
        this.mSlideEnable = z;
    }

    public boolean getSlideEnable() {
        return this.mSlideEnable;
    }

    public void setDrawItemEnable(boolean z) {
        this.mDrawItemEnable = z;
    }

    public boolean getDrawItemEnable() {
        return this.mDrawItemEnable;
    }

    public void setDiverEnable(boolean z) {
        this.mDiverEnable = z;
        invalidate();
    }

    public boolean getDiverEnable() {
        return this.mDiverEnable;
    }

    public void setDiver(int i) {
        setDiver(getContext().getResources().getDrawable(i));
    }

    public void setDiver(Drawable drawable) {
        if (drawable != null) {
            this.mDiverEnable = true;
        } else {
            this.mDiverEnable = false;
        }
        if (this.mDiver != drawable) {
            this.mDiver = drawable;
            invalidate();
        }
    }

    public Drawable getDiver() {
        return this.mDiver;
    }

    @Override // android.view.View
    public boolean hasFocusable() {
        return getVisibility() == 0 && isFocusable();
    }

    public void setOnSlideListener(OnSlideListener onSlideListener) {
        this.mOnSlideListener = onSlideListener;
    }

    public void shrink() {
        SpringAnimation springAnimation = this.mSpringAnimation;
        if (springAnimation != null) {
            springAnimation.skipToEnd();
        }
        if (getSlideViewScrollX() != 0) {
            if (this.mOnSmoothScrollListener != null) {
                Runnable runnable = this.mSmoothScrollRunnable;
                if (runnable != null) {
                    removeCallbacks(runnable);
                }
                this.mSmoothScrollRunnable = new Runnable() { // from class: com.color.support.widget.ColorSlideView.2
                    @Override // java.lang.Runnable
                    public void run() {
                        ColorSlideView.this.mSmoothScrollRunnable = null;
                        if (ColorSlideView.this.mOnSmoothScrollListener != null) {
                            ColorSlideView.this.mOnSmoothScrollListener.onSmoothScroll(ColorSlideView.this);
                        }
                    }
                };
                postDelayed(this.mSmoothScrollRunnable, 200L);
            }
            smoothScrollTo(0, 0);
        }
    }

    public Scroller getScroll() {
        return this.mScroller;
    }

    @Override // android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        int scrollX;
        int i;
        int i2;
        int i3;
        if (!this.mSlideEnable) {
            return false;
        }
        int action = motionEvent.getAction() & 255;
        if (action == 3 || action == 1) {
            this.mIsBeingDragged = false;
            this.mIsUnableToDrag = false;
            this.mActivePointerId = -1;
            return false;
        }
        if (action != 0) {
            if (this.mIsBeingDragged) {
                return true;
            }
            if (this.mIsUnableToDrag) {
                return false;
            }
        }
        if (this.mScrollAll) {
            scrollX = getScrollX();
        } else {
            scrollX = this.mSlideView.getScrollX();
        }
        if (action == 0) {
            this.mActivePointerId = motionEvent.getPointerId(0);
            initOrResetVelocityTracker();
            this.mVelocityTracker.addMovement(motionEvent);
            int x = (int) motionEvent.getX();
            this.mInitialMotionX = x;
            this.mLastMotionX = x;
            int y = (int) motionEvent.getY();
            this.mInitialMotionY = y;
            this.mLastMotionY = y;
            this.mIsUnableToDrag = false;
            OnSlideListener onSlideListener = this.mOnSlideListener;
            if (onSlideListener != null) {
                onSlideListener.onSlide(this, 1);
            }
        } else if (action == 2 && (i = this.mActivePointerId) != -1) {
            int iFindPointerIndex = motionEvent.findPointerIndex(i);
            int x2 = (int) motionEvent.getX(iFindPointerIndex);
            int i4 = x2 - this.mLastMotionX;
            int iAbs = Math.abs(i4);
            int y2 = (int) motionEvent.getY(iFindPointerIndex);
            int iAbs2 = Math.abs(y2 - this.mInitialMotionY);
            this.mLastMotionX = x2;
            this.mLastMotionY = y2;
            if (iAbs > this.mTouchSlop && iAbs * 0.5f > iAbs2) {
                this.mIsBeingDragged = true;
                requestParentDisallowInterceptTouchEvent(true);
                this.mLastMotionX = i4 > 0 ? this.mInitialMotionX + this.mTouchSlop : this.mInitialMotionX - this.mTouchSlop;
                this.mLastMotionY = y2;
            } else if (iAbs2 > this.mTouchSlop) {
                this.mIsUnableToDrag = true;
            }
            if (this.mIsBeingDragged) {
                initVelocityTrackerIfNotExists();
                this.mVelocityTracker.addMovement(motionEvent);
                if (Math.abs(scrollX) >= this.mHolderWidth || this.mItemCount == 1) {
                    i2 = (i4 * 3) / 7;
                } else {
                    i2 = (i4 * 4) / 7;
                }
                int i5 = scrollX - i2;
                if ((getLayoutDirection() != 1 && i5 < 0) || (getLayoutDirection() == 1 && i5 > 0)) {
                    i3 = 0;
                } else if (Math.abs(i5) > this.mHolderWidth) {
                    i3 = getLayoutDirection() == 1 ? -this.mHolderWidth : this.mHolderWidth;
                } else {
                    i3 = i5;
                }
                if (this.mScrollAll) {
                    scrollTo(i3, 0);
                } else {
                    this.mSlideView.scrollTo(i3, 0);
                }
            }
        }
        return this.mIsBeingDragged;
    }

    /* JADX WARN: Code duplicated, block: B:131:0x020f  */
    /* JADX WARN: Code duplicated, block: B:154:0x0257  */
    /* JADX WARN: Code duplicated, block: B:155:0x0259  */
    /* JADX WARN: Code duplicated, block: B:201:0x032a  */
    /* JADX WARN: Multi-variable type inference failed */
    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        int scrollX;
        int i;
        int i2;
        boolean z;
        boolean z2;
        ViewParent parent;
        int i3;
        int actionMasked = motionEvent.getActionMasked();
        if (!this.mSlideEnable) {
            if (!this.mDrawItemEnable) {
                return false;
            }
            if (actionMasked == 0) {
                float x = motionEvent.getX();
                if (isLayoutRtl()) {
                    if (x > this.mHolderWidth) {
                        return false;
                    }
                } else if (x < getWidth() - getSlideViewScrollX()) {
                    return false;
                }
            }
        }
        int x2 = (int) motionEvent.getX();
        int y = (int) motionEvent.getY();
        if (this.mScrollAll) {
            scrollX = getScrollX();
        } else {
            scrollX = this.mSlideView.getScrollX();
        }
        initVelocityTrackerIfNotExists();
        int action = motionEvent.getAction();
        if (action == 0) {
            if (!this.mScroller.isFinished()) {
                this.mScroller.abortAnimation();
            }
            OnSlideListener onSlideListener = this.mOnSlideListener;
            if (onSlideListener != null) {
                onSlideListener.onSlide(this, 1);
            }
            this.mActivePointerId = motionEvent.getPointerId(0);
            int x3 = (int) motionEvent.getX();
            this.mInitialMotionX = x3;
            this.mLastMotionX = x3;
            int y2 = (int) motionEvent.getY();
            this.mInitialMotionY = y2;
            this.mLastMotionY = y2;
            ViewParent parent2 = getParent();
            if (parent2 != null && this.mSlideEnable) {
                ViewGroup viewGroup = (ViewGroup) parent2;
                float scrollX2 = viewGroup.getScrollX() - getLeft();
                float scrollY = viewGroup.getScrollY() - getTop();
                motionEvent.offsetLocation(-scrollX2, -scrollY);
                viewGroup.onTouchEvent(motionEvent);
                motionEvent.offsetLocation(scrollX2, scrollY);
                parent2.requestDisallowInterceptTouchEvent(true);
            }
        } else if (action == 1) {
            if (this.mSlideEnable || (this.mDrawItemEnable && getSlideViewScrollX() != 0 && Math.abs(getSlideViewScrollX()) != this.mHolderWidth)) {
                VelocityTracker velocityTracker = this.mVelocityTracker;
                velocityTracker.computeCurrentVelocity(1000, this.mMaximumVelocity);
                int xVelocity = (int) velocityTracker.getXVelocity(this.mActivePointerId);
                if (xVelocity < -1000) {
                    if (isLayoutRtl()) {
                        i = 0;
                    } else {
                        i = this.mHolderWidth;
                    }
                } else if (xVelocity > 1000) {
                    if (isLayoutRtl()) {
                        i2 = this.mHolderWidth;
                        i = -i2;
                    } else {
                        i = 0;
                    }
                } else if (((double) Math.abs(scrollX)) - (((double) this.mHolderWidth) * 0.5d) <= 0.0d) {
                    i = 0;
                } else if (isLayoutRtl()) {
                    i2 = this.mHolderWidth;
                    i = -i2;
                } else {
                    i = this.mHolderWidth;
                }
                int slideViewScrollX = getSlideViewScrollX();
                int i4 = this.mHolderWidth;
                if (slideViewScrollX > i4 && i == i4) {
                    this.mCurrStatus = i == 0 ? 0 : 2;
                    OnSlideListener onSlideListener2 = this.mOnSlideListener;
                    if (onSlideListener2 != null) {
                        onSlideListener2.onSlide(this, this.mCurrStatus);
                    }
                    animationScrollTo(i, 0);
                } else {
                    smoothScrollTo(i, 0);
                    this.mCurrStatus = i == 0 ? 0 : 2;
                    OnSlideListener onSlideListener3 = this.mOnSlideListener;
                    if (onSlideListener3 != null) {
                        onSlideListener3.onSlide(this, this.mCurrStatus);
                    }
                }
            }
            if (Math.abs(getSlideViewScrollX()) == this.mHolderWidth) {
                if (isLayoutRtl()) {
                    int i5 = this.mInitialMotionX;
                    int i6 = this.mHolderWidth;
                    if (i5 >= i6 || x2 >= i6) {
                        z = false;
                    } else {
                        z = true;
                    }
                } else if (this.mInitialMotionX <= getWidth() - this.mHolderWidth || x2 <= getWidth() - this.mHolderWidth) {
                    z = false;
                } else {
                    z = true;
                }
                if (z) {
                    for (int i7 = 0; i7 < this.mItemCount; i7++) {
                        int width = 0;
                        for (int i8 = 0; i8 < i7; i8++) {
                            width += this.mItems.get(i8).getWidth();
                        }
                        if (!isLayoutRtl() ? this.mInitialMotionX <= (getWidth() - width) - this.mItems.get(i7).getWidth() || x2 <= (getWidth() - width) - this.mItems.get(i7).getWidth() : this.mInitialMotionX >= this.mItems.get(i7).getWidth() + width || x2 >= width + this.mItems.get(i7).getWidth()) {
                            if (this.mCanDelete && i7 == 0 && !this.mhasStartAnimation && this.mStartDeleteAnimation) {
                                this.mhasStartAnimation = true;
                                startDeleteAnimation(this.mSlideView);
                            }
                            playSoundEffect(0);
                            OnSlideMenuItemClickListener onSlideMenuItemClickListener = this.mOnSlideMenuItemClickListener;
                            if (onSlideMenuItemClickListener == null) {
                                break;
                            }
                            onSlideMenuItemClickListener.onSlideMenuItemClick(this.mItems.get(i7), i7);
                            break;
                        }
                    }
                } else {
                    if (this.mInitialMotionX < getWidth() - this.mHolderWidth) {
                        int width2 = getWidth();
                        int i9 = this.mHolderWidth;
                        if (x2 >= width2 - i9 || this.mInitialMotionX - x2 >= (-i9)) {
                            z2 = false;
                        } else {
                            z2 = true;
                        }
                    } else {
                        z2 = false;
                    }
                    if (isLayoutRtl()) {
                        int i10 = this.mInitialMotionX;
                        int i11 = this.mHolderWidth;
                        z2 = i10 < i11 && x2 > i11 && i10 - x2 > i11;
                    }
                    if (z2) {
                        shrink();
                    }
                }
            }
            ViewParent parent3 = getParent();
            if (parent3 != null && this.mSlideEnable) {
                ViewGroup viewGroup2 = (ViewGroup) parent3;
                float scrollX3 = viewGroup2.getScrollX() - getLeft();
                float scrollY2 = viewGroup2.getScrollY() - getTop();
                motionEvent.offsetLocation(-scrollX3, -scrollY2);
                if (!this.mIsBeingDragged && (!isLayoutRtl() ? getSlideViewScrollX() <= 0 : getSlideViewScrollX() >= 0)) {
                    viewGroup2.onTouchEvent(motionEvent);
                } else {
                    MotionEvent motionEventObtain = MotionEvent.obtain(motionEvent);
                    motionEventObtain.setAction(3);
                    viewGroup2.onTouchEvent(motionEventObtain);
                    motionEventObtain.recycle();
                }
                motionEvent.offsetLocation(scrollX3, scrollY2);
            }
            endDrag();
        } else if (action == 2) {
            int iCalcRealOverScrollDist = x2 - this.mLastMotionX;
            int i12 = y - this.mLastMotionY;
            int iFindPointerIndex = motionEvent.findPointerIndex(this.mActivePointerId);
            int x4 = (int) motionEvent.getX(iFindPointerIndex);
            int i13 = x4 - this.mLastMotionX;
            int iAbs = Math.abs(i13);
            int y3 = (int) motionEvent.getY(iFindPointerIndex);
            int iAbs2 = Math.abs(y3 - this.mInitialMotionY);
            this.mLastMotionX = x4;
            this.mLastMotionY = y3;
            if (iAbs > 8 && iAbs * 0.8f > iAbs2) {
                this.mIsBeingDragged = true;
                this.mLastMotionX = i13 > 0 ? this.mInitialMotionX + 8 : this.mInitialMotionX - 8;
                this.mLastMotionY = y;
            }
            if (this.mIsBeingDragged && iCalcRealOverScrollDist != 0 && this.mSlideEnable) {
                int iAbs3 = Math.abs(scrollX);
                int i14 = this.mHolderWidth;
                if (iAbs3 >= i14) {
                    iCalcRealOverScrollDist = ColorPhysicalAnimationUtil.calcRealOverScrollDist(iCalcRealOverScrollDist, -(scrollX - i14), getWidth() - this.mHolderWidth);
                }
                int i15 = scrollX - iCalcRealOverScrollDist;
                ViewParent parent4 = getParent();
                if (parent4 != 0) {
                    parent4.requestDisallowInterceptTouchEvent(true);
                    ((View) parent4).setPressed(false);
                }
                setPressed(false);
                if ((getLayoutDirection() == 1 || i15 >= 0) && (getLayoutDirection() != 1 || i15 <= 0)) {
                    Math.abs(i15);
                    int i16 = this.mHolderWidth;
                } else {
                    i15 = 0;
                }
                if (this.mScrollAll) {
                    scrollTo(i15, 0);
                } else {
                    this.mSlideView.scrollTo(i15, 0);
                }
                this.mLastMotionX = x2;
                this.mLastMotionY = y;
                VelocityTracker velocityTracker2 = this.mVelocityTracker;
                if (velocityTracker2 != null) {
                    velocityTracker2.addMovement(motionEvent);
                }
                return true;
            }
            if (i12 != 0 && (parent = getParent()) != 0) {
                if (!this.mIsBeingDragged && (i12 > 6 || i12 < -6)) {
                    parent.requestDisallowInterceptTouchEvent(false);
                    if (parent instanceof ListView) {
                        try {
                            AbsListViewNative.setTouchMode((AbsListView) parent, 0);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
                ((View) parent).setPressed(false);
                setPressed(false);
            }
        } else if (action == 3) {
            if (((double) scrollX) - (((double) this.mHolderWidth) * 0.5d) > 0.0d) {
                i3 = isLayoutRtl() ? -this.mHolderWidth : this.mHolderWidth;
            } else {
                i3 = 0;
            }
            smoothScrollTo(i3, 0);
            this.mCurrStatus = i3 == 0 ? 0 : 2;
            OnSlideListener onSlideListener4 = this.mOnSlideListener;
            if (onSlideListener4 != null) {
                onSlideListener4.onSlide(this, this.mCurrStatus);
            }
            ViewParent parent5 = getParent();
            if (parent5 != null) {
                parent5.requestDisallowInterceptTouchEvent(false);
                Integer numValueOf = null;
                try {
                    numValueOf = Integer.valueOf(AbsListViewNative.getTouchMode((AbsListView) parent5));
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
                if ((parent5 instanceof ListView) && numValueOf != null && numValueOf.intValue() < 3) {
                    ViewGroup viewGroup3 = (ViewGroup) parent5;
                    float scrollX4 = viewGroup3.getScrollX() - getLeft();
                    float scrollY3 = viewGroup3.getScrollY() - getTop();
                    motionEvent.offsetLocation(-scrollX4, -scrollY3);
                    viewGroup3.onTouchEvent(motionEvent);
                    motionEvent.offsetLocation(scrollX4, scrollY3);
                }
            }
            endDrag();
        }
        this.mLastX = x2;
        this.mLastY = y;
        VelocityTracker velocityTracker3 = this.mVelocityTracker;
        if (velocityTracker3 != null) {
            velocityTracker3.addMovement(motionEvent);
        }
        return true;
    }

    private void endDrag() {
        recycleVelocityTracker();
        this.mIsBeingDragged = false;
        this.mIsUnableToDrag = false;
    }

    private void requestParentDisallowInterceptTouchEvent(boolean z) {
        ViewParent parent = getParent();
        if (parent != null) {
            parent.requestDisallowInterceptTouchEvent(z);
        }
    }

    private void initVelocityTrackerIfNotExists() {
        if (this.mVelocityTracker == null) {
            this.mVelocityTracker = VelocityTracker.obtain();
        }
    }

    private void initOrResetVelocityTracker() {
        VelocityTracker velocityTracker = this.mVelocityTracker;
        if (velocityTracker == null) {
            this.mVelocityTracker = VelocityTracker.obtain();
        } else {
            velocityTracker.clear();
        }
    }

    private void recycleVelocityTracker() {
        VelocityTracker velocityTracker = this.mVelocityTracker;
        if (velocityTracker != null) {
            velocityTracker.recycle();
            this.mVelocityTracker = null;
        }
    }

    public void startDeleteAnimation(View view) {
        int i = getLayoutDirection() == 1 ? -this.mHolderWidth : this.mHolderWidth;
        int width = getLayoutDirection() == 1 ? -getWidth() : getWidth();
        this.mInitialHeight = getMeasuredHeight();
        new ColorSlideDeleteAnimation(view, this, i, width, getHeight(), 0) { // from class: com.color.support.widget.ColorSlideView.3
            @Override // com.color.support.widget.ColorSlideDeleteAnimation
            public void itemViewDelete() {
                if (ColorSlideView.this.mOnDeleteItemClickListener != null) {
                    ColorSlideView.this.mhasStartAnimation = false;
                    ColorSlideView.this.mOnDeleteItemClickListener.onDeleteItemClick();
                }
            }
        }.startAnimation();
    }

    public void startDeleteAnimation(View view, float f, float f2, float f3, float f4) {
        if (this.mhasStartAnimation) {
            return;
        }
        this.mhasStartAnimation = true;
        ColorDeleteAnimation colorDeleteAnimation = new ColorDeleteAnimation(view, f, f2, f3, f4) { // from class: com.color.support.widget.ColorSlideView.4
            @Override // com.color.support.widget.ColorDeleteAnimation, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                super.onAnimationEnd(animator);
                if (ColorSlideView.this.mOnDeleteItemClickListener != null) {
                    ColorSlideView colorSlideView = ColorSlideView.this;
                    colorSlideView.mInitialHeight = colorSlideView.getMeasuredHeight();
                    ColorSlideView.this.mFadeAnim.setDuration(200L);
                    ColorSlideView.this.mFadeAnim.start();
                    ColorSlideView.this.startAnimation(new ColorSlideCollapseAnimation(ColorSlideView.this) { // from class: com.color.support.widget.ColorSlideView.4.1
                        @Override // com.color.support.widget.ColorSlideCollapseAnimation
                        public void onItemDelete() {
                            ColorSlideView.this.mhasStartAnimation = false;
                            ColorSlideView.this.mOnDeleteItemClickListener.onDeleteItemClick();
                        }
                    });
                }
            }
        };
        colorDeleteAnimation.setDuration(200L);
        colorDeleteAnimation.start();
    }

    public void animationScrollTo(int i, int i2) {
        this.mSpringAnimation = new SpringAnimation(this.mSlideView, SpringAnimation.SCROLL_X).setSpring(new SpringForce(i).setDampingRatio(1.0f).setStiffness(200.0f));
        this.mSpringAnimation.start();
        this.mSpringAnimation.addEndListener(new DynamicAnimation.OnAnimationEndListener() { // from class: com.color.support.widget.ColorSlideView.5
            @Override // androidx.dynamicanimation.animation.DynamicAnimation.OnAnimationEndListener
            public void onAnimationEnd(DynamicAnimation dynamicAnimation, boolean z, float f, float f2) {
            }
        });
    }

    public int getHolderWidth() {
        return this.mHolderWidth;
    }

    public void smoothScrollTo(int i, int i2) {
        int slideViewScrollX = getSlideViewScrollX();
        int i3 = i - slideViewScrollX;
        int iAbs = Math.abs(i3) * 3;
        this.mScroller.startScroll(slideViewScrollX, 0, i3, 0, iAbs > 200 ? 200 : iAbs);
        invalidate();
    }

    public int getSlideViewScrollX() {
        if (this.mScrollAll) {
            return getScrollX();
        }
        return this.mSlideView.getScrollX();
    }

    public void setSlideViewScrollX(int i) {
        if (this.mScrollAll) {
            scrollTo(i, getScrollY());
        } else {
            View view = this.mSlideView;
            view.scrollTo(i, view.getScrollY());
        }
    }

    @Override // android.view.View
    public void computeScroll() {
        if (this.mScroller.computeScrollOffset()) {
            if (this.mScrollAll) {
                scrollTo(this.mScroller.getCurrX(), this.mScroller.getCurrY());
            } else {
                this.mSlideView.scrollTo(this.mScroller.getCurrX(), this.mScroller.getCurrY());
            }
            postInvalidate();
        }
    }

    public boolean isLayoutRtl() {
        return Build.VERSION.SDK_INT > 16 && getLayoutDirection() == 1;
    }

    public void setOnDeleteItemClickListener(OnDeleteItemClickListener onDeleteItemClickListener) {
        this.mOnDeleteItemClickListener = onDeleteItemClickListener;
    }

    public void setOnSmoothScrollListener(OnSmoothScrollListener onSmoothScrollListener) {
        this.mOnSmoothScrollListener = onSmoothScrollListener;
    }

    public void setOnSlideMenuItemClickListener(OnSlideMenuItemClickListener onSlideMenuItemClickListener) {
        this.mOnSlideMenuItemClickListener = onSlideMenuItemClickListener;
    }
}
