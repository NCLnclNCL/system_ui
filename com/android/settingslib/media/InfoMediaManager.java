package com.android.settingslib.media;

import android.app.Notification;
import android.content.Context;
import android.util.Log;
import androidx.mediarouter.media.MediaRouteSelector;
import androidx.mediarouter.media.MediaRouter;
import com.android.internal.annotations.VisibleForTesting;

/* JADX INFO: loaded from: classes.dex */
public class InfoMediaManager extends MediaManager {
    private static final String TAG = "InfoMediaManager";

    @VisibleForTesting
    MediaRouter mMediaRouter;

    @VisibleForTesting
    final MediaRouterCallback mMediaRouterCallback;
    private String mPackageName;

    @VisibleForTesting
    MediaRouteSelector mSelector;

    @VisibleForTesting
    String getControlCategoryByPackageName(String str) {
        return "com.google.android.gms.cast.CATEGORY_CAST/4F8B3483";
    }

    InfoMediaManager(Context context, String str, Notification notification) {
        super(context, notification);
        this.mMediaRouterCallback = new MediaRouterCallback();
        this.mMediaRouter = MediaRouter.getInstance(context);
        this.mPackageName = str;
        this.mSelector = new MediaRouteSelector.Builder().addControlCategory(getControlCategoryByPackageName(this.mPackageName)).build();
    }

    @Override // com.android.settingslib.media.MediaManager
    public void startScan() {
        this.mMediaDevices.clear();
        this.mMediaRouter.addCallback(this.mSelector, this.mMediaRouterCallback, 4);
    }

    @Override // com.android.settingslib.media.MediaManager
    public void stopScan() {
        this.mMediaRouter.removeCallback(this.mMediaRouterCallback);
    }

    class MediaRouterCallback extends MediaRouter.Callback {
        MediaRouterCallback() {
        }

        @Override // androidx.mediarouter.media.MediaRouter.Callback
        public void onRouteAdded(MediaRouter mediaRouter, MediaRouter.RouteInfo routeInfo) {
            if (InfoMediaManager.this.findMediaDevice(MediaDeviceUtils.getId(routeInfo)) == null) {
                InfoMediaDevice infoMediaDevice = new InfoMediaDevice(InfoMediaManager.this.mContext, routeInfo);
                Log.d(InfoMediaManager.TAG, "onRouteAdded() route : " + routeInfo.getName());
                InfoMediaManager.this.mMediaDevices.add(infoMediaDevice);
                InfoMediaManager.this.dispatchDeviceAdded(infoMediaDevice);
            }
        }

        @Override // androidx.mediarouter.media.MediaRouter.Callback
        public void onRouteRemoved(MediaRouter mediaRouter, MediaRouter.RouteInfo routeInfo) {
            MediaDevice mediaDeviceFindMediaDevice = InfoMediaManager.this.findMediaDevice(MediaDeviceUtils.getId(routeInfo));
            if (mediaDeviceFindMediaDevice != null) {
                Log.d(InfoMediaManager.TAG, "onRouteRemoved() route : " + routeInfo.getName());
                InfoMediaManager.this.mMediaDevices.remove(mediaDeviceFindMediaDevice);
                InfoMediaManager.this.dispatchDeviceRemoved(mediaDeviceFindMediaDevice);
            }
        }
    }
}
