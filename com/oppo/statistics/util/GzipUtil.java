package com.oppo.statistics.util;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/* JADX INFO: loaded from: classes.dex */
public class GzipUtil {
    private static final int IO_BUF_SIZE = 1024;

    public static byte[] compress(String str) throws Throwable {
        GZIPOutputStream gZIPOutputStream;
        Throwable th;
        IOException e;
        if (str == null || str.length() == 0) {
            return "".getBytes();
        }
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(str.getBytes());
        try {
            try {
                gZIPOutputStream = new GZIPOutputStream(byteArrayOutputStream);
                try {
                    try {
                        byte[] bArr = new byte[1024];
                        while (true) {
                            int i = byteArrayInputStream.read(bArr);
                            if (i <= 0) {
                                break;
                            }
                            gZIPOutputStream.write(bArr, 0, i);
                            gZIPOutputStream.flush();
                        }
                        byteArrayInputStream.close();
                        gZIPOutputStream.close();
                        byteArrayOutputStream.close();
                    } catch (Throwable th2) {
                        th = th2;
                        try {
                            byteArrayInputStream.close();
                            gZIPOutputStream.close();
                            byteArrayOutputStream.close();
                        } catch (IOException e2) {
                            e2.printStackTrace();
                        }
                        throw th;
                    }
                } catch (IOException e3) {
                    e = e3;
                    LogUtil.e(e);
                    byteArrayInputStream.close();
                    gZIPOutputStream.close();
                    byteArrayOutputStream.close();
                }
            } catch (IOException e4) {
                gZIPOutputStream = null;
                e = e4;
            } catch (Throwable th3) {
                gZIPOutputStream = null;
                th = th3;
                byteArrayInputStream.close();
                gZIPOutputStream.close();
                byteArrayOutputStream.close();
                throw th;
            }
        } catch (IOException e5) {
            e5.printStackTrace();
        }
        return byteArrayOutputStream.toByteArray();
    }

    public static String uncompress(byte[] bArr) throws Throwable {
        GZIPInputStream gZIPInputStream;
        IOException e;
        if (bArr == null || bArr.length == 0) {
            return "";
        }
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(bArr);
        GZIPInputStream gZIPInputStream2 = null;
        try {
            try {
                try {
                    gZIPInputStream = new GZIPInputStream(byteArrayInputStream);
                    try {
                        byte[] bArr2 = new byte[1024];
                        while (true) {
                            int i = gZIPInputStream.read(bArr2);
                            if (i <= 0) {
                                break;
                            }
                            byteArrayOutputStream.write(bArr2, 0, i);
                            byteArrayOutputStream.flush();
                        }
                        byteArrayInputStream.close();
                        gZIPInputStream.close();
                        byteArrayOutputStream.close();
                    } catch (IOException e2) {
                        e = e2;
                        LogUtil.e(e);
                        byteArrayInputStream.close();
                        gZIPInputStream.close();
                        byteArrayOutputStream.close();
                    }
                } catch (IOException e3) {
                    gZIPInputStream = null;
                    e = e3;
                } catch (Throwable th) {
                    th = th;
                    try {
                        byteArrayInputStream.close();
                        gZIPInputStream2.close();
                        byteArrayOutputStream.close();
                    } catch (IOException e4) {
                        e4.printStackTrace();
                    }
                    throw th;
                }
            } catch (IOException e5) {
                e5.printStackTrace();
            }
            return byteArrayOutputStream.toString();
        } catch (Throwable th2) {
            th = th2;
        }
    }
}
