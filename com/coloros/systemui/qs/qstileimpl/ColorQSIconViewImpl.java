package com.coloros.systemui.qs.qstileimpl;

import android.content.Context;
import android.graphics.drawable.Animatable2;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;
import com.android.systemui.R;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.tileimpl.QSIconViewImpl;
import com.android.systemui.qs.tileimpl.SlashImageView;
import java.util.Objects;

/* JADX INFO: loaded from: classes2.dex */
public class ColorQSIconViewImpl extends QSIconViewImpl {
    private Animatable2 mAnim;

    public ColorQSIconViewImpl(Context context) {
        super(context);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Code duplicated, block: B:38:0x008a  */
    /* JADX WARN: Multi-variable type inference failed */
    @Override // com.android.systemui.qs.tileimpl.QSIconViewImpl
    /* JADX INFO: renamed from: updateIcon */
    public void lambda$setIcon$0$QSIconViewImpl(final ImageView imageView, QSTile.State state, boolean z) {
        Drawable invisibleDrawable;
        Drawable drawable;
        final QSTile.Icon icon = state.iconSupplier != null ? state.iconSupplier.get() : state.icon;
        if (Objects.equals(icon, imageView.getTag(R.id.qs_icon_tag)) && Objects.equals(state.slash, imageView.getTag(R.id.qs_slash_tag)) && (!(state instanceof QSTile.BooleanState) || Objects.equals(Boolean.valueOf(((QSTile.BooleanState) state).doAnim), imageView.getTag(R.id.qs_do_anim_tag)))) {
            return;
        }
        boolean z2 = z && shouldAnimate(imageView);
        this.mLastIcon = icon;
        if (icon == null) {
            invisibleDrawable = null;
        } else if (z2) {
            invisibleDrawable = icon.getDrawable(this.mContext);
        } else {
            invisibleDrawable = icon.getInvisibleDrawable(this.mContext);
        }
        boolean z3 = state instanceof QSTile.BooleanState;
        if (z3 && z) {
            QSTile.BooleanState booleanState = (QSTile.BooleanState) state;
            if (booleanState.doAnim && !state.isTransient && booleanState.value) {
                Drawable drawable2 = booleanState.animIcon.getDrawable(this.mContext);
                boolean z4 = drawable2 instanceof Animatable2;
                drawable = drawable2;
                if (!z4) {
                    drawable = invisibleDrawable;
                }
            } else {
                drawable = invisibleDrawable;
            }
        } else {
            drawable = invisibleDrawable;
        }
        int padding = icon != null ? icon.getPadding() : 0;
        if (drawable != 0) {
            drawable.setAutoMirrored(false);
            drawable.setLayoutDirection(getLayoutDirection());
        }
        if (imageView instanceof SlashImageView) {
            SlashImageView slashImageView = (SlashImageView) imageView;
            slashImageView.setAnimationEnabled(z2);
            slashImageView.setState(null, drawable);
        } else {
            imageView.setImageDrawable(drawable);
        }
        imageView.setTag(R.id.qs_icon_tag, icon);
        imageView.setTag(R.id.qs_slash_tag, state.slash);
        if (z3) {
            imageView.setTag(R.id.qs_do_anim_tag, Boolean.valueOf(((QSTile.BooleanState) state).doAnim));
        }
        imageView.setPadding(0, padding, 0, padding);
        Animatable2 animatable2 = this.mAnim;
        if (animatable2 != null && animatable2.isRunning()) {
            this.mAnim.stop();
            this.mAnim.clearAnimationCallbacks();
            this.mAnim = null;
        }
        if (drawable instanceof Animatable2) {
            this.mAnim = (Animatable2) drawable;
            this.mAnim.start();
            if (state.isTransient) {
                this.mAnim.registerAnimationCallback(new Animatable2.AnimationCallback() { // from class: com.coloros.systemui.qs.qstileimpl.ColorQSIconViewImpl.1
                    @Override // android.graphics.drawable.Animatable2.AnimationCallback
                    public void onAnimationEnd(Drawable drawable3) {
                        ColorQSIconViewImpl.this.mAnim.start();
                    }
                });
            } else {
                this.mAnim.registerAnimationCallback(new Animatable2.AnimationCallback() { // from class: com.coloros.systemui.qs.qstileimpl.ColorQSIconViewImpl.2
                    @Override // android.graphics.drawable.Animatable2.AnimationCallback
                    public void onAnimationEnd(Drawable drawable3) {
                        QSTile.Icon icon2 = icon;
                        Drawable invisibleDrawable2 = icon2 != null ? icon2.getInvisibleDrawable(ColorQSIconViewImpl.this.mContext) : null;
                        if (invisibleDrawable2 != null) {
                            invisibleDrawable2.setAutoMirrored(false);
                            invisibleDrawable2.setLayoutDirection(ColorQSIconViewImpl.this.getLayoutDirection());
                            imageView.setImageDrawable(invisibleDrawable2);
                        }
                    }
                });
            }
        }
    }
}
