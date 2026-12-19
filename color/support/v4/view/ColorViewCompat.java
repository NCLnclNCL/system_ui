package color.support.v4.view;

import android.annotation.SuppressLint;
import android.os.Build;
import android.view.View;

/* JADX INFO: loaded from: classes.dex */
public class ColorViewCompat {
    static final ViewCompatImpl IMPL;

    interface ViewCompatImpl {
        int getRawLayoutDirection(View view);

        int getTextAlignment(View view);

        boolean isVisibleToUser(View view);

        void setTextAlignment(View view, int i);
    }

    static class BaseViewCompatImpl implements ViewCompatImpl {
        @Override // color.support.v4.view.ColorViewCompat.ViewCompatImpl
        public int getTextAlignment(View view) {
            return 0;
        }

        @Override // color.support.v4.view.ColorViewCompat.ViewCompatImpl
        public boolean isVisibleToUser(View view) {
            return true;
        }

        @Override // color.support.v4.view.ColorViewCompat.ViewCompatImpl
        public void setTextAlignment(View view, int i) {
        }

        BaseViewCompatImpl() {
        }

        @Override // color.support.v4.view.ColorViewCompat.ViewCompatImpl
        @SuppressLint({"NewApi"})
        public int getRawLayoutDirection(View view) {
            return view.getLayoutDirection();
        }
    }

    static class JBViewCompatImpl extends BaseViewCompatImpl {
        @Override // color.support.v4.view.ColorViewCompat.BaseViewCompatImpl, color.support.v4.view.ColorViewCompat.ViewCompatImpl
        public boolean isVisibleToUser(View view) {
            return true;
        }

        JBViewCompatImpl() {
        }

        @Override // color.support.v4.view.ColorViewCompat.BaseViewCompatImpl, color.support.v4.view.ColorViewCompat.ViewCompatImpl
        @SuppressLint({"NewApi"})
        public int getTextAlignment(View view) {
            return view.getTextAlignment();
        }

        @Override // color.support.v4.view.ColorViewCompat.BaseViewCompatImpl, color.support.v4.view.ColorViewCompat.ViewCompatImpl
        @SuppressLint({"NewApi"})
        public void setTextAlignment(View view, int i) {
            view.setTextAlignment(i);
        }
    }

    static class JbMr1ViewCompatImpl extends JBViewCompatImpl {
        @Override // color.support.v4.view.ColorViewCompat.BaseViewCompatImpl, color.support.v4.view.ColorViewCompat.ViewCompatImpl
        public int getRawLayoutDirection(View view) {
            return 2;
        }

        JbMr1ViewCompatImpl() {
        }
    }

    static {
        int i = Build.VERSION.SDK_INT;
        if (i >= 17) {
            IMPL = new JbMr1ViewCompatImpl();
        } else if (i >= 16) {
            IMPL = new JBViewCompatImpl();
        } else {
            IMPL = new BaseViewCompatImpl();
        }
    }

    public static int getTextAlignment(View view) {
        return IMPL.getTextAlignment(view);
    }

    public static void setTextAlignment(View view, int i) {
        IMPL.setTextAlignment(view, i);
    }

    public static int getRawLayoutDirection(View view) {
        return IMPL.getRawLayoutDirection(view);
    }

    public static boolean isVisibleToUser(View view) {
        return IMPL.isVisibleToUser(view);
    }
}
