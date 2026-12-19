package color.support.v7.widget.cardview;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import androidx.annotation.RequiresApi;
import com.color.support.util.ColorRoundRectUtil;

/* JADX INFO: loaded from: classes.dex */
@RequiresApi(17)
class CardViewApi17Impl extends CardViewBaseImpl {
    CardViewApi17Impl() {
    }

    @Override // color.support.v7.widget.cardview.CardViewBaseImpl, color.support.v7.widget.cardview.CardViewImpl
    public void initStatic() {
        RoundRectDrawableWithShadow.sRoundRectHelper = new RoundRectDrawableWithShadow.RoundRectHelper() { // from class: color.support.v7.widget.cardview.CardViewApi17Impl.1
            @Override // color.support.v7.widget.cardview.RoundRectDrawableWithShadow.RoundRectHelper
            public void drawRoundRect(Canvas canvas, RectF rectF, float f, Paint paint) {
                canvas.drawPath(ColorRoundRectUtil.getInstance().getPath(rectF, f), paint);
            }
        };
    }
}
