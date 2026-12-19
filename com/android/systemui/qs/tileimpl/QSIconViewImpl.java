package com.android.systemui.qs.tileimpl;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.Animatable2;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.ImageView;
import com.android.systemui.R;
import com.android.systemui.plugins.qs.QSIconView;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.AlphaControlledSignalTileView;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.systemui.common.CommonConst;
import java.util.Objects;

/* JADX INFO: loaded from: classes2.dex */
public class QSIconViewImpl extends QSIconView {
    public static final long QS_ANIM_LENGTH = 350;
    private boolean mAnimationEnabled;
    protected final View mIcon;
    protected final int mIconSizePx;
    protected QSTile.Icon mLastIcon;
    private int mState;
    private int mTint;

    protected int getIconMeasureMode() {
        return CommonConst.MATCH_OPPO_FREEZE_APP;
    }

    public QSIconViewImpl(Context context) {
        super(context);
        this.mAnimationEnabled = true;
        this.mState = -1;
        this.mIconSizePx = context.getResources().getDimensionPixelSize(R.dimen.qs_tile_icon_size);
        this.mIcon = createIcon();
        addView(this.mIcon);
    }

    @Override // com.android.systemui.plugins.qs.QSIconView
    public void disableAnimation() {
        this.mAnimationEnabled = false;
    }

    @Override // com.android.systemui.plugins.qs.QSIconView
    public View getIconView() {
        return this.mIcon;
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        int size = View.MeasureSpec.getSize(i);
        this.mIcon.measure(View.MeasureSpec.makeMeasureSpec(size, getIconMeasureMode()), exactly(this.mIconSizePx));
        setMeasuredDimension(size, this.mIcon.getMeasuredHeight());
    }

    @Override // android.view.View
    public String toString() {
        StringBuilder sb = new StringBuilder(getClass().getSimpleName());
        sb.append('[');
        sb.append("state=" + this.mState);
        sb.append(", tint=" + this.mTint);
        if (this.mLastIcon != null) {
            sb.append(", lastIcon=" + this.mLastIcon.toString());
        }
        sb.append(NavigationBarInflaterView.SIZE_MOD_END);
        return sb.toString();
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        layout(this.mIcon, (getMeasuredWidth() - this.mIcon.getMeasuredWidth()) / 2, 0);
    }

    @Override // com.android.systemui.plugins.qs.QSIconView
    public void setIcon(QSTile.State state, boolean z) {
        setIcon((ImageView) this.mIcon, state, z);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX INFO: renamed from: updateIcon, reason: merged with bridge method [inline-methods] */
    public void lambda$setIcon$0$QSIconViewImpl(ImageView imageView, QSTile.State state, boolean z) {
        Drawable invisibleDrawable;
        QSTile.Icon icon = state.iconSupplier != null ? state.iconSupplier.get() : state.icon;
        if (Objects.equals(icon, imageView.getTag(R.id.qs_icon_tag)) && Objects.equals(state.slash, imageView.getTag(R.id.qs_slash_tag))) {
            return;
        }
        boolean z2 = z && shouldAnimate(imageView);
        this.mLastIcon = icon;
        if (icon == null) {
            invisibleDrawable = 0;
        } else if (z2) {
            invisibleDrawable = icon.getDrawable(this.mContext);
        } else {
            invisibleDrawable = icon.getInvisibleDrawable(this.mContext);
        }
        int padding = icon != null ? icon.getPadding() : 0;
        if (invisibleDrawable != 0) {
            invisibleDrawable.setAutoMirrored(false);
            invisibleDrawable.setLayoutDirection(getLayoutDirection());
        }
        if (imageView instanceof SlashImageView) {
            SlashImageView slashImageView = (SlashImageView) imageView;
            slashImageView.setAnimationEnabled(z2);
            slashImageView.setState(null, invisibleDrawable);
        } else {
            imageView.setImageDrawable(invisibleDrawable);
        }
        imageView.setTag(R.id.qs_icon_tag, icon);
        imageView.setTag(R.id.qs_slash_tag, state.slash);
        imageView.setPadding(0, padding, 0, padding);
        if (invisibleDrawable instanceof Animatable2) {
            final Animatable2 animatable2 = (Animatable2) invisibleDrawable;
            animatable2.start();
            if (state.isTransient) {
                animatable2.registerAnimationCallback(new Animatable2.AnimationCallback() { // from class: com.android.systemui.qs.tileimpl.QSIconViewImpl.1
                    @Override // android.graphics.drawable.Animatable2.AnimationCallback
                    public void onAnimationEnd(Drawable drawable) {
                        animatable2.start();
                    }
                });
            }
        }
    }

    protected boolean shouldAnimate(ImageView imageView) {
        return this.mAnimationEnabled && imageView.isShown() && imageView.getDrawable() != null;
    }

    protected void setIcon(final ImageView imageView, final QSTile.State state, final boolean z) {
        int i;
        if (state.disabledByPolicy) {
            imageView.setColorFilter(getContext().getColor(R.color.qs_tile_disabled_color));
        } else {
            imageView.clearColorFilter();
        }
        if (state.state != this.mState) {
            int color2 = getColor(state.state);
            this.mState = state.state;
            if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
                if (this.mTint != 0 && z && shouldAnimate(imageView)) {
                    animateGrayScale(this.mTint, color2, imageView, new Runnable() { // from class: com.android.systemui.qs.tileimpl.-$$Lambda$QSIconViewImpl$xTIBDrD33UKSYZv6_hT3f3X3znk
                        @Override // java.lang.Runnable
                        public final void run() {
                            this.f$0.lambda$setIcon$0$QSIconViewImpl(imageView, state, z);
                        }
                    });
                    this.mTint = color2;
                    return;
                }
                if (imageView instanceof AlphaControlledSignalTileView.AlphaControlledSlashImageView) {
                    ((AlphaControlledSignalTileView.AlphaControlledSlashImageView) imageView).setFinalImageTintList(ColorStateList.valueOf(color2));
                } else {
                    setTint(imageView, color2);
                }
                this.mTint = color2;
                lambda$setIcon$0$QSIconViewImpl(imageView, state, z);
                return;
            }
            if (getResources().getBoolean(R.bool.status_bar_qs_icon_tint_color)) {
                Resources resources = this.mContext.getResources();
                if (state.state == 2) {
                    i = R.color.status_bar_qs_tile_icon_color_active;
                } else {
                    i = state.state == 1 ? R.color.status_bar_qs_tile_icon_color_inactive : R.color.status_bar_qs_tile_icon_color_unavailable;
                }
                setTint(imageView, resources.getColor(i));
            }
            lambda$setIcon$0$QSIconViewImpl(imageView, state, z);
            return;
        }
        lambda$setIcon$0$QSIconViewImpl(imageView, state, z);
    }

    protected int getColor(int i) {
        return QSTileImpl.getColorForState(getContext(), i);
    }

    private void animateGrayScale(int i, int i2, final ImageView imageView, final Runnable runnable) {
        if (imageView instanceof AlphaControlledSignalTileView.AlphaControlledSlashImageView) {
            ((AlphaControlledSignalTileView.AlphaControlledSlashImageView) imageView).setFinalImageTintList(ColorStateList.valueOf(i2));
        }
        if (this.mAnimationEnabled && ValueAnimator.areAnimatorsEnabled()) {
            final float fAlpha = Color.alpha(i);
            final float fAlpha2 = Color.alpha(i2);
            final float fRed = Color.red(i);
            final float fRed2 = Color.red(i2);
            ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
            valueAnimatorOfFloat.setDuration(350L);
            valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.android.systemui.qs.tileimpl.-$$Lambda$QSIconViewImpl$CeqSBPdIhNYTow_6QM6a9ZwQyb8
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                    QSIconViewImpl.lambda$animateGrayScale$1(fAlpha, fAlpha2, fRed, fRed2, imageView, valueAnimator);
                }
            });
            valueAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: com.android.systemui.qs.tileimpl.QSIconViewImpl.2
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    runnable.run();
                }
            });
            valueAnimatorOfFloat.start();
            return;
        }
        setTint(imageView, i2);
        runnable.run();
    }

    static /* synthetic */ void lambda$animateGrayScale$1(float f, float f2, float f3, float f4, ImageView imageView, ValueAnimator valueAnimator) {
        float animatedFraction = valueAnimator.getAnimatedFraction();
        int i = (int) (f + ((f2 - f) * animatedFraction));
        int i2 = (int) (f3 + ((f4 - f3) * animatedFraction));
        setTint(imageView, Color.argb(i, i2, i2, i2));
    }

    public static void setTint(ImageView imageView, int i) {
        imageView.setImageTintList(ColorStateList.valueOf(i));
    }

    protected View createIcon() {
        SlashImageView slashImageView = new SlashImageView(this.mContext);
        slashImageView.setId(android.R.id.icon);
        slashImageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        return slashImageView;
    }

    protected final int exactly(int i) {
        return View.MeasureSpec.makeMeasureSpec(i, CommonConst.MATCH_OPPO_FREEZE_APP);
    }

    protected final void layout(View view, int i, int i2) {
        view.layout(i, i2, view.getMeasuredWidth() + i, view.getMeasuredHeight() + i2);
    }
}
