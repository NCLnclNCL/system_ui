package com.android.systemui.qs.tileimpl;

import android.os.Build;
import android.util.Log;
import android.view.ContextThemeWrapper;
import com.android.systemui.R;
import com.android.systemui.plugins.qs.QSFactory;
import com.android.systemui.plugins.qs.QSIconView;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSTileHost;
import com.android.systemui.qs.external.CustomTile;
import com.android.systemui.qs.tiles.ColorInversionTile;
import com.android.systemui.qs.tiles.DataSaverTile;
import com.android.systemui.qs.tiles.IntentTile;
import com.android.systemui.qs.tiles.NightDisplayTile;
import com.android.systemui.qs.tiles.UiModeNightTile;
import com.android.systemui.qs.tiles.UserTile;
import com.android.systemui.util.leak.GarbageMonitor;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.systemui.qs.external.ColorCustomTile;
import com.coloros.systemui.qs.qstileimpl.ColorQSTileView;
import com.coloros.systemui.qs.tiles.AlexaTile;
import com.coloros.systemui.qs.tiles.AliPayTile;
import com.coloros.systemui.qs.tiles.AliScanTile;
import com.coloros.systemui.qs.tiles.BlackScreenTile;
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
import com.coloros.systemui.qs.tiles.EnvelopeTile;
import com.coloros.systemui.qs.tiles.GoogleNowTile;
import com.coloros.systemui.qs.tiles.LockTile;
import com.coloros.systemui.qs.tiles.NoDisturbTile;
import com.coloros.systemui.qs.tiles.RealmeOtgTile;
import com.coloros.systemui.qs.tiles.RealmeRingerModeTile;
import com.coloros.systemui.qs.tiles.RingerModeTile;
import com.coloros.systemui.qs.tiles.SmallScreenTile;
import com.coloros.systemui.qs.tiles.SuperPowerSaveModeTile;
import com.coloros.systemui.qs.tiles.SwitchCellularDataTile;
import com.coloros.systemui.qs.tiles.WechatPayTile;
import com.coloros.systemui.qs.tiles.WechatScanTile;
import javax.inject.Inject;
import javax.inject.Provider;
import javax.inject.Singleton;

/* JADX INFO: loaded from: classes2.dex */
@Singleton
public class QSFactoryImpl implements QSFactory {
    private static final String CTS_TILE = "custom(android.app.stubs/.TestTileService)";
    private static final String TAG = "QSFactory";
    private final Provider<ColorAirplaneModeTile> mAirplaneModeTileProvider;
    private final Provider<AlexaTile> mAlexaTileProvider;
    private final Provider<AliPayTile> mAliPayTileProvider;
    private final Provider<AliScanTile> mAliScanTileProvider;
    private final Provider<ColorBatterySaverTile> mBatterySaverTileProvider;
    private final Provider<ColorBluetoothTile> mBluetoothTileProvider;
    private final Provider<CalculatorTile> mCalculatorTileProvider;
    private final Provider<CameraTile> mCameraTileProvider;
    private final Provider<ColorCastTile> mCastTileProvider;
    private final Provider<ColorCellularTile> mCellularTileProvider;
    private final Provider<ChildrenModeTile> mChildrenModeTileProvider;
    private final Provider<CleanTile> mCleanTileProvider;
    private final Provider<ClockTile> mClockTileProvider;
    private final Provider<ColorInversionTile> mColorInversionTileProvider;
    private final Provider<DataSaverTile> mDataSaverTileProvider;
    private final Provider<ColorDndTile> mDndTileProvider;
    private final Provider<ColorFlashlightTile> mFlashlightTileProvider;
    private final Provider<GoogleNowTile> mGoogleNowTileProvider;
    private QSTileHost mHost;
    private final Provider<ColorHotspotTile> mHotspotTileProvider;
    private final Provider<ColorLocationTile> mLocationTileProvider;
    private final Provider<LockTile> mLockTileProvider;
    private final Provider<GarbageMonitor.MemoryTile> mMemoryTileProvider;
    private final Provider<ColorNfcTile> mNfcTileProvider;
    private final Provider<NightDisplayTile> mNightDisplayTileProvider;
    private final Provider<NoDisturbTile> mNodisturbTileProvider;
    private final Provider<RealmeOtgTile> mRealmeOtgTileProvider;
    private final Provider<RealmeRingerModeTile> mRealmeRingerModeTileProvider;
    private final Provider<RingerModeTile> mRingerModeTileProvider;
    private final Provider<ColorRotationLockTile> mRotationLockTileProvider;
    private final Provider<SmallScreenTile> mSmallScreenTileProvider;
    private final Provider<SuperPowerSaveModeTile> mSuperPowerSaveModeTileProvider;
    private final Provider<UiModeNightTile> mUiModeNightTileProvider;
    private final Provider<UserTile> mUserTileProvider;
    private final Provider<WechatPayTile> mWechatPayTileProvider;
    private final Provider<WechatScanTile> mWechatScanTileProvider;
    private final Provider<ColorWifiTile> mWifiTileProvider;
    private final Provider<ColorWorkModeTile> mWorkModeTileProvider;

    @Inject
    public QSFactoryImpl(Provider<ColorWifiTile> provider, Provider<ColorBluetoothTile> provider2, Provider<ColorCellularTile> provider3, Provider<ColorDndTile> provider4, Provider<ColorInversionTile> provider5, Provider<ColorAirplaneModeTile> provider6, Provider<ColorWorkModeTile> provider7, Provider<ColorRotationLockTile> provider8, Provider<ColorFlashlightTile> provider9, Provider<ColorLocationTile> provider10, Provider<ColorCastTile> provider11, Provider<ColorHotspotTile> provider12, Provider<UserTile> provider13, Provider<ColorBatterySaverTile> provider14, Provider<DataSaverTile> provider15, Provider<NightDisplayTile> provider16, Provider<ColorNfcTile> provider17, Provider<GarbageMonitor.MemoryTile> provider18, Provider<ClockTile> provider19, Provider<CameraTile> provider20, Provider<LockTile> provider21, Provider<AliPayTile> provider22, Provider<AliScanTile> provider23, Provider<WechatPayTile> provider24, Provider<WechatScanTile> provider25, Provider<CleanTile> provider26, Provider<SmallScreenTile> provider27, Provider<ChildrenModeTile> provider28, Provider<CalculatorTile> provider29, Provider<RingerModeTile> provider30, Provider<GoogleNowTile> provider31, Provider<NoDisturbTile> provider32, Provider<SuperPowerSaveModeTile> provider33, Provider<RealmeRingerModeTile> provider34, Provider<AlexaTile> provider35, Provider<RealmeOtgTile> provider36, Provider<UiModeNightTile> provider37) {
        this.mWifiTileProvider = provider;
        this.mBluetoothTileProvider = provider2;
        this.mCellularTileProvider = provider3;
        this.mDndTileProvider = provider4;
        this.mColorInversionTileProvider = provider5;
        this.mAirplaneModeTileProvider = provider6;
        this.mWorkModeTileProvider = provider7;
        this.mRotationLockTileProvider = provider8;
        this.mFlashlightTileProvider = provider9;
        this.mLocationTileProvider = provider10;
        this.mCastTileProvider = provider11;
        this.mHotspotTileProvider = provider12;
        this.mUserTileProvider = provider13;
        this.mBatterySaverTileProvider = provider14;
        this.mDataSaverTileProvider = provider15;
        this.mNightDisplayTileProvider = provider16;
        this.mNfcTileProvider = provider17;
        this.mMemoryTileProvider = provider18;
        this.mUiModeNightTileProvider = provider37;
        this.mClockTileProvider = provider19;
        this.mCameraTileProvider = provider20;
        this.mLockTileProvider = provider21;
        this.mAliPayTileProvider = provider22;
        this.mAliScanTileProvider = provider23;
        this.mWechatPayTileProvider = provider24;
        this.mWechatScanTileProvider = provider25;
        this.mCleanTileProvider = provider26;
        this.mSmallScreenTileProvider = provider27;
        this.mChildrenModeTileProvider = provider28;
        this.mCalculatorTileProvider = provider29;
        this.mRingerModeTileProvider = provider30;
        this.mGoogleNowTileProvider = provider31;
        this.mNodisturbTileProvider = provider32;
        this.mSuperPowerSaveModeTileProvider = provider33;
        this.mRealmeRingerModeTileProvider = provider34;
        this.mAlexaTileProvider = provider35;
        this.mRealmeOtgTileProvider = provider36;
    }

    public void setHost(QSTileHost qSTileHost) {
        this.mHost = qSTileHost;
    }

    @Override // com.android.systemui.plugins.qs.QSFactory
    public QSTile createTile(String str) {
        QSTileImpl qSTileImplCreateTileInternal = createTileInternal(str);
        if (qSTileImplCreateTileInternal != null && (!(qSTileImplCreateTileInternal instanceof CustomTile) || str.equals(CTS_TILE))) {
            Log.d(TAG, "createTile: " + str);
            qSTileImplCreateTileInternal.handleStale();
        }
        return qSTileImplCreateTileInternal;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:119:0x01cc  */
    private QSTileImpl createTileInternal(String str) {
        switch (str) {
            case "wifi":
                return this.mWifiTileProvider.get();
            case "bt":
                return this.mBluetoothTileProvider.get();
            case "cell":
                return this.mCellularTileProvider.get();
            case "dnd":
                return this.mDndTileProvider.get();
            case "inversion":
                return this.mColorInversionTileProvider.get();
            case "airplane":
                return this.mAirplaneModeTileProvider.get();
            case "work":
                return this.mWorkModeTileProvider.get();
            case "rotation":
                return this.mRotationLockTileProvider.get();
            case "flashlight":
                return this.mFlashlightTileProvider.get();
            case "location":
                return this.mLocationTileProvider.get();
            case "cast":
                return this.mCastTileProvider.get();
            case "hotspot":
                return this.mHotspotTileProvider.get();
            case "user":
                return this.mUserTileProvider.get();
            case "battery":
                return this.mBatterySaverTileProvider.get();
            case "saver":
                return this.mDataSaverTileProvider.get();
            case "night":
                return this.mNightDisplayTileProvider.get();
            case "nfc":
                return this.mNfcTileProvider.get();
            case "dark":
                return this.mUiModeNightTileProvider.get();
            case "clock":
                return this.mClockTileProvider.get();
            case "camera":
                return this.mCameraTileProvider.get();
            case "lockscreen":
                return this.mLockTileProvider.get();
            case "alipay":
                return this.mAliPayTileProvider.get();
            case "aliscan":
                return this.mAliScanTileProvider.get();
            case "weixinpay":
                return this.mWechatPayTileProvider.get();
            case "weixinscan":
                return this.mWechatScanTileProvider.get();
            case "childrenmode":
                return this.mChildrenModeTileProvider.get();
            case "clear":
                return this.mCleanTileProvider.get();
            case "smallscreen":
                return this.mSmallScreenTileProvider.get();
            case "calculator":
                return this.mCalculatorTileProvider.get();
            case "googlenow":
                return this.mGoogleNowTileProvider.get();
            case "ringermode":
                return RealmeFeatureOption.isRealme() ? this.mRealmeRingerModeTileProvider.get() : this.mRingerModeTileProvider.get();
            case "nodisturb":
                return this.mNodisturbTileProvider.get();
            case "envelope":
                return new EnvelopeTile(this.mHost);
            case "blackscreen":
                return new BlackScreenTile(this.mHost);
            case "superpowersave":
                return this.mSuperPowerSaveModeTileProvider.get();
            case "switchdata":
                return new SwitchCellularDataTile(this.mHost);
            case "alexa":
                return this.mAlexaTileProvider.get();
            case "otg":
                return this.mRealmeOtgTileProvider.get();
            default:
                if (str.startsWith(IntentTile.PREFIX)) {
                    return IntentTile.create(this.mHost, str);
                }
                if (ColorOSFeatureOption.isColorOSQuickSettings()) {
                    if (str.startsWith(CustomTile.PREFIX)) {
                        return ColorCustomTile.create(this.mHost, str);
                    }
                } else if (str.startsWith(CustomTile.PREFIX)) {
                    return CustomTile.create(this.mHost, str);
                }
                if (ColorOSFeatureOption.isColorOSQuickSettings() && Build.IS_DEBUGGABLE && str.equals(GarbageMonitor.MemoryTile.TILE_SPEC)) {
                    return this.mMemoryTileProvider.get();
                }
                Log.w(TAG, "No stock tile spec: " + str);
                return null;
        }
    }

    @Override // com.android.systemui.plugins.qs.QSFactory
    public com.android.systemui.plugins.qs.QSTileView createTileView(QSTile qSTile, boolean z) {
        ContextThemeWrapper contextThemeWrapper = new ContextThemeWrapper(this.mHost.getContext(), R.style.qs_theme);
        QSIconView qSIconViewCreateTileView = qSTile.createTileView(contextThemeWrapper);
        if (z) {
            return new QSTileBaseView(contextThemeWrapper, qSIconViewCreateTileView, z);
        }
        return new ColorQSTileView(contextThemeWrapper, qSIconViewCreateTileView);
    }
}
