package com.aiunit.aon.utils.core;

import android.os.Parcel;
import android.os.Parcelable;

/* JADX INFO: loaded from: classes.dex */
public class FaceInfo implements Parcelable {
    private static final String CHARSET_UTF8 = "UTF-8";
    public static final Parcelable.Creator<FaceInfo> CREATOR = new Parcelable.Creator<FaceInfo>() { // from class: com.aiunit.aon.utils.core.FaceInfo.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public FaceInfo createFromParcel(Parcel parcel) {
            return new FaceInfo(parcel.readInt(), parcel.readInt(), parcel.readFloat(), parcel.readFloat(), parcel.readFloat());
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public FaceInfo[] newArray(int i) {
            return new FaceInfo[i];
        }
    };
    private int mHeight;
    private float mPitch;
    private float mRoll;
    private int mWidth;
    private float mYaw;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public FaceInfo(int i, int i2, float f, float f2, float f3) {
        this.mWidth = i;
        this.mHeight = i2;
        this.mYaw = f;
        this.mPitch = f2;
        this.mRoll = f3;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(this.mWidth);
        parcel.writeInt(this.mHeight);
        parcel.writeFloat(this.mYaw);
        parcel.writeFloat(this.mPitch);
        parcel.writeFloat(this.mRoll);
    }

    public void readFromParcel(Parcel parcel) {
        this.mWidth = parcel.readInt();
        this.mHeight = parcel.readInt();
        this.mYaw = parcel.readFloat();
        this.mPitch = parcel.readInt();
        this.mRoll = parcel.readInt();
    }

    public int getmWidth() {
        return this.mWidth;
    }

    public void setmWidth(int i) {
        this.mWidth = i;
    }

    public int getmHeight() {
        return this.mHeight;
    }

    public void setmHeight(int i) {
        this.mHeight = i;
    }

    public float getmYaw() {
        return this.mYaw;
    }

    public void setmYaw(float f) {
        this.mYaw = f;
    }

    public float getmPitch() {
        return this.mPitch;
    }

    public void setmPitch(float f) {
        this.mPitch = f;
    }

    public float getmRoll() {
        return this.mRoll;
    }

    public void setmRoll(float f) {
        this.mRoll = f;
    }
}
