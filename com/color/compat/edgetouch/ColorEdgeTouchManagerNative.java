package com.color.compat.edgetouch;

import android.content.Context;
import androidx.annotation.RequiresApi;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class ColorEdgeTouchManagerNative {
    private static final String TAG = "ColorEdgeTouchManagerNative";
    private Object mColorEdgeTouchManager;

    private ColorEdgeTouchManagerNative(Object obj) {
        this.mColorEdgeTouchManager = null;
        this.mColorEdgeTouchManager = obj;
    }

    @RequiresApi(api = 29)
    public static ColorEdgeTouchManagerNative getInstance() throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                return new ColorEdgeTouchManagerNative(Class.forName("com.color.edgetouch.ColorEdgeTouchManager").getMethod("getInstance", new Class[0]).invoke(null, new Object[0]));
            }
            throw new UnSupportedApiVersionException("not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public boolean isSupport() throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                return ((Boolean) Class.forName("com.color.edgetouch.ColorEdgeTouchManager").getMethod("isSupport", new Class[0]).invoke(this.mColorEdgeTouchManager, new Object[0])).booleanValue();
            }
            throw new UnSupportedApiVersionException("not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public void setDefaultParam(Context context, List<String> list) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                Class.forName("com.color.edgetouch.ColorEdgeTouchManager").getMethod("setDefaultParam", Context.class, List.class).invoke(this.mColorEdgeTouchManager, context, list);
                return;
            }
            throw new UnSupportedApiVersionException("not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public boolean writeParam(Context context, String str, List<String> list) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                return ((Boolean) Class.forName("com.color.edgetouch.ColorEdgeTouchManager").getMethod("writeParam", Context.class, String.class, List.class).invoke(this.mColorEdgeTouchManager, context, str, list)).booleanValue();
            }
            throw new UnSupportedApiVersionException("not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }

    @RequiresApi(api = 29)
    public boolean resetDefaultParam(Context context) throws UnSupportedApiVersionException {
        try {
            if (VersionUtils.isQ()) {
                return ((Boolean) Class.forName("com.color.edgetouch.ColorEdgeTouchManager").getMethod("resetDefaultParam", Context.class).invoke(this.mColorEdgeTouchManager, context)).booleanValue();
            }
            throw new UnSupportedApiVersionException("not supported before Q");
        } catch (Throwable th) {
            throw new UnSupportedApiVersionException(th);
        }
    }
}
