package com.android.systemui.shared.system;

import android.graphics.HardwareRenderer;
import android.graphics.Matrix;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Message;
import android.os.Trace;
import android.view.Surface;
import android.view.View;
import android.view.ViewRootImpl;
import java.util.function.Consumer;

/* JADX INFO: loaded from: classes2.dex */
public class SyncRtSurfaceTransactionApplierCompat {
    private static final int MSG_UPDATE_SEQUENCE_NUMBER = 0;
    private Runnable mAfterApplyCallback;
    private final Handler mApplyHandler;
    private final Surface mTargetSurface;
    private final ViewRootImpl mTargetViewRootImpl;
    private int mSequenceNumber = 0;
    private int mPendingSequenceNumber = 0;

    public SyncRtSurfaceTransactionApplierCompat(View view) {
        this.mTargetViewRootImpl = view != null ? view.getViewRootImpl() : null;
        ViewRootImpl viewRootImpl = this.mTargetViewRootImpl;
        this.mTargetSurface = viewRootImpl != null ? viewRootImpl.mSurface : null;
        this.mApplyHandler = new Handler(new Handler.Callback() { // from class: com.android.systemui.shared.system.SyncRtSurfaceTransactionApplierCompat.1
            @Override // android.os.Handler.Callback
            public boolean handleMessage(Message message) {
                if (message.what != 0) {
                    return false;
                }
                SyncRtSurfaceTransactionApplierCompat.this.onApplyMessage(message.arg1);
                return true;
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onApplyMessage(int i) {
        Runnable runnable;
        this.mSequenceNumber = i;
        if (this.mSequenceNumber != this.mPendingSequenceNumber || (runnable = this.mAfterApplyCallback) == null) {
            return;
        }
        this.mAfterApplyCallback = null;
        runnable.run();
    }

    public void scheduleApply(final SurfaceParams... surfaceParamsArr) {
        ViewRootImpl viewRootImpl = this.mTargetViewRootImpl;
        if (viewRootImpl == null || viewRootImpl.getView() == null) {
            return;
        }
        this.mPendingSequenceNumber++;
        final int i = this.mPendingSequenceNumber;
        this.mTargetViewRootImpl.registerRtFrameCallback(new HardwareRenderer.FrameDrawingCallback() { // from class: com.android.systemui.shared.system.SyncRtSurfaceTransactionApplierCompat.2
            public void onFrameDraw(long j) {
                if (SyncRtSurfaceTransactionApplierCompat.this.mTargetSurface == null || !SyncRtSurfaceTransactionApplierCompat.this.mTargetSurface.isValid()) {
                    Message.obtain(SyncRtSurfaceTransactionApplierCompat.this.mApplyHandler, 0, i, 0).sendToTarget();
                    return;
                }
                Trace.traceBegin(8L, "Sync transaction frameNumber=" + j);
                TransactionCompat transactionCompat = new TransactionCompat();
                for (int length = surfaceParamsArr.length + (-1); length >= 0; length--) {
                    SurfaceParams surfaceParams = surfaceParamsArr[length];
                    transactionCompat.deferTransactionUntil(surfaceParams.surface, SyncRtSurfaceTransactionApplierCompat.this.mTargetSurface, j);
                    SyncRtSurfaceTransactionApplierCompat.applyParams(transactionCompat, surfaceParams);
                }
                transactionCompat.setEarlyWakeup();
                transactionCompat.apply();
                Trace.traceEnd(8L);
                Message.obtain(SyncRtSurfaceTransactionApplierCompat.this.mApplyHandler, 0, i, 0).sendToTarget();
            }
        });
        this.mTargetViewRootImpl.getView().invalidate();
    }

    public void addAfterApplyCallback(final Runnable runnable) {
        if (this.mSequenceNumber == this.mPendingSequenceNumber) {
            runnable.run();
            return;
        }
        final Runnable runnable2 = this.mAfterApplyCallback;
        if (runnable2 == null) {
            this.mAfterApplyCallback = runnable;
        } else {
            this.mAfterApplyCallback = new Runnable() { // from class: com.android.systemui.shared.system.SyncRtSurfaceTransactionApplierCompat.3
                @Override // java.lang.Runnable
                public void run() {
                    runnable.run();
                    runnable2.run();
                }
            };
        }
    }

    public static void applyParams(TransactionCompat transactionCompat, SurfaceParams surfaceParams) {
        transactionCompat.setMatrix(surfaceParams.surface, surfaceParams.matrix);
        transactionCompat.setWindowCrop(surfaceParams.surface, surfaceParams.windowCrop);
        transactionCompat.setAlpha(surfaceParams.surface, surfaceParams.alpha);
        transactionCompat.setLayer(surfaceParams.surface, surfaceParams.layer);
        transactionCompat.setCornerRadius(surfaceParams.surface, surfaceParams.cornerRadius);
        transactionCompat.show(surfaceParams.surface);
    }

    public static void create(final View view, final Consumer<SyncRtSurfaceTransactionApplierCompat> consumer) {
        if (view == null) {
            consumer.accept(null);
        } else if (view.getViewRootImpl() != null) {
            consumer.accept(new SyncRtSurfaceTransactionApplierCompat(view));
        } else {
            view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() { // from class: com.android.systemui.shared.system.SyncRtSurfaceTransactionApplierCompat.4
                @Override // android.view.View.OnAttachStateChangeListener
                public void onViewDetachedFromWindow(View view2) {
                }

                @Override // android.view.View.OnAttachStateChangeListener
                public void onViewAttachedToWindow(View view2) {
                    view.removeOnAttachStateChangeListener(this);
                    consumer.accept(new SyncRtSurfaceTransactionApplierCompat(view));
                }
            });
        }
    }

    public static class SurfaceParams {
        public final float alpha;
        final float cornerRadius;
        public final int layer;
        public final Matrix matrix;
        public final SurfaceControlCompat surface;
        public final Rect windowCrop;

        public SurfaceParams(SurfaceControlCompat surfaceControlCompat, float f, Matrix matrix, Rect rect, int i, float f2) {
            this.surface = surfaceControlCompat;
            this.alpha = f;
            this.matrix = new Matrix(matrix);
            this.windowCrop = new Rect(rect);
            this.layer = i;
            this.cornerRadius = f2;
        }
    }
}
