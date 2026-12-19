package com.android.systemui.qs;

import android.content.Context;
import android.database.ContentObserver;
import android.os.Handler;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.ArraySet;
import com.android.internal.annotations.VisibleForTesting;
import com.android.systemui.Prefs;
import com.android.systemui.statusbar.phone.AutoTileManager;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import javax.inject.Inject;

/* JADX INFO: loaded from: classes2.dex */
public class AutoAddTracker {
    private static final String[][] CONVERT_PREFS = {new String[]{Prefs.Key.QS_HOTSPOT_ADDED, AutoTileManager.HOTSPOT}, new String[]{Prefs.Key.QS_DATA_SAVER_ADDED, AutoTileManager.SAVER}, new String[]{Prefs.Key.QS_INVERT_COLORS_ADDED, AutoTileManager.INVERSION}, new String[]{Prefs.Key.QS_WORK_ADDED, AutoTileManager.WORK}, new String[]{Prefs.Key.QS_NIGHTDISPLAY_ADDED, AutoTileManager.NIGHT}};
    private final Context mContext;

    @VisibleForTesting
    protected final ContentObserver mObserver = new ContentObserver(new Handler()) { // from class: com.android.systemui.qs.AutoAddTracker.1
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            AutoAddTracker.this.mAutoAdded.addAll(AutoAddTracker.this.getAdded());
        }
    };
    private final ArraySet<String> mAutoAdded = new ArraySet<>(getAdded());

    @Inject
    public AutoAddTracker(Context context) {
        this.mContext = context;
        for (String[] strArr : CONVERT_PREFS) {
            if (Prefs.getBoolean(context, strArr[0], false)) {
                setTileAdded(strArr[1]);
                Prefs.remove(context, strArr[0]);
            }
        }
        this.mContext.getContentResolver().registerContentObserver(Settings.Secure.getUriFor("qs_auto_tiles"), false, this.mObserver);
    }

    public boolean isAdded(String str) {
        return this.mAutoAdded.contains(str);
    }

    public void setTileAdded(String str) {
        if (this.mAutoAdded.add(str)) {
            saveTiles();
        }
    }

    public void setTileRemoved(String str) {
        if (this.mAutoAdded.remove(str)) {
            saveTiles();
        }
    }

    public void destroy() {
        this.mContext.getContentResolver().unregisterContentObserver(this.mObserver);
    }

    private void saveTiles() {
        Settings.Secure.putString(this.mContext.getContentResolver(), "qs_auto_tiles", TextUtils.join(NavigationBarInflaterView.BUTTON_SEPARATOR, this.mAutoAdded));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Collection<String> getAdded() {
        String string = Settings.Secure.getString(this.mContext.getContentResolver(), "qs_auto_tiles");
        if (string == null) {
            return Collections.emptyList();
        }
        return Arrays.asList(string.split(NavigationBarInflaterView.BUTTON_SEPARATOR));
    }
}
