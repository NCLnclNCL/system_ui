package com.coloros.systemui.common.receiver;

import android.content.Context;
import android.content.Intent;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.settings.others.ThemeBundleUtils;
import com.oppo.theme.OppoThirdPartUtil;

/* JADX INFO: loaded from: classes2.dex */
public class ThemeReceiver extends AbstractReceiver {
    private static final int ENABLE_LAUNCHER_APPLY_EFFECT_MASK = 256;
    private static final String THEME_APPLIED_FLAG = "theme_applied_flag";
    private static volatile ThemeReceiver sInstance;
    private volatile boolean mCurrentThemeBuildInColorOS;

    private ThemeReceiver() {
        addListener(new IReceiverListener() { // from class: com.coloros.systemui.common.receiver.-$$Lambda$ThemeReceiver$lsVG6RtFsqx7fbxwTcYbjwk97qM
            @Override // com.coloros.systemui.common.receiver.IReceiverListener
            public final void onReceive(Context context, Intent intent) {
                this.f$0.lambda$new$0$ThemeReceiver(context, intent);
            }
        });
        addListener(new IReceiverListener() { // from class: com.coloros.systemui.common.receiver.-$$Lambda$ThemeReceiver$pYkNwf478WoDfoidtY-FRA44G44
            @Override // com.coloros.systemui.common.receiver.IReceiverListener
            public final void onReceive(Context context, Intent intent) {
                ThemeBundleUtils.init(context);
            }
        });
    }

    public /* synthetic */ void lambda$new$0$ThemeReceiver(Context context, Intent intent) {
        init(context);
    }

    public static ThemeReceiver getInstance() {
        if (sInstance == null) {
            synchronized (ThemeReceiver.class) {
                if (sInstance == null) {
                    sInstance = new ThemeReceiver();
                }
            }
        }
        return sInstance;
    }

    @Override // com.coloros.systemui.common.receiver.AbstractReceiver
    protected void afterRegister(Context context) {
        super.afterRegister(context);
        init(context);
    }

    @Override // com.coloros.systemui.common.receiver.AbstractReceiver
    protected String[] getActions() {
        return new String[]{"oppo.intent.action.SKIN_CHANGED"};
    }

    private void init(Context context) {
        this.mCurrentThemeBuildInColorOS = getCurrentThemeBuildInColorOS(context);
    }

    private boolean getCurrentThemeBuildInColorOS(Context context) {
        try {
            int globalIntValue = MultiUserContentHelper.getGlobalIntValue(context, THEME_APPLIED_FLAG, 0);
            boolean defaultTheme = OppoThirdPartUtil.getDefaultTheme();
            boolean z = (globalIntValue & 256) == 256;
            LogUtil.normal(LogUtil.TAG_COMMON, this.TAG, "getCurrentThemeBuildInColorOS isDefaultTheme:" + defaultTheme + " isBuildInTheme:" + z + " themeAppliedFlag:" + globalIntValue);
            return defaultTheme || z;
        } catch (Throwable th) {
            LogUtil.normal(LogUtil.TAG_COMMON, this.TAG, "getCurrentThemeBuildInColorOS Throwable:" + th);
            return false;
        }
    }

    public boolean isCurrentThemeBuildInColorOS() {
        return this.mCurrentThemeBuildInColorOS;
    }
}
