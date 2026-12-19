package com.android.systemui.assist.ui;

import android.animation.ArgbEvaluator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.util.Log;
import android.util.MathUtils;
import android.view.ContextThemeWrapper;
import android.view.View;
import com.android.settingslib.Utils;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.statusbar.NavigationBarController;
import com.android.systemui.statusbar.phone.NavigationBarFragment;
import com.android.systemui.statusbar.phone.NavigationBarTransitions;
import com.coloros.common.feature.ColorOSFeatureOption;
import java.util.ArrayList;
import java.util.Iterator;

/* JADX INFO: loaded from: classes2.dex */
public class InvocationLightsView extends View implements NavigationBarTransitions.DarkIntensityListener {
    private static final int LIGHT_HEIGHT_DP = 3;
    private static final float MINIMUM_CORNER_RATIO = 0.6f;
    private static final String TAG = "InvocationLightsView";
    protected final ArrayList<EdgeLight> mAssistInvocationLights;
    private final int mDarkColor;
    protected final PerimeterPathGuide mGuide;
    private final int mLightColor;
    private final Paint mPaint;
    private final Path mPath;
    private boolean mRegistered;
    private int[] mScreenLocation;
    private final int mStrokeWidth;
    private boolean mUseNavBarColor;
    private final int mViewHeight;

    public InvocationLightsView(Context context) {
        this(context, null);
    }

    public InvocationLightsView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public InvocationLightsView(Context context, AttributeSet attributeSet, int i) {
        this(context, attributeSet, i, 0);
    }

    public InvocationLightsView(Context context, AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i, i2);
        this.mAssistInvocationLights = new ArrayList<>();
        this.mPaint = new Paint();
        this.mPath = new Path();
        this.mScreenLocation = new int[2];
        this.mRegistered = false;
        this.mUseNavBarColor = true;
        this.mStrokeWidth = DisplayUtils.convertDpToPx(3.0f, context);
        this.mPaint.setStrokeWidth(this.mStrokeWidth);
        this.mPaint.setStyle(Paint.Style.STROKE);
        this.mPaint.setStrokeJoin(Paint.Join.MITER);
        this.mPaint.setAntiAlias(true);
        this.mGuide = new PerimeterPathGuide(context, createCornerPathRenderer(context), this.mStrokeWidth / 2, DisplayUtils.getWidth(context), DisplayUtils.getHeight(context));
        int cornerRadiusBottom = DisplayUtils.getCornerRadiusBottom(context);
        int cornerRadiusTop = DisplayUtils.getCornerRadiusTop(context);
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mViewHeight = 94;
        } else {
            this.mViewHeight = Math.max(cornerRadiusBottom, cornerRadiusTop);
        }
        int themeAttr = Utils.getThemeAttr(this.mContext, R.attr.darkIconTheme);
        ContextThemeWrapper contextThemeWrapper = new ContextThemeWrapper(this.mContext, Utils.getThemeAttr(this.mContext, R.attr.lightIconTheme));
        ContextThemeWrapper contextThemeWrapper2 = new ContextThemeWrapper(this.mContext, themeAttr);
        this.mLightColor = Utils.getColorAttrDefaultColor(contextThemeWrapper, R.attr.singleToneColor);
        this.mDarkColor = Utils.getColorAttrDefaultColor(contextThemeWrapper2, R.attr.singleToneColor);
        for (int i3 = 0; i3 < 4; i3++) {
            this.mAssistInvocationLights.add(new EdgeLight(0, 0.0f, 0.0f));
        }
    }

    public void onInvocationProgress(float f) {
        if (f == 0.0f) {
            setVisibility(8);
        } else {
            attemptRegisterNavBarListener();
            float regionWidth = this.mGuide.getRegionWidth(PerimeterPathGuide.Region.BOTTOM_LEFT);
            float f2 = 0.6f * regionWidth;
            float f3 = (regionWidth - f2) / 2.0f;
            float fLerp = MathUtils.lerp(f2 / 2.0f, this.mGuide.getRegionWidth(PerimeterPathGuide.Region.BOTTOM) / 4.0f, f);
            float f4 = 1.0f - f;
            float f5 = ((-regionWidth) + f3) * f4;
            float regionWidth2 = this.mGuide.getRegionWidth(PerimeterPathGuide.Region.BOTTOM) + ((regionWidth - f3) * f4);
            setLight(0, f5, fLerp);
            setLight(1, f5 + fLerp, fLerp);
            setLight(2, regionWidth2 - (2.0f * fLerp), fLerp);
            setLight(3, regionWidth2 - fLerp, fLerp);
            setVisibility(0);
        }
        invalidate();
    }

    public void hide() {
        setVisibility(8);
        Iterator<EdgeLight> it = this.mAssistInvocationLights.iterator();
        while (it.hasNext()) {
            it.next().setLength(0.0f);
        }
        attemptUnregisterNavBarListener();
    }

    public void setColors(Integer num) {
        if (num == null) {
            this.mUseNavBarColor = true;
            this.mPaint.setStrokeCap(Paint.Cap.BUTT);
            attemptRegisterNavBarListener();
            return;
        }
        setColors(num.intValue(), num.intValue(), num.intValue(), num.intValue());
    }

    public void setColors(int i, int i2, int i3, int i4) {
        this.mUseNavBarColor = false;
        attemptUnregisterNavBarListener();
        this.mAssistInvocationLights.get(0).setColor(i);
        this.mAssistInvocationLights.get(1).setColor(i2);
        this.mAssistInvocationLights.get(2).setColor(i3);
        this.mAssistInvocationLights.get(3).setColor(i4);
    }

    @Override // com.android.systemui.statusbar.phone.NavigationBarTransitions.DarkIntensityListener
    /* JADX INFO: renamed from: onDarkIntensity */
    public void lambda$onDarkIntensity$7$ScreenDecorations(float f) {
        updateDarkness(f);
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        getLayoutParams().height = this.mViewHeight;
        requestLayout();
    }

    @Override // android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        super.onLayout(z, i, i2, i3, i4);
        this.mGuide.setRotation(getContext().getDisplay().getRotation());
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        getLocationOnScreen(this.mScreenLocation);
        int[] iArr = this.mScreenLocation;
        canvas.translate(-iArr[0], -iArr[1]);
        if (this.mUseNavBarColor) {
            Iterator<EdgeLight> it = this.mAssistInvocationLights.iterator();
            while (it.hasNext()) {
                renderLight(it.next(), canvas);
            }
        } else {
            this.mPaint.setStrokeCap(Paint.Cap.ROUND);
            renderLight(this.mAssistInvocationLights.get(0), canvas);
            renderLight(this.mAssistInvocationLights.get(3), canvas);
            this.mPaint.setStrokeCap(Paint.Cap.BUTT);
            renderLight(this.mAssistInvocationLights.get(1), canvas);
            renderLight(this.mAssistInvocationLights.get(2), canvas);
        }
    }

    protected void setLight(int i, float f, float f2) {
        if (i < 0 || i >= 4) {
            Log.w(TAG, "invalid invocation light index: " + i);
        }
        this.mAssistInvocationLights.get(i).setOffset(f);
        this.mAssistInvocationLights.get(i).setLength(f2);
    }

    protected CornerPathRenderer createCornerPathRenderer(Context context) {
        return new CircularCornerPathRenderer(DisplayUtils.getCornerRadiusBottom(context), DisplayUtils.getCornerRadiusTop(context), DisplayUtils.getWidth(context), DisplayUtils.getHeight(context));
    }

    protected void updateDarkness(float f) {
        if (this.mUseNavBarColor) {
            int iIntValue = ((Integer) ArgbEvaluator.getInstance().evaluate(f, Integer.valueOf(this.mLightColor), Integer.valueOf(this.mDarkColor))).intValue();
            Iterator<EdgeLight> it = this.mAssistInvocationLights.iterator();
            while (it.hasNext()) {
                it.next().setColor(iIntValue);
            }
            invalidate();
        }
    }

    private void renderLight(EdgeLight edgeLight, Canvas canvas) {
        this.mGuide.strokeSegment(this.mPath, edgeLight.getOffset(), edgeLight.getOffset() + edgeLight.getLength());
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mPaint.setColor(-1);
        } else {
            this.mPaint.setColor(edgeLight.getColor());
        }
        canvas.drawPath(this.mPath, this.mPaint);
    }

    private void attemptRegisterNavBarListener() {
        NavigationBarController navigationBarController;
        NavigationBarFragment defaultNavigationBarFragment;
        if (this.mRegistered || (navigationBarController = (NavigationBarController) Dependency.get(NavigationBarController.class)) == null || (defaultNavigationBarFragment = navigationBarController.getDefaultNavigationBarFragment()) == null) {
            return;
        }
        updateDarkness(defaultNavigationBarFragment.getBarTransitions().addDarkIntensityListener(this));
        this.mRegistered = true;
    }

    private void attemptUnregisterNavBarListener() {
        NavigationBarController navigationBarController;
        NavigationBarFragment defaultNavigationBarFragment;
        if (!this.mRegistered || (navigationBarController = (NavigationBarController) Dependency.get(NavigationBarController.class)) == null || (defaultNavigationBarFragment = navigationBarController.getDefaultNavigationBarFragment()) == null) {
            return;
        }
        defaultNavigationBarFragment.getBarTransitions().removeDarkIntensityListener(this);
        this.mRegistered = false;
    }
}
