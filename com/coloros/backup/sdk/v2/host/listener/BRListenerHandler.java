package com.coloros.backup.sdk.v2.host.listener;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.coloros.backup.sdk.v2.common.utils.BRLog;
import com.coloros.backup.sdk.v2.common.utils.StaticHandler;
import com.coloros.backup.sdk.v2.host.BRPluginProxy;
import com.coloros.backup.sdk.v2.host.BRPluginServiceInfo;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

/* JADX INFO: loaded from: classes2.dex */
public class BRListenerHandler implements BRListener {
    private static final boolean DEBUG = false;
    private static final int MSG_ON_ALL_END = 4;
    private static final int MSG_ON_CREATE = 0;
    private static final int MSG_ON_END = 3;
    private static final int MSG_ON_ERROR = 6;
    private static final int MSG_ON_PREPARE = 1;
    private static final int MSG_ON_PREVIEW = 7;
    private static final int MSG_ON_PROGRESS_CHANGED = 5;
    private static final int MSG_ON_START = 2;
    private static final String TAG = "BRListenerHandler";
    private BRListener mBRListener;
    private Handler mHandler;
    private HashMap<String, Boolean> mRecordMap = new HashMap<>();
    private HashMap<String, ArrayList<String>> mParentChildRelationshipMap = new HashMap<>();
    private HashMap<String, Message> mWaitMsgMap = new HashMap<>();

    private class Agrs {
        Object[] objects;

        public Agrs(Object... objArr) {
            this.objects = objArr;
        }
    }

    private static class WorkHandler extends StaticHandler<BRListenerHandler> {
        public WorkHandler(BRListenerHandler bRListenerHandler, Looper looper) {
            super(bRListenerHandler, looper);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.coloros.backup.sdk.v2.common.utils.StaticHandler
        public void handleMessage(Message message, BRListenerHandler bRListenerHandler) {
            Object[] objArr = ((Agrs) message.obj).objects;
            BRListener bRListener = bRListenerHandler.mBRListener;
            if (bRListener == null) {
                BRLog.w(BRListenerHandler.TAG, "listener == null, msg:" + message);
            }
            switch (message.what) {
                case 0:
                    bRListener.onPluginCreate((BRPluginProxy) objArr[0], (Bundle) objArr[1]);
                    break;
                case 1:
                    bRListener.onPluginPrepare((BRPluginProxy) objArr[0], (Bundle) objArr[1]);
                    break;
                case 2:
                    bRListener.onPluginStart((BRPluginProxy) objArr[0], (Bundle) objArr[1]);
                    break;
                case 3:
                    bRListener.onPluginEnd((BRPluginProxy) objArr[0], (Bundle) objArr[1]);
                    break;
                case 4:
                    bRListener.onAllEnd((Bundle) objArr[0]);
                    break;
                case 5:
                    bRListener.onProgressChanged((BRPluginProxy) objArr[0], (Bundle) objArr[1]);
                    break;
                case 6:
                    bRListener.onError((BRPluginProxy) objArr[0], (Bundle) objArr[1]);
                    break;
                case 7:
                    bRListener.onPluginPreview((BRPluginProxy) objArr[0], (Bundle) objArr[1]);
                    break;
            }
        }
    }

    public BRListenerHandler(Looper looper) {
        this.mHandler = new WorkHandler(this, looper);
    }

    public void setListener(BRListener bRListener) {
        this.mBRListener = bRListener;
    }

    public void onPluginAdd(BRPluginServiceInfo bRPluginServiceInfo, Bundle bundle) {
        synchronized (getClass()) {
            initRecordPlugin(bRPluginServiceInfo);
        }
    }

    @Override // com.coloros.backup.sdk.v2.host.listener.BRListener
    public void onPluginCreate(BRPluginProxy bRPluginProxy, Bundle bundle) {
        this.mHandler.obtainMessage(0, new Agrs(bRPluginProxy, bundle)).sendToTarget();
    }

    @Override // com.coloros.backup.sdk.v2.host.listener.BRListener
    public void onPluginPreview(BRPluginProxy bRPluginProxy, Bundle bundle) {
        this.mHandler.obtainMessage(7, new Agrs(bRPluginProxy, bundle)).sendToTarget();
    }

    @Override // com.coloros.backup.sdk.v2.host.listener.BRListener
    public void onPluginPrepare(BRPluginProxy bRPluginProxy, Bundle bundle) {
        this.mHandler.obtainMessage(1, new Agrs(bRPluginProxy, bundle)).sendToTarget();
    }

    @Override // com.coloros.backup.sdk.v2.host.listener.BRListener
    public void onPluginStart(BRPluginProxy bRPluginProxy, Bundle bundle) {
        this.mHandler.obtainMessage(2, new Agrs(bRPluginProxy, bundle)).sendToTarget();
    }

    @Override // com.coloros.backup.sdk.v2.host.listener.BRListener
    public void onPluginEnd(BRPluginProxy bRPluginProxy, Bundle bundle) {
        synchronized (getClass()) {
            setTrueInRecord(bRPluginProxy);
            BRPluginServiceInfo serviceInfo = bRPluginProxy.getServiceInfo();
            if (isAllParentAndChildEnd(bRPluginProxy)) {
                if (serviceInfo.isParent()) {
                    this.mHandler.obtainMessage(3, new Agrs(bRPluginProxy, bundle)).sendToTarget();
                } else {
                    Message message = this.mWaitMsgMap.get(serviceInfo.getParentID());
                    if (message != null) {
                        message.sendToTarget();
                    }
                }
            } else if (serviceInfo.isParent()) {
                this.mWaitMsgMap.put(serviceInfo.getUniqueID(), this.mHandler.obtainMessage(3, new Agrs(bRPluginProxy, bundle)));
            }
        }
    }

    @Override // com.coloros.backup.sdk.v2.host.listener.BRListener
    public void onAllEnd(Bundle bundle) {
        BRLog.d(TAG, "onAllEnd");
        this.mHandler.obtainMessage(4, new Agrs(bundle)).sendToTarget();
    }

    @Override // com.coloros.backup.sdk.v2.host.listener.BRListener
    public void onProgressChanged(BRPluginProxy bRPluginProxy, Bundle bundle) {
        this.mHandler.obtainMessage(5, new Agrs(bRPluginProxy, bundle)).sendToTarget();
    }

    @Override // com.coloros.backup.sdk.v2.host.listener.BRListener
    public void onError(BRPluginProxy bRPluginProxy, Bundle bundle) {
        this.mHandler.obtainMessage(6, new Agrs(bRPluginProxy, bundle)).sendToTarget();
    }

    private void initRecordPlugin(BRPluginServiceInfo bRPluginServiceInfo) {
        String uniqueID = bRPluginServiceInfo.getUniqueID();
        this.mRecordMap.put(uniqueID, false);
        if (bRPluginServiceInfo.isParent()) {
            return;
        }
        String parentID = bRPluginServiceInfo.getParentID();
        ArrayList<String> arrayList = this.mParentChildRelationshipMap.get(parentID);
        if (arrayList == null) {
            arrayList = new ArrayList<>();
            this.mParentChildRelationshipMap.put(parentID, arrayList);
        }
        arrayList.add(uniqueID);
    }

    private void setTrueInRecord(BRPluginProxy bRPluginProxy) {
        this.mRecordMap.put(bRPluginProxy.getServiceInfo().getUniqueID(), true);
    }

    private boolean isAllParentAndChildEnd(BRPluginProxy bRPluginProxy) {
        String uniqueID;
        BRPluginServiceInfo serviceInfo = bRPluginProxy.getServiceInfo();
        if (!serviceInfo.isParent()) {
            uniqueID = serviceInfo.getParentID();
        } else {
            uniqueID = serviceInfo.getUniqueID();
        }
        Boolean bool = this.mRecordMap.get(uniqueID);
        if (bool == null || !bool.booleanValue()) {
            return false;
        }
        ArrayList<String> arrayList = this.mParentChildRelationshipMap.get(uniqueID);
        if (arrayList == null) {
            return true;
        }
        Iterator<String> it = arrayList.iterator();
        while (it.hasNext()) {
            Boolean bool2 = this.mRecordMap.get(it.next());
            if (bool2 == null || !bool2.booleanValue()) {
                return false;
            }
        }
        return true;
    }
}
