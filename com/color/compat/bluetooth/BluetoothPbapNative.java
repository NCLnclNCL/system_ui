package com.color.compat.bluetooth;

import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.util.Log;
import androidx.annotation.RequiresApi;
import com.color.inner.bluetooth.BluetoothPbapWrapper;

/* JADX INFO: loaded from: classes2.dex */
public class BluetoothPbapNative {
    private static final String TAG = "BluetoothPbapNative";
    private BluetoothPbapWrapper mBluetoothPbapWrapper;
    private Context mContext;
    private ServiceListener mServiceListener;

    public interface ServiceListener {
        @RequiresApi(api = 29)
        void onServiceConnected(BluetoothPbapNative bluetoothPbapNative);

        @RequiresApi(api = 29)
        void onServiceDisconnected();
    }

    @RequiresApi(api = 29)
    public BluetoothPbapNative(Context context, ServiceListener serviceListener) {
        this.mBluetoothPbapWrapper = null;
        this.mContext = null;
        this.mServiceListener = null;
        this.mContext = context;
        this.mServiceListener = serviceListener;
        this.mBluetoothPbapWrapper = new BluetoothPbapWrapper(context, new PbapWrapperServiceListener());
    }

    @RequiresApi(api = 29)
    public void close() {
        try {
            if (this.mBluetoothPbapWrapper != null) {
                this.mBluetoothPbapWrapper.close();
            }
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
        }
    }

    private final class PbapWrapperServiceListener implements BluetoothPbapWrapper.ServiceListener {
        private PbapWrapperServiceListener() {
        }

        @RequiresApi(api = 29)
        public void onServiceConnected(BluetoothPbapWrapper bluetoothPbapWrapper) {
            if (BluetoothPbapNative.this.mServiceListener != null) {
                BluetoothPbapNative.this.mServiceListener.onServiceConnected(BluetoothPbapNative.this);
            }
        }

        @RequiresApi(api = 29)
        public void onServiceDisconnected() {
            if (BluetoothPbapNative.this.mServiceListener != null) {
                BluetoothPbapNative.this.mServiceListener.onServiceDisconnected();
            }
        }
    }

    @RequiresApi(api = 29)
    public boolean disconnect(BluetoothDevice bluetoothDevice) {
        try {
            if (this.mBluetoothPbapWrapper != null) {
                return this.mBluetoothPbapWrapper.disconnect(bluetoothDevice);
            }
            return false;
        } catch (Throwable th) {
            Log.e(TAG, th.toString());
            return false;
        }
    }

    @RequiresApi(api = 29)
    public boolean isConnected(BluetoothDevice bluetoothDevice) {
        try {
            if (this.mBluetoothPbapWrapper != null) {
                return this.mBluetoothPbapWrapper.isConnected(bluetoothDevice);
            }
            return false;
        } catch (Exception e) {
            Log.e(TAG, e.toString());
            return false;
        }
    }
}
