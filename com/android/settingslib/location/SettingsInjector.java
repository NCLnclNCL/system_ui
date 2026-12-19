package com.android.settingslib.location;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.content.res.XmlResourceParser;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.Messenger;
import android.os.SystemClock;
import android.os.UserHandle;
import android.os.UserManager;
import android.util.ArrayMap;
import android.util.ArraySet;
import android.util.AttributeSet;
import android.util.Log;
import android.util.Xml;
import androidx.preference.Preference;
import androidx.slice.core.SliceHints;
import com.android.settingslib.R;
import com.android.systemui.pip.phone.PipMenuActivityController;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.xmlpull.v1.XmlPullParserException;

/* JADX INFO: loaded from: classes.dex */
public class SettingsInjector {
    private static final long INJECTED_STATUS_UPDATE_TIMEOUT_MILLIS = 1000;
    static final String TAG = "SettingsInjector";
    private static final int WHAT_RECEIVED_STATUS = 2;
    private static final int WHAT_RELOAD = 1;
    private static final int WHAT_TIMEOUT = 3;
    protected final Context mContext;
    protected final Set<Setting> mSettings = new HashSet();
    private final Handler mHandler = new StatusLoadingHandler(this.mSettings);

    public SettingsInjector(Context context) {
        this.mContext = context;
    }

    protected List<InjectedSetting> getSettings(UserHandle userHandle) {
        PackageManager packageManager = this.mContext.getPackageManager();
        Intent intent = new Intent("android.location.SettingInjectorService");
        int identifier = userHandle.getIdentifier();
        List<ResolveInfo> listQueryIntentServicesAsUser = packageManager.queryIntentServicesAsUser(intent, 128, identifier);
        if (Log.isLoggable(TAG, 3)) {
            Log.d(TAG, "Found services for profile id " + identifier + ": " + listQueryIntentServicesAsUser);
        }
        ArrayList arrayList = new ArrayList(listQueryIntentServicesAsUser.size());
        for (ResolveInfo resolveInfo : listQueryIntentServicesAsUser) {
            try {
                InjectedSetting serviceInfo = parseServiceInfo(resolveInfo, userHandle, packageManager);
                if (serviceInfo == null) {
                    Log.w(TAG, "Unable to load service info " + resolveInfo);
                } else {
                    arrayList.add(serviceInfo);
                }
            } catch (IOException e) {
                Log.w(TAG, "Unable to load service info " + resolveInfo, e);
            } catch (XmlPullParserException e2) {
                Log.w(TAG, "Unable to load service info " + resolveInfo, e2);
            }
        }
        if (Log.isLoggable(TAG, 3)) {
            Log.d(TAG, "Loaded settings for profile id " + identifier + ": " + arrayList);
        }
        return arrayList;
    }

    private void populatePreference(Preference preference, InjectedSetting injectedSetting) {
        preference.setTitle(injectedSetting.title);
        preference.setSummary(R.string.loading_injected_setting_summary);
        preference.setOnPreferenceClickListener(new ServiceSettingClickedListener(injectedSetting));
    }

    public Map<Integer, List<Preference>> getInjectedSettings(Context context, int i) {
        List<UserHandle> userProfiles = ((UserManager) this.mContext.getSystemService("user")).getUserProfiles();
        ArrayMap arrayMap = new ArrayMap();
        this.mSettings.clear();
        for (UserHandle userHandle : userProfiles) {
            if (i == -2 || i == userHandle.getIdentifier()) {
                ArrayList arrayList = new ArrayList();
                for (InjectedSetting injectedSetting : getSettings(userHandle)) {
                    Preference preferenceCreatePreference = createPreference(context, injectedSetting);
                    populatePreference(preferenceCreatePreference, injectedSetting);
                    arrayList.add(preferenceCreatePreference);
                    this.mSettings.add(new Setting(injectedSetting, preferenceCreatePreference));
                }
                if (!arrayList.isEmpty()) {
                    arrayMap.put(Integer.valueOf(userHandle.getIdentifier()), arrayList);
                }
            }
        }
        reloadStatusMessages();
        return arrayMap;
    }

    protected Preference createPreference(Context context, InjectedSetting injectedSetting) {
        return new Preference(context);
    }

    protected InjectedSetting parseServiceInfo(ResolveInfo resolveInfo, UserHandle userHandle, PackageManager packageManager) throws XmlPullParserException, IOException {
        int next;
        ServiceInfo serviceInfo = resolveInfo.serviceInfo;
        XmlResourceParser xmlResourceParser = null;
        if ((serviceInfo.applicationInfo.flags & 1) == 0 && Log.isLoggable(TAG, 5)) {
            Log.w(TAG, "Ignoring attempt to inject setting from app not in system image: " + resolveInfo);
            return null;
        }
        try {
            try {
                XmlResourceParser xmlResourceParserLoadXmlMetaData = serviceInfo.loadXmlMetaData(packageManager, "android.location.SettingInjectorService");
                if (xmlResourceParserLoadXmlMetaData == null) {
                    throw new XmlPullParserException("No android.location.SettingInjectorService meta-data for " + resolveInfo + ": " + serviceInfo);
                }
                AttributeSet attributeSetAsAttributeSet = Xml.asAttributeSet(xmlResourceParserLoadXmlMetaData);
                do {
                    next = xmlResourceParserLoadXmlMetaData.next();
                    if (next == 1) {
                        break;
                    }
                } while (next != 2);
                if (!"injected-location-setting".equals(xmlResourceParserLoadXmlMetaData.getName())) {
                    throw new XmlPullParserException("Meta-data does not start with injected-location-setting tag");
                }
                InjectedSetting attributes = parseAttributes(serviceInfo.packageName, serviceInfo.name, userHandle, packageManager.getResourcesForApplicationAsUser(serviceInfo.packageName, userHandle.getIdentifier()), attributeSetAsAttributeSet);
                if (xmlResourceParserLoadXmlMetaData != null) {
                    xmlResourceParserLoadXmlMetaData.close();
                }
                return attributes;
            } catch (PackageManager.NameNotFoundException unused) {
                throw new XmlPullParserException("Unable to load resources for package " + serviceInfo.packageName);
            }
        } catch (Throwable th) {
            if (0 != 0) {
                xmlResourceParser.close();
            }
            throw th;
        }
    }

    private static InjectedSetting parseAttributes(String str, String str2, UserHandle userHandle, Resources resources, AttributeSet attributeSet) {
        TypedArray typedArrayObtainAttributes = resources.obtainAttributes(attributeSet, android.R.styleable.SettingInjectorService);
        try {
            String string = typedArrayObtainAttributes.getString(1);
            int resourceId = typedArrayObtainAttributes.getResourceId(0, 0);
            String string2 = typedArrayObtainAttributes.getString(2);
            String string3 = typedArrayObtainAttributes.getString(3);
            if (Log.isLoggable(TAG, 3)) {
                Log.d(TAG, "parsed title: " + string + ", iconId: " + resourceId + ", settingsActivity: " + string2);
            }
            return new InjectedSetting.Builder().setPackageName(str).setClassName(str2).setTitle(string).setIconId(resourceId).setUserHandle(userHandle).setSettingsActivity(string2).setUserRestriction(string3).build();
        } finally {
            typedArrayObtainAttributes.recycle();
        }
    }

    public void reloadStatusMessages() {
        if (Log.isLoggable(TAG, 3)) {
            Log.d(TAG, "reloadingStatusMessages: " + this.mSettings);
        }
        Handler handler = this.mHandler;
        handler.sendMessage(handler.obtainMessage(1));
    }

    protected class ServiceSettingClickedListener implements Preference.OnPreferenceClickListener {
        private InjectedSetting mInfo;

        public ServiceSettingClickedListener(InjectedSetting injectedSetting) {
            this.mInfo = injectedSetting;
        }

        @Override // androidx.preference.Preference.OnPreferenceClickListener
        public boolean onPreferenceClick(Preference preference) {
            Intent intent = new Intent();
            intent.setClassName(this.mInfo.packageName, this.mInfo.settingsActivity);
            intent.setFlags(268468224);
            SettingsInjector.this.mContext.startActivityAsUser(intent, this.mInfo.mUserHandle);
            return true;
        }
    }

    private static final class StatusLoadingHandler extends Handler {
        WeakReference<Set<Setting>> mAllSettings;
        private Set<Setting> mSettingsBeingLoaded;
        private Deque<Setting> mSettingsToLoad;

        public StatusLoadingHandler(Set<Setting> set) {
            super(Looper.getMainLooper());
            this.mSettingsToLoad = new ArrayDeque();
            this.mSettingsBeingLoaded = new ArraySet();
            this.mAllSettings = new WeakReference<>(set);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (Log.isLoggable(SettingsInjector.TAG, 3)) {
                Log.d(SettingsInjector.TAG, "handleMessage start: " + message + ", " + this);
            }
            int i = message.what;
            if (i == 1) {
                Set<Setting> set = this.mAllSettings.get();
                if (set != null) {
                    this.mSettingsToLoad.clear();
                    this.mSettingsToLoad.addAll(set);
                }
            } else if (i == 2) {
                Setting setting = (Setting) message.obj;
                setting.maybeLogElapsedTime();
                this.mSettingsBeingLoaded.remove(setting);
                removeMessages(3, setting);
            } else if (i == 3) {
                Setting setting2 = (Setting) message.obj;
                this.mSettingsBeingLoaded.remove(setting2);
                if (Log.isLoggable(SettingsInjector.TAG, 5)) {
                    Log.w(SettingsInjector.TAG, "Timed out after " + setting2.getElapsedTime() + " millis trying to get status for: " + setting2);
                }
            } else {
                Log.wtf(SettingsInjector.TAG, "Unexpected what: " + message);
            }
            if (this.mSettingsBeingLoaded.size() > 0) {
                if (Log.isLoggable(SettingsInjector.TAG, 2)) {
                    Log.v(SettingsInjector.TAG, "too many services already live for " + message + ", " + this);
                    return;
                }
                return;
            }
            if (this.mSettingsToLoad.isEmpty()) {
                if (Log.isLoggable(SettingsInjector.TAG, 2)) {
                    Log.v(SettingsInjector.TAG, "nothing left to do for " + message + ", " + this);
                    return;
                }
                return;
            }
            Setting settingRemoveFirst = this.mSettingsToLoad.removeFirst();
            settingRemoveFirst.startService();
            this.mSettingsBeingLoaded.add(settingRemoveFirst);
            sendMessageDelayed(obtainMessage(3, settingRemoveFirst), 1000L);
            if (Log.isLoggable(SettingsInjector.TAG, 3)) {
                Log.d(SettingsInjector.TAG, "handleMessage end " + message + ", " + this + ", started loading " + settingRemoveFirst);
            }
        }

        @Override // android.os.Handler
        public String toString() {
            return "StatusLoadingHandler{mSettingsToLoad=" + this.mSettingsToLoad + ", mSettingsBeingLoaded=" + this.mSettingsBeingLoaded + '}';
        }
    }

    private static class MessengerHandler extends Handler {
        private Handler mHandler;
        private WeakReference<Setting> mSettingRef;

        public MessengerHandler(Setting setting, Handler handler) {
            this.mSettingRef = new WeakReference<>(setting);
            this.mHandler = handler;
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            Setting setting = this.mSettingRef.get();
            if (setting == null) {
                return;
            }
            Preference preference = setting.preference;
            Bundle data = message.getData();
            boolean z = data.getBoolean("enabled", true);
            String string = data.getString("summary", null);
            if (Log.isLoggable(SettingsInjector.TAG, 3)) {
                Log.d(SettingsInjector.TAG, setting + ": received " + message + ", bundle: " + data);
            }
            preference.setSummary(string);
            preference.setEnabled(z);
            Handler handler = this.mHandler;
            handler.sendMessage(handler.obtainMessage(2, setting));
        }
    }

    protected final class Setting {
        public final Preference preference;
        public final InjectedSetting setting;
        public long startMillis;

        public Setting(InjectedSetting injectedSetting, Preference preference) {
            this.setting = injectedSetting;
            this.preference = preference;
        }

        public String toString() {
            return "Setting{setting=" + this.setting + ", preference=" + this.preference + '}';
        }

        public void startService() {
            if (!((ActivityManager) SettingsInjector.this.mContext.getSystemService(SliceHints.HINT_ACTIVITY)).isUserRunning(this.setting.mUserHandle.getIdentifier())) {
                if (Log.isLoggable(SettingsInjector.TAG, 2)) {
                    Log.v(SettingsInjector.TAG, "Cannot start service as user " + this.setting.mUserHandle.getIdentifier() + " is not running");
                    return;
                }
                return;
            }
            MessengerHandler messengerHandler = new MessengerHandler(this, SettingsInjector.this.mHandler);
            Messenger messenger = new Messenger(messengerHandler);
            Intent serviceIntent = this.setting.getServiceIntent();
            serviceIntent.putExtra(PipMenuActivityController.EXTRA_CONTROLLER_MESSENGER, messenger);
            if (Log.isLoggable(SettingsInjector.TAG, 3)) {
                Log.d(SettingsInjector.TAG, this.setting + ": sending update intent: " + serviceIntent + ", handler: " + messengerHandler);
                this.startMillis = SystemClock.elapsedRealtime();
            } else {
                this.startMillis = 0L;
            }
            SettingsInjector.this.mContext.startServiceAsUser(serviceIntent, this.setting.mUserHandle);
        }

        public long getElapsedTime() {
            return SystemClock.elapsedRealtime() - this.startMillis;
        }

        public void maybeLogElapsedTime() {
            if (!Log.isLoggable(SettingsInjector.TAG, 3) || this.startMillis == 0) {
                return;
            }
            Log.d(SettingsInjector.TAG, this + " update took " + getElapsedTime() + " millis");
        }
    }
}
