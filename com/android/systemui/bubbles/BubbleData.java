package com.android.systemui.bubbles;

import android.app.Notification;
import android.app.PendingIntent;
import android.content.Context;
import android.service.notification.NotificationListenerService;
import android.util.Log;
import android.util.Pair;
import androidx.annotation.Nullable;
import com.android.internal.annotations.VisibleForTesting;
import com.android.systemui.statusbar.notification.collection.NotificationEntry;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToLongFunction;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.inject.Inject;
import javax.inject.Singleton;

/* JADX INFO: loaded from: classes2.dex */
@Singleton
public class BubbleData {
    private static final boolean DEBUG = false;
    private static final int MAX_BUBBLES = 5;
    private static final String TAG = "BubbleData";
    private final Context mContext;
    private boolean mExpanded;

    @Nullable
    private Listener mListener;
    private Bubble mSelectedBubble;
    private NotificationListenerService.Ranking mTmpRanking;
    private static final Comparator<Bubble> BUBBLES_BY_SORT_KEY_DESCENDING = Comparator.comparing(new Function() { // from class: com.android.systemui.bubbles.-$$Lambda$BubbleData$vPZCImnk7rTPTX1c7nr0PX7FO2o
        @Override // java.util.function.Function
        public final Object apply(Object obj) {
            return Long.valueOf(BubbleData.sortKey((Bubble) obj));
        }
    }).reversed();
    private static final Comparator<Map.Entry<String, Long>> GROUPS_BY_MAX_SORT_KEY_DESCENDING = Comparator.comparing(new Function() { // from class: com.android.systemui.bubbles.-$$Lambda$JmVH-PWbzq5woEs3Hauzhf2I3Jc
        @Override // java.util.function.Function
        public final Object apply(Object obj) {
            return (Long) ((Map.Entry) obj).getValue();
        }
    }).reversed();
    private TimeSource mTimeSource = new TimeSource() { // from class: com.android.systemui.bubbles.-$$Lambda$0E0fwzH9SS6-aB9lL5npMzupI4Q
        @Override // com.android.systemui.bubbles.BubbleData.TimeSource
        public final long currentTimeMillis() {
            return System.currentTimeMillis();
        }
    };
    private final List<Bubble> mBubbles = new ArrayList();
    private Update mStateChange = new Update(this.mBubbles);

    interface Listener {
        void applyUpdate(Update update);
    }

    interface TimeSource {
        long currentTimeMillis();
    }

    static final class Update {

        @Nullable
        Bubble addedBubble;
        final List<Bubble> bubbles;
        boolean expanded;
        boolean expandedChanged;
        boolean orderChanged;
        final List<Pair<Bubble, Integer>> removedBubbles;

        @Nullable
        Bubble selectedBubble;
        boolean selectionChanged;

        @Nullable
        Bubble updatedBubble;

        private Update(List<Bubble> list) {
            this.removedBubbles = new ArrayList();
            this.bubbles = Collections.unmodifiableList(list);
        }

        boolean anythingChanged() {
            return this.expandedChanged || this.selectionChanged || this.addedBubble != null || this.updatedBubble != null || !this.removedBubbles.isEmpty() || this.orderChanged;
        }

        void bubbleRemoved(Bubble bubble, int i) {
            this.removedBubbles.add(new Pair<>(bubble, Integer.valueOf(i)));
        }
    }

    @Inject
    public BubbleData(Context context) {
        this.mContext = context;
    }

    public boolean hasBubbles() {
        return !this.mBubbles.isEmpty();
    }

    public boolean isExpanded() {
        return this.mExpanded;
    }

    public boolean hasBubbleWithKey(String str) {
        return getBubbleWithKey(str) != null;
    }

    @Nullable
    public Bubble getSelectedBubble() {
        return this.mSelectedBubble;
    }

    public void setExpanded(boolean z) {
        setExpandedInternal(z);
        dispatchPendingChanges();
    }

    public void setSelectedBubble(Bubble bubble) {
        setSelectedBubbleInternal(bubble);
        dispatchPendingChanges();
    }

    public void notificationEntryUpdated(NotificationEntry notificationEntry) {
        Bubble bubbleWithKey = getBubbleWithKey(notificationEntry.key);
        if (bubbleWithKey == null) {
            bubbleWithKey = new Bubble(this.mContext, notificationEntry, new BubbleExpandedView.OnBubbleBlockedListener() { // from class: com.android.systemui.bubbles.-$$Lambda$BubbleData$zesn1_xjTP9VJj3ngsaJURNhUiY
                @Override // com.android.systemui.bubbles.BubbleExpandedView.OnBubbleBlockedListener
                public final void onBubbleBlocked(NotificationEntry notificationEntry2) {
                    this.f$0.onBubbleBlocked(notificationEntry2);
                }
            });
            doAdd(bubbleWithKey);
            trim();
        } else {
            bubbleWithKey.setEntry(notificationEntry);
            doUpdate(bubbleWithKey);
        }
        if (shouldAutoExpand(notificationEntry)) {
            setSelectedBubbleInternal(bubbleWithKey);
            if (!this.mExpanded) {
                setExpandedInternal(true);
            }
        } else if (this.mSelectedBubble == null) {
            setSelectedBubbleInternal(bubbleWithKey);
        }
        dispatchPendingChanges();
    }

    public void notificationEntryRemoved(NotificationEntry notificationEntry, int i) {
        doRemove(notificationEntry.key, i);
        dispatchPendingChanges();
    }

    public void notificationRankingUpdated(NotificationListenerService.RankingMap rankingMap) {
        if (this.mTmpRanking == null) {
            this.mTmpRanking = new NotificationListenerService.Ranking();
        }
        for (String str : rankingMap.getOrderedKeys()) {
            if (hasBubbleWithKey(str)) {
                rankingMap.getRanking(str, this.mTmpRanking);
                if (!this.mTmpRanking.canBubble()) {
                    doRemove(str, 4);
                }
            }
        }
        dispatchPendingChanges();
    }

    private void doAdd(Bubble bubble) {
        if (insertBubble((!isExpanded() || (hasBubbleWithGroupId(bubble.getGroupId()) ^ true)) ? 0 : findFirstIndexForGroup(bubble.getGroupId()), bubble) < this.mBubbles.size() - 1) {
            this.mStateChange.orderChanged = true;
        }
        this.mStateChange.addedBubble = bubble;
        if (isExpanded()) {
            return;
        }
        Update update = this.mStateChange;
        update.orderChanged = packGroup(findFirstIndexForGroup(bubble.getGroupId())) | update.orderChanged;
        setSelectedBubbleInternal(this.mBubbles.get(0));
    }

    private void trim() {
        if (this.mBubbles.size() > 5) {
            this.mBubbles.stream().sorted(Comparator.comparingLong(new ToLongFunction() { // from class: com.android.systemui.bubbles.-$$Lambda$x9O8XLDgnXklCbpbq_xgakOvcgY
                @Override // java.util.function.ToLongFunction
                public final long applyAsLong(Object obj) {
                    return ((Bubble) obj).getLastActivity();
                }
            })).filter(new Predicate() { // from class: com.android.systemui.bubbles.-$$Lambda$BubbleData$cMHgi74d7w0GcIwOfMT2Vp3u6PQ
                @Override // java.util.function.Predicate
                public final boolean test(Object obj) {
                    return this.f$0.lambda$trim$0$BubbleData((Bubble) obj);
                }
            }).findFirst().ifPresent(new Consumer() { // from class: com.android.systemui.bubbles.-$$Lambda$BubbleData$29N_uZXST8y3Cv7BRkVQkHhseh0
                @Override // java.util.function.Consumer
                public final void accept(Object obj) {
                    this.f$0.lambda$trim$1$BubbleData((Bubble) obj);
                }
            });
        }
    }

    public /* synthetic */ boolean lambda$trim$0$BubbleData(Bubble bubble) {
        return !bubble.equals(this.mSelectedBubble);
    }

    public /* synthetic */ void lambda$trim$1$BubbleData(Bubble bubble) {
        doRemove(bubble.getKey(), 2);
    }

    private void doUpdate(Bubble bubble) {
        this.mStateChange.updatedBubble = bubble;
        if (isExpanded()) {
            return;
        }
        int iIndexOf = this.mBubbles.indexOf(bubble);
        this.mBubbles.remove(bubble);
        int iInsertBubble = insertBubble(0, bubble);
        if (iIndexOf != iInsertBubble) {
            packGroup(iInsertBubble);
            this.mStateChange.orderChanged = true;
        }
        setSelectedBubbleInternal(this.mBubbles.get(0));
    }

    private void doRemove(String str, int i) {
        int iIndexForKey = indexForKey(str);
        if (iIndexForKey == -1) {
            return;
        }
        Bubble bubble = this.mBubbles.get(iIndexForKey);
        if (this.mBubbles.size() == 1) {
            setExpandedInternal(false);
            setSelectedBubbleInternal(null);
        }
        if (iIndexForKey < this.mBubbles.size() - 1) {
            this.mStateChange.orderChanged = true;
        }
        this.mBubbles.remove(iIndexForKey);
        this.mStateChange.bubbleRemoved(bubble, i);
        if (!isExpanded()) {
            this.mStateChange.orderChanged |= repackAll();
        }
        if (Objects.equals(this.mSelectedBubble, bubble)) {
            setSelectedBubbleInternal(this.mBubbles.get(Math.min(iIndexForKey, this.mBubbles.size() - 1)));
        }
        bubble.setDismissed();
        maybeSendDeleteIntent(i, bubble.entry);
    }

    public void dismissAll(int i) {
        if (this.mBubbles.isEmpty()) {
            return;
        }
        setExpandedInternal(false);
        setSelectedBubbleInternal(null);
        while (!this.mBubbles.isEmpty()) {
            Bubble bubbleRemove = this.mBubbles.remove(0);
            bubbleRemove.setDismissed();
            maybeSendDeleteIntent(i, bubbleRemove.entry);
            this.mStateChange.bubbleRemoved(bubbleRemove, i);
        }
        dispatchPendingChanges();
    }

    private void dispatchPendingChanges() {
        if (this.mListener != null && this.mStateChange.anythingChanged()) {
            this.mListener.applyUpdate(this.mStateChange);
        }
        this.mStateChange = new Update(this.mBubbles);
    }

    private void setSelectedBubbleInternal(@Nullable Bubble bubble) {
        if (Objects.equals(bubble, this.mSelectedBubble)) {
            return;
        }
        if (bubble != null && !this.mBubbles.contains(bubble)) {
            Log.e(TAG, "Cannot select bubble which doesn't exist! (" + bubble + ") bubbles=" + this.mBubbles);
            return;
        }
        if (this.mExpanded && bubble != null) {
            bubble.markAsAccessedAt(this.mTimeSource.currentTimeMillis());
        }
        this.mSelectedBubble = bubble;
        Update update = this.mStateChange;
        update.selectedBubble = bubble;
        update.selectionChanged = true;
    }

    private void setExpandedInternal(boolean z) {
        if (this.mExpanded == z) {
            return;
        }
        if (z) {
            if (this.mBubbles.isEmpty()) {
                Log.e(TAG, "Attempt to expand stack when empty!");
                return;
            }
            Bubble bubble = this.mSelectedBubble;
            if (bubble == null) {
                Log.e(TAG, "Attempt to expand stack without selected bubble!");
                return;
            } else {
                bubble.markAsAccessedAt(this.mTimeSource.currentTimeMillis());
                this.mStateChange.orderChanged |= repackAll();
            }
        } else if (!this.mBubbles.isEmpty()) {
            this.mStateChange.orderChanged |= repackAll();
            if (this.mBubbles.indexOf(this.mSelectedBubble) > 0) {
                if (!this.mSelectedBubble.isOngoing() && this.mBubbles.get(0).isOngoing()) {
                    setSelectedBubbleInternal(this.mBubbles.get(0));
                } else {
                    this.mBubbles.remove(this.mSelectedBubble);
                    this.mBubbles.add(0, this.mSelectedBubble);
                    packGroup(0);
                }
            }
        }
        this.mExpanded = z;
        Update update = this.mStateChange;
        update.expanded = z;
        update.expandedChanged = true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static long sortKey(Bubble bubble) {
        long lastUpdateTime = bubble.getLastUpdateTime();
        return bubble.isOngoing() ? lastUpdateTime | 4611686018427387904L : lastUpdateTime;
    }

    private int insertBubble(int i, Bubble bubble) {
        long jSortKey = sortKey(bubble);
        Object obj = null;
        while (i < this.mBubbles.size()) {
            Bubble bubble2 = this.mBubbles.get(i);
            String groupId = bubble2.getGroupId();
            if ((!groupId.equals(obj)) && jSortKey > sortKey(bubble2)) {
                this.mBubbles.add(i, bubble);
                return i;
            }
            i++;
            obj = groupId;
        }
        this.mBubbles.add(bubble);
        return this.mBubbles.size() - 1;
    }

    private boolean hasBubbleWithGroupId(final String str) {
        return this.mBubbles.stream().anyMatch(new Predicate() { // from class: com.android.systemui.bubbles.-$$Lambda$BubbleData$H_9shD4W4k6iZvs8GpmXTAxbTbM
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return ((Bubble) obj).getGroupId().equals(str);
            }
        });
    }

    private int findFirstIndexForGroup(String str) {
        for (int i = 0; i < this.mBubbles.size(); i++) {
            if (this.mBubbles.get(i).getGroupId().equals(str)) {
                return i;
            }
        }
        return 0;
    }

    private boolean packGroup(int i) {
        String groupId = this.mBubbles.get(i).getGroupId();
        ArrayList arrayList = new ArrayList();
        for (int size = this.mBubbles.size() - 1; size > i; size--) {
            if (this.mBubbles.get(size).getGroupId().equals(groupId)) {
                arrayList.add(0, this.mBubbles.get(size));
            }
        }
        if (arrayList.isEmpty()) {
            return false;
        }
        this.mBubbles.removeAll(arrayList);
        this.mBubbles.addAll(i + 1, arrayList);
        return true;
    }

    private boolean repackAll() {
        if (this.mBubbles.isEmpty()) {
            return false;
        }
        HashMap map = new HashMap();
        for (Bubble bubble : this.mBubbles) {
            long jLongValue = ((Long) map.getOrDefault(bubble.getGroupId(), 0L)).longValue();
            long jSortKey = sortKey(bubble);
            if (jSortKey > jLongValue) {
                map.put(bubble.getGroupId(), Long.valueOf(jSortKey));
            }
        }
        List<String> list = (List) map.entrySet().stream().sorted(GROUPS_BY_MAX_SORT_KEY_DESCENDING).map(new Function() { // from class: com.android.systemui.bubbles.-$$Lambda$CSz_ibwXhtkKNl72Q8tR5oBgkWk
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return (String) ((Map.Entry) obj).getKey();
            }
        }).collect(Collectors.toList());
        final ArrayList arrayList = new ArrayList(this.mBubbles.size());
        for (final String str : list) {
            Stream<Bubble> streamSorted = this.mBubbles.stream().filter(new Predicate() { // from class: com.android.systemui.bubbles.-$$Lambda$BubbleData$dNlU6_h6UYMtjKJV6CpiMlj80Mk
                @Override // java.util.function.Predicate
                public final boolean test(Object obj) {
                    return ((Bubble) obj).getGroupId().equals(str);
                }
            }).sorted(BUBBLES_BY_SORT_KEY_DESCENDING);
            arrayList.getClass();
            streamSorted.forEachOrdered(new Consumer() { // from class: com.android.systemui.bubbles.-$$Lambda$0tU2wih_2wwdAnw6hE7FT9YuCis
                @Override // java.util.function.Consumer
                public final void accept(Object obj) {
                    arrayList.add((Bubble) obj);
                }
            });
        }
        if (arrayList.equals(this.mBubbles)) {
            return false;
        }
        this.mBubbles.clear();
        this.mBubbles.addAll(arrayList);
        return true;
    }

    private void maybeSendDeleteIntent(int i, NotificationEntry notificationEntry) {
        if (i == 1) {
            Notification.BubbleMetadata bubbleMetadata = notificationEntry.getBubbleMetadata();
            PendingIntent deleteIntent = bubbleMetadata != null ? bubbleMetadata.getDeleteIntent() : null;
            if (deleteIntent != null) {
                try {
                    deleteIntent.send();
                } catch (PendingIntent.CanceledException unused) {
                    Log.w(TAG, "Failed to send delete intent for bubble with key: " + notificationEntry.key);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onBubbleBlocked(NotificationEntry notificationEntry) {
        String strGroupId = Bubble.groupId(notificationEntry);
        int iIndexOf = this.mBubbles.indexOf(this.mSelectedBubble);
        Iterator<Bubble> it = this.mBubbles.iterator();
        while (it.hasNext()) {
            Bubble next = it.next();
            if (next.getGroupId().equals(strGroupId)) {
                this.mStateChange.bubbleRemoved(next, 4);
                it.remove();
            }
        }
        if (this.mBubbles.isEmpty()) {
            setExpandedInternal(false);
            setSelectedBubbleInternal(null);
        } else if (!this.mBubbles.contains(this.mSelectedBubble)) {
            setSelectedBubbleInternal(this.mBubbles.get(Math.min(iIndexOf, this.mBubbles.size() - 1)));
        }
        dispatchPendingChanges();
    }

    private int indexForKey(String str) {
        for (int i = 0; i < this.mBubbles.size(); i++) {
            if (this.mBubbles.get(i).getKey().equals(str)) {
                return i;
            }
        }
        return -1;
    }

    @VisibleForTesting(visibility = VisibleForTesting.Visibility.PRIVATE)
    public List<Bubble> getBubbles() {
        return Collections.unmodifiableList(this.mBubbles);
    }

    @VisibleForTesting(visibility = VisibleForTesting.Visibility.PRIVATE)
    Bubble getBubbleWithKey(String str) {
        for (int i = 0; i < this.mBubbles.size(); i++) {
            Bubble bubble = this.mBubbles.get(i);
            if (bubble.getKey().equals(str)) {
                return bubble;
            }
        }
        return null;
    }

    @VisibleForTesting(visibility = VisibleForTesting.Visibility.PRIVATE)
    void setTimeSource(TimeSource timeSource) {
        this.mTimeSource = timeSource;
    }

    public void setListener(Listener listener) {
        this.mListener = listener;
    }

    boolean shouldAutoExpand(NotificationEntry notificationEntry) {
        Notification.BubbleMetadata bubbleMetadata = notificationEntry.getBubbleMetadata();
        return bubbleMetadata != null && bubbleMetadata.getAutoExpandBubble() && BubbleController.isForegroundApp(this.mContext, notificationEntry.notification.getPackageName());
    }
}
