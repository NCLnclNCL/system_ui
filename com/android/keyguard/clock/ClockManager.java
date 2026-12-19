package com.android.keyguard.clock;

import android.content.ContentResolver;
import android.content.Context;
import android.content.res.Resources;
import android.database.ContentObserver;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.ArrayMap;
import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import androidx.annotation.VisibleForTesting;
import androidx.lifecycle.Observer;
import com.android.systemui.colorextraction.SysuiColorExtractor;
import com.android.systemui.dock.DockManager;
import com.android.systemui.plugins.ClockPlugin;
import com.android.systemui.plugins.PluginListener;
import com.android.systemui.settings.CurrentUserObservable;
import com.android.systemui.shared.plugins.PluginManager;
import com.android.systemui.util.InjectionInflationController;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.keyguard.clock.DualClockController;
import com.coloros.systemui.keyguard.clock.HorizontalDualClockController;
import com.coloros.systemui.keyguard.clock.HorizontalSingleClockController;
import com.coloros.systemui.keyguard.clock.SingleClockController;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import javax.inject.Inject;
import javax.inject.Singleton;

/* JADX INFO: loaded from: classes.dex */
@Singleton
public final class ClockManager {
    private static final String TAG = "ClockOptsProvider";
    private final List<Supplier<ClockPlugin>> mBuiltinClocks;
    private final ContentObserver mContentObserver;
    private final ContentResolver mContentResolver;
    private final Context mContext;
    private final CurrentUserObservable mCurrentUserObservable;
    private final Observer<Integer> mCurrentUserObserver;
    private final DockManager.DockEventListener mDockEventListener;
    private final DockManager mDockManager;
    private final int mHeight;
    private boolean mIsDocked;
    private final Map<ClockChangedListener, AvailableClocks> mListeners;
    private final Handler mMainHandler;
    private final PluginManager mPluginManager;
    private final AvailableClocks mPreviewClocks;
    private final SettingsWrapper mSettingsWrapper;
    private final int mWidth;

    public interface ClockChangedListener {
        void onClockChanged(ClockPlugin clockPlugin);
    }

    public /* synthetic */ void lambda$new$0$ClockManager(Integer num) {
        reload();
    }

    @Inject
    public ClockManager(Context context, InjectionInflationController injectionInflationController, PluginManager pluginManager, SysuiColorExtractor sysuiColorExtractor, DockManager dockManager) {
        this(context, injectionInflationController, pluginManager, sysuiColorExtractor, context.getContentResolver(), new CurrentUserObservable(context), new SettingsWrapper(context.getContentResolver()), dockManager);
    }

    @VisibleForTesting
    ClockManager(Context context, InjectionInflationController injectionInflationController, PluginManager pluginManager, final SysuiColorExtractor sysuiColorExtractor, ContentResolver contentResolver, CurrentUserObservable currentUserObservable, SettingsWrapper settingsWrapper, DockManager dockManager) {
        this.mBuiltinClocks = new ArrayList();
        this.mMainHandler = new Handler(Looper.getMainLooper());
        this.mContentObserver = new ContentObserver(this.mMainHandler) { // from class: com.android.keyguard.clock.ClockManager.1
            @Override // android.database.ContentObserver
            public void onChange(boolean z, Uri uri, int i) {
                super.onChange(z, uri, i);
                if (Objects.equals(Integer.valueOf(i), ClockManager.this.mCurrentUserObservable.getCurrentUser().getValue())) {
                    ClockManager.this.reload();
                }
            }
        };
        this.mCurrentUserObserver = new Observer() { // from class: com.android.keyguard.clock.-$$Lambda$ClockManager$hg7TNpAa_jeQQKjwxI39ao59w9U
            @Override // androidx.lifecycle.Observer
            public final void onChanged(Object obj) {
                this.f$0.lambda$new$0$ClockManager((Integer) obj);
            }
        };
        this.mDockEventListener = new DockManager.DockEventListener() { // from class: com.android.keyguard.clock.ClockManager.2
            @Override // com.android.systemui.dock.DockManager.DockEventListener
            public void onEvent(int i) {
                ClockManager clockManager = ClockManager.this;
                boolean z = true;
                if (i != 1 && i != 2) {
                    z = false;
                }
                clockManager.mIsDocked = z;
                ClockManager.this.reload();
            }
        };
        this.mListeners = new ArrayMap();
        this.mContext = context;
        this.mPluginManager = pluginManager;
        this.mContentResolver = contentResolver;
        this.mSettingsWrapper = settingsWrapper;
        this.mCurrentUserObservable = currentUserObservable;
        this.mDockManager = dockManager;
        this.mPreviewClocks = new AvailableClocks();
        final Resources resources = context.getResources();
        final LayoutInflater layoutInflaterInjectable = injectionInflationController.injectable(LayoutInflater.from(context));
        if (KeyguardFeatureOption.isSupportOppoClockStyle()) {
            if (RealmeFeatureOption.isRealme()) {
                addBuiltinClock(new Supplier() { // from class: com.android.keyguard.clock.-$$Lambda$ClockManager$qcpjSm9nfcenHjNSU7lKV-TGsX4
                    @Override // java.util.function.Supplier
                    public final Object get() {
                        return ClockManager.lambda$new$1(resources, layoutInflaterInjectable, sysuiColorExtractor);
                    }
                });
                addBuiltinClock(new Supplier() { // from class: com.android.keyguard.clock.-$$Lambda$ClockManager$mCJuewhSbfqGAUXaP_8PWw4nqZs
                    @Override // java.util.function.Supplier
                    public final Object get() {
                        return ClockManager.lambda$new$2(resources, layoutInflaterInjectable, sysuiColorExtractor);
                    }
                });
            } else {
                addBuiltinClock(new Supplier() { // from class: com.android.keyguard.clock.-$$Lambda$ClockManager$8FQpBgoj5vEk5kLvdaEBYOVt84o
                    @Override // java.util.function.Supplier
                    public final Object get() {
                        return this.f$0.lambda$new$3$ClockManager(layoutInflaterInjectable, sysuiColorExtractor);
                    }
                });
                addBuiltinClock(new Supplier() { // from class: com.android.keyguard.clock.-$$Lambda$ClockManager$Wyd0pOmUTgCTCUCLjuwkpA0u8Vc
                    @Override // java.util.function.Supplier
                    public final Object get() {
                        return this.f$0.lambda$new$4$ClockManager(layoutInflaterInjectable, sysuiColorExtractor);
                    }
                });
            }
        } else {
            addBuiltinClock(new Supplier() { // from class: com.android.keyguard.clock.-$$Lambda$ClockManager$PTxXa4NJTfXpfMZeNRAQjc0KKNc
                @Override // java.util.function.Supplier
                public final Object get() {
                    return ClockManager.lambda$new$5(resources, layoutInflaterInjectable, sysuiColorExtractor);
                }
            });
            addBuiltinClock(new Supplier() { // from class: com.android.keyguard.clock.-$$Lambda$ClockManager$asFCCaBCbJR_fHqK_MS5trnRxBs
                @Override // java.util.function.Supplier
                public final Object get() {
                    return ClockManager.lambda$new$6(resources, layoutInflaterInjectable, sysuiColorExtractor);
                }
            });
            addBuiltinClock(new Supplier() { // from class: com.android.keyguard.clock.-$$Lambda$ClockManager$rgoqkkbgXeF79jasDe-AluCia7A
                @Override // java.util.function.Supplier
                public final Object get() {
                    return ClockManager.lambda$new$7(resources, layoutInflaterInjectable, sysuiColorExtractor);
                }
            });
        }
        DisplayMetrics displayMetrics = resources.getDisplayMetrics();
        this.mWidth = displayMetrics.widthPixels;
        this.mHeight = displayMetrics.heightPixels;
    }

    static /* synthetic */ ClockPlugin lambda$new$1(Resources resources, LayoutInflater layoutInflater, SysuiColorExtractor sysuiColorExtractor) {
        return new HorizontalSingleClockController(resources, layoutInflater, sysuiColorExtractor);
    }

    static /* synthetic */ ClockPlugin lambda$new$2(Resources resources, LayoutInflater layoutInflater, SysuiColorExtractor sysuiColorExtractor) {
        return new HorizontalDualClockController(resources, layoutInflater, sysuiColorExtractor);
    }

    public /* synthetic */ ClockPlugin lambda$new$3$ClockManager(LayoutInflater layoutInflater, SysuiColorExtractor sysuiColorExtractor) {
        return new SingleClockController(this.mContext, layoutInflater, sysuiColorExtractor);
    }

    public /* synthetic */ ClockPlugin lambda$new$4$ClockManager(LayoutInflater layoutInflater, SysuiColorExtractor sysuiColorExtractor) {
        return new DualClockController(this.mContext, layoutInflater, sysuiColorExtractor);
    }

    static /* synthetic */ ClockPlugin lambda$new$5(Resources resources, LayoutInflater layoutInflater, SysuiColorExtractor sysuiColorExtractor) {
        return new DefaultClockController(resources, layoutInflater, sysuiColorExtractor);
    }

    static /* synthetic */ ClockPlugin lambda$new$6(Resources resources, LayoutInflater layoutInflater, SysuiColorExtractor sysuiColorExtractor) {
        return new BubbleClockController(resources, layoutInflater, sysuiColorExtractor);
    }

    static /* synthetic */ ClockPlugin lambda$new$7(Resources resources, LayoutInflater layoutInflater, SysuiColorExtractor sysuiColorExtractor) {
        return new AnalogClockController(resources, layoutInflater, sysuiColorExtractor);
    }

    public void addOnClockChangedListener(ClockChangedListener clockChangedListener) {
        if (this.mListeners.isEmpty()) {
            register();
        }
        AvailableClocks availableClocks = new AvailableClocks();
        for (int i = 0; i < this.mBuiltinClocks.size(); i++) {
            availableClocks.addClockPlugin(this.mBuiltinClocks.get(i).get());
        }
        this.mListeners.put(clockChangedListener, availableClocks);
        this.mPluginManager.addPluginListener((PluginListener) availableClocks, ClockPlugin.class, true);
        reload();
    }

    public void removeOnClockChangedListener(ClockChangedListener clockChangedListener) {
        this.mPluginManager.removePluginListener(this.mListeners.remove(clockChangedListener));
        if (this.mListeners.isEmpty()) {
            unregister();
        }
    }

    List<ClockInfo> getClockInfos() {
        return this.mPreviewClocks.getInfo();
    }

    ClockPlugin getCurrentClock() {
        return this.mPreviewClocks.getCurrentClock();
    }

    @VisibleForTesting
    boolean isDocked() {
        return this.mIsDocked;
    }

    @VisibleForTesting
    ContentObserver getContentObserver() {
        return this.mContentObserver;
    }

    private void addBuiltinClock(Supplier<ClockPlugin> supplier) {
        this.mPreviewClocks.addClockPlugin(supplier.get());
        this.mBuiltinClocks.add(supplier);
    }

    private void register() {
        this.mPluginManager.addPluginListener((PluginListener) this.mPreviewClocks, ClockPlugin.class, true);
        this.mContentResolver.registerContentObserver(Settings.Secure.getUriFor("lock_screen_custom_clock_face"), false, this.mContentObserver, -1);
        this.mContentResolver.registerContentObserver(Settings.Secure.getUriFor("docked_clock_face"), false, this.mContentObserver, -1);
        this.mCurrentUserObservable.getCurrentUser().observeForever(this.mCurrentUserObserver);
        DockManager dockManager = this.mDockManager;
        if (dockManager != null) {
            dockManager.addListener(this.mDockEventListener);
        }
    }

    private void unregister() {
        this.mPluginManager.removePluginListener(this.mPreviewClocks);
        this.mContentResolver.unregisterContentObserver(this.mContentObserver);
        this.mCurrentUserObservable.getCurrentUser().removeObserver(this.mCurrentUserObserver);
        DockManager dockManager = this.mDockManager;
        if (dockManager != null) {
            dockManager.removeListener(this.mDockEventListener);
        }
    }

    public void reload() {
        this.mPreviewClocks.reload();
        this.mListeners.forEach(new BiConsumer() { // from class: com.android.keyguard.clock.-$$Lambda$ClockManager$zp1dTpWUqJXJTWtb24SQMCqkt1g
            @Override // java.util.function.BiConsumer
            public final void accept(Object obj, Object obj2) {
                ClockManager.lambda$reload$8((ClockManager.ClockChangedListener) obj, (ClockManager.AvailableClocks) obj2);
            }
        });
    }

    static /* synthetic */ void lambda$reload$8(ClockChangedListener clockChangedListener, AvailableClocks availableClocks) {
        availableClocks.reload();
        ClockPlugin currentClock = availableClocks.getCurrentClock();
        if (currentClock instanceof DefaultClockController) {
            clockChangedListener.onClockChanged(null);
        } else {
            clockChangedListener.onClockChanged(currentClock);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    final class AvailableClocks implements PluginListener<ClockPlugin> {
        private final List<ClockInfo> mClockInfo;
        private final Map<String, ClockPlugin> mClocks;
        private ClockPlugin mCurrentClock;

        private AvailableClocks() {
            this.mClocks = new ArrayMap();
            this.mClockInfo = new ArrayList();
        }

        @Override // com.android.systemui.plugins.PluginListener
        public void onPluginConnected(ClockPlugin clockPlugin, Context context) {
            addClockPlugin(clockPlugin);
            reload();
            if (clockPlugin == this.mCurrentClock) {
                ClockManager.this.reload();
            }
        }

        @Override // com.android.systemui.plugins.PluginListener
        public void onPluginDisconnected(ClockPlugin clockPlugin) {
            boolean z = clockPlugin == this.mCurrentClock;
            removeClockPlugin(clockPlugin);
            reload();
            if (z) {
                ClockManager.this.reload();
            }
        }

        ClockPlugin getCurrentClock() {
            return this.mCurrentClock;
        }

        List<ClockInfo> getInfo() {
            return this.mClockInfo;
        }

        void addClockPlugin(final ClockPlugin clockPlugin) {
            String name = clockPlugin.getClass().getName();
            this.mClocks.put(clockPlugin.getClass().getName(), clockPlugin);
            List<ClockInfo> list = this.mClockInfo;
            ClockInfo.Builder id = ClockInfo.builder().setName(clockPlugin.getName()).setTitle(clockPlugin.getTitle()).setId(name);
            clockPlugin.getClass();
            list.add(id.setThumbnail(new Supplier() { // from class: com.android.keyguard.clock.-$$Lambda$d3U4w-CuqsezzeLGogc1fLHnUj0
                @Override // java.util.function.Supplier
                public final Object get() {
                    return clockPlugin.getThumbnail();
                }
            }).setPreview(new Supplier() { // from class: com.android.keyguard.clock.-$$Lambda$ClockManager$AvailableClocks$3xFQeynnnUMh38fqZ7v9xTaqzmA
                @Override // java.util.function.Supplier
                public final Object get() {
                    return this.f$0.lambda$addClockPlugin$0$ClockManager$AvailableClocks(clockPlugin);
                }
            }).build());
        }

        public /* synthetic */ Bitmap lambda$addClockPlugin$0$ClockManager$AvailableClocks(ClockPlugin clockPlugin) {
            return clockPlugin.getPreview(ClockManager.this.mWidth, ClockManager.this.mHeight);
        }

        private void removeClockPlugin(ClockPlugin clockPlugin) {
            String name = clockPlugin.getClass().getName();
            this.mClocks.remove(name);
            for (int i = 0; i < this.mClockInfo.size(); i++) {
                if (name.equals(this.mClockInfo.get(i).getId())) {
                    this.mClockInfo.remove(i);
                    return;
                }
            }
        }

        void reload() {
            this.mCurrentClock = getClockPlugin();
        }

        private ClockPlugin getClockPlugin() {
            ClockPlugin clockPlugin;
            String dockedClockFace;
            if (!ClockManager.this.isDocked() || (dockedClockFace = ClockManager.this.mSettingsWrapper.getDockedClockFace(ClockManager.this.mCurrentUserObservable.getCurrentUser().getValue().intValue())) == null) {
                clockPlugin = null;
            } else {
                clockPlugin = this.mClocks.get(dockedClockFace);
                if (clockPlugin != null) {
                    return clockPlugin;
                }
            }
            String lockScreenCustomClockFace = ClockManager.this.mSettingsWrapper.getLockScreenCustomClockFace(ClockManager.this.mCurrentUserObservable.getCurrentUser().getValue().intValue());
            return lockScreenCustomClockFace != null ? this.mClocks.get(lockScreenCustomClockFace) : clockPlugin;
        }
    }
}
