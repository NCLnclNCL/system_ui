package com.coloros.systemui.qs.tiles;

import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.qs.QSHost;
import com.android.systemui.statusbar.policy.BluetoothController;
import dagger.internal.Factory;
import javax.inject.Provider;

/* JADX INFO: loaded from: classes2.dex */
public final class ColorBluetoothTile_Factory implements Factory<ColorBluetoothTile> {
    private final Provider<ActivityStarter> activityStarterProvider;
    private final Provider<BluetoothController> bluetoothControllerProvider;
    private final Provider<QSHost> hostProvider;

    public ColorBluetoothTile_Factory(Provider<QSHost> provider, Provider<BluetoothController> provider2, Provider<ActivityStarter> provider3) {
        this.hostProvider = provider;
        this.bluetoothControllerProvider = provider2;
        this.activityStarterProvider = provider3;
    }

    @Override // javax.inject.Provider
    public ColorBluetoothTile get() {
        return new ColorBluetoothTile(this.hostProvider.get(), this.bluetoothControllerProvider.get(), this.activityStarterProvider.get());
    }

    public static ColorBluetoothTile_Factory create(Provider<QSHost> provider, Provider<BluetoothController> provider2, Provider<ActivityStarter> provider3) {
        return new ColorBluetoothTile_Factory(provider, provider2, provider3);
    }
}
