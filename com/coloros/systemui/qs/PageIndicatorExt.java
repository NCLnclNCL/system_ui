package com.coloros.systemui.qs;

import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
public class PageIndicatorExt {
    private static volatile PageIndicatorExt mInstance;
    private final ArrayList<PageIndicatorCallback> mCallbacks = new ArrayList<>();

    public interface PageIndicatorCallback {
        default void onShowPageIndicator(boolean z) {
        }
    }

    public static PageIndicatorExt getInstance() {
        if (mInstance == null) {
            synchronized (PageIndicatorExt.class) {
                if (mInstance == null) {
                    mInstance = new PageIndicatorExt();
                }
            }
        }
        return mInstance;
    }

    private PageIndicatorExt() {
    }

    public void setNumPages(int i) {
        for (PageIndicatorCallback pageIndicatorCallback : this.mCallbacks) {
            boolean z = true;
            if (i <= 1) {
                z = false;
            }
            pageIndicatorCallback.onShowPageIndicator(z);
        }
    }

    public void addCallback(PageIndicatorCallback pageIndicatorCallback) {
        this.mCallbacks.add(pageIndicatorCallback);
    }

    public void removeCallback(PageIndicatorCallback pageIndicatorCallback) {
        this.mCallbacks.remove(pageIndicatorCallback);
    }
}
