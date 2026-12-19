package com.color.compat.app;

import android.os.Bundle;
import androidx.annotation.RequiresApi;
import com.color.app.ColorAppInfo;
import com.color.util.UnSupportedApiVersionException;
import com.color.util.VersionUtils;

/* JADX INFO: loaded from: classes2.dex */
public class ColorAppInfoNative {

    @RequiresApi(api = 29)
    public int displayId;

    @RequiresApi(api = 29)
    public Bundle extension;

    @RequiresApi(api = 29)
    public boolean isRootActivity;

    @RequiresApi(api = 29)
    public String launchedFromPackage;

    @RequiresApi(api = 29)
    public int orientation;

    @RequiresApi(api = 29)
    public int userId;

    @RequiresApi(api = 29)
    public ColorAppInfoNative(ColorAppInfo colorAppInfo) throws UnSupportedApiVersionException {
        if (VersionUtils.isQ()) {
            try {
                Class<?> cls = colorAppInfo.getClass();
                this.displayId = cls.getField("displayId").getInt(colorAppInfo);
                this.orientation = cls.getField("orientation").getInt(colorAppInfo);
                this.userId = cls.getField("userId").getInt(colorAppInfo);
                this.launchedFromPackage = (String) cls.getField("launchedFromPackage").get(colorAppInfo);
                this.isRootActivity = cls.getField("isRootActivity").getBoolean(colorAppInfo);
                this.extension = (Bundle) cls.getField("extension").get(colorAppInfo);
                return;
            } catch (Throwable th) {
                throw new UnSupportedApiVersionException(th);
            }
        }
        throw new UnSupportedApiVersionException("not supported before Q");
    }
}
