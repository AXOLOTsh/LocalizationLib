package org.axolotsh.localizationlib.abstraction;

import java.util.Locale;

public interface ILocalizationFactory {
    public ILocalizationService service();

    public ILocalizationService service(Locale locale);
}
