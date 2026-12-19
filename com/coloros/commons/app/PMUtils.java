package com.coloros.commons.app;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.PackageParser;
import android.content.pm.ResolveInfo;
import android.content.res.AssetManager;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.widget.Toast;
import com.coloros.compatibility.OppoPackageParser;
import java.io.File;
import java.lang.ref.SoftReference;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class PMUtils {
    private static SoftReference<List<ResolveInfo>> sApps;

    public static AppInfo getAppInfoByPackageInfo(Context context, PackageInfo packageInfo) {
        if (packageInfo == null || context == null) {
            throw new NullPointerException();
        }
        AppInfo appInfo = new AppInfo();
        PackageManager packageManager = context.getPackageManager();
        appInfo.setAppName(packageInfo.applicationInfo.loadLabel(packageManager));
        appInfo.setPackageName(packageInfo.packageName);
        appInfo.setVersionName(packageInfo.versionName);
        appInfo.setVersionCode(packageInfo.versionCode);
        appInfo.setApplicationInfo(packageInfo.applicationInfo);
        Drawable drawableLoadIcon = packageInfo.applicationInfo.loadIcon(packageManager);
        if (drawableLoadIcon != null && (drawableLoadIcon instanceof BitmapDrawable)) {
            appInfo.setIcon(((BitmapDrawable) drawableLoadIcon).getBitmap());
        } else {
            appInfo.setIcon(BitmapFactory.decodeResource(context.getResources(), packageInfo.applicationInfo.icon));
        }
        return appInfo;
    }

    public static AppInfo getAppInfoByPath(Context context, String str) {
        PackageParser.Package applicationPackage = getApplicationPackage(context, str);
        AppInfo appInfo = new AppInfo();
        if (applicationPackage != null) {
            Resources resources = context.getResources();
            AssetManager assetManager = new AssetManager();
            assetManager.addAssetPath(str);
            Resources resources2 = new Resources(assetManager, resources.getDisplayMetrics(), resources.getConfiguration());
            ApplicationInfo applicationInfo = applicationPackage.applicationInfo;
            if (applicationInfo.labelRes != 0) {
                try {
                    appInfo.setAppName(resources2.getText(applicationInfo.labelRes));
                } catch (Resources.NotFoundException e) {
                    e.printStackTrace();
                }
            }
            Drawable applicationDrawable = getApplicationDrawable(context, applicationInfo.packageName);
            Bitmap bitmap = null;
            if (applicationDrawable == null) {
                try {
                    Drawable drawable = resources2.getDrawable(applicationInfo.icon);
                    if (drawable != null && (drawable instanceof BitmapDrawable)) {
                        bitmap = ((BitmapDrawable) drawable).getBitmap();
                    }
                } catch (Resources.NotFoundException e2) {
                    e2.printStackTrace();
                }
            } else if (applicationDrawable instanceof BitmapDrawable) {
                bitmap = Bitmap.createBitmap(((BitmapDrawable) applicationDrawable).getBitmap());
            }
            appInfo.setIcon(bitmap);
            appInfo.setVersionName(applicationPackage.mVersionName);
            appInfo.setPackageName(applicationInfo.packageName);
            appInfo.setApplicationInfo(applicationInfo);
        }
        return appInfo;
    }

    public static boolean isApkInstalled(Context context, String str) {
        PackageManager packageManager = context.getPackageManager();
        try {
            PackageInfo packageArchiveInfo = packageManager.getPackageArchiveInfo(str, 1);
            if (packageArchiveInfo != null) {
                String str2 = packageArchiveInfo.packageName;
                if (TextUtils.isEmpty(str2)) {
                    return false;
                }
                packageManager.getApplicationInfo(str2, 8192);
                return false;
            }
        } catch (PackageManager.NameNotFoundException unused) {
        }
        return true;
    }

    /* JADX WARN: Code duplicated, block: B:10:0x002d  */
    public static String getApplicationLabel(PackageParser.Package r2, Context context, String str) {
        CharSequence text;
        Resources resources = context.getResources();
        AssetManager assetManager = new AssetManager();
        assetManager.addAssetPath(str);
        Resources resources2 = new Resources(assetManager, resources.getDisplayMetrics(), resources.getConfiguration());
        if (r2 != null) {
            ApplicationInfo applicationInfo = r2.applicationInfo;
            if (applicationInfo.labelRes != 0) {
                try {
                    text = resources2.getText(applicationInfo.labelRes);
                } catch (Resources.NotFoundException e) {
                    e.printStackTrace();
                    text = null;
                }
            } else {
                text = null;
            }
        } else {
            text = null;
        }
        if (text != null) {
            return text.toString();
        }
        return null;
    }

    public static Bitmap getApplicationIcon(Context context, String str, PackageParser.Package r5) {
        Resources resources = context.getResources();
        AssetManager assetManager = new AssetManager();
        assetManager.addAssetPath(str);
        Resources resources2 = new Resources(assetManager, resources.getDisplayMetrics(), resources.getConfiguration());
        if (r5 == null) {
            return null;
        }
        ApplicationInfo applicationInfo = r5.applicationInfo;
        Drawable applicationDrawable = getApplicationDrawable(context, applicationInfo.packageName);
        if (applicationDrawable == null) {
            try {
                Drawable drawable = resources2.getDrawable(applicationInfo.icon);
                if (drawable == null || !(drawable instanceof BitmapDrawable)) {
                    return null;
                }
                return ((BitmapDrawable) drawable).getBitmap();
            } catch (Resources.NotFoundException e) {
                e.printStackTrace();
                return null;
            }
        }
        if (applicationDrawable instanceof BitmapDrawable) {
            return Bitmap.createBitmap(((BitmapDrawable) applicationDrawable).getBitmap());
        }
        return null;
    }

    private static Drawable getApplicationDrawable(Context context, String str) {
        List<ResolveInfo> listQueryIntentActivities;
        if (TextUtils.isEmpty(str)) {
            return null;
        }
        PackageManager packageManager = context.getPackageManager();
        Intent intent = new Intent("android.intent.action.MAIN", (Uri) null);
        intent.addCategory("android.intent.category.LAUNCHER");
        SoftReference<List<ResolveInfo>> softReference = sApps;
        if (softReference == null || softReference.get() == null) {
            listQueryIntentActivities = packageManager.queryIntentActivities(intent, 0);
            sApps = new SoftReference<>(listQueryIntentActivities);
        } else {
            listQueryIntentActivities = sApps.get();
        }
        if (listQueryIntentActivities == null) {
            return null;
        }
        int size = listQueryIntentActivities.size();
        for (int i = 0; i < size; i++) {
            ResolveInfo resolveInfo = listQueryIntentActivities.get(i);
            if (resolveInfo != null && resolveInfo.activityInfo != null && str.equals(resolveInfo.activityInfo.packageName)) {
                return resolveInfo.activityInfo.loadIcon(packageManager);
            }
        }
        return null;
    }

    public static PackageParser.Package getApplicationPackage(Context context, String str) {
        PackageParser packageParserCreatePackageParser = OppoPackageParser.createPackageParser(str);
        File file = new File(str);
        DisplayMetrics displayMetrics = new DisplayMetrics();
        displayMetrics.setToDefaults();
        try {
            return OppoPackageParser.parsePackage(packageParserCreatePackageParser, file, 0, str, displayMetrics);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void installApk(Context context, String str) {
        File file = new File(str);
        if (file.exists()) {
            Intent intent = new Intent("android.intent.action.VIEW");
            intent.setDataAndType(Uri.fromFile(file), "application/vnd.android.package-archive");
            context.startActivity(intent);
        }
    }

    public static void uninstallApk(Context context, String str, Toast toast) {
        PackageInfo packageArchiveInfo = context.getPackageManager().getPackageArchiveInfo(str, 1);
        if (packageArchiveInfo == null) {
            if (toast != null) {
                toast.show();
                return;
            }
            return;
        }
        String str2 = packageArchiveInfo.packageName;
        if (TextUtils.isEmpty(str2)) {
            return;
        }
        context.startActivity(new Intent("android.intent.action.DELETE", Uri.parse("package:" + str2)));
    }

    public static void clearCache() {
        sApps.clear();
        sApps = null;
    }
}
