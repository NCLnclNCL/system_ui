package com.android.systemui.glwallpaper;

import android.content.Context;
import android.content.res.Resources;
import android.opengl.GLES20;
import android.util.Log;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/* JADX INFO: loaded from: classes2.dex */
class ImageGLProgram {
    private static final String TAG = "ImageGLProgram";
    private Context mContext;
    private int mProgramHandle;

    ImageGLProgram(Context context) {
        this.mContext = context.getApplicationContext();
    }

    private int loadShaderProgram(int i, int i2) {
        return getProgramHandle(getShaderHandle(35633, getShaderResource(i)), getShaderHandle(35632, getShaderResource(i2)));
    }

    /* JADX WARN: Code duplicated, block: B:21:0x0043 A[Catch: NotFoundException | IOException -> 0x0047, NotFoundException | IOException -> 0x0047, TryCatch #2 {NotFoundException | IOException -> 0x0047, blocks: (B:3:0x000c, B:8:0x002b, B:8:0x002b, B:17:0x003a, B:17:0x003a, B:22:0x0046, B:22:0x0046, B:21:0x0043, B:21:0x0043, B:20:0x003f, B:20:0x003f), top: B:33:0x000c }] */
    /* JADX WARN: Code duplicated, block: B:31:0x003a A[EXC_TOP_SPLITTER, SYNTHETIC] */
    private String getShaderResource(int i) {
        Throwable th;
        Throwable th2;
        Resources resources = this.mContext.getResources();
        StringBuilder sb = new StringBuilder();
        try {
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(resources.openRawResource(i), StandardCharsets.UTF_8));
            while (true) {
                try {
                    String line = bufferedReader.readLine();
                    if (line == null) {
                        break;
                    }
                    sb.append(line);
                    sb.append("\n");
                } catch (Throwable th3) {
                    try {
                        throw th3;
                    } catch (Throwable th4) {
                        th = th3;
                        th2 = th4;
                        if (th == null) {
                            bufferedReader.close();
                            throw th2;
                        }
                        bufferedReader.close();
                        throw th2;
                    }
                }
            }
            bufferedReader.close();
        } catch (Resources.NotFoundException | IOException e) {
            Log.d(TAG, "Can not read the shader source", e);
            sb = null;
        }
        return sb == null ? "" : sb.toString();
    }

    private int getShaderHandle(int i, String str) {
        int iGlCreateShader = GLES20.glCreateShader(i);
        if (iGlCreateShader == 0) {
            Log.d(TAG, "Create shader failed, type=" + i);
            return 0;
        }
        GLES20.glShaderSource(iGlCreateShader, str);
        GLES20.glCompileShader(iGlCreateShader);
        return iGlCreateShader;
    }

    private int getProgramHandle(int i, int i2) {
        int iGlCreateProgram = GLES20.glCreateProgram();
        if (iGlCreateProgram == 0) {
            Log.d(TAG, "Can not create OpenGL ES program");
            return 0;
        }
        GLES20.glAttachShader(iGlCreateProgram, i);
        GLES20.glAttachShader(iGlCreateProgram, i2);
        GLES20.glLinkProgram(iGlCreateProgram);
        return iGlCreateProgram;
    }

    boolean useGLProgram(int i, int i2) {
        this.mProgramHandle = loadShaderProgram(i, i2);
        GLES20.glUseProgram(this.mProgramHandle);
        return true;
    }

    int getAttributeHandle(String str) {
        return GLES20.glGetAttribLocation(this.mProgramHandle, str);
    }

    int getUniformHandle(String str) {
        return GLES20.glGetUniformLocation(this.mProgramHandle, str);
    }
}
