package com.color.support.widget.popupwindow;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import color.support.v7.appcompat.R;
import com.color.support.util.ColorChangeTextUtil;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class DefaultAdapter extends BaseAdapter {
    private Context mContext;
    private List<PopupListItem> mItemList;
    private int mPopupListItemMinHeight;
    private int mPopupListItemPaddingVertical;
    private int mPopupListPaddingVertical;

    @Override // android.widget.Adapter
    public long getItemId(int i) {
        return i;
    }

    public DefaultAdapter(Context context, List<PopupListItem> list) {
        this.mContext = context;
        this.mItemList = list;
        Resources resources = context.getResources();
        this.mPopupListPaddingVertical = resources.getDimensionPixelSize(R.dimen.color_popup_list_padding_vertical);
        this.mPopupListItemPaddingVertical = resources.getDimensionPixelSize(R.dimen.color_popup_list_window_item_padding_top_and_bottom);
        this.mPopupListItemMinHeight = resources.getDimensionPixelSize(R.dimen.color_popup_list_window_item_min_height);
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.mItemList.size();
    }

    @Override // android.widget.Adapter
    public Object getItem(int i) {
        return this.mItemList.get(i);
    }

    @Override // android.widget.Adapter
    public View getView(int i, View view, ViewGroup viewGroup) {
        ViewHolder viewHolder;
        if (view == null) {
            ViewHolder viewHolder2 = new ViewHolder();
            View viewInflate = LayoutInflater.from(this.mContext).inflate(R.layout.color_popup_list_window_item, viewGroup, false);
            viewHolder2.icon = (ImageView) viewInflate.findViewById(R.id.popup_list_window_item_icon);
            viewHolder2.title = (TextView) viewInflate.findViewById(R.id.popup_list_window_item_title);
            viewInflate.setTag(viewHolder2);
            viewHolder = viewHolder2;
            view = viewInflate;
        } else {
            viewHolder = (ViewHolder) view.getTag();
        }
        if (getCount() == 1) {
            view.setMinimumHeight(this.mPopupListItemMinHeight + (this.mPopupListPaddingVertical * 2));
            int i2 = this.mPopupListItemPaddingVertical;
            int i3 = this.mPopupListPaddingVertical;
            view.setPadding(0, i2 + i3, 0, i2 + i3);
        } else if (i == 0) {
            view.setMinimumHeight(this.mPopupListItemMinHeight + this.mPopupListPaddingVertical);
            int i4 = this.mPopupListItemPaddingVertical;
            view.setPadding(0, this.mPopupListPaddingVertical + i4, 0, i4);
        } else if (i == getCount() - 1) {
            view.setMinimumHeight(this.mPopupListItemMinHeight + this.mPopupListPaddingVertical);
            int i5 = this.mPopupListItemPaddingVertical;
            view.setPadding(0, i5, 0, this.mPopupListPaddingVertical + i5);
        } else {
            view.setMinimumHeight(this.mPopupListItemMinHeight);
            int i6 = this.mPopupListItemPaddingVertical;
            view.setPadding(0, i6, 0, i6);
        }
        boolean zIsEnable = this.mItemList.get(i).isEnable();
        view.setEnabled(zIsEnable);
        setIcon(viewHolder.icon, viewHolder.title, this.mItemList.get(i), zIsEnable);
        setTitle(viewHolder.title, this.mItemList.get(i), zIsEnable);
        return view;
    }

    private void setIcon(ImageView imageView, TextView textView, PopupListItem popupListItem, boolean z) {
        Drawable icon;
        LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) textView.getLayoutParams();
        if (popupListItem.getIconId() == 0 && popupListItem.getIcon() == null) {
            imageView.setVisibility(8);
            layoutParams.leftMargin = this.mContext.getResources().getDimensionPixelSize(R.dimen.color_popup_list_window_item_title_margin_with_no_icon);
            layoutParams.rightMargin = this.mContext.getResources().getDimensionPixelSize(R.dimen.color_popup_list_window_item_title_margin_with_no_icon);
            return;
        }
        imageView.setVisibility(0);
        layoutParams.leftMargin = this.mContext.getResources().getDimensionPixelSize(R.dimen.color_popup_list_window_item_title_margin_left);
        layoutParams.rightMargin = this.mContext.getResources().getDimensionPixelSize(R.dimen.color_popup_list_window_item_title_margin_right);
        imageView.setEnabled(z);
        if (popupListItem.getIcon() == null) {
            icon = this.mContext.getResources().getDrawable(popupListItem.getIconId());
        } else {
            icon = popupListItem.getIcon();
        }
        imageView.setImageDrawable(icon);
    }

    private void setTitle(TextView textView, PopupListItem popupListItem, boolean z) {
        textView.setEnabled(z);
        textView.setText(popupListItem.getTitle());
        textView.setTextColor(this.mContext.getResources().getColorStateList(R.color.color_popup_list_window_text_color_selector));
        textView.setTextSize(0, ColorChangeTextUtil.getSuitableFontSize(this.mContext.getResources().getDimensionPixelSize(R.dimen.color_popup_list_window_item_title_text_size), this.mContext.getResources().getConfiguration().fontScale, 5));
    }

    static class ViewHolder {
        ImageView icon;
        TextView title;

        ViewHolder() {
        }
    }
}
