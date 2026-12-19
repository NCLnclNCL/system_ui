package com.coloros.systemui.common.receiver;

/* JADX INFO: loaded from: classes2.dex */
public class DragStateReceiver extends AbstractReceiver {
    public static final String EXIT_DRAG_WINDOW_ACTION = "com.oppo.intent.action.EXIT_DRAG_WINDOW";
    public static final String START_DRAG_WINDOW_ACTION = "com.oppo.intent.action.START_DRAG_WINDOW";
    public static final String SUCCESS_DRAG_WINDOW_ACTION = "com.oppo.intent.action.SUCCESS_DRAG_WINDOW";
    private static volatile DragStateReceiver sInstance;

    private DragStateReceiver() {
    }

    public static DragStateReceiver getInstance() {
        if (sInstance == null) {
            synchronized (DragStateReceiver.class) {
                if (sInstance == null) {
                    sInstance = new DragStateReceiver();
                }
            }
        }
        return sInstance;
    }

    @Override // com.coloros.systemui.common.receiver.AbstractReceiver
    protected String[] getActions() {
        return new String[]{EXIT_DRAG_WINDOW_ACTION, SUCCESS_DRAG_WINDOW_ACTION, START_DRAG_WINDOW_ACTION};
    }
}
