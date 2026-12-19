package com.coloros.systemui.keyguard.wallpaper;

import android.app.IWallpaperManager;
import android.app.IWallpaperManagerCallback;
import android.app.WallpaperColors;
import android.app.WallpaperManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.AsyncTask;
import android.os.Handler;
import android.os.ParcelFileDescriptor;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.text.TextUtils;
import android.util.Xml;
import com.android.keyguard.KeyguardUpdateMonitor;
import com.android.systemui.Dependency;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.color.compat.os.EnvironmentNative;
import com.coloros.systemui.common.observer.SuperPowerSaveSettingsObserver;
import com.coloros.systemui.keyguard.util.FileUtils;
import com.coloros.systemui.keyguard.util.KeyguardThreadUtil;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialMediator;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import org.xmlpull.v1.XmlPullParser;

/* JADX INFO: loaded from: classes2.dex */
public class LocalWallpaperHelper extends BaseWallpaperHelper {
    private static final String COMMON_TAG = "common";
    private static final String CUSTOM_PARTITION_WALLPAPER_FILE_DIR = "/oppo_custom/decouping_wallpaper";
    private static final String CUSTOM_TAG = "custom";
    private static final String IS_RESTORED_WALLPAPER = "is_restored_wallpaper";
    private static final String PHONE_COLOR_DEFAULT_THEME_MAPS_PATH = "default/phone_color_default_theme_maps.xml";
    private static final String PRODUCT_PARTITION_WALLPAPER_FILE_DIR = "/oppo_product/decouping_wallpaper";
    private static final String SP_NAME = "lock_screen_sp_name";
    private static final String TAG = "LocalWallpaperHelper";
    private static final String TAG_DEFAULT_LOCK_WALLPAPER_NAME = "default_lock_wallpaper_name";
    private static final String VERSION_PARTITION_WALLPAPER_FILE_DIR = "/oppo_version/decouping_wallpaper";
    private static final String WALLPAPER_FILE_DIR = "/decouping_wallpaper";
    private static final String WALLPAPER_XML_FILE = "wallpaper_info.xml";
    private Drawable mCache;
    private WallpaperManagerCallback mCallback;
    private String mCustomWallpaperFileDir;
    private boolean mDisable;
    private LocalKeyguardWallpaperInfo mInfo;
    private final KeyguardMonitor mKeyguardMonitor;
    private Runnable mLoadWallpaperRunnable;
    private String mProductWallpaperFileDir;
    private String mVersionWallpaperFileDir;
    private WallpaperManager mWallpaperManager;

    public LocalWallpaperHelper(Context context) {
        String str;
        String str2;
        String str3;
        super(context);
        this.mDisable = true;
        this.mLoadWallpaperRunnable = new Runnable() { // from class: com.coloros.systemui.keyguard.wallpaper.-$$Lambda$LocalWallpaperHelper$7l79UPGKS54BQaVkLgG_E1W9634
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$new$1$LocalWallpaperHelper();
            }
        };
        this.mKeyguardMonitor = (KeyguardMonitor) Dependency.get(KeyguardMonitor.class);
        this.mWallpaperManager = (WallpaperManager) context.getSystemService("wallpaper");
        IWallpaperManager iWallpaperManagerAsInterface = IWallpaperManager.Stub.asInterface(ServiceManager.getService("wallpaper"));
        this.mCallback = new WallpaperManagerCallback(this.mHandler);
        try {
            iWallpaperManagerAsInterface.setLockWallpaperCallback(this.mCallback);
        } catch (RemoteException e) {
            KgdLogUtil.wraning(TAG, "Fuck, System dead ? " + e);
        }
        if (EnvironmentNative.getOppoProductDirectory() != null) {
            str = EnvironmentNative.getOppoProductDirectory().getAbsolutePath() + WALLPAPER_FILE_DIR;
        } else {
            str = PRODUCT_PARTITION_WALLPAPER_FILE_DIR;
        }
        this.mProductWallpaperFileDir = str;
        if (EnvironmentNative.getOppoCustomDirectory() != null) {
            str2 = EnvironmentNative.getOppoCustomDirectory().getAbsolutePath() + WALLPAPER_FILE_DIR;
        } else {
            str2 = CUSTOM_PARTITION_WALLPAPER_FILE_DIR;
        }
        this.mCustomWallpaperFileDir = str2;
        if (EnvironmentNative.getOppoVersionDirectory() != null) {
            str3 = EnvironmentNative.getOppoVersionDirectory().getAbsolutePath() + WALLPAPER_FILE_DIR;
        } else {
            str3 = VERSION_PARTITION_WALLPAPER_FILE_DIR;
        }
        this.mVersionWallpaperFileDir = str3;
        postUpdateWallpaper();
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.BaseWallpaperHelper
    public Drawable getWallpaper() {
        return this.mCache;
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.BaseWallpaperHelper
    public LocalKeyguardWallpaperInfo getWallpaperInfo() {
        LocalKeyguardWallpaperInfo localKeyguardWallpaperInfo = this.mInfo;
        if (localKeyguardWallpaperInfo != null) {
            return localKeyguardWallpaperInfo;
        }
        this.mInfo = new LocalKeyguardWallpaperInfo();
        return this.mInfo;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public GaussDrawable loadWallpaperDrawable() throws Throwable {
        if (!this.mWallpaperManager.isWallpaperSupported()) {
            return null;
        }
        if (SuperPowerSaveSettingsObserver.getInstance().isSuperPowerSaveState()) {
            Bitmap bitmapCreateBitmap = Bitmap.createBitmap(KeyguardUtils.getKeyguardUtils(this.mContext).getRealScreenWidth(), KeyguardUtils.getKeyguardUtils(this.mContext).getRealScreenHeight(), Bitmap.Config.ARGB_8888);
            bitmapCreateBitmap.eraseColor(Color.parseColor("#000000"));
            if (!this.mDisable) {
                KeyguardUpdateMonitor.getInstance(this.mContext).getKeyguardUpdateMonitorExt().setIsLightWallpaper(false);
                WallpaperColorManager.getInstance().updateWallpaper(bitmapCreateBitmap);
            }
            return new GaussDrawable(bitmapCreateBitmap);
        }
        GaussDrawable gaussDrawableLoadWallpaperFromWps = loadWallpaperFromWps();
        if (gaussDrawableLoadWallpaperFromWps != null) {
            return gaussDrawableLoadWallpaperFromWps;
        }
        if (isSetLiveWallpaper()) {
            if (!this.mDisable) {
                KeyguardUpdateMonitor.getInstance(this.mContext).getKeyguardUpdateMonitorExt().setIsLightWallpaper(false);
                WallpaperColorManager.getInstance().updateWallpaper(null);
            }
            return null;
        }
        Bitmap builtInDrawableFromWps = getBuiltInDrawableFromWps();
        if (builtInDrawableFromWps == null) {
            BitmapFactory.Options options = new BitmapFactory.Options();
            KgdLogUtil.normal(TAG, "loadWallpaperDrawable from WS is null, need load from project");
            builtInDrawableFromWps = getWallpaperFromProject(options);
        }
        if (builtInDrawableFromWps == null) {
            return null;
        }
        if (!this.mDisable) {
            KeyguardUpdateMonitor.getInstance(this.mContext).getKeyguardUpdateMonitorExt().setIsLightWallpaper(KeyguardUtils.isLightWallpaper(builtInDrawableFromWps));
            WallpaperColorManager.getInstance().updateWallpaper(builtInDrawableFromWps);
        }
        GaussDrawable gaussDrawable = new GaussDrawable(builtInDrawableFromWps);
        KgdLogUtil.normal(TAG, "loadWallpaperDrawable success");
        return gaussDrawable;
    }

    private GaussDrawable loadWallpaperFromWps() throws Throwable {
        Bitmap wallpaperFromWS = getWallpaperFromWS(this.mContext, new BitmapFactory.Options());
        if (wallpaperFromWS == null) {
            return null;
        }
        if (!this.mDisable) {
            KeyguardUpdateMonitor.getInstance(this.mContext).getKeyguardUpdateMonitorExt().setIsLightWallpaper(KeyguardUtils.isLightWallpaper(wallpaperFromWS));
            WallpaperColorManager.getInstance().updateWallpaper(wallpaperFromWS);
        }
        GaussDrawable gaussDrawable = new GaussDrawable(wallpaperFromWS);
        KgdLogUtil.normal(TAG, "loadWallpaperFromWps success");
        return gaussDrawable;
    }

    public void restoreWallpaper() {
        KeyguardThreadUtil.runOnWorkThread(new Runnable() { // from class: com.coloros.systemui.keyguard.wallpaper.-$$Lambda$LocalWallpaperHelper$LchR1Z9SfBAHBXjYBa7QQR20Gfw
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$restoreWallpaper$0$LocalWallpaperHelper();
            }
        });
    }

    public /* synthetic */ void lambda$restoreWallpaper$0$LocalWallpaperHelper() {
        Drawable drawable = this.mCache;
        if (drawable == null || !(drawable instanceof GaussDrawable)) {
            return;
        }
        restoreWallpaperToWPS(((GaussDrawable) drawable).getSrc());
    }

    private void restoreWallpaperToWPS(Bitmap bitmap) {
        if (bitmap == null) {
            return;
        }
        if (isRestoreWPS()) {
            KgdLogUtil.normal(TAG, "restoreWallpaperToWPS is already to restore");
            return;
        }
        if (this.mWallpaperManager.getWallpaperIdForUser(2, KeyguardUpdateMonitor.getCurrentUser()) > -1) {
            KgdLogUtil.normal(TAG, "restoreWallpaperToWPS already has wallpaper, no need restore again");
            return;
        }
        try {
            KgdLogUtil.normal(TAG, "restoreWallpaperToWPS");
            this.mWallpaperManager.setBitmap(bitmap, null, true, 2, KeyguardUpdateMonitor.getCurrentUser());
            saveStateForRestoreWPS();
        } catch (Exception e) {
            KgdLogUtil.wraning(TAG, "restoreWallpaperToWPS e = " + e);
        }
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.BaseWallpaperHelper
    public boolean isEnable() {
        return KeyguardUtils.isDefaultKeyguardInSettings(this.mContext) && !PictorialMediator.getInstance(this.mContext).isAutoPlaySwitchOn();
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.BaseWallpaperHelper
    public boolean isEnableLockScreen() {
        return isEnable();
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.BaseWallpaperHelper
    public void enable() {
        super.enable();
        postUpdateWallpaper();
        KgdLogUtil.normal(TAG, "enable");
        this.mDisable = false;
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.BaseWallpaperHelper
    public void disable() {
        super.disable();
        KgdLogUtil.normal(TAG, "disable");
        this.mDisable = true;
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.BaseWallpaperHelper
    public void hide() {
        super.hide();
        if (this.mKeyguardMonitor.isShowing() || !this.mDisable) {
            return;
        }
        this.mCache = null;
        KgdLogUtil.normal(TAG, "release lock wallpaper cache");
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.BaseWallpaperHelper
    public BaseWallpaperHelper.Type type() {
        return BaseWallpaperHelper.Type.Local;
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.BaseWallpaperHelper
    public void onUserUnlock() {
        super.onUserUnlock();
        WallpaperManagerCallback wallpaperManagerCallback = this.mCallback;
        if (wallpaperManagerCallback != null) {
            wallpaperManagerCallback.postUpdateWallpaper();
        }
    }

    public void postUpdateAndSetWallpaper() {
        WallpaperManagerCallback wallpaperManagerCallback = this.mCallback;
        if (wallpaperManagerCallback != null) {
            wallpaperManagerCallback.postUpdateWallpaper();
        }
    }

    public void postUpdateWallpaper() {
        KeyguardThreadUtil.removeCallbacksInWorkThread(this.mLoadWallpaperRunnable);
        KeyguardThreadUtil.runOnWorkThread(this.mLoadWallpaperRunnable);
    }

    public /* synthetic */ void lambda$new$1$LocalWallpaperHelper() {
        KgdLogUtil.normal(TAG, "postUpdateWallpaper start");
        this.mCache = loadWallpaperDrawable();
    }

    /* JADX WARN: Code duplicated, block: B:52:0x0099 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r4v1 */
    private Bitmap getWallpaperFromWS(Context context, BitmapFactory.Options options) throws Throwable {
        ParcelFileDescriptor wallpaperFile;
        StringBuilder sb;
        Bitmap bitmapFromFileDescriptor = null;
        if (context == null) {
            return null;
        }
        int currentUser = KeyguardUpdateMonitor.getCurrentUser();
        KgdLogUtil.normal(TAG, "getWallpaperFromWS lockWallpaperUserId = " + currentUser);
        try {
            try {
                wallpaperFile = this.mWallpaperManager.getWallpaperFile(2, currentUser);
                try {
                    if (wallpaperFile == null) {
                        KgdLogUtil.wraning(TAG, "getWallpaperFromWS, pd is null");
                        if (wallpaperFile != null) {
                            try {
                                wallpaperFile.close();
                            } catch (IOException e) {
                                KgdLogUtil.wraning(TAG, "getWallpaperFromWS, close pd error .e = " + e);
                            }
                        }
                        return null;
                    }
                    bitmapFromFileDescriptor = FileUtils.getBitmapFromFileDescriptor(wallpaperFile, options);
                    if (wallpaperFile != null) {
                        try {
                            wallpaperFile.close();
                        } catch (IOException e2) {
                            e = e2;
                            sb = new StringBuilder();
                            sb.append("getWallpaperFromWS, close pd error .e = ");
                            sb.append(e);
                            KgdLogUtil.wraning(TAG, sb.toString());
                        }
                    }
                    if (bitmapFromFileDescriptor == null) {
                        KgdLogUtil.wraning(TAG, "getWallpaperFromWS, return null!");
                    }
                    return bitmapFromFileDescriptor;
                } catch (Exception e3) {
                    e = e3;
                    KgdLogUtil.wraning(TAG, "getWallpaperFromWS, Exception . e = " + e);
                    if (wallpaperFile != null) {
                        try {
                            wallpaperFile.close();
                        } catch (IOException e4) {
                            e = e4;
                            sb = new StringBuilder();
                            sb.append("getWallpaperFromWS, close pd error .e = ");
                            sb.append(e);
                            KgdLogUtil.wraning(TAG, sb.toString());
                        }
                    }
                }
            } catch (Exception e5) {
                e = e5;
                wallpaperFile = null;
            } catch (Throwable th) {
                th = th;
                this = 0;
                if (this != 0) {
                    try {
                        this.close();
                    } catch (IOException e6) {
                        KgdLogUtil.wraning(TAG, "getWallpaperFromWS, close pd error .e = " + e6);
                    }
                }
                throw th;
            }
        } catch (Throwable th2) {
            th = th2;
            if (this != 0) {
                this.close();
            }
            throw th;
        }
    }

    private Bitmap getBuiltInDrawableFromWps() {
        if (!isNeedGetBuildInDrawable()) {
            KgdLogUtil.wraning(TAG, "no need to get build in drawable");
            return null;
        }
        Drawable builtInDrawable = this.mWallpaperManager.getBuiltInDrawable(2);
        if (!(builtInDrawable instanceof BitmapDrawable)) {
            return null;
        }
        KgdLogUtil.wraning(TAG, "getBuiltInDrawable ok");
        return ((BitmapDrawable) builtInDrawable).getBitmap();
    }

    private Bitmap getWallpaperFromProject(BitmapFactory.Options options) {
        String wallpaperResource = getWallpaperResource();
        if (TextUtils.isEmpty(wallpaperResource)) {
            return null;
        }
        KgdLogUtil.normal(TAG, "getWallpaperFromProject path " + wallpaperResource);
        try {
            return BitmapFactory.decodeFile(wallpaperResource, options);
        } catch (Exception e) {
            KgdLogUtil.wraning(TAG, "getWallpaperFromProject e:" + e);
            return null;
        }
    }

    private String getWallpaperResource() {
        if (new File(this.mCustomWallpaperFileDir, WALLPAPER_XML_FILE).exists()) {
            return getWallpaperResource(this.mCustomWallpaperFileDir);
        }
        if (new File(this.mProductWallpaperFileDir, WALLPAPER_XML_FILE).exists()) {
            return getWallpaperResource(this.mProductWallpaperFileDir);
        }
        KgdLogUtil.normal(TAG, "parseWallpaperFile no wallpaper file exist");
        return null;
    }

    private String getWallpaperResource(String str) {
        HashMap<String, String> map = new HashMap<>();
        traversWallpaperFile(new File(str, CUSTOM_TAG), map);
        traversWallpaperFile(new File(str, COMMON_TAG), map);
        return parseWallpaperXml(new File(str, WALLPAPER_XML_FILE), map);
    }

    private void traversWallpaperFile(File file, HashMap<String, String> map) {
        if (file == null || !file.exists()) {
            KgdLogUtil.normal(TAG, "traversWallpaperFile target not exist");
            return;
        }
        File[] fileArrListFiles = file.listFiles();
        if (fileArrListFiles == null) {
            KgdLogUtil.normal(TAG, "traversWallpaperFile target is empty");
            return;
        }
        for (File file2 : fileArrListFiles) {
            map.put(getFileNameNoEx(file2.getName()), file2.getAbsolutePath());
        }
    }

    private String getFileNameNoEx(String str) {
        int iLastIndexOf;
        return (!TextUtils.isEmpty(str) && (iLastIndexOf = str.lastIndexOf(46)) > -1 && iLastIndexOf < str.length()) ? str.substring(0, iLastIndexOf) : str;
    }

    private String parseWallpaperXml(File file, HashMap<String, String> map) {
        if (file == null || !file.exists()) {
            KgdLogUtil.normal(TAG, "parseWallpaperXml wallpaper xml file not exist!!");
            return null;
        }
        try {
            FileReader fileReader = new FileReader(file);
            XmlPullParser xmlPullParserNewPullParser = Xml.newPullParser();
            xmlPullParserNewPullParser.setInput(fileReader);
            for (int eventType = xmlPullParserNewPullParser.getEventType(); eventType != 1; eventType = xmlPullParserNewPullParser.next()) {
                if (eventType == 2) {
                    String name = xmlPullParserNewPullParser.getName();
                    if (TAG_DEFAULT_LOCK_WALLPAPER_NAME.equals(name)) {
                        String strNextText = xmlPullParserNewPullParser.nextText();
                        String str = map.get(strNextText);
                        KgdLogUtil.normal(TAG, "name: " + name + ", text: " + strNextText + ", path: " + str);
                        return str;
                    }
                }
            }
        } catch (Exception e) {
            KgdLogUtil.normal(TAG, "getWallpaperFileArray e = " + e);
        }
        return null;
    }

    private boolean isNeedGetBuildInDrawable() {
        return new File(this.mVersionWallpaperFileDir, PHONE_COLOR_DEFAULT_THEME_MAPS_PATH).exists() || new File(this.mProductWallpaperFileDir, PHONE_COLOR_DEFAULT_THEME_MAPS_PATH).exists();
    }

    private boolean isSetLiveWallpaper() {
        return this.mWallpaperManager.getWallpaperInfo(KeyguardUpdateMonitor.getCurrentUser()) != null;
    }

    private void saveStateForRestoreWPS() {
        SharedPreferences.Editor editorEdit = this.mContext.getSharedPreferences(SP_NAME, 0).edit();
        editorEdit.putBoolean(IS_RESTORED_WALLPAPER + KeyguardUpdateMonitor.getCurrentUser(), true);
        editorEdit.apply();
    }

    private boolean isRestoreWPS() {
        return this.mContext.getSharedPreferences(SP_NAME, 0).getBoolean(IS_RESTORED_WALLPAPER + KeyguardUpdateMonitor.getCurrentUser(), false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    class WallpaperManagerCallback extends IWallpaperManagerCallback.Stub implements Runnable {
        private Handler mHandler;
        private boolean mHasCallWallpaperChange;
        private AsyncTask<Void, Void, GaussDrawable> mLoader;

        public WallpaperManagerCallback(Handler handler) {
            this.mHandler = handler;
        }

        public void onWallpaperColorsChanged(WallpaperColors wallpaperColors, int i, int i2) {
            StringBuilder sb = new StringBuilder();
            sb.append("onWallpaperColorsChanged ");
            sb.append(wallpaperColors != null ? wallpaperColors : null);
            sb.append(", ");
            sb.append(i);
            KgdLogUtil.normal(LocalWallpaperHelper.TAG, sb.toString());
            LocalWallpaperHelper.this.onWallpaperColorChange(wallpaperColors, i, i2);
            if (i == 2 && wallpaperColors == null && !this.mHasCallWallpaperChange) {
                postUpdateWallpaper();
            }
        }

        public void onWallpaperChanged() {
            KgdLogUtil.normal(LocalWallpaperHelper.TAG, "onWallpaperChanged");
            postUpdateWallpaper();
            this.mHasCallWallpaperChange = true;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void postUpdateWallpaper() {
            KgdLogUtil.normal(LocalWallpaperHelper.TAG, "postUpdateWallpaper");
            KeyguardThreadUtil.removeCallbacksInUiThread(new Runnable() { // from class: com.coloros.systemui.keyguard.wallpaper.-$$Lambda$RTFFakoVH6EOs8V4kh_t0H2hSIU
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.run();
                }
            });
            KeyguardThreadUtil.runOnUiThreadAtFront(new Runnable() { // from class: com.coloros.systemui.keyguard.wallpaper.-$$Lambda$RTFFakoVH6EOs8V4kh_t0H2hSIU
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.run();
                }
            });
        }

        /* JADX WARN: Type inference failed for: r0v1, types: [com.coloros.systemui.keyguard.wallpaper.LocalWallpaperHelper$WallpaperManagerCallback$1] */
        @Override // java.lang.Runnable
        public void run() {
            AsyncTask<Void, Void, GaussDrawable> asyncTask = this.mLoader;
            if (asyncTask != null) {
                asyncTask.cancel(false);
            }
            this.mLoader = new AsyncTask<Void, Void, GaussDrawable>() { // from class: com.coloros.systemui.keyguard.wallpaper.LocalWallpaperHelper.WallpaperManagerCallback.1
                /* JADX INFO: Access modifiers changed from: protected */
                @Override // android.os.AsyncTask
                public GaussDrawable doInBackground(Void... voidArr) {
                    return LocalWallpaperHelper.this.loadWallpaperDrawable();
                }

                /* JADX INFO: Access modifiers changed from: protected */
                @Override // android.os.AsyncTask
                public void onPostExecute(GaussDrawable gaussDrawable) {
                    super.onPostExecute(gaussDrawable);
                    WallpaperManagerCallback.this.mHasCallWallpaperChange = false;
                    if (isCancelled()) {
                        return;
                    }
                    StringBuilder sb = new StringBuilder();
                    sb.append("WallpaperManagerCallback : result = ");
                    sb.append(gaussDrawable != null);
                    KgdLogUtil.normal(LocalWallpaperHelper.TAG, sb.toString());
                    LocalWallpaperHelper.this.mCache = gaussDrawable;
                    LocalWallpaperHelper.this.onWallpaperChange(0);
                    WallpaperManagerCallback.this.mLoader = null;
                }
            }.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, new Void[0]);
        }
    }
}
