package com.color.compat.deepthinker;

import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import androidx.annotation.RequiresApi;
import com.coloros.deepthinker.sdk.aidl.proton.deepsleep.DeepSleepPredictResult;
import com.coloros.deepthinker.sdk.aidl.proton.deepsleep.IDeepSleepPredict;
import com.coloros.deepthinker.sdk.aidl.proton.deepsleep.SleepRecord;
import com.coloros.deepthinker.sdk.aidl.proton.deepsleep.TotalPredictResult;

/* JADX INFO: loaded from: classes2.dex */
@RequiresApi(api = 29)
public interface IDeepSleepPredictNative extends IDeepSleepPredict {
    DeepSleepPredictResult getPredictResultWithFeedBack() throws RemoteException;

    public static abstract class Stub extends IDeepSleepPredict.Stub implements IDeepSleepPredictNative {
        private static final String DESCRIPTOR = "com.coloros.deepthinker.sdk.aidl.proton.deepsleep.IDeepSleepPredict";
        static final int TRANSACTION_getDeepSleepPredictResult = 1;
        static final int TRANSACTION_getDeepSleepTotalPredictResult = 3;
        static final int TRANSACTION_getLastDeepSleepRecord = 2;
        static final int TRANSACTION_getPredictResultWithFeedBack = 4;

        /* JADX WARN: Multi-variable type inference failed */
        public Stub() {
            attachInterface(this, DESCRIPTOR);
        }

        public static IDeepSleepPredictNative asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface(DESCRIPTOR);
            if (iInterfaceQueryLocalInterface instanceof IDeepSleepPredictNative) {
                return (IDeepSleepPredictNative) iInterfaceQueryLocalInterface;
            }
            return new Proxy(iBinder);
        }

        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) throws RemoteException {
            if (i == 4) {
                parcel.enforceInterface(DESCRIPTOR);
                DeepSleepPredictResult predictResultWithFeedBack = getPredictResultWithFeedBack();
                parcel2.writeNoException();
                if (predictResultWithFeedBack != null) {
                    parcel2.writeInt(1);
                    predictResultWithFeedBack.writeToParcel(parcel2, 1);
                } else {
                    parcel2.writeInt(0);
                }
                return true;
            }
            return super.onTransact(i, parcel, parcel2, i2);
        }

        private static class Proxy implements IDeepSleepPredictNative {
            private IBinder mRemote;

            Proxy(IBinder iBinder) {
                this.mRemote = iBinder;
            }

            public IBinder asBinder() {
                return this.mRemote;
            }

            public DeepSleepPredictResult getDeepSleepPredictResult() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(1, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    if (parcelObtain2.readInt() != 0) {
                        return (DeepSleepPredictResult) DeepSleepPredictResult.CREATOR.createFromParcel(parcelObtain2);
                    }
                    return null;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            public SleepRecord getLastDeepSleepRecord() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(2, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    if (parcelObtain2.readInt() != 0) {
                        return (SleepRecord) SleepRecord.CREATOR.createFromParcel(parcelObtain2);
                    }
                    return null;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            public TotalPredictResult getDeepSleepTotalPredictResult() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(3, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    if (parcelObtain2.readInt() != 0) {
                        return (TotalPredictResult) TotalPredictResult.CREATOR.createFromParcel(parcelObtain2);
                    }
                    return null;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.color.compat.deepthinker.IDeepSleepPredictNative
            public DeepSleepPredictResult getPredictResultWithFeedBack() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(4, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    if (parcelObtain2.readInt() != 0) {
                        return (DeepSleepPredictResult) DeepSleepPredictResult.CREATOR.createFromParcel(parcelObtain2);
                    }
                    return null;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }
        }
    }
}
