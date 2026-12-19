package com.android.systemui;

import android.app.Notification;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Bundle;
import com.coloros.common.util.ResourceUtil;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.util.Map;
import java.util.function.Function;

/* JADX INFO: loaded from: classes2.dex */
public abstract class SystemUI implements SysUiServiceProvider {
    public Map<Class<?>, Object> mComponents;
    public Context mContext;

    public interface Injector extends Function<Context, SystemUI> {
    }

    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
    }

    protected void onBootCompleted() {
    }

    protected void onConfigurationChanged(Configuration configuration) {
    }

    public abstract void start();

    @Override // com.android.systemui.SysUiServiceProvider
    public <T> T getComponent(Class<T> cls) {
        Map<Class<?>, Object> map = this.mComponents;
        if (map != null) {
            return (T) map.get(cls);
        }
        return null;
    }

    public <T, C extends T> void putComponent(Class<T> cls, C c) {
        Map<Class<?>, Object> map = this.mComponents;
        if (map != null) {
            map.put(cls, c);
        }
    }

    public static void overrideNotificationAppName(Context context, Notification.Builder builder, boolean z) {
        String string;
        Bundle bundle = new Bundle();
        if (z) {
            string = context.getString(ResourceUtil.android_string_notification_app_name_system);
        } else {
            string = context.getString(ResourceUtil.android_string_notification_app_name_settings);
        }
        bundle.putString("android.substName", string);
        builder.addExtras(bundle);
    }
}
