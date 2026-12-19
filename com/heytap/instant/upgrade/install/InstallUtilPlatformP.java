package com.heytap.instant.upgrade.install;

import android.annotation.TargetApi;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.IPackageInstallObserver;
import android.content.pm.PackageInstaller;
import android.os.Build;
import android.os.RemoteException;
import android.util.Log;
import com.heytap.instant.upgrade.log.LogHelper;
import com.heytap.instant.upgrade.util.ReflectHelp;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;

/* JADX INFO: loaded from: classes.dex */
public class InstallUtilPlatformP {
    public static final int INSTALL_SUCCEEDED = 1;
    public static final int INSTALL_VIA_SESSION_OTHER_EXCEPTION = -20000;
    public static final String TAG = "upgrade_install";
    private static Boolean hasInstallPackagePermission;

    private static String getBroadcastAction(Context context) {
        return context.getPackageName() + ".installer.ACTION_INSTALL_COMMIT";
    }

    @TargetApi(28)
    public static void installViaPackageSession(Context context, final File file, final IPackageInstallObserver.Stub stub, int i) throws Throwable {
        FileInputStream fileInputStream;
        PackageInstaller.Session sessionOpenSession;
        StringBuilder sb;
        int newId = InstallEventReceiver.getNewId();
        InstallEventReceiver.addObserver(context, newId, new EventResultDispatcher.EventResultObserver() { // from class: com.heytap.instant.upgrade.install.InstallUtilPlatformP.1
            @Override // com.heytap.instant.upgrade.install.EventResultDispatcher.EventResultObserver
            public void onResult(int i2, int i3, String str) {
                IPackageInstallObserver.Stub stub2;
                int i4;
                try {
                    if (i2 == 0) {
                        stub2 = stub;
                        i4 = 1;
                    } else {
                        LogHelper.w("upgrade_install", "install failed for apk " + file.getAbsolutePath() + " status : " + i2 + " legacyStatus : " + i3 + " message : " + str);
                        stub2 = stub;
                        i4 = InstallUtilPlatformP.INSTALL_VIA_SESSION_OTHER_EXCEPTION;
                    }
                    stub2.packageInstalled("", i4);
                } catch (RemoteException unused) {
                }
            }
        });
        if (file == null) {
            return;
        }
        PackageInstaller.SessionParams sessionParams = new PackageInstaller.SessionParams(1);
        sessionParams.setSize(file.length());
        if ((i & 16) != 0) {
            sessionParamssetInstallFlagsInternal(sessionParams);
        } else if ((i & 8) != 0) {
            sessionParamssetInstallFlagsExternal(sessionParams);
        }
        OutputStream outputStreamOpenWrite = null;
        try {
            try {
                try {
                    int iCreateSession = context.getPackageManager().getPackageInstaller().createSession(sessionParams);
                    Log.w("upgrade_install", "apk " + file.getAbsolutePath() + " sessionId : " + iCreateSession);
                    sessionOpenSession = context.getPackageManager().getPackageInstaller().openSession(iCreateSession);
                    try {
                        if (sessionOpenSession == null) {
                            context.getPackageManager().getPackageInstaller().abandonSession(iCreateSession);
                            stub.packageInstalled("", INSTALL_VIA_SESSION_OTHER_EXCEPTION);
                            return;
                        }
                        fileInputStream = new FileInputStream(file);
                        try {
                            outputStreamOpenWrite = sessionOpenSession.openWrite("PackageInstaller", 0L, file.length());
                            byte[] bArr = new byte[1048576];
                            while (true) {
                                int i2 = fileInputStream.read(bArr);
                                if (i2 == -1) {
                                    break;
                                } else {
                                    outputStreamOpenWrite.write(bArr, 0, i2);
                                }
                            }
                            sessionOpenSession.fsync(outputStreamOpenWrite);
                            if (outputStreamOpenWrite != null) {
                                try {
                                    outputStreamOpenWrite.close();
                                } catch (IOException e) {
                                    Log.w("upgrade_install", "close output stream error : " + e);
                                }
                            }
                            try {
                                fileInputStream.close();
                            } catch (IOException e2) {
                                e = e2;
                                sb = new StringBuilder();
                                sb.append("close input stream error : ");
                                sb.append(e);
                                Log.w("upgrade_install", sb.toString());
                            }
                        } catch (Exception e3) {
                            e = e3;
                            Log.w("upgrade_install", "installViaPackageSession error : " + e);
                            if (sessionOpenSession != null) {
                                sessionOpenSession.close();
                            }
                            if (outputStreamOpenWrite != null) {
                                try {
                                    outputStreamOpenWrite.close();
                                } catch (IOException e4) {
                                    Log.w("upgrade_install", "close output stream error : " + e4);
                                }
                            }
                            if (fileInputStream != null) {
                                try {
                                    fileInputStream.close();
                                } catch (IOException e5) {
                                    e = e5;
                                    sb = new StringBuilder();
                                    sb.append("close input stream error : ");
                                    sb.append(e);
                                    Log.w("upgrade_install", sb.toString());
                                }
                            }
                        }
                        registerInstallReceiver(context);
                        Intent intent = new Intent(getBroadcastAction(context));
                        intent.setFlags(268435456);
                        intent.setPackage(context.getPackageName());
                        intent.putExtra("EventResultDispatcher.EXTRA_ID", newId);
                        sessionOpenSession.commit(PendingIntent.getBroadcast(context, newId, intent, 134217728).getIntentSender());
                    } catch (Exception e6) {
                        e = e6;
                        fileInputStream = null;
                    }
                } catch (Throwable th) {
                    th = th;
                    stub = null;
                    if (0 != 0) {
                        try {
                            outputStreamOpenWrite.close();
                        } catch (IOException e7) {
                            Log.w("upgrade_install", "close output stream error : " + e7);
                        }
                    }
                    if (stub == null) {
                        throw th;
                    }
                    try {
                        stub.close();
                        throw th;
                    } catch (IOException e8) {
                        Log.w("upgrade_install", "close input stream error : " + e8);
                        throw th;
                    }
                }
            } catch (Exception e9) {
                e = e9;
                fileInputStream = null;
                sessionOpenSession = null;
            }
        } catch (Throwable th2) {
            th = th2;
        }
    }

    private static void registerInstallReceiver(Context context) {
        if (useSessionInstall(context)) {
            context.registerReceiver(new InstallEventReceiver(), new IntentFilter(getBroadcastAction(context)), "android.permission.INSTALL_PACKAGES", null);
        }
    }

    private static void sessionParamssetInstallFlagsExternal(PackageInstaller.SessionParams sessionParams) {
        ReflectHelp.invoke(sessionParams, "setInstallFlagsExternal", null, null);
    }

    private static void sessionParamssetInstallFlagsInternal(PackageInstaller.SessionParams sessionParams) {
        ReflectHelp.invoke(sessionParams, "setInstallFlagsInternal", null, null);
    }

    public static boolean useSessionInstall(Context context) {
        if (Build.VERSION.SDK_INT < 28) {
            return false;
        }
        if (hasInstallPackagePermission == null) {
            synchronized (InstallUtilPlatformP.class) {
                if (hasInstallPackagePermission == null) {
                    hasInstallPackagePermission = Boolean.valueOf(context.checkSelfPermission("android.permission.INSTALL_PACKAGES") == 0);
                }
            }
        }
        return hasInstallPackagePermission.booleanValue();
    }
}
