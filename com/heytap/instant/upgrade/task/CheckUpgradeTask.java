package com.heytap.instant.upgrade.task;

import android.content.Context;
import android.os.AsyncTask;
import com.heytap.instant.upgrade.IOpenIdProvider;
import com.heytap.instant.upgrade.exception.UpgradeException;
import com.heytap.instant.upgrade.inner.DefaultExceptionHandler;
import com.heytap.instant.upgrade.inner.IExceptionHandler;
import com.heytap.instant.upgrade.model.PhoneInfo;
import com.heytap.instant.upgrade.model.UpgradeInfo;
import com.heytap.instant.upgrade.util.http.UpgradeResponse;

/* JADX INFO: loaded from: classes.dex */
public class CheckUpgradeTask extends AsyncTask<Boolean, Integer, UpgradeException> {
    private static final int MAX_RETRY_COUNT = 3;
    private IExceptionHandler mCheckExceptionHandler;
    private Context mContext;
    private IOpenIdProvider mOpenIdProvider;
    private ICheckListener m_listenerCheckUpgrade;
    private PhoneInfo m_phoneInfo;
    private UpgradeInfo m_upgradeInfo;
    private UpgradeResponse response;

    public interface ICheckListener {
        void onCheckError(UpgradeException upgradeException);

        void onCheckStart();

        void onCheckUpgradeComplete(boolean z, UpgradeInfo upgradeInfo);
    }

    public CheckUpgradeTask(Context context, PhoneInfo phoneInfo, ICheckListener iCheckListener, IExceptionHandler iExceptionHandler) {
        this(context, phoneInfo, iCheckListener, iExceptionHandler, null);
    }

    public CheckUpgradeTask(Context context, PhoneInfo phoneInfo, ICheckListener iCheckListener, IExceptionHandler iExceptionHandler, IOpenIdProvider iOpenIdProvider) {
        this.mContext = null;
        this.m_upgradeInfo = new UpgradeInfo();
        this.mCheckExceptionHandler = new DefaultExceptionHandler();
        this.mContext = context;
        this.m_phoneInfo = phoneInfo;
        this.m_listenerCheckUpgrade = iCheckListener;
        this.mOpenIdProvider = iOpenIdProvider;
        if (iExceptionHandler != null) {
            this.mCheckExceptionHandler = iExceptionHandler;
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:3:0x0006, code lost:
    
        r3 = new java.lang.StringBuilder();
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private void realRequestCheckUpgrade() throws java.lang.Throwable {
        /*
            Method dump skipped, instruction units count: 607
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.heytap.instant.upgrade.task.CheckUpgradeTask.realRequestCheckUpgrade():void");
    }

    @Override // android.os.AsyncTask
    public UpgradeException doInBackground(Boolean... boolArr) throws Throwable {
        try {
            realRequestCheckUpgrade();
            return null;
        } catch (UpgradeException e) {
            return e;
        }
    }

    @Override // android.os.AsyncTask
    protected void onCancelled() {
        super.onCancelled();
    }

    @Override // android.os.AsyncTask
    public void onPostExecute(UpgradeException upgradeException) {
        UpgradeResponse upgradeResponse;
        super.onPostExecute(upgradeException);
        if (isCancelled()) {
            return;
        }
        if (upgradeException != null || (upgradeResponse = this.response) == null) {
            ICheckListener iCheckListener = this.m_listenerCheckUpgrade;
            if (iCheckListener != null) {
                iCheckListener.onCheckError(upgradeException);
                return;
            }
            return;
        }
        ICheckListener iCheckListener2 = this.m_listenerCheckUpgrade;
        if (iCheckListener2 != null) {
            iCheckListener2.onCheckUpgradeComplete(upgradeResponse.code == 0, this.m_upgradeInfo);
        }
    }

    @Override // android.os.AsyncTask
    public void onPreExecute() {
        super.onPreExecute();
        ICheckListener iCheckListener = this.m_listenerCheckUpgrade;
        if (iCheckListener != null) {
            iCheckListener.onCheckStart();
        }
    }
}
