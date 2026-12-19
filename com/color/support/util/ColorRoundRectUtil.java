package com.color.support.util;

import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import androidx.annotation.MainThread;

/* JADX INFO: loaded from: classes2.dex */
@MainThread
public class ColorRoundRectUtil {
    private static ColorRoundRectUtil sInstance;
    private Path mPath = new Path();

    private ColorRoundRectUtil() {
    }

    public static ColorRoundRectUtil getInstance() {
        if (sInstance == null) {
            sInstance = new ColorRoundRectUtil();
        }
        return sInstance;
    }

    public Path getPath(Rect rect, float f) {
        return getPath(rect.left, rect.top, rect.right, rect.bottom, f);
    }

    public Path getPath(RectF rectF, float f) {
        return getPath(rectF.left, rectF.top, rectF.right, rectF.bottom, f);
    }

    public Path getPath(float f, float f2, float f3, float f4, float f5) {
        return getPath(f, f2, f3, f4, f5, true, true, true, true);
    }

    public Path getPath(float f, float f2, float f3, float f4, float f5, boolean z, boolean z2, boolean z3, boolean z4) {
        float f6;
        Path path = this.mPath;
        if (path != null) {
            path.reset();
        }
        float f7 = f5 < 0.0f ? 0.0f : f5;
        float f8 = f3 - f;
        float f9 = f4 - f2;
        float f10 = f8 / 2.0f;
        float f11 = f9 / 2.0f;
        float fMin = ((double) (f7 / Math.min(f10, f11))) > 0.5d ? 1.0f - (Math.min(1.0f, ((f7 / Math.min(f10, f11)) - 0.5f) / 0.4f) * 0.13877845f) : 1.0f;
        float fMin2 = f7 / Math.min(f10, f11) > 0.6f ? 1.0f + (Math.min(1.0f, ((f7 / Math.min(f10, f11)) - 0.6f) / 0.3f) * 0.042454004f) : 1.0f;
        this.mPath.moveTo(f + f10, f2);
        if (!z2) {
            this.mPath.lineTo(f + f8, f2);
        } else {
            float f12 = f7 / 100.0f;
            float f13 = f12 * 128.19f * fMin;
            this.mPath.lineTo(Math.max(f10, f8 - f13) + f, f2);
            float f14 = f + f8;
            float f15 = f12 * 83.62f * fMin2;
            float f16 = f12 * 67.45f;
            float f17 = f12 * 4.64f;
            float f18 = f12 * 51.16f;
            float f19 = f12 * 13.36f;
            this.mPath.cubicTo(f14 - f15, f2, f14 - f16, f2 + f17, f14 - f18, f2 + f19);
            float f20 = f12 * 34.86f;
            float f21 = f12 * 22.07f;
            this.mPath.cubicTo(f14 - f20, f2 + f21, f14 - f21, f2 + f20, f14 - f19, f2 + f18);
            this.mPath.cubicTo(f14 - f17, f2 + f16, f14, f2 + f15, f14, f2 + Math.min(f11, f13));
        }
        if (!z4) {
            this.mPath.lineTo(f + f8, f2 + f9);
            f6 = f10;
        } else {
            float f22 = f + f8;
            float f23 = f7 / 100.0f;
            float f24 = f23 * 128.19f * fMin;
            this.mPath.lineTo(f22, Math.max(f11, f9 - f24) + f2);
            float f25 = f2 + f9;
            float f26 = f23 * 83.62f * fMin2;
            float f27 = f23 * 4.64f;
            float f28 = f23 * 67.45f;
            float f29 = f23 * 13.36f;
            float f30 = f23 * 51.16f;
            this.mPath.cubicTo(f22, f25 - f26, f22 - f27, f25 - f28, f22 - f29, f25 - f30);
            float f31 = f23 * 22.07f;
            float f32 = f23 * 34.86f;
            this.mPath.cubicTo(f22 - f31, f25 - f32, f22 - f32, f25 - f31, f22 - f30, f25 - f29);
            f6 = f10;
            this.mPath.cubicTo(f22 - f28, f25 - f27, f22 - f26, f25, f + Math.max(f6, f8 - f24), f25);
        }
        if (!z3) {
            this.mPath.lineTo(f, f2 + f9);
        } else {
            float f33 = f7 / 100.0f;
            float f34 = f33 * 128.19f * fMin;
            float f35 = f2 + f9;
            this.mPath.lineTo(Math.min(f6, f34) + f, f35);
            float f36 = f33 * 83.62f * fMin2;
            float f37 = f33 * 67.45f;
            float f38 = f33 * 4.64f;
            float f39 = f33 * 51.16f;
            float f40 = f33 * 13.36f;
            this.mPath.cubicTo(f + f36, f35, f + f37, f35 - f38, f + f39, f35 - f40);
            float f41 = f33 * 34.86f;
            float f42 = f33 * 22.07f;
            this.mPath.cubicTo(f + f41, f35 - f42, f + f42, f35 - f41, f + f40, f35 - f39);
            this.mPath.cubicTo(f + f38, f35 - f37, f, f35 - f36, f, f2 + Math.max(f11, f9 - f34));
        }
        if (!z) {
            this.mPath.lineTo(f, f2);
        } else {
            float f43 = f7 / 100.0f;
            float f44 = 128.19f * f43 * fMin;
            this.mPath.lineTo(f, Math.min(f11, f44) + f2);
            float f45 = 83.62f * f43 * fMin2;
            float f46 = 4.64f * f43;
            float f47 = 67.45f * f43;
            float f48 = 13.36f * f43;
            float f49 = 51.16f * f43;
            this.mPath.cubicTo(f, f2 + f45, f + f46, f2 + f47, f + f48, f2 + f49);
            float f50 = 22.07f * f43;
            float f51 = f43 * 34.86f;
            this.mPath.cubicTo(f + f50, f2 + f51, f + f51, f2 + f50, f + f49, f2 + f48);
            this.mPath.cubicTo(f + f47, f2 + f46, f + f45, f2, Math.min(f6, f44) + f, f2);
        }
        this.mPath.close();
        return this.mPath;
    }
}
