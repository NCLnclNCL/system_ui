package com.coloros.systemui.airview;

import android.content.Context;
import android.content.res.XmlResourceParser;
import com.android.systemui.R;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.provider.ProviderUtil;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jdk7.AutoCloseableKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlPullParserFactory;

/* JADX INFO: compiled from: RomUpdateParserUtils.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(bv = {1, 0, 3}, d1 = {"\u0000B\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010#\n\u0000\n\u0002\u0010\"\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0016\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u00040\n2\u0006\u0010\u000b\u001a\u00020\fH\u0007J\u0018\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\u000f\u001a\u00020\u0010H\u0002J\u0018\u0010\u0011\u001a\u00020\u000e2\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\u0012\u001a\u00020\u0013H\u0002J\u0010\u0010\u0014\u001a\u00020\u000e2\u0006\u0010\u000b\u001a\u00020\fH\u0007J\u0010\u0010\u0015\u001a\u00020\u000e2\u0006\u0010\u0016\u001a\u00020\u0017H\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u0014\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00040\bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0018"}, d2 = {"Lcom/coloros/systemui/airview/RomUpdateParserUtils;", "", "()V", "TAG", "", "TAG_DISCERN", "TAG_PKG", "mAppNameList", "", "getGamePackageNameList", "", "context", "Landroid/content/Context;", "loadFromDefaultResource", "", "resId", "", "loadFromRomUpdateFile", "file", "Ljava/io/File;", "loadGameAppsData", "parseXml", "parser", "Lorg/xmlpull/v1/XmlPullParser;", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
public final class RomUpdateParserUtils {
    private static final String TAG = "SupportAppHelper";
    private static final String TAG_DISCERN = "discern";
    private static final String TAG_PKG = "pkg";
    public static final RomUpdateParserUtils INSTANCE = new RomUpdateParserUtils();
    private static final Set<String> mAppNameList = new HashSet();

    private RomUpdateParserUtils() {
    }

    @JvmStatic
    @NotNull
    public static final Set<String> getGamePackageNameList(@NotNull Context context) {
        Intrinsics.checkParameterIsNotNull(context, "context");
        if (mAppNameList.isEmpty()) {
            loadGameAppsData(context);
        }
        return mAppNameList;
    }

    @JvmStatic
    public static final synchronized void loadGameAppsData(@NotNull Context context) {
        Intrinsics.checkParameterIsNotNull(context, "context");
        File file = new File(context.getFilesDir(), ProviderUtil.AIR_VIEW_CONFIGS_NAME);
        if (file.exists()) {
            LogUtil.normal(LogUtil.TAG_AV, TAG, "loadSupportApps: loadFromLocalFile");
            INSTANCE.loadFromRomUpdateFile(context, file);
        } else {
            LogUtil.normal(LogUtil.TAG_AV, TAG, "loadSupportApps: loadFromDefaultResource");
            INSTANCE.loadFromDefaultResource(context, R.xml.apps_airview_configs);
        }
        LogUtil.normal(LogUtil.TAG_AV, TAG, "loadSupportApps: GameAppNameList->" + mAppNameList);
    }

    private final void loadFromRomUpdateFile(Context context, File file) throws Throwable {
        StringBuilder sb;
        FileReader fileReader = (FileReader) null;
        try {
            try {
                FileReader fileReader2 = new FileReader(file);
                try {
                    XmlPullParser parser = XmlPullParserFactory.newInstance().newPullParser();
                    parser.setInput(fileReader2);
                    Intrinsics.checkExpressionValueIsNotNull(parser, "parser");
                    parseXml(parser);
                    fileReader2.close();
                    try {
                        fileReader2.close();
                    } catch (IOException e) {
                        e = e;
                        sb = new StringBuilder();
                        sb.append("Got execption parsing permissions:");
                        sb.append(e.getMessage());
                        LogUtil.wraning(LogUtil.TAG_AV, TAG, sb.toString());
                    }
                } catch (Exception e2) {
                    e = e2;
                    fileReader = fileReader2;
                    LogUtil.wraning(LogUtil.TAG_AV, TAG, "Got execption parsing permissions:" + e.getMessage());
                    if (fileReader != null) {
                        try {
                            fileReader.close();
                        } catch (IOException e3) {
                            e = e3;
                            sb = new StringBuilder();
                            sb.append("Got execption parsing permissions:");
                            sb.append(e.getMessage());
                            LogUtil.wraning(LogUtil.TAG_AV, TAG, sb.toString());
                        }
                    }
                } catch (Throwable th) {
                    th = th;
                    fileReader = fileReader2;
                    if (fileReader != null) {
                        try {
                            fileReader.close();
                        } catch (IOException e4) {
                            LogUtil.wraning(LogUtil.TAG_AV, TAG, "Got execption parsing permissions:" + e4.getMessage());
                        }
                    }
                    throw th;
                }
            } catch (Throwable th2) {
                th = th2;
            }
        } catch (Exception e5) {
            e = e5;
        }
    }

    private final void loadFromDefaultResource(Context context, int resId) {
        try {
            XmlResourceParser xml = context.getResources().getXml(resId);
            Throwable th = (Throwable) null;
            try {
                XmlResourceParser xmlResourceParser = xml;
                RomUpdateParserUtils romUpdateParserUtils = INSTANCE;
                Intrinsics.checkExpressionValueIsNotNull(xmlResourceParser, "xmlResourceParser");
                romUpdateParserUtils.parseXml(xmlResourceParser);
                Unit unit = Unit.INSTANCE;
                AutoCloseableKt.closeFinally(xml, th);
            } catch (Throwable th2) {
                AutoCloseableKt.closeFinally(xml, th);
                throw th2;
            }
        } catch (Exception e) {
            LogUtil.wraning(LogUtil.TAG_AV, TAG, "updateDefaultConfigsFromResourceXml -> parseXml exception: " + e.getMessage());
        }
    }

    private final void parseXml(XmlPullParser parser) throws XmlPullParserException, IOException {
        LogUtil.normal(LogUtil.TAG_AV, TAG, "parseXml begin");
        HashSet hashSet = new HashSet();
        try {
            int eventType = parser.getEventType();
            boolean z = false;
            while (eventType != 1) {
                if (eventType != 0) {
                    if (eventType == 2) {
                        if (Intrinsics.areEqual(TAG_DISCERN, parser.getName())) {
                            LogUtil.normal(LogUtil.TAG_AV, TAG, "parseXml -> TAG_DISCERN START");
                            z = true;
                        }
                        if (z && Intrinsics.areEqual("pkg", parser.getName())) {
                            String packageName = parser.nextText();
                            LogUtil.normal(LogUtil.TAG_AV, TAG, "parseXml -> TAG_PKG " + packageName);
                            Intrinsics.checkExpressionValueIsNotNull(packageName, "packageName");
                            hashSet.add(packageName);
                        }
                    } else if (eventType == 3 && Intrinsics.areEqual(TAG_DISCERN, parser.getName())) {
                        LogUtil.normal(LogUtil.TAG_AV, TAG, "parseXml -> TAG_DISCERN END");
                        z = false;
                    }
                }
                eventType = parser.next();
            }
        } catch (Exception e) {
            LogUtil.wraning(LogUtil.TAG_AV, TAG, "parse xml error! e:" + e.getMessage());
        } finally {
            if (!mAppNameList.isEmpty()) {
                mAppNameList.clear();
            }
            mAppNameList.addAll(hashSet);
        }
    }
}
