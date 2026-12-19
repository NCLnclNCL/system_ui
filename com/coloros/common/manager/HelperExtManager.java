package com.coloros.common.manager;

import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class HelperExtManager implements IHelperExtManager {
    private Map<Class<?>, Object> mHelpers = new HashMap();
    private Map<Class<?>, Object> mExts = new HashMap();

    @Override // com.coloros.common.manager.IHelperExtManager
    public <T> T getHelper(Class<T> cls) {
        return (T) this.mHelpers.get(cls);
    }

    @Override // com.coloros.common.manager.IHelperExtManager
    public <T, C extends T> void addHelper(Class<T> cls, C c) {
        this.mHelpers.put(cls, c);
    }

    @Override // com.coloros.common.manager.IHelperExtManager
    public <T> void removeHelper(Class<T> cls) {
        this.mHelpers.remove(cls);
    }

    @Override // com.coloros.common.manager.IHelperExtManager
    public <T> T getExt(Class<T> cls) {
        return (T) this.mExts.get(cls);
    }

    @Override // com.coloros.common.manager.IHelperExtManager
    public <T, C extends T> void addExt(Class<T> cls, C c) {
        this.mExts.put(cls, c);
    }

    @Override // com.coloros.common.manager.IHelperExtManager
    public <T> void removeExt(Class<T> cls) {
        this.mExts.remove(cls);
    }

    public Map<Class<?>, Object> getHelpers() {
        return this.mHelpers;
    }

    public Map<Class<?>, Object> getExts() {
        return this.mExts;
    }
}
