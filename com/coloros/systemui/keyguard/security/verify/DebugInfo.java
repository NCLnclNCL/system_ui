package com.coloros.systemui.keyguard.security.verify;

import android.os.HwBlob;
import android.os.HwParcel;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
public final class DebugInfo {
    public int arch;
    public int pid;
    public long ptr;

    public DebugInfo() {
        throw new RuntimeException("stub");
    }

    public final boolean equals(Object obj) {
        throw new RuntimeException("stub");
    }

    public final int hashCode() {
        throw new RuntimeException("stub");
    }

    public final String toString() {
        throw new RuntimeException("stub");
    }

    public final void readFromParcel(HwParcel hwParcel) {
        throw new RuntimeException("stub");
    }

    public static final ArrayList<DebugInfo> readVectorFromParcel(HwParcel hwParcel) {
        throw new RuntimeException("stub");
    }

    public final void readEmbeddedFromParcel(HwParcel hwParcel, HwBlob hwBlob, long j) {
        throw new RuntimeException("stub");
    }

    public final void writeToParcel(HwParcel hwParcel) {
        throw new RuntimeException("stub");
    }

    public static final void writeVectorToParcel(HwParcel hwParcel, ArrayList<DebugInfo> arrayList) {
        throw new RuntimeException("stub");
    }

    public final void writeEmbeddedToBlob(HwBlob hwBlob, long j) {
        throw new RuntimeException("stub");
    }

    public static final class Architecture {
        public static final int IS_32BIT = 2;
        public static final int IS_64BIT = 1;
        public static final int UNKNOWN = 0;

        public Architecture() {
            throw new RuntimeException("stub");
        }

        public static final String toString(int i) {
            throw new RuntimeException("stub");
        }

        public static final String dumpBitfield(int i) {
            throw new RuntimeException("stub");
        }
    }
}
