package com.color.support.widget;

import color.support.v7.internal.widget.AdapterViewCompat;

/* JADX INFO: loaded from: classes2.dex */
public interface ColorSpinnerCallback {

    public interface DropdownDismissCallback {
        void setDismissListener(DropdownDismissListener dropdownDismissListener);
    }

    public interface DropdownDismissListener {
        void startDropdownDismiss();
    }

    boolean isDropDownShowing();

    void setDropdownDismissCallback(DropdownDismissCallback dropdownDismissCallback);

    void setDropdownItemClickListener(AdapterViewCompat.OnItemClickListener onItemClickListener);

    void setDropdownUpdateAfterAnim(boolean z);
}
