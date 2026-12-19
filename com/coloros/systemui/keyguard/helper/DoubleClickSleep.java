package com.coloros.systemui.keyguard.helper;

import android.content.ContentResolver;
import android.content.Context;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Handler;
import android.os.PowerManager;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.GestureDetector;
import android.view.MotionEvent;
import com.coloros.systemui.common.multiluser.IMultiUserListener;
import com.coloros.systemui.common.multiluser.MultiUserManager;
import com.coloros.systemui.keyguard.util.KgdLogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class DoubleClickSleep {
    private static final String DOUBLE_TOUCH = "double_touch";
    private static final String GESTURE_DOUBLE_TOUCH = "oppo_gesture_double_touch";
    private static final String GESTURE_OPEN = "oppo_gesture_open_type";
    private static final String OPEN_TYPE = "open_type";
    private static final int SWITCH_STATE_CLOSED = 0;
    private static final int SWITCH_STATE_OPEN = 1;
    public static final String TAG = "DoubleClickSleep";
    private ContentResolver mCR;
    private Context mContext;
    private GestureDetector mGestureDetector;
    private PowerManager mPowerManager;
    private boolean mSupportDoubleClick = false;
    private final IMultiUserListener mMultiUserListener = new IMultiUserListener() { // from class: com.coloros.systemui.keyguard.helper.DoubleClickSleep.1
        @Override // com.coloros.systemui.common.multiluser.IMultiUserListener
        public void onSwitched(int i) {
            DoubleClickSleep.this.unRegisterSettingsObserver();
            DoubleClickSleep.this.registerSettingsObserver(i);
            DoubleClickSleep doubleClickSleep = DoubleClickSleep.this;
            doubleClickSleep.mSupportDoubleClick = doubleClickSleep.isDoubleClickSleepEnabled();
            KgdLogUtil.normal(DoubleClickSleep.TAG, "onUserSwitched, mSupportDoubleClick = " + DoubleClickSleep.this.mSupportDoubleClick);
        }
    };
    private final ContentObserver mSettingsObserver = new ContentObserver(new Handler()) { // from class: com.coloros.systemui.keyguard.helper.DoubleClickSleep.2
        @Override // android.database.ContentObserver
        public void onChange(boolean z, Uri uri) {
            super.onChange(z, uri);
            KgdLogUtil.normal(DoubleClickSleep.TAG, "onChange in doubleClickSleep settings");
            DoubleClickSleep doubleClickSleep = DoubleClickSleep.this;
            doubleClickSleep.mSupportDoubleClick = doubleClickSleep.isDoubleClickSleepEnabled();
        }
    };

    public DoubleClickSleep(Context context, PowerManager powerManager) {
        this.mContext = context;
        this.mPowerManager = powerManager;
        Context context2 = this.mContext;
        this.mGestureDetector = new GestureDetector(context2, new OnDoubleClickListener(context2));
    }

    public void adjustDoubleClickEnabled() {
        this.mSupportDoubleClick = isDoubleClickSleepEnabled();
        KgdLogUtil.normal(TAG, "adjustDoubleClickEnabled = " + this.mSupportDoubleClick);
        MultiUserManager.getInstance().addListener(this.mMultiUserListener);
        this.mCR = this.mContext.getContentResolver();
        registerSettingsObserver(-2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void registerSettingsObserver(int i) {
        ContentResolver contentResolver = this.mCR;
        if (contentResolver != null) {
            contentResolver.registerContentObserver(getUri(GESTURE_OPEN, true), false, this.mSettingsObserver, i);
            this.mCR.registerContentObserver(getUri(OPEN_TYPE, false), false, this.mSettingsObserver, i);
            this.mCR.registerContentObserver(getUri(GESTURE_DOUBLE_TOUCH, true), false, this.mSettingsObserver, i);
            this.mCR.registerContentObserver(getUri(DOUBLE_TOUCH, false), false, this.mSettingsObserver, i);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void unRegisterSettingsObserver() {
        ContentResolver contentResolver = this.mCR;
        if (contentResolver != null) {
            contentResolver.unregisterContentObserver(this.mSettingsObserver);
        }
    }

    private Uri getUri(String str, boolean z) {
        if (z) {
            return Settings.Secure.getUriFor(str);
        }
        return Settings.System.getUriFor(str);
    }

    public void destroy() {
        MultiUserManager.getInstance().removeListener(this.mMultiUserListener);
        unRegisterSettingsObserver();
    }

    public void onTouchEvent(MotionEvent motionEvent) {
        GestureDetector gestureDetector = this.mGestureDetector;
        if (gestureDetector != null) {
            gestureDetector.onTouchEvent(motionEvent);
        }
    }

    private class OnDoubleClickListener extends GestureDetector.SimpleOnGestureListener {
        public OnDoubleClickListener(Context context) {
        }

        @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnDoubleTapListener
        public boolean onDoubleTap(MotionEvent motionEvent) {
            KgdLogUtil.normal(DoubleClickSleep.TAG, "goToSleep in onDoubleTap: isDoubleClickSleepEnabled = " + DoubleClickSleep.this.mSupportDoubleClick);
            if (!DoubleClickSleep.this.mSupportDoubleClick) {
                return false;
            }
            DoubleClickSleep.this.mPowerManager.goToSleep(SystemClock.uptimeMillis());
            return true;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isDoubleClickSleepEnabled() {
        if (isGestureSwitchOn()) {
            return isDoubleClickSwitchOn();
        }
        return false;
    }

    private boolean isGestureSwitchOn() {
        int intForUser;
        try {
            intForUser = Settings.Secure.getIntForUser(this.mContext.getContentResolver(), GESTURE_OPEN, -2);
        } catch (Settings.SettingNotFoundException unused) {
            KgdLogUtil.wraning(TAG, "isGestureSwitchOn SettingNotFoundException oppo_gesture_open_type not Found,and try get open_type");
            try {
                intForUser = Settings.System.getIntForUser(this.mContext.getContentResolver(), OPEN_TYPE, -2);
            } catch (Settings.SettingNotFoundException unused2) {
                KgdLogUtil.wraning(TAG, "isGestureSwitchOn SettingNotFoundException return open_type = 0");
                intForUser = 0;
            }
        }
        KgdLogUtil.normal(TAG, "isGestureSwitchOn = " + intForUser);
        return intForUser == 1;
    }

    private boolean isDoubleClickSwitchOn() {
        int intForUser;
        try {
            intForUser = Settings.Secure.getIntForUser(this.mContext.getContentResolver(), GESTURE_DOUBLE_TOUCH, -2);
        } catch (Settings.SettingNotFoundException unused) {
            KgdLogUtil.wraning(TAG, "isDoubleClickSwitchOn SettingNotFoundException oppo_gesture_double_touch not Found, try get double_touch");
            try {
                intForUser = Settings.System.getIntForUser(this.mContext.getContentResolver(), DOUBLE_TOUCH, -2);
            } catch (Settings.SettingNotFoundException unused2) {
                KgdLogUtil.wraning(TAG, "isGestureSwitchOn SettingNotFoundException return double_touch = 0");
                intForUser = 0;
            }
        }
        KgdLogUtil.normal(TAG, "isDoubleClickSwitchOn = " + intForUser);
        return intForUser == 1;
    }
}
