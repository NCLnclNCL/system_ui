package com.android.systemui.statusbar.notification.row;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ImageView;
import com.android.settingslib.Utils;
import com.android.systemui.R;
import com.android.systemui.statusbar.notification.stack.ExpandableViewState;
import com.color.support.util.ColorDarkModeUtil;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.systemui.notification.base.FooterViewBase;

/* JADX INFO: loaded from: classes2.dex */
public class FooterView extends FooterViewBase {
    private final int mClearAllTopPadding;
    private FooterViewButton mDismissButton;
    private FooterViewButton mManageButton;

    public FooterView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mClearAllTopPadding = context.getResources().getDimensionPixelSize(R.dimen.clear_all_padding_top);
    }

    @Override // com.coloros.systemui.notification.base.FooterViewBase, com.android.systemui.statusbar.notification.row.StackScrollerDecorView
    protected View findContentView() {
        return findViewById(R.id.content);
    }

    @Override // com.coloros.systemui.notification.base.FooterViewBase, com.android.systemui.statusbar.notification.row.StackScrollerDecorView
    protected View findSecondaryView() {
        return findViewById(R.id.dismiss_text);
    }

    @Override // com.android.systemui.statusbar.notification.row.StackScrollerDecorView, android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mDismissButton = (FooterViewButton) findSecondaryView();
        this.mManageButton = (FooterViewButton) findViewById(R.id.manage_text);
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mShowStowContent = findStowContent();
            setStowContentVisible(false);
            setFirstVisible(false);
            this.mDismissButton.setTextSize(0, getContext().getResources().getDimensionPixelSize(R.dimen.notification_footer_dismiss_text_size));
        }
    }

    public void setTextColor(int i) {
        this.mManageButton.setTextColor(i);
        this.mDismissButton.setTextColor(i);
    }

    public void setManageButtonClickListener(View.OnClickListener onClickListener) {
        this.mManageButton.setOnClickListener(onClickListener);
    }

    public void setDismissButtonClickListener(View.OnClickListener onClickListener) {
        this.mDismissButton.setOnClickListener(onClickListener);
    }

    public boolean isOnEmptySpace(float f, float f2) {
        return f < this.mContent.getX() || f > this.mContent.getX() + ((float) this.mContent.getWidth()) || f2 < this.mContent.getY() || f2 > this.mContent.getY() + ((float) this.mContent.getHeight());
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        Drawable drawable;
        super.onConfigurationChanged(configuration);
        this.mDismissButton.setText(R.string.clear_all_notifications_text);
        this.mDismissButton.setContentDescription(this.mContext.getString(R.string.accessibility_clear_all));
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mManageButton.setContentDescription(this.mContext.getString(R.string.notification_menu_delete_description));
            if (ColorOSFeatureOption.isScreenStickingSupport() && ColorDarkModeUtil.isNightMode(getContext())) {
                drawable = getResources().getDrawable(R.drawable.qs_background_primary_compass, getContext().getTheme());
            } else {
                drawable = getResources().getDrawable(R.drawable.qs_background_primary, getContext().getTheme());
            }
            setBackground(drawable);
            setTextColor(getResources().getColor(R.color.quick_settings_normal_text_color, getContext().getTheme()));
            this.mManageButton.setBackgroundTintList(ColorStateList.valueOf(Utils.getColorAttrDefaultColor(this.mContext, android.R.attr.colorForeground)));
            return;
        }
        this.mManageButton.setText(R.string.manage_notifications_text);
        this.mManageButton.setContentDescription(this.mContext.getString(R.string.accessibility_manage_notification));
    }

    public boolean isButtonVisible() {
        return this.mManageButton.getAlpha() != 0.0f;
    }

    @Override // com.android.systemui.statusbar.notification.row.ExpandableView
    public ExpandableViewState createExpandableViewState() {
        return new FooterViewState();
    }

    public class FooterViewState extends ExpandableViewState {
        public FooterViewState() {
        }

        @Override // com.android.systemui.statusbar.notification.stack.ExpandableViewState, com.android.systemui.statusbar.notification.stack.ViewState
        public void applyToView(View view) {
            super.applyToView(view);
            if (view instanceof FooterView) {
                FooterView footerView = (FooterView) view;
                footerView.setContentVisible((this.clipTopAmount < FooterView.this.mClearAllTopPadding) && footerView.isVisible());
            }
        }
    }

    public void setFirstVisible(boolean z) {
        if (this.mIsFirstVisible != z) {
            this.mManageButton.setVisibility(z ? 0 : 8);
            this.mIsFirstVisible = z;
        }
    }

    public void onUiModeChanged() {
        ImageView imageView = (ImageView) findViewById(R.id.iv_more_icon);
        ImageView imageView2 = (ImageView) findViewById(R.id.ib_show_stow);
        if (imageView != null) {
            imageView.setImageResource(R.drawable.ic_notification_more);
        }
        if (imageView2 != null) {
            imageView2.setImageResource(R.drawable.ic_notification_show_stow);
        }
        this.mDismissButton = (FooterViewButton) findSecondaryView();
        this.mDismissButton.setTextSize(0, getContext().getResources().getDimensionPixelSize(R.dimen.notification_footer_dismiss_text_size));
    }
}
