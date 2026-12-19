package com.coloros.systemui.notification.usb;

import android.content.Context;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.TextView;
import com.android.systemui.R;
import com.coloros.common.util.LogUtil;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class UsbTypeSelectAdapter extends BaseAdapter {
    private List<String> mData;
    private List<Integer> mIcons;
    private LayoutInflater mLayoutInflater;
    private RadioButtonClickListener mRadioButtonListener;
    private HashMap<String, Boolean> mStates = new HashMap<>();

    public interface RadioButtonClickListener {
        void onRadioButtonClick(int i);
    }

    @Override // android.widget.Adapter
    public long getItemId(int i) {
        return i;
    }

    public UsbTypeSelectAdapter(Context context, List<String> list, List<Integer> list2) {
        this.mLayoutInflater = LayoutInflater.from(context);
        this.mData = list;
        this.mIcons = list2;
        this.mStates.put(String.valueOf(0), true);
    }

    public void setChecked(int i) {
        Iterator<String> it = this.mStates.keySet().iterator();
        while (it.hasNext()) {
            this.mStates.put(it.next(), false);
            this.mStates.put(String.valueOf(i), true);
            notifyDataSetChanged();
        }
    }

    public void setRadioClickListener(RadioButtonClickListener radioButtonClickListener) {
        this.mRadioButtonListener = radioButtonClickListener;
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.mData.size();
    }

    @Override // android.widget.Adapter
    public Object getItem(int i) {
        return this.mData.get(i);
    }

    @Override // android.widget.Adapter
    public View getView(final int i, View view, ViewGroup viewGroup) {
        ViewHolder viewHolder;
        Typeface typefaceCreateFromFile;
        if (view == null) {
            ViewHolder viewHolder2 = new ViewHolder();
            try {
                typefaceCreateFromFile = Typeface.createFromFile("/system/fonts/ColorOSUI-Medium.ttf");
            } catch (Exception unused) {
                typefaceCreateFromFile = Typeface.DEFAULT;
                LogUtil.normal(LogUtil.TAG_COMMON, LogUtil.TAG, "create_special_typeface_fail");
            }
            View viewInflate = this.mLayoutInflater.inflate(R.layout.usb_type_selection_type_item, (ViewGroup) null);
            viewHolder2.mTitle = (TextView) viewInflate.findViewById(R.id.title);
            viewHolder2.mTitle.setTypeface(typefaceCreateFromFile);
            viewHolder2.mIcon = (ImageView) viewInflate.findViewById(R.id.icon);
            viewHolder2.mRadioBt = (RadioButton) viewInflate.findViewById(R.id.selected);
            viewHolder2.mRadioBt.setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.notification.usb.UsbTypeSelectAdapter.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    UsbTypeSelectAdapter.this.setChecked(i);
                    UsbTypeSelectAdapter.this.mRadioButtonListener.onRadioButtonClick(i);
                }
            });
            viewInflate.setTag(viewHolder2);
            viewHolder = viewHolder2;
            view = viewInflate;
        } else {
            viewHolder = (ViewHolder) view.getTag();
        }
        Context context = view.getContext();
        boolean z = true;
        if (Utils.isOptionDisabled(context)) {
            viewHolder.mTitle.setTextColor(-7829368);
            viewHolder.mRadioBt.setEnabled(false);
        } else {
            viewHolder.mTitle.setTextColor(context.getColor(R.color.color_bottom_alert_dialog_button_text_color));
            viewHolder.mRadioBt.setEnabled(true);
        }
        viewHolder.mTitle.setText(this.mData.get(i));
        viewHolder.mIcon.setImageResource(this.mIcons.get(i).intValue());
        if (this.mStates.get(String.valueOf(i)) == null || !this.mStates.get(String.valueOf(i)).booleanValue()) {
            this.mStates.put(String.valueOf(i), false);
            z = false;
        }
        viewHolder.mRadioBt.setChecked(z);
        return view;
    }

    static class ViewHolder {
        public ImageView mIcon;
        public RadioButton mRadioBt;
        public TextView mTitle;

        ViewHolder() {
        }
    }
}
