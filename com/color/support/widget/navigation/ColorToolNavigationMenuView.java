package com.color.support.widget.navigation;

import android.content.Context;
import android.content.res.Resources;
import android.util.AttributeSet;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.core.view.GravityCompat;
import color.support.v7.appcompat.R;
import com.color.support.util.ColorOrientationUtil;
import com.coloros.systemui.common.CommonConst;

/* JADX INFO: loaded from: classes2.dex */
public class ColorToolNavigationMenuView extends ColorNavigationMenuView {
    private static final int CENTER = 0;
    private static final int END = 2;
    private static final int START = 1;
    private int mDefaultPadding;
    private int mIconMarginHorizontal;
    private int mIconTopMargin;
    private int mItemHeight;
    private int mItemMinWidth;
    private int[] mTempChildWidths;

    public ColorToolNavigationMenuView(Context context) {
        this(context, null);
    }

    public ColorToolNavigationMenuView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        Resources resources = getResources();
        this.mDefaultPadding = resources.getDimensionPixelSize(R.dimen.color_tool_navigation_edge_item_padding);
        this.mTempChildWidths = new int[5];
        this.mItemMinWidth = resources.getDimensionPixelSize(R.dimen.color_tool_navigation_item_min_width);
        this.mIconMarginHorizontal = resources.getDimensionPixelSize(R.dimen.color_tool_navigation_item_icon_margin_horizontal);
        this.mIconTopMargin = resources.getDimensionPixelSize(R.dimen.color_tool_navigation_icon_margin_top);
    }

    public ColorToolNavigationMenuView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
    }

    @Override // com.color.support.widget.navigation.ColorNavigationMenuView, android.view.View
    protected void onMeasure(int i, int i2) {
        int i3;
        int i4;
        View view;
        char c;
        View view2;
        int i5;
        int i6;
        int size = View.MeasureSpec.getSize(i) - (this.mDefaultPadding * 2);
        int childCount = getChildCount();
        int i7 = this.mItemHeight;
        int i8 = CommonConst.MATCH_OPPO_FREEZE_APP;
        int iMakeMeasureSpec = View.MeasureSpec.makeMeasureSpec(i7, CommonConst.MATCH_OPPO_FREEZE_APP);
        int i9 = size / (childCount == 0 ? 1 : childCount);
        int i10 = size - (i9 * childCount);
        for (int i11 = 0; i11 < childCount; i11++) {
            int[] iArr = this.mTempChildWidths;
            iArr[i11] = i9;
            if (i10 > 0) {
                iArr[i11] = iArr[i11] + 1;
                i10--;
            }
        }
        int i12 = 5;
        int i13 = 8;
        if (ColorOrientationUtil.isPortrait(getContext())) {
            int i14 = 0;
            int measuredWidth = 0;
            while (i14 < childCount) {
                View childAt = getChildAt(i14);
                TextView textView = (TextView) childAt.findViewById(R.id.normalLable);
                RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) childAt.findViewById(R.id.icon).getLayoutParams();
                layoutParams.topMargin = this.mIconTopMargin;
                int iMeasureText = (int) textView.getPaint().measureText(textView.getText().toString());
                if (childAt.getVisibility() == i13) {
                    i5 = i14;
                    i6 = i13;
                } else {
                    if (childCount == 1) {
                        view2 = childAt;
                        i5 = i14;
                        i6 = i13;
                        setIconAlignment(layoutParams, 0);
                        setTextAlignment(iMeasureText, textView, 0);
                        int i15 = this.mDefaultPadding;
                        setPaddingAndMeasure(view2, i5, i15, i15, iMakeMeasureSpec);
                    } else if (childCount == 2 || childCount == 3) {
                        view2 = childAt;
                        i5 = i14;
                        i6 = i13;
                        if (i5 == 0) {
                            setIconAlignment(layoutParams, 1);
                            setTextAlignment(iMeasureText, textView, 1);
                            setPaddingAndMeasure(view2, i5, this.mDefaultPadding, 0, iMakeMeasureSpec);
                        } else if (i5 == childCount - 1) {
                            setIconAlignment(layoutParams, 2);
                            setTextAlignment(iMeasureText, textView, 2);
                            setPaddingAndMeasure(view2, i5, 0, this.mDefaultPadding, iMakeMeasureSpec);
                        } else {
                            setIconAlignment(layoutParams, 0);
                            setTextAlignment(iMeasureText, textView, 0);
                            setPaddingAndMeasure(view2, i5, 0, 0, iMakeMeasureSpec);
                        }
                    } else if (childCount != 4 && childCount != i12) {
                        view2 = childAt;
                        i5 = i14;
                        i6 = i13;
                    } else if (i14 == 0) {
                        setIconAlignment(layoutParams, 0);
                        setTextAlignment(iMeasureText, textView, 0);
                        view2 = childAt;
                        i5 = i14;
                        i6 = i13;
                        setPaddingAndMeasure(childAt, i14, this.mDefaultPadding, 0, iMakeMeasureSpec);
                    } else {
                        view2 = childAt;
                        i5 = i14;
                        i6 = i13;
                        if (i5 == childCount - 1) {
                            setIconAlignment(layoutParams, 0);
                            setTextAlignment(iMeasureText, textView, 0);
                            setPaddingAndMeasure(view2, i5, 0, this.mDefaultPadding, iMakeMeasureSpec);
                        } else {
                            setIconAlignment(layoutParams, 0);
                            setTextAlignment(iMeasureText, textView, 0);
                            setPaddingAndMeasure(view2, i5, 0, 0, iMakeMeasureSpec);
                        }
                    }
                    view2.getLayoutParams().width = view2.getMeasuredWidth();
                    measuredWidth += view2.getMeasuredWidth();
                }
                i14 = i5 + 1;
                i13 = i6;
                i8 = CommonConst.MATCH_OPPO_FREEZE_APP;
                i12 = 5;
            }
            i4 = i8;
            i3 = measuredWidth;
        } else {
            int measuredWidth2 = 0;
            for (int i16 = 0; i16 < childCount; i16++) {
                View childAt2 = getChildAt(i16);
                RelativeLayout relativeLayout = (RelativeLayout) childAt2.findViewById(R.id.rl_content);
                if (childAt2.getVisibility() != 8) {
                    if (childCount == 1) {
                        view = childAt2;
                        relativeLayout.setGravity(1);
                        int i17 = this.mDefaultPadding;
                        setPaddingAndMeasure(view, i16, i17, i17, iMakeMeasureSpec);
                    } else if (childCount == 2 || childCount == 3) {
                        view = childAt2;
                        if (i16 == 0) {
                            relativeLayout.setGravity(8388611);
                            setPaddingAndMeasure(view, i16, this.mDefaultPadding, 0, iMakeMeasureSpec);
                        } else if (i16 == childCount - 1) {
                            relativeLayout.setGravity(GravityCompat.END);
                            setPaddingAndMeasure(view, i16, 0, this.mDefaultPadding, iMakeMeasureSpec);
                        } else {
                            relativeLayout.setGravity(1);
                            setPaddingAndMeasure(view, i16, 0, 0, iMakeMeasureSpec);
                        }
                    } else {
                        if (childCount != 4) {
                            c = 5;
                            if (childCount != 5) {
                                view = childAt2;
                            }
                        } else {
                            c = 5;
                        }
                        relativeLayout.setGravity(1);
                        if (i16 == 0) {
                            view = childAt2;
                            setPaddingAndMeasure(childAt2, i16, this.mDefaultPadding, 0, iMakeMeasureSpec);
                        } else {
                            view = childAt2;
                            if (i16 == childCount - 1) {
                                setPaddingAndMeasure(view, i16, 0, this.mDefaultPadding, iMakeMeasureSpec);
                            } else {
                                setPaddingAndMeasure(view, i16, 0, 0, iMakeMeasureSpec);
                            }
                        }
                    }
                    view.getLayoutParams().width = view.getMeasuredWidth();
                    measuredWidth2 += view.getMeasuredWidth();
                }
            }
            i3 = measuredWidth2;
            i4 = CommonConst.MATCH_OPPO_FREEZE_APP;
        }
        setMeasuredDimension(View.resolveSizeAndState(i3, View.MeasureSpec.makeMeasureSpec(i3, i4), 0), View.resolveSizeAndState(this.mItemHeight, iMakeMeasureSpec, 0));
    }

    @Override // com.color.support.widget.navigation.ColorNavigationMenuView
    public void setItemHeight(int i) {
        this.mItemHeight = i;
    }

    private boolean isRtlMode() {
        return getLayoutDirection() == 1;
    }

    private void setIconAlignment(RelativeLayout.LayoutParams layoutParams, int i) {
        int i2;
        if (i == 1) {
            i2 = 20;
        } else {
            i2 = i == 2 ? 21 : 14;
        }
        layoutParams.addRule(i2, -1);
        if (!isRtlMode()) {
            layoutParams.leftMargin = i == 1 ? this.mIconMarginHorizontal : 0;
            layoutParams.rightMargin = i == 2 ? this.mIconMarginHorizontal : 0;
        } else {
            layoutParams.rightMargin = i == 1 ? this.mIconMarginHorizontal : 0;
            layoutParams.leftMargin = i == 2 ? this.mIconMarginHorizontal : 0;
        }
    }

    private void setPaddingAndMeasure(View view, int i, int i2, int i3, int i4) {
        view.setPadding(isRtlMode() ? i3 : i2, 0, isRtlMode() ? i2 : i3, 0);
        view.measure(View.MeasureSpec.makeMeasureSpec(this.mTempChildWidths[i] + i2 + i3, CommonConst.MATCH_OPPO_FREEZE_APP), i4);
    }

    private void setTextAlignment(int i, TextView textView, int i2) {
        int i3 = this.mItemMinWidth;
        if (i >= i3) {
            i = i3;
        }
        if (i2 == 0) {
            textView.setTextAlignment(4);
            textView.setPadding(0, 0, 0, 0);
        } else if (i2 == 1) {
            textView.setTextAlignment(5);
            textView.setPadding(isRtlMode() ? 0 : (this.mItemMinWidth - i) / 2, 0, isRtlMode() ? (this.mItemMinWidth - i) / 2 : 0, 0);
        } else {
            if (i2 != 2) {
                return;
            }
            textView.setTextAlignment(6);
            textView.setPadding(isRtlMode() ? (this.mItemMinWidth - i) / 2 : 0, 0, isRtlMode() ? 0 : (this.mItemMinWidth - i) / 2, 0);
        }
    }
}
