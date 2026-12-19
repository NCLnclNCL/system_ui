package com.coloros.systemui.aod.aodclock.helper;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.util.SparseArray;
import android.util.SparseIntArray;
import com.android.systemui.R;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
public class AodDrawableHelper {
    private static final int CLOCK_NUM_SIZE = 10;
    private static final int HORIZONTAL_ONE_SIZE = 5;
    private static final int HORIZONTAL_TWO_SIZE = 3;
    private static final int VERTICAL_ONE_SIZE = 5;
    private static AodDrawableHelper sAodDrawableHelper;
    private Context mContext;
    private String mDefaultName;
    private SparseIntArray mHorizontalOneBg;
    private SparseArray<ArrayList<Integer>> mHorizontalOneClock;
    private SparseIntArray mHorizontalOneColon;
    private SparseIntArray mHorizontalTwoBg;
    private SparseArray<ArrayList<Integer>> mHorizontalTwoClock;
    private SparseIntArray mHorizontalTwoColon;
    private String mPackageName;
    private Resources mResources;
    private SparseIntArray mVerticalOneBg;
    private SparseArray<ArrayList<Integer>> mVerticalOneClock;

    public static AodDrawableHelper getInstance(Context context) {
        if (sAodDrawableHelper == null) {
            sAodDrawableHelper = new AodDrawableHelper(context);
        }
        return sAodDrawableHelper;
    }

    private AodDrawableHelper(Context context) {
        this.mContext = context;
        this.mPackageName = this.mContext.getPackageName();
        this.mDefaultName = this.mContext.getString(R.string.aod_clock_default_time);
        this.mResources = this.mContext.getResources();
        initVerticalOneDrawable();
        initHorizontalOne();
    }

    private void initVerticalOneDrawable() {
        initVerticalOneBg();
        initVerticalOneClock();
    }

    private int getResourceId(String str, int i) {
        int identifier = this.mResources.getIdentifier(str + '_' + i, "drawable", this.mPackageName);
        if (identifier > 0) {
            return identifier;
        }
        return this.mResources.getIdentifier(this.mDefaultName + '_' + i, "drawable", this.mPackageName);
    }

    private void initVerticalOneClock() {
        this.mVerticalOneClock = new SparseArray<>();
        ArrayList<Integer> arrayList = new ArrayList<>();
        ArrayList<Integer> arrayList2 = new ArrayList<>();
        ArrayList<Integer> arrayList3 = new ArrayList<>();
        ArrayList<Integer> arrayList4 = new ArrayList<>();
        ArrayList<Integer> arrayList5 = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            arrayList.add(i, Integer.valueOf(getResourceId(this.mContext.getString(R.string.aod_clock_vertical_one_time_one), i)));
            arrayList2.add(i, Integer.valueOf(getResourceId(this.mContext.getString(R.string.aod_clock_vertical_one_time_two), i)));
            arrayList3.add(i, Integer.valueOf(getResourceId(this.mContext.getString(R.string.aod_clock_vertical_one_time_three), i)));
            arrayList4.add(i, Integer.valueOf(getResourceId(this.mContext.getString(R.string.aod_clock_vertical_one_time_four), i)));
            arrayList5.add(i, Integer.valueOf(getResourceId(this.mContext.getString(R.string.aod_clock_vertical_one_time_five), i)));
        }
        this.mVerticalOneClock.put(0, arrayList);
        this.mVerticalOneClock.put(1, arrayList2);
        this.mVerticalOneClock.put(2, arrayList3);
        this.mVerticalOneClock.put(3, arrayList4);
        this.mVerticalOneClock.put(4, arrayList5);
    }

    private void initVerticalOneBg() {
        this.mVerticalOneBg = new SparseIntArray();
        TypedArray typedArrayObtainTypedArray = this.mContext.getResources().obtainTypedArray(R.array.aod_clock_vertical_one_bg);
        for (int i = 0; i < 5; i++) {
            this.mVerticalOneBg.put(i, typedArrayObtainTypedArray.getResourceId(i, -1));
        }
        typedArrayObtainTypedArray.recycle();
    }

    public SparseArray<ArrayList<Integer>> getVerticalOneClock() {
        if (this.mVerticalOneClock == null) {
            initVerticalOneClock();
        }
        return this.mVerticalOneClock;
    }

    public SparseIntArray getVerticalOneBg() {
        if (this.mVerticalOneBg == null) {
            initVerticalOneBg();
        }
        return this.mVerticalOneBg;
    }

    private void initHorizontalOne() {
        initHorizontalOneBg();
        initHorizontalOneClock();
        initHorizontalOneColon();
    }

    private void initHorizontalOneClock() {
        this.mHorizontalOneClock = new SparseArray<>();
        ArrayList<Integer> arrayList = new ArrayList<>();
        ArrayList<Integer> arrayList2 = new ArrayList<>();
        ArrayList<Integer> arrayList3 = new ArrayList<>();
        ArrayList<Integer> arrayList4 = new ArrayList<>();
        ArrayList<Integer> arrayList5 = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            arrayList.add(i, Integer.valueOf(getResourceId(this.mContext.getString(R.string.aod_clock_horizontal_one_time_one), i)));
            arrayList2.add(i, Integer.valueOf(getResourceId(this.mContext.getString(R.string.aod_clock_horizontal_one_time_two), i)));
            arrayList3.add(i, Integer.valueOf(getResourceId(this.mContext.getString(R.string.aod_clock_horizontal_one_time_three), i)));
            arrayList4.add(i, Integer.valueOf(getResourceId(this.mContext.getString(R.string.aod_clock_horizontal_one_time_four), i)));
            arrayList5.add(i, Integer.valueOf(getResourceId(this.mContext.getString(R.string.aod_clock_horizontal_one_time_five), i)));
        }
        this.mHorizontalOneClock.put(0, arrayList);
        this.mHorizontalOneClock.put(1, arrayList2);
        this.mHorizontalOneClock.put(2, arrayList3);
        this.mHorizontalOneClock.put(3, arrayList4);
        this.mHorizontalOneClock.put(4, arrayList5);
    }

    private void initHorizontalOneColon() {
        this.mHorizontalOneColon = new SparseIntArray();
        TypedArray typedArrayObtainTypedArray = this.mContext.getResources().obtainTypedArray(R.array.aod_clock_horizontal_one_colon);
        for (int i = 0; i < 5; i++) {
            this.mHorizontalOneColon.put(i, typedArrayObtainTypedArray.getResourceId(i, -1));
        }
        typedArrayObtainTypedArray.recycle();
    }

    private void initHorizontalOneBg() {
        this.mHorizontalOneBg = new SparseIntArray();
        TypedArray typedArrayObtainTypedArray = this.mContext.getResources().obtainTypedArray(R.array.aod_clock_horizontal_one_bg);
        for (int i = 0; i < 5; i++) {
            this.mHorizontalOneBg.put(i, typedArrayObtainTypedArray.getResourceId(i, -1));
        }
        typedArrayObtainTypedArray.recycle();
    }

    public SparseArray<ArrayList<Integer>> getHorizontalOneClock() {
        if (this.mHorizontalOneClock == null) {
            initHorizontalOneClock();
        }
        return this.mHorizontalOneClock;
    }

    public SparseIntArray getHorizontalOneColon() {
        if (this.mHorizontalOneColon == null) {
            initHorizontalOneColon();
        }
        return this.mHorizontalOneColon;
    }

    public SparseIntArray getHorizontalOneBg() {
        if (this.mHorizontalOneBg == null) {
            initHorizontalOneBg();
        }
        return this.mHorizontalOneBg;
    }

    private void initHorizontalTwo() {
        initHorizontalTwoBg();
        initHorizontalTwoClock();
        initHorizontalTwoColon();
    }

    private void initHorizontalTwoClock() {
        this.mHorizontalTwoClock = new SparseArray<>();
        ArrayList<Integer> arrayList = new ArrayList<>();
        ArrayList<Integer> arrayList2 = new ArrayList<>();
        ArrayList<Integer> arrayList3 = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            arrayList.add(i, Integer.valueOf(getResourceId(this.mContext.getString(R.string.aod_clock_horizontal_two_time_one), i)));
            arrayList2.add(i, Integer.valueOf(getResourceId(this.mContext.getString(R.string.aod_clock_horizontal_two_time_two), i)));
            arrayList3.add(i, Integer.valueOf(getResourceId(this.mContext.getString(R.string.aod_clock_horizontal_two_time_three), i)));
        }
        this.mHorizontalTwoClock.put(0, arrayList);
        this.mHorizontalTwoClock.put(1, arrayList2);
        this.mHorizontalTwoClock.put(2, arrayList3);
    }

    private void initHorizontalTwoColon() {
        this.mHorizontalTwoColon = new SparseIntArray();
        TypedArray typedArrayObtainTypedArray = this.mContext.getResources().obtainTypedArray(R.array.aod_clock_horizontal_two_colon);
        for (int i = 0; i < 3; i++) {
            this.mHorizontalTwoColon.put(i, typedArrayObtainTypedArray.getResourceId(i, -1));
        }
        typedArrayObtainTypedArray.recycle();
    }

    private void initHorizontalTwoBg() {
        this.mHorizontalTwoBg = new SparseIntArray();
        TypedArray typedArrayObtainTypedArray = this.mContext.getResources().obtainTypedArray(R.array.aod_clock_horizontal_two_bg);
        for (int i = 0; i < 3; i++) {
            this.mHorizontalTwoBg.put(i, typedArrayObtainTypedArray.getResourceId(i, -1));
        }
        typedArrayObtainTypedArray.recycle();
    }

    public SparseArray<ArrayList<Integer>> getHorizontalTwoClock() {
        if (this.mHorizontalTwoClock == null) {
            initHorizontalTwoClock();
        }
        return this.mHorizontalTwoClock;
    }

    public SparseIntArray getHorizontalTwoColon() {
        if (this.mHorizontalTwoColon == null) {
            initHorizontalTwoColon();
        }
        return this.mHorizontalTwoColon;
    }

    public SparseIntArray getHorizontalTwoBg() {
        if (this.mHorizontalTwoBg == null) {
            initHorizontalTwoBg();
        }
        return this.mHorizontalTwoBg;
    }
}
