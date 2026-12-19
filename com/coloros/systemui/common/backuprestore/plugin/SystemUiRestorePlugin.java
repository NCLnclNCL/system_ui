package com.coloros.systemui.common.backuprestore.plugin;

import android.content.Context;
import android.os.Bundle;
import com.coloros.backup.sdk.v2.common.host.BREngineConfig;
import com.coloros.backup.sdk.v2.component.BRPluginHandler;
import com.coloros.backup.sdk.v2.component.plugin.RestorePlugin;
import com.coloros.backup.sdk.v2.host.listener.BRListener;
import com.coloros.common.util.LogUtil;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/* JADX INFO: loaded from: classes2.dex */
public class SystemUiRestorePlugin extends RestorePlugin {
    private static final int BYTE_COUNT = 512;
    private static final String TAG = "SystemUiRestorePlugin";
    private Context mContext;
    private boolean mIsCancel;
    private SystemUiXmlParser mSystemUiXmlParser;
    private int mMaxCount = -1;
    private int mCompletedCount = 0;

    @Override // com.coloros.backup.sdk.v2.component.plugin.IBRPlugin
    public void onContinue(Bundle bundle) {
    }

    @Override // com.coloros.backup.sdk.v2.component.plugin.IBRPlugin
    public void onPause(Bundle bundle) {
    }

    @Override // com.coloros.backup.sdk.v2.component.plugin.AbstractPlugin
    public void onCreate(Context context, BRPluginHandler bRPluginHandler, BREngineConfig bREngineConfig) {
        super.onCreate(context, bRPluginHandler, bREngineConfig);
        this.mContext = context;
    }

    @Override // com.coloros.backup.sdk.v2.component.plugin.IBRPlugin
    public Bundle onPreview(Bundle bundle) {
        LogUtil.internal(LogUtil.TAG_BACKUPRESTORE, TAG, "onRestore");
        return null;
    }

    @Override // com.coloros.backup.sdk.v2.component.plugin.IBRPlugin
    public Bundle onPrepare(Bundle bundle) throws Throwable {
        LogUtil.internal(LogUtil.TAG_BACKUPRESTORE, TAG, "onPrepare");
        String restorePath = getRestorePath(getBREngineConfig(bundle));
        LogUtil.internal(LogUtil.TAG_BACKUPRESTORE, TAG, "getRestorePath = " + restorePath);
        String xmlInfo = getXmlInfo(restorePath);
        if (this.mSystemUiXmlParser == null) {
            this.mSystemUiXmlParser = new SystemUiXmlParser();
            this.mSystemUiXmlParser.parse(xmlInfo, this.mContext);
            this.mMaxCount = this.mSystemUiXmlParser.getItemCount();
        }
        Bundle bundle2 = new Bundle();
        BRListener.ProgressConstants.Helper.putMaxCount(bundle2, this.mMaxCount);
        LogUtil.internal(LogUtil.TAG_BACKUPRESTORE, TAG, "onPrepare end=" + bundle2);
        return bundle2;
    }

    @Override // com.coloros.backup.sdk.v2.component.plugin.IBRPlugin
    public void onRestore(Bundle bundle) {
        SystemUiXmlParser systemUiXmlParser;
        LogUtil.internal(LogUtil.TAG_BACKUPRESTORE, TAG, "onRestore");
        if (this.mIsCancel || (systemUiXmlParser = this.mSystemUiXmlParser) == null) {
            return;
        }
        systemUiXmlParser.restore(this.mContext);
        this.mCompletedCount = this.mMaxCount;
    }

    @Override // com.coloros.backup.sdk.v2.component.plugin.IBRPlugin
    public void onCancel(Bundle bundle) {
        this.mIsCancel = true;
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

    /* JADX WARN: Code duplicated, block: B:57:0x0067 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    private String getXmlInfo(String str) throws Throwable {
        FileInputStream fileInputStream;
        InputStream inputStream = null;
        try {
            try {
                try {
                    fileInputStream = new FileInputStream(str);
                    try {
                        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                        byte[] bArr = new byte[512];
                        while (true) {
                            int i = fileInputStream.read(bArr, 0, 512);
                            if (i == -1) {
                                break;
                            }
                            byteArrayOutputStream.write(bArr, 0, i);
                        }
                        String string = byteArrayOutputStream.toString(StandardCharsets.UTF_8.name());
                        try {
                            fileInputStream.close();
                        } catch (IOException e) {
                            LogUtil.trace(LogUtil.TAG_BACKUPRESTORE, TAG, "Error:", e);
                        }
                        return string;
                    } catch (IOException e2) {
                        e = e2;
                        LogUtil.trace(LogUtil.TAG_BACKUPRESTORE, TAG, "Error:", e);
                        if (fileInputStream != null) {
                            fileInputStream.close();
                        }
                        return null;
                    } catch (IndexOutOfBoundsException e3) {
                        e = e3;
                        LogUtil.trace(LogUtil.TAG_BACKUPRESTORE, TAG, "Error:", e);
                        if (fileInputStream != null) {
                            fileInputStream.close();
                        }
                        return null;
                    } catch (NullPointerException e4) {
                        e = e4;
                        LogUtil.trace(LogUtil.TAG_BACKUPRESTORE, TAG, "Error:", e);
                        if (fileInputStream != null) {
                            fileInputStream.close();
                        }
                        return null;
                    }
                } catch (IOException e5) {
                    e = e5;
                    fileInputStream = null;
                } catch (IndexOutOfBoundsException e6) {
                    e = e6;
                    fileInputStream = null;
                } catch (NullPointerException e7) {
                    e = e7;
                    fileInputStream = null;
                } catch (Throwable th) {
                    th = th;
                    if (0 != 0) {
                        try {
                            inputStream.close();
                        } catch (IOException e8) {
                            LogUtil.trace(LogUtil.TAG_BACKUPRESTORE, TAG, "Error:", e8);
                        }
                    }
                    throw th;
                }
            } catch (Throwable th2) {
                th = th2;
                if (0 != 0) {
                    inputStream.close();
                }
                throw th;
            }
        } catch (IOException e9) {
            LogUtil.trace(LogUtil.TAG_BACKUPRESTORE, TAG, "Error:", e9);
        }
    }

    private String getRestorePath(BREngineConfig bREngineConfig) {
        return bREngineConfig.getRestoreRootPath() + File.separator + SystemUiXmlComposer.FOLDER + File.separator + SystemUiXmlComposer.XML_FILE;
    }
}
