package com.android.systemui.glwallpaper;

import android.graphics.Bitmap;
import android.graphics.Rect;
import android.opengl.GLES20;
import android.opengl.GLUtils;
import android.util.Log;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

/* JADX INFO: loaded from: classes2.dex */
class ImageGLWallpaper {
    static final String A_POSITION = "aPosition";
    static final String A_TEXTURE_COORDINATES = "aTextureCoordinates";
    private static final int BYTES_PER_FLOAT = 4;
    private static final int HANDLE_UNDEFINED = -1;
    private static final int POSITION_COMPONENT_COUNT = 2;
    private static final String TAG = "ImageGLWallpaper";
    private static final int TEXTURE_COMPONENT_COUNT = 2;
    static final String U_AOD2OPACITY = "uAod2Opacity";
    static final String U_PER85 = "uPer85";
    static final String U_REVEAL = "uReveal";
    static final String U_TEXTURE = "uTexture";
    private int mAttrPosition;
    private int mAttrTextureCoordinates;
    private float[] mCurrentTexCoordinate;
    private final ImageGLProgram mProgram;
    private final FloatBuffer mTextureBuffer;
    private int mTextureId;
    private int mUniAod2Opacity;
    private int mUniPer85;
    private int mUniReveal;
    private int mUniTexture;
    private final FloatBuffer mVertexBuffer = ByteBuffer.allocateDirect(VERTICES.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
    private static final float[] VERTICES = {-1.0f, -1.0f, 1.0f, -1.0f, 1.0f, 1.0f, 1.0f, 1.0f, -1.0f, 1.0f, -1.0f, -1.0f};
    private static final float[] TEXTURES = {0.0f, 1.0f, 1.0f, 1.0f, 1.0f, 0.0f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f};

    ImageGLWallpaper(ImageGLProgram imageGLProgram) {
        this.mProgram = imageGLProgram;
        this.mVertexBuffer.put(VERTICES);
        this.mVertexBuffer.position(0);
        this.mTextureBuffer = ByteBuffer.allocateDirect(TEXTURES.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        this.mTextureBuffer.put(TEXTURES);
        this.mTextureBuffer.position(0);
    }

    void setup(Bitmap bitmap) {
        setupAttributes();
        setupUniforms();
        setupTexture(bitmap);
    }

    private void setupAttributes() {
        this.mAttrPosition = this.mProgram.getAttributeHandle(A_POSITION);
        this.mVertexBuffer.position(0);
        GLES20.glVertexAttribPointer(this.mAttrPosition, 2, 5126, false, 0, (Buffer) this.mVertexBuffer);
        GLES20.glEnableVertexAttribArray(this.mAttrPosition);
        this.mAttrTextureCoordinates = this.mProgram.getAttributeHandle(A_TEXTURE_COORDINATES);
        this.mTextureBuffer.position(0);
        GLES20.glVertexAttribPointer(this.mAttrTextureCoordinates, 2, 5126, false, 0, (Buffer) this.mTextureBuffer);
        GLES20.glEnableVertexAttribArray(this.mAttrTextureCoordinates);
    }

    private void setupUniforms() {
        this.mUniAod2Opacity = this.mProgram.getUniformHandle(U_AOD2OPACITY);
        this.mUniPer85 = this.mProgram.getUniformHandle(U_PER85);
        this.mUniReveal = this.mProgram.getUniformHandle(U_REVEAL);
        this.mUniTexture = this.mProgram.getUniformHandle(U_TEXTURE);
    }

    int getHandle(String str) {
        byte b;
        switch (str) {
            case "uTexture":
                b = 5;
                break;
            case "uAod2Opacity":
                b = 2;
                break;
            case "uReveal":
                b = 4;
                break;
            case "uPer85":
                b = 3;
                break;
            case "aTextureCoordinates":
                b = 1;
                break;
            case "aPosition":
                b = 0;
                break;
            default:
                b = -1;
                break;
        }
        if (b == 0) {
            return this.mAttrPosition;
        }
        if (b == 1) {
            return this.mAttrTextureCoordinates;
        }
        if (b == 2) {
            return this.mUniAod2Opacity;
        }
        if (b == 3) {
            return this.mUniPer85;
        }
        if (b == 4) {
            return this.mUniReveal;
        }
        if (b != 5) {
            return -1;
        }
        return this.mUniTexture;
    }

    void draw() {
        GLES20.glDrawArrays(4, 0, VERTICES.length / 2);
    }

    private void setupTexture(Bitmap bitmap) {
        int[] iArr = new int[1];
        if (bitmap == null || bitmap.isRecycled()) {
            Log.w(TAG, "setupTexture: invalid bitmap");
            return;
        }
        GLES20.glGenTextures(1, iArr, 0);
        if (iArr[0] == 0) {
            Log.w(TAG, "setupTexture: glGenTextures() failed");
            return;
        }
        try {
            GLES20.glBindTexture(3553, iArr[0]);
            GLUtils.texImage2D(3553, 0, bitmap, 0);
            GLES20.glTexParameteri(3553, 10241, 9729);
            GLES20.glTexParameteri(3553, 10240, 9729);
            this.mTextureId = iArr[0];
        } catch (IllegalArgumentException e) {
            Log.w(TAG, "Failed uploading texture: " + e.getLocalizedMessage());
        }
    }

    void useTexture() {
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, this.mTextureId);
        GLES20.glUniform1i(this.mUniTexture, 0);
    }

    void adjustTextureCoordinates(Rect rect, Rect rect2, float f, float f2) {
        this.mCurrentTexCoordinate = (float[]) TEXTURES.clone();
        if (rect == null || rect2 == null) {
            this.mTextureBuffer.put(this.mCurrentTexCoordinate);
            this.mTextureBuffer.position(0);
            return;
        }
        int iWidth = rect.width();
        int iHeight = rect.height();
        int iWidth2 = rect2.width();
        int iHeight2 = rect2.height();
        if (iWidth > iWidth2) {
            float f3 = iWidth;
            float fRound = Math.round((iWidth - iWidth2) * f) / f3;
            float f4 = iWidth2 / f3;
            if (iHeight < iHeight2) {
                f4 *= iHeight / iHeight2;
            }
            if (fRound + f4 > 1.0f) {
                fRound = 1.0f - f4;
            }
            int i = 0;
            while (true) {
                float[] fArr = this.mCurrentTexCoordinate;
                if (i >= fArr.length) {
                    break;
                }
                if (i == 2 || i == 4 || i == 6) {
                    this.mCurrentTexCoordinate[i] = Math.min(1.0f, fRound + f4);
                } else {
                    fArr[i] = fRound;
                }
                i += 2;
            }
        }
        if (iHeight > iHeight2) {
            float fRound2 = Math.round((iHeight - iHeight2) * f2);
            float f5 = iHeight;
            float f6 = fRound2 / f5;
            float f7 = iHeight2 / f5;
            if (iWidth < iWidth2) {
                f7 *= iWidth / iWidth2;
            }
            if (f6 + f7 > 1.0f) {
                f6 = 1.0f - f7;
            }
            int i2 = 1;
            while (true) {
                float[] fArr2 = this.mCurrentTexCoordinate;
                if (i2 >= fArr2.length) {
                    break;
                }
                if (i2 == 1 || i2 == 3 || i2 == 11) {
                    this.mCurrentTexCoordinate[i2] = Math.min(1.0f, f6 + f7);
                } else {
                    fArr2[i2] = f6;
                }
                i2 += 2;
            }
        }
        this.mTextureBuffer.put(this.mCurrentTexCoordinate);
        this.mTextureBuffer.position(0);
    }

    public void dump(String str, FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        StringBuilder sb = new StringBuilder();
        sb.append('{');
        if (this.mCurrentTexCoordinate != null) {
            int i = 0;
            while (true) {
                float[] fArr = this.mCurrentTexCoordinate;
                if (i >= fArr.length) {
                    break;
                }
                sb.append(fArr[i]);
                sb.append(',');
                if (i == this.mCurrentTexCoordinate.length - 1) {
                    sb.deleteCharAt(sb.length() - 1);
                }
                i++;
            }
        }
        sb.append('}');
        printWriter.print(str);
        printWriter.print("mTexCoordinates=");
        printWriter.println(sb.toString());
    }
}
