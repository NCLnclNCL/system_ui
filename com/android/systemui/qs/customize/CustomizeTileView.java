package com.android.systemui.qs.customize;

import android.content.Context;
import android.widget.TextView;
import com.android.systemui.plugins.qs.QSIconView;
import com.android.systemui.plugins.qs.QSTile;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.systemui.qs.qstileimpl.ColorQSTileView;

/* JADX INFO: loaded from: classes2.dex */
public class CustomizeTileView extends ColorQSTileView {
    private boolean mShowAppLabel;

    @Override // com.android.systemui.qs.tileimpl.QSTileBaseView
    protected boolean animationsEnabled() {
        return false;
    }

    public CustomizeTileView(Context context, QSIconView qSIconView) {
        super(context, qSIconView);
    }

    public void setShowAppLabel(boolean z) {
        this.mShowAppLabel = z;
        this.mSecondLine.setVisibility(z ? 0 : 8);
        this.mLabel.setSingleLine(z);
    }

    @Override // com.coloros.systemui.qs.qstileimpl.ColorQSTileView, com.android.systemui.qs.tileimpl.QSTileView, com.android.systemui.qs.tileimpl.QSTileBaseView
    public void handleStateChanged(QSTile.State state) {
        super.handleStateChanged(state);
        this.mSecondLine.setVisibility(this.mShowAppLabel ? 0 : 8);
        if (ColorOSFeatureOption.isColorOSQuickSettings()) {
            this.mSecondLine.setSelected(this.mShowAppLabel);
        }
    }

    public TextView getAppLabel() {
        return this.mSecondLine;
    }
}
