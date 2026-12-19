package com.android.settingslib.widget;

import android.content.Context;
import android.content.res.TypedArray;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.VisibleForTesting;

/* JADX INFO: loaded from: classes.dex */
public class BarView extends LinearLayout {
    private static final String TAG = "BarView";
    private TextView mBarSummary;
    private TextView mBarTitle;
    private View mBarView;
    private ImageView mIcon;

    public BarView(Context context) {
        super(context);
        init();
    }

    public BarView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        init();
        int color2 = context.obtainStyledAttributes(new int[]{android.R.attr.colorAccent}).getColor(0, 0);
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.SettingsBarView);
        int color3 = typedArrayObtainStyledAttributes.getColor(R.styleable.SettingsBarView_barColor, color2);
        typedArrayObtainStyledAttributes.recycle();
        this.mBarView.setBackgroundColor(color3);
    }

    void updateView(BarViewInfo barViewInfo) {
        setOnClickListener(barViewInfo.getClickListener());
        this.mBarView.getLayoutParams().height = barViewInfo.getNormalizedHeight();
        this.mIcon.setImageDrawable(barViewInfo.getIcon());
        this.mBarTitle.setText(barViewInfo.getTitle());
        this.mBarSummary.setText(barViewInfo.getSummary());
        CharSequence contentDescription = barViewInfo.getContentDescription();
        if (TextUtils.isEmpty(contentDescription) || TextUtils.equals(barViewInfo.getTitle(), contentDescription)) {
            return;
        }
        this.mIcon.setContentDescription(barViewInfo.getContentDescription());
    }

    @VisibleForTesting
    CharSequence getTitle() {
        return this.mBarTitle.getText();
    }

    @VisibleForTesting
    CharSequence getSummary() {
        return this.mBarSummary.getText();
    }

    private void init() {
        LayoutInflater.from(getContext()).inflate(R.layout.settings_bar_view, this);
        setOrientation(1);
        setGravity(81);
        this.mBarView = findViewById(R.id.bar_view);
        this.mIcon = (ImageView) findViewById(R.id.icon_view);
        this.mBarTitle = (TextView) findViewById(R.id.bar_title);
        this.mBarSummary = (TextView) findViewById(R.id.bar_summary);
    }

    private void setOnClickListner(View.OnClickListener onClickListener) {
        this.mBarView.setOnClickListener(onClickListener);
    }
}
