package androidx.core.graphics;

import android.graphics.Point;
import android.graphics.PointF;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

/* JADX INFO: compiled from: Point.kt */
/* JADX INFO: loaded from: classes.dex */
@Metadata(bv = {1, 0, 2}, d1 = {"\u0000\u0016\n\u0000\n\u0002\u0010\b\n\u0002\u0018\u0002\n\u0002\u0010\u0007\n\u0002\u0018\u0002\n\u0002\b\t\u001a\r\u0010\u0000\u001a\u00020\u0001*\u00020\u0002H\u0086\n\u001a\r\u0010\u0000\u001a\u00020\u0003*\u00020\u0004H\u0086\n\u001a\r\u0010\u0005\u001a\u00020\u0001*\u00020\u0002H\u0086\n\u001a\r\u0010\u0005\u001a\u00020\u0003*\u00020\u0004H\u0086\n\u001a\u0015\u0010\u0006\u001a\u00020\u0002*\u00020\u00022\u0006\u0010\u0007\u001a\u00020\u0002H\u0086\n\u001a\u0015\u0010\u0006\u001a\u00020\u0002*\u00020\u00022\u0006\u0010\b\u001a\u00020\u0001H\u0086\n\u001a\u0015\u0010\u0006\u001a\u00020\u0004*\u00020\u00042\u0006\u0010\u0007\u001a\u00020\u0004H\u0086\n\u001a\u0015\u0010\u0006\u001a\u00020\u0004*\u00020\u00042\u0006\u0010\b\u001a\u00020\u0003H\u0086\n\u001a\u0015\u0010\t\u001a\u00020\u0002*\u00020\u00022\u0006\u0010\u0007\u001a\u00020\u0002H\u0086\n\u001a\u0015\u0010\t\u001a\u00020\u0002*\u00020\u00022\u0006\u0010\b\u001a\u00020\u0001H\u0086\n\u001a\u0015\u0010\t\u001a\u00020\u0004*\u00020\u00042\u0006\u0010\u0007\u001a\u00020\u0004H\u0086\n\u001a\u0015\u0010\t\u001a\u00020\u0004*\u00020\u00042\u0006\u0010\b\u001a\u00020\u0003H\u0086\n\u001a\r\u0010\n\u001a\u00020\u0002*\u00020\u0004H\u0086\b\u001a\r\u0010\u000b\u001a\u00020\u0004*\u00020\u0002H\u0086\b\u001a\r\u0010\f\u001a\u00020\u0002*\u00020\u0002H\u0086\n\u001a\r\u0010\f\u001a\u00020\u0004*\u00020\u0004H\u0086\n¨\u0006\r"}, d2 = {"component1", "", "Landroid/graphics/Point;", "", "Landroid/graphics/PointF;", "component2", "minus", "p", "xy", "plus", "toPoint", "toPointF", "unaryMinus", "core-ktx_release"}, k = 2, mv = {1, 1, 10})
public final class PointKt {
    public static final int component1(@NotNull Point receiver) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        return receiver.x;
    }

    public static final int component2(@NotNull Point receiver) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        return receiver.y;
    }

    public static final float component1(@NotNull PointF receiver) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        return receiver.x;
    }

    public static final float component2(@NotNull PointF receiver) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        return receiver.y;
    }

    @NotNull
    public static final Point plus(@NotNull Point receiver, @NotNull Point p) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        Intrinsics.checkParameterIsNotNull(p, "p");
        Point point = new Point(receiver.x, receiver.y);
        point.offset(p.x, p.y);
        return point;
    }

    @NotNull
    public static final PointF plus(@NotNull PointF receiver, @NotNull PointF p) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        Intrinsics.checkParameterIsNotNull(p, "p");
        PointF pointF = new PointF(receiver.x, receiver.y);
        pointF.offset(p.x, p.y);
        return pointF;
    }

    @NotNull
    public static final Point plus(@NotNull Point receiver, int i) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        Point point = new Point(receiver.x, receiver.y);
        point.offset(i, i);
        return point;
    }

    @NotNull
    public static final PointF plus(@NotNull PointF receiver, float f) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        PointF pointF = new PointF(receiver.x, receiver.y);
        pointF.offset(f, f);
        return pointF;
    }

    @NotNull
    public static final Point minus(@NotNull Point receiver, @NotNull Point p) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        Intrinsics.checkParameterIsNotNull(p, "p");
        Point point = new Point(receiver.x, receiver.y);
        point.offset(-p.x, -p.y);
        return point;
    }

    @NotNull
    public static final PointF minus(@NotNull PointF receiver, @NotNull PointF p) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        Intrinsics.checkParameterIsNotNull(p, "p");
        PointF pointF = new PointF(receiver.x, receiver.y);
        pointF.offset(-p.x, -p.y);
        return pointF;
    }

    @NotNull
    public static final Point minus(@NotNull Point receiver, int i) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        Point point = new Point(receiver.x, receiver.y);
        int i2 = -i;
        point.offset(i2, i2);
        return point;
    }

    @NotNull
    public static final PointF minus(@NotNull PointF receiver, float f) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        PointF pointF = new PointF(receiver.x, receiver.y);
        float f2 = -f;
        pointF.offset(f2, f2);
        return pointF;
    }

    @NotNull
    public static final Point unaryMinus(@NotNull Point receiver) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        return new Point(-receiver.x, -receiver.y);
    }

    @NotNull
    public static final PointF unaryMinus(@NotNull PointF receiver) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        return new PointF(-receiver.x, -receiver.y);
    }

    @NotNull
    public static final PointF toPointF(@NotNull Point receiver) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        return new PointF(receiver);
    }

    @NotNull
    public static final Point toPoint(@NotNull PointF receiver) {
        Intrinsics.checkParameterIsNotNull(receiver, "$receiver");
        return new Point((int) receiver.x, (int) receiver.y);
    }
}
