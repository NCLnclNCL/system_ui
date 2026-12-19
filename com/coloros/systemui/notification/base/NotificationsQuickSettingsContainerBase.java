package com.coloros.systemui.notification.base;

import android.app.Fragment;
import android.content.Context;
import android.graphics.Paint;
import android.graphics.Path;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewStub;
import android.widget.FrameLayout;
import com.android.settingslib.Utils;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.fragments.FragmentHostManager;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.statusbar.SysuiStatusBarStateController;
import com.android.systemui.statusbar.notification.AboveShelfObserver;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationsQuickSettingsContainerBase extends FrameLayout implements ViewStub.OnInflateListener, FragmentHostManager.FragmentListener, AboveShelfObserver.HasViewAboveShelfChangedListener {
    protected static final int DENSITY_DPI_320 = 320;
    protected static final int DENSITY_DPI_660 = 660;
    public static final String TAG = "NotificationInfoBase";
    private boolean mAlwaysRoundBothCorners;
    protected float mCorner;
    protected boolean mIsCustomizerShowing;
    protected float mOutlineRadius;
    protected Paint mPaint;
    protected Path mPath;
    protected final SysuiStatusBarStateController mStatusBarStateController;

    public void onFragmentViewCreated(String str, Fragment fragment) {
    }

    public void onHasViewsAboveShelfChanged(boolean z) {
    }

    public void onInflate(ViewStub viewStub, View view) {
    }

    public NotificationsQuickSettingsContainerBase(@NonNull Context context, @Nullable AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mStatusBarStateController = (SysuiStatusBarStateController) Dependency.get(StatusBarStateController.class);
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mAlwaysRoundBothCorners = getResources().getBoolean(R.bool.config_clipNotificationsToOutline);
        this.mOutlineRadius = getResources().getDimension(R.dimen.notification_shadow_radius);
        if (!this.mAlwaysRoundBothCorners) {
            this.mOutlineRadius = getResources().getDimensionPixelSize(Utils.getThemeAttr(this.mContext, android.R.attr.dialogCornerRadius));
        }
        this.mCorner = this.mOutlineRadius * 3.333f;
        this.mPaint = new Paint();
        this.mPaint.setAntiAlias(true);
        this.mPaint.setColor(-1);
    }

    protected void setCustomizerShowing(boolean z) {
        this.mIsCustomizerShowing = z;
    }
}
