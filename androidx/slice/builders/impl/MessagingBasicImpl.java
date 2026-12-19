package androidx.slice.builders.impl;

import android.graphics.drawable.Icon;
import android.os.Build;
import androidx.annotation.RequiresApi;
import androidx.annotation.RestrictTo;
import androidx.core.graphics.drawable.IconCompat;
import androidx.slice.Slice;
import androidx.slice.SliceSpec;
import com.color.settingslib.provider.ColorSearchIndexablesContract;

/* JADX INFO: loaded from: classes.dex */
@RequiresApi(19)
@RestrictTo({RestrictTo.Scope.LIBRARY})
public class MessagingBasicImpl extends TemplateBuilderImpl implements MessagingBuilder {
    private MessageBuilder mLastMessage;

    public MessagingBasicImpl(Slice.Builder builder, SliceSpec sliceSpec) {
        super(builder, sliceSpec);
    }

    @Override // androidx.slice.builders.impl.TemplateBuilderImpl
    public void apply(Slice.Builder builder) {
        if (this.mLastMessage != null) {
            Slice.Builder builderAddHints = new Slice.Builder(getBuilder()).addHints("list_item");
            if (Build.VERSION.SDK_INT >= 23 && this.mLastMessage.mIcon != null) {
                builderAddHints.addSubSlice(this.mLastMessage.mIcon);
            }
            if (this.mLastMessage.mText != null) {
                builderAddHints.addText(this.mLastMessage.mText, (String) null, new String[0]);
            }
            builder.addSubSlice(builderAddHints.build());
        }
    }

    @Override // androidx.slice.builders.impl.MessagingBuilder
    public void add(TemplateBuilderImpl templateBuilderImpl) {
        MessageBuilder messageBuilder = (MessageBuilder) templateBuilderImpl;
        MessageBuilder messageBuilder2 = this.mLastMessage;
        if (messageBuilder2 == null || messageBuilder2.mTimestamp < messageBuilder.mTimestamp) {
            this.mLastMessage = messageBuilder;
        }
    }

    @Override // androidx.slice.builders.impl.MessagingBuilder
    public TemplateBuilderImpl createMessageBuilder() {
        return new MessageBuilder(this);
    }

    public static final class MessageBuilder extends TemplateBuilderImpl implements MessagingBuilder.MessageBuilder {

        @RequiresApi(23)
        Slice mIcon;
        CharSequence mText;
        long mTimestamp;

        @Override // androidx.slice.builders.impl.TemplateBuilderImpl
        public void apply(Slice.Builder builder) {
        }

        public MessageBuilder(MessagingBasicImpl messagingBasicImpl) {
            this(messagingBasicImpl.createChildBuilder());
        }

        private MessageBuilder(Slice.Builder builder) {
            super(builder, null);
        }

        @Override // androidx.slice.builders.impl.MessagingBuilder.MessageBuilder
        @RequiresApi(23)
        public void addSource(Icon icon) {
            this.mIcon = getBuilder().addIcon(IconCompat.createFromIcon(icon), "source", "no_tint").addHints(ColorSearchIndexablesContract.RawData.COLUMN_TITLE).build();
        }

        @Override // androidx.slice.builders.impl.MessagingBuilder.MessageBuilder
        public void addText(CharSequence charSequence) {
            this.mText = charSequence;
        }

        @Override // androidx.slice.builders.impl.MessagingBuilder.MessageBuilder
        public void addTimestamp(long j) {
            this.mTimestamp = j;
        }
    }
}
