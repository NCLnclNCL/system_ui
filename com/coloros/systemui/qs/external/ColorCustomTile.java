package com.coloros.systemui.qs.external;

import android.app.OppoActivityManager;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.os.Binder;
import android.os.RemoteException;
import com.android.systemui.R;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSTileHost;
import com.android.systemui.qs.external.CustomTile;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.util.StatusBarUtils;
import java.util.function.Supplier;

/* JADX INFO: loaded from: classes2.dex */
public class ColorCustomTile extends CustomTile {
    private ColorCustomTile(QSTileHost qSTileHost, String str) {
        super(qSTileHost, str);
    }

    @Override // com.android.systemui.qs.external.CustomTile, com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleClick() {
        if (this.mTile.getState() == 0) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "Handle click, state is unavailable.");
            return;
        }
        try {
            LogUtil.internal(LogUtil.TAG_STATUSBAR, this.TAG, "Adding token");
            this.mWindowManager.addWindowToken(this.mToken, 2035, 0);
            this.mIsTokenGranted = true;
        } catch (RemoteException unused) {
        }
        try {
            handleAppFromControlCenter();
            if (this.mServiceManager.isActiveTile()) {
                this.mServiceManager.setBindRequested(true);
                this.mService.onStartListening();
            }
            this.mService.onClick(this.mToken);
        } catch (RemoteException unused2) {
        }
    }

    @Override // com.android.systemui.qs.external.CustomTile, com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleUpdateState(QSTile.State state, Object obj) {
        Drawable drawableLoadDrawable;
        int i;
        int state2 = this.mTile.getState();
        if (this.mServiceManager.hasPendingBind()) {
            state2 = 0;
        }
        state.state = state2;
        try {
            drawableLoadDrawable = this.mTile.getIcon().loadDrawable(this.mContext);
        } catch (Exception unused) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "Invalid icon, forcing into unavailable state");
            state.state = 0;
            drawableLoadDrawable = this.mDefaultIcon.loadDrawable(this.mContext);
        }
        drawableLoadDrawable.mutate();
        Resources resources = this.mContext.getResources();
        if (state.state == 0) {
            i = R.color.status_bar_qs_tile_icon_color_unavailable;
        } else {
            i = state.state == 2 ? R.color.status_bar_qs_tile_icon_color_active : R.color.status_bar_qs_tile_icon_color_inactive;
        }
        drawableLoadDrawable.setTint(resources.getColor(i));
        Drawable drawable = this.mContext.getResources().getDrawable(R.drawable.status_bar_qs_custom_icon_bg, this.mContext.getTheme());
        int dimensionPixelSize = this.mContext.getResources().getDimensionPixelSize(R.dimen.qs_tile_icon_real_size);
        final Drawable drawableCompoundBitmap = StatusBarUtils.compoundBitmap(drawableLoadDrawable, drawable, dimensionPixelSize, dimensionPixelSize);
        state.iconSupplier = new Supplier() { // from class: com.coloros.systemui.qs.external.-$$Lambda$ColorCustomTile$imaiI9r1EKMZ0ADs8Sm4dI3E_PA
            @Override // java.util.function.Supplier
            public final Object get() {
                return ColorCustomTile.lambda$handleUpdateState$0(drawableCompoundBitmap);
            }
        };
        state.label = this.mTile.getLabel();
        CharSequence subtitle = this.mTile.getSubtitle();
        if (subtitle != null && subtitle.length() > 0) {
            state.secondaryLabel = subtitle;
        } else {
            state.secondaryLabel = null;
        }
        if (this.mTile.getContentDescription() != null) {
            state.contentDescription = this.mTile.getContentDescription();
        } else {
            state.contentDescription = state.label;
        }
    }

    static /* synthetic */ QSTile.Icon lambda$handleUpdateState$0(Drawable drawable) {
        Drawable.ConstantState constantState = drawable.getConstantState();
        if (constantState != null) {
            return new QSTileImpl.DrawableIcon(constantState.newDrawable());
        }
        return null;
    }

    public static CustomTile create(QSTileHost qSTileHost, String str) {
        if (str == null || !str.startsWith(CustomTile.PREFIX) || !str.endsWith(NavigationBarInflaterView.KEY_CODE_END)) {
            throw new IllegalArgumentException("Bad custom tile spec: " + str);
        }
        String strSubstring = str.substring(7, str.length() - 1);
        if (strSubstring.isEmpty()) {
            throw new IllegalArgumentException("Empty custom tile spec action");
        }
        return new ColorCustomTile(qSTileHost, strSubstring);
    }

    @Override // com.android.systemui.plugins.qs.QSTile
    public Supplier<QSTile.Icon> getTileIconSupplier() {
        Drawable drawableLoadDrawable;
        try {
            drawableLoadDrawable = this.mTile.getIcon().loadDrawable(this.mContext);
        } catch (Exception unused) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "getTileIconSupplier, Invalid icon, forcing into unavailable state");
            drawableLoadDrawable = this.mDefaultIcon.loadDrawable(this.mContext);
        }
        drawableLoadDrawable.mutate();
        drawableLoadDrawable.setTint(this.mContext.getResources().getColor(R.color.status_bar_qs_tile_icon_color_inactive));
        Drawable drawable = this.mContext.getResources().getDrawable(R.drawable.status_bar_qs_custom_icon_bg);
        int dimensionPixelSize = this.mContext.getResources().getDimensionPixelSize(R.dimen.qs_tile_icon_real_size);
        final Drawable drawableCompoundBitmap = StatusBarUtils.compoundBitmap(drawableLoadDrawable, drawable, dimensionPixelSize, dimensionPixelSize);
        return new Supplier() { // from class: com.coloros.systemui.qs.external.-$$Lambda$ColorCustomTile$y3ChtdXQhXJdD-Wn5gY1VVhfIGA
            @Override // java.util.function.Supplier
            public final Object get() {
                return ColorCustomTile.lambda$getTileIconSupplier$1(drawableCompoundBitmap);
            }
        };
    }

    static /* synthetic */ QSTile.Icon lambda$getTileIconSupplier$1(Drawable drawable) {
        Drawable.ConstantState constantState = drawable.getConstantState();
        if (constantState != null) {
            return new QSTileImpl.DrawableIcon(constantState.newDrawable());
        }
        return null;
    }

    private void handleAppFromControlCenter() {
        OppoActivityManager oppoActivityManager = new OppoActivityManager();
        try {
            int packageUidAsUser = this.mContext.getPackageManager().getPackageUidAsUser(this.mComponent.getPackageName(), Binder.getCallingUserHandle().getIdentifier());
            LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "handleAppFromControlCenter: uid=" + packageUidAsUser);
            oppoActivityManager.handleAppFromControlCenter(this.mComponent.getPackageName(), packageUidAsUser);
        } catch (Exception unused) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "handleAppFromControlCenter error");
        }
    }
}
