package com.coloros.systemui.notification.base;

import android.content.Context;
import android.graphics.Paint;
import android.graphics.Path;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import com.android.systemui.Dependency;
import com.android.systemui.Dumpable;
import com.android.systemui.R;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.statusbar.SysuiStatusBarStateController;
import com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout;
import java.io.FileDescriptor;
import java.io.PrintWriter;

/* JADX INFO: loaded from: classes2.dex */
public class ExpandableViewBase extends FrameLayout implements Dumpable {
    private int mBackgroundPadding;
    protected Paint mPaint;
    protected Path mPath;
    protected final SysuiStatusBarStateController mStatusBarStateController;

    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
    }

    public ViewGroup getTransientContainer() {
        return null;
    }

    public boolean isHeadsUp() {
        return false;
    }

    public boolean isHeadsUpAnimatingAway() {
        return false;
    }

    public boolean isPinned() {
        return false;
    }

    public ExpandableViewBase(@NonNull Context context, @Nullable AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mStatusBarStateController = (SysuiStatusBarStateController) Dependency.get(StatusBarStateController.class);
        this.mBackgroundPadding = getResources().getDimensionPixelOffset(R.dimen.notification_background_side_padding_max);
        this.mPaint = new Paint();
        this.mPaint.setAntiAlias(true);
        this.mPaint.setColor(-1);
    }

    public int getBgHorizontalPadding() {
        ViewGroup viewGroup = (ViewGroup) getParent();
        boolean z = viewGroup != null && (viewGroup instanceof NotificationStackScrollLayout) && ((NotificationStackScrollLayout) viewGroup).getExpandedHeight() > 0.0f;
        if ((isPinned() || isHeadsUpAnimatingAway()) && !z) {
            return this.mBackgroundPadding;
        }
        return 0;
    }

    public void makeQuickSettingsContainerInvalidate() {
        ViewGroup viewGroup;
        ViewGroup viewGroup2 = (ViewGroup) getParent();
        if (viewGroup2 == null || (viewGroup = (ViewGroup) viewGroup2.getParent()) == null) {
            return;
        }
        viewGroup.invalidate();
    }
}
