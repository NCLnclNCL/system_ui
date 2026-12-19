package com.android.systemui.statusbar;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Point;
import android.graphics.Rect;
import android.renderscript.Allocation;
import android.renderscript.Element;
import android.renderscript.RenderScript;
import android.renderscript.ScriptIntrinsicBlur;
import android.util.MathUtils;
import androidx.palette.graphics.Palette;
import com.android.internal.graphics.ColorUtils;
import com.android.systemui.statusbar.notification.MediaNotificationProcessor;
import javax.inject.Inject;
import javax.inject.Singleton;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

/* JADX INFO: compiled from: MediaArtworkProcessor.kt */
/* JADX INFO: loaded from: classes2.dex */
@Singleton
@Metadata(bv = {1, 0, 3}, d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0007\u0018\u00002\u00020\u0001B\u0007\b\u0007¢\u0006\u0002\u0010\u0002J\u0006\u0010\u0007\u001a\u00020\bJ\u0016\u0010\t\u001a\u00020\u00042\u0006\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\u0004R\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lcom/android/systemui/statusbar/MediaArtworkProcessor;", "", "()V", "mArtworkCache", "Landroid/graphics/Bitmap;", "mTmpSize", "Landroid/graphics/Point;", "clearCache", "", "processArtwork", "context", "Landroid/content/Context;", "artwork", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
public final class MediaArtworkProcessor {
    private Bitmap mArtworkCache;
    private final Point mTmpSize = new Point();

    @Inject
    public MediaArtworkProcessor() {
    }

    @NotNull
    public final Bitmap processArtwork(@NotNull Context context, @NotNull Bitmap artwork) {
        Intrinsics.checkParameterIsNotNull(context, "context");
        Intrinsics.checkParameterIsNotNull(artwork, "artwork");
        Bitmap bitmap = this.mArtworkCache;
        if (bitmap != null) {
            if (bitmap == null) {
                Intrinsics.throwNpe();
            }
            return bitmap;
        }
        context.getDisplay().getSize(this.mTmpSize);
        RenderScript renderScriptCreate = RenderScript.create(context);
        Rect rect = new Rect(0, 0, artwork.getWidth(), artwork.getHeight());
        MathUtils.fitRect(rect, Math.max(this.mTmpSize.x / 6, this.mTmpSize.y / 6));
        Bitmap inBitmap = Bitmap.createScaledBitmap(artwork, rect.width(), rect.height(), true);
        Intrinsics.checkExpressionValueIsNotNull(inBitmap, "inBitmap");
        if (inBitmap.getConfig() != Bitmap.Config.ARGB_8888) {
            Bitmap bitmapCopy = inBitmap.copy(Bitmap.Config.ARGB_8888, false);
            inBitmap.recycle();
            inBitmap = bitmapCopy;
        }
        Allocation allocationCreateFromBitmap = Allocation.createFromBitmap(renderScriptCreate, inBitmap, Allocation.MipmapControl.MIPMAP_NONE, 2);
        Intrinsics.checkExpressionValueIsNotNull(inBitmap, "inBitmap");
        Bitmap outBitmap = Bitmap.createBitmap(inBitmap.getWidth(), inBitmap.getHeight(), Bitmap.Config.ARGB_8888);
        Allocation allocationCreateFromBitmap2 = Allocation.createFromBitmap(renderScriptCreate, outBitmap);
        ScriptIntrinsicBlur scriptIntrinsicBlurCreate = ScriptIntrinsicBlur.create(renderScriptCreate, Element.U8_4(renderScriptCreate));
        scriptIntrinsicBlurCreate.setRadius(25.0f);
        scriptIntrinsicBlurCreate.setInput(allocationCreateFromBitmap);
        scriptIntrinsicBlurCreate.forEach(allocationCreateFromBitmap2);
        allocationCreateFromBitmap2.copyTo(outBitmap);
        Palette.Swatch swatch = MediaNotificationProcessor.findBackgroundSwatch(artwork);
        allocationCreateFromBitmap.destroy();
        allocationCreateFromBitmap2.destroy();
        inBitmap.recycle();
        scriptIntrinsicBlurCreate.destroy();
        Canvas canvas = new Canvas(outBitmap);
        Intrinsics.checkExpressionValueIsNotNull(swatch, "swatch");
        canvas.drawColor(ColorUtils.setAlphaComponent(swatch.getRgb(), 178));
        Intrinsics.checkExpressionValueIsNotNull(outBitmap, "outBitmap");
        return outBitmap;
    }

    public final void clearCache() {
        Bitmap bitmap = this.mArtworkCache;
        if (bitmap != null) {
            bitmap.recycle();
        }
        this.mArtworkCache = (Bitmap) null;
    }
}
