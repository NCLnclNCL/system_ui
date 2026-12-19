package com.coloros.systemui.qs.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.LinearLayout;
import color.support.v7.widget.pageindicator.ColorPageIndicator;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
public class ColorQSPageIndicator extends ColorPageIndicator {
    private static final String TAG = "ColorQSPageIndicator";
    private final ArrayList<PageIndicatorCallback> mCallbacks;
    private boolean mUseOriginalRTL;

    public interface PageIndicatorCallback {
        default void onShowPageIndicator(boolean z) {
        }
    }

    public ColorQSPageIndicator(Context context) {
        this(context, null);
    }

    public ColorQSPageIndicator(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public ColorQSPageIndicator(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mCallbacks = new ArrayList<>();
        this.mUseOriginalRTL = false;
    }

    public void setUseOriginalRTL(boolean z) {
        this.mUseOriginalRTL = z;
    }

    @Override // color.support.v7.widget.pageindicator.ColorPageIndicator
    public void setDotsCount(int i) {
        LinearLayout linearLayout = (LinearLayout) getChildAt(0);
        if (linearLayout != null && linearLayout.getChildCount() > 0) {
            int childCount = linearLayout.getChildCount();
            for (int i2 = 0; i2 < childCount; i2++) {
                removeDot();
            }
        }
        super.setDotsCount(i);
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "setDotsCount: " + i);
        if (ColorOSFeatureOption.isColorOSQuickSettings()) {
            setNumPages(i);
        }
        setVisibility(i <= 1 ? 4 : 0);
    }

    @Override // color.support.v7.widget.pageindicator.ColorPageIndicator
    public boolean isLayoutRtl() {
        if (this.mUseOriginalRTL) {
            return super.isLayoutRtl();
        }
        return false;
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
