package com.coloros.common.manager;

/* JADX INFO: loaded from: classes2.dex */
public interface IComponentManager {
    <T, C extends T> void addComponent(Class<T> cls, C c);

    <T> T getComponent(Class<T> cls);

    <T> void removeComponent(Class<T> cls);
}
