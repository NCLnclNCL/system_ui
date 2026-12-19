package com.coloros.wallpapersetter;

import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.os.SystemProperties;
import android.provider.Settings;
import android.util.Log;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

/* JADX INFO: loaded from: classes2.dex */
public class BaseUtils {
    public static final boolean DEBUG = SystemProperties.getBoolean("persist.sys.assert.panic", false);
    public static final String HEAD_TAG = "WS.";
    private static final String TAG = "WS.BaseUtils";

    static Context getRemoteContext(Context context, String str) {
        try {
            return context.createPackageContext(str, 7);
        } catch (PackageManager.NameNotFoundException e) {
            Log.e(TAG, "getRemoteContext NameNotFoundException = " + e);
            if (DEBUG) {
                e.printStackTrace();
            }
            return null;
        }
    }

    static int getRemoteIntegerRes(Context context, String str) {
        if (context == null) {
            return -1;
        }
        Resources resources = context.getResources();
        int identifier = resources.getIdentifier(str, "integer", context.getPackageName());
        if (DEBUG) {
            Log.d(TAG, "getRemoteIntegerRes, resName = " + str + ", resID = " + identifier);
        }
        if (identifier != 0) {
            return resources.getInteger(identifier);
        }
        return -1;
    }

    static int getRemoteDimensionRes(Context context, String str) {
        if (context == null) {
            return -1;
        }
        Resources resources = context.getResources();
        int identifier = resources.getIdentifier(str, "dimen", context.getPackageName());
        if (DEBUG) {
            Log.d(TAG, "getRemoteDimensionRes, resName = " + str + ", resID = " + identifier);
        }
        if (identifier != 0) {
            return (int) resources.getDimension(identifier);
        }
        return -1;
    }

    static void copyFile(InputStream inputStream, FileOutputStream fileOutputStream) throws IOException {
        byte[] bArr = new byte[32768];
        int i = inputStream.read(bArr);
        if (DEBUG) {
            Log.d(TAG, "copyFile start amt = " + i);
        }
        if (i <= 0) {
            Log.w(TAG, "copyFile not process because no files");
        }
        while (i > 0) {
            fileOutputStream.write(bArr, 0, i);
            i = inputStream.read(bArr);
        }
        if (DEBUG) {
            Log.d(TAG, "copyFile amt end");
        }
    }

    static int getSystemIntSettings(Context context, String str, int i) {
        try {
            return Settings.System.getInt(context.getContentResolver(), str);
        } catch (Settings.SettingNotFoundException unused) {
            return i;
        }
    }

    static void putSystemIntSettings(Context context, String str, int i) {
        Settings.System.putInt(context.getContentResolver(), str, i);
    }

    static void writeFile(String str, String str2) throws Throwable {
        FileOutputStream fileOutputStream = null;
        try {
            try {
                FileOutputStream fileOutputStream2 = new FileOutputStream(str);
                try {
                    fileOutputStream2.write(str2.getBytes("utf-8"));
                    try {
                        fileOutputStream2.close();
                    } catch (Exception e) {
                        e = e;
                        Log.e(TAG, "writeFile finally catch Exception = " + e);
                        if (!DEBUG) {
                            return;
                        }
                        e.printStackTrace();
                    }
                } catch (Exception e2) {
                    e = e2;
                    fileOutputStream = fileOutputStream2;
                    Log.e(TAG, "writeFile catch Exception = " + e);
                    if (DEBUG) {
                        e.printStackTrace();
                    }
                    if (fileOutputStream != null) {
                        try {
                            fileOutputStream.close();
                        } catch (Exception e3) {
                            e = e3;
                            Log.e(TAG, "writeFile finally catch Exception = " + e);
                            if (!DEBUG) {
                                return;
                            }
                            e.printStackTrace();
                        }
                    }
                } catch (Throwable th) {
                    th = th;
                    fileOutputStream = fileOutputStream2;
                    if (fileOutputStream != null) {
                        try {
                            fileOutputStream.close();
                        } catch (Exception e4) {
                            Log.e(TAG, "writeFile finally catch Exception = " + e4);
                            if (DEBUG) {
                                e4.printStackTrace();
                            }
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

    /* JADX WARN: Code duplicated, block: B:19:0x0059 A[PHI: r8
  0x0059: PHI (r8v9 'e' java.lang.Exception) = (r8v8 'e' java.lang.Exception), (r8v14 'e' java.lang.Exception) binds: [B:35:0x009d, B:18:0x0057] A[DONT_GENERATE, DONT_INLINE]] */
    public static String readFile(String str) throws Throwable {
        File file = new File(str);
        FileInputStream fileInputStream = null;
        if (!file.exists() || file.length() == 0) {
            return null;
        }
        int length = (int) file.length();
        StringBuffer stringBuffer = new StringBuffer();
        try {
            try {
                FileInputStream fileInputStream2 = new FileInputStream(file);
                try {
                    byte[] bArr = new byte[length];
                    while (fileInputStream2.read(bArr) != -1) {
                        stringBuffer.append(new String(bArr));
                    }
                    try {
                        fileInputStream2.close();
                    } catch (Exception e) {
                        e = e;
                        Log.e(TAG, "readFile finally colse catch exception = " + e);
                        if (DEBUG) {
                            e.printStackTrace();
                        }
                    }
                } catch (Exception e2) {
                    e = e2;
                    fileInputStream = fileInputStream2;
                    Log.e(TAG, "readFile catch exception = " + e);
                    if (DEBUG) {
                        e.printStackTrace();
                    }
                    if (fileInputStream != null) {
                        try {
                            fileInputStream.close();
                        } catch (Exception e3) {
                            e = e3;
                            Log.e(TAG, "readFile finally colse catch exception = " + e);
                            if (DEBUG) {
                                e.printStackTrace();
                            }
                        }
                    }
                } catch (Throwable th) {
                    th = th;
                    fileInputStream = fileInputStream2;
                    if (fileInputStream != null) {
                        try {
                            fileInputStream.close();
                        } catch (Exception e4) {
                            Log.e(TAG, "readFile finally colse catch exception = " + e4);
                            if (DEBUG) {
                                e4.printStackTrace();
                            }
                        }
                    }
                    throw th;
                }
            } catch (Exception e5) {
                e = e5;
            }
            return stringBuffer.toString();
        } catch (Throwable th2) {
            th = th2;
        }
    }
}
