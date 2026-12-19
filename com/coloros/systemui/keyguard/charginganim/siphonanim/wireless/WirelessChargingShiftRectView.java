package com.coloros.systemui.keyguard.charginganim.siphonanim.wireless;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import com.android.systemui.R;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class WirelessChargingShiftRectView extends View {
    private static final int INTERVAL_WIDTH = 15;
    private static final int SHIFT_RECT_VIEW_HEIGHT = 1443;
    private static final int SHIFT_RECT_VIEW_MARGIN_TOP = 447;
    private int mShiftRectBottom;
    private int mShiftRectLeft;
    private int mShiftRectRight;
    private int mShiftRectTop;
    private Map<String, ArrayList<Integer>> mShiftRectViewParas;

    public WirelessChargingShiftRectView(Context context) {
        super(context);
        this.mShiftRectViewParas = new HashMap();
        initValue();
    }

    public WirelessChargingShiftRectView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mShiftRectViewParas = new HashMap();
        initValue();
    }

    private void initValue() {
        ArrayList<Integer> arrayList = new ArrayList<>();
        arrayList.add(Integer.valueOf(SHIFT_RECT_VIEW_MARGIN_TOP));
        arrayList.add(Integer.valueOf(SHIFT_RECT_VIEW_HEIGHT));
        this.mShiftRectViewParas.put("10", arrayList);
        this.mShiftRectLeft = getResources().getDimensionPixelOffset(R.dimen.wireless_charging_shift_rect_view_left);
        this.mShiftRectTop = this.mShiftRectViewParas.get("10").get(0).intValue();
        this.mShiftRectRight = KeyguardUtils.getKeyguardUtils(this.mContext).getRealScreenWidth() - this.mShiftRectLeft;
        this.mShiftRectBottom = this.mShiftRectTop + this.mShiftRectViewParas.get("10").get(1).intValue();
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        drawShiftRect(canvas);
    }

    private void drawShiftRect(Canvas canvas) {
        Paint paint = new Paint();
        paint.setColor(-1);
        paint.setAntiAlias(true);
        paint.setStyle(Paint.Style.STROKE);
        paint.setPathEffect(new DashPathEffect(new float[]{15.0f, 15.0f}, 0.0f));
        canvas.drawRect(this.mShiftRectLeft, this.mShiftRectTop, this.mShiftRectRight, this.mShiftRectBottom, paint);
    }
}
