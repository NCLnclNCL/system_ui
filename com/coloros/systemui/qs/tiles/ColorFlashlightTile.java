package com.coloros.systemui.qs.tiles;

import android.app.ActivityManager;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.widget.Switch;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSHost;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.android.systemui.qs.tiles.FlashlightTile;
import com.android.systemui.statusbar.policy.FlashlightController;
import com.coloros.systemui.qs.observer.FlashlightAvailableObserver;
import com.coloros.systemui.qs.util.QsSettingsValueProxy;
import javax.inject.Inject;

/* JADX INFO: loaded from: classes2.dex */
public class ColorFlashlightTile extends FlashlightTile {
    private FlashlightAvailableObserver mFlashlightAvailableObserver;
    private boolean mFlashlightUnAvailable;
    private HandlerFlashlight mHandle;

    @Inject
    public ColorFlashlightTile(QSHost qSHost, FlashlightController flashlightController) {
        super(qSHost, flashlightController);
        this.mFlashlightAvailableObserver = new FlashlightAvailableObserver() { // from class: com.coloros.systemui.qs.tiles.ColorFlashlightTile.1
            @Override // com.coloros.systemui.common.observer.AbstractObserver
            protected void onChange(boolean z) {
                super.onChange(z);
                ColorFlashlightTile colorFlashlightTile = ColorFlashlightTile.this;
                colorFlashlightTile.mFlashlightUnAvailable = QsSettingsValueProxy.getFlashlightUnAvailable(colorFlashlightTile.mContext, 0) == 1;
                ColorFlashlightTile.this.refreshState();
            }
        };
        this.mHandle = new HandlerFlashlight((Looper) Dependency.get(Dependency.QS_BG_LOOPER));
    }

    @Override // com.android.systemui.qs.tiles.FlashlightTile, com.android.systemui.qs.tileimpl.QSTileImpl
    public QSTile.BooleanState newTileState() {
        return new QSTile.BooleanState();
    }

    @Override // com.android.systemui.qs.tiles.FlashlightTile, com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public CharSequence getTileLabel() {
        return this.mContext.getString(R.string.state_button_flashlight);
    }

    @Override // com.android.systemui.qs.tiles.FlashlightTile, com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleSetListening(boolean z) {
        if (z) {
            this.mFlashlightUnAvailable = QsSettingsValueProxy.getFlashlightUnAvailable(this.mContext, 0) == 1;
            this.mFlashlightAvailableObserver.registerForUserSwitch(this.mContext, -1, false);
        } else {
            this.mFlashlightAvailableObserver.unregister(this.mContext);
        }
    }

    @Override // com.android.systemui.qs.tiles.FlashlightTile, com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleClick() {
        if (ActivityManager.isUserAMonkey() || ((QSTile.BooleanState) this.mState).state == 0) {
            return;
        }
        if (((QSTile.BooleanState) this.mState).value) {
            refreshState(RESET_DO_ANIM);
        }
        this.mClicked = true;
        boolean z = !((QSTile.BooleanState) this.mState).value;
        refreshState(Boolean.valueOf(z));
        this.mHandle.obtainMessage(1, Boolean.valueOf(z)).sendToTarget();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.systemui.qs.tiles.FlashlightTile, com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleUpdateState(QSTile.BooleanState booleanState, Object obj) {
        if (obj == RESET_DO_ANIM) {
            booleanState.doAnim = false;
            return;
        }
        if (booleanState.slash == null) {
            booleanState.slash = new QSTile.SlashState();
        }
        booleanState.label = this.mContext.getString(R.string.state_button_flashlight);
        if (!this.mFlashlightController.isAvailable() || this.mFlashlightUnAvailable) {
            booleanState.icon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_flashlight_unavailable);
            booleanState.slash.isSlashed = true;
            booleanState.contentDescription = this.mContext.getString(R.string.accessibility_quick_settings_flashlight_unavailable);
            booleanState.state = 0;
            return;
        }
        if (obj instanceof Boolean) {
            boolean zBooleanValue = ((Boolean) obj).booleanValue();
            if (zBooleanValue == booleanState.value) {
                return;
            }
            if (booleanState.value != zBooleanValue && zBooleanValue && this.mClicked) {
                booleanState.doAnim = true;
                this.mClicked = false;
            }
            booleanState.value = zBooleanValue;
        } else {
            boolean zIsEnabled = this.mFlashlightController.isEnabled();
            if (booleanState.value != zIsEnabled && zIsEnabled && this.mClicked) {
                booleanState.doAnim = true;
                this.mClicked = false;
            }
            booleanState.value = zIsEnabled;
        }
        booleanState.icon = QSTileImpl.ResourceIcon.get(booleanState.value ? R.drawable.status_bar_qs_flashlight_active : R.drawable.status_bar_qs_flashlight_inactive);
        booleanState.slash.isSlashed = !booleanState.value;
        booleanState.contentDescription = this.mContext.getString(R.string.quick_settings_flashlight_label);
        booleanState.expandedAccessibilityClassName = Switch.class.getName();
        booleanState.state = booleanState.value ? 2 : 1;
        booleanState.animIcon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_flashlight_anim);
    }

    protected final class HandlerFlashlight extends Handler {
        private static final int SET_FLASHLIGHT = 1;

        protected HandlerFlashlight(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message.what == 1) {
                ColorFlashlightTile.this.mFlashlightController.setFlashlight(((Boolean) message.obj).booleanValue());
            }
        }
    }

    @Override // com.android.systemui.plugins.qs.QSTile
    public QSTile.Icon getDefaultIcon() {
        return QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_flashlight_inactive);
    }
}
