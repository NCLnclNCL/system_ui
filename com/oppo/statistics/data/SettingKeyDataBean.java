package com.oppo.statistics.data;

import com.android.systemui.statusbar.phone.NavigationBarInflaterView;

/* JADX INFO: loaded from: classes.dex */
public class SettingKeyDataBean extends CommonBean {
    @Override // com.oppo.statistics.data.CommonBean, com.oppo.statistics.data.StatisticBean
    public int getDataType() {
        return 14;
    }

    public SettingKeyDataBean(String str, String str2, String str3) {
        super(str, str2, str3);
    }

    @Override // com.oppo.statistics.data.CommonBean
    public String toString() {
        return " type is :" + getDataType() + NavigationBarInflaterView.BUTTON_SEPARATOR + " uploadNow is :" + getUploadNow() + NavigationBarInflaterView.BUTTON_SEPARATOR + " tag is :" + getLogTag() + NavigationBarInflaterView.BUTTON_SEPARATOR + " eventID is :" + getEventID() + NavigationBarInflaterView.BUTTON_SEPARATOR + " map is :" + getLogMap();
    }
}
