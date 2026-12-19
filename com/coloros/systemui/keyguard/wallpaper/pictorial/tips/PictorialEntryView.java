package com.coloros.systemui.keyguard.wallpaper.pictorial.tips;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.FrameLayout;
import androidx.core.internal.view.SupportMenu;
import com.android.systemui.R;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialMediator;
import com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialMessageViewInfo;

/* JADX INFO: loaded from: classes2.dex */
public class PictorialEntryView extends PictorialTipsView {
    private static final float RED_POINT_R = 5.0f;
    private static final String TAG = "TipsView-PictorialEntryView";
    private int mEntryViewMarginRight;
    private int mEntryViewMarginTop;
    private boolean mNeedShowRedPoint;
    private Paint mPaint;
    private int[] mRedPointPadding;
    private Paint mRedPointPaint;

    private boolean isRTL() {
        return false;
    }

    public PictorialEntryView(Context context) {
        super(context);
        this.mRedPointPadding = new int[4];
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.pictorial.tips.PictorialTipsView
    protected void init(Context context) {
        KgdLogUtil.normal(TAG, "init");
        this.mPaint = new Paint();
        this.mPaint.setAntiAlias(true);
        this.mPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_OVER));
        this.mRedPointPaint = new Paint();
        this.mRedPointPaint.setAntiAlias(true);
        this.mRedPointPaint.setColor(SupportMenu.CATEGORY_MASK);
        this.mEntryViewMarginRight = getContext().getResources().getDimensionPixelSize(R.dimen.kgd_pictorial_entry_view_margin_right);
        this.mEntryViewMarginTop = getContext().getResources().getDimensionPixelSize(R.dimen.kgd_pictorial_entry_view_margin_top);
        setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.keyguard.wallpaper.pictorial.tips.-$$Lambda$PictorialEntryView$5hdC_LbudrELda_7SnqThAyi1t0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$init$0$PictorialEntryView(view);
            }
        });
        setClickable(true);
    }

    public /* synthetic */ void lambda$init$0$PictorialEntryView(View view) {
        clickEnterPreloadView();
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.pictorial.tips.PictorialTipsView
    public void updateTipsState() {
        if (isNeedShow()) {
            show();
        } else {
            hide();
        }
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.pictorial.tips.PictorialTipsView
    public boolean isNeedShow() {
        return this.mViewInfo != null && this.mViewInfo.isEntryShow() && this.mAllowState && this.mCreate;
    }

    private void clickEnterPreloadView() {
        KgdLogUtil.normal(TAG, "clickEnterPreloadView");
        if (getTranslationX() > 0.0f) {
            KgdLogUtil.normal(TAG, "clickEnterPreloadView is Translation, return");
            return;
        }
        if (this.mNeedShowRedPoint) {
            PictorialMediator.getInstance(this.mContext).notifyRedDotAlreadyShow();
        }
        makeShowRedPoint(false);
        if (this.mOnTipsListener != null) {
            this.mOnTipsListener.onClickEntry();
            markShow();
        }
        invalidate();
    }

    private void makeShowRedPoint(boolean z) {
        this.mNeedShowRedPoint = z;
    }

    @Override // android.widget.ImageView, android.view.View
    protected void onDraw(Canvas canvas) {
        float redPointMarginLeft;
        float redPointR;
        Drawable drawable = getDrawable();
        if (drawable != null && this.mNeedShowRedPoint) {
            Bitmap bitmap = ((BitmapDrawable) drawable).getBitmap();
            int width = bitmap.getWidth();
            PictorialMessageViewInfo pictorialMessageViewInfo = this.mViewInfo;
            float redPointMarginTop = RED_POINT_R;
            if (pictorialMessageViewInfo == null || this.mViewInfo.getRedPointMarginLeft() <= 0 || this.mViewInfo.getRedPointMarginTop() <= 0 || this.mViewInfo.getRedPointR() <= 0) {
                redPointMarginLeft = width - RED_POINT_R;
                redPointR = 5.0f;
            } else {
                redPointMarginLeft = this.mViewInfo.getRedPointMarginLeft();
                redPointMarginTop = this.mViewInfo.getRedPointMarginTop();
                redPointR = this.mViewInfo.getRedPointR();
            }
            int[] iArr = this.mRedPointPadding;
            canvas.drawBitmap(bitmap, iArr[0], iArr[1], this.mPaint);
            int[] iArr2 = this.mRedPointPadding;
            canvas.drawCircle(iArr2[0] + redPointMarginLeft, iArr2[1] + redPointMarginTop, redPointR, this.mRedPointPaint);
            return;
        }
        super.onDraw(canvas);
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.pictorial.tips.PictorialTipsView
    public void updateMessageViewInfo(PictorialMessageViewInfo pictorialMessageViewInfo) {
        super.updateMessageViewInfo(pictorialMessageViewInfo);
        updateLayoutParams();
        updateTipsState();
    }

    private void updateLayoutParams() {
        int i;
        int i2;
        int i3;
        int i4;
        int i5;
        int i6;
        if (this.mViewInfo == null || this.mViewInfo.getRedPointMarginLeft() <= 0 || this.mViewInfo.getRedPointMarginTop() > 0 || this.mViewInfo.getRedPointR() > 0) {
            return;
        }
        Drawable entryDrawable = this.mViewInfo.getEntryDrawable();
        if (entryDrawable == null) {
            entryDrawable = getContext().getDrawable(R.drawable.kgd_pictorial_colorui_tips);
        }
        int intrinsicWidth = entryDrawable.getIntrinsicWidth();
        int intrinsicHeight = entryDrawable.getIntrinsicHeight();
        float redPointMarginLeft = this.mViewInfo.getRedPointMarginLeft();
        float redPointMarginTop = this.mViewInfo.getRedPointMarginTop();
        float redPointR = this.mViewInfo.getRedPointR();
        int i7 = this.mEntryViewMarginTop;
        int i8 = this.mEntryViewMarginRight;
        float f = redPointMarginLeft + redPointR;
        int i9 = -2;
        if (f > intrinsicWidth) {
            int i10 = (int) f;
            int i11 = i10 - intrinsicWidth;
            i = i8 - i11;
            i4 = i11;
            i2 = i10;
            i3 = 0;
        } else if (redPointMarginLeft - redPointR < 0.0f) {
            i3 = (int) (redPointR - redPointMarginLeft);
            i2 = intrinsicWidth + i3;
            i = i8;
            i4 = 0;
        } else {
            i = i8;
            i2 = -2;
            i3 = 0;
            i4 = 0;
        }
        if (redPointMarginTop - redPointR < 0.0f) {
            i6 = (int) (redPointR - redPointMarginTop);
            i9 = intrinsicHeight + i6;
            i7 = this.mEntryViewMarginTop - i6;
            i5 = 0;
        } else {
            float f2 = redPointMarginTop + redPointR;
            if (f2 > intrinsicHeight) {
                i9 = (int) f2;
                i5 = i9 - intrinsicHeight;
                i6 = 0;
            } else {
                i5 = 0;
                i6 = 0;
            }
        }
        int[] iArr = this.mRedPointPadding;
        iArr[0] = i3;
        iArr[1] = i6;
        iArr[2] = i4;
        iArr[3] = i5;
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(i2, i9);
        layoutParams.gravity = (isRTL() ? 3 : 5) | 48;
        int i12 = isRTL() ? i : 0;
        if (isRTL()) {
            i = 0;
        }
        layoutParams.setMargins(i12, i7, i, 0);
        setImageDrawable(entryDrawable);
        setLayoutParams(layoutParams);
    }

    private void show() {
        if (this.mShow) {
            return;
        }
        setVisibility(0);
        setAlpha(1.0f);
        makeShowRedPoint(this.mViewInfo.isRedDotShow());
        invalidate();
        if (this.mViewInfo.isEntryShow() && this.mAllowState && this.mViewInfo.isRedDotShow()) {
            PictorialMediator.getInstance(this.mContext).statisticEntryIconUsers();
        }
        this.mShow = true;
    }

    private void hide() {
        if (this.mShow) {
            setVisibility(8);
            this.mShow = false;
        }
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.pictorial.tips.PictorialTipsView
    public void markShow() {
        if (getTranslationX() >= 0.0f || !this.mNeedShowRedPoint) {
            return;
        }
        PictorialMediator.getInstance(this.mContext).notifyRedDotAlreadyShow();
        this.mNeedShowRedPoint = false;
    }
}
