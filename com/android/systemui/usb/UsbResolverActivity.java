package com.android.systemui.usb;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.hardware.usb.IUsbManager;
import android.hardware.usb.UsbAccessory;
import android.hardware.usb.UsbDevice;
import android.os.Bundle;
import android.os.Parcelable;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.UserHandle;
import android.util.Log;
import android.widget.CheckBox;
import com.android.internal.app.IntentForwarderActivity;
import com.android.internal.app.ResolverActivity;
import com.android.systemui.R;
import com.coloros.common.util.ResourceUtil;
import java.util.ArrayList;
import java.util.Iterator;

/* JADX INFO: loaded from: classes2.dex */
public class UsbResolverActivity extends ResolverActivity {
    public static final String EXTRA_RESOLVE_INFO = "rinfo";
    public static final String EXTRA_RESOLVE_INFOS = "rlist";
    public static final String TAG = "UsbResolverActivity";
    private UsbAccessory mAccessory;
    private UsbDevice mDevice;
    private UsbDisconnectedReceiver mDisconnectedReceiver;
    private ResolveInfo mForwardResolveInfo;
    private Intent mOtherProfileIntent;

    /* JADX WARN: Multi-variable type inference failed */
    protected void onCreate(Bundle bundle) {
        Intent intent = getIntent();
        Parcelable parcelableExtra = intent.getParcelableExtra("android.intent.extra.INTENT");
        if (!(parcelableExtra instanceof Intent)) {
            Log.w(TAG, "Target is not an intent: " + parcelableExtra);
            finish();
            return;
        }
        Intent intent2 = (Intent) parcelableExtra;
        ArrayList arrayList = new ArrayList(intent.getParcelableArrayListExtra(EXTRA_RESOLVE_INFOS));
        ArrayList<? extends Parcelable> arrayList2 = new ArrayList<>();
        this.mForwardResolveInfo = null;
        Iterator it = arrayList.iterator();
        while (it.hasNext()) {
            ResolveInfo resolveInfo = (ResolveInfo) it.next();
            if (resolveInfo.getComponentInfo().name.equals(IntentForwarderActivity.FORWARD_INTENT_TO_MANAGED_PROFILE)) {
                this.mForwardResolveInfo = resolveInfo;
            } else if (UserHandle.getUserId(resolveInfo.activityInfo.applicationInfo.uid) != UserHandle.myUserId()) {
                it.remove();
                arrayList2.add(resolveInfo);
            }
        }
        this.mDevice = (UsbDevice) intent2.getParcelableExtra("device");
        UsbDevice usbDevice = this.mDevice;
        if (usbDevice != null) {
            this.mDisconnectedReceiver = new UsbDisconnectedReceiver((Activity) this, usbDevice);
        } else {
            this.mAccessory = (UsbAccessory) intent2.getParcelableExtra("accessory");
            UsbAccessory usbAccessory = this.mAccessory;
            if (usbAccessory == null) {
                Log.e(TAG, "no device or accessory");
                finish();
                return;
            }
            this.mDisconnectedReceiver = new UsbDisconnectedReceiver((Activity) this, usbAccessory);
        }
        if (this.mForwardResolveInfo != null) {
            if (arrayList2.size() > 1) {
                this.mOtherProfileIntent = new Intent(intent);
                this.mOtherProfileIntent.putParcelableArrayListExtra(EXTRA_RESOLVE_INFOS, arrayList2);
            } else {
                this.mOtherProfileIntent = new Intent((Context) this, (Class<?>) UsbConfirmActivity.class);
                this.mOtherProfileIntent.putExtra(EXTRA_RESOLVE_INFO, (Parcelable) arrayList2.get(0));
                UsbDevice usbDevice2 = this.mDevice;
                if (usbDevice2 != null) {
                    this.mOtherProfileIntent.putExtra("device", usbDevice2);
                }
                UsbAccessory usbAccessory2 = this.mAccessory;
                if (usbAccessory2 != null) {
                    this.mOtherProfileIntent.putExtra("accessory", usbAccessory2);
                }
            }
        }
        super.onCreate(bundle, intent2, getResources().getText(ResourceUtil.android_string_chooseUsbActivity), (Intent[]) null, arrayList, true);
        CheckBox checkBox = (CheckBox) findViewById(ResourceUtil.android_id_alwaysUse);
        if (checkBox != null) {
            if (this.mDevice == null) {
                checkBox.setText(R.string.always_use_accessory);
            } else {
                checkBox.setText(R.string.always_use_device);
            }
        }
    }

    protected void onDestroy() {
        UsbDisconnectedReceiver usbDisconnectedReceiver = this.mDisconnectedReceiver;
        if (usbDisconnectedReceiver != null) {
            unregisterReceiver(usbDisconnectedReceiver);
        }
        super.onDestroy();
    }

    /* JADX WARN: Multi-variable type inference failed */
    protected boolean onTargetSelected(ResolverActivity.TargetInfo targetInfo, boolean z) {
        ResolveInfo resolveInfo = targetInfo.getResolveInfo();
        ResolveInfo resolveInfo2 = this.mForwardResolveInfo;
        if (resolveInfo == resolveInfo2) {
            startActivityAsUser(this.mOtherProfileIntent, null, UserHandle.of(resolveInfo2.targetUserId));
            return true;
        }
        try {
            IUsbManager iUsbManagerAsInterface = IUsbManager.Stub.asInterface(ServiceManager.getService("usb"));
            int i = resolveInfo.activityInfo.applicationInfo.uid;
            int iMyUserId = UserHandle.myUserId();
            if (this.mDevice != null) {
                iUsbManagerAsInterface.grantDevicePermission(this.mDevice, i);
                if (z) {
                    iUsbManagerAsInterface.setDevicePackage(this.mDevice, resolveInfo.activityInfo.packageName, iMyUserId);
                } else {
                    iUsbManagerAsInterface.setDevicePackage(this.mDevice, (String) null, iMyUserId);
                }
            } else if (this.mAccessory != null) {
                iUsbManagerAsInterface.grantAccessoryPermission(this.mAccessory, i);
                if (z) {
                    iUsbManagerAsInterface.setAccessoryPackage(this.mAccessory, resolveInfo.activityInfo.packageName, iMyUserId);
                } else {
                    iUsbManagerAsInterface.setAccessoryPackage(this.mAccessory, (String) null, iMyUserId);
                }
            }
            try {
                targetInfo.startAsUser(this, (Bundle) null, UserHandle.of(iMyUserId));
            } catch (ActivityNotFoundException e) {
                Log.e(TAG, "startActivity failed", e);
            }
        } catch (RemoteException e2) {
            Log.e(TAG, "onIntentSelected failed", e2);
        }
        return true;
    }
}
