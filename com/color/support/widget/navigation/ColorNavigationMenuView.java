package com.color.support.widget.navigation;

import android.animation.Animator;
import android.animation.ObjectAnimator;
import android.animation.TimeInterpolator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.os.Build;
import android.transition.Fade;
import android.transition.TransitionSet;
import android.util.AttributeSet;
import android.util.Property;
import android.util.SparseArray;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import androidx.appcompat.view.menu.MenuBuilder;
import androidx.appcompat.view.menu.MenuItemImpl;
import androidx.appcompat.view.menu.MenuView;
import androidx.interpolator.view.animation.FastOutSlowInInterpolator;
import color.support.v7.appcompat.R;
import com.color.support.util.ColorOrientationUtil;
import com.coloros.systemui.common.CommonConst;

/* JADX INFO: loaded from: classes2.dex */
public class ColorNavigationMenuView extends ViewGroup implements MenuView {
    protected static final long ACTIVE_ANIMATION_DURATION_MS = 100;
    private final float END_ALPHA;
    private final float START_ALPHA;
    private ColorNavigationItemView[] mButtons;
    private int mDefaultPadding;
    private Animator mEnterAnim;
    private int mItemBackgroundRes;
    private int mItemHeight;
    private ColorStateList mItemIconTint;
    private ColorStateList mItemTextColor;
    private int mItemTextSize;
    private MenuBuilder mMenu;
    private boolean mNeedTextAnim;
    private View.OnClickListener mOnClickListener;
    private int mPreOrientation;
    private ColorNavigationPresenter mPresenter;
    private int mPreviousSelectedPostion;
    private int mSelectedItemId;
    private int mSelectedItemPosition;
    private TransitionSet mSet;
    private int[] mTempChildWidths;
    private SparseArray<ItemTipBean> mTipList;

    @Override // androidx.appcompat.view.menu.MenuView
    public int getWindowAnimations() {
        return 0;
    }

    public ColorNavigationMenuView(Context context) {
        this(context, null);
    }

    public ColorNavigationMenuView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.START_ALPHA = 0.3f;
        this.END_ALPHA = 1.0f;
        this.mSelectedItemId = 0;
        this.mSelectedItemPosition = 0;
        this.mPreviousSelectedPostion = 0;
        this.mNeedTextAnim = false;
        this.mTipList = new SparseArray<>();
        this.mDefaultPadding = getResources().getDimensionPixelSize(R.dimen.color_navigation_item_padding);
        if (Build.VERSION.SDK_INT >= 19) {
            this.mSet = new TransitionSet();
            this.mSet.addTransition(new Fade());
            this.mSet.setOrdering(0);
            this.mSet.setDuration(100L);
            this.mSet.setInterpolator((TimeInterpolator) new FastOutSlowInInterpolator());
            this.mSet.addTransition(new ColorTextScale());
        }
        this.mOnClickListener = new View.OnClickListener() { // from class: com.color.support.widget.navigation.ColorNavigationMenuView.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MenuItemImpl itemData = ((ColorNavigationItemView) view).getItemData();
                if (!ColorNavigationMenuView.this.mMenu.performItemAction(itemData, ColorNavigationMenuView.this.mPresenter, 0)) {
                    itemData.setChecked(true);
                }
                if (!ColorNavigationMenuView.this.mNeedTextAnim || itemData == null || ColorNavigationMenuView.this.getSelectedItemId() == itemData.getItemId()) {
                    return;
                }
                ColorNavigationMenuView.this.startTextAnimation();
            }
        };
        this.mTempChildWidths = new int[5];
        this.mPreOrientation = ColorOrientationUtil.getRealOrientation(context);
    }

    public ColorNavigationMenuView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, R.attr.ColorNavigationViewStyle);
        this.START_ALPHA = 0.3f;
        this.END_ALPHA = 1.0f;
        this.mSelectedItemId = 0;
        this.mSelectedItemPosition = 0;
        this.mPreviousSelectedPostion = 0;
        this.mNeedTextAnim = false;
        this.mTipList = new SparseArray<>();
    }

    @Override // androidx.appcompat.view.menu.MenuView
    public void initialize(MenuBuilder menuBuilder) {
        this.mMenu = menuBuilder;
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        int size = View.MeasureSpec.getSize(i) - (this.mDefaultPadding * 2);
        int childCount = getChildCount();
        int iMakeMeasureSpec = View.MeasureSpec.makeMeasureSpec(this.mItemHeight, CommonConst.MATCH_OPPO_FREEZE_APP);
        int i3 = size / (childCount == 0 ? 1 : childCount);
        int i4 = size - (i3 * childCount);
        for (int i5 = 0; i5 < childCount; i5++) {
            int[] iArr = this.mTempChildWidths;
            iArr[i5] = i3;
            if (i4 > 0) {
                iArr[i5] = iArr[i5] + 1;
                i4--;
            }
        }
        int measuredWidth = 0;
        for (int i6 = 0; i6 < childCount; i6++) {
            View childAt = getChildAt(i6);
            if (childAt.getVisibility() != 8) {
                if (childCount == 1) {
                    int i7 = this.mDefaultPadding;
                    childAt.setPadding(i7, 0, i7, 0);
                    childAt.measure(View.MeasureSpec.makeMeasureSpec(this.mTempChildWidths[i6] + (this.mDefaultPadding * 2), CommonConst.MATCH_OPPO_FREEZE_APP), iMakeMeasureSpec);
                } else if (i6 == 0) {
                    childAt.setPadding(isRtlMode() ? 0 : this.mDefaultPadding, 0, isRtlMode() ? this.mDefaultPadding : 0, 0);
                    childAt.measure(View.MeasureSpec.makeMeasureSpec(this.mTempChildWidths[i6] + this.mDefaultPadding, CommonConst.MATCH_OPPO_FREEZE_APP), iMakeMeasureSpec);
                } else if (i6 == childCount - 1) {
                    childAt.setPadding(isRtlMode() ? this.mDefaultPadding : 0, 0, isRtlMode() ? 0 : this.mDefaultPadding, 0);
                    childAt.measure(View.MeasureSpec.makeMeasureSpec(this.mTempChildWidths[i6] + this.mDefaultPadding, CommonConst.MATCH_OPPO_FREEZE_APP), iMakeMeasureSpec);
                } else {
                    childAt.setPadding(0, 0, 0, 0);
                    childAt.measure(View.MeasureSpec.makeMeasureSpec(this.mTempChildWidths[i6], CommonConst.MATCH_OPPO_FREEZE_APP), iMakeMeasureSpec);
                }
                childAt.getLayoutParams().width = childAt.getMeasuredWidth();
                measuredWidth += childAt.getMeasuredWidth();
            }
        }
        setMeasuredDimension(View.resolveSizeAndState(measuredWidth, View.MeasureSpec.makeMeasureSpec(measuredWidth, CommonConst.MATCH_OPPO_FREEZE_APP), 0), View.resolveSizeAndState(this.mItemHeight, iMakeMeasureSpec, 0));
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        int childCount = getChildCount();
        int i5 = i3 - i;
        int i6 = i4 - i2;
        int measuredWidth = 0;
        for (int i7 = 0; i7 < childCount; i7++) {
            View childAt = getChildAt(i7);
            if (childAt.getVisibility() != 8) {
                if (isRtlMode()) {
                    int i8 = i5 - measuredWidth;
                    childAt.layout(i8 - childAt.getMeasuredWidth(), 0, i8, i6);
                } else {
                    childAt.layout(measuredWidth, 0, childAt.getMeasuredWidth() + measuredWidth, i6);
                }
                measuredWidth += childAt.getMeasuredWidth();
            }
        }
    }

    @Deprecated
    public void setIconTintList(ColorStateList colorStateList) {
        this.mItemIconTint = colorStateList;
        ColorNavigationItemView[] colorNavigationItemViewArr = this.mButtons;
        if (colorNavigationItemViewArr == null) {
            return;
        }
        for (ColorNavigationItemView colorNavigationItemView : colorNavigationItemViewArr) {
            colorNavigationItemView.setIconTintList(colorStateList);
        }
    }

    public ColorStateList getIconTintList() {
        return this.mItemIconTint;
    }

    public void setItemTextColor(ColorStateList colorStateList) {
        this.mItemTextColor = colorStateList;
        ColorNavigationItemView[] colorNavigationItemViewArr = this.mButtons;
        if (colorNavigationItemViewArr == null) {
            return;
        }
        for (ColorNavigationItemView colorNavigationItemView : colorNavigationItemViewArr) {
            colorNavigationItemView.setTextColor(colorStateList);
        }
    }

    public void setItemTextSize(int i) {
        this.mItemTextSize = i;
        ColorNavigationItemView[] colorNavigationItemViewArr = this.mButtons;
        if (colorNavigationItemViewArr == null) {
            return;
        }
        for (ColorNavigationItemView colorNavigationItemView : colorNavigationItemViewArr) {
            colorNavigationItemView.setTextSize(i);
        }
    }

    public ColorStateList getItemTextColor() {
        return this.mItemTextColor;
    }

    public void setItemBackgroundRes(int i) {
        this.mItemBackgroundRes = i;
        ColorNavigationItemView[] colorNavigationItemViewArr = this.mButtons;
        if (colorNavigationItemViewArr == null) {
            return;
        }
        for (ColorNavigationItemView colorNavigationItemView : colorNavigationItemViewArr) {
            colorNavigationItemView.setItemBackground(i);
        }
    }

    public void setItemBackgroundRes(int i, int i2) {
        this.mButtons[i2].setItemBackground(i);
    }

    public int getItemBackgroundRes() {
        return this.mItemBackgroundRes;
    }

    public void setPresenter(ColorNavigationPresenter colorNavigationPresenter) {
        this.mPresenter = colorNavigationPresenter;
    }

    public void buildMenuView() {
        int size = this.mMenu.size();
        if (size != 0) {
            removeAllViews();
        }
        if (size == 0) {
            this.mSelectedItemId = 0;
            this.mSelectedItemPosition = 0;
            this.mButtons = null;
            return;
        }
        this.mButtons = new ColorNavigationItemView[size];
        for (int i = 0; i < size; i++) {
            MenuItemImpl menuItemImpl = (MenuItemImpl) this.mMenu.getItem(i);
            if (menuItemImpl.isVisible()) {
                if (i >= 5) {
                    break;
                }
                ColorNavigationItemView newItem = getNewItem();
                this.mButtons[i] = newItem;
                newItem.setIconTintList(this.mItemIconTint);
                newItem.setTextColor(this.mItemTextColor);
                newItem.setTextSize(this.mItemTextSize);
                newItem.setItemBackground(this.mItemBackgroundRes);
                newItem.initialize(menuItemImpl, 0);
                newItem.setItemPosition(i);
                newItem.setOnClickListener(this.mOnClickListener);
                ItemTipBean itemTipBean = this.mTipList.get(menuItemImpl.getItemId());
                if (itemTipBean != null) {
                    newItem.setTipsView(itemTipBean.getTip(), itemTipBean.getTipType());
                }
                addView(newItem);
            }
        }
        this.mSelectedItemPosition = Math.min(this.mMenu.size() - 1, this.mSelectedItemPosition);
        this.mMenu.getItem(this.mSelectedItemPosition).setChecked(true);
    }

    public void updateMenuView() {
        int size = this.mMenu.size();
        if (size != this.mButtons.length) {
            buildMenuView();
            return;
        }
        int i = this.mSelectedItemId;
        for (int i2 = 0; i2 < size; i2++) {
            MenuItem item = this.mMenu.getItem(i2);
            if (item.isChecked()) {
                this.mSelectedItemId = item.getItemId();
                this.mSelectedItemPosition = i2;
            }
        }
        if (i != this.mSelectedItemId) {
            int i3 = Build.VERSION.SDK_INT;
        }
        for (int i4 = 0; i4 < size; i4++) {
            if (this.mButtons[i4] != null) {
                this.mPresenter.setUpdateSuspended(true);
                this.mButtons[i4].initialize((MenuItemImpl) this.mMenu.getItem(i4), 0);
                this.mPresenter.setUpdateSuspended(false);
            }
        }
    }

    public int getSelectedItemId() {
        return this.mSelectedItemId;
    }

    void tryRestoreSelectedItemId(int i) {
        int size = this.mMenu.size();
        for (int i2 = 0; i2 < size; i2++) {
            MenuItem item = this.mMenu.getItem(i2);
            if (i == item.getItemId()) {
                this.mSelectedItemId = i;
                this.mSelectedItemPosition = i2;
                item.setChecked(true);
                return;
            }
        }
    }

    public void setItemHeight(int i) {
        this.mItemHeight = i;
    }

    public void updateSelectPosition(MenuItem menuItem) {
        if (menuItem == null) {
            return;
        }
        this.mPreviousSelectedPostion = this.mSelectedItemPosition;
        for (int i = 0; i < this.mMenu.size(); i++) {
            if (this.mMenu.getItem(i).getItemId() == menuItem.getItemId()) {
                this.mSelectedItemPosition = i;
                return;
            }
        }
    }

    protected void setNeedTextAnim(boolean z) {
        this.mNeedTextAnim = z;
    }

    protected void setTipsView(int i, int i2) {
        MenuItem item;
        try {
            int size = this.mMenu.size();
            for (int i3 = 0; i3 < size; i3++) {
                if (i3 == this.mSelectedItemPosition && (item = this.mMenu.getItem(i3)) != null) {
                    addTipBean(item, i, i2);
                    this.mButtons[i3].setTipsView(i, i2);
                    return;
                }
            }
        } catch (Exception unused) {
        }
    }

    protected void setTipsView(int i, int i2, int i3) {
        MenuItemImpl itemData;
        if (i >= 0) {
            try {
                if (i >= this.mButtons.length || this.mButtons[i] == null || (itemData = this.mButtons[i].getItemData()) == null) {
                    return;
                }
                int size = this.mMenu.size();
                for (int i4 = 0; i4 < size; i4++) {
                    MenuItem item = this.mMenu.getItem(i4);
                    if (item != null && itemData.getItemId() == item.getItemId()) {
                        addTipBean(item, i2, i3);
                        this.mButtons[i4].setTipsView(i2, i3);
                        return;
                    }
                }
            } catch (Exception unused) {
            }
        }
    }

    protected void startEnterAnimation() {
        if (this.mEnterAnim == null) {
            this.mEnterAnim = ObjectAnimator.ofFloat(this, (Property<ColorNavigationMenuView, Float>) View.ALPHA, 0.3f, 1.0f);
            this.mEnterAnim.setInterpolator(new LinearInterpolator());
            this.mEnterAnim.setDuration(100L);
        }
        this.mEnterAnim.start();
    }

    private ColorNavigationItemView getNewItem() {
        return new ColorNavigationItemView(getContext());
    }

    private boolean isRtlMode() {
        return Build.VERSION.SDK_INT > 16 && getLayoutDirection() == 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startTextAnimation() {
        int i = this.mSelectedItemPosition;
        if (i == this.mPreviousSelectedPostion) {
            return;
        }
        this.mButtons[i].startTextEnterAnimation();
        this.mButtons[this.mPreviousSelectedPostion].startTextExitAnimation();
    }

    private void addTipBean(MenuItem menuItem, int i, int i2) {
        if (menuItem == null) {
            return;
        }
        ItemTipBean itemTipBean = this.mTipList.get(menuItem.getItemId());
        if (itemTipBean == null) {
            itemTipBean = new ItemTipBean(i, i2);
        } else {
            itemTipBean.setTip(i);
            itemTipBean.setTipType(i2);
        }
        this.mTipList.put(menuItem.getItemId(), itemTipBean);
    }

    private static class ItemTipBean {
        private int tip;
        private int tipType;

        public ItemTipBean(int i, int i2) {
            this.tip = i;
            this.tipType = i2;
        }

        public int getTip() {
            return this.tip;
        }

        public void setTip(int i) {
            this.tip = i;
        }

        public int getTipType() {
            return this.tipType;
        }

        public void setTipType(int i) {
            this.tipType = i;
        }
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        int realOrientation = ColorOrientationUtil.getRealOrientation(getContext());
        if (realOrientation != this.mPreOrientation) {
            buildMenuView();
            this.mPreOrientation = realOrientation;
        }
    }
}
