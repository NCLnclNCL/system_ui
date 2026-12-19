package com.coloros.systemui.keyguard.view;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.drawable.AnimationDrawable;
import android.graphics.drawable.Drawable;
import android.support.annotation.NonNull;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/* JADX INFO: loaded from: classes2.dex */
public class SyncLoadingDrawableDecorator implements ColorAnimationDrawable.ColorAnimationDrawableDecorator {
    private static final float SCALE_TO_HALF = 0.5f;
    private static final int SMOOTH_THRESHOLD = 3;
    private static final String TAG = "SyncLoadingDrawableDecorator";
    protected AnimationDrawable mAnimationDrawable;
    protected Context mContext;
    protected int mHeight;
    protected ColorAnimationDrawable.Options mOptions;
    private Paint mPaint;
    protected SyncLoadingDrawableItem mPreviousDrawable;
    protected int mWidth;
    protected ArrayList<SyncLoadingDrawableItem> mItems = new ArrayList<>();
    protected int mBlendColor = 0;
    private BitmapFactory.Options mLessBitmapOptions = new BitmapFactory.Options();
    private ThreadPoolExecutor mDecodePool = new ThreadPoolExecutor(4, 4, 60, TimeUnit.SECONDS, new ArrayBlockingQueue(4), new ThreadPoolExecutor.CallerRunsPolicy());
    private int mSkipDraw = 0;

    public void updateCache(SyncLoadingDrawableItem syncLoadingDrawableItem) {
    }

    static /* synthetic */ int access$008(SyncLoadingDrawableDecorator syncLoadingDrawableDecorator) {
        int i = syncLoadingDrawableDecorator.mSkipDraw;
        syncLoadingDrawableDecorator.mSkipDraw = i + 1;
        return i;
    }

    public SyncLoadingDrawableDecorator(Context context, @NonNull ColorAnimationDrawable.Options options, AnimationDrawable animationDrawable) {
        int skipFrameNum;
        this.mContext = context;
        this.mAnimationDrawable = animationDrawable;
        this.mOptions = options;
        String name = options.getName();
        int frames = options.getFrames();
        int duration = options.getDuration();
        boolean zIsReverse = options.isReverse();
        animationDrawable.setOneShot(options.isOneshot());
        if (duration <= 16) {
            skipFrameNum = getSkipFrameNum() + 1;
            duration *= skipFrameNum;
        } else {
            skipFrameNum = 1;
        }
        Resources resources = context.getResources();
        String packageName = context.getPackageName();
        if (zIsReverse) {
            for (int i = frames - 1; i >= 0; i -= skipFrameNum) {
                int identifier = resources.getIdentifier(name + '_' + i, "drawable", packageName);
                if (identifier > 0) {
                    addDrawableFrame(resources, identifier, duration);
                } else {
                    KgdLogUtil.normal(TAG, "cannot find drawable " + name + '_' + i);
                }
            }
        } else {
            for (int i2 = 0; i2 < frames; i2 += skipFrameNum) {
                int identifier2 = resources.getIdentifier(name + '_' + i2, "drawable", packageName);
                if (identifier2 > 0) {
                    addDrawableFrame(resources, identifier2, duration);
                } else {
                    KgdLogUtil.normal(TAG, "cannot find drawable " + name + '_' + i2);
                }
            }
        }
        if (this.mItems.size() > 0 && this.mItems.get(0) != null) {
            this.mItems.get(0).updateParameters();
        }
        this.mLessBitmapOptions.inPreferredConfig = Bitmap.Config.RGB_565;
        this.mDecodePool.allowCoreThreadTimeOut(true);
    }

    private int getSkipFrameNum() {
        return KeyguardFeatureOption.isHighFramePlatform() ? 0 : 1;
    }

    @Override // com.coloros.systemui.keyguard.view.ColorAnimationDrawable.ColorAnimationDrawableDecorator
    public void addDrawableFrame(Resources resources, int i, int i2) {
        SyncLoadingDrawableItem syncLoadingDrawableItem = new SyncLoadingDrawableItem(i, i2);
        this.mItems.add(syncLoadingDrawableItem);
        this.mAnimationDrawable.addFrame(syncLoadingDrawableItem, i2);
    }

    @Override // com.coloros.systemui.keyguard.view.ColorAnimationDrawable.ColorAnimationDrawableDecorator
    public void onStart() {
        this.mSkipDraw = 0;
    }

    @Override // com.coloros.systemui.keyguard.view.ColorAnimationDrawable.ColorAnimationDrawableDecorator
    public void onStop() {
        Iterator<SyncLoadingDrawableItem> it = this.mItems.iterator();
        while (it.hasNext()) {
            it.next().release();
        }
    }

    public class SyncLoadingDrawableItem extends Drawable {
        private Bitmap mBitmap;
        private int mDuration;
        private int mResId;

        @Override // android.graphics.drawable.Drawable
        public int getOpacity() {
            return -3;
        }

        @Override // android.graphics.drawable.Drawable
        public void setAlpha(int i) {
        }

        @Override // android.graphics.drawable.Drawable
        public void setBounds(int i, int i2, int i3, int i4) {
        }

        @Override // android.graphics.drawable.Drawable
        public void setColorFilter(ColorFilter colorFilter) {
        }

        @Override // android.graphics.drawable.Drawable
        public void setDither(boolean z) {
        }

        @Override // android.graphics.drawable.Drawable
        public void setFilterBitmap(boolean z) {
        }

        public SyncLoadingDrawableItem(SyncLoadingDrawableDecorator syncLoadingDrawableDecorator, int i) {
            this(i, 32);
        }

        public SyncLoadingDrawableItem(int i, int i2) {
            this.mResId = i;
            this.mDuration = i2;
        }

        private boolean bitmapAvailable() {
            Bitmap bitmap = this.mBitmap;
            return (bitmap == null || bitmap.isRecycled()) ? false : true;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void decodeBitmap() {
            if (SyncLoadingDrawableDecorator.this.mSkipDraw > 3) {
                this.mBitmap = BitmapFactory.decodeResource(SyncLoadingDrawableDecorator.this.mContext.getResources(), this.mResId, SyncLoadingDrawableDecorator.this.mLessBitmapOptions);
            } else {
                this.mBitmap = BitmapFactory.decodeResource(SyncLoadingDrawableDecorator.this.mContext.getResources(), this.mResId);
            }
        }

        public void update(boolean z) {
            if (bitmapAvailable()) {
                return;
            }
            if (z) {
                SyncLoadingDrawableDecorator.this.mDecodePool.submit(new Runnable() { // from class: com.coloros.systemui.keyguard.view.-$$Lambda$SyncLoadingDrawableDecorator$SyncLoadingDrawableItem$j3oZ0WZKkmrAyITqRsAZM3dGgTs
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.decodeBitmap();
                    }
                });
            } else {
                decodeBitmap();
            }
        }

        public void release() {
            Bitmap bitmap = this.mBitmap;
            if (bitmap != null) {
                bitmap.recycle();
                this.mBitmap = null;
            }
        }

        public void updateParameters() {
            if (this.mBitmap == null) {
                this.mBitmap = BitmapFactory.decodeResource(SyncLoadingDrawableDecorator.this.mContext.getResources(), this.mResId);
            }
            Bitmap bitmap = this.mBitmap;
            if (bitmap != null) {
                SyncLoadingDrawableDecorator.this.mWidth = bitmap.getWidth();
                SyncLoadingDrawableDecorator.this.mHeight = this.mBitmap.getHeight();
            }
        }

        @Override // android.graphics.drawable.Drawable
        public void draw(@NonNull Canvas canvas) {
            Bitmap availableBitmap;
            if (bitmapAvailable()) {
                availableBitmap = null;
            } else {
                availableBitmap = getAvailableBitmap();
                SyncLoadingDrawableDecorator.access$008(SyncLoadingDrawableDecorator.this);
                if (this.mDuration <= 16) {
                    return;
                }
            }
            if (SyncLoadingDrawableDecorator.this.mPaint == null) {
                SyncLoadingDrawableDecorator.this.mPaint = new Paint();
                SyncLoadingDrawableDecorator.this.mPaint.setAntiAlias(true);
            }
            if (this.mBitmap == null && availableBitmap == null) {
                SyncLoadingDrawableDecorator.this.updateCache(this);
                return;
            }
            SyncLoadingDrawableDecorator.this.mPaint.setColorFilter(SyncLoadingDrawableDecorator.this.mAnimationDrawable.getColorFilter());
            float scaleRate = SyncLoadingDrawableDecorator.this.mOptions.getScaleRate();
            if (scaleRate != 1.0f) {
                canvas.save();
                canvas.scale(scaleRate, scaleRate, SyncLoadingDrawableDecorator.this.mWidth * 0.5f, SyncLoadingDrawableDecorator.this.mHeight * 0.5f);
            }
            SyncLoadingDrawableDecorator.this.mPaint.setAlpha(SyncLoadingDrawableDecorator.this.mOptions.getAlpha());
            Bitmap bitmap = this.mBitmap;
            if (bitmap != null) {
                availableBitmap = bitmap;
            }
            canvas.drawBitmap(availableBitmap, 0.0f, 0.0f, SyncLoadingDrawableDecorator.this.mPaint);
            if (scaleRate != 1.0f) {
                canvas.restore();
            }
            SyncLoadingDrawableDecorator.this.updateCache(this);
            if (SyncLoadingDrawableDecorator.this.mItems.indexOf(this) != SyncLoadingDrawableDecorator.this.mItems.size() - 1 || SyncLoadingDrawableDecorator.this.mAnimationDrawable == null) {
                return;
            }
            ((ColorAnimationDrawable) SyncLoadingDrawableDecorator.this.mAnimationDrawable).notifyAnimationDrawableEnd();
        }

        private Bitmap getAvailableBitmap() {
            for (int iIndexOf = SyncLoadingDrawableDecorator.this.mItems.indexOf(this); iIndexOf >= 0; iIndexOf--) {
                SyncLoadingDrawableItem syncLoadingDrawableItem = SyncLoadingDrawableDecorator.this.mItems.get(iIndexOf);
                if (syncLoadingDrawableItem != null && syncLoadingDrawableItem.bitmapAvailable()) {
                    return syncLoadingDrawableItem.mBitmap;
                }
            }
            return null;
        }

        @Override // android.graphics.drawable.Drawable
        public int getIntrinsicWidth() {
            return SyncLoadingDrawableDecorator.this.mWidth;
        }

        @Override // android.graphics.drawable.Drawable
        public int getIntrinsicHeight() {
            return SyncLoadingDrawableDecorator.this.mHeight;
        }

        @Override // android.graphics.drawable.Drawable
        public int getMinimumWidth() {
            return getIntrinsicWidth();
        }

        @Override // android.graphics.drawable.Drawable
        public int getMinimumHeight() {
            return getIntrinsicHeight();
        }
    }
}
