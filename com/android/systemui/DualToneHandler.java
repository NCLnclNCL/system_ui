package com.android.systemui;

import android.animation.ArgbEvaluator;
import android.content.Context;
import android.view.ContextThemeWrapper;
import com.android.settingslib.Utils;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.coloros.systemui.notification.util.NotificationStatisticUtil;
import kotlin.Metadata;
import kotlin.TypeCastException;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/* JADX INFO: compiled from: DualToneHandler.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(bv = {1, 0, 3}, d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0002\b\u0002\u0018\u00002\u00020\u0001:\u0001\u0012B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u000e\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000bJ \u0010\f\u001a\u00020\t2\u0006\u0010\r\u001a\u00020\u000b2\u0006\u0010\u0007\u001a\u00020\t2\u0006\u0010\u0005\u001a\u00020\tH\u0002J\u000e\u0010\u000e\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000bJ\u000e\u0010\u000f\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000bJ\u000e\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0002\u001a\u00020\u0003R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0006X\u0082.¢\u0006\u0002\n\u0000¨\u0006\u0013"}, d2 = {"Lcom/android/systemui/DualToneHandler;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "darkColor", "Lcom/android/systemui/DualToneHandler$Color;", "lightColor", "getBackgroundColor", "", "intensity", "", "getColorForDarkIntensity", "darkIntensity", "getFillColor", "getSingleColor", "setColorsFromContext", "", "Color", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
public final class DualToneHandler {
    private Color darkColor;
    private Color lightColor;

    public DualToneHandler(@NotNull Context context) {
        Intrinsics.checkParameterIsNotNull(context, "context");
        setColorsFromContext(context);
    }

    public final void setColorsFromContext(@NotNull Context context) {
        Intrinsics.checkParameterIsNotNull(context, "context");
        ContextThemeWrapper contextThemeWrapper = new ContextThemeWrapper(context, Utils.getThemeAttr(context, R.attr.darkIconTheme));
        ContextThemeWrapper contextThemeWrapper2 = new ContextThemeWrapper(context, Utils.getThemeAttr(context, R.attr.lightIconTheme));
        ContextThemeWrapper contextThemeWrapper3 = contextThemeWrapper;
        this.darkColor = new Color(Utils.getColorAttrDefaultColor(contextThemeWrapper3, R.attr.singleToneColor), Utils.getColorAttrDefaultColor(contextThemeWrapper3, R.attr.backgroundColor), Utils.getColorAttrDefaultColor(contextThemeWrapper3, R.attr.fillColor));
        ContextThemeWrapper contextThemeWrapper4 = contextThemeWrapper2;
        this.lightColor = new Color(Utils.getColorAttrDefaultColor(contextThemeWrapper4, R.attr.singleToneColor), Utils.getColorAttrDefaultColor(contextThemeWrapper4, R.attr.backgroundColor), Utils.getColorAttrDefaultColor(contextThemeWrapper4, R.attr.fillColor));
    }

    private final int getColorForDarkIntensity(float darkIntensity, int lightColor, int darkColor) {
        Object objEvaluate = ArgbEvaluator.getInstance().evaluate(darkIntensity, Integer.valueOf(lightColor), Integer.valueOf(darkColor));
        if (objEvaluate != null) {
            return ((Integer) objEvaluate).intValue();
        }
        throw new TypeCastException("null cannot be cast to non-null type kotlin.Int");
    }

    public final int getSingleColor(float intensity) {
        Color color2 = this.lightColor;
        if (color2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("lightColor");
        }
        int single = color2.getSingle();
        Color color3 = this.darkColor;
        if (color3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("darkColor");
        }
        return getColorForDarkIntensity(intensity, single, color3.getSingle());
    }

    public final int getBackgroundColor(float intensity) {
        Color color2 = this.lightColor;
        if (color2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("lightColor");
        }
        int background = color2.getBackground();
        Color color3 = this.darkColor;
        if (color3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("darkColor");
        }
        return getColorForDarkIntensity(intensity, background, color3.getBackground());
    }

    public final int getFillColor(float intensity) {
        Color color2 = this.lightColor;
        if (color2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("lightColor");
        }
        int fill = color2.getFill();
        Color color3 = this.darkColor;
        if (color3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("darkColor");
        }
        return getColorForDarkIntensity(intensity, fill, color3.getFill());
    }

    /* JADX INFO: compiled from: DualToneHandler.kt */
    @Metadata(bv = {1, 0, 3}, d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\f\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\b\u0082\b\u0018\u00002\u00020\u0001B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003¢\u0006\u0002\u0010\u0006J\t\u0010\u000b\u001a\u00020\u0003HÆ\u0003J\t\u0010\f\u001a\u00020\u0003HÆ\u0003J\t\u0010\r\u001a\u00020\u0003HÆ\u0003J'\u0010\u000e\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\u000f\u001a\u00020\u00102\b\u0010\u0011\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0012\u001a\u00020\u0003HÖ\u0001J\t\u0010\u0013\u001a\u00020\u0014HÖ\u0001R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\bR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\b¨\u0006\u0015"}, d2 = {"Lcom/android/systemui/DualToneHandler$Color;", "", "single", "", "background", "fill", "(III)V", "getBackground", "()I", "getFill", "getSingle", "component1", "component2", "component3", "copy", "equals", "", NotificationStatisticUtil.NOTIFICATION_POSITION_OTHER, "hashCode", "toString", "", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
    private static final /* data */ class Color {
        private final int background;
        private final int fill;
        private final int single;

        @NotNull
        public static /* synthetic */ Color copy$default(Color color2, int i, int i2, int i3, int i4, Object obj) {
            if ((i4 & 1) != 0) {
                i = color2.single;
            }
            if ((i4 & 2) != 0) {
                i2 = color2.background;
            }
            if ((i4 & 4) != 0) {
                i3 = color2.fill;
            }
            return color2.copy(i, i2, i3);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final int getSingle() {
            return this.single;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final int getBackground() {
            return this.background;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final int getFill() {
            return this.fill;
        }

        @NotNull
        public final Color copy(int single, int background, int fill) {
            return new Color(single, background, fill);
        }

        public boolean equals(@Nullable Object other) {
            if (this != other) {
                if (other instanceof Color) {
                    Color color2 = (Color) other;
                    if (this.single == color2.single) {
                        if (this.background == color2.background) {
                            if (this.fill == color2.fill) {
                            }
                        }
                    }
                }
                return false;
            }
            return true;
        }

        public int hashCode() {
            return (((Integer.hashCode(this.single) * 31) + Integer.hashCode(this.background)) * 31) + Integer.hashCode(this.fill);
        }

        @NotNull
        public String toString() {
            return "Color(single=" + this.single + ", background=" + this.background + ", fill=" + this.fill + NavigationBarInflaterView.KEY_CODE_END;
        }

        public Color(int i, int i2, int i3) {
            this.single = i;
            this.background = i2;
            this.fill = i3;
        }

        public final int getBackground() {
            return this.background;
        }

        public final int getFill() {
            return this.fill;
        }

        public final int getSingle() {
            return this.single;
        }
    }
}
