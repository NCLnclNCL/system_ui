package androidx.slice.builders.impl;

import android.graphics.drawable.Icon;
import androidx.annotation.RequiresApi;
import androidx.annotation.RestrictTo;
import androidx.core.graphics.drawable.IconCompat;
import androidx.slice.Slice;
import androidx.slice.SliceSpec;

/* JADX INFO: loaded from: classes.dex */
@RequiresApi(19)
@RestrictTo({RestrictTo.Scope.LIBRARY})
public class MessagingV1Impl extends TemplateBuilderImpl implements MessagingBuilder {
    @Override // androidx.slice.builders.impl.TemplateBuilderImpl
    public void apply(Slice.Builder builder) {
    }

    public MessagingV1Impl(Slice.Builder builder, SliceSpec sliceSpec) {
        super(builder, sliceSpec);
    }

    @Override // androidx.slice.builders.impl.MessagingBuilder
    public void add(TemplateBuilderImpl templateBuilderImpl) {
        getBuilder().addSubSlice(templateBuilderImpl.build(), "message");
    }

    @Override // androidx.slice.builders.impl.MessagingBuilder
    public TemplateBuilderImpl createMessageBuilder() {
        return new MessageBuilder(this);
    }

    public static final class MessageBuilder extends TemplateBuilderImpl implements MessagingBuilder.MessageBuilder {
        @Override // androidx.slice.builders.impl.TemplateBuilderImpl
        public void apply(Slice.Builder builder) {
        }

        public MessageBuilder(MessagingV1Impl messagingV1Impl) {
            super(messagingV1Impl.createChildBuilder(), null);
        }

        @Override // androidx.slice.builders.impl.MessagingBuilder.MessageBuilder
        @RequiresApi(23)
        public void addSource(Icon icon) {
            getBuilder().addIcon(IconCompat.createFromIcon(icon), "source", new String[0]);
        }

        @Override // androidx.slice.builders.impl.MessagingBuilder.MessageBuilder
        public void addText(CharSequence charSequence) {
            getBuilder().addText(charSequence, (String) null, new String[0]);
        }

        @Override // androidx.slice.builders.impl.MessagingBuilder.MessageBuilder
        public void addTimestamp(long j) {
            getBuilder().addTimestamp(j, (String) null, new String[0]);
        }
    }
}
