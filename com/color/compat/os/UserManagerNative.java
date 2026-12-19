package com.color.compat.os;

import android.content.Context;
import android.content.pm.UserInfo;
import android.os.UserHandle;
import android.os.UserManager;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.compat.content.pm.UserInfoNative;
import com.color.inner.content.pm.UserInfoWrapper;
import com.color.inner.os.UserManagerWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class UserManagerNative {
    private static final String TAG = "UserManagerNative";

    private UserManagerNative() {
    }

    @RequiresApi(api = 29)
    public static List<UserInfoNative> getUsers(Context context) {
        try {
            if (VersionUtils.isQ()) {
                List users = UserManagerWrapper.getUsers(context);
                ArrayList arrayList = new ArrayList();
                Iterator it = users.iterator();
                while (it.hasNext()) {
                    arrayList.add(new UserInfoNative((UserInfoWrapper) it.next()));
                }
                return arrayList;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 29)
    public static boolean isUserIDExist(Context context, int i) {
        try {
            if (VersionUtils.isQ()) {
                return UserManagerWrapper.isUserIDExist(context, i);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return false;
        }
    }

    @RequiresApi(api = 29)
    public static UserInfoNative createUser(UserManager userManager, String str, int i) {
        try {
            if (VersionUtils.isQ()) {
                UserInfoWrapper userInfoWrapperCreateUser = UserManagerWrapper.createUser(userManager, str, i);
                if (userInfoWrapperCreateUser != null) {
                    return new UserInfoNative(userInfoWrapperCreateUser);
                }
                return null;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 21)
    public static UserInfoNative getUserInfo(UserManager userManager, int i) {
        try {
            if (VersionUtils.isQ()) {
                UserInfoWrapper userInfo = UserManagerWrapper.getUserInfo(userManager, i);
                if (userInfo != null) {
                    return new UserInfoNative(userInfo);
                }
                return null;
            }
            if (VersionUtils.isL()) {
                UserInfo userInfo2 = userManager.getUserInfo(i);
                if (userInfo2 != null) {
                    return new UserInfoNative(userInfo2);
                }
                return null;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 25)
    public static boolean isUserUnlockingOrUnlocked(Context context, UserHandle userHandle) {
        try {
            if (VersionUtils.isQ()) {
                return UserManagerWrapper.isUserUnlockingOrUnlocked(context, userHandle);
            }
            if (VersionUtils.isN_MR1()) {
                return ((UserManager) context.getSystemService("user")).isUserUnlockingOrUnlocked(userHandle);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return false;
        }
    }

    @RequiresApi(api = 29)
    public static boolean canShowMultiUserEntry(Context context) {
        try {
            if (VersionUtils.isQ()) {
                return UserManagerWrapper.canShowMultiUserEntry(context);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return false;
        }
    }

    @RequiresApi(api = 29)
    public static boolean canShowMultiUserEntry(Context context, int i) {
        try {
            if (VersionUtils.isQ()) {
                return UserManagerWrapper.canShowMultiUserEntry(context, i);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return false;
        }
    }
}
