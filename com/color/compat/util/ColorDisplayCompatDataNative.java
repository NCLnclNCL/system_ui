package com.color.compat.util;

import androidx.annotation.RequiresApi;
import com.color.util.ColorDisplayCompatData;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class ColorDisplayCompatDataNative {
    private static final String TAG = "ColorDisplayCompatDataNative";

    private ColorDisplayCompatDataNative() {
    }

    @RequiresApi(api = 29)
    public static List<String> getLocalCutoutDefaultList(ColorDisplayCompatData colorDisplayCompatData) throws UnSupportedApiVersionException {
        if (VersionUtils.isQ()) {
            try {
                return (List) colorDisplayCompatData.getClass().getMethod("getLocalCutoutDefaultList", new Class[0]).invoke(colorDisplayCompatData, new Object[0]);
            } catch (Throwable th) {
                throw new UnSupportedApiVersionException(th);
            }
        }
        throw new UnSupportedApiVersionException("Not supported before Q");
    }

    @RequiresApi(api = 29)
    public static List<String> getLocalCutoutShowList(ColorDisplayCompatData colorDisplayCompatData) throws UnSupportedApiVersionException {
        if (VersionUtils.isQ()) {
            try {
                return (List) colorDisplayCompatData.getClass().getMethod("getLocalCutoutShowList", new Class[0]).invoke(colorDisplayCompatData, new Object[0]);
            } catch (Throwable th) {
                throw new UnSupportedApiVersionException(th);
            }
        }
        throw new UnSupportedApiVersionException("Not supported before Q");
    }

    @RequiresApi(api = 29)
    public static List<String> getLocalCutoutHideList(ColorDisplayCompatData colorDisplayCompatData) throws UnSupportedApiVersionException {
        if (VersionUtils.isQ()) {
            try {
                return (List) colorDisplayCompatData.getClass().getMethod("getLocalCutoutHideList", new Class[0]).invoke(colorDisplayCompatData, new Object[0]);
            } catch (Throwable th) {
                throw new UnSupportedApiVersionException(th);
            }
        }
        throw new UnSupportedApiVersionException("Not supported before Q");
    }
}
