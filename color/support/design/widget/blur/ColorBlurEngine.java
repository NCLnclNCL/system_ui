package color.support.design.widget.blur;

import android.graphics.Bitmap;

/* JADX INFO: loaded from: classes.dex */
public interface ColorBlurEngine {
    void destroy();

    Bitmap execute(Bitmap bitmap, boolean z, int i);
}
