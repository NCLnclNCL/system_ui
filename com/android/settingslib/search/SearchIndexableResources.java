package com.android.settingslib.search;

import java.util.Collection;

/* JADX INFO: loaded from: classes.dex */
public interface SearchIndexableResources {
    void addIndex(Class cls);

    Collection<Class> getProviderValues();
}
