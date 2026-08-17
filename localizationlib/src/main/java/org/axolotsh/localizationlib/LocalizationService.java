package org.axolotsh.localizationlib;

import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import org.axolotsh.localizationlib.abstraction.ILocalizationService;

import lombok.Getter;
import lombok.experimental.Accessors;

@Getter
@Accessors(chain = true, fluent = true)
public class LocalizationService implements ILocalizationService {
    private LocalizationFactory factory;

    private Locale locale = LocalizationFactory.DEFAULT_LOCALE;

    private Locale fallbackLocale = LocalizationFactory.DEFAULT_LOCALE;

    LocalizationService(LocalizationFactory factory) {
        this.factory = factory;
    }

    LocalizationService(LocalizationFactory factory, Locale locale) {
        this.factory = factory;
        this.locale = locale;
    }

    LocalizationService(LocalizationFactory factory, Locale locale, Locale fallbackLocale) {
        this.factory = factory;
        this.locale = locale;
        this.fallbackLocale = fallbackLocale;
    }

    public String translate(String key) {
        return translate(key, locale);
    }

    public String translate(String key, Locale locale) {
        var result = get(key, locale);

        if (result.isEmpty()) {
            if (fallbackLocale == null || Objects.equals(locale, fallbackLocale))
                return key;
            return translate(key, fallbackLocale);
        }

        return result.get();
    }

    public Optional<String> get(String key) {
        return get(key, locale);
    }

    public Optional<String> get(String key, Locale locale) {
        var storage = factory.storage();
        var map = storage.get(locale);
        if (map == null)
            return Optional.empty();

        var result = map.get(key);

        if (result == null)
            return Optional.empty();

        return Optional.of(result);
    }

}
