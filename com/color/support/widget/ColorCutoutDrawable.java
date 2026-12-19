package com.color.support.widget;

import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.animation.Interpolator;
import androidx.core.view.GravityCompat;
import com.color.support.util.ColorChangeTextUtil;
import com.coloros.systemui.aod.aodclock.constant.AodConstants;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class ColorCutoutDrawable extends GradientDrawable {
    private final RectF cutoutBounds;
    private final Paint cutoutPaint = new Paint(1);
    private int savedLayer;

    public ColorCutoutDrawable() {
        setPaintStyles();
        this.cutoutBounds = new RectF();
    }

    private void setPaintStyles() {
        this.cutoutPaint.setStyle(Paint.Style.FILL_AND_STROKE);
        this.cutoutPaint.setColor(-1);
        this.cutoutPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_OUT));
    }

    public boolean hasCutout() {
        return !this.cutoutBounds.isEmpty();
    }

    public RectF getCutout() {
        return this.cutoutBounds;
    }

    public void setCutout(float f, float f2, float f3, float f4) {
        if (f == this.cutoutBounds.left && f2 == this.cutoutBounds.top && f3 == this.cutoutBounds.right && f4 == this.cutoutBounds.bottom) {
            return;
        }
        this.cutoutBounds.set(f, f2, f3, f4);
        invalidateSelf();
    }

    public void setCutout(RectF rectF) {
        setCutout(rectF.left, rectF.top, rectF.right, rectF.bottom);
    }

    public void removeCutout() {
        setCutout(0.0f, 0.0f, 0.0f, 0.0f);
    }

    @Override // android.graphics.drawable.GradientDrawable, android.graphics.drawable.Drawable
    public void draw(Canvas canvas) {
        preDraw(canvas);
        super.draw(canvas);
        canvas.drawRect(this.cutoutBounds, this.cutoutPaint);
        postDraw(canvas);
    }

    private void preDraw(Canvas canvas) {
        Drawable.Callback callback = getCallback();
        if (useHardwareLayer(callback)) {
            ((View) callback).setLayerType(2, null);
        } else {
            saveCanvasLayer(canvas);
        }
    }

    private void saveCanvasLayer(Canvas canvas) {
        if (Build.VERSION.SDK_INT >= 21) {
            this.savedLayer = canvas.saveLayer(0.0f, 0.0f, canvas.getWidth(), canvas.getHeight(), null);
        } else {
            this.savedLayer = canvas.saveLayer(0.0f, 0.0f, canvas.getWidth(), canvas.getHeight(), null, 31);
        }
    }

    private void postDraw(Canvas canvas) {
        if (useHardwareLayer(getCallback())) {
            return;
        }
        canvas.restoreToCount(this.savedLayer);
    }

    private boolean useHardwareLayer(Drawable.Callback callback) {
        return callback instanceof View;
    }

    public static final class ColorCollapseTextHelper {
        private static final boolean DEBUG_DRAW = false;
        private static final Paint DEBUG_DRAW_PAINT;
        private static final float SCALE_MY = 1.3f;
        private static final String TAG = "ColorCollapseTextHelper";
        private static final boolean USE_SCALING_TEXTURE;
        private boolean mBoundsChanged;
        private float mCollapsedDrawX;
        private float mCollapsedDrawY;
        private ColorStateList mCollapsedTextColor;
        private float mCurrentDrawX;
        private float mCurrentDrawY;
        private float mCurrentTextSize;
        private boolean mDrawTitle;
        private float mExpandedDrawX;
        private float mExpandedDrawY;
        private float mExpandedFraction;
        private ColorStateList mExpandedTextColor;
        private Bitmap mExpandedTitleTexture;
        private boolean mIsRtl;
        private Interpolator mPositionInterpolator;
        private float mScale;
        private int[] mState;
        private CharSequence mText;
        private Interpolator mTextSizeInterpolator;
        private CharSequence mTextToDraw;
        private float mTextureAscent;
        private float mTextureDescent;
        private Paint mTexturePaint;
        private boolean mUseTexture;
        private final View mView;
        private int mExpandedTextGravity = 16;
        private int mCollapsedTextGravity = 16;
        private float mExpandedTextSize = 30.0f;
        private float mCollapsedTextSize = 30.0f;
        private final TextPaint mTextPaint = new TextPaint(AodConstants.QQ_INCALL_ID_HANGUP_ID);
        private final TextPaint mTmpPaint = new TextPaint(this.mTextPaint);
        private final Rect mCollapsedBounds = new Rect();
        private final Rect mExpandedBounds = new Rect();
        private final RectF mCurrentBounds = new RectF();

        private float constrain(float f, float f2, float f3) {
            if (f < f2) {
                return f2;
            }
            return f > f3 ? f3 : f;
        }

        private int constrain(int i, int i2, int i3) {
            if (i < i2) {
                return i2;
            }
            return i > i3 ? i3 : i;
        }

        private static float lerp(float f, float f2, float f3) {
            return f + (f3 * (f2 - f));
        }

        static {
            USE_SCALING_TEXTURE = Build.VERSION.SDK_INT < 18;
            DEBUG_DRAW_PAINT = null;
            Paint paint = DEBUG_DRAW_PAINT;
            if (paint != null) {
                paint.setAntiAlias(true);
                DEBUG_DRAW_PAINT.setColor(-65281);
            }
        }

        public ColorCollapseTextHelper(View view) {
            this.mView = view;
        }

        public void setTextSizeInterpolator(Interpolator interpolator) {
            this.mTextSizeInterpolator = interpolator;
            recalculate();
        }

        public void setPositionInterpolator(Interpolator interpolator) {
            this.mPositionInterpolator = interpolator;
            recalculate();
        }

        public void setExpandedTextSize(float f) {
            if (this.mExpandedTextSize != f) {
                this.mExpandedTextSize = f;
                recalculate();
            }
        }

        public void setCollapsedTextSize(float f) {
            if (this.mCollapsedTextSize != f) {
                this.mCollapsedTextSize = f;
                recalculate();
            }
        }

        public void setCollapsedTextColor(ColorStateList colorStateList) {
            if (this.mCollapsedTextColor != colorStateList) {
                this.mCollapsedTextColor = colorStateList;
                recalculate();
            }
        }

        public void setExpandedTextColor(ColorStateList colorStateList) {
            if (this.mExpandedTextColor != colorStateList) {
                this.mExpandedTextColor = colorStateList;
                recalculate();
            }
        }

        public Rect getExpandedBounds() {
            return this.mExpandedBounds;
        }

        public void setExpandedBounds(int i, int i2, int i3, int i4) {
            if (rectEquals(this.mExpandedBounds, i, i2, i3, i4)) {
                return;
            }
            this.mExpandedBounds.set(i, i2, i3, i4);
            this.mBoundsChanged = true;
            onBoundsChanged();
            Log.d(TAG, "setExpandedBounds: " + this.mExpandedBounds);
        }

        public Rect getCollapsedBounds() {
            return this.mCollapsedBounds;
        }

        public void setCollapsedBounds(int i, int i2, int i3, int i4) {
            if (rectEquals(this.mCollapsedBounds, i, i2, i3, i4)) {
                return;
            }
            this.mCollapsedBounds.set(i, i2, i3, i4);
            this.mBoundsChanged = true;
            onBoundsChanged();
            Log.d(TAG, "setCollapsedBounds: " + this.mCollapsedBounds);
        }

        public float calculateCollapsedTextWidth() {
            if (this.mText == null) {
                return 0.0f;
            }
            getTextPaintCollapsed(this.mTmpPaint);
            TextPaint textPaint = this.mTmpPaint;
            CharSequence charSequence = this.mText;
            return textPaint.measureText(charSequence, 0, charSequence.length());
        }

        public float getCollapsedTextHeight() {
            getTextPaintCollapsed(this.mTmpPaint);
            if (Locale.getDefault().getLanguage().equals("my")) {
                return (-this.mTmpPaint.ascent()) * 1.3f;
            }
            return -this.mTmpPaint.ascent();
        }

        public float getHintHeight() {
            getTextPaintCollapsed(this.mTmpPaint);
            float fDescent = this.mTmpPaint.descent() - this.mTmpPaint.ascent();
            return Locale.getDefault().getLanguage().equals("my") ? fDescent * 1.3f : fDescent;
        }

        public void getCollapsedTextActualBounds(RectF rectF) {
            float fCalculateCollapsedTextWidth;
            boolean zCalculateIsRtl = calculateIsRtl(this.mText);
            if (!zCalculateIsRtl) {
                fCalculateCollapsedTextWidth = this.mCollapsedBounds.left;
            } else {
                fCalculateCollapsedTextWidth = this.mCollapsedBounds.right - calculateCollapsedTextWidth();
            }
            rectF.left = fCalculateCollapsedTextWidth;
            rectF.top = this.mCollapsedBounds.top;
            rectF.right = !zCalculateIsRtl ? rectF.left + calculateCollapsedTextWidth() : this.mCollapsedBounds.right;
            rectF.bottom = this.mCollapsedBounds.top + getCollapsedTextHeight();
        }

        private void getTextPaintCollapsed(TextPaint textPaint) {
            textPaint.setTextSize(this.mCollapsedTextSize);
        }

        private void onBoundsChanged() {
            this.mDrawTitle = this.mCollapsedBounds.width() > 0 && this.mCollapsedBounds.height() > 0 && this.mExpandedBounds.width() > 0 && this.mExpandedBounds.height() > 0;
        }

        public int getExpandedTextGravity() {
            return this.mExpandedTextGravity;
        }

        public void setExpandedTextGravity(int i) {
            if (this.mExpandedTextGravity != i) {
                this.mExpandedTextGravity = i;
                recalculate();
            }
        }

        public int getCollapsedTextGravity() {
            return this.mCollapsedTextGravity;
        }

        public void setCollapsedTextGravity(int i) {
            if (this.mCollapsedTextGravity != i) {
                this.mCollapsedTextGravity = i;
                recalculate();
            }
        }

        public void setCollapsedTextAppearance(int i, ColorStateList colorStateList) {
            this.mCollapsedTextColor = colorStateList;
            this.mCollapsedTextSize = i;
            recalculate();
        }

        public void setTypefaces(Typeface typeface) {
            ColorChangeTextUtil.adaptBoldAndMediumFont((Paint) this.mTextPaint, true);
            ColorChangeTextUtil.adaptBoldAndMediumFont((Paint) this.mTmpPaint, true);
            recalculate();
        }

        public float getExpandedFraction() {
            return this.mExpandedFraction;
        }

        public void setExpansionFraction(float f) {
            float fConstrain = constrain(f, 0.0f, 1.0f);
            if (fConstrain != this.mExpandedFraction) {
                this.mExpandedFraction = fConstrain;
                calculateCurrentOffsets();
            }
        }

        public final boolean setState(int[] iArr) {
            this.mState = iArr;
            if (!isStateful()) {
                return false;
            }
            recalculate();
            return true;
        }

        final boolean isStateful() {
            ColorStateList colorStateList;
            ColorStateList colorStateList2 = this.mCollapsedTextColor;
            return (colorStateList2 != null && colorStateList2.isStateful()) || ((colorStateList = this.mExpandedTextColor) != null && colorStateList.isStateful());
        }

        public float getExpansionFraction() {
            return this.mExpandedFraction;
        }

        float getCollapsedTextSize() {
            return this.mCollapsedTextSize;
        }

        float getExpandedTextSize() {
            return this.mExpandedTextSize;
        }

        private void calculateCurrentOffsets() {
            calculateOffsets(this.mExpandedFraction);
        }

        private void calculateOffsets(float f) {
            interpolateBounds(f);
            this.mCurrentDrawX = lerp(this.mExpandedDrawX, this.mCollapsedDrawX, f, this.mPositionInterpolator);
            this.mCurrentDrawY = lerp(this.mExpandedDrawY, this.mCollapsedDrawY, f, this.mPositionInterpolator);
            setInterpolatedTextSize(lerp(this.mExpandedTextSize, this.mCollapsedTextSize, f, this.mTextSizeInterpolator));
            if (this.mCollapsedTextColor != this.mExpandedTextColor) {
                this.mTextPaint.setColor(blendColors(getCurrentExpandedTextColor(), getCurrentCollapsedTextColor(), f));
            } else {
                this.mTextPaint.setColor(getCurrentCollapsedTextColor());
            }
            this.mView.postInvalidate();
        }

        private int getCurrentExpandedTextColor() {
            int[] iArr = this.mState;
            if (iArr != null) {
                return this.mExpandedTextColor.getColorForState(iArr, 0);
            }
            return this.mExpandedTextColor.getDefaultColor();
        }

        public int getCurrentCollapsedTextColor() {
            int[] iArr = this.mState;
            if (iArr != null) {
                return this.mCollapsedTextColor.getColorForState(iArr, 0);
            }
            return this.mCollapsedTextColor.getDefaultColor();
        }

        private void calculateBaseOffsets() {
            float f = this.mCurrentTextSize;
            calculateUsingTextSize(this.mCollapsedTextSize);
            CharSequence charSequence = this.mTextToDraw;
            float fMeasureText = charSequence != null ? this.mTextPaint.measureText(charSequence, 0, charSequence.length()) : 0.0f;
            int absoluteGravity = GravityCompat.getAbsoluteGravity(this.mCollapsedTextGravity, this.mIsRtl ? 1 : 0);
            int i = absoluteGravity & 112;
            if (i != 48) {
                if (i == 80) {
                    this.mCollapsedDrawY = this.mCollapsedBounds.bottom;
                } else {
                    this.mCollapsedDrawY = this.mCollapsedBounds.centerY() + (((this.mTextPaint.descent() - this.mTextPaint.ascent()) / 2.0f) - this.mTextPaint.descent());
                }
            } else if (Locale.getDefault().getLanguage().equals("my")) {
                this.mCollapsedDrawY = this.mCollapsedBounds.top - (this.mTextPaint.ascent() * 1.3f);
            } else {
                this.mCollapsedDrawY = this.mCollapsedBounds.top - this.mTextPaint.ascent();
            }
            int i2 = absoluteGravity & GravityCompat.RELATIVE_HORIZONTAL_GRAVITY_MASK;
            if (i2 == 1) {
                this.mCollapsedDrawX = this.mCollapsedBounds.centerX() - (fMeasureText / 2.0f);
            } else if (i2 == 5) {
                this.mCollapsedDrawX = this.mCollapsedBounds.right - fMeasureText;
            } else {
                this.mCollapsedDrawX = this.mCollapsedBounds.left;
            }
            calculateUsingTextSize(this.mExpandedTextSize);
            CharSequence charSequence2 = this.mTextToDraw;
            float fMeasureText2 = charSequence2 != null ? this.mTextPaint.measureText(charSequence2, 0, charSequence2.length()) : 0.0f;
            int absoluteGravity2 = GravityCompat.getAbsoluteGravity(this.mExpandedTextGravity, this.mIsRtl ? 1 : 0);
            int i3 = absoluteGravity2 & 112;
            if (i3 == 48) {
                this.mExpandedDrawY = this.mExpandedBounds.top - this.mTextPaint.ascent();
            } else if (i3 == 80) {
                this.mExpandedDrawY = this.mExpandedBounds.bottom;
            } else {
                this.mExpandedDrawY = this.mExpandedBounds.centerY() + (((this.mTextPaint.descent() - this.mTextPaint.ascent()) / 2.0f) - this.mTextPaint.descent());
            }
            int i4 = absoluteGravity2 & GravityCompat.RELATIVE_HORIZONTAL_GRAVITY_MASK;
            if (i4 == 1) {
                this.mExpandedDrawX = this.mExpandedBounds.centerX() - (fMeasureText2 / 2.0f);
            } else if (i4 == 5) {
                this.mExpandedDrawX = this.mExpandedBounds.right - fMeasureText2;
            } else {
                this.mExpandedDrawX = this.mExpandedBounds.left;
            }
            clearTexture();
            setInterpolatedTextSize(f);
        }

        private void interpolateBounds(float f) {
            this.mCurrentBounds.left = lerp(this.mExpandedBounds.left, this.mCollapsedBounds.left, f, this.mPositionInterpolator);
            this.mCurrentBounds.top = lerp(this.mExpandedDrawY, this.mCollapsedDrawY, f, this.mPositionInterpolator);
            this.mCurrentBounds.right = lerp(this.mExpandedBounds.right, this.mCollapsedBounds.right, f, this.mPositionInterpolator);
            this.mCurrentBounds.bottom = lerp(this.mExpandedBounds.bottom, this.mCollapsedBounds.bottom, f, this.mPositionInterpolator);
        }

        public void draw(Canvas canvas) {
            float fAscent;
            int iSave = canvas.save();
            if (this.mTextToDraw != null && this.mDrawTitle) {
                float f = this.mCurrentDrawX;
                float f2 = this.mCurrentDrawY;
                boolean z = this.mUseTexture && this.mExpandedTitleTexture != null;
                if (z) {
                    fAscent = this.mTextureAscent * this.mScale;
                    float f3 = this.mTextureDescent;
                } else {
                    fAscent = this.mTextPaint.ascent() * this.mScale;
                    this.mTextPaint.descent();
                    float f4 = this.mScale;
                }
                if (z) {
                    f2 += fAscent;
                }
                float f5 = f2;
                float f6 = this.mScale;
                if (f6 != 1.0f) {
                    canvas.scale(f6, f6, f, f5);
                }
                if (z) {
                    canvas.drawBitmap(this.mExpandedTitleTexture, f, f5, this.mTexturePaint);
                } else {
                    CharSequence charSequence = this.mTextToDraw;
                    canvas.drawText(charSequence, 0, charSequence.length(), f, f5, this.mTextPaint);
                }
            }
            canvas.restoreToCount(iSave);
        }

        private boolean calculateIsRtl(CharSequence charSequence) {
            return isRtlMode();
        }

        private void setInterpolatedTextSize(float f) {
            calculateUsingTextSize(f);
            this.mUseTexture = USE_SCALING_TEXTURE && this.mScale != 1.0f;
            if (this.mUseTexture) {
                ensureExpandedTexture();
            }
            this.mView.postInvalidate();
        }

        private void calculateUsingTextSize(float f) {
            float f2;
            boolean z;
            if (this.mText == null) {
                return;
            }
            float fWidth = this.mCollapsedBounds.width();
            float fWidth2 = this.mExpandedBounds.width();
            if (isClose(f, this.mCollapsedTextSize)) {
                float f3 = this.mCollapsedTextSize;
                this.mScale = 1.0f;
                f2 = f3;
            } else {
                f2 = this.mExpandedTextSize;
                if (isClose(f, f2)) {
                    this.mScale = 1.0f;
                } else {
                    this.mScale = f / this.mExpandedTextSize;
                }
                float f4 = this.mCollapsedTextSize / this.mExpandedTextSize;
                fWidth = fWidth2 * f4 > fWidth ? Math.min(fWidth / f4, fWidth2) : fWidth2;
            }
            if (fWidth > 0.0f) {
                z = this.mCurrentTextSize != f2 || this.mBoundsChanged;
                this.mCurrentTextSize = f2;
                this.mBoundsChanged = false;
            } else {
                z = false;
            }
            if (this.mTextToDraw == null || z) {
                this.mTextPaint.setTextSize(this.mCurrentTextSize);
                this.mTextPaint.setLinearText(this.mScale != 1.0f);
                CharSequence charSequenceEllipsize = TextUtils.ellipsize(this.mText, this.mTextPaint, fWidth, TextUtils.TruncateAt.END);
                if (!TextUtils.equals(charSequenceEllipsize, this.mTextToDraw)) {
                    this.mTextToDraw = charSequenceEllipsize;
                }
            }
            this.mIsRtl = isRtlMode();
        }

        private void ensureExpandedTexture() {
            if (this.mExpandedTitleTexture != null || this.mExpandedBounds.isEmpty() || TextUtils.isEmpty(this.mTextToDraw)) {
                return;
            }
            calculateOffsets(0.0f);
            this.mTextureAscent = this.mTextPaint.ascent();
            this.mTextureDescent = this.mTextPaint.descent();
            TextPaint textPaint = this.mTextPaint;
            CharSequence charSequence = this.mTextToDraw;
            int iRound = Math.round(textPaint.measureText(charSequence, 0, charSequence.length()));
            int iRound2 = Math.round(this.mTextureDescent - this.mTextureAscent);
            if (iRound <= 0 || iRound2 <= 0) {
                return;
            }
            this.mExpandedTitleTexture = Bitmap.createBitmap(iRound, iRound2, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(this.mExpandedTitleTexture);
            CharSequence charSequence2 = this.mTextToDraw;
            canvas.drawText(charSequence2, 0, charSequence2.length(), 0.0f, iRound2 - this.mTextPaint.descent(), this.mTextPaint);
            if (this.mTexturePaint == null) {
                this.mTexturePaint = new Paint(3);
            }
        }

        public void recalculate() {
            if (this.mView.getHeight() <= 0 || this.mView.getWidth() <= 0) {
                return;
            }
            calculateBaseOffsets();
            calculateCurrentOffsets();
        }

        public void setText(CharSequence charSequence) {
            if (charSequence == null || !charSequence.equals(this.mText)) {
                this.mText = charSequence;
                this.mTextToDraw = null;
                clearTexture();
                recalculate();
            }
        }

        CharSequence getText() {
            return this.mText;
        }

        private void clearTexture() {
            Bitmap bitmap = this.mExpandedTitleTexture;
            if (bitmap != null) {
                bitmap.recycle();
                this.mExpandedTitleTexture = null;
            }
        }

        private static boolean isClose(float f, float f2) {
            return Math.abs(f - f2) < 0.001f;
        }

        ColorStateList getExpandedTextColor() {
            return this.mExpandedTextColor;
        }

        public ColorStateList getCollapsedTextColor() {
            return this.mCollapsedTextColor;
        }

        private static int blendColors(int i, int i2, float f) {
            float f2 = 1.0f - f;
            return Color.argb((int) ((Color.alpha(i) * f2) + (Color.alpha(i2) * f)), (int) ((Color.red(i) * f2) + (Color.red(i2) * f)), (int) ((Color.green(i) * f2) + (Color.green(i2) * f)), (int) ((Color.blue(i) * f2) + (Color.blue(i2) * f)));
        }

        private static float lerp(float f, float f2, float f3, Interpolator interpolator) {
            if (interpolator != null) {
                f3 = interpolator.getInterpolation(f3);
            }
            return lerp(f, f2, f3);
        }

        private static boolean rectEquals(Rect rect, int i, int i2, int i3, int i4) {
            return rect.left == i && rect.top == i2 && rect.right == i3 && rect.bottom == i4;
        }

        private boolean isRtlMode() {
            return Build.VERSION.SDK_INT > 16 && this.mView.getLayoutDirection() == 1;
        }
    }
}
