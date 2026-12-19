package com.color.support.widget.navigation;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.AnimatedStateListDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.PopupWindow;
import android.widget.TextView;
import androidx.appcompat.view.menu.MenuItemImpl;
import androidx.appcompat.widget.ListPopupWindow;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.core.view.ViewCompat;
import color.support.v7.appcompat.R;
import com.color.support.util.ColorChangeTextUtil;
import com.coloros.systemui.common.CommonConst;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class ColorNavigationPopupMenu implements PopupWindow.OnDismissListener, AdapterView.OnItemClickListener, View.OnKeyListener, ViewTreeObserver.OnGlobalLayoutListener, View.OnLayoutChangeListener {
    private static final int DROP_DOWN_GRAVITY = 8388693;
    private static final int DROP_DOWN_GRAVITY_RTL = 8388693;
    private static final int ITEM_LAYOUT = R.layout.color_navigation_popup_item;
    private static final int POPUP_WINDOW_BACKGROUND = R.drawable.color_navigation_popup_bg;
    private final MenuAdapter mAdapter;
    private ColorNavigationMenuView mAnchor;
    private final Context mContext;
    private int mDropDownGravity;
    private final LayoutInflater mInflater;
    private ListView mListViewUsedToMeasure;
    private ListPopupWindow mPopup;
    private int mPopupHorizontalMargin;
    private int mPopupMaxHeight;
    private int mPopupVerticalMargin;
    private int mPopupWidth;
    private int mScreenWidth;
    private final float mSuitableFontSize;
    private ViewTreeObserver mTreeObserver;
    private int mUsedSpace;
    private List<ColorNavigationItemView> mMenuList = new ArrayList();
    private List<ColorNavigationItemView> mVisibleMenus = new ArrayList();

    public ColorNavigationPopupMenu(Context context, ColorNavigationMenuView colorNavigationMenuView) {
        this.mContext = context;
        this.mAnchor = colorNavigationMenuView;
        this.mAnchor.addOnLayoutChangeListener(this);
        this.mInflater = LayoutInflater.from(context);
        this.mAdapter = new MenuAdapter();
        if (ViewCompat.getLayoutDirection(colorNavigationMenuView) == 1) {
            this.mDropDownGravity = 8388693;
        } else {
            this.mDropDownGravity = 8388693;
        }
        Resources resources = this.mContext.getResources();
        this.mSuitableFontSize = ColorChangeTextUtil.getSuitableFontSize(resources.getDimensionPixelSize(R.dimen.color_navigation_popup_text_size), resources.getConfiguration().fontScale, 5);
        this.mPopupHorizontalMargin = resources.getDimensionPixelOffset(R.dimen.color_navigation_popup_horizontal_margin);
        this.mPopupVerticalMargin = resources.getDimensionPixelOffset(R.dimen.color_navigation_popup_vertical_margin);
        this.mUsedSpace = resources.getDimensionPixelSize(R.dimen.color_navigation_popup_item_used_space);
        this.mPopupWidth = resources.getDimensionPixelOffset(R.dimen.color_navigation_popup_item_min_width);
        this.mPopupMaxHeight = resources.getDimensionPixelOffset(R.dimen.color_navigation_popup_max_height);
        if (resources.getConfiguration().orientation == 1) {
            this.mScreenWidth = resources.getDisplayMetrics().widthPixels;
        } else {
            this.mScreenWidth = resources.getDisplayMetrics().heightPixels;
        }
        this.mListViewUsedToMeasure = new ListView(this.mContext);
        this.mListViewUsedToMeasure.setDivider(null);
        this.mListViewUsedToMeasure.setLayoutParams(new ViewGroup.LayoutParams(-2, -2));
    }

    public void show() {
        if (!tryShow()) {
            throw new IllegalStateException("MenuPopupHelper cannot be used without an anchor");
        }
    }

    public void setGravity(int i) {
        this.mDropDownGravity = i;
    }

    private boolean tryShow() {
        int i;
        int measuredHeight;
        int i2;
        this.mPopup = new ListPopupWindow(this.mContext, null, 0);
        this.mPopup.setOnDismissListener(this);
        this.mPopup.setOnItemClickListener(this);
        this.mPopup.setAdapter(this.mAdapter);
        this.mPopup.setModal(true);
        ColorNavigationMenuView colorNavigationMenuView = this.mAnchor;
        if (colorNavigationMenuView == null) {
            return false;
        }
        boolean z = this.mTreeObserver == null;
        this.mTreeObserver = colorNavigationMenuView.getViewTreeObserver();
        if (z) {
            this.mTreeObserver.addOnGlobalLayoutListener(this);
        }
        this.mPopup.setAnchorView(colorNavigationMenuView);
        this.mPopup.setDropDownGravity(this.mDropDownGravity);
        Rect rect = new Rect();
        Drawable drawable = this.mContext.getResources().getDrawable(POPUP_WINDOW_BACKGROUND);
        drawable.getPadding(rect);
        int iMin = Math.min(this.mPopupWidth + rect.left + rect.right, (this.mScreenWidth - (this.mPopupHorizontalMargin * 2)) + rect.left + rect.right);
        this.mPopup.setContentWidth(iMin);
        int iMeasureHeightOfChildrenCompat = measureHeightOfChildrenCompat(View.MeasureSpec.makeMeasureSpec((iMin - rect.right) - rect.left, CommonConst.MATCH_OPPO_FREEZE_APP));
        this.mPopup.setBackgroundDrawable(drawable);
        boolean z2 = (rect.top + iMeasureHeightOfChildrenCompat) + rect.bottom >= this.mPopupMaxHeight;
        this.mPopup.setHeight(Math.min(iMeasureHeightOfChildrenCompat + rect.top + rect.bottom, this.mPopupMaxHeight));
        this.mPopup.setInputMethodMode(2);
        if (Build.VERSION.SDK_INT >= 19) {
            i = (-this.mPopupHorizontalMargin) + rect.right;
            measuredHeight = rect.bottom;
            i2 = this.mPopupVerticalMargin;
        } else {
            i = this.mPopupHorizontalMargin - rect.right;
            measuredHeight = this.mAnchor.getMeasuredHeight() + this.mPopupVerticalMargin;
            i2 = rect.bottom;
        }
        this.mPopup.setHorizontalOffset(i);
        this.mPopup.setVerticalOffset(measuredHeight - i2);
        this.mPopup.show();
        ListView listView = this.mPopup.getListView();
        listView.setBackgroundDrawable(null);
        listView.setSelector(new ColorDrawable(0));
        listView.setOnKeyListener(this);
        if (z2) {
            ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) listView.getLayoutParams();
            marginLayoutParams.leftMargin = rect.left;
            marginLayoutParams.rightMargin = rect.right;
            listView.setLayoutParams(marginLayoutParams);
        }
        return true;
    }

    public void dismiss() {
        this.mPopup.dismiss();
    }

    public void clearMenuItems() {
        this.mMenuList.clear();
        this.mVisibleMenus.clear();
    }

    public void addMenuItem(ColorNavigationItemView colorNavigationItemView) {
        this.mMenuList.add(colorNavigationItemView);
        MenuItemImpl itemData = colorNavigationItemView.getItemData();
        if (itemData.isVisible()) {
            Paint paint = new Paint();
            paint.setTextSize(this.mSuitableFontSize);
            ColorChangeTextUtil.adaptBoldAndMediumFont(paint, true);
            this.mVisibleMenus.add(colorNavigationItemView);
            this.mPopupWidth = (int) (((double) Math.max(this.mPopupWidth, paint.measureText(itemData.getTitle().toString()) + this.mUsedSpace)) + 0.5d);
        }
    }

    private int measureHeightOfChildrenCompat(int i) {
        int iMakeMeasureSpec;
        MenuAdapter menuAdapter = this.mAdapter;
        int count = menuAdapter.getCount();
        View view = null;
        int measuredHeight = 0;
        int i2 = 0;
        for (int i3 = 0; i3 < count; i3++) {
            int itemViewType = menuAdapter.getItemViewType(i3);
            if (itemViewType != i2) {
                view = null;
                i2 = itemViewType;
            }
            view = menuAdapter.getView(i3, view, this.mListViewUsedToMeasure);
            ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
            if (layoutParams != null && layoutParams.height > 0) {
                iMakeMeasureSpec = View.MeasureSpec.makeMeasureSpec(layoutParams.height, CommonConst.MATCH_OPPO_FREEZE_APP);
            } else {
                iMakeMeasureSpec = View.MeasureSpec.makeMeasureSpec(0, 0);
            }
            view.measure(i, iMakeMeasureSpec);
            measuredHeight += view.getMeasuredHeight();
        }
        return measuredHeight;
    }

    public void notifyMenuChange() {
        this.mVisibleMenus.clear();
        for (ColorNavigationItemView colorNavigationItemView : this.mMenuList) {
            MenuItemImpl itemData = colorNavigationItemView.getItemData();
            if (itemData.isVisible() && itemData.isEnabled()) {
                this.mVisibleMenus.add(colorNavigationItemView);
            }
        }
        this.mAdapter.notifyDataSetChanged();
    }

    @Override // android.widget.PopupWindow.OnDismissListener
    public void onDismiss() {
        ViewTreeObserver viewTreeObserver = this.mTreeObserver;
        if (viewTreeObserver != null) {
            if (!viewTreeObserver.isAlive()) {
                this.mTreeObserver = this.mAnchor.getViewTreeObserver();
            }
            this.mTreeObserver.removeGlobalOnLayoutListener(this);
            this.mTreeObserver = null;
        }
    }

    @Override // android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> adapterView, View view, int i, long j) {
        if (this.mVisibleMenus.get(i).isEnabled()) {
            this.mPopup.dismiss();
            this.mVisibleMenus.get(i).performClick();
        }
    }

    @Override // android.view.View.OnKeyListener
    public boolean onKey(View view, int i, KeyEvent keyEvent) {
        if (keyEvent.getAction() != 1 || i != 82) {
            return false;
        }
        dismiss();
        return true;
    }

    @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
    public void onGlobalLayout() {
        if (isShowing()) {
            ColorNavigationMenuView colorNavigationMenuView = this.mAnchor;
            if (colorNavigationMenuView == null || !colorNavigationMenuView.isShown()) {
                dismiss();
            } else if (isShowing()) {
                this.mPopup.show();
            }
        }
    }

    public boolean isShowing() {
        ListPopupWindow listPopupWindow = this.mPopup;
        return listPopupWindow != null && listPopupWindow.isShowing();
    }

    @Override // android.view.View.OnLayoutChangeListener
    public void onLayoutChange(View view, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
        ListPopupWindow listPopupWindow = this.mPopup;
        if (listPopupWindow == null || !listPopupWindow.isShowing()) {
            return;
        }
        this.mPopup.dismiss();
    }

    private class MenuAdapter extends BaseAdapter {
        @Override // android.widget.Adapter
        public long getItemId(int i) {
            return i;
        }

        MenuAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return ColorNavigationPopupMenu.this.mVisibleMenus.size();
        }

        @Override // android.widget.Adapter
        public MenuItemImpl getItem(int i) {
            return ((ColorNavigationItemView) ColorNavigationPopupMenu.this.mVisibleMenus.get(i)).getItemData();
        }

        @Override // android.widget.Adapter
        public View getView(int i, View view, ViewGroup viewGroup) {
            if (view == null) {
                view = ColorNavigationPopupMenu.this.mInflater.inflate(ColorNavigationPopupMenu.ITEM_LAYOUT, viewGroup, false);
            }
            if (i == 0) {
                view.setBackgroundResource(R.drawable.color_popup_list_top_selector);
            } else if (i == getCount() - 1) {
                view.setBackgroundResource(R.drawable.color_popup_list_bottom_selector);
            } else {
                view.setBackgroundResource(R.drawable.color_popup_list_center_selector);
            }
            boolean zIsEnabled = ((ColorNavigationItemView) ColorNavigationPopupMenu.this.mVisibleMenus.get(i)).isEnabled();
            view.setEnabled(zIsEnabled);
            ImageView imageView = (ImageView) view.findViewById(R.id.popup_item_imageView);
            TextView textView = (TextView) view.findViewById(R.id.popup_item_textView);
            imageView.setEnabled(zIsEnabled);
            textView.setEnabled(zIsEnabled);
            setIcon(imageView, (ColorNavigationItemView) ColorNavigationPopupMenu.this.mVisibleMenus.get(i));
            textView.setText(((ColorNavigationItemView) ColorNavigationPopupMenu.this.mVisibleMenus.get(i)).getItemData().getTitle());
            textView.setTextColor(ColorNavigationPopupMenu.this.mAnchor.getItemTextColor());
            textView.setTextSize(0, ColorNavigationPopupMenu.this.mSuitableFontSize);
            ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) imageView.getLayoutParams();
            if (ViewCompat.getLayoutDirection(viewGroup) == 1) {
                marginLayoutParams.rightMargin = ColorNavigationPopupMenu.this.mContext.getResources().getDimensionPixelSize(R.dimen.color_navigation_popup_horizontal_margin);
            } else {
                marginLayoutParams.leftMargin = ColorNavigationPopupMenu.this.mContext.getResources().getDimensionPixelSize(R.dimen.color_navigation_popup_horizontal_margin);
            }
            return view;
        }

        private void setIcon(ImageView imageView, ColorNavigationItemView colorNavigationItemView) {
            MenuItemImpl itemData = colorNavigationItemView.getItemData();
            Drawable icon = itemData.getIcon();
            if (icon != null) {
                imageView.setVisibility(0);
                if (Build.VERSION.SDK_INT >= 21 ? icon instanceof AnimatedStateListDrawable : false) {
                    int[] iArr = new int[1];
                    iArr[0] = (itemData.isChecked() ? 1 : -1) * android.R.attr.state_checked;
                    imageView.setImageState(iArr, true);
                } else {
                    Drawable.ConstantState constantState = icon.getConstantState();
                    if (constantState != null) {
                        icon = constantState.newDrawable();
                    }
                    icon = DrawableCompat.wrap(icon).mutate();
                    DrawableCompat.setTintList(icon, ColorNavigationPopupMenu.this.mAnchor.getIconTintList());
                }
            } else {
                imageView.setVisibility(8);
            }
            imageView.setImageDrawable(icon);
        }
    }
}
