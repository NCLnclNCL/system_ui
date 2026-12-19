package com.coloros.systemui.qs.tiles;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioManager;
import android.provider.Settings;
import android.widget.Switch;
import com.android.systemui.R;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSHost;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.volume.VolumeSettingsValueProxy;
import javax.inject.Inject;

/* JADX INFO: loaded from: classes2.dex */
public class RingerModeTile extends QSTileImpl<QSTile.BooleanState> {
    private static final int VIBRATOR_TIME = 50;
    private AudioManager mAudioManager;
    private boolean mClicked;
    private final BroadcastReceiver mReceiver;

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public int getMetricsCategory() {
        return 119;
    }

    @Inject
    public RingerModeTile(QSHost qSHost) {
        super(qSHost);
        this.mClicked = false;
        this.mReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.qs.tiles.RingerModeTile.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                if ("android.media.INTERNAL_RINGER_MODE_CHANGED_ACTION".equals(intent.getAction())) {
                    int ringerModeInternal = RingerModeTile.this.mAudioManager.getRingerModeInternal();
                    LogUtil.normal(LogUtil.TAG_STATUSBAR, RingerModeTile.this.TAG, "onReceive INTERNAL_RINGER_MODE_CHANGED_ACTION:ringstate = " + ringerModeInternal);
                    RingerModeTile.this.refreshState();
                }
            }
        };
        this.mAudioManager = (AudioManager) this.mContext.getSystemService("audio");
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public QSTile.BooleanState newTileState() {
        return new QSTile.BooleanState();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl, com.android.systemui.plugins.qs.QSTile
    public CharSequence getTileLabel() {
        return this.mContext.getString(R.string.state_button_silence);
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    protected void handleClick() {
        this.mClicked = true;
        if (((QSTile.BooleanState) this.mState).value) {
            refreshState(RESET_DO_ANIM);
        }
        setRingMode();
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public Intent getLongClickIntent() {
        Intent intent = new Intent("android.settings.SOUND_SETTINGS");
        intent.addFlags(268468224);
        return intent;
    }

    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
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

    public void setRingMode() {
        int ringerModeInternal = this.mAudioManager.getRingerModeInternal();
        LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "setRingMode_ringMode:" + ringerModeInternal);
        if (ringerModeInternal == 0 || 1 == ringerModeInternal) {
            this.mAudioManager.setRingerModeInternal(2);
            return;
        }
        int i = Settings.System.getInt(this.mContext.getContentResolver(), VolumeSettingsValueProxy.KEY_VIBRATE_WHEN_SILENT_TOGGLE, 0);
        LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "setRingMode_vibrateWhenSilent:" + i);
        if (i == 0) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "setRingMode_from normal to silent mode, we should change to silent mode!");
            this.mAudioManager.setRingerModeInternal(0);
        } else {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, this.TAG, "setRingMode_from normal to vibrate mode, we should change to vibrate mode!");
            this.mAudioManager.setRingerModeInternal(1);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.android.systemui.qs.tileimpl.QSTileImpl
    public void handleUpdateState(QSTile.BooleanState booleanState, Object obj) {
        if (obj == RESET_DO_ANIM) {
            booleanState.doAnim = false;
            return;
        }
        int ringerModeInternal = this.mAudioManager.getRingerModeInternal();
        booleanState.label = this.mHost.getContext().getString(R.string.state_button_silence);
        if (booleanState.value != (ringerModeInternal != 2) && ringerModeInternal != 2 && this.mClicked) {
            booleanState.doAnim = true;
            this.mClicked = false;
        }
        booleanState.animIcon = QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_mute_anim);
        booleanState.value = ringerModeInternal != 2;
        booleanState.icon = QSTileImpl.ResourceIcon.get(2 == ringerModeInternal ? R.drawable.status_bar_qs_mute_inactive : R.drawable.status_bar_qs_mute_active);
        booleanState.contentDescription = this.mContext.getString(R.string.state_button_silence);
        booleanState.expandedAccessibilityClassName = Switch.class.getName();
        booleanState.state = booleanState.value ? 2 : 1;
    }

    @Override // com.android.systemui.plugins.qs.QSTile
    public QSTile.Icon getDefaultIcon() {
        return QSTileImpl.ResourceIcon.get(R.drawable.status_bar_qs_mute_inactive);
    }
}
