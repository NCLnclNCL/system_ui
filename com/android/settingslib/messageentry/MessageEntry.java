package com.android.settingslib.messageentry;

/* JADX INFO: loaded from: classes.dex */
public class MessageEntry {
    private int displayOrder;
    private String entrancePath;
    private String msgId;
    private String pkgName;
    private String targetAction;
    private String targetPackageName;
    private String title;
    private String titleResName;

    private MessageEntry(Builder builder) {
        this.msgId = builder.msgId;
        this.title = builder.title;
        this.titleResName = builder.titleResName;
        this.displayOrder = builder.displayOrder;
        this.pkgName = builder.pkgName;
        this.targetAction = builder.targetAction;
        this.targetPackageName = builder.targetPackageName;
        this.entrancePath = builder.entrancePath;
    }

    public String getMsgId() {
        return this.msgId;
    }

    public String getTitle() {
        return this.title;
    }

    public String getTitleResName() {
        return this.titleResName;
    }

    public int getDisplayOrder() {
        return this.displayOrder;
    }

    public String getPkgName() {
        return this.pkgName;
    }

    public String getTargetAction() {
        return this.targetAction;
    }

    public String getTargetPackageName() {
        return this.targetPackageName;
    }

    public String getEntrancePath() {
        return this.entrancePath;
    }

    public static class Builder {
        private int displayOrder;
        private String entrancePath;
        private String msgId;
        private String pkgName;
        private String targetAction;
        private String targetPackageName;
        private String title;
        private String titleResName;

        public Builder(String str, String str2) {
            this.msgId = str;
            this.pkgName = str2;
        }

        public Builder title(String str) {
            this.title = str;
            return this;
        }

        public Builder titleResName(String str) {
            this.titleResName = str;
            return this;
        }

        public Builder displayOrder(int i) {
            this.displayOrder = i;
            return this;
        }

        public Builder targetAction(String str) {
            this.targetAction = str;
            return this;
        }

        public Builder targetPackageName(String str) {
            this.targetPackageName = str;
            return this;
        }

        public Builder entrancePath(String str) {
            this.entrancePath = str;
            return this;
        }

        public MessageEntry build() {
            return new MessageEntry(this);
        }
    }
}
