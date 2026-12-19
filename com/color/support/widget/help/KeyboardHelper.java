package com.color.support.widget.help;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.media.AudioManager;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import color.support.v7.appcompat.R;
import com.color.support.util.ColorHapticFeedbackConstants;
import com.color.support.widget.SecurityKeyboard;
import com.color.support.widget.SecurityKeyboardView;
import java.util.ArrayList;
import java.util.Iterator;

/* JADX INFO: loaded from: classes2.dex */
public class KeyboardHelper implements SecurityKeyboardView.OnKeyboardActionListener {
    private static final int KEYBOARD_MODE_NUMERIC = 3;
    private static final int KEYBOARD_MODE_QWERTY = 1;
    private static final int KEYBOARD_MODE_SPECIAL_SYMBOLS = 4;
    private static final int KEYBOARD_MODE_SYMBOLS = 2;
    private static final int KEYBOARD_STATE_CAPSLOCK = 2;
    private static final int KEYBOARD_STATE_NORMAL = 0;
    private static final int KEYBOARD_STATE_SHIFTED = 1;
    private static final int NUMERIC = 0;
    private static final int QWERTY = 1;
    private static final int SPECIAL_SYMBOLS = 3;
    private static final int SYMBOLS = 2;
    private static final String TAG = "KeyboardHelper";
    private AudioManager mAudioManager;
    private final Context mContext;
    protected InputMethodManager mIMM;
    private boolean mIsLinearMotorVersion;
    private final SecurityKeyboardView mKeyboardView;
    private SecurityKeyboard mNumberKeyboard;
    private SecurityKeyboard mQwertyKeyboard;
    private Drawable mShiftIcon;
    private Drawable mShiftLockIcon;
    private Drawable mShiftedIcon;
    private SecurityKeyboard mSpecialSymbolsKeyboard;
    private SecurityKeyboard mSymbolsKeyboard;
    private final View mTargetView;
    private int mKeyboardType = 1;
    private int mKeyboardState = 0;
    private ArrayList<SecurityKeyboard> mKeyboards = new ArrayList<>();
    private boolean mEnableHaptics = false;
    private boolean mPlayVoice = true;
    private int[] mLayouts = {R.xml.oppo_password_kbd_numeric, R.xml.oppo_password_kbd_qwerty, R.xml.oppo_password_kbd_symbols, R.xml.oppo_password_kbd_special_symbols};

    private void handleClose() {
    }

    private void sendDownUpKeyEvents(int i) {
    }

    private void sendKeyEventsToTarget(int i) {
    }

    @Override // com.color.support.widget.SecurityKeyboardView.OnKeyboardActionListener
    public void onRelease(int i) {
    }

    @Override // com.color.support.widget.SecurityKeyboardView.OnKeyboardActionListener
    public void onText(CharSequence charSequence) {
    }

    @Override // com.color.support.widget.SecurityKeyboardView.OnKeyboardActionListener
    public void swipeDown() {
    }

    @Override // com.color.support.widget.SecurityKeyboardView.OnKeyboardActionListener
    public void swipeLeft() {
    }

    @Override // com.color.support.widget.SecurityKeyboardView.OnKeyboardActionListener
    public void swipeRight() {
    }

    @Override // com.color.support.widget.SecurityKeyboardView.OnKeyboardActionListener
    public void swipeUp() {
    }

    public KeyboardHelper(Context context, SecurityKeyboardView securityKeyboardView, View view) {
        this.mContext = context;
        this.mTargetView = view;
        this.mKeyboardView = securityKeyboardView;
        this.mKeyboardView.setOnKeyboardActionListener(this);
        this.mIsLinearMotorVersion = context.getPackageManager().hasSystemFeature("oppo.feature.vibrator.waveform.support");
        View view2 = this.mTargetView;
        if (view2 != null) {
            view2.setImportantForAccessibility(1);
        }
        createSecurityKeyboards();
        setKeyboardMode(1);
    }

    private void createSecurityKeyboards() {
        this.mQwertyKeyboard = new SecurityKeyboard(this.mContext, this.mLayouts[1], 0);
        this.mQwertyKeyboard.setKeyboardType(1);
        this.mKeyboards.add(this.mQwertyKeyboard);
        this.mNumberKeyboard = new SecurityKeyboard(this.mContext, this.mLayouts[0], 0);
        this.mNumberKeyboard.setKeyboardType(3);
        this.mKeyboards.add(this.mNumberKeyboard);
        this.mSymbolsKeyboard = new SecurityKeyboard(this.mContext, this.mLayouts[2], 0);
        this.mSymbolsKeyboard.setKeyboardType(2);
        this.mKeyboards.add(this.mSymbolsKeyboard);
        this.mSpecialSymbolsKeyboard = new SecurityKeyboard(this.mContext, this.mLayouts[3], 0);
        this.mSpecialSymbolsKeyboard.setKeyboardType(4);
        this.mKeyboards.add(this.mSpecialSymbolsKeyboard);
    }

    public void setEnableHaptics(boolean z) {
        this.mEnableHaptics = z;
    }

    private AudioManager getAudioManager() {
        SecurityKeyboardView securityKeyboardView = this.mKeyboardView;
        if (securityKeyboardView == null) {
            throw new IllegalStateException("getAudioManager called when there is no mView");
        }
        if (this.mAudioManager == null) {
            this.mAudioManager = (AudioManager) securityKeyboardView.getContext().getSystemService("audio");
        }
        return this.mAudioManager;
    }

    private void setVoiceEanble(boolean z) {
        this.mPlayVoice = z;
    }

    public void setKeyboardMode(int i) {
        Settings.System.getInt(this.mContext.getContentResolver(), "show_password", 1);
        if (i == 1) {
            this.mKeyboardView.setKeyboard(this.mQwertyKeyboard);
            this.mKeyboardState = 1;
        } else if (i == 2) {
            this.mKeyboardView.setKeyboard(this.mSymbolsKeyboard);
            this.mKeyboardState = 1;
        } else if (i == 3) {
            this.mKeyboardView.setKeyboard(this.mNumberKeyboard);
        } else if (i == 4) {
            this.mKeyboardView.setKeyboard(this.mSpecialSymbolsKeyboard);
        }
        this.mKeyboardView.setPreviewEnabled(i != 3);
        this.mKeyboardType = i;
        handleShift(true);
    }

    @Override // com.color.support.widget.SecurityKeyboardView.OnKeyboardActionListener
    public void onKey(int i, int[] iArr) {
        if (i == -5) {
            handleBackspace();
            return;
        }
        if (i == -1) {
            handleShift(false);
            return;
        }
        if (i == -2 || i == -7) {
            handleModeChange(i);
            return;
        }
        if (i == -6) {
            handleModeChange(i);
            return;
        }
        handleCharacter(i, iArr);
        SecurityKeyboard keyboard = this.mKeyboardView.getKeyboard();
        if (this.mKeyboardState == 1 && keyboard == this.mQwertyKeyboard) {
            this.mKeyboardState = 0;
            updateShiftKeyIcon(keyboard);
            this.mKeyboardView.setKeyboard(keyboard);
            this.mKeyboardView.setNewShifted(this.mKeyboardState);
        }
    }

    public void setVibratePattern(int i) {
        int[] intArray;
        try {
            intArray = this.mContext.getResources().getIntArray(i);
        } catch (Resources.NotFoundException e) {
            if (i != 0) {
                Log.e(TAG, "Vibrate pattern missing", e);
            }
            intArray = null;
        }
        if (intArray == null) {
        }
    }

    private void handleModeChange(int i) {
        SecurityKeyboard securityKeyboard;
        SecurityKeyboard keyboard = this.mKeyboardView.getKeyboard();
        if (keyboard == this.mNumberKeyboard && i == -2) {
            securityKeyboard = this.mSymbolsKeyboard;
        } else if (keyboard == this.mNumberKeyboard && i == -6) {
            securityKeyboard = this.mQwertyKeyboard;
        } else if (keyboard == this.mQwertyKeyboard && i == -2) {
            securityKeyboard = this.mSymbolsKeyboard;
        } else if (keyboard == this.mQwertyKeyboard && i == -6) {
            securityKeyboard = this.mNumberKeyboard;
        } else if (keyboard == this.mSymbolsKeyboard && i == -2) {
            securityKeyboard = this.mQwertyKeyboard;
        } else if (keyboard == this.mSymbolsKeyboard && i == -6) {
            securityKeyboard = this.mNumberKeyboard;
        } else if (keyboard == this.mSymbolsKeyboard && i == -7) {
            securityKeyboard = this.mSpecialSymbolsKeyboard;
        } else if (keyboard == this.mSpecialSymbolsKeyboard && i == -7) {
            securityKeyboard = this.mSymbolsKeyboard;
        } else if (keyboard == this.mSpecialSymbolsKeyboard && i == -6) {
            securityKeyboard = this.mNumberKeyboard;
        } else {
            securityKeyboard = this.mQwertyKeyboard;
        }
        this.mKeyboardView.setPreviewEnabled(securityKeyboard != this.mNumberKeyboard);
        this.mKeyboardView.setKeyboard(securityKeyboard);
        if (securityKeyboard == this.mQwertyKeyboard) {
            this.mKeyboardState = 0;
            updateShiftKeyIcon(securityKeyboard);
            this.mKeyboardView.setNewShifted(this.mKeyboardState);
        }
    }

    public void handleBackspace() {
        sendDownUpKeyEvents(67);
    }

    public void handleClear() {
        sendDownUpKeyEvents(28);
    }

    private void handleShift(boolean z) {
        SecurityKeyboard keyboard = this.mKeyboardView.getKeyboard();
        if (keyboard == this.mQwertyKeyboard) {
            int i = this.mKeyboardState;
            if (i == 0) {
                this.mKeyboardState = 1;
            } else if (i == 1) {
                if (!z) {
                    this.mKeyboardState = 2;
                } else {
                    this.mKeyboardState = 0;
                }
            } else if (i == 2) {
                this.mKeyboardState = 0;
            }
            this.mKeyboardView.setKeyboard(keyboard);
            updateShiftKeyIcon(keyboard);
            this.mKeyboardView.setNewShifted(this.mKeyboardState);
        }
    }

    private void handleCharacter(int i, int[] iArr) {
        if (this.mKeyboardView.getNewShifted() >= 1 && i != 32 && i != 10) {
            i = Character.toUpperCase(i);
        }
        sendKeyEventsToTarget(i);
    }

    private void performHapticFeedback() {
        if (this.mIsLinearMotorVersion) {
            this.mKeyboardView.performHapticFeedback(ColorHapticFeedbackConstants.GRANULAR_SHORT_VIBRATE);
        } else if (this.mEnableHaptics) {
            this.mKeyboardView.performHapticFeedback(1, 3);
        }
    }

    private void performKeyVoiceFeedback() {
        if (this.mPlayVoice) {
            getAudioManager().playSoundEffect(5);
        }
    }

    private void updateShiftKeyIcon(SecurityKeyboard securityKeyboard) {
        if (securityKeyboard != this.mQwertyKeyboard) {
            return;
        }
        this.mShiftIcon = this.mContext.getResources().getDrawable(R.drawable.color_sym_keyboard_shift);
        this.mShiftedIcon = this.mContext.getResources().getDrawable(R.drawable.color_sym_keyboard_shift_shifted);
        this.mShiftLockIcon = this.mContext.getResources().getDrawable(R.drawable.color_sym_keyboard_shift_locked);
        int shiftKeyIndex = securityKeyboard.getShiftKeyIndex();
        int i = this.mKeyboardState;
        if (i == 0) {
            securityKeyboard.getKeys().get(shiftKeyIndex).icon = this.mShiftIcon;
        } else if (i == 1) {
            securityKeyboard.getKeys().get(shiftKeyIndex).icon = this.mShiftedIcon;
        } else if (i == 2) {
            securityKeyboard.getKeys().get(shiftKeyIndex).icon = this.mShiftLockIcon;
        }
    }

    public void updateEndKey(CharSequence charSequence) {
        CharSequence text = this.mContext.getResources().getText(R.string.ime_action_done);
        Iterator<SecurityKeyboard> it = this.mKeyboards.iterator();
        while (it.hasNext()) {
            for (SecurityKeyboard.Key key : it.next().getKeys()) {
                if (key.codes[0] == 10) {
                    key.label = charSequence != null ? charSequence : text;
                    key.icon = null;
                    break;
                }
            }
        }
        this.mKeyboardView.invalidateAllKeys();
    }

    public void updateEndKey(Drawable drawable) {
        Iterator<SecurityKeyboard> it = this.mKeyboards.iterator();
        while (it.hasNext()) {
            for (SecurityKeyboard.Key key : it.next().getKeys()) {
                if (key.codes[0] == 10) {
                    key.label = null;
                    key.icon = drawable;
                    break;
                }
            }
        }
        this.mKeyboardView.invalidateAllKeys();
    }

    public Drawable getIconForImeAction(int i) {
        switch (i & 255) {
            case 1:
            case 2:
            case 6:
                return this.mContext.getResources().getDrawable(R.drawable.color_security_password_end_key_default);
            case 3:
                return this.mContext.getResources().getDrawable(R.drawable.color_security_password_end_key_search);
            case 4:
            case 5:
                return this.mContext.getResources().getDrawable(R.drawable.color_security_password_end_key_next);
            case 7:
                return this.mContext.getResources().getDrawable(R.drawable.color_security_password_end_key_previous);
            default:
                return this.mContext.getResources().getDrawable(R.drawable.color_security_password_end_key_default);
        }
    }

    @Override // com.color.support.widget.SecurityKeyboardView.OnKeyboardActionListener
    public void onPress(int i) {
        if (i != 0) {
            performHapticFeedback();
            performKeyVoiceFeedback();
        }
    }
}
