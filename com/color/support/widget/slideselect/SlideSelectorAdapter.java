package com.color.support.widget.slideselect;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import color.support.v7.appcompat.R;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
public class SlideSelectorAdapter extends ArrayAdapter<String> {
    private Context mContext;
    private int mItemHeight;
    private ArrayList<String> mItemList;
    private int mItemTextSize;

    @Override // android.widget.ArrayAdapter, android.widget.Adapter
    public long getItemId(int i) {
        return i;
    }

    @Override // android.widget.BaseAdapter, android.widget.Adapter
    public boolean hasStableIds() {
        return true;
    }

    public SlideSelectorAdapter(Context context, int i, ArrayList<String> arrayList, Integer num, Integer num2) {
        super(context, i, arrayList);
        this.mItemList = arrayList;
        this.mContext = context;
        this.mItemHeight = num.intValue();
        this.mItemTextSize = num2.intValue();
    }

    public void setItemHeight(Integer num) {
        this.mItemHeight = num.intValue();
    }

    public void setItemTextSize(Integer num) {
        this.mItemTextSize = num.intValue();
    }

    @Override // android.widget.ArrayAdapter, android.widget.Adapter
    public int getCount() {
        return this.mItemList.size();
    }

    @Override // android.widget.ArrayAdapter, android.widget.Adapter
    public View getView(int i, View view, ViewGroup viewGroup) {
        ViewHolder viewHolder;
        if (view == null) {
            view = ((LayoutInflater) this.mContext.getSystemService("layout_inflater")).inflate(R.layout.secletor_list_item, viewGroup, false);
            viewHolder = new ViewHolder();
            viewHolder.text = (TextView) view.findViewById(R.id.selection_item);
            view.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) view.getTag();
        }
        if (viewHolder != null) {
            viewHolder.text.setText(this.mItemList.get(i));
            int i2 = this.mItemHeight;
            if (i2 > 0) {
                view.setMinimumHeight(i2);
            }
            if (this.mItemTextSize > 0) {
                viewHolder.text.setTextSize(this.mItemTextSize);
            }
        }
        return view;
    }

    private class ViewHolder {
        TextView text;

        private ViewHolder() {
        }
    }
}
