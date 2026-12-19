package com.nearme.platform.opensdk.pay.download.task;

import android.content.Context;
import android.os.AsyncTask;
import android.support.v4.media.session.PlaybackStateCompat;
import android.text.TextUtils;
import com.nearme.platform.opensdk.pay.download.util.PrefUtil;
import com.nearme.platform.opensdk.pay.download.util.Util;
import com.nearme.platform.opensdk.pay.download.util.http.MyHttpClient;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.net.HttpURLConnection;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;

/* JADX INFO: loaded from: classes.dex */
public class DownloadTask extends AsyncTask<Void, Long, Boolean> {
    private static final int BACK_SIZE = 1024;
    public static final int COMPLETE = 2;
    public static final int DOWNLOADING = 0;
    public static final int DOWNLOAD_RECOVER = 3;
    public static final int MSG_WHAT_UPDATE_PROGRESS = 111222333;
    public static final int NOTIFY_UPGRADE = 10011;
    public static final int PAUSE = 1;
    boolean bStop;
    private Context mContext;
    public int mDownladStatus;
    String mDownloadUrl;
    private UpdateDownloadInfo mListener;
    long progress;
    int retryTime = 0;
    private long fileSize = 0;
    private long downSize = 0;
    public boolean doingRequest = false;

    public interface UpdateDownloadInfo {
        void downloadFail();

        void downloadSuccess(String str);

        void updateDownloadProgress(long j, long j2, long j3);
    }

    public DownloadTask(Context context, UpdateDownloadInfo updateDownloadInfo, String str) {
        this.mDownloadUrl = "";
        this.bStop = false;
        this.progress = 0L;
        this.mContext = context;
        this.mListener = updateDownloadInfo;
        this.bStop = false;
        this.mDownloadUrl = str;
        String downloadProgress = PrefUtil.getDownloadProgress(this.mContext);
        if (TextUtils.isEmpty(downloadProgress)) {
            return;
        }
        this.progress = Long.parseLong(downloadProgress);
    }

    /* JADX WARN: Code duplicated, block: B:145:0x02ad  */
    /* JADX WARN: Code duplicated, block: B:195:0x0319  */
    /* JADX WARN: Code duplicated, block: B:222:0x0357 A[Catch: Exception -> 0x03c4, UnknownHostException -> 0x03c7, SocketException -> 0x03ca, SocketTimeoutException -> 0x03cd, all -> 0x0415, TRY_LEAVE, TryCatch #75 {all -> 0x0415, blocks: (B:35:0x00cb, B:37:0x00e8, B:39:0x00ec, B:40:0x00ee, B:43:0x00f7, B:45:0x00fb, B:62:0x0151, B:64:0x015f, B:65:0x017c, B:70:0x018f, B:73:0x0197, B:75:0x019d, B:79:0x01ac, B:82:0x01c0, B:83:0x01c2, B:84:0x01cc, B:85:0x01db, B:87:0x01df, B:90:0x01e5, B:92:0x01eb, B:95:0x01f0, B:97:0x01f5, B:99:0x0206, B:101:0x0224, B:103:0x0259, B:104:0x025b, B:106:0x0262, B:149:0x02c1, B:196:0x031a, B:199:0x0322, B:220:0x034f, B:222:0x0357, B:225:0x035f, B:227:0x0376, B:56:0x011c, B:59:0x0122), top: B:384:0x00cb }] */
    /* JADX WARN: Code duplicated, block: B:299:0x043c A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:313:0x046a A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:314:0x046c A[Catch: Exception -> 0x04d0, TRY_ENTER, TRY_LEAVE, TryCatch #63 {Exception -> 0x04d0, blocks: (B:300:0x043e, B:343:0x04cd, B:314:0x046c, B:328:0x0499, B:342:0x04c6), top: B:380:0x043e }] */
    /* JADX WARN: Code duplicated, block: B:327:0x0497 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:328:0x0499 A[Catch: Exception -> 0x04d0, TRY_ENTER, TRY_LEAVE, TryCatch #63 {Exception -> 0x04d0, blocks: (B:300:0x043e, B:343:0x04cd, B:314:0x046c, B:328:0x0499, B:342:0x04c6), top: B:380:0x043e }] */
    /* JADX WARN: Code duplicated, block: B:341:0x04c4 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:342:0x04c6 A[Catch: Exception -> 0x04d0, TRY_ENTER, TryCatch #63 {Exception -> 0x04d0, blocks: (B:300:0x043e, B:343:0x04cd, B:314:0x046c, B:328:0x0499, B:342:0x04c6), top: B:380:0x043e }] */
    /* JADX WARN: Code duplicated, block: B:363:0x045f A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:365:0x04d9 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:367:0x0184 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:371:0x048c A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:376:0x0328 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:378:0x0390 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:380:0x043e A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:382:0x0431 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:387:0x04b9 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:397:0x0322 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:407:0x035f A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:423:0x0182 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:425:0x0326 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:426:0x03b7 A[EDGE_INSN: B:426:0x03b7->B:247:0x03b7 BREAK  A[LOOP:0: B:33:0x00c7->B:344:0x04d0], SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:427:0x03b7 A[EDGE_INSN: B:427:0x03b7->B:247:0x03b7 BREAK  A[LOOP:0: B:33:0x00c7->B:344:0x04d0], SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:429:0x0429 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:430:0x0457 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:431:0x0484 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:432:0x04b1 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:434:0x04d0 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:435:0x04d0 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:436:0x04d0 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:437:0x04d0 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:443:? A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:56:0x011c A[Catch: all -> 0x0415, Exception -> 0x0419, UnknownHostException -> 0x0447, SocketException -> 0x0474, SocketTimeoutException -> 0x04a1, TRY_ENTER, TRY_LEAVE, TryCatch #75 {all -> 0x0415, blocks: (B:35:0x00cb, B:37:0x00e8, B:39:0x00ec, B:40:0x00ee, B:43:0x00f7, B:45:0x00fb, B:62:0x0151, B:64:0x015f, B:65:0x017c, B:70:0x018f, B:73:0x0197, B:75:0x019d, B:79:0x01ac, B:82:0x01c0, B:83:0x01c2, B:84:0x01cc, B:85:0x01db, B:87:0x01df, B:90:0x01e5, B:92:0x01eb, B:95:0x01f0, B:97:0x01f5, B:99:0x0206, B:101:0x0224, B:103:0x0259, B:104:0x025b, B:106:0x0262, B:149:0x02c1, B:196:0x031a, B:199:0x0322, B:220:0x034f, B:222:0x0357, B:225:0x035f, B:227:0x0376, B:56:0x011c, B:59:0x0122), top: B:384:0x00cb }] */
    /* JADX WARN: Code duplicated, block: B:59:0x0122 A[Catch: Exception -> 0x0100, UnknownHostException -> 0x0107, SocketException -> 0x010e, SocketTimeoutException -> 0x0115, all -> 0x0415, TRY_ENTER, TRY_LEAVE, TryCatch #75 {all -> 0x0415, blocks: (B:35:0x00cb, B:37:0x00e8, B:39:0x00ec, B:40:0x00ee, B:43:0x00f7, B:45:0x00fb, B:62:0x0151, B:64:0x015f, B:65:0x017c, B:70:0x018f, B:73:0x0197, B:75:0x019d, B:79:0x01ac, B:82:0x01c0, B:83:0x01c2, B:84:0x01cc, B:85:0x01db, B:87:0x01df, B:90:0x01e5, B:92:0x01eb, B:95:0x01f0, B:97:0x01f5, B:99:0x0206, B:101:0x0224, B:103:0x0259, B:104:0x025b, B:106:0x0262, B:149:0x02c1, B:196:0x031a, B:199:0x0322, B:220:0x034f, B:222:0x0357, B:225:0x035f, B:227:0x0376, B:56:0x011c, B:59:0x0122), top: B:384:0x00cb }] */
    /* JADX WARN: Code duplicated, block: B:61:0x014f  */
    /* JADX WARN: Code duplicated, block: B:64:0x015f A[Catch: Exception -> 0x0100, UnknownHostException -> 0x0107, SocketException -> 0x010e, SocketTimeoutException -> 0x0115, all -> 0x0415, TRY_ENTER, TRY_LEAVE, TryCatch #75 {all -> 0x0415, blocks: (B:35:0x00cb, B:37:0x00e8, B:39:0x00ec, B:40:0x00ee, B:43:0x00f7, B:45:0x00fb, B:62:0x0151, B:64:0x015f, B:65:0x017c, B:70:0x018f, B:73:0x0197, B:75:0x019d, B:79:0x01ac, B:82:0x01c0, B:83:0x01c2, B:84:0x01cc, B:85:0x01db, B:87:0x01df, B:90:0x01e5, B:92:0x01eb, B:95:0x01f0, B:97:0x01f5, B:99:0x0206, B:101:0x0224, B:103:0x0259, B:104:0x025b, B:106:0x0262, B:149:0x02c1, B:196:0x031a, B:199:0x0322, B:220:0x034f, B:222:0x0357, B:225:0x035f, B:227:0x0376, B:56:0x011c, B:59:0x0122), top: B:384:0x00cb }] */
    /* JADX WARN: Code duplicated, block: B:81:0x01bf  */
    /* JADX WARN: Instruction removed from duplicated block: B:59:0x0122, please report this as an issue */
    /* JADX WARN: Instruction removed from duplicated block: B:64:0x015f, please report this as an issue */
    @Override // android.os.AsyncTask
    public Boolean doInBackground(Void... voidArr) throws Throwable {
        Boolean bool;
        Throwable th;
        Exception exc;
        int i;
        UnknownHostException unknownHostException;
        int i2;
        SocketTimeoutException socketTimeoutException;
        int i3;
        SocketException socketException;
        int i4;
        RandomAccessFile randomAccessFile;
        InputStream inputStream;
        byte[] bArr;
        int i5;
        RandomAccessFile randomAccessFile2;
        int i6 = 1;
        this.doingRequest = true;
        File file = new File(Util.getDownloadPath(this.mContext));
        int i7 = 2;
        long j = 0;
        if (!file.exists() || file.length() <= 0) {
            bool = true;
            try {
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
            PrefUtil.removeDownloadFileSize(this.mContext);
            PrefUtil.removeDownloadProgress(this.mContext);
            PrefUtil.removeDownloadStatus(this.mContext);
        } else {
            int i8 = Integer.parseInt(PrefUtil.getDownloadStatus(this.mContext));
            if (i8 == 0) {
                this.downSize = Long.parseLong(PrefUtil.getDownloadSize(this.mContext));
            }
            if (i8 == 2) {
                this.mDownladStatus = 2;
                this.downSize = Long.parseLong(PrefUtil.getDownloadSize(this.mContext));
                this.fileSize = Long.parseLong(PrefUtil.getDownloadFileSize(this.mContext));
                long length = file.length();
                long j2 = this.downSize;
                bool = true;
                long j3 = this.fileSize;
                if (j2 == j3 && length == j2 && j3 > 0) {
                    this.doingRequest = false;
                    return 1;
                }
                i6 = 1;
            } else {
                bool = true;
            }
            if (i8 == i6) {
                this.mDownladStatus = i6;
                this.downSize = Long.parseLong(PrefUtil.getDownloadSize(this.mContext));
            }
        }
        this.mListener.updateDownloadProgress(this.downSize, this.fileSize, this.progress);
        long j4 = this.downSize;
        this.downSize = j4 - PlaybackStateCompat.ACTION_PLAY_FROM_MEDIA_ID > 0 ? j4 - PlaybackStateCompat.ACTION_PLAY_FROM_MEDIA_ID : 0L;
        HttpURLConnection urlConnecttion = null;
        while (true) {
            if (this.bStop) {
                doDownFail();
                return false;
            }
            try {
                try {
                    RandomAccessFile randomAccessFile3 = new RandomAccessFile(file, "rw");
                    urlConnecttion = MyHttpClient.getUrlConnecttion(this.mContext, this.mDownloadUrl);
                    urlConnecttion.setConnectTimeout(30000);
                    urlConnecttion.setReadTimeout(30000);
                    urlConnecttion.setRequestMethod("GET");
                    try {
                        urlConnecttion.setDoInput(true);
                        try {
                            this.doingRequest = false;
                            if (this.mDownladStatus == 1) {
                                if (this.downSize > j) {
                                    urlConnecttion.setRequestProperty("RANGE", "bytes=" + this.downSize + "-");
                                    urlConnecttion.connect();
                                    this.fileSize = Long.parseLong(PrefUtil.getDownloadFileSize(this.mContext));
                                } else {
                                    urlConnecttion.setRequestProperty("RANGE", "bytes=0-");
                                    urlConnecttion.connect();
                                    if (urlConnecttion.getContentLength() > 0) {
                                        this.fileSize = urlConnecttion.getContentLength();
                                        PrefUtil.setDownloadFileSize(this.mContext, "" + this.fileSize);
                                    }
                                    if (urlConnecttion.getContentLength() == -1) {
                                        if (urlConnecttion != null) {
                                            urlConnecttion.getInputStream().close();
                                            urlConnecttion.disconnect();
                                        }
                                        return false;
                                    }
                                }
                                if (this.fileSize != this.downSize) {
                                }
                                randomAccessFile = randomAccessFile3;
                                randomAccessFile.seek(this.downSize);
                                inputStream = urlConnecttion.getInputStream();
                                bArr = new byte[16384];
                                if (!this.bStop) {
                                    this.mDownladStatus = 0;
                                    Context context = this.mContext;
                                    StringBuilder sb = new StringBuilder();
                                    sb.append("");
                                    sb.append(this.mDownladStatus);
                                    PrefUtil.setDownloadStatus(context, sb.toString());
                                    long j5 = j;
                                    i5 = 0;
                                    while (this.mContext != null) {
                                        i5 = inputStream.read(bArr);
                                        if (i5 != i) {
                                            randomAccessFile2 = randomAccessFile;
                                        } else {
                                            randomAccessFile2 = randomAccessFile;
                                        }
                                        randomAccessFile = randomAccessFile2;
                                        inputStream = inputStream;
                                        bArr = bArr;
                                        j = 0;
                                    }
                                    this.mDownladStatus = 1;
                                }
                                setDownLoadData();
                                if (this.mDownladStatus == 1) {
                                    if (this.bStop) {
                                        if (urlConnecttion != null) {
                                            urlConnecttion.getInputStream().close();
                                            urlConnecttion.disconnect();
                                        }
                                        return bool;
                                    }
                                }
                                if (this.downSize == this.fileSize) {
                                    break;
                                    break;
                                }
                                j = 0;
                                if (this.fileSize > 0) {
                                    break;
                                    break;
                                }
                                PrefUtil.setDownloadSize(this.mContext, "" + this.downSize);
                                i7 = 2;
                                this.mDownladStatus = 2;
                                PrefUtil.setDownloadStatus(this.mContext, "" + this.mDownladStatus);
                                if (urlConnecttion != null) {
                                    urlConnecttion.getInputStream().close();
                                    urlConnecttion.disconnect();
                                }
                                return bool;
                            }
                            try {
                                if (this.mDownladStatus != i7 && this.mDownladStatus != 0) {
                                    urlConnecttion.setRequestProperty("RANGE", "bytes=0-");
                                    urlConnecttion.connect();
                                    if (urlConnecttion.getContentLength() > 0) {
                                        this.fileSize = urlConnecttion.getContentLength();
                                        PrefUtil.setDownloadFileSize(this.mContext, "" + this.fileSize);
                                    }
                                    if (urlConnecttion.getContentLength() == -1) {
                                        if (urlConnecttion != null) {
                                            urlConnecttion.getInputStream().close();
                                            urlConnecttion.disconnect();
                                        }
                                        return false;
                                    }
                                } else if (this.downSize > j) {
                                    urlConnecttion.setRequestProperty("RANGE", "bytes=" + this.downSize + "-");
                                    urlConnecttion.connect();
                                    this.fileSize = Long.parseLong(PrefUtil.getDownloadFileSize(this.mContext));
                                } else {
                                    urlConnecttion.setRequestProperty("RANGE", "bytes=0-");
                                    urlConnecttion.connect();
                                    if (urlConnecttion.getContentLength() > 0) {
                                        this.fileSize = urlConnecttion.getContentLength();
                                        PrefUtil.setDownloadFileSize(this.mContext, "" + this.fileSize);
                                    }
                                    if (urlConnecttion.getContentLength() == -1) {
                                        if (urlConnecttion != null) {
                                            try {
                                                urlConnecttion.getInputStream().close();
                                                urlConnecttion.disconnect();
                                            } catch (Exception unused) {
                                            }
                                        }
                                        return false;
                                    }
                                }
                                if (this.fileSize != this.downSize && this.fileSize > j) {
                                    this.mDownladStatus = i7;
                                    if (urlConnecttion != null) {
                                        try {
                                            urlConnecttion.getInputStream().close();
                                            urlConnecttion.disconnect();
                                        } catch (Exception unused2) {
                                        }
                                    }
                                    return bool;
                                }
                                randomAccessFile = randomAccessFile3;
                                randomAccessFile.seek(this.downSize);
                                inputStream = urlConnecttion.getInputStream();
                                bArr = new byte[16384];
                                if (!this.bStop) {
                                    try {
                                        this.mDownladStatus = 0;
                                        try {
                                            Context context2 = this.mContext;
                                            StringBuilder sb2 = new StringBuilder();
                                            sb2.append("");
                                            try {
                                                sb2.append(this.mDownladStatus);
                                                PrefUtil.setDownloadStatus(context2, sb2.toString());
                                                long j6 = j;
                                                i5 = 0;
                                                for (int i9 = -1; this.mContext != null && !this.bStop && i5 != i9; i9 = -1) {
                                                    i5 = inputStream.read(bArr);
                                                    if (i5 != i9 || this.bStop) {
                                                        randomAccessFile2 = randomAccessFile;
                                                    } else {
                                                        try {
                                                            randomAccessFile.write(bArr, 0, i5);
                                                            randomAccessFile2 = randomAccessFile;
                                                            this.downSize += (long) i5;
                                                            if (this.downSize - j6 > 61440) {
                                                                PrefUtil.setDownloadSize(this.mContext, "" + this.downSize);
                                                                long j7 = this.downSize;
                                                                try {
                                                                    this.progress = (this.downSize * 100) / this.fileSize;
                                                                    PrefUtil.setDownloadProgress(this.mContext, "" + this.progress);
                                                                    inputStream = inputStream;
                                                                    bArr = bArr;
                                                                    j6 = j7;
                                                                    this.mListener.updateDownloadProgress(this.downSize, this.fileSize, this.progress);
                                                                    try {
                                                                        Long[] lArr = new Long[1];
                                                                        try {
                                                                            lArr[0] = Long.valueOf(this.downSize);
                                                                            publishProgress(lArr);
                                                                        } catch (SocketException e2) {
                                                                            e = e2;
                                                                            urlConnecttion = urlConnecttion;
                                                                            i7 = 2;
                                                                            j = 0;
                                                                            socketException = e;
                                                                            i4 = this.retryTime;
                                                                            this.retryTime = i4 + 1;
                                                                            if (i4 > 30) {
                                                                                socketException.printStackTrace();
                                                                                doDownFail();
                                                                                if (urlConnecttion != null) {
                                                                                    try {
                                                                                        urlConnecttion.getInputStream().close();
                                                                                        urlConnecttion.disconnect();
                                                                                    } catch (Exception unused3) {
                                                                                    }
                                                                                }
                                                                                return false;
                                                                            }
                                                                            if (urlConnecttion != null) {
                                                                                urlConnecttion.getInputStream().close();
                                                                                urlConnecttion.disconnect();
                                                                            }
                                                                            urlConnecttion = urlConnecttion;
                                                                            j = j;
                                                                        } catch (SocketTimeoutException e3) {
                                                                            e = e3;
                                                                            urlConnecttion = urlConnecttion;
                                                                            i7 = 2;
                                                                            j = 0;
                                                                            socketTimeoutException = e;
                                                                            i3 = this.retryTime;
                                                                            this.retryTime = i3 + 1;
                                                                            if (i3 > 30) {
                                                                                socketTimeoutException.printStackTrace();
                                                                                doDownFail();
                                                                                if (urlConnecttion != null) {
                                                                                    try {
                                                                                        urlConnecttion.getInputStream().close();
                                                                                        urlConnecttion.disconnect();
                                                                                    } catch (Exception unused4) {
                                                                                    }
                                                                                }
                                                                                return false;
                                                                            }
                                                                            if (urlConnecttion != null) {
                                                                                urlConnecttion.getInputStream().close();
                                                                                urlConnecttion.disconnect();
                                                                            }
                                                                            urlConnecttion = urlConnecttion;
                                                                            j = j;
                                                                        } catch (UnknownHostException e4) {
                                                                            e = e4;
                                                                            urlConnecttion = urlConnecttion;
                                                                            i7 = 2;
                                                                            j = 0;
                                                                            unknownHostException = e;
                                                                            i2 = this.retryTime;
                                                                            this.retryTime = i2 + 1;
                                                                            if (i2 > 30) {
                                                                                unknownHostException.printStackTrace();
                                                                                doDownFail();
                                                                                if (urlConnecttion != null) {
                                                                                    try {
                                                                                        urlConnecttion.getInputStream().close();
                                                                                        urlConnecttion.disconnect();
                                                                                    } catch (Exception unused5) {
                                                                                    }
                                                                                }
                                                                                return false;
                                                                            }
                                                                            if (urlConnecttion != null) {
                                                                                urlConnecttion.getInputStream().close();
                                                                                urlConnecttion.disconnect();
                                                                            }
                                                                            urlConnecttion = urlConnecttion;
                                                                            j = j;
                                                                        } catch (Exception e5) {
                                                                            e = e5;
                                                                            urlConnecttion = urlConnecttion;
                                                                            i7 = 2;
                                                                            j = 0;
                                                                            exc = e;
                                                                            try {
                                                                                i = this.retryTime;
                                                                                this.retryTime = i + 1;
                                                                                if (i > 30) {
                                                                                    exc.printStackTrace();
                                                                                    doDownFail();
                                                                                    if (urlConnecttion != null) {
                                                                                        try {
                                                                                            urlConnecttion.getInputStream().close();
                                                                                            urlConnecttion.disconnect();
                                                                                        } catch (Exception unused6) {
                                                                                        }
                                                                                    }
                                                                                    return false;
                                                                                }
                                                                                if (urlConnecttion != null) {
                                                                                    try {
                                                                                        urlConnecttion.getInputStream().close();
                                                                                        urlConnecttion.disconnect();
                                                                                    } catch (Exception unused7) {
                                                                                    }
                                                                                }
                                                                                urlConnecttion = urlConnecttion;
                                                                                j = j;
                                                                            } catch (Throwable th2) {
                                                                                th = th2;
                                                                                urlConnecttion = urlConnecttion;
                                                                                if (urlConnecttion != null) {
                                                                                    throw th;
                                                                                }
                                                                                try {
                                                                                    urlConnecttion.getInputStream().close();
                                                                                    urlConnecttion.disconnect();
                                                                                    throw th;
                                                                                } catch (Exception unused8) {
                                                                                    throw th;
                                                                                }
                                                                            }
                                                                        }
                                                                    } catch (SocketException e6) {
                                                                        e = e6;
                                                                        i7 = 2;
                                                                        j = 0;
                                                                        socketException = e;
                                                                        i4 = this.retryTime;
                                                                        this.retryTime = i4 + 1;
                                                                        if (i4 > 30) {
                                                                            socketException.printStackTrace();
                                                                            doDownFail();
                                                                            if (urlConnecttion != null) {
                                                                                urlConnecttion.getInputStream().close();
                                                                                urlConnecttion.disconnect();
                                                                            }
                                                                            return false;
                                                                        }
                                                                        if (urlConnecttion != null) {
                                                                            urlConnecttion.getInputStream().close();
                                                                            urlConnecttion.disconnect();
                                                                        }
                                                                        urlConnecttion = urlConnecttion;
                                                                        j = j;
                                                                    } catch (SocketTimeoutException e7) {
                                                                        e = e7;
                                                                        i7 = 2;
                                                                        j = 0;
                                                                        socketTimeoutException = e;
                                                                        i3 = this.retryTime;
                                                                        this.retryTime = i3 + 1;
                                                                        if (i3 > 30) {
                                                                            socketTimeoutException.printStackTrace();
                                                                            doDownFail();
                                                                            if (urlConnecttion != null) {
                                                                                urlConnecttion.getInputStream().close();
                                                                                urlConnecttion.disconnect();
                                                                            }
                                                                            return false;
                                                                        }
                                                                        if (urlConnecttion != null) {
                                                                            urlConnecttion.getInputStream().close();
                                                                            urlConnecttion.disconnect();
                                                                        }
                                                                        urlConnecttion = urlConnecttion;
                                                                        j = j;
                                                                    } catch (UnknownHostException e8) {
                                                                        e = e8;
                                                                        i7 = 2;
                                                                        j = 0;
                                                                        unknownHostException = e;
                                                                        i2 = this.retryTime;
                                                                        this.retryTime = i2 + 1;
                                                                        if (i2 > 30) {
                                                                            unknownHostException.printStackTrace();
                                                                            doDownFail();
                                                                            if (urlConnecttion != null) {
                                                                                urlConnecttion.getInputStream().close();
                                                                                urlConnecttion.disconnect();
                                                                            }
                                                                            return false;
                                                                        }
                                                                        if (urlConnecttion != null) {
                                                                            urlConnecttion.getInputStream().close();
                                                                            urlConnecttion.disconnect();
                                                                        }
                                                                        urlConnecttion = urlConnecttion;
                                                                        j = j;
                                                                    } catch (Exception e9) {
                                                                        e = e9;
                                                                        i7 = 2;
                                                                        j = 0;
                                                                        exc = e;
                                                                        i = this.retryTime;
                                                                        this.retryTime = i + 1;
                                                                        if (i > 30) {
                                                                            exc.printStackTrace();
                                                                            doDownFail();
                                                                            if (urlConnecttion != null) {
                                                                                urlConnecttion.getInputStream().close();
                                                                                urlConnecttion.disconnect();
                                                                            }
                                                                            return false;
                                                                        }
                                                                        if (urlConnecttion != null) {
                                                                            urlConnecttion.getInputStream().close();
                                                                            urlConnecttion.disconnect();
                                                                        }
                                                                        urlConnecttion = urlConnecttion;
                                                                        j = j;
                                                                    }
                                                                } catch (SocketException e10) {
                                                                    e = e10;
                                                                } catch (SocketTimeoutException e11) {
                                                                    e = e11;
                                                                } catch (UnknownHostException e12) {
                                                                    e = e12;
                                                                } catch (Exception e13) {
                                                                    e = e13;
                                                                }
                                                            }
                                                            randomAccessFile = randomAccessFile2;
                                                            inputStream = inputStream;
                                                            bArr = bArr;
                                                            j = 0;
                                                        } catch (SocketException e14) {
                                                            e = e14;
                                                            j = j;
                                                            i7 = 2;
                                                            socketException = e;
                                                            i4 = this.retryTime;
                                                            this.retryTime = i4 + 1;
                                                            if (i4 > 30) {
                                                                socketException.printStackTrace();
                                                                doDownFail();
                                                                if (urlConnecttion != null) {
                                                                    urlConnecttion.getInputStream().close();
                                                                    urlConnecttion.disconnect();
                                                                }
                                                                return false;
                                                            }
                                                            if (urlConnecttion != null) {
                                                                urlConnecttion.getInputStream().close();
                                                                urlConnecttion.disconnect();
                                                            }
                                                            urlConnecttion = urlConnecttion;
                                                            j = j;
                                                        } catch (SocketTimeoutException e15) {
                                                            e = e15;
                                                            j = j;
                                                            i7 = 2;
                                                            socketTimeoutException = e;
                                                            i3 = this.retryTime;
                                                            this.retryTime = i3 + 1;
                                                            if (i3 > 30) {
                                                                socketTimeoutException.printStackTrace();
                                                                doDownFail();
                                                                if (urlConnecttion != null) {
                                                                    urlConnecttion.getInputStream().close();
                                                                    urlConnecttion.disconnect();
                                                                }
                                                                return false;
                                                            }
                                                            if (urlConnecttion != null) {
                                                                urlConnecttion.getInputStream().close();
                                                                urlConnecttion.disconnect();
                                                            }
                                                            urlConnecttion = urlConnecttion;
                                                            j = j;
                                                        } catch (UnknownHostException e16) {
                                                            e = e16;
                                                            j = j;
                                                            i7 = 2;
                                                            unknownHostException = e;
                                                            i2 = this.retryTime;
                                                            this.retryTime = i2 + 1;
                                                            if (i2 > 30) {
                                                                unknownHostException.printStackTrace();
                                                                doDownFail();
                                                                if (urlConnecttion != null) {
                                                                    urlConnecttion.getInputStream().close();
                                                                    urlConnecttion.disconnect();
                                                                }
                                                                return false;
                                                            }
                                                            if (urlConnecttion != null) {
                                                                urlConnecttion.getInputStream().close();
                                                                urlConnecttion.disconnect();
                                                            }
                                                            urlConnecttion = urlConnecttion;
                                                            j = j;
                                                        } catch (Exception e17) {
                                                            e = e17;
                                                            j = j;
                                                            i7 = 2;
                                                            exc = e;
                                                            i = this.retryTime;
                                                            this.retryTime = i + 1;
                                                            if (i > 30) {
                                                                exc.printStackTrace();
                                                                doDownFail();
                                                                if (urlConnecttion != null) {
                                                                    urlConnecttion.getInputStream().close();
                                                                    urlConnecttion.disconnect();
                                                                }
                                                                return false;
                                                            }
                                                            if (urlConnecttion != null) {
                                                                urlConnecttion.getInputStream().close();
                                                                urlConnecttion.disconnect();
                                                            }
                                                            urlConnecttion = urlConnecttion;
                                                            j = j;
                                                        }
                                                    }
                                                    randomAccessFile = randomAccessFile2;
                                                    inputStream = inputStream;
                                                    bArr = bArr;
                                                    j = 0;
                                                }
                                                try {
                                                    this.mDownladStatus = 1;
                                                } catch (SocketException e18) {
                                                    e = e18;
                                                    i7 = 2;
                                                    j = 0;
                                                    socketException = e;
                                                    i4 = this.retryTime;
                                                    this.retryTime = i4 + 1;
                                                    if (i4 > 30) {
                                                        socketException.printStackTrace();
                                                        doDownFail();
                                                        if (urlConnecttion != null) {
                                                            urlConnecttion.getInputStream().close();
                                                            urlConnecttion.disconnect();
                                                        }
                                                        return false;
                                                    }
                                                    if (urlConnecttion != null) {
                                                        urlConnecttion.getInputStream().close();
                                                        urlConnecttion.disconnect();
                                                    }
                                                    urlConnecttion = urlConnecttion;
                                                    j = j;
                                                } catch (SocketTimeoutException e19) {
                                                    e = e19;
                                                    i7 = 2;
                                                    j = 0;
                                                    socketTimeoutException = e;
                                                    i3 = this.retryTime;
                                                    this.retryTime = i3 + 1;
                                                    if (i3 > 30) {
                                                        socketTimeoutException.printStackTrace();
                                                        doDownFail();
                                                        if (urlConnecttion != null) {
                                                            urlConnecttion.getInputStream().close();
                                                            urlConnecttion.disconnect();
                                                        }
                                                        return false;
                                                    }
                                                    if (urlConnecttion != null) {
                                                        urlConnecttion.getInputStream().close();
                                                        urlConnecttion.disconnect();
                                                    }
                                                    urlConnecttion = urlConnecttion;
                                                    j = j;
                                                } catch (UnknownHostException e20) {
                                                    e = e20;
                                                    i7 = 2;
                                                    j = 0;
                                                    unknownHostException = e;
                                                    i2 = this.retryTime;
                                                    this.retryTime = i2 + 1;
                                                    if (i2 > 30) {
                                                        unknownHostException.printStackTrace();
                                                        doDownFail();
                                                        if (urlConnecttion != null) {
                                                            urlConnecttion.getInputStream().close();
                                                            urlConnecttion.disconnect();
                                                        }
                                                        return false;
                                                    }
                                                    if (urlConnecttion != null) {
                                                        urlConnecttion.getInputStream().close();
                                                        urlConnecttion.disconnect();
                                                    }
                                                    urlConnecttion = urlConnecttion;
                                                    j = j;
                                                } catch (Exception e21) {
                                                    e = e21;
                                                    i7 = 2;
                                                    j = 0;
                                                    exc = e;
                                                    i = this.retryTime;
                                                    this.retryTime = i + 1;
                                                    if (i > 30) {
                                                        exc.printStackTrace();
                                                        doDownFail();
                                                        if (urlConnecttion != null) {
                                                            urlConnecttion.getInputStream().close();
                                                            urlConnecttion.disconnect();
                                                        }
                                                        return false;
                                                    }
                                                    if (urlConnecttion != null) {
                                                        urlConnecttion.getInputStream().close();
                                                        urlConnecttion.disconnect();
                                                    }
                                                    urlConnecttion = urlConnecttion;
                                                    j = j;
                                                }
                                            } catch (SocketException e22) {
                                                e = e22;
                                            } catch (SocketTimeoutException e23) {
                                                e = e23;
                                            } catch (UnknownHostException e24) {
                                                e = e24;
                                            } catch (Exception e25) {
                                                e = e25;
                                            }
                                        } catch (SocketException e26) {
                                            e = e26;
                                            j = j;
                                            socketException = e;
                                            i4 = this.retryTime;
                                            this.retryTime = i4 + 1;
                                            if (i4 > 30) {
                                                socketException.printStackTrace();
                                                doDownFail();
                                                if (urlConnecttion != null) {
                                                    urlConnecttion.getInputStream().close();
                                                    urlConnecttion.disconnect();
                                                }
                                                return false;
                                            }
                                            if (urlConnecttion != null) {
                                                urlConnecttion.getInputStream().close();
                                                urlConnecttion.disconnect();
                                            }
                                            urlConnecttion = urlConnecttion;
                                            j = j;
                                        } catch (SocketTimeoutException e27) {
                                            e = e27;
                                            j = j;
                                            socketTimeoutException = e;
                                            i3 = this.retryTime;
                                            this.retryTime = i3 + 1;
                                            if (i3 > 30) {
                                                socketTimeoutException.printStackTrace();
                                                doDownFail();
                                                if (urlConnecttion != null) {
                                                    urlConnecttion.getInputStream().close();
                                                    urlConnecttion.disconnect();
                                                }
                                                return false;
                                            }
                                            if (urlConnecttion != null) {
                                                urlConnecttion.getInputStream().close();
                                                urlConnecttion.disconnect();
                                            }
                                            urlConnecttion = urlConnecttion;
                                            j = j;
                                        } catch (UnknownHostException e28) {
                                            e = e28;
                                            j = j;
                                            unknownHostException = e;
                                            i2 = this.retryTime;
                                            this.retryTime = i2 + 1;
                                            if (i2 > 30) {
                                                unknownHostException.printStackTrace();
                                                doDownFail();
                                                if (urlConnecttion != null) {
                                                    urlConnecttion.getInputStream().close();
                                                    urlConnecttion.disconnect();
                                                }
                                                return false;
                                            }
                                            if (urlConnecttion != null) {
                                                urlConnecttion.getInputStream().close();
                                                urlConnecttion.disconnect();
                                            }
                                            urlConnecttion = urlConnecttion;
                                            j = j;
                                        } catch (Exception e29) {
                                            e = e29;
                                            j = j;
                                            exc = e;
                                            i = this.retryTime;
                                            this.retryTime = i + 1;
                                            if (i > 30) {
                                                exc.printStackTrace();
                                                doDownFail();
                                                if (urlConnecttion != null) {
                                                    urlConnecttion.getInputStream().close();
                                                    urlConnecttion.disconnect();
                                                }
                                                return false;
                                            }
                                            if (urlConnecttion != null) {
                                                urlConnecttion.getInputStream().close();
                                                urlConnecttion.disconnect();
                                            }
                                            urlConnecttion = urlConnecttion;
                                            j = j;
                                        }
                                    } catch (SocketException e30) {
                                        e = e30;
                                    } catch (SocketTimeoutException e31) {
                                        e = e31;
                                    } catch (UnknownHostException e32) {
                                        e = e32;
                                    } catch (Exception e33) {
                                        e = e33;
                                    }
                                }
                                try {
                                    setDownLoadData();
                                    if (this.mDownladStatus == 1) {
                                        try {
                                            if (this.bStop) {
                                                if (urlConnecttion != null) {
                                                    try {
                                                        urlConnecttion.getInputStream().close();
                                                        urlConnecttion.disconnect();
                                                    } catch (Exception unused9) {
                                                    }
                                                }
                                                return bool;
                                            }
                                        } catch (SocketException e34) {
                                            e = e34;
                                            i7 = 2;
                                            j = 0;
                                            socketException = e;
                                            i4 = this.retryTime;
                                            this.retryTime = i4 + 1;
                                            if (i4 > 30) {
                                                socketException.printStackTrace();
                                                doDownFail();
                                                if (urlConnecttion != null) {
                                                    urlConnecttion.getInputStream().close();
                                                    urlConnecttion.disconnect();
                                                }
                                                return false;
                                            }
                                            if (urlConnecttion != null) {
                                                urlConnecttion.getInputStream().close();
                                                urlConnecttion.disconnect();
                                            }
                                            urlConnecttion = urlConnecttion;
                                            j = j;
                                        } catch (SocketTimeoutException e35) {
                                            e = e35;
                                            i7 = 2;
                                            j = 0;
                                            socketTimeoutException = e;
                                            i3 = this.retryTime;
                                            this.retryTime = i3 + 1;
                                            if (i3 > 30) {
                                                socketTimeoutException.printStackTrace();
                                                doDownFail();
                                                if (urlConnecttion != null) {
                                                    urlConnecttion.getInputStream().close();
                                                    urlConnecttion.disconnect();
                                                }
                                                return false;
                                            }
                                            if (urlConnecttion != null) {
                                                urlConnecttion.getInputStream().close();
                                                urlConnecttion.disconnect();
                                            }
                                            urlConnecttion = urlConnecttion;
                                            j = j;
                                        } catch (UnknownHostException e36) {
                                            e = e36;
                                            i7 = 2;
                                            j = 0;
                                            unknownHostException = e;
                                            i2 = this.retryTime;
                                            this.retryTime = i2 + 1;
                                            if (i2 > 30) {
                                                unknownHostException.printStackTrace();
                                                doDownFail();
                                                if (urlConnecttion != null) {
                                                    urlConnecttion.getInputStream().close();
                                                    urlConnecttion.disconnect();
                                                }
                                                return false;
                                            }
                                            if (urlConnecttion != null) {
                                                urlConnecttion.getInputStream().close();
                                                urlConnecttion.disconnect();
                                            }
                                            urlConnecttion = urlConnecttion;
                                            j = j;
                                        } catch (Exception e37) {
                                            e = e37;
                                            i7 = 2;
                                            j = 0;
                                            exc = e;
                                            i = this.retryTime;
                                            this.retryTime = i + 1;
                                            if (i > 30) {
                                                exc.printStackTrace();
                                                doDownFail();
                                                if (urlConnecttion != null) {
                                                    urlConnecttion.getInputStream().close();
                                                    urlConnecttion.disconnect();
                                                }
                                                return false;
                                            }
                                            if (urlConnecttion != null) {
                                                urlConnecttion.getInputStream().close();
                                                urlConnecttion.disconnect();
                                            }
                                            urlConnecttion = urlConnecttion;
                                            j = j;
                                        }
                                    }
                                    try {
                                        if (this.downSize == this.fileSize) {
                                            break;
                                        }
                                        j = 0;
                                        if (this.fileSize > 0) {
                                            break;
                                        }
                                        try {
                                            PrefUtil.setDownloadSize(this.mContext, "" + this.downSize);
                                            i7 = 2;
                                            try {
                                                this.mDownladStatus = 2;
                                                PrefUtil.setDownloadStatus(this.mContext, "" + this.mDownladStatus);
                                                if (urlConnecttion != null) {
                                                    try {
                                                        urlConnecttion.getInputStream().close();
                                                        urlConnecttion.disconnect();
                                                    } catch (Exception unused10) {
                                                    }
                                                }
                                                return bool;
                                            } catch (SocketException e38) {
                                                e = e38;
                                                urlConnecttion = urlConnecttion;
                                                socketException = e;
                                                i4 = this.retryTime;
                                                this.retryTime = i4 + 1;
                                                if (i4 > 30) {
                                                    socketException.printStackTrace();
                                                    doDownFail();
                                                    if (urlConnecttion != null) {
                                                        urlConnecttion.getInputStream().close();
                                                        urlConnecttion.disconnect();
                                                    }
                                                    return false;
                                                }
                                                if (urlConnecttion != null) {
                                                    urlConnecttion.getInputStream().close();
                                                    urlConnecttion.disconnect();
                                                }
                                                urlConnecttion = urlConnecttion;
                                                j = j;
                                            } catch (SocketTimeoutException e39) {
                                                e = e39;
                                                urlConnecttion = urlConnecttion;
                                                socketTimeoutException = e;
                                                i3 = this.retryTime;
                                                this.retryTime = i3 + 1;
                                                if (i3 > 30) {
                                                    socketTimeoutException.printStackTrace();
                                                    doDownFail();
                                                    if (urlConnecttion != null) {
                                                        urlConnecttion.getInputStream().close();
                                                        urlConnecttion.disconnect();
                                                    }
                                                    return false;
                                                }
                                                if (urlConnecttion != null) {
                                                    urlConnecttion.getInputStream().close();
                                                    urlConnecttion.disconnect();
                                                }
                                                urlConnecttion = urlConnecttion;
                                                j = j;
                                            } catch (UnknownHostException e40) {
                                                e = e40;
                                                urlConnecttion = urlConnecttion;
                                                unknownHostException = e;
                                                i2 = this.retryTime;
                                                this.retryTime = i2 + 1;
                                                if (i2 > 30) {
                                                    unknownHostException.printStackTrace();
                                                    doDownFail();
                                                    if (urlConnecttion != null) {
                                                        urlConnecttion.getInputStream().close();
                                                        urlConnecttion.disconnect();
                                                    }
                                                    return false;
                                                }
                                                if (urlConnecttion != null) {
                                                    urlConnecttion.getInputStream().close();
                                                    urlConnecttion.disconnect();
                                                }
                                                urlConnecttion = urlConnecttion;
                                                j = j;
                                            } catch (Exception e41) {
                                                e = e41;
                                                urlConnecttion = urlConnecttion;
                                                exc = e;
                                                i = this.retryTime;
                                                this.retryTime = i + 1;
                                                if (i > 30) {
                                                    exc.printStackTrace();
                                                    doDownFail();
                                                    if (urlConnecttion != null) {
                                                        urlConnecttion.getInputStream().close();
                                                        urlConnecttion.disconnect();
                                                    }
                                                    return false;
                                                }
                                                if (urlConnecttion != null) {
                                                    urlConnecttion.getInputStream().close();
                                                    urlConnecttion.disconnect();
                                                }
                                                urlConnecttion = urlConnecttion;
                                                j = j;
                                            }
                                        } catch (SocketException e42) {
                                            e = e42;
                                            i7 = 2;
                                        } catch (SocketTimeoutException e43) {
                                            e = e43;
                                            i7 = 2;
                                        } catch (UnknownHostException e44) {
                                            e = e44;
                                            i7 = 2;
                                        } catch (Exception e45) {
                                            e = e45;
                                            i7 = 2;
                                        }
                                    } catch (SocketException e46) {
                                        e = e46;
                                        i7 = 2;
                                        j = 0;
                                        urlConnecttion = urlConnecttion;
                                        socketException = e;
                                        i4 = this.retryTime;
                                        this.retryTime = i4 + 1;
                                        if (i4 > 30) {
                                            socketException.printStackTrace();
                                            doDownFail();
                                            if (urlConnecttion != null) {
                                                urlConnecttion.getInputStream().close();
                                                urlConnecttion.disconnect();
                                            }
                                            return false;
                                        }
                                        if (urlConnecttion != null) {
                                            urlConnecttion.getInputStream().close();
                                            urlConnecttion.disconnect();
                                        }
                                        urlConnecttion = urlConnecttion;
                                        j = j;
                                    } catch (SocketTimeoutException e47) {
                                        e = e47;
                                        i7 = 2;
                                        j = 0;
                                        urlConnecttion = urlConnecttion;
                                        socketTimeoutException = e;
                                        i3 = this.retryTime;
                                        this.retryTime = i3 + 1;
                                        if (i3 > 30) {
                                            socketTimeoutException.printStackTrace();
                                            doDownFail();
                                            if (urlConnecttion != null) {
                                                urlConnecttion.getInputStream().close();
                                                urlConnecttion.disconnect();
                                            }
                                            return false;
                                        }
                                        if (urlConnecttion != null) {
                                            urlConnecttion.getInputStream().close();
                                            urlConnecttion.disconnect();
                                        }
                                        urlConnecttion = urlConnecttion;
                                        j = j;
                                    } catch (UnknownHostException e48) {
                                        e = e48;
                                        i7 = 2;
                                        j = 0;
                                        urlConnecttion = urlConnecttion;
                                        unknownHostException = e;
                                        i2 = this.retryTime;
                                        this.retryTime = i2 + 1;
                                        if (i2 > 30) {
                                            unknownHostException.printStackTrace();
                                            doDownFail();
                                            if (urlConnecttion != null) {
                                                urlConnecttion.getInputStream().close();
                                                urlConnecttion.disconnect();
                                            }
                                            return false;
                                        }
                                        if (urlConnecttion != null) {
                                            urlConnecttion.getInputStream().close();
                                            urlConnecttion.disconnect();
                                        }
                                        urlConnecttion = urlConnecttion;
                                        j = j;
                                    } catch (Exception e49) {
                                        e = e49;
                                        i7 = 2;
                                        j = 0;
                                        urlConnecttion = urlConnecttion;
                                        exc = e;
                                        i = this.retryTime;
                                        this.retryTime = i + 1;
                                        if (i > 30) {
                                            exc.printStackTrace();
                                            doDownFail();
                                            if (urlConnecttion != null) {
                                                urlConnecttion.getInputStream().close();
                                                urlConnecttion.disconnect();
                                            }
                                            return false;
                                        }
                                        if (urlConnecttion != null) {
                                            urlConnecttion.getInputStream().close();
                                            urlConnecttion.disconnect();
                                        }
                                        urlConnecttion = urlConnecttion;
                                        j = j;
                                    }
                                } catch (SocketException e50) {
                                    e = e50;
                                    i7 = 2;
                                } catch (SocketTimeoutException e51) {
                                    e = e51;
                                    i7 = 2;
                                } catch (UnknownHostException e52) {
                                    e = e52;
                                    i7 = 2;
                                } catch (Exception e53) {
                                    e = e53;
                                    i7 = 2;
                                }
                            } catch (SocketException e54) {
                                e = e54;
                                urlConnecttion = urlConnecttion;
                                j = j;
                                socketException = e;
                                i4 = this.retryTime;
                                this.retryTime = i4 + 1;
                                if (i4 > 30) {
                                    socketException.printStackTrace();
                                    doDownFail();
                                    if (urlConnecttion != null) {
                                        urlConnecttion.getInputStream().close();
                                        urlConnecttion.disconnect();
                                    }
                                    return false;
                                }
                                if (urlConnecttion != null) {
                                    urlConnecttion.getInputStream().close();
                                    urlConnecttion.disconnect();
                                }
                                urlConnecttion = urlConnecttion;
                                j = j;
                            } catch (SocketTimeoutException e55) {
                                e = e55;
                                urlConnecttion = urlConnecttion;
                                j = j;
                                socketTimeoutException = e;
                                i3 = this.retryTime;
                                this.retryTime = i3 + 1;
                                if (i3 > 30) {
                                    socketTimeoutException.printStackTrace();
                                    doDownFail();
                                    if (urlConnecttion != null) {
                                        urlConnecttion.getInputStream().close();
                                        urlConnecttion.disconnect();
                                    }
                                    return false;
                                }
                                if (urlConnecttion != null) {
                                    urlConnecttion.getInputStream().close();
                                    urlConnecttion.disconnect();
                                }
                                urlConnecttion = urlConnecttion;
                                j = j;
                            } catch (UnknownHostException e56) {
                                e = e56;
                                urlConnecttion = urlConnecttion;
                                j = j;
                                unknownHostException = e;
                                i2 = this.retryTime;
                                this.retryTime = i2 + 1;
                                if (i2 > 30) {
                                    unknownHostException.printStackTrace();
                                    doDownFail();
                                    if (urlConnecttion != null) {
                                        urlConnecttion.getInputStream().close();
                                        urlConnecttion.disconnect();
                                    }
                                    return false;
                                }
                                if (urlConnecttion != null) {
                                    urlConnecttion.getInputStream().close();
                                    urlConnecttion.disconnect();
                                }
                                urlConnecttion = urlConnecttion;
                                j = j;
                            } catch (Exception e57) {
                                e = e57;
                                urlConnecttion = urlConnecttion;
                                j = j;
                                exc = e;
                                i = this.retryTime;
                                this.retryTime = i + 1;
                                if (i > 30) {
                                    exc.printStackTrace();
                                    doDownFail();
                                    if (urlConnecttion != null) {
                                        urlConnecttion.getInputStream().close();
                                        urlConnecttion.disconnect();
                                    }
                                    return false;
                                }
                                if (urlConnecttion != null) {
                                    urlConnecttion.getInputStream().close();
                                    urlConnecttion.disconnect();
                                }
                                urlConnecttion = urlConnecttion;
                                j = j;
                            }
                        } catch (SocketException e58) {
                            e = e58;
                            j = j;
                        } catch (SocketTimeoutException e59) {
                            e = e59;
                            j = j;
                        } catch (UnknownHostException e60) {
                            e = e60;
                            j = j;
                        } catch (Exception e61) {
                            e = e61;
                            j = j;
                        }
                    } catch (SocketException e62) {
                        e = e62;
                        urlConnecttion = urlConnecttion;
                        socketException = e;
                        i4 = this.retryTime;
                        this.retryTime = i4 + 1;
                        if (i4 > 30) {
                            socketException.printStackTrace();
                            doDownFail();
                            if (urlConnecttion != null) {
                                urlConnecttion.getInputStream().close();
                                urlConnecttion.disconnect();
                            }
                            return false;
                        }
                        if (urlConnecttion != null) {
                            urlConnecttion.getInputStream().close();
                            urlConnecttion.disconnect();
                        }
                        urlConnecttion = urlConnecttion;
                        j = j;
                    } catch (SocketTimeoutException e63) {
                        e = e63;
                        urlConnecttion = urlConnecttion;
                        socketTimeoutException = e;
                        i3 = this.retryTime;
                        this.retryTime = i3 + 1;
                        if (i3 > 30) {
                            socketTimeoutException.printStackTrace();
                            doDownFail();
                            if (urlConnecttion != null) {
                                urlConnecttion.getInputStream().close();
                                urlConnecttion.disconnect();
                            }
                            return false;
                        }
                        if (urlConnecttion != null) {
                            urlConnecttion.getInputStream().close();
                            urlConnecttion.disconnect();
                        }
                        urlConnecttion = urlConnecttion;
                        j = j;
                    } catch (UnknownHostException e64) {
                        e = e64;
                        urlConnecttion = urlConnecttion;
                        unknownHostException = e;
                        i2 = this.retryTime;
                        this.retryTime = i2 + 1;
                        if (i2 > 30) {
                            unknownHostException.printStackTrace();
                            doDownFail();
                            if (urlConnecttion != null) {
                                urlConnecttion.getInputStream().close();
                                urlConnecttion.disconnect();
                            }
                            return false;
                        }
                        if (urlConnecttion != null) {
                            urlConnecttion.getInputStream().close();
                            urlConnecttion.disconnect();
                        }
                        urlConnecttion = urlConnecttion;
                        j = j;
                    } catch (Exception e65) {
                        e = e65;
                        urlConnecttion = urlConnecttion;
                        exc = e;
                        i = this.retryTime;
                        this.retryTime = i + 1;
                        if (i > 30) {
                            exc.printStackTrace();
                            doDownFail();
                            if (urlConnecttion != null) {
                                urlConnecttion.getInputStream().close();
                                urlConnecttion.disconnect();
                            }
                            return false;
                        }
                        if (urlConnecttion != null) {
                            urlConnecttion.getInputStream().close();
                            urlConnecttion.disconnect();
                        }
                        urlConnecttion = urlConnecttion;
                        j = j;
                    }
                } catch (SocketException e66) {
                    e = e66;
                } catch (SocketTimeoutException e67) {
                    e = e67;
                } catch (UnknownHostException e68) {
                    e = e68;
                } catch (Exception e69) {
                    e = e69;
                }
            } catch (Throwable th3) {
                th = th3;
                if (urlConnecttion != null) {
                    throw th;
                }
                urlConnecttion.getInputStream().close();
                urlConnecttion.disconnect();
                throw th;
            }
            urlConnecttion = urlConnecttion;
            j = j;
        }
        if (urlConnecttion != null) {
            try {
                urlConnecttion.getInputStream().close();
                urlConnecttion.disconnect();
            } catch (Exception unused11) {
            }
        }
        return false;
    }

    void doDownFail() {
        if (this.downSize < this.fileSize) {
            this.mDownladStatus = 1;
            setDownLoadData();
            this.doingRequest = false;
        }
    }

    private void setDownLoadData() {
        PrefUtil.setDownloadProgress(this.mContext, "" + this.progress);
        PrefUtil.setDownloadStatus(this.mContext, "" + this.mDownladStatus);
    }

    @Override // android.os.AsyncTask
    public void onPostExecute(Boolean bool) {
        if (bool.booleanValue()) {
            if (this.mDownladStatus == 2) {
                PrefUtil.removeDownloadFileSize(this.mContext);
                PrefUtil.removeDownloadProgress(this.mContext);
                PrefUtil.removeDownloadStatus(this.mContext);
                this.mListener.downloadSuccess(Util.getDownloadPath(this.mContext));
            }
        } else {
            try {
                this.mListener.downloadFail();
            } catch (Exception unused) {
            }
        }
        super.onPostExecute(bool);
    }

    public void stopDownload() {
        this.bStop = true;
        File file = new File(Util.getDownloadPath(this.mContext));
        if (file.exists()) {
            file.delete();
        }
        PrefUtil.removeDownloadFileSize(this.mContext);
        PrefUtil.removeDownloadProgress(this.mContext);
        PrefUtil.removeDownloadStatus(this.mContext);
    }

    public void pause() {
        this.bStop = true;
    }

    @Override // android.os.AsyncTask
    public void onCancelled() {
        this.bStop = true;
        File file = new File(Util.getDownloadPath(this.mContext));
        if (file.exists()) {
            file.delete();
        }
        PrefUtil.removeDownloadFileSize(this.mContext);
        PrefUtil.removeDownloadProgress(this.mContext);
        PrefUtil.removeDownloadStatus(this.mContext);
        super.onCancelled();
    }

    @Override // android.os.AsyncTask
    public void onProgressUpdate(Long... lArr) {
        super.onProgressUpdate((Object[]) lArr);
    }
}
