package androidx.core.location;

import android.location.LocationManager;
import android.os.Build;
import androidx.annotation.NonNull;
import com.android.systemui.DemoMode;

/* JADX INFO: loaded from: classes.dex */
public final class LocationManagerCompat {
    public static boolean isLocationEnabled(@NonNull LocationManager locationManager) {
        if (Build.VERSION.SDK_INT >= 28) {
            return locationManager.isLocationEnabled();
        }
        return locationManager.isProviderEnabled(DemoMode.COMMAND_NETWORK) || locationManager.isProviderEnabled("gps");
    }

    private LocationManagerCompat() {
    }
}
