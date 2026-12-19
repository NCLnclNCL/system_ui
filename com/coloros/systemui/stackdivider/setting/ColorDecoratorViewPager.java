package com.coloros.systemui.stackdivider.setting;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.ViewGroup;
import com.color.app.ColorAppInfo;
import com.color.widget.ColorViewPager;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.stackdivider.util.SplitScreenUtils;
import java.util.List;
import java.util.function.Predicate;

/* JADX INFO: loaded from: classes2.dex */
public class ColorDecoratorViewPager extends ColorViewPager {
    public static final String TAG = "ColorDecoratorViewPager";
    private boolean mMultiWindowMode;
    private ViewGroup mParent;

    public ColorDecoratorViewPager(Context context) {
        super(context);
    }

    public ColorDecoratorViewPager(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
    }

    public void setNestedParent(ViewGroup viewGroup) {
        this.mParent = viewGroup;
    }

    public boolean dispatchTouchEvent(MotionEvent motionEvent) {
        if (motionEvent.getAction() == 0) {
            this.mMultiWindowMode = isMultiWindowMode();
            ViewGroup viewGroup = this.mParent;
            if (viewGroup != null && !this.mMultiWindowMode) {
                viewGroup.requestDisallowInterceptTouchEvent(true);
            }
        }
        return super.dispatchTouchEvent(motionEvent);
    }

    public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        return super.onInterceptTouchEvent(motionEvent);
    }

    public boolean onTouchEvent(MotionEvent motionEvent) {
        return super.onTouchEvent(motionEvent);
    }

    private boolean isMultiWindowMode() {
        List<ColorAppInfo> allTopAppInfo = SplitScreenUtils.getAllTopAppInfo();
        boolean zAnyMatch = allTopAppInfo != null ? allTopAppInfo.stream().anyMatch(new Predicate() { // from class: com.coloros.systemui.stackdivider.setting.-$$Lambda$ColorDecoratorViewPager$toJQ1tbMvRuBm6R46V_wPZCzFl4
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return ColorDecoratorViewPager.lambda$isMultiWindowMode$0((ColorAppInfo) obj);
            }
        }) : false;
        LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "isMultiWindowMode: result = " + zAnyMatch);
        return zAnyMatch;
    }

    static /* synthetic */ boolean lambda$isMultiWindowMode$0(ColorAppInfo colorAppInfo) {
        return colorAppInfo.appInfo != null && (colorAppInfo.windowingMode == 3 || colorAppInfo.windowingMode == 4);
    }
}
