package com.coloros.systemui.qs.helper;

import android.app.ActivityManager;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.UserInfo;
import android.content.res.Resources;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;
import android.os.UserManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;
import color.support.v7.app.AlertDialog;
import com.android.internal.util.UserIcons;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.keyguard.WakefulnessLifecycle;
import com.android.systemui.qs.QSTileHost;
import com.android.systemui.statusbar.policy.ConfigurationController;
import com.android.systemui.statusbar.policy.KeyguardMonitor;
import com.android.systemui.statusbar.policy.UserSwitcherController;
import com.coloros.backup.sdk.v2.compat.LocalTransport;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.receiver.IReceiverListener;
import com.coloros.systemui.common.receiver.SystemDialogReceiver;

/* JADX INFO: loaded from: classes2.dex */
public class UserSwitcherControllerHelper implements ConfigurationController.ConfigurationListener {
    private static final String TAG = "UserSwitcherControllerHelper";
    private static volatile UserSwitcherControllerHelper sInstance;
    private Dialog mAddUserDialog;
    private Context mContext;
    private Dialog mExitGuestDialog;
    private QSTileHost mHost;
    private String mName;
    private AlertDialog mNewSessionDialog;
    private Dialog mUserCreatingDialog;
    private int mUserId;
    private final UserManager mUserManager;
    private IReceiverListener mSystemDialogListener = new IReceiverListener() { // from class: com.coloros.systemui.qs.helper.-$$Lambda$UserSwitcherControllerHelper$dJr3DNraORTlPkCdQ6ShiNm62RQ
        @Override // com.coloros.systemui.common.receiver.IReceiverListener
        public final void onReceive(Context context, Intent intent) {
            this.f$0.lambda$new$13$UserSwitcherControllerHelper(context, intent);
        }
    };
    private UserSwitcherController mUserSwitcherController = (UserSwitcherController) Dependency.get(UserSwitcherController.class);
    private final Handler mBgHandler = new Handler((Looper) Dependency.get(Dependency.QS_BG_LOOPER));
    private final Handler mMainHandler = new Handler(Looper.getMainLooper());

    public static UserSwitcherControllerHelper getInstance(Context context) {
        if (sInstance == null) {
            synchronized (UserSwitcherControllerHelper.class) {
                if (sInstance == null) {
                    sInstance = new UserSwitcherControllerHelper(context);
                }
            }
        }
        return sInstance;
    }

    public static boolean isInitialed() {
        return sInstance != null;
    }

    private UserSwitcherControllerHelper(Context context) {
        this.mUserManager = UserManager.get(context);
        SystemDialogReceiver.getInstance().addListener(this.mSystemDialogListener);
        ((KeyguardMonitor) Dependency.get(KeyguardMonitor.class)).addCallback(new KeyguardMonitor.Callback() { // from class: com.coloros.systemui.qs.helper.-$$Lambda$UserSwitcherControllerHelper$fpNabsQpIBUOUvd6_1zxUI49oj4
            @Override // com.android.systemui.statusbar.policy.KeyguardMonitor.Callback
            public final void onKeyguardShowingChanged() {
                this.f$0.lambda$new$0$UserSwitcherControllerHelper();
            }
        });
        ((WakefulnessLifecycle) Dependency.get(WakefulnessLifecycle.class)).addObserver(new WakefulnessLifecycle.Observer() { // from class: com.coloros.systemui.qs.helper.UserSwitcherControllerHelper.1
            @Override // com.android.systemui.keyguard.WakefulnessLifecycle.Observer
            public void onStartedGoingToSleep() {
                if (UserSwitcherControllerHelper.this.mNewSessionDialog == null || !UserSwitcherControllerHelper.this.mNewSessionDialog.isShowing()) {
                    return;
                }
                UserSwitcherControllerHelper.this.mNewSessionDialog.dismiss();
            }
        });
        ((ConfigurationController) Dependency.get(ConfigurationController.class)).addCallback(this);
    }

    public /* synthetic */ void lambda$new$0$UserSwitcherControllerHelper() {
        if (((KeyguardMonitor) Dependency.get(KeyguardMonitor.class)).isShowing()) {
            Dialog dialog = this.mAddUserDialog;
            if (dialog != null && dialog.isShowing()) {
                this.mAddUserDialog.dismiss();
            }
            Dialog dialog2 = this.mExitGuestDialog;
            if (dialog2 == null || !dialog2.isShowing()) {
                return;
            }
            this.mExitGuestDialog.dismiss();
        }
    }

    public void setHostEnvironment(QSTileHost qSTileHost) {
        this.mHost = qSTileHost;
    }

    public void showSwitchDialog(Context context, int i, String str) {
        this.mContext = context;
        this.mUserId = i;
        this.mName = str;
        cancelAndShowSwitchDialog();
    }

    private void cancelAndShowSwitchDialog() {
        this.mHost.collapsePanels();
        AlertDialog alertDialog = this.mNewSessionDialog;
        if (alertDialog != null && alertDialog.isShowing()) {
            this.mNewSessionDialog.cancel();
        }
        this.mNewSessionDialog = new AlertDialog.Builder(this.mContext, R.style.AlertTheme).setMessage(R.string.color_guest_wipe_session_message).setDialogType(1).setNeutralButton(R.string.color_guest_wipe_session_wipe, new DialogInterface.OnClickListener() { // from class: com.coloros.systemui.qs.helper.-$$Lambda$UserSwitcherControllerHelper$DNT-ZwcDs3_VLTuMNAAGIz2OTfw
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                this.f$0.lambda$cancelAndShowSwitchDialog$2$UserSwitcherControllerHelper(dialogInterface, i);
            }
        }).setPositiveButton(R.string.color_guest_wipe_session_dontwipe, new DialogInterface.OnClickListener() { // from class: com.coloros.systemui.qs.helper.-$$Lambda$UserSwitcherControllerHelper$X5Fz75N4tSXNdKMSTvD56v6xRck
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                this.f$0.lambda$cancelAndShowSwitchDialog$3$UserSwitcherControllerHelper(dialogInterface, i);
            }
        }).setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() { // from class: com.coloros.systemui.qs.helper.-$$Lambda$UserSwitcherControllerHelper$Ep1-MiG-APbDncjnBKHo5QsFbi4
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                this.f$0.lambda$cancelAndShowSwitchDialog$4$UserSwitcherControllerHelper(dialogInterface, i);
            }
        }).create();
        this.mNewSessionDialog.getWindow().setType(2008);
        this.mNewSessionDialog.show();
    }

    public /* synthetic */ void lambda$cancelAndShowSwitchDialog$2$UserSwitcherControllerHelper(DialogInterface dialogInterface, int i) {
        this.mNewSessionDialog.dismiss();
        this.mBgHandler.post(new Runnable() { // from class: com.coloros.systemui.qs.helper.-$$Lambda$UserSwitcherControllerHelper$AzgLJFTBZC2yEFk_ACT0uXyRnRg
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$null$1$UserSwitcherControllerHelper();
            }
        });
    }

    public /* synthetic */ void lambda$null$1$UserSwitcherControllerHelper() {
        wipeGuestSession(this.mContext, this.mUserId, this.mName);
    }

    public /* synthetic */ void lambda$cancelAndShowSwitchDialog$3$UserSwitcherControllerHelper(DialogInterface dialogInterface, int i) {
        this.mUserSwitcherController.switchToUserId(this.mUserId);
        QsStatisticUtil.collectSwitchUserTypeEvent(this.mContext, "3", "1");
        this.mNewSessionDialog.dismiss();
    }

    public /* synthetic */ void lambda$cancelAndShowSwitchDialog$4$UserSwitcherControllerHelper(DialogInterface dialogInterface, int i) {
        this.mNewSessionDialog.cancel();
    }

    public AlertDialog getSwitchDialog() {
        return this.mNewSessionDialog;
    }

    private void wipeGuestSession(Context context, int i, String str) {
        showUserCreatingDialog(context);
        UserManager userManager = (UserManager) context.getSystemService("user");
        if (!userManager.markGuestForDeletion(i)) {
            LogUtil.wraning(LogUtil.TAG_STATUSBAR, TAG, "Couldn't mark the guest for deletion for user " + i);
            showErrorMessage(context);
            return;
        }
        UserInfo userInfoCreateGuest = userManager.createGuest(context, str);
        QsStatisticUtil.collectSwitchUserTimesEvent(context, QsStatisticUtil.EVENT_CREATE_GUEST_USER);
        dismissUserCreatingDialog();
        try {
            if (userInfoCreateGuest == null) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "Could not create new guest, switching back to system user");
                showErrorMessage(context);
            } else {
                ActivityManager.getService().switchUser(userInfoCreateGuest.id);
                QsStatisticUtil.collectSwitchUserTypeEvent(context, "3", "0");
            }
        } catch (RemoteException unused) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "Couldn't wipe session because ActivityManager or WindowManager is dead");
            showErrorMessage(context);
        }
    }

    public AlertDialog addUserDialog(final UserSwitcherController userSwitcherController, final Context context) {
        this.mAddUserDialog = new AlertDialog.Builder(context, R.style.AlertTheme).setTitle(R.string.user_add_user_title).setMessage(R.string.user_add_user_message_short).setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() { // from class: com.coloros.systemui.qs.helper.-$$Lambda$UserSwitcherControllerHelper$-hGENCwMM6kU2yESJVi3TZJMEzk
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                this.f$0.lambda$addUserDialog$6$UserSwitcherControllerHelper(userSwitcherController, context, dialogInterface, i);
            }
        }).setNegativeButton(android.R.string.cancel, new DialogInterface.OnClickListener() { // from class: com.coloros.systemui.qs.helper.-$$Lambda$UserSwitcherControllerHelper$QTEvNzsCPWgWv4J-iTwDQeIzxtk
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                this.f$0.lambda$addUserDialog$7$UserSwitcherControllerHelper(dialogInterface, i);
            }
        }).create();
        setWindowOnTop(this.mAddUserDialog);
        return (AlertDialog) this.mAddUserDialog;
    }

    public /* synthetic */ void lambda$addUserDialog$6$UserSwitcherControllerHelper(final UserSwitcherController userSwitcherController, final Context context, DialogInterface dialogInterface, int i) {
        this.mAddUserDialog.dismiss();
        this.mHost.collapsePanels();
        if (ActivityManager.isUserAMonkey()) {
            return;
        }
        this.mBgHandler.post(new Runnable() { // from class: com.coloros.systemui.qs.helper.-$$Lambda$UserSwitcherControllerHelper$kQb0SYHpSxhqk3Nx_c-CegTgf_g
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$null$5$UserSwitcherControllerHelper(userSwitcherController, context);
            }
        });
    }

    public /* synthetic */ void lambda$addUserDialog$7$UserSwitcherControllerHelper(DialogInterface dialogInterface, int i) {
        this.mAddUserDialog.cancel();
    }

    public AlertDialog exitGuestDialog(final UserSwitcherController userSwitcherController, final Context context, final int i, final int i2) {
        this.mHost.collapsePanels();
        this.mExitGuestDialog = new AlertDialog.Builder(context, R.style.AlertTheme).setTitle(R.string.color_guest_exit_guest_dialog_title).setMessage(R.string.color_guest_exit_guest_dialog_message).setNeutralButton(R.string.guest_exit_guest_dialog_remove, new DialogInterface.OnClickListener() { // from class: com.coloros.systemui.qs.helper.-$$Lambda$UserSwitcherControllerHelper$_GqVKujbYi8y9iV9_Y66D6qTBd4
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i3) {
                this.f$0.lambda$exitGuestDialog$8$UserSwitcherControllerHelper(context, userSwitcherController, i, i2, dialogInterface, i3);
            }
        }).setNegativeButton(android.R.string.cancel, new DialogInterface.OnClickListener() { // from class: com.coloros.systemui.qs.helper.-$$Lambda$UserSwitcherControllerHelper$FhO-EaWNX6cJTT8JQsSwLKFbGoA
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i3) {
                this.f$0.lambda$exitGuestDialog$9$UserSwitcherControllerHelper(dialogInterface, i3);
            }
        }).create();
        setWindowOnTop(this.mExitGuestDialog);
        return (AlertDialog) this.mExitGuestDialog;
    }

    public /* synthetic */ void lambda$exitGuestDialog$8$UserSwitcherControllerHelper(Context context, UserSwitcherController userSwitcherController, int i, int i2, DialogInterface dialogInterface, int i3) {
        this.mExitGuestDialog.dismiss();
        QsStatisticUtil.collectSwitchUserTimesEvent(context, QsStatisticUtil.EVENT_REMOVE_GUEST_USER);
        userSwitcherController.exitGuest(i, i2);
    }

    public /* synthetic */ void lambda$exitGuestDialog$9$UserSwitcherControllerHelper(DialogInterface dialogInterface, int i) {
        this.mExitGuestDialog.cancel();
    }

    private static void setWindowOnTop(Dialog dialog) {
        if (((KeyguardMonitor) Dependency.get(KeyguardMonitor.class)).isShowing()) {
            dialog.getWindow().setType(2014);
        } else {
            dialog.getWindow().setType(2017);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: createAndSwitchToNewUser, reason: merged with bridge method [inline-methods] */
    public void lambda$null$5$UserSwitcherControllerHelper(UserSwitcherController userSwitcherController, Context context) {
        showUserCreatingDialog(context);
        UserInfo userInfoCreateUser = this.mUserManager.createUser(context.getString(R.string.user_new_user_name), 0);
        if (userInfoCreateUser == null) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "user is null");
            showErrorMessage(context);
            return;
        }
        int i = userInfoCreateUser.id;
        this.mUserManager.setUserIcon(i, UserIcons.convertToBitmap(UserIcons.getDefaultUserIcon(context.getResources(), i, false)));
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "switchToUserId: " + i);
        dismissUserCreatingDialog();
        userSwitcherController.switchToUserId(i);
        QsStatisticUtil.collectSwitchUserTimesEvent(context, QsStatisticUtil.EVENT_ADD_NEW_USER);
        QsStatisticUtil.collectSwitchUserTypeEvent(context, "2", "-1");
    }

    public void createNewGuestUser(final Context context, final String str) {
        this.mHost.collapsePanels();
        this.mBgHandler.post(new Runnable() { // from class: com.coloros.systemui.qs.helper.-$$Lambda$UserSwitcherControllerHelper$Wsfe8JsHuaxLctM9mnJvIVkIfmI
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$createNewGuestUser$10$UserSwitcherControllerHelper(context, str);
            }
        });
    }

    public /* synthetic */ void lambda$createNewGuestUser$10$UserSwitcherControllerHelper(Context context, String str) {
        showUserCreatingDialog(context);
        UserInfo userInfoCreateGuest = ((UserManager) context.getSystemService("user")).createGuest(context, str);
        QsStatisticUtil.collectSwitchUserTimesEvent(context, QsStatisticUtil.EVENT_CREATE_GUEST_USER);
        dismissUserCreatingDialog();
        try {
            if (userInfoCreateGuest == null) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "Could not create new guest, switching back to system user");
                showErrorMessage(context);
            } else {
                ActivityManager.getService().switchUser(userInfoCreateGuest.id);
            }
        } catch (RemoteException unused) {
            LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "Couldn't wipe session because ActivityManager or WindowManager is dead");
            showErrorMessage(context);
        }
    }

    private void showUserCreatingDialog(final Context context) {
        this.mMainHandler.post(new Runnable() { // from class: com.coloros.systemui.qs.helper.-$$Lambda$UserSwitcherControllerHelper$eYMHxoGq7uvgsjJyCba7n_2uR4M
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$showUserCreatingDialog$11$UserSwitcherControllerHelper(context);
            }
        });
    }

    public /* synthetic */ void lambda$showUserCreatingDialog$11$UserSwitcherControllerHelper(Context context) {
        Dialog dialog = this.mUserCreatingDialog;
        if (dialog != null && dialog.isShowing()) {
            this.mUserCreatingDialog.cancel();
            this.mUserCreatingDialog = null;
        }
        this.mUserCreatingDialog = new UserCreatingDialog(context, R.style.UserCreateAlertTheme);
        this.mUserCreatingDialog.show();
    }

    private void dismissUserCreatingDialog() {
        this.mMainHandler.post(new Runnable() { // from class: com.coloros.systemui.qs.helper.-$$Lambda$UserSwitcherControllerHelper$Mwr5oFvy7p4ozHVwUROEJQH7HOs
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$dismissUserCreatingDialog$12$UserSwitcherControllerHelper();
            }
        });
    }

    public /* synthetic */ void lambda$dismissUserCreatingDialog$12$UserSwitcherControllerHelper() {
        Dialog dialog = this.mUserCreatingDialog;
        if (dialog == null || !dialog.isShowing()) {
            return;
        }
        this.mUserCreatingDialog.dismiss();
        this.mUserCreatingDialog = null;
    }

    private void showErrorMessage(Context context) {
        Toast toastMakeText = Toast.makeText(context, context.getString(R.string.user_switch_failed), 0);
        toastMakeText.getWindowParams().privateFlags |= 16;
        toastMakeText.show();
    }

    public /* synthetic */ void lambda$new$13$UserSwitcherControllerHelper(Context context, Intent intent) {
        Dialog dialog = this.mAddUserDialog;
        if (dialog != null && dialog.isShowing()) {
            this.mAddUserDialog.dismiss();
        }
        Dialog dialog2 = this.mExitGuestDialog;
        if (dialog2 == null || !dialog2.isShowing()) {
            return;
        }
        this.mExitGuestDialog.dismiss();
    }

    @Override // com.android.systemui.statusbar.policy.ConfigurationController.ConfigurationListener
    public void onUiModeChanged() {
        AlertDialog alertDialog = this.mNewSessionDialog;
        if (alertDialog == null || !alertDialog.isShowing()) {
            return;
        }
        cancelAndShowSwitchDialog();
    }

    public class UserCreatingDialog extends android.app.AlertDialog {
        public UserCreatingDialog(Context context, int i) {
            super(context, i);
            setCancelable(false);
            Resources resources = getContext().getResources();
            View viewInflate = LayoutInflater.from(getContext()).inflate(R.layout.status_bar_qs_user_creating_dialog, (ViewGroup) null);
            ((TextView) viewInflate.findViewById(R.id.message)).setText(resources.getString(R.string.user_creating));
            setView(viewInflate);
            getWindow().setType(2017);
            WindowManager.LayoutParams attributes = getWindow().getAttributes();
            attributes.privateFlags = LocalTransport.TYPE_CALLRECORD;
            getWindow().setAttributes(attributes);
        }
    }
}
