package com.coloros.systemui.provider;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.net.Uri;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.coloros.systemui.provider.Cursor.GestureExclusionCursor;
import com.coloros.systemui.provider.Cursor.NavigationBarColorCursor;

/* JADX INFO: loaded from: classes2.dex */
public class SystemBarProvider extends ContentProvider {
    private static final String GESTURE_EXCLUSION_NAME = "gesture_exclusion";
    private static final int GESTURE_EXCLUSION_TYPE = 0;
    private static final String NAVIGATION_BAR_COLOR_NAME = "navigationbar";
    private static final int NAVIGATION_BAR_COLOR_TYPE = 1;
    private static final String PROVIDER_NAME = "com.oppo.systemui";
    private static final String TAG = "SystemBarProvider";
    private static final UriMatcher mUriMatcher = new UriMatcher(-1);

    @Override // android.content.ContentProvider
    public int delete(@NonNull Uri uri, @Nullable String str, @Nullable String[] strArr) {
        return 0;
    }

    @Override // android.content.ContentProvider
    @Nullable
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues contentValues) {
        return null;
    }

    @Override // android.content.ContentProvider
    public boolean onCreate() {
        return false;
    }

    @Override // android.content.ContentProvider
    public int update(@NonNull Uri uri, @Nullable ContentValues contentValues, @Nullable String str, @Nullable String[] strArr) {
        return 0;
    }

    static {
        mUriMatcher.addURI(PROVIDER_NAME, GESTURE_EXCLUSION_NAME, 0);
        mUriMatcher.addURI(PROVIDER_NAME, NAVIGATION_BAR_COLOR_NAME, 1);
    }

    @Override // android.content.ContentProvider
    @Nullable
    public Cursor query(@NonNull Uri uri, @Nullable String[] strArr, @Nullable String str, @Nullable String[] strArr2, @Nullable String str2) {
        if (mUriMatcher.match(uri) == 0) {
            return new GestureExclusionCursor(getContext());
        }
        if (mUriMatcher.match(uri) == 1) {
            return new NavigationBarColorCursor(getContext());
        }
        return null;
    }

    @Override // android.content.ContentProvider
    @Nullable
    public String getType(@NonNull Uri uri) {
        int iMatch = mUriMatcher.match(uri);
        if (iMatch == 0 || iMatch == 1) {
            return "vnd.android.cursor.dir/oppo.systemui";
        }
        return null;
    }
}
