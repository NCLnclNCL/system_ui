package com.coloros.systemui.keyguard.security;

/* JADX INFO: loaded from: classes2.dex */
public interface ISecurityNavProxy {
    public static final int NAV_ACTION_FROM_KEYBOARD = 3;
    public static final int NAV_ACTION_FROM_PHYSICAL_KEY = 1;
    public static final int NAV_ACTION_FROM_VIRTUAL_KEY = 2;

    public enum NavAction {
        NAV_INVALID,
        NAV_BACK_KEY_SHOW_NORMAL_KEYGUARD,
        NAV_BACK_KEY_DELETE_PWD_INPUT,
        NAV_BACK_KEY_STOP_ESIM
    }

    public interface OnNavClickListener {
        void onBackActionClicked(int i);

        default void onDeleteActionLongClickRepeated() {
        }
    }

    void forceUpdateNavState(NavAction navAction, int i);

    void registerNavActionListener(OnNavClickListener onNavClickListener);

    void updateNavState(NavAction navAction);
}
