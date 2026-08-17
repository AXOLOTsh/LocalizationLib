package org.axolotsh.localizationlib.abstraction;

import java.util.Locale;
import java.util.Optional;

public interface ILocalizationService {
    public Optional<String> get(String key);

    public Optional<String> get(String key, Locale locale);

    public String translate(String key);

    public String translate(String key, Locale locale);
}
