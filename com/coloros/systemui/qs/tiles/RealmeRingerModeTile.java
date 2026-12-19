package com.coloros.systemui.qs.tiles;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioManager;
import android.widget.Switch;
import com.android.systemui.R;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSHost;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.coloros.common.util.LogUtil;
import javax.inject.Inject;

/* JADX INFO: loaded from: classes2.dex */
public class RealmeRingerModeTile extends RingerModeTile {
    private static final int VIBRATOR_TIME = 50;
    private AudioManager mAudioManager;
    private boolean mClicked;
    private final BroadcastReceiver mReceiver;

    @Override // com.coloros.systemui.qs.tiles.RingerModeTile, com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public int getMetricsCategory() {
        return 119;
    }

    @Inject
    public RealmeRingerModeTile(QSHost qSHost) {
        super(qSHost);
        this.mClicked = false;
        this.mReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.qs.tiles.RealmeRingerModeTile.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                if ("android.media.INTERNAL_RINGER_MODE_CHANGED_ACTION".equals(intent.getAction())) {
                    int ringerModeInternal = RealmeRingerModeTile.this.mAudioManager.getRingerModeInternal();
                    LogUtil.normal(LogUtil.TAG_STATUSBAR, RealmeRingerModeTile.this.TAG, "onReceive INTERNAL_RINGER_MODE_CHANGED_ACTION:ringstate = " + ringerModeInternal);
                    RealmeRingerModeTile.this.refreshState();
                }
            }
        };
        this.mAudioManager = (AudioManager) this.mContext.getSystemService("audio");
    }

    @Override // com.coloros.systemui.qs.tiles.RingerModeTile, com.android.systemui.qs.tileimpl.QSTileImpl
    public QSTile.BooleanState newTileState() {
        return new QSTile.BooleanState();
    }

    @Override // com.coloros.systemui.qs.tiles.RingerModeTile, com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public CharSequence getTileLabel() {
        return this.mContext.getString(R.string.state_button_silence);
    }

    @Override // com.coloros.systemui.qs.tiles.RingerModeTile, com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleClick() {
        this.mClicked = true;
        if (((QSTile.BooleanState) this.mState).value) {
            refreshState(RESET_DO_ANIM);
        }
        setRingMode();
    }

    @Override // com.coloros.systemui.qs.tiles.RingerModeTile, com.android.systemui.qs.tileimpl.QSTileImpl
    public Intent getLongClickIntent() {
        Intent intent = new Intent("android.settings.SOUND_SETTINGS");
        intent.addFlags(268468224);
        return intent;
    }

    @Override // com.coloros.systemui.qs.tiles.RingerModeTile, com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleSetListening(boolean z) {
        if (z) {
            IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction("android.media.INTERNAL_RINGER_MODE_CHANGED_ACTION");
            this.mContext.registerReceiver(this.mReceiver, intentFilter);
        } else {
            try {
                this.mContext.unregisterReceiver(this.mReceiver);
            } catch (IllegalArgumentException unused) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "unregisterReceiver error");
            }
        }
    }

    @Override // com.coloros.systemui.qs.tiles.RingerModeTile
    public void setRingMode() {
        int ringerModeInternal = this.mAudioManager.getRingerModeInternal();
        LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "setRingMode_ringMode:" + ringerModeInternal);
        if (ringerModeInternal == 0) {
            this.mAudioManager.setRingerModeInternal(2);
        } else if (1 == ringerModeInternal) {
            this.mAudioManager.setRingerModeInternal(0);
        } else {
            this.mAudioManager.setRingerModeInternal(1);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.coloros.systemui.qs.tiles.RingerModeTile, com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleUpdateState(QSTile.BooleanState booleanState, Object obj) {
        if (obj == RESET_DO_ANIM) {
            booleanState.doAnim = false;
            return;
        }
        booleanState.value = this.mAudioManager.getRingerModeInternal() != 0;
        booleanState.contentDescription = this.mContext.getString(R.string.state_button_silence);
        booleanState.expandedAccessibilityClassName = Switch.class.getName();
        booleanState.state = 2;
        booleanState.doAnim = false;
        updateQSTileState(booleanState);
    }

    @Override // com.coloros.systemui.qs.tiles.RingerModeTile, com.android.systemui.plugins.qs.QSTile
    public QSTile.Icon getDefaultIcon() {
        return QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_mute_active_icon);
    }

    private void updateQSTileState(QSTile.BooleanState booleanState) {
        int i;
        int ringerModeInternal = this.mAudioManager.getRingerModeInternal();
        int i2 = -1;
        if (ringerModeInternal == 0) {
            i2 = R.drawable.status_bar_qs_mute_active;
            i = R.string.state_button_silence;
        } else if (ringerModeInternal == 1) {
            i2 = R.drawable.ic_systemui_icon_volume_ringer_vibrate;
            i = R.string.state_button_ringmode_vibrate;
        } else if (ringerModeInternal != 2) {
            i = -1;
        } else {
            i2 = R.drawable.status_bar_qs_mute_inactive;
            i = R.string.state_button_ringmode_normal;
        }
        booleanState.icon = QSTileImpl.ResourceIcon.get(i2);
        booleanState.label = this.mContext.getString(i);
    }
}
