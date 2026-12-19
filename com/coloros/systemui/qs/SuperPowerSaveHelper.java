package com.coloros.systemui.qs;

import android.content.Context;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.qs.QSFragment;
import com.android.systemui.qs.QSTileHost;
import com.android.systemui.statusbar.phone.StatusBar;
import com.android.systemui.tuner.TunerService;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.observer.IObserverListener;
import com.coloros.systemui.common.observer.SuperPowerSaveSettingsObserver;
import com.coloros.systemui.common.statusbar.feature.StatusBarFeatureOption;
import com.coloros.systemui.qs.helper.QSFragmentHelperImpl;

/* JADX INFO: loaded from: classes2.dex */
public class SuperPowerSaveHelper {
    private static final String TAG = "SuperPowerSaveHelper";
    private QSTileHost mQSTileHost;

    public static SuperPowerSaveHelper getInstance() {
        return Holder.INSTANCE;
    }

    private SuperPowerSaveHelper() {
        if (StatusBarFeatureOption.isSuperPowerModeSupport()) {
            SuperPowerSaveSettingsObserver.getInstance().addListener(new IObserverListener() { // from class: com.coloros.systemui.qs.-$$Lambda$SuperPowerSaveHelper$3tT4K8rlghBYsVy5ryupDBc41So
                @Override // com.coloros.systemui.common.observer.IObserverListener
                public final void onChange(boolean z) {
                    this.f$0.lambda$new$0$SuperPowerSaveHelper(z);
                }
            });
        }
    }

    public /* synthetic */ void lambda$new$0$SuperPowerSaveHelper(boolean z) {
        QSTileHost qSTileHost = this.mQSTileHost;
        if (qSTileHost == null || qSTileHost.getContext() == null) {
            return;
        }
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "super power model change:" + isSuperPowerSaveModel());
        updateQsExpansionEnabled(this.mQSTileHost.getContext());
        refreshTile();
    }

    public void setQSTileHost(QSTileHost qSTileHost) {
        this.mQSTileHost = qSTileHost;
    }

    private void refreshTile() {
        QSFragment qsFragment = QSFragmentHelperImpl.getInstance().getQsFragment();
        if (qsFragment == null) {
            return;
        }
        if (qsFragment.getFooter() instanceof ColorQSFooterImpl) {
            ((ColorQSFooterImpl) qsFragment.getFooter()).updateEverything();
        }
        if (QSFragmentHelperImpl.getInstance().getQSBottom() != null) {
            QSFragmentHelperImpl.getInstance().getQSBottom().updateResources();
        }
        if (isSuperPowerSaveModel()) {
            QSTileHost qSTileHost = this.mQSTileHost;
            qSTileHost.onTuningChanged(QSTileHost.TILES_SETTING, qSTileHost.getContext().getString(R.string.quick_settings_tiles_super_power_save_model));
        } else {
            TunerService tunerService = (TunerService) Dependency.get(TunerService.class);
            if (tunerService != null) {
                this.mQSTileHost.onTuningChanged(QSTileHost.TILES_SETTING, tunerService.getValue(QSTileHost.TILES_SETTING));
            }
        }
    }

    public boolean isSuperPowerSaveModel() {
        return StatusBarFeatureOption.isSuperPowerModeSupport() && SuperPowerSaveSettingsObserver.getInstance().isSuperPowerSaveState();
    }

    private void updateQsExpansionEnabled(Context context) {
        StatusBar statusBar = (StatusBar) SysUiServiceProvider.getComponent(context, StatusBar.class);
        if (statusBar != null) {
            statusBar.updateQsExpansionEnabled();
        }
    }

    private static class Holder {
        private static SuperPowerSaveHelper INSTANCE = new SuperPowerSaveHelper();

        private Holder() {
        }
    }
}
