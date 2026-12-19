package com.android.systemui.usb;

import android.app.Activity;
import android.content.ComponentName;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.hardware.usb.IUsbManager;
import android.hardware.usb.UsbAccessory;
import android.hardware.usb.UsbDevice;
import android.os.Bundle;
import android.os.ServiceManager;
import android.os.UserHandle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.TextView;
import com.android.internal.app.AlertActivity;
import com.android.internal.app.AlertController;
import com.android.systemui.R;
import com.coloros.common.util.ResourceUtil;

/* JADX INFO: loaded from: classes2.dex */
public class UsbConfirmActivity extends AlertActivity implements DialogInterface.OnClickListener, CompoundButton.OnCheckedChangeListener {
    private static final String TAG = "UsbConfirmActivity";
    private UsbAccessory mAccessory;
    private CheckBox mAlwaysUse;
    private TextView mClearDefaultHint;
    private UsbDevice mDevice;
    private UsbDisconnectedReceiver mDisconnectedReceiver;
    private boolean mPermissionGranted;
    private ResolveInfo mResolveInfo;

    /* JADX WARN: Multi-variable type inference failed */
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        Intent intent = getIntent();
        this.mDevice = (UsbDevice) intent.getParcelableExtra("device");
        this.mAccessory = (UsbAccessory) intent.getParcelableExtra("accessory");
        this.mResolveInfo = (ResolveInfo) intent.getParcelableExtra(UsbResolverActivity.EXTRA_RESOLVE_INFO);
        String string = this.mResolveInfo.loadLabel(getPackageManager()).toString();
        AlertController.AlertParams alertParams = this.mAlertParams;
        alertParams.mTitle = string;
        UsbDevice usbDevice = this.mDevice;
        if (usbDevice == null) {
            alertParams.mMessage = getString(R.string.usb_accessory_confirm_prompt, new Object[]{string, this.mAccessory.getDescription()});
            this.mDisconnectedReceiver = new UsbDisconnectedReceiver((Activity) this, this.mAccessory);
        } else {
            alertParams.mMessage = getString(R.string.usb_device_confirm_prompt, new Object[]{string, usbDevice.getProductName()});
            this.mDisconnectedReceiver = new UsbDisconnectedReceiver((Activity) this, this.mDevice);
        }
        alertParams.mPositiveButtonText = getString(android.R.string.ok);
        alertParams.mNegativeButtonText = getString(android.R.string.cancel);
        alertParams.mPositiveButtonListener = this;
        alertParams.mNegativeButtonListener = this;
        alertParams.mView = ((LayoutInflater) getSystemService("layout_inflater")).inflate(ResourceUtil.android_layout_always_use_checkbox, (ViewGroup) null);
        this.mAlwaysUse = (CheckBox) alertParams.mView.findViewById(ResourceUtil.android_id_alwaysUse);
        UsbDevice usbDevice2 = this.mDevice;
        if (usbDevice2 == null) {
            this.mAlwaysUse.setText(getString(R.string.always_use_accessory, new Object[]{string, this.mAccessory.getDescription()}));
        } else {
            this.mAlwaysUse.setText(getString(R.string.always_use_device, new Object[]{string, usbDevice2.getProductName()}));
        }
        this.mAlwaysUse.setOnCheckedChangeListener(this);
        this.mClearDefaultHint = (TextView) alertParams.mView.findViewById(ResourceUtil.android_id_clearDefaultHint);
        this.mClearDefaultHint.setVisibility(8);
        setupAlert();
    }

    protected void onDestroy() {
        UsbDisconnectedReceiver usbDisconnectedReceiver = this.mDisconnectedReceiver;
        if (usbDisconnectedReceiver != null) {
            unregisterReceiver(usbDisconnectedReceiver);
        }
        super.onDestroy();
    }

    @Override // android.content.DialogInterface.OnClickListener
    public void onClick(DialogInterface dialogInterface, int i) {
        Intent intent;
        if (i == -1) {
            try {
                IUsbManager iUsbManagerAsInterface = IUsbManager.Stub.asInterface(ServiceManager.getService("usb"));
                int i2 = this.mResolveInfo.activityInfo.applicationInfo.uid;
                int iMyUserId = UserHandle.myUserId();
                boolean zIsChecked = this.mAlwaysUse.isChecked();
                if (this.mDevice != null) {
                    intent = new Intent("android.hardware.usb.action.USB_DEVICE_ATTACHED");
                    intent.putExtra("device", this.mDevice);
                    iUsbManagerAsInterface.grantDevicePermission(this.mDevice, i2);
                    if (zIsChecked) {
                        iUsbManagerAsInterface.setDevicePackage(this.mDevice, this.mResolveInfo.activityInfo.packageName, iMyUserId);
                    } else {
                        iUsbManagerAsInterface.setDevicePackage(this.mDevice, (String) null, iMyUserId);
                    }
                } else if (this.mAccessory != null) {
                    intent = new Intent("android.hardware.usb.action.USB_ACCESSORY_ATTACHED");
                    intent.putExtra("accessory", this.mAccessory);
                    iUsbManagerAsInterface.grantAccessoryPermission(this.mAccessory, i2);
                    if (zIsChecked) {
                        iUsbManagerAsInterface.setAccessoryPackage(this.mAccessory, this.mResolveInfo.activityInfo.packageName, iMyUserId);
                    } else {
                        iUsbManagerAsInterface.setAccessoryPackage(this.mAccessory, (String) null, iMyUserId);
                    }
                } else {
                    intent = null;
                }
                intent.addFlags(268435456);
                intent.setComponent(new ComponentName(this.mResolveInfo.activityInfo.packageName, this.mResolveInfo.activityInfo.name));
                startActivityAsUser(intent, new UserHandle(iMyUserId));
            } catch (Exception e) {
                Log.e(TAG, "Unable to start activity", e);
            }
        }
        finish();
    }

    @Override // android.widget.CompoundButton.OnCheckedChangeListener
    public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
        TextView textView = this.mClearDefaultHint;
        if (textView == null) {
            return;
        }
        if (z) {
            textView.setVisibility(0);
        } else {
            textView.setVisibility(8);
        }
    }
}
