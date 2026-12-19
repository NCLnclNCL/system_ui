package com.android.systemui.qs.tileimpl;

import com.android.systemui.qs.tiles.ColorInversionTile;
import com.android.systemui.qs.tiles.DataSaverTile;
import com.android.systemui.qs.tiles.NightDisplayTile;
import com.android.systemui.qs.tiles.UiModeNightTile;
import com.android.systemui.qs.tiles.UserTile;
import com.android.systemui.util.leak.GarbageMonitor;
import com.coloros.systemui.qs.tiles.AlexaTile;
import com.coloros.systemui.qs.tiles.AliPayTile;
import com.coloros.systemui.qs.tiles.AliScanTile;
import com.coloros.systemui.qs.tiles.CalculatorTile;
import com.coloros.systemui.qs.tiles.CameraTile;
import com.coloros.systemui.qs.tiles.ChildrenModeTile;
import com.coloros.systemui.qs.tiles.CleanTile;
import com.coloros.systemui.qs.tiles.ClockTile;
import com.coloros.systemui.qs.tiles.ColorAirplaneModeTile;
import com.coloros.systemui.qs.tiles.ColorBatterySaverTile;
import com.coloros.systemui.qs.tiles.ColorBluetoothTile;
import com.coloros.systemui.qs.tiles.ColorCastTile;
import com.coloros.systemui.qs.tiles.ColorCellularTile;
import com.coloros.systemui.qs.tiles.ColorDndTile;
import com.coloros.systemui.qs.tiles.ColorFlashlightTile;
import com.coloros.systemui.qs.tiles.ColorHotspotTile;
import com.coloros.systemui.qs.tiles.ColorLocationTile;
import com.coloros.systemui.qs.tiles.ColorNfcTile;
import com.coloros.systemui.qs.tiles.ColorRotationLockTile;
import com.coloros.systemui.qs.tiles.ColorWifiTile;
import com.coloros.systemui.qs.tiles.ColorWorkModeTile;
import com.coloros.systemui.qs.tiles.GoogleNowTile;
import com.coloros.systemui.qs.tiles.LockTile;
import com.coloros.systemui.qs.tiles.NoDisturbTile;
import com.coloros.systemui.qs.tiles.RealmeOtgTile;
import com.coloros.systemui.qs.tiles.RealmeRingerModeTile;
import com.coloros.systemui.qs.tiles.RingerModeTile;
import com.coloros.systemui.qs.tiles.SmallScreenTile;
import com.coloros.systemui.qs.tiles.SuperPowerSaveModeTile;
import com.coloros.systemui.qs.tiles.WechatPayTile;
import com.coloros.systemui.qs.tiles.WechatScanTile;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class QSFactoryImpl_Factory implements Factory<QSFactoryImpl> {
    private final Provider<ColorAirplaneModeTile> airplaneModeTileProvider;
    private final Provider<AlexaTile> alexaTileProvider;
    private final Provider<AliPayTile> aliPayTileProvider;
    private final Provider<AliScanTile> aliScanTileProvider;
    private final Provider<ColorBatterySaverTile> batterySaverTileProvider;
    private final Provider<ColorBluetoothTile> bluetoothTileProvider;
    private final Provider<CalculatorTile> calculatorTileProvider;
    private final Provider<CameraTile> cameraTileProvider;
    private final Provider<ColorCastTile> castTileProvider;
    private final Provider<ColorCellularTile> cellularTileProvider;
    private final Provider<ChildrenModeTile> childrenModeTileProvider;
    private final Provider<CleanTile> cleanTileProvider;
    private final Provider<ClockTile> clockTileProvider;
    private final Provider<ColorInversionTile> colorInversionTileProvider;
    private final Provider<DataSaverTile> dataSaverTileProvider;
    private final Provider<ColorDndTile> dndTileProvider;
    private final Provider<ColorFlashlightTile> flashlightTileProvider;
    private final Provider<GoogleNowTile> googleNowTileProvider;
    private final Provider<ColorHotspotTile> hotspotTileProvider;
    private final Provider<ColorLocationTile> locationTileProvider;
    private final Provider<LockTile> lockTileProvider;
    private final Provider<GarbageMonitor.MemoryTile> memoryTileProvider;
    private final Provider<ColorNfcTile> nfcTileProvider;
    private final Provider<NightDisplayTile> nightDisplayTileProvider;
    private final Provider<NoDisturbTile> noDisturbTileProvider;
    private final Provider<RealmeOtgTile> realmeOtgTileProvider;
    private final Provider<RealmeRingerModeTile> realmeRingerModeTileProvider;
    private final Provider<RingerModeTile> ringerModeTileProvider;
    private final Provider<ColorRotationLockTile> rotationLockTileProvider;
    private final Provider<SmallScreenTile> smallScreenTileProvider;
    private final Provider<SuperPowerSaveModeTile> superPowerSaveModeTileProvider;
    private final Provider<UiModeNightTile> uiModeNightTileProvider;
    private final Provider<UserTile> userTileProvider;
    private final Provider<WechatPayTile> wechatPayTileProvider;
    private final Provider<WechatScanTile> wechatScanTileProvider;
    private final Provider<ColorWifiTile> wifiTileProvider;
    private final Provider<ColorWorkModeTile> workModeTileProvider;

    public QSFactoryImpl_Factory(Provider<ColorWifiTile> provider, Provider<ColorBluetoothTile> provider2, Provider<ColorCellularTile> provider3, Provider<ColorDndTile> provider4, Provider<ColorInversionTile> provider5, Provider<ColorAirplaneModeTile> provider6, Provider<ColorWorkModeTile> provider7, Provider<ColorRotationLockTile> provider8, Provider<ColorFlashlightTile> provider9, Provider<ColorLocationTile> provider10, Provider<ColorCastTile> provider11, Provider<ColorHotspotTile> provider12, Provider<UserTile> provider13, Provider<ColorBatterySaverTile> provider14, Provider<DataSaverTile> provider15, Provider<NightDisplayTile> provider16, Provider<ColorNfcTile> provider17, Provider<GarbageMonitor.MemoryTile> provider18, Provider<ClockTile> provider19, Provider<CameraTile> provider20, Provider<LockTile> provider21, Provider<AliPayTile> provider22, Provider<AliScanTile> provider23, Provider<WechatPayTile> provider24, Provider<WechatScanTile> provider25, Provider<CleanTile> provider26, Provider<SmallScreenTile> provider27, Provider<ChildrenModeTile> provider28, Provider<CalculatorTile> provider29, Provider<RingerModeTile> provider30, Provider<GoogleNowTile> provider31, Provider<NoDisturbTile> provider32, Provider<SuperPowerSaveModeTile> provider33, Provider<RealmeRingerModeTile> provider34, Provider<AlexaTile> provider35, Provider<RealmeOtgTile> provider36, Provider<UiModeNightTile> provider37) {
        this.wifiTileProvider = provider;
        this.bluetoothTileProvider = provider2;
        this.cellularTileProvider = provider3;
        this.dndTileProvider = provider4;
        this.colorInversionTileProvider = provider5;
        this.airplaneModeTileProvider = provider6;
        this.workModeTileProvider = provider7;
        this.rotationLockTileProvider = provider8;
        this.flashlightTileProvider = provider9;
        this.locationTileProvider = provider10;
        this.castTileProvider = provider11;
        this.hotspotTileProvider = provider12;
        this.userTileProvider = provider13;
        this.batterySaverTileProvider = provider14;
        this.dataSaverTileProvider = provider15;
        this.nightDisplayTileProvider = provider16;
        this.nfcTileProvider = provider17;
        this.memoryTileProvider = provider18;
        this.clockTileProvider = provider19;
        this.cameraTileProvider = provider20;
        this.lockTileProvider = provider21;
        this.aliPayTileProvider = provider22;
        this.aliScanTileProvider = provider23;
        this.wechatPayTileProvider = provider24;
        this.wechatScanTileProvider = provider25;
        this.cleanTileProvider = provider26;
        this.smallScreenTileProvider = provider27;
        this.childrenModeTileProvider = provider28;
        this.calculatorTileProvider = provider29;
        this.ringerModeTileProvider = provider30;
        this.googleNowTileProvider = provider31;
        this.noDisturbTileProvider = provider32;
        this.superPowerSaveModeTileProvider = provider33;
        this.realmeRingerModeTileProvider = provider34;
        this.alexaTileProvider = provider35;
        this.realmeOtgTileProvider = provider36;
        this.uiModeNightTileProvider = provider37;
    }

    @Override // javax.inject.Provider
    public QSFactoryImpl get() {
        return new QSFactoryImpl(this.wifiTileProvider, this.bluetoothTileProvider, this.cellularTileProvider, this.dndTileProvider, this.colorInversionTileProvider, this.airplaneModeTileProvider, this.workModeTileProvider, this.rotationLockTileProvider, this.flashlightTileProvider, this.locationTileProvider, this.castTileProvider, this.hotspotTileProvider, this.userTileProvider, this.batterySaverTileProvider, this.dataSaverTileProvider, this.nightDisplayTileProvider, this.nfcTileProvider, this.memoryTileProvider, this.clockTileProvider, this.cameraTileProvider, this.lockTileProvider, this.aliPayTileProvider, this.aliScanTileProvider, this.wechatPayTileProvider, this.wechatScanTileProvider, this.cleanTileProvider, this.smallScreenTileProvider, this.childrenModeTileProvider, this.calculatorTileProvider, this.ringerModeTileProvider, this.googleNowTileProvider, this.noDisturbTileProvider, this.superPowerSaveModeTileProvider, this.realmeRingerModeTileProvider, this.alexaTileProvider, this.realmeOtgTileProvider, this.uiModeNightTileProvider);
    }

    public static QSFactoryImpl_Factory create(Provider<ColorWifiTile> provider, Provider<ColorBluetoothTile> provider2, Provider<ColorCellularTile> provider3, Provider<ColorDndTile> provider4, Provider<ColorInversionTile> provider5, Provider<ColorAirplaneModeTile> provider6, Provider<ColorWorkModeTile> provider7, Provider<ColorRotationLockTile> provider8, Provider<ColorFlashlightTile> provider9, Provider<ColorLocationTile> provider10, Provider<ColorCastTile> provider11, Provider<ColorHotspotTile> provider12, Provider<UserTile> provider13, Provider<ColorBatterySaverTile> provider14, Provider<DataSaverTile> provider15, Provider<NightDisplayTile> provider16, Provider<ColorNfcTile> provider17, Provider<GarbageMonitor.MemoryTile> provider18, Provider<ClockTile> provider19, Provider<CameraTile> provider20, Provider<LockTile> provider21, Provider<AliPayTile> provider22, Provider<AliScanTile> provider23, Provider<WechatPayTile> provider24, Provider<WechatScanTile> provider25, Provider<CleanTile> provider26, Provider<SmallScreenTile> provider27, Provider<ChildrenModeTile> provider28, Provider<CalculatorTile> provider29, Provider<RingerModeTile> provider30, Provider<GoogleNowTile> provider31, Provider<NoDisturbTile> provider32, Provider<SuperPowerSaveModeTile> provider33, Provider<RealmeRingerModeTile> provider34, Provider<AlexaTile> provider35, Provider<RealmeOtgTile> provider36, Provider<UiModeNightTile> provider37) {
        return new QSFactoryImpl_Factory(provider, provider2, provider3, provider4, provider5, provider6, provider7, provider8, provider9, provider10, provider11, provider12, provider13, provider14, provider15, provider16, provider17, provider18, provider19, provider20, provider21, provider22, provider23, provider24, provider25, provider26, provider27, provider28, provider29, provider30, provider31, provider32, provider33, provider34, provider35, provider36, provider37);
    }
}
