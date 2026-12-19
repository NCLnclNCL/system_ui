package com.coloros.systemui.statusbar.utils;

import com.coloros.systemui.aod.aodclock.constant.AodConstants;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class AppStatusBarList {
    private static final String TAG = "AppStatusBarList";
    private static List<String> sBgRecordingHighlightAppList = new ArrayList();

    public static void init() {
        initBgRecordingHighlightAppList();
    }

    private static void initBgRecordingHighlightAppList() {
        sBgRecordingHighlightAppList.add(AodConstants.PACKAGE_NAME_MM);
        sBgRecordingHighlightAppList.add("com.immomo.momo");
        sBgRecordingHighlightAppList.add("com.alibaba.android.rimet");
        sBgRecordingHighlightAppList.add("com.coloros.soundrecorder");
        sBgRecordingHighlightAppList.add("com.iflytek.speechcloud");
        sBgRecordingHighlightAppList.add("com.android.fmradio");
        sBgRecordingHighlightAppList.add("com.zing.zalo");
        sBgRecordingHighlightAppList.add("jp.naver.line.android");
        sBgRecordingHighlightAppList.add("com.whatsapp");
        sBgRecordingHighlightAppList.add("com.whatsapp.w4b");
        sBgRecordingHighlightAppList.add("com.bbm");
        sBgRecordingHighlightAppList.add("com.viber.voip");
        sBgRecordingHighlightAppList.add("com.bsb.hike");
        sBgRecordingHighlightAppList.add("com.snapchat.android");
        sBgRecordingHighlightAppList.add("com.imo.android.imoim");
        sBgRecordingHighlightAppList.add("com.coloros.screenrecorder");
        sBgRecordingHighlightAppList.add("com.facebook.orca");
        sBgRecordingHighlightAppList.add("com.facebook.mlite");
        sBgRecordingHighlightAppList.add("com.oppo.ovoicemanager");
    }

    public static List<String> getBgExcludeAppList() {
        return sBgRecordingHighlightAppList;
    }
}
