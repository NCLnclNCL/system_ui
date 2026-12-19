package com.coloros.common.manager;

/* JADX INFO: loaded from: classes2.dex */
public interface IHelperExtManager {
    <T, C extends T> void addExt(Class<T> cls, C c);

    <T, C extends T> void addHelper(Class<T> cls, C c);

    <T> T getExt(Class<T> cls);

    <T> T getHelper(Class<T> cls);

    <T> void removeExt(Class<T> cls);

    <T> void removeHelper(Class<T> cls);
}
