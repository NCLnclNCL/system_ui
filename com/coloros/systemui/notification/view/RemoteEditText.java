package com.coloros.systemui.notification.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputMethodManager;
import androidx.appcompat.widget.AppCompatEditText;

/* JADX INFO: loaded from: classes2.dex */
public class RemoteEditText extends AppCompatEditText {
    final InputMethodManager mInputMethodManager;

    public RemoteEditText(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mInputMethodManager = (InputMethodManager) context.getSystemService(InputMethodManager.class);
        requestFocus();
    }

    @Override // androidx.appcompat.widget.AppCompatEditText, android.widget.TextView, android.view.View
    public InputConnection onCreateInputConnection(EditorInfo editorInfo) {
        InputConnection inputConnectionOnCreateInputConnection = super.onCreateInputConnection(editorInfo);
        if (inputConnectionOnCreateInputConnection != null && this.mInputMethodManager != null) {
            post(new Runnable() { // from class: com.coloros.systemui.notification.view.RemoteEditText.1
                @Override // java.lang.Runnable
                public void run() {
                    RemoteEditText.this.mInputMethodManager.viewClicked(RemoteEditText.this);
                    RemoteEditText.this.mInputMethodManager.showSoftInput(RemoteEditText.this, 0);
                }
            });
        }
        return inputConnectionOnCreateInputConnection;
    }

    public void setInnerFocusable(boolean z) {
        setFocusableInTouchMode(z);
        setFocusable(z);
        setCursorVisible(z);
        if (z) {
            requestFocus();
        }
    }

    public void showSoftInputFromWindow() {
        setInnerFocusable(true);
        if (this.mInputMethodManager != null) {
            post(new Runnable() { // from class: com.coloros.systemui.notification.view.RemoteEditText.2
                @Override // java.lang.Runnable
                public void run() {
                    RemoteEditText.this.mInputMethodManager.viewClicked(RemoteEditText.this);
                    RemoteEditText.this.mInputMethodManager.showSoftInput(RemoteEditText.this, 0);
                }
            });
        }
    }
}
