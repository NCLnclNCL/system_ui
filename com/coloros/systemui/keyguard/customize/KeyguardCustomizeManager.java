package com.coloros.systemui.keyguard.customize;

import android.content.Context;
import android.database.ContentObserver;
import android.os.Handler;
import android.provider.Settings;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.coloros.common.feature.CustomizeFeatureOption;
import com.coloros.systemui.keyguard.customize.logic.PasswordPolicyManager;
import java.util.HashMap;

/* JADX INFO: loaded from: classes2.dex */
public class KeyguardCustomizeManager {
    private static final String DISABLE_KEYGUARD_CAMERA = "disable_keyguard_camera";
    private static final String DISABLE_KEYGUARD_FORGET_PASSWORD = "disable_keyguard_forget_password";
    private static final String DISABLE_KEYGUARD_NOTIFICATION = "disable_keyguard_notification";
    private static final String KEY_USER_PASSWORD_POLICY = "oppo_custom_settings_policy_user_password";
    private static final String LOCK_DEAD_STATE_TYPE = "lock_dead_state_type";
    private static volatile KeyguardCustomizeManager sInstance;
    private Context mContext;
    private HashMap<String, Integer> mHashMap = new HashMap<>();
    private HashMap<String, OnPropertyChangeListener> mListenerHashMap = new HashMap<>();
    private String[] mKeys = {DISABLE_KEYGUARD_FORGET_PASSWORD, DISABLE_KEYGUARD_CAMERA, DISABLE_KEYGUARD_NOTIFICATION, LOCK_DEAD_STATE_TYPE, KEY_USER_PASSWORD_POLICY};

    public interface OnPropertyChangeListener {
        void onChange();
    }

    public static KeyguardCustomizeManager getInstance() {
        if (sInstance == null) {
            synchronized (KeyguardCustomizeManager.class) {
                if (sInstance == null) {
                    sInstance = new KeyguardCustomizeManager();
                }
            }
        }
        return sInstance;
    }

    private KeyguardCustomizeManager() {
    }

    public void init(Context context) {
        this.mContext = context;
        if (isCustomVersion()) {
            int i = 0;
            while (true) {
                String[] strArr = this.mKeys;
                if (i >= strArr.length) {
                    break;
                }
                this.mHashMap.put(strArr[i], Integer.valueOf(getProperty(strArr[i])));
                i++;
            }
            for (final String str : this.mHashMap.keySet()) {
                this.mContext.getContentResolver().registerContentObserver(Settings.Secure.getUriFor(str), true, new ContentObserver(new Handler()) { // from class: com.coloros.systemui.keyguard.customize.KeyguardCustomizeManager.1
                    @Override // android.database.ContentObserver
                    public void onChange(boolean z) {
                        super.onChange(z);
                        HashMap map = KeyguardCustomizeManager.this.mHashMap;
                        String str2 = str;
                        map.put(str2, Integer.valueOf(KeyguardCustomizeManager.this.getProperty(str2)));
                        if (KeyguardCustomizeManager.this.mListenerHashMap.get(str) != null) {
                            ((OnPropertyChangeListener) KeyguardCustomizeManager.this.mListenerHashMap.get(str)).onChange();
                        }
                    }
                }, KeyguardUpdateMonitor.getCurrentUser());
            }
        }
    }

    public boolean isCustomVersion() {
        return CustomizeFeatureOption.isOppoBusinessCustomSupport();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getProperty(String str) {
        Context context = this.mContext;
        if (context == null) {
            return 0;
        }
        try {
            return Settings.Secure.getInt(context.getContentResolver(), str, 0);
        } catch (Exception unused) {
            return 0;
        }
    }

    private boolean isPropertyEquals(String str, int i) {
        HashMap<String, Integer> map = this.mHashMap;
        return (map == null || map.get(str) == null || i != this.mHashMap.get(str).intValue()) ? false : true;
    }

    public void addOnPasswordChangeChangeListener(OnPropertyChangeListener onPropertyChangeListener) {
        if (isCustomVersion()) {
            this.mListenerHashMap.put(KEY_USER_PASSWORD_POLICY, onPropertyChangeListener);
        }
    }

    public void addOnLockDeadChangeListener(OnPropertyChangeListener onPropertyChangeListener) {
        if (isCustomVersion()) {
            this.mListenerHashMap.put(LOCK_DEAD_STATE_TYPE, onPropertyChangeListener);
        }
    }

    public void addOnDisableCameraChangeListener(OnPropertyChangeListener onPropertyChangeListener) {
        if (isCustomVersion()) {
            this.mListenerHashMap.put(DISABLE_KEYGUARD_CAMERA, onPropertyChangeListener);
        }
    }

    public boolean needLockDeadByMdm() {
        return isCustomVersion() && isPropertyEquals(LOCK_DEAD_STATE_TYPE, 1);
    }

    public boolean needDisableCamera() {
        return isCustomVersion() && isPropertyEquals(DISABLE_KEYGUARD_CAMERA, 1);
    }

    public boolean needDisableForgetPassword() {
        return isCustomVersion() && isPropertyEquals(DISABLE_KEYGUARD_FORGET_PASSWORD, 1);
    }

    public boolean needDisableNotification() {
        return isCustomVersion() && isPropertyEquals(DISABLE_KEYGUARD_NOTIFICATION, 1);
    }

    public void checkPasswordChangePolicy(boolean z) {
        if (isCustomVersion()) {
            PasswordPolicyManager.getInstance(this.mContext).checkNeedShow(z);
        }
    }

    public void onScreenTuringOnOrOff(boolean z) {
        if (isCustomVersion()) {
            PasswordPolicyManager.getInstance(this.mContext).setShowWhenUnlock(z);
        }
    }
}
