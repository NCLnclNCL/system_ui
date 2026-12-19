package com.coloros.backup.sdk.v2.common.utils;

import android.content.pm.ApplicationInfo;
import android.os.Parcel;
import android.os.Parcelable;

/* JADX INFO: loaded from: classes2.dex */
public class ApplicationFileInfo implements Parcelable {
    public static final Parcelable.Creator<ApplicationFileInfo> CREATOR = new Parcelable.Creator<ApplicationFileInfo>() { // from class: com.coloros.backup.sdk.v2.common.utils.ApplicationFileInfo.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public ApplicationFileInfo createFromParcel(Parcel parcel) {
            return new ApplicationFileInfo(parcel);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public ApplicationFileInfo[] newArray(int i) {
            return new ApplicationFileInfo[i];
        }
    };
    public static final String LABLE_NAME = "lable_name";
    public static final String PACKAGE_NAME = "package_name";
    public static final String TAG = "ApplicationFileInfo";
    public static final int VERSION_1 = 1;
    public String mApkFileDest;
    public String mApkFileSrc;
    public ApplicationInfo mApplicationInfo;
    public String mBackupPath;
    public String mDataFileSplit;
    public String mDataFileSrc;
    public String mDataReplace;
    public String[] mExFolder;
    public String[] mExTargetFolder;
    public String mObbFolder;
    public String mPackageName;
    public long mSize;
    public int mVersion;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public ApplicationFileInfo() {
    }

    public ApplicationFileInfo(Parcel parcel) {
        this.mVersion = parcel.readInt();
        if (this.mVersion != 1) {
            return;
        }
        this.mPackageName = parcel.readString();
        this.mApkFileSrc = parcel.readString();
        this.mApkFileDest = parcel.readString();
        this.mDataFileSrc = parcel.readString();
        this.mDataFileSplit = parcel.readString();
        this.mDataReplace = parcel.readString();
        this.mObbFolder = parcel.readString();
        this.mExFolder = parcel.readStringArray();
        this.mExTargetFolder = parcel.readStringArray();
        this.mSize = parcel.readLong();
        this.mApplicationInfo = (ApplicationInfo) parcel.readParcelable(ApplicationInfo.class.getClassLoader());
        this.mBackupPath = parcel.readString();
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(1);
        parcel.writeString(this.mPackageName);
        parcel.writeString(this.mApkFileSrc);
        parcel.writeString(this.mApkFileDest);
        parcel.writeString(this.mDataFileSrc);
        parcel.writeString(this.mDataFileSplit);
        parcel.writeString(this.mDataReplace);
        parcel.writeString(this.mObbFolder);
        parcel.writeStringArray(this.mExFolder);
        parcel.writeStringArray(this.mExTargetFolder);
        parcel.writeLong(this.mSize);
        parcel.writeParcelable(this.mApplicationInfo, i);
        parcel.writeString(this.mBackupPath);
    }

    public String toString() {
        return "version=" + this.mVersion + "mPackageName=" + this.mPackageName + ", mApkFileSrc=" + this.mApkFileSrc + ", mApkFileDest=" + this.mApkFileDest + ", mDataFileSrc=" + this.mDataFileSrc + ", mDataFileSplit=" + this.mDataFileSplit + ", mDataReplace=" + this.mDataReplace + ", mExFolder=" + this.mExFolder + ", mObbFolder=" + this.mObbFolder + ", mApplicationInfo=" + this.mApplicationInfo + ", mBackupPath=" + this.mBackupPath;
    }
}
