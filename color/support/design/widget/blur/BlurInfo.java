package color.support.design.widget.blur;

import android.graphics.Bitmap;

/* JADX INFO: loaded from: classes.dex */
public class BlurInfo {
    private Bitmap mBlurBitmap;
    private int mScale;

    public Bitmap getBlurBitmap() {
        return this.mBlurBitmap;
    }

    public void setBlurBitmap(Bitmap bitmap) {
        this.mBlurBitmap = bitmap;
    }

    public int getScale() {
        return this.mScale;
    }

    public void setScale(int i) {
        this.mScale = i;
    }
}
