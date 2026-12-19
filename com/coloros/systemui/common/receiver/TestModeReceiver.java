package com.coloros.systemui.common.receiver;

import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import org.jetbrains.annotations.NotNull;

/* JADX INFO: compiled from: TestModeReceiver.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(bv = {1, 0, 3}, d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0010\u000e\n\u0002\b\u0003\u0018\u0000 \u00072\u00020\u0001:\u0001\u0007B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0013\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004H\u0014¢\u0006\u0002\u0010\u0006¨\u0006\b"}, d2 = {"Lcom/coloros/systemui/common/receiver/TestModeReceiver;", "Lcom/coloros/systemui/common/receiver/AbstractReceiver;", "()V", "getActions", "", "", "()[Ljava/lang/String;", "Companion", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
public final class TestModeReceiver extends AbstractReceiver {

    @NotNull
    public static final String ACTION_TEST_MODE = "oppo.action.open.TEST_MODE";

    @NotNull
    public static final String EXTRA_TEST_MODE_SHOW = "show";

    @NotNull
    public static final String EXTRA_TEST_MODE_TEST = "test";

    @NotNull
    public static final String EXTRA_TEST_MODE_TYPE = "type";

    @NotNull
    public static final String EXTRA_TEST_MODE_TYPE_5G_ANIM = "anim_5g";

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    @NotNull
    private static final TestModeReceiver instance = new TestModeReceiver();

    /* JADX INFO: compiled from: TestModeReceiver.kt */
    @Metadata(bv = {1, 0, 3}, d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u0011\u0010\t\u001a\u00020\n¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\f¨\u0006\r"}, d2 = {"Lcom/coloros/systemui/common/receiver/TestModeReceiver$Companion;", "", "()V", "ACTION_TEST_MODE", "", "EXTRA_TEST_MODE_SHOW", "EXTRA_TEST_MODE_TEST", "EXTRA_TEST_MODE_TYPE", "EXTRA_TEST_MODE_TYPE_5G_ANIM", "instance", "Lcom/coloros/systemui/common/receiver/TestModeReceiver;", "getInstance", "()Lcom/coloros/systemui/common/receiver/TestModeReceiver;", "SystemUI_realmeRelease"}, k = 1, mv = {1, 1, 15})
    public static final class Companion {
        private Companion() {
        }

        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        @NotNull
        public final TestModeReceiver getInstance() {
            return TestModeReceiver.instance;
        }
    }

    private TestModeReceiver() {
    }

    @Override // com.coloros.systemui.common.receiver.AbstractReceiver
    @NotNull
    protected String[] getActions() {
        return new String[]{ACTION_TEST_MODE};
    }
}
