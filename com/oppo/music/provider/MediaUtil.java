package com.oppo.music.provider;

import android.net.Uri;
import android.provider.BaseColumns;

/* JADX INFO: loaded from: classes.dex */
public class MediaUtil {
    public static final String AUDIO_THUMB_FOLDER = "Android/data/com.oppo.music/.audiothumbs";
    public static final String AUTHORITY = "oppomedia";
    public static final String THUMB_FILE_PREFIX = "thumb_";

    public static final class AudioThumb {
        public static final String CONTENT_ITEM_TYPE = "vnd.android.cursor.item/vnd.com.oppo.music";
        public static final String CONTENT_TYPE = "vnd.android.cursor.dir/vnd.com.oppo.music";
        public static final String TNAME = "audio_thumb";
        public static final Uri CONTENT_URI = Uri.parse("content://oppomedia/audio_thumb");
        public static final Uri AUDIO_URI = Uri.parse("content://oppomedia/audio_thumb/audio");

        public static final class AudioThumbColumns implements BaseColumns {
            public static final String AUDIO_ID = "audio_id";
            public static final String DATA = "_data";
            public static final String DEFAULT_SORT_ORDER = "created DESC";
            public static final String _ID = "_id";
        }
    }

    public static final class Download {
        public static final Uri CONTENT_URI = Uri.parse("content://oppomedia/download");
        public static final String TABLE_NAME = "download";

        public static final class Columns implements BaseColumns {
            public static final String ARTIST_NAME = "artist_name";
            public static final String DOWNLOAD_ID = "download_id";
            public static final String DOWNLOAD_STATUS = "download_status";
            public static final String LOCAL_ID = "local_id";
            public static final String SAVE_PATH = "save_path";
            public static final String THUMB_URL = "thumb_url";
            public static final String TRACK_NAME = "track_name";
        }
    }

    public static final class OnlineTrackCache {
        public static final Uri CONTENT_URI = Uri.parse("content://oppomedia/online_track_cache");
        public static final String TABLE_NAME = "online_track_cache";

        public static final class Columns implements BaseColumns {
            public static final String ALBUM_ID = "album_id";
            public static final String ALBUM_NAME = "album_name";
            public static final String ARTIST_ID = "artist_id";
            public static final String ARTIST_NAME = "artist_name";
            public static final String DURATION = "duration";
            public static final String LYRIC_URL = "lyric_url";
            public static final String THUMB_URL = "thumb_url";
            public static final String TRACK_ID = "track_id";
            public static final String TRACK_NAME = "track_name";
        }
    }

    public static final class PlaylistMap {
        public static final String CONTENT_ITEM_TYPE = "vnd.android.cursor.item/vnd.com.oppo.music";
        public static final String CONTENT_TYPE = "vnd.android.cursor.dir/vnd.com.oppo.music";
        public static final Uri CONTENT_URI = Uri.parse("content://oppomedia/audio_playlists_map");
        public static final String TNAME = "audio_playlists_map";

        public final class PlaylistMapColumns implements BaseColumns {
            public static final String AUDIO_ID = "audio_id";
            public static final String DEFAULT_SORT_ORDER = "created DESC";
            public static final String PLAYLIST_ID = "playlist_id";
            public static final String PLAY_ORDER = "play_order";
            public static final String _ID = "_id";

            public PlaylistMapColumns() {
            }
        }
    }

    public class AudioThumb_TB {
        public int _id;
        public int audio_id;
        public String data;

        public AudioThumb_TB() {
        }

        public AudioThumb_TB(int i, int i2, String str) {
            this._id = i;
            this.audio_id = i2;
            this.data = str;
        }

        public void setData(String str) {
            this.data = str;
        }
    }

    public class PlaylistMap_TB {
        public int _id;
        public int audio_id;
        public String play_order;
        public int playlist_id;

        public PlaylistMap_TB() {
        }

        public PlaylistMap_TB(int i, int i2, int i3, String str) {
            this._id = i;
            this.audio_id = i2;
            this.playlist_id = i3;
            this.play_order = str;
        }

        public void setPlay_order(String str) {
            this.play_order = str;
        }
    }
}
