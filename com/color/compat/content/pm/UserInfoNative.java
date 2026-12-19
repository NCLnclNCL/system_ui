package com.color.compat.content.pm;

import android.content.pm.UserInfo;
import android.os.UserHandle;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.content.pm.UserInfoWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class UserInfoNative {
    private static final String TAG = "UserInfoNative";
    private UserInfo mUserInfo;
    private UserInfoWrapper mUserInfoWrapper;

    public UserInfoNative(UserInfoWrapper userInfoWrapper) {
        try {
            if (VersionUtils.isQ()) {
                this.mUserInfoWrapper = userInfoWrapper;
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    public UserInfoNative(UserInfo userInfo) {
        try {
            if (VersionUtils.isQ()) {
                throw new UnSupportedApiVersionException();
            }
            if (VersionUtils.isL()) {
                this.mUserInfo = userInfo;
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 21)
    public int getId() {
        try {
            if (VersionUtils.isQ()) {
                if (this.mUserInfoWrapper != null) {
                    return this.mUserInfoWrapper.getId();
                }
                return -1;
            }
            if (VersionUtils.isL()) {
                if (this.mUserInfo != null) {
                    return this.mUserInfo.id;
                }
                return -1;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }

    @RequiresApi(api = 21)
    public UserHandle getUserHandle() {
        try {
            if (VersionUtils.isQ()) {
                if (this.mUserInfoWrapper != null) {
                    return this.mUserInfoWrapper.getUserHandle();
                }
                return null;
            }
            if (VersionUtils.isL()) {
                if (this.mUserInfo != null) {
                    return this.mUserInfo.getUserHandle();
                }
                return null;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return null;
        }
    }

    @RequiresApi(api = 29)
    public boolean isEnabled() {
        try {
            if (VersionUtils.isQ()) {
                if (this.mUserInfoWrapper != null) {
                    return this.mUserInfoWrapper.isEnabled();
                }
                return true;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return true;
        }
    }
}
