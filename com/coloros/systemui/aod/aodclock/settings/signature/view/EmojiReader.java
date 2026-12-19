package com.coloros.systemui.aod.aodclock.settings.signature.view;

import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.coloros.systemui.notification.util.NotificationStatisticUtil;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/* JADX INFO: compiled from: EmojiReader.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(bv = {1, 0, 3}, d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\r\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0007\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\bÆ\u0002\u0018\u00002\u00020\u0001:\u0003\u0018\u0019\u001aB\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0014\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u00042\u0006\u0010\u0006\u001a\u00020\u0007J\u000e\u0010\b\u001a\u00020\t2\u0006\u0010\u0006\u001a\u00020\u0007J\u0016\u0010\n\u001a\u00020\u000b2\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010\f\u001a\u00020\tJ\u001c\u0010\n\u001a\u00020\u000b2\f\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u00050\u00042\u0006\u0010\f\u001a\u00020\tJ\u0016\u0010\u000e\u001a\u00020\u000b2\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010\f\u001a\u00020\tJ\u001c\u0010\u000e\u001a\u00020\u000b2\f\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u00050\u00042\u0006\u0010\f\u001a\u00020\tJ\u0016\u0010\u000f\u001a\u00020\u00072\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010\u0010\u001a\u00020\tJ\u001e\u0010\u000f\u001a\u00020\u00072\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010\u0011\u001a\u00020\t2\u0006\u0010\u0010\u001a\u00020\tJ\u0014\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\u00130\u00042\u0006\u0010\u0006\u001a\u00020\u0007J!\u0010\u0014\u001a\u00020\u0015*\u00020\u00072\u0012\u0010\u0016\u001a\u000e\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\u00150\u0017H\u0082\b¨\u0006\u001b"}, d2 = {"Lcom/coloros/systemui/aod/aodclock/settings/signature/view/EmojiReader;", "", "()V", "analyzeText", "", "Lcom/coloros/systemui/aod/aodclock/settings/signature/view/EmojiReader$Node;", "str", "", "getTextLength", "", "isEmojiOfCharIndex", "", "idx", "nodeList", "isEmojiOfVisionIndex", "subSequence", "end", "start", "transToUnicode", "", "forEachCodePoint", "", "action", "Lkotlin/Function1;", "InnerNode", "Node", "StateMachine", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
public final class EmojiReader {
    public static final EmojiReader INSTANCE = new EmojiReader();

    private EmojiReader() {
    }

    public final int getTextLength(@NotNull CharSequence str) {
        Intrinsics.checkParameterIsNotNull(str, "str");
        StateMachine stateMachine = new StateMachine();
        StateMachine.read$default(stateMachine, str, 0, 2, null);
        return stateMachine.getCurrentCharSize();
    }

    @NotNull
    public final List<Node> analyzeText(@NotNull CharSequence str) {
        Intrinsics.checkParameterIsNotNull(str, "str");
        StateMachine stateMachine = new StateMachine();
        StateMachine.read$default(stateMachine, str, 0, 2, null);
        List<InnerNode> charList = stateMachine.getCharList();
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(charList, 10));
        for (InnerNode innerNode : charList) {
            int iCharCount = 0;
            for (Integer code : innerNode.getCodePoint()) {
                Intrinsics.checkExpressionValueIsNotNull(code, "code");
                iCharCount += Character.charCount(code.intValue());
            }
            arrayList.add(new Node(innerNode.getStartIndex(), iCharCount, innerNode.isEmoji(), CollectionsKt.toList(innerNode.getCodePoint())));
        }
        return arrayList;
    }

    public final boolean isEmojiOfVisionIndex(@NotNull CharSequence str, int idx) {
        Intrinsics.checkParameterIsNotNull(str, "str");
        return isEmojiOfVisionIndex(analyzeText(str), idx);
    }

    public final boolean isEmojiOfVisionIndex(@NotNull List<Node> nodeList, int idx) {
        Intrinsics.checkParameterIsNotNull(nodeList, "nodeList");
        return nodeList.get(idx).isEmoji();
    }

    public final boolean isEmojiOfCharIndex(@NotNull CharSequence str, int idx) {
        Intrinsics.checkParameterIsNotNull(str, "str");
        return isEmojiOfCharIndex(analyzeText(str), idx);
    }

    public final boolean isEmojiOfCharIndex(@NotNull List<Node> nodeList, final int idx) {
        Intrinsics.checkParameterIsNotNull(nodeList, "nodeList");
        int iBinarySearch$default = CollectionsKt.binarySearch$default(nodeList, 0, 0, new Function1<Node, Integer>() { // from class: com.coloros.systemui.aod.aodclock.settings.signature.view.EmojiReader$isEmojiOfCharIndex$visionIdx$1
            /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
            {
                super(1);
            }

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Integer invoke(EmojiReader.Node node) {
                return Integer.valueOf(invoke2(node));
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final int invoke2(@NotNull EmojiReader.Node node) {
                Intrinsics.checkParameterIsNotNull(node, "node");
                if (idx < node.getStartIndex()) {
                    return 1;
                }
                return idx >= node.getStartIndex() + node.getLength() ? -1 : 0;
            }
        }, 3, (Object) null);
        if (iBinarySearch$default < 0) {
            return false;
        }
        return isEmojiOfVisionIndex(nodeList, iBinarySearch$default);
    }

    @NotNull
    public final CharSequence subSequence(@NotNull CharSequence str, int end) {
        Intrinsics.checkParameterIsNotNull(str, "str");
        return subSequence(str, 0, end);
    }

    @NotNull
    public final CharSequence subSequence(@NotNull CharSequence str, int start, int end) {
        Integer numValueOf;
        Intrinsics.checkParameterIsNotNull(str, "str");
        if (start < 0 || end > str.length()) {
            throw new IndexOutOfBoundsException("The index should be in range [0," + str.length() + "],but actually start = " + start + " and end = " + end + '.');
        }
        if (start > end) {
            throw new IndexOutOfBoundsException("The start index should be not bigger than end,but actually start = " + start + " and end = " + end + '.');
        }
        if (start == end) {
            return "";
        }
        StateMachine stateMachine = new StateMachine();
        stateMachine.read(str, start + end);
        List<InnerNode> charList = stateMachine.getCharList();
        InnerNode innerNode = (InnerNode) CollectionsKt.getOrNull(charList, start);
        if (innerNode == null) {
            return "";
        }
        int startIndex = innerNode.getStartIndex();
        InnerNode innerNode2 = (InnerNode) CollectionsKt.getOrNull(charList, end - 1);
        if (innerNode2 != null) {
            int startIndex2 = innerNode2.getStartIndex();
            int iCharCount = 0;
            for (Integer cp : innerNode2.getCodePoint()) {
                Intrinsics.checkExpressionValueIsNotNull(cp, "cp");
                iCharCount += Character.charCount(cp.intValue());
            }
            numValueOf = Integer.valueOf(startIndex2 + iCharCount);
        } else {
            numValueOf = null;
        }
        if (numValueOf == null) {
            return str.subSequence(startIndex, str.length());
        }
        return str.subSequence(startIndex, numValueOf.intValue());
    }

    @NotNull
    public final List<String> transToUnicode(@NotNull CharSequence str) {
        Intrinsics.checkParameterIsNotNull(str, "str");
        ArrayList arrayList = new ArrayList();
        int iCharCount = 0;
        while (iCharCount < str.length()) {
            int iCodePointAt = Character.codePointAt(str, iCharCount);
            arrayList.add("U+" + Integer.toHexString(iCodePointAt));
            iCharCount += Character.charCount(iCodePointAt);
        }
        return arrayList;
    }

    private final void forEachCodePoint(@NotNull CharSequence charSequence, Function1<? super Integer, Unit> function1) {
        int iCharCount = 0;
        while (iCharCount < charSequence.length()) {
            int iCodePointAt = Character.codePointAt(charSequence, iCharCount);
            function1.invoke(Integer.valueOf(iCodePointAt));
            iCharCount += Character.charCount(iCodePointAt);
        }
    }

    /* JADX INFO: compiled from: EmojiReader.kt */
    @Metadata(bv = {1, 0, 3}, d1 = {"\u0000F\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010!\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\"\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\b\n\u0002\u0010\r\n\u0002\b\u0003\b\u0002\u0018\u0000  2\u00020\u0001:\u0001 B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\r\u001a\u00020\u000eH\u0002J\b\u0010\u000f\u001a\u00020\u000eH\u0002J\f\u0010\u0010\u001a\b\u0012\u0004\u0012\u00020\u00050\u0011J\u0006\u0010\u0012\u001a\u00020\bJ\u0006\u0010\u0013\u001a\u00020\bJ\u0010\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\bH\u0002J\u0010\u0010\u0017\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\bH\u0002J\u0010\u0010\u0018\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\bH\u0002J\u0010\u0010\u0019\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\bH\u0002J\b\u0010\u001a\u001a\u00020\u000eH\u0002J\b\u0010\u001b\u001a\u00020\u000eH\u0002J\u0018\u0010\u001c\u001a\u00020\u000e2\u0006\u0010\u001d\u001a\u00020\u001e2\b\b\u0002\u0010\u001f\u001a\u00020\bR\u0014\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0005X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\b0\fX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006!"}, d2 = {"Lcom/coloros/systemui/aod/aodclock/settings/signature/view/EmojiReader$StateMachine;", "", "()V", "charUnitList", "", "Lcom/coloros/systemui/aod/aodclock/settings/signature/view/EmojiReader$InnerNode;", "currentChar", "currentCodePoint", "", "currentIndex", "currentState", "emojiModifier", "", "assertEmoji", "", "endChar", "getCharList", "", "getCurrentCharSize", "getCurrentIndex", "isEmojiCodePoint", "", "codePoint", "isRegionalIndicator", "isSpecialSymbol", "maybeEmojiCodePoint", "moveToNext", "moveToPrev", "read", "str", "", "end", "Companion", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
    private static final class StateMachine {
        public static final int Joiner = 8205;
        public static final int ModifierBlack = 65038;
        public static final int ModifierColorFul = 65039;
        public static final int ModifierKeyCap = 8419;
        public static final int STATE_DEFAULT = 0;
        public static final int STATE_EMOJI = 1;
        public static final int STATE_EMOJI_JOIN = 65536;
        public static final int STATE_EMOJI_MODIFIER = 4097;
        public static final int STATE_NATIONAL_FLAG = 257;
        public static final int STATE_PRE_EMOJI = 16;
        private int currentCodePoint;
        private int currentIndex;
        private int currentState;

        /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
        public static final Companion INSTANCE = new Companion(null);

        @NotNull
        private static final IntRange ModifierTagRange = new IntRange(917536, 917631);
        private final Set<Integer> emojiModifier = SetsKt.plus(SetsKt.setOf((Object[]) new Integer[]{Integer.valueOf(ModifierBlack), Integer.valueOf(ModifierColorFul), Integer.valueOf(ModifierKeyCap)}), (Iterable) ModifierTagRange);
        private final List<InnerNode> charUnitList = new ArrayList();
        private InnerNode currentChar = new InnerNode(0, false, null, 6, null);

        private final boolean isRegionalIndicator(int codePoint) {
            return 126976 <= codePoint && 127487 >= codePoint;
        }

        private final boolean isSpecialSymbol(int codePoint) {
            return codePoint == 12336 || codePoint == 169 || codePoint == 174 || codePoint == 8482;
        }

        private final boolean maybeEmojiCodePoint(int codePoint) {
            return codePoint >= 0 && 57 >= codePoint;
        }

        /* JADX INFO: compiled from: EmojiReader.kt */
        @Metadata(bv = {1, 0, 3}, d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\t\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u0011\u0010\b\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000bR\u000e\u0010\f\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000¨\u0006\u0012"}, d2 = {"Lcom/coloros/systemui/aod/aodclock/settings/signature/view/EmojiReader$StateMachine$Companion;", "", "()V", "Joiner", "", "ModifierBlack", "ModifierColorFul", "ModifierKeyCap", "ModifierTagRange", "Lkotlin/ranges/IntRange;", "getModifierTagRange", "()Lkotlin/ranges/IntRange;", "STATE_DEFAULT", "STATE_EMOJI", "STATE_EMOJI_JOIN", "STATE_EMOJI_MODIFIER", "STATE_NATIONAL_FLAG", "STATE_PRE_EMOJI", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
        public static final class Companion {
            private Companion() {
            }

            public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
                this();
            }

            @NotNull
            public final IntRange getModifierTagRange() {
                return StateMachine.ModifierTagRange;
            }
        }

        private final void endChar() {
            this.currentState = 0;
            if (!this.currentChar.getCodePoint().isEmpty()) {
                this.charUnitList.add(this.currentChar);
                this.currentChar = new InnerNode(this.currentIndex, false, null, 6, null);
            }
        }

        private final void assertEmoji() {
            this.currentChar.setEmoji(true);
        }

        private final void moveToNext() {
            this.currentChar.getCodePoint().add(Integer.valueOf(this.currentCodePoint));
            this.currentIndex += Character.charCount(this.currentCodePoint);
        }

        private final void moveToPrev() {
            Integer lastCodePoint = this.currentChar.getCodePoint().removeLast();
            int i = this.currentIndex;
            Intrinsics.checkExpressionValueIsNotNull(lastCodePoint, "lastCodePoint");
            this.currentIndex = i - Character.charCount(lastCodePoint.intValue());
        }

        public static /* synthetic */ void read$default(StateMachine stateMachine, CharSequence charSequence, int i, int i2, Object obj) {
            if ((i2 & 2) != 0) {
                i = charSequence.length();
            }
            stateMachine.read(charSequence, i);
        }

        public final void read(@NotNull CharSequence str, int end) {
            Intrinsics.checkParameterIsNotNull(str, "str");
            while (this.currentIndex < str.length()) {
                this.currentCodePoint = Character.codePointAt(str, this.currentIndex);
                int i = this.currentState;
                if (i == 65536) {
                    if (isEmojiCodePoint(this.currentCodePoint)) {
                        this.currentState = 1;
                        moveToNext();
                    } else {
                        moveToPrev();
                        endChar();
                    }
                } else if (i == 257) {
                    if (isRegionalIndicator(this.currentCodePoint)) {
                        moveToNext();
                        assertEmoji();
                        endChar();
                    } else {
                        assertEmoji();
                        endChar();
                    }
                } else if (i == 16) {
                    if (this.emojiModifier.contains(Integer.valueOf(this.currentCodePoint))) {
                        this.currentState = 4097;
                        moveToNext();
                    } else {
                        endChar();
                    }
                } else if ((i & 1) != 0) {
                    int i2 = this.currentCodePoint;
                    if (8205 == i2) {
                        this.currentState = 65536;
                        moveToNext();
                    } else if (this.emojiModifier.contains(Integer.valueOf(i2))) {
                        this.currentState = 4097;
                        moveToNext();
                    } else {
                        assertEmoji();
                        endChar();
                    }
                } else if (isRegionalIndicator(this.currentCodePoint)) {
                    this.currentState = 257;
                    moveToNext();
                } else if (maybeEmojiCodePoint(this.currentCodePoint)) {
                    this.currentState = 16;
                    moveToNext();
                } else if (isEmojiCodePoint(this.currentCodePoint)) {
                    this.currentState = 1;
                    moveToNext();
                } else {
                    moveToNext();
                    endChar();
                }
                if (getCurrentCharSize() >= end) {
                    break;
                }
            }
            int i3 = this.currentState;
            if (i3 != 0) {
                if ((i3 & 1) != 0) {
                    assertEmoji();
                }
                endChar();
            }
        }

        public final int getCurrentIndex() {
            return this.currentIndex;
        }

        public final int getCurrentCharSize() {
            return this.charUnitList.size();
        }

        @NotNull
        public final List<InnerNode> getCharList() {
            return this.charUnitList;
        }

        private final boolean isEmojiCodePoint(int codePoint) {
            return (127488 <= codePoint && 131071 >= codePoint) || (9472 <= codePoint && 12287 >= codePoint) || isSpecialSymbol(codePoint);
        }
    }

    /* JADX INFO: compiled from: EmojiReader.kt */
    @Metadata(bv = {1, 0, 3}, d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0010\n\u0002\u0010\u000e\n\u0000\b\u0082\b\u0018\u00002\u00020\u0001B'\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0004\u001a\u00020\u0005\u0012\u000e\b\u0002\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\u00030\u0007¢\u0006\u0002\u0010\bJ\t\u0010\u0010\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0011\u001a\u00020\u0005HÆ\u0003J\u000f\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\u00030\u0007HÆ\u0003J-\u0010\u0013\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\u000e\b\u0002\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\u00030\u0007HÆ\u0001J\u0013\u0010\u0014\u001a\u00020\u00052\b\u0010\u0015\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0016\u001a\u00020\u0003HÖ\u0001J\t\u0010\u0017\u001a\u00020\u0018HÖ\u0001R\u0017\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\u00030\u0007¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u001a\u0010\u0004\u001a\u00020\u0005X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0004\u0010\u000b\"\u0004\b\f\u0010\rR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000f¨\u0006\u0019"}, d2 = {"Lcom/coloros/systemui/aod/aodclock/settings/signature/view/EmojiReader$InnerNode;", "", "startIndex", "", "isEmoji", "", "codePoint", "Ljava/util/Deque;", "(IZLjava/util/Deque;)V", "getCodePoint", "()Ljava/util/Deque;", "()Z", "setEmoji", "(Z)V", "getStartIndex", "()I", "component1", "component2", "component3", "copy", "equals", NotificationStatisticUtil.NOTIFICATION_POSITION_OTHER, "hashCode", "toString", "", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
    private static final /* data */ class InnerNode {

        @NotNull
        private final Deque<Integer> codePoint;
        private boolean isEmoji;
        private final int startIndex;

        /* JADX WARN: Multi-variable type inference failed */
        @NotNull
        public static /* synthetic */ InnerNode copy$default(InnerNode innerNode, int i, boolean z, Deque deque, int i2, Object obj) {
            if ((i2 & 1) != 0) {
                i = innerNode.startIndex;
            }
            if ((i2 & 2) != 0) {
                z = innerNode.isEmoji;
            }
            if ((i2 & 4) != 0) {
                deque = innerNode.codePoint;
            }
            return innerNode.copy(i, z, deque);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final int getStartIndex() {
            return this.startIndex;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final boolean getIsEmoji() {
            return this.isEmoji;
        }

        @NotNull
        public final Deque<Integer> component3() {
            return this.codePoint;
        }

        @NotNull
        public final InnerNode copy(int startIndex, boolean isEmoji, @NotNull Deque<Integer> codePoint) {
            Intrinsics.checkParameterIsNotNull(codePoint, "codePoint");
            return new InnerNode(startIndex, isEmoji, codePoint);
        }

        public boolean equals(@Nullable Object other) {
            if (this != other) {
                if (other instanceof InnerNode) {
                    InnerNode innerNode = (InnerNode) other;
                    if (this.startIndex == innerNode.startIndex) {
                        if (!(this.isEmoji == innerNode.isEmoji) || !Intrinsics.areEqual(this.codePoint, innerNode.codePoint)) {
                        }
                    }
                }
                return false;
            }
            return true;
        }

        /* JADX WARN: Multi-variable type inference failed */
        /* JADX WARN: Type inference failed for: r0v3, types: [int] */
        /* JADX WARN: Type inference failed for: r1v1, types: [int] */
        /* JADX WARN: Type inference failed for: r1v2 */
        /* JADX WARN: Type inference failed for: r1v3 */
        public int hashCode() {
            int iHashCode = Integer.hashCode(this.startIndex) * 31;
            boolean z = this.isEmoji;
            ?? r1 = z;
            if (z) {
                r1 = 1;
            }
            int i = (iHashCode + r1) * 31;
            Deque<Integer> deque = this.codePoint;
            return i + (deque != null ? deque.hashCode() : 0);
        }

        @NotNull
        public String toString() {
            return "InnerNode(startIndex=" + this.startIndex + ", isEmoji=" + this.isEmoji + ", codePoint=" + this.codePoint + NavigationBarInflaterView.KEY_CODE_END;
        }

        public InnerNode(int i, boolean z, @NotNull Deque<Integer> codePoint) {
            Intrinsics.checkParameterIsNotNull(codePoint, "codePoint");
            this.startIndex = i;
            this.isEmoji = z;
            this.codePoint = codePoint;
        }

        public final int getStartIndex() {
            return this.startIndex;
        }

        public final boolean isEmoji() {
            return this.isEmoji;
        }

        public final void setEmoji(boolean z) {
            this.isEmoji = z;
        }

        public /* synthetic */ InnerNode(int i, boolean z, LinkedList linkedList, int i2, DefaultConstructorMarker defaultConstructorMarker) {
            this(i, (i2 & 2) != 0 ? false : z, (i2 & 4) != 0 ? new LinkedList() : linkedList);
        }

        @NotNull
        public final Deque<Integer> getCodePoint() {
            return this.codePoint;
        }
    }

    /* JADX INFO: compiled from: EmojiReader.kt */
    @Metadata(bv = {1, 0, 3}, d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010 \n\u0002\b\u0010\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001B+\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\f\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00030\b¢\u0006\u0002\u0010\tJ\t\u0010\u0010\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0011\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0012\u001a\u00020\u0006HÆ\u0003J\u000f\u0010\u0013\u001a\b\u0012\u0004\u0012\u00020\u00030\bHÆ\u0003J7\u0010\u0014\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00062\u000e\b\u0002\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00030\bHÆ\u0001J\u0013\u0010\u0015\u001a\u00020\u00062\b\u0010\u0016\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0017\u001a\u00020\u0003HÖ\u0001J\t\u0010\u0018\u001a\u00020\u0019HÖ\u0001R\u0017\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00030\b¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000bR\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\fR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000eR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u000e¨\u0006\u001a"}, d2 = {"Lcom/coloros/systemui/aod/aodclock/settings/signature/view/EmojiReader$Node;", "", "startIndex", "", "length", "isEmoji", "", "codePoint", "", "(IIZLjava/util/List;)V", "getCodePoint", "()Ljava/util/List;", "()Z", "getLength", "()I", "getStartIndex", "component1", "component2", "component3", "component4", "copy", "equals", NotificationStatisticUtil.NOTIFICATION_POSITION_OTHER, "hashCode", "toString", "", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
    public static final /* data */ class Node {

        @NotNull
        private final List<Integer> codePoint;
        private final boolean isEmoji;
        private final int length;
        private final int startIndex;

        /* JADX WARN: Multi-variable type inference failed */
        @NotNull
        public static /* synthetic */ Node copy$default(Node node, int i, int i2, boolean z, List list, int i3, Object obj) {
            if ((i3 & 1) != 0) {
                i = node.startIndex;
            }
            if ((i3 & 2) != 0) {
                i2 = node.length;
            }
            if ((i3 & 4) != 0) {
                z = node.isEmoji;
            }
            if ((i3 & 8) != 0) {
                list = node.codePoint;
            }
            return node.copy(i, i2, z, list);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final int getStartIndex() {
            return this.startIndex;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final int getLength() {
            return this.length;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final boolean getIsEmoji() {
            return this.isEmoji;
        }

        @NotNull
        public final List<Integer> component4() {
            return this.codePoint;
        }

        @NotNull
        public final Node copy(int startIndex, int length, boolean isEmoji, @NotNull List<Integer> codePoint) {
            Intrinsics.checkParameterIsNotNull(codePoint, "codePoint");
            return new Node(startIndex, length, isEmoji, codePoint);
        }

        public boolean equals(@Nullable Object other) {
            if (this != other) {
                if (other instanceof Node) {
                    Node node = (Node) other;
                    if (this.startIndex == node.startIndex) {
                        if (this.length == node.length) {
                            if (!(this.isEmoji == node.isEmoji) || !Intrinsics.areEqual(this.codePoint, node.codePoint)) {
                            }
                        }
                    }
                }
                return false;
            }
            return true;
        }

        /* JADX WARN: Multi-variable type inference failed */
        /* JADX WARN: Type inference failed for: r0v5, types: [int] */
        /* JADX WARN: Type inference failed for: r1v3, types: [int] */
        /* JADX WARN: Type inference failed for: r1v4 */
        /* JADX WARN: Type inference failed for: r1v5 */
        public int hashCode() {
            int iHashCode = ((Integer.hashCode(this.startIndex) * 31) + Integer.hashCode(this.length)) * 31;
            boolean z = this.isEmoji;
            ?? r1 = z;
            if (z) {
                r1 = 1;
            }
            int i = (iHashCode + r1) * 31;
            List<Integer> list = this.codePoint;
            return i + (list != null ? list.hashCode() : 0);
        }

        @NotNull
        public String toString() {
            return "Node(startIndex=" + this.startIndex + ", length=" + this.length + ", isEmoji=" + this.isEmoji + ", codePoint=" + this.codePoint + NavigationBarInflaterView.KEY_CODE_END;
        }

        public Node(int i, int i2, boolean z, @NotNull List<Integer> codePoint) {
            Intrinsics.checkParameterIsNotNull(codePoint, "codePoint");
            this.startIndex = i;
            this.length = i2;
            this.isEmoji = z;
            this.codePoint = codePoint;
        }

        public final int getStartIndex() {
            return this.startIndex;
        }

        public final int getLength() {
            return this.length;
        }

        public final boolean isEmoji() {
            return this.isEmoji;
        }

        @NotNull
        public final List<Integer> getCodePoint() {
            return this.codePoint;
        }
    }
}
