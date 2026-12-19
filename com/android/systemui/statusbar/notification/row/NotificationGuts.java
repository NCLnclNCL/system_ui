package com.android.systemui.statusbar.notification.row;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.view.ViewAnimationUtils;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import androidx.annotation.Nullable;
import com.android.internal.annotations.VisibleForTesting;
import com.android.systemui.Dependency;
import com.android.systemui.Interpolators;
import com.android.systemui.R;
import com.color.support.util.ColorDarkModeUtil;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.ResourceUtil;
import java.lang.reflect.Field;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationGuts extends FrameLayout {
    private static final long CLOSE_GUTS_DELAY = 8000;
    private static final String TAG = "NotificationGuts";
    private int mActualHeight;
    private Drawable mBackground;
    private int mClipBottomAmount;
    private int mClipTopAmount;
    private OnGutsClosedListener mClosedListener;
    private boolean mExposed;
    private Runnable mFalsingCheck;
    private GutsContent mGutsContent;
    private Handler mHandler;
    private OnHeightChangedListener mHeightListener;
    private boolean mNeedsFalsingProtection;

    public interface GutsContent {
        int getActualHeight();

        View getContentView();

        boolean handleCloseControls(boolean z, boolean z2);

        default boolean isLeavebehind() {
            return false;
        }

        default void onFinishedClosing() {
        }

        void setGutsParent(NotificationGuts notificationGuts);

        boolean shouldBeSaved();

        boolean willBeRemoved();
    }

    public interface OnGutsClosedListener {
        void onGutsClosed(NotificationGuts notificationGuts);
    }

    public interface OnHeightChangedListener {
        void onHeightChanged(NotificationGuts notificationGuts);
    }

    private interface OnSettingsClickListener {
        void onClick(View view, int i);
    }

    @Override // android.view.View
    public boolean hasOverlappingRendering() {
        return false;
    }

    public NotificationGuts(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        setWillNotDraw(false);
        this.mHandler = new Handler();
        this.mFalsingCheck = new Runnable() { // from class: com.android.systemui.statusbar.notification.row.NotificationGuts.1
            @Override // java.lang.Runnable
            public void run() {
                if (NotificationGuts.this.mNeedsFalsingProtection && NotificationGuts.this.mExposed) {
                    NotificationGuts.this.closeControls(-1, -1, false, false);
                }
            }
        };
        context.obtainStyledAttributes(attributeSet, new int[ResourceUtil.android_styleable_Theme], 0, 0).recycle();
    }

    public NotificationGuts(Context context) {
        this(context, null);
    }

    public void setGutsContent(GutsContent gutsContent) {
        this.mGutsContent = gutsContent;
        GutsContent gutsContent2 = this.mGutsContent;
        if (gutsContent2 != null) {
            View contentView = gutsContent2.getContentView();
            StringBuilder sb = new StringBuilder();
            sb.append("setGutsContent-- contentView.getAnimation() != null: ");
            sb.append((contentView == null || contentView.getAnimation() == null) ? false : true);
            sb.append(" --this.getAnimation() != null: ");
            sb.append(getAnimation() != null);
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, sb.toString());
            try {
                Field declaredField = ViewGroup.class.getDeclaredField("mTransitioningViews");
                declaredField.setAccessible(true);
                Object obj = declaredField.get(this);
                if (obj instanceof ArrayList) {
                    LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, " Views contains contentView:" + ((ArrayList) obj).contains(contentView));
                }
            } catch (IllegalAccessException | NoSuchFieldException e) {
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "setGutsContent--e: " + e.getMessage());
            }
        }
        removeAllViews();
        addView(this.mGutsContent.getContentView());
    }

    public GutsContent getGutsContent() {
        return this.mGutsContent;
    }

    public void resetFalsingCheck() {
        this.mHandler.removeCallbacks(this.mFalsingCheck);
        if (this.mNeedsFalsingProtection && this.mExposed) {
            this.mHandler.postDelayed(this.mFalsingCheck, CLOSE_GUTS_DELAY);
        }
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        draw(canvas, this.mBackground);
    }

    private void draw(Canvas canvas, Drawable drawable) {
        int i = this.mClipTopAmount;
        int i2 = this.mActualHeight - this.mClipBottomAmount;
        if (drawable == null || i >= i2) {
            return;
        }
        drawable.setBounds(0, i, getWidth(), i2);
        drawable.draw(canvas);
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        if (ColorOSFeatureOption.isColorOSStyle() && ColorOSFeatureOption.isScreenStickingSupport() && ColorDarkModeUtil.isNightMode(getContext())) {
            this.mBackground = this.mContext.getDrawable(R.drawable.notification_guts_bg_compass);
        } else {
            this.mBackground = this.mContext.getDrawable(R.drawable.notification_guts_bg);
        }
        Drawable drawable = this.mBackground;
        if (drawable != null) {
            drawable.setCallback(this);
        }
    }

    @Override // android.view.View
    protected boolean verifyDrawable(Drawable drawable) {
        return super.verifyDrawable(drawable) || drawable == this.mBackground;
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void drawableStateChanged() {
        drawableStateChanged(this.mBackground);
    }

    private void drawableStateChanged(Drawable drawable) {
        if (drawable == null || !drawable.isStateful()) {
            return;
        }
        drawable.setState(getDrawableState());
    }

    @Override // android.view.View
    public void drawableHotspotChanged(float f, float f2) {
        Drawable drawable = this.mBackground;
        if (drawable != null) {
            drawable.setHotspot(f, f2);
        }
    }

    public void openControls(boolean z, int i, int i2, boolean z2, @Nullable Runnable runnable) {
        animateOpen(z, i, i2, runnable);
        setExposed(true, z2);
    }

    public void closeControls(boolean z, boolean z2, int i, int i2, boolean z3) {
        GutsContent gutsContent = this.mGutsContent;
        if (gutsContent != null) {
            if (!(gutsContent.isLeavebehind() && z) && (this.mGutsContent.isLeavebehind() || !z2)) {
                return;
            }
            closeControls(i, i2, this.mGutsContent.shouldBeSaved(), z3);
        }
    }

    public void closeControls(int i, int i2, boolean z, boolean z2) {
        boolean zDismissCurrentBlockingHelper = ((NotificationBlockingHelperManager) Dependency.get(NotificationBlockingHelperManager.class)).dismissCurrentBlockingHelper();
        if (getWindowToken() == null) {
            OnGutsClosedListener onGutsClosedListener = this.mClosedListener;
            if (onGutsClosedListener != null) {
                onGutsClosedListener.onGutsClosed(this);
                return;
            }
            return;
        }
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "closeControls--wasBlockingHelperDismissed: " + zDismissCurrentBlockingHelper + "---mGutsContent: " + this.mGutsContent);
        GutsContent gutsContent = this.mGutsContent;
        if (gutsContent == null || !gutsContent.handleCloseControls(z, z2) || zDismissCurrentBlockingHelper) {
            animateClose(i, i2, !zDismissCurrentBlockingHelper);
            setExposed(false, this.mNeedsFalsingProtection);
            OnGutsClosedListener onGutsClosedListener2 = this.mClosedListener;
            if (onGutsClosedListener2 != null) {
                onGutsClosedListener2.onGutsClosed(this);
            }
        }
    }

    private void animateOpen(boolean z, int i, int i2, @Nullable Runnable runnable) {
        if (!isAttachedToWindow()) {
            Log.w(TAG, "Failed to animate guts open");
            return;
        }
        if (z) {
            float fHypot = (float) Math.hypot(Math.max(getWidth() - i, i), Math.max(getHeight() - i2, i2));
            setAlpha(1.0f);
            Animator animatorCreateCircularReveal = ViewAnimationUtils.createCircularReveal(this, i, i2, 0.0f, fHypot);
            animatorCreateCircularReveal.setDuration(360L);
            animatorCreateCircularReveal.setInterpolator(Interpolators.LINEAR_OUT_SLOW_IN);
            animatorCreateCircularReveal.addListener(new AnimateOpenListener(runnable));
            animatorCreateCircularReveal.start();
            return;
        }
        setAlpha(0.0f);
        animate().alpha(1.0f).setDuration(240L).setInterpolator(Interpolators.ALPHA_IN).setListener(new AnimateOpenListener(runnable)).start();
    }

    @VisibleForTesting
    void animateClose(int i, int i2, boolean z) {
        if (!isAttachedToWindow()) {
            Log.w(TAG, "Failed to animate guts close");
            GutsContent gutsContent = this.mGutsContent;
            if (gutsContent != null) {
                gutsContent.onFinishedClosing();
                return;
            }
            return;
        }
        if (z) {
            if (i == -1 || i2 == -1) {
                i = (getLeft() + getRight()) / 2;
                i2 = getTop() + (getHeight() / 2);
            }
            Animator animatorCreateCircularReveal = ViewAnimationUtils.createCircularReveal(this, i, i2, (float) Math.hypot(Math.max(getWidth() - i, i), Math.max(getHeight() - i2, i2)), 0.0f);
            animatorCreateCircularReveal.setDuration(360L);
            animatorCreateCircularReveal.setInterpolator(Interpolators.FAST_OUT_LINEAR_IN);
            animatorCreateCircularReveal.addListener(new AnimateCloseListener(this, this.mGutsContent));
            animatorCreateCircularReveal.start();
            return;
        }
        animate().alpha(0.0f).setDuration(240L).setInterpolator(Interpolators.ALPHA_OUT).setListener(new AnimateCloseListener(this, this.mGutsContent)).start();
    }

    public void setActualHeight(int i) {
        this.mActualHeight = i;
        invalidate();
    }

    public int getActualHeight() {
        return this.mActualHeight;
    }

    public int getIntrinsicHeight() {
        GutsContent gutsContent = this.mGutsContent;
        return (gutsContent == null || !this.mExposed) ? getHeight() : gutsContent.getActualHeight();
    }

    public void setClipTopAmount(int i) {
        this.mClipTopAmount = i;
        invalidate();
    }

    public void setClipBottomAmount(int i) {
        this.mClipBottomAmount = i;
        invalidate();
    }

    public void setClosedListener(OnGutsClosedListener onGutsClosedListener) {
        this.mClosedListener = onGutsClosedListener;
    }

    public void setHeightChangedListener(OnHeightChangedListener onHeightChangedListener) {
        this.mHeightListener = onHeightChangedListener;
    }

    protected void onHeightChanged() {
        OnHeightChangedListener onHeightChangedListener = this.mHeightListener;
        if (onHeightChangedListener != null) {
            onHeightChangedListener.onHeightChanged(this);
        }
    }

    @VisibleForTesting
    void setExposed(boolean z, boolean z2) {
        GutsContent gutsContent;
        boolean z3 = this.mExposed;
        this.mExposed = z;
        this.mNeedsFalsingProtection = z2;
        if (this.mExposed && this.mNeedsFalsingProtection) {
            resetFalsingCheck();
        } else {
            this.mHandler.removeCallbacks(this.mFalsingCheck);
        }
        if (z3 == this.mExposed || (gutsContent = this.mGutsContent) == null) {
            return;
        }
        View contentView = gutsContent.getContentView();
        contentView.sendAccessibilityEvent(32);
        if (this.mExposed) {
            contentView.requestAccessibilityFocus();
        }
    }

    public boolean willBeRemoved() {
        GutsContent gutsContent = this.mGutsContent;
        if (gutsContent != null) {
            return gutsContent.willBeRemoved();
        }
        return false;
    }

    public boolean isExposed() {
        return this.mExposed;
    }

    public boolean isLeavebehind() {
        GutsContent gutsContent = this.mGutsContent;
        return gutsContent != null && gutsContent.isLeavebehind();
    }

    private static class AnimateOpenListener extends AnimatorListenerAdapter {
        final Runnable mOnAnimationEnd;

        private AnimateOpenListener(Runnable runnable) {
            this.mOnAnimationEnd = runnable;
        }

        @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
        public void onAnimationEnd(Animator animator) {
            super.onAnimationEnd(animator);
            Runnable runnable = this.mOnAnimationEnd;
            if (runnable != null) {
                runnable.run();
            }
        }
    }

    private static class AnimateCloseListener extends AnimatorListenerAdapter {
        private final GutsContent mGutsContent;
        final View mView;

        private AnimateCloseListener(View view, GutsContent gutsContent) {
            this.mView = view;
            this.mGutsContent = gutsContent;
        }

        @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
        public void onAnimationEnd(Animator animator) {
            super.onAnimationEnd(animator);
            View view = this.mView;
            if (view != null) {
                view.setVisibility(8);
            }
            GutsContent gutsContent = this.mGutsContent;
            if (gutsContent != null) {
                gutsContent.onFinishedClosing();
            }
        }
    }
}
