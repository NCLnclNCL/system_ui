package color.support.design.widget.blur;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Build;
import com.color.support.util.ColorDarkModeUtil;
import com.color.support.util.ColorOSVersionUtil;

/* JADX INFO: loaded from: classes.dex */
public class ColorBlur implements ColorBlurEngine {
    private ColorBlurEngine mColorBlurEngine;

    public ColorBlur(Context context, ColorBlurConfig colorBlurConfig) {
        if (ColorOSVersionUtil.getColorOSVersionCode() < 11 || Build.VERSION.SDK_INT < 26 || ColorDarkModeUtil.isNightMode(context)) {
            return;
        }
        this.mColorBlurEngine = new ColorRenderScriptColorBlur(context, colorBlurConfig);
    }

    @Override // color.support.design.widget.blur.ColorBlurEngine
    public Bitmap execute(Bitmap bitmap, boolean z, int i) {
        ColorBlurEngine colorBlurEngine = this.mColorBlurEngine;
        if (colorBlurEngine != null) {
            return colorBlurEngine.execute(bitmap, z, i);
        }
        return null;
    }

    @Override // color.support.design.widget.blur.ColorBlurEngine
    public void destroy() {
        ColorBlurEngine colorBlurEngine = this.mColorBlurEngine;
        if (colorBlurEngine != null) {
            colorBlurEngine.destroy();
        }
    }
}
