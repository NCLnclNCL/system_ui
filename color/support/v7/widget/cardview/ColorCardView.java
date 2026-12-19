package color.support.v7.widget.cardview;

import android.R;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.AttributeSet;
import android.view.View;
import android.widget.FrameLayout;
import androidx.annotation.ColorInt;
import androidx.annotation.Nullable;

/* JADX INFO: loaded from: classes.dex */
public class ColorCardView extends FrameLayout {
    private static final int[] COLOR_BACKGROUND_ATTR = {R.attr.colorBackground};
    private static final CardViewImpl IMPL;
    private final CardViewDelegate mCardViewDelegate;
    private boolean mCompatPadding;
    final Rect mContentPadding;
    private boolean mPreventCornerOverlap;
    final Rect mShadowBounds;
    int mUserSetMinHeight;
    int mUserSetMinWidth;

    @Override // android.view.View
    public void setPadding(int i, int i2, int i3, int i4) {
    }

    @Override // android.view.View
    public void setPaddingRelative(int i, int i2, int i3, int i4) {
    }

    static {
        if (Build.VERSION.SDK_INT >= 21) {
            IMPL = new CardViewApi21Impl();
        } else if (Build.VERSION.SDK_INT >= 17) {
            IMPL = new CardViewApi17Impl();
        } else {
            IMPL = new CardViewBaseImpl();
        }
        IMPL.initStatic();
    }

    public ColorCardView(Context context) {
        super(context);
        this.mContentPadding = new Rect();
        this.mShadowBounds = new Rect();
        this.mCardViewDelegate = new CardViewDelegate() { // from class: color.support.v7.widget.cardview.ColorCardView.1
            private Drawable mCardBackground;

            @Override // color.support.v7.widget.cardview.CardViewDelegate
            public void setCardBackground(Drawable drawable) {
                this.mCardBackground = drawable;
                ColorCardView.this.setBackgroundDrawable(drawable);
            }

            @Override // color.support.v7.widget.cardview.CardViewDelegate
            public boolean getUseCompatPadding() {
                return ColorCardView.this.getUseCompatPadding();
            }

            @Override // color.support.v7.widget.cardview.CardViewDelegate
            public boolean getPreventCornerOverlap() {
                return ColorCardView.this.getPreventCornerOverlap();
            }

            @Override // color.support.v7.widget.cardview.CardViewDelegate
            public void setShadowPadding(int i, int i2, int i3, int i4) {
                ColorCardView.this.mShadowBounds.set(i, i2, i3, i4);
                ColorCardView colorCardView = ColorCardView.this;
                ColorCardView.super.setPadding(i + colorCardView.mContentPadding.left, i2 + ColorCardView.this.mContentPadding.top, i3 + ColorCardView.this.mContentPadding.right, i4 + ColorCardView.this.mContentPadding.bottom);
            }

            @Override // color.support.v7.widget.cardview.CardViewDelegate
            public void setMinWidthHeightInternal(int i, int i2) {
                if (i > ColorCardView.this.mUserSetMinWidth) {
                    ColorCardView.super.setMinimumWidth(i);
                }
                if (i2 > ColorCardView.this.mUserSetMinHeight) {
                    ColorCardView.super.setMinimumHeight(i2);
                }
            }

            @Override // color.support.v7.widget.cardview.CardViewDelegate
            public Drawable getCardBackground() {
                return this.mCardBackground;
            }

            @Override // color.support.v7.widget.cardview.CardViewDelegate
            public View getCardView() {
                return ColorCardView.this;
            }
        };
        initialize(context, null, 0);
    }

    public ColorCardView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mContentPadding = new Rect();
        this.mShadowBounds = new Rect();
        this.mCardViewDelegate = new CardViewDelegate() { // from class: color.support.v7.widget.cardview.ColorCardView.1
            private Drawable mCardBackground;

            @Override // color.support.v7.widget.cardview.CardViewDelegate
            public void setCardBackground(Drawable drawable) {
                this.mCardBackground = drawable;
                ColorCardView.this.setBackgroundDrawable(drawable);
            }

            @Override // color.support.v7.widget.cardview.CardViewDelegate
            public boolean getUseCompatPadding() {
                return ColorCardView.this.getUseCompatPadding();
            }

            @Override // color.support.v7.widget.cardview.CardViewDelegate
            public boolean getPreventCornerOverlap() {
                return ColorCardView.this.getPreventCornerOverlap();
            }

            @Override // color.support.v7.widget.cardview.CardViewDelegate
            public void setShadowPadding(int i, int i2, int i3, int i4) {
                ColorCardView.this.mShadowBounds.set(i, i2, i3, i4);
                ColorCardView colorCardView = ColorCardView.this;
                ColorCardView.super.setPadding(i + colorCardView.mContentPadding.left, i2 + ColorCardView.this.mContentPadding.top, i3 + ColorCardView.this.mContentPadding.right, i4 + ColorCardView.this.mContentPadding.bottom);
            }

            @Override // color.support.v7.widget.cardview.CardViewDelegate
            public void setMinWidthHeightInternal(int i, int i2) {
                if (i > ColorCardView.this.mUserSetMinWidth) {
                    ColorCardView.super.setMinimumWidth(i);
                }
                if (i2 > ColorCardView.this.mUserSetMinHeight) {
                    ColorCardView.super.setMinimumHeight(i2);
                }
            }

            @Override // color.support.v7.widget.cardview.CardViewDelegate
            public Drawable getCardBackground() {
                return this.mCardBackground;
            }

            @Override // color.support.v7.widget.cardview.CardViewDelegate
            public View getCardView() {
                return ColorCardView.this;
            }
        };
        initialize(context, attributeSet, 0);
    }

    public ColorCardView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mContentPadding = new Rect();
        this.mShadowBounds = new Rect();
        this.mCardViewDelegate = new CardViewDelegate() { // from class: color.support.v7.widget.cardview.ColorCardView.1
            private Drawable mCardBackground;

            @Override // color.support.v7.widget.cardview.CardViewDelegate
            public void setCardBackground(Drawable drawable) {
                this.mCardBackground = drawable;
                ColorCardView.this.setBackgroundDrawable(drawable);
            }

            @Override // color.support.v7.widget.cardview.CardViewDelegate
            public boolean getUseCompatPadding() {
                return ColorCardView.this.getUseCompatPadding();
            }

            @Override // color.support.v7.widget.cardview.CardViewDelegate
            public boolean getPreventCornerOverlap() {
                return ColorCardView.this.getPreventCornerOverlap();
            }

            @Override // color.support.v7.widget.cardview.CardViewDelegate
            public void setShadowPadding(int i2, int i3, int i4, int i5) {
                ColorCardView.this.mShadowBounds.set(i2, i3, i4, i5);
                ColorCardView colorCardView = ColorCardView.this;
                ColorCardView.super.setPadding(i2 + colorCardView.mContentPadding.left, i3 + ColorCardView.this.mContentPadding.top, i4 + ColorCardView.this.mContentPadding.right, i5 + ColorCardView.this.mContentPadding.bottom);
            }

            @Override // color.support.v7.widget.cardview.CardViewDelegate
            public void setMinWidthHeightInternal(int i2, int i3) {
                if (i2 > ColorCardView.this.mUserSetMinWidth) {
                    ColorCardView.super.setMinimumWidth(i2);
                }
                if (i3 > ColorCardView.this.mUserSetMinHeight) {
                    ColorCardView.super.setMinimumHeight(i3);
                }
            }

            @Override // color.support.v7.widget.cardview.CardViewDelegate
            public Drawable getCardBackground() {
                return this.mCardBackground;
            }

            @Override // color.support.v7.widget.cardview.CardViewDelegate
            public View getCardView() {
                return ColorCardView.this;
            }
        };
        initialize(context, attributeSet, i);
    }

    public boolean getUseCompatPadding() {
        return this.mCompatPadding;
    }

    public void setUseCompatPadding(boolean z) {
        if (this.mCompatPadding != z) {
            this.mCompatPadding = z;
            IMPL.onCompatPaddingChanged(this.mCardViewDelegate);
        }
    }

    public void setContentPadding(int i, int i2, int i3, int i4) {
        this.mContentPadding.set(i, i2, i3, i4);
        IMPL.updatePadding(this.mCardViewDelegate);
    }

    @Override // android.widget.FrameLayout, android.view.View
    protected void onMeasure(int i, int i2) {
        if (!(IMPL instanceof CardViewApi21Impl)) {
            int mode = View.MeasureSpec.getMode(i);
            if (mode == Integer.MIN_VALUE || mode == 1073741824) {
                i = View.MeasureSpec.makeMeasureSpec(Math.max((int) Math.ceil(IMPL.getMinWidth(this.mCardViewDelegate)), View.MeasureSpec.getSize(i)), mode);
            }
            int mode2 = View.MeasureSpec.getMode(i2);
            if (mode2 == Integer.MIN_VALUE || mode2 == 1073741824) {
                i2 = View.MeasureSpec.makeMeasureSpec(Math.max((int) Math.ceil(IMPL.getMinHeight(this.mCardViewDelegate)), View.MeasureSpec.getSize(i2)), mode2);
            }
            super.onMeasure(i, i2);
            return;
        }
        super.onMeasure(i, i2);
    }

    private void initialize(Context context, AttributeSet attributeSet, int i) {
        int color2;
        ColorStateList colorStateListValueOf;
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, color.support.v7.appcompat.R.styleable.ColorCardView, i, 0);
        if (typedArrayObtainStyledAttributes.hasValue(color.support.v7.appcompat.R.styleable.ColorCardView_cardBackgroundColor)) {
            colorStateListValueOf = typedArrayObtainStyledAttributes.getColorStateList(color.support.v7.appcompat.R.styleable.ColorCardView_cardBackgroundColor);
        } else {
            TypedArray typedArrayObtainStyledAttributes2 = getContext().obtainStyledAttributes(COLOR_BACKGROUND_ATTR);
            int color3 = typedArrayObtainStyledAttributes2.getColor(0, 0);
            typedArrayObtainStyledAttributes2.recycle();
            float[] fArr = new float[3];
            Color.colorToHSV(color3, fArr);
            if (fArr[2] > 0.5f) {
                color2 = getResources().getColor(color.support.v7.appcompat.R.color.cardview_light_background);
            } else {
                color2 = getResources().getColor(color.support.v7.appcompat.R.color.cardview_dark_background);
            }
            colorStateListValueOf = ColorStateList.valueOf(color2);
        }
        ColorStateList colorStateList = colorStateListValueOf;
        float dimension = typedArrayObtainStyledAttributes.getDimension(color.support.v7.appcompat.R.styleable.ColorCardView_cardCornerRadius, 0.0f);
        float dimension2 = typedArrayObtainStyledAttributes.getDimension(color.support.v7.appcompat.R.styleable.ColorCardView_cardElevation, 0.0f);
        float dimension3 = typedArrayObtainStyledAttributes.getDimension(color.support.v7.appcompat.R.styleable.ColorCardView_cardMaxElevation, 0.0f);
        this.mCompatPadding = typedArrayObtainStyledAttributes.getBoolean(color.support.v7.appcompat.R.styleable.ColorCardView_cardUseCompatPadding, false);
        this.mPreventCornerOverlap = typedArrayObtainStyledAttributes.getBoolean(color.support.v7.appcompat.R.styleable.ColorCardView_cardPreventCornerOverlap, true);
        int dimensionPixelSize = typedArrayObtainStyledAttributes.getDimensionPixelSize(color.support.v7.appcompat.R.styleable.ColorCardView_contentPadding, 0);
        this.mContentPadding.left = typedArrayObtainStyledAttributes.getDimensionPixelSize(color.support.v7.appcompat.R.styleable.ColorCardView_contentPaddingLeft, dimensionPixelSize);
        this.mContentPadding.top = typedArrayObtainStyledAttributes.getDimensionPixelSize(color.support.v7.appcompat.R.styleable.ColorCardView_contentPaddingTop, dimensionPixelSize);
        this.mContentPadding.right = typedArrayObtainStyledAttributes.getDimensionPixelSize(color.support.v7.appcompat.R.styleable.ColorCardView_contentPaddingRight, dimensionPixelSize);
        this.mContentPadding.bottom = typedArrayObtainStyledAttributes.getDimensionPixelSize(color.support.v7.appcompat.R.styleable.ColorCardView_contentPaddingBottom, dimensionPixelSize);
        float f = dimension2 > dimension3 ? dimension2 : dimension3;
        this.mUserSetMinWidth = typedArrayObtainStyledAttributes.getDimensionPixelSize(color.support.v7.appcompat.R.styleable.ColorCardView_android_minWidth, 0);
        this.mUserSetMinHeight = typedArrayObtainStyledAttributes.getDimensionPixelSize(color.support.v7.appcompat.R.styleable.ColorCardView_android_minHeight, 0);
        typedArrayObtainStyledAttributes.recycle();
        IMPL.initialize(this.mCardViewDelegate, context, colorStateList, dimension, dimension2, f);
    }

    @Override // android.view.View
    public void setMinimumWidth(int i) {
        this.mUserSetMinWidth = i;
        super.setMinimumWidth(i);
    }

    @Override // android.view.View
    public void setMinimumHeight(int i) {
        this.mUserSetMinHeight = i;
        super.setMinimumHeight(i);
    }

    public void setCardBackgroundColor(@ColorInt int i) {
        IMPL.setBackgroundColor(this.mCardViewDelegate, ColorStateList.valueOf(i));
    }

    public void setCardBackgroundColor(@Nullable ColorStateList colorStateList) {
        IMPL.setBackgroundColor(this.mCardViewDelegate, colorStateList);
    }

    public ColorStateList getCardBackgroundColor() {
        return IMPL.getBackgroundColor(this.mCardViewDelegate);
    }

    public int getContentPaddingLeft() {
        return this.mContentPadding.left;
    }

    public int getContentPaddingRight() {
        return this.mContentPadding.right;
    }

    public int getContentPaddingTop() {
        return this.mContentPadding.top;
    }

    public int getContentPaddingBottom() {
        return this.mContentPadding.bottom;
    }

    public void setRadius(float f) {
        IMPL.setRadius(this.mCardViewDelegate, f);
    }

    public float getRadius() {
        return IMPL.getRadius(this.mCardViewDelegate);
    }

    public void setCardElevation(float f) {
        IMPL.setElevation(this.mCardViewDelegate, f);
    }

    public float getCardElevation() {
        return IMPL.getElevation(this.mCardViewDelegate);
    }

    public void setMaxCardElevation(float f) {
        IMPL.setMaxElevation(this.mCardViewDelegate, f);
    }

    public float getMaxCardElevation() {
        return IMPL.getMaxElevation(this.mCardViewDelegate);
    }

    public boolean getPreventCornerOverlap() {
        return this.mPreventCornerOverlap;
    }

    public void setPreventCornerOverlap(boolean z) {
        if (z != this.mPreventCornerOverlap) {
            this.mPreventCornerOverlap = z;
            IMPL.onPreventCornerOverlapChanged(this.mCardViewDelegate);
        }
    }
}
