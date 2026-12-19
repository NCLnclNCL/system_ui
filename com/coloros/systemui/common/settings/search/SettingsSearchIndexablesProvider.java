package com.coloros.systemui.common.settings.search;

import android.content.Context;
import android.database.Cursor;
import android.database.MatrixCursor;
import com.color.settingslib.provider.ColorSearchIndexablesContract;
import com.color.settingslib.provider.ColorSearchIndexablesProvider;
import com.coloros.common.util.LogUtil;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/* JADX INFO: loaded from: classes2.dex */
public class SettingsSearchIndexablesProvider extends ColorSearchIndexablesProvider {
    public static String SPECIAL_VARIABLE_DISABLE = "disable";
    public static String SPECIAL_VARIABLE_ENABLE = "enable";
    public static final String TAG = "SettingsSearchIndexablesProvider";

    @Override // android.content.ContentProvider
    public boolean onCreate() {
        return true;
    }

    @Override // com.color.settingslib.provider.ColorSearchIndexablesProvider
    public Cursor queryXmlResources(String[] strArr) {
        Context context = getContext();
        if (context == null) {
            return null;
        }
        MatrixCursor matrixCursor = new MatrixCursor(ColorSearchIndexablesContract.INDEXABLES_XML_RES_COLUMNS);
        int dataSize = SettingsSearchProxyManager.getInstance().getDataSize();
        for (int i = 0; i < dataSize; i++) {
            AbsSettingsSearchProxy proxy = SettingsSearchProxyManager.getInstance().getProxy(i);
            if (proxy.isEnable(context)) {
                Object[] objArr = new Object[ColorSearchIndexablesContract.INDEXABLES_XML_RES_COLUMNS.length];
                objArr[0] = Integer.valueOf(i + 1);
                objArr[1] = Integer.valueOf(proxy.getResData(i).xmlResId);
                objArr[2] = getArrayScreenTitle(context, proxy.getScreenTitle());
                objArr[3] = Integer.valueOf(proxy.getResData(i).iconResId);
                objArr[4] = proxy.getTargetAction();
                objArr[5] = context.getPackageName();
                objArr[6] = proxy.getTargetClass();
                matrixCursor.addRow(objArr);
            }
        }
        return matrixCursor;
    }

    @Override // com.color.settingslib.provider.ColorSearchIndexablesProvider
    public Cursor queryRawData(String[] strArr) {
        return new MatrixCursor(ColorSearchIndexablesContract.INDEXABLES_RAW_COLUMNS);
    }

    @Override // com.color.settingslib.provider.ColorSearchIndexablesProvider
    public Cursor queryNonIndexableKeys(String[] strArr) {
        LogUtil.normal(LogUtil.TAG_COMMON, TAG, "queryNonIndexableKeys!");
        final MatrixCursor matrixCursor = new MatrixCursor(ColorSearchIndexablesContract.NON_INDEXABLES_KEYS_COLUMNS);
        SettingsSearchProxyManager.getInstance().getProxies().forEach(new Consumer() { // from class: com.coloros.systemui.common.settings.search.-$$Lambda$SettingsSearchIndexablesProvider$K7S7aePaPKtHmVuLrWrKEkgjyR8
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                this.f$0.lambda$queryNonIndexableKeys$1$SettingsSearchIndexablesProvider(matrixCursor, (AbsSettingsSearchProxy) obj);
            }
        });
        return matrixCursor;
    }

    public /* synthetic */ void lambda$queryNonIndexableKeys$1$SettingsSearchIndexablesProvider(final MatrixCursor matrixCursor, AbsSettingsSearchProxy absSettingsSearchProxy) {
        Map<String, Boolean> keyMap = absSettingsSearchProxy.getKeyMap(getContext());
        if (keyMap == null) {
            return;
        }
        keyMap.forEach(new BiConsumer() { // from class: com.coloros.systemui.common.settings.search.-$$Lambda$SettingsSearchIndexablesProvider$oJmcgU6_1Fx5a1Gx9eEDaG1gU6I
            @Override // java.util.function.BiConsumer
            public final void accept(Object obj, Object obj2) {
                matrixCursor.addRow(new Object[]{SettingsSearchIndexablesProvider.getSpecialKey((String) obj, ((Boolean) obj2).booleanValue())});
            }
        });
    }

    private static String getArrayScreenTitle(Context context, int[] iArr) {
        StringBuilder sb = new StringBuilder();
        int length = iArr.length;
        for (int i = 0; i < length; i++) {
            sb.append(context.getString(iArr[i]));
            if (i != length - 1) {
                sb.append(";");
            }
        }
        return sb.toString();
    }

    private static String getSpecialKey(String str, boolean z) {
        StringBuilder sb = new StringBuilder(str);
        sb.append(";");
        sb.append(z ? SPECIAL_VARIABLE_ENABLE : SPECIAL_VARIABLE_DISABLE);
        return sb.toString();
    }
}
