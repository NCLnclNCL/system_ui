package com.android.systemui.qs.customize;

import android.app.ActivityManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.ArraySet;
import android.util.Log;
import android.widget.Button;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSTileHost;
import com.android.systemui.qs.external.CustomTile;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.android.systemui.util.leak.GarbageMonitor;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialWallpaperInfo;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class TileQueryHelper {
    protected static final String TAG = "TileQueryHelper";
    protected final Context mContext;
    private boolean mFinished;
    private final TileStateListener mListener;
    private final ArrayList<TileInfo> mTiles = new ArrayList<>();
    private final ArraySet<String> mSpecs = new ArraySet<>();
    protected final Handler mBgHandler = new Handler((Looper) Dependency.get(Dependency.BG_LOOPER));
    private final Handler mMainHandler = (Handler) Dependency.get(Dependency.MAIN_HANDLER);

    public static class TileInfo {
        public boolean isSystem;
        public String spec;
        public QSTile.State state;
    }

    public interface TileStateListener {
        void onTilesChanged(List<TileInfo> list);
    }

    public TileQueryHelper(Context context, TileStateListener tileStateListener) {
        this.mContext = context;
        this.mListener = tileStateListener;
    }

    public void queryTiles(QSTileHost qSTileHost) {
        this.mTiles.clear();
        this.mSpecs.clear();
        this.mFinished = false;
        addCurrentAndStockTiles(qSTileHost);
        addPackageTiles(qSTileHost);
    }

    public boolean isFinished() {
        return this.mFinished;
    }

    protected void addCurrentAndStockTiles(QSTileHost qSTileHost) {
        String string = this.mContext.getString(R.string.quick_settings_tiles_stock);
        String string2 = Settings.Secure.getString(this.mContext.getContentResolver(), QSTileHost.TILES_SETTING);
        ArrayList<String> arrayList = new ArrayList();
        if (string2 != null) {
            arrayList.addAll(Arrays.asList(string2.split(NavigationBarInflaterView.BUTTON_SEPARATOR)));
        } else {
            string2 = "";
        }
        for (String str : string.split(NavigationBarInflaterView.BUTTON_SEPARATOR)) {
            if (!string2.contains(str)) {
                arrayList.add(str);
            }
        }
        if (!ColorOSFeatureOption.isColorOSQuickSettings() && Build.IS_DEBUGGABLE && !string2.contains(GarbageMonitor.MemoryTile.TILE_SPEC)) {
            arrayList.add(GarbageMonitor.MemoryTile.TILE_SPEC);
        }
        final ArrayList arrayList2 = new ArrayList();
        for (String str2 : arrayList) {
            QSTile qSTileCreateTile = qSTileHost.createTile(str2);
            if (qSTileCreateTile != null) {
                if (!qSTileCreateTile.isAvailable()) {
                    qSTileCreateTile.destroy();
                } else {
                    if (!ColorOSFeatureOption.isColorOSQuickSettings()) {
                        qSTileCreateTile.setListening(this, true);
                        qSTileCreateTile.refreshState();
                        qSTileCreateTile.setListening(this, false);
                    }
                    qSTileCreateTile.setTileSpec(str2);
                    arrayList2.add(qSTileCreateTile);
                }
            }
        }
        this.mBgHandler.post(new Runnable() { // from class: com.android.systemui.qs.customize.-$$Lambda$TileQueryHelper$sMzDfkcNEMwHLLe95kLdEn4WPkc
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$addCurrentAndStockTiles$0$TileQueryHelper(arrayList2);
            }
        });
    }

    public /* synthetic */ void lambda$addCurrentAndStockTiles$0$TileQueryHelper(ArrayList arrayList) {
        Iterator it = arrayList.iterator();
        while (it.hasNext()) {
            QSTile qSTile = (QSTile) it.next();
            QSTile.State stateCopy = qSTile.getState().copy();
            if (qSTile instanceof CustomTile) {
                ComponentName componentNameUnflattenFromString = ComponentName.unflattenFromString(qSTile.getTileSpec().substring(7, qSTile.getTileSpec().length() - 1));
                try {
                    PackageManager packageManager = this.mContext.getPackageManager();
                    ServiceInfo serviceInfo = packageManager.getServiceInfo(componentNameUnflattenFromString, 0);
                    LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "Can't find component " + componentNameUnflattenFromString);
                    stateCopy.label = serviceInfo.loadLabel(packageManager);
                } catch (Exception unused) {
                    Log.w(TAG, "Can't find component " + componentNameUnflattenFromString);
                }
                stateCopy.iconSupplier = qSTile.getTileIconSupplier();
            } else {
                stateCopy.icon = qSTile.getDefaultIcon();
                stateCopy.label = qSTile.getTileLabel();
            }
            stateCopy.state = 1;
            qSTile.destroy();
            addTile(qSTile.getTileSpec(), null, stateCopy, true);
        }
        notifyTilesChanged(false);
    }

    protected void addPackageTiles(final QSTileHost qSTileHost) {
        this.mBgHandler.post(new Runnable() { // from class: com.android.systemui.qs.customize.-$$Lambda$TileQueryHelper$-7aqDrq4N73id-i9gI_WE72bklw
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$addPackageTiles$1$TileQueryHelper(qSTileHost);
            }
        });
    }

    public /* synthetic */ void lambda$addPackageTiles$1$TileQueryHelper(QSTileHost qSTileHost) {
        Collection<QSTile> tiles = qSTileHost.getTiles();
        PackageManager packageManager = this.mContext.getPackageManager();
        List<ResolveInfo> listQueryIntentServicesAsUser = packageManager.queryIntentServicesAsUser(new Intent("android.service.quicksettings.action.QS_TILE"), 0, ActivityManager.getCurrentUser());
        String string = this.mContext.getString(R.string.quick_settings_tiles_stock);
        for (ResolveInfo resolveInfo : listQueryIntentServicesAsUser) {
            ComponentName componentName = new ComponentName(resolveInfo.serviceInfo.packageName, resolveInfo.serviceInfo.name);
            if (!string.contains(componentName.flattenToString())) {
                CharSequence charSequenceLoadLabel = resolveInfo.serviceInfo.applicationInfo.loadLabel(packageManager);
                String spec = CustomTile.toSpec(componentName);
                QSTile.State state = getState(tiles, spec);
                if (state != null) {
                    addTile(spec, charSequenceLoadLabel, state, false);
                } else if (resolveInfo.serviceInfo.icon != 0 || resolveInfo.serviceInfo.applicationInfo.icon != 0) {
                    Drawable drawableLoadIcon = resolveInfo.serviceInfo.loadIcon(packageManager);
                    if ("android.permission.BIND_QUICK_SETTINGS_TILE".equals(resolveInfo.serviceInfo.permission) && drawableLoadIcon != null) {
                        drawableLoadIcon.mutate();
                        drawableLoadIcon.setTint(this.mContext.getColor(android.R.color.white));
                        CharSequence charSequenceLoadLabel2 = resolveInfo.serviceInfo.loadLabel(packageManager);
                        createStateAndAddTile(spec, drawableLoadIcon, charSequenceLoadLabel2 != null ? charSequenceLoadLabel2.toString() : PictorialWallpaperInfo.NULL, charSequenceLoadLabel);
                    }
                }
            }
        }
        notifyTilesChanged(true);
    }

    protected void notifyTilesChanged(final boolean z) {
        final ArrayList arrayList = new ArrayList(this.mTiles);
        this.mMainHandler.post(new Runnable() { // from class: com.android.systemui.qs.customize.-$$Lambda$TileQueryHelper$td1yVFso44MefBPUi6jpDHx3Yoc
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$notifyTilesChanged$2$TileQueryHelper(arrayList, z);
            }
        });
    }

    public /* synthetic */ void lambda$notifyTilesChanged$2$TileQueryHelper(ArrayList arrayList, boolean z) {
        this.mListener.onTilesChanged(arrayList);
        this.mFinished = z;
    }

    protected QSTile.State getState(Collection<QSTile> collection, String str) {
        for (QSTile qSTile : collection) {
            if (str.equals(qSTile.getTileSpec())) {
                return qSTile.getState().copy();
            }
        }
        return null;
    }

    protected void addTile(String str, CharSequence charSequence, QSTile.State state, boolean z) {
        if (this.mSpecs.contains(str)) {
            return;
        }
        TileInfo tileInfo = new TileInfo();
        tileInfo.state = state;
        tileInfo.state.dualTarget = false;
        tileInfo.state.expandedAccessibilityClassName = Button.class.getName();
        tileInfo.spec = str;
        QSTile.State state2 = tileInfo.state;
        if (z || TextUtils.equals(state.label, charSequence)) {
            charSequence = null;
        }
        state2.secondaryLabel = charSequence;
        tileInfo.isSystem = z;
        this.mTiles.add(tileInfo);
        this.mSpecs.add(str);
    }

    protected void createStateAndAddTile(String str, Drawable drawable, CharSequence charSequence, CharSequence charSequence2) {
        QSTile.State state = new QSTile.State();
        state.state = 1;
        state.label = charSequence;
        state.contentDescription = charSequence;
        state.icon = new QSTileImpl.DrawableIcon(drawable);
        addTile(str, charSequence2, state, false);
    }
}
