package com.coloros.systemui.qs.tiles;

import android.app.ActivityManager;
import android.content.Intent;
import android.widget.Button;
import androidx.mediarouter.media.MediaRouter;
import com.android.systemui.R;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSHost;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.coloros.systemui.common.observer.IObserverListener;
import com.coloros.systemui.common.observer.SuperPowerSaveSettingsObserver;
import com.coloros.systemui.common.settingsvalue.CommonSettingsValueProxy;
import com.coloros.systemui.common.statusbar.feature.StatusBarFeatureOption;
import javax.inject.Inject;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/* JADX INFO: compiled from: SuperPowerSaveModeTile.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(bv = {1, 0, 3}, d1 = {"\u0000R\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\r\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u0000\n\u0002\b\u0004\u0018\u0000 \u001d2\b\u0012\u0004\u0012\u00020\u00020\u0001:\u0001\u001dB\u000f\b\u0007\u0012\u0006\u0010\u0003\u001a\u00020\u0004¢\u0006\u0002\u0010\u0005J\n\u0010\n\u001a\u0004\u0018\u00010\u000bH\u0016J\n\u0010\f\u001a\u0004\u0018\u00010\rH\u0016J\b\u0010\u000e\u001a\u00020\u000fH\u0016J\b\u0010\u0010\u001a\u00020\u0011H\u0016J\b\u0010\u0012\u001a\u00020\u0013H\u0014J\u0010\u0010\u0014\u001a\u00020\u00132\u0006\u0010\u0015\u001a\u00020\u0016H\u0014J\u001a\u0010\u0017\u001a\u00020\u00132\u0006\u0010\u0018\u001a\u00020\u00022\b\u0010\u0019\u001a\u0004\u0018\u00010\u001aH\u0014J\b\u0010\u001b\u001a\u00020\u0016H\u0016J\b\u0010\u001c\u001a\u00020\u0002H\u0016R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001e"}, d2 = {"Lcom/coloros/systemui/qs/tiles/SuperPowerSaveModeTile;", "Lcom/android/systemui/qs/tileimpl/QSTileImpl;", "Lcom/android/systemui/plugins/qs/QSTile$BooleanState;", "host", "Lcom/android/systemui/qs/QSHost;", "(Lcom/android/systemui/qs/QSHost;)V", "mObserverListener", "Lcom/coloros/systemui/common/observer/IObserverListener;", "toggleStateRunnable", "Ljava/lang/Runnable;", "getDefaultIcon", "Lcom/android/systemui/plugins/qs/QSTile$Icon;", "getLongClickIntent", "Landroid/content/Intent;", "getMetricsCategory", "", "getTileLabel", "", "handleClick", "", "handleSetListening", "listening", "", "handleUpdateState", "state", "arg", "", "isAvailable", "newTileState", "Companion", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
public final class SuperPowerSaveModeTile extends QSTileImpl<QSTile.BooleanState> {
    public static final long TOGGLE_STATE_DELAY = 400;
    private final IObserverListener mObserverListener;
    private final Runnable toggleStateRunnable;

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public int getMetricsCategory() {
        return MediaRouter.GlobalMediaRouter.CallbackHandler.MSG_ROUTE_PRESENTATION_DISPLAY_CHANGED;
    }

    public static final /* synthetic */ QSTile.BooleanState access$getMState$p(SuperPowerSaveModeTile superPowerSaveModeTile) {
        return (QSTile.BooleanState) superPowerSaveModeTile.mState;
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    @Inject
    public SuperPowerSaveModeTile(@NotNull QSHost host) {
        super(host);
        Intrinsics.checkParameterIsNotNull(host, "host");
        this.toggleStateRunnable = new Runnable() { // from class: com.coloros.systemui.qs.tiles.SuperPowerSaveModeTile$toggleStateRunnable$1
            @Override // java.lang.Runnable
            public final void run() {
                if (SuperPowerSaveModeTile.access$getMState$p(this.this$0).value) {
                    return;
                }
                QSHost mHost = this.this$0.mHost;
                Intrinsics.checkExpressionValueIsNotNull(mHost, "mHost");
                CommonSettingsValueProxy.setSuperPowerSaveEnterAction(mHost.getContext(), 1);
            }
        };
        this.mObserverListener = new IObserverListener() { // from class: com.coloros.systemui.qs.tiles.SuperPowerSaveModeTile$mObserverListener$1
            @Override // com.coloros.systemui.common.observer.IObserverListener
            public final void onChange(boolean z) {
                this.this$0.refreshState();
            }
        };
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    @NotNull
    public QSTile.BooleanState newTileState() {
        return new QSTile.BooleanState();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public boolean isAvailable() {
        return StatusBarFeatureOption.isSuperPowerModeSupport() && ActivityManager.getCurrentUser() == 0;
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleClick() {
        this.mHost.collapsePanels();
        this.mClickHandler.postDelayed(this.toggleStateRunnable, 400L);
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleSetListening(boolean listening) {
        if (listening) {
            SuperPowerSaveSettingsObserver.getInstance().addListener(this.mObserverListener);
        } else {
            SuperPowerSaveSettingsObserver.getInstance().removeListener(this.mObserverListener);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleUpdateState(@NotNull QSTile.BooleanState state, @Nullable Object arg) {
        Intrinsics.checkParameterIsNotNull(state, "state");
        state.label = this.mContext.getString(R.string.state_button_super_power_save_mode);
        SuperPowerSaveSettingsObserver superPowerSaveSettingsObserver = SuperPowerSaveSettingsObserver.getInstance();
        Intrinsics.checkExpressionValueIsNotNull(superPowerSaveSettingsObserver, "SuperPowerSaveSettingsObserver.getInstance()");
        state.value = superPowerSaveSettingsObserver.isSuperPowerSaveState();
        state.icon = QSTileImpl.ResourceIcon.get(state.value ? R.drawable.status_bar_qs_super_power_save_active : R.drawable.status_bar_qs_super_power_save_inactive);
        state.contentDescription = this.mContext.getString(R.string.state_button_super_power_save_mode);
        state.expandedAccessibilityClassName = Button.class.getName();
        state.state = state.value ? 2 : 1;
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    @Nullable
    public Intent getLongClickIntent() {
        return new Intent("android.intent.action.POWER_USAGE_SUMMARY");
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    @NotNull
    public CharSequence getTileLabel() {
        String string = this.mContext.getString(R.string.state_button_super_power_save_mode);
        Intrinsics.checkExpressionValueIsNotNull(string, "mContext.getString(R.str…on_super_power_save_mode)");
        return string;
    }

    @Override // com.android.systemui.plugins.qs.QSTile
    @Nullable
    public QSTile.Icon getDefaultIcon() {
        return QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_super_power_save_inactive);
    }
}
