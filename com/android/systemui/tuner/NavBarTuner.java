package com.android.systemui.tuner;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.os.Bundle;
import android.os.Handler;
import android.text.SpannableStringBuilder;
import android.text.style.ImageSpan;
import android.util.Log;
import android.util.TypedValue;
import android.widget.EditText;
import androidx.core.view.ViewCompat;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.statusbar.phone.NavigationBarInflaterView;
import com.coloros.systemui.keyguard.wallpaper.LocalKeyguardWallpaperInfo;
import java.util.ArrayList;
import java.util.function.Consumer;

/* JADX INFO: loaded from: classes2.dex */
public class NavBarTuner extends TunerPreferenceFragment {
    private static final String ICON = "icon";
    private static final int[][] ICONS = {new int[]{R.drawable.ic_qs_circle, R.string.tuner_circle}, new int[]{R.drawable.ic_add, R.string.tuner_plus}, new int[]{R.drawable.ic_remove, R.string.tuner_minus}, new int[]{R.drawable.ic_left, R.string.tuner_left}, new int[]{R.drawable.ic_right, R.string.tuner_right}, new int[]{R.drawable.ic_menu, R.string.tuner_menu}};
    private static final String KEYCODE = "keycode";
    private static final String LAYOUT = "layout";
    private static final String LEFT = "left";
    private static final String RIGHT = "right";
    private static final String TYPE = "type";
    private Handler mHandler;
    private final ArrayList<TunerService.Tunable> mTunables = new ArrayList<>();

    @Override // androidx.preference.PreferenceFragment, android.app.Fragment
    public void onCreate(Bundle bundle) {
        this.mHandler = new Handler();
        super.onCreate(bundle);
    }

    @Override // android.app.Fragment
    public void onActivityCreated(Bundle bundle) {
        super.onActivityCreated(bundle);
        getActivity().getActionBar().setDisplayHomeAsUpEnabled(true);
    }

    @Override // androidx.preference.PreferenceFragment
    public void onCreatePreferences(Bundle bundle, String str) {
        addPreferencesFromResource(R.xml.nav_bar_tuner);
        bindLayout((ListPreference) findPreference(LAYOUT));
        bindButton(NavigationBarInflaterView.NAV_BAR_LEFT, NavigationBarInflaterView.NAVSPACE, "left");
        bindButton(NavigationBarInflaterView.NAV_BAR_RIGHT, NavigationBarInflaterView.MENU_IME_ROTATE, "right");
    }

    @Override // android.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        this.mTunables.forEach(new Consumer() { // from class: com.android.systemui.tuner.-$$Lambda$NavBarTuner$tsKQ8HfwaDSvc3iDCsgHsW954hc
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                ((TunerService) Dependency.get(TunerService.class)).removeTunable((TunerService.Tunable) obj);
            }
        });
    }

    private void addTunable(TunerService.Tunable tunable, String... strArr) {
        this.mTunables.add(tunable);
        ((TunerService) Dependency.get(TunerService.class)).addTunable(tunable, strArr);
    }

    private void bindLayout(final ListPreference listPreference) {
        addTunable(new TunerService.Tunable() { // from class: com.android.systemui.tuner.-$$Lambda$NavBarTuner$nx5Q7aHowvZ9Bevy96_zeYYIxAY
            @Override // com.android.systemui.tuner.TunerService.Tunable
            public final void onTuningChanged(String str, String str2) {
                this.f$0.lambda$bindLayout$2$NavBarTuner(listPreference, str, str2);
            }
        }, NavigationBarInflaterView.NAV_BAR_VIEWS);
        listPreference.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.android.systemui.tuner.-$$Lambda$NavBarTuner$xJajVHN9uODpq3muoNpXW6-uxwc
            @Override // androidx.preference.Preference.OnPreferenceChangeListener
            public final boolean onPreferenceChange(Preference preference, Object obj) {
                return NavBarTuner.lambda$bindLayout$3(preference, obj);
            }
        });
    }

    public /* synthetic */ void lambda$bindLayout$2$NavBarTuner(final ListPreference listPreference, String str, final String str2) {
        this.mHandler.post(new Runnable() { // from class: com.android.systemui.tuner.-$$Lambda$NavBarTuner$dIAtS0ZbdVViOiMHYP5zUpjQ7zc
            @Override // java.lang.Runnable
            public final void run() {
                NavBarTuner.lambda$null$1(str2, listPreference);
            }
        });
    }

    static /* synthetic */ void lambda$null$1(String str, ListPreference listPreference) {
        if (str == null) {
            str = LocalKeyguardWallpaperInfo.DEFINE_LOCAL_PATH;
        }
        listPreference.setValue(str);
    }

    static /* synthetic */ boolean lambda$bindLayout$3(Preference preference, Object obj) {
        String str = (String) obj;
        if (LocalKeyguardWallpaperInfo.DEFINE_LOCAL_PATH.equals(str)) {
            str = null;
        }
        ((TunerService) Dependency.get(TunerService.class)).setValue(NavigationBarInflaterView.NAV_BAR_VIEWS, str);
        return true;
    }

    private void bindButton(final String str, final String str2, String str3) {
        final ListPreference listPreference = (ListPreference) findPreference("type_" + str3);
        final Preference preferenceFindPreference = findPreference("keycode_" + str3);
        final ListPreference listPreference2 = (ListPreference) findPreference("icon_" + str3);
        setupIcons(listPreference2);
        addTunable(new TunerService.Tunable() { // from class: com.android.systemui.tuner.-$$Lambda$NavBarTuner$AtqwC3eDMLXM8PvQu0SrBbBcxZQ
            @Override // com.android.systemui.tuner.TunerService.Tunable
            public final void onTuningChanged(String str4, String str5) {
                this.f$0.lambda$bindButton$5$NavBarTuner(str2, listPreference, listPreference2, preferenceFindPreference, str4, str5);
            }
        }, str);
        Preference.OnPreferenceChangeListener onPreferenceChangeListener = new Preference.OnPreferenceChangeListener() { // from class: com.android.systemui.tuner.-$$Lambda$NavBarTuner$5vkJoJwaFUhdGZ7Fp4qtkLVqooo
            @Override // androidx.preference.Preference.OnPreferenceChangeListener
            public final boolean onPreferenceChange(Preference preference, Object obj) {
                return this.f$0.lambda$bindButton$7$NavBarTuner(str, listPreference, preferenceFindPreference, listPreference2, preference, obj);
            }
        };
        listPreference.setOnPreferenceChangeListener(onPreferenceChangeListener);
        listPreference2.setOnPreferenceChangeListener(onPreferenceChangeListener);
        preferenceFindPreference.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.android.systemui.tuner.-$$Lambda$NavBarTuner$VEefG8gxDDp8OSjE4w47bWNl4eQ
            @Override // androidx.preference.Preference.OnPreferenceClickListener
            public final boolean onPreferenceClick(Preference preference) {
                return this.f$0.lambda$bindButton$9$NavBarTuner(preferenceFindPreference, str, listPreference, listPreference2, preference);
            }
        });
    }

    public /* synthetic */ void lambda$bindButton$5$NavBarTuner(final String str, final ListPreference listPreference, final ListPreference listPreference2, final Preference preference, String str2, final String str3) {
        this.mHandler.post(new Runnable() { // from class: com.android.systemui.tuner.-$$Lambda$NavBarTuner$wZ2lzGXOCfhiEi7IU9RdSmlH8xg
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$null$4$NavBarTuner(str3, str, listPreference, listPreference2, preference);
            }
        });
    }

    public /* synthetic */ void lambda$null$4$NavBarTuner(String str, String str2, ListPreference listPreference, ListPreference listPreference2, Preference preference) {
        if (str == null) {
            str = str2;
        }
        String strExtractButton = NavigationBarInflaterView.extractButton(str);
        if (strExtractButton.startsWith("key")) {
            listPreference.setValue("key");
            String strExtractImage = NavigationBarInflaterView.extractImage(strExtractButton);
            int iExtractKeycode = NavigationBarInflaterView.extractKeycode(strExtractButton);
            listPreference2.setValue(strExtractImage);
            updateSummary(listPreference2);
            preference.setSummary(iExtractKeycode + "");
            preference.setVisible(true);
            listPreference2.setVisible(true);
            return;
        }
        listPreference.setValue(strExtractButton);
        preference.setVisible(false);
        listPreference2.setVisible(false);
    }

    public /* synthetic */ boolean lambda$bindButton$7$NavBarTuner(final String str, final ListPreference listPreference, final Preference preference, final ListPreference listPreference2, Preference preference2, Object obj) {
        this.mHandler.post(new Runnable() { // from class: com.android.systemui.tuner.-$$Lambda$NavBarTuner$9XIrtR7Zhw5MdkXcZsNTskTnkTA
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$null$6$NavBarTuner(str, listPreference, preference, listPreference2);
            }
        });
        return true;
    }

    public /* synthetic */ void lambda$null$6$NavBarTuner(String str, ListPreference listPreference, Preference preference, ListPreference listPreference2) {
        setValue(str, listPreference, preference, listPreference2);
        updateSummary(listPreference2);
    }

    public /* synthetic */ boolean lambda$bindButton$9$NavBarTuner(final Preference preference, final String str, final ListPreference listPreference, final ListPreference listPreference2, Preference preference2) {
        final EditText editText = new EditText(getContext());
        new AlertDialog.Builder(getContext()).setTitle(preference2.getTitle()).setView(editText).setNegativeButton(android.R.string.cancel, (DialogInterface.OnClickListener) null).setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() { // from class: com.android.systemui.tuner.-$$Lambda$NavBarTuner$oIjEBSphJc4nKQ1eRGlnXb5q3_A
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                this.f$0.lambda$null$8$NavBarTuner(editText, preference, str, listPreference, listPreference2, dialogInterface, i);
            }
        }).show();
        return true;
    }

    public /* synthetic */ void lambda$null$8$NavBarTuner(EditText editText, Preference preference, String str, ListPreference listPreference, ListPreference listPreference2, DialogInterface dialogInterface, int i) {
        int i2;
        try {
            i2 = Integer.parseInt(editText.getText().toString());
        } catch (Exception unused) {
            i2 = 66;
        }
        preference.setSummary(i2 + "");
        setValue(str, listPreference, preference, listPreference2);
    }

    private void updateSummary(ListPreference listPreference) {
        try {
            int iApplyDimension = (int) TypedValue.applyDimension(1, 14.0f, getContext().getResources().getDisplayMetrics());
            String str = listPreference.getValue().split("/")[0];
            int i = Integer.parseInt(listPreference.getValue().split("/")[1]);
            SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder();
            Drawable drawableLoadDrawable = Icon.createWithResource(str, i).loadDrawable(getContext());
            drawableLoadDrawable.setTint(ViewCompat.MEASURED_STATE_MASK);
            drawableLoadDrawable.setBounds(0, 0, iApplyDimension, iApplyDimension);
            spannableStringBuilder.append("  ", new ImageSpan(drawableLoadDrawable, 1), 0);
            spannableStringBuilder.append((CharSequence) " ");
            for (int i2 = 0; i2 < ICONS.length; i2++) {
                if (ICONS[i2][0] == i) {
                    spannableStringBuilder.append((CharSequence) getString(ICONS[i2][1]));
                }
            }
            listPreference.setSummary(spannableStringBuilder);
        } catch (Exception e) {
            Log.d("NavButton", "Problem with summary", e);
            listPreference.setSummary((CharSequence) null);
        }
    }

    private void setValue(String str, ListPreference listPreference, Preference preference, ListPreference listPreference2) {
        String value = listPreference.getValue();
        if ("key".equals(value)) {
            String value2 = listPreference2.getValue();
            int i = 66;
            try {
                i = Integer.parseInt(preference.getSummary().toString());
            } catch (Exception unused) {
            }
            value = value + NavigationBarInflaterView.KEY_CODE_START + i + ":" + value2 + NavigationBarInflaterView.KEY_CODE_END;
        }
        ((TunerService) Dependency.get(TunerService.class)).setValue(str, value);
    }

    private void setupIcons(ListPreference listPreference) {
        int[][] iArr = ICONS;
        CharSequence[] charSequenceArr = new CharSequence[iArr.length];
        CharSequence[] charSequenceArr2 = new CharSequence[iArr.length];
        int iApplyDimension = (int) TypedValue.applyDimension(1, 14.0f, getContext().getResources().getDisplayMetrics());
        for (int i = 0; i < ICONS.length; i++) {
            SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder();
            Drawable drawableLoadDrawable = Icon.createWithResource(getContext().getPackageName(), ICONS[i][0]).loadDrawable(getContext());
            drawableLoadDrawable.setTint(ViewCompat.MEASURED_STATE_MASK);
            drawableLoadDrawable.setBounds(0, 0, iApplyDimension, iApplyDimension);
            spannableStringBuilder.append("  ", new ImageSpan(drawableLoadDrawable, 1), 0);
            spannableStringBuilder.append((CharSequence) " ");
            spannableStringBuilder.append((CharSequence) getString(ICONS[i][1]));
            charSequenceArr[i] = spannableStringBuilder;
            charSequenceArr2[i] = getContext().getPackageName() + "/" + ICONS[i][0];
        }
        listPreference.setEntries(charSequenceArr);
        listPreference.setEntryValues(charSequenceArr2);
    }
}
