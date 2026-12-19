package com.android.systemui.qs;

import android.app.ActivityManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.UserHandle;
import android.os.UserManager;
import android.provider.Settings;
import android.service.quicksettings.Tile;
import android.text.TextUtils;
import android.util.Log;
import com.android.systemui.Dependency;
import com.android.systemui.DumpController;
import com.android.systemui.Dumpable;
import com.android.systemui.R;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.plugins.PluginListener;
import com.android.systemui.plugins.qs.QSFactory;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.plugins.qs.QSTileView;
import com.android.systemui.qs.external.CustomTile;
import com.android.systemui.qs.external.TileLifecycleManager;
import com.android.systemui.qs.external.TileServices;
import com.android.systemui.qs.tileimpl.QSFactoryImpl;
import com.android.systemui.shared.plugins.PluginManager;
import com.android.systemui.statusbar.phone.AutoTileManager;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.android.systemui.statusbar.phone.StatusBar;
import com.android.systemui.statusbar.phone.StatusBarIconController;
import com.android.systemui.tuner.TunerService;
import com.android.systemui.util.leak.GarbageMonitor;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.keyguard.wallpaper.LocalKeyguardWallpaperInfo;
import com.coloros.systemui.qs.SuperPowerSaveHelper;
import com.coloros.systemui.qs.helper.QSTileHostHelper;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;
import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Provider;
import javax.inject.Singleton;

/* JADX INFO: loaded from: classes2.dex */
@Singleton
public class QSTileHost implements QSHost, TunerService.Tunable, PluginListener<QSFactory>, Dumpable {
    public static final String TILES_SETTING = "sysui_qs_tiles";
    private AutoTileManager mAutoTiles;
    private final Context mContext;
    private int mCurrentUser;
    private final DumpController mDumpController;
    private QSTileHostHelper mHostHelper;
    private final StatusBarIconController mIconController;
    private final PluginManager mPluginManager;
    private final TileServices mServices;
    public StatusBar mStatusBar;
    private final TunerService mTunerService;
    private static final String TAG = "QSTileHost";
    private static final boolean DEBUG = Log.isLoggable(TAG, 3);
    private final LinkedHashMap<String, QSTile> mTiles = new LinkedHashMap<>();
    protected final ArrayList<String> mTileSpecs = new ArrayList<>();
    private final List<QSHost.Callback> mCallbacks = new ArrayList();
    private final ArrayList<QSFactory> mQsFactories = new ArrayList<>();

    @Override // com.android.systemui.qs.QSHost
    public void warn(String str, Throwable th) {
    }

    @Inject
    public QSTileHost(Context context, StatusBarIconController statusBarIconController, QSFactoryImpl qSFactoryImpl, @Named(Dependency.MAIN_HANDLER_NAME) Handler handler, @Named(Dependency.BG_LOOPER_NAME) Looper looper, PluginManager pluginManager, final TunerService tunerService, final Provider<AutoTileManager> provider, DumpController dumpController) {
        this.mIconController = statusBarIconController;
        this.mContext = context;
        this.mTunerService = tunerService;
        this.mPluginManager = pluginManager;
        this.mDumpController = dumpController;
        this.mServices = new TileServices(this, looper);
        qSFactoryImpl.setHost(this);
        this.mQsFactories.add(qSFactoryImpl);
        pluginManager.addPluginListener((PluginListener) this, QSFactory.class, true);
        this.mDumpController.addListener(this);
        this.mHostHelper = new QSTileHostHelper(this.mContext, this);
        handler.post(new Runnable() { // from class: com.android.systemui.qs.-$$Lambda$QSTileHost$8OyZkY1GXlSGEY9CusSz83dAxOw
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$new$0$QSTileHost(tunerService, provider);
            }
        });
    }

    public /* synthetic */ void lambda$new$0$QSTileHost(TunerService tunerService, Provider provider) {
        tunerService.addTunable(this, TILES_SETTING);
        this.mAutoTiles = (AutoTileManager) provider.get();
    }

    public StatusBarIconController getIconController() {
        return this.mIconController;
    }

    public void destroy() {
        this.mTiles.values().forEach(new Consumer() { // from class: com.android.systemui.qs.-$$Lambda$QSTileHost$sip37eSG6wpZ0BfWCQCwFvD9UyM
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                ((QSTile) obj).destroy();
            }
        });
        this.mAutoTiles.destroy();
        this.mTunerService.removeTunable(this);
        this.mServices.destroy();
        this.mPluginManager.removePluginListener(this);
        this.mDumpController.removeListener(this);
        this.mHostHelper.destroy();
    }

    @Override // com.android.systemui.plugins.PluginListener
    public void onPluginConnected(QSFactory qSFactory, Context context) {
        this.mQsFactories.add(0, qSFactory);
        String value = this.mTunerService.getValue(TILES_SETTING);
        onTuningChanged(TILES_SETTING, "");
        onTuningChanged(TILES_SETTING, value);
    }

    @Override // com.android.systemui.plugins.PluginListener
    public void onPluginDisconnected(QSFactory qSFactory) {
        this.mQsFactories.remove(qSFactory);
        String value = this.mTunerService.getValue(TILES_SETTING);
        onTuningChanged(TILES_SETTING, "");
        onTuningChanged(TILES_SETTING, value);
    }

    @Override // com.android.systemui.qs.QSHost
    public void addCallback(QSHost.Callback callback) {
        this.mCallbacks.add(callback);
    }

    @Override // com.android.systemui.qs.QSHost
    public void removeCallback(QSHost.Callback callback) {
        this.mCallbacks.remove(callback);
    }

    @Override // com.android.systemui.qs.QSHost
    public Collection<QSTile> getTiles() {
        return this.mTiles.values();
    }

    @Override // com.android.systemui.qs.QSHost
    public void collapsePanels() {
        if (this.mStatusBar == null) {
            this.mStatusBar = (StatusBar) SysUiServiceProvider.getComponent(this.mContext, StatusBar.class);
        }
        this.mStatusBar.postAnimateCollapsePanels();
    }

    @Override // com.android.systemui.qs.QSHost
    public void forceCollapsePanels() {
        if (this.mStatusBar == null) {
            this.mStatusBar = (StatusBar) SysUiServiceProvider.getComponent(this.mContext, StatusBar.class);
        }
        this.mStatusBar.postAnimateForceCollapsePanels();
    }

    @Override // com.android.systemui.qs.QSHost
    public void openPanels() {
        if (this.mStatusBar == null) {
            this.mStatusBar = (StatusBar) SysUiServiceProvider.getComponent(this.mContext, StatusBar.class);
        }
        this.mStatusBar.postAnimateOpenPanels();
    }

    @Override // com.android.systemui.qs.QSHost
    public Context getContext() {
        return this.mContext;
    }

    @Override // com.android.systemui.qs.QSHost
    public TileServices getTileServices() {
        return this.mServices;
    }

    @Override // com.android.systemui.qs.QSHost
    public int indexOf(String str) {
        return this.mTileSpecs.indexOf(str);
    }

    @Override // com.android.systemui.tuner.TunerService.Tunable
    public void onTuningChanged(String str, String str2) {
        boolean z;
        if (TILES_SETTING.equals(str)) {
            if (SuperPowerSaveHelper.getInstance().isSuperPowerSaveModel()) {
                str2 = this.mContext.getResources().getString(R.string.quick_settings_tiles_super_power_save_model);
            }
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "Recreating tiles");
            if (str2 == null && UserManager.isDeviceInDemoMode(this.mContext)) {
                str2 = this.mContext.getResources().getString(R.string.quick_settings_tiles_retail_mode);
            }
            final List<String> listLoadTileSpecs = loadTileSpecs(this.mContext, str2);
            if (ColorOSFeatureOption.isColorOSQuickSettings()) {
                this.mHostHelper.filterSpecs(listLoadTileSpecs);
            }
            int currentUser = ActivityManager.getCurrentUser();
            if (listLoadTileSpecs.equals(this.mTileSpecs) && currentUser == this.mCurrentUser) {
                return;
            }
            this.mTiles.entrySet().stream().filter(new Predicate() { // from class: com.android.systemui.qs.-$$Lambda$QSTileHost$tL3GWCpuev-DvXg1noj_yj7fk3Y
                @Override // java.util.function.Predicate
                public final boolean test(Object obj) {
                    return QSTileHost.lambda$onTuningChanged$2(listLoadTileSpecs, (Map.Entry) obj);
                }
            }).forEach(new Consumer() { // from class: com.android.systemui.qs.-$$Lambda$QSTileHost$_TW3-g9Ui2otBinO5ZHSBKxrVFI
                @Override // java.util.function.Consumer
                public final void accept(Object obj) {
                    QSTileHost.lambda$onTuningChanged$3((Map.Entry) obj);
                }
            });
            LinkedHashMap linkedHashMap = new LinkedHashMap();
            for (String str3 : listLoadTileSpecs) {
                QSTile qSTile = this.mTiles.get(str3);
                if (qSTile != null && (!((z = qSTile instanceof CustomTile)) || ((CustomTile) qSTile).getUser() == currentUser)) {
                    if (qSTile.isAvailable()) {
                        if (DEBUG) {
                            Log.d(TAG, "Adding " + qSTile);
                        }
                        qSTile.removeCallbacks();
                        if (!z && this.mCurrentUser != currentUser) {
                            qSTile.userSwitch(currentUser);
                        }
                        linkedHashMap.put(str3, qSTile);
                    } else {
                        qSTile.destroy();
                    }
                } else {
                    if (DEBUG) {
                        Log.d(TAG, "Creating tile: " + str3);
                    }
                    try {
                        QSTile qSTileCreateTile = createTile(str3);
                        if (qSTileCreateTile != null) {
                            if (qSTileCreateTile.isAvailable()) {
                                qSTileCreateTile.setTileSpec(str3);
                                linkedHashMap.put(str3, qSTileCreateTile);
                            } else {
                                qSTileCreateTile.destroy();
                            }
                        }
                    } catch (Throwable th) {
                        Log.w(TAG, "Error creating tile for spec: " + str3, th);
                    }
                }
            }
            this.mCurrentUser = currentUser;
            ArrayList arrayList = new ArrayList(this.mTileSpecs);
            this.mTileSpecs.clear();
            this.mTileSpecs.addAll(listLoadTileSpecs);
            this.mTiles.clear();
            this.mTiles.putAll(linkedHashMap);
            if (linkedHashMap.isEmpty() && !listLoadTileSpecs.isEmpty()) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "No valid tiles on tuning changed. Setting to default.");
                changeTiles(arrayList, loadTileSpecs(this.mContext, ""));
            } else {
                for (int i = 0; i < this.mCallbacks.size(); i++) {
                    this.mCallbacks.get(i).onTilesChanged();
                }
            }
        }
    }

    static /* synthetic */ boolean lambda$onTuningChanged$2(List list, Map.Entry entry) {
        return !list.contains(entry.getKey());
    }

    static /* synthetic */ void lambda$onTuningChanged$3(Map.Entry entry) {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "Destroying tile: " + ((String) entry.getKey()));
        ((QSTile) entry.getValue()).destroy();
    }

    @Override // com.android.systemui.qs.QSHost
    public void removeTile(final String str) {
        changeTileSpecs(new Predicate() { // from class: com.android.systemui.qs.-$$Lambda$QSTileHost$lvnGvThFo7-HeGkbFqhwU9KCtaQ
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return ((List) obj).remove(str);
            }
        });
    }

    @Override // com.android.systemui.qs.QSHost
    public void unmarkTileAsAutoAdded(String str) {
        AutoTileManager autoTileManager = this.mAutoTiles;
        if (autoTileManager != null) {
            autoTileManager.unmarkTileAsAutoAdded(str);
        }
    }

    public void addTile(final String str) {
        changeTileSpecs(new Predicate() { // from class: com.android.systemui.qs.-$$Lambda$QSTileHost$iiTl64od8Xx0qaz8exmdhzyHaWg
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return ((List) obj).add(str);
            }
        });
    }

    private void changeTileSpecs(Predicate<List<String>> predicate) {
        List<String> listLoadTileSpecs = loadTileSpecs(this.mContext, Settings.Secure.getStringForUser(this.mContext.getContentResolver(), TILES_SETTING, ActivityManager.getCurrentUser()));
        if (predicate.test(listLoadTileSpecs)) {
            Settings.Secure.putStringForUser(this.mContext.getContentResolver(), TILES_SETTING, TextUtils.join(NavigationBarInflaterView.BUTTON_SEPARATOR, listLoadTileSpecs), ActivityManager.getCurrentUser());
        }
    }

    public void addTile(ComponentName componentName) {
        synchronized (this.mTileSpecs) {
            ArrayList arrayList = new ArrayList(this.mTileSpecs);
            arrayList.add(0, CustomTile.toSpec(componentName));
            changeTiles(this.mTileSpecs, arrayList);
        }
    }

    public void removeTile(ComponentName componentName) {
        synchronized (this.mTileSpecs) {
            ArrayList arrayList = new ArrayList(this.mTileSpecs);
            arrayList.remove(CustomTile.toSpec(componentName));
            changeTiles(this.mTileSpecs, arrayList);
        }
    }

    public void changeTiles(List<String> list, List<String> list2) {
        ArrayList arrayList = new ArrayList(list);
        int size = arrayList.size();
        for (int i = 0; i < size; i++) {
            String str = (String) arrayList.get(i);
            if (str.startsWith(CustomTile.PREFIX) && !list2.contains(str)) {
                ComponentName componentFromSpec = CustomTile.getComponentFromSpec(str);
                TileLifecycleManager tileLifecycleManager = new TileLifecycleManager(new Handler(), this.mContext, this.mServices, new Tile(), new Intent().setComponent(componentFromSpec), new UserHandle(ActivityManager.getCurrentUser()));
                tileLifecycleManager.onStopListening();
                tileLifecycleManager.onTileRemoved();
                TileLifecycleManager.setTileAdded(this.mContext, componentFromSpec, false);
                tileLifecycleManager.flushMessagesAndUnbind();
            }
        }
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "saveCurrentTiles " + list2);
        Settings.Secure.putStringForUser(getContext().getContentResolver(), TILES_SETTING, TextUtils.join(NavigationBarInflaterView.BUTTON_SEPARATOR, list2), ActivityManager.getCurrentUser());
    }

    public QSTile createTile(String str) {
        for (int i = 0; i < this.mQsFactories.size(); i++) {
            QSTile qSTileCreateTile = this.mQsFactories.get(i).createTile(str);
            if (qSTileCreateTile != null) {
                return qSTileCreateTile;
            }
        }
        return null;
    }

    public QSTileView createTileView(QSTile qSTile, boolean z) {
        for (int i = 0; i < this.mQsFactories.size(); i++) {
            QSTileView qSTileViewCreateTileView = this.mQsFactories.get(i).createTileView(qSTile, z);
            if (qSTileViewCreateTileView != null) {
                return qSTileViewCreateTileView;
            }
        }
        throw new RuntimeException("Default factory didn't create view for " + qSTile.getTileSpec());
    }

    protected static List<String> loadTileSpecs(Context context, String str) {
        Resources resources = context.getResources();
        String defaultTileString = QSTileHostHelper.getDefaultTileString(context);
        if (TextUtils.isEmpty(str)) {
            str = resources.getString(R.string.quick_settings_tiles);
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "Loaded tile specs from config: " + str);
        } else {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "Loaded tile specs from setting: " + str);
        }
        ArrayList arrayList = new ArrayList();
        boolean z = false;
        for (String str2 : str.split(NavigationBarInflaterView.BUTTON_SEPARATOR)) {
            String strTrim = str2.trim();
            if (!strTrim.isEmpty()) {
                if (!strTrim.equals(LocalKeyguardWallpaperInfo.DEFINE_LOCAL_PATH)) {
                    arrayList.add(strTrim);
                } else if (!z) {
                    arrayList.addAll(Arrays.asList(defaultTileString.split(NavigationBarInflaterView.BUTTON_SEPARATOR)));
                    if (!ColorOSFeatureOption.isColorOSQuickSettings() && Build.IS_DEBUGGABLE) {
                        arrayList.add(GarbageMonitor.MemoryTile.TILE_SPEC);
                    }
                    z = true;
                }
            }
        }
        return arrayList;
    }

    @Override // com.android.systemui.Dumpable
    public void dump(final FileDescriptor fileDescriptor, final PrintWriter printWriter, final String[] strArr) {
        printWriter.println("QSTileHost:");
        this.mTiles.values().stream().filter(new Predicate() { // from class: com.android.systemui.qs.-$$Lambda$QSTileHost$w0YHlhMwIm7qnoeEO7kRZCq47o8
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return QSTileHost.lambda$dump$6((QSTile) obj);
            }
        }).forEach(new Consumer() { // from class: com.android.systemui.qs.-$$Lambda$QSTileHost$8dGA3dPDXgH8k-YhV5jUASLKyAo
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                ((Dumpable) ((QSTile) obj)).dump(fileDescriptor, printWriter, strArr);
            }
        });
    }

    static /* synthetic */ boolean lambda$dump$6(QSTile qSTile) {
        return qSTile instanceof Dumpable;
    }

    @Override // com.android.systemui.qs.QSHost
    public QSTileHostHelper getHostHelper() {
        return this.mHostHelper;
    }
}
