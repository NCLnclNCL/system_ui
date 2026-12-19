package com.coloros.systemui.aod.aodclock.settings.signature.preference;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.preference.PreferenceViewHolder;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.android.systemui.R;
import com.coloros.systemui.aod.aodclock.settings.signature.constant.AodSignatureData;

/* JADX INFO: loaded from: classes2.dex */
public class AodColorSelectPreference extends AodBasePreference {
    private RecyclerView mRecyclerView;

    public AodColorSelectPreference(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        initLayout();
    }

    public AodColorSelectPreference(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public AodColorSelectPreference(Context context) {
        this(context, null);
    }

    private void initLayout() {
        setLayoutResource(R.layout.aod_color_select_layout);
    }

    @Override // androidx.preference.Preference
    public void onBindViewHolder(PreferenceViewHolder preferenceViewHolder) {
        super.onBindViewHolder(preferenceViewHolder);
        this.mRecyclerView = (RecyclerView) preferenceViewHolder.itemView.findViewById(R.id.color_list);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getContext());
        linearLayoutManager.setOrientation(0);
        this.mRecyclerView.setLayoutManager(linearLayoutManager);
        ColorAdapter colorAdapter = new ColorAdapter(getContext());
        int previewSignatureColorIndex = AodSignatureData.getInstance(getContext()).getPreviewSignatureColorIndex();
        colorAdapter.setDefaultItem(previewSignatureColorIndex);
        this.mRecyclerView.setAdapter(colorAdapter);
        this.mRecyclerView.scrollToPosition(previewSignatureColorIndex);
    }

    private static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView colorView;
        private GradientDrawable gradientDrawable;
        private Context mContext;
        private Drawable ringDrawable;
        ImageView selectView;

        public ViewHolder(@NonNull View view, Context context) {
            super(view);
            this.mContext = context;
            Drawable drawable = this.mContext.getDrawable(R.drawable.aod_ic_circle);
            if (drawable instanceof GradientDrawable) {
                this.gradientDrawable = (GradientDrawable) drawable;
            } else {
                this.gradientDrawable = new GradientDrawable();
                this.gradientDrawable.setGradientType(0);
                this.gradientDrawable.setUseLevel(false);
                this.gradientDrawable.setGradientCenter(10.0f, 10.0f);
                this.gradientDrawable.setShape(1);
                this.gradientDrawable.setSize(20, 20);
            }
            this.ringDrawable = this.mContext.getDrawable(R.drawable.aod_ic_ring);
            this.colorView = (ImageView) view.findViewById(R.id.color_view);
            this.selectView = (ImageView) view.findViewById(R.id.select_view);
        }

        public void bindeView(AodSignatureData.RealmeGradientColor realmeGradientColor) {
            if (this.gradientDrawable != null) {
                drawCircleView(realmeGradientColor);
                this.colorView.setImageDrawable(this.gradientDrawable);
            }
            this.selectView.setImageDrawable(this.ringDrawable);
            this.selectView.setVisibility(4);
        }

        public void updateStatus(boolean z) {
            this.selectView.setVisibility(z ? 0 : 4);
            if (z) {
                AodSignatureData.getInstance(this.mContext).setPreviewSignatureColorIndex(getAdapterPosition());
                AodSignatureData.getInstance(this.mContext).notifyDataChange();
            }
        }

        public void drawCircleView(AodSignatureData.RealmeGradientColor realmeGradientColor) {
            this.gradientDrawable.mutate();
            this.gradientDrawable.setColors(realmeGradientColor.getColors());
            this.gradientDrawable.setOrientation(realmeGradientColor.getOrientation());
        }
    }

    private static class ColorAdapter extends RecyclerView.Adapter<ViewHolder> {
        private ViewHolder currentSelectHolder;
        private Context mContext;
        private int selected;

        private ColorAdapter(Context context) {
            this.selected = 0;
            this.currentSelectHolder = null;
            this.mContext = context;
        }

        public void setDefaultItem(int i) {
            this.selected = i;
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        @NonNull
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
            final ViewHolder viewHolder = new ViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.aod_circle_layout, viewGroup, false), this.mContext);
            viewHolder.itemView.setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.aod.aodclock.settings.signature.preference.AodColorSelectPreference.ColorAdapter.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    ColorAdapter.this.selected = viewHolder.getAdapterPosition();
                    if (viewHolder != ColorAdapter.this.currentSelectHolder) {
                        if (ColorAdapter.this.currentSelectHolder != null) {
                            ColorAdapter.this.currentSelectHolder.updateStatus(false);
                        }
                        viewHolder.updateStatus(true);
                        ColorAdapter.this.currentSelectHolder = viewHolder;
                        return;
                    }
                    viewHolder.updateStatus(true);
                }
            });
            return viewHolder;
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public void onBindViewHolder(@NonNull ViewHolder viewHolder, int i) {
            viewHolder.bindeView(AodSignatureData.getInstance(this.mContext).getSignatureColorByIndex(i));
            if (this.selected == i) {
                this.currentSelectHolder = viewHolder;
                viewHolder.updateStatus(true);
            }
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public int getItemCount() {
            return AodSignatureData.getInstance(this.mContext).getSignatureColorSize();
        }
    }
}
