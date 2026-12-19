package com.coloros.backup.sdk.v2.common.load;

import android.content.Context;
import com.coloros.backup.sdk.v2.common.plugin.BRPluginConfig;
import com.coloros.backup.sdk.v2.common.utils.BRLog;
import com.coloros.backup.sdk.v2.common.utils.FileUtils;
import com.coloros.backup.sdk.v2.host.BRPluginSource;
import dalvik.system.DexClassLoader;
import java.io.File;
import java.util.HashMap;
import java.util.Set;

/* JADX INFO: loaded from: classes2.dex */
public class BRPluginLoader {
    private static final String TAG = "BRPluginLoader";
    private HashMap<BRPluginConfig, ClassLoader> mPluginMap = new HashMap<>();

    protected void getLocalPlugin() {
    }

    public BRPluginConfig[] getLoadedPlugins() {
        Set<BRPluginConfig> setKeySet = this.mPluginMap.keySet();
        if (setKeySet == null || setKeySet.size() <= 0) {
            return null;
        }
        return (BRPluginConfig[]) setKeySet.toArray(new BRPluginConfig[0]);
    }

    public ClassLoader load(Context context, BRPluginConfig bRPluginConfig) {
        return load(context, bRPluginConfig, false);
    }

    public ClassLoader load(Context context, BRPluginConfig bRPluginConfig, boolean z) {
        ClassLoader classLoader;
        ClassLoader systemClassLoader;
        ClassLoader classLoader2 = null;
        if (bRPluginConfig != null) {
            if (this.mPluginMap.containsKey(bRPluginConfig)) {
                if (!z) {
                    return this.mPluginMap.get(bRPluginConfig);
                }
                unload(bRPluginConfig);
            }
            String[] dexPath = bRPluginConfig.getDexPath();
            if (dexPath != null && dexPath.length > 0) {
                if (bRPluginConfig.isUseParentClass()) {
                    BRLog.w(TAG, "WARNNING! Has jars and isUseParentClass. It's not a standard way! Pls correct this. 'Delete jars' Or 'set isUseParentClass false'");
                    systemClassLoader = context.getClassLoader();
                } else {
                    systemClassLoader = ClassLoader.getSystemClassLoader();
                }
                StringBuilder sb = new StringBuilder();
                int length = dexPath.length;
                for (int i = 0; i < length; i++) {
                    if (i == 0) {
                        sb.append(dexPath[i]);
                    } else {
                        sb.append(File.pathSeparator);
                        sb.append(dexPath[i]);
                    }
                }
                String string = sb.toString();
                BRLog.i(TAG, "classLoader add: " + string);
                File file = new File(context.getDir(BRPluginSource.BR_BASE_DIR, 0) + File.separator + "opt_dex_cache" + File.separator + bRPluginConfig.getUniqueID());
                FileUtils.mkdirs(file);
                classLoader = new DexClassLoader(string, file.getAbsolutePath(), null, systemClassLoader);
            } else {
                BRLog.w(TAG, "pluginConfig no dexPaths!");
                if (bRPluginConfig.isUseParentClass()) {
                    classLoader = context.getClassLoader();
                }
                this.mPluginMap.put(bRPluginConfig, classLoader2);
            }
            classLoader2 = classLoader;
            this.mPluginMap.put(bRPluginConfig, classLoader2);
        } else {
            BRLog.e(TAG, "pluginConfig is null!");
        }
        return classLoader2;
    }

    public Class<?> findClass(BRPluginConfig bRPluginConfig, ClassLoader classLoader, int i) {
        Class<?> clsLoadClass = null;
        try {
            String[] pluginClass = bRPluginConfig.getPluginClass();
            if (pluginClass != null && pluginClass.length > i) {
                clsLoadClass = classLoader.loadClass(pluginClass[i]);
            }
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        if (clsLoadClass != null) {
            BRLog.d(TAG, "findClass success:" + clsLoadClass + ", in classLoader: " + classLoader);
        } else {
            BRLog.d(TAG, "findClass failed:" + clsLoadClass + ", in classLoader: " + classLoader);
        }
        return clsLoadClass;
    }

    public boolean unload(BRPluginConfig bRPluginConfig) {
        this.mPluginMap.remove(bRPluginConfig);
        FileUtils.deleteFileOrFolder(new File(bRPluginConfig.getOptimizedDirectory()));
        return true;
    }
}
