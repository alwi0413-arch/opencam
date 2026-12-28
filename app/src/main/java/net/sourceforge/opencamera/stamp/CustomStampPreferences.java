package net.sourceforge.opencamera.stamp;

import android.content.Context;
import android.preference.PreferenceManager;
import net.sourceforge.opencamera.PreferenceKeys;

public final class CustomStampPreferences {
    private CustomStampPreferences() {}
    public static String get(Context context) {
        String value = PreferenceManager.getDefaultSharedPreferences(context.getApplicationContext())
                .getString(PreferenceKeys.TextStampPreferenceKey, "");
        return value == null ? "" : value.trim();
    }
}
