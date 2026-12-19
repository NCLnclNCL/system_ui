package com.coloros.systemui.common.backuprestore.plugin;

import android.content.Context;
import android.os.Bundle;
import com.coloros.backup.sdk.v2.common.host.BREngineConfig;
import com.coloros.backup.sdk.v2.compat.DataSizeUtils;
import com.coloros.backup.sdk.v2.component.BRPluginHandler;
import com.coloros.backup.sdk.v2.component.plugin.BackupPlugin;
import com.coloros.backup.sdk.v2.host.listener.BRListener;
import com.coloros.common.util.LogUtil;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public final class SystemUiBackupPlugin extends BackupPlugin {
    private static final String TAG = "SystemUiBackupPlugin";
    private static final int TYPE_FILE_INFO = 8111;
    private int mBackupDataSize;
    private int mCompletedCount;
    private Context mContext;
    private boolean mIsCancel;
    private boolean mIsPause;
    private SystemUiXmlComposer mSystemUiXmlComposer;
    private int mMaxCount = -1;
    private Object mPauseLock = new Object();
    private HashMap<String, String> mBackupDatas = new HashMap<>();

    @Override // com.coloros.backup.sdk.v2.component.plugin.AbstractPlugin
    public void onCreate(Context context, BRPluginHandler bRPluginHandler, BREngineConfig bREngineConfig) {
        super.onCreate(context, bRPluginHandler, bREngineConfig);
        this.mContext = context;
    }

    @Override // com.coloros.backup.sdk.v2.component.plugin.IBRPlugin
    public Bundle onPreview(Bundle bundle) {
        initData();
        Bundle bundle2 = new Bundle();
        BRListener.ProgressConstants.Helper.putMaxCount(bundle2, this.mMaxCount);
        BRListener.ProgressConstants.Helper.putPreviewDataSize(bundle2, DataSizeUtils.estimateSize(TYPE_FILE_INFO, this.mMaxCount));
        LogUtil.internal(LogUtil.TAG_BACKUPRESTORE, TAG, "onPreview end =" + bundle2);
        return bundle2;
    }

    @Override // com.coloros.backup.sdk.v2.component.plugin.IBRPlugin
    public Bundle onPrepare(Bundle bundle) {
        LogUtil.internal(LogUtil.TAG_BACKUPRESTORE, TAG, "onPrepare");
        initData();
        if (this.mMaxCount > 0) {
            this.mSystemUiXmlComposer = new SystemUiXmlComposer();
            this.mSystemUiXmlComposer.startCompose();
            String str = getBREngineConfig(bundle).getBackupRootPath() + File.separator + SystemUiXmlComposer.FOLDER;
            LogUtil.internal(LogUtil.TAG_BACKUPRESTORE, TAG, "getBackupRootPath = " + str);
            File file = new File(str);
            if (!file.exists()) {
                file.mkdirs();
            }
            File file2 = new File(str + File.separator + SystemUiXmlComposer.XML_FILE);
            if (!file2.exists()) {
                try {
                    file2.createNewFile();
                } catch (IOException e) {
                    LogUtil.trace(LogUtil.TAG_BACKUPRESTORE, TAG, "Error:", e);
                    LogUtil.internal(LogUtil.TAG_BACKUPRESTORE, TAG, "onPrepare():create file failed path =" + file2.getAbsolutePath());
                }
            }
        }
        Bundle bundle2 = new Bundle();
        BRListener.ProgressConstants.Helper.putMaxCount(bundle2, this.mMaxCount);
        LogUtil.internal(LogUtil.TAG_BACKUPRESTORE, TAG, "onPrepare end=" + bundle2);
        return bundle2;
    }

    @Override // com.coloros.backup.sdk.v2.component.plugin.IBRPlugin
    public void onBackup(Bundle bundle) throws Throwable {
        LogUtil.internal(LogUtil.TAG_BACKUPRESTORE, TAG, "onBackup");
        if (this.mMaxCount <= 0 || this.mSystemUiXmlComposer == null) {
            return;
        }
        while (!this.mIsCancel && this.mCompletedCount < this.mMaxCount) {
            synchronized (this.mPauseLock) {
                while (this.mIsPause) {
                    try {
                        LogUtil.internal(LogUtil.TAG_BACKUPRESTORE, TAG, "on pause wait lock here");
                        this.mPauseLock.wait();
                    } catch (InterruptedException unused) {
                    }
                }
            }
            for (Map.Entry<String, String> entry : this.mBackupDatas.entrySet()) {
                String key = entry.getKey();
                String value = entry.getValue();
                LogUtil.internal(LogUtil.TAG_BACKUPRESTORE, TAG, "key:" + key + "  value:" + value);
                this.mSystemUiXmlComposer.addRecord(key, value);
                this.mCompletedCount = this.mCompletedCount + 1;
                Bundle bundle2 = new Bundle();
                BRListener.ProgressConstants.Helper.putMaxCount(bundle2, this.mMaxCount);
                BRListener.ProgressConstants.Helper.putCompletedCount(bundle2, this.mCompletedCount);
                getPluginHandler().updateProgress(bundle2);
            }
        }
        this.mSystemUiXmlComposer.endCompose();
        String xmlInfo = this.mSystemUiXmlComposer.getXmlInfo();
        if (this.mCompletedCount <= 0 || xmlInfo == null) {
            return;
        }
        writeToFile(getBREngineConfig(bundle).getBackupRootPath() + File.separator + SystemUiXmlComposer.FOLDER + File.separator + SystemUiXmlComposer.XML_FILE, xmlInfo.getBytes(StandardCharsets.UTF_8));
    }

    @Override // com.coloros.backup.sdk.v2.component.plugin.IBRPlugin
    public void onPause(Bundle bundle) {
        this.mIsPause = true;
    }

    @Override // com.coloros.backup.sdk.v2.component.plugin.IBRPlugin
    public void onContinue(Bundle bundle) {
        this.mIsPause = false;
        synchronized (this.mPauseLock) {
            this.mPauseLock.notifyAll();
            LogUtil.internal(LogUtil.TAG_BACKUPRESTORE, TAG, "onContinue mLock.notifyAll()");
        }
    }

    @Override // com.coloros.backup.sdk.v2.component.plugin.IBRPlugin
    public void onCancel(Bundle bundle) {
        this.mIsCancel = true;
        this.mIsPause = false;
        synchronized (this.mPauseLock) {
            this.mPauseLock.notifyAll();
            LogUtil.internal(LogUtil.TAG_BACKUPRESTORE, TAG, "onCancel mLock.notifyAll()");
        }
    }

    @Override // com.coloros.backup.sdk.v2.component.plugin.IBRPlugin
    public Bundle onDestroy(Bundle bundle) {
        Bundle bundle2 = new Bundle();
        BRListener.ProgressConstants.Helper.putBRResult(bundle2, this.mIsCancel ? 3 : 1);
        BRListener.ProgressConstants.Helper.putMaxCount(bundle2, this.mMaxCount);
        BRListener.ProgressConstants.Helper.putCompletedCount(bundle2, this.mCompletedCount);
        LogUtil.internal(LogUtil.TAG_BACKUPRESTORE, TAG, "onDestroy =" + bundle2);
        return bundle2;
    }

    private void initData() {
        if (this.mMaxCount < 0) {
            this.mBackupDatas.clear();
            this.mBackupDatas.putAll(BackupRestoreProxyManager.getInstance().handleBackup(this.mContext));
            this.mBackupDataSize = this.mBackupDatas.size();
            this.mMaxCount = this.mBackupDataSize;
        }
    }

    private void writeToFile(String str, byte[] bArr) throws Throwable {
        LogUtil.internal(LogUtil.TAG_BACKUPRESTORE, TAG, "writeToFile" + str);
        FileOutputStream fileOutputStream = null;
        try {
            try {
                try {
                    FileOutputStream fileOutputStream2 = new FileOutputStream(str);
                    try {
                        fileOutputStream2.write(bArr, 0, bArr.length);
                        fileOutputStream2.flush();
                        fileOutputStream2.close();
                    } catch (IOException e) {
                        e = e;
                        fileOutputStream = fileOutputStream2;
                        LogUtil.trace(LogUtil.TAG_BACKUPRESTORE, TAG, "Error:", e);
                        if (fileOutputStream == null) {
                        } else {
                            fileOutputStream.close();
                        }
                    } catch (Throwable th) {
                        th = th;
                        fileOutputStream = fileOutputStream2;
                        if (fileOutputStream != null) {
                            try {
                                fileOutputStream.close();
                            } catch (Exception e2) {
                                LogUtil.trace(LogUtil.TAG_BACKUPRESTORE, TAG, "Error:", e2);
                            }
                        }
                        throw th;
                    }
                } catch (Throwable th2) {
                    th = th2;
                }
            } catch (IOException e3) {
                e = e3;
            }
        } catch (Exception e4) {
            LogUtil.trace(LogUtil.TAG_BACKUPRESTORE, TAG, "Error:", e4);
        }
    }
}
