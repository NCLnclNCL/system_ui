package com.oppo.music.manager;

import com.oppo.music.media.PlaylistItem;
import com.oppo.music.utils.PlayServiceUtils;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class LyricRequest extends Request {
    private PlaylistItem[] mItems;
    private Map<PlaylistItem, String> mLyricPaths = new HashMap();

    public LyricRequest(PlaylistItem[] playlistItemArr) {
        this.mItems = playlistItemArr;
    }

    public Map<PlaylistItem, String> getLyricPath() {
        return this.mLyricPaths;
    }

    public PlaylistItem[] getPlaylistItem() {
        return this.mItems;
    }

    @Override // com.oppo.music.manager.Request
    public void execute() {
        PlaylistItem[] playlistItemArr = this.mItems;
        if (playlistItemArr != null) {
            for (PlaylistItem playlistItem : playlistItemArr) {
                this.mLyricPaths.put(playlistItem, PlayServiceUtils.getLyricPath(playlistItem));
            }
        }
    }
}
