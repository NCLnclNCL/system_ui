package com.coloros.systemui.keyguard.util;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.text.TextUtils;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;

/* JADX INFO: loaded from: classes2.dex */
public class FileUtils {
    private static final String TAG = "FileUtils";

    public static boolean canRead(String str) {
        if (TextUtils.isEmpty(str)) {
            KgdLogUtil.normal("FileUtils", "canRead, path is null, return false.");
            return false;
        }
        try {
            return new File(str).canRead();
        } catch (Exception e) {
            KgdLogUtil.wraning("FileUtils", "canRead : e = " + e);
            return false;
        }
    }

    public static Bitmap getBitmapFromFile(Resources resources, int i, BitmapFactory.Options options) {
        if (resources == null || i == 0) {
            return null;
        }
        try {
            return BitmapFactory.decodeResource(resources, i, options);
        } catch (Exception e) {
            KgdLogUtil.normal("FileUtils", "getBitmapFromFile e = " + e.getMessage());
            return null;
        }
    }

    public static Bitmap getBitmapFromFileDescriptor(ParcelFileDescriptor parcelFileDescriptor, BitmapFactory.Options options) {
        if (parcelFileDescriptor != null) {
            return BitmapFactory.decodeFileDescriptor(parcelFileDescriptor.getFileDescriptor(), null, options);
        }
        return null;
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r8v25, types: [android.os.ParcelFileDescriptor] */
    /* JADX WARN: Type inference failed for: r8v6 */
    public static Bitmap getBitmapFromUri(Context context, Uri uri, BitmapFactory.Options options) throws Throwable {
        FileInputStream fileInputStream;
        FileInputStream fileInputStream2;
        StringBuilder sb;
        if (context == 0) {
            KgdLogUtil.normal("FileUtils", "getBitmapFromUri, context is null and return null");
            return null;
        }
        try {
            if (uri == null) {
                KgdLogUtil.normal("FileUtils", "getBitmapFromUri, uri is null and return null");
                return null;
            }
            try {
                context = context.getContentResolver().openFileDescriptor(uri, "r");
                if (context == 0) {
                    if (context != 0) {
                        try {
                            context.close();
                        } catch (IOException e) {
                            KgdLogUtil.wraning("FileUtils", "getBitmapFromUri, close ParcelFileDescriptor; exception " + e);
                        }
                    }
                    return null;
                }
                try {
                    fileInputStream2 = new FileInputStream(context.getFileDescriptor());
                    try {
                        Bitmap bitmapDecodeStream = BitmapFactory.decodeStream(fileInputStream2, null, options);
                        if (context != 0) {
                            try {
                                context.close();
                            } catch (IOException e2) {
                                KgdLogUtil.wraning("FileUtils", "getBitmapFromUri, close ParcelFileDescriptor; exception " + e2);
                            }
                        }
                        try {
                            fileInputStream2.close();
                        } catch (IOException e3) {
                            KgdLogUtil.wraning("FileUtils", "getBitmapFromUri, close FileInputStream; exception " + e3);
                        }
                        return bitmapDecodeStream;
                    } catch (FileNotFoundException e4) {
                        e = e4;
                        KgdLogUtil.wraning("FileUtils", "getBitmapFromUri, couldn't open pictorial " + uri + "; " + e);
                        if (context != 0) {
                            try {
                                context.close();
                            } catch (IOException e5) {
                                KgdLogUtil.wraning("FileUtils", "getBitmapFromUri, close ParcelFileDescriptor; exception " + e5);
                            }
                        }
                        if (fileInputStream2 != null) {
                            try {
                                fileInputStream2.close();
                            } catch (IOException e6) {
                                e = e6;
                                sb = new StringBuilder();
                                sb.append("getBitmapFromUri, close FileInputStream; exception ");
                                sb.append(e);
                                KgdLogUtil.wraning("FileUtils", sb.toString());
                            }
                        }
                        return null;
                    } catch (Exception e7) {
                        e = e7;
                        KgdLogUtil.wraning("FileUtils", "getBitmapFromUri, exception when get " + uri + "; " + e);
                        if (context != 0) {
                            try {
                                context.close();
                            } catch (IOException e8) {
                                KgdLogUtil.wraning("FileUtils", "getBitmapFromUri, close ParcelFileDescriptor; exception " + e8);
                            }
                        }
                        if (fileInputStream2 != null) {
                            try {
                                fileInputStream2.close();
                            } catch (IOException e9) {
                                e = e9;
                                sb = new StringBuilder();
                                sb.append("getBitmapFromUri, close FileInputStream; exception ");
                                sb.append(e);
                                KgdLogUtil.wraning("FileUtils", sb.toString());
                            }
                        }
                        return null;
                    } catch (OutOfMemoryError e10) {
                        e = e10;
                        KgdLogUtil.wraning("FileUtils", "getBitmapFromUri, failed to allocate memory for pictorial " + uri + "; " + e);
                        if (context != 0) {
                            try {
                                context.close();
                            } catch (IOException e11) {
                                KgdLogUtil.wraning("FileUtils", "getBitmapFromUri, close ParcelFileDescriptor; exception " + e11);
                            }
                        }
                        if (fileInputStream2 != null) {
                            try {
                                fileInputStream2.close();
                            } catch (IOException e12) {
                                e = e12;
                                sb = new StringBuilder();
                                sb.append("getBitmapFromUri, close FileInputStream; exception ");
                                sb.append(e);
                                KgdLogUtil.wraning("FileUtils", sb.toString());
                            }
                        }
                        return null;
                    }
                } catch (FileNotFoundException e13) {
                    e = e13;
                    fileInputStream2 = null;
                } catch (Exception e14) {
                    e = e14;
                    fileInputStream2 = null;
                } catch (OutOfMemoryError e15) {
                    e = e15;
                    fileInputStream2 = null;
                } catch (Throwable th) {
                    th = th;
                    fileInputStream = null;
                    if (context != 0) {
                        try {
                            context.close();
                        } catch (IOException e16) {
                            KgdLogUtil.wraning("FileUtils", "getBitmapFromUri, close ParcelFileDescriptor; exception " + e16);
                        }
                    }
                    if (fileInputStream == null) {
                        throw th;
                    }
                    try {
                        fileInputStream.close();
                        throw th;
                    } catch (IOException e17) {
                        KgdLogUtil.wraning("FileUtils", "getBitmapFromUri, close FileInputStream; exception " + e17);
                        throw th;
                    }
                }
            } catch (FileNotFoundException e18) {
                e = e18;
                context = 0;
                fileInputStream2 = null;
            } catch (Exception e19) {
                e = e19;
                context = 0;
                fileInputStream2 = null;
            } catch (OutOfMemoryError e20) {
                e = e20;
                context = 0;
                fileInputStream2 = null;
            } catch (Throwable th2) {
                th = th2;
                context = 0;
                fileInputStream = null;
            }
        } catch (Throwable th3) {
            th = th3;
        }
    }
}
