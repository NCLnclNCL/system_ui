package com.coloros.systemui.notification.aon;

import android.content.Context;
import android.net.Uri;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.observer.AbstractObserver;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes2.dex */
public class AonAppListObserver extends AbstractObserver {
    private static final String STRING_SPLIT = " ";
    private static final String TAG = "AonAppListObserver";
    private List<AonAppInfo> mAppInfos;

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected String getKey() {
        return AonAppListSettingsValueProxy.SMART_ANTI_VOYEUR_APP_LIST;
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected Uri getUri(Context context) {
        return MultiUserContentHelper.getSecureUri(this.mKey);
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected void onRegister(Context context) {
        super.onRegister(context);
        this.mAppInfos = getAllAntiVoyeurAppsList(AonAppListSettingsValueProxy.getAonAppList(context));
    }

    @Override // com.coloros.systemui.common.observer.AbstractObserver
    protected void onChange(boolean z) {
        if (this.mWeakCtx == null || this.mWeakCtx.get() == null) {
            return;
        }
        LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "onChange");
        this.mAppInfos = getAllAntiVoyeurAppsList(AonAppListSettingsValueProxy.getAonAppList(this.mWeakCtx.get()));
        super.onChange(z);
    }

    public List<AonAppInfo> getAllAntiVoyeurAppsList(String str) {
        ArrayList arrayList = new ArrayList();
        if (str != null && !str.equals("")) {
            try {
                Iterator it = new JSONObject(str).keySet().iterator();
                while (it.hasNext()) {
                    String[] strArrSplit = ((String) it.next()).split(STRING_SPLIT);
                    if (strArrSplit.length == 2) {
                        AonAppInfo aonAppInfo = new AonAppInfo();
                        aonAppInfo.setPkg(strArrSplit[0]);
                        aonAppInfo.setUid(Integer.parseInt(strArrSplit[1]));
                        arrayList.add(aonAppInfo);
                    }
                }
            } catch (JSONException unused) {
                LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "getAllAntiVoyeurAppsList JSONException");
            }
        }
        return arrayList;
    }

    class AonAppInfo {
        private String mPkg;
        private int mUid;

        AonAppInfo() {
        }

        public String getPkg() {
            return this.mPkg;
        }

        public void setPkg(String str) {
            this.mPkg = str;
        }

        public int getUid() {
            return this.mUid;
        }

        public void setUid(int i) {
            this.mUid = i;
        }
    }

    public List<AonAppInfo> getAppInfos() {
        return this.mAppInfos;
    }
}
