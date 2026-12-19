package org.codeaurora.internal;

import android.os.Parcel;
import android.os.Parcelable;

/* JADX INFO: loaded from: classes3.dex */
public class Client implements Parcelable {
    public static final Parcelable.Creator<Client> CREATOR = new Parcelable.Creator() { // from class: org.codeaurora.internal.Client.1
        @Override // android.os.Parcelable.Creator
        public Client createFromParcel(Parcel parcel) {
            return new Client(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public Client[] newArray(int i) {
            return new Client[i];
        }
    };
    private static final String TAG = "Client";
    private INetworkCallback mCallback;
    private int mId;
    private String mPackageName;
    private int mUid;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public Client(int i, int i2, String str, INetworkCallback iNetworkCallback) {
        this.mId = i;
        this.mUid = i2;
        this.mPackageName = str;
        this.mCallback = iNetworkCallback;
    }

    public Client(Parcel parcel) {
        this.mId = parcel.readInt();
        this.mUid = parcel.readInt();
        this.mPackageName = parcel.readString();
        this.mCallback = INetworkCallback.Stub.asInterface(parcel.readStrongBinder());
    }

    public int getId() {
        return this.mId;
    }

    public int getUid() {
        return this.mUid;
    }

    public String getPackageName() {
        return this.mPackageName;
    }

    public INetworkCallback getCallback() {
        return this.mCallback;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(this.mId);
        parcel.writeInt(this.mUid);
        parcel.writeString(this.mPackageName);
        parcel.writeStrongInterface(this.mCallback);
    }

    public void readFromParcel(Parcel parcel) {
        this.mId = parcel.readInt();
        this.mUid = parcel.readInt();
        this.mPackageName = parcel.readString();
        this.mCallback = INetworkCallback.Stub.asInterface(parcel.readStrongBinder());
    }

    public String toString() {
        return "Client{mId=" + getId() + ", mUid=" + getUid() + ", mPackageName='" + getPackageName() + "', mCallback=" + getCallback() + '}';
    }
}
