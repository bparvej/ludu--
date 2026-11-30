package com.ludubhai.game.util;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;

import java.util.Locale;

public class LanguageHelper {

    public static Context setLocale(Context context, String languageCode) {
        Locale locale = new Locale(languageCode);
        Locale.setDefault(locale);

        Resources resources = context.getResources();
        Configuration configuration = new Configuration(resources.getConfiguration());

        configuration.setLocale(locale);

        return context.createConfigurationContext(configuration);
    }

    public static void applyLanguage(Context context) {
        GamePreferences preferences = new GamePreferences(context);
        String lang = preferences.getLanguage();
        setLocale(context, lang);
    }
}
