package com.color.compat.content.res;

import android.content.res.Configuration;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.content.res.ConfigurationWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import com.coloros.reflect.RefClass;
import com.coloros.reflect.RefInt;
import com.coloros.reflect.RefObject;
import oppo.content.res.OppoExtraConfiguration;

/* JADX INFO: loaded from: classes2.dex */
public class ConfigurationNative {
    private static final String TAG = "ConfigurationNative";

    private static class ReflectInfo {
        private static Class<?> ConfigurationType = RefClass.load(ReflectInfo.class, (Class<?>) Configuration.class);
        private static Class<?> OppoExtraConfigurationType = RefClass.load(ReflectInfo.class, (Class<?>) OppoExtraConfiguration.class);
        private static RefInt mFlipFont;
        private static RefObject<OppoExtraConfiguration> mOppoExtraConfiguration;

        private ReflectInfo() {
        }
    }

    private ConfigurationNative() {
    }

    @RequiresApi(api = 25)
    public static int getFlipFont(Configuration configuration) {
        try {
            if (VersionUtils.isQ()) {
                return ConfigurationWrapper.getFlipFont(configuration);
            }
            if (VersionUtils.isN_MR1()) {
                return ReflectInfo.mFlipFont.getWithException(ReflectInfo.mOppoExtraConfiguration.getWithException(configuration));
            }
            throw new UnSupportedApiVersionException();
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }

    @RequiresApi(api = 29)
    public static int getThemeChanged(Configuration configuration) {
        try {
            return ConfigurationWrapper.getThemeChanged(configuration);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1;
        }
    }

    @RequiresApi(api = 29)
    public static void setThemeChanged(Configuration configuration, int i) {
        try {
            ConfigurationWrapper.setThemeChanged(configuration, i);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public static long getThemeChangedFlags(Configuration configuration) {
        try {
            return ConfigurationWrapper.getThemeChangedFlags(configuration);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1L;
        }
    }

    @RequiresApi(api = 29)
    public static void setThemeChangedFlags(Configuration configuration, long j) {
        try {
            ConfigurationWrapper.setThemeChangedFlags(configuration, j);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public static int getAccessibleChanged(Configuration configuration) {
        if (configuration == null) {
            return 0;
        }
        try {
            return ConfigurationWrapper.getAccessibleChanged(configuration);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return 0;
        }
    }

    @RequiresApi(api = 29)
    public static void setAccessibleChanged(Configuration configuration, int i) {
        try {
            ConfigurationWrapper.setAccessibleChanged(configuration, i);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    @RequiresApi(api = 29)
    public static long getUxIconConfig(Configuration configuration) {
        if (configuration == null) {
            return -1L;
        }
        try {
            return ConfigurationWrapper.getUxIconConfig(configuration);
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return -1L;
        }
    }

    @RequiresApi(api = 29)
    public static void setUxIconConfig(Configuration configuration, long j) {
        if (configuration != null) {
            try {
                ConfigurationWrapper.setUxIconConfig(configuration, j);
            } catch (Throwable th) {
                Log.e(TAG, th.toString());
            }
        }
    }
}
