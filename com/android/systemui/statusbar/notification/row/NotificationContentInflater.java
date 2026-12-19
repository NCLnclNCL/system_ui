package com.android.systemui.statusbar.notification.row;

import android.app.Notification;
import android.content.Context;
import android.os.AsyncTask;
import android.os.CancellationSignal;
import android.service.notification.StatusBarNotification;
import android.util.ArrayMap;
import android.util.Log;
import android.view.View;
import android.widget.RemoteViews;
import com.android.internal.annotations.VisibleForTesting;
import com.android.internal.widget.ImageMessageConsumer;
import com.android.systemui.Dependency;
import com.android.systemui.statusbar.InflationTask;
import com.android.systemui.statusbar.SmartReplyController;
import com.android.systemui.statusbar.notification.InflationException;
import com.android.systemui.statusbar.notification.MediaNotificationProcessor;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import com.android.systemui.statusbar.notification.row.wrapper.NotificationViewWrapper;
import com.android.systemui.statusbar.policy.HeadsUpManager;
import com.android.systemui.statusbar.policy.InflatedSmartReplies;
import com.android.systemui.statusbar.policy.SmartReplyConstants;
import com.android.systemui.util.Assert;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.notification.excutor.NotificationInflateExecutor;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.HashMap;

/* JADX INFO: loaded from: classes2.dex */
public class NotificationContentInflater {
    public static final int FLAG_CONTENT_VIEW_ALL = -1;
    public static final int FLAG_CONTENT_VIEW_AMBIENT = 8;
    public static final int FLAG_CONTENT_VIEW_CONTRACTED = 1;
    public static final int FLAG_CONTENT_VIEW_EXPANDED = 2;
    public static final int FLAG_CONTENT_VIEW_HEADS_UP = 4;
    public static final int FLAG_CONTENT_VIEW_PUBLIC = 16;
    private static final int REQUIRED_INFLATION_FLAGS = 3;
    public static final String TAG = "NotifContentInflater";
    private InflationCallback mCallback;
    private boolean mIsChildInGroup;
    private boolean mIsLowPriority;
    private boolean mRedactAmbient;
    private RemoteViews.OnClickHandler mRemoteViewClickHandler;
    private final ExpandableNotificationRow mRow;
    private boolean mUsesIncreasedHeadsUpHeight;
    private boolean mUsesIncreasedHeight;
    private int mInflationFlags = 3;
    private boolean mInflateSynchronously = false;
    private final ArrayMap<Integer, RemoteViews> mCachedContentViews = new ArrayMap<>();

    public interface InflationCallback {
        void handleInflationException(StatusBarNotification statusBarNotification, Exception exc);

        void onAsyncInflationFinished(NotificationEntry notificationEntry, int i);
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface InflationFlag {
    }

    public NotificationContentInflater(ExpandableNotificationRow expandableNotificationRow) {
        this.mRow = expandableNotificationRow;
    }

    public void setIsLowPriority(boolean z) {
        this.mIsLowPriority = z;
    }

    public void setIsChildInGroup(boolean z) {
        if (z != this.mIsChildInGroup) {
            this.mIsChildInGroup = z;
            if (this.mIsLowPriority) {
                inflateNotificationViews(3);
            }
        }
    }

    public void setUsesIncreasedHeight(boolean z) {
        this.mUsesIncreasedHeight = z;
    }

    public void setUsesIncreasedHeadsUpHeight(boolean z) {
        this.mUsesIncreasedHeadsUpHeight = z;
    }

    public void setRemoteViewClickHandler(RemoteViews.OnClickHandler onClickHandler) {
        this.mRemoteViewClickHandler = onClickHandler;
    }

    public void updateNeedsRedaction(boolean z) {
        this.mRedactAmbient = z;
        if (this.mRow.getEntry() == null) {
            return;
        }
        inflateNotificationViews(z ? 24 : 8);
    }

    public void updateInflationFlag(int i, boolean z) {
        if (z) {
            this.mInflationFlags = i | this.mInflationFlags;
        } else if ((i & 3) == 0) {
            this.mInflationFlags = (~i) & this.mInflationFlags;
        }
    }

    @VisibleForTesting
    public void addInflationFlags(int i) {
        this.mInflationFlags = i | this.mInflationFlags;
    }

    public boolean isInflationFlagSet(int i) {
        return (this.mInflationFlags & i) != 0;
    }

    public void inflateNotificationViews() {
        inflateNotificationViews(this.mInflationFlags);
    }

    private void inflateNotificationViews(int i) {
        if (LogUtil.sNormal) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, "SystemUi--NotificationInflater", "when font scale change  second call this inflateNotificationViews--for onDensityOrFontScaleChanged call , check mCachedContentViews is clear : " + this.mCachedContentViews.isEmpty());
        }
        if (this.mRow.isRemoved()) {
            return;
        }
        int i2 = i & this.mInflationFlags;
        StatusBarNotification statusBarNotification = this.mRow.getEntry().notification;
        this.mRow.getImageResolver().preloadImages(statusBarNotification.getNotification());
        AsyncInflationTask asyncInflationTask = new AsyncInflationTask(statusBarNotification, this.mInflateSynchronously, i2, this.mCachedContentViews, this.mRow, this.mIsLowPriority, this.mIsChildInGroup, this.mUsesIncreasedHeight, this.mUsesIncreasedHeadsUpHeight, this.mRedactAmbient, this.mCallback, this.mRemoteViewClickHandler);
        if (this.mInflateSynchronously) {
            asyncInflationTask.onPostExecute(asyncInflationTask.doInBackground(new Void[0]));
        } else {
            asyncInflationTask.executeOnExecutor(NotificationInflateExecutor.get().getExecutors(), new Void[0]);
        }
    }

    @VisibleForTesting
    InflationProgress inflateNotificationViews(boolean z, int i, Notification.Builder builder, Context context) {
        InflationProgress inflationProgressInflateSmartReplyViews = inflateSmartReplyViews(createRemoteViews(i, builder, this.mIsLowPriority, this.mIsChildInGroup, this.mUsesIncreasedHeight, this.mUsesIncreasedHeadsUpHeight, this.mRedactAmbient, context), i, this.mRow.getEntry(), this.mRow.getContext(), this.mRow.getHeadsUpManager(), this.mRow.getExistingSmartRepliesAndActions());
        apply(z, inflationProgressInflateSmartReplyViews, i, this.mCachedContentViews, this.mRow, this.mRedactAmbient, this.mRemoteViewClickHandler, null);
        return inflationProgressInflateSmartReplyViews;
    }

    public void freeNotificationView(int i) {
        if ((this.mInflationFlags & i) != 0) {
            return;
        }
        if (i == 4) {
            if (this.mRow.getPrivateLayout().isContentViewInactive(2)) {
                this.mRow.getPrivateLayout().setHeadsUpChild(null);
                this.mCachedContentViews.remove(4);
                this.mRow.getPrivateLayout().setHeadsUpInflatedSmartReplies(null);
                return;
            }
            return;
        }
        if (i == 8) {
            boolean zIsContentViewInactive = this.mRow.getPrivateLayout().isContentViewInactive(4);
            boolean zIsContentViewInactive2 = this.mRow.getPublicLayout().isContentViewInactive(4);
            if (zIsContentViewInactive) {
                this.mRow.getPrivateLayout().setAmbientChild(null);
            }
            if (zIsContentViewInactive2) {
                this.mRow.getPublicLayout().setAmbientChild(null);
            }
            if (zIsContentViewInactive && zIsContentViewInactive2) {
                this.mCachedContentViews.remove(8);
                return;
            }
            return;
        }
        if (i == 16 && this.mRow.getPublicLayout().isContentViewInactive(0)) {
            this.mRow.getPublicLayout().setContractedChild(null);
            this.mCachedContentViews.remove(16);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static InflationProgress inflateSmartReplyViews(InflationProgress inflationProgress, int i, NotificationEntry notificationEntry, Context context, HeadsUpManager headsUpManager, InflatedSmartReplies.SmartRepliesAndActions smartRepliesAndActions) {
        SmartReplyConstants smartReplyConstants = (SmartReplyConstants) Dependency.get(SmartReplyConstants.class);
        SmartReplyController smartReplyController = (SmartReplyController) Dependency.get(SmartReplyController.class);
        if ((i & 2) != 0 && inflationProgress.newExpandedView != null) {
            inflationProgress.expandedInflatedSmartReplies = InflatedSmartReplies.inflate(context, notificationEntry, smartReplyConstants, smartReplyController, headsUpManager, smartRepliesAndActions);
        }
        if ((i & 4) != 0 && inflationProgress.newHeadsUpView != null) {
            inflationProgress.headsUpInflatedSmartReplies = InflatedSmartReplies.inflate(context, notificationEntry, smartReplyConstants, smartReplyController, headsUpManager, smartRepliesAndActions);
        }
        return inflationProgress;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static InflationProgress createRemoteViews(int i, Notification.Builder builder, boolean z, boolean z2, boolean z3, boolean z4, boolean z5, Context context) {
        RemoteViews remoteViewsMakeAmbientNotification;
        InflationProgress inflationProgress = new InflationProgress();
        boolean z6 = z && !z2;
        if ((i & 1) != 0) {
            inflationProgress.newContentView = createContentView(builder, z6, z3);
        }
        if ((i & 2) != 0) {
            inflationProgress.newExpandedView = createExpandedView(builder, z6);
        }
        if ((i & 4) != 0) {
            inflationProgress.newHeadsUpView = builder.createHeadsUpContentView(z4);
        }
        if ((i & 16) != 0) {
            inflationProgress.newPublicView = builder.makePublicContentView();
        }
        if ((i & 8) != 0) {
            if (z5) {
                remoteViewsMakeAmbientNotification = builder.makePublicAmbientNotification();
            } else {
                remoteViewsMakeAmbientNotification = builder.makeAmbientNotification();
            }
            inflationProgress.newAmbientView = remoteViewsMakeAmbientNotification;
        }
        inflationProgress.packageContext = context;
        inflationProgress.headsUpStatusBarText = builder.getHeadsUpStatusBarText(false);
        inflationProgress.headsUpStatusBarTextPublic = builder.getHeadsUpStatusBarText(true);
        return inflationProgress;
    }

    public static CancellationSignal apply(boolean z, final InflationProgress inflationProgress, int i, ArrayMap<Integer, RemoteViews> arrayMap, ExpandableNotificationRow expandableNotificationRow, boolean z2, RemoteViews.OnClickHandler onClickHandler, InflationCallback inflationCallback) {
        HashMap map;
        final InflationProgress inflationProgress2;
        NotificationContentView notificationContentView;
        boolean z3;
        ArrayMap<Integer, RemoteViews> arrayMap2;
        NotificationContentView notificationContentView2;
        boolean z4;
        NotificationContentView privateLayout = expandableNotificationRow.getPrivateLayout();
        NotificationContentView publicLayout = expandableNotificationRow.getPublicLayout();
        HashMap map2 = new HashMap();
        if ((i & 1) != 0) {
            map = map2;
            applyRemoteView(z, inflationProgress, i, 1, arrayMap, expandableNotificationRow, z2, !canReapplyRemoteView(inflationProgress.newContentView, arrayMap.get(1)), onClickHandler, inflationCallback, privateLayout, privateLayout.getContractedChild(), privateLayout.getVisibleWrapper(0), map, new ApplyCallback() { // from class: com.android.systemui.statusbar.notification.row.NotificationContentInflater.1
                @Override // com.android.systemui.statusbar.notification.row.NotificationContentInflater.ApplyCallback
                public void setResultView(View view) {
                    inflationProgress.inflatedContentView = view;
                }

                @Override // com.android.systemui.statusbar.notification.row.NotificationContentInflater.ApplyCallback
                public RemoteViews getRemoteView() {
                    return inflationProgress.newContentView;
                }
            });
        } else {
            map = map2;
        }
        if ((i & 2) == 0 || inflationProgress.newExpandedView == null) {
            inflationProgress2 = inflationProgress;
            notificationContentView = privateLayout;
            z3 = true;
        } else {
            inflationProgress2 = inflationProgress;
            notificationContentView = privateLayout;
            z3 = true;
            applyRemoteView(z, inflationProgress, i, 2, arrayMap, expandableNotificationRow, z2, !canReapplyRemoteView(inflationProgress.newExpandedView, (RemoteViews) 
            /*  JADX ERROR: Method code generation error
                jadx.core.utils.exceptions.CodegenException: Error generate insn: 0x00b7: INVOKE 
                  (r23v0 'z' boolean)
                  (r24v0 'inflationProgress' com.android.systemui.statusbar.notification.row.NotificationContentInflater$InflationProgress)
                  (r25v0 'i' int)
                  (2 int)
                  (r26v0 'arrayMap' android.util.ArrayMap<java.lang.Integer, android.widget.RemoteViews>)
                  (r27v0 'expandableNotificationRow' com.android.systemui.statusbar.notification.row.ExpandableNotificationRow)
                  (r28v0 'z2' boolean)
                  (wrap boolean:0x0084: NOT 
                  (wrap boolean:0x007f: INVOKE 
                  (wrap android.widget.RemoteViews:0x0071: IGET 
                  (r24v0 'inflationProgress' com.android.systemui.statusbar.notification.row.NotificationContentInflater$InflationProgress)
                 A[MD:(com.android.systemui.statusbar.notification.row.NotificationContentInflater$InflationProgress):android.widget.RemoteViews (m), WRAPPED] (LINE:981) com.android.systemui.statusbar.notification.row.NotificationContentInflater.InflationProgress.newExpandedView android.widget.RemoteViews)
                  (wrap android.widget.RemoteViews:0x007d: CHECK_CAST (android.widget.RemoteViews) (wrap java.lang.Object:0x0079: INVOKE (r14v0 ?? I:??[OBJECT, ARRAY]), (2 int) VIRTUAL call: android.util.ArrayMap.get(java.lang.Object):java.lang.Object A[MD:(java.lang.Object):V (c), WRAPPED] (LINE:450)))
                 STATIC call: com.android.systemui.statusbar.notification.row.NotificationContentInflater.canReapplyRemoteView(android.widget.RemoteViews, android.widget.RemoteViews):boolean A[MD:(android.widget.RemoteViews, android.widget.RemoteViews):boolean (m), WRAPPED] (LINE:449))
                 A[WRAPPED] (LINE:449))
                  (r29v0 'onClickHandler' android.widget.RemoteViews$OnClickHandler)
                  (r30v0 'inflationCallback' com.android.systemui.statusbar.notification.row.NotificationContentInflater$InflationCallback)
                  (r13v0 'privateLayout' com.android.systemui.statusbar.notification.row.NotificationContentView)
                  (wrap android.view.View:0x008e: INVOKE (r13v0 'privateLayout' com.android.systemui.statusbar.notification.row.NotificationContentView) VIRTUAL call: com.android.systemui.statusbar.notification.row.NotificationContentView.getExpandedChild():android.view.View A[MD:():android.view.View (m), WRAPPED] (LINE:464))
                  (wrap com.android.systemui.statusbar.notification.row.wrapper.NotificationViewWrapper:0x0094: INVOKE (r13v0 'privateLayout' com.android.systemui.statusbar.notification.row.NotificationContentView), (1 int) VIRTUAL call: com.android.systemui.statusbar.notification.row.NotificationContentView.getVisibleWrapper(int):com.android.systemui.statusbar.notification.row.wrapper.NotificationViewWrapper A[MD:(int):com.android.systemui.statusbar.notification.row.wrapper.NotificationViewWrapper (m), WRAPPED] (LINE:465))
                  (r21v1 'map' java.util.HashMap)
                  (wrap com.android.systemui.statusbar.notification.row.NotificationContentInflater$ApplyCallback:0x008b: CONSTRUCTOR 
                  (r15v10 'inflationProgress2' com.android.systemui.statusbar.notification.row.NotificationContentInflater$InflationProgress A[DONT_INLINE])
                 A[MD:(com.android.systemui.statusbar.notification.row.NotificationContentInflater$InflationProgress):void (m), WRAPPED] (LINE:451) call: com.android.systemui.statusbar.notification.row.NotificationContentInflater.2.<init>(com.android.systemui.statusbar.notification.row.NotificationContentInflater$InflationProgress):void type: CONSTRUCTOR)
                 STATIC call: com.android.systemui.statusbar.notification.row.NotificationContentInflater.applyRemoteView(boolean, com.android.systemui.statusbar.notification.row.NotificationContentInflater$InflationProgress, int, int, android.util.ArrayMap, com.android.systemui.statusbar.notification.row.ExpandableNotificationRow, boolean, boolean, android.widget.RemoteViews$OnClickHandler, com.android.systemui.statusbar.notification.row.NotificationContentInflater$InflationCallback, com.android.systemui.statusbar.notification.row.NotificationContentView, android.view.View, com.android.systemui.statusbar.notification.row.wrapper.NotificationViewWrapper, java.util.HashMap, com.android.systemui.statusbar.notification.row.NotificationContentInflater$ApplyCallback):void A[MD:(boolean, com.android.systemui.statusbar.notification.row.NotificationContentInflater$InflationProgress, int, int, android.util.ArrayMap<java.lang.Integer, android.widget.RemoteViews>, com.android.systemui.statusbar.notification.row.ExpandableNotificationRow, boolean, boolean, android.widget.RemoteViews$OnClickHandler, com.android.systemui.statusbar.notification.row.NotificationContentInflater$InflationCallback, com.android.systemui.statusbar.notification.row.NotificationContentView, android.view.View, com.android.systemui.statusbar.notification.row.wrapper.NotificationViewWrapper, java.util.HashMap<java.lang.Integer, android.os.CancellationSignal>, com.android.systemui.statusbar.notification.row.NotificationContentInflater$ApplyCallback):void (m)] (LINE:462) in method: com.android.systemui.statusbar.notification.row.NotificationContentInflater.apply(boolean, com.android.systemui.statusbar.notification.row.NotificationContentInflater$InflationProgress, int, android.util.ArrayMap<java.lang.Integer, android.widget.RemoteViews>, com.android.systemui.statusbar.notification.row.ExpandableNotificationRow, boolean, android.widget.RemoteViews$OnClickHandler, com.android.systemui.statusbar.notification.row.NotificationContentInflater$InflationCallback):android.os.CancellationSignal, file: classes2.dex
                	at jadx.core.codegen.InsnGen.makeInsn(InsnGen.java:310)
                	at jadx.core.codegen.InsnGen.makeInsn(InsnGen.java:273)
                	at jadx.core.codegen.RegionGen.makeSimpleBlock(RegionGen.java:94)
                	at jadx.core.dex.nodes.IBlock.generate(IBlock.java:15)
                	at jadx.core.codegen.RegionGen.makeRegion(RegionGen.java:66)
                	at jadx.core.dex.regions.Region.generate(Region.java:35)
                	at jadx.core.codegen.RegionGen.makeRegion(RegionGen.java:66)
                	at jadx.core.codegen.RegionGen.makeRegionIndent(RegionGen.java:83)
                	at jadx.core.codegen.RegionGen.makeIf(RegionGen.java:140)
                	at jadx.core.dex.regions.conditions.IfRegion.generate(IfRegion.java:90)
                	at jadx.core.codegen.RegionGen.makeRegion(RegionGen.java:66)
                	at jadx.core.dex.regions.Region.generate(Region.java:35)
                	at jadx.core.codegen.RegionGen.makeRegion(RegionGen.java:66)
                	at jadx.core.codegen.MethodGen.addRegionInsns(MethodGen.java:291)
                	at jadx.core.codegen.MethodGen.addInstructions(MethodGen.java:270)
                	at jadx.core.codegen.ClassGen.addMethodCode(ClassGen.java:420)
                	at jadx.core.codegen.ClassGen.addMethod(ClassGen.java:345)
                	at jadx.core.codegen.ClassGen.lambda$addInnerClsAndMethods$2(ClassGen.java:299)
                	at java.base/java.util.stream.ForEachOps$ForEachOp$OfRef.accept(Unknown Source)
                	at java.base/java.util.ArrayList.forEach(Unknown Source)
                	at java.base/java.util.stream.SortedOps$RefSortingSink.end(Unknown Source)
                	at java.base/java.util.stream.Sink$ChainedReference.end(Unknown Source)
                	at java.base/java.util.stream.ReferencePipeline$7$1FlatMap.end(Unknown Source)
                	at java.base/java.util.stream.AbstractPipeline.copyInto(Unknown Source)
                	at java.base/java.util.stream.AbstractPipeline.wrapAndCopyInto(Unknown Source)
                	at java.base/java.util.stream.ForEachOps$ForEachOp.evaluateSequential(Unknown Source)
                	at java.base/java.util.stream.ForEachOps$ForEachOp$OfRef.evaluateSequential(Unknown Source)
                	at java.base/java.util.stream.AbstractPipeline.evaluate(Unknown Source)
                	at java.base/java.util.stream.ReferencePipeline.forEach(Unknown Source)
                	at jadx.core.codegen.ClassGen.addInnerClsAndMethods(ClassGen.java:295)
                	at jadx.core.codegen.ClassGen.addClassBody(ClassGen.java:284)
                	at jadx.core.codegen.ClassGen.addClassBody(ClassGen.java:268)
                	at jadx.core.codegen.ClassGen.addClassCode(ClassGen.java:160)
                	at jadx.core.codegen.ClassGen.makeClass(ClassGen.java:104)
                	at jadx.core.codegen.CodeGen.wrapCodeGen(CodeGen.java:45)
                	at jadx.core.codegen.CodeGen.generateJavaCode(CodeGen.java:34)
                	at jadx.core.codegen.CodeGen.generate(CodeGen.java:22)
                	at jadx.core.ProcessClass.process(ProcessClass.java:89)
                	at jadx.core.ProcessClass.generateCode(ProcessClass.java:127)
                	at jadx.core.dex.nodes.ClassNode.generateClassCode(ClassNode.java:414)
                	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:402)
                	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:352)
                Caused by: jadx.core.utils.exceptions.JadxRuntimeException: Code variable not set in r14v0 ??
                	at jadx.core.dex.instructions.args.SSAVar.getCodeVar(SSAVar.java:236)
                */
            /*
                Method dump skipped, instruction units count: 476
                To view this dump change 'Code comments level' option to 'DEBUG'
            */
            throw new UnsupportedOperationException("Method not decompiled: com.android.systemui.statusbar.notification.row.NotificationContentInflater.apply(boolean, com.android.systemui.statusbar.notification.row.NotificationContentInflater$InflationProgress, int, android.util.ArrayMap, com.android.systemui.statusbar.notification.row.ExpandableNotificationRow, boolean, android.widget.RemoteViews$OnClickHandler, com.android.systemui.statusbar.notification.row.NotificationContentInflater$InflationCallback):android.os.CancellationSignal");
        }

        @VisibleForTesting
        static void applyRemoteView(boolean z, final InflationProgress inflationProgress, final int i, final int i2, final ArrayMap<Integer, RemoteViews> arrayMap, final ExpandableNotificationRow expandableNotificationRow, final boolean z2, final boolean z3, final RemoteViews.OnClickHandler onClickHandler, final InflationCallback inflationCallback, final NotificationContentView notificationContentView, final View view, final NotificationViewWrapper notificationViewWrapper, final HashMap<Integer, CancellationSignal> map, final ApplyCallback applyCallback) {
            CancellationSignal cancellationSignalReapplyAsync;
            final RemoteViews remoteView = applyCallback.getRemoteView();
            if (z) {
                try {
                    if (z3) {
                        View viewApply = remoteView.apply(inflationProgress.packageContext, notificationContentView, onClickHandler);
                        viewApply.setIsRootNamespace(true);
                        applyCallback.setResultView(viewApply);
                    } else {
                        remoteView.reapply(inflationProgress.packageContext, view, onClickHandler);
                        notificationViewWrapper.onReinflated();
                    }
                    return;
                } catch (Exception e) {
                    handleInflationError(map, e, expandableNotificationRow.getStatusBarNotification(), inflationCallback);
                    map.put(Integer.valueOf(i2), new CancellationSignal());
                    return;
                }
            }
            RemoteViews.OnViewAppliedListener onViewAppliedListener = new RemoteViews.OnViewAppliedListener() { // from class: com.android.systemui.statusbar.notification.row.NotificationContentInflater.6
                public void onViewInflated(View view2) {
                    if (view2 instanceof ImageMessageConsumer) {
                        ((ImageMessageConsumer) view2).setImageResolver(expandableNotificationRow.getImageResolver());
                    }
                }

                public void onViewApplied(View view2) {
                    if (z3) {
                        view2.setIsRootNamespace(true);
                        applyCallback.setResultView(view2);
                    } else {
                        NotificationViewWrapper notificationViewWrapper2 = notificationViewWrapper;
                        if (notificationViewWrapper2 != null) {
                            notificationViewWrapper2.onReinflated();
                        }
                    }
                    map.remove(Integer.valueOf(i2));
                    NotificationContentInflater.finishIfDone(inflationProgress, i, arrayMap, map, inflationCallback, expandableNotificationRow, z2);
                }

                public void onError(Exception exc) {
                    try {
                        View viewApply2 = view;
                        if (z3) {
                            viewApply2 = remoteView.apply(inflationProgress.packageContext, notificationContentView, onClickHandler);
                        } else {
                            remoteView.reapply(inflationProgress.packageContext, view, onClickHandler);
                        }
                        Log.wtf(NotificationContentInflater.TAG, "Async Inflation failed but normal inflation finished normally.", exc);
                        onViewApplied(viewApply2);
                    } catch (Exception unused) {
                        map.remove(Integer.valueOf(i2));
                        NotificationContentInflater.handleInflationError(map, exc, expandableNotificationRow.getStatusBarNotification(), inflationCallback);
                    }
                }
            };
            if (z3) {
                cancellationSignalReapplyAsync = remoteView.applyAsync(inflationProgress.packageContext, notificationContentView, null, onViewAppliedListener, onClickHandler);
            } else {
                cancellationSignalReapplyAsync = remoteView.reapplyAsync(inflationProgress.packageContext, view, null, onViewAppliedListener, onClickHandler);
            }
            map.put(Integer.valueOf(i2), cancellationSignalReapplyAsync);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static void handleInflationError(HashMap<Integer, CancellationSignal> map, Exception exc, StatusBarNotification statusBarNotification, InflationCallback inflationCallback) {
            Assert.isMainThread();
            map.values().forEach($$Lambda$POlPJz26zF5Nt5Z2kVGSqFxN8Co.INSTANCE);
            if (inflationCallback != null) {
                inflationCallback.handleInflationException(statusBarNotification, exc);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static boolean finishIfDone(InflationProgress inflationProgress, int i, ArrayMap<Integer, RemoteViews> arrayMap, HashMap<Integer, CancellationSignal> map, InflationCallback inflationCallback, ExpandableNotificationRow expandableNotificationRow, boolean z) {
            Assert.isMainThread();
            NotificationEntry entry = expandableNotificationRow.getEntry();
            NotificationContentView privateLayout = expandableNotificationRow.getPrivateLayout();
            NotificationContentView publicLayout = expandableNotificationRow.getPublicLayout();
            if (!map.isEmpty()) {
                return false;
            }
            if ((i & 1) != 0) {
                if (inflationProgress.inflatedContentView == null) {
                    if (arrayMap.get(1) != null) {
                        arrayMap.put(1, inflationProgress.newContentView);
                    }
                } else {
                    privateLayout.setContractedChild(inflationProgress.inflatedContentView);
                    arrayMap.put(1, inflationProgress.newContentView);
                }
            }
            if ((i & 2) != 0) {
                if (inflationProgress.inflatedExpandedView != null) {
                    privateLayout.setExpandedChild(inflationProgress.inflatedExpandedView);
                    arrayMap.put(2, inflationProgress.newExpandedView);
                } else if (inflationProgress.newExpandedView == null) {
                    privateLayout.setExpandedChild(null);
                    arrayMap.put(2, null);
                } else if (arrayMap.get(2) != null) {
                    arrayMap.put(2, inflationProgress.newExpandedView);
                }
                if (inflationProgress.newExpandedView != null) {
                    privateLayout.setExpandedInflatedSmartReplies(inflationProgress.expandedInflatedSmartReplies);
                } else {
                    privateLayout.setExpandedInflatedSmartReplies(null);
                }
                expandableNotificationRow.setExpandable(inflationProgress.newExpandedView != null);
            }
            if ((i & 4) != 0) {
                if (inflationProgress.inflatedHeadsUpView != null) {
                    privateLayout.setHeadsUpChild(inflationProgress.inflatedHeadsUpView);
                    arrayMap.put(4, inflationProgress.newHeadsUpView);
                } else if (inflationProgress.newHeadsUpView == null) {
                    privateLayout.setHeadsUpChild(null);
                    arrayMap.put(4, null);
                } else if (arrayMap.get(4) != null) {
                    arrayMap.put(4, inflationProgress.newHeadsUpView);
                }
                if (inflationProgress.newHeadsUpView != null) {
                    privateLayout.setHeadsUpInflatedSmartReplies(inflationProgress.headsUpInflatedSmartReplies);
                } else {
                    privateLayout.setHeadsUpInflatedSmartReplies(null);
                }
            }
            if ((i & 16) != 0) {
                if (inflationProgress.inflatedPublicView == null) {
                    if (arrayMap.get(16) != null) {
                        arrayMap.put(16, inflationProgress.newPublicView);
                    }
                } else {
                    publicLayout.setContractedChild(inflationProgress.inflatedPublicView);
                    arrayMap.put(16, inflationProgress.newPublicView);
                }
            }
            if ((i & 8) != 0) {
                if (inflationProgress.inflatedAmbientView == null) {
                    if (arrayMap.get(8) != null) {
                        arrayMap.put(8, inflationProgress.newAmbientView);
                    }
                } else {
                    NotificationContentView notificationContentView = z ? publicLayout : privateLayout;
                    if (!z) {
                        privateLayout = publicLayout;
                    }
                    notificationContentView.setAmbientChild(inflationProgress.inflatedAmbientView);
                    privateLayout.setAmbientChild(null);
                    arrayMap.put(8, inflationProgress.newAmbientView);
                }
            }
            entry.headsUpStatusBarText = inflationProgress.headsUpStatusBarText;
            entry.headsUpStatusBarTextPublic = inflationProgress.headsUpStatusBarTextPublic;
            if (inflationCallback != null) {
                inflationCallback.onAsyncInflationFinished(expandableNotificationRow.getEntry(), i);
            }
            return true;
        }

        private static RemoteViews createExpandedView(Notification.Builder builder, boolean z) {
            RemoteViews remoteViewsCreateBigContentView = builder.createBigContentView();
            if (remoteViewsCreateBigContentView != null) {
                return remoteViewsCreateBigContentView;
            }
            if (!z) {
                return null;
            }
            RemoteViews remoteViewsCreateContentView = builder.createContentView();
            Notification.Builder.makeHeaderExpanded(remoteViewsCreateContentView);
            return remoteViewsCreateContentView;
        }

        private static RemoteViews createContentView(Notification.Builder builder, boolean z, boolean z2) {
            if (z) {
                return builder.makeLowPriorityContentView(false);
            }
            return builder.createContentView(z2);
        }

        @VisibleForTesting
        static boolean canReapplyRemoteView(RemoteViews remoteViews, RemoteViews remoteViews2) {
            if (remoteViews == null && remoteViews2 == null) {
                return true;
            }
            return (remoteViews == null || remoteViews2 == null || remoteViews2.getPackage() == null || remoteViews.getPackage() == null || !remoteViews.getPackage().equals(remoteViews2.getPackage()) || remoteViews.getLayoutId() != remoteViews2.getLayoutId() || remoteViews2.hasFlags(1)) ? false : true;
        }

        public void setInflationCallback(InflationCallback inflationCallback) {
            this.mCallback = inflationCallback;
        }

        public void clearCachesAndReInflate() {
            this.mCachedContentViews.clear();
            inflateNotificationViews();
        }

        @VisibleForTesting
        void setInflateSynchronously(boolean z) {
            this.mInflateSynchronously = z;
        }

        private static boolean canReapplyAmbient(ExpandableNotificationRow expandableNotificationRow, boolean z) {
            NotificationContentView privateLayout;
            if (z) {
                privateLayout = expandableNotificationRow.getPublicLayout();
            } else {
                privateLayout = expandableNotificationRow.getPrivateLayout();
            }
            return privateLayout.getAmbientChild() != null;
        }

        public static class AsyncInflationTask extends AsyncTask<Void, Void, InflationProgress> implements InflationCallback, InflationTask {
            private final ArrayMap<Integer, RemoteViews> mCachedContentViews;
            private final InflationCallback mCallback;
            private CancellationSignal mCancellationSignal;
            private final Context mContext;
            private Exception mError;
            private final boolean mInflateSynchronously;
            private final boolean mIsChildInGroup;
            private final boolean mIsLowPriority;
            private int mReInflateFlags;
            private final boolean mRedactAmbient;
            private RemoteViews.OnClickHandler mRemoteViewClickHandler;
            private ExpandableNotificationRow mRow;
            private final StatusBarNotification mSbn;
            private final boolean mUsesIncreasedHeadsUpHeight;
            private final boolean mUsesIncreasedHeight;

            private AsyncInflationTask(StatusBarNotification statusBarNotification, boolean z, int i, ArrayMap<Integer, RemoteViews> arrayMap, ExpandableNotificationRow expandableNotificationRow, boolean z2, boolean z3, boolean z4, boolean z5, boolean z6, InflationCallback inflationCallback, RemoteViews.OnClickHandler onClickHandler) {
                this.mRow = expandableNotificationRow;
                this.mSbn = statusBarNotification;
                this.mInflateSynchronously = z;
                this.mReInflateFlags = i;
                this.mCachedContentViews = arrayMap;
                this.mContext = this.mRow.getContext();
                this.mIsLowPriority = z2;
                this.mIsChildInGroup = z3;
                this.mUsesIncreasedHeight = z4;
                this.mUsesIncreasedHeadsUpHeight = z5;
                this.mRedactAmbient = z6;
                this.mRemoteViewClickHandler = onClickHandler;
                this.mCallback = inflationCallback;
                expandableNotificationRow.getEntry().setInflationTask(this);
            }

            @VisibleForTesting
            public int getReInflateFlags() {
                return this.mReInflateFlags;
            }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // android.os.AsyncTask
            public InflationProgress doInBackground(Void... voidArr) {
                try {
                    Notification.Builder builderRecoverBuilder = Notification.Builder.recoverBuilder(this.mContext, this.mSbn.getNotification());
                    Context packageContext = this.mSbn.getPackageContext(this.mContext);
                    Notification notification = this.mSbn.getNotification();
                    if (notification.isMediaNotification()) {
                        new MediaNotificationProcessor(this.mContext, packageContext).processNotification(notification, builderRecoverBuilder);
                    }
                    return NotificationContentInflater.inflateSmartReplyViews(NotificationContentInflater.createRemoteViews(this.mReInflateFlags, builderRecoverBuilder, this.mIsLowPriority, this.mIsChildInGroup, this.mUsesIncreasedHeight, this.mUsesIncreasedHeadsUpHeight, this.mRedactAmbient, packageContext), this.mReInflateFlags, this.mRow.getEntry(), this.mRow.getContext(), this.mRow.getHeadsUpManager(), this.mRow.getExistingSmartRepliesAndActions());
                } catch (Exception e) {
                    this.mError = e;
                    return null;
                }
            }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // android.os.AsyncTask
            public void onPostExecute(InflationProgress inflationProgress) {
                Exception exc = this.mError;
                if (exc == null) {
                    this.mCancellationSignal = NotificationContentInflater.apply(this.mInflateSynchronously, inflationProgress, this.mReInflateFlags, this.mCachedContentViews, this.mRow, this.mRedactAmbient, this.mRemoteViewClickHandler, this);
                } else {
                    handleError(exc);
                }
            }

            private void handleError(Exception exc) {
                this.mRow.getEntry().onInflationTaskFinished();
                StatusBarNotification statusBarNotification = this.mRow.getStatusBarNotification();
                Log.e("StatusBar", "couldn't inflate view for notification " + (statusBarNotification.getPackageName() + "/0x" + Integer.toHexString(statusBarNotification.getId())), exc);
                this.mCallback.handleInflationException(statusBarNotification, new InflationException("Couldn't inflate contentViews" + exc));
            }

            @Override // com.android.systemui.statusbar.InflationTask
            public void abort() {
                cancel(true);
                CancellationSignal cancellationSignal = this.mCancellationSignal;
                if (cancellationSignal != null) {
                    cancellationSignal.cancel();
                }
            }

            @Override // com.android.systemui.statusbar.InflationTask
            public void supersedeTask(InflationTask inflationTask) {
                if (inflationTask instanceof AsyncInflationTask) {
                    this.mReInflateFlags = ((AsyncInflationTask) inflationTask).mReInflateFlags | this.mReInflateFlags;
                }
            }

            @Override // com.android.systemui.statusbar.notification.row.NotificationContentInflater.InflationCallback
            public void handleInflationException(StatusBarNotification statusBarNotification, Exception exc) {
                handleError(exc);
            }

            @Override // com.android.systemui.statusbar.notification.row.NotificationContentInflater.InflationCallback
            public void onAsyncInflationFinished(NotificationEntry notificationEntry, int i) {
                this.mRow.getEntry().onInflationTaskFinished();
                this.mRow.onNotificationUpdated();
                this.mCallback.onAsyncInflationFinished(this.mRow.getEntry(), i);
                this.mRow.getImageResolver().purgeCache();
            }
        }

        @VisibleForTesting
        static class InflationProgress {
            private InflatedSmartReplies expandedInflatedSmartReplies;
            private InflatedSmartReplies headsUpInflatedSmartReplies;
            private CharSequence headsUpStatusBarText;
            private CharSequence headsUpStatusBarTextPublic;
            private View inflatedAmbientView;
            private View inflatedContentView;
            private View inflatedExpandedView;
            private View inflatedHeadsUpView;
            private View inflatedPublicView;
            private RemoteViews newAmbientView;
            private RemoteViews newContentView;
            private RemoteViews newExpandedView;
            private RemoteViews newHeadsUpView;
            private RemoteViews newPublicView;

            @VisibleForTesting
            Context packageContext;

            InflationProgress() {
            }
        }

        @VisibleForTesting
        static abstract class ApplyCallback {
            public abstract RemoteViews getRemoteView();

            public abstract void setResultView(View view);

            ApplyCallback() {
            }
        }
    }
