package color.support.v7.widget;

import android.content.Context;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.TextView;
import androidx.annotation.RestrictTo;
import androidx.appcompat.view.menu.MenuBuilder;
import androidx.appcompat.view.menu.MenuItemImpl;
import androidx.appcompat.widget.ActionMenuView;
import androidx.appcompat.widget.ViewUtils;
import androidx.core.view.ViewCompat;
import color.support.v7.appcompat.R;
import com.color.support.RippleDrawableUtil;
import com.color.support.widget.popupwindow.ColorPopupListWindow;
import com.color.support.widget.popupwindow.PopupListItem;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class ColorActionMenuViewV6 extends ActionMenuView {
    private static final String EMPTY_TITLE = "";
    private static final int MAX_MENU_ITEM_COUNT = 5;
    private static final String OVER_FLOW_MENU_CLASS = "androidx.appcompat.widget.ActionMenuPresenter$OverflowMenuButton";
    private static final String TAG = "ColorActionMenuView";
    private boolean mIsSameSide;
    private int mItemSpacing;
    private MenuBuilder mMenu;
    private MenuItemImpl mMenuItem;
    private int mMenuViewPadding;
    private int mOverFlowMinWidth;
    private ArrayList mOverflowItems;
    public ColorPopupListWindow mOverflowPopup;
    private List<Class<?>> mPresenterClasses;
    private int mTextExtarPadding;

    public ColorActionMenuViewV6(Context context) {
        this(context, null);
    }

    public ColorActionMenuViewV6(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mMenu = null;
        this.mPresenterClasses = new ArrayList();
        this.mIsSameSide = true;
        this.mMenuViewPadding = 0;
        this.mMenuViewPadding = getResources().getDimensionPixelSize(R.dimen.color_actionbar_menuview_padding);
        this.mOverFlowMinWidth = getResources().getDimensionPixelSize(R.dimen.color_action_menu_item_min_width);
        this.mTextExtarPadding = getResources().getDimensionPixelSize(R.dimen.color_action_menu_text_extra_padding);
        this.mItemSpacing = getResources().getDimensionPixelSize(R.dimen.color_actionbar_menuitemview_item_spacing);
    }

    @Override // android.view.ViewGroup
    public void addView(final View view, int i, ViewGroup.LayoutParams layoutParams) {
        view.setOnLongClickListener(new View.OnLongClickListener() { // from class: color.support.v7.widget.ColorActionMenuViewV6.1
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View view2) {
                return true;
            }
        });
        view.setHapticFeedbackEnabled(false);
        view.setBackground(RippleDrawableUtil.getRippleDrawable(getContext(), R.drawable.color_toolbar_menu_bg, getResources().getDimensionPixelSize(R.dimen.color_toolbar_menu_bg_radius)));
        if (view.getClass().getName().equals(OVER_FLOW_MENU_CLASS)) {
            layoutParams.height = -1;
            view.setMinimumWidth(this.mOverFlowMinWidth);
            view.setOnTouchListener(null);
            view.setOnClickListener(new View.OnClickListener() { // from class: color.support.v7.widget.ColorActionMenuViewV6.2
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    if (ColorActionMenuViewV6.this.mOverflowPopup == null) {
                        ColorActionMenuViewV6 colorActionMenuViewV6 = ColorActionMenuViewV6.this;
                        colorActionMenuViewV6.mOverflowPopup = new ColorPopupListWindow(colorActionMenuViewV6.getContext());
                        ColorActionMenuViewV6.this.mOverflowPopup.setDismissTouchOutside(true);
                        ColorActionMenuViewV6.this.mOverflowItems = new ArrayList();
                    }
                    ColorActionMenuViewV6.this.mOverflowItems.clear();
                    if (ColorActionMenuViewV6.this.mMenu != null) {
                        for (int i2 = 0; i2 < ColorActionMenuViewV6.this.mMenu.getNonActionItems().size(); i2++) {
                            ColorActionMenuViewV6 colorActionMenuViewV7 = ColorActionMenuViewV6.this;
                            colorActionMenuViewV7.mMenuItem = colorActionMenuViewV7.mMenu.getNonActionItems().get(i2);
                            if (ColorActionMenuViewV6.this.mMenuItem.getIcon() != null) {
                                ColorActionMenuViewV6.this.mOverflowItems.add(i2, new PopupListItem(ColorActionMenuViewV6.this.mMenuItem.getIcon(), ColorActionMenuViewV6.this.mMenuItem.getTitle() != null ? ColorActionMenuViewV6.this.mMenuItem.getTitle().toString() : "", ColorActionMenuViewV6.this.mMenuItem.isEnabled()));
                            } else {
                                ColorActionMenuViewV6.this.mOverflowItems.add(i2, new PopupListItem(ColorActionMenuViewV6.this.mMenuItem.getTitle() != null ? ColorActionMenuViewV6.this.mMenuItem.getTitle().toString() : "", ColorActionMenuViewV6.this.mMenuItem.isEnabled()));
                            }
                        }
                        ColorActionMenuViewV6.this.mOverflowPopup.setItemList(ColorActionMenuViewV6.this.mOverflowItems);
                        ColorActionMenuViewV6.this.mOverflowPopup.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: color.support.v7.widget.ColorActionMenuViewV6.2.1
                            @Override // android.widget.AdapterView.OnItemClickListener
                            public void onItemClick(AdapterView<?> adapterView, View view3, int i3, long j) {
                                ColorActionMenuViewV6.this.mMenu.performItemAction(ColorActionMenuViewV6.this.mMenu.getNonActionItems().get(i3), 0);
                                ColorActionMenuViewV6.this.mOverflowPopup.dismiss();
                            }
                        });
                    }
                    ColorActionMenuViewV6.this.mOverflowPopup.show(view);
                }
            });
        }
        super.addView(view, i, layoutParams);
    }

    @Override // androidx.appcompat.widget.ActionMenuView, androidx.appcompat.widget.LinearLayoutCompat, android.view.View
    protected void onMeasure(int i, int i2) {
        if (this.mMenu == null) {
            super.onMeasure(i, i2);
            return;
        }
        this.mIsSameSide = true;
        if ((getParent() instanceof Toolbar) && ((Toolbar) getParent()).getIsTitleCenterStyle()) {
            this.mIsSameSide = false;
        }
        setPadding(0, getPaddingTop(), 0, getPaddingBottom());
        boolean z = ViewCompat.getLayoutDirection(this) == 1;
        int size = View.MeasureSpec.getSize(i);
        int size2 = View.MeasureSpec.getSize(i2);
        int iMeasureChildCollapseMargins = 0;
        for (int i3 = 0; i3 < getChildCount(); i3++) {
            iMeasureChildCollapseMargins += measureChildCollapseMargins(getChildAt(i3), i, iMeasureChildCollapseMargins, i2, 0);
        }
        if (this.mIsSameSide) {
            int childCount = getChildCount();
            if (childCount > 0) {
                int i4 = -1;
                int i5 = 0;
                for (int i6 = 0; i6 < childCount; i6++) {
                    if (getChildAt(i6).getVisibility() != 8) {
                        i5++;
                        i4 = i6;
                    }
                }
                int i7 = iMeasureChildCollapseMargins + ((i5 - 1) * this.mItemSpacing);
                if (i4 != -1) {
                    View childAt = getChildAt(i4);
                    if ((childAt instanceof TextView) && !TextUtils.isEmpty(((TextView) childAt).getText())) {
                        i7 += this.mTextExtarPadding;
                    }
                }
                size = i7;
            } else {
                size = 0;
            }
            if (z) {
                setPadding(getPaddingLeft(), getPaddingTop(), 0, getPaddingBottom());
            }
        }
        setMeasuredDimension(size, size2);
    }

    @Override // androidx.appcompat.widget.ActionMenuView, androidx.appcompat.widget.LinearLayoutCompat, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        int childCount = getChildCount();
        int i5 = 0;
        int i6 = 0;
        for (int i7 = 0; i7 < childCount; i7++) {
            if (getChildAt(i7).getVisibility() != 8) {
                i6++;
            }
        }
        if (i6 > 5) {
            super.onLayout(z, i, i2, i3, i4);
            return;
        }
        boolean zIsLayoutRtl = ViewUtils.isLayoutRtl(this);
        int i8 = (i4 - i2) / 2;
        if (this.mIsSameSide) {
            if (zIsLayoutRtl) {
                int width = getWidth() - getPaddingRight();
                while (i5 < childCount) {
                    View childAt = getChildAt(i5);
                    ActionMenuView.LayoutParams layoutParams = (ActionMenuView.LayoutParams) childAt.getLayoutParams();
                    if (childAt.getVisibility() != 8) {
                        int i9 = width - layoutParams.rightMargin;
                        int measuredWidth = childAt.getMeasuredWidth();
                        int measuredHeight = childAt.getMeasuredHeight();
                        int i10 = i8 - (measuredHeight / 2);
                        childAt.layout(i9 - measuredWidth, i10, i9, measuredHeight + i10);
                        width = i9 - ((measuredWidth + layoutParams.leftMargin) + this.mItemSpacing);
                    }
                    i5++;
                }
                return;
            }
            int paddingLeft = getPaddingLeft();
            while (i5 < childCount) {
                View childAt2 = getChildAt(i5);
                ActionMenuView.LayoutParams layoutParams2 = (ActionMenuView.LayoutParams) childAt2.getLayoutParams();
                if (childAt2.getVisibility() != 8) {
                    int i11 = paddingLeft + layoutParams2.leftMargin;
                    int measuredWidth2 = childAt2.getMeasuredWidth();
                    int measuredHeight2 = childAt2.getMeasuredHeight();
                    int i12 = i8 - (measuredHeight2 / 2);
                    childAt2.layout(i11, i12, i11 + measuredWidth2, measuredHeight2 + i12);
                    paddingLeft = i11 + measuredWidth2 + layoutParams2.rightMargin + this.mItemSpacing;
                }
                i5++;
            }
            return;
        }
        if (zIsLayoutRtl) {
            int paddingLeft2 = getPaddingLeft();
            boolean z2 = true;
            for (int i13 = childCount - 1; i13 >= 0; i13--) {
                View childAt3 = getChildAt(i13);
                ActionMenuView.LayoutParams layoutParams3 = (ActionMenuView.LayoutParams) childAt3.getLayoutParams();
                if (childAt3.getVisibility() != 8) {
                    paddingLeft2 += layoutParams3.leftMargin;
                    if (z2) {
                        if ((childAt3 instanceof TextView) && !TextUtils.isEmpty(((TextView) childAt3).getText())) {
                            paddingLeft2 += this.mTextExtarPadding;
                        }
                        z2 = false;
                    }
                    int measuredWidth3 = childAt3.getMeasuredWidth();
                    int measuredHeight3 = childAt3.getMeasuredHeight();
                    int i14 = i8 - (measuredHeight3 / 2);
                    if (i13 == 0 && i6 > 1) {
                        int width2 = ((getWidth() - getPaddingRight()) - layoutParams3.rightMargin) - measuredWidth3;
                        if ((childAt3 instanceof TextView) && !TextUtils.isEmpty(((TextView) childAt3).getText())) {
                            width2 -= this.mMenuViewPadding;
                        }
                        childAt3.layout(width2, i14, measuredWidth3 + width2, measuredHeight3 + i14);
                    } else {
                        childAt3.layout(paddingLeft2, i14, paddingLeft2 + measuredWidth3, measuredHeight3 + i14);
                        paddingLeft2 += measuredWidth3 + layoutParams3.rightMargin + this.mItemSpacing;
                    }
                }
            }
            return;
        }
        int width3 = getWidth() - getPaddingRight();
        boolean z3 = true;
        for (int i15 = childCount - 1; i15 >= 0; i15--) {
            View childAt4 = getChildAt(i15);
            ActionMenuView.LayoutParams layoutParams4 = (ActionMenuView.LayoutParams) childAt4.getLayoutParams();
            if (childAt4.getVisibility() != 8) {
                width3 -= layoutParams4.rightMargin;
                if (z3) {
                    if ((childAt4 instanceof TextView) && !TextUtils.isEmpty(((TextView) childAt4).getText())) {
                        width3 -= this.mTextExtarPadding;
                    }
                    z3 = false;
                }
                int measuredWidth4 = childAt4.getMeasuredWidth();
                int measuredHeight4 = childAt4.getMeasuredHeight();
                int i16 = i8 - (measuredHeight4 / 2);
                if (i15 == 0 && i6 > 1) {
                    int paddingLeft3 = getPaddingLeft() + layoutParams4.leftMargin;
                    if ((childAt4 instanceof TextView) && !TextUtils.isEmpty(((TextView) childAt4).getText())) {
                        paddingLeft3 += this.mMenuViewPadding;
                    }
                    childAt4.layout(paddingLeft3, i16, measuredWidth4 + paddingLeft3, measuredHeight4 + i16);
                } else {
                    childAt4.layout(width3 - measuredWidth4, i16, width3, measuredHeight4 + i16);
                    width3 -= (measuredWidth4 + layoutParams4.leftMargin) + this.mItemSpacing;
                }
            }
        }
    }

    @Override // androidx.appcompat.widget.ActionMenuView
    @RestrictTo({RestrictTo.Scope.LIBRARY_GROUP_PREFIX})
    public void setOverflowReserved(boolean z) {
        super.setOverflowReserved(z);
        ColorPopupListWindow colorPopupListWindow = this.mOverflowPopup;
        if (colorPopupListWindow == null || !colorPopupListWindow.isShowing()) {
            return;
        }
        this.mOverflowItems.clear();
        if (this.mMenu.getNonActionItems().size() == 0) {
            ((BaseAdapter) this.mOverflowPopup.getListView().getAdapter()).notifyDataSetChanged();
            this.mOverflowPopup.dismiss();
            return;
        }
        for (int i = 0; i < this.mMenu.getNonActionItems().size(); i++) {
            this.mMenuItem = this.mMenu.getNonActionItems().get(i);
            if (this.mMenuItem.getIcon() != null) {
                this.mOverflowItems.add(i, new PopupListItem(this.mMenuItem.getIcon(), this.mMenuItem.getTitle() != null ? this.mMenuItem.getTitle().toString() : "", this.mMenuItem.isEnabled()));
            } else {
                this.mOverflowItems.add(i, new PopupListItem(this.mMenuItem.getTitle() != null ? this.mMenuItem.getTitle().toString() : "", this.mMenuItem.isEnabled()));
            }
        }
        ((BaseAdapter) this.mOverflowPopup.getListView().getAdapter()).notifyDataSetChanged();
        this.mOverflowPopup.measurePopupWindow();
        ColorPopupListWindow colorPopupListWindow2 = this.mOverflowPopup;
        colorPopupListWindow2.update(colorPopupListWindow2.getWidth(), this.mOverflowPopup.getHeight());
    }

    @Override // androidx.appcompat.widget.ActionMenuView
    public Menu getMenu() {
        this.mMenu = (MenuBuilder) super.getMenu();
        return this.mMenu;
    }

    @Override // androidx.appcompat.widget.ActionMenuView, androidx.appcompat.view.menu.MenuView
    public void initialize(MenuBuilder menuBuilder) {
        this.mMenu = menuBuilder;
        super.initialize(menuBuilder);
    }

    private int measureChildCollapseMargins(View view, int i, int i2, int i3, int i4) {
        ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
        int i5 = marginLayoutParams.leftMargin + marginLayoutParams.rightMargin;
        view.measure(getChildMeasureSpec(i, getPaddingLeft() + getPaddingRight() + i5 + i2, marginLayoutParams.width), getChildMeasureSpec(i3, getPaddingTop() + getPaddingBottom() + marginLayoutParams.topMargin + marginLayoutParams.bottomMargin + i4, marginLayoutParams.height));
        return view.getMeasuredWidth() + i5;
    }
}
