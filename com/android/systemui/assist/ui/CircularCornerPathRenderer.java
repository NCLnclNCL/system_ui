package com.android.systemui.assist.ui;

import android.graphics.Path;

/* JADX INFO: loaded from: classes2.dex */
public final class CircularCornerPathRenderer extends CornerPathRenderer {
    private final int mCornerRadiusBottom;
    private final int mCornerRadiusTop;
    private final int mHeight;
    private final Path mPath = new Path();
    private final int mWidth;

    public CircularCornerPathRenderer(int i, int i2, int i3, int i4) {
        this.mCornerRadiusBottom = i;
        this.mCornerRadiusTop = i2;
        this.mHeight = i4;
        this.mWidth = i3;
    }

    /* JADX INFO: renamed from: com.android.systemui.assist.ui.CircularCornerPathRenderer$1, reason: invalid class name */
    static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$com$android$systemui$assist$ui$CornerPathRenderer$Corner = new int[CornerPathRenderer.Corner.values().length];

        static {
            try {
                $SwitchMap$com$android$systemui$assist$ui$CornerPathRenderer$Corner[CornerPathRenderer.Corner.BOTTOM_LEFT.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$android$systemui$assist$ui$CornerPathRenderer$Corner[CornerPathRenderer.Corner.BOTTOM_RIGHT.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$android$systemui$assist$ui$CornerPathRenderer$Corner[CornerPathRenderer.Corner.TOP_RIGHT.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$com$android$systemui$assist$ui$CornerPathRenderer$Corner[CornerPathRenderer.Corner.TOP_LEFT.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
        }
    }

    @Override // com.android.systemui.assist.ui.CornerPathRenderer
    public Path getCornerPath(CornerPathRenderer.Corner corner) {
        this.mPath.reset();
        int i = AnonymousClass1.$SwitchMap$com$android$systemui$assist$ui$CornerPathRenderer$Corner[corner.ordinal()];
        if (i == 1) {
            this.mPath.moveTo(0.0f, this.mHeight - this.mCornerRadiusBottom);
            Path path = this.mPath;
            int i2 = this.mHeight;
            int i3 = this.mCornerRadiusBottom;
            path.arcTo(0.0f, i2 - (i3 * 2), i3 * 2, i2, 180.0f, -90.0f, true);
        } else if (i == 2) {
            this.mPath.moveTo(this.mWidth - this.mCornerRadiusBottom, this.mHeight);
            Path path2 = this.mPath;
            int i4 = this.mWidth;
            int i5 = this.mCornerRadiusBottom;
            int i6 = this.mHeight;
            path2.arcTo(i4 - (i5 * 2), i6 - (i5 * 2), i4, i6, 90.0f, -90.0f, true);
        } else if (i == 3) {
            this.mPath.moveTo(this.mWidth, this.mCornerRadiusTop);
            Path path3 = this.mPath;
            int i7 = this.mWidth;
            int i8 = this.mCornerRadiusTop;
            path3.arcTo(i7 - (i8 * 2), 0.0f, i7, i8 * 2, 0.0f, -90.0f, true);
        } else if (i == 4) {
            this.mPath.moveTo(this.mCornerRadiusTop, 0.0f);
            Path path4 = this.mPath;
            int i9 = this.mCornerRadiusTop;
            path4.arcTo(0.0f, 0.0f, i9 * 2, i9 * 2, 270.0f, -90.0f, true);
        }
        return this.mPath;
    }
}
