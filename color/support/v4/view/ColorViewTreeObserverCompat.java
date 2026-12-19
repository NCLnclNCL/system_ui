package color.support.v4.view;

import android.os.Build;
import android.view.ViewTreeObserver;

/* JADX INFO: loaded from: classes.dex */
public class ColorViewTreeObserverCompat {
    static final ViewTreeObserverCompatImpl IMPL;

    interface ViewTreeObserverCompatImpl {
        void removeOnGlobalLayoutListener(ViewTreeObserver viewTreeObserver, ViewTreeObserver.OnGlobalLayoutListener onGlobalLayoutListener);
    }

    static class BaseViewTreeObserverCompatImpl implements ViewTreeObserverCompatImpl {
        BaseViewTreeObserverCompatImpl() {
        }

        @Override // color.support.v4.view.ColorViewTreeObserverCompat.ViewTreeObserverCompatImpl
        public void removeOnGlobalLayoutListener(ViewTreeObserver viewTreeObserver, ViewTreeObserver.OnGlobalLayoutListener onGlobalLayoutListener) {
            viewTreeObserver.removeGlobalOnLayoutListener(onGlobalLayoutListener);
        }
    }

    static class JBViewTreeObserverCompatImpl extends BaseViewTreeObserverCompatImpl {
        JBViewTreeObserverCompatImpl() {
        }

        @Override // color.support.v4.view.ColorViewTreeObserverCompat.BaseViewTreeObserverCompatImpl, color.support.v4.view.ColorViewTreeObserverCompat.ViewTreeObserverCompatImpl
        public void removeOnGlobalLayoutListener(ViewTreeObserver viewTreeObserver, ViewTreeObserver.OnGlobalLayoutListener onGlobalLayoutListener) {
            viewTreeObserver.removeOnGlobalLayoutListener(onGlobalLayoutListener);
        }
    }

    static {
        if (Build.VERSION.SDK_INT >= 16) {
            IMPL = new JBViewTreeObserverCompatImpl();
        } else {
            IMPL = new BaseViewTreeObserverCompatImpl();
        }
    }

    public static void removeOnGlobalLayoutListener(ViewTreeObserver viewTreeObserver, ViewTreeObserver.OnGlobalLayoutListener onGlobalLayoutListener) {
        IMPL.removeOnGlobalLayoutListener(viewTreeObserver, onGlobalLayoutListener);
    }
}
