package androidx.core.graphics;

import android.annotation.SuppressLint;
import android.graphics.Matrix;
import android.graphics.Point;
import android.graphics.PointF;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Region;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

/* JADX INFO: compiled from: Rect.kt */
/* JADX INFO: loaded from: classes.dex */
@Metadata(bv = {1, 0, 2}, d1 = {"\u0000<\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\u0010\u0007\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u0002\u001a\u0015\u0010\u0000\u001a\u00020\u0001*\u00020\u00012\u0006\u0010\u0002\u001a\u00020\u0001H\u0087\f\u001a\u0015\u0010\u0000\u001a\u00020\u0003*\u00020\u00032\u0006\u0010\u0002\u001a\u00020\u0003H\u0087\f\u001a\r\u0010\u0004\u001a\u00020\u0005*\u00020\u0001H\u0086\n\u001a\r\u0010\u0004\u001a\u00020\u0006*\u00020\u0003H\u0086\n\u001a\r\u0010\u0007\u001a\u00020\u0005*\u00020\u0001H\u0086\n\u001a\r\u0010\u0007\u001a\u00020\u0006*\u00020\u0003H\u0086\n\u001a\r\u0010\b\u001a\u00020\u0005*\u00020\u0001H\u0086\n\u001a\r\u0010\b\u001a\u00020\u0006*\u00020\u0003H\u0086\n\u001a\r\u0010\t\u001a\u00020\u0005*\u00020\u0001H\u0086\n\u001a\r\u0010\t\u001a\u00020\u0006*\u00020\u0003H\u0086\n\u001a\u0015\u0010\n\u001a\u00020\u000b*\u00020\u00012\u0006\u0010\f\u001a\u00020\rH\u0086\n\u001a\u0015\u0010\n\u001a\u00020\u000b*\u00020\u00032\u0006\u0010\f\u001a\u00020\u000eH\u0086\n\u001a\u0015\u0010\u000f\u001a\u00020\u0001*\u00020\u00012\u0006\u0010\u0010\u001a\u00020\rH\u0086\n\u001a\u0015\u0010\u000f\u001a\u00020\u0011*\u00020\u00012\u0006\u0010\u0002\u001a\u00020\u0001H\u0086\n\u001a\u0015\u0010\u000f\u001a\u00020\u0001*\u00020\u00012\u0006\u0010\u0010\u001a\u00020\u0005H\u0086\n\u001a\u0015\u0010\u000f\u001a\u00020\u0003*\u00020\u00032\u0006\u0010\u0010\u001a\u00020\u000eH\u0086\n\u001a\u0015\u0010\u000f\u001a\u00020\u0011*\u00020\u00032\u0006\u0010\u0002\u001a\u00020\u0003H\u0086\n\u001a\u0015\u0010\u000f\u001a\u00020\u0003*\u00020\u00032\u0006\u0010\u0010\u001a\u00020\u0006H\u0086\n\u001a\u0015\u0010\u0012\u001a\u00020\u0001*\u00020\u00012\u0006\u0010\u0002\u001a\u00020\u0001H\u0086\f\u001a\u0015\u0010\u0012\u001a\u00020\u0003*\u00020\u00032\u0006\u0010\u0002\u001a\u00020\u0003H\u0086\f\u001a\u0015\u0010\u0013\u001a\u00020\u0001*\u00020\u00012\u0006\u0010\u0010\u001a\u00020\rH\u0086\n\u001a\u0015\u0010\u0013\u001a\u00020\u0001*\u00020\u00012\u0006\u0010\u0002\u001a\u00020\u0001H\u0086\n\u001a\u0015\u0010\u0013\u001a\u00020\u0001*\u00020\u00012\u0006\u0010\u0010\u001a\u00020\u0005H\u0086\n\u001a\u0015\u0010\u0013\u001a\u00020\u0003*\u00020\u00032\u0006\u0010\u0010\u001a\u00020\u000eH\u0086\n\u001a\u0015\u0010\u0013\u001a\u00020\u0003*\u00020\u00032\u0006\u0010\u0002\u001a\u00020\u0003H\u0086\n\u001a\u0015\u0010\u0013\u001a\u00020\u0003*\u00020\u00032\u0006\u0010\u0010\u001a\u00020\u0006H\u0086\n\u001a\r\u0010\u0014\u001a\u00020\u0001*\u00020\u0003H\u0086\b\u001a\r\u0010\u0015\u001a\u00020\u0003*\u00020\u0001H\u0086\b\u001a\r\u0010\u0016\u001a\u00020\u0011*\u00020\u0001H\u0086\b\u001a\r\u0010\u0016\u001a\u00020\u0011*\u00020\u0003H\u0086\b\u001a\u0015\u0010\u0017\u001a\u00020\u0003*\u00020\u00032\u0006\u0010\u0018\u001a\u00020\u0019H\u0086\b\u001a\u0015\u0010\u001a\u001a\u00020\u0011*\u00020\u00012\u0006\u0010\u0002\u001a\u00020\u0001H\u0086\f\u001a\u0015\u0010\u001a\u001a\u00020\u0011*\u00020\u00032\u0006\u0010\u0002\u001a\u00020\u0003H\u0086\f¨\u0006\u001b"}, d2 = {"and", "Landroid/graphics/Rect;", "r", "Landroid/graphics/RectF;", "component1", "", "", "component2", "component3", "component4", "contains", "", "p", "Landroid/graphics/Point;", "Landroid/graphics/PointF;", "minus", "xy", "Landroid/graphics/Region;", "or", "plus", "toRect", "toRectF", "toRegion", "transform", "m", "Landroid/graphics/Matrix;", "xor", "core-ktx_release"}, k = 2, mv = {1, 1, 10})
public final class RectKt {
    public static final int component1(@NotNull Rect receiver) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        return receiver.left;
    }

    public static final int component2(@NotNull Rect receiver) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        return receiver.top;
    }

    public static final int component3(@NotNull Rect receiver) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        return receiver.right;
    }

    public static final int component4(@NotNull Rect receiver) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        return receiver.bottom;
    }

    public static final float component1(@NotNull RectF receiver) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        return receiver.left;
    }

    public static final float component2(@NotNull RectF receiver) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        return receiver.top;
    }

    public static final float component3(@NotNull RectF receiver) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        return receiver.right;
    }

    public static final float component4(@NotNull RectF receiver) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        return receiver.bottom;
    }

    @NotNull
    public static final Rect plus(@NotNull Rect receiver, @NotNull Rect r) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        Intrinsics.checkParameterIsNotNull(r, "r");
        Rect rect = new Rect(receiver);
        rect.union(r);
        return rect;
    }

    @NotNull
    public static final RectF plus(@NotNull RectF receiver, @NotNull RectF r) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        Intrinsics.checkParameterIsNotNull(r, "r");
        RectF rectF = new RectF(receiver);
        rectF.union(r);
        return rectF;
    }

    @NotNull
    public static final Rect plus(@NotNull Rect receiver, int i) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        Rect rect = new Rect(receiver);
        rect.offset(i, i);
        return rect;
    }

    @NotNull
    public static final RectF plus(@NotNull RectF receiver, float f) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        RectF rectF = new RectF(receiver);
        rectF.offset(f, f);
        return rectF;
    }

    @NotNull
    public static final Rect plus(@NotNull Rect receiver, @NotNull Point xy) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        Intrinsics.checkParameterIsNotNull(xy, "xy");
        Rect rect = new Rect(receiver);
        rect.offset(xy.x, xy.y);
        return rect;
    }

    @NotNull
    public static final RectF plus(@NotNull RectF receiver, @NotNull PointF xy) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        Intrinsics.checkParameterIsNotNull(xy, "xy");
        RectF rectF = new RectF(receiver);
        rectF.offset(xy.x, xy.y);
        return rectF;
    }

    @NotNull
    public static final Region minus(@NotNull Rect receiver, @NotNull Rect r) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        Intrinsics.checkParameterIsNotNull(r, "r");
        Region region = new Region(receiver);
        region.op(r, Region.Op.DIFFERENCE);
        return region;
    }

    @NotNull
    public static final Region minus(@NotNull RectF receiver, @NotNull RectF r) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        Intrinsics.checkParameterIsNotNull(r, "r");
        Rect rect = new Rect();
        receiver.roundOut(rect);
        Region region = new Region(rect);
        Rect rect2 = new Rect();
        r.roundOut(rect2);
        region.op(rect2, Region.Op.DIFFERENCE);
        return region;
    }

    @NotNull
    public static final Rect minus(@NotNull Rect receiver, int i) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        Rect rect = new Rect(receiver);
        int i2 = -i;
        rect.offset(i2, i2);
        return rect;
    }

    @NotNull
    public static final RectF minus(@NotNull RectF receiver, float f) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        RectF rectF = new RectF(receiver);
        float f2 = -f;
        rectF.offset(f2, f2);
        return rectF;
    }

    @NotNull
    public static final Rect minus(@NotNull Rect receiver, @NotNull Point xy) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        Intrinsics.checkParameterIsNotNull(xy, "xy");
        Rect rect = new Rect(receiver);
        rect.offset(-xy.x, -xy.y);
        return rect;
    }

    @NotNull
    public static final RectF minus(@NotNull RectF receiver, @NotNull PointF xy) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        Intrinsics.checkParameterIsNotNull(xy, "xy");
        RectF rectF = new RectF(receiver);
        rectF.offset(-xy.x, -xy.y);
        return rectF;
    }

    @SuppressLint({"CheckResult"})
    @NotNull
    public static final Rect and(@NotNull Rect receiver, @NotNull Rect r) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        Intrinsics.checkParameterIsNotNull(r, "r");
        Rect rect = new Rect(receiver);
        rect.intersect(r);
        return rect;
    }

    @SuppressLint({"CheckResult"})
    @NotNull
    public static final RectF and(@NotNull RectF receiver, @NotNull RectF r) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        Intrinsics.checkParameterIsNotNull(r, "r");
        RectF rectF = new RectF(receiver);
        rectF.intersect(r);
        return rectF;
    }

    @NotNull
    public static final Region xor(@NotNull Rect receiver, @NotNull Rect r) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        Intrinsics.checkParameterIsNotNull(r, "r");
        Region region = new Region(receiver);
        region.op(r, Region.Op.XOR);
        return region;
    }

    @NotNull
    public static final Region xor(@NotNull RectF receiver, @NotNull RectF r) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        Intrinsics.checkParameterIsNotNull(r, "r");
        Rect rect = new Rect();
        receiver.roundOut(rect);
        Region region = new Region(rect);
        Rect rect2 = new Rect();
        r.roundOut(rect2);
        region.op(rect2, Region.Op.XOR);
        return region;
    }

    public static final boolean contains(@NotNull Rect receiver, @NotNull Point p) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        Intrinsics.checkParameterIsNotNull(p, "p");
        return receiver.contains(p.x, p.y);
    }

    public static final boolean contains(@NotNull RectF receiver, @NotNull PointF p) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        Intrinsics.checkParameterIsNotNull(p, "p");
        return receiver.contains(p.x, p.y);
    }

    @NotNull
    public static final RectF toRectF(@NotNull Rect receiver) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        return new RectF(receiver);
    }

    @NotNull
    public static final Rect toRect(@NotNull RectF receiver) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        Rect rect = new Rect();
        receiver.roundOut(rect);
        return rect;
    }

    @NotNull
    public static final Region toRegion(@NotNull Rect receiver) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        return new Region(receiver);
    }

    @NotNull
    public static final Region toRegion(@NotNull RectF receiver) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        Rect rect = new Rect();
        receiver.roundOut(rect);
        return new Region(rect);
    }

    @NotNull
    public static final RectF transform(@NotNull RectF receiver, @NotNull Matrix m) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        Intrinsics.checkParameterIsNotNull(m, "m");
        m.mapRect(receiver);
        return receiver;
    }

    @NotNull
    public static final Rect or(@NotNull Rect receiver, @NotNull Rect r) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        Intrinsics.checkParameterIsNotNull(r, "r");
        Rect rect = new Rect(receiver);
        rect.union(r);
        return rect;
    }

    @NotNull
    public static final RectF or(@NotNull RectF receiver, @NotNull RectF r) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        Intrinsics.checkParameterIsNotNull(r, "r");
        RectF rectF = new RectF(receiver);
        rectF.union(r);
        return rectF;
    }
}
