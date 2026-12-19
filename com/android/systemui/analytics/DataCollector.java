package com.android.systemui.analytics;

import android.content.Context;
import android.database.ContentObserver;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.MotionEvent;
import android.widget.Toast;
import com.android.systemui.Dependency;
import com.android.systemui.plugins.FalsingPlugin;
import com.android.systemui.plugins.PluginListener;
import com.android.systemui.shared.plugins.PluginManager;
import com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: classes2.dex */
public class DataCollector implements SensorEventListener {
    private static final String ALLOW_REJECTED_TOUCH_REPORTS = "data_collector_allow_rejected_touch_reports";
    private static final String COLLECTOR_ENABLE = "data_collector_enable";
    private static final String COLLECT_BAD_TOUCHES = "data_collector_collect_bad_touches";
    public static final boolean DEBUG = false;
    private static final String DISABLE_UNLOCKING_FOR_FALSING_COLLECTION = "data_collector_disable_unlocking";
    private static final String TAG = "DataCollector";
    private static final long TIMEOUT_MILLIS = 11000;
    private static DataCollector sInstance;
    private final Context mContext;
    private final Handler mHandler = new Handler(Looper.getMainLooper());
    private SensorLoggerSession mCurrentSession = null;
    private boolean mEnableCollector = false;
    private boolean mCollectBadTouches = false;
    private boolean mCornerSwiping = false;
    private boolean mTrackingStarted = false;
    private boolean mAllowReportRejectedTouch = false;
    private boolean mDisableUnlocking = false;
    private FalsingPlugin mFalsingPlugin = null;
    protected final ContentObserver mSettingsObserver = new ContentObserver(this.mHandler) { // from class: com.android.systemui.analytics.DataCollector.1
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            DataCollector.this.updateConfiguration();
        }
    };
    private final PluginListener mPluginListener = new PluginListener<FalsingPlugin>() { // from class: com.android.systemui.analytics.DataCollector.2
        @Override // com.android.systemui.plugins.PluginListener
        public void onPluginConnected(FalsingPlugin falsingPlugin, Context context) {
            DataCollector.this.mFalsingPlugin = falsingPlugin;
        }

        @Override // com.android.systemui.plugins.PluginListener
        public void onPluginDisconnected(FalsingPlugin falsingPlugin) {
            DataCollector.this.mFalsingPlugin = null;
        }
    };

    @Override // android.hardware.SensorEventListener
    public void onAccuracyChanged(Sensor sensor, int i) {
    }

    public void onExpansionFromPulseStopped() {
    }

    public void onStartExpandingFromPulse() {
    }

    private DataCollector(Context context) {
        this.mContext = context;
        this.mContext.getContentResolver().registerContentObserver(Settings.Secure.getUriFor(COLLECTOR_ENABLE), false, this.mSettingsObserver, -1);
        this.mContext.getContentResolver().registerContentObserver(Settings.Secure.getUriFor(COLLECT_BAD_TOUCHES), false, this.mSettingsObserver, -1);
        this.mContext.getContentResolver().registerContentObserver(Settings.Secure.getUriFor(ALLOW_REJECTED_TOUCH_REPORTS), false, this.mSettingsObserver, -1);
        this.mContext.getContentResolver().registerContentObserver(Settings.Secure.getUriFor(DISABLE_UNLOCKING_FOR_FALSING_COLLECTION), false, this.mSettingsObserver, -1);
        updateConfiguration();
        ((PluginManager) Dependency.get(PluginManager.class)).addPluginListener(this.mPluginListener, FalsingPlugin.class);
    }

    public static DataCollector getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new DataCollector(context);
        }
        return sInstance;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateConfiguration() {
        this.mEnableCollector = Build.IS_DEBUGGABLE && Settings.Secure.getInt(this.mContext.getContentResolver(), COLLECTOR_ENABLE, 0) != 0;
        this.mCollectBadTouches = this.mEnableCollector && Settings.Secure.getInt(this.mContext.getContentResolver(), COLLECT_BAD_TOUCHES, 0) != 0;
        this.mAllowReportRejectedTouch = Build.IS_DEBUGGABLE && Settings.Secure.getInt(this.mContext.getContentResolver(), ALLOW_REJECTED_TOUCH_REPORTS, 0) != 0;
        this.mDisableUnlocking = this.mEnableCollector && Build.IS_DEBUGGABLE && Settings.Secure.getInt(this.mContext.getContentResolver(), DISABLE_UNLOCKING_FOR_FALSING_COLLECTION, 0) != 0;
    }

    private boolean sessionEntrypoint() {
        if (!isEnabled() || this.mCurrentSession != null) {
            return false;
        }
        onSessionStart();
        return true;
    }

    private void sessionExitpoint(int i) {
        if (this.mCurrentSession != null) {
            onSessionEnd(i);
        }
    }

    private void onSessionStart() {
        this.mCornerSwiping = false;
        this.mTrackingStarted = false;
        this.mCurrentSession = new SensorLoggerSession(System.currentTimeMillis(), System.nanoTime());
    }

    private void onSessionEnd(int i) {
        SensorLoggerSession sensorLoggerSession = this.mCurrentSession;
        this.mCurrentSession = null;
        if (this.mEnableCollector || this.mDisableUnlocking) {
            sensorLoggerSession.end(System.currentTimeMillis(), i);
            queueSession(sensorLoggerSession);
        }
    }

    public Uri reportRejectedTouch() {
        SensorLoggerSession sensorLoggerSession = this.mCurrentSession;
        if (sensorLoggerSession == null) {
            Toast.makeText(this.mContext, "Generating rejected touch report failed: session timed out.", 1).show();
            return null;
        }
        sensorLoggerSession.setType(TouchAnalyticsProto.Session.Type.REJECTED_TOUCH_REPORT.getNumber());
        sensorLoggerSession.end(System.currentTimeMillis(), TouchAnalyticsProto.Session.Result.SUCCESS.getNumber());
        byte[] byteArray = sensorLoggerSession.toProto().toByteArray();
        File file = new File(this.mContext.getExternalCacheDir(), "rejected_touch_reports");
        file.mkdir();
        File file2 = new File(file, "rejected_touch_report_" + System.currentTimeMillis());
        try {
            new FileOutputStream(file2).write(byteArray);
            return Uri.fromFile(file2);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void queueSession(final SensorLoggerSession sensorLoggerSession) {
        AsyncTask.execute(new Runnable() { // from class: com.android.systemui.analytics.DataCollector.3
            @Override // java.lang.Runnable
            public void run() {
                byte[] byteArray = sensorLoggerSession.toProto().toByteArray();
                if (DataCollector.this.mFalsingPlugin != null) {
                    DataCollector.this.mFalsingPlugin.dataCollected(sensorLoggerSession.getResult() == TouchAnalyticsProto.Session.Result.SUCCESS.getNumber(), byteArray);
                    return;
                }
                String absolutePath = DataCollector.this.mContext.getFilesDir().getAbsolutePath();
                if (sensorLoggerSession.getResult() != TouchAnalyticsProto.Session.Result.SUCCESS.getNumber()) {
                    if (!DataCollector.this.mDisableUnlocking && !DataCollector.this.mCollectBadTouches) {
                        return;
                    }
                    absolutePath = absolutePath + "/bad_touches";
                } else if (!DataCollector.this.mDisableUnlocking) {
                    absolutePath = absolutePath + "/good_touches";
                }
                File file = new File(absolutePath);
                file.mkdir();
                try {
                    new FileOutputStream(new File(file, "trace_" + System.currentTimeMillis())).write(byteArray);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        });
    }

    @Override // android.hardware.SensorEventListener
    public synchronized void onSensorChanged(SensorEvent sensorEvent) {
        if (isEnabled() && this.mCurrentSession != null) {
            this.mCurrentSession.addSensorEvent(sensorEvent, System.nanoTime());
        }
    }

    public boolean isEnabled() {
        return this.mEnableCollector || this.mAllowReportRejectedTouch || this.mDisableUnlocking;
    }

    public boolean isUnlockingDisabled() {
        return this.mDisableUnlocking;
    }

    public boolean isEnabledFull() {
        return this.mEnableCollector;
    }

    public void onScreenTurningOn() {
        if (sessionEntrypoint()) {
            addEvent(TouchAnalyticsProto.Session.PhoneEvent.Type.ON_SCREEN_ON.getNumber());
        }
    }

    public void onScreenOnFromTouch() {
        if (sessionEntrypoint()) {
            addEvent(TouchAnalyticsProto.Session.PhoneEvent.Type.ON_SCREEN_ON_FROM_TOUCH.getNumber());
        }
    }

    public void onScreenOff() {
        addEvent(TouchAnalyticsProto.Session.PhoneEvent.Type.ON_SCREEN_OFF.getNumber());
        sessionExitpoint(TouchAnalyticsProto.Session.Result.FAILURE.getNumber());
    }

    public void onSucccessfulUnlock() {
        addEvent(TouchAnalyticsProto.Session.PhoneEvent.Type.ON_SUCCESSFUL_UNLOCK.getNumber());
        sessionExitpoint(TouchAnalyticsProto.Session.Result.SUCCESS.getNumber());
    }

    public void onBouncerShown() {
        addEvent(TouchAnalyticsProto.Session.PhoneEvent.Type.ON_BOUNCER_SHOWN.getNumber());
    }

    public void onBouncerHidden() {
        addEvent(TouchAnalyticsProto.Session.PhoneEvent.Type.ON_BOUNCER_HIDDEN.getNumber());
    }

    public void onQsDown() {
        addEvent(TouchAnalyticsProto.Session.PhoneEvent.Type.ON_QS_DOWN.getNumber());
    }

    public void setQsExpanded(boolean z) {
        if (z) {
            addEvent(TouchAnalyticsProto.Session.PhoneEvent.Type.SET_QS_EXPANDED_TRUE.getNumber());
        } else {
            addEvent(TouchAnalyticsProto.Session.PhoneEvent.Type.SET_QS_EXPANDED_FALSE.getNumber());
        }
    }

    public void onTrackingStarted() {
        this.mTrackingStarted = true;
        addEvent(TouchAnalyticsProto.Session.PhoneEvent.Type.ON_TRACKING_STARTED.getNumber());
    }

    public void onTrackingStopped() {
        if (this.mTrackingStarted) {
            this.mTrackingStarted = false;
            addEvent(TouchAnalyticsProto.Session.PhoneEvent.Type.ON_TRACKING_STOPPED.getNumber());
        }
    }

    public void onNotificationActive() {
        addEvent(TouchAnalyticsProto.Session.PhoneEvent.Type.ON_NOTIFICATION_ACTIVE.getNumber());
    }

    public void onNotificationDoubleTap() {
        addEvent(TouchAnalyticsProto.Session.PhoneEvent.Type.ON_NOTIFICATION_DOUBLE_TAP.getNumber());
    }

    public void setNotificationExpanded() {
        addEvent(TouchAnalyticsProto.Session.PhoneEvent.Type.SET_NOTIFICATION_EXPANDED.getNumber());
    }

    public void onNotificatonStartDraggingDown() {
        addEvent(TouchAnalyticsProto.Session.PhoneEvent.Type.ON_NOTIFICATION_START_DRAGGING_DOWN.getNumber());
    }

    public void onNotificatonStopDraggingDown() {
        addEvent(TouchAnalyticsProto.Session.PhoneEvent.Type.ON_NOTIFICATION_STOP_DRAGGING_DOWN.getNumber());
    }

    public void onNotificationDismissed() {
        addEvent(TouchAnalyticsProto.Session.PhoneEvent.Type.ON_NOTIFICATION_DISMISSED.getNumber());
    }

    public void onNotificatonStartDismissing() {
        addEvent(TouchAnalyticsProto.Session.PhoneEvent.Type.ON_NOTIFICATION_START_DISMISSING.getNumber());
    }

    public void onNotificatonStopDismissing() {
        addEvent(TouchAnalyticsProto.Session.PhoneEvent.Type.ON_NOTIFICATION_STOP_DISMISSING.getNumber());
    }

    public void onCameraOn() {
        addEvent(TouchAnalyticsProto.Session.PhoneEvent.Type.ON_CAMERA_ON.getNumber());
    }

    public void onLeftAffordanceOn() {
        addEvent(TouchAnalyticsProto.Session.PhoneEvent.Type.ON_LEFT_AFFORDANCE_ON.getNumber());
    }

    public void onAffordanceSwipingStarted(boolean z) {
        this.mCornerSwiping = true;
        if (z) {
            addEvent(TouchAnalyticsProto.Session.PhoneEvent.Type.ON_RIGHT_AFFORDANCE_SWIPING_STARTED.getNumber());
        } else {
            addEvent(TouchAnalyticsProto.Session.PhoneEvent.Type.ON_LEFT_AFFORDANCE_SWIPING_STARTED.getNumber());
        }
    }

    public void onAffordanceSwipingAborted() {
        if (this.mCornerSwiping) {
            this.mCornerSwiping = false;
            addEvent(TouchAnalyticsProto.Session.PhoneEvent.Type.ON_AFFORDANCE_SWIPING_ABORTED.getNumber());
        }
    }

    public void onUnlockHintStarted() {
        addEvent(TouchAnalyticsProto.Session.PhoneEvent.Type.ON_UNLOCK_HINT_STARTED.getNumber());
    }

    public void onCameraHintStarted() {
        addEvent(TouchAnalyticsProto.Session.PhoneEvent.Type.ON_CAMERA_HINT_STARTED.getNumber());
    }

    public void onLeftAffordanceHintStarted() {
        addEvent(TouchAnalyticsProto.Session.PhoneEvent.Type.ON_LEFT_AFFORDANCE_HINT_STARTED.getNumber());
    }

    public void onTouchEvent(MotionEvent motionEvent, int i, int i2) {
        SensorLoggerSession sensorLoggerSession = this.mCurrentSession;
        if (sensorLoggerSession != null) {
            sensorLoggerSession.addMotionEvent(motionEvent);
            this.mCurrentSession.setTouchArea(i, i2);
        }
    }

    private void addEvent(int i) {
        SensorLoggerSession sensorLoggerSession;
        if (!isEnabled() || (sensorLoggerSession = this.mCurrentSession) == null) {
            return;
        }
        sensorLoggerSession.addPhoneEvent(i, System.nanoTime());
    }

    public boolean isReportingEnabled() {
        return this.mAllowReportRejectedTouch;
    }

    public void onFalsingSessionStarted() {
        sessionEntrypoint();
    }
}
