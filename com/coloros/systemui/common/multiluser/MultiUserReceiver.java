package com.coloros.systemui.common.multiluser;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.receiver.AbstractReceiver;
import com.coloros.systemui.common.receiver.IReceiverListener;

/* JADX INFO: loaded from: classes2.dex */
public class MultiUserReceiver extends AbstractReceiver {
    private static volatile MultiUserReceiver sInstance;
    private int mCurrentUserId;

    private MultiUserReceiver() {
        addListener(new IReceiverListener() { // from class: com.coloros.systemui.common.multiluser.-$$Lambda$MultiUserReceiver$edaEhs_auNIgU0-nR8XoHSlxpW4
            @Override // com.coloros.systemui.common.receiver.IReceiverListener
            public final void onReceive(Context context, Intent intent) {
                this.f$0.handleReceive(context, intent);
            }
        });
    }

    public static MultiUserReceiver getInstance() {
        if (sInstance == null) {
            synchronized (MultiUserReceiver.class) {
                if (sInstance == null) {
                    sInstance = new MultiUserReceiver();
                }
            }
        }
        return sInstance;
    }

    @Override // com.coloros.systemui.common.receiver.AbstractReceiver
    protected String[] getActions() {
        return new String[]{"android.intent.action.USER_ADDED", "android.intent.action.USER_SWITCHED", "android.intent.action.USER_UNLOCKED", "android.intent.action.USER_PRESENT"};
    }

    @Override // com.coloros.systemui.common.receiver.AbstractReceiver
    protected void afterRegister(Context context) {
        super.afterRegister(context);
        this.mCurrentUserId = ActivityManager.getCurrentUser();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
    public void handleReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (TextUtils.isEmpty(action)) {
            return;
        }
        LogUtil.normal(LogUtil.TAG_COMMON, this.TAG, "action = " + action);
        byte b = -1;
        switch (action.hashCode()) {
            case 823795052:
                if (action.equals("android.intent.action.USER_PRESENT")) {
                    b = 3;
                }
                break;
            case 833559602:
                if (action.equals("android.intent.action.USER_UNLOCKED")) {
                    b = 2;
                }
                break;
            case 959232034:
                if (action.equals("android.intent.action.USER_SWITCHED")) {
                    b = 1;
                }
                break;
            case 1121780209:
                if (action.equals("android.intent.action.USER_ADDED")) {
                    b = 0;
                }
                break;
        }
        if (b == 0) {
            MultiUserManager.getInstance().dispatchAdded();
            return;
        }
        if (b != 1) {
            if (b == 2) {
                MultiUserManager.getInstance().dispatchUnlocked();
                return;
            } else {
                if (b != 3) {
                    return;
                }
                MultiUserManager.getInstance().dispatchPresent();
                return;
            }
        }
        this.mCurrentUserId = intent.getIntExtra("android.intent.extra.user_handle", 0);
        LogUtil.normal(LogUtil.TAG_COMMON, this.TAG, "currentUserId = " + this.mCurrentUserId);
        MultiUserManager.getInstance().dispatchSwitched(this.mCurrentUserId);
    }

    public int getCurrentUserId() {
        return this.mCurrentUserId;
    }
}
