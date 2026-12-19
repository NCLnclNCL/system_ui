package com.coloros.anim.animation.content;

import android.graphics.Path;
import android.graphics.PointF;
import androidx.annotation.Nullable;
import com.coloros.anim.EffectiveAnimationDrawable;
import com.coloros.anim.EffectiveAnimationProperty;
import com.coloros.anim.animation.keyframe.BaseKeyframeAnimation;
import com.coloros.anim.model.KeyPath;
import com.coloros.anim.model.content.PolystarShape;
import com.coloros.anim.model.content.ShapeTrimPath;
import com.coloros.anim.model.layer.BaseLayer;
import com.coloros.anim.utils.MiscUtils;
import com.coloros.anim.value.EffectiveValueCallback;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class PolystarContent implements PathContent, BaseKeyframeAnimation.AnimationListener, KeyPathElementContent {
    private static final float POLYGON_MAGIC_NUMBER = 0.25f;
    private static final float POLYSTAR_MAGIC_NUMBER = 0.47829f;
    private final EffectiveAnimationDrawable effectiveAnimationDrawable;
    private final boolean hidden;

    @Nullable
    private final BaseKeyframeAnimation<?, Float> innerRadiusAnimation;

    @Nullable
    private final BaseKeyframeAnimation<?, Float> innerRoundednessAnimation;
    private boolean isPathValid;
    private final String name;
    private final BaseKeyframeAnimation<?, Float> outerRadiusAnimation;
    private final BaseKeyframeAnimation<?, Float> outerRoundednessAnimation;
    private final BaseKeyframeAnimation<?, Float> pointsAnimation;
    private final BaseKeyframeAnimation<?, PointF> positionAnimation;
    private final BaseKeyframeAnimation<?, Float> rotationAnimation;
    private final PolystarShape.Type type;
    private final Path path = new Path();
    private CompoundTrimPathContent trimPaths = new CompoundTrimPathContent();

    public PolystarContent(EffectiveAnimationDrawable effectiveAnimationDrawable, BaseLayer baseLayer, PolystarShape polystarShape) {
        this.effectiveAnimationDrawable = effectiveAnimationDrawable;
        this.name = polystarShape.getName();
        this.type = polystarShape.getType();
        this.hidden = polystarShape.isHidden();
        this.pointsAnimation = polystarShape.getPoints().createAnimation();
        this.positionAnimation = polystarShape.getPosition().createAnimation();
        this.rotationAnimation = polystarShape.getRotation().createAnimation();
        this.outerRadiusAnimation = polystarShape.getOuterRadius().createAnimation();
        this.outerRoundednessAnimation = polystarShape.getOuterRoundedness().createAnimation();
        if (this.type == PolystarShape.Type.STAR) {
            this.innerRadiusAnimation = polystarShape.getInnerRadius().createAnimation();
            this.innerRoundednessAnimation = polystarShape.getInnerRoundedness().createAnimation();
        } else {
            this.innerRadiusAnimation = null;
            this.innerRoundednessAnimation = null;
        }
        baseLayer.addAnimation(this.pointsAnimation);
        baseLayer.addAnimation(this.positionAnimation);
        baseLayer.addAnimation(this.rotationAnimation);
        baseLayer.addAnimation(this.outerRadiusAnimation);
        baseLayer.addAnimation(this.outerRoundednessAnimation);
        if (this.type == PolystarShape.Type.STAR) {
            baseLayer.addAnimation(this.innerRadiusAnimation);
            baseLayer.addAnimation(this.innerRoundednessAnimation);
        }
        this.pointsAnimation.addUpdateListener(this);
        this.positionAnimation.addUpdateListener(this);
        this.rotationAnimation.addUpdateListener(this);
        this.outerRadiusAnimation.addUpdateListener(this);
        this.outerRoundednessAnimation.addUpdateListener(this);
        if (this.type == PolystarShape.Type.STAR) {
            this.innerRadiusAnimation.addUpdateListener(this);
            this.innerRoundednessAnimation.addUpdateListener(this);
        }
    }

    @Override // com.coloros.anim.animation.keyframe.BaseKeyframeAnimation.AnimationListener
    public void onValueChanged() {
        invalidate();
    }

    private void invalidate() {
        this.isPathValid = false;
        this.effectiveAnimationDrawable.invalidateSelf();
    }

    @Override // com.coloros.anim.animation.content.Content
    public void setContents(List<Content> list, List<Content> list2) {
        for (int i = 0; i < list.size(); i++) {
            Content content = list.get(i);
            if (content instanceof TrimPathContent) {
                TrimPathContent trimPathContent = (TrimPathContent) content;
                if (trimPathContent.getType() == ShapeTrimPath.Type.SIMULTANEOUSLY) {
                    this.trimPaths.addTrimPath(trimPathContent);
                    trimPathContent.addListener(this);
                }
            }
        }
    }

    @Override // com.coloros.anim.animation.content.PathContent
    public Path getPath() {
        if (this.isPathValid) {
            return this.path;
        }
        this.path.reset();
        if (this.hidden) {
            this.isPathValid = true;
            return this.path;
        }
        int i = AnonymousClass1.$SwitchMap$com$coloros$anim$model$content$PolystarShape$Type[this.type.ordinal()];
        if (i == 1) {
            createStarPath();
        } else if (i == 2) {
            createPolygonPath();
        }
        this.path.close();
        this.trimPaths.apply(this.path);
        this.isPathValid = true;
        return this.path;
    }

    /* JADX INFO: renamed from: com.coloros.anim.animation.content.PolystarContent$1, reason: invalid class name */
    static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$com$coloros$anim$model$content$PolystarShape$Type = new int[PolystarShape.Type.values().length];

        static {
            try {
                $SwitchMap$com$coloros$anim$model$content$PolystarShape$Type[PolystarShape.Type.STAR.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$coloros$anim$model$content$PolystarShape$Type[PolystarShape.Type.POLYGON.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
        }
    }

    @Override // com.coloros.anim.animation.content.Content
    public String getName() {
        return this.name;
    }

    private void createStarPath() {
        double d;
        float fCos;
        float fSin;
        float f;
        float f2;
        float f3;
        float f4;
        float fFloatValue = this.pointsAnimation.getValue().floatValue();
        BaseKeyframeAnimation<?, Float> baseKeyframeAnimation = this.rotationAnimation;
        double radians = Math.toRadians((baseKeyframeAnimation == null ? 0.0d : baseKeyframeAnimation.getValue().floatValue()) - 90.0d);
        double d2 = fFloatValue;
        float f5 = (float) (6.283185307179586d / d2);
        float f6 = f5 / 2.0f;
        float f7 = fFloatValue - ((int) fFloatValue);
        if (f7 != 0.0f) {
            radians += (double) ((1.0f - f7) * f6);
        }
        float fFloatValue2 = this.outerRadiusAnimation.getValue().floatValue();
        float fFloatValue3 = this.innerRadiusAnimation.getValue().floatValue();
        BaseKeyframeAnimation<?, Float> baseKeyframeAnimation2 = this.innerRoundednessAnimation;
        float fFloatValue4 = baseKeyframeAnimation2 != null ? baseKeyframeAnimation2.getValue().floatValue() / 100.0f : 0.0f;
        BaseKeyframeAnimation<?, Float> baseKeyframeAnimation3 = this.outerRoundednessAnimation;
        float fFloatValue5 = baseKeyframeAnimation3 != null ? baseKeyframeAnimation3.getValue().floatValue() / 100.0f : 0.0f;
        if (f7 != 0.0f) {
            f = ((fFloatValue2 - fFloatValue3) * f7) + fFloatValue3;
            double d3 = f;
            fCos = (float) (d3 * Math.cos(radians));
            fSin = (float) (d3 * Math.sin(radians));
            this.path.moveTo(fCos, fSin);
            d = radians + ((double) ((f5 * f7) / 2.0f));
        } else {
            double d4 = fFloatValue2;
            float fCos2 = (float) (Math.cos(radians) * d4);
            float fSin2 = (float) (d4 * Math.sin(radians));
            this.path.moveTo(fCos2, fSin2);
            d = radians + ((double) f6);
            fCos = fCos2;
            fSin = fSin2;
            f = 0.0f;
        }
        double dCeil = Math.ceil(d2) * 2.0d;
        boolean z = false;
        double d5 = d;
        float f8 = f6;
        int i = 0;
        while (true) {
            double d6 = i;
            if (d6 < dCeil) {
                float f9 = z ? fFloatValue2 : fFloatValue3;
                if (f != 0.0f && d6 == dCeil - 2.0d) {
                    f8 = (f5 * f7) / 2.0f;
                }
                double d7 = (f == 0.0f || d6 != dCeil - 1.0d) ? f9 : f;
                float f10 = f8;
                float fCos3 = (float) (d7 * Math.cos(d5));
                float fSin3 = (float) (d7 * Math.sin(d5));
                if (fFloatValue4 == 0.0f && fFloatValue5 == 0.0f) {
                    this.path.lineTo(fCos3, fSin3);
                    f4 = fSin3;
                    f2 = fFloatValue4;
                    f3 = fFloatValue5;
                } else {
                    f2 = fFloatValue4;
                    f3 = fFloatValue5;
                    double dAtan2 = (float) (Math.atan2(fSin, fCos) - 1.5707963267948966d);
                    float fCos4 = (float) Math.cos(dAtan2);
                    float fSin4 = (float) Math.sin(dAtan2);
                    f4 = fSin3;
                    float f11 = fCos;
                    double dAtan3 = (float) (Math.atan2(fSin3, fCos3) - 1.5707963267948966d);
                    float fCos5 = (float) Math.cos(dAtan3);
                    float fSin5 = (float) Math.sin(dAtan3);
                    float f12 = z ? f2 : f3;
                    float f13 = z ? f3 : f2;
                    float f14 = z ? fFloatValue3 : fFloatValue2;
                    float f15 = z ? fFloatValue2 : fFloatValue3;
                    float f16 = f14 * f12 * POLYSTAR_MAGIC_NUMBER;
                    float f17 = fCos4 * f16;
                    float f18 = f16 * fSin4;
                    float f19 = f15 * f13 * POLYSTAR_MAGIC_NUMBER;
                    float f20 = fCos5 * f19;
                    float f21 = f19 * fSin5;
                    if (f7 != 0.0f) {
                        if (i == 0) {
                            f17 *= f7;
                            f18 *= f7;
                        } else if (d6 == dCeil - 1.0d) {
                            f20 *= f7;
                            f21 *= f7;
                        }
                    }
                    this.path.cubicTo(f11 - f17, fSin - f18, fCos3 + f20, f4 + f21, fCos3, f4);
                }
                d5 += (double) f10;
                z = !z;
                i++;
                fCos = fCos3;
                f = f;
                fFloatValue2 = fFloatValue2;
                f5 = f5;
                f8 = f8;
                fFloatValue3 = fFloatValue3;
                fFloatValue4 = f2;
                fFloatValue5 = f3;
                fSin = f4;
            } else {
                PointF value = this.positionAnimation.getValue();
                this.path.offset(value.x, value.y);
                this.path.close();
                return;
            }
        }
    }

    private void createPolygonPath() {
        int iFloor = (int) Math.floor(this.pointsAnimation.getValue().floatValue());
        BaseKeyframeAnimation<?, Float> baseKeyframeAnimation = this.rotationAnimation;
        double radians = Math.toRadians((baseKeyframeAnimation == null ? 0.0d : baseKeyframeAnimation.getValue().floatValue()) - 90.0d);
        double d = iFloor;
        float fFloatValue = this.outerRoundednessAnimation.getValue().floatValue() / 100.0f;
        float fFloatValue2 = this.outerRadiusAnimation.getValue().floatValue();
        double d2 = fFloatValue2;
        float fCos = (float) (Math.cos(radians) * d2);
        float fSin = (float) (Math.sin(radians) * d2);
        this.path.moveTo(fCos, fSin);
        double d3 = (float) (6.283185307179586d / d);
        double d4 = radians + d3;
        double dCeil = Math.ceil(d);
        int i = 0;
        while (i < dCeil) {
            float fCos2 = (float) (Math.cos(d4) * d2);
            double d5 = dCeil;
            float fSin2 = (float) (d2 * Math.sin(d4));
            if (fFloatValue != 0.0f) {
                double dAtan2 = (float) (Math.atan2(fSin, fCos) - 1.5707963267948966d);
                float fCos3 = (float) Math.cos(dAtan2);
                float fSin3 = (float) Math.sin(dAtan2);
                double dAtan3 = (float) (Math.atan2(fSin2, fCos2) - 1.5707963267948966d);
                float f = fFloatValue2 * fFloatValue * 0.25f;
                this.path.cubicTo(fCos - (fCos3 * f), fSin - (fSin3 * f), fCos2 + (((float) Math.cos(dAtan3)) * f), fSin2 + (f * ((float) Math.sin(dAtan3))), fCos2, fSin2);
            } else {
                this.path.lineTo(fCos2, fSin2);
            }
            d4 += d3;
            i++;
            fSin = fSin2;
            fCos = fCos2;
            dCeil = d5;
            d2 = d2;
            d3 = d3;
        }
        PointF value = this.positionAnimation.getValue();
        this.path.offset(value.x, value.y);
        this.path.close();
    }

    @Override // com.coloros.anim.model.KeyPathElement
    public void resolveKeyPath(KeyPath keyPath, int i, List<KeyPath> list, KeyPath keyPath2) {
        MiscUtils.resolveKeyPath(keyPath, i, list, keyPath2, this);
    }

    @Override // com.coloros.anim.model.KeyPathElement
    public <T> void addValueCallback(T t, @Nullable EffectiveValueCallback<T> effectiveValueCallback) {
        BaseKeyframeAnimation<?, Float> baseKeyframeAnimation;
        BaseKeyframeAnimation<?, Float> baseKeyframeAnimation2;
        if (t == EffectiveAnimationProperty.POLYSTAR_POINTS) {
            this.pointsAnimation.setValueCallback(effectiveValueCallback);
            return;
        }
        if (t == EffectiveAnimationProperty.POLYSTAR_ROTATION) {
            this.rotationAnimation.setValueCallback(effectiveValueCallback);
            return;
        }
        if (t == EffectiveAnimationProperty.POSITION) {
            this.positionAnimation.setValueCallback(effectiveValueCallback);
            return;
        }
        if (t == EffectiveAnimationProperty.POLYSTAR_INNER_RADIUS && (baseKeyframeAnimation2 = this.innerRadiusAnimation) != null) {
            baseKeyframeAnimation2.setValueCallback(effectiveValueCallback);
            return;
        }
        if (t == EffectiveAnimationProperty.POLYSTAR_OUTER_RADIUS) {
            this.outerRadiusAnimation.setValueCallback(effectiveValueCallback);
            return;
        }
        if (t == EffectiveAnimationProperty.POLYSTAR_INNER_ROUNDEDNESS && (baseKeyframeAnimation = this.innerRoundednessAnimation) != null) {
            baseKeyframeAnimation.setValueCallback(effectiveValueCallback);
        } else if (t == EffectiveAnimationProperty.POLYSTAR_OUTER_ROUNDEDNESS) {
            this.outerRoundednessAnimation.setValueCallback(effectiveValueCallback);
        }
    }
}
