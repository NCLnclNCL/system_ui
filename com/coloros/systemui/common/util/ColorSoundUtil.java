package com.coloros.systemui.common.util;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;
import java.util.HashMap;

/* JADX INFO: loaded from: classes2.dex */
public class ColorSoundUtil {
    private HashMap<Integer, Integer> mSoundMap = new HashMap<>();
    private SoundPool mSoundPool;

    public ColorSoundUtil() {
        initSoundPool();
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

    public int play(int i, float f, float f2, int i2, int i3, float f3) {
        return this.mSoundPool.play(i, f, f2, i2, i3, f3);
    }

    public void setCompleteListener(SoundPool.OnLoadCompleteListener onLoadCompleteListener) {
        this.mSoundPool.setOnLoadCompleteListener(onLoadCompleteListener);
    }

    public void release() {
        SoundPool soundPool = this.mSoundPool;
        if (soundPool != null) {
            soundPool.release();
            this.mSoundMap.clear();
        }
    }
}
