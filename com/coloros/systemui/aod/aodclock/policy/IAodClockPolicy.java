package com.coloros.systemui.aod.aodclock.policy;

/* JADX INFO: loaded from: classes2.dex */
public interface IAodClockPolicy {
    void hideClock();

    void performTimeUpdate();

    void setAodSuspendState();

    void updateAodDozeStateAndStart(int i);
}
