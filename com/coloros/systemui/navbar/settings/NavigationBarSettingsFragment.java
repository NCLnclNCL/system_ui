package com.coloros.systemui.navbar.settings;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.preference.Preference;
import androidx.preference.PreferenceScreen;
import androidx.preference.SwitchPreference;
import color.support.v7.app.AlertDialog;
import com.android.systemui.R;
import com.color.compat.view.WindowManagerNative;
import com.color.support.preference.ColorJumpPreference;
import com.color.support.preference.ColorMarkPreference;
import com.color.support.preference.ColorPreferenceCategory;
import com.color.support.preference.ColorSwitchPreference;
import com.coloros.common.feature.FeatureOption;
import com.coloros.common.feature.RealmeFeatureOption;
import com.coloros.common.util.LogUtil;
import com.coloros.systemui.common.navbar.feature.NavBarFeatureOption;
import com.coloros.systemui.common.observer.LockTaskModeObserver;
import com.coloros.systemui.common.observer.TalkbackObserver;
import com.coloros.systemui.common.settings.BaseSettingsFragment;
import com.coloros.systemui.common.settings.others.ThemeBundleUtils;
import com.coloros.systemui.common.settingsfeature.SettingsFeatureProxyManager;
import com.coloros.systemui.common.settingsvalue.CommonSettingsValueProxy;
import com.coloros.systemui.common.settingsvalue.NavBarSettingsValueProxy;
import com.coloros.systemui.common.settingsvalue.SingleHandGesture;
import com.coloros.systemui.navbar.proxy.NavBarSettingsFeatureProxy;
import com.coloros.systemui.navbar.utils.NavBarDataCommon;
import java.util.HashMap;

/* JADX INFO: loaded from: classes2.dex */
public class NavigationBarSettingsFragment extends BaseSettingsFragment implements GestureGuideCombinationPreference.OnGestureModeChangeListener {
    public static final String KEY_DIVIDER_END = "end_divider_key";
    public static final String KEY_GESTURE_SIDE_CAROUSEL = "gesture_side_carousel_key";
    public static final String KEY_GESTURE_SIDE_CAROUSEL_PREF = "gesture_side_carousel_pref_key";
    public static final String KEY_GESTURE_SIDE_COMPONENT_PREF = "gesture_side_component_pref_key";
    public static final String KEY_GESTURE_SIDE_ENABLE_BACK_VIBRATE = "gesture_side_enable_back_vibrate";
    public static final String KEY_GESTURE_SIDE_ENABLE_SWITCH_APP = "gesture_side_enable_switch_app_key";
    public static final String KEY_GESTURE_SIDE_HIDE_GUIDE_BAR = "gesture_side_hide_guide_bar_key";
    public static final String KEY_GESTURE_SIDE_MISTOUCH_PREVENTION = "gesture_side_mistouch_prevention_key";
    public static final String KEY_GESTURE_UP_COMBINATION_BOTH_BACK = "gesture_up_combination_both_back_key";
    public static final String KEY_GESTURE_UP_COMBINATION_LEFT_BACK = "gesture_up_combination_left_back_key";
    public static final String KEY_GESTURE_UP_COMBINATION_ONLY_HOME = "gesture_up_combination_only_home_key";
    public static final String KEY_GESTURE_UP_COMBINATION_PREF = "gesture_up_combination_pref_key";
    public static final String KEY_GESTURE_UP_COMBINATION_RIGHT_BACK = "gesture_up_combination_right_back_key";
    public static final String KEY_GESTURE_UP_COMPONENT_PREF = "gesture_up_component_pref_key";
    public static final String KEY_GESTURE_UP_FOLLOW_SCREEN_ROTATION = "gesture_up_follow_screen_rotation";
    public static final String KEY_GESTURE_UP_HIDE_GUIDE_BAR = "gesture_up_hide_guide_bar_key";
    public static final String KEY_GESTURE_UP_MISTOUCH_PREVENTION = "gesture_up_mistouch_prevention_key";
    public static final String KEY_NAV_TYPE_GESTURE_SIDE = "nav_type_gesture_side_key";
    public static final String KEY_NAV_TYPE_GESTURE_UP = "nav_type_gesture_up_key";
    public static final String KEY_NAV_TYPE_MORE = "nav_type_more_key";
    public static final String KEY_NAV_TYPE_PREF = "nav_type_pref_key";
    public static final String KEY_NAV_TYPE_VIRTUAL_KEY = "nav_type_nav_virtual_key";
    public static final String KEY_SCREEN = "nav_bar_screen_pref_key";
    public static final String KEY_SINGLEHAND_ENABLE_KEY = "singlehand_enable_switch_app_key";
    public static final String KEY_SINGLEHAND_SCREEN_KEY = "singlehand_pref_key";
    public static final String KEY_VIRTUAL_KEY_COMBINATION_ORIGINAL_GESTURE_LEFT = "virtual_key_combination_original_gesture_left_key";
    public static final String KEY_VIRTUAL_KEY_COMBINATION_ORIGINAL_GESTURE_RIGHT = "virtual_key_combination_original_gesture_right_key";
    public static final String KEY_VIRTUAL_KEY_COMBINATION_PREF = "virtual_key_combination_pref_key";
    public static final String KEY_VIRTUAL_KEY_COMBINATION_RECENT_LEFT_OF_HOME = "virtual_key_combination_recent_left_key";
    public static final String KEY_VIRTUAL_KEY_COMBINATION_RECENT_RIGHT_OF_HOME = "virtual_key_combination_recent_right_key";
    public static final String KEY_VIRTUAL_KEY_COMPONENT_PREF = "virtual_key_component_pref_key";
    public static final String KEY_VIRTUAL_KEY_HIDE_VIRTUAL_KEY = "virtual_key_hide_virtual_key_key";
    public static final String TAG = "NavigationBarSettingsFragment";
    private Context mContext;
    private HashMap<String, GestureGuideCombinationPreference.ItemInfo> mGestureGuideData;
    private GestureCarouselPreference mGestureSideCarousel;
    private ColorPreferenceCategory mGestureSideCarouselPref;
    private ColorPreferenceCategory mGestureSideComponentPref;
    private ColorSwitchPreference mGestureSideEnableBackVibrate;
    private ColorSwitchPreference mGestureSideEnableSwitchApp;
    private ColorSwitchPreference mGestureSideHideGuideBar;
    private ColorSwitchPreference mGestureSideMistouchPrevention;
    private GestureGuideCombinationPreference mGestureUpCombinationBothBackMark;
    private GestureGuideCombinationPreference mGestureUpCombinationLeftBackMark;
    private GestureGuideCombinationPreference mGestureUpCombinationOnlyHomeMark;
    private ColorPreferenceCategory mGestureUpCombinationPref;
    private GestureGuideCombinationPreference mGestureUpCombinationRightBackMark;
    private ColorPreferenceCategory mGestureUpComponentPref;
    private ColorSwitchPreference mGestureUpFollowScreenRotation;
    private ColorSwitchPreference mGestureUpHideGuideBar;
    private ColorSwitchPreference mGestureUpMistouchPrevention;
    private ColorJumpPreference mNavMoreModePreference;
    private ColorMarkPreference mNavTypeGestureSideMark;
    private ColorMarkPreference mNavTypeGestureUpMark;
    private ColorPreferenceCategory mNavTypePref;
    private ColorMarkPreference mNavTypeVirtualKeyMark;
    private PreferenceScreen mPreferenceScreen;
    private ColorPreferenceCategory mScreenEndDivider;
    private ColorSwitchPreference mSingleHandEnableSwitch;
    private ColorPreferenceCategory mSingleHandScreen;
    private VirtualKeyCombinationPreference mVirtualKeyCombinationOriginalGestureLeft;
    private VirtualKeyCombinationPreference mVirtualKeyCombinationOriginalGestureRight;
    private ColorPreferenceCategory mVirtualKeyCombinationPref;
    private VirtualKeyCombinationPreference mVirtualKeyCombinationRecentLeftOfHome;
    private VirtualKeyCombinationPreference mVirtualKeyCombinationRecentRightOfHome;
    private ColorPreferenceCategory mVirtualKeyComponentPref;
    private ColorSwitchPreference mVirtualKeyHideVirtualKey;
    private boolean mIsDialogShowing = false;
    private BroadcastReceiver mReceiver = new BroadcastReceiver() { // from class: com.coloros.systemui.navbar.settings.NavigationBarSettingsFragment.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (TalkbackObserver.ACTION_TALKBACK_SWITCH_CHAGNED.equals(intent.getAction())) {
                boolean booleanExtra = intent.getBooleanExtra(TalkbackObserver.EXTRA_TALKBACK_ENABLED, false);
                LogUtil.internal(LogUtil.TAG_NAVBAR, NavigationBarSettingsFragment.TAG, "onReceive, talkback enabled=" + booleanExtra);
                if (booleanExtra) {
                    NavigationBarSettingsFragment.this.updatePreferenceView();
                }
            }
        }
    };

    public static NavigationBarSettingsFragment newInstance() {
        Bundle bundle = new Bundle();
        NavigationBarSettingsFragment navigationBarSettingsFragment = new NavigationBarSettingsFragment();
        navigationBarSettingsFragment.setArguments(bundle);
        return navigationBarSettingsFragment;
    }

    @Override // com.coloros.systemui.common.settings.BaseSettingsFragment, com.coloros.systemui.common.settings.others.ColorSettingsHighlightableFragment, androidx.preference.PreferenceFragmentCompat, androidx.fragment.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "onCreate");
        this.mContext = getActivity();
        addPreferencesFromResource(R.xml.navbar_navigation_bar_settings_main);
        initGestureGuideData();
        initPreferenceView();
        updatePreferenceView();
        SettingsFeatureProxyManager settingsFeatureProxyManager = SettingsFeatureProxyManager.getInstance();
        Context context = this.mContext;
        settingsFeatureProxyManager.deleteMsg(context, NavBarSettingsFeatureProxy.MSG_ID, context.getPackageName());
    }

    @Override // com.coloros.systemui.common.settings.BaseSettingsFragment, com.color.support.preference.ColorPreferenceFragment, androidx.preference.PreferenceFragmentCompat, androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, @Nullable ViewGroup viewGroup, @Nullable Bundle bundle) {
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "onCreateView");
        LocalBroadcastManager.getInstance(this.mContext).registerReceiver(this.mReceiver, new IntentFilter(TalkbackObserver.ACTION_TALKBACK_SWITCH_CHAGNED));
        return super.onCreateView(layoutInflater, viewGroup, bundle);
    }

    @Override // androidx.preference.PreferenceFragmentCompat, androidx.fragment.app.Fragment
    public void onDestroyView() {
        super.onDestroyView();
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "onDestroyView");
        GestureCarouselPreference gestureCarouselPreference = this.mGestureSideCarousel;
        if (gestureCarouselPreference != null) {
            gestureCarouselPreference.stopAnimation();
        }
        LocalBroadcastManager.getInstance(this.mContext).unregisterReceiver(this.mReceiver);
    }

    @Override // com.coloros.systemui.common.settings.others.ColorSettingsHighlightableFragment, androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "onResume");
        updatePreferenceView();
        updateMoreNavModeTips();
    }

    @Override // com.coloros.systemui.common.settings.BaseSettingsFragment
    protected String getTitle() {
        return getString(R.string.oppo_navigation_bar_settings_title);
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:26:0x0073  */
    @Override // androidx.preference.PreferenceFragmentCompat, androidx.preference.PreferenceManager.OnPreferenceTreeClickListener
    public boolean onPreferenceTreeClick(Preference preference) {
        String key = preference.getKey();
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "onPreferenceTreeClick key:" + key);
        switch (key) {
            case "virtual_key_combination_recent_left_key":
                if (NavBarSettingsValueProxy.getVirtualKeyCombinationType(this.mContext) != 0) {
                    setVirtualKeyCombination(0);
                }
                return true;
            case "virtual_key_combination_recent_right_key":
                if (NavBarSettingsValueProxy.getVirtualKeyCombinationType(this.mContext) != 1) {
                    setVirtualKeyCombination(1);
                }
                return true;
            case "virtual_key_combination_original_gesture_left_key":
                if (NavBarSettingsValueProxy.getVirtualKeyCombinationType(this.mContext) != 2) {
                    setVirtualKeyCombination(2);
                }
                return true;
            case "virtual_key_combination_original_gesture_right_key":
                if (NavBarSettingsValueProxy.getVirtualKeyCombinationType(this.mContext) != 3) {
                    setVirtualKeyCombination(3);
                }
                return true;
            case "nav_type_nav_virtual_key":
                if (NavBarSettingsValueProxy.getNavType(this.mContext) != 0) {
                    onUpdateVirtualKeyGroup();
                } else {
                    this.mNavTypeVirtualKeyMark.setChecked(true);
                }
                updateMoreNavModeTips();
                return true;
            case "nav_type_gesture_up_key":
                if (NavBarSettingsValueProxy.getNavType(this.mContext) != 1) {
                    onUpdateGestureUpGroup();
                    stopLockTaskMode();
                } else {
                    this.mNavTypeGestureUpMark.setChecked(true);
                }
                updateMoreNavModeTips();
                return true;
            case "nav_type_gesture_side_key":
                if (NavBarSettingsValueProxy.getNavType(this.mContext) != 2) {
                    onUpdateGestureSideGroup();
                    stopLockTaskMode();
                } else {
                    this.mNavTypeGestureSideMark.setChecked(true);
                }
                updateMoreNavModeTips();
                return true;
            default:
                return super.onPreferenceTreeClick(preference);
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:17:0x004d  */
    @Override // com.coloros.systemui.navbar.settings.GestureGuideCombinationPreference.OnGestureModeChangeListener
    public void onGestureModeChange(String str) {
        byte b;
        LogUtil.internal(LogUtil.TAG_NAVBAR, TAG, "onGestureModeChange key:" + str);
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

    private void initGestureGuideData() {
        LogUtil.internal(LogUtil.TAG_NAVBAR, TAG, "initGestureGuideData");
        this.mGestureGuideData = new HashMap<>();
        boolean z = CommonSettingsValueProxy.getAccessibleColorSettingOnState(this.mContext) == 1;
        boolean z2 = 32 == (getContext().getResources().getConfiguration().uiMode & 48);
        int i = R.drawable.navbar_gesture_guid_both_back_selected;
        if (!z2 && z) {
            i = R.drawable.navbar_gesture_guid_both_back_selected_accessible;
        }
        GestureGuideCombinationPreference.ItemInfo itemInfo = new GestureGuideCombinationPreference.ItemInfo(KEY_GESTURE_UP_COMBINATION_BOTH_BACK, R.string.guesture_mode_both_back, i, new int[]{R.string.guesture_operation_back, R.string.guesture_operation_home, R.string.guesture_operation_recent2}, false);
        this.mGestureGuideData.put(itemInfo.mKey, itemInfo);
        int i2 = R.drawable.navbar_gesture_guid_home_back_selected;
        if (!z2 && z) {
            i2 = R.drawable.navbar_gesture_guid_home_back_selected_accessible;
        }
        GestureGuideCombinationPreference.ItemInfo itemInfo2 = new GestureGuideCombinationPreference.ItemInfo(KEY_GESTURE_UP_COMBINATION_ONLY_HOME, R.string.guesture_mode_home_back, i2, new int[]{R.string.guesture_operation_home, R.string.guesture_operation_recent2}, false);
        this.mGestureGuideData.put(itemInfo2.mKey, itemInfo2);
        GestureGuideCombinationPreference.ItemInfo itemInfo3 = new GestureGuideCombinationPreference.ItemInfo(KEY_GESTURE_UP_COMBINATION_RIGHT_BACK, R.string.western_europe_guesture_mode_right_back, (!z2 && z) ? R.drawable.navbar_gesture_guid_left_right_back_selected_accessible : R.drawable.navbar_gesture_guid_left_right_back_selected, new int[]{R.string.guesture_operation_recent, R.string.guesture_operation_home, R.string.guesture_operation_back}, false);
        this.mGestureGuideData.put(itemInfo3.mKey, itemInfo3);
        GestureGuideCombinationPreference.ItemInfo itemInfo4 = new GestureGuideCombinationPreference.ItemInfo(KEY_GESTURE_UP_COMBINATION_LEFT_BACK, R.string.western_europe_guesture_mode_left_back, (!z2 && z) ? R.drawable.navbar_gesture_guid_left_right_back_selected_accessible : R.drawable.navbar_gesture_guid_left_right_back_selected, new int[]{R.string.guesture_operation_back, R.string.guesture_operation_home, R.string.guesture_operation_recent}, false);
        this.mGestureGuideData.put(itemInfo4.mKey, itemInfo4);
    }

    private void initPreferenceView() {
        ColorPreferenceCategory colorPreferenceCategory;
        LogUtil.internal(LogUtil.TAG_NAVBAR, TAG, "initPreferenceView");
        boolean navSettingBackgroundWhite = ThemeBundleUtils.getNavSettingBackgroundWhite();
        this.mPreferenceScreen = (PreferenceScreen) findPreference(KEY_SCREEN);
        this.mNavTypePref = (ColorPreferenceCategory) findPreference(KEY_NAV_TYPE_PREF);
        this.mNavTypeGestureSideMark = (ColorMarkPreference) findPreference(KEY_NAV_TYPE_GESTURE_SIDE);
        this.mNavTypeGestureSideMark.setShowDivider(false);
        this.mNavTypeGestureUpMark = (ColorMarkPreference) findPreference(KEY_NAV_TYPE_GESTURE_UP);
        this.mNavTypeGestureUpMark.setShowDivider(false);
        this.mNavTypeVirtualKeyMark = (ColorMarkPreference) findPreference(KEY_NAV_TYPE_VIRTUAL_KEY);
        this.mNavTypeVirtualKeyMark.setShowDivider(false);
        this.mNavMoreModePreference = (ColorJumpPreference) findPreference(KEY_NAV_TYPE_MORE);
        this.mNavMoreModePreference.setIntent(new Intent(getActivity(), (Class<?>) MoreNavigationModeSettingActivity.class));
        this.mSingleHandEnableSwitch = (ColorSwitchPreference) findPreference("singlehand_enable_switch_app_key");
        this.mSingleHandScreen = (ColorPreferenceCategory) findPreference(KEY_SINGLEHAND_SCREEN_KEY);
        if (RealmeFeatureOption.isRealme()) {
            this.mSingleHandEnableSwitch.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.coloros.systemui.navbar.settings.-$$Lambda$NavigationBarSettingsFragment$2xTZ1HTka-KYgifMNdqFHNNly9g
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public final boolean onPreferenceChange(Preference preference, Object obj) {
                    return this.f$0.lambda$initPreferenceView$0$NavigationBarSettingsFragment(preference, obj);
                }
            });
            this.mSingleHandEnableSwitch.setChecked(SingleHandGesture.getSettingEnable(getContext()));
        } else {
            this.mPreferenceScreen.removePreference(this.mSingleHandScreen);
        }
        this.mGestureSideCarouselPref = (ColorPreferenceCategory) findPreference(KEY_GESTURE_SIDE_CAROUSEL_PREF);
        this.mGestureSideCarousel = (GestureCarouselPreference) findPreference(KEY_GESTURE_SIDE_CAROUSEL);
        this.mGestureSideComponentPref = (ColorPreferenceCategory) findPreference(KEY_GESTURE_SIDE_COMPONENT_PREF);
        this.mGestureSideMistouchPrevention = (ColorSwitchPreference) findPreference(KEY_GESTURE_SIDE_MISTOUCH_PREVENTION);
        this.mGestureSideMistouchPrevention.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.coloros.systemui.navbar.settings.-$$Lambda$NavigationBarSettingsFragment$iPoPOPhXvJ49TmM0aeRITe28TRQ
            @Override // androidx.preference.Preference.OnPreferenceChangeListener
            public final boolean onPreferenceChange(Preference preference, Object obj) {
                return this.f$0.lambda$initPreferenceView$1$NavigationBarSettingsFragment(preference, obj);
            }
        });
        this.mGestureSideHideGuideBar = (ColorSwitchPreference) findPreference(KEY_GESTURE_SIDE_HIDE_GUIDE_BAR);
        this.mGestureSideHideGuideBar.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.coloros.systemui.navbar.settings.-$$Lambda$NavigationBarSettingsFragment$gmt8Li0PNo-qOmc8PFckWmsyGz8
            @Override // androidx.preference.Preference.OnPreferenceChangeListener
            public final boolean onPreferenceChange(Preference preference, Object obj) {
                return this.f$0.lambda$initPreferenceView$2$NavigationBarSettingsFragment(preference, obj);
            }
        });
        this.mGestureSideHideGuideBar.setChecked(NavBarSettingsValueProxy.getSwipeSideGestureBarType(this.mContext) == 1);
        this.mGestureSideEnableSwitchApp = (ColorSwitchPreference) findPreference(KEY_GESTURE_SIDE_ENABLE_SWITCH_APP);
        this.mGestureSideEnableSwitchApp.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.coloros.systemui.navbar.settings.-$$Lambda$NavigationBarSettingsFragment$jVA_xnp2yHXl9H_LOH8HUjiBN4w
            @Override // androidx.preference.Preference.OnPreferenceChangeListener
            public final boolean onPreferenceChange(Preference preference, Object obj) {
                return this.f$0.lambda$initPreferenceView$3$NavigationBarSettingsFragment(preference, obj);
            }
        });
        this.mGestureSideEnableSwitchApp.setChecked(NavBarSettingsValueProxy.getSwipeSideEnableSwitchApp(this.mContext) == 1);
        this.mGestureSideEnableBackVibrate = (ColorSwitchPreference) findPreference(KEY_GESTURE_SIDE_ENABLE_BACK_VIBRATE);
        this.mGestureSideEnableBackVibrate.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.coloros.systemui.navbar.settings.-$$Lambda$NavigationBarSettingsFragment$qmFw9B23qY_j3yv61Rm3LVFDOBM
            @Override // androidx.preference.Preference.OnPreferenceChangeListener
            public final boolean onPreferenceChange(Preference preference, Object obj) {
                return this.f$0.lambda$initPreferenceView$4$NavigationBarSettingsFragment(preference, obj);
            }
        });
        this.mGestureSideEnableBackVibrate.setChecked(NavBarSettingsValueProxy.getSwipeSideEnableBackVibrate(this.mContext) == 1);
        if (CommonSettingsValueProxy.getHapticFeedbackState(this.mContext) == 0) {
            this.mGestureSideEnableBackVibrate.setVisible(false);
        }
        this.mGestureUpCombinationPref = (ColorPreferenceCategory) findPreference(KEY_GESTURE_UP_COMBINATION_PREF);
        if (FeatureOption.isGestureUpMore() && (colorPreferenceCategory = this.mGestureUpCombinationPref) != null) {
            colorPreferenceCategory.setTitle(R.string.guesture_operation_pref);
        }
        this.mGestureUpCombinationBothBackMark = (GestureGuideCombinationPreference) findPreference(KEY_GESTURE_UP_COMBINATION_BOTH_BACK);
        GestureGuideCombinationPreference gestureGuideCombinationPreference = this.mGestureUpCombinationBothBackMark;
        gestureGuideCombinationPreference.setData(this.mGestureGuideData.get(gestureGuideCombinationPreference.getKey()), this);
        this.mGestureUpCombinationOnlyHomeMark = (GestureGuideCombinationPreference) findPreference(KEY_GESTURE_UP_COMBINATION_ONLY_HOME);
        GestureGuideCombinationPreference gestureGuideCombinationPreference2 = this.mGestureUpCombinationOnlyHomeMark;
        gestureGuideCombinationPreference2.setData(this.mGestureGuideData.get(gestureGuideCombinationPreference2.getKey()), this);
        this.mGestureUpCombinationRightBackMark = (GestureGuideCombinationPreference) findPreference(KEY_GESTURE_UP_COMBINATION_RIGHT_BACK);
        GestureGuideCombinationPreference gestureGuideCombinationPreference3 = this.mGestureUpCombinationRightBackMark;
        gestureGuideCombinationPreference3.setData(this.mGestureGuideData.get(gestureGuideCombinationPreference3.getKey()), this);
        this.mGestureUpCombinationLeftBackMark = (GestureGuideCombinationPreference) findPreference(KEY_GESTURE_UP_COMBINATION_LEFT_BACK);
        GestureGuideCombinationPreference gestureGuideCombinationPreference4 = this.mGestureUpCombinationLeftBackMark;
        gestureGuideCombinationPreference4.setData(this.mGestureGuideData.get(gestureGuideCombinationPreference4.getKey()), this);
        this.mGestureUpComponentPref = (ColorPreferenceCategory) findPreference(KEY_GESTURE_UP_COMPONENT_PREF);
        this.mGestureUpHideGuideBar = (ColorSwitchPreference) findPreference(KEY_GESTURE_UP_HIDE_GUIDE_BAR);
        this.mGestureUpHideGuideBar.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.coloros.systemui.navbar.settings.-$$Lambda$NavigationBarSettingsFragment$QtB1LJITM95FglZDc3qelFdinjw
            @Override // androidx.preference.Preference.OnPreferenceChangeListener
            public final boolean onPreferenceChange(Preference preference, Object obj) {
                return this.f$0.lambda$initPreferenceView$5$NavigationBarSettingsFragment(preference, obj);
            }
        });
        this.mGestureUpMistouchPrevention = (ColorSwitchPreference) findPreference(KEY_GESTURE_UP_MISTOUCH_PREVENTION);
        this.mGestureUpMistouchPrevention.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.coloros.systemui.navbar.settings.-$$Lambda$NavigationBarSettingsFragment$0dgySyDUPS__ZO-FqdCJZm9-Gto
            @Override // androidx.preference.Preference.OnPreferenceChangeListener
            public final boolean onPreferenceChange(Preference preference, Object obj) {
                return this.f$0.lambda$initPreferenceView$6$NavigationBarSettingsFragment(preference, obj);
            }
        });
        this.mGestureUpFollowScreenRotation = (ColorSwitchPreference) findPreference(KEY_GESTURE_UP_FOLLOW_SCREEN_ROTATION);
        this.mGestureUpFollowScreenRotation.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.coloros.systemui.navbar.settings.-$$Lambda$NavigationBarSettingsFragment$ggmOLGw3qo93kqWixigoBqrAe-k
            @Override // androidx.preference.Preference.OnPreferenceChangeListener
            public final boolean onPreferenceChange(Preference preference, Object obj) {
                return this.f$0.lambda$initPreferenceView$7$NavigationBarSettingsFragment(preference, obj);
            }
        });
        if (!FeatureOption.isGestureUpFollowScreenRotation()) {
            this.mGestureUpFollowScreenRotation.setVisible(false);
        }
        if (RealmeFeatureOption.isGestureUpRemoved()) {
            this.mNavTypeGestureUpMark.setVisible(false);
            this.mNavMoreModePreference.setVisible(false);
            ColorPreferenceCategory colorPreferenceCategory2 = this.mGestureUpComponentPref;
            if (colorPreferenceCategory2 != null) {
                colorPreferenceCategory2.setVisible(false);
            }
            ColorPreferenceCategory colorPreferenceCategory3 = this.mGestureUpCombinationPref;
            if (colorPreferenceCategory3 != null) {
                colorPreferenceCategory3.setVisible(false);
            }
        } else if (FeatureOption.isOppoVersionExp()) {
            this.mNavTypeGestureUpMark.setVisible(false);
            ColorPreferenceCategory colorPreferenceCategory4 = this.mGestureUpComponentPref;
            if (colorPreferenceCategory4 != null) {
                colorPreferenceCategory4.setVisible(false);
            }
            ColorPreferenceCategory colorPreferenceCategory5 = this.mGestureUpCombinationPref;
            if (colorPreferenceCategory5 != null) {
                colorPreferenceCategory5.setVisible(false);
            }
        } else {
            this.mNavMoreModePreference.setVisible(false);
        }
        this.mVirtualKeyCombinationPref = (ColorPreferenceCategory) findPreference(KEY_VIRTUAL_KEY_COMBINATION_PREF);
        this.mVirtualKeyCombinationRecentLeftOfHome = (VirtualKeyCombinationPreference) findPreference(KEY_VIRTUAL_KEY_COMBINATION_RECENT_LEFT_OF_HOME);
        this.mVirtualKeyCombinationRecentRightOfHome = (VirtualKeyCombinationPreference) findPreference(KEY_VIRTUAL_KEY_COMBINATION_RECENT_RIGHT_OF_HOME);
        this.mVirtualKeyCombinationOriginalGestureLeft = (VirtualKeyCombinationPreference) findPreference(KEY_VIRTUAL_KEY_COMBINATION_ORIGINAL_GESTURE_LEFT);
        this.mVirtualKeyCombinationOriginalGestureRight = (VirtualKeyCombinationPreference) findPreference(KEY_VIRTUAL_KEY_COMBINATION_ORIGINAL_GESTURE_RIGHT);
        this.mVirtualKeyCombinationRecentLeftOfHome.setShowDivider(false);
        LogUtil.normal(LogUtil.TAG_NAVBAR, TAG, "initPreferenceView isWhite = " + navSettingBackgroundWhite);
        if (navSettingBackgroundWhite) {
            this.mVirtualKeyCombinationRecentRightOfHome.setLeftImageIcon(R.drawable.ic_navbar_back);
            this.mVirtualKeyCombinationRecentRightOfHome.setRightImageIcon(R.drawable.ic_navbar_recent);
            this.mVirtualKeyCombinationRecentRightOfHome.setMiddleImageIcon(R.drawable.ic_navbar_home);
        } else {
            this.mVirtualKeyCombinationRecentRightOfHome.setRightImageIcon(R.drawable.ic_navbar_recent_white);
            this.mVirtualKeyCombinationRecentRightOfHome.setLeftImageIcon(R.drawable.ic_navbar_back_white);
            this.mVirtualKeyCombinationRecentRightOfHome.setMiddleImageIcon(R.drawable.ic_navbar_home_white);
            this.mVirtualKeyCombinationRecentLeftOfHome.setLeftImageIcon(R.drawable.ic_navbar_recent_white);
            this.mVirtualKeyCombinationRecentLeftOfHome.setRightImageIcon(R.drawable.ic_navbar_back_white);
            this.mVirtualKeyCombinationRecentLeftOfHome.setMiddleImageIcon(R.drawable.ic_navbar_home_white);
        }
        this.mVirtualKeyCombinationRecentRightOfHome.setContentDescription(false);
        this.mVirtualKeyCombinationRecentRightOfHome.setShowDivider(false);
        this.mVirtualKeyCombinationOriginalGestureLeft.setHideIcon(0);
        if (navSettingBackgroundWhite) {
            this.mVirtualKeyCombinationOriginalGestureLeft.setMiddleImageIcon(R.drawable.ic_navbar_p_home);
            this.mVirtualKeyCombinationOriginalGestureLeft.setRightImageIcon(R.drawable.ic_navbar_back);
        } else {
            this.mVirtualKeyCombinationOriginalGestureLeft.setMiddleImageIcon(R.drawable.ic_navbar_p_home_white);
            this.mVirtualKeyCombinationOriginalGestureLeft.setRightImageIcon(R.drawable.ic_navbar_back_white);
        }
        this.mVirtualKeyCombinationOriginalGestureLeft.setShowDivider(false);
        this.mVirtualKeyCombinationOriginalGestureRight.setHideIcon(1);
        if (navSettingBackgroundWhite) {
            this.mVirtualKeyCombinationOriginalGestureRight.setMiddleImageIcon(R.drawable.ic_navbar_p_home);
            this.mVirtualKeyCombinationOriginalGestureRight.setLeftImageIcon(R.drawable.ic_navbar_back);
        } else {
            this.mVirtualKeyCombinationOriginalGestureRight.setMiddleImageIcon(R.drawable.ic_navbar_p_home_white);
            this.mVirtualKeyCombinationOriginalGestureRight.setLeftImageIcon(R.drawable.ic_navbar_back_white);
        }
        this.mVirtualKeyCombinationOriginalGestureRight.setShowDivider(false);
        this.mVirtualKeyComponentPref = (ColorPreferenceCategory) findPreference(KEY_VIRTUAL_KEY_COMPONENT_PREF);
        this.mVirtualKeyHideVirtualKey = (ColorSwitchPreference) findPreference(KEY_VIRTUAL_KEY_HIDE_VIRTUAL_KEY);
        this.mVirtualKeyHideVirtualKey.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.coloros.systemui.navbar.settings.-$$Lambda$NavigationBarSettingsFragment$nS8wvPJgZTCXYYEeL6Y56-AdmEM
            @Override // androidx.preference.Preference.OnPreferenceChangeListener
            public final boolean onPreferenceChange(Preference preference, Object obj) {
                return this.f$0.lambda$initPreferenceView$8$NavigationBarSettingsFragment(preference, obj);
            }
        });
        this.mScreenEndDivider = (ColorPreferenceCategory) findPreference(KEY_DIVIDER_END);
    }

    public /* synthetic */ boolean lambda$initPreferenceView$0$NavigationBarSettingsFragment(Preference preference, Object obj) {
        SwitchPreference switchPreference = (SwitchPreference) preference;
        switchPreference.setChecked(SingleHandGesture.setSettingEnable(getContext(), ((Boolean) obj).booleanValue()));
        return false;
    }

    public /* synthetic */ boolean lambda$initPreferenceView$1$NavigationBarSettingsFragment(Preference preference, Object obj) {
        boolean zBooleanValue = ((Boolean) obj).booleanValue();
        ((SwitchPreference) preference).setChecked(zBooleanValue);
        if (zBooleanValue) {
            NavBarSettingsValueProxy.setSwipeSideGestureMistouchPreventionEnable(getContext(), 1);
        } else {
            NavBarSettingsValueProxy.setSwipeSideGestureMistouchPreventionEnable(getContext(), 0);
        }
        return false;
    }

    public /* synthetic */ boolean lambda$initPreferenceView$2$NavigationBarSettingsFragment(Preference preference, Object obj) {
        boolean zBooleanValue = ((Boolean) obj).booleanValue();
        ((SwitchPreference) preference).setChecked(zBooleanValue);
        if (zBooleanValue) {
            NavBarSettingsValueProxy.setSwipeSideGestureBarType(getContext(), 1);
        } else {
            NavBarSettingsValueProxy.setSwipeSideGestureBarType(getContext(), 0);
        }
        return false;
    }

    public /* synthetic */ boolean lambda$initPreferenceView$3$NavigationBarSettingsFragment(Preference preference, Object obj) {
        boolean zBooleanValue = ((Boolean) obj).booleanValue();
        ((SwitchPreference) preference).setChecked(zBooleanValue);
        if (zBooleanValue) {
            NavBarSettingsValueProxy.setSwipeSideEnableSwitchApp(getContext(), 1);
        } else {
            NavBarSettingsValueProxy.setSwipeSideEnableSwitchApp(getContext(), 0);
        }
        return false;
    }

    public /* synthetic */ boolean lambda$initPreferenceView$4$NavigationBarSettingsFragment(Preference preference, Object obj) {
        boolean zBooleanValue = ((Boolean) obj).booleanValue();
        ((SwitchPreference) preference).setChecked(zBooleanValue);
        if (zBooleanValue) {
            NavBarSettingsValueProxy.setSwipeSideEnableBackVibrate(getContext(), 1);
        } else {
            NavBarSettingsValueProxy.setSwipeSideEnableBackVibrate(getContext(), 0);
        }
        return false;
    }

    public /* synthetic */ boolean lambda$initPreferenceView$5$NavigationBarSettingsFragment(Preference preference, Object obj) {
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

    public /* synthetic */ boolean lambda$initPreferenceView$6$NavigationBarSettingsFragment(Preference preference, Object obj) {
        boolean zBooleanValue = ((Boolean) obj).booleanValue();
        ((SwitchPreference) preference).setChecked(zBooleanValue);
        if (zBooleanValue) {
            NavBarSettingsValueProxy.setSwipeUpGestureMistouchPreventionEnable(getContext(), 1);
        } else {
            NavBarSettingsValueProxy.setSwipeUpGestureMistouchPreventionEnable(getContext(), 0);
        }
        return false;
    }

    public /* synthetic */ boolean lambda$initPreferenceView$7$NavigationBarSettingsFragment(Preference preference, Object obj) {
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

    public /* synthetic */ boolean lambda$initPreferenceView$8$NavigationBarSettingsFragment(Preference preference, Object obj) {
        if (!this.mNavTypeVirtualKeyMark.isChecked()) {
            return true;
        }
        boolean zBooleanValue = ((Boolean) obj).booleanValue();
        ((SwitchPreference) preference).setChecked(zBooleanValue);
        if (zBooleanValue) {
            NavBarSettingsValueProxy.setNavState(getContext(), 1);
            NavBarSettingsValueProxy.setVirtualKeyHideEnable(getContext(), 1);
        } else {
            NavBarSettingsValueProxy.setNavState(getContext(), 0);
            NavBarSettingsValueProxy.setVirtualKeyHideEnable(getContext(), 0);
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updatePreferenceView() {
        int navType = NavBarSettingsValueProxy.getNavType(getContext());
        LogUtil.internal(LogUtil.TAG_NAVBAR, TAG, "updatePreferenceView, navType:" + navType);
        if (navType == 0) {
            onUpdateVirtualKeyGroup();
        } else if (navType == 1) {
            onUpdateGestureUpGroup();
        } else {
            if (navType != 2) {
                return;
            }
            onUpdateGestureSideGroup();
        }
    }

    private void updateMoreNavModeTips() {
        if (FeatureOption.isOppoVersionExp()) {
            if (NavBarSettingsValueProxy.getNavType(getContext()) == 1) {
                this.mNavMoreModePreference.setAssignment(getString(R.string.oppo_navigation_gesture_type));
            } else {
                this.mNavMoreModePreference.setAssignment("");
            }
        }
    }

    private void onUpdateGestureSideGroup() {
        LogUtil.internal(LogUtil.TAG_NAVBAR, TAG, "onUpdateGestureSideGroup");
        if (TalkbackObserver.isTalkbackEnabled(this.mContext)) {
            this.mNavTypeGestureSideMark.setChecked(false);
            this.mNavTypeGestureUpMark.setChecked(false);
            this.mNavTypeVirtualKeyMark.setChecked(true);
            showTalkbackWarningDialog(2);
            return;
        }
        this.mNavTypeGestureSideMark.setChecked(true);
        this.mNavTypeGestureUpMark.setChecked(false);
        this.mNavTypeVirtualKeyMark.setChecked(false);
        NavBarSettingsValueProxy.setNavState(getContext(), 3);
        changePreferenceGroup(2);
        if (this.mGestureSideMistouchPrevention != null) {
            this.mGestureSideMistouchPrevention.setChecked(1 == NavBarSettingsValueProxy.getSwipeSideGestureMistouchPreventionEnable(getContext()));
        }
        if (this.mGestureSideHideGuideBar != null) {
            this.mGestureSideHideGuideBar.setChecked(1 == NavBarSettingsValueProxy.getSwipeSideGestureBarType(getContext()));
        }
    }

    private void onUpdateGestureUpGroup() {
        LogUtil.internal(LogUtil.TAG_NAVBAR, TAG, "onUpdateGestureUpGroup");
        if (TalkbackObserver.isTalkbackEnabled(this.mContext)) {
            this.mNavTypeGestureSideMark.setChecked(false);
            this.mNavTypeGestureUpMark.setChecked(false);
            this.mNavTypeVirtualKeyMark.setChecked(true);
            showTalkbackWarningDialog(1);
            return;
        }
        this.mNavTypeGestureSideMark.setChecked(false);
        this.mNavTypeGestureUpMark.setChecked(true);
        this.mNavTypeVirtualKeyMark.setChecked(false);
        NavBarSettingsValueProxy.setNavState(getContext(), 2);
        changePreferenceGroup(1);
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

    private void onUpdateVirtualKeyGroup() {
        LogUtil.internal(LogUtil.TAG_NAVBAR, TAG, "onUpdateVirtualKeyGroup");
        this.mNavTypeGestureSideMark.setChecked(false);
        this.mNavTypeGestureUpMark.setChecked(false);
        this.mNavTypeVirtualKeyMark.setChecked(true);
        if (NavBarSettingsValueProxy.getVirtualKeyHideEnable(getContext()) == 1) {
            this.mVirtualKeyHideVirtualKey.setChecked(true);
            NavBarSettingsValueProxy.setNavState(getContext(), 1);
        } else {
            this.mVirtualKeyHideVirtualKey.setChecked(false);
            NavBarSettingsValueProxy.setNavState(getContext(), 0);
        }
        changePreferenceGroup(0);
        setVirtualKeyCombination(NavBarSettingsValueProxy.getVirtualKeyCombinationType(getContext()));
    }

    private void changePreferenceGroup(int i) {
        LogUtil.internal(LogUtil.TAG_NAVBAR, TAG, "changePreferenceGroup, navMode:" + i);
        if (this.mPreferenceScreen == null) {
            return;
        }
        if (i == 0) {
            changeGestureSideGroup(false);
            changeGestureUpGroup(false);
            changeVirtualKeyGroup(true);
        } else if (i == 1) {
            changeGestureSideGroup(false);
            changeGestureUpGroup(true);
            changeVirtualKeyGroup(false);
        } else if (i == 2) {
            changeGestureSideGroup(true);
            changeGestureUpGroup(false);
            changeVirtualKeyGroup(false);
        }
        if (NavBarFeatureOption.isGestureNavigationDisable() && this.mPreferenceScreen.findPreference(KEY_NAV_TYPE_PREF) != null) {
            this.mPreferenceScreen.removePreference(this.mNavTypePref);
        }
        if (this.mPreferenceScreen.findPreference(KEY_DIVIDER_END) == null) {
            this.mPreferenceScreen.addPreference(this.mScreenEndDivider);
        }
    }

    private void changeGestureSideGroup(boolean z) {
        LogUtil.internal(LogUtil.TAG_NAVBAR, TAG, "changeGestureSideGroup, isVisible:" + z);
        PreferenceScreen preferenceScreen = this.mPreferenceScreen;
        if (preferenceScreen == null) {
            return;
        }
        if (z) {
            if (preferenceScreen.findPreference(KEY_GESTURE_SIDE_CAROUSEL_PREF) == null) {
                this.mPreferenceScreen.addPreference(this.mGestureSideCarouselPref);
            }
            if (this.mPreferenceScreen.findPreference(KEY_GESTURE_SIDE_COMPONENT_PREF) == null) {
                this.mPreferenceScreen.addPreference(this.mGestureSideComponentPref);
            }
            GestureCarouselPreference gestureCarouselPreference = this.mGestureSideCarousel;
            if (gestureCarouselPreference != null) {
                gestureCarouselPreference.startAnimation();
                return;
            }
            return;
        }
        if (preferenceScreen.findPreference(KEY_GESTURE_SIDE_CAROUSEL_PREF) != null) {
            this.mPreferenceScreen.removePreference(this.mGestureSideCarouselPref);
        }
        if (this.mPreferenceScreen.findPreference(KEY_GESTURE_SIDE_COMPONENT_PREF) != null) {
            this.mPreferenceScreen.removePreference(this.mGestureSideComponentPref);
        }
        GestureCarouselPreference gestureCarouselPreference2 = this.mGestureSideCarousel;
        if (gestureCarouselPreference2 != null) {
            gestureCarouselPreference2.stopAnimation();
        }
    }

    private void changeGestureUpGroup(boolean z) {
        LogUtil.internal(LogUtil.TAG_NAVBAR, TAG, "changeGestureUpGroup, isVisible:" + z);
        PreferenceScreen preferenceScreen = this.mPreferenceScreen;
        if (preferenceScreen == null) {
            return;
        }
        if (z) {
            if (preferenceScreen.findPreference(KEY_GESTURE_UP_COMBINATION_PREF) == null) {
                this.mPreferenceScreen.addPreference(this.mGestureUpCombinationPref);
            }
            if (this.mPreferenceScreen.findPreference(KEY_GESTURE_UP_COMPONENT_PREF) == null) {
                this.mPreferenceScreen.addPreference(this.mGestureUpComponentPref);
            }
            ColorPreferenceCategory colorPreferenceCategory = this.mGestureUpCombinationPref;
            if (colorPreferenceCategory == null || colorPreferenceCategory.findPreference(KEY_GESTURE_UP_COMBINATION_ONLY_HOME) == null) {
                return;
            }
            this.mGestureUpCombinationPref.removePreference(this.mGestureUpCombinationOnlyHomeMark);
            return;
        }
        if (preferenceScreen.findPreference(KEY_GESTURE_UP_COMBINATION_PREF) != null) {
            this.mPreferenceScreen.removePreference(this.mGestureUpCombinationPref);
        }
        if (this.mPreferenceScreen.findPreference(KEY_GESTURE_UP_COMPONENT_PREF) != null) {
            this.mPreferenceScreen.removePreference(this.mGestureUpComponentPref);
        }
    }

    private void changeVirtualKeyGroup(boolean z) {
        LogUtil.internal(LogUtil.TAG_NAVBAR, TAG, "changeVirtualKeyGroup, isVisible:" + z);
        PreferenceScreen preferenceScreen = this.mPreferenceScreen;
        if (preferenceScreen == null) {
            return;
        }
        if (z) {
            if (preferenceScreen.findPreference(KEY_VIRTUAL_KEY_COMBINATION_PREF) == null) {
                this.mPreferenceScreen.addPreference(this.mVirtualKeyCombinationPref);
            }
            ColorPreferenceCategory colorPreferenceCategory = this.mVirtualKeyCombinationPref;
            if (colorPreferenceCategory != null && colorPreferenceCategory.findPreference(KEY_VIRTUAL_KEY_COMBINATION_ORIGINAL_GESTURE_LEFT) != null && this.mVirtualKeyCombinationPref.findPreference(KEY_VIRTUAL_KEY_COMBINATION_ORIGINAL_GESTURE_RIGHT) != null) {
                this.mVirtualKeyCombinationPref.removePreference(this.mVirtualKeyCombinationOriginalGestureLeft);
                this.mVirtualKeyCombinationPref.removePreference(this.mVirtualKeyCombinationOriginalGestureRight);
            }
            if (TalkbackObserver.isTalkbackEnabled(this.mContext)) {
                this.mPreferenceScreen.removePreference(this.mVirtualKeyComponentPref);
                return;
            } else {
                if (this.mPreferenceScreen.findPreference(KEY_VIRTUAL_KEY_COMPONENT_PREF) == null) {
                    this.mPreferenceScreen.addPreference(this.mVirtualKeyComponentPref);
                    return;
                }
                return;
            }
        }
        if (preferenceScreen.findPreference(KEY_VIRTUAL_KEY_COMBINATION_PREF) != null) {
            this.mPreferenceScreen.removePreference(this.mVirtualKeyCombinationPref);
        }
        if (this.mPreferenceScreen.findPreference(KEY_VIRTUAL_KEY_COMPONENT_PREF) != null) {
            this.mPreferenceScreen.removePreference(this.mVirtualKeyComponentPref);
        }
    }

    /* JADX WARN: Code duplicated, block: B:18:0x003a  */
    /* JADX WARN: Code duplicated, block: B:21:0x0041  */
    /* JADX WARN: Code duplicated, block: B:24:0x0048  */
    /* JADX WARN: Code duplicated, block: B:27:0x004f  */
    private void setVirtualKeyCombination(int i) {
        boolean z;
        boolean z2;
        VirtualKeyCombinationPreference virtualKeyCombinationPreference;
        VirtualKeyCombinationPreference virtualKeyCombinationPreference2;
        VirtualKeyCombinationPreference virtualKeyCombinationPreference3;
        VirtualKeyCombinationPreference virtualKeyCombinationPreference4;
        LogUtil.internal(LogUtil.TAG_NAVBAR, TAG, "setVirtualKeyCombination, combinationType:" + i);
        boolean z3 = false;
        boolean z4 = true;
        if (i != 0) {
            if (i != 1) {
                if (i == 2) {
                    z2 = false;
                    z = true;
                } else if (i != 3) {
                    z4 = false;
                    z = false;
                } else {
                    z = false;
                    z2 = true;
                    z4 = false;
                }
                virtualKeyCombinationPreference = this.mVirtualKeyCombinationRecentLeftOfHome;
                if (virtualKeyCombinationPreference != null) {
                    virtualKeyCombinationPreference.setChecked(z3);
                }
                virtualKeyCombinationPreference2 = this.mVirtualKeyCombinationRecentRightOfHome;
                if (virtualKeyCombinationPreference2 != null) {
                    virtualKeyCombinationPreference2.setChecked(z4);
                }
                virtualKeyCombinationPreference3 = this.mVirtualKeyCombinationOriginalGestureLeft;
                if (virtualKeyCombinationPreference3 != null) {
                    virtualKeyCombinationPreference3.setChecked(z);
                }
                virtualKeyCombinationPreference4 = this.mVirtualKeyCombinationOriginalGestureRight;
                if (virtualKeyCombinationPreference4 != null) {
                    virtualKeyCombinationPreference4.setChecked(z2);
                }
                NavBarSettingsValueProxy.setVirtualKeyCombinationType(getContext(), i);
            }
            z = false;
            z2 = z;
            virtualKeyCombinationPreference = this.mVirtualKeyCombinationRecentLeftOfHome;
            if (virtualKeyCombinationPreference != null) {
                virtualKeyCombinationPreference.setChecked(z3);
            }
            virtualKeyCombinationPreference2 = this.mVirtualKeyCombinationRecentRightOfHome;
            if (virtualKeyCombinationPreference2 != null) {
                virtualKeyCombinationPreference2.setChecked(z4);
            }
            virtualKeyCombinationPreference3 = this.mVirtualKeyCombinationOriginalGestureLeft;
            if (virtualKeyCombinationPreference3 != null) {
                virtualKeyCombinationPreference3.setChecked(z);
            }
            virtualKeyCombinationPreference4 = this.mVirtualKeyCombinationOriginalGestureRight;
            if (virtualKeyCombinationPreference4 != null) {
                virtualKeyCombinationPreference4.setChecked(z2);
            }
            NavBarSettingsValueProxy.setVirtualKeyCombinationType(getContext(), i);
        }
        z = false;
        z2 = false;
        z3 = true;
        z4 = z2;
        virtualKeyCombinationPreference = this.mVirtualKeyCombinationRecentLeftOfHome;
        if (virtualKeyCombinationPreference != null) {
            virtualKeyCombinationPreference.setChecked(z3);
        }
        virtualKeyCombinationPreference2 = this.mVirtualKeyCombinationRecentRightOfHome;
        if (virtualKeyCombinationPreference2 != null) {
            virtualKeyCombinationPreference2.setChecked(z4);
        }
        virtualKeyCombinationPreference3 = this.mVirtualKeyCombinationOriginalGestureLeft;
        if (virtualKeyCombinationPreference3 != null) {
            virtualKeyCombinationPreference3.setChecked(z);
        }
        virtualKeyCombinationPreference4 = this.mVirtualKeyCombinationOriginalGestureRight;
        if (virtualKeyCombinationPreference4 != null) {
            virtualKeyCombinationPreference4.setChecked(z2);
        }
        NavBarSettingsValueProxy.setVirtualKeyCombinationType(getContext(), i);
    }

    public void setGestureUpCombination(int i) {
        boolean z;
        boolean z2;
        LogUtil.internal(LogUtil.TAG_NAVBAR, TAG, "setGestureUpCombination, gestureKeysMode:" + i);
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

    private void showTalkbackWarningDialog(int i) {
        LogUtil.internal(LogUtil.TAG_NAVBAR, TAG, "showTalkbackWarningDialog, targetNavMode:" + i);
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
        alertDialogCreate.setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.coloros.systemui.navbar.settings.-$$Lambda$NavigationBarSettingsFragment$lUmTZg5yNZx4qdUkiv0LJOXE5hU
            @Override // android.content.DialogInterface.OnCancelListener
            public final void onCancel(DialogInterface dialogInterface) {
                this.f$0.lambda$showTalkbackWarningDialog$9$NavigationBarSettingsFragment(dialogInterface);
            }
        });
        alertDialogCreate.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.coloros.systemui.navbar.settings.-$$Lambda$NavigationBarSettingsFragment$IrT1MopQ5PozrJ3iZNy9kVlEbmU
            @Override // android.content.DialogInterface.OnDismissListener
            public final void onDismiss(DialogInterface dialogInterface) {
                this.f$0.lambda$showTalkbackWarningDialog$10$NavigationBarSettingsFragment(dialogInterface);
            }
        });
        this.mIsDialogShowing = true;
        alertDialogCreate.show();
    }

    public /* synthetic */ void lambda$showTalkbackWarningDialog$9$NavigationBarSettingsFragment(DialogInterface dialogInterface) {
        this.mIsDialogShowing = false;
    }

    public /* synthetic */ void lambda$showTalkbackWarningDialog$10$NavigationBarSettingsFragment(DialogInterface dialogInterface) {
        this.mIsDialogShowing = false;
    }

    private void stopLockTaskMode() {
        LogUtil.internal(LogUtil.TAG_NAVBAR, TAG, "stopLockTaskMode");
        if (CommonSettingsValueProxy.getLockTaskModeState(getContext()) == 1) {
            CommonSettingsValueProxy.setLockTaskModeState(getContext(), 0);
            LockTaskModeObserver.getInstance().stopLockTaskMode();
        }
    }
}
