package com.coloros.systemui.notification.smallApp;

import android.database.Cursor;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.util.Log;
import com.coloros.common.util.LogUtil;

/* JADX INFO: loaded from: classes2.dex */
public class SmallApp {
    public static final String BADGE = "badge";
    public static final String BANNER = "banner";
    public static final String CHANGEABLE_FOLD = "fold_user";
    public static final String CHANGEABLE_SHOW_ICON = "statusbar_user";
    public static final String DOT = "dot";
    public static final String FOLD = "fold";
    public static final String HIDEDETAIL = "hidedetail";
    public static final String ICON = "icon";
    public static final String LIGHT = "light";
    public static final String LOCKSCREEN = "lockscreen";
    public static final String NAME = "name";
    public static final String NOTIFY = "notify";
    public static final String PKG = "pkg";
    public static final String PRIORITY = "priority";
    public static final String RING = "ring";
    public static final String SHOW_ICON = "statusbar";
    public static final String STOW = "smart_fold";
    private static final String TAG = "Notification_SA";
    public static final String VIBRATE = "vibrate";
    private String mAppName;
    private boolean mBadge;
    private boolean mBanner;
    private boolean mChangeableFold;
    private boolean mChangeableShowIcon;
    private boolean mCircleBadge;
    private boolean mFold;
    private boolean mHideDetail;
    private byte[] mIcon;
    private boolean mLight;
    private boolean mLockScreen;
    private boolean mNotify;
    private String mPackageName;
    private boolean mPriority;
    private boolean mPropertiesOnOs6NotAvailable;
    private boolean mPropertiesOnOs7NotAvailable;
    private boolean mShowIcon;
    private boolean mSound;
    private int mStowOption = 0;
    private boolean mVibrate;

    public String getChannelName() {
        return "";
    }

    public String getPackageName() {
        return this.mPackageName;
    }

    public void setPackageName(String str) {
        this.mPackageName = str;
    }

    public String getAppName() {
        return this.mAppName;
    }

    public void setAppName(String str) {
        this.mAppName = str;
    }

    public byte[] getIcon() {
        return this.mIcon;
    }

    public void setIcon(byte[] bArr) {
        this.mIcon = bArr;
    }

    public boolean isNotify() {
        return this.mNotify;
    }

    public void setNotify(boolean z) {
        this.mNotify = z;
    }

    public boolean isLockScreen() {
        return this.mLockScreen;
    }

    public void setLockScreen(boolean z) {
        this.mLockScreen = z;
    }

    public boolean isHideDetail() {
        return this.mHideDetail;
    }

    public void setHideDetail(boolean z) {
        this.mHideDetail = z;
    }

    public boolean isBadge() {
        return this.mBadge;
    }

    public boolean isCircleBadge() {
        return this.mCircleBadge;
    }

    public void setCircleBadge(boolean z) {
        this.mCircleBadge = z;
    }

    public void setBadge(boolean z) {
        this.mBadge = z;
    }

    public boolean isBanner() {
        return this.mBanner;
    }

    public void setBanner(boolean z) {
        this.mBanner = z;
    }

    public boolean isSound() {
        return this.mSound;
    }

    public void setSound(boolean z) {
        this.mSound = z;
    }

    public boolean isVibrate() {
        return this.mVibrate;
    }

    public void setVibrate(boolean z) {
        this.mVibrate = z;
    }

    public boolean isPriprity() {
        return this.mPriority;
    }

    public void setPriprity(boolean z) {
        this.mPriority = z;
    }

    public boolean isLight() {
        return this.mLight;
    }

    public void setLight(boolean z) {
        this.mLight = z;
    }

    public void setShowIcon(boolean z) {
        this.mShowIcon = z;
    }

    public boolean isShowIcon() {
        return this.mShowIcon;
    }

    public void setFold(boolean z) {
        this.mFold = z;
    }

    public boolean isFold() {
        return this.mFold;
    }

    public boolean isChangeableFold() {
        return this.mChangeableFold;
    }

    public void setChangeableFold(boolean z) {
        this.mChangeableFold = z;
    }

    public boolean isChangeableShowIcon() {
        return this.mChangeableShowIcon;
    }

    public void setChangeableShowIcon(boolean z) {
        this.mChangeableShowIcon = z;
    }

    public int getStowOption() {
        return this.mStowOption;
    }

    public void setStowOption(int i) {
        this.mStowOption = i;
    }

    public int getLockscreenVisibility() {
        if (isLockScreen()) {
            return isHideDetail() ? 0 : 1;
        }
        return -1;
    }

    public void setPropertiesOnOs6NotAvailable(boolean z) {
        this.mPropertiesOnOs6NotAvailable = z;
    }

    public boolean isPropertiesOnOs6NotAvailable() {
        return this.mPropertiesOnOs6NotAvailable;
    }

    public void setPropertiesOnOs7NotAvailable(boolean z) {
        this.mPropertiesOnOs7NotAvailable = z;
    }

    public boolean isPropertiesOnOs7NotAvailable() {
        return this.mPropertiesOnOs7NotAvailable;
    }

    public static SmallApp createByCursor(Cursor cursor) {
        SmallApp smallApp = new SmallApp();
        smallApp.setPackageName(cursor.getString(cursor.getColumnIndex("pkg")));
        smallApp.setAppName(cursor.getString(cursor.getColumnIndex("name")));
        smallApp.setIcon(cursor.getBlob(cursor.getColumnIndex(ICON)));
        smallApp.setNotify(cursor.getInt(cursor.getColumnIndex(NOTIFY)) == 1);
        smallApp.setLockScreen(cursor.getInt(cursor.getColumnIndex(LOCKSCREEN)) == 1);
        smallApp.setHideDetail(cursor.getInt(cursor.getColumnIndex(HIDEDETAIL)) == 1);
        smallApp.setBadge(cursor.getInt(cursor.getColumnIndex(BADGE)) == 1);
        smallApp.setCircleBadge(cursor.getInt(cursor.getColumnIndex(DOT)) == 1);
        smallApp.setBanner(cursor.getInt(cursor.getColumnIndex("banner")) == 1);
        smallApp.setSound(cursor.getInt(cursor.getColumnIndex(RING)) == 1);
        smallApp.setVibrate(cursor.getInt(cursor.getColumnIndex(VIBRATE)) == 1);
        smallApp.setLight(cursor.getInt(cursor.getColumnIndex(LIGHT)) == 1);
        smallApp.setPriprity(cursor.getInt(cursor.getColumnIndex(PRIORITY)) == 1);
        if (cursor.getColumnIndex(SHOW_ICON) != -1) {
            smallApp.setShowIcon(cursor.getInt(cursor.getColumnIndex(SHOW_ICON)) == 1);
            smallApp.setChangeableShowIcon(cursor.getInt(cursor.getColumnIndex(CHANGEABLE_SHOW_ICON)) == 1);
            smallApp.setFold(cursor.getInt(cursor.getColumnIndex(FOLD)) == 1);
            smallApp.setChangeableFold(cursor.getInt(cursor.getColumnIndex(CHANGEABLE_FOLD)) == 1);
        } else {
            smallApp.setPropertiesOnOs6NotAvailable(true);
            if (LogUtil.sNormal) {
                Log.d(TAG, "createByCursor: the instant app engine is old->");
            }
        }
        if (cursor.getColumnIndex(STOW) != -1) {
            smallApp.setStowOption(cursor.getInt(cursor.getColumnIndex(STOW)));
            smallApp.setPropertiesOnOs7NotAvailable(false);
        } else {
            smallApp.setPropertiesOnOs7NotAvailable(true);
        }
        return smallApp;
    }

    public static Drawable getDrawable(SmallApp smallApp) {
        if (smallApp != null && smallApp.getIcon() != null) {
            try {
                return new BitmapDrawable(BitmapFactory.decodeByteArray(smallApp.getIcon(), 0, smallApp.getIcon().length));
            } catch (Exception e) {
                LogUtil.trace(LogUtil.TAG_COMMON, TAG, "getDrawable()--e:" + e.getMessage(), e);
            }
        }
        return null;
    }

    public String toString() {
        return "packageName:" + this.mPackageName + ",appName:" + this.mAppName + ",mNotify:" + this.mNotify + ",mLockScreen:" + this.mLockScreen + ",mHideDetail:" + this.mHideDetail + ",mBadge:" + this.mBadge + ",light:" + this.mLight + ",mBanner:" + this.mBanner + ",mSound:" + this.mSound + ",mVibrate:" + this.mVibrate + ",priority:" + this.mPriority + ",mCircleBadge:" + this.mCircleBadge + ",mShowIcon:" + this.mShowIcon + ",mChangeableShowIcon:" + this.mChangeableShowIcon + ",mFold:" + this.mFold + ",mChangeableFold:" + this.mChangeableFold + ",mStowOption:" + this.mStowOption;
    }
}
