package com.coloros.systemui.stackdivider;

import android.app.AppGlobals;
import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.util.Xml;
import com.color.settings.ColorSettings;
import com.color.settings.ColorSettingsChangeListener;
import com.coloros.common.thread.ThreadManager;
import com.coloros.common.util.LogUtil;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.xmlpull.v1.XmlPullParser;

/* JADX INFO: loaded from: classes2.dex */
public final class SplitAppReader {
    private static final String ALLOW_PKG = "com.tencent.mm";
    private static final String FORCE_PKG_NAME = "bp";
    private static final String FULL_NAME = "full";
    private static final String PKG_ATTR = "attr";
    private static final String PKG_NAME = "p";
    private static final String SPLIT_WINDOW_APP_FILE_PATH = "config/sys_wms_split_app.xml";
    private static final String TAG = "SplitAppReader";
    private static final String TOAST_NAME = "toast";
    private static final List<String> DEFAULT_FORCE_FULL_SCREEN_ACTIVITY = Arrays.asList(new String[0]);
    private static boolean sHasUpdate = false;
    private static volatile SplitAppReader sIns = null;
    private ArrayList<String> mAllowPackageName = new ArrayList<>();
    private ArrayList<String> mForcePackageName = new ArrayList<>();
    private ArrayList<String> mForceFUllScreenActivities = new ArrayList<>();
    private ArrayList<String> mToastPackageList = new ArrayList<>();
    private Object mLock = new Object();
    private Context mContext = AppGlobals.getInitialApplication();

    public static SplitAppReader getInstance() {
        if (sIns == null) {
            synchronized (SplitAppReader.class) {
                if (sIns == null) {
                    sIns = new SplitAppReader();
                }
            }
        }
        return sIns;
    }

    private SplitAppReader() {
        registerSplitWindowFileChangeListener();
        getSplitWindowApp();
    }

    private void registerSplitWindowFileChangeListener() {
        Handler threadHandler = ThreadManager.getInstance().getThreadHandler();
        if (threadHandler == null) {
            HandlerThread handlerThread = new HandlerThread(TAG);
            handlerThread.start();
            threadHandler = new Handler(handlerThread.getLooper());
        }
        ColorSettings.registerChangeListener(this.mContext, SPLIT_WINDOW_APP_FILE_PATH, 0, new ColorSettingsChangeListener(threadHandler) { // from class: com.coloros.systemui.stackdivider.SplitAppReader.1
            public void onSettingsChange(boolean z, String str, int i) {
                LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, SplitAppReader.TAG, "split window file change, path = " + str);
                SplitAppReader.this.getSplitWindowApp();
            }
        });
    }

    public boolean isInConfigList(String str) {
        boolean zContains;
        synchronized (this.mLock) {
            zContains = this.mAllowPackageName != null ? this.mAllowPackageName.contains(str) : false;
        }
        return !sHasUpdate ? "com.tencent.mm".equals(str) : zContains;
    }

    public boolean isInBlackList(String str) {
        boolean zContains;
        synchronized (this.mLock) {
            zContains = this.mForcePackageName != null ? this.mForcePackageName.contains(str) : false;
        }
        return zContains;
    }

    public boolean isForceFullScreenActivity(String str) {
        boolean zContains;
        synchronized (this.mLock) {
            LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "isForceFullScreenActivity activityName:" + str + " mForceFUllScreenActivities:" + this.mForceFUllScreenActivities);
            zContains = this.mForceFUllScreenActivities.contains(str);
        }
        return zContains;
    }

    public boolean isInToastList(String str) {
        boolean zContains;
        synchronized (this.mLock) {
            zContains = this.mToastPackageList.contains(str);
        }
        return zContains;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getSplitWindowApp() {
        String str;
        String str2;
        String str3;
        synchronized (this.mLock) {
            InputStream config = null;
            try {
                try {
                    config = ColorSettings.readConfig(this.mContext, SPLIT_WINDOW_APP_FILE_PATH, 0);
                    if (config != null) {
                        this.mAllowPackageName.clear();
                        this.mForcePackageName.clear();
                        this.mForceFUllScreenActivities.clear();
                        this.mToastPackageList.clear();
                        readAppListFromXML(config);
                        if (this.mForceFUllScreenActivities.isEmpty()) {
                            this.mForceFUllScreenActivities.addAll(DEFAULT_FORCE_FULL_SCREEN_ACTIVITY);
                        }
                    }
                    if (config != null) {
                        try {
                            config.close();
                        } catch (IOException unused) {
                            str = LogUtil.TAG_STACK_DIVIDER;
                            str2 = TAG;
                            str3 = "getSplitWindowApp() close inputStream error!";
                            LogUtil.normal(str, str2, str3);
                        }
                    }
                } catch (Exception unused2) {
                    LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "getSplitWindowApp() error!");
                    if (config != null) {
                        try {
                            config.close();
                        } catch (IOException unused3) {
                            str = LogUtil.TAG_STACK_DIVIDER;
                            str2 = TAG;
                            str3 = "getSplitWindowApp() close inputStream error!";
                            LogUtil.normal(str, str2, str3);
                        }
                    }
                }
            } catch (Throwable th) {
                if (config != null) {
                    try {
                        config.close();
                    } catch (IOException unused4) {
                        LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "getSplitWindowApp() close inputStream error!");
                    }
                }
                throw th;
            }
        }
    }

    private void readAppListFromXML(InputStream inputStream) {
        try {
            XmlPullParser xmlPullParserNewPullParser = Xml.newPullParser();
            xmlPullParserNewPullParser.setInput(inputStream, null);
            for (int eventType = xmlPullParserNewPullParser.getEventType(); eventType != 1; eventType = xmlPullParserNewPullParser.next()) {
                if (eventType == 2 && PKG_NAME.equals(xmlPullParserNewPullParser.getName())) {
                    this.mAllowPackageName.add(xmlPullParserNewPullParser.getAttributeValue(null, PKG_ATTR));
                    sHasUpdate = true;
                } else if (eventType == 2 && FORCE_PKG_NAME.equals(xmlPullParserNewPullParser.getName())) {
                    this.mForcePackageName.add(xmlPullParserNewPullParser.getAttributeValue(null, PKG_ATTR));
                    sHasUpdate = true;
                } else if (eventType == 2 && FULL_NAME.equals(xmlPullParserNewPullParser.getName())) {
                    this.mForceFUllScreenActivities.add(xmlPullParserNewPullParser.getAttributeValue(null, PKG_ATTR));
                } else if (eventType == 2 && TOAST_NAME.equals(xmlPullParserNewPullParser.getName())) {
                    this.mToastPackageList.add(xmlPullParserNewPullParser.getAttributeValue(null, PKG_ATTR));
                }
            }
        } catch (Exception unused) {
            LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "readAppListFromXML() error!");
        }
    }
}
