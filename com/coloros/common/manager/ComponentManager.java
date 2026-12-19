package com.coloros.common.manager;

import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class ComponentManager implements IComponentManager {
    private Map<Class<?>, Object> mComponents = new HashMap();

    @Override // com.coloros.common.manager.IComponentManager
    public <T> T getComponent(Class<T> cls) {
        return (T) this.mComponents.get(cls);
    }

    @Override // com.coloros.common.manager.IComponentManager
    public <T, C extends T> void addComponent(Class<T> cls, C c) {
        this.mComponents.put(cls, c);
    }

    @Override // com.coloros.common.manager.IComponentManager
    public <T> void removeComponent(Class<T> cls) {
        this.mComponents.remove(cls);
    }

    public Map<Class<?>, Object> getComponents() {
        return this.mComponents;
    }
}
