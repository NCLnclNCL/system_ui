package com.android.systemui.globalactions;

import android.content.Context;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import com.android.internal.annotations.VisibleForTesting;
import com.android.systemui.HardwareBgDrawable;
import com.android.systemui.MultiListLayout;
import com.android.systemui.R;
import com.android.systemui.util.leak.RotationUtils;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public abstract class GlobalActionsLayout extends MultiListLayout {
    boolean mBackgroundsSet;

    @Override // com.android.systemui.MultiListLayout
    public void setDivisionView(View view) {
    }

    protected abstract boolean shouldReverseListItems();

    public GlobalActionsLayout(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
    }

    private void setBackgrounds() {
        int color2 = getResources().getColor(R.color.global_actions_grid_background, null);
        int color3 = getResources().getColor(R.color.global_actions_separated_background, null);
        HardwareBgDrawable hardwareBgDrawable = new HardwareBgDrawable(true, true, getContext());
        HardwareBgDrawable hardwareBgDrawable2 = new HardwareBgDrawable(true, true, getContext());
        hardwareBgDrawable.setTint(color2);
        hardwareBgDrawable2.setTint(color3);
        getListView().setBackground(hardwareBgDrawable);
        getSeparatedView().setBackground(hardwareBgDrawable2);
    }

    @Override // android.widget.LinearLayout, android.view.View
    protected void onMeasure(int i, int i2) {
        super.onMeasure(i, i2);
        if (getListView() == null || this.mBackgroundsSet) {
            return;
        }
        setBackgrounds();
        this.mBackgroundsSet = true;
    }

    protected void addToListView(View view, boolean z) {
        if (z) {
            getListView().addView(view, 0);
        } else {
            getListView().addView(view);
        }
    }

    protected void addToSeparatedView(View view, boolean z) {
        if (z) {
            getSeparatedView().addView(view, 0);
        } else {
            getSeparatedView().addView(view);
        }
    }

    @VisibleForTesting
    protected int getCurrentLayoutDirection() {
        return TextUtils.getLayoutDirectionFromLocale(Locale.getDefault());
    }

    @VisibleForTesting
    protected int getCurrentRotation() {
        return RotationUtils.getRotation(this.mContext);
    }

    @Override // com.android.systemui.MultiListLayout
    public void onUpdateList() {
        View view;
        super.onUpdateList();
        ViewGroup separatedView = getSeparatedView();
        ViewGroup listView = getListView();
        for (int i = 0; i < this.mAdapter.getCount(); i++) {
            boolean zShouldBeSeparated = this.mAdapter.shouldBeSeparated(i);
            if (zShouldBeSeparated) {
                view = this.mAdapter.getView(i, null, separatedView);
            } else {
                view = this.mAdapter.getView(i, null, listView);
            }
            if (zShouldBeSeparated) {
                addToSeparatedView(view, false);
            } else {
                addToListView(view, shouldReverseListItems());
            }
        }
    }

    @Override // com.android.systemui.MultiListLayout
    protected ViewGroup getSeparatedView() {
        return (ViewGroup) findViewById(R.id.separated_button);
    }

    @Override // com.android.systemui.MultiListLayout
    protected ViewGroup getListView() {
        return (ViewGroup) findViewById(android.R.id.list);
    }

    protected View getWrapper() {
        return getChildAt(0);
    }
}
