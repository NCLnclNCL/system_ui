package com.color.support.widget;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.widget.ImageView;
import color.support.v7.appcompat.R;
import com.color.support.util.ColorRoundRectUtil;

/* JADX INFO: loaded from: classes2.dex */
public class ColorRoundImageView extends ImageView {
    private static final int BORDER_CIRCLE_WIDTH = 5;
    private static final int BORDER_WIDTH = 2;
    private static final int CIRCLE = 0;
    private static final int DEFAULT_BORDER_RADIUS = 1;
    private static final int DEFAULT_STROKE_RADIUS = 1;
    public static final int ICON_LARGE = 3;
    public static final int ICON_LARGE_RADIUS = 16;
    public static final int ICON_MEDIUM = 2;
    private static final int ICON_SIZE_TYPE_DEFAULT = 0;
    public static final int ICON_SMALL = 1;
    public static final int ICON_SMALL_RADIUS = 14;
    private static final int ROUND = 1;
    private static final int SHADOW = 2;
    private Bitmap mBitmap;
    private int mBitmapHeight;
    private Paint mBitmapPaint;
    private BitmapShader mBitmapShader;
    private int mBitmapSize;
    private int mBitmapWidth;
    private Paint mBorderPaint;
    private int mBorderRadius;
    private final RectF mBorderRect;
    private Context mContext;
    private Drawable mDefaultDrawable;
    private Drawable mDrawable;
    private boolean mHasBorder;
    private boolean mHasDefaultPic;
    private boolean mIsImageView;
    private Matrix mMatrix;
    private RectF mOutBorderRect;
    private Paint mOutCricle;
    private float mRadius;
    private RectF mRoundRect;
    private float mScale;
    private Bitmap mShadowBitmap;
    private BitmapShader mShadowBitmapShader;
    private int mShadowBorderWidth;
    private Drawable mShadowDrawable;
    private int mShadowDrawableHeight;
    private int mShadowDrawableWidth;
    private final RectF mShadowInsideRect;
    private int mSourceDrawableHeight;
    private int mSourceDrawableWidth;
    private RectF mSourceRect;
    private int mType;
    private int mWidth;

    public ColorRoundImageView(Context context) {
        super(context);
        this.mShadowInsideRect = new RectF();
        this.mBorderRect = new RectF();
        this.mMatrix = new Matrix();
        this.mContext = context;
        this.mBitmapPaint = new Paint();
        this.mBitmapPaint.setAntiAlias(true);
        initBorderPaint();
        this.mOutCricle = new Paint();
        this.mOutCricle.setAntiAlias(true);
        this.mOutCricle.setColor(getResources().getColor(R.color.color_roundimageview_outcircle_color));
        this.mOutCricle.setStrokeWidth(1.0f);
        this.mOutCricle.setStyle(Paint.Style.STROKE);
        this.mType = 0;
        this.mWidth = getResources().getDimensionPixelSize(R.dimen.color_roundimageview_default_radius);
        setupShader(getDrawable());
    }

    private void initBorderPaint() {
        this.mBorderPaint = new Paint();
        this.mBorderPaint.setStrokeWidth(2.0f);
        this.mBorderPaint.setStyle(Paint.Style.STROKE);
        this.mBorderPaint.setAntiAlias(true);
        this.mBorderPaint.setColor(getResources().getColor(R.color.color_border));
    }

    public ColorRoundImageView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mShadowInsideRect = new RectF();
        this.mBorderRect = new RectF();
        this.mMatrix = new Matrix();
        this.mContext = context;
        this.mBitmapPaint = new Paint();
        this.mBitmapPaint.setAntiAlias(true);
        this.mBitmapPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_OVER));
        initBorderPaint();
        this.mOutCricle = new Paint();
        this.mOutCricle.setAntiAlias(true);
        this.mOutCricle.setStrokeWidth(2.0f);
        this.mOutCricle.setStyle(Paint.Style.STROKE);
        this.mShadowDrawable = context.getResources().getDrawable(R.drawable.color_round_image_view_shadow);
        this.mShadowDrawableWidth = this.mShadowDrawable.getIntrinsicWidth();
        this.mShadowDrawableHeight = this.mShadowDrawable.getIntrinsicHeight();
        this.mSourceDrawableWidth = (int) context.getResources().getDimension(R.dimen.color_roundimageView_src_width);
        this.mSourceDrawableHeight = this.mSourceDrawableWidth;
        this.mOutCricle.setColor(getResources().getColor(R.color.color_roundimageview_outcircle_color));
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.ColorRoundImageView);
        this.mBorderRadius = typedArrayObtainStyledAttributes.getDimensionPixelSize(R.styleable.ColorRoundImageView_colorBorderRadius, (int) TypedValue.applyDimension(1, 1.0f, getResources().getDisplayMetrics()));
        this.mType = typedArrayObtainStyledAttributes.getInt(R.styleable.ColorRoundImageView_colorType, 0);
        this.mHasBorder = typedArrayObtainStyledAttributes.getBoolean(R.styleable.ColorRoundImageView_colorHasBorder, false);
        this.mHasDefaultPic = typedArrayObtainStyledAttributes.getBoolean(R.styleable.ColorRoundImageView_colorHasDefaultPic, true);
        initShadow();
        setupShader(getDrawable());
        typedArrayObtainStyledAttributes.recycle();
    }

    public ColorRoundImageView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mShadowInsideRect = new RectF();
        this.mBorderRect = new RectF();
        initShadow();
    }

    public void initShadow() {
        this.mBorderRect.set(0.0f, 0.0f, this.mShadowDrawableWidth, this.mShadowDrawableHeight);
        this.mShadowBorderWidth = this.mShadowDrawableWidth - this.mSourceDrawableWidth;
        this.mShadowInsideRect.set(this.mBorderRect);
        RectF rectF = this.mShadowInsideRect;
        int i = this.mShadowBorderWidth;
        rectF.inset(i / 2, i / 2);
    }

    public void setHasBorder(boolean z) {
        this.mHasBorder = z;
    }

    public void setHasDefaultPic(boolean z) {
        this.mHasDefaultPic = z;
    }

    public void setBorderRectRadius(int i) {
        this.mBorderRadius = i;
        invalidate();
    }

    @Override // android.widget.ImageView, android.view.View
    protected void onDraw(Canvas canvas) {
        this.mScale = 1.0f;
        Bitmap bitmap = this.mBitmap;
        if (bitmap != null) {
            int i = this.mType;
            if (i == 0) {
                this.mBitmapSize = Math.min(bitmap.getWidth(), this.mBitmap.getHeight());
                this.mScale = (this.mWidth * 1.0f) / this.mBitmapSize;
            } else if (i == 1) {
                this.mScale = Math.max((getWidth() * 1.0f) / this.mBitmap.getWidth(), (getHeight() * 1.0f) / this.mBitmap.getHeight());
            } else if (i == 2) {
                this.mScale = Math.max((getWidth() * 1.0f) / this.mShadowDrawableWidth, (getHeight() * 1.0f) / this.mShadowDrawableHeight);
                this.mMatrix.reset();
                Matrix matrix = this.mMatrix;
                float f = this.mScale;
                matrix.setScale(f, f);
                this.mShadowBitmapShader.setLocalMatrix(this.mMatrix);
                this.mBitmapPaint.setShader(this.mShadowBitmapShader);
                canvas.drawRect(this.mRoundRect, this.mBitmapPaint);
                return;
            }
            Matrix matrix2 = this.mMatrix;
            float f2 = this.mScale;
            matrix2.setScale(f2, f2);
            BitmapShader bitmapShader = this.mBitmapShader;
            if (bitmapShader != null) {
                bitmapShader.setLocalMatrix(this.mMatrix);
                this.mBitmapPaint.setShader(this.mBitmapShader);
            }
        }
        int i2 = this.mType;
        if (i2 == 0) {
            if (this.mHasBorder) {
                float f3 = this.mRadius;
                canvas.drawCircle(f3, f3, f3, this.mBitmapPaint);
                float f4 = this.mRadius;
                canvas.drawCircle(f4, f4, f4 - 0.5f, this.mOutCricle);
                return;
            }
            float f5 = this.mRadius;
            canvas.drawCircle(f5, f5, f5, this.mBitmapPaint);
            return;
        }
        if (i2 == 1) {
            if (this.mRoundRect == null) {
                this.mRoundRect = new RectF(0.0f, 0.0f, getWidth(), getHeight());
            }
            if (this.mOutBorderRect == null) {
                this.mOutBorderRect = new RectF(1.0f, 1.0f, getWidth() - 1.0f, getHeight() - 1.0f);
            }
            if (this.mHasBorder) {
                canvas.drawPath(ColorRoundRectUtil.getInstance().getPath(this.mRoundRect, this.mBorderRadius), this.mBitmapPaint);
                canvas.drawPath(ColorRoundRectUtil.getInstance().getPath(this.mRoundRect, this.mBorderRadius), this.mBitmapPaint);
                canvas.drawPath(ColorRoundRectUtil.getInstance().getPath(this.mOutBorderRect, this.mBorderRadius - 1.0f), this.mOutCricle);
                return;
            }
            canvas.drawPath(ColorRoundRectUtil.getInstance().getPath(this.mRoundRect, this.mBorderRadius), this.mBitmapPaint);
        }
    }

    public Bitmap createBitmapWithShadow() {
        updateShaderMatrix();
        this.mShadowBitmapShader = new BitmapShader(this.mBitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        this.mShadowBitmapShader.setLocalMatrix(this.mMatrix);
        this.mBitmapPaint.setShader(this.mShadowBitmapShader);
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(this.mShadowDrawableWidth, this.mShadowDrawableHeight, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmapCreateBitmap);
        this.mBorderRadius = this.mSourceDrawableWidth / 2;
        canvas.drawPath(ColorRoundRectUtil.getInstance().getPath(this.mShadowInsideRect, this.mBorderRadius), this.mBitmapPaint);
        this.mShadowDrawable.setBounds(0, 0, this.mShadowDrawableWidth, this.mShadowDrawableHeight);
        this.mShadowDrawable.draw(canvas);
        return bitmapCreateBitmap;
    }

    private void updateShaderMatrix() {
        this.mMatrix.reset();
        float f = (float) ((((double) this.mSourceDrawableWidth) * 1.0d) / ((double) this.mBitmapWidth));
        float f2 = (float) ((((double) this.mSourceDrawableHeight) * 1.0d) / ((double) this.mBitmapHeight));
        if (f <= 1.0f) {
            f = 1.0f;
        }
        if (f2 <= 1.0f) {
            f2 = 1.0f;
        }
        float fMax = Math.max(f, f2);
        float f3 = (this.mSourceDrawableWidth - (this.mBitmapWidth * fMax)) * 0.5f;
        float f4 = (this.mSourceDrawableHeight - (this.mBitmapHeight * fMax)) * 0.5f;
        this.mMatrix.setScale(fMax, fMax);
        Matrix matrix = this.mMatrix;
        int i = this.mShadowBorderWidth;
        matrix.postTranslate(((int) (f3 + 0.5f)) + (i / 2), ((int) (f4 + 0.5f)) + (i / 2));
    }

    @Override // android.view.View
    protected void onSizeChanged(int i, int i2, int i3, int i4) {
        super.onSizeChanged(i, i2, i3, i4);
        int i5 = this.mType;
        if (i5 == 1 || i5 == 2) {
            this.mRoundRect = new RectF(0.0f, 0.0f, getWidth(), getHeight());
            this.mOutBorderRect = new RectF(1.0f, 1.0f, getWidth() - 1.0f, getHeight() - 1.0f);
        }
    }

    @Override // android.widget.ImageView, android.view.View
    protected void onMeasure(int i, int i2) {
        super.onMeasure(i, i2);
        if (this.mType == 0) {
            int iMin = Math.min(getMeasuredHeight(), getMeasuredWidth());
            if (iMin == 0) {
                iMin = this.mWidth;
            }
            this.mWidth = iMin;
            int i3 = this.mWidth;
            this.mRadius = i3 / 2.0f;
            setMeasuredDimension(i3, i3);
        }
    }

    @Override // android.widget.ImageView
    public void setImageDrawable(Drawable drawable) {
        super.setImageDrawable(drawable);
        setupShader(drawable);
    }

    @Override // android.widget.ImageView
    public void setImageResource(int i) {
        super.setImageResource(i);
        setupShader(this.mContext.getResources().getDrawable(i));
    }

    private void setupShader(Drawable drawable) {
        this.mDrawable = getDrawable();
        Drawable drawable2 = this.mDrawable;
        if (drawable2 == null || drawable == null) {
            if (this.mDefaultDrawable != null || !this.mHasDefaultPic) {
                return;
            }
            this.mDrawable = getResources().getDrawable(R.drawable.color_ic_contact_picture);
            this.mDefaultDrawable = getResources().getDrawable(R.drawable.color_ic_contact_picture);
        } else if (drawable2 != drawable) {
            this.mDrawable = drawable;
        }
        this.mBitmapWidth = this.mDrawable.getIntrinsicWidth();
        this.mBitmapHeight = this.mDrawable.getIntrinsicHeight();
        this.mBitmap = drawableToBitmap(this.mDrawable);
        if (this.mType == 2) {
            this.mShadowBitmap = createBitmapWithShadow();
            this.mShadowBitmapShader = new BitmapShader(this.mShadowBitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        }
        Bitmap bitmap = this.mBitmap;
        if (bitmap != null) {
            this.mBitmapShader = new BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        }
    }

    private Bitmap drawableToBitmap(Drawable drawable) {
        if (drawable instanceof BitmapDrawable) {
            return ((BitmapDrawable) drawable).getBitmap();
        }
        int intrinsicHeight = drawable.getIntrinsicHeight();
        int intrinsicWidth = drawable.getIntrinsicWidth();
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(intrinsicWidth, intrinsicHeight, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmapCreateBitmap);
        drawable.setBounds(0, 0, intrinsicWidth, intrinsicHeight);
        drawable.draw(canvas);
        return bitmapCreateBitmap;
    }

    public void setType(int i) {
        if (this.mType != i) {
            this.mType = i;
            invalidate();
        }
    }
}
