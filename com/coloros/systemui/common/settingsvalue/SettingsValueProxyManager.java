package com.coloros.systemui.common.settingsvalue;

import android.app.ActivityManager;
import android.content.Context;
import android.util.ArraySet;
import androidx.annotation.NonNull;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.airview.AirViewSettingsValueProxy;
import com.coloros.systemui.common.multiluser.IMultiUserListener;
import com.coloros.systemui.common.multiluser.MultiUserContentHelper;
import com.coloros.systemui.common.multiluser.MultiUserManager;
import com.coloros.systemui.edgepanel.EdgePanelSettingsValueProxy;
import com.coloros.systemui.gesture.GestureSettingsValueProxy;
import com.coloros.systemui.keyguard.settingsvalue.ClockSettingsValueProxy;
import com.coloros.systemui.keyguard.settingsvalue.FaceUnlockSettingsValueProxy;
import com.coloros.systemui.notification.aon.AonAppListSettingsValueProxy;
import com.coloros.systemui.notification.aon.AonEnableSettingsValueProxy;
import com.coloros.systemui.notification.danmaku.settings.DanmakuSettingsValueProxy;
import com.coloros.systemui.notification.envelope.proxy.EnvelopeSettingsValueProxy;
import com.coloros.systemui.notification.proxy.NotificationSettingsValueProxy;
import com.coloros.systemui.qs.util.QsSettingsValueProxy;
import com.coloros.systemui.stackdivider.proxy.SplitScreenSettingsValueProxy;
import com.coloros.systemui.statusbar.utils.StatusBarSettingsValueProxy;
import com.coloros.systemui.volume.VolumeSettingsValueProxy;
import java.lang.ref.WeakReference;
import java.util.Set;
import java.util.function.Consumer;

/* JADX INFO: loaded from: classes2.dex */
public class SettingsValueProxyManager {
    private static final String TAG = "SettingsValueProxyManager";
    private static volatile SettingsValueProxyManager sInstance;
    private WeakReference<Context> mWeakCtx;
    private final Set<AbsSettingsValueProxy> mProxies = new ArraySet();
    private final IMultiUserListener mListener = new IMultiUserListener() { // from class: com.coloros.systemui.common.settingsvalue.SettingsValueProxyManager.1
        @Override // com.coloros.systemui.common.multiluser.IMultiUserListener
        public void onSwitched(int i) {
            if (SettingsValueProxyManager.this.mWeakCtx == null || SettingsValueProxyManager.this.mWeakCtx.get() == null || ActivityManager.getCurrentUser() == 0) {
                return;
            }
            SettingsValueProxyManager settingsValueProxyManager = SettingsValueProxyManager.this;
            settingsValueProxyManager.checkValidity(MultiUserContentHelper.getCurrentUserContext((Context) settingsValueProxyManager.mWeakCtx.get()));
        }
    };

    private SettingsValueProxyManager() {
        addProxy(new CommonSettingsValueProxy());
        addProxy(new StatusBarSettingsValueProxy());
        addProxy(new NavBarSettingsValueProxy());
        addProxy(new GestureSettingsValueProxy());
        addProxy(new QsSettingsValueProxy());
        addProxy(new FaceUnlockSettingsValueProxy());
        addProxy(new ClockSettingsValueProxy());
        addProxy(new LockDeadSettingsValueProxy());
        addProxy(new EnvelopeSettingsValueProxy());
        addProxy(new AirViewSettingsValueProxy());
        addProxy(new SplitScreenSettingsValueProxy());
        addProxy(new EdgePanelSettingsValueProxy());
        addProxy(new AirViewSettingsValueProxy());
        addProxy(new NotificationSettingsValueProxy());
        addProxy(new VolumeSettingsValueProxy());
        addProxy(new AonEnableSettingsValueProxy());
        addProxy(new AonAppListSettingsValueProxy());
        addProxy(new DanmakuSettingsValueProxy());
    }

    public static SettingsValueProxyManager getInstance() {
        if (sInstance == null) {
            synchronized (SettingsValueProxyManager.class) {
                if (sInstance == null) {
                    sInstance = new SettingsValueProxyManager();
                }
            }
        }
        return sInstance;
    }

    private void addProxy(@NonNull AbsSettingsValueProxy absSettingsValueProxy) {
        this.mProxies.add(absSettingsValueProxy);
    }

    public void checkValidity(final Context context) {
        LogUtil.normal(LogUtil.TAG, LogUtil.TAG_NAVBAR, "checkValidity mProxies.size:" + this.mProxies.size());
        this.mProxies.forEach(new Consumer() { // from class: com.coloros.systemui.common.settingsvalue.-$$Lambda$SettingsValueProxyManager$y6agSHGa8LLJYmfJs9eVLg27Pgg
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                ((AbsSettingsValueProxy) obj).checkValidity(context);
            }
        });
    }

    public void registerMultiUserListener(Context context) {
        this.mWeakCtx = new WeakReference<>(context);
        MultiUserManager.getInstance().addListener(this.mListener);
    }
}
