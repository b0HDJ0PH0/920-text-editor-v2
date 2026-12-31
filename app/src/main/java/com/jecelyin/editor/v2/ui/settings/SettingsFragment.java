package com.jecelyin.editor.v2.ui.settings;

import android.os.Bundle;
import android.preference.TwoStatePreference;
import android.preference.EditTextPreference;
import android.preference.ListPreference;
import android.preference.Preference;
import android.preference.PreferenceFragment;
import android.preference.PreferenceGroup;
import com.jecelyin.editor.v2.Pref;
import com.jecelyin.editor.v2.R;
import com.jecelyin.editor.v2.preference.JecListPreference;

public class SettingsFragment extends PreferenceFragment {
    private static Preference.OnPreferenceChangeListener sBindPreferenceSummaryToValueListener = new Preference.OnPreferenceChangeListener() {
        @Override
        public boolean onPreferenceChange(Preference preference, Object value) {
            if (value == null) return true;
            String stringValue = value.toString();
            String key = preference.getKey();
            if (preference instanceof ListPreference) {
                ListPreference listPreference = (ListPreference) preference;
                int index = listPreference.findIndexOfValue(stringValue);
                preference.setSummary(index >= 0 ? listPreference.getEntries()[index] : null);
            } else if (preference instanceof TwoStatePreference) {
                ((TwoStatePreference) preference).setChecked((boolean) value);
            } else if ("pref_highlight_file_size_limit".equals(key)) {
                preference.setSummary(stringValue + " KB");
            } else {
                preference.setSummary(String.valueOf(stringValue));
            }
            return true;
        }
    };

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        addPreferencesFromResource(R.xml.preference);
        dependBindPreference(getPreferenceScreen());
    }

    private static void dependBindPreference(PreferenceGroup pg) {
        int count = pg.getPreferenceCount();
        Pref pref = Pref.getInstance(pg.getContext());
        for (int i = 0; i < count; i++) {
            Preference preference = pg.getPreference(i);
            String key = preference.getKey();
            if (preference instanceof PreferenceGroup) {
                dependBindPreference((PreferenceGroup) preference);
                continue;
            }
            if (preference.getClass().equals(Preference.class) || key == null) continue;
            Object value = pref.getValue(key);
            if (preference instanceof JecListPreference) {
            } else if (preference instanceof EditTextPreference) {
                ((EditTextPreference) preference).setText(String.valueOf(value));
            } else if (preference instanceof TwoStatePreference) {
                ((TwoStatePreference) preference).setChecked((boolean) value);
            }
            if (!Pref.KEY_SYMBOL.equals(key)) bindPreferenceSummaryToValue(preference);
        }
    }

    private static void bindPreferenceSummaryToValue(Preference preference) {
        preference.setOnPreferenceChangeListener(sBindPreferenceSummaryToValueListener);
        String key = preference.getKey();
        Object value = Pref.getInstance(preference.getContext()).getValue(key);
        sBindPreferenceSummaryToValueListener.onPreferenceChange(preference, value);
    }
}
