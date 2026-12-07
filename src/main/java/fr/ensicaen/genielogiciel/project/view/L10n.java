package fr.ensicaen.genielogiciel.project.view;

import javax.swing.UIManager;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;

public final class L10n {
    private static ResourceBundle _language;

    public static ResourceBundle getMessageBundle() {
        if (_language == null) {
            _language = ResourceBundle.getBundle("fr.ensicaen.genielogiciel.project.MessageBundle");
        }
        return _language;
    }

    public static String getString( final String key ) {
        return getMessageBundle().getString(key);
    }

    public static String getString( final String key, Object... arguments ) {
        final String pattern = getMessageBundle().getString(key);
        final String filteredPattern = pattern.replace("'", "''");
        return MessageFormat.format(filteredPattern, arguments);
    }

    public static void setLocale( Locale locale ) {
        Locale.setDefault(locale);
        UIManager.getDefaults().setDefaultLocale(locale);
        _language = ResourceBundle.getBundle("fr.ensicaen.genielogiciel.project.MessageBundle", locale);
    }
}