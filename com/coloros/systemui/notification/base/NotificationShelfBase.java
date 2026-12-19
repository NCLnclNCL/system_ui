package com.coloros.systemui.notification.base;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import com.android.systemui.R;
import com.android.systemui.statusbar.notification.row.ActivatableNotificationView;
import com.android.systemui.statusbar.notification.row.FooterViewButton;
import com.coloros.common.feature.ColorOSFeatureOption;

/* JADX INFO: loaded from: classes2.dex */
public abstract class NotificationShelfBase extends ActivatableNotificationView {
    protected final int KEYGUARD;
    protected final int NOT_KEYGUARD;
    protected final int QS_EXPAND_AND_KEYGUARD_STATE;
    protected final int QS_EXPAND_STATE;
    protected final int SHARE_LOCK;
    protected FooterViewButton mCleanAllBtn;
    protected int mDarkTopPadding;
    protected boolean mFooterShowDismiss;
    protected ImageView mIbStowIcon;
    protected boolean mIsStowContentVisible;
    protected int mLastViewScreenState;
    protected ImageView mStowIcon;
    protected RelativeLayout mStowLayout;

    public NotificationShelfBase(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mIsStowContentVisible = true;
        this.KEYGUARD = 0;
        this.QS_EXPAND_AND_KEYGUARD_STATE = 1;
        this.QS_EXPAND_STATE = 2;
        this.SHARE_LOCK = 3;
        this.NOT_KEYGUARD = 4;
        this.mLastViewScreenState = -1;
    }

    protected void setCleanAllBtnVisible(int i) {
        FooterViewButton footerViewButton = this.mCleanAllBtn;
        if (footerViewButton != null) {
            footerViewButton.setVisibility(i);
        }
    }

    protected void setStowContentVisible(boolean z) {
        RelativeLayout relativeLayout;
        if (this.mIsStowContentVisible == z || (relativeLayout = this.mStowLayout) == null) {
            return;
        }
        relativeLayout.setVisibility(z ? 0 : 8);
        this.mIsStowContentVisible = z;
    }

    protected void setStowButtonClickListener(View.OnClickListener onClickListener) {
        RelativeLayout relativeLayout = this.mStowLayout;
        if (relativeLayout != null) {
            relativeLayout.setOnClickListener(onClickListener);
        }
    }

    protected void setCleanAllBtnVisible(boolean z) {
        if (z) {
            setCleanAllBtnVisible(0);
        } else {
            setCleanAllBtnVisible(8);
        }
        this.mFooterShowDismiss = z;
    }

    @Override // com.android.systemui.statusbar.notification.row.ActivatableNotificationView
    protected void initBackground() {
        super.initBackground();
        if (ColorOSFeatureOption.isColorOSStyle()) {
            this.mBackgroundDimmed.setCustomBackground(R.drawable.notification_material_shelf_dimmed_bg);
        }
    }
}
