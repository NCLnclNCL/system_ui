package color.support.design.widget.blur;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;
import color.support.v7.appcompat.R;
import com.color.support.util.ColorOSVersionUtil;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class ColorBlurringView extends View {
    public static final int CONSTANT_NUM_0 = 0;
    public static final float CONSTANT_NUM_1 = 1.0f;
    public static final String TAG = "ColorBlurringView";
    private int SATURATION;
    private BlurInfo blurInfo;
    private int mAlgorithmType;
    private Bitmap mBitmapToBlur;
    private ColorBlurEngine mBlur;
    private int mBlurRegionHeight;
    private View mBlurredView;
    private int mBlurredViewHeight;
    private int mBlurredViewWidth;
    private Canvas mBlurringCanvas;
    private ColorBlurConfig mColorBlurConfig;
    private boolean mEnable;
    private boolean mHasFeature;
    private List<ColorBlurObserver> mObserverList;
    final ViewTreeObserver.OnPreDrawListener preDrawListener;

    public ColorBlurringView(Context context) {
        this(context, null);
    }

    public ColorBlurringView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public ColorBlurringView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mAlgorithmType = 1;
        this.mBlurRegionHeight = 400;
        this.mObserverList = new ArrayList();
        this.blurInfo = new BlurInfo();
        this.SATURATION = 4;
        this.preDrawListener = new ViewTreeObserver.OnPreDrawListener() { // from class: color.support.design.widget.blur.ColorBlurringView.1
            @Override // android.view.ViewTreeObserver.OnPreDrawListener
            public boolean onPreDraw() {
                if (ColorBlurringView.this.isDirty() || !ColorBlurringView.this.mBlurredView.isDirty() || !ColorBlurringView.this.isShown()) {
                    return true;
                }
                ColorBlurringView.this.invalidate();
                return true;
            }
        };
        TypedArray typedArrayObtainStyledAttributes = getContext().obtainStyledAttributes(attributeSet, R.styleable.ColorBlurringView);
        typedArrayObtainStyledAttributes.getInt(R.styleable.ColorBlurringView_overlayColor, 0);
        int i2 = typedArrayObtainStyledAttributes.getInt(R.styleable.ColorBlurringView_color_blur_radius, 10);
        int i3 = typedArrayObtainStyledAttributes.getInt(R.styleable.ColorBlurringView_downScaleFactor, 10);
        typedArrayObtainStyledAttributes.recycle();
        this.mColorBlurConfig = new ColorBlurConfig.Builder().radius(i2).downScaleFactor(i3).overlayColor(getResources().getColor(R.color.blur_cover_color)).colorSaturation(this.SATURATION).build();
        this.mHasFeature = context.getPackageManager().hasSystemFeature("oppo.common.performance.animator.support");
    }

    public void setColorBlurConfig(ColorBlurConfig colorBlurConfig) {
        this.mColorBlurConfig = colorBlurConfig;
        this.mBlur = new ColorBlur(getContext(), colorBlurConfig);
    }

    public void setBlurRegionHeight(int i) {
        this.mBlurRegionHeight = i;
    }

    @Override // android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (this.mColorBlurConfig == null) {
            Log.i(TAG, "onAttachedToWindow: mColorBlurConfig == null");
        }
        this.mBlur = new ColorBlur(getContext(), this.mColorBlurConfig);
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        View view = this.mBlurredView;
        if (view != null && view.getViewTreeObserver().isAlive()) {
            this.mBlurredView.getViewTreeObserver().removeOnPreDrawListener(this.preDrawListener);
        }
        this.mBlur.destroy();
    }

    public void setBlurEnable(boolean z) {
        this.mEnable = z;
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        Bitmap bitmapHandleImageEffect;
        if (this.mEnable) {
            if (ColorOSVersionUtil.getColorOSVersionCode() < 11 || Build.VERSION.SDK_INT < 26 || this.mHasFeature) {
                canvas.drawColor(getResources().getColor(R.color.color_appbar_default_bg));
                return;
            }
            if (this.mBlurredView == null || !prepare()) {
                return;
            }
            if (this.mBitmapToBlur.isRecycled() || this.mBlurringCanvas == null) {
                StringBuilder sb = new StringBuilder();
                sb.append("mBitmapToBlur.isRecycled()== ");
                sb.append(this.mBitmapToBlur.isRecycled());
                sb.append("mBlurringCanva==null ");
                sb.append(this.mBlurringCanvas == null);
                Log.e(TAG, sb.toString());
                return;
            }
            if (this.mBlurredView.getBackground() != null && (this.mBlurredView.getBackground() instanceof ColorDrawable)) {
                this.mBitmapToBlur.eraseColor(((ColorDrawable) this.mBlurredView.getBackground()).getColor());
            } else {
                this.mBitmapToBlur.eraseColor(-1);
            }
            this.mBlurringCanvas.save();
            this.mBlurringCanvas.translate(-this.mBlurredView.getScrollX(), -(this.mBlurredView.getScrollY() + this.mBlurredView.getTranslationX()));
            this.mBlurredView.draw(this.mBlurringCanvas);
            this.mBlurringCanvas.restore();
            Bitmap bitmapExecute = this.mBlur.execute(this.mBitmapToBlur, true, this.mAlgorithmType);
            if (bitmapExecute == null || bitmapExecute.isRecycled() || (bitmapHandleImageEffect = ImageHelper.getInstance().handleImageEffect(bitmapExecute, this.mColorBlurConfig.colorSatuation())) == null || bitmapHandleImageEffect.isRecycled()) {
                return;
            }
            canvas.save();
            canvas.translate(this.mBlurredView.getX() - getX(), this.mBlurredView.getY() - getY());
            canvas.scale(this.mColorBlurConfig.downScaleFactor(), this.mColorBlurConfig.downScaleFactor());
            canvas.drawBitmap(bitmapHandleImageEffect, 0.0f, 0.0f, (Paint) null);
            canvas.restore();
            canvas.drawColor(this.mColorBlurConfig.overlayColor());
            if (this.mObserverList.size() != 0) {
                this.blurInfo.setBlurBitmap(bitmapHandleImageEffect);
                this.blurInfo.setScale(this.mColorBlurConfig.downScaleFactor());
                Iterator<ColorBlurObserver> it = this.mObserverList.iterator();
                while (it.hasNext()) {
                    it.next().updateView(this.blurInfo);
                }
            }
        }
    }

    public void blurredView(View view) {
        view.buildDrawingCache();
        View view2 = this.mBlurredView;
        if (view2 != null && view2 != view && view2.getViewTreeObserver().isAlive()) {
            this.mBlurredView.getViewTreeObserver().removeOnPreDrawListener(this.preDrawListener);
        }
        this.mBlurredView = view;
        if (this.mBlurredView.getViewTreeObserver().isAlive()) {
            this.mBlurredView.getViewTreeObserver().addOnPreDrawListener(this.preDrawListener);
        }
    }

    public void blurConfig(ColorBlurConfig colorBlurConfig) {
        if (this.mBlur != null) {
            throw new IllegalStateException("ColorBlurConfig must be set before onAttachedToWindow() gets called.");
        }
        this.mColorBlurConfig = colorBlurConfig;
    }

    private boolean prepare() {
        int width = this.mBlurredView.getWidth();
        int height = this.mBlurredView.getHeight();
        if (width != this.mBlurredViewWidth || height != this.mBlurredViewHeight || this.mBitmapToBlur == null) {
            this.mBlurredViewWidth = width;
            this.mBlurredViewHeight = height;
            int iDownScaleFactor = this.mColorBlurConfig.downScaleFactor();
            int i = width / iDownScaleFactor;
            int i2 = (height / iDownScaleFactor) + 1;
            Bitmap bitmap = this.mBitmapToBlur;
            if (bitmap == null || i != bitmap.getWidth() || i2 != this.mBitmapToBlur.getHeight() || this.mBitmapToBlur.isRecycled()) {
                if (i <= 0 || i2 <= 0) {
                    return false;
                }
                this.mBitmapToBlur = Bitmap.createBitmap(i, i2, Bitmap.Config.ARGB_8888);
                if (this.mBitmapToBlur == null) {
                    return false;
                }
            }
            this.mBlurringCanvas = new Canvas(this.mBitmapToBlur);
            float f = 1.0f / iDownScaleFactor;
            this.mBlurringCanvas.scale(f, f);
        }
        return true;
    }

    public void refresh() {
        invalidate();
    }

    /* JADX WARN: Multi-variable type inference failed */
    public void enableViewBlurred(View view) {
        if (view instanceof ColorBlurObserver) {
            this.mObserverList.add((ColorBlurObserver) view);
        }
    }
}
