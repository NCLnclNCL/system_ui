package com.coloros.systemui.provider.Dao;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.XmlResourceParser;
import androidx.slice.core.SliceHints;
import com.android.systemui.R;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class GestureExclusionDao {
    private static final GestureExclusionDao sGestureExclusionDao = new GestureExclusionDao();
    private Context mContext;
    private String mLocalVersion;
    public final String TAG = "GestureExclusionDao";
    private boolean mLoadXmlComplete = false;
    private List<GestureExclusionInfo> mGestureExclusionInfoList = new ArrayList();

    public class GestureExclusionInfo {
        public List<String> mActivityDisableList = new ArrayList();
        public String mPkg;

        public GestureExclusionInfo() {
        }
    }

    public void setContest(Context context) {
        this.mContext = context;
    }

    private GestureExclusionDao() {
    }

    public static GestureExclusionDao getInstance() {
        return sGestureExclusionDao;
    }

    public List<GestureExclusionInfo> getGestureExclusionInfoList() {
        if (this.mGestureExclusionInfoList.size() == 0 && !this.mLoadXmlComplete) {
            loadGestureExclusionFromXml();
        }
        return this.mGestureExclusionInfoList;
    }

    public void loadGestureExclusionFromXml() {
        Context context;
        XmlResourceParser xml;
        if (this.mLoadXmlComplete || (context = this.mContext) == null) {
            return;
        }
        try {
            Resources resources = context.getResources();
            if (FeatureOption.isOppoVersionExp()) {
                xml = resources.getXml(R.xml.gesture_exclusion_white_list_exp);
            } else {
                xml = resources.getXml(R.xml.gesture_exclusion_white_list);
            }
            if (xml == null) {
                LogUtil.normal(LogUtil.TAG_NAVBAR, "GestureExclusionDao", "load gesture exclusion from xml failed. xmlResourceParser is null");
            } else {
                parseXml(xml);
            }
        } catch (Exception e) {
            LogUtil.trace(LogUtil.TAG_NAVBAR, "GestureExclusionDao", "parse error!", e);
        }
    }

    public void parseXml(XmlResourceParser xmlResourceParser) {
        try {
            try {
                int eventType = xmlResourceParser.getEventType();
                GestureExclusionInfo gestureExclusionInfo = null;
                while (eventType != 1) {
                    if (eventType == 2) {
                        if ("conf-version".equals(xmlResourceParser.getName())) {
                            this.mLocalVersion = xmlResourceParser.nextText().trim();
                        } else if ("pkg".equals(xmlResourceParser.getName())) {
                            gestureExclusionInfo = new GestureExclusionInfo();
                        } else if ("pkgname".equals(xmlResourceParser.getName())) {
                            if (gestureExclusionInfo != null) {
                                xmlResourceParser.next();
                                gestureExclusionInfo.mPkg = xmlResourceParser.getText();
                            }
                        } else if (SliceHints.HINT_ACTIVITY.equals(xmlResourceParser.getName()) && gestureExclusionInfo != null) {
                            xmlResourceParser.next();
                            gestureExclusionInfo.mActivityDisableList.add(xmlResourceParser.getText());
                        }
                    } else if (eventType == 3 && "pkg".equals(xmlResourceParser.getName())) {
                        this.mGestureExclusionInfoList.add(gestureExclusionInfo);
                    }
                    eventType = xmlResourceParser.next();
                }
                this.mLoadXmlComplete = true;
            } catch (Exception e) {
                LogUtil.trace(LogUtil.TAG_NAVBAR, "GestureExclusionDao", "parse xml error! e:", e);
            }
        } finally {
            xmlResourceParser.close();
        }
    }
}
