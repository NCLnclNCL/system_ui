package org.codeaurora.internal;

import android.os.Parcel;
import android.os.Parcelable;

/* JADX INFO: loaded from: classes3.dex */
public class BearerAllocationStatus implements Parcelable {
    public static final int ALLOCATED = 1;
    public static final Parcelable.Creator<BearerAllocationStatus> CREATOR = new Parcelable.Creator() { // from class: org.codeaurora.internal.BearerAllocationStatus.1
        @Override // android.os.Parcelable.Creator
        public BearerAllocationStatus createFromParcel(Parcel parcel) {
            return new BearerAllocationStatus(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public BearerAllocationStatus[] newArray(int i) {
            return new BearerAllocationStatus[i];
        }
    };
    public static final int INVALID = -1;
    public static final int MMW_ALLOCATED = 2;
    public static final int NOT_ALLOCATED = 0;
    private static final String TAG = "BearerAllocationStatus";
    private int mValue;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public BearerAllocationStatus(int i) {
        this.mValue = i;
    }

    public BearerAllocationStatus(Parcel parcel) {
        this.mValue = parcel.readInt();
    }

    public int get() {
        return this.mValue;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(this.mValue);
    }

    public void readFromParcel(Parcel parcel) {
        this.mValue = parcel.readInt();
    }

    public String toString() {
        return "BearerAllocationStatus: " + get();
    }
}
