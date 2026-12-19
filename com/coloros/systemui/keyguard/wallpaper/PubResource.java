package com.coloros.systemui.keyguard.wallpaper;

import android.content.Context;
import android.graphics.Bitmap;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import java.lang.ref.SoftReference;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

/* JADX INFO: loaded from: classes2.dex */
public class PubResource {
    private static final Set<SoftReference<Bitmap>> RECYCLED_BITMAPS = Collections.synchronizedSet(new HashSet(1));
    private static final int RECYCLE_BIN_SIZE = 1;
    private static final String TAG = "PubResource";

    public static void addToRecycleBin(Context context, GaussDrawable gaussDrawable) {
        synchronized (RECYCLED_BITMAPS) {
            if (RECYCLED_BITMAPS.size() >= 1) {
                KgdLogUtil.normal(TAG, "addToRecycleBin out of RECYCLED_BITMAPS size, don't add. ");
            } else if (gaussDrawable != null) {
                Bitmap src = gaussDrawable.getSrc();
                if (src != null && !src.isRecycled() && src.getWidth() == KeyguardUtils.getKeyguardUtils(context).getRealScreenWidth() && src.getHeight() == KeyguardUtils.getKeyguardUtils(context).getRealScreenHeight()) {
                    RECYCLED_BITMAPS.add(new SoftReference<>(src));
                } else if (src != null) {
                    KgdLogUtil.normal(TAG, "addToRecycleBin fail, src.isRecycled() = " + src.isRecycled());
                } else {
                    KgdLogUtil.normal(TAG, "addToRecycleBin fail, src is null ");
                }
            }
        }
    }

    public static Bitmap fetchOneFromRecycleBin() {
        Bitmap bitmap;
        synchronized (RECYCLED_BITMAPS) {
            if (RECYCLED_BITMAPS.isEmpty()) {
                bitmap = null;
            } else {
                Iterator<SoftReference<Bitmap>> it = RECYCLED_BITMAPS.iterator();
                while (it.hasNext()) {
                    bitmap = it.next().get();
                    if (bitmap != null && bitmap.isMutable()) {
                        it.remove();
                    } else {
                        it.remove();
                    }
                }
                bitmap = null;
            }
        }
        return bitmap;
    }
}
