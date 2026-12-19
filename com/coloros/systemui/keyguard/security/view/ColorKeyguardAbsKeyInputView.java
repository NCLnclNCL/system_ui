package com.coloros.systemui.keyguard.security.view;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.text.method.TextKeyListener;
import android.util.AttributeSet;
import android.view.ActionMode;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.TextView;
import com.android.systemui.R;
import com.color.support.widget.ColorEditText;
import com.color.support.widget.ColorKeyboardView;
import com.color.support.widget.SecurityKeyboardView;
import com.color.support.widget.help.KeyboardHelper;
import com.coloros.systemui.aod.aodclock.constant.AodConstants;
import com.coloros.systemui.keyguard.util.KgdLogUtil;
import org.jetbrains.annotations.NotNull;

/* JADX INFO: loaded from: classes2.dex */
public abstract class ColorKeyguardAbsKeyInputView extends KeyguardAbsSecurityView implements SecurityKeyboardView.OnKeyboardCharListener, TextWatcher {
    private static final int MAX_LENGTH = 16;
    private static final String TAG = "KeyguardAbsKeyInputView";
    private String mBackLabel;
    protected CheckBox mCheckBox;
    protected ColorKeyboardView mColorKeyboardView;
    private String mDoneLabel;
    protected View mEditContainer;
    protected ColorEditText mEditText;
    protected View mEditTextBg;
    private InputConnection mInputConnection;
    private OkKeyGoState mKeyboardGoState;
    protected KeyboardHelper mKeyboardHelper;

    protected enum OkKeyGoState {
        GO_BACK,
        GO_DONE
    }

    private boolean isConfirmKey(int i) {
        return i == 66 || i == 23;
    }

    @Override // android.text.TextWatcher
    public void afterTextChanged(Editable editable) {
    }

    @Override // android.text.TextWatcher
    public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
    }

    protected abstract OkKeyGoState getDefaultOkKeyState();

    @Override // android.text.TextWatcher
    public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
    }

    protected abstract void verifyPasswordAndUnlock();

    public ColorKeyguardAbsKeyInputView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mBackLabel = context.getString(R.string.kg_back_label);
        this.mDoneLabel = context.getString(R.string.kgd_security_password_done_label);
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView, android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mEditContainer = findViewById(R.id.coloros_keyguard_edit_entry_container);
        this.mEditText = (ColorEditText) findViewById(R.id.coloros_keyguard_edit_text);
        this.mEditText.addTextChangedListener(this);
        this.mEditText.setKeyListener(TextKeyListener.getInstance());
        this.mEditText.setSelected(true);
        this.mEditText.setOnClickListener(new View.OnClickListener() { // from class: com.coloros.systemui.keyguard.security.view.-$$Lambda$ColorKeyguardAbsKeyInputView$LPfqtx-lvXSO1EJYqqNo1MEr4cQ
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$onFinishInflate$0$ColorKeyguardAbsKeyInputView(view);
            }
        });
        this.mEditText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(16)});
        this.mEditText.setInputType(AodConstants.QQ_INCALL_ID_HANGUP_ID);
        this.mEditText.setShowSoftInputOnFocus(false);
        disableShowActionMenu();
        this.mEditTextBg = findViewById(R.id.coloros_keyguard_edit_text_bg);
        this.mCheckBox = (CheckBox) findViewById(R.id.coloros_keyguard_edit_text_check_box);
        this.mCheckBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.coloros.systemui.keyguard.security.view.-$$Lambda$ColorKeyguardAbsKeyInputView$Vb5ipkAStGxsRxOrt0Tst9abIYw
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                this.f$0.lambda$onFinishInflate$1$ColorKeyguardAbsKeyInputView(compoundButton, z);
            }
        });
        this.mInputConnection = this.mEditText.onCreateInputConnection(new EditorInfo());
        if (this.mIsClosedSuperFirewall) {
            this.mEditText.setOnEditorActionListener(new TextView.OnEditorActionListener() { // from class: com.coloros.systemui.keyguard.security.view.-$$Lambda$ColorKeyguardAbsKeyInputView$3HoC5ayzyLwVOpccjB5g-X2UJdc
                @Override // android.widget.TextView.OnEditorActionListener
                public final boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                    return this.f$0.lambda$onFinishInflate$2$ColorKeyguardAbsKeyInputView(textView, i, keyEvent);
                }
            });
        }
        this.mColorKeyboardView = (ColorKeyboardView) findViewById(R.id.coloros_keyguard_keyboard_view);
        this.mColorKeyboardView.getTopView().setVisibility(8);
        SecurityKeyboardView keyboardView = this.mColorKeyboardView.getKeyboardView();
        keyboardView.setPadding(keyboardView.getPaddingLeft(), keyboardView.getPaddingTop(), keyboardView.getPaddingRight(), keyboardView.getPaddingBottom() + getResources().getDimensionPixelOffset(R.dimen.kgd_security_password_keyboard_padding_bottom));
        keyboardView.setOnKeyboardCharListener(this);
        keyboardView.setKeyboardType(2);
        this.mKeyboardHelper = new KeyboardHelper(this.mContext, keyboardView, null);
        this.mColorKeyboardView.setKeyboardHelper(this.mKeyboardHelper);
        if (this.mNavigationBar != null) {
            this.mNavigationBar.setVisibility(8);
        }
        updateKeyboardOkKey(getDefaultOkKeyState(), true);
    }

    public /* synthetic */ void lambda$onFinishInflate$0$ColorKeyguardAbsKeyInputView(View view) {
        this.mCallback.userActivity();
    }

    public /* synthetic */ void lambda$onFinishInflate$1$ColorKeyguardAbsKeyInputView(CompoundButton compoundButton, boolean z) {
        this.mEditText.setInputType(z ? 145 : AodConstants.QQ_INCALL_ID_HANGUP_ID);
    }

    public /* synthetic */ boolean lambda$onFinishInflate$2$ColorKeyguardAbsKeyInputView(TextView textView, int i, KeyEvent keyEvent) {
        boolean z = keyEvent == null && (i == 0 || i == 6 || i == 5);
        boolean z2 = keyEvent != null && isConfirmKey(keyEvent.getKeyCode()) && keyEvent.getAction() == 0;
        if (!z && !z2) {
            return false;
        }
        verifyPasswordAndUnlock();
        return true;
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView, com.coloros.systemui.keyguard.security.ColorKeyguardSecurityViewImpl, com.android.keyguard.KeyguardSecurityView
    public void onResume(int i) {
        super.onResume(i);
        if (i == 1) {
            updateKeyboardOkKey(getDefaultOkKeyState(), true);
        }
    }

    @Override // android.view.ViewGroup
    protected boolean onRequestFocusInDescendants(int i, Rect rect) {
        return this.mEditText.requestFocus(i, rect);
    }

    protected void updateKeyboardOkKey(OkKeyGoState okKeyGoState, boolean z) {
        if (z || this.mKeyboardGoState != okKeyGoState) {
            KgdLogUtil.normal(TAG, "updateKeyboardOkKey(), state=" + okKeyGoState + ", forceUpdate=" + z);
            if (okKeyGoState == null) {
                okKeyGoState = getDefaultOkKeyState();
            }
            this.mKeyboardGoState = okKeyGoState;
            int i = AnonymousClass3.$SwitchMap$com$coloros$systemui$keyguard$security$view$ColorKeyguardAbsKeyInputView$OkKeyGoState[okKeyGoState.ordinal()];
            if (i == 1) {
                this.mKeyboardHelper.updateEndKey(this.mBackLabel);
            } else {
                if (i != 2) {
                    return;
                }
                this.mKeyboardHelper.updateEndKey(this.mDoneLabel);
            }
        }
    }

    /* JADX INFO: renamed from: com.coloros.systemui.keyguard.security.view.ColorKeyguardAbsKeyInputView$3, reason: invalid class name */
    static /* synthetic */ class AnonymousClass3 {
        static final /* synthetic */ int[] $SwitchMap$com$coloros$systemui$keyguard$security$view$ColorKeyguardAbsKeyInputView$OkKeyGoState = new int[OkKeyGoState.values().length];

        static {
            try {
                $SwitchMap$com$coloros$systemui$keyguard$security$view$ColorKeyguardAbsKeyInputView$OkKeyGoState[OkKeyGoState.GO_BACK.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$coloros$systemui$keyguard$security$view$ColorKeyguardAbsKeyInputView$OkKeyGoState[OkKeyGoState.GO_DONE.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
        }
    }

    @Override // com.color.support.widget.SecurityKeyboardView.OnKeyboardCharListener
    public void onCharacter(String str, int i) {
        if (i == 2) {
            if (this.mKeyboardGoState == null) {
                this.mKeyboardGoState = getDefaultOkKeyState();
            }
            if (AnonymousClass3.$SwitchMap$com$coloros$systemui$keyguard$security$view$ColorKeyguardAbsKeyInputView$OkKeyGoState[this.mKeyboardGoState.ordinal()] == 1) {
                onBackActionClicked(3);
                return;
            } else {
                verifyPasswordAndUnlock();
                return;
            }
        }
        if (i == 1) {
            this.mInputConnection.sendKeyEvent(new KeyEvent(0, 67));
        } else if (i == 0) {
            append(str);
        }
    }

    private void append(String str) {
        int selectionStart = this.mEditText.getSelectionStart();
        Editable editableText = this.mEditText.getEditableText();
        int length = editableText == null ? 0 : editableText.length();
        if (length == 0 || selectionStart == length) {
            this.mEditText.append(str);
        } else {
            editableText.insert(selectionStart, str);
        }
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    public void setInputEnabled(boolean z) {
        KgdLogUtil.normal(TAG, " setInputEnabled = " + z);
        this.mColorKeyboardView.getKeyboardView().setKeyboardViewEnabled(z);
        this.mEditText.setEnabled(z);
        this.mEditText.setFocusable(z);
        this.mEditText.setFocusableInTouchMode(z);
        if (z) {
            post(new Runnable() { // from class: com.coloros.systemui.keyguard.security.view.-$$Lambda$ColorKeyguardAbsKeyInputView$T1x_km7ZY1t1H_PQkX13z4t_gAg
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$setInputEnabled$3$ColorKeyguardAbsKeyInputView();
                }
            });
            return;
        }
        this.mEditText.clearFocus();
        this.mColorKeyboardView.getKeyboardView().setPopupOffset(0, 0);
        this.mColorKeyboardView.getKeyboardView().clearPressState();
    }

    public /* synthetic */ void lambda$setInputEnabled$3$ColorKeyguardAbsKeyInputView() {
        if (isShown() && this.mEditText.isEnabled()) {
            this.mEditText.requestFocus();
            this.mEditText.findFocus();
        }
    }

    @Override // com.coloros.systemui.keyguard.security.view.KeyguardAbsSecurityView
    protected void clearTexts() {
        this.mEditText.setText("");
    }

    @Override // android.view.View, android.view.KeyEvent.Callback
    public boolean onKeyDown(int i, KeyEvent keyEvent) {
        this.mCallback.userActivity();
        return false;
    }

    private void disableShowActionMenu() {
        this.mEditText.setCustomInsertionActionModeCallback(new ActionMode.Callback() { // from class: com.coloros.systemui.keyguard.security.view.ColorKeyguardAbsKeyInputView.1
            @Override // android.view.ActionMode.Callback
            public boolean onActionItemClicked(ActionMode actionMode, MenuItem menuItem) {
                return false;
            }

            @Override // android.view.ActionMode.Callback
            public boolean onCreateActionMode(ActionMode actionMode, Menu menu) {
                return false;
            }

            @Override // android.view.ActionMode.Callback
            public void onDestroyActionMode(ActionMode actionMode) {
            }

            @Override // android.view.ActionMode.Callback
            public boolean onPrepareActionMode(ActionMode actionMode, Menu menu) {
                return false;
            }
        });
        this.mEditText.setCustomSelectionActionModeCallback(new ActionMode.Callback() { // from class: com.coloros.systemui.keyguard.security.view.ColorKeyguardAbsKeyInputView.2
            @Override // android.view.ActionMode.Callback
            public boolean onActionItemClicked(ActionMode actionMode, MenuItem menuItem) {
                return false;
            }

            @Override // android.view.ActionMode.Callback
            public boolean onCreateActionMode(ActionMode actionMode, Menu menu) {
                return false;
            }

            @Override // android.view.ActionMode.Callback
            public void onDestroyActionMode(ActionMode actionMode) {
            }

            @Override // android.view.ActionMode.Callback
            public boolean onPrepareActionMode(ActionMode actionMode, Menu menu) {
                return false;
            }
        });
    }

    @Override // android.view.View
    public void onConfigurationChanged(@NotNull Configuration configuration) {
        super.onConfigurationChanged(configuration);
        this.mKeyboardHelper = new KeyboardHelper(this.mContext, this.mColorKeyboardView.getKeyboardView(), null);
        this.mColorKeyboardView.setKeyboardHelper(this.mKeyboardHelper);
        this.mColorKeyboardView.getKeyboardView().setOnKeyboardCharListener(this);
        this.mColorKeyboardView.getKeyboardView().setKeyboardType(2);
        boolean z = this.mEditText.getText() == null || this.mEditText.getText().length() == 0;
        KgdLogUtil.normal(TAG, "onConfigurationChanged(), mKeyboardGoState=" + this.mKeyboardGoState + ", needUpdateOkKey=" + z);
        if (z) {
            updateKeyboardOkKey(getDefaultOkKeyState(), true);
        } else {
            updateKeyboardOkKey(this.mKeyboardGoState, true);
        }
    }
}
