package com.android.systemui.qs.tileimpl;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.graphics.Path;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.PathShape;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.text.TextUtils;
import android.util.Log;
import android.util.PathParser;
import android.view.View;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import com.android.settingslib.Utils;
import com.android.systemui.R;
import com.android.systemui.plugins.qs.QSIconView;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.ResourceUtil;
import com.coloros.systemui.qs.qstileimpl.QSTileTouchAnim;

/* JADX INFO: loaded from: classes2.dex */
public class QSTileBaseView extends com.android.systemui.plugins.qs.QSTileView {
    private static final int ICON_MASK_ID = ResourceUtil.android_string_config_icon_mask;
    private static final String TAG = "QSTileBaseView";
    private String mAccessibilityClass;
    private final ImageView mBg;
    private int mBgSize;
    private int mCircleColor;
    private boolean mClicked;
    private boolean mCollapsedView;
    private final int mColorActive;
    private final int mColorDisabled;
    private final int mColorInactive;
    private final H mHandler;
    protected QSIconView mIcon;
    private final FrameLayout mIconFrame;
    private final int[] mLocInScreen;
    protected RippleDrawable mRipple;
    private boolean mShowRippleEffect;
    private Drawable mTileBackground;
    private boolean mTileState;
    private QSTileTouchAnim mTouchAnim;

    @Override // android.view.View
    public boolean hasOverlappingRendering() {
        return false;
    }

    public QSTileBaseView(Context context, QSIconView qSIconView) {
        this(context, qSIconView, false);
    }

    public QSTileBaseView(Context context, QSIconView qSIconView, boolean z) {
        super(context);
        this.mHandler = new H();
        this.mLocInScreen = new int[2];
        this.mShowRippleEffect = true;
        context.getResources().getDimensionPixelSize(R.dimen.qs_quick_tile_padding);
        this.mIconFrame = new FrameLayout(context);
        int dimensionPixelSize = context.getResources().getDimensionPixelSize(R.dimen.qs_quick_tile_size);
        addView(this.mIconFrame, new LinearLayout.LayoutParams(dimensionPixelSize, dimensionPixelSize));
        this.mBg = new ImageView(getContext());
        if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
            ShapeDrawable shapeDrawable = new ShapeDrawable(new PathShape(new Path(PathParser.createPathFromPathData(context.getResources().getString(ICON_MASK_ID))), 100.0f, 100.0f));
            shapeDrawable.setTintList(ColorStateList.valueOf(0));
            int dimensionPixelSize2 = context.getResources().getDimensionPixelSize(R.dimen.qs_tile_background_size);
            shapeDrawable.setIntrinsicHeight(dimensionPixelSize2);
            shapeDrawable.setIntrinsicWidth(dimensionPixelSize2);
            this.mBg.setImageDrawable(shapeDrawable);
            FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(dimensionPixelSize2, dimensionPixelSize2, 17);
            this.mIconFrame.addView(this.mBg, layoutParams);
            this.mBg.setLayoutParams(layoutParams);
        } else {
            int dimensionPixelSize3 = context.getResources().getDimensionPixelSize(R.dimen.qs_tile_background_size);
            this.mBg.setImageDrawable(this.mContext.getDrawable(R.drawable.status_bar_qs_tile_bg_inactive));
            FrameLayout.LayoutParams layoutParams2 = new FrameLayout.LayoutParams(dimensionPixelSize3, dimensionPixelSize3, 17);
            this.mIconFrame.addView(this.mBg, layoutParams2);
            this.mBg.setLayoutParams(layoutParams2);
            this.mTouchAnim = new QSTileTouchAnim();
            this.mTouchAnim.initTouchAnim(this);
        }
        this.mIcon = qSIconView;
        this.mIconFrame.addView(this.mIcon, new FrameLayout.LayoutParams(-2, -2, 17));
        this.mIconFrame.setClipChildren(false);
        this.mIconFrame.setClipToPadding(false);
        if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
            this.mTileBackground = newTileBackground();
            Drawable drawable = this.mTileBackground;
            if (drawable instanceof RippleDrawable) {
                setRipple((RippleDrawable) drawable);
            }
            setImportantForAccessibility(1);
            setBackground(this.mTileBackground);
        }
        this.mColorActive = Utils.getColorAttrDefaultColor(context, android.R.attr.colorAccent);
        this.mColorDisabled = Utils.getDisabled(context, Utils.getColorAttrDefaultColor(context, android.R.attr.textColorTertiary));
        this.mColorInactive = Utils.getColorAttrDefaultColor(context, android.R.attr.textColorSecondary);
        setPadding(0, 0, 0, 0);
        setClipChildren(false);
        setClipToPadding(false);
        this.mCollapsedView = z;
        setFocusable(true);
    }

    public View getBgCircle() {
        return this.mBg;
    }

    protected Drawable newTileBackground() {
        TypedArray typedArrayObtainStyledAttributes = getContext().obtainStyledAttributes(new int[]{android.R.attr.selectableItemBackgroundBorderless});
        Drawable drawable = typedArrayObtainStyledAttributes.getDrawable(0);
        typedArrayObtainStyledAttributes.recycle();
        return drawable;
    }

    private void setRipple(RippleDrawable rippleDrawable) {
        this.mRipple = rippleDrawable;
        if (getWidth() != 0) {
            updateRippleSize();
        }
    }

    private void updateRippleSize() {
        int measuredWidth = (this.mIconFrame.getMeasuredWidth() / 2) + this.mIconFrame.getLeft();
        int measuredHeight = (this.mIconFrame.getMeasuredHeight() / 2) + this.mIconFrame.getTop();
        int height = (int) (this.mIcon.getHeight() * 0.85f);
        this.mRipple.setHotspotBounds(measuredWidth - height, measuredHeight - height, measuredWidth + height, measuredHeight + height);
    }

    @Override // com.android.systemui.plugins.qs.QSTileView
    public void init(final QSTile qSTile) {
        init(new View.OnClickListener() { // from class: com.android.systemui.qs.tileimpl.-$$Lambda$QSTileBaseView$aVxKNvlJE7IFS8nVmOyLdAcByFA
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                qSTile.click();
            }
        }, new View.OnClickListener() { // from class: com.android.systemui.qs.tileimpl.-$$Lambda$QSTileBaseView$W9w1scJAVZm5V6Q1VB4ZO5o3C8A
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                qSTile.secondaryClick();
            }
        }, new View.OnLongClickListener() { // from class: com.android.systemui.qs.tileimpl.-$$Lambda$QSTileBaseView$STEfvGmwtIL_pMrVYwBQuK3x1jo
            @Override // android.view.View.OnLongClickListener
            public final boolean onLongClick(View view) {
                return QSTileBaseView.lambda$init$2(qSTile, view);
            }
        });
    }

    static /* synthetic */ boolean lambda$init$2(QSTile qSTile, View view) {
        qSTile.longClick();
        return true;
    }

    public void init(View.OnClickListener onClickListener, View.OnClickListener onClickListener2, View.OnLongClickListener onLongClickListener) {
        setOnClickListener(onClickListener);
        setOnLongClickListener(onLongClickListener);
    }

    @Override // android.widget.LinearLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        super.onLayout(z, i, i2, i3, i4);
        if (this.mRipple != null) {
            updateRippleSize();
        }
    }

    @Override // com.android.systemui.plugins.qs.QSTileView
    public View updateAccessibilityOrder(View view) {
        setAccessibilityTraversalAfter(view.getId());
        return this;
    }

    @Override // com.android.systemui.plugins.qs.QSTileView
    public void onStateChanged(QSTile.State state) {
        this.mHandler.obtainMessage(1, state).sendToTarget();
    }

    protected void handleStateChanged(QSTile.State state) {
        Drawable drawable;
        boolean z;
        int circleColor = getCircleColor(state.state);
        boolean zAnimationsEnabled = animationsEnabled();
        if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
            int i = this.mCircleColor;
            if (circleColor != i) {
                if (zAnimationsEnabled) {
                    ValueAnimator duration = ValueAnimator.ofArgb(i, circleColor).setDuration(350L);
                    duration.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.android.systemui.qs.tileimpl.-$$Lambda$QSTileBaseView$R4RxHhlQ5aUQCBgq0kdDEHJXn14
                        @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                        public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                            this.f$0.lambda$handleStateChanged$3$QSTileBaseView(valueAnimator);
                        }
                    });
                    duration.start();
                } else {
                    QSIconViewImpl.setTint(this.mBg, circleColor);
                }
                this.mCircleColor = circleColor;
            }
        } else {
            ImageView imageView = this.mBg;
            if (state.state == 1) {
                drawable = this.mContext.getDrawable(R.drawable.status_bar_qs_tile_bg_inactive);
            } else if (state.state == 2) {
                drawable = this.mContext.getDrawable(R.drawable.status_bar_qs_tile_bg_active);
            } else {
                drawable = this.mContext.getDrawable(R.drawable.status_bar_qs_tile_bg_unavailable);
            }
            imageView.setImageDrawable(drawable);
        }
        this.mShowRippleEffect = state.showRippleEffect;
        setClickable(state.state != 0);
        setLongClickable(state.handlesLongClick);
        this.mIcon.setIcon(state, zAnimationsEnabled);
        setContentDescription(state.contentDescription);
        this.mAccessibilityClass = state.state == 0 ? null : state.expandedAccessibilityClassName;
        if (!(state instanceof QSTile.BooleanState) || this.mTileState == (z = ((QSTile.BooleanState) state).value)) {
            return;
        }
        this.mClicked = false;
        this.mTileState = z;
    }

    public /* synthetic */ void lambda$handleStateChanged$3$QSTileBaseView(ValueAnimator valueAnimator) {
        this.mBg.setImageTintList(ColorStateList.valueOf(((Integer) valueAnimator.getAnimatedValue()).intValue()));
    }

    protected boolean animationsEnabled() {
        if (!isShown() || getAlpha() != 1.0f) {
            return false;
        }
        getLocationOnScreen(this.mLocInScreen);
        return this.mLocInScreen[1] >= (-getHeight());
    }

    private int getCircleColor(int i) {
        if (i == 0 || i == 1) {
            return this.mColorDisabled;
        }
        if (i == 2) {
            return this.mColorActive;
        }
        Log.e(TAG, "Invalid state " + i);
        return 0;
    }

    private int getCircleColor(int i, int i2) {
        if (i == 0 || i == 1) {
            return this.mColorDisabled;
        }
        if (i == 2) {
            return this.mContext.getColor(i2);
        }
        Log.e(TAG, "Invalid state " + i);
        return 0;
    }

    @Override // android.view.View
    public void setClickable(boolean z) {
        super.setClickable(z);
        setBackground((z && this.mShowRippleEffect) ? this.mRipple : null);
    }

    @Override // com.android.systemui.plugins.qs.QSTileView
    public int getDetailY() {
        return getTop() + (getHeight() / 2);
    }

    @Override // com.android.systemui.plugins.qs.QSTileView
    public QSIconView getIcon() {
        return this.mIcon;
    }

    @Override // com.android.systemui.plugins.qs.QSTileView
    public FrameLayout getIconWithBackground() {
        return this.mIconFrame;
    }

    @Override // android.view.View
    public boolean performClick() {
        this.mClicked = true;
        return super.performClick();
    }

    @Override // android.view.View
    public void onInitializeAccessibilityEvent(AccessibilityEvent accessibilityEvent) {
        boolean z;
        super.onInitializeAccessibilityEvent(accessibilityEvent);
        if (TextUtils.isEmpty(this.mAccessibilityClass)) {
            return;
        }
        accessibilityEvent.setClassName(this.mAccessibilityClass);
        if (Switch.class.getName().equals(this.mAccessibilityClass)) {
            if (this.mClicked) {
                z = !this.mTileState;
            } else {
                z = this.mTileState;
            }
            accessibilityEvent.setContentDescription(getResources().getString(z ? R.string.switch_bar_on : R.string.switch_bar_off));
            accessibilityEvent.setChecked(z);
        }
    }

    @Override // android.view.View
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo accessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(accessibilityNodeInfo);
        boolean z = false;
        accessibilityNodeInfo.setSelected(false);
        if (TextUtils.isEmpty(this.mAccessibilityClass)) {
            return;
        }
        accessibilityNodeInfo.setClassName(this.mAccessibilityClass);
        if (Switch.class.getName().equals(this.mAccessibilityClass)) {
            if (!this.mClicked) {
                z = this.mTileState;
            } else if (!this.mTileState) {
                z = true;
            }
            accessibilityNodeInfo.setText(getResources().getString(z ? R.string.switch_bar_on : R.string.switch_bar_off));
            accessibilityNodeInfo.setChecked(z);
            accessibilityNodeInfo.setCheckable(true);
            if (isLongClickable()) {
                accessibilityNodeInfo.addAction(new AccessibilityNodeInfo.AccessibilityAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_LONG_CLICK.getId(), getResources().getString(R.string.accessibility_long_click_tile)));
            }
        }
    }

    @Override // android.view.View
    public String toString() {
        StringBuilder sb = new StringBuilder(getClass().getSimpleName());
        sb.append('[');
        sb.append("locInScreen=(" + this.mLocInScreen[0] + ", " + this.mLocInScreen[1] + NavigationBarInflaterView.KEY_CODE_END);
        StringBuilder sb2 = new StringBuilder();
        sb2.append(", iconView=");
        sb2.append(this.mIcon.toString());
        sb.append(sb2.toString());
        sb.append(", tileState=" + this.mTileState);
        sb.append(NavigationBarInflaterView.SIZE_MOD_END);
        return sb.toString();
    }

    private class H extends Handler {
        private static final int STATE_CHANGED = 1;

        public H() {
            super(Looper.getMainLooper());
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message.what == 1) {
                QSTileBaseView.this.handleStateChanged((QSTile.State) message.obj);
            }
        }
    }
}
