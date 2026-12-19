package com.coloros.systemui.qs.qstileimpl;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.widget.FrameLayout;
import android.widget.ImageView;
import com.android.systemui.R;
import com.android.systemui.plugins.qs.QSIconView;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.tileimpl.QSTileView;
import com.color.compat.content.res.ConfigurationNative;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.util.ScreenUtils;

/* JADX INFO: loaded from: classes2.dex */
public class ColorQSTileView extends QSTileView {
    private static final int LABEL_SINGLE_LINE = 1;
    private static final int MAX_LABEL_LINES = 2;
    private static final String TAG = "ColorQSTileView";
    private int mLastFlipFont;
    private CharSequence mLastSecondaryLabel;
    private ImageView mPadLock;

    public ColorQSTileView(Context context, QSIconView qSIconView) {
        super(context, qSIconView);
        this.mLastFlipFont = 0;
        addPadLockView(context);
    }

    public ColorQSTileView(Context context, QSIconView qSIconView, boolean z) {
        super(context, qSIconView, z);
        this.mLastFlipFont = 0;
        Configuration configuration = getResources().getConfiguration();
        if (configuration != null) {
            this.mLastFlipFont = ConfigurationNative.getFlipFont(configuration);
        }
        setTextViewTypeface();
        addPadLockView(context);
    }

    private void addPadLockView(Context context) {
        if (getIconWithBackground() == null) {
            return;
        }
        this.mPadLock = new ImageView(context);
        this.mPadLock.setVisibility(8);
        this.mPadLock.setImageResource(R.drawable.ic_info);
        this.mPadLock.setImageTintList(context.getColorStateList(R.color.status_bar_qs_user_icon_default_gray));
        int iDip2px = ScreenUtils.dip2px(context, 8.0f);
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(iDip2px, iDip2px);
        layoutParams.gravity = 8388661;
        int i = iDip2px / 2;
        layoutParams.setMarginsRelative(0, i, i, 0);
        getIconWithBackground().addView(this.mPadLock, layoutParams);
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileView, android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        int flipFont;
        super.onConfigurationChanged(configuration);
        if (configuration == null || (flipFont = ConfigurationNative.getFlipFont(configuration)) == this.mLastFlipFont) {
            return;
        }
        this.mLastFlipFont = flipFont;
        setTextViewTypeface();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileView, com.android.systemui.qs.tileimpl.QSTileBaseView
    protected void handleStateChanged(QSTile.State state) {
        super.handleStateChanged(state);
        ImageView imageView = this.mPadLock;
        if (imageView != null) {
            imageView.setVisibility(state.disabledByPolicy ? 0 : 8);
        }
        if (TextUtils.isEmpty(this.mLastSecondaryLabel) && TextUtils.isEmpty(state.secondaryLabel)) {
            if (this.mLabel.getLineCount() > 2) {
                this.mLabel.setSingleLine();
                this.mLabel.setSelected(true);
            } else if (this.mLabel.getMaxLines() == 1) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "mLabel.setSingleLine: false");
                this.mLabel.setSingleLine(false);
            }
        } else if (!TextUtils.isEmpty(state.secondaryLabel) && this.mLabel.getMaxLines() != 1) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "mLabel.setSingleLine()");
            this.mLabel.setSingleLine();
            this.mLabel.setSelected(true);
        }
        this.mLastSecondaryLabel = state.secondaryLabel;
    }

    private void setTextViewTypeface() {
        if (this.mLabel != null) {
            this.mLabel.setTypeface(Typeface.DEFAULT);
        }
        if (this.mSecondLine != null) {
            this.mSecondLine.setTypeface(Typeface.DEFAULT);
        }
    }
}
