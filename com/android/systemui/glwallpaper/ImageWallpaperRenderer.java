package com.android.systemui.glwallpaper;

import android.app.WallpaperManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.opengl.GLES20;
import android.util.Log;
import android.util.MathUtils;
import android.util.Size;
import android.view.DisplayInfo;
import android.view.WindowManager;
import com.android.systemui.R;
import java.io.FileDescriptor;
import java.io.PrintWriter;

/* JADX INFO: loaded from: classes2.dex */
public class ImageWallpaperRenderer implements GLWallpaperRenderer, ImageRevealHelper.RevealStateListener {
    private static final float SCALE_VIEWPORT_MAX = 1.1f;
    private static final float SCALE_VIEWPORT_MIN = 1.0f;
    private static final String TAG = "ImageWallpaperRenderer";
    public static Rect mScissor;
    private Bitmap mBitmap;
    private final ImageProcessHelper mImageProcessHelper;
    private final ImageRevealHelper mImageRevealHelper;
    private final ImageGLProgram mProgram;
    private GLWallpaperRenderer.SurfaceProxy mProxy;
    private boolean mScissorMode;
    private final Rect mSurfaceSize = new Rect();
    private final Rect mViewport = new Rect();
    private final ImageGLWallpaper mWallpaper;
    private final WallpaperManager mWallpaperManager;
    private float mXOffset;
    private float mYOffset;

    public ImageWallpaperRenderer(Context context, GLWallpaperRenderer.SurfaceProxy surfaceProxy) {
        this.mWallpaperManager = (WallpaperManager) context.getSystemService(WallpaperManager.class);
        if (this.mWallpaperManager == null) {
            Log.w(TAG, "WallpaperManager not available");
        }
        DisplayInfo displayInfo = new DisplayInfo();
        ((WindowManager) context.getSystemService(WindowManager.class)).getDefaultDisplay().getDisplayInfo(displayInfo);
        if (context.getResources().getConfiguration().orientation == 1) {
            mScissor = new Rect(0, 0, displayInfo.logicalWidth, displayInfo.logicalHeight);
        } else {
            mScissor = new Rect(0, 0, displayInfo.logicalHeight, displayInfo.logicalWidth);
        }
        this.mProxy = surfaceProxy;
        this.mProgram = new ImageGLProgram(context);
        this.mWallpaper = new ImageGLWallpaper(this.mProgram);
        this.mImageProcessHelper = new ImageProcessHelper();
        this.mImageRevealHelper = new ImageRevealHelper(this);
        if (loadBitmap()) {
            this.mImageProcessHelper.start(this.mBitmap);
        }
    }

    @Override // com.android.systemui.glwallpaper.GLWallpaperRenderer
    public void onSurfaceCreated() {
        GLES20.glClearColor(0.0f, 0.0f, 0.0f, 1.0f);
        this.mProgram.useGLProgram(R.raw.image_wallpaper_vertex_shader, R.raw.image_wallpaper_fragment_shader);
        if (!loadBitmap()) {
            Log.w(TAG, "reload bitmap failed!");
        }
        this.mWallpaper.setup(this.mBitmap);
        this.mBitmap = null;
    }

    private boolean loadBitmap() {
        WallpaperManager wallpaperManager = this.mWallpaperManager;
        if (wallpaperManager != null && this.mBitmap == null) {
            this.mBitmap = wallpaperManager.getBitmap();
            this.mWallpaperManager.forgetLoadedWallpaper();
            Bitmap bitmap = this.mBitmap;
            if (bitmap != null) {
                this.mSurfaceSize.set(0, 0, bitmap.getWidth(), this.mBitmap.getHeight());
            }
        }
        return this.mBitmap != null;
    }

    @Override // com.android.systemui.glwallpaper.GLWallpaperRenderer
    public void onSurfaceChanged(int i, int i2) {
        GLES20.glViewport(0, 0, i, i2);
    }

    @Override // com.android.systemui.glwallpaper.GLWallpaperRenderer
    public void onDrawFrame() {
        float threshold = this.mImageProcessHelper.getThreshold();
        float reveal = this.mImageRevealHelper.getReveal();
        GLES20.glUniform1f(this.mWallpaper.getHandle("uAod2Opacity"), 1.0f);
        GLES20.glUniform1f(this.mWallpaper.getHandle("uPer85"), threshold);
        GLES20.glUniform1f(this.mWallpaper.getHandle("uReveal"), reveal);
        GLES20.glClear(16384);
        if (this.mScissorMode) {
            scaleViewport(reveal);
        } else {
            GLES20.glViewport(0, 0, this.mSurfaceSize.width(), this.mSurfaceSize.height());
        }
        this.mWallpaper.useTexture();
        this.mWallpaper.draw();
    }

    @Override // com.android.systemui.glwallpaper.GLWallpaperRenderer
    public void updateAmbientMode(boolean z, long j) {
        this.mImageRevealHelper.updateAwake(!z, j);
    }

    @Override // com.android.systemui.glwallpaper.GLWallpaperRenderer
    public void updateOffsets(float f, float f2) {
        this.mXOffset = f;
        this.mYOffset = f2;
        int iWidth = (int) ((this.mSurfaceSize.width() - mScissor.width()) * f);
        int iWidth2 = mScissor.width() + iWidth;
        Rect rect = mScissor;
        rect.set(iWidth, rect.top, iWidth2, mScissor.bottom);
    }

    @Override // com.android.systemui.glwallpaper.GLWallpaperRenderer
    public Size reportSurfaceSize() {
        return new Size(this.mSurfaceSize.width(), this.mSurfaceSize.height());
    }

    @Override // com.android.systemui.glwallpaper.GLWallpaperRenderer
    public void finish() {
        this.mProxy = null;
    }

    private void scaleViewport(float f) {
        int i = mScissor.left;
        int i2 = mScissor.top;
        int iWidth = mScissor.width();
        int iHeight = mScissor.height();
        float fLerp = MathUtils.lerp(1.0f, SCALE_VIEWPORT_MAX, f);
        float f2 = (1.0f - fLerp) / 2.0f;
        float f3 = iWidth;
        float f4 = iHeight;
        this.mViewport.set((int) (i + (f3 * f2)), (int) (i2 + (f2 * f4)), (int) (f3 * fLerp), (int) (f4 * fLerp));
        GLES20.glViewport(this.mViewport.left, this.mViewport.top, this.mViewport.right, this.mViewport.bottom);
    }

    @Override // com.android.systemui.glwallpaper.ImageRevealHelper.RevealStateListener
    public void onRevealStateChanged() {
        this.mProxy.requestRender();
    }

    @Override // com.android.systemui.glwallpaper.ImageRevealHelper.RevealStateListener
    public void onRevealStart(boolean z) {
        if (z) {
            this.mScissorMode = true;
            this.mWallpaper.adjustTextureCoordinates(this.mSurfaceSize, mScissor, this.mXOffset, this.mYOffset);
        }
        this.mProxy.preRender();
    }

    @Override // com.android.systemui.glwallpaper.ImageRevealHelper.RevealStateListener
    public void onRevealEnd() {
        if (this.mScissorMode) {
            this.mScissorMode = false;
            this.mWallpaper.adjustTextureCoordinates(null, null, 0.0f, 0.0f);
            this.mProxy.requestRender();
        }
        this.mProxy.postRender();
    }

    @Override // com.android.systemui.glwallpaper.GLWallpaperRenderer
    public void dump(String str, FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        printWriter.print(str);
        printWriter.print("mProxy=");
        printWriter.print(this.mProxy);
        printWriter.print(str);
        printWriter.print("mSurfaceSize=");
        printWriter.print(this.mSurfaceSize);
        printWriter.print(str);
        printWriter.print("mScissor=");
        printWriter.print(mScissor);
        printWriter.print(str);
        printWriter.print("mViewport=");
        printWriter.print(this.mViewport);
        printWriter.print(str);
        printWriter.print("mScissorMode=");
        printWriter.print(this.mScissorMode);
        printWriter.print(str);
        printWriter.print("mXOffset=");
        printWriter.print(this.mXOffset);
        printWriter.print(str);
        printWriter.print("mYOffset=");
        printWriter.print(this.mYOffset);
        printWriter.print(str);
        printWriter.print("threshold=");
        printWriter.print(this.mImageProcessHelper.getThreshold());
        this.mWallpaper.dump(str, fileDescriptor, printWriter, strArr);
    }
}
