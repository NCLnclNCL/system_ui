package com.coloros.systemui.navbar.settings;

import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import androidx.preference.Preference;
import androidx.preference.PreferenceScreen;
import androidx.preference.SwitchPreference;
import color.support.v7.app.AlertDialog;
import com.android.systemui.R;
import com.color.compat.view.WindowManagerNative;
import com.color.support.preference.ColorMarkPreference;
import com.color.support.preference.ColorPreferenceCategory;
import com.color.support.preference.ColorSwitchPreference;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.navbar.feature.NavBarFeatureOption;
import com.coloros.systemui.common.observer.LockTaskModeObserver;
import com.coloros.systemui.common.observer.TalkbackObserver;
import com.coloros.systemui.common.settings.BaseSettingsFragment;
import com.coloros.systemui.common.settingsvalue.CommonSettingsValueProxy;
import com.coloros.systemui.common.settingsvalue.NavBarSettingsValueProxy;
import com.coloros.systemui.navbar.utils.NavBarDataCommon;
import java.util.HashMap;

/* JADX INFO: loaded from: classes2.dex */
public class MoreNavigationModeSettingFragment extends BaseSettingsFragment implements GestureGuideCombinationPreference.OnGestureModeChangeListener {
    private Context mContext;
    private HashMap<String, GestureGuideCombinationPreference.ItemInfo> mGestureGuideData;
    private GestureGuideCombinationPreference mGestureUpCombinationBothBackMark;
    private GestureGuideCombinationPreference mGestureUpCombinationLeftBackMark;
    private GestureGuideCombinationPreference mGestureUpCombinationOnlyHomeMark;
    private ColorPreferenceCategory mGestureUpCombinationPref;
    private GestureGuideCombinationPreference mGestureUpCombinationRightBackMark;
    private ColorPreferenceCategory mGestureUpComponentPref;
    private ColorSwitchPreference mGestureUpFollowScreenRotation;
    private ColorSwitchPreference mGestureUpHideGuideBar;
    private ColorSwitchPreference mGestureUpMistouchPrevention;
    private ColorMarkPreference mNavTypeGestureUpMark;
    private ColorPreferenceCategory mNavTypePref;
    private PreferenceScreen mPreferenceScreen;
    private ColorPreferenceCategory mScreenEndDivider;
    private final String TAG = "MoreNavigationModeSettingFragment";
    private boolean mIsDialogShowing = false;

    @Override // com.coloros.systemui.common.settings.BaseSettingsFragment, com.coloros.systemui.common.settings.others.ColorSettingsHighlightableFragment, androidx.preference.PreferenceFragmentCompat, androidx.fragment.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        LogUtil.normal(LogUtil.TAG_NAVBAR, "MoreNavigationModeSettingFragment", "onCreate");
        this.mContext = getActivity();
        addPreferencesFromResource(R.xml.navbar_more_nav_mode_settings);
        initGestureGuideData();
        initPreferenceView();
    }

    @Override // com.coloros.systemui.common.settings.BaseSettingsFragment
    protected String getTitle() {
        return getString(R.string.oppo_navigation_bar_settings_more_nav_mode_title);
    }

    public static MoreNavigationModeSettingFragment newInstance() {
        Bundle bundle = new Bundle();
        MoreNavigationModeSettingFragment moreNavigationModeSettingFragment = new MoreNavigationModeSettingFragment();
        moreNavigationModeSettingFragment.setArguments(bundle);
        return moreNavigationModeSettingFragment;
    }

    private void initPreferenceView() {
        ColorPreferenceCategory colorPreferenceCategory;
        LogUtil.internal(LogUtil.TAG_NAVBAR, "MoreNavigationModeSettingFragment", "initPreferenceView");
        this.mPreferenceScreen = (PreferenceScreen) findPreference(NavigationBarSettingsFragment.KEY_SCREEN);
        this.mNavTypePref = (ColorPreferenceCategory) findPreference(NavigationBarSettingsFragment.KEY_NAV_TYPE_PREF);
        this.mNavTypeGestureUpMark = (ColorMarkPreference) findPreference(NavigationBarSettingsFragment.KEY_NAV_TYPE_GESTURE_UP);
        this.mNavTypeGestureUpMark.setShowDivider(false);
        this.mGestureUpCombinationPref = (ColorPreferenceCategory) findPreference(NavigationBarSettingsFragment.KEY_GESTURE_UP_COMBINATION_PREF);
        if (FeatureOption.isGestureUpMore() && (colorPreferenceCategory = this.mGestureUpCombinationPref) != null) {
            colorPreferenceCategory.setTitle(R.string.guesture_operation_pref);
        }
        this.mGestureUpCombinationBothBackMark = (GestureGuideCombinationPreference) findPreference(NavigationBarSettingsFragment.KEY_GESTURE_UP_COMBINATION_BOTH_BACK);
        GestureGuideCombinationPreference gestureGuideCombinationPreference = this.mGestureUpCombinationBothBackMark;
        gestureGuideCombinationPreference.setData(this.mGestureGuideData.get(gestureGuideCombinationPreference.getKey()), this);
        this.mGestureUpCombinationOnlyHomeMark = (GestureGuideCombinationPreference) findPreference(NavigationBarSettingsFragment.KEY_GESTURE_UP_COMBINATION_ONLY_HOME);
        GestureGuideCombinationPreference gestureGuideCombinationPreference2 = this.mGestureUpCombinationOnlyHomeMark;
        gestureGuideCombinationPreference2.setData(this.mGestureGuideData.get(gestureGuideCombinationPreference2.getKey()), this);
        this.mGestureUpCombinationRightBackMark = (GestureGuideCombinationPreference) findPreference(NavigationBarSettingsFragment.KEY_GESTURE_UP_COMBINATION_RIGHT_BACK);
        GestureGuideCombinationPreference gestureGuideCombinationPreference3 = this.mGestureUpCombinationRightBackMark;
        gestureGuideCombinationPreference3.setData(this.mGestureGuideData.get(gestureGuideCombinationPreference3.getKey()), this);
        this.mGestureUpCombinationLeftBackMark = (GestureGuideCombinationPreference) findPreference(NavigationBarSettingsFragment.KEY_GESTURE_UP_COMBINATION_LEFT_BACK);
        GestureGuideCombinationPreference gestureGuideCombinationPreference4 = this.mGestureUpCombinationLeftBackMark;
        gestureGuideCombinationPreference4.setData(this.mGestureGuideData.get(gestureGuideCombinationPreference4.getKey()), this);
        this.mGestureUpComponentPref = (ColorPreferenceCategory) findPreference(NavigationBarSettingsFragment.KEY_GESTURE_UP_COMPONENT_PREF);
        this.mGestureUpHideGuideBar = (ColorSwitchPreference) findPreference(NavigationBarSettingsFragment.KEY_GESTURE_UP_HIDE_GUIDE_BAR);
        this.mGestureUpHideGuideBar.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.coloros.systemui.navbar.settings.-$$Lambda$MoreNavigationModeSettingFragment$DtXsMbbstGzopElt9CkMXWEnUj4
            @Override // androidx.preference.Preference.OnPreferenceChangeListener
            public final boolean onPreferenceChange(Preference preference, Object obj) {
                return this.f$0.lambda$initPreferenceView$0$MoreNavigationModeSettingFragment(preference, obj);
            }
        });
        this.mGestureUpMistouchPrevention = (ColorSwitchPreference) findPreference(NavigationBarSettingsFragment.KEY_GESTURE_UP_MISTOUCH_PREVENTION);
        this.mGestureUpMistouchPrevention.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.coloros.systemui.navbar.settings.-$$Lambda$MoreNavigationModeSettingFragment$G-UiMzAMJLDw_x34f_QK45pnoaU
            @Override // androidx.preference.Preference.OnPreferenceChangeListener
            public final boolean onPreferenceChange(Preference preference, Object obj) {
                return this.f$0.lambda$initPreferenceView$1$MoreNavigationModeSettingFragment(preference, obj);
            }
        });
        this.mGestureUpFollowScreenRotation = (ColorSwitchPreference) findPreference(NavigationBarSettingsFragment.KEY_GESTURE_UP_FOLLOW_SCREEN_ROTATION);
        this.mGestureUpFollowScreenRotation.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.coloros.systemui.navbar.settings.-$$Lambda$MoreNavigationModeSettingFragment$OpuAqHoRMzbOCThFtbczNaiwebk
            @Override // androidx.preference.Preference.OnPreferenceChangeListener
            public final boolean onPreferenceChange(Preference preference, Object obj) {
                return this.f$0.lambda$initPreferenceView$2$MoreNavigationModeSettingFragment(preference, obj);
            }
        });
        if (!FeatureOption.isGestureUpFollowScreenRotation()) {
            this.mGestureUpFollowScreenRotation.setVisible(false);
        }
        this.mScreenEndDivider = (ColorPreferenceCategory) findPreference(NavigationBarSettingsFragment.KEY_DIVIDER_END);
        changeGestureUpGroupVisible(false);
    }

    public /* synthetic */ boolean lambda$initPreferenceView$0$MoreNavigationModeSettingFragment(Preference preference, Object obj) {
        boolean zBooleanValue = ((Boolean) obj).booleanValue();
        boolean z = NavBarSettingsValueProxy.getSwipeUpGestureBarSuspendEnable(getContext()) == 0;
        ((SwitchPreference) preference).setChecked(zBooleanValue);
        if (zBooleanValue) {
            NavBarSettingsValueProxy.setSwipeUpGestureBarType(getContext(), 1);
        } else if (z) {
            NavBarSettingsValueProxy.setSwipeUpGestureBarType(getContext(), 0);
        } else {
            NavBarSettingsValueProxy.setSwipeUpGestureBarType(getContext(), 2);
        }
        return false;
    }

    public /* synthetic */ boolean lambda$initPreferenceView$1$MoreNavigationModeSettingFragment(Preference preference, Object obj) {
        boolean zBooleanValue = ((Boolean) obj).booleanValue();
        ((SwitchPreference) preference).setChecked(zBooleanValue);
        if (zBooleanValue) {
            NavBarSettingsValueProxy.setSwipeUpGestureMistouchPreventionEnable(getContext(), 1);
        } else {
            NavBarSettingsValueProxy.setSwipeUpGestureMistouchPreventionEnable(getContext(), 0);
        }
        return false;
    }

    public /* synthetic */ boolean lambda$initPreferenceView$2$MoreNavigationModeSettingFragment(Preference preference, Object obj) {
        boolean zBooleanValue = ((Boolean) obj).booleanValue();
        ((SwitchPreference) preference).setChecked(zBooleanValue);
        ColorSwitchPreference colorSwitchPreference = this.mGestureUpMistouchPrevention;
        if (colorSwitchPreference != null) {
            colorSwitchPreference.setVisible(zBooleanValue);
        }
        if (zBooleanValue) {
            NavBarSettingsValueProxy.setSwipeUpGestureFollowScreenRotationType(getContext(), 1);
            NavBarSettingsValueProxy.setSwipeUpGestureMistouchPreventionEnable(getContext(), NavBarDataCommon.getInt(this.mContext, NavBarSettingsValueProxy.KEY_SWIPE_UP_GESTURE_MISTOUCH_PREVENTION_ENABLE, 1));
        } else {
            NavBarDataCommon.setInt(this.mContext, NavBarSettingsValueProxy.KEY_SWIPE_UP_GESTURE_MISTOUCH_PREVENTION_ENABLE, NavBarSettingsValueProxy.getSwipeUpGestureMistouchPreventionEnable(getContext()));
            NavBarSettingsValueProxy.setSwipeUpGestureMistouchPreventionEnable(getContext(), 0);
            NavBarSettingsValueProxy.setSwipeUpGestureFollowScreenRotationType(getContext(), 0);
        }
        return false;
    }

    private void initGestureGuideData() {
        LogUtil.internal(LogUtil.TAG_NAVBAR, "MoreNavigationModeSettingFragment", "initGestureGuideData");
        this.mGestureGuideData = new HashMap<>();
        boolean z = CommonSettingsValueProxy.getAccessibleColorSettingOnState(this.mContext) == 1;
        boolean z2 = 32 == (getContext().getResources().getConfiguration().uiMode & 48);
        int i = R.drawable.navbar_gesture_guid_both_back_selected;
        if (!z2 && z) {
            i = R.drawable.navbar_gesture_guid_both_back_selected_accessible;
        }
        GestureGuideCombinationPreference.ItemInfo itemInfo = new GestureGuideCombinationPreference.ItemInfo(NavigationBarSettingsFragment.KEY_GESTURE_UP_COMBINATION_BOTH_BACK, R.string.guesture_mode_both_back, i, new int[]{R.string.guesture_operation_back, R.string.guesture_operation_home, R.string.guesture_operation_recent2}, false);
        this.mGestureGuideData.put(itemInfo.mKey, itemInfo);
        int i2 = R.drawable.navbar_gesture_guid_home_back_selected;
        if (!z2 && z) {
            i2 = R.drawable.navbar_gesture_guid_home_back_selected_accessible;
        }
        GestureGuideCombinationPreference.ItemInfo itemInfo2 = new GestureGuideCombinationPreference.ItemInfo(NavigationBarSettingsFragment.KEY_GESTURE_UP_COMBINATION_ONLY_HOME, R.string.guesture_mode_home_back, i2, new int[]{R.string.guesture_operation_home, R.string.guesture_operation_recent2}, false);
        this.mGestureGuideData.put(itemInfo2.mKey, itemInfo2);
        GestureGuideCombinationPreference.ItemInfo itemInfo3 = new GestureGuideCombinationPreference.ItemInfo(NavigationBarSettingsFragment.KEY_GESTURE_UP_COMBINATION_RIGHT_BACK, R.string.western_europe_guesture_mode_right_back, (!z2 && z) ? R.drawable.navbar_gesture_guid_left_right_back_selected_accessible : R.drawable.navbar_gesture_guid_left_right_back_selected, new int[]{R.string.guesture_operation_recent, R.string.guesture_operation_home, R.string.guesture_operation_back}, false);
        this.mGestureGuideData.put(itemInfo3.mKey, itemInfo3);
        GestureGuideCombinationPreference.ItemInfo itemInfo4 = new GestureGuideCombinationPreference.ItemInfo(NavigationBarSettingsFragment.KEY_GESTURE_UP_COMBINATION_LEFT_BACK, R.string.western_europe_guesture_mode_left_back, (!z2 && z) ? R.drawable.navbar_gesture_guid_left_right_back_selected_accessible : R.drawable.navbar_gesture_guid_left_right_back_selected, new int[]{R.string.guesture_operation_back, R.string.guesture_operation_home, R.string.guesture_operation_recent}, false);
        this.mGestureGuideData.put(itemInfo4.mKey, itemInfo4);
    }

    public void setGestureUpCombination(int i) {
        boolean z;
        boolean z2;
        LogUtil.internal(LogUtil.TAG_NAVBAR, "MoreNavigationModeSettingFragment", "setGestureUpCombination, gestureKeysMode:" + i);
        boolean z3 = false;
        boolean z4 = true;
        if (i != 0) {
            if (i != 1) {
                if (i == 2) {
                    z = false;
                    z2 = false;
                    z3 = true;
                } else if (i != 3) {
                    z4 = false;
                    z = false;
                } else {
                    z2 = false;
                    z = true;
                }
                z4 = z2;
            } else {
                z = false;
            }
            z2 = z;
        } else {
            z = false;
            z2 = true;
            z4 = false;
        }
        GestureGuideCombinationPreference gestureGuideCombinationPreference = this.mGestureUpCombinationBothBackMark;
        if (gestureGuideCombinationPreference != null) {
            gestureGuideCombinationPreference.setChecked(z3);
        }
        GestureGuideCombinationPreference gestureGuideCombinationPreference2 = this.mGestureUpCombinationOnlyHomeMark;
        if (gestureGuideCombinationPreference2 != null) {
            gestureGuideCombinationPreference2.setChecked(z4);
        }
        GestureGuideCombinationPreference gestureGuideCombinationPreference3 = this.mGestureUpCombinationLeftBackMark;
        if (gestureGuideCombinationPreference3 != null) {
            gestureGuideCombinationPreference3.setChecked(z);
        }
        GestureGuideCombinationPreference gestureGuideCombinationPreference4 = this.mGestureUpCombinationRightBackMark;
        if (gestureGuideCombinationPreference4 != null) {
            gestureGuideCombinationPreference4.setChecked(z2);
        }
        NavBarSettingsValueProxy.setSwipeUpGestureKeysMode(getContext(), i);
    }

    private void onUpdateGestureUpGroup() {
        LogUtil.internal(LogUtil.TAG_NAVBAR, "MoreNavigationModeSettingFragment", "onUpdateGestureUpGroup");
        if (TalkbackObserver.isTalkbackEnabled(this.mContext)) {
            this.mNavTypeGestureUpMark.setChecked(false);
            changeGestureUpGroupVisible(false);
            showTalkbackWarningDialog(1);
            return;
        }
        this.mNavTypeGestureUpMark.setChecked(true);
        NavBarSettingsValueProxy.setNavState(getContext(), 2);
        changeGestureUpGroupVisible(true);
        setGestureUpCombination(NavBarSettingsValueProxy.getSwipeUpGestureKeysMode(getContext()));
        if (this.mGestureUpMistouchPrevention != null) {
            this.mGestureUpMistouchPrevention.setChecked(1 == NavBarSettingsValueProxy.getSwipeUpGestureMistouchPreventionEnable(getContext()));
        }
        if (this.mGestureUpHideGuideBar != null) {
            this.mGestureUpHideGuideBar.setChecked(NavBarSettingsValueProxy.getSwipeUpGestureBarType(getContext()) == 1);
        }
        if (this.mGestureUpFollowScreenRotation != null) {
            boolean z = NavBarSettingsValueProxy.getSwipeUpGestureFollowScreenRotationType(getContext()) == 1;
            this.mGestureUpFollowScreenRotation.setChecked(z);
            ColorSwitchPreference colorSwitchPreference = this.mGestureUpMistouchPrevention;
            if (colorSwitchPreference != null) {
                colorSwitchPreference.setVisible(z);
            }
        }
    }

    public void changeGestureUpGroupVisible(boolean z) {
        ColorPreferenceCategory colorPreferenceCategory;
        ColorPreferenceCategory colorPreferenceCategory2;
        ColorPreferenceCategory colorPreferenceCategory3;
        LogUtil.internal(LogUtil.TAG_NAVBAR, "MoreNavigationModeSettingFragment", "changeGestureUpGroupVisible, isVisible:" + z);
        PreferenceScreen preferenceScreen = this.mPreferenceScreen;
        if (preferenceScreen == null) {
            return;
        }
        if (z) {
            if (preferenceScreen.findPreference(NavigationBarSettingsFragment.KEY_GESTURE_UP_COMBINATION_PREF) == null && (colorPreferenceCategory3 = this.mGestureUpCombinationPref) != null) {
                this.mPreferenceScreen.addPreference(colorPreferenceCategory3);
            }
            if (this.mPreferenceScreen.findPreference(NavigationBarSettingsFragment.KEY_GESTURE_UP_COMPONENT_PREF) == null && (colorPreferenceCategory2 = this.mGestureUpComponentPref) != null) {
                this.mPreferenceScreen.addPreference(colorPreferenceCategory2);
            }
            ColorPreferenceCategory colorPreferenceCategory4 = this.mGestureUpCombinationPref;
            if (colorPreferenceCategory4 != null && colorPreferenceCategory4.findPreference(NavigationBarSettingsFragment.KEY_GESTURE_UP_COMBINATION_ONLY_HOME) != null) {
                this.mGestureUpCombinationPref.removePreference(this.mGestureUpCombinationOnlyHomeMark);
            }
        } else {
            if (preferenceScreen.findPreference(NavigationBarSettingsFragment.KEY_GESTURE_UP_COMBINATION_PREF) != null && (colorPreferenceCategory = this.mGestureUpCombinationPref) != null) {
                this.mPreferenceScreen.removePreference(colorPreferenceCategory);
            }
            if (this.mPreferenceScreen.findPreference(NavigationBarSettingsFragment.KEY_GESTURE_UP_COMPONENT_PREF) != null) {
                this.mPreferenceScreen.removePreference(this.mGestureUpComponentPref);
            }
        }
        if (NavBarFeatureOption.isGestureNavigationDisable() && this.mPreferenceScreen.findPreference(NavigationBarSettingsFragment.KEY_NAV_TYPE_PREF) != null) {
            this.mPreferenceScreen.removePreference(this.mNavTypePref);
        }
        if (this.mPreferenceScreen.findPreference(NavigationBarSettingsFragment.KEY_DIVIDER_END) == null) {
            this.mPreferenceScreen.addPreference(this.mScreenEndDivider);
        }
    }

    @Override // androidx.preference.PreferenceFragmentCompat, androidx.preference.PreferenceManager.OnPreferenceTreeClickListener
    public boolean onPreferenceTreeClick(Preference preference) {
        String key = preference.getKey();
        LogUtil.normal(LogUtil.TAG_NAVBAR, "MoreNavigationModeSettingFragment", "onPreferenceTreeClick key:" + key);
        if (((key.hashCode() == 1453878522 && key.equals(NavigationBarSettingsFragment.KEY_NAV_TYPE_GESTURE_UP)) ? (byte) 0 : (byte) -1) == 0) {
            if (NavBarSettingsValueProxy.getNavType(this.mContext) != 1) {
                onUpdateGestureUpGroup();
                stopLockTaskMode();
            } else {
                this.mNavTypeGestureUpMark.setChecked(true);
            }
            return true;
        }
        return super.onPreferenceTreeClick(preference);
    }

    private void stopLockTaskMode() {
        LogUtil.internal(LogUtil.TAG_NAVBAR, "MoreNavigationModeSettingFragment", "stopLockTaskMode");
        if (CommonSettingsValueProxy.getLockTaskModeState(getContext()) == 1) {
            CommonSettingsValueProxy.setLockTaskModeState(getContext(), 0);
            LockTaskModeObserver.getInstance().stopLockTaskMode();
        }
    }

    private void showTalkbackWarningDialog(int i) {
        LogUtil.internal(LogUtil.TAG_NAVBAR, "MoreNavigationModeSettingFragment", "showTalkbackWarningDialog, targetNavMode:" + i);
        if (this.mIsDialogShowing) {
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(this.mContext);
        builder.setTitle(i != 2 ? R.string.navigation_talkback_warnning_dialog_title_gesture_up : R.string.navigation_talkback_warnning_dialog_title_gesture_side);
        builder.setPositiveButton((CharSequence) this.mContext.getString(R.string.navigation_talkback_warnning_dialog_positive_button), (DialogInterface.OnClickListener) null);
        AlertDialog alertDialogCreate = builder.create();
        Window window = alertDialogCreate.getWindow();
        alertDialogCreate.setCancelable(false);
        if (window != null) {
            window.setType(2038);
            WindowManager.LayoutParams attributes = window.getAttributes();
            WindowManagerNative.LayoutParamsNative.setHomeAndMenuKeyState(attributes, WindowManagerNative.LayoutParamsNative.IGNORE_HOME_MENU_KEY);
            window.setAttributes(attributes);
        }
        alertDialogCreate.setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.coloros.systemui.navbar.settings.-$$Lambda$MoreNavigationModeSettingFragment$Sx86c_zhimQHlw0nhyfv4CM1FWE
            @Override // android.content.DialogInterface.OnCancelListener
            public final void onCancel(DialogInterface dialogInterface) {
                this.f$0.lambda$showTalkbackWarningDialog$3$MoreNavigationModeSettingFragment(dialogInterface);
            }
        });
        alertDialogCreate.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.coloros.systemui.navbar.settings.-$$Lambda$MoreNavigationModeSettingFragment$CxF9JbBu68uHfLLc9TYY7atGNWk
            @Override // android.content.DialogInterface.OnDismissListener
            public final void onDismiss(DialogInterface dialogInterface) {
                this.f$0.lambda$showTalkbackWarningDialog$4$MoreNavigationModeSettingFragment(dialogInterface);
            }
        });
        this.mIsDialogShowing = true;
        alertDialogCreate.show();
    }

    public /* synthetic */ void lambda$showTalkbackWarningDialog$3$MoreNavigationModeSettingFragment(DialogInterface dialogInterface) {
        this.mIsDialogShowing = false;
    }

    public /* synthetic */ void lambda$showTalkbackWarningDialog$4$MoreNavigationModeSettingFragment(DialogInterface dialogInterface) {
        this.mIsDialogShowing = false;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:17:0x004d  */
    @Override // com.coloros.systemui.navbar.settings.GestureGuideCombinationPreference.OnGestureModeChangeListener
    public void onGestureModeChange(String str) {
        byte b;
        LogUtil.internal(LogUtil.TAG_NAVBAR, "MoreNavigationModeSettingFragment", "onGestureModeChange key:" + str);
        switch (str) {
            case "gesture_up_combination_both_back_key":
                b = 0;
                break;
            case "gesture_up_combination_right_back_key":
                b = 3;
                break;
            case "gesture_up_combination_only_home_key":
                b = 1;
                break;
            case "gesture_up_combination_left_back_key":
                b = 2;
                break;
            default:
                b = -1;
                break;
        }
        if (b == 0) {
            setGestureUpCombination(2);
            return;
        }
        if (b == 1) {
            setGestureUpCombination(1);
        } else if (b == 2) {
            setGestureUpCombination(3);
        } else {
            if (b != 3) {
                return;
            }
            setGestureUpCombination(0);
        }
    }

    @Override // com.coloros.systemui.common.settings.others.ColorSettingsHighlightableFragment, androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
        LogUtil.normal(LogUtil.TAG_NAVBAR, "MoreNavigationModeSettingFragment", "onResume");
        updatePreferenceView();
    }

    private void updatePreferenceView() {
        int navType = NavBarSettingsValueProxy.getNavType(getContext());
        LogUtil.internal(LogUtil.TAG_NAVBAR, "MoreNavigationModeSettingFragment", "updatePreferenceView, navType:" + navType);
        if (navType == 1) {
            onUpdateGestureUpGroup();
        } else {
            this.mNavTypeGestureUpMark.setChecked(false);
            changeGestureUpGroupVisible(false);
        }
    }
}
