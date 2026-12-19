package com.coloros.systemui.common.manager;

import android.app.AppGlobals;
import android.content.ContentResolver;
import android.media.SoundPool;
import android.provider.Settings;
import android.util.Log;
import com.coloros.systemui.common.util.ColorSoundUtil;
import com.coloros.systemui.notification.observer.GlobalDeleteSoundObserver;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/* JADX INFO: loaded from: classes2.dex */
public class ColorDeleteSoundManager {
    public static final String SOUND_NAME = "global_delete_sound";
    public static final String SOUND_PATH = "/system/media/audio/ui/global_delete.ogg";
    private static final String TAG = "ColorDeleteSoundManager";
    private static final int THREAD_COUNT = 1;
    private ColorSoundUtil mColorSoundUtil;
    private int mDeleteSoundId;
    private boolean mDeleteSoundSwitch;
    private GlobalDeleteSoundObserver mGlobalDeleteSoundObserver;
    private boolean mPrepared;
    private ContentResolver mResolver;
    private final ExecutorService mSoundEexecutor;

    public static final class ColorDeleteSoundManagerHolder {
        public static final ColorDeleteSoundManager INSTANCE = new ColorDeleteSoundManager();
    }

    public void init() {
        this.mSoundEexecutor.execute(new Runnable() { // from class: com.coloros.systemui.common.manager.-$$Lambda$ColorDeleteSoundManager$4QbUzqpCObRBAzY0WqeBONjsiGo
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$init$0$ColorDeleteSoundManager();
            }
        });
    }

    public static ColorDeleteSoundManager getInstance() {
        return ColorDeleteSoundManagerHolder.INSTANCE;
    }

    private ColorDeleteSoundManager() {
        this.mGlobalDeleteSoundObserver = new GlobalDeleteSoundObserver() { // from class: com.coloros.systemui.common.manager.ColorDeleteSoundManager.2
            @Override // com.coloros.systemui.common.observer.AbstractObserver
            protected void onChange(boolean z) {
                super.onChange(z);
                ColorDeleteSoundManager.this.updateDeleteSoundSwitch();
            }
        };
        this.mSoundEexecutor = Executors.newFixedThreadPool(1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: initData, reason: merged with bridge method [inline-methods] */
    public void lambda$init$0$ColorDeleteSoundManager() {
        if (this.mPrepared) {
            return;
        }
        this.mResolver = AppGlobals.getInitialApplication().getContentResolver();
        this.mGlobalDeleteSoundObserver.registerForUserSwitch(AppGlobals.getInitialApplication(), false);
        this.mDeleteSoundSwitch = Settings.Secure.getIntForUser(this.mResolver, "global_delete_sound", 1, -2) == 1;
        this.mColorSoundUtil = new ColorSoundUtil();
        this.mDeleteSoundId = this.mColorSoundUtil.loadFile(SOUND_PATH, 1);
        this.mColorSoundUtil.setCompleteListener(new SoundPool.OnLoadCompleteListener() { // from class: com.coloros.systemui.common.manager.ColorDeleteSoundManager.1
            @Override // android.media.SoundPool.OnLoadCompleteListener
            public void onLoadComplete(SoundPool soundPool, int i, int i2) {
                ColorDeleteSoundManager.this.mPrepared = true;
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateDeleteSoundSwitch() {
        this.mSoundEexecutor.execute(new Runnable() { // from class: com.coloros.systemui.common.manager.-$$Lambda$ColorDeleteSoundManager$tCJ8KXZxV181BRbrtNl5EayQuAw
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$updateDeleteSoundSwitch$1$ColorDeleteSoundManager();
            }
        });
    }

    public /* synthetic */ void lambda$updateDeleteSoundSwitch$1$ColorDeleteSoundManager() {
        this.mDeleteSoundSwitch = Settings.Secure.getIntForUser(this.mResolver, "global_delete_sound", 1, -2) == 1;
        Log.d(TAG, "onChange: mDeleteSoundSwitchObserver mDeleteSoundSwitch = " + this.mDeleteSoundSwitch);
    }

    public void playBackground() {
        this.mSoundEexecutor.execute(new Runnable() { // from class: com.coloros.systemui.common.manager.-$$Lambda$ColorDeleteSoundManager$wSKpoDt3hcsXAT7MFxC3l8d_I5M
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$playBackground$2$ColorDeleteSoundManager();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: play, reason: merged with bridge method [inline-methods] */
    public void lambda$playBackground$2$ColorDeleteSoundManager() {
        int i;
        Log.d(TAG, "play: mDeleteSoundSwitch " + this.mDeleteSoundSwitch + " mDeleteSoundId: " + this.mDeleteSoundId + " mPrepared：" + this.mPrepared);
        if (this.mDeleteSoundSwitch && (i = this.mDeleteSoundId) != 0 && this.mPrepared && this.mColorSoundUtil.play(i, 1.0f, 1.0f, 1, 0, 1.0f) == 0) {
            release();
        }
    }

    public void release() {
        Log.d(TAG, "release");
        this.mPrepared = false;
        this.mDeleteSoundId = 0;
        this.mColorSoundUtil.release();
    }
}
