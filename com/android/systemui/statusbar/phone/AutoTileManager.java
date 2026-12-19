package com.android.systemui.statusbar.phone;

import android.content.Context;
import android.hardware.display.ColorDisplayManager;
import android.hardware.display.NightDisplayListener;
import android.os.Handler;
import com.android.internal.annotations.VisibleForTesting;
import com.android.systemui.Dependency;
import com.android.systemui.qs.AutoAddTracker;
import com.android.systemui.qs.QSTileHost;
import com.android.systemui.qs.SecureSetting;
import com.android.systemui.statusbar.policy.CastController;
import com.android.systemui.statusbar.policy.DataSaverController;
import com.android.systemui.statusbar.policy.HotspotController;
import com.coloros.common.feature.ColorOSFeatureOption;
import javax.inject.Inject;
import javax.inject.Named;

/* JADX INFO: loaded from: classes2.dex */
public class AutoTileManager {
    public static final String CAST = "cast";
    public static final String HOTSPOT = "hotspot";
    public static final String INVERSION = "inversion";
    public static final String NIGHT = "night";
    public static final String SAVER = "saver";
    public static final String WORK = "work";
    private final AutoAddTracker mAutoTracker;
    private final CastController mCastController;
    private SecureSetting mColorsSetting;
    private final Context mContext;
    private final DataSaverController mDataSaverController;
    private final Handler mHandler;
    private final QSTileHost mHost;
    private final HotspotController mHotspotController;
    private final ManagedProfileController mManagedProfileController;
    private final NightDisplayListener mNightDisplayListener;
    private final ManagedProfileController.Callback mProfileCallback = new ManagedProfileController.Callback() { // from class: com.android.systemui.statusbar.phone.AutoTileManager.2
        @Override // com.android.systemui.statusbar.phone.ManagedProfileController.Callback
        public void onManagedProfileRemoved() {
        }

        @Override // com.android.systemui.statusbar.phone.ManagedProfileController.Callback
        public void onManagedProfileChanged() {
            if (!AutoTileManager.this.mAutoTracker.isAdded(AutoTileManager.WORK) && AutoTileManager.this.mManagedProfileController.hasActiveProfile()) {
                AutoTileManager.this.mHost.addTile(AutoTileManager.WORK);
                AutoTileManager.this.mAutoTracker.setTileAdded(AutoTileManager.WORK);
            }
        }
    };
    private final DataSaverController.Listener mDataSaverListener = new AnonymousClass3();
    private final HotspotController.Callback mHotspotCallback = new AnonymousClass4();

    @VisibleForTesting
    final NightDisplayListener.Callback mNightDisplayCallback = new AnonymousClass5();

    @VisibleForTesting
    final CastController.Callback mCastCallback = new AnonymousClass6();

    @Inject
    public AutoTileManager(Context context, AutoAddTracker autoAddTracker, QSTileHost qSTileHost, @Named(Dependency.BG_HANDLER_NAME) Handler handler, HotspotController hotspotController, DataSaverController dataSaverController, ManagedProfileController managedProfileController, NightDisplayListener nightDisplayListener, CastController castController) {
        this.mAutoTracker = autoAddTracker;
        this.mContext = context;
        this.mHost = qSTileHost;
        this.mHandler = handler;
        this.mHotspotController = hotspotController;
        this.mDataSaverController = dataSaverController;
        this.mManagedProfileController = managedProfileController;
        this.mNightDisplayListener = nightDisplayListener;
        this.mCastController = castController;
        if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
            if (!this.mAutoTracker.isAdded(HOTSPOT)) {
                hotspotController.addCallback(this.mHotspotCallback);
            }
            if (!this.mAutoTracker.isAdded(SAVER)) {
                dataSaverController.addCallback(this.mDataSaverListener);
            }
            if (!this.mAutoTracker.isAdded(INVERSION)) {
                this.mColorsSetting = new AnonymousClass1(this.mContext, this.mHandler, "accessibility_display_inversion_enabled");
                this.mColorsSetting.setListening(true);
            }
            if (!this.mAutoTracker.isAdded(NIGHT) && ColorDisplayManager.isNightDisplayAvailable(this.mContext)) {
                nightDisplayListener.setCallback(this.mNightDisplayCallback);
            }
            if (!this.mAutoTracker.isAdded(CAST)) {
                castController.addCallback(this.mCastCallback);
            }
        }
        if (this.mAutoTracker.isAdded(WORK)) {
            return;
        }
        managedProfileController.addCallback(this.mProfileCallback);
    }

    /* JADX INFO: renamed from: com.android.systemui.statusbar.phone.AutoTileManager$1, reason: invalid class name */
    class AnonymousClass1 extends SecureSetting {
        AnonymousClass1(Context context, Handler handler, String str) {
            super(context, handler, str);
        }

        @Override // com.android.systemui.qs.SecureSetting
        protected void handleValueChanged(int i, boolean z) {
            if (AutoTileManager.this.mAutoTracker.isAdded(AutoTileManager.INVERSION) || i == 0) {
                return;
            }
            AutoTileManager.this.mHost.addTile(AutoTileManager.INVERSION);
            AutoTileManager.this.mAutoTracker.setTileAdded(AutoTileManager.INVERSION);
            AutoTileManager.this.mHandler.post(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$AutoTileManager$1$fkFB83CLnhxsYFtYdorSMjVQp8g
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$handleValueChanged$0$AutoTileManager$1();
                }
            });
        }

        public /* synthetic */ void lambda$handleValueChanged$0$AutoTileManager$1() {
            AutoTileManager.this.mColorsSetting.setListening(false);
        }
    }

    public void destroy() {
        SecureSetting secureSetting = this.mColorsSetting;
        if (secureSetting != null) {
            secureSetting.setListening(false);
        }
        this.mAutoTracker.destroy();
        this.mHotspotController.removeCallback(this.mHotspotCallback);
        this.mDataSaverController.removeCallback(this.mDataSaverListener);
        this.mManagedProfileController.removeCallback(this.mProfileCallback);
        if (ColorDisplayManager.isNightDisplayAvailable(this.mContext)) {
            this.mNightDisplayListener.setCallback((NightDisplayListener.Callback) null);
        }
        this.mCastController.removeCallback(this.mCastCallback);
    }

    public void unmarkTileAsAutoAdded(String str) {
        this.mAutoTracker.setTileRemoved(str);
    }

    /* JADX INFO: renamed from: com.android.systemui.statusbar.phone.AutoTileManager$3, reason: invalid class name */
    class AnonymousClass3 implements DataSaverController.Listener {
        AnonymousClass3() {
        }

        @Override // com.android.systemui.statusbar.policy.DataSaverController.Listener
        public void onDataSaverChanged(boolean z) {
            if (!AutoTileManager.this.mAutoTracker.isAdded(AutoTileManager.SAVER) && z) {
                AutoTileManager.this.mHost.addTile(AutoTileManager.SAVER);
                AutoTileManager.this.mAutoTracker.setTileAdded(AutoTileManager.SAVER);
                AutoTileManager.this.mHandler.post(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$AutoTileManager$3$jtlbOv9xqjXTNoW_lFuZ_dYzc1k
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onDataSaverChanged$0$AutoTileManager$3();
                    }
                });
            }
        }

        public /* synthetic */ void lambda$onDataSaverChanged$0$AutoTileManager$3() {
            AutoTileManager.this.mDataSaverController.removeCallback(AutoTileManager.this.mDataSaverListener);
        }
    }

    /* JADX INFO: renamed from: com.android.systemui.statusbar.phone.AutoTileManager$4, reason: invalid class name */
    class AnonymousClass4 implements HotspotController.Callback {
        AnonymousClass4() {
        }

        @Override // com.android.systemui.statusbar.policy.HotspotController.Callback
        public void onHotspotChanged(boolean z, int i) {
            if (!AutoTileManager.this.mAutoTracker.isAdded(AutoTileManager.HOTSPOT) && z) {
                AutoTileManager.this.mHost.addTile(AutoTileManager.HOTSPOT);
                AutoTileManager.this.mAutoTracker.setTileAdded(AutoTileManager.HOTSPOT);
                AutoTileManager.this.mHandler.post(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$AutoTileManager$4$B3sgSxASy9hbK7cekuTaJNclHvY
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onHotspotChanged$0$AutoTileManager$4();
                    }
                });
            }
        }

        public /* synthetic */ void lambda$onHotspotChanged$0$AutoTileManager$4() {
            AutoTileManager.this.mHotspotController.removeCallback(AutoTileManager.this.mHotspotCallback);
        }
    }

    /* JADX INFO: renamed from: com.android.systemui.statusbar.phone.AutoTileManager$5, reason: invalid class name */
    class AnonymousClass5 implements NightDisplayListener.Callback {
        AnonymousClass5() {
        }

        public void onActivated(boolean z) {
            if (z) {
                addNightTile();
            }
        }

        public void onAutoModeChanged(int i) {
            if (i == 1 || i == 2) {
                addNightTile();
            }
        }

        private void addNightTile() {
            if (AutoTileManager.this.mAutoTracker.isAdded(AutoTileManager.NIGHT)) {
                return;
            }
            AutoTileManager.this.mHost.addTile(AutoTileManager.NIGHT);
            AutoTileManager.this.mAutoTracker.setTileAdded(AutoTileManager.NIGHT);
            AutoTileManager.this.mHandler.post(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$AutoTileManager$5$RSaNJ4x5t8UQTrBCygb8--uU0S0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$addNightTile$0$AutoTileManager$5();
                }
            });
        }

        public /* synthetic */ void lambda$addNightTile$0$AutoTileManager$5() {
            AutoTileManager.this.mNightDisplayListener.setCallback((NightDisplayListener.Callback) null);
        }
    }

    /* JADX INFO: renamed from: com.android.systemui.statusbar.phone.AutoTileManager$6, reason: invalid class name */
    class AnonymousClass6 implements CastController.Callback {
        AnonymousClass6() {
        }

        @Override // com.android.systemui.statusbar.policy.CastController.Callback
        public void onCastDevicesChanged() {
            if (AutoTileManager.this.mAutoTracker.isAdded(AutoTileManager.CAST)) {
                return;
            }
            boolean z = false;
            for (CastController.CastDevice castDevice : AutoTileManager.this.mCastController.getCastDevices()) {
                if (castDevice.state == 2 || castDevice.state == 1) {
                    z = true;
                    break;
                }
            }
            if (z) {
                AutoTileManager.this.mHost.addTile(AutoTileManager.CAST);
                AutoTileManager.this.mAutoTracker.setTileAdded(AutoTileManager.CAST);
                AutoTileManager.this.mHandler.post(new Runnable() { // from class: com.android.systemui.statusbar.phone.-$$Lambda$AutoTileManager$6$Es5SN3-RKnhrBR7n3pYQ0OR57uE
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onCastDevicesChanged$0$AutoTileManager$6();
                    }
                });
            }
        }

        public /* synthetic */ void lambda$onCastDevicesChanged$0$AutoTileManager$6() {
            AutoTileManager.this.mCastController.removeCallback(AutoTileManager.this.mCastCallback);
        }
    }
}
