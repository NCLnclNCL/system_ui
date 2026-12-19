package com.coloros.systemui.stackdivider.setting;

import android.content.Context;
import android.os.Bundle;
import android.widget.Toast;
import androidx.preference.Preference;
import androidx.preference.PreferenceScreen;
import com.android.systemui.R;
import com.color.support.preference.ColorPreferenceCategory;
import com.color.support.preference.ColorSwitchPreference;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.settings.BaseSettingsFragment;
import com.coloros.systemui.stackdivider.proxy.SplitScreenSettingsValueProxy;
import com.coloros.systemui.stackdivider.util.StackDividerStatisticUtils;

/* JADX INFO: loaded from: classes2.dex */
public class SplitScreenSettingFragment extends BaseSettingsFragment {
    public static final String KEY_CATEGORY_DIVIDER = "preference_category_divider";
    public static final String KEY_DOUBLE_FINGER_SPLIT_SCREEN_SWITCH = "setting_double_finger_split_screen_switch_key";
    public static final String KEY_PREFERENCE_SCREEN = "split_screen";
    public static final String KEY_SPLIT_SCREEN_GUIDE = "setting_split_screen_guide_key";
    public static final String KEY_SPLIT_SCREEN_SWITCH = "setting_split_screen_switch_key";
    public static final String TAG = "SplitScreenSettingFragment";
    private Context mContext;
    private ColorPreferenceCategory mPreferenceCategory;
    private PreferenceScreen mPreferenceScreen;
    private SplitScreenGuidePreference mSplitScreenGuide;
    private ColorSwitchPreference mSplitScreenSwitch;
    private ColorSwitchPreference mThreeFingersSplitScreenSwitch;

    public static SplitScreenSettingFragment newInstance() {
        Bundle bundle = new Bundle();
        SplitScreenSettingFragment splitScreenSettingFragment = new SplitScreenSettingFragment();
        splitScreenSettingFragment.setArguments(bundle);
        return splitScreenSettingFragment;
    }

    @Override // androidx.fragment.app.Fragment
    public void onAttach(Context context) {
        super.onAttach(context);
        this.mContext = context;
    }

    @Override // com.coloros.systemui.common.settings.BaseSettingsFragment, com.coloros.systemui.common.settings.others.ColorSettingsHighlightableFragment, androidx.preference.PreferenceFragmentCompat, androidx.fragment.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        init();
    }

    @Override // com.color.support.preference.ColorPreferenceFragment, androidx.preference.PreferenceFragmentCompat
    public void onCreatePreferences(Bundle bundle, String str) {
        super.onCreatePreferences(bundle, str);
        addPreferencesFromResource(R.xml.stack_divider_settings_main);
    }

    @Override // com.coloros.systemui.common.settings.BaseSettingsFragment
    public String getTitle() {
        return getString(R.string.oppo_setting_split_screen_title);
    }

    private void init() {
        this.mPreferenceScreen = (PreferenceScreen) findPreference(KEY_PREFERENCE_SCREEN);
        this.mSplitScreenSwitch = (ColorSwitchPreference) findPreference(KEY_SPLIT_SCREEN_SWITCH);
        this.mSplitScreenGuide = (SplitScreenGuidePreference) findPreference(KEY_SPLIT_SCREEN_GUIDE);
        this.mThreeFingersSplitScreenSwitch = (ColorSwitchPreference) findPreference(KEY_DOUBLE_FINGER_SPLIT_SCREEN_SWITCH);
        this.mPreferenceCategory = (ColorPreferenceCategory) findPreference(KEY_CATEGORY_DIVIDER);
        this.mSplitScreenSwitch.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.coloros.systemui.stackdivider.setting.-$$Lambda$SplitScreenSettingFragment$ZkNZgfWiYfWf2Is-HIsXTcmfq18
            @Override // androidx.preference.Preference.OnPreferenceChangeListener
            public final boolean onPreferenceChange(Preference preference, Object obj) {
                return this.f$0.lambda$init$0$SplitScreenSettingFragment(preference, obj);
            }
        });
        this.mThreeFingersSplitScreenSwitch.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.coloros.systemui.stackdivider.setting.-$$Lambda$SplitScreenSettingFragment$1BwwI6FILLQFP_CakepXtCBqI38
            @Override // androidx.preference.Preference.OnPreferenceChangeListener
            public final boolean onPreferenceChange(Preference preference, Object obj) {
                return this.f$0.lambda$init$1$SplitScreenSettingFragment(preference, obj);
            }
        });
        boolean z = 1 == SplitScreenSettingsValueProxy.getSplitScreenEnable(this.mContext);
        this.mSplitScreenSwitch.setChecked(z);
        LogUtil.normal(LogUtil.TAG_STACK_DIVIDER, TAG, "enableSplitScreen:" + z);
        updateDoubleFingerSwitch(z);
    }

    public /* synthetic */ boolean lambda$init$0$SplitScreenSettingFragment(Preference preference, Object obj) {
        if (SplitScreenSettingsValueProxy.getDefaultLauncherMode(this.mContext) != 0 && !RealmeFeatureOption.isRealme()) {
            Toast.makeText(this.mContext, R.string.temp_forbid_split_scrren_tips, 1).show();
            return false;
        }
        boolean zBooleanValue = ((Boolean) obj).booleanValue();
        ((ColorSwitchPreference) preference).setChecked(zBooleanValue);
        StackDividerStatisticUtils.onSplitScreenSwitcherSetting(this.mContext, zBooleanValue);
        if (zBooleanValue) {
            SplitScreenSettingsValueProxy.setSplitScreenEnable(this.mContext, 1);
            SplitScreenSettingsValueProxy.setSplitScreenFingersEnable(this.mContext, 1);
            this.mThreeFingersSplitScreenSwitch.setChecked(zBooleanValue);
        } else {
            SplitScreenSettingsValueProxy.setSplitScreenEnable(this.mContext, 0);
        }
        updateDoubleFingerSwitch(zBooleanValue);
        return false;
    }

    public /* synthetic */ boolean lambda$init$1$SplitScreenSettingFragment(Preference preference, Object obj) {
        if (SplitScreenSettingsValueProxy.getDefaultLauncherMode(this.mContext) != 0 && !RealmeFeatureOption.isRealme()) {
            Toast.makeText(this.mContext, R.string.oppo_split_screen_forbid_three_fingers_in_thrid_party_launcher, 1).show();
            return false;
        }
        boolean zBooleanValue = ((Boolean) obj).booleanValue();
        ((ColorSwitchPreference) preference).setChecked(zBooleanValue);
        StackDividerStatisticUtils.onFingersSwitcherSetting(this.mContext, zBooleanValue);
        if (zBooleanValue) {
            SplitScreenSettingsValueProxy.setSplitScreenFingersEnable(this.mContext, 1);
        } else {
            SplitScreenSettingsValueProxy.setSplitScreenFingersEnable(this.mContext, 0);
        }
        return false;
    }

    private void updateDoubleFingerSwitch(boolean z) {
        if (z) {
            if (this.mPreferenceScreen.findPreference(KEY_DOUBLE_FINGER_SPLIT_SCREEN_SWITCH) == null) {
                this.mPreferenceScreen.addPreference(this.mPreferenceCategory);
                this.mPreferenceScreen.addPreference(this.mThreeFingersSplitScreenSwitch);
                return;
            }
            return;
        }
        if (this.mPreferenceScreen.findPreference(KEY_DOUBLE_FINGER_SPLIT_SCREEN_SWITCH) != null) {
            this.mPreferenceScreen.removePreference(this.mPreferenceCategory);
            this.mPreferenceScreen.removePreference(this.mThreeFingersSplitScreenSwitch);
        }
    }

    public void updateThreeFingersSwitch() {
        boolean z = 1 == SplitScreenSettingsValueProxy.getSplitScreenFingersEnable(this.mContext);
        if (SplitScreenSettingsValueProxy.getDefaultLauncherMode(this.mContext) == 0 || RealmeFeatureOption.isRealme()) {
            this.mThreeFingersSplitScreenSwitch.setChecked(z);
        } else {
            this.mThreeFingersSplitScreenSwitch.setChecked(false);
        }
    }

    public void updateSplitScreenSwitch() {
        boolean z = 1 == SplitScreenSettingsValueProxy.getSplitScreenEnable(this.mContext);
        if (SplitScreenSettingsValueProxy.getDefaultLauncherMode(this.mContext) == 0 || RealmeFeatureOption.isRealme()) {
            this.mSplitScreenSwitch.setChecked(z);
            updateDoubleFingerSwitch(z);
        } else {
            this.mSplitScreenSwitch.setChecked(false);
        }
    }

    @Override // com.coloros.systemui.common.settings.others.ColorSettingsHighlightableFragment, androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
        updateSplitScreenSwitch();
        updateThreeFingersSwitch();
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroy() {
        this.mSplitScreenGuide.stopAnimation();
        super.onDestroy();
    }
}
