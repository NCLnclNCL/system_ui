package com.coloros.customize.systemui.qs.tiles;

import android.content.Context;
import com.android.systemui.plugins.qs.QSTile;
import com.coloros.common.util.LogUtil;
import com.felicanetworks.felica.FelicaAdapter;
import com.felicanetworks.felicaextra.FelicaAdapterExtra;

/* JADX INFO: loaded from: classes2.dex */
public class ColorNfcTileFelicaEx {
    private static final String TAG = "ColorNfcTileFelicaEx";
    private static volatile ColorNfcTileFelicaEx sInstance;
    private Context mContext;
    private FelicaAdapterExtra mFelicaAdapterExtra;

    public static ColorNfcTileFelicaEx getInstance(Context context) {
        if (sInstance == null) {
            synchronized (ColorNfcTileFelicaEx.class) {
                if (sInstance == null) {
                    sInstance = new ColorNfcTileFelicaEx(context);
                }
            }
        }
        return sInstance;
    }

    private ColorNfcTileFelicaEx(Context context) {
        this.mContext = context;
    }

    private void initFelicaAdapterExtra() {
        try {
            this.mFelicaAdapterExtra = FelicaAdapterExtra.get(FelicaAdapter.getDefaultAdapter(this.mContext));
        } catch (Exception unused) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "initFelicaAdapterExtra Failed.");
        }
    }

    public void handleClick() {
        int adapterState;
        if (this.mFelicaAdapterExtra == null) {
            initFelicaAdapterExtra();
        }
        FelicaAdapterExtra felicaAdapterExtra = this.mFelicaAdapterExtra;
        if (felicaAdapterExtra == null || (adapterState = felicaAdapterExtra.getAdapterState()) == 1 || adapterState == 4) {
            return;
        }
        int adapterRwP2pState = this.mFelicaAdapterExtra.getAdapterRwP2pState();
        boolean rwP2pMode = false;
        if (adapterRwP2pState == 11) {
            rwP2pMode = this.mFelicaAdapterExtra.setRwP2pMode(true);
        } else if (adapterRwP2pState == 13) {
            rwP2pMode = this.mFelicaAdapterExtra.setRwP2pMode(false);
        }
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "handleClick state=" + adapterRwP2pState + " result=" + rwP2pMode);
    }

    public void handleUpdateState(QSTile.BooleanState booleanState) {
        if (this.mFelicaAdapterExtra == null) {
            initFelicaAdapterExtra();
        }
        FelicaAdapterExtra felicaAdapterExtra = this.mFelicaAdapterExtra;
        if (felicaAdapterExtra != null) {
            int adapterRwP2pState = felicaAdapterExtra.getAdapterRwP2pState();
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "handleUpdateState felicaState=" + adapterRwP2pState);
            int i = 0;
            boolean z = adapterRwP2pState == 13 || adapterRwP2pState == 12;
            int adapterState = this.mFelicaAdapterExtra.getAdapterState();
            boolean z2 = adapterState == 1 || adapterState == 4;
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "handleUpdateState locked=" + z2 + " lockState=" + adapterState);
            if (!z2) {
                i = z ? 2 : 1;
            }
            booleanState.state = i;
            booleanState.value = z;
        }
    }
}
