package com.coloros.systemui.keyguard.powersave;

import android.app.WallpaperManager;
import android.content.Context;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.aod.aodclock.constant.AodConstants;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.observer.IObserverListener;
import com.coloros.systemui.common.observer.SuperPowerSaveSettingsObserver;
import com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialMediator;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardSuperPowerSaveCtrl {
    private static final String AUTO_PLAY_SWITCH = "oppo_pictorial_auto_play";
    private static final String COLOROS_FACE_SECURITY_VERIFY_SWITCH = "coloros_face_security_verify_switch";
    private static final String COLOROS_FACE_UNLOCK_APP_ENCRYPT_SWITCH = "coloros_face_unlock_app_encryption_switch";
    private static final String COLOROS_FACE_UNLOCK_FILE_ENCRYPT_SWITCH = "coloros_face_unlock_file_encryption_switch";
    private static final String COLOROS_FACE_UNLOCK_SWITCH_SETTINGS = "coloros_face_unlock_switch";
    private static final String KEY_ATTENTION_ADAPTIVE_SLEEP = "adaptive_sleep";
    private static final String KEY_FACE_FP_COMBINE_UNLOCK = "fingerprint_face_combination_unlock_switch";
    private static final String MAIN_SWITCH = "oppo_pictorial_apply";
    private static final String SP_SUPER_POWER_SAVE = "sp_super_power_save";
    private static final String TAG = "KeyguardSuperPowerSaveCtrl";
    private static volatile KeyguardSuperPowerSaveCtrl sInstance;
    private Context mContext;
    private boolean mIsSuperPowerSave;
    private final IObserverListener mObserverListener = new IObserverListener() { // from class: com.coloros.systemui.keyguard.powersave.KeyguardSuperPowerSaveCtrl.1
        @Override // com.coloros.systemui.common.observer.IObserverListener
        public void onChange(boolean z) {
            KeyguardSuperPowerSaveCtrl.this.mIsSuperPowerSave = SuperPowerSaveSettingsObserver.getInstance().isSuperPowerSaveState();
            LogUtil.normal(LogUtil.TAG_KEYGUARD, KeyguardSuperPowerSaveCtrl.TAG, "onChange, mIsSuperPowerSave=" + KeyguardSuperPowerSaveCtrl.this.mIsSuperPowerSave);
            int wallpaperId = KeyguardSuperPowerSaveCtrl.this.getWallpaperId();
            if (KeyguardSuperPowerSaveCtrl.this.mIsSuperPowerSave) {
                KeyguardSuperPowerSaveCtrl.this.mWallpaperId = wallpaperId;
                KeyguardSuperPowerSaveCtrl.this.mWallpaperChanged = false;
            } else if (wallpaperId != KeyguardSuperPowerSaveCtrl.this.mWallpaperId) {
                KeyguardSuperPowerSaveCtrl.this.mWallpaperChanged = true;
            }
            KeyguardSuperPowerSaveCtrl.this.updateKeyguardForPowerSave();
        }
    };
    private boolean mWallpaperChanged;
    private int mWallpaperId;
    private WallpaperManager mWallpaperManager;

    private KeyguardSuperPowerSaveCtrl(Context context) {
        this.mContext = context;
        this.mWallpaperManager = (WallpaperManager) this.mContext.getSystemService("wallpaper");
    }

    public static KeyguardSuperPowerSaveCtrl getInstance(Context context) {
        if (sInstance == null) {
            synchronized (KeyguardSuperPowerSaveCtrl.class) {
                if (sInstance == null) {
                    sInstance = new KeyguardSuperPowerSaveCtrl(context);
                }
            }
        }
        return sInstance;
    }

    public void registerSuperPowerSaveObserver() {
        SuperPowerSaveSettingsObserver.getInstance().addListener(this.mObserverListener);
    }

    private void saveIntValue(String str, int i) {
        this.mContext.getSharedPreferences(SP_SUPER_POWER_SAVE, 0).edit().putInt(str, i).apply();
    }

    private int getIntValue(String str) {
        return this.mContext.getSharedPreferences(SP_SUPER_POWER_SAVE, 0).getInt(str, -1);
    }

    private void saveStringValue(String str, String str2) {
        this.mContext.getSharedPreferences(SP_SUPER_POWER_SAVE, 0).edit().putString(str, str2).apply();
    }

    private String getStringValue(String str) {
        return this.mContext.getSharedPreferences(SP_SUPER_POWER_SAVE, 0).getString(str, "");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateKeyguardForPowerSave() {
        switchFaceUnlock();
        switchFingerprintFaceUnlock();
        switchAodShow();
        switchAttention();
        updatePictorial();
        updateEngineSetting();
        KeyguardUpdateMonitor.getInstance(this.mContext).getKeyguardUpdateMonitorExt().dispatchSuperPowerSaveChanged(this.mIsSuperPowerSave);
    }

    private void switchFaceUnlock() {
        updateSecurityIntValue("coloros_face_unlock_switch");
        updateSecurityIntValue(COLOROS_FACE_UNLOCK_APP_ENCRYPT_SWITCH);
        updateSecurityIntValue(COLOROS_FACE_UNLOCK_FILE_ENCRYPT_SWITCH);
        updateSecurityIntValue(COLOROS_FACE_SECURITY_VERIFY_SWITCH);
    }

    private void switchFingerprintFaceUnlock() {
        updateSecurityIntValue(KEY_FACE_FP_COMBINE_UNLOCK);
    }

    private void switchAodShow() {
        updateSecurityIntValue(AodConstants.AOD_ENABLE_IMMEDIATE);
    }

    private void switchAttention() {
        updateSystemIntValue(KEY_ATTENTION_ADAPTIVE_SLEEP);
    }

    private void updateSecurityIntValue(String str) {
        if ((this.mIsSuperPowerSave ? MultiUserContentHelper.getSecureIntValue(this.mContext, str, -1) : getIntValue(str)) == 1) {
            MultiUserContentHelper.setSecureIntValue(this.mContext, str, !this.mIsSuperPowerSave ? 1 : 0);
            saveIntValue(str, this.mIsSuperPowerSave ? 1 : -1);
        }
    }

    private void updateSystemIntValue(String str) {
        if ((this.mIsSuperPowerSave ? MultiUserContentHelper.getSystemIntValue(this.mContext, str, -1) : getIntValue(str)) == 1) {
            MultiUserContentHelper.setSystemIntValue(this.mContext, str, !this.mIsSuperPowerSave ? 1 : 0);
            saveIntValue(str, this.mIsSuperPowerSave ? 1 : -1);
        }
    }

    private void updatePictorial() {
        int systemIntValue = this.mIsSuperPowerSave ? MultiUserContentHelper.getSystemIntValue(this.mContext, MAIN_SWITCH, 0) : getIntValue(MAIN_SWITCH);
        PictorialMediator pictorialMediator = PictorialMediator.getInstance(this.mContext);
        if (systemIntValue == 1) {
            if (this.mIsSuperPowerSave) {
                pictorialMediator.closeMainSwtich();
            } else {
                pictorialMediator.enableMainSwtich();
            }
            saveIntValue(MAIN_SWITCH, this.mIsSuperPowerSave ? 1 : -1);
        }
        if ((this.mIsSuperPowerSave ? MultiUserContentHelper.getSystemIntValue(this.mContext, AUTO_PLAY_SWITCH, 0) : getIntValue(AUTO_PLAY_SWITCH)) == 1) {
            if (this.mIsSuperPowerSave) {
                pictorialMediator.closePictorialAutoSwitch();
            } else if (!this.mWallpaperChanged) {
                pictorialMediator.enablePictorialAutoSwitch();
            }
            saveIntValue(AUTO_PLAY_SWITCH, this.mIsSuperPowerSave ? 1 : -1);
        }
    }

    private void updateEngineSetting() {
        String systemStringValue = this.mIsSuperPowerSave ? MultiUserContentHelper.getSystemStringValue(this.mContext, "oppo_unlock_change_pkg") : getStringValue("oppo_unlock_change_pkg");
        if ("com.android.systemui".equals(systemStringValue)) {
            return;
        }
        MultiUserContentHelper.setSystemStringValue(this.mContext, "oppo_unlock_change_pkg", this.mIsSuperPowerSave ? "com.android.systemui" : systemStringValue);
        if (!this.mIsSuperPowerSave) {
            systemStringValue = "com.android.systemui";
        }
        saveStringValue("oppo_unlock_change_pkg", systemStringValue);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getWallpaperId() {
        WallpaperManager wallpaperManager = this.mWallpaperManager;
        if (wallpaperManager == null) {
            return 0;
        }
        return this.mWallpaperManager.getWallpaperIdForUser(wallpaperManager.getWallpaperInfo(-2) != null ? 1 : 2, -2);
    }
}
