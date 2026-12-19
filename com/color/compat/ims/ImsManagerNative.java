package com.color.compat.ims;

import android.content.Context;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.android.ims.ImsManager;
import com.color.inner.ims.ImsManagerWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/* JADX INFO: loaded from: classes2.dex */
public class ImsManagerNative {
    private static final String TAG = "ImsManagerNative";
    private Context mContext;
    private ImsManager mImsManager;
    private ImsManagerWrapper mImsManagerWrapper;

    @RequiresApi(api = 24)
    public ImsManagerNative(Context context, int i) {
        this.mImsManagerWrapper = null;
        this.mImsManager = null;
        this.mContext = context;
        try {
            if (VersionUtils.isQ()) {
                this.mImsManagerWrapper = new ImsManagerWrapper(context, i);
            } else {
                if (VersionUtils.isN()) {
                    this.mImsManager = new ImsManager(context, i);
                    return;
                }
                throw new UnSupportedApiVersionException();
            }
        } catch (Throwable th) {
            Log.e(TAG, "ImsManagerNative, " + th.toString());
        }
    }

    private ImsManagerNative(ImsManagerWrapper imsManagerWrapper) {
        this.mImsManagerWrapper = null;
        this.mImsManager = null;
        this.mImsManagerWrapper = imsManagerWrapper;
    }

    private ImsManagerNative(Context context, ImsManager imsManager) {
        this.mImsManagerWrapper = null;
        this.mImsManager = null;
        this.mContext = context;
        this.mImsManager = imsManager;
    }

    @RequiresApi(api = 24)
    public static ImsManagerNative getInstance(Context context, int i) {
        try {
            if (VersionUtils.isQ()) {
                return new ImsManagerNative(ImsManagerWrapper.getInstance(context, i));
            }
            if (VersionUtils.isN()) {
                return new ImsManagerNative(context, ImsManager.getInstance(context, i));
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, "getInstance, " + th.toString());
            return null;
        }
    }

    @RequiresApi(api = 29)
    public boolean isVtEnabledByUser() {
        try {
            if (VersionUtils.isQ()) {
                return this.mImsManagerWrapper.isVtEnabledByUser();
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, "isVtEnabledByUser, " + th.toString());
            return false;
        }
    }

    @RequiresApi(api = 24)
    public boolean isVtEnabledByPlatform() {
        Method imsMethod;
        try {
            if (VersionUtils.isQ()) {
                return this.mImsManagerWrapper.isVtEnabledByPlatform();
            }
            if (VersionUtils.isN()) {
                if (VersionUtils.isP()) {
                    imsMethod = getImsMethod("isVtEnabledByPlatform", new Class[0]);
                } else {
                    if (!VersionUtils.isO()) {
                        return ((Boolean) getImsMethod("isVtEnabledByPlatform", Context.class).invoke(this.mImsManager, this.mContext)).booleanValue();
                    }
                    imsMethod = getImsMethod("isVtEnabledByPlatformForSlot", new Class[0]);
                }
                Object objInvoke = invoke(this.mImsManager, imsMethod, new Object[0]);
                if (objInvoke != null) {
                    return ((Boolean) objInvoke).booleanValue();
                }
                return false;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, "isVtEnabledByPlatform, " + th.toString());
            return false;
        }
    }

    @RequiresApi(api = 24)
    public boolean isWfcEnabledByUser() {
        Method imsMethod;
        try {
            if (VersionUtils.isQ()) {
                return this.mImsManagerWrapper.isWfcEnabledByUser();
            }
            if (VersionUtils.isN()) {
                if (VersionUtils.isP()) {
                    imsMethod = getImsMethod("isWfcEnabledByUser", new Class[0]);
                } else {
                    if (!VersionUtils.isO()) {
                        return ((Boolean) getImsMethod("isWfcEnabledByUser", Context.class).invoke(this.mImsManager, this.mContext)).booleanValue();
                    }
                    imsMethod = getImsMethod("isWfcEnabledByUserForSlot", new Class[0]);
                }
                Object objInvoke = invoke(this.mImsManager, imsMethod, new Object[0]);
                if (objInvoke != null) {
                    return ((Boolean) objInvoke).booleanValue();
                }
                return false;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, "isWfcEnabledByUser, " + th.toString());
            return false;
        }
    }

    @RequiresApi(api = 24)
    public boolean isWfcEnabledByPlatform() {
        Method imsMethod;
        try {
            if (VersionUtils.isQ()) {
                return this.mImsManagerWrapper.isWfcEnabledByPlatform();
            }
            if (VersionUtils.isN()) {
                if (VersionUtils.isP()) {
                    imsMethod = getImsMethod("isWfcEnabledByPlatform", new Class[0]);
                } else {
                    if (!VersionUtils.isO()) {
                        return ((Boolean) getImsMethod("isWfcEnabledByPlatform", Context.class).invoke(this.mImsManager, this.mContext)).booleanValue();
                    }
                    imsMethod = getImsMethod("isWfcEnabledByPlatformForSlot", new Class[0]);
                }
                Object objInvoke = invoke(this.mImsManager, imsMethod, new Object[0]);
                if (objInvoke != null) {
                    return ((Boolean) objInvoke).booleanValue();
                }
                return false;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, "isWfcEnabledByPlatform, " + th.toString());
            return false;
        }
    }

    @RequiresApi(api = 24)
    public boolean isEnhanced4gLteModeSettingEnabledByUser() {
        Method imsMethod;
        try {
            if (VersionUtils.isQ()) {
                return this.mImsManagerWrapper.isEnhanced4gLteModeSettingEnabledByUser();
            }
            if (VersionUtils.isN()) {
                if (VersionUtils.isP()) {
                    imsMethod = getImsMethod("isEnhanced4gLteModeSettingEnabledByUser", new Class[0]);
                } else {
                    if (!VersionUtils.isO()) {
                        return ((Boolean) getImsMethod("isEnhanced4gLteModeSettingEnabledByUser", Context.class).invoke(this.mImsManager, this.mContext)).booleanValue();
                    }
                    imsMethod = getImsMethod("isEnhanced4gLteModeSettingEnabledByUserForSlot", new Class[0]);
                }
                Object objInvoke = invoke(this.mImsManager, imsMethod, new Object[0]);
                if (objInvoke != null) {
                    return ((Boolean) objInvoke).booleanValue();
                }
                return false;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, "isEnhanced4gLteModeSettingEnabledByUser, " + th.toString());
            return false;
        }
    }

    @RequiresApi(api = 24)
    public boolean isVolteEnabledByPlatform() {
        Method imsMethod;
        try {
            if (VersionUtils.isQ()) {
                return this.mImsManagerWrapper.isVolteEnabledByPlatform();
            }
            if (VersionUtils.isN()) {
                if (VersionUtils.isP()) {
                    imsMethod = getImsMethod("isVolteEnabledByPlatform", new Class[0]);
                } else {
                    if (!VersionUtils.isO()) {
                        return ((Boolean) getImsMethod("isVolteEnabledByPlatform", Context.class).invoke(this.mImsManager, this.mContext)).booleanValue();
                    }
                    imsMethod = getImsMethod("isVolteEnabledByPlatformForSlot", new Class[0]);
                }
                Object objInvoke = invoke(this.mImsManager, imsMethod, new Object[0]);
                if (objInvoke != null) {
                    return ((Boolean) objInvoke).booleanValue();
                }
                return false;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, "isVolteEnabledByPlatform, " + th.toString());
            return false;
        }
    }

    @RequiresApi(api = 24)
    public void setEnhanced4gLteModeSetting(boolean z) {
        Method imsMethod;
        try {
            if (VersionUtils.isQ()) {
                this.mImsManagerWrapper.setEnhanced4gLteModeSetting(z);
                return;
            }
            if (VersionUtils.isN()) {
                if (VersionUtils.isP()) {
                    imsMethod = getImsMethod("setEnhanced4gLteModeSetting", Boolean.TYPE);
                } else if (VersionUtils.isO()) {
                    imsMethod = getImsMethod("setEnhanced4gLteModeSettingForSlot", Boolean.TYPE);
                } else {
                    Method imsMethod2 = getImsMethod("setEnhanced4gLteModeSetting", Context.class, Boolean.TYPE);
                    imsMethod2.invoke(this.mImsManager, this.mContext, Boolean.valueOf(z));
                    imsMethod = imsMethod2;
                }
                invoke(this.mImsManager, imsMethod, Boolean.valueOf(z));
                return;
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, "setEnhanced4gLteModeSetting, " + th.toString());
        }
    }

    private Method getImsMethod(String str, Class<?>... clsArr) {
        return getMethod(ImsManager.class, str, clsArr);
    }

    private static Method getMethod(Class cls, String str, Class<?>... clsArr) {
        try {
            return cls.getDeclaredMethod(str, clsArr);
        } catch (NoSuchMethodException e) {
            Log.e(TAG, "getMethod" + str, e);
            return null;
        } catch (Exception e2) {
            Log.e(TAG, "getMethod" + str, e2);
            return null;
        }
    }

    private static Object invoke(Object obj, Method method, Object... objArr) {
        try {
            Object objInvoke = method.invoke(obj, objArr);
            if (objInvoke != null) {
                return objInvoke;
            }
            return null;
        } catch (IllegalAccessException e) {
            Log.e(TAG, "", e);
            return null;
        } catch (InvocationTargetException e2) {
            Log.e(TAG, "", e2);
            return null;
        } catch (Exception e3) {
            Log.e(TAG, "", e3);
            return null;
        }
    }
}
