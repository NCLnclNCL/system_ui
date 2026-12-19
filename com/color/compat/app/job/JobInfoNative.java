package com.color.compat.app.job;

import android.app.job.JobInfo;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.app.job.JobInfoWrapper;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import com.coloros.reflect.MethodName;
import com.coloros.reflect.RefBoolean;
import com.coloros.reflect.RefClass;
import com.coloros.reflect.RefMethod;

/* JADX INFO: loaded from: classes2.dex */
public class JobInfoNative {
    private static final String TAG = "JobInfoNative";

    @RequiresApi(api = 29)
    public static int TYPE_PROTECT_FORE_FRAME = 0;

    @RequiresApi(api = 29)
    public static int TYPE_PROTECT_FORE_NET = 1;

    private JobInfoNative() {
    }

    private static class ReflectInfo {
        private static Class<?> TYPE = RefClass.load(ReflectInfo.class, (Class<?>) JobInfo.Builder.class);
        private static RefBoolean mRequiresBattIdle;

        @MethodName(params = {boolean.class, int.class})
        private static RefMethod<Void> setRequiresBattIdle;

        private ReflectInfo() {
        }
    }

    public static final class BuilderNative {
        private BuilderNative() {
        }

        @RequiresApi(api = 25)
        public static void setRequiresBattIdle(JobInfo.Builder builder, boolean z, int i) {
            try {
                if (VersionUtils.isQ()) {
                    JobInfoWrapper.BuilderWrapper.setRequiresBattIdle(builder, z, i);
                } else {
                    if (VersionUtils.isN_MR1()) {
                        ReflectInfo.setRequiresBattIdle.callWithException(builder, Boolean.valueOf(z), Integer.valueOf(i));
                        return;
                    }
                    throw new UnSupportedApiVersionException();
                }
            } catch (Throwable th) {
                Log.d(JobInfoNative.TAG, th.toString());
            }
        }

        @RequiresApi(api = 25)
        public static boolean getRequiresBattIdle(JobInfo.Builder builder) {
            try {
                if (VersionUtils.isQ()) {
                    return JobInfoWrapper.BuilderWrapper.getRequiresBattIdle(builder);
                }
                if (VersionUtils.isN_MR1()) {
                    return ReflectInfo.mRequiresBattIdle.getWithException(builder);
                }
                throw new UnSupportedApiVersionException();
            } catch (Throwable th) {
                Log.d(JobInfoNative.TAG, th.toString());
                return false;
            }
        }

        @RequiresApi(api = 29)
        public static void setColorJob(JobInfo.Builder builder, boolean z) {
            try {
                JobInfoWrapper.BuilderWrapper.setColorJob(builder, z);
            } catch (Throwable th) {
                Log.d(JobInfoNative.TAG, th.toString());
            }
        }

        @RequiresApi(api = 29)
        public static boolean getColorJob(JobInfo.Builder builder) {
            try {
                return JobInfoWrapper.BuilderWrapper.getColorJob(builder);
            } catch (Throwable th) {
                Log.d(JobInfoNative.TAG, th.toString());
                return false;
            }
        }

        @RequiresApi(api = 29)
        public static void setRequiresProtectFore(JobInfo.Builder builder, boolean z) {
            try {
                JobInfoWrapper.BuilderWrapper.setRequiresProtectFore(builder, z);
            } catch (Throwable th) {
                Log.d(JobInfoNative.TAG, th.toString());
            }
        }

        @RequiresApi(api = 29)
        public static void setRequiresProtectFore(JobInfo.Builder builder, boolean z, int i) {
            try {
                JobInfoWrapper.BuilderWrapper.setRequiresProtectFore(builder, z, i);
            } catch (Throwable th) {
                Log.d(JobInfoNative.TAG, th.toString());
            }
        }

        @RequiresApi(api = 29)
        public static boolean getRequiresProtectFore(JobInfo.Builder builder) {
            try {
                return JobInfoWrapper.BuilderWrapper.getRequiresProtectFore(builder);
            } catch (Throwable th) {
                Log.d(JobInfoNative.TAG, th.toString());
                return false;
            }
        }

        @RequiresApi(api = 29)
        public static void setHasCpuConstraint(JobInfo.Builder builder, boolean z) {
            try {
                JobInfoWrapper.BuilderWrapper.setHasCpuConstraint(builder, z);
            } catch (Throwable th) {
                Log.d(JobInfoNative.TAG, th.toString());
            }
        }

        @RequiresApi(api = 29)
        public static boolean getHasCpuConstraint(JobInfo.Builder builder) {
            try {
                return JobInfoWrapper.BuilderWrapper.getHasCpuConstraint(builder);
            } catch (Throwable th) {
                Log.d(JobInfoNative.TAG, th.toString());
                return false;
            }
        }

        @RequiresApi(api = 29)
        public static void setColorExtraStr(JobInfo.Builder builder, String str) {
            try {
                JobInfoWrapper.BuilderWrapper.setColorExtraStr(builder, str);
            } catch (Throwable th) {
                Log.d(JobInfoNative.TAG, th.toString());
            }
        }

        @RequiresApi(api = 29)
        public static String getColorExtraStr(JobInfo.Builder builder) {
            try {
                return JobInfoWrapper.BuilderWrapper.getColorExtraStr(builder);
            } catch (Throwable th) {
                Log.d(JobInfoNative.TAG, th.toString());
                return null;
            }
        }
    }
}
