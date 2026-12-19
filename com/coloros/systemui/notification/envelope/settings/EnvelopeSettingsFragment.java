package com.coloros.systemui.notification.envelope.settings;

import android.content.Context;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.Bundle;
import android.provider.Settings;
import androidx.preference.Preference;
import androidx.preference.PreferenceScreen;
import com.android.systemui.R;
import com.color.support.preference.ColorSwitchPreference;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.observer.AbstractObserver;
import com.coloros.systemui.common.settings.BaseSettingsFragment;
import com.coloros.systemui.notification.envelope.proxy.EnvelopeSettingsValueProxy;
import com.coloros.systemui.notification.envelope.view.EnvelopeDetectPreference;
import com.coloros.systemui.notification.envelope.view.InstructionsPreference;
import com.coloros.systemui.notification.util.NotificationStatisticUtil;

/* JADX INFO: loaded from: classes2.dex */
public class EnvelopeSettingsFragment extends BaseSettingsFragment implements Preference.OnPreferenceChangeListener {
    private static final String ENVELOPE_ASSISTANT = "envelope_assistant";
    private static final String ENVELOPE_AUTO_OPEN = "envelope_auto_open";
    private static final String ENVELOPE_DETECT_PREFERENCE = "envelope_detect_preference";
    private static final String ENVELOPE_NOTICE_SOUND = "envelope_notice_sound";
    private static final String TAG = "EnvelopeSettingsFragment";
    private AudioManager mAudioManager;
    private ColorSwitchPreference mAutoOpenPref;
    protected Context mContext;
    private EnvelopeDetectPreference mDetectPref;
    private ColorSwitchPreference mEnvelopePref;
    private SoundPool mEnvelopeSound;
    private int mEnvelopeSoundID;
    private InstructionsPreference mInstructionsPreference;
    private ColorSwitchPreference mSoundPref;
    private AbstractObserver mEnvelopeEnableObserver = new EnvelopeEnableObserver() { // from class: com.coloros.systemui.notification.envelope.settings.EnvelopeSettingsFragment.1
        @Override // com.coloros.systemui.common.observer.AbstractObserver
        public void onChange(boolean z) {
            super.onChange(z);
            if (EnvelopeSettingsFragment.this.mEnvelopePref != null) {
                EnvelopeSettingsFragment.this.mEnvelopePref.setChecked(EnvelopeSettingsValueProxy.getEnvelopeAssistantEnable(EnvelopeSettingsFragment.this.mContext) == 1);
            }
        }
    };
    private AbstractObserver mEnvelopeCountChangeObserver = new EnvelopeCountObserver() { // from class: com.coloros.systemui.notification.envelope.settings.EnvelopeSettingsFragment.2
        @Override // com.coloros.systemui.common.observer.AbstractObserver
        protected void onChange(boolean z) {
            super.onChange(z);
            if (EnvelopeSettingsFragment.this.mDetectPref != null) {
                EnvelopeSettingsFragment.this.mDetectPref.updateCount();
            }
        }
    };

    public static EnvelopeSettingsFragment newInstance() {
        Bundle bundle = new Bundle();
        EnvelopeSettingsFragment envelopeSettingsFragment = new EnvelopeSettingsFragment();
        envelopeSettingsFragment.setArguments(bundle);
        return envelopeSettingsFragment;
    }

    @Override // com.coloros.systemui.common.settings.BaseSettingsFragment, com.coloros.systemui.common.settings.others.ColorSettingsHighlightableFragment, androidx.preference.PreferenceFragmentCompat, androidx.fragment.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.mContext = getActivity();
        addPreferencesFromResource(R.xml.envelope_settings_main);
        this.mEnvelopeSound = new SoundPool(1, 1, 0);
        this.mEnvelopeSoundID = this.mEnvelopeSound.load(this.mContext, R.raw.envelope_notification, 1);
        this.mAudioManager = (AudioManager) this.mContext.getSystemService("audio");
        register();
        this.mInstructionsPreference = new InstructionsPreference(this.mContext);
        if (getPreferenceScreen() != null) {
            getPreferenceScreen().addPreference(this.mInstructionsPreference);
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroy() {
        unregister();
        super.onDestroy();
    }

    @Override // com.coloros.systemui.common.settings.others.ColorSettingsHighlightableFragment, androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
        initPreferences();
    }

    @Override // com.coloros.systemui.common.settings.BaseSettingsFragment
    protected String getTitle() {
        return this.mContext.getString(R.string.envelope_settings_assit_name);
    }

    private void initPreferences() {
        PreferenceScreen preferenceScreen = getPreferenceScreen();
        this.mDetectPref = (EnvelopeDetectPreference) preferenceScreen.findPreference(ENVELOPE_DETECT_PREFERENCE);
        this.mEnvelopePref = (ColorSwitchPreference) preferenceScreen.findPreference(ENVELOPE_ASSISTANT);
        ColorSwitchPreference colorSwitchPreference = this.mEnvelopePref;
        if (colorSwitchPreference != null) {
            colorSwitchPreference.setChecked(EnvelopeSettingsValueProxy.getEnvelopeAssistantEnable(this.mContext) == 1);
            this.mEnvelopePref.setOnPreferenceChangeListener(this);
        }
        this.mSoundPref = (ColorSwitchPreference) preferenceScreen.findPreference(ENVELOPE_NOTICE_SOUND);
        ColorSwitchPreference colorSwitchPreference2 = this.mSoundPref;
        if (colorSwitchPreference2 != null) {
            colorSwitchPreference2.setChecked(EnvelopeSettingsValueProxy.getEnvelopeNoticeSoundEnable(this.mContext) == 1);
            this.mSoundPref.setOnPreferenceChangeListener(this);
        }
        this.mAutoOpenPref = (ColorSwitchPreference) preferenceScreen.findPreference("envelope_auto_open");
        ColorSwitchPreference colorSwitchPreference3 = this.mAutoOpenPref;
        if (colorSwitchPreference3 != null) {
            colorSwitchPreference3.setChecked(EnvelopeSettingsValueProxy.getEnvelopeAutoOpenEnable(this.mContext) == 1);
            this.mAutoOpenPref.setOnPreferenceChangeListener(this);
        }
    }

    /* JADX WARN: Code duplicated, block: B:18:0x003f  */
    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$UnknownArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    @Override // androidx.preference.Preference.OnPreferenceChangeListener
    public boolean onPreferenceChange(Preference preference, Object obj) {
        byte b;
        String key = preference.getKey();
        boolean zBooleanValue = ((Boolean) obj).booleanValue();
        int iHashCode = key.hashCode();
        if (iHashCode != -1318597385) {
            if (iHashCode != 1881602351) {
                if (iHashCode == 2112929067 && key.equals("envelope_auto_open")) {
                    b = 2;
                } else {
                    b = -1;
                }
            } else if (key.equals(ENVELOPE_ASSISTANT)) {
                b = 0;
            } else {
                b = -1;
            }
        } else if (key.equals(ENVELOPE_NOTICE_SOUND)) {
            b = 1;
        } else {
            b = -1;
        }
        if (b == 0) {
            this.mEnvelopePref.setChecked(zBooleanValue);
            EnvelopeSettingsValueProxy.setEnvelopeAssistantEnable(this.mContext, zBooleanValue ? 1 : 0);
            Settings.Secure.putInt(this.mContext.getContentResolver(), EnvelopeSettingsValueProxy.KEY_ENVELOPE_ASSISTANT_ENABLE, zBooleanValue ? 1 : 0);
            NotificationStatisticUtil.collectEnvelopeStatusChanged(this.mContext, "envelope_settings_option", zBooleanValue ? 1 : 0);
        } else if (b == 1) {
            if (zBooleanValue) {
                playSound();
            }
            this.mSoundPref.setChecked(zBooleanValue);
            EnvelopeSettingsValueProxy.setEnvelopeNoticeSoundEnable(this.mContext, zBooleanValue ? 1 : 0);
            NotificationStatisticUtil.collectEnvelopeStatusChanged(this.mContext, "envelope_sound_option", zBooleanValue ? 1 : 0);
        } else if (b == 2) {
            this.mAutoOpenPref.setChecked(zBooleanValue);
            EnvelopeSettingsValueProxy.setEnvelopeAutoOpenEnable(this.mContext, zBooleanValue ? 1 : 0);
            NotificationStatisticUtil.collectEnvelopeStatusChanged(this.mContext, "envelope_auto_open_option", zBooleanValue ? 1 : 0);
        }
        return false;
    }

    private void playSound() {
        if (this.mAudioManager.getStreamVolume(2) == 0) {
            LogUtil.normal(LogUtil.TAG_NOTIFICATION, TAG, "Envelope--current ring volume is 0, don't play the envelope sound");
        } else {
            this.mEnvelopeSound.play(this.mEnvelopeSoundID, 1.0f, 1.0f, 1, 0, 1.0f);
        }
    }

    private void register() {
        this.mEnvelopeEnableObserver.registerForUserSwitch(this.mContext, true);
        this.mEnvelopeCountChangeObserver.registerForUserSwitch(this.mContext, true);
    }

    private void unregister() {
        this.mEnvelopeEnableObserver.unregister(this.mContext);
        this.mEnvelopeCountChangeObserver.unregister(this.mContext);
    }
}
