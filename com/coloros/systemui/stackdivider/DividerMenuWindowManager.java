package com.coloros.systemui.stackdivider;

import android.content.Context;
import android.os.Binder;
import android.view.View;
import android.view.WindowManager;

/* JADX INFO: loaded from: classes2.dex */
public class DividerMenuWindowManager {
    private static final String WINDOW_TITLE = "DockedStackDividerMenu";
    private WindowManager.LayoutParams mLp;
    private View mView;
    private final WindowManager mWindowManager;

    public DividerMenuWindowManager(Context context) {
        this.mWindowManager = (WindowManager) context.getSystemService(WindowManager.class);
    }

    public void addView(View view, int i, int i2, int i3, int i4, int i5) {
        this.mLp = new WindowManager.LayoutParams(i, i2, 2003, 545521696, -3);
        this.mLp.token = new Binder();
        this.mLp.setTitle(WINDOW_TITLE);
        WindowManager.LayoutParams layoutParams = this.mLp;
        layoutParams.gravity = 51;
        layoutParams.x = i3;
        layoutParams.y = i4;
        layoutParams.privateFlags |= 80;
        this.mLp.layoutInDisplayCutoutMode = 1;
        view.setSystemUiVisibility(1792);
        this.mWindowManager.addView(view, this.mLp);
        this.mView = view;
    }

    public void removeView() {
        View view = this.mView;
        if (view != null) {
            this.mWindowManager.removeView(view);
        }
        this.mView = null;
    }

    public void updatePosition(int i, int i2, int[] iArr) {
        View view;
        WindowManager.LayoutParams layoutParams = this.mLp;
        if (layoutParams == null || (view = this.mView) == null || iArr == null) {
            return;
        }
        layoutParams.x = iArr[0];
        layoutParams.y = iArr[1];
        layoutParams.width = i;
        layoutParams.height = i2;
        this.mWindowManager.updateViewLayout(view, layoutParams);
    }
}
