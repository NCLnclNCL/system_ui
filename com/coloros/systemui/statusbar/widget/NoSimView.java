package com.coloros.systemui.statusbar.widget;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Rect;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import com.android.systemui.R;
import com.android.systemui.plugins.DarkIconDispatcher;
import com.coloros.systemui.common.statusbar.feature.StatusBarFeatureOption;
import com.coloros.systemui.common.util.StatusBarIconTintUtil;

/* JADX INFO: loaded from: classes2.dex */
public class NoSimView extends LinearLayout {
    public static final int SHONE_NONE = 4;
    public static final int SHOW_BOTH = 3;
    public static final int SHOW_SIM1 = 1;
    public static final int SHOW_SIM2 = 2;
    private Context mContext;
    private ImageView mSim1NoSimRes;
    private ImageView mSim1Number;
    private FrameLayout mSim1Slot;
    private ImageView mSim2NoSimRes;
    private ImageView mSim2Number;
    private FrameLayout mSim2Slot;

    public NoSimView(@NonNull Context context, @Nullable AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mContext = context;
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mSim1Number = (ImageView) findViewById(R.id.sim_number_1);
        this.mSim1NoSimRes = (ImageView) findViewById(R.id.no_sim_1);
        this.mSim2Number = (ImageView) findViewById(R.id.sim_number_2);
        this.mSim2NoSimRes = (ImageView) findViewById(R.id.no_sim_2);
        this.mSim1Slot = (FrameLayout) findViewById(R.id.sim1_nosim);
        this.mSim2Slot = (FrameLayout) findViewById(R.id.sim2_nosim);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        updateView();
    }

    public void updateView() {
        if (StatusBarFeatureOption.isCuSignalViewLayout()) {
            this.mSim1Number.setImageResource(R.drawable.stat_signal_data_connected_cu_antenna_k1);
            this.mSim1NoSimRes.setImageResource(R.drawable.stat_signal_cu_null);
            this.mSim2Number.setImageResource(R.drawable.stat_signal_data_connected_cu_antenna_k2);
            this.mSim2NoSimRes.setImageResource(R.drawable.stat_signal_cu_null);
            return;
        }
        this.mSim1NoSimRes.setImageDrawable(StatusBarIconTintUtil.applyTintDrawable(this.mContext, R.drawable.stat_signal_signal_null_lte));
        this.mSim2NoSimRes.setImageDrawable(StatusBarIconTintUtil.applyTintDrawable(this.mContext, R.drawable.stat_signal_signal_null_lte));
    }

    public void setIconTint(int i, float f, Rect rect) {
        ImageView imageView = this.mSim1Number;
        setTint(imageView, DarkIconDispatcher.getTint(rect, imageView, i));
        ImageView imageView2 = this.mSim1NoSimRes;
        setTint(imageView2, DarkIconDispatcher.getTint(rect, imageView2, i));
        ImageView imageView3 = this.mSim2Number;
        setTint(imageView3, DarkIconDispatcher.getTint(rect, imageView3, i));
        ImageView imageView4 = this.mSim2NoSimRes;
        setTint(imageView4, DarkIconDispatcher.getTint(rect, imageView4, i));
    }

    private void setTint(ImageView imageView, int i) {
        imageView.setImageTintList(ColorStateList.valueOf(i));
    }

    public void updateVisible(int i) {
        this.mSim1Slot.setVisibility(8);
        this.mSim2Slot.setVisibility(8);
        if (i == 1) {
            this.mSim1Slot.setVisibility(0);
            return;
        }
        if (i == 2) {
            this.mSim2Slot.setVisibility(0);
        } else {
            if (i != 3) {
                return;
            }
            this.mSim1Slot.setVisibility(0);
            this.mSim2Slot.setVisibility(0);
        }
    }
}
