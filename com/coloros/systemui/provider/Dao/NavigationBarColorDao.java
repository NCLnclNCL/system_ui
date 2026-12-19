package com.coloros.systemui.provider.Dao;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.XmlResourceParser;
import androidx.slice.core.SliceHints;
import com.android.systemui.R;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.keyguard.wallpaper.LocalKeyguardWallpaperInfo;
import com.coloros.systemui.provider.ProviderUtil;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

/* JADX INFO: loaded from: classes2.dex */
public class NavigationBarColorDao {
    private static final NavigationBarColorDao sNavigationBarColorDao = new NavigationBarColorDao();
    private Context mContext;
    public final String TAG = "NavigationBarColorDao";
    private boolean mLoadXmlComplete = false;
    private List<NavigationBarColorInfo> mNavigationBarColorInfoList = new ArrayList();

    public class NavigationBarColorInfo {
        public String mDefColor;
        public String mPalette;
        public String mPkg;
        public List<String> mActivityList = new ArrayList();
        public List<String> mActivityColorList = new ArrayList();

        public NavigationBarColorInfo() {
        }
    }

    public void setContext(Context context) {
        this.mContext = context;
    }

    private NavigationBarColorDao() {
    }

    public static NavigationBarColorDao getInstance() {
        return sNavigationBarColorDao;
    }

    public List<NavigationBarColorInfo> getNavigationBarColorInfoList() throws Throwable {
        if (this.mNavigationBarColorInfoList.size() == 0 && !this.mLoadXmlComplete) {
            loadNavigationBarColor();
        }
        return this.mNavigationBarColorInfoList;
    }

    public void loadNavigationBarColor() throws Throwable {
        File file = new File(this.mContext.getFilesDir(), ProviderUtil.NAVIGATIONBAR_BG_COLOR_LIST_NAME);
        if (file.exists()) {
            loadNavigationBarColorFromLocalFile(file);
        } else {
            loadNavigationBarColorFromXml();
        }
    }

    public void loadNavigationBarColorFromLocalFile(File file) throws Throwable {
        InputStreamReader inputStreamReader = null;
        try {
            try {
                try {
                    InputStreamReader inputStreamReader2 = new InputStreamReader(new FileInputStream(file), Charset.defaultCharset());
                    try {
                        XmlPullParser xmlPullParserNewPullParser = XmlPullParserFactory.newInstance().newPullParser();
                        xmlPullParserNewPullParser.setInput(inputStreamReader2);
                        parseXml(xmlPullParserNewPullParser);
                        inputStreamReader2.close();
                        inputStreamReader2.close();
                    } catch (Exception e) {
                        e = e;
                        inputStreamReader = inputStreamReader2;
                        LogUtil.normal(LogUtil.TAG_NAVBAR, "NavigationBarColorDao", e.toString());
                        if (inputStreamReader == null) {
                        } else {
                            inputStreamReader.close();
                        }
                    } catch (Throwable th) {
                        th = th;
                        inputStreamReader = inputStreamReader2;
                        if (inputStreamReader != null) {
                            try {
                                inputStreamReader.close();
                            } catch (IOException e2) {
                                LogUtil.normal(LogUtil.TAG_NAVBAR, "NavigationBarColorDao", e2.toString());
                            }
                        }
                        throw th;
                    }
                } catch (Throwable th2) {
                    th = th2;
                }
            } catch (Exception e3) {
                e = e3;
            }
        } catch (IOException e4) {
            LogUtil.normal(LogUtil.TAG_NAVBAR, "NavigationBarColorDao", e4.toString());
        }
    }

    public void loadNavigationBarColorFromXml() {
        XmlResourceParser xml;
        Context context = this.mContext;
        if (context == null) {
            return;
        }
        XmlResourceParser xmlResourceParser = null;
        try {
            Resources resources = context.getResources();
            if (FeatureOption.isOppoVersionExp()) {
                xml = resources.getXml(R.xml.sys_systemui_navigationbar_whitelist_exp);
            } else {
                xml = resources.getXml(R.xml.sys_systemui_navigationbar_whitelist);
            }
            xmlResourceParser = xml;
            if (xmlResourceParser == null) {
                LogUtil.normal(LogUtil.TAG_NAVBAR, "NavigationBarColorDao", "load navigation background from xml failed. xmlResourceParser is null");
            } else {
                parseXml(xmlResourceParser);
            }
        } catch (Exception e) {
            LogUtil.normal(LogUtil.TAG_COMMON, "NavigationBarColorDao", "Got execption parsing permissions." + e);
        } finally {
            if (0 != 0) {
                xmlResourceParser.close();
            }
        }
    }

    public void parseXml(XmlPullParser xmlPullParser) {
        ArrayList arrayList = new ArrayList();
        try {
            int eventType = xmlPullParser.getEventType();
            NavigationBarColorInfo navigationBarColorInfo = null;
            boolean z = false;
            while (eventType != 1) {
                if (eventType == 2) {
                    if ("pkg".equals(xmlPullParser.getName())) {
                        NavigationBarColorInfo navigationBarColorInfo2 = new NavigationBarColorInfo();
                        navigationBarColorInfo2.mPalette = "0";
                        navigationBarColorInfo = navigationBarColorInfo2;
                        z = true;
                    } else if ("pkgname".equals(xmlPullParser.getName()) && z) {
                        if (navigationBarColorInfo != null) {
                            xmlPullParser.next();
                            navigationBarColorInfo.mPkg = xmlPullParser.getText();
                        }
                    } else if (LocalKeyguardWallpaperInfo.DEFINE_LOCAL_PATH.equals(xmlPullParser.getName()) && z) {
                        if (navigationBarColorInfo != null) {
                            xmlPullParser.next();
                            navigationBarColorInfo.mDefColor = xmlPullParser.getText();
                        }
                    } else if (SliceHints.HINT_ACTIVITY.equals(xmlPullParser.getName()) && z) {
                        if (navigationBarColorInfo != null) {
                            xmlPullParser.next();
                            navigationBarColorInfo.mActivityList.add(xmlPullParser.getText());
                        }
                    } else if ("activitycolor".equals(xmlPullParser.getName()) && z && navigationBarColorInfo != null) {
                        xmlPullParser.next();
                        navigationBarColorInfo.mActivityColorList.add(xmlPullParser.getText());
                    }
                } else if (eventType == 3 && "pkg".equals(xmlPullParser.getName())) {
                    arrayList.add(navigationBarColorInfo);
                    z = false;
                }
                eventType = xmlPullParser.next();
            }
            this.mLoadXmlComplete = true;
        } catch (Exception e) {
            LogUtil.trace(LogUtil.TAG_NAVBAR, "NavigationBarColorDao", "parse xml error! e:", e);
        } finally {
            if (!arrayList.isEmpty()) {
                this.mNavigationBarColorInfoList.clear();
                this.mNavigationBarColorInfoList.addAll(arrayList);
            }
        }
    }
}
