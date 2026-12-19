package com.color.support.util;

import android.R;
import android.content.res.ColorStateList;

/* JADX INFO: loaded from: classes2.dex */
public class ColorStateListUtil {
    private static final int[] EMPTY_STATE_SET = new int[0];

    public static ColorStateList createColorStateList(int i, int i2) {
        return new ColorStateList(new int[][]{new int[]{-16842910}, EMPTY_STATE_SET}, new int[]{i2, i});
    }

    public static ColorStateList createColorStateList(int i, int i2, int i3, int i4) {
        return new ColorStateList(new int[][]{new int[]{-16842910}, new int[]{R.attr.state_enabled, R.attr.state_selected}, new int[]{R.attr.state_enabled, R.attr.state_pressed}, EMPTY_STATE_SET}, new int[]{i2, i3, i4, i});
    }
}
