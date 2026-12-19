package com.coloros.systemui.qs.widget;

import android.app.ActivityManager;
import android.app.admin.DevicePolicyEventLogger;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.UserInfo;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.UserManager;
import android.text.SpannableStringBuilder;
import android.text.method.LinkMovementMethod;
import android.util.AttributeSet;
import android.util.Log;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.appcompat.widget.AppCompatTextView;
import color.support.v7.app.AlertDialog;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.plugins.ActivityStarter;
import com.android.systemui.qs.QSTileHost;
import com.android.systemui.statusbar.policy.SecurityController;
import com.color.support.util.ColorDarkModeUtil;
import com.coloros.common.feature.ColorOSFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.util.StatusBarUtils;

/* JADX INFO: loaded from: classes2.dex */
public class ColorQSSecurityText extends AppCompatTextView implements View.OnClickListener, DialogInterface.OnClickListener {
    private static final int DRAWABLE_PADDING = 5;
    private final ActivityStarter mActivityStarter;
    private final Callback mCallback;
    private final Context mContext;
    private AlertDialog mDialog;
    private int mFooterIconId;
    private CharSequence mFooterTextContent;
    protected H mHandler;
    private QSTileHost mHost;
    private boolean mIsVisible;
    private final Handler mMainHandler;
    private final SecurityController mSecurityController;
    private final UserManager mUm;
    private final Runnable mUpdateDisplayState;
    private final Runnable mUpdateIcon;
    protected static final String TAG = "ColorQSSecurityText";
    protected static final boolean DEBUG = Log.isLoggable(TAG, 3);

    private int getTitle(String str) {
        return str != null ? R.string.monitoring_title_device_owned : R.string.monitoring_title;
    }

    private boolean isShowVpn(boolean z, String str, boolean z2) {
        return (z || z2 || str == null) ? false : true;
    }

    public ColorQSSecurityText(Context context) {
        this(context, null);
    }

    public ColorQSSecurityText(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public ColorQSSecurityText(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mCallback = new Callback();
        this.mFooterTextContent = null;
        this.mUpdateDisplayState = new Runnable() { // from class: com.coloros.systemui.qs.widget.ColorQSSecurityText.1
            @Override // java.lang.Runnable
            public void run() {
                if (ColorQSSecurityText.this.mFooterTextContent != null) {
                    ColorQSSecurityText colorQSSecurityText = ColorQSSecurityText.this;
                    colorQSSecurityText.setText(colorQSSecurityText.mFooterTextContent);
                }
                ColorQSSecurityText colorQSSecurityText2 = ColorQSSecurityText.this;
                colorQSSecurityText2.setVisibility(colorQSSecurityText2.mIsVisible ? 0 : 4);
                LogUtil.normal(LogUtil.TAG_STATUSBAR, ColorQSSecurityText.TAG, "mUpdateDisplayState, mFooterTextContent: " + ((Object) ColorQSSecurityText.this.mFooterTextContent) + " mIsVisible: " + ColorQSSecurityText.this.mIsVisible);
            }
        };
        this.mUpdateIcon = new Runnable() { // from class: com.coloros.systemui.qs.widget.ColorQSSecurityText.2
            @Override // java.lang.Runnable
            public void run() {
                if (ColorQSSecurityText.this.mFooterIconId != 0) {
                    ColorQSSecurityText.this.setCompoundDrawablePadding(5);
                    ColorQSSecurityText colorQSSecurityText = ColorQSSecurityText.this;
                    colorQSSecurityText.setCompoundDrawablesWithIntrinsicBounds(0, 0, colorQSSecurityText.mFooterIconId, 0);
                }
            }
        };
        this.mContext = context;
        setOnClickListener(this);
        this.mMainHandler = new Handler(Looper.myLooper());
        this.mActivityStarter = (ActivityStarter) Dependency.get(ActivityStarter.class);
        this.mSecurityController = (SecurityController) Dependency.get(SecurityController.class);
        this.mHandler = new H((Looper) Dependency.get(Dependency.BG_LOOPER));
        this.mUm = (UserManager) this.mContext.getSystemService("user");
        if (!ColorOSFeatureOption.isScreenStickingSupport() || ColorDarkModeUtil.isNightMode(this.mContext)) {
            return;
        }
        setTextColor(StatusBarUtils.getDefaultColorWithAlpha(getResources().getColor(R.color.quick_settings_normal_text_color, null)));
    }

    public void setHostEnvironment(QSTileHost qSTileHost) {
        this.mHost = qSTileHost;
    }

    public void setListening(boolean z) {
        if (z) {
            this.mSecurityController.addCallback(this.mCallback);
            refreshState();
        } else {
            this.mSecurityController.removeCallback(this.mCallback);
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        this.mHandler.sendEmptyMessage(0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleClick() {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "handleClick");
        showDeviceMonitoringDialog();
        DevicePolicyEventLogger.createEvent(57).write();
    }

    public void showDeviceMonitoringDialog() {
        this.mHost.collapsePanels();
        createDialog();
    }

    public void refreshState() {
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, "refreshState");
        this.mHandler.sendEmptyMessage(1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleRefreshState() {
        boolean zIsDeviceManaged = this.mSecurityController.isDeviceManaged();
        UserInfo userInfo = this.mUm.getUserInfo(ActivityManager.getCurrentUser());
        boolean z = true;
        boolean z2 = UserManager.isDeviceInDemoMode(this.mContext) && userInfo != null && userInfo.isDemo();
        boolean zHasWorkProfile = this.mSecurityController.hasWorkProfile();
        boolean zHasCACertInCurrentUser = this.mSecurityController.hasCACertInCurrentUser();
        boolean zHasCACertInWorkProfile = this.mSecurityController.hasCACertInWorkProfile();
        boolean zIsNetworkLoggingEnabled = this.mSecurityController.isNetworkLoggingEnabled();
        String primaryVpnName = this.mSecurityController.getPrimaryVpnName();
        String workProfileVpnName = this.mSecurityController.getWorkProfileVpnName();
        CharSequence deviceOwnerOrganizationName = this.mSecurityController.getDeviceOwnerOrganizationName();
        CharSequence workProfileOrganizationName = this.mSecurityController.getWorkProfileOrganizationName();
        if ((!zIsDeviceManaged || z2) && !zHasCACertInCurrentUser && !zHasCACertInWorkProfile && primaryVpnName == null && workProfileVpnName == null) {
            z = false;
        }
        this.mIsVisible = z;
        this.mFooterTextContent = getFooterText(zIsDeviceManaged, zHasWorkProfile, zHasCACertInCurrentUser, zHasCACertInWorkProfile, zIsNetworkLoggingEnabled, primaryVpnName, workProfileVpnName, deviceOwnerOrganizationName, workProfileOrganizationName);
        int i = zIsDeviceManaged ? R.drawable.coloros_qs_device_management_tip : 0;
        if (this.mFooterIconId != i) {
            this.mFooterIconId = i;
            this.mMainHandler.post(this.mUpdateIcon);
        }
        this.mMainHandler.post(this.mUpdateDisplayState);
    }

    protected CharSequence getFooterText(boolean z, boolean z2, boolean z3, boolean z4, boolean z5, String str, String str2, CharSequence charSequence, CharSequence charSequence2) {
        if (!z) {
            if (z4) {
                return charSequence2 == null ? this.mContext.getString(R.string.quick_settings_disclosure_managed_profile_monitoring) : this.mContext.getString(R.string.quick_settings_disclosure_named_managed_profile_monitoring, charSequence2);
            }
            if (z3) {
                return this.mContext.getString(R.string.quick_settings_disclosure_monitoring);
            }
            if (str != null && str2 != null) {
                return this.mContext.getString(R.string.quick_settings_disclosure_vpns);
            }
            if (str2 != null) {
                return this.mContext.getString(R.string.quick_settings_disclosure_managed_profile_named_vpn, str2);
            }
            if (str != null) {
                return z2 ? this.mContext.getString(R.string.quick_settings_disclosure_personal_profile_named_vpn, str) : this.mContext.getString(R.string.quick_settings_disclosure_named_vpn, str);
            }
            return null;
        }
        if (z3 || z4 || z5) {
            return charSequence == null ? this.mContext.getString(R.string.quick_settings_disclosure_management_monitoring) : this.mContext.getString(R.string.quick_settings_disclosure_named_management_monitoring, charSequence);
        }
        if (str != null && str2 != null) {
            return charSequence == null ? this.mContext.getString(R.string.quick_settings_disclosure_management_vpns) : this.mContext.getString(R.string.quick_settings_disclosure_named_management_vpns, charSequence);
        }
        if (str == null && str2 == null) {
            return charSequence == null ? this.mContext.getString(R.string.quick_settings_disclosure_management) : this.mContext.getString(R.string.quick_settings_disclosure_named_management, charSequence);
        }
        if (charSequence == null) {
            Context context = this.mContext;
            Object[] objArr = new Object[1];
            if (str == null) {
                str = str2;
            }
            objArr[0] = str;
            return context.getString(R.string.quick_settings_disclosure_management_named_vpn, objArr);
        }
        Context context2 = this.mContext;
        Object[] objArr2 = new Object[2];
        objArr2[0] = charSequence;
        if (str == null) {
            str = str2;
        }
        objArr2[1] = str;
        return context2.getString(R.string.quick_settings_disclosure_named_management_named_vpn, objArr2);
    }

    @Override // android.content.DialogInterface.OnClickListener
    public void onClick(DialogInterface dialogInterface, int i) {
        if (i == -2) {
            Intent intent = new Intent("android.settings.ENTERPRISE_PRIVACY_SETTINGS");
            this.mDialog.dismiss();
            this.mActivityStarter.postStartActivityDismissingKeyguard(intent, 0);
        }
    }

    private void createDialog() {
        final boolean zIsDeviceManaged = this.mSecurityController.isDeviceManaged();
        final boolean zHasWorkProfile = this.mSecurityController.hasWorkProfile();
        CharSequence deviceOwnerOrganizationName = this.mSecurityController.getDeviceOwnerOrganizationName();
        boolean zHasCACertInCurrentUser = this.mSecurityController.hasCACertInCurrentUser();
        boolean zHasCACertInWorkProfile = this.mSecurityController.hasCACertInWorkProfile();
        boolean zIsNetworkLoggingEnabled = this.mSecurityController.isNetworkLoggingEnabled();
        final String primaryVpnName = this.mSecurityController.getPrimaryVpnName();
        String workProfileVpnName = this.mSecurityController.getWorkProfileVpnName();
        LogUtil.normal(LogUtil.TAG_STATUSBAR, TAG, " isDeviceManaged: " + zIsDeviceManaged + " deviceOwnerOrganization: " + ((Object) deviceOwnerOrganizationName) + " hasCACerts: " + zHasCACertInCurrentUser + " hasCACertsInWorkProfile: " + zHasCACertInWorkProfile + " isNetworkLoggingEnabled: " + zIsNetworkLoggingEnabled + " hasWorkProfile: " + zHasWorkProfile + " vpnName: " + primaryVpnName + " vpnNameWorkProfile: " + workProfileVpnName);
        AlertDialog alertDialog = this.mDialog;
        if (alertDialog != null) {
            alertDialog.dismiss();
        }
        this.mDialog = new AlertDialog.Builder(this.mContext, R.style.AlertTheme).setTitle(this.mFooterTextContent).setView(getDialogMessageView(zIsDeviceManaged, deviceOwnerOrganizationName, zHasCACertInCurrentUser, zHasCACertInWorkProfile, zIsNetworkLoggingEnabled, zHasWorkProfile, primaryVpnName, workProfileVpnName)).setPositiveButton(R.string.button_confirm, (DialogInterface.OnClickListener) null).setNegativeButton(getNegativeButtonText(zIsDeviceManaged, primaryVpnName, zHasWorkProfile), new DialogInterface.OnClickListener() { // from class: com.coloros.systemui.qs.widget.-$$Lambda$ColorQSSecurityText$ItiFOJW58MeGORljZcCWaPYxzEo
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                this.f$0.lambda$createDialog$0$ColorQSSecurityText(zIsDeviceManaged, primaryVpnName, zHasWorkProfile, dialogInterface, i);
            }
        }).create();
        this.mDialog.getWindow().setType(2008);
        this.mDialog.show();
    }

    public /* synthetic */ void lambda$createDialog$0$ColorQSSecurityText(boolean z, String str, boolean z2, DialogInterface dialogInterface, int i) {
        this.mDialog.dismiss();
        if (isShowVpn(z, str, z2)) {
            this.mActivityStarter.postStartActivityDismissingKeyguard(new Intent("android.settings.VPN_SETTINGS"), 0);
        }
        if (z) {
            this.mActivityStarter.postStartActivityDismissingKeyguard(new Intent("android.settings.ENTERPRISE_PRIVACY_SETTINGS"), 0);
        }
    }

    private View getDialogMessageView(boolean z, CharSequence charSequence, boolean z2, boolean z3, boolean z4, boolean z5, String str, String str2) {
        View viewInflate = LayoutInflater.from(new ContextThemeWrapper(this.mContext, R.style.AlertTheme)).inflate(R.layout.quick_settings_footer_dialog, (ViewGroup) null, false);
        CharSequence managementMessage = getManagementMessage(z, charSequence);
        if (managementMessage == null) {
            viewInflate.findViewById(R.id.device_management_disclosures).setVisibility(8);
        } else {
            viewInflate.findViewById(R.id.device_management_disclosures).setVisibility(0);
            ((TextView) viewInflate.findViewById(R.id.device_management_warning)).setText(managementMessage);
        }
        CharSequence caCertsMessage = getCaCertsMessage(z, z2, z3);
        if (caCertsMessage == null) {
            viewInflate.findViewById(R.id.ca_certs_disclosures).setVisibility(8);
        } else {
            viewInflate.findViewById(R.id.ca_certs_disclosures).setVisibility(0);
            TextView textView = (TextView) viewInflate.findViewById(R.id.ca_certs_warning);
            textView.setText(caCertsMessage);
            textView.setMovementMethod(new LinkMovementMethod());
        }
        CharSequence networkLoggingMessage = getNetworkLoggingMessage(z4);
        if (networkLoggingMessage == null) {
            viewInflate.findViewById(R.id.network_logging_disclosures).setVisibility(8);
        } else {
            viewInflate.findViewById(R.id.network_logging_disclosures).setVisibility(0);
            ((TextView) viewInflate.findViewById(R.id.network_logging_warning)).setText(networkLoggingMessage);
        }
        CharSequence vpnMessage = getVpnMessage(z, z5, str, str2);
        if (vpnMessage == null) {
            viewInflate.findViewById(R.id.vpn_disclosures).setVisibility(8);
        } else {
            viewInflate.findViewById(R.id.vpn_disclosures).setVisibility(0);
            TextView textView2 = (TextView) viewInflate.findViewById(R.id.vpn_warning);
            textView2.setText(vpnMessage);
            textView2.setMovementMethod(new LinkMovementMethod());
        }
        configSubtitleVisibility(managementMessage != null, caCertsMessage != null, networkLoggingMessage != null, vpnMessage != null, viewInflate);
        return viewInflate;
    }

    protected void configSubtitleVisibility(boolean z, boolean z2, boolean z3, boolean z4, View view) {
        if (z) {
            return;
        }
        int i = z2 ? 1 : 0;
        if (z3) {
            i++;
        }
        if (z4) {
            i++;
        }
        if (i != 1) {
            return;
        }
        if (z2) {
            view.findViewById(R.id.ca_certs_subtitle).setVisibility(8);
        }
        if (z3) {
            view.findViewById(R.id.network_logging_subtitle).setVisibility(8);
        }
        if (z4) {
            view.findViewById(R.id.vpn_subtitle).setVisibility(8);
        }
    }

    private int getNegativeButtonText(boolean z, String str, boolean z2) {
        if (isShowVpn(z, str, z2)) {
            return R.string.monitoring_message_vpn_settings;
        }
        return z ? R.string.monitoring_button_view_policies : R.string.cancel;
    }

    protected CharSequence getManagementMessage(boolean z, CharSequence charSequence) {
        if (z) {
            return charSequence != null ? this.mContext.getString(R.string.monitoring_description_named_management, charSequence) : this.mContext.getString(R.string.monitoring_description_management);
        }
        return null;
    }

    protected CharSequence getCaCertsMessage(boolean z, boolean z2, boolean z3) {
        if (!z2 && !z3) {
            return null;
        }
        if (z) {
            return this.mContext.getString(R.string.monitoring_description_management_ca_certificate);
        }
        if (z3) {
            return this.mContext.getString(R.string.monitoring_description_managed_profile_ca_certificate);
        }
        return this.mContext.getString(R.string.monitoring_description_ca_certificate);
    }

    protected CharSequence getNetworkLoggingMessage(boolean z) {
        if (z) {
            return this.mContext.getString(R.string.monitoring_description_management_network_logging);
        }
        return null;
    }

    protected CharSequence getVpnMessage(boolean z, boolean z2, String str, String str2) {
        if (str == null && str2 == null) {
            return null;
        }
        SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder();
        if (z) {
            if (str == null || str2 == null) {
                Context context = this.mContext;
                Object[] objArr = new Object[1];
                if (str == null) {
                    str = str2;
                }
                objArr[0] = str;
                spannableStringBuilder.append((CharSequence) context.getString(R.string.monitoring_description_named_vpn, objArr));
            } else {
                spannableStringBuilder.append((CharSequence) this.mContext.getString(R.string.monitoring_description_two_named_vpns, str, str2));
            }
        } else if (str != null && str2 != null) {
            spannableStringBuilder.append((CharSequence) this.mContext.getString(R.string.monitoring_description_two_named_vpns, str, str2));
        } else if (str2 != null) {
            spannableStringBuilder.append((CharSequence) this.mContext.getString(R.string.monitoring_description_managed_profile_named_vpn, str2));
        } else if (z2) {
            spannableStringBuilder.append((CharSequence) this.mContext.getString(R.string.monitoring_description_personal_profile_named_vpn, str));
        } else {
            spannableStringBuilder.append((CharSequence) this.mContext.getString(R.string.monitoring_message_named_vpn));
        }
        return spannableStringBuilder;
    }

    private class Callback implements SecurityController.SecurityControllerCallback {
        private Callback() {
        }

        @Override // com.android.systemui.statusbar.policy.SecurityController.SecurityControllerCallback
        public void onStateChanged() {
            ColorQSSecurityText.this.refreshState();
        }
    }

    private class H extends Handler {
        private static final int CLICK = 0;
        private static final int REFRESH_STATE = 1;

        private H(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            String str = null;
            try {
                if (message.what == 1) {
                    str = "handleRefreshState";
                    ColorQSSecurityText.this.handleRefreshState();
                } else if (message.what == 0) {
                    str = "handleClick";
                    ColorQSSecurityText.this.handleClick();
                }
            } catch (Throwable unused) {
                LogUtil.normal(LogUtil.TAG_STATUSBAR, ColorQSSecurityText.TAG, "Error in " + str);
            }
        }
    }
}
