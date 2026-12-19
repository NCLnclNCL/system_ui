package com.android.systemui.pip.phone;

import android.content.Context;
import android.graphics.Point;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.FrameLayout;
import com.android.systemui.Interpolators;
import com.android.systemui.R;
import com.android.systemui.shared.system.WindowManagerWrapper;

/* JADX INFO: loaded from: classes2.dex */
public class PipDismissViewController {
    private static final int HIDE_TARGET_DURATION = 225;
    public static final int SHOW_TARGET_DELAY = 100;
    private static final int SHOW_TARGET_DURATION = 350;
    private Context mContext;
    private View mDismissView;
    private boolean mIntersecting;
    private int[] mLoc = new int[2];
    private int mTargetSlop;
    private View mTargetView;
    private Vibrator mVibe;
    private WindowManager mWindowManager;
    private Point mWindowSize;

    public PipDismissViewController(Context context) {
        this.mContext = context;
        this.mWindowManager = (WindowManager) context.getSystemService("window");
        this.mVibe = (Vibrator) context.getSystemService("vibrator");
    }

    public void createDismissTarget() {
        if (this.mDismissView == null) {
            Rect rect = new Rect();
            WindowManagerWrapper.getInstance().getStableInsets(rect);
            this.mWindowSize = new Point();
            this.mWindowManager.getDefaultDisplay().getRealSize(this.mWindowSize);
            int dimensionPixelSize = this.mContext.getResources().getDimensionPixelSize(R.dimen.pip_dismiss_gradient_height);
            int dimensionPixelSize2 = this.mContext.getResources().getDimensionPixelSize(R.dimen.pip_dismiss_text_bottom_margin);
            this.mTargetSlop = this.mContext.getResources().getDimensionPixelSize(R.dimen.bubble_dismiss_slop);
            this.mDismissView = LayoutInflater.from(this.mContext).inflate(R.layout.pip_dismiss_view, (ViewGroup) null);
            this.mDismissView.setSystemUiVisibility(256);
            this.mDismissView.forceHasOverlappingRendering(false);
            Drawable drawable = this.mContext.getResources().getDrawable(R.drawable.pip_dismiss_scrim);
            drawable.setAlpha(216);
            this.mDismissView.setBackground(drawable);
            this.mTargetView = this.mDismissView.findViewById(R.id.pip_dismiss_text);
            FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) this.mTargetView.getLayoutParams();
            layoutParams.bottomMargin = rect.bottom + dimensionPixelSize2;
            this.mTargetView.setLayoutParams(layoutParams);
            WindowManager.LayoutParams layoutParams2 = new WindowManager.LayoutParams(-1, dimensionPixelSize, 0, this.mWindowSize.y - dimensionPixelSize, 2024, 280, -3);
            layoutParams2.setTitle("pip-dismiss-overlay");
            layoutParams2.privateFlags |= 16;
            layoutParams2.gravity = 49;
            this.mWindowManager.addView(this.mDismissView, layoutParams2);
        }
        this.mDismissView.animate().cancel();
    }

    public boolean updateTarget(View view) {
        View view2 = this.mDismissView;
        if (view2 == null || view2.getAlpha() <= 0.0f) {
            return false;
        }
        view.getLocationOnScreen(this.mLoc);
        int[] iArr = this.mLoc;
        Rect rect = new Rect(iArr[0], iArr[1], iArr[0] + view.getWidth(), this.mLoc[1] + view.getHeight());
        this.mTargetView.getLocationOnScreen(this.mLoc);
        int[] iArr2 = this.mLoc;
        Rect rect2 = new Rect(iArr2[0], iArr2[1], iArr2[0] + this.mTargetView.getWidth(), this.mLoc[1] + this.mTargetView.getHeight());
        expandRect(rect2, this.mTargetSlop);
        boolean zIntersect = rect2.intersect(rect);
        if (zIntersect != this.mIntersecting) {
            this.mVibe.vibrate(VibrationEffect.get(zIntersect ? 0 : 2));
        }
        this.mIntersecting = zIntersect;
        return zIntersect;
    }

    public void showDismissTarget() {
        this.mDismissView.animate().alpha(1.0f).setInterpolator(Interpolators.LINEAR).setStartDelay(100L).setDuration(350L).start();
    }

    public void destroyDismissTarget() {
        View view = this.mDismissView;
        if (view != null) {
            view.animate().alpha(0.0f).setInterpolator(Interpolators.LINEAR).setStartDelay(0L).setDuration(225L).withEndAction(new Runnable() { // from class: com.android.systemui.pip.phone.PipDismissViewController.1
                @Override // java.lang.Runnable
                public void run() {
                    PipDismissViewController.this.mWindowManager.removeViewImmediate(PipDismissViewController.this.mDismissView);
                    PipDismissViewController.this.mDismissView = null;
                }
            }).start();
        }
    }

    private void expandRect(Rect rect, int i) {
        rect.left = Math.max(0, rect.left - i);
        rect.top = Math.max(0, rect.top - i);
        rect.right = Math.min(this.mWindowSize.x, rect.right + i);
        rect.bottom = Math.min(this.mWindowSize.y, rect.bottom + i);
    }
}
