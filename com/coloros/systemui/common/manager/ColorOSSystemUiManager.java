package com.coloros.systemui.common.manager;

import android.content.Context;
import android.os.Handler;
import android.os.UserHandle;
import com.android.systemui.Dependency;
import com.android.systemui.statusbar.phone.StatusBar;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.feature.CustomizeFeatureOption;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.common.manager.ComponentManager;
import com.coloros.common.thread.ThreadManager;
import com.coloros.common.util.LogUtil;
import com.coloros.common.util.ResourceUtil;
import com.coloros.common.util.Util;
import com.coloros.customize.systemui.qs.ColorQSCarrierTextControllerEx;
import com.coloros.customize.systemui.qs.tiles.ColorAirplaneModeTileEx;
import com.coloros.customize.systemui.qs.tiles.ColorNfcTileFelicaEx;
import com.coloros.customize.systemui.statusbar.common.observer.StatusBarExpandableObserver;
import com.coloros.customize.systemui.statusbar.policy.MobileSignalExpController;
import com.coloros.customize.systemui.statusbar.policy.NavigationBarViewControllerEx;
import com.coloros.systemui.aod.aodclock.feature.AodFeatureOptions;
import com.coloros.systemui.aod.aodclock.helper.AodStateHelper;
import com.coloros.systemui.common.blackscreen.feature.BlackScreenFeatureOption;
import com.coloros.systemui.common.edgepanel.feature.EdgePanelFeatureOption;
import com.coloros.systemui.common.helper.ScreenDecorationsHelper;
import com.coloros.systemui.common.helper.ScreenSizeHelper;
import com.coloros.systemui.common.keyguard.feature.KeyguardFeatureOption;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.multiluser.MultiUserReceiver;
import com.coloros.systemui.common.navbar.feature.NavBarFeatureOption;
import com.coloros.systemui.common.observer.ChildrenModeObserver;
import com.coloros.systemui.common.observer.DevelopmentSettingsObserver;
import com.coloros.systemui.common.observer.FocusModeSettingsObserver;
import com.coloros.systemui.common.observer.LockTaskModeObserver;
import com.coloros.systemui.common.observer.SplitScreenObserver;
import com.coloros.systemui.common.observer.SuperPowerListSettingsObserver;
import com.coloros.systemui.common.observer.SuperPowerSaveSettingsObserver;
import com.coloros.systemui.common.observer.SuperPowerWhiteListObserver;
import com.coloros.systemui.common.observer.TalkbackObserver;
import com.coloros.systemui.common.receiver.BluetoothStateReceiver;
import com.coloros.systemui.common.receiver.DragStateReceiver;
import com.coloros.systemui.common.receiver.ForceClearReceiver;
import com.coloros.systemui.common.receiver.RomUpdateReceiver;
import com.coloros.systemui.common.receiver.ScreenStateReceiver;
import com.coloros.systemui.common.receiver.SystemDialogReceiver;
import com.coloros.systemui.common.receiver.TestModeReceiver;
import com.coloros.systemui.common.receiver.ThemeReceiver;
import com.coloros.systemui.common.receiver.TimeReceiver;
import com.coloros.systemui.common.receiver.WifiApStateReceiver;
import com.coloros.systemui.common.settings.others.ThemeBundleUtils;
import com.coloros.systemui.common.settingsfeature.SettingsFeatureProxyManager;
import com.coloros.systemui.common.settingsvalue.SettingsValueProxyManager;
import com.coloros.systemui.common.statistic.DailyStatisticProxyManager;
import com.coloros.systemui.common.statusbar.feature.StatusBarFeatureOption;
import com.coloros.systemui.gesture.GestureAppList;
import com.coloros.systemui.keyguard.customize.KeyguardCustomizeManager;
import com.coloros.systemui.keyguard.frontcamera.receiver.FrontCameraAnimReceiver;
import com.coloros.systemui.keyguard.util.KeyguardThreadUtil;
import com.coloros.systemui.navbar.AppNavigationBarList;
import com.coloros.systemui.notification.NotificationCenterManager;
import com.coloros.systemui.qs.AppQsTileBlackList;
import com.coloros.systemui.qs.PageIndicatorExt;
import com.coloros.systemui.qs.QuickStatusBarHeaderExt;
import com.coloros.systemui.qs.helper.ColorQSFontHelper;
import com.coloros.systemui.qs.helper.IQSFragmentHelper;
import com.coloros.systemui.qs.helper.QSFragmentHelperImpl;
import com.coloros.systemui.qs.helper.QSTileFilterHelper;
import com.coloros.systemui.qs.helper.UserSwitcherControllerHelper;
import com.coloros.systemui.statusbar.helper.BatteryControllerHelperImpl;
import com.coloros.systemui.statusbar.helper.CollapsedStatusBarFragmentHelperImpl;
import com.coloros.systemui.statusbar.helper.StatusBarHelper;
import com.coloros.systemui.statusbar.phone.helper.ICollapsedStatusBarFragmentHelper;
import com.coloros.systemui.statusbar.policy.CirCleBatteryController;
import com.coloros.systemui.statusbar.policy.MobileSignalControllerEx;
import com.coloros.systemui.statusbar.policy.NetworkControllerImplEx;
import com.coloros.systemui.statusbar.policy.NetworkSpeedMonitorController;
import com.coloros.systemui.statusbar.policy.WifiSignalControllerEx;
import com.coloros.systemui.statusbar.policy.helper.IBatteryControllerHelper;
import com.coloros.systemui.statusbar.utils.AppStatusBarList;
import com.coloros.systemui.statusbar.utils.StatusBarAnimBlackList;

/* JADX INFO: loaded from: classes2.dex */
public class ColorOSSystemUiManager extends ComponentManager {
    public static final String TAG = "ColorOSSystemUiManager";
    private static final ColorOSSystemUiManager sColorOSSystemUiManager = new ColorOSSystemUiManager();
    private Context mContext;
    private Handler mHandler;
    private StatusBar mStatusBar;

    public static ColorOSSystemUiManager getInstance() {
        return sColorOSSystemUiManager;
    }

    private ColorOSSystemUiManager() {
    }

    public void init(Context context) {
        this.mContext = context.getApplicationContext();
        ResourceUtil.init(this.mContext);
        loadFeatureOption(this.mContext);
        ThreadManager.getInstance().start();
        LogUtil.init(this.mContext, ThreadManager.getInstance().getThreadHandler());
        ThemeBundleUtils.init(context);
        StatusBarAnimBlackList.INSTANCE.initStatusBarAnimBlackList(this.mContext);
        AppStatusBarList.init();
        AppNavigationBarList.init(this.mContext);
        GestureAppList.init(this.mContext);
        AppQsTileBlackList.init(this.mContext);
        KeyguardCustomizeManager.getInstance().init(this.mContext);
    }

    public void onStart(Handler handler, StatusBar statusBar) {
        this.mHandler = handler;
        this.mStatusBar = statusBar;
        if (ColorOSFeatureOption.isColorOSStyle()) {
            addComponent();
            SettingsValueProxyManager.getInstance().checkValidity(this.mContext);
            registerObserver();
            ((NotificationCenterManager) getComponent(NotificationCenterManager.class)).initExt(this.mContext);
        }
        ColorOSNavigationBarManager.getInstance().init(this.mContext);
    }

    public void onStartEnd() {
        if (ColorOSFeatureOption.isColorOSStyle()) {
            ((NotificationCenterManager) getComponent(NotificationCenterManager.class)).init(this.mContext, this.mHandler, this.mStatusBar);
            registerReceiver();
            MultiUserContentHelper.registerMultiUserListener();
            SettingsValueProxyManager.getInstance().registerMultiUserListener(this.mContext);
            SettingsFeatureProxyManager.getInstance().sendMsgs(this.mContext);
            DailyStatisticProxyManager.getInstance().init(this.mContext);
        }
    }

    public Context getContext() {
        return this.mContext;
    }

    public Handler getHandler() {
        return this.mHandler;
    }

    public StatusBar getStatusBar() {
        return this.mStatusBar;
    }

    private void registerReceiver() {
        RomUpdateReceiver.getInstance().register(this.mContext, UserHandle.ALL, null);
        MultiUserReceiver.getInstance().register(this.mContext, UserHandle.ALL, null);
        ForceClearReceiver.getInstance().register(this.mContext, UserHandle.ALL, null);
        ThemeReceiver.getInstance().register(this.mContext, UserHandle.ALL, null);
        DragStateReceiver.getInstance().register(this.mContext, UserHandle.ALL, null);
        TestModeReceiver.INSTANCE.getInstance().register(this.mContext, UserHandle.ALL, null);
        SystemDialogReceiver.getInstance().register(this.mContext, UserHandle.ALL, null);
        TimeReceiver.getInstance().register(this.mContext, UserHandle.ALL, (Handler) Dependency.get(Dependency.TIME_TICK_HANDLER));
        ScreenStateReceiver.getInstance().register(this.mContext, UserHandle.ALL, null);
        FrontCameraAnimReceiver.getInstance().register(this.mContext, UserHandle.ALL, KeyguardThreadUtil.getWorkHandler());
        WifiApStateReceiver.getInstance().register(this.mContext, UserHandle.ALL, null);
        BluetoothStateReceiver.getInstance().register(this.mContext, UserHandle.ALL, null);
        SuperPowerListSettingsObserver.getInstance().registerForUserSwitch(this.mContext, 0, false);
    }

    private void registerObserver() {
        ChildrenModeObserver.getInstance().registerForUserSwitch(this.mContext, false);
        LockTaskModeObserver.getInstance().registerForUserSwitch(this.mContext, false);
        TalkbackObserver.getInstance().registerForUserSwitch(this.mContext, false);
        SplitScreenObserver.getInstance().registerForUserSwitch(this.mContext, false);
        DevelopmentSettingsObserver.getInstance().register(this.mContext, -1, false);
        FocusModeSettingsObserver.getsInstance().registerForUserSwitch(this.mContext, false);
        StatusBarExpandableObserver.getInstance().registerForUserSwitch(this.mContext, false);
        SuperPowerSaveSettingsObserver.getInstance().registerForUserSwitch(this.mContext, 0, false);
        SuperPowerWhiteListObserver.getInstance().registerForUserSwitch(this.mContext, 0, false);
    }

    private void addComponent() {
        addComponent(NotificationCenterManager.class, NotificationCenterManager.getInstance());
        addComponent(ICollapsedStatusBarFragmentHelper.class, CollapsedStatusBarFragmentHelperImpl.getInstance());
        addComponent(IBatteryControllerHelper.class, BatteryControllerHelperImpl.INSTANCE.getInstance());
        addComponent(NetworkSpeedMonitorController.class, new NetworkSpeedMonitorController(this.mContext));
        addComponent(MobileSignalControllerEx.class, MobileSignalControllerEx.getInstance(this.mContext));
        addComponent(NetworkControllerImplEx.class, NetworkControllerImplEx.getInstance(this.mContext));
        addComponent(IQSFragmentHelper.class, QSFragmentHelperImpl.getInstance());
        addComponent(QuickStatusBarHeaderExt.class, QuickStatusBarHeaderExt.getInstance(this.mContext));
        addComponent(StatusBarHelper.class, StatusBarHelper.getInstance());
        addComponent(AodStateHelper.class, AodStateHelper.getInstance(this.mContext));
        addComponent(PageIndicatorExt.class, PageIndicatorExt.getInstance());
        addComponent(ColorQSFontHelper.class, ColorQSFontHelper.getInstance(this.mContext));
        addComponent(UserSwitcherControllerHelper.class, UserSwitcherControllerHelper.getInstance(this.mContext));
        addComponent(MobileSignalExpController.class, MobileSignalExpController.getInstance(this.mContext));
        addComponent(ColorQSCarrierTextControllerEx.class, ColorQSCarrierTextControllerEx.getInstance(this.mContext));
        addComponent(NavigationBarViewControllerEx.class, NavigationBarViewControllerEx.getInstance(this.mContext));
        addComponent(CirCleBatteryController.class, CirCleBatteryController.getInstance(this.mContext));
        addComponent(ScreenSizeHelper.class, ScreenSizeHelper.getInstance(this.mContext));
        addComponent(WifiSignalControllerEx.class, WifiSignalControllerEx.INSTANCE.getInstance(this.mContext));
        addComponent(QSTileFilterHelper.class, QSTileFilterHelper.getInstance());
        if (CustomizeFeatureOption.isSupportJapanFelica()) {
            addComponent(ColorNfcTileFelicaEx.class, ColorNfcTileFelicaEx.getInstance(this.mContext));
        }
        if (CustomizeFeatureOption.isAirplanemodeConfirm()) {
            addComponent(ColorAirplaneModeTileEx.class, ColorAirplaneModeTileEx.getInstance(this.mContext));
        }
        addComponent(ScreenDecorationsHelper.class, ScreenDecorationsHelper.getInstance());
    }

    private void loadFeatureOption(Context context) {
        FeatureOption.loadFeatureOption(context);
        ColorOSFeatureOption.loadFeatureOption(context);
        CustomizeFeatureOption.loadFeatureOption(context);
        KeyguardFeatureOption.loadFeatureOption(context);
        StatusBarFeatureOption.loadFeatureOption(context);
        NavBarFeatureOption.loadFeatureOption(context);
        EdgePanelFeatureOption.loadFeatureOption(context);
        AodFeatureOptions.loadFeatureOption(context);
        BlackScreenFeatureOption.loadFeatureOption(context);
        Util.loadUtilOption();
        RealmeFeatureOption.loadFeatureOption(context);
    }
}
