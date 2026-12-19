package com.android.systemui.util.leak;

import android.content.ClipData;
import android.content.ClipDescription;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Debug;
import android.os.Parcelable;
import android.os.Process;
import android.support.v4.media.session.PlaybackStateCompat;
import android.util.Log;
import androidx.core.content.FileProvider;
import com.android.systemui.Dependency;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/* JADX INFO: loaded from: classes2.dex */
public class DumpTruck {
    private static final int BUFSIZ = 1048576;
    private static final String FILEPROVIDER_AUTHORITY = "com.android.systemui.fileprovider";
    private static final String FILEPROVIDER_PATH = "leak";
    private static final String TAG = "DumpTruck";
    final StringBuilder body = new StringBuilder();
    private final Context context;
    private Uri hprofUri;
    private long pss;

    public DumpTruck(Context context) {
        this.context = context;
    }

    public DumpTruck captureHeaps(int[] iArr) {
        int i;
        GarbageMonitor.ProcessMemInfo memInfo;
        GarbageMonitor garbageMonitor = (GarbageMonitor) Dependency.get(GarbageMonitor.class);
        File file = new File(this.context.getCacheDir(), FILEPROVIDER_PATH);
        file.mkdirs();
        this.hprofUri = null;
        this.body.setLength(0);
        StringBuilder sb = this.body;
        sb.append("Build: ");
        sb.append(Build.DISPLAY);
        sb.append("\n\nProcesses:\n");
        ArrayList arrayList = new ArrayList();
        int iMyPid = Process.myPid();
        int[] iArrCopyOf = Arrays.copyOf(iArr, iArr.length);
        int length = iArrCopyOf.length;
        int i2 = 0;
        while (i2 < length) {
            int i3 = iArrCopyOf[i2];
            StringBuilder sb2 = this.body;
            sb2.append("  pid ");
            sb2.append(i3);
            if (garbageMonitor == null || (memInfo = garbageMonitor.getMemInfo(i3)) == null) {
                i = iMyPid;
            } else {
                StringBuilder sb3 = this.body;
                sb3.append(":");
                sb3.append(" up=");
                sb3.append(memInfo.getUptime());
                sb3.append(" pss=");
                sb3.append(memInfo.currentPss);
                sb3.append(" uss=");
                sb3.append(memInfo.currentUss);
                this.pss = memInfo.currentPss;
                i = iMyPid;
            }
            if (i3 == i) {
                String path = new File(file, String.format("heap-%d.ahprof", Integer.valueOf(i3))).getPath();
                Log.v(TAG, "Dumping memory info for process " + i3 + " to " + path);
                try {
                    Debug.dumpHprofData(path);
                    arrayList.add(path);
                    this.body.append(" (hprof attached)");
                } catch (IOException e) {
                    Log.e(TAG, "error dumping memory:", e);
                    StringBuilder sb4 = this.body;
                    sb4.append("\n** Could not dump heap: \n");
                    sb4.append(e.toString());
                    sb4.append("\n");
                }
            }
            this.body.append("\n");
            i2++;
            iMyPid = i;
        }
        try {
            String canonicalPath = new File(file, String.format("hprof-%d.zip", Long.valueOf(System.currentTimeMillis()))).getCanonicalPath();
            if (zipUp(canonicalPath, arrayList)) {
                this.hprofUri = FileProvider.getUriForFile(this.context, "com.android.systemui.fileprovider", new File(canonicalPath));
                Log.v(TAG, "Heap dump accessible at URI: " + this.hprofUri);
            }
        } catch (IOException e2) {
            Log.e(TAG, "unable to zip up heapdumps", e2);
            StringBuilder sb5 = this.body;
            sb5.append("\n** Could not zip up files: \n");
            sb5.append(e2.toString());
            sb5.append("\n");
        }
        return this;
    }

    public Uri getDumpUri() {
        return this.hprofUri;
    }

    public Intent createShareIntent() {
        Intent intent = new Intent("android.intent.action.SEND_MULTIPLE");
        intent.addFlags(268435456);
        intent.addFlags(1);
        intent.putExtra("android.intent.extra.SUBJECT", String.format("SystemUI memory dump (pss=%dM)", Long.valueOf(this.pss / PlaybackStateCompat.ACTION_PLAY_FROM_MEDIA_ID)));
        intent.putExtra("android.intent.extra.TEXT", this.body.toString());
        if (this.hprofUri != null) {
            ArrayList<? extends Parcelable> arrayList = new ArrayList<>();
            arrayList.add(this.hprofUri);
            intent.setType("application/zip");
            intent.putParcelableArrayListExtra("android.intent.extra.STREAM", arrayList);
            intent.setClipData(new ClipData(new ClipDescription("content", new String[]{"text/plain"}), new ClipData.Item(this.hprofUri)));
            intent.addFlags(1);
        }
        return intent;
    }

    /* JADX WARN: Code duplicated, block: B:27:0x0057 A[Catch: all -> 0x0060, Throwable -> 0x0062, TryCatch #6 {, blocks: (B:5:0x000e, B:6:0x0014, B:8:0x001a, B:14:0x003f, B:28:0x005a, B:27:0x0057, B:26:0x0053), top: B:49:0x000e, outer: #1 }] */
    /* JADX WARN: Code duplicated, block: B:53:0x004e A[EXC_TOP_SPLITTER, SYNTHETIC] */
    private static boolean zipUp(String str, ArrayList<String> arrayList) {
        Throwable th;
        try {
            ZipOutputStream zipOutputStream = new ZipOutputStream(new FileOutputStream(str));
            Throwable th2 = null;
            try {
                byte[] bArr = new byte[1048576];
                for (String str2 : arrayList) {
                    BufferedInputStream bufferedInputStream = new BufferedInputStream(new FileInputStream(str2));
                    try {
                        zipOutputStream.putNextEntry(new ZipEntry(str2));
                        while (true) {
                            int i = bufferedInputStream.read(bArr, 0, 1048576);
                            if (i <= 0) {
                                break;
                            }
                            zipOutputStream.write(bArr, 0, i);
                        }
                        zipOutputStream.closeEntry();
                        bufferedInputStream.close();
                    } catch (Throwable th3) {
                        th = th3;
                        th = null;
                        if (th == null) {
                            bufferedInputStream.close();
                            throw th;
                        }
                        bufferedInputStream.close();
                        throw th;
                        Log.e(TAG, "error zipping up profile data", e);
                        return false;
                    }
                }
                zipOutputStream.close();
                return true;
            } catch (Throwable th4) {
                if (0 != 0) {
                    try {
                        zipOutputStream.close();
                    } catch (Throwable th5) {
                        th2.addSuppressed(th5);
                    }
                } else {
                    zipOutputStream.close();
                }
                throw th4;
            }
        } catch (IOException e) {
            Log.e(TAG, "error zipping up profile data", e);
            return false;
        }
    }
}
