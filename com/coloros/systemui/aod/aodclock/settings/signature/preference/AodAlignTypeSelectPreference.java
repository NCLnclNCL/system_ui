package com.coloros.systemui.aod.aodclock.settings.signature.preference;

import android.content.Context;
import android.content.res.ColorStateList;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ImageView;
import androidx.preference.PreferenceViewHolder;
import com.android.systemui.R;
import com.coloros.systemui.aod.aodclock.settings.signature.constant.AodSignatureData;

/* JADX INFO: loaded from: classes2.dex */
public class AodAlignTypeSelectPreference extends AodBasePreference implements View.OnClickListener {
    private View[] mItem;
    private int mSelectedItem;

    public AodAlignTypeSelectPreference(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        initLayout();
    }

    public AodAlignTypeSelectPreference(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public AodAlignTypeSelectPreference(Context context) {
        this(context, null);
    }

    private void initLayout() {
        setLayoutResource(R.layout.aod_aligntype_select_layout);
    }

    @Override // androidx.preference.Preference
    public void onBindViewHolder(PreferenceViewHolder preferenceViewHolder) {
        super.onBindViewHolder(preferenceViewHolder);
        this.mItem = new View[6];
        this.mItem[0] = preferenceViewHolder.itemView.findViewById(R.id.vertical_left);
        this.mItem[1] = preferenceViewHolder.itemView.findViewById(R.id.vertical_center);
        this.mItem[2] = preferenceViewHolder.itemView.findViewById(R.id.vertical_right);
        this.mItem[3] = preferenceViewHolder.itemView.findViewById(R.id.horizontal_left);
        this.mItem[4] = preferenceViewHolder.itemView.findViewById(R.id.horizontal_center);
        this.mItem[5] = preferenceViewHolder.itemView.findViewById(R.id.horizontal_right);
        for (View view : this.mItem) {
            view.setOnClickListener(this);
        }
        this.mSelectedItem = AodSignatureData.getInstance(getContext()).getPreviewAlignType();
        updateSelctedView(this.mItem[this.mSelectedItem], true);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        int i = 0;
        while (true) {
            View[] viewArr = this.mItem;
            if (i >= viewArr.length) {
                return;
            }
            if (view == viewArr[i]) {
                AodSignatureData.getInstance(getContext()).setPreviewAlignType(i);
                AodSignatureData.getInstance(getContext()).notifyDataChange();
                updateSelctedView(this.mItem[this.mSelectedItem], false);
                updateSelctedView(this.mItem[i], true);
                this.mSelectedItem = i;
                return;
            }
            i++;
        }
    }

    public void updateSelctedView(View view, boolean z) {
        if (z) {
            view.setBackground(getContext().getDrawable(R.drawable.aod_align_selceted));
            if (view instanceof ImageView) {
                ((ImageView) view).setForegroundTintList(ColorStateList.valueOf(getContext().getColor(R.color.align_selected)));
                return;
            }
            return;
        }
        view.setBackground(getContext().getDrawable(R.drawable.aod_align_normal));
        if (view instanceof ImageView) {
            ((ImageView) view).setForegroundTintList(ColorStateList.valueOf(getContext().getColor(R.color.align_unselected)));
        }
    }
}
