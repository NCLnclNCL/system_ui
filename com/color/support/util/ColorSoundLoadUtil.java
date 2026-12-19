package com.color.support.util;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.provider.Settings;
import java.util.HashMap;

/* JADX INFO: loaded from: classes2.dex */
public class ColorSoundLoadUtil {
    private static ColorSoundLoadUtil sInstance;
    private HashMap<Integer, Integer> mSoundMap = new HashMap<>();
    private SoundPool mSoundPool;

    private ColorSoundLoadUtil() {
        initSoundPool();
    }

    public static synchronized ColorSoundLoadUtil getInstance() {
        if (sInstance == null) {
            sInstance = new ColorSoundLoadUtil();
        }
        return sInstance;
    }

    private void initSoundPool() {
        SoundPool.Builder builder = new SoundPool.Builder();
        AudioAttributes audioAttributesBuild = new AudioAttributes.Builder().setLegacyStreamType(1).build();
        builder.setMaxStreams(1);
        builder.setAudioAttributes(audioAttributesBuild);
        this.mSoundPool = builder.build();
    }

    public int loadSoundFile(Context context, int i) {
        if (this.mSoundMap.containsKey(Integer.valueOf(i))) {
            return this.mSoundMap.get(Integer.valueOf(i)).intValue();
        }
        int iLoad = this.mSoundPool.load(context, i, 0);
        this.mSoundMap.put(Integer.valueOf(i), Integer.valueOf(iLoad));
        return iLoad;
    }

    public int loadFile(String str, int i) {
        return this.mSoundPool.load(str, i);
    }

    public void play(Context context, int i, float f, float f2, int i2, int i3, float f3) {
        if (querySoundEffectsEnabled(context)) {
            this.mSoundPool.play(i, f, f2, i2, i3, f3);
        }
    }

    public void setCompleteListener(SoundPool.OnLoadCompleteListener onLoadCompleteListener) {
        this.mSoundPool.setOnLoadCompleteListener(onLoadCompleteListener);
    }

    private boolean querySoundEffectsEnabled(Context context) {
        return Settings.System.getInt(context.getContentResolver(), "sound_effects_enabled", 0) != 0;
    }
}
