package color.support.design.widget;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Point;
import android.graphics.Rect;
import android.view.View;
import androidx.core.math.MathUtils;
import androidx.core.view.ViewCompat;

/* JADX INFO: loaded from: classes.dex */
public class DividerHelper {
    private static final int DIVIDER_MARGIN = 24;
    private static final int DIVIDER_MAX_HEIGHT = 3;
    private static final int DIVIDER_MIN_HEIGHT = 1;
    private float mCurrentRange;
    private int mDividerBackgroundColor;
    private int mDividerColor;
    private int mDividerCurrentHeight;
    private int mDividerMargin;
    private int mDividerMaxHeight;
    private int mDividerMinHeight;
    private Point mEndPoint;
    private boolean mIsDrawDivider;
    private Paint mPaint;
    private Point mStartPoint;
    private View mView;
    public static final int DIVIDER_COLOR = Color.argb(16, 0, 0, 0);
    public static final int DIVIDER_BACKGROUND_COLOR = Color.argb(16, 255, 255, 255);

    public DividerHelper(View view) {
        this.mView = view;
        float f = view.getContext().getResources().getDisplayMetrics().density;
        this.mDividerMaxHeight = Math.round(3.0f * f);
        this.mDividerMinHeight = Math.round(1.0f * f);
        this.mDividerCurrentHeight = this.mDividerMaxHeight;
        this.mDividerColor = DIVIDER_COLOR;
        this.mDividerBackgroundColor = DIVIDER_BACKGROUND_COLOR;
        this.mDividerMargin = Math.round(f * 24.0f);
        this.mPaint = new Paint();
        this.mCurrentRange = 0.0f;
        this.mStartPoint = new Point();
        this.mEndPoint = new Point();
    }

    public void draw(Canvas canvas) {
        if (this.mIsDrawDivider) {
            updateDrawPosition(canvas);
            this.mPaint.setStyle(Paint.Style.STROKE);
            this.mPaint.setStrokeWidth(this.mDividerCurrentHeight);
            this.mPaint.setColor(this.mDividerBackgroundColor);
            Path path = new Path();
            path.moveTo(this.mView.getLeft(), this.mStartPoint.y);
            path.lineTo(this.mView.getRight(), this.mEndPoint.y);
            canvas.drawPath(path, this.mPaint);
            Path path2 = new Path();
            this.mPaint.setColor(this.mDividerColor);
            path2.moveTo(this.mStartPoint.x, this.mStartPoint.y);
            path2.lineTo(this.mEndPoint.x, this.mEndPoint.y);
            canvas.drawPath(path2, this.mPaint);
        }
    }

    private void updateDrawPosition(Canvas canvas) {
        this.mStartPoint.x = Math.round(this.mDividerMargin * (1.0f - this.mCurrentRange));
        Rect rect = new Rect();
        this.mView.getLocalVisibleRect(rect);
        this.mStartPoint.y = rect.bottom - (this.mDividerCurrentHeight / 2);
        this.mEndPoint.x = Math.round(this.mView.getMeasuredWidth() - (this.mDividerMargin * (1.0f - this.mCurrentRange)));
        this.mEndPoint.y = this.mStartPoint.y;
    }

    public void updateCurrentRange(float f) {
        float fClamp = MathUtils.clamp(f, 0.0f, 1.0f);
        if (this.mCurrentRange != fClamp) {
            this.mCurrentRange = fClamp;
            int i = this.mDividerMinHeight;
            this.mDividerCurrentHeight = i + Math.round((this.mDividerMaxHeight - i) * (1.0f - this.mCurrentRange));
            ViewCompat.postInvalidateOnAnimation(this.mView);
        }
    }

    public void setDividerColor(int i) {
        this.mDividerColor = i;
    }

    public void setDividerBackgroundColor(int i) {
        this.mDividerBackgroundColor = i;
    }

    public void setDividerMaxHeight(int i) {
        this.mDividerMaxHeight = i;
    }

    public int getDividerMaxHeight() {
        return this.mDividerMaxHeight;
    }

    public void setDividerMinHeight(int i) {
        this.mDividerMinHeight = i;
    }

    public int getDividerMinHeight() {
        return this.mDividerMinHeight;
    }

    public int getCurrentHeight() {
        return this.mDividerCurrentHeight;
    }

    public void setDrawDivider(boolean z) {
        this.mIsDrawDivider = z;
        ViewCompat.postInvalidateOnAnimation(this.mView);
    }

    public void setDividerMargin(int i) {
        this.mDividerMargin = i;
    }

    public int getDividerMargin() {
        return this.mDividerMargin;
    }

    public void setCurrentHeight(int i) {
        if (this.mDividerCurrentHeight != i) {
            this.mDividerCurrentHeight = i;
        }
    }
}
