package com.coloros.systemui.qs.customize;

import android.app.ActivityManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.OppoPackageManager;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.ArraySet;
import android.widget.Button;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.plugins.qs.QSTile;
import com.android.systemui.qs.QSTileHost;
import com.android.systemui.qs.customize.TileQueryHelper;
import com.android.systemui.qs.external.CustomTile;
import com.android.systemui.qs.tileimpl.QSTileImpl;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.CommonConst;
import com.coloros.systemui.common.util.StatusBarUtils;
import com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialWallpaperInfo;
import com.coloros.systemui.qs.AppQsTileBlackList;
import com.coloros.systemui.qs.helper.QSTileFilterHelper;
import com.coloros.systemui.qs.helper.QSTileHostHelper;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class ColorTileQueryHelper {
    protected static final String TAG = "TileQueryHelper";
    protected final Context mContext;
    private String mCurrentSettingSpecs;
    private String mDefaultTiles;
    private boolean mFinished;
    private final ColorTileStateListener mListener;
    private final ArrayList<ColorTileInfo> mAllTiles = new ArrayList<>();
    private final ArrayList<ColorTileInfo> mCurrentTiles = new ArrayList<>();
    private final ArrayList<ColorTileInfo> mStockTiles = new ArrayList<>();
    private final ArraySet<String> mCurrentSpecs = new ArraySet<>();
    private final ArraySet<String> mStockSpecs = new ArraySet<>();
    private final Handler mBgHandler = new Handler((Looper) Dependency.get(Dependency.BG_LOOPER));
    private final Handler mMainHandler = (Handler) Dependency.get(Dependency.MAIN_HANDLER);

    public static class ColorTileInfo extends TileQueryHelper.TileInfo {
        public boolean visible = true;
    }

    public interface ColorTileStateListener {
        void onCurrentTilesChanged(List<ColorTileInfo> list);

        void onStockTilesChanged(List<ColorTileInfo> list);
    }

    public ColorTileQueryHelper(Context context, ColorTileStateListener colorTileStateListener) {
        this.mContext = context;
        this.mListener = colorTileStateListener;
        this.mDefaultTiles = QSTileHostHelper.getDefaultTileString(this.mContext);
    }

    public void queryTiles(QSTileHost qSTileHost) {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "QueryTiles start");
        this.mCurrentTiles.clear();
        this.mStockTiles.clear();
        this.mStockSpecs.clear();
        this.mCurrentSpecs.clear();
        this.mFinished = false;
        this.mCurrentSettingSpecs = Settings.Secure.getStringForUser(this.mContext.getContentResolver(), QSTileHost.TILES_SETTING, ActivityManager.getCurrentUser());
        addCurrentTiles(qSTileHost);
        addStockAndPackageTiles(qSTileHost);
    }

    public Drawable handleIcon(Context context, ResolveInfo resolveInfo) {
        Icon iconCreateWithResource;
        Drawable drawableLoadDrawable;
        String str = resolveInfo.serviceInfo.packageName;
        if (resolveInfo.serviceInfo.icon != 0) {
            iconCreateWithResource = Icon.createWithResource(str, resolveInfo.serviceInfo.icon);
        } else {
            iconCreateWithResource = Icon.createWithResource(str, resolveInfo.serviceInfo.applicationInfo.icon);
        }
        try {
            drawableLoadDrawable = iconCreateWithResource.loadDrawable(context);
        } catch (Exception unused) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "failed to load drawable");
            drawableLoadDrawable = null;
        }
        if (drawableLoadDrawable == null) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "icon is null, info = " + resolveInfo.serviceInfo);
            return null;
        }
        Drawable drawable = context.getResources().getDrawable(R.drawable.status_bar_qs_custom_icon_bg, context.getTheme());
        int dimensionPixelSize = context.getResources().getDimensionPixelSize(R.dimen.qs_tile_icon_real_size);
        return StatusBarUtils.compoundBitmap(drawableLoadDrawable, drawable, dimensionPixelSize, dimensionPixelSize);
    }

    public void addCurrentTiles(QSTileHost qSTileHost) {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "addCurrentTiles start ");
        final ArrayList arrayList = new ArrayList(qSTileHost.getTiles());
        this.mBgHandler.post(new Runnable() { // from class: com.coloros.systemui.qs.customize.-$$Lambda$ColorTileQueryHelper$IQQE6_MMveSuVn_ADaDdadejMeI
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$addCurrentTiles$0$ColorTileQueryHelper(arrayList);
            }
        });
    }

    public /* synthetic */ void lambda$addCurrentTiles$0$ColorTileQueryHelper(ArrayList arrayList) {
        Iterator it = arrayList.iterator();
        while (it.hasNext()) {
            QSTile qSTile = (QSTile) it.next();
            QSTile.State stateCopy = qSTile.getState().copy();
            stateCopy.label = qSTile.getTileLabel();
            stateCopy.state = 1;
            if (qSTile instanceof CustomTile) {
                stateCopy.iconSupplier = qSTile.getTileIconSupplier();
            } else {
                stateCopy.icon = qSTile.getDefaultIcon();
            }
            addTile(qSTile.getTileSpec(), null, stateCopy, true, true);
        }
        notifyTilesChanged(true);
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "addCurrentTiles bg end ");
    }

    public void addStockAndPackageTiles(QSTileHost qSTileHost) {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "addStockAndPackageTiles start ");
        String stockTileString = QSTileHostHelper.getStockTileString(this.mContext);
        final String str = this.mCurrentSettingSpecs;
        if (str == null) {
            str = this.mDefaultTiles;
        }
        String[] strArrSplit = str.split(NavigationBarInflaterView.BUTTON_SEPARATOR);
        ArrayList arrayList = new ArrayList();
        for (String str2 : strArrSplit) {
            if (!str2.startsWith(CustomTile.PREFIX)) {
                arrayList.add(str2);
            }
        }
        ArrayList<String> arrayList2 = new ArrayList<>();
        for (String str3 : stockTileString.split(NavigationBarInflaterView.BUTTON_SEPARATOR)) {
            if (!arrayList.contains(str3)) {
                arrayList2.add(str3);
            }
        }
        addTileList(qSTileHost, arrayList2, false);
        this.mBgHandler.post(new Runnable() { // from class: com.coloros.systemui.qs.customize.-$$Lambda$ColorTileQueryHelper$HWwMvrrLHPV47erebrD4cLxU1X0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$addStockAndPackageTiles$1$ColorTileQueryHelper(str);
            }
        });
    }

    public /* synthetic */ void lambda$addStockAndPackageTiles$1$ColorTileQueryHelper(String str) {
        List<ResolveInfo> listQueryIntentServicesAsUser;
        int oppoFreezePackageState;
        Drawable drawableHandleIcon;
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "addStockAndPackageTiles bg start ");
        PackageManager packageManager = this.mContext.getPackageManager();
        OppoPackageManager oppoPackageManager = new OppoPackageManager(this.mContext);
        new ArrayList();
        if (FeatureOption.isDisableAppSupport()) {
            listQueryIntentServicesAsUser = packageManager.queryIntentServicesAsUser(new Intent("android.service.quicksettings.action.QS_TILE"), CommonConst.MATCH_OPPO_FREEZE_APP, ActivityManager.getCurrentUser());
        } else {
            listQueryIntentServicesAsUser = packageManager.queryIntentServicesAsUser(new Intent("android.service.quicksettings.action.QS_TILE"), 0, ActivityManager.getCurrentUser());
        }
        String stockTileString = QSTileHostHelper.getStockTileString(this.mContext);
        for (ResolveInfo resolveInfo : listQueryIntentServicesAsUser) {
            String str2 = resolveInfo.serviceInfo.packageName;
            if (FeatureOption.isDisableAppSupport()) {
                try {
                    oppoFreezePackageState = oppoPackageManager.getOppoFreezePackageState(str2, this.mContext.getUserId());
                } catch (RemoteException unused) {
                    LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "getOppoFreezePackageState RemoteException");
                    oppoFreezePackageState = 0;
                }
                if (oppoFreezePackageState == 2) {
                    LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "unfreeze Package:" + str2);
                    try {
                        oppoPackageManager.oppoUnFreezePackage(str2, this.mContext.getUserId(), 1, 0, this.mContext.getPackageName());
                    } catch (RemoteException unused2) {
                        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "oppoUnFreezePackage RemoteException");
                    }
                }
            }
            ComponentName componentName = new ComponentName(str2, resolveInfo.serviceInfo.name);
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "Query Spec ====" + CustomTile.toSpec(componentName));
            if (!stockTileString.contains(componentName.flattenToString())) {
                CharSequence charSequenceLoadLabel = resolveInfo.serviceInfo.applicationInfo.loadLabel(packageManager);
                String spec = CustomTile.toSpec(componentName);
                if (!str.contains(spec) && !AppQsTileBlackList.getAppQuickSettingsBlackList().contains(spec) && !QSTileFilterHelper.getInstance().filterRemoveSpecs(spec) && (resolveInfo.serviceInfo.icon != 0 || resolveInfo.serviceInfo.applicationInfo.icon != 0)) {
                    if ("android.permission.BIND_QUICK_SETTINGS_TILE".equals(resolveInfo.serviceInfo.permission) && (drawableHandleIcon = handleIcon(this.mContext, resolveInfo)) != null) {
                        drawableHandleIcon.setTint(this.mContext.getResources().getColor(R.color.status_bar_qs_tile_icon_color_inactive));
                        CharSequence charSequenceLoadLabel2 = resolveInfo.serviceInfo.loadLabel(packageManager);
                        createStateAndAddTile(spec, drawableHandleIcon, charSequenceLoadLabel2 != null ? charSequenceLoadLabel2.toString() : PictorialWallpaperInfo.NULL, charSequenceLoadLabel, resolveInfo.system);
                    }
                }
            }
        }
        notifyTilesChanged(false);
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "addStockAndPackageTiles bg end ");
    }

    private void addTileList(QSTileHost qSTileHost, ArrayList<String> arrayList, final boolean z) {
        QSTile qSTileCreateTile;
        final ArrayList arrayList2 = new ArrayList();
        for (String str : arrayList) {
            if (!AppQsTileBlackList.getAppQuickSettingsBlackList().contains(str) && (qSTileCreateTile = qSTileHost.createTile(str)) != null) {
                if (!qSTileCreateTile.isAvailable()) {
                    qSTileCreateTile.destroy();
                } else {
                    qSTileCreateTile.setTileSpec(str);
                    arrayList2.add(qSTileCreateTile);
                }
            }
        }
        if (arrayList2.isEmpty()) {
            return;
        }
        this.mBgHandler.post(new Runnable() { // from class: com.coloros.systemui.qs.customize.-$$Lambda$ColorTileQueryHelper$8pdUbR7NwZidsOLbNGQIylwQYPc
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$addTileList$2$ColorTileQueryHelper(arrayList2, z);
            }
        });
    }

    public /* synthetic */ void lambda$addTileList$2$ColorTileQueryHelper(ArrayList arrayList, boolean z) {
        Iterator it = arrayList.iterator();
        while (it.hasNext()) {
            QSTile qSTile = (QSTile) it.next();
            QSTile.State stateCopy = qSTile.getState().copy();
            stateCopy.label = qSTile.getTileLabel();
            stateCopy.state = 1;
            if (qSTile instanceof CustomTile) {
                stateCopy.iconSupplier = qSTile.getTileIconSupplier();
            } else {
                stateCopy.icon = qSTile.getDefaultIcon();
            }
            addTile(qSTile.getTileSpec(), null, stateCopy, true, z);
            qSTile.destroy();
        }
        notifyTilesChanged(z);
    }

    protected void addTile(String str, CharSequence charSequence, QSTile.State state, boolean z, boolean z2) {
        if (z2 && this.mCurrentSpecs.contains(str)) {
            return;
        }
        if (z2 || !this.mStockSpecs.contains(str)) {
            ColorTileInfo colorTileInfo = new ColorTileInfo();
            colorTileInfo.state = state;
            colorTileInfo.state.dualTarget = false;
            colorTileInfo.state.expandedAccessibilityClassName = Button.class.getName();
            colorTileInfo.spec = str;
            QSTile.State state2 = colorTileInfo.state;
            if (z || TextUtils.equals(state.label, charSequence)) {
                charSequence = null;
            }
            state2.secondaryLabel = charSequence;
            colorTileInfo.isSystem = z;
            if (z2) {
                this.mCurrentTiles.add(colorTileInfo);
                this.mCurrentSpecs.add(str);
            } else {
                this.mStockTiles.add(colorTileInfo);
                this.mStockSpecs.add(str);
            }
        }
    }

    protected void createStateAndAddTile(String str, Drawable drawable, CharSequence charSequence, CharSequence charSequence2, boolean z) {
        QSTile.State state = new QSTile.State();
        state.state = 1;
        state.label = charSequence;
        state.contentDescription = charSequence;
        state.icon = new QSTileImpl.DrawableIcon(drawable);
        addTile(str, charSequence2, state, z, false);
    }

    protected void notifyTilesChanged(boolean z) {
        if (z) {
            this.mFinished = true;
            final ArrayList arrayList = new ArrayList(this.mCurrentTiles);
            this.mMainHandler.post(new Runnable() { // from class: com.coloros.systemui.qs.customize.-$$Lambda$ColorTileQueryHelper$n8XgxEr3947bZd1jnOVVMK-6XWU
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$notifyTilesChanged$3$ColorTileQueryHelper(arrayList);
                }
            });
        } else {
            final ArrayList arrayList2 = new ArrayList(this.mStockTiles);
            this.mAllTiles.clear();
            this.mAllTiles.addAll(this.mCurrentTiles);
            this.mAllTiles.addAll(this.mStockTiles);
            this.mMainHandler.post(new Runnable() { // from class: com.coloros.systemui.qs.customize.-$$Lambda$ColorTileQueryHelper$9rQV_5k9uYYvJlgBLX0Vpv0nH0g
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$notifyTilesChanged$4$ColorTileQueryHelper(arrayList2);
                }
            });
        }
    }

    public /* synthetic */ void lambda$notifyTilesChanged$3$ColorTileQueryHelper(ArrayList arrayList) {
        this.mListener.onCurrentTilesChanged(arrayList);
    }

    public /* synthetic */ void lambda$notifyTilesChanged$4$ColorTileQueryHelper(ArrayList arrayList) {
        this.mListener.onStockTilesChanged(arrayList);
    }

    public List<ColorTileInfo> getAllTiles() {
        return this.mAllTiles;
    }

    public boolean isFinished() {
        return this.mFinished;
    }

    protected QSTile.State getState(Collection<QSTile> collection, String str) {
        for (QSTile qSTile : collection) {
            if (str.equals(qSTile.getTileSpec())) {
                return qSTile.getState().copy();
            }
        }
        return null;
    }
}
