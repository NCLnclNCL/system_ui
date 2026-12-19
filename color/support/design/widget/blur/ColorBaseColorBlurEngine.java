package color.support.design.widget.blur;

import android.os.AsyncTask;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
abstract class ColorBaseColorBlurEngine implements ColorBlurEngine {
    final List<AsyncTask> mAsyncTasks = new LinkedList();
    final ColorBlurConfig mColorBlurConfig;

    public ColorBaseColorBlurEngine(ColorBlurConfig colorBlurConfig) {
        this.mColorBlurConfig = colorBlurConfig;
    }

    @Override // color.support.design.widget.blur.ColorBlurEngine
    public void destroy() {
        Iterator<AsyncTask> it = this.mAsyncTasks.iterator();
        while (it.hasNext()) {
            it.next().cancel(true);
        }
        this.mAsyncTasks.clear();
    }
}
