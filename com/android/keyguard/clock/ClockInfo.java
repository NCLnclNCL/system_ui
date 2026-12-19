package com.android.keyguard.clock;

import android.graphics.Bitmap;
import java.util.function.Supplier;

/* JADX INFO: loaded from: classes.dex */
final class ClockInfo {
    private final String mId;
    private final String mName;
    private final Supplier<Bitmap> mPreview;
    private final Supplier<Bitmap> mThumbnail;
    private final String mTitle;

    private ClockInfo(String str, String str2, String str3, Supplier<Bitmap> supplier, Supplier<Bitmap> supplier2) {
        this.mName = str;
        this.mTitle = str2;
        this.mId = str3;
        this.mThumbnail = supplier;
        this.mPreview = supplier2;
    }

    String getName() {
        return this.mName;
    }

    String getTitle() {
        return this.mTitle;
    }

    String getId() {
        return this.mId;
    }

    Bitmap getThumbnail() {
        return this.mThumbnail.get();
    }

    Bitmap getPreview() {
        return this.mPreview.get();
    }

    static Builder builder() {
        return new Builder();
    }

    static class Builder {
        private String mId;
        private String mName;
        private Supplier<Bitmap> mPreview;
        private Supplier<Bitmap> mThumbnail;
        private String mTitle;

        Builder() {
        }

        public ClockInfo build() {
            return new ClockInfo(this.mName, this.mTitle, this.mId, this.mThumbnail, this.mPreview);
        }

        public Builder setName(String str) {
            this.mName = str;
            return this;
        }

        public Builder setTitle(String str) {
            this.mTitle = str;
            return this;
        }

        public Builder setId(String str) {
            this.mId = str;
            return this;
        }

        public Builder setThumbnail(Supplier<Bitmap> supplier) {
            this.mThumbnail = supplier;
            return this;
        }

        public Builder setPreview(Supplier<Bitmap> supplier) {
            this.mPreview = supplier;
            return this;
        }
    }
}
