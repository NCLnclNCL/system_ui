package com.oppo.music;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaScanner;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.ParcelFileDescriptor;
import android.text.TextUtils;
import com.oppo.music.cahce.DiskBasedCache;
import com.oppo.music.media.Playlist;
import com.oppo.music.media.PlaylistItem;
import com.oppo.music.media.Track;
import com.oppo.music.service.ISearchCallBack;
import com.oppo.music.utils.MyLog;
import com.oppo.music.utils.PlayServiceUtils;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class MusicPlayer {
    private static final String ACTION_SHUTDOWN = "oppo.intent.action.ACTION_SHUTDOWN";
    public static final String EXTRA_IS_ONLINT = "is online";
    public static final String EXTRA_LYRIC_PATH = "lyric path";
    public static final String EXTRA_THUMB_PATH = "thumb path";
    public static final String LYRIC_UPDATE = "com.oppo.music.lyric.update";
    private static final String META_CHANGED = "com.oppo.music.service.meta_changed";
    private static final int META_CHANGED_HANDLER = 2;
    private static final int MUSIC_LYRIC_UPDATE = 8;
    private static final int MUSIC_PLAYBACK_COMPLETE = 7;
    private static final int MUSIC_QUEUE_CHANGED = 6;
    private static final int MUSIC_SERVICE_Bind_FAILED = 5;
    private static final int MUSIC_SERVICE_Bind_SUCCESS = 4;
    private static final int MUSIC_SERVICE_DISCONNECTED = 3;
    private static final int MUSIC_THUMB_BMP_UPDATE = 10;
    private static final int MUSIC_THUMB_UPDATE = 9;
    public static final String PLAYBACK_COMPLETE = "com.oppo.music.service.playback_complete";
    private static final String PLAYSTATE_CHANGED = "com.oppo.music.service.playstate_changed";
    private static final int PLAYSTATE_CHANGED_HANDLER = 1;
    public static final String QUEUE_CHANGED = "com.oppo.music.service.queue_changed";
    private static final String TAG = "MusicPlayer";
    public static final String THUMB_UPDATE = "com.oppo.music.thumb.update";
    private static boolean isLockScreenApk = false;
    private static Context mContext;
    private static MusicPlayer mMusicPlayer;
    private MyHandler mHandler;
    private IMusicBindResultListener mIMusicBindResultListener;
    private IMusicMutilsThumbLyricUpdatedListener mIMusicMutilsThumbLyricUpdatedListener;
    private IMusicStateChangeListener mIMusicStateChangeListener;
    private IMusicThumbLyricUpdatedListener mIMusicThumbLyricUpdatedListener;
    private boolean DEBUG = true;
    private final int FIVE_SECONDS = 5000;
    private BroadcastReceiver mBroadcastReceiver = new BroadcastReceiver() { // from class: com.oppo.music.MusicPlayer.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (MusicPlayer.this.DEBUG) {
                MyLog.d(MusicPlayer.TAG, "onReceive strAction = " + action);
            }
            if ("com.oppo.music.service.playstate_changed".equals(action)) {
                if (MusicPlayer.isLockScreenApk && MusicPlayer.this.isNeedToBind()) {
                    MusicPlayer.this.beginForLockScreen();
                }
                MusicPlayer.this.mHandler.sendEmptyMessage(1);
                return;
            }
            if ("com.oppo.music.service.meta_changed".equals(action)) {
                MusicPlayer.this.mHandler.sendEmptyMessage(2);
                return;
            }
            if (MusicPlayer.ACTION_SHUTDOWN.equals(action)) {
                MusicPlayer.this.end();
                return;
            }
            if ("com.oppo.music.service.queue_changed".equals(action)) {
                MusicPlayer.this.mHandler.sendEmptyMessage(6);
                return;
            }
            if ("com.oppo.music.service.playback_complete".equals(action)) {
                MusicPlayer.this.mHandler.sendEmptyMessage(7);
                return;
            }
            if ("com.oppo.music.thumb.update".equals(action)) {
                String stringExtra = intent.getStringExtra("thumb path");
                if (stringExtra == null || TextUtils.isEmpty(stringExtra)) {
                    MusicPlayer.this.handleMusicThumbUpdated(null);
                    return;
                }
                boolean booleanExtra = intent.getBooleanExtra("is online", false);
                Message messageObtainMessage = MusicPlayer.this.mHandler.obtainMessage();
                messageObtainMessage.what = 9;
                messageObtainMessage.arg1 = booleanExtra ? 1 : 0;
                messageObtainMessage.obj = stringExtra;
                MusicPlayer.this.mHandler.sendMessage(messageObtainMessage);
                return;
            }
            if ("com.oppo.music.lyric.update".equals(action)) {
                Message messageObtainMessage2 = MusicPlayer.this.mHandler.obtainMessage();
                messageObtainMessage2.what = 8;
                messageObtainMessage2.obj = intent.getStringExtra("lyric path");
                MusicPlayer.this.mHandler.sendMessageDelayed(messageObtainMessage2, 50L);
            }
        }
    };
    private IBinder mIBinder = null;
    private ServiceConnection mConnection = new ServiceConnection() { // from class: com.oppo.music.MusicPlayer.3
        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            if (iBinder != null) {
                MusicPlayer.this.mIBinder = iBinder;
                MusicPlayer.this.mHandler.sendEmptyMessage(4);
                MyLog.d(MusicPlayer.TAG, "onServiceConnected, intialFinished true");
            } else {
                MyLog.d(MusicPlayer.TAG, "onServiceConnected, intialFinished false");
                MusicPlayer.this.mHandler.sendEmptyMessage(5);
            }
        }

        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName componentName) {
            MyLog.e(MusicPlayer.TAG, "onServiceDisconnected, unbindService");
            MusicPlayer.this.mIBinder = null;
            MusicPlayer.this.mHandler.sendEmptyMessage(3);
        }
    };

    public interface IMusicBindResultListener {
        void onMusicBindResult(boolean z);
    }

    public interface IMusicMutilsThumbLyricUpdatedListener {
        void onMusicMutilsLyricUpdated(Map<PlaylistItem, String> map, PlaylistItem[] playlistItemArr);

        void onMusicMutilsThumbUpdated(Map<PlaylistItem, Bitmap> map, PlaylistItem[] playlistItemArr);
    }

    public interface IMusicStateChangeListener {
        void OnMusicPlaybackCompleted();

        void OnMusicQueueChanged();

        void onMetaChanged();

        void onMusicServiceConnected();

        void onMusicServiceDisconnected();

        void onPlayStatechanged();
    }

    public interface IMusicThumbLyricUpdatedListener {
        void onMusicLyricUpdated(String str);

        void onMusicThumbUpdated(Bitmap bitmap);
    }

    private class MyHandler extends Handler {
        public MyHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            switch (message.what) {
                case 1:
                    MusicPlayer.this.handlePlayStateChanged();
                    return;
                case 2:
                    MusicPlayer.this.handleMetaChanged();
                    return;
                case 3:
                    MusicPlayer.this.handleMusicServiceDisconnected();
                    break;
                case 4:
                    MusicPlayer.this.handleMusicServiceBindResult(true);
                    return;
                case 5:
                    break;
                case 6:
                    MusicPlayer.this.handleMusicQueueChanged();
                    return;
                case 7:
                    MusicPlayer.this.handleMusicPlaybackCompleted();
                    return;
                case 8:
                    MusicPlayer.this.handleMusicLyricUpdated((String) message.obj);
                    return;
                case 9:
                    MusicPlayer.this.handleMusicThumbUpdated((String) message.obj, message.arg1 == 1);
                    return;
                case 10:
                    MusicPlayer.this.handleMusicThumbUpdated((Bitmap) message.obj);
                    return;
                default:
                    return;
            }
            MusicPlayer.this.handleMusicServiceBindResult(false);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleMusicServiceDisconnected() {
        IMusicStateChangeListener iMusicStateChangeListener = this.mIMusicStateChangeListener;
        if (iMusicStateChangeListener != null) {
            iMusicStateChangeListener.onMusicServiceDisconnected();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleMusicServiceBindResult(boolean z) {
        IMusicBindResultListener iMusicBindResultListener = this.mIMusicBindResultListener;
        if (iMusicBindResultListener != null) {
            iMusicBindResultListener.onMusicBindResult(z);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handlePlayStateChanged() {
        IMusicStateChangeListener iMusicStateChangeListener = this.mIMusicStateChangeListener;
        if (iMusicStateChangeListener != null) {
            iMusicStateChangeListener.onPlayStatechanged();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleMetaChanged() {
        IMusicStateChangeListener iMusicStateChangeListener = this.mIMusicStateChangeListener;
        if (iMusicStateChangeListener != null) {
            iMusicStateChangeListener.onMetaChanged();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleMusicQueueChanged() {
        IMusicStateChangeListener iMusicStateChangeListener = this.mIMusicStateChangeListener;
        if (iMusicStateChangeListener != null) {
            iMusicStateChangeListener.OnMusicQueueChanged();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleMusicPlaybackCompleted() {
        IMusicStateChangeListener iMusicStateChangeListener = this.mIMusicStateChangeListener;
        if (iMusicStateChangeListener != null) {
            iMusicStateChangeListener.OnMusicPlaybackCompleted();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleMusicThumbUpdated(Bitmap bitmap) {
        IMusicThumbLyricUpdatedListener iMusicThumbLyricUpdatedListener = this.mIMusicThumbLyricUpdatedListener;
        if (iMusicThumbLyricUpdatedListener != null) {
            iMusicThumbLyricUpdatedListener.onMusicThumbUpdated(bitmap);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleMusicLyricUpdated(String str) {
        MyLog.d(TAG, "handleMusicLyricUpdated, path=" + str);
        IMusicThumbLyricUpdatedListener iMusicThumbLyricUpdatedListener = this.mIMusicThumbLyricUpdatedListener;
        if (iMusicThumbLyricUpdatedListener != null) {
            iMusicThumbLyricUpdatedListener.onMusicLyricUpdated(str);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleMusicThumbUpdated(final String str, final boolean z) {
        if (str == null || TextUtils.isEmpty(str)) {
            MyLog.d(TAG, "handleMusicThumbUpdated, path is null.");
        } else {
            new Thread(new Runnable() { // from class: com.oppo.music.MusicPlayer.2
                @Override // java.lang.Runnable
                public void run() throws Throwable {
                    Bitmap bitmapDecodeBitmap;
                    MyLog.d(MusicPlayer.TAG, "handleMusicThumbUpdated, run, path=" + str);
                    if (z) {
                        bitmapDecodeBitmap = MusicPlayer.this.getBitmapFromSdCache(str);
                        if (bitmapDecodeBitmap == null) {
                            bitmapDecodeBitmap = MusicPlayer.this.decodeBitmap(str);
                        }
                    } else {
                        bitmapDecodeBitmap = MusicPlayer.this.decodeBitmap(str);
                        if (bitmapDecodeBitmap == null) {
                            long jCurrentTimeMillis = System.currentTimeMillis();
                            bitmapDecodeBitmap = MusicPlayer.this.getBitmapFromAudioFile(str);
                            MyLog.v(MusicPlayer.TAG, "getBitmapFromAudioFile time=" + (System.currentTimeMillis() - jCurrentTimeMillis));
                        }
                    }
                    MusicPlayer.this.mHandler.removeMessages(10);
                    Message messageObtainMessage = MusicPlayer.this.mHandler.obtainMessage();
                    messageObtainMessage.what = 10;
                    messageObtainMessage.obj = bitmapDecodeBitmap;
                    MusicPlayer.this.mHandler.sendMessage(messageObtainMessage);
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:28:0x0029 A[EXC_TOP_SPLITTER, PHI: r3 r7
  0x0029: PHI (r3v3 android.graphics.Bitmap) = (r3v11 android.graphics.Bitmap), (r3v5 android.graphics.Bitmap) binds: [B:23:0x003f, B:11:0x0027] A[DONT_GENERATE, DONT_INLINE]
  0x0029: PHI (r7v3 java.io.FileInputStream) = (r7v2 java.io.FileInputStream), (r7v7 java.io.FileInputStream) binds: [B:23:0x003f, B:11:0x0027] A[DONT_GENERATE, DONT_INLINE], SYNTHETIC] */
    public Bitmap decodeBitmap(String str) throws Throwable {
        FileInputStream fileInputStream;
        long jCurrentTimeMillis = System.currentTimeMillis();
        FileInputStream fileInputStream2 = null;
        bitmapDecodeStream = null;
        bitmapDecodeStream = null;
        Bitmap bitmapDecodeStream = null;
        try {
            MyLog.v(TAG, "decodeBitmap, use old.");
            File file = new File(str);
            if (file.exists()) {
                fileInputStream = new FileInputStream(file);
                try {
                    bitmapDecodeStream = BitmapFactory.decodeStream(fileInputStream);
                } catch (Throwable th) {
                    th = th;
                    fileInputStream2 = fileInputStream;
                    if (fileInputStream2 != null) {
                        try {
                            fileInputStream2.close();
                        } catch (IOException unused) {
                            MyLog.e(TAG, "decodeBitmap, file close faild.");
                        }
                    }
                    throw th;
                }
            } else {
                fileInputStream = null;
            }
            if (fileInputStream != null) {
                fileInputStream.close();
            }
        } catch (Throwable th2) {
            th = th2;
        }
        MyLog.v(TAG, "decodeBitmap time=" + (System.currentTimeMillis() - jCurrentTimeMillis));
        return bitmapDecodeStream;
    }

    public static synchronized MusicPlayer getMusicPlayer(Context context) {
        return getMusicPlayer(context, false);
    }

    public static synchronized MusicPlayer getMusicPlayer(Context context, boolean z) {
        isLockScreenApk = z;
        if (mMusicPlayer == null || mContext != context) {
            mMusicPlayer = new MusicPlayer(context);
        }
        return mMusicPlayer;
    }

    private MusicPlayer(Context context) {
        mContext = context;
        this.mHandler = new MyHandler(Looper.getMainLooper());
        begin();
        registerReceiver();
    }

    public void setIMusicStateChangeListener(IMusicStateChangeListener iMusicStateChangeListener) {
        this.mIMusicStateChangeListener = iMusicStateChangeListener;
    }

    public void setIMusicBindResultListener(IMusicBindResultListener iMusicBindResultListener) {
        this.mIMusicBindResultListener = iMusicBindResultListener;
    }

    public void setIMusicThumbLyricUpdatedListener(IMusicThumbLyricUpdatedListener iMusicThumbLyricUpdatedListener) {
        this.mIMusicThumbLyricUpdatedListener = iMusicThumbLyricUpdatedListener;
    }

    public void setIMusicMutilsThumbLyricUpdatedListener(IMusicMutilsThumbLyricUpdatedListener iMusicMutilsThumbLyricUpdatedListener) {
        this.mIMusicMutilsThumbLyricUpdatedListener = iMusicMutilsThumbLyricUpdatedListener;
    }

    private void registerReceiver() {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("com.oppo.music.service.meta_changed");
        intentFilter.addAction("com.oppo.music.service.queue_changed");
        intentFilter.addAction("com.oppo.music.service.playstate_changed");
        intentFilter.addAction(ACTION_SHUTDOWN);
        intentFilter.addAction("com.oppo.music.service.playback_complete");
        intentFilter.addAction("com.oppo.music.thumb.update");
        intentFilter.addAction("com.oppo.music.lyric.update");
        mContext.registerReceiver(this.mBroadcastReceiver, intentFilter);
    }

    private void unRegRecv() {
        mContext.unregisterReceiver(this.mBroadcastReceiver);
    }

    public void onResume() {
        registerReceiver();
    }

    public void onPause() {
        unRegRecv();
    }

    public void end() {
        try {
            PlayServiceUtils.unbindService(mContext);
        } catch (Exception e) {
            MyLog.e(TAG, "end unbindService error:" + e);
        }
    }

    public boolean play() {
        if (isNeedToBind()) {
            begin();
        }
        if (!isBindSucceed()) {
            return false;
        }
        PlayServiceUtils.play();
        return true;
    }

    public boolean pause() {
        if (isNeedToBind()) {
            begin();
        }
        if (!isBindSucceed()) {
            return false;
        }
        PlayServiceUtils.pause();
        return true;
    }

    public boolean next() {
        MyLog.d(TAG, "next, start!");
        if (isNeedToBind()) {
            begin();
        }
        if (!isBindSucceed()) {
            return false;
        }
        PlayServiceUtils.next();
        MyLog.d(TAG, "next, end!");
        return true;
    }

    public boolean prev() {
        MyLog.d(TAG, "prev, start!");
        if (isNeedToBind()) {
            begin();
        }
        if (!isBindSucceed()) {
            return false;
        }
        if (PlayServiceUtils.getCurrentPosition() < 5000) {
            PlayServiceUtils.previous();
        } else {
            PlayServiceUtils.seekTo(0);
            PlayServiceUtils.play();
        }
        MyLog.d(TAG, "prev, end!");
        return true;
    }

    public boolean stop() {
        if (isNeedToBind()) {
            begin();
        }
        if (!isBindSucceed()) {
            return false;
        }
        PlayServiceUtils.stop();
        return true;
    }

    public void seekTo(int i) {
        if (isNeedToBind()) {
            begin();
        }
        if (isBindSucceed()) {
            PlayServiceUtils.seekTo(i);
        }
    }

    public void setPlayMoodIndex(int i) {
        if (isNeedToBind()) {
            begin();
        }
        if (isBindSucceed()) {
            PlayServiceUtils.setPlayMoodIndex(i);
        }
    }

    public int getPlayMoodIndex() {
        if (isNeedToBind()) {
            begin();
        }
        if (isBindSucceed()) {
            return PlayServiceUtils.getPlayMoodIndex();
        }
        return -1;
    }

    public boolean isTrackOnline(Track track) {
        if (isNeedToBind()) {
            begin();
        }
        if (isBindSucceed()) {
            return PlayServiceUtils.isTrackOnline(track);
        }
        return false;
    }

    public int getLocalSongsNumber() {
        if (isNeedToBind()) {
            begin();
        }
        if (isBindSucceed()) {
            return PlayServiceUtils.getLocalSongsNumber();
        }
        return -1;
    }

    public List<Track> getLocalSongs(int i, int i2) {
        if (isNeedToBind()) {
            begin();
        }
        if (isBindSucceed()) {
            return PlayServiceUtils.getLocalSongs(i, i2);
        }
        return null;
    }

    public void playTrack(Track track) {
        if (isNeedToBind()) {
            begin();
        }
        if (isBindSucceed()) {
            PlayServiceUtils.playTrack(track);
        }
    }

    public long getBufferingPercent() {
        if (isNeedToBind()) {
            begin();
        }
        if (isBindSucceed()) {
            return PlayServiceUtils.getBufferingPercent();
        }
        return 0L;
    }

    public int getCueInnerPosition() {
        if (isNeedToBind()) {
            begin();
        }
        if (isBindSucceed()) {
            return PlayServiceUtils.getCueInnerPosition();
        }
        return 0;
    }

    public Track getCurrentCueTrack(Context context) {
        if (isNeedToBind()) {
            begin();
        }
        if (isBindSucceed()) {
            return PlayServiceUtils.getCurrentCueTrack(context);
        }
        return null;
    }

    public Track getCurTrack() {
        if (isNeedToBind()) {
            begin();
        }
        if (isBindSucceed()) {
            return PlayServiceUtils.getCurrentPlayTrack(mContext);
        }
        return null;
    }

    public Track getCurOrginTrack() {
        if (isNeedToBind()) {
            begin();
        }
        if (isBindSucceed()) {
            return PlayServiceUtils.getCurrentTrack(mContext);
        }
        return null;
    }

    public String getTrackName() {
        if (isNeedToBind()) {
            begin();
        }
        if (!isBindSucceed()) {
            return null;
        }
        MyLog.d(TAG, "getTrackName, start!");
        Track curTrack = getCurTrack();
        String trackName = curTrack != null ? curTrack.getTrackName() : null;
        MyLog.d(TAG, "getTrackName, end!");
        return trackName != null ? trackName : "";
    }

    public String getArtistName() {
        if (isNeedToBind()) {
            begin();
        }
        String artistName = null;
        if (!isBindSucceed()) {
            return null;
        }
        MyLog.d(TAG, "getArtistName, start!");
        Track curTrack = getCurTrack();
        if (curTrack != null && (artistName = curTrack.getArtistName()) != null && artistName.equals("<unknown>")) {
            artistName = PlayServiceUtils.getArtistUnknownString();
        }
        MyLog.d(TAG, "getArtistName, end!");
        return artistName != null ? artistName : "";
    }

    public String getAlbumName() {
        if (isNeedToBind()) {
            begin();
        }
        String albumName = null;
        if (!isBindSucceed()) {
            return null;
        }
        MyLog.d(TAG, "getAlbumName, start!");
        Track curTrack = getCurTrack();
        if (curTrack != null && (albumName = curTrack.getAlbumName()) != null && albumName.equals("<unknown>")) {
            albumName = PlayServiceUtils.getAlbumUnknownString();
        }
        MyLog.d(TAG, "getAlbumName, end! album=" + albumName);
        return albumName != null ? albumName : "";
    }

    public long getAudioId() {
        if (isNeedToBind()) {
            begin();
        }
        if (isBindSucceed()) {
            return PlayServiceUtils.getCurrentTrackID();
        }
        return 0L;
    }

    public int getQueuePosition() {
        if (isNeedToBind()) {
            begin();
        }
        if (isBindSucceed()) {
            return PlayServiceUtils.getPlaylistCurrentPosition();
        }
        return 0;
    }

    public long position() {
        if (isNeedToBind()) {
            begin();
        }
        if (isBindSucceed()) {
            return PlayServiceUtils.getCurrentPosition();
        }
        return 0L;
    }

    public long duration() {
        if (isNeedToBind()) {
            begin();
        }
        if (isBindSucceed()) {
            return PlayServiceUtils.getDuration();
        }
        return 0L;
    }

    public int getPlayMode() {
        if (isNeedToBind()) {
            begin();
        }
        if (isBindSucceed()) {
            return PlayServiceUtils.getPlayMode();
        }
        return 0;
    }

    public void setPlayMode(int i) {
        if (isNeedToBind()) {
            begin();
        }
        if (isBindSucceed()) {
            PlayServiceUtils.setPlayMode(i);
        }
    }

    public String getLyricPath() {
        if (isNeedToBind()) {
            begin();
        }
        if (isBindSucceed()) {
            return PlayServiceUtils.getLyricPath(PlayServiceUtils.getCurrentPlaylistItem());
        }
        return null;
    }

    public final String getPath() {
        Track curTrack;
        if (isNeedToBind()) {
            begin();
        }
        if (isBindSucceed() && (curTrack = getCurTrack()) != null) {
            return curTrack.getAbsolutePath();
        }
        return null;
    }

    public final int getQueueLength() {
        if (isNeedToBind()) {
            begin();
        }
        if (isBindSucceed()) {
            return PlayServiceUtils.getPlaylistLength();
        }
        return 0;
    }

    public boolean isPlaying() {
        if (isNeedToBind()) {
            begin();
        }
        if (isBindSucceed()) {
            return PlayServiceUtils.isPlaying();
        }
        return false;
    }

    public boolean isBufferingBlocked() {
        if (isNeedToBind()) {
            begin();
        }
        if (isBindSucceed()) {
            return PlayServiceUtils.isBufferingBlocked();
        }
        return false;
    }

    public boolean beginForLockScreen() {
        return BindService();
    }

    public boolean begin() {
        if (isLockScreenApk) {
            return false;
        }
        return BindService();
    }

    private boolean BindService() {
        MyLog.v(TAG, "BindService ");
        try {
            return PlayServiceUtils.bindToService(mContext, this.mConnection);
        } catch (Exception e) {
            MyLog.e(TAG, "BindService error:" + e);
            return false;
        }
    }

    public Playlist getPlaylist() {
        if (isNeedToBind()) {
            begin();
        }
        if (isBindSucceed()) {
            return PlayServiceUtils.getPlaylist();
        }
        return null;
    }

    public PlaylistItem getCurrentPlaylistItem() {
        if (isNeedToBind()) {
            begin();
        }
        if (isBindSucceed()) {
            return PlayServiceUtils.getCurrentPlaylistItem();
        }
        return null;
    }

    public PlaylistItem getPlaylistItem(int i) {
        if (isNeedToBind()) {
            begin();
        }
        if (isBindSucceed()) {
            return PlayServiceUtils.getPlaylistItem(i);
        }
        return null;
    }

    public void setPlaylistCurrentPosition(int i) {
        if (isNeedToBind()) {
            begin();
        }
        if (isBindSucceed()) {
            PlayServiceUtils.setPlaylistCurrentPosition(i);
        }
    }

    public void recycle() {
        if (this.mIMusicStateChangeListener != null) {
            this.mIMusicStateChangeListener = null;
        }
        if (this.mIMusicBindResultListener != null) {
            this.mIMusicBindResultListener = null;
        }
        if (this.mBroadcastReceiver != null) {
            unRegRecv();
            this.mBroadcastReceiver = null;
        }
        if (mContext != null) {
            mContext = null;
        }
    }

    public boolean updateThumb() {
        if (isNeedToBind()) {
            begin();
        }
        if (!isBindSucceed()) {
            return false;
        }
        PlaylistItem currentPlaylistItem = PlayServiceUtils.getCurrentPlaylistItem();
        if (currentPlaylistItem == null) {
            return true;
        }
        handleMusicThumbUpdated(PlayServiceUtils.getTrackThumbPath(currentPlaylistItem), currentPlaylistItem.isOnline());
        return true;
    }

    public boolean updateLyric() {
        if (isNeedToBind()) {
            begin();
        }
        if (!isBindSucceed()) {
            return false;
        }
        PlaylistItem currentPlaylistItem = PlayServiceUtils.getCurrentPlaylistItem();
        if (currentPlaylistItem == null) {
            return true;
        }
        handleMusicLyricUpdated(PlayServiceUtils.getLyricPath(currentPlaylistItem));
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isNeedToBind() {
        return this.mIBinder == null;
    }

    public boolean isBindSucceed() {
        return this.mIBinder != null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:31:0x0046 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r6v1 */
    public Bitmap getBitmapFromSdCache(String str) throws Throwable {
        DiskBasedCache.CountingInputStream countingInputStream;
        if (str == 0 || TextUtils.isEmpty(str)) {
            return null;
        }
        File file = new File(str);
        try {
            try {
                countingInputStream = new DiskBasedCache.CountingInputStream(new FileInputStream(file));
                try {
                    DiskBasedCache.CacheHeader.readHeader(countingInputStream);
                    Bitmap bitmapDoParse = doParse(DiskBasedCache.streamToBytes(countingInputStream, (int) (file.length() - ((long) countingInputStream.bytesRead))));
                    try {
                        countingInputStream.close();
                        return bitmapDoParse;
                    } catch (IOException unused) {
                        return null;
                    }
                } catch (IOException e) {
                    e = e;
                    e.printStackTrace();
                    if (countingInputStream != null) {
                        try {
                            countingInputStream.close();
                        } catch (IOException unused2) {
                        }
                    }
                    return null;
                }
            } catch (IOException e2) {
                e = e2;
                countingInputStream = null;
            } catch (Throwable th) {
                th = th;
                str = 0;
                if (str != 0) {
                    try {
                        str.close();
                    } catch (IOException unused3) {
                        return null;
                    }
                }
                throw th;
            }
        } catch (Throwable th2) {
            th = th2;
            if (str != 0) {
                str.close();
            }
            throw th;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Bitmap getBitmapFromAudioFile(String str) {
        return doParse(getCompressedAlbumArt(mContext, str));
    }

    private byte[] getCompressedAlbumArt(Context context, String str) {
        byte[] bArrExtractAlbumArt = null;
        try {
            ParcelFileDescriptor parcelFileDescriptorOpen = ParcelFileDescriptor.open(new File(str), 268435456);
            bArrExtractAlbumArt = new MediaScanner(context).extractAlbumArt(parcelFileDescriptorOpen.getFileDescriptor());
            parcelFileDescriptorOpen.close();
            return bArrExtractAlbumArt;
        } catch (Throwable th) {
            th.printStackTrace();
            return bArrExtractAlbumArt;
        }
    }

    private Bitmap doParse(byte[] bArr) {
        Bitmap bitmapDecodeByteArray = null;
        if (bArr == null) {
            return null;
        }
        try {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inPreferredConfig = Bitmap.Config.RGB_565;
            bitmapDecodeByteArray = BitmapFactory.decodeByteArray(bArr, 0, bArr.length, options);
            MyLog.d(TAG, "doParse, bitmap=" + bitmapDecodeByteArray);
            return bitmapDecodeByteArray;
        } catch (Throwable unused) {
            return bitmapDecodeByteArray;
        }
    }

    public List<Track> searchSongsSync(Bundle bundle) {
        if (isNeedToBind()) {
            begin();
        }
        if (isBindSucceed()) {
            return PlayServiceUtils.searchSongsSync(bundle);
        }
        return null;
    }

    public void searchSongsAsync(Bundle bundle) {
        if (isNeedToBind()) {
            begin();
        }
        if (isBindSucceed()) {
            PlayServiceUtils.searchSongsAsync(bundle);
        }
    }

    public void registerListener(ISearchCallBack iSearchCallBack) {
        if (isNeedToBind()) {
            begin();
        }
        if (isBindSucceed()) {
            PlayServiceUtils.registerListener(iSearchCallBack);
        }
    }

    public void unRegisterListener(ISearchCallBack iSearchCallBack) {
        if (isNeedToBind()) {
            begin();
        }
        if (isBindSucceed()) {
            PlayServiceUtils.unRegisterListener(iSearchCallBack);
        }
    }
}
