package com.android.settingslib.bluetooth;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothClass;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothUuid;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.ParcelUuid;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.Log;
import androidx.annotation.VisibleForTesting;
import com.android.settingslib.R;
import com.android.settingslib.Utils;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class CachedBluetoothDevice implements Comparable<CachedBluetoothDevice> {
    private static final long MAX_HEARING_AIDS_DELAY_FOR_AUTO_CONNECT = 15000;
    private static final long MAX_HOGP_DELAY_FOR_AUTO_CONNECT = 30000;
    private static final long MAX_UUID_DELAY_FOR_AUTO_CONNECT = 5000;
    private static final String TAG = "CachedBluetoothDevice";
    private static final boolean mIsTwsConnectEnabled = false;
    private long mConnectAttempted;
    private final Context mContext;
    BluetoothDevice mDevice;
    private long mHiSyncId;
    private boolean mIsQcom;
    boolean mJustDiscovered;
    private boolean mLocalNapRoleConnected;
    private final LocalBluetoothProfileManager mProfileManager;
    short mRssi;
    private CachedBluetoothDevice mSubDevice;
    public int mTwspBatteryLevel;
    public int mTwspBatteryState;
    private final Object mProfileLock = new Object();
    private final List<LocalBluetoothProfile> mProfiles = new ArrayList();
    private final List<LocalBluetoothProfile> mRemovedProfiles = new ArrayList();
    private final Collection<Callback> mCallbacks = new ArrayList();
    private boolean mIsActiveDeviceA2dp = false;
    private boolean mIsActiveDeviceHeadset = false;
    private boolean mIsActiveDeviceHearingAid = false;
    private final BluetoothAdapter mLocalAdapter = BluetoothAdapter.getDefaultAdapter();

    public interface Callback {
        void onDeviceAttributesChanged();
    }

    private boolean isTwsBatteryAvailable(int i, int i2) {
        return i >= 0 && i2 >= 0;
    }

    CachedBluetoothDevice(Context context, LocalBluetoothProfileManager localBluetoothProfileManager, BluetoothDevice bluetoothDevice) {
        this.mIsQcom = false;
        this.mContext = context;
        this.mProfileManager = localBluetoothProfileManager;
        this.mDevice = bluetoothDevice;
        fillData();
        this.mHiSyncId = 0L;
        this.mTwspBatteryState = -1;
        this.mTwspBatteryLevel = -1;
        this.mIsQcom = context.getPackageManager().hasSystemFeature("oppo.hw.manufacturer.qualcomm");
    }

    private BluetoothDevice getTwsPeerDevice() {
        if (this.mDevice.isTwsPlusDevice()) {
            return BluetoothAdapter.getDefaultAdapter().getRemoteDevice(this.mDevice.getTwsPlusPeerAddress());
        }
        return null;
    }

    private String describe(LocalBluetoothProfile localBluetoothProfile) {
        StringBuilder sb = new StringBuilder();
        sb.append("Address:");
        sb.append(this.mDevice);
        if (localBluetoothProfile != null) {
            sb.append(" Profile:");
            sb.append(localBluetoothProfile);
        }
        return sb.toString();
    }

    void onProfileStateChanged(LocalBluetoothProfile localBluetoothProfile, int i) {
        Log.d(TAG, "onProfileStateChanged: profile " + localBluetoothProfile + ", device=" + this.mDevice + ", newProfileState " + i);
        if (this.mLocalAdapter.getState() == 13) {
            Log.d(TAG, " BT Turninig Off...Profile conn state change ignored...");
            return;
        }
        synchronized (this.mProfileLock) {
            try {
                if (i == 2) {
                    if (localBluetoothProfile instanceof MapProfile) {
                        localBluetoothProfile.setPreferred(this.mDevice, true);
                    }
                    if (!this.mProfiles.contains(localBluetoothProfile)) {
                        this.mRemovedProfiles.remove(localBluetoothProfile);
                        this.mProfiles.add(localBluetoothProfile);
                        if ((localBluetoothProfile instanceof PanProfile) && ((PanProfile) localBluetoothProfile).isLocalRoleNap(this.mDevice)) {
                            this.mLocalNapRoleConnected = true;
                        }
                    }
                } else if ((localBluetoothProfile instanceof MapProfile) && i == 0) {
                    localBluetoothProfile.setPreferred(this.mDevice, false);
                } else if (this.mLocalNapRoleConnected && (localBluetoothProfile instanceof PanProfile) && ((PanProfile) localBluetoothProfile).isLocalRoleNap(this.mDevice) && i == 0) {
                    Log.d(TAG, "Removing PanProfile from device after NAP disconnect");
                    this.mProfiles.remove(localBluetoothProfile);
                    this.mRemovedProfiles.add(localBluetoothProfile);
                    this.mLocalNapRoleConnected = false;
                } else if ((localBluetoothProfile instanceof HeadsetProfile) && i == 0) {
                    this.mTwspBatteryState = -1;
                    this.mTwspBatteryLevel = -1;
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        fetchActiveDevices();
    }

    public void disconnect() {
        synchronized (this.mProfileLock) {
            Iterator<LocalBluetoothProfile> it = this.mProfiles.iterator();
            while (it.hasNext()) {
                disconnect(it.next());
            }
        }
        PbapServerProfile pbapProfile = this.mProfileManager.getPbapProfile();
        if (pbapProfile == null || !isConnectedProfile(pbapProfile)) {
            return;
        }
        pbapProfile.disconnect(this.mDevice);
    }

    public void disconnect(LocalBluetoothProfile localBluetoothProfile) {
        if (localBluetoothProfile.disconnect(this.mDevice)) {
            Log.d(TAG, "Command sent successfully:DISCONNECT " + describe(localBluetoothProfile));
        }
    }

    public void connect(boolean z) {
        if (ensurePaired()) {
            this.mConnectAttempted = SystemClock.elapsedRealtime();
            connectWithoutResettingTimer(z);
        }
    }

    public long getHiSyncId() {
        return this.mHiSyncId;
    }

    public void setHiSyncId(long j) {
        Log.d(TAG, "setHiSyncId: mDevice " + this.mDevice + ", id " + j);
        this.mHiSyncId = j;
    }

    public boolean isHearingAidDevice() {
        return this.mHiSyncId != 0;
    }

    void onBondingDockConnect() {
        connect(false);
    }

    /* JADX WARN: Code duplicated, block: B:34:0x004f A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:39:0x002c A[SYNTHETIC] */
    private void connectWithoutResettingTimer(boolean z) {
        synchronized (this.mProfileLock) {
            if (this.mProfiles.isEmpty()) {
                Log.d(TAG, "No profiles. Maybe we will connect later for device " + this.mDevice);
                return;
            }
            int i = 0;
            for (LocalBluetoothProfile localBluetoothProfile : this.mProfiles) {
                if (z) {
                    if (localBluetoothProfile.accessProfileEnabled()) {
                        if (localBluetoothProfile.isPreferred(this.mDevice)) {
                            i++;
                            connectInt(localBluetoothProfile);
                        }
                    }
                } else if (localBluetoothProfile.isAutoConnectable()) {
                    if (localBluetoothProfile.isPreferred(this.mDevice)) {
                        i++;
                        connectInt(localBluetoothProfile);
                    }
                }
            }
            Log.d(TAG, "Preferred profiles = " + i);
            if (i == 0) {
                connectAutoConnectableProfiles();
            }
        }
    }

    private void connectAutoConnectableProfiles() {
        if (ensurePaired()) {
            synchronized (this.mProfileLock) {
                for (LocalBluetoothProfile localBluetoothProfile : this.mProfiles) {
                    if (localBluetoothProfile.isAutoConnectable()) {
                        localBluetoothProfile.setPreferred(this.mDevice, true);
                        connectInt(localBluetoothProfile);
                    }
                }
            }
        }
    }

    public void connectProfile(LocalBluetoothProfile localBluetoothProfile) {
        this.mConnectAttempted = SystemClock.elapsedRealtime();
        connectInt(localBluetoothProfile);
        refresh();
    }

    synchronized void connectInt(LocalBluetoothProfile localBluetoothProfile) {
        if (ensurePaired()) {
            if (localBluetoothProfile.connect(this.mDevice)) {
                Log.d(TAG, "Command sent successfully:CONNECT " + describe(localBluetoothProfile));
                return;
            }
            Log.i(TAG, "Failed to connect " + localBluetoothProfile.toString() + " to " + getName());
        }
    }

    private boolean ensurePaired() {
        if (getBondState() != 10) {
            return true;
        }
        startPairing();
        return false;
    }

    public boolean startPairing() {
        if (this.mLocalAdapter.isDiscovering()) {
            this.mLocalAdapter.cancelDiscovery();
        }
        return this.mDevice.createBond();
    }

    public void unpair() {
        BluetoothDevice twsPeerDevice;
        int bondState = getBondState();
        if (bondState == 11) {
            this.mDevice.cancelBondProcess();
        }
        if (bondState != 10) {
            BluetoothDevice bluetoothDevice = this.mDevice;
            if (bluetoothDevice.isTwsPlusDevice() && (twsPeerDevice = getTwsPeerDevice()) != null && twsPeerDevice.removeBond()) {
                Log.d(TAG, "Command sent successfully:REMOVE_BOND " + twsPeerDevice.getName());
            }
            if (bluetoothDevice == null || !bluetoothDevice.removeBond()) {
                return;
            }
            Log.d(TAG, "Command sent successfully:REMOVE_BOND " + describe(null));
        }
    }

    public int getProfileConnectionState(LocalBluetoothProfile localBluetoothProfile) {
        if (localBluetoothProfile != null) {
            return localBluetoothProfile.getConnectionStatus(this.mDevice);
        }
        return 0;
    }

    private void fillData() {
        updateProfiles();
        fetchActiveDevices();
        migratePhonebookPermissionChoice();
        migrateMessagePermissionChoice();
        dispatchAttributesChanged();
    }

    public BluetoothDevice getDevice() {
        return this.mDevice;
    }

    public String getAddress() {
        return this.mDevice.getAddress();
    }

    public String getName() {
        String aliasName = this.mDevice.getAliasName();
        return TextUtils.isEmpty(aliasName) ? getAddress() : aliasName;
    }

    public void setName(String str) {
        if (str == null || TextUtils.equals(str, getName())) {
            return;
        }
        this.mDevice.setAlias(str);
        dispatchAttributesChanged();
    }

    public boolean setActive() {
        boolean z;
        A2dpProfile a2dpProfile = this.mProfileManager.getA2dpProfile();
        if (a2dpProfile != null && isConnectedProfile(a2dpProfile) && a2dpProfile.setActiveDevice(getDevice())) {
            Log.i(TAG, "OnPreferenceClickListener: A2DP active device=" + this);
            z = true;
        } else {
            z = false;
        }
        HeadsetProfile headsetProfile = this.mProfileManager.getHeadsetProfile();
        if (headsetProfile != null && isConnectedProfile(headsetProfile) && headsetProfile.setActiveDevice(getDevice())) {
            Log.i(TAG, "OnPreferenceClickListener: Headset active device=" + this);
            z = true;
        }
        HearingAidProfile hearingAidProfile = this.mProfileManager.getHearingAidProfile();
        if (hearingAidProfile == null || !isConnectedProfile(hearingAidProfile) || !hearingAidProfile.setActiveDevice(getDevice())) {
            return z;
        }
        Log.i(TAG, "OnPreferenceClickListener: Hearing Aid active device=" + this);
        return true;
    }

    void refreshName() {
        Log.d(TAG, "Device name: " + getName());
        dispatchAttributesChanged();
    }

    public boolean hasHumanReadableName() {
        return !TextUtils.isEmpty(this.mDevice.getAliasName());
    }

    public int getBatteryLevel() {
        return this.mDevice.getBatteryLevel();
    }

    void refresh() {
        dispatchAttributesChanged();
    }

    public void setJustDiscovered(boolean z) {
        if (this.mJustDiscovered != z) {
            this.mJustDiscovered = z;
            dispatchAttributesChanged();
        }
    }

    public int getBondState() {
        return this.mDevice.getBondState();
    }

    public void onActiveDeviceChanged(boolean z, int i) {
        boolean z2 = false;
        if (i == 1) {
            z2 = this.mIsActiveDeviceHeadset != z;
            this.mIsActiveDeviceHeadset = z;
        } else if (i == 2) {
            z2 = this.mIsActiveDeviceA2dp != z;
            this.mIsActiveDeviceA2dp = z;
        } else if (i == 21) {
            z2 = this.mIsActiveDeviceHearingAid != z;
            this.mIsActiveDeviceHearingAid = z;
        } else {
            Log.w(TAG, "onActiveDeviceChanged: unknown profile " + i + " isActive " + z);
        }
        if (z2) {
            dispatchAttributesChanged();
        }
    }

    void onAudioModeChanged() {
        dispatchAttributesChanged();
    }

    @VisibleForTesting(otherwise = 3)
    public boolean isActiveDevice(int i) {
        if (i == 1) {
            return this.mIsActiveDeviceHeadset;
        }
        if (i == 2) {
            return this.mIsActiveDeviceA2dp;
        }
        if (i == 21) {
            return this.mIsActiveDeviceHearingAid;
        }
        Log.w(TAG, "getActiveDevice: unknown profile " + i);
        return false;
    }

    void setRssi(short s) {
        if (this.mRssi != s) {
            this.mRssi = s;
            dispatchAttributesChanged();
        }
    }

    public boolean isConnected() {
        synchronized (this.mProfileLock) {
            Iterator<LocalBluetoothProfile> it = this.mProfiles.iterator();
            while (it.hasNext()) {
                if (getProfileConnectionState(it.next()) == 2) {
                    return true;
                }
            }
            return false;
        }
    }

    public boolean isConnectedProfile(LocalBluetoothProfile localBluetoothProfile) {
        return getProfileConnectionState(localBluetoothProfile) == 2;
    }

    public boolean isBusy() {
        int profileConnectionState;
        synchronized (this.mProfileLock) {
            Iterator<LocalBluetoothProfile> it = this.mProfiles.iterator();
            do {
                boolean z = true;
                if (it.hasNext()) {
                    profileConnectionState = getProfileConnectionState(it.next());
                    if (profileConnectionState == 1) {
                        break;
                    }
                } else {
                    if (getBondState() != 11) {
                        z = false;
                    }
                    return z;
                }
            } while (profileConnectionState != 3);
            return true;
        }
    }

    private boolean updateProfiles() {
        ParcelUuid[] uuids;
        ParcelUuid[] uuids2 = this.mDevice.getUuids();
        if (uuids2 == null || (uuids = this.mLocalAdapter.getUuids()) == null) {
            return false;
        }
        processPhonebookAccess();
        synchronized (this.mProfileLock) {
            this.mProfileManager.updateProfiles(uuids2, uuids, this.mProfiles, this.mRemovedProfiles, this.mLocalNapRoleConnected, this.mDevice);
        }
        Log.e(TAG, "updating profiles for " + this.mDevice.getAliasName() + ", " + this.mDevice);
        BluetoothClass bluetoothClass = this.mDevice.getBluetoothClass();
        if (bluetoothClass != null) {
            Log.v(TAG, "Class: " + bluetoothClass.toString());
        }
        Log.v(TAG, "UUID:");
        for (ParcelUuid parcelUuid : uuids2) {
            Log.v(TAG, "  " + parcelUuid);
        }
        return true;
    }

    private void fetchActiveDevices() {
        A2dpProfile a2dpProfile = this.mProfileManager.getA2dpProfile();
        if (a2dpProfile != null) {
            this.mIsActiveDeviceA2dp = this.mDevice.equals(a2dpProfile.getActiveDevice());
        }
        HeadsetProfile headsetProfile = this.mProfileManager.getHeadsetProfile();
        if (headsetProfile != null) {
            this.mIsActiveDeviceHeadset = this.mDevice.equals(headsetProfile.getActiveDevice());
        }
        HearingAidProfile hearingAidProfile = this.mProfileManager.getHearingAidProfile();
        if (hearingAidProfile != null) {
            this.mIsActiveDeviceHearingAid = hearingAidProfile.getActiveDevices().contains(this.mDevice);
        }
    }

    void onUuidChanged() {
        long j;
        updateProfiles();
        ParcelUuid[] uuids = this.mDevice.getUuids();
        if (BluetoothUuid.isUuidPresent(uuids, BluetoothUuid.Hogp)) {
            j = 30000;
        } else {
            j = BluetoothUuid.isUuidPresent(uuids, BluetoothUuid.HearingAid) ? MAX_HEARING_AIDS_DELAY_FOR_AUTO_CONNECT : MAX_UUID_DELAY_FOR_AUTO_CONNECT;
        }
        Log.d(TAG, "onUuidChanged: Time since last connect=" + (SystemClock.elapsedRealtime() - this.mConnectAttempted));
        if (!this.mProfiles.isEmpty() && this.mConnectAttempted + j > SystemClock.elapsedRealtime()) {
            connectWithoutResettingTimer(false);
        }
        dispatchAttributesChanged();
    }

    void onBondingStateChanged(int i) {
        if (i == 10) {
            synchronized (this.mProfileLock) {
                this.mProfiles.clear();
            }
            this.mDevice.setPhonebookAccessPermission(0);
            this.mDevice.setMessageAccessPermission(0);
            this.mDevice.setSimAccessPermission(0);
        }
        refresh();
        if (i == 12) {
            if (this.mIsQcom) {
                boolean zIsBondingInitiatedLocally = this.mDevice.isBondingInitiatedLocally();
                Log.w(TAG, "mIsBondingInitiatedLocally" + zIsBondingInitiatedLocally);
                if (zIsBondingInitiatedLocally) {
                    this.mDevice.setBondingInitiatedLocally(false);
                }
                if (this.mDevice.isBluetoothDock()) {
                    onBondingDockConnect();
                    return;
                } else {
                    if (zIsBondingInitiatedLocally) {
                        connect(false);
                        return;
                    }
                    return;
                }
            }
            if (this.mDevice.isBluetoothDock()) {
                onBondingDockConnect();
            } else if (this.mDevice.isBondingInitiatedLocally()) {
                connect(false);
            }
        }
    }

    public BluetoothClass getBtClass() {
        return this.mDevice.getBluetoothClass();
    }

    public List<LocalBluetoothProfile> getProfiles() {
        return Collections.unmodifiableList(this.mProfiles);
    }

    public List<LocalBluetoothProfile> getConnectableProfiles() {
        ArrayList arrayList = new ArrayList();
        synchronized (this.mProfileLock) {
            for (LocalBluetoothProfile localBluetoothProfile : this.mProfiles) {
                if (localBluetoothProfile.accessProfileEnabled()) {
                    arrayList.add(localBluetoothProfile);
                }
            }
        }
        return arrayList;
    }

    public List<LocalBluetoothProfile> getRemovedProfiles() {
        return this.mRemovedProfiles;
    }

    public void registerCallback(Callback callback) {
        synchronized (this.mCallbacks) {
            this.mCallbacks.add(callback);
        }
    }

    public void unregisterCallback(Callback callback) {
        synchronized (this.mCallbacks) {
            this.mCallbacks.remove(callback);
        }
    }

    void dispatchAttributesChanged() {
        synchronized (this.mCallbacks) {
            Iterator<Callback> it = this.mCallbacks.iterator();
            while (it.hasNext()) {
                it.next().onDeviceAttributesChanged();
            }
        }
    }

    public String toString() {
        return this.mDevice.toString();
    }

    public boolean equals(Object obj) {
        if (obj == null || !(obj instanceof CachedBluetoothDevice)) {
            return false;
        }
        return this.mDevice.equals(((CachedBluetoothDevice) obj).mDevice);
    }

    public int hashCode() {
        return this.mDevice.getAddress().hashCode();
    }

    @Override // java.lang.Comparable
    public int compareTo(CachedBluetoothDevice cachedBluetoothDevice) {
        int i = (cachedBluetoothDevice.isConnected() ? 1 : 0) - (isConnected() ? 1 : 0);
        if (i != 0) {
            return i;
        }
        int i2 = (cachedBluetoothDevice.getBondState() == 12 ? 1 : 0) - (getBondState() != 12 ? 0 : 1);
        if (i2 != 0) {
            return i2;
        }
        int i3 = (cachedBluetoothDevice.mJustDiscovered ? 1 : 0) - (this.mJustDiscovered ? 1 : 0);
        if (i3 != 0) {
            return i3;
        }
        int i4 = cachedBluetoothDevice.mRssi - this.mRssi;
        return i4 != 0 ? i4 : getName().compareTo(cachedBluetoothDevice.getName());
    }

    private void migratePhonebookPermissionChoice() {
        SharedPreferences sharedPreferences = this.mContext.getSharedPreferences("bluetooth_phonebook_permission", 0);
        if (sharedPreferences.contains(this.mDevice.getAddress())) {
            if (this.mDevice.getPhonebookAccessPermission() == 0) {
                int i = sharedPreferences.getInt(this.mDevice.getAddress(), 0);
                if (i == 1) {
                    this.mDevice.setPhonebookAccessPermission(1);
                } else if (i == 2) {
                    this.mDevice.setPhonebookAccessPermission(2);
                }
            }
            SharedPreferences.Editor editorEdit = sharedPreferences.edit();
            editorEdit.remove(this.mDevice.getAddress());
            editorEdit.commit();
        }
    }

    private void migrateMessagePermissionChoice() {
        SharedPreferences sharedPreferences = this.mContext.getSharedPreferences("bluetooth_message_permission", 0);
        if (sharedPreferences.contains(this.mDevice.getAddress())) {
            if (this.mDevice.getMessageAccessPermission() == 0) {
                int i = sharedPreferences.getInt(this.mDevice.getAddress(), 0);
                if (i == 1) {
                    this.mDevice.setMessageAccessPermission(1);
                } else if (i == 2) {
                    this.mDevice.setMessageAccessPermission(2);
                }
            }
            SharedPreferences.Editor editorEdit = sharedPreferences.edit();
            editorEdit.remove(this.mDevice.getAddress());
            editorEdit.commit();
        }
    }

    private void processPhonebookAccess() {
        if (this.mDevice.getBondState() != 12) {
            return;
        }
        BluetoothUuid.containsAnyUuid(this.mDevice.getUuids(), PbapServerProfile.PBAB_CLIENT_UUIDS);
    }

    public int getMaxConnectionState() {
        int i;
        synchronized (this.mProfileLock) {
            Iterator<LocalBluetoothProfile> it = getProfiles().iterator();
            i = 0;
            while (it.hasNext()) {
                int profileConnectionState = getProfileConnectionState(it.next());
                if (profileConnectionState > i) {
                    i = profileConnectionState;
                }
            }
        }
        return i;
    }

    public String getConnectionSummary() {
        return getConnectionSummary(false);
    }

    public String getConnectionSummary(boolean z) {
        String percentage;
        int intMetaData;
        int i;
        int profileConnectionState;
        synchronized (this.mProfileLock) {
            Iterator<LocalBluetoothProfile> it = getProfiles().iterator();
            boolean z2 = false;
            boolean z3 = true;
            boolean z4 = true;
            boolean z5 = true;
            while (true) {
                if (it.hasNext()) {
                    LocalBluetoothProfile next = it.next();
                    profileConnectionState = getProfileConnectionState(next);
                    if (profileConnectionState != 0) {
                        if (profileConnectionState == 1) {
                            break;
                        }
                        if (profileConnectionState == 2) {
                            z2 = true;
                        } else if (profileConnectionState == 3) {
                            break;
                        }
                    } else if (next.isProfileReady()) {
                        if ((next instanceof A2dpProfile) || (next instanceof A2dpSinkProfile)) {
                            z3 = false;
                        } else if ((next instanceof HeadsetProfile) || (next instanceof HfpClientProfile)) {
                            z4 = false;
                        } else if (next instanceof HearingAidProfile) {
                            z5 = false;
                        }
                    }
                } else {
                    int intMetaData2 = -1;
                    if (this.mDevice.isTwsPlusDevice() && (i = this.mTwspBatteryState) != -1 && this.mTwspBatteryLevel != -1) {
                        percentage = "TWSP: ".concat(i == 1 ? "Charging, " : "Discharging, ").concat(Utils.formatPercentage(this.mTwspBatteryLevel));
                        Log.i(TAG, "UI string" + percentage);
                    } else {
                        int batteryLevel = getBatteryLevel();
                        percentage = batteryLevel != -1 ? Utils.formatPercentage(batteryLevel) : null;
                    }
                    int i2 = R.string.bluetooth_pairing;
                    if (z2) {
                        if (BluetoothUtils.getBooleanMetaData(this.mDevice, 6)) {
                            intMetaData2 = BluetoothUtils.getIntMetaData(this.mDevice, 10);
                            intMetaData = BluetoothUtils.getIntMetaData(this.mDevice, 11);
                        } else {
                            intMetaData = -1;
                        }
                        if (isTwsBatteryAvailable(intMetaData2, intMetaData)) {
                            i2 = R.string.bluetooth_battery_level_untethered;
                        } else if (percentage != null) {
                            i2 = R.string.bluetooth_battery_level;
                        }
                        if (z3 || z4 || z5) {
                            boolean zIsAudioModeOngoingCall = Utils.isAudioModeOngoingCall(this.mContext);
                            if (this.mIsActiveDeviceHearingAid || ((this.mIsActiveDeviceHeadset && zIsAudioModeOngoingCall) || (this.mIsActiveDeviceA2dp && !zIsAudioModeOngoingCall))) {
                                if (isTwsBatteryAvailable(intMetaData2, intMetaData) && !z) {
                                    i2 = R.string.bluetooth_active_battery_level_untethered;
                                } else if (percentage != null && !z) {
                                    i2 = R.string.bluetooth_active_battery_level;
                                } else {
                                    i2 = R.string.bluetooth_active_no_battery_level;
                                }
                            }
                        }
                    } else {
                        intMetaData = -1;
                    }
                    if (i2 != R.string.bluetooth_pairing || getBondState() == 11) {
                        return isTwsBatteryAvailable(intMetaData2, intMetaData) ? this.mContext.getString(i2, Utils.formatPercentage(intMetaData2), Utils.formatPercentage(intMetaData)) : this.mContext.getString(i2, percentage);
                    }
                    return null;
                }
            }
            return this.mContext.getString(BluetoothUtils.getConnectionStateSummary(profileConnectionState));
        }
    }

    public String getCarConnectionSummary() {
        String str;
        int profileConnectionState;
        synchronized (this.mProfileLock) {
            Iterator<LocalBluetoothProfile> it = getProfiles().iterator();
            boolean z = false;
            boolean z2 = false;
            boolean z3 = false;
            boolean z4 = false;
            while (true) {
                if (it.hasNext()) {
                    LocalBluetoothProfile next = it.next();
                    profileConnectionState = getProfileConnectionState(next);
                    if (profileConnectionState != 0) {
                        if (profileConnectionState == 1) {
                            break;
                        }
                        if (profileConnectionState == 2) {
                            z2 = true;
                        } else if (profileConnectionState == 3) {
                            break;
                        }
                    } else if (next.isProfileReady()) {
                        if ((next instanceof A2dpProfile) || (next instanceof A2dpSinkProfile)) {
                            z3 = true;
                        } else if ((next instanceof HeadsetProfile) || (next instanceof HfpClientProfile)) {
                            z4 = true;
                        } else if (next instanceof HearingAidProfile) {
                            z = true;
                        }
                    }
                } else {
                    int batteryLevel = getBatteryLevel();
                    String percentage = batteryLevel != -1 ? Utils.formatPercentage(batteryLevel) : null;
                    String[] stringArray = this.mContext.getResources().getStringArray(R.array.bluetooth_audio_active_device_summaries);
                    String str2 = stringArray[0];
                    if (this.mIsActiveDeviceA2dp && this.mIsActiveDeviceHeadset) {
                        str = stringArray[1];
                    } else {
                        if (this.mIsActiveDeviceA2dp) {
                            str2 = stringArray[2];
                        }
                        str = this.mIsActiveDeviceHeadset ? stringArray[3] : str2;
                    }
                    if (!z && this.mIsActiveDeviceHearingAid) {
                        return this.mContext.getString(R.string.bluetooth_connected, stringArray[1]);
                    }
                    if (!z2) {
                        if (getBondState() == 11) {
                            return this.mContext.getString(R.string.bluetooth_pairing);
                        }
                        return null;
                    }
                    if (z3 && z4) {
                        return percentage != null ? this.mContext.getString(R.string.bluetooth_connected_no_headset_no_a2dp_battery_level, percentage, str) : this.mContext.getString(R.string.bluetooth_connected_no_headset_no_a2dp, str);
                    }
                    if (z3) {
                        return percentage != null ? this.mContext.getString(R.string.bluetooth_connected_no_a2dp_battery_level, percentage, str) : this.mContext.getString(R.string.bluetooth_connected_no_a2dp, str);
                    }
                    if (z4) {
                        return percentage != null ? this.mContext.getString(R.string.bluetooth_connected_no_headset_battery_level, percentage, str) : this.mContext.getString(R.string.bluetooth_connected_no_headset, str);
                    }
                    return percentage != null ? this.mContext.getString(R.string.bluetooth_connected_battery_level, percentage, str) : this.mContext.getString(R.string.bluetooth_connected, str);
                }
            }
            return this.mContext.getString(BluetoothUtils.getConnectionStateSummary(profileConnectionState));
        }
    }

    public boolean isConnectedA2dpDevice() {
        A2dpProfile a2dpProfile = this.mProfileManager.getA2dpProfile();
        A2dpSinkProfile a2dpSinkProfile = this.mProfileManager.getA2dpSinkProfile();
        Log.i(TAG, "a2dpProfile :" + a2dpProfile + " a2dpSinkProfile :" + a2dpSinkProfile);
        if (a2dpProfile != null) {
            return a2dpProfile.getConnectionStatus(this.mDevice) == 2;
        }
        return a2dpSinkProfile != null && a2dpSinkProfile.getConnectionStatus(this.mDevice) == 2;
    }

    public boolean isConnectedHfpDevice() {
        HeadsetProfile headsetProfile = this.mProfileManager.getHeadsetProfile();
        return headsetProfile != null && headsetProfile.getConnectionStatus(this.mDevice) == 2;
    }

    public boolean isConnectedHearingAidDevice() {
        HearingAidProfile hearingAidProfile = this.mProfileManager.getHearingAidProfile();
        return hearingAidProfile != null && hearingAidProfile.getConnectionStatus(this.mDevice) == 2;
    }

    public CachedBluetoothDevice getSubDevice() {
        return this.mSubDevice;
    }

    public void setSubDevice(CachedBluetoothDevice cachedBluetoothDevice) {
        this.mSubDevice = cachedBluetoothDevice;
    }

    public void switchSubDeviceContent() {
        BluetoothDevice bluetoothDevice = this.mDevice;
        short s = this.mRssi;
        boolean z = this.mJustDiscovered;
        CachedBluetoothDevice cachedBluetoothDevice = this.mSubDevice;
        this.mDevice = cachedBluetoothDevice.mDevice;
        this.mRssi = cachedBluetoothDevice.mRssi;
        this.mJustDiscovered = cachedBluetoothDevice.mJustDiscovered;
        cachedBluetoothDevice.mDevice = bluetoothDevice;
        cachedBluetoothDevice.mRssi = s;
        cachedBluetoothDevice.mJustDiscovered = z;
        fetchActiveDevices();
    }
}
