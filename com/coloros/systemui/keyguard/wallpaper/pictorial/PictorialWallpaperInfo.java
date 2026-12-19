package com.coloros.systemui.keyguard.wallpaper.pictorial;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import com.android.systemui.R;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.keyguard.wallpaper.GaussDrawable;
import com.coloros.systemui.keyguard.wallpaper.KeyguardWallpaperInfo;
import com.google.gson.ExclusionStrategy;
import com.google.gson.FieldAttributes;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class PictorialWallpaperInfo extends KeyguardWallpaperInfo {
    public static final String DEFINE_INVALID_PIC_ID = "-1";
    public static final int INVALID_ID = -1;
    public static final String NULL = "null";
    public static final int PICTORIAL_TYPE_AD = 1;
    public static final int PICTORIAL_TYPE_AD_INCREMENT = 2;
    public static final int PICTORIAL_TYPE_DYNAMIC = 5;
    public static final int PICTORIAL_TYPE_NORMAL = 0;
    public static final int PICTORIAL_TYPE_NORMAL_INCREMENT = 3;
    private static final String TAG = "PictorialKeyguardWallpaperInfo";
    private Intent mClickIntent;
    private String mClickText;
    private int mContentColor;
    private int mContentSize;
    private String mContentString;
    private String mCopyrightDesc;
    private String mDeepLink;
    private String mFilePath;
    private Uri mFileUri;
    private String mGroupId;
    private int mGroupType;
    private String mImageId;
    private String mInstantAppLink;
    private Drawable mMoreButtonBg;
    private int mMoreButtonBgRes;
    private int mMoreButtonColor;
    private int mMoreButtonMarginLeft;
    private Drawable mMoreButtonPressedBg;
    private int mMoreButtonPressedBgRes;
    private int mMoreButtonSize;
    private PictorialWallpaperInfo mNextWallPaper;
    private String mTitle;
    private int mTitleColor;
    private int mTitleSize;
    private GaussDrawable mWallpaperDrawable;
    private String mWebUrl;
    private WallpaperType mImageType = WallpaperType.IDLE;
    private Map<String, Object> mDataMap = new HashMap();

    public enum WallpaperType {
        IDLE,
        COVER,
        NEXT
    }

    public PictorialWallpaperInfo() {
        this.mType = 1;
    }

    public PictorialWallpaperInfo(PictorialWallpaperInfo pictorialWallpaperInfo) {
        this.mType = 1;
        copyToFrom(pictorialWallpaperInfo);
    }

    public void copyToFrom(PictorialWallpaperInfo pictorialWallpaperInfo) {
        setColor(Integer.valueOf(pictorialWallpaperInfo.getColor()));
        setImageId(pictorialWallpaperInfo.getImageId());
        setGroupId(pictorialWallpaperInfo.getGroupId());
        setGroupType(pictorialWallpaperInfo.getGroupType());
        setFileUri(pictorialWallpaperInfo.getFileUri());
        setClickText(pictorialWallpaperInfo.getClickText());
        setTextTitle(pictorialWallpaperInfo.getTextTitle());
        setTextContent(pictorialWallpaperInfo.getTextContent());
        setWebUrl(pictorialWallpaperInfo.getWebUrl());
        setDeepLink(pictorialWallpaperInfo.getDeepLink());
        setInstantAppLink(pictorialWallpaperInfo.getInstantAppLink());
        setFilePath(pictorialWallpaperInfo.getFilePath());
        setCopyrightDesc(pictorialWallpaperInfo.getCopyrightDesc());
        setTitleSize(pictorialWallpaperInfo.getTitleSize());
        setTitleColor(pictorialWallpaperInfo.getTitleColor());
        setContentSize(pictorialWallpaperInfo.getContentSize());
        setContentColor(pictorialWallpaperInfo.getContentColor());
        setMoreButtonSize(pictorialWallpaperInfo.getMoreButtonSize());
        setMoreButtonColor(pictorialWallpaperInfo.getMoreButtonColor());
        setMoreButtonBgRes(pictorialWallpaperInfo.getMoreButtonBgRes());
        setMoreButtonBg(pictorialWallpaperInfo.getMoreButtonBg());
        setMoreButtonBgRes(pictorialWallpaperInfo.getMoreButtonPressedBgRes());
        setMoreButtonPressedBg(pictorialWallpaperInfo.getMoreButtonPressedBg());
        setMoreButtonMarginLeft(pictorialWallpaperInfo.getMoreButtonMarginLeft());
        setNextWallpaper(pictorialWallpaperInfo.getPreloadWallpaper());
        setWallpaperDrawable(pictorialWallpaperInfo.getWallpaperDrawable());
        setClickDetailIntent(pictorialWallpaperInfo.getClickDetailIntent());
    }

    public String getGroupId() {
        return this.mGroupId;
    }

    public void setGroupId(String str) {
        this.mGroupId = str;
    }

    public String getImageId() {
        return this.mImageId;
    }

    public void setImageId(String str) {
        this.mImageId = str;
    }

    public int getGroupType() {
        return this.mGroupType;
    }

    public void setGroupType(int i) {
        this.mGroupType = i;
    }

    public Uri getFileUri() {
        return this.mFileUri;
    }

    public void setFileUri(Uri uri) {
        this.mFileUri = uri;
    }

    public String getWebUrl() {
        return this.mWebUrl;
    }

    public void setWebUrl(String str) {
        this.mWebUrl = str;
    }

    public String getDeepLink() {
        return this.mDeepLink;
    }

    public void setDeepLink(String str) {
        this.mDeepLink = str;
    }

    public String getInstantAppLink() {
        return this.mInstantAppLink;
    }

    public void setInstantAppLink(String str) {
        this.mInstantAppLink = str;
    }

    public String getClickText() {
        return this.mClickText;
    }

    public void setClickText(String str) {
        this.mClickText = str;
    }

    @Override // com.coloros.systemui.keyguard.wallpaper.KeyguardWallpaperInfo
    public String getFilePath() {
        return this.mFilePath;
    }

    public void setFilePath(String str) {
        this.mFilePath = str;
    }

    public void setTextTitle(String str) {
        this.mTitle = str;
    }

    public String getTextTitle() {
        return this.mTitle;
    }

    public void setTextContent(String str) {
        this.mContentString = str;
    }

    public String getTextContent() {
        return this.mContentString;
    }

    public int getTitleSize() {
        return this.mTitleSize;
    }

    public void setTitleSize(int i) {
        this.mTitleSize = i;
    }

    public int getTitleColor() {
        return this.mTitleColor;
    }

    public void setTitleColor(int i) {
        this.mTitleColor = i;
    }

    public int getContentSize() {
        return this.mContentSize;
    }

    public void setContentSize(int i) {
        this.mContentSize = i;
    }

    public int getContentColor() {
        return this.mContentColor;
    }

    public void setContentColor(int i) {
        this.mContentColor = i;
    }

    public int getMoreButtonBgRes() {
        return this.mMoreButtonBgRes;
    }

    public void setMoreButtonBgRes(int i) {
        this.mMoreButtonBgRes = i;
    }

    public int getMoreButtonPressedBgRes() {
        return this.mMoreButtonPressedBgRes;
    }

    public void setMoreButtonPressedBgRes(int i) {
        this.mMoreButtonPressedBgRes = i;
    }

    public Drawable getMoreButtonBg() {
        return this.mMoreButtonBg;
    }

    public void setMoreButtonBg(Drawable drawable) {
        this.mMoreButtonBg = drawable;
    }

    public Drawable getMoreButtonPressedBg() {
        return this.mMoreButtonPressedBg;
    }

    public void setMoreButtonPressedBg(Drawable drawable) {
        this.mMoreButtonPressedBg = drawable;
    }

    public int getMoreButtonSize() {
        return this.mMoreButtonSize;
    }

    public void setMoreButtonSize(int i) {
        this.mMoreButtonSize = i;
    }

    public int getMoreButtonColor() {
        return this.mMoreButtonColor;
    }

    public void setMoreButtonColor(int i) {
        this.mMoreButtonColor = i;
    }

    public int getMoreButtonMarginLeft() {
        return this.mMoreButtonMarginLeft;
    }

    public void setMoreButtonMarginLeft(int i) {
        this.mMoreButtonMarginLeft = i;
    }

    public void setWallpaperDrawable(GaussDrawable gaussDrawable) {
        this.mWallpaperDrawable = gaussDrawable;
    }

    public GaussDrawable getWallpaperDrawable() {
        return this.mWallpaperDrawable;
    }

    public void setClickDetailIntent(Intent intent) {
        this.mClickIntent = intent;
    }

    public Intent getClickDetailIntent() {
        return this.mClickIntent;
    }

    public boolean isAd() {
        return PictorialUtils.isAdImage(this);
    }

    public String getCopyrightDesc() {
        return this.mCopyrightDesc;
    }

    public void setCopyrightDesc(String str) {
        this.mCopyrightDesc = str;
    }

    public void setDataMap(Map<String, Object> map) {
        this.mDataMap = map;
    }

    public Map<String, Object> getDataMap() {
        return this.mDataMap;
    }

    public void setWallpaperType(WallpaperType wallpaperType) {
        this.mImageType = wallpaperType;
    }

    public WallpaperType getWallpaperType() {
        return this.mImageType;
    }

    public void setNextWallpaper(PictorialWallpaperInfo pictorialWallpaperInfo) {
        this.mNextWallPaper = pictorialWallpaperInfo;
    }

    public PictorialWallpaperInfo getPreloadWallpaper() {
        return this.mNextWallPaper;
    }

    public static int getDrawableID(String str) {
        if (str == null) {
            LogUtil.wraning(LogUtil.TAG_KEYGUARD, TAG, "getDrawableID path is null, why?");
            return -1;
        }
        if (str.startsWith("pictorial-inlay-resID:")) {
            try {
                return Integer.parseInt(str.replace("pictorial-inlay-resID:", ""));
            } catch (NumberFormatException unused) {
            }
        }
        return -1;
    }

    public void updateDrawable(Context context) {
        setMoreButtonBg(PictorialMediator.getPictorialDrawable(context, PictorialMediator.getInstance(context).getPictorialResources(), getMoreButtonBgRes(), R.drawable.kgd_pictorial_click_more_btn));
        setMoreButtonPressedBg(PictorialMediator.getPictorialDrawable(context, PictorialMediator.getInstance(context).getPictorialResources(), getMoreButtonPressedBgRes(), R.drawable.kgd_pictorial_click_more_btn));
    }

    public void copyWallpaperDrawable(PictorialWallpaperInfo pictorialWallpaperInfo) {
        if (pictorialWallpaperInfo == null || pictorialWallpaperInfo.getWallpaperDrawable() == null) {
            return;
        }
        setWallpaperDrawable((GaussDrawable) pictorialWallpaperInfo.getWallpaperDrawable().getConstantState().newDrawable().mutate());
    }

    public String toString() {
        String str;
        StringBuilder sb = new StringBuilder();
        sb.append("PictorialWallpaperInfo { mImageId='");
        sb.append(this.mImageId);
        sb.append('\'');
        sb.append(", mGroupId='");
        sb.append(this.mGroupId);
        sb.append('\'');
        sb.append(", mGroupType=");
        sb.append(this.mGroupType);
        sb.append(", mFileUri=");
        sb.append(this.mFileUri);
        sb.append(", mFilePath='");
        sb.append(this.mFilePath);
        sb.append('\'');
        sb.append(", mTitle='");
        sb.append(this.mTitle);
        sb.append('\'');
        sb.append(", mContentString='");
        sb.append(this.mContentString);
        sb.append('\'');
        sb.append(", mWebUrl='");
        sb.append(this.mWebUrl);
        sb.append('\'');
        sb.append(", mDeepLink='");
        sb.append(this.mDeepLink);
        sb.append('\'');
        sb.append(", mInstantAppLink='");
        sb.append(this.mInstantAppLink);
        sb.append('\'');
        sb.append(", mClickText='");
        sb.append(this.mClickText);
        sb.append('\'');
        sb.append(", mCopyrightDesc='");
        sb.append(this.mCopyrightDesc);
        sb.append('\'');
        sb.append(", mClickIntent=");
        sb.append(this.mClickIntent);
        sb.append(", mTitleSize=");
        sb.append(this.mTitleSize);
        sb.append(", mTitleColor=");
        sb.append(this.mTitleColor);
        sb.append(", mContentSize=");
        sb.append(this.mContentSize);
        sb.append(", mContentColor=");
        sb.append(this.mContentColor);
        sb.append(", mMoreButtonBgRes=");
        sb.append(this.mMoreButtonBgRes);
        sb.append(", mMoreButtonPressedBgRes=");
        sb.append(this.mMoreButtonPressedBgRes);
        sb.append(", mMoreButtonBg=");
        sb.append(this.mMoreButtonBg != null);
        sb.append(", mMoreButtonPressedBg=");
        sb.append(this.mMoreButtonPressedBg != null);
        sb.append(", mWallpaperDrawable=");
        sb.append(this.mWallpaperDrawable != null);
        sb.append(", mMoreButtonSize=");
        sb.append(this.mMoreButtonSize);
        sb.append(", mMoreButtonColor=");
        sb.append(this.mMoreButtonColor);
        sb.append(", mMoreButtonMarginLeft=");
        sb.append(this.mMoreButtonMarginLeft);
        sb.append(", mImageType=");
        sb.append(this.mImageType);
        sb.append(", mNextWallpaperImageId='");
        if (this.mNextWallPaper != null) {
            str = this.mNextWallPaper.getImageId() + ", " + this.mNextWallPaper.getTextContent();
        } else {
            str = NULL;
        }
        sb.append(str);
        sb.append('\'');
        sb.append('}');
        return sb.toString();
    }

    public static class UriSerializer implements JsonSerializer<Uri> {
        @Override // com.google.gson.JsonSerializer
        public JsonElement serialize(Uri uri, Type type, JsonSerializationContext jsonSerializationContext) {
            return new JsonPrimitive(uri.toSafeString());
        }
    }

    public static class UriDeserializer implements JsonDeserializer<Uri> {
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // com.google.gson.JsonDeserializer
        public Uri deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            return Uri.parse(jsonElement.getAsString());
        }
    }

    public static class SkipStrategy implements ExclusionStrategy {
        @Override // com.google.gson.ExclusionStrategy
        public boolean shouldSkipField(FieldAttributes fieldAttributes) {
            return fieldAttributes.getName().equals("mIntent") || fieldAttributes.getName().equals("mMoreButtonBg") || fieldAttributes.getName().equals("mMoreButtonPressedBg") || fieldAttributes.getName().equals("mIsNeedUpdateView") || fieldAttributes.getName().equals("mWallpaperDrawable") || fieldAttributes.getName().equals("mContentVisibility");
        }

        @Override // com.google.gson.ExclusionStrategy
        public boolean shouldSkipClass(Class<?> cls) {
            return GaussDrawable.class == cls || Drawable.class == cls || Intent.class == cls;
        }
    }
}
