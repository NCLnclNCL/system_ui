package com.heytap.instant.upgrade.util;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Environment;
import android.os.StatFs;
import android.support.v4.media.session.PlaybackStateCompat;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.view.WindowManager;
import com.coloros.systemui.keyguard.wallpaper.pictorial.PictorialWallpaperInfo;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.Locale;
import javax.xml.parsers.DocumentBuilderFactory;
import kotlin.UByte;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/* JADX INFO: loaded from: classes.dex */
public class Util {
    private static Context mAppContext;
    private static final char[] HEX_DIGITS = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'};
    private static Locale mLocale = null;
    private static String mRegion = null;
    private static final String MCS_HIDDEN_FILE_STORAGE_PATH = Environment.getExternalStorageDirectory().getPath() + File.separator + ".mcs";
    private static final String MCS_CONTROL_PULL_MSG_INFO_FILE_PATH = MCS_HIDDEN_FILE_STORAGE_PATH + File.separator + "mcs_msg.ini";

    public static String Utf8URLencode(String str) {
        StringBuffer stringBuffer = new StringBuffer();
        for (int i = 0; i < str.length(); i++) {
            char cCharAt = str.charAt(i);
            if (cCharAt < 0 || cCharAt > 255) {
                byte[] bytes = new byte[0];
                try {
                    bytes = Character.toString(cCharAt).getBytes("UTF-8");
                } catch (Exception unused) {
                }
                for (int i2 : bytes) {
                    if (i2 < 0) {
                        i2 += 256;
                    }
                    stringBuffer.append("%" + Integer.toHexString(i2).toUpperCase());
                }
            } else {
                stringBuffer.append(cCharAt);
            }
        }
        return stringBuffer.toString();
    }

    public static String formatSize(long j) {
        StringBuilder sb;
        String str;
        if (j < PlaybackStateCompat.ACTION_PLAY_FROM_MEDIA_ID) {
            sb = new StringBuilder();
            sb.append(String.valueOf(j));
            str = "B";
        } else if (j < PlaybackStateCompat.ACTION_SET_CAPTIONING_ENABLED) {
            sb = new StringBuilder();
            sb.append(new DecimalFormat("###0.##").format(j / 1024.0f));
            str = "KB";
        } else if (j < 1073741824) {
            sb = new StringBuilder();
            sb.append(new DecimalFormat("###0.##").format(j / 1048576.0f));
            str = "MB";
        } else {
            sb = new StringBuilder();
            sb.append(new DecimalFormat("#######0.##").format(j / 1.0737418E9f));
            str = "GB";
        }
        sb.append(str);
        return sb.toString();
    }

    public static Context getAppContext() {
        return mAppContext;
    }

    public static Drawable getAppIcon(Context context) {
        try {
            return context.getApplicationInfo().loadIcon(context.getPackageManager());
        } catch (Exception unused) {
            return null;
        }
    }

    public static String getAttributeValue(Node node, String str) {
        try {
            return ((Element) node).getAttribute(str);
        } catch (Exception unused) {
            return null;
        }
    }

    public static Node getChildNode(Node node, String str) {
        NodeList childNodes = node.getChildNodes();
        for (int i = 0; i < childNodes.getLength(); i++) {
            Node nodeItem = childNodes.item(i);
            if (nodeItem.getNodeName().equalsIgnoreCase(str)) {
                return nodeItem;
            }
        }
        return null;
    }

    public static String getDownloadDir(Context context) {
        return PrefUtil.getAppDir(context) + "/" + Constants.APK_DOWNLOAD_DIR;
    }

    public static String getDownloadPath(Context context) {
        return PrefUtil.getAppDir(context) + "/" + Constants.APK_DOWNLOAD_PATH;
    }

    private static String getLocalClientId() {
        String strLoadData = loadData(MCS_CONTROL_PULL_MSG_INFO_FILE_PATH);
        if (isNullOrEmpty(strLoadData)) {
            return null;
        }
        return getString(parseObject(strLoadData, (JSONObject) null), "clientId", "");
    }

    public static Locale getLocale(Context context) {
        if (mLocale == null) {
            try {
                mLocale = context.getResources().getConfiguration().locale;
            } catch (Throwable unused) {
            }
        }
        return mLocale;
    }

    public static String getMD5(File file) throws Throwable {
        FileInputStream fileInputStream;
        byte[] bArr = new byte[1024];
        InputStream inputStream = null;
        try {
            try {
                try {
                    fileInputStream = new FileInputStream(file);
                    try {
                        MessageDigest messageDigest = MessageDigest.getInstance("MD5");
                        while (true) {
                            int i = fileInputStream.read(bArr);
                            if (i <= 0) {
                                break;
                            }
                            messageDigest.update(bArr, 0, i);
                        }
                        String hexString = toHexString(messageDigest.digest());
                        try {
                            fileInputStream.close();
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                        return hexString;
                    } catch (Exception e2) {
                        e = e2;
                        LogUtil.debugMsg("getMd5Exception:" + e.getMessage());
                        if (fileInputStream != null) {
                            fileInputStream.close();
                        }
                        return null;
                    } catch (OutOfMemoryError e3) {
                        e = e3;
                        LogUtil.debugMsg("getMd5OutOfMemoryError:" + e.getMessage());
                        if (fileInputStream != null) {
                            fileInputStream.close();
                        }
                        return null;
                    }
                } catch (Exception e4) {
                    e = e4;
                    fileInputStream = null;
                } catch (OutOfMemoryError e5) {
                    e = e5;
                    fileInputStream = null;
                } catch (Throwable th) {
                    th = th;
                    if (0 != 0) {
                        try {
                            inputStream.close();
                        } catch (IOException e6) {
                            e6.printStackTrace();
                        }
                    }
                    throw th;
                }
            } catch (IOException e7) {
                e7.printStackTrace();
                return null;
            }
        } catch (Throwable th2) {
            th = th2;
        }
    }

    public static String getMD5(byte[] bArr) {
        try {
            byte[] bArrDigest = MessageDigest.getInstance("MD5").digest(bArr);
            StringBuffer stringBuffer = new StringBuffer();
            for (byte b : bArrDigest) {
                int i = b & UByte.MAX_VALUE;
                if (i < 16) {
                    stringBuffer.append("0");
                }
                stringBuffer.append(Integer.toHexString(i));
            }
            return stringBuffer.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return String.valueOf(Arrays.hashCode(bArr));
        }
    }

    public static String getNewApkFilePath(Context context) {
        return PrefUtil.getAppDir(context) + "/" + Constants.NEW_APK_FILE_PATH;
    }

    private static Object getObjectValue(JSONObject jSONObject, String str, Object obj) {
        if (jSONObject == null) {
            return obj;
        }
        try {
            return !jSONObject.isNull(str) ? jSONObject.get(str) : obj;
        } catch (Exception unused) {
            return obj;
        }
    }

    public static String getPackageName(Context context) {
        return "com.nearme.instant.platform";
    }

    public static String getPatchFileDownloadPath(Context context) {
        return PrefUtil.getAppDir(context) + "/" + Constants.PATCH_FILE_DOWNLOAD_PATH;
    }

    public static String getProductCode(Context context) {
        return "58";
    }

    public static String getRegion(Context context) {
        if (mRegion == null) {
            mRegion = reloadRegionValue(context);
            String str = mRegion;
            if (str == null || "".equals(str.trim())) {
                Locale locale = getLocale(context);
                if (locale != null) {
                    mRegion = locale.getCountry();
                }
                String str2 = mRegion;
                if (str2 == null || "".equals(str2.trim())) {
                    mRegion = "cn";
                }
            }
        }
        return mRegion;
    }

    public static long getSDCardAvailable() {
        StatFs statFs = new StatFs(new File(Environment.getExternalStorageDirectory().getPath()).getPath());
        return ((long) statFs.getBlockSize()) * ((long) statFs.getAvailableBlocks());
    }

    public static int getSDCardBlockSize() {
        return new StatFs(new File(Environment.getExternalStorageDirectory().getPath()).getPath()).getBlockSize();
    }

    public static String getScreenSize(Context context) {
        StringBuilder sb;
        int i;
        DisplayMetrics displayMetrics = new DisplayMetrics();
        ((WindowManager) context.getApplicationContext().getSystemService("window")).getDefaultDisplay().getMetrics(displayMetrics);
        if (displayMetrics.heightPixels > displayMetrics.widthPixels) {
            sb = new StringBuilder();
            sb.append(displayMetrics.heightPixels);
            sb.append("#");
            i = displayMetrics.widthPixels;
        } else {
            sb = new StringBuilder();
            sb.append(displayMetrics.widthPixels);
            sb.append("#");
            i = displayMetrics.heightPixels;
        }
        sb.append(i);
        return sb.toString();
    }

    private static String getString(JSONObject jSONObject, String str, String str2) {
        Object objectValue = getObjectValue(jSONObject, str, str2);
        return objectValue == null ? "" : objectValue.toString();
    }

    public static String getSystemLanguage() {
        return Locale.getDefault().getLanguage() + "_" + Locale.getDefault().getCountry();
    }

    private static String getSystemProperties(String str, String str2) {
        return (String) ReflectHelp.invokeStatic(ReflectHelp.getClassFromName("android.os.SystemProperties"), "get", new Class[]{String.class, String.class}, new Object[]{str, str2});
    }

    public static String getUTF8String(byte[] bArr) {
        return bArr == null ? "" : getUTF8String(bArr, 0, bArr.length);
    }

    public static String getUTF8String(byte[] bArr, int i, int i2) {
        if (bArr == null) {
            return "";
        }
        try {
            return new String(bArr, i, i2, "UTF-8");
        } catch (UnsupportedEncodingException unused) {
            return "";
        }
    }

    public static boolean hasEnoughMusicSpace() {
        return getSDCardAvailable() > ((long) (getSDCardBlockSize() * 3000));
    }

    public static boolean isDebug() {
        if (mAppContext == null) {
            return false;
        }
        return Constants.DEBUG;
    }

    public static boolean isDownloadFileExist(Context context) {
        File file = isDownloadPatchFile(context) ? new File(getPatchFileDownloadPath(context)) : new File(getDownloadPath(context));
        return file.exists() && file.length() > 0;
    }

    public static boolean isDownloadPatchFile(Context context) {
        return (TextUtils.isEmpty(PrefUtil.getPatchFileUrl(context)) || TextUtils.isEmpty(PrefUtil.getPatchFileMD5(context))) ? false : true;
    }

    public static boolean isEmpty(String str) {
        return TextUtils.isEmpty(str) || PictorialWallpaperInfo.NULL.equalsIgnoreCase(str);
    }

    private static boolean isExternalStorageMediaMounted() {
        try {
            if (Environment.getExternalStorageState() != null) {
                return Environment.getExternalStorageState().equals("mounted");
            }
            return false;
        } catch (Throwable th) {
            th.printStackTrace();
            return false;
        }
    }

    private static boolean isNullOrEmpty(String str) {
        if (str == null) {
            return true;
        }
        return "".equals(str.trim());
    }

    public static boolean isOversea(Context context) {
        return !"cn".equalsIgnoreCase(getRegion(context));
    }

    private static String loadData(String str) {
        StringBuilder file;
        if (!isExternalStorageMediaMounted() || (file = readFile(str, "utf-8")) == null) {
            return null;
        }
        return file.toString();
    }

    private static Object parse(String str, Object obj) {
        if (isNullOrEmpty(str)) {
            return obj;
        }
        try {
            return new JSONTokener(str).nextValue();
        } catch (JSONException unused) {
            return obj;
        }
    }

    public static int parseInt(String str) {
        if (TextUtils.isEmpty(str)) {
            return 0;
        }
        try {
            return Integer.parseInt(str);
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    public static long parseLong(String str) {
        if (TextUtils.isEmpty(str)) {
            return 0L;
        }
        try {
            return Long.parseLong(str);
        } catch (Exception e) {
            e.printStackTrace();
            return 0L;
        }
    }

    private static JSONObject parseObject(String str, JSONObject jSONObject) {
        Object obj = parse(str, jSONObject);
        return obj instanceof JSONObject ? (JSONObject) obj : jSONObject;
    }

    public static Element parseXmlStr(String str) {
        try {
            DocumentBuilderFactory documentBuilderFactoryNewInstance = DocumentBuilderFactory.newInstance();
            documentBuilderFactoryNewInstance.setCoalescing(true);
            return documentBuilderFactoryNewInstance.newDocumentBuilder().parse(new ByteArrayInputStream(str.toString().getBytes("utf-8"))).getDocumentElement();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static StringBuilder readFile(String str, String str2) throws Throwable {
        BufferedReader bufferedReader;
        File file = new File(str);
        StringBuilder sb = new StringBuilder("");
        if (!file.isFile()) {
            return null;
        }
        try {
            bufferedReader = new BufferedReader(new InputStreamReader(new FileInputStream(file), str2));
            while (true) {
                try {
                    String line = bufferedReader.readLine();
                    if (line == null) {
                        break;
                    }
                    if (!sb.toString().equals("")) {
                        sb.append("\r\n");
                    }
                    sb.append(line);
                } catch (IOException unused) {
                    if (bufferedReader != null) {
                        try {
                            bufferedReader.close();
                        } catch (IOException unused2) {
                        }
                    }
                    return sb;
                } catch (Throwable th) {
                    th = th;
                    if (bufferedReader != null) {
                        try {
                            bufferedReader.close();
                        } catch (IOException unused3) {
                        }
                    }
                    throw th;
                }
            }
        } catch (IOException unused4) {
            bufferedReader = null;
        } catch (Throwable th2) {
            th = th2;
            bufferedReader = null;
        }
        bufferedReader.close();
        return sb;
    }

    private static String reloadRegionValue(Context context) {
        if (context == null) {
            return "";
        }
        String phoneBrand = DeviceUtil.getPhoneBrand(context);
        String str = "CN";
        if (TextUtils.isEmpty(phoneBrand) || !phoneBrand.trim().equalsIgnoreCase(PropUtil.getBrandP())) {
            String systemProperties = getSystemProperties(PropUtil.getRegionProp(), "CN");
            if (!"oc".equalsIgnoreCase(systemProperties) || context.getPackageManager().hasSystemFeature(PropUtil.getSystemFeatureO())) {
                return systemProperties;
            }
        } else {
            String systemProperties2 = getSystemProperties("persist.sys.oem.region", "CN");
            if (!"OverSeas".equalsIgnoreCase(systemProperties2)) {
                return systemProperties2;
            }
            String country = context.getResources().getConfiguration().locale.getCountry();
            if ("CN".equalsIgnoreCase(country)) {
                country = "OC";
            }
            str = country;
        }
        return str;
    }

    public static void setAppContext(Context context) {
        mAppContext = context.getApplicationContext();
    }

    public static String toHexString(byte[] bArr) {
        StringBuilder sb = new StringBuilder(bArr.length * 2);
        for (int i = 0; i < bArr.length; i++) {
            sb.append(HEX_DIGITS[(bArr[i] & 240) >>> 4]);
            sb.append(HEX_DIGITS[bArr[i] & 15]);
        }
        return sb.toString();
    }
}
