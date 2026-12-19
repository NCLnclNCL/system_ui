package com.color.compat.widget;

import android.util.Log;
import android.widget.AbsListView;
import androidx.annotation.RequiresApi;
import com.color.inner.widget.AbsListViewWrapper;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class AbsListViewNative {
    private static final String TAG = "AbsListViewNative";

    private AbsListViewNative() {
    }

    @RequiresApi(api = 24)
    public static int getTouchMode(AbsListView absListView) {
        try {
            if (VersionUtils.isQ()) {
                return AbsListViewWrapper.getTouchMode(absListView);
            }
            if (VersionUtils.isN()) {
                return ((Integer) absListView.getClass().getMethod("getTouchMode", new Class[0]).invoke(absListView, new Object[0])).intValue();
            }
            throw new UnsupportedOperationException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }

    @RequiresApi(api = 29)
    public static void colorStartSpringback(AbsListView absListView) {
        try {
            if (VersionUtils.isQ()) {
                AbsListViewWrapper.colorStartSpringback(absListView);
                return;
            }
            throw new UnsupportedOperationException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public static void setOppoFlingMode(AbsListView absListView, int i) {
        try {
            if (VersionUtils.isQ()) {
                AbsListViewWrapper.setOppoFlingMode(absListView, i);
                return;
            }
            throw new UnsupportedOperationException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }
}
