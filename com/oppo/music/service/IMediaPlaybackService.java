package com.oppo.music.service;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import com.oppo.music.media.Playlist;
import com.oppo.music.media.PlaylistItem;
import com.oppo.music.media.Track;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public interface IMediaPlaybackService extends IInterface {
    int addTracks(PlaylistItem[] playlistItemArr, int i) throws RemoteException;

    void bindDlnaPlayerService() throws RemoteException;

    String getAlbumUnknownString() throws RemoteException;

    String getArtistUnknownString() throws RemoteException;

    int getBufferingPercent() throws RemoteException;

    int getCueInnerPosition() throws RemoteException;

    Track getCurrentCueTrack() throws RemoteException;

    PlaylistItem getCurrentPlaylistItem() throws RemoteException;

    long getCurrentPosition() throws RemoteException;

    Track getCurrentTrack() throws RemoteException;

    int getDlnaDeviceID() throws RemoteException;

    List<String> getDlnaDeviceList() throws RemoteException;

    long getDuration() throws RemoteException;

    String getLyricPath(PlaylistItem playlistItem) throws RemoteException;

    int getMediaMountedCount() throws RemoteException;

    int getPlayMode() throws RemoteException;

    Playlist getPlaylist() throws RemoteException;

    int getPlaylistCurrentPosition() throws RemoteException;

    PlaylistItem getPlaylistItem(int i) throws RemoteException;

    int getPlaylistLength() throws RemoteException;

    IPrivateMusicInterface getPrivateMusicInterface() throws RemoteException;

    Track getTrack(PlaylistItem playlistItem) throws RemoteException;

    String getTrackThumbPath(PlaylistItem playlistItem) throws RemoteException;

    boolean isBufferingBlocked() throws RemoteException;

    boolean isDlnaAutoMode() throws RemoteException;

    boolean isDlnaMode() throws RemoteException;

    boolean isDlnaOperator() throws RemoteException;

    boolean isPlaying() throws RemoteException;

    void next() throws RemoteException;

    void openPlaylist(Playlist playlist, int i) throws RemoteException;

    void openPlaylistItem(PlaylistItem playlistItem) throws RemoteException;

    void pause() throws RemoteException;

    void play() throws RemoteException;

    void playOnDlnaAutoMode() throws RemoteException;

    void playOnDlnaMode(int i) throws RemoteException;

    void playOnNormalMode() throws RemoteException;

    void previous() throws RemoteException;

    int removeTracks(long[] jArr) throws RemoteException;

    void seekTo(int i) throws RemoteException;

    void setCueInnerPosition(int i) throws RemoteException;

    void setDlnaPlayerVolume(int i) throws RemoteException;

    void setPlayMode(int i) throws RemoteException;

    void setPlayerAutoSave() throws RemoteException;

    void setPlayerVolume(float f) throws RemoteException;

    void setPlaylistCurrentPosition(int i) throws RemoteException;

    void shakeSwitch(boolean z) throws RemoteException;

    void stop() throws RemoteException;

    public static abstract class Stub extends Binder implements IMediaPlaybackService {
        private static final String DESCRIPTOR = "com.oppo.music.service.IMediaPlaybackService";
        static final int TRANSACTION_addTracks = 13;
        static final int TRANSACTION_bindDlnaPlayerService = 45;
        static final int TRANSACTION_getAlbumUnknownString = 34;
        static final int TRANSACTION_getArtistUnknownString = 33;
        static final int TRANSACTION_getBufferingPercent = 28;
        static final int TRANSACTION_getCueInnerPosition = 14;
        static final int TRANSACTION_getCurrentCueTrack = 10;
        static final int TRANSACTION_getCurrentPlaylistItem = 8;
        static final int TRANSACTION_getCurrentPosition = 24;
        static final int TRANSACTION_getCurrentTrack = 9;
        static final int TRANSACTION_getDlnaDeviceID = 39;
        static final int TRANSACTION_getDlnaDeviceList = 40;
        static final int TRANSACTION_getDuration = 23;
        static final int TRANSACTION_getLyricPath = 32;
        static final int TRANSACTION_getMediaMountedCount = 30;
        static final int TRANSACTION_getPlayMode = 26;
        static final int TRANSACTION_getPlaylist = 6;
        static final int TRANSACTION_getPlaylistCurrentPosition = 4;
        static final int TRANSACTION_getPlaylistItem = 7;
        static final int TRANSACTION_getPlaylistLength = 5;
        static final int TRANSACTION_getPrivateMusicInterface = 47;
        static final int TRANSACTION_getTrack = 11;
        static final int TRANSACTION_getTrackThumbPath = 31;
        static final int TRANSACTION_isBufferingBlocked = 27;
        static final int TRANSACTION_isDlnaAutoMode = 38;
        static final int TRANSACTION_isDlnaMode = 37;
        static final int TRANSACTION_isDlnaOperator = 46;
        static final int TRANSACTION_isPlaying = 16;
        static final int TRANSACTION_next = 21;
        static final int TRANSACTION_openPlaylist = 2;
        static final int TRANSACTION_openPlaylistItem = 1;
        static final int TRANSACTION_pause = 18;
        static final int TRANSACTION_play = 19;
        static final int TRANSACTION_playOnDlnaAutoMode = 41;
        static final int TRANSACTION_playOnDlnaMode = 42;
        static final int TRANSACTION_playOnNormalMode = 43;
        static final int TRANSACTION_previous = 20;
        static final int TRANSACTION_removeTracks = 12;
        static final int TRANSACTION_seekTo = 22;
        static final int TRANSACTION_setCueInnerPosition = 15;
        static final int TRANSACTION_setDlnaPlayerVolume = 44;
        static final int TRANSACTION_setPlayMode = 25;
        static final int TRANSACTION_setPlayerAutoSave = 35;
        static final int TRANSACTION_setPlayerVolume = 36;
        static final int TRANSACTION_setPlaylistCurrentPosition = 3;
        static final int TRANSACTION_shakeSwitch = 29;
        static final int TRANSACTION_stop = 17;

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public Stub() {
            attachInterface(this, DESCRIPTOR);
        }

        public static IMediaPlaybackService asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface(DESCRIPTOR);
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof IMediaPlaybackService)) {
                return (IMediaPlaybackService) iInterfaceQueryLocalInterface;
            }
            return new Proxy(iBinder);
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) throws RemoteException {
            if (i == 1598968902) {
                parcel2.writeString(DESCRIPTOR);
                return true;
            }
            switch (i) {
                case 1:
                    parcel.enforceInterface(DESCRIPTOR);
                    openPlaylistItem(parcel.readInt() != 0 ? PlaylistItem.CREATOR.createFromParcel(parcel) : null);
                    parcel2.writeNoException();
                    return true;
                case 2:
                    parcel.enforceInterface(DESCRIPTOR);
                    openPlaylist(parcel.readInt() != 0 ? Playlist.CREATOR.createFromParcel(parcel) : null, parcel.readInt());
                    parcel2.writeNoException();
                    return true;
                case 3:
                    parcel.enforceInterface(DESCRIPTOR);
                    setPlaylistCurrentPosition(parcel.readInt());
                    parcel2.writeNoException();
                    return true;
                case 4:
                    parcel.enforceInterface(DESCRIPTOR);
                    int playlistCurrentPosition = getPlaylistCurrentPosition();
                    parcel2.writeNoException();
                    parcel2.writeInt(playlistCurrentPosition);
                    return true;
                case 5:
                    parcel.enforceInterface(DESCRIPTOR);
                    int playlistLength = getPlaylistLength();
                    parcel2.writeNoException();
                    parcel2.writeInt(playlistLength);
                    return true;
                case 6:
                    parcel.enforceInterface(DESCRIPTOR);
                    Playlist playlist = getPlaylist();
                    parcel2.writeNoException();
                    if (playlist != null) {
                        parcel2.writeInt(1);
                        playlist.writeToParcel(parcel2, 1);
                    } else {
                        parcel2.writeInt(0);
                    }
                    return true;
                case 7:
                    parcel.enforceInterface(DESCRIPTOR);
                    PlaylistItem playlistItem = getPlaylistItem(parcel.readInt());
                    parcel2.writeNoException();
                    if (playlistItem != null) {
                        parcel2.writeInt(1);
                        playlistItem.writeToParcel(parcel2, 1);
                    } else {
                        parcel2.writeInt(0);
                    }
                    return true;
                case 8:
                    parcel.enforceInterface(DESCRIPTOR);
                    PlaylistItem currentPlaylistItem = getCurrentPlaylistItem();
                    parcel2.writeNoException();
                    if (currentPlaylistItem != null) {
                        parcel2.writeInt(1);
                        currentPlaylistItem.writeToParcel(parcel2, 1);
                    } else {
                        parcel2.writeInt(0);
                    }
                    return true;
                case 9:
                    parcel.enforceInterface(DESCRIPTOR);
                    Track currentTrack = getCurrentTrack();
                    parcel2.writeNoException();
                    if (currentTrack != null) {
                        parcel2.writeInt(1);
                        currentTrack.writeToParcel(parcel2, 1);
                    } else {
                        parcel2.writeInt(0);
                    }
                    return true;
                case 10:
                    parcel.enforceInterface(DESCRIPTOR);
                    Track currentCueTrack = getCurrentCueTrack();
                    parcel2.writeNoException();
                    if (currentCueTrack != null) {
                        parcel2.writeInt(1);
                        currentCueTrack.writeToParcel(parcel2, 1);
                    } else {
                        parcel2.writeInt(0);
                    }
                    return true;
                case 11:
                    parcel.enforceInterface(DESCRIPTOR);
                    Track track = getTrack(parcel.readInt() != 0 ? PlaylistItem.CREATOR.createFromParcel(parcel) : null);
                    parcel2.writeNoException();
                    if (track != null) {
                        parcel2.writeInt(1);
                        track.writeToParcel(parcel2, 1);
                    } else {
                        parcel2.writeInt(0);
                    }
                    return true;
                case 12:
                    parcel.enforceInterface(DESCRIPTOR);
                    int iRemoveTracks = removeTracks(parcel.createLongArray());
                    parcel2.writeNoException();
                    parcel2.writeInt(iRemoveTracks);
                    return true;
                case 13:
                    parcel.enforceInterface(DESCRIPTOR);
                    int iAddTracks = addTracks((PlaylistItem[]) parcel.createTypedArray(PlaylistItem.CREATOR), parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(iAddTracks);
                    return true;
                case 14:
                    parcel.enforceInterface(DESCRIPTOR);
                    int cueInnerPosition = getCueInnerPosition();
                    parcel2.writeNoException();
                    parcel2.writeInt(cueInnerPosition);
                    return true;
                case 15:
                    parcel.enforceInterface(DESCRIPTOR);
                    setCueInnerPosition(parcel.readInt());
                    parcel2.writeNoException();
                    return true;
                case 16:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean zIsPlaying = isPlaying();
                    parcel2.writeNoException();
                    parcel2.writeInt(zIsPlaying ? 1 : 0);
                    return true;
                case 17:
                    parcel.enforceInterface(DESCRIPTOR);
                    stop();
                    parcel2.writeNoException();
                    return true;
                case 18:
                    parcel.enforceInterface(DESCRIPTOR);
                    pause();
                    parcel2.writeNoException();
                    return true;
                case 19:
                    parcel.enforceInterface(DESCRIPTOR);
                    play();
                    parcel2.writeNoException();
                    return true;
                case 20:
                    parcel.enforceInterface(DESCRIPTOR);
                    previous();
                    parcel2.writeNoException();
                    return true;
                case 21:
                    parcel.enforceInterface(DESCRIPTOR);
                    next();
                    parcel2.writeNoException();
                    return true;
                case 22:
                    parcel.enforceInterface(DESCRIPTOR);
                    seekTo(parcel.readInt());
                    parcel2.writeNoException();
                    return true;
                case 23:
                    parcel.enforceInterface(DESCRIPTOR);
                    long duration = getDuration();
                    parcel2.writeNoException();
                    parcel2.writeLong(duration);
                    return true;
                case 24:
                    parcel.enforceInterface(DESCRIPTOR);
                    long currentPosition = getCurrentPosition();
                    parcel2.writeNoException();
                    parcel2.writeLong(currentPosition);
                    return true;
                case 25:
                    parcel.enforceInterface(DESCRIPTOR);
                    setPlayMode(parcel.readInt());
                    parcel2.writeNoException();
                    return true;
                case 26:
                    parcel.enforceInterface(DESCRIPTOR);
                    int playMode = getPlayMode();
                    parcel2.writeNoException();
                    parcel2.writeInt(playMode);
                    return true;
                case 27:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean zIsBufferingBlocked = isBufferingBlocked();
                    parcel2.writeNoException();
                    parcel2.writeInt(zIsBufferingBlocked ? 1 : 0);
                    return true;
                case 28:
                    parcel.enforceInterface(DESCRIPTOR);
                    int bufferingPercent = getBufferingPercent();
                    parcel2.writeNoException();
                    parcel2.writeInt(bufferingPercent);
                    return true;
                case 29:
                    parcel.enforceInterface(DESCRIPTOR);
                    shakeSwitch(parcel.readInt() != 0);
                    parcel2.writeNoException();
                    return true;
                case 30:
                    parcel.enforceInterface(DESCRIPTOR);
                    int mediaMountedCount = getMediaMountedCount();
                    parcel2.writeNoException();
                    parcel2.writeInt(mediaMountedCount);
                    return true;
                case 31:
                    parcel.enforceInterface(DESCRIPTOR);
                    String trackThumbPath = getTrackThumbPath(parcel.readInt() != 0 ? PlaylistItem.CREATOR.createFromParcel(parcel) : null);
                    parcel2.writeNoException();
                    parcel2.writeString(trackThumbPath);
                    return true;
                case 32:
                    parcel.enforceInterface(DESCRIPTOR);
                    String lyricPath = getLyricPath(parcel.readInt() != 0 ? PlaylistItem.CREATOR.createFromParcel(parcel) : null);
                    parcel2.writeNoException();
                    parcel2.writeString(lyricPath);
                    return true;
                case 33:
                    parcel.enforceInterface(DESCRIPTOR);
                    String artistUnknownString = getArtistUnknownString();
                    parcel2.writeNoException();
                    parcel2.writeString(artistUnknownString);
                    return true;
                case 34:
                    parcel.enforceInterface(DESCRIPTOR);
                    String albumUnknownString = getAlbumUnknownString();
                    parcel2.writeNoException();
                    parcel2.writeString(albumUnknownString);
                    return true;
                case 35:
                    parcel.enforceInterface(DESCRIPTOR);
                    setPlayerAutoSave();
                    parcel2.writeNoException();
                    return true;
                case 36:
                    parcel.enforceInterface(DESCRIPTOR);
                    setPlayerVolume(parcel.readFloat());
                    parcel2.writeNoException();
                    return true;
                case 37:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean zIsDlnaMode = isDlnaMode();
                    parcel2.writeNoException();
                    parcel2.writeInt(zIsDlnaMode ? 1 : 0);
                    return true;
                case 38:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean zIsDlnaAutoMode = isDlnaAutoMode();
                    parcel2.writeNoException();
                    parcel2.writeInt(zIsDlnaAutoMode ? 1 : 0);
                    return true;
                case 39:
                    parcel.enforceInterface(DESCRIPTOR);
                    int dlnaDeviceID = getDlnaDeviceID();
                    parcel2.writeNoException();
                    parcel2.writeInt(dlnaDeviceID);
                    return true;
                case 40:
                    parcel.enforceInterface(DESCRIPTOR);
                    List<String> dlnaDeviceList = getDlnaDeviceList();
                    parcel2.writeNoException();
                    parcel2.writeStringList(dlnaDeviceList);
                    return true;
                case 41:
                    parcel.enforceInterface(DESCRIPTOR);
                    playOnDlnaAutoMode();
                    parcel2.writeNoException();
                    return true;
                case 42:
                    parcel.enforceInterface(DESCRIPTOR);
                    playOnDlnaMode(parcel.readInt());
                    parcel2.writeNoException();
                    return true;
                case 43:
                    parcel.enforceInterface(DESCRIPTOR);
                    playOnNormalMode();
                    parcel2.writeNoException();
                    return true;
                case 44:
                    parcel.enforceInterface(DESCRIPTOR);
                    setDlnaPlayerVolume(parcel.readInt());
                    parcel2.writeNoException();
                    return true;
                case 45:
                    parcel.enforceInterface(DESCRIPTOR);
                    bindDlnaPlayerService();
                    parcel2.writeNoException();
                    return true;
                case 46:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean zIsDlnaOperator = isDlnaOperator();
                    parcel2.writeNoException();
                    parcel2.writeInt(zIsDlnaOperator ? 1 : 0);
                    return true;
                case 47:
                    parcel.enforceInterface(DESCRIPTOR);
                    IPrivateMusicInterface privateMusicInterface = getPrivateMusicInterface();
                    parcel2.writeNoException();
                    parcel2.writeStrongBinder(privateMusicInterface != null ? privateMusicInterface.asBinder() : null);
                    return true;
                default:
                    return super.onTransact(i, parcel, parcel2, i2);
            }
        }

        private static class Proxy implements IMediaPlaybackService {
            private IBinder mRemote;

            public String getInterfaceDescriptor() {
                return Stub.DESCRIPTOR;
            }

            Proxy(IBinder iBinder) {
                this.mRemote = iBinder;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public void openPlaylistItem(PlaylistItem playlistItem) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (playlistItem != null) {
                        parcelObtain.writeInt(1);
                        playlistItem.writeToParcel(parcelObtain, 0);
                    } else {
                        parcelObtain.writeInt(0);
                    }
                    this.mRemote.transact(1, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public void openPlaylist(Playlist playlist, int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (playlist != null) {
                        parcelObtain.writeInt(1);
                        playlist.writeToParcel(parcelObtain, 0);
                    } else {
                        parcelObtain.writeInt(0);
                    }
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(2, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public void setPlaylistCurrentPosition(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(3, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public int getPlaylistCurrentPosition() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(4, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public int getPlaylistLength() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(5, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public Playlist getPlaylist() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(6, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0 ? Playlist.CREATOR.createFromParcel(parcelObtain2) : null;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public PlaylistItem getPlaylistItem(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(7, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0 ? PlaylistItem.CREATOR.createFromParcel(parcelObtain2) : null;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public PlaylistItem getCurrentPlaylistItem() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(8, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0 ? PlaylistItem.CREATOR.createFromParcel(parcelObtain2) : null;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public Track getCurrentTrack() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(9, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0 ? Track.CREATOR.createFromParcel(parcelObtain2) : null;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public Track getCurrentCueTrack() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(10, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0 ? Track.CREATOR.createFromParcel(parcelObtain2) : null;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public Track getTrack(PlaylistItem playlistItem) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (playlistItem != null) {
                        parcelObtain.writeInt(1);
                        playlistItem.writeToParcel(parcelObtain, 0);
                    } else {
                        parcelObtain.writeInt(0);
                    }
                    this.mRemote.transact(11, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0 ? Track.CREATOR.createFromParcel(parcelObtain2) : null;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public int removeTracks(long[] jArr) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeLongArray(jArr);
                    this.mRemote.transact(12, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public int addTracks(PlaylistItem[] playlistItemArr, int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeTypedArray(playlistItemArr, 0);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(13, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public int getCueInnerPosition() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(14, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public void setCueInnerPosition(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(15, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public boolean isPlaying() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(16, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public void stop() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(17, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public void pause() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(18, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public void play() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(19, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public void previous() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(20, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public void next() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(21, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public void seekTo(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(22, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public long getDuration() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(23, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readLong();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public long getCurrentPosition() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(24, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readLong();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public void setPlayMode(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(25, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public int getPlayMode() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(26, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public boolean isBufferingBlocked() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(27, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public int getBufferingPercent() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(28, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public void shakeSwitch(boolean z) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(z ? 1 : 0);
                    this.mRemote.transact(29, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public int getMediaMountedCount() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(30, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public String getTrackThumbPath(PlaylistItem playlistItem) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (playlistItem != null) {
                        parcelObtain.writeInt(1);
                        playlistItem.writeToParcel(parcelObtain, 0);
                    } else {
                        parcelObtain.writeInt(0);
                    }
                    this.mRemote.transact(31, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readString();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public String getLyricPath(PlaylistItem playlistItem) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (playlistItem != null) {
                        parcelObtain.writeInt(1);
                        playlistItem.writeToParcel(parcelObtain, 0);
                    } else {
                        parcelObtain.writeInt(0);
                    }
                    this.mRemote.transact(32, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readString();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public String getArtistUnknownString() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(33, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readString();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public String getAlbumUnknownString() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(34, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readString();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public void setPlayerAutoSave() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(35, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public void setPlayerVolume(float f) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeFloat(f);
                    this.mRemote.transact(36, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public boolean isDlnaMode() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(37, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public boolean isDlnaAutoMode() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(38, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public int getDlnaDeviceID() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(39, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public List<String> getDlnaDeviceList() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(40, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.createStringArrayList();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public void playOnDlnaAutoMode() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(41, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public void playOnDlnaMode(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(42, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public void playOnNormalMode() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(43, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public void setDlnaPlayerVolume(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(44, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public void bindDlnaPlayerService() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(45, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public boolean isDlnaOperator() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(46, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.oppo.music.service.IMediaPlaybackService
            public IPrivateMusicInterface getPrivateMusicInterface() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(47, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return IPrivateMusicInterface.Stub.asInterface(parcelObtain2.readStrongBinder());
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }
        }
    }
}
