package com.android.systemui;

import android.app.AlarmManager;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.ViewGroup;
import com.android.internal.colorextraction.ColorExtractor;
import com.android.internal.util.function.TriConsumer;
import com.android.internal.widget.LockPatternUtils;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.keyguard.ViewMediatorCallback;
import com.android.systemui.assist.AssistManager;
import com.android.systemui.classifier.FalsingManagerFactory;
import com.android.systemui.dock.DockManager;
import com.android.systemui.fragments.FragmentService;
import com.android.systemui.keyguard.DismissCallbackRegistry;
import com.android.systemui.plugins.statusbar.StatusBarStateController;
import com.android.systemui.power.EnhancedEstimates;
import com.android.systemui.power.EnhancedEstimatesImpl;
import com.android.systemui.statusbar.KeyguardIndicationController;
import com.android.systemui.statusbar.NotificationListener;
import com.android.systemui.statusbar.NotificationLockscreenUserManager;
import com.android.systemui.statusbar.NotificationLockscreenUserManagerImpl;
import com.android.systemui.statusbar.NotificationMediaManager;
import com.android.systemui.statusbar.ScrimView;
import com.android.systemui.statusbar.notification.NotificationEntryManager;
import com.android.systemui.statusbar.notification.NotificationInterruptionStateProvider;
import com.android.systemui.statusbar.notification.collection.NotificationData;
import com.android.systemui.statusbar.phone.DozeParameters;
import com.android.systemui.statusbar.phone.KeyguardBouncer;
import com.android.systemui.statusbar.phone.KeyguardEnvironmentImpl;
import com.android.systemui.statusbar.phone.LockIcon;
import com.android.systemui.statusbar.phone.NotificationIconAreaController;
import com.android.systemui.statusbar.phone.ScrimController;
import com.android.systemui.statusbar.phone.ScrimState;
import com.android.systemui.statusbar.phone.ShadeController;
import com.android.systemui.statusbar.phone.StatusBar;
import com.android.systemui.statusbar.phone.StatusBarKeyguardViewManager;
import com.android.systemui.statusbar.policy.DeviceProvisionedController;
import com.android.systemui.util.InjectionInflationController;
import com.android.systemui.util.leak.GarbageMonitor;
import com.android.systemui.volume.VolumeDialogComponent;
import com.coloros.systemui.keyguard.wallpaper.ILockScreenWallpaper;
import com.coloros.systemui.volume.ColorVolumeDialogComponent;
import dagger.Component;
import dagger.Module;
import dagger.Provides;
import java.util.function.Consumer;
import javax.inject.Named;
import javax.inject.Singleton;

/* JADX INFO: loaded from: classes2.dex */
@Module
public class SystemUIFactory {
    private static final String TAG = "SystemUIFactory";
    static SystemUIFactory mFactory;
    private SystemUIRootComponent mRootComponent;

    @Component(modules = {SystemUIFactory.class, DependencyProvider.class, DependencyBinder.class, ContextHolder.class})
    @Singleton
    public interface SystemUIRootComponent {
        @Singleton
        Dependency.DependencyInjector createDependency();

        @Singleton
        FragmentService.FragmentCreator createFragmentCreator();

        @Singleton
        GarbageMonitor createGarbageMonitor();

        InjectionInflationController.ViewCreator createViewCreator();

        @Singleton
        StatusBar.StatusBarInjector getStatusBarInjector();
    }

    @Provides
    @Singleton
    @Named(Dependency.ALLOW_NOTIFICATION_LONG_PRESS_NAME)
    public boolean provideAllowNotificationLongPress() {
        return true;
    }

    @Provides
    @Singleton
    public DockManager provideDockManager(Context context) {
        return null;
    }

    @Provides
    @Singleton
    @Named(Dependency.LEAK_REPORT_EMAIL_NAME)
    public String provideLeakReportEmail() {
        return null;
    }

    public static <T extends SystemUIFactory> T getInstance() {
        return (T) mFactory;
    }

    public static void createFromConfig(Context context) {
        String string = context.getString(R.string.config_systemUIFactoryComponent);
        if (string == null || string.length() == 0) {
            throw new RuntimeException("No SystemUIFactory component configured");
        }
        try {
            mFactory = (SystemUIFactory) context.getClassLoader().loadClass(string).newInstance();
            mFactory.init(context);
        } catch (Throwable th) {
            Log.w(TAG, "Error creating SystemUIFactory component: " + string, th);
            throw new RuntimeException(th);
        }
    }

    protected void init(Context context) {
        this.mRootComponent = DaggerSystemUIFactory_SystemUIRootComponent.builder().systemUIFactory(this).dependencyProvider(new DependencyProvider()).contextHolder(new ContextHolder(context)).build();
    }

    public SystemUIRootComponent getRootComponent() {
        return this.mRootComponent;
    }

    public StatusBarKeyguardViewManager createStatusBarKeyguardViewManager(Context context, ViewMediatorCallback viewMediatorCallback, LockPatternUtils lockPatternUtils) {
        return new StatusBarKeyguardViewManager(context, viewMediatorCallback, lockPatternUtils);
    }

    public KeyguardBouncer createKeyguardBouncer(Context context, ViewMediatorCallback viewMediatorCallback, LockPatternUtils lockPatternUtils, ViewGroup viewGroup, DismissCallbackRegistry dismissCallbackRegistry, KeyguardBouncer.BouncerExpansionCallback bouncerExpansionCallback) {
        return new KeyguardBouncer(context, viewMediatorCallback, lockPatternUtils, viewGroup, dismissCallbackRegistry, FalsingManagerFactory.getInstance(context), bouncerExpansionCallback, KeyguardUpdateMonitor.getInstance(context), new Handler(Looper.getMainLooper()));
    }

    public ScrimController createScrimController(ScrimView scrimView, ScrimView scrimView2, ILockScreenWallpaper iLockScreenWallpaper, TriConsumer<ScrimState, Float, ColorExtractor.GradientColors> triConsumer, Consumer<Integer> consumer, DozeParameters dozeParameters, AlarmManager alarmManager) {
        return new ScrimController(scrimView, scrimView2, triConsumer, consumer, dozeParameters, alarmManager);
    }

    public NotificationIconAreaController createNotificationIconAreaController(Context context, StatusBar statusBar, StatusBarStateController statusBarStateController) {
        return new NotificationIconAreaController(context, statusBar, statusBarStateController, (NotificationMediaManager) Dependency.get(NotificationMediaManager.class));
    }

    public KeyguardIndicationController createKeyguardIndicationController(Context context, ViewGroup viewGroup, LockIcon lockIcon) {
        return new KeyguardIndicationController(context, viewGroup, lockIcon);
    }

    public VolumeDialogComponent createVolumeDialogComponent(SystemUI systemUI, Context context) {
        return new VolumeDialogComponent(systemUI, context);
    }

    public ColorVolumeDialogComponent createColorVolumeDialogComponent(SystemUI systemUI, Context context) {
        return new ColorVolumeDialogComponent(systemUI, context);
    }

    @Provides
    @Singleton
    public NotificationData.KeyguardEnvironment provideKeyguardEnvironment(Context context) {
        return new KeyguardEnvironmentImpl();
    }

    @Provides
    @Singleton
    public NotificationLockscreenUserManager provideNotificationLockscreenUserManager(Context context) {
        return new NotificationLockscreenUserManagerImpl(context);
    }

    @Provides
    @Singleton
    public AssistManager provideAssistManager(DeviceProvisionedController deviceProvisionedController, Context context) {
        return new AssistManager(deviceProvisionedController, context);
    }

    @Provides
    @Singleton
    public NotificationEntryManager provideNotificationEntryManager(Context context) {
        return new NotificationEntryManager(context);
    }

    @Provides
    @Singleton
    public EnhancedEstimates provideEnhancedEstimates(Context context) {
        return new EnhancedEstimatesImpl();
    }

    @Provides
    @Singleton
    public NotificationListener provideNotificationListener(Context context) {
        return new NotificationListener(context);
    }

    @Provides
    @Singleton
    public NotificationInterruptionStateProvider provideNotificationInterruptionStateProvider(Context context) {
        return new NotificationInterruptionStateProvider(context);
    }

    @Provides
    @Singleton
    public ShadeController provideShadeController(Context context) {
        return (ShadeController) SysUiServiceProvider.getComponent(context, StatusBar.class);
    }

    @Module
    protected static class ContextHolder {
        private Context mContext;

        public ContextHolder(Context context) {
            this.mContext = context;
        }

        @Provides
        public Context provideContext() {
            return this.mContext;
        }
    }
}
