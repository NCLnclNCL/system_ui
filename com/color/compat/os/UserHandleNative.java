package com.color.compat.os;

import android.os.UserHandle;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.os.UserHandleWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class UserHandleNative {

    @RequiresApi(api = 21)
    public static UserHandle CURRENT = null;

    @RequiresApi(api = 21)
    public static UserHandle OWNER = null;
    private static String TAG = "UserHandleNative";

    @RequiresApi(api = 28)
    public static int USER_ALL;

    @RequiresApi(api = 21)
    public static int USER_CURRENT;

    @RequiresApi(api = 24)
    public static int USER_SYSTEM;

    static {
        try {
            if (VersionUtils.isQ()) {
                OWNER = UserHandleWrapper.OWNER;
                USER_CURRENT = -2;
                USER_ALL = -1;
                CURRENT = UserHandleWrapper.CURRENT;
                USER_SYSTEM = 0;
                return;
            }
            if (VersionUtils.isL()) {
                if (VersionUtils.isP()) {
                    USER_ALL = -1;
                }
                if (VersionUtils.isN()) {
                    USER_SYSTEM = 0;
                }
                USER_CURRENT = -2;
                CURRENT = UserHandle.CURRENT;
                OWNER = UserHandle.OWNER;
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    private UserHandleNative() {
    }

    @RequiresApi(api = 21)
    public static int myUserId() {
        try {
            if (VersionUtils.isQ()) {
                return UserHandleWrapper.myUserId();
            }
            if (VersionUtils.isL()) {
                return UserHandle.myUserId();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }

    @RequiresApi(api = 28)
    public static int getIdentifier(UserHandle userHandle) {
        try {
            if (VersionUtils.isQ()) {
                return UserHandleWrapper.getIdentifier(userHandle);
            }
            if (VersionUtils.isP()) {
                return userHandle.getIdentifier();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }

    @RequiresApi(api = 28)
    public static int getUserId(int i) {
        try {
            if (VersionUtils.isQ()) {
                return UserHandleWrapper.getUserId(i);
            }
            if (VersionUtils.isP()) {
                return UserHandle.getUserId(i);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }

    @RequiresApi(api = 28)
    public static UserHandle createUserHandle(int i) {
        try {
            if (VersionUtils.isQ()) {
                return UserHandleWrapper.createUserHandle(i);
            }
            if (VersionUtils.isP()) {
                return new UserHandle(i);
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }
}
