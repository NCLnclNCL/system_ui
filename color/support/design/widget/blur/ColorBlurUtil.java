package color.support.design.widget.blur;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.view.ViewTreeObserver;
import color.support.v7.appcompat.R;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class ColorBlurUtil implements ColorBlurObservable {
    public static final int DOWN_SCALE_FACTOR = 10;
    public static final int RADIUS = 16;
    public static final int SATURATION = 4;
    private Bitmap mBitmapToBlur;
    private ColorBlurEngine mBlur;
    private View mBlurredView;
    private int mBlurredViewHeight;
    private int mBlurredViewWidth;
    private Canvas mBlurringCanvas;
    private ColorBlurConfig mColorBlurConfig;
    private View mParent;
    private int mAlgorithmType = 1;
    private List<ColorBlurObserver> mObserverList = new ArrayList();
    private BlurInfo mBlurInfo = new BlurInfo();
    final ViewTreeObserver.OnPreDrawListener preDrawListener = new ViewTreeObserver.OnPreDrawListener() { // from class: color.support.design.widget.blur.ColorBlurUtil.1
        @Override // android.view.ViewTreeObserver.OnPreDrawListener
        public boolean onPreDraw() {
            if (ColorBlurUtil.this.mBlurredView == null || ColorBlurUtil.this.mParent == null || ColorBlurUtil.this.mParent.isDirty() || !ColorBlurUtil.this.mBlurredView.isDirty() || !ColorBlurUtil.this.mParent.isShown()) {
                return true;
            }
            ColorBlurUtil.this.mParent.invalidate();
            return true;
        }
    };

    public ColorBlurUtil(View view) {
        this.mParent = view;
        this.mColorBlurConfig = new ColorBlurConfig.Builder().radius(16).downScaleFactor(10).overlayColor(view.getResources().getColor(R.color.blur_cover_color)).colorSaturation(4).build();
        this.mBlur = new ColorBlur(this.mParent.getContext(), this.mColorBlurConfig);
    }

    public void setBlurConfig(ColorBlurConfig colorBlurConfig) {
        this.mColorBlurConfig = colorBlurConfig;
        this.mBitmapToBlur = null;
        refresh();
    }

    public void setBlurView(View view) {
        if (view == null) {
            refresh();
            this.mBlurredView = null;
        } else {
            this.mBlurredView = view;
            blurredView(this.mBlurredView);
        }
    }

    private boolean prepare(int i) {
        int i2;
        int width = this.mBlurredView.getWidth();
        int height = this.mBlurredView.getHeight();
        if (width != this.mBlurredViewWidth || height != this.mBlurredViewHeight || this.mBitmapToBlur == null) {
            this.mBlurredViewWidth = width;
            this.mBlurredViewHeight = height;
            int iDownScaleFactor = this.mColorBlurConfig.downScaleFactor();
            int i3 = width / iDownScaleFactor;
            int i4 = (height / iDownScaleFactor) + 1;
            Bitmap bitmap = this.mBitmapToBlur;
            if (bitmap == null || bitmap.isRecycled() || i3 != this.mBitmapToBlur.getWidth() || i4 != this.mBitmapToBlur.getHeight()) {
                if (i3 <= 0 || i4 <= 0 || iDownScaleFactor == 0 || (i2 = i / iDownScaleFactor) == 0) {
                    return false;
                }
                if (this.mObserverList.size() > 0) {
                    this.mBitmapToBlur = Bitmap.createBitmap(i3, i4, Bitmap.Config.ARGB_8888);
                } else if (i % iDownScaleFactor == 0) {
                    this.mBitmapToBlur = Bitmap.createBitmap(i3, i2, Bitmap.Config.ARGB_8888);
                } else {
                    this.mBitmapToBlur = Bitmap.createBitmap(i3, i2 + 1, Bitmap.Config.ARGB_8888);
                }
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

    public void drawBlurView(Canvas canvas, int i) {
        Bitmap bitmapHandleImageEffect;
        BlurInfo blurInfo;
        if (this.mBlurredView == null || !prepare(i)) {
            return;
        }
        if (this.mBlurredView.getBackground() != null && (this.mBlurredView.getBackground() instanceof ColorDrawable) && ((ColorDrawable) this.mBlurredView.getBackground()).getColor() != 0) {
            this.mBitmapToBlur.eraseColor(((ColorDrawable) this.mBlurredView.getBackground()).getColor());
        } else {
            this.mBitmapToBlur.eraseColor(-1);
        }
        this.mBlurringCanvas.save();
        this.mBlurringCanvas.translate(-this.mBlurredView.getScrollX(), -(this.mBlurredView.getScrollY() + this.mBlurredView.getTranslationY()));
        this.mBlurredView.draw(this.mBlurringCanvas);
        this.mBlurringCanvas.restore();
        Bitmap bitmapExecute = this.mBlur.execute(this.mBitmapToBlur, true, this.mAlgorithmType);
        if (bitmapExecute == null || bitmapExecute.isRecycled() || (bitmapHandleImageEffect = ImageHelper.getInstance().handleImageEffect(bitmapExecute, this.mColorBlurConfig.colorSatuation())) == null || bitmapHandleImageEffect.isRecycled()) {
            return;
        }
        canvas.save();
        canvas.translate(this.mBlurredView.getX(), 0.0f);
        canvas.scale(this.mColorBlurConfig.downScaleFactor(), this.mColorBlurConfig.downScaleFactor());
        canvas.drawBitmap(bitmapHandleImageEffect, 0.0f, 0.0f, (Paint) null);
        canvas.restore();
        canvas.drawColor(this.mColorBlurConfig.overlayColor());
        List<ColorBlurObserver> list = this.mObserverList;
        if (list == null || list.size() == 0 || (blurInfo = this.mBlurInfo) == null) {
            return;
        }
        blurInfo.setBlurBitmap(bitmapHandleImageEffect);
        this.mBlurInfo.setScale(this.mColorBlurConfig.downScaleFactor());
        Iterator<ColorBlurObserver> it = this.mObserverList.iterator();
        while (it.hasNext()) {
            it.next().updateView(this.mBlurInfo);
        }
    }

    public void blurredView(View view) {
        view.buildDrawingCache();
        View view2 = this.mBlurredView;
        if (view2 != null && view2 != view && view2.getViewTreeObserver().isAlive()) {
            this.mBlurredView.getViewTreeObserver().removeOnPreDrawListener(this.preDrawListener);
        }
        if (this.mBlurredView.getViewTreeObserver().isAlive()) {
            this.mBlurredView.getViewTreeObserver().addOnPreDrawListener(this.preDrawListener);
        }
    }

    public void refresh() {
        View view = this.mParent;
        if (view != null) {
            view.invalidate();
        }
    }

    @Override // color.support.design.widget.blur.ColorBlurObservable
    public void registerObserver(ColorBlurObserver colorBlurObserver) {
        this.mObserverList.add(colorBlurObserver);
    }

    @Override // color.support.design.widget.blur.ColorBlurObservable
    public void removeObserver(ColorBlurObserver colorBlurObserver) {
        this.mObserverList.remove(colorBlurObserver);
    }

    /* JADX WARN: Multi-variable type inference failed */
    public void enableViewBlurred(View view) {
        if (view == 0 || !(view instanceof ColorBlurObserver)) {
            return;
        }
        this.mObserverList.add((ColorBlurObserver) view);
    }

    public void destroy() {
        View view = this.mBlurredView;
        if (view != null && view.getViewTreeObserver().isAlive()) {
            this.mBlurredView.getViewTreeObserver().removeOnPreDrawListener(this.preDrawListener);
        }
        List<ColorBlurObserver> list = this.mObserverList;
        if (list != null) {
            list.clear();
            this.mObserverList = null;
        }
        this.mParent = null;
        this.mBlurredView = null;
        this.mBlurringCanvas = null;
        this.mParent = null;
        Bitmap bitmap = this.mBitmapToBlur;
        if (bitmap != null && !bitmap.isRecycled()) {
            this.mBitmapToBlur.recycle();
            this.mBitmapToBlur = null;
        }
        BlurInfo blurInfo = this.mBlurInfo;
        if (blurInfo != null && blurInfo.getBlurBitmap() != null && !this.mBlurInfo.getBlurBitmap().isRecycled()) {
            this.mBlurInfo.getBlurBitmap().recycle();
            this.mBlurInfo = null;
        }
        ImageHelper.getInstance().releaseResource();
    }
}
