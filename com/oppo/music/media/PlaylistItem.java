package com.oppo.music.media;

import android.os.Parcel;
import android.os.Parcelable;

/* JADX INFO: loaded from: classes.dex */
public class PlaylistItem implements Parcelable {
    public static final Parcelable.Creator<PlaylistItem> CREATOR = new Parcelable.Creator<PlaylistItem>() { // from class: com.oppo.music.media.PlaylistItem.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public PlaylistItem createFromParcel(Parcel parcel) {
            return new PlaylistItem(parcel);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public PlaylistItem[] newArray(int i) {
            return new PlaylistItem[i];
        }
    };
    public static final int ITEM_TYPE_LOCAL = 0;
    public static final int ITEM_TYPE_REMOTE_BAIDU = 1;
    public static final int ITEM_TYPE_REMOTE_XIAMI = 2;
    public static final int ITEM_TYPE_UNKNOWN = -1;
    private static final String TAG = "PlaylistItem";
    public static final int UNKNOWN_ID = -1;
    private long mItemID;
    private int mItemType;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    private PlaylistItem() {
        this.mItemType = -1;
        this.mItemID = -1L;
    }

    public PlaylistItem(int i, long j) {
        this.mItemType = -1;
        this.mItemID = -1L;
        this.mItemType = i;
        this.mItemID = j;
    }

    public PlaylistItem(Parcel parcel) {
        this.mItemType = -1;
        this.mItemID = -1L;
        this.mItemType = parcel.readInt();
        this.mItemID = parcel.readLong();
    }

    public int getType() {
        return this.mItemType;
    }

    public boolean isOnline() {
        return this.mItemType > 0;
    }

    public long getID() {
        return this.mItemID;
    }

    public String dumpInfo() {
        return String.format("{mItemType=%s, mItemID=%s}", Integer.valueOf(this.mItemType), Long.valueOf(this.mItemID));
    }

    public boolean equals(Object obj) {
        if (obj != null && (obj instanceof PlaylistItem)) {
            PlaylistItem playlistItem = (PlaylistItem) obj;
            if (playlistItem.getType() == this.mItemType && playlistItem.getID() == this.mItemID) {
                return true;
            }
        }
        return false;
    }

    public String toString() {
        return dumpInfo();
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(this.mItemType);
        parcel.writeLong(this.mItemID);
    }
}
