package com.android.systemui.statusbar.policy;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.net.Uri;
import android.os.SystemClock;
import android.util.Slog;
import android.view.MotionEvent;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.statusbar.NavigationBarController;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.android.systemui.statusbar.phone.NavigationBarView;
import com.coloros.common.util.Util;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.observer.AbstractObserver;
import com.coloros.systemui.common.settingsvalue.NavBarSettingsValueProxy;

/* JADX INFO: loaded from: classes2.dex */
public class DeadZone {
    private static final boolean CHATTY = true;
    public static final boolean DEBUG = false;
    public static final int HORIZONTAL = 0;
    public static final String TAG = "DeadZone";
    public static final int VERTICAL = 1;
    private int mDecay;
    private final int mDisplayId;
    private int mDisplayRotation;
    private int mHold;
    private long mLastPokeTime;
    private final NavigationBarView mNavigationBarView;
    private boolean mShouldFlash;
    private int mSizeMax;
    private int mSizeMin;
    private int mSizeMinForHome;
    private boolean mVertical;
    private float mFlashFrac = 0.0f;
    private final Runnable mDebugFlash = new Runnable() { // from class: com.android.systemui.statusbar.policy.DeadZone.1
        @Override // java.lang.Runnable
        public void run() {
            ObjectAnimator.ofFloat(DeadZone.this, "flash", 1.0f, 0.0f).setDuration(150L).start();
        }
    };
    private final int ADDTION_SIZE_IN_LARGE_DISPLAY_TYPE = 37;
    private final int ADDTION_SIZE_IN_NORMAL_DISPLAY_TYPE = 20;
    private AbstractObserver mFingerPrintLockPageObserver = new AbstractObserver() { // from class: com.android.systemui.statusbar.policy.DeadZone.2
        @Override // com.coloros.systemui.common.observer.AbstractObserver
        protected String getKey() {
            return NavBarSettingsValueProxy.KEY_ENTER_FINGER_PRINT_LOCK_PAGE;
        }

        @Override // com.coloros.systemui.common.observer.AbstractObserver
        protected Uri getUri(Context context) {
            return MultiUserContentHelper.getSecureUri(this.mKey);
        }

        @Override // com.coloros.systemui.common.observer.AbstractObserver
        protected void onChange(boolean z) {
            super.onChange(z);
            if (NavBarSettingsValueProxy.getEnterFingerPrintLockPageState(DeadZone.this.mNavigationBarView.getContext()) == 1) {
                DeadZone.this.adjustHomeDeadZoneSizeForLowerSensor(true);
            } else {
                DeadZone.this.adjustHomeDeadZoneSizeForLowerSensor(false);
            }
        }
    };
    private final NavigationBarController mNavBarController = (NavigationBarController) Dependency.get(NavigationBarController.class);

    static float lerp(float f, float f2, float f3) {
        return ((f2 - f) * f3) + f;
    }

    public DeadZone(NavigationBarView navigationBarView) {
        this.mNavigationBarView = navigationBarView;
        this.mDisplayId = navigationBarView.getContext().getDisplayId();
        onConfigurationChanged(0);
        this.mFingerPrintLockPageObserver.registerForUserSwitch(this.mNavigationBarView.getContext(), false);
    }

    private float getSize(long j) {
        int iLerp;
        int i = this.mSizeMax;
        if (i == 0) {
            return 0.0f;
        }
        long j2 = j - this.mLastPokeTime;
        int i2 = this.mHold;
        int i3 = this.mDecay;
        if (j2 > i2 + i3) {
            iLerp = this.mSizeMin;
        } else {
            if (j2 < i2) {
                return i;
            }
            iLerp = (int) lerp(i, this.mSizeMin, (j2 - ((long) i2)) / i3);
        }
        return iLerp;
    }

    public void setFlashOnTouchCapture(boolean z) {
        this.mShouldFlash = z;
        this.mFlashFrac = 0.0f;
        this.mNavigationBarView.postInvalidate();
    }

    public void onConfigurationChanged(int i) {
        this.mDisplayRotation = i;
        Resources resources = this.mNavigationBarView.getResources();
        this.mHold = resources.getInteger(R.integer.navigation_bar_deadzone_hold);
        this.mDecay = resources.getInteger(R.integer.navigation_bar_deadzone_decay);
        this.mSizeMin = resources.getDimensionPixelSize(R.dimen.navigation_bar_deadzone_size);
        this.mSizeMax = resources.getDimensionPixelSize(R.dimen.navigation_bar_deadzone_size_max);
        this.mSizeMinForHome = this.mSizeMin;
        this.mVertical = resources.getInteger(R.integer.navigation_bar_deadzone_orientation) == 1;
        setFlashOnTouchCapture(resources.getBoolean(R.bool.config_dead_zone_flash));
    }

    public boolean onTouchEvent(MotionEvent motionEvent) {
        if (motionEvent.getToolType(0) == 3) {
            return false;
        }
        int action = motionEvent.getAction();
        if (action == 4) {
            poke(motionEvent);
            return true;
        }
        if (action == 0) {
            this.mNavBarController.touchAutoDim(this.mDisplayId);
            checkTouchCenterArrea(motionEvent);
            int size = (int) getSize(motionEvent.getEventTime());
            if (!this.mVertical ? motionEvent.getY() >= ((float) size) : this.mDisplayRotation != 3 ? motionEvent.getX() >= ((float) size) : motionEvent.getX() <= ((float) (this.mNavigationBarView.getWidth() - size))) {
                Slog.v(TAG, "consuming errant click: (" + motionEvent.getX() + NavigationBarInflaterView.BUTTON_SEPARATOR + motionEvent.getY() + NavigationBarInflaterView.KEY_CODE_END);
                if (this.mShouldFlash) {
                    this.mNavigationBarView.post(this.mDebugFlash);
                    this.mNavigationBarView.postInvalidate();
                }
                return true;
            }
        }
        return false;
    }

    private void poke(MotionEvent motionEvent) {
        this.mLastPokeTime = motionEvent.getEventTime();
        if (this.mShouldFlash) {
            this.mNavigationBarView.postInvalidate();
        }
    }

    public void setFlash(float f) {
        this.mFlashFrac = f;
        this.mNavigationBarView.postInvalidate();
    }

    public float getFlash() {
        return this.mFlashFrac;
    }

    public void onDraw(Canvas canvas) {
        if (!this.mShouldFlash || this.mFlashFrac <= 0.0f) {
            return;
        }
        int size = (int) getSize(SystemClock.uptimeMillis());
        if (this.mVertical) {
            if (this.mDisplayRotation == 3) {
                canvas.clipRect(canvas.getWidth() - size, 0, canvas.getWidth(), canvas.getHeight());
            } else {
                canvas.clipRect(0, 0, size, canvas.getHeight());
            }
        } else {
            canvas.clipRect(0, 0, canvas.getWidth(), size);
        }
        canvas.drawARGB((int) (this.mFlashFrac * 255.0f), 221, 238, 170);
    }

    /* JADX WARN: Code duplicated, block: B:11:0x002c  */
    public void adjustHomeDeadZoneSizeForLowerSensor(boolean z) {
        int i;
        this.mSizeMin = this.mNavigationBarView.getResources().getDimensionPixelSize(R.dimen.navigation_bar_deadzone_size);
        this.mSizeMinForHome = this.mSizeMin;
        if (z) {
            int displaySizeType = Util.getDisplaySizeType(this.mNavigationBarView.getContext());
            if (displaySizeType == 1) {
                i = 20;
            } else if (displaySizeType != 2) {
                i = 0;
            } else {
                i = 37;
            }
        } else {
            i = 0;
        }
        this.mSizeMinForHome = this.mSizeMin + i;
    }

    public void checkTouchCenterArrea(MotionEvent motionEvent) {
        if (this.mVertical) {
            if (((int) motionEvent.getY()) >= this.mNavigationBarView.getHeight() / 3 && ((int) motionEvent.getY()) <= (this.mNavigationBarView.getHeight() * 2) / 3) {
                this.mSizeMin = this.mSizeMinForHome;
                return;
            }
        } else if (((int) motionEvent.getX()) >= this.mNavigationBarView.getWidth() / 3 && ((int) motionEvent.getX()) <= (this.mNavigationBarView.getWidth() * 2) / 3) {
            this.mSizeMin = this.mSizeMinForHome;
            return;
        }
        this.mSizeMin = this.mNavigationBarView.getResources().getDimensionPixelSize(R.dimen.navigation_bar_deadzone_size);
    }

    public void unregisterListener() {
        NavigationBarView navigationBarView = this.mNavigationBarView;
        if (navigationBarView != null) {
            this.mFingerPrintLockPageObserver.unregister(navigationBarView.getContext());
        }
    }
}
