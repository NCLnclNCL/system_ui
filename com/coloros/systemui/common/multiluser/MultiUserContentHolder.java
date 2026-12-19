package com.coloros.systemui.common.multiluser;

import android.content.Context;
import android.database.ContentObserver;
import android.net.Uri;
import java.lang.ref.WeakReference;

/* JADX INFO: loaded from: classes2.dex */
class MultiUserContentHolder {
    private final boolean mNotifyForDescendants;
    private final Uri mUri;
    private int mUserId = 0;
    private boolean mUserSet;
    private final WeakReference<Context> mWeakCtx;
    private final WeakReference<ContentObserver> mWeakObserver;

    MultiUserContentHolder(Context context, ContentObserver contentObserver, Uri uri, boolean z) {
        this.mWeakCtx = new WeakReference<>(context);
        this.mWeakObserver = new WeakReference<>(contentObserver);
        this.mUri = uri;
        this.mNotifyForDescendants = z;
    }

    void setUserId(int i) {
        this.mUserId = i;
        this.mUserSet = true;
    }

    void onUserSwitch() {
        if (this.mWeakCtx.get() == null || this.mWeakObserver.get() == null) {
            return;
        }
        Context context = this.mWeakCtx.get();
        ContentObserver contentObserver = this.mWeakObserver.get();
        context.getContentResolver().unregisterContentObserver(contentObserver);
        contentObserver.onChange(false);
        if (this.mUserSet) {
            context.getContentResolver().registerContentObserver(this.mUri, this.mNotifyForDescendants, contentObserver, this.mUserId);
        } else {
            context.getContentResolver().registerContentObserver(this.mUri, this.mNotifyForDescendants, contentObserver);
        }
    }

    boolean isTarget(ContentObserver contentObserver) {
        return this.mWeakObserver.get() == contentObserver;
    }
}
