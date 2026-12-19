package com.heytap.instant.upgrade.task;

import android.content.Context;
import android.os.AsyncTask;
import android.os.Handler;
import android.os.Message;
import android.support.v4.media.session.PlaybackStateCompat;
import android.text.TextUtils;
import com.heytap.instant.upgrade.IUpgradeDownloadListener;
import com.heytap.instant.upgrade.exception.CheckMd5Exception;
import com.heytap.instant.upgrade.exception.ConnectException;
import com.heytap.instant.upgrade.exception.ContentLengthException;
import com.heytap.instant.upgrade.exception.CreateDirFailedException;
import com.heytap.instant.upgrade.exception.DownloadFileSizeException;
import com.heytap.instant.upgrade.exception.ResponseCodeException;
import com.heytap.instant.upgrade.exception.UpgradeException;
import com.heytap.instant.upgrade.inner.DownloadListnerWrapper;
import com.heytap.instant.upgrade.inner.IDownloadLisnterInner;
import com.heytap.instant.upgrade.log.LogHelper;
import com.heytap.instant.upgrade.util.LogUtil;
import com.heytap.instant.upgrade.util.NetUtil;
import com.heytap.instant.upgrade.util.PrefUtil;
import com.heytap.instant.upgrade.util.Util;
import com.nearme.instant.patchtool.UpdatePatchTool;
import java.io.File;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.net.HttpURLConnection;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import org.apache.http.conn.ConnectTimeoutException;

/* JADX INFO: loaded from: classes.dex */
public class UpgradeDownloadTask extends AsyncTask<Void, Long, UpgradeException> {
    private static final int BACK_SIZE = 1024;
    private static final int MSG_WHAT_DOWNLOAD_ERROR = 11002;
    private static final int MSG_WHAT_START_DOWNLOAD = 11001;
    public static final int NOTIFY_UPGRADE = 10011;
    private static final String TAG = "upgrade_download";
    private boolean bStop;
    public int downloadStatus;
    private Context mContext;
    private int progress;
    private IDownloadLisnterInner m_listenerDownload = null;
    private int retryTime = 0;
    private long fileSize = 0;
    private long downSize = 0;
    private boolean doingRequest = false;
    private Handler mHandler = new Handler() { // from class: com.heytap.instant.upgrade.task.UpgradeDownloadTask.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            int i = message.what;
            if (i == UpgradeDownloadTask.MSG_WHAT_START_DOWNLOAD) {
                if (UpgradeDownloadTask.this.m_listenerDownload == null || UpgradeDownloadTask.this.bStop) {
                    return;
                }
                UpgradeDownloadTask.this.m_listenerDownload.onStartDownload();
                return;
            }
            if (i != UpgradeDownloadTask.MSG_WHAT_DOWNLOAD_ERROR || UpgradeDownloadTask.this.m_listenerDownload == null || UpgradeDownloadTask.this.bStop) {
                return;
            }
            UpgradeDownloadTask.this.m_listenerDownload.onDownloadFail((UpgradeException) message.obj);
        }
    };

    public UpgradeDownloadTask(Context context) {
        this.bStop = false;
        this.progress = 0;
        this.mContext = context;
        this.bStop = false;
        String downloadProgress = PrefUtil.getDownloadProgress(context);
        if (TextUtils.isEmpty(downloadProgress)) {
            return;
        }
        this.progress = Integer.parseInt(downloadProgress);
    }

    private void doDownFail() {
        if (this.downSize < this.fileSize) {
            this.downloadStatus = 1;
            setDownLoadData();
            this.doingRequest = false;
        }
    }

    /* JADX WARN: Code duplicated, block: B:104:0x02d9 A[Catch: Exception -> 0x090c, UnknownHostException -> 0x091c, ConnectTimeoutException -> 0x0928, SocketException -> 0x0934, SocketTimeoutException -> 0x0940, CheckMd5Exception -> 0x097a, all -> 0x0c04, TRY_LEAVE, TryCatch #23 {Exception -> 0x090c, blocks: (B:91:0x0283, B:94:0x028b, B:97:0x029d, B:100:0x02a6, B:101:0x02d1, B:102:0x02d2, B:104:0x02d9, B:70:0x01e7, B:72:0x0205, B:75:0x020e, B:76:0x0239, B:77:0x023a), top: B:633:0x0283 }] */
    /* JADX WARN: Code duplicated, block: B:128:0x032b  */
    /* JADX WARN: Code duplicated, block: B:133:0x034e A[Catch: Exception -> 0x0359, TRY_LEAVE, TryCatch #83 {Exception -> 0x0359, blocks: (B:131:0x0349, B:133:0x034e), top: B:642:0x0349 }] */
    /* JADX WARN: Code duplicated, block: B:164:0x03cc A[Catch: Exception -> 0x0884, UnknownHostException -> 0x0890, ConnectTimeoutException -> 0x0898, SocketException -> 0x08a0, SocketTimeoutException -> 0x08a8, CheckMd5Exception -> 0x097a, all -> 0x0c04, TRY_ENTER, TRY_LEAVE, TryCatch #43 {CheckMd5Exception -> 0x097a, blocks: (B:91:0x0283, B:122:0x031b, B:125:0x0323, B:129:0x032c, B:130:0x032e, B:164:0x03cc, B:167:0x03de, B:168:0x03e0, B:170:0x03fd, B:172:0x0401, B:176:0x0408, B:178:0x040e, B:181:0x0413, B:183:0x0419, B:185:0x0421, B:187:0x0438, B:189:0x043f, B:191:0x04a2, B:192:0x04a4, B:225:0x0518, B:271:0x05a9, B:296:0x05f2, B:298:0x05fb, B:301:0x0608, B:303:0x060c, B:326:0x0667, B:328:0x066f, B:331:0x0677, B:334:0x06ac, B:336:0x06d0, B:338:0x06d6, B:340:0x06f9, B:342:0x06ff, B:345:0x0706, B:346:0x0708, B:365:0x0775, B:366:0x0798, B:393:0x07d5, B:413:0x083e, B:414:0x0847, B:291:0x05e7, B:94:0x028b, B:97:0x029d, B:100:0x02a6, B:101:0x02d1, B:102:0x02d2, B:104:0x02d9, B:106:0x02df, B:108:0x02ef, B:110:0x02f4, B:451:0x08b0, B:452:0x08e8, B:67:0x01d7, B:69:0x01dd, B:70:0x01e7, B:72:0x0205, B:75:0x020e, B:76:0x0239, B:77:0x023a), top: B:633:0x0283 }] */
    /* JADX WARN: Code duplicated, block: B:166:0x03dd  */
    /* JADX WARN: Code duplicated, block: B:172:0x0401 A[Catch: Exception -> 0x0523, UnknownHostException -> 0x0529, ConnectTimeoutException -> 0x052b, SocketException -> 0x052d, SocketTimeoutException -> 0x052f, CheckMd5Exception -> 0x097a, all -> 0x0c04, TryCatch #43 {CheckMd5Exception -> 0x097a, blocks: (B:91:0x0283, B:122:0x031b, B:125:0x0323, B:129:0x032c, B:130:0x032e, B:164:0x03cc, B:167:0x03de, B:168:0x03e0, B:170:0x03fd, B:172:0x0401, B:176:0x0408, B:178:0x040e, B:181:0x0413, B:183:0x0419, B:185:0x0421, B:187:0x0438, B:189:0x043f, B:191:0x04a2, B:192:0x04a4, B:225:0x0518, B:271:0x05a9, B:296:0x05f2, B:298:0x05fb, B:301:0x0608, B:303:0x060c, B:326:0x0667, B:328:0x066f, B:331:0x0677, B:334:0x06ac, B:336:0x06d0, B:338:0x06d6, B:340:0x06f9, B:342:0x06ff, B:345:0x0706, B:346:0x0708, B:365:0x0775, B:366:0x0798, B:393:0x07d5, B:413:0x083e, B:414:0x0847, B:291:0x05e7, B:94:0x028b, B:97:0x029d, B:100:0x02a6, B:101:0x02d1, B:102:0x02d2, B:104:0x02d9, B:106:0x02df, B:108:0x02ef, B:110:0x02f4, B:451:0x08b0, B:452:0x08e8, B:67:0x01d7, B:69:0x01dd, B:70:0x01e7, B:72:0x0205, B:75:0x020e, B:76:0x0239, B:77:0x023a), top: B:633:0x0283 }] */
    /* JADX WARN: Code duplicated, block: B:178:0x040e A[Catch: Exception -> 0x0523, UnknownHostException -> 0x0529, ConnectTimeoutException -> 0x052b, SocketException -> 0x052d, SocketTimeoutException -> 0x052f, CheckMd5Exception -> 0x097a, all -> 0x0c04, TRY_LEAVE, TryCatch #43 {CheckMd5Exception -> 0x097a, blocks: (B:91:0x0283, B:122:0x031b, B:125:0x0323, B:129:0x032c, B:130:0x032e, B:164:0x03cc, B:167:0x03de, B:168:0x03e0, B:170:0x03fd, B:172:0x0401, B:176:0x0408, B:178:0x040e, B:181:0x0413, B:183:0x0419, B:185:0x0421, B:187:0x0438, B:189:0x043f, B:191:0x04a2, B:192:0x04a4, B:225:0x0518, B:271:0x05a9, B:296:0x05f2, B:298:0x05fb, B:301:0x0608, B:303:0x060c, B:326:0x0667, B:328:0x066f, B:331:0x0677, B:334:0x06ac, B:336:0x06d0, B:338:0x06d6, B:340:0x06f9, B:342:0x06ff, B:345:0x0706, B:346:0x0708, B:365:0x0775, B:366:0x0798, B:393:0x07d5, B:413:0x083e, B:414:0x0847, B:291:0x05e7, B:94:0x028b, B:97:0x029d, B:100:0x02a6, B:101:0x02d1, B:102:0x02d2, B:104:0x02d9, B:106:0x02df, B:108:0x02ef, B:110:0x02f4, B:451:0x08b0, B:452:0x08e8, B:67:0x01d7, B:69:0x01dd, B:70:0x01e7, B:72:0x0205, B:75:0x020e, B:76:0x0239, B:77:0x023a), top: B:633:0x0283 }] */
    /* JADX WARN: Code duplicated, block: B:223:0x050a  */
    /* JADX WARN: Code duplicated, block: B:269:0x059f  */
    /* JADX WARN: Code duplicated, block: B:303:0x060c A[Catch: Exception -> 0x0639, UnknownHostException -> 0x063f, ConnectTimeoutException -> 0x0649, SocketException -> 0x0653, SocketTimeoutException -> 0x065d, CheckMd5Exception -> 0x097a, all -> 0x0c04, TRY_LEAVE, TryCatch #43 {CheckMd5Exception -> 0x097a, blocks: (B:91:0x0283, B:122:0x031b, B:125:0x0323, B:129:0x032c, B:130:0x032e, B:164:0x03cc, B:167:0x03de, B:168:0x03e0, B:170:0x03fd, B:172:0x0401, B:176:0x0408, B:178:0x040e, B:181:0x0413, B:183:0x0419, B:185:0x0421, B:187:0x0438, B:189:0x043f, B:191:0x04a2, B:192:0x04a4, B:225:0x0518, B:271:0x05a9, B:296:0x05f2, B:298:0x05fb, B:301:0x0608, B:303:0x060c, B:326:0x0667, B:328:0x066f, B:331:0x0677, B:334:0x06ac, B:336:0x06d0, B:338:0x06d6, B:340:0x06f9, B:342:0x06ff, B:345:0x0706, B:346:0x0708, B:365:0x0775, B:366:0x0798, B:393:0x07d5, B:413:0x083e, B:414:0x0847, B:291:0x05e7, B:94:0x028b, B:97:0x029d, B:100:0x02a6, B:101:0x02d1, B:102:0x02d2, B:104:0x02d9, B:106:0x02df, B:108:0x02ef, B:110:0x02f4, B:451:0x08b0, B:452:0x08e8, B:67:0x01d7, B:69:0x01dd, B:70:0x01e7, B:72:0x0205, B:75:0x020e, B:76:0x0239, B:77:0x023a), top: B:633:0x0283 }] */
    /* JADX WARN: Code duplicated, block: B:306:0x0616 A[Catch: Exception -> 0x0621, TRY_LEAVE, TryCatch #120 {Exception -> 0x0621, blocks: (B:304:0x0611, B:306:0x0616), top: B:648:0x0611 }] */
    /* JADX WARN: Code duplicated, block: B:328:0x066f A[Catch: Exception -> 0x0848, UnknownHostException -> 0x084c, ConnectTimeoutException -> 0x0850, SocketException -> 0x0854, SocketTimeoutException -> 0x0858, CheckMd5Exception -> 0x097a, all -> 0x0c04, TRY_LEAVE, TryCatch #43 {CheckMd5Exception -> 0x097a, blocks: (B:91:0x0283, B:122:0x031b, B:125:0x0323, B:129:0x032c, B:130:0x032e, B:164:0x03cc, B:167:0x03de, B:168:0x03e0, B:170:0x03fd, B:172:0x0401, B:176:0x0408, B:178:0x040e, B:181:0x0413, B:183:0x0419, B:185:0x0421, B:187:0x0438, B:189:0x043f, B:191:0x04a2, B:192:0x04a4, B:225:0x0518, B:271:0x05a9, B:296:0x05f2, B:298:0x05fb, B:301:0x0608, B:303:0x060c, B:326:0x0667, B:328:0x066f, B:331:0x0677, B:334:0x06ac, B:336:0x06d0, B:338:0x06d6, B:340:0x06f9, B:342:0x06ff, B:345:0x0706, B:346:0x0708, B:365:0x0775, B:366:0x0798, B:393:0x07d5, B:413:0x083e, B:414:0x0847, B:291:0x05e7, B:94:0x028b, B:97:0x029d, B:100:0x02a6, B:101:0x02d1, B:102:0x02d2, B:104:0x02d9, B:106:0x02df, B:108:0x02ef, B:110:0x02f4, B:451:0x08b0, B:452:0x08e8, B:67:0x01d7, B:69:0x01dd, B:70:0x01e7, B:72:0x0205, B:75:0x020e, B:76:0x0239, B:77:0x023a), top: B:633:0x0283 }] */
    /* JADX WARN: Code duplicated, block: B:333:0x06ab  */
    /* JADX WARN: Code duplicated, block: B:336:0x06d0 A[Catch: Exception -> 0x07a3, UnknownHostException -> 0x07a9, ConnectTimeoutException -> 0x07b3, SocketException -> 0x07bd, SocketTimeoutException -> 0x07c7, CheckMd5Exception -> 0x097a, all -> 0x0c04, TryCatch #43 {CheckMd5Exception -> 0x097a, blocks: (B:91:0x0283, B:122:0x031b, B:125:0x0323, B:129:0x032c, B:130:0x032e, B:164:0x03cc, B:167:0x03de, B:168:0x03e0, B:170:0x03fd, B:172:0x0401, B:176:0x0408, B:178:0x040e, B:181:0x0413, B:183:0x0419, B:185:0x0421, B:187:0x0438, B:189:0x043f, B:191:0x04a2, B:192:0x04a4, B:225:0x0518, B:271:0x05a9, B:296:0x05f2, B:298:0x05fb, B:301:0x0608, B:303:0x060c, B:326:0x0667, B:328:0x066f, B:331:0x0677, B:334:0x06ac, B:336:0x06d0, B:338:0x06d6, B:340:0x06f9, B:342:0x06ff, B:345:0x0706, B:346:0x0708, B:365:0x0775, B:366:0x0798, B:393:0x07d5, B:413:0x083e, B:414:0x0847, B:291:0x05e7, B:94:0x028b, B:97:0x029d, B:100:0x02a6, B:101:0x02d1, B:102:0x02d2, B:104:0x02d9, B:106:0x02df, B:108:0x02ef, B:110:0x02f4, B:451:0x08b0, B:452:0x08e8, B:67:0x01d7, B:69:0x01dd, B:70:0x01e7, B:72:0x0205, B:75:0x020e, B:76:0x0239, B:77:0x023a), top: B:633:0x0283 }] */
    /* JADX WARN: Code duplicated, block: B:396:0x07f2 A[Catch: Exception -> 0x07fd, TRY_LEAVE, TryCatch #32 {Exception -> 0x07fd, blocks: (B:394:0x07ed, B:396:0x07f2), top: B:634:0x07ed }] */
    /* JADX WARN: Code duplicated, block: B:539:0x0a4d A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:544:0x0a58 A[Catch: Exception -> 0x0a53, TRY_LEAVE, TryCatch #129 {Exception -> 0x0a53, blocks: (B:540:0x0a4f, B:544:0x0a58), top: B:650:0x0a4f }] */
    /* JADX WARN: Code duplicated, block: B:555:0x0ab9 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:560:0x0ac4 A[Catch: Exception -> 0x0abf, TRY_LEAVE, TryCatch #61 {Exception -> 0x0abf, blocks: (B:556:0x0abb, B:560:0x0ac4), top: B:638:0x0abb }] */
    /* JADX WARN: Code duplicated, block: B:570:0x0b14 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:575:0x0b1f A[Catch: Exception -> 0x0b1a, TRY_LEAVE, TryCatch #116 {Exception -> 0x0b1a, blocks: (B:571:0x0b16, B:575:0x0b1f), top: B:646:0x0b16 }] */
    /* JADX WARN: Code duplicated, block: B:585:0x0b70 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:590:0x0b7b A[Catch: Exception -> 0x0b76, TRY_LEAVE, TryCatch #78 {Exception -> 0x0b76, blocks: (B:586:0x0b72, B:590:0x0b7b), top: B:640:0x0b72 }] */
    /* JADX WARN: Code duplicated, block: B:600:0x0bcb A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:605:0x0bd6 A[Catch: Exception -> 0x0bd1, TRY_LEAVE, TryCatch #59 {Exception -> 0x0bd1, blocks: (B:601:0x0bcd, B:605:0x0bd6), top: B:636:0x0bcd }] */
    /* JADX WARN: Code duplicated, block: B:621:0x0c11 A[Catch: Exception -> 0x0c0c, TRY_LEAVE, TryCatch #22 {Exception -> 0x0c0c, blocks: (B:617:0x0c08, B:621:0x0c11), top: B:631:0x0c08 }] */
    /* JADX WARN: Code duplicated, block: B:629:0x05a9 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:631:0x0c08 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:636:0x0bcd A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:638:0x0abb A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:640:0x0b72 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:646:0x0b16 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:650:0x0a4f A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:660:0x0323 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:66:0x01d6  */
    /* JADX WARN: Code duplicated, block: B:673:0x029d A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:678:0x0677 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:688:0x02df A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:690:0x0608 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:69:0x01dd A[Catch: Exception -> 0x094c, UnknownHostException -> 0x0958, ConnectTimeoutException -> 0x0960, SocketException -> 0x0968, SocketTimeoutException -> 0x0971, CheckMd5Exception -> 0x097a, all -> 0x0c04, TRY_LEAVE, TryCatch #43 {CheckMd5Exception -> 0x097a, blocks: (B:91:0x0283, B:122:0x031b, B:125:0x0323, B:129:0x032c, B:130:0x032e, B:164:0x03cc, B:167:0x03de, B:168:0x03e0, B:170:0x03fd, B:172:0x0401, B:176:0x0408, B:178:0x040e, B:181:0x0413, B:183:0x0419, B:185:0x0421, B:187:0x0438, B:189:0x043f, B:191:0x04a2, B:192:0x04a4, B:225:0x0518, B:271:0x05a9, B:296:0x05f2, B:298:0x05fb, B:301:0x0608, B:303:0x060c, B:326:0x0667, B:328:0x066f, B:331:0x0677, B:334:0x06ac, B:336:0x06d0, B:338:0x06d6, B:340:0x06f9, B:342:0x06ff, B:345:0x0706, B:346:0x0708, B:365:0x0775, B:366:0x0798, B:393:0x07d5, B:413:0x083e, B:414:0x0847, B:291:0x05e7, B:94:0x028b, B:97:0x029d, B:100:0x02a6, B:101:0x02d1, B:102:0x02d2, B:104:0x02d9, B:106:0x02df, B:108:0x02ef, B:110:0x02f4, B:451:0x08b0, B:452:0x08e8, B:67:0x01d7, B:69:0x01dd, B:70:0x01e7, B:72:0x0205, B:75:0x020e, B:76:0x0239, B:77:0x023a), top: B:633:0x0283 }] */
    /* JADX WARN: Code duplicated, block: B:702:0x02a6 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:703:0x08b0 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:704:0x0838 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:705:0x0833 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:706:0x07d1 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:707:0x0773 A[ADDED_TO_REGION, REMOVE, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:712:0x0a7b A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:713:0x0ad6 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:714:0x0b32 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:715:0x0b8d A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:716:0x0bf4 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:717:0x0be8 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:719:0x0be8 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:720:0x0be8 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:721:0x0be8 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:722:0x0be8 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:734:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:736:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:740:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:744:? A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:94:0x028b A[Catch: Exception -> 0x090c, UnknownHostException -> 0x091c, ConnectTimeoutException -> 0x0928, SocketException -> 0x0934, SocketTimeoutException -> 0x0940, CheckMd5Exception -> 0x097a, all -> 0x0c04, TRY_LEAVE, TryCatch #23 {Exception -> 0x090c, blocks: (B:91:0x0283, B:94:0x028b, B:97:0x029d, B:100:0x02a6, B:101:0x02d1, B:102:0x02d2, B:104:0x02d9, B:70:0x01e7, B:72:0x0205, B:75:0x020e, B:76:0x0239, B:77:0x023a), top: B:633:0x0283 }] */
    /* JADX WARN: Code duplicated, block: B:99:0x02a5  */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r15v1 */
    /* JADX WARN: Type inference failed for: r15v10 */
    /* JADX WARN: Type inference failed for: r15v103 */
    /* JADX WARN: Type inference failed for: r15v108 */
    /* JADX WARN: Type inference failed for: r15v109 */
    /* JADX WARN: Type inference failed for: r15v11 */
    /* JADX WARN: Type inference failed for: r15v110 */
    /* JADX WARN: Type inference failed for: r15v111 */
    /* JADX WARN: Type inference failed for: r15v112 */
    /* JADX WARN: Type inference failed for: r15v113 */
    /* JADX WARN: Type inference failed for: r15v114 */
    /* JADX WARN: Type inference failed for: r15v115 */
    /* JADX WARN: Type inference failed for: r15v116 */
    /* JADX WARN: Type inference failed for: r15v117 */
    /* JADX WARN: Type inference failed for: r15v118 */
    /* JADX WARN: Type inference failed for: r15v119 */
    /* JADX WARN: Type inference failed for: r15v12 */
    /* JADX WARN: Type inference failed for: r15v120 */
    /* JADX WARN: Type inference failed for: r15v121 */
    /* JADX WARN: Type inference failed for: r15v122 */
    /* JADX WARN: Type inference failed for: r15v123 */
    /* JADX WARN: Type inference failed for: r15v124 */
    /* JADX WARN: Type inference failed for: r15v125 */
    /* JADX WARN: Type inference failed for: r15v126 */
    /* JADX WARN: Type inference failed for: r15v127, types: [java.io.File] */
    /* JADX WARN: Type inference failed for: r15v128 */
    /* JADX WARN: Type inference failed for: r15v129 */
    /* JADX WARN: Type inference failed for: r15v13 */
    /* JADX WARN: Type inference failed for: r15v130 */
    /* JADX WARN: Type inference failed for: r15v131 */
    /* JADX WARN: Type inference failed for: r15v132 */
    /* JADX WARN: Type inference failed for: r15v133 */
    /* JADX WARN: Type inference failed for: r15v134 */
    /* JADX WARN: Type inference failed for: r15v135 */
    /* JADX WARN: Type inference failed for: r15v136 */
    /* JADX WARN: Type inference failed for: r15v137 */
    /* JADX WARN: Type inference failed for: r15v138 */
    /* JADX WARN: Type inference failed for: r15v139 */
    /* JADX WARN: Type inference failed for: r15v14 */
    /* JADX WARN: Type inference failed for: r15v141 */
    /* JADX WARN: Type inference failed for: r15v142 */
    /* JADX WARN: Type inference failed for: r15v143 */
    /* JADX WARN: Type inference failed for: r15v144 */
    /* JADX WARN: Type inference failed for: r15v145 */
    /* JADX WARN: Type inference failed for: r15v146 */
    /* JADX WARN: Type inference failed for: r15v148 */
    /* JADX WARN: Type inference failed for: r15v149 */
    /* JADX WARN: Type inference failed for: r15v15 */
    /* JADX WARN: Type inference failed for: r15v150 */
    /* JADX WARN: Type inference failed for: r15v151 */
    /* JADX WARN: Type inference failed for: r15v152 */
    /* JADX WARN: Type inference failed for: r15v153 */
    /* JADX WARN: Type inference failed for: r15v154 */
    /* JADX WARN: Type inference failed for: r15v155 */
    /* JADX WARN: Type inference failed for: r15v156 */
    /* JADX WARN: Type inference failed for: r15v157 */
    /* JADX WARN: Type inference failed for: r15v158 */
    /* JADX WARN: Type inference failed for: r15v159 */
    /* JADX WARN: Type inference failed for: r15v16 */
    /* JADX WARN: Type inference failed for: r15v160 */
    /* JADX WARN: Type inference failed for: r15v161 */
    /* JADX WARN: Type inference failed for: r15v162 */
    /* JADX WARN: Type inference failed for: r15v163 */
    /* JADX WARN: Type inference failed for: r15v164 */
    /* JADX WARN: Type inference failed for: r15v165 */
    /* JADX WARN: Type inference failed for: r15v166 */
    /* JADX WARN: Type inference failed for: r15v167 */
    /* JADX WARN: Type inference failed for: r15v168 */
    /* JADX WARN: Type inference failed for: r15v169 */
    /* JADX WARN: Type inference failed for: r15v17 */
    /* JADX WARN: Type inference failed for: r15v170 */
    /* JADX WARN: Type inference failed for: r15v171 */
    /* JADX WARN: Type inference failed for: r15v172 */
    /* JADX WARN: Type inference failed for: r15v173 */
    /* JADX WARN: Type inference failed for: r15v174 */
    /* JADX WARN: Type inference failed for: r15v175 */
    /* JADX WARN: Type inference failed for: r15v176 */
    /* JADX WARN: Type inference failed for: r15v177 */
    /* JADX WARN: Type inference failed for: r15v178 */
    /* JADX WARN: Type inference failed for: r15v179 */
    /* JADX WARN: Type inference failed for: r15v18 */
    /* JADX WARN: Type inference failed for: r15v180 */
    /* JADX WARN: Type inference failed for: r15v181 */
    /* JADX WARN: Type inference failed for: r15v182 */
    /* JADX WARN: Type inference failed for: r15v183 */
    /* JADX WARN: Type inference failed for: r15v184 */
    /* JADX WARN: Type inference failed for: r15v185 */
    /* JADX WARN: Type inference failed for: r15v186 */
    /* JADX WARN: Type inference failed for: r15v187 */
    /* JADX WARN: Type inference failed for: r15v188 */
    /* JADX WARN: Type inference failed for: r15v189 */
    /* JADX WARN: Type inference failed for: r15v19 */
    /* JADX WARN: Type inference failed for: r15v190 */
    /* JADX WARN: Type inference failed for: r15v191 */
    /* JADX WARN: Type inference failed for: r15v192 */
    /* JADX WARN: Type inference failed for: r15v193 */
    /* JADX WARN: Type inference failed for: r15v194 */
    /* JADX WARN: Type inference failed for: r15v195 */
    /* JADX WARN: Type inference failed for: r15v196 */
    /* JADX WARN: Type inference failed for: r15v197 */
    /* JADX WARN: Type inference failed for: r15v198 */
    /* JADX WARN: Type inference failed for: r15v199 */
    /* JADX WARN: Type inference failed for: r15v2 */
    /* JADX WARN: Type inference failed for: r15v20 */
    /* JADX WARN: Type inference failed for: r15v200 */
    /* JADX WARN: Type inference failed for: r15v201 */
    /* JADX WARN: Type inference failed for: r15v202 */
    /* JADX WARN: Type inference failed for: r15v203 */
    /* JADX WARN: Type inference failed for: r15v204 */
    /* JADX WARN: Type inference failed for: r15v205 */
    /* JADX WARN: Type inference failed for: r15v206 */
    /* JADX WARN: Type inference failed for: r15v207 */
    /* JADX WARN: Type inference failed for: r15v208 */
    /* JADX WARN: Type inference failed for: r15v209 */
    /* JADX WARN: Type inference failed for: r15v210 */
    /* JADX WARN: Type inference failed for: r15v211 */
    /* JADX WARN: Type inference failed for: r15v212 */
    /* JADX WARN: Type inference failed for: r15v213 */
    /* JADX WARN: Type inference failed for: r15v214 */
    /* JADX WARN: Type inference failed for: r15v215 */
    /* JADX WARN: Type inference failed for: r15v216 */
    /* JADX WARN: Type inference failed for: r15v217 */
    /* JADX WARN: Type inference failed for: r15v3 */
    /* JADX WARN: Type inference failed for: r15v36 */
    /* JADX WARN: Type inference failed for: r15v39 */
    /* JADX WARN: Type inference failed for: r15v4 */
    /* JADX WARN: Type inference failed for: r15v40 */
    /* JADX WARN: Type inference failed for: r15v41 */
    /* JADX WARN: Type inference failed for: r15v42 */
    /* JADX WARN: Type inference failed for: r15v43 */
    /* JADX WARN: Type inference failed for: r15v44 */
    /* JADX WARN: Type inference failed for: r15v45 */
    /* JADX WARN: Type inference failed for: r15v46 */
    /* JADX WARN: Type inference failed for: r15v47 */
    /* JADX WARN: Type inference failed for: r15v5 */
    /* JADX WARN: Type inference failed for: r15v57 */
    /* JADX WARN: Type inference failed for: r15v6 */
    /* JADX WARN: Type inference failed for: r15v7 */
    /* JADX WARN: Type inference failed for: r15v72 */
    /* JADX WARN: Type inference failed for: r15v77 */
    /* JADX WARN: Type inference failed for: r15v78 */
    /* JADX WARN: Type inference failed for: r15v79 */
    /* JADX WARN: Type inference failed for: r15v8 */
    /* JADX WARN: Type inference failed for: r15v80 */
    /* JADX WARN: Type inference failed for: r15v81 */
    /* JADX WARN: Type inference failed for: r15v82 */
    /* JADX WARN: Type inference failed for: r15v83 */
    /* JADX WARN: Type inference failed for: r15v84 */
    /* JADX WARN: Type inference failed for: r15v85 */
    /* JADX WARN: Type inference failed for: r15v86 */
    /* JADX WARN: Type inference failed for: r15v87 */
    /* JADX WARN: Type inference failed for: r15v89 */
    /* JADX WARN: Type inference failed for: r15v9 */
    /* JADX WARN: Type inference failed for: r15v90 */
    /* JADX WARN: Type inference failed for: r15v91 */
    /* JADX WARN: Type inference failed for: r15v92 */
    /* JADX WARN: Type inference failed for: r15v93 */
    /* JADX WARN: Type inference failed for: r15v94 */
    /* JADX WARN: Type inference failed for: r25v0 */
    /* JADX WARN: Type inference failed for: r25v1, types: [java.io.File] */
    /* JADX WARN: Type inference failed for: r25v10 */
    /* JADX WARN: Type inference failed for: r25v11 */
    /* JADX WARN: Type inference failed for: r25v12 */
    /* JADX WARN: Type inference failed for: r25v13 */
    /* JADX WARN: Type inference failed for: r25v14 */
    /* JADX WARN: Type inference failed for: r25v15 */
    /* JADX WARN: Type inference failed for: r25v16 */
    /* JADX WARN: Type inference failed for: r25v17 */
    /* JADX WARN: Type inference failed for: r25v18 */
    /* JADX WARN: Type inference failed for: r25v19 */
    /* JADX WARN: Type inference failed for: r25v2 */
    /* JADX WARN: Type inference failed for: r25v20 */
    /* JADX WARN: Type inference failed for: r25v21 */
    /* JADX WARN: Type inference failed for: r25v3 */
    /* JADX WARN: Type inference failed for: r25v4 */
    /* JADX WARN: Type inference failed for: r25v5 */
    /* JADX WARN: Type inference failed for: r25v6 */
    /* JADX WARN: Type inference failed for: r25v7 */
    /* JADX WARN: Type inference failed for: r25v8 */
    /* JADX WARN: Type inference failed for: r25v9 */
    /* JADX WARN: Type inference failed for: r6v10 */
    /* JADX WARN: Type inference failed for: r6v100 */
    /* JADX WARN: Type inference failed for: r6v101 */
    /* JADX WARN: Type inference failed for: r6v102 */
    /* JADX WARN: Type inference failed for: r6v103 */
    /* JADX WARN: Type inference failed for: r6v11 */
    /* JADX WARN: Type inference failed for: r6v110 */
    /* JADX WARN: Type inference failed for: r6v111 */
    /* JADX WARN: Type inference failed for: r6v112 */
    /* JADX WARN: Type inference failed for: r6v113 */
    /* JADX WARN: Type inference failed for: r6v114 */
    /* JADX WARN: Type inference failed for: r6v118 */
    /* JADX WARN: Type inference failed for: r6v119 */
    /* JADX WARN: Type inference failed for: r6v12 */
    /* JADX WARN: Type inference failed for: r6v120 */
    /* JADX WARN: Type inference failed for: r6v121 */
    /* JADX WARN: Type inference failed for: r6v122 */
    /* JADX WARN: Type inference failed for: r6v123 */
    /* JADX WARN: Type inference failed for: r6v124 */
    /* JADX WARN: Type inference failed for: r6v125 */
    /* JADX WARN: Type inference failed for: r6v126 */
    /* JADX WARN: Type inference failed for: r6v127 */
    /* JADX WARN: Type inference failed for: r6v128 */
    /* JADX WARN: Type inference failed for: r6v129 */
    /* JADX WARN: Type inference failed for: r6v13 */
    /* JADX WARN: Type inference failed for: r6v14 */
    /* JADX WARN: Type inference failed for: r6v140 */
    /* JADX WARN: Type inference failed for: r6v141 */
    /* JADX WARN: Type inference failed for: r6v142 */
    /* JADX WARN: Type inference failed for: r6v143 */
    /* JADX WARN: Type inference failed for: r6v144 */
    /* JADX WARN: Type inference failed for: r6v145 */
    /* JADX WARN: Type inference failed for: r6v146 */
    /* JADX WARN: Type inference failed for: r6v147 */
    /* JADX WARN: Type inference failed for: r6v148 */
    /* JADX WARN: Type inference failed for: r6v149 */
    /* JADX WARN: Type inference failed for: r6v15 */
    /* JADX WARN: Type inference failed for: r6v150 */
    /* JADX WARN: Type inference failed for: r6v151 */
    /* JADX WARN: Type inference failed for: r6v152 */
    /* JADX WARN: Type inference failed for: r6v153 */
    /* JADX WARN: Type inference failed for: r6v154 */
    /* JADX WARN: Type inference failed for: r6v155 */
    /* JADX WARN: Type inference failed for: r6v156 */
    /* JADX WARN: Type inference failed for: r6v157 */
    /* JADX WARN: Type inference failed for: r6v158 */
    /* JADX WARN: Type inference failed for: r6v159 */
    /* JADX WARN: Type inference failed for: r6v16 */
    /* JADX WARN: Type inference failed for: r6v160 */
    /* JADX WARN: Type inference failed for: r6v161 */
    /* JADX WARN: Type inference failed for: r6v162 */
    /* JADX WARN: Type inference failed for: r6v163 */
    /* JADX WARN: Type inference failed for: r6v164 */
    /* JADX WARN: Type inference failed for: r6v165 */
    /* JADX WARN: Type inference failed for: r6v166 */
    /* JADX WARN: Type inference failed for: r6v167 */
    /* JADX WARN: Type inference failed for: r6v168 */
    /* JADX WARN: Type inference failed for: r6v169 */
    /* JADX WARN: Type inference failed for: r6v17 */
    /* JADX WARN: Type inference failed for: r6v170 */
    /* JADX WARN: Type inference failed for: r6v171 */
    /* JADX WARN: Type inference failed for: r6v172 */
    /* JADX WARN: Type inference failed for: r6v173 */
    /* JADX WARN: Type inference failed for: r6v174 */
    /* JADX WARN: Type inference failed for: r6v175 */
    /* JADX WARN: Type inference failed for: r6v176 */
    /* JADX WARN: Type inference failed for: r6v177 */
    /* JADX WARN: Type inference failed for: r6v178 */
    /* JADX WARN: Type inference failed for: r6v179 */
    /* JADX WARN: Type inference failed for: r6v18 */
    /* JADX WARN: Type inference failed for: r6v180 */
    /* JADX WARN: Type inference failed for: r6v181 */
    /* JADX WARN: Type inference failed for: r6v182 */
    /* JADX WARN: Type inference failed for: r6v183 */
    /* JADX WARN: Type inference failed for: r6v184 */
    /* JADX WARN: Type inference failed for: r6v185 */
    /* JADX WARN: Type inference failed for: r6v186 */
    /* JADX WARN: Type inference failed for: r6v187 */
    /* JADX WARN: Type inference failed for: r6v188 */
    /* JADX WARN: Type inference failed for: r6v189 */
    /* JADX WARN: Type inference failed for: r6v19 */
    /* JADX WARN: Type inference failed for: r6v190 */
    /* JADX WARN: Type inference failed for: r6v191 */
    /* JADX WARN: Type inference failed for: r6v192 */
    /* JADX WARN: Type inference failed for: r6v20 */
    /* JADX WARN: Type inference failed for: r6v21 */
    /* JADX WARN: Type inference failed for: r6v22 */
    /* JADX WARN: Type inference failed for: r6v23 */
    /* JADX WARN: Type inference failed for: r6v24 */
    /* JADX WARN: Type inference failed for: r6v25 */
    /* JADX WARN: Type inference failed for: r6v26 */
    /* JADX WARN: Type inference failed for: r6v37 */
    /* JADX WARN: Type inference failed for: r6v38 */
    /* JADX WARN: Type inference failed for: r6v39 */
    /* JADX WARN: Type inference failed for: r6v40 */
    /* JADX WARN: Type inference failed for: r6v41 */
    /* JADX WARN: Type inference failed for: r6v42 */
    /* JADX WARN: Type inference failed for: r6v43 */
    /* JADX WARN: Type inference failed for: r6v44 */
    /* JADX WARN: Type inference failed for: r6v45 */
    /* JADX WARN: Type inference failed for: r6v46 */
    /* JADX WARN: Type inference failed for: r6v47 */
    /* JADX WARN: Type inference failed for: r6v48 */
    /* JADX WARN: Type inference failed for: r6v49 */
    /* JADX WARN: Type inference failed for: r6v5, types: [java.io.File] */
    /* JADX WARN: Type inference failed for: r6v50 */
    /* JADX WARN: Type inference failed for: r6v51 */
    /* JADX WARN: Type inference failed for: r6v52 */
    /* JADX WARN: Type inference failed for: r6v53 */
    /* JADX WARN: Type inference failed for: r6v54 */
    /* JADX WARN: Type inference failed for: r6v55 */
    /* JADX WARN: Type inference failed for: r6v56 */
    /* JADX WARN: Type inference failed for: r6v57 */
    /* JADX WARN: Type inference failed for: r6v58 */
    /* JADX WARN: Type inference failed for: r6v59 */
    /* JADX WARN: Type inference failed for: r6v6 */
    /* JADX WARN: Type inference failed for: r6v60 */
    /* JADX WARN: Type inference failed for: r6v61 */
    /* JADX WARN: Type inference failed for: r6v62 */
    /* JADX WARN: Type inference failed for: r6v63 */
    /* JADX WARN: Type inference failed for: r6v64 */
    /* JADX WARN: Type inference failed for: r6v65 */
    /* JADX WARN: Type inference failed for: r6v66 */
    /* JADX WARN: Type inference failed for: r6v67 */
    /* JADX WARN: Type inference failed for: r6v68 */
    /* JADX WARN: Type inference failed for: r6v69 */
    /* JADX WARN: Type inference failed for: r6v7 */
    /* JADX WARN: Type inference failed for: r6v70 */
    /* JADX WARN: Type inference failed for: r6v71 */
    /* JADX WARN: Type inference failed for: r6v72 */
    /* JADX WARN: Type inference failed for: r6v73 */
    /* JADX WARN: Type inference failed for: r6v74 */
    /* JADX WARN: Type inference failed for: r6v75 */
    /* JADX WARN: Type inference failed for: r6v76 */
    /* JADX WARN: Type inference failed for: r6v77 */
    /* JADX WARN: Type inference failed for: r6v78 */
    /* JADX WARN: Type inference failed for: r6v79 */
    /* JADX WARN: Type inference failed for: r6v8 */
    /* JADX WARN: Type inference failed for: r6v80 */
    /* JADX WARN: Type inference failed for: r6v81 */
    /* JADX WARN: Type inference failed for: r6v82 */
    /* JADX WARN: Type inference failed for: r6v83 */
    /* JADX WARN: Type inference failed for: r6v84 */
    /* JADX WARN: Type inference failed for: r6v85 */
    /* JADX WARN: Type inference failed for: r6v86 */
    /* JADX WARN: Type inference failed for: r6v87 */
    /* JADX WARN: Type inference failed for: r6v88 */
    /* JADX WARN: Type inference failed for: r6v89 */
    /* JADX WARN: Type inference failed for: r6v9 */
    /* JADX WARN: Type inference failed for: r6v90 */
    /* JADX WARN: Type inference failed for: r6v91 */
    /* JADX WARN: Type inference failed for: r6v92 */
    /* JADX WARN: Type inference failed for: r6v93 */
    /* JADX WARN: Type inference failed for: r6v94 */
    /* JADX WARN: Type inference failed for: r6v95 */
    /* JADX WARN: Type inference failed for: r6v96 */
    /* JADX WARN: Type inference failed for: r6v99 */
    /* JADX WARN: Type inference failed for: r8v10 */
    /* JADX WARN: Type inference failed for: r8v100 */
    /* JADX WARN: Type inference failed for: r8v101 */
    /* JADX WARN: Type inference failed for: r8v102 */
    /* JADX WARN: Type inference failed for: r8v103 */
    /* JADX WARN: Type inference failed for: r8v104 */
    /* JADX WARN: Type inference failed for: r8v105 */
    /* JADX WARN: Type inference failed for: r8v106 */
    /* JADX WARN: Type inference failed for: r8v107 */
    /* JADX WARN: Type inference failed for: r8v108 */
    /* JADX WARN: Type inference failed for: r8v109 */
    /* JADX WARN: Type inference failed for: r8v11 */
    /* JADX WARN: Type inference failed for: r8v110 */
    /* JADX WARN: Type inference failed for: r8v111 */
    /* JADX WARN: Type inference failed for: r8v112 */
    /* JADX WARN: Type inference failed for: r8v113 */
    /* JADX WARN: Type inference failed for: r8v114 */
    /* JADX WARN: Type inference failed for: r8v115 */
    /* JADX WARN: Type inference failed for: r8v116 */
    /* JADX WARN: Type inference failed for: r8v117 */
    /* JADX WARN: Type inference failed for: r8v118 */
    /* JADX WARN: Type inference failed for: r8v119 */
    /* JADX WARN: Type inference failed for: r8v12 */
    /* JADX WARN: Type inference failed for: r8v120 */
    /* JADX WARN: Type inference failed for: r8v121 */
    /* JADX WARN: Type inference failed for: r8v122 */
    /* JADX WARN: Type inference failed for: r8v123 */
    /* JADX WARN: Type inference failed for: r8v124 */
    /* JADX WARN: Type inference failed for: r8v125 */
    /* JADX WARN: Type inference failed for: r8v126 */
    /* JADX WARN: Type inference failed for: r8v127 */
    /* JADX WARN: Type inference failed for: r8v128 */
    /* JADX WARN: Type inference failed for: r8v129 */
    /* JADX WARN: Type inference failed for: r8v13 */
    /* JADX WARN: Type inference failed for: r8v130 */
    /* JADX WARN: Type inference failed for: r8v131 */
    /* JADX WARN: Type inference failed for: r8v132 */
    /* JADX WARN: Type inference failed for: r8v133 */
    /* JADX WARN: Type inference failed for: r8v134 */
    /* JADX WARN: Type inference failed for: r8v135 */
    /* JADX WARN: Type inference failed for: r8v136 */
    /* JADX WARN: Type inference failed for: r8v137 */
    /* JADX WARN: Type inference failed for: r8v138 */
    /* JADX WARN: Type inference failed for: r8v139 */
    /* JADX WARN: Type inference failed for: r8v14 */
    /* JADX WARN: Type inference failed for: r8v140 */
    /* JADX WARN: Type inference failed for: r8v141 */
    /* JADX WARN: Type inference failed for: r8v142 */
    /* JADX WARN: Type inference failed for: r8v143 */
    /* JADX WARN: Type inference failed for: r8v144 */
    /* JADX WARN: Type inference failed for: r8v145 */
    /* JADX WARN: Type inference failed for: r8v146 */
    /* JADX WARN: Type inference failed for: r8v147 */
    /* JADX WARN: Type inference failed for: r8v148 */
    /* JADX WARN: Type inference failed for: r8v149 */
    /* JADX WARN: Type inference failed for: r8v15 */
    /* JADX WARN: Type inference failed for: r8v150 */
    /* JADX WARN: Type inference failed for: r8v151 */
    /* JADX WARN: Type inference failed for: r8v152 */
    /* JADX WARN: Type inference failed for: r8v153 */
    /* JADX WARN: Type inference failed for: r8v154 */
    /* JADX WARN: Type inference failed for: r8v155 */
    /* JADX WARN: Type inference failed for: r8v156 */
    /* JADX WARN: Type inference failed for: r8v157 */
    /* JADX WARN: Type inference failed for: r8v158 */
    /* JADX WARN: Type inference failed for: r8v159 */
    /* JADX WARN: Type inference failed for: r8v160 */
    /* JADX WARN: Type inference failed for: r8v161 */
    /* JADX WARN: Type inference failed for: r8v162 */
    /* JADX WARN: Type inference failed for: r8v163 */
    /* JADX WARN: Type inference failed for: r8v168 */
    /* JADX WARN: Type inference failed for: r8v17, types: [java.io.RandomAccessFile] */
    /* JADX WARN: Type inference failed for: r8v18, types: [java.io.RandomAccessFile] */
    /* JADX WARN: Type inference failed for: r8v19, types: [java.io.RandomAccessFile] */
    /* JADX WARN: Type inference failed for: r8v20, types: [java.io.RandomAccessFile] */
    /* JADX WARN: Type inference failed for: r8v21, types: [java.io.RandomAccessFile] */
    /* JADX WARN: Type inference failed for: r8v22, types: [java.io.RandomAccessFile] */
    /* JADX WARN: Type inference failed for: r8v23 */
    /* JADX WARN: Type inference failed for: r8v24 */
    /* JADX WARN: Type inference failed for: r8v25 */
    /* JADX WARN: Type inference failed for: r8v26 */
    /* JADX WARN: Type inference failed for: r8v27 */
    /* JADX WARN: Type inference failed for: r8v28 */
    /* JADX WARN: Type inference failed for: r8v29 */
    /* JADX WARN: Type inference failed for: r8v30 */
    /* JADX WARN: Type inference failed for: r8v31 */
    /* JADX WARN: Type inference failed for: r8v36 */
    /* JADX WARN: Type inference failed for: r8v38 */
    /* JADX WARN: Type inference failed for: r8v43 */
    /* JADX WARN: Type inference failed for: r8v44 */
    /* JADX WARN: Type inference failed for: r8v45 */
    /* JADX WARN: Type inference failed for: r8v46 */
    /* JADX WARN: Type inference failed for: r8v47 */
    /* JADX WARN: Type inference failed for: r8v48 */
    /* JADX WARN: Type inference failed for: r8v49, types: [int] */
    /* JADX WARN: Type inference failed for: r8v50 */
    /* JADX WARN: Type inference failed for: r8v51 */
    /* JADX WARN: Type inference failed for: r8v52 */
    /* JADX WARN: Type inference failed for: r8v53 */
    /* JADX WARN: Type inference failed for: r8v54 */
    /* JADX WARN: Type inference failed for: r8v55 */
    /* JADX WARN: Type inference failed for: r8v56 */
    /* JADX WARN: Type inference failed for: r8v57 */
    /* JADX WARN: Type inference failed for: r8v58 */
    /* JADX WARN: Type inference failed for: r8v61 */
    /* JADX WARN: Type inference failed for: r8v62 */
    /* JADX WARN: Type inference failed for: r8v63 */
    /* JADX WARN: Type inference failed for: r8v64 */
    /* JADX WARN: Type inference failed for: r8v65 */
    /* JADX WARN: Type inference failed for: r8v66 */
    /* JADX WARN: Type inference failed for: r8v67 */
    /* JADX WARN: Type inference failed for: r8v68 */
    /* JADX WARN: Type inference failed for: r8v69 */
    /* JADX WARN: Type inference failed for: r8v70 */
    /* JADX WARN: Type inference failed for: r8v71 */
    /* JADX WARN: Type inference failed for: r8v72 */
    /* JADX WARN: Type inference failed for: r8v73 */
    /* JADX WARN: Type inference failed for: r8v74 */
    /* JADX WARN: Type inference failed for: r8v75 */
    /* JADX WARN: Type inference failed for: r8v76 */
    /* JADX WARN: Type inference failed for: r8v77 */
    /* JADX WARN: Type inference failed for: r8v78, types: [java.io.RandomAccessFile] */
    /* JADX WARN: Type inference failed for: r8v79 */
    /* JADX WARN: Type inference failed for: r8v89 */
    /* JADX WARN: Type inference failed for: r8v90 */
    /* JADX WARN: Type inference failed for: r8v91 */
    /* JADX WARN: Type inference failed for: r8v92 */
    /* JADX WARN: Type inference failed for: r8v93 */
    /* JADX WARN: Type inference failed for: r8v94 */
    /* JADX WARN: Type inference failed for: r8v95 */
    /* JADX WARN: Type inference failed for: r8v96 */
    /* JADX WARN: Type inference failed for: r8v97 */
    /* JADX WARN: Type inference failed for: r8v98 */
    /* JADX WARN: Type inference failed for: r8v99 */
    /* JADX WARN: Type inference failed for: r9v0 */
    /* JADX WARN: Type inference failed for: r9v1 */
    /* JADX WARN: Type inference failed for: r9v103 */
    /* JADX WARN: Type inference failed for: r9v104 */
    /* JADX WARN: Type inference failed for: r9v105 */
    /* JADX WARN: Type inference failed for: r9v106 */
    /* JADX WARN: Type inference failed for: r9v107 */
    /* JADX WARN: Type inference failed for: r9v108 */
    /* JADX WARN: Type inference failed for: r9v109 */
    /* JADX WARN: Type inference failed for: r9v110 */
    /* JADX WARN: Type inference failed for: r9v12 */
    /* JADX WARN: Type inference failed for: r9v32 */
    /* JADX WARN: Type inference failed for: r9v34 */
    /* JADX WARN: Type inference failed for: r9v36 */
    /* JADX WARN: Type inference failed for: r9v38 */
    /* JADX WARN: Type inference failed for: r9v40 */
    /* JADX WARN: Type inference failed for: r9v49 */
    private void realDownload() throws Throwable {
        String newDownloadUrl;
        File file;
        ?? r15;
        ?? r6;
        ConnectTimeoutException connectTimeoutException;
        ?? r8;
        UnknownHostException unknownHostException;
        ?? r9;
        SocketTimeoutException socketTimeoutException;
        ?? r10;
        SocketException socketException;
        ?? r11;
        Throwable th;
        ?? r12;
        Exception exc;
        ?? r13;
        int i;
        Exception exc2;
        StringBuilder sb;
        int i2;
        int i3;
        int i4;
        int i5;
        ?? r16;
        ?? r7;
        ?? r14;
        ?? r17;
        ?? r18;
        ?? r19;
        ?? r110;
        ?? r20;
        ?? r21;
        ?? r111;
        ?? r22;
        ?? r23;
        ?? r24;
        RandomAccessFile randomAccessFile;
        RandomAccessFile randomAccessFile2;
        RandomAccessFile randomAccessFile3;
        RandomAccessFile randomAccessFile4;
        ?? r25;
        ?? r26;
        ?? r27;
        ?? r28;
        ?? r29;
        ?? r30;
        ?? r31;
        ?? r32;
        ?? r112;
        ?? r33;
        ?? r34;
        ?? r113;
        ?? r35;
        ?? r36;
        ?? r114;
        ?? r37;
        ?? r38;
        ?? r115;
        ?? r39;
        ?? r40;
        ?? r41;
        ?? r42;
        ?? r43;
        ?? r44;
        ?? r45;
        ?? r46;
        ?? r47;
        ?? r48;
        ?? r49;
        ?? r50;
        ?? r51;
        ?? r52;
        ?? r53;
        ?? r54;
        ?? r55;
        ?? r56;
        ?? r57;
        ?? r58;
        ?? r116;
        ?? r117;
        ?? r59;
        ?? r118;
        ?? r60;
        ?? r119;
        ?? r61;
        ?? r120;
        ?? r62;
        ?? r121;
        InputStream inputStream;
        byte[] bArr;
        ?? r122;
        ?? r123;
        ?? r124;
        ?? r125;
        ?? r126;
        ?? r127;
        String md5;
        ?? r128;
        ?? r129;
        ?? r210;
        ?? r130;
        ?? r211;
        ?? r131;
        ?? r212;
        ?? r132;
        ?? r213;
        ?? r133;
        ?? r214;
        ?? r63;
        int i6;
        ?? r134;
        ?? r135;
        ?? r136;
        ?? r137;
        ?? r64;
        RandomAccessFile randomAccessFile5;
        File fileCreatePatchedFile;
        String str = "retry time : ";
        String str2 = "download failed : ";
        File file2 = new File(Util.getDownloadDir(this.mContext));
        if (!file2.exists() && !file2.mkdirs()) {
            throw new CreateDirFailedException();
        }
        if (Util.isDownloadPatchFile(this.mContext)) {
            newDownloadUrl = PrefUtil.getPatchFileUrl(this.mContext);
            file = new File(Util.getPatchFileDownloadPath(this.mContext));
        } else {
            File file3 = new File(Util.getDownloadPath(this.mContext));
            newDownloadUrl = PrefUtil.getNewDownloadUrl(this.mContext);
            file = file3;
        }
        LogUtil.debugMsg("UpgradeDownloadTask path:" + file.getPath());
        boolean zExists = file.exists();
        ?? r65 = 2;
        long j = 0;
        String str3 = "";
        String str4 = TAG;
        if (!zExists || file.length() <= 0) {
            str3 = "";
            str4 = TAG;
            PrefUtil.removeDownloadFileSize(this.mContext);
            PrefUtil.removeDownloadProgress(this.mContext);
            PrefUtil.removeDownloadStatus(this.mContext);
        } else {
            int i7 = Integer.parseInt(PrefUtil.getDownloadStatus(this.mContext));
            if (i7 != 0) {
                if (i7 == 1) {
                    this.downloadStatus = 1;
                } else if (i7 != 2) {
                    if (i7 == 4) {
                        this.downloadStatus = 4;
                        String md6 = Util.getMD5(file);
                        String patchFileMD5 = PrefUtil.getPatchFileMD5(this.mContext);
                        if (md6 != null && md6.equalsIgnoreCase(patchFileMD5) && (fileCreatePatchedFile = UpdatePatchTool.createPatchedFile(this.mContext, new File(Util.getNewApkFilePath(this.mContext)), file)) != null && fileCreatePatchedFile.exists()) {
                            this.downloadStatus = 2;
                            PrefUtil.setDownloadStatus(this.mContext, "" + this.downloadStatus);
                            LogHelper.w(TAG, "download file patch success");
                            return;
                        }
                    }
                    str3 = "";
                    str4 = TAG;
                } else {
                    this.downloadStatus = 2;
                    this.downSize = Long.parseLong(PrefUtil.getDownloadSize(this.mContext));
                    this.fileSize = Long.parseLong(PrefUtil.getDownloadFileSize(this.mContext));
                    long length = file.length();
                    long j2 = this.downSize;
                    str3 = "";
                    long j3 = this.fileSize;
                    if (j2 == j3 && length == j2 && j3 > 0) {
                        this.doingRequest = false;
                        LogHelper.w(TAG, "download file size check pass, complete download. status: " + this.downloadStatus + " size : " + this.downSize);
                        return;
                    }
                    str4 = TAG;
                }
            }
            this.downSize = Long.parseLong(PrefUtil.getDownloadSize(this.mContext));
        }
        long j4 = this.downSize;
        this.downSize = j4 > PlaybackStateCompat.ACTION_PLAY_FROM_MEDIA_ID ? j4 - PlaybackStateCompat.ACTION_PLAY_FROM_MEDIA_ID : 0L;
        publishProgress(Long.valueOf(this.downSize));
        this.mHandler.sendEmptyMessage(MSG_WHAT_START_DOWNLOAD);
        HttpURLConnection httpURLConnectionCreateUrlConnecttion = null;
        r65 = file;
        while (!this.bStop) {
            String str5 = "start---------" + this.retryTime;
            LogUtil.debugMsg(str5);
            try {
                try {
                    try {
                        RandomAccessFile randomAccessFile6 = new RandomAccessFile((File) r65, "rw");
                        try {
                            try {
                                httpURLConnectionCreateUrlConnecttion = NetUtil.createUrlConnecttion(newDownloadUrl);
                                httpURLConnectionCreateUrlConnecttion.setConnectTimeout(30000);
                                httpURLConnectionCreateUrlConnecttion.setReadTimeout(30000);
                                httpURLConnectionCreateUrlConnecttion.setRequestMethod("GET");
                                r65 = 1;
                                 = 1;
                                 = 1;
                                 = 1;
                                ?? r138 = 1;
                                httpURLConnectionCreateUrlConnecttion.setDoInput(true);
                                r24 = this.downloadStatus;
                                try {
                                    try {
                                        try {
                                            if (r24 != 1) {
                                                try {
                                                    if (this.downloadStatus == 0) {
                                                        randomAccessFile5 = randomAccessFile6;
                                                        try {
                                                            r24 = randomAccessFile5;
                                                            if (this.downSize > j) {
                                                                StringBuilder sb2 = new StringBuilder();
                                                                sb2.append("bytes=");
                                                                sb2.append(this.downSize);
                                                                sb2.append("-");
                                                                httpURLConnectionCreateUrlConnecttion.setRequestProperty("RANGE", sb2.toString());
                                                                httpURLConnectionCreateUrlConnecttion.connect();
                                                                if (httpURLConnectionCreateUrlConnecttion.getResponseCode() != 200 && httpURLConnectionCreateUrlConnecttion.getResponseCode() != 206) {
                                                                    LogHelper.w(str4, "download response code error status : " + this.downloadStatus + "responseCode : " + httpURLConnectionCreateUrlConnecttion.getResponseCode());
                                                                    throw new ResponseCodeException(httpURLConnectionCreateUrlConnecttion.getResponseCode());
                                                                }
                                                                this.fileSize = Long.parseLong(PrefUtil.getDownloadFileSize(this.mContext));
                                                                r64 = randomAccessFile5;
                                                            }
                                                        } catch (SocketException e) {
                                                            e = e;
                                                            randomAccessFile4 = randomAccessFile5;
                                                            str5 = str3;
                                                            r32 = r65;
                                                            r31 = randomAccessFile4;
                                                            str = str;
                                                            str2 = str2;
                                                            r22 = r32;
                                                            r23 = r31;
                                                            r111 = r65;
                                                        } catch (SocketTimeoutException e2) {
                                                            e = e2;
                                                            randomAccessFile3 = randomAccessFile5;
                                                            str5 = str3;
                                                            r30 = r65;
                                                            r29 = randomAccessFile3;
                                                            str = str;
                                                            str2 = str2;
                                                            r20 = r30;
                                                            r21 = r29;
                                                            r110 = r65;
                                                            socketTimeoutException = e;
                                                            r6 = r20;
                                                            r10 = r21;
                                                            r15 = r110;
                                                            LogHelper.w(str4, str2 + socketTimeoutException + str + this.retryTime);
                                                            i4 = this.retryTime;
                                                            this.retryTime = i4 + 1;
                                                            if (i4 > 30) {
                                                                socketTimeoutException.printStackTrace();
                                                                doDownFail();
                                                                throw new ConnectException(socketTimeoutException);
                                                            }
                                                            if (r10 != 0) {
                                                                try {
                                                                    r10.close();
                                                                } catch (Exception e3) {
                                                                    exc2 = e3;
                                                                    sb = new StringBuilder();
                                                                    r6 = r6;
                                                                    r15 = r15;
                                                                    sb.append("download destroy failed : ");
                                                                    sb.append(exc2);
                                                                    LogHelper.w(str4, sb.toString());
                                                                    exc2.printStackTrace();
                                                                }
                                                            }
                                                            if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                httpURLConnectionCreateUrlConnecttion.disconnect();
                                                            }
                                                            str2 = str2;
                                                            str = str;
                                                            str3 = str5;
                                                            j = j;
                                                            newDownloadUrl = newDownloadUrl;
                                                            r65 = r6;
                                                            r65 = r15;
                                                        } catch (UnknownHostException e4) {
                                                            e = e4;
                                                            randomAccessFile2 = randomAccessFile5;
                                                            str5 = str3;
                                                            r28 = r65;
                                                            r27 = randomAccessFile2;
                                                            str = str;
                                                            str2 = str2;
                                                            r18 = r28;
                                                            r19 = r27;
                                                            r17 = r65;
                                                            unknownHostException = e;
                                                            r6 = r18;
                                                            r9 = r19;
                                                            r15 = r17;
                                                            LogHelper.w(str4, str2 + unknownHostException + str + this.retryTime);
                                                            i3 = this.retryTime;
                                                            this.retryTime = i3 + 1;
                                                            if (i3 > 30) {
                                                                unknownHostException.printStackTrace();
                                                                doDownFail();
                                                                throw new ConnectException(unknownHostException);
                                                            }
                                                            if (r9 != 0) {
                                                                try {
                                                                    r9.close();
                                                                } catch (Exception e5) {
                                                                    exc2 = e5;
                                                                    sb = new StringBuilder();
                                                                    r6 = r6;
                                                                    r15 = r15;
                                                                    sb.append("download destroy failed : ");
                                                                    sb.append(exc2);
                                                                    LogHelper.w(str4, sb.toString());
                                                                    exc2.printStackTrace();
                                                                }
                                                            }
                                                            if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                httpURLConnectionCreateUrlConnecttion.disconnect();
                                                            }
                                                            str2 = str2;
                                                            str = str;
                                                            str3 = str5;
                                                            j = j;
                                                            newDownloadUrl = newDownloadUrl;
                                                            r65 = r6;
                                                            r65 = r15;
                                                        } catch (ConnectTimeoutException e6) {
                                                            e = e6;
                                                            randomAccessFile = randomAccessFile5;
                                                            str5 = str3;
                                                            r26 = r65;
                                                            r25 = randomAccessFile;
                                                            str = str;
                                                            str2 = str2;
                                                            r7 = r26;
                                                            r14 = r25;
                                                            r16 = r65;
                                                            connectTimeoutException = e;
                                                            r6 = r7;
                                                            r8 = r14;
                                                            r15 = r16;
                                                            LogHelper.w(str4, str2 + connectTimeoutException + str + this.retryTime);
                                                            i2 = this.retryTime;
                                                            this.retryTime = i2 + 1;
                                                            if (i2 > 30) {
                                                                connectTimeoutException.printStackTrace();
                                                                doDownFail();
                                                                throw new ConnectException(connectTimeoutException);
                                                            }
                                                            if (r8 != 0) {
                                                                try {
                                                                    r8.close();
                                                                } catch (Exception e7) {
                                                                    exc2 = e7;
                                                                    sb = new StringBuilder();
                                                                    r6 = r6;
                                                                    r15 = r15;
                                                                    sb.append("download destroy failed : ");
                                                                    sb.append(exc2);
                                                                    LogHelper.w(str4, sb.toString());
                                                                    exc2.printStackTrace();
                                                                }
                                                            }
                                                            if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                httpURLConnectionCreateUrlConnecttion.disconnect();
                                                            }
                                                            str2 = str2;
                                                            str = str;
                                                            str3 = str5;
                                                            j = j;
                                                            newDownloadUrl = newDownloadUrl;
                                                            r65 = r6;
                                                            r65 = r15;
                                                        } catch (Exception e8) {
                                                            e = e8;
                                                            r24 = randomAccessFile5;
                                                            str5 = str3;
                                                            exc = e;
                                                            r6 = r65;
                                                            r13 = r24;
                                                            r15 = r65;
                                                            StringBuilder sb3 = new StringBuilder();
                                                            str2 = str2;
                                                            sb3.append(str2);
                                                            sb3.append(exc);
                                                            str = str;
                                                            sb3.append(str);
                                                            sb3.append(this.retryTime);
                                                            LogHelper.w(str4, sb3.toString());
                                                            i = this.retryTime;
                                                            this.retryTime = i + 1;
                                                            if (i > 30) {
                                                                exc.printStackTrace();
                                                                doDownFail();
                                                                throw new UpgradeException(exc);
                                                            }
                                                            if (r13 != 0) {
                                                                try {
                                                                    r13.close();
                                                                } catch (Exception e9) {
                                                                    exc2 = e9;
                                                                    sb = new StringBuilder();
                                                                    r6 = r6;
                                                                    r15 = r15;
                                                                    sb.append("download destroy failed : ");
                                                                    sb.append(exc2);
                                                                    LogHelper.w(str4, sb.toString());
                                                                    exc2.printStackTrace();
                                                                }
                                                            }
                                                            if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                httpURLConnectionCreateUrlConnecttion.disconnect();
                                                            }
                                                            str2 = str2;
                                                            str = str;
                                                            str3 = str5;
                                                            j = j;
                                                            newDownloadUrl = newDownloadUrl;
                                                            r65 = r6;
                                                            r65 = r15;
                                                        }
                                                    } else {
                                                        r24 = randomAccessFile6;
                                                    }
                                                    try {
                                                        try {
                                                            try {
                                                                try {
                                                                    r64 = r24;
                                                                    if (this.downloadStatus == r65) {
                                                                        httpURLConnectionCreateUrlConnecttion.setRequestProperty("RANGE", "bytes=0-");
                                                                        httpURLConnectionCreateUrlConnecttion.connect();
                                                                        if (httpURLConnectionCreateUrlConnecttion.getResponseCode() != 200) {
                                                                            try {
                                                                                if (httpURLConnectionCreateUrlConnecttion.getResponseCode() == 206) {
                                                                                    LogHelper.w(str4, "download response code error status : " + this.downloadStatus + "responseCode : " + httpURLConnectionCreateUrlConnecttion.getResponseCode());
                                                                                    throw new ResponseCodeException(httpURLConnectionCreateUrlConnecttion.getResponseCode());
                                                                                }
                                                                            } catch (SocketException e10) {
                                                                                e = e10;
                                                                                r49 = r65;
                                                                                str5 = str3;
                                                                                r58 = r24;
                                                                                j = 0;
                                                                                socketException = e;
                                                                                str2 = str2;
                                                                                r6 = r49;
                                                                                r11 = r58;
                                                                                r15 = r65;
                                                                            } catch (SocketTimeoutException e11) {
                                                                                e = e11;
                                                                                r48 = r65;
                                                                                str5 = str3;
                                                                                r57 = r24;
                                                                                j = 0;
                                                                                socketTimeoutException = e;
                                                                                str2 = str2;
                                                                                r6 = r48;
                                                                                r10 = r57;
                                                                                r15 = r65;
                                                                                LogHelper.w(str4, str2 + socketTimeoutException + str + this.retryTime);
                                                                                i4 = this.retryTime;
                                                                                this.retryTime = i4 + 1;
                                                                                if (i4 > 30) {
                                                                                    socketTimeoutException.printStackTrace();
                                                                                    doDownFail();
                                                                                    throw new ConnectException(socketTimeoutException);
                                                                                }
                                                                                if (r10 != 0) {
                                                                                    r10.close();
                                                                                }
                                                                                if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                    httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                    httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                }
                                                                                str2 = str2;
                                                                                str = str;
                                                                                str3 = str5;
                                                                                j = j;
                                                                                newDownloadUrl = newDownloadUrl;
                                                                                r65 = r6;
                                                                                r65 = r15;
                                                                            } catch (UnknownHostException e12) {
                                                                                e = e12;
                                                                                r47 = r65;
                                                                                str5 = str3;
                                                                                r56 = r24;
                                                                                j = 0;
                                                                                unknownHostException = e;
                                                                                str2 = str2;
                                                                                r6 = r47;
                                                                                r9 = r56;
                                                                                r15 = r65;
                                                                                LogHelper.w(str4, str2 + unknownHostException + str + this.retryTime);
                                                                                i3 = this.retryTime;
                                                                                this.retryTime = i3 + 1;
                                                                                if (i3 > 30) {
                                                                                    unknownHostException.printStackTrace();
                                                                                    doDownFail();
                                                                                    throw new ConnectException(unknownHostException);
                                                                                }
                                                                                if (r9 != 0) {
                                                                                    r9.close();
                                                                                }
                                                                                if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                    httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                    httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                }
                                                                                str2 = str2;
                                                                                str = str;
                                                                                str3 = str5;
                                                                                j = j;
                                                                                newDownloadUrl = newDownloadUrl;
                                                                                r65 = r6;
                                                                                r65 = r15;
                                                                            } catch (ConnectTimeoutException e13) {
                                                                                e = e13;
                                                                                r46 = r65;
                                                                                str5 = str3;
                                                                                r55 = r24;
                                                                                j = 0;
                                                                                connectTimeoutException = e;
                                                                                str2 = str2;
                                                                                r6 = r46;
                                                                                r8 = r55;
                                                                                r15 = r65;
                                                                                LogHelper.w(str4, str2 + connectTimeoutException + str + this.retryTime);
                                                                                i2 = this.retryTime;
                                                                                this.retryTime = i2 + 1;
                                                                                if (i2 > 30) {
                                                                                    connectTimeoutException.printStackTrace();
                                                                                    doDownFail();
                                                                                    throw new ConnectException(connectTimeoutException);
                                                                                }
                                                                                if (r8 != 0) {
                                                                                    r8.close();
                                                                                }
                                                                                if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                    httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                    httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                }
                                                                                str2 = str2;
                                                                                str = str;
                                                                                str3 = str5;
                                                                                j = j;
                                                                                newDownloadUrl = newDownloadUrl;
                                                                                r65 = r6;
                                                                                r65 = r15;
                                                                            }
                                                                        }
                                                                        if (httpURLConnectionCreateUrlConnecttion.getContentLength() != -1) {
                                                                            LogHelper.w(str4, "download response length error : " + this.downloadStatus + " length : " + httpURLConnectionCreateUrlConnecttion.getContentLength());
                                                                            throw new ContentLengthException(httpURLConnectionCreateUrlConnecttion.getContentLength());
                                                                        }
                                                                        r64 = r24;
                                                                        if (httpURLConnectionCreateUrlConnecttion.getContentLength() > 0) {
                                                                            try {
                                                                                this.fileSize = httpURLConnectionCreateUrlConnecttion.getContentLength();
                                                                                Context context = this.mContext;
                                                                                StringBuilder sb4 = new StringBuilder();
                                                                                str5 = str3;
                                                                                sb4.append(str5);
                                                                                sb4.append(this.fileSize);
                                                                                PrefUtil.setDownloadFileSize(context, sb4.toString());
                                                                                r24 = r24;
                                                                            } catch (SocketException e14) {
                                                                                e = e14;
                                                                                str5 = str3;
                                                                                r49 = r65;
                                                                                r58 = r24;
                                                                                j = 0;
                                                                                socketException = e;
                                                                                str2 = str2;
                                                                                r6 = r49;
                                                                                r11 = r58;
                                                                                r15 = r65;
                                                                                LogHelper.w(str4, str2 + socketException + str + this.retryTime);
                                                                                i5 = this.retryTime;
                                                                                this.retryTime = i5 + 1;
                                                                                if (i5 > 30) {
                                                                                    socketException.printStackTrace();
                                                                                    doDownFail();
                                                                                    throw new ConnectException(socketException);
                                                                                }
                                                                                if (r11 != 0) {
                                                                                    try {
                                                                                        r11.close();
                                                                                    } catch (Exception e15) {
                                                                                        exc2 = e15;
                                                                                        sb = new StringBuilder();
                                                                                        r6 = r6;
                                                                                        r15 = r15;
                                                                                        sb.append("download destroy failed : ");
                                                                                        sb.append(exc2);
                                                                                        LogHelper.w(str4, sb.toString());
                                                                                        exc2.printStackTrace();
                                                                                    }
                                                                                }
                                                                                if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                    httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                    httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                }
                                                                                str2 = str2;
                                                                                str = str;
                                                                                str3 = str5;
                                                                                j = j;
                                                                                newDownloadUrl = newDownloadUrl;
                                                                                r65 = r6;
                                                                                r65 = r15;
                                                                            } catch (SocketTimeoutException e16) {
                                                                                e = e16;
                                                                                str5 = str3;
                                                                                r48 = r65;
                                                                                r57 = r24;
                                                                                j = 0;
                                                                                socketTimeoutException = e;
                                                                                str2 = str2;
                                                                                r6 = r48;
                                                                                r10 = r57;
                                                                                r15 = r65;
                                                                                LogHelper.w(str4, str2 + socketTimeoutException + str + this.retryTime);
                                                                                i4 = this.retryTime;
                                                                                this.retryTime = i4 + 1;
                                                                                if (i4 > 30) {
                                                                                    socketTimeoutException.printStackTrace();
                                                                                    doDownFail();
                                                                                    throw new ConnectException(socketTimeoutException);
                                                                                }
                                                                                if (r10 != 0) {
                                                                                    r10.close();
                                                                                }
                                                                                if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                    httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                    httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                }
                                                                                str2 = str2;
                                                                                str = str;
                                                                                str3 = str5;
                                                                                j = j;
                                                                                newDownloadUrl = newDownloadUrl;
                                                                                r65 = r6;
                                                                                r65 = r15;
                                                                            } catch (UnknownHostException e17) {
                                                                                e = e17;
                                                                                str5 = str3;
                                                                                r47 = r65;
                                                                                r56 = r24;
                                                                                j = 0;
                                                                                unknownHostException = e;
                                                                                str2 = str2;
                                                                                r6 = r47;
                                                                                r9 = r56;
                                                                                r15 = r65;
                                                                                LogHelper.w(str4, str2 + unknownHostException + str + this.retryTime);
                                                                                i3 = this.retryTime;
                                                                                this.retryTime = i3 + 1;
                                                                                if (i3 > 30) {
                                                                                    unknownHostException.printStackTrace();
                                                                                    doDownFail();
                                                                                    throw new ConnectException(unknownHostException);
                                                                                }
                                                                                if (r9 != 0) {
                                                                                    r9.close();
                                                                                }
                                                                                if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                    httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                    httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                }
                                                                                str2 = str2;
                                                                                str = str;
                                                                                str3 = str5;
                                                                                j = j;
                                                                                newDownloadUrl = newDownloadUrl;
                                                                                r65 = r6;
                                                                                r65 = r15;
                                                                            } catch (ConnectTimeoutException e18) {
                                                                                e = e18;
                                                                                str5 = str3;
                                                                                r46 = r65;
                                                                                r55 = r24;
                                                                                j = 0;
                                                                                connectTimeoutException = e;
                                                                                str2 = str2;
                                                                                r6 = r46;
                                                                                r8 = r55;
                                                                                r15 = r65;
                                                                                LogHelper.w(str4, str2 + connectTimeoutException + str + this.retryTime);
                                                                                i2 = this.retryTime;
                                                                                this.retryTime = i2 + 1;
                                                                                if (i2 > 30) {
                                                                                    connectTimeoutException.printStackTrace();
                                                                                    doDownFail();
                                                                                    throw new ConnectException(connectTimeoutException);
                                                                                }
                                                                                if (r8 != 0) {
                                                                                    r8.close();
                                                                                }
                                                                                if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                    httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                    httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                }
                                                                                str2 = str2;
                                                                                str = str;
                                                                                str3 = str5;
                                                                                j = j;
                                                                                newDownloadUrl = newDownloadUrl;
                                                                                r65 = r6;
                                                                                r65 = r15;
                                                                            } catch (Exception e19) {
                                                                                e = e19;
                                                                                str5 = str3;
                                                                                r45 = r65;
                                                                                r54 = r24;
                                                                                r65 = r45;
                                                                                r24 = r54;
                                                                                r65 = r65;
                                                                                j = 0;
                                                                                exc = e;
                                                                                r6 = r65;
                                                                                r13 = r24;
                                                                                r15 = r65;
                                                                                StringBuilder sb5 = new StringBuilder();
                                                                                str2 = str2;
                                                                                sb5.append(str2);
                                                                                sb5.append(exc);
                                                                                str = str;
                                                                                sb5.append(str);
                                                                                sb5.append(this.retryTime);
                                                                                LogHelper.w(str4, sb5.toString());
                                                                                i = this.retryTime;
                                                                                this.retryTime = i + 1;
                                                                                if (i > 30) {
                                                                                    exc.printStackTrace();
                                                                                    doDownFail();
                                                                                    throw new UpgradeException(exc);
                                                                                }
                                                                                if (r13 != 0) {
                                                                                    r13.close();
                                                                                }
                                                                                if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                    httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                    httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                }
                                                                                str2 = str2;
                                                                                str = str;
                                                                                str3 = str5;
                                                                                j = j;
                                                                                newDownloadUrl = newDownloadUrl;
                                                                                r65 = r6;
                                                                                r65 = r15;
                                                                            }
                                                                        }
                                                                        if (this.fileSize != this.downSize) {
                                                                            r24.seek(this.downSize);
                                                                            inputStream = httpURLConnectionCreateUrlConnecttion.getInputStream();
                                                                            bArr = new byte[16384];
                                                                            if (this.bStop) {
                                                                                str = str;
                                                                                str2 = str2;
                                                                                newDownloadUrl = newDownloadUrl;
                                                                                r138 = r65;
                                                                            } else {
                                                                                this.downloadStatus = 0;
                                                                                PrefUtil.setDownloadStatus(this.mContext, str5 + this.downloadStatus);
                                                                                newDownloadUrl = newDownloadUrl;
                                                                                i6 = 0;
                                                                                long j5 = 0;
                                                                                int i8 = 0;
                                                                                r65 = r65;
                                                                                while (this.mContext != null) {
                                                                                    i6 = inputStream.read(bArr);
                                                                                    if (i6 != -1) {
                                                                                        str = str;
                                                                                        str2 = str2;
                                                                                        r138 = r65;
                                                                                    } else {
                                                                                        str = str;
                                                                                        str2 = str2;
                                                                                        r138 = r65;
                                                                                    }
                                                                                    str2 = str2;
                                                                                    r65 = r138;
                                                                                    str = str;
                                                                                }
                                                                                str = str;
                                                                                str2 = str2;
                                                                                r138 = r65;
                                                                                this.downloadStatus = 1;
                                                                            }
                                                                            if (inputStream != null) {
                                                                                inputStream.close();
                                                                            }
                                                                            Long[] lArr = new Long[1];
                                                                            lArr[0] = Long.valueOf(this.downSize);
                                                                            publishProgress(lArr);
                                                                            setDownLoadData();
                                                                            if (this.downloadStatus == 1) {
                                                                                if (this.bStop) {
                                                                                    LogHelper.w(str4, "pause download and return !");
                                                                                    r24.close();
                                                                                    if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                        httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                        httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                        return;
                                                                                    }
                                                                                    return;
                                                                                }
                                                                            }
                                                                            if (this.downSize == this.fileSize) {
                                                                                j = 0;
                                                                                if (this.fileSize > 0) {
                                                                                    PrefUtil.setDownloadSize(this.mContext, str5 + this.downSize);
                                                                                    LogHelper.w(str4, "download size reach expected size : " + this.downSize);
                                                                                    if (Util.isDownloadPatchFile(this.mContext)) {
                                                                                        this.downloadStatus = 2;
                                                                                        PrefUtil.setDownloadStatus(this.mContext, str5 + this.downloadStatus);
                                                                                        r24.close();
                                                                                        if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                            httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                            httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                            return;
                                                                                        }
                                                                                        return;
                                                                                    }
                                                                                    this.downloadStatus = 4;
                                                                                    PrefUtil.setDownloadStatus(this.mContext, str5 + this.downloadStatus);
                                                                                    md5 = Util.getMD5((File) r138);
                                                                                    String patchFileMD6 = PrefUtil.getPatchFileMD5(this.mContext);
                                                                                    if (md5 == null) {
                                                                                    }
                                                                                    LogHelper.w(str4, "download patch md5 is " + md5 + " but expected : " + patchFileMD6);
                                                                                    throw new CheckMd5Exception(CheckMd5Exception.FILE_PATCH, md5, patchFileMD6);
                                                                                }
                                                                            }
                                                                            throw new DownloadFileSizeException(this.downSize, this.fileSize);
                                                                        }
                                                                        try {
                                                                            if (this.fileSize > 0) {
                                                                                r65 = 2;
                                                                                r65 = 2;
                                                                                r65 = 2;
                                                                                r65 = 2;
                                                                                r65 = 2;
                                                                                try {
                                                                                    this.downloadStatus = 2;
                                                                                    LogHelper.w(str4, "download file reach expected : " + this.fileSize + " ,complete download");
                                                                                    try {
                                                                                        r24.close();
                                                                                        if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                            httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                            httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                            return;
                                                                                        }
                                                                                        return;
                                                                                    } catch (Exception e20) {
                                                                                        LogHelper.w(str4, "download destroy failed : " + e20);
                                                                                        e20.printStackTrace();
                                                                                        return;
                                                                                    }
                                                                                } catch (SocketException e21) {
                                                                                    e = e21;
                                                                                    r49 = r65;
                                                                                    r58 = r24;
                                                                                    j = 0;
                                                                                    socketException = e;
                                                                                    str2 = str2;
                                                                                    r6 = r49;
                                                                                    r11 = r58;
                                                                                    r15 = r65;
                                                                                    LogHelper.w(str4, str2 + socketException + str + this.retryTime);
                                                                                    i5 = this.retryTime;
                                                                                    this.retryTime = i5 + 1;
                                                                                    if (i5 > 30) {
                                                                                        socketException.printStackTrace();
                                                                                        doDownFail();
                                                                                        throw new ConnectException(socketException);
                                                                                    }
                                                                                    if (r11 != 0) {
                                                                                        r11.close();
                                                                                    }
                                                                                    if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                        httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                        httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                    }
                                                                                    str2 = str2;
                                                                                    str = str;
                                                                                    str3 = str5;
                                                                                    j = j;
                                                                                    newDownloadUrl = newDownloadUrl;
                                                                                    r65 = r6;
                                                                                    r65 = r15;
                                                                                } catch (SocketTimeoutException e22) {
                                                                                    e = e22;
                                                                                    r48 = r65;
                                                                                    r57 = r24;
                                                                                    j = 0;
                                                                                    socketTimeoutException = e;
                                                                                    str2 = str2;
                                                                                    r6 = r48;
                                                                                    r10 = r57;
                                                                                    r15 = r65;
                                                                                    LogHelper.w(str4, str2 + socketTimeoutException + str + this.retryTime);
                                                                                    i4 = this.retryTime;
                                                                                    this.retryTime = i4 + 1;
                                                                                    if (i4 > 30) {
                                                                                        socketTimeoutException.printStackTrace();
                                                                                        doDownFail();
                                                                                        throw new ConnectException(socketTimeoutException);
                                                                                    }
                                                                                    if (r10 != 0) {
                                                                                        r10.close();
                                                                                    }
                                                                                    if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                        httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                        httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                    }
                                                                                    str2 = str2;
                                                                                    str = str;
                                                                                    str3 = str5;
                                                                                    j = j;
                                                                                    newDownloadUrl = newDownloadUrl;
                                                                                    r65 = r6;
                                                                                    r65 = r15;
                                                                                } catch (UnknownHostException e23) {
                                                                                    e = e23;
                                                                                    r47 = r65;
                                                                                    r56 = r24;
                                                                                    j = 0;
                                                                                    unknownHostException = e;
                                                                                    str2 = str2;
                                                                                    r6 = r47;
                                                                                    r9 = r56;
                                                                                    r15 = r65;
                                                                                    LogHelper.w(str4, str2 + unknownHostException + str + this.retryTime);
                                                                                    i3 = this.retryTime;
                                                                                    this.retryTime = i3 + 1;
                                                                                    if (i3 > 30) {
                                                                                        unknownHostException.printStackTrace();
                                                                                        doDownFail();
                                                                                        throw new ConnectException(unknownHostException);
                                                                                    }
                                                                                    if (r9 != 0) {
                                                                                        r9.close();
                                                                                    }
                                                                                    if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                        httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                        httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                    }
                                                                                    str2 = str2;
                                                                                    str = str;
                                                                                    str3 = str5;
                                                                                    j = j;
                                                                                    newDownloadUrl = newDownloadUrl;
                                                                                    r65 = r6;
                                                                                    r65 = r15;
                                                                                } catch (ConnectTimeoutException e24) {
                                                                                    e = e24;
                                                                                    r46 = r65;
                                                                                    r55 = r24;
                                                                                    j = 0;
                                                                                    connectTimeoutException = e;
                                                                                    str2 = str2;
                                                                                    r6 = r46;
                                                                                    r8 = r55;
                                                                                    r15 = r65;
                                                                                    LogHelper.w(str4, str2 + connectTimeoutException + str + this.retryTime);
                                                                                    i2 = this.retryTime;
                                                                                    this.retryTime = i2 + 1;
                                                                                    if (i2 > 30) {
                                                                                        connectTimeoutException.printStackTrace();
                                                                                        doDownFail();
                                                                                        throw new ConnectException(connectTimeoutException);
                                                                                    }
                                                                                    if (r8 != 0) {
                                                                                        r8.close();
                                                                                    }
                                                                                    if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                        httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                        httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                    }
                                                                                    str2 = str2;
                                                                                    str = str;
                                                                                    str3 = str5;
                                                                                    j = j;
                                                                                    newDownloadUrl = newDownloadUrl;
                                                                                    r65 = r6;
                                                                                    r65 = r15;
                                                                                } catch (Exception e25) {
                                                                                    e = e25;
                                                                                    r45 = r65;
                                                                                    r54 = r24;
                                                                                    r65 = r45;
                                                                                    r24 = r54;
                                                                                    r65 = r65;
                                                                                    j = 0;
                                                                                    exc = e;
                                                                                    r6 = r65;
                                                                                    r13 = r24;
                                                                                    r15 = r65;
                                                                                    StringBuilder sb6 = new StringBuilder();
                                                                                    str2 = str2;
                                                                                    sb6.append(str2);
                                                                                    sb6.append(exc);
                                                                                    str = str;
                                                                                    sb6.append(str);
                                                                                    sb6.append(this.retryTime);
                                                                                    LogHelper.w(str4, sb6.toString());
                                                                                    i = this.retryTime;
                                                                                    this.retryTime = i + 1;
                                                                                    if (i > 30) {
                                                                                        exc.printStackTrace();
                                                                                        doDownFail();
                                                                                        throw new UpgradeException(exc);
                                                                                    }
                                                                                    if (r13 != 0) {
                                                                                        r13.close();
                                                                                    }
                                                                                    if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                        httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                        httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                    }
                                                                                    str2 = str2;
                                                                                    str = str;
                                                                                    str3 = str5;
                                                                                    j = j;
                                                                                    newDownloadUrl = newDownloadUrl;
                                                                                    r65 = r6;
                                                                                    r65 = r15;
                                                                                }
                                                                            }
                                                                            r24.seek(this.downSize);
                                                                            inputStream = httpURLConnectionCreateUrlConnecttion.getInputStream();
                                                                            bArr = new byte[16384];
                                                                            if (this.bStop) {
                                                                                try {
                                                                                    this.downloadStatus = 0;
                                                                                    try {
                                                                                        PrefUtil.setDownloadStatus(this.mContext, str5 + this.downloadStatus);
                                                                                        newDownloadUrl = newDownloadUrl;
                                                                                        i6 = 0;
                                                                                        long j6 = 0;
                                                                                        int i9 = 0;
                                                                                        r65 = r65;
                                                                                        while (this.mContext != null && !this.bStop && i6 != -1) {
                                                                                            try {
                                                                                                i6 = inputStream.read(bArr);
                                                                                                if (i6 != -1 || this.bStop) {
                                                                                                    str = str;
                                                                                                    str2 = str2;
                                                                                                    r138 = r65;
                                                                                                } else {
                                                                                                    try {
                                                                                                        r24.write(bArr, 0, i6);
                                                                                                        String str6 = str;
                                                                                                        str2 = str2;
                                                                                                        try {
                                                                                                            str = str6;
                                                                                                            r138 = r65;
                                                                                                            try {
                                                                                                                try {
                                                                                                                    this.downSize += (long) i6;
                                                                                                                    this.progress = (int) ((this.downSize * 100) / this.fileSize);
                                                                                                                    if (this.downSize - j6 > 61440 || this.progress - i9 >= 1) {
                                                                                                                        int i10 = this.progress;
                                                                                                                        PrefUtil.setDownloadSize(this.mContext, str5 + this.downSize);
                                                                                                                        j6 = this.downSize;
                                                                                                                        PrefUtil.setDownloadProgress(this.mContext, str5 + this.progress);
                                                                                                                        LogUtil.debugMsg("------>progress:" + this.progress + ",downsize=" + this.downSize + ",len=" + i6);
                                                                                                                        Long[] lArr2 = new Long[1];
                                                                                                                        try {
                                                                                                                            lArr2[0] = Long.valueOf(this.downSize);
                                                                                                                            publishProgress(lArr2);
                                                                                                                            i9 = i10;
                                                                                                                        } catch (SocketException e26) {
                                                                                                                            socketException = e26;
                                                                                                                            r214 = r138;
                                                                                                                            str2 = str2;
                                                                                                                            r133 = r214;
                                                                                                                            str = str;
                                                                                                                            r6 = 2;
                                                                                                                            j = 0;
                                                                                                                            r11 = r24;
                                                                                                                            r15 = r133;
                                                                                                                            LogHelper.w(str4, str2 + socketException + str + this.retryTime);
                                                                                                                            i5 = this.retryTime;
                                                                                                                            this.retryTime = i5 + 1;
                                                                                                                            if (i5 > 30) {
                                                                                                                                socketException.printStackTrace();
                                                                                                                                doDownFail();
                                                                                                                                throw new ConnectException(socketException);
                                                                                                                            }
                                                                                                                            if (r11 != 0) {
                                                                                                                                r11.close();
                                                                                                                            }
                                                                                                                            if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                                                httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                                                httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                                            }
                                                                                                                            str2 = str2;
                                                                                                                            str = str;
                                                                                                                            str3 = str5;
                                                                                                                            j = j;
                                                                                                                            newDownloadUrl = newDownloadUrl;
                                                                                                                            r65 = r6;
                                                                                                                            r65 = r15;
                                                                                                                        } catch (SocketTimeoutException e27) {
                                                                                                                            socketTimeoutException = e27;
                                                                                                                            r213 = r138;
                                                                                                                            str2 = str2;
                                                                                                                            r132 = r213;
                                                                                                                            str = str;
                                                                                                                            r6 = 2;
                                                                                                                            j = 0;
                                                                                                                            r10 = r24;
                                                                                                                            r15 = r132;
                                                                                                                            LogHelper.w(str4, str2 + socketTimeoutException + str + this.retryTime);
                                                                                                                            i4 = this.retryTime;
                                                                                                                            this.retryTime = i4 + 1;
                                                                                                                            if (i4 > 30) {
                                                                                                                                socketTimeoutException.printStackTrace();
                                                                                                                                doDownFail();
                                                                                                                                throw new ConnectException(socketTimeoutException);
                                                                                                                            }
                                                                                                                            if (r10 != 0) {
                                                                                                                                r10.close();
                                                                                                                            }
                                                                                                                            if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                                                httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                                                httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                                            }
                                                                                                                            str2 = str2;
                                                                                                                            str = str;
                                                                                                                            str3 = str5;
                                                                                                                            j = j;
                                                                                                                            newDownloadUrl = newDownloadUrl;
                                                                                                                            r65 = r6;
                                                                                                                            r65 = r15;
                                                                                                                        } catch (UnknownHostException e28) {
                                                                                                                            unknownHostException = e28;
                                                                                                                            r212 = r138;
                                                                                                                            str2 = str2;
                                                                                                                            r131 = r212;
                                                                                                                            str = str;
                                                                                                                            r6 = 2;
                                                                                                                            j = 0;
                                                                                                                            r9 = r24;
                                                                                                                            r15 = r131;
                                                                                                                            LogHelper.w(str4, str2 + unknownHostException + str + this.retryTime);
                                                                                                                            i3 = this.retryTime;
                                                                                                                            this.retryTime = i3 + 1;
                                                                                                                            if (i3 > 30) {
                                                                                                                                unknownHostException.printStackTrace();
                                                                                                                                doDownFail();
                                                                                                                                throw new ConnectException(unknownHostException);
                                                                                                                            }
                                                                                                                            if (r9 != 0) {
                                                                                                                                r9.close();
                                                                                                                            }
                                                                                                                            if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                                                httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                                                httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                                            }
                                                                                                                            str2 = str2;
                                                                                                                            str = str;
                                                                                                                            str3 = str5;
                                                                                                                            j = j;
                                                                                                                            newDownloadUrl = newDownloadUrl;
                                                                                                                            r65 = r6;
                                                                                                                            r65 = r15;
                                                                                                                        } catch (ConnectTimeoutException e29) {
                                                                                                                            connectTimeoutException = e29;
                                                                                                                            r211 = r138;
                                                                                                                            str2 = str2;
                                                                                                                            r130 = r211;
                                                                                                                            str = str;
                                                                                                                            r6 = 2;
                                                                                                                            j = 0;
                                                                                                                            r8 = r24;
                                                                                                                            r15 = r130;
                                                                                                                            LogHelper.w(str4, str2 + connectTimeoutException + str + this.retryTime);
                                                                                                                            i2 = this.retryTime;
                                                                                                                            this.retryTime = i2 + 1;
                                                                                                                            if (i2 > 30) {
                                                                                                                                connectTimeoutException.printStackTrace();
                                                                                                                                doDownFail();
                                                                                                                                throw new ConnectException(connectTimeoutException);
                                                                                                                            }
                                                                                                                            if (r8 != 0) {
                                                                                                                                r8.close();
                                                                                                                            }
                                                                                                                            if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                                                httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                                                httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                                            }
                                                                                                                            str2 = str2;
                                                                                                                            str = str;
                                                                                                                            str3 = str5;
                                                                                                                            j = j;
                                                                                                                            newDownloadUrl = newDownloadUrl;
                                                                                                                            r65 = r6;
                                                                                                                            r65 = r15;
                                                                                                                        } catch (Exception e30) {
                                                                                                                            exc = e30;
                                                                                                                            r210 = r138;
                                                                                                                            r129 = r210;
                                                                                                                            r6 = 2;
                                                                                                                            j = 0;
                                                                                                                            r13 = r24;
                                                                                                                            r15 = r129;
                                                                                                                            StringBuilder sb7 = new StringBuilder();
                                                                                                                            str2 = str2;
                                                                                                                            sb7.append(str2);
                                                                                                                            sb7.append(exc);
                                                                                                                            str = str;
                                                                                                                            sb7.append(str);
                                                                                                                            sb7.append(this.retryTime);
                                                                                                                            LogHelper.w(str4, sb7.toString());
                                                                                                                            i = this.retryTime;
                                                                                                                            this.retryTime = i + 1;
                                                                                                                            if (i > 30) {
                                                                                                                                exc.printStackTrace();
                                                                                                                                doDownFail();
                                                                                                                                throw new UpgradeException(exc);
                                                                                                                            }
                                                                                                                            if (r13 != 0) {
                                                                                                                                r13.close();
                                                                                                                            }
                                                                                                                            if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                                                httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                                                httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                                            }
                                                                                                                            str2 = str2;
                                                                                                                            str = str;
                                                                                                                            str3 = str5;
                                                                                                                            j = j;
                                                                                                                            newDownloadUrl = newDownloadUrl;
                                                                                                                            r65 = r6;
                                                                                                                            r65 = r15;
                                                                                                                        }
                                                                                                                    }
                                                                                                                } catch (SocketException e31) {
                                                                                                                    socketException = e31;
                                                                                                                    r137 = r138;
                                                                                                                    str = str;
                                                                                                                    r133 = r137;
                                                                                                                    r6 = 2;
                                                                                                                    j = 0;
                                                                                                                    r11 = r24;
                                                                                                                    r15 = r133;
                                                                                                                    LogHelper.w(str4, str2 + socketException + str + this.retryTime);
                                                                                                                    i5 = this.retryTime;
                                                                                                                    this.retryTime = i5 + 1;
                                                                                                                    if (i5 > 30) {
                                                                                                                        socketException.printStackTrace();
                                                                                                                        doDownFail();
                                                                                                                        throw new ConnectException(socketException);
                                                                                                                    }
                                                                                                                    if (r11 != 0) {
                                                                                                                        r11.close();
                                                                                                                    }
                                                                                                                    if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                                        httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                                        httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                                    }
                                                                                                                    str2 = str2;
                                                                                                                    str = str;
                                                                                                                    str3 = str5;
                                                                                                                    j = j;
                                                                                                                    newDownloadUrl = newDownloadUrl;
                                                                                                                    r65 = r6;
                                                                                                                    r65 = r15;
                                                                                                                } catch (SocketTimeoutException e32) {
                                                                                                                    socketTimeoutException = e32;
                                                                                                                    r136 = r138;
                                                                                                                    str = str;
                                                                                                                    r132 = r136;
                                                                                                                    r6 = 2;
                                                                                                                    j = 0;
                                                                                                                    r10 = r24;
                                                                                                                    r15 = r132;
                                                                                                                    LogHelper.w(str4, str2 + socketTimeoutException + str + this.retryTime);
                                                                                                                    i4 = this.retryTime;
                                                                                                                    this.retryTime = i4 + 1;
                                                                                                                    if (i4 > 30) {
                                                                                                                        socketTimeoutException.printStackTrace();
                                                                                                                        doDownFail();
                                                                                                                        throw new ConnectException(socketTimeoutException);
                                                                                                                    }
                                                                                                                    if (r10 != 0) {
                                                                                                                        r10.close();
                                                                                                                    }
                                                                                                                    if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                                        httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                                        httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                                    }
                                                                                                                    str2 = str2;
                                                                                                                    str = str;
                                                                                                                    str3 = str5;
                                                                                                                    j = j;
                                                                                                                    newDownloadUrl = newDownloadUrl;
                                                                                                                    r65 = r6;
                                                                                                                    r65 = r15;
                                                                                                                } catch (UnknownHostException e33) {
                                                                                                                    unknownHostException = e33;
                                                                                                                    r135 = r138;
                                                                                                                    str = str;
                                                                                                                    r131 = r135;
                                                                                                                    r6 = 2;
                                                                                                                    j = 0;
                                                                                                                    r9 = r24;
                                                                                                                    r15 = r131;
                                                                                                                    LogHelper.w(str4, str2 + unknownHostException + str + this.retryTime);
                                                                                                                    i3 = this.retryTime;
                                                                                                                    this.retryTime = i3 + 1;
                                                                                                                    if (i3 > 30) {
                                                                                                                        unknownHostException.printStackTrace();
                                                                                                                        doDownFail();
                                                                                                                        throw new ConnectException(unknownHostException);
                                                                                                                    }
                                                                                                                    if (r9 != 0) {
                                                                                                                        r9.close();
                                                                                                                    }
                                                                                                                    if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                                        httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                                        httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                                    }
                                                                                                                    str2 = str2;
                                                                                                                    str = str;
                                                                                                                    str3 = str5;
                                                                                                                    j = j;
                                                                                                                    newDownloadUrl = newDownloadUrl;
                                                                                                                    r65 = r6;
                                                                                                                    r65 = r15;
                                                                                                                } catch (ConnectTimeoutException e34) {
                                                                                                                    connectTimeoutException = e34;
                                                                                                                    r134 = r138;
                                                                                                                    str = str;
                                                                                                                    r130 = r134;
                                                                                                                    r6 = 2;
                                                                                                                    j = 0;
                                                                                                                    r8 = r24;
                                                                                                                    r15 = r130;
                                                                                                                    LogHelper.w(str4, str2 + connectTimeoutException + str + this.retryTime);
                                                                                                                    i2 = this.retryTime;
                                                                                                                    this.retryTime = i2 + 1;
                                                                                                                    if (i2 > 30) {
                                                                                                                        connectTimeoutException.printStackTrace();
                                                                                                                        doDownFail();
                                                                                                                        throw new ConnectException(connectTimeoutException);
                                                                                                                    }
                                                                                                                    if (r8 != 0) {
                                                                                                                        r8.close();
                                                                                                                    }
                                                                                                                    if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                                        httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                                        httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                                    }
                                                                                                                    str2 = str2;
                                                                                                                    str = str;
                                                                                                                    str3 = str5;
                                                                                                                    j = j;
                                                                                                                    newDownloadUrl = newDownloadUrl;
                                                                                                                    r65 = r6;
                                                                                                                    r65 = r15;
                                                                                                                }
                                                                                                            } catch (Exception e35) {
                                                                                                                exc = e35;
                                                                                                                r128 = r138;
                                                                                                                r129 = r128;
                                                                                                                r6 = 2;
                                                                                                                j = 0;
                                                                                                                r13 = r24;
                                                                                                                r15 = r129;
                                                                                                                StringBuilder sb8 = new StringBuilder();
                                                                                                                str2 = str2;
                                                                                                                sb8.append(str2);
                                                                                                                sb8.append(exc);
                                                                                                                str = str;
                                                                                                                sb8.append(str);
                                                                                                                sb8.append(this.retryTime);
                                                                                                                LogHelper.w(str4, sb8.toString());
                                                                                                                i = this.retryTime;
                                                                                                                this.retryTime = i + 1;
                                                                                                                if (i > 30) {
                                                                                                                    exc.printStackTrace();
                                                                                                                    doDownFail();
                                                                                                                    throw new UpgradeException(exc);
                                                                                                                }
                                                                                                                if (r13 != 0) {
                                                                                                                    r13.close();
                                                                                                                }
                                                                                                                if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                                    httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                                    httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                                }
                                                                                                                str2 = str2;
                                                                                                                str = str;
                                                                                                                str3 = str5;
                                                                                                                j = j;
                                                                                                                newDownloadUrl = newDownloadUrl;
                                                                                                                r65 = r6;
                                                                                                                r65 = r15;
                                                                                                            }
                                                                                                        } catch (SocketException e36) {
                                                                                                            socketException = e36;
                                                                                                            str = str6;
                                                                                                            r137 = r65;
                                                                                                        } catch (SocketTimeoutException e37) {
                                                                                                            socketTimeoutException = e37;
                                                                                                            str = str6;
                                                                                                            r136 = r65;
                                                                                                        } catch (UnknownHostException e38) {
                                                                                                            unknownHostException = e38;
                                                                                                            str = str6;
                                                                                                            r135 = r65;
                                                                                                        } catch (ConnectTimeoutException e39) {
                                                                                                            connectTimeoutException = e39;
                                                                                                            str = str6;
                                                                                                            r134 = r65;
                                                                                                        } catch (Exception e40) {
                                                                                                            e = e40;
                                                                                                            str = str6;
                                                                                                            r63 = r65;
                                                                                                            exc = e;
                                                                                                            r128 = r63;
                                                                                                            r129 = r128;
                                                                                                            r6 = 2;
                                                                                                            j = 0;
                                                                                                            r13 = r24;
                                                                                                            r15 = r129;
                                                                                                            StringBuilder sb9 = new StringBuilder();
                                                                                                            str2 = str2;
                                                                                                            sb9.append(str2);
                                                                                                            sb9.append(exc);
                                                                                                            str = str;
                                                                                                            sb9.append(str);
                                                                                                            sb9.append(this.retryTime);
                                                                                                            LogHelper.w(str4, sb9.toString());
                                                                                                            i = this.retryTime;
                                                                                                            this.retryTime = i + 1;
                                                                                                            if (i > 30) {
                                                                                                                exc.printStackTrace();
                                                                                                                doDownFail();
                                                                                                                throw new UpgradeException(exc);
                                                                                                            }
                                                                                                            if (r13 != 0) {
                                                                                                                r13.close();
                                                                                                            }
                                                                                                            if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                                httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                                httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                            }
                                                                                                            str2 = str2;
                                                                                                            str = str;
                                                                                                            str3 = str5;
                                                                                                            j = j;
                                                                                                            newDownloadUrl = newDownloadUrl;
                                                                                                            r65 = r6;
                                                                                                            r65 = r15;
                                                                                                        }
                                                                                                    } catch (SocketException e41) {
                                                                                                        e = e41;
                                                                                                        str = str;
                                                                                                        str2 = str2;
                                                                                                        r121 = r65;
                                                                                                        r22 = 2;
                                                                                                        j = 0;
                                                                                                        r23 = r24;
                                                                                                        r111 = r121;
                                                                                                        socketException = e;
                                                                                                        r6 = r22;
                                                                                                        r11 = r23;
                                                                                                        r15 = r111;
                                                                                                        LogHelper.w(str4, str2 + socketException + str + this.retryTime);
                                                                                                        i5 = this.retryTime;
                                                                                                        this.retryTime = i5 + 1;
                                                                                                        if (i5 > 30) {
                                                                                                            socketException.printStackTrace();
                                                                                                            doDownFail();
                                                                                                            throw new ConnectException(socketException);
                                                                                                        }
                                                                                                        if (r11 != 0) {
                                                                                                            r11.close();
                                                                                                        }
                                                                                                        if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                            httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                            httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                        }
                                                                                                        str2 = str2;
                                                                                                        str = str;
                                                                                                        str3 = str5;
                                                                                                        j = j;
                                                                                                        newDownloadUrl = newDownloadUrl;
                                                                                                        r65 = r6;
                                                                                                        r65 = r15;
                                                                                                    } catch (SocketTimeoutException e42) {
                                                                                                        e = e42;
                                                                                                        str = str;
                                                                                                        str2 = str2;
                                                                                                        r120 = r65;
                                                                                                        r20 = 2;
                                                                                                        j = 0;
                                                                                                        r21 = r24;
                                                                                                        r110 = r120;
                                                                                                        socketTimeoutException = e;
                                                                                                        r6 = r20;
                                                                                                        r10 = r21;
                                                                                                        r15 = r110;
                                                                                                        LogHelper.w(str4, str2 + socketTimeoutException + str + this.retryTime);
                                                                                                        i4 = this.retryTime;
                                                                                                        this.retryTime = i4 + 1;
                                                                                                        if (i4 > 30) {
                                                                                                            socketTimeoutException.printStackTrace();
                                                                                                            doDownFail();
                                                                                                            throw new ConnectException(socketTimeoutException);
                                                                                                        }
                                                                                                        if (r10 != 0) {
                                                                                                            r10.close();
                                                                                                        }
                                                                                                        if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                            httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                            httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                        }
                                                                                                        str2 = str2;
                                                                                                        str = str;
                                                                                                        str3 = str5;
                                                                                                        j = j;
                                                                                                        newDownloadUrl = newDownloadUrl;
                                                                                                        r65 = r6;
                                                                                                        r65 = r15;
                                                                                                    } catch (UnknownHostException e43) {
                                                                                                        e = e43;
                                                                                                        str = str;
                                                                                                        str2 = str2;
                                                                                                        r119 = r65;
                                                                                                        r18 = 2;
                                                                                                        j = 0;
                                                                                                        r19 = r24;
                                                                                                        r17 = r119;
                                                                                                        unknownHostException = e;
                                                                                                        r6 = r18;
                                                                                                        r9 = r19;
                                                                                                        r15 = r17;
                                                                                                        LogHelper.w(str4, str2 + unknownHostException + str + this.retryTime);
                                                                                                        i3 = this.retryTime;
                                                                                                        this.retryTime = i3 + 1;
                                                                                                        if (i3 > 30) {
                                                                                                            unknownHostException.printStackTrace();
                                                                                                            doDownFail();
                                                                                                            throw new ConnectException(unknownHostException);
                                                                                                        }
                                                                                                        if (r9 != 0) {
                                                                                                            r9.close();
                                                                                                        }
                                                                                                        if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                            httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                            httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                        }
                                                                                                        str2 = str2;
                                                                                                        str = str;
                                                                                                        str3 = str5;
                                                                                                        j = j;
                                                                                                        newDownloadUrl = newDownloadUrl;
                                                                                                        r65 = r6;
                                                                                                        r65 = r15;
                                                                                                    } catch (ConnectTimeoutException e44) {
                                                                                                        e = e44;
                                                                                                        str = str;
                                                                                                        str2 = str2;
                                                                                                        r118 = r65;
                                                                                                        r7 = 2;
                                                                                                        j = 0;
                                                                                                        r14 = r24;
                                                                                                        r16 = r118;
                                                                                                        connectTimeoutException = e;
                                                                                                        r6 = r7;
                                                                                                        r8 = r14;
                                                                                                        r15 = r16;
                                                                                                        LogHelper.w(str4, str2 + connectTimeoutException + str + this.retryTime);
                                                                                                        i2 = this.retryTime;
                                                                                                        this.retryTime = i2 + 1;
                                                                                                        if (i2 > 30) {
                                                                                                            connectTimeoutException.printStackTrace();
                                                                                                            doDownFail();
                                                                                                            throw new ConnectException(connectTimeoutException);
                                                                                                        }
                                                                                                        if (r8 != 0) {
                                                                                                            r8.close();
                                                                                                        }
                                                                                                        if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                            httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                            httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                        }
                                                                                                        str2 = str2;
                                                                                                        str = str;
                                                                                                        str3 = str5;
                                                                                                        j = j;
                                                                                                        newDownloadUrl = newDownloadUrl;
                                                                                                        r65 = r6;
                                                                                                        r65 = r15;
                                                                                                    } catch (Exception e45) {
                                                                                                        str = str;
                                                                                                        str2 = str2;
                                                                                                        exc = e45;
                                                                                                        r129 = r65;
                                                                                                        r6 = 2;
                                                                                                        j = 0;
                                                                                                        r13 = r24;
                                                                                                        r15 = r129;
                                                                                                        StringBuilder sb10 = new StringBuilder();
                                                                                                        str2 = str2;
                                                                                                        sb10.append(str2);
                                                                                                        sb10.append(exc);
                                                                                                        str = str;
                                                                                                        sb10.append(str);
                                                                                                        sb10.append(this.retryTime);
                                                                                                        LogHelper.w(str4, sb10.toString());
                                                                                                        i = this.retryTime;
                                                                                                        this.retryTime = i + 1;
                                                                                                        if (i > 30) {
                                                                                                            exc.printStackTrace();
                                                                                                            doDownFail();
                                                                                                            throw new UpgradeException(exc);
                                                                                                        }
                                                                                                        if (r13 != 0) {
                                                                                                            r13.close();
                                                                                                        }
                                                                                                        if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                            httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                            httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                        }
                                                                                                        str2 = str2;
                                                                                                        str = str;
                                                                                                        str3 = str5;
                                                                                                        j = j;
                                                                                                        newDownloadUrl = newDownloadUrl;
                                                                                                        r65 = r6;
                                                                                                        r65 = r15;
                                                                                                    }
                                                                                                }
                                                                                                str2 = str2;
                                                                                                r65 = r138;
                                                                                                str = str;
                                                                                            } catch (SocketException e46) {
                                                                                                e = e46;
                                                                                                str = str;
                                                                                                str2 = str2;
                                                                                                r62 = r65;
                                                                                                r121 = r62;
                                                                                                r22 = 2;
                                                                                                j = 0;
                                                                                                r23 = r24;
                                                                                                r111 = r121;
                                                                                                socketException = e;
                                                                                                r6 = r22;
                                                                                                r11 = r23;
                                                                                                r15 = r111;
                                                                                                LogHelper.w(str4, str2 + socketException + str + this.retryTime);
                                                                                                i5 = this.retryTime;
                                                                                                this.retryTime = i5 + 1;
                                                                                                if (i5 > 30) {
                                                                                                    socketException.printStackTrace();
                                                                                                    doDownFail();
                                                                                                    throw new ConnectException(socketException);
                                                                                                }
                                                                                                if (r11 != 0) {
                                                                                                    r11.close();
                                                                                                }
                                                                                                if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                    httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                    httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                }
                                                                                                str2 = str2;
                                                                                                str = str;
                                                                                                str3 = str5;
                                                                                                j = j;
                                                                                                newDownloadUrl = newDownloadUrl;
                                                                                                r65 = r6;
                                                                                                r65 = r15;
                                                                                            } catch (SocketTimeoutException e47) {
                                                                                                e = e47;
                                                                                                str = str;
                                                                                                str2 = str2;
                                                                                                r61 = r65;
                                                                                                r120 = r61;
                                                                                                r20 = 2;
                                                                                                j = 0;
                                                                                                r21 = r24;
                                                                                                r110 = r120;
                                                                                                socketTimeoutException = e;
                                                                                                r6 = r20;
                                                                                                r10 = r21;
                                                                                                r15 = r110;
                                                                                                LogHelper.w(str4, str2 + socketTimeoutException + str + this.retryTime);
                                                                                                i4 = this.retryTime;
                                                                                                this.retryTime = i4 + 1;
                                                                                                if (i4 > 30) {
                                                                                                    socketTimeoutException.printStackTrace();
                                                                                                    doDownFail();
                                                                                                    throw new ConnectException(socketTimeoutException);
                                                                                                }
                                                                                                if (r10 != 0) {
                                                                                                    r10.close();
                                                                                                }
                                                                                                if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                    httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                    httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                }
                                                                                                str2 = str2;
                                                                                                str = str;
                                                                                                str3 = str5;
                                                                                                j = j;
                                                                                                newDownloadUrl = newDownloadUrl;
                                                                                                r65 = r6;
                                                                                                r65 = r15;
                                                                                            } catch (UnknownHostException e48) {
                                                                                                e = e48;
                                                                                                str = str;
                                                                                                str2 = str2;
                                                                                                r60 = r65;
                                                                                                r119 = r60;
                                                                                                r18 = 2;
                                                                                                j = 0;
                                                                                                r19 = r24;
                                                                                                r17 = r119;
                                                                                                unknownHostException = e;
                                                                                                r6 = r18;
                                                                                                r9 = r19;
                                                                                                r15 = r17;
                                                                                                LogHelper.w(str4, str2 + unknownHostException + str + this.retryTime);
                                                                                                i3 = this.retryTime;
                                                                                                this.retryTime = i3 + 1;
                                                                                                if (i3 > 30) {
                                                                                                    unknownHostException.printStackTrace();
                                                                                                    doDownFail();
                                                                                                    throw new ConnectException(unknownHostException);
                                                                                                }
                                                                                                if (r9 != 0) {
                                                                                                    r9.close();
                                                                                                }
                                                                                                if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                    httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                    httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                }
                                                                                                str2 = str2;
                                                                                                str = str;
                                                                                                str3 = str5;
                                                                                                j = j;
                                                                                                newDownloadUrl = newDownloadUrl;
                                                                                                r65 = r6;
                                                                                                r65 = r15;
                                                                                            } catch (ConnectTimeoutException e49) {
                                                                                                e = e49;
                                                                                                str = str;
                                                                                                str2 = str2;
                                                                                                r59 = r65;
                                                                                                r118 = r59;
                                                                                                r7 = 2;
                                                                                                j = 0;
                                                                                                r14 = r24;
                                                                                                r16 = r118;
                                                                                                connectTimeoutException = e;
                                                                                                r6 = r7;
                                                                                                r8 = r14;
                                                                                                r15 = r16;
                                                                                                LogHelper.w(str4, str2 + connectTimeoutException + str + this.retryTime);
                                                                                                i2 = this.retryTime;
                                                                                                this.retryTime = i2 + 1;
                                                                                                if (i2 > 30) {
                                                                                                    connectTimeoutException.printStackTrace();
                                                                                                    doDownFail();
                                                                                                    throw new ConnectException(connectTimeoutException);
                                                                                                }
                                                                                                if (r8 != 0) {
                                                                                                    r8.close();
                                                                                                }
                                                                                                if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                    httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                    httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                }
                                                                                                str2 = str2;
                                                                                                str = str;
                                                                                                str3 = str5;
                                                                                                j = j;
                                                                                                newDownloadUrl = newDownloadUrl;
                                                                                                r65 = r6;
                                                                                                r65 = r15;
                                                                                            } catch (Exception e50) {
                                                                                                e = e50;
                                                                                                str = str;
                                                                                                str2 = str2;
                                                                                                r63 = r65;
                                                                                            }
                                                                                        }
                                                                                        str = str;
                                                                                        str2 = str2;
                                                                                        r138 = r65;
                                                                                        this.downloadStatus = 1;
                                                                                    } catch (SocketException e51) {
                                                                                        e = e51;
                                                                                        newDownloadUrl = newDownloadUrl;
                                                                                    } catch (SocketTimeoutException e52) {
                                                                                        e = e52;
                                                                                        newDownloadUrl = newDownloadUrl;
                                                                                    } catch (UnknownHostException e53) {
                                                                                        e = e53;
                                                                                        newDownloadUrl = newDownloadUrl;
                                                                                    } catch (ConnectTimeoutException e54) {
                                                                                        e = e54;
                                                                                        newDownloadUrl = newDownloadUrl;
                                                                                    } catch (Exception e55) {
                                                                                        e = e55;
                                                                                        str = str;
                                                                                        str2 = str2;
                                                                                        newDownloadUrl = newDownloadUrl;
                                                                                        r63 = r65;
                                                                                    }
                                                                                } catch (SocketException e56) {
                                                                                    newDownloadUrl = newDownloadUrl;
                                                                                    str = str;
                                                                                    str2 = str2;
                                                                                    j = 0;
                                                                                    socketException = e56;
                                                                                    r126 = r65;
                                                                                    r6 = 2;
                                                                                    r11 = r24;
                                                                                    r15 = r126;
                                                                                    LogHelper.w(str4, str2 + socketException + str + this.retryTime);
                                                                                    i5 = this.retryTime;
                                                                                    this.retryTime = i5 + 1;
                                                                                    if (i5 > 30) {
                                                                                        socketException.printStackTrace();
                                                                                        doDownFail();
                                                                                        throw new ConnectException(socketException);
                                                                                    }
                                                                                    if (r11 != 0) {
                                                                                        r11.close();
                                                                                    }
                                                                                    if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                        httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                        httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                    }
                                                                                    str2 = str2;
                                                                                    str = str;
                                                                                    str3 = str5;
                                                                                    j = j;
                                                                                    newDownloadUrl = newDownloadUrl;
                                                                                    r65 = r6;
                                                                                    r65 = r15;
                                                                                } catch (SocketTimeoutException e57) {
                                                                                    newDownloadUrl = newDownloadUrl;
                                                                                    str = str;
                                                                                    str2 = str2;
                                                                                    j = 0;
                                                                                    socketTimeoutException = e57;
                                                                                    r125 = r65;
                                                                                    r6 = 2;
                                                                                    r10 = r24;
                                                                                    r15 = r125;
                                                                                    LogHelper.w(str4, str2 + socketTimeoutException + str + this.retryTime);
                                                                                    i4 = this.retryTime;
                                                                                    this.retryTime = i4 + 1;
                                                                                    if (i4 > 30) {
                                                                                        socketTimeoutException.printStackTrace();
                                                                                        doDownFail();
                                                                                        throw new ConnectException(socketTimeoutException);
                                                                                    }
                                                                                    if (r10 != 0) {
                                                                                        r10.close();
                                                                                    }
                                                                                    if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                        httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                        httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                    }
                                                                                    str2 = str2;
                                                                                    str = str;
                                                                                    str3 = str5;
                                                                                    j = j;
                                                                                    newDownloadUrl = newDownloadUrl;
                                                                                    r65 = r6;
                                                                                    r65 = r15;
                                                                                } catch (UnknownHostException e58) {
                                                                                    newDownloadUrl = newDownloadUrl;
                                                                                    str = str;
                                                                                    str2 = str2;
                                                                                    j = 0;
                                                                                    unknownHostException = e58;
                                                                                    r124 = r65;
                                                                                    r6 = 2;
                                                                                    r9 = r24;
                                                                                    r15 = r124;
                                                                                    LogHelper.w(str4, str2 + unknownHostException + str + this.retryTime);
                                                                                    i3 = this.retryTime;
                                                                                    this.retryTime = i3 + 1;
                                                                                    if (i3 > 30) {
                                                                                        unknownHostException.printStackTrace();
                                                                                        doDownFail();
                                                                                        throw new ConnectException(unknownHostException);
                                                                                    }
                                                                                    if (r9 != 0) {
                                                                                        r9.close();
                                                                                    }
                                                                                    if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                        httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                        httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                    }
                                                                                    str2 = str2;
                                                                                    str = str;
                                                                                    str3 = str5;
                                                                                    j = j;
                                                                                    newDownloadUrl = newDownloadUrl;
                                                                                    r65 = r6;
                                                                                    r65 = r15;
                                                                                } catch (ConnectTimeoutException e59) {
                                                                                    newDownloadUrl = newDownloadUrl;
                                                                                    str = str;
                                                                                    str2 = str2;
                                                                                    j = 0;
                                                                                    connectTimeoutException = e59;
                                                                                    r123 = r65;
                                                                                    r6 = 2;
                                                                                    r8 = r24;
                                                                                    r15 = r123;
                                                                                    LogHelper.w(str4, str2 + connectTimeoutException + str + this.retryTime);
                                                                                    i2 = this.retryTime;
                                                                                    this.retryTime = i2 + 1;
                                                                                    if (i2 > 30) {
                                                                                        connectTimeoutException.printStackTrace();
                                                                                        doDownFail();
                                                                                        throw new ConnectException(connectTimeoutException);
                                                                                    }
                                                                                    if (r8 != 0) {
                                                                                        r8.close();
                                                                                    }
                                                                                    if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                        httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                        httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                    }
                                                                                    str2 = str2;
                                                                                    str = str;
                                                                                    str3 = str5;
                                                                                    j = j;
                                                                                    newDownloadUrl = newDownloadUrl;
                                                                                    r65 = r6;
                                                                                    r65 = r15;
                                                                                } catch (Exception e60) {
                                                                                    str = str;
                                                                                    str2 = str2;
                                                                                    newDownloadUrl = newDownloadUrl;
                                                                                    exc = e60;
                                                                                    j = 0;
                                                                                    r122 = r65;
                                                                                    r6 = 2;
                                                                                    r13 = r24;
                                                                                    r15 = r122;
                                                                                    StringBuilder sb11 = new StringBuilder();
                                                                                    str2 = str2;
                                                                                    sb11.append(str2);
                                                                                    sb11.append(exc);
                                                                                    str = str;
                                                                                    sb11.append(str);
                                                                                    sb11.append(this.retryTime);
                                                                                    LogHelper.w(str4, sb11.toString());
                                                                                    i = this.retryTime;
                                                                                    this.retryTime = i + 1;
                                                                                    if (i > 30) {
                                                                                        exc.printStackTrace();
                                                                                        doDownFail();
                                                                                        throw new UpgradeException(exc);
                                                                                    }
                                                                                    if (r13 != 0) {
                                                                                        r13.close();
                                                                                    }
                                                                                    if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                        httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                        httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                    }
                                                                                    str2 = str2;
                                                                                    str = str;
                                                                                    str3 = str5;
                                                                                    j = j;
                                                                                    newDownloadUrl = newDownloadUrl;
                                                                                    r65 = r6;
                                                                                    r65 = r15;
                                                                                }
                                                                            } else {
                                                                                str = str;
                                                                                str2 = str2;
                                                                                newDownloadUrl = newDownloadUrl;
                                                                                r138 = r65;
                                                                            }
                                                                            if (inputStream != null) {
                                                                                try {
                                                                                    inputStream.close();
                                                                                } catch (Exception e61) {
                                                                                    e61.printStackTrace();
                                                                                }
                                                                            }
                                                                            try {
                                                                                Long[] lArr3 = new Long[1];
                                                                                try {
                                                                                    lArr3[0] = Long.valueOf(this.downSize);
                                                                                    publishProgress(lArr3);
                                                                                    setDownLoadData();
                                                                                    if (this.downloadStatus == 1) {
                                                                                        try {
                                                                                            if (this.bStop) {
                                                                                                LogHelper.w(str4, "pause download and return !");
                                                                                                try {
                                                                                                    r24.close();
                                                                                                    if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                        httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                        httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                        return;
                                                                                                    }
                                                                                                    return;
                                                                                                } catch (Exception e62) {
                                                                                                    LogHelper.w(str4, "download destroy failed : " + e62);
                                                                                                    e62.printStackTrace();
                                                                                                    return;
                                                                                                }
                                                                                            }
                                                                                        } catch (SocketException e63) {
                                                                                            socketException = e63;
                                                                                            r214 = r138;
                                                                                            str2 = str2;
                                                                                            r133 = r214;
                                                                                            str = str;
                                                                                            r6 = 2;
                                                                                            j = 0;
                                                                                            r11 = r24;
                                                                                            r15 = r133;
                                                                                            LogHelper.w(str4, str2 + socketException + str + this.retryTime);
                                                                                            i5 = this.retryTime;
                                                                                            this.retryTime = i5 + 1;
                                                                                            if (i5 > 30) {
                                                                                                socketException.printStackTrace();
                                                                                                doDownFail();
                                                                                                throw new ConnectException(socketException);
                                                                                            }
                                                                                            if (r11 != 0) {
                                                                                                r11.close();
                                                                                            }
                                                                                            if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                            }
                                                                                            str2 = str2;
                                                                                            str = str;
                                                                                            str3 = str5;
                                                                                            j = j;
                                                                                            newDownloadUrl = newDownloadUrl;
                                                                                            r65 = r6;
                                                                                            r65 = r15;
                                                                                        } catch (SocketTimeoutException e64) {
                                                                                            socketTimeoutException = e64;
                                                                                            r213 = r138;
                                                                                            str2 = str2;
                                                                                            r132 = r213;
                                                                                            str = str;
                                                                                            r6 = 2;
                                                                                            j = 0;
                                                                                            r10 = r24;
                                                                                            r15 = r132;
                                                                                            LogHelper.w(str4, str2 + socketTimeoutException + str + this.retryTime);
                                                                                            i4 = this.retryTime;
                                                                                            this.retryTime = i4 + 1;
                                                                                            if (i4 > 30) {
                                                                                                socketTimeoutException.printStackTrace();
                                                                                                doDownFail();
                                                                                                throw new ConnectException(socketTimeoutException);
                                                                                            }
                                                                                            if (r10 != 0) {
                                                                                                r10.close();
                                                                                            }
                                                                                            if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                            }
                                                                                            str2 = str2;
                                                                                            str = str;
                                                                                            str3 = str5;
                                                                                            j = j;
                                                                                            newDownloadUrl = newDownloadUrl;
                                                                                            r65 = r6;
                                                                                            r65 = r15;
                                                                                        } catch (UnknownHostException e65) {
                                                                                            unknownHostException = e65;
                                                                                            r212 = r138;
                                                                                            str2 = str2;
                                                                                            r131 = r212;
                                                                                            str = str;
                                                                                            r6 = 2;
                                                                                            j = 0;
                                                                                            r9 = r24;
                                                                                            r15 = r131;
                                                                                            LogHelper.w(str4, str2 + unknownHostException + str + this.retryTime);
                                                                                            i3 = this.retryTime;
                                                                                            this.retryTime = i3 + 1;
                                                                                            if (i3 > 30) {
                                                                                                unknownHostException.printStackTrace();
                                                                                                doDownFail();
                                                                                                throw new ConnectException(unknownHostException);
                                                                                            }
                                                                                            if (r9 != 0) {
                                                                                                r9.close();
                                                                                            }
                                                                                            if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                            }
                                                                                            str2 = str2;
                                                                                            str = str;
                                                                                            str3 = str5;
                                                                                            j = j;
                                                                                            newDownloadUrl = newDownloadUrl;
                                                                                            r65 = r6;
                                                                                            r65 = r15;
                                                                                        } catch (ConnectTimeoutException e66) {
                                                                                            connectTimeoutException = e66;
                                                                                            r211 = r138;
                                                                                            str2 = str2;
                                                                                            r130 = r211;
                                                                                            str = str;
                                                                                            r6 = 2;
                                                                                            j = 0;
                                                                                            r8 = r24;
                                                                                            r15 = r130;
                                                                                            LogHelper.w(str4, str2 + connectTimeoutException + str + this.retryTime);
                                                                                            i2 = this.retryTime;
                                                                                            this.retryTime = i2 + 1;
                                                                                            if (i2 > 30) {
                                                                                                connectTimeoutException.printStackTrace();
                                                                                                doDownFail();
                                                                                                throw new ConnectException(connectTimeoutException);
                                                                                            }
                                                                                            if (r8 != 0) {
                                                                                                r8.close();
                                                                                            }
                                                                                            if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                            }
                                                                                            str2 = str2;
                                                                                            str = str;
                                                                                            str3 = str5;
                                                                                            j = j;
                                                                                            newDownloadUrl = newDownloadUrl;
                                                                                            r65 = r6;
                                                                                            r65 = r15;
                                                                                        } catch (Exception e67) {
                                                                                            exc = e67;
                                                                                            r210 = r138;
                                                                                            r129 = r210;
                                                                                            r6 = 2;
                                                                                            j = 0;
                                                                                            r13 = r24;
                                                                                            r15 = r129;
                                                                                            StringBuilder sb12 = new StringBuilder();
                                                                                            str2 = str2;
                                                                                            sb12.append(str2);
                                                                                            sb12.append(exc);
                                                                                            str = str;
                                                                                            sb12.append(str);
                                                                                            sb12.append(this.retryTime);
                                                                                            LogHelper.w(str4, sb12.toString());
                                                                                            i = this.retryTime;
                                                                                            this.retryTime = i + 1;
                                                                                            if (i > 30) {
                                                                                                exc.printStackTrace();
                                                                                                doDownFail();
                                                                                                throw new UpgradeException(exc);
                                                                                            }
                                                                                            if (r13 != 0) {
                                                                                                r13.close();
                                                                                            }
                                                                                            if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                            }
                                                                                            str2 = str2;
                                                                                            str = str;
                                                                                            str3 = str5;
                                                                                            j = j;
                                                                                            newDownloadUrl = newDownloadUrl;
                                                                                            r65 = r6;
                                                                                            r65 = r15;
                                                                                        }
                                                                                    }
                                                                                    if (this.downSize == this.fileSize) {
                                                                                        j = 0;
                                                                                        if (this.fileSize > 0) {
                                                                                            try {
                                                                                                PrefUtil.setDownloadSize(this.mContext, str5 + this.downSize);
                                                                                                LogHelper.w(str4, "download size reach expected size : " + this.downSize);
                                                                                                if (Util.isDownloadPatchFile(this.mContext)) {
                                                                                                    this.downloadStatus = 2;
                                                                                                    PrefUtil.setDownloadStatus(this.mContext, str5 + this.downloadStatus);
                                                                                                    try {
                                                                                                        r24.close();
                                                                                                        if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                            httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                            httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                            return;
                                                                                                        }
                                                                                                        return;
                                                                                                    } catch (Exception e68) {
                                                                                                        LogHelper.w(str4, "download destroy failed : " + e68);
                                                                                                        e68.printStackTrace();
                                                                                                        return;
                                                                                                    }
                                                                                                }
                                                                                                try {
                                                                                                    this.downloadStatus = 4;
                                                                                                    PrefUtil.setDownloadStatus(this.mContext, str5 + this.downloadStatus);
                                                                                                    md5 = Util.getMD5((File) r138);
                                                                                                    String patchFileMD7 = PrefUtil.getPatchFileMD5(this.mContext);
                                                                                                    if (md5 == null && md5.equalsIgnoreCase(patchFileMD7)) {
                                                                                                        LogHelper.w(str4, "download patch md5 check success : " + md5);
                                                                                                        r127 = r138;
                                                                                                        try {
                                                                                                            File fileCreatePatchedFile2 = UpdatePatchTool.createPatchedFile(this.mContext, new File(Util.getNewApkFilePath(this.mContext)), r127);
                                                                                                            if (fileCreatePatchedFile2 != null && fileCreatePatchedFile2.exists()) {
                                                                                                                try {
                                                                                                                    this.downloadStatus = 2;
                                                                                                                    PrefUtil.setDownloadStatus(this.mContext, str5 + this.downloadStatus);
                                                                                                                    LogHelper.w(str4, "download patch success apkfile : " + fileCreatePatchedFile2);
                                                                                                                    try {
                                                                                                                        r24.close();
                                                                                                                        if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                                            httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                                            httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                                            return;
                                                                                                                        }
                                                                                                                        return;
                                                                                                                    } catch (Exception e69) {
                                                                                                                        LogHelper.w(str4, "download destroy failed : " + e69);
                                                                                                                        e69.printStackTrace();
                                                                                                                        return;
                                                                                                                    }
                                                                                                                } catch (SocketException e70) {
                                                                                                                    socketException = e70;
                                                                                                                    r40 = 2;
                                                                                                                    r39 = r24;
                                                                                                                    r115 = r127;
                                                                                                                    str2 = str2;
                                                                                                                    str = str;
                                                                                                                    r6 = r40;
                                                                                                                    r11 = r39;
                                                                                                                    r15 = r115;
                                                                                                                    LogHelper.w(str4, str2 + socketException + str + this.retryTime);
                                                                                                                    i5 = this.retryTime;
                                                                                                                    this.retryTime = i5 + 1;
                                                                                                                    if (i5 > 30) {
                                                                                                                        socketException.printStackTrace();
                                                                                                                        doDownFail();
                                                                                                                        throw new ConnectException(socketException);
                                                                                                                    }
                                                                                                                    if (r11 != 0) {
                                                                                                                        r11.close();
                                                                                                                    }
                                                                                                                    if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                                        httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                                        httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                                    }
                                                                                                                    str2 = str2;
                                                                                                                    str = str;
                                                                                                                    str3 = str5;
                                                                                                                    j = j;
                                                                                                                    newDownloadUrl = newDownloadUrl;
                                                                                                                    r65 = r6;
                                                                                                                    r65 = r15;
                                                                                                                } catch (SocketTimeoutException e71) {
                                                                                                                    socketTimeoutException = e71;
                                                                                                                    r38 = 2;
                                                                                                                    r37 = r24;
                                                                                                                    r114 = r127;
                                                                                                                    str2 = str2;
                                                                                                                    str = str;
                                                                                                                    r6 = r38;
                                                                                                                    r10 = r37;
                                                                                                                    r15 = r114;
                                                                                                                    LogHelper.w(str4, str2 + socketTimeoutException + str + this.retryTime);
                                                                                                                    i4 = this.retryTime;
                                                                                                                    this.retryTime = i4 + 1;
                                                                                                                    if (i4 > 30) {
                                                                                                                        socketTimeoutException.printStackTrace();
                                                                                                                        doDownFail();
                                                                                                                        throw new ConnectException(socketTimeoutException);
                                                                                                                    }
                                                                                                                    if (r10 != 0) {
                                                                                                                        r10.close();
                                                                                                                    }
                                                                                                                    if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                                        httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                                        httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                                    }
                                                                                                                    str2 = str2;
                                                                                                                    str = str;
                                                                                                                    str3 = str5;
                                                                                                                    j = j;
                                                                                                                    newDownloadUrl = newDownloadUrl;
                                                                                                                    r65 = r6;
                                                                                                                    r65 = r15;
                                                                                                                } catch (UnknownHostException e72) {
                                                                                                                    unknownHostException = e72;
                                                                                                                    r36 = 2;
                                                                                                                    r35 = r24;
                                                                                                                    r113 = r127;
                                                                                                                    str2 = str2;
                                                                                                                    str = str;
                                                                                                                    r6 = r36;
                                                                                                                    r9 = r35;
                                                                                                                    r15 = r113;
                                                                                                                    LogHelper.w(str4, str2 + unknownHostException + str + this.retryTime);
                                                                                                                    i3 = this.retryTime;
                                                                                                                    this.retryTime = i3 + 1;
                                                                                                                    if (i3 > 30) {
                                                                                                                        unknownHostException.printStackTrace();
                                                                                                                        doDownFail();
                                                                                                                        throw new ConnectException(unknownHostException);
                                                                                                                    }
                                                                                                                    if (r9 != 0) {
                                                                                                                        r9.close();
                                                                                                                    }
                                                                                                                    if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                                        httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                                        httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                                    }
                                                                                                                    str2 = str2;
                                                                                                                    str = str;
                                                                                                                    str3 = str5;
                                                                                                                    j = j;
                                                                                                                    newDownloadUrl = newDownloadUrl;
                                                                                                                    r65 = r6;
                                                                                                                    r65 = r15;
                                                                                                                } catch (ConnectTimeoutException e73) {
                                                                                                                    connectTimeoutException = e73;
                                                                                                                    r34 = 2;
                                                                                                                    r33 = r24;
                                                                                                                    r112 = r127;
                                                                                                                    str2 = str2;
                                                                                                                    str = str;
                                                                                                                    r6 = r34;
                                                                                                                    r8 = r33;
                                                                                                                    r15 = r112;
                                                                                                                    LogHelper.w(str4, str2 + connectTimeoutException + str + this.retryTime);
                                                                                                                    i2 = this.retryTime;
                                                                                                                    this.retryTime = i2 + 1;
                                                                                                                    if (i2 > 30) {
                                                                                                                        connectTimeoutException.printStackTrace();
                                                                                                                        doDownFail();
                                                                                                                        throw new ConnectException(connectTimeoutException);
                                                                                                                    }
                                                                                                                    if (r8 != 0) {
                                                                                                                        r8.close();
                                                                                                                    }
                                                                                                                    if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                                        httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                                        httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                                    }
                                                                                                                    str2 = str2;
                                                                                                                    str = str;
                                                                                                                    str3 = str5;
                                                                                                                    j = j;
                                                                                                                    newDownloadUrl = newDownloadUrl;
                                                                                                                    r65 = r6;
                                                                                                                    r65 = r15;
                                                                                                                } catch (Exception e74) {
                                                                                                                    exc = e74;
                                                                                                                    r6 = 2;
                                                                                                                    r13 = r24;
                                                                                                                    r15 = r127;
                                                                                                                    StringBuilder sb13 = new StringBuilder();
                                                                                                                    str2 = str2;
                                                                                                                    sb13.append(str2);
                                                                                                                    sb13.append(exc);
                                                                                                                    str = str;
                                                                                                                    sb13.append(str);
                                                                                                                    sb13.append(this.retryTime);
                                                                                                                    LogHelper.w(str4, sb13.toString());
                                                                                                                    i = this.retryTime;
                                                                                                                    this.retryTime = i + 1;
                                                                                                                    if (i > 30) {
                                                                                                                        exc.printStackTrace();
                                                                                                                        doDownFail();
                                                                                                                        throw new UpgradeException(exc);
                                                                                                                    }
                                                                                                                    if (r13 != 0) {
                                                                                                                        r13.close();
                                                                                                                    }
                                                                                                                    if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                                        httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                                        httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                                    }
                                                                                                                    str2 = str2;
                                                                                                                    str = str;
                                                                                                                    str3 = str5;
                                                                                                                    j = j;
                                                                                                                    newDownloadUrl = newDownloadUrl;
                                                                                                                    r65 = r6;
                                                                                                                    r65 = r15;
                                                                                                                }
                                                                                                            }
                                                                                                        } catch (SocketException e75) {
                                                                                                            e = e75;
                                                                                                            socketException = e;
                                                                                                            str2 = str2;
                                                                                                            str = str;
                                                                                                            r126 = r127;
                                                                                                            r6 = 2;
                                                                                                            r11 = r24;
                                                                                                            r15 = r126;
                                                                                                            LogHelper.w(str4, str2 + socketException + str + this.retryTime);
                                                                                                            i5 = this.retryTime;
                                                                                                            this.retryTime = i5 + 1;
                                                                                                            if (i5 > 30) {
                                                                                                                socketException.printStackTrace();
                                                                                                                doDownFail();
                                                                                                                throw new ConnectException(socketException);
                                                                                                            }
                                                                                                            if (r11 != 0) {
                                                                                                                r11.close();
                                                                                                            }
                                                                                                            if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                                httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                                httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                            }
                                                                                                            str2 = str2;
                                                                                                            str = str;
                                                                                                            str3 = str5;
                                                                                                            j = j;
                                                                                                            newDownloadUrl = newDownloadUrl;
                                                                                                            r65 = r6;
                                                                                                            r65 = r15;
                                                                                                        } catch (SocketTimeoutException e76) {
                                                                                                            e = e76;
                                                                                                            socketTimeoutException = e;
                                                                                                            str2 = str2;
                                                                                                            str = str;
                                                                                                            r125 = r127;
                                                                                                            r6 = 2;
                                                                                                            r10 = r24;
                                                                                                            r15 = r125;
                                                                                                            LogHelper.w(str4, str2 + socketTimeoutException + str + this.retryTime);
                                                                                                            i4 = this.retryTime;
                                                                                                            this.retryTime = i4 + 1;
                                                                                                            if (i4 > 30) {
                                                                                                                socketTimeoutException.printStackTrace();
                                                                                                                doDownFail();
                                                                                                                throw new ConnectException(socketTimeoutException);
                                                                                                            }
                                                                                                            if (r10 != 0) {
                                                                                                                r10.close();
                                                                                                            }
                                                                                                            if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                                httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                                httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                            }
                                                                                                            str2 = str2;
                                                                                                            str = str;
                                                                                                            str3 = str5;
                                                                                                            j = j;
                                                                                                            newDownloadUrl = newDownloadUrl;
                                                                                                            r65 = r6;
                                                                                                            r65 = r15;
                                                                                                        } catch (UnknownHostException e77) {
                                                                                                            e = e77;
                                                                                                            unknownHostException = e;
                                                                                                            str2 = str2;
                                                                                                            str = str;
                                                                                                            r124 = r127;
                                                                                                            r6 = 2;
                                                                                                            r9 = r24;
                                                                                                            r15 = r124;
                                                                                                            LogHelper.w(str4, str2 + unknownHostException + str + this.retryTime);
                                                                                                            i3 = this.retryTime;
                                                                                                            this.retryTime = i3 + 1;
                                                                                                            if (i3 > 30) {
                                                                                                                unknownHostException.printStackTrace();
                                                                                                                doDownFail();
                                                                                                                throw new ConnectException(unknownHostException);
                                                                                                            }
                                                                                                            if (r9 != 0) {
                                                                                                                r9.close();
                                                                                                            }
                                                                                                            if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                                httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                                httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                            }
                                                                                                            str2 = str2;
                                                                                                            str = str;
                                                                                                            str3 = str5;
                                                                                                            j = j;
                                                                                                            newDownloadUrl = newDownloadUrl;
                                                                                                            r65 = r6;
                                                                                                            r65 = r15;
                                                                                                        } catch (ConnectTimeoutException e78) {
                                                                                                            e = e78;
                                                                                                            connectTimeoutException = e;
                                                                                                            str2 = str2;
                                                                                                            str = str;
                                                                                                            r123 = r127;
                                                                                                            r6 = 2;
                                                                                                            r8 = r24;
                                                                                                            r15 = r123;
                                                                                                            LogHelper.w(str4, str2 + connectTimeoutException + str + this.retryTime);
                                                                                                            i2 = this.retryTime;
                                                                                                            this.retryTime = i2 + 1;
                                                                                                            if (i2 > 30) {
                                                                                                                connectTimeoutException.printStackTrace();
                                                                                                                doDownFail();
                                                                                                                throw new ConnectException(connectTimeoutException);
                                                                                                            }
                                                                                                            if (r8 != 0) {
                                                                                                                r8.close();
                                                                                                            }
                                                                                                            if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                                httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                                httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                            }
                                                                                                            str2 = str2;
                                                                                                            str = str;
                                                                                                            str3 = str5;
                                                                                                            j = j;
                                                                                                            newDownloadUrl = newDownloadUrl;
                                                                                                            r65 = r6;
                                                                                                            r65 = r15;
                                                                                                        } catch (Exception e79) {
                                                                                                            e = e79;
                                                                                                            exc = e;
                                                                                                            r122 = r127;
                                                                                                            r6 = 2;
                                                                                                            r13 = r24;
                                                                                                            r15 = r122;
                                                                                                            StringBuilder sb14 = new StringBuilder();
                                                                                                            str2 = str2;
                                                                                                            sb14.append(str2);
                                                                                                            sb14.append(exc);
                                                                                                            str = str;
                                                                                                            sb14.append(str);
                                                                                                            sb14.append(this.retryTime);
                                                                                                            LogHelper.w(str4, sb14.toString());
                                                                                                            i = this.retryTime;
                                                                                                            this.retryTime = i + 1;
                                                                                                            if (i > 30) {
                                                                                                                exc.printStackTrace();
                                                                                                                doDownFail();
                                                                                                                throw new UpgradeException(exc);
                                                                                                            }
                                                                                                            if (r13 != 0) {
                                                                                                                r13.close();
                                                                                                            }
                                                                                                            if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                                httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                                httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                            }
                                                                                                            str2 = str2;
                                                                                                            str = str;
                                                                                                            str3 = str5;
                                                                                                            j = j;
                                                                                                            newDownloadUrl = newDownloadUrl;
                                                                                                            r65 = r6;
                                                                                                            r65 = r15;
                                                                                                        }
                                                                                                    }
                                                                                                    LogHelper.w(str4, "download patch md5 is " + md5 + " but expected : " + patchFileMD7);
                                                                                                    throw new CheckMd5Exception(CheckMd5Exception.FILE_PATCH, md5, patchFileMD7);
                                                                                                } catch (SocketException e80) {
                                                                                                    e = e80;
                                                                                                    r127 = r138;
                                                                                                } catch (SocketTimeoutException e81) {
                                                                                                    e = e81;
                                                                                                    r127 = r138;
                                                                                                } catch (UnknownHostException e82) {
                                                                                                    e = e82;
                                                                                                    r127 = r138;
                                                                                                } catch (ConnectTimeoutException e83) {
                                                                                                    e = e83;
                                                                                                    r127 = r138;
                                                                                                } catch (Exception e84) {
                                                                                                    e = e84;
                                                                                                    r127 = r138;
                                                                                                }
                                                                                            } catch (SocketException e85) {
                                                                                                e = e85;
                                                                                                r138 = r138;
                                                                                                r65 = 2;
                                                                                                socketException = e;
                                                                                                r40 = r65;
                                                                                                r39 = r24;
                                                                                                r115 = r138;
                                                                                                str2 = str2;
                                                                                                str = str;
                                                                                                r6 = r40;
                                                                                                r11 = r39;
                                                                                                r15 = r115;
                                                                                                LogHelper.w(str4, str2 + socketException + str + this.retryTime);
                                                                                                i5 = this.retryTime;
                                                                                                this.retryTime = i5 + 1;
                                                                                                if (i5 > 30) {
                                                                                                    socketException.printStackTrace();
                                                                                                    doDownFail();
                                                                                                    throw new ConnectException(socketException);
                                                                                                }
                                                                                                if (r11 != 0) {
                                                                                                    r11.close();
                                                                                                }
                                                                                                if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                    httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                    httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                }
                                                                                                str2 = str2;
                                                                                                str = str;
                                                                                                str3 = str5;
                                                                                                j = j;
                                                                                                newDownloadUrl = newDownloadUrl;
                                                                                                r65 = r6;
                                                                                                r65 = r15;
                                                                                            } catch (SocketTimeoutException e86) {
                                                                                                e = e86;
                                                                                                r138 = r138;
                                                                                                r65 = 2;
                                                                                                socketTimeoutException = e;
                                                                                                r38 = r65;
                                                                                                r37 = r24;
                                                                                                r114 = r138;
                                                                                                str2 = str2;
                                                                                                str = str;
                                                                                                r6 = r38;
                                                                                                r10 = r37;
                                                                                                r15 = r114;
                                                                                                LogHelper.w(str4, str2 + socketTimeoutException + str + this.retryTime);
                                                                                                i4 = this.retryTime;
                                                                                                this.retryTime = i4 + 1;
                                                                                                if (i4 > 30) {
                                                                                                    socketTimeoutException.printStackTrace();
                                                                                                    doDownFail();
                                                                                                    throw new ConnectException(socketTimeoutException);
                                                                                                }
                                                                                                if (r10 != 0) {
                                                                                                    r10.close();
                                                                                                }
                                                                                                if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                    httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                    httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                }
                                                                                                str2 = str2;
                                                                                                str = str;
                                                                                                str3 = str5;
                                                                                                j = j;
                                                                                                newDownloadUrl = newDownloadUrl;
                                                                                                r65 = r6;
                                                                                                r65 = r15;
                                                                                            } catch (UnknownHostException e87) {
                                                                                                e = e87;
                                                                                                r138 = r138;
                                                                                                r65 = 2;
                                                                                                unknownHostException = e;
                                                                                                r36 = r65;
                                                                                                r35 = r24;
                                                                                                r113 = r138;
                                                                                                str2 = str2;
                                                                                                str = str;
                                                                                                r6 = r36;
                                                                                                r9 = r35;
                                                                                                r15 = r113;
                                                                                                LogHelper.w(str4, str2 + unknownHostException + str + this.retryTime);
                                                                                                i3 = this.retryTime;
                                                                                                this.retryTime = i3 + 1;
                                                                                                if (i3 > 30) {
                                                                                                    unknownHostException.printStackTrace();
                                                                                                    doDownFail();
                                                                                                    throw new ConnectException(unknownHostException);
                                                                                                }
                                                                                                if (r9 != 0) {
                                                                                                    r9.close();
                                                                                                }
                                                                                                if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                    httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                    httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                }
                                                                                                str2 = str2;
                                                                                                str = str;
                                                                                                str3 = str5;
                                                                                                j = j;
                                                                                                newDownloadUrl = newDownloadUrl;
                                                                                                r65 = r6;
                                                                                                r65 = r15;
                                                                                            } catch (ConnectTimeoutException e88) {
                                                                                                e = e88;
                                                                                                r138 = r138;
                                                                                                r65 = 2;
                                                                                                connectTimeoutException = e;
                                                                                                r34 = r65;
                                                                                                r33 = r24;
                                                                                                r112 = r138;
                                                                                                str2 = str2;
                                                                                                str = str;
                                                                                                r6 = r34;
                                                                                                r8 = r33;
                                                                                                r15 = r112;
                                                                                                LogHelper.w(str4, str2 + connectTimeoutException + str + this.retryTime);
                                                                                                i2 = this.retryTime;
                                                                                                this.retryTime = i2 + 1;
                                                                                                if (i2 > 30) {
                                                                                                    connectTimeoutException.printStackTrace();
                                                                                                    doDownFail();
                                                                                                    throw new ConnectException(connectTimeoutException);
                                                                                                }
                                                                                                if (r8 != 0) {
                                                                                                    r8.close();
                                                                                                }
                                                                                                if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                    httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                    httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                }
                                                                                                str2 = str2;
                                                                                                str = str;
                                                                                                str3 = str5;
                                                                                                j = j;
                                                                                                newDownloadUrl = newDownloadUrl;
                                                                                                r65 = r6;
                                                                                                r65 = r15;
                                                                                            } catch (Exception e89) {
                                                                                                e = e89;
                                                                                                r65 = r138;
                                                                                                r65 = 2;
                                                                                                exc = e;
                                                                                                r6 = r65;
                                                                                                r13 = r24;
                                                                                                r15 = r65;
                                                                                                StringBuilder sb15 = new StringBuilder();
                                                                                                str2 = str2;
                                                                                                sb15.append(str2);
                                                                                                sb15.append(exc);
                                                                                                str = str;
                                                                                                sb15.append(str);
                                                                                                sb15.append(this.retryTime);
                                                                                                LogHelper.w(str4, sb15.toString());
                                                                                                i = this.retryTime;
                                                                                                this.retryTime = i + 1;
                                                                                                if (i > 30) {
                                                                                                    exc.printStackTrace();
                                                                                                    doDownFail();
                                                                                                    throw new UpgradeException(exc);
                                                                                                }
                                                                                                if (r13 != 0) {
                                                                                                    r13.close();
                                                                                                }
                                                                                                if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                                    httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                                    httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                                }
                                                                                                str2 = str2;
                                                                                                str = str;
                                                                                                str3 = str5;
                                                                                                j = j;
                                                                                                newDownloadUrl = newDownloadUrl;
                                                                                                r65 = r6;
                                                                                                r65 = r15;
                                                                                            }
                                                                                        }
                                                                                    }
                                                                                    throw new DownloadFileSizeException(this.downSize, this.fileSize);
                                                                                } catch (SocketException e90) {
                                                                                    e = e90;
                                                                                    r65 = 2;
                                                                                    j = 0;
                                                                                    socketException = e;
                                                                                    r40 = r65;
                                                                                    r39 = r24;
                                                                                    r115 = r138;
                                                                                    str2 = str2;
                                                                                    str = str;
                                                                                    r6 = r40;
                                                                                    r11 = r39;
                                                                                    r15 = r115;
                                                                                    LogHelper.w(str4, str2 + socketException + str + this.retryTime);
                                                                                    i5 = this.retryTime;
                                                                                    this.retryTime = i5 + 1;
                                                                                    if (i5 > 30) {
                                                                                        socketException.printStackTrace();
                                                                                        doDownFail();
                                                                                        throw new ConnectException(socketException);
                                                                                    }
                                                                                    if (r11 != 0) {
                                                                                        r11.close();
                                                                                    }
                                                                                    if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                        httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                        httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                    }
                                                                                    str2 = str2;
                                                                                    str = str;
                                                                                    str3 = str5;
                                                                                    j = j;
                                                                                    newDownloadUrl = newDownloadUrl;
                                                                                    r65 = r6;
                                                                                    r65 = r15;
                                                                                } catch (SocketTimeoutException e91) {
                                                                                    e = e91;
                                                                                    r65 = 2;
                                                                                    j = 0;
                                                                                    socketTimeoutException = e;
                                                                                    r38 = r65;
                                                                                    r37 = r24;
                                                                                    r114 = r138;
                                                                                    str2 = str2;
                                                                                    str = str;
                                                                                    r6 = r38;
                                                                                    r10 = r37;
                                                                                    r15 = r114;
                                                                                    LogHelper.w(str4, str2 + socketTimeoutException + str + this.retryTime);
                                                                                    i4 = this.retryTime;
                                                                                    this.retryTime = i4 + 1;
                                                                                    if (i4 > 30) {
                                                                                        socketTimeoutException.printStackTrace();
                                                                                        doDownFail();
                                                                                        throw new ConnectException(socketTimeoutException);
                                                                                    }
                                                                                    if (r10 != 0) {
                                                                                        r10.close();
                                                                                    }
                                                                                    if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                        httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                        httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                    }
                                                                                    str2 = str2;
                                                                                    str = str;
                                                                                    str3 = str5;
                                                                                    j = j;
                                                                                    newDownloadUrl = newDownloadUrl;
                                                                                    r65 = r6;
                                                                                    r65 = r15;
                                                                                } catch (UnknownHostException e92) {
                                                                                    e = e92;
                                                                                    r65 = 2;
                                                                                    j = 0;
                                                                                    unknownHostException = e;
                                                                                    r36 = r65;
                                                                                    r35 = r24;
                                                                                    r113 = r138;
                                                                                    str2 = str2;
                                                                                    str = str;
                                                                                    r6 = r36;
                                                                                    r9 = r35;
                                                                                    r15 = r113;
                                                                                    LogHelper.w(str4, str2 + unknownHostException + str + this.retryTime);
                                                                                    i3 = this.retryTime;
                                                                                    this.retryTime = i3 + 1;
                                                                                    if (i3 > 30) {
                                                                                        unknownHostException.printStackTrace();
                                                                                        doDownFail();
                                                                                        throw new ConnectException(unknownHostException);
                                                                                    }
                                                                                    if (r9 != 0) {
                                                                                        r9.close();
                                                                                    }
                                                                                    if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                        httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                        httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                    }
                                                                                    str2 = str2;
                                                                                    str = str;
                                                                                    str3 = str5;
                                                                                    j = j;
                                                                                    newDownloadUrl = newDownloadUrl;
                                                                                    r65 = r6;
                                                                                    r65 = r15;
                                                                                } catch (ConnectTimeoutException e93) {
                                                                                    e = e93;
                                                                                    r65 = 2;
                                                                                    j = 0;
                                                                                    connectTimeoutException = e;
                                                                                    r34 = r65;
                                                                                    r33 = r24;
                                                                                    r112 = r138;
                                                                                    str2 = str2;
                                                                                    str = str;
                                                                                    r6 = r34;
                                                                                    r8 = r33;
                                                                                    r15 = r112;
                                                                                    LogHelper.w(str4, str2 + connectTimeoutException + str + this.retryTime);
                                                                                    i2 = this.retryTime;
                                                                                    this.retryTime = i2 + 1;
                                                                                    if (i2 > 30) {
                                                                                        connectTimeoutException.printStackTrace();
                                                                                        doDownFail();
                                                                                        throw new ConnectException(connectTimeoutException);
                                                                                    }
                                                                                    if (r8 != 0) {
                                                                                        r8.close();
                                                                                    }
                                                                                    if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                        httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                        httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                    }
                                                                                    str2 = str2;
                                                                                    str = str;
                                                                                    str3 = str5;
                                                                                    j = j;
                                                                                    newDownloadUrl = newDownloadUrl;
                                                                                    r65 = r6;
                                                                                    r65 = r15;
                                                                                } catch (Exception e94) {
                                                                                    e = e94;
                                                                                    r117 = r138;
                                                                                    r65 = 2;
                                                                                    r24 = r24;
                                                                                    r65 = r117;
                                                                                    j = 0;
                                                                                    exc = e;
                                                                                    r6 = r65;
                                                                                    r13 = r24;
                                                                                    r15 = r65;
                                                                                    StringBuilder sb16 = new StringBuilder();
                                                                                    str2 = str2;
                                                                                    sb16.append(str2);
                                                                                    sb16.append(exc);
                                                                                    str = str;
                                                                                    sb16.append(str);
                                                                                    sb16.append(this.retryTime);
                                                                                    LogHelper.w(str4, sb16.toString());
                                                                                    i = this.retryTime;
                                                                                    this.retryTime = i + 1;
                                                                                    if (i > 30) {
                                                                                        exc.printStackTrace();
                                                                                        doDownFail();
                                                                                        throw new UpgradeException(exc);
                                                                                    }
                                                                                    if (r13 != 0) {
                                                                                        r13.close();
                                                                                    }
                                                                                    if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                        httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                        httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                    }
                                                                                    str2 = str2;
                                                                                    str = str;
                                                                                    str3 = str5;
                                                                                    j = j;
                                                                                    newDownloadUrl = newDownloadUrl;
                                                                                    r65 = r6;
                                                                                    r65 = r15;
                                                                                }
                                                                            } catch (SocketException e95) {
                                                                                e = e95;
                                                                            } catch (SocketTimeoutException e96) {
                                                                                e = e96;
                                                                            } catch (UnknownHostException e97) {
                                                                                e = e97;
                                                                            } catch (ConnectTimeoutException e98) {
                                                                                e = e98;
                                                                            } catch (Exception e99) {
                                                                                e = e99;
                                                                                r116 = r138;
                                                                                r117 = r116;
                                                                                r65 = 2;
                                                                                r24 = r24;
                                                                                r65 = r117;
                                                                                j = 0;
                                                                                exc = e;
                                                                                r6 = r65;
                                                                                r13 = r24;
                                                                                r15 = r65;
                                                                                StringBuilder sb17 = new StringBuilder();
                                                                                str2 = str2;
                                                                                sb17.append(str2);
                                                                                sb17.append(exc);
                                                                                str = str;
                                                                                sb17.append(str);
                                                                                sb17.append(this.retryTime);
                                                                                LogHelper.w(str4, sb17.toString());
                                                                                i = this.retryTime;
                                                                                this.retryTime = i + 1;
                                                                                if (i > 30) {
                                                                                    exc.printStackTrace();
                                                                                    doDownFail();
                                                                                    throw new UpgradeException(exc);
                                                                                }
                                                                                if (r13 != 0) {
                                                                                    r13.close();
                                                                                }
                                                                                if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                    httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                    httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                                }
                                                                                str2 = str2;
                                                                                str = str;
                                                                                str3 = str5;
                                                                                j = j;
                                                                                newDownloadUrl = newDownloadUrl;
                                                                                r65 = r6;
                                                                                r65 = r15;
                                                                            }
                                                                        } catch (SocketException e100) {
                                                                            e = e100;
                                                                            str = str;
                                                                            str2 = str2;
                                                                            newDownloadUrl = newDownloadUrl;
                                                                            r62 = r65;
                                                                            r121 = r62;
                                                                            r22 = 2;
                                                                            j = 0;
                                                                            r23 = r24;
                                                                            r111 = r121;
                                                                            socketException = e;
                                                                            r6 = r22;
                                                                            r11 = r23;
                                                                            r15 = r111;
                                                                            LogHelper.w(str4, str2 + socketException + str + this.retryTime);
                                                                            i5 = this.retryTime;
                                                                            this.retryTime = i5 + 1;
                                                                            if (i5 > 30) {
                                                                                socketException.printStackTrace();
                                                                                doDownFail();
                                                                                throw new ConnectException(socketException);
                                                                            }
                                                                            if (r11 != 0) {
                                                                                r11.close();
                                                                            }
                                                                            if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                            }
                                                                            str2 = str2;
                                                                            str = str;
                                                                            str3 = str5;
                                                                            j = j;
                                                                            newDownloadUrl = newDownloadUrl;
                                                                            r65 = r6;
                                                                            r65 = r15;
                                                                        } catch (SocketTimeoutException e101) {
                                                                            e = e101;
                                                                            str = str;
                                                                            str2 = str2;
                                                                            newDownloadUrl = newDownloadUrl;
                                                                            r61 = r65;
                                                                            r120 = r61;
                                                                            r20 = 2;
                                                                            j = 0;
                                                                            r21 = r24;
                                                                            r110 = r120;
                                                                            socketTimeoutException = e;
                                                                            r6 = r20;
                                                                            r10 = r21;
                                                                            r15 = r110;
                                                                            LogHelper.w(str4, str2 + socketTimeoutException + str + this.retryTime);
                                                                            i4 = this.retryTime;
                                                                            this.retryTime = i4 + 1;
                                                                            if (i4 > 30) {
                                                                                socketTimeoutException.printStackTrace();
                                                                                doDownFail();
                                                                                throw new ConnectException(socketTimeoutException);
                                                                            }
                                                                            if (r10 != 0) {
                                                                                r10.close();
                                                                            }
                                                                            if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                            }
                                                                            str2 = str2;
                                                                            str = str;
                                                                            str3 = str5;
                                                                            j = j;
                                                                            newDownloadUrl = newDownloadUrl;
                                                                            r65 = r6;
                                                                            r65 = r15;
                                                                        } catch (UnknownHostException e102) {
                                                                            e = e102;
                                                                            str = str;
                                                                            str2 = str2;
                                                                            newDownloadUrl = newDownloadUrl;
                                                                            r60 = r65;
                                                                            r119 = r60;
                                                                            r18 = 2;
                                                                            j = 0;
                                                                            r19 = r24;
                                                                            r17 = r119;
                                                                            unknownHostException = e;
                                                                            r6 = r18;
                                                                            r9 = r19;
                                                                            r15 = r17;
                                                                            LogHelper.w(str4, str2 + unknownHostException + str + this.retryTime);
                                                                            i3 = this.retryTime;
                                                                            this.retryTime = i3 + 1;
                                                                            if (i3 > 30) {
                                                                                unknownHostException.printStackTrace();
                                                                                doDownFail();
                                                                                throw new ConnectException(unknownHostException);
                                                                            }
                                                                            if (r9 != 0) {
                                                                                r9.close();
                                                                            }
                                                                            if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                            }
                                                                            str2 = str2;
                                                                            str = str;
                                                                            str3 = str5;
                                                                            j = j;
                                                                            newDownloadUrl = newDownloadUrl;
                                                                            r65 = r6;
                                                                            r65 = r15;
                                                                        } catch (ConnectTimeoutException e103) {
                                                                            e = e103;
                                                                            str = str;
                                                                            str2 = str2;
                                                                            newDownloadUrl = newDownloadUrl;
                                                                            r59 = r65;
                                                                            r118 = r59;
                                                                            r7 = 2;
                                                                            j = 0;
                                                                            r14 = r24;
                                                                            r16 = r118;
                                                                            connectTimeoutException = e;
                                                                            r6 = r7;
                                                                            r8 = r14;
                                                                            r15 = r16;
                                                                            LogHelper.w(str4, str2 + connectTimeoutException + str + this.retryTime);
                                                                            i2 = this.retryTime;
                                                                            this.retryTime = i2 + 1;
                                                                            if (i2 > 30) {
                                                                                connectTimeoutException.printStackTrace();
                                                                                doDownFail();
                                                                                throw new ConnectException(connectTimeoutException);
                                                                            }
                                                                            if (r8 != 0) {
                                                                                r8.close();
                                                                            }
                                                                            if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                                httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                                httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                            }
                                                                            str2 = str2;
                                                                            str = str;
                                                                            str3 = str5;
                                                                            j = j;
                                                                            newDownloadUrl = newDownloadUrl;
                                                                            r65 = r6;
                                                                            r65 = r15;
                                                                        }
                                                                        j = 0;
                                                                        r32 = r44;
                                                                        r31 = r53;
                                                                        str = str;
                                                                        str2 = str2;
                                                                        r22 = r32;
                                                                        r23 = r31;
                                                                        r111 = r65;
                                                                        socketException = e;
                                                                        r6 = r22;
                                                                        r11 = r23;
                                                                        r15 = r111;
                                                                        LogHelper.w(str4, str2 + socketException + str + this.retryTime);
                                                                        i5 = this.retryTime;
                                                                        this.retryTime = i5 + 1;
                                                                        if (i5 > 30) {
                                                                            socketException.printStackTrace();
                                                                            doDownFail();
                                                                            throw new ConnectException(socketException);
                                                                        }
                                                                        if (r11 != 0) {
                                                                            r11.close();
                                                                        }
                                                                        if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                            httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                            httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                        }
                                                                    }
                                                                } catch (SocketException e104) {
                                                                    e = e104;
                                                                    r44 = r65;
                                                                    str5 = str3;
                                                                    r53 = r24;
                                                                } catch (SocketTimeoutException e105) {
                                                                    e = e105;
                                                                    r43 = r65;
                                                                    str5 = str3;
                                                                    r52 = r24;
                                                                    j = 0;
                                                                    r30 = r43;
                                                                    r29 = r52;
                                                                    str = str;
                                                                    str2 = str2;
                                                                    r20 = r30;
                                                                    r21 = r29;
                                                                    r110 = r65;
                                                                    socketTimeoutException = e;
                                                                    r6 = r20;
                                                                    r10 = r21;
                                                                    r15 = r110;
                                                                    LogHelper.w(str4, str2 + socketTimeoutException + str + this.retryTime);
                                                                    i4 = this.retryTime;
                                                                    this.retryTime = i4 + 1;
                                                                    if (i4 > 30) {
                                                                        socketTimeoutException.printStackTrace();
                                                                        doDownFail();
                                                                        throw new ConnectException(socketTimeoutException);
                                                                    }
                                                                    if (r10 != 0) {
                                                                        r10.close();
                                                                    }
                                                                    if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                        httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                        httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                    }
                                                                    str2 = str2;
                                                                    str = str;
                                                                    str3 = str5;
                                                                    j = j;
                                                                    newDownloadUrl = newDownloadUrl;
                                                                    r65 = r6;
                                                                    r65 = r15;
                                                                } catch (UnknownHostException e106) {
                                                                    e = e106;
                                                                    r42 = r65;
                                                                    str5 = str3;
                                                                    r51 = r24;
                                                                    j = 0;
                                                                    r28 = r42;
                                                                    r27 = r51;
                                                                    str = str;
                                                                    str2 = str2;
                                                                    r18 = r28;
                                                                    r19 = r27;
                                                                    r17 = r65;
                                                                    unknownHostException = e;
                                                                    r6 = r18;
                                                                    r9 = r19;
                                                                    r15 = r17;
                                                                    LogHelper.w(str4, str2 + unknownHostException + str + this.retryTime);
                                                                    i3 = this.retryTime;
                                                                    this.retryTime = i3 + 1;
                                                                    if (i3 > 30) {
                                                                        unknownHostException.printStackTrace();
                                                                        doDownFail();
                                                                        throw new ConnectException(unknownHostException);
                                                                    }
                                                                    if (r9 != 0) {
                                                                        r9.close();
                                                                    }
                                                                    if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                        httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                        httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                    }
                                                                    str2 = str2;
                                                                    str = str;
                                                                    str3 = str5;
                                                                    j = j;
                                                                    newDownloadUrl = newDownloadUrl;
                                                                    r65 = r6;
                                                                    r65 = r15;
                                                                } catch (ConnectTimeoutException e107) {
                                                                    e = e107;
                                                                    r41 = r65;
                                                                    str5 = str3;
                                                                    r50 = r24;
                                                                    j = 0;
                                                                    r26 = r41;
                                                                    r25 = r50;
                                                                    str = str;
                                                                    str2 = str2;
                                                                    r7 = r26;
                                                                    r14 = r25;
                                                                    r16 = r65;
                                                                    connectTimeoutException = e;
                                                                    r6 = r7;
                                                                    r8 = r14;
                                                                    r15 = r16;
                                                                    LogHelper.w(str4, str2 + connectTimeoutException + str + this.retryTime);
                                                                    i2 = this.retryTime;
                                                                    this.retryTime = i2 + 1;
                                                                    if (i2 > 30) {
                                                                        connectTimeoutException.printStackTrace();
                                                                        doDownFail();
                                                                        throw new ConnectException(connectTimeoutException);
                                                                    }
                                                                    if (r8 != 0) {
                                                                        r8.close();
                                                                    }
                                                                    if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                        httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                        httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                    }
                                                                    str2 = str2;
                                                                    str = str;
                                                                    str3 = str5;
                                                                    j = j;
                                                                    newDownloadUrl = newDownloadUrl;
                                                                    r65 = r6;
                                                                    r65 = r15;
                                                                }
                                                            } catch (Throwable th2) {
                                                                th = th2;
                                                                th = th;
                                                                r12 = r24;
                                                                if (r12 != 0) {
                                                                    try {
                                                                        r12.close();
                                                                    } catch (Exception e108) {
                                                                        LogHelper.w(str4, "download destroy failed : " + e108);
                                                                        e108.printStackTrace();
                                                                        throw th;
                                                                    }
                                                                }
                                                                if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                    throw th;
                                                                }
                                                                httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                throw th;
                                                            }
                                                        } catch (CheckMd5Exception e109) {
                                                            e = e109;
                                                            throw e;
                                                        }
                                                    } catch (Exception e110) {
                                                        e = e110;
                                                        r45 = r65;
                                                        str5 = str3;
                                                        r54 = r24;
                                                        r65 = r45;
                                                        r24 = r54;
                                                        r65 = r65;
                                                        j = 0;
                                                        exc = e;
                                                        r6 = r65;
                                                        r13 = r24;
                                                        r15 = r65;
                                                        StringBuilder sb18 = new StringBuilder();
                                                        str2 = str2;
                                                        sb18.append(str2);
                                                        sb18.append(exc);
                                                        str = str;
                                                        sb18.append(str);
                                                        sb18.append(this.retryTime);
                                                        LogHelper.w(str4, sb18.toString());
                                                        i = this.retryTime;
                                                        this.retryTime = i + 1;
                                                        if (i > 30) {
                                                            exc.printStackTrace();
                                                            doDownFail();
                                                            throw new UpgradeException(exc);
                                                        }
                                                        if (r13 != 0) {
                                                            r13.close();
                                                        }
                                                        if (httpURLConnectionCreateUrlConnecttion != null) {
                                                            httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                            httpURLConnectionCreateUrlConnecttion.disconnect();
                                                        }
                                                        str2 = str2;
                                                        str = str;
                                                        str3 = str5;
                                                        j = j;
                                                        newDownloadUrl = newDownloadUrl;
                                                        r65 = r6;
                                                        r65 = r15;
                                                    }
                                                } catch (CheckMd5Exception e111) {
                                                    throw e111;
                                                } catch (Throwable th3) {
                                                    th = th3;
                                                    r12 = randomAccessFile6;
                                                    if (r12 != 0) {
                                                        r12.close();
                                                    }
                                                    if (httpURLConnectionCreateUrlConnecttion != null) {
                                                        throw th;
                                                    }
                                                    httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                    httpURLConnectionCreateUrlConnecttion.disconnect();
                                                    throw th;
                                                }
                                                str2 = str2;
                                                str = str;
                                                str3 = str5;
                                                j = j;
                                                newDownloadUrl = newDownloadUrl;
                                                r65 = r6;
                                                r65 = r15;
                                            } else {
                                                randomAccessFile5 = randomAccessFile6;
                                                r24 = randomAccessFile5;
                                                if (this.downSize > j) {
                                                    StringBuilder sb19 = new StringBuilder();
                                                    sb19.append("bytes=");
                                                    sb19.append(this.downSize);
                                                    sb19.append("-");
                                                    httpURLConnectionCreateUrlConnecttion.setRequestProperty("RANGE", sb19.toString());
                                                    httpURLConnectionCreateUrlConnecttion.connect();
                                                    if (httpURLConnectionCreateUrlConnecttion.getResponseCode() != 200) {
                                                        LogHelper.w(str4, "download response code error status : " + this.downloadStatus + "responseCode : " + httpURLConnectionCreateUrlConnecttion.getResponseCode());
                                                        throw new ResponseCodeException(httpURLConnectionCreateUrlConnecttion.getResponseCode());
                                                    }
                                                    this.fileSize = Long.parseLong(PrefUtil.getDownloadFileSize(this.mContext));
                                                    r64 = randomAccessFile5;
                                                } else {
                                                    r64 = r24;
                                                    if (this.downloadStatus == r65) {
                                                        httpURLConnectionCreateUrlConnecttion.setRequestProperty("RANGE", "bytes=0-");
                                                        httpURLConnectionCreateUrlConnecttion.connect();
                                                        if (httpURLConnectionCreateUrlConnecttion.getResponseCode() != 200) {
                                                            if (httpURLConnectionCreateUrlConnecttion.getResponseCode() == 206) {
                                                                LogHelper.w(str4, "download response code error status : " + this.downloadStatus + "responseCode : " + httpURLConnectionCreateUrlConnecttion.getResponseCode());
                                                                throw new ResponseCodeException(httpURLConnectionCreateUrlConnecttion.getResponseCode());
                                                            }
                                                        }
                                                        if (httpURLConnectionCreateUrlConnecttion.getContentLength() != -1) {
                                                            LogHelper.w(str4, "download response length error : " + this.downloadStatus + " length : " + httpURLConnectionCreateUrlConnecttion.getContentLength());
                                                            throw new ContentLengthException(httpURLConnectionCreateUrlConnecttion.getContentLength());
                                                        }
                                                        r64 = r24;
                                                        if (httpURLConnectionCreateUrlConnecttion.getContentLength() > 0) {
                                                            this.fileSize = httpURLConnectionCreateUrlConnecttion.getContentLength();
                                                            Context context2 = this.mContext;
                                                            StringBuilder sb20 = new StringBuilder();
                                                            str5 = str3;
                                                            sb20.append(str5);
                                                            sb20.append(this.fileSize);
                                                            PrefUtil.setDownloadFileSize(context2, sb20.toString());
                                                            r24 = r24;
                                                        }
                                                        if (this.fileSize != this.downSize) {
                                                            r24.seek(this.downSize);
                                                            inputStream = httpURLConnectionCreateUrlConnecttion.getInputStream();
                                                            bArr = new byte[16384];
                                                            if (this.bStop) {
                                                                this.downloadStatus = 0;
                                                                PrefUtil.setDownloadStatus(this.mContext, str5 + this.downloadStatus);
                                                                newDownloadUrl = newDownloadUrl;
                                                                i6 = 0;
                                                                long j7 = 0;
                                                                int i11 = 0;
                                                                r65 = r65;
                                                                while (this.mContext != null) {
                                                                    i6 = inputStream.read(bArr);
                                                                    if (i6 != -1) {
                                                                        str = str;
                                                                        str2 = str2;
                                                                        r138 = r65;
                                                                    } else {
                                                                        str = str;
                                                                        str2 = str2;
                                                                        r138 = r65;
                                                                    }
                                                                    str2 = str2;
                                                                    r65 = r138;
                                                                    str = str;
                                                                }
                                                                str = str;
                                                                str2 = str2;
                                                                r138 = r65;
                                                                this.downloadStatus = 1;
                                                            } else {
                                                                str = str;
                                                                str2 = str2;
                                                                newDownloadUrl = newDownloadUrl;
                                                                r138 = r65;
                                                            }
                                                            if (inputStream != null) {
                                                                inputStream.close();
                                                            }
                                                            Long[] lArr4 = new Long[1];
                                                            lArr4[0] = Long.valueOf(this.downSize);
                                                            publishProgress(lArr4);
                                                            setDownLoadData();
                                                            if (this.downloadStatus == 1) {
                                                                if (this.bStop) {
                                                                    LogHelper.w(str4, "pause download and return !");
                                                                    r24.close();
                                                                    if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                        httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                        httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                        return;
                                                                    }
                                                                    return;
                                                                }
                                                            }
                                                            if (this.downSize == this.fileSize) {
                                                                j = 0;
                                                                if (this.fileSize > 0) {
                                                                    PrefUtil.setDownloadSize(this.mContext, str5 + this.downSize);
                                                                    LogHelper.w(str4, "download size reach expected size : " + this.downSize);
                                                                    if (Util.isDownloadPatchFile(this.mContext)) {
                                                                        this.downloadStatus = 2;
                                                                        PrefUtil.setDownloadStatus(this.mContext, str5 + this.downloadStatus);
                                                                        r24.close();
                                                                        if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                            httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                            httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                            return;
                                                                        }
                                                                        return;
                                                                    }
                                                                    this.downloadStatus = 4;
                                                                    PrefUtil.setDownloadStatus(this.mContext, str5 + this.downloadStatus);
                                                                    md5 = Util.getMD5((File) r138);
                                                                    String patchFileMD8 = PrefUtil.getPatchFileMD5(this.mContext);
                                                                    if (md5 == null) {
                                                                    }
                                                                    LogHelper.w(str4, "download patch md5 is " + md5 + " but expected : " + patchFileMD8);
                                                                    throw new CheckMd5Exception(CheckMd5Exception.FILE_PATCH, md5, patchFileMD8);
                                                                }
                                                            }
                                                            throw new DownloadFileSizeException(this.downSize, this.fileSize);
                                                        }
                                                        if (this.fileSize > 0) {
                                                            r65 = 2;
                                                            r65 = 2;
                                                            r65 = 2;
                                                            r65 = 2;
                                                            r65 = 2;
                                                            this.downloadStatus = 2;
                                                            LogHelper.w(str4, "download file reach expected : " + this.fileSize + " ,complete download");
                                                            r24.close();
                                                            if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                return;
                                                            }
                                                            return;
                                                        }
                                                        r24.seek(this.downSize);
                                                        inputStream = httpURLConnectionCreateUrlConnecttion.getInputStream();
                                                        bArr = new byte[16384];
                                                        if (this.bStop) {
                                                            this.downloadStatus = 0;
                                                            PrefUtil.setDownloadStatus(this.mContext, str5 + this.downloadStatus);
                                                            newDownloadUrl = newDownloadUrl;
                                                            i6 = 0;
                                                            long j8 = 0;
                                                            int i12 = 0;
                                                            r65 = r65;
                                                            while (this.mContext != null) {
                                                                i6 = inputStream.read(bArr);
                                                                if (i6 != -1) {
                                                                    str = str;
                                                                    str2 = str2;
                                                                    r138 = r65;
                                                                } else {
                                                                    str = str;
                                                                    str2 = str2;
                                                                    r138 = r65;
                                                                }
                                                                str2 = str2;
                                                                r65 = r138;
                                                                str = str;
                                                            }
                                                            str = str;
                                                            str2 = str2;
                                                            r138 = r65;
                                                            this.downloadStatus = 1;
                                                        } else {
                                                            str = str;
                                                            str2 = str2;
                                                            newDownloadUrl = newDownloadUrl;
                                                            r138 = r65;
                                                        }
                                                        if (inputStream != null) {
                                                            inputStream.close();
                                                        }
                                                        Long[] lArr5 = new Long[1];
                                                        lArr5[0] = Long.valueOf(this.downSize);
                                                        publishProgress(lArr5);
                                                        setDownLoadData();
                                                        if (this.downloadStatus == 1) {
                                                            if (this.bStop) {
                                                                LogHelper.w(str4, "pause download and return !");
                                                                r24.close();
                                                                if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                    httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                    httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                    return;
                                                                }
                                                                return;
                                                            }
                                                        }
                                                        if (this.downSize == this.fileSize) {
                                                            j = 0;
                                                            if (this.fileSize > 0) {
                                                                PrefUtil.setDownloadSize(this.mContext, str5 + this.downSize);
                                                                LogHelper.w(str4, "download size reach expected size : " + this.downSize);
                                                                if (Util.isDownloadPatchFile(this.mContext)) {
                                                                    this.downloadStatus = 2;
                                                                    PrefUtil.setDownloadStatus(this.mContext, str5 + this.downloadStatus);
                                                                    r24.close();
                                                                    if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                        httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                        httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                        return;
                                                                    }
                                                                    return;
                                                                }
                                                                this.downloadStatus = 4;
                                                                PrefUtil.setDownloadStatus(this.mContext, str5 + this.downloadStatus);
                                                                md5 = Util.getMD5((File) r138);
                                                                String patchFileMD9 = PrefUtil.getPatchFileMD5(this.mContext);
                                                                if (md5 == null) {
                                                                }
                                                                LogHelper.w(str4, "download patch md5 is " + md5 + " but expected : " + patchFileMD9);
                                                                throw new CheckMd5Exception(CheckMd5Exception.FILE_PATCH, md5, patchFileMD9);
                                                            }
                                                        }
                                                        throw new DownloadFileSizeException(this.downSize, this.fileSize);
                                                        j = 0;
                                                        r32 = r44;
                                                        r31 = r53;
                                                        str = str;
                                                        str2 = str2;
                                                        r22 = r32;
                                                        r23 = r31;
                                                        r111 = r65;
                                                        socketException = e;
                                                        r6 = r22;
                                                        r11 = r23;
                                                        r15 = r111;
                                                        LogHelper.w(str4, str2 + socketException + str + this.retryTime);
                                                        i5 = this.retryTime;
                                                        this.retryTime = i5 + 1;
                                                        if (i5 > 30) {
                                                            socketException.printStackTrace();
                                                            doDownFail();
                                                            throw new ConnectException(socketException);
                                                        }
                                                        if (r11 != 0) {
                                                            r11.close();
                                                        }
                                                        if (httpURLConnectionCreateUrlConnecttion != null) {
                                                            httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                            httpURLConnectionCreateUrlConnecttion.disconnect();
                                                        }
                                                    }
                                                    str2 = str2;
                                                    str = str;
                                                    str3 = str5;
                                                    j = j;
                                                    newDownloadUrl = newDownloadUrl;
                                                    r65 = r6;
                                                    r65 = r15;
                                                }
                                            }
                                            if (this.fileSize != this.downSize) {
                                                r24.seek(this.downSize);
                                                inputStream = httpURLConnectionCreateUrlConnecttion.getInputStream();
                                                bArr = new byte[16384];
                                                if (this.bStop) {
                                                    this.downloadStatus = 0;
                                                    PrefUtil.setDownloadStatus(this.mContext, str5 + this.downloadStatus);
                                                    newDownloadUrl = newDownloadUrl;
                                                    i6 = 0;
                                                    long j9 = 0;
                                                    int i13 = 0;
                                                    r65 = r65;
                                                    while (this.mContext != null) {
                                                        i6 = inputStream.read(bArr);
                                                        if (i6 != -1) {
                                                            str = str;
                                                            str2 = str2;
                                                            r138 = r65;
                                                        } else {
                                                            str = str;
                                                            str2 = str2;
                                                            r138 = r65;
                                                        }
                                                        str2 = str2;
                                                        r65 = r138;
                                                        str = str;
                                                    }
                                                    str = str;
                                                    str2 = str2;
                                                    r138 = r65;
                                                    this.downloadStatus = 1;
                                                } else {
                                                    str = str;
                                                    str2 = str2;
                                                    newDownloadUrl = newDownloadUrl;
                                                    r138 = r65;
                                                }
                                                if (inputStream != null) {
                                                    inputStream.close();
                                                }
                                                Long[] lArr6 = new Long[1];
                                                lArr6[0] = Long.valueOf(this.downSize);
                                                publishProgress(lArr6);
                                                setDownLoadData();
                                                if (this.downloadStatus == 1) {
                                                    if (this.bStop) {
                                                        LogHelper.w(str4, "pause download and return !");
                                                        r24.close();
                                                        if (httpURLConnectionCreateUrlConnecttion != null) {
                                                            httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                            httpURLConnectionCreateUrlConnecttion.disconnect();
                                                            return;
                                                        }
                                                        return;
                                                    }
                                                }
                                                if (this.downSize == this.fileSize) {
                                                    j = 0;
                                                    if (this.fileSize > 0) {
                                                        PrefUtil.setDownloadSize(this.mContext, str5 + this.downSize);
                                                        LogHelper.w(str4, "download size reach expected size : " + this.downSize);
                                                        if (Util.isDownloadPatchFile(this.mContext)) {
                                                            this.downloadStatus = 2;
                                                            PrefUtil.setDownloadStatus(this.mContext, str5 + this.downloadStatus);
                                                            r24.close();
                                                            if (httpURLConnectionCreateUrlConnecttion != null) {
                                                                httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                                httpURLConnectionCreateUrlConnecttion.disconnect();
                                                                return;
                                                            }
                                                            return;
                                                        }
                                                        this.downloadStatus = 4;
                                                        PrefUtil.setDownloadStatus(this.mContext, str5 + this.downloadStatus);
                                                        md5 = Util.getMD5((File) r138);
                                                        String patchFileMD10 = PrefUtil.getPatchFileMD5(this.mContext);
                                                        if (md5 == null) {
                                                        }
                                                        LogHelper.w(str4, "download patch md5 is " + md5 + " but expected : " + patchFileMD10);
                                                        throw new CheckMd5Exception(CheckMd5Exception.FILE_PATCH, md5, patchFileMD10);
                                                    }
                                                }
                                                throw new DownloadFileSizeException(this.downSize, this.fileSize);
                                            }
                                            if (this.fileSize > 0) {
                                                r65 = 2;
                                                r65 = 2;
                                                r65 = 2;
                                                r65 = 2;
                                                r65 = 2;
                                                this.downloadStatus = 2;
                                                LogHelper.w(str4, "download file reach expected : " + this.fileSize + " ,complete download");
                                                r24.close();
                                                if (httpURLConnectionCreateUrlConnecttion != null) {
                                                    httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                    httpURLConnectionCreateUrlConnecttion.disconnect();
                                                    return;
                                                }
                                                return;
                                            }
                                            r24.seek(this.downSize);
                                            inputStream = httpURLConnectionCreateUrlConnecttion.getInputStream();
                                            bArr = new byte[16384];
                                            if (this.bStop) {
                                                this.downloadStatus = 0;
                                                PrefUtil.setDownloadStatus(this.mContext, str5 + this.downloadStatus);
                                                newDownloadUrl = newDownloadUrl;
                                                i6 = 0;
                                                long j10 = 0;
                                                int i14 = 0;
                                                r65 = r65;
                                                while (this.mContext != null) {
                                                    i6 = inputStream.read(bArr);
                                                    if (i6 != -1) {
                                                        str = str;
                                                        str2 = str2;
                                                        r138 = r65;
                                                    } else {
                                                        str = str;
                                                        str2 = str2;
                                                        r138 = r65;
                                                    }
                                                    str2 = str2;
                                                    r65 = r138;
                                                    str = str;
                                                }
                                                str = str;
                                                str2 = str2;
                                                r138 = r65;
                                                this.downloadStatus = 1;
                                            } else {
                                                str = str;
                                                str2 = str2;
                                                newDownloadUrl = newDownloadUrl;
                                                r138 = r65;
                                            }
                                            if (inputStream != null) {
                                                inputStream.close();
                                            }
                                            Long[] lArr7 = new Long[1];
                                            lArr7[0] = Long.valueOf(this.downSize);
                                            publishProgress(lArr7);
                                            setDownLoadData();
                                            if (this.downloadStatus == 1) {
                                                if (this.bStop) {
                                                    LogHelper.w(str4, "pause download and return !");
                                                    r24.close();
                                                    if (httpURLConnectionCreateUrlConnecttion != null) {
                                                        httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                        httpURLConnectionCreateUrlConnecttion.disconnect();
                                                        return;
                                                    }
                                                    return;
                                                }
                                            }
                                            if (this.downSize == this.fileSize) {
                                                j = 0;
                                                if (this.fileSize > 0) {
                                                    PrefUtil.setDownloadSize(this.mContext, str5 + this.downSize);
                                                    LogHelper.w(str4, "download size reach expected size : " + this.downSize);
                                                    if (Util.isDownloadPatchFile(this.mContext)) {
                                                        this.downloadStatus = 2;
                                                        PrefUtil.setDownloadStatus(this.mContext, str5 + this.downloadStatus);
                                                        r24.close();
                                                        if (httpURLConnectionCreateUrlConnecttion != null) {
                                                            httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                            httpURLConnectionCreateUrlConnecttion.disconnect();
                                                            return;
                                                        }
                                                        return;
                                                    }
                                                    this.downloadStatus = 4;
                                                    PrefUtil.setDownloadStatus(this.mContext, str5 + this.downloadStatus);
                                                    md5 = Util.getMD5((File) r138);
                                                    String patchFileMD11 = PrefUtil.getPatchFileMD5(this.mContext);
                                                    if (md5 == null) {
                                                    }
                                                    LogHelper.w(str4, "download patch md5 is " + md5 + " but expected : " + patchFileMD11);
                                                    throw new CheckMd5Exception(CheckMd5Exception.FILE_PATCH, md5, patchFileMD11);
                                                }
                                            }
                                            throw new DownloadFileSizeException(this.downSize, this.fileSize);
                                        } catch (SocketException e112) {
                                            e = e112;
                                            r44 = 2;
                                            r53 = r24;
                                            j = 0;
                                            r32 = r44;
                                            r31 = r53;
                                            str = str;
                                            str2 = str2;
                                            r22 = r32;
                                            r23 = r31;
                                            r111 = r65;
                                        } catch (SocketTimeoutException e113) {
                                            e = e113;
                                            r43 = 2;
                                            r52 = r24;
                                            j = 0;
                                            r30 = r43;
                                            r29 = r52;
                                            str = str;
                                            str2 = str2;
                                            r20 = r30;
                                            r21 = r29;
                                            r110 = r65;
                                            socketTimeoutException = e;
                                            r6 = r20;
                                            r10 = r21;
                                            r15 = r110;
                                            LogHelper.w(str4, str2 + socketTimeoutException + str + this.retryTime);
                                            i4 = this.retryTime;
                                            this.retryTime = i4 + 1;
                                            if (i4 > 30) {
                                                socketTimeoutException.printStackTrace();
                                                doDownFail();
                                                throw new ConnectException(socketTimeoutException);
                                            }
                                            if (r10 != 0) {
                                                r10.close();
                                            }
                                            if (httpURLConnectionCreateUrlConnecttion != null) {
                                                httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                httpURLConnectionCreateUrlConnecttion.disconnect();
                                            }
                                            str2 = str2;
                                            str = str;
                                            str3 = str5;
                                            j = j;
                                            newDownloadUrl = newDownloadUrl;
                                            r65 = r6;
                                            r65 = r15;
                                        } catch (UnknownHostException e114) {
                                            e = e114;
                                            r42 = 2;
                                            r51 = r24;
                                            j = 0;
                                            r28 = r42;
                                            r27 = r51;
                                            str = str;
                                            str2 = str2;
                                            r18 = r28;
                                            r19 = r27;
                                            r17 = r65;
                                            unknownHostException = e;
                                            r6 = r18;
                                            r9 = r19;
                                            r15 = r17;
                                            LogHelper.w(str4, str2 + unknownHostException + str + this.retryTime);
                                            i3 = this.retryTime;
                                            this.retryTime = i3 + 1;
                                            if (i3 > 30) {
                                                unknownHostException.printStackTrace();
                                                doDownFail();
                                                throw new ConnectException(unknownHostException);
                                            }
                                            if (r9 != 0) {
                                                r9.close();
                                            }
                                            if (httpURLConnectionCreateUrlConnecttion != null) {
                                                httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                httpURLConnectionCreateUrlConnecttion.disconnect();
                                            }
                                            str2 = str2;
                                            str = str;
                                            str3 = str5;
                                            j = j;
                                            newDownloadUrl = newDownloadUrl;
                                            r65 = r6;
                                            r65 = r15;
                                        } catch (ConnectTimeoutException e115) {
                                            e = e115;
                                            r41 = 2;
                                            r50 = r24;
                                            j = 0;
                                            r26 = r41;
                                            r25 = r50;
                                            str = str;
                                            str2 = str2;
                                            r7 = r26;
                                            r14 = r25;
                                            r16 = r65;
                                            connectTimeoutException = e;
                                            r6 = r7;
                                            r8 = r14;
                                            r15 = r16;
                                            LogHelper.w(str4, str2 + connectTimeoutException + str + this.retryTime);
                                            i2 = this.retryTime;
                                            this.retryTime = i2 + 1;
                                            if (i2 > 30) {
                                                connectTimeoutException.printStackTrace();
                                                doDownFail();
                                                throw new ConnectException(connectTimeoutException);
                                            }
                                            if (r8 != 0) {
                                                r8.close();
                                            }
                                            if (httpURLConnectionCreateUrlConnecttion != null) {
                                                httpURLConnectionCreateUrlConnecttion.getInputStream().close();
                                                httpURLConnectionCreateUrlConnecttion.disconnect();
                                            }
                                            str2 = str2;
                                            str = str;
                                            str3 = str5;
                                            j = j;
                                            newDownloadUrl = newDownloadUrl;
                                            r65 = r6;
                                            r65 = r15;
                                        }
                                    } catch (Exception e116) {
                                        e = e116;
                                        str = str;
                                        str2 = str2;
                                        newDownloadUrl = newDownloadUrl;
                                        r116 = r65;
                                    }
                                    str5 = str3;
                                    r24 = r64;
                                } catch (SocketException e117) {
                                    e = e117;
                                } catch (SocketTimeoutException e118) {
                                    e = e118;
                                } catch (UnknownHostException e119) {
                                    e = e119;
                                } catch (ConnectTimeoutException e120) {
                                    e = e120;
                                } catch (Exception e121) {
                                    e = e121;
                                }
                            } catch (SocketException e122) {
                                e = e122;
                                randomAccessFile4 = randomAccessFile6;
                            } catch (SocketTimeoutException e123) {
                                e = e123;
                                randomAccessFile3 = randomAccessFile6;
                            } catch (UnknownHostException e124) {
                                e = e124;
                                randomAccessFile2 = randomAccessFile6;
                            } catch (ConnectTimeoutException e125) {
                                e = e125;
                                randomAccessFile = randomAccessFile6;
                            } catch (Exception e126) {
                                e = e126;
                                r24 = randomAccessFile6;
                            }
                        } catch (CheckMd5Exception e127) {
                            e = e127;
                        } catch (Throwable th4) {
                            th = th4;
                            r24 = randomAccessFile6;
                        }
                    } catch (SocketException e128) {
                        e = e128;
                        newDownloadUrl = newDownloadUrl;
                        r111 = r65;
                        r22 = r65;
                        j = j;
                        str5 = str3;
                        str = str;
                        str2 = str2;
                        r23 = 0;
                    } catch (SocketTimeoutException e129) {
                        e = e129;
                        newDownloadUrl = newDownloadUrl;
                        r110 = r65;
                        r20 = r65;
                        j = j;
                        str5 = str3;
                        str = str;
                        str2 = str2;
                        r21 = 0;
                    } catch (UnknownHostException e130) {
                        e = e130;
                        newDownloadUrl = newDownloadUrl;
                        r17 = r65;
                        r18 = r65;
                        j = j;
                        str5 = str3;
                        str = str;
                        str2 = str2;
                        r19 = 0;
                    } catch (ConnectTimeoutException e131) {
                        e = e131;
                        newDownloadUrl = newDownloadUrl;
                        r16 = r65;
                        r7 = r65;
                        j = j;
                        str5 = str3;
                        str = str;
                        str2 = str2;
                        r14 = 0;
                    }
                } catch (SocketException e132) {
                    newDownloadUrl = newDownloadUrl;
                    r15 = r65;
                    r6 = r65;
                    j = j;
                    str5 = str3;
                    str = str;
                    str2 = str2;
                    socketException = e132;
                    r11 = 0;
                } catch (SocketTimeoutException e133) {
                    newDownloadUrl = newDownloadUrl;
                    r15 = r65;
                    r6 = r65;
                    j = j;
                    str5 = str3;
                    str = str;
                    str2 = str2;
                    socketTimeoutException = e133;
                    r10 = 0;
                } catch (UnknownHostException e134) {
                    newDownloadUrl = newDownloadUrl;
                    r15 = r65;
                    r6 = r65;
                    j = j;
                    str5 = str3;
                    str = str;
                    str2 = str2;
                    unknownHostException = e134;
                    r9 = 0;
                } catch (ConnectTimeoutException e135) {
                    newDownloadUrl = newDownloadUrl;
                    r15 = r65;
                    r6 = r65;
                    j = j;
                    str5 = str3;
                    str = str;
                    str2 = str2;
                    connectTimeoutException = e135;
                    r8 = 0;
                }
            } catch (CheckMd5Exception e136) {
                throw e136;
            } catch (Exception e137) {
                str = str;
                str2 = str2;
                newDownloadUrl = newDownloadUrl;
                r15 = r65;
                r6 = r65;
                j = j;
                str5 = str3;
                exc = e137;
                r13 = 0;
            } catch (Throwable th5) {
                th = th5;
                r12 = 0;
            }
            str2 = str2;
            str = str;
            str3 = str5;
            j = j;
            newDownloadUrl = newDownloadUrl;
            r65 = r6;
            r65 = r15;
        }
        LogUtil.debugMsg("end---------" + this.retryTime);
        doDownFail();
        LogHelper.w(str4, "download failed !");
        throw new UpgradeException("error unknown");
    }

    private void setDownLoadData() {
        this.progress = (int) ((this.downSize * 100) / this.fileSize);
        PrefUtil.setDownloadProgress(this.mContext, String.valueOf(this.progress));
        PrefUtil.setDownloadStatus(this.mContext, String.valueOf(this.downloadStatus));
    }

    @Override // android.os.AsyncTask
    public UpgradeException doInBackground(Void... voidArr) throws Throwable {
        this.doingRequest = true;
        try {
            realDownload();
            return null;
        } catch (UpgradeException e) {
            return e;
        }
    }

    public boolean isDownloading() {
        return this.doingRequest;
    }

    public boolean isStoped() {
        return this.bStop;
    }

    @Override // android.os.AsyncTask
    public void onCancelled() {
        this.bStop = true;
        super.onCancelled();
    }

    @Override // android.os.AsyncTask
    public void onPostExecute(UpgradeException upgradeException) throws Throwable {
        this.doingRequest = false;
        if (upgradeException != null) {
            File file = Util.isDownloadPatchFile(this.mContext) ? new File(Util.getNewApkFilePath(this.mContext)) : new File(Util.getDownloadPath(this.mContext));
            if (upgradeException instanceof CheckMd5Exception) {
                file.delete();
                new File(Util.getPatchFileDownloadPath(this.mContext)).delete();
                PrefUtil.removeDownloadProgress(this.mContext);
                PrefUtil.removeDownloadFileSize(this.mContext);
                PrefUtil.removeDownloadStatus(this.mContext);
            }
            IDownloadLisnterInner iDownloadLisnterInner = this.m_listenerDownload;
            if (iDownloadLisnterInner != null && !this.bStop) {
                iDownloadLisnterInner.onDownloadFail(upgradeException);
            }
        } else if (this.downloadStatus == 2) {
            try {
                File file2 = Util.isDownloadPatchFile(this.mContext) ? new File(Util.getNewApkFilePath(this.mContext)) : new File(Util.getDownloadPath(this.mContext));
                String md5 = Util.getMD5(file2);
                String fileMD5 = PrefUtil.getFileMD5(this.mContext);
                LogUtil.debugMsg("fileMd5:" + md5);
                LogUtil.debugMsg("netMd5:" + fileMD5);
                if (!fileMD5.equalsIgnoreCase(md5)) {
                    file2.delete();
                    new File(Util.getPatchFileDownloadPath(this.mContext)).delete();
                    PrefUtil.removeDownloadProgress(this.mContext);
                    PrefUtil.removeDownloadFileSize(this.mContext);
                    PrefUtil.removeDownloadStatus(this.mContext);
                    if (this.m_listenerDownload != null && !this.bStop) {
                        this.m_listenerDownload.onDownloadFail(new CheckMd5Exception(md5, fileMD5));
                    }
                } else if (this.m_listenerDownload != null && !this.bStop) {
                    this.m_listenerDownload.onDownloadSuccess(file2);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        super.onPostExecute(upgradeException);
    }

    @Override // android.os.AsyncTask
    public void onProgressUpdate(Long... lArr) {
        IDownloadLisnterInner iDownloadLisnterInner = this.m_listenerDownload;
        if (iDownloadLisnterInner != null && !this.bStop) {
            iDownloadLisnterInner.onUpdateDownloadProgress(this.progress, this.downSize);
        }
        super.onProgressUpdate((Object[]) lArr);
    }

    public void removeHandlerMsg() {
        Handler handler = this.mHandler;
        if (handler != null) {
            handler.removeMessages(MSG_WHAT_DOWNLOAD_ERROR);
            this.mHandler.removeMessages(MSG_WHAT_START_DOWNLOAD);
        }
    }

    public void setUpgradeDownloadListener(IUpgradeDownloadListener iUpgradeDownloadListener) {
        this.m_listenerDownload = new DownloadListnerWrapper(iUpgradeDownloadListener);
    }

    public void stopDownload() {
        this.bStop = true;
        this.doingRequest = false;
        IDownloadLisnterInner iDownloadLisnterInner = this.m_listenerDownload;
        if (iDownloadLisnterInner != null) {
            iDownloadLisnterInner.onPauseDownload();
        }
    }
}
