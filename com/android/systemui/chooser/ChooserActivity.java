package com.android.systemui.chooser;

import android.app.Activity;
import android.os.Bundle;

/* JADX INFO: loaded from: classes2.dex */
public final class ChooserActivity extends Activity {
    private static final String TAG = "ChooserActivity";

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        ChooserHelper.onChoose(this);
        finish();
    }
}
