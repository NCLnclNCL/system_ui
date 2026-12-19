package com.coloros.systemui.notification.base;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import com.android.systemui.R;
import com.android.systemui.statusbar.notification.row.StackScrollerDecorView;
import com.coloros.common.feature.ColorOSFeatureOption;

/* JADX INFO: loaded from: classes2.dex */
public class FooterViewBase extends StackScrollerDecorView {
    protected boolean mIsFirstVisible;
    protected boolean mIsStowContentVisible;
    protected View mShowStowContent;

    @Override // com.android.systemui.statusbar.notification.row.StackScrollerDecorView
    protected View findContentView() {
        return null;
    }

    @Override // com.android.systemui.statusbar.notification.row.StackScrollerDecorView
    protected View findSecondaryView() {
        return null;
    }

    public FooterViewBase(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mIsStowContentVisible = true;
        this.mIsFirstVisible = true;
    }

    protected View findStowContent() {
        return findViewById(R.id.rl_stow_content);
    }

    public void setStowContentVisible(boolean z) {
        View view;
        if (this.mIsStowContentVisible == z || (view = this.mShowStowContent) == null) {
            return;
        }
        view.setVisibility(z ? 0 : 8);
        this.mIsStowContentVisible = z;
    }

    public void setStowButtonClickListener(View.OnClickListener onClickListener) {
        View view = this.mShowStowContent;
        if (view != null) {
            view.setOnClickListener(onClickListener);
        }
    }

    @Override // android.view.View
    public void setVisibility(int i) {
        if (ColorOSFeatureOption.isColorOSStyle() && i == 0) {
            i = 4;
        }
        super.setVisibility(i);
    }
}
