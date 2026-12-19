package com.coloros.wallpapersetter;

import android.app.WallpaperManager;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Rect;
import android.os.Build;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

/* JADX INFO: loaded from: classes2.dex */
public class WallpaperSetter {
    private static final float EXTENSION_FACTOR = 1.5f;
    private static final String KEYGUARDWALLPAPER = "keyguardwallpaper.png";
    private static final String KEYGUARDWALLPAPER_BACKUP = "keyguardwallpaper_backup.png";
    private static final String KEYGUARD_MANAGE_PKG_NAME = "com.oppo.lockmanager";
    private static final String KEYGUARD_PKG_NAME = "com.android.keyguard";
    public static final String KEY_WALLPAPER_SET = "current_wallpaper_name";
    private static final String OPPO_KEGUARD_WALLPAPER_CHANGED = "android.intent.action.OPPO_KEGUARD_WALLPAPER_CHANGED";
    private static final String OPPO_KEYGUARD_COLOR = "KeyguardWallpaperTxtColor";
    private static final String TAG = "WS.WallpaperSetter";
    public static final String TAG_AMPM = "ampm";
    public static final String TAG_DATE = "date";
    public static final String TAG_TIME = "time";
    public static final String TIME_DATE_ROOT_LAYOUT_NAME = "keyguard_clock_view";
    private static final String UNOFFICIAL_WALLPAPER = "unofficial";
    public static final String WALLPAPER_DEFAULT = "default_wallpaper";
    public static final String WALLPAPER_IGNORE = "ignore_wallpaper";
    public static final int WALLPAPER_INDEX_DESKTOP = 0;
    public static final int WALLPAPER_INDEX_KEYGUARD = 1;
    public static final String WALLPAPER_SEPARATOR = ";";
    private static final String WALLPAPER_TEMP_NAME_DESKTOP = "wallpaper_desktop";
    private static final String WALLPAPER_TEMP_NAME_KEYGUARD = "wallpaper_keyguard";
    public static final String WALLPAPER_UNOFFICIAL = "unofficial_wallpaper";
    private Context mContext;
    private boolean mNeedRecycle = false;
    private WallpaperManager mWallpaperManager;
    private static final boolean DEBUG = BaseUtils.DEBUG;
    private static WallpaperSetter mWallpaperSetter = null;

    public enum WallpaperType {
        DESKTOP,
        KEYGUARD,
        ALL
    }

    private WallpaperSetter(Context context) {
        this.mContext = null;
        this.mWallpaperManager = null;
        this.mContext = context;
        this.mWallpaperManager = WallpaperManager.getInstance(context);
    }

    public static WallpaperSetter getWallpaperSetter(Context context) {
        if (mWallpaperSetter == null) {
            mWallpaperSetter = new WallpaperSetter(context);
        }
        return mWallpaperSetter;
    }

    public void setDeskWallpaper(int i) {
        try {
            if (this.mWallpaperManager != null) {
                this.mWallpaperManager.setResource(i);
            }
        } catch (IOException unused) {
            Log.e(TAG, "setDeskWallpaper IOException");
        }
    }

    public void setDeskWallpaper(Bitmap bitmap) {
        try {
            if (this.mWallpaperManager != null) {
                this.mWallpaperManager.setBitmap(bitmap);
            }
        } catch (IOException unused) {
            Log.e(TAG, "setDeskWallpaper IOException");
        }
    }

    public void setKeyguardWallpaper(int i, boolean z) throws Throwable {
        Bitmap bitmapDecodeResource = BitmapFactory.decodeResource(this.mContext.getResources(), i);
        this.mNeedRecycle = true;
        setKeyguardWallpaperBmp(bitmapDecodeResource, z, UNOFFICIAL_WALLPAPER);
        this.mNeedRecycle = false;
    }

    public void setKeyguardWallpaper(Context context, int i, boolean z) throws Throwable {
        this.mNeedRecycle = true;
        setKeyguardWallpaper(context, z, i, Settings.System.getString(this.mContext.getContentResolver(), "currentwallpaper"));
        this.mNeedRecycle = false;
    }

    public void setKeyguardWallpaper(int i, boolean z, String str) throws Throwable {
        Bitmap bitmapDecodeResource = BitmapFactory.decodeResource(this.mContext.getResources(), i);
        this.mNeedRecycle = true;
        setKeyguardWallpaperBmp(bitmapDecodeResource, z, str);
        this.mNeedRecycle = false;
    }

    public void setKeyguardWallpaper(Bitmap bitmap, boolean z) throws Throwable {
        setKeyguardWallpaperBmp(bitmap, z, UNOFFICIAL_WALLPAPER);
    }

    public void setKeyguardWallpaperRes(int i, boolean z) throws Throwable {
        Bitmap bitmapDecodeResource = BitmapFactory.decodeResource(this.mContext.getResources(), i);
        this.mNeedRecycle = true;
        setKeyguardWallpaperBmp(bitmapDecodeResource, z, UNOFFICIAL_WALLPAPER);
        this.mNeedRecycle = false;
    }

    public void setKeyguardWallpaper(Bitmap bitmap, boolean z, boolean z2) throws Throwable {
        setKeyguardWallpaperBmp(bitmap, z, UNOFFICIAL_WALLPAPER, z2);
    }

    public void setKeyguardWallpaperBmp(Bitmap bitmap, boolean z, String str) throws Throwable {
        setKeyguardWallpaperBmp(bitmap, z, str, true);
    }

    private void setKeyguardWallpaperBmp(Bitmap bitmap, boolean z, String str, boolean z2) throws Throwable {
        if (bitmap == null) {
            Log.w(TAG, "setKeyguardWallpaperBmp bitmap = null");
            return;
        }
        if (Build.VERSION.SDK_INT >= 24) {
            setWallpaper(this.mContext, bitmap, 2);
            return;
        }
        boolean z3 = true;
        Context keyguardManagerContext = getKeyguardManagerContext();
        int i = Settings.System.getInt(this.mContext.getContentResolver(), "festivel", 0);
        if (DEBUG) {
            Log.d(TAG, "setKeyguardWallpaperBmp isFestivalDay = " + i);
            Log.d(TAG, "setKeyguardWallpaperBmp isFestival = " + z);
        }
        if (i == 0) {
            if (z) {
                backupWallpaperFile();
            }
        } else if (!z) {
            deleteWallpaperFile(KEYGUARDWALLPAPER_BACKUP);
        }
        Settings.System.putInt(this.mContext.getContentResolver(), "festivel", z ? 1 : 0);
        File filesDir = keyguardManagerContext != null ? keyguardManagerContext.getFilesDir() : null;
        if (DEBUG) {
            Log.d(TAG, "setKeyguardWallpaperBmp file = " + filesDir);
        }
        if (filesDir == null) {
            return;
        }
        try {
            ImageProcess.saveBitmap(bitmap, keyguardManagerContext.getFileStreamPath(KEYGUARDWALLPAPER).getPath());
            if (this.mNeedRecycle) {
                bitmap.recycle();
            }
        } catch (Exception unused) {
            Log.e(TAG, "setKeyguardWallpaperBmp Exception");
            z3 = false;
        }
        if (DEBUG) {
            Log.d(TAG, "setKeyguardWallpaperBmp isSucess  = " + z3);
        }
        if (z3) {
            updateWallpaperName(keyguardManagerContext, str);
            Intent intent = new Intent(OPPO_KEGUARD_WALLPAPER_CHANGED);
            intent.putExtra("close_pictorial_wallpaper", z2);
            this.mContext.sendBroadcast(intent);
        }
    }

    public void setKeyguardTextColor(int i) {
        Log.d(TAG, "setKeyguardTextColor, color = " + i);
        Settings.System.putInt(this.mContext.getContentResolver(), OPPO_KEYGUARD_COLOR, i);
    }

    /* JADX WARN: Code duplicated, block: B:28:0x00a4 A[Catch: Exception -> 0x00a8, TRY_LEAVE, TryCatch #2 {Exception -> 0x00a8, blocks: (B:26:0x009f, B:28:0x00a4), top: B:62:0x009f }] */
    /* JADX WARN: Code duplicated, block: B:40:0x00bc A[Catch: Exception -> 0x00c0, TRY_LEAVE, TryCatch #0 {Exception -> 0x00c0, blocks: (B:38:0x00b7, B:40:0x00bc), top: B:58:0x00b7 }] */
    /* JADX WARN: Code duplicated, block: B:46:0x00c8  */
    /* JADX WARN: Code duplicated, block: B:48:0x00df  */
    /* JADX WARN: Code duplicated, block: B:53:0x00f6 A[Catch: Exception -> 0x00fa, TRY_LEAVE, TryCatch #1 {Exception -> 0x00fa, blocks: (B:51:0x00f1, B:53:0x00f6), top: B:60:0x00f1 }] */
    /* JADX WARN: Code duplicated, block: B:70:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Instruction removed from duplicated block: B:46:0x00c8, please report this as an issue */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r10v0, types: [android.content.Context] */
    /* JADX WARN: Type inference failed for: r10v1 */
    /* JADX WARN: Type inference failed for: r10v2, types: [java.io.InputStream] */
    /* JADX WARN: Type inference failed for: r10v3 */
    /* JADX WARN: Type inference failed for: r10v6, types: [boolean] */
    public void setKeyguardWallpaper(Context context, boolean z, int i, String str) throws Throwable {
        InputStream inputStreamOpenRawResource;
        if (context == 0) {
            Log.w(TAG, "setKeyguardWallpaper wallpaperResContext = null");
            return;
        }
        boolean z2 = true;
        Context keyguardManagerContext = getKeyguardManagerContext();
        int i2 = Settings.System.getInt(this.mContext.getContentResolver(), "festivel", 0);
        if (DEBUG) {
            Log.d(TAG, "setKeyguardWallpaper isFestivalDay = " + i2);
            Log.d(TAG, "setKeyguardWallpaper isFestival = " + z);
        }
        if (i2 == 0) {
            if (z) {
                backupWallpaperFile();
            }
        } else if (!z) {
            deleteWallpaperFile(KEYGUARDWALLPAPER_BACKUP);
        }
        Settings.System.putInt(this.mContext.getContentResolver(), "festivel", z ? 1 : 0);
        FileOutputStream fileOutputStreamOpenFileOutput = null;
        File filesDir = keyguardManagerContext != null ? keyguardManagerContext.getFilesDir() : null;
        if (DEBUG) {
            Log.d(TAG, "setKeyguardWallpaper file = " + filesDir);
        }
        try {
            if (filesDir == null) {
                return;
            }
            try {
                inputStreamOpenRawResource = context.getResources().openRawResource(i);
                try {
                    fileOutputStreamOpenFileOutput = keyguardManagerContext.openFileOutput(KEYGUARDWALLPAPER, 7);
                    BaseUtils.copyFile(inputStreamOpenRawResource, fileOutputStreamOpenFileOutput);
                    if (fileOutputStreamOpenFileOutput != null) {
                        try {
                            fileOutputStreamOpenFileOutput.close();
                            if (inputStreamOpenRawResource != null) {
                                inputStreamOpenRawResource.close();
                            }
                        } catch (Exception unused) {
                            Log.e(TAG, "setKeyguardWallpaper Exception");
                        }
                    } else if (inputStreamOpenRawResource != null) {
                        inputStreamOpenRawResource.close();
                    }
                } catch (Exception unused2) {
                    Log.e(TAG, "setKeyguardWallpaper Exception");
                    if (fileOutputStreamOpenFileOutput != null) {
                        try {
                            fileOutputStreamOpenFileOutput.close();
                            if (inputStreamOpenRawResource != null) {
                                inputStreamOpenRawResource.close();
                            }
                        } catch (Exception unused3) {
                            Log.e(TAG, "setKeyguardWallpaper Exception");
                            z2 = false;
                            context = DEBUG;
                            if (context != 0) {
                                Log.d(TAG, "setKeyguardWallpaper isSucess  = " + z2);
                            }
                            if (z2) {
                                updateWallpaperName(keyguardManagerContext, str);
                                this.mContext.sendBroadcast(new Intent(OPPO_KEGUARD_WALLPAPER_CHANGED));
                                return;
                            }
                            return;
                        }
                    } else if (inputStreamOpenRawResource != null) {
                        inputStreamOpenRawResource.close();
                    }
                    z2 = false;
                }
            } catch (Exception unused4) {
                inputStreamOpenRawResource = null;
            } catch (Throwable th) {
                th = th;
                context = 0;
            }
            context = DEBUG;
            if (context != 0) {
                Log.d(TAG, "setKeyguardWallpaper isSucess  = " + z2);
            }
            if (z2) {
                updateWallpaperName(keyguardManagerContext, str);
                this.mContext.sendBroadcast(new Intent(OPPO_KEGUARD_WALLPAPER_CHANGED));
                return;
            }
            return;
        } catch (Throwable th2) {
            th = th2;
        }
        if (fileOutputStreamOpenFileOutput != null) {
            try {
                fileOutputStreamOpenFileOutput.close();
                if (context != 0) {
                    context.close();
                }
            } catch (Exception unused5) {
                Log.e(TAG, "setKeyguardWallpaper Exception");
            }
        } else if (context != 0) {
            context.close();
        }
        throw th;
    }

    /* JADX WARN: Code duplicated, block: B:39:0x00b7 A[Catch: Exception -> 0x00bb, TRY_LEAVE, TryCatch #2 {Exception -> 0x00bb, blocks: (B:37:0x00b2, B:39:0x00b7), top: B:59:0x00b2 }] */
    /* JADX WARN: Code duplicated, block: B:45:0x00c3  */
    /* JADX WARN: Code duplicated, block: B:47:0x00da  */
    /* JADX WARN: Code duplicated, block: B:51:0x00ef A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:52:0x00f1 A[Catch: Exception -> 0x00f5, TRY_LEAVE, TryCatch #5 {Exception -> 0x00f5, blocks: (B:50:0x00ec, B:52:0x00f1), top: B:62:0x00ec }] */
    /* JADX WARN: Code duplicated, block: B:62:0x00ec A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:68:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Instruction removed from duplicated block: B:45:0x00c3, please report this as an issue */
    public void setKeyguardWallpaper(Context context, boolean z, String str, String str2) throws Throwable {
        FileInputStream fileInputStream;
        if (context == null) {
            Log.w(TAG, "setKeyguardWallpaper wallpaperResContext = null");
            return;
        }
        boolean z2 = true;
        Context keyguardManagerContext = getKeyguardManagerContext();
        int i = Settings.System.getInt(this.mContext.getContentResolver(), "festivel", 0);
        if (DEBUG) {
            Log.d(TAG, "setKeyguardWallpaper isFestivalDay = " + i);
            Log.d(TAG, "setKeyguardWallpaper isFestival = " + z);
        }
        if (i == 0) {
            if (z) {
                backupWallpaperFile();
            }
        } else if (!z) {
            deleteWallpaperFile(KEYGUARDWALLPAPER_BACKUP);
        }
        Settings.System.putInt(this.mContext.getContentResolver(), "festivel", z ? 1 : 0);
        FileOutputStream fileOutputStreamOpenFileOutput = null;
        File filesDir = keyguardManagerContext != null ? keyguardManagerContext.getFilesDir() : null;
        if (DEBUG) {
            Log.d(TAG, "setKeyguardWallpaper file = " + filesDir);
        }
        if (filesDir == null) {
            return;
        }
        try {
            fileInputStream = new FileInputStream(str);
            try {
                try {
                    fileOutputStreamOpenFileOutput = keyguardManagerContext.openFileOutput(KEYGUARDWALLPAPER, 7);
                    BaseUtils.copyFile(fileInputStream, fileOutputStreamOpenFileOutput);
                    if (fileOutputStreamOpenFileOutput != null) {
                        try {
                            fileOutputStreamOpenFileOutput.close();
                        } catch (Exception unused) {
                            Log.e(TAG, "setKeyguardWallpaper Exception");
                        }
                    }
                    fileInputStream.close();
                } catch (Throwable th) {
                    th = th;
                    if (fileOutputStreamOpenFileOutput != null) {
                        try {
                            fileOutputStreamOpenFileOutput.close();
                            if (fileInputStream != null) {
                                fileInputStream.close();
                            }
                        } catch (Exception unused2) {
                            Log.e(TAG, "setKeyguardWallpaper Exception");
                            throw th;
                        }
                    } else if (fileInputStream != null) {
                        fileInputStream.close();
                    }
                    throw th;
                }
            } catch (Exception unused3) {
                Log.e(TAG, "setKeyguardWallpaper Exception");
                if (fileOutputStreamOpenFileOutput != null) {
                    try {
                        fileOutputStreamOpenFileOutput.close();
                        if (fileInputStream != null) {
                            fileInputStream.close();
                        }
                    } catch (Exception unused4) {
                        Log.e(TAG, "setKeyguardWallpaper Exception");
                        z2 = false;
                        if (DEBUG) {
                            Log.d(TAG, "setKeyguardWallpaper isSucess  = " + z2);
                        }
                        if (z2) {
                            updateWallpaperName(keyguardManagerContext, str2);
                            this.mContext.sendBroadcast(new Intent(OPPO_KEGUARD_WALLPAPER_CHANGED));
                        }
                    }
                } else if (fileInputStream != null) {
                    fileInputStream.close();
                }
                z2 = false;
            }
        } catch (Exception unused5) {
            fileInputStream = null;
        } catch (Throwable th2) {
            th = th2;
            fileInputStream = null;
            if (fileOutputStreamOpenFileOutput != null) {
                fileOutputStreamOpenFileOutput.close();
                if (fileInputStream != null) {
                    fileInputStream.close();
                }
            } else if (fileInputStream != null) {
                fileInputStream.close();
            }
            throw th;
        }
        if (DEBUG) {
            Log.d(TAG, "setKeyguardWallpaper isSucess  = " + z2);
        }
        if (z2) {
            updateWallpaperName(keyguardManagerContext, str2);
            this.mContext.sendBroadcast(new Intent(OPPO_KEGUARD_WALLPAPER_CHANGED));
        }
    }

    private void updateWallpaperName(Context context, String str) {
        if (DEBUG) {
            Log.d(TAG, "updateWallpaperName wallpaperName = " + str);
        }
        if (str != null) {
            Settings.System.putString(this.mContext.getContentResolver(), "currentwallpaper", str);
        }
    }

    public void restoreNormalWallpaper() {
        int i = Settings.System.getInt(this.mContext.getContentResolver(), "festivel", 0);
        if (DEBUG) {
            Log.d(TAG, "restoreNormalWallpaper isFestvalDay = " + i);
        }
        if (1 == i && restoreWallpaperFile()) {
            this.mContext.sendBroadcast(new Intent(OPPO_KEGUARD_WALLPAPER_CHANGED));
        }
    }

    /* JADX WARN: Code duplicated, block: B:27:0x007e A[Catch: Exception -> 0x0082, PHI: r3 r7
  0x007e: PHI (r3v6 java.io.FileOutputStream) = (r3v5 java.io.FileOutputStream), (r3v7 java.io.FileOutputStream) binds: [B:26:0x007c, B:34:0x0092] A[DONT_GENERATE, DONT_INLINE]
  0x007e: PHI (r7v9 ??) = (r7v8 ??), (r7v10 ??) binds: [B:26:0x007c, B:34:0x0092] A[DONT_GENERATE, DONT_INLINE], TRY_LEAVE, TryCatch #8 {Exception -> 0x0082, blocks: (B:25:0x0079, B:27:0x007e, B:33:0x008f), top: B:50:0x002e }] */
    /* JADX WARN: Code duplicated, block: B:41:0x009e A[Catch: Exception -> 0x00a2, TRY_LEAVE, TryCatch #7 {Exception -> 0x00a2, blocks: (B:39:0x0099, B:41:0x009e), top: B:52:0x0099 }] */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r7v1 */
    /* JADX WARN: Type inference failed for: r7v10 */
    /* JADX WARN: Type inference failed for: r7v11, types: [java.io.FileInputStream, java.io.InputStream] */
    /* JADX WARN: Type inference failed for: r7v12, types: [java.lang.String] */
    /* JADX WARN: Type inference failed for: r7v2 */
    /* JADX WARN: Type inference failed for: r7v3, types: [java.io.FileInputStream] */
    /* JADX WARN: Type inference failed for: r7v4 */
    /* JADX WARN: Type inference failed for: r7v5 */
    /* JADX WARN: Type inference failed for: r7v6 */
    /* JADX WARN: Type inference failed for: r7v7 */
    /* JADX WARN: Type inference failed for: r7v8 */
    /* JADX WARN: Type inference failed for: r7v9, types: [java.io.FileInputStream] */
    private boolean restoreWallpaperFile() throws Throwable {
        ?? fileInputStream;
        Context keyguardManagerContext = getKeyguardManagerContext();
        FileOutputStream fileOutputStreamOpenFileOutput = null;
        File filesDir = keyguardManagerContext != null ? keyguardManagerContext.getFilesDir() : null;
        if (DEBUG) {
            StringBuilder sb = new StringBuilder();
            fileInputStream = "restoreWallpaper file = ";
            sb.append("restoreWallpaper file = ");
            sb.append(filesDir);
            Log.d(TAG, sb.toString());
        }
        boolean z = false;
        try {
            try {
                if (filesDir != null) {
                    try {
                        fileInputStream = new FileInputStream(filesDir + "/" + KEYGUARDWALLPAPER_BACKUP);
                        try {
                            fileOutputStreamOpenFileOutput = keyguardManagerContext.openFileOutput(KEYGUARDWALLPAPER, 7);
                            BaseUtils.copyFile(fileInputStream, fileOutputStreamOpenFileOutput);
                            deleteWallpaperFile(KEYGUARDWALLPAPER_BACKUP);
                            Settings.System.putInt(this.mContext.getContentResolver(), "festivel", 0);
                            if (fileOutputStreamOpenFileOutput != null) {
                                try {
                                    fileOutputStreamOpenFileOutput.close();
                                } catch (Exception unused) {
                                    Log.e(TAG, "restoreWallpaperFile Exception");
                                }
                            }
                            fileInputStream.close();
                            z = true;
                        } catch (IOException unused2) {
                            Log.e(TAG, "restoreWallpaperFile IOException");
                            if (fileOutputStreamOpenFileOutput != null) {
                                fileOutputStreamOpenFileOutput.close();
                            }
                            if (fileInputStream != 0) {
                                fileInputStream.close();
                            }
                        } catch (Exception unused3) {
                            Log.e(TAG, "restoreWallpaperFile Exception");
                            if (fileOutputStreamOpenFileOutput != null) {
                                fileOutputStreamOpenFileOutput.close();
                            }
                            if (fileInputStream != 0) {
                                fileInputStream.close();
                            }
                        }
                    } catch (IOException unused4) {
                        fileInputStream = 0;
                    } catch (Exception unused5) {
                        fileInputStream = 0;
                    } catch (Throwable th) {
                        th = th;
                        fileInputStream = 0;
                        if (fileOutputStreamOpenFileOutput != null) {
                            try {
                                fileOutputStreamOpenFileOutput.close();
                                if (fileInputStream != 0) {
                                    fileInputStream.close();
                                }
                            } catch (Exception unused6) {
                                Log.e(TAG, "restoreWallpaperFile Exception");
                                throw th;
                            }
                        } else if (fileInputStream != 0) {
                            fileInputStream.close();
                        }
                        throw th;
                    }
                }
            } catch (Exception unused7) {
                Log.e(TAG, "restoreWallpaperFile Exception");
            }
            return z;
        } catch (Throwable th2) {
            th = th2;
        }
    }

    /* JADX WARN: Code duplicated, block: B:27:0x006e A[Catch: Exception -> 0x0072, PHI: r1 r5
  0x006e: PHI (r1v6 java.io.FileOutputStream) = (r1v5 java.io.FileOutputStream), (r1v7 java.io.FileOutputStream) binds: [B:26:0x006c, B:34:0x0081] A[DONT_GENERATE, DONT_INLINE]
  0x006e: PHI (r5v9 ??) = (r5v8 ??), (r5v10 ??) binds: [B:26:0x006c, B:34:0x0081] A[DONT_GENERATE, DONT_INLINE], TRY_LEAVE, TryCatch #7 {Exception -> 0x0072, blocks: (B:25:0x0069, B:27:0x006e, B:33:0x007e), top: B:50:0x002a }] */
    /* JADX WARN: Code duplicated, block: B:41:0x008d A[Catch: Exception -> 0x0091, TRY_LEAVE, TryCatch #8 {Exception -> 0x0091, blocks: (B:39:0x0088, B:41:0x008d), top: B:53:0x0088 }] */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r5v1 */
    /* JADX WARN: Type inference failed for: r5v10 */
    /* JADX WARN: Type inference failed for: r5v11, types: [java.io.FileInputStream, java.io.InputStream] */
    /* JADX WARN: Type inference failed for: r5v12, types: [java.lang.String] */
    /* JADX WARN: Type inference failed for: r5v2 */
    /* JADX WARN: Type inference failed for: r5v3, types: [java.io.FileInputStream] */
    /* JADX WARN: Type inference failed for: r5v4 */
    /* JADX WARN: Type inference failed for: r5v5 */
    /* JADX WARN: Type inference failed for: r5v6 */
    /* JADX WARN: Type inference failed for: r5v7 */
    /* JADX WARN: Type inference failed for: r5v8 */
    /* JADX WARN: Type inference failed for: r5v9, types: [java.io.FileInputStream] */
    private boolean backupWallpaperFile() throws Throwable {
        ?? fileInputStream;
        Context keyguardManagerContext = getKeyguardManagerContext();
        FileOutputStream fileOutputStreamOpenFileOutput = null;
        File filesDir = keyguardManagerContext != null ? keyguardManagerContext.getFilesDir() : null;
        if (DEBUG) {
            StringBuilder sb = new StringBuilder();
            fileInputStream = "backupWallpaperFile file = ";
            sb.append("backupWallpaperFile file = ");
            sb.append(filesDir);
            Log.d(TAG, sb.toString());
        }
        boolean z = false;
        try {
            try {
                if (filesDir != null) {
                    try {
                        fileInputStream = new FileInputStream(filesDir + "/" + KEYGUARDWALLPAPER);
                        try {
                            fileOutputStreamOpenFileOutput = keyguardManagerContext.openFileOutput(KEYGUARDWALLPAPER_BACKUP, 7);
                            BaseUtils.copyFile(fileInputStream, fileOutputStreamOpenFileOutput);
                            if (fileOutputStreamOpenFileOutput != null) {
                                try {
                                    fileOutputStreamOpenFileOutput.close();
                                } catch (Exception unused) {
                                    Log.e(TAG, "backupWallpaperFile Exception");
                                }
                            }
                            fileInputStream.close();
                            z = true;
                        } catch (IOException unused2) {
                            Log.e(TAG, "backupWallpaperFile IOException");
                            if (fileOutputStreamOpenFileOutput != null) {
                                fileOutputStreamOpenFileOutput.close();
                            }
                            if (fileInputStream != 0) {
                                fileInputStream.close();
                            }
                        } catch (Exception unused3) {
                            Log.e(TAG, "backupWallpaperFile Exception");
                            if (fileOutputStreamOpenFileOutput != null) {
                                fileOutputStreamOpenFileOutput.close();
                            }
                            if (fileInputStream != 0) {
                                fileInputStream.close();
                            }
                        }
                    } catch (IOException unused4) {
                        fileInputStream = 0;
                    } catch (Exception unused5) {
                        fileInputStream = 0;
                    } catch (Throwable th) {
                        th = th;
                        fileInputStream = 0;
                        if (fileOutputStreamOpenFileOutput != null) {
                            try {
                                fileOutputStreamOpenFileOutput.close();
                                if (fileInputStream != 0) {
                                    fileInputStream.close();
                                }
                            } catch (Exception unused6) {
                                Log.e(TAG, "backupWallpaperFile Exception");
                                throw th;
                            }
                        } else if (fileInputStream != 0) {
                            fileInputStream.close();
                        }
                        throw th;
                    }
                }
            } catch (Exception unused7) {
                Log.e(TAG, "backupWallpaperFile Exception");
            }
            return z;
        } catch (Throwable th2) {
            th = th2;
        }
    }

    private boolean deleteWallpaperFile(String str) throws Throwable {
        Context keyguardManagerContext = getKeyguardManagerContext();
        FileOutputStream fileOutputStream = null;
        File filesDir = keyguardManagerContext != null ? keyguardManagerContext.getFilesDir() : null;
        if (DEBUG) {
            Log.d(TAG, "deleteWallpaperFile file = " + filesDir + " f = " + str);
        }
        if (filesDir == null) {
            return false;
        }
        try {
            try {
                FileOutputStream fileOutputStreamOpenFileOutput = keyguardManagerContext.openFileOutput(str, 7);
                try {
                    fileOutputStreamOpenFileOutput.write((byte[]) null);
                    if (fileOutputStreamOpenFileOutput != null) {
                        try {
                            fileOutputStreamOpenFileOutput.close();
                        } catch (Exception unused) {
                            Log.e(TAG, "deleteWallpaperFile Exception");
                        }
                    }
                    return true;
                } catch (Exception unused2) {
                    fileOutputStream = fileOutputStreamOpenFileOutput;
                    Log.e(TAG, "deleteWallpaperFile Exception");
                    if (fileOutputStream == null) {
                        return false;
                    }
                    try {
                        fileOutputStream.close();
                        return false;
                    } catch (Exception unused3) {
                        Log.e(TAG, "deleteWallpaperFile Exception");
                        return false;
                    }
                } catch (Throwable th) {
                    th = th;
                    fileOutputStream = fileOutputStreamOpenFileOutput;
                    if (fileOutputStream != null) {
                        try {
                            fileOutputStream.close();
                        } catch (Exception unused4) {
                            Log.e(TAG, "deleteWallpaperFile Exception");
                        }
                    }
                    throw th;
                }
            } catch (Throwable th2) {
                th = th2;
            }
        } catch (Exception unused5) {
        }
    }

    private Context getKeyguardManagerContext() {
        Context remoteContext = BaseUtils.getRemoteContext(this.mContext, KEYGUARD_MANAGE_PKG_NAME);
        return remoteContext == null ? BaseUtils.getRemoteContext(this.mContext, "com.android.keyguard") : remoteContext;
    }

    public void setDesktopWallpaper(Context context, Bitmap bitmap) throws Throwable {
        StringBuilder sb;
        File fileStreamPath = context.getFileStreamPath(WALLPAPER_TEMP_NAME_DESKTOP);
        FileInputStream fileInputStream = null;
        try {
            try {
                ImageProcess.saveBitmap(bitmap, fileStreamPath.getPath());
                FileInputStream fileInputStream2 = new FileInputStream(fileStreamPath.getPath());
                try {
                    this.mWallpaperManager.setStream(fileInputStream2);
                    if (fileStreamPath != null && fileStreamPath.exists()) {
                        fileStreamPath.delete();
                    }
                    try {
                        fileInputStream2.close();
                    } catch (IOException e) {
                        e = e;
                        sb = new StringBuilder();
                        sb.append("setDesktopWallpaper ex = ");
                        sb.append(e);
                        Log.d(TAG, sb.toString());
                    }
                } catch (Exception e2) {
                    e = e2;
                    fileInputStream = fileInputStream2;
                    Log.d(TAG, "setDesktopWallpaper e = " + e);
                    if (fileStreamPath != null && fileStreamPath.exists()) {
                        fileStreamPath.delete();
                    }
                    if (fileInputStream != null) {
                        try {
                            fileInputStream.close();
                        } catch (IOException e3) {
                            e = e3;
                            sb = new StringBuilder();
                            sb.append("setDesktopWallpaper ex = ");
                            sb.append(e);
                            Log.d(TAG, sb.toString());
                        }
                    }
                } catch (Throwable th) {
                    th = th;
                    fileInputStream = fileInputStream2;
                    if (fileStreamPath != null && fileStreamPath.exists()) {
                        fileStreamPath.delete();
                    }
                    if (fileInputStream != null) {
                        try {
                            fileInputStream.close();
                        } catch (IOException e4) {
                            Log.d(TAG, "setDesktopWallpaper ex = " + e4);
                        }
                    }
                    throw th;
                }
            } catch (Throwable th2) {
                th = th2;
            }
        } catch (Exception e5) {
            e = e5;
        }
    }

    private void setWallpaper(Context context, Bitmap bitmap, int i) throws Throwable {
        boolean z = true;
        if (i != 1 && i != 2) {
            Log.w(TAG, "setWallpaper,which wallpaper is not available. which = " + i);
            return;
        }
        File fileStreamPath = context.getFileStreamPath(WALLPAPER_TEMP_NAME_KEYGUARD);
        FileInputStream fileInputStream = null;
        try {
            try {
                ImageProcess.saveBitmap(bitmap, fileStreamPath.getPath());
                FileInputStream fileInputStream2 = new FileInputStream(fileStreamPath.getPath());
                try {
                    this.mWallpaperManager.setStream(fileInputStream2, null, true, i);
                    if (fileStreamPath != null && fileStreamPath.exists()) {
                        fileStreamPath.delete();
                    }
                    try {
                        fileInputStream2.close();
                    } catch (IOException e) {
                        Log.e(TAG, "setWallpaper ex = " + e);
                    }
                } catch (IOException e2) {
                    e = e2;
                    fileInputStream = fileInputStream2;
                    Log.e(TAG, "setWallpaper e = " + e);
                    if (fileStreamPath != null && fileStreamPath.exists()) {
                        fileStreamPath.delete();
                    }
                    if (fileInputStream != null) {
                        try {
                            fileInputStream.close();
                        } catch (IOException e3) {
                            Log.e(TAG, "setWallpaper ex = " + e3);
                        }
                    }
                    z = false;
                } catch (Throwable th) {
                    th = th;
                    fileInputStream = fileInputStream2;
                    if (fileStreamPath != null && fileStreamPath.exists()) {
                        fileStreamPath.delete();
                    }
                    if (fileInputStream != null) {
                        try {
                            fileInputStream.close();
                        } catch (IOException e4) {
                            Log.e(TAG, "setWallpaper ex = " + e4);
                        }
                    }
                    throw th;
                }
            } catch (Throwable th2) {
                th = th2;
            }
        } catch (IOException e5) {
            e = e5;
        }
        if (z && i == 2) {
            updateWallpaperName(context, UNOFFICIAL_WALLPAPER);
        }
    }

    /* JADX WARN: Code duplicated, block: B:27:0x0083  */
    /* JADX WARN: Code duplicated, block: B:29:0x0087  */
    /* JADX WARN: Code duplicated, block: B:30:0x008a  */
    /* JADX WARN: Code duplicated, block: B:33:0x008f  */
    /* JADX WARN: Instruction removed from duplicated block: B:33:0x008f, please report this as an issue */
    public void setWallpaperName(WallpaperType wallpaperType, String str) {
        String str2;
        if (DEBUG) {
            Log.d(TAG, "setWallpaperName. wallpaperType = " + wallpaperType + " , wallpaperName = " + str);
        }
        boolean zIsEmpty = TextUtils.isEmpty(str);
        String str3 = WALLPAPER_IGNORE;
        if (zIsEmpty) {
            Log.w(TAG, "setWallpaperName. wallpaperName is empty!");
            str = WALLPAPER_IGNORE;
        }
        if (str.contains(";")) {
            Log.w(TAG, "setWallpaperName. wallpaperName contains ;!");
            str = WALLPAPER_IGNORE;
        }
        ContentResolver contentResolver = this.mContext.getContentResolver();
        String string = Settings.System.getString(contentResolver, KEY_WALLPAPER_SET);
        if (DEBUG) {
            Log.d(TAG, "setWallpaperName. currentSettingString = " + string);
        }
        if (string != null) {
            String[] strArrSplit = string.split(";");
            if (strArrSplit != null && strArrSplit.length == 2) {
                str3 = strArrSplit[0];
                str2 = strArrSplit[1];
            }
            if (wallpaperType != WallpaperType.DESKTOP) {
                if (wallpaperType == WallpaperType.KEYGUARD) {
                    str2 = str;
                    str = str3;
                } else {
                    str2 = str;
                }
            }
            if (DEBUG) {
                Log.d(TAG, "setWallpaperName. newDesktopWallpaper = " + str + " , newKeyguardWallpaper = " + str2);
            }
            Settings.System.putString(contentResolver, KEY_WALLPAPER_SET, str + ";" + str2);
        }
        str3 = WALLPAPER_DEFAULT;
        str2 = str3;
        if (wallpaperType != WallpaperType.DESKTOP) {
            if (wallpaperType == WallpaperType.KEYGUARD) {
                str2 = str;
                str = str3;
            } else {
                str2 = str;
            }
        }
        if (DEBUG) {
            Log.d(TAG, "setWallpaperName. newDesktopWallpaper = " + str + " , newKeyguardWallpaper = " + str2);
        }
        Settings.System.putString(contentResolver, KEY_WALLPAPER_SET, str + ";" + str2);
    }

    public Rect getKeyguardColorableTextPositionRect() {
        Context keyguardManagerContext = getKeyguardManagerContext();
        int remoteDimensionRes = BaseUtils.getRemoteDimensionRes(keyguardManagerContext, "clock_view_margin_top");
        int remoteDimensionRes2 = BaseUtils.getRemoteDimensionRes(keyguardManagerContext, "clock_view_margin_left");
        return new Rect(remoteDimensionRes2, remoteDimensionRes, BaseUtils.getRemoteDimensionRes(keyguardManagerContext, "clock_time_width_limit") + remoteDimensionRes2, ((int) (BaseUtils.getRemoteDimensionRes(keyguardManagerContext, "clock_time_height_limit") * 1.5f)) + remoteDimensionRes);
    }

    public ViewGroup getTimeDateRootView() {
        ViewGroup viewGroup = null;
        try {
            Context keyguardManagerContext = getKeyguardManagerContext();
            LayoutInflater layoutInflater = (LayoutInflater) keyguardManagerContext.getSystemService("layout_inflater");
            int identifier = keyguardManagerContext.getResources().getIdentifier(TIME_DATE_ROOT_LAYOUT_NAME, "layout", keyguardManagerContext.getPackageName());
            if (identifier <= 0) {
                return null;
            }
            ViewGroup viewGroup2 = (ViewGroup) layoutInflater.inflate(identifier, (ViewGroup) null);
            try {
                hideTagView(viewGroup2, TAG_AMPM);
                return viewGroup2;
            } catch (Exception e) {
                e = e;
                viewGroup = viewGroup2;
            }
        } catch (Exception e2) {
            e = e2;
        }
        Log.d(TAG, "getTimeDateRootView e = " + e);
        return viewGroup;
    }

    private void hideTagView(View view, String str) {
        TextView tagView = getTagView(view, str);
        if (tagView != null) {
            tagView.setVisibility(8);
        }
    }

    public TextView getTagView(View view, String str) {
        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            int childCount = viewGroup.getChildCount();
            for (int i = 0; i < childCount; i++) {
                TextView tagView = getTagView(viewGroup.getChildAt(i), str);
                if (tagView != null) {
                    return tagView;
                }
            }
            return null;
        }
        if ((view instanceof TextView) && str != null && str.equals(view.getTag())) {
            return (TextView) view;
        }
        return null;
    }
}
