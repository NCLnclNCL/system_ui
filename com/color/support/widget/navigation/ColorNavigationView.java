package com.color.support.widget.navigation;

import android.R;
import android.animation.Animator;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;
import android.util.AttributeSet;
import android.util.Property;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import androidx.annotation.DrawableRes;
import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.view.SupportMenuInflater;
import androidx.appcompat.view.menu.MenuBuilder;
import androidx.appcompat.widget.TintTypedArray;
import androidx.customview.view.AbsSavedState;
import com.color.support.util.ColorChangeTextUtil;
import com.color.support.util.ColorDarkModeUtil;
import com.color.support.util.ColorOrientationUtil;

/* JADX INFO: loaded from: classes2.dex */
public class ColorNavigationView extends FrameLayout {
    private static final int[] CHECKED_STATE_SET = {R.attr.state_checked};
    private static final int[] DISABLED_STATE_SET = {-16842910};
    public static final int ENTER_ANIMATION_TYPE = 1;
    public static final int EXIT_ANIMATION_TYPE = 2;
    private static final int MENU_PRESENTER_ID = 3;
    private final float END_ALPHA;
    private final float START_ALPHA;
    private OnNavigationEnterHideListener mEndListener;
    private Animator mEnterAnimation;
    private Animator mExitAnimation;
    private final MenuBuilder mMenu;
    private MenuInflater mMenuInflater;
    private final ColorNavigationMenuView mMenuView;
    private int mNavigationType;
    private int mPreOrientation;
    private final ColorNavigationPresenter mPresenter;
    private OnNavigationItemReselectedListener mReselectedListener;
    private OnNavigationItemSelectedListener mSelectedListener;

    public interface OnNavigationEnterHideListener {
        void onAnimationEnterEnd();

        void onAnimationExitEnd();
    }

    public interface OnNavigationItemReselectedListener {
        void onNavigationItemReselected(@NonNull MenuItem menuItem);
    }

    public interface OnNavigationItemSelectedListener {
        boolean onNavigationItemSelected(@NonNull MenuItem menuItem);
    }

    public int getMaxItemCount() {
        return 5;
    }

    public ColorNavigationView(Context context) {
        this(context, null);
    }

    public ColorNavigationView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, color.support.v7.appcompat.R.attr.colorNavigationViewStyle);
    }

    public ColorNavigationView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.START_ALPHA = 0.0f;
        this.END_ALPHA = 1.0f;
        this.mPresenter = new ColorNavigationPresenter();
        setWillNotDraw(false);
        TintTypedArray tintTypedArrayObtainStyledAttributes = TintTypedArray.obtainStyledAttributes(context, attributeSet, color.support.v7.appcompat.R.styleable.ColorNavigationMenuView, i, 0);
        this.mNavigationType = tintTypedArrayObtainStyledAttributes.getInt(color.support.v7.appcompat.R.styleable.ColorNavigationMenuView_navigationType, 0);
        this.mMenu = new ColorNavigationMenu(context);
        this.mMenuView = this.mNavigationType == 0 ? new ColorToolNavigationMenuView(context) : new ColorTabNavigationMenuView(context);
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(-2, -2);
        layoutParams.gravity = 17;
        this.mMenuView.setLayoutParams(layoutParams);
        this.mPresenter.setBottomNavigationMenuView(this.mMenuView);
        this.mPresenter.setId(3);
        this.mMenuView.setPresenter(this.mPresenter);
        this.mMenu.addMenuPresenter(this.mPresenter);
        this.mPresenter.initForMenu(getContext(), this.mMenu);
        if (tintTypedArrayObtainStyledAttributes.hasValue(color.support.v7.appcompat.R.styleable.ColorNavigationMenuView_colorNaviIconTint)) {
            this.mMenuView.setIconTintList(tintTypedArrayObtainStyledAttributes.getColorStateList(color.support.v7.appcompat.R.styleable.ColorNavigationMenuView_colorNaviIconTint));
        } else {
            this.mMenuView.setIconTintList(getResources().getColorStateList(color.support.v7.appcompat.R.color.color_bottom_tool_navigation_item_selector));
        }
        if (tintTypedArrayObtainStyledAttributes.hasValue(color.support.v7.appcompat.R.styleable.ColorNavigationMenuView_colorNaviTextColor)) {
            this.mMenuView.setItemTextColor(tintTypedArrayObtainStyledAttributes.getColorStateList(color.support.v7.appcompat.R.styleable.ColorNavigationMenuView_colorNaviTextColor));
        } else {
            this.mMenuView.setItemTextColor(getResources().getColorStateList(color.support.v7.appcompat.R.color.color_bottom_tool_navigation_item_selector));
        }
        int suitableFontSize = (int) ColorChangeTextUtil.getSuitableFontSize(tintTypedArrayObtainStyledAttributes.getDimensionPixelSize(color.support.v7.appcompat.R.styleable.ColorNavigationMenuView_colorNaviTextSize, getResources().getDimensionPixelSize(color.support.v7.appcompat.R.dimen.color_navigation_item_text_size)), getResources().getConfiguration().fontScale, 2);
        int resourceId = tintTypedArrayObtainStyledAttributes.getResourceId(color.support.v7.appcompat.R.styleable.ColorNavigationMenuView_colorNaviBackground, this.mNavigationType == 0 ? color.support.v7.appcompat.R.drawable.color_bottom_tool_navigation_item_bg : 0);
        int integer = tintTypedArrayObtainStyledAttributes.getInteger(color.support.v7.appcompat.R.styleable.ColorNavigationMenuView_colorNaviTipsType, -1);
        int integer2 = tintTypedArrayObtainStyledAttributes.getInteger(color.support.v7.appcompat.R.styleable.ColorNavigationMenuView_colorNaviTipsNumber, 0);
        this.mMenuView.setItemTextSize(suitableFontSize);
        this.mPreOrientation = ColorOrientationUtil.getRealOrientation(context);
        initItemHeight(ColorOrientationUtil.isPortrait(this.mPreOrientation));
        this.mMenuView.setItemBackgroundRes(resourceId);
        if (tintTypedArrayObtainStyledAttributes.hasValue(color.support.v7.appcompat.R.styleable.ColorNavigationMenuView_colorNaviMenu)) {
            inflateMenu(tintTypedArrayObtainStyledAttributes.getResourceId(color.support.v7.appcompat.R.styleable.ColorNavigationMenuView_colorNaviMenu, 0));
            this.mMenuView.setTipsView(integer2, integer);
        }
        tintTypedArrayObtainStyledAttributes.recycle();
        addView(this.mMenuView, layoutParams);
        if (getBackground() == null) {
            if (this.mNavigationType == 0) {
                setBackgroundResource(color.support.v7.appcompat.R.drawable.color_tool_navigation_view_bg);
            } else {
                setBackgroundResource(color.support.v7.appcompat.R.drawable.color_tab_navigation_view_bg);
                addCompatibilityTopDivider(context);
            }
        }
        this.mMenu.setCallback(new MenuBuilder.Callback() { // from class: com.color.support.widget.navigation.ColorNavigationView.1
            @Override // androidx.appcompat.view.menu.MenuBuilder.Callback
            public void onMenuModeChange(MenuBuilder menuBuilder) {
            }

            @Override // androidx.appcompat.view.menu.MenuBuilder.Callback
            public boolean onMenuItemSelected(MenuBuilder menuBuilder, MenuItem menuItem) {
                if (ColorNavigationView.this.mReselectedListener == null || menuItem.getItemId() != ColorNavigationView.this.getSelectedItemId()) {
                    ColorNavigationView.this.mMenuView.updateSelectPosition(menuItem);
                    return (ColorNavigationView.this.mSelectedListener == null || ColorNavigationView.this.mSelectedListener.onNavigationItemSelected(menuItem)) ? false : true;
                }
                ColorNavigationView.this.mReselectedListener.onNavigationItemReselected(menuItem);
                return true;
            }
        });
        initAnimation();
    }

    private void initItemHeight(boolean z) {
        int dimensionPixelSize;
        if (this.mNavigationType == 0) {
            dimensionPixelSize = getResources().getDimensionPixelSize(z ? color.support.v7.appcompat.R.dimen.color_tool_navigation_item_height : color.support.v7.appcompat.R.dimen.color_tool_navigation_item_height_land);
        } else {
            dimensionPixelSize = getResources().getDimensionPixelSize(z ? color.support.v7.appcompat.R.dimen.color_navigation_item_height : color.support.v7.appcompat.R.dimen.color_navigation_item_height_land);
        }
        this.mMenuView.setItemHeight(dimensionPixelSize);
    }

    public void setOnNavigationItemSelectedListener(@Nullable OnNavigationItemSelectedListener onNavigationItemSelectedListener) {
        this.mSelectedListener = onNavigationItemSelectedListener;
    }

    public void setOnNavigationItemReselectedListener(@Nullable OnNavigationItemReselectedListener onNavigationItemReselectedListener) {
        this.mReselectedListener = onNavigationItemReselectedListener;
    }

    @NonNull
    public Menu getMenu() {
        return this.mMenu;
    }

    public void inflateMenu(int i) {
        this.mPresenter.setUpdateSuspended(true);
        if (this.mMenu.size() > 0) {
            this.mMenu.clear();
            this.mMenuView.startEnterAnimation();
        }
        getMenuInflater().inflate(i, this.mMenu);
        this.mPresenter.setUpdateSuspended(false);
        this.mPresenter.updateMenuView(true);
    }

    @Nullable
    public ColorStateList getItemIconTintList() {
        return this.mMenuView.getIconTintList();
    }

    @Deprecated
    public void setItemIconTintList(@Nullable ColorStateList colorStateList) {
        this.mMenuView.setIconTintList(colorStateList);
    }

    @Nullable
    public ColorStateList getItemTextColor() {
        return this.mMenuView.getItemTextColor();
    }

    public void setItemTextColor(@Nullable ColorStateList colorStateList) {
        this.mMenuView.setItemTextColor(colorStateList);
    }

    @DrawableRes
    public int getItemBackgroundResource() {
        return this.mMenuView.getItemBackgroundRes();
    }

    public void setItemBackgroundResource(@DrawableRes int i) {
        this.mMenuView.setItemBackgroundRes(i);
    }

    public void setItemBackgroundResource(@DrawableRes int i, int i2) {
        this.mMenuView.setItemBackgroundRes(i, i2);
    }

    @IdRes
    public int getSelectedItemId() {
        return this.mMenuView.getSelectedItemId();
    }

    public void setSelectedItemId(@IdRes int i) {
        MenuItem menuItemFindItem = this.mMenu.findItem(i);
        if (menuItemFindItem == null || this.mMenu.performItemAction(menuItemFindItem, this.mPresenter, 0)) {
            return;
        }
        menuItemFindItem.setChecked(true);
    }

    public void setAnimationType(int i) {
        if (i == 1) {
            this.mEnterAnimation.start();
        } else if (i == 2) {
            this.mExitAnimation.start();
        }
    }

    public void setTipsView(int i, int i2, int i3) {
        this.mMenuView.setTipsView(i, i2, i3);
    }

    public void setNeedTextAnim(boolean z) {
        this.mMenuView.setNeedTextAnim(z);
    }

    public void setOnAnimatorListener(OnNavigationEnterHideListener onNavigationEnterHideListener) {
        this.mEndListener = onNavigationEnterHideListener;
    }

    private void addCompatibilityTopDivider(Context context) {
        View view = new View(context);
        ColorDarkModeUtil.setForceDarkAllow(view, false);
        view.setBackgroundColor(getResources().getColor(color.support.v7.appcompat.R.color.color_navigation_divider_color));
        view.setLayoutParams(new FrameLayout.LayoutParams(-1, getResources().getDimensionPixelSize(color.support.v7.appcompat.R.dimen.color_navigation_shadow_height)));
        addView(view);
    }

    private void initAnimation() {
        this.mEnterAnimation = ObjectAnimator.ofFloat(this, (Property<ColorNavigationView, Float>) View.ALPHA, 0.0f, 1.0f);
        this.mEnterAnimation.setInterpolator(new LinearInterpolator());
        this.mEnterAnimation.setDuration(100L);
        this.mEnterAnimation.addListener(new Animator.AnimatorListener() { // from class: com.color.support.widget.navigation.ColorNavigationView.2
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                if (ColorNavigationView.this.mEndListener != null) {
                    ColorNavigationView.this.mEndListener.onAnimationEnterEnd();
                }
            }
        });
        this.mExitAnimation = ObjectAnimator.ofFloat(this, (Property<ColorNavigationView, Float>) View.ALPHA, 1.0f, 0.0f);
        this.mExitAnimation.setInterpolator(new LinearInterpolator());
        this.mExitAnimation.setDuration(100L);
        this.mExitAnimation.addListener(new Animator.AnimatorListener() { // from class: com.color.support.widget.navigation.ColorNavigationView.3
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                if (ColorNavigationView.this.mEndListener != null) {
                    ColorNavigationView.this.mEndListener.onAnimationExitEnd();
                }
            }
        });
    }

    private MenuInflater getMenuInflater() {
        if (this.mMenuInflater == null) {
            this.mMenuInflater = new SupportMenuInflater(getContext());
        }
        return this.mMenuInflater;
    }

    @Override // android.view.View
    protected Parcelable onSaveInstanceState() {
        SavedState savedState = new SavedState(super.onSaveInstanceState());
        savedState.menuPresenterState = new Bundle();
        this.mMenu.savePresenterStates(savedState.menuPresenterState);
        return savedState;
    }

    @Override // android.view.View
    protected void onRestoreInstanceState(Parcelable parcelable) {
        if (!(parcelable instanceof SavedState)) {
            super.onRestoreInstanceState(parcelable);
            return;
        }
        SavedState savedState = (SavedState) parcelable;
        super.onRestoreInstanceState(savedState.getSuperState());
        this.mMenu.restorePresenterStates(savedState.menuPresenterState);
    }

    static class SavedState extends AbsSavedState {
        public static final Parcelable.Creator<SavedState> CREATOR = new Parcelable.ClassLoaderCreator<SavedState>() { // from class: com.color.support.widget.navigation.ColorNavigationView.SavedState.1
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.ClassLoaderCreator
            public SavedState createFromParcel(Parcel parcel, ClassLoader classLoader) {
                return new SavedState(parcel, classLoader);
            }

            @Override // android.os.Parcelable.Creator
            public SavedState createFromParcel(Parcel parcel) {
                return new SavedState(parcel, null);
            }

            @Override // android.os.Parcelable.Creator
            public SavedState[] newArray(int i) {
                return new SavedState[i];
            }
        };
        Bundle menuPresenterState;

        public SavedState(Parcelable parcelable) {
            super(parcelable);
        }

        public SavedState(Parcel parcel, ClassLoader classLoader) {
            super(parcel, classLoader);
            readFromParcel(parcel, classLoader);
        }

        @Override // androidx.customview.view.AbsSavedState, android.os.Parcelable
        public void writeToParcel(@NonNull Parcel parcel, int i) {
            super.writeToParcel(parcel, i);
            parcel.writeBundle(this.menuPresenterState);
        }

        private void readFromParcel(Parcel parcel, ClassLoader classLoader) {
            this.menuPresenterState = parcel.readBundle(classLoader);
        }
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        int realOrientation = ColorOrientationUtil.getRealOrientation(getContext());
        if (this.mPreOrientation != realOrientation) {
            initItemHeight(ColorOrientationUtil.isPortrait(realOrientation));
            this.mPreOrientation = realOrientation;
        }
    }
}
