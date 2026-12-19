package com.coloros.systemui.keyguard.wallpaper.pictorial;

import android.app.ActivityOptions;
import android.app.OppoActivityManager;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.net.Uri;
import android.os.RemoteException;
import android.os.SystemProperties;
import android.os.UserHandle;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.webkit.URLUtil;
import com.android.systemui.plugins.ActivityStarter;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.keyguard.util.FileUtils;
import com.coloros.systemui.keyguard.util.KeyguardUtils;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import com.coloros.systemui.keyguard.wallpaper.KeyguardWallpaperInfo;
import java.nio.charset.StandardCharsets;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import kotlin.UByte;

/* JADX INFO: loaded from: classes2.dex */
public class PictorialUtils {
    public static final String ACTION_MORE = "more";
    private static final String ACTION_SEE_PICTORIAL_DETAILS = "com.heytap.pictorial.intent.action.SEE_PICTORIAL_DETAILS";
    public static final int APK = 2;
    public static final String BROWSER_ANTI_SHIELDING_KEY = "I&hYT^Ec";
    private static final String BROWSER_EXTRA_PRIVATE_DATA = "privateData";
    private static final String BROWSER_PACKAGE_NAME = "com.android.browser";
    private static final String BROWSER_PACKAGE_NAME_NEW = "com.heytap.browser";
    private static final String BROWSER_PRIVATE_DATA_HEAD = "ColorOS";
    private static final String CHROME_PACKAGE_NAME = "com.android.chrome";
    public static final String CLICK_TYPE = "type";
    public static final String DEFAULT_BUTTON_COLOR = "#ffffffff";
    public static final int DEFAULT_BUTTON_SIZE = 10;
    public static final String DEFAULT_COLOR = "#e6ffffff";
    public static final int DEFAULT_TITLE_SIZE = 14;
    public static final int EXPOSURE_END_JUMP = 4;
    public static final int EXPOSURE_END_KEYGUARD_DONE = 5;
    public static final int EXPOSURE_END_SCREEN_OFF = 6;
    public static final int EXPOSURE_END_SLIDE = 1;
    private static final String FILE_URI = "fileUri";
    public static final int FINGERPRINT_UNLOCK = 2;
    private static final float HALF = 0.5f;
    private static final String IMAGE_ID = "imageId";
    public static final int INVALID = -1;
    public static final int LIGHT_SCREEN_STATE = 1;
    public static final int LINK_TYPE_FOR_DEEPLINK = 3;
    public static final int LINK_TYPE_FOR_QUICK_APP = 2;
    public static final int LINK_TYPE_FOR_WEBVIEW = 1;
    public static final int LINK_TYPE_INVALID = -1;
    public static final int LOCAL = 1;
    private static final int MAX_LOWER = 90;
    private static final int MAX_UPPER = 122;
    private static final int MIN_LOWER = 65;
    private static final int MIN_UPPER = 97;
    public static final int PICTORIAL = 0;
    public static final int SLIDE_SCREEN_STATE = 2;
    public static final int SLIDING_TYPE_R_TO_L = 1;
    public static final int SLIDING_UNLOCK = 1;
    private static final int SPECIAL_DENSITY_1520 = 1520;
    private static final int SPECIAL_DENSITY_320 = 320;
    public static final int STATUS_FAILED = 0;
    public static final int STATUS_SUCCESS = 1;
    private static final String TAG = "PictorialUtils";
    private static final String WEB_URL = "webUrl";
    private static StringBuilder sStringBuilder;

    public static boolean isENChar(char c) {
        if (c < 'A' || c > 'Z') {
            return c >= 'a' && c <= 'z';
        }
        return true;
    }

    public static boolean checkQuickOapsValid(Context context, String str) {
        return QuickAppRouter.checkOapsUriValid(context, str);
    }

    public static boolean isPictorialInstalled(Context context) {
        return KeyguardUtils.hasPackage(context, PictorialMediator.PICTORIAL_PACKAGE_NAME);
    }

    public static boolean isAdImage(PictorialWallpaperInfo pictorialWallpaperInfo) {
        return pictorialWallpaperInfo != null && (pictorialWallpaperInfo.getGroupType() == 1 || pictorialWallpaperInfo.getGroupType() == 2);
    }

    public static boolean isDynamicImage(PictorialWallpaperInfo pictorialWallpaperInfo) {
        return pictorialWallpaperInfo != null && pictorialWallpaperInfo.getGroupType() == 5;
    }

    public static boolean isImageCanRead(Context context, PictorialWallpaperInfo pictorialWallpaperInfo) {
        if (pictorialWallpaperInfo == null || context == null) {
            return false;
        }
        if (FileUtils.canRead(pictorialWallpaperInfo.getFilePath())) {
            return true;
        }
        try {
            return PictorialWallpaperInfo.getDrawableID(pictorialWallpaperInfo.getFilePath()) != -1;
        } catch (Resources.NotFoundException unused) {
            return false;
        }
    }

    public static Resources getPictorialResource(Context context) {
        Context remoteContext = KeyguardUtils.getRemoteContext(context, PictorialMediator.PICTORIAL_PACKAGE_NAME);
        if (remoteContext == null) {
            return null;
        }
        Resources resources = remoteContext.getResources();
        Configuration configuration = resources.getConfiguration();
        DisplayMetrics displayMetrics = resources.getDisplayMetrics();
        displayMetrics.widthPixels = KeyguardUtils.getKeyguardUtils(context).getRealScreenWidth();
        displayMetrics.heightPixels = KeyguardUtils.getKeyguardUtils(context).getRealScreenHeight();
        displayMetrics.noncompatWidthPixels = displayMetrics.widthPixels;
        displayMetrics.noncompatHeightPixels = displayMetrics.heightPixels;
        if (isSpecialScreen(displayMetrics)) {
            KgdLogUtil.normal(TAG, "no need to update resources for special realme screen");
            return resources;
        }
        resources.updateConfiguration(configuration, displayMetrics, null);
        return resources;
    }

    public static String getBrowserPackageName() {
        if (SystemProperties.get("persist.sys.oppo.region", "CN").equalsIgnoreCase("AU")) {
            return (SystemProperties.get("ro.oppo.operator", " ").equalsIgnoreCase("TELSTRA") || SystemProperties.get("ro.oppo.operator", " ").equalsIgnoreCase("VODAFONE")) ? CHROME_PACKAGE_NAME : BROWSER_PACKAGE_NAME_NEW;
        }
        return BROWSER_PACKAGE_NAME_NEW;
    }

    public static void seePictorialDetails(Context context, Intent intent, ActivityStarter activityStarter) {
        if (context == null || intent == null || activityStarter == null) {
            return;
        }
        intent.addFlags(268435456);
        if (ACTION_SEE_PICTORIAL_DETAILS.equals(intent.getAction())) {
            try {
                context.startActivityAsUser(intent, ActivityOptions.makeCustomAnimation(context, 0, 0).toBundle(), new UserHandle(-2));
                return;
            } catch (ActivityNotFoundException unused) {
                LogUtil.wraning(LogUtil.TAG_KEYGUARD, TAG, "seePictorialDetails. Fail to start pictorial details activity! intent = " + intent);
                return;
            }
        }
        activityStarter.startActivity(intent, true);
    }

    public static boolean checkPictorialDetailsIntent(Context context, Intent intent) {
        if (context == null) {
            LogUtil.wraning(LogUtil.TAG_KEYGUARD, TAG, "checkPictorialDetailsIntent context is null, return!");
            return false;
        }
        if (intent == null) {
            LogUtil.wraning(LogUtil.TAG_KEYGUARD, TAG, "checkPictorialDetailsIntent intent is null, return!");
            return false;
        }
        String dataString = intent.getDataString();
        if ("android.intent.action.VIEW".equals(intent.getAction())) {
            if (URLUtil.isNetworkUrl(dataString)) {
                intent.setAction(ACTION_SEE_PICTORIAL_DETAILS);
                if (context.getPackageManager().resolveActivity(intent, 65536) != null) {
                    return true;
                }
                intent.setAction("android.intent.action.VIEW");
                intent.putExtra(BROWSER_EXTRA_PRIVATE_DATA, encrypt(BROWSER_PRIVATE_DATA_HEAD + dataString, BROWSER_ANTI_SHIELDING_KEY));
                intent.setPackage(getBrowserPackageName());
            } else if (!TextUtils.isEmpty(dataString)) {
                intent.addCategory("android.intent.category.BROWSABLE");
            } else {
                KgdLogUtil.normal(TAG, "checkPictorialDetailsIntent. The data is null!");
                return false;
            }
        } else if (!TextUtils.isEmpty(dataString)) {
            intent.setAction("android.intent.action.VIEW");
            intent.addCategory("android.intent.category.BROWSABLE");
        }
        return !context.getPackageManager().queryIntentActivities(intent, 65536).isEmpty();
    }

    private static String encrypt(String str, String str2) {
        return (str == null || str2 == null) ? str : bytesToHexString(encryptBytes(str.getBytes(StandardCharsets.UTF_8), str2.getBytes(StandardCharsets.UTF_8)));
    }

    private static byte[] encryptBytes(byte[] bArr, byte[] bArr2) {
        try {
            SecretKey secretKeyGenerateSecret = SecretKeyFactory.getInstance("DES").generateSecret(new DESKeySpec(bArr2));
            Cipher cipher = Cipher.getInstance("DES");
            cipher.init(1, secretKeyGenerateSecret);
            return cipher.doFinal(bArr);
        } catch (Exception unused) {
            return bArr;
        }
    }

    public static String bytesToHexString(byte[] bArr) {
        StringBuilder sb = new StringBuilder("");
        if (bArr == null || bArr.length <= 0) {
            return null;
        }
        for (byte b : bArr) {
            String hexString = Integer.toHexString(b & UByte.MAX_VALUE);
            if (hexString.length() < 2) {
                sb.append(0);
            }
            sb.append(hexString);
        }
        return sb.toString();
    }

    public static void printWallInfo(String str, String str2, PictorialWallpaperInfo pictorialWallpaperInfo) {
        if (pictorialWallpaperInfo == null) {
            return;
        }
        StringBuilder sb = sStringBuilder;
        if (sb == null) {
            sStringBuilder = new StringBuilder();
        } else {
            sb.delete(0, sb.length());
        }
        sStringBuilder.append(str2);
        StringBuilder sb2 = sStringBuilder;
        sb2.append(" = ( ");
        sb2.append("imageID = " + pictorialWallpaperInfo.getImageId());
        sb2.append(", groupID = " + pictorialWallpaperInfo.getGroupId());
        sb2.append(", title = " + pictorialWallpaperInfo.getTextTitle());
        sb2.append(", content = " + pictorialWallpaperInfo.getTextContent());
        sb2.append(", type = " + pictorialWallpaperInfo.getGroupType());
        sb2.append(", webUrl = " + pictorialWallpaperInfo.getWebUrl());
        sb2.append(", deepLink = " + pictorialWallpaperInfo.getDeepLink());
        sb2.append(", instantAppLink = " + pictorialWallpaperInfo.getInstantAppLink());
        sb2.append(", clickText = " + pictorialWallpaperInfo.getClickText());
        sb2.append(", uri = " + pictorialWallpaperInfo.getFileUri());
        sStringBuilder.append(" )");
        KgdLogUtil.normal(TAG, sStringBuilder.toString());
    }

    public static void fitPictorialDetailsIntent(Context context, PictorialWallpaperInfo pictorialWallpaperInfo) {
        if (pictorialWallpaperInfo == null) {
            return;
        }
        if (checkQuickOapsValid(context, pictorialWallpaperInfo.getInstantAppLink())) {
            Intent intent = new Intent();
            intent.putExtra("type", 2);
            KgdLogUtil.normal(TAG, "-- open by quick app");
            pictorialWallpaperInfo.setClickDetailIntent(intent);
            return;
        }
        String deepLink = pictorialWallpaperInfo.getDeepLink();
        if (!TextUtils.isEmpty(deepLink)) {
            Intent intent2 = new Intent();
            intent2.setData(Uri.parse(deepLink));
            intent2.putExtra("type", 3);
            if (checkPictorialDetailsIntent(context, intent2)) {
                pictorialWallpaperInfo.setClickDetailIntent(intent2);
                return;
            }
        }
        String webUrl = pictorialWallpaperInfo.getWebUrl();
        if (TextUtils.isEmpty(webUrl)) {
            return;
        }
        Intent intent3 = new Intent("android.intent.action.VIEW");
        intent3.setData(Uri.parse(webUrl));
        intent3.putExtra(WEB_URL, webUrl);
        intent3.putExtra(IMAGE_ID, pictorialWallpaperInfo.getImageId());
        intent3.putExtra("type", 1);
        if (pictorialWallpaperInfo.getFileUri() != null) {
            intent3.putExtra(FILE_URI, pictorialWallpaperInfo.getFileUri().toSafeString());
        }
        if (checkPictorialDetailsIntent(context, intent3)) {
            pictorialWallpaperInfo.setClickDetailIntent(intent3);
        }
    }

    public static boolean isSameImage(PictorialWallpaperInfo pictorialWallpaperInfo, PictorialWallpaperInfo pictorialWallpaperInfo2) {
        if (pictorialWallpaperInfo == null || pictorialWallpaperInfo2 == null) {
            return false;
        }
        String groupId = pictorialWallpaperInfo.getGroupId();
        String imageId = pictorialWallpaperInfo.getImageId();
        return groupId != null && groupId.equals(pictorialWallpaperInfo2.getGroupId()) && imageId != null && imageId.equals(pictorialWallpaperInfo2.getImageId());
    }

    public static boolean isSameWallpaperInfo(KeyguardWallpaperInfo keyguardWallpaperInfo, KeyguardWallpaperInfo keyguardWallpaperInfo2) {
        if (keyguardWallpaperInfo == null || keyguardWallpaperInfo2 == null || keyguardWallpaperInfo.mType != keyguardWallpaperInfo2.mType) {
            return false;
        }
        if (keyguardWallpaperInfo.isPictorialType() && keyguardWallpaperInfo2.isPictorialType()) {
            return isSameImage((PictorialWallpaperInfo) keyguardWallpaperInfo, (PictorialWallpaperInfo) keyguardWallpaperInfo2);
        }
        return true;
    }

    public static int dp2px(Context context, int i) {
        return (int) ((i * context.getResources().getDisplayMetrics().density) + 0.5f);
    }

    public static boolean isChineseChar(char c) {
        return String.valueOf(c).matches("[一-龥]");
    }

    public static String getCurrentTopComponentName() {
        ComponentName topActivityComponentName;
        try {
            topActivityComponentName = new OppoActivityManager().getTopActivityComponentName();
        } catch (RemoteException e) {
            KgdLogUtil.normal(TAG, "Exception" + e.getMessage());
            topActivityComponentName = null;
        }
        if (topActivityComponentName != null) {
            return topActivityComponentName.flattenToString();
        }
        return null;
    }

    public static void openQuickApp(Context context, ActivityStarter activityStarter, PictorialWallpaperInfo pictorialWallpaperInfo, QuickAppRouter.QuickAppOpenCallback quickAppOpenCallback) {
        String instantAppLink;
        if (pictorialWallpaperInfo == null || (instantAppLink = pictorialWallpaperInfo.getInstantAppLink()) == null) {
            return;
        }
        QuickAppRouter.getInstance().startInstantOaps(context, activityStarter, instantAppLink, quickAppOpenCallback);
    }

    private static boolean isSpecialScreen(DisplayMetrics displayMetrics) {
        return RealmeFeatureOption.isRealme() && displayMetrics.densityDpi == 320 && displayMetrics.heightPixels == SPECIAL_DENSITY_1520;
    }
}
