package com.android.settingslib.drawer;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.drawable.Icon;
import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;
import android.os.UserHandle;
import android.text.TextUtils;
import android.util.Log;
import androidx.annotation.VisibleForTesting;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public class Tile implements Parcelable {
    private static final String TAG = "Tile";
    private ActivityInfo mActivityInfo;
    private final String mActivityName;
    private final String mActivityPackage;
    private String mCategory;
    private final Intent mIntent;

    @VisibleForTesting
    long mLastUpdateTime;
    private Bundle mMetaData;
    private CharSequence mSummaryOverride;
    public ArrayList<UserHandle> userHandle = new ArrayList<>();
    public static final Parcelable.Creator<Tile> CREATOR = new Parcelable.Creator<Tile>() { // from class: com.android.settingslib.drawer.Tile.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public Tile createFromParcel(Parcel parcel) {
            return new Tile(parcel);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public Tile[] newArray(int i) {
            return new Tile[i];
        }
    };
    public static final Comparator<Tile> TILE_COMPARATOR = new Comparator() { // from class: com.android.settingslib.drawer.-$$Lambda$Tile$5_ETnVHzVG6DF0RKPoy76eRI-QM
        @Override // java.util.Comparator
        public final int compare(Object obj, Object obj2) {
            return Tile.lambda$static$0((Tile) obj, (Tile) obj2);
        }
    };

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public Tile(ActivityInfo activityInfo, String str) {
        this.mActivityInfo = activityInfo;
        this.mActivityPackage = this.mActivityInfo.packageName;
        this.mActivityName = this.mActivityInfo.name;
        this.mMetaData = activityInfo.metaData;
        this.mCategory = str;
        this.mIntent = new Intent().setClassName(this.mActivityPackage, this.mActivityName);
    }

    Tile(Parcel parcel) {
        this.mActivityPackage = parcel.readString();
        this.mActivityName = parcel.readString();
        this.mIntent = new Intent().setClassName(this.mActivityPackage, this.mActivityName);
        int i = parcel.readInt();
        for (int i2 = 0; i2 < i; i2++) {
            this.userHandle.add((UserHandle) UserHandle.CREATOR.createFromParcel(parcel));
        }
        this.mCategory = parcel.readString();
        this.mMetaData = parcel.readBundle();
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeString(this.mActivityPackage);
        parcel.writeString(this.mActivityName);
        int size = this.userHandle.size();
        parcel.writeInt(size);
        for (int i2 = 0; i2 < size; i2++) {
            this.userHandle.get(i2).writeToParcel(parcel, i);
        }
        parcel.writeString(this.mCategory);
        parcel.writeBundle(this.mMetaData);
    }

    public int getId() {
        return Objects.hash(this.mActivityPackage, this.mActivityName);
    }

    public String getDescription() {
        return this.mActivityPackage + "/" + this.mActivityName;
    }

    public String getPackageName() {
        return this.mActivityPackage;
    }

    public Intent getIntent() {
        return this.mIntent;
    }

    public String getCategory() {
        return this.mCategory;
    }

    public void setCategory(String str) {
        this.mCategory = str;
    }

    public int getOrder() {
        if (hasOrder()) {
            return this.mMetaData.getInt(TileUtils.META_DATA_KEY_ORDER);
        }
        return 0;
    }

    public boolean hasOrder() {
        return this.mMetaData.containsKey(TileUtils.META_DATA_KEY_ORDER) && (this.mMetaData.get(TileUtils.META_DATA_KEY_ORDER) instanceof Integer);
    }

    public CharSequence getTitle(Context context) {
        String string;
        ensureMetadataNotStale(context);
        PackageManager packageManager = context.getPackageManager();
        if (!this.mMetaData.containsKey(TileUtils.META_DATA_PREFERENCE_TITLE)) {
            string = null;
        } else if (this.mMetaData.get(TileUtils.META_DATA_PREFERENCE_TITLE) instanceof Integer) {
            try {
                string = packageManager.getResourcesForApplication(this.mActivityPackage).getString(this.mMetaData.getInt(TileUtils.META_DATA_PREFERENCE_TITLE));
            } catch (PackageManager.NameNotFoundException | Resources.NotFoundException e) {
                Log.w(TAG, "Couldn't find info", e);
                string = null;
            }
        } else {
            string = this.mMetaData.getString(TileUtils.META_DATA_PREFERENCE_TITLE);
        }
        if (string != null) {
            return string;
        }
        ActivityInfo activityInfo = getActivityInfo(context);
        if (activityInfo == null) {
            return null;
        }
        return activityInfo.loadLabel(packageManager);
    }

    public void overrideSummary(CharSequence charSequence) {
        this.mSummaryOverride = charSequence;
    }

    public CharSequence getSummary(Context context) {
        CharSequence charSequence = this.mSummaryOverride;
        if (charSequence != null) {
            return charSequence;
        }
        ensureMetadataNotStale(context);
        PackageManager packageManager = context.getPackageManager();
        Bundle bundle = this.mMetaData;
        if (bundle == null || bundle.containsKey(TileUtils.META_DATA_PREFERENCE_SUMMARY_URI) || !this.mMetaData.containsKey(TileUtils.META_DATA_PREFERENCE_SUMMARY)) {
            return null;
        }
        if (this.mMetaData.get(TileUtils.META_DATA_PREFERENCE_SUMMARY) instanceof Integer) {
            try {
                return packageManager.getResourcesForApplication(this.mActivityPackage).getString(this.mMetaData.getInt(TileUtils.META_DATA_PREFERENCE_SUMMARY));
            } catch (PackageManager.NameNotFoundException | Resources.NotFoundException e) {
                Log.d(TAG, "Couldn't find info", e);
                return null;
            }
        }
        return this.mMetaData.getString(TileUtils.META_DATA_PREFERENCE_SUMMARY);
    }

    public void setMetaData(Bundle bundle) {
        this.mMetaData = bundle;
    }

    public Bundle getMetaData() {
        return this.mMetaData;
    }

    public String getKey(Context context) {
        if (!hasKey()) {
            return null;
        }
        ensureMetadataNotStale(context);
        if (this.mMetaData.get(TileUtils.META_DATA_PREFERENCE_KEYHINT) instanceof Integer) {
            return context.getResources().getString(this.mMetaData.getInt(TileUtils.META_DATA_PREFERENCE_KEYHINT));
        }
        return this.mMetaData.getString(TileUtils.META_DATA_PREFERENCE_KEYHINT);
    }

    public boolean hasKey() {
        Bundle bundle = this.mMetaData;
        return bundle != null && bundle.containsKey(TileUtils.META_DATA_PREFERENCE_KEYHINT);
    }

    public Icon getIcon(Context context) {
        Icon iconCreateWithResource = null;
        if (context != null && this.mMetaData != null) {
            ensureMetadataNotStale(context);
            ActivityInfo activityInfo = getActivityInfo(context);
            if (activityInfo == null) {
                Log.w(TAG, "Cannot find ActivityInfo for " + getDescription());
                return null;
            }
            int i = this.mMetaData.getInt(TileUtils.META_DATA_PREFERENCE_ICON);
            if (i == 0 && !this.mMetaData.containsKey(TileUtils.META_DATA_PREFERENCE_ICON_URI)) {
                i = activityInfo.icon;
            }
            if (i != 0) {
                iconCreateWithResource = Icon.createWithResource(activityInfo.packageName, i);
                if (isIconTintable(context)) {
                    TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(new int[]{android.R.attr.colorControlNormal});
                    int color2 = typedArrayObtainStyledAttributes.getColor(0, 0);
                    typedArrayObtainStyledAttributes.recycle();
                    iconCreateWithResource.setTint(color2);
                }
            }
        }
        return iconCreateWithResource;
    }

    public boolean isIconTintable(Context context) {
        ensureMetadataNotStale(context);
        Bundle bundle = this.mMetaData;
        if (bundle == null || !bundle.containsKey(TileUtils.META_DATA_PREFERENCE_ICON_TINTABLE)) {
            return false;
        }
        return this.mMetaData.getBoolean(TileUtils.META_DATA_PREFERENCE_ICON_TINTABLE);
    }

    private void ensureMetadataNotStale(Context context) {
        try {
            long j = context.getApplicationContext().getPackageManager().getPackageInfo(this.mActivityPackage, 128).lastUpdateTime;
            if (j == this.mLastUpdateTime) {
                return;
            }
            this.mActivityInfo = null;
            getActivityInfo(context);
            this.mLastUpdateTime = j;
        } catch (PackageManager.NameNotFoundException unused) {
            Log.d(TAG, "Can't find package, probably uninstalled.");
        }
    }

    private ActivityInfo getActivityInfo(Context context) {
        if (this.mActivityInfo == null) {
            PackageManager packageManager = context.getApplicationContext().getPackageManager();
            Intent className = new Intent().setClassName(this.mActivityPackage, this.mActivityName);
            List<ResolveInfo> listQueryIntentActivities = packageManager.queryIntentActivities(className, 128);
            if (listQueryIntentActivities != null && !listQueryIntentActivities.isEmpty()) {
                this.mActivityInfo = listQueryIntentActivities.get(0).activityInfo;
                this.mMetaData = this.mActivityInfo.metaData;
            } else {
                Log.e(TAG, "Cannot find package info for " + className.getComponent().flattenToString());
            }
        }
        return this.mActivityInfo;
    }

    public boolean isPrimaryProfileOnly() {
        Bundle bundle = this.mMetaData;
        String string = bundle != null ? bundle.getString(TileUtils.META_DATA_KEY_PROFILE) : TileUtils.PROFILE_ALL;
        if (string == null) {
            string = TileUtils.PROFILE_ALL;
        }
        return TextUtils.equals(string, TileUtils.PROFILE_PRIMARY);
    }

    static /* synthetic */ int lambda$static$0(Tile tile, Tile tile2) {
        return tile2.getOrder() - tile.getOrder();
    }
}
