package androidx.slice.compat;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.SystemClock;
import android.text.TextUtils;
import androidx.annotation.RequiresApi;
import androidx.annotation.RestrictTo;
import androidx.annotation.VisibleForTesting;
import androidx.collection.ArraySet;
import androidx.core.util.ObjectsCompat;
import androidx.slice.SliceSpec;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
@RequiresApi(19)
@RestrictTo({RestrictTo.Scope.LIBRARY})
public class CompatPinnedList {
    private static final long BOOT_THRESHOLD = 2000;
    private static final String LAST_BOOT = "last_boot";
    private static final String PIN_PREFIX = "pinned_";
    private static final String SPEC_NAME_PREFIX = "spec_names_";
    private static final String SPEC_REV_PREFIX = "spec_revs_";
    private final Context mContext;
    private final String mPrefsName;

    public CompatPinnedList(Context context, String str) {
        this.mContext = context;
        this.mPrefsName = str;
    }

    private SharedPreferences getPrefs() {
        SharedPreferences sharedPreferences = this.mContext.getSharedPreferences(this.mPrefsName, 0);
        long j = sharedPreferences.getLong(LAST_BOOT, 0L);
        long bootTime = getBootTime();
        if (Math.abs(j - bootTime) > BOOT_THRESHOLD) {
            sharedPreferences.edit().clear().putLong(LAST_BOOT, bootTime).apply();
        }
        return sharedPreferences;
    }

    public List<Uri> getPinnedSlices() {
        ArrayList arrayList = new ArrayList();
        for (String str : getPrefs().getAll().keySet()) {
            if (str.startsWith(PIN_PREFIX)) {
                Uri uri = Uri.parse(str.substring(7));
                if (!getPins(uri).isEmpty()) {
                    arrayList.add(uri);
                }
            }
        }
        return arrayList;
    }

    private Set<String> getPins(Uri uri) {
        return getPrefs().getStringSet(PIN_PREFIX + uri.toString(), new ArraySet());
    }

    public synchronized ArraySet<SliceSpec> getSpecs(Uri uri) {
        ArraySet<SliceSpec> arraySet = new ArraySet<>();
        SharedPreferences prefs = getPrefs();
        String string = prefs.getString(SPEC_NAME_PREFIX + uri.toString(), null);
        String string2 = prefs.getString(SPEC_REV_PREFIX + uri.toString(), null);
        if (!TextUtils.isEmpty(string) && !TextUtils.isEmpty(string2)) {
            String[] strArrSplit = string.split(NavigationBarInflaterView.BUTTON_SEPARATOR, -1);
            String[] strArrSplit2 = string2.split(NavigationBarInflaterView.BUTTON_SEPARATOR, -1);
            if (strArrSplit.length != strArrSplit2.length) {
                return new ArraySet<>();
            }
            for (int i = 0; i < strArrSplit.length; i++) {
                arraySet.add(new SliceSpec(strArrSplit[i], Integer.parseInt(strArrSplit2[i])));
            }
            return arraySet;
        }
        return new ArraySet<>();
    }

    private void setPins(Uri uri, Set<String> set) {
        getPrefs().edit().putStringSet(PIN_PREFIX + uri.toString(), set).apply();
    }

    private void setSpecs(Uri uri, ArraySet<SliceSpec> arraySet) {
        String[] strArr = new String[arraySet.size()];
        String[] strArr2 = new String[arraySet.size()];
        for (int i = 0; i < arraySet.size(); i++) {
            strArr[i] = arraySet.valueAt(i).getType();
            strArr2[i] = String.valueOf(arraySet.valueAt(i).getRevision());
        }
        getPrefs().edit().putString(SPEC_NAME_PREFIX + uri.toString(), TextUtils.join(NavigationBarInflaterView.BUTTON_SEPARATOR, strArr)).putString(SPEC_REV_PREFIX + uri.toString(), TextUtils.join(NavigationBarInflaterView.BUTTON_SEPARATOR, strArr2)).apply();
    }

    @VisibleForTesting
    protected long getBootTime() {
        return System.currentTimeMillis() - SystemClock.elapsedRealtime();
    }

    public synchronized boolean addPin(Uri uri, String str, Set<SliceSpec> set) {
        boolean zIsEmpty;
        Set<String> pins = getPins(uri);
        zIsEmpty = pins.isEmpty();
        pins.add(str);
        setPins(uri, pins);
        if (zIsEmpty) {
            setSpecs(uri, new ArraySet<>(set));
        } else {
            setSpecs(uri, mergeSpecs(getSpecs(uri), set));
        }
        return zIsEmpty;
    }

    public synchronized boolean removePin(Uri uri, String str) {
        Set<String> pins = getPins(uri);
        if (!pins.isEmpty() && pins.contains(str)) {
            pins.remove(str);
            setPins(uri, pins);
            setSpecs(uri, new ArraySet<>());
            return pins.size() == 0;
        }
        return false;
    }

    private static ArraySet<SliceSpec> mergeSpecs(ArraySet<SliceSpec> arraySet, Set<SliceSpec> set) {
        int i;
        int i2 = 0;
        while (i2 < arraySet.size()) {
            SliceSpec sliceSpecValueAt = arraySet.valueAt(i2);
            SliceSpec sliceSpecFindSpec = findSpec(set, sliceSpecValueAt.getType());
            if (sliceSpecFindSpec == null) {
                i = i2 - 1;
                arraySet.removeAt(i2);
            } else if (sliceSpecFindSpec.getRevision() < sliceSpecValueAt.getRevision()) {
                i = i2 - 1;
                arraySet.removeAt(i2);
                arraySet.add(sliceSpecFindSpec);
            } else {
                i = i2;
            }
            i2 = i + 1;
        }
        return arraySet;
    }

    private static SliceSpec findSpec(Set<SliceSpec> set, String str) {
        for (SliceSpec sliceSpec : set) {
            if (ObjectsCompat.equals(sliceSpec.getType(), str)) {
                return sliceSpec;
            }
        }
        return null;
    }
}
